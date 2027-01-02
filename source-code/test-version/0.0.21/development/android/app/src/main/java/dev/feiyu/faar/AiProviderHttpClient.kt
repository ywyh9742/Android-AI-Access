package dev.feiyu.faar

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * HTTP transport for provider requests. It owns HTTP policy and response bounds;
 * Activity code only supplies lifecycle cancellation and tracks the active connection.
 */
class AiProviderHttpClient(
    private val isCancelled: () -> Boolean,
    private val onConnectionChanged: (HttpURLConnection?) -> Unit
) {
    fun post(
        endpoint: URL,
        key: String,
        body: JSONObject,
        anthropic: Boolean,
        gemini: Boolean,
        timeoutBudgetMs: Long
    ): JSONObject {
        checkNotCancelled()
        AiProviderPolicy.validateEndpoint(endpoint)
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = minOf(15_000L, timeoutBudgetMs).coerceAtLeast(1L).toInt()
            readTimeout = minOf(60_000L, timeoutBudgetMs).coerceAtLeast(1L).toInt()
            doOutput = true
            instanceFollowRedirects = false
            setRequestProperty("Content-Type", "application/json")
            when {
                anthropic -> {
                    setRequestProperty("x-api-key", key)
                    setRequestProperty("anthropic-version", "2023-06-01")
                }
                gemini -> setRequestProperty("x-goog-api-key", key)
                else -> if (key.isNotBlank()) setRequestProperty("Authorization", "Bearer $key")
            }
        }
        try {
            onConnectionChanged(connection)
            checkNotCancelled()
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code in 300..399) {
                throw IllegalStateException("服务端要求跳转（HTTP $code），已阻止自动跳转以保护 API Key")
            }
            val stream = if (code in 200..299) connection.inputStream
                else (connection.errorStream ?: throw IllegalStateException("服务商没有返回错误详情"))
            val response = stream.use { readBounded(it, MAX_RESPONSE_BYTES) }
            if (code !in 200..299) {
                throw IllegalStateException(AiRequestFailureClassifier.message(
                    code, connection.getHeaderField("Retry-After"), response, key
                ))
            }
            return JSONObject(response)
        } finally {
            try { connection.disconnect() } catch (_: Exception) { }
            try { onConnectionChanged(null) } catch (_: Exception) { }
        }
    }

    private fun checkNotCancelled() {
        if (isCancelled() || Thread.currentThread().isInterrupted) {
            throw InterruptedException("AI request cancelled")
        }
    }

    private fun readBounded(stream: java.io.InputStream, maxBytes: Int): String {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            checkNotCancelled()
            val count = stream.read(buffer)
            if (count < 0) break
            require(output.size() + count <= maxBytes) { "模型响应超过 1 MB，已停止读取" }
            output.write(buffer, 0, count)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    companion object {
        private const val MAX_RESPONSE_BYTES = 1024 * 1024
    }
}
