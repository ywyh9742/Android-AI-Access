package dev.feiyu.faar

import android.net.Uri
import android.os.SystemClock
import android.text.Html
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Provider-neutral web-search adapter. It uses DuckDuckGo's public HTML results
 * page so the same tool works with OpenAI-compatible, Anthropic and Gemini
 * tool-call protocols without requiring a second API key.
 *
 * Requests are bounded, HTTPS-only, redirect-checked and restricted to public
 * Internet hosts to prevent the model from using this tool for local-network access.
 */
object AiWebSearch {
    private const val SEARCH_HOST = "html.duckduckgo.com"
    private const val FALLBACK_SEARCH_HOST = "lite.duckduckgo.com"
    private const val MAX_QUERY_CHARS = 300
    private const val MAX_SEARCH_BYTES = 1024 * 1024
    private const val MAX_PAGE_BYTES = 512 * 1024
    private const val MAX_RESULTS = 5
    private const val MAX_PAGES_TO_READ = 3
    private const val MAX_PAGE_CHARS = 4200
    private const val REQUEST_BUDGET_MS = 25_000L

    data class SearchResult(val title: String, val url: String, val snippet: String)

    fun search(query: String): JSONObject {
        val normalized = query.trim()
        require(normalized.isNotBlank() && normalized.length <= MAX_QUERY_CHARS) {
            "搜索词必须为 1–300 个字符。"
        }
        val deadline = SystemClock.elapsedRealtime() + REQUEST_BUDGET_MS
        val endpoints = listOf(
            SEARCH_HOST to "html/",
            FALLBACK_SEARCH_HOST to "lite/"
        )
        var results = emptyList<SearchResult>()
        var provider = ""
        var lastFailure: Exception? = null
        for ((host, path) in endpoints) {
            try {
                val searchUrl = URL("https://$host/$path?q=" + URLEncoder.encode(normalized, "UTF-8"))
                val html = readUrl(searchUrl, MAX_SEARCH_BYTES, remaining(deadline, 10_000L), host)
                results = parseSearchResults(html).take(MAX_RESULTS)
                if (results.isNotEmpty()) {
                    provider = if (host == SEARCH_HOST) "DuckDuckGo HTML" else "DuckDuckGo Lite"
                    break
                }
            } catch (error: Exception) {
                lastFailure = error
            }
        }
        if (results.isEmpty()) {
            val unavailable = lastFailure != null
            return result("FAILED",
                if (unavailable) "联网搜索服务暂时不可用，请稍后重试。" else "没有找到可用的网页搜索结果。",
                JSONObject()
                    .put("query", normalized)
                    .put("sources", JSONArray())
                    .put("failureType", lastFailure?.javaClass?.simpleName.orEmpty())
                    .put("failureDetail", lastFailure?.message?.take(240).orEmpty()),
                if (unavailable) "SEARCH_UNAVAILABLE" else "SEARCH_NO_RESULTS")
        }

        val sources = JSONArray()
        results.forEachIndexed { index, item ->
            val timeLeft = deadline - SystemClock.elapsedRealtime()
            val content = if (index < MAX_PAGES_TO_READ && timeLeft > 500L) {
                try {
                    extractReadableText(readUrl(URL(item.url), MAX_PAGE_BYTES, minOf(timeLeft, 6_000L)))
                        .take(MAX_PAGE_CHARS)
                } catch (_: Exception) {
                    ""
                }
            } else ""
            sources.put(JSONObject()
                .put("title", item.title)
                .put("url", item.url)
                .put("snippet", item.snippet)
                .put("content", content))
        }
        return result("COMPLETED", "已完成联网搜索，返回 " + sources.length() +
            " 条来源；网页正文可能因站点限制而不可用。", JSONObject()
            .put("query", normalized)
            .put("searchProvider", provider)
            .put("sources", sources))
    }

    internal fun parseSearchResults(html: String): List<SearchResult> {
        val anchors = Regex("(?is)<a\\b([^>]*)>(.*?)</a>")
        val snippets = Regex("(?is)<(?:a|div|span|td)\\b([^>]*)>(.*?)</(?:a|div|span|td)>")
        val foundSnippets = snippets.findAll(html).mapNotNull { match ->
            val classes = attribute(match.groupValues[1], "class")
            if (!classes.contains("result__snippet") && !classes.contains("result-snippet")) null
            else cleanHtml(match.groupValues[2]).take(600).takeIf { it.isNotBlank() }
        }.toList()
        val output = mutableListOf<SearchResult>()
        anchors.findAll(html).forEach { match ->
            val attributes = match.groupValues[1]
            val resultClass = attribute(attributes, "class")
            if (!resultClass.contains("result__a") && !resultClass.contains("result-link")) return@forEach
            val rawHref = decodeEntities(attribute(attributes, "href"))
            val target = unwrapRedirect(rawHref) ?: return@forEach
            if (!isAllowedHttpsUrl(target)) return@forEach
            val title = cleanHtml(match.groupValues[2]).take(240)
            if (title.isBlank()) return@forEach
            if (output.none { it.url == target }) {
                output += SearchResult(title, target, foundSnippets.getOrNull(output.size).orEmpty())
            }
        }
        return output
    }

    internal fun extractReadableText(html: String): String {
        val withoutNoise = html
            .replace(Regex("(?is)<!--.*?-->"), " ")
            .replace(Regex("(?is)<(script|style|nav|footer|header|noscript|svg|form|iframe|template)\\b[^>]*>.*?</\\1>"), " ")
            .replace(Regex("(?is)<(script|style|nav|footer|header|noscript|svg|form|iframe|template)\\b[^>]*/>"), " ")
        return cleanHtml(withoutNoise)
            .replace(Regex("[\\t\\x0B\\f\\r ]+"), " ")
            .replace(Regex(" *\\n *"), "\n")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    internal fun isAllowedHttpsUrl(value: String): Boolean = try {
        val url = URL(value)
        url.protocol.equals("https", ignoreCase = true) &&
            url.host.isNotBlank() && url.userInfo == null &&
            url.port in listOf(-1, 443) && (url.query?.length ?: 0) <= 4096 &&
            url.ref == null
    } catch (_: Exception) {
        false
    }

    private fun unwrapRedirect(value: String): String? = try {
        val candidate = if (value.startsWith("//")) "https:$value" else value
        val uri = Uri.parse(candidate)
        val isSearchRedirect = uri.host?.endsWith("duckduckgo.com", ignoreCase = true) == true &&
            uri.path?.startsWith("/l/") == true
        val destination = if (isSearchRedirect) {
            uri.getQueryParameter("uddg") ?: uri.getQueryParameter("url") ?: candidate
        } else candidate
        decodeEntities(destination)
    } catch (_: Exception) {
        null
    }

    private fun attribute(source: String, name: String): String {
        val match = Regex("(?is)(?:^|\\s)" + Regex.escape(name) + "\\s*=\\s*(['\"])(.*?)\\1")
            .find(source) ?: return ""
        return match.groupValues[2]
    }

    private fun cleanHtml(source: String): String {
        val decoded = Html.fromHtml(source.replace(Regex("(?is)<br\\s*/?>"), "\n")
            .replace(Regex("(?is)</(p|div|li|h[1-6])\\s*>"), "\n"),
            Html.FROM_HTML_MODE_LEGACY).toString()
        return decoded.replace('\u00a0', ' ')
            .replace(Regex("[\\t\\x0B\\f\\r ]+"), " ")
            .replace(Regex(" *\\n *"), "\n")
            .trim()
    }

    private fun decodeEntities(value: String): String =
        Html.fromHtml(value, Html.FROM_HTML_MODE_LEGACY).toString()

    private fun readUrl(
        initial: URL,
        maxBytes: Int,
        timeoutMs: Long,
        fixedHost: String? = null
    ): String {
        var current = initial
        var redirects = 0
        while (true) {
            if (!isAllowedHttpsUrl(current.toString())) {
                throw IllegalArgumentException("网页地址必须为安全的 HTTPS 地址。")
            }
            if (fixedHost != null && !current.host.equals(fixedHost, ignoreCase = true)) {
                throw IllegalArgumentException("搜索服务地址不符合预期。")
            }
            requirePublicHost(current.host)
            val connection = (current.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = timeoutMs.coerceIn(1L, 10_000L).toInt()
                readTimeout = timeoutMs.coerceIn(1L, 10_000L).toInt()
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 Chrome/131.0 Mobile Safari/537.36")
                setRequestProperty("Accept", "text/html,application/xhtml+xml,text/plain;q=0.9,*/*;q=0.5")
                setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.7")
            }
            try {
                val code = connection.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    if (redirects++ >= 2) throw IllegalStateException("网页重定向次数超过上限。")
                    val location = connection.getHeaderField("Location")
                        ?: throw IllegalStateException("网页重定向缺少目标地址。")
                    current = URL(current, location)
                    continue
                }
                if (code !in 200..299) throw IllegalStateException("搜索服务或网页返回 HTTP $code。")
                val contentType = connection.contentType.orEmpty().lowercase()
                if (contentType.isNotBlank() &&
                    !contentType.contains("text/html") &&
                    !contentType.contains("application/xhtml+xml") &&
                    !contentType.contains("text/plain")) {
                    throw IllegalStateException("网页不是可读取的文本内容。")
                }
                return String(connection.inputStream.use { readBounded(it, maxBytes) }, StandardCharsets.UTF_8)
            } finally {
                try { connection.disconnect() } catch (_: Exception) { }
            }
        }
    }

    private fun requirePublicHost(host: String) {
        require(host.isNotBlank() && !host.equals("localhost", true) && !host.endsWith(".localhost", true)) {
            "不允许读取本机或内网地址。"
        }
        val addresses = InetAddress.getAllByName(host)
        require(addresses.isNotEmpty() && addresses.all { isPublicAddress(it) }) {
            "网页地址解析到本机、内网或保留 IP，已阻止访问。"
        }
    }

    internal fun isPublicAddress(address: InetAddress): Boolean {
        if (address.isAnyLocalAddress || address.isLoopbackAddress ||
            address.isLinkLocalAddress || address.isSiteLocalAddress || address.isMulticastAddress) return false
        val bytes = address.address
        if (bytes.size == 4) {
            val a = bytes[0].toInt() and 0xff
            val b = bytes[1].toInt() and 0xff
            val c = bytes[2].toInt() and 0xff
            if (a == 0 || a == 10 || a == 127 || a >= 224 ||
                (a == 100 && b in 64..127) ||
                (a == 169 && b == 254) ||
                (a == 172 && b in 16..31) ||
                (a == 192 && b == 0) ||
                (a == 192 && b == 168) ||
                (a == 192 && b == 2) ||
                (a == 198 && b in 18..19) ||
                (a == 198 && b == 51 && c == 100) ||
                (a == 203 && b == 0 && c == 113)) return false
        } else if (bytes.size == 16) {
            val first = bytes[0].toInt() and 0xff
            if ((first and 0xfe) == 0xfc || (first == 0xfe && (bytes[1].toInt() and 0xc0) == 0x80)) return false
            val mappedV4 = (0 until 10).all { bytes[it].toInt() == 0 } &&
                bytes[10].toInt() == -1 && bytes[11].toInt() == -1
            if (mappedV4) {
                val a = bytes[12].toInt() and 0xff
                val b = bytes[13].toInt() and 0xff
                if (a == 0 || a == 10 || a == 127 || a >= 224 ||
                    (a == 169 && b == 254) || (a == 172 && b in 16..31) ||
                    (a == 192 && b == 168)) return false
            }
        }
        return true
    }

    private fun readBounded(stream: java.io.InputStream, maxBytes: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            require(output.size() + count <= maxBytes) { "网页内容超过大小限制，已停止读取。" }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private fun remaining(deadline: Long, capMs: Long): Long {
        val left = deadline - SystemClock.elapsedRealtime()
        if (left <= 0L) throw java.net.SocketTimeoutException("联网搜索达到 25 秒时限。")
        return if (capMs <= 0L) left else minOf(left, capMs)
    }

    private fun result(status: String, summary: String, output: JSONObject, errorCode: String? = null): JSONObject =
        JSONObject().put("status", status).put("summary", summary)
            .put("output", output).put("errorCode", errorCode ?: JSONObject.NULL)
}
