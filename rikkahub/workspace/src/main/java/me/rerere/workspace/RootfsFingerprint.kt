package me.rerere.workspace

import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest

/**
 * SHA-256 fingerprint of a PRoot rootfs tree, used to notice when it changed since the chroot
 * rootfs was last seeded from it (WORKSPACE-DESIGN.md "Re-seed automation").
 *
 * One line per entry, sorted: `f|relpath|size|mtime` for files, `l|relpath|target` for
 * symlinks, `d|relpath` for directories. The rootfs's top-level `tmp` and `var/tmp` are
 * skipped (the app wipes them at start and PRoot commands write temp files there).
 */
internal object RootfsFingerprint {
    private val SKIPPED = setOf("tmp", "var/tmp")

    fun of(linuxDir: File): String {
        val root = linuxDir.toPath()
        val lines = ArrayList<String>()
        walk(root, root, lines)
        lines.sort()
        val digest = MessageDigest.getInstance("SHA-256")
        lines.forEach { line ->
            digest.update(line.toByteArray(Charsets.UTF_8))
            digest.update('\n'.code.toByte())
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun walk(root: Path, dir: Path, lines: MutableList<String>) {
        val entries = dir.toFile().listFiles() ?: return
        for (entry in entries) {
            val path = entry.toPath()
            val rel = root.relativize(path).joinToString("/") { it.toString() }
            if (rel in SKIPPED) continue
            when {
                Files.isSymbolicLink(path) -> {
                    val target = runCatching { Files.readSymbolicLink(path).toString() }.getOrDefault("?")
                    lines += "l|$rel|$target"
                }

                entry.isDirectory -> {
                    lines += "d|$rel"
                    walk(root, path, lines)
                }

                entry.isFile -> lines += "f|$rel|${entry.length()}|${entry.lastModified()}"
            }
        }
    }
}
