package me.rerere.workspace

import android.os.Process
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import java.io.File

private const val JAIL_WS_PREFIX = "/data/local/linux/ws/"

/**
 * Kills jail processes left behind by a previous app process (WORKSPACE-DESIGN.md, "Root
 * assumptions and fragility").
 *
 * Background commands in the jail have no pty, so nothing SIGHUPs them when the app is killed,
 * and they inherited the session flock fd - the sweep then sees the session as live forever,
 * pinning its mounts and dir until reboot. The app (uid 10408, the jail's own uid) can read
 * same-uid `/proc/<pid>/root` and `/proc/<pid>/status` (hidepid=2 only hides other uids; the
 * root wrapper cannot see these processes), so a same-uid process whose root resolves under
 * `/data/local/linux/ws/` is an orphan of this app's chroot runner: SIGTERM all of them, wait
 * up to [graceMillis], SIGKILL the survivors. Killing the shells releases the session flocks;
 * the stale-session sweep of the next chroot wrapper call unmounts and removes their sessions.
 *
 * Blocking; call once at app start on an IO thread. Returns how many processes were signalled.
 */
fun reapOrphanedChrootProcesses(graceMillis: Long = 500L): Int {
    val myPid = Process.myPid()
    val myUid = Process.myUid()
    val orphans = ArrayList<Int>()
    val procDirs = File("/proc").listFiles() ?: return 0
    for (dir in procDirs) {
        val pid = dir.name.toIntOrNull() ?: continue
        if (pid <= 1 || pid == myPid) continue
        val root = runCatching { Os.readlink("/proc/$pid/root") }.getOrNull() ?: continue
        if (!root.startsWith(JAIL_WS_PREFIX)) continue
        if (runCatching { procUid(pid) }.getOrNull() != myUid) continue
        orphans.add(pid)
    }
    if (orphans.isEmpty()) return 0
    for (pid in orphans) killQuietly(pid, OsConstants.SIGTERM)
    var alive: List<Int> = orphans
    if (graceMillis > 0) {
        val deadline = System.currentTimeMillis() + graceMillis
        while (true) {
            alive = alive.filter { File("/proc/$it").exists() }
            if (alive.isEmpty() || System.currentTimeMillis() >= deadline) break
            Thread.sleep(20)
        }
    }
    for (pid in alive) killQuietly(pid, OsConstants.SIGKILL)
    return orphans.size
}

private fun killQuietly(pid: Int, signal: Int) {
    try {
        Os.kill(pid, signal)
    } catch (_: ErrnoException) {
        // already gone, or recycled to a pid we cannot signal
    }
}

private fun procUid(pid: Int): Int? {
    val line = File("/proc/$pid/status").useLines { lines ->
        lines.firstOrNull { it.startsWith("Uid:") }
    } ?: return null
    return line.trim().split(Regex("\\s+")).getOrNull(1)?.toIntOrNull()
}
