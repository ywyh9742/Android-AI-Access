package com.skypilot.companion

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val projectionRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); render() }
    override fun onResume() { super.onResume(); if (::status.isInitialized) updateStatus() }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
            setBackgroundColor(0xFF101522.toInt())
        }
        fun label(value: String, size: Float, color: Int = 0xFFFFFFFF.toInt()) = TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
        }
        root.addView(label("SkyPilot", 30f))
        root.addView(label("让 AI 看见游戏，再决定下一步。", 15f, 0xFFB8C2D9.toInt()))
        status = label("正在检查权限…", 14f, 0xFFB8C2D9.toInt())
        root.addView(status, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 28 })
        root.addView(button("开启无障碍服务") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        root.addView(button("授权屏幕捕获") { requestScreenCapture() })
        root.addView(button("测试：向右滑动 300 毫秒") {
            val service = SkyAccessibilityService.instance
            if (service == null) toast("请先开启无障碍服务") else service.swipe(0.35f, 0.55f, 0.70f, 0.55f, 300)
        })
        root.addView(button("停止后台观察") { stopService(Intent(this, ScreenCaptureService::class.java)); toast("已发送停止指令") })
        root.addView(label("说明：授权后可在光遇保持前台时持续后台采集画面，约 5 帧/秒。画面只保留在内存中，不保存、不上传。AI 识别与自动决策尚未接入。", 13f, 0xFF9AA8C4.toInt()).apply { setPadding(0, 24, 0, 0) })
        setContentView(root)
        updateStatus()
    }

    private fun button(title: String, action: () -> Unit) = Button(this).apply {
        text = title; isAllCaps = false; setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 14 }
    }

    private fun requestScreenCapture() {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(), projectionRequest)
    }

    @Deprecated("Starter implementation")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == projectionRequest && resultCode == RESULT_OK && data != null) {
            val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
            }
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent) else startService(serviceIntent)
            toast("屏幕捕获已授权，正在启动")
        }
    }

    private fun updateStatus() {
        val enabled = isAccessibilityEnabled()
        val capturing = CaptureFrameRepository.lastFrameAtMs > 0L
        status.text = "无障碍服务：${if (enabled) "已开启" else "未开启"}\n后台观察：${if (capturing) "正在采集（${CaptureFrameRepository.frameCount.get()} 帧）" else "未运行"}\n本地控制端：就绪"
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expected = ComponentName(this, SkyAccessibilityService::class.java).flattenToString()
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
