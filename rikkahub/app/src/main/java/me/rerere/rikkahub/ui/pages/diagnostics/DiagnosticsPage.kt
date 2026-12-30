package me.rerere.rikkahub.ui.pages.diagnostics

import android.content.ClipData
import android.content.Intent
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import me.rerere.rikkahub.ui.components.ui.CardGroup
import me.rerere.rikkahub.ui.components.ui.CardGroupValue
import me.rerere.rikkahub.ui.components.ui.PagerTab
import me.rerere.rikkahub.ui.components.ui.PagerTabs
import me.rerere.rikkahub.ui.components.ui.switchItem
import me.rerere.rikkahub.ui.theme.CustomColors
import me.rerere.rikkahub.ui.theme.JetbrainsMono
import me.rerere.rikkahub.utils.Profiler
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
 * 诊断页（V2-BACKLOG item 8）：两个 tab —— Logs 读 [Log] 的环形缓冲，一条日志一张卡片
 * （和 Request Logs 页同一个卡片样式），顶部按 tag 过滤，能复制 / 分享 / 清空，每秒刷新；
 * Profiler 是 [Profiler] 的开关和数据，按资源 / spans / slow calls / counters 分组成
 * CardGroup，报告再长也不会把日志挤掉。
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
                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, clipText(value))))
            }.onFailure {
                // Binder 事务装不下 (TransactionTooLarge) 或别的失败: 以前是 runCatching{}.let{} 静默吞掉,
                // 日志 tab 拷贝大日志时什么都不发生。现在说一声。
                Toast.makeText(context, "Copy failed: ${it.javaClass.simpleName}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 剪贴板走 Binder 事务 (~1MB 上限): 日志全量拷不动, 只拷尾部 (新的在最后), 头部写明丢了多少。
    fun clipText(value: String): String =
        if (value.length <= MAX_CLIP_CHARS) value
        else "... (${value.length - MAX_CLIP_CHARS} earlier characters dropped) ...\n" + value.takeLast(MAX_CLIP_CHARS)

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
                                    putExtra(Intent.EXTRA_TEXT, clipText(text))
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
                        records = filtered,
                        tags = tags,
                        selectedTag = selectedTag,
                        onSelectTag = { selectedTag = it },
                    )

                    DiagnosticsTab.PROFILER -> DiagnosticsProfilerTab(profile = profile)
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsLogsTab(
    records: List<Log.Record>,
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
        if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.diagnostics_page_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(records) { record ->
                    LogRecordCard(record)
                }
            }
        }
    }
}

@Composable
private fun LogRecordCard(record: Log.Record) {
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.US) }
    val tagColor = when (record.level) {
        'E' -> MaterialTheme.colorScheme.error
        'W' -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CustomColors.cardColorsOnSurfaceContainer,
    ) {
        SelectionContainer {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${record.level}/${record.tag}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = tagColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = remember(record.timestamp) { timeFormat.format(Date(record.timestamp)) },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = record.message,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = JetbrainsMono,
                )
            }
        }
    }
}

@Composable
private fun DiagnosticsProfilerTab(profile: Profiler.Snapshot) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            CardGroup {
                switchItem(
                    checked = profile.running,
                    onCheckedChange = { enabled -> if (enabled) Profiler.start() else Profiler.stop() },
                    supportingContent = (if (profile.running) {
                        Profiler.formatDuration(profile.remainingMs)
                    } else null)?.let { remaining ->
                        {
                            Text(
                                stringResource(
                                    R.string.diagnostics_page_profiler_remaining,
                                    remaining,
                                )
                            )
                        }
                    },
                    headlineContent = { Text(stringResource(R.string.diagnostics_page_profiler)) },
                )
            }
        }

        item {
            CardGroup {
                item(
                    headlineContent = { Text(stringResource(R.string.diagnostics_page_profiler_cpu)) },
                    supportingContent = {
                        Text(
                            if (profile.cpuPercent != null) {
                                if (profile.threads.isEmpty()) {
                                    stringResource(R.string.diagnostics_page_profiler_no_threads)
                                } else {
                                    profile.threads.joinToString("  ") {
                                        "${it.name} ${Profiler.formatPercent(it.cpuPercent)}"
                                    }
                                }
                            } else {
                                stringResource(R.string.diagnostics_page_profiler_no_sample)
                            }
                        )
                    },
                    trailingContent = profile.cpuPercent?.let { percent ->
                        { Text(Profiler.formatPercent(percent)) }
                    },
                )
                item(
                    headlineContent = { Text(stringResource(R.string.diagnostics_page_profiler_memory)) },
                    supportingContent = {
                        Text(
                            stringResource(
                                R.string.diagnostics_page_profiler_memory_desc,
                                profile.peakRssMb?.let { "${it.toInt()} MB" } ?: "?",
                                profile.heapUsedMb.toInt(),
                                profile.heapMaxMb.toInt(),
                                profile.nativeHeapMb.toInt(),
                                profile.threadCount,
                            )
                        )
                    },
                    trailingContent = {
                        Text(profile.rssMb?.let { "${it.toInt()} MB" } ?: "?")
                    },
                )
            }
        }

        item {
            CardGroup(title = { Text(stringResource(R.string.diagnostics_page_profiler_spans)) }) {
                if (profile.spans.isEmpty()) {
                    item(
                        headlineContent = {
                            Text(
                                text = stringResource(R.string.diagnostics_page_profiler_no_spans),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                } else {
                    profile.spans.forEach { span ->
                        item(
                            headlineContent = {
                                Text(text = span.name, fontFamily = JetbrainsMono)
                            },
                            supportingContent = {
                                Text(
                                    stringResource(
                                        R.string.diagnostics_page_profiler_span_stats,
                                        span.count,
                                        Profiler.formatMillis(span.avgMs),
                                        Profiler.formatMillis(span.maxMs),
                                    )
                                )
                            },
                            trailingContent = { Text(Profiler.formatMillis(span.totalMs)) },
                        )
                    }
                }
            }
        }

        if (profile.slowCalls.isNotEmpty()) {
            item {
                CardGroup(title = { Text(stringResource(R.string.diagnostics_page_profiler_slow_calls)) }) {
                    profile.slowCalls.forEach { call ->
                        item(
                            headlineContent = {
                                Text(text = call.name, fontFamily = JetbrainsMono)
                            },
                            supportingContent = call.detail.takeIf { it.isNotBlank() }?.let { detail ->
                                { Text(detail) }
                            },
                            trailingContent = { Text(Profiler.formatMillis(call.ms)) },
                        )
                    }
                }
            }
        }

        if (profile.counters.isNotEmpty()) {
            item {
                CardGroup(title = { Text(stringResource(R.string.diagnostics_page_profiler_counters)) }) {
                    formItem {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            profile.counters.entries.forEach { (key, value) ->
                                CardGroupValue(text = "$key=$value")
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val MAX_CLIP_CHARS = 100_000
