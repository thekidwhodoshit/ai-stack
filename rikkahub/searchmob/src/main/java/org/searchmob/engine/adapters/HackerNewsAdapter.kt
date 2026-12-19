package org.searchmob.engine.adapters

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.Request
import org.jsoup.Jsoup
import org.searchmob.engine.EngineContext
import org.searchmob.engine.EngineResultItem
import org.searchmob.engine.HttpEngineAdapter
import org.searchmob.engine.SearchCategory
import org.searchmob.engine.SearchQuery
import java.net.URLEncoder

/**
 * AIStack addition — not upstream SearchMob (which at e9ee5a4 ships no Hacker News adapter).
 *
 * Hacker News search via the free Algolia API (hn.algolia.com/api/v1/search?query=...&tags=story),
 * no key. A story's URL is the submitted link; text posts fall back to the HN item page. The
 * snippet is the story's points/comments/author line.
 */
class HackerNewsAdapter(
    private val baseUrl: String = "https://hn.algolia.com",
) : HttpEngineAdapter() {
    override val id = "hackernews"
    override val displayName = "Hacker News"
    override val categories = setOf(SearchCategory.GENERAL)
    override val supportsSiteOperators = false

    override fun buildRequest(
        query: SearchQuery,
        ctx: EngineContext,
    ): Request {
        val url = "$baseUrl/api/v1/search?query=${URLEncoder.encode(query.unscopedTerms, "UTF-8")}" +
            "&tags=story&hitsPerPage=20"
        return Request.Builder().url(url).get().build()
    }

    override fun parse(body: String): List<EngineResultItem> {
        val hits = runCatching {
            json.parseToJsonElement(body).jsonObject["hits"]?.jsonArray
        }.getOrNull() ?: return emptyList()
        return hits.mapIndexedNotNull { index, element ->
            val obj = element as? JsonObject ?: return@mapIndexedNotNull null
            // Algolia may hand back <em> highlight tags in the title; keep the plain text.
            val title = Jsoup.parse(obj["title"]?.jsonPrimitive?.contentOrNull.orEmpty()).text().trim()
            if (title.isBlank()) return@mapIndexedNotNull null
            val objectId = obj["objectID"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            val url = obj["url"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotBlank() }
                ?: if (objectId.isNotBlank()) "https://news.ycombinator.com/item?id=$objectId" else return@mapIndexedNotNull null
            val author = obj["author"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            val points = obj["points"]?.jsonPrimitive?.longOrNull ?: 0L
            val comments = obj["num_comments"]?.jsonPrimitive?.longOrNull ?: 0L
            val snippet = buildString {
                if (author.isNotBlank()) append("by $author · ")
                append("$points points · $comments comments")
            }
            val published = obj["created_at_i"]?.jsonPrimitive?.longOrNull?.times(1000L)
            EngineResultItem(
                title = title,
                url = url,
                snippet = snippet,
                engineId = id,
                position = index,
                publishedMillis = published,
            )
        }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
