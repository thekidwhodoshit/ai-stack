package me.rerere.rikkahub.ui.pages.diagnostics

import android.content.ClipData
import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.rerere.common.android.Log
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Copy01
import me.rerere.hugeicons.stroke.DashboardSpeed02
import me.rerere.hugeicons.stroke.Delete01
import me.rerere.hugeicons.stroke.File02
import me.rerere.hugeicons.stroke.Share04
import me.rerere.rikkahub.R
import me.rerere.rikkahub.ui.components.nav.BackButton
import me.rerere.rikkahub.ui.components.ui.PagerTab
import me.rerere.rikkahub.ui.components.ui.PagerTabs
import me.rerere.rikkahub.ui.theme.CustomColors
import me.rerere.rikkahub.ui.theme.JetbrainsMono
import me.rerere.rikkahub.utils.Profiler

private enum class DiagnosticsTab(
    override val icon: ImageVector,
    @param:StringRes private val labelRes: Int,
) : PagerTab {
    LOGS(HugeIcons.File02, R.string.diagnostics_page_logs),
    PROFILER(HugeIcons.DashboardSpeed02, R.string.diagnostics_page_profiler);

    override val label: String
        @Composable get() = stringResource(labelRes)
}

/**
 * 诊断页（V2-BACKLOG item 8）：两个 tab —— Logs 读 [Log] 的环形缓冲，按 tag 过滤，能复制 /
 * 分享 / 清空，每秒刷新一次；Profiler 是 [Profiler] 的开关和报告（单独滚动）。两者各占一页，
 * 报告再长也不会把日志挤掉。
 */
@Composable
fun DiagnosticsPage() {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { DiagnosticsTab.entries.size }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    val records by produceState(initialValue = Log.records()) {
        while (true) {
            value = Log.records()
            delay(1000)
        }
    }
    val tags = remember(records) { records.map { it.tag }.distinct() }
    val filtered = remember(records, selectedTag) {
        if (selectedTag == null) records else records.filter { it.tag == selectedTag }
    }
    val text = remember(filtered) { filtered.joinToString("\n") { Log.format(it) } }
    // Profiler: opt-in, one 10-minute session per switch; the sampler thread lives in Profiler,
    // this page only reads its snapshot once a second.
    val profile by produceState(initialValue = Profiler.snapshot()) {
        while (true) {
            value = Profiler.snapshot()
            delay(1000)
        }
    }
    val profileText = remember(profile) { Profiler.report(profile) }

    fun copy(label: String, value: String) {
        scope.launch {
            runCatching {
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, value)))
            }.let { }
        }
    }

    Scaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.diagnostics_page_title)) },
                navigationIcon = { BackButton() },
                actions = {
                    when (DiagnosticsTab.entries[pagerState.targetPage]) {
                        DiagnosticsTab.LOGS -> {
                            IconButton(onClick = { copy("Diagnostics", text) }) {
                                Icon(HugeIcons.Copy01, contentDescription = stringResource(R.string.copy))
                            }
                            IconButton(onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                runCatching { context.startActivity(Intent.createChooser(intent, null)) }.let { }
                            }) {
                                Icon(HugeIcons.Share04, contentDescription = stringResource(R.string.share))
                            }
                            IconButton(onClick = { Log.clear() }) {
                                Icon(HugeIcons.Delete01, contentDescription = stringResource(R.string.clear))
                            }
                        }

                        DiagnosticsTab.PROFILER -> {
                            IconButton(onClick = { copy("Profiler", profileText) }) {
                                Icon(HugeIcons.Copy01, contentDescription = stringResource(R.string.copy))
                            }
                            IconButton(onClick = { Profiler.reset() }) {
                                Icon(HugeIcons.Delete01, contentDescription = stringResource(R.string.clear))
                            }
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = CustomColors.topBarColors,
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = CustomColors.topBarColors.containerColor,
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            PagerTabs(
                pagerState = pagerState,
                tabs = DiagnosticsTab.entries,
                modifier = Modifier.padding(bottom = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
            )
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { page ->
                when (DiagnosticsTab.entries[page]) {
                    DiagnosticsTab.LOGS -> DiagnosticsLogsTab(
                        filtered = filtered,
                        tags = tags,
                        selectedTag = selectedTag,
                        onSelectTag = { selectedTag = it },
                    )

                    DiagnosticsTab.PROFILER -> DiagnosticsProfilerTab(
                        running = profile.running,
                        profileText = profileText,
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsLogsTab(
    filtered: List<Log.Record>,
    tags: List<String>,
    selectedTag: String?,
    onSelectTag: (String?) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedTag == null,
                onClick = { onSelectTag(null) },
                label = { Text(stringResource(R.string.diagnostics_page_all)) },
            )
            tags.forEach { tag ->
                FilterChip(
                    selected = selectedTag == tag,
                    onClick = { onSelectTag(if (selectedTag == tag) null else tag) },
                    label = { Text(tag) },
                )
            }
        }
        if (filtered.isEmpty()) {
            Text(
                text = stringResource(R.string.diagnostics_page_empty),
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            SelectionContainer(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    filtered.forEach { record ->
                        Text(
                            text = Log.format(record),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetbrainsMono,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsProfilerTab(
    running: Boolean,
    profileText: String,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.diagnostics_page_profiler),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = running,
                onCheckedChange = { enabled -> if (enabled) Profiler.start() else Profiler.stop() },
            )
        }
        SelectionContainer(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
            ) {
                Text(
                    text = profileText,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = JetbrainsMono,
                )
            }
        }
    }
}
