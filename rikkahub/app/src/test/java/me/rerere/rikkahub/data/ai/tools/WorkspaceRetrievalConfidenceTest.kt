package me.rerere.rikkahub.data.ai.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * V2-BACKLOG item 12 #1 (CRAG-style confidence gate): the keyword lane's confidence bar and the
 * fallback decision that rides the semantic lane's noise baseline. These are the pure-Kotlin
 * halves of the gate — [WorkspaceRetrieval.keywordFileScore] is the exact number the pool ranking
 * uses, [WorkspaceRetrieval.cragFallsBack] is the rule retrieve() keys on.
 */
class WorkspaceRetrievalConfidenceTest {

    @Test
    fun `rare-term hit clears the bar on its own`() {
        // Prose line on purpose: DECLARATION_LINE treats `val x = ...` as a declaration hit
        // (+0.5, a val IS a declaration keyword), so this test isolates the bare rare-term hit.
        val score = WorkspaceRetrieval.keywordFileScore(
            terms = listOf("envd"),
            termDf = mapOf("envd" to 2),
            path = "app/src/main/java/me/rerere/rikkahub/x.kt",
            lineTexts = listOf("the envdHolder cache lives in the envd module"),
        )
        assertEquals(3.0, score, 0.0)
    }

    @Test
    fun `moderate term needs a path or declaration hit beside it`() {
        val alone = WorkspaceRetrieval.keywordFileScore(
            terms = listOf("retrieval"),
            termDf = mapOf("retrieval" to 8),
            path = "docs/notes.md",
            lineTexts = listOf("the retrieval pipeline rebuilds the index"),
        )
        assertEquals(1.8, alone, 0.0)
        val withPath = WorkspaceRetrieval.keywordFileScore(
            terms = listOf("retrieval"),
            termDf = mapOf("retrieval" to 8),
            path = "workspace/retrieval.md",
            lineTexts = listOf("the retrieval pipeline rebuilds the index"),
        )
        assertEquals(2.8, withPath, 0.0)
        val withDeclaration = WorkspaceRetrieval.keywordFileScore(
            terms = listOf("profiler"),
            termDf = mapOf("profiler" to 8),
            path = "app/src/main/java/me/rerere/rikkahub/x.kt",
            lineTexts = listOf("\tfun profilerStart(span: String) { }"),
        )
        assertEquals(2.3, withDeclaration, 0.0)
    }

    @Test
    fun `common-term-only matches stay weak`() {
        val score = WorkspaceRetrieval.keywordFileScore(
            terms = listOf("version"),
            termDf = mapOf("version" to 45),
            path = "settings.gradle.kts",
            lineTexts = listOf("the version pin sits in libs"),
        )
        assertEquals(0.5, score, 0.0)
    }

    @Test
    fun `two moderate term hits clear the bar`() {
        val score = WorkspaceRetrieval.keywordFileScore(
            terms = listOf("retrieval", "injection"),
            termDf = mapOf("retrieval" to 8, "injection" to 9),
            path = "docs/design.md",
            lineTexts = listOf("retrieval results ride the same dependency injection graph"),
        )
        assertEquals(3.6, score, 0.0)
    }

    @Test
    fun `unknown df rides at 1_0 and stays weak alone`() {
        val score = WorkspaceRetrieval.keywordFileScore(
            terms = listOf("mystery"),
            termDf = emptyMap(),
            path = "random/path.txt",
            lineTexts = listOf("the mystery resolver"),
        )
        assertEquals(1.0, score, 0.0)
    }

    @Test
    fun `gate fires on a rejected baseline with a weak keyword lane`() {
        assertTrue(WorkspaceRetrieval.cragFallsBack(noiseGateFired = true, bestKeywordScore = 0.5))
        assertTrue(WorkspaceRetrieval.cragFallsBack(noiseGateFired = true, bestKeywordScore = 0.0))
    }

    @Test
    fun `gate holds when the keyword lane found something solid`() {
        assertFalse(WorkspaceRetrieval.cragFallsBack(noiseGateFired = true, bestKeywordScore = 2.0))
        assertFalse(WorkspaceRetrieval.cragFallsBack(noiseGateFired = true, bestKeywordScore = 3.0))
    }

    @Test
    fun `gate never fires without the baseline's verdict`() {
        // The lane did not run (no embedding model) or bailed without a verdict: no gate.
        assertFalse(WorkspaceRetrieval.cragFallsBack(noiseGateFired = false, bestKeywordScore = 0.0))
        assertFalse(WorkspaceRetrieval.cragFallsBack(noiseGateFired = false, bestKeywordScore = 0.5))
    }
}
