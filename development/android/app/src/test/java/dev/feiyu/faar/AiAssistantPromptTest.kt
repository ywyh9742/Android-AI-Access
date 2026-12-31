package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiAssistantPromptTest {
    @Test
    fun defaultPromptUsesNaturalConversationInsteadOfRigidReportFormatting() {
        val prompt = AiAssistantPrompt.build("{}", webSearchEnabled = false)

        assertTrue(prompt.contains("而不是客服、工单系统、搜索结果播报器或报告生成器"))
        assertTrue(prompt.contains("日常闲聊通常用一小段自然口语回应"))
        assertTrue(prompt.contains("不主动加标题、编号、总结"))
        assertTrue(prompt.contains("不要每轮都追问"))
        assertTrue(prompt.contains("不假装拥有真实的人类经历"))
        assertTrue(prompt.contains("不自然："))
        assertTrue(prompt.contains("自然："))
        assertFalse(prompt.contains("最终答复先给结论"))
    }

    @Test
    fun promptPreservesFaarAuthorizationAndSystemPermissionBoundaries() {
        val prompt = AiAssistantPrompt.build("{}", webSearchEnabled = false)

        listOf(
            "allow_ai_device_data",
            "allow_ai_native_read",
            "allow_ai_screen_data",
            "allow_ai_bluetooth_data",
            "allow_ai_intents",
            "allow_ai_voice_output",
            "allow_paired_automation",
            "MediaProjection",
            "UNKNOWN_OUTCOME"
        ).forEach { assertTrue("Missing safety rule: $it", prompt.contains(it)) }
    }

    @Test
    fun searchStateAndRuntimeContextAreInjectedWithoutChangingOtherRules() {
        val disabled = AiAssistantPrompt.build("{\"runtime\":\"local\"}", webSearchEnabled = false)
        val enabled = AiAssistantPrompt.build("{\"runtime\":\"local\"}", webSearchEnabled = true)

        assertTrue(disabled.contains("本轮联网搜索开关：false"))
        assertTrue(enabled.contains("本轮联网搜索开关：true"))
        assertTrue(enabled.contains("{\"runtime\":\"local\"}"))
        assertTrue(disabled.contains("开关关闭时绝不调用联网搜索"))
    }

    @Test
    fun toolBudgetsAreSharedAcrossProviderProtocols() {
        assertEquals(8, AiAssistantPrompt.MAX_TOOL_ROUNDS)
        assertEquals(12, AiAssistantPrompt.MAX_TOOL_CALLS_PER_REQUEST)
        assertEquals(12, AiAssistantPrompt.MAX_CONTROL_STEPS_PER_REQUEST)
    }
}
