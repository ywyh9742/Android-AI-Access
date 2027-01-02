package dev.feiyu.faar

import android.content.Context
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class AiToolRuntimeGateTest {
    @Test
    fun webSearchIsAdvertisedOnlyWhenTheUserEnabledItAndDoesNotDependOnNativeRuntime() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("runtime_master_enabled", false).commit()
        context.getSharedPreferences("faar_ai_chat_preferences", Context.MODE_PRIVATE).edit()
            .putBoolean("web_search_enabled", false).commit()

        val disabled = AiToolRuntime.openAiTools(context, includeWebSearch = false)
        val enabled = AiToolRuntime.openAiTools(context, includeWebSearch = true)
        val anthropicEnabled = AiToolRuntime.anthropicTools(context, includeWebSearch = true)
        fun names(tools: org.json.JSONArray) = (0 until tools.length()).map { index ->
            tools.getJSONObject(index).getJSONObject("function").getString("name")
        }

        assertFalse("web search must be hidden by default", "web_search" in names(disabled))
        assertTrue("web search is independent of Android native permissions", "web_search" in names(enabled))
        assertTrue("Anthropic receives the same web search tool", (0 until anthropicEnabled.length()).any {
            anthropicEnabled.getJSONObject(it).optString("name") == "web_search"
        })
        val geminiEnabled = GeminiApi.functionDeclarations(enabled)
        val geminiDisabled = GeminiApi.functionDeclarations(disabled)
        assertTrue("Gemini receives the same web search tool when enabled", (0 until geminiEnabled.length()).any {
            geminiEnabled.getJSONObject(it).optString("name") == "web_search"
        })
        assertFalse("Gemini must not receive web search when disabled", (0 until geminiDisabled.length()).any {
            geminiDisabled.getJSONObject(it).optString("name") == "web_search"
        })
        assertFalse("native tools remain hidden while runtime is off", "device_get_snapshot" in names(enabled))
        val blocked = AiToolRuntime.execute(context, "web_search", JSONObject().put("query", "test")) { _, _ -> true }
        assertEquals("NOT_STARTED", blocked.getString("status"))
        assertEquals("WEB_SEARCH_DISABLED", blocked.getString("errorCode"))
    }

    @Test
    fun nativeToolsAreNotAdvertisedWhenRuntimeMasterIsOff() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("runtime_master_enabled", false).commit()

        val tools = AiToolRuntime.openAiTools(context)
        val names = (0 until tools.length()).map { index ->
            tools.getJSONObject(index).getJSONObject("function").getString("name")
        }

        listOf(
            "device_get_snapshot",
            "native_capability_catalog",
            "native_capability_invoke",
            "voice_get_status",
            "android_speak",
            "android_speak_stop",
            "bluetooth_open_native_explorer",
            "bluetooth_get_session_snapshot",
            "screen_recognize_text",
            "screen_get_ui_snapshot"
        ).forEach { assertFalse("$it must be hidden while runtime is off", it in names) }
        assertTrue("session status remains a harmless read-only status tool", "screen_get_session_status" in names)
        assertTrue("accessibility gate status remains readable", "accessibility_get_status" in names)
    }

    @Test
    fun staleNativeToolCallsAreRejectedBeforeConfirmationWhenRuntimeIsOff() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("runtime_master_enabled", false).commit()
        var confirmationRequested = false

        val result = AiToolRuntime.execute(context, "device_get_snapshot", JSONObject()) { _, _ ->
            confirmationRequested = true
            true
        }

        assertEquals("NOT_STARTED", result.getString("status"))
        assertEquals("RUNTIME_MASTER_DISABLED", result.getString("errorCode"))
        assertFalse("no device read or confirmation should start with the master switch off", confirmationRequested)
    }
    @Test
    fun aiRuntimeContextDoesNotDiscoverNativeCapabilitiesWhenMasterIsOff() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("runtime_master_enabled", false).commit()

        val packet = JSONObject(AiRuntimeContext.build(context))

        assertEquals("DISABLED_BY_MASTER_SWITCH", packet.getString("nativeRuntime"))
        assertEquals(0, packet.getJSONArray("capabilities").length())
    }

    @Test
    fun pairedCommandBridgeCannotStartWhenMasterIsOff() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("runtime_master_enabled", false).commit()
        BridgeServer.stop()

        BridgeServer.start(context)

        assertFalse(BridgeServer.isRunning())
        BridgeServer.stop()
    }


    @Test
    fun persistentAiPermissionGrantSkipsRepeatApprovalOnlyForGrantedLocalToolCategories() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val original = prefs.all.toMap()
        try {
            prefs.edit().clear()
                .putBoolean("runtime_master_enabled", true)
                .putBoolean("high_privilege_mode", true)
                .putBoolean("allow_ai_device_data", true)
                .putBoolean("allow_ai_native_read", true)
                .putBoolean("allow_ai_screen_data", false)
                .putBoolean("allow_ai_bluetooth_data", true)
                .putBoolean("allow_ai_intents", true)
                .commit()
            assertTrue(AiToolRuntime.isToolPreAuthorized(context, "device_get_snapshot"))
            assertTrue(AiToolRuntime.isToolPreAuthorized(context, "native_capability_invoke"))
            assertFalse(AiToolRuntime.isToolPreAuthorized(context, "screen_recognize_text"))
            assertFalse(AiToolRuntime.isToolPreAuthorized(context, "screen_get_ui_snapshot"))
            assertTrue(AiToolRuntime.isToolPreAuthorized(context, "bluetooth_get_session_snapshot"))
            assertTrue(AiToolRuntime.isToolPreAuthorized(context, "bluetooth_open_native_explorer"))
            assertTrue(AiToolRuntime.isToolPreAuthorized(context, "android_app_launch"))
            assertFalse(AiToolRuntime.isToolPreAuthorized(context, "mcp_external_send"))
            prefs.edit().putBoolean("runtime_master_enabled", false).commit()
            assertFalse(AiToolRuntime.isToolPreAuthorized(context, "device_get_snapshot"))
            assertFalse(AiToolRuntime.isToolPreAuthorized(context, "android_app_launch"))
        } finally {
            val editor = prefs.edit().clear()
            original.forEach { (key, value) ->
                when (value) {
                    is Boolean -> editor.putBoolean(key, value)
                    is String -> editor.putString(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    else -> Unit
                }
            }
            editor.commit()
        }
    }

    @Test
    fun runtimeContextAdvertisesPersistentAiPermissionsAndAndroidSessionState() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val original = prefs.all.toMap()
        try {
            prefs.edit().clear()
                .putBoolean("runtime_master_enabled", true)
                .putBoolean("high_privilege_mode", true)
                .putBoolean("allow_ai_device_data", true)
                .putBoolean("allow_ai_native_read", true)
                .putBoolean("allow_ai_screen_data", true)
                .putBoolean("allow_ai_bluetooth_data", true)
                .putBoolean("allow_ai_intents", true)
                .putBoolean("allow_ai_voice_output", true)
                .commit()
            val packet = JSONObject(AiRuntimeContext.build(context))
            val grants = packet.getJSONObject("aiPermissions")
            assertTrue(grants.getBoolean("deviceStateReadAndEgress"))
            assertTrue(grants.getBoolean("nativeReadAndEgress"))
            assertTrue(grants.getBoolean("screenTextAndUiReadAndEgress"))
            assertTrue(grants.getBoolean("collectedBluetoothDataAndEgress"))
            assertTrue(grants.getBoolean("localAppLaunchAndSettings"))
            assertTrue(grants.getBoolean("localVoiceOutput"))
            assertTrue(grants.has("androidAccessibilityService"))
            assertTrue(grants.has("androidScreenCaptureSession"))
        } finally {
            val editor = prefs.edit().clear()
            original.forEach { (key, value) ->
                when (value) {
                    is Boolean -> editor.putBoolean(key, value)
                    is String -> editor.putString(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    else -> Unit
                }
            }
            editor.commit()
        }
    }
}
