package me.rerere.workspace

import android.os.Process
import android.system.Os
import java.io.File

private const val JAIL_WS_PREFIX = "/data/local/linux/ws/"

/**
 * Kills jail processes left behind by a previous app process (WORKSPACE-DESIGN.md, "Root
 * assumptions and fragility").
 *
 * Background commands in the jail have no pty, so nothing SIGHUPs them when the app is killed,
 * and they inherited the session lock fd - the sweep then sees the session as live forever,
 * pinning its mounts and dir until reboot. The app (uid 10408, the jail's own uid) can read
 * same-uid `/proc/<pid>/root` and `/proc/<pid>/status` (hidepid=2 only hides other uids; the
 * root wrapper cannot see these processes), so a same-uid process whose root resolves under
 * `/data/local/linux/ws/` is an orphan of this app's chroot runner. The app cannot signal
 * `u:r:ksu:s0` processes itself, so the orphan pids are signalled through the wrapper's
 * `MODE=kill` request ([ChrootShellRunner.runKillRequest]), grouped by workspace root: the
 * wrapper chroots into that workspace's rootfs, setprivs to 10408 and runs kill there, same
 * uid and domain as the targets.
 *
 * Blocking; call once at app start on an IO thread. Returns how many processes were signalled.
 */
fun reapOrphanedChrootProcesses(filesDir: File): Int {
    val myPid = Process.myPid()
    val myUid = Process.myUid()
    val orphansByRoot = LinkedHashMap<String, MutableList<Int>>()
    val procDirs = File("/proc").listFiles() ?: return 0
    for (dir in procDirs) {
        val pid = dir.name.toIntOrNull() ?: continue
        if (pid <= 1 || pid == myPid) continue
        val root = runCatching { Os.readlink("/proc/$pid/root") }.getOrNull() ?: continue
        if (!root.startsWith(JAIL_WS_PREFIX)) continue
        if (runCatching { procUid(pid) }.getOrNull() != myUid) continue
        val rootName = root.removePrefix(JAIL_WS_PREFIX).substringBefore('/')
        if (rootName.isEmpty() || rootName.any { !(it.isLetterOrDigit() || it == '.' || it == '_' || it == '-') }) {
            continue
        }
        orphansByRoot.getOrPut(rootName) { ArrayList() }.add(pid)
    }
    if (orphansByRoot.isEmpty()) return 0
    val su = ChrootShellRunner.DEFAULT_SU_PATHS.firstOrNull { File(it).exists() } ?: return 0
    var signalled = 0
    for ((rootName, pids) in orphansByRoot) {
        val workspaceFiles = File(filesDir, "workspaces/$rootName/files")
        if (!workspaceFiles.isDirectory) continue
        if (ChrootShellRunner.runKillRequest(su, workspaceFiles, pids)) signalled += pids.size
    }
    return signalled
}

private fun procUid(pid: Int): Int? {
    val line = File("/proc/$pid/status").useLines { lines ->
        lines.firstOrNull { it.startsWith("Uid:") }
    } ?: return null
    return line.trim().split(Regex("\\s+")).getOrNull(1)?.toIntOrNull()
}
