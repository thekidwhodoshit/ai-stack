package me.rerere.search

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.jsoup.Jsoup
import java.net.InetAddress
import java.net.URI

/**
 * A local page reader: fetch a URL and hand back its readable text.
 *
 * Some search services ship their own reader (Tavily, Jina, Firecrawl, a custom script) and those
 * stay in charge when one is configured. This is the fallback, so the `scrape_web` tool exists for
 * EVERY configuration - a snippet-only service (SearXNG, and therefore SearchMob) used to leave the
 * model with no way to read a page at all, while the search tool's own description still told it to
 * "use scrape_web to verify the most relevant source" and no such tool existed.
 *
 * Everything happens on the device: the only network hop is the page the caller asked for.
 */
object PageScraper {
    /** Most URLs one call may read. */
    const val MAX_URLS = 5

    /** Most bytes read from one response. */
    private const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024

    /** Most characters of extracted text returned per URL. */
    private const val MAX_CONTENT_CHARS = 50_000

    suspend fun scrape(urls: List<String>): Result<ScrapedResult> = withContext(Dispatchers.IO) {
        runCatching {
            val items = urls.take(MAX_URLS).map { scrapeOne(it) }
            ScrapedResult(urls = items)
        }
    }

    private fun scrapeOne(rawUrl: String): ScrapedResultUrl {
        val url = rawUrl.trim()
        require(url.isNotEmpty()) { "url is empty" }
        val uri = runCatching { URI(url) }.getOrElse { error("not a URL: $url") }
        require(uri.scheme == "http" || uri.scheme == "https") {
            "only http/https URLs can be read: $url"
        }
        val host = uri.host?.lowercase() ?: error("no host in URL: $url")
        require(!isPrivateHost(host)) {
            "refusing to read a private or loopback address ($host) - only public pages can be read"
        }

        val request = Request.Builder().url(url).get().build()
        SearchService.httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("HTTP ${response.code} ${response.message} for $url")
            }
            val contentType = response.header("Content-Type").orEmpty()
            val body = response.peekBody(MAX_RESPONSE_BYTES).string()
            if (contentType.isNotEmpty() && !contentType.contains("html", ignoreCase = true)) {
                // Not a page (JSON, plain text, PDF bytes): hand back the raw text rather than
                // running an HTML parser over it.
                return ScrapedResultUrl(
                    url = url,
                    content = body.take(MAX_CONTENT_CHARS),
                    metadata = ScrapedResultMetadata(),
                )
            }
            val doc = Jsoup.parse(body, url)
            // Prefer the main content when the page marks it, so the model gets the article and not
            // the navigation chrome around it.
            val root = doc.selectFirst("article") ?: doc.selectFirst("main") ?: doc.body() ?: doc
            root.select("script, style, noscript, template, svg, iframe, form, nav, footer").remove()
            val text = root.wholeText().replace(Regex("\\s+"), " ").trim()
            ScrapedResultUrl(
                url = url,
                content = text.take(MAX_CONTENT_CHARS),
                metadata = ScrapedResultMetadata(
                    title = doc.title()?.trim()?.takeIf { it.isNotEmpty() },
                    description = doc.selectFirst("meta[name=description]")
                        ?.attr("content")
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() },
                ),
            )
        }
    }

    /**
     * Refuse loopback, link-local and site-local addresses.
     *
     * The reader takes URLs from a model, so without this the model could be talked into reading
     * the device's own services - the app's web server, a router's admin page, a dev box on the
     * LAN. Hostnames are checked as well as resolved addresses, so "localhost" never resolves its
     * way past the check. A DNS name that resolves to a private address is refused too; the
     * connection itself can still land on a different address than the one resolved here (a
     * rebinding window), so this is a guardrail, not a proof.
     */
    private fun isPrivateHost(host: String): Boolean {
        if (host == "localhost" || host.endsWith(".localhost")) return true
        val address = runCatching { InetAddress.getByName(host) }.getOrNull() ?: return false
        return address.isAnyLocalAddress ||
            address.isLoopbackAddress ||
            address.isLinkLocalAddress ||
            address.isSiteLocalAddress
    }
}
