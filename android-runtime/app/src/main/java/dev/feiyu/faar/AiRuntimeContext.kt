package dev.feiyu.faar

import android.content.Context
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject

/**
 * Builds a small, live, permission-aware context packet for the selected AI.
 * Includes device diagnostics, the registered capability catalogue, and BLE
 * observations collected by the user in the BLE explorer. Raw BLE addresses,
 * personal files, notifications, clipboard contents and screen pixels are excluded.
 */
object AiRuntimeContext {
    fun build(context: Context): String {
        val app = context.applicationContext
        val packet = JSONObject()
            .put("product", "FAAR")
            .put("purpose", "Android device capability context for user-directed AI assistance")
            .put("contextSchemaVersion", 1)
            .put("device", JSONObject()
                .put("manufacturer", Build.MANUFACTURER)
                .put("model", Build.MODEL)
                .put("androidRelease", Build.VERSION.RELEASE)
                .put("sdk", Build.VERSION.SDK_INT)
                .put("screenCaptureActive", ProjectionService.isRunning)
                .put("accessibilityServiceActive", FaarAccessibilityService.active != null)
                .put("pairedAgentMasterEnabled", app.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
                    .getBoolean("runtime_master_enabled", false))
                .put("highPrivilegeModeEnabled", app.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
                    .getBoolean("high_privilege_mode", false))
                .put("localAiIntentPermissionEnabled", app.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
                    .getBoolean("allow_ai_intents", false)))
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
            // BLE data enters the model context only after the user opens the
            // explorer and explicitly scans/connects/reads or subscribes.
            packet.put("bluetooth", BleSessionStore.snapshot(maxObservations = 12))
            val deviceState = states.firstOrNull { it.capability.id == AndroidDeviceAdapter.DEVICE_STATE }
            if (deviceState != null && deviceState.capability.availability == CapabilityAvailability.AVAILABLE) {
                val result = bus.invoke(CapabilityInvocation(AndroidDeviceAdapter.DEVICE_STATE, "snapshot"))
                if (result.status == ExecutionStatus.COMPLETED) {
                    packet.put("deviceState", JSONObject(result.output))
                } else {
                    packet.put("deviceStateStatus", result.status.name)
                    packet.put("deviceStateError", result.summary)
                }
            } else if (deviceState != null) {
                packet.put("deviceStateStatus", deviceState.capability.availability.name)
                packet.put("deviceStateError", deviceState.capability.availabilityReason ?: "not available")
            }
        } catch (error: Exception) {
            packet.put("capabilityContextError", error.message ?: "not available")
        }
        return packet.toString()
    }
}
