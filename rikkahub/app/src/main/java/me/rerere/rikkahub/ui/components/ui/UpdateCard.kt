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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Cancel01
import me.rerere.hugeicons.stroke.Download01
import me.rerere.hugeicons.stroke.Rocket01
import me.rerere.rikkahub.BuildConfig
import me.rerere.rikkahub.R
import me.rerere.rikkahub.ui.components.richtext.MarkdownBlock
import me.rerere.rikkahub.ui.hooks.useThrottle
import me.rerere.rikkahub.ui.theme.CustomColors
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
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = CustomColors.listItemColors.containerColor,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.update_card_check_failed),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
                Text(
                    text = it.message ?: stringResource(R.string.update_card_unknown_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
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
                Surface(
                    onClick = { showDetail = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CustomColors.listItemColors.containerColor,
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CardGroupIcon(
                                icon = HugeIcons.Download01,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.update_card_new_version_found, info.version),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                val preview = remember(info.changelog) {
                                    info.changelog.trim().lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
                                }
                                if (preview.isNotEmpty()) {
                                    Text(
                                        text = preview,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            IconButton(onClick = { dismissed = true }) {
                                Icon(
                                    imageVector = HugeIcons.Cancel01,
                                    contentDescription = stringResource(R.string.update_card_close),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        (downloadState as? UpdateChecker.DownloadState.Running)?.let { download ->
                            LinearProgressIndicator(
                                progress = { download.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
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
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.update_card_new_version_found, info.version),
                            style = MaterialTheme.typography.headlineSmallEmphasized,
                        )
                        val publishedAt = remember(info.publishedAt) {
                            runCatching { Instant.parse(info.publishedAt) }.getOrNull()
                        }
                        if (publishedAt != null) {
                            Text(
                                text = publishedAt.toLocalDateTime(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (info.changelog.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = CustomColors.listItemColors.containerColor,
                        ) {
                            MarkdownBlock(
                                content = info.changelog,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 240.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    // One card group for the whole download flow: the file row when idle, a
                    // named progress row while running, an emphasized Install update row when
                    // ready and the error row on failure. Content-keyed by phase: progress
                    // ticks stay in place (no transition), but Running -> Ready animates the
                    // Install update row in instead of popping it.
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
                            UpdateChecker.DownloadState.Idle -> CardGroup {
                                info.downloads.fastForEach { downloadItem ->
                                    item(
                                        onClick = { downloadHandler(downloadItem) },
                                        leadingContent = { CardGroupIcon(HugeIcons.Download01) },
                                        supportingContent = { Text(downloadItem.size) },
                                        headlineContent = { Text(downloadItem.name) },
                                    )
                                }
                            }

                            is UpdateChecker.DownloadState.Running -> CardGroup {
                                formItem(
                                    headlineContent = {
                                        Text(
                                            stringResource(
                                                R.string.update_card_downloading,
                                                (download.progress * 100).roundToInt(),
                                            )
                                        )
                                    },
                                    leadingContent = { CardGroupIcon(HugeIcons.Download01) },
                                ) {
                                    LinearProgressIndicator(
                                        progress = { download.progress },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }

                            is UpdateChecker.DownloadState.Ready -> {
                                // CardGroup's content lambda is not @Composable, so the item
                                // colors are resolved here and captured by the item call below.
                                val installColors = ListItemDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    headlineColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                CardGroup {
                                    item(
                                        onClick = { updateChecker.installUpdate() },
                                        leadingContent = { CardGroupIcon(HugeIcons.Rocket01) },
                                        colors = installColors,
                                        headlineContent = { Text(stringResource(R.string.update_card_install)) },
                                    )
                                }
                            }

                            is UpdateChecker.DownloadState.Failed -> CardGroup {
                                formItem {
                                    Text(
                                        text = stringResource(R.string.update_card_download_failed, download.message),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
