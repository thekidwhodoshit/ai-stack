package me.rerere.workspace

import java.io.File
import java.util.ArrayDeque
import java.util.concurrent.TimeUnit

private const val PID_WAIT_MS = 1_000L
private const val EXIT_WAIT_MS = 2_000L

/**
 * 终止 chroot 后台命令: jailed shell (uid 10408) 及它派生出的进程。
 *
 * 信号必须由同 uid、同 `u:r:ksu:s0` 域的进程发出才能送达: app (untrusted_app) 发不了 ksu 域的
 * 进程 (KernelSU 只给其他域 `ksu:process sigchld`), root 包装脚本也没有 CAP_KILL (uid 0 对 uid
 * 10408) 且 hidepid=2 让 root 看不到 uid 10408 的 /proc。所以 app 走自己可见的同 uid /proc 算出
 * 进程树, 把 pid 列表交给 [ChrootShellRunner.runKillRequest] (包装脚本的 MODE=kill 请求):
 * 包装脚本 chroot 进 rootfs、setpriv 到 10408 后 kill (TERM、短暂等待、KILL), 发送者与目标同
 * uid 同域。子孙进程从 `/proc/<pid>/stat` 的 PPid 走: jail 没有 pid namespace, 自己 setsid
 * 或双 fork 成守护进程的命令会脱离这棵树 (逃不掉的部分记在 WORKSPACE-DESIGN.md)。
 *
 * 调试期每个会话在 pid 文件旁留一份 `kill.log` (工作区临时目录里, 应用自己写, 非 root),
 * 记录算出的进程树、每次 killTree 的结果和包装脚本的退出码/stderr。
 */
internal fun terminateChroot(
    process: Process,
    pidFile: File,
    killTree: (List<Int>) -> Boolean,
) {
    val root = readJailPid(process, pidFile)
    debugLog(pidFile, "terminate: root=$root alive=${process.isAlive}")
    if (root == null) {
        // the wrapper died before writing the pid file; the su process is gone or unsignalable
        // from the app, so just wait it out
        process.destroyForcibly()
        process.waitFor(EXIT_WAIT_MS, TimeUnit.MILLISECONDS)
        return
    }
    val firstTree = collectTree(root)
    val first = killTree(firstTree)
    debugLog(pidFile, "kill #1 root=$root tree=$firstTree ok=$first")
    if (first && process.waitFor(EXIT_WAIT_MS, TimeUnit.MILLISECONDS)) return
    // a second pass catches children spawned while the first request was in flight
    val secondTree = collectTree(root)
    val second = killTree(secondTree)
    debugLog(pidFile, "kill #2 tree=$secondTree ok=$second")
    process.waitFor(EXIT_WAIT_MS, TimeUnit.MILLISECONDS)
}

/** 诊断日志: 写在 [pidFile] 旁 (工作区临时目录, app 自己写; 调试完删掉这处记录) */
internal fun debugLog(pidFile: File, line: String) {
    try {
        File(pidFile.parentFile, "kill.log").appendText("${System.currentTimeMillis()} $line\n")
    } catch (_: Exception) {
        // best effort: diagnostics must never break the kill path
    }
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

/** [root] 及其所有子孙进程 (app 只看得见同 uid 的 /proc 条目, 正好是要终止的那些) */
private fun collectTree(root: Int): List<Int> {
    val children = HashMap<Int, MutableList<Int>>()
    File("/proc").listFiles().orEmpty().forEach { dir ->
        val pid = dir.name.toIntOrNull() ?: return@forEach
        val parent = parentOf(pid) ?: return@forEach
        children.getOrPut(parent) { ArrayList() }.add(pid)
    }
    val result = ArrayList<Int>()
    val queue = ArrayDeque<Int>()
    queue.add(root)
    val seen = HashSet<Int>()
    while (queue.isNotEmpty()) {
        val pid = queue.poll() ?: break
        if (!seen.add(pid)) continue
        result.add(pid)
        children[pid]?.let { queue.addAll(it) }
    }
    return result
}

private fun parentOf(pid: Int): Int? = runCatching {
    val stat = File("/proc/$pid/stat").readText()
    // comm 字段可以带空格和括号: 字段从最后一个 ')' 之后开始, 先是 state 再是 ppid
    val tail = stat.substring(stat.lastIndexOf(')') + 2)
    tail.split(' ').getOrNull(1)?.toIntOrNull()
}.getOrNull()
