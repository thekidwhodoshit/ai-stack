package me.rerere.workspace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ChrootShellRunnerTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `missing rootfs is unavailable and never runs su`() {
        val marker = File(tmp.root, "su-ran")
        val su = fakeSu("touch '${marker.absolutePath}'\necho 0")
        val runner = ChrootShellRunner(
            fallback = HostShellRunner(),
            rootfs = File(tmp.root, "absent"),
            suCandidates = listOf(su.absolutePath),
        )

        val availability = runner.availability()

        assertTrue(availability is ChrootShellRunner.Availability.Unavailable)
        assertFalse(marker.exists())
    }

    @Test
    fun `seeded rootfs and a su that answers uid 0 is ready`() {
        val su = fakeSu("echo 0")
        val runner = ChrootShellRunner(
            fallback = HostShellRunner(),
            rootfs = seededRootfs(),
            suCandidates = listOf(su.absolutePath),
        )

        assertEquals(ChrootShellRunner.Availability.Ready(su.absolutePath), runner.availability())
    }

    @Test
    fun `su that does not grant root is unavailable`() {
        val su = fakeSu("echo 1")
        val runner = ChrootShellRunner(
            fallback = HostShellRunner(),
            rootfs = seededRootfs(),
            suCandidates = listOf(su.absolutePath),
        )

        assertTrue(runner.availability() is ChrootShellRunner.Availability.Unavailable)
    }

    @Test
    fun `no su candidate is unavailable`() {
        val runner = ChrootShellRunner(
            fallback = HostShellRunner(),
            rootfs = seededRootfs(),
            suCandidates = listOf(File(tmp.root, "no-such-su").absolutePath),
        )

        assertTrue(runner.availability() is ChrootShellRunner.Availability.Unavailable)
    }

    @Test
    fun `slice 1 delegates every call to the fallback runner`() {
        val fallback = RecordingRunner()
        val runner = ChrootShellRunner(
            fallback = fallback,
            rootfs = File(tmp.root, "absent"),
            suCandidates = emptyList(),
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
    }

    private fun seededRootfs(): File {
        val rootfs = tmp.newFolder("root")
        File(rootfs, "bin").mkdirs()
        File(rootfs, "bin/sh").writeText("#!/bin/sh\n")
        return rootfs
    }

    private fun fakeSu(body: String): File {
        val su = tmp.newFile("su")
        su.writeText("#!/bin/sh\n$body\n")
        su.setExecutable(true)
        return su
    }

    private fun context(): WorkspaceShellContext {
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
