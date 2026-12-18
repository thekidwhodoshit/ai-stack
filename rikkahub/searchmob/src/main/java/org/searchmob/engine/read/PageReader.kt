package org.searchmob.engine.read

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.searchmob.engine.MAX_RESPONSE_BYTES
import java.net.InetAddress
import java.net.URI

/** A fetched page's readable text plus the metadata a search result carries. */
data class PageContent(
    val title: String?,
    val description: String?,
    val content: String,
)

/**
 * AIStack addition (not upstream SearchMob): the page-read path behind the app search provider's
 * `scrape_web` tool. It lives here, next to the engine's hardened HTTP client, instead of an
 * app-side scraper (rikkahub/SEARCHMOB-PLAN.md: the page-read capability is fixed in SearchMob,
 * exposed through the app's provider).
 *
 * Refuses private/loopback/link-local targets before sending (SSRF guard), reads at most
 * [MAX_RESPONSE_BYTES], only parses text/html and text/plain, extracts the body text with jsoup
 * and caps the returned content at [maxContentChars] characters (0 = no limit).
 */
object PageReader {
    private const val MAX_CONTENT_CHARS = 20_000

    suspend fun read(
        client: OkHttpClient,
        url: String,
        maxContentChars: Int = MAX_CONTENT_CHARS,
    ): PageContent = withContext(Dispatchers.IO) {
        val uri = runCatching { URI(url) }.getOrNull() ?: error("Invalid URL: $url")
        val scheme = uri.scheme?.lowercase()
        require(scheme == "http" || scheme == "https") { "Only http/https URLs are supported" }
        val host = uri.host?.takeIf { it.isNotBlank() } ?: error("URL has no host")
        require(!isPrivateHost(host)) { "Refusing to fetch a private or local address: $host" }

        val request = Request.Builder()
            .url(url)
            .header("Accept", "text/html,application/xhtml+xml,text/plain")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            require(response.isSuccessful) { "HTTP ${response.code} for $url" }
            val body = response.body
            val mediaType = body.contentType()
            val type = mediaType?.type?.lowercase().orEmpty()
            val subtype = mediaType?.subtype?.lowercase().orEmpty()
            val isPlain = type == "text" && subtype == "plain"
            val isHtml = (type == "text" && subtype == "html") ||
                (type == "application" && subtype == "xhtml+xml")
            require(isPlain || isHtml) { "Unsupported content type: ${mediaType ?: "unknown"}" }
            val source = body.source()
            check(!source.request(MAX_RESPONSE_BYTES + 1)) { "Response body over $MAX_RESPONSE_BYTES bytes" }
            val charset = mediaType?.charset() ?: Charsets.UTF_8
            val raw = source.buffer.readString(charset)
            if (isPlain) {
                PageContent(title = null, description = null, content = raw.trim().cap(maxContentChars))
            } else {
                val doc = Jsoup.parse(raw, url)
                val description = doc.selectFirst("meta[name=description]")
                    ?.attr("content")
                    ?.trim()
                    ?.ifBlank { null }
                PageContent(
                    title = doc.title().trim().ifBlank { null },
                    description = description,
                    content = doc.body().text().trim().cap(maxContentChars),
                )
            }
        }
    }

    /** [maxChars] characters of this, or all of it when [maxChars] <= 0 (no limit). */
    private fun String.cap(maxChars: Int): String = if (maxChars > 0) take(maxChars) else this

    private fun isPrivateHost(host: String): Boolean =
        runCatching {
            InetAddress.getAllByName(host).any { address ->
                address.isAnyLocalAddress ||
                    address.isLoopbackAddress ||
                    address.isLinkLocalAddress ||
                    address.isSiteLocalAddress ||
                    address.isMulticastAddress ||
                    // IPv6 unique-local (fc00::/7)
                    (address.address.size == 16 && (address.address[0].toInt() and 0xFE) == 0xFC)
            }
        }.getOrDefault(true) // 解析不了的主机按不安全处理，拒绝
}
