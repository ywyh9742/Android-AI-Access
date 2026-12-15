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
    private val bg = Color.rgb(7, 10, 16)
    private val panel = Color.rgb(19, 27, 39)
    private val accent = Color.rgb(112, 177, 245)
    private val muted = Color.rgb(164, 179, 199)
    private val agreementVersion = "4.0.0"
    private var checked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderIntro()
    }

    private fun renderIntro() {
        val root = pageRoot()
        val scroll = ScrollView(this).apply { clipToPadding = false }
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(body)

        body.addView(text("FEIYU ANDROID AGENT RUNTIME", 10f, accent, true))
        body.addView(text("了解 FAAR", 28f, Color.WHITE, true).apply {
            setPadding(0, dp(8), 0, dp(5))
        })
        body.addView(text(
            "FAAR 是一款安卓设备运行时与 AI 连接工具。它通过 Android 提供的屏幕采集、无障碍交互及设备原生接口，让你选择的 AI 在获得明确授权后读取屏幕信息、理解当前界面，并协助执行点击、滑动等操作。",
            14f, Color.WHITE
        ).apply { setPadding(0, 0, 0, dp(10)) })
        body.addView(text(
            "FAAR 本身不是 AI 模型。你可以连接自己选择的模型或 Agent，也可以只使用设备原生能力面板。屏幕采集、无障碍控制等敏感能力均由你主动开启；未授权的能力不会自动启用。",
            13f, muted
        ).apply { setPadding(0, 0, 0, dp(14)) })

        infoCard(body, "设备原生能力", "查看电量、温度、内存、存储、网络状态和屏幕方向等设备信息。")
        infoCard(body, "屏幕感知与控制", "经 Android 系统确认后采集屏幕画面；在你开启无障碍权限后，允许已配对的客户端调用点击、滑动等交互。")
        infoCard(body, "AI 与 Agent 接入", "配置你信任的模型服务或本地 Agent，让它们在权限范围内使用设备能力。模型服务可能由第三方提供。")
        infoCard(body, "由你掌控", "你可以逐项授权、关闭总开关、停止屏幕会话，或在 Android 设置中撤销权限。拒绝非必要权限仍可使用其他可用功能。")

        body.addView(text("使用前请阅读", 15f, Color.WHITE, true).apply {
            setPadding(0, dp(8), 0, dp(8))
        })
        documentButton(body, "用户协议", "terms")
        documentButton(body, "隐私政策", "privacy")
        documentButton(body, "免责声明", "disclaimer")

        val consent = CheckBox(this).apply {
            text = "我已阅读并同意《用户协议》和《隐私政策》，并已了解《免责声明》"
            textSize = 12f
            setTextColor(Color.WHITE)
            buttonTintList = android.content.res.ColorStateList.valueOf(accent)
            setPadding(0, dp(8), 0, dp(8))
            setOnCheckedChangeListener { _, isChecked ->
                checked = isChecked
                acceptButton?.isEnabled = isChecked
                acceptButton?.alpha = if (isChecked) 1f else 0.45f
            }
        }
        body.addView(consent)

        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        acceptButton = button("同意并进入 FAAR", accent) {
            if (!checked) return@button
            getSharedPreferences("faar_legal", MODE_PRIVATE).edit()
                .putString("accepted_version", agreementVersion).apply()
            startActivity(Intent(this, FaarControlCenterActivity::class.java))
            finish()
        }.apply { isEnabled = false; alpha = 0.45f }
        root.addView(acceptButton)
        root.addView(button("暂不同意，退出", Color.rgb(43, 54, 70)) { finish() })
        root.addView(TextView(this).apply {
            text = "你可以稍后在「设置」中重新查看这些文件。"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(muted)
            setPadding(0, dp(8), 0, 0)
        })
        setContentView(root)
        root.requestApplyInsets()
    }

    private var acceptButton: TextView? = null

    private fun showDocument(title: String, content: String) {
        val root = pageRoot()
        val scroll = ScrollView(this).apply { clipToPadding = false }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(16))
        }
        body.addView(text("FAAR  /  LEGAL", 10f, accent, true))
        body.addView(text(title, 25f, Color.WHITE, true).apply {
            setPadding(0, dp(8), 0, dp(14))
        })
        body.addView(text(content, 13f, Color.rgb(218, 226, 238)).apply {
            setLineSpacing(dp(4).toFloat(), 1f)
        })
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(button("返回了解 FAAR", accent) { renderIntro() })
        setContentView(root)
        root.requestApplyInsets()
    }

    private fun documentButton(parent: LinearLayout, title: String, key: String) {
        parent.addView(button(title + "  ↗", Color.rgb(31, 43, 60)) {
            val content = when (key) {
                "terms" -> termsText
                "privacy" -> privacyText
                else -> disclaimerText
            }
            showDocument(title, content)
        })
    }

    private val termsText = """欢迎使用 FAAR（Feiyu Android Agent Runtime）。

一、软件定位
FAAR 是用于连接 AI/Agent 与 Android 设备能力的运行时工具，提供设备状态读取、屏幕采集、无障碍交互、AI 服务配置及本机连接等功能。具体可用能力以当前版本、设备和系统支持情况为准。

二、授权与使用
屏幕采集须通过 Android 系统弹窗授权；无障碍交互须由使用者在系统设置中主动开启。使用者可以拒绝、停止或撤销授权。不得通过 FAAR 绕过 Android 安全机制或获取未授权的数据、设备及账户访问权。

三、使用者责任
你应确保自己拥有设备及相关数据的合法使用权，并遵守所在地法律法规、应用平台规则及第三方服务条款。使用 FAAR 操作他人设备、处理他人信息或连接第三方服务前，应取得必要授权。

四、AI 与自动化
AI 输出可能不准确、不完整或产生错误操作建议。你应审查重要结果，并对自己发起、批准或配置的设备操作进行适当监督。不得将未经验证的 AI 输出视为专业意见或确定事实。

五、第三方服务与扩展
模型服务、Agent、插件、连接器及其他第三方组件由其提供者独立运营。你应自行核实其来源、权限、数据处理方式、费用和服务条款。向第三方提交的数据受相应服务商政策约束。

六、知识产权与合规
不得利用本软件侵犯他人知识产权、隐私或其他合法权益，不得从事欺诈、骚扰、破坏系统、未经授权访问或其他违法活动。

七、服务现状
软件可能因设备型号、Android 版本、网络环境或第三方服务变化而出现功能限制、中断或错误。除适用法律另有规定外，软件按当前提供状态供使用，不保证持续可用或适用于所有场景。

八、协议更新
当功能或数据处理方式发生重要变化时，相关说明可能更新。更新后的协议版本可能要求你重新阅读并确认。

如不同意本协议，请停止使用 FAAR。"""

    private val privacyText = """FAAR 隐私政策

本政策说明 FAAR 当前版本如何访问和处理设备及使用数据。请在开启敏感权限或连接第三方 AI 服务前阅读。

一、应用可能访问的信息
• 设备状态：电量、温度、内存、存储、网络状态和屏幕方向，用于在本机展示设备信息。
• 屏幕内容：仅在你启动屏幕会话并通过 Android 系统授权后采集。
• 交互信息：仅在你开启无障碍服务并使用相关控制能力时处理界面节点及操作指令。
• 配置信息：包括你填写的模型服务地址、模型标识、API 密钥和本机配对信息，用于建立连接和提供功能。

二、信息如何使用
设备状态用于原生能力面板；屏幕内容用于实时画面预览及你连接的 AI/Agent 对界面的理解；交互信息用于执行你明确启用的点击、滑动等操作；配置信息用于保存和管理连接。

三、信息传输与第三方
屏幕画面和你主动提交给 AI 的内容，可能通过本机连接或你配置的网络连接发送给对应的客户端或模型服务商。第三方服务商会依据其自身隐私政策处理收到的数据。请勿向不可信模型或连接器发送密码、验证码、支付信息及其他敏感内容。

四、本机存储与安全
部分设置、模型连接配置及配对信息会保存在设备本机。请保护设备锁屏、API 密钥和配对密钥，不要向他人泄露。任何软件都无法保证绝对安全；若怀疑密钥泄露，请及时撤销或更换。

五、权限控制
你可以在 FAAR 的原生能力面板和设置中查看能力状态，也可以在 Android 系统设置中关闭无障碍权限、撤销相关授权或停止屏幕会话。拒绝权限可能导致对应功能不可用，但不应被视为同意其他数据处理。

六、数据删除与联系
你可以通过应用设置清除本机配置，或卸载应用移除应用私有数据；卸载前请自行备份需要保留的配置。对于你提供给第三方服务的数据，应向相应服务商了解其删除方式。

七、政策变更
当应用新增数据类型、用途或第三方共享方式时，本政策应同步更新，并在必要时重新征求确认。

本政策仅描述当前版本已设计的功能与数据路径；实际行为应以你安装的版本及其启用的功能为准。"""

    private val disclaimerText = """FAAR 免责声明

1. 技术工具属性
FAAR 提供 Android 设备能力接口及 AI/Agent 连接能力，不是特定 AI 模型、专业顾问或自动化结果保证服务。

2. AI 输出风险
模型可能产生幻觉、误读屏幕、遗漏信息或提出错误操作。涉及资金、账号、安全、隐私、删除数据或其他重要后果的操作，应由你核实并亲自决定。

3. 设备操作风险
屏幕识别和无障碍操作可能受到界面变化、系统限制、网络延迟及应用兼容性影响。请勿在无人监督的情况下将其用于高风险或不可逆操作。

4. 权限和数据责任
你应确认已取得设备、账户、屏幕内容及相关数据的必要授权，并谨慎选择 AI 服务商、插件和连接器。开发者无法控制第三方如何处理其收到的数据。

5. 非保证声明
FAAR 可能存在缺陷、停机或功能不兼容。对于法律允许排除的范围内，开发者不对间接损失、数据丢失、业务中断或第三方服务造成的后果承担保证责任；任何依法不得排除或限制的责任仍依法承担。

6. 合法使用
不得使用 FAAR 从事违法活动、侵犯他人权利、绕过安全机制或未经授权控制设备。

使用 FAAR 即表示你理解上述风险，并愿意在法律允许范围内对自己的授权、配置和操作负责。"""

    private fun pageRoot() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22), dp(24), dp(22), dp(16))
        setBackgroundColor(bg)
        setOnApplyWindowInsetsListener { view, insets ->
            val safeTop = if (android.os.Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetTop ?: 0 else 0
            val safeLeft = if (android.os.Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetLeft ?: 0 else 0
            val safeRight = if (android.os.Build.VERSION.SDK_INT >= 28) insets.displayCutout?.safeInsetRight ?: 0 else 0
            view.setPadding(maxOf(dp(22), safeLeft), maxOf(dp(22), safeTop + dp(10)), maxOf(dp(22), safeRight), dp(16))
            insets
        }
    }

    private fun infoCard(parent: LinearLayout, title: String, description: String) {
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
        textSize = 13f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        background = rounded(color, 13)
        setPadding(dp(14), dp(13), dp(14), dp(13))
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) }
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
