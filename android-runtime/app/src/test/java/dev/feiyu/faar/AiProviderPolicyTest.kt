package dev.feiyu.faar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiProviderPolicyTest {
    @Test fun customLoopbackCanOmitKeyForLocalInference() {
        assertTrue(AiProviderPolicy.allowsEmptyApiKey("custom", "http://127.0.0.1:11434/v1"))
        assertTrue(AiProviderPolicy.allowsEmptyApiKey("custom", "http://localhost:11434/v1"))
    }
    @Test fun remoteOrNonCustomEndpointsCannotOmitKey() {
        assertFalse(AiProviderPolicy.allowsEmptyApiKey("custom", "http://192.168.1.5:11434/v1"))
        assertFalse(AiProviderPolicy.allowsEmptyApiKey("custom", "https://api.example.com/v1"))
        assertFalse(AiProviderPolicy.allowsEmptyApiKey("deepseek", "http://127.0.0.1:11434/v1"))
        assertFalse(AiProviderPolicy.allowsEmptyApiKey("custom", "http://127.0.0.2:11434/v1"))
    }
}
