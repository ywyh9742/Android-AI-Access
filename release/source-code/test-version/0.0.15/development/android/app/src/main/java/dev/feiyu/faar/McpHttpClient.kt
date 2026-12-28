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

/**
 * Stateless MCP Streamable HTTP client for protocol 2026-07-28.
 * It discovers/calls remote tools but never executes server code locally.
 */
object McpHttpClient {
    private const val PROTOCOL_VERSION = "2026-07-28"
    private const val MAX_BODY_BYTES = 512 * 1024
    private const val MAX_TOOLS = 50
    private const val MAX_SCHEMA_CHARS = 16 * 1024
    private val requestIds = AtomicInteger(1)
    private val activeConnections = java.util.concurrent.ConcurrentHashMap<Thread, HttpURLConnection>()

    fun cancelRequestFor(thread: Thread) {
        try { activeConnections[thread]?.disconnect() } catch (_: Exception) { }
    }

    fun validateEndpoint(value: String): URL {
        require(value.length <= 2048) { "MCP 地址超过 2048 个字符。" }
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
        require(token.length <= 4096) { "MCP Bearer Token 超过 4 KiB。" }
        val params = JSONObject().put("_meta", clientMetadata())
        val response = rpc(endpoint, token, "tools/list", null, params)
        val result = response.optJSONObject("result")
            ?: throw IllegalStateException("MCP tools/list 缺少 result。")
        val tools = result.optJSONArray("tools") ?: JSONArray()
        val output = ArrayList<McpToolDefinition>()
        for (index in 0 until minOf(tools.length(), MAX_TOOLS)) {
            val item = tools.optJSONObject(index) ?: continue
            val name = item.optString("name").trim()
            if (!validToolName(name)) continue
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
        require(token.length <= 4096) { "MCP Bearer Token 超过 4 KiB。" }
        require(validToolName(name)) { "MCP 工具名称无效。" }
        require(arguments.toString().length <= 32 * 1024) { "MCP 工具参数超过 32 KiB。" }
        val params = JSONObject()
            .put("name", name)
            .put("arguments", JSONObject(arguments.toString()))
            .put("_meta", clientMetadata())
        val response = rpc(endpoint, token, "tools/call", name, params)
        val result = response.optJSONObject("result")
            ?: throw IllegalStateException("MCP tools/call 缺少 result。")
        val content = result.optJSONArray("content") ?: JSONArray()
        val text = buildString {
            for (index in 0 until minOf(content.length(), 30)) {
                val item = content.optJSONObject(index) ?: continue
                val value = item.optString("text")
                if (value.isNotBlank()) {
                    if (isNotEmpty()) append('\n')
                    append(value.take(12_000))
                }
            }
        }.take(12_000)
        val structured = result.optJSONObject("structuredContent") ?: JSONObject()
        val unknownOutcome = structured.optString("status") == "UNKNOWN_OUTCOME"
        val inputRequired = result.optString("resultType") == "input_required"
        val status = when {
            unknownOutcome -> "UNKNOWN_OUTCOME"
            inputRequired -> "INPUT_REQUIRED"
            result.optBoolean("isError") -> "FAILED"
            else -> "COMPLETED"
        }
        return JSONObject()
            .put("status", status)
            .put("summary", when {
                unknownOutcome -> text.ifBlank { "MCP 工具执行结果未知，请先核实远端状态。" }
                inputRequired -> "MCP 服务要求补充用户输入或确认；当前客户端尚未实现多轮输入请求，不能将本次调用标记为完成，也不会自动重试。"
                else -> text.ifBlank { "MCP 工具已返回结果。" }
            })
            .put("isError", result.optBoolean("isError"))
            .put("inputRequired", inputRequired)
            .put("inputRequests", if (inputRequired) result.optJSONObject("inputRequests") ?: JSONObject() else JSONObject())
            .put("requestState", if (inputRequired) result.optString("requestState").take(4096) else "")
            .put("structuredContent", structured)
    }

    private fun validToolName(name: String): Boolean =
        name.isNotBlank() && name.length <= 128 && name.none { it.isISOControl() }

    private fun encodeHeaderName(name: String): String {
        val trimmed = name.trim()
        if (trimmed.all { it.code in 0x21..0x7e }) return trimmed
        val encoded = android.util.Base64.encodeToString(trimmed.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
        return "=?base64?$encoded?="
    }

    private fun clientMetadata() = JSONObject()
        .put("io.modelcontextprotocol/protocolVersion", PROTOCOL_VERSION)
        .put("io.modelcontextprotocol/clientInfo", JSONObject()
            .put("name", "FAAR")
            .put("version", "0.2.1"))
        .put("io.modelcontextprotocol/clientCapabilities", JSONObject())

    private fun rpc(endpointText: String, token: String, method: String, name: String?, params: JSONObject): JSONObject {
        val endpoint = validateEndpoint(endpointText)
        val id = requestIds.getAndIncrement()
        val body = JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", id)
            .put("method", method)
            .put("params", params)
        val response = parseResponse(post(endpoint, token, method, name, body), id)
        val error = response.optJSONObject("error")
        if (error != null) throw IllegalStateException("MCP $method 失败：${error.optString("message", "server error").let { if (token.isBlank()) it else it.replace(token, "[redacted]") }.take(300)}")
        require(response.opt("id")?.toString() == id.toString()) { "MCP 响应 ID 与请求不匹配。" }
        return response
    }

    private fun post(endpoint: URL, token: String, method: String, name: String?, body: JSONObject): String {
        val connection = endpoint.openConnection() as HttpURLConnection
        val requestThread = Thread.currentThread()
        activeConnections[requestThread] = connection
        try {
            checkRequestNotInterrupted()
            connection.requestMethod = "POST"
            connection.connectTimeout = 8_000
            connection.readTimeout = if (method == "tools/call") 150_000 else 8_000
            connection.instanceFollowRedirects = false
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Accept", "application/json, text/event-stream")
            connection.setRequestProperty("MCP-Protocol-Version", PROTOCOL_VERSION)
            connection.setRequestProperty("Mcp-Method", method)
            if (!name.isNullOrBlank()) connection.setRequestProperty("Mcp-Name", encodeHeaderName(name))
            if (token.isNotBlank()) connection.setRequestProperty("Authorization", "Bearer $token")
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                while (true) {
                    checkRequestNotInterrupted()
                    val count = input.read(buffer)
                    if (count < 0) break
                    require(output.size() + count <= MAX_BODY_BYTES) { "MCP 响应超过 512 KiB。" }
                    output.write(buffer, 0, count)
                }
                output.toString(Charsets.UTF_8.name())
            }.orEmpty()
            if (status !in 200..299) {
                throw IllegalStateException("MCP HTTP $status")
            }
            return raw
        } finally {
            activeConnections.remove(requestThread, connection)
            connection.disconnect()
        }
    }

    private fun checkRequestNotInterrupted() {
        if (Thread.currentThread().isInterrupted) {
            throw InterruptedException("MCP request cancelled")
        }
    }

    private fun parseResponse(raw: String, expectedId: Int): JSONObject {
        if (raw.isBlank()) throw IllegalStateException("MCP 请求没有返回 JSON-RPC 响应。")
        val trimmed = raw.trim()
        if (trimmed.startsWith("{")) return JSONObject(trimmed)
        val data = trimmed.lineSequence()
            .filter { it.startsWith("data:") }
            .map { it.removePrefix("data:").trim() }
            .filter { it.isNotBlank() && it != "[DONE]" }
            .toList()
        for (candidate in data.asReversed()) {
            try {
                val parsed = JSONObject(candidate)
                if (parsed.opt("id")?.toString() == expectedId.toString()) return parsed
            } catch (_: Exception) { }
        }
        throw IllegalStateException("MCP 返回了无法识别的 JSON/SSE 响应。")
    }
}
