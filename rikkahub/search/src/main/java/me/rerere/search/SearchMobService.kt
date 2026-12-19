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
import org.searchmob.engine.adapters.DuckDuckGoAdapter
import org.searchmob.engine.adapters.GoogleNewsAdapter
import org.searchmob.engine.adapters.HackerNewsAdapter
import org.searchmob.engine.adapters.KeenableAdapter
import org.searchmob.engine.adapters.MarginaliaAdapter
import org.searchmob.engine.adapters.MojeekAdapter
import org.searchmob.engine.adapters.MwmblAdapter
import org.searchmob.engine.adapters.ParallelAdapter
import org.searchmob.engine.adapters.WibyAdapter
import org.searchmob.engine.adapters.WikipediaAdapter
import org.searchmob.engine.adapters.YouComAdapter
import org.searchmob.engine.aggregate.EngineStatus
import org.searchmob.engine.bang.Bangs
import org.searchmob.engine.correct.AssetDictionaryLoader
import org.searchmob.engine.correct.OnDeviceSpellCorrector
import org.searchmob.engine.correct.SpellCorrector
import org.searchmob.engine.http.HttpClientFactory
import org.searchmob.engine.instant.InstantAnswer
import org.searchmob.engine.instant.InstantAnswers
import org.searchmob.engine.rank.AiSlopBlocklistLoader
import org.searchmob.engine.read.PageReader
import org.searchmob.engine.sort.SortMode
import org.searchmob.engine.summary.WikiSummary
import org.searchmob.engine.summary.WikiSummaryProvider
import org.searchmob.engine.vertical.Vertical
import org.searchmob.server.SearchResult as MobSearchResult
import java.time.Instant
import java.time.ZoneOffset

private const val TAG = "SearchMobService"

/** One engine SearchMob can query, as listed by the settings page's per-engine toggles. */
data class SearchMobEngineChoice(
    val id: String,
    val displayName: String,
)

/**
 * SearchMob 的定位搜索：把 vendored 的 SearchMob 引擎（`:searchmob` 模块，org.searchmob.*）接到
 * RikkaHub 的 [SearchService] 上（rikkahub/SEARCHMOB-PLAN.md）。
 *
 * 只用 SearchMob 本来就自带的免费引擎（DuckDuckGo / Mojeek / Wikipedia / Marginalia / Mwmbl），
 * 不需要任何 API key。合并、去重、排序（RRF + relevance + freshness）和 Google-fu 操作符都走
 * 引擎自己的实现。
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
        KeenableAdapter(),
        ParallelAdapter(),
        GoogleNewsAdapter(),
        HackerNewsAdapter(),
        WibyAdapter(),
        YouComAdapter(),
    )

    /** The engines the SearchMob settings page offers a toggle per engine for. */
    val engineChoices: List<SearchMobEngineChoice> =
        engines.map { SearchMobEngineChoice(it.id, it.displayName) }

    // Contextual Wikipedia summary for entity-like queries: runs concurrently with the engine
    // fan-out (adds no latency), fails soft to null.
    private val summaryProvider by lazy { WikiSummaryProvider(httpClient) }

    // Bundled AI-slop / low-quality domain blocklist (gzip asset in the :searchmob module). The
    // loader reads the asset on the first search whose mode is not "off" and caches the set.
    private val slopLoader by lazy {
        SearchService.appContext?.let { context -> AiSlopBlocklistLoader(context = context) }
    }

    // Offline spell corrector: the bundled dictionary (gzip asset, ~60k weighted words + phonetic
    // index) is built once off the main thread and cached; no suggestion comes until it's loaded.
    private val dictionaryLoader by lazy {
        SearchService.appContext?.let { context -> AssetDictionaryLoader(context = context) }
    }
    private val spellCorrector: SpellCorrector by lazy {
        OnDeviceSpellCorrector(dictionary = { dictionaryLoader?.current() })
    }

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
            // On-device instant answers (calculator, unit/base conversion, percentage) and
            // DuckDuckGo-style !bangs are pure string work and resolve before any engine is hit.
            val instant = InstantAnswers.answer(query)
            if (instant != null) {
                Log.i(
                    TAG,
                    "search: instant answer for \"$query\": ${instant.expression} = ${instant.result}"
                )
                return@runCatching SearchResult(answer = instantAnswerText(instant), items = emptyList())
            }
            val bang = Bangs.resolve(query)
            if (bang != null) {
                Log.i(TAG, "search: bang !${bang.bang.tag} for \"$query\" -> ${bang.url}")
                return@runCatching SearchResult(items = listOf(bangItem(bang)))
            }
            val disabled = serviceOptions.disabledEngines
            require(engines.any { it.id !in disabled }) {
                "All SearchMob engines are switched off; enable at least one in the SearchMob settings"
            }
            // First search after process start builds the correction dictionary (~60k words) on this
            // IO dispatcher and caches it; the corrector yields no suggestion until then.
            val loader = dictionaryLoader
            if (loader != null && loader.current() == null) {
                runCatching { loader.load() }.onFailure { error ->
                    Log.w(TAG, "search: correction dictionary failed to load: ${error.message}")
                }
            }
            val provider = MetaSearchResultProvider(
                registry = EngineRegistry(
                    adapters = engines,
                    configs = engines.associate { adapter ->
                        adapter.id to EngineConfig(adapter.id, enabled = adapter.id !in disabled)
                    },
                ),
                httpClient = httpClient,
                corrector = spellCorrector,
                summaryFetcher = { summaryQuery -> summaryProvider.fetch(summaryQuery) },
                slopDomains = { slopLoader?.load() ?: emptySet() },
                aiSlopMode = { serviceOptions.aiSlopMode },
                rankingRules = { serviceOptions.rankingRules },
            )
            val outcome = provider.searchWithCorrection(
                query = query,
                sortMode = SortMode.fromValue(serviceOptions.sortMode),
                vertical = Vertical.fromValue(serviceOptions.vertical),
                personalize = false,
            )
            val contributing = outcome.engineStatus
                .filter { it.status == EngineStatus.CONTRIBUTED }
                .map { it.name }
            val deduped = collapseTitleDuplicates(outcome.results)
            val shaped = applyEngineFloor(deduped, commonOptions.resultSize, contributing)
            val items = shaped.map { candidate ->
                SearchResult.SearchResultItem(
                    title = candidate.title,
                    url = candidate.url,
                    text = candidate.snippet,
                    publishedDate = candidate.publishedMillis?.let { millis ->
                        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
                    },
                )
            }
            val head = deduped.take(commonOptions.resultSize.coerceAtLeast(0))
            val collapsed = outcome.results.size - deduped.size
            val floored = shaped.count { it !in head }
            Log.i(
                TAG,
                "search: ${shaped.size}/${outcome.results.size} results for \"$query\"" +
                    (if (collapsed > 0) " collapsed=$collapsed" else "") +
                    (if (floored > 0) " floored=$floored" else "") +
                    (if (outcome.didYouMean != null) " didYouMean=\"${outcome.didYouMean}\"" else "") +
                    (if (outcome.showingResultsFor != null) " showingResultsFor=\"${outcome.showingResultsFor}\"" else "") +
                    " (" + outcome.engineStatus.joinToString { "${it.name}=${it.status}" } + ")"
            )
            val answer = buildList {
                outcome.showingResultsFor?.let { add("Showing results for **$it**") }
                outcome.summary?.let { add(wikiAnswer(it)) }
                if (outcome.showingResultsFor == null) {
                    outcome.didYouMean?.let { add("Did you mean **$it**?") }
                }
            }.joinToString("\n\n").ifBlank { null }
            SearchResult(
                answer = answer,
                items = items,
            )
        }
    }

    override suspend fun scrape(
        params: JsonObject,
        commonOptions: SearchCommonOptions,
        serviceOptions: SearchServiceOptions.SearchMobOptions
    ): Result<ScrapedResult> = withContext(Dispatchers.IO) {
        runCatching {
            val url = params["url"]?.jsonPrimitive?.content ?: error("url is required")
            val page = PageReader.read(httpClient, url, maxContentChars = commonOptions.scrapeContentLength)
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

    /**
     * Folds results whose titles are the same once case and punctuation are ignored into the first
     * (best-ranked) one. The aggregator already merges equal URLs, but Google News links are opaque
     * redirect URLs, so the same story arrives twice when another engine returns the publisher link.
     * The folded copies' engines are kept on the surviving candidate, so a repeat still counts as
     * evidence the result is a good one for [applyEngineFloor].
     */
    private fun collapseTitleDuplicates(results: List<MobSearchResult>): List<Candidate> {
        val kept = ArrayList<Candidate>()
        val byTitle = HashMap<String, Candidate>()
        for (result in results) {
            val engines = LinkedHashSet<String>()
            for (id in result.engine.split(",")) {
                val trimmed = id.trim()
                if (trimmed.isNotEmpty()) engines.add(trimmed)
            }
            val key = titleCollapseKey(result.title)
            val existing = key?.let { byTitle[it] }
            if (existing == null) {
                val candidate = Candidate(
                    title = result.title,
                    url = result.url,
                    snippet = result.snippet,
                    engines = engines,
                    copies = 1,
                    publishedMillis = result.publishedMillis,
                )
                kept.add(candidate)
                if (key != null) byTitle[key] = candidate
                continue
            }
            existing.engines.addAll(engines)
            existing.copies += 1
            val candidateDate = result.publishedMillis
            val knownDate = existing.publishedMillis
            if (candidateDate != null && (knownDate == null || candidateDate > knownDate)) {
                existing.publishedMillis = candidateDate
            }
            // The publisher link beats a Google News redirect URL in the kept slot.
            if (isGoogleNewsRedirect(existing.url) && !isGoogleNewsRedirect(result.url)) {
                existing.title = result.title
                existing.url = result.url
                existing.snippet = result.snippet
            } else if (existing.snippet.isBlank() && result.snippet.isNotBlank()) {
                existing.snippet = result.snippet
            }
        }
        return kept
    }

    /** Case- and punctuation-insensitive title key, or null when the title is too short to trust it. */
    private fun titleCollapseKey(title: String): String? {
        val key = buildString {
            for (ch in title.lowercase()) {
                if (ch.isLetterOrDigit()) append(ch)
            }
        }
        return key.takeIf { it.length >= MIN_COLLAPSE_TITLE_KEY }
    }

    private fun isGoogleNewsRedirect(url: String): Boolean =
        url.startsWith("https://news.google.com/rss/articles") ||
            url.startsWith("http://news.google.com/rss/articles")

    /** The Wikipedia summary as the result's answer text: title + description, extract, link. */
    private fun wikiAnswer(summary: WikiSummary): String =
        buildString {
            append("**").append(summary.title).append("**")
            if (summary.description.isNotBlank()) append(" — ").append(summary.description)
            append("\n\n").append(summary.extract)
            if (summary.url.isNotBlank()) append("\n\n").append(summary.url)
        }

    /** An on-device instant answer as the result's answer text: expression = value. */
    private fun instantAnswerText(answer: InstantAnswer): String =
        "**${answer.expression}** = ${answer.result}"

    /** A resolved !bang as a single result item pointing at the destination's own search. */
    private fun bangItem(redirect: Bangs.Redirect): SearchResult.SearchResultItem =
        SearchResult.SearchResultItem(
            title = buildString {
                append(redirect.bang.label)
                if (redirect.terms.isNotBlank()) append(": ").append(redirect.terms)
            },
            url = redirect.url,
            text = "!${redirect.bang.tag} -> ${redirect.bang.label}",
        )

    /**
     * Makes sure every engine that contributed a result is represented in the visible [resultSize]
     * when there is room: the top [resultSize] by rank stay, and each contributing engine missing
     * from that cut brings in its own best result by replacing the lowest-ranked item that is
     * neither corroborated (a repeat — several engines or collapsed copies back it, so it stays)
     * nor the last representative of another engine. Output is in rank order.
     */
    private fun applyEngineFloor(
        candidates: List<Candidate>,
        resultSize: Int,
        contributingEngines: List<String>,
    ): List<Candidate> {
        if (resultSize <= 0) return emptyList()
        if (candidates.size <= resultSize) return candidates
        val selected = candidates.take(resultSize).toMutableList()
        for (engine in contributingEngines) {
            if (selected.any { engine in it.engines }) continue
            // An engine without a slot: prefer its result that another engine also returned (or that
            // the title collapse repeated) — a repeat is evidence the result is a good one.
            val candidate = candidates.firstOrNull { engine in it.engines && it.corroborated }
                ?: candidates.firstOrNull { engine in it.engines }
                ?: continue
            val victim = selected.lastOrNull { item ->
                !item.corroborated &&
                    selected.any { other -> other !== item && item.engines.all { e -> e in other.engines } }
            } ?: continue
            selected.remove(victim)
            selected.add(candidate)
        }
        return selected.sortedBy { candidates.indexOf(it) }
    }

    /** A ranked SearchMob result after URL dedup, tracking which engines back it and its repeats. */
    private class Candidate(
        var title: String,
        var url: String,
        var snippet: String,
        val engines: LinkedHashSet<String>,
        var copies: Int,
        var publishedMillis: Long?,
    ) {
        /** More than one engine row backs this result: per-engine consensus or a title collapse. */
        val corroborated: Boolean
            get() = copies > 1 || engines.size > 1
    }

    private const val MIN_COLLAPSE_TITLE_KEY = 20
}
