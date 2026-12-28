package dev.feiyu.faar

import android.app.Activity
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.FrameLayout
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.View
import android.widget.Button
import android.widget.EditText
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
    // Rebuild the visible hierarchy when the user changes light/dark mode or skin.
    // Updating palette fields alone leaves already-created native views with stale colors.
    private var renderedAppearanceKey: String? = null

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
        page = intent.getStringExtra("page") ?: "home"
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

override fun onBackPressed() {
        if (page == "permissions" || page == "ai_permissions") {
            page = "settings"
            render()
        } else {
            super.onBackPressed()
        }
    }

    override fun onResume() {
        super.onResume()
        if (legalAccepted()) {
            safeApplyAppearance()
            safeApplyImmersiveMode()
        }
        if (::content.isInitialized && runCatching { renderedAppearanceKey != appearanceKey() }.getOrDefault(false)) {
            try { render() } catch (_: Throwable) { /* Preserve the last working view. */ }
        }
        // Adapter discovery may touch Android services and must never block the
        // Activity's main thread. Share the same guard as the manual refresh.
        val runtimeEnabled = getSharedPreferences("faar_settings", MODE_PRIVATE)
            .getBoolean("runtime_master_enabled", false)
        if (runtimeEnabled && ::content.isInitialized && legalAccepted()) {
            startRuntimeServicesIfNeeded()
        }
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
        val previousScrollY = if (activeScrollPage == page) activeScrollView?.scrollY ?: 0 else 0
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
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(14))
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(label("FAAR", 23f, white, true))
        brand.addView(label("ANDROID DEVICE RUNTIME", 9f, muted, true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(label(when (page) { "native" -> "NATIVE"; "ai" -> "AI CONNECTION"; "chat" -> "AI CHAT"; "settings" -> "PREFERENCES"; "permissions" -> "PERMISSIONS"; "ai_permissions" -> "AI PERMISSIONS"; else -> "DEVICE READY" }, 9f, accent, true))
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
            val selected = page == key || (key == "settings" && page in setOf("permissions", "ai_permissions"))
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
        scroll.post { scroll.scrollTo(0, previousScrollY) }
        shell.requestApplyInsets()

        when (page) {
            "native" -> nativePanel()
            "ai" -> aiPanel()
            "chat" -> chatPanel()
            "settings" -> settingsPanel()
            "permissions" -> permissionsPanel()
            "ai_permissions" -> aiPermissionsPanel()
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
            minimumWidth = dp(64)
            scaleX = 0.90f
            scaleY = 0.90f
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
        runtimeStatusPanel(enabled)
        aiChatLobbyPanel()
        if (!enabled) hint("总开关关闭时，FAAR 不会执行 Agent 自动化或语音操作。Android 系统权限不会因此被自动撤销。")
    }

    private fun nativePanel() {
        val runtimeEnabled = getSharedPreferences("faar_settings", MODE_PRIVATE)
            .getBoolean("runtime_master_enabled", false)

        // The native page is intentionally empty while the master runtime switch is off:
        // do not expose permission/configuration rows or initialize/read native adapters.
        if (!runtimeEnabled) return

        subsection("原生数据状态")

        if (!NativeCapabilityRuntime.isInitialized()) {
            nativeInitializationError?.let { detail ->
                hint("设备数据暂不可用：$detail")
                button("重新读取设备状态", accent) {
                    nativeInitializationError = null
                    render()
                }
                subsection("可配置项状态")
                nativeConfigurationStatus(getSharedPreferences("faar_settings", MODE_PRIVATE), null)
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
            nativeConfigurationStatus(getSharedPreferences("faar_settings", MODE_PRIVATE), null)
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
        nativeConfigurationStatus(getSharedPreferences("faar_settings", MODE_PRIVATE), bus.snapshot())
    }

    private fun nativeConfigurationStatus(
        prefs: android.content.SharedPreferences,
        states: List<CapabilityRuntimeState>?
    ) {
        val accessibilityEnabled = FaarAccessibilityService.isEnabledInSystemSettings(this)
        val accessibilityConnected = FaarAccessibilityService.isConnected()
        val accessibilityValue = when {
            accessibilityConnected -> "已连接"
            accessibilityEnabled -> "系统已启用，等待连接"
            else -> "未启用"
        }
        addPanelDataRow(
            content, "无障碍服务", accessibilityValue,
            "用于读取可访问界面结构和执行经授权的触控操作。",
            accessibilityConnected,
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
            addPanelDataRow(
                content, "蓝牙能力",
                if (bluetoothSupported) "设备支持" else "设备不支持",
                "扫描、连接和 GATT 采样由用户在原生蓝牙面板中手动发起。",
                bluetoothSupported,
                if (bluetoothSupported) ({ startActivity(Intent(this, BleExplorerActivity::class.java)) }) else null
            )
            addPanelDataRow(
                content, "AI 操作权限",
                if (prefs.getBoolean("high_privilege_mode", false)) "高权限模式已解锁" else "默认锁定",
                "启动应用、系统设置、配对 Agent 操作等授权在「设置 → AI 操作权限」中逐项管理。",
                prefs.getBoolean("high_privilege_mode", false),
                { page = "ai_permissions"; render() }
            )
            return
        }

        val configurableStates = states.filter { state ->
            val capability = state.capability
            (capability.permissionRequirements.isNotEmpty() || capability.access != CapabilityAccess.READ) &&
                capability.category !in setOf(CapabilityCategory.ACCESSIBILITY, CapabilityCategory.SCREEN_CAPTURE)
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
        card("多 AI 协作实验", "在独立工作区让多个模型分别分析并交叉审阅；不会放进大厅，也不混入普通聊天。") {
            startActivity(Intent(this, CollaborationActivity::class.java))
        }
    }

    private fun settingsPanel() {
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        section("设置", "权限与 AI 操作授权分别进入独立页面管理。")
        card("Android 系统权限", "查看无障碍、屏幕采集、通知、蓝牙和后台运行授权状态。") {
            page = "permissions"; render()
        }
        card("AI 操作权限", "单独管理高权限模式，以及本机 AI 和配对 Agent 的操作授权。") {
            page = "ai_permissions"; render()
        }
        section("显示与体验", "集中管理明暗模式、界面主题与全屏显示。")
        subsection("明暗模式")
        appearanceOption("跟随系统", "system")
        appearanceOption("深色模式", "dark")
        appearanceOption("浅色模式", "light")
        subsection("界面风格")
        stylePickerRow()
        subsection("全屏显示")
        val immersive = prefs.getBoolean("immersive_console", true)
        val immersiveRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surface, 14, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
        }
        val immersiveLabels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        immersiveLabels.addView(label("沉浸式全屏", 13f, white, true))
        immersiveLabels.addView(label("隐藏状态栏与导航栏；从屏幕边缘滑动可临时呼出", 10f, muted))
        immersiveRow.addView(immersiveLabels, LinearLayout.LayoutParams(0, -2, 1f))
        val immersiveSwitch = Switch(this).apply {
            minimumWidth = dp(64)
            minimumHeight = dp(48)
            contentDescription = "沉浸式全屏"
            styleSwitchControl(this)
            isChecked = immersive
            contentDescription = "沉浸式全屏"
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("immersive_console", checked).apply()
                applyImmersiveMode()
                toast(if (checked) "已开启沉浸式全屏" else "已关闭沉浸式全屏")
            }
        }
        immersiveRow.addView(immersiveSwitch)
        content.addView(immersiveRow, itemParams())
        section("其他", "法律信息、反馈与应用资料。")
        card("用户协议与隐私", "只读查看用户协议、隐私政策和免责声明") {
            startActivity(Intent(this, FaarLegalActivity::class.java).putExtra("review_only", true))
        }
        card("反馈与问题报告", "描述问题，检查后通过系统分享") { feedbackDialog() }
        card("应用信息", "查看版本、权限和系统应用设置") { openAppSettings() }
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
        control.minimumHeight = maxOf(control.minimumHeight, dp(48))
        if (Build.VERSION.SDK_INT < 21) return
        val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        // Keep both states visibly distinguishable on every supported theme.
        control.thumbTintList = android.content.res.ColorStateList(
            states, intArrayOf(accent, Color.rgb(238, 242, 248))
        )
        control.trackTintList = android.content.res.ColorStateList(
            states,
            intArrayOf(
                Color.argb(220, Color.red(accent), Color.green(accent), Color.blue(accent)),
                Color.argb(190, Color.red(muted), Color.green(muted), Color.blue(muted))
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
        row.addView(label(title, 13f, white, true))
        row.addView(label(detail, 11f, muted))
        val toggle = Switch(this).apply {
            text = if (allowed) "已允许" else "未允许"
            textSize = 14f
            minimumHeight = dp(48)
            setPadding(dp(4), dp(6), dp(4), dp(6))
            setTextColor(white)
            minimumWidth = dp(72)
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
                            "allow_ai_intents" -> "\n\n仅供 FAAR 本机 AI 使用；每次实际操作仍需单独确认。"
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
            .setTitle("反馈 FAAR")
            .setView(input)
            .setNegativeButton("取消", null)
            .setPositiveButton("分享") { _, _ ->
                val text = input.text.toString().ifBlank { "FAAR 反馈" } +
                    "\nAndroid SDK: ${Build.VERSION.SDK_INT}" +
                    "\n屏幕采集: ${ProjectionService.isRunning}" +
                    "\n无障碍: ${FaarAccessibilityService.isConnected()}"
                val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_SUBJECT, "FAAR 反馈")
                    .putExtra(Intent.EXTRA_TEXT, text)
                startActivity(Intent.createChooser(send, "选择分享方式"))
            }.create()
        showResponsiveDialog(dialog)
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

    private fun openAppSettings() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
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

private fun aiChatLobbyPanel() {
        section("AI 聊天", "在大厅选择当前模型与思考强度；发送消息或打开完整聊天时会保留选择。")
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surfaceAlt, 18, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
        }
        val providerNames = linkedMapOf(
            "deepseek" to "DeepSeek", "qwen" to "阿里云 Qwen", "baidu" to "百度千帆",
            "zhipu" to "智谱 GLM", "moonshot" to "Kimi", "siliconflow" to "硅基流动",
            "volcengine" to "火山引擎", "tencent" to "腾讯混元", "openai" to "OpenAI",
            "anthropic" to "Claude", "gemini" to "Gemini", "custom" to "自定义模型"
        )
        val providerPrefs = getSharedPreferences("faar_ai_provider_config", MODE_PRIVATE)
        val choices = providerNames.keys.flatMap { id ->
            val base = providerPrefs.getString(id + "_base", "").orEmpty()
            val key = AiProviderStore.get(this, id)
            AiModelSelectionStore.read(providerPrefs.getString(id + "_models", null),
                providerPrefs.getString(id + "_model", ""))
                .filter { AiProviderPolicy.isChatReady(id, base, it, key) }
                .map { AiModelChoice(id, it) }
        }
        val configuredModel = choices.firstOrNull()
        panel.addView(label(if (configuredModel != null) "当前模型已配置" else "还没有可用模型",
            12f, if (configuredModel != null) green else accent, true))
        fun themedSpinnerAdapter(values: List<String>): android.widget.ArrayAdapter<String> =
            object : android.widget.ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, values) {
                init { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
                override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                    return (super.getView(position, convertView, parent) as TextView).apply {
                        setTextColor(FaarAppearance.readableTextColor(white, surfaceAlt))
                        textSize = 12f
                        setPadding(dp(10), dp(8), dp(10), dp(8))
                    }
                }
                override fun getDropDownView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                    return (super.getDropDownView(position, convertView, parent) as TextView).apply {
                        setTextColor(FaarAppearance.readableTextColor(white, surface))
                        setBackgroundColor(surface)
                        textSize = 13f
                        setPadding(dp(12), dp(10), dp(12), dp(10))
                    }
                }
            }
        val modelPicker = android.widget.Spinner(this).apply {
            if (Build.VERSION.SDK_INT >= 16) setPopupBackgroundDrawable(android.graphics.drawable.ColorDrawable(surface))
        }
        modelPicker.adapter = themedSpinnerAdapter(
            if (choices.isEmpty()) listOf("尚未配置模型") else choices.map {
                "${providerNames[it.providerId] ?: it.providerId} · ${it.modelId}"
            })
        modelPicker.isEnabled = choices.isNotEmpty()
        panel.addView(label("当前模型", 11f, muted, true))
        panel.addView(modelPicker)
        val effortPicker = android.widget.Spinner(this).apply {
            if (Build.VERSION.SDK_INT >= 16) setPopupBackgroundDrawable(android.graphics.drawable.ColorDrawable(surface))
        }
        panel.addView(label("思考强度", 11f, muted, true))
        panel.addView(effortPicker)
        fun supportsStrength(choice: AiModelChoice): Boolean = when (choice.providerId) {
            "openai" -> choice.modelId.matches(Regex("(?i)^(o[134]|gpt-5).*"))
            "deepseek" -> choice.modelId.contains("reasoner", true) ||
                choice.modelId.contains("flash", true) || choice.modelId.contains("v4", true)
            "qwen" -> choice.modelId.contains("qwen3.5-plus", true) || choice.modelId.contains("qwen3.6-plus", true) ||
                choice.modelId.contains("qwen3.7-plus", true) || choice.modelId.contains("qwen3.7-max", true) ||
                choice.modelId.contains("qwen4-max", true)
            "anthropic" -> choice.modelId.contains("claude-3-7", true) ||
                choice.modelId.contains("claude-sonnet-4", true) || choice.modelId.contains("claude-opus-4", true) || choice.modelId.contains("claude-haiku-4-5", true)
            "gemini" -> choice.modelId.contains("2.5", true) || choice.modelId.contains("3", true)
            else -> false
        }
        fun updateEffort(choice: AiModelChoice?) {
            val supported = choice != null && supportsStrength(choice)
            effortPicker.adapter = themedSpinnerAdapter(
                if (supported) listOf("标准", "增强", "深度") else listOf("标准（当前模型固定）"))
            effortPicker.isEnabled = supported
            effortPicker.alpha = if (supported) 1f else 0.62f
            if (supported && choice != null) {
                val saved = getSharedPreferences("faar_ai_chat_preferences", MODE_PRIVATE)
                    .getString("effort_${choice.providerId}_${choice.modelId}", "standard")
                effortPicker.setSelection(when (saved) { "enhanced" -> 1; "deep" -> 2; else -> 0 })
            }
        }
        updateEffort(configuredModel)
        modelPicker.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateEffort(choices.getOrNull(position))
            }
        }
        effortPicker.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val choice = choices.getOrNull(modelPicker.selectedItemPosition) ?: return
                if (!supportsStrength(choice)) return
                val value = when (position) { 1 -> "enhanced"; 2 -> "deep"; else -> "standard" }
                getSharedPreferences("faar_ai_chat_preferences", MODE_PRIVATE).edit()
                    .putString("effort_${choice.providerId}_${choice.modelId}", value).apply()
            }
        }
        val draft = EditText(this).apply {
            hint = "向当前连接的 AI 描述你的想法…"; textSize = 14f; minLines = 2; maxLines = 4
            setTextColor(white); setHintTextColor(muted)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surface, 14, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
        }
        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(4), dp(4), dp(4))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surface, 16, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
        }
        composer.addView(draft, LinearLayout.LayoutParams(0, -2, 1f))
        val sendDraft = Button(this).apply {
            text = "发送  ↑"; isAllCaps = false; textSize = 13f
            minWidth = dp(70); minHeight = dp(48)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            setTextColor(FaarAppearance.contentColorFor(accent))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, accent, 13, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            setOnClickListener {
                val choice = choices.getOrNull(modelPicker.selectedItemPosition)
                if (choice == null) { startActivity(Intent(this@FaarControlCenterActivity, MainActivity::class.java).putExtra("open_ai_center", true)); return@setOnClickListener }
                val message = draft.text.toString().trim()
                if (message.isBlank()) toast("先输入一条消息。")
                else startActivity(chatIntent(choice, effortPicker.selectedItemPosition, message, true))
            }
        }
        composer.addView(sendDraft, LinearLayout.LayoutParams(dp(82), dp(48)).apply { leftMargin = dp(7) })
        panel.addView(composer, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        val openChat = Button(this).apply {
            text = if (choices.isNotEmpty()) "打开完整聊天  ↗" else "配置模型服务"
            isAllCaps = false; textSize = 13f; minHeight = dp(48)
            setTextColor(FaarAppearance.contentColorFor(accent))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, accent, 14, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            setOnClickListener {
                val choice = choices.getOrNull(modelPicker.selectedItemPosition)
                if (choice == null) startActivity(Intent(this@FaarControlCenterActivity, MainActivity::class.java).putExtra("open_ai_center", true))
                else startActivity(chatIntent(choice, effortPicker.selectedItemPosition, null, false))
            }
        }
        panel.addView(openChat, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        if (choices.isEmpty()) panel.addView(label("尚未配置可用模型。点击上方入口添加服务商、API Key 和模型目录。", 11f, muted))
        content.addView(panel, itemParams())
    }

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
        add("android.session.media_projection", AuthorizationCatalogEntry(
            "屏幕采集单次授权", if (ProjectionService.isRunning) "本次会话已授权" else "每次启动时授权",
            "MediaProjection 授权不能永久保存；启动新会话时必须重新经过系统确认。", ProjectionService.isRunning
        ) { openScreenCaptureSetup() })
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
        section("系统权限授权", "完整列出系统授权；已授权项目不会隐藏。系统授权独立于 FAAR 运行总开关。")
        entries.values.forEach { entry ->
            addPanelDataRow(content, entry.title, entry.status, entry.detail, entry.granted, entry.action)
        }
    }

private fun permissionsPanel() {
        section("Android 系统权限", "集中查看系统授权状态。原生能力运行状态与设备数据请前往「原生」页面。")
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
        pageHeader.addView(label("设置  /  AI 操作权限", 13f, muted, true))
        content.addView(pageHeader)
        section("AI 操作权限", "系统权限、运行总开关和 AI 操作授权彼此独立；关闭高权限模式会撤销依赖它的单项授权。")
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        highPrivilegeModeRow(prefs)
        consentRow("允许本机 AI 启动应用与打开系统设置", "允许模型请求启动指定应用或打开受支持的设置页；需开启高权限模式，每次执行前仍会显示具体目标并等待你确认。", "allow_ai_intents", prefs)
        consentRow("允许配对 Agent 直接点击与滑动", "这是持续有效的操作授权：已配对且持有本机密钥的客户端可在授权期间直接执行屏幕点击与滑动，不会为每次点击弹出确认框。FAAR 无法仅凭坐标判断某次点击是否涉及支付、删除或发送。仅对你完全信任的客户端开启；进入敏感页面前请关闭。需要同时开启高权限模式和 Android 无障碍授权。", "allow_paired_automation", prefs)
        consentRow("允许 Agent 语音输出", "允许已配对客户端通过当前扬声器或蓝牙音频设备朗读文本。实际调用还要求 FAAR 总开关和高权限模式同时开启。", "allow_paired_voice", prefs)
        consentRow("允许配对 AI 客户端读取蓝牙观察数据", "允许已配对的 AI 客户端读取你在 FAAR 原生蓝牙面板主动采集的 GATT 服务、特征属性和有限读取/通知样本。仅提供已采集的数据，不允许客户端自行扫描、连接、配对或写入；需要开启高权限模式。", "allow_paired_ble_export", prefs)
        subsection("按次确认的 AI 操作")
        statusRow("读取设备与原生能力数据", true, "设备快照、能力目录与只读能力调用；涉及数据读取时按操作弹出确认。", "每次确认")
        statusRow("读取屏幕与界面结构", true, "屏幕会话由 Android 单次授权；AI 可在本机对最新画面执行中文 OCR，或读取有限无障碍界面树。每次读取均需确认；OCR 会尽量排除可访问性节点标记的密码框和可编辑区域。", "每次确认")
        statusRow("蓝牙观察数据外发", true, "仅可将 FAAR 已采集的 BLE 服务和有限观察样本交给当前 AI 服务商；每次外发均需确认。", "每次确认")
        statusRow("原生控制与自动化计划", true, "启动应用、打开设置、点击、滑动和依赖计划均受运行总开关、高权限模式、无障碍状态及逐步确认约束。", "逐步确认")
        statusRow("AI 语音输出与停止", true, "本机 TTS 每次朗读或停止均需确认；配对 Agent 另受独立语音授权开关控制。", "每次确认")
        statusRow("MCP 外部工具调用", true, "连接器工具调用会展示服务器、工具名称和参数，并在执行前要求确认；连接器密钥单独加密保存。", "每次确认")
        statusRow("附件与内容发送", true, "聊天附件和外部模型数据发送按当前会话的明确授权流程处理；附件采用临时暂存并自动过期。", "按次确认")
    }

private fun runtimeStatusPanel(enabled: Boolean) {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = FaarAppearance.artSurface(this@FaarControlCenterActivity, surfaceAlt, 18, accent)
            clipToOutline = Build.VERSION.SDK_INT >= 21
            clipChildren = true
            clipToPadding = true
        }
        panel.addView(label("运行状态", 17f, white, true))
        panel.addView(label("这里只展示运行事实；配置与授权统一在下方目录管理。", 11f, muted))
        fun state(title: String, value: String, detail: String) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(9), 0, dp(7)) }
            val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            top.addView(label(title, 12f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
            top.addView(label(value, 11f, accent, true))
            row.addView(top)
            row.addView(label(detail, 10f, muted))
            panel.addView(row)
        }
        state("运行总开关", if (enabled) "运行中" else "已停止", "控制本机 Agent 能力运行；不会撤销 Android 已授予的系统权限。")
        state("原生能力服务", if (enabled && NativeCapabilityRuntime.isInitialized()) "运行中" else "未运行", "未初始化时显示待检测，不隐藏配置目录。")
        val prefs = getSharedPreferences("faar_settings", MODE_PRIVATE)
        val accessibilityConnected = FaarAccessibilityService.isConnected()
        val accessibilityEnabled = FaarAccessibilityService.isEnabledInSystemSettings(this)
        state("无障碍服务",
            if (accessibilityConnected) "已连接" else if (accessibilityEnabled) "系统已启用，服务未连接" else "未启用",
            if (accessibilityConnected) "FAAR 已完成 Android 系统绑定。"
            else if (accessibilityEnabled) "系统开关已打开，但服务当前未连接；可重新启用服务恢复绑定。"
            else "需要在 Android 无障碍设置中主动启用。")
        val projectionReason = ProjectionService.lastStopReason
            ?: prefs.getString("projection_last_stop_reason", null)
        val projectionError = ProjectionService.lastStartupError
            ?: prefs.getString("projection_last_error", null)
        state("屏幕采集", if (ProjectionService.isRunning) "运行中" else "未运行",
            if (ProjectionService.isRunning) "MediaProjection 与 H.264 编码会话正在运行。"
            else listOfNotNull(projectionReason, projectionError).joinToString(" · ").ifBlank { "每次启动都需要 Android 单次授权。" })
        state("本机命令桥", if (BridgeServer.isRunning()) "监听中" else "未运行",
            "命令桥由运行总开关管理，与屏幕采集会话独立。")
        state("AI 接入状态", if (configuredModelLabel() != null) "已配置" else "未连接", configuredModelSummary())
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
        if (!getSharedPreferences("faar_settings", MODE_PRIVATE).getBoolean("runtime_master_enabled", false)) {
            toast("请先在大厅开启 FAAR 总开关")
        } else {
            startActivity(Intent(this, MainActivity::class.java).putExtra("open_screen_capture", true))
        }
    }

private fun chatIntent(choice: AiModelChoice, effortPosition: Int, draft: String?, autoSend: Boolean): Intent {
        val effort = when (effortPosition) { 1 -> "enhanced"; 2 -> "deep"; else -> "standard" }
        return Intent(this, AiChatActivity::class.java)
            .putExtra("preferred_provider_id", choice.providerId)
            .putExtra("preferred_model_id", choice.modelId)
            .putExtra("preferred_effort", effort)
            .apply {
                if (!draft.isNullOrBlank()) putExtra("draft_prompt", draft)
                putExtra("auto_send", autoSend)
            }
    }

}