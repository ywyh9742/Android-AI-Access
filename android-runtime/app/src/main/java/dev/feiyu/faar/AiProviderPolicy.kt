package dev.feiyu.faar

import java.net.URL

/** Narrow policy for unauthenticated, on-device OpenAI-compatible endpoints. */
object AiProviderPolicy {
    /**
     * Never send provider credentials over cleartext transport. Plain HTTP is
     * permitted only for explicitly local inference endpoints.
     */
    fun validateEndpoint(endpoint: URL) {
        val host = endpoint.host.lowercase().removePrefix("[").removeSuffix("]")
        val localHttp = endpoint.protocol == "http" &&
            host in setOf("localhost", "127.0.0.1", "::1")
        require(endpoint.protocol == "https" || localHttp) {
            "远程模型服务必须使用 HTTPS；HTTP 仅允许 localhost、127.0.0.1 或 ::1 本机端点。"
        }
        require(endpoint.host.isNotBlank() && endpoint.userInfo == null &&
            endpoint.query == null && endpoint.ref == null) {
            "API 地址不能包含用户名、密码、查询参数或片段。"
        }
    }

    fun isChatReady(providerId: String, base: String, modelId: String, apiKey: String): Boolean =
        base.isNotBlank() && modelId.isNotBlank() &&
            (apiKey.isNotBlank() || allowsEmptyApiKey(providerId, base))

    fun allowsEmptyApiKey(providerId: String, base: String): Boolean {
        if (providerId != "custom") return false
        return try {
            val endpoint = URL(base.trim())
            endpoint.protocol == "http" &&
                endpoint.host.lowercase().removePrefix("[").removeSuffix("]") in setOf("localhost", "127.0.0.1", "::1") &&
                endpoint.userInfo == null && endpoint.query == null && endpoint.ref == null
        } catch (_: Exception) { false }
    }
}
