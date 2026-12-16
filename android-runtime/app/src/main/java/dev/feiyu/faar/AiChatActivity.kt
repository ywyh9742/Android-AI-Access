package dev.feiyu.faar

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class AiChatActivity : Activity() {
    private var bg = Color.BLACK
    private var panel = Color.rgb(18, 18, 18)
    private var accent = Color.rgb(130, 183, 245)
    private var muted = Color.rgb(180, 180, 180)
    private var primary = Color.WHITE
    private fun applyPalette() {
        val p = FaarAppearance.resolve(this)
        bg = p.background; panel = p.surface; accent = p.accent; muted = p.muted; primary = p.text
        FaarAppearance.applyWindow(this, p)
    }
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var messagesView: LinearLayout
    private lateinit var messageScroll: ScrollView
    private lateinit var input: EditText
    private lateinit var send: Button
    private lateinit var providerSelect: Spinner
    private val history = JSONArray()
    private val ids = mutableListOf<String>()
    private val names = mapOf(
        "deepseek" to "DeepSeek", "qwen" to "阿里云 Qwen", "zhipu" to "智谱 GLM",
        "moonshot" to "Kimi", "siliconflow" to "硅基流动", "volcengine" to "火山引擎",
        "openai" to "OpenAI", "gemini" to "Gemini", "custom" to "自定义模型"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyPalette()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(14))
            setBackgroundColor(bg)
        }
        root.addView(text("AI 聊天", 25f, primary, true))
        root.addView(text("AI 可读取当前设备状态与已注册能力目录；个人文件、通知和剪贴板不会自动上传。", 12f, muted))
        val prefs = getSharedPreferences("faar_ai_provider_config", MODE_PRIVATE)
        ids.addAll(names.keys.filter { id ->
            (prefs.getString(id + "_base", "") ?: "").isNotBlank() &&
                (prefs.getString(id + "_model", "") ?: "").isNotBlank() &&
                AiProviderStore.get(this, id).isNotBlank()
        })
        providerSelect = Spinner(this)
        providerSelect.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            if (ids.isEmpty()) listOf("尚未配置模型") else ids.map { names[it] ?: it })
        root.addView(providerSelect)
        messageScroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false }
        messagesView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(3), dp(10), dp(3), dp(10))
        }
        messageScroll.addView(messagesView)
        root.addView(messageScroll, LinearLayout.LayoutParams(-1, 0, 1f))
        input = EditText(this).apply {
            hint = "输入消息…"
            setTextColor(primary); setHintTextColor(muted)
            setBackgroundColor(panel); minLines = 2; maxLines = 5
            setPadding(dp(13), dp(10), dp(13), dp(10))
        }
        root.addView(input, LinearLayout.LayoutParams(-1, -2))
        send = Button(this).apply {
            text = "发送"; isAllCaps = false
            backgroundTintList = android.content.res.ColorStateList.valueOf(accent)
            setTextColor(primary)
            setOnClickListener { sendMessage() }
        }
        root.addView(send)
        val configure = Button(this).apply {
            text = "管理模型与 API"; isAllCaps = false
            setOnClickListener {
                startActivity(android.content.Intent(this@AiChatActivity, MainActivity::class.java).putExtra("open_ai_center", true))
            }
        }
        root.addView(configure)
        val back = Button(this).apply { text = "返回 AI 面板"; isAllCaps = false; setOnClickListener { finish() } }
        root.addView(back)
        if (ids.isEmpty()) addMessage("系统", "还没有可用模型。请先进入 AI 接入中心，选择模型厂商并填写 API Key、模型 ID 和 API 地址。")
        else addMessage("FAAR", "已就绪。当前选择：${names[ids.first()] ?: ids.first()}。API 调用可能产生服务商费用。")
        setContentView(root)
    }

    private fun sendMessage() {
        val prompt = input.text.toString().trim()
        if (prompt.isBlank()) return
        if (ids.isEmpty()) { addMessage("FAAR", "请先配置一个模型。"); return }
        val id = ids.getOrNull(providerSelect.selectedItemPosition) ?: ids.first()
        val prefs = getSharedPreferences("faar_ai_provider_config", MODE_PRIVATE)
        val base = prefs.getString(id + "_base", "") ?: ""
        val model = prefs.getString(id + "_model", "") ?: ""
        val key = AiProviderStore.get(this, id)
        addMessage("你", prompt)
        history.put(JSONObject().put("role", "user").put("content", prompt))
        input.text.clear()
        send.isEnabled = false
        addMessage("FAAR", "正在连接模型…")
        worker.execute {
            val answer = try { requestModel(base, model, key, history) }
            catch (e: Exception) { "请求失败：${e.message ?: "未知错误"}" }
            AuditLog.record(this, names[id] ?: id, "模型对话", if (answer.startsWith("请求失败：")) "失败" else "完成",
                "模型：$model")
            runOnUiThread {
                val last = messagesView.getChildAt(messagesView.childCount - 1)
                if (last is TextView && last.text.toString().startsWith("FAAR\n正在连接模型")) messagesView.removeView(last)
                addMessage(names[id] ?: id, answer)
                if (!answer.startsWith("请求失败：")) history.put(JSONObject().put("role", "assistant").put("content", answer))
                send.isEnabled = true
            }
        }
    }

    private fun requestModel(base: String, model: String, key: String, messages: JSONArray): String {
        val parsed = URL(base)
        require(parsed.protocol == "https" || (parsed.protocol == "http" && parsed.host in setOf("localhost", "127.0.0.1"))) {
            "远程模型服务请使用 HTTPS"
        }
        require(parsed.host.isNotBlank() && parsed.userInfo == null && parsed.query == null && parsed.ref == null) {
            "API 地址格式不正确，请只填写服务基础地址，不要把密钥放进 URL"
        }
        require(model.isNotBlank() && key.isNotBlank()) { "请检查模型 ID 和 API Key" }
        val connection = (URL(base.trimEnd('/') + "/chat/completions").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 15000; readTimeout = 60000; doOutput = true; instanceFollowRedirects = false
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $key")
        }
        return try {
            val runtimeContext = AiRuntimeContext.build(this)
            val systemPrompt = """你是 FAAR 中的设备 AI 助手。用户希望你根据提供的设备状态和能力目录，帮助理解设备并规划可执行任务。
规则：当前聊天通道只支持模型对话与运行上下文传递，不具备通用 tool calling 或任意设备操作执行器；没有真实执行回执时，只能分析、规划或给出指引，不得声称已执行。优先使用已列出的 Android 原生能力描述；不要声称拥有目录之外的权限或能力；availability 不是 AVAILABLE 时不得假定可用；高风险、写入、控制和数据外发操作必须先向用户说明具体目标、数据和风险并取得明确确认；蓝牙协议分析：优先基于当前上下文中的设备型号、GATT 服务/特征 UUID、属性、读取值和通知样本进行本地数据解释；比较多次样本，分析字节序、整数/浮点、位标志、计数器、状态字段及可能的校验字段，区分事实与假设并给出可验证的下一步采样建议。不要把猜测说成协议事实；不要自动写入特征、触发设备动作或尝试绕过配对/加密。只有用户明确确认具体设备、特征 UUID、写入字节和预期效果后，才可考虑未来提供受控写入功能。无法直接执行的任务要明确说明，并给出可行步骤。用简洁准确的中文回答。
当前 FAAR 运行上下文（JSON）：$runtimeContext"""
            val body = JSONObject().put("model", model).put("messages", JSONArray()
                .put(JSONObject().put("role", "system").put("content", systemPrompt)))
            for (i in 0 until messages.length()) body.getJSONArray("messages").put(messages.getJSONObject(i))
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code in 300..399) throw IllegalStateException("服务端要求跳转（HTTP $code），已阻止自动跳转以保护 API Key")
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                ?: throw IllegalStateException("服务商没有返回错误详情")
            val response = stream.use { readBounded(it, 1024 * 1024) }
            if (code !in 200..299) throw IllegalStateException("HTTP $code：${response.take(400)}")
            JSONObject(response).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").optString("content", "模型没有返回文本")
        } finally { connection.disconnect() }
    }

    private fun readBounded(stream: java.io.InputStream, maxBytes: Int): String {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            require(output.size() + count <= maxBytes) { "模型响应超过 1 MB，已停止读取" }
            output.write(buffer, 0, count)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    private fun addMessage(who: String, message: String) {
        val isUser = who == "你"
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (isUser) Gravity.END else Gravity.START
            setPadding(dp(2), dp(5), dp(2), dp(7))
        }
        row.addView(text(who, 10f, if (isUser) accent else muted, true))
        val bubble = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(primary)
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(if (isUser) Color.rgb(35, 53, 74) else panel)
                cornerRadius = dp(17).toFloat()
            }
        }
        row.addView(bubble, LinearLayout.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.86f).toInt().coerceAtMost(dp(520)), -2
        ))
        messagesView.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(5) })
        messageScroll.post { messageScroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(0, dp(5), 0, dp(5))
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    override fun onDestroy() { worker.shutdownNow(); super.onDestroy() }
}
