package dev.feiyu.faar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiVisionCapabilityPolicyTest {
    @Test fun visualToolAvailabilityIsNotGatedByModelName() {
        assertTrue(AiVisionCapabilityPolicy.canExposeVisualTool(AiModelChoice("deepseek", "deepseek-flash")))
        assertTrue(AiVisionCapabilityPolicy.canExposeVisualTool(AiModelChoice("deepseek", "deepseek-chat")))
        assertTrue(AiVisionCapabilityPolicy.canExposeVisualTool(AiModelChoice("custom", "vendor-arbitrary-model-id")))
        assertTrue(AiVisionCapabilityPolicy.canExposeVisualTool(AiModelChoice("new-provider", "vision-latest-2027")))
        assertTrue(AiVisionCapabilityPolicy.canExposeVisualTool(AiModelChoice("custom", "future-model-family-9")))
        assertFalse(AiVisionCapabilityPolicy.canExposeVisualTool(AiModelChoice("custom", "")))
    }

    @Test fun knownVisionModelsAreRecognizedAsHints() {
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("openai", "gpt-6")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("anthropic", "claude-sonnet-4-5")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("anthropic", "claude-opus-4-5")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("anthropic", "claude-haiku-4-5")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("gemini", "gemini-2.5-pro")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("qwen", "qwen2.5-vl-72b")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("qwen", "qwen3.5-plus")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("deepseek", "deepseek-flash")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("deepseek", "deepseek-vl2")))
    }

    @Test fun commonVisionModelIdsAreRecognizedAcrossCompatibleGateways() {
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("siliconflow", "Qwen/Qwen2.5-VL-72B-Instruct")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("custom", "my-llava-vision")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("custom", "OpenGVLab/InternVL2")))
        assertTrue(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("custom", "pixtral-large")))
    }

    @Test fun textOnlyModelsAreNotMislabelledAsKnownVisionModels() {
        assertFalse(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("deepseek", "deepseek-chat")))
        assertFalse(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("deepseek", "deepseek-reasoner")))
        assertFalse(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("qwen", "qwen-plus")))
        assertFalse(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("custom", "my-text-model")))
        assertFalse(AiVisionCapabilityPolicy.isKnownVisionModel(AiModelChoice("custom", "")))
    }
}
