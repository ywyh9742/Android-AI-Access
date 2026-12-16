package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class McpHttpClientTest {
    @Test fun acceptsHttpsAndLocalLoopbackOnly() {
        assertEquals("https://mcp.example.com/mcp", McpHttpClient.validateEndpoint("https://mcp.example.com/mcp").toString())
        assertEquals("http://127.0.0.1:8787/mcp", McpHttpClient.validateEndpoint("http://127.0.0.1:8787/mcp").toString())
        assertEquals("http://localhost:8787/mcp", McpHttpClient.validateEndpoint("http://localhost:8787/mcp").toString())
        assertEquals("http://[::1]:8787/mcp", McpHttpClient.validateEndpoint("http://[::1]:8787/mcp").toString())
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
}
