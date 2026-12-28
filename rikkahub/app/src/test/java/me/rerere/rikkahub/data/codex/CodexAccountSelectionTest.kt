package me.rerere.rikkahub.data.codex

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CodexAccountSelectionTest {
    private fun account(
        id: String,
        enabled: Boolean = true,
        tokenStatus: CodexTokenStatus = CodexTokenStatus.AVAILABLE,
        quarantinedUntil: Long? = null,
        usage: CodexUsageSnapshot? = null,
    ) = CodexAccount(
        id = id,
        name = id,
        chatgptAccountId = "chatgpt-$id",
        accessToken = "access-$id",
        refreshToken = "refresh-$id",
        expiresAt = Long.MAX_VALUE,
        enabled = enabled,
        tokenStatus = tokenStatus,
        usage = usage,
        quarantinedUntil = quarantinedUntil,
    )

    private fun exhausted() = CodexUsageSnapshot(
        primary = CodexUsageWindow(usedPercent = 100.0, resetsAt = Long.MAX_VALUE / 1000),
    )

    @Test
    fun `quarantined account is skipped while another is available`() {
        val accounts = listOf(account("a", quarantinedUntil = 2_000), account("b"))

        assertEquals(1, selectCodexAccountIndex(accounts, startIndex = 0, nowMillis = 1_000))
    }

    @Test
    fun `rotation still starts at the next index`() {
        val accounts = listOf(account("a"), account("b"))

        assertEquals(1, selectCodexAccountIndex(accounts, startIndex = 1, nowMillis = 1_000))
    }

    @Test
    fun `expired quarantine is available again`() {
        val accounts = listOf(account("a", quarantinedUntil = 500), account("b"))

        assertEquals(0, selectCodexAccountIndex(accounts, startIndex = 0, nowMillis = 1_000))
        assertTrue(account("a", quarantinedUntil = 500).isAvailable(nowMillis = 1_000))
        assertFalse(account("a", quarantinedUntil = 2_000).isAvailable(nowMillis = 1_000))
    }

    @Test
    fun `when every account is quarantined the earliest expiry is used`() {
        val accounts = listOf(
            account("a", quarantinedUntil = 3_000),
            account("b", quarantinedUntil = 2_000),
            account("c", quarantinedUntil = 4_000),
        )

        assertEquals(1, selectCodexAccountIndex(accounts, startIndex = 0, nowMillis = 1_000))
    }

    @Test
    fun `equal quarantine expiry follows the rotation order`() {
        val accounts = listOf(
            account("a", quarantinedUntil = 2_000),
            account("b", quarantinedUntil = 2_000),
        )

        assertEquals(1, selectCodexAccountIndex(accounts, startIndex = 1, nowMillis = 1_000))
    }

    @Test
    fun `unavailable accounts are never the quarantine fallback`() {
        val accounts = listOf(
            account("a", enabled = false, quarantinedUntil = 3_000),
            account("b", tokenStatus = CodexTokenStatus.INVALID, quarantinedUntil = 1_500),
            account("c", usage = exhausted(), quarantinedUntil = 1_200),
            account("d", quarantinedUntil = 2_000),
        )

        assertEquals(3, selectCodexAccountIndex(accounts, startIndex = 0, nowMillis = 1_100))
    }

    @Test
    fun `no eligible account returns null`() {
        val accounts = listOf(
            account("a", enabled = false, quarantinedUntil = 2_000),
            account("b", tokenStatus = CodexTokenStatus.INVALID, quarantinedUntil = 1_500),
        )

        assertNull(selectCodexAccountIndex(accounts, startIndex = 0, nowMillis = 1_100))
    }
}
