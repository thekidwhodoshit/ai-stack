package me.rerere.workspace

import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import java.io.File
import java.util.ArrayDeque
import java.util.concurrent.TimeUnit

private const val PID_WAIT_MS = 1_000L
private const val KILL_ROUNDS = 3
private const val KILL_ROUND_WAIT_MS = 200L
private const val EXIT_WAIT_MS = 2_000L

/**
 * 终止 chroot 后台命令: jailed shell (uid 10408) 及它派生出的进程。
 *
 * 包装脚本 (su) 是 root, app 发不了信号给它; jailed shell 一死, 它就自己退出。jailed shell 的
 * 进程号由包装脚本在 exec 之前写进 [pidFile], 之后这个 pid 就是 shell。子孙进程从
 * `/proc/<pid>/stat` 的 PPid 走: jail 没有 pid namespace, 自己 setsid 或双 fork 成守护进程的
 * 命令会脱离这棵树 (逃不掉的部分记在 WORKSPACE-DESIGN.md); 只会给同 uid 的进程发信号。
 * [graceMillis] 大于 0 时先发 SIGTERM 留出正常退出的时间。
 */
internal fun terminateChroot(process: Process, pidFile: File, graceMillis: Long = 0) {
    val root = readJailPid(process, pidFile)
    if (root == null) {
        process.destroyForcibly()
        process.waitFor(EXIT_WAIT_MS, TimeUnit.MILLISECONDS)
        return
    }
    if (graceMillis > 0) {
        signalTree(root, OsConstants.SIGTERM)
        if (process.waitFor(graceMillis, TimeUnit.MILLISECONDS)) return
    }
    repeat(KILL_ROUNDS) {
        signalTree(root, OsConstants.SIGKILL)
        if (process.waitFor(KILL_ROUND_WAIT_MS, TimeUnit.MILLISECONDS)) return
    }
    process.waitFor(EXIT_WAIT_MS, TimeUnit.MILLISECONDS)
}

// 刚启动时包装脚本可能还没写 pid 文件, 稍等片刻
private fun readJailPid(process: Process, pidFile: File): Int? {
    val deadline = System.currentTimeMillis() + PID_WAIT_MS
    while (true) {
        val pid = runCatching { pidFile.readText() }.getOrNull()?.trim()?.toIntOrNull()
        if (pid != null && pid > 1) return pid
        if (!process.isAlive || System.currentTimeMillis() > deadline) return null
        Thread.sleep(20)
    }
}

/** 给 [root] 及其所有子孙进程发 [signal] */
private fun signalTree(root: Int, signal: Int) {
    val children = HashMap<Int, MutableList<Int>>()
    File("/proc").listFiles().orEmpty().forEach { dir ->
        val pid = dir.name.toIntOrNull() ?: return@forEach
        val parent = parentOf(pid) ?: return@forEach
        children.getOrPut(parent) { ArrayList() }.add(pid)
    }
    val queue = ArrayDeque<Int>()
    queue.add(root)
    val seen = HashSet<Int>()
    while (queue.isNotEmpty()) {
        val pid = queue.poll() ?: break
        if (!seen.add(pid)) continue
        signal(pid, signal)
        children[pid]?.let { queue.addAll(it) }
    }
}

private fun parentOf(pid: Int): Int? = runCatching {
    val stat = File("/proc/$pid/stat").readText()
    // comm 字段可以带空格和括号: 字段从最后一个 ')' 之后开始, 先是 state 再是 ppid
    val tail = stat.substring(stat.lastIndexOf(')') + 2)
    tail.split(' ').getOrNull(1)?.toIntOrNull()
}.getOrNull()

private fun signal(pid: Int, signal: Int) {
    try {
        Os.kill(pid, signal)
    } catch (_: ErrnoException) {
        // 已经退出, 或者不是我们能发信号的进程
    }
}
