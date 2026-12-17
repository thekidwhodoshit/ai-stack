package me.rerere.rikkahub.data.ai

import me.rerere.ai.util.HttpException
import org.junit.Assert.assertEquals
import org.junit.Test

class FailoverClassifierTest {
    @Test
    fun `429 swaps the key`() {
        assertEquals(
            FailoverStep.NEXT_KEY,
            classifyFailover(HttpException("rate limited", 429)).step,
        )
    }

    @Test
    fun `the quota signal counts as a rate limit`() {
        assertEquals(
            FailoverStep.NEXT_KEY,
            classifyFailover(Throwable("quota"), limitReached = true).step,
        )
    }

    @Test
    fun `a wrong key fails instead of failing over`() {
        assertEquals(
            FailoverStep.NONE,
            classifyFailover(HttpException("unauthorized", 401)).step,
        )
        assertEquals(
            FailoverStep.NONE,
            classifyFailover(HttpException("forbidden", 403)).step,
        )
    }

    @Test
    fun `402 does not fail over`() {
        assertEquals(
            FailoverStep.NONE,
            classifyFailover(HttpException("spending limit exceeded", 402)).step,
        )
    }

    @Test
    fun `5xx and 400 do not fail over`() {
        assertEquals(FailoverStep.NONE, classifyFailover(HttpException("boom", 500)).step)
        assertEquals(FailoverStep.NONE, classifyFailover(HttpException("bad request", 400)).step)
    }

    @Test
    fun `a failure with no status does not fail over`() {
        assertEquals(
            FailoverStep.NONE,
            classifyFailover(IllegalStateException("no response")).step,
        )
    }
}
