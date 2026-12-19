package me.rerere.rikkahub.data.ai.tools

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import me.rerere.common.android.Log
import me.rerere.rikkahub.data.repository.WorkspaceRepository
import java.util.concurrent.ConcurrentHashMap

/**
 * RAG pre-step (WORKSPACE-DESIGN.md, “RAG: retrieval over the workspace itself”).
 *
 * Before a workspace tool call in an opted-in workspace, keyword-search the workspace's files for
 * the latest user message plus the call's own text arguments, and return a small block of
 * `path:line: text` pointers to be prepended to that tool's result. Keyword only (ripgrep, with a
 * plain grep fallback), run through the workspace backend so it behaves the same over PRoot and
 * over SSH; the search root is the workspace's file area only (the default cwd).
 *
 * Budget and rules are the decisions recorded in WORKSPACE-DESIGN.md (2026-12-19): 6 files ranked
 * by distinct query-term hits, 3 lines per file, 200-char lines, 512 KB file cap, 3,200 chars per
 * call on a line boundary, 10,000 chars per user turn, 5 query terms (min 3 chars, plus a short
 * allowlist), stopwords dropped, a term hitting more than 30 files dropped as too broad, and a
 * per-conversation seen set that stops re-injecting the same lines (invalidated on write/edit, and
 * expiring after 10 user turns). Search calls (rg/grep/find) skip the pre-step.
 *
 * When the workspace has an embedding model (WorkspaceVector), a narrow semantic layer is blended
 * in: the query is the latest user message + the tool target (≤ 400 chars), embedded once per
 * query (LRU 48 / 15 min cache, single-flight, 1.5 s timeout), scored by dot product against the
 * index's L2-normalized chunks (floor 0.45, relative floor top1 − 0.12, top-10 candidates, 1 per
 * file), and up to 2 semantic slots fill the 6-file budget (`path:start-end [semantic]: preview`),
 * displacing only a 1-term keyword file when the score clears the floor + 0.08. Chunks dedupe as
 * line ranges; keyword lines still pass through an earlier semantic range. No provider-limit
 * handling: any embedding failure logs and that pre-step is keyword-only.
 */
internal object WorkspaceRetrieval {
    private const val TAG = "WorkspaceRetrieval"

    private const val MAX_FILES = 6
    private const val MAX_LINES_PER_FILE = 3
    private const val MAX_LINE_CHARS = 200
    private const val MAX_BLOCK_CHARS = 3_200
    private const val MAX_TURN_CHARS = 10_000
    private const val MAX_TERMS = 5
    private const val MIN_TERM_LENGTH = 3
    private const val MAX_TERM_FILES = 30
    private const val DEDUPE_TURNS = 10
    private const val SEARCH_TIMEOUT_MS = 10_000L
    private const val MAX_OUTPUT_LINES = 600

    // Semantic layer (Gemini's numbers, WORKSPACE-DESIGN.md).
    private const val MIN_SIMILARITY = 0.45f
    private const val RELATIVE_FLOOR = 0.12f
    private const val TOP_K_CHUNKS = 10
    private const val SEMANTIC_SLOTS = 3
    private const val DISPLACE_MARGIN = 0.04f
    private const val QUERY_USER_CHARS = 250
    private const val QUERY_TARGET_CHARS = 100
    private const val QUERY_MAX_CHARS = 400
    private const val QUERY_TIMEOUT_MS = 1_500L
    private const val QUERY_CACHE_MAX = 48
    private const val QUERY_CACHE_TTL_MS = 15 * 60 * 1000L
    private const val SEMANTIC_TURN_RESERVE = 300
    private const val SEMANTIC_LINE_CHARS = 250
    private const val LISTING_TTL_MS = 20_000L
    private const val INLINE_MAX_FILES = 3
    private const val SAME_FILE_KEEP_FAR = 40

    /** Short high-signal terms allowed below [MIN_TERM_LENGTH] (also in WORKSPACE-DESIGN.md). */
    private val SHORT_TERMS = setOf("id", "ip", "db", "fs", "io", "os", "pr", "rg", "sh", "ts", "ui", "vm")

    private val STOPWORDS = setOf(
        "the", "and", "for", "with", "this", "that", "from", "how", "what", "why", "when", "where",
        "who", "which", "into", "about", "are", "was", "were", "has", "have", "had", "not", "but",
        "you", "your", "our", "its", "can", "could", "should", "would", "will", "just", "please",
        "help", "make", "fix", "add", "update", "check", "file", "files", "line", "lines", "true",
        "false", "null", "return", "import", "const", "function", "class", "code", "run", "use",
        "using", "need", "want", "show", "them", "they", "their", "there", "here", "then", "than",
        "all", "any", "each", "some", "more", "most", "out", "see", "look", "read", "write", "edit",
        "done", "does", "did", "been", "being", "one", "two", "get", "got", "let", "set", "new",
        "old", "now", "also", "only", "like", "keep", "same", "way", "thing", "things", "work",
    )

    private val TERM = Regex("^[a-z0-9_]+$")
    private val NON_WORD = Regex("[^A-Za-z0-9_]+")
    private val CAMEL_BOUNDARY = Regex("(?<=[a-z0-9])(?=[A-Z])")
    private val SEARCH_COMMAND = Regex("(^|[\\s|;&(])(rg|grep|egrep|fgrep|find|ag|ack)(\\s|$)")

    private class Seen(val turn: Int, val lines: MutableSet<Int>)

    private class SeenRange(val start: Int, val end: Int, val turn: Int)

    private class ConvState {
        var seed: String = ""
        var turn: Int = 0
        var turnChars: Int = 0
        val seen: MutableMap<String, Seen> = HashMap()
        val semanticSeen: MutableMap<String, MutableList<SeenRange>> = HashMap()
        var lastSemanticKey: String = ""
        var lastSemanticEmpty: Boolean = false
    }

    private val states = ConcurrentHashMap<String, ConvState>()

    private val queryCache = object : LinkedHashMap<String, Pair<FloatArray, Long>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Pair<FloatArray, Long>>?): Boolean =
            size > QUERY_CACHE_MAX
    }
    private val inFlight = ConcurrentHashMap<String, CompletableDeferred<FloatArray?>>()

    private class CachedListing(val files: List<WorkspaceVector.ListedFile>, val at: Long)
    private val listingCache = ConcurrentHashMap<String, CachedListing>()

    private class Match(val path: String, val line: Int, val text: String)

    private class SemanticHit(val path: String, val start: Int, val end: Int, val preview: String, val score: Float)

    private class SemanticResult(val hits: List<SemanticHit>, val stats: String)

    private class QueryEmbedding(val vector: FloatArray?, val cacheHit: Boolean, val waited: Boolean)

    /**
     * Runs the pre-step for one workspace tool call and returns the block to prepend, or null when
     * there is nothing new to inject (no terms, no hits, all seen, or the turn budget is spent).
     */
    suspend fun retrieve(
        conversationId: String?,
        workspaceId: String,
        workspaceRepository: WorkspaceRepository,
        toolName: String,
        args: JsonObject,
        latestUserMessage: String?,
        embeddingModelId: String?,
    ): String? {
        val argText = when (toolName) {
            "workspace_shell" -> args.stringValue("command").orEmpty()
            else -> args.stringValue("path").orEmpty()
        }
        if (toolName == "workspace_shell" && SEARCH_COMMAND.containsMatchIn(argText)) {
            Log.i(TAG, "skip: the shell command is already a search ($workspaceId)")
            return null
        }
        val terms = buildTerms(argText, latestUserMessage)
        if (terms.isEmpty() && embeddingModelId == null) {
            Log.i(TAG, "skip: no query terms ($workspaceId)")
            return null
        }

        val state = states.computeIfAbsent(conversationId ?: workspaceId) { ConvState() }
        val budgetLeft = synchronized(state) {
            val seed = latestUserMessage.orEmpty().trim()
            if (seed != state.seed) {
                state.seed = seed
                state.turn += 1
                state.turnChars = 0
                state.lastSemanticKey = ""
                state.lastSemanticEmpty = false
                val oldest = state.turn - DEDUPE_TURNS
                state.seen.entries.removeIf { it.value.turn < oldest }
                state.semanticSeen.entries.forEach { (_, list) -> list.removeIf { it.turn < oldest } }
                state.semanticSeen.entries.removeIf { it.value.isEmpty() }
            }
            MAX_TURN_CHARS - state.turnChars
        }
        if (budgetLeft <= 0) {
            Log.i(TAG, "skip: turn budget spent, terms=${terms.joinToString(",")} ($workspaceId)")
            return null
        }

        val matches: List<Match> = if (terms.isEmpty()) {
            emptyList()
        } else {
            val result = workspaceRepository.executeCommand(
                id = workspaceId,
                command = searchScript(terms),
                cwd = "",
                timeoutMillis = SEARCH_TIMEOUT_MS,
            )
            result.stdout.lineSequence()
                .mapNotNull(::parseMatch)
                .filterNot { excluded(it.path) }
                .toList()
        }

        val semantic: SemanticResult? = if (embeddingModelId != null && budgetLeft > SEMANTIC_TURN_RESERVE) {
            runCatching {
                semanticHits(state, workspaceId, workspaceRepository, embeddingModelId, latestUserMessage, argText)
            }.onFailure { error ->
                Log.i(TAG, "semantic: skipped (${error.message}) ($workspaceId)")
            }.getOrNull()
        } else {
            null
        }
        val semHits = semantic?.hits.orEmpty()

        return synchronized(state) {
            val cap = minOf(MAX_BLOCK_CHARS, MAX_TURN_CHARS - state.turnChars)
            val queryLabel = terms.joinToString(" ").ifEmpty { latestUserMessage.orEmpty().trim().take(60) }

            // ---- keyword candidates: up to MAX_FILES files ranked by distinct term hits, up to
            // MAX_LINES_PER_FILE unseen lines each (dedupe at injection time only).
            val kwCandidates = ArrayList<Match>()
            val kwFileMeta = ArrayList<Pair<String, Int>>() // path -> distinct term hits
            val kwLinesByPath = HashMap<String, List<Int>>()
            if (matches.isNotEmpty() && terms.isNotEmpty()) {
                val byFile = LinkedHashMap<String, MutableList<Match>>()
                for (match in matches) byFile.getOrPut(match.path) { ArrayList() }.add(match)
                val distinctHits = { lines: List<Match> ->
                    terms.count { term -> lines.any { it.text.lowercase().contains(term) } }
                }
                val ranked = byFile.entries.sortedWith(
                    compareByDescending<Map.Entry<String, MutableList<Match>>> { entry -> distinctHits(entry.value) }
                        .thenBy { entry -> entry.value.minOfOrNull { it.line } ?: 0 }
                        .thenBy { entry -> entry.key }
                )
                for ((path, lines) in ranked) {
                    if (kwFileMeta.size >= MAX_FILES) break
                    val seenLines = state.seen[path]?.lines
                    var taken = 0
                    for (match in lines.sortedBy { it.line }) {
                        if (taken >= MAX_LINES_PER_FILE) break
                        if (seenLines?.contains(match.line) == true) continue
                        kwCandidates.add(match)
                        taken++
                    }
                    if (taken > 0) {
                        kwFileMeta.add(path to distinctHits(lines))
                        kwLinesByPath[path] = lines.map { it.line }
                    }
                }
            }

            // ---- semantic blend into the 6 file slots: up to 2 hits, not in a keyword file (or in
            // a keyword file only when > 40 lines away from its keyword lines); a full set
            // displaces only a 1-term keyword file when the score clears floor + 0.08.
            val chosenSem = ArrayList<SemanticHit>()
            val slotFiles = kwFileMeta.toMutableList()
            val semStats = StringBuilder(semantic?.stats.orEmpty())
            var displaced = 0
            var dedupedSemantic = 0
            for (hit in semHits) {
                if (chosenSem.size >= SEMANTIC_SLOTS) break
                if (semanticRangeSeen(state, hit.path, hit.start, hit.end)) {
                    dedupedSemantic++
                    continue
                }
                val inKeywordFile = slotFiles.any { it.first == hit.path }
                if (inKeywordFile) {
                    val kwLines = kwLinesByPath[hit.path].orEmpty()
                    if (kwLines.isNotEmpty() &&
                        kwLines.minOf { line -> distanceToRange(line, hit.start, hit.end) } <= SAME_FILE_KEEP_FAR
                    ) {
                        continue
                    }
                } else if (slotFiles.size >= MAX_FILES) {
                    if (hit.score < MIN_SIMILARITY + DISPLACE_MARGIN) continue
                    val victimIndex = slotFiles.indexOfLast { it.second == 1 }
                    if (victimIndex < 0) continue
                    val victimPath = slotFiles.removeAt(victimIndex).first
                    kwCandidates.removeAll { it.path == victimPath }
                    displaced++
                }
                chosenSem.add(hit)
                if (!inKeywordFile) slotFiles.add(hit.path to 0)
            }

            val semLines = chosenSem.map(::semanticLine)
            val semReserve = semLines.sumOf { it.length + 1 }
            val kwCap = cap - semReserve
            val headerPrefix = "[workspace retrieval: "
            val headerReserve = headerPrefix.length + 3 + " matches for \"$queryLabel\"]".length + 1

            val picked = ArrayList<Match>()
            var used = 0
            for (match in kwCandidates) {
                val line = lineText(match)
                val left = kwCandidates.size - picked.size - 1
                val tail = if (left > 0) "\n[+$left more; use rg/read_file]" else ""
                val projected = headerReserve + used + line.length + 1 + tail.length
                if (projected > kwCap) break
                picked.add(match)
                used += line.length + 1
            }

            // Semantic lines fit last; drop them from the end if the block still overruns the cap.
            var semIncluded = semLines.size
            var block: String
            do {
                val clipped = kwCandidates.size - picked.size
                val total = picked.size + semIncluded
                block = buildString {
                    append(headerPrefix).append(total).append(" matches for \"").append(queryLabel).append("\"]")
                    for (match in picked) append('\n').append(lineText(match))
                    if (clipped > 0) append("\n[+").append(clipped).append(" more; use rg/read_file]")
                    for (i in 0 until semIncluded) append('\n').append(semLines[i])
                }
                if (block.length <= cap) break
                if (semIncluded > 0) semIncluded-- else break
            } while (true)
            if (picked.isEmpty() && semIncluded == 0) {
                Log.i(TAG, "no new hits for \"$queryLabel\"$semStats ($workspaceId)")
                return@synchronized null
            }

            state.turnChars += block.length
            for (match in picked) {
                val entry = state.seen[match.path]
                if (entry == null) {
                    state.seen[match.path] = Seen(state.turn, mutableSetOf(match.line))
                } else {
                    entry.lines.add(match.line)
                    if (entry.turn < state.turn) state.seen[match.path] = Seen(state.turn, entry.lines)
                }
            }
            for (i in 0 until semIncluded) {
                val hit = chosenSem[i]
                state.semanticSeen.getOrPut(hit.path) { ArrayList() }
                    .add(SeenRange(hit.start, hit.end, state.turn))
            }
            if (dedupedSemantic > 0) semStats.append(" deduped=$dedupedSemantic")
            if (displaced > 0) semStats.append(" displaced=$displaced")
            Log.i(
                TAG,
                "inject: kw=${picked.size} sem=$semIncluded/${semHits.size} files=${slotFiles.size} " +
                    "chars=${block.length} (turn ${state.turnChars}/$MAX_TURN_CHARS)$semStats for \"$queryLabel\" ($workspaceId)"
            )
            block
        }
    }

    // ------------------------------------------------------- semantic retrieval

    private fun semanticQueryText(userMessage: String?, argText: String): String {
        val user = userMessage.orEmpty().trim().take(QUERY_USER_CHARS)
        val target = argText.trim().take(QUERY_TARGET_CHARS)
        return listOf(user, target).filter { it.isNotBlank() }.joinToString("\n").take(QUERY_MAX_CHARS)
    }

    private suspend fun cachedListing(
        workspaceRepository: WorkspaceRepository,
        workspaceId: String,
    ): List<WorkspaceVector.ListedFile>? {
        val now = System.currentTimeMillis()
        listingCache[workspaceId]?.let { cached ->
            if (now - cached.at < LISTING_TTL_MS) return cached.files
        }
        val files = runCatching { WorkspaceVector.listFiles(workspaceRepository, workspaceId) }.getOrNull() ?: return null
        listingCache[workspaceId] = CachedListing(files, now)
        return files
    }

    private suspend fun semanticHits(
        state: ConvState,
        workspaceId: String,
        workspaceRepository: WorkspaceRepository,
        modelId: String,
        latestUserMessage: String?,
        argText: String,
    ): SemanticResult? {
        val queryText = semanticQueryText(latestUserMessage, argText)
        if (queryText.isBlank()) return null
        val queryKey = "$modelId|$queryText"
        val skipSame = synchronized(state) { state.lastSemanticKey == queryKey && state.lastSemanticEmpty }
        if (skipSame) {
            Log.i(TAG, "semantic: same query already had no fresh hits this turn ($workspaceId)")
            return null
        }
        val stats = StringBuilder()
        var index = WorkspaceVector.loadedIndex(workspaceId)
        var stale: Set<String> = emptySet()
        val initial = index
        if (initial != null) {
            val manifest = initial.manifest
            val compatible = manifest.schemaVersion == WorkspaceVector.SCHEMA_VERSION &&
                manifest.modelId == modelId &&
                manifest.chunkLines == WorkspaceVector.CHUNK_LINES &&
                manifest.chunkOverlap == WorkspaceVector.CHUNK_OVERLAP &&
                manifest.maxChunkChars == WorkspaceVector.MAX_CHUNK_CHARS
            if (!compatible) {
                stats.append(" index=incompatible")
                WorkspaceVector.requestBuild(workspaceRepository, workspaceId, modelId)
                index = null
            }
        } else {
            stats.append(" index=missing")
            WorkspaceVector.requestBuild(workspaceRepository, workspaceId, modelId)
        }
        val currentIndex = index
        if (currentIndex != null) {
            val listing = cachedListing(workspaceRepository, workspaceId)
            if (listing != null) {
                val manifestFiles = currentIndex.manifest.files.associateBy { it.path }
                val listedByPath = listing.associateBy { it.path }
                val changed = listedByPath.values.filter { file ->
                    val old = manifestFiles[file.path]
                    old == null || old.size != file.size || old.mtimeMs != file.mtimeMs
                }
                val deleted = manifestFiles.keys - listedByPath.keys
                if (changed.isNotEmpty() || deleted.isNotEmpty()) {
                    val updated = if (changed.size + deleted.size <= INLINE_MAX_FILES) {
                        WorkspaceVector.updateIndexFiles(
                            workspaceRepository = workspaceRepository,
                            workspaceId = workspaceId,
                            modelId = modelId,
                            index = currentIndex,
                            changed = changed,
                            deleted = deleted,
                        )
                    } else {
                        null
                    }
                    if (updated != null) {
                        index = updated
                        stats.append(" inline=${changed.size + deleted.size}")
                    } else {
                        stale = (changed.map { it.path } + deleted).toSet()
                        WorkspaceVector.requestBuild(workspaceRepository, workspaceId, modelId)
                        stats.append(" stale=${stale.size}")
                    }
                    // The listing changed, so the cached one is no longer valid.
                    listingCache.remove(workspaceId)
                }
            }
        }
        val loaded = index
        if (loaded == null) {
            synchronized(state) {
                state.lastSemanticKey = queryKey
                state.lastSemanticEmpty = true
            }
            return SemanticResult(emptyList(), stats.insert(0, "semantic:").toString())
        }

        val embedding = embedQuery(modelId, queryText, workspaceId)
        if (embedding.cacheHit) stats.append(" cache_hit")
        if (embedding.waited) stats.append(" singleflight_hit")
        val queryVector = embedding.vector
        if (queryVector == null) {
            stats.append(" timeout_fallback")
            return SemanticResult(emptyList(), "semantic:$stats")
        }
        val manifest = loaded.manifest
        val dims = manifest.dimensions
        if (queryVector.size != dims) {
            stats.append(" dim_mismatch=${queryVector.size}!=$dims")
            return SemanticResult(emptyList(), "semantic:$stats")
        }

        val chunks = manifest.chunks
        val vectors = loaded.vectors
        val scored = ArrayList<Pair<Int, Float>>()
        for (i in chunks.indices) {
            if (chunks[i].path in stale) continue
            val score = dot(queryVector, vectors, i * dims, dims)
            if (score >= MIN_SIMILARITY) scored.add(i to score)
        }
        if (scored.isEmpty()) {
            stats.append(" below_threshold=${chunks.size}")
            synchronized(state) {
                state.lastSemanticKey = queryKey
                state.lastSemanticEmpty = true
            }
            return SemanticResult(emptyList(), "semantic:$stats")
        }
        scored.sortByDescending { it.second }
        val top1 = scored.first().second
        val floor = maxOf(MIN_SIMILARITY, top1 - RELATIVE_FLOOR)
        val filtered = scored.filter { it.second >= floor }

        // Top-K candidates: one chunk per file, allowing a second only when the pool is sparse.
        val pickedPairs = ArrayList<Pair<Int, Float>>()
        val perFile = HashMap<String, Int>()
        for (pair in filtered) {
            if (pickedPairs.size >= TOP_K_CHUNKS) break
            val path = chunks[pair.first].path
            if ((perFile[path] ?: 0) >= 1) continue
            perFile[path] = (perFile[path] ?: 0) + 1
            pickedPairs.add(pair)
        }
        if (pickedPairs.size < 3) {
            for (pair in filtered) {
                if (pickedPairs.size >= TOP_K_CHUNKS) break
                if (pickedPairs.any { it.first == pair.first }) continue
                val path = chunks[pair.first].path
                if ((perFile[path] ?: 0) >= 2) continue
                perFile[path] = (perFile[path] ?: 0) + 1
                pickedPairs.add(pair)
            }
        }
        val hits = pickedPairs.map { (idx, score) ->
            val chunk = chunks[idx]
            SemanticHit(chunk.path, chunk.start, chunk.end, chunk.preview, score)
        }
        val sims = buildString {
            append(" sims=")
            append(listOf(0, 2, 5).joinToString(",") { pos ->
                val value = pickedPairs.getOrNull(pos)?.second
                if (value == null) "-" else "%.2f".format(value)
            })
        }
        stats.append(" threshold_ok=${filtered.size}")
        stats.append(sims)
        synchronized(state) {
            state.lastSemanticKey = queryKey
            state.lastSemanticEmpty = pickedPairs.isEmpty()
        }
        return SemanticResult(hits, "semantic:$stats")
    }

    private suspend fun embedQuery(modelId: String, text: String, workspaceId: String): QueryEmbedding {
        val key = "$modelId|$text"
        val now = System.currentTimeMillis()
        synchronized(queryCache) {
            val cached = queryCache[key]
            if (cached != null) {
                if (now - cached.second < QUERY_CACHE_TTL_MS) return QueryEmbedding(cached.first, cacheHit = true, waited = false)
                queryCache.remove(key)
            }
        }
        val mine = CompletableDeferred<FloatArray?>()
        val existing = inFlight.putIfAbsent(key, mine)
        if (existing != null) {
            val vector = withTimeoutOrNull(QUERY_TIMEOUT_MS + 500L) { existing.await() }
            return QueryEmbedding(vector, cacheHit = false, waited = true)
        }
        var vector: FloatArray? = null
        try {
            vector = withTimeoutOrNull(QUERY_TIMEOUT_MS) {
                WorkspaceVector.embedTexts(modelId, listOf(text), inputType = "query").vectors.firstOrNull()
            }
        } catch (error: CancellationException) {
            mine.complete(null)
            inFlight.remove(key, mine)
            throw error
        } catch (error: Exception) {
            Log.i(TAG, "semantic: query embedding failed: ${error.message} ($workspaceId)")
        }
        val storedVector = vector
        if (storedVector != null) {
            synchronized(queryCache) { queryCache[key] = storedVector to System.currentTimeMillis() }
        }
        mine.complete(vector)
        inFlight.remove(key, mine)
        return QueryEmbedding(vector, cacheHit = false, waited = false)
    }

    private fun dot(query: FloatArray, vectors: FloatArray, offset: Int, dims: Int): Float {
        var sum = 0f
        for (i in 0 until dims) sum += query[i] * vectors[offset + i]
        return sum
    }

    private fun semanticRangeSeen(state: ConvState, path: String, start: Int, end: Int): Boolean {
        val ranges = state.semanticSeen[path] ?: return false
        val length = end - start + 1
        return ranges.any { seen ->
            val seenLength = seen.end - seen.start + 1
            val overlapStart = maxOf(start, seen.start)
            val overlapEnd = minOf(end, seen.end)
            val overlap = if (overlapEnd >= overlapStart) overlapEnd - overlapStart + 1 else 0
            overlap > 0 && overlap * 2 >= minOf(length, seenLength)
        }
    }

    private fun distanceToRange(line: Int, start: Int, end: Int): Int = when {
        line < start -> start - line
        line > end -> line - end
        else -> 0
    }

    private fun semanticLine(hit: SemanticHit): String {
        val range = if (hit.start == hit.end) "${hit.start}" else "${hit.start}-${hit.end}"
        return "${hit.path}:$range [semantic]: ${hit.preview}".take(SEMANTIC_LINE_CHARS)
    }

    // ------------------------------------------------------------ keyword helpers

    /** Drops the dedupe entries for [relativePath] (a write/edit just changed that file's lines). */
    fun invalidateFile(conversationId: String?, workspaceId: String, relativePath: String) {
        val state = states[conversationId ?: workspaceId] ?: return
        val normalized = relativePath.trim().trimStart('/')
        synchronized(state) {
            val matches: (String) -> Boolean = { key ->
                key == normalized || key.endsWith("/$normalized") || normalized.endsWith("/$key")
            }
            state.seen.keys.removeIf { matches(it) }
            state.semanticSeen.keys.removeIf { matches(it) }
        }
    }

    /** Terms for the query: code-shaped tokens from the call's arguments first, then the user's words. */
    internal fun buildTerms(argText: String, userMessage: String?): List<String> {
        val terms = LinkedHashSet<String>()
        tokenizeInto(argText, terms)
        if (userMessage != null) tokenizeInto(userMessage, terms)
        return terms.take(MAX_TERMS)
    }

    private fun tokenizeInto(text: String, out: MutableSet<String>) {
        if (text.isBlank()) return
        for (raw in text.split(NON_WORD)) {
            if (raw.isEmpty()) continue
            addTerm(raw, out)
            val parts = raw.split(CAMEL_BOUNDARY)
            if (parts.size > 1) parts.forEach { addTerm(it, out) }
        }
    }

    private fun addTerm(raw: String, out: MutableSet<String>) {
        val term = raw.lowercase()
        if (term.length < MIN_TERM_LENGTH && term !in SHORT_TERMS) return
        if (term in STOPWORDS) return
        if (!TERM.matches(term)) return
        out.add(term)
    }

    /**
     * POSIX sh: prefer ripgrep (per-term file count for the DF guard, then the search with the kept
     * terms), else plain grep. Terms are `[a-z0-9_]+` only, so single quotes are safe. Both branches
     * run from the default cwd — the workspace's file area — and cap output lines.
     */
    private fun searchScript(terms: List<String>): String {
        val loopTerms = terms.joinToString(" ") { "'$it'" }
        val grepTerms = terms.joinToString(" ") { "-e '$it'" }
        val globs = "-g '!.git' -g '!node_modules' -g '!*.lock' -g '!.ssh' -g '!.env*'"
        return listOf(
            "if command -v rg >/dev/null 2>&1; then",
            "set --",
            "for t in $loopTerms; do",
            "n=\$(rg -l -S -F --max-filesize 512K --max-depth 6 $globs -e \"\$t\" . 2>/dev/null | wc -l)",
            "[ \"\$n\" -le $MAX_TERM_FILES ] && set -- \"\$@\" -e \"\$t\"",
            "done",
            "[ \$# -eq 0 ] && exit 0",
            "rg -n -H --no-heading -S -F -m $MAX_LINES_PER_FILE -M $MAX_LINE_CHARS --max-columns-preview --max-filesize 512K --max-depth 6 -j 2 $globs \"\$@\" . 2>/dev/null | head -n $MAX_OUTPUT_LINES",
            "else",
            "grep -rIn -m $MAX_LINES_PER_FILE -F $grepTerms . 2>/dev/null | head -n $MAX_OUTPUT_LINES",
            "fi",
        ).joinToString("\n")
    }

    private fun parseMatch(raw: String): Match? {
        val line = raw.trimEnd('\r')
        val first = line.indexOf(':')
        if (first <= 0) return null
        val second = line.indexOf(':', first + 1)
        if (second <= first + 1) return null
        val path = line.substring(0, first).removePrefix("./")
        val lineNo = line.substring(first + 1, second).toIntOrNull() ?: return null
        val text = line.substring(second + 1).trim().take(MAX_LINE_CHARS)
        if (path.isEmpty() || text.isEmpty()) return null
        return Match(path, lineNo, text)
    }

    private fun excluded(path: String): Boolean {
        val segments = path.lowercase().split('/')
        if (".git" in segments || "node_modules" in segments || ".ssh" in segments) return true
        val name = segments.lastOrNull().orEmpty()
        return name.startsWith(".env") || name.endsWith(".lock")
    }

    private fun lineText(match: Match): String = "${match.path}:${match.line}: ${match.text}"

    private fun JsonObject.stringValue(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull
}
