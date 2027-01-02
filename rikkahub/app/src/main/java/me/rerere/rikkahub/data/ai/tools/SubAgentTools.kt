package me.rerere.rikkahub.data.ai.tools

import android.content.Context
import me.rerere.common.android.Log
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import me.rerere.ai.agent.AgentEvent
import me.rerere.ai.agent.AgentFinishReason
import me.rerere.ai.agent.AgentHooks
import me.rerere.ai.agent.AgentRequest
import me.rerere.ai.agent.RetryPolicy
import me.rerere.ai.agent.StepRequest
import me.rerere.ai.agent.runAgent
import me.rerere.ai.core.InputSchema
import me.rerere.ai.core.MessageRole
import me.rerere.ai.core.Tool
import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ProviderManager
import me.rerere.ai.provider.ProviderSetting
import me.rerere.ai.provider.TextGenerationParams
import me.rerere.ai.ui.UIMessage
import me.rerere.ai.ui.UIMessagePart
import me.rerere.rikkahub.data.ai.FailoverStep
import me.rerere.rikkahub.data.ai.MAX_KEY_FAILOVERS
import me.rerere.rikkahub.data.ai.account.ProviderAccountManager
import me.rerere.rikkahub.data.ai.classifyFailover
import me.rerere.rikkahub.data.ai.mcp.McpManager
import me.rerere.rikkahub.data.datastore.Settings
import me.rerere.rikkahub.data.datastore.findModelById
import me.rerere.rikkahub.data.datastore.findProvider
import me.rerere.rikkahub.data.files.FileFolders
import me.rerere.rikkahub.data.model.Assistant
import me.rerere.rikkahub.data.model.SubAgentProfile
import me.rerere.rikkahub.data.repository.ConversationRepository
import me.rerere.rikkahub.data.repository.WorkspaceRepository
import me.rerere.rikkahub.service.BackgroundShellManager
import me.rerere.rikkahub.service.SubAgentOutcome
import me.rerere.rikkahub.service.SubAgentRunManager
import me.rerere.workspace.WorkspaceShellStatus
import me.rerere.ai.util.CompatCapture
import me.rerere.ai.util.HttpException
import me.rerere.ai.util.KeyRoulette
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import java.io.File
import java.io.IOException
import kotlin.uuid.Uuid

private const val TAG = "SubAgentTools"
private const val DISPATCH_TOOL_NAME = "dispatch_subagent"
private val RETURN_SHAPES = setOf("write", "answer", "verbatim", "full")

/** The tools createSearchTools can produce (SearchTools.kt); stripped from the parent's granted pool so a child's web search is definition-driven only. */
private val SEARCH_TOOL_NAMES = setOf("search_web", "scrape_web")

/** Upstream's workspace tool names (WorkspaceTools.kt); stripped from the parent's granted pool so a child's workspaces are definition-driven only. */
private val WORKSPACE_TOOL_NAMES = setOf(
    "workspace_read_file",
    "workspace_write_file",
    "workspace_edit_file",
    "workspace_shell",
    "workspace_shell_output",
    "workspace_shell_kill",
)

/** Prefix this patch puts on per-workspace tool sets: wsp_<workspace>_<tool>. */
private const val WORKSPACE_TOOL_PREFIX = "wsp_"

/** Output truncation mirrors upstream ChatToolFactory: oversized tool results park under /tool_outputs with a preview inline. */
private const val MAX_TOOL_OUTPUT_CHARS = 32 * 1024
private const val TOOL_OUTPUT_PREVIEW_CHARS = 4 * 1024
private val TOOLS_WITHOUT_OUTPUT_TRUNCATION = setOf("search_web")

/**
 * Child request failure policy: streamed requests keep the connection alive (no idle
 * gateway timeout), and transient failures - transport drops, 5xx gateways, 429 rate
 * limits - retry twice with 1s/2s backoff. Permanent errors (400 schema, 401 auth)
 * burn the retries and then surface with their readable message.
 */
private val CHILD_RETRY = RetryPolicy(
    maxRetries = 2,
    retryOn = { it is IOException || it is HttpException },
)

/**
 * The sub-agent dispatch tool (rikkahub/SUBAGENTS.md §5).
 *
 * PURE MODE (V2 item 1 v2): sub-agents are defined ONCE, globally (Settings > Sub
 * Agents, stored in Settings.subAgents), and each assistant toggles which ones it may
 * dispatch (Assistant.subAgentIds - the MCP pattern: define globally, grant per
 * assistant). A dispatch MUST name one of the assistant's toggled sub-agents in
 * `profile` - there is no fallback configuration and no model/return overrides in
 * restricted mode, so the dispatching model cannot run a child on itself (the `self`
 * shortcut was removed after it did exactly that; operator report, 2026-12-13). The
 * resolved definition carries the full child config: worker model, reasoning level,
 * step budget, sub prompt, return shape, sub-agent-only MCP servers (the pool is
 * rebuilt per dispatch from the definition's own set), the auto-approve choice,
 * which needsApproval resolves from the call's input at approval time, the
 * web-search grant (enableWebSearch), and the workspace grant (workspaceIds, edit
 * 11) - search tools, workspace tools, and the definition's sub-only MCP pool are
 * all rebuilt per dispatch, and NOTHING is inherited from the dispatching
 * assistant. The child's grant pool is the parent's tools + the definition's search
 * tools + the definition's workspace tools + the definition's sub-only pool, minus
 * this dispatch tool (depth 1), with output truncation applied when the child can
 * read the spill files. The return shape doubles as the dispatch's read/write
 * declaration: reading shapes (answer/verbatim/full) strip the definition's
 * workspace write tools (wsp_*_write_file/_edit_file); only an explicit `write`
 * shape keeps them. Creating the tool also arms CompatCapture (edit 4).
 */
internal fun createSubAgentDispatchTool(
    settings: Settings,
    assistant: Assistant,
    model: Model,
    conversationId: Uuid?,
    grantedPool: List<Tool>,
    subOnlyPool: List<Tool>,
): Tool {
    // One-time: route failed-request captures to a file the operator can pull.
    // Release builds deliberately log neither request nor response bodies, so a
    // provider rejection like "Invalid request" carries no diagnosis without this.
    if (CompatCapture.directory == null) {
        CompatCapture.directory = SubAgentSupport.captureDirectory()
    }
    // Restricted mode (assistant setting): the dispatch schema drops the model and
    // return arguments entirely - the model cannot send itself as the worker or
    // override the return shape. Brief, the sub-agent name, and the tool narrowing
    // remain.
    val restricted = assistant.subAgentRestrictToProfiles
    // The sub-agents this assistant may dispatch - the toggled subset of the global
    // library. Published by name in the description; the only names execute accepts.
    val allowed = settings.subAgents.filter { it.id in assistant.subAgentIds }
    val allowedNames = allowed.mapNotNull { it.name.takeIf { name -> name.isNotBlank() } }
    val subOnlyNames = subOnlyPool.map { it.name }
    return Tool(
        name = DISPATCH_TOOL_NAME,
        description = buildString {
            append(
                """
                Dispatch a sub-agent to do ONE job in a fresh context. Its tool results and
                iterations never enter this conversation; only the sub's final report returns.
                Use it when a task will pull large tool output - reading big files, many tool
                calls, write + test + fix loops. Do small things yourself instead; the dispatch
                overhead is larger than the work for tiny tasks.
                """.trimIndent()
            )
            appendLine()
            appendLine()
            append("You MUST pass one of this assistant's sub-agents in `profile` (pick the one that fits the job): ")
            append(allowedNames.joinToString(", ").ifEmpty { "(none enabled for this assistant)" })
            if (subOnlyNames.isNotEmpty()) {
                appendLine()
                appendLine()
                append("Sub-agent-only tools you can grant (name them in `tools`): ")
                append(subOnlyNames.joinToString(", "))
            }
        },
        parameters = {
            // Built flat on purpose: each property is its own single-receiver builder, so no
            // lambda ever has two JSON builders in scope (this project compiles that as an
            // error, and receiver-lambda parameters cannot be named in Kotlin).
            //
            // The array's `items` is a SINGLE schema object - the tuple form
            // (items: [ ... ]) is legal draft-07 but gets rejected outright by strict
            // providers, which is exactly the "Invalid request" the first build hit.
            InputSchema.Obj(
                properties = buildJsonObject {
                    put(
                        "brief",
                        buildJsonObject {
                            put("type", "string")
                            put(
                                "description",
                                "The ONE job, stated small and self-contained. For writes: the exact " +
                                    "destination path and the content or requirements. The sub sees only " +
                                    "this and its own tools.",
                            )
                        },
                    )
                    put(
                        "profile",
                        buildJsonObject {
                            put("type", "string")
                            put(
                                "description",
                                "REQUIRED. The name of the sub-agent to run - one of the ones listed " +
                                    "in this description. It carries the worker model, thinking, step " +
                                    "budget, prompt, return shape, MCP servers, web search, workspaces, " +
                                    "and approval mode.",
                            )
                        },
                    )
                    if (!restricted) {
                        put(
                            "model",
                            buildJsonObject {
                                put("type", "string")
                                put(
                                    "description",
                                    "Optional worker model: a model id or exact display name the user " +
                                        "configured. Overrides the named sub-agent's model when given. " +
                                        "Omit normally.",
                                )
                            },
                        )
                    }
                    put(
                        "tools",
                        buildJsonObject {
                            put("type", "array")
                            put(
                                "items",
                                buildJsonObject { put("type", "string") },
                            )
                            put(
                                "description",
                                "Exact tool names (from your own tool list, plus any sub-agent-only " +
                                    "tools named in this description) the sub may use. Omit to grant all " +
                                    "of them except this dispatch tool. Keep it narrow: the toolset is " +
                                    "the sub's permission boundary and its every-step cost.",
                            )
                        },
                    )
                    if (!restricted) {
                        put(
                            "return",
                            buildJsonObject {
                                put("type", "string")
                                put(
                                    "description",
                                    "write = a writing job: follow the brief exactly and in full, then " +
                                        "report what was written. " +
                                        "answer = answer with verbatim quotes per claim. " +
                                        "verbatim = located blocks with file path + line numbers, no interpretation. " +
                                        "full = the complete requested content, byte-for-byte, no commentary. " +
                                        "Reading shapes carry no file-write tools - declare write if the job authors files. " +
                                        "Overrides the named sub-agent's return shape when given.",
                                )
                            },
                        )
                    }
                },
                required = listOf("brief", "profile"),
            )
        },
        needsApproval = { input ->
            // The named sub-agent can carry its own auto-approve choice; resolve it
            // from the call's input at approval time. Malformed input falls back to
            // asking - a gate that fails open to prompting, never to silence.
            val requestedProfile = runCatching {
                val name = input.jsonObject["profile"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                settings.subAgents.firstOrNull {
                    it.id in assistant.subAgentIds &&
                        (it.name.equals(name ?: "", ignoreCase = true) || it.id.toString() == name)
                }
            }.getOrNull()
            !(requestedProfile?.autoApprove ?: false)
        },
        execute = { input ->
            val obj = input.jsonObject
            val brief = obj["brief"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                ?: dispatchFail("brief is required and must be non-empty")
            val profileName = obj["profile"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                ?: dispatchFail(
                    if (allowedNames.isEmpty()) {
                        "no sub-agents are enabled for this assistant; enable some in Assistant > Sub Agent"
                    } else {
                        "name a sub-agent in `profile`. Enabled for this assistant: " + allowedNames.joinToString(", ")
                    }
                )
            val profile = allowed.firstOrNull {
                it.name.equals(profileName, ignoreCase = true) || it.id.toString() == profileName
            } ?: dispatchFail(
                "sub-agent \"$profileName\" is not enabled for this assistant. Enabled: " +
                    allowedNames.joinToString(", ").ifEmpty { "(none)" }
            )
            // A named sub-agent REPLACES the sub-agent-only MCP pool with its own server
            // set, rebuilt per dispatch - the operator's definition wins over the card.
            val effectiveSubOnly = buildSubOnlyTools(
                SubAgentSupport.mcpManager,
                assistant,
                profile.mcpServers,
            )
            // In restricted mode a model-sent return shape is ignored outright, not honored.
            val shape = (if (restricted) null else obj["return"]?.jsonPrimitive?.contentOrNull)
                ?: profile.returnShape.takeIf { it in RETURN_SHAPES }
                ?: "answer"
            if (shape !in RETURN_SHAPES) {
                dispatchFail("return must be one of ${RETURN_SHAPES.joinToString(", ")}; got \"$shape\"")
            }
            val requested = obj["tools"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                ?.toSet()
                .orEmpty()

            // Web search is definition-driven, never parent-inherited: the parent's
            // search tools are stripped from the granted pool and the definition's
            // flag decides whether this dispatch gets fresh ones. Built per dispatch
            // (not at tool-creation time) so they read the user's current search
            // service config.
            val searchTools = if (profile.enableWebSearch) createSearchTools(settings) else emptySet()
            // Workspaces are definition-driven too (edit 11): every workspace tool -
            // upstream-named workspace_* or this patch's wsp_<workspace>_* - is
            // stripped from the parent's pool and the definition's own set is rebuilt
            // per dispatch through upstream's createWorkspaceTools. A workspace whose
            // shell is not READY simply contributes nothing, matching upstream's gate.
            // (The search strip was dropped when this chain gained the workspace
            // filters - run 49180518696's assertion caught it before it could ship.)
            val parentPool = grantedPool
                .filter { it.name != DISPATCH_TOOL_NAME }
                .filter { it.name !in SEARCH_TOOL_NAMES }
                .filter { it.name !in WORKSPACE_TOOL_NAMES }
                .filter { !it.name.startsWith(WORKSPACE_TOOL_PREFIX) }
            // READ/WRITE COUPLING (operator decision, 2026-12-14): the return shape is
            // the dispatch's read/write declaration - the model declares the kind of
            // job when it dispatches. Reading shapes (answer/verbatim/full) get no
            // file-write tools; only an explicit `write` shape keeps them. The
            // workspace shell stays in every pool: reading jobs grep the spill files
            // with it, and shell + SSH are acknowledged write-class doors policed by
            // prompt + receipt review, not by the toolset. A read job that needs a
            // write fails visibly and the parent re-dispatches with return=write.
            val workspaceToolsAll = buildWorkspaceTools(profile.workspaceIds, conversationId)
            val workspaceTools = if (shape == "write") workspaceToolsAll
            else workspaceToolsAll.filter { tool ->
                !tool.name.endsWith("_write_file") && !tool.name.endsWith("_edit_file")
            }
            val childTools = (parentPool + searchTools + workspaceTools + effectiveSubOnly)
                .filter { requested.isEmpty() || it.name in requested }
                .map { it.copy(needsApproval = { false }) }
            if (requested.isNotEmpty() && childTools.isEmpty()) {
                dispatchFail(
                    "none of the requested tool names matched; use exact names from your own tool list"
                )
            }

            // Upstream wraps the parent's tools with output truncation when the model
            // could read the spill files (workspace shell + rootfs). Children mirror
            // that: with a shell tool in the pool, oversized outputs park under
            // /tool_outputs and a preview returns inline - search_web stays exempt
            // like upstream (its JSON structure is the deliverable, and the child's
            // report quotes it).
            val canReadToolOutputs = childTools.any { it.name == "workspace_shell" || it.name.endsWith("_shell") }
            val servedTools = if (canReadToolOutputs) childTools.map(::withOutputTruncation) else childTools

            // In restricted mode the model argument is ignored outright - the worker comes
            // from the named sub-agent's definition, never from the model.
            val worker = resolveWorkerModel(
                settings,
                model,
                profile.modelId,
                if (restricted) JsonObject(emptyMap()) else obj,
            )
            Log.i(
                TAG,
                "dispatch: sub-agent=${profile.name} restricted=$restricted shape=$shape model=${worker.displayName} reasoning=${profile.reasoning} steps=${profile.maxSteps} webSearch=${profile.enableWebSearch} workspaces=${profile.workspaceIds.size} tools=${servedTools.map { it.name }}",
            )

            // Slice 1 (AGENT-TALK 3.1): dispatch stops blocking. The child's whole agent loop -
            // the same request, retry and failover wrapper the synchronous dispatch ran - runs
            // detached under the SubAgentRunManager; this call returns the started line and the
            // finish report reaches this conversation as a Notice (running turn: at the next
            // step; idle: the inbox opens a new turn, decision 3).
            val runManager = SubAgentSupport.subAgentRunManager
            val transcriptName = "subagent-${Uuid.random()}.md"
            val conversation = conversationId
                ?: dispatchFail("sub-agent runs need a conversation; dispatch is unavailable here")
            val handle = runManager.start(
                conversationId = conversation,
                profileName = profile.name,
                workerLabel = worker.displayName,
                transcriptPath = "/tool_outputs/$transcriptName",
            ) {
                runChild(settings, profile, brief, shape, servedTools, worker, transcriptName)
            }
            Log.i(
                TAG,
                "dispatch async: task=${handle.id} name=${handle.name} shape=$shape model=${worker.displayName} steps=${profile.maxSteps} tools=${servedTools.map { it.name }}",
            )
            return listOf(
                UIMessagePart.Text(
                    buildString {
                        appendLine("[sub-agent ${handle.name} started, task=${handle.shortId}, worker=${worker.displayName}]")
                        appendLine("[transcript: /tool_outputs/$transcriptName]")
                    }
                )
            )
        },
    )
}

/**
 * The child's whole agent loop - the synchronous dispatch's request + retry + key-failover +
 * fallback sequence - now running detached in the SubAgentRunManager's scope. Returns the
 * outcome shaped for the finish notice; throws only what the manager turns into a "failed"
 * notice (the old synchronous call surfaced such failures to the parent's loop instead).
 */
private suspend fun runChild(
    settings: Settings,
    profile: SubAgentProfile,
    brief: String,
    shape: String,
    servedTools: List<Tool>,
    initialWorker: WorkerModel,
    transcriptName: String,
): SubAgentOutcome {
    var worker = initialWorker
    var provider = SubAgentSupport.providerManager.getProviderByType(worker.providerSetting)
    val systemPrompt = profile.systemPrompt?.takeIf { it.isNotBlank() }
        ?: childSystemPrompt(shape)
    var messages = listOf(
        UIMessage.system(systemPrompt),
        UIMessage.user(brief),
    )
    var final: UIMessage? = null
    var reason: AgentFinishReason? = null
    // Streamed: chunks keep the connection alive, so gateways cannot time out
    // an idle non-streaming call (the 504 class). CHILD_RETRY absorbs the
    // transient rest.
    var keyFailovers = 0
    while (true) {
        final = null
        reason = null
        var partial: UIMessage? = null
        try {
            runAgent(
                AgentRequest(
                    provider = provider,
                    providerSetting = worker.providerSetting,
                    messages = messages,
                    tools = servedTools,
                    stream = true,
                    maxSteps = profile.maxSteps.coerceIn(1, 256),
                    retry = CHILD_RETRY,
                ),
                object : AgentHooks {
                    // Parameter named to match AgentHooks.prepareStep - a mismatch compiles
                    // but breaks any future named-argument call of the hook.
                    override suspend fun prepareStep(messages: List<UIMessage>): StepRequest =
                        StepRequest(
                            messages = messages,
                            params = TextGenerationParams(
                                model = worker.model,
                                temperature = profile.temperature,
                                topP = profile.topP,
                                maxTokens = profile.maxTokens,
                                customHeaders = worker.model.customHeaders,
                                customBody = worker.model.customBodies,
                                reasoningLevel = profile.reasoning,
                            ),
                        ),
                },
            ).collect { event ->
                when (event) {
                    is AgentEvent.MessageUpdated -> partial = event.message
                    // 子代理内部的网络重试：父代理看不到，等下一次 MessageUpdated 带着
                    // 续写的内容更新 partial
                    is AgentEvent.Retrying -> Unit
                    AgentEvent.ReviewingApprovals -> Unit
                    is AgentEvent.Finished -> {
                        final = event.message
                        reason = event.reason
                    }
                }
            }
            break
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            // 和聊天路径同一套规则：429 / 5xx 先换下一个 key 重跑，刚失败的 key 隔离
            // 一个窗口（Preferences 里选，默认 1 小时）；key 轮转用完了再换定义里的
            // fallback 模型（同一模型在另一个 provider 上也算）
            val decision = classifyFailover(
                e,
                quarantineWindowMillis = settings.keyQuarantineMinutes * 60_000L,
            )
            if (decision.step != FailoverStep.NEXT_KEY) throw e
            if (decision.quarantineMillis > 0L) {
                val until = System.currentTimeMillis() + decision.quarantineMillis
                KeyRoulette.lru(SubAgentSupport.appContext).quarantine(worker.providerSetting.id.toString(), until)
                SubAgentSupport.accountManager.quarantineLastAccount(worker.providerSetting.id, until)
            }
            // 失败前已经输出的部分带上：换 key / fallback 模型后接着写（同聊天路径）
            partial?.continuableReply()?.let { reply ->
                messages = if (messages.lastOrNull()?.role == MessageRole.ASSISTANT) {
                    messages.dropLast(1) + reply
                } else {
                    messages + reply
                }
            }
            if (keyFailovers < MAX_KEY_FAILOVERS) {
                keyFailovers++
                Log.w(TAG, "dispatch: worker key swapped, retrying (attempt $keyFailovers)")
            } else {
                val fallback = resolveFallbackWorker(settings, profile, worker) ?: throw e
                worker = fallback
                provider = SubAgentSupport.providerManager.getProviderByType(worker.providerSetting)
                keyFailovers = 0
                Log.w(TAG, "dispatch: worker keys exhausted, switching to fallback ${worker.displayName}")
            }
        }
    }

    val finished = final
    val reportText = finished?.parts
        ?.filterIsInstance<UIMessagePart.Text>()
        ?.joinToString("\n") { it.text }
        ?.takeIf { it.isNotBlank() }
        ?: "(sub-agent produced no text)"
    val steps = finished?.stepCount ?: 0
    val transcriptPath = parkTranscript(
        context = SubAgentSupport.appContext,
        brief = brief,
        shape = shape,
        worker = worker.displayName,
        tools = servedTools.map { it.name },
        reason = reason?.toString() ?: "unknown",
        messages = when {
            finished == null -> messages
            messages.lastOrNull()?.role == MessageRole.ASSISTANT -> messages.dropLast(1) + finished
            else -> messages + finished
        },
        fileName = transcriptName,
    )
    Log.i(TAG, "dispatch done: reason=$reason steps=$steps report=${reportText.length} chars")

    return SubAgentOutcome(
        reason = reason?.toString() ?: "unknown",
        steps = steps,
        workerName = worker.displayName,
        reportText = reportText,
        transcriptPath = transcriptPath,
    )
}

/**
 * Rebuilds the sub-agent-only MCP tool pool for a definition's server set - the same
 * construction as ChatToolFactory's (edit 2), but scoped to the servers the
 * definition names. Invalid tool names are dropped silently here rather than thrown:
 * the child simply does not receive a tool it cannot be granted by name.
 */
private suspend fun buildSubOnlyTools(
    mcpManager: McpManager,
    assistant: Assistant,
    servers: Set<Uuid>,
): List<Tool> =
    mcpManager.getAllAvailableTools(assistant.copy(mcpServers = servers))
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

/**
 * Rebuilds the workspace tool pool for a definition's workspace set (edit 11) through
 * upstream's createWorkspaceTools: the granted workspaces that are READY become the
 * bound list (a workspace whose shell is not READY contributes nothing, matching
 * upstream's gate), and with more than one the tools carry upstream's required
 * `workspace` parameter (the "name#shortid" label), which is also what the approval
 * prompt shows. conversationId enables the background-shell tools; tasks are keyed per
 * conversation and carry their own workspace id, so several workspaces coexist.
 */
private suspend fun buildWorkspaceTools(
    workspaceIds: Set<Uuid>,
    conversationId: Uuid?,
): List<Tool> {
    if (workspaceIds.isEmpty()) return emptyList()
    val repository = SubAgentSupport.workspaceRepository
    val bound = workspaceIds.mapNotNull { id ->
        val workspace = repository.getById(id.toString()) ?: return@mapNotNull null
        if (workspace.shellStatus != WorkspaceShellStatus.READY.name) return@mapNotNull null
        val layout = repository.layout(workspace.id) ?: return@mapNotNull null
        BoundWorkspace(entity = workspace, layout = layout, cwd = null)
    }
    if (bound.isEmpty()) return emptyList()
    return createWorkspaceTools(
        workspaces = bound,
        workspaceRepository = repository,
        conversationId = conversationId,
        backgroundShellManager = SubAgentSupport.backgroundShellManager,
        latestUserMessage = conversationId?.let { cid ->
            val provider: suspend () -> String? = { SubAgentSupport.latestUserText(cid) }
            provider
        },
    )
}

private class WorkerModel(
    val model: Model,
    val providerSetting: ProviderSetting,
) {
    val displayName: String get() = model.displayName.ifBlank { model.modelId }
}

/**
 * Worker resolution (operator decision 2, pure mode): dispatch argument > the named
 * sub-agent's model > fail. No silent fallback to the parent's model - the `self`
 * shortcut was removed because the dispatching model used it to run children on
 * itself (operator report, 2026-12-13). An unresolvable name fails with a readable
 * list so the dispatching agent can retry.
 *
 * Note: the elvis chains live INSIDE each when branch - `branch -> { block } ?: x`
 * does not parse (the block closes the branch, and the parser then demands '->').
 */
private fun resolveWorkerModel(
    settings: Settings,
    fallback: Model,
    configuredWorker: Uuid?,
    input: JsonObject,
): WorkerModel {
    val configured = settings.providers
        .flatMap { it.models }
        .map { it.displayName }
        .filter { it.isNotBlank() }
        .distinct()
        .take(12)
        .joinToString(", ")
    val raw = input["model"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
    val resolved = when {
        raw != null -> {
            val byId = runCatching { Uuid.parse(raw) }.getOrNull()?.let { settings.findModelById(it) }
            byId ?: settings.providers
                .flatMap { it.models }
                .firstOrNull { it.displayName.lowercase() == raw.lowercase() }
                ?: dispatchFail("worker model \"$raw\" not found. Configured models: $configured")
        }

        configuredWorker != null -> settings.findModelById(configuredWorker)
            ?: dispatchFail(
                "the sub-agent's worker model no longer exists; edit it in Settings > Sub Agents"
            )

        else -> dispatchFail(
            "the sub-agent has no worker model; edit it in Settings > Sub Agents. " +
                "Configured models: $configured"
        )
    }
    val providerSetting = resolved.findProvider(settings.providers)
        ?: dispatchFail("worker model \"${resolved.displayName}\" has no provider configured")
    if (!providerSetting.enabled) {
        dispatchFail("the provider of worker model \"${resolved.displayName}\" is disabled")
    }
    return WorkerModel(resolved, providerSetting)
}

/**
 * 工人模型的 fallback：定义里开了 switch 并选了模型时，key 轮转用完（429 / 5xx）之后换到那个
 * 模型再试一次，和助手的模型 fallback 同一条链。模型从整张模型表里挑，所以可以是同一个
 * 模型在另一个 provider 上。已经在这个 fallback 上、模型被删了或它的 provider 没开，
 * 都返回 null（调用方原样抛出，不猜）。
 */
private fun resolveFallbackWorker(
    settings: Settings,
    profile: SubAgentProfile,
    current: WorkerModel,
): WorkerModel? {
    if (!profile.fallbackEnabled) return null
    val fallbackModelId = profile.fallbackModelId ?: return null
    if (fallbackModelId == current.model.id) return null
    val model = settings.findModelById(fallbackModelId) ?: return null
    val providerSetting = model.findProvider(settings.providers) ?: return null
    if (!providerSetting.enabled) return null
    return WorkerModel(model, providerSetting)
}

/**
 * The built-in playbook, used when the sub-agent definition has no custom prompt.
 * A definition prompt REPLACES this entirely.
 *
 * write = a WRITING job (operator request, 2026-12-14): the return-shape reporting
 * rules are bypassed completely - the playbook just says to follow the brief exactly
 * and in full, then end with a receipt. answer/verbatim/full are for OUTPUT/READING
 * jobs (MCP search tools, SSH and local workspaces): the final message is the
 * deliverable in the chosen shape.
 */
private fun childSystemPrompt(shape: String): String = when (shape) {
    "write" -> buildString {
        appendLine("You are a sub-agent executing a WRITING job. The user message is the instruction set - follow it exactly and in full.")
        appendLine("Write every file and run every command the brief specifies, with complete content: never placeholders, never a summary of what you would write.")
        appendLine("The paths and content in the brief are the requirement, not a suggestion.")
        appendLine()
        appendLine("End your final message with a receipt: each path you wrote, and the command(s) you ran.")
        appendLine("If you cannot complete the job, say exactly what failed and why. Never invent content you did not actually write.")
        appendLine("Do not ask questions; there is no one to answer them.")
    }
    else -> buildString {
        appendLine("You are a sub-agent. You were dispatched with ONE job, stated in the user message. Do exactly that job and nothing else.")
        appendLine("Your final message is not conversation - it is the entire deliverable returned to the dispatching agent.")
        appendLine()
        appendLine("Return shape for this dispatch: $shape")
        when (shape) {
            "full" -> appendLine("- Return the complete requested content as your final message, exactly as it exists, with no commentary before or after it.")
            "verbatim" -> appendLine("- Quote the located block(s) exactly. Precede each quote with its file path and line range. Do not interpret, summarize, or fix anything.")
            else -> appendLine("- Answer the question. Every factual claim must carry the verbatim line(s) it came from, cited as file:line or tool name. No padding, no preamble.")
        }
        appendLine()
        appendLine("Rules:")
        appendLine("- This is a READ dispatch: do not create, modify, or delete anything - read, search, and quote only. If the job turns out to need a write, stop and say so; the dispatcher will re-send it as a write job.")
        appendLine("- If you cannot complete the job, say exactly what failed and why. Never invent content you did not actually read.")
        appendLine("- Do not ask questions; there is no one to answer them.")
    }
}

private fun parkTranscript(
    context: Context,
    brief: String,
    shape: String,
    worker: String,
    tools: List<String>,
    reason: String,
    messages: List<UIMessage>,
    fileName: String,
): String {
    val dir = File(context.filesDir, FileFolders.TOOL_OUTPUTS).apply { mkdirs() }
    val file = File(dir, fileName)
    val body = buildString {
        appendLine("# sub-agent transcript")
        appendLine()
        appendLine("- worker: $worker")
        appendLine("- return shape: $shape")
        appendLine("- finish: $reason")
        appendLine("- tools granted: ${tools.joinToString(", ").ifEmpty { "(none)" }}")
        appendLine()
        appendLine("## brief")
        appendLine()
        appendLine(brief)
        appendLine()
        appendLine("## messages")
        messages.forEach { message ->
            appendLine()
            appendLine("### ${message.role}")
            message.parts.forEach { part ->
                when (part) {
                    is UIMessagePart.Text -> appendLine(part.text)
                    is UIMessagePart.Tool -> {
                        appendLine("- tool call: ${part.toolName}(${part.input})")
                        part.output.filterIsInstance<UIMessagePart.Text>().forEach { o ->
                            appendLine("- output: ${o.text}")
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
    file.writeText(body)
    return "/tool_outputs/${file.name}"
}

/**
 * Mirrors ChatToolFactory's output truncation for the child pool (V2-BACKLOG item 2's
 * truncation follow-up): tool results over 32KB of text are parked under /tool_outputs
 * and a 4KB preview returns inline, so one giant read cannot eat the child's whole
 * context. Only armed when the child actually has a shell tool to read the spill
 * files with; search_web is exempt like upstream (its JSON structure is the
 * deliverable).
 */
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
    val fullText = textParts.joinToString("\n") { it.text }
    val outputDir = File(SubAgentSupport.appContext.filesDir, FileFolders.TOOL_OUTPUTS).apply { mkdirs() }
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

/**
 * Refusals from inside the dispatch (bad arguments, unknown worker model, sub-agent
 * not enabled) become the tool's error output via the agent loop's catch, which
 * prefixes the message and keeps it readable for the dispatching agent.
 */
private fun dispatchFail(message: String): Nothing = throw IllegalStateException(message)

private object SubAgentSupport : KoinComponent {
    val subAgentRunManager: SubAgentRunManager by lazy { get() }
    val providerManager: ProviderManager by lazy { get() }
    val mcpManager: McpManager by lazy { get() }
    val appContext: Context by lazy { get() }
    val workspaceRepository: WorkspaceRepository by lazy { get() }
    val backgroundShellManager: BackgroundShellManager by lazy { get() }
    val conversationRepository: ConversationRepository by lazy { get() }
    val accountManager: ProviderAccountManager by lazy { get() }

    /** The latest user message's text — the topic half of the workspace retrieval query. */
    suspend fun latestUserText(conversationId: Uuid): String? =
        conversationRepository.getConversationById(conversationId)
            ?.currentMessages
            ?.lastOrNull { it.role == MessageRole.USER }
            ?.toText()

    /**
     * Capture dir in the app's EXTERNAL files dir, so termux (with storage access)
     * can pull it without root: /sdcard/Android/data/dev.aistack/files/
     */
    fun captureDirectory(): String {
        val context = appContext
        val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, "compat-capture")
        dir.mkdirs()
        return dir.absolutePath
    }
}
