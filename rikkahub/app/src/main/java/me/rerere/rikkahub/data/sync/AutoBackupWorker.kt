package me.rerere.rikkahub.data.sync

import android.content.Context
import android.net.Uri
import me.rerere.common.android.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import me.rerere.rikkahub.data.datastore.AutoBackupDestination
import me.rerere.rikkahub.data.datastore.SettingsStore
import me.rerere.rikkahub.data.sync.webdav.WebDavSync
import java.io.IOException

private const val TAG = "AutoBackupWorker"

// 连续失败这么多次才发通知，一次网络抖动不打扰人
private const val NOTIFY_AFTER_FAILURES = 3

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
                    // 只留设置里的份数：列表是最新的在前，删失败不影响这次备份
                    val pruned = runCatching {
                        val stale = webDavSync.listBackupFiles(config).drop(auto.keepCount.coerceAtLeast(1))
                        stale.count { item ->
                            runCatching { webDavSync.deleteBackupFile(config, item) }.isSuccess
                        }
                    }.onFailure { Log.w(TAG, "auto backup prune failed", it) }.getOrDefault(0)
                    Log.i(TAG, "auto backup uploaded to WebDAV, pruned $pruned old file(s)")
                }

                AutoBackupDestination.S3 -> {
                    val config = settings.s3Config
                    if (config.endpoint.isBlank() || config.bucket.isBlank()) {
                        Log.w(TAG, "auto backup skipped: S3 is not configured")
                        return Result.success()
                    }
                    s3Sync.backupToS3(config)
                    // 只留设置里的份数：列表是最新的在前，删失败不影响这次备份
                    val pruned = runCatching {
                        val stale = s3Sync.listBackupFiles(config).drop(auto.keepCount.coerceAtLeast(1))
                        stale.count { item ->
                            runCatching { s3Sync.deleteS3BackupFile(config, item) }.isSuccess
                        }
                    }.onFailure { Log.w(TAG, "auto backup prune failed", it) }.getOrDefault(0)
                    Log.i(TAG, "auto backup uploaded to S3, pruned $pruned old file(s)")
                }

                AutoBackupDestination.LOCAL -> {
                    // 本地：写到用户在设置里选的文件夹（SAF tree URI）；没选就跳过
                    val folderUri = auto.localFolderUri
                    if (folderUri.isNullOrBlank()) {
                        Log.w(TAG, "auto backup skipped: no local folder chosen")
                        return Result.success()
                    }
                    val file = webDavSync.prepareBackupFile(settings.webDavConfig)
                    val written = LocalBackupStore.write(
                        context = applicationContext,
                        treeUri = Uri.parse(folderUri),
                        source = file,
                    )
                    file.delete()
                    if (written == null) {
                        Log.w(TAG, "auto backup skipped: the local folder is not writable")
                        return Result.success()
                    }
                    // 只留设置里的份数：每次写完 prune 一遍，删失败不影响这次备份
                    val treeUri = Uri.parse(folderUri)
                    val pruned = runCatching {
                        LocalBackupStore.prune(applicationContext, treeUri, auto.keepCount)
                    }.onFailure { Log.w(TAG, "auto backup prune failed", it) }.getOrDefault(0)
                    Log.i(TAG, "auto backup written to $written, pruned $pruned old file(s)")
                }
            }
            settingsStore.update { current ->
                current.copy(
                    backupReminderConfig = current.backupReminderConfig.copy(
                        autoBackup = current.backupReminderConfig.autoBackup.copy(
                            lastBackupTime = System.currentTimeMillis(),
                            consecutiveFailures = 0,
                        )
                    )
                )
            }
            // 备份回来了：连续失败的通知撤掉
            AutoBackupNotifier.cancel(applicationContext)
            Result.success()
        } catch (e: IOException) {
            // 网络故障交给 WorkManager 的退避重试; 别的错误重试也没用, 直接失败
            Log.w(TAG, "auto backup failed, retrying later", e)
            recordFailure(auto.destination, e)
            Result.retry()
        } catch (e: Exception) {
            Log.e(TAG, "auto backup failed", e)
            recordFailure(auto.destination, e)
            Result.failure()
        }
    }

    /** 记一次连续失败；到阈值发通知提醒，不再只是静默重试。 */
    private suspend fun recordFailure(destination: AutoBackupDestination, error: Throwable) {
        var failures = 0
        settingsStore.update { current ->
            val next = current.backupReminderConfig.autoBackup.consecutiveFailures + 1
            failures = next
            current.copy(
                backupReminderConfig = current.backupReminderConfig.copy(
                    autoBackup = current.backupReminderConfig.autoBackup.copy(
                        consecutiveFailures = next,
                    )
                )
            )
        }
        if (failures >= NOTIFY_AFTER_FAILURES) {
            AutoBackupNotifier.notifyFailure(
                context = applicationContext,
                failures = failures,
                destination = destination,
                message = error.message ?: error.javaClass.simpleName,
            )
        }
    }

}
