package dev.feiyu.faar

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Bounded model discovery for OpenAI-compatible, Anthropic and Gemini providers. */
object ProviderModelCatalog {
    private const val MAX_RESPONSE_BYTES = 256 * 1024
    private const val MAX_MODELS = 200

    fun modelsEndpoint(base: String): URL {
        val endpoint = URL(base.trim().trimEnd('/') + "/models")
        val localHttp = endpoint.protocol == "http" &&
            endpoint.host.lowercase() in setOf("localhost", "127.0.0.1")
        require(endpoint.protocol == "https" || localHttp) {
            "模型目录只允许 HTTPS，或本机 localhost/127.0.0.1 HTTP。"
        }
        validateBase(endpoint)
        return endpoint
    }

    fun anthropicModelsEndpoint(base: String): URL {
        val endpoint = URL(base.trim().trimEnd('/') + "/models")
        require(endpoint.protocol == "https") { "Anthropic 模型目录必须使用 HTTPS。" }
        validateBase(endpoint)
        return endpoint
    }

    fun geminiModelsEndpoint(base: String): URL {
        // Gemini's OpenAI-compatible endpoint appends /openai to the same
        // API root. Model discovery must use Google's native /v1beta/models
        // endpoint, not /openai/v1beta/models.
        val root = base.trim().trimEnd('/').removeSuffix("/openai")
        val versioned = if (root.endsWith("/v1beta")) root else "$root/v1beta"
        val endpoint = URL("$versioned/models")
        require(endpoint.protocol == "https") { "Gemini 模型目录必须使用 HTTPS。" }
        validateBase(endpoint)
        return endpoint
    }

    private fun validateBase(endpoint: URL) {
        require(endpoint.host.isNotBlank() && endpoint.userInfo == null && endpoint.query == null && endpoint.ref == null) {
            "API Base URL 不应包含用户名、密码、查询参数或片段。"
        }
    }

    fun parseModelIds(payload: String): List<String> {
        require(payload.length <= MAX_RESPONSE_BYTES) { "模型目录响应超过 256 KiB。" }
        val data = JSONObject(payload).optJSONArray("data") ?: return emptyList()
        val result = linkedSetOf<String>()
        for (index in 0 until minOf(data.length(), MAX_MODELS)) {
            val id = data.optJSONObject(index)?.optString("id").orEmpty().trim()
            if (validModelId(id)) result.add(id)
        }
        return result.toList()
    }

    fun parseAnthropicModelIds(payload: String): List<String> = parseModelIds(payload)

    fun parseGeminiModelIds(payload: String): List<String> {
        require(payload.length <= MAX_RESPONSE_BYTES) { "模型目录响应超过 256 KiB。" }
        val models = JSONObject(payload).optJSONArray("models") ?: return emptyList()
        val result = linkedSetOf<String>()
        for (index in 0 until minOf(models.length(), MAX_MODELS)) {
            val model = models.optJSONObject(index) ?: continue
            val methods = model.optJSONArray("supportedGenerationMethods") ?: continue
            val supportsGenerate = (0 until methods.length()).any { methods.optString(it) == "generateContent" }
            if (!supportsGenerate) continue
            val id = model.optString("name").removePrefix("models/").trim()
            if (validGeminiModelId(id)) result.add(id)
        }
        return result.toList()
    }

    private fun validGeminiModelId(id: String): Boolean = id.matches(Regex("[A-Za-z0-9._-]{1,128}"))

    private fun validModelId(id: String): Boolean =
        id.isNotEmpty() && id.length <= 160 && id.none { it.isISOControl() }

    fun fetch(base: String, apiKey: String, timeoutMs: Int = 8_000): List<String> {
        val payload = get(modelsEndpoint(base), timeoutMs, mapOf("Authorization" to "Bearer $apiKey").takeIf { apiKey.isNotBlank() }.orEmpty())
        return parseModelIds(payload)
    }

    fun fetchAnthropic(base: String, apiKey: String, timeoutMs: Int = 8_000): List<String> {
        require(apiKey.isNotBlank()) { "Anthropic API Key 不能为空。" }
        val payload = get(
            anthropicModelsEndpoint(base),
            timeoutMs,
            mapOf("x-api-key" to apiKey, "anthropic-version" to "2023-06-01")
        )
        return parseAnthropicModelIds(payload)
    }

    fun fetchGemini(base: String, apiKey: String, timeoutMs: Int = 8_000): List<String> {
        require(apiKey.isNotBlank()) { "Gemini API Key 不能为空。" }
        val payload = get(geminiModelsEndpoint(base), timeoutMs, mapOf("x-goog-api-key" to apiKey))
        return parseGeminiModelIds(payload)
    }

    private fun get(endpoint: URL, timeoutMs: Int, headers: Map<String, String>): String {
        require(timeoutMs in 1_000..20_000) { "Timeout is outside the allowed range." }
        val connection = endpoint.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = timeoutMs
            connection.readTimeout = timeoutMs
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            headers.forEach { (name, value) -> if (value.isNotBlank()) connection.setRequestProperty(name, value) }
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
            return output.toString(Charsets.UTF_8.name())
        } finally {
            connection.disconnect()
        }
    }
}
