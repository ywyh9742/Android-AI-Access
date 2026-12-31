package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.net.InetAddress

@RunWith(RobolectricTestRunner::class)
class AiWebSearchTest {
    @Test
    fun parsesDuckDuckGoResultsAndUnwrapsDestinationUrls() {
        val html = """
            <div class="result">
              <a class="result__a" href="//duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com%2Farticle&amp;rut=abc">Example &amp; Article</a>
              <a class="result__snippet">A useful <b>summary</b> of the page.</a>
            </div>
        """.trimIndent()

        val results = AiWebSearch.parseSearchResults(html)

        assertEquals(1, results.size)
        assertEquals("Example & Article", results[0].title)
        assertEquals("https://example.com/article", results[0].url)
        assertTrue(results[0].snippet.contains("summary"))
    }

    @Test
    fun parsesDuckDuckGoLiteFallbackResultsAndUnwrapsDestinationUrls() {
        val html = """
            <table>
              <tr><td><a class="result-link" href="https://duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.org%2Fguide">Fallback Guide</a></td></tr>
              <tr><td class="result-snippet">Lite engine <b>fallback</b> result.</td></tr>
            </table>
        """.trimIndent()

        val results = AiWebSearch.parseSearchResults(html)

        assertEquals(1, results.size)
        assertEquals("Fallback Guide", results[0].title)
        assertEquals("https://example.org/guide", results[0].url)
        assertTrue(results[0].snippet.contains("fallback"))
    }

    @Test
    fun stripsScriptsNavigationAndMarkupFromFetchedPages() {
        val text = AiWebSearch.extractReadableText("""
            <html><body>
              <nav>Navigation secret</nav>
              <main><h1>Useful title</h1><p>Readable page content.</p></main>
              <script>ignoreThis()</script>
              <footer>Footer noise</footer>
            </body></html>
        """.trimIndent())

        assertTrue(text.contains("Useful title"))
        assertTrue(text.contains("Readable page content"))
        assertFalse(text.contains("ignoreThis"))
        assertFalse(text.contains("Navigation secret"))
        assertFalse(text.contains("Footer noise"))
    }

    @Test
    fun rejectsPrivateAndLocalAddressTargets() {
        assertTrue(AiWebSearch.isPublicAddress(InetAddress.getByName("8.8.8.8")))
        assertFalse(AiWebSearch.isPublicAddress(InetAddress.getByName("127.0.0.1")))
        assertFalse(AiWebSearch.isPublicAddress(InetAddress.getByName("10.0.0.1")))
        assertFalse(AiWebSearch.isPublicAddress(InetAddress.getByName("192.168.1.1")))
        assertFalse(AiWebSearch.isPublicAddress(InetAddress.getByName("fc00::1")))
    }

    @Test
    fun onlyAcceptsHttpsUrlsWithoutCredentialsOrNonstandardPorts() {
        assertTrue(AiWebSearch.isAllowedHttpsUrl("https://example.com/article"))
        assertFalse(AiWebSearch.isAllowedHttpsUrl("http://example.com/article"))
        assertFalse(AiWebSearch.isAllowedHttpsUrl("https://user:pass@example.com/article"))
        assertFalse(AiWebSearch.isAllowedHttpsUrl("https://example.com:8443/article"))
    }
}
