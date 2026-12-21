package me.rerere.workspace

import java.io.File
import java.io.RandomAccessFile

/**
 * 在后台运行的命令, stdout 与 stderr 合并写入日志文件。
 *
 * 方法都是阻塞 IO, 调用方负责切到 IO 线程。
 */
interface WorkspaceBackgroundCommand {
    /** 日志文件在执行环境内的绝对路径, 模型可以用 shell 直接读取 */
    val logPath: String

    /** 阻塞到命令退出, 返回退出码 */
    fun waitFor(): Int

    /** 日志当前的字节数 */
    fun outputSize(): Long

    /** 从 [offset] 起读取至多 [maxBytes] 字节的日志 */
    fun readOutput(offset: Long, maxBytes: Int): ByteArray

    /** 终止命令及其派生的所有进程, 阻塞到进程退出 */
    fun kill()
}

/** PRoot 内的后台命令; 终止方式见 [terminateProot] */
internal class ProotBackgroundCommand(
    private val process: Process,
    private val logFile: File,
    override val logPath: String,
    private val pidFile: File,
) : WorkspaceBackgroundCommand {
    override fun waitFor(): Int = process.waitFor()

    override fun outputSize(): Long = logFile.length()

    override fun readOutput(offset: Long, maxBytes: Int): ByteArray = readLogRange(logFile, offset, maxBytes)

    override fun kill() = terminateProot(process, pidFile, TERMINATE_GRACE_MS)

    private companion object {
        const val TERMINATE_GRACE_MS = 3_000L
    }
}

/**
 * chroot 内的后台命令: 包装脚本 exec 出来的进程就是 jailed shell, [pidFile] 里是它的进程号
 * (app 以此终止它派生的整棵树, 见 [terminateChroot])。日志在 `/tmp/rikkahub/background/<id>.log`,
 * 对 app 来说落在工作区的临时目录里 (jail 的 /tmp 绑的就是它)。
 */
internal class ChrootBackgroundCommand(
    private val process: Process,
    private val logFile: File,
    override val logPath: String,
    private val pidFile: File,
) : WorkspaceBackgroundCommand {
    override fun waitFor(): Int = process.waitFor()

    override fun outputSize(): Long = logFile.length()

    override fun readOutput(offset: Long, maxBytes: Int): ByteArray = readLogRange(logFile, offset, maxBytes)

    override fun kill() = terminateChroot(process, pidFile, TERMINATE_GRACE_MS)

    private companion object {
        const val TERMINATE_GRACE_MS = 3_000L
    }
}

/** 从 [offset] 起读取日志至多 [maxBytes] 字节 */
internal fun readLogRange(logFile: File, offset: Long, maxBytes: Int): ByteArray {
    if (!logFile.isFile) return ByteArray(0)
    return RandomAccessFile(logFile, "r").use { file ->
        val available = (file.length() - offset).coerceAtLeast(0)
        val buffer = ByteArray(minOf(available, maxBytes.toLong()).toInt())
        file.seek(offset)
        file.readFully(buffer)
        buffer
    }
}
