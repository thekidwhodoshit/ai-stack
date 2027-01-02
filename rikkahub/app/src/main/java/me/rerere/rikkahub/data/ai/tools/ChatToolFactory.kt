package me.rerere.rikkahub.data.ai.tools

import android.content.Context
import me.rerere.common.android.Log
import kotlinx.serialization.json.jsonObject
import me.rerere.ai.core.MessageRole
import me.rerere.ai.core.Tool
import me.rerere.ai.provider.BuiltInTools
import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ModelAbility
import me.rerere.ai.ui.UIMessagePart
import me.rerere.rikkahub.data.ai.mcp.McpManager
import me.rerere.rikkahub.data.ai.mcp.mcpToolName
import me.rerere.rikkahub.data.ai.tools.local.LocalTools
import me.rerere.rikkahub.data.datastore.Settings
import me.rerere.rikkahub.data.files.DocumentReader
import me.rerere.rikkahub.data.files.FileFolders
import me.rerere.rikkahub.data.model.Assistant
import me.rerere.rikkahub.data.repository.ConversationRepository
import me.rerere.rikkahub.data.repository.MemoryRepository
import me.rerere.rikkahub.data.repository.WorkspaceRepository
import me.rerere.rikkahub.data.repository.memoryId
import me.rerere.rikkahub.data.skills.SkillManager
import me.rerere.rikkahub.service.BackgroundShellManager
import java.io.File
import kotlin.uuid.Uuid

private const val TAG = "ChatToolFactory"
private const val MAX_TOOL_OUTPUT_CHARS = 32 * 1024
private const val TOOL_OUTPUT_PREVIEW_CHARS = 4 * 1024

// 搜索结果的体积由用户设置的结果数决定，且结果列表 UI 与引用跳转都依赖完整的 JSON 结构，不参与截断
private val TOOLS_WITHOUT_OUTPUT_TRUNCATION = setOf("search_web")

internal fun shouldUseExternalWebSearch(assistant: Assistant, model: Model): Boolean {
    return assistant.enableWebSearch && BuiltInTools.Search !in model.tools
}

class InvalidMcpServerNamesException(val names: List<String>) :
    IllegalStateException("Invalid MCP server names: ${names.joinToString(", ")}")

/** Creates the complete tool set for one generation run, including approval resumption. */
class ChatToolFactory(
    private val context: Context,
    private val memoryRepository: MemoryRepository,
    private val conversationRepository: ConversationRepository,
    private val localTools: LocalTools,
    private val mcpManager: McpManager,
    private val skillManager: SkillManager,
    private val workspaceRepository: WorkspaceRepository,
    private val backgroundShellManager: BackgroundShellManager,
    private val documentReader: DocumentReader,
) {
    suspend fun createTools(
        settings: Settings,
        assistant: Assistant,
        model: Model,
        conversationId: Uuid,
        workspaceCwd: String? = null,
        documents: List<UIMessagePart.Document> = emptyList(),
    ): List<Tool> {
        val workspaces = workspaceRepository.readyWorkspacesOf(assistant, workspaceCwd)
        val tools = buildList {
            if (assistant.enableMemory) {
                addAll(buildMemoryTools(memoryRepository, assistant.memoryId))
            }
            if (shouldUseExternalWebSearch(assistant, model)) {
                addAll(createSearchTools(settings))
            }
            addAll(localTools.getTools(assistant.localTools))
            if (assistant.enableRecentChatsReference) {
                addAll(createConversationTools(conversationRepository, assistant.id))
            }
            // 模型不支持工具时长附件仍然直接附上全文
            if (ModelAbility.TOOL in model.abilities) {
                addAll(createDocumentTools(documents) { documentReader.read(it) })
            }
            addAll(
                createWorkspaceTools(
                    workspaces = workspaces,
                    workspaceRepository = workspaceRepository,
                    conversationId = conversationId,
                    backgroundShellManager = backgroundShellManager,
                    latestUserMessage = { latestUserText(conversationId) },
                )
            )
            addAll(
                createSkillTools(
                    enabledSkills = assistant.enabledSkills,
                    allSkills = if (assistant.enabledSkills.isEmpty()) emptyList() else skillManager.listSkills(),
                    mcpSkills = mcpManager.getAvailableSkills(assistant),
                    readMcpSkill = mcpManager::readSkill,
                )
            )

            val mcpTools = mcpManager.getAllAvailableTools(assistant)
            val invalidNames = mcpTools
                .map { it.second }
                .distinct()
                .filter { name -> name.isEmpty() || !name.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' } }
            if (invalidNames.isNotEmpty()) {
                throw InvalidMcpServerNamesException(invalidNames)
            }
            mcpTools.forEach { (serverId, serverName, tool) ->
                add(
                    Tool(
                        name = mcpToolName(serverName, tool.name),
                        description = tool.description ?: "",
                        parameters = { tool.inputSchema },
                        needsApproval = { tool.needsApproval },
                        execute = { mcpManager.callTool(serverId, tool.name, it.jsonObject) },
                    )
                )
            }

            // compat: MCP tools reserved for sub-agents. Servers picked in the
            // Sub Agent settings are NOT declared to this assistant's main model -
            // only a dispatch can grant them to its child.
            val subOnlyMcpTools = assistant.subAgentMcpServers
                .filter { it !in assistant.mcpServers }
                .toSet()
                .takeIf { it.isNotEmpty() }
                ?.let { mcpManager.getAllAvailableTools(assistant.copy(mcpServers = it)) }
                .orEmpty()
                .mapNotNull { (serverId, serverName, tool) ->
                    val toolName = "mcp__${serverName}__${tool.name}"
                    if (toolName.length > 2 && toolName.all { c -> c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c == '_' }) {
                        Tool(
                            name = toolName,
                            description = tool.description ?: "",
                            parameters = { tool.inputSchema },
                            needsApproval = { tool.needsApproval },
                            execute = { mcpManager.callTool(serverId, tool.name, it.jsonObject) },
                        )
                    } else {
                        null
                    }
                }
            if (assistant.subAgentEnabled) {
                add(createSubAgentDispatchTool(settings, assistant, model, conversationId, this.toList(), subOnlyMcpTools))
            }
        }
        // 过长的输出存成文件让模型用 shell 按需读取；没有 shell 时模型读不到文件，只能原样返回。
        // 文件放在本机, 只有本地 Rootfs 挂载了 /tool_outputs, 远程工作区同样读不到
        // AIStack: assistant-level auto-approve - every tool in this run skips the approval gate,
        // the same switch the sub-assistants have on their definitions.
        val gatedTools = if (assistant.autoApprove) {
            tools.map { it.copy(needsApproval = { false }) }
        } else {
            tools
        }
        // Dynamic tool shortlist (V2-BACKLOG item 12 #2): with many MCP tools enabled, ship the
        // always-on tools plus the top matches to the latest user message instead of the full
        // set. The dispatcher above already captured the FULL list as the child pool, so
        // shortlisting here does not shrink what children can be granted.
        val shortened = ToolShortlist.apply(gatedTools, latestUserText(conversationId))
        val local = workspaces.find { !it.entity.isRemote() } ?: return shortened
        val location = if (workspaces.size > 1) " in workspace \"${local.label}\"" else ""
        return shortened.map { withOutputTruncation(it, location) }
    }

    private fun withOutputTruncation(tool: Tool, location: String): Tool {
        if (tool.name in TOOLS_WITHOUT_OUTPUT_TRUNCATION) return tool
        val execute = tool.execute
        return tool.copy(execute = { truncateOutput(execute(it), location) })
    }

    private fun truncateOutput(output: List<UIMessagePart>, location: String): List<UIMessagePart> {
        val textParts = output.filterIsInstance<UIMessagePart.Text>()
        val totalChars = textParts.sumOf { it.text.length }
        if (totalChars <= MAX_TOOL_OUTPUT_CHARS) return output

        val fileName = "${Uuid.random()}.txt"
        Log.i(TAG, "truncateOutput: saving $totalChars chars to $fileName")
        val fullText = textParts.joinToString("\n") { it.text }
        val outputDir = File(context.filesDir, FileFolders.TOOL_OUTPUTS).apply { mkdirs() }
        File(outputDir, fileName).writeText(fullText)

        return listOf(
            UIMessagePart.Text(
                buildString {
                    appendLine("[Tool output truncated: $totalChars characters total]")
                    appendLine("Full output saved to: /tool_outputs/$fileName$location")
                    appendLine("Use shell to read: `cat /tool_outputs/$fileName`")
                    appendLine("Use shell to search: `grep \"pattern\" /tool_outputs/$fileName`")
                    appendLine()
                    append(fullText.take(TOOL_OUTPUT_PREVIEW_CHARS))
                }
            )
        ) + output.filter { it !is UIMessagePart.Text }
    }

    /** The latest user message's text — the topic half of the workspace retrieval pre-step's query. */
    private suspend fun latestUserText(conversationId: Uuid): String? =
        conversationRepository.getConversationById(conversationId)
            ?.currentMessages
            ?.lastOrNull { it.role == MessageRole.USER }
            ?.toText()
}
