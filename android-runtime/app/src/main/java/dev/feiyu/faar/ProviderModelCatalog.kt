package dev.feiyu.faar

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Bounded model discovery for OpenAI-compatible providers. Never logs credentials. */
object ProviderModelCatalog {
    private const val MAX_RESPONSE_BYTES = 256 * 1024
    private const val MAX_MODELS = 200

    fun modelsEndpoint(base: String): URL {
        val endpoint = URL(base.trim().trimEnd('/') + "/models")
        val localHttp = endpoint.protocol == "http" &&
            endpoint.host.lowercase() in setOf("localhost", "127.0.0.1", "::1", "[::1]")
        require(endpoint.protocol == "https" || localHttp) {
            "模型目录只允许 HTTPS，或本机 localhost/127.0.0.1 HTTP。"
        }
        require(endpoint.userInfo == null && endpoint.query == null && endpoint.ref == null) {
            "API Base URL 不应包含用户名、密码、查询参数或片段。"
        }
        return endpoint
    }

    fun parseModelIds(payload: String): List<String> {
        require(payload.length <= MAX_RESPONSE_BYTES) { "模型目录响应超过 256 KiB。" }
        val data = JSONObject(payload).optJSONArray("data") ?: return emptyList()
        val result = linkedSetOf<String>()
        for (index in 0 until minOf(data.length(), MAX_MODELS)) {
            val id = data.optJSONObject(index)?.optString("id").orEmpty().trim()
            if (id.isNotEmpty() && id.length <= 160 && id.none { it.isISOControl() }) result.add(id)
        }
        return result.toList()
    }

    fun fetch(base: String, apiKey: String, timeoutMs: Int = 8_000): List<String> {
        require(timeoutMs in 1_000..20_000) { "Timeout is outside the allowed range." }
        val connection = modelsEndpoint(base).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = timeoutMs
            connection.readTimeout = timeoutMs
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            if (apiKey.isNotBlank()) connection.setRequestProperty("Authorization", "Bearer $apiKey")
            val status = connection.responseCode
            if (status !in 200..299) throw IllegalStateException("模型目录请求失败：HTTP $status")
            val output = java.io.ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(4096)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    require(output.size() + count <= MAX_RESPONSE_BYTES) { "模型目录响应超过 256 KiB。" }
                    output.write(buffer, 0, count)
                }
            }
            return parseModelIds(output.toString(Charsets.UTF_8.name()))
        } finally {
            connection.disconnect()
        }
    }
}
