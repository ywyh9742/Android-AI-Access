package dev.feiyu.faar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiAssistantPromptTest {
    @Test
    fun promptUsesConversationExamplesAndHistoryAsStyleGuide() {
        val prompt = AiAssistantPrompt.build("{}", webSearchEnabled = false)

        assertTrue(prompt.contains("把最新消息看作一段对话中的下一句"))
        assertTrue(prompt.contains("参考用户自己的用词、语气和聊天节奏"))
        assertTrue(prompt.contains("当前交流原则和示例优先于旧助手回复的表达风格"))
        assertTrue(prompt.contains("【对话示例】"))
        assertTrue(prompt.contains("用户：今天有点烦。"))
        assertTrue(prompt.contains("助手：好，那先放一放。想讲的时候再讲。"))
        assertTrue(prompt.contains("形式由内容决定"))
        assertFalse(prompt.contains("常态是一到三句"))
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
    fun promptPrefersSemanticUiActionsAndFreshObservationOverGuessedCoordinates() {
        val prompt = AiAssistantPrompt.build("{}", webSearchEnabled = false)
        assertTrue(prompt.contains("screen_get_ui_snapshot"))
        assertTrue(prompt.contains("ui_tap"))
        assertTrue(prompt.contains("ui_scroll"))
        assertTrue(prompt.contains("不要要求用户提供坐标"))
        assertTrue(prompt.contains("有歧义就拒绝执行"))
        assertTrue(prompt.contains("重新读取界面验证变化"))
        assertTrue(prompt.contains("screen_get_visual_snapshot"))
        assertTrue(prompt.contains("frameTimestampMs"))
        assertTrue(prompt.contains("screenWidthPx"))
    }

    @Test
    fun promptPrefersNativeVisualInputAndUsesTextOnlyAsFallback() {
        val prompt = AiAssistantPrompt.build("{}", webSearchEnabled = false)
        assertTrue(prompt.contains("优先调用它，把原始截图通过当前服务商的原生图片输入格式交给模型"))
        assertTrue(prompt.contains("任何已配置的非空模型 ID 都可以申请截图"))
        assertTrue(prompt.contains("不得把文字结果说成图像理解"))
        assertTrue(prompt.contains("output.blockReason"))
        assertTrue(prompt.contains("不得绕过系统授权"))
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
