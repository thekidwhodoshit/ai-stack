package me.rerere.llamacpp

/** Raw JNI bridge into the bundled llama.cpp libraries (libllamajni.so + the ggml backends). */
internal object LlamaCppJni {
    init {
        System.loadLibrary("llamajni")
    }

    external fun nativeSystemInfo(): String

    external fun nativeEmbedderCreate(
        modelPath: String,
        threads: Int,
        gpuLayers: Int,
        contextSize: Int,
        pooling: Int,
        device: String,
    ): Long

    external fun nativeEmbedderDimensions(handle: Long): Int

    external fun nativeEmbedderContextSize(handle: Long): Int

    external fun nativeEmbedderFree(handle: Long)

    external fun nativeEmbedText(handle: Long, text: String): FloatArray?
}
