package me.rerere.search

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import me.rerere.ai.core.InputSchema
import me.rerere.common.android.Log
import org.searchmob.engine.EngineConfig
import org.searchmob.engine.EngineRegistry
import org.searchmob.engine.MetaSearchResultProvider
import org.searchmob.engine.adapters.BraveApiAdapter
import org.searchmob.engine.adapters.DuckDuckGoAdapter
import org.searchmob.engine.adapters.KagiApiAdapter
import org.searchmob.engine.adapters.MarginaliaAdapter
import org.searchmob.engine.adapters.MojeekAdapter
import org.searchmob.engine.adapters.MojeekApiAdapter
import org.searchmob.engine.adapters.MwmblAdapter
import org.searchmob.engine.adapters.WikipediaAdapter
import org.searchmob.engine.http.HttpClientFactory
import org.searchmob.engine.read.PageReader
import org.searchmob.engine.sort.SortMode
import org.searchmob.engine.vertical.Vertical
import java.time.Instant
import java.time.ZoneOffset

private const val TAG = "SearchMobService"

/**
 * SearchMob 的定位搜索：把 vendored 的 SearchMob 引擎（`:searchmob` 模块，org.searchmob.*）接到
 * RikkaHub 的 [SearchService] 上（rikkahub/SEARCHMOB-PLAN.md）。
 *
 * 免费引擎（DuckDuckGo / Mojeek / Wikipedia / Marginalia / Mwmbl）默认全开；带 API key 的
 * （Brave / Kagi / Mojeek API）填了 key 才启用，并顶替自己的免费抓取版。合并、去重、排序
 * （RRF + relevance + freshness）和 Google-fu 操作符都走引擎自己的实现。
 */
object SearchMobService : SearchService<SearchServiceOptions.SearchMobOptions> {
    override val name: String = "SearchMob"

    // 引擎的客户端带 PrivacyInterceptor（去 cookie/referer、轮换 UA）、禁 https→http 跳转和整调用
    // 超时；全进程共用一个。Politeness.SHARED 也是进程级的，注册表每次搜索重建不会重置限速。
    private val httpClient by lazy { HttpClientFactory.create() }

    private val engines = listOf(
        DuckDuckGoAdapter(),
        MojeekAdapter(),
        WikipediaAdapter(),
        MarginaliaAdapter(),
        MwmblAdapter(),
        BraveApiAdapter(),
        KagiApiAdapter(),
        MojeekApiAdapter(),
    )

    @Composable
    override fun Description() {
        Text(stringResource(R.string.searchmob_desc_1))
        Text(stringResource(R.string.searchmob_desc_2))
    }

    override fun parameters(options: SearchServiceOptions.SearchMobOptions): InputSchema? =
        InputSchema.Obj(
            properties = buildJsonObject {
                put(
                    "query",
                    buildJsonObject {
                        put("type", "string")
                        put("description", SEARCH_QUERY_DESCRIPTION)
                    }
                )
            },
            required = listOf("query")
        )

    override fun scrapingParameters(options: SearchServiceOptions.SearchMobOptions): InputSchema? =
        InputSchema.Obj(
            properties = buildJsonObject {
                put(
                    "url",
                    buildJsonObject {
                        put("type", "string")
                        put("description", "url to scrape")
                    }
                )
            },
            required = listOf("url")
        )

    override suspend fun search(
        params: JsonObject,
        commonOptions: SearchCommonOptions,
        serviceOptions: SearchServiceOptions.SearchMobOptions
    ): Result<SearchResult> = withContext(Dispatchers.IO) {
        runCatching {
            val query = params["query"]?.jsonPrimitive?.content ?: error("query is required")
            val provider = MetaSearchResultProvider(
                registry = EngineRegistry(adapters = engines, configs = engineConfigs(serviceOptions)),
                httpClient = httpClient,
            )
            val outcome = provider.searchWithCorrection(
                query = query,
                sortMode = SortMode.FRESH_RELEVANT,
                vertical = Vertical.WEB,
                personalize = false,
            )
            val items = outcome.results
                .take(commonOptions.resultSize)
                .map { result ->
                    SearchResult.SearchResultItem(
                        title = result.title,
                        url = result.url,
                        text = result.snippet,
                        publishedDate = result.publishedMillis?.let { millis ->
                            Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
                        },
                    )
                }
            Log.i(
                TAG,
                "search: ${outcome.results.size} results for \"$query\" (" +
                    outcome.engineStatus.joinToString { "${it.name}=${it.status}" } + ")"
            )
            SearchResult(items = items)
        }
    }

    override suspend fun scrape(
        params: JsonObject,
        commonOptions: SearchCommonOptions,
        serviceOptions: SearchServiceOptions.SearchMobOptions
    ): Result<ScrapedResult> = withContext(Dispatchers.IO) {
        runCatching {
            val url = params["url"]?.jsonPrimitive?.content ?: error("url is required")
            val page = PageReader.read(httpClient, url)
            ScrapedResult(
                urls = listOf(
                    ScrapedResultUrl(
                        url = url,
                        content = page.content,
                        metadata = ScrapedResultMetadata(
                            title = page.title,
                            description = page.description,
                        ),
                    )
                )
            )
        }
    }

    private fun engineConfigs(options: SearchServiceOptions.SearchMobOptions): Map<String, EngineConfig> {
        val keys = mapOf(
            "brave-api" to options.braveApiKey,
            "kagi-api" to options.kagiApiKey,
            "mojeek-api" to options.mojeekApiKey,
        )
        return engines.associate { adapter ->
            val apiKey = keys[adapter.id]?.trim()?.ifBlank { null }
            adapter.id to EngineConfig(
                engineId = adapter.id,
                enabled = !adapter.requiresApiKey || apiKey != null,
                apiKey = apiKey,
            )
        }
    }
}
