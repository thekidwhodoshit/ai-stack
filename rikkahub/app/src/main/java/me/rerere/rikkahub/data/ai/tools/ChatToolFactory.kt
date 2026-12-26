package me.rerere.rikkahub.data.ai.tools

import android.content.Context
import me.rerere.common.android.Log
import kotlinx.serialization.json.jsonObject
import me.rerere.ai.core.MessageRole
import me.rerere.ai.core.Tool
import me.rerere.ai.provider.BuiltInTools
import me.rerere.ai.provider.Model
import me.rerere.ai.ui.UIMessagePart
import me.rerere.rikkahub.data.ai.mcp.McpManager
import me.rerere.rikkahub.data.ai.tools.local.LocalTools
import me.rerere.rikkahub.data.datastore.Settings
import me.rerere.rikkahub.data.files.FileFolders
import me.rerere.rikkahub.data.model.Assistant
import me.rerere.rikkahub.data.repository.ConversationRepository
import me.rerere.rikkahub.data.repository.MemoryRepository
import me.rerere.rikkahub.data.repository.WorkspaceRepository
import me.rerere.rikkahub.data.repository.memoryId
import me.rerere.rikkahub.data.skills.SkillManager
import me.rerere.rikkahub.service.BackgroundShellManager
import me.rerere.workspace.WorkspaceShellStatus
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
) {
    suspend fun createTools(
        settings: Settings,
        assistant: Assistant,
        model: Model,
        conversationId: Uuid,
        workspaceCwd: String? = null,
    ): List<Tool> {
        // compat (edit 11): multi-workspace - one prefixed tool set per granted
        // workspace (wsp_<workspace>_<tool>, sanitized + collision-suffixed) so the
        // model and the approval prompt can tell which workspace a call targets, and
        // so tool names stay unique across several grants. The legacy single
        // workspaceId still binds when the set is empty. The dispatch tool strips
        // wsp_*/workspace_* from the pool and rebuilds per definition, so none of
        // this is inherited by children.
        val workspaceIds = assistant.workspaceIds.ifEmpty { listOfNotNull(assistant.workspaceId) }
        val workspaceTools = run {
            val usedPrefixes = mutableSetOf<String>()
            workspaceIds.flatMap { id ->
                val raw = workspaceRepository.getById(id.toString())?.name.orEmpty()
                val token = raw.lowercase()
                    .map { c -> if (c in 'a'..'z' || c in '0'..'9') c else '_' }
                    .joinToString("")
                    .trim('_')
                    .ifEmpty { "ws" }
                var prefix = "wsp_$token"
                var n = 2
                while (!usedPrefixes.add(prefix)) {
                    prefix = "wsp_${token}_$n"
                    n += 1
                }
                createWorkspaceToolsIfReady(id.toString(), workspaceCwd, conversationId)
                    .map { tool -> tool.copy(name = "${prefix}_${tool.name.removePrefix("workspace_")}") }
            }
        }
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
            addAll(workspaceTools)
            if (assistant.enabledSkills.isNotEmpty()) {
                addAll(
                    createSkillTools(
                        enabledSkills = assistant.enabledSkills,
                        allSkills = skillManager.listSkills(),
                    )
                )
            }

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
                        name = "mcp__${serverName}__${tool.name}",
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
        val canReadToolOutputs = workspaceTools.isNotEmpty() &&
            assistant.workspaceId?.let { workspaceRepository.getById(it.toString()) }?.capabilities()?.rootfs == true
        // AIStack: assistant-level auto-approve - every tool in this run skips the approval gate,
        // the same switch the sub-assistants have on their definitions.
        val gatedTools = if (assistant.autoApprove) {
            tools.map { it.copy(needsApproval = { false }) }
        } else {
            tools
        }
        return if (canReadToolOutputs) gatedTools.map(::withOutputTruncation) else gatedTools
    }

    private fun withOutputTruncation(tool: Tool): Tool {
        if (tool.name in TOOLS_WITHOUT_OUTPUT_TRUNCATION) return tool
        val execute = tool.execute
        return tool.copy(execute = { truncateOutput(execute(it)) })
    }

    private fun truncateOutput(output: List<UIMessagePart>): List<UIMessagePart> {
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
                    appendLine("Full output saved to: /tool_outputs/$fileName")
                    appendLine("Use shell to read: `cat /tool_outputs/$fileName`")
                    appendLine("Use shell to search: `grep \"pattern\" /tool_outputs/$fileName`")
                    appendLine()
                    append(fullText.take(TOOL_OUTPUT_PREVIEW_CHARS))
                }
            )
        ) + output.filter { it !is UIMessagePart.Text }
    }

    private suspend fun createWorkspaceToolsIfReady(
        workspaceId: String?,
        cwd: String?,
        conversationId: Uuid,
    ): List<Tool> {
        if (workspaceId.isNullOrBlank()) return emptyList()
        val workspace = workspaceRepository.getById(workspaceId) ?: return emptyList()
        if (workspace.shellStatus != WorkspaceShellStatus.READY.name) {
            Log.d(
                TAG,
                "createWorkspaceToolsIfReady: skip workspace tools, workspace=$workspaceId, status=${workspace.shellStatus}"
            )
            return emptyList()
        }
        return createWorkspaceTools(
            workspaceId = workspaceId,
            workspaceRepository = workspaceRepository,
            cwd = cwd,
            conversationId = conversationId,
            backgroundShellManager = backgroundShellManager,
            latestUserMessage = { latestUserText(conversationId) },
        )
    }

    /** The latest user message's text — the topic half of the workspace retrieval pre-step's query. */
    private suspend fun latestUserText(conversationId: Uuid): String? =
        conversationRepository.getConversationById(conversationId)
            ?.currentMessages
            ?.lastOrNull { it.role == MessageRole.USER }
            ?.toText()
}
