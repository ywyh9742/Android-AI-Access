package dev.feiyu.faar

import android.app.Activity
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import android.app.AlertDialog
import java.io.File
import java.io.FileOutputStream
import java.io.PrintWriter
import java.io.StringWriter

class FaarApplication : Application() {
    private var crashDialogShown = false

    override fun onCreate() {
        super.onCreate()
        DeviceDiagnostics.record(this, "INFO", "Application", "应用进程启动")
        recordPreviousProcessExits()
        // Install diagnostics before any app-owned initialization so early startup
        // failures (including agreement-gate launches) are captured as well.
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                val writer = StringWriter()
                error.printStackTrace(PrintWriter(writer))
                val version = try {
                    @Suppress("DEPRECATION")
                    packageManager.getPackageInfo(packageName, 0).versionName ?: "unknown"
                } catch (_: Exception) { "unknown" }
                val report = buildString {
                    appendLine("FAAR crash report")
                    appendLine("version=$version")
                    appendLine("android=${android.os.Build.VERSION.RELEASE} (SDK ${android.os.Build.VERSION.SDK_INT})")
                    appendLine("device=${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
                    appendLine("thread=${thread.name}")
                    appendLine()
                    append(writer.toString())
                }
                DeviceDiagnostics.record(this, "ERROR", "UncaughtException", "thread=" + thread.name + "\n" + writer.toString())
                persistCrashReport(report)
            } catch (_: Throwable) {
                // Crash reporting must never replace the original failure.
            }
            if (previous != null) previous.uncaughtException(thread, error)
            else {
                android.os.Process.killProcess(android.os.Process.myPid())
                kotlin.system.exitProcess(10)
            }
        }
        try { AuditLog.reconcileInFlight(this) } catch (_: Exception) { }
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, state: Bundle?) { DeviceDiagnostics.record(this@FaarApplication, "DEBUG", "ActivityLifecycle", activity.javaClass.simpleName + " created") }
            override fun onActivityStarted(activity: Activity) { DeviceDiagnostics.record(this@FaarApplication, "DEBUG", "ActivityLifecycle", activity.javaClass.simpleName + " started") }
            override fun onActivityResumed(activity: Activity) {
                DeviceDiagnostics.record(this@FaarApplication, "DEBUG", "ActivityLifecycle", activity.javaClass.simpleName + " resumed")
                // Never attach a diagnostic window while an Activity is only being
                // created. Wait until Android has resumed and attached its window.
                activity.window.decorView.post {
                    val decor = activity.window.decorView
                    if (!crashDialogShown && decor.isAttachedToWindow &&
                        !activity.isFinishing && !activity.isDestroyed) {
                        val report = File(filesDir, CRASH_FILE)
                        if (report.isFile && report.length() > 0L) {
                            crashDialogShown = true
                            try {
                                showPendingReport(activity)
                            } catch (_: Throwable) {
                                // Diagnostics must never become a second startup failure.
                                crashDialogShown = false
                            }
                        }
                    }
                }
            }
            override fun onActivityPaused(activity: Activity) { DeviceDiagnostics.record(this@FaarApplication, "DEBUG", "ActivityLifecycle", activity.javaClass.simpleName + " paused") }
            override fun onActivityStopped(activity: Activity) { DeviceDiagnostics.record(this@FaarApplication, "DEBUG", "ActivityLifecycle", activity.javaClass.simpleName + " stopped") }
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) { DeviceDiagnostics.record(this@FaarApplication, "DEBUG", "ActivityLifecycle", activity.javaClass.simpleName + " destroyed") }
        })
    }

    private fun recordPreviousProcessExits() {
        if (android.os.Build.VERSION.SDK_INT < 30) return
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager ?: return
        val prefs = getSharedPreferences("faar_device_diagnostics", Context.MODE_PRIVATE)
        var lastRecorded = prefs.getLong("last_process_exit_timestamp", 0L)
        val exits = runCatching {
            manager.getHistoricalProcessExitReasons(packageName, 0, 8)
        }.getOrDefault(emptyList())
        exits.asSequence()
            .filter { it.processName == packageName || it.processName?.startsWith("$packageName:") == true }
            .filter { it.timestamp > lastRecorded }
            .sortedBy { it.timestamp }
            .forEach { exit ->
                val reason = when (exit.reason) {
                    android.app.ApplicationExitInfo.REASON_EXIT_SELF -> "应用主动退出"
                    android.app.ApplicationExitInfo.REASON_SIGNALED -> "进程收到系统信号"
                    android.app.ApplicationExitInfo.REASON_LOW_MEMORY -> "系统内存回收"
                    android.app.ApplicationExitInfo.REASON_CRASH -> "应用崩溃"
                    android.app.ApplicationExitInfo.REASON_CRASH_NATIVE -> "原生代码崩溃"
                    android.app.ApplicationExitInfo.REASON_ANR -> "应用无响应（ANR）"
                    android.app.ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "应用初始化失败"
                    android.app.ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "权限变化导致进程结束"
                    android.app.ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "系统判定资源使用过量"
                    android.app.ApplicationExitInfo.REASON_USER_REQUESTED -> "用户请求结束进程"
                    android.app.ApplicationExitInfo.REASON_USER_STOPPED -> "用户停止应用"
                    android.app.ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "依赖进程结束"
                    else -> "其他进程退出原因（${exit.reason}）"
                }
                val severity = when (exit.reason) {
                    android.app.ApplicationExitInfo.REASON_CRASH,
                    android.app.ApplicationExitInfo.REASON_CRASH_NATIVE,
                    android.app.ApplicationExitInfo.REASON_ANR -> "ERROR"
                    else -> "WARN"
                }
                val detail = buildString {
                    append(reason)
                    append("；时间=").append(exit.timestamp)
                    append("；PID=").append(exit.pid)
                    append("；PSS=").append(exit.pss).append("KB")
                    append("；RSS=").append(exit.rss).append("KB")
                    if (!exit.description.isNullOrBlank()) append("；系统说明=").append(exit.description.take(180))
                }
                DeviceDiagnostics.record(this, severity, "上次进程退出", detail)
                lastRecorded = maxOf(lastRecorded, exit.timestamp)
                prefs.edit().putLong("last_process_exit_timestamp", lastRecorded).apply()
            }
    }

    private fun persistCrashReport(report: String) {
        val target = File(filesDir, CRASH_FILE)
        val temporary = File(filesDir, "$CRASH_FILE.tmp")
        try {
            FileOutputStream(temporary).use { output ->
                output.write(report.toByteArray(Charsets.UTF_8))
                output.fd.sync()
            }
            // Rename on the same filesystem so a process death cannot leave a
            // half-written report at the path used by the next launch.
            if (!temporary.renameTo(target)) {
                FileOutputStream(target).use { output ->
                    output.write(report.toByteArray(Charsets.UTF_8))
                    output.fd.sync()
                }
                temporary.delete()
            }
        } catch (_: Throwable) {
            try { temporary.delete() } catch (_: Throwable) { }
            // Reporting is best-effort and must not mask the original crash.
        }
    }

    private fun showPendingReport(activity: Activity) {
        val file = File(filesDir, CRASH_FILE)
        if (!file.exists() || activity.isFinishing || activity.isDestroyed) return
        val report = try { file.readText() } catch (_: Exception) { return }
        if (report.isBlank()) return

        val body = TextView(activity).apply {
            text = report
            textSize = 12f
            setPadding(28, 20, 28, 20)
            setTextIsSelectable(true)
        }
        val scroll = ScrollView(activity).apply { addView(body) }
        val dialog = AlertDialog.Builder(activity)
            .setTitle("FAAR 启动诊断")
            .setMessage("检测到上一次启动异常。请点「复制诊断信息」，然后把内容发给我。")
            .setView(scroll)
            .setPositiveButton("复制诊断信息") { _, _ ->
                val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                if (clipboard != null) {
                    try {
                        clipboard.setPrimaryClip(ClipData.newPlainText("FAAR crash report", report))
                        // Keep the report if clipboard access fails; never discard the only copy.
                        file.delete()
                    } catch (_: Throwable) {
                        crashDialogShown = false
                    }
                } else {
                    crashDialogShown = false
                }
            }
            .setNegativeButton("暂不处理") { _, _ -> }
            .create()
        dialog.setOnDismissListener { /* Keep report until copied, so it can be retrieved later. */ }
        if (!activity.isFinishing && !activity.isDestroyed) dialog.show()
    }

    companion object {
        private const val CRASH_FILE = "faar-last-crash.txt"
    }
}
