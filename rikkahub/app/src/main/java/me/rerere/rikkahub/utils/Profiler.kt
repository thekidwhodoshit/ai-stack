package me.rerere.rikkahub.utils

import android.os.Debug
import android.os.SystemClock
import android.system.Os
import android.system.OsConstants
import me.rerere.common.android.Log
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Developer-mode profiler (Diagnostics page): shows what is costing resources in this process.
 *
 * Opt-in: off by default, [start] turns it on for at most [SESSION_MILLIS] (auto-off, the summary
 * goes to the Diagnostics log under tag `Profiler`), [stop] ends it early; [reset] clears the
 * numbers. While off, [trace]/[traceSuspend]/[count] are a single volatile read and the block
 * runs untouched.
 *
 * Two layers while on:
 * - [trace]/[traceSuspend] wrap our own expensive operations (workspace shell, retrieval
 *   pre-step, vector listing, embedding, terminal launch) and accumulate wall time per name -
 *   for IO/NPU work wall time is what the user waits on.
 * - [sample] runs every [SAMPLE_INTERVAL_MS] on its own thread: CPU jiffies per thread from
 *   `/proc/self/task/<tid>/{stat,comm}` (delta against the previous sample -> % of one core,
 *   summed by thread name), VmRSS/VmHWM from `/proc/self/status`, Java heap and native heap.
 *   The page only formats the latest snapshot; it does not drive the sampling.
 */
object Profiler {
    private const val TAG = "Profiler"
    private const val SAMPLE_INTERVAL_MS = 1_000L
    private const val SESSION_MILLIS = 10 * 60_000L
    private const val TOP_THREADS = 8
    private const val SLOW_CALL_MS = 1_000L
    private const val MAX_SLOW_CALLS = 8

    data class SpanStat(
        val name: String,
        val count: Long,
        val totalMs: Double,
        val avgMs: Double,
        val maxMs: Double,
        val lastMs: Double,
    )

    data class ThreadLoad(val name: String, val cpuPercent: Double)

    /** One call of a span that took at least [SLOW_CALL_MS], with its optional detail text. */
    data class SlowCall(val name: String, val ms: Double, val detail: String)

    data class Snapshot(
        val running: Boolean,
        val remainingMs: Long,
        val cpuPercent: Double?,
        val threads: List<ThreadLoad>,
        val rssMb: Double?,
        val peakRssMb: Double?,
        val heapUsedMb: Double,
        val heapMaxMb: Double,
        val nativeHeapMb: Double,
        val threadCount: Int,
        val spans: List<SpanStat>,
        val slowCalls: List<SlowCall>,
        val counters: Map<String, Long>,
    )

    private class Stat {
        val count = AtomicLong()
        val totalNanos = AtomicLong()
        val maxNanos = AtomicLong()
        val lastNanos = AtomicLong()
    }

    private val enabled = AtomicBoolean(false)
    private val startedAt = AtomicLong(0L)
    private val stats = ConcurrentHashMap<String, Stat>()
    private val counters = ConcurrentHashMap<String, AtomicLong>()
    private val slowLock = Any()
    private val slowCalls = ArrayList<SlowCall>()

    @Volatile
    private var lastCpuPercent: Double? = null

    @Volatile
    private var lastThreads: List<ThreadLoad> = emptyList()

    @Volatile
    private var lastMemory: MemorySample? = null

    private var previousSampleAtMs = 0L
    private var previousTicks: Map<Int, ThreadTicks> = emptyMap()

    fun isEnabled(): Boolean = enabled.get()

    /** Turns profiling on for one session (at most [SESSION_MILLIS]); numbers start from zero. */
    fun start() {
        if (!enabled.compareAndSet(false, true)) return
        clearNumbers()
        startedAt.set(SystemClock.elapsedRealtime())
        lastCpuPercent = null
        lastThreads = emptyList()
        lastMemory = readMemory()
        sampleCpu() // baseline; the first delta needs a second sample
        Thread({ samplerLoop() }, "profiler").apply {
            isDaemon = true
            start()
        }
    }

    /** Ends the session; the collected numbers stay available until [reset] or the next [start]. */
    fun stop() {
        if (!enabled.compareAndSet(true, false)) return
        Log.i(TAG, report(snapshot()))
    }

    /** Clears the collected spans/counters and the CPU baseline; keeps the on/off state. */
    fun reset() {
        clearNumbers()
        previousSampleAtMs = 0L
        previousTicks = emptyMap()
        lastCpuPercent = null
        lastThreads = emptyList()
        if (enabled.get()) sampleCpu()
    }

    private fun clearNumbers() {
        stats.clear()
        counters.clear()
        synchronized(slowLock) { slowCalls.clear() }
    }

    /**
     * Times [block] under [name]. [detail] (e.g. the command's first line) is kept only for the
     * few slowest calls (>= [SLOW_CALL_MS]) so the report can name what took the time.
     */
    fun <T> trace(name: String, detail: String? = null, block: () -> T): T {
        if (!enabled.get()) return block()
        val start = System.nanoTime()
        try {
            return block()
        } finally {
            record(name, System.nanoTime() - start, detail)
        }
    }

    suspend fun <T> traceSuspend(name: String, detail: String? = null, block: suspend () -> T): T {
        if (!enabled.get()) return block()
        val start = System.nanoTime()
        try {
            return block()
        } finally {
            record(name, System.nanoTime() - start, detail)
        }
    }

    fun count(name: String, amount: Long) {
        if (!enabled.get() || amount <= 0) return
        (counters[name] ?: counters.computeIfAbsent(name) { AtomicLong() }).addAndGet(amount)
    }

    private fun record(name: String, nanos: Long, detail: String?) {
        val stat = stats[name] ?: stats.computeIfAbsent(name) { Stat() }
        stat.count.incrementAndGet()
        stat.totalNanos.addAndGet(nanos)
        stat.lastNanos.set(nanos)
        stat.maxNanos.accumulateAndGet(nanos) { old, new -> if (new > old) new else old }
        if (detail != null && nanos >= SLOW_CALL_MS * 1_000_000L) {
            val call = SlowCall(name, nanos / 1_000_000.0, detail.replace('\n', ' ').trim().take(80))
            synchronized(slowLock) {
                slowCalls.add(call)
                if (slowCalls.size > MAX_SLOW_CALLS) slowCalls.removeAt(0)
            }
        }
    }

    /** A snapshot of the current numbers; safe to call from the UI every second. */
    fun snapshot(): Snapshot {
        val running = enabled.get()
        val started = startedAt.get()
        val remaining = if (running && started > 0L) {
            (SESSION_MILLIS - (SystemClock.elapsedRealtime() - started)).coerceAtLeast(0L)
        } else {
            0L
        }
        val spans = stats.map { (name, stat) ->
            val count = stat.count.get()
            val totalMs = stat.totalNanos.get() / 1_000_000.0
            SpanStat(
                name = name,
                count = count,
                totalMs = totalMs,
                avgMs = if (count > 0) totalMs / count else 0.0,
                maxMs = stat.maxNanos.get() / 1_000_000.0,
                lastMs = stat.lastNanos.get() / 1_000_000.0,
            )
        }.sortedByDescending { it.totalMs }
        val runtime = Runtime.getRuntime()
        val heapUsed = (runtime.totalMemory() - runtime.freeMemory()).toDouble() / MB
        val heapMax = runtime.maxMemory().toDouble() / MB
        val nativeHeap = runCatching { Debug.getNativeHeapAllocatedSize().toDouble() / MB }.getOrDefault(0.0)
        val memory = lastMemory
        return Snapshot(
            running = running,
            remainingMs = remaining,
            cpuPercent = lastCpuPercent,
            threads = lastThreads,
            rssMb = memory?.rssMb,
            peakRssMb = memory?.peakRssMb,
            heapUsedMb = heapUsed,
            heapMaxMb = heapMax,
            nativeHeapMb = nativeHeap,
            threadCount = memory?.threadCount ?: Thread.activeCount(),
            spans = spans,
            slowCalls = synchronized(slowLock) { slowCalls.toList() },
            counters = counters.mapValues { it.value.get() },
        )
    }

    /** Human-readable report (also what [stop] logs to Diagnostics and what the page shows). */
    fun report(s: Snapshot): String = buildString {
        if (s.running) {
            append("profiler: on, ")
            append(formatDuration(s.remainingMs))
            append(" left")
        } else {
            append("profiler: off")
            if (s.spans.isNotEmpty() || s.counters.isNotEmpty()) append(" (last session)")
        }
        append('\n')
        if (s.cpuPercent != null) {
            append("cpu ")
            append(formatPercent(s.cpuPercent))
            append(" | ")
            append(
                if (s.threads.isEmpty()) "no busy threads"
                else s.threads.joinToString("  ") { "${it.name} ${formatPercent(it.cpuPercent)}" }
            )
        } else {
            append("cpu (no sample yet)")
        }
        append('\n')
        append("mem rss ")
        append(s.rssMb?.let { "${it.toInt()}MB" } ?: "?")
        append(" peak ")
        append(s.peakRssMb?.let { "${it.toInt()}MB" } ?: "?")
        append(" | heap ")
        append("${s.heapUsedMb.toInt()}/${s.heapMaxMb.toInt()}MB")
        append(" | native ${s.nativeHeapMb.toInt()}MB | threads ${s.threadCount}")
        append('\n')
        if (s.spans.isEmpty()) {
            append("spans: (none)")
        } else {
            append("spans:\n")
            for (span in s.spans) {
                append("  ")
                append(span.name.padEnd(14))
                append(" ${span.count} calls  total ${formatMillis(span.totalMs)}")
                append("  avg ${formatMillis(span.avgMs)}")
                append("  max ${formatMillis(span.maxMs)}")
                append('\n')
            }
        }
        if (s.slowCalls.isNotEmpty()) {
            append("slow (>= 1s):\n")
            for (call in s.slowCalls) {
                append("  ")
                append(call.name.padEnd(12))
                append(" ${formatMillis(call.ms)}  ${call.detail}")
                append('\n')
            }
        }
        if (s.counters.isNotEmpty()) {
            append("counters: ")
            append(s.counters.entries.joinToString("  ") { "${it.key}=${it.value}" })
        }
    }.trimEnd()

    private fun samplerLoop() {
        val start = startedAt.get()
        while (enabled.get()) {
            try {
                Thread.sleep(SAMPLE_INTERVAL_MS)
            } catch (_: InterruptedException) {
                break
            }
            if (!enabled.get()) break
            if (SystemClock.elapsedRealtime() - start >= SESSION_MILLIS) {
                stop()
                break
            }
            lastMemory = readMemory()
            sampleCpu()
        }
    }

    private fun sampleCpu() {
        val now = SystemClock.elapsedRealtime()
        val current = runCatching { readThreadTicks() }.getOrNull() ?: return
        val prevAt = previousSampleAtMs
        val prev = previousTicks
        previousSampleAtMs = now
        previousTicks = current
        if (prevAt == 0L) return
        val elapsedSeconds = (now - prevAt).coerceAtLeast(1L) / 1000.0
        val clkTck = runCatching { Os.sysconf(OsConstants._SC_CLK_TCK).toDouble() }
            .getOrDefault(100.0)
            .let { if (it > 0) it else 100.0 }
        val byName = HashMap<String, Double>()
        var total = 0.0
        for ((tid, tick) in current) {
            val old = prev[tid]
            val oldTicks = if (old != null && old.name == tick.name) old.ticks else 0L
            val delta = (tick.ticks - oldTicks).coerceAtLeast(0L)
            if (delta <= 0) continue
            val percent = delta / clkTck / elapsedSeconds * 100.0
            total += percent
            byName[tick.name] = (byName[tick.name] ?: 0.0) + percent
        }
        lastCpuPercent = total
        lastThreads = byName.entries
            .sortedByDescending { it.value }
            .take(TOP_THREADS)
            .map { ThreadLoad(it.key, it.value) }
    }

    private class ThreadTicks(val name: String, val ticks: Long)

    private class MemorySample(val rssMb: Double?, val peakRssMb: Double?, val threadCount: Int)

    private fun readThreadTicks(): Map<Int, ThreadTicks> {
        val taskDir = File("/proc/self/task")
        val tids = taskDir.list() ?: return emptyMap()
        val out = HashMap<Int, ThreadTicks>(tids.size * 2)
        for (tidName in tids) {
            val tid = tidName.toIntOrNull() ?: continue
            val stat = runCatching { File(taskDir, "$tidName/stat").readText() }.getOrNull() ?: continue
            val open = stat.indexOf('(')
            val close = stat.lastIndexOf(')')
            if (open < 0 || close <= open) continue
            val name = stat.substring(open + 1, close)
            val rest = stat.substring(close + 1).trim().split(' ')
            if (rest.size <= 12) continue
            val utime = rest[11].toLongOrNull() ?: continue
            val stime = rest[12].toLongOrNull() ?: continue
            out[tid] = ThreadTicks(name, utime + stime)
        }
        return out
    }

    private fun readMemory(): MemorySample? {
        val status = runCatching { File("/proc/self/status").readLines() }.getOrNull() ?: return null
        var rssKb: Long? = null
        var peakKb: Long? = null
        var threads = Thread.activeCount()
        for (line in status) {
            when {
                line.startsWith("VmRSS:") -> rssKb = line.filter { it.isDigit() }.toLongOrNull()
                line.startsWith("VmHWM:") -> peakKb = line.filter { it.isDigit() }.toLongOrNull()
                line.startsWith("Threads:") -> line.filter { it.isDigit() }.toIntOrNull()?.let { threads = it }
            }
        }
        return MemorySample(
            rssMb = rssKb?.let { it / 1024.0 },
            peakRssMb = peakKb?.let { it / 1024.0 },
            threadCount = threads,
        )
    }

    internal fun formatPercent(value: Double): String = String.format(java.util.Locale.US, "%.1f%%", value)

    internal fun formatMillis(ms: Double): String = when {
        ms >= 60_000 -> String.format(java.util.Locale.US, "%.1fm", ms / 60_000.0)
        ms >= 1_000 -> String.format(java.util.Locale.US, "%.1fs", ms / 1_000.0)
        else -> String.format(java.util.Locale.US, "%.0fms", ms)
    }

    internal fun formatDuration(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return if (minutes > 0) "${minutes}m${seconds.toString().padStart(2, '0')}s" else "${seconds}s"
    }

    private const val MB = 1024.0 * 1024.0
}
