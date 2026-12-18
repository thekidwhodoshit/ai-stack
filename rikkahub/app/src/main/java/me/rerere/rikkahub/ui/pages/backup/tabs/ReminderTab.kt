package me.rerere.rikkahub.ui.pages.backup.tabs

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Clock01
import me.rerere.rikkahub.R
import me.rerere.rikkahub.data.datastore.AutoBackupConfig
import me.rerere.rikkahub.data.datastore.AutoBackupDestination
import me.rerere.rikkahub.data.datastore.BackupReminderConfig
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

// 每个目标保留的备份份数
private val BackupKeepOptions = listOf(3, 5, 10, 20)

@Composable
fun ReminderTab(vm: BackupVM) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val config = settings.backupReminderConfig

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

                formItem(
                    headlineContent = { Text(stringResource(R.string.backup_page_auto_backup_keep)) },
                    trailingContent = { CardGroupValue(config.autoBackup.keepCount.toString()) },
                ) {
                    ConnectedChoiceButtons(
                        options = BackupKeepOptions,
                        selected = config.autoBackup.keepCount,
                        onSelect = { updateAutoBackup(config.autoBackup.copy(keepCount = it)) },
                    ) { count, selected ->
                        ConnectedChoiceLabel(text = count.toString(), selected = selected)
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
