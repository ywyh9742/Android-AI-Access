package dev.feiyu.faar

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppInspectionTest {
    @Test fun inspectionCoversEveryMajorSubsystemWithoutStartingExternalActions() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("runtime_master_enabled", false).commit()
        context.getSharedPreferences("faar_ai_chat_preferences", Context.MODE_PRIVATE).edit()
            .putBoolean("web_search_enabled", false).commit()
        val checks = AppInspection.inspect(context)
        val ids = checks.map { it.id }.toSet()
        assertEquals(checks.size, ids.size)
        assertTrue(ids.containsAll(setOf(
            "app", "ai_provider", "thinking", "web_search", "ai_tools", "native",
            "accessibility", "screen", "bluetooth", "voice", "bridge", "mcp",
            "workspace", "permissions", "stability"
        )))
        assertEquals("已关闭", checks.single { it.id == "web_search" }.state)
        assertEquals("已暂停", checks.single { it.id == "native" }.state)
        assertEquals("已暂停", checks.single { it.id == "bridge" }.state)
        assertTrue(checks.all { it.detail.length <= 360 })
    }

    @Test fun thinkingParameterInspectionUsesTheSamePolicyAsRealChatRequests() {
        val choice = AiModelChoice("openai", "gpt-6.3-astra")
        val body = org.json.JSONObject().put("model", choice.modelId)
        AiThinkingStrengthPolicy.apply(body, choice, "deep")
        assertEquals("xhigh", body.getString("reasoning_effort"))
        assertTrue(body.getInt("max_completion_tokens") >= 32768)
        val unsupported = org.json.JSONObject().put("model", "custom-chat")
        AiThinkingStrengthPolicy.apply(unsupported, AiModelChoice("custom", "custom-chat"), "deep")
        assertEquals(1, unsupported.length())
    }
}
