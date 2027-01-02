package me.rerere.rikkahub.service

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.uuid.Uuid

/**
 * AGENT-TALK slice 1: the detached-run registry — names, statuses, the finish notice shape, the
 * failure-to-notice rule (decision 6: a failing run is a notice, never a crash) and
 * stop-on-conversation-deletion. Pure JVM: the foreground hold is recorded, no services touched.
 */
class SubAgentRunManagerTest {

    private val conversationId = Uuid.random()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private class RecordingForeground : SubAgentForeground {
        val held = mutableListOf<String>()
        val released = mutableListOf<String>()

        override fun acquire(taskId: String, conversationId: Uuid) {
            held += taskId
        }

        override fun release(taskId: String) {
            released += taskId
        }
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    private fun outcome() = SubAgentOutcome(
        reason = "completed",
        steps = 3,
        workerName = "worker-model",
        reportText = "the report body",
        transcriptPath = "/tool_outputs/subagent-placeholder.md",
    )

    /** Subscribe before any start: the finish SharedFlow carries no replay. */
    private fun subscribe(manager: SubAgentRunManager): Channel<SubAgentFinishEvent> {
        val events = Channel<SubAgentFinishEvent>(Channel.UNLIMITED)
        scope.launch { manager.finishEvents.collect { events.send(it) } }
        return events
    }

    @Test
    fun `colliding names get -2 within the conversation`() = runBlocking {
        val first = CompletableDeferred<Unit>()
        val manager = SubAgentRunManager(appScope = scope, foreground = RecordingForeground())
        val r1 = manager.start(conversationId, "tester", "worker-model", "/tool_outputs/subagent-1.md") {
            first.await()
            outcome()
        }
        assertEquals("tester", r1.name)
        assertEquals(SubAgentRunStatus.RUNNING, r1.status.value)
        val r2 = manager.start(conversationId, "tester", "worker-model", "/tool_outputs/subagent-2.md") {
            outcome()
        }
        assertEquals("tester-2", r2.name)
        first.complete(Unit)
        withTimeout(5000) { r1.status.first { it == SubAgentRunStatus.FINISHED } }
        withTimeout(5000) { r2.status.first { it == SubAgentRunStatus.FINISHED } }
    }

    @Test
    fun `finish posts the report shaped for the notice pipe`() = runBlocking {
        val foreground = RecordingForeground()
        val manager = SubAgentRunManager(appScope = scope, foreground = foreground)
        val events = subscribe(manager)
        val path = "/tool_outputs/subagent-x.md"
        val run = manager.start(conversationId, "reader", "worker-model", path) {
            SubAgentOutcome(
                reason = "completed",
                steps = 2,
                workerName = "worker-model",
                reportText = "the report body",
                transcriptPath = path,
            )
        }
        val event = withTimeout(5000) { events.receive() }
        assertEquals("subagent:${run.id}", event.key)
        assertEquals(conversationId, event.conversationId)
        assertEquals("sub-agent reader finished (completed)", event.title)
        assertTrue(event.text.contains("[sub-agent finished: completed, steps=2, worker=worker-model]"))
        assertTrue(event.text.contains("[full transcript: $path]"))
        assertTrue(event.text.contains("the report body"))
        assertEquals(SubAgentRunStatus.FINISHED, run.status.value)
        assertTrue(foreground.held.contains(run.id))
        assertTrue(foreground.released.contains(run.id))
    }

    @Test
    fun `a failing run becomes a failed notice and never throws`() = runBlocking {
        val foreground = RecordingForeground()
        val manager = SubAgentRunManager(appScope = scope, foreground = foreground)
        val events = subscribe(manager)
        val run = manager.start(conversationId, "flaky", "worker-model", "/tool_outputs/subagent-f.md") {
            throw IllegalStateException("boom")
        }
        val event = withTimeout(5000) { events.receive() }
        assertEquals("sub-agent flaky failed", event.title)
        assertTrue(event.text.contains("sub-agent failed: worker=worker-model"))
        assertTrue(event.text.contains("boom"))
        assertEquals(SubAgentRunStatus.FAILED, run.status.value)
        assertTrue(foreground.released.contains(run.id))
    }

    @Test
    fun `stopAll cancels a running run without a finish notice`() = runBlocking {
        val foreground = RecordingForeground()
        val manager = SubAgentRunManager(appScope = scope, foreground = foreground)
        val events = subscribe(manager)
        val gate = CompletableDeferred<Unit>()
        val run = manager.start(conversationId, "stopped", "worker-model", "/tool_outputs/subagent-s.md") {
            gate.await()
            outcome()
        }
        assertEquals(SubAgentRunStatus.RUNNING, run.status.value)
        manager.stopAll(conversationId)
        withTimeout(5000) { run.status.first { it == SubAgentRunStatus.STOPPED } }
        assertTrue(foreground.released.contains(run.id))
        // 决策 6 的另一半: 停止不发结束通知
        assertNull(withTimeoutOrNull(200) { events.receive() })
    }

    @Test
    fun `runsOf filters by conversation`() = runBlocking {
        val manager = SubAgentRunManager(appScope = scope, foreground = SubAgentForeground.NONE)
        val other = Uuid.random()
        val r1 = manager.start(conversationId, "one", "worker-model", "/tool_outputs/subagent-1.md") {
            outcome()
        }
        val r2 = manager.start(other, "two", "worker-model", "/tool_outputs/subagent-2.md") {
            outcome()
        }
        withTimeout(5000) { r1.status.first { it == SubAgentRunStatus.FINISHED } }
        withTimeout(5000) { r2.status.first { it == SubAgentRunStatus.FINISHED } }
        assertEquals(listOf("one"), manager.runsOf(conversationId).map { it.name })
        assertEquals(listOf("two"), manager.runsOf(other).map { it.name })
    }
}
