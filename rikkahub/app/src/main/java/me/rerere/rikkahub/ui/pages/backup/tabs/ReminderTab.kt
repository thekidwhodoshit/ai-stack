package me.rerere.rikkahub.ui.pages.backup.tabs

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Clock01
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.datastore.AutoBackupConfig
import me.rerere.rikkahub.data.datastore.AutoBackupDestination
import me.rerere.rikkahub.data.datastore.BackupReminderConfig
import me.rerere.rikkahub.data.sync.LocalBackupStore
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.CardGroupIcon
import me.rerere.rikkahub.ui.components.ui.CardGroupValue
import me.rerere.rikkahub.ui.components.ui.ConnectedChoiceButtons
import me.rerere.rikkahub.ui.components.ui.ConnectedChoiceLabel
import me.rerere.rikkahub.ui.components.ui.switchItem
import me.rerere.rikkahub.ui.pages.backup.BackupVM
import me.rerere.rikkahub.utils.toLocalDateTime
import java.time.Instant

private val ReminderIntervals = listOf(1, 3, 7, 14, 30)

// 自动备份的周期: 6 小时 / 每天 / 每周
private val AutoBackupIntervals = listOf(6, 24, 168)

// 本地文件夹里保留的份数
private val LocalKeepOptions = listOf(3, 5, 10, 20)

@Composable
fun ReminderTab(vm: BackupVM) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val config = settings.backupReminderConfig
    val context = LocalContext.current
    // 本地自动备份的文件夹选择器。授权要持久化，重启后 Worker 才写得进去。
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            // 授权失败也是重启后 Worker 写不进去、日志里看得到；结果丢弃要写明，编译器才不报
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }.let { }
            vm.updateSettings { latest ->
                latest.copy(
                    backupReminderConfig = latest.backupReminderConfig.copy(
                        autoBackup = latest.backupReminderConfig.autoBackup.copy(
                            localFolderUri = uri.toString(),
                        )
                    )
                )
            }
        }
    }

    fun updateConfig(update: BackupReminderConfig) {
        vm.updateSettings { it.copy(backupReminderConfig = update) }
    }

    fun updateAutoBackup(update: AutoBackupConfig) {
        updateConfig(config.copy(autoBackup = update))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CardGroup {
            switchItem(
                checked = config.enabled,
                onCheckedChange = { updateConfig(config.copy(enabled = it)) },
                headlineContent = { Text(stringResource(R.string.backup_page_reminder_enable)) },
            )

            if (config.enabled) {
                formItem(
                    headlineContent = { Text(stringResource(R.string.backup_page_reminder_interval)) },
                    trailingContent = {
                        CardGroupValue(
                            stringResource(R.string.backup_page_reminder_interval_days, config.intervalDays)
                        )
                    },
                ) {
                    // 五个按钮并排，按钮里只放数字，带单位的完整取值显示在标题行右侧
                    ConnectedChoiceButtons(
                        options = ReminderIntervals,
                        selected = config.intervalDays,
                        onSelect = { updateConfig(config.copy(intervalDays = it)) },
                    ) { days, selected ->
                        ConnectedChoiceLabel(text = days.toString(), selected = selected)
                    }
                }

                item(
                    headlineContent = {
                        Text(
                            if (config.lastBackupTime == 0L) {
                                stringResource(R.string.backup_page_reminder_no_record)
                            } else {
                                stringResource(
                                    R.string.backup_page_reminder_last_time,
                                    Instant.ofEpochMilli(config.lastBackupTime).toLocalDateTime()
                                )
                            }
                        )
                    },
                    leadingContent = { CardGroupIcon(HugeIcons.Clock01) },
                )
            }
        }

        CardGroup(
            title = { Text(stringResource(R.string.backup_page_auto_backup_title)) }
        ) {
            switchItem(
                checked = config.autoBackup.enabled,
                onCheckedChange = { updateAutoBackup(config.autoBackup.copy(enabled = it)) },
                headlineContent = { Text(stringResource(R.string.backup_page_auto_backup_enable)) },
            )

            if (config.autoBackup.enabled) {
                formItem(
                    headlineContent = { Text(stringResource(R.string.backup_page_auto_backup_destination)) },
                    trailingContent = {
                        CardGroupValue(
                            stringResource(autoBackupDestinationLabel(config.autoBackup.destination))
                        )
                    },
                ) {
                    ConnectedChoiceButtons(
                        options = AutoBackupDestination.entries,
                        selected = config.autoBackup.destination,
                        onSelect = { updateAutoBackup(config.autoBackup.copy(destination = it)) },
                    ) { destination, selected ->
                        ConnectedChoiceLabel(
                            text = stringResource(autoBackupDestinationLabel(destination)),
                            selected = selected,
                        )
                    }
                }

                if (config.autoBackup.destination == AutoBackupDestination.LOCAL) {
                    item(
                        onClick = { folderPicker.launch(null) },
                        headlineContent = { Text(stringResource(R.string.backup_page_auto_backup_local_folder)) },
                        supportingContent = {
                            Text(
                                config.autoBackup.localFolderUri?.let { uri ->
                                    LocalBackupStore.folderLabel(Uri.parse(uri))
                                } ?: stringResource(R.string.backup_page_auto_backup_local_folder_none)
                            )
                        },
                    )

                    formItem(
                        headlineContent = { Text(stringResource(R.string.backup_page_auto_backup_local_keep)) },
                        trailingContent = { CardGroupValue(config.autoBackup.localKeepCount.toString()) },
                    ) {
                        ConnectedChoiceButtons(
                            options = LocalKeepOptions,
                            selected = config.autoBackup.localKeepCount,
                            onSelect = { updateAutoBackup(config.autoBackup.copy(localKeepCount = it)) },
                        ) { count, selected ->
                            ConnectedChoiceLabel(text = count.toString(), selected = selected)
                        }
                    }
                }

                formItem(
                    headlineContent = { Text(stringResource(R.string.backup_page_auto_backup_interval)) },
                    trailingContent = {
                        CardGroupValue(
                            stringResource(autoBackupIntervalLabel(config.autoBackup.intervalHours))
                        )
                    },
                ) {
                    ConnectedChoiceButtons(
                        options = AutoBackupIntervals,
                        selected = config.autoBackup.intervalHours,
                        onSelect = { updateAutoBackup(config.autoBackup.copy(intervalHours = it)) },
                    ) { hours, selected ->
                        ConnectedChoiceLabel(
                            text = stringResource(autoBackupIntervalLabel(hours)),
                            selected = selected,
                        )
                    }
                }

                item(
                    headlineContent = {
                        Text(
                            if (config.autoBackup.lastBackupTime == 0L) {
                                stringResource(R.string.backup_page_auto_backup_no_record)
                            } else {
                                stringResource(
                                    R.string.backup_page_auto_backup_last_time,
                                    Instant.ofEpochMilli(config.autoBackup.lastBackupTime).toLocalDateTime()
                                )
                            }
                        )
                    },
                    leadingContent = { CardGroupIcon(HugeIcons.Clock01) },
                )
            }
        }
    }
}

private fun autoBackupDestinationLabel(destination: AutoBackupDestination): Int = when (destination) {
    AutoBackupDestination.WEBDAV -> R.string.backup_page_auto_backup_destination_webdav
    AutoBackupDestination.S3 -> R.string.backup_page_auto_backup_destination_s3
    AutoBackupDestination.LOCAL -> R.string.backup_page_auto_backup_destination_local
}

private fun autoBackupIntervalLabel(hours: Int): Int = when (hours) {
    6 -> R.string.backup_page_auto_backup_every_6h
    168 -> R.string.backup_page_auto_backup_every_weekly
    else -> R.string.backup_page_auto_backup_every_daily
}
