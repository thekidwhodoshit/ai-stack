package me.rerere.rikkahub.data.sync

import android.content.Context
import androidx.core.app.NotificationCompat
import me.rerere.rikkahub.AUTO_BACKUP_NOTIFICATION_CHANNEL_ID
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.datastore.AutoBackupDestination
import me.rerere.rikkahub.utils.cancelNotification
import me.rerere.rikkahub.utils.sendNotification

/**
 * 自动备份连续失败的通知：到阈值发一条，下一次成功（或关掉自动备份）时撤掉。
 *
 * 没有通知权限时 [sendNotification] 直接返回 false，不崩。
 */
object AutoBackupNotifier {
    const val NOTIFICATION_ID = 2010

    fun notifyFailure(
        context: Context,
        failures: Int,
        destination: AutoBackupDestination,
        message: String,
    ) {
        val destinationLabel = context.getString(
            when (destination) {
                AutoBackupDestination.WEBDAV -> R.string.backup_page_auto_backup_destination_webdav
                AutoBackupDestination.S3 -> R.string.backup_page_auto_backup_destination_s3
                AutoBackupDestination.LOCAL -> R.string.backup_page_auto_backup_destination_local
            }
        )
        context.sendNotification(
            channelId = AUTO_BACKUP_NOTIFICATION_CHANNEL_ID,
            notificationId = NOTIFICATION_ID,
        ) {
            title = context.getString(R.string.auto_backup_notification_failed_title)
            content = context.getString(
                R.string.auto_backup_notification_failed_content,
                failures,
                destinationLabel,
                message,
            )
            autoCancel = true
            useDefaults = true
            useBigTextStyle = true
            category = NotificationCompat.CATEGORY_ERROR
        }
    }

    fun cancel(context: Context) {
        context.cancelNotification(NOTIFICATION_ID)
    }
}
