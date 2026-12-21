package me.rerere.workspace

import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Workspace shell runner backed by a chroot when the device has root and a seeded chroot
 * rootfs (WORKSPACE-DESIGN.md, "The chroot runner").
 *
 * Slice 1 is detection + fallback only: [availability] reports whether root and the rootfs
 * are present, and every call still goes to [fallback] (PRoot), so a rooted device behaves
 * exactly like today until the bootstrap slice lands.
 */
class ChrootShellRunner(
    private val fallback: WorkspaceShellRunner,
    private val rootfs: File = File(DEFAULT_ROOTFS),
    private val suCandidates: List<String> = DEFAULT_SU_PATHS,
    private val probeTimeoutMs: Long = PROBE_TIMEOUT_MS,
) : WorkspaceShellRunner {

    sealed class Availability {
        data class Ready(val su: String) : Availability()
        data class Unavailable(val reason: String) : Availability()
    }

    @Volatile
    private var cachedAvailability: Availability? = null

    /**
     * Probes once per process. The `su` probe only runs when the chroot rootfs directory
     * exists — that directory is only there on a device where root seeded it, so a stock
     * device never invokes `su` and never sees a root-manager prompt.
     */
    fun availability(): Availability {
        cachedAvailability?.let { return it }
        synchronized(this) {
            cachedAvailability?.let { return it }
            val result = detect()
            cachedAvailability = result
            return result
        }
    }

    // Slice 1: the chroot path is not wired yet; PRoot does the work.
    override fun execute(context: WorkspaceShellContext): WorkspaceCommandResult =
        fallback.execute(context)

    override fun startBackground(context: WorkspaceShellContext, id: String): WorkspaceBackgroundCommand =
        fallback.startBackground(context, id)

    override fun terminalLaunch(context: WorkspaceTerminalContext): WorkspaceTerminalLaunch? =
        fallback.terminalLaunch(context)

    private fun detect(): Availability {
        if (!rootfs.isDirectory) return Availability.Unavailable("rootfs missing: ${rootfs.absolutePath}")
        if (!WorkspaceManager.isUsableRootfs(rootfs)) {
            return Availability.Unavailable("rootfs has no bin/sh: ${rootfs.absolutePath}")
        }
        val su = suCandidates.firstOrNull { candidate ->
            candidate.contains('/') && File(candidate).exists()
        } ?: return Availability.Unavailable("no su binary found (${suCandidates.joinToString(", ")})")
        val uid = probeUid(su) ?: return Availability.Unavailable("su did not grant root ($su)")
        if (uid != 0) return Availability.Unavailable("su returned uid $uid ($su)")
        return Availability.Ready(su)
    }

    /** Fixed probe command (never AI input): `id -u` through [su]; null on timeout/failure. */
    private fun probeUid(su: String): Int? {
        return try {
            val process = ProcessBuilder(su, "-c", "id -u")
                .redirectErrorStream(true)
                .start()
            process.outputStream.close()
            if (!process.waitFor(probeTimeoutMs, TimeUnit.MILLISECONDS)) {
                process.destroyForcibly()
                return null
            }
            val output = process.inputStream.bufferedReader().use { it.readText() }
            if (process.exitValue() != 0) return null
            output.lineSequence().map { it.trim() }.lastOrNull { it.isNotEmpty() }?.toIntOrNull()
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        const val DEFAULT_ROOTFS = "/data/local/linux/root"
        val DEFAULT_SU_PATHS = listOf("/system/bin/su", "/data/adb/ksu/bin/su")
        private const val PROBE_TIMEOUT_MS = 2_000L
    }
}
