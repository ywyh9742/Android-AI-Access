package dev.feiyu.faar

import android.app.Activity
import android.content.Intent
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
import java.util.UUID

class CollaborationActivity : Activity() {
    companion object {
        private const val MAX_PARTICIPANTS = 6
        private const val MAX_RESPONSE_BYTES = 256 * 1024
        private const val FIRST_IN_FLIGHT = "调用进行中："
        private const val FIRST_UNKNOWN = "调用结果未知：进程在请求期间中断，服务商可能已处理并计费；未自动重放。检查用量后请手动发起新协作。"
        private const val FIRST_TIMEOUT = "调用结果未知：超过 120 秒未返回，服务商可能已处理并计费；未自动重放。检查用量后请手动发起新协作。"
        private const val REVIEW_IN_FLIGHT = "复核进行中："
        private const val REVIEW_UNKNOWN = "复核结果未知：进程在请求期间中断，服务商可能已处理并计费；未自动重放。"
        private const val REVIEW_TIMEOUT = "复核结果未知：超过 120 秒未返回，服务商可能已处理并计费；未自动重放。"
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
    private val activeConnections = ConcurrentHashMap<String, HttpURLConnection>()
    @Volatile private var destroyed = false
    private lateinit var root: LinearLayout
    private lateinit var task: EditText
    private lateinit var rounds: TextView
    private lateinit var runButton: Button
    private val checks = linkedMapOf<String, CheckBox>()
    private val outputs = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val reviewOutputs = java.util.concurrent.ConcurrentHashMap<String, String>()
    @Volatile private var activeSessionId: String? = null
    @Volatile private var activePrompt: String = ""
    @Volatile private var activeSelected: List<String> = emptyList()
    @Volatile private var activeStage: String = "IDLE"
    // The last first-round worker can race with peers observing the completed map;
    // only one worker may schedule the cross-review phase.
    private val reviewStarted = AtomicBoolean(false)

    data class Provider(val id:String,val name:String,val base:String,val model:String,val key:String)

    private fun isInFlight(value: String): Boolean =
        value.startsWith(FIRST_IN_FLIGHT) || value.startsWith(REVIEW_IN_FLIGHT)

    private fun isUnusableResponse(value: String): Boolean =
        value.startsWith("调用失败：") || value.startsWith("调用超时：") ||
            value.startsWith("调用结果未知：") || value.startsWith("调用进行中：") ||
            value.startsWith("交叉讨论失败：") || value.startsWith("复核超时：") ||
            value.startsWith("复核结果未知：") || value.startsWith("复核进行中：")

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        applyPalette()
        FaarAppearance.applyDisplayPreferences(this)
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val gutter=dp(FaarAppearance.horizontalGutterDp(this))
        val compactHeight=FaarAppearance.isCompactHeight(this)
        val maxWidth=FaarAppearance.contentMaxWidthDp(this)
        val scroll=ScrollView(this).apply { setBackgroundColor(bg); isFillViewport=true; clipToPadding=false }
        root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(gutter,dp(if(compactHeight) 12 else 20),gutter,dp(if(compactHeight) 16 else 28)) }
        val rootWidth=if(maxWidth==Int.MAX_VALUE) -1 else dp(maxWidth)
        scroll.addView(root,android.widget.FrameLayout.LayoutParams(rootWidth,-2).apply { if(rootWidth>0) gravity=android.view.Gravity.CENTER_HORIZONTAL })
        setContentView(scroll)
        scroll.setOnApplyWindowInsetsListener { view, insets ->
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                val safe = insets.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout())
                view.setPadding(safe.left,safe.top,safe.right,safe.bottom)
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(insets.systemWindowInsetLeft,insets.systemWindowInsetTop,insets.systemWindowInsetRight,insets.systemWindowInsetBottom)
            }
            insets
        }
        scroll.requestApplyInsets()
        addText("模型交叉验证",26f,primary,true)
        addText("第一轮：各模型独立思考。第二轮：阅读其他模型的观点、提出质疑并修订。每个模型都直接调用你已配置的服务。",14f,muted)
        addText("选择至少两个已配置模型",17f,primary,true)
        val prefs=getSharedPreferences("faar_ai_provider_config",MODE_PRIVATE)
        val ids=listOf("deepseek","qwen","baidu","zhipu","moonshot","siliconflow","volcengine","tencent","openai","anthropic","gemini","custom")
        val names=mapOf("deepseek" to "DeepSeek","qwen" to "阿里云 Qwen","baidu" to "百度千帆","zhipu" to "智谱 GLM","moonshot" to "Kimi","siliconflow" to "硅基流动","volcengine" to "火山引擎","tencent" to "腾讯混元","openai" to "OpenAI","anthropic" to "Claude","gemini" to "Gemini","custom" to "自定义服务")
        ids.forEach { id ->
            val base=prefs.getString(id+"_base","") ?: ""
            val model=prefs.getString(id+"_model","") ?: ""
            val key=AiProviderStore.get(this,id)
            if(base.isNotBlank() && model.isNotBlank() && (key.isNotBlank() || AiProviderPolicy.allowsEmptyApiKey(id, base))) {
                val cb=CheckBox(this).apply {
                    text="${names[id] ?: id} · $model"
                    textSize=14f
                    setTextColor(primary)
                    buttonTintList=android.content.res.ColorStateList.valueOf(accent)
                    minHeight=dp(48)
                    setPadding(dp(8),dp(6),dp(8),dp(6))
                }
                checks[id]=cb
                root.addView(cb,LinearLayout.LayoutParams(-1,-2))
            }
        }
        if(checks.size < 2) {
            val message = if (checks.isEmpty()) {
                "还没有可用模型。请先配置服务商、API 地址、模型 ID 和密钥。"
            } else {
                "目前只有 ${checks.size} 个可用模型；多 AI 协作至少需要 2 个。请再配置一个模型。"
            }
            addText(message,14f,Color.YELLOW)
            addButton("前往 AI 接入添加模型",accent) {
                startActivity(Intent(this,MainActivity::class.java).putExtra("open_ai_center",true))
            }
        }
        addText("费用提示：每个选中的模型都会发起多轮 API 请求，可能产生服务商费用；开始前请确认模型价格与账户余额。",12f,muted)
        addText("讨论主题 / 任务",19f,primary,true)
        task=EditText(this).apply {
            hint="例如：设计一个低成本、可落地的开源工具方案"
            textSize=14f
            setTextColor(primary); setHintTextColor(muted)
            background=FaarAppearance.artSurface(this@CollaborationActivity,panel,14,accent)
            minLines=4; minHeight=dp(120); gravity=android.view.Gravity.TOP or android.view.Gravity.START
            setPadding(dp(16),dp(14),dp(16),dp(14))
        }
        root.addView(task,LinearLayout.LayoutParams(-1,-2))
        runButton=Button(this).apply {
            text="开始多 AI 讨论"; isAllCaps=false
            minHeight=dp(48)
            setPadding(dp(14),dp(8),dp(14),dp(8))
            backgroundTintList=android.content.res.ColorStateList.valueOf(accent)
            setTextColor(FaarAppearance.contentColorFor(accent)); setOnClickListener { startDiscussion() }
        }
        root.addView(runButton,LinearLayout.LayoutParams(-1,-2))
        rounds=addText("讨论结果会显示在这里。API 调用会产生相应服务商费用。中断后可从本机加密检查点继续未完成模型。",13f,muted)
        addButton("恢复上次验证",accent) { restoreLastSession() }
        addButton("返回 FAAR",accent) { finish() }
        FaarAppearance.animatePageEntrance(root)
        FaarAppearance.applyRoundedClipping(root)
        FaarAppearance.applyThemeInteractions(root)
        FaarAppearance.applyTextContrast(root, bg)
    }

    override fun onResume() {
        super.onResume()
        applyPalette()
        FaarAppearance.applyDisplayPreferences(this)
    }

    private fun startDiscussion() {
        val prompt = task.text.toString().trim()
        val selected = checks.filterValues { it.isChecked }.keys.toList()
        if (prompt.isBlank()) { toast("请先填写讨论主题"); return }
        if (prompt.length > 20_000) { toast("单次讨论最多 20,000 个字符，请分段提交"); return }
        if (selected.size < 2) { toast("至少选择两个已配置模型"); return }
        if (selected.size > MAX_PARTICIPANTS) { toast("单次最多选择 $MAX_PARTICIPANTS 个模型，避免并发费用失控"); return }

        val previousSessionId = activeSessionId
        activeSessionId = UUID.randomUUID().toString()
        if (previousSessionId != null) cancelSessionConnections(previousSessionId)
        activePrompt = prompt
        activeSelected = selected
        activeStage = "FIRST_ROUND"
        outputs.clear()
        reviewOutputs.clear()
        reviewStarted.set(false)
        firstRoundTimeout?.let(mainHandler::removeCallbacks)
        reviewTimeout?.let(mainHandler::removeCallbacks)
        persistSession()
        launchFirstRound(selected, prompt)
    }

    private fun launchFirstRound(selected: List<String>, prompt: String) {
        if (destroyed || isFinishing || isDestroyed) return
        runButton.isEnabled = false
        val pending = selected.filterNot { outputs.containsKey(it) }
        val callSessionId = activeSessionId ?: return
        val inFlightMarker = FIRST_IN_FLIGHT + callSessionId
        rounds.text = "第一轮：各 AI 正在独立分析……\n已恢复 ${outputs.size}/${selected.size} 个已保存结果。"
        if (pending.isEmpty()) {
            if (reviewStarted.compareAndSet(false, true)) beginReview(selected, prompt)
            return
        }
        val firstTimeout = Runnable {
            if (activeSessionId != callSessionId) return@Runnable
            pending.forEach { id ->
                if (outputs.replace(id, inFlightMarker, FIRST_TIMEOUT)) {
                    try { AuditLog.record(this, "模型交叉验证", "第一轮模型任务", "UNKNOWN_OUTCOME", "provider=$id; deadline=120s; no automatic replay") } catch (_: Exception) { }
                }
                cancelRequestConnection(callSessionId, "first", id)
            }
            persistSession()
            if (reviewStarted.compareAndSet(false, true)) beginReview(selected, prompt)
        }
        firstRoundTimeout = firstTimeout
        mainHandler.postDelayed(firstTimeout, 120_000L)

        pending.forEach { id -> outputs.putIfAbsent(id, inFlightMarker) }
        if (pending.isNotEmpty()) persistSession()
        pending.forEach { id ->
            worker.execute {
                val result = try { callModel(provider(id), CollaborationEvidence.firstRoundPrompt(prompt), callSessionId, "first", id) }
                    catch (e: Exception) { if (e is java.io.IOException) "调用失败：" + AiRequestFailureClassifier.networkMessage(e) else "调用失败：${e.message ?: "未知错误"}" }
                val normalized = if (result.startsWith("调用失败：")) result else CollaborationEvidence.normalizeResponse(result)
                val accepted = outputs.replace(id, inFlightMarker, normalized)
                if (accepted && !destroyed && activeSessionId == callSessionId) {
                    try { AuditLog.record(this, "模型交叉验证", "第一轮模型任务", if (result.contains("timed out", ignoreCase = true)) "TIMED_OUT" else if (result.startsWith("调用失败：") || result.startsWith("交叉讨论失败：")) "FAILED" else "COMPLETED", "provider=$id") } catch (_: Exception) { }
                    persistSession()
                }
                if (accepted && activeSessionId == callSessionId) runOnUiThread {
                    if (!destroyed && !isFinishing && !isDestroyed) {
                        rounds.text = "第一轮进度：${outputs.size}/${selected.size}\n" +
                            outputs.entries.joinToString("\n\n") { (key, value) -> "【${providerName(key)}】\n$value" }
                    }
                }
                if (selected.all { providerId -> outputs[providerId]?.let { !isInFlight(it) } == true } && !destroyed && activeSessionId == callSessionId && reviewStarted.compareAndSet(false, true)) {
                    beginReview(selected, prompt)
                }
            }
        }
    }

    private fun beginReview(selected: List<String>, prompt: String) {
        if (destroyed || isFinishing || isDestroyed) return
        firstRoundTimeout?.let(mainHandler::removeCallbacks)
        firstRoundTimeout = null
        activeStage = "SECOND_ROUND"
        persistSession()
        val first = outputs.toMap()
        val usable = first.filterValues { !isUnusableResponse(it) }
        if (usable.size < 2) {
            activeStage = "COMPLETED"
            persistSession()
            runOnUiThread {
                if (!destroyed && !isFinishing && !isDestroyed) {
                    runButton.isEnabled = true
                    rounds.text = "可用回答不足两个，无法进行交叉讨论。\n\n" + render(first)
                    AuditLog.record(this, "模型交叉验证", "交叉讨论", "FAILED", "可用模型不足两个")
                }
            }
            return
        }
        val reviewParticipants = selected.filter { usable.containsKey(it) }
        val callSessionId = activeSessionId ?: return
        val reviewInFlightMarker = REVIEW_IN_FLIGHT + callSessionId
        val pending = reviewParticipants.filterNot { reviewOutputs.containsKey(it) }
        if (pending.isEmpty()) {
            finishReview(first, usable.size, reviewParticipants)
            return
        }
        runOnUiThread {
            if (!destroyed && !isFinishing && !isDestroyed) {
                rounds.text = "第二轮：AI 正在阅读彼此观点、互相质疑并修订……\n\n" + render(first) +
                    if (reviewOutputs.isEmpty()) "" else "\n\n已恢复的第二轮结果\n\n" + render(reviewOutputs)
            }
        }
        val reviewFinished = AtomicBoolean(false)
        val reviewDeadline = Runnable {
            if (activeSessionId != callSessionId) return@Runnable
            pending.forEach { id ->
                if (reviewOutputs.replace(id, reviewInFlightMarker, REVIEW_TIMEOUT)) {
                    try { AuditLog.record(this, "模型交叉验证", "第二轮模型任务", "UNKNOWN_OUTCOME", "provider=$id; deadline=120s; no automatic replay") } catch (_: Exception) { }
                }
                cancelRequestConnection(callSessionId, "review", id)
            }
            persistSession()
            if (reviewParticipants.all { providerId -> reviewOutputs[providerId]?.let { !isInFlight(it) } == true } && reviewFinished.compareAndSet(false, true)) {
                finishReview(first, usable.size, reviewParticipants, partial = true)
            }
        }
        reviewTimeout = reviewDeadline
        mainHandler.postDelayed(reviewDeadline, 120_000L)
        pending.forEach { id -> reviewOutputs.putIfAbsent(id, reviewInFlightMarker) }
        if (pending.isNotEmpty()) persistSession()
        pending.forEach { id ->
            worker.execute {
                val others = usable.filterKeys { it != id }.entries.joinToString("\n\n") {
                    "【${providerName(it.key)}】\n${it.value}"
                }
                val reviewPrompt = CollaborationEvidence.reviewPrompt(prompt, others)
                val result = try { callModel(provider(id), reviewPrompt, callSessionId, "review", id) }
                    catch (e: Exception) { if (e is java.io.IOException) "交叉讨论失败：" + AiRequestFailureClassifier.networkMessage(e) else "交叉讨论失败：${e.message ?: "未知错误"}" }
                val handoff = if (result.startsWith("交叉讨论失败：")) result else CollaborationEvidence.normalizeResponse(result)
                val accepted = reviewOutputs.replace(id, reviewInFlightMarker, handoff)
                if (accepted && !destroyed && activeSessionId == callSessionId) {
                    try { AuditLog.record(this, "模型交叉验证", "第二轮模型任务", if (result.contains("timed out", ignoreCase = true)) "TIMED_OUT" else if (result.startsWith("交叉讨论失败：")) "FAILED" else "COMPLETED", "provider=$id") } catch (_: Exception) { }
                    persistSession()
                }
                if (accepted && activeSessionId == callSessionId && reviewParticipants.all { providerId -> reviewOutputs[providerId]?.let { !isInFlight(it) } == true } &&
                    reviewFinished.compareAndSet(false, true)) {
                    finishReview(first, usable.size, reviewParticipants)
                }
            }
        }
    }

    private fun finishReview(
        first: Map<String, String>,
        usableCount: Int,
        participants: List<String>,
        partial: Boolean = false
    ) {
        val hasIncomplete = partial || first.values.any { isUnusableResponse(it) } ||
            participants.any { id -> reviewOutputs[id]?.let { isUnusableResponse(it) } != false }
        reviewTimeout?.let(mainHandler::removeCallbacks)
        reviewTimeout = null
        activeStage = "COMPLETED"
        persistSession()
        runOnUiThread {
            if (!destroyed && !isFinishing && !isDestroyed) {
                rounds.text = (if (hasIncomplete) "讨论结束 · 存在失败或结果未知的模型（未自动重放）" else "讨论完成") +
                    " · 第一轮独立观点\n\n" + render(first) +
                    "\n\n第二轮 · 交叉质疑与修订\n\n" + render(reviewOutputs)
                AuditLog.record(
                    this, "模型交叉验证", "交叉讨论",
                    if (hasIncomplete) "PARTIAL" else "COMPLETED",
                    "参与模型=${activeSelected.size}; 可用模型=$usableCount; 复核完成=${participants.size}"
                )
                runButton.isEnabled = true
            }
        }
    }

    private fun persistSession() {
        val sessionId = activeSessionId ?: return
        if (activePrompt.isBlank() || activeSelected.size !in 2..MAX_PARTICIPANTS ||
            activeStage !in setOf("FIRST_ROUND", "SECOND_ROUND", "COMPLETED")) return
        try {
            CollaborationSessionStore.save(this, CollaborationSessionSnapshot(
                sessionId = sessionId,
                prompt = activePrompt,
                selectedProviders = activeSelected,
                firstRound = outputs.toMap(),
                secondRound = reviewOutputs.toMap(),
                stage = activeStage,
                updatedAtEpochMs = System.currentTimeMillis()
            ))
        } catch (error: Exception) {
            try { AuditLog.record(this, "模型交叉验证", "检查点保存", "FAILED", error.message ?: "encrypted checkpoint unavailable") } catch (_: Exception) { }
        }
    }

    private fun restoreLastSession() {
        if (!runButton.isEnabled) {
            toast("当前验证仍在运行，请结束后再恢复其他检查点。")
            return
        }
        val saved = CollaborationSessionStore.load(this)
        if (saved == null) {
            toast("没有可恢复的本机验证记录。")
            return
        }
        activeSessionId = saved.sessionId
        activePrompt = saved.prompt
        activeSelected = saved.selectedProviders
        activeStage = saved.stage
        outputs.clear()
        outputs.putAll(saved.firstRound)
        reviewOutputs.clear()
        reviewOutputs.putAll(saved.secondRound)
        var interruptedCalls = false
        outputs.entries.toList().forEach { entry ->
            if (entry.value.startsWith(FIRST_IN_FLIGHT)) { outputs[entry.key] = FIRST_UNKNOWN; interruptedCalls = true }
        }
        reviewOutputs.entries.toList().forEach { entry ->
            if (entry.value.startsWith(REVIEW_IN_FLIGHT)) { reviewOutputs[entry.key] = REVIEW_UNKNOWN; interruptedCalls = true }
        }
        if (interruptedCalls) persistSession()
        task.setText(saved.prompt)
        checks.forEach { (id, check) -> check.isChecked = id in saved.selectedProviders }
        reviewStarted.set(saved.stage != "FIRST_ROUND")
        val ageMinutes = ((System.currentTimeMillis() - saved.updatedAtEpochMs).coerceAtLeast(0L) / 60_000L)
        rounds.text = (if (interruptedCalls) "检测到上次进程中断：未完成请求已标记为结果未知，不会自动重放。\n\n" else "") + "已恢复本机加密协作检查点（约 ${ageMinutes} 分钟前）。\n\n第一轮\n" +
            render(outputs) + if (reviewOutputs.isEmpty()) "" else "\n\n第二轮\n" + render(reviewOutputs)
        if (saved.stage == "COMPLETED") {
            runButton.isEnabled = true
            return
        }
        runButton.isEnabled = false
        if (saved.stage == "FIRST_ROUND") {
            reviewStarted.set(false)
            launchFirstRound(saved.selectedProviders, saved.prompt)
        } else {
            reviewStarted.set(true)
            beginReview(saved.selectedProviders, saved.prompt)
        }
    }

    private fun buildConnectionKey(sessionId:String,phase:String,providerId:String) = "$sessionId|$phase|$providerId"

    private fun isRequestActive(sessionId:String,phase:String,providerId:String):Boolean {
        if (destroyed || isFinishing || isDestroyed || activeSessionId != sessionId) return false
        val marker = if (phase == "first") outputs[providerId] else if (phase == "review") reviewOutputs[providerId] else null
        val expected = if (phase == "first") FIRST_IN_FLIGHT + sessionId else REVIEW_IN_FLIGHT + sessionId
        return marker == expected
    }

    private fun cancelRequestConnection(sessionId:String,phase:String,providerId:String) {
        val key = buildConnectionKey(sessionId,phase,providerId)
        activeConnections.remove(key)?.let { try { it.disconnect() } catch (_: Exception) { } }
    }

    private fun cancelSessionConnections(sessionId:String) {
        val prefix = "$sessionId|"
        activeConnections.entries.toList().filter { it.key.startsWith(prefix) }.forEach { entry ->
            if (activeConnections.remove(entry.key,entry.value)) {
                try { entry.value.disconnect() } catch (_: Exception) { }
            }
        }
    }

    private fun provider(id:String):Provider {
        val p=getSharedPreferences("faar_ai_provider_config",MODE_PRIVATE)
        return Provider(id,providerName(id),p.getString(id+"_base","") ?: "",p.getString(id+"_model","") ?: "",AiProviderStore.get(this,id))
    }
    private fun providerName(id:String)=mapOf("deepseek" to "DeepSeek","qwen" to "Qwen","baidu" to "百度千帆","zhipu" to "GLM","moonshot" to "Kimi","siliconflow" to "SiliconFlow","volcengine" to "火山引擎","tencent" to "腾讯混元","openai" to "OpenAI","anthropic" to "Claude","gemini" to "Gemini","custom" to "自定义模型")[id] ?: id

    private fun callModel(p:Provider,prompt:String,sessionId:String,phase:String,providerId:String):String {
        if (!isRequestActive(sessionId, phase, providerId) || Thread.currentThread().isInterrupted) {
            throw InterruptedException("Collaboration cancelled")
        }
        val parsedBase=try { URL(p.base.trim()) } catch (_:Exception) { throw IllegalArgumentException("API 地址无效") }
        val secure=parsedBase.protocol=="https"
        val localHttp=parsedBase.protocol=="http" && parsedBase.host in setOf("localhost","127.0.0.1")
        require(secure || localHttp) { "远程 AI 服务必须使用 HTTPS；仅允许 localhost 使用 HTTP。" }
        require(parsedBase.host.isNotBlank() && parsedBase.userInfo==null && parsedBase.query==null && parsedBase.ref==null) {
            "API 地址只能填写基础地址，不能包含用户名、密码、查询参数或片段。"
        }
        require(p.model.isNotBlank() && (p.key.isNotBlank() || AiProviderPolicy.allowsEmptyApiKey(p.id, p.base))) { "请先填写模型 ID 和 API Key；本机 localhost 自定义兼容服务可留空密钥。" }
        val anthropic = p.id == "anthropic"
        val gemini = p.id == "gemini" && !p.base.trim().trimEnd('/').endsWith("/openai")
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
                else -> if (p.key.isNotBlank()) setRequestProperty("Authorization","Bearer ${p.key}")
            }
        }
        val connectionKey = buildConnectionKey(sessionId, phase, providerId)
        activeConnections[connectionKey] = conn
        if (!isRequestActive(sessionId, phase, providerId) || Thread.currentThread().isInterrupted) {
            activeConnections.remove(connectionKey, conn)
            conn.disconnect()
            throw InterruptedException("Collaboration request expired before dispatch")
        }
        return try {
            val body = when {
            anthropic -> JSONObject()
                .put("model", p.model)
                .put("max_tokens", 1024)
                .put("system", "你是参与交叉验证的独立模型。请针对给定问题独立分析，简洁、诚实地给出依据与不确定性，不编造证据。")
                .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
            gemini -> {
                val systemText = "你是参与交叉验证的独立模型。请针对给定问题独立分析，简洁、诚实地给出依据与不确定性，不编造证据。"
                val systemPart = JSONObject()
                systemPart.put("text", systemText)
                val systemParts = JSONArray()
                systemParts.put(systemPart)
                val systemInstruction = JSONObject()
                systemInstruction.put("parts", systemParts)
                val userPart = JSONObject()
                userPart.put("role", "user")
                userPart.put("parts", GeminiApi.contentParts(prompt))
                val contents = JSONArray()
                contents.put(userPart)
                val request = JSONObject()
                request.put("systemInstruction", systemInstruction)
                request.put("contents", contents)
                request.put("generationConfig", JSONObject().put("maxOutputTokens", 1024))
                request
            }
            else -> JSONObject()
                .put("model", p.model)
                .put("max_tokens", 1024)
                .put(
                    "messages",
                    JSONArray()
                        .put(JSONObject().put("role", "system").put("content", "你是参与交叉验证的独立模型。请针对给定问题独立分析，简洁、诚实地给出依据与不确定性，不编造证据。"))
                        .put(JSONObject().put("role", "user").put("content", prompt))
                )
        }
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code=conn.responseCode
            val stream=if(code in 200..299) conn.inputStream else conn.errorStream
                ?: throw IllegalStateException("服务商没有返回错误详情")
            val response=readBounded(stream,MAX_RESPONSE_BYTES)
            if(code !in 200..299) throw IllegalStateException(AiRequestFailureClassifier.message(code, conn.getHeaderField("Retry-After"), response, p.key))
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
            activeConnections.remove(connectionKey, conn)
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
        text=value; textSize=size; setTextColor(color); typeface=FaarAppearance.typefaceFor(this@CollaborationActivity,bold)
        setPadding(0,dp(8),0,dp(8)); root.addView(this)
    }
    private fun addButton(value:String,color:Int,action:()->Unit) {
        val b=Button(this).apply { text=value; isAllCaps=false; textSize=14f; minHeight=dp(48); setPadding(dp(16),dp(9),dp(16),dp(9)); setTextColor(FaarAppearance.contentColorFor(color)); background=FaarAppearance.artSurface(this@CollaborationActivity,color,15,accent); setOnClickListener { action() } }
        root.addView(b,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(7) })
    }
    private fun dp(value:Int)=(value*resources.displayMetrics.density).toInt()
    private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
    override fun onDestroy() {
        // Mark the screen dead before cancelling work so late callbacks cannot
        // repaint a detached window. Persist first-round progress best-effort.
        destroyed = true
        try { persistSession() } catch (_: Exception) { }
        try { firstRoundTimeout?.let(mainHandler::removeCallbacks) } catch (_: RuntimeException) { }
        try { reviewTimeout?.let(mainHandler::removeCallbacks) } catch (_: RuntimeException) { }
        firstRoundTimeout = null
        reviewTimeout = null
        activeConnections.values.toList().forEach {
            try { it.disconnect() } catch (_: Exception) { }
        }
        activeConnections.clear()
        try { worker.shutdownNow() } catch (_: RuntimeException) { }
        super.onDestroy()
    }
}
