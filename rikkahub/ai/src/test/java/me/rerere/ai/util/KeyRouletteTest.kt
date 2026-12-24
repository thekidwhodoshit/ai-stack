package me.rerere.ai.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.util.concurrent.TimeUnit

class KeyRouletteTest {
    private var clock = 1_000_000L
    private val dir: File = File(System.getProperty("java.io.tmpdir"), "roulette-test-${System.nanoTime()}")
        .apply { mkdirs() }
    private val roulette: KeyRoulette = KeyRoulette.lru(dir) { clock }

    @Test
    fun `rotation cycles through the pool`() {
        assertEquals("a", roulette.next("a b", "p"))
        assertEquals("b", roulette.next("a b", "p"))
        assertEquals("a", roulette.next("a b", "p"))
    }

    @Test
    fun `the fallback key is the last member of the pool`() {
        assertEquals("a", roulette.next("a", "p", fallbackKeys = "b"))
        assertEquals("b", roulette.next("a", "p", fallbackKeys = "b"))
        assertEquals("a", roulette.next("a", "p", fallbackKeys = "b"))
    }

    @Test
    fun `quarantine skips the failed key until the window ends`() {
        assertEquals("a", roulette.next("a b", "p"))
        clock += 1_000L
        assertEquals("a", roulette.quarantine("p", clock + TimeUnit.HOURS.toMillis(1)))
        clock += 1_000L
        assertEquals("b", roulette.next("a b", "p"))
        clock += 1_000L
        // 窗口内 a 一直跳过，b 继续被用
        assertEquals("b", roulette.next("a b", "p"))
        clock += TimeUnit.HOURS.toMillis(1) + 1_000L
        // 窗口过了，a 回到轮转里，而且是最久没用的那个
        assertEquals("a", roulette.next("a b", "p"))
    }

    @Test
    fun `when every key is quarantined the earliest expiring one goes out`() {
        assertEquals("a", roulette.next("a b", "p"))
        clock += 1_000L
        roulette.quarantine("p", clock + TimeUnit.HOURS.toMillis(1))
        clock += 1_000L
        assertEquals("b", roulette.next("a b", "p"))
        clock += 1_000L
        assertEquals("b", roulette.quarantine("p", clock + TimeUnit.HOURS.toMillis(6)))
        clock += 1_000L
        // 两个都在隔离：取 1h 到期的 a
        assertEquals("a", roulette.next("a b", "p"))
    }

    @Test
    fun `quarantine without a recorded pick does nothing`() {
        assertNull(roulette.quarantine("p", clock + 1_000L))
        assertEquals("a", roulette.next("a", "p"))
    }
}
