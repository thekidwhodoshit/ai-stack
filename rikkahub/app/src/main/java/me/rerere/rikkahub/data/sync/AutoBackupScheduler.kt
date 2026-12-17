package me.rerere.rikkahub.data.sync

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import me.rerere.rikkahub.AppScope
import me.rerere.rikkahub.data.datastore.AutoBackupConfig
import me.rerere.rikkahub.data.datastore.SettingsStore
import java.util.concurrent.TimeUnit

private const val TAG = "AutoBackupScheduler"

/**
 * 按设置里的自动备份开关, 挂上或撤掉定时任务。
 *
 * 任务由 WorkManager 持久化, 设备重启后系统自己会恢复, 所以这里只在设置变化时对齐一次。
 * 用 UPDATE 而不是 CANCEL_AND_REENQUEUE: 前者保留原来的排期起点, 每次进程启动重新对齐
 * 不会把计时器清零; 后者会让"应用开得勤就永远轮不到备份"。
 */
class AutoBackupScheduler(
    private val context: Context,
    private val settingsStore: SettingsStore,
    private val appScope: AppScope,
) {
    init {
        appScope.launch {
            settingsStore.settingsFlow
                .map { it.backupReminderConfig.autoBackup }
                .distinctUntilChanged()
                .collect { apply(it) }
        }
    }

    private fun apply(auto: AutoBackupConfig) {
        val workManager = WorkManager.getInstance(context)
        if (!auto.enabled) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }
        // WorkManager 的周期下限是 15 分钟, 这里至少 6 小时; 存坏的旧值也按 6 小时算。
        // 周期要的是 Long, Int 变量不能隐式转过去。
        val hours = auto.intervalHours.coerceAtLeast(MIN_INTERVAL_HOURS).toLong()
        val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(
            hours,
            TimeUnit.HOURS,
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .build()
        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
        Log.i(TAG, "auto backup scheduled: every ${hours}h to ${auto.destination}")
    }

    companion object {
        const val WORK_NAME = "auto_backup"
        const val MIN_INTERVAL_HOURS = 6
    }
}
