package dev.feiyu.faar

import android.app.Activity
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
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
        try { AuditLog.reconcileInFlight(this) } catch (_: Exception) { }
        // The authenticated loopback command bridge serves native capabilities
        // independently of screen projection; video capture remains optional.
        try { BridgeServer.start(this) }
        catch (error: Exception) {
            try { AuditLog.record(this, "命令桥接", "应用启动", "FAILED", error.message ?: error.javaClass.simpleName) } catch (_: Exception) { }
        }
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
                File(filesDir, CRASH_FILE).writeText(report)
            } catch (_: Throwable) {
                // Crash reporting must never replace the original failure.
            }
            if (previous != null) previous.uncaughtException(thread, error)
            else {
                android.os.Process.killProcess(android.os.Process.myPid())
                kotlin.system.exitProcess(10)
            }
        }
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, state: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityResumed(activity: Activity) {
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
                            } catch (_: RuntimeException) {
                                // A diagnostic UI failure must never crash the app again.
                                crashDialogShown = false
                            }
                        }
                    }
                }
            }
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    private fun showPendingReport(activity: Activity) {
        val file = File(filesDir, CRASH_FILE)
        if (!file.exists() || activity.isFinishing || activity.isDestroyed) return
        val report = try { file.readText() } catch (_: Exception) { return }
        if (report.isBlank()) return

        val body = TextView(activity).apply {
            text = report
            textSize = 12f
            setTextColor(Color.rgb(220, 228, 239))
            setPadding(28, 20, 28, 20)
            setTextIsSelectable(true)
        }
        val scroll = ScrollView(activity).apply { addView(body) }
        val dialog = AlertDialog.Builder(activity)
            .setTitle("FAAR 启动诊断")
            .setMessage("检测到上一次启动异常。请点「复制诊断信息」，然后把内容发给我。")
            .setView(scroll)
            .setPositiveButton("复制诊断信息") { _, _ ->
                val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("FAAR crash report", report))
                file.delete()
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
