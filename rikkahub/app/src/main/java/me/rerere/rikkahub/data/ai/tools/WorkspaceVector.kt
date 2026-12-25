package me.rerere.rikkahub.data.ai.tools

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import me.rerere.ai.provider.CustomBody
import me.rerere.ai.provider.EmbeddingGenerationParams
import me.rerere.ai.provider.Model
import me.rerere.ai.provider.Provider
import me.rerere.ai.provider.ProviderManager
import me.rerere.ai.provider.ProviderSetting
import me.rerere.ai.provider.providers.litert.LitertLocalProvider
import me.rerere.common.android.Log
import me.rerere.rikkahub.data.datastore.LITERT_EMBEDDING_MODEL_ID
import me.rerere.rikkahub.data.datastore.Settings
import me.rerere.rikkahub.data.datastore.SettingsStore
import me.rerere.rikkahub.data.datastore.findModelById
import me.rerere.rikkahub.data.datastore.findProvider
import me.rerere.rikkahub.data.repository.WorkspaceRepository
import me.rerere.rikkahub.utils.JsonInstant
import me.rerere.rikkahub.utils.Profiler
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.sqrt
import kotlin.uuid.Uuid

/**
 * The vector layer of the RAG pre-step (WORKSPACE-DESIGN.md, "Vector layer over the keyword
 * pre-step"): chunk the workspace's text files, embed the chunks with the workspace's chosen
 * embedding model, and keep the vectors app-side under `filesDir/vector/<workspaceId>/` — outside
 * the PRoot bind (`filesDir/workspaces/<root>/files` is what the workspace sees as `/workspace`),
 * so the workspace can never read or touch the index. Not in backups; deleted with the workspace;
 * rebuilt from the workspace when needed.
 *
 * Numbers are Gemini's defaults recorded in the design doc: 50-line chunks with 10-line overlap,
 * 2,000-char cap, 80 non-ws-char minimum, 32-input embedding batches, dimensions 1024 tried first
 * with a one-shot fallback without dimensions, `input_type` passage/query only for NVIDIA NIM
 * hosts, vectors L2-normalized client-side. Every text file in the workspace is indexed — no
 * file-size or chunk caps (operator, 2026-12-20); non-text files are filtered out by extension
 * (`binaryPath`) and a content check (`looksBinary`). The background build pauses between
 * embedding batches, longer while the battery is warm (`buildBatchPauseMs`), so it does not
 * cook the phone. No provider-limit handling: a failed embedding call is logged and the
 * build/pre-step just falls back to keyword-only.
 */
internal object WorkspaceVector {
    private const val TAG = "WorkspaceVector"

    const val SCHEMA_VERSION = 5
    const val CHUNK_LINES = 50
    const val CHUNK_OVERLAP = 10
    const val MAX_CHUNK_CHARS = 2_000
    const val MIN_CHUNK_CHARS = 80
    const val EMBED_BATCH = 32
    const val PREFERRED_DIMENSIONS = 1024
    const val INLINE_MAX_CHUNKS = 20
    private const val LIST_TIMEOUT_MS = 20_000L
    private const val MAX_LIST_CHARS = 8 * 1024 * 1024

    /** Pause between embedding batches of a background build — the NPU runs at ~120 ms/chunk. */
    private const val BATCH_PAUSE_MS = 1_000L
    private const val HOT_BATCH_PAUSE_MS = 8_000L
    private const val COOLING_BATCH_PAUSE_MS = 30_000L
    private const val HOT_TEMPERATURE_C = 40f
    private const val COOLING_TEMPERATURE_C = 43f

    /** Extensions that hold no text — never listed (no manifest row) or embedded. */
    private val BINARY_EXTENSIONS = setOf(
        "png", "jpg", "jpeg", "gif", "webp", "bmp", "ico", "heic", "heif", "avif", "tiff", "tif",
        "pdf", "zip", "gz", "tgz", "tar", "bz2", "xz", "7z", "rar", "jar", "aar", "apk", "aab",
        "dex", "class", "so", "dylib", "dll", "exe", "bin", "o", "a", "wasm",
        "mp3", "mp4", "wav", "ogg", "opus", "flac", "m4a", "aac", "webm", "mkv", "mov", "avi",
        "ttf", "otf", "woff", "woff2", "eot", "ttc",
        "db", "sqlite", "sqlite3", "p12", "pfx", "jks", "keystore", "der",
    )

    @Serializable
    data class IndexedFile(
        val path: String,
        val size: Long,
        val mtimeMs: Long,
        val chunkStart: Int,
        val chunkCount: Int,
    )

    @Serializable
    data class IndexedChunk(
        val path: String,
        val start: Int,
        val end: Int,
        val preview: String,
    )

    @Serializable
    data class VectorManifest(
        val schemaVersion: Int = SCHEMA_VERSION,
        val modelId: String,
        val dimensions: Int,
        /** The `input_type` used for the passage embeddings ("passage", or "" when the host takes none). */
        val inputType: String = "",
        /** The workspace-relative root folder the index covers ("" = all of /workspace). */
        val rootDir: String = "",
        val chunkLines: Int = CHUNK_LINES,
        val chunkOverlap: Int = CHUNK_OVERLAP,
        val maxChunkChars: Int = MAX_CHUNK_CHARS,
        val builtAt: Long = 0L,
        val files: List<IndexedFile> = emptyList(),
        val chunks: List<IndexedChunk> = emptyList(),
    )

    class LoadedIndex(
        val manifest: VectorManifest,
        /** Chunk-major, little-endian float32 vectors flattened; chunk i is [i*dims, (i+1)*dims). */
        val vectors: FloatArray,
    )

    internal data class ListedFile(val path: String, val size: Long, val mtimeMs: Long)

    internal data class TextChunk(val start: Int, val end: Int, val text: String, val preview: String)

    internal data class EmbedOutcome(
        val vectors: List<FloatArray>,
        val dimensions: Int,
        val inputType: String,
    )

    // ---------------------------------------------------------------- storage

    private fun vectorRoot(context: Context): File = File(context.filesDir, "vector")

    fun indexDir(context: Context, workspaceId: String): File = File(vectorRoot(context), workspaceId)

    fun loadIndex(context: Context, workspaceId: String): LoadedIndex? {
        val dir = indexDir(context, workspaceId)
        val manifestFile = File(dir, "manifest.json")
        val vectorsFile = File(dir, "vectors.bin")
        if (!manifestFile.exists() || !vectorsFile.exists()) return null
        return runCatching {
            val manifest = JsonInstant.decodeFromString<VectorManifest>(manifestFile.readText())
            val bytes = vectorsFile.readBytes()
            if (bytes.size % 4 != 0) return null
            val floats = FloatArray(bytes.size / 4)
            ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(floats)
            if (manifest.dimensions <= 0 || manifest.chunks.size * manifest.dimensions != floats.size) return null
            LoadedIndex(manifest, floats)
        }.getOrNull()
    }

    private class IndexEntry(val index: LoadedIndex, @Volatile var lastUsedAt: Long)

    private val indexCache = ConcurrentHashMap<String, IndexEntry>()
    private val indexScopes = ConcurrentHashMap<String, Int>()
    private const val INDEX_IDLE_TTL_MS = 60_000L

    /**
     * Loads the workspace's current index (app-side), or null when there is none / it is unreadable.
     *
     * Kept in memory while a turn holds it ([beginTurnHold]/[endTurnHold]) or for
     * [INDEX_IDLE_TTL_MS] after the last read: an all-files 256-dim index is ~50 MB and re-reading
     * it from disk on every tool call was the biggest per-call cost (operator, 2026-12-21).
     * Released the moment the last turn on the workspace ends (ref-counted across conversations)
     * or after the idle TTL — nothing big stays in RAM when unused (operator, 2026-12-20).
     */
    fun loadedIndex(workspaceId: String): LoadedIndex? {
        val now = System.currentTimeMillis()
        indexCache[workspaceId]?.let { entry ->
            if ((indexScopes[workspaceId] ?: 0) > 0 || now - entry.lastUsedAt < INDEX_IDLE_TTL_MS) {
                entry.lastUsedAt = now
                return entry.index
            }
            if (indexCache.remove(workspaceId, entry)) {
                Log.i(TAG, "index: dropped idle index ($workspaceId)")
            }
        }
        val index = runCatching { loadIndex(WorkspaceVectorSupport.appContext, workspaceId) }.getOrNull()
        if (index != null) {
            indexCache[workspaceId] = IndexEntry(index, now)
            startSweeper()
        }
        return index
    }

    /** Starts a turn's hold on [workspaceId]: the loaded index stays in RAM and the LiteRT engine stays warm. */
    fun beginTurnHold(workspaceId: String) {
        indexScopes.merge(workspaceId, 1) { a, b -> a + b }
        touchTurnHold(workspaceId)
    }

    /** Ends the hold; when no turn is left on [workspaceId] the index and engine are released right away. */
    fun endTurnHold(workspaceId: String) {
        val left = indexScopes.compute(workspaceId) { _, count ->
            val next = (count ?: 0) - 1
            if (next <= 0) null else next
        } ?: 0
        if (left <= 0) {
            if (indexCache.remove(workspaceId) != null) {
                Log.i(TAG, "index: released from RAM ($workspaceId)")
            }
            heldEngines.remove(workspaceId)?.let { held ->
                held.provider.releaseEngine()
                Log.i(TAG, "engine: released at turn end ($workspaceId)")
            }
        }
    }

    private class HeldEngine(val provider: LitertLocalProvider, @Volatile var lastUsedAt: Long)

    private val heldEngines = ConcurrentHashMap<String, HeldEngine>()
    private const val ENGINE_KEEP_WARM_MS = 120_000L
    private const val SWEEP_INTERVAL_MS = 30_000L

    @Volatile
    private var sweeperStarted = false

    /**
     * Marks [workspaceId] as in use: refreshes the cached index's timestamp and keeps the LiteRT
     * engine open for the rest of the turn (plus [ENGINE_KEEP_WARM_MS] of quiet — loading the
     * model on the NPU costs seconds, so a turn's embeds should not pay it more than once).
     */
    fun touchTurnHold(workspaceId: String) {
        val now = System.currentTimeMillis()
        indexCache[workspaceId]?.let { it.lastUsedAt = now }
        startSweeper()
        val held = heldEngines[workspaceId]
        if (held != null) {
            held.lastUsedAt = now
            return
        }
        val provider = litertProviderFor(LITERT_EMBEDDING_MODEL_ID.toString()) ?: return
        heldEngines[workspaceId] = HeldEngine(provider, now)
        provider.holdEngine()
    }

    /**
     * Drops an unheld cached index after [INDEX_IDLE_TTL_MS] and releases a LiteRT engine that
     * has been quiet for [ENGINE_KEEP_WARM_MS]. Runs on a 30 s timer whenever an index is cached
     * or touched, so a quiet workspace really does give the RAM back instead of waiting for the
     * next `loadedIndex` call.
     */
    private fun startSweeper() {
        synchronized(this) {
            if (sweeperStarted) return
            sweeperStarted = true
        }
        scope.launch {
            while (true) {
                delay(SWEEP_INTERVAL_MS)
                val now = System.currentTimeMillis()
                for ((id, entry) in indexCache) {
                    if ((indexScopes[id] ?: 0) <= 0 && now - entry.lastUsedAt >= INDEX_IDLE_TTL_MS &&
                        indexCache.remove(id, entry)
                    ) {
                        Log.i(TAG, "index: released after idle ($id)")
                    }
                }
                for ((id, held) in heldEngines) {
                    if (now - held.lastUsedAt >= ENGINE_KEEP_WARM_MS && heldEngines.remove(id, held)) {
                        held.provider.releaseEngine()
                        Log.i(TAG, "engine: released after idle ($id)")
                    }
                }
            }
        }
    }

    private fun saveIndex(context: Context, workspaceId: String, manifest: VectorManifest, vectors: FloatArray) {
        val root = vectorRoot(context)
        root.mkdirs()
        val target = File(root, workspaceId)
        val staging = File(root, "$workspaceId.tmp")
        staging.deleteRecursively()
        staging.mkdirs()
        if (!staging.isDirectory) error("cannot create ${staging.absolutePath}")
        File(staging, "manifest.json").writeText(JsonInstant.encodeToString(manifest))
        val buffer = ByteBuffer.allocate(vectors.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        buffer.asFloatBuffer().put(vectors)
        File(staging, "vectors.bin").writeBytes(buffer.array())
        val old = File(root, "$workspaceId.old")
        old.deleteRecursively()
        if (target.exists() && !target.renameTo(old)) target.deleteRecursively()
        if (!staging.renameTo(target)) {
            staging.copyRecursively(target, overwrite = true)
            staging.deleteRecursively()
        }
        old.deleteRecursively()
        // The freshly saved index is the one the next pre-step will load: keep it in the cache.
        indexCache[workspaceId] = IndexEntry(LoadedIndex(manifest, vectors), System.currentTimeMillis())
        startSweeper()
    }

    /** Drops the workspace's index (workspace deleted or its embedding model changed). */
    fun deleteIndex(workspaceId: String) {
        val context = runCatching { WorkspaceVectorSupport.appContext }.getOrNull() ?: return
        val root = vectorRoot(context)
        File(root, workspaceId).deleteRecursively()
        File(root, "$workspaceId.tmp").deleteRecursively()
        File(root, "$workspaceId.old").deleteRecursively()
        File(root, "$workspaceId.build").deleteRecursively()
        indexCache.remove(workspaceId)
        jobs[workspaceId]?.cancel()
        jobs.remove(workspaceId)
    }

    // ------------------------------------------------------ resumable full build

    /**
     * The full build's on-disk cache: every embedded chunk is appended to `vectors.part` as one
     * record — the chunk's SHA-256 key (model id + the exact text embedded for it, 32 bytes)
     * followed by its vector (dimensions × little-endian float32). A process kill mid-build
     * leaves the records behind; the next build re-chunks the workspace, hashes each chunk text
     * and embeds only the chunks with no record yet, so it resumes where the last run stopped
     * and stays valid across workspace edits (a changed file's chunks are re-embedded, every
     * untouched chunk keeps its vector).
     */
    @Serializable
    private data class PartialBuildMeta(
        val schemaVersion: Int = SCHEMA_VERSION,
        val modelId: String,
        val dimensions: Int = 0,
        val inputType: String = "",
        val chunkLines: Int = CHUNK_LINES,
        val chunkOverlap: Int = CHUNK_OVERLAP,
        val maxChunkChars: Int = MAX_CHUNK_CHARS,
    ) {
        fun matches(modelId: String): Boolean =
            schemaVersion == SCHEMA_VERSION &&
                this.modelId == modelId &&
                dimensions > 0 &&
                chunkLines == CHUNK_LINES &&
                chunkOverlap == CHUNK_OVERLAP &&
                maxChunkChars == MAX_CHUNK_CHARS
    }

    private const val CHUNK_KEY_BYTES = 32

    private fun partialBuildDir(context: Context, workspaceId: String): File =
        File(vectorRoot(context), "$workspaceId.build")

    private fun savePartialMeta(dir: File, meta: PartialBuildMeta) {
        val target = File(dir, "meta.json")
        val tmp = File(dir, "meta.json.tmp")
        tmp.writeText(JsonInstant.encodeToString(meta))
        if (!tmp.renameTo(target)) {
            target.delete()
            tmp.renameTo(target)
        }
    }

    private fun ByteArray.toHex(): String {
        val digits = "0123456789abcdef"
        val out = CharArray(size * 2)
        for (i in indices) {
            val v = this[i].toInt() and 0xff
            out[i * 2] = digits[v ushr 4]
            out[i * 2 + 1] = digits[v and 0x0f]
        }
        return String(out)
    }

    private fun String.hexToBytes(): ByteArray {
        val out = ByteArray(length / 2)
        for (i in out.indices) {
            out[i] = ((Character.digit(this[i * 2], 16) shl 4) or Character.digit(this[i * 2 + 1], 16)).toByte()
        }
        return out
    }

    /** Key of one chunk: SHA-256 over the model id and the exact text embedded for it. */
    private fun chunkKey(modelId: String, text: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(modelId.toByteArray(Charsets.UTF_8))
        digest.update(0.toByte())
        digest.update(text.toByteArray(Charsets.UTF_8))
        return digest.digest().toHex()
    }

    private fun partialRecordSize(dims: Int): Int = CHUNK_KEY_BYTES + dims * 4

    private fun readFully(input: FileInputStream, buffer: ByteArray, offset: Int, length: Int) {
        var read = 0
        while (read < length) {
            val n = input.read(buffer, offset + read, length - read)
            if (n < 0) error("partial build cache truncated")
            read += n
        }
    }

    /** Keys already in `vectors.part` (one record per embedded chunk). Truncates a torn tail. */
    private fun readPartialKeys(file: File, recordSize: Int): Set<String> {
        if (!file.isFile) return emptySet()
        val length = file.length()
        val records = (length / recordSize).toInt()
        if (length != records.toLong() * recordSize) {
            // A kill can leave a torn last record: drop it, its chunk is embedded again.
            RandomAccessFile(file, "rw").use { it.setLength(records.toLong() * recordSize) }
        }
        val keys = HashSet<String>(records * 2)
        val record = ByteArray(recordSize)
        FileInputStream(file).use { input ->
            for (i in 0 until records) {
                readFully(input, record, 0, CHUNK_KEY_BYTES)
                keys.add(record.copyOfRange(0, CHUNK_KEY_BYTES).toHex())
                if (recordSize > CHUNK_KEY_BYTES) readFully(input, record, 0, recordSize - CHUNK_KEY_BYTES)
            }
        }
        return keys
    }

    private fun appendPartialRecords(file: File, keys: List<String>, vectors: List<FloatArray>, dims: Int) {
        require(keys.size == vectors.size) { "keys ${keys.size} != vectors ${vectors.size}" }
        val recordSize = partialRecordSize(dims)
        val out = ByteArray(keys.size * recordSize)
        for (i in keys.indices) {
            val vector = vectors[i]
            require(vector.size == dims) { "vector size ${vector.size} != dims $dims" }
            val keyBytes = keys[i].hexToBytes()
            require(keyBytes.size == CHUNK_KEY_BYTES) { "key must be $CHUNK_KEY_BYTES bytes" }
            System.arraycopy(keyBytes, 0, out, i * recordSize, CHUNK_KEY_BYTES)
            ByteBuffer.wrap(out, i * recordSize + CHUNK_KEY_BYTES, dims * 4)
                .order(ByteOrder.LITTLE_ENDIAN)
                .asFloatBuffer()
                .put(vector)
        }
        FileOutputStream(file, true).use { it.write(out) }
    }

    /** Assembles the chunk-major flat vectors from the cached records, in [planKeys] order. */
    private fun assemblePartialVectors(
        file: File,
        dims: Int,
        planKeys: List<String>,
        total: Int,
    ): FloatArray {
        val positions = HashMap<String, MutableList<Int>>()
        planKeys.forEachIndexed { index, key -> positions.getOrPut(key) { ArrayList(1) }.add(index) }
        val flat = FloatArray(total * dims)
        val filled = BooleanArray(total)
        val recordSize = partialRecordSize(dims)
        val record = ByteArray(recordSize)
        var done = 0
        FileInputStream(file).use { input ->
            val records = (file.length() / recordSize).toInt()
            for (i in 0 until records) {
                readFully(input, record, 0, recordSize)
                val key = record.copyOfRange(0, CHUNK_KEY_BYTES).toHex()
                val targets = positions[key] ?: continue
                for (index in targets) {
                    if (filled[index]) continue
                    ByteBuffer.wrap(record, CHUNK_KEY_BYTES, dims * 4)
                        .order(ByteOrder.LITTLE_ENDIAN)
                        .asFloatBuffer()
                        .get(flat, index * dims, dims)
                    filled[index] = true
                    done++
                }
            }
        }
        check(done == total) { "partial build cache is missing ${total - done} chunks" }
        return flat
    }

    // ----------------------------------------------------------- file listing

    // The listing is written to a temp file inside the environment: executeCommand's stdout is
    // capped at MAX_OUTPUT_CHARS (128 KB), which is ~1,800 stat lines - the first 128 KB of a
    // 10,000-file workspace is all .git objects, so the in-band listing parsed to zero files.
    // Also: keep stderr in the command result (the list: log line carries its first 200 chars);
    // only stdout goes to the temp file.
    // The non-git fallback prunes the directories excludedPath drops (.git, node_modules, dist,
    // build, .ssh) so they are never stat'ed or written into the listing file; the git branch
    // already leaves .git and ignored files out.
    private fun listScript(path: String): String = """
        if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
        git ls-files -z --cached --others --exclude-standard | xargs -0 stat -c '%s %Y %n' > '$path'
        else
        find . \( -name .git -o -name node_modules -o -name dist -o -name build -o -name .ssh \) -prune -o -type f -exec stat -c '%s %Y %n' {} + > '$path'
        fi
    """.trimIndent()

    private fun stderrHead(stderr: String): String = stderr.take(200).replace('\n', ' ').trim()

    /**
     * Lists the workspace file area's candidate files (relative path, size, mtime): `git ls-files`
     * inside a git repo (honors .gitignore), a bare `find` otherwise; exclusions and size caps are
     * applied here too. The listing is read from a temp file, not from the command's stdout.
     * [root] narrows the listing to one folder inside /workspace ("" = all of it); the returned
     * paths are still workspace-relative ("<root>/...").
     */
    internal suspend fun listFiles(
        workspaceRepository: WorkspaceRepository,
        workspaceId: String,
        root: String = "",
    ): List<ListedFile> = Profiler.traceSuspend("vector.list", detail = "root=${root.ifBlank { "." }}") {
        listFilesInternal(workspaceRepository, workspaceId, root)
    }

    private suspend fun listFilesInternal(
        workspaceRepository: WorkspaceRepository,
        workspaceId: String,
        root: String,
    ): List<ListedFile> {
        val safeId = workspaceId.filter { it.isLetterOrDigit() || it == '-' || it == '_' }
        val listPath = "/tmp/rikkahub-list-$safeId.txt"
        val result = workspaceRepository.executeCommand(
            id = workspaceId,
            command = listScript(listPath),
            cwd = root,
            timeoutMillis = LIST_TIMEOUT_MS,
            span = "vector.list.shell",
        )
        val text = try {
            val bytes = workspaceRepository.absoluteFileSize(workspaceId, listPath)
            require(bytes <= MAX_LIST_CHARS) { "listing is $bytes bytes (max $MAX_LIST_CHARS)" }
            ByteArrayOutputStream(bytes.toInt()).use { out ->
                workspaceRepository.exportAbsoluteFile(workspaceId, listPath, out)
                out.toString(Charsets.UTF_8.name())
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.w(
                TAG,
                "list: exit=${result.exitCode} timedOut=${result.timedOut} stdout=${result.stdout.length}ch " +
                    "stderr=\"${stderrHead(result.stderr)}\" read failed: ${error.message} ($workspaceId)",
            )
            return emptyList()
        }
        runCatching {
            workspaceRepository.executeCommand(
                id = workspaceId,
                command = "rm -f -- '$listPath'",
                cwd = "",
                timeoutMillis = LIST_TIMEOUT_MS,
                span = "vector.list.shell",
            )
        }.onFailure { error ->
            Log.w(TAG, "list: cleanup failed: ${error.message} ($workspaceId)")
        }
        val files = LinkedHashMap<String, ListedFile>()
        var lines = 0
        for (line in text.lineSequence()) {
            if (line.isBlank()) continue
            lines++
            val first = line.indexOf(' ')
            if (first <= 0) continue
            val second = line.indexOf(' ', first + 1)
            if (second <= first + 1) continue
            val size = line.substring(0, first).toLongOrNull() ?: continue
            val mtimeSec = line.substring(first + 1, second).toLongOrNull() ?: continue
            val relative = line.substring(second + 1).trim().removePrefix("./")
            if (relative.isEmpty()) continue
            val path = if (root.isEmpty()) relative else "$root/$relative"
            if (excludedPath(path) || binaryPath(path)) continue
            if (size <= 0) continue
            files[path] = ListedFile(path, size, mtimeSec * 1000L)
        }
        Log.i(
            TAG,
            "list: exit=${result.exitCode} timedOut=${result.timedOut} chars=${text.length} lines=$lines " +
                "parsed=${files.size} stderr=\"${stderrHead(result.stderr)}\" ($workspaceId)",
        )
        Profiler.count("vector.list.files", files.size.toLong())
        return files.values.toList()
    }

    /** Paths never embedded (credentials, vendored trees, build output, lockfiles). */
    internal fun excludedPath(path: String): Boolean {
        val segments = path.lowercase().split('/')
        if (".git" in segments || "node_modules" in segments || "dist" in segments ||
            "build" in segments || ".ssh" in segments
        ) {
            return true
        }
        val name = segments.lastOrNull().orEmpty()
        if (name.startsWith(".env")) return true
        if (name == "hosts.yml" || name.endsWith(".lock") || name.endsWith(".pem") || name.endsWith(".key")) return true
        return false
    }

    /** Non-text file by extension: never listed (no manifest row) or embedded. */
    internal fun binaryPath(path: String): Boolean {
        val name = path.substringAfterLast('/').lowercase()
        val dot = name.lastIndexOf('.')
        if (dot <= 0) return false
        return name.substring(dot + 1) in BINARY_EXTENSIONS
    }

    /** Non-text content check: NUL bytes, other control characters or a share of UTF-8 replacement chars. */
    private fun looksBinary(text: String): Boolean {
        if (text.isEmpty()) return false
        if (text.indexOf('\u0000') >= 0) return true
        val sample = minOf(text.length, 4096)
        var bad = 0
        for (i in 0 until sample) {
            val c = text[i]
            if (c == '\uFFFD' || (c < ' ' && c != '\n' && c != '\r' && c != '\t')) bad++
        }
        return bad * 20 > sample
    }

    /** Docs/src before everything else, tests last (Gemini: prioritize docs/src over tests). */
    private fun filePriority(path: String): Int {
        val lower = path.lowercase()
        if (lower.contains("/test/") || lower.contains("/tests/") || lower.contains("test_") ||
            lower.endsWith("_test.kt") || lower.endsWith(".test.ts") || lower.endsWith(".test.js")
        ) {
            return 2
        }
        if (lower.endsWith(".md") || lower.startsWith("docs/") || lower.contains("/docs/") || lower.contains("/src/")) {
            return 0
        }
        return 1
    }

    // --------------------------------------------------------------- chunking

    internal fun chunkFile(text: String): List<TextChunk> {
        val lines = text.split('\n')
        if (lines.isEmpty()) return emptyList()
        val out = ArrayList<TextChunk>()
        var start = 0
        while (start < lines.size) {
            val limit = minOf(start + CHUNK_LINES, lines.size)
            // A window ends where the char cap actually stops it, not at start + CHUNK_LINES:
            // the recorded line range must only claim the lines whose text was embedded. A line
            // longer than the cap on its own is skipped (one line, un-splittable by lines).
            val sb = StringBuilder()
            var end = start
            var blockedByLongLine = false
            while (end < limit) {
                val line = lines[end].trimEnd('\r')
                if (line.length > MAX_CHUNK_CHARS) {
                    blockedByLongLine = true
                    break
                }
                val addition = if (sb.isEmpty()) line else "\n$line"
                if (sb.length + addition.length > MAX_CHUNK_CHARS) break
                sb.append(addition)
                end++
            }
            if (end == start) {
                start++
                continue
            }
            val remaining = lines.size - end
            // Fold a short trailing tail (< 15 lines) into this window when it still fits the cap.
            if (end == limit && remaining in 1 until 15 &&
                windowText(lines, start, lines.size).length <= MAX_CHUNK_CHARS
            ) {
                end = lines.size
            }
            val body = windowText(lines, start, end)
            if (body.count { !it.isWhitespace() } >= MIN_CHUNK_CHARS) {
                out.add(
                    TextChunk(
                        start = start + 1,
                        end = end,
                        text = body,
                        preview = previewOf(lines, start, end),
                    )
                )
            }
            if (end >= lines.size) break
            // A window cut short by the char cap continues with the usual overlap; one stopped
            // by an over-long line skips that line instead of re-reading the same lines again.
            start = if (blockedByLongLine) end + 1 else maxOf(end - CHUNK_OVERLAP, start + 1)
        }
        return out
    }

    private fun windowText(lines: List<String>, startIdx: Int, endIdx: Int): String {
        val sb = StringBuilder()
        for (i in startIdx until endIdx) {
            val line = lines[i].trimEnd('\r')
            val addition = if (sb.isEmpty()) line else "\n$line"
            if (sb.length + addition.length > MAX_CHUNK_CHARS) {
                if (sb.isEmpty()) sb.append(line.take(MAX_CHUNK_CHARS))
                break
            }
            sb.append(addition)
        }
        return sb.toString()
    }

    private fun previewOf(lines: List<String>, startIdx: Int, endIdx: Int): String {
        var fallback: String? = null
        for (i in startIdx until endIdx) {
            val trimmed = lines[i].trim()
            if (trimmed.isEmpty()) continue
            if (fallback == null) fallback = trimmed
            val comment = trimmed.startsWith("//") || trimmed.startsWith("#") || trimmed.startsWith("/*") ||
                trimmed.startsWith("*") || trimmed.startsWith("--") || trimmed.startsWith("<!--")
            if (!comment) return trimmed.take(200)
        }
        return (fallback ?: "").take(200)
    }

    // -------------------------------------------------------------- embedding

    private fun normalize(vector: List<Float>): FloatArray {
        var sum = 0.0
        for (value in vector) sum += value.toDouble() * value.toDouble()
        val norm = sqrt(sum)
        val out = FloatArray(vector.size)
        if (norm > 0.0) {
            for (i in vector.indices) out[i] = (vector[i] / norm).toFloat()
        }
        return out
    }

    private fun currentSettings(): Settings? =
        runCatching { WorkspaceVectorSupport.settingsStore.settingsFlow.value }.getOrNull()?.takeIf { !it.init }

    /**
     * Embeds [texts] with the workspace's model: one `/embeddings` request per
     * [EMBED_BATCH] inputs, `dimensions = 1024` first (one retry without dimensions on any
     * failure), `input_type` via custom body only for NVIDIA NIM hosts.
     */
    internal suspend fun embedTexts(
        modelId: String,
        texts: List<String>,
        inputType: String,
    ): EmbedOutcome {
        val settings = currentSettings() ?: error("settings not ready")
        val uuid = runCatching { Uuid.parse(modelId) }.getOrNull() ?: error("bad embedding model id: $modelId")
        val model = settings.findModelById(uuid) ?: error("embedding model not found: $modelId")
        val providerSetting = model.findProvider(settings.providers) ?: error("embedding provider not found")
        val provider = WorkspaceVectorSupport.providerManager.getProviderByType(providerSetting)
        // The LiteRT engine only stays loaded for this call (or for a whole build via embedAll's
        // hold) — it is closed the moment the last user releases it.
        val localEngine = provider as? LitertLocalProvider
        localEngine?.holdEngine()
        try {
            return embedTextsWith(provider, providerSetting, model, inputType, texts)
        } finally {
            localEngine?.releaseEngine()
        }
    }

    private suspend fun embedTextsWith(
        provider: Provider<ProviderSetting>,
        providerSetting: ProviderSetting,
        model: Model,
        inputType: String,
        texts: List<String>,
    ): EmbedOutcome {
        val baseUrl = (providerSetting as? ProviderSetting.OpenAI)?.baseUrl.orEmpty()
        val usesInputType = baseUrl.contains("nvidia", ignoreCase = true)
        val extraBody =
            if (usesInputType) listOf(CustomBody("input_type", JsonPrimitive(inputType))) else emptyList()
        val inputs = texts

        suspend fun call(dimensions: Int?): List<List<Float>> {
            val result = provider.generateEmbedding(
                providerSetting,
                EmbeddingGenerationParams(
                    model = model,
                    input = inputs,
                    dimensions = dimensions,
                    customBody = extraBody,
                    inputType = inputType,
                ),
            )
            return result.embeddings
        }

        val raw = try {
            call(PREFERRED_DIMENSIONS)
        } catch (error: Exception) {
            Log.i(TAG, "embedding with dimensions=$PREFERRED_DIMENSIONS failed (${error.message}); retrying without")
            call(null)
        }
        val dims = raw.firstOrNull()?.size ?: 0
        require(raw.size == inputs.size && dims > 0) {
            "embedding response shape mismatch: ${raw.size} vectors for ${inputs.size} inputs, dims=$dims"
        }
        return EmbedOutcome(
            vectors = raw.map { normalize(it) },
            dimensions = dims,
            inputType = if (usesInputType) inputType else "",
        )
    }

    /** Embeds [texts] in [EMBED_BATCH] batches; every batch must agree on the dimensions. */
    private suspend fun embedAll(modelId: String, texts: List<String>): EmbedOutcome {
        Profiler.count("embed.chunks", texts.size.toLong())
        return Profiler.traceSuspend("embed", detail = "${texts.size} chunks") { embedAllInternal(modelId, texts) }
    }

    private suspend fun embedAllInternal(modelId: String, texts: List<String>): EmbedOutcome {
        // One hold for the whole loop so the engine isn't torn down between 32-chunk batches.
        val localEngine = runCatching { litertProviderFor(modelId) }.getOrNull()
        localEngine?.holdEngine()
        try {
            val vectors = ArrayList<FloatArray>(texts.size)
            var dims = 0
            var inputTypeUsed = ""
            var offset = 0
            while (offset < texts.size) {
                val batch = texts.subList(offset, minOf(offset + EMBED_BATCH, texts.size))
                val outcome = embedTexts(modelId, batch, inputType = "passage")
                if (dims == 0) {
                    dims = outcome.dimensions
                    inputTypeUsed = outcome.inputType
                } else if (outcome.dimensions != dims) {
                    error("embedding dimensions changed mid-call: $dims -> ${outcome.dimensions}")
                }
                vectors.addAll(outcome.vectors)
                offset += batch.size
                // Pace the background build: one 32-chunk batch is ~4 s of NPU time; pause in
                // between and back off a lot when the battery is already warm.
                if (offset < texts.size) delay(buildBatchPauseMs())
            }
            return EmbedOutcome(vectors, dims, inputTypeUsed)
        } finally {
            localEngine?.releaseEngine()
        }
    }

    /** The local LiteRT provider serving [modelId], when the workspace's embedding model is local. */
    private fun litertProviderFor(modelId: String): LitertLocalProvider? {
        val settings = currentSettings() ?: return null
        val uuid = runCatching { Uuid.parse(modelId) }.getOrNull() ?: return null
        val model = settings.findModelById(uuid) ?: return null
        val providerSetting = model.findProvider(settings.providers) ?: return null
        if (providerSetting !is ProviderSetting.LiteRtLocal) return null
        return WorkspaceVectorSupport.providerManager.getProviderByType(providerSetting) as? LitertLocalProvider
    }

    private fun batteryTemperatureC(): Float? = runCatching {
        val context = WorkspaceVectorSupport.appContext
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return null
        val tenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        if (tenths == Int.MIN_VALUE) null else tenths / 10f
    }.getOrNull()

    private fun buildBatchPauseMs(): Long {
        val temp = batteryTemperatureC() ?: return BATCH_PAUSE_MS
        return when {
            temp >= COOLING_TEMPERATURE_C -> COOLING_BATCH_PAUSE_MS
            temp >= HOT_TEMPERATURE_C -> HOT_BATCH_PAUSE_MS
            else -> BATCH_PAUSE_MS
        }
    }

    // ------------------------------------------------------------------ build

    /**
     * Builds or refreshes the workspace index, then swaps it in atomically. Fail-soft.
     *
     * A compatible existing index is refreshed in place: only the files whose listing entry
     * differs from the manifest (new, size or mtime changed) are re-chunked and re-embedded
     * and the deleted ones are dropped — every other chunk keeps its saved vector. Only a
     * missing or incompatible index (model, chunk params, schema) is embedded from scratch —
     * and that full build resumes from the chunk-keyed cache in `vector/<ws>.build/` when a
     * previous run was killed mid-way (see `PartialBuildMeta`).
     */
    suspend fun buildIndex(
        workspaceRepository: WorkspaceRepository,
        workspaceId: String,
        modelId: String,
        root: String = "",
    ): Boolean {
        val startedAt = System.currentTimeMillis()
        return try {
            val listed = listFiles(workspaceRepository, workspaceId, root)
            if (listed.isEmpty()) {
                Log.i(TAG, "build: no files in $workspaceId")
                return false
            }
            val previous = loadedIndex(workspaceId)
            if (previous != null && compatibleManifest(previous.manifest, modelId, root)) {
                if (updateIndexIncremental(workspaceRepository, workspaceId, modelId, previous, listed, startedAt)) {
                    return true
                }
            }
            val ordered = listed.sortedWith(compareBy<ListedFile> { filePriority(it.path) }.thenBy { it.path })
            val chunks = ArrayList<IndexedChunk>()
            val textsToEmbed = ArrayList<String>()
            val indexedFiles = ArrayList<IndexedFile>()
            for (file in ordered) {
                // Every listed file gets a manifest row, with chunkCount = 0 when it produced no
                // chunks (unreadable, binary, minified, too short). Otherwise the pre-step's
                // listing diff sees those files as "new" on every call (old == null), marks them
                // stale and requests a background update each time. No chunk caps: every text
                // file is indexed in full (operator, 2026-12-20).
                val text = runCatching { workspaceRepository.readText(workspaceId, file.path) }.getOrNull()
                if (text == null || text.isEmpty() || looksBinary(text)) {
                    indexedFiles.add(IndexedFile(file.path, file.size, file.mtimeMs, chunks.size, 0))
                    continue
                }
                val lineCount = text.count { it == '\n' } + 1
                if (text.length / lineCount > 250) { // minified
                    indexedFiles.add(IndexedFile(file.path, file.size, file.mtimeMs, chunks.size, 0))
                    continue
                }
                val fileChunks = chunkFile(text)
                val start = chunks.size
                var added = 0
                for (chunk in fileChunks) {
                    chunks.add(IndexedChunk(path = file.path, start = chunk.start, end = chunk.end, preview = chunk.preview))
                    textsToEmbed.add(file.path + "\n" + chunk.text)
                    added++
                }
                indexedFiles.add(IndexedFile(file.path, file.size, file.mtimeMs, start, added))
            }
            if (chunks.isEmpty()) {
                Log.i(TAG, "build: no chunks in $workspaceId")
                return false
            }
            // The full build caches every embedded chunk in `vector/<ws>.build/` (one record
            // per chunk: text key + vector): a kill mid-build leaves the records behind and
            // the next build hashes the chunks it just made and embeds only the ones with no
            // record yet, so it resumes where the last run stopped — even when the workspace
            // changed in between.
            val context = WorkspaceVectorSupport.appContext
            val partialDir = partialBuildDir(context, workspaceId)
            val partialVectors = File(partialDir, "vectors.part")
            val savedMeta = runCatching {
                JsonInstant.decodeFromString<PartialBuildMeta>(File(partialDir, "meta.json").readText())
            }.getOrNull()
            var meta: PartialBuildMeta
            if (savedMeta != null && savedMeta.matches(modelId)) {
                meta = savedMeta
            } else {
                partialDir.deleteRecursively()
                partialDir.mkdirs()
                partialVectors.delete()
                meta = PartialBuildMeta(modelId = modelId)
                savePartialMeta(partialDir, meta)
            }
            val keys = textsToEmbed.map { chunkKey(modelId, it) }
            val cached =
                if (meta.dimensions > 0) readPartialKeys(partialVectors, partialRecordSize(meta.dimensions))
                else emptySet()
            val missing = keys.indices.filter { keys[it] !in cached }
            Log.i(
                TAG,
                "build: ${textsToEmbed.size - missing.size}/${textsToEmbed.size} chunks cached" +
                    (if (missing.isNotEmpty()) ", embedding ${missing.size}" else "") + " ($workspaceId)",
            )
            // One hold for the whole loop so the engine isn't torn down between 32-chunk batches.
            val localEngine = litertProviderFor(modelId)
            localEngine?.holdEngine()
            try {
                var offset = 0
                while (offset < missing.size) {
                    val end = minOf(offset + EMBED_BATCH, missing.size)
                    val batchIndices = missing.subList(offset, end)
                    val outcome = embedTexts(modelId, batchIndices.map { textsToEmbed[it] }, inputType = "passage")
                    if (meta.dimensions == 0) {
                        meta = meta.copy(dimensions = outcome.dimensions, inputType = outcome.inputType)
                        savePartialMeta(partialDir, meta)
                    } else if (outcome.dimensions != meta.dimensions) {
                        error("embedding dimensions changed mid-build: ${meta.dimensions} -> ${outcome.dimensions}")
                    } else if (outcome.inputType != meta.inputType) {
                        error("embedding input type changed mid-build: ${meta.inputType} -> ${outcome.inputType}")
                    }
                    appendPartialRecords(partialVectors, batchIndices.map { keys[it] }, outcome.vectors, meta.dimensions)
                    offset = end
                    // Pace the background build: one 32-chunk batch is ~4 s of NPU time; pause in
                    // between and back off a lot when the battery is already warm.
                    if (offset < missing.size) delay(buildBatchPauseMs())
                }
            } finally {
                localEngine?.releaseEngine()
            }
            val dimensions = meta.dimensions
            require(dimensions > 0) { "no embedding dimensions recorded" }
            val flat = assemblePartialVectors(partialVectors, dimensions, keys, chunks.size)
            val manifest = VectorManifest(
                modelId = modelId,
                dimensions = dimensions,
                inputType = meta.inputType,
                rootDir = root,
                builtAt = System.currentTimeMillis(),
                files = indexedFiles,
                chunks = chunks,
            )
            saveIndex(context, workspaceId, manifest, flat)
            partialDir.deleteRecursively()
            val embeddedFiles = indexedFiles.count { it.chunkCount > 0 }
            Log.i(
                TAG,
                "build: indexed $embeddedFiles files (${indexedFiles.size - embeddedFiles} listed without chunks), " +
                    "${chunks.size} chunks, dims=$dimensions in ${System.currentTimeMillis() - startedAt} ms ($workspaceId)",
            )
            true
        } catch (error: Exception) {
            Log.w(TAG, "build failed ($workspaceId): ${error.message}")
            false
        }
    }

    // -------------------------------------------------------------- incremental

    private fun compatibleManifest(manifest: VectorManifest, modelId: String, root: String): Boolean =
        manifest.schemaVersion == SCHEMA_VERSION &&
            manifest.modelId == modelId &&
            manifest.rootDir == root &&
            manifest.chunkLines == CHUNK_LINES &&
            manifest.chunkOverlap == CHUNK_OVERLAP &&
            manifest.maxChunkChars == MAX_CHUNK_CHARS &&
            manifest.dimensions > 0

    /**
     * The background build's incremental path: re-chunks and re-embeds only the files whose
     * listing entry differs from [index]'s manifest (new, size or mtime changed), drops the
     * deleted files and reuses every other chunk's saved vector — a commit re-embeds its own
     * files instead of the whole workspace. Returns true when the manifest was saved; false
     * when the change cannot be applied here (dimensions/inputType moved) and the caller should
     * fall back to a full build.
     */
    private suspend fun updateIndexIncremental(
        workspaceRepository: WorkspaceRepository,
        workspaceId: String,
        modelId: String,
        index: LoadedIndex,
        listed: List<ListedFile>,
        startedAt: Long,
    ): Boolean {
        val manifest = index.manifest
        val dims = manifest.dimensions
        val manifestFiles = manifest.files.associateBy { it.path }
        val listedByPath = listed.associateBy { it.path }
        val changed = listedByPath.values.filter { file ->
            val old = manifestFiles[file.path]
            old == null || old.size != file.size || old.mtimeMs != file.mtimeMs
        }
        val deleted = manifestFiles.keys - listedByPath.keys
        if (changed.isEmpty() && deleted.isEmpty()) return true
        val removed = deleted + changed.map { it.path }
        val freshChunks = ArrayList<Pair<ListedFile, List<TextChunk>>>()
        val skippedFresh = ArrayList<ListedFile>()
        for (file in changed) {
            val text = runCatching { workspaceRepository.readText(workspaceId, file.path) }.getOrNull()
            if (text == null || text.isEmpty() || looksBinary(text)) {
                skippedFresh.add(file)
                continue
            }
            val lineCount = text.count { it == '\n' } + 1
            if (text.length / lineCount > 250) { // minified
                skippedFresh.add(file)
                continue
            }
            val fileChunks = chunkFile(text)
            if (fileChunks.isEmpty()) {
                skippedFresh.add(file)
                continue
            }
            freshChunks.add(file to fileChunks)
        }
        val newChunks = ArrayList<IndexedChunk>()
        val newFiles = ArrayList<IndexedFile>()
        val keptRows = ArrayList<Int>()
        for (oldFile in manifest.files) {
            if (oldFile.path in removed) continue
            val start = newChunks.size
            for (j in 0 until oldFile.chunkCount) {
                val oldIndex = oldFile.chunkStart + j
                newChunks.add(manifest.chunks[oldIndex])
                keptRows.add(oldIndex)
            }
            newFiles.add(oldFile.copy(chunkStart = start))
        }
        val texts = ArrayList<String>()
        for ((file, chunks) in freshChunks) {
            val start = newChunks.size
            for (chunk in chunks) {
                newChunks.add(IndexedChunk(file.path, chunk.start, chunk.end, chunk.preview))
                texts.add(file.path + "\n" + chunk.text)
            }
            newFiles.add(IndexedFile(file.path, file.size, file.mtimeMs, start, chunks.size))
        }
        for (file in skippedFresh) {
            newFiles.add(IndexedFile(file.path, file.size, file.mtimeMs, newChunks.size, 0))
        }
        if (newChunks.isEmpty()) return false
        val added = if (texts.isEmpty()) null else embedAll(modelId, texts)
        if (added != null) {
            if (added.dimensions != dims) return false
            if (added.inputType != manifest.inputType) return false
        }
        val flat = FloatArray(newChunks.size * dims)
        var row = 0
        for (oldIndex in keptRows) {
            System.arraycopy(index.vectors, oldIndex * dims, flat, row * dims, dims)
            row++
        }
        for (vector in added?.vectors.orEmpty()) {
            if (row >= newChunks.size) break
            System.arraycopy(vector, 0, flat, row * dims, dims)
            row++
        }
        if (row != newChunks.size) return false
        val newManifest = manifest.copy(
            files = newFiles,
            chunks = newChunks,
            builtAt = System.currentTimeMillis(),
        )
        saveIndex(WorkspaceVectorSupport.appContext, workspaceId, newManifest, flat)
        Log.i(
            TAG,
            "update: $workspaceId re-embedded ${texts.size} chunks " +
                "(${changed.size} changed, ${deleted.size} deleted, kept ${keptRows.size}) " +
                "in ${System.currentTimeMillis() - startedAt} ms",
        )
        return true
    }

    /**
     * The small-diff path of the pre-step: re-embeds the changed files (≤ [INLINE_MAX_CHUNKS] new
     * chunks) and drops the deleted ones, rewriting the index atomically. Returns null when the
     * change does not fit the inline budget (the caller falls back to a background update) or the
     * update fails.
     */
    suspend fun updateIndexFiles(
        workspaceRepository: WorkspaceRepository,
        workspaceId: String,
        modelId: String,
        index: LoadedIndex,
        changed: List<ListedFile>,
        deleted: Set<String>,
    ): LoadedIndex? {
        return try {
            val manifest = index.manifest
            if (manifest.modelId != modelId) return null
            val dims = manifest.dimensions
            val removed = deleted + changed.map { it.path }
            val freshChunks = ArrayList<Pair<ListedFile, List<TextChunk>>>()
            val skippedFresh = ArrayList<ListedFile>()
            var freshCount = 0
            for (file in changed) {
                val text = runCatching { workspaceRepository.readText(workspaceId, file.path) }.getOrNull()
                if (text == null || text.isEmpty() || looksBinary(text)) {
                    skippedFresh.add(file)
                    continue
                }
                val lineCount = text.count { it == '\n' } + 1
                if (text.length / lineCount > 250) { // minified
                    skippedFresh.add(file)
                    continue
                }
                val fileChunks = chunkFile(text)
                if (fileChunks.isEmpty()) {
                    skippedFresh.add(file)
                    continue
                }
                freshChunks.add(file to fileChunks)
                freshCount += fileChunks.size
            }
            if (freshCount > INLINE_MAX_CHUNKS) return null
            val newChunks = ArrayList<IndexedChunk>()
            val newFiles = ArrayList<IndexedFile>()
            val keptRows = ArrayList<Int>()
            for (oldFile in manifest.files) {
                if (oldFile.path in removed) continue
                val start = newChunks.size
                for (j in 0 until oldFile.chunkCount) {
                    val oldIndex = oldFile.chunkStart + j
                    newChunks.add(manifest.chunks[oldIndex])
                    keptRows.add(oldIndex)
                }
                newFiles.add(oldFile.copy(chunkStart = start))
            }
            val texts = ArrayList<String>()
            for ((file, chunks) in freshChunks) {
                val start = newChunks.size
                for (chunk in chunks) {
                    newChunks.add(IndexedChunk(file.path, chunk.start, chunk.end, chunk.preview))
                    texts.add(file.path + "\n" + chunk.text)
                }
                newFiles.add(IndexedFile(file.path, file.size, file.mtimeMs, start, chunks.size))
            }
            for (file in skippedFresh) {
                newFiles.add(IndexedFile(file.path, file.size, file.mtimeMs, newChunks.size, 0))
            }
            val added = if (texts.isEmpty()) null else embedAll(modelId, texts)
            if (added != null) {
                if (added.dimensions != dims) return null
                if (added.inputType != manifest.inputType) return null
            }
            val flat = FloatArray(newChunks.size * dims)
            var row = 0
            for (oldIndex in keptRows) {
                System.arraycopy(index.vectors, oldIndex * dims, flat, row * dims, dims)
                row++
            }
            for (vector in added?.vectors.orEmpty()) {
                System.arraycopy(vector, 0, flat, row * dims, dims)
                row++
            }
            if (row != newChunks.size) return null
            val newManifest = manifest.copy(
                files = newFiles,
                chunks = newChunks,
                builtAt = System.currentTimeMillis(),
            )
            saveIndex(WorkspaceVectorSupport.appContext, workspaceId, newManifest, flat)
            Log.i(
                TAG,
                "inline: $workspaceId kept=${keptRows.size} new=${texts.size} " +
                    "(${changed.size} changed, ${deleted.size} deleted)",
            )
            LoadedIndex(newManifest, flat)
        } catch (error: Exception) {
            Log.w(TAG, "inline update failed ($workspaceId): ${error.message}")
            null
        }
    }

    // -------------------------------------------------------------- scheduling

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val jobs = ConcurrentHashMap<String, Job>()
    private val locks = ConcurrentHashMap<String, Mutex>()

    /** Starts a background build for the workspace unless one is already running. */
    fun requestBuild(workspaceRepository: WorkspaceRepository, workspaceId: String, modelId: String, root: String = "") {
        if (jobs[workspaceId]?.isActive == true) return
        val job = scope.launch {
            val lock = locks.computeIfAbsent(workspaceId) { Mutex() }
            lock.withLock {
                buildIndex(workspaceRepository, workspaceId, modelId, root)
            }
        }
        jobs[workspaceId] = job
        job.invokeOnCompletion { jobs.remove(workspaceId, job) }
    }

    fun isBuilding(workspaceId: String): Boolean = jobs[workspaceId]?.isActive == true

    // ------------------------------------------------------- retrieval directory

    private class RootCheck(val root: String, val at: Long)

    private val rootChecks = ConcurrentHashMap<String, RootCheck>()
    private const val ROOT_CHECK_TTL_MS = 30_000L
    private const val ROOT_CHECK_TIMEOUT_MS = 10_000L

    /**
     * The cached answer of the retrieval-folder check for [normalized] while it is fresh (under
     * 30 s), else null: a check is due. The keyword pre-step folds a due check into its own
     * search shell call and reports the answer through [recordRetrievalRoot]; every other caller
     * goes through [resolveRetrievalRoot].
     */
    fun cachedRetrievalRoot(workspaceId: String, normalized: String): String? {
        val check = rootChecks["$workspaceId|$normalized"] ?: return null
        if (System.currentTimeMillis() - check.at >= ROOT_CHECK_TTL_MS) return null
        return check.root
    }

    /**
     * Records the answer of a retrieval-folder check (the folder exists -> [normalized], else "")
     * and returns the effective root; logs the same lines [resolveRetrievalRoot] logs.
     */
    fun recordRetrievalRoot(workspaceId: String, normalized: String, exists: Boolean): String {
        val root = if (exists) normalized else ""
        val previous = rootChecks.put(
            "$workspaceId|$normalized",
            RootCheck(root, System.currentTimeMillis()),
        )?.root
        if (previous != root) {
            if (exists) {
                Log.i(TAG, "retrieval dir: $normalized ($workspaceId)")
            } else {
                Log.i(TAG, "retrieval dir $normalized is gone; using /workspace ($workspaceId)")
            }
        }
        return root
    }

    /**
     * The effective retrieval root for a workspace: the configured folder inside /workspace when
     * it still exists, otherwise "" (all of /workspace — the default). A folder that was deleted
     * after it was chosen falls back silently. The check is cached for 30 s and runs as its own
     * shell call (`test -d`, span `retrieval.dir`); the keyword pre-step folds a due check into
     * its search call instead ([cachedRetrievalRoot] / [recordRetrievalRoot]).
     */
    suspend fun resolveRetrievalRoot(
        workspaceRepository: WorkspaceRepository,
        workspaceId: String,
        configured: String?,
    ): String {
        val normalized = WorkspaceRetrievalDir.normalize(configured) ?: return ""
        if (normalized.isEmpty()) return ""
        cachedRetrievalRoot(workspaceId, normalized)?.let { return it }
        val exists = runCatching {
            workspaceRepository.executeCommand(
                id = workspaceId,
                // No `--`: dash/busybox test reject it; the `./` keeps a leading dash from
                // parsing as an option.
                command = "test -d './${normalized.replace("'", "'\\''")}'",
                cwd = "",
                timeoutMillis = ROOT_CHECK_TIMEOUT_MS,
                span = "retrieval.dir",
            ).exitCode == 0
        }.getOrDefault(false)
        return recordRetrievalRoot(workspaceId, normalized, exists)
    }
}

private object WorkspaceVectorSupport : KoinComponent {
    val appContext: Context get() = get()
    val providerManager: ProviderManager get() = get()
    val settingsStore: SettingsStore get() = get()
}
