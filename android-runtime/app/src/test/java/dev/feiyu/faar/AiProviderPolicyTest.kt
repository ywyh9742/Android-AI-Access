package dev.feiyu.faar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URL

class AiProviderPolicyTest {
    @Test fun customLoopbackCanOmitKeyForLocalInference() {
        assertTrue(AiProviderPolicy.allowsEmptyApiKey("custom", "http://127.0.0.1:11434/v1"))
        assertTrue(AiProviderPolicy.allowsEmptyApiKey("custom", "http://localhost:11434/v1"))
        assertTrue(AiProviderPolicy.allowsEmptyApiKey("custom", "http://[::1]:11434/v1"))
    }
    @Test fun remoteOrNonCustomEndpointsCannotOmitKey() {
        assertFalse(AiProviderPolicy.allowsEmptyApiKey("custom", "http://192.168.1.5:11434/v1"))
        assertFalse(AiProviderPolicy.allowsEmptyApiKey("custom", "https://api.example.com/v1"))
        assertFalse(AiProviderPolicy.allowsEmptyApiKey("deepseek", "http://127.0.0.1:11434/v1"))
        assertFalse(AiProviderPolicy.allowsEmptyApiKey("custom", "http://127.0.0.2:11434/v1"))
    }

    @Test fun providerTransportAllowsHttpsAndOnlyLocalHttp() {
        AiProviderPolicy.validateEndpoint(URL("https://api.example.com/v1/chat"))
        AiProviderPolicy.validateEndpoint(URL("http://127.0.0.1:11434/v1/chat"))
        AiProviderPolicy.validateEndpoint(URL("http://localhost:11434/v1/chat"))
    }

    @Test fun providerTransportRejectsRemoteHttpAndCredentialOrQueryUrls() {
        val invalid = listOf(
            "http://api.example.com/v1/chat",
            "http://192.168.1.10:11434/v1/chat",
            "https://user:password@api.example.com/v1/chat",
            "https://api.example.com/v1/chat?token=secret",
            "https://api.example.com/v1/chat#fragment"
        )
        invalid.forEach { value ->
            try {
                AiProviderPolicy.validateEndpoint(URL(value))
                throw AssertionError("Unsafe provider endpoint was accepted: $value")
            } catch (_: IllegalArgumentException) { }
        }
    }
}
