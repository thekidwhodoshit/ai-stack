package me.rerere.llamacpp

import android.content.Context
import java.io.File
import java.io.InputStream

/**
 * GGUF models for the local llama.cpp runtime, kept app-side under `filesDir/llama-models/`.
 * A workspace picks one from the Workspace Retrieval card; the value stored in
 * `retrieval_embedding_model` is `local:<file name>` ([modelId]), which WorkspaceVector hands
 * to [LlamaCppEmbedder] instead of the provider embedding call.
 */
object LlamaModelStore {
    const val PREFIX = "local:"
    private const val DIR_NAME = "llama-models"

    fun dir(context: Context): File = File(context.filesDir, DIR_NAME).apply { mkdirs() }

    /** GGUF files in the store, sorted by name. */
    fun list(context: Context): List<File> =
        dir(context).listFiles { file -> file.isFile && file.name.endsWith(".gguf", ignoreCase = true) }
            ?.sortedBy { it.name.lowercase() }
            .orEmpty()

    /** Resolves a bare file name inside the store (no path traversal); null if absent. */
    fun resolve(context: Context, name: String): File? {
        val safe = File(name).name
        if (!safe.endsWith(".gguf", ignoreCase = true)) return null
        return File(dir(context), safe).takeIf { it.isFile }
    }

    fun modelId(name: String): String = PREFIX + name

    fun nameOf(modelId: String): String? =
        if (modelId.startsWith(PREFIX)) modelId.removePrefix(PREFIX).takeIf { it.isNotBlank() } else null

    /**
     * Copies [input] into the store under [fileName] (`.gguf` appended when missing, path
     * components stripped) and returns the stored file; an existing file of that name is
     * replaced.
     */
    fun importModel(context: Context, fileName: String, input: InputStream): File {
        val base = File(fileName.ifBlank { "model.gguf" }).name
        val safe = if (base.endsWith(".gguf", ignoreCase = true)) base else "$base.gguf"
        val target = File(dir(context), safe)
        val temp = File(dir(context), "$safe.part")
        temp.delete()
        input.use { source -> temp.outputStream().use { out -> source.copyTo(out) } }
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
        return target
    }

    fun delete(context: Context, name: String): Boolean =
        resolve(context, name)?.delete() ?: false
}
