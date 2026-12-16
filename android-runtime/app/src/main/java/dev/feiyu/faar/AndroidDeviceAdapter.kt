package dev.feiyu.faar

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.Surface

/**
 * Read-only device diagnostics plus user-approved app/Settings intents.
 * This adapter deliberately does not claim privileged toggles that ordinary
 * third-party Android apps cannot perform.
 */
class AndroidDeviceAdapter(private val context: Context) : NativeCapabilityAdapter {
    override val info = CapabilityAdapterInfo(
        id = "faar.android.device",
        name = "FAAR Android Device",
        version = "1.0.0"
    )

    override fun discover(): List<AndroidCapability> = listOf(
        deviceStateCapability(),
        appLaunchCapability(),
        settingsIntentCapability()
    )

    override fun inspect(capabilityId: String): AndroidCapability? = when (capabilityId) {
        DEVICE_STATE -> deviceStateCapability()
        APP_LAUNCH -> appLaunchCapability()
        SETTINGS_INTENT -> settingsIntentCapability()
        else -> null
    }

    override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult = when (invocation.capabilityId) {
        DEVICE_STATE -> if (invocation.operation == "snapshot") {
            CapabilityInvocationResult(
                ExecutionStatus.COMPLETED,
                "Current Android device state was read.",
                output = deviceSnapshot(),
                evidence = listOf("BatteryManager", "PowerManager", "ActivityManager", "ConnectivityManager", "WindowManager")
            )
        } else invalid("Device state supports only snapshot.")
        APP_LAUNCH -> launchApp(invocation)
        SETTINGS_INTENT -> openSettings(invocation)
        else -> CapabilityInvocationResult(ExecutionStatus.FAILED, "Unsupported capability.", errorCode = "CAPABILITY_NOT_FOUND")
    }

    private fun deviceStateCapability() = AndroidCapability(
        id = DEVICE_STATE,
        title = "读取设备状态",
        description = "读取电量、温度、内存、存储、网络传输类型与屏幕方向；不修改系统设置。",
        category = CapabilityCategory.DEVICE_STATE,
        source = CapabilitySource.ANDROID_SENSOR_API,
        access = CapabilityAccess.READ,
        risk = RiskLevel.LOW,
        reversibility = Reversibility.REVERSIBLE,
        availability = CapabilityAvailability.AVAILABLE,
        supportedInput = "snapshot",
        supportedOutput = "battery, thermal, memory, storage, network, displayRotation"
    )

    private fun appLaunchCapability(): AndroidCapability {
        val gate = intentControlGate()
        return AndroidCapability(
        id = APP_LAUNCH,
        title = "启动指定应用",
        description = "通过 Android 启动 Intent 打开用户指定的应用；不支持强制停止、清除数据或静默安装。",
        category = CapabilityCategory.APP_INTEGRATION,
        source = CapabilitySource.ANDROID_INTENT,
        access = CapabilityAccess.CONTROL,
        risk = RiskLevel.MODERATE,
        reversibility = Reversibility.UNKNOWN,
        permissionRequirements = listOf(gate.permission),
        availability = if (gate.allowed) CapabilityAvailability.AVAILABLE else CapabilityAvailability.NEEDS_PERMISSION,
        availabilityReason = gate.reason,
        supportedInput = "packageName",
        supportedOutput = "launchRequested"
    )
    }

    private fun settingsIntentCapability(): AndroidCapability {
        val gate = intentControlGate()
        return AndroidCapability(
        id = SETTINGS_INTENT,
        title = "打开系统设置页面",
        description = "将用户带到受支持的 Android 设置页面，由用户自行确认和修改。",
        category = CapabilityCategory.APP_INTEGRATION,
        source = CapabilitySource.ANDROID_INTENT,
        access = CapabilityAccess.CONTROL,
        risk = RiskLevel.LOW,
        reversibility = Reversibility.REVERSIBLE,
        permissionRequirements = listOf(gate.permission),
        availability = if (gate.allowed) CapabilityAvailability.AVAILABLE else CapabilityAvailability.NEEDS_PERMISSION,
        availabilityReason = gate.reason,
        supportedInput = "page: app|wifi|bluetooth|display|sound",
        supportedOutput = "settingsActivityRequested"
    )
    }

    private data class IntentControlGate(
        val allowed: Boolean,
        val permission: PermissionRequirement,
        val reason: String?
    )

    private fun intentControlGate(): IntentControlGate {
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val master = prefs.getBoolean("runtime_master_enabled", false)
        val highPrivilege = prefs.getBoolean("high_privilege_mode", false)
        val individuallyAllowed = prefs.getBoolean("allow_ai_intents", false)
        val allowed = master && highPrivilege && individuallyAllowed
        val reason = when {
            !master -> "请先开启 FAAR 总开关。"
            !highPrivilege -> "请先解锁高权限模式。"
            !individuallyAllowed -> "请在控制中心单独允许 AI 启动应用与打开系统设置。"
            else -> null
        }
        return IntentControlGate(
            allowed,
            PermissionRequirement(
                permissionId = "faar.ai.intents",
                userFacingName = "AI 应用与系统设置操作",
                explanation = "需要总开关、高权限模式和单项授权同时开启；每次操作仍需用户确认。",
                kind = PermissionKind.OPTIONAL_PRIVILEGED,
                state = if (allowed) PermissionState.GRANTED else PermissionState.NOT_GRANTED
            ),
            reason
        )
    }

    private fun deviceSnapshot(): Map<String, String> {
        val battery = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val activity = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo().also(activity::getMemoryInfo)
        val stat = android.os.StatFs(context.filesDir.absolutePath)
        val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivity.activeNetwork
        val caps = network?.let(connectivity::getNetworkCapabilities)
        val transport = when {
            caps == null -> "none"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "bluetooth"
            else -> "other"
        }
        val rotation = if (Build.VERSION.SDK_INT >= 30) {
            context.display?.rotation ?: Surface.ROTATION_0
        } else {
            @Suppress("DEPRECATION")
            (context.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager).defaultDisplay.rotation
        }
        val batteryPctRaw = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val batteryPct = if (batteryPctRaw in 0..100) batteryPctRaw.toString() else "unknown"
        val batteryStatusRaw = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS)
        val batteryStatus = when (batteryStatusRaw) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "not_charging"
            BatteryManager.BATTERY_STATUS_FULL -> "full"
            else -> "unknown"
        }
        val thermal = if (Build.VERSION.SDK_INT >= 29) when (power.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "none"
            PowerManager.THERMAL_STATUS_LIGHT -> "light"
            PowerManager.THERMAL_STATUS_MODERATE -> "moderate"
            PowerManager.THERMAL_STATUS_SEVERE -> "severe"
            PowerManager.THERMAL_STATUS_CRITICAL -> "critical"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "emergency"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "shutdown"
            else -> "unknown"
        } else "unsupported"
        return mapOf(
            "batteryPercent" to batteryPct,
            "batteryStatus" to batteryStatus,
            "charging" to (batteryStatus == "charging").toString(),
            "thermalStatus" to thermal,
            "memoryAvailableBytes" to memory.availMem.toString(),
            "memoryLow" to memory.lowMemory.toString(),
            "storageAvailableBytes" to stat.availableBytes.toString(),
            "storageScope" to "app_internal",
            "networkTransport" to transport,
            "networkValidated" to (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true).toString(),
            "displayRotation" to rotation.toString()
        )
    }

    private fun launchApp(invocation: CapabilityInvocation): CapabilityInvocationResult {
        if (invocation.operation != "launch") return invalid("App launch supports only launch.")
        val packageName = invocation.target?.trim().orEmpty()
        if (packageName.isBlank() || packageName.length > 255 || packageName.any { !(it.isLetterOrDigit() || it == '.' || it == '_') }) {
            return invalid("A valid packageName target is required.")
        }
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return CapabilityInvocationResult(ExecutionStatus.FAILED, "No launchable activity was found for this package.", errorCode = "APP_NOT_FOUND")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return CapabilityInvocationResult(ExecutionStatus.COMPLETED, "Android accepted the app launch request.", mapOf("packageName" to packageName), listOf("PackageManager.getLaunchIntentForPackage"))
    }

    private fun openSettings(invocation: CapabilityInvocation): CapabilityInvocationResult {
        if (invocation.operation != "open") return invalid("Settings intent supports only open.")
        val action = when (invocation.input["page"]) {
            "app" -> Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            "wifi" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "display" -> Settings.ACTION_DISPLAY_SETTINGS
            "sound" -> Settings.ACTION_SOUND_SETTINGS
            else -> return invalid("Supported pages: app, wifi, bluetooth, display, sound.")
        }
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (action == Settings.ACTION_APPLICATION_DETAILS_SETTINGS) {
            intent.data = android.net.Uri.parse("package:${context.packageName}")
        }
        context.startActivity(intent)
        return CapabilityInvocationResult(ExecutionStatus.COMPLETED, "Android Settings page was opened for the user.", mapOf("page" to invocation.input.getValue("page")))
    }

    private fun invalid(message: String) = CapabilityInvocationResult(
        ExecutionStatus.NOT_STARTED, message, errorCode = "INVALID_INVOCATION"
    )

    companion object {
        const val DEVICE_STATE = "android.device.state.read"
        const val APP_LAUNCH = "android.app.launch"
        const val SETTINGS_INTENT = "android.settings.open"
    }
}
