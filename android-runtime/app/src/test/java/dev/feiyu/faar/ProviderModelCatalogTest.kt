package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ProviderModelCatalogTest {
    @Test fun parsesAndDeduplicatesModelIds() {
        val models = ProviderModelCatalog.parseModelIds(
            """{"data":[{"id":"deepseek-flash"},{"id":"qwen-plus"},{"id":"deepseek-flash"},{"id":""},{"id":"bad\nmodel"}]}"""
        )
        assertEquals(listOf("deepseek-flash", "qwen-plus"), models)
    }

    @Test fun allowsHttpsAndLoopbackButRejectsCleartextRemoteAndCredentials() {
        assertEquals("https://api.deepseek.com/models", ProviderModelCatalog.modelsEndpoint("https://api.deepseek.com").toString())
        assertEquals("http://127.0.0.1:11434/v1/models", ProviderModelCatalog.modelsEndpoint("http://127.0.0.1:11434/v1").toString())
        assertThrows(IllegalArgumentException::class.java) {
            ProviderModelCatalog.modelsEndpoint("http://192.168.1.2:11434/v1")
        }
        assertThrows(IllegalArgumentException::class.java) {
            ProviderModelCatalog.modelsEndpoint("https://user:pass@example.com/v1")
        }
    }

    @Test fun rejectsOversizedOrMalformedCatalogs() {
        assertThrows(IllegalArgumentException::class.java) {
            ProviderModelCatalog.parseModelIds(" ".repeat(256 * 1024 + 1))
        }
        assertThrows(Exception::class.java) {
            ProviderModelCatalog.parseModelIds("not-json")
        }
    }
}
