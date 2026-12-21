package me.rerere.workspace

import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.BasicFileAttributes

/**
 * Repairs PRoot `--link2symlink` artefacts in a workspace's file area before the chroot
 * runner uses it (WORKSPACE-DESIGN.md, "PRoot `.l2s.*` artefacts in the workspace files").
 *
 * Under PRoot a hard link becomes a symlink whose target is an absolute path back into the
 * app's files dir (`/data/data/<pkg>/files/workspaces/<root>/files/.../.l2s.*`) plus hidden
 * `.l2s.*` backing files. PRoot resolves those; a chroot cannot. The repair replaces each
 * such symlink with a copy of the file it resolves to and then removes the `.l2s.*`
 * leftovers.
 *
 * The pass is content-driven and idempotent, so running it by hand (or a partial manual
 * repair) cannot break the automatic one:
 * - only symlinks whose absolute target contains `/.l2s.` and maps under [filesDir] are
 *   touched; every other link or file is left alone;
 * - a resolvable link is replaced atomically (temp file + rename in the same directory,
 *   POSIX mode and mtime copied from the resolved file);
 * - a link that cannot be resolved is left as-is and counted; `.l2s.*` entries an
 *   unresolved link still maps to are not deleted;
 * - leftover `.l2s.*` entries (including ones a manual pass already dereferenced) and stray
 *   temp files from an interrupted run are removed;
 * - a second run is a no-op.
 */
internal object WorkspaceL2sRepair {

    data class Result(val fixed: Int, val removed: Int, val unresolved: Int)

    private const val L2S_PREFIX = ".l2s."
    private const val L2S_MARK = "/.l2s."
    private const val TMP_PREFIX = ".aistack-l2s-"
    private const val MAX_HOPS = 16

    fun repair(filesDir: File, root: String): Result {
        val base = filesDir.toPath()
        if (!Files.isDirectory(base, LinkOption.NOFOLLOW_LINKS)) return Result(0, 0, 0)
        val marker = "/workspaces/$root/files/"
        val links = ArrayList<Path>()
        val leftovers = ArrayList<Path>()
        Files.walkFileTree(base, object : SimpleFileVisitor<Path>() {
            override fun visitFile(file: Path, attrs: BasicFileAttributes): FileVisitResult {
                val name = file.fileName?.toString().orEmpty()
                if (name.startsWith(L2S_PREFIX) || name.startsWith(TMP_PREFIX)) {
                    leftovers.add(file)
                } else if (attrs.isSymbolicLink && isL2sLink(file, marker)) {
                    links.add(file)
                }
                return FileVisitResult.CONTINUE
            }

            override fun visitFileFailed(file: Path, exc: IOException): FileVisitResult = FileVisitResult.CONTINUE
        })

        var fixed = 0
        var unresolved = 0
        val keep = HashSet<Path>()
        for (link in links) {
            val source = resolve(link, base, marker)
            if (source == null) {
                unresolved++
                candidateOf(link, base, marker)?.let { keep.add(it) }
                continue
            }
            try {
                replaceWithCopy(link, source)
                fixed++
            } catch (_: IOException) {
                unresolved++
                candidateOf(link, base, marker)?.let { keep.add(it) }
            }
        }

        var removed = 0
        for (entry in leftovers) {
            if (keep.contains(entry)) continue
            val deleted = try {
                Files.deleteIfExists(entry)
            } catch (_: IOException) {
                false
            }
            if (deleted) removed++
        }
        return Result(fixed, removed, unresolved)
    }

    private fun isL2sLink(link: Path, marker: String): Boolean {
        val target = try {
            Files.readSymbolicLink(link)
        } catch (_: IOException) {
            return false
        }
        val text = target.toString()
        return target.isAbsolute && text.contains(L2S_MARK) && text.contains(marker)
    }

    private fun candidateOf(link: Path, base: Path, marker: String): Path? {
        val text = try {
            Files.readSymbolicLink(link).toString()
        } catch (_: IOException) {
            return null
        }
        val index = text.indexOf(marker)
        if (index < 0) return null
        val candidate = base.resolve(text.substring(index + marker.length)).normalize()
        return candidate.takeIf { it.startsWith(base) }
    }

    /** Follows the link chain (absolute l2s targets map into [base]; relative hops stay local). */
    private fun resolve(link: Path, base: Path, marker: String): Path? {
        var current = link
        var hops = 0
        while (hops < MAX_HOPS) {
            val target = try {
                Files.readSymbolicLink(current)
            } catch (_: IOException) {
                return null
            }
            val next = if (target.isAbsolute) {
                val text = target.toString()
                val index = text.indexOf(marker)
                if (index < 0) return null
                base.resolve(text.substring(index + marker.length))
            } else {
                (current.parent ?: return null).resolve(target)
            }
            val normalized = next.normalize()
            if (!normalized.startsWith(base)) return null
            if (Files.isSymbolicLink(normalized)) {
                current = normalized
                hops++
                continue
            }
            return normalized.takeIf { Files.isRegularFile(it) }
        }
        return null
    }

    private fun replaceWithCopy(link: Path, source: Path) {
        val dir = link.parent ?: throw IOException("no parent for $link")
        val tmp = Files.createTempFile(dir, TMP_PREFIX, ".tmp")
        try {
            Files.copy(source, tmp, StandardCopyOption.REPLACE_EXISTING)
            try {
                Files.setPosixFilePermissions(tmp, Files.getPosixFilePermissions(source))
            } catch (_: Exception) {
            }
            try {
                Files.setLastModifiedTime(tmp, Files.getLastModifiedTime(source))
            } catch (_: Exception) {
            }
            try {
                Files.move(tmp, link, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(tmp, link, StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            Files.deleteIfExists(tmp)
        }
    }
}
