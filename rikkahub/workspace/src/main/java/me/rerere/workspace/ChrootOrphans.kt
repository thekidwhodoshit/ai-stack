package me.rerere.workspace

import java.io.File

/**
 * Kills jail processes left behind by a previous app process (WORKSPACE-DESIGN.md, "Root
 * assumptions and fragility").
 *
 * Background commands in the jail have no pty, so nothing SIGHUPs them when the app is killed,
 * and they inherited the session lock fd - the sweep then sees the session as live forever,
 * pinning its mounts and dir until reboot. The app (the app uid) sees same-uid `/proc` entries
 * (hidepid=2 hides only other uids) but it cannot read `/proc/<pid>/root` or `/proc/<pid>/stat`
 * of the ksu-domain jail processes (SELinux; on device a force-stop left the orphan alive and
 * the app-side scan found nothing). So both the scan and the signal run in the wrapper's
 * `MODE=reap` request ([ChrootShellRunner.runReapRequest]), handled by the drop helper's
 * native `--reap` mode: as the app uid in the ksu domain it lists every process whose
 * `/proc/<pid>/root` is under `/data/local/linux/ws/`, then TERM / pause / KILL.
 *
 * Blocking; call once at app start on an IO thread. Returns how many processes were reported
 * killed (0 when the helper found none or no seeded rootfs was available to run it).
 */
fun reapOrphanedChrootProcesses(filesDir: File): Int {
    val su = ChrootShellRunner.DEFAULT_SU_PATHS.firstOrNull { File(it).exists() } ?: return 0
    val workspacesDir = File(filesDir, "workspaces")
    for (workspace in workspacesDir.listFiles().orEmpty()) {
        val workspaceFiles = File(workspace, "files")
        if (!workspaceFiles.isDirectory) continue
        // One request is enough (the helper scans all of /proc); it needs a seeded workspace
        // rootfs, so the first workspace whose request was answered wins.
        val reaped = ChrootShellRunner.runReapRequest(su, workspaceFiles)
        if (reaped != null) return reaped
    }
    return 0
}
