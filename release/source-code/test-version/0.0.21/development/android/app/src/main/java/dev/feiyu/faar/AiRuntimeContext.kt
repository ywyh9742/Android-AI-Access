package dev.feiyu.faar

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Builds a minimal capability catalogue for the selected AI.
 * Device state, BLE observations and screen content are never embedded here:
 * those data leave the device only through explicit, per-invocation tool consent.
 */
object AiRuntimeContext {
    fun build(context: Context): String {
        val app = context.applicationContext
        val packet = JSONObject()
            .put("product", "FAAR")
            .put("purpose", "Android device capability context for user-directed AI assistance")
            .put("contextSchemaVersion", 1)
            .put("dataPolicy", JSONObject()
                .put("deviceState", "NOT_INCLUDED_REQUIRES_EXPLICIT_TOOL_APPROVAL")
                .put("bluetoothSamples", "NOT_INCLUDED_REQUIRES_EXPLICIT_TOOL_APPROVAL")
                .put("screenContent", "NOT_INCLUDED_REQUIRES_EXPLICIT_TOOL_APPROVAL")
                .put("filesNotificationsClipboard", "NOT_INCLUDED"))
        val runtimeEnabled = app.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
            .getBoolean("runtime_master_enabled", false)
        if (!runtimeEnabled) {
            packet.put("nativeRuntime", "DISABLED_BY_MASTER_SWITCH")
                .put("capabilities", JSONArray())
            return packet.toString()
        }
        packet.put("nativeRuntime", "ENABLED")
        try {
            val bus = NativeCapabilityRuntime.initialize(app)
            val states = bus.refresh()
            val capabilities = JSONArray()
            states.forEach { state ->
                val c = state.capability
                val permissions = JSONArray()
                c.permissionRequirements.forEach { p ->
                    permissions.put(JSONObject()
                        .put("name", p.userFacingName)
                        .put("state", p.state.name)
                        .put("explanation", p.explanation))
                }
                capabilities.put(JSONObject()
                    .put("id", c.id)
                    .put("title", c.title)
                    .put("description", c.description)
                    .put("access", c.access.name)
                    .put("risk", c.risk.name)
                    .put("availability", c.availability.name)
                    .put("availabilityReason", c.availabilityReason ?: "")
                    .put("permissions", permissions)
                    .put("supportedInput", c.supportedInput ?: "")
                    .put("supportedOutput", c.supportedOutput ?: ""))
            }
            packet.put("capabilities", capabilities)
            // Only capability descriptions and permission/availability states
            // are sent as model context. Actual device data is tool-only and
            // each tool enforces its own explicit outbound-data confirmation.
        } catch (error: Exception) {
            // Do not leak raw exception messages into the model context.
            packet.put("capabilityContextError", error.javaClass.simpleName)
        }
        return packet.toString()
    }
}
