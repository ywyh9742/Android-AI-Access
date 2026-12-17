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

    @Test fun parsesAnthropicAndGeminiNativeModelCatalogs() {
        assertEquals(listOf("claude-sonnet-4-5"), ProviderModelCatalog.parseAnthropicModelIds(
            """{"data":[{"id":"claude-sonnet-4-5"},{"id":"claude-sonnet-4-5"}]}"""
        ))
        assertEquals(listOf("gemini-2.5-flash"), ProviderModelCatalog.parseGeminiModelIds(
            """{"models":[{"name":"models/gemini-2.5-flash","supportedGenerationMethods":["generateContent"]},{"name":"models/text-embedding-004","supportedGenerationMethods":["embedContent"]}]}"""
        ))
    }

    @Test fun buildsProviderSpecificModelEndpointsAndRequiresKeys() {
        assertEquals("https://api.anthropic.com/v1/models", ProviderModelCatalog.anthropicModelsEndpoint("https://api.anthropic.com/v1").toString())
        assertEquals("https://generativelanguage.googleapis.com/v1beta/models", ProviderModelCatalog.geminiModelsEndpoint("https://generativelanguage.googleapis.com").toString())
        assertEquals("https://generativelanguage.googleapis.com/v1beta/models", ProviderModelCatalog.geminiModelsEndpoint("https://generativelanguage.googleapis.com/v1beta/openai").toString())
        assertThrows(IllegalArgumentException::class.java) { ProviderModelCatalog.fetchAnthropic("https://api.anthropic.com/v1", "") }
        assertThrows(IllegalArgumentException::class.java) { ProviderModelCatalog.fetchGemini("https://generativelanguage.googleapis.com/v1beta", "") }
    }
    @Test fun refreshFailurePreservesLastKnownGoodModelsWithoutPersistingCredentials() {
        val first = ProviderModelCatalog.refreshCached(
            "test-cache-provider", "https://catalog.example/v1", "secret-one"
        ) { listOf("model-a", "model-b", "model-a") }
        assertEquals(listOf("model-a", "model-b"), first.models)
        assertEquals(false, first.stale)

        val failed = ProviderModelCatalog.refreshCached(
            "test-cache-provider", "https://catalog.example/v1", "secret-one"
        ) { throw IllegalStateException("temporary outage") }
        assertEquals(first.models, failed.models)
        assertEquals(true, failed.stale)
        assertEquals("temporary outage", failed.error)

        val differentCredential = ProviderModelCatalog.refreshCached(
            "test-cache-provider", "https://catalog.example/v1", "secret-two"
        ) { throw IllegalStateException("unauthorized") }
        assertEquals(emptyList<String>(), differentCredential.models)
        assertEquals(true, differentCredential.stale)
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
