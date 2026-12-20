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
        require(params.input.isNotEmpty()) { "Embedding input cannot be empty" }
        val name = LitertModelStore.nameOf(params.model.modelId)
            ?: error("Not a local LiteRT model: ${params.model.modelId}")
        val file = LitertModelStore.resolve(context, name)
            ?: error("LiteRT model file not found: $name")
        val prefix = if (params.inputType == "query") QUERY_PREFIX else DOCUMENT_PREFIX
        val engine = engineFor(file)
        Log.i(
            TAG,
            "embedding ${params.input.size} inputs (type=${params.inputType}, maxChars=${params.input.maxOf { it.length }}): ${file.name}",
        )
        val embeddings = params.input.mapIndexed { index, text ->
            val response = embedOne(engine, prefix + text)
            if (index == 0 || (index + 1) % 8 == 0 || index + 1 == params.input.size) {
                Log.i(TAG, "embedding ${index + 1}/${params.input.size} ok (dims=${response.embedding.size})")
            }
            response.embedding.toList()
        }
        EmbeddingGenerationResult(model = params.model.modelId, embeddings = embeddings)
    }

    /**
     * One text through the engine. The engine refuses inputs longer than its largest loaded
     * signature (the bundle's metadata caps it at 1024 tokens unless [MAX_INPUT_TOKENS] says
     * otherwise, and a dense 2000-char chunk can still pass that); the error names both token
     * counts, so trim the text proportionally and retry instead of failing the whole build.
     */
    private fun embedOne(engine: EmbeddingEngine, text: String): EmbeddingResponse {
        var current = text
        var lastError: Throwable? = null
        repeat(4) {
            try {
                return engine.computeEmbedding(
                    listOf(InputData.Text(current)),
                    EmbeddingOptions(normalize = true),
                )
            } catch (e: Exception) {
                val match = OVERFLOW.find(e.message.orEmpty()) ?: throw e
                val tokens = match.groupValues[1].toInt()
                val max = match.groupValues[2].toInt()
                val keep = ((current.length.toLong() * max * 9) / (tokens * 10L)).toInt().coerceAtLeast(1)
                if (keep >= current.length) throw e
                Log.i(TAG, "embedding input over $max tokens ($tokens); trimming ${current.length} -> $keep chars")
                lastError = e
                current = current.take(keep)
            }
        }
        throw lastError ?: error("embedding failed")
    }

    private val engines = ConcurrentHashMap<String, EmbeddingEngine>()

    private fun engineFor(file: File): EmbeddingEngine {
        val key = "${file.name}|${file.lastModified()}|${file.length()}"
        engines[key]?.let { return it }
        synchronized(engines) {
            engines[key]?.let { return it }
            // A re-imported file leaves an engine on the old key; close it before replacing.
            engines.keys
                .filter { it.startsWith("${file.name}|") }
                .forEach { stale -> engines.remove(stale)?.let { runCatching { it.close() } } }
            val engine = createEngine(file)
            engines[key] = engine
            return engine
        }
    }

    private fun createEngine(file: File): EmbeddingEngine {
        val nativeDir = context.applicationInfo.nativeLibraryDir
        // The bundle's metadata caps the text encoder at 1024 tokens unless maxInputLength
        // overrides it (its graphs go up to 8192; 2048 covers every 2000-char chunk bar the
        // densest ones, which embedOne trims). Try NPU with the override, NPU without (a
        // bundle without a 2048 signature would reject the override), then CPU the same way.
        val base = { backend: Backend, maxInput: Int? ->
            EmbeddingEngineConfig(
                modelPath = file.absolutePath,
                backend = backend,
                cacheDir = context.cacheDir.path,
                maxInputLength = maxInput,
            )
        }
        val attempts = buildList {
            if (!nativeDir.isNullOrEmpty()) {
                add("NPU" to base(Backend.NPU(nativeLibraryDir = nativeDir), MAX_INPUT_TOKENS))
                add("NPU" to base(Backend.NPU(nativeLibraryDir = nativeDir), null))
            }
            add("CPU" to base(Backend.CPU(), MAX_INPUT_TOKENS))
            add("CPU" to base(Backend.CPU(), null))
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
        private const val MAX_INPUT_TOKENS = 2048
        private val OVERFLOW = Regex(
            "Input sequence length \\((\\d+)\\) exceeds maximum supported signature length \\((\\d+)\\)"
        )
    }
}
