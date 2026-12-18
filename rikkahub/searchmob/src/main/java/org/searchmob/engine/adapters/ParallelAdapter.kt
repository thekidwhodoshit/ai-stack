package org.searchmob.engine.adapters

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.searchmob.engine.EngineAdapter
import org.searchmob.engine.EngineContext
import org.searchmob.engine.EngineResult
import org.searchmob.engine.EngineResultItem
import org.searchmob.engine.SearchCategory
import org.searchmob.engine.SearchQuery
import org.searchmob.engine.http.UserAgents
import java.time.Instant

/**
 * AIStack addition — not upstream SearchMob (which at e9ee5a4 ships no Parallel adapter).
 *
 * Parallel's keyless Search MCP (https://search.parallel.ai/mcp, anonymous free tier, fast mode):
 * a Streamable-HTTP JSON-RPC endpoint with the `web_search` tool. One search is initialize (the
 * response carries the mcp-session-id), notifications/initialized, then tools/call; the tool
 * result is a JSON string in `result.content[0].text` with
 * `{ results: [{ url, title, publish_date, excerpts }] }`. Fail-soft like every adapter.
 */
class ParallelAdapter(
    private val endpoint: String = "https://search.parallel.ai/mcp",
) : EngineAdapter {
    override val id = "parallel"
    override val displayName = "Parallel"
    override val categories = setOf(SearchCategory.GENERAL)

    override suspend fun search(
        query: SearchQuery,
        ctx: EngineContext,
    ): EngineResult = withContext(Dispatchers.IO) {
        try {
            val sessionId = initialize(ctx.httpClient)
            notifyInitialized(ctx.httpClient, sessionId)
            val result = callTool(ctx.httpClient, sessionId, query.terms)
            EngineResult.Success(parse(result), correction = null)
        } catch (e: Exception) {
            EngineResult.Failure(e.message ?: "error", e)
        }
    }

    private fun initialize(client: OkHttpClient): String {
        val body = buildJsonObject {
            put("jsonrpc", "2.0")
            put("id", 1)
            put("method", "initialize")
            put(
                "params",
                buildJsonObject {
                    put("protocolVersion", "2025-03-26")
                    put("capabilities", buildJsonObject { })
                    put(
                        "clientInfo",
                        buildJsonObject {
                            put("name", "AIStack")
                            put("version", "1")
                        }
                    )
                }
            )
        }.toString()
        client.newCall(postRequest(body)).execute().use { response ->
            check(response.isSuccessful) { "initialize HTTP ${response.code}" }
            return response.header("mcp-session-id")
                ?: error("no mcp-session-id in the initialize response")
        }
    }

    private fun notifyInitialized(client: OkHttpClient, sessionId: String) {
        val body = buildJsonObject {
            put("jsonrpc", "2.0")
            put("method", "notifications/initialized")
        }.toString()
        client.newCall(postRequest(body, sessionId)).execute().use { response ->
            check(response.isSuccessful) { "notifications/initialized HTTP ${response.code}" }
        }
    }

    private fun callTool(client: OkHttpClient, sessionId: String, query: String): String {
        val body = buildJsonObject {
            put("jsonrpc", "2.0")
            put("id", 2)
            put("method", "tools/call")
            put(
                "params",
                buildJsonObject {
                    put("name", "web_search")
                    put(
                        "arguments",
                        buildJsonObject {
                            put("objective", query)
                            put("search_queries", JsonArray(listOf(JsonPrimitive(query))))
                        }
                    )
                }
            )
        }.toString()
        client.newCall(postRequest(body, sessionId)).execute().use { response ->
            check(response.isSuccessful) { "web_search HTTP ${response.code}" }
            return response.body.string()
        }
    }

    private fun postRequest(body: String, sessionId: String? = null): Request {
        val builder = Request.Builder()
            .url(endpoint)
            .header("User-Agent", UserAgents.random())
            .header("Accept", "application/json, text/event-stream")
            .post(body.toRequestBody(JSON_MEDIA_TYPE))
        if (sessionId != null) builder.header("Mcp-Session-Id", sessionId)
        return builder.build()
    }

    private fun parse(responseBody: String): List<EngineResultItem> {
        val root = runCatching { json.parseToJsonElement(responseBody).jsonObject }.getOrNull()
            ?: return emptyList()
        val text = root["result"]?.jsonObject?.get("content")?.jsonArray?.firstOrNull()
            ?.jsonObject?.get("text")?.jsonPrimitive?.contentOrNull
            ?: return emptyList()
        val results = runCatching {
            json.parseToJsonElement(text).jsonObject["results"]?.jsonArray
        }.getOrNull() ?: return emptyList()
        return results.mapIndexedNotNull { index, element ->
            val obj = element as? JsonObject ?: return@mapIndexedNotNull null
            val title = obj["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            val url = obj["url"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (title.isBlank() || url.isBlank()) return@mapIndexedNotNull null
            val excerpts = obj["excerpts"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                ?.joinToString("\n\n")
                ?.trim()
                .orEmpty()
            val published = obj["publish_date"]?.jsonPrimitive?.contentOrNull
                ?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
            EngineResultItem(
                title = title,
                url = url,
                snippet = excerpts.take(MAX_SNIPPET_CHARS),
                engineId = id,
                position = index,
                publishedMillis = published,
            )
        }
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
        val json = Json { ignoreUnknownKeys = true }
        const val MAX_SNIPPET_CHARS = 1200
    }
}
