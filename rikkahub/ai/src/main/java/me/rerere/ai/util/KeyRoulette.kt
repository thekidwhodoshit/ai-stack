package me.rerere.ai.util

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

interface KeyRoulette {
    /**
     * 按轮转取一个 key：上次用的排到最后，所以 a → b → c → a 一直循环。
     *
     * [fallbackKeys] 是备用 key，排在主 key 后面，是同一轮转里的最后一档。隔离中的 key
     * （见 [quarantine]）先跳过；全都在隔离时取解禁最早的那个，请求照发，限额会被再确认一次。
     */
    fun next(keys: String, providerId: String = "", fallbackKeys: String = ""): String

    /**
     * 把这个 provider 上一次发出去的 key（[next] 记下的 lastUsedAt 最大的那条）隔离到
     * [untilMillis]。调用方不需要知道是哪个 key —— 轮转器自己记着最后一次交给了谁。
     * 默认实现什么都不做，也不会返回 key：不落盘的轮转器没有可记的状态。
     */
    fun quarantine(providerId: String, untilMillis: Long): String? = null

    companion object {
        fun default(): KeyRoulette = DefaultKeyRoulette()

        /**
         * LRU 轮转，持久化存储到 cacheDir/lru_key_roulette.json
         * 通过 providerId 区分同类型的多个 provider 实例，在 next() 调用时传入
         */
        fun lru(context: Context): KeyRoulette = LruKeyRoulette(context.cacheDir)

        /** 指定缓存目录和时钟的版本，测试用。 */
        internal fun lru(cacheDir: File, now: () -> Long = System::currentTimeMillis): KeyRoulette =
            LruKeyRoulette(cacheDir, now)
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

private const val EXPIRE_DURATION_MS = 24 * 60 * 60 * 1000L // 1 天

// 全局文件锁，防止多个 provider 实例并发读写同一文件
private object LruFileLock

// 文件结构: Map<providerId, Map<apiKey, KeyEntry>>
// 这个文件是缓存，不是数据：格式变了旧文件解析失败会回退成空表，只丢轮转顺序，不影响正确性。
@Serializable
private data class KeyEntry(
    val lastUsedAt: Long = 0L,
    // 隔离到这个时间点；null = 正常
    val quarantinedUntil: Long? = null,
)

private typealias LruCache = Map<String, Map<String, KeyEntry>>

private class LruKeyRoulette(
    private val cacheDir: File,
    private val now: () -> Long = System::currentTimeMillis,
) : KeyRoulette {

    override fun next(keys: String, providerId: String, fallbackKeys: String): String {
        val pool = (splitKey(keys) + splitKey(fallbackKeys)).distinct()
        if (pool.isEmpty()) return keys

        synchronized(LruFileLock) {
            val current = now()
            val allCache = loadCache().toMutableMap()

            // 取本 provider 的记录，只保留当前 key 池里的
            val providerCache = (allCache[providerId] ?: emptyMap())
                .filterKeys { it in pool }
                .toMutableMap()

            // 隔离中的 key 先跳过；全都在隔离时取解禁最早的那个，请求照发
            val healthy = pool.filter { key ->
                val until = providerCache[key]?.quarantinedUntil
                until == null || until <= current
            }
            val selected = if (healthy.isNotEmpty()) {
                // 优先选从未使用过的，否则选最久没用的：a → b → c → a 就是这么转的
                healthy.firstOrNull { it !in providerCache }
                    ?: healthy.minByOrNull { providerCache[it]?.lastUsedAt ?: 0L }!!
            } else {
                pool.minByOrNull { providerCache[it]?.quarantinedUntil ?: Long.MAX_VALUE }!!
            }

            providerCache[selected] = (providerCache[selected] ?: KeyEntry()).copy(lastUsedAt = current)
            allCache[providerId] = providerCache

            // 清理整个 provider 条目均已过期的记录；隔离期还没结束的不算过期
            allCache.entries.removeIf { (id, cache) ->
                id != providerId && cache.values.all {
                    current - it.lastUsedAt >= EXPIRE_DURATION_MS && (it.quarantinedUntil ?: 0L) <= current
                }
            }

            saveCache(allCache)
            return selected
        }
    }

    override fun quarantine(providerId: String, untilMillis: Long): String? {
        synchronized(LruFileLock) {
            val allCache = loadCache().toMutableMap()
            val providerCache = (allCache[providerId] ?: return null).toMutableMap()
            val lastPicked = providerCache.maxByOrNull { it.value.lastUsedAt }?.key ?: return null
            providerCache[lastPicked] = providerCache.getValue(lastPicked)
                .copy(quarantinedUntil = untilMillis)
            allCache[providerId] = providerCache
            saveCache(allCache)
            return lastPicked
        }
    }

    private fun loadCache(): LruCache {
        return try {
            val file = File(cacheDir, LRU_CACHE_FILE)
            if (!file.exists()) return emptyMap()
            Json.decodeFromString(file.readText())
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveCache(cache: LruCache) {
        try {
            File(cacheDir, LRU_CACHE_FILE).writeText(Json.encodeToString(cache))
        } catch (_: Exception) {
        }
    }
}
