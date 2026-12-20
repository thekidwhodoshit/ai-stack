package me.rerere.ai.ui

import me.rerere.ai.core.MessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MessageContinuableReplyTest {
    private fun tool(id: String, executed: Boolean) = UIMessagePart.Tool(
        toolCallId = id,
        toolName = "shell",
        input = "{}",
        output = if (executed) listOf(UIMessagePart.Text("ok")) else emptyList(),
    )

    @Test
    fun `a tool only reply carries its executed tools`() {
        val message = UIMessage(
            role = MessageRole.ASSISTANT,
            parts = listOf(tool("call-1", executed = true), tool("call-2", executed = false)),
        )

        val carried = message.continuableReply()

        assertEquals(listOf(tool("call-1", executed = true)), carried?.parts)
        assertEquals(message.id, carried?.id)
    }

    @Test
    fun `text and executed tools carry together while reasoning and unfinished calls are dropped`() {
        val message = UIMessage(
            role = MessageRole.ASSISTANT,
            parts = listOf(
                UIMessagePart.Reasoning("thinking"),
                UIMessagePart.Text("let me check"),
                tool("call-1", executed = true),
                tool("call-2", executed = false),
            ),
        )

        assertEquals(
            listOf(UIMessagePart.Text("let me check"), tool("call-1", executed = true)),
            message.continuableReply()?.parts,
        )
    }

    @Test
    fun `nothing to continue returns null`() {
        assertNull(
            UIMessage(role = MessageRole.ASSISTANT, parts = listOf(UIMessagePart.Text("  "))).continuableReply()
        )
        assertNull(
            UIMessage(role = MessageRole.ASSISTANT, parts = listOf(tool("call-1", executed = false))).continuableReply()
        )
        assertNull(
            UIMessage(
                role = MessageRole.ASSISTANT,
                parts = listOf(UIMessagePart.Notice(title = "done", text = "<notice>done</notice>")),
            ).continuableReply()
        )
        assertNull(
            UIMessage(role = MessageRole.USER, parts = listOf(UIMessagePart.Text("hi"))).continuableReply()
        )
    }
}
