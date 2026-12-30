package me.rerere.workspace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.Base64

class ChrootShellRunnerTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `no su candidate is unavailable and never runs su`() {
        val marker = File(tmp.root, "su-ran")
        val su = fakeSu("touch '${marker.absolutePath}'\necho 0")
        val runner = ChrootShellRunner(
            fallback = HostShellRunner(),
            suCandidates = listOf(File(tmp.root, "no-such-su").absolutePath, su.absolutePath + ".gone"),
        )

        val availability = runner.availability()

        assertTrue(availability is ChrootShellRunner.Availability.Unavailable)
        assertFalse(marker.exists())
    }

    @Test
    fun `su that answers uid 0 is ready`() {
        val su = fakeSu("echo 0")
        val runner = ChrootShellRunner(
            fallback = HostShellRunner(),
            suCandidates = listOf(su.absolutePath),
        )

        assertEquals(ChrootShellRunner.Availability.Ready(su.absolutePath), runner.availability())
    }

    @Test
    fun `su that answers a non-zero uid is unavailable`() {
        val su = fakeSu("echo 1000")
        val runner = ChrootShellRunner(
            fallback = HostShellRunner(),
            suCandidates = listOf(su.absolutePath),
        )

        assertTrue(runner.availability() is ChrootShellRunner.Availability.Unavailable)
    }

    @Test
    fun `su that fails is unavailable`() {
        val su = fakeSu("exit 1")
        val runner = ChrootShellRunner(
            fallback = HostShellRunner(),
            suCandidates = listOf(su.absolutePath),
        )

        assertTrue(runner.availability() is ChrootShellRunner.Availability.Unavailable)
    }

    @Test
    fun `without root every call goes to the fallback runner`() {
        val fallback = RecordingRunner()
        val runner = ChrootShellRunner(
            fallback = fallback,
            suCandidates = emptyList(),
        )
        val context = context(useChroot = true)
        val terminal = WorkspaceTerminalContext(
            filesDir = tmp.newFolder("files"),
            linuxDir = tmp.newFolder("linux"),
            tempDir = tmp.newFolder("tmp"),
            useChroot = true,
        )

        val result = runner.execute(context)
        val background = runner.startBackground(context, "bg")
        val launch = runner.terminalLaunch(terminal)

        assertEquals("fallback", result.stdout)
        assertEquals(1, fallback.executeCalls)
        assertEquals(1, fallback.backgroundCalls)
        assertEquals(1, fallback.terminalCalls)
        assertEquals("bg", background.logPath)
        assertEquals("launch", launch?.executable)
    }

    @Test
    fun `a workspace without the chroot opt-in never touches su`() {
        val marker = File(tmp.root, "su-ran")
        val su = fakeSu("touch '${marker.absolutePath}'\necho 0")
        val fallback = RecordingRunner()
        val runner = ChrootShellRunner(
            fallback = fallback,
            suCandidates = listOf(su.absolutePath),
        )
        val context = context()
        val terminal = WorkspaceTerminalContext(
            filesDir = tmp.newFolder("files"),
            linuxDir = tmp.newFolder("linux"),
            tempDir = tmp.newFolder("tmp"),
        )

        val result = runner.execute(context)
        val background = runner.startBackground(context, "bg")
        val launch = runner.terminalLaunch(terminal)

        assertEquals("fallback", result.stdout)
        assertEquals(1, fallback.executeCalls)
        assertEquals(1, fallback.backgroundCalls)
        assertEquals(1, fallback.terminalCalls)
        assertEquals("bg", background.logPath)
        assertEquals("launch", launch?.executable)
        assertFalse(marker.exists())
    }

    @Test
    fun `chroot failure with the PRoot fallback off returns the reason instead of running on PRoot`() {
        val fallback = RecordingRunner()
        val runner = ChrootShellRunner(
            fallback = fallback,
            suCandidates = emptyList(),
        )
        val context = context(useChroot = true, fallbackToProot = false)
        val terminal = WorkspaceTerminalContext(
            filesDir = tmp.newFolder("files"),
            linuxDir = tmp.newFolder("linux"),
            tempDir = tmp.newFolder("tmp"),
            useChroot = true,
            fallbackToProot = false,
        )

        val result = runner.execute(context)
        assertEquals(ChrootShellRunner.CHROOT_FAILURE_EXIT, result.exitCode)
        assertEquals("", result.stdout)
        assertTrue(result.stderr.contains("root unavailable"))
        assertTrue(result.stderr.contains("PRoot fallback disabled"))
        val backgroundError = runCatching { runner.startBackground(context, "bg") }.exceptionOrNull()
        assertTrue(backgroundError is ChrootUnavailableException)
        assertTrue(backgroundError?.message?.contains("root unavailable") == true)
        assertTrue(backgroundError?.message?.contains("PRoot fallback disabled") == true)
        val terminalError = runCatching { runner.terminalLaunch(terminal) }.exceptionOrNull()
        assertTrue(terminalError is ChrootUnavailableException)
        assertTrue(terminalError?.message?.contains("root unavailable") == true)
        assertEquals(0, fallback.executeCalls)
        assertEquals(0, fallback.backgroundCalls)
        assertEquals(0, fallback.terminalCalls)
    }

    @Test
    fun `the fallback switch does not touch a workspace without the chroot opt-in`() {
        val fallback = RecordingRunner()
        val runner = ChrootShellRunner(
            fallback = fallback,
            suCandidates = emptyList(),
        )
        val context = context(useChroot = false, fallbackToProot = false)
        val terminal = WorkspaceTerminalContext(
            filesDir = tmp.newFolder("files"),
            linuxDir = tmp.newFolder("linux"),
            tempDir = tmp.newFolder("tmp"),
            useChroot = false,
            fallbackToProot = false,
        )

        assertEquals("fallback", runner.execute(context).stdout)
        assertEquals("bg", runner.startBackground(context, "bg").logPath)
        assertEquals("launch", runner.terminalLaunch(terminal)?.executable)
        assertEquals(1, fallback.executeCalls)
        assertEquals(1, fallback.backgroundCalls)
        assertEquals(1, fallback.terminalCalls)
    }

    @Test
    fun `forget without root never runs su`() {
        val marker = File(tmp.root, "su-ran")
        val su = fakeSu("touch '${marker.absolutePath}'\necho 0")
        val runner = ChrootShellRunner(
            fallback = RecordingRunner(),
            suCandidates = listOf(su.absolutePath + ".gone"),
        )
        val dir = tmp.newFolder("ws")

        runner.forgetWorkspace(File(dir, "linux"))

        assertFalse(marker.exists())
    }

    @Test
    fun `request line carries eight base64 fields`() {
        val skills = File(tmp.root, "skills").apply { mkdirs() }
        val line = ChrootShellRunner.buildRequestLine(
            filesDir = "/data/user/0/dev.aistack/files/workspaces/ws/files",
            cwd = "repo/src",
            command = "echo hi && ls 'a b'",
            stdin = "payload\n".toByteArray(),
            bindMounts = listOf(WorkspaceBindMount(source = skills, target = "/skills")),
            context = "u:r:untrusted_app:s0:c152,c257,c512,c768",
        )

        val fields = line.trimEnd('\n').split(' ')
        assertEquals(8, fields.size)
        assertTrue(line.endsWith("\n"))
        fun decode(field: String): String =
            if (field == "-") "" else String(Base64.getDecoder().decode(field), Charsets.UTF_8)
        assertEquals("/data/user/0/dev.aistack/files/workspaces/ws/files", decode(fields[0]))
        assertEquals("repo/src", decode(fields[1]))
        assertEquals("echo hi && ls 'a b'", decode(fields[2]))
        assertEquals("payload\n", decode(fields[3]))
        assertEquals("${skills.absolutePath}\t/skills", decode(fields[4]))
        assertEquals(ChrootShellRunner.MODE_EXEC, decode(fields[5]))
        assertEquals("", decode(fields[6]))
        assertEquals("u:r:untrusted_app:s0:c152,c257,c512,c768", decode(fields[7]))
    }

    @Test
    fun `empty request fields use the dash sentinel`() {
        val line = ChrootShellRunner.buildRequestLine(
            filesDir = "/data/user/0/dev.aistack/files/workspaces/ws/files",
            cwd = "",
            command = "true",
            stdin = null,
            bindMounts = emptyList(),
        )

        val fields = line.trimEnd('\n').split(' ')
        assertEquals(8, fields.size)
        assertEquals("-", fields[1])
        assertEquals("-", fields[3])
        assertEquals("-", fields[4])
        assertEquals("-", fields[6])
        assertEquals("-", fields[7])
    }

    @Test
    fun `terminal request carries the term mode and its session id`() {
        val line = ChrootShellRunner.buildRequestLine(
            filesDir = "/data/user/0/dev.aistack/files/workspaces/ws/files",
            cwd = "",
            command = "",
            stdin = null,
            bindMounts = emptyList(),
            mode = ChrootShellRunner.MODE_TERM,
            session = "term-1a2b3c4d",
        )

        val fields = line.trimEnd('\n').split(' ')
        assertEquals(8, fields.size)
        assertEquals("term", String(Base64.getDecoder().decode(fields[5]), Charsets.UTF_8))
        assertEquals("term-1a2b3c4d", String(Base64.getDecoder().decode(fields[6]), Charsets.UTF_8))
        assertEquals("-", fields[2])
    }

    @Test
    fun `background command reads its log range and gives up kill without a pid file`() {
        val log = File(tmp.root, "bg.log").apply { writeText("line1\nline2\n") }
        assertEquals("line2\n", String(readLogRange(log, 6, 64), Charsets.UTF_8))
        assertEquals(0, readLogRange(File(tmp.root, "missing.log"), 0, 8).size)
    }

    @Test
    fun `kill request sends the pid list in the command field`() {
        val capture = File(tmp.root, "request.txt")
        val su = fakeSu("cat > '${capture.absolutePath}'\necho 0")
        val files = tmp.newFolder("files")

        assertTrue(ChrootShellRunner.runKillRequest(su.absolutePath, files, listOf(12, 34)))

        val fields = capture.readText().trimEnd('\n').split(' ')
        assertEquals(8, fields.size)
        fun decode(field: String): String =
            if (field == "-") "" else String(Base64.getDecoder().decode(field), Charsets.UTF_8)
        assertEquals(files.absolutePath, decode(fields[0]))
        assertEquals("", decode(fields[1]))
        assertEquals("12 34", decode(fields[2]))
        assertEquals("", decode(fields[3]))
        assertEquals("", decode(fields[4]))
        assertEquals(ChrootShellRunner.MODE_KILL, decode(fields[5]))
        assertEquals("", decode(fields[6]))
    }

    @Test
    fun `reap request carries no command and reports the pids`() {
        val capture = File(tmp.root, "reap-request.txt")
        val su = fakeSu("cat > '${capture.absolutePath}'\necho \"reap: 11 12 13\"\nexit 0")
        val files = tmp.newFolder("files")

        assertEquals(3, ChrootShellRunner.runReapRequest(su.absolutePath, files))

        val fields = capture.readText().trimEnd('\n').split(' ')
        assertEquals(8, fields.size)
        fun decode(field: String): String =
            if (field == "-") "" else String(Base64.getDecoder().decode(field), Charsets.UTF_8)
        assertEquals("", decode(fields[2]))
        assertEquals(ChrootShellRunner.MODE_REAP, decode(fields[5]))
        assertEquals("", decode(fields[6]))
    }

    @Test
    fun `reap request with nothing to kill reports zero`() {
        val su = fakeSu("echo \"reap: none\"\nexit 0")
        assertEquals(0, ChrootShellRunner.runReapRequest(su.absolutePath, tmp.newFolder("files")))
    }

    @Test
    fun `empty kill request never runs su`() {
        val marker = File(tmp.root, "su-ran")
        val su = fakeSu("touch '${marker.absolutePath}'\necho 0")
        assertTrue(ChrootShellRunner.runKillRequest(su.absolutePath, tmp.newFolder("files"), emptyList()))
        assertFalse(marker.exists())
    }

    @Test
    fun `wrapper and bootstrap scripts are fully substituted`() {
        val WRAPPER = ChrootShellRunner.wrapperScript(30999)
        val BOOTSTRAP = ChrootShellRunner.bootstrapScript(30999)
        for (script in listOf(WRAPPER, BOOTSTRAP)) {
            assertFalse(script.contains('§'))
        }
        // The jail uid must come from the app, never a frozen 10408 (device run 2026-12-30:
        // the reinstall re-issued the uid and every chroot call died on `cd /workspace`).
        assertFalse(WRAPPER.contains("10408"))
        assertFalse(BOOTSTRAP.contains("10408"))
        assertTrue(WRAPPER.startsWith("#!/system/bin/sh\n"))
        assertTrue(WRAPPER.contains("chroot-run:"))
        assertTrue(WRAPPER.contains("HELPER=" + ChrootShellRunner.DROP_HELPER_PATH))
        assertTrue(WRAPPER.contains("\"\$HELPER\" \"\$CHROOT_ROOT\" 30999 30999 \"\$CTXARG\" /bin/sh -c"))
        assertTrue(WRAPPER.contains("exec \"\$@\"' sh \"\$CHROOT_ROOT\" \"\$CTXARG\""))
        assertTrue(WRAPPER.contains("\"\$HELPER\" \"\$ROOT\" 30999 30999 \"-\" --kill \$CMD"))
        assertTrue(WRAPPER.contains("\"\$HELPER\" \"\$ROOT\" 30999 30999 \"-\" --reap"))
        assertFalse(WRAPPER.contains("/act.sh"))
        assertTrue(WRAPPER.contains("exec /data/local/linux/chroot-drop --mountns \"\$0\" \"\$@\""))
        assertTrue(WRAPPER.contains("[ -z \"\$AISTACK_MOUNTNS\" ]"))
        assertTrue(
            WRAPPER.indexOf("--mountns") <
                WRAPPER.indexOf("mount --bind")
        )
        assertTrue(WRAPPER.contains("drop helper missing"))
        assertTrue(WRAPPER.contains("context rejected"))
        assertTrue(WRAPPER.contains("mount --bind \"/proc/\$SELF/attr\" \"\$CHROOT_ROOT/.attr\""))
        assertTrue(WRAPPER.contains("mount --bind \"/proc/\$\$/attr\" \"\$R/.attr\""))
        assertTrue(WRAPPER.contains("SELF=\"\$BASHPID\""))
        assertTrue(WRAPPER.contains("read -r STATLINE < /proc/self/stat || die \"attr pid failed\""))
        assertTrue(WRAPPER.contains("chcon u:object_r:null_device:s0"))
        assertTrue(WRAPPER.contains("chcon u:object_r:app_data_file:s0 \"\$CHROOT_ROOT/dev/shm\""))
        assertTrue(WRAPPER.contains("chcon u:object_r:system_file:s0 \"\$SROOT\""))
        assertFalse(WRAPPER.contains("setpriv"))
        assertTrue(WRAPPER.contains("incomplete request"))
        assertTrue(WRAPPER.contains("mknod \"\$CHROOT_ROOT/dev/null\" c 1 3"))
        assertTrue(WRAPPER.contains("/data/local/linux/.in."))
        assertTrue(WRAPPER.contains("/data/local/linux/ws/"))
        assertTrue(WRAPPER.contains("MODE_B64 SESSION_B64 CONTEXT_B64"))
        assertTrue(WRAPPER.contains("stty -echo"))
        assertTrue(WRAPPER.contains("chroot-ready"))
        assertTrue(WRAPPER.contains("export WORKSPACE_MODE=chroot"))
        assertTrue(WRAPPER.contains("USER=workspace WORKSPACE_MODE=chroot"))
        assertTrue(WRAPPER.contains("mknod \"\$CHROOT_ROOT/dev/tty\" c 5 0"))
        assertTrue(WRAPPER.contains("purge_session"))
        assertTrue(WRAPPER.contains("HAVE_FLOCK"))
        assertTrue(WRAPPER.contains("[ -e \"\$m_src\" ] || continue"))
        assertTrue(WRAPPER.contains("flock -n 8 8<\"\$d/lock\""))
        assertTrue(WRAPPER.contains("exec 9>\"\$NEW/lock\""))
        assertTrue(WRAPPER.contains("flock -n 9 9>&9 || die \"session lock busy\""))
        assertFalse(WRAPPER.contains("flock -n 9 ||"))
        assertTrue(WRAPPER.contains("exec /bin/sh -i'"))
        assertFalse(WRAPPER.contains("exec /bin/sh -i' 9>&9"))
        assertFalse(WRAPPER.contains("< /dev/null 9>&9"))
        assertTrue(WRAPPER.contains("exec 9>&-"))
        assertTrue(WRAPPER.contains("wait \$!"))
        assertTrue(
            WRAPPER.indexOf("exec 9>&-") <
                WRAPPER.indexOf("mount --bind \"/proc/\$SELF/attr\"")
        )
        assertFalse(WRAPPER.contains("/proc/\$p"))
        assertTrue(WRAPPER.contains("\$SESSIONS/\$SESSION"))
        assertTrue(WRAPPER.contains("/tmp/rikkahub/chroot/\$SESSION.pid"))
        assertTrue(WRAPPER.contains("mkdir -p /tmp/rikkahub/chroot"))
        assertFalse(WRAPPER.contains("TMPDIR/rikkahub/chroot"))
        assertEquals("rikkahub/chroot", ChrootShellRunner.CONTROL_DIR)
        assertTrue(WRAPPER.contains("exec|term|forget|kill|reap"))
        assertTrue(WRAPPER.contains("forget takes no command"))
        assertTrue(WRAPPER.contains("forget takes no session"))
        assertTrue(WRAPPER.contains("chroot-forget: removed"))
        assertEquals("forget", ChrootShellRunner.MODE_FORGET)
        assertEquals("kill", ChrootShellRunner.MODE_KILL)
        assertTrue(WRAPPER.contains("kill takes no session"))
        assertTrue(WRAPPER.contains("kill takes a pid list"))
        assertTrue(WRAPPER.contains("bad pid list"))
        assertFalse(WRAPPER.contains("/data/local/linux/.kill."))
        assertFalse(WRAPPER.contains("KILLEOF"))
        assertFalse(WRAPPER.contains("REAPEOF"))
        assertEquals("reap", ChrootShellRunner.MODE_REAP)
        assertTrue(WRAPPER.contains("reap takes no command"))
        assertTrue(WRAPPER.contains("stdin not supported in a session"))
        assertTrue(WRAPPER.contains("exec \"\$HELPER\" \"\$CHROOT_ROOT\" 30999 30999 \"\$CTXARG\" \\"))
        assertTrue(WRAPPER.contains("/usr/bin/env -i HOME=/root PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin"))
        assertTrue(WRAPPER.contains("exec \"\$HELPER\" \"\$CHROOT_ROOT\" 30999 30999 \"\$CTXARG\" /bin/sh -c \"\$SCRIPT\" < /dev/null"))
        assertTrue(BOOTSTRAP.contains("/data/local/linux/ws/"))
        assertTrue(BOOTSTRAP.contains("workspace:x:30999:30999::/root:/bin/bash"))
        assertTrue(BOOTSTRAP.contains("chmod 644 \"\$ROOT/etc/resolv.conf\""))
        assertTrue(BOOTSTRAP.contains("mkdir -p \"\$ROOT/workspace\" \"\$ROOT/tmp\" \"\$ROOT/var/tmp\""))
        assertTrue(BOOTSTRAP.contains("chroot-bootstrap: seeded"))
        assertTrue(BOOTSTRAP.contains(".seeded.v8"))
        assertTrue(BOOTSTRAP.contains("chcon -Rh u:object_r:system_file:s0 \"\$ROOT\""))
        assertTrue(BOOTSTRAP.contains("chcon -Rh u:object_r:app_data_file:s0 \"\$ROOT/root\""))
        assertTrue(WRAPPER.contains("chcon u:object_r:random_device:s0 \"\$CHROOT_ROOT/dev/urandom\""))
        assertTrue(WRAPPER.contains("chown 0:0 \"\$TMPDIR\" 2>/dev/null && chmod 1777 \"\$TMPDIR\""))
        assertTrue(BOOTSTRAP.contains("chown -hR 0:0 \"\$ROOT\" || exit 1\nfind \"\$ROOT\" -type d -exec chmod 755"))
        assertTrue(BOOTSTRAP.contains("chown -hR 30999:30999 \"\$ROOT/root\""))
        assertTrue(
            BOOTSTRAP.indexOf("chcon -Rh u:object_r:app_data_file:s0") <
                BOOTSTRAP.indexOf("chown -hR 30999:30999")
        )
        assertTrue(BOOTSTRAP.contains("find \"\$ROOT\" -type f -perm /6000 -exec chmod ug-s {} +"))
        assertTrue(BOOTSTRAP.contains("if [ -L \"\$ROOT/\$p\" ]; then rm -f \"\$ROOT/\$p\" || exit 1; fi"))
        assertFalse(BOOTSTRAP.contains("chown -R"))


        assertTrue(BOOTSTRAP.contains("chroot-check: FAILED:"))
        assertTrue(BOOTSTRAP.contains("mount namespace (Global)"))
        assertTrue(BOOTSTRAP.contains("bind mount (SYS_ADMIN)"))
        assertTrue(BOOTSTRAP.contains("tmpfs mount (SYS_ADMIN)"))
        assertTrue(BOOTSTRAP.contains("mknod (MKNOD)"))
        assertTrue(BOOTSTRAP.contains("chown (CHOWN)"))
        assertTrue(BOOTSTRAP.contains("chroot (SYS_CHROOT)"))
    }

    @Test
    fun `bootstrap installs the drop helper from the native library dir`() {
        val helperBytes = byteArrayOf(0x7f, 'E'.code.toByte(), 'L'.code.toByte(), 'F'.code.toByte(), 1, 2, 3)
        val captured = File(tmp.root, "helper-captured")
        val su = fakeSu(
            """
            case "${'$'}2" in
              "id -u") echo 0 ;;
              *chroot-drop*) cat > '${captured.absolutePath}'; echo 0 ;;
              "sh -s") cat > /dev/null; echo "chroot-bootstrap: ok" ;;
              *) cat > /dev/null; echo 0 ;;
            esac
            """.trimIndent()
        )
        val native = tmp.newFolder("native")
        File(native, ChrootShellRunner.DROP_HELPER_LIB).writeBytes(helperBytes)
        val fallback = RecordingRunner()
        val runner = ChrootShellRunner(
            fallback = fallback,
            suCandidates = listOf(su.absolutePath),
            nativeLibraryDir = native,
        )

        val result = runner.execute(context(useChroot = true))

        assertEquals(0, result.exitCode)
        assertTrue(captured.isFile)
        assertTrue(captured.readBytes().contentEquals(helperBytes))
        assertEquals(0, fallback.executeCalls)
    }

    @Test
    fun `bootstrap fails without the drop helper and falls back to PRoot`() {
        val hints = mutableListOf<String>()
        val su = fakeSu("cat > /dev/null\necho 0")
        val fallback = RecordingRunner()
        val runner = ChrootShellRunner(
            fallback = fallback,
            suCandidates = listOf(su.absolutePath),
            nativeLibraryDir = File(tmp.root, "no-native-libs"),
            logWarn = { hints += it },
        )

        val result = runner.execute(context(useChroot = true))

        assertEquals("fallback", result.stdout)
        assertEquals(1, fallback.executeCalls)
        assertTrue(hints.any { it.contains("drop helper missing") })
    }

    @Test
    fun `three failed bootstraps in a row start a ten minute back-off`() {
        val calls = File(tmp.root, "calls.log")
        val su = fakeSu(
            """
            printf '%s\n' "${'$'}2" >> '${calls.absolutePath}'
            case "${'$'}2" in
              "id -u") echo 0 ;;
              "sh -s") echo "chroot-bootstrap: nope" >&2; exit 1 ;;
              *) exit 0 ;;
            esac
            """.trimIndent()
        )
        val native = tmp.newFolder("native")
        File(native, ChrootShellRunner.DROP_HELPER_LIB).writeBytes(byteArrayOf(1, 2, 3))
        val hints = mutableListOf<String>()
        val fallback = RecordingRunner()
        val runner = ChrootShellRunner(
            fallback = fallback,
            suCandidates = listOf(su.absolutePath),
            nativeLibraryDir = native,
            logWarn = { hints += it },
        )
        val ctx = context(useChroot = true)

        repeat(3) { assertEquals("fallback", runner.execute(ctx).stdout) }
        val afterThree = calls.readLines().size
        assertTrue(afterThree > 1)
        assertTrue(hints.any { it.contains("3 times in a row") })
        assertEquals(3, fallback.executeCalls)

        // The fourth call is skipped: no su call, still the PRoot fallback.
        assertEquals("fallback", runner.execute(ctx).stdout)
        assertEquals(afterThree, calls.readLines().size)
        assertEquals(4, fallback.executeCalls)
    }

    @Test
    fun `a successful bootstrap resets the failure count`() {
        val mode = File(tmp.root, "mode")
        val seedCalls = File(tmp.root, "seeds.log")
        val su = fakeSu(
            """
            case "${'$'}2" in
              "id -u") echo 0 ;;
              "sh -s")
                printf 'x\n' >> '${seedCalls.absolutePath}'
                if [ "${'$'}(cat '${mode.absolutePath}' 2>/dev/null)" = fail ]; then exit 1; fi
                echo "chroot-bootstrap: rootfs present" ;;
              "/data/local/linux/chroot-run.sh") cat > /dev/null; echo ok ;;
              *) cat > /dev/null ;;
            esac
            """.trimIndent()
        )
        val native = tmp.newFolder("native")
        File(native, ChrootShellRunner.DROP_HELPER_LIB).writeBytes(byteArrayOf(1, 2, 3))
        val fallback = RecordingRunner()
        val runner = ChrootShellRunner(
            fallback = fallback,
            suCandidates = listOf(su.absolutePath),
            nativeLibraryDir = native,
        )
        val ctx = context(useChroot = true)

        mode.writeText("fail")
        assertEquals("fallback", runner.execute(ctx).stdout)
        assertEquals("fallback", runner.execute(ctx).stdout)
        mode.writeText("ok")
        assertEquals("ok\n", runner.execute(ctx).stdout)

        // Drop the bootstrap memo the way a PRoot call does, then fail twice in a row: both
        // must reach the seed (the count started over at the success; carried over, the
        // second would be the third in a row and back off without a su call).
        mode.writeText("fail")
        val seedsBefore = seedCalls.readLines().size
        runner.rootfsChanged(ctx.linuxDir)
        assertEquals("fallback", runner.execute(ctx).stdout)
        assertEquals(seedsBefore + 1, seedCalls.readLines().size)
        runner.rootfsChanged(ctx.linuxDir)
        assertEquals("fallback", runner.execute(ctx).stdout)
        assertEquals(seedsBefore + 2, seedCalls.readLines().size)
    }


    private fun fakeSu(body: String): File {

        val su = tmp.newFile("su")
        su.writeText("#!/bin/sh\n$body\n")
        su.setExecutable(true)
        return su
    }

    private fun context(useChroot: Boolean = false, fallbackToProot: Boolean = true): WorkspaceShellContext {
        val dir = tmp.newFolder("ws")
        return WorkspaceShellContext(
            root = "ws",
            command = "true",
            cwd = "",
            filesDir = dir,
            linuxDir = dir,
            tempDir = dir,
            workingDir = dir,
            timeoutMillis = 1_000,
            useChroot = useChroot,
            fallbackToProot = fallbackToProot,
        )
    }

    private class RecordingRunner : WorkspaceShellRunner {
        var executeCalls = 0
        var backgroundCalls = 0
        var terminalCalls = 0

        override fun execute(context: WorkspaceShellContext): WorkspaceCommandResult {
            executeCalls++
            return WorkspaceCommandResult(exitCode = 0, stdout = "fallback", stderr = "")
        }

        override fun startBackground(context: WorkspaceShellContext, id: String): WorkspaceBackgroundCommand {
            backgroundCalls++
            return object : WorkspaceBackgroundCommand {
                override val logPath: String = id
                override fun waitFor(): Int = 0
                override fun outputSize(): Long = 0
                override fun readOutput(offset: Long, maxBytes: Int): ByteArray = ByteArray(0)
                override fun kill() = Unit
            }
        }

        override fun terminalLaunch(context: WorkspaceTerminalContext): WorkspaceTerminalLaunch {
            terminalCalls++
            return WorkspaceTerminalLaunch(
                executable = "launch",
                cwd = context.filesDir.absolutePath,
                args = emptyList(),
                env = emptyList(),
            )
        }
    }
}
