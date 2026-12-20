package me.rerere.llamacpp

import kotlin.math.sqrt

/**
 * Embedding handle on the bundled llama.cpp runtime (CPU, and Hexagon HTP if the HTP device
 * registers; OpenCL is not built into the APK): loads a
 * GGUF embedding model and returns pooled, L2-normalized vectors.
 *
 * The native side mirrors llama.cpp's examples/embedding: tokenize with the model's special
 * tokens, one sequence per text, llama_process (decode() falls back to encode() for
 * encoder-only models such as nomic-bert), then llama_get_embeddings_seq with the context's
 * pooling (mean for nomic-embed, cls for BERT-class models). GGUF vectors are not unit norm,
 * so [embed] normalizes client-side — the app's cosine math assumes unit vectors.
 *
 * [gpuLayers] offloads the model to an accelerator; [device] picks it by name substring
 * ("HTP" for the Hexagon NPU, "GPUOpenCL" for Adreno; empty = no device override, CPU).
 * 0 gpu layers keeps everything on the CPU regardless.
 */
class LlamaCppEmbedder(
    modelPath: String,
    threads: Int = Runtime.getRuntime().availableProcessors().coerceIn(2, 6),
    gpuLayers: Int = 0,
    contextSize: Int = DEFAULT_CONTEXT_SIZE,
    pooling: Int = POOLING_UNSPECIFIED,
    device: String = "",
) : AutoCloseable {
    private var handle: Long = LlamaCppJni.nativeEmbedderCreate(
        modelPath = modelPath,
        threads = threads,
        gpuLayers = gpuLayers,
        contextSize = contextSize,
        pooling = pooling,
        device = device,
    )

    init {
        check(handle != 0L) { "failed to load embedding model: $modelPath" }
    }

    /** Output width of the pooled embedding (768 for nomic-embed-text-v1.5). */
    val dimensions: Int
        get() = LlamaCppJni.nativeEmbedderDimensions(handle)

    /** Context size actually allocated by llama.cpp. */
    val contextSize: Int
        get() = LlamaCppJni.nativeEmbedderContextSize(handle)

    /** Embeds one text; returns an L2-normalized vector of [dimensions] floats. */
    fun embed(text: String): FloatArray {
        check(handle != 0L) { "embedder is closed" }
        val raw = LlamaCppJni.nativeEmbedText(handle, text)
            ?: error("embedding failed (see logcat tag LlamaCppJni)")
        return normalize(raw)
    }

    override fun close() {
        val current = handle
        if (current != 0L) {
            handle = 0L
            LlamaCppJni.nativeEmbedderFree(current)
        }
    }

    private fun normalize(vector: FloatArray): FloatArray {
        var sum = 0.0
        for (value in vector) sum += value * value
        val norm = sqrt(sum)
        if (norm <= 0.0) return vector
        for (i in vector.indices) vector[i] = (vector[i] / norm).toFloat()
        return vector
    }

    companion object {
        const val DEFAULT_CONTEXT_SIZE = 2048
        const val POOLING_UNSPECIFIED = -1
        const val POOLING_MEAN = 1
        const val POOLING_CLS = 2
        const val POOLING_LAST = 3
    }
}
