package dev.feiyu.faar

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.ByteArrayOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class CollaborationActivity : Activity() {
    companion object {
        private const val MAX_PARTICIPANTS = 6
        private const val MAX_RESPONSE_BYTES = 256 * 1024
    }
    private var bg = Color.BLACK
    private var panel = Color.rgb(18,18,18)
    private var accent = Color.rgb(130,183,245)
    private var muted = Color.rgb(180,180,180)
    private var primary = Color.WHITE
    private fun applyPalette() {
        val p = FaarAppearance.resolve(this)
        bg = p.background; panel = p.surface; accent = p.accent; muted = p.muted; primary = p.text
        FaarAppearance.applyWindow(this, p)
    }
    private val worker = Executors.newFixedThreadPool(MAX_PARTICIPANTS)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var firstRoundTimeout: Runnable? = null
    private var reviewTimeout: Runnable? = null
    private val activeConnections = ConcurrentHashMap.newKeySet<HttpURLConnection>()
    @Volatile private var destroyed = false
    private lateinit var root: LinearLayout
    private lateinit var task: EditText
    private lateinit var rounds: TextView
    private lateinit var runButton: Button
    private val checks = linkedMapOf<String, CheckBox>()
    private val outputs = java.util.concurrent.ConcurrentHashMap<String, String>()
    // The last first-round worker can race with peers observing the completed map;
    // only one worker may schedule the cross-review phase.
    private val reviewStarted = AtomicBoolean(false)

    data class Provider(val id:String,val name:String,val base:String,val model:String,val key:String)

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        applyPalette()
        val scroll=ScrollView(this).apply { setBackgroundColor(bg) }
        root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(22,24,22,34) }
        scroll.addView(root); setContentView(scroll)
        scroll.setOnApplyWindowInsetsListener { view, insets ->
            val safe = if (android.os.Build.VERSION.SDK_INT >= 30) {
                insets.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout())
            } else {
                @Suppress("DEPRECATION")
                android.graphics.Insets.of(insets.systemWindowInsetLeft,insets.systemWindowInsetTop,insets.systemWindowInsetRight,insets.systemWindowInsetBottom)
            }
            view.setPadding(safe.left,safe.top,safe.right,safe.bottom)
            insets
        }
        scroll.requestApplyInsets()
        addText("多 AI 协作室",26f,primary,true)
        addText("第一轮：各模型独立思考。第二轮：阅读其他模型的观点、提出质疑并修订。每个模型都直接调用你已配置的服务。",14f,muted)
        addText("选择至少两个已配置模型",17f,primary,true)
        val prefs=getSharedPreferences("faar_ai_provider_config",MODE_PRIVATE)
        val ids=listOf("deepseek","qwen","baidu","zhipu","moonshot","siliconflow","volcengine","tencent","openai","anthropic","gemini","custom")
        val names=mapOf("deepseek" to "DeepSeek","qwen" to "阿里云 Qwen","baidu" to "百度千帆","zhipu" to "智谱 GLM","moonshot" to "Kimi","siliconflow" to "硅基流动","volcengine" to "火山引擎","tencent" to "腾讯混元","openai" to "OpenAI","anthropic" to "Claude","gemini" to "Gemini","custom" to "自定义服务")
        ids.forEach { id ->
            val base=prefs.getString(id+"_base","") ?: ""
            val model=prefs.getString(id+"_model","") ?: ""
            val key=AiProviderStore.get(this,id)
            if(base.isNotBlank() && model.isNotBlank() && key.isNotBlank()) {
                val cb=CheckBox(this).apply { text="${names[id] ?: id} · $model"; setTextColor(primary); buttonTintList=android.content.res.ColorStateList.valueOf(accent) }
                checks[id]=cb; root.addView(cb)
            }
        }
        if(checks.isEmpty()) addText("还没有可用模型。请先到「AI 接入中心」填写 API 地址、模型 ID 和密钥并保存。",14f,Color.YELLOW)
        addText("讨论主题 / 任务",17f,primary,true)
        task=EditText(this).apply {
            hint="例如：设计一个低成本、可落地的开源工具方案"
            setTextColor(primary); setHintTextColor(muted)
            setBackgroundColor(panel); minLines=4; gravity=android.view.Gravity.TOP
            setPadding(20,16,20,16)
        }
        root.addView(task,LinearLayout.LayoutParams(-1,-2))
        runButton=Button(this).apply {
            text="开始多 AI 讨论"; isAllCaps=false
            backgroundTintList=android.content.res.ColorStateList.valueOf(accent)
            setTextColor(primary); setOnClickListener { startDiscussion() }
        }
        root.addView(runButton,LinearLayout.LayoutParams(-1,-2))
        rounds=addText("讨论结果会显示在这里。API 调用会产生相应服务商费用。",13f,muted)
        addButton("返回 FAAR",Color.rgb(54,73,105)) { finish() }
    }

    private fun startDiscussion() {
        val prompt=task.text.toString().trim()
        val selected=checks.filterValues { it.isChecked }.keys.toList()
        if(prompt.isBlank()) { toast("请先填写讨论主题"); return }
        if(prompt.length>20_000) { toast("单次讨论最多 20,000 个字符，请分段提交"); return }
        if(selected.size<2) { toast("至少选择两个已配置模型"); return }
        if(selected.size>MAX_PARTICIPANTS) { toast("单次最多选择 $MAX_PARTICIPANTS 个模型，避免并发费用失控"); return }
        runButton.isEnabled=false
        firstRoundTimeout?.let(mainHandler::removeCallbacks)
        reviewTimeout?.let(mainHandler::removeCallbacks)
        rounds.text="第一轮：各 AI 正在独立分析……"
        outputs.clear()
        reviewStarted.set(false)
        val firstTimeout = Runnable {
            activeConnections.toList().forEach { try { it.disconnect() } catch (_: Exception) { } }
            selected.forEach { id ->
                if (outputs.putIfAbsent(id, "调用超时：120 秒内未返回，已跳过此模型。") == null) {
                    try { AuditLog.record(this, "多 AI 协作", "第一轮模型任务", "TIMED_OUT", "provider=$id; deadline=120s") } catch (_: Exception) { }
                }
            }
            if (reviewStarted.compareAndSet(false, true)) beginReview(selected, prompt)
        }
        firstRoundTimeout = firstTimeout
        mainHandler.postDelayed(firstTimeout, 120_000L)
        selected.forEach { id ->
            worker.execute {
                val result=try { callModel(provider(id), CollaborationEvidence.firstRoundPrompt(prompt)) }
                    catch(e:Exception) { "调用失败：${e.message ?: "未知错误"}" }
                val normalized = if (result.startsWith("调用失败：")) result else CollaborationEvidence.normalizeResponse(result)
                // Publish the final normalized value atomically. Publishing raw output
                // first allowed the last worker to trigger cross-review before this
                // worker replaced it with the normalized handoff.
                val accepted = outputs.putIfAbsent(id, normalized) == null
                if (accepted) {
                    try { AuditLog.record(this, "多 AI 协作", "第一轮模型任务", if (result.startsWith("调用失败：")) "FAILED" else "COMPLETED", "provider=$id") } catch (_: Exception) { }
                }
                if (accepted) runOnUiThread {
                    if (!destroyed && !isFinishing && !isDestroyed) {
                        rounds.text="第一轮进度：${outputs.size}/${selected.size}\n"+outputs.entries.joinToString("\n\n") { (k,v) -> "【${providerName(k)}】\n$v" }
                    }
                }
                if(outputs.size==selected.size && !destroyed && reviewStarted.compareAndSet(false,true)) beginReview(selected,prompt)
            }
        }
    }

    private fun beginReview(selected:List<String>,prompt:String) {
        if (destroyed || isFinishing || isDestroyed) return
        firstRoundTimeout?.let(mainHandler::removeCallbacks)
        firstRoundTimeout = null
        val first=outputs.toMap()
        val usable=first.filterValues { !it.startsWith("调用失败：") && !it.startsWith("调用超时：") }
        if(usable.size<2) {
            runOnUiThread { if (!destroyed && !isFinishing && !isDestroyed) { runButton.isEnabled=true; rounds.text="可用回答不足两个，无法进行交叉讨论。\n\n"+render(first); AuditLog.record(this, "多 AI 协作", "交叉讨论", "FAILED", "可用模型不足两个") } }
            return
        }
        runOnUiThread { if (!destroyed && !isFinishing && !isDestroyed) rounds.text="第二轮：AI 正在阅读彼此观点、互相质疑并修订……\n\n"+render(first) }
        val reviews=java.util.concurrent.ConcurrentHashMap<String,String>()
        val reviewFinished = AtomicBoolean(false)
        val reviewParticipants = selected.filter { usable.containsKey(it) }
        val reviewDeadline = Runnable {
            activeConnections.toList().forEach { try { it.disconnect() } catch (_: Exception) { } }
            reviewParticipants.forEach { id ->
                if (reviews.putIfAbsent(id, "复核超时：120 秒内未返回，已跳过此模型。") == null) {
                    try { AuditLog.record(this, "多 AI 协作", "第二轮模型任务", "TIMED_OUT", "provider=$id; deadline=120s") } catch (_: Exception) { }
                }
            }
            if (reviews.size == reviewParticipants.size && reviewFinished.compareAndSet(false, true)) {
                mainHandler.post {
                    if (!destroyed && !isFinishing && !isDestroyed) {
                        rounds.text="讨论完成 · 第一轮独立观点\n\n"+render(first)+"\n\n第二轮 · 交叉质疑与修订\n\n"+render(reviews)
                        AuditLog.record(this, "多 AI 协作", "交叉讨论", "PARTIAL", "复核阶段达到 120 秒期限，未完成模型已跳过")
                        runButton.isEnabled=true
                    }
                }
            }
        }
        reviewTimeout = reviewDeadline
        mainHandler.postDelayed(reviewDeadline, 120_000L)
        reviewParticipants.forEach { id ->
            worker.execute {
                val others=usable.filterKeys { it!=id }.entries.joinToString("\n\n") { "【${providerName(it.key)}】\n${it.value}" }
                val reviewPrompt=CollaborationEvidence.reviewPrompt(prompt, others)
                val result=try { callModel(provider(id),reviewPrompt) } catch(e:Exception) { "交叉讨论失败：${e.message ?: "未知错误"}" }
                val handoff = if (result.startsWith("交叉讨论失败：")) result else CollaborationEvidence.normalizeResponse(result)
                val accepted = reviews.putIfAbsent(id, handoff) == null
                if (accepted) try { AuditLog.record(this, "多 AI 协作", "第二轮模型任务", if (result.startsWith("交叉讨论失败：")) "FAILED" else "COMPLETED", "provider=$id") } catch (_: Exception) { }
                if(accepted && reviews.size==reviewParticipants.size && reviewFinished.compareAndSet(false,true)) {
                    mainHandler.removeCallbacks(reviewDeadline)
                    reviewTimeout = null
                    runOnUiThread {
                        if (!destroyed && !isFinishing && !isDestroyed) {
                            rounds.text="讨论完成 · 第一轮独立观点\n\n"+render(first)+"\n\n第二轮 · 交叉质疑与修订\n\n"+render(reviews)
                            AuditLog.record(this, "多 AI 协作", "交叉讨论", "COMPLETED", "参与模型=${selected.size}; 可用模型=${usable.size}; 复核完成=${reviews.size}")
                            runButton.isEnabled=true
                        }
                    }
                }
            }
        }
    }

    private fun provider(id:String):Provider {
        val p=getSharedPreferences("faar_ai_provider_config",MODE_PRIVATE)
        return Provider(id,providerName(id),p.getString(id+"_base","") ?: "",p.getString(id+"_model","") ?: "",AiProviderStore.get(this,id))
    }
    private fun providerName(id:String)=mapOf("deepseek" to "DeepSeek","qwen" to "Qwen","baidu" to "百度千帆","zhipu" to "GLM","moonshot" to "Kimi","siliconflow" to "SiliconFlow","volcengine" to "火山引擎","tencent" to "腾讯混元","openai" to "OpenAI","gemini" to "Gemini","custom" to "自定义模型")[id] ?: id

    private fun callModel(p:Provider,prompt:String):String {
        if (destroyed || isFinishing || isDestroyed || Thread.currentThread().isInterrupted) {
            throw InterruptedException("Collaboration cancelled")
        }
        val parsedBase=try { URL(p.base.trim()) } catch (_:Exception) { throw IllegalArgumentException("API 地址无效") }
        val secure=parsedBase.protocol=="https"
        val localHttp=parsedBase.protocol=="http" && parsedBase.host in setOf("localhost","127.0.0.1")
        require(secure || localHttp) { "远程 AI 服务必须使用 HTTPS；仅允许 localhost 使用 HTTP。" }
        require(parsedBase.host.isNotBlank() && parsedBase.userInfo==null && parsedBase.query==null && parsedBase.ref==null) {
            "API 地址只能填写基础地址，不能包含用户名、密码、查询参数或片段。"
        }
        require(p.model.isNotBlank() && p.key.isNotBlank()) { "请先填写模型 ID 并保存 API Key。" }
        val anthropic = p.id == "anthropic"
        val gemini = p.id == "gemini"
        val endpoint = when {
            anthropic -> URL(p.base.trim().trimEnd('/') + "/messages")
            gemini -> GeminiApi.endpoint(p.base, p.model)
            else -> URL(p.base.trim().trimEnd('/') + "/chat/completions")
        }
        val conn=(endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod="POST"; connectTimeout=20000; readTimeout=90000; doOutput=true; instanceFollowRedirects=false
            setRequestProperty("Content-Type","application/json")
            when {
                anthropic -> {
                    setRequestProperty("x-api-key", p.key)
                    setRequestProperty("anthropic-version", "2023-06-01")
                }
                gemini -> setRequestProperty("x-goog-api-key", p.key)
                else -> setRequestProperty("Authorization","Bearer ${p.key}")
            }
        }
        activeConnections.add(conn)
        if (destroyed || isFinishing || isDestroyed || Thread.currentThread().isInterrupted) {
            activeConnections.remove(conn)
            conn.disconnect()
            throw InterruptedException("Collaboration cancelled")
        }
        val body = when {
            anthropic -> JSONObject()
                .put("model", p.model)
                .put("max_tokens", 1024)
                .put("system", "你是 FAAR 多 AI 协作团队中的独立专家。请简洁、诚实地分析，不编造证据。")
                .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
            gemini -> JSONObject()
                .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject()
                    .put("text", "你是 FAAR 多 AI 协作团队中的独立专家。请简洁、诚实地分析，不编造证据。")))
                .put("contents", JSONArray().put(JSONObject().put("role", "user")
                    .put("parts", GeminiApi.contentParts(prompt))))
                .put("generationConfig", JSONObject().put("maxOutputTokens", 1024))
            else -> JSONObject().put("model",p.model).put("max_tokens",1024).put("messages",JSONArray()
                .put(JSONObject().put("role","system").put("content","你是 FAAR 多 AI 协作团队中的独立专家。请简洁、诚实地分析，不编造证据。"))
                .put(JSONObject().put("role","user").put("content",prompt)))
        }
        return try {
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code=conn.responseCode
            val stream=if(code in 200..299) conn.inputStream else conn.errorStream
                ?: throw IllegalStateException("服务商没有返回错误详情")
            val response=readBounded(stream,MAX_RESPONSE_BYTES)
            if(code !in 200..299) throw IllegalStateException("HTTP $code："+response.take(500))
            val parsed = JSONObject(response)
            if (gemini) {
                GeminiApi.text(GeminiApi.candidateContent(parsed))
            } else if (anthropic) {
                val blocks = parsed.optJSONArray("content") ?: JSONArray()
                buildString {
                    for (index in 0 until blocks.length()) {
                        val block = blocks.optJSONObject(index) ?: continue
                        if (block.optString("type") == "text") {
                            val value = block.optString("text")
                            if (value.isNotBlank()) {
                                if (isNotEmpty()) append('\n')
                                append(value)
                            }
                        }
                    }
                }.ifBlank { "（模型未返回文本）" }
            } else {
                parsed.getJSONArray("choices").getJSONObject(0).getJSONObject("message")
                    .optString("content","（模型未返回文本）")
            }
        } finally {
            activeConnections.remove(conn)
            conn.disconnect()
        }
    }

    private fun readBounded(stream: java.io.InputStream, maxBytes: Int): String {
        val output=ByteArrayOutputStream()
        val buffer=ByteArray(8192)
        while(true) {
            val count=stream.read(buffer)
            if(count<0) break
            require(output.size()+count<=maxBytes) { "模型响应超过 ${maxBytes / 1024} KB，已停止读取" }
            output.write(buffer,0,count)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    private fun render(map:Map<String,String>)=map.entries.joinToString("\n\n") { (k,v) -> "【${providerName(k)}】\n$v" }
    private fun addText(value:String,size:Float,color:Int,bold:Boolean=false)=TextView(this).apply {
        text=value; textSize=size; setTextColor(color); if(bold) setTypeface(typeface,android.graphics.Typeface.BOLD)
        setPadding(0,10,0,10); root.addView(this)
    }
    private fun addButton(value:String,color:Int,action:()->Unit) {
        val b=Button(this).apply { text=value; isAllCaps=false; textSize=14f; setTextColor(primary); background=android.graphics.drawable.GradientDrawable().apply { setColor(color); cornerRadius=14f * resources.displayMetrics.density }; setOnClickListener { action() } }
        root.addView(b,LinearLayout.LayoutParams(-1,-2))
    }
    private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
    override fun onDestroy() {
        destroyed=true
        firstRoundTimeout?.let(mainHandler::removeCallbacks)
        reviewTimeout?.let(mainHandler::removeCallbacks)
        firstRoundTimeout = null
        reviewTimeout = null
        activeConnections.toList().forEach { it.disconnect() }
        activeConnections.clear()
        worker.shutdownNow()
        super.onDestroy()
    }
}
