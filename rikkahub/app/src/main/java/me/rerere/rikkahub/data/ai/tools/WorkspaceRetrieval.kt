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
 * When the workspace has an embedding model (WorkspaceVector), a semantic lane runs beside the
 * keyword one: the query is the user message alone (the tool target joins only when the message
 * is under 25 chars, so the per-turn embedding cache hits), embedded once per query (LRU 48 /
 * 15 min cache, single-flight, 1.5 s timeout), scored by dot product against the index's
 * L2-normalized chunks (floor 0.45, relative floor top1 − 0.12, top-25 candidates, one chunk per
 * file; the file a read_file call is about to return is excluded from both lanes). The two lanes
 * are fused at file level with weighted reciprocal rank fusion (k = 12) over a 25-file keyword
 * pool and the semantic pool; quotas keep
 * at least one semantic file when the lane returned hits, at least two keyword files when the
 * pool has two, and at most 3 semantic-only files. A file in both lanes is rendered once —
 * keyword lines first, its `path:start-end [semantic]: preview` line only when that range is
 * more than 40 lines from every keyword line. Lines are packed round-robin across the selected
 * files (first line of each, then second, ...). Chunks dedupe as line ranges; keyword lines
 * still pass through an earlier semantic range. No provider-limit handling: any embedding
 * failure logs and that pre-step is keyword-only.
 *
 * Confidence gate (CRAG-style, V2-BACKLOG item 12 #1): the semantic lane's adaptive floor is the
 * noise baseline. When that baseline rejected every chunk — the lane ran and
 * bg + NOISE_GAP kept even the best score below itself — the only story retrieval can tell is
 * the keyword lane's; when that story is weak too (its strongest fresh file does not clear
 * KEYWORD_CONFIDENT_SCORE on the same 0.5-3.0 weight scale the ranking uses), the block is one
 * line — no confident match, fall back to `workspace_shell rg` — instead of weak snippets or
 * silence, so the model searches instead of guessing. Workspaces without an embedding model keep
 * the previous behaviour: the baseline is a semantic-lane artifact, so there is nothing to gate
 * against.
 */
internal object WorkspaceRetrieval {
    private const val TAG = "WorkspaceRetrieval"

    private const val MAX_FILES = 6
    private const val MAX_LINES_PER_FILE = 3
    private const val MAX_MATCHES_PER_FILE = 12
    private const val MAX_LINE_CHARS = 200
    private const val MAX_BLOCK_CHARS = 3_200
    private const val MAX_TURN_CHARS = 10_000
    private const val MAX_TERMS = 5
    private const val MIN_TERM_LENGTH = 3
    private const val MAX_TERM_FILES = 30
    private const val DEDUPE_TURNS = 10
    private const val SEARCH_TIMEOUT_MS = 10_000L
    private const val MAX_OUTPUT_LINES = 600
    // First output line of a folded retrieval-folder check (searchScript's rootCheck): the folder
    // exists and the search ran from it. Anything else means the fallback to /workspace.
    private const val ROOT_FOUND_LINE = "#ROOT ok"

    // Semantic layer (Gemini's numbers, WORKSPACE-DESIGN.md).
    private const val MIN_SIMILARITY = 0.40f
    private const val RELATIVE_FLOOR = 0.10f
    private const val NOISE_GAP = 0.08f
    private const val BASELINE_RANK = 49 // 0-based: the 50th-highest chunk score is the noise baseline
    private const val TOP_K_CHUNKS = 25
    // File-level fusion of the two lanes (Claude/Gemini/DeepSeek answers recorded in
    // WORKSPACE-DESIGN.md): weighted reciprocal rank fusion with a small k (the pools are
    // shallow), keyword/semantic pools deep enough for ranks to mean something, quotas that
    // keep both lanes in the 6-file block, and at most 3 semantic-only files.
    private const val RRF_K = 12
    private const val KEYWORD_POOL = 25
    // CRAG confidence gate: the keyword lane's bar on the same 0.5-3.0 IDF-weight scale the file
    // ranking uses. A rare-term hit (df <= 3 -> 3.0) clears it alone; a moderate term (1.8) needs
    // a path/filename or declaration/config-key hit beside it; common-term-only matches
    // (0.5-1.0) do not.
    private const val KEYWORD_CONFIDENT_SCORE = 2.0
    private const val MAX_SEMANTIC_ONLY = 3
    private const val QUERY_USER_CHARS = 250
    private const val QUERY_TARGET_CHARS = 100
    private const val QUERY_TARGET_JOIN_MIN_USER_CHARS = 25
    private const val QUERY_MAX_CHARS = 400
    private const val QUERY_TIMEOUT_MS = 1_500L
    private const val QUERY_CACHE_MAX = 48
    private const val QUERY_CACHE_TTL_MS = 15 * 60 * 1000L
    private const val SEMANTIC_TURN_RESERVE = 300
    private const val SEMANTIC_LINE_CHARS = 250
    private const val LISTING_TTL_MS = 20_000L
    private const val INLINE_MAX_FILES = 3
    private const val SAME_FILE_KEEP_FAR = 40
    private const val FOLLOW_WINDOW_CALLS = 3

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
    private val DECLARATION_LINE = Regex(
        "^\\s*(?:pub\\s+)?(?:fun|def|class|interface|object|struct|enum|const|val|var|type|function|export|module|trait|impl|fn)\\b"
    )
    private val CONFIG_KEY_LINE = Regex("^\\s*[\"']?[A-Za-z0-9_.-]+[\"']?\\s*[:=](?!=)")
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
        /** Count of workspace tool calls seen through [observeToolCall], for follow-through logging. */
        var toolCalls: Int = 0
        /** Pointers injected recently, checked against the next few tool calls' target paths. */
        val injectedPointers: MutableList<InjectedPointer> = ArrayList()
    }

    private class InjectedPointer(val path: String, val lane: String, val score: Float, val call: Int)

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

    /** One rendered block line and its provenance, for the seen-lines/ranges bookkeeping. */
    private class BlockLine(val text: String, val kw: Match?, val sem: SemanticHit?)

    private class SemanticResult(
        val hits: List<SemanticHit>,
        val stats: String,
        /** The noise baseline rejected every chunk of this query (bg + NOISE_GAP above the best). */
        val noiseGateFired: Boolean = false,
    )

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
        excludePath: String? = null,
        retrievalDir: String? = null,
    ): String? {
        val argText = when (toolName) {
            "workspace_shell" -> args.stringValue("command").orEmpty()
            else -> args.stringValue("path").orEmpty()
        }
        // The file a read_file call is about to return is never worth pointing at again.
        val exclude = excludePath?.trim()?.trimStart('/')?.takeIf { it.isNotBlank() }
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

        val termDf = HashMap<String, Int>()
        // The folder the workspace chose to embed/search ("" = all of /workspace; a folder that
        // has since been deleted falls back to /workspace). The folder check is cached for 30 s;
        // when it is due and a keyword search runs, the check rides along in the search's own
        // shell call (one wrapper round trip instead of two).
        val normalizedDir = WorkspaceRetrievalDir.normalize(retrievalDir).orEmpty()
        var root = ""
        var foldedCheck = false
        if (normalizedDir.isNotEmpty()) {
            val cached = WorkspaceVector.cachedRetrievalRoot(workspaceId, normalizedDir)
            if (cached != null || terms.isEmpty()) {
                root = cached
                    ?: WorkspaceVector.resolveRetrievalRoot(workspaceRepository, workspaceId, normalizedDir)
            } else {
                foldedCheck = true
            }
        }
        // This call is about to use the index / engine: keep them warm for the turn.
        WorkspaceVector.touchTurnHold(workspaceId)
        val matches: List<Match> = if (terms.isEmpty()) {
            emptyList()
        } else {
            val result = workspaceRepository.executeCommand(
                id = workspaceId,
                command = searchScript(terms, rootCheck = if (foldedCheck) normalizedDir else null),
                cwd = root,
                timeoutMillis = SEARCH_TIMEOUT_MS,
                span = "retrieval.shell",
            )
            var lines = result.stdout.lines()
            if (foldedCheck) {
                // The folded folder check is the first output line ("#ROOT ok" when the folder
                // exists, "#ROOT -" when it is gone and the search ran from the workspace root).
                root = WorkspaceVector.recordRetrievalRoot(
                    workspaceId,
                    normalizedDir,
                    exists = lines.firstOrNull() == ROOT_FOUND_LINE,
                )
                lines = lines.drop(1)
            }
            val rootPrefix = if (root.isEmpty()) "" else "$root/"
            val sentinel = lines.indexOfFirst { it == "\u0001" }
            if (sentinel > 0) {
                for (line in lines.subList(0, sentinel)) {
                    val parts = line.split(' ')
                    if (parts.size >= 3) parts[2].toIntOrNull()?.let { termDf[parts[1]] = it }
                }
            }
            val matchLines = if (sentinel >= 0) lines.subList(sentinel + 1, lines.size) else lines
            matchLines
                .asSequence()
                .mapNotNull(::parseMatch)
                .map { match -> if (rootPrefix.isEmpty()) match else Match(rootPrefix + match.path, match.line, match.text) }
                .filterNot { excluded(it.path) }
                .filterNot { exclude != null && it.path == exclude }
                .toList()
        }

        val semantic: SemanticResult? = if (embeddingModelId != null && budgetLeft > SEMANTIC_TURN_RESERVE) {
            runCatching {
                semanticHits(state, workspaceId, workspaceRepository, embeddingModelId, latestUserMessage, argText, exclude, root)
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

            // ---- keyword pool: every matched file ranked by distinct term hits (ties: first
            // line, then path), up to MAX_LINES_PER_FILE unseen lines each; the top
            // KEYWORD_POOL files keep their rank for the fusion below.
            val kwPicked = LinkedHashMap<String, List<Match>>()
            // Strongest fresh-file score on the keyword lane — the confidence gate's keyword half.
            var kwBestScore = 0.0
            if (matches.isNotEmpty() && terms.isNotEmpty()) {
                val byFile = LinkedHashMap<String, MutableList<Match>>()
                for (match in matches) byFile.getOrPut(match.path) { ArrayList() }.add(match)
                // IDF-weighted file score: rare terms weigh more (df from the #DF header), a
                // path/filename hit adds 1.0, a declaration or config-key line adds 0.5.
                val fileScore = { path: String, lines: List<Match> ->
                    keywordFileScore(terms, termDf, path, lines.map { it.text })
                }
                val ranked = byFile.entries.sortedWith(
                    compareByDescending<Map.Entry<String, MutableList<Match>>> { entry -> fileScore(entry.key, entry.value) }
                        .thenBy { entry -> entry.value.minOfOrNull { it.line } ?: 0 }
                        .thenBy { entry -> entry.key }
                )
                for ((path, lines) in ranked) {
                    if (kwPicked.size >= KEYWORD_POOL) break
                    val seenLines = state.seen[path]?.lines
                    val remaining = lines.filter { seenLines?.contains(it.line) != true }.toMutableList()
                    if (remaining.isEmpty()) continue
                    // Greedy line pick: lines covering more distinct terms first, declaration /
                    // config-key lines next, earlier lines on ties; shown in line order.
                    val taken = ArrayList<Match>()
                    while (taken.size < MAX_LINES_PER_FILE && remaining.isNotEmpty()) {
                        val best = remaining.maxWithOrNull(
                            compareBy<Match> { m ->
                                val text = m.text.lowercase()
                                terms.count { text.contains(it) } * 2 +
                                    if (DECLARATION_LINE.containsMatchIn(text) || CONFIG_KEY_LINE.containsMatchIn(text)) 1 else 0
                            }.thenByDescending { it.line }
                        ) ?: break
                        taken.add(best)
                        remaining.remove(best)
                    }
                    taken.sortBy { it.line }
                    if (taken.isNotEmpty()) {
                        kwPicked[path] = taken
                        kwBestScore = maxOf(kwBestScore, fileScore(path, lines))
                    }
                }
            }
            val kwRank = HashMap<String, Int>()
            kwPicked.keys.forEachIndexed { index, path -> kwRank[path] = index + 1 }

            // ---- semantic pool: fresh hits (range not already shown), one best chunk per file,
            // in cosine order.
            val semStats = StringBuilder(semantic?.stats.orEmpty())
            var dedupedSemantic = 0
            val semByPath = LinkedHashMap<String, SemanticHit>()
            for (hit in semHits) {
                if (semanticRangeSeen(state, hit.path, hit.start, hit.end)) {
                    dedupedSemantic++
                    continue
                }
                if (hit.path !in semByPath) semByPath[hit.path] = hit
            }
            val semRank = HashMap<String, Int>()
            semByPath.keys.forEachIndexed { index, path -> semRank[path] = index + 1 }

            // ---- confidence gate (CRAG-style, V2-BACKLOG item 12 #1): the semantic lane ran and
            // its noise baseline rejected every chunk, so the only evidence left is keyword; when
            // its strongest fresh file sits under KEYWORD_CONFIDENT_SCORE, the honest block is
            // one fallback line — not weak matches, not silence.
            if (cragFallsBack(semantic != null && semantic.noiseGateFired, kwBestScore)) {
                val line = "[workspace retrieval: no confident match for \"$queryLabel\"; fall back to workspace_shell rg]"
                if (line.length > cap) {
                    Log.i(TAG, "crag: line exceeds cap=$cap, skipping ($workspaceId)")
                    return@synchronized null
                }
                state.turnChars += line.length
                Log.i(TAG, "crag: no confident match for \"$queryLabel\" kwBest=$kwBestScore$semStats ($workspaceId)")
                return@synchronized line
            }

            // ---- fusion: weighted RRF over the file sets (k = 12) replaces the slot/displacement
            // rules. Quotas: at least one semantic file when the lane returned anything, at least
            // two keyword files when the keyword pool has two, and at most MAX_SEMANTIC_ONLY
            // semantic-only files (all six when keyword found nothing). A file in both pools is
            // rendered once: keyword lines first, plus its semantic range when that range is
            // more than SAME_FILE_KEEP_FAR lines from every keyword line.
            fun fusionScore(path: String): Double =
                (kwRank[path]?.let { 1.0 / (RRF_K + it) } ?: 0.0) +
                    (semRank[path]?.let { 1.0 / (RRF_K + it) } ?: 0.0)

            val pathOrder = compareByDescending<String> { fusionScore(it) }
                .thenBy { kwRank[it] ?: Int.MAX_VALUE }
                .thenBy { semRank[it] ?: Int.MAX_VALUE }
                .thenBy { it }
            val rankedPaths = (kwPicked.keys + semByPath.keys).distinct().sortedWith(pathOrder)
            val chosenPaths = ArrayList<String>()
            var semOnlyCount = 0
            val semOnlyCap = if (kwPicked.isEmpty()) MAX_FILES else MAX_SEMANTIC_ONLY
            for (path in rankedPaths) {
                if (chosenPaths.size >= MAX_FILES) break
                val semOnly = path !in kwPicked
                if (semOnly && semOnlyCount >= semOnlyCap) continue
                chosenPaths.add(path)
                if (semOnly) semOnlyCount++
            }
            if (semByPath.isNotEmpty() && chosenPaths.none { it in semByPath }) {
                val replacement = rankedPaths.firstOrNull { it in semByPath }
                if (replacement != null) {
                    if (chosenPaths.size >= MAX_FILES) chosenPaths.removeAt(chosenPaths.lastIndex)
                    chosenPaths.add(replacement)
                }
            }
            if (kwPicked.size >= 2) {
                var kwCount = chosenPaths.count { it in kwPicked }
                for (path in kwPicked.keys) {
                    if (kwCount >= 2) break
                    if (path in chosenPaths) continue
                    val victim = chosenPaths.indexOfLast { it !in kwPicked }
                    if (victim < 0) break
                    chosenPaths.removeAt(victim)
                    chosenPaths.add(path)
                    kwCount++
                }
            }
            chosenPaths.sortWith(pathOrder)

            // ---- per-file lines, then round-robin packing (first line of every file, then the
            // second of every file, ...) so the trailing files are not clipped by the leading
            // ones; the header and the clipped-tail fit inside the cap.
            var dualCount = 0
            val fileLines = ArrayList<List<BlockLine>>()
            for (path in chosenPaths) {
                val lines = ArrayList<BlockLine>()
                val kw = kwPicked[path]
                val sem = semByPath[path]
                if (kw != null) {
                    for (match in kw) lines.add(BlockLine(lineText(match), match, null))
                    if (sem != null &&
                        kw.all { distanceToRange(it.line, sem.start, sem.end) > SAME_FILE_KEEP_FAR }
                    ) {
                        lines.add(BlockLine(semanticLine(sem), null, sem))
                        dualCount++
                    }
                } else if (sem != null) {
                    lines.add(BlockLine(semanticLine(sem), null, sem))
                }
                if (lines.isNotEmpty()) fileLines.add(lines)
            }
            val orderedLines = ArrayList<BlockLine>()
            var round = 0
            while (true) {
                var added = false
                for (lines in fileLines) {
                    if (round < lines.size) {
                        orderedLines.add(lines[round])
                        added = true
                    }
                }
                if (!added) break
                round++
            }

            val headerPrefix = "[workspace retrieval: "
            val headerSuffix = " matches for \"$queryLabel\"]"
            var takeCount = orderedLines.size
            var block: String
            do {
                val clipped = orderedLines.size - takeCount
                val builder = StringBuilder()
                builder.append(headerPrefix).append(takeCount).append(headerSuffix)
                for (i in 0 until takeCount) builder.append('\n').append(orderedLines[i].text)
                if (clipped > 0) builder.append("\n[+").append(clipped).append(" more; use rg/read_file]")
                block = builder.toString()
                if (block.length <= cap || takeCount == 0) break
                takeCount--
            } while (true)
            if (takeCount == 0) {
                Log.i(TAG, "no new hits for \"$queryLabel\"$semStats ($workspaceId)")
                return@synchronized null
            }

            state.turnChars += block.length
            var kwIncluded = 0
            var semIncluded = 0
            for (i in 0 until takeCount) {
                val line = orderedLines[i]
                val match = line.kw
                val hit = line.sem
                if (match != null) {
                    kwIncluded++
                    val entry = state.seen[match.path]
                    if (entry == null) {
                        state.seen[match.path] = Seen(state.turn, mutableSetOf(match.line))
                    } else {
                        entry.lines.add(match.line)
                        if (entry.turn < state.turn) state.seen[match.path] = Seen(state.turn, entry.lines)
                    }
                } else if (hit != null) {
                    semIncluded++
                    state.semanticSeen.getOrPut(hit.path) { ArrayList() }
                        .add(SeenRange(hit.start, hit.end, state.turn))
                }
            }
            if (dedupedSemantic > 0) semStats.append(" deduped=$dedupedSemantic")
            if (dualCount > 0) semStats.append(" dual=$dualCount")
            val kwPaths = HashSet<String>()
            val semScores = HashMap<String, Float>()
            for (i in 0 until takeCount) {
                val line = orderedLines[i]
                line.kw?.let { kwPaths.add(it.path) }
                line.sem?.let { semScores[it.path] = it.score }
            }
            for (path in kwPaths + semScores.keys) {
                val lane = if (path in kwPaths && path in semScores) "both" else if (path in kwPaths) "kw" else "sem"
                state.injectedPointers.add(InjectedPointer(path, lane, semScores[path] ?: 0f, state.toolCalls))
            }
            Log.i(
                TAG,
                "inject: kw=$kwIncluded sem=$semIncluded/${semHits.size} files=${chosenPaths.size} " +
                    "chars=${block.length} (turn ${state.turnChars}/$MAX_TURN_CHARS)$semStats for \"$queryLabel\" ($workspaceId)"
            )
            block
        }
    }

    // ------------------------------------------------------- semantic retrieval

    private fun semanticQueryText(userMessage: String?, argText: String): String {
        val user = userMessage.orEmpty().trim().take(QUERY_USER_CHARS)
        // Anchor the query to the user's message so the per-turn embedding cache hits across
        // tool calls (a changing tool target made every call a miss). The tool target joins only
        // when the message is too short to carry meaning on its own ("fix it", "run the tests").
        if (user.length >= QUERY_TARGET_JOIN_MIN_USER_CHARS) return user
        val target = argText.trim().take(QUERY_TARGET_CHARS)
        return listOf(user, target).filter { it.isNotBlank() }.joinToString("\n").take(QUERY_MAX_CHARS)
    }

    private suspend fun cachedListing(
        workspaceRepository: WorkspaceRepository,
        workspaceId: String,
        root: String,
    ): List<WorkspaceVector.ListedFile>? {
        val now = System.currentTimeMillis()
        val key = "$workspaceId|$root"
        listingCache[key]?.let { cached ->
            if (now - cached.at < LISTING_TTL_MS) return cached.files
        }
        val files = runCatching { WorkspaceVector.listFiles(workspaceRepository, workspaceId, root) }.getOrNull() ?: return null
        listingCache[key] = CachedListing(files, now)
        return files
    }

    private suspend fun semanticHits(
        state: ConvState,
        workspaceId: String,
        workspaceRepository: WorkspaceRepository,
        modelId: String,
        latestUserMessage: String?,
        argText: String,
        excludePath: String?,
        root: String,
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
                manifest.rootDir == root &&
                manifest.chunkLines == WorkspaceVector.CHUNK_LINES &&
                manifest.chunkOverlap == WorkspaceVector.CHUNK_OVERLAP &&
                manifest.maxChunkChars == WorkspaceVector.MAX_CHUNK_CHARS
            if (!compatible) {
                stats.append(" index=incompatible")
                WorkspaceVector.requestBuild(workspaceRepository, workspaceId, modelId, root)
                index = null
            }
        } else {
            stats.append(" index=missing")
            WorkspaceVector.requestBuild(workspaceRepository, workspaceId, modelId, root)
        }
        val currentIndex = index
        if (currentIndex != null) {
            val listing = cachedListing(workspaceRepository, workspaceId, root)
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
                        WorkspaceVector.requestBuild(workspaceRepository, workspaceId, modelId, root)
                        stats.append(" stale=${stale.size}")
                    }
                    // The listing changed, so the cached one is no longer valid.
                    listingCache.remove("$workspaceId|$root")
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
        val allScores = ArrayList<Pair<Int, Float>>(chunks.size)
        for (i in chunks.indices) {
            if (chunks[i].path in stale) continue
            if (excludePath != null && chunks[i].path == excludePath) continue
            allScores.add(i to dot(queryVector, vectors, i * dims, dims))
        }
        if (allScores.isEmpty()) {
            stats.append(" below_threshold=${chunks.size}")
            synchronized(state) {
                state.lastSemanticKey = queryKey
                state.lastSemanticEmpty = true
            }
            return SemanticResult(emptyList(), "semantic:$stats")
        }
        allScores.sortByDescending { it.second }
        val top1 = allScores.first().second
        // Adaptive floor: the absolute floor, a relative drop from top1, and a gap above the
        // 50th-highest chunk score of this query (the noise baseline) - a strong query admits
        // several chunks, a flat query admits none.
        val bg = allScores.getOrNull(minOf(BASELINE_RANK, allScores.lastIndex))?.second ?: 0f
        val floor = maxOf(MIN_SIMILARITY, top1 - RELATIVE_FLOOR, bg + NOISE_GAP)
        val filtered = allScores.filter { it.second >= floor }
        if (filtered.isEmpty()) {
            stats.append(" below_threshold=${chunks.size}")
            synchronized(state) {
                state.lastSemanticKey = queryKey
                state.lastSemanticEmpty = true
            }
            // The noise baseline's verdict: this query has no confident semantic match. The
            // confidence gate in retrieve() keys on this flag — other empty returns above are
            // "the lane could not run", not "the lane says no".
            return SemanticResult(emptyList(), "semantic:$stats", noiseGateFired = true)
        }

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
        stats.append(" threshold_ok=${filtered.size} floor=${"%.2f".format(floor)} bg=${"%.2f".format(bg)}")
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

    /**
     * Records a workspace tool call for the pointer follow-through log: a pointer injected by
     * the pre-step whose file is then read or edited within [FOLLOW_WINDOW_CALLS] workspace tool
     * calls logs `follow: lane=… score=… path=… age=…`. Called from the tool wrapper for every
     * wrapped tool call ([relativePath] null for a shell call).
     */
    fun observeToolCall(conversationId: String?, workspaceId: String, relativePath: String?) {
        val state = states[conversationId ?: workspaceId] ?: return
        val path = relativePath?.trim()?.trimStart('/')?.takeIf { it.isNotBlank() }
        synchronized(state) {
            state.toolCalls += 1
            val current = state.toolCalls
            val iterator = state.injectedPointers.iterator()
            while (iterator.hasNext()) {
                val pointer = iterator.next()
                val age = current - pointer.call
                if (path != null && pointer.path == path && age <= FOLLOW_WINDOW_CALLS) {
                    Log.i(
                        TAG,
                        "follow: lane=${pointer.lane} score=${"%.2f".format(pointer.score)} " +
                            "path=$path age=$age ($workspaceId)",
                    )
                    iterator.remove()
                    continue
                }
                if (age > FOLLOW_WINDOW_CALLS) iterator.remove()
            }
        }
    }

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
            val parts = raw.split(CAMEL_BOUNDARY).flatMap { part -> part.split('_') }.filter { it.isNotEmpty() }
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

    // ------------------------------------------------------- confidence gate (CRAG-style)

    /**
     * IDF weight of a query term on the 0.5-3.0 scale the keyword ranking uses; df comes from the
     * search script's `#DF term n` header, and a term the script never counted rides at 1.0.
     * Rare terms (df <= 3) weigh 3.0 because they name a thing; common ones (df > 20) weigh 0.5
     * because they match everywhere.
     */
    private fun keywordWeight(df: Int?): Double = when (df) {
        null -> 1.0
        in 0..3 -> 3.0
        in 4..10 -> 1.8
        in 11..20 -> 1.0
        else -> 0.5
    }

    /**
     * The keyword lane's file score — the same number the pool ranking uses, lifted to an
     * [internal] function so the confidence gate's keyword half is unit-testable. Rare-term hits
     * clear [KEYWORD_CONFIDENT_SCORE] alone; moderate terms need a path/filename or a
     * declaration/config-key line beside them.
     */
    internal fun keywordFileScore(
        terms: List<String>,
        termDf: Map<String, Int>,
        path: String,
        lineTexts: List<String>,
    ): Double {
        val lower = lineTexts.map { it.lowercase() }
        var score = 0.0
        val hitTerms = ArrayList<String>()
        for (term in terms) {
            if (lower.any { it.contains(term) }) {
                score += keywordWeight(termDf[term])
                hitTerms.add(term)
            }
        }
        if (hitTerms.any { path.lowercase().contains(it) }) score += 1.0
        val declared = lower.any { text ->
            (DECLARATION_LINE.containsMatchIn(text) || CONFIG_KEY_LINE.containsMatchIn(text)) &&
                hitTerms.any { text.contains(it) }
        }
        if (declared) score += 0.5
        return score
    }

    /**
     * The gate: the semantic lane ran and its noise baseline rejected every chunk — a verdict on
     * the query, not a lane failure — and the keyword lane's best fresh file does not clear
     * [KEYWORD_CONFIDENT_SCORE] either. True means retrieve() says "no confident match, fall back
     * to workspace_shell rg" instead of weak snippets or silence.
     */
    internal fun cragFallsBack(noiseGateFired: Boolean, bestKeywordScore: Double): Boolean =
        noiseGateFired && bestKeywordScore < KEYWORD_CONFIDENT_SCORE

    /**
     * POSIX sh: prefer ripgrep (per-term file count for the DF weights, printed as `#DF term n`
     * lines before a `\001` sentinel, then the search with the kept terms), else plain grep.
     * Terms are `[a-z0-9_]+` only, so single quotes are safe. Both branches cap output lines. Up to
     * [MAX_MATCHES_PER_FILE] matches are returned per file so the Kotlin side can pick the best
     * [MAX_LINES_PER_FILE].
     *
     * The script runs from the caller's cwd: the workspace's file area, or the retrieval folder
     * when the caller resolves it itself. [rootCheck] folds a due retrieval-folder check into the
     * same call: the script prints `#ROOT ok` and cds into the folder when it exists, else prints
     * `#ROOT -` and stays in the workspace root.
     *
     * The per-term `rg -l` file counts run in parallel background subshells and are collected
     * from `/tmp` after `wait`, so the DF pass costs one scan's wall time instead of one scan
     * per term (operator, 2026-12-21).
     */
    private fun searchScript(terms: List<String>, rootCheck: String? = null): String {
        val loopTerms = terms.joinToString(" ") { "'$it'" }
        val grepTerms = terms.joinToString(" ") { "-e '$it'" }
        val globs = "-g '!.git' -g '!node_modules' -g '!*.lock' -g '!.ssh' -g '!.env*'"
        val rootLines = if (rootCheck == null) {
            emptyList()
        } else {
            val quoted = rootCheck.replace("'", "'\\''")
            listOf(
                "RD='$quoted'",
                "if [ -d \"./\$RD\" ]; then printf '#ROOT ok\\n'; cd \"./\$RD\" || exit 0; else printf '#ROOT -\\n'; fi",
            )
        }
        return (rootLines + listOf(
            "if command -v rg >/dev/null 2>&1; then",
            "i=0",
            "for t in $loopTerms; do",
            "( rg -l -S -F --max-filesize 512K --max-depth 6 $globs -e \"\$t\" . 2>/dev/null | wc -l > \"/tmp/rikkahub-df-\$\$-\$i\" ) &",
            "i=\$((i+1))",
            "done",
            "wait",
            "i=0",
            "set --",
            "for t in $loopTerms; do",
            "n=\$(cat \"/tmp/rikkahub-df-\$\$-\$i\" 2>/dev/null || echo 99)",
            "rm -f \"/tmp/rikkahub-df-\$\$-\$i\"",
            "if [ \"\$n\" -le $MAX_TERM_FILES ]; then",
            "set -- \"\$@\" -e \"\$t\"",
            "printf '#DF %s %s\\n' \"\$t\" \"\$n\"",
            "fi",
            "i=\$((i+1))",
            "done",
            "[ \$# -eq 0 ] && exit 0",
            "printf '\\001\\n'",
            "rg -n -H --no-heading -S -F -m $MAX_MATCHES_PER_FILE -M $MAX_LINE_CHARS --max-columns-preview --max-filesize 512K --max-depth 6 -j 2 $globs \"\$@\" . 2>/dev/null | head -n $MAX_OUTPUT_LINES",
            "else",
            "grep -rIn -m $MAX_MATCHES_PER_FILE -F $grepTerms . 2>/dev/null | head -n $MAX_OUTPUT_LINES",
            "fi",
        )).joinToString("\n")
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
