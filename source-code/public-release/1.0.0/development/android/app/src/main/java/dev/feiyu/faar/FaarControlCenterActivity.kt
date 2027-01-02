package dev.feiyu.faar

import android.app.Activity
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.FrameLayout
import android.media.projection.MediaProjectionConfig
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class FaarControlCenterActivity : Activity() {
    @Volatile private var refreshInProgress = false
    @Volatile private var nativeInitializationError: String? = null
    private var bg = Color.BLACK
    private var surface = Color.rgb(17, 17, 17)
    private var surfaceAlt = Color.rgb(25, 25, 25)
    private var accent = Color.rgb(112, 177, 245)
    private var white = Color.WHITE
    private var muted = Color.rgb(170, 170, 170)
    private var green = Color.rgb(35, 170, 112)
    private var appearance = "system"
    private lateinit var content: LinearLayout
    private lateinit var shell: LinearLayout
    private var activeScrollView: ScrollView? = null
    private var activeScrollPage: String? = null
    private var page = "home"
    private var pendingScrollY = 0
    private var feedbackSharePending = false
    private var feedbackReturnPage = "settings"
    private var screenPreviewImage: ImageView? = null
    private var screenStatusText: TextView? = null
    private var screenOcrButton: Button? = null
    private var screenOcrResult: TextView? = null
    private var screenPreviewBitmap: Bitmap? = null
    private var screenPreviewTimestampMs = 0L
    private val screenHandler = Handler(Looper.getMainLooper())
    private val screenPreviewTicker = object : Runnable {
        override fun run() {
            if (page != "screen" || isFinishing || isDestroyed) return
            updateScreenSessionPreview()
            screenHandler.postDelayed(this, 1_000L)
        }
    }
    private val screenCaptureRequestCode = 4102
    private val feedbackShareRequestCode = 7102
    // Rebuild the visible hierarchy when the user changes light/dark mode or skin.
    // Updating palette fields alone leaves already-created native views with stale colors.
    private var renderedAppearanceKey: String? = null
    private var lastDiagnosticPage: String? = null

    private fun appearanceKey(): String {
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        val palette = FaarAppearance.resolve(this)
        return listOf(
            prefs.getString("appearance", "system"),
            prefs.getString("ui_style", "swiss"),
            resources.configuration.uiMode,
            palette.background, palette.surface, palette.accent, palette.text, palette.muted
        ).joinToString("|")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep first-run consent on the simplest window path; optional styling
        // must never prevent the app from opening.
        if (!legalAccepted()) {
            val legalActivityStarted = try {
                startActivity(Intent(this, FaarLegalActivity::class.java))
                true
            } catch (_: Throwable) {
                setContentView(TextView(this).apply {
                    text = "FAAR\n首次使用需要阅读并确认用户协议与隐私说明。"
                    textSize = 18f
                    setTextColor(android.graphics.Color.WHITE)
                    setBackgroundColor(android.graphics.Color.rgb(12, 16, 24))
                    setPadding(32, 48, 32, 48)
                })
                false
            }
            // Finish only after the consent Activity was actually launched.
            // Otherwise keep this readable fallback on screen instead of exiting.
            if (legalActivityStarted) finish()
            return
        }
        safeApplyAppearance()
        safeApplyImmersiveMode()
        page = savedInstanceState?.getString("control_center_page")
            ?: intent.getStringExtra("page") ?: "home"
        pendingScrollY = savedInstanceState?.getInt("control_center_scroll_y", 0) ?: 0
        feedbackSharePending = savedInstanceState?.getBoolean("feedback_share_pending", false) ?: false
        feedbackReturnPage = savedInstanceState?.getString("feedback_return_page") ?: "settings"
        try { render() } catch (_: Throwable) {
            setContentView(TextView(this).apply {
                text = "FAAR 启动遇到界面初始化问题。请重新打开应用或查看启动诊断。"
                textSize = 16f
                setTextColor(white)
                setBackgroundColor(bg)
                setPadding(32, 48, 32, 48)
            })
        }
    }

override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("control_center_page", page)
        outState.putInt("control_center_scroll_y", activeScrollView?.scrollY ?: pendingScrollY)
        outState.putBoolean("feedback_share_pending", feedbackSharePending)
        outState.putString("feedback_return_page", feedbackReturnPage)
        super.onSaveInstanceState(outState)
    }

    override fun onBackPressed() {
        when (page) {
            "screen" -> { page = "native"; render() }
            "permissions", "ai_permissions" -> { page = "settings"; render() }
            else -> super.onBackPressed()
        }
    }

    @Deprecated("Legacy result callback retained for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            screenCaptureRequestCode -> {
                var screenCaptureStarted = false
                if (resultCode == RESULT_OK && data != null) {
                    val serviceIntent = Intent(this, ProjectionService::class.java).apply {
                        putExtra(ProjectionService.EXTRA_RESULT_CODE, resultCode)
                        putExtra(ProjectionService.EXTRA_RESULT_DATA, data)
                    }
                    try {
                        startForegroundService(serviceIntent)
                        screenCaptureStarted = true
                        screenStatusText?.text = "Android 已授权，正在启动屏幕采集并等待首帧…"
                        screenHandler.postDelayed({ updateScreenSessionPreview() }, 500L)
                    } catch (error: Exception) {
                        val detail = error.message ?: error.javaClass.simpleName
                        screenStatusText?.text = "屏幕采集启动失败：$detail"
                        toast("屏幕采集启动失败：$detail")
                    }
                } else {
                    screenStatusText?.text = "未获得本次屏幕共享授权。你可以留在此页重新发起授权。"
                    toast("未授权屏幕采集；FAAR 未读取屏幕。")
                }
                if (screenCaptureStarted && !isFinishing && !isDestroyed && page == "screen") {
                    render()
                    startScreenPreviewPolling()
                } else if (page == "screen" && !isFinishing && !isDestroyed) {
                    startScreenPreviewPolling()
                }
            }
            feedbackShareRequestCode -> {
                feedbackSharePending = false
                page = feedbackReturnPage
                if (!isFinishing && !isDestroyed) render()
            }
        }
    }

    override fun onPause() {
        screenHandler.removeCallbacks(screenPreviewTicker)
        super.onPause()
    }

    override fun onDestroy() {
        screenHandler.removeCallbacks(screenPreviewTicker)
        screenPreviewBitmap?.let { bitmap -> runCatching { bitmap.recycle() } }
        screenPreviewBitmap = null
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        if (legalAccepted()) {
            safeApplyAppearance()
            safeApplyImmersiveMode()
        }
        if (feedbackSharePending) {
            feedbackSharePending = false
            page = feedbackReturnPage
            try { render() } catch (_: Throwable) { }
        }
        // External Settings / permission panels can return with a detached or stale
        // view hierarchy on some OEM builds. Recreate the current page on every resume;
        // render() preserves the active page and its scroll position.
        try { render() } catch (_: Throwable) { /* Keep the readable fallback and retry on the next resume. */ }
        // Adapter discovery may touch Android services and must never block the
        // Activity's main thread. Share the same guard as the manual refresh.
        val runtimeEnabled = getSharedPreferences("faar_settings", MODE_PRIVATE)
            .getBoolean("runtime_master_enabled", false)
        if (runtimeEnabled && ::content.isInitialized && legalAccepted()) {
            startRuntimeServicesIfNeeded()
        }
        if (page == "screen") startScreenPreviewPolling()
    }

    private fun startRuntimeServicesIfNeeded() {
        if (refreshInProgress || !legalAccepted()) return
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        if (!prefs.getBoolean("runtime_master_enabled", false)) return
        refreshInProgress = true
        try {
            Thread({
                try {
                    if (prefs.getBoolean("runtime_master_enabled", false)) {
                        try {
                            BridgeServer.start(applicationContext)
                        } catch (bridgeError: Exception) {
                            try {
                                AuditLog.record(applicationContext, "命令桥接", "运行时启动", "FAILED",
                                    (bridgeError.message ?: bridgeError.javaClass.simpleName).take(240))
                            } catch (_: Exception) { }
                        }
                    }
                    if (!prefs.getBoolean("runtime_master_enabled", false)) {
                        BridgeServer.stop()
                    } else {
                        NativeCapabilityRuntime.initialize(applicationContext)
                        if (prefs.getBoolean("runtime_master_enabled", false)) {
                            NativeCapabilityRuntime.refresh()
                        } else {
                            BridgeServer.stop()
                        }
                    }
                } catch (error: Exception) {
                    try {
                        AuditLog.record(applicationContext, "原生能力", "生命周期刷新", "FAILED",
                            (error.message ?: error.javaClass.simpleName).take(240))
                    } catch (_: Exception) { }
                } finally {
                    runOnUiThread {
                        refreshInProgress = false
                        if (!isFinishing && !isDestroyed) try { render() } catch (_: Throwable) { }
                    }
                }
            }, "FAAR-Capability-Refresh").start()
        } catch (error: Exception) {
            refreshInProgress = false
            try {
                AuditLog.record(applicationContext, "原生能力", "生命周期刷新线程", "FAILED",
                    (error.message ?: error.javaClass.simpleName).take(240))
            } catch (_: Exception) { }
        }
    }

    private fun legalAccepted(): Boolean =
        getSharedPreferences("faar_legal", MODE_PRIVATE).getString("accepted_version", "") == "4.3.0"

    private var cardRadiusScale = 1f

    private fun safeApplyAppearance() {
        try { applyAppearance() } catch (_: Throwable) {
            // Fall back to a plain high-contrast palette if style resolution fails.
            bg = Color.rgb(12, 16, 24)
            surface = Color.rgb(28, 34, 44)
            surfaceAlt = surface
            accent = Color.rgb(112, 177, 245)
            white = Color.WHITE
            muted = Color.rgb(190, 198, 210)
            green = Color.rgb(35, 170, 112)
            cardRadiusScale = 1f
            try { window.statusBarColor = bg; window.navigationBarColor = bg } catch (_: Throwable) { }
        }
    }

    private fun applyAppearance() {
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        appearance = prefs.getString("appearance", "system") ?: "system"
        val palette = FaarAppearance.resolve(this)
        bg = palette.background
        surface = palette.surface
        surfaceAlt = palette.surface
        accent = palette.accent
        white = palette.text
        muted = palette.muted
        green = palette.success
        cardRadiusScale = if (palette.radiusDp <= 0) 0f else palette.radiusDp / 14f
        FaarAppearance.applyWindow(this, palette)
    }

    private fun safeApplyImmersiveMode() {
        try { applyImmersiveMode() } catch (_: Throwable) {
            // Vendor/system window API failure: recover to ordinary system bars.
            try {
                if (Build.VERSION.SDK_INT >= 30) {
                    window.setDecorFitsSystemWindows(true)
                    window.insetsController?.show(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                } else {
                    @Suppress("DEPRECATION")
                    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
                }
                window.statusBarColor = bg
                window.navigationBarColor = bg
            } catch (_: Throwable) { }
        }
    }

    private fun applyImmersiveMode() = FaarAppearance.applyDisplayPreferences(this)

    private fun render() {
        if (lastDiagnosticPage != page) { lastDiagnosticPage = page; DeviceDiagnostics.record(this, "INFO", "控制中心页面", "进入页面：" + page) }
        val previousScrollY = if (activeScrollPage == page) activeScrollView?.scrollY ?: pendingScrollY else pendingScrollY
        val gutter = dp(FaarAppearance.horizontalGutterDp(this))
        val compactHeight = FaarAppearance.isCompactHeight(this)
        val maxContentWidth = FaarAppearance.contentMaxWidthDp(this)
        shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(gutter, dp(if (compactHeight) 8 else 16), gutter, dp(if (compactHeight) 4 else 8))
        }
        shell.setOnApplyWindowInsetsListener { view, insets ->
            val safe = if (Build.VERSION.SDK_INT >= 30) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                intArrayOf(bars.left, bars.top, bars.right, bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                intArrayOf(
                    maxOf(insets.systemWindowInsetLeft, if (Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetLeft ?: 0 else 0),
                    maxOf(insets.systemWindowInsetTop, if (Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetTop ?: 0 else 0),
                    maxOf(insets.systemWindowInsetRight, if (Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetRight ?: 0 else 0),
                    insets.systemWindowInsetBottom
                )
            }
            view.setPadding(
                maxOf(gutter, safe[0]),
                maxOf(dp(16), safe[1] + dp(8)),
                maxOf(gutter, safe[2]),
                maxOf(dp(8), safe[3])
            )
            insets
        }
        if (page != "screen") {
            screenHandler.removeCallbacks(screenPreviewTicker)
            screenPreviewImage = null
            screenStatusText = null
            screenOcrButton = null
            screenOcrResult = null
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(14))
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(label("FAAR", 23f, white, true))
        brand.addView(label("ANDROID DEVICE RUNTIME", 9f, muted, true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(label(when (page) { "native" -> "NATIVE"; "screen" -> "SCREEN SESSION"; "ai" -> "AI CONNECTION"; "chat" -> "AI CHAT"; "settings" -> "PREFERENCES"; "permissions" -> "PERMISSIONS"; "ai_permissions" -> "AI PERMISSIONS"; else -> "DEVICE READY" }, 9f, accent, true))
        shell.addView(header)

        val scroll = ScrollView(this).apply { clipToPadding = false; isFillViewport = true }
        activeScrollView = scroll
        activeScrollPage = page
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(if (compactHeight) 10 else 18))
        }
        val contentWidth = if (maxContentWidth == Int.MAX_VALUE) -1 else dp(maxContentWidth)
        scroll.addView(content, android.widget.FrameLayout.LayoutParams(contentWidth, -2).apply {
            if (contentWidth > 0) gravity = Gravity.CENTER_HORIZONTAL
        })
        shell.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(if (compactHeight) 3 else 7), dp(5), dp(if (compactHeight) 3 else 7))
            background = rounded(surfaceAlt, 18)
        }
        val tabs = listOf(
            Triple("home", "⌂", "大厅"),
            Triple("native", "◈", "原生"),
            Triple("ai", "✳", "接入"),
            Triple("chat", "☰", "聊天"),
            Triple("settings", "⚙", "设置")
        )
        var selectedNavGlyph: View? = null
        tabs.forEach { (key, glyph, title) ->
            val selected = page == key || (key == "native" && page == "screen") ||
                (key == "settings" && page in setOf("permissions", "ai_permissions", "about"))
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, dp(if (compactHeight) 3 else 5), 0, dp(if (compactHeight) 3 else 5))
                minimumHeight = dp(48)
                // Avoid five chunky button tiles: selection is communicated by type,
                // color and a quiet underline, like a compact native navigation rail.
                background = null
                isClickable = true
                isFocusable = true
                setOnClickListener { page = key; render() }
            }
            val glyphView = label(glyph, 19f, if (selected) accent else muted, true).apply { gravity = Gravity.CENTER }
            item.addView(glyphView)
            if (selected) selectedNavGlyph = glyphView
            item.addView(label(title, 10.5f, if (selected) white else muted, selected).apply { gravity = Gravity.CENTER })
            item.addView(View(this).apply {
                setBackgroundColor(if (selected) accent else Color.TRANSPARENT)
            }, LinearLayout.LayoutParams(dp(if (selected) 20 else 8), dp(2)).apply {
                topMargin = dp(4)
            })
            nav.addView(item, LinearLayout.LayoutParams(0, -2, 1f).apply {
                leftMargin = dp(3); rightMargin = dp(3)
            })
        }
        shell.addView(nav, LinearLayout.LayoutParams(-1, -2))
        setContentView(shell)
        renderedAppearanceKey = appearanceKey()
        scroll.post { scroll.scrollTo(0, previousScrollY); pendingScrollY = 0 }
        shell.requestApplyInsets()

        when (page) {
            "native" -> nativePanel()
            "screen" -> screenPanel()
            "ai" -> aiPanel()
            "chat" -> chatPanel()
            "settings" -> settingsPanel()
            "permissions" -> permissionsPanel()
            "ai_permissions" -> aiPermissionsPanel()
            "about" -> aboutPanel()
            else -> lobbyPanel()
        }
        FaarAppearance.animatePageEntrance(content)
        selectedNavGlyph?.let(FaarAppearance::animateNavigationSelection)
        FaarAppearance.applyRoundedClipping(shell)
        FaarAppearance.applyThemeInteractions(shell)
        // Each render (including async refresh renders) gets one bounded contrast
        // pass after its complete view hierarchy has been attached.
        // Capture this render's root and palette. A later render may replace the
        // Activity fields before this queued pass runs.
        val renderedShell = shell
        val renderedBackground = bg
        renderedShell.post {
            if (renderedShell.isAttachedToWindow) {
                runCatching { FaarAppearance.applyTextContrast(renderedShell, renderedBackground) }
            }
        }
    }

    private fun lobbyPanel() {
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        val enabled = prefs.getBoolean("runtime_master_enabled", false)
        section("设备运行", "FAAR 的能力总开关")
        val masterCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(12), dp(10))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surfaceAlt, 15, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
        }
        val powerIndicator = FrameLayout(this).apply {
            contentDescription = if (enabled) "FAAR 运行状态：已启动" else "FAAR 运行状态：已停止"
        }
        val powerHalo = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(if (enabled) Color.argb(38, Color.red(accent), Color.green(accent), Color.blue(accent)) else Color.TRANSPARENT)
                setStroke(dp(1), if (enabled) Color.argb(180, Color.red(accent), Color.green(accent), Color.blue(accent)) else muted)
            }
            alpha = if (enabled) 0.9f else 0.55f
        }
        val powerCore = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(if (enabled) accent else muted)
            }
        }
        powerIndicator.addView(powerHalo, FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER))
        powerIndicator.addView(powerCore, FrameLayout.LayoutParams(dp(9), dp(9), Gravity.CENTER))
        if (enabled && FaarAppearance.animationsEnabled()) {
            val pulse = ObjectAnimator.ofPropertyValuesHolder(
                powerHalo,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.48f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.48f),
                PropertyValuesHolder.ofFloat(View.ALPHA, 0.82f, 0.06f)
            ).apply {
                duration = 1150L
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
            }
            powerHalo.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(view: View) { pulse.start() }
                override fun onViewDetachedFromWindow(view: View) { pulse.cancel() }
            })
        }
        masterCard.addView(powerIndicator, LinearLayout.LayoutParams(dp(30), dp(30)).apply { rightMargin = dp(10) })
        val masterLabels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        masterLabels.addView(label("FAAR 运行总开关", 14f, white, true))
        masterLabels.addView(label(
            if (enabled) "已启用 · 本机服务可按授权运行" else "已关闭 · 自动化与本机服务暂停",
            11f, muted
        ))
        masterCard.addView(masterLabels, LinearLayout.LayoutParams(0, -2, 1f))
        val masterToggle = Switch(this).apply {
            text = "运行"
            contentDescription = "FAAR 运行总开关"
            textSize = 11f
            setTextColor(white)
            minHeight = dp(48)
            minimumWidth = dp(88)
            setPadding(dp(2), 0, dp(2), 0)
            isChecked = enabled
            styleSwitchControl(this)
            setOnCheckedChangeListener { _, checked ->
                synchronized(PairedAutomationPolicy) {
                    prefs.edit().putBoolean("runtime_master_enabled", checked).apply()
                    if (!checked) {
                        prefs.edit().putBoolean("allow_paired_automation", false)
                            .putBoolean("allow_paired_voice", false)
                            .putBoolean("allow_paired_ble_export", false)
                            .putBoolean("allow_ai_intents", false)
                            .putBoolean("allow_ai_device_data", false)
                            .putBoolean("allow_ai_native_read", false)
                            .putBoolean("allow_ai_screen_data", false)
                            .putBoolean("allow_ai_bluetooth_data", false)
                            .putBoolean("allow_ai_voice_output", false)
                            .putBoolean("high_privilege_mode", false).apply()
                        VoiceOutputEngine.stop()
                    }
                }
                if (checked) {
                    startRuntimeServicesIfNeeded()
                } else {
                    stopService(Intent(this@FaarControlCenterActivity, ProjectionService::class.java))
                    BridgeServer.stop()
                    VoiceOutputEngine.stop()
                }
                toast(if (checked) "FAAR 已启用。各项权限仍由你单独控制。" else "FAAR 已关闭。")
                render()
            }
        }
        masterCard.addView(masterToggle)
        // The whole power tile is an intentional hit target; the native switch
        // remains independently operable and keeps its accessibility semantics.
        masterCard.isClickable = true
        masterCard.isFocusable = true
        masterCard.setOnClickListener { masterToggle.isChecked = !masterToggle.isChecked }
        content.addView(masterCard, itemParams().apply { bottomMargin = dp(12) })
        runtimeStatusPanel()
        if (!enabled) hint("总开关关闭时，FAAR 不会执行 Agent 自动化或语音操作。Android 系统权限不会因此被自动撤销。")
        aiChatLobbyPanel()
    }

    private fun aiChatLobbyPanel() {
        val providerPrefs = getSharedPreferences("faar_ai_provider_config", MODE_PRIVATE)
        val chatPrefs = getSharedPreferences("faar_ai_chat_preferences", MODE_PRIVATE)
        val choices = AiProviderCatalog.providers.flatMap { provider ->
            val base = providerPrefs.getString(provider.id + "_base", "").orEmpty()
            val key = AiProviderStore.get(this, provider.id)
            AiModelSelectionStore.read(providerPrefs.getString(provider.id + "_models", null),
                providerPrefs.getString(provider.id + "_model", ""))
                .filter { AiProviderPolicy.isChatReady(provider.id, base, it, key) }
                .map { AiModelChoice(provider.id, it) }
        }
        section("AI 聊天", "在大厅选择模型与思考强度，再直接发送消息。")
        val hasModel = choices.isNotEmpty()
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surface, 18, accent)
            clipChildren = true; clipToPadding = true
        }
        panel.addView(label(if (hasModel) "模型服务已就绪" else "尚未配置可用模型",
            12f, if (hasModel) green else accent, true))
        panel.addView(label(if (hasModel) "已接入 ${choices.size} 个可用模型；选择后只对当前聊天请求生效。"
            else "先在“接入”中配置服务商、模型 ID 和 API Key。", 11f, muted))
        val modelSelect = android.widget.Spinner(this).apply {
            if (Build.VERSION.SDK_INT >= 16) setPopupBackgroundDrawable(android.graphics.drawable.ColorDrawable(surface))
            adapter = android.widget.ArrayAdapter(this@FaarControlCenterActivity,
                android.R.layout.simple_spinner_item,
                if (hasModel) choices.map { "${AiProviderCatalog.names[it.providerId] ?: it.providerId} · ${it.modelId}" }
                else listOf("尚未配置模型")
            ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            isEnabled = hasModel
        }
        panel.addView(label("当前模型", 11f, muted, true).apply { setPadding(0, dp(8), 0, 0) })
        panel.addView(modelSelect, itemParams())
        val savedProvider = chatPrefs.getString("selected_provider_id", null)
        val savedModel = chatPrefs.getString("selected_model_id", null)
        val savedIndex = choices.indexOfFirst { it.providerId == savedProvider && it.modelId == savedModel }
        if (savedIndex >= 0) modelSelect.setSelection(savedIndex)
        choices.getOrNull(modelSelect.selectedItemPosition)?.let { selected ->
            chatPrefs.edit().putString("selected_provider_id", selected.providerId)
                .putString("selected_model_id", selected.modelId).apply()
        }
        val effortSelect = android.widget.Spinner(this).apply {
            if (Build.VERSION.SDK_INT >= 16) setPopupBackgroundDrawable(android.graphics.drawable.ColorDrawable(surface))
        }
        fun configureLobbyEffort(index: Int) {
            val choice = choices.getOrNull(index)
            val supported = choice != null && AiThinkingStrengthPolicy.supports(choice)
            val options = if (supported && choice != null) AiThinkingStrengthPolicy.effortLabels(choice) else listOf("当前模型不支持调节")
            effortSelect.adapter = android.widget.ArrayAdapter(this@FaarControlCenterActivity,
                android.R.layout.simple_spinner_item, options
            ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            effortSelect.isEnabled = supported
            effortSelect.alpha = if (supported) 1f else 0.62f
            if (choice != null) {
                val effortKey = "effort_${choice.providerId}_${choice.modelId}"
                val saved = if (chatPrefs.getBoolean("effort_explicit_$effortKey", false)) {
                    chatPrefs.getString(effortKey, AiThinkingStrengthPolicy.defaultEffort(choice))
                } else {
                    AiThinkingStrengthPolicy.defaultEffort(choice)
                }
                effortSelect.setSelection(AiThinkingStrengthPolicy.effortPosition(choice, saved ?: AiThinkingStrengthPolicy.defaultEffort(choice)))
                effortSelect.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                    override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
                    override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                        chatPrefs.edit().putString(effortKey,
                            AiThinkingStrengthPolicy.effortAt(choice, position))
                            .putBoolean("effort_explicit_$effortKey", true).apply()
                    }
                }
            } else effortSelect.onItemSelectedListener = null
        }
        panel.addView(label("思考强度", 11f, muted, true).apply { setPadding(0, dp(4), 0, 0) })
        panel.addView(effortSelect, itemParams())
        modelSelect.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val choice = choices.getOrNull(position) ?: return
                chatPrefs.edit().putString("selected_provider_id", choice.providerId)
                    .putString("selected_model_id", choice.modelId).apply()
                configureLobbyEffort(position)
            }
        }
        configureLobbyEffort(modelSelect.selectedItemPosition)
        // The Hall has its own quick-chat composer; expose the same persisted
        // web-search preference here instead of hiding it only in AiChatActivity.
        val webSearchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(56)
            setPadding(dp(2), dp(3), dp(2), dp(3))
        }
        webSearchRow.addView(label("联网搜索", 14f, white, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        val webSearchToggle = Switch(this).apply {
            text = ""
            textSize = 14f
            setTextColor(white)
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.VISIBLE
            isEnabled = true
            alpha = 1f
            minimumWidth = dp(58)
            minimumHeight = dp(48)
            setPadding(dp(4), dp(4), dp(4), dp(4))
            val switchStates = arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf()
            )
            val accentTrack = Color.argb(220, Color.red(accent), Color.green(accent), Color.blue(accent))
            val idleTrack = Color.argb(220, Color.red(muted), Color.green(muted), Color.blue(muted))
            thumbTintList = android.content.res.ColorStateList(switchStates, intArrayOf(accent, white))
            trackTintList = android.content.res.ColorStateList(switchStates, intArrayOf(accentTrack, idleTrack))
            isChecked = chatPrefs.getBoolean("web_search_enabled", false)
            contentDescription = "联网搜索开关"
            setOnCheckedChangeListener { _, enabled ->
                chatPrefs.edit().putBoolean("web_search_enabled", enabled).commit()
            }
        }
        webSearchRow.addView(webSearchToggle, LinearLayout.LayoutParams(dp(80), dp(52)))
        panel.addView(webSearchRow, itemParams().apply { topMargin = dp(5) })
        panel.addView(label("仅在需要最新信息或外部核验时使用；搜索词会发送给外部搜索服务。", 10f, muted))
        val draft = EditText(this).apply {
            hint = "输入消息…"; textSize = 14f; minLines = 2; maxLines = 4
            setTextColor(white); setHintTextColor(muted); setPadding(dp(11), dp(9), dp(11), dp(9))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surface, 12, accent)
        }
        panel.addView(draft, itemParams().apply { topMargin = dp(7) })
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val sendDraft = Button(this).apply {
            text = "发送"; isAllCaps = false; minHeight = dp(46); isEnabled = hasModel
            setTextColor(FaarAppearance.contentColorFor(accent)); background = rounded(accent, 12)
            setOnClickListener {
                val message = draft.text.toString().trim()
                val choice = choices.getOrNull(modelSelect.selectedItemPosition)
                if (message.isBlank()) toast("先输入一条消息。")
                else if (choice == null) { page = "ai"; render() }
                else {
                    val strength = if (effortSelect.isEnabled) {
                        choices.getOrNull(modelSelect.selectedItemPosition)?.let {
                            AiThinkingStrengthPolicy.effortAt(it, effortSelect.selectedItemPosition)
                        } ?: "standard"
                    } else "standard"
                    try {
                        startActivity(Intent(this@FaarControlCenterActivity, AiChatActivity::class.java)
                            .putExtra("draft_prompt", message).putExtra("auto_send", true)
                            .putExtra("preferred_provider_id", choice.providerId)
                            .putExtra("preferred_model_id", choice.modelId)
                            .putExtra("preferred_effort", strength))
                    } catch (error: Exception) { toast("无法打开聊天页面：${error.message ?: error.javaClass.simpleName}") }
                }
            }
        }
        FaarAppearance.applyInteractiveFeedback(sendDraft, 12, accent)
        actions.addView(sendDraft, LinearLayout.LayoutParams(0, dp(46), 1f))
        val manage = Button(this).apply {
            text = if (hasModel) "管理模型" else "配置模型"; isAllCaps = false; minHeight = dp(46)
            setTextColor(FaarAppearance.contentColorFor(surface))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surface, 12, accent)
            setOnClickListener { page = "ai"; render() }
            FaarAppearance.applyInteractiveFeedback(this, 12, accent)
        }
        actions.addView(manage, LinearLayout.LayoutParams(0, dp(46), 1f).apply { leftMargin = dp(7) })
        panel.addView(actions, itemParams().apply { topMargin = dp(8) })
        panel.addView(label("思考强度只对支持该参数的模型开放；不支持的模型保持服务商默认行为。消息、屏幕和设备数据不会自动附加。",
            10f, muted).apply { setPadding(0, dp(7), 0, 0) })
        content.addView(panel, itemParams())
    }

    private fun screenPanel() {
        section("屏幕识别", "通过 Android 单次授权读取当前屏幕；画面与文字仅在本机处理。")
        val runtimeEnabled = getSharedPreferences("faar_settings", MODE_PRIVATE)
            .getBoolean("runtime_master_enabled", false)
        val status = label("", 12f, muted)
        screenStatusText = status
        content.addView(status, itemParams())
        content.addView(label("实时画面预览", 18f, white, true), itemParams())
        val preview = ImageView(this).apply {
            setBackgroundColor(Color.BLACK)
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
            maxHeight = dp(360)
            screenPreviewBitmap?.let { setImageBitmap(it) }
        }
        screenPreviewImage = preview
        content.addView(preview, LinearLayout.LayoutParams(-1, dp(260)).apply {
            topMargin = dp(5)
        })
        button("授权并启动屏幕采集", accent, runtimeEnabled && !ProjectionService.isRunning) {
            requestControlCenterScreenCapture()
        }
        if (!runtimeEnabled) {
            hint("屏幕会话入口已打开，但运行总开关当前关闭。请先前往大厅手动开启总开关，再返回本页发起 Android 单次授权。")
            button("前往大厅开启运行总开关", surface) {
                page = "home"
                render()
            }
        }
        button("停止屏幕采集", surface, ProjectionService.isRunning) {
            stopService(Intent(this, ProjectionService::class.java))
            screenPreviewBitmap?.let { runCatching { it.recycle() } }
            screenPreviewBitmap = null
            screenPreviewTimestampMs = 0L
            render()
        }
        val recognize = Button(this).apply {
            text = "本机识别屏幕文字"
            isAllCaps = false
            isEnabled = runtimeEnabled && ProjectionService.isRunning && ProjectionService.hasFreshFrame()
            minHeight = dp(48)
            setTextColor(FaarAppearance.contentColorFor(accent))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, accent, 14, accent)
            setOnClickListener { runScreenOcr() }
            FaarAppearance.applyInteractiveFeedback(this, 14, accent)
        }
        screenOcrButton = recognize
        content.addView(recognize, itemParams())
        val result = label("尚未执行识别。", 12f, muted)
        screenOcrResult = result
        content.addView(result, itemParams())
        hint("使用条件：先开启大厅运行总开关；点击授权按钮并在 Android 系统弹窗中允许屏幕共享；等待实时预览出现后，识别按钮才可用。每次新建采集会话都需重新授权。无障碍服务不是文字识别的前置条件；若无障碍未连接，密码框和可编辑区域的敏感内容排除能力会受限。")
        updateScreenSessionPreview()
        startScreenPreviewPolling()
    }

    private fun requestControlCenterScreenCapture() {
        if (!getSharedPreferences("faar_settings", MODE_PRIVATE).getBoolean("runtime_master_enabled", false)) {
            toast("请先回到大厅开启 FAAR 运行总开关。")
            updateScreenSessionPreview()
            return
        }
        if (ProjectionService.isRunning) {
            updateScreenSessionPreview()
            return
        }
        try {
            val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val request = if (Build.VERSION.SDK_INT >= 34) {
                manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
            } else {
                manager.createScreenCaptureIntent()
            }
            startActivityForResult(request, screenCaptureRequestCode)
        } catch (error: Exception) {
            val detail = error.message ?: error.javaClass.simpleName
            screenStatusText?.text = "无法打开 Android 屏幕授权：$detail"
            toast("无法发起屏幕授权：$detail")
        }
    }

    private fun runScreenOcr() {
        if (!ProjectionService.isRunning || !ProjectionService.hasFreshFrame()) {
            updateScreenSessionPreview()
            toast("实时画面尚未就绪；请等待预览出现后再识别。")
            return
        }
        val dialog = android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this))
            .setTitle("识别当前屏幕文字")
            .setMessage("FAAR 将仅在本机处理最近一帧授权画面。识别出的文字会显示在本页面，不会发送截图。屏幕文字可能包含私人信息。是否仅本次允许？")
            .setNegativeButton("取消", null)
            .setPositiveButton("仅本次允许") { _, _ ->
                screenOcrResult?.text = "正在本机识别屏幕文字…"
                screenOcrButton?.isEnabled = false
                Thread({
                    val result = runCatching { ScreenTextRecognition.recognizeLatest() }
                        .getOrElse { error ->
                            org.json.JSONObject().put("available", false)
                                .put("reason", "SCREEN_OCR_FAILED")
                                .put("detail", error.message ?: error.javaClass.simpleName)
                        }
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) {
                            val available = result.optBoolean("available")
                            screenOcrResult?.text = if (available) {
                                "屏幕文字识别成功（本机处理）\n" + result.optString("text", "")
                            } else {
                                "屏幕识别失败：${result.optString("reason", "SCREEN_OCR_FAILED")}\n" +
                                    result.optString("detail", "请查看屏幕采集状态后重试。")
                            }
                            screenOcrButton?.isEnabled = ProjectionService.hasFreshFrame()
                        }
                    }
                }, "FAAR-Control-Center-Screen-OCR").start()
            }
            .create()
        FaarAppearance.showReadableDialog(dialog)
        dialog.window?.setLayout(FaarAppearance.dialogWidthPx(this, 0.92f), -2)
    }

    private fun updateScreenSessionPreview() {
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        val runtimeEnabled = prefs.getBoolean("runtime_master_enabled", false)
        val snapshot = ProjectionService.latestFrameSnapshot()
        if (snapshot != null && snapshot.timestampMs != screenPreviewTimestampMs) {
            val decoded = BitmapFactory.decodeByteArray(snapshot.jpeg, 0, snapshot.jpeg.size)
            if (decoded != null) {
                val previous = screenPreviewBitmap
                screenPreviewBitmap = decoded
                screenPreviewTimestampMs = snapshot.timestampMs
                screenPreviewImage?.setImageBitmap(decoded)
                if (previous != null && previous !== decoded) runCatching { previous.recycle() }
            }
        }
        if (!ProjectionService.isRunning && snapshot == null && screenPreviewBitmap != null) {
            screenPreviewImage?.setImageDrawable(null)
            screenPreviewBitmap?.let { runCatching { it.recycle() } }
            screenPreviewBitmap = null
            screenPreviewTimestampMs = 0L
        }
        val savedError = prefs.getString("projection_last_error", null)
        val savedStop = prefs.getString("projection_last_stop_reason", null)
        val detail = ProjectionService.lastStartupError
            ?: ProjectionService.frameSnapshotError
            ?: ProjectionService.videoStreamError
            ?: ProjectionService.lastStopReason
            ?: savedError
            ?: savedStop
        screenStatusText?.text = when {
            !runtimeEnabled -> "运行总开关已关闭。请先回到大厅开启总开关，再发起屏幕授权。"
            ProjectionService.isRunning && ProjectionService.hasFreshFrame() && ProjectionService.videoStreamAvailable ->
                "屏幕采集与实时画面已就绪；本机文字识别可用，H.264 视频流也已启动。"
            ProjectionService.isRunning && ProjectionService.hasFreshFrame() ->
                "本机屏幕识别画面已就绪；当前使用直接 JPEG 采集通道，连续 H.264 视频流未启用。原因：${ProjectionService.videoStreamError?.take(140).orEmpty()}"
            ProjectionService.isRunning ->
                "屏幕采集服务已启动，正在等待首帧。 ${detail?.take(180).orEmpty()}"
            !detail.isNullOrBlank() ->
                "屏幕采集未能启动或已结束：$detail"
            else -> "尚未启动。请点击“授权并启动屏幕采集”，并在 Android 系统弹窗中明确允许。"
        }
        screenOcrButton?.isEnabled = runtimeEnabled && ProjectionService.isRunning && ProjectionService.hasFreshFrame()
    }

    private fun startScreenPreviewPolling() {
        screenHandler.removeCallbacks(screenPreviewTicker)
        if (page == "screen" && !isFinishing && !isDestroyed) {
            screenHandler.post(screenPreviewTicker)
        }
    }

    private fun nativePanel() {
        val runtimeEnabled = getSharedPreferences("faar_settings", MODE_PRIVATE)
            .getBoolean("runtime_master_enabled", false)

        if (!runtimeEnabled) {
            hint("运行总开关尚未开启，设备数据读取与原生能力暂停；Android 已授予的系统权限仍会保留。")
            return
        }

        subsection("原生数据状态")
        if (!NativeCapabilityRuntime.isInitialized()) {
            nativeInitializationError?.let { detail ->
                hint("设备数据暂不可用：$detail")
                button("重新读取设备状态", accent) {
                    nativeInitializationError = null
                    render()
                }
                subsection("可配置项状态")
                val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
                nativeConfigurationStatus(prefs, null)
                subsection("AI 权限状态")
                nativeAiPermissionStatus(prefs)
                return
            }
            if (!refreshInProgress) {
                refreshInProgress = true
                try {
                    Thread({
                        try {
                            val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
                            if (prefs.getBoolean("runtime_master_enabled", false)) {
                                NativeCapabilityRuntime.initialize(applicationContext)
                                if (prefs.getBoolean("runtime_master_enabled", false)) {
                                    NativeCapabilityRuntime.refresh()
                                }
                            }
                            nativeInitializationError = null
                        } catch (error: Exception) {
                            nativeInitializationError = (error.message ?: error.javaClass.simpleName).take(160)
                            try {
                                AuditLog.record(
                                    applicationContext, "原生数据", "初始化失败", "FAILED",
                                    nativeInitializationError.orEmpty()
                                )
                            } catch (_: Exception) { }
                        } finally {
                            runOnUiThread {
                                refreshInProgress = false
                                if (!isFinishing && !isDestroyed) render()
                            }
                        }
                    }, "FAAR-Native-Data-Init").start()
                } catch (error: Exception) {
                    refreshInProgress = false
                    nativeInitializationError = (error.message ?: error.javaClass.simpleName).take(160)
                    render()
                }
            }
            subsection("可配置项状态")
            val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
            nativeConfigurationStatus(prefs, null)
            subsection("AI 权限状态")
            nativeAiPermissionStatus(prefs)
            return
        }

        val bus = NativeCapabilityRuntime.bus()
        val refreshStatus = NativeCapabilityRuntime.refreshStatus()
        val refreshAction = Button(this).apply {
            text = if (refreshInProgress) "正在检测…" else "重新检测设备状态"
            isAllCaps = false
            isEnabled = !refreshInProgress
            setOnClickListener {
                if (refreshInProgress) return@setOnClickListener
                refreshInProgress = true
                isEnabled = false
                text = "正在检测…"
                try {
                    Thread({
                        try {
                            NativeCapabilityRuntime.refresh()
                        } finally {
                            runOnUiThread {
                                refreshInProgress = false
                                if (!isFinishing && !isDestroyed) render()
                            }
                        }
                    }, "FAAR-Native-Data-Refresh").start()
                } catch (error: Exception) {
                    refreshInProgress = false
                    toast("刷新未能启动：${error.message ?: error.javaClass.simpleName}")
                    render()
                }
            }
        }
        content.addView(refreshAction, itemParams())

        val state = bus.snapshot().firstOrNull {
            it.capability.id == AndroidDeviceAdapter.DEVICE_STATE
        }
        val snapshot = if (state != null) runCatching {
            bus.invoke(CapabilityInvocation(AndroidDeviceAdapter.DEVICE_STATE, "snapshot"))
        }.getOrNull() else null
        val ok = snapshot?.status == ExecutionStatus.COMPLETED
        val values = if (ok) snapshot?.output.orEmpty() else emptyMap()

        dataRow(
            "设备状态",
            if (ok) "读取成功" else "暂不可用",
            ok,
            refreshStatus.lastError?.takeIf { it.isNotBlank() }
                ?: snapshot?.summary
                ?: "暂时没有可用的设备状态，请重新检测。"
        )
        val battery = values["batteryPercent"]?.toIntOrNull()
            ?.takeIf { it in 0..100 }?.let { "$it%" } ?: "暂不可读取"
        dataRow("电池电量", battery, battery != "暂不可读取", "Android 电池状态")
        val charge = when (values["batteryStatus"]) {
            "charging" -> "正在充电"
            "discharging" -> "放电中"
            "not_charging" -> "未充电"
            "full" -> "已充满"
            else -> "暂不可读取"
        }
        dataRow("充电状态", charge, charge != "暂不可读取", "当前电池充电状态")
        val thermalValue = values["thermalStatus"]
        val thermalLabel = thermal(thermalValue)
        dataRow(
            "温度状态", thermalLabel,
            thermalValue != null && thermalValue != "unknown" && thermalValue != "unsupported",
            "Android 热状态接口"
        )
        val memory = values["memoryAvailableBytes"]?.toLongOrNull()
            ?.takeIf { it >= 0L }?.let { "%.1f GB".format(it / 1073741824.0) }
            ?: "暂不可读取"
        dataRow("可用内存", memory, memory != "暂不可读取", "设备当前可用物理内存")
        val storage = values["storageAvailableBytes"]?.toLongOrNull()
            ?.takeIf { it >= 0L }?.let { "%.1f GB".format(it / 1073741824.0) }
            ?: "暂不可读取"
        dataRow("应用私有存储可用", storage, storage != "暂不可读取",
            "FAAR 应用私有目录所在分区，不代表整台手机剩余空间")
        val display = rotation(values["displayRotation"])
        dataRow(
            "屏幕方向", display,
            values["displayRotation"]?.toIntOrNull() in 0..3,
            "当前 Android 显示方向"
        )

        subsection("可配置项状态")
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        nativeConfigurationStatus(prefs, bus.snapshot())
        subsection("AI 权限状态")
        nativeAiPermissionStatus(prefs)
    }

    private fun nativeConfigurationStatus(
        prefs: android.content.SharedPreferences,
        states: List<CapabilityRuntimeState>?
    ) {
        val accessibilityEnabled = FaarAccessibilityService.isEnabledInSystemSettings(this)
        val accessibilityConnected = FaarAccessibilityService.isConnected()
        val accessibilityCanRead = FaarAccessibilityService.canRetrieveWindowContent()
        val accessibilityCanGesture = FaarAccessibilityService.canPerformGestures()
        val accessibilityValue = when {
            !accessibilityConnected && accessibilityEnabled -> "系统已启用，等待连接"
            !accessibilityConnected -> "未启用"
            accessibilityCanRead && accessibilityCanGesture -> "已连接 · 读取与手势可用"
            accessibilityCanRead -> "已连接 · 窗口读取可用，手势不可用"
            accessibilityCanGesture -> "已连接 · 手势可用，窗口读取不可用"
            else -> "已连接，但读取与手势能力不可用"
        }
        val accessibilityReady = accessibilityConnected && accessibilityCanRead && accessibilityCanGesture
        addPanelDataRow(
            content, "无障碍服务", accessibilityValue,
            when {
                !accessibilityConnected -> "用于读取可访问界面结构和执行经授权的触控操作；请在 Android 设置中启用并等待服务连接。"
                !accessibilityCanRead && !accessibilityCanGesture -> "服务已连接，但系统未提供窗口读取和手势能力；请检查无障碍服务配置。"
                !accessibilityCanRead -> "服务已连接，但窗口内容读取能力不可用；界面树读取和 OCR 敏感区域排除可能受影响。"
                !accessibilityCanGesture -> "服务已连接，但系统未提供手势能力；点击和滑动操作不可用。"
                else -> "窗口内容读取与手势能力均已连接；实际操作仍受运行总开关和单项授权约束。"
            },
            accessibilityReady,
            { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        )

        val screenReady = ProjectionService.isRunning && ProjectionService.hasFreshFrame()
        val screenValue = when {
            screenReady -> "采集与画面帧可用"
            ProjectionService.isRunning -> "采集运行中，等待画面帧"
            else -> "未启动"
        }
        addPanelDataRow(
            content, "屏幕采集与识别", screenValue,
            ProjectionService.frameSnapshotError?.let { "画面帧异常：$it" }
                ?: "需要 Android 单次屏幕授权；画面识别仅在本机执行并逐次确认。",
            screenReady,
            { openScreenCaptureSetup() }
        )

        if (states == null) {
            val bluetoothSupported = packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_BLUETOOTH_LE)
            val bluetoothPermissions = if (Build.VERSION.SDK_INT >= 31) {
                listOf(android.Manifest.permission.BLUETOOTH_SCAN, android.Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                listOf(android.Manifest.permission.ACCESS_FINE_LOCATION)
            }
            val bluetoothGranted = bluetoothPermissions.all {
                checkSelfPermission(it) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }
            val bluetoothEnabled = runCatching {
                (getSystemService(Context.BLUETOOTH_SERVICE) as? android.bluetooth.BluetoothManager)?.adapter?.isEnabled == true
            }.getOrDefault(false)
            val bluetoothValue = when {
                !bluetoothSupported -> "设备不支持"
                !bluetoothGranted -> "需要附近设备权限"
                !bluetoothEnabled -> "系统蓝牙未开启"
                else -> "可用"
            }
            addPanelDataRow(
                content, "蓝牙 BLE 设备与 GATT 数据", bluetoothValue,
                if (!bluetoothSupported) "当前设备没有 BLE 硬件能力。"
                else if (!bluetoothGranted) "需要授予附近设备扫描/连接权限；Android 11 及以下使用定位权限。"
                else "请开启系统蓝牙；扫描、连接和 GATT 采样均由用户主动发起。",
                bluetoothSupported && bluetoothGranted && bluetoothEnabled,
                if (bluetoothSupported) ({ startActivity(Intent(this, BleExplorerActivity::class.java)) }) else null
            )

            addPanelDataRow(
                content, "Android 原生语音引擎",
                if (VoiceOutputEngine.isReady()) "引擎就绪" else "待初始化",
                VoiceOutputEngine.error() ?: "通过 Android TextToSpeech 提供本机语音；播放仍受 AI 权限和确认流程约束。",
                VoiceOutputEngine.isReady(), { page = "ai_permissions"; render() }
            )
            return
        }

        val configurableStates = states.filter { state ->
            val capability = state.capability
            (capability.permissionRequirements.isNotEmpty() || capability.access != CapabilityAccess.READ) &&
                capability.category !in setOf(CapabilityCategory.ACCESSIBILITY, CapabilityCategory.SCREEN_CAPTURE) &&
                capability.permissionRequirements.none { it.kind == PermissionKind.OPTIONAL_PRIVILEGED }
        }
        if (configurableStates.isEmpty()) {
            hint("当前没有需要额外配置的原生能力。")
        }
        configurableStates.forEach { state ->
            val capability = state.capability
            val permissionSummary = capability.permissionRequirements.joinToString("；") { requirement ->
                "${requirement.userFacingName}：${if (requirement.granted) "已授权" else when (requirement.state) {
                    PermissionState.NOT_GRANTED -> "未授权"
                    PermissionState.REVOKED -> "已撤销"
                    PermissionState.EXPIRED -> "已过期"
                    PermissionState.UNKNOWN -> "待检测"
                    PermissionState.GRANTED -> "已授权"
                }}"
            }
            val detail = listOfNotNull(
                capability.description.takeIf { it.isNotBlank() },
                permissionSummary.takeIf { it.isNotBlank() },
                capability.availabilityReason?.takeIf { it.isNotBlank() }
            ).joinToString(" · ")
            val value = when (capability.availability) {
                CapabilityAvailability.AVAILABLE -> "可用"
                CapabilityAvailability.NEEDS_PERMISSION -> "需要授权"
                CapabilityAvailability.UNAVAILABLE -> "不可用"
                CapabilityAvailability.NOT_CONNECTED -> "未连接"
                CapabilityAvailability.UNKNOWN -> "待检测"
            }
            val action: (() -> Unit)? = when {
                capability.permissionRequirements.any { it.kind == PermissionKind.ACCESSIBILITY_SERVICE } ->
                    ({ startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
                capability.permissionRequirements.any { it.kind == PermissionKind.SESSION_CONSENT } ->
                    ({ openScreenCaptureSetup() })
                capability.permissionRequirements.any { it.kind == PermissionKind.OPTIONAL_PRIVILEGED } ->
                    ({ page = "ai_permissions"; render() })
                capability.permissionRequirements.isNotEmpty() ->
                    ({ openAppSettings() })
                else -> null
            }
            addPanelDataRow(
                content, capability.title, value, detail.ifBlank { "当前能力没有额外配置项。" },
                capability.availability == CapabilityAvailability.AVAILABLE,
                action
            )
        }

        addPanelDataRow(
            content, "Android 原生语音引擎",
            if (VoiceOutputEngine.isReady()) "引擎就绪" else "待初始化",
            VoiceOutputEngine.error() ?: "通过 Android TextToSpeech 提供本机语音；已授权的 AI 语音可直接播放。",
            VoiceOutputEngine.isReady(), { page = "ai_permissions"; render() }
        )
    }

    private fun nativeAiPermissionStatus(prefs: android.content.SharedPreferences) {
        val masterEnabled = prefs.getBoolean("runtime_master_enabled", false)
        val highPrivilege = prefs.getBoolean("high_privilege_mode", false)
        fun gateValue(key: String): String = when {
            !masterEnabled -> "总开关关闭"
            !highPrivilege -> "需要解锁高权限模式"
            prefs.getBoolean(key, false) -> "已允许"
            else -> "未授权"
        }
        fun gateDetail(title: String) =
            "$title；需要运行总开关、高权限模式和对应单项授权同时满足。已授权能力直接执行，不再逐次弹窗；Android 系统权限仍由系统控制。"
        addPanelDataRow(content, "AI 高权限模式", if (highPrivilege) "已解锁" else "已锁定",
            "解锁本身不会自动授予任何操作；各项 AI 权限仍需单独授权。",
            highPrivilege, { page = "ai_permissions"; render() })
        addPanelDataRow(content, "本机 AI 启动应用与打开系统设置", gateValue("allow_ai_intents"),
            gateDetail("仅允许调用受支持的应用与系统设置入口；授权后不再逐次确认。"),
            masterEnabled && highPrivilege && prefs.getBoolean("allow_ai_intents", false),
            { page = "ai_permissions"; render() })
        addPanelDataRow(content, "配对 Agent 点击与滑动", gateValue("allow_paired_automation"),
            gateDetail("持续授权，仅对可信配对客户端开启；进入敏感页面前应撤销。"),
            masterEnabled && highPrivilege && prefs.getBoolean("allow_paired_automation", false),
            { page = "ai_permissions"; render() })
        addPanelDataRow(content, "配对 Agent 语音输出", gateValue("allow_paired_voice"),
            gateDetail("仅控制配对客户端的语音输出；本机 AI 语音仍按次确认。"),
            masterEnabled && highPrivilege && prefs.getBoolean("allow_paired_voice", false),
            { page = "ai_permissions"; render() })
        addPanelDataRow(content, "配对 AI 客户端读取 BLE 观察数据", gateValue("allow_paired_ble_export"),
            gateDetail("只提供已采集的 GATT 信息与有限样本，不允许客户端自行扫描、连接或写入。"),
            masterEnabled && highPrivilege && prefs.getBoolean("allow_paired_ble_export", false),
            { page = "ai_permissions"; render() })
        statusRow("设备、屏幕与 BLE 数据读取", true,
            "本机 AI 读取和外发数据按次确认；屏幕采集另需 Android 单次授权。", "按次确认")
    }

    private fun aiPanel() {
        section("AI 接入", "仅管理模型服务连接：服务商、API 地址、模型 ID 与密钥。")
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surfaceAlt, 16, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
        }
        panel.addView(label("AI 接入状态", 15f, white, true))
        panel.addView(label(configuredModelSummary(), 12f, muted))
        val manage = Button(this).apply {
            text = if (configuredModelLabel() != null) "管理模型连接" else "添加模型服务"
            isAllCaps = false
            setTextColor(FaarAppearance.contentColorFor(accent))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, accent, 13, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            setOnClickListener {
                startActivity(Intent(this@FaarControlCenterActivity, MainActivity::class.java)
                    .putExtra("open_ai_center", true))
            }
        }
        panel.addView(manage, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(9) })
        content.addView(panel, itemParams())
        val connectors = McpConnectorStore.all(this)
        val enabledConnectors = connectors.count { it.enabled }
        card(
            "MCP 外部工具连接器",
            if (connectors.isEmpty()) "尚未添加连接器。为 AI 接入远程 HTTPS 或本机 MCP 服务。"
            else "$enabledConnectors 个已启用 / ${connectors.size} 个已配置。管理工具连接与可用状态。"
        ) {
            startActivity(Intent(this, McpConnectorManagerActivity::class.java))
        }
        hint("此页面只负责 AI 模型与外部工具连接。聊天记录、屏幕采集、设备权限和自动化授权均在各自工作区管理。")
    }
 
    private fun chatPanel() {
        section("AI 聊天", "与已配置的模型进行对话。聊天记录仅在聊天页面显示，不会混入 AI 接入设置。")
        card(if (hasAi()) "打开 AI 聊天" else "先配置模型服务", if (hasAi()) "进入独立聊天界面；需要读取设备信息或调用工具时，会按具体权限与确认流程处理。" else "尚未配置可用模型，请先前往「接入」页面添加模型服务。") {
            if (hasAi()) startActivity(Intent(this, AiChatActivity::class.java))
            else { page = "ai"; render() }
        }
    }

    private fun settingsPanel() {
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        section("设置", "显示、权限与应用资料。")
        section("显示与体验", "常用显示开关放在设置页前部，避免滚动后难以找到。")
        subsection("全屏显示")
        val immersive = prefs.getBoolean("immersive_console", true)
        val immersiveRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(80)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surface, 14, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
        }
        val immersiveLabels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        immersiveLabels.addView(label("沉浸式全屏", 13f, white, true))
        immersiveLabels.addView(label("隐藏状态栏与导航栏；从屏幕边缘滑动可临时呼出", 10f, muted))
        immersiveRow.addView(immersiveLabels, LinearLayout.LayoutParams(0, -2, 1f))
        val immersiveButton = TextView(this).apply {
            minimumWidth = dp(92)
            minimumHeight = dp(42)
            gravity = Gravity.CENTER
            textSize = 12f
            typeface = FaarAppearance.typefaceFor(this@FaarControlCenterActivity, true)
            contentDescription = "沉浸式全屏开关"
            isClickable = true
            isFocusable = true
            elevation = 0f
            setPadding(dp(12), dp(9), dp(12), dp(9))
            fun updateState(enabled: Boolean) {
                text = if (enabled) "开启" else "关闭"
                contentDescription = if (enabled) "沉浸式全屏，当前已开启，点击切换"
                    else "沉浸式全屏，当前已关闭，点击切换"
                setTextColor(if (enabled) FaarAppearance.contentColorFor(accent) else white)
                background = rounded(if (enabled) accent else surfaceAlt, 18)
            }
            updateState(immersive)
            setOnClickListener {
                val enabled = !prefs.getBoolean("immersive_console", true)
                prefs.edit().putBoolean("immersive_console", enabled).commit()
                updateState(enabled)
                applyImmersiveMode()
                toast(if (enabled) "已开启沉浸式全屏" else "已关闭沉浸式全屏")
            }
        }
        immersiveRow.addView(immersiveButton, LinearLayout.LayoutParams(dp(100), dp(48)))
        immersiveRow.isClickable = true
        immersiveRow.isFocusable = true
        immersiveRow.setOnClickListener { immersiveButton.performClick() }
        content.addView(immersiveRow, itemParams())
        subsection("明暗模式")
        appearanceOption("跟随系统", "system")
        appearanceOption("深色模式", "dark")
        appearanceOption("浅色模式", "light")
        subsection("界面风格")
        stylePickerRow()
        section("授权管理", "设备系统授权与 AI 操作授权分开管理。")
        card("设备授权", "查看无障碍、通知、蓝牙、后台运行和应用特殊访问状态。") {
            page = "permissions"; render()
        }
        card("AI 权限", "管理本机 AI 与配对 Agent 的操作权限、高权限模式和持续授权。") {
            page = "ai_permissions"; render()
        }
        section("其他", "法律信息、反馈与应用资料。")
        card("用户协议与隐私", "只读查看用户协议、隐私政策和免责声明") {
            launchActivitySafely("用户协议", Intent(this, FaarLegalActivity::class.java).putExtra("review_only", true))
        }
        card("反馈与问题报告", "描述问题并生成可分享的诊断摘要") {
            runCatching { feedbackDialog() }.onFailure {
                DeviceDiagnostics.record(this, "ERROR", "反馈页面", it.message ?: it.javaClass.simpleName)
                toast("无法打开反馈窗口：${it.message ?: it.javaClass.simpleName}")
            }
        }
        card("应用信息", "直接打开 Android 系统应用信息页，管理权限、通知与存储。") {
            openAppSettings()
        }
        card("应用检修", "全面检查 AI、思考参数、联网搜索、工具、屏幕、无障碍、蓝牙、语音、连接器与应用运行状态；支持日志和诊断报告导出。") {
            DeviceDiagnostics.record(this, "INFO", "设置", "打开应用检修中心")
            launchActivitySafely("应用检修", Intent(this, DeviceDiagnosticsActivity::class.java))
        }
    }

    private fun aboutPanel() {
        section("应用信息", "当前安装包与设备环境信息。")
        val info = runCatching { packageManager.getPackageInfo(packageName, 0) }.getOrNull()
        val version = info?.versionName ?: "未知"
        val versionCode = if (Build.VERSION.SDK_INT >= 28) info?.longVersionCode?.toString()
            else info?.versionCode?.toString()
        dataRow("应用名称", "Android AI Access", true, "Android 原生能力受控接入 AI。")
        dataRow("版本", version, true, "内部测试版本；不代表公开发行。")
        dataRow("版本代码", versionCode ?: "未知", versionCode != null, "Android versionCode。")
        dataRow("应用包名", packageName, true, "用于 Android 系统识别当前应用。")
        dataRow("Android 版本", "${Build.VERSION.RELEASE} / API ${Build.VERSION.SDK_INT}", true,
            "${Build.MANUFACTURER} ${Build.MODEL}")
        card("Android 应用设置", "查看系统分配的权限、通知和存储等应用设置。") { openAppSettings() }
        card("返回设置", "返回设置首页。") { page = "settings"; render() }
    }

    private fun stylePickerRow() {
        val current = FaarAppearance.selectedStyle(this)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = rounded(surface, 15)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val styles = FaarAppearance.styles
                val list = LinearLayout(this@FaarControlCenterActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12), dp(4), dp(12), dp(8))
                }
                val scroll = ScrollView(this@FaarControlCenterActivity).apply {
                    addView(list)
                    isFillViewport = false
                }
                val dialog = android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@FaarControlCenterActivity))
                    .setTitle("选择界面风格")
                    .setView(scroll)
                    .setNegativeButton("关闭", null)
                    .create()
                val previewDark = FaarAppearance.resolve(this@FaarControlCenterActivity).isDark
                styles.forEach { style ->
                    val previewSurface = FaarAppearance.surfaceFor(style, previewDark)
                    val previewAccent = FaarAppearance.accentFor(style, previewDark, previewSurface)
                    val item = LinearLayout(this@FaarControlCenterActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(dp(10), dp(9), dp(10), dp(9))
                        minimumHeight = dp(48)
                        isClickable = true
                        isFocusable = true
                        background = FaarAppearance.artSurface(
                            this@FaarControlCenterActivity, style, previewSurface, 12, previewAccent, previewDark
                        )
                        setOnClickListener {
                            getSharedPreferences("faar_settings", MODE_PRIVATE).edit()
                                .putString("ui_style", style.id).commit()
                            dialog.dismiss()
                            applyAppearance()
                            applyImmersiveMode()
                            render()
                            toast("已切换为：${FaarAppearance.styleLabel(style, previewDark)}")
                        }
                    }
                    val preview = TextView(this@FaarControlCenterActivity).apply {
                        text = "Aa"
                        textSize = 15f
                        typeface = FaarAppearance.typefaceFor(style, true)
                        gravity = Gravity.CENTER
                        background = FaarAppearance.artSurface(
                            this@FaarControlCenterActivity, style, previewAccent, 9, previewAccent, previewDark
                        )
                        setTextColor(FaarAppearance.readableTextColorForSurfaces(
                            FaarAppearance.contentColorFor(previewAccent),
                            FaarAppearance.drawableSurfaceColors(background, previewAccent)
                        ))
                    }
                    item.addView(preview, LinearLayout.LayoutParams(dp(48), dp(36)))
                    val previewBackgrounds = FaarAppearance.drawableSurfaceColors(item.background, previewSurface)
                    val styleText = LinearLayout(this@FaarControlCenterActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        addView(label(
                            FaarAppearance.styleLabel(style, previewDark), 13f,
                            FaarAppearance.contentColorFor(previewSurface), style.id == current.id
                        ).apply {
                            setTextColor(FaarAppearance.readableTextColorForSurfaces(
                                currentTextColor, previewBackgrounds
                            ))
                            typeface = FaarAppearance.typefaceFor(style, style.id == current.id)
                        })
                        addView(label(
                            FaarAppearance.styleDescription(style), 11f,
                            FaarAppearance.contentColorFor(previewSurface)
                        ).apply {
                            setTextColor(FaarAppearance.readableTextColorForSurfaces(
                                currentTextColor, previewBackgrounds
                            ))
                            typeface = FaarAppearance.typefaceFor(style)
                        })
                    }
                    item.addView(styleText, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = dp(12) })
                    item.addView(label(
                        if (style.id == current.id) "✓ 当前" else "预览", 11f, Color.WHITE, true
                    ).apply {
                        val intended = if (style.id == current.id) previewAccent
                            else FaarAppearance.contentColorFor(previewSurface)
                        setTextColor(FaarAppearance.readableTextColorForSurfaces(intended, previewBackgrounds))
                        typeface = FaarAppearance.typefaceFor(style, true)
                    })
                    list.addView(item, LinearLayout.LayoutParams(-1, -2))
                }
                FaarAppearance.showReadableDialog(dialog)
                dialog.window?.setBackgroundDrawable(rounded(surfaceAlt, 18))
                dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE)?.setTextColor(accent)
                dialog.window?.setLayout(FaarAppearance.dialogWidthPx(this@FaarControlCenterActivity, 0.92f),
                    FaarAppearance.dialogHeightPx(this@FaarControlCenterActivity, 0.82f))
            }
        }
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        labels.addView(label(FaarAppearance.styleLabel(current, FaarAppearance.resolve(this).isDark), 13f, white, true))
        labels.addView(label(FaarAppearance.styleDescription(current), 11f, muted))
        labels.addView(label("8 种视觉主题 · 统一布局与交互", 10f, muted))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        val currentDark = FaarAppearance.resolve(this).isDark
        val currentSurface = FaarAppearance.surfaceFor(current, currentDark)
        val currentAccent = FaarAppearance.accentFor(current, currentDark, currentSurface)
        val currentBackground = FaarAppearance.backgroundFor(current, currentDark)
        row.addView(View(this).apply { background = rounded(currentBackground, 6) },
            LinearLayout.LayoutParams(dp(30), dp(30)).apply { rightMargin = dp(4) })
        row.addView(View(this).apply { background = rounded(currentSurface, 6) },
            LinearLayout.LayoutParams(dp(30), dp(30)).apply { rightMargin = dp(4) })
        row.addView(View(this).apply { background = rounded(currentAccent, 8) },
            LinearLayout.LayoutParams(dp(30), dp(30)).apply { rightMargin = dp(10) })
        row.addView(label("更换  →", 11f, accent, true))
        content.addView(row, itemParams())
    }

    private fun appearanceOption(title: String, value: String) {
        val selected = appearance == value
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = rounded(surface, 13)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                getSharedPreferences("faar_settings", MODE_PRIVATE).edit().putString("appearance", value).apply()
                applyAppearance()
                applyImmersiveMode()
                render()
            }
        }
        row.addView(label(title, 13f, white, selected), LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(label(if (selected) "✓ 当前" else "选择", 11f, if (selected) accent else muted, true))
        content.addView(row, itemParams())
    }

    private fun highPrivilegeModeRow(prefs: android.content.SharedPreferences) {
        val enabled = prefs.getBoolean("high_privilege_mode", false)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(12))
            background = rounded(surfaceAlt, 16)
        }
        row.addView(label("高权限模式", 14f, white, true))
        row.addView(label(
            if (enabled) "已解锁 · 仍受单项授权和 Android 系统权限约束"
            else "默认锁定 · 解锁后允许已单独授权的 Agent 能力生效",
            11f, muted
        ))
        val action = Button(this).apply {
            text = if (enabled) "关闭高权限模式" else "按住 2 秒解锁"
            isAllCaps = false
            minimumHeight = dp(48)
            val holdHandler = android.os.Handler(mainLooper)
            var holdTriggered = false
            val unlockPrompt = Runnable {
                holdTriggered = true
                if (!prefs.getBoolean("runtime_master_enabled", false)) {
                    toast("请先在大厅开启 FAAR 总开关")
                } else {
                    val acknowledgement = android.widget.CheckBox(this@FaarControlCenterActivity).apply {
                        text = "我已了解风险，并确认由我承担授权后果"
                        setTextColor(white)
                        textSize = 13f
                        minimumHeight = dp(48)
                        setPadding(dp(12), dp(8), dp(12), dp(8))
                    }
                    val dialog = android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@FaarControlCenterActivity))
                        .setTitle("解锁高权限模式")
                        .setMessage(
                            "开启后，已单独授权的配对 Agent 可以调用相应操作能力。连续操作可能影响应用或外接设备。\n\n" +
                            "这不会绕过 Android 系统权限、无障碍授权、屏幕会话授权或设备配对。注意：配对 Agent 的点击/滑动授权在开启期间持续生效，不会逐次弹出确认；FAAR 无法可靠判断屏幕上的支付、删除、发送等语义。请只授权可信客户端，并在处理敏感内容前关闭对应权限。"
                        )
                        .setView(acknowledgement)
                        .setPositiveButton("确认解锁") { _, _ ->
                            if (acknowledgement.isChecked) {
                                // Grants made before the high-privilege unlock must not
                                // silently become active when this master gate is opened.
                                synchronized(PairedAutomationPolicy) {
                                    prefs.edit()
                                        .putBoolean("high_privilege_mode", true)
                                        .putBoolean("allow_ai_intents", false)
                                        .putBoolean("allow_ai_device_data", false)
                                        .putBoolean("allow_ai_native_read", false)
                                        .putBoolean("allow_ai_screen_data", false)
                                        .putBoolean("allow_ai_bluetooth_data", false)
                                        .putBoolean("allow_ai_voice_output", false)
                                        .putBoolean("allow_paired_automation", false)
                                        .putBoolean("allow_paired_voice", false)
                                        .putBoolean("allow_paired_ble_export", false)
                                        .apply()
                                    VoiceOutputEngine.stop()
                                }
                                render()
                                toast("高权限模式已解锁；旧授权已重置，请按需逐项重新授权。")
                            } else {
                                toast("请先勾选风险确认")
                            }
                        }
                        .setNegativeButton("暂不解锁", null)
                        .create()
                    showResponsiveDialog(dialog)
                }
            }
            setOnTouchListener { view, event ->
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        view.isPressed = true
                        holdTriggered = false
                        if (!enabled) holdHandler.postDelayed(unlockPrompt, 2000L)
                        true
                    }
                    android.view.MotionEvent.ACTION_UP -> {
                        holdHandler.removeCallbacks(unlockPrompt)
                        view.isPressed = false
                        if (!holdTriggered) view.performClick()
                        true
                    }
                    android.view.MotionEvent.ACTION_CANCEL -> {
                        holdHandler.removeCallbacks(unlockPrompt)
                        view.isPressed = false
                        true
                    }
                    else -> true
                }
            }
            setOnClickListener {
                if (enabled) {
                    synchronized(PairedAutomationPolicy) {
                        prefs.edit()
                            .putBoolean("high_privilege_mode", false)
                            .putBoolean("allow_paired_automation", false)
                            .putBoolean("allow_paired_voice", false)
                            .putBoolean("allow_paired_ble_export", false)
                            .putBoolean("allow_ai_intents", false)
                            .putBoolean("allow_ai_device_data", false)
                            .putBoolean("allow_ai_native_read", false)
                            .putBoolean("allow_ai_screen_data", false)
                            .putBoolean("allow_ai_bluetooth_data", false)
                            .putBoolean("allow_ai_voice_output", false)
                            .apply()
                        VoiceOutputEngine.stop()
                    }
                    render()
                    toast("高权限模式已关闭，所有依赖高权限的单项授权也已撤销；重新开启后需逐项授权。")
                } else if (!holdTriggered) {
                    toast("请持续按住按钮 2 秒。")
                }
            }
        }
        row.addView(action)
        content.addView(row, itemParams())
    }

    private fun styleSwitchControl(control: Switch) {
        control.visibility = View.VISIBLE
        control.alpha = 1f
        control.minimumHeight = maxOf(control.minimumHeight, dp(52))
        control.minimumWidth = maxOf(control.minimumWidth, dp(88))
        control.isClickable = true
        control.isFocusable = true
        control.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        if (Build.VERSION.SDK_INT < 21) return
        val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        // Use semantic on/off colors instead of each theme's accent. This keeps
        // the master switch unmistakable in light, dark and low-saturation themes.
        val enabledTrack = Color.rgb(22, 151, 91)
        val disabledTrack = Color.rgb(91, 101, 114)
        control.thumbTintList = android.content.res.ColorStateList(
            states, intArrayOf(FaarAppearance.contentColorFor(enabledTrack), Color.WHITE)
        )
        control.trackTintList = android.content.res.ColorStateList(
            states, intArrayOf(
                Color.argb(245, Color.red(enabledTrack), Color.green(enabledTrack), Color.blue(enabledTrack)),
                Color.argb(230, Color.red(disabledTrack), Color.green(disabledTrack), Color.blue(disabledTrack))
            )
        )
    }

    private fun consentRow(title: String, detail: String, key: String, prefs: android.content.SharedPreferences) {
        val allowed = prefs.getBoolean(key, false) &&
            prefs.getBoolean("runtime_master_enabled", false) &&
            prefs.getBoolean("high_privilege_mode", false)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(10))
            background = rounded(surface, 15)
        }
        val titleLabel = label(title, 13f, white, true).apply {
            id = View.generateViewId()
        }
        row.addView(titleLabel)
        row.addView(label(detail, 11f, muted))
        val toggle = Switch(this).apply {
            contentDescription = "$title 开关"
            labelFor = titleLabel.id
            text = if (allowed) "已允许" else "未允许"
            textSize = 14f
            minimumHeight = dp(52)
            setPadding(dp(4), dp(6), dp(4), dp(6))
            setTextColor(white)
            minimumWidth = dp(88)
            styleSwitchControl(this)
            isChecked = allowed
            setOnCheckedChangeListener { button, checked ->
                if (checked && !prefs.getBoolean("runtime_master_enabled", false)) {
                    button.isChecked = false
                    toast("请先在大厅开启 FAAR 总开关")
                } else if (checked && !prefs.getBoolean("high_privilege_mode", false)) {
                    button.isChecked = false
                    toast("请先解锁高权限模式，再单独授权这项能力。")
                } else if (checked) {
                    val dialog = android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@FaarControlCenterActivity))
                        .setTitle("确认授权")
                        .setMessage(detail + when (key) {
                            "allow_ai_intents" -> "\n\n持续授权：FAAR 本机 AI 可直接启动指定应用或打开系统设置，不再逐次确认；Android 系统限制仍有效。"
                            "allow_ai_device_data", "allow_ai_native_read", "allow_ai_screen_data", "allow_ai_bluetooth_data", "allow_ai_voice_output" -> "\n\n持续授权：FAAR 本机 AI 可在授权期间直接使用该类别能力，不再逐次弹窗；可随时关闭撤销。"
                            "allow_paired_automation" -> "\n\n这是持续授权，不会逐次弹窗。授权期间，已配对客户端可直接点击和滑动；请勿对不可信客户端开启。"
                            else -> "\n\n只对已配对且可信的 Agent 生效。"
                        })
                        .setPositiveButton("允许") { _, _ ->
                            synchronized(PairedAutomationPolicy) {
                                prefs.edit().putBoolean(key, true).apply()
                            }
                            button.text = "已允许"
                            if (key == "allow_paired_voice") VoiceOutputEngine.initialize(this@FaarControlCenterActivity)
                        }
                        .setNegativeButton("取消") { _, _ ->
                            button.isChecked = false
                            button.text = "未允许"
                        }
                        .setOnCancelListener {
                            button.isChecked = false
                            button.text = "未允许"
                        }
                        .create()
                    showResponsiveDialog(dialog)
                } else {
                    synchronized(PairedAutomationPolicy) {
                        prefs.edit().putBoolean(key, false).apply()
                        if (key == "allow_paired_voice") VoiceOutputEngine.stop()
                    }
                    button.text = "未允许"
                }
            }
        }
        row.addView(toggle)
        content.addView(row, itemParams())
    }

    private fun statusRow(title: String, ready: Boolean, detail: String, stateLabel: String? = null, click: (() -> Unit)? = null) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = rounded(surface, 14)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
            if (click != null) {
                isClickable = true
                isFocusable = true
                setOnClickListener { click() }
            }
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(label(title, 13f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(label(stateLabel ?: if (ready) "● 可用" else "○ 未连接", 10f, if (ready) green else accent, true))
        row.addView(top)
        row.addView(label(detail, 10f, muted))
        if (click != null) row.addView(label("查看  →", 10f, accent, true))
        content.addView(row, itemParams())
    }

    private fun dataRow(title: String, value: String, ready: Boolean, detail: String, click: (() -> Unit)? = null) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), dp(10), dp(13), dp(10))
            background = rounded(surface, 13)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
            if (click != null) {
                isClickable = true
                isFocusable = true
                setOnClickListener { click() }
            }
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(label(title, 12f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(label(value, 11f, if (ready) green else accent, true))
        row.addView(top)
        row.addView(label(detail, 10f, muted))
        if (click != null) row.addView(label("打开  →", 10f, accent, true))
        content.addView(row, itemParams())
    }

    // Smaller in-section labels keep related preferences visually grouped
    // without making every control look like a separate page or panel.
    private fun subsection(title: String) {
        content.addView(label(title, 13f, accent, true).apply {
            setPadding(0, dp(13), 0, dp(5))
        })
    }

    private fun section(title: String, description: String) {
        content.addView(label(title, 20f, white, true).apply { setPadding(0, dp(22), 0, dp(4)) })
        content.addView(label(description, 13f, muted).apply { setPadding(0, 0, 0, dp(9)) })
    }

    private fun card(title: String, description: String, action: () -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(surfaceAlt, 16)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
        row.addView(label(title, 16f, white, true))
        row.addView(label(description, 13f, muted))
        row.addView(label("查看详情  →", 12f, accent, true).apply { setPadding(0, dp(7), 0, 0) })
        content.addView(row, itemParams())
    }

    private fun hint(text: String) {
        val box = TextView(this).apply {
            this.text = text
            textSize = 11f
            setTextColor(muted)
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = rounded(surface, 13)
        }
        content.addView(box, itemParams())
    }

    private fun feedbackDialog() {
        feedbackReturnPage = page
        feedbackSharePending = false
        val input = EditText(this).apply {
            hint = "描述遇到的问题（可选）"
            textSize = 14f
            minLines = 3
            maxLines = 6
            minHeight = dp(112)
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(surface, 12)
            setTextColor(white)
            setHintTextColor(muted)
        }
        val dialog = android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@FaarControlCenterActivity))
            .setTitle("反馈与问题报告")
            .setView(input)
            .setNegativeButton("取消", null)
            .setPositiveButton("分享") { _, _ ->
                val text = input.text.toString().ifBlank { "FAAR 反馈" } +
                    "\nAndroid SDK: ${Build.VERSION.SDK_INT}" +
                    "\n应用运行状态: ${DeviceDiagnostics.runtimeOverview(this@FaarControlCenterActivity).optString("overallStatus")}" +
                    "\n屏幕采集会话: ${ProjectionService.isRunning}" +
                    "\n无障碍: ${FaarAccessibilityService.isConnected()}"
                val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_SUBJECT, "FAAR 反馈")
                    .putExtra(Intent.EXTRA_TEXT, text)
                feedbackSharePending = true
                try {
                    startActivityForResult(
                        Intent.createChooser(send, "选择分享方式"),
                        feedbackShareRequestCode
                    )
                } catch (error: Exception) {
                    feedbackSharePending = false
                    toast("无法打开分享方式：${error.message ?: error.javaClass.simpleName}")
                    render()
                }
            }.create()
        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE)?.setOnClickListener {
                feedbackSharePending = false
                dialog.dismiss()
            }
        }
        dialog.setOnDismissListener {
            if (!feedbackSharePending && !isFinishing && !isDestroyed) page = feedbackReturnPage
        }
        showResponsiveDialog(dialog)
    }

    private fun restoreFeedbackPageAfterDismiss() {
        if (feedbackSharePending || isFinishing || isDestroyed) return
        val targetPage = feedbackReturnPage
        screenHandler.post {
            if (!feedbackSharePending && !isFinishing && !isDestroyed) {
                page = targetPage
                runCatching { render() }
            }
        }
    }

    private fun showResponsiveDialog(dialog: android.app.AlertDialog) {
        FaarAppearance.showReadableDialog(dialog)
        dialog.window?.setLayout(FaarAppearance.dialogWidthPx(this, 0.92f), -2)
    }

    private fun hasAi(): Boolean {
        return AiProviderCatalog.hasConfiguredProvider(this)
    }

    private fun thermal(value: String?): String = when (value) {
        "none", "0" -> "正常"
        "light", "1" -> "轻微"
        "moderate", "2" -> "中等"
        "severe", "3" -> "严重"
        "critical", "4" -> "临界"
        "emergency", "5" -> "紧急"
        "shutdown", "6" -> "系统即将关机"
        "unsupported" -> "当前 Android 版本不支持"
        "unknown", null -> "系统未提供"
        else -> "未知状态：$value"
    }

    private fun networkTransport(value: String?): String = when (value) {
        "wifi" -> "Wi-Fi"
        "cellular" -> "移动网络"
        "ethernet" -> "以太网"
        "bluetooth" -> "蓝牙网络"
        "other" -> "其他网络"
        "none" -> "当前未连接网络"
        null, "unknown" -> "暂不可读取"
        else -> "未知类型：$value"
    }

    private fun rotation(value: String?): String = when (value) {
        "0" -> "竖屏"; "1" -> "横屏"; "2" -> "倒置竖屏"; "3" -> "倒置横屏"; else -> "未知"
    }

    private fun launchActivitySafely(label: String, intent: Intent) {
        try {
            startActivity(intent)
        } catch (error: Exception) {
            DeviceDiagnostics.record(this, "ERROR", "设置入口", "$label：${error.message ?: error.javaClass.simpleName}")
            toast("无法打开$label：${error.message ?: error.javaClass.simpleName}")
        }
    }

    private fun openAppSettings() {
        launchActivitySafely("Android 应用设置", Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            android.net.Uri.parse("package:$packageName")))
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(FaarAppearance.readableTextColor(color, surface))
            typeface = FaarAppearance.typefaceFor(this@FaarControlCenterActivity, bold)
            includeFontPadding = true
            setPadding(0, dp(2), 0, dp(2))
        }

    private fun rounded(color: Int, radius: Int): android.graphics.drawable.Drawable =
        FaarAppearance.artSurface(
            this,
            color,
            if (cardRadiusScale == 0f) 0 else (radius * cardRadiusScale).toInt(),
            accent
        )

    private fun itemParams() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    private data class AuthorizationCatalogEntry(
        val title: String, val status: String, val detail: String, val granted: Boolean,
        val action: () -> Unit
    )

    private fun openCapabilitySetup(runtimeState: CapabilityRuntimeState) {
        when (runtimeState.capability.id) {
            AndroidInteractionAdapter.ACCESSIBILITY_CONTROL -> {
                val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
                when {
                    !FaarAccessibilityService.isConnected() ->
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    !prefs.getBoolean("runtime_master_enabled", false) -> {
                        page = "home"
                        render()
                        toast("请先在大厅开启 FAAR 总开关")
                    }
                    else -> {
                        page = "settings"
                        render()
                    }
                }
            }
            BluetoothCapabilityAdapter.BLE_EXPLORE ->
                startActivity(Intent(this, BleExplorerActivity::class.java))
            AndroidInteractionAdapter.SCREEN_SESSION_STATUS -> openScreenCaptureSetup()
            VoiceOutputAdapter.VOICE_OUTPUT -> {
                page = "settings"
                render()
            }
            else -> openAppSettings()
        }
    }

private fun authorizationCataloguePanel() {
        val entries = linkedMapOf<String, AuthorizationCatalogEntry>()
        fun add(id: String, entry: AuthorizationCatalogEntry) { entries[id] = entry }
        val accessibilityConnected = FaarAccessibilityService.isConnected()
        val accessibilityEnabled = FaarAccessibilityService.isEnabledInSystemSettings(this)
        add("android.accessibility.enabled", AuthorizationCatalogEntry(
            "无障碍服务",
            if (accessibilityConnected) "已连接" else if (accessibilityEnabled) "系统已启用，服务未连接" else "待授权",
            if (accessibilityConnected) "FAAR 无障碍服务已完成系统绑定，可按授权读取界面结构并执行受控手势。"
            else if (accessibilityEnabled) "Android 设置已启用该服务，但 FAAR 当前没有收到连接回调；请重新启用服务。"
            else "用于读取可访问的界面结构及执行受控点击、滑动。", accessibilityConnected
        ) { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        val notificationGranted = Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        add("android.permission.POST_NOTIFICATIONS", AuthorizationCatalogEntry(
            "通知权限", if (Build.VERSION.SDK_INT < 33) "系统版本无需此权限" else if (notificationGranted) "已授权" else "待授权",
            "用于显示前台运行服务通知。", notificationGranted
        ) { if (Build.VERSION.SDK_INT >= 26) startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)) else openAppSettings() })
        val ignoresBattery = Build.VERSION.SDK_INT < 23 ||
            (getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(packageName)
        add("android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", AuthorizationCatalogEntry(
            "后台运行与电池优化", if (ignoresBattery) "不受限制" else "由系统管理",
            "查看 Android 电池优化策略；系统可能仍会限制后台活动。", ignoresBattery
        ) { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) })
        val btPermissions = if (Build.VERSION.SDK_INT >= 31)
            listOf(android.Manifest.permission.BLUETOOTH_SCAN, android.Manifest.permission.BLUETOOTH_CONNECT)
        else listOf(android.Manifest.permission.ACCESS_FINE_LOCATION)
        val btGranted = btPermissions.all {
            checkSelfPermission(it) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }
        add("android.permission.BLUETOOTH", AuthorizationCatalogEntry(
            "附近设备 / 蓝牙权限", if (btGranted) "已授权" else "待授权",
            if (Build.VERSION.SDK_INT >= 31) "Android 12 及以上需要附近设备扫描与连接权限。"
            else "Android 11 及以下 BLE 扫描需要定位运行时权限。", btGranted
        ) { startActivity(Intent(this, BleExplorerActivity::class.java)) })
        add("android.application.details", AuthorizationCatalogEntry(
            "应用权限管理", "系统设置",
            "查看 Android 为 Android AI Access 声明的全部应用权限与特殊访问。", true
        ) { openAppSettings() })

        if (NativeCapabilityRuntime.isInitialized()) {
            NativeCapabilityRuntime.bus().snapshot().flatMap { it.capability.permissionRequirements }
                .filter { it.kind != PermissionKind.OPTIONAL_PRIVILEGED }
                .forEach { requirement ->
                    if (!entries.containsKey(requirement.permissionId)) {
                        val granted = requirement.granted
                        val status = when (requirement.state) {
                            PermissionState.GRANTED -> "已授权"
                            PermissionState.NOT_GRANTED -> "待授权"
                            PermissionState.REVOKED -> "已撤销"
                            PermissionState.EXPIRED -> "已过期"
                            PermissionState.UNKNOWN -> "待检测"
                        }
                        val action: () -> Unit = when {
                            requirement.permissionId.contains("BLUETOOTH", true) ||
                                requirement.permissionId.contains("ACCESS_FINE_LOCATION", true) ->
                                ({ startActivity(Intent(this, BleExplorerActivity::class.java)) })
                            requirement.kind == PermissionKind.ACCESSIBILITY_SERVICE ->
                                ({ startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
                            requirement.kind == PermissionKind.SESSION_CONSENT ->
                                ({ openScreenCaptureSetup() })
                            else -> ({ openAppSettings() })
                        }
                        add(requirement.permissionId, AuthorizationCatalogEntry(
                            requirement.userFacingName, status, requirement.explanation, granted, action
                        ))
                    }
                }
        }
        section("设备授权状态", "完整列出 Android 系统授权；已授权项目不会隐藏。设备授权独立于 FAAR 运行总开关。")
        entries.values.forEach { entry ->
            addPanelDataRow(content, entry.title, entry.status, entry.detail, entry.granted, entry.action)
        }
    }

private fun permissionsPanel() {
        section("设备授权", "集中查看 Android 系统权限、特殊访问和服务授权。原生能力运行状态与设备数据请前往「原生」页面。")
        authorizationCataloguePanel()
        card("返回设置", "返回设置首页。") { page = "settings"; render() }
    }

private fun aiPermissionsPanel() {
        val pageHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, dp(8))
        }
        val backButton = label("←", 23f, white, true).apply {
            gravity = Gravity.CENTER
            minWidth = dp(48)
            minHeight = dp(48)
            isClickable = true
            isFocusable = true
            contentDescription = "返回设置"
            setOnClickListener { page = "settings"; render() }
        }
        pageHeader.addView(backButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        pageHeader.addView(label("设置  /  AI 权限", 13f, muted, true))
        content.addView(pageHeader)
        section("AI 权限", "设备系统权限、运行总开关和 AI 操作授权彼此独立；关闭高权限模式会撤销依赖它的单项授权。")
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        highPrivilegeModeRow(prefs)
        consentRow("允许本机 AI 启动应用与打开系统设置", "授权期间本机 AI 可直接启动用户指定应用或打开受支持的系统设置，不再逐次弹窗。需要运行总开关与高权限模式；Android 自身限制仍有效。", "allow_ai_intents", prefs)
        consentRow("允许 AI 读取设备状态并发送给当前模型", "授权后可直接读取有限设备状态（电量、温度、内存/存储、网络类型、屏幕方向）并提供给当前 AI 服务商，不再逐次确认；不包含 SSID、网络地址或文件内容。", "allow_ai_device_data", prefs)
        consentRow("允许 AI 读取原生能力数据", "授权后 AI 可直接调用已注册的只读原生能力并将结果返回当前模型，不再逐次确认。仅限 READ 能力；CONTROL 操作仍走独立授权。", "allow_ai_native_read", prefs)
        consentRow("允许 AI 读取屏幕与界面文字", "授权后 AI 可直接读取已授权屏幕会话的 OCR 文字或无障碍界面结构并发送给当前模型，不再逐次确认。仍要求 Android MediaProjection/无障碍自身授权；屏幕内容可能含隐私。", "allow_ai_screen_data", prefs)
        consentRow("允许 AI 使用已采集的蓝牙数据", "授权后 AI 可直接读取 FAAR 原生蓝牙面板中用户主动采集的 GATT 元数据与有限样本并发送给当前模型，不再逐次确认；不自动扫描、连接、配对或写入。", "allow_ai_bluetooth_data", prefs)
        consentRow("允许 AI 语音输出", "授权后本机 AI 可直接使用 Android TTS 播报与停止播放，不再逐次确认。不得擅自朗读密码、密钥或私人内容。", "allow_ai_voice_output", prefs)
        consentRow("允许配对 Agent 直接点击与滑动", "这是持续有效的操作授权：已配对且持有本机密钥的客户端可在授权期间直接执行屏幕点击与滑动，不会为每次点击弹出确认框。FAAR 无法仅凭坐标判断某次点击是否涉及支付、删除或发送。仅对你完全信任的客户端开启；进入敏感页面前请关闭。需要同时开启高权限模式和 Android 无障碍授权。", "allow_paired_automation", prefs)
        consentRow("允许 Agent 语音输出", "允许已配对客户端通过当前扬声器或蓝牙音频设备朗读文本。实际调用还要求 FAAR 总开关和高权限模式同时开启。", "allow_paired_voice", prefs)
        consentRow("允许配对 AI 客户端读取蓝牙观察数据", "允许已配对的 AI 客户端读取你在 FAAR 原生蓝牙面板主动采集的 GATT 服务、特征属性和有限读取/通知样本。仅提供已采集的数据，不允许客户端自行扫描、连接、配对或写入；需要开启高权限模式。", "allow_paired_ble_export", prefs)
        subsection("AI 持续授权与执行边界")
        statusRow("本机 AI 已授权能力", true, "上述单项授权开启后，本机 AI 可直接使用对应数据或操作能力，不再为每次工具调用弹窗；关闭授权即撤销。", "持续授权")
        statusRow("Android 系统权限", true, "系统权限、无障碍服务和 MediaProjection 会话仍由 Android 管理；FAAR 不绕过系统弹窗或 OEM 限制。", "系统控制")
        statusRow("高影响操作", true, "已授权的本机控制能力可免逐次确认；删除、支付、发送消息等敏感结果仍建议用户监督。", "按授权执行")
        statusRow("MCP 外部工具调用", true, "连接器工具调用会展示服务器、工具名称和参数，并在执行前要求确认；连接器密钥单独加密保存。", "每次确认")
        statusRow("附件与内容发送", true, "聊天附件和外部模型数据发送按当前会话的明确授权流程处理；附件采用临时暂存并自动过期。", "按次确认")
    }

private fun runtimeStatusPanel() {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surfaceAlt, 18, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
        }
        panel.addView(label("运行状态", 17f, white, true))
        panel.addView(label("仅保留关键能力状态；运行总开关已在上方独立控制。", 11f, muted))
        fun state(title: String, value: String, detail: String) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(1), dp(8), dp(1), dp(7))
            }
            val statusColor = when {
                value.contains("故障") || value.contains("异常") || value.contains("需要检查") -> Color.rgb(220, 86, 86)
                value.contains("运行中") || value.contains("已连接") ||
                    value.contains("已配置") || value.contains("可用") || value.contains("就绪") -> green
                else -> accent
            }
            row.addView(label(title, 11f, white, true))
            row.addView(label(value, 13f, statusColor, true))
            row.addView(label(detail, 10f, muted))
            panel.addView(row)
            panel.addView(View(this).apply { setBackgroundColor(Color.argb(28, Color.red(muted), Color.green(muted), Color.blue(muted))) },
                LinearLayout.LayoutParams(-1, dp(1)))
        }
        val overview = DeviceDiagnostics.runtimeOverview(this)
        state("整体状态", overview.optString("overallStatus"),
            "单项能力未启动不代表应用整体故障；详细诊断请查看设备诊断中心。")
        state("原生能力", overview.optString("nativeCapabilities"),
            "设备数据读取由大厅总开关控制。")
        state("无障碍服务", overview.optString("accessibility"),
            "用于读取可访问界面结构和执行经授权的触控操作。")
        state("屏幕识别", overview.optString("screenCaptureSession"),
            overview.optString("screenCaptureDetail").ifBlank {
                "需要 Android 屏幕会话授权；AI 屏幕数据权限开启后，可直接使用就绪帧执行本机 OCR 并回传文字。"
            })
        state("AI 模型", overview.optString("aiProvider"), overview.optString("aiProviderDetail"))
        state("本机命令桥", overview.optString("commandBridge"), "仅在本机回环地址提供配对连接；不对局域网或公网开放。")
        state("蓝牙 BLE", overview.optString("bluetooth"), "扫描、连接和 GATT 采样均由用户主动发起。")
        state("原生语音引擎", overview.optString("nativeVoice"), "由 Android TextToSpeech 提供；本机 AI 语音权限开启后可直接播报。")
        state("运行记录", "${overview.optInt("errorCount")} 个错误 · ${overview.optInt("warningCount")} 个警告",
            "来自应用运行日志与操作审计；可在设备诊断中心查看完整记录。")
        content.addView(panel, itemParams())
    }

private fun button(title: String, color: Int, enabled: Boolean = true, action: () -> Unit) {
        val control = Button(this).apply {
            text = title
            isAllCaps = false
            isEnabled = enabled
            textSize = 14f
            minHeight = dp(48)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setTextColor(FaarAppearance.contentColorFor(color))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, color, 14, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            setOnClickListener { if (isEnabled) action() }
            FaarAppearance.applyInteractiveFeedback(this, 14, accent)
        }
        content.addView(control, itemParams())
    }

private fun addPanelDataRow(
        parent: LinearLayout,
        title: String,
        value: String,
        detail: String,
        ready: Boolean,
        click: (() -> Unit)? = null
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), dp(9), dp(11), dp(9))
            background = rounded(surface, 12)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
            if (click != null) {
                isClickable = true
                isFocusable = true
                setOnClickListener { click() }
            }
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(label(title, 12f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(label(value, 10f, if (ready) green else accent, true))
        row.addView(top)
        row.addView(label(detail, 10f, muted))
        if (click != null) row.addView(label("打开设置  →", 10f, accent, true))
        parent.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(5) })
    }

private fun configuredModelSummary(): String {
        val prefs = getSharedPreferences("faar_ai_provider_config", MODE_PRIVATE)
        val labels = linkedMapOf("deepseek" to "DeepSeek", "qwen" to "Qwen", "baidu" to "百度千帆",
            "zhipu" to "智谱 GLM", "moonshot" to "Kimi", "siliconflow" to "硅基流动",
            "volcengine" to "火山引擎", "tencent" to "腾讯混元", "openai" to "OpenAI",
            "anthropic" to "Claude", "gemini" to "Gemini", "custom" to "自定义模型")
        val connected = labels.mapNotNull { (id, name) ->
            val base = prefs.getString(id + "_base", "").orEmpty()
            val key = AiProviderStore.get(this, id)
            val models = AiModelSelectionStore.read(prefs.getString(id + "_models", null),
                prefs.getString(id + "_model", ""))
                .filter { AiProviderPolicy.isChatReady(id, base, it, key) }
            models.takeIf { it.isNotEmpty() }?.let { "$name：${it.joinToString("、")}" }
        }
        return if (connected.isEmpty()) "尚未接入可用 AI 模型；添加服务商、API Key 和模型后会显示在这里。"
            else connected.joinToString("；") + "。已配置不代表网络连通性测试已通过。"
    }

private fun configuredModelLabel(): String? {
        val prefs = getSharedPreferences("faar_ai_provider_config", MODE_PRIVATE)
        val labels = linkedMapOf("deepseek" to "DeepSeek", "qwen" to "Qwen", "baidu" to "百度千帆",
            "zhipu" to "智谱 GLM", "moonshot" to "Kimi", "siliconflow" to "硅基流动",
            "volcengine" to "火山引擎", "tencent" to "腾讯混元", "openai" to "OpenAI",
            "anthropic" to "Claude", "gemini" to "Gemini", "custom" to "自定义模型")
        for ((id, name) in labels) {
            val base = prefs.getString(id + "_base", "").orEmpty()
            val key = AiProviderStore.get(this, id)
            val model = AiModelSelectionStore.read(prefs.getString(id + "_models", null),
                prefs.getString(id + "_model", ""))
                .firstOrNull { AiProviderPolicy.isChatReady(id, base, it, key) }
            if (model != null) return "$name · $model"
        }
        return null
    }

private fun openScreenCaptureSetup() {
        // Keep the user in the Control Center. The screen-session page explains
        // prerequisites and reports service/codec failures instead of launching
        // a second Activity that can appear to close immediately on OEM devices.
        page = "screen"
        render()
    }

}