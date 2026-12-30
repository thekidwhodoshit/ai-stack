package me.rerere.workspace

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * 3.5.1 带来的 #2513 修复的核心: 递归删除不跟随软链 (根 fs 里指向 /sdcard 的链接
 * 以前会被 Kotlin 的 deleteRecursively 跟进真实的共享存储删用户文件)。
 * SymlinkDeletionTest 覆盖 cleanup 路径; 这里直接钉 deleteRecursivelyNoFollow 本身。
 */
class DeleteTempDirTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun `deleteRecursivelyNoFollow removes a real tree and never follows links`() {
        val outside = temp.newFolder("outside")
        val keep = File(outside, "keep.txt").apply { writeText("data") }
        val tree = temp.newFolder("tree")
        File(tree, "nested").mkdirs()
        File(tree, "nested/file.txt").writeText("x")
        java.nio.file.Files.createSymbolicLink(File(tree, "link").toPath(), outside.toPath())

        assertTrue(tree.deleteRecursivelyNoFollow())
        assertFalse(tree.exists())
        assertTrue("linked directory outside the tree must survive", keep.exists())
    }
}
