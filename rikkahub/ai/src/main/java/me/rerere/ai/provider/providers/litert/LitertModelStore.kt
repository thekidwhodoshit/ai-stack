package me.rerere.ai.provider.providers.litert

import android.content.Context
import java.io.File
import java.io.InputStream

/**
 * `.litertlm` embedding model bundles for [LitertLocalProvider], kept app-side under
 * `filesDir/litert-models/`. `Model.modelId` is `litert:<file name>` ([modelId]).
 */
object LitertModelStore {
    const val PREFIX = "litert:"
    private const val DIR_NAME = "litert-models"
    private const val EXTENSION = ".litertlm"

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
}
