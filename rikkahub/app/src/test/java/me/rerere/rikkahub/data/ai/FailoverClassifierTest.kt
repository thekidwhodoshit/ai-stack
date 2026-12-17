package me.rerere.rikkahub.data.ai

import me.rerere.ai.util.HttpException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FailoverClassifierTest {
    private val now = 1_000_000L

    @Test
    fun `429 quarantines the key for the default window`() {
        val decision = classifyFailover(HttpException("rate limited", 429), nowMillis = now)
        assertEquals(FailoverStep.NEXT_KEY, decision.step)
        assertEquals(now + DEFAULT_QUARANTINE_MILLIS, decision.quarantineUntil)
    }

    @Test
    fun `429 uses the known reset time when there is one`() {
        val decision = classifyFailover(
            HttpException("rate limited", 429),
            resetsAtMillis = now + 5 * 60_000L,
            nowMillis = now,
        )
        assertEquals(FailoverStep.NEXT_KEY, decision.step)
        assertEquals(now + 5 * 60_000L, decision.quarantineUntil)
    }

    @Test
    fun `402 is a spent quota and swaps the key like 429`() {
        val decision = classifyFailover(
            HttpException("API key spending limit exceeded", 402),
            nowMillis = now,
        )
        assertEquals(FailoverStep.NEXT_KEY, decision.step)
        assertEquals(now + DEFAULT_QUARANTINE_MILLIS, decision.quarantineUntil)
    }

    @Test
    fun `the quota signal counts as a rate limit`() {
        val decision = classifyFailover(Throwable("quota"), limitReached = true, nowMillis = now)
        assertEquals(FailoverStep.NEXT_KEY, decision.step)
        assertEquals(now + DEFAULT_QUARANTINE_MILLIS, decision.quarantineUntil)
    }

    @Test
    fun `a wrong key fails instead of failing over`() {
        assertEquals(
            FailoverStep.NONE,
            classifyFailover(HttpException("unauthorized", 401), nowMillis = now).step,
        )
        assertEquals(
            FailoverStep.NONE,
            classifyFailover(HttpException("forbidden", 403), nowMillis = now).step,
        )
    }

    @Test
    fun `5xx and 400 do not fail over`() {
        assertEquals(
            FailoverStep.NONE,
            classifyFailover(HttpException("boom", 500), nowMillis = now).step,
        )
        assertEquals(
            FailoverStep.NONE,
            classifyFailover(HttpException("bad request", 400), nowMillis = now).step,
        )
    }

    @Test
    fun `a failure with no status does not fail over`() {
        val decision = classifyFailover(IllegalStateException("no response"), nowMillis = now)
        assertEquals(FailoverStep.NONE, decision.step)
        assertNull(decision.quarantineUntil)
    }
}
