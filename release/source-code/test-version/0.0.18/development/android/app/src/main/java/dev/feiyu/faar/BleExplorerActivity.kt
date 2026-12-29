package dev.feiyu.faar

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * User-driven BLE explorer. Discovery and GATT introspection are local;
 * no characteristic is written by this screen.
 */

@SuppressLint("MissingPermission") // Runtime permission flow guards BLE entry; SecurityException is handled for revocation races.
class BleExplorerActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private companion object { const val MAX_DISCOVERED_DEVICES = 100; const val MAX_GATT_CHARACTERISTICS = 128 }
    private lateinit var content: LinearLayout
    @Volatile private var gatt: BluetoothGatt? = null
    private var connectionTimeout: Runnable? = null
    private var discoveryTimeout: Runnable? = null
    private var operationTimeout: Runnable? = null
    @Volatile private var pendingGattOperation: String? = null
    @Volatile private var activeSessionGeneration: Long = -1L
    private val sessionLock = Any()
    @Volatile private var connectingSession = false
    private val devices = LinkedHashMap<String, BluetoothDevice>()
    private val rows = mutableListOf<String>()
    private var scanning = false
    private var activeScanner: BluetoothLeScanner? = null
    private var appearanceSignature = ""
    private fun currentAppearanceSignature(): String {
        val prefs = getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        return "${prefs.getString("appearance", "system")}:${prefs.getString("ui_style", "swiss")}:${resources.configuration.uiMode}"
    }

    override fun onResume() {
        super.onResume()
        FaarAppearance.applyDisplayPreferences(this)
        val current = currentAppearanceSignature()
        if (appearanceSignature.isNotEmpty() && current != appearanceSignature) {
            recreate()
            return
        }
        appearanceSignature = current
    }
    private val scanTimeout = Runnable {
        if (scanning) {
            stopScan()
            addLine("扫描结束，共发现 ${devices.size} 台设备。")
        }
    }

    @SuppressLint("MissingPermission") // Permission is checked before scanning; revoke races are handled below.
    private fun stopScan() {
        handler.removeCallbacks(scanTimeout)
        val scanner = activeScanner
        activeScanner = null
        if (scanning) try { scanner?.stopScan(scanCallback) } catch (_: Exception) { }
        scanning = false
    }

    private fun hasBluetoothPermissions(): Boolean = if (Build.VERSION.SDK_INT >= 31) {
        checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
    } else {
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialPalette = FaarAppearance.resolve(this)
        FaarAppearance.applyWindow(this, initialPalette)
        FaarAppearance.applyDisplayPreferences(this)
        appearanceSignature = currentAppearanceSignature()
        val gutter = dp(FaarAppearance.horizontalGutterDp(this))
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(gutter, dp(16), gutter, dp(12))
            setBackgroundColor(FaarAppearance.resolve(this@BleExplorerActivity).background)
        }
        root.addView(TextView(this).apply {
            text = "蓝牙协议探索"
            textSize = 23f
            setTextColor(FaarAppearance.resolve(this@BleExplorerActivity).text)
        })
        root.addView(TextView(this).apply {
            text = "本地发现设备、枚举 GATT 服务与特征、读取公开可读数据并监听通知。不会自动写入设备。"
            textSize = 12f
            setTextColor(FaarAppearance.resolve(this@BleExplorerActivity).muted)
        })
        val scan = Button(this).apply {
            text = "扫描附近 BLE 设备"
            isAllCaps = false
            minHeight = dp(48)
            background = FaarAppearance.artSurface(this@BleExplorerActivity, FaarAppearance.resolve(this@BleExplorerActivity).accent, 14)
            setTextColor(FaarAppearance.contentColorFor(FaarAppearance.resolve(this@BleExplorerActivity).accent))
            setOnClickListener { ensurePermissionsAndScan() }
        }
        root.addView(Button(this).apply {
            text = "打开 BlueShark 专业 BLE 采集器"
            isAllCaps = false
            minHeight = dp(48)
            background = FaarAppearance.artSurface(this@BleExplorerActivity, FaarAppearance.resolve(this@BleExplorerActivity).surface, 14)
            setTextColor(FaarAppearance.resolve(this@BleExplorerActivity).text)
            setOnClickListener { openBlueSharkCompanion() }
        })
        root.addView(scan)
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(Button(this).apply { text = "返回"; isAllCaps = false; minHeight = dp(48); background = FaarAppearance.artSurface(this@BleExplorerActivity, FaarAppearance.resolve(this@BleExplorerActivity).surface, 14); setTextColor(FaarAppearance.resolve(this@BleExplorerActivity).text); setOnClickListener { finish() } })
        setContentView(root)
        FaarAppearance.animatePageEntrance(root)
        FaarAppearance.applyRoundedClipping(root)
        FaarAppearance.applyThemeInteractions(root)
        FaarAppearance.applyTextContrastWhenLaidOut(this, FaarAppearance.resolve(this).background)
        root.setOnApplyWindowInsetsListener { view, insets ->
            val maxWidth = FaarAppearance.contentMaxWidthDp(this@BleExplorerActivity)
            val extra = if (maxWidth == Int.MAX_VALUE) 0 else ((resources.configuration.screenWidthDp - maxWidth).coerceAtLeast(0) / 2)
            val side = dp(extra)
            if (Build.VERSION.SDK_INT >= 30) {
                val safe = insets.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout())
                view.setPadding(maxOf(gutter + side, safe.left), safe.top, maxOf(gutter + side, safe.right), safe.bottom)
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(maxOf(gutter + side, insets.systemWindowInsetLeft), insets.systemWindowInsetTop,
                    maxOf(gutter + side, insets.systemWindowInsetRight), insets.systemWindowInsetBottom)
            }
            insets
        }
        root.requestApplyInsets()
        // Opening the BLE workspace must not trigger a system permission prompt.
        // Request scan/connect access only after the user explicitly taps Scan.
        showConnectedSnapshot()
        if (!hasBluetoothPermissions()) {
            addLine("首次扫描时，FAAR 会说明并请求所需的蓝牙权限；未点击扫描前不会访问附近设备。")
        }
    }

    private fun openBlueSharkCompanion() {
        val launch = packageManager.getLaunchIntentForPackage("dev.nphil.blueshark")
        if (launch == null) {
            android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this))
                .setTitle("BlueShark 尚未安装")
                .setMessage("BlueShark 是独立的 MIT 许可 BLE 逆向分析工具，可采集厂商 App 的 HCI/GATT 证据并导出 JSON。安装后回到这里打开；导出的 Evidence Bundle 可通过分享或文件选择器交给 FAAR 本机解析。它不会自动安装，也不会把无线控制权交给 AI。")
                .setNegativeButton("取消", null)
                .setPositiveButton("查看开源项目") { _, _ ->
                    try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/nphil/BlueShark"))) }
                    catch (_: Exception) { toast("无法打开浏览器") }
                }
                .create().also { FaarAppearance.showReadableDialog(it) }
            return
        }
        android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this))
            .setTitle("切换到 BlueShark")
            .setMessage("为避免两个应用同时占用 BLE 连接，FAAR 将先停止当前扫描并关闭本页 GATT 会话，再打开 BlueShark。采集完成后，请在 BlueShark 导出 Evidence Bundle JSON，再分享给 FAAR。")
            .setNegativeButton("暂不切换", null)
            .setPositiveButton("停止本页 BLE 并打开") { _, _ ->
                stopScan()
                clearGattTimeouts()
                pendingGattOperation = null
                try { gatt?.disconnect(); gatt?.close() } catch (_: Exception) { }
                val generation = activeSessionGeneration
                gatt = null
                activeSessionGeneration = -1L
                if (generation >= 0L) BleSessionController.endSession(generation)
                try { startActivity(launch) } catch (_: Exception) { toast("无法启动 BlueShark") }
            }
            .create().also { FaarAppearance.showReadableDialog(it) }
    }
    private fun requiredPermissions(): Array<String> = if (Build.VERSION.SDK_INT >= 31) arrayOf(
        Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT
    ) else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)

    private fun ensurePermissionsAndScan() {
        if (!hasBluetoothPermissions()) {
            requestPermissions(requiredPermissions(), 701)
            return
        }
        startScan()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 701) {
            if (hasBluetoothPermissions()) startScan()
            else toast("蓝牙权限未授予，无法扫描设备")
        }
    }

    private fun startScan() {
        try {
            startScanInternal()
        } catch (error: Exception) {
            stopScan()
            toast("蓝牙扫描失败：${error.message ?: "未知错误"}")
        }
    }

    private fun startScanInternal() {
        val manager = getSystemService(Context.BLUETOOTH_SERVICE) as android.bluetooth.BluetoothManager
        val adapter = manager.adapter
        if (adapter == null || !adapter.isEnabled) { toast("请先开启蓝牙"); return }
        val scanner = adapter.bluetoothLeScanner
        if (scanner == null) { toast("当前设备不支持 BLE 扫描"); return }
        stopScan()
        devices.clear()
        content.removeAllViews()
        addLine("正在扫描 10 秒…")
        activeScanner = scanner
        scanning = true
        try {
            scanner.startScan(scanCallback)
            handler.postDelayed(scanTimeout, 10_000L)
        } catch (e: Exception) {
            stopScan()
            toast("蓝牙扫描失败：${e.message}")
        }
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            if (!scanning || isFinishing || isDestroyed) return
            val device = result.device
            val address = try { device.address } catch (_: Exception) { return }
            if (!devices.containsKey(address) && devices.size < MAX_DISCOVERED_DEVICES) {
                devices[address] = device
                runOnUiThread {
                    val name = try { device.name ?: result.scanRecord?.deviceName ?: "未命名设备" }
                        catch (_: Exception) { "未命名设备" }
                    addButton("$name · $address · RSSI ${result.rssi}") { connect(device, name) }
                }
            }
        }
        override fun onScanFailed(errorCode: Int) {
            runOnUiThread {
                stopScan()
                if (!isFinishing && !isDestroyed) addLine("扫描失败，Android 错误码：$errorCode")
            }
        }
    }

    private fun connect(device: BluetoothDevice, name: String) {
        stopScan()
        try {
            val previous = gatt
            gatt = null
            clearGattTimeouts()
            pendingGattOperation = null
            try { previous?.disconnect(); previous?.close() } catch (_: Exception) { }
            activeSessionGeneration = BleSessionController.beginConnection(name, device.address)
            connectingSession = true
            addLine("正在连接 $name…")
            val expectedGeneration = activeSessionGeneration
            val connectedGatt = device.connectGatt(this, false, createGattCallback(expectedGeneration), BluetoothDevice.TRANSPORT_LE)
            if (connectedGatt == null) {
                connectingSession = false
                invalidateGattSession(expectedGeneration)
                addLine("Android 未能创建 GATT 连接，请重试。")
                return
            }
            val accepted = synchronized(sessionLock) {
                if (expectedGeneration != activeSessionGeneration ||
                    expectedGeneration != BleSessionController.sessionGeneration()) {
                    false
                } else {
                    gatt = connectedGatt
                    connectingSession = false
                    true
                }
            }
            if (!accepted) {
                connectingSession = false
                try { connectedGatt.disconnect(); connectedGatt.close() } catch (_: Exception) { }
                return
            }
            // A fast connection callback may already have started service discovery.
            // In that case its discovery timeout owns the session; do not arm a stale
            // connection timeout after the callback has advanced the state.
            if (!BleSessionController.connected) armConnectionTimeout(connectedGatt)
        } catch (e: Exception) {
            val failedGeneration = activeSessionGeneration
            connectingSession = false
            if (failedGeneration >= 0L) invalidateGattSession(failedGeneration)
            try { gatt?.disconnect(); gatt?.close() } catch (_: Exception) { }
            gatt = null
            addLine("连接失败：${e.message ?: e.javaClass.simpleName}；已释放本次连接状态，请重试。")
        }
    }

    private fun isCurrentGatt(candidate: BluetoothGatt, expectedGeneration: Long = activeSessionGeneration): Boolean =
        expectedGeneration >= 0L && expectedGeneration == activeSessionGeneration &&
            expectedGeneration == BleSessionController.sessionGeneration() && (candidate === gatt || (connectingSession && gatt == null))

    private fun invalidateGattSession(expectedGeneration: Long) {
        val invalidated = synchronized(sessionLock) {
            if (expectedGeneration != activeSessionGeneration) false
            else {
                gatt = null
                connectingSession = false
                activeSessionGeneration = -1L
                true
            }
        }
        if (invalidated) BleSessionController.endSession(expectedGeneration)
    }

    private fun createGattCallback(expectedGeneration: Long) = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            if (!isCurrentGatt(g, expectedGeneration)) {
                try { g.close() } catch (_: Exception) { }
                return
            }
            if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                clearConnectionTimeout()
                try {
                    if (!BleSessionController.updateConnectionState(expectedGeneration, true)) {
                        try { g.close() } catch (_: Exception) { }
                        return
                    }
                    armDiscoveryTimeout(g)
                    if (!g.discoverServices()) {
                        clearDiscoveryTimeout()
                        invalidateGattSession(expectedGeneration)
                        try { g.disconnect(); g.close() } catch (_: Exception) { }
                        runOnUiThread { addLine("Android 未能启动 GATT 服务发现，连接已释放。") }
                    }
                } catch (e: Exception) {
                    invalidateGattSession(expectedGeneration)
                    try { g.disconnect(); g.close() } catch (_: Exception) { }
                    runOnUiThread { addLine("GATT 服务发现失败：${e.message}") }
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                clearGattTimeouts()
                pendingGattOperation = null
                invalidateGattSession(expectedGeneration)
                try { g.close() } catch (_: Exception) { }
                runOnUiThread { addLine("蓝牙设备已断开（status=$status）") }
            } else if (status != BluetoothGatt.GATT_SUCCESS) {
                clearGattTimeouts()
                pendingGattOperation = null
                invalidateGattSession(expectedGeneration)
                try { g.disconnect(); g.close() } catch (_: Exception) { }
                runOnUiThread { addLine("蓝牙连接状态异常（status=$status）") }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            if (!isCurrentGatt(g, expectedGeneration)) return
            clearDiscoveryTimeout()
            if (status != BluetoothGatt.GATT_SUCCESS) {
                invalidateGattSession(expectedGeneration)
                try { g.disconnect(); g.close() } catch (_: Exception) { }
                try { AuditLog.record(this@BleExplorerActivity, "BLE", "GATT service discovery", "FAILED", "Android status=$status") } catch (_: Exception) { }
                runOnUiThread { addLine("GATT 服务发现失败：$status，连接已释放。") }
                return
            }
            try {
                val services = g.services
                val serviceArray = JSONArray()
                var characteristicCount = 0
                services.forEach { service ->
                    val chars = JSONArray()
                    service.characteristics.take(MAX_GATT_CHARACTERISTICS - characteristicCount).forEach { ch ->
                        chars.put(JSONObject().put("uuid", ch.uuid.toString()).put("properties", propertyNames(ch.properties)))
                        characteristicCount++
                    }
                    serviceArray.put(JSONObject().put("uuid", service.uuid.toString()).put("type", if (service.type == 0) "primary" else "secondary").put("characteristics", chars))
                }
                val discoveredName = try { g.device.name ?: "BLE device" } catch (_: Exception) { "BLE device" }
                val discoveredAddress = try { g.device.address } catch (_: Exception) { "" }
                if (!BleSessionController.setServices(expectedGeneration, discoveredName, discoveredAddress, serviceArray.toString())) {
                    try { g.disconnect(); g.close() } catch (_: Exception) { }
                    return
                }
                runOnUiThread {
                    if (!isCurrentGatt(g, expectedGeneration) || isFinishing || isDestroyed) return@runOnUiThread
                    addLine("已发现 ${services.size} 个服务、最多展示 $MAX_GATT_CHARACTERISTICS 个特征。选择特征可读取或订阅通知。")
                    var shownCharacteristics = 0
                    services.forEach { service ->
                        addLine("服务  ${service.uuid}")
                        service.characteristics.take(MAX_GATT_CHARACTERISTICS - shownCharacteristics).forEach { ch ->
                            shownCharacteristics++
                            val props = propertyNames(ch.properties).joinToString(", ")
                            addButton("${ch.uuid}  [$props]") {
                                if (!isCurrentGatt(g, expectedGeneration)) {
                                    addLine("设备连接已变化，请重新选择特征。")
                                    return@addButton
                                }
                                if ((ch.properties and BluetoothGattCharacteristic.PROPERTY_READ) != 0) {
                                    if (beginGattOperation(g, "读取特征")) {
                                        try {
                                            if (!g.readCharacteristic(ch)) { finishGattOperation(g); addLine("读取请求未能排队，请稍后重试。") }
                                            else addLine("已发送读取请求，等待设备响应…")
                                        } catch (e: Exception) { finishGattOperation(g); addLine("读取请求失败：${e.message}") }
                                    }
                                } else addLine("该特征未声明 READ 属性。")
                                if ((ch.properties and (BluetoothGattCharacteristic.PROPERTY_NOTIFY or BluetoothGattCharacteristic.PROPERTY_INDICATE)) != 0) {
                                    addButton("订阅通知：${ch.uuid}") { subscribe(g, ch) }
                                }
                            }
                        }
                    }
                }
            } catch (error: Exception) {
                invalidateGattSession(expectedGeneration)
                try { g.disconnect(); g.close() } catch (_: Exception) { }
                runOnUiThread { if (!isFinishing && !isDestroyed) addLine("读取 GATT 服务失败：${error.message ?: "未知错误"}") }
            }
        }

        @Deprecated("Deprecated by Android; retained for API 29 compatibility")
        override fun onCharacteristicRead(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            if (!isCurrentGatt(g, expectedGeneration)) return
            finishGattOperation(g)
            val value = characteristic.value
            if (status == BluetoothGatt.GATT_SUCCESS) recordObservation(expectedGeneration, characteristic, value, "read")
            runOnUiThread { if (isCurrentGatt(g, expectedGeneration) && !isFinishing && !isDestroyed) addLine("读取 ${characteristic.uuid}：${if (status == 0) hex(value) else "失败 $status"}") }
        }

        override fun onCharacteristicRead(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray, status: Int) {
            if (!isCurrentGatt(g, expectedGeneration)) return
            finishGattOperation(g)
            if (status == BluetoothGatt.GATT_SUCCESS) recordObservation(expectedGeneration, characteristic, value, "read")
            runOnUiThread { if (isCurrentGatt(g, expectedGeneration) && !isFinishing && !isDestroyed) addLine("读取 ${characteristic.uuid}：${if (status == 0) hex(value) else "失败 $status"}") }
        }

        override fun onDescriptorWrite(g: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            if (!isCurrentGatt(g, expectedGeneration)) return
            finishGattOperation(g)
            runOnUiThread {
                if (!isCurrentGatt(g, expectedGeneration) || isFinishing || isDestroyed) return@runOnUiThread
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    addLine("通知订阅已确认：${descriptor.characteristic.uuid}")
                } else {
                    try { g.setCharacteristicNotification(descriptor.characteristic, false) } catch (_: Exception) { }
                    addLine("通知订阅失败（status=$status）")
                }
            }
        }

        override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (!isCurrentGatt(g, expectedGeneration)) return
            recordObservation(expectedGeneration, characteristic, characteristic.value, "notify")
            runOnUiThread { if (isCurrentGatt(g, expectedGeneration) && !isFinishing && !isDestroyed) addLine("通知 ${characteristic.uuid}：${hex(characteristic.value)}") }
        }

        // Android 13+ supplies the received bytes directly. Do not read the
        // mutable characteristic.value field here: it may already contain a
        // later notification by the time this callback is handled.
        override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
            if (!isCurrentGatt(g, expectedGeneration)) return
            val captured = value.copyOf()
            recordObservation(expectedGeneration, characteristic, captured, "notify")
            runOnUiThread {
                if (isCurrentGatt(g, expectedGeneration) && !isFinishing && !isDestroyed) {
                    addLine("通知 ${characteristic.uuid}：${hex(captured)}")
                }
            }
        }
    }

    private fun subscribe(g: BluetoothGatt, ch: BluetoothGattCharacteristic) {
        if (!beginGattOperation(g, "订阅通知")) return
        try {
            if (!g.setCharacteristicNotification(ch, true)) { finishGattOperation(g); addLine("无法启用本地通知"); return }
            val descriptor = ch.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"))
            if (descriptor == null) {
                g.setCharacteristicNotification(ch, false)
                finishGattOperation(g)
                addLine("设备未提供标准 CCCD 描述符")
                return
            }
            val value = if ((ch.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0)
                BluetoothGattDescriptor.ENABLE_INDICATION_VALUE else BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            val accepted = if (Build.VERSION.SDK_INT >= 33) {
                g.writeDescriptor(descriptor, value) == android.bluetooth.BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                descriptor.value = value
                @Suppress("DEPRECATION")
                g.writeDescriptor(descriptor)
            }
            if (!accepted) {
                g.setCharacteristicNotification(ch, false)
                finishGattOperation(g)
                addLine("通知订阅请求未能发送")
            } else addLine("已请求订阅通知：${ch.uuid}")
        } catch (e: Exception) {
            try { g.setCharacteristicNotification(ch, false) } catch (_: Exception) { }
            finishGattOperation(g)
            addLine("订阅失败：${e.message}")
        }
    }

    private fun clearConnectionTimeout() { connectionTimeout?.let(handler::removeCallbacks); connectionTimeout = null }
    private fun clearDiscoveryTimeout() { discoveryTimeout?.let(handler::removeCallbacks); discoveryTimeout = null }
    private fun clearOperationTimeout() { operationTimeout?.let(handler::removeCallbacks); operationTimeout = null }
    private fun clearGattTimeouts() { clearConnectionTimeout(); clearDiscoveryTimeout(); clearOperationTimeout() }

    private fun armConnectionTimeout(target: BluetoothGatt) {
        clearConnectionTimeout()
        // A fast device may connect before connectGatt returns to the caller.
        if (BleSessionController.connected || target !== gatt) return
        val timeout = Runnable {
            if (isCurrentGatt(target)) {
                invalidateGattSession(activeSessionGeneration)
                pendingGattOperation = null
                try { target.disconnect(); target.close() } catch (_: Exception) { }
                try { AuditLog.record(this@BleExplorerActivity, "BLE", "GATT connection", "TIMED_OUT", "15-second connection deadline") } catch (_: Exception) { }
                addLine("蓝牙连接等待超过 15 秒，已记录超时并释放连接。")
            }
        }
        connectionTimeout = timeout
        handler.postDelayed(timeout, 15_000L)
    }

    private fun armDiscoveryTimeout(target: BluetoothGatt) {
        clearDiscoveryTimeout()
        val timeout = Runnable {
            if (target === gatt) {
                // Invalidate the generation as well as the socket. Merely marking
                // the session disconnected leaves its generation active, allowing
                // stale callbacks to race with a later reconnect.
                invalidateGattSession(activeSessionGeneration)
                pendingGattOperation = null
                try { target.disconnect(); target.close() } catch (_: Exception) { }
                try { AuditLog.record(this@BleExplorerActivity, "BLE", "GATT discovery", "TIMED_OUT", "12-second discovery deadline") } catch (_: Exception) { }
                addLine("GATT 服务发现超过 12 秒，已记录超时并释放连接。")
            }
        }
        discoveryTimeout = timeout
        handler.postDelayed(timeout, 12_000L)
    }

    private fun beginGattOperation(target: BluetoothGatt, label: String): Boolean {
        if (!isCurrentGatt(target)) { addLine("连接已变化，请重新选择设备。"); return false }
        if (pendingGattOperation != null) { addLine("另一项 GATT 操作仍在执行，请稍后重试。"); return false }
        pendingGattOperation = label
        clearOperationTimeout()
        val timeout = Runnable {
            if (target === gatt && pendingGattOperation == label) {
                invalidateGattSession(activeSessionGeneration)
                pendingGattOperation = null
                try { target.disconnect(); target.close() } catch (_: Exception) { }
                try { AuditLog.record(this@BleExplorerActivity, "BLE", "GATT operation", "TIMED_OUT", "12-second operation deadline; connection reset") } catch (_: Exception) { }
                addLine("BLE 操作“$label”超过 12 秒，已记录超时并断开连接以重置 GATT 队列。")
            }
        }
        operationTimeout = timeout
        handler.postDelayed(timeout, 12_000L)
        return true
    }

    private fun finishGattOperation(target: BluetoothGatt) {
        if (target !== gatt) return
        pendingGattOperation = null
        clearOperationTimeout()
    }
    private fun recordObservation(expectedGeneration: Long, ch: BluetoothGattCharacteristic, value: ByteArray?, kind: String) {
        val bytes = value ?: return
        val entry = JSONObject().put("uuid", ch.uuid.toString()).put("kind", kind)
            .put("hex", hex(bytes.copyOf(minOf(bytes.size, 128)))).put("utf8", bytes.copyOf(minOf(bytes.size, 128)).toString(Charsets.UTF_8).take(64))
            .put("truncated", bytes.size > 128)
            .put("length", bytes.size).put("capturedAtEpochMs", System.currentTimeMillis())
        BleSessionController.appendObservation(expectedGeneration, entry)
    }

    private fun showConnectedSnapshot() {
        if (BleSessionController.deviceAddress.isNotBlank()) {
            addLine("上次连接设备：${BleSessionController.deviceName} · ${BleSessionController.deviceAddress}")
            addLine("已缓存 GATT 服务和最近观测数据，可供 AI 在下一次对话中分析。")
        } else addLine("尚未连接 BLE 设备。")
    }

    private fun propertyNames(p: Int): List<String> = buildList {
        if (p and BluetoothGattCharacteristic.PROPERTY_READ != 0) add("READ")
        if (p and BluetoothGattCharacteristic.PROPERTY_WRITE != 0) add("WRITE")
        if (p and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0) add("WRITE_NO_RESPONSE")
        if (p and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0) add("NOTIFY")
        if (p and BluetoothGattCharacteristic.PROPERTY_INDICATE != 0) add("INDICATE")
        if (p and BluetoothGattCharacteristic.PROPERTY_SIGNED_WRITE != 0) add("SIGNED_WRITE")
    }

    private fun hex(bytes: ByteArray?): String = bytes?.joinToString(" ") { "%02X".format(it) } ?: ""
    private fun addLine(value: String) {
  content.addView(TextView(this).apply {
   text = value
   textSize = 13f
   setTextColor(FaarAppearance.resolve(this@BleExplorerActivity).text)
   setPadding(dp(12), dp(9), dp(12), dp(9))
   background = FaarAppearance.artSurface(this@BleExplorerActivity,
       FaarAppearance.resolve(this@BleExplorerActivity).surface, 12)
   setTextIsSelectable(true)
  })
 }
    private fun addButton(value: String, action: () -> Unit) {
        content.addView(Button(this).apply {
            text = value; isAllCaps = false; minHeight = dp(48)
            background = FaarAppearance.artSurface(this@BleExplorerActivity,
                FaarAppearance.resolve(this@BleExplorerActivity).accent, 12)
            setTextColor(FaarAppearance.contentColorFor(FaarAppearance.resolve(this@BleExplorerActivity).accent))
            setOnClickListener { action() }
        })
    }
    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onPause() {
        stopScan()
        super.onPause()
    }

    override fun onDestroy() {
        stopScan()
        clearGattTimeouts()
        pendingGattOperation = null
        try { gatt?.disconnect(); gatt?.close() } catch (_: Exception) {}
        val closingGeneration = activeSessionGeneration
        gatt = null
        if (closingGeneration >= 0L) BleSessionController.endSession(closingGeneration)
        activeSessionGeneration = -1L
        super.onDestroy()
    }
}
