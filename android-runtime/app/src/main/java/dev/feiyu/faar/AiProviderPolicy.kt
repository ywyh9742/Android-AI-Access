package dev.feiyu.faar

import java.net.URL

/** Narrow policy for unauthenticated, on-device OpenAI-compatible endpoints. */
object AiProviderPolicy {
    fun allowsEmptyApiKey(providerId: String, base: String): Boolean = try {
        if (providerId != "custom") return false
        val endpoint = URL(base.trim())
        endpoint.protocol == "http" && endpoint.host.lowercase() in setOf("localhost", "127.0.0.1") &&
            endpoint.userInfo == null && endpoint.query == null && endpoint.ref == null
    } catch (_: Exception) { false }
}
