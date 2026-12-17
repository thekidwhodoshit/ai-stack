package me.rerere.ai.util

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

interface KeyRoulette {
    /**
     * 按轮转取一个 key：上次用的排到最后，所以 a → b → c → a 一直循环。
     *
     * [fallbackKeys] 是备用 key，排在主 key 后面，是同一轮转里的最后一档。没有计时器，
     * 也没有"坏 key 隔离"：上一次失败只意味着下一次从下一个开始。
     */
    fun next(keys: String, providerId: String = "", fallbackKeys: String = ""): String

    companion object {
        fun default(): KeyRoulette = DefaultKeyRoulette()

        /**
         * LRU 轮转，持久化存储到 cacheDir/lru_key_roulette.json
         * 通过 providerId 区分同类型的多个 provider 实例，在 next() 调用时传入
         */
        fun lru(context: Context): KeyRoulette = LruKeyRoulette(context)
    }
}

private val SPLIT_KEY_REGEX = "[\\s,]+".toRegex() // 空格换行和逗号

private fun splitKey(key: String): List<String> {
    return key
        .split(SPLIT_KEY_REGEX)
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
}

private class DefaultKeyRoulette : KeyRoulette {
    override fun next(keys: String, providerId: String, fallbackKeys: String): String {
        val pool = (splitKey(keys) + splitKey(fallbackKeys)).distinct()
        return if (pool.isNotEmpty()) pool.random() else keys
    }
}

private const val LRU_CACHE_FILE = "lru_key_roulette.json"

// 全局文件锁，防止多个 provider 实例并发读写同一文件
private object LruFileLock

// 文件结构: Map<providerId, Map<apiKey, lastUsedTimestamp>>
private typealias LruCache = Map<String, Map<String, Long>>

private class LruKeyRoulette(
    private val context: Context,
) : KeyRoulette {

    override fun next(keys: String, providerId: String, fallbackKeys: String): String {
        val pool = (splitKey(keys) + splitKey(fallbackKeys)).distinct()
        if (pool.isEmpty()) return keys

        synchronized(LruFileLock) {
            val now = System.currentTimeMillis()
            val allCache = loadCache().toMutableMap()

            // 取本 provider 的记录，只保留当前 key 池里的
            val providerCache = (allCache[providerId] ?: emptyMap())
                .filterKeys { it in pool }
                .toMutableMap()

            // 优先选从未使用过的，否则选最久没用的：a → b → c → a 就是这么转的
            val selected = pool.firstOrNull { it !in providerCache }
                ?: pool.minByOrNull { providerCache[it] ?: 0L }!!

            providerCache[selected] = now
            allCache[providerId] = providerCache

            // 清理整个 provider 条目均已过期的记录
            allCache.entries.removeIf { (id, cache) ->
                id != providerId && cache.values.all { now - it >= EXPIRE_DURATION_MS }
            }

            saveCache(allCache)
            return selected
        }
    }

    private fun loadCache(): LruCache {
        return try {
            val file = File(context.cacheDir, LRU_CACHE_FILE)
            if (!file.exists()) return emptyMap()
            Json.decodeFromString(file.readText())
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveCache(cache: LruCache) {
        try {
            File(context.cacheDir, LRU_CACHE_FILE).writeText(Json.encodeToString(cache))
        } catch (_: Exception) {
        }
    }
}

private const val EXPIRE_DURATION_MS = 24 * 60 * 60 * 1000L // 1 天
