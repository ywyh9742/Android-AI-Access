package dev.feiyu.faar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiRequestFailureClassifierTest {
    @Test fun classifiesAuthenticationAndQuotaFailures() {
        val auth = AiRequestFailureClassifier.message(401, null, "invalid_api_key", "secret-key")
        assertTrue(auth.contains("认证失败"))
        val quota = AiRequestFailureClassifier.message(429, "17", "rate_limit", "secret-key")
        assertTrue(quota.contains("限流"))
        assertTrue(quota.contains("17 秒"))
    }

    @Test fun warnsThatServerErrorsMayHaveBeenBilledAndDoesNotExposeCredentials() {
        val message = AiRequestFailureClassifier.message(
            502,
            null,
            """{"error":"upstream failed","authorization":"Bearer secret-key","api_key=secret-key"}""",
            "secret-key"
        )
        assertTrue(message.contains("可能已被服务商处理并计费"))
        assertTrue(message.contains("不自动重放"))
        assertFalse(message.contains("secret-key"))
        assertTrue(message.contains("[redacted]"))
    }

    @Test fun distinguishesDnsFailureFromPossiblePostSendTimeout() {
        val dns = AiRequestFailureClassifier.networkMessage(java.net.UnknownHostException("host"))
        assertTrue(dns.contains("请求未建立"))
        val timeout = AiRequestFailureClassifier.networkMessage(java.net.SocketTimeoutException("read timed out"))
        assertTrue(timeout.contains("timed out"))
        assertTrue(timeout.contains("可能已到达服务商"))
    }
    @Test fun explainsBadRequestsWithoutSuggestingBlindRetries() {
        val message = AiRequestFailureClassifier.message(400, null, "invalid model", "secret")
        assertTrue(message.contains("模型 ID"))
        assertFalse(message.contains("自动重放"))
    }
}
