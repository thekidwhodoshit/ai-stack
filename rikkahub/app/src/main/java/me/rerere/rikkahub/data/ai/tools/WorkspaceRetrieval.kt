package me.rerere.rikkahub.data.ai.tools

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

    private class ConvState {
        var seed: String = ""
        var turn: Int = 0
        var turnChars: Int = 0
        val seen: MutableMap<String, Seen> = HashMap()
    }

    private val states = ConcurrentHashMap<String, ConvState>()

    private class Match(val path: String, val line: Int, val text: String)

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
    ): String? {
        val argText = when (toolName) {
            "workspace_shell" -> args.stringValue("command").orEmpty()
            else -> args.stringValue("path").orEmpty()
        }
        if (toolName == "workspace_shell" && SEARCH_COMMAND.containsMatchIn(argText)) {
            Log.i(TAG, "skip: the shell command is already a search")
            return null
        }
        val terms = buildTerms(argText, latestUserMessage)
        if (terms.isEmpty()) {
            Log.i(TAG, "skip: no query terms")
            return null
        }

        val state = states.computeIfAbsent(conversationId ?: workspaceId) { ConvState() }
        val withinBudget = synchronized(state) {
            val seed = latestUserMessage.orEmpty().trim()
            if (seed != state.seed) {
                state.seed = seed
                state.turn += 1
                state.turnChars = 0
                val oldest = state.turn - DEDUPE_TURNS
                state.seen.entries.removeIf { it.value.turn < oldest }
            }
            state.turnChars < MAX_TURN_CHARS
        }
        if (!withinBudget) {
            Log.i(TAG, "skip: turn budget spent, terms=${terms.joinToString(",")}")
            return null
        }

        val result = workspaceRepository.executeCommand(
            id = workspaceId,
            command = searchScript(terms),
            cwd = "",
            timeoutMillis = SEARCH_TIMEOUT_MS,
        )
        val matches = result.stdout.lineSequence()
            .mapNotNull(::parseMatch)
            .filterNot { excluded(it.path) }
            .toList()
        if (matches.isEmpty()) {
            Log.i(TAG, "no hits for \"${terms.joinToString(" ")}\"")
            return null
        }

        return synchronized(state) {
            val cap = minOf(MAX_BLOCK_CHARS, MAX_TURN_CHARS - state.turnChars)
            val byFile = LinkedHashMap<String, MutableList<Match>>()
            for (match in matches) byFile.getOrPut(match.path) { ArrayList() }.add(match)
            val ranked = byFile.entries.sortedWith(
                compareByDescending<Map.Entry<String, MutableList<Match>>> { entry ->
                    terms.count { term -> entry.value.any { it.text.lowercase().contains(term) } }
                }.thenBy { entry -> entry.value.minOfOrNull { it.line } ?: 0 }
                    .thenBy { entry -> entry.key }
            )

            // Candidates: up to MAX_FILES files ranked by distinct term hits, up to MAX_LINES_PER_FILE
            // unseen lines each. Dedupe is applied here, at injection time only.
            val candidates = ArrayList<Match>()
            var files = 0
            for ((path, lines) in ranked) {
                if (files >= MAX_FILES) break
                val seen = state.seen[path]?.lines
                var taken = 0
                for (match in lines.sortedBy { it.line }) {
                    if (taken >= MAX_LINES_PER_FILE) break
                    if (seen?.contains(match.line) == true) continue
                    candidates.add(match)
                    taken++
                }
                if (taken > 0) files++
            }
            if (candidates.isEmpty()) {
                Log.i(TAG, "no new hits for \"${terms.joinToString(" ")}\"")
                return@synchronized null
            }

            val query = terms.joinToString(" ")
            fun header(n: Int) = "[workspace retrieval: $n matches for \"$query\"]"

            // Fit lines under the cap, reserving room for the "[+N more ...]" tail when clipped.
            val picked = ArrayList<Match>()
            var used = 0
            for (match in candidates) {
                val line = lineText(match)
                val left = candidates.size - picked.size - 1
                val tail = if (left > 0) "\n[+$left more; use rg/read_file]" else ""
                val projected = header(picked.size + 1).length + 1 + used + line.length + 1 + tail.length
                if (projected > cap) break
                picked.add(match)
                used += line.length + 1
            }
            if (picked.isEmpty()) {
                Log.i(TAG, "skip: cap too small for the first line, terms=$query")
                return@synchronized null
            }
            val clipped = candidates.size - picked.size
            val block = buildString {
                append(header(picked.size))
                for (match in picked) {
                    append('\n').append(lineText(match))
                }
                if (clipped > 0) append("\n[+").append(clipped).append(" more; use rg/read_file]")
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
            Log.i(
                TAG,
                "inject: ${picked.size} lines from $files file(s), ${block.length} chars " +
                    "(turn ${state.turnChars}/$MAX_TURN_CHARS) for \"$query\""
            )
            block
        }
    }

    /** Drops the dedupe entries for [relativePath] (a write/edit just changed that file's lines). */
    fun invalidateFile(conversationId: String?, workspaceId: String, relativePath: String) {
        val state = states[conversationId ?: workspaceId] ?: return
        val normalized = relativePath.trim().trimStart('/')
        synchronized(state) {
            state.seen.keys.removeIf { key ->
                key == normalized || key.endsWith("/$normalized") || normalized.endsWith("/$key")
            }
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
