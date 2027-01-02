package dev.feiyu.faar

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.StatFs
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.text.Selection
import android.text.Spannable
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object DeviceDiagnostics {
    data class Entry(val time: Long, val level: String, val source: String, val message: String)
    private const val PREFS = "faar_device_diagnostics"
    private const val KEY = "events"
    private const val LIMIT = 1200
    private val secret = Regex("(?i)(api[_-]?key|access[_-]?token|refresh[_-]?token|authorization|password|secret|pairing[_-]?token)\\s*[:=]\\s*[^\\s,;]+")
    private val bearer = Regex("(?i)Bearer\\s+[A-Za-z0-9._~+/-]+=*")

    fun sanitize(value: String): String = bearer.replace(secret.replace(value, "[REDACTED]"), "Bearer [REDACTED]").take(5000)

    @Synchronized fun record(context: Context, level: String, source: String, message: String) {
        try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val old = JSONArray(prefs.getString(KEY, "[]") ?: "[]")
            val next = JSONArray()
            for (i in (old.length() - LIMIT + 1).coerceAtLeast(0) until old.length()) next.put(old.optJSONObject(i) ?: JSONObject())
            next.put(JSONObject().put("time", System.currentTimeMillis()).put("level", level.uppercase(Locale.ROOT))
                .put("source", sanitize(source).take(100)).put("message", sanitize(message)))
            prefs.edit().putString(KEY, next.toString()).apply()
        } catch (_: Throwable) { }
    }

    fun read(context: Context): List<Entry> {
        val out = ArrayList<Entry>()
        try {
            val a = JSONArray(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]")
            for (i in 0 until a.length()) {
                val x = a.optJSONObject(i) ?: continue
                out.add(Entry(x.optLong("time"), x.optString("level"), x.optString("source"), sanitize(x.optString("message"))))
            }
        } catch (_: Throwable) { }
        try {
            val a = AuditLog.read(context)
            for (i in 0 until a.length()) {
                val x = a.optJSONObject(i) ?: continue
                val result = x.optString("result", "INFO")
                val level = if (result.contains("FAIL", true) || result.contains("ERROR", true)) "ERROR"
                    else if (result.contains("WARN", true) || result.contains("BLOCK", true) || result.contains("UNKNOWN", true)) "WARN" else "INFO"
                val source = x.optString("actor", "操作记录")
                val message = sanitize(listOf(x.optString("action"), result, x.optString("detail")).filter { it.isNotBlank() }.joinToString(" · "))
                if (out.none { it.source == source && it.message == message }) out.add(Entry(x.optLong("time"), level, source, message))
            }
        } catch (_: Throwable) { }
        return out.sortedBy { it.time }.takeLast(LIMIT + 100)
    }

    fun runtimeOverview(c: Context): JSONObject {
        val prefs = c.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val master = prefs.getBoolean("runtime_master_enabled", false)
        val events = read(c)
        val errors = events.count { it.level.equals("ERROR", true) }
        val warnings = events.count { it.level.equals("WARN", true) || it.level.equals("WARNING", true) }
        val crashText = crash(c)
        val hasCrash = crashText != "No retained crash report."
        val accessibilityEnabled = runCatching {
            FaarAccessibilityService.isEnabledInSystemSettings(c)
        }.getOrDefault(false)
        val accessibilityConnected = runCatching {
            FaarAccessibilityService.isConnected()
        }.getOrDefault(false)
        val projection = ProjectionService.isRunning
        val freshFrame = runCatching { ProjectionService.hasFreshFrame() }.getOrDefault(false)
        val nativeInitialized = NativeCapabilityRuntime.isInitialized()
        val bridgeRunning = runCatching { BridgeServer.isRunning() }.getOrDefault(false)
        val aiPrefs = c.getSharedPreferences("faar_ai_provider_config", Context.MODE_PRIVATE)
        val aiProviderLabels = linkedMapOf(
            "deepseek" to "DeepSeek", "qwen" to "Qwen", "baidu" to "百度千帆",
            "zhipu" to "智谱 GLM", "moonshot" to "Kimi", "siliconflow" to "硅基流动",
            "volcengine" to "火山引擎", "tencent" to "腾讯混元", "openai" to "OpenAI",
            "anthropic" to "Claude", "gemini" to "Gemini", "custom" to "自定义模型"
        )
        val configuredModels = aiProviderLabels.mapNotNull { (id, name) ->
            val base = aiPrefs.getString(id + "_base", "").orEmpty()
            val key = AiProviderStore.get(c, id)
            val models = AiModelSelectionStore.read(
                aiPrefs.getString(id + "_models", null), aiPrefs.getString(id + "_model", "")
            ).filter { AiProviderPolicy.isChatReady(id, base, it, key) }
            models.takeIf { it.isNotEmpty() }?.let { "$name：${it.joinToString("、")}" }
        }
        val aiConfigured = configuredModels.isNotEmpty() &&
            runCatching { AiProviderCatalog.hasConfiguredProvider(c) }.getOrDefault(false)
        val aiDetail = if (configuredModels.isEmpty()) {
            "尚未接入可用 AI 模型；请在 AI 接入页面配置服务商、API Key 和模型。"
        } else {
            configuredModels.joinToString("；") + "。已配置不代表网络连通性测试或模型调用已通过。"
        }
        val bluetoothSupported = c.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
        val bluetoothPermissions = if (Build.VERSION.SDK_INT >= 31) {
            listOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        val bluetoothPermissionGranted = bluetoothPermissions.all {
            runCatching { c.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)
        }
        val bluetoothAdapterEnabled = runCatching {
            (c.getSystemService(Context.BLUETOOTH_SERVICE) as? android.bluetooth.BluetoothManager)
                ?.adapter?.isEnabled == true
        }.getOrDefault(false)
        val ttsReady = runCatching { VoiceOutputEngine.isReady() }.getOrDefault(false)
        val projectionError = ProjectionService.lastStartupError
            ?: ProjectionService.frameSnapshotError
            ?: ProjectionService.lastStopReason
        val overall = when {
            !master -> "已暂停"
            hasCrash || errors > 0 -> "需要检查"
            else -> "运行中"
        }
        val overallDetail = when {
            !master -> "运行总开关已关闭；自动化与本机服务暂停。系统已授予的权限不会自动撤销。"
            hasCrash -> "检测到最近一次保留的崩溃报告，请查看崩溃记录与完整日志。"
            errors > 0 -> "应用记录中存在错误事件；请按时间顺序查看日志，并结合各子系统当前状态判断是否仍在发生。"
            else -> "应用运行总开关已开启；各子系统独立显示授权、连接与运行情况。单项能力未启动不代表整个应用故障。"
        }
        val accessibility = when {
            accessibilityConnected -> "已连接"
            accessibilityEnabled -> "系统已启用，等待服务连接"
            else -> "未启用"
        }
        val screen = when {
            projection && freshFrame -> "采集运行中，画面帧就绪"
            projection -> "采集运行中，等待画面帧"
            else -> "未启动（需本次系统授权）"
        }
        val native = when {
            !master -> "已暂停"
            nativeInitialized -> "已初始化"
            else -> "等待初始化"
        }
        val bridge = when {
            bridgeRunning -> "监听中"
            !master -> "已暂停"
            else -> "未启动"
        }
        val ai = if (aiConfigured) "已配置" else "未配置"
        val bluetooth = when {
            !bluetoothSupported -> "设备不支持 BLE"
            !bluetoothPermissionGranted -> "需要附近设备权限"
            !bluetoothAdapterEnabled -> "系统蓝牙未开启"
            else -> "可用，等待用户主动扫描/连接"
        }
        val voice = when {
            ttsReady -> "引擎就绪"
            !VoiceOutputEngine.error().isNullOrBlank() -> "初始化异常"
            else -> "待初始化"
        }
        return JSONObject()
            .put("capturedAt", System.currentTimeMillis())
            .put("overallStatus", overall)
            .put("overallDetail", overallDetail)
            .put("process", JSONObject().put("pid", android.os.Process.myPid())
                .put("uid", android.os.Process.myUid()).put("state", "应用进程运行中"))
            .put("masterSwitch", if (master) "开启" else "关闭")
            .put("nativeCapabilities", native)
            .put("accessibility", accessibility)
            .put("screenCaptureSession", screen)
            .put("screenCaptureDetail", sanitize(projectionError.orEmpty()))
            .put("commandBridge", bridge)
            .put("aiProvider", ai)
            .put("aiProviderDetail", aiDetail)
            .put("bluetooth", bluetooth)
            .put("nativeVoice", voice)
            .put("errorCount", errors)
            .put("warningCount", warnings)
            .put("crashReportPresent", hasCrash)
    }

    fun snapshot(c: Context): JSONObject {
        val info = try {
            @Suppress("DEPRECATION")
            c.packageManager.getPackageInfo(c.packageName, 0)
        } catch (_: Exception) { null }
        val memory = ActivityManager.MemoryInfo()
        try { (c.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(memory) } catch (_: Exception) { }
        val battery = try { c.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) } catch (_: Exception) { null }
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val batteryTemperature = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val batteryVoltage = battery?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val plugged = battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val batteryState = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "充电中"
            BatteryManager.BATTERY_STATUS_FULL -> "已充满"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "放电中"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "未充电"
            else -> "未知"
        }
        val pluggedLabel = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "交流电源"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "无线充电"
            else -> if (plugged == 0) "未连接电源" else "其他电源"
        }
        val storage = runCatching {
            StatFs(c.filesDir.absolutePath).let { it.availableBytes to it.totalBytes }
        }.getOrDefault(-1L to -1L)
        val appHeap = Runtime.getRuntime()
        val thermal = if (Build.VERSION.SDK_INT >= 29) runCatching { (c.getSystemService(Context.POWER_SERVICE) as PowerManager).currentThermalStatus }.getOrDefault(-1) else -1
        val cm = c.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val caps = runCatching { cm?.getNetworkCapabilities(cm.activeNetwork) }.getOrNull()
        val network = when {
            caps == null -> "disconnected"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
            else -> "other"
        }
        val prefs = c.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val accessibility = runCatching { FaarAccessibilityService.isEnabledInSystemSettings(c) }.getOrDefault(false)
        val connected = runCatching { FaarAccessibilityService.isConnected() }.getOrDefault(false)
        val permissions = JSONArray()
        val reportedPermissions = mutableListOf(
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.FOREGROUND_SERVICE
        )
        if (Build.VERSION.SDK_INT >= 34) {
            reportedPermissions += Manifest.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION
        }
        if (Build.VERSION.SDK_INT >= 33) {
            reportedPermissions += Manifest.permission.POST_NOTIFICATIONS
        }
        if (Build.VERSION.SDK_INT >= 31) {
            reportedPermissions += Manifest.permission.BLUETOOTH_SCAN
            reportedPermissions += Manifest.permission.BLUETOOTH_CONNECT
        } else {
            reportedPermissions += Manifest.permission.BLUETOOTH
            reportedPermissions += Manifest.permission.BLUETOOTH_ADMIN
            reportedPermissions += Manifest.permission.ACCESS_FINE_LOCATION
        }
        reportedPermissions.forEach {
            permissions.put(JSONObject().put("permission", it).put("granted",
                runCatching { c.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)))
        }
        return JSONObject().put("capturedAt", System.currentTimeMillis())
            .put("app", JSONObject().put("package", c.packageName).put("version", info?.versionName ?: "unknown")
                .put("versionCode", if (Build.VERSION.SDK_INT >= 28) info?.longVersionCode ?: -1L else info?.versionCode ?: -1))
            .put("device", JSONObject().put("manufacturer", Build.MANUFACTURER).put("model", Build.MODEL)
                .put("android", Build.VERSION.RELEASE).put("sdk", Build.VERSION.SDK_INT).put("abis", JSONArray(Build.SUPPORTED_ABIS.toList())))
            .put("runtime", JSONObject().put("uptimeMs", android.os.SystemClock.elapsedRealtime())
                .put("cpuCores", appHeap.availableProcessors())
                .put("memoryAvailableBytes", memory.availMem).put("memoryTotalBytes", memory.totalMem).put("lowMemory", memory.lowMemory)
                .put("appHeapMaxBytes", appHeap.maxMemory()).put("appHeapTotalBytes", appHeap.totalMemory())
                .put("appHeapFreeBytes", appHeap.freeMemory())
                .put("appStorageAvailableBytes", storage.first).put("appStorageTotalBytes", storage.second)
                .put("batteryPercent", if (level >= 0 && scale > 0) level * 100 / scale else -1)
                .put("batteryStatus", status).put("batteryState", batteryState)
                .put("batteryTemperatureC", if (batteryTemperature >= 0) batteryTemperature / 10.0 else -1.0)
                .put("batteryVoltageMv", batteryVoltage).put("batteryPlugged", plugged).put("batteryPluggedLabel", pluggedLabel)
                .put("thermalStatus", thermal).put("network", network)
                .put("networkValidated", caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ?: false)
                .put("masterEnabled", prefs.getBoolean("runtime_master_enabled", false))
                .put("highPrivilegeMode", prefs.getBoolean("high_privilege_mode", false))
                .put("projectionRunning", ProjectionService.isRunning)
                .put("projectionFrameReady", runCatching { ProjectionService.hasFreshFrame() }.getOrDefault(false))
                .put("videoStreamAvailable", ProjectionService.videoStreamAvailable)
                .put("projectionStartupError", sanitize(ProjectionService.lastStartupError.orEmpty()))
                .put("projectionStopReason", sanitize(ProjectionService.lastStopReason.orEmpty()))
                .put("projectionFrameError", sanitize(ProjectionService.frameSnapshotError.orEmpty()))
                .put("accessibilityEnabled", accessibility).put("accessibilityConnected", connected)
                .put("bluetoothLeSupported", c.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)))
            .put("permissions", permissions)
            .put("overallRuntime", runtimeOverview(c))
            .put("systemLimit", "普通应用无法读取其他应用/系统进程的完整私有日志；MediaProjection 需要 Android 单次授权。")
    }

    fun report(c: Context): String {
        val entries = read(c)
        val errors = entries.count { it.level == "ERROR" }
        val warnings = entries.count { it.level == "WARN" || it.level == "WARNING" }
        val out = StringBuilder("ANDROID AI ACCESS · COMPLETE DIAGNOSTIC REPORT\n")
        out.append("生成时间：").append(time(System.currentTimeMillis())).append("\n")
        out.append("范围：应用运行日志、Activity 生命周期、操作审计、设备/权限/服务状态。\n")
        out.append("限制：Android 沙盒不允许普通应用读取其他进程完整私有日志。\n\n")
        out.append("=== OVERALL RUNTIME STATUS ===\n").append(runtimeOverview(c).toString(2)).append("\n\n")
        out.append("=== DEVICE SNAPSHOT ===\n").append(snapshot(c).toString(2)).append("\n\n")
        out.append("=== SUMMARY ===\n记录 ").append(entries.size).append(" · 错误 ").append(errors).append(" · 警告 ").append(warnings).append("\n\n")
        out.append("=== CHRONOLOGICAL RECORDS ===\n")
        entries.forEach { out.append("[").append(time(it.time)).append("] [").append(it.level).append("] [")
            .append(it.source).append("] ").append(it.message).append("\n") }
        out.append("\n=== APPLICATION FUNCTION INSPECTION ===\n")
            .append(AppInspection.toJson(AppInspection.inspect(c)).toString(2)).append("\n\n")
        out.append("=== CRASH REPORT ===\n").append(crash(c))
        return out.toString()
    }

    fun audit(c: Context): String {
        val source = AuditLog.read(c); val result = JSONArray()
        for (i in 0 until source.length()) {
            val x = source.optJSONObject(i) ?: continue; val y = JSONObject()
            x.keys().forEach { key -> val value = x.opt(key); y.put(key, if (value is String) sanitize(value) else value) }
            result.put(y)
        }
        return result.toString(2)
    }

    fun crash(c: Context): String = try {
        val f = java.io.File(c.filesDir, "faar-last-crash.txt")
        if (f.isFile) sanitize(f.readText()).take(30000) else "No retained crash report."
    } catch (_: Exception) { "Crash report unavailable." }

    fun time(t: Long) = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date(t))
}

class DeviceDiagnosticsActivity : Activity() {
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var logView: TextView? = null
    private var summary: TextView? = null
    private var query = ""
    private var filter = "ALL"
    private var logRefreshPaused = false
    private var lastRenderedLogText = ""
    private var refreshToggleButton: Button? = null
    private var logHint: TextView? = null
    private var inspectionSummaryView: TextView? = null
    private var inspectionDetailsView: TextView? = null
    @Volatile private var inspectionInProgress = false
    private val ticker = object : Runnable {
        override fun run() { if (!isFinishing && !isDestroyed) { refresh(); handler.postDelayed(this, 2000L) } }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        DeviceDiagnostics.record(this, "INFO", "诊断中心", "打开全面运行检查窗口")
        val fg = Color.rgb(225, 235, 245); val muted = Color.rgb(145, 160, 178); val accent = Color.rgb(100, 190, 255)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 22, 18, 12); setBackgroundColor(Color.rgb(9, 13, 19)) }
        root.addView(TextView(this).apply { text = "APPLICATION INSPECTION"; textSize = 18f; setTextColor(accent) })
        root.addView(TextView(this).apply { text = "应用检修 · 功能检查 / 运行日志 / 操作记录 / 设备状态"; textSize = 12f; setTextColor(muted); setPadding(0, 5, 0, 12) })
        summary = TextView(this).apply { textSize = 12f; setTextColor(fg); setPadding(12, 12, 12, 12); setBackgroundColor(Color.rgb(18, 25, 35)) }
        root.addView(summary, LinearLayout.LayoutParams(-1, -2))
        val runtimeStatus = TextView(this).apply {
            textSize = 11f
            setTextColor(muted)
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.rgb(15, 21, 30))
        }
        root.addView(runtimeStatus, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 6 })
        runtimeStatusView = runtimeStatus
        val inspectionCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.rgb(18, 25, 35))
        }
        inspectionCard.addView(TextView(this).apply {
            text = "应用功能检修"; textSize = 14f; setTextColor(fg)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        inspectionCard.addView(TextView(this).apply {
            text = "本地只读检查，不会擅自联网、扫描蓝牙、启动屏幕采集或执行设备操作。"
            textSize = 10f; setTextColor(muted); setPadding(0, 4, 0, 6)
        })
        inspectionSummaryView = TextView(this).apply {
            text = "正在检查应用功能…"; textSize = 11f; setTextColor(fg); setPadding(0, 4, 0, 6)
        }
        inspectionCard.addView(inspectionSummaryView)
        inspectionDetailsView = TextView(this).apply {
            text = "等待检查结果"; textSize = 10f; setTextColor(muted); setPadding(0, 4, 0, 6)
            setTextIsSelectable(true)
        }
        inspectionCard.addView(inspectionDetailsView)
        inspectionCard.addView(makeButton("重新检查全部功能", accent) { runInspection() })
        root.addView(inspectionCard, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 6 })
        val environment = TextView(this).apply {
            textSize = 11f
            setTextColor(muted)
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.rgb(18, 25, 35))
        }
        root.addView(environment, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 6 })
        environmentStatusView = environment
        val search = EditText(this).apply {
            hint = "搜索日志、模块、错误码或关键词"; setSingleLine(true); textSize = 13f; setTextColor(fg); setHintTextColor(muted)
            setPadding(12, 4, 12, 4); setBackgroundColor(Color.rgb(18, 25, 35))
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { query = s?.toString().orEmpty(); refresh() }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        root.addView(search, LinearLayout.LayoutParams(-1, 48).apply { topMargin = 10 })
        val filters = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("ALL" to "全部", "ERROR" to "错误", "WARN" to "警告", "INFO" to "信息", "DEBUG" to "调试").forEach { pair ->
            filters.addView(makeButton(pair.second, accent) { filter = pair.first; refresh() },
                LinearLayout.LayoutParams(0, 42, 1f).apply { setMargins(2, 8, 2, 8) })
        }
        root.addView(filters)
        val logControls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        refreshToggleButton = makeButton("暂停日志自动刷新", accent) {
            logRefreshPaused = !logRefreshPaused
            refreshToggleButton?.text = if (logRefreshPaused) "恢复日志自动刷新" else "暂停日志自动刷新"
            logHint?.text = if (logRefreshPaused) "日志自动刷新已暂停；设备与整体状态仍会更新。" else "长按日志选择并复制；存在文本选区时自动刷新会暂时保留当前内容。"
        }
        logControls.addView(refreshToggleButton, LinearLayout.LayoutParams(0, 40, 1f).apply { rightMargin = 4 })
        logControls.addView(makeButton("立即刷新", accent) {
            logView?.let { view ->
                (view.text as? Spannable)?.let { Selection.removeSelection(it) }
            }
            logRefreshPaused = false
            refreshToggleButton?.text = "暂停日志自动刷新"
            refresh(forceLogUpdate = true)
        }, LinearLayout.LayoutParams(0, 40, 1f).apply { leftMargin = 4 })
        root.addView(logControls, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 4 })
        logHint = TextView(this).apply {
            text = "长按日志选择并复制；存在文本选区时自动刷新会暂时保留当前内容。"
            textSize = 10f
            setTextColor(muted)
            setPadding(2, 4, 2, 5)
        }
        root.addView(logHint)
        logView = TextView(this).apply {
            textSize = 11f
            setTextColor(Color.rgb(190, 215, 235))
            typeface = android.graphics.Typeface.MONOSPACE
            setTextIsSelectable(true)
            isLongClickable = true
            contentDescription = "运行日志，可长按选择和复制文本"
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.BLACK)
        }
        root.addView(ScrollView(this).apply { addView(logView); isFillViewport = true }, LinearLayout.LayoutParams(-1, 0, 1f))
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(makeButton("复制全部", accent) { copy(DeviceDiagnostics.report(this@DeviceDiagnosticsActivity)) },
            LinearLayout.LayoutParams(0, 48, 1f).apply { setMargins(2, 8, 4, 2) })
        actions.addView(makeButton("下载完整 ZIP", accent) {
            startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE); type = "application/zip"; putExtra(Intent.EXTRA_TITLE, "Android-AI-Access-diagnostics.zip")
            }, 7311)
        }, LinearLayout.LayoutParams(0, 48, 1f).apply { setMargins(4, 8, 2, 2) })
        root.addView(actions)
        root.addView(TextView(this).apply { text = "仅收集 AA 自身运行记录、操作审计及 Android 允许访问的设备状态；不会绕过系统权限读取其他应用私有日志。"; textSize = 10f; setTextColor(muted); setPadding(2, 8, 2, 0) })
        setContentView(root); refresh(); runInspection(); handler.postDelayed(ticker, 2000L)
    }

    private var runtimeStatusView: TextView? = null
    private var environmentStatusView: TextView? = null

    private fun makeButton(title: String, color: Int, action: () -> Unit) =
        Button(this).apply { text = title; isAllCaps = false; textSize = 11f; setTextColor(color); setBackgroundColor(Color.rgb(18, 25, 35)); setOnClickListener { action() } }

    private fun runInspection() {
        if (inspectionInProgress || isFinishing || isDestroyed) return
        inspectionInProgress = true
        inspectionSummaryView?.text = "正在检查本地组件、权限门控与能力状态…"
        inspectionDetailsView?.text = "不会发送模型请求或执行设备操作。"
        Thread({
            val result = runCatching { AppInspection.inspect(applicationContext) }
            runOnUiThread {
                inspectionInProgress = false
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess { checks ->
                    val normal = checks.count { it.state in setOf("正常", "本地检查通过", "工具注册正常", "注册正常", "服务已连接", "画面帧就绪", "基础条件正常", "引擎就绪", "监听中", "组件可加载", "已读取") }
                    val attention = checks.size - normal
                    inspectionSummaryView?.text = "检查完成：$normal 项本地正常 · $attention 项需要配置、授权、启动或实测（共 ${checks.size} 项）"
                    inspectionDetailsView?.text = AppInspection.format(checks)
                    DeviceDiagnostics.record(applicationContext, "INFO", "应用检修", "全面检查完成：${checks.size} 项；本地正常 $normal 项；需关注 $attention 项")
                }.onFailure { error ->
                    inspectionSummaryView?.text = "检查未完成"
                    inspectionDetailsView?.text = DeviceDiagnostics.sanitize(error.message ?: error.javaClass.simpleName)
                    DeviceDiagnostics.record(applicationContext, "ERROR", "应用检修", "全面检查失败：" + (error.message ?: error.javaClass.simpleName))
                }
            }
        }, "AA-App-Inspection").start()
    }

    private fun refresh(forceLogUpdate: Boolean = false) {
        val all = DeviceDiagnostics.read(this)
        val shown = all.filter { (filter == "ALL" || it.level == filter) && (query.isBlank() || it.source.contains(query, true) || it.message.contains(query, true)) }
        val errors = all.count { it.level == "ERROR" }; val warnings = all.count { it.level == "WARN" || it.level == "WARNING" }
        val snapshot = DeviceDiagnostics.snapshot(this)
        val overview = snapshot.optJSONObject("overallRuntime") ?: DeviceDiagnostics.runtimeOverview(this)
        val device = snapshot.optJSONObject("device") ?: JSONObject()
        val app = snapshot.optJSONObject("app") ?: JSONObject()
        val runtime = snapshot.optJSONObject("runtime") ?: JSONObject()
        val permissions = snapshot.optJSONArray("permissions")
        val permissionCount = permissions?.length() ?: 0
        val grantedCount = if (permissions == null) 0 else
            (0 until permissions.length()).count { permissions.optJSONObject(it)?.optBoolean("granted", false) == true }
        val battery = runtime.optInt("batteryPercent", -1).let { if (it >= 0) "$it%" else "未知" }
        val memoryTotal = runtime.optLong("memoryTotalBytes", -1L)
        val memoryAvailable = runtime.optLong("memoryAvailableBytes", -1L)
        val storageAvailable = runtime.optLong("appStorageAvailableBytes", -1L)
        val storageTotal = runtime.optLong("appStorageTotalBytes", -1L)
        val heapMax = runtime.optLong("appHeapMaxBytes", -1L)
        val heapTotal = runtime.optLong("appHeapTotalBytes", -1L)
        val heapFree = runtime.optLong("appHeapFreeBytes", -1L)
        val heapUsed = if (heapTotal >= heapFree && heapFree >= 0L) heapTotal - heapFree else -1L
        val memoryLabel = if (memoryTotal > 0L && memoryAvailable >= 0L) {
            "${formatBytes(memoryAvailable)} 可用 / ${formatBytes(memoryTotal)} 总量"
        } else "未知"
        val heapLabel = if (heapUsed >= 0L && heapMax > 0L) {
            "${formatBytes(heapUsed)} 已用 / ${formatBytes(heapMax)} 上限"
        } else "未知"
        val storageLabel = if (storageAvailable >= 0L && storageTotal > 0L) {
            "${formatBytes(storageAvailable)} 可用 / ${formatBytes(storageTotal)} 总量"
        } else "未知"
        val batteryTemperature = runtime.optDouble("batteryTemperatureC", -1.0)
        val batteryTemperatureLabel = if (batteryTemperature >= 0.0) String.format(Locale.ROOT, "%.1f°C", batteryTemperature) else "温度未知"
        val batteryVoltage = runtime.optInt("batteryVoltageMv", -1)
        val batteryVoltageLabel = if (batteryVoltage > 0) "$batteryVoltage mV" else "电压未知"
        val networkLabel = when (runtime.optString("network")) {
            "wifi" -> "Wi-Fi"
            "cellular" -> "移动网络"
            "ethernet" -> "以太网"
            "disconnected" -> "未连接"
            "bluetooth" -> "蓝牙网络"
            else -> "其他/未知网络"
        }
        val thermalLabel = when (runtime.optInt("thermalStatus", -1)) {
            PowerManager.THERMAL_STATUS_NONE -> "正常"
            PowerManager.THERMAL_STATUS_LIGHT -> "轻微"
            PowerManager.THERMAL_STATUS_MODERATE -> "中等"
            PowerManager.THERMAL_STATUS_SEVERE -> "严重"
            PowerManager.THERMAL_STATUS_CRITICAL -> "临界"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "紧急"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "系统热关机"
            else -> "未知"
        }
        environmentStatusView?.text =
            "设备与系统：${device.optString("manufacturer")} ${device.optString("model")} · Android ${device.optString("android")} (API ${device.optInt("sdk", -1)})\n" +
            "应用：${app.optString("package")} · ${app.optString("version")} (versionCode ${app.optString("versionCode")}) · ABI ${(device.optJSONArray("abis")?.let { array -> (0 until array.length()).joinToString(", ") { array.optString(it) } }).orEmpty()}\n" +
            "设备资源：电量 $battery（${runtime.optString("batteryState", "未知")}，$batteryTemperatureLabel，$batteryVoltageLabel，${runtime.optString("batteryPluggedLabel", "电源未知")}）\n" +
            "内存：$memoryLabel · 应用堆：$heapLabel · CPU 逻辑核心：${runtime.optInt("cpuCores", -1)}\n" +
            "应用数据分区：$storageLabel\n" +
            "设备状态：热状态 $thermalLabel · 网络 $networkLabel（已验证：${runtime.optBoolean("networkValidated", false)}）\n" +
            "权限概览：$grantedCount / $permissionCount 项已授予 · BLE 支持：${runtime.optBoolean("bluetoothLeSupported", false)}"
        summary?.text = "运行状态：${overview.optString("overallStatus")}\n" +
            "记录 ${all.size} · 筛选 ${shown.size} · 错误 $errors · 警告 $warnings · 崩溃报告：${if (overview.optBoolean("crashReportPresent")) "存在" else "无"}"
        runtimeStatusView?.text = overview.optString("overallDetail") + "\n" +
            "原生能力：${overview.optString("nativeCapabilities")} · 无障碍：${overview.optString("accessibility")}\n" +
            "屏幕会话：${overview.optString("screenCaptureSession")} · 命令桥：${overview.optString("commandBridge")}\n" +
            "AI 接入：${overview.optString("aiProvider")} · 蓝牙：${overview.optString("bluetooth")} · 原生语音：${overview.optString("nativeVoice")}"
        val out = StringBuilder()
        shown.takeLast(600).forEach { e ->
            out.append(DeviceDiagnostics.time(e.time)).append("  ").append(e.level.padEnd(5)).append("  [")
                .append(e.source).append("] ").append(e.message).append("\n")
        }
        val nextText = if (out.isEmpty()) "当前筛选没有记录。" else out.toString()
        val current = logView?.text as? Spannable
        val hasSelection = current != null &&
            Selection.getSelectionStart(current) >= 0 &&
            Selection.getSelectionEnd(current) >= 0 &&
            Selection.getSelectionStart(current) != Selection.getSelectionEnd(current)
        if (forceLogUpdate || (!logRefreshPaused && !hasSelection)) {
            if (nextText != lastRenderedLogText || logView?.text?.toString() != nextText) {
                logView?.text = nextText
                lastRenderedLogText = nextText
            }
            logHint?.text = if (logRefreshPaused) {
                "日志自动刷新已暂停；整体运行状态仍会更新。"
            } else {
                "长按日志选择并复制；文本选区存在时自动刷新会暂时保留内容。"
            }
        } else if (hasSelection) {
            logHint?.text = "已保留当前文本选区；复制完成后可点“立即刷新”或恢复自动刷新。"
        } else {
            logHint?.text = "日志自动刷新已暂停；整体运行状态仍会更新。"
        }
    }

    private fun formatBytes(value: Long): String {
        if (value < 0L) return "未知"
        val mib = value / (1024.0 * 1024.0)
        return if (mib >= 1024.0) String.format(Locale.ROOT, "%.1f GB", mib / 1024.0)
        else String.format(Locale.ROOT, "%.0f MB", mib)
    }

    private fun copy(value: String) {
        try {
            (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("AA diagnostics", value))
            Toast.makeText(this, "诊断内容已复制", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) { Toast.makeText(this, "复制失败：" + (e.message ?: e.javaClass.simpleName), Toast.LENGTH_LONG).show() }
    }

    @Deprecated("Legacy result callback retained for Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 7311 || resultCode != RESULT_OK || data?.data == null) return
        val uri = data.data!!
        Thread({
            try {
                contentResolver.openOutputStream(uri)?.use { stream ->
                    ZipOutputStream(stream).use { zip ->
                        fun add(name: String, text: String) { zip.putNextEntry(ZipEntry(name)); zip.write(text.toByteArray(Charsets.UTF_8)); zip.closeEntry() }
                        add("complete-diagnostic-report.txt", DeviceDiagnostics.report(this))
                        add("device-state.json", DeviceDiagnostics.snapshot(this).toString(2))
                        add("activity-audit.json", DeviceDiagnostics.audit(this))
                        add("application-inspection.json", AppInspection.toJson(AppInspection.inspect(this)).toString(2))
                        add("last-crash.txt", DeviceDiagnostics.crash(this))
                        add("README.txt", "包含应用运行日志、操作审计和可访问设备状态。Android 沙盒不允许普通应用读取其他应用完整私有日志。")
                    }
                } ?: throw IllegalStateException("无法写入所选文件")
                DeviceDiagnostics.record(this, "INFO", "诊断中心", "完整诊断 ZIP 导出成功")
                runOnUiThread { Toast.makeText(this, "诊断 ZIP 已保存", Toast.LENGTH_LONG).show() }
            } catch (e: Exception) {
                DeviceDiagnostics.record(this, "ERROR", "诊断中心", "ZIP 导出失败：" + (e.message ?: e.javaClass.simpleName))
                runOnUiThread { Toast.makeText(this, "导出失败：" + (e.message ?: e.javaClass.simpleName), Toast.LENGTH_LONG).show() }
            }
        }, "AA-Diagnostics-Export").start()
    }

    override fun onPause() { handler.removeCallbacks(ticker); super.onPause() }
    override fun onResume() { super.onResume(); refresh(); handler.removeCallbacks(ticker); handler.postDelayed(ticker, 2000L) }
    override fun onDestroy() { handler.removeCallbacks(ticker); super.onDestroy() }
}
