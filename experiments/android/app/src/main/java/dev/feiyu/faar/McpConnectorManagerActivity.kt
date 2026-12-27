package dev.feiyu.faar

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.Executors

/**
 * Manage MCP endpoint configuration and discover the remote tool catalogue.
 * Remote calls are only used for tools/list here; tools/call remains behind
 * AiChatActivity's per-invocation approval flow.
 */
class McpConnectorManagerActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    @Volatile private var activeMcpThread: Thread? = null
    private lateinit var root: LinearLayout
    private var backgroundColor = Color.BLACK
    private var surfaceColor = Color.rgb(22, 22, 22)
    private var textColor = Color.WHITE
    private var mutedColor = Color.LTGRAY
    private var accentColor = Color.rgb(112, 177, 245)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyPalette()
        applyDisplayPreferences()
        render()
    }

    override fun onResume() {
        super.onResume()
        applyPalette()
        applyDisplayPreferences()
    }

    private fun applyDisplayPreferences() = FaarAppearance.applyDisplayPreferences(this)

    private fun applyPalette() {
        val palette = FaarAppearance.resolve(this)
        backgroundColor = palette.background
        surfaceColor = palette.surface
        textColor = palette.text
        mutedColor = palette.muted
        accentColor = palette.accent
        FaarAppearance.applyWindow(this, palette)
    }

    private fun render() {
        val palette = FaarAppearance.resolve(this)
        val gutter = dp(FaarAppearance.horizontalGutterDp(this))
        val scroll = ScrollView(this).apply {
            setBackgroundColor(backgroundColor)
            isFillViewport = true
            clipToPadding = false
        }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(gutter, dp(18), gutter, dp(28))
        }
        val maxWidth = FaarAppearance.contentMaxWidthDp(this)
        val contentWidth = if (maxWidth == Int.MAX_VALUE) -1 else dp(maxWidth)
        scroll.addView(root, FrameLayout.LayoutParams(contentWidth, -2).apply {
            if (contentWidth > 0) gravity = Gravity.CENTER_HORIZONTAL
        })
        scroll.setOnApplyWindowInsetsListener { view, insets ->
            val safe = if (android.os.Build.VERSION.SDK_INT >= 30) {
                insets.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout())
            } else {
                @Suppress("DEPRECATION")
                android.graphics.Insets.of(
                    insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                    insets.systemWindowInsetRight, insets.systemWindowInsetBottom
                )
            }
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        setContentView(scroll)
        scroll.requestApplyInsets()

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = label("‹", 28f, accentColor, true).apply {
            gravity = Gravity.CENTER
            minWidth = dp(48)
            minHeight = dp(48)
            isClickable = true
            isFocusable = true
            contentDescription = "返回"
            setOnClickListener { finish() }
        }
        header.addView(back, LinearLayout.LayoutParams(dp(48), dp(48)))
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        heading.addView(label("MCP 连接器", 22f, textColor, true))
        heading.addView(label("外部工具服务", 10f, mutedColor, true))
        header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(header)
        root.addView(label(
            "添加 HTTPS 服务或本机 MCP 服务。FAAR 只在这里发现工具；实际调用仍会在聊天中逐次展示目标与参数并等待确认。",
            12f, mutedColor
        ).apply { setPadding(0, dp(8), 0, dp(5)) })
        root.addView(label(
            "当前按 MCP 2026-07-28 Streamable HTTP 工作；旧版 initialize/session 协商暂未兼容。",
            10f, mutedColor
        ).apply { setPadding(0, 0, 0, dp(12)) })

        val add = button("＋ 添加连接器", accentColor) { showEditor(null) }
        root.addView(add, itemParams())

        val connectors = McpConnectorStore.all(this)
        if (connectors.isEmpty()) {
            val empty = card()
            empty.addView(label("还没有连接器", 15f, textColor, true))
            empty.addView(label("添加服务地址并获取工具列表后，连接器工具才会提供给 AI。", 12f, mutedColor))
            root.addView(empty, itemParams())
        } else {
            connectors.forEach { connector ->
                val panel = card()
                val titleRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                titleRow.addView(label(connector.name, 15f, textColor, true),
                    LinearLayout.LayoutParams(0, -2, 1f))
                titleRow.addView(label(if (connector.enabled) "已启用" else "已停用",
                    11f, if (connector.enabled) palette.success else mutedColor, true))
                panel.addView(titleRow)
                panel.addView(label(connector.endpoint, 11f, mutedColor))
                panel.addView(label("${connector.toolCount} 个已发现工具 · ID：${connector.id}", 11f, mutedColor))
                val actions = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                actions.addView(button(if (connector.enabled) "停用" else "启用", surfaceColor) {
                    McpConnectorStore.setEnabled(this@McpConnectorManagerActivity, connector.id, !connector.enabled)
                    render()
                }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { rightMargin = dp(6) })
                actions.addView(button("重新检测 / 编辑", accentColor) {
                    showEditor(connector)
                }, LinearLayout.LayoutParams(0, dp(44), 1.3f).apply { rightMargin = dp(6) })
                actions.addView(button("删除", surfaceColor) {
                    AlertDialog.Builder(FaarAppearance.dialogContext(this@McpConnectorManagerActivity))
                        .setTitle("删除连接器？")
                        .setMessage("将删除「${connector.name}」的本地地址、工具目录和已保存令牌。")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("删除") { _, _ ->
                            McpConnectorStore.remove(this@McpConnectorManagerActivity, connector.id)
                            render()
                        }.show().also(FaarAppearance::applyDialogTextContrast)
                }, LinearLayout.LayoutParams(0, dp(44), 0.7f))
                panel.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
                root.addView(panel, itemParams())
            }
        }
        root.addView(button("返回", surfaceColor) { finish() }, itemParams())
        FaarAppearance.animatePageEntrance(root)
        FaarAppearance.applyRoundedClipping(root)
        FaarAppearance.applyThemeInteractions(root)
        FaarAppearance.applyTextContrast(root, backgroundColor)
    }

    private fun showEditor(existing: McpConnectorConfig?) {
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        val idField = field("连接器 ID（小写字母、数字、连字符）", existing?.id.orEmpty()).apply {
            isEnabled = existing == null
        }
        val nameField = field("显示名称", existing?.name.orEmpty())
        val endpointField = field("MCP 服务地址（HTTPS；本机可用 localhost）", existing?.endpoint.orEmpty())
        val tokenField = field("Bearer Token（留空则保留原值）", "")
        tokenField.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        form.addView(label("连接器标识", 12f, mutedColor, true))
        form.addView(idField)
        form.addView(label("显示名称", 12f, mutedColor, true))
        form.addView(nameField)
        form.addView(label("服务地址", 12f, mutedColor, true))
        form.addView(endpointField)
        form.addView(label("访问令牌", 12f, mutedColor, true))
        form.addView(tokenField)
        form.addView(label("保存前会向服务发送 tools/list 请求，只获取工具名称、说明和参数结构；不会执行工具。", 11f, mutedColor)
            .apply { setPadding(0, dp(8), 0, 0) })

        val formScroll = ScrollView(this).apply {
            isFillViewport = true
            addView(form)
        }
        val dialog = AlertDialog.Builder(FaarAppearance.dialogContext(this))
            .setTitle(if (existing == null) "添加 MCP 连接器" else "编辑 MCP 连接器")
            .setView(formScroll)
            .setNegativeButton("取消", null)
            .setPositiveButton("检测并保存", null)
            .create()
        dialog.setOnShowListener {
            FaarAppearance.applyDialogTextContrast(dialog)
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val id = idField.text.toString().trim()
                val name = nameField.text.toString().trim()
                val endpoint = endpointField.text.toString().trim()
                val enteredToken = tokenField.text.toString()
                if (id.isBlank() || name.isBlank() || endpoint.isBlank()) {
                    Toast.makeText(this, "请填写连接器 ID、名称和服务地址。", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                if (!id.matches(Regex("[a-z][a-z0-9-]{0,23}"))) {
                    Toast.makeText(this, "连接器 ID 仅允许小写字母、数字和连字符，且必须以字母开头。", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                if (name.length > 80 || enteredToken.length > 4096) {
                    Toast.makeText(this, "名称最多 80 个字符，令牌最多 4 KiB。", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                try {
                    McpHttpClient.validateEndpoint(endpoint)
                } catch (error: Exception) {
                    Toast.makeText(this, error.message ?: "MCP 地址无效。", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                if (existing == null && McpConnectorStore.all(this).any { it.id == id }) {
                    Toast.makeText(this, "该连接器 ID 已存在，请使用其他 ID。", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                if (existing == null && McpConnectorStore.all(this).size >= 5) {
                    Toast.makeText(this, "最多配置 5 个 MCP 连接器。", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                saveButton.isEnabled = false
                saveButton.text = "正在检测…"
                worker.execute {
                    val requestThread = Thread.currentThread()
                    activeMcpThread = requestThread
                    try {
                        if (existing == null && McpConnectorStore.all(this).any { it.id == id }) {
                            throw IllegalArgumentException("该连接器 ID 已存在，请使用其他 ID。")
                        }
                        val effectiveToken = enteredToken.ifBlank {
                            existing?.let { AiProviderStore.get(this, "mcp:${it.id}") }.orEmpty()
                        }
                        val tools = McpHttpClient.listTools(endpoint, effectiveToken)
                        McpConnectorStore.save(this, id, name, endpoint, enteredToken, tools)
                        runOnUiThread {
                            if (!isFinishing && !isDestroyed) {
                                dialog.dismiss()
                                Toast.makeText(this, "已保存，发现 ${tools.size} 个工具。", Toast.LENGTH_LONG).show()
                                render()
                            }
                        }
                    } catch (error: Exception) {
                        runOnUiThread {
                            if (!isFinishing && !isDestroyed) {
                                saveButton.isEnabled = true
                                saveButton.text = "检测并保存"
                                Toast.makeText(this, "连接器检测失败：${error.message ?: error.javaClass.simpleName}", Toast.LENGTH_LONG).show()
                            }
                        }
                    } finally {
                        if (activeMcpThread === requestThread) activeMcpThread = null
                    }
                }
            }
        }
        FaarAppearance.showReadableDialog(dialog)
        dialog.window?.setLayout(FaarAppearance.dialogWidthPx(this, 0.94f), -2)
    }

    private fun field(hintText: String, value: String) = EditText(this).apply {
        hint = hintText
        setText(value)
        textSize = 14f
        setTextColor(textColor)
        setHintTextColor(mutedColor)
        setPadding(dp(12), dp(10), dp(12), dp(10))
        background = FaarAppearance.artSurface(this@McpConnectorManagerActivity, surfaceColor, 12, accentColor)
        minHeight = dp(48)
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(13), dp(14), dp(13))
        background = FaarAppearance.artSurface(this@McpConnectorManagerActivity, surfaceColor, 16, accentColor)
        clipToOutline = android.os.Build.VERSION.SDK_INT >= 21
        clipChildren = true
        clipToPadding = true
    }

    private fun button(title: String, fill: Int, action: () -> Unit) = Button(this).apply {
        text = title
        isAllCaps = false
        textSize = 12f
        minHeight = dp(44)
        setPadding(dp(8), dp(6), dp(8), dp(6))
        setTextColor(FaarAppearance.contentColorFor(fill))
        background = FaarAppearance.artSurface(this@McpConnectorManagerActivity, fill, 12, accentColor)
        clipToOutline = android.os.Build.VERSION.SDK_INT >= 21
        setOnClickListener { action() }
        FaarAppearance.applyInteractiveFeedback(this, 12, accentColor)
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            typeface = FaarAppearance.typefaceFor(this@McpConnectorManagerActivity, bold)
            setPadding(0, dp(4), 0, dp(4))
        }

    private fun itemParams() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        try { activeMcpThread?.let { McpHttpClient.cancelRequestFor(it) } } catch (_: RuntimeException) { }
        worker.shutdownNow()
        super.onDestroy()
    }
}
