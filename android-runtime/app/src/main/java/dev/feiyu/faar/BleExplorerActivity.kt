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
object BleSessionStore {
    @Volatile var deviceName: String = ""
    @Volatile var deviceAddress: String = ""
    @Volatile var servicesJson: String = "[]"
    @Volatile var observationsJson: String = "[]"
    @Volatile var connected: Boolean = false

    @Synchronized
    fun beginConnection(name: String, address: String) {
        deviceName = name
        deviceAddress = address
        servicesJson = "[]"
        observationsJson = "[]"
        connected = false
    }

    @Synchronized
    fun updateConnectionState(value: Boolean) { connected = value }

    @Synchronized
    fun setServices(name: String, address: String, services: String) {
        deviceName = name
        deviceAddress = address
        servicesJson = services
        connected = true
    }

    // Keep the raw Bluetooth address local; only user-collected protocol data
    // and a display name are included in the AI context.
    @Synchronized
    fun snapshot(maxObservations: Int = 80): JSONObject {
        val allObservations = JSONArray(observationsJson)
        val limit = maxObservations.coerceIn(0, 80)
        val selected = JSONArray()
        for (index in maxOf(0, allObservations.length() - limit) until allObservations.length()) {
            selected.put(allObservations.getJSONObject(index))
        }
        return JSONObject()
            .put("connectionState", if (connected) "CONNECTED" else "DISCONNECTED")
            .put("deviceName", deviceName)
            .put("services", JSONArray(servicesJson))
            .put("observationCount", allObservations.length())
            .put("observationsTruncated", allObservations.length() > limit)
            .put("observations", selected)
    }
}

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
    private val devices = LinkedHashMap<String, BluetoothDevice>()
    private val rows = mutableListOf<String>()
    private var scanning = false
    private var activeScanner: BluetoothLeScanner? = null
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
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(12))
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
            setOnClickListener { ensurePermissionsAndScan() }
        }
        root.addView(scan)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(Button(this).apply { text = "返回"; setOnClickListener { finish() } })
        setContentView(root)
        if (!hasBluetoothPermissions()) requestPermissions(requiredPermissions(), 701)
        else showConnectedSnapshot()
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
            BleSessionStore.beginConnection(name, device.address)
            addLine("正在连接 $name…")
            val connectedGatt = device.connectGatt(this, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            if (connectedGatt == null) {
                BleSessionStore.updateConnectionState(false)
                addLine("Android 未能创建 GATT 连接，请重试。")
                return
            }
            gatt = connectedGatt
            armConnectionTimeout(connectedGatt)
        } catch (e: Exception) { addLine("连接失败：${e.message}") }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            if (g !== gatt) {
                try { g.close() } catch (_: Exception) { }
                return
            }
            if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                clearConnectionTimeout()
                try {
                    BleSessionStore.updateConnectionState(true)
                    armDiscoveryTimeout(g)
                    if (!g.discoverServices()) {
                        clearDiscoveryTimeout()
                        BleSessionStore.updateConnectionState(false)
                        if (gatt === g) gatt = null
                        try { g.disconnect(); g.close() } catch (_: Exception) { }
                        runOnUiThread { addLine("Android 未能启动 GATT 服务发现，连接已释放。") }
                    }
                } catch (e: Exception) {
                    BleSessionStore.updateConnectionState(false)
                    if (gatt === g) gatt = null
                    try { g.disconnect(); g.close() } catch (_: Exception) { }
                    runOnUiThread { addLine("GATT 服务发现失败：${e.message}") }
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                clearGattTimeouts()
                pendingGattOperation = null
                BleSessionStore.updateConnectionState(false)
                if (gatt === g) gatt = null
                try { g.close() } catch (_: Exception) { }
                runOnUiThread { addLine("蓝牙设备已断开（status=$status）") }
            } else if (status != BluetoothGatt.GATT_SUCCESS) {
                clearGattTimeouts()
                pendingGattOperation = null
                BleSessionStore.updateConnectionState(false)
                if (gatt === g) gatt = null
                try { g.disconnect(); g.close() } catch (_: Exception) { }
                runOnUiThread { addLine("蓝牙连接状态异常（status=$status）") }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            if (g !== gatt) return
            clearDiscoveryTimeout()
            if (status != BluetoothGatt.GATT_SUCCESS) {
                BleSessionStore.updateConnectionState(false)
                if (gatt === g) gatt = null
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
                BleSessionStore.setServices(discoveredName, discoveredAddress, serviceArray.toString())
                runOnUiThread {
                    if (g !== gatt || isFinishing || isDestroyed) return@runOnUiThread
                    addLine("已发现 ${services.size} 个服务、最多展示 $MAX_GATT_CHARACTERISTICS 个特征。选择特征可读取或订阅通知。")
                    var shownCharacteristics = 0
                    services.forEach { service ->
                        addLine("服务  ${service.uuid}")
                        service.characteristics.take(MAX_GATT_CHARACTERISTICS - shownCharacteristics).forEach { ch ->
                            shownCharacteristics++
                            val props = propertyNames(ch.properties).joinToString(", ")
                            addButton("${ch.uuid}  [$props]") {
                                if (g !== gatt) {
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
                BleSessionStore.updateConnectionState(false)
                runOnUiThread { if (g === gatt) addLine("读取 GATT 服务失败：${error.message ?: "未知错误"}") }
            }
        }

        @Deprecated("Deprecated by Android; retained for API 29 compatibility")
        override fun onCharacteristicRead(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            if (g !== gatt) return
            finishGattOperation(g)
            val value = characteristic.value
            if (status == BluetoothGatt.GATT_SUCCESS) recordObservation(characteristic, value, "read")
            runOnUiThread { addLine("读取 ${characteristic.uuid}：${if (status == 0) hex(value) else "失败 $status"}") }
        }

        override fun onCharacteristicRead(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray, status: Int) {
            if (g !== gatt) return
            finishGattOperation(g)
            if (status == BluetoothGatt.GATT_SUCCESS) recordObservation(characteristic, value, "read")
            runOnUiThread { addLine("读取 ${characteristic.uuid}：${if (status == 0) hex(value) else "失败 $status"}") }
        }

        override fun onDescriptorWrite(g: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            if (g !== gatt) return
            finishGattOperation(g)
            runOnUiThread {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    addLine("通知订阅已确认：${descriptor.characteristic.uuid}")
                } else {
                    try { g.setCharacteristicNotification(descriptor.characteristic, false) } catch (_: Exception) { }
                    addLine("通知订阅失败（status=$status）")
                }
            }
        }

        override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (g !== gatt) return
            recordObservation(characteristic, characteristic.value, "notify")
            runOnUiThread { addLine("通知 ${characteristic.uuid}：${hex(characteristic.value)}") }
        }

        // Android 13+ supplies the received bytes directly. Do not read the
        // mutable characteristic.value field here: it may already contain a
        // later notification by the time this callback is handled.
        override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
            if (g !== gatt) return
            val captured = value.copyOf()
            recordObservation(characteristic, captured, "notify")
            runOnUiThread {
                if (g === gatt && !isFinishing && !isDestroyed) {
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
        if (BleSessionStore.connected || target !== gatt) return
        val timeout = Runnable {
            if (target === gatt) {
                gatt = null; pendingGattOperation = null
                BleSessionStore.updateConnectionState(false)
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
                gatt = null; pendingGattOperation = null
                BleSessionStore.updateConnectionState(false)
                try { target.disconnect(); target.close() } catch (_: Exception) { }
                try { AuditLog.record(this@BleExplorerActivity, "BLE", "GATT discovery", "TIMED_OUT", "12-second discovery deadline") } catch (_: Exception) { }
                addLine("GATT 服务发现超过 12 秒，已记录超时并释放连接。")
            }
        }
        discoveryTimeout = timeout
        handler.postDelayed(timeout, 12_000L)
    }

    private fun beginGattOperation(target: BluetoothGatt, label: String): Boolean {
        if (target !== gatt) { addLine("连接已变化，请重新选择设备。"); return false }
        if (pendingGattOperation != null) { addLine("另一项 GATT 操作仍在执行，请稍后重试。"); return false }
        pendingGattOperation = label
        clearOperationTimeout()
        val timeout = Runnable {
            if (target === gatt && pendingGattOperation == label) {
                pendingGattOperation = null; gatt = null
                BleSessionStore.updateConnectionState(false)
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
    private fun recordObservation(ch: BluetoothGattCharacteristic, value: ByteArray?, kind: String) {
        val bytes = value ?: return
        val entry = JSONObject().put("uuid", ch.uuid.toString()).put("kind", kind)
            .put("hex", hex(bytes.copyOf(minOf(bytes.size, 128)))).put("utf8", bytes.copyOf(minOf(bytes.size, 128)).toString(Charsets.UTF_8).take(64))
            .put("truncated", bytes.size > 128)
            .put("length", bytes.size).put("capturedAtEpochMs", System.currentTimeMillis())
        synchronized(BleSessionStore) {
            val list = JSONArray(BleSessionStore.observationsJson)
            list.put(entry)
            val bounded = JSONArray()
            for (i in maxOf(0, list.length() - 80) until list.length()) bounded.put(list.getJSONObject(i))
            BleSessionStore.observationsJson = bounded.toString()
        }
    }

    private fun showConnectedSnapshot() {
        if (BleSessionStore.deviceAddress.isNotBlank()) {
            addLine("上次连接设备：${BleSessionStore.deviceName} · ${BleSessionStore.deviceAddress}")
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
    private fun addLine(value: String) { content.addView(TextView(this).apply { text = value; textSize = 12f; setPadding(4, 7, 4, 7) }) }
    private fun addButton(value: String, action: () -> Unit) {
        content.addView(Button(this).apply { text = value; isAllCaps = false; setOnClickListener { action() } })
    }
    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        stopScan()
        clearGattTimeouts()
        pendingGattOperation = null
        try { gatt?.disconnect(); gatt?.close() } catch (_: Exception) {}
        gatt = null
        BleSessionStore.updateConnectionState(false)
        super.onDestroy()
    }
}
