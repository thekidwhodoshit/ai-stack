package me.rerere.ai.provider.providers.litert

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FilterInputStream
import java.io.InputStream

/**
 * `.litertlm` embedding model bundles for [LitertLocalProvider], kept app-side under
 * `filesDir/litert-models/`. `Model.modelId` is `litert:<file name>` ([modelId]).
 *
 * There is one built-in model — EmbeddingGemma 2 270m, the SM8550 NPU bundle
 * (litert-community/embeddinggemma-2-text-270m-litert-lm, Apache-2.0) — and the app
 * downloads it itself when the workspace retrieval uses it, after asking the user
 * ([downloadEmbeddingModel]; the caller shows the confirmation).
 */
object LitertModelStore {
    const val PREFIX = "litert:"
    private const val DIR_NAME = "litert-models"
    private const val EXTENSION = ".litertlm"

    /** 内置的本机嵌入模型: EmbeddingGemma 2 270m 的 Qualcomm SM8550 NPU 模型包 (Apache-2.0)。 */
    const val EMBEDDING_NAME = "embeddinggemma-2-text-270m_Qualcomm_SM8550.litertlm"
    const val EMBEDDING_URL =
        "https://huggingface.co/litert-community/embeddinggemma-2-text-270m-litert-lm/resolve/main/$EMBEDDING_NAME"
    const val EMBEDDING_BYTES = 207_896_576L

    fun dir(context: Context): File = File(context.filesDir, DIR_NAME).apply { mkdirs() }

    fun list(context: Context): List<File> =
        dir(context).listFiles { file -> file.isFile && file.name.endsWith(EXTENSION) }
            ?.sortedBy { it.name.lowercase() }
            .orEmpty()

    fun resolve(context: Context, name: String): File? =
        File(dir(context), name).takeIf { it.isFile && it.length() > 0L }

    fun modelId(name: String): String = PREFIX + name

    fun nameOf(modelId: String): String? =
        modelId.takeIf { it.startsWith(PREFIX) }?.removePrefix(PREFIX)?.takeIf { it.isNotBlank() }

    fun hasEmbeddingModel(context: Context): Boolean = resolve(context, EMBEDDING_NAME) != null

    /**
     * Downloads the built-in embedding model into the store (partial file, then rename) and
     * reports progress 0..1. Throws on HTTP failures or a short body and removes the partial
     * file so a retry starts clean.
     */
    suspend fun downloadEmbeddingModel(
        context: Context,
        client: OkHttpClient,
        onProgress: (Float) -> Unit = {},
    ): File = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(EMBEDDING_URL).get().build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("Download failed: HTTP ${response.code}")
                val body = response.body
                val total = body.contentLength().takeIf { it > 0L } ?: EMBEDDING_BYTES
                var read = 0L
                val counting = object : FilterInputStream(body.byteStream()) {
                    override fun read(b: ByteArray, off: Int, len: Int): Int {
                        val n = super.read(b, off, len)
                        if (n > 0) {
                            read += n
                            try {
                                onProgress((read.toFloat() / total).coerceIn(0f, 1f))
                            } catch (_: Exception) {
                            }
                        }
                        return n
                    }
                }
                val file = importModel(context, EMBEDDING_NAME, counting)
                if (file.length() != EMBEDDING_BYTES) {
                    file.delete()
                    error("Download incomplete: ${file.length()} of $EMBEDDING_BYTES bytes")
                }
                file
            }
        } catch (error: Throwable) {
            File(dir(context), "$EMBEDDING_NAME.partial").delete()
            throw error
        }
    }

    /** Copies [input] into the store under [fileName] (`.litertlm` appended when missing). */
    fun importModel(context: Context, fileName: String, input: InputStream): File {
        val safe = fileName.replace('/', '_').replace('\\', '_').trim()
            .ifEmpty { "model$EXTENSION" }
            .let { if (it.endsWith(EXTENSION)) it else it + EXTENSION }
        val target = File(dir(context), safe)
        val partial = File(dir(context), "$safe.partial")
        partial.delete()
        input.use { source -> partial.outputStream().use { sink -> source.copyTo(sink) } }
        if (target.exists()) target.delete()
        if (!partial.renameTo(target)) {
            partial.copyTo(target, overwrite = true)
            partial.delete()
        }
        return target
    }

    fun delete(context: Context, name: String): Boolean = File(dir(context), name).delete()

    /**
     * Removes every file in the store that is not the built-in embedding bundle: stale
     * `.litertlm` files from earlier experiments and leftover `.partial` downloads. The only
     * model the app references is [EMBEDDING_NAME]; anything else is dead weight (the bundles
     * are ~200 MB each). Returns the names it deleted.
     */
    fun sweepUnreferenced(context: Context): List<String> {
        val removed = ArrayList<String>()
        dir(context).listFiles()?.forEach { file ->
            if (file.isFile && file.name != EMBEDDING_NAME && file.delete()) {
                removed.add(file.name)
            }
        }
        return removed
    }
}
