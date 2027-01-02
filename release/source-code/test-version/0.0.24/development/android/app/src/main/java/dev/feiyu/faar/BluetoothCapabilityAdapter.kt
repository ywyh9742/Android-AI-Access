package dev.feiyu.faar

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/** Publishes the BLE explorer's current, user-controlled read-only session to the capability bus. */
class BluetoothCapabilityAdapter(context: Context) : NativeCapabilityAdapter {
    private val app = context.applicationContext
    override val info = CapabilityAdapterInfo(
        id = "android.bluetooth.ble",
        name = "Android Bluetooth LE",
        version = "1.0.0"
    )

    override fun discover(): List<AndroidCapability> = listOf(descriptor())

    override fun inspect(capabilityId: String): AndroidCapability? =
        if (capabilityId == BLE_EXPLORE) descriptor() else null

    private fun descriptor(): AndroidCapability {
        val permissions = if (Build.VERSION.SDK_INT >= 31) listOf(
            permission(Manifest.permission.BLUETOOTH_SCAN, "附近设备扫描权限", "用于发现附近 BLE 广播设备。"),
            permission(Manifest.permission.BLUETOOTH_CONNECT, "蓝牙连接权限", "用于连接设备并枚举 GATT 服务。")
        ) else listOf(
            permission(Manifest.permission.ACCESS_FINE_LOCATION, "附近设备扫描权限", "Android 11 及以下扫描 BLE 需要定位运行时权限。")
        )
        val missing = permissions.any { !it.granted }
        val adapter = try {
            (app.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
        } catch (_: Exception) { null }
        val enabled = if (!missing) try { adapter?.isEnabled == true } catch (_: SecurityException) { false } else false
        val availability = when {
            adapter == null -> CapabilityAvailability.UNAVAILABLE
            missing -> CapabilityAvailability.NEEDS_PERMISSION
            !enabled -> CapabilityAvailability.NOT_CONNECTED
            else -> CapabilityAvailability.AVAILABLE
        }
        val reason = when (availability) {
            CapabilityAvailability.UNAVAILABLE -> "设备不支持 Bluetooth。"
            CapabilityAvailability.NEEDS_PERMISSION -> "需要在蓝牙探索页面授予附近设备权限。"
            CapabilityAvailability.NOT_CONNECTED -> "请开启系统蓝牙；扫描和连接由用户在蓝牙探索页面主动发起。"
            else -> null
        }
        return AndroidCapability(
            id = BLE_EXPLORE,
            title = "蓝牙 BLE 设备与 GATT 数据",
            description = "本地扫描 BLE 设备、枚举服务与特征、读取可读数据并监听通知；AI 可分析已采集的 UUID、属性和数据样本。当前不自动写入设备。",
            category = CapabilityCategory.BLUETOOTH,
            source = CapabilitySource.ANDROID_BLUETOOTH_GATT,
            access = CapabilityAccess.READ,
            risk = RiskLevel.MODERATE,
            reversibility = Reversibility.REVERSIBLE,
            permissionRequirements = permissions,
            availability = availability,
            availabilityReason = reason,
            supportedInput = "User-selected BLE device; GATT service/characteristic UUID",
            supportedOutput = "GATT catalogue, characteristic properties, read/notify samples (hex and UTF-8)"
        )
    }

    private fun permission(name: String, title: String, explanation: String): PermissionRequirement {
        val granted = app.checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED
        return PermissionRequirement(
            permissionId = name,
            userFacingName = title,
            explanation = explanation,
            kind = PermissionKind.RUNTIME,
            state = if (granted) PermissionState.GRANTED else PermissionState.NOT_GRANTED
        )
    }

    override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult {
        if (invocation.capabilityId != BLE_EXPLORE || invocation.operation != "snapshot") {
            return CapabilityInvocationResult(
                ExecutionStatus.NOT_STARTED,
                "当前蓝牙能力只提供已由用户采集的只读快照；请在原生面板打开蓝牙协议探索。",
                errorCode = "BLE_OPERATION_NOT_SUPPORTED"
            )
        }
        return CapabilityInvocationResult(
            ExecutionStatus.COMPLETED,
            "已返回用户采集的 BLE GATT 元数据和有限数量的数据样本。",
            output = mapOf("snapshot" to BleSessionController.snapshot().toString())
        )
    }

    companion object {
        const val BLE_EXPLORE = "android.bluetooth.ble.explore"
    }
}
