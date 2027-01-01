package dev.feiyu.faar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiVisionCapabilityPolicyTest {
    @Test fun mainstreamVisionModelsAreRecognized() {
        assertTrue(AiVisionCapabilityPolicy.supports(AiModelChoice("openai", "gpt-6")))
        assertTrue(AiVisionCapabilityPolicy.supports(AiModelChoice("anthropic", "claude-sonnet-4-5")))
        assertTrue(AiVisionCapabilityPolicy.supports(AiModelChoice("anthropic", "claude-opus-4-5")))
        assertTrue(AiVisionCapabilityPolicy.supports(AiModelChoice("anthropic", "claude-haiku-4-5")))
        assertTrue(AiVisionCapabilityPolicy.supports(AiModelChoice("gemini", "gemini-2.5-pro")))
        assertTrue(AiVisionCapabilityPolicy.supports(AiModelChoice("qwen", "qwen2.5-vl-72b")))
    }

    @Test fun textOnlyAndUnknownModelsDoNotReceiveVisualTool() {
        assertFalse(AiVisionCapabilityPolicy.supports(AiModelChoice("deepseek", "deepseek-chat")))
        assertFalse(AiVisionCapabilityPolicy.supports(AiModelChoice("qwen", "qwen-plus")))
        assertFalse(AiVisionCapabilityPolicy.supports(AiModelChoice("custom", "my-text-model")))
    }

    @Test fun customVisionModelsCanOptInThroughModelId() {
        assertTrue(AiVisionCapabilityPolicy.supports(AiModelChoice("custom", "my-llava-vision")))
    }
}
