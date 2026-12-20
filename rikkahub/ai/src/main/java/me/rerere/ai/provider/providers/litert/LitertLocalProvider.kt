package me.rerere.ai.provider.providers.litert

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.EmbeddingEngine
import com.google.ai.edge.litertlm.EmbeddingEngineConfig
import com.google.ai.edge.litertlm.EmbeddingOptions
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
            val response = engine.computeEmbedding(
                listOf(InputData.Text(prefix + text)),
                EmbeddingOptions(normalize = true),
            )
            if (index == 0 || (index + 1) % 8 == 0 || index + 1 == params.input.size) {
                Log.i(TAG, "embedding ${index + 1}/${params.input.size} ok (dims=${response.embedding.size})")
            }
            response.embedding.toList()
        }
        EmbeddingGenerationResult(model = params.model.modelId, embeddings = embeddings)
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
        if (!nativeDir.isNullOrEmpty()) {
            val npu = runCatching {
                EmbeddingEngine(
                    EmbeddingEngineConfig(
                        modelPath = file.absolutePath,
                        backend = Backend.NPU(nativeLibraryDir = nativeDir),
                        cacheDir = context.cacheDir.path,
                    )
                ).also { engine ->
                    engine.initialize()
                    Log.i(TAG, "embedding engine on NPU: ${file.name}")
                }
            }
            if (npu.isSuccess) return npu.getOrThrow()
            Log.w(
                TAG,
                "NPU init failed for ${file.name} (${npu.exceptionOrNull()?.message}); falling back to CPU",
            )
        }
        val cpu = EmbeddingEngine(
            EmbeddingEngineConfig(
                modelPath = file.absolutePath,
                backend = Backend.CPU(),
                cacheDir = context.cacheDir.path,
            )
        )
        cpu.initialize()
        Log.i(TAG, "embedding engine on CPU: ${file.name}")
        return cpu
    }

    companion object {
        private const val QUERY_PREFIX = "task: search result | query: "
        private const val DOCUMENT_PREFIX = "title: none | text: "
    }
}
