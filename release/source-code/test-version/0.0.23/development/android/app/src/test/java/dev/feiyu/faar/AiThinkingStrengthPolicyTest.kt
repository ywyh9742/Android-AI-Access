package dev.feiyu.faar

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class AiThinkingStrengthPolicyTest {
    @Test fun deepSeekUsesDocumentedEffortValues() {
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("deepseek", "deepseek-flash"), "deep")
        assertEquals("enabled", body.getJSONObject("thinking").getString("type"))
        assertEquals("max", body.getString("reasoning_effort"))
        assertTrue(body.getInt("max_tokens") >= 32768)
    }

    @Test fun qwenEnablesThinkingAndSetsBudget() {
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("qwen", "qwen4-max"), "enhanced")
        assertEquals("high", body.getString("reasoning_effort"))
        assertTrue(body.getInt("max_tokens") >= 6144)
        assertFalse(body.has("enable_thinking"))
        assertFalse(body.has("thinking_budget"))
    }

    @Test fun qwenThreePointFiveDoesNotAdvertiseNonStreamingEffortControls() {
        assertFalse(AiThinkingStrengthPolicy.supports(AiModelChoice("qwen", "qwen3.5-plus")))
    }

    @Test fun qwenThreePointEightMapsThreeLevelsToSupportedEfforts() {
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("qwen", "qwen3.8-max"), "enhanced")
        assertEquals("medium", body.getString("reasoning_effort"))
        assertFalse(body.has("thinking_budget"))
    }

    @Test fun geminiThreeUsesThinkingLevelInsteadOfBudget() {
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("gemini", "gemini-3-pro-preview"), "deep")
        val config = body.getJSONObject("generationConfig").getJSONObject("thinkingConfig")
        assertEquals("HIGH", config.getString("thinkingLevel"))
        assertFalse(config.has("thinkingBudget"))
    }

    @Test fun geminiThreeProOffersOnlyDocumentedLowAndHighLevels() {
        val choice = AiModelChoice("gemini", "gemini-3-pro-preview")
        assertEquals(listOf("standard", "enhanced", "deep"), AiThinkingStrengthPolicy.availableEfforts(choice))
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, choice, "deep")
        assertEquals("HIGH", body.getJSONObject("generationConfig")
            .getJSONObject("thinkingConfig").getString("thinkingLevel"))
    }

    @Test fun geminiTwentyFiveUsesThinkingBudget() {
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("gemini", "gemini-2.5-pro"), "standard")
        val config = body.getJSONObject("generationConfig").getJSONObject("thinkingConfig")
        assertEquals(1024, config.getInt("thinkingBudget"))
    }

    @Test fun openAiGptSixUsesSupportedReasoningEffort() {
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("openai", "gpt-6.3-astra"), "enhanced")
        assertEquals("medium", body.getString("reasoning_effort"))
        assertTrue(body.getInt("max_completion_tokens") >= 5120)
    }

    @Test fun openAiGptSixDeepUsesHighestChatCompletionsEffort() {
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("openai", "gpt-6.3-astra"), "deep")
        assertEquals("xhigh", body.getString("reasoning_effort"))
        assertTrue(body.getInt("max_completion_tokens") >= 32768)
    }

    @Test fun claudeFourSixDeepUsesMaximumSupportedEffort() {
        val body = JSONObject().put("max_tokens", 2048)
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("anthropic", "claude-opus-4-6"), "deep")
        assertEquals("max", body.getJSONObject("output_config").getString("effort"))
        assertTrue(body.getInt("max_tokens") >= 32768)
    }

    @Test fun geminiTwentyFiveProDeepUsesMaximumThinkingBudget() {
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("gemini", "gemini-2.5-pro"), "deep")
        val config = body.getJSONObject("generationConfig")
        assertEquals(32768, config.getJSONObject("thinkingConfig").getInt("thinkingBudget"))
        assertTrue(config.getInt("maxOutputTokens") >= 34816)
    }

    @Test fun claudeFourFiveDeepUsesMaximumLegacyThinkingBudget() {
        val body = JSONObject().put("max_tokens", 2048)
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("anthropic", "claude-opus-4-5"), "deep")
        assertEquals("enabled", body.getJSONObject("thinking").getString("type"))
        assertEquals(32768, body.getJSONObject("thinking").getInt("budget_tokens"))
        assertTrue(body.getInt("max_tokens") >= 33792)
    }

    @Test fun claudeFourSevenUsesAdaptiveThinking() {
        val body = JSONObject().put("max_tokens", 2048)
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("anthropic", "claude-opus-4-7"), "deep")
        assertEquals("adaptive", body.getJSONObject("thinking").getString("type"))
        assertEquals("max", body.getJSONObject("output_config").getString("effort"))
        assertTrue(body.getInt("max_tokens") >= 32768)
        assertFalse(body.getJSONObject("thinking").has("budget_tokens"))
    }

    @Test fun geminiImageModelUsesOnlySupportedMinimalAndHighLevels() {
        val choice = AiModelChoice("gemini", "gemini-3.1-flash-lite-image")
        assertEquals(listOf("standard", "deep"), AiThinkingStrengthPolicy.availableEfforts(choice))
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, choice, "standard")
        assertEquals("MINIMAL", body.getJSONObject("generationConfig")
            .getJSONObject("thinkingConfig").getString("thinkingLevel"))
    }

    @Test fun unsupportedModelsReceiveNoThinkingParameters() {
        val body = JSONObject().put("model", "custom-chat")
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("custom", "custom-chat"), "deep")
        assertEquals(1, body.length())
    }

    @Test fun strongestSupportedReasoningIsTheDefaultForChatAndHall() {
        assertEquals("deep", AiThinkingStrengthPolicy.defaultEffort(AiModelChoice("openai", "gpt-6.3-astra")))
        assertEquals("deep", AiThinkingStrengthPolicy.defaultEffort(AiModelChoice("deepseek", "deepseek-flash")))
        assertEquals("deep", AiThinkingStrengthPolicy.defaultEffort(AiModelChoice("gemini", "gemini-3-pro-preview")))
        assertEquals("standard", AiThinkingStrengthPolicy.defaultEffort(AiModelChoice("custom", "custom-chat")))
    }
}
