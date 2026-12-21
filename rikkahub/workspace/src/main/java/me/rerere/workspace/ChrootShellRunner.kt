package me.rerere.workspace

import java.io.File
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Workspace shell runner backed by a chroot when the device has root and a seeded chroot
 * rootfs (WORKSPACE-DESIGN.md, "The chroot runner").
 *
 * Slice 2: the fixed root-owned wrapper (`/data/local/linux/chroot-run.sh`), the idempotent
 * bootstrap that seeds `/data/local/linux/root` from the workspace's PRoot rootfs (and fixes
 * the PRoot artefacts), and [execute] through the wrapper. The request arrives on the
 * wrapper's stdin as one line of base64 fields, so the AI command is data and never an
 * argument to `su`; the `su -c` strings here are fixed constants.
 *
 * Everything falls back to [fallback] (PRoot) when root is not available, when the bootstrap
 * fails, or when the wrapper itself rejects a request. Background commands and the terminal
 * stay on PRoot until slice 3.
 */
class ChrootShellRunner(
    private val fallback: WorkspaceShellRunner,
    private val suCandidates: List<String> = DEFAULT_SU_PATHS,
    private val probeTimeoutMs: Long = PROBE_TIMEOUT_MS,
    private val logInfo: (String) -> Unit = {},
    private val logWarn: (String) -> Unit = {},
) : WorkspaceShellRunner {

    sealed class Availability {
        data class Ready(val su: String) : Availability()
        data class Unavailable(val reason: String) : Availability()
    }

    @Volatile
    private var cachedAvailability: Availability? = null

    /** Per workspace root: true = wrapper installed + this workspace's rootfs seeded, false = failed. */
    private val bootstrapStates = ConcurrentHashMap<String, Boolean>()

    // Workspaces whose file area has had the PRoot .l2s repair in this process (in-memory
    // only: the repair is content-driven, running it again or by hand is a no-op).
    private val repairedWorkspaces: MutableSet<String> = ConcurrentHashMap.newKeySet()

    // One chroot execution at a time: the wrapper binds the workspace at the rootfs's single
    // /workspace mount point, so two concurrent calls would race that mount. The app is the
    // only caller, so an in-process lock is the whole serialization.
    private val execLock = ReentrantLock()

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
        if (!context.useChroot) return fallback.execute(context)
        val ready = availability()
        if (ready !is Availability.Ready) return fallback.execute(context)
        execLock.withLock {
            var ok = bootstrapStates[context.root]
            if (ok == null) {
                ok = bootstrap(ready.su, context)
                bootstrapStates[context.root] = ok
            }
            if (ok != true) return fallback.execute(context)
            repairWorkspaceOnce(context)
            val result = try {
                ProcessBuilder(ready.su, "-c", WRAPPER_PATH)
                    .start()
                    .readResult(context.timeoutMillis, requestLine(context).toByteArray(Charsets.UTF_8))
            } catch (e: InterruptedException) {
                throw e
            } catch (e: Exception) {
                logWarn("chroot: exec failed (${e.message}); falling back to PRoot")
                return fallback.execute(context)
            }
            if (result.exitCode == WRAPPER_ERROR_EXIT &&
                result.stdout.isEmpty() &&
                result.stderr.trimEnd().lineSequence().lastOrNull()
                    ?.startsWith(WRAPPER_ERROR_PREFIX) == true
            ) {
                logWarn("chroot: wrapper rejected the call (${result.stderr.trim().replace("\n", " ").takeLast(300)}); falling back to PRoot")
                return fallback.execute(context)
            }
            return result
        }
    }

    // Slice 3 moves the terminal (and background commands) through the wrapper; until then
    // they keep using PRoot (and they are PRoot too until the workspace opts in).
    override fun startBackground(context: WorkspaceShellContext, id: String): WorkspaceBackgroundCommand =
        fallback.startBackground(context, id)

    override fun terminalLaunch(context: WorkspaceTerminalContext): WorkspaceTerminalLaunch? =
        fallback.terminalLaunch(context)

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

    /**
     * Installs the fixed wrapper (its text is the stdin of a constant command) and seeds this
     * workspace's chroot rootfs from its PRoot rootfs when it is not there yet. Runs once per
     * process per workspace; a failure keeps the PRoot fallback for that workspace for the rest
     * of the process.
     */
    private fun bootstrap(su: String, context: WorkspaceShellContext): Boolean {
        return try {
            val install = ProcessBuilder(su, "-c", INSTALL_WRAPPER_COMMAND)
                .start()
                .readResult(BOOTSTRAP_TIMEOUT_MS, WRAPPER_SCRIPT.toByteArray(Charsets.UTF_8))
            if (install.exitCode != 0) {
                logWarn("chroot: wrapper install failed (exit=${install.exitCode}: ${install.stderr.trim().take(200)})")
                return false
            }
            val script = "SRC=" + context.linuxDir.absolutePath.shellQuote() + "\n" + BOOTSTRAP_SCRIPT
            val seed = ProcessBuilder(su, "-c", "sh -s")
                .start()
                .readResult(BOOTSTRAP_TIMEOUT_MS, script.toByteArray(Charsets.UTF_8))
            if (seed.exitCode != 0) {
                val detail = seed.stderr.ifBlank { seed.stdout }.trim().take(200)
                logWarn("chroot: rootfs seed failed (exit=${seed.exitCode}: $detail)")
                return false
            }
            val line = seed.stdout.trim().lineSequence().lastOrNull().orEmpty()
            logInfo(line.ifEmpty { "chroot: bootstrap ok" })
            true
        } catch (e: InterruptedException) {
            throw e
        } catch (e: Exception) {
            logWarn("chroot: bootstrap failed (${e.message})")
            false
        }
    }

    /**
     * One-time-per-process repair of PRoot `.l2s.*` artefacts in this workspace's file area
     * before the chroot uses it — a chroot cannot resolve proot's link2symlink targets
     * (WORKSPACE-DESIGN.md). Best-effort: a failure is logged and the call goes on.
     */
    private fun repairWorkspaceOnce(context: WorkspaceShellContext) {
        if (!repairedWorkspaces.add(context.filesDir.absolutePath)) return
        try {
            val result = WorkspaceL2sRepair.repair(context.filesDir, context.root)
            if (result.fixed > 0 || result.removed > 0 || result.unresolved > 0) {
                logInfo(
                    "chroot: workspace l2s repair ${context.root}: fixed=${result.fixed} " +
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
        )

    companion object {
        const val DEFAULT_ROOTFS = "/data/local/linux/root"
        const val WRAPPER_PATH = "/data/local/linux/chroot-run.sh"
        val DEFAULT_SU_PATHS = listOf("/system/bin/su", "/data/adb/ksu/bin/su")
        private const val PROBE_TIMEOUT_MS = 2_000L
        private const val BOOTSTRAP_TIMEOUT_MS = 120_000L
        private const val WRAPPER_ERROR_EXIT = 125
        private const val WRAPPER_ERROR_PREFIX = "chroot-run:"

        /**
         * The fixed wrapper's request line: five space-separated base64 fields
         * `FILES CWD CMD STDIN MOUNTS` ("-" = empty), decoded by the wrapper. Base64 keeps
         * every field free of spaces and newlines, and the sync decoding keeps whitespace-only
         * byte payloads intact. The line ends with "\n" (the wrapper's `read` sees a complete
         * line; EOF without a newline makes `read` return nonzero on some shells).
         */
        internal fun buildRequestLine(
            filesDir: String,
            cwd: String,
            command: String,
            stdin: ByteArray?,
            bindMounts: List<WorkspaceBindMount>,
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
            ).joinToString(" ") + "\n"
        }

        // Fixed app constant: reads the wrapper text from stdin and installs it root-owned.
        private const val INSTALL_WRAPPER_COMMAND =
            "umask 077 && mkdir -p /data/local/linux && chown 0:0 /data/local/linux && " +
                "chmod 700 /data/local/linux && cat > /data/local/linux/chroot-run.sh && " +
                "chmod 700 /data/local/linux/chroot-run.sh && chown 0:0 /data/local/linux/chroot-run.sh"

        // NOTE: the scripts below use '§' for the shell '$' (Kotlin raw strings interpolate '$').

        /**
         * The root-owned wrapper at [WRAPPER_PATH]. Binds the workspace files dir at
         * `<rootfs>/workspace` and the extra bind mounts, provides /dev/null, /dev/zero and
         * /dev/urandom, then chroots and drops to 10408:10408 with setpriv. All mounts are
         * undone by the EXIT trap; the next call unmounts before binding, so a killed wrapper
         * cannot wedge the rootfs.
         */
        internal val WRAPPER_SCRIPT: String = """
            #!/system/bin/sh
            # AIStack chroot runner — installed root-owned (0700) by the app; lives outside the jail.
            # The request arrives on stdin as ONE line of 5 space-separated base64 fields:
            #   FILES CWD CMD STDIN MOUNTS   ("-" = empty)
            # so the AI command and paths are data, never arguments to su.
            PATH=/system/bin
            TAB=§(printf '\t')
            NL='
            '

            die() { echo "chroot-run: §*" >&2; exit 125; }
            dec() { [ "§1" = "-" ] && return 0; printf '%s' "§1" | base64 -d; }

            command -v base64 >/dev/null 2>&1 || die "base64 missing"

            IFS=' ' read -r FILES_B64 CWD_B64 CMD_B64 STDIN_B64 MOUNTS_B64
            if [ -z "§FILES_B64" ] || [ -z "§CWD_B64" ] || [ -z "§CMD_B64" ] || [ -z "§STDIN_B64" ] || [ -z "§MOUNTS_B64" ]; then
              die "incomplete request"
            fi

            FILES=§(dec "§FILES_B64") || die "bad files field"
            CWD=§(dec "§CWD_B64") || die "bad cwd field"
            CMD=§(dec "§CMD_B64") || die "bad command field"
            MOUNTS=§(dec "§MOUNTS_B64") || die "bad mounts field"

            case "§FILES" in
              /data/*/files/workspaces/*/files) ;;
              *) die "files dir rejected" ;;
            esac
            [ -d "§FILES" ] || die "files dir missing"

            # Rootfs per workspace: FILES is .../workspaces/<root>/files; the chroot rootfs and
            # its marker live under /data/local/linux/ws/<root>/ (seeded from that workspace's
            # own PRoot rootfs, so each workspace keeps its tools and /root).
            ROOTNAME=§{FILES#*/files/workspaces/}
            ROOTNAME=§{ROOTNAME%/files}
            case "§ROOTNAME" in
              ''|*[!A-Za-z0-9._-]*) die "workspace root rejected" ;;
            esac
            ROOT="/data/local/linux/ws/§ROOTNAME/root"

            case "§CWD" in
              /*|*..*|*"'"*) die "cwd rejected" ;;
            esac
            case "§CWD" in
              *"§NL"*) die "cwd rejected" ;;
            esac

            [ -e "§ROOT/bin/sh" ] || [ -L "§ROOT/bin/sh" ] || die "rootfs missing"
            [ -x "§ROOT/usr/bin/setpriv" ] || die "setpriv missing in rootfs"

            # Decoded stdin goes to /data/local/linux (0700 root, OUTSIDE the jail): the jail's
            # /tmp is 1777 and agent-writable, so a symlink planted there for a guessed pid would
            # turn the root redirection into a root write. The chrooted shell only needs fd 0.
            IN=""
            if [ "§STDIN_B64" != "-" ]; then
              IN="/data/local/linux/.in.§§"
              dec "§STDIN_B64" > "§IN" || { rm -f "§IN"; die "bad stdin field"; }
            fi

            EXTRA_MOUNTS=""
            cleanup() {
              if [ -n "§EXTRA_MOUNTS" ]; then
                while IFS="§TAB" read -r m_src m_tgt; do
                  [ -n "§m_tgt" ] && umount "§ROOT§m_tgt" 2>/dev/null
                done <<EOF
            §EXTRA_MOUNTS
            EOF
              fi
              umount "§ROOT/workspace" 2>/dev/null
              umount "§ROOT/dev" 2>/dev/null
              [ -n "§IN" ] && rm -f "§IN"
              return 0
            }
            trap cleanup EXIT

            mkdir -p "§ROOT/workspace" || die "mkdir workspace failed"
            umount "§ROOT/workspace" 2>/dev/null
            mount --bind "§FILES" "§ROOT/workspace" || die "workspace bind failed"

            mkdir -p "§ROOT/dev" || die "mkdir dev failed"
            # Android toybox mount only autodetects a bind for reg-on-reg / dir-on-dir, so a
            # char-device bind (/dev/null) falls into its losetup path; a minimal tmpfs with
            # mknod'ed nodes is the /dev the jail gets (needs CAP_MKNOD in the profile).
            umount "§ROOT/dev" 2>/dev/null
            mount -t tmpfs -o mode=755 tmpfs "§ROOT/dev" || die "dev tmpfs failed"
            mknod "§ROOT/dev/null" c 1 3 || die "mknod null failed"
            mknod "§ROOT/dev/zero" c 1 5 || die "mknod zero failed"
            mknod "§ROOT/dev/full" c 1 7 || die "mknod full failed"
            mknod "§ROOT/dev/random" c 1 8 || die "mknod random failed"
            mknod "§ROOT/dev/urandom" c 1 9 || die "mknod urandom failed"
            chmod 666 "§ROOT/dev/null" "§ROOT/dev/zero" "§ROOT/dev/full" "§ROOT/dev/random" "§ROOT/dev/urandom"
            mkdir -p "§ROOT/dev/shm" && chmod 1777 "§ROOT/dev/shm" || die "dev shm failed"

            if [ -n "§MOUNTS" ]; then
              while IFS="§TAB" read -r m_src m_tgt; do
                [ -n "§m_src" ] || continue
                case "§m_src" in
                  /data/*|/storage/*) ;;
                  *) die "mount source rejected: §m_src" ;;
                esac
                case "§m_tgt" in
                  /*) ;;
                  *) die "mount target rejected: §m_tgt" ;;
                esac
                case "§m_tgt" in
                  /|/workspace|/workspace/*|/dev|/dev/*) die "mount target rejected: §m_tgt" ;;
                esac
                mkdir -p "§ROOT§m_tgt" || die "mkdir target failed: §m_tgt"
                umount "§ROOT§m_tgt" 2>/dev/null
                mount --bind "§m_src" "§ROOT§m_tgt" || die "bind failed: §m_tgt"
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
            cd -- '/workspace/§CWD' || exit 1
            §CMD"

            if [ -n "§IN" ]; then
              chroot "§ROOT" /usr/bin/setpriv --reuid=10408 --regid=10408 --clear-groups \
                --inh-caps=-all --ambient-caps=-all --bounding-set=-all --no-new-privs --reset-env \
                /bin/sh -c "§SCRIPT" < "§IN"
            else
              chroot "§ROOT" /usr/bin/setpriv --reuid=10408 --regid=10408 --clear-groups \
                --inh-caps=-all --ambient-caps=-all --bounding-set=-all --no-new-privs --reset-env \
                /bin/sh -c "§SCRIPT" < /dev/null
            fi
            exit §?
        """.trimIndent().replace('§', '$')

        /**
         * Seeds this workspace's chroot rootfs `/data/local/linux/ws/<root>/root` from `$SRC`
         * (its PRoot rootfs; `<root>` derived from `$SRC`'s `.../workspaces/<root>/linux`) unless
         * the completion marker `/data/local/linux/ws/<root>/.seeded` and `bin/sh`, `tmp`,
         * `var/tmp` all exist (a partial tree is wiped and redone): copies preserving symlinks,
         * replaces the PRoot `.l2s.*` links that point back into the app rootfs with real
         * copies, creates `tmp`/`var/tmp` when the source has none (cleanupAllTempDirs deletes
         * the PRoot rootfs's tmp at app start), makes every directory 755 (RootfsInstaller
         * leaves them 0700, which blocks the dropped uid), tmp 1777, root-owned, with the
         * workspace dir 0700; then adds the uid-10408 `workspace` passwd/group entry (id and
         * ssh need it — ssh refuses to run for an unknown uid) and chmods `/etc/resolv.conf`
         * 644 (RootfsPatcher wrote it 0600 root, DNS needs it readable).
         */
        internal val BOOTSTRAP_SCRIPT: String = """
            PATH=/system/bin
            ROOTNAME=§{SRC#*/workspaces/}
            ROOTNAME=§{ROOTNAME%/linux}
            case "§ROOTNAME" in
              ''|*[!A-Za-z0-9._-]*) echo "chroot-bootstrap: bad workspace root" >&2; exit 1 ;;
            esac
            ROOT=/data/local/linux/ws/§ROOTNAME/root
            MARKER=/data/local/linux/ws/§ROOTNAME/.seeded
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
            mkdir -p "§ROOT/workspace" "§ROOT/tmp" "§ROOT/var/tmp" || exit 1
            find "§ROOT" -type d -exec chmod 755 {} + || exit 1
            chmod 1777 "§ROOT/tmp" "§ROOT/var/tmp" || exit 1
            chown -R 0:0 "§ROOT" || exit 1
            # The system tree stays root-owned so the wrapper's root-run setpriv cannot be
            # replaced by the agent; the home dir stays the agent's like PRoot's /root.
            if [ -d "§ROOT/root" ]; then chown -R 10408:10408 "§ROOT/root"; chmod 700 "§ROOT/root"; fi
            # uid 10408 needs a passwd/group entry (id, ssh) and a readable resolv.conf (DNS).
            if [ -f "§ROOT/etc/passwd" ] && ! grep -q '^workspace:' "§ROOT/etc/passwd"; then
              echo 'workspace:x:10408:10408::/root:/bin/bash' >> "§ROOT/etc/passwd" || exit 1
            fi
            if [ -f "§ROOT/etc/group" ] && ! grep -q '^workspace:' "§ROOT/etc/group"; then
              echo 'workspace:x:10408:' >> "§ROOT/etc/group" || exit 1
            fi
            chmod 644 "§ROOT/etc/resolv.conf" 2>/dev/null
            chmod 700 /data/local/linux
            echo ok > "§MARKER" || exit 1
            echo "chroot-bootstrap: seeded §ROOT from §SRC"
        """.trimIndent().replace('§', '$')
    }
}
