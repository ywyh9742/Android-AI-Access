package dev.feiyu.faar

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val projectionRequest = 4101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        status = TextView(this).apply {
            textSize = 16f
            text = "FAAR：本机屏幕视频运行环境\n视频流：127.0.0.1:18765（H.264，长度前缀帧协议）\n触控：通过系统无障碍服务授权"
        }
        layout.addView(status)
        layout.addView(Button(this).apply {
            text = "授权并开始屏幕视频"
            setOnClickListener {
                val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                startActivityForResult(manager.createScreenCaptureIntent(), projectionRequest)
            }
        })
        layout.addView(Button(this).apply {
            text = "开启触控无障碍授权"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        layout.addView(Button(this).apply {
            text = "停止视频服务"
            setOnClickListener { stopService(Intent(this@MainActivity, ProjectionService::class.java)); status.append("\n视频服务已停止") }
        })
        setContentView(layout)
    }

    @Deprecated("Legacy result callback is used to keep this app dependency-free")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == projectionRequest && resultCode == RESULT_OK && data != null) {
            val intent = Intent(this, ProjectionService::class.java).apply {
                putExtra(ProjectionService.EXTRA_RESULT_CODE, resultCode)
                putExtra(ProjectionService.EXTRA_RESULT_DATA, data)
            }
            startForegroundService(intent)
            status.append("\n屏幕授权已交给前台服务；本地视频服务启动中。")
        }
    }
}
