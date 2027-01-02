package me.rerere.rikkahub.data.ai.tools

import me.rerere.ai.core.Tool
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * V2-BACKLOG item 12 #2 (dynamic tool shortlist): the always-on boundary, the cosine ranking, and
 * the degrade rules that keep the full set whenever the shortlist cannot be computed. The
 * embedding-backed apply() path is exercised for its degrade rules only — a JVM unit test has no
 * settings/engine, which is exactly the failure mode the rules are for.
 */
class ToolShortlistTest {

    private fun tool(name: String, description: String = "$name does things") =
        Tool(name = name, description = description, execute = { emptyList() })

    private fun unit(x: Float, y: Float) = ToolShortlist.normalize(floatArrayOf(x, y, 0f))

    @Test
    fun `always-on covers the workspace environment, documents and dispatch`() {
        assertTrue(ToolShortlist.isAlwaysOn("workspace_shell"))
        assertTrue(ToolShortlist.isAlwaysOn("workspace_shell_kill"))
        assertTrue(ToolShortlist.isAlwaysOn("workspace_read_file"))
        assertTrue(ToolShortlist.isAlwaysOn("read_document"))
        assertTrue(ToolShortlist.isAlwaysOn("dispatch_subagent"))
        assertFalse(ToolShortlist.isAlwaysOn("memory_save"))
        assertFalse(ToolShortlist.isAlwaysOn("recent_chats"))
        assertFalse(ToolShortlist.isAlwaysOn("mcp__github__create_issue"))
        assertFalse(ToolShortlist.isAlwaysOn("skill_load"))
        assertFalse(ToolShortlist.isAlwaysOn("time_info"))
    }

    @Test
    fun `names that merely contain always-on prefixes are not always-on`() {
        assertFalse(ToolShortlist.isAlwaysOn("my_workspace_shell_clone"))
        assertFalse(ToolShortlist.isAlwaysOn("mcp__x__workspace_read"))
    }

    @Test
    fun `normalize is l2 and leaves zero vectors alone`() {
        val v = ToolShortlist.normalize(floatArrayOf(3f, 4f))
        assertEquals(0.6f, v[0], 1e-6f)
        assertEquals(0.8f, v[1], 1e-6f)
        val zero = floatArrayOf(0f, 0f, 0f)
        assertSame(zero, ToolShortlist.normalize(zero))
    }

    @Test
    fun `cosine ranks aligned above orthogonal above opposite`() {
        val q = unit(1f, 0f)
        val aligned = unit(0.9f, 0.1f)
        val mid = unit(0.6f, 0.8f)
        val orthogonal = unit(0f, 1f)
        val opposite = unit(-1f, 0f)
        assertTrue(ToolShortlist.cosine(aligned, q) > ToolShortlist.cosine(mid, q))
        assertTrue(ToolShortlist.cosine(mid, q) > ToolShortlist.cosine(orthogonal, q))
        assertTrue(ToolShortlist.cosine(orthogonal, q) > ToolShortlist.cosine(opposite, q))
        assertEquals(0.0, ToolShortlist.cosine(orthogonal, q), 1e-9)
    }

    @Test
    fun `select ranks by cosine and caps at the shortlist size`() {
        val q = unit(1f, 0f)
        val candidates = listOf(
            tool("highest") to unit(0.95f, 0.05f),
            tool("second") to unit(0.9f, 0.2f),
            tool("third") to unit(0.8f, 0.5f),
            tool("fourth") to unit(0.5f, 0.6f),
            tool("fifth") to unit(0.3f, 0.9f),
            tool("sixth") to unit(0.1f, 0.95f),
            tool("seventh") to unit(0f, 1f),
            tool("eighth") to unit(-1f, 0f),
        )
        val kept = ToolShortlist.select(candidates, q)
        assertEquals(ToolShortlist.SHORTLIST_SIZE, kept.size)
        assertEquals(
            listOf("highest", "second", "third", "fourth", "fifth", "sixth"),
            kept.map { it.name },
        )
    }

    @Test
    fun `equal scores break ties by name`() {
        val q = unit(1f, 0f)
        val candidates = listOf(tool("zeta") to unit(1f, 0f), tool("alpha") to unit(1f, 0f))
        val kept = ToolShortlist.select(candidates, q)
        assertEquals(listOf("alpha", "zeta"), kept.map { it.name })
    }

    @Test
    fun `apply keeps the full set under the eligible threshold`() {
        val tools = (1..9).map { tool("mcp__srv__tool_$it") } + tool("workspace_shell")
        assertSame(tools, kotlinx.coroutines.runBlocking {
            ToolShortlist.apply(tools, "what needs doing")
        })
    }

    @Test
    fun `apply keeps the full set when the query is blank`() {
        val tools = (1..12).map { tool("mcp__srv__tool_$it") } + tool("dispatch_subagent")
        assertSame(tools, kotlinx.coroutines.runBlocking { ToolShortlist.apply(tools, "   ") })
        assertSame(tools, kotlinx.coroutines.runBlocking { ToolShortlist.apply(tools, null) })
    }

    @Test
    fun `apply degrades to the full set when embeddings are unavailable`() {
        // A JVM test has no settings store: embedTexts throws, and the full set must survive.
        val tools = (1..12).map { tool("mcp__srv__tool_$it") } +
            tool("workspace_shell") + tool("dispatch_subagent")
        val result = kotlinx.coroutines.runBlocking { ToolShortlist.apply(tools, "search the codebase") }
        assertSame(tools, result)
    }
}
