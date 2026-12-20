package me.rerere.ai.provider.providers.litert

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.EmbeddingEngine
import com.google.ai.edge.litertlm.EmbeddingEngineConfig
import com.google.ai.edge.litertlm.EmbeddingOptions
import com.google.ai.edge.litertlm.EmbeddingResponse
import com.google.ai.edge.litertlm.InputData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import me.rerere.ai.provider.EmbeddingGenerationParams
import me.rerere.ai.provider.EmbeddingGenerationResult
import me.rerere.ai.provider.Model
import me.rerere.ai.provider.Provider
import me.rerere.ai.provider.ProviderSetting
import me.rerere.ai.provider.TextGenerationParams
import me.rerere.ai.provider.TextGenerationResult
import me.rerere.ai.ui.StreamChunk
import me.rerere.ai.ui.UIMessage
import me.rerere.common.android.Log
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

private const val TAG = "LitertLocalProvider"

/**
 * Local embedding provider: runs EmbeddingGemma 2 `.litertlm` bundles through LiteRT-LM's
 * [EmbeddingEngine] on the Hexagon NPU when the Qualcomm NPU runtime is bundled in the APK
 * (`Backend.NPU(nativeLibraryDir)` — the litert-npu-runtime-qualcomm plugins come from the
 * `litert-npu-runtime-qualcomm` AAR, the QNN HTP files from the workflow), falling back to the
 * CPU when NPU init fails.
 *
 * Embeddings only: the chat methods throw. `Model.modelId` is `litert:<file name>` under
 * `filesDir/litert-models/` ([LitertModelStore]). EmbeddingGemma 2 wants a task prefix before
 * the text — `task: search result | query: ` for queries, `title: none | text: ` for indexed
 * documents — which [EmbeddingGenerationParams.inputType] selects.
 */
class LitertLocalProvider(private val context: Context) : Provider<ProviderSetting.LiteRtLocal> {

    override suspend fun listModels(providerSetting: ProviderSetting.LiteRtLocal): List<Model> =
        providerSetting.models

    override suspend fun generateText(
        providerSetting: ProviderSetting.LiteRtLocal,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): TextGenerationResult = error("The LiteRT local provider only generates embeddings")

    override suspend fun streamText(
        providerSetting: ProviderSetting.LiteRtLocal,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): Flow<StreamChunk> = error("The LiteRT local provider only generates embeddings")

    override suspend fun generateEmbedding(
        providerSetting: ProviderSetting.LiteRtLocal,
        params: EmbeddingGenerationParams,
    ): EmbeddingGenerationResult = withContext(Dispatchers.IO) {
        activeCalls.incrementAndGet()
        try {
            require(params.input.isNotEmpty()) { "Embedding input cannot be empty" }
            val name = LitertModelStore.nameOf(params.model.modelId)
                ?: error("Not a local LiteRT model: ${params.model.modelId}")
            val file = LitertModelStore.resolve(context, name)
                ?: error("LiteRT model file not found: $name")
            val prefix = if (params.inputType == "query") QUERY_PREFIX else DOCUMENT_PREFIX
            val engine = engineFor(file)
            // One native call per batch: computeEmbeddingBatch groups the text-only requests into
            // the bundle's batched encoder signatures (32x...) instead of one NPU invocation per
            // input — the 6000-chunk build took 735 s with per-input calls.
            val requests = params.input.map { listOf(InputData.Text(prefix + it)) }
            var trimmed = 0
            val responses = try {
                engine.computeEmbeddingBatch(requests, EmbeddingOptions(normalize = true, outputSize = OUTPUT_DIMENSIONS))
            } catch (e: Exception) {
                if (!e.message.orEmpty().contains("exceeds maximum supported signature length")) throw e
                // A dense input over the loaded signature rejects the whole batch (overflow
                // strategy kError); fall back to one at a time, trimming what overflows.
                params.input.map { text ->
                    val (response, wasTrimmed) = embedOne(engine, prefix + text)
                    if (wasTrimmed) trimmed++
                    response
                }
            }
            if (trimmed > 0) {
                Log.i(TAG, "embedding: trimmed $trimmed/${params.input.size} inputs to the loaded signature")
            }
            EmbeddingGenerationResult(
                model = params.model.modelId,
                embeddings = responses.map { it.embedding.toList() },
            )
        } finally {
            activeCalls.decrementAndGet()
            closeEnginesIfIdle()
        }
    }

    /**
     * One text through the engine. The engine refuses inputs longer than its largest loaded
     * signature (the bundle loads up to 1024 tokens; a dense 2000-char chunk can pass that);
     * the error names both token counts, so trim the text proportionally and retry. Returns
     * the response and whether the text was trimmed.
     */
    private fun embedOne(engine: EmbeddingEngine, text: String): Pair<EmbeddingResponse, Boolean> {
        var current = text
        var trimmed = false
        var lastError: Throwable? = null
        repeat(4) {
            try {
                return engine.computeEmbedding(
                    listOf(InputData.Text(current)),
                    EmbeddingOptions(normalize = true, outputSize = OUTPUT_DIMENSIONS),
                ) to trimmed
            } catch (e: Exception) {
                val match = OVERFLOW.find(e.message.orEmpty()) ?: throw e
                val tokens = match.groupValues[1].toInt()
                val max = match.groupValues[2].toInt()
                val keep = ((current.length.toLong() * max * 9) / (tokens * 10L)).toInt().coerceAtLeast(1)
                if (keep >= current.length) throw e
                trimmed = true
                lastError = e
                current = current.take(keep)
            }
        }
        throw lastError ?: error("embedding failed")
    }

    private val engines = ConcurrentHashMap<String, EmbeddingEngine>()
    private val activeCalls = AtomicInteger(0)
    private val engineHolds = AtomicInteger(0)

    /**
     * Keeps the loaded engine in memory for a multi-call operation (a whole index build); every
     * call pairs a [releaseEngine]. With no hold the engine is closed as soon as the last
     * generateEmbedding call returns — the model doesn't sit in RAM unused (operator, 2026-12-20).
     */
    fun holdEngine() {
        engineHolds.incrementAndGet()
    }

    fun releaseEngine() {
        engineHolds.decrementAndGet()
        closeEnginesIfIdle()
    }

    private fun closeEnginesIfIdle() {
        if (engineHolds.get() > 0 || activeCalls.get() > 0) return
        synchronized(engines) {
            engines.values.forEach { engine ->
                try {
                    engine.close()
                } catch (_: Exception) {
                }
            }
            engines.clear()
        }
    }

    private fun engineFor(file: File): EmbeddingEngine {
        val key = "${file.name}|${file.lastModified()}|${file.length()}"
        engines[key]?.let { return it }
        synchronized(engines) {
            engines[key]?.let { return it }
            // A re-imported file leaves an engine on the old key; close it before replacing.
            engines.keys
                .filter { it.startsWith("${file.name}|") }
                .forEach { stale ->
                    engines.remove(stale)?.let { engine ->
                        try {
                            engine.close()
                        } catch (_: Exception) {
                        }
                    }
                }
            val engine = createEngine(file)
            engines[key] = engine
            return engine
        }
    }

    private fun createEngine(file: File): EmbeddingEngine {
        val nativeDir = context.applicationInfo.nativeLibraryDir
        // The bundle's EmbeddingMetadata.max_input_length is 1024, so the engine loads only
        // signatures up to 1024 tokens (its graphs go to 8192); passing a larger maxInputLength
        // is rejected ("Requested target capacity (2048) exceeds maximum available signature
        // length (1024)"), so leave it to the metadata default. Try the NPU first, CPU after.
        val base = { backend: Backend ->
            EmbeddingEngineConfig(
                modelPath = file.absolutePath,
                backend = backend,
                cacheDir = context.cacheDir.path,
            )
        }
        val attempts = buildList {
            if (!nativeDir.isNullOrEmpty()) {
                add("NPU" to base(Backend.NPU(nativeLibraryDir = nativeDir)))
            }
            add("CPU" to base(Backend.CPU()))
        }
        var lastError: Throwable? = null
        for ((name, config) in attempts) {
            val result = runCatching { EmbeddingEngine(config).also { it.initialize() } }
            if (result.isSuccess) {
                Log.i(TAG, "embedding engine on $name: ${file.name}")
                return result.getOrThrow()
            }
            lastError = result.exceptionOrNull()
            Log.w(TAG, "embedding engine init failed on $name (${lastError?.message}); trying next")
        }
        throw IllegalStateException("failed to create embedding engine for ${file.name}", lastError)
    }

    companion object {
        private const val QUERY_PREFIX = "task: search result | query: "
        private const val DOCUMENT_PREFIX = "title: none | text: "

        // EmbeddingGemma 2's 768-dim vector is Matryoshka-trained; outputSize truncates it via
        // EmbeddingOptions (the engine re-normalizes when normalize = true) — 256 dims makes the
        // all-files index 3x smaller on disk and in RAM and 3x faster to scan for modest quality
        // loss (operator, 2026-12-20, after the Gemini model survey).
        private const val OUTPUT_DIMENSIONS = 256
        private val OVERFLOW = Regex(
            "Input sequence length \\((\\d+)\\) exceeds maximum supported signature length \\((\\d+)\\)"
        )
    }
}
