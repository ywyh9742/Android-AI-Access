package dev.feiyu.faar

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class FaarLegalActivity : Activity() {
    private val bg = Color.rgb(7, 10, 16)
    private val panel = Color.rgb(19, 27, 39)
    private val accent = Color.rgb(112, 177, 245)
    private val muted = Color.rgb(164, 179, 199)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(true)
            window.insetsController?.let {
                it.systemBarsBehavior = android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                it.hide(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars())
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
                android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(16))
            setBackgroundColor(bg)
        }
        root.setOnApplyWindowInsetsListener { view, insets ->
            val safeTop = if (android.os.Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetTop ?: 0 else 0
            val safeLeft = if (android.os.Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetLeft ?: 0 else 0
            val safeRight = if (android.os.Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetRight ?: 0 else 0
            view.setPadding(maxOf(dp(22), safeLeft), maxOf(dp(22), safeTop + dp(10)), maxOf(dp(22), safeRight), dp(16))
            insets
        }

        val scroll = ScrollView(this).apply { clipToPadding = false }
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(body)
        body.addView(text("FAAR  /  DEVICE ACCESS", 10f, accent, true))
        body.addView(text("先了解设备权限", 27f, Color.WHITE, true).apply {
            setPadding(0, dp(8), 0, dp(5))
        })
        body.addView(text(
            "FAAR 只会在你使用相关功能时申请对应权限。现在不想授权也没关系，之后可以在「设置」里随时查看和开启。",
            14f, muted
        ).apply { setPadding(0, 0, 0, dp(12)) })

        permissionCard(body, "屏幕画面", "用于把当前屏幕提供给你连接的 AI，帮助它理解界面并协助完成任务。启动屏幕会话时，Android 会弹出系统确认。")
        permissionCard(body, "无障碍交互", "用于在你明确允许后执行点击和滑动。只有需要 AI 操作界面时才需要；你可以随时在系统无障碍设置中关闭。")
        permissionCard(body, "通知与后台运行", "通知用于显示正在运行的屏幕会话。电池后台设置是可选项，用来减少系统中断，不是使用 FAAR 的前提。")
        permissionCard(body, "AI 网络连接", "连接 AI 服务后，你主动提交的文字或屏幕内容可能发送给你选择的模型服务商。FAAR 不会在未连接 AI 时自动上传屏幕内容。")
        permissionCard(body, "设备状态数据", "电量、温度、内存、存储、网络状态和屏幕方向用于展示设备状态。大多数只读状态不需要额外弹出权限。")

        val note = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = rounded(panel, 15)
        }
        note.addView(text("你始终可以自己决定", 14f, Color.WHITE, true))
        note.addView(text(
            "拒绝某项权限不会阻止你进入大厅，也不会自动开启其他权限。之后进入「原生」面板可查看连接状态；进入「设置」可重新申请或撤销授权。FAAR 不会绕过 Android 的系统确认。",
            12f, muted
        ).apply { setPadding(0, dp(5), 0, 0) })
        body.addView(note, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(2); bottomMargin = dp(14) })

        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(button("进入 FAAR", accent) {
            getSharedPreferences("faar_legal", MODE_PRIVATE).edit()
                .putString("accepted_version", "3.0.0").apply()
            startActivity(Intent(this, FaarControlCenterActivity::class.java))
            finish()
        })
        root.addView(button("暂时退出", Color.rgb(43, 54, 70)) { finish() })
        setContentView(root)
        root.requestApplyInsets()
    }

    private fun permissionCard(parent: LinearLayout, title: String, description: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = rounded(panel, 15)
        }
        card.addView(text(title, 14f, Color.WHITE, true))
        card.addView(text(description, 12f, muted).apply { setPadding(0, dp(5), 0, 0) })
        parent.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
    }

    private fun button(title: String, color: Int, action: () -> Unit) = TextView(this).apply {
        text = title
        textSize = 14f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        background = rounded(color, 13)
        setPadding(dp(14), dp(14), dp(14), dp(14))
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = true
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), Color.argb(25, 140, 170, 210))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}