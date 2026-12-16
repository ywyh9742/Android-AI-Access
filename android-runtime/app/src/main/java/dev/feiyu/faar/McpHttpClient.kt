package dev.feiyu.faar

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicInteger

data class McpToolDefinition(
    val name: String,
    val description: String,
    val inputSchema: JSONObject
)

/** Bounded MCP Streamable HTTP client. It calls remote tools but never executes server code locally. */
object McpHttpClient {
    private const val PROTOCOL_VERSION = "2025-03-26"
    private const val MAX_BODY_BYTES = 512 * 1024
    private const val MAX_TOOLS = 50
    private const val MAX_SCHEMA_CHARS = 16 * 1024
    private val requestIds = AtomicInteger(1)

    fun validateEndpoint(value: String): URL {
        val endpoint = URL(value.trim())
        val loopbackHttp = endpoint.protocol == "http" &&
            endpoint.host.lowercase() in setOf("localhost", "127.0.0.1")
        require(endpoint.protocol == "https" || loopbackHttp) {
            "MCP 远程连接必须使用 HTTPS；HTTP 仅允许本机 localhost/127.0.0.1。"
        }
        require(endpoint.userInfo == null && endpoint.query == null && endpoint.ref == null) {
            "MCP 地址不能包含用户名、密码、查询参数或片段。"
        }
        require(endpoint.host.isNotBlank()) { "MCP 地址无效。" }
        return endpoint
    }

    fun listTools(endpoint: String, token: String): List<McpToolDefinition> {
        val session = initialize(endpoint, token)
        val result = rpc(session, "tools/list", JSONObject()).optJSONObject("result")
            ?: throw IllegalStateException("MCP tools/list 缺少 result。")
        val tools = result.optJSONArray("tools") ?: JSONArray()
        val output = ArrayList<McpToolDefinition>()
        for (index in 0 until minOf(tools.length(), MAX_TOOLS)) {
            val item = tools.optJSONObject(index) ?: continue
            val name = item.optString("name").trim()
            if (!name.matches(Regex("[A-Za-z0-9_.-]{1,128}"))) continue
            val schema = item.optJSONObject("inputSchema") ?: JSONObject()
                .put("type", "object").put("properties", JSONObject())
            if (schema.length() == 0 || schema.toString().length > MAX_SCHEMA_CHARS) continue
            val normalized = JSONObject(schema.toString())
            if (!normalized.has("type")) normalized.put("type", "object")
            if (normalized.optString("type") != "object") continue
            output.add(McpToolDefinition(name, item.optString("description").take(1000), normalized))
        }
        return output
    }

    fun callTool(endpoint: String, token: String, name: String, arguments: JSONObject): JSONObject {
        require(name.matches(Regex("[A-Za-z0-9_.-]{1,128}"))) { "MCP 工具名称无效。" }
        require(arguments.toString().length <= 32 * 1024) { "MCP 工具参数超过 32 KiB。" }
        val session = initialize(endpoint, token)
        val result = rpc(session, "tools/call", JSONObject()
            .put("name", name)
            .put("arguments", JSONObject(arguments.toString())))
            .optJSONObject("result") ?: throw IllegalStateException("MCP tools/call 缺少 result。")
        val content = result.optJSONArray("content") ?: JSONArray()
        val text = buildString {
            for (index in 0 until minOf(content.length(), 30)) {
                val item = content.optJSONObject(index) ?: continue
                val value = item.optString("text")
                if (value.isNotBlank()) {
                    if (isNotEmpty()) append('\n')
                    append(value.take(4000))
                }
            }
        }.take(12_000)
        return JSONObject()
            .put("status", if (result.optBoolean("isError")) "FAILED" else "COMPLETED")
            .put("summary", text.ifBlank { "MCP 工具已返回结果。" })
            .put("isError", result.optBoolean("isError"))
            .put("structuredContent", result.optJSONObject("structuredContent") ?: JSONObject())
    }

    private data class Session(val endpoint: URL, val token: String, val sessionId: String?)

    private fun initialize(endpointText: String, token: String): Session {
        val endpoint = validateEndpoint(endpointText)
        val initial = post(endpoint, token, null, JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", requestIds.getAndIncrement())
            .put("method", "initialize")
            .put("params", JSONObject()
                .put("protocolVersion", PROTOCOL_VERSION)
                .put("capabilities", JSONObject())
                .put("clientInfo", JSONObject().put("name", "FAAR").put("version", "0.2.1"))))
        val error = initial.body.optJSONObject("error")
        if (error != null) throw IllegalStateException("MCP 初始化失败：${error.optString("message", "server error").take(300)}")
        require(initial.body.optJSONObject("result") != null) { "MCP 初始化响应缺少 result。" }
        val session = Session(endpoint, token, initial.sessionId)
        post(endpoint, token, session.sessionId, JSONObject()
            .put("jsonrpc", "2.0")
            .put("method", "notifications/initialized"))
            , initialized = true
        return session
    }

    private fun rpc(session: Session, method: String, params: JSONObject): JSONObject {
        val response = post(session.endpoint, session.token, session.sessionId, JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", requestIds.getAndIncrement())
            .put("method", method)
            .put("params", params))
            , initialized = true
        val error = response.body.optJSONObject("error")
        if (error != null) throw IllegalStateException("MCP $method 失败：${error.optString("message", "server error").take(300)}")
        return response.body
    }

    private data class HttpResult(val body: JSONObject, val sessionId: String?)

    private fun post(endpoint: URL, token: String, sessionId: String?, body: JSONObject, initialized: Boolean = false): HttpResult {
        val connection = endpoint.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.instanceFollowRedirects = false
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Accept", "application/json, text/event-stream")
            if (token.isNotBlank()) connection.setRequestProperty("Authorization", "Bearer $token")
            if (initialized) connection.setRequestProperty("MCP-Protocol-Version", PROTOCOL_VERSION)
            if (!sessionId.isNullOrBlank()) connection.setRequestProperty("Mcp-Session-Id", sessionId)
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    require(output.size() + count <= MAX_BODY_BYTES) { "MCP 响应超过 512 KiB。" }
                    output.write(buffer, 0, count)
                }
                output.toString(Charsets.UTF_8.name())
            }.orEmpty()
            if (status !in 200..299 && status != 202) {
                throw IllegalStateException("MCP HTTP $status：${raw.take(300)}")
            }
            return HttpResult(parseResponse(raw), connection.getHeaderField("Mcp-Session-Id") ?: sessionId)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseResponse(raw: String): JSONObject {
        if (raw.isBlank()) return JSONObject()
        val trimmed = raw.trim()
        if (trimmed.startsWith("{")) return JSONObject(trimmed)
        val data = trimmed.lineSequence()
            .filter { it.startsWith("data:") }
            .map { it.removePrefix("data:").trim() }
            .filter { it.isNotBlank() && it != "[DONE]" }
            .toList()
        for (candidate in data.asReversed()) {
            try { return JSONObject(candidate) } catch (_: Exception) { }
        }
        throw IllegalStateException("MCP 返回了无法识别的 JSON/SSE 响应。")
    }
}
