package dev.feiyu.faar
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import java.io.DataInputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity:Activity() {
 private lateinit var root:LinearLayout
 private lateinit var statusText:TextView
 private lateinit var videoText:TextView
 private lateinit var accessText:TextView
 private lateinit var previewImage:ImageView
 private lateinit var previewText:TextView
 private lateinit var pairingTokenText:TextView
 private lateinit var pairingTokenInput:EditText
 private val mainHandler=Handler(Looper.getMainLooper())
 private val previewExecutor=Executors.newSingleThreadExecutor()
 private val previewBusy=AtomicBoolean(false)
 @Volatile private var previewActive=false
 private val previewLoop=object:Runnable {
  override fun run() {
   if(!previewActive) return
   if(ProjectionService.isRunning && previewBusy.compareAndSet(false,true)) {
    previewExecutor.execute {
     try {
      val socket=Socket()
      socket.connect(InetSocketAddress("127.0.0.1",18767),1200)
      socket.soTimeout=1800
      socket.use {
       val input=DataInputStream(it.getInputStream())
       val timestamp=input.readLong()
       val length=input.readInt()
       if(timestamp>0 && length in 1..4*1024*1024) {
        val bytes=ByteArray(length)
        input.readFully(bytes)
        val bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.size)
        if(bitmap!=null && previewActive) mainHandler.post {
         previewImage.setImageBitmap(bitmap)
         previewText.text="实时画面 · "+bitmap.width+" × "+bitmap.height
        }
       }
      }
     } catch(_:Exception) {
      if(previewActive) mainHandler.post { previewText.text="等待首帧解码…" }
     } finally { previewBusy.set(false) }
    }
   } else if(!ProjectionService.isRunning) {
    previewText.text="启动屏幕视频后，这里会显示实时画面。"
   }
   mainHandler.postDelayed(this,1000)
  }
 }
 private val requestCode=4101
 private val agreementVersion="1.0.0"
 private var agreementViewed=false
 private var agreementAccepted=false
 private val bg=Color.rgb(13,18,29); private val panel=Color.rgb(25,33,49)
 private val accent=Color.rgb(104,164,255); private val muted=Color.rgb(166,181,204)
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); window.statusBarColor=bg; window.navigationBarColor=bg; agreementAccepted=hasAcceptedAgreement(); if(agreementAccepted) buildDashboard() else buildAgreementGate() }
 override fun onResume() {
  super.onResume()
  agreementAccepted=hasAcceptedAgreement()
  if(agreementAccepted && ::statusText.isInitialized) refreshStatus()
  if(agreementAccepted) { previewActive=true; mainHandler.post(previewLoop) }
 }
 override fun onPause() {
  previewActive=false
  mainHandler.removeCallbacks(previewLoop)
  super.onPause()
 }
 override fun onDestroy() {
  previewActive=false
  mainHandler.removeCallbacks(previewLoop)
  previewExecutor.shutdownNow()
  super.onDestroy()
 }
 private fun hasAcceptedAgreement():Boolean = getSharedPreferences("faar_legal",Context.MODE_PRIVATE).getString("accepted_version","")==agreementVersion
 private fun newRoot():LinearLayout {
  val scroll=ScrollView(this).apply { setBackgroundColor(bg) }
  root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(22),dp(20),dp(28)) }
  scroll.addView(root); setContentView(scroll); return root
 }
 private fun buildAgreementGate() {
  agreementViewed=false
  newRoot()
  root.addView(label("FAAR",30f,Color.WHITE,true))
  root.addView(label("FEIYU ANDROID AGENT RUNTIME",11f,accent,true))
  card {
   addView(label("欢迎使用 FAAR",21f,Color.WHITE,true))
   addView(label("本软件是面向开发者、研究人员及具备相关技术能力使用者的专业工具，并非面向普通消费者设计。",14f,muted))
   addView(label("首次使用前，请先打开并阅读用户协议。阅读后返回此页面，方可同意并进入软件。",14f,Color.WHITE))
   button("查看用户协议",accent) { buildAgreementDocument() }
   button("同意并继续",Color.rgb(54,73,105),enabled=false) { }
   button("不同意并退出",Color.rgb(75,91,116)) { finish() }
  }
 }
 private fun buildAgreementDocument() {
  newRoot()
  root.addView(label("用户协议与免责声明",23f,Color.WHITE,true))
  root.addView(label("FAAR（Feiyu Android Agent Runtime）是面向开发者、研究人员及具备相关技术能力使用者的专业技术项目。它提供安卓设备屏幕感知、视频传输、设备操作及 AI 接入能力，不是面向普通消费者设计的日常应用。\n\n一、使用者责任\n使用者应自行了解软件功能，并对自己的安装、配置、授权、部署及实际使用行为负责。使用者必须确保其行为符合所在地法律法规、设备所有者授权及相关平台规则。\n\n二、自动化与 AI 风险\nAI 模型可能产生错误判断或不适当的操作指令。使用者应自行评估并监督自动化操作，对通过本软件发起的点击、滑动、输入及其他设备操作负责。请勿在未经监督的情况下将本软件用于可能造成重大损失或不可逆后果的场景。\n\n三、权限与隐私\n屏幕采集及无障碍控制需要使用者主动授予 Android 系统权限。使用者应确保已取得必要授权，并妥善处理屏幕画面、个人信息、凭据及其他数据。配对密钥不得泄露给不可信对象。\n\n四、第三方组件\nAI 模型、连接器、插件及外部服务可能由第三方独立提供和维护。使用者应自行核实来源、许可、权限及安全性。项目发布者不控制第三方组件的行为、服务可用性或其输出结果。\n\n五、软件现状与责任边界\n本项目按现状提供，可能存在错误、中断或与特定设备、系统版本及第三方服务不兼容的情况。项目发布者不对使用者自行部署、修改、组合或超出项目控制范围的使用结果作出保证。适用法律不允许排除或限制的责任不受本条影响。\n\n六、禁止用途\n不得利用本软件侵犯他人隐私、未经授权控制设备、规避安全措施、破坏服务或从事其他违法活动。\n\n继续使用即表示你确认已阅读并理解本协议。若不同意，请退出软件。",14f,Color.WHITE))
  button("我已阅读，返回",accent) { agreementViewed=true; buildAgreementGateAfterReading() }
  button("返回并退出",Color.rgb(75,91,116)) { finish() }
 }
 private fun buildAgreementGateAfterReading() {
  newRoot()
  root.addView(label("FAAR",30f,Color.WHITE,true))
  root.addView(label("FEIYU ANDROID AGENT RUNTIME",11f,accent,true))
  card {
   addView(label("用户协议",20f,Color.WHITE,true))
   addView(label("已打开用户协议。请确认你已阅读并同意全部条款。",14f,muted))
   button("再次查看用户协议",Color.rgb(54,73,105)) { buildAgreementDocument() }
   button("同意并继续",accent) {
    if(agreementViewed) {
     getSharedPreferences("faar_legal",Context.MODE_PRIVATE).edit().putString("accepted_version",agreementVersion).apply()
     agreementAccepted=true
     buildDashboard()
     previewActive=true
     mainHandler.post(previewLoop)
    }
   }
   button("不同意并退出",Color.rgb(75,91,116)) { finish() }
  }
 }
 private fun buildDashboard() {
  val scroll=ScrollView(this).apply { setBackgroundColor(bg) }
  root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(22),dp(20),dp(28)) }
  scroll.addView(root)
  root.addView(label("FAAR",30f,Color.WHITE,true))
  root.addView(label("FEIYU ANDROID AGENT RUNTIME",11f,accent,true))
  card {
   addView(label("AI 接入中心",18f,Color.WHITE,true))
   addView(label("管理模型 API 与 Agent 连接器。优先提供中国大陆可访问的平台，同时保留国际服务和自定义接口。",13f,muted))
   button("打开 AI 接入中心",accent) { buildAiCenter() }
  }
  card {
   addView(label("运行总览",18f,Color.WHITE,true))
   statusText=label("正在读取状态…",13f,muted); addView(statusText)
   videoText=label("",14f,Color.WHITE,true); addView(videoText)
   accessText=label("",14f,Color.WHITE,true); addView(accessText)
  }
  card {
   addView(label("屏幕视频",18f,Color.WHITE,true))
   addView(label("通过 Android 系统授权捕获真实屏幕，编码为 H.264 视频流。",13f,muted))
   button("授权并启动视频",accent) {
    val manager=getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    startActivityForResult(manager.createScreenCaptureIntent(),requestCode)
   }
   button("停止视频与控制桥",Color.rgb(75,91,116)) {
    stopService(Intent(this@MainActivity,ProjectionService::class.java)); refreshStatus()
   }
  }
  card {
   addView(label("实时画面预览",18f,Color.WHITE,true))
   previewImage=ImageView(this@MainActivity).apply {
    setBackgroundColor(Color.BLACK)
    scaleType=ImageView.ScaleType.FIT_CENTER
    adjustViewBounds=true
    maxHeight=dp(420)
   }
   addView(previewImage,LinearLayout.LayoutParams(-1,dp(360)))
   previewText=label("启动屏幕视频后，这里会显示实时画面。",12f,muted)
   addView(previewText)
  }
  card {
   addView(label("触控控制",18f,Color.WHITE,true))
   addView(label("启用无障碍后，配对的本机 AI/DSH 客户端可发送 tap 与 swipe 指令。",13f,muted))
   button("打开无障碍授权设置",accent) { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
  }
  card {
   addView(label("本机连接与配对",18f,Color.WHITE,true))
   addView(label("视频：127.0.0.1:18765 · H.264\n画面帧：127.0.0.1:18767 · JPEG\n指令：127.0.0.1:18766 · JSON Lines",13f,muted))
   addView(label("配对密钥（仅本机显示）",12f,muted,true))
   pairingTokenText=label(PairingStore.token(this@MainActivity),13f,Color.rgb(173,208,255)).apply {
    typeface=Typeface.MONOSPACE
    setTextIsSelectable(true)
   }
   addView(pairingTokenText)
   button("复制配对密钥",Color.rgb(54,73,105)) {
    val clipboard=getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("FAAR pairing token",pairingTokenText.text))
    statusText.text="配对密钥已复制。请在重装前保存好它。"
   }
   addView(label("迁移旧版本配对密钥",12f,muted,true))
   pairingTokenInput=EditText(this@MainActivity).apply {
    hint="粘贴旧版本的 48 位配对密钥"
    isSingleLine=true
    textSize=13f
    setTextColor(Color.WHITE)
    setHintTextColor(muted)
    typeface=Typeface.MONOSPACE
    setSelectAllOnFocus(true)
   }
   addView(pairingTokenInput,LinearLayout.LayoutParams(-1,-2))
   button("导入并保留旧配对",Color.rgb(54,73,105)) {
    val imported=pairingTokenInput.text.toString().trim()
    if(PairingStore.importToken(this@MainActivity,imported)) {
     pairingTokenText.text=imported.lowercase()
     pairingTokenInput.text.clear()
     statusText.text="旧配对密钥已导入，DSH 配置无需更换。"
    } else {
     statusText.text="导入失败：请确认密钥为完整的 48 位十六进制字符。"
    }
   }
   addView(label("安全提示：两个端口只监听 127.0.0.1，不对局域网开放。每条指令都必须携带配对密钥。",12f,muted))
  }
  card {
   addView(label("运行说明",18f,Color.WHITE,true))
   addView(label("无需 Root、ADB、Shizuku 或开发者选项。屏幕捕获每次启动均需系统确认。",13f,muted))
   button("刷新状态",Color.rgb(54,73,105)) { refreshStatus() }
  }
  setContentView(scroll); refreshStatus()
 }

 private data class AiProvider(val id:String,val name:String,val region:String,val baseUrl:String,val model:String,val consoleUrl:String,val protocol:String,val note:String)
 private val aiProviders=listOf(
  AiProvider("deepseek","DeepSeek","中国大陆","https://api.deepseek.com","deepseek-flash","https://platform.deepseek.com/api_keys","OpenAI 兼容","官方 API；模型名称和可用性以控制台为准。"),
  AiProvider("qwen","阿里云百炼 / Qwen","中国大陆","https://dashscope.aliyuncs.com/compatible-mode/v1","qwen-plus","https://bailian.console.aliyun.com/","OpenAI 兼容","北京地域 API Key 与国际地域 Key 不通用。"),
  AiProvider("zhipu","智谱 BigModel / GLM","中国大陆","https://open.bigmodel.cn/api/paas/v4","glm-4.5-flash","https://open.bigmodel.cn/","OpenAI 兼容","以智谱控制台当前开放的模型 ID 为准。"),
  AiProvider("moonshot","月之暗面 / Kimi","中国大陆","https://api.moonshot.cn/v1","moonshot-v1-8k","https://platform.moonshot.cn/","OpenAI 兼容","大陆站与国际站账号、端点可能不同。"),
  AiProvider("siliconflow","硅基流动 SiliconFlow","中国大陆","https://api.siliconflow.cn/v1","","https://cloud.siliconflow.cn/","OpenAI 兼容","模型 ID 从控制台模型广场复制。"),
  AiProvider("volcengine","火山引擎方舟 / 豆包","中国大陆","https://ark.cn-beijing.volces.com/api/v3","","https://console.volcengine.com/ark","OpenAI 兼容","通常需要填写控制台创建的推理接入点 ID 作为模型名。"),
  AiProvider("baidu","百度智能云千帆","中国大陆","","","https://qianfan.baidubce.com/","平台专用 / 兼容接口","不同模型和接口版本可能使用不同鉴权方式，暂需按控制台填写完整端点。"),
  AiProvider("tencent","腾讯混元","中国大陆","","","https://console.cloud.tencent.com/hunyuan","平台专用 API","签名鉴权与 OpenAI 兼容接口并存，具体以产品控制台为准。"),
  AiProvider("openai","OpenAI API","国际服务","https://api.openai.com/v1","gpt-4.1-mini","https://platform.openai.com/api-keys","OpenAI 兼容","需要服务所在地支持访问；不保证中国大陆网络可直连。"),
  AiProvider("anthropic","Anthropic API / Claude","国际服务","https://api.anthropic.com/v1","","https://console.anthropic.com/","Anthropic Messages","使用独立协议，不能直接当作 OpenAI Chat Completions。"),
  AiProvider("gemini","Google AI Studio / Gemini","国际服务","https://generativelanguage.googleapis.com/v1beta/openai/","gemini-2.5-flash","https://aistudio.google.com/apikey","OpenAI 兼容层","Google 服务在中国大陆可能无法直接访问。"),
  AiProvider("custom","自定义 OpenAI 兼容服务","自定义","https://your-endpoint.example/v1","","","OpenAI 兼容","可填写本地模型服务、企业网关或其他兼容端点。")
 )
 private fun buildAiCenter() {
  newRoot()
  root.addView(label("AI 接入中心",25f,Color.WHITE,true))
  root.addView(label("选择模型服务商，配置 API 接口。中国大陆平台优先列出；国际服务会明确标注网络限制。",13f,muted))
  card {
   addView(label("中国大陆 · 优先",17f,Color.WHITE,true))
   aiProviders.filter { it.region=="中国大陆" }.forEach { p ->
    buttonIn(this,p.name+"  ·  "+p.protocol,Color.rgb(54,73,105)) { buildProviderConfig(p) }
   }
  }
  card {
   addView(label("国际服务 · 需自行确认网络可达",17f,Color.WHITE,true))
   aiProviders.filter { it.region=="国际服务" }.forEach { p ->
    buttonIn(this,p.name,Color.rgb(54,73,105)) { buildProviderConfig(p) }
   }
  }
  card {
   addView(label("自定义与本地模型",17f,Color.WHITE,true))
   buttonIn(this,"自定义 OpenAI 兼容接口",Color.rgb(54,73,105)) { buildProviderConfig(aiProviders.first { it.id=="custom" }) }
   addView(label("本地模型可通过同一 Wi-Fi 下的局域网地址或本机服务地址接入；具体可达性取决于模型服务的部署方式。",12f,muted))
  }
  button("返回 FAAR 首页",accent) { buildDashboard() }
 }
 private fun buildProviderConfig(p:AiProvider) {
  newRoot()
  root.addView(label(p.name,24f,Color.WHITE,true))
  root.addView(label(p.region+" · "+p.protocol,12f,accent,true))
  root.addView(label(p.note,13f,muted))
  val prefs=getSharedPreferences("faar_ai_provider_config",Context.MODE_PRIVATE)
  val base=EditText(this).apply { hint="API Base URL"; setText(prefs.getString(p.id+"_base",p.baseUrl)); textSize=14f; setTextColor(Color.WHITE); setHintTextColor(muted); singleLine=true }
  val model=EditText(this).apply { hint="模型 ID / 推理接入点 ID"; setText(prefs.getString(p.id+"_model",p.model)); textSize=14f; setTextColor(Color.WHITE); setHintTextColor(muted); singleLine=true }
  val key=EditText(this).apply { hint="API Key（仅保存在本机加密存储）"; textSize=14f; setTextColor(Color.WHITE); setHintTextColor(muted); singleLine=true; inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }
  val savedKey=AiProviderStore.get(this,p.id)
  if(savedKey.isNotEmpty()) key.hint="已保存密钥；输入新密钥可替换"
  card {
   addView(label("API Base URL",12f,muted,true)); addView(base,LinearLayout.LayoutParams(-1,-2))
   addView(label("模型 ID",12f,muted,true)); addView(model,LinearLayout.LayoutParams(-1,-2))
   addView(label("API Key",12f,muted,true)); addView(key,LinearLayout.LayoutParams(-1,-2))
   buttonIn(this,"保存配置",accent) {
    val endpoint=base.text.toString().trim()
    val modelId=model.text.toString().trim()
    val secret=key.text.toString()
    if(p.id!="baidu" && p.id!="tencent" && endpoint.isBlank()) {
     statusTextOrToast("请填写 API Base URL")
    } else if(secret.isNotBlank() && !AiProviderStore.put(this@MainActivity,p.id,secret)) {
     statusTextOrToast("密钥加密保存失败，请检查系统安全存储")
    } else {
     getSharedPreferences("faar_ai_provider_config",Context.MODE_PRIVATE).edit()
      .putString(p.id+"_base",endpoint).putString(p.id+"_model",modelId).apply()
     key.text.clear()
     statusTextOrToast("配置已保存在本机。当前版本尚未向服务商发送请求。")
    }
   }
  }
  card {
   addView(label("开发者控制台",15f,Color.WHITE,true))
   addView(label("点击下方按钮打开服务商官方控制台，创建 API Key。请勿把密钥发给他人。",12f,muted))
   if(p.consoleUrl.isNotBlank()) buttonIn(this,"打开官方控制台",Color.rgb(54,73,105)) {
    try { startActivity(Intent(Intent.ACTION_VIEW,android.net.Uri.parse(p.consoleUrl))) }
    catch(_:Exception) { statusTextOrToast("无法打开浏览器") }
   }
   buttonIn(this,"删除本机保存的密钥",Color.rgb(75,91,116)) {
    AiProviderStore.remove(this@MainActivity,p.id)
    statusTextOrToast("已删除本机保存的密钥")
   }
  }
  button("返回 AI 接入中心",accent) { buildAiCenter() }
 }
 private fun statusTextOrToast(message:String) {
  android.widget.Toast.makeText(this,message,android.widget.Toast.LENGTH_LONG).show()
 }
 private fun refreshStatus() {
  val video=ProjectionService.isRunning; val access=FaarAccessibilityService.active!=null
  videoText.text=if(video) "● 视频采集：运行中" else "○ 视频采集：未启动"
  videoText.setTextColor(if(video) Color.rgb(104,220,164) else muted)
  accessText.text=if(access) "● 无障碍控制：已连接" else "○ 无障碍控制：未授权 / 未连接"
  accessText.setTextColor(if(access) Color.rgb(104,220,164) else muted)
  statusText.text=if(video) "视频端口 18765 · 指令端口 18766 · 控制桥 " + if(BridgeServer.isRunning()) "已监听" else "未监听"
   else "尚未启动屏幕采集。开启后会同时启动本机指令桥。"
 }
 private fun card(content:LinearLayout.()->Unit) {
  val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(16),dp(16),dp(16),dp(16)); setBackgroundColor(panel); content() }
  root.addView(box,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(14) })
 }
 private fun buttonIn(target:LinearLayout,title:String,color:Int,action:()->Unit) {
  val b=Button(this).apply { text=title; isAllCaps=false; setTextColor(Color.WHITE); backgroundTintList=ColorStateList.valueOf(color); setOnClickListener { action() } }
  target.addView(b,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(8) })
 }
 private fun button(title:String,color:Int,enabled:Boolean=true,action:()->Unit) {
  val b=Button(this).apply { text=title; isAllCaps=false; isEnabled=enabled; setTextColor(Color.WHITE); backgroundTintList=ColorStateList.valueOf(color); setOnClickListener { action() } }
  root.addView(b,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(8) })
 }
 private fun label(value:String,size:Float,color:Int,bold:Boolean=false)=TextView(this@MainActivity).apply {
  text=value; textSize=size; setTextColor(color); if(bold) setTypeface(typeface,Typeface.BOLD); setPadding(0,dp(4),0,dp(4))
 }
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 @Deprecated("Legacy result callback retained for compatibility")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
  super.onActivityResult(requestCode,resultCode,data)
  if(requestCode==this.requestCode && resultCode==RESULT_OK && data!=null) {
   val intent=Intent(this,ProjectionService::class.java).apply {
    putExtra(ProjectionService.EXTRA_RESULT_CODE,resultCode); putExtra(ProjectionService.EXTRA_RESULT_DATA,data)
   }
   startForegroundService(intent); statusText.text="系统授权已收到，正在启动视频与控制服务…"
  }
 }
}