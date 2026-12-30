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
    }

    @Test fun qwenEnablesThinkingAndSetsBudget() {
        val body = JSONObject()
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("qwen", "qwen4-max"), "enhanced")
        assertTrue(body.getBoolean("enable_thinking"))
        assertEquals(4096, body.getInt("thinking_budget"))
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
        assertEquals(listOf("standard", "deep"), AiThinkingStrengthPolicy.availableEfforts(choice))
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

    @Test fun unsupportedModelsReceiveNoThinkingParameters() {
        val body = JSONObject().put("model", "custom-chat")
        AiThinkingStrengthPolicy.apply(body, AiModelChoice("custom", "custom-chat"), "deep")
        assertEquals(1, body.length())
    }
}
