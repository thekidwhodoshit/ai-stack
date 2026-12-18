package me.rerere.common.android

import android.content.Context
import android.util.Log as AndroidLog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * 应用内诊断日志（V2-BACKLOG item 8）：和 android.util.Log 同形的门面，调用照旧写 logcat，
 * 同时进一个有界的环形缓冲，并落到 filesDir/diagnostics/log.txt。设置里 Developer mode 下的
 * Diagnostics 页面直接读这里，出问题不用 adb 也能看。
 *
 * - 文件是有界的：超过 [MAX_FILE_BYTES] 就用内存里的环重写一份；
 * - 读盘里的旧日志在 [init] 时载回内存，所以进程崩溃前的尾巴重启后还在；
 * - 绝不落密钥：消息里的 Bearer token、sk- key、JWT、key=value 形式的 secret 一律打码。
 */
object Log {
    data class Record(
        val timestamp: Long,
        val level: Char,
        val tag: String,
        val message: String,
    )

    private const val MAX_RECORDS = 600
    private const val MAX_MESSAGE_CHARS = 4000
    private const val MAX_FILE_BYTES = 512L * 1024L
    private const val DIR_NAME = "diagnostics"
    private const val FILE_NAME = "log.txt"
    private const val SESSION_TAG = "DiagnosticLog"

    private val lock = Any()
    private val entries = ArrayDeque<Record>()
    private val fileLock = Any()
    @Volatile
    private var file: File? = null

    private val writer = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "diagnostic-log").apply { isDaemon = true }
    }

    private val bearerRegex = Regex("(?i)(bearer\\s+)[A-Za-z0-9._~+/=-]+")
    private val skKeyRegex = Regex("sk-[A-Za-z0-9_-]{8,}")
    private val jwtRegex = Regex("eyJ[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{8,}")
    private val keyValueRegex =
        Regex("(?i)\\b(api[_-]?key|access[_-]?token|refresh[_-]?token|password|secret|authorization)\\b\\s*[=:]\\s*\\S+")

    /** 在 Application.onCreate 里最早调用：定下文件位置，把上个会话的日志载回内存。 */
    fun init(context: Context) {
        if (file != null) return
        val target = File(File(context.filesDir, DIR_NAME), FILE_NAME)
        file = target
        val loaded = runCatching {
            if (target.exists()) target.readLines() else emptyList()
        }.getOrNull().orEmpty()
            .mapNotNull(::decode)
            .takeLast(MAX_RECORDS)
        synchronized(lock) {
            entries.clear()
            entries.addAll(loaded)
        }
        record('I', SESSION_TAG, "----- app started -----", null)
    }

    fun v(tag: String, msg: String): Int = record('V', tag, msg, null)
    fun v(tag: String, msg: String, tr: Throwable?): Int = record('V', tag, msg, tr)
    fun d(tag: String, msg: String): Int = record('D', tag, msg, null)
    fun d(tag: String, msg: String, tr: Throwable?): Int = record('D', tag, msg, tr)
    fun i(tag: String, msg: String): Int = record('I', tag, msg, null)
    fun i(tag: String, msg: String, tr: Throwable?): Int = record('I', tag, msg, tr)
    fun w(tag: String, msg: String): Int = record('W', tag, msg, null)
    fun w(tag: String, msg: String, tr: Throwable?): Int = record('W', tag, msg, tr)
    fun e(tag: String, msg: String): Int = record('E', tag, msg, null)
    fun e(tag: String, msg: String, tr: Throwable?): Int = record('E', tag, msg, tr)

    /** 当前缓冲里的一条条记录（旧的在前面）。 */
    fun records(): List<Record> = synchronized(lock) { entries.toList() }

    fun clear() {
        synchronized(lock) { entries.clear() }
        writer.execute {
            synchronized(fileLock) {
                runCatching { file?.takeIf { it.exists() }?.writeText("") }.let { }
            }
        }
    }

    /** 等排队中的写盘落完（崩溃处理器用），最多等 [timeoutMs]。 */
    fun flush(timeoutMs: Long = 500) {
        val latch = CountDownLatch(1)
        runCatching { writer.execute { latch.countDown() } }.let { }
        runCatching { latch.await(timeoutMs, TimeUnit.MILLISECONDS) }.let { }
    }

    /** 一条记录在界面里的样子：`HH:mm:ss.SSS L/Tag: message`。 */
    fun format(record: Record): String {
        val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(Date(record.timestamp))
        return "$time ${record.level}/${record.tag}: ${record.message}"
    }

    private fun record(level: Char, tag: String, msg: String, tr: Throwable?): Int {
        val full = if (tr == null) msg else "$msg\n${tr.stackTraceToString()}"
        val safe = redact(full).take(MAX_MESSAGE_CHARS)
        val entry = Record(
            timestamp = System.currentTimeMillis(),
            level = level,
            tag = tag,
            message = safe,
        )
        synchronized(lock) {
            entries.addLast(entry)
            while (entries.size > MAX_RECORDS) entries.removeFirst()
        }
        runCatching { writer.execute { writeEntry(entry) } }.let { }
        return when (level) {
            'V' -> AndroidLog.v(tag, msg, tr)
            'D' -> AndroidLog.d(tag, msg, tr)
            'W' -> AndroidLog.w(tag, msg, tr)
            'E' -> AndroidLog.e(tag, msg, tr)
            else -> AndroidLog.i(tag, msg, tr)
        }
    }

    private fun redact(text: String): String =
        text
            .replace(bearerRegex, "$1<redacted>")
            .replace(skKeyRegex, "sk-<redacted>")
            .replace(jwtRegex, "<jwt>")
            .replace(keyValueRegex, "$1=<redacted>")

    private fun writeEntry(entry: Record) {
        val target = file ?: return
        synchronized(fileLock) {
            runCatching {
                target.parentFile?.mkdirs()
                target.appendText(encode(entry) + "\n")
                if (target.length() > MAX_FILE_BYTES) rewriteLocked(target)
            }.let { }
        }
    }

    // 只能拿着 fileLock 调：用内存里的环重写一份，旧的从文件里消失
    private fun rewriteLocked(target: File) {
        val snapshot = synchronized(lock) { entries.toList() }
        val text = buildString {
            snapshot.forEach { append(encode(it)).append('\n') }
        }
        val temp = File(target.parentFile, "${target.name}.tmp")
        runCatching {
            temp.writeText(text)
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }.let { }
    }

    private fun encode(entry: Record): String =
        "${entry.timestamp}\t${entry.level}\t${escape(entry.tag)}\t${escape(entry.message)}"

    private fun decode(line: String): Record? {
        val parts = line.split('\t', limit = 4)
        if (parts.size != 4) return null
        val timestamp = parts[0].toLongOrNull() ?: return null
        val level = parts[1].firstOrNull() ?: return null
        return Record(
            timestamp = timestamp,
            level = level,
            tag = unescape(parts[2]),
            message = unescape(parts[3]),
        )
    }

    private fun escape(text: String): String =
        text.replace("\\", "\\\\")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")

    private fun unescape(text: String): String = buildString {
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c == '\\' && i + 1 < text.length) {
                when (text[i + 1]) {
                    'n' -> append('\n')
                    'r' -> append('\r')
                    't' -> append('\t')
                    '\\' -> append('\\')
                    else -> append(text[i + 1])
                }
                i += 2
            } else {
                append(c)
                i++
            }
        }
    }
}
