package me.rerere.workspace

import java.io.File
import java.util.Base64
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Workspace shell runner backed by a chroot when the device has root and a seeded chroot
 * rootfs (WORKSPACE-DESIGN.md, "The chroot runner").
 *
 * Everything is opt-in per workspace ([WorkspaceShellContext.useChroot] /
 * [WorkspaceTerminalContext.useChroot]): without the switch every call goes straight to
 * [fallback] (PRoot) and `su` is never run.
 *
 * Slice 2: the fixed root-owned wrapper (`/data/local/linux/chroot-run.sh`), the idempotent
 * bootstrap that seeds `/data/local/linux/ws/<root>/root` from the workspace's PRoot rootfs
 * (and fixes the PRoot artefacts), and [execute] through the wrapper. The request arrives on
 * the wrapper's stdin as one line of base64 fields, so the AI command is data and never an
 * argument to `su`; the `su -c` strings here are fixed constants.
 *
 * Slice 3: [startBackground] and [terminalLaunch] go through the same wrapper. A long-lived
 * consumer (a background command, a terminal tab) cannot share the per-workspace rootfs with
 * a foreground call — the wrapper's mounts there are global and would be torn down by the
 * next call — so it gets a private session root: a directory of symlinks into the shared
 * rootfs (`/shared`) plus its own `/workspace`, `/tmp` (the workspace temp dir, so the app
 * can read background logs), `/root` and `/dev` mounts. The wrapper forks a child that
 * becomes the jail (its pid is the jailed shell's; a keeper parent stays outside the jail
 * with the session lock); `execute` keeps the shared rootfs behind [execLock].
 *
 * Everything falls back to [fallback] when root is not available, when the bootstrap fails,
 * or when the wrapper rejects a request it can answer synchronously (foreground calls always;
 * a background start checks the pid file the wrapper writes once the jail is running).
 * The fallback is per workspace ([WorkspaceShellContext.fallbackToProot] /
 * [WorkspaceTerminalContext.fallbackToProot]): with it off a chroot failure is returned
 * instead of silently running the call on PRoot — `execute` gets a non-zero result whose
 * stderr names the reason, `startBackground` and `terminalLaunch` throw it.
 *
 * Seed trust (WORKSPACE-DESIGN.md): the wrapper runs nothing from the seeded rootfs as
 * root. The drop-priv helper is an executable shipped in the APK ([DROP_HELPER_LIB]),
 * installed root-owned 0700 beside the wrapper and executed by the wrapper as root: it
 * chroots into the jail, drops supplementary groups, gid/uid, the capability bounding set
 * and every capability, sets no_new_privs and execs the jail program. `setpriv` in the
 * rootfs is not used any more.
 *
 * untrusted_app transition (WORKSPACE-DESIGN.md): every request carries the app's own
 * SELinux context as an 8th field; the wrapper binds `/proc/<pid>/attr` into the jail root
 * as `/.attr` and passes the context to the helper, which writes it to `/.attr/current`
 * (a fresh open by the task that execs the shell) before the exec. The seeded tree is
 * relabeled for that domain at seed time: system tree `system_file`, jail `/root`
 * `app_data_file`; sessions relabel their root and `/dev` nodes. An empty context (the app
 * could not read `/proc/self/attr/current`) or a failed transition keeps the jail on ksu
 * and the call fails into the PRoot fallback.
 */
class ChrootShellRunner(
    private val fallback: WorkspaceShellRunner,
    private val suCandidates: List<String> = DEFAULT_SU_PATHS,
    private val nativeLibraryDir: File? = null,
    private val probeTimeoutMs: Long = PROBE_TIMEOUT_MS,
    private val logInfo: (String) -> Unit = {},
    private val logWarn: (String) -> Unit = {},
    private val onHealth: (String, ChrootHealth) -> Unit = { _, _ -> },
) : WorkspaceShellRunner {

    private val healthByRoot = ConcurrentHashMap<String, ChrootHealth>()

    /** 上一次 bootstrap 失败的原因 (按 linuxDir 路径); 成功时清掉。健康行拿它当 reason。 */
    private val bootstrapDetail = ConcurrentHashMap<String, String>()

    /** 该工作区最近一次已知的 chroot 健康结论; 还没判过 → UNKNOWN。 */
    fun health(root: String): ChrootHealth =
        healthByRoot[root] ?: ChrootHealth(ChrootHealthState.UNKNOWN)

    private fun report(root: String, state: ChrootHealthState, reason: String? = null) {
        val health = ChrootHealth(state, reason)
        healthByRoot[root] = health
        onHealth(root, health)
    }

    private fun reportFailure(root: String, linuxDir: File, reason: String) {
        val state = if (reason.startsWith("root unavailable")) ChrootHealthState.UNAVAILABLE else ChrootHealthState.DEGRADED
        val detail = if (reason == "rootfs bootstrap failed") {
            bootstrapDetail[linuxDir.absolutePath]?.let { "bootstrap failed: $it" } ?: reason
        } else reason
        report(root, state, detail)
    }

    /**
     * 强制重新判一次: 清掉进程内的 su 探测缓存和 bootstrap memo/backoff, 重跑探测 + 自检 +
     * seed, 返回新结论。工作区页的 Check 行用它。
     */
    fun check(root: String, linuxDir: File, useChroot: Boolean = true): ChrootHealth {
        if (!useChroot) {
            report(root, ChrootHealthState.UNKNOWN, null)
            return health(root)
        }
        synchronized(this) { cachedAvailability = null }
        forgetBootstrapState(linuxDir)
        bootstrapFailures.remove(linuxDir.absolutePath)
        bootstrapBackoffUntil.remove(linuxDir.absolutePath)
        val probed = availability()
        val result = when (probed) {
            is Availability.Unavailable ->
                ChrootHealth(ChrootHealthState.UNAVAILABLE, "root unavailable (${probed.reason})")
            is Availability.Ready ->
                if (ensureBootstrapped(probed.su, linuxDir)) {
                    ChrootHealth(ChrootHealthState.OK, null)
                } else {
                    val detail = bootstrapDetail[linuxDir.absolutePath]
                    ChrootHealth(ChrootHealthState.DEGRADED, "bootstrap failed: ${detail ?: "see log"}")
                }
        }
        healthByRoot[root] = result
        onHealth(root, result)
        return result
    }

    sealed class Availability {
        data class Ready(val su: String) : Availability()
        data class Unavailable(val reason: String) : Availability()
    }

    @Volatile
    private var cachedAvailability: Availability? = null

    /** Per workspace rootfs: true = wrapper installed + this workspace's rootfs seeded, false = failed. */
    private val bootstrapStates = ConcurrentHashMap<String, Boolean>()

    // One bootstrap at a time: foreground calls, background commands and the terminal can all
    // be the first chroot call of a workspace, and the seed wipes and recopies the rootfs.
    private val bootstrapLock = Any()

    // Workspaces whose file area has had the PRoot .l2s repair in this process (in-memory
    // only: the repair is content-driven, running it again or by hand is a no-op).
    private val repairedWorkspaces: MutableSet<String> = ConcurrentHashMap.newKeySet()

    // One chroot execution on the shared rootfs at a time: the wrapper binds the workspace at
    // the rootfs's single /workspace mount point, so two concurrent calls would race that
    // mount. Background commands and the terminal use their own session roots instead.
    private val execLock = ReentrantLock()

    // Bootstrap failures in a row per workspace (the linuxDir path) and the back-off
    // deadline (System.currentTimeMillis() until which the bootstrap is skipped). In-memory
    // only: an app restart retries at once. Three failures in a row back off for ten
    // minutes so a broken seed or wrapper is not re-run on every call.
    private val bootstrapFailures = ConcurrentHashMap<String, Int>()
    private val bootstrapBackoffUntil = ConcurrentHashMap<String, Long>()

    /** True while this workspace's bootstrap is backing off after repeated failures. */
    private fun inBootstrapBackoff(linuxDir: File): Boolean {
        val key = linuxDir.absolutePath
        val until = bootstrapBackoffUntil[key] ?: return false
        if (System.currentTimeMillis() < until) return true
        bootstrapBackoffUntil.remove(key)
        bootstrapFailures.remove(key)
        return false
    }

    // The app's own SELinux context (e.g. u:r:untrusted_app:s0:c152,c257,c512,c768), read
    // once per process; empty when /proc/self/attr/current cannot be read (the jail then
    // stays in the ksu domain, as before the transition).
    private val appContext: String by lazy {
        val raw = runCatching { File(PROC_SELF_ATTR_CURRENT).readText().trim() }.getOrNull().orEmpty()
        if (raw.isEmpty()) {
            logWarn("chroot: app context unavailable ($PROC_SELF_ATTR_CURRENT)")
        }
        raw
    }

    /**
     * Probes once per process whether the app can use `su`: the first existing candidate is
     * asked `id -u` (fixed probe, 2 s timeout) and must answer 0. A device without a su
     * binary never runs anything and never gets a root-manager prompt; on a rooted device a
     * refused grant reads as [Availability.Unavailable] and the PRoot fallback stays in use.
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

    override fun execute(context: WorkspaceShellContext): WorkspaceCommandResult {
        // Opt-in per workspace (WORKSPACE-DESIGN.md): without the switch everything stays on PRoot.
        if (!context.useChroot) {
            forgetBootstrapState(context.linuxDir)
            return fallback.execute(context)
        }
        val ready = when (val probed = availability()) {
            is Availability.Ready -> probed
            is Availability.Unavailable -> return executeFailed(context, "root unavailable (${probed.reason})")
        }
        if (inBootstrapBackoff(context.linuxDir)) {
            return executeFailed(context, "rootfs bootstrap backing off")
        }
        execLock.withLock {
            if (!ensureBootstrapped(ready.su, context.linuxDir)) {
                return executeFailed(context, "rootfs bootstrap failed")
            }
            bootstrapFailures.remove(context.linuxDir.absolutePath)
            repairWorkspaceOnce(context.filesDir, context.root)
            val result = try {
                ProcessBuilder(ready.su, "-c", WRAPPER_PATH)
                    .start()
                    .readResult(context.timeoutMillis, requestLine(context).toByteArray(Charsets.UTF_8))
            } catch (e: InterruptedException) {
                throw e
            } catch (e: Exception) {
                return executeFailed(context, "exec failed (${e.message})", logFallback = true)
            }
            if (result.exitCode == WRAPPER_ERROR_EXIT &&
                result.stdout.isEmpty() &&
                result.stderr.trimEnd().lineSequence().lastOrNull()
                    ?.startsWith(WRAPPER_ERROR_PREFIX) == true
            ) {
                val detail = result.stderr.trim().replace("\n", " ").takeLast(300)
                return executeFailed(context, "wrapper rejected the call ($detail)", logFallback = true)
            }
            report(context.root, ChrootHealthState.OK)
            return result
        }
    }

    /**
     * A foreground chroot call failed before running (or the wrapper rejected it): PRoot when
     * the workspace allows the fallback, else a non-zero result whose stderr carries the reason.
     */
    private fun executeFailed(
        context: WorkspaceShellContext,
        reason: String,
        logFallback: Boolean = false,
    ): WorkspaceCommandResult {
        reportFailure(context.root, context.linuxDir, reason)
        if (context.fallbackToProot) {
            if (logFallback) logWarn("chroot: $reason; falling back to PRoot")
            forgetBootstrapState(context.linuxDir)
            return fallback.execute(context)
        }
        logWarn("chroot: $reason; PRoot fallback disabled")
        return WorkspaceCommandResult(
            exitCode = CHROOT_FAILURE_EXIT,
            stdout = "",
            stderr = "chroot: $reason (PRoot fallback disabled)",
        )
    }

    /** A background chroot start failed: PRoot when allowed, else throw with the reason. */
    private fun backgroundFailed(
        context: WorkspaceShellContext,
        id: String,
        reason: String,
        logFallback: Boolean = false,
    ): WorkspaceBackgroundCommand {
        reportFailure(context.root, context.linuxDir, reason)
        if (context.fallbackToProot) {
            if (logFallback) logWarn("chroot: $reason; falling back to PRoot")
            forgetBootstrapState(context.linuxDir)
            return fallback.startBackground(context, id)
        }
        logWarn("chroot: $reason; PRoot fallback disabled")
        throw ChrootUnavailableException("chroot: $reason (PRoot fallback disabled)")
    }

    /** The chroot terminal cannot start: PRoot when allowed, else throw with the reason. */
    private fun terminalFailed(
        context: WorkspaceTerminalContext,
        reason: String,
    ): WorkspaceTerminalLaunch? {
        reportFailure(context.linuxDir.parentFile?.name ?: context.linuxDir.absolutePath, context.linuxDir, reason)
        if (context.fallbackToProot) {
            forgetBootstrapState(context.linuxDir)
            return fallback.terminalLaunch(context)
        }
        logWarn("chroot: $reason; PRoot fallback disabled")
        throw ChrootUnavailableException("chroot: $reason (PRoot fallback disabled)")
    }

    override fun startBackground(context: WorkspaceShellContext, id: String): WorkspaceBackgroundCommand {
        if (!context.useChroot) {
            forgetBootstrapState(context.linuxDir)
            return fallback.startBackground(context, id)
        }
        val ready = when (val probed = availability()) {
            is Availability.Ready -> probed
            is Availability.Unavailable -> return backgroundFailed(context, id, "root unavailable (${probed.reason})")
        }
        if (inBootstrapBackoff(context.linuxDir)) {
            return backgroundFailed(context, id, "rootfs bootstrap backing off")
        }
        if (!ensureBootstrapped(ready.su, context.linuxDir)) {
            return backgroundFailed(context, id, "rootfs bootstrap failed")
        }
        bootstrapFailures.remove(context.linuxDir.absolutePath)
        repairWorkspaceOnce(context.filesDir, context.root)
        val session = "$BACKGROUND_SESSION_PREFIX$id"
        return try {
            // The jailed shell writes its own pid here as the first step of its script (uid
            // the app uid, its own /tmp; root never writes into the agent-writable temp dir): the app
            // reads it to kill the tree and treats its appearance as "started".
            val controlDir = File(context.tempDir, CONTROL_DIR).apply { mkdirs() }
            val pidFile = File(controlDir, "$session.pid").apply { delete() }
            val logDir = File(context.tempDir, BACKGROUND_LOG_DIR).apply { mkdirs() }
            val logFile = File(logDir, "$id.log")
            val line = buildRequestLine(
                filesDir = context.filesDir.absolutePath,
                cwd = context.cwd,
                command = context.command,
                stdin = null,
                bindMounts = context.bindMounts,
                mode = MODE_EXEC,
                session = session,
                context = appContext,
            )
            // No redirectInput here: the wrapper reads the request line from stdin (the jail's
            // own stdin is /dev/null, set by the wrapper's `exec chroot ... < /dev/null`).
            // Redirecting stdin to /dev/null would leave the request nowhere and the wrapper
            // would die with "incomplete request" -> silent PRoot fallback (the 564 device run).
            val process = ProcessBuilder(ready.su, "-c", WRAPPER_PATH)
                .redirectErrorStream(true)
                .redirectOutput(logFile)
                .start()
            process.outputStream.use { out ->
                out.write(line.toByteArray(Charsets.UTF_8))
                out.flush()
            }
            if (!awaitSessionStart(process, pidFile)) {
                process.waitFor(REAP_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                val detail = runCatching { logFile.readText().trim().takeLast(300) }.getOrDefault("")
                return backgroundFailed(
                    context,
                    id,
                    "background wrapper rejected the call (${detail.replace("\n", " ")})",
                    logFallback = true,
                )
            }
            ChrootBackgroundCommand(process, logFile, "$BACKGROUND_LOG_PATH_DIR/$id.log", pidFile) { pids ->
                runKillRequest(ready.su, context.filesDir, pids)
            }
        } catch (e: InterruptedException) {
            throw e
        } catch (e: ChrootUnavailableException) {
            // the wrapper rejection above already refused with the fallback off: keep its reason
            throw e
        } catch (e: Exception) {
            backgroundFailed(context, id, "background exec failed (${e.message})", logFallback = true)
        }
    }

    override fun terminalLaunch(context: WorkspaceTerminalContext): WorkspaceTerminalLaunch? {
        if (!context.useChroot) {
            forgetBootstrapState(context.linuxDir)
            return fallback.terminalLaunch(context)
        }
        val ready = when (val probed = availability()) {
            is Availability.Ready -> probed
            is Availability.Unavailable -> return terminalFailed(context, "root unavailable (${probed.reason})")
        }
        if (inBootstrapBackoff(context.linuxDir)) {
            return terminalFailed(context, "rootfs bootstrap backing off")
        }
        if (!ensureBootstrapped(ready.su, context.linuxDir)) {
            return terminalFailed(context, "rootfs bootstrap failed")
        }
        bootstrapFailures.remove(context.linuxDir.absolutePath)
        repairWorkspaceOnce(context.filesDir, workspaceRootOf(context.linuxDir, context.filesDir))
        val session = TERMINAL_SESSION_PREFIX + UUID.randomUUID().toString().substring(0, 8)
        val line = buildRequestLine(
            filesDir = context.filesDir.absolutePath,
            cwd = "",
            command = "",
            stdin = null,
            bindMounts = context.bindMounts,
            mode = MODE_TERM,
            session = session,
            context = appContext,
        )
        // The process is `su` running the fixed wrapper on a pty: the wrapper silences the
        // echo, prints the handshake marker and only then reads the request line, which the
        // transport writes once it has seen the marker (ChrootTerminalTransport).
        return WorkspaceTerminalLaunch(
            executable = ready.su,
            cwd = context.filesDir.absolutePath,
            args = listOf("-c", WRAPPER_PATH),
            env = SU_ENV,
            startupRequest = line,
            startupMarker = TERMINAL_READY_MARKER,
        )
    }

    /**
     * Deletes this workspace's chroot state through the wrapper's `forget` mode: the seeded
     * rootfs copy and its sessions under `/data/local/linux/ws/<root>` are root-owned, so the
     * app cannot remove them itself when the workspace is deleted. Skips silently without root
     * (nothing root-owned to remove), logs the wrapper's answer (or its rejection) otherwise.
     */
    override fun forgetWorkspace(linuxDir: File) {
        forgetBootstrapState(linuxDir)
        val ready = availability() as? Availability.Ready ?: return
        execLock.withLock {
            val filesDir = File(linuxDir.parentFile, "files")
            val line = buildRequestLine(
                filesDir = filesDir.absolutePath,
                cwd = "",
                command = "",
                stdin = null,
                bindMounts = emptyList(),
                mode = MODE_FORGET,
                session = "",
            )
            try {
                val result = ProcessBuilder(ready.su, "-c", WRAPPER_PATH)
                    .start()
                    .readResult(FORGET_TIMEOUT_MS, line.toByteArray(Charsets.UTF_8))
                val lastLine = result.stderr.trimEnd().lineSequence().lastOrNull()
                if (result.exitCode == WRAPPER_ERROR_EXIT &&
                    result.stdout.isEmpty() &&
                    lastLine?.startsWith(WRAPPER_ERROR_PREFIX) == true
                ) {
                    logWarn("chroot: forget rejected (${result.stderr.trim().replace("\n", " ").takeLast(300)})")
                } else {
                    val detail = result.stdout.trim().lineSequence().lastOrNull().orEmpty()
                    if (detail.isNotEmpty()) logInfo(detail)
                    else logWarn("chroot: forget failed (exit=${result.exitCode})")
                }
            } catch (e: InterruptedException) {
                throw e
            } catch (e: Exception) {
                logWarn("chroot: forget failed (${e.message})")
            }
        }
    }

    /** Waits until the wrapper wrote the session pid file or exited; true = the jail is coming up. */
    private fun awaitSessionStart(process: Process, pidFile: File): Boolean {
        val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(SESSION_START_TIMEOUT_MS)
        while (true) {
            if (pidFile.isFile && pidFile.length() > 0) return true
            if (!process.isAlive) return pidFile.isFile && pidFile.length() > 0
            if (System.nanoTime() >= deadline) return true
            Thread.sleep(20)
        }
    }

    private fun detect(): Availability {
        val su = suCandidates.firstOrNull { File(it).exists() }
            ?: return unavailable("no su binary (${suCandidates.joinToString(", ")})")
        val uid = probeUid(su) ?: return unavailable("su did not grant root ($su)")
        if (uid != 0) return unavailable("su returned uid $uid ($su)")
        logInfo("chroot: root available ($su)")
        return Availability.Ready(su)
    }

    private fun unavailable(reason: String): Availability.Unavailable {
        logInfo("chroot: unavailable ($reason)")
        return Availability.Unavailable(reason)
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

    private enum class BootstrapOutcome { READY, DEFERRED, FAILED }

    /**
     * A PRoot call ran for this workspace (the switch is off or the chroot fell back): the
     * PRoot rootfs may have changed, so the next chroot call must re-run the bootstrap
     * fingerprint check instead of trusting this process's memo.
     */
    override fun rootfsChanged(linuxDir: File) {
        forgetBootstrapState(linuxDir)
    }

    private fun forgetBootstrapState(linuxDir: File) {
        bootstrapStates.remove(linuxDir.absolutePath)
    }

    /**
     * Counts a bootstrap failure for [key] (the linuxDir path); the third failure in a row
     * starts the back-off, after which [inBootstrapBackoff] skips the bootstrap until it
     * expires (then a fresh attempt is allowed, with the count starting over).
     */
    private fun recordBootstrapFailure(key: String) {
        val failures = (bootstrapFailures[key] ?: 0) + 1
        if (failures < BOOTSTRAP_FAILURE_LIMIT) {
            bootstrapFailures[key] = failures
            return
        }
        bootstrapFailures.remove(key)
        bootstrapBackoffUntil[key] = System.currentTimeMillis() + BOOTSTRAP_BACKOFF_MS
        val root = File(key).parentFile?.name ?: key
        logWarn("chroot: bootstrap failed $failures times in a row for $root; backing off for 10 minutes")
    }

    /**
     * Installs the fixed wrapper (its text is the stdin of a constant command) and seeds this
     * workspace's chroot rootfs from its PRoot rootfs when it is not there yet. Runs once per
     * process per workspace; a failure keeps the PRoot fallback for that workspace for the rest
     * of the process. A deferred re-seed (a live session) is not memoized: the next call retries.
     */
    private fun ensureBootstrapped(su: String, linuxDir: File): Boolean {
        val key = linuxDir.absolutePath
        bootstrapStates[key]?.let { return it }
        synchronized(bootstrapLock) {
            bootstrapStates[key]?.let { return it }
            return when (bootstrap(su, linuxDir)) {
                BootstrapOutcome.READY -> {
                    bootstrapStates[key] = true
                    bootstrapFailures.remove(key)
                    bootstrapDetail.remove(key)
                    true
                }
                // A live session defers the re-seed: keep the current rootfs and retry on the
                // next chroot call (do not memoize, or it would never be retried this process).
                BootstrapOutcome.DEFERRED -> true
                BootstrapOutcome.FAILED -> {
                    bootstrapStates[key] = false
                    recordBootstrapFailure(key)
                    false
                }
            }
        }
    }

    /**
     * Installs the wrapper and the drop-priv helper, re-seeds the chroot rootfs when the PRoot
     * rootfs changed since the last seed (WORKSPACE-DESIGN.md "Re-seed automation"), then runs
     * the seed script.
     */
    private fun bootstrap(su: String, linuxDir: File): BootstrapOutcome {
        return try {
            val jailUid = runCatching { readAppUid() }.getOrElse {
                logWarn("chroot: cannot determine the app uid (${it.message})")
                bootstrapDetail[linuxDir.absolutePath] = "cannot determine the app uid (${it.message})"
                return BootstrapOutcome.FAILED
            }
            val wrapper = wrapperScript(jailUid)
            val install = ProcessBuilder(su, "-c", INSTALL_WRAPPER_COMMAND)
                .start()
                .readResult(BOOTSTRAP_TIMEOUT_MS, wrapper.toByteArray(Charsets.UTF_8))
            if (install.exitCode != 0) {
                logWarn("chroot: wrapper install failed (exit=${install.exitCode}: ${install.stderr.trim().take(200)})")
                bootstrapDetail[linuxDir.absolutePath] = "wrapper install failed (exit=${install.exitCode})"
                return BootstrapOutcome.FAILED
            }
            val helper = nativeLibraryDir?.let { File(it, DROP_HELPER_LIB) }
            if (helper == null || !helper.isFile) {
                logWarn("chroot: drop helper missing (${helper?.absolutePath ?: "nativeLibraryDir not set"})")
                bootstrapDetail[linuxDir.absolutePath] = "drop helper missing"
                return BootstrapOutcome.FAILED
            }
            val installHelper = ProcessBuilder(su, "-c", INSTALL_HELPER_COMMAND)
                .start()
                .readResult(BOOTSTRAP_TIMEOUT_MS, helper.readBytes())
            if (installHelper.exitCode != 0) {
                logWarn(
                    "chroot: drop helper install failed (exit=${installHelper.exitCode}: " +
                        "${installHelper.stderr.trim().take(200)})"
                )
                bootstrapDetail[linuxDir.absolutePath] = "drop helper install failed (exit=${installHelper.exitCode})"
                return BootstrapOutcome.FAILED
            }
            val fingerprintFile = seedFingerprintFile(linuxDir)
            val fingerprint = runCatching { RootfsFingerprint.of(linuxDir) }.getOrNull()
            val stored = runCatching {
                fingerprintFile.takeIf { it.isFile }?.readText()?.trim()?.takeIf { it.isNotEmpty() }
            }.getOrNull()
            // No stored fingerprint (first run of this feature): baseline only, no re-seed.
            // A changed fingerprint: forget the chroot dir through the wrapper (refuses a live
            // session), then the seed script finds no marker and re-copies from the PRoot rootfs.
            if (fingerprint != null && stored != null && stored != fingerprint) {
                val root = linuxDir.parentFile?.name ?: linuxDir.absolutePath
                logInfo("chroot: reseed $root (PRoot rootfs changed)")
                if (!reseedForget(su, linuxDir)) {
                    logWarn("chroot: reseed deferred ($root)")
                    return BootstrapOutcome.DEFERRED
                }
            }
            val script = "SRC=" + linuxDir.absolutePath.shellQuote() + "\n" + bootstrapScript(jailUid)
            val seed = ProcessBuilder(su, "-c", "sh -s")
                .start()
                .readResult(BOOTSTRAP_TIMEOUT_MS, script.toByteArray(Charsets.UTF_8))
            if (seed.exitCode != 0) {
                val detail = seed.stderr.ifBlank { seed.stdout }.trim().take(600)
                logWarn("chroot: rootfs seed failed (exit=${seed.exitCode}: $detail)")
                // 自检失败的行 (chroot-check: <cap> failed …) 是给人看的那句; 没有就用粗原因
                bootstrapDetail[linuxDir.absolutePath] =
                    (detail.lineSequence().firstOrNull { it.startsWith("chroot-check:") }
                        ?: "seed failed (exit=${seed.exitCode})").take(200)
                return BootstrapOutcome.FAILED
            }
            val line = seed.stdout.trim().lineSequence().lastOrNull().orEmpty()
            logInfo(line.ifEmpty { "chroot: bootstrap ok" })
            if (fingerprint != null) {
                runCatching { fingerprintFile.writeText(fingerprint) }
                    .onFailure { logWarn("chroot: seed fingerprint write failed (${it.message})") }
            }
            BootstrapOutcome.READY
        } catch (e: InterruptedException) {
            throw e
        } catch (e: Exception) {
            logWarn("chroot: bootstrap failed (${e.message})")
            bootstrapDetail[linuxDir.absolutePath] = "bootstrap failed (${e.message})"
            BootstrapOutcome.FAILED
        }
    }

    /**
     * Forgets this workspace's chroot state through the wrapper's `MODE=forget` (it sweeps
     * stale sessions, refuses while a session's lock is held and rm -rf's the ws dir). True
     * when the dir is gone and the seed can re-create it from the PRoot rootfs.
     */
    private fun reseedForget(su: String, linuxDir: File): Boolean {
        val filesDir = File(linuxDir.parentFile, "files")
        val line = buildRequestLine(
            filesDir = filesDir.absolutePath,
            cwd = "",
            command = "",
            stdin = null,
            bindMounts = emptyList(),
            mode = MODE_FORGET,
            session = "",
        )
        return try {
            val result = ProcessBuilder(su, "-c", WRAPPER_PATH)
                .start()
                .readResult(FORGET_TIMEOUT_MS, line.toByteArray(Charsets.UTF_8))
            val lastLine = result.stderr.trimEnd().lineSequence().lastOrNull()
            if (result.exitCode == WRAPPER_ERROR_EXIT &&
                result.stdout.isEmpty() &&
                lastLine?.startsWith(WRAPPER_ERROR_PREFIX) == true
            ) {
                logWarn("chroot: reseed forget rejected (${result.stderr.trim().replace("\n", " ").takeLast(300)})")
                false
            } else if (result.exitCode != 0) {
                logWarn("chroot: reseed forget failed (exit=${result.exitCode})")
                false
            } else {
                val detail = result.stdout.trim().lineSequence().lastOrNull().orEmpty()
                if (detail.isNotEmpty()) logInfo(detail)
                true
            }
        } catch (e: InterruptedException) {
            throw e
        } catch (e: Exception) {
            logWarn("chroot: reseed forget failed (${e.message})")
            false
        }
    }

    private fun seedFingerprintFile(linuxDir: File): File = File(linuxDir.parentFile, SEED_FINGERPRINT_FILE)

    /**
     * One-time-per-process repair of PRoot `.l2s.*` artefacts in this workspace's file area
     * before the chroot uses it — a chroot cannot resolve proot's link2symlink targets
     * (WORKSPACE-DESIGN.md). Best-effort: a failure is logged and the call goes on.
     */
    private fun repairWorkspaceOnce(filesDir: File, root: String) {
        if (!repairedWorkspaces.add(filesDir.absolutePath)) return
        try {
            val result = WorkspaceL2sRepair.repair(filesDir, root)
            if (result.fixed > 0 || result.removed > 0 || result.unresolved > 0) {
                logInfo(
                    "chroot: workspace l2s repair $root: fixed=${result.fixed} " +
                        "removed=${result.removed} unresolved=${result.unresolved}"
                )
            }
        } catch (e: Exception) {
            logWarn("chroot: workspace l2s repair failed (${e.message})")
        }
    }

    private fun requestLine(context: WorkspaceShellContext): String =
        buildRequestLine(
            filesDir = context.filesDir.absolutePath,
            cwd = context.cwd,
            command = context.command,
            stdin = context.stdin,
            bindMounts = context.bindMounts,
            context = appContext,
        )

    private fun workspaceRootOf(linuxDir: File, filesDir: File): String =
        linuxDir.parentFile?.name ?: filesDir.parentFile?.name ?: ""

    companion object {
        const val DEFAULT_ROOTFS = "/data/local/linux/root"
        const val WRAPPER_PATH = "/data/local/linux/chroot-run.sh"

        /** Native library name of the drop-priv helper (an executable packaged as a native lib). */
        internal const val DROP_HELPER_LIB = "libchroot_drop.so"

        /** Where the helper is installed beside the wrapper and where the wrapper runs it from. */
        internal const val DROP_HELPER_PATH = "/data/local/linux/chroot-drop"

        /** The app's own SELinux context: the 8th request field (empty = stay in ksu). */
        internal const val PROC_SELF_ATTR_CURRENT = "/proc/self/attr/current"
        val DEFAULT_SU_PATHS = listOf("/system/bin/su", "/data/adb/ksu/bin/su")
        private const val PROBE_TIMEOUT_MS = 2_000L
        private const val BOOTSTRAP_TIMEOUT_MS = 120_000L

        /** Consecutive bootstrap failures per workspace before the back-off starts. */
        internal const val BOOTSTRAP_FAILURE_LIMIT = 3

        /** How long a workspace's bootstrap is skipped after that many failures in a row. */
        internal const val BOOTSTRAP_BACKOFF_MS = 10 * 60 * 1000L

        private const val SESSION_START_TIMEOUT_MS = 5_000L
        private const val REAP_TIMEOUT_MS = 1_000L
        private const val FORGET_TIMEOUT_MS = 30_000L
        private const val KILL_TIMEOUT_MS = 30_000L
        private const val WRAPPER_ERROR_EXIT = 125
        private const val WRAPPER_ERROR_PREFIX = "chroot-run:"

        /** Exit code of a failed chroot call returned to the caller when the PRoot fallback is off. */
        internal const val CHROOT_FAILURE_EXIT = 125

        /** Request modes of the wrapper's `MODE` field. */
        internal const val MODE_EXEC = "exec"
        internal const val MODE_TERM = "term"
        internal const val MODE_FORGET = "forget"
        internal const val MODE_KILL = "kill"
        internal const val MODE_REAP = "reap"

        /** Session ids of background commands / terminal tabs (the wrapper validates the charset). */
        internal const val BACKGROUND_SESSION_PREFIX = "bg-"
        internal const val TERMINAL_SESSION_PREFIX = "term-"

        /** Session control files live in the workspace temp dir (mounted at /tmp in the jail). */
        internal const val CONTROL_DIR = "rikkahub/chroot"
        internal const val BACKGROUND_LOG_DIR = "rikkahub/background"
        private const val BACKGROUND_LOG_PATH_DIR = "/tmp/rikkahub/background"

        /** App-side file (next to linux/ and files/) holding the PRoot rootfs fingerprint of the last seed. */
        internal const val SEED_FINGERPRINT_FILE = ".chroot-seed"

        /**
         * The interactive shell handshake: the wrapper prints it (an OSC title sequence, harmless
         * if it ever shows) after silencing the pty echo and before reading the request line.
         */
        internal const val TERMINAL_READY_MARKER = "\u001b]0;chroot-ready\u0007"

        /** Environment of the `su` process on the terminal's pty (the wrapper sets its own PATH). */
        private val SU_ENV = listOf(
            "PATH=/system/bin:/system/xbin:/sbin:/vendor/bin:/product/bin:/system_ext/bin",
            "ANDROID_ROOT=/system",
            "ANDROID_DATA=/data",
            "HOME=/",
            "TERM=xterm-256color",
        )

        /**
         * The fixed wrapper's request line: eight space-separated base64 fields
         * `FILES CWD CMD STDIN MOUNTS MODE SESSION CONTEXT` ("-" = empty), decoded by the
         * wrapper; CONTEXT is the app's own SELinux context (the untrusted_app transition).
         * Base64 keeps every field free of spaces and newlines, and the sync decoding keeps
         * whitespace-only byte payloads intact. The line ends with "\n" (the wrapper's `read`
         * sees a complete line; EOF without a newline makes `read` return nonzero on some
         * shells). MODE is "exec", "term", "forget", "kill" or "reap"; SESSION is "" for the
         * shared rootfs (foreground calls) or a session id for a private session root.
         */
        internal fun buildRequestLine(
            filesDir: String,
            cwd: String,
            command: String,
            stdin: ByteArray?,
            bindMounts: List<WorkspaceBindMount>,
            mode: String = MODE_EXEC,
            session: String = "",
            context: String = "",
        ): String {
            val encoder = Base64.getEncoder()
            fun text(value: String): String =
                if (value.isEmpty()) "-" else encoder.encodeToString(value.toByteArray(Charsets.UTF_8))
            val mounts = bindMounts.joinToString("\n") { "${it.source.absolutePath}\t${it.target}" }
            val stdinField = if (stdin == null || stdin.isEmpty()) "-" else encoder.encodeToString(stdin)
            return listOf(
                text(filesDir),
                text(cwd),
                text(command),
                stdinField,
                text(mounts),
                text(mode),
                text(session),
                text(context),
            ).joinToString(" ") + "\n"
        }

        /**
         * Runs a `MODE=kill` request for [filesDir]'s workspace: the drop helper's native
         * `--kill` mode drops to the app uid in the ksu domain and signals [pids] and their
         * descendants (TERM, a short pause, KILL).
         * The app cannot signal `u:r:ksu:s0` processes (KernelSU allows other domains only
         * `sigchld`) and the root wrapper has no CAP_KILL for the app uid (hidepid also hides the
         * tree from it), so this is the one path that reaches a jailed tree - the sender is a
         * app-uid ksu-domain helper process, the same uid and domain as the targets. Returns
         * true when the wrapper exited 0.
         */
        internal fun runKillRequest(
            su: String,
            filesDir: File,
            pids: List<Int>,
            timeoutMs: Long = KILL_TIMEOUT_MS,
        ): Boolean {
            if (pids.isEmpty()) return true
            val line = buildRequestLine(
                filesDir = filesDir.absolutePath,
                cwd = "",
                command = pids.joinToString(" "),
                stdin = null,
                bindMounts = emptyList(),
                mode = MODE_KILL,
                session = "",
            )
            return try {
                ProcessBuilder(su, "-c", WRAPPER_PATH)
                    .start()
                    .readResult(timeoutMs, line.toByteArray(Charsets.UTF_8))
                    .exitCode == 0
            } catch (e: InterruptedException) {
                throw e
            } catch (_: Exception) {
                false
            }
        }

        /**
         * Runs a `MODE=reap` request for [filesDir]'s workspace: the drop helper's native
         * `--reap` mode (the app uid in the ksu domain) lists every process whose
         * `/proc/<pid>/root` is under `/data/local/linux/ws/`, then TERM / pause / KILL. The app
         * cannot read `/proc/<pid>/root` of ksu-domain tasks, so the scan runs in the helper.
         * Returns the number of pids the helper reported (0 when it found none) or null when the
         * wrapper refused.
         */
        internal fun runReapRequest(
            su: String,
            filesDir: File,
            timeoutMs: Long = KILL_TIMEOUT_MS,
        ): Int? {
            val line = buildRequestLine(
                filesDir = filesDir.absolutePath,
                cwd = "",
                command = "",
                stdin = null,
                bindMounts = emptyList(),
                mode = MODE_REAP,
                session = "",
            )
            return try {
                val result = ProcessBuilder(su, "-c", WRAPPER_PATH)
                    .start()
                    .readResult(timeoutMs, line.toByteArray(Charsets.UTF_8))
                if (result.exitCode != 0) return null
                val report = result.stdout.lineSequence().firstOrNull { it.startsWith("reap:") }
                    ?: return null
                val pids = report.removePrefix("reap:").trim()
                if (pids.isEmpty() || pids == "none") 0 else pids.split(' ').size
            } catch (e: InterruptedException) {
                throw e
            } catch (_: Exception) {
                null
            }
        }

        // Fixed app constant: reads the wrapper text from stdin and installs it root-owned.
        private const val INSTALL_WRAPPER_COMMAND =
            "umask 077 && mkdir -p /data/local/linux && chown 0:0 /data/local/linux && " +
                "chmod 700 /data/local/linux && cat > /data/local/linux/chroot-run.sh && " +
                "chmod 700 /data/local/linux/chroot-run.sh && chown 0:0 /data/local/linux/chroot-run.sh"

        // Fixed app constant: reads the drop helper binary from stdin and installs it root-owned
        // 0700 beside the wrapper.
        private const val INSTALL_HELPER_COMMAND =
            "umask 077 && cat > /data/local/linux/chroot-drop && " +
                "chmod 700 /data/local/linux/chroot-drop && chown 0:0 /data/local/linux/chroot-drop"

        // NOTE: the scripts below use '§' for the shell '$' (Kotlin raw strings interpolate '$').

        /**
         * The root-owned wrapper at [WRAPPER_PATH]. Reads one request line from stdin, binds the
         * workspace files dir at `<rootfs>/workspace` (and the workspace temp dir at `/tmp`,
         * the extra bind mounts, a tmpfs `/dev` with mknod'ed nodes, `/dev/tty` and `/dev/shm`)
         * and runs the command in the jail as the app uid (substituted per script) through the drop-priv helper (the
         * helper chroots, drops and execs; the seeded rootfs never runs as root). Every
         * invocation first re-execs itself through the helper's `--mountns` mode (its own
         * private mount namespace; hardening queue item 3), so the binds exist only in that
         * call's namespace and vanish with its last process.
         *
         * MODE=exec on the shared rootfs (foreground calls): the wrapper unmounts everything in
         * its EXIT trap and exits with the command's status. MODE=exec with a SESSION (background
         * commands) and MODE=term (the terminal) get a private session root
         * `sessions/<id>/root` whose top-level entries are symlinks into the shared rootfs
         * (`/shared`) and whose mount points are real dirs. The wrapper forks: the child closes
         * the lock fd, binds its own /proc/<pid>/attr as /.attr, execs the helper and so is the
         * jailed shell (its pid, the pty for term, the exit status of the command); the parent
         * stays outside the jail as the keeper, holds the session lock (fd 9) until the child
         * has exited (hardening queue item 4 - the jailed shell has no lock fd to `flock(9,
         * LOCK_UN)` its own session dead), writes its pid to `sessions/<id>/pid` and its EXIT
         * trap purges the session dir. Session mounts are also removed by the stale-session
         * sweep at the start of a later call once the lock is free.
         */
        /**
         * The Android uid this app runs as. The jail must drop to exactly this uid: the bind
         * target `/workspace` and the temp dir are app-owned directories, and hidepid=2 only
         * shows the app its own `/proc`. It was hardcoded 10408 until the workspace wipe
         * reinstalled the app and Android issued a new uid (10409) — every chroot call then
         * died at the harness `cd /workspace` with EACCES on the app-owned bind target
         * (device run 2026-12-30). Read from /proc/self/status so it cannot drift again.
         */
        internal fun readAppUid(): Int =
            File("/proc/self/status").useLines { lines ->
                lines.firstOrNull { it.startsWith("Uid:") }
                    ?.trim()?.split(Regex("\\s+"))?.getOrNull(1)?.toIntOrNull()
            } ?: error("chroot: cannot read /proc/self/status Uid")

        /** Substitutes the numeric §UID placeholder first, then the § shell-dollar escape. */
        internal fun substituteUid(script: String, jailUid: Int): String =
            script.replace("§UID", jailUid.toString()).replace('§', '$')

        internal fun wrapperScript(jailUid: Int): String = substituteUid(WRAPPER_TEMPLATE, jailUid)
        internal fun bootstrapScript(jailUid: Int): String = substituteUid(BOOTSTRAP_TEMPLATE, jailUid)

        private val WRAPPER_TEMPLATE: String = """
            #!/system/bin/sh
            # AIStack chroot runner — installed root-owned (0700) by the app; lives outside the jail.
            # The request arrives on stdin as ONE line of 8 space-separated base64 fields:
            #   FILES CWD CMD STDIN MOUNTS MODE SESSION CONTEXT   ("-" = empty)
            # CONTEXT is the app's own SELinux context (untrusted_app transition) or "-".
            # MODE is "exec" (empty = exec), "term", "forget" or "kill"; SESSION is "-" (the
            # shared per-workspace rootfs; exec only) or a session id (a private session root
            # under sessions/<id>).
            # On a tty (the terminal) the wrapper silences the echo, prints the handshake marker
            # and only then reads the line, so typing cannot be read as the request.
            # Every invocation re-execs itself through the helper's --mountns mode first (a
            # private mount namespace per call, hardening queue item 3).
            PATH=/system/bin
            TAB=§(printf '\t')
            NL='
            '

            die() { echo "chroot-run: §*" >&2; exit 125; }
            dec() { [ "§1" = "-" ] && return 0; printf '%s' "§1" | base64 -d; }

            # One call, one private mount namespace (hardening queue item 3): the drop helper
            # unshares a copy of the global mount tree, makes every mount in it private and
            # execs this script again in it (same pid, same fds) - every mount made below is
            # private to this call and vanishes when its last process exits, so a wrapper
            # killed mid-call leaves nothing in the global namespace. AISTACK_MOUNTNS=1 comes
            # from the helper's fixed env and marks the second pass.
            [ -x /data/local/linux/chroot-drop ] || die "drop helper missing"
            if [ -z "§AISTACK_MOUNTNS" ]; then
              exec /data/local/linux/chroot-drop --mountns "§0" "§@"
            fi

            command -v base64 >/dev/null 2>&1 || die "base64 missing"

            TTY=0
            if [ -t 0 ]; then
              TTY=1
              stty -echo 2>/dev/null
              printf '\033]0;chroot-ready\007'
            fi

            IFS=' ' read -r FILES_B64 CWD_B64 CMD_B64 STDIN_B64 MOUNTS_B64 MODE_B64 SESSION_B64 CONTEXT_B64
            [ "§TTY" = 1 ] && stty echo 2>/dev/null
            if [ -z "§FILES_B64" ] || [ -z "§CWD_B64" ] || [ -z "§CMD_B64" ] || [ -z "§STDIN_B64" ] || [ -z "§MOUNTS_B64" ] || [ -z "§MODE_B64" ] || [ -z "§SESSION_B64" ] || [ -z "§CONTEXT_B64" ]; then
              die "incomplete request"
            fi

            FILES=§(dec "§FILES_B64") || die "bad files field"
            CWD=§(dec "§CWD_B64") || die "bad cwd field"
            CMD=§(dec "§CMD_B64") || die "bad command field"
            MOUNTS=§(dec "§MOUNTS_B64") || die "bad mounts field"
            MODE=§(dec "§MODE_B64"); [ -n "§MODE" ] || MODE=exec
            SESSION=§(dec "§SESSION_B64")
            CTX=§(dec "§CONTEXT_B64") || die "bad context field"
            case "§CTX" in
              '') ;;
              u:r:untrusted_app:s0|u:r:untrusted_app:s0:c*|u:r:untrusted_app_*:s0|u:r:untrusted_app_*:s0:c*) ;;
              *) die "context rejected" ;;
            esac
            case "§CTX" in
              *[!A-Za-z0-9_:,-]*) die "context rejected" ;;
            esac
            [ "§{#CTX}" -le 80 ] || die "context rejected"
            CTXARG="-"
            [ -n "§CTX" ] && CTXARG="§CTX"

            case "§MODE" in
              exec|term|forget|kill|reap) ;;
              *) die "mode rejected" ;;
            esac
            if [ "§MODE" = term ] && [ "§TTY" != 1 ]; then die "term needs a tty"; fi
            if [ "§MODE" = term ] && [ -n "§CMD" ]; then die "term takes no command"; fi

            case "§FILES" in
              /data/*/files/workspaces/*/files) ;;
              *) die "files dir rejected" ;;
            esac
            [ "§MODE" = forget ] || [ -d "§FILES" ] || die "files dir missing"

            # Rootfs per workspace: FILES is .../workspaces/<root>/files; the chroot rootfs and
            # its marker live under /data/local/linux/ws/<root>/ (seeded from that workspace's
            # own PRoot rootfs, so each workspace keeps its tools and /root).
            ROOTNAME=§{FILES#*/files/workspaces/}
            ROOTNAME=§{ROOTNAME%/files}
            case "§ROOTNAME" in
              ''|*[!A-Za-z0-9._-]*) die "workspace root rejected" ;;
            esac
            WSDIR="/data/local/linux/ws/§ROOTNAME"
            ROOT="§WSDIR/root"
            HELPER=/data/local/linux/chroot-drop
            WDIR=§{FILES%/files}
            TMPDIR="§WDIR/tmp"
            mkdir -p "§TMPDIR" 2>/dev/null
            # tmp is the app's dir (§UID-owned); chown it first so the chmod needs no FOWNER
            # (the KernelSU profile keeps no CAP_FOWNER; the jail's 1777 tmp is root-owned).
            chown 0:0 "§TMPDIR" 2>/dev/null && chmod 1777 "§TMPDIR" 2>/dev/null

            case "§CWD" in
              /*|*..*|*"'") die "cwd rejected" ;;
            esac
            case "§CWD" in
              *"§NL"*) die "cwd rejected" ;;
            esac

            if [ -n "§SESSION" ]; then
              case "§SESSION" in
                *[!A-Za-z0-9._-]*) die "session id rejected" ;;
              esac
              if [ "§SESSION" = . ] || [ "§SESSION" = .. ]; then die "session id rejected"; fi
            fi
            if [ "§MODE" = term ] && [ -z "§SESSION" ]; then die "term needs a session"; fi
            if [ -n "§SESSION" ] && [ "§STDIN_B64" != "-" ]; then die "stdin not supported in a session"; fi

            [ "§MODE" = forget ] || [ -e "§ROOT/bin/sh" ] || [ -L "§ROOT/bin/sh" ] || die "rootfs missing"
            [ "§MODE" = forget ] || [ -x "§HELPER" ] || die "drop helper missing"

            # Session liveness is an flock on sessions/<id>/lock: the session's shell inherits the
            # locked fd, so the lock is held for as long as the session has a process. /proc/<pid>
            # cannot be used - the wrapper (uid 0, no CAP_SYS_PTRACE, not in gid 3009) cannot see
            # uid-§UID processes under Android's /proc hidepid=2, and a live session's pid then
            # reads as gone (the 564 bug: the sweep tore down live terminal/background sessions).
            HAVE_FLOCK=0
            command -v flock >/dev/null 2>&1 && HAVE_FLOCK=1

            # Removes a session dir: unmounts whatever the session mounted under it (deepest
            # first), then removes the tree - never across a mount that is still active, so a
            # stuck bind can never turn rm -rf into a delete of the workspace files.
            purge_session() {
              MS=""
              while read -r m_dev m_mnt m_rest; do
                case "§m_mnt" in
                  "§1"/*) MS="§MS§m_mnt§NL" ;;
                esac
              done < /proc/mounts
              if [ -n "§MS" ]; then
                printf '%s' "§MS" | sort -r | while IFS= read -r m_mnt; do
                  [ -n "§m_mnt" ] && umount "§m_mnt" 2>/dev/null
                done
              fi
              LEFT=""
              while read -r m_dev m_mnt m_rest; do
                case "§m_mnt" in
                  "§1"/*) LEFT=1 ;;
                esac
              done < /proc/mounts
              if [ -n "§LEFT" ]; then
                echo "chroot-run: session kept (mounts active): §1" >&2
                return 1
              fi
              rm -rf "§1"
              return 0
            }

            # Sessions of a dead process (a previous app run, a closed tab, an ended background
            # command) left their mounts behind. A session is alive while its lock is held:
            # flock -n on the lock fd succeeds only when no process of the session is left (the
            # test child's fd closes on exit, so a free lock is not kept). Without flock nothing
            # is swept - leaving a dir is safer than unmounting a live session.
            SESSIONS="§WSDIR/sessions"
            if [ "§HAVE_FLOCK" = 1 ] && [ -d "§SESSIONS" ]; then
              for d in "§SESSIONS"/*; do
                [ -d "§d" ] || continue
                if [ -e "§d/lock" ]; then
                  if flock -n 8 8<"§d/lock" 2>/dev/null; then
                    purge_session "§d"
                  fi
                else
                  # no lock: a session made before the lock protocol
                  purge_session "§d"
                fi
              done
            fi

            # MODE=forget: the workspace is being deleted, remove its root-owned state (the
            # seeded rootfs copy and any sessions left after the sweep above) - the app cannot
            # delete /data/local/linux/ws/<root> itself. A live session refuses the forget.
            if [ "§MODE" = forget ]; then
              [ -n "§CMD" ] && die "forget takes no command"
              [ -n "§SESSION" ] && die "forget takes no session"
              if [ -d "§SESSIONS" ]; then
                for d in "§SESSIONS"/*; do
                  [ -d "§d" ] || continue
                  if [ "§HAVE_FLOCK" = 1 ] && [ -e "§d/lock" ] && ! flock -n 8 8<"§d/lock" 2>/dev/null; then
                    die "session in use"
                  fi
                  purge_session "§d" || die "session not removable"
                done
              fi
              rm -rf "§WSDIR" 2>/dev/null
              if [ -e "§WSDIR" ]; then die "workspace state not removable"; fi
              echo "chroot-forget: removed §WSDIR"
              exit 0
            fi

            # MODE=kill / MODE=reap: signal a session's process tree (kill, CMD = pid list) or
            # every orphaned jail process (reap, no CMD) from inside the jail's own uid and
            # domain. The app is untrusted_app: it cannot signal u:r:ksu:s0 processes (KernelSU
            # allows other domains only sigchld) and it cannot read their /proc/<pid>/stat or
            # /proc/<pid>/root, so kill passes only the session's root pid and reap passes
            # nothing. This wrapper cannot see uid-§UID /proc (hidepid) and has no CAP_KILL for
            # uid §UID. So the drop helper runs its own native --kill / --reap mode (context
            # -): it drops to uid §UID in the ksu domain, reads /proc/<pid>/stat and
            # /proc/<pid>/root of the jailed processes itself, expands the PPid tree (kill) or
            # picks every process rooted under /data/local/linux/ws/ (reap), then TERM, half a
            # second, KILL. No seeded-tree /bin/sh runs in the ksu domain and no private root
            # is built: the helper needs only /proc (hardening queue item 2).
            if [ "§MODE" = kill ] || [ "§MODE" = reap ]; then
              [ -n "§SESSION" ] && die "kill takes no session"
              if [ "§MODE" = kill ]; then
                [ -n "§CMD" ] || die "kill takes a pid list"
                [ "§{#CMD}" -le 4000 ] || die "pid list too long"
                printf '%s\n' "§CMD" | grep -Eq '^[0-9]+( [0-9]+)*$' || die "bad pid list"
                "§HELPER" "§ROOT" §UID §UID "-" --kill §CMD
              else
                [ -n "§CMD" ] && die "reap takes no command"
                "§HELPER" "§ROOT" §UID §UID "-" --reap
              fi
              exit §?
            fi

            IN=""
            EXTRA_MOUNTS=""
            SDIR=""
            SROOT=""
            CHROOT_ROOT="§ROOT"

            if [ -n "§SESSION" ]; then
              mkdir -p "§SESSIONS" || die "sessions dir failed"
              chown 0:0 "§SESSIONS" 2>/dev/null
              chmod 700 "§SESSIONS" 2>/dev/null
              SDIR="§SESSIONS/§SESSION"
              if [ -e "§SDIR" ]; then
                if [ "§HAVE_FLOCK" = 1 ] && [ -e "§SDIR/lock" ] && ! flock -n 8 8<"§SDIR/lock" 2>/dev/null; then
                  die "session id in use"
                fi
                purge_session "§SDIR" || die "stale session not removable"
              fi
              # a failure before the fork unmounts and removes the session again; after the
              # fork this keeper's trap runs once the jailed child has exited (the wait
              # below), or when the keeper itself dies
              trap 'purge_session "§SDIR"' EXIT
              NEW="§SESSIONS/.new-§§-§SESSION"
              rm -rf "§NEW" 2>/dev/null
              mkdir -p "§NEW/root" || die "session dir failed"
              chown 0:0 "§NEW" 2>/dev/null
              chmod 700 "§NEW" 2>/dev/null
              # pid for debugging (this keeper's pid; the jailed shell writes its own pid
              # into the workspace temp dir); the lock below tells a live session from a
              # dead one
              printf '%s\n' "§§" > "§NEW/pid" || die "session pid failed"
              # /system/bin/sh is mksh: it marks fds above 2 opened by `exec n>` close-on-exec
              # for every child command, so `flock -n 9` alone gets EBADF. A dup-self
              # redirection (`9>&9`) clears close-on-exec for that one command, so fd 9 is
              # passed to flock. The fd stays with this keeper process - the jailed child is
              # forked with `exec 9>&-`, so the shell in the jail has no lock fd and cannot
              # flock(9, LOCK_UN) its own session dead (hardening queue item 4).
              exec 9>"§NEW/lock" || die "session lock failed"
              if [ "§HAVE_FLOCK" = 1 ]; then
                flock -n 9 9>&9 || die "session lock busy"
              fi
              mv "§NEW" "§SDIR" || die "session move failed"
              SROOT="§SDIR/root"
              CHROOT_ROOT="§SROOT"
              mkdir -p "§SROOT" "§SROOT/shared" "§SROOT/workspace" "§SROOT/dev" "§SROOT/tmp" "§SROOT/root" || die "session root failed"
              # The session root is the jail's / : untrusted_app must be able to search and
              # read it (system_file: r_dir_perms for every domain), and the symlinks created
              # below inherit its type.
              chcon u:object_r:system_file:s0 "§SROOT" || die "session relabel failed"
              mount --bind "§ROOT" "§SROOT/shared" || die "session shared bind failed"
              # the shared rootfs is the system tree via /shared; the mount points are real dirs
              for e in "§ROOT"/* "§ROOT"/.[!.]* "§ROOT"/..?*; do
                [ -e "§e" ] || [ -L "§e" ] || continue
                n=§{e##*/}
                case "§n" in
                  shared|workspace|dev|tmp|root|.attr) continue ;;
                esac
                ln -s "shared/§n" "§SROOT/§n" || die "session link failed"
              done
            else
              cleanup() {
                if [ -n "§EXTRA_MOUNTS" ]; then
                  while IFS="§TAB" read -r m_src m_tgt; do
                    [ -n "§m_tgt" ] && umount "§ROOT§m_tgt" 2>/dev/null
                  done <<EOF
            §EXTRA_MOUNTS
            EOF
                fi
                umount "§ROOT/.attr" 2>/dev/null
                rmdir "§ROOT/.attr" 2>/dev/null
                umount "§ROOT/workspace" 2>/dev/null
                umount "§ROOT/tmp" 2>/dev/null
                umount "§ROOT/dev" 2>/dev/null
                [ -n "§IN" ] && rm -f "§IN"
                return 0
              }
              trap cleanup EXIT
            fi

            # Decoded stdin goes to /data/local/linux (0700 root, OUTSIDE the jail): the jail's
            # /tmp is agent-writable, so a symlink planted there for a guessed pid would turn
            # the root redirection into a root write. The chrooted shell only needs fd 0.
            if [ "§STDIN_B64" != "-" ]; then
              IN="/data/local/linux/.in.§§"
              dec "§STDIN_B64" > "§IN" || { rm -f "§IN"; die "bad stdin field"; }
            fi

            mkdir -p "§CHROOT_ROOT/workspace" || die "mkdir workspace failed"
            umount "§CHROOT_ROOT/workspace" 2>/dev/null
            mount --bind "§FILES" "§CHROOT_ROOT/workspace" || die "workspace bind failed"

            # /tmp in the jail is the workspace temp dir: the app can read background logs there
            # (the root-owned rootfs is not reachable by the app) and it is wiped at app start
            # like the PRoot rootfs's /tmp was.
            mkdir -p "§CHROOT_ROOT/tmp" || die "mkdir tmp failed"
            umount "§CHROOT_ROOT/tmp" 2>/dev/null
            mount --bind "§TMPDIR" "§CHROOT_ROOT/tmp" || die "tmp bind failed"

            if [ -n "§SESSION" ]; then
              # the session's /root is the shared home, so files written there persist
              if [ -d "§ROOT/root" ]; then
                umount "§SROOT/root" 2>/dev/null
                mount --bind "§ROOT/root" "§SROOT/root" || die "root bind failed"
              fi
            fi

            mkdir -p "§CHROOT_ROOT/dev" || die "mkdir dev failed"
            umount "§CHROOT_ROOT/dev" 2>/dev/null
            # Android toybox mount only autodetects a bind for reg-on-reg / dir-on-dir, so a
            # char-device bind (/dev/null) falls into its losetup path; a minimal tmpfs with
            # mknod'ed nodes is the /dev the jail gets (needs CAP_MKNOD in the profile).
            mount -t tmpfs -o mode=755 tmpfs "§CHROOT_ROOT/dev" || die "dev tmpfs failed"
            mknod "§CHROOT_ROOT/dev/null" c 1 3 || die "mknod null failed"
            mknod "§CHROOT_ROOT/dev/zero" c 1 5 || die "mknod zero failed"
            mknod "§CHROOT_ROOT/dev/full" c 1 7 || die "mknod full failed"
            mknod "§CHROOT_ROOT/dev/random" c 1 8 || die "mknod random failed"
            mknod "§CHROOT_ROOT/dev/urandom" c 1 9 || die "mknod urandom failed"
            chmod 666 "§CHROOT_ROOT/dev/null" "§CHROOT_ROOT/dev/zero" "§CHROOT_ROOT/dev/full" "§CHROOT_ROOT/dev/random" "§CHROOT_ROOT/dev/urandom"
            # /dev/tty (5:0) is the caller's controlling terminal: the interactive shell needs it
            # to take the terminal over, and ssh/less/git prompts open it.
            mknod "§CHROOT_ROOT/dev/tty" c 5 0 2>/dev/null && chmod 666 "§CHROOT_ROOT/dev/tty" || echo "chroot-run: mknod tty failed" >&2
            mkdir -p "§CHROOT_ROOT/dev/shm" && chmod 1777 "§CHROOT_ROOT/dev/shm" || die "dev shm failed"
            # The tmpfs nodes are tmpfs-typed by default; untrusted_app has no tmpfs:chr_file
            # access but rw to the device types domain.te grants every domain. The labels are
            # the phone's own /dev labels (ls -Z /dev): urandom is random_device (this policy
            # has no urandom_device - chcon to it returns EINVAL), full is the generic device
            # type, tty is owntty_device (the pty the shell is attached to). /dev/shm becomes
            # app_data_file so the jail can still create files there.
            chcon u:object_r:null_device:s0 "§CHROOT_ROOT/dev/null" || die "chcon null failed"
            chcon u:object_r:zero_device:s0 "§CHROOT_ROOT/dev/zero" || die "chcon zero failed"
            chcon u:object_r:device:s0 "§CHROOT_ROOT/dev/full" 2>/dev/null
            chcon u:object_r:random_device:s0 "§CHROOT_ROOT/dev/random" || die "chcon random failed"
            chcon u:object_r:random_device:s0 "§CHROOT_ROOT/dev/urandom" || die "chcon urandom failed"
            chcon u:object_r:owntty_device:s0 "§CHROOT_ROOT/dev/tty" 2>/dev/null
            chcon u:object_r:app_data_file:s0 "§CHROOT_ROOT/dev/shm" || die "chcon shm failed"

            if [ -n "§MOUNTS" ]; then
              while IFS="§TAB" read -r m_src m_tgt; do
                [ -n "§m_src" ] || continue
                case "§m_src" in
                  /data/*|/storage/*) ;;
                  *) die "mount source rejected: §m_src" ;;
                esac
                # skip a missing source like PRoot does (-b is only added when the source
                # exists): the app deletes files/tool_outputs at every start and its re-create
                # races that, which made every chroot call die on "bind failed: /tool_outputs"
                [ -e "§m_src" ] || continue
                case "§m_tgt" in
                  /*) ;;
                  *) die "mount target rejected: §m_tgt" ;;
                esac
                case "§m_tgt" in
                  /|/workspace|/workspace/*|/dev|/dev/*) die "mount target rejected: §m_tgt" ;;
                esac
                # in a session root the top-level dirs are symlinks into /shared: a target below
                # one of them gets a real dir so the bind never lands in the shared tree
                if [ -n "§SESSION" ]; then
                  top=§{m_tgt#/}
                  top=§{top%%/*}
                  if [ -L "§CHROOT_ROOT/§top" ]; then rm -f "§CHROOT_ROOT/§top"; fi
                fi
                mkdir -p "§CHROOT_ROOT§m_tgt" || die "mkdir target failed: §m_tgt"
                umount "§CHROOT_ROOT§m_tgt" 2>/dev/null
                mount --bind "§m_src" "§CHROOT_ROOT§m_tgt" || die "bind failed: §m_tgt"
                EXTRA_MOUNTS="§EXTRA_MOUNTS§m_src§TAB§m_tgt§NL"
              done <<EOF
            §MOUNTS
            EOF
            fi

            SCRIPT="export HOME=/root
            export PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
            export LANG=C.UTF-8
            export LC_ALL=C.UTF-8
            export TERM=xterm-256color
            export CI=true
            export NO_COLOR=1
            export PAGER=cat
            export WORKSPACE_MODE=chroot
            cd -- '/workspace/§CWD' || exit 1
            §CMD"

            if [ -n "§SESSION" ]; then
              # A session (the terminal tab or a background command) runs as a forked child;
              # this process is the keeper: it stays outside the jail, holds the session lock
              # (fd 9) until the child has exited, then exits with the child's status and its
              # EXIT trap purges the session dir (hardening queue item 4: the jailed shell has
              # no lock fd, so it cannot flock(9, LOCK_UN) its own session dead). The child
              # closes fd 9, binds its own /proc/<pid>/attr as /.attr for the untrusted_app
              # transition, and execs the helper - the pid, the pty (term) and the exit
              # status the app sees are the child's.
              (
                exec 9>&-
                if [ -n "§CTX" ]; then
                  # untrusted_app transition: /.attr is this task's own /proc/<pid>/attr; the
                  # helper writes the context to /.attr/current before it execs the jail
                  # program (the same task). The pid is this subshell's: mksh's §BASHPID (§§
                  # stays the keeper's pid in a subshell); on a shell without it, the shell's
                  # own `read` of /proc/self/stat.
                  SELF="§BASHPID"
                  if [ -z "§SELF" ]; then
                    read -r STATLINE < /proc/self/stat || die "attr pid failed"
                    SELF=§{STATLINE%% *}
                  fi
                  [ -n "§SELF" ] || die "attr pid failed"
                  mkdir -p "§CHROOT_ROOT/.attr" || die "attr dir failed"
                  umount "§CHROOT_ROOT/.attr" 2>/dev/null
                  mount --bind "/proc/§SELF/attr" "§CHROOT_ROOT/.attr" || die "attr bind failed"
                fi
                if [ "§MODE" = term ]; then
                  # interactive terminal: the helper chroots and drops to §UID, then the
                  # jail shell; exec keeps the pid.
                  exec "§HELPER" "§CHROOT_ROOT" §UID §UID "§CTXARG" \
                    /usr/bin/env -i HOME=/root PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin \
                    TERM=xterm-256color LANG=C.UTF-8 LC_ALL=C.UTF-8 USER=workspace WORKSPACE_MODE=chroot \
                    /bin/sh -c 'cd /workspace || exit 1
            if [ -x /bin/bash ]; then export SHELL=/bin/bash; exec /bin/bash -i; fi
            export SHELL=/bin/sh; exec /bin/sh -i'
                fi
                # background command: the child becomes the jail, so its pid is the jailed
                # shell's (the app kills the tree under it) and its exit code is the command's.
                # The pid FILE is written by the jailed shell itself (uid §UID, into its own
                # /tmp = the workspace temp dir): root must never write into the
                # agent-writable temp dir, a planted symlink there would turn the root
                # redirection into a root write at a chosen path. $$ below is the exec
                # chain's pid, i.e. the jailed shell's, because exec preserves the pid.
                SCRIPT="mkdir -p /tmp/rikkahub/chroot 2>/dev/null
            printf '%s\n' \"\$\$\" > \"/tmp/rikkahub/chroot/§SESSION.pid\" 2>/dev/null
            §SCRIPT"
                exec "§HELPER" "§CHROOT_ROOT" §UID §UID "§CTXARG" /bin/sh -c "§SCRIPT" < /dev/null
              ) &
              wait §!
              exit §?
            fi

            # Foreground call on the shared rootfs: a child sh (new pid) binds its own
            # /proc/<pid>/attr into the root when a context is requested, then becomes the
            # helper and the jail shell - the task that writes /.attr/current is the task that
            # execs the program. The parent keeps the EXIT trap and the exit status.
            FIN=§{IN:-/dev/null}
            /system/bin/sh -c 'R="§1"; X="§2"; shift 2
            if [ "§X" != "-" ]; then
              mkdir -p "§R/.attr" || { echo "chroot-run: attr dir failed" >&2; exit 125; }
              umount "§R/.attr" 2>/dev/null
              mount --bind "/proc/§§/attr" "§R/.attr" || { echo "chroot-run: attr bind failed" >&2; exit 125; }
            fi
            exec "§@"' sh "§CHROOT_ROOT" "§CTXARG" "§HELPER" "§CHROOT_ROOT" §UID §UID "§CTXARG" /bin/sh -c "§SCRIPT" < "§FIN"
            exit §?
        """.trimIndent()

        /**
         * Seeds this workspace's chroot rootfs `/data/local/linux/ws/<root>/root` from `$SRC`
         * (its PRoot rootfs; `<root>` derived from `$SRC`'s `.../workspaces/<root>/linux`) unless
         * the completion marker `/data/local/linux/ws/<root>/.seeded` and `bin/sh`, `tmp`,
         * `var/tmp` all exist (a partial tree is wiped and redone): copies preserving symlinks,
         * replaces the PRoot `.l2s.*` links that point back into the app rootfs with real
         * copies, creates `tmp`/`var/tmp` when the source has none (cleanupAllTempDirs deletes
         * the PRoot rootfs's tmp at app start), makes every directory 755 (RootfsInstaller
         * leaves them 0700, which blocks the dropped uid), tmp 1777, root-owned, with the
         * workspace dir 0700; then adds the app-uid `workspace` passwd/group entry (id and
         * ssh need it — ssh refuses to run for an unknown uid) and chmods `/etc/resolv.conf`
         * 644 (RootfsPatcher wrote it 0600 root, DNS needs it readable).
         */
        private val BOOTSTRAP_TEMPLATE: String = """
            PATH=/system/bin
            ROOTNAME=§{SRC#*/workspaces/}
            ROOTNAME=§{ROOTNAME%/linux}
            case "§ROOTNAME" in
              ''|*[!A-Za-z0-9._-]*) echo "chroot-bootstrap: bad workspace root" >&2; exit 1 ;;
            esac
            ROOT=/data/local/linux/ws/§ROOTNAME/root
            MARKER=/data/local/linux/ws/§ROOTNAME/.seeded.v8


            # Self-check of the KernelSU profile primitives the wrapper needs (WORKSPACE-DESIGN.md,
            # "Root configuration the app cannot see"): each one tried in a scratch dir, one line
            # per failure naming the capability, so a broken profile is a one-line diagnosis
            # instead of a random "wrapper rejected the call". Runs on every bootstrap, before
            # the rootfs-present shortcut.
            CHECKFAIL=""
            check_fail() { CHECKFAIL="§CHECKFAIL §1"; echo "chroot-check: §1 failed (§2)" >&2; }
            SC="/data/local/linux/.check.§§"
            rm -rf "§SC" 2>/dev/null
            if ! mkdir -p "§SC/src" "§SC/dst" "§SC/tmp" 2>/dev/null; then
              check_fail "scratch dir (DAC_OVERRIDE)" "mkdir §SC"
            else
              if ! ls "§SRC/.." >/dev/null 2>&1; then
                check_fail "mount namespace (Global)" "cannot see §SRC/.."
              fi
              echo x > "§SC/src/f" 2>/dev/null
              if ! mount --bind "§SC/src" "§SC/dst" 2>/dev/null; then
                check_fail "bind mount (SYS_ADMIN)" "mount --bind"
              else
                umount "§SC/dst" 2>/dev/null
              fi
              if ! mount -t tmpfs -o mode=755 tmpfs "§SC/tmp" 2>/dev/null; then
                check_fail "tmpfs mount (SYS_ADMIN)" "mount -t tmpfs"
              else
                umount "§SC/tmp" 2>/dev/null
              fi
              if ! mknod "§SC/null" c 1 3 2>/dev/null; then
                check_fail "mknod (MKNOD)" "mknod c 1 3"
              fi
              if ! chown §UID:§UID "§SC/src/f" 2>/dev/null; then
                check_fail "chown (CHOWN)" "chown §UID:§UID"
              fi
              # The FOWNER probe (chmod on a §UID-owned file) went away with CAP_FOWNER:
              # the profile keeps no CAP_FOWNER, the seed chowns before it chmods and the
              # tmp dir is chowned 0:0 first.
              if ! chroot / /system/bin/sh -c : >/dev/null 2>&1; then
                check_fail "chroot (SYS_CHROOT)" "chroot / /system/bin/sh -c :"
              fi
              rm -rf "§SC" 2>/dev/null
            fi
            if [ -n "§CHECKFAIL" ]; then
              echo "chroot-check: FAILED:§CHECKFAIL - fix the AIStack KernelSU profile and re-apply it to dev.aistack" >&2
              exit 1
            fi
            if [ -e "§MARKER" ]; then
              if [ -e "§ROOT/bin/sh" ] || [ -L "§ROOT/bin/sh" ]; then
                if [ -d "§ROOT/tmp" ] && [ -d "§ROOT/var/tmp" ]; then
                  echo "chroot-bootstrap: rootfs present"
                  exit 0
                fi
              fi
            fi
            [ -d "§SRC" ] || { echo "chroot-bootstrap: no PRoot rootfs at §SRC" >&2; exit 1; }
            umask 077
            rm -f "§MARKER"
            mkdir -p "/data/local/linux/ws/§ROOTNAME" || exit 1
            chown 0:0 /data/local/linux /data/local/linux/ws "/data/local/linux/ws/§ROOTNAME" || exit 1
            chmod 700 /data/local/linux /data/local/linux/ws "/data/local/linux/ws/§ROOTNAME" || exit 1
            rm -rf "§ROOT" && mkdir -p "§ROOT" || exit 1
            cp -a "§SRC/." "§ROOT/" || { echo "chroot-bootstrap: copy failed" >&2; exit 1; }
            SRC_DATA=§(printf '%s' "§SRC" | sed 's#^/data/user/0/#/data/data/#')
            # The seed source is agent-writable (the PRoot rootfs), so no root-side step below
            # may follow a symlink: a planted link at a fixed path could redirect a chown,
            # chmod or append outside the tree (root's chown of /root to §UID hitting
            # /data/local/linux/chroot-run.sh, say). Fixed paths that are symlinks are
            # unlinked; the chowns use -h; cp -a's setuid/setgid bits are stripped.
            for p in root etc/passwd etc/group etc/resolv.conf tmp var/tmp; do
              if [ -L "§ROOT/§p" ]; then rm -f "§ROOT/§p" || exit 1; fi
            done
            cd "§ROOT" || exit 1
            find . -type l | while IFS= read -r l; do
              t=§(readlink "§l")
              r=""
              case "§t" in
                §SRC/*) r="§{t#§SRC/}" ;;
                §SRC_DATA/*) r="§{t#§SRC_DATA/}" ;;
              esac
              if [ -n "§r" ] && [ -e "§SRC/§r" ]; then
                rm -f "§l"
                cp -p "§SRC/§r" "§l"
              fi
            done
            mkdir -p "§ROOT/workspace" "§ROOT/tmp" "§ROOT/var/tmp" "§ROOT/root" || exit 1
            # chown -hR never dereferences symlinks (a link planted in the agent-writable
            # source would otherwise chown its target). chown BEFORE the chmods: cp -a kept
            # the app's §UID ownership and the profile keeps no CAP_FOWNER.
            chown -hR 0:0 "§ROOT" || exit 1
            find "§ROOT" -type d -exec chmod 755 {} + || exit 1
            chmod 1777 "§ROOT/tmp" "§ROOT/var/tmp" || exit 1
            # Strip setuid/setgid bits cp -a may have carried over from the agent-writable
            # rootfs (NNP already blocks them; this is the second lock). -perm /6000 matches
            # only those files, so the -exec fork cost is paid on a handful of paths at most.
            find "§ROOT" -type f -perm /6000 -exec chmod ug-s {} + || exit 1
            # The system tree stays root-owned so the agent cannot plant setuid files or swap
            # what the jail executes; the home dir stays the agent's like PRoot's /root.
            # chmod 700 and the chcon below happen while root still owns the home: chmod and
            # the security.selinux xattr on a file root does not own are EPERM without
            # CAP_FOWNER (the 688 device run: chmod/chcon on the §UID-owned /root subtree
            # failed). The chown to §UID is the last step, after the relabel.
            if [ -d "§ROOT/root" ] && [ ! -L "§ROOT/root" ]; then chmod 700 "§ROOT/root"; fi
            # uid §UID needs a passwd/group entry (id, ssh) and a readable resolv.conf (DNS).
            if [ -f "§ROOT/etc/passwd" ] && [ ! -L "§ROOT/etc/passwd" ] && ! grep -q '^workspace:' "§ROOT/etc/passwd"; then
              echo 'workspace:x:§UID:§UID::/root:/bin/bash' >> "§ROOT/etc/passwd" || exit 1
            fi
            if [ -f "§ROOT/etc/group" ] && [ ! -L "§ROOT/etc/group" ] && ! grep -q '^workspace:' "§ROOT/etc/group"; then
              echo 'workspace:x:§UID:' >> "§ROOT/etc/group" || exit 1
            fi
            if [ -f "§ROOT/etc/resolv.conf" ] && [ ! -L "§ROOT/etc/resolv.conf" ]; then chmod 644 "§ROOT/etc/resolv.conf" 2>/dev/null; fi
            # Relabel for the untrusted_app jail (WORKSPACE-DESIGN.md, "untrusted_app
            # transition"): the seeded tree becomes system_file - untrusted_app can open,
            # read, map and execute system_file (domain.te allow { appdomain coredomain }
            # system_file:file { execute read open getattr map }; app.te x_file_perms adds
            # execute_no_trans) and never write it (neverallow appdomain system_file_type).
            # The jail home stays the agent's: app_data_file, §UID-owned.
            # chcon -R -h is one process over the whole tree (toybox find -exec chcon ... {} +
            # forks one chcon per file: 16k files took ~500 s on the first 681 call) and -h
            # never follows symlinks.
            chcon -Rh u:object_r:system_file:s0 "§ROOT" || { echo "chroot-bootstrap: chcon tree failed" >&2; exit 1; }
            if [ -d "§ROOT/root" ] && [ ! -L "§ROOT/root" ]; then
              chcon -Rh u:object_r:app_data_file:s0 "§ROOT/root" || { echo "chroot-bootstrap: chcon home failed" >&2; exit 1; }
            fi
            # Hand the jail home to the agent last, after the chmod and the relabel.
            if [ -d "§ROOT/root" ] && [ ! -L "§ROOT/root" ]; then chown -hR §UID:§UID "§ROOT/root" || exit 1; fi

            chmod 700 /data/local/linux
            echo ok > "§MARKER" || exit 1

            echo "chroot-bootstrap: seeded §ROOT from §SRC"
        """.trimIndent()
    }
}
