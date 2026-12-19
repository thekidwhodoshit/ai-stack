package org.searchmob.engine.adapters

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.searchmob.engine.EngineAdapter
import org.searchmob.engine.EngineContext
import org.searchmob.engine.EngineResult
import org.searchmob.engine.EngineResultItem
import org.searchmob.engine.SearchCategory
import org.searchmob.engine.SearchQuery
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * AIStack addition — not upstream SearchMob (which at e9ee5a4 ships no You.com adapter).
 *
 * You.com's keyless free-tier MCP (https://api.you.com/mcp/free, no key, 100 queries/day per IP):
 * a stateless Streamable-HTTP JSON-RPC endpoint — a single `tools/call` for `you-search` works
 * without an initialize/session handshake. The reply is either `application/json` or
 * `text/event-stream` (SSE `data:` lines carrying the JSON-RPC message); the payload sits in
 * `result.structuredContent` (or, as fallback, a JSON string in `result.content[0].text`) as
 * `{ metadata, results: { web: [...], news: [...], knowledge: [...] } }`. Web rows carry `url`,
 * `title`, `description`, `snippets[]` and `page_age`. Fail-soft like every adapter.
 */
class YouComAdapter(
    private val endpoint: String = "https://api.you.com/mcp/free",
    private val count: Int = 10,
) : EngineAdapter {
    override val id = "youcom"
    override val displayName = "You.com"

    override val categories = setOf(SearchCategory.GENERAL)

    override suspend fun search(
        query: SearchQuery,
        ctx: EngineContext,
    ): EngineResult = withContext(Dispatchers.IO) {
        try {
            EngineResult.Success(parse(call(ctx, query.terms)), correction = null)
        } catch (e: Exception) {
            EngineResult.Failure(e.message ?: "error", e)
        }
    }

    private fun call(ctx: EngineContext, terms: String): String {
        val body = buildJsonObject {
            put("jsonrpc", "2.0")
            put("id", 1)
            put("method", "tools/call")
            put(
                "params",
                buildJsonObject {
                    put("name", "you-search")
                    put(
                        "arguments",
                        buildJsonObject {
                            put("query", terms)
                            put("count", count)
                        }
                    )
                }
            )
        }.toString()
        val request = Request.Builder()
            .url(endpoint)
            .header("Accept", "application/json, text/event-stream")
            .post(body.toRequestBody(JSON_MEDIA_TYPE))
            .build()
        ctx.httpClient.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "you-search HTTP ${response.code}" }
            return response.body.string()
        }
    }

    private fun parse(body: String): List<EngineResultItem> {
        val message = findResponse(body) ?: error("you-search: no JSON-RPC response")
        if (message["error"] != null) error("you-search: ${message["error"]}")
        val result = message["result"]?.jsonObject ?: error("you-search: no result")
        val textBlock = result["content"]?.jsonArray?.firstOrNull()
            ?.let { it as? JsonObject }
            ?.get("text")?.jsonPrimitive?.contentOrNull
        if (result["isError"]?.jsonPrimitive?.booleanOrNull == true) {
            error("you-search: ${textBlock ?: "error"}")
        }
        val payload =
            result["structuredContent"]?.jsonObject
                ?: textBlock?.let { runCatching { json.parseToJsonElement(it).jsonObject }.getOrNull() }
                ?: return emptyList()
        val results = payload["results"]?.jsonObject ?: return emptyList()
        val items = ArrayList<EngineResultItem>()
        for (section in listOf("web", "news")) {
            val rows = results[section]?.jsonArray ?: continue
            for (row in rows) {
                val obj = row as? JsonObject ?: continue
                val title = obj["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                val url = obj["url"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                if (title.isBlank() || url.isBlank()) continue
                val snippets = obj["snippets"]?.jsonArray
                    ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                    ?.joinToString("\n\n")
                    ?.trim()
                    .orEmpty()
                val snippet = snippets.ifBlank {
                    obj["description"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                }
                items.add(
                    EngineResultItem(
                        title = title,
                        url = url,
                        snippet = snippet,
                        engineId = id,
                        position = items.size,
                        publishedMillis = parsePageAge(obj["page_age"]?.jsonPrimitive?.contentOrNull),
                    )
                )
            }
        }
        return items
    }

    /** The JSON-RPC response object from a plain JSON body or the SSE stream's `data:` lines. */
    private fun findResponse(body: String): JsonObject? {
        val trimmed = body.trim()
        if (trimmed.startsWith("{")) {
            return runCatching { json.parseToJsonElement(trimmed).jsonObject }.getOrNull()
        }
        for (line in body.lineSequence()) {
            val text = line.trim()
            if (!text.startsWith("data:")) continue
            val data = text.removePrefix("data:").trim()
            if (data.isEmpty() || data == "[DONE]") continue
            val obj = runCatching { json.parseToJsonElement(data).jsonObject }.getOrNull() ?: continue
            if (obj["id"] != null && (obj.containsKey("result") || obj.containsKey("error"))) return obj
        }
        return null
    }

    /** `page_age` is a date string (a full ISO instant or a bare YYYY-MM-DD); anything else is null. */
    private fun parsePageAge(value: String?): Long? {
        val text = value?.trim().orEmpty()
        if (text.isEmpty()) return null
        return runCatching { Instant.parse(text).toEpochMilli() }.getOrNull()
            ?: runCatching {
                LocalDate.parse(text.take(10)).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            }.getOrNull()
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
        val json = Json { ignoreUnknownKeys = true }
    }
}
