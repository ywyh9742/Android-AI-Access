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
        listOf(Manifest.permission.INTERNET, Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.ACCESS_FINE_LOCATION).forEach {
            permissions.put(JSONObject().put("permission", it).put("granted",
                runCatching { c.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)))
        }
        return JSONObject().put("capturedAt", System.currentTimeMillis())
            .put("app", JSONObject().put("package", c.packageName).put("version", info?.versionName ?: "unknown")
                .put("versionCode", if (Build.VERSION.SDK_INT >= 28) info?.longVersionCode ?: -1L else info?.versionCode ?: -1))
            .put("device", JSONObject().put("manufacturer", Build.MANUFACTURER).put("model", Build.MODEL)
                .put("android", Build.VERSION.RELEASE).put("sdk", Build.VERSION.SDK_INT).put("abis", JSONArray(Build.SUPPORTED_ABIS.toList())))
            .put("runtime", JSONObject().put("uptimeMs", android.os.SystemClock.elapsedRealtime())
                .put("memoryAvailableBytes", memory.availMem).put("memoryTotalBytes", memory.totalMem).put("lowMemory", memory.lowMemory)
                .put("appStorageAvailableBytes", runCatching { StatFs(c.filesDir.absolutePath).availableBytes }.getOrDefault(-1L))
                .put("batteryPercent", if (level >= 0 && scale > 0) level * 100 / scale else -1)
                .put("batteryStatus", status).put("thermalStatus", thermal).put("network", network)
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
        out.append("=== DEVICE SNAPSHOT ===\n").append(snapshot(c).toString(2)).append("\n\n")
        out.append("=== SUMMARY ===\n记录 ").append(entries.size).append(" · 错误 ").append(errors).append(" · 警告 ").append(warnings).append("\n\n")
        out.append("=== CHRONOLOGICAL RECORDS ===\n")
        entries.forEach { out.append("[").append(time(it.time)).append("] [").append(it.level).append("] [")
            .append(it.source).append("] ").append(it.message).append("\n") }
        out.append("\n=== CRASH REPORT ===\n").append(crash(c))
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
    private val ticker = object : Runnable {
        override fun run() { if (!isFinishing && !isDestroyed) { refresh(); handler.postDelayed(this, 2000L) } }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        DeviceDiagnostics.record(this, "INFO", "诊断中心", "打开全面运行检查窗口")
        val fg = Color.rgb(225, 235, 245); val muted = Color.rgb(145, 160, 178); val accent = Color.rgb(100, 190, 255)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 22, 18, 12); setBackgroundColor(Color.rgb(9, 13, 19)) }
        root.addView(TextView(this).apply { text = "DEVICE DIAGNOSTICS"; textSize = 18f; setTextColor(accent) })
        root.addView(TextView(this).apply { text = "全面运行检查 · 实时日志 / 操作记录 / 设备状态"; textSize = 12f; setTextColor(muted); setPadding(0, 5, 0, 12) })
        summary = TextView(this).apply { textSize = 12f; setTextColor(fg); setPadding(12, 12, 12, 12); setBackgroundColor(Color.rgb(18, 25, 35)) }
        root.addView(summary, LinearLayout.LayoutParams(-1, -2))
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
        logView = TextView(this).apply { textSize = 11f; setTextColor(Color.rgb(190, 215, 235)); typeface = android.graphics.Typeface.MONOSPACE; setTextIsSelectable(true); setPadding(12, 12, 12, 12); setBackgroundColor(Color.BLACK) }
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
        setContentView(root); refresh(); handler.postDelayed(ticker, 2000L)
    }

    private fun makeButton(title: String, color: Int, action: () -> Unit) =
        Button(this).apply { text = title; isAllCaps = false; textSize = 11f; setTextColor(color); setBackgroundColor(Color.rgb(18, 25, 35)); setOnClickListener { action() } }

    private fun refresh() {
        val all = DeviceDiagnostics.read(this)
        val shown = all.filter { (filter == "ALL" || it.level == filter) && (query.isBlank() || it.source.contains(query, true) || it.message.contains(query, true)) }
        val errors = all.count { it.level == "ERROR" }; val warnings = all.count { it.level == "WARN" || it.level == "WARNING" }
        summary?.text = "设备：${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
            "记录 ${all.size} · 筛选 ${shown.size} · 错误 $errors · 警告 $warnings\n" +
            "总开关：" + (if (getSharedPreferences("faar_settings", MODE_PRIVATE).getBoolean("runtime_master_enabled", false)) "开启" else "关闭") +
            " · 屏幕采集：" + (if (ProjectionService.isRunning) "运行中" else "未运行") +
            " · 无障碍：" + (if (FaarAccessibilityService.isConnected()) "已连接" else "未连接")
        val out = StringBuilder()
        shown.takeLast(600).forEach { e ->
            out.append(DeviceDiagnostics.time(e.time)).append("  ").append(e.level.padEnd(5)).append("  [")
                .append(e.source).append("] ").append(e.message).append("\n")
        }
        logView?.text = if (out.isEmpty()) "当前筛选没有记录。" else out.toString()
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
