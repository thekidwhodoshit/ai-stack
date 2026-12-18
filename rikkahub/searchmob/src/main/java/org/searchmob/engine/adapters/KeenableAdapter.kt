package org.searchmob.engine.adapters

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.searchmob.engine.EngineContext
import org.searchmob.engine.EngineResultItem
import org.searchmob.engine.HttpEngineAdapter
import org.searchmob.engine.SearchCategory
import org.searchmob.engine.SearchQuery
import java.time.Instant

/**
 * AIStack addition — not upstream SearchMob (which at e9ee5a4 ships no Keenable adapter).
 *
 * Keenable's keyless public endpoint: POST /v1/search/public with an X-Keenable-Title header and
 * `{ "query": ... }`, no API key. Its own crawler/index; results carry title, url, snippet and
 * `published_at` (ISO-8601). Rate-limited per IP without a key. The docs say snippet defaults run
 * to thousands of characters, so the request caps them with `snippet_max_length`.
 */
class KeenableAdapter(
    private val baseUrl: String = "https://api.keenable.ai",
    private val snippetMaxLength: Int = 400,
) : HttpEngineAdapter() {
    override val id = "keenable"
    override val displayName = "Keenable"
    override val categories = setOf(SearchCategory.GENERAL)

    override fun buildRequest(
        query: SearchQuery,
        ctx: EngineContext,
    ): Request {
        val body = buildJsonObject {
            put("query", query.terms)
            put("max_results", 10)
            put("snippet_max_length", snippetMaxLength)
        }.toString()
        return Request.Builder()
            .url("$baseUrl/v1/search/public")
            .header("X-Keenable-Title", "AIStack")
            .post(body.toRequestBody(JSON_MEDIA_TYPE))
            .build()
    }

    override fun parse(body: String): List<EngineResultItem> {
        val results = runCatching {
            json.parseToJsonElement(body).jsonObject["results"]?.jsonArray
        }.getOrNull() ?: return emptyList()
        return results.mapIndexedNotNull { index, element ->
            val obj = element as? JsonObject ?: return@mapIndexedNotNull null
            val title = obj["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            val url = obj["url"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (title.isBlank() || url.isBlank()) return@mapIndexedNotNull null
            val snippet = obj["snippet"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                .ifBlank { obj["description"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty() }
            val published = obj["published_at"]?.jsonPrimitive?.contentOrNull
                ?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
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
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
        val json = Json { ignoreUnknownKeys = true }
    }
}
