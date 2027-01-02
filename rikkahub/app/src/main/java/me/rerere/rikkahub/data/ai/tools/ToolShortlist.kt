package me.rerere.rikkahub.data.ai.tools

import me.rerere.ai.core.Tool
import me.rerere.common.android.Log
import me.rerere.rikkahub.data.datastore.LITERT_EMBEDDING_MODEL_ID
import kotlin.math.min
import kotlin.math.sqrt

private const val TAG = "ToolShortlist"

/**
 * Dynamic tool shortlist (V2-BACKLOG item 12 #2). With many MCP servers enabled the full schema
 * set rides on every request and dilutes the model's tool choice; once the shortlist-eligible
 * set is large, embed the tools' descriptions with the built-in embedding model (the local
 * EmbeddingGemma is the only embedding model — the decision recorded at WorkspaceTools.kt:91) and
 * inject the top [SHORTLIST_SIZE] matches beside the always-on tools instead of the full set.
 *
 * Always-on: the workspace tools (the shell is the working environment, and the retrieval
 * confidence gate's fallback line tells the model to use `workspace_shell rg`, which only works
 * if the tool is there), the document reader (its scope is bound to this turn's attachments),
 * and the sub-agent dispatch tool — whose child pool is built from the FULL list before
 * shortlisting, so children keep every tool.
 *
 * Degrade rules (the retrieval pre-step's rule: a failed lane leaves the old behaviour): a blank
 * query, an eligible set under [ELIGIBLE_THRESHOLD], or any embedding failure all return the
 * input list unchanged. Description vectors are cached — the descriptions of an enabled tool set
 * do not change within a process lifetime, so the NPU cost is one query embedding per generation,
 * the same text the retrieval pre-step embeds.
 */
internal object ToolShortlist {
    internal const val SHORTLIST_SIZE = 6
    internal const val ELIGIBLE_THRESHOLD = 10
    private const val CACHE_MAX = 512

    /** Always-on by name: the workspace environment, this turn's documents, the dispatcher. */
    internal fun isAlwaysOn(name: String): Boolean =
        name.startsWith("workspace_") ||
            name.startsWith(READ_DOCUMENT_TOOL) ||
            name == "dispatch_subagent"

    suspend fun apply(tools: List<Tool>, query: String?): List<Tool> {
        val eligible = tools.filter { !isAlwaysOn(it.name) }
        if (eligible.size < ELIGIBLE_THRESHOLD) return tools
        val text = query?.trim().orEmpty()
        if (text.isEmpty()) return tools
        return runCatching {
            val modelId = LITERT_EMBEDDING_MODEL_ID.toString()
            val queryVector = normalize(
                WorkspaceVector.embedTexts(modelId, listOf(text), inputType = "query").vectors.first(),
            )
            val kept = select(
                eligible.map { tool -> tool to passageVector(modelId, tool) },
                queryVector,
            )
            val dropped = eligible.map { it.name } - kept.map { it.name }.toSet()
            Log.i(
                TAG,
                "shortlist: ${kept.size} of ${eligible.size} eligible beside the always-on tools " +
                    "for \"${text.take(60)}\"; dropped: ${dropped.joinToString(", ")}",
            )
            tools.filter { isAlwaysOn(it.name) } + kept
        }.onFailure { error ->
            Log.i(TAG, "shortlist skipped (${error.message}); the full set ships (${eligible.size} eligible)")
        }.getOrDefault(tools)
    }

    /** Rank the eligible tools by cosine to the query vector, keep the top [SHORTLIST_SIZE]. */
    internal fun select(eligible: List<Pair<Tool, FloatArray>>, queryVector: FloatArray): List<Tool> =
        eligible
            .sortedWith(
                compareByDescending<Pair<Tool, FloatArray>> { cosine(it.second, queryVector) }
                    .thenBy { it.first.name },
            )
            .take(SHORTLIST_SIZE)
            .map { it.first }

    /** L2-normalize a copy; a zero vector (possible from a degenerate embedding) stays as-is. */
    internal fun normalize(vector: FloatArray): FloatArray {
        var sum = 0.0
        for (v in vector) sum += v.toDouble() * v.toDouble()
        val norm = sqrt(sum)
        if (norm <= 0.0) return vector
        val out = FloatArray(vector.size)
        for (i in vector.indices) out[i] = (vector[i] / norm).toFloat()
        return out
    }

    /** Dot of the shared prefix — both sides normalized here, so this is cosine. */
    internal fun cosine(a: FloatArray, b: FloatArray): Double {
        var d = 0.0
        for (i in 0 until min(a.size, b.size)) d += a[i].toDouble() * b[i].toDouble()
        return d
    }

    private val passageCache = HashMap<String, FloatArray>()
    private val passageLock = Any()

    private suspend fun passageVector(modelId: String, tool: Tool): FloatArray {
        val key = "${tool.name}|${tool.description.hashCode()}"
        synchronized(passageLock) { passageCache[key] }?.let { return it }
        // The name carries signal when a server ships a tool without a description.
        val text = "${tool.name}: ${tool.description}".ifBlank { tool.name }
        val vector = normalize(
            WorkspaceVector.embedTexts(modelId, listOf(text), inputType = "passage").vectors.first(),
        )
        synchronized(passageLock) {
            // Descriptions are what the model sends; a change re-embeds under a new key. The map
            // only ever grows by enabled tools, but a config-flipper could churn it — cap it.
            if (passageCache.size >= CACHE_MAX) passageCache.clear()
            passageCache[key] = vector
        }
        return vector
    }
}
