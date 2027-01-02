package dev.feiyu.faar

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real network smoke test for the shared search adapter used by all three model protocols. */
@RunWith(AndroidJUnit4::class)
class AiWebSearchLiveSmokeTest {
    @Test
    fun searchesLivePublicWebAndReturnsHttpsSources() {
        val result = AiWebSearch.search("Android AI Access web search smoke test")
        assertEquals("COMPLETED", result.getString("status"))
        val output = result.getJSONObject("output")
        assertTrue("Search must report the actual engine", output.getString("searchProvider").isNotBlank())
        val sources = output.getJSONArray("sources")
        assertTrue("Live search must return at least one source", sources.length() > 0)
        for (index in 0 until sources.length()) {
            val source = sources.getJSONObject(index)
            assertTrue("Source title must not be blank", source.getString("title").isNotBlank())
            assertTrue("Source URL must be HTTPS", AiWebSearch.isAllowedHttpsUrl(source.getString("url")))
        }
    }
}
