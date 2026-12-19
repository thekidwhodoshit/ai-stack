package org.searchmob.engine.adapters

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request
import org.searchmob.engine.EngineContext
import org.searchmob.engine.EngineResultItem
import org.searchmob.engine.HttpEngineAdapter
import org.searchmob.engine.SearchCategory
import org.searchmob.engine.SearchQuery
import java.net.URLEncoder

/**
 * AIStack addition — not upstream SearchMob (which at e9ee5a4 ships no Wiby adapter).
 *
 * Wiby's JSON endpoint (wiby.me/json/?q=...), no key: a small hand-curated index of the "small
 * web" — a few results, not general-web coverage, but it surfaces pages the big indexes do not.
 */
class WibyAdapter(
    private val baseUrl: String = "https://wiby.me",
) : HttpEngineAdapter() {
    override val id = "wiby"
    override val displayName = "Wiby"
    override val categories = setOf(SearchCategory.GENERAL)
    override val supportsSiteOperators = false

    override fun buildRequest(
        query: SearchQuery,
        ctx: EngineContext,
    ): Request {
        val url = "$baseUrl/json/?q=${URLEncoder.encode(query.unscopedTerms, "UTF-8")}"
        return Request.Builder().url(url).get().build()
    }

    override fun parse(body: String): List<EngineResultItem> {
        val entries = runCatching {
            json.parseToJsonElement(body).jsonArray
        }.getOrNull() ?: return emptyList()
        return entries.mapIndexedNotNull { index, element ->
            val obj = element as? JsonObject ?: return@mapIndexedNotNull null
            val title = obj["Title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            val url = obj["URL"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (title.isBlank() || url.isBlank()) return@mapIndexedNotNull null
            val snippet = obj["Snippet"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                .ifBlank { obj["Description"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty() }
            EngineResultItem(
                title = title,
                url = url,
                snippet = snippet,
                engineId = id,
                position = index,
            )
        }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
