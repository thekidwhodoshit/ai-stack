package org.searchmob.engine.adapters

import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import org.searchmob.engine.EngineContext
import org.searchmob.engine.EngineResultItem
import org.searchmob.engine.HttpEngineAdapter
import org.searchmob.engine.SearchCategory
import org.searchmob.engine.SearchQuery
import java.net.URLEncoder
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * AIStack addition — not upstream SearchMob (which at e9ee5a4 ships no Google adapter; google.com
 * web search serves a JS-only shell to non-JS clients, so this uses Google's free RSS news search).
 *
 * Google News RSS: GET news.google.com/rss/search?q=... — no key, returns <item> entries with
 * title, link (a news.google.com redirect URL), pubDate (RFC-1123) and a description holding the
 * source name.
 */
class GoogleNewsAdapter(
    private val baseUrl: String = "https://news.google.com",
) : HttpEngineAdapter() {
    override val id = "google-news"
    override val displayName = "Google News"
    override val categories = setOf(SearchCategory.GENERAL)

    override fun buildRequest(
        query: SearchQuery,
        ctx: EngineContext,
    ): Request {
        val url = "$baseUrl/rss/search?q=${URLEncoder.encode(query.terms, "UTF-8")}" +
            "&hl=en-US&gl=US&ceid=US:en"
        return Request.Builder().url(url).get().build()
    }

    override fun parse(body: String): List<EngineResultItem> {
        val doc = Jsoup.parse(body, baseUrl, Parser.xmlParser())
        return doc.select("item").mapIndexedNotNull { index, item ->
            val title = item.selectFirst("title")?.text()?.trim().orEmpty()
            val url = item.selectFirst("link")?.text()?.trim().orEmpty()
            if (title.isBlank() || url.isBlank()) return@mapIndexedNotNull null
            val description = item.selectFirst("description")?.text()
                ?.let { Jsoup.parse(it).text() }
                ?.trim()
                .orEmpty()
            val published = item.selectFirst("pubDate")?.text()?.trim()
                ?.let { runCatching { ZonedDateTime.parse(it, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli() }.getOrNull() }
            EngineResultItem(
                title = title,
                url = url,
                snippet = description,
                engineId = id,
                position = index,
                publishedMillis = published,
            )
        }
    }
}
