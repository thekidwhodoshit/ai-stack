package me.rerere.rikkahub.ui.components.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Cancel01
import me.rerere.hugeicons.stroke.Download01
import me.rerere.rikkahub.BuildConfig
import me.rerere.rikkahub.R
import me.rerere.rikkahub.ui.components.richtext.MarkdownBlock
import me.rerere.rikkahub.ui.hooks.useThrottle
import me.rerere.rikkahub.utils.UiState
import me.rerere.rikkahub.utils.UpdateChecker
import me.rerere.rikkahub.utils.UpdateDownload
import me.rerere.rikkahub.utils.UpdateInfo
import me.rerere.rikkahub.utils.onError
import me.rerere.rikkahub.utils.onSuccess
import me.rerere.rikkahub.utils.toLocalDateTime
import org.koin.compose.koinInject
import java.time.Instant
import kotlin.math.roundToInt

@Composable
fun UpdateCard(state: UiState<UpdateInfo>) {
    val updateChecker = koinInject<UpdateChecker>()
    val downloadState by updateChecker.downloadState.collectAsStateWithLifecycle()
    state.onError {
        Card {
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.update_card_check_failed),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = it.message ?: stringResource(R.string.update_card_unknown_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
    state.onSuccess { info ->
        var showDetail by remember { mutableStateOf(false) }
        var dismissed by remember { mutableStateOf(false) }
        val currentVersionCode = remember { BuildConfig.VERSION_CODE.toIntOrNull() ?: 0 }
        val showUpdate = info.versionCode > currentVersionCode && !dismissed
        // Animate the card in when a check finds an update and out when dismissed. `composed`
        // keeps the composable out of the tree (no extra spacing in the drawer/profile columns)
        // until the first time an update exists and after the exit animation finishes.
        var composed by remember { mutableStateOf(showUpdate) }
        LaunchedEffect(showUpdate) {
            if (showUpdate) composed = true
        }
        if (composed) {
            val visibility = remember { MutableTransitionState(false) }
            visibility.targetState = showUpdate
            LaunchedEffect(visibility.isIdle, visibility.currentState) {
                if (visibility.isIdle && !visibility.currentState) composed = false
            }
            AnimatedVisibility(
                visibleState = visibility,
                enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120)),
            ) {
                Card(
                    onClick = {
                        showDetail = true
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.update_card_new_version_found, info.version),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { dismissed = true }) {
                                Icon(
                                    imageVector = HugeIcons.Cancel01,
                                    contentDescription = stringResource(R.string.update_card_close),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (info.changelog.isNotBlank()) {
                            MarkdownBlock(
                                content = info.changelog,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.heightIn(max = 200.dp)
                            )
                        }
                    }
                }
            }
        }
        if (showDetail) {
            val downloadHandler = useThrottle<UpdateDownload>(500) { item ->
                updateChecker.downloadUpdate(item)
            }
            ModalBottomSheet(
                onDismissRequest = { showDetail = false },
                sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = info.version,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val publishedAt = remember(info.publishedAt) {
                        runCatching { Instant.parse(info.publishedAt) }.getOrNull()
                    }
                    if (publishedAt != null) {
                        Text(
                            text = publishedAt.toLocalDateTime(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (info.changelog.isNotBlank()) {
                        MarkdownBlock(
                            content = info.changelog,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .verticalScroll(rememberScrollState()),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    info.downloads.fastForEach { downloadItem ->
                        OutlinedCard(
                            onClick = {
                                downloadHandler(downloadItem)
                            },
                        ) {
                            ListItem(
                                leadingContent = {
                                    Icon(
                                        imageVector = HugeIcons.Download01,
                                        contentDescription = null
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = downloadItem.size
                                    )
                                },
                            ) {
                                Text(
                                    text = downloadItem.name,
                                )
                            }
                        }
                    }
                    // Content-keyed by phase: progress ticks stay in place (no transition), but
                    // Running -> Ready animates the Install update row in instead of popping it.
                    AnimatedContent(
                        targetState = downloadState,
                        contentKey = { phase ->
                            when (phase) {
                                UpdateChecker.DownloadState.Idle -> 0
                                is UpdateChecker.DownloadState.Running -> 1
                                is UpdateChecker.DownloadState.Ready -> 2
                                is UpdateChecker.DownloadState.Failed -> 3
                            }
                        },
                        transitionSpec = {
                            (fadeIn(tween(220)) + expandVertically(tween(220))) togetherWith
                                (fadeOut(tween(120)) + shrinkVertically(tween(160)))
                        },
                        label = "updateDownloadState",
                    ) { download ->
                        when (download) {
                            is UpdateChecker.DownloadState.Running -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LinearProgressIndicator(
                                        progress = { download.progress },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.update_card_downloading,
                                            (download.progress * 100).roundToInt(),
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }

                            is UpdateChecker.DownloadState.Ready -> {
                                OutlinedCard(
                                    onClick = { updateChecker.installUpdate() },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    ListItem(
                                        leadingContent = {
                                            Icon(
                                                imageVector = HugeIcons.Download01,
                                                contentDescription = null
                                            )
                                        },
                                    ) {
                                        Text(
                                            text = stringResource(R.string.update_card_install),
                                        )
                                    }
                                }
                            }

                            is UpdateChecker.DownloadState.Failed -> {
                                Text(
                                    text = stringResource(R.string.update_card_download_failed, download.message),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }

                            UpdateChecker.DownloadState.Idle -> Unit
                        }
                    }
                }
            }
        }
    }
}
