package me.rerere.workspace

import java.io.File
import java.util.concurrent.TimeUnit

private const val PID_WAIT_MS = 1_000L
private const val EXIT_WAIT_MS = 2_000L

/**
 * 终止 chroot 后台命令: jailed shell (uid 10408) 及它派生出的进程。
 *
 * 信号必须由同 uid、同 `u:r:ksu:s0` 域的进程发出才能送达: app (untrusted_app) 发不了 ksu 域的
 * 进程 (KernelSU 只给其他域 `ksu:process sigchld`), root 包装脚本也没有 CAP_KILL (uid 0 对 uid
 * 10408) 且 hidepid=2 让 root 看不到 uid 10408 的 /proc; app 也读不了 ksu 域进程的
 * `/proc/<pid>/stat`。所以 app 只把会话的根 pid 交给 [ChrootShellRunner.runKillRequest]
 * (包装脚本的 MODE=kill 请求): 包装脚本在一个私有 chroot (`/data/local/linux/.kill.$$`,
 * 绑 rootfs 的 bin/lib/usr 加 /proc) 里用 drop helper 降到 10408 后跑 act.sh — 发送者与目标同 uid
 * 同域, 能读 `/proc/<pid>/stat` 自己把 PPid 树从给定的 pid 展开, 然后 TERM、短暂等待、KILL。
 * 子孙进程从 `/proc/<pid>/stat` 的 PPid 走: jail 没有 pid namespace, 自己 setsid 或双 fork
 * 成守护进程的命令会脱离这棵树 (逃不掉的部分记在 WORKSPACE-DESIGN.md)。
 */
internal fun terminateChroot(
    process: Process,
    pidFile: File,
    killTree: (List<Int>) -> Boolean,
) {
    val root = readJailPid(process, pidFile)
    if (root == null) {
        // the wrapper died before writing the pid file; the su process is gone or unsignalable
        // from the app, so just wait it out
        process.destroyForcibly()
        process.waitFor(EXIT_WAIT_MS, TimeUnit.MILLISECONDS)
        return
    }
    // The wrapper's kill helper walks /proc itself (the app cannot read /proc/<pid>/stat of the
    // ksu-domain jailed processes), so only the session's root pid is sent.
    if (killTree(listOf(root)) && process.waitFor(EXIT_WAIT_MS, TimeUnit.MILLISECONDS)) return
    // a second pass catches children spawned while the first request was in flight
    if (!killTree(listOf(root))) {
        // the helper refused; nothing more to try from here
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
