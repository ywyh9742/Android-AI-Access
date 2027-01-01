package dev.feiyu.faar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AiToolRuntimePolicyTest {
    @Test
    fun controlToolsRequireAllThreeLocalPermissionGates() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val original = listOf(
            "runtime_master_enabled" to prefs.contains("runtime_master_enabled"),
            "high_privilege_mode" to prefs.contains("high_privilege_mode"),
            "allow_ai_intents" to prefs.contains("allow_ai_intents")
        )
        val oldValues = original.associate { it.first to prefs.getBoolean(it.first, false) }

        try {
            prefs.edit()
                .putBoolean("runtime_master_enabled", true)
                .putBoolean("high_privilege_mode", false)
                .putBoolean("allow_ai_intents", true)
                .commit()
            assertFalse(hasTool(AiToolRuntime.openAiTools(context), "android_app_launch"))
            assertFalse(hasTool(AiToolRuntime.anthropicTools(context), "android_settings_open"))

            prefs.edit()
                .putBoolean("high_privilege_mode", true)
                .putBoolean("allow_ai_intents", false)
                .commit()
            assertFalse(hasTool(AiToolRuntime.openAiTools(context), "android_app_launch"))

            prefs.edit().putBoolean("allow_ai_intents", true).commit()
            assertTrue(hasTool(AiToolRuntime.openAiTools(context), "android_app_launch"))
            assertTrue(hasTool(AiToolRuntime.anthropicTools(context), "android_settings_open"))

            prefs.edit().putBoolean("runtime_master_enabled", false).commit()
            assertFalse(hasTool(AiToolRuntime.openAiTools(context), "android_app_launch"))
        } finally {
            val editor = prefs.edit()
            original.forEach { (key, existed) ->
                if (existed) editor.putBoolean(key, oldValues[key] == true) else editor.remove(key)
            }
            editor.commit()
        }
    }

    @Test
    fun deniedControlToolDoesNotShowConfirmationOrExecute() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val original = listOf(
            "runtime_master_enabled" to prefs.contains("runtime_master_enabled"),
            "high_privilege_mode" to prefs.contains("high_privilege_mode"),
            "allow_ai_intents" to prefs.contains("allow_ai_intents")
        )
        val oldValues = original.associate { it.first to prefs.getBoolean(it.first, false) }
        try {
            prefs.edit()
                .putBoolean("runtime_master_enabled", false)
                .putBoolean("high_privilege_mode", false)
                .putBoolean("allow_ai_intents", false)
                .commit()
            var confirmationRequested = false
            val result = AiToolRuntime.execute(
                context,
                "android_app_launch",
                JSONObject().put("packageName", "com.example.not.installed")
            ) { _, _ ->
                confirmationRequested = true
                true
            }
            assertEquals("NOT_STARTED", result.optString("status"))
            assertEquals("PERMISSION_REQUIRED", result.optString("errorCode"))
            assertFalse(confirmationRequested)
        } finally {
            val editor = prefs.edit()
            original.forEach { (key, existed) ->
                if (existed) editor.putBoolean(key, oldValues[key] == true) else editor.remove(key)
            }
            editor.commit()
        }
    }

    @Test
    fun bleSnapshotHonorsObservationLimitAndReportsTruncation() {
        val previous = BleSessionController.observationsJson
        try {
            BleSessionController.observationsJson = JSONArray()
                .put(JSONObject().put("value", "one"))
                .put(JSONObject().put("value", "two"))
                .put(JSONObject().put("value", "three"))
                .toString()
            val snapshot = BleSessionController.snapshot(maxObservations = 2)
            val observations = snapshot.getJSONArray("observations")
            assertEquals(3, snapshot.getInt("observationCount"))
            assertTrue(snapshot.getBoolean("observationsTruncated"))
            assertEquals(2, observations.length())
            assertEquals("two", observations.getJSONObject(0).getString("value"))
        } finally {
            BleSessionController.observationsJson = previous
        }
    }


    @Test
    fun deviceSnapshotIsNotReleasedWhenUserDeniesDataEgress() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var confirmationRequested = false
        val result = AiToolRuntime.execute(context, "device_get_snapshot", JSONObject()) { title, detail ->
            confirmationRequested = true
            assertTrue(title.contains("设备状态"))
            assertTrue(detail.contains("发送给当前 AI 服务商"))
            false
        }
        assertTrue(confirmationRequested)
        assertEquals("NOT_STARTED", result.optString("status"))
        assertEquals("USER_DENIED", result.optString("errorCode"))
        assertTrue(result.optJSONObject("output")?.length() == 0)
    }

    @Test
    fun bleSnapshotIsNotReleasedWhenUserDeniesDataEgress() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val previous = BleSessionController.observationsJson
        try {
            BleSessionController.observationsJson = JSONArray()
                .put(JSONObject().put("uuid", "test").put("hex", "AA BB"))
                .toString()
            var confirmationRequested = false
            val result = AiToolRuntime.execute(
                context, "bluetooth_get_session_snapshot", JSONObject().put("maxObservations", 1)
            ) { title, detail ->
                confirmationRequested = true
                assertTrue(title.contains("蓝牙数据"))
                assertTrue(detail.contains("不会发送蓝牙 MAC 地址"))
                false
            }
            assertTrue(confirmationRequested)
            assertEquals("NOT_STARTED", result.optString("status"))
            assertEquals("USER_DENIED", result.optString("errorCode"))
            assertTrue(result.optJSONObject("output")?.length() == 0)
        } finally {
            BleSessionController.observationsJson = previous
        }
    }


    @Test
    fun runtimeContextDoesNotSilentlyIncludeDeviceOrBluetoothData() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val previous = BleSessionController.observationsJson
        try {
            BleSessionController.observationsJson = JSONArray()
                .put(JSONObject().put("uuid", "private-test-uuid").put("hex", "DE AD BE EF"))
                .toString()
            val packet = JSONObject(AiRuntimeContext.build(context))
            assertFalse(packet.has("device"))
            assertFalse(packet.has("deviceState"))
            assertFalse(packet.has("bluetooth"))
            assertEquals(
                "NOT_INCLUDED_REQUIRES_AI_CATEGORY_PERMISSION",
                packet.getJSONObject("dataPolicy").getString("deviceState")
            )
            assertEquals(
                "NOT_INCLUDED_REQUIRES_AI_CATEGORY_PERMISSION",
                packet.getJSONObject("dataPolicy").getString("bluetoothSamples")
            )
            assertFalse(packet.toString().contains("private-test-uuid"))
            assertFalse(packet.toString().contains("DE AD BE EF"))
        } finally {
            BleSessionController.observationsJson = previous
        }
    }


    @Test
    fun controlPlanRequiresPermissionGatesBeforeShowingReview() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val keys = listOf("runtime_master_enabled", "high_privilege_mode", "allow_ai_intents")
        val existed = keys.associateWith { prefs.contains(it) }
        val old = keys.associateWith { prefs.getBoolean(it, false) }
        try {
            prefs.edit().putBoolean("runtime_master_enabled", false)
                .putBoolean("high_privilege_mode", false)
                .putBoolean("allow_ai_intents", false).commit()
            var reviewShown = false
            val result = AiToolRuntime.executeControlPlan(
                context,
                listOf(AiPendingToolCall("call-1", "android_app_launch",
                    JSONObject().put("packageName", "com.example.app"))),
                confirmPlan = { _, _ -> reviewShown = true; true },
                confirmStep = { _, _ -> true }
            )
            assertFalse(reviewShown)
            assertEquals("PERMISSION_REQUIRED", result["call-1"]?.optString("errorCode"))
        } finally {
            val editor = prefs.edit()
            keys.forEach { key -> if (existed[key] == true) editor.putBoolean(key, old[key] == true) else editor.remove(key) }
            editor.commit()
        }
    }

    @Test
    fun rejectingReviewedControlPlanPreventsEveryStepApproval() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val keys = listOf("runtime_master_enabled", "high_privilege_mode", "allow_ai_intents")
        val existed = keys.associateWith { prefs.contains(it) }
        val old = keys.associateWith { prefs.getBoolean(it, false) }
        try {
            prefs.edit().putBoolean("runtime_master_enabled", true)
                .putBoolean("high_privilege_mode", true)
                .putBoolean("allow_ai_intents", true).commit()
            var reviewText = ""
            var stepApprovalRequested = false
            val result = AiToolRuntime.executeControlPlan(
                context,
                listOf(AiPendingToolCall("call-1", "android_app_launch",
                    JSONObject().put("packageName", "com.example.app"))),
                confirmPlan = { title, detail ->
                    assertTrue(title.contains("计划"))
                    reviewText = detail
                    false
                },
                confirmStep = { _, _ -> stepApprovalRequested = true; true }
            )
            assertTrue(reviewText.contains("com.example.app"))
            assertFalse(stepApprovalRequested)
            assertEquals("USER_DENIED", result["call-1"]?.optString("errorCode"))
            assertEquals("NOT_STARTED", result["call-1"]?.optString("status"))
        } finally {
            val editor = prefs.edit()
            keys.forEach { key -> if (existed[key] == true) editor.putBoolean(key, old[key] == true) else editor.remove(key) }
            editor.commit()
        }
    }

    private fun hasTool(tools: JSONArray, name: String): Boolean {
        for (index in 0 until tools.length()) {
            val item = tools.getJSONObject(index)
            if (item.optString("name") == name) return true
            if (item.optJSONObject("function")?.optString("name") == name) return true
        }
        return false
    }
}
