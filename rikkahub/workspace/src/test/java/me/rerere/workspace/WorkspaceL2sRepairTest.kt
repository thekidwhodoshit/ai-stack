package me.rerere.workspace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.file.Files

class WorkspaceL2sRepairTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun filesDir(): File {
        val dir = File(tmp.root, "workspaces/ws/files")
        dir.mkdirs()
        return dir
    }

    private fun fakeAbs(rel: String): String =
        "/data/data/dev.aistack/files/workspaces/ws/files/$rel"

    @Test
    fun `dereferences l2s chains and removes the hidden files`() {
        val base = filesDir()
        val pack = File(base, "ai-stack/.git/objects/pack").apply { mkdirs() }
        File(pack, ".l2s.tmp_pack_A.0001").writeText("PACKDATA")
        Files.createSymbolicLink(
            File(pack, ".l2s.tmp_pack_A").toPath(),
            File(fakeAbs("ai-stack/.git/objects/pack/.l2s.tmp_pack_A.0001")).toPath(),
        )
        Files.createSymbolicLink(
            File(pack, "pack-abc.pack").toPath(),
            File(fakeAbs("ai-stack/.git/objects/pack/.l2s.tmp_pack_A")).toPath(),
        )

        val result = WorkspaceL2sRepair.repair(base, "ws")

        assertEquals(1, result.fixed)
        assertEquals(2, result.removed)
        assertEquals(0, result.unresolved)
        val visible = File(pack, "pack-abc.pack")
        assertFalse(Files.isSymbolicLink(visible.toPath()))
        assertEquals("PACKDATA", visible.readText())
        assertFalse(File(pack, ".l2s.tmp_pack_A").exists())
        assertFalse(File(pack, ".l2s.tmp_pack_A.0001").exists())

        val again = WorkspaceL2sRepair.repair(base, "ws")
        assertEquals(0, again.fixed)
        assertEquals(0, again.removed)
        assertEquals(0, again.unresolved)
    }

    @Test
    fun `manual repair state is compatible`() {
        val base = filesDir()
        val dir = File(base, "repo/.git/objects").apply { mkdirs() }
        // a manual pass already replaced the visible file but left the hidden backing file
        File(dir, "ab1234").writeText("OBJ")
        File(dir, ".l2s.tmp_obj_X.0001").writeText("OBJ")
        File(dir, ".aistack-l2s-123.tmp").writeText("partial")

        val result = WorkspaceL2sRepair.repair(base, "ws")

        assertEquals(0, result.fixed)
        assertEquals(2, result.removed)
        assertEquals(0, result.unresolved)
        assertEquals("OBJ", File(dir, "ab1234").readText())
        assertFalse(File(dir, ".l2s.tmp_obj_X.0001").exists())
        assertFalse(File(dir, ".aistack-l2s-123.tmp").exists())
    }

    @Test
    fun `dangling l2s link is left untouched and counted`() {
        val base = filesDir()
        val dir = File(base, "repo").apply { mkdirs() }
        Files.createSymbolicLink(
            File(dir, "broken").toPath(),
            File(fakeAbs("repo/.l2s.gone")).toPath(),
        )
        File(dir, ".l2s.orphan").writeText("x")

        val result = WorkspaceL2sRepair.repair(base, "ws")

        assertEquals(0, result.fixed)
        assertEquals(1, result.removed)
        assertEquals(1, result.unresolved)
        assertTrue(Files.isSymbolicLink(File(dir, "broken").toPath()))
        assertFalse(File(dir, ".l2s.orphan").exists())
    }

    @Test
    fun `legitimate symlinks are untouched`() {
        val base = filesDir()
        val dir = File(base, "repo").apply { mkdirs() }
        File(dir, "real.txt").writeText("hi")
        Files.createSymbolicLink(File(dir, "rel-link").toPath(), File("real.txt").toPath())
        Files.createSymbolicLink(File(dir, "abs-plain").toPath(), File("/etc/hosts").toPath())
        // l2s-looking target in another workspace's path is ignored too
        Files.createSymbolicLink(
            File(dir, "other").toPath(),
            File("/data/data/dev.aistack/files/workspaces/other/files/x/.l2s.y").toPath(),
        )

        val result = WorkspaceL2sRepair.repair(base, "ws")

        assertEquals(0, result.fixed)
        assertEquals(0, result.removed)
        assertEquals(0, result.unresolved)
        assertTrue(Files.isSymbolicLink(File(dir, "rel-link").toPath()))
        assertTrue(Files.isSymbolicLink(File(dir, "abs-plain").toPath()))
        assertTrue(Files.isSymbolicLink(File(dir, "other").toPath()))
    }
}
