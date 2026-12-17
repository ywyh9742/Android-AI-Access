package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicReference

class McpHttpClientTest {
    @Test fun acceptsHttpsAndLocalLoopbackOnly() {
        assertEquals("https://mcp.example.com/mcp", McpHttpClient.validateEndpoint("https://mcp.example.com/mcp").toString())
        assertEquals("http://127.0.0.1:8787/mcp", McpHttpClient.validateEndpoint("http://127.0.0.1:8787/mcp").toString())
        assertEquals("http://localhost:8787/mcp", McpHttpClient.validateEndpoint("http://localhost:8787/mcp").toString())
        assertThrows(IllegalArgumentException::class.java) { McpHttpClient.validateEndpoint("http://[::1]:8787/mcp") }
    }

    @Test fun rejectsRemoteCleartextAndCredentialBearingUrls() {
        assertThrows(IllegalArgumentException::class.java) {
            McpHttpClient.validateEndpoint("http://192.168.1.20:8787/mcp")
        }
        assertThrows(IllegalArgumentException::class.java) {
            McpHttpClient.validateEndpoint("https://user:pass@mcp.example.com/mcp")
        }
        assertThrows(IllegalArgumentException::class.java) {
            McpHttpClient.validateEndpoint("https://mcp.example.com/mcp?token=secret")
        }
    }

    @Test fun discoversToolsUsingCurrentStatelessMcpHeaders() {
        val server = fakeServer { request, headers ->
            assertEquals("2026-07-28", headers["mcp-protocol-version"])
            assertEquals("tools/list", headers["mcp-method"])
            assertEquals("Bearer secret", headers["authorization"])
            assertEquals("tools/list", request.getString("method"))
            assertTrue(request.getJSONObject("params").getJSONObject("_meta").has("io.modelcontextprotocol/clientInfo"))
            assertEquals("2026-07-28", request.getJSONObject("params").getJSONObject("_meta").getString("io.modelcontextprotocol/protocolVersion"))
            JSONObject().put("jsonrpc", "2.0").put("id", request.get("id"))
                .put("result", JSONObject().put("tools", JSONArray().put(
                    JSONObject().put("name", "search_bluetooth_source")
                        .put("description", "Search source text")
                        .put("inputSchema", JSONObject().put("type", "object").put("properties", JSONObject()))
                )))
        }
        val tools = McpHttpClient.listTools(server.url, "secret")
        server.await()
        assertEquals(1, tools.size)
        assertEquals("search_bluetooth_source", tools.single().name)
    }

    @Test fun callsRemoteToolWithMcpNameAndPropagatesUnknownOutcome() {
        val server = fakeServer { request, headers ->
            assertEquals("2026-07-28", headers["mcp-protocol-version"])
            assertEquals("tools/call", headers["mcp-method"])
            assertEquals("search_bluetooth_source", headers["mcp-name"])
            assertEquals("search_bluetooth_source", request.getJSONObject("params").getString("name"))
            JSONObject().put("jsonrpc", "2.0").put("id", request.get("id"))
                .put("result", JSONObject()
                    .put("isError", true)
                    .put("content", JSONArray().put(JSONObject().put("type", "text").put("text", "JADX timed out; inspect existing output.")))
                    .put("structuredContent", JSONObject().put("status", "UNKNOWN_OUTCOME").put("projectId", "apk_123")))
        }
        val result = McpHttpClient.callTool(server.url, "secret", "search_bluetooth_source", JSONObject().put("project_id", "apk_123"))
        server.await()
        assertEquals("UNKNOWN_OUTCOME", result.getString("status"))
        assertTrue(result.getString("summary").contains("JADX timed out"))
    }

    private data class FakeServer(
        val url: String,
        val thread: Thread,
        val failure: AtomicReference<Throwable?>
    ) {
        fun await() {
            thread.join(5000)
            assertTrue("Fake MCP server did not finish.", !thread.isAlive)
            failure.get()?.let { throw AssertionError("Fake MCP server failed", it) }
        }
    }

    private fun fakeServer(
        response: (JSONObject, Map<String, String>) -> JSONObject
    ): FakeServer {
        val server = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
        val failure = AtomicReference<Throwable?>()
        val thread = Thread({
            try {
                server.accept().use { socket ->
                    socket.soTimeout = 5000
                    val input = socket.getInputStream()
                    val headerBytes = ByteArrayOutputStream()
                    var matched = 0
                    while (matched < 4) {
                        val value = input.read()
                        if (value < 0) throw IllegalStateException("Client closed before HTTP headers completed.")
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
                    val headerText = String(headerBytes.toByteArray(), StandardCharsets.ISO_8859_1)
                    val headers = headerText.split("\r\n").drop(1).filter { it.contains(":") }
                        .associate { line ->
                            val split = line.indexOf(':')
                            line.substring(0, split).trim().lowercase() to line.substring(split + 1).trim()
                        }
                    val length = headers["content-length"]?.toInt() ?: error("Missing Content-Length.")
                    val body = ByteArray(length)
                    var offset = 0
                    while (offset < length) {
                        val count = input.read(body, offset, length - offset)
                        if (count < 0) throw IllegalStateException("Truncated HTTP request body.")
                        offset += count
                    }
                    val request = JSONObject(String(body, StandardCharsets.UTF_8))
                    val payload = response(request, headers).toString().toByteArray(StandardCharsets.UTF_8)
                    val output = socket.getOutputStream()
                    output.write("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${payload.size}\r\nConnection: close\r\n\r\n".toByteArray(StandardCharsets.ISO_8859_1))
                    output.write(payload)
                    output.flush()
                }
            } catch (error: Throwable) {
                failure.set(error)
            } finally {
                try { server.close() } catch (_: Exception) { }
            }
        }, "FAAR-Fake-MCP")
        thread.start()
        return FakeServer("http://127.0.0.1:${server.localPort}/mcp", thread, failure)
    }
}
