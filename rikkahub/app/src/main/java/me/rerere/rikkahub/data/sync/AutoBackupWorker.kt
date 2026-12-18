package me.rerere.rikkahub.data.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import me.rerere.rikkahub.data.datastore.AutoBackupDestination
import me.rerere.rikkahub.data.datastore.SettingsStore
import me.rerere.rikkahub.data.files.FileFolders
import me.rerere.rikkahub.data.sync.webdav.WebDavSync
import java.io.File
import java.io.IOException

private const val TAG = "AutoBackupWorker"

/**
 * 定时备份: 把备份传到设置里配置的 WebDAV 或 S3，或者写到应用自己的本地目录。
 *
 * 走的是手动备份同一条路径 (WebDavSync.backup / S3Sync.backupToS3 / prepareBackupFile),
 * 不另写一份备份逻辑; 备份完把时间写回 autoBackup.lastBackupTime, 备份页上就能看到上次
 * 自动备份的时间。目标没配好 (WebDAV 没填地址 / S3 没填 bucket) 就跳过, 不算失败。
 */
class AutoBackupWorker(
    context: Context,
    params: WorkerParameters,
    private val settingsStore: SettingsStore,
    private val webDavSync: WebDavSync,
    private val s3Sync: S3Sync,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // 冷启动时第一份设置可能还是占位的那份, 等读盘完成再拿
        val settings = settingsStore.awaitLoaded()
        val auto = settings.backupReminderConfig.autoBackup
        if (!auto.enabled) return Result.success()

        return try {
            when (auto.destination) {
                AutoBackupDestination.WEBDAV -> {
                    val config = settings.webDavConfig
                    if (config.url.isBlank()) {
                        Log.w(TAG, "auto backup skipped: WebDAV url is empty")
                        return Result.success()
                    }
                    webDavSync.backup(config)
                }

                AutoBackupDestination.S3 -> {
                    val config = settings.s3Config
                    if (config.endpoint.isBlank() || config.bucket.isBlank()) {
                        Log.w(TAG, "auto backup skipped: S3 is not configured")
                        return Result.success()
                    }
                    s3Sync.backupToS3(config)
                }

                AutoBackupDestination.LOCAL -> {
                    // 本地：备份包本身带时间戳（backup_<时间>_随机.zip），原样搬进目录，
                    // 每次自动备份留一份——和 RikkaHub 自己的备份一个做法，不覆盖
                    val file = webDavSync.prepareBackupFile(settings.webDavConfig)
                    val target = File(localBackupDir(applicationContext), file.name)
                    target.parentFile?.mkdirs()
                    if (!file.renameTo(target)) {
                        file.copyTo(target, overwrite = true)
                        file.delete()
                    }
                    Log.i(TAG, "auto backup written to ${target.absolutePath}")
                }
            }
            settingsStore.update { current ->
                current.copy(
                    backupReminderConfig = current.backupReminderConfig.copy(
                        autoBackup = current.backupReminderConfig.autoBackup.copy(
                            lastBackupTime = System.currentTimeMillis()
                        )
                    )
                )
            }
            Result.success()
        } catch (e: IOException) {
            // 网络故障交给 WorkManager 的退避重试; 别的错误重试也没用, 直接失败
            Log.w(TAG, "auto backup failed, retrying later", e)
            Result.retry()
        } catch (e: Exception) {
            Log.e(TAG, "auto backup failed", e)
            Result.failure()
        }
    }

    companion object {
        /** 自动备份写到本地的目录：应用私有目录，每次一份带时间戳的文件。 */
        fun localBackupDir(context: Context): File =
            File(context.filesDir, FileFolders.AUTO_BACKUP)

        /** 本地的自动备份，最新的在前（文件名带时间戳，按名字排就是按时间排）。 */
        fun localBackups(context: Context): List<File> =
            localBackupDir(context).listFiles()
                ?.filter { it.isFile && it.name.startsWith("backup_") && it.name.endsWith(".zip") }
                ?.sortedByDescending { it.name }
                .orEmpty()

        /** 最新的一份本地自动备份。 */
        fun latestLocalBackup(context: Context): File? = localBackups(context).firstOrNull()
    }
}
