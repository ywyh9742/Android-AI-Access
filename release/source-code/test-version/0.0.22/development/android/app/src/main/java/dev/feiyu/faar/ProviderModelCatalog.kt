package dev.feiyu.faar

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/** Bounded model discovery for OpenAI-compatible, Anthropic and Gemini providers. */
data class ModelCatalogSnapshot(
    val models: List<String>,
    val refreshedAtEpochMs: Long,
    val stale: Boolean = false,
    val error: String? = null
)

/** Last-known-good model catalogs; credentials are never retained in the cache. */
object ProviderModelCatalog {
    private const val MAX_RESPONSE_BYTES = 256 * 1024
    private const val MAX_MODELS = 200
    private const val MAX_CATALOG_PAGES = 5
    private const val CACHE_TTL_MS = 30 * 60 * 1000L
    private const val PERSISTENT_CACHE_STORE = "faar_ai_model_catalog_cache"
    private val cache = ConcurrentHashMap<String, ModelCatalogSnapshot>()

    fun modelsEndpoint(base: String): URL {
        val endpoint = URL(base.trim().trimEnd('/') + "/models")
        val localHost = endpoint.host.lowercase().removePrefix("[").removeSuffix("]")
        val localHttp = endpoint.protocol == "http" &&
            localHost in setOf("localhost", "127.0.0.1", "::1")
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
        require(data.length() <= MAX_MODELS) { "单页模型数量超过 $MAX_MODELS 个安全上限。" }
        for (index in 0 until data.length()) {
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
        require(models.length() <= MAX_MODELS) { "单页模型数量超过 $MAX_MODELS 个安全上限。" }
        for (index in 0 until models.length()) {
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

    /**
     * Force a bounded refresh and preserve the last successful non-empty catalog
     * if the provider is temporarily unavailable or returns an invalid/empty list.
     */
    fun refreshCached(
        providerId: String,
        base: String,
        apiKey: String,
        timeoutMs: Int = 8_000,
        fetcher: () -> List<String>
    ): ModelCatalogSnapshot {
        require(providerId.isNotBlank()) { "Provider id must not be blank." }
        val identity = buildString {
            append(providerId).append('|').append(base.trim().trimEnd('/')).append('|')
            append(sha256(apiKey))
        }
        val key = sha256(identity)
        return try {
            val models = fetcher().distinct().filter { validModelId(it) }
            require(models.isNotEmpty()) { "服务没有返回可用模型 ID；保留上次成功的模型目录。" }
            require(models.size <= MAX_MODELS) { "模型目录超过 $MAX_MODELS 个安全上限；未保存不完整列表。" }
            ModelCatalogSnapshot(models, System.currentTimeMillis()).also { cache[key] = it }
        } catch (error: Exception) {
            val previous = cache[key]
            if (previous != null) previous.copy(
                stale = true,
                error = (error.message ?: error.javaClass.simpleName).take(240)
            ) else ModelCatalogSnapshot(
                emptyList(), 0L, stale = true,
                error = (error.message ?: error.javaClass.simpleName).take(240)
            )
        }
    }

    fun cached(providerId: String, base: String, apiKey: String): ModelCatalogSnapshot? {
        val identity = providerId + "|" + base.trim().trimEnd('/') + "|" + sha256(apiKey)
        val snapshot = cache[sha256(identity)] ?: return null
        return if (System.currentTimeMillis() - snapshot.refreshedAtEpochMs <= CACHE_TTL_MS) snapshot
        else snapshot.copy(stale = true)
    }

    /** Persistent last-known-good cache; only model IDs and timestamps are stored. */
    fun cached(context: Context, providerId: String, base: String, apiKey: String): ModelCatalogSnapshot? {
        cached(providerId, base, apiKey)?.let { return it }
        val key = persistentCacheKey(providerId, base, apiKey)
        val raw = context.getSharedPreferences(PERSISTENT_CACHE_STORE, Context.MODE_PRIVATE)
            .getString(key, null) ?: return null
        return try {
            val stored = JSONObject(raw)
            val refreshedAt = stored.optLong("refreshedAtEpochMs", 0L)
            val array = stored.optJSONArray("models") ?: return null
            val models = linkedSetOf<String>()
            for (index in 0 until array.length()) {
                val model = array.optString(index).trim()
                if (validModelId(model)) models.add(model)
            }
            if (models.isEmpty() || refreshedAt <= 0L) return null
            val snapshot = ModelCatalogSnapshot(models.toList(), refreshedAt)
            cache[key] = snapshot
            snapshot.copy(stale = System.currentTimeMillis() - refreshedAt > CACHE_TTL_MS)
        } catch (_: Exception) {
            null
        }
    }

    fun refreshCached(
        context: Context,
        providerId: String,
        base: String,
        apiKey: String,
        timeoutMs: Int = 8_000,
        fetcher: () -> List<String>
    ): ModelCatalogSnapshot {
        val previous = cached(context, providerId, base, apiKey)
        val refreshed = refreshCached(providerId, base, apiKey, timeoutMs, fetcher)
        if (!refreshed.stale && refreshed.models.isNotEmpty()) {
            val key = persistentCacheKey(providerId, base, apiKey)
            val stored = JSONObject()
                .put("refreshedAtEpochMs", refreshed.refreshedAtEpochMs)
                .put("models", JSONArray(refreshed.models))
            context.getSharedPreferences(PERSISTENT_CACHE_STORE, Context.MODE_PRIVATE)
                .edit().putString(key, stored.toString()).apply()
            return refreshed
        }
        if (previous != null && previous.models.isNotEmpty()) {
            return previous.copy(
                stale = true,
                error = refreshed.error ?: "模型目录刷新失败，正在使用上次成功的列表。"
            ).also { cache[persistentCacheKey(providerId, base, apiKey)] = it }
        }
        return refreshed
    }

    private fun persistentCacheKey(providerId: String, base: String, apiKey: String): String {
        val identity = providerId + "|" + base.trim().trimEnd('/') + "|" + sha256(apiKey)
        return sha256(identity)
    }

    /** Clear ephemeral model catalogs when a provider configuration is removed. */
    fun clearCachedData(context: Context) {
        cache.clear()
        context.getSharedPreferences(PERSISTENT_CACHE_STORE, Context.MODE_PRIVATE)
            .edit().clear().apply()
    }

    internal fun clearMemoryCacheForTests() {
        cache.clear()
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }

    fun fetch(base: String, apiKey: String, timeoutMs: Int = 8_000): List<String> =
        fetchCursorPages(
            modelsEndpoint(base), timeoutMs,
            mapOf("Authorization" to "Bearer $apiKey").takeIf { apiKey.isNotBlank() }.orEmpty(),
            cursorQuery = "after",
            parser = ::parseModelIds,
            nextCursor = { root ->
                if (!root.optBoolean("has_more", false)) null
                else root.optString("last_id").takeIf { it.isNotBlank() }
                    ?: root.optJSONArray("data")?.let { data ->
                        data.optJSONObject(data.length() - 1)?.optString("id")?.takeIf { it.isNotBlank() }
                    }
            }
        )

    fun fetchAnthropic(base: String, apiKey: String, timeoutMs: Int = 8_000): List<String> {
        require(apiKey.isNotBlank()) { "Anthropic API Key 不能为空。" }
        return fetchCursorPages(
            anthropicModelsEndpoint(base), timeoutMs,
            mapOf("x-api-key" to apiKey, "anthropic-version" to "2023-06-01"),
            cursorQuery = "after_id",
            parser = ::parseAnthropicModelIds,
            nextCursor = { root ->
                if (!root.optBoolean("has_more", false)) null
                else root.optString("last_id").takeIf { it.isNotBlank() }
                    ?: root.optJSONArray("data")?.let { data ->
                        data.optJSONObject(data.length() - 1)?.optString("id")?.takeIf { it.isNotBlank() }
                    }
            }
        )
    }

    fun fetchGemini(base: String, apiKey: String, timeoutMs: Int = 8_000): List<String> {
        require(apiKey.isNotBlank()) { "Gemini API Key 不能为空。" }
        return fetchCursorPages(
            geminiModelsEndpoint(base), timeoutMs,
            mapOf("x-goog-api-key" to apiKey),
            cursorQuery = "pageToken",
            parser = ::parseGeminiModelIds,
            nextCursor = { root -> root.optString("nextPageToken").takeIf { it.isNotBlank() } }
        )
    }

    private fun fetchCursorPages(
        firstEndpoint: URL,
        timeoutMs: Int,
        headers: Map<String, String>,
        cursorQuery: String,
        parser: (String) -> List<String>,
        nextCursor: (JSONObject) -> String?
    ): List<String> {
        val models = linkedSetOf<String>()
        val seenCursors = mutableSetOf<String>()
        var cursor: String? = null
        repeat(MAX_CATALOG_PAGES) { page ->
            val endpoint = if (cursor == null) firstEndpoint else URL(
                firstEndpoint.toString() +
                    (if (firstEndpoint.query == null) "?" else "&") +
                    cursorQuery + "=" + java.net.URLEncoder.encode(cursor, Charsets.UTF_8.name())
            )
            val payload = get(endpoint, timeoutMs, headers)
            models.addAll(parser(payload))
            val next = nextCursor(JSONObject(payload)) ?: return models.toList()
            require(models.size < MAX_MODELS) { "模型目录超过 $MAX_MODELS 个安全上限；未返回不完整列表。" }
            require(seenCursors.add(next)) { "模型目录分页游标重复，已停止读取。" }
            cursor = next
            if (page == MAX_CATALOG_PAGES - 1) throw IllegalStateException("模型目录超过 $MAX_CATALOG_PAGES 页安全读取上限；未返回不完整列表。")
        }
        return models.take(MAX_MODELS)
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
