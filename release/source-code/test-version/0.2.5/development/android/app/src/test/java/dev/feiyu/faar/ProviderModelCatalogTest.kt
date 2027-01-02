package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.Assert.assertTrue
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicReference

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
        assertEquals("http://[::1]:11434/v1/models", ProviderModelCatalog.modelsEndpoint("http://[::1]:11434/v1").toString())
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

    @Test fun rejectsCatalogPagesAboveTheSafeModelLimitInsteadOfTruncating() {
        val entries = (0..1_000).joinToString(",") { index -> """{"id":"model-$index"}""" }
        assertThrows(IllegalArgumentException::class.java) {
            ProviderModelCatalog.parseModelIds("""{"data":[$entries]}""")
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

    @Test fun fetchesAllCursorPagesAndEncodesCursorSafely() {
        val server = PagedCatalogServer(listOf(
            """{"data":[{"id":"model-a"}],"has_more":true,"last_id":"cursor/with space"}""",
            """{"data":[{"id":"model-b"}],"has_more":false}"""
        ))
        val models = ProviderModelCatalog.fetch(server.baseUrl, "catalog-key")
        server.await()
        assertEquals(listOf("model-a", "model-b"), models)
        assertEquals(2, server.targets.size)
        assertTrue(server.targets[1].contains("after=cursor%2Fwith+space"))
        assertEquals("Bearer catalog-key", server.headers[0]["authorization"])
        assertEquals("Bearer catalog-key", server.headers[1]["authorization"])
    }

    @Test fun stopsWhenProviderRepeatsPaginationCursor() {
        val server = PagedCatalogServer(listOf(
            """{"data":[{"id":"model-a"}],"has_more":true,"last_id":"same-cursor"}""",
            """{"data":[{"id":"model-b"}],"has_more":true,"last_id":"same-cursor"}"""
        ))
        assertThrows(IllegalArgumentException::class.java) {
            ProviderModelCatalog.fetch(server.baseUrl, "catalog-key")
        }
        server.await()
        assertEquals(2, server.targets.size)
    }

    private class PagedCatalogServer(private val payloads: List<String>) {
        private val socket = ServerSocket(0, payloads.size, InetAddress.getByName("127.0.0.1"))
        val baseUrl = "http://127.0.0.1:${socket.localPort}/v1"
        val targets = java.util.Collections.synchronizedList(mutableListOf<String>())
        val headers = java.util.Collections.synchronizedList(mutableListOf<Map<String, String>>())
        private val failure = AtomicReference<Throwable?>()
        private val thread = Thread({
            try {
                payloads.forEach { payload ->
                    socket.accept().use { client ->
                        client.soTimeout = 5_000
                        val input = client.getInputStream()
                        val bytes = ByteArrayOutputStream()
                        var matched = 0
                        while (matched < 4) {
                            val value = input.read()
                            if (value < 0) error("Client closed before catalog request headers completed.")
                            bytes.write(value)
                            matched = when {
                                matched == 0 && value == 13 -> 1
                                matched == 1 && value == 10 -> 2
                                matched == 2 && value == 13 -> 3
                                matched == 3 && value == 10 -> 4
                                value == 13 -> 1
                                else -> 0
                            }
                        }
                        val lines = String(bytes.toByteArray(), StandardCharsets.ISO_8859_1).split("\r\n")
                        targets += lines.first().split(" ").getOrElse(1) { "" }
                        val parsed = lines.drop(1).filter { it.contains(":") }.associate { line ->
                            val index = line.indexOf(':')
                            line.substring(0, index).trim().lowercase() to line.substring(index + 1).trim()
                        }
                        headers += parsed
                        val response = payload.toByteArray(StandardCharsets.UTF_8)
                        val output = client.getOutputStream()
                        output.write(("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${response.size}\r\nConnection: close\r\n\r\n")
                            .toByteArray(StandardCharsets.ISO_8859_1))
                        output.write(response)
                        output.flush()
                    }
                }
            } catch (error: Throwable) {
                failure.set(error)
            } finally {
                try { socket.close() } catch (_: Exception) { }
            }
        }, "FAAR-Model-Catalog-Test")
        init { thread.start() }

        fun await() {
            thread.join(5_000)
            assertTrue("Fake catalog server did not finish.", !thread.isAlive)
            failure.get()?.let { throw AssertionError("Fake catalog server failed.", it) }
        }
    }

}
