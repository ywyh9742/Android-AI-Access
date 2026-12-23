package dev.feiyu.faar

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class FaarLegalActivity : Activity() {
    companion object {
        const val AGREEMENT_VERSION = "4.5.0"
    }
    private var bg = Color.BLACK
    private var panel = Color.rgb(18, 18, 18)
    private var accent = Color.rgb(130, 183, 245)
    private var muted = Color.rgb(180, 180, 180)
    private var primary = Color.WHITE
    private fun applyPalette() {
        try {
            val p = FaarAppearance.resolve(this)
            bg = p.background; panel = p.surface; accent = p.accent; muted = p.muted; primary = p.text
            try { FaarAppearance.applyWindow(this, p) } catch (_: Throwable) {
                // Keep first-run consent usable if optional window styling fails.
                try { window.statusBarColor = bg; window.navigationBarColor = bg } catch (_: Throwable) { }
            }
        } catch (_: Throwable) {
            // Consent is the first screen on a fresh install; use a plain,
            // high-contrast palette rather than letting appearance code block startup.
            bg = Color.rgb(12, 16, 24)
            panel = Color.rgb(28, 34, 44)
            accent = Color.rgb(112, 177, 245)
            muted = Color.rgb(190, 198, 210)
            primary = Color.WHITE
            try { window.statusBarColor = bg; window.navigationBarColor = bg } catch (_: Throwable) { }
        }
    }
    private val agreementVersion = AGREEMENT_VERSION
    private var checked = false
    private var termsViewed = false
    private var privacyViewed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyPalette()
        renderIntro()
    }

    private fun renderIntro() {
        applyPalette()
        if (!intent.getBooleanExtra("review_only", false)) checked = false
        val root = pageRoot()
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        body.addView(text("Android AI Access", 24f, primary, true).apply {
            setPadding(0, 0, 0, dp(5))
        })
        body.addView(text("连接 AI 与 Android 设备能力。", 14f, muted).apply {
            setPadding(0, 0, 0, dp(22))
        })
        documentButton(body, "用户协议（含免责声明）", "terms")
        documentButton(body, "隐私说明", "privacy")

        if (intent.getBooleanExtra("review_only", false)) {
            body.addView(text("此页面为只读查阅。查看完毕后返回设置，不会重复要求你同意。", 12f, muted)
                .apply { setPadding(0, dp(10), 0, 0) })
            root.addView(body, LinearLayout.LayoutParams(-1, 0, 1f))
            root.addView(button("返回设置", panel) { finish() })
            setContentView(root)
            root.requestApplyInsets()
            return
        }

        body.addView(text(
            if (termsViewed && privacyViewed) "两份文件均已打开。请确认你已阅读并理解后再勾选。" else "请分别打开用户协议和隐私说明，阅读后返回此页。",
            12f, muted
        ).apply { setPadding(0, dp(8), 0, 0) })

        val consent = CheckBox(this).apply {
            text = "我已阅读并同意用户协议与隐私说明"
            textSize = 15f
            minHeight = dp(58)
            setTextColor(primary)
            buttonTintList = android.content.res.ColorStateList.valueOf(accent)
            // Keep the consent instruction fully visible. Explain the prerequisite
            // on interaction instead of dimming the only actionable label.
            isEnabled = true
            alpha = 1f
            background = rounded(panel, 14)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setOnCheckedChangeListener { view, isChecked ->
                if (isChecked && !(termsViewed && privacyViewed)) {
                    view.isChecked = false
                    android.widget.Toast.makeText(
                        this@FaarLegalActivity, "请先分别打开并阅读用户协议和隐私说明。",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                    return@setOnCheckedChangeListener
                }
                checked = isChecked
                acceptButton?.isEnabled = checked
                acceptButton?.alpha = if (checked) 1f else 0.55f
            }
        }
        body.addView(consent)

        root.addView(body, LinearLayout.LayoutParams(-1, 0, 1f))
        acceptButton = button("同意并进入", accent) {
            if (!checked) return@button
            // Persist consent before handing control to the launcher Activity.
            // apply() updates the in-memory preference immediately, but a process
            // death during the Activity transition could otherwise lose the durable
            // acceptance and send the user back through the consent gate.
            val persisted = getSharedPreferences("faar_legal", MODE_PRIVATE).edit()
                .putString("accepted_version", agreementVersion).commit()
            if (!persisted) {
                android.widget.Toast.makeText(
                    this, "无法保存协议确认，请检查设备存储空间后重试。",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return@button
            }
            @Suppress("DEPRECATION")
            val pendingShareIntent = if (android.os.Build.VERSION.SDK_INT >= 33) {
                intent.getParcelableExtra("pending_share_intent", Intent::class.java)
            } else {
                intent.getParcelableExtra<Intent>("pending_share_intent")
            }
            val destination = if (intent.getBooleanExtra("return_to_ai_chat", false)) {
                (pendingShareIntent ?: Intent()).apply {
                    setClass(this@FaarLegalActivity, AiChatActivity::class.java)
                }
            } else {
                Intent(this, FaarHomeActivity::class.java)
            }
            startActivity(destination)
            finish()
        }.apply { isEnabled = checked && termsViewed && privacyViewed; alpha = if (isEnabled) 1f else 0.45f }
        root.addView(acceptButton)
        root.addView(button("不同意并退出", panel) { finish() })
        setContentView(root)
        root.requestApplyInsets()
    }

    private var acceptButton: TextView? = null

    private fun showDocument(title: String, content: String, onRead: () -> Unit) {
        applyPalette()
        val root = pageRoot()
        val scroll = ScrollView(this).apply { clipToPadding = false }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(16))
        }
        body.addView(text("ANDROID AI ACCESS  /  LEGAL", 10f, accent, true))
        body.addView(text(title, 25f, primary, true).apply {
            setPadding(0, dp(8), 0, dp(14))
        })
        body.addView(text(content, 13f, primary).apply {
            setLineSpacing(dp(4).toFloat(), 1f)
        })
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(button("阅读完毕，返回", accent) { onRead(); renderIntro() })
        setContentView(root)
        root.requestApplyInsets()
    }

    private fun documentButton(parent: LinearLayout, title: String, key: String) {
        val viewed = when (key) {
            "terms" -> termsViewed
            "privacy" -> privacyViewed
            else -> false
        }
        val state = if (viewed) "  ✓ 已阅读" else "  阅读并查看  ›"
        parent.addView(button(title + state, panel) {
            val content = when (key) {
                "terms" -> termsText
                "privacy" -> privacyText
                else -> return@button
            }
            showDocument(title, content) {
                when (key) {
                    "terms" -> termsViewed = true
                    "privacy" -> privacyViewed = true
                }
            }
        })
    }

    private val termsText = """欢迎使用 Android AI Access。

1. 软件定位：Android AI Access 将经你选择、授权和限制的 Android 原生能力接入 AI 模型及配对客户端。具体功能取决于设备、系统版本、应用配置和已授予的权限。
2. 授权责任：你必须拥有设备及数据的合法使用权。屏幕采集、无障碍操作和配对客户端控制等能力，须由你主动授权或启用；你可以停止会话、关闭应用内授权或在 Android 系统设置中撤销相关权限。
3. AI 与自动化：AI 可能误判、遗漏上下文或产生错误操作。请核实重要结果，并监督涉及账户、资金、隐私、数据删除及其他重要后果的操作。自动化授权可能允许已配对客户端在授权期间直接执行操作，不保证每次操作都会再次弹窗。
4. 第三方模型服务与外部连接器：模型服务和 MCP 外部连接器可能由第三方运营。Android AI Access 不对第三方服务的来源、质量、可用性、安全性或行为作背书。连接前应核验服务身份、权限、数据流向和费用；外部工具调用按应用展示的流程逐次确认。用户确认不代表第三方服务已被隔离或保证安全。发送给第三方的数据受其政策约束。
5. 免责声明：软件按当前状态提供，可能存在错误、中断或兼容性问题，不保证适用于所有设备和场景。法律不允许排除的责任不受影响。
6. 合法使用：不得利用 Android AI Access 侵犯隐私、未经授权控制设备、规避安全措施或从事违法活动。

不同意上述条款，请退出并停止使用 Android AI Access。"""

    private val privacyText = """Android AI Access 隐私政策

本政策说明 Android AI Access 当前版本如何访问和处理设备及使用数据。请在开启敏感权限、连接 AI 模型服务或外部工具服务前阅读。

一、应用可能访问的信息
• 设备状态：电量、温度、内存、存储、网络状态和屏幕方向，用于在本机展示设备信息。
• 蓝牙探索数据：只有在你主动打开 BLE 探索并扫描、连接、读取或订阅特征后，已采集的设备名称、GATT 服务结构和样本数据才会随 AI 对话上下文发送给你配置的模型；蓝牙硬件地址不会发送。
• 屏幕内容：仅在你启动屏幕会话并通过 Android 系统授权后采集；如你启用配对客户端或将画面提交给 AI 模型，画面会按相应连接路径传输。
• 交互信息：仅在你开启无障碍服务并使用相关控制能力时处理界面节点及操作指令。
• 配置信息：包括你填写的模型服务地址、模型标识、API 密钥、外部连接器地址/令牌和本机配对信息，用于建立连接和提供功能。
• 活动记录：记录有限的模型供应商、模型 ID、配对操作类型及成功/失败状态等审计信息；不记录对话正文、语音文本、屏幕画面、触控坐标或 API 密钥。记录保存在本机，最多保留最近 100 条。

二、信息如何使用
设备状态用于原生能力面板；蓝牙探索样本用于你主动发起的协议分析；屏幕内容用于实时画面预览，以及你明确连接的 AI 模型或配对客户端对界面的理解；交互信息用于执行你明确启用的点击、滑动等操作；配置信息用于保存和管理连接；活动记录用于在本机查看模型请求和配对操作结果。

三、信息传输与第三方
屏幕画面和你主动提交给 AI 的内容，可能通过本机连接或你配置的网络连接发送给对应的客户端或模型服务商。MCP 工具参数会发送到你配置的连接器服务器，工具结果会返回当前 AI 模型。第三方服务商会依据其自身隐私政策处理收到的数据。请勿向不可信模型或连接器发送密码、验证码、支付信息及其他敏感内容。

四、本机存储与安全
部分设置、模型连接配置、加密保存的 API 密钥、连接器令牌及配对信息会保存在设备本机。活动记录也保存在本机。请保护设备锁屏、API 密钥和配对密钥，不要向他人泄露。任何软件都无法保证绝对安全；若怀疑密钥泄露，请及时撤销或更换。

五、权限控制
你可以在 Android AI Access 的首页、权限与授权页面及设置中查看能力状态，也可以在 Android 系统设置中关闭无障碍权限、撤销相关授权或停止屏幕会话。拒绝权限可能导致对应功能不可用，但不应被视为同意其他数据处理。

六、数据删除
你可以在 AI 聊天界面清空已保存的聊天历史，在 AI 活动记录页面清空本机活动记录，在外部工具服务页面逐项移除连接器配置。当前应用不提供一键清除全部配置的入口。若需清除全部应用私有数据，请通过 Android 系统设置清除应用存储数据，或卸载应用。执行前请自行备份需要保留的信息。已发送给第三方服务的数据，应向相应服务商了解其删除方式。

七、政策变更
当应用新增数据类型、用途或第三方共享方式时，本政策应同步更新，并在必要时重新征求确认。

本政策仅描述当前版本已设计的功能与数据路径；实际行为应以你安装的版本及其启用的功能为准。"""

    private fun pageRoot() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        val gutter = dp(FaarAppearance.horizontalGutterDp(this@FaarLegalActivity))
        val maxWidth = FaarAppearance.contentMaxWidthDp(this@FaarLegalActivity)
        val extra = if (maxWidth == Int.MAX_VALUE) 0 else ((resources.configuration.screenWidthDp - maxWidth).coerceAtLeast(0) / 2)
        val horizontalContentInset = gutter + dp(extra)
        setPadding(horizontalContentInset, dp(18), horizontalContentInset, dp(16))
        setBackgroundColor(bg)
        // Edge-to-edge: keep both bottom actions above gesture/three-button navigation
        // and keep document content clear of status bars and display cutouts.
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
        }
        setOnApplyWindowInsetsListener { view, insets ->
            val safeLeft: Int
            val safeTop: Int
            val safeRight: Int
            val safeBottom: Int
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                val safe = insets.getInsets(
                    android.view.WindowInsets.Type.systemBars() or
                        android.view.WindowInsets.Type.displayCutout()
                )
                safeLeft = safe.left; safeTop = safe.top; safeRight = safe.right; safeBottom = safe.bottom
            } else {
                @Suppress("DEPRECATION")
                safeLeft = insets.systemWindowInsetLeft; safeTop = insets.systemWindowInsetTop
                safeRight = insets.systemWindowInsetRight; safeBottom = insets.systemWindowInsetBottom
            }
            val cutoutLeft = if (android.os.Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetLeft ?: 0 else 0
            val cutoutRight = if (android.os.Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetRight ?: 0 else 0
            view.setPadding(
                maxOf(horizontalContentInset, safeLeft, cutoutLeft),
                maxOf(dp(24), safeTop),
                maxOf(horizontalContentInset, safeRight, cutoutRight),
                maxOf(dp(16), safeBottom + dp(10))
            )
            insets
        }
    }

    private fun infoCard(parent: LinearLayout, title: String, description: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = rounded(panel, 15)
        }
        card.addView(text(title, 14f, primary, true))
        card.addView(text(description, 12f, muted).apply { setPadding(0, dp(5), 0, 0) })
        parent.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
    }

    private fun button(title: String, color: Int, action: () -> Unit) = TextView(this).apply {
        text = title
        textSize = 13f
        gravity = Gravity.CENTER
        setTextColor(FaarAppearance.contentColorFor(color))
        typeface = Typeface.DEFAULT_BOLD
        background = rounded(color, 13)
        setPadding(dp(14), dp(13), dp(14), dp(13))
        minHeight = dp(48)
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            typeface = FaarAppearance.typefaceFor(this@FaarLegalActivity, bold)
            includeFontPadding = true
        }

    private fun rounded(color: Int, radius: Int): android.graphics.drawable.Drawable =
        FaarAppearance.artSurface(this, color, radius)

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
