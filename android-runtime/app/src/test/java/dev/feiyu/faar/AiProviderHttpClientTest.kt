package dev.feiyu.faar

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

class AiProviderHttpClientTest {
    @Test
    fun postsProviderHeadersAndJsonBodyAndReleasesConnection() {
        val server = FakeHttpServer(200, """{"choices":[]}""")
        val active = AtomicReference<java.net.HttpURLConnection?>()
        val client = AiProviderHttpClient({ false }, { active.set(it) })

        val response = client.post(
            URL(server.url), "test-secret",
            JSONObject().put("model", "test-model").put("messages", emptyList<Any>()),
            anthropic = false, gemini = false, timeoutBudgetMs = 5_000
        )

        server.await()
        assertEquals(0, response.getJSONArray("choices").length())
        assertEquals("Bearer test-secret", server.headers.get()["authorization"])
        assertEquals("application/json", server.headers.get()["content-type"])
        assertTrue(server.body.get().contains("\"model\":\"test-model\""))
        assertNull(active.get())
    }

    @Test
    fun blocksRedirectsInsteadOfForwardingCredentials() {
        val server = FakeHttpServer(302, "redirect", mapOf("Location" to "https://other.example/collect"))
        val client = AiProviderHttpClient({ false }, { })

        val error = assertThrows(IllegalStateException::class.java) {
            client.post(URL(server.url), "test-secret", JSONObject().put("model", "x"),
                anthropic = false, gemini = false, timeoutBudgetMs = 5_000)
        }

        server.await()
        assertTrue(error.message.orEmpty().contains("HTTP 302"))
        assertEquals("Bearer test-secret", server.headers.get()["authorization"])
    }

    @Test
    fun rejectsRemoteCleartextEndpointsBeforeOpeningConnection() {
        val active = AtomicReference<java.net.HttpURLConnection?>()
        val client = AiProviderHttpClient({ false }, { active.set(it) })

        val error = assertThrows(IllegalArgumentException::class.java) {
            client.post(URL("http://provider.example/v1/chat/completions"), "secret",
                JSONObject().put("model", "x"), anthropic = false, gemini = false,
                timeoutBudgetMs = 5_000)
        }

        assertTrue(error.message.orEmpty().contains("HTTPS"))
        assertNull(active.get())
    }

    @Test
    fun rejectsCredentialBearingOrQueryDecoratedProviderUrls() {
        val client = AiProviderHttpClient({ false }, { })
        val urls = listOf(
            URL("https://user:password@provider.example/v1/chat"),
            URL("https://provider.example/v1/chat?token=secret"),
            URL("https://provider.example/v1/chat#fragment")
        )
        urls.forEach { endpoint ->
            assertThrows(IllegalArgumentException::class.java) {
                client.post(endpoint, "secret", JSONObject().put("model", "x"),
                    anthropic = false, gemini = false, timeoutBudgetMs = 5_000)
            }
        }
    }

    @Test
    fun rejectsProviderResponsesLargerThanOneMiB() {
        val server = FakeHttpServer(200, "x".repeat(1024 * 1024 + 1))
        val client = AiProviderHttpClient({ false }, { })

        assertThrows(IllegalArgumentException::class.java) {
            client.post(URL(server.url), "", JSONObject().put("model", "x"),
                anthropic = false, gemini = false, timeoutBudgetMs = 5_000)
        }
        server.await()
    }

    @Test
    fun refusesToStartWhenActivityIsAlreadyCancelled() {
        val cancelled = AtomicBoolean(true)
        val client = AiProviderHttpClient({ cancelled.get() }, { })

        assertThrows(InterruptedException::class.java) {
            client.post(URL("http://127.0.0.1:1/chat"), "secret", JSONObject(),
                anthropic = false, gemini = false, timeoutBudgetMs = 5_000)
        }
    }

    private class FakeHttpServer(
        status: Int,
        responseBody: String,
        responseHeaders: Map<String, String> = emptyMap()
    ) {
        private val socket = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
        val url = "http://127.0.0.1:${socket.localPort}/chat"
        val headers = AtomicReference<Map<String, String>>(emptyMap())
        val body = AtomicReference("")
        private val failure = AtomicReference<Throwable?>()
        private val thread = Thread({
            try {
                socket.accept().use { client ->
                    client.soTimeout = 5_000
                    val input = client.getInputStream()
                    val headerBytes = ByteArrayOutputStream()
                    var matched = 0
                    while (matched < 4) {
                        val value = input.read()
                        if (value < 0) error("Client closed before request headers completed.")
                        headerBytes.write(value)
                        matched = when {
                            matched == 0 && value == 13 -> 1
                            matched == 1 && value == 10 -> 2
                            matched == 2 && value == 13 -> 3
                            matched == 3 && value == 10 -> 4
                            value == 13 -> 1
                            else -> 0
                        }
                    }
                    val lines = String(headerBytes.toByteArray(), StandardCharsets.ISO_8859_1).split("\r\n")
                    val parsed = lines.drop(1).filter { it.contains(":") }.associate { line ->
                        val index = line.indexOf(':')
                        line.substring(0, index).trim().lowercase() to line.substring(index + 1).trim()
                    }
                    headers.set(parsed)
                    val length = parsed["content-length"]?.toIntOrNull() ?: 0
                    val requestBody = ByteArray(length)
                    var offset = 0
                    while (offset < length) {
                        val count = input.read(requestBody, offset, length - offset)
                        if (count < 0) error("Truncated request body.")
                        offset += count
                    }
                    body.set(String(requestBody, StandardCharsets.UTF_8))

                    val bytes = responseBody.toByteArray(StandardCharsets.UTF_8)
                    val reason = when (status) {
                        200 -> "OK"
                        302 -> "Found"
                        else -> "Response"
                    }
                    val responseHeaderText = buildString {
                        append("HTTP/1.1 ").append(status).append(' ').append(reason).append("\r\n")
                        append("Content-Type: application/json\r\n")
                        append("Content-Length: ").append(bytes.size).append("\r\n")
                        responseHeaders.forEach { (name, value) -> append(name).append(": ").append(value).append("\r\n") }
                        append("Connection: close\r\n\r\n")
                    }
                    val output = client.getOutputStream()
                    output.write(responseHeaderText.toByteArray(StandardCharsets.ISO_8859_1))
                    output.write(bytes)
                    output.flush()
                }
            } catch (error: Throwable) {
                failure.set(error)
            } finally {
                try { socket.close() } catch (_: Exception) { }
            }
        }, "FAAR-AI-HTTP-Test")
        init { thread.start() }

        fun await() {
            thread.join(5_000)
            assertFalse("Fake provider server did not finish.", thread.isAlive)
            failure.get()?.let { throw AssertionError("Fake provider server failed.", it) }
        }
    }
}
