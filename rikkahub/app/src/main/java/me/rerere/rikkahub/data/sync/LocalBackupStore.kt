package me.rerere.rikkahub.data.sync

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.io.File
import java.io.FileOutputStream

/**
 * 本地自动备份：用户选的文件夹（SAF tree URI）里的 backup_*.zip。
 *
 * 用平台自带的 DocumentsContract，不引新依赖。和 RikkaHub 自己的备份一样按文件名
 * 带时间戳存，每次一份，不覆盖。
 */
object LocalBackupStore {
    private const val PREFIX = "backup_"
    private const val SUFFIX = ".zip"

    /** 文件夹里的自动备份，最新的在前（文件名带时间戳，按名字排就是按时间排）。 */
    fun backups(context: Context, treeUri: Uri): List<Pair<String, Uri>> {
        val resolver = context.contentResolver
        val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return emptyList()
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
        val out = mutableListOf<Pair<String, Uri>>()
        resolver.query(
            childrenUri,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(0) ?: continue
                val name = cursor.getString(1) ?: continue
                if (name.startsWith(PREFIX) && name.endsWith(SUFFIX)) {
                    out += name to DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
                }
            }
        }
        return out.sortedByDescending { it.first }
    }

    /**
     * 把 [source] 写进文件夹（新建一个带 [source] 名字的文档）。写不成返回 null。
     * 授权没了（重装/恢复后旧 folderUri 的持久授权会死）时 createDocument 抛 SecurityException，
     * 以前直接把 AutoBackupWorker 炸掉——这里和别的失败一样返回 null，调用方记一行日志跳过。
     */
    fun write(context: Context, treeUri: Uri, source: File): Uri? = runCatching {
        val resolver = context.contentResolver
        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        val created = DocumentsContract.createDocument(resolver, parentUri, "application/zip", source.name)
            ?: return@runCatching null
        resolver.openOutputStream(created)?.use { out ->
            source.inputStream().use { it.copyTo(out) }
        } ?: return@runCatching null
        created
    }.getOrNull()

    /** 只留最新的 [keep] 份，旧的删掉；返回删掉的数量。删不掉的忽略，不打断备份。 */
    fun prune(context: Context, treeUri: Uri, keep: Int): Int {
        val resolver = context.contentResolver
        val stale = backups(context, treeUri).drop(keep.coerceAtLeast(1))
        return stale.count { (_, uri) ->
            runCatching { DocumentsContract.deleteDocument(resolver, uri) }.getOrDefault(false)
        }
    }

    /** 把文件夹里的一个文档拷成临时文件，交给现有的本地恢复流程。 */
    fun copyToTempFile(context: Context, documentUri: Uri): File {
        val temp = File(context.cacheDir, "temp_auto_restore_${System.currentTimeMillis()}.zip")
        context.contentResolver.openInputStream(documentUri)?.use { input ->
            FileOutputStream(temp).use { out -> input.copyTo(out) }
        } ?: error("Cannot open the automatic backup")
        return temp
    }

    /** 界面上显示文件夹名（tree id 里的路径部分，如 primary:Download → Download）。 */
    fun folderLabel(treeUri: Uri): String =
        runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            ?.substringAfter(':')
            ?.takeIf { it.isNotBlank() }
            ?: treeUri.toString()
}
