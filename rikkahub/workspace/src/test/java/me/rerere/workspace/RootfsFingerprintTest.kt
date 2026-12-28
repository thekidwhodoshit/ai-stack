package me.rerere.workspace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

class RootfsFingerprintTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun tree(): File {
        val root = tmp.newFolder("linux")
        File(root, "etc").mkdirs()
        File(root, "etc/hosts").writeText("127.0.0.1 localhost\n")
        File(root, "bin").mkdirs()
        File(root, "bin/sh").writeText("#!/bin/sh\n")
        File(root, "tmp").mkdirs()
        File(root, "var/tmp").mkdirs()
        return root
    }

    @Test
    fun `fingerprint is stable when nothing changes`() {
        val root = tree()

        assertEquals(RootfsFingerprint.of(root), RootfsFingerprint.of(root))
    }

    @Test
    fun `a new or changed file changes the fingerprint`() {
        val root = tree()
        val before = RootfsFingerprint.of(root)
        File(root, "etc/new").writeText("x")
        val added = RootfsFingerprint.of(root)

        assertNotEquals(before, added)
        File(root, "etc/new").writeText("yy")
        assertNotEquals(added, RootfsFingerprint.of(root))
    }

    @Test
    fun `tmp and var tmp are ignored`() {
        val root = tree()
        val before = RootfsFingerprint.of(root)
        File(root, "tmp/file").writeText("temp")
        File(root, "var/tmp/other").writeText("temp")

        assertEquals(before, RootfsFingerprint.of(root))
    }

    @Test
    fun `a symlink target change changes the fingerprint`() {
        val root = tree()
        val link = File(root, "bin/link")
        Files.createSymbolicLink(link.toPath(), Paths.get("sh"))
        val before = RootfsFingerprint.of(root)
        link.delete()
        Files.createSymbolicLink(link.toPath(), Paths.get("true"))

        assertNotEquals(before, RootfsFingerprint.of(root))
    }

    @Test
    fun `a deleted file changes the fingerprint`() {
        val root = tree()
        val before = RootfsFingerprint.of(root)
        File(root, "etc/hosts").delete()

        assertNotEquals(before, RootfsFingerprint.of(root))
    }
}
