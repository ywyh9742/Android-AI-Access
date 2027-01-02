package dev.feiyu.faar
import android.app.Activity
import android.util.Log
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.media.projection.MediaProjectionManager
import android.media.projection.MediaProjectionConfig
import android.os.Build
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
import java.net.URL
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
 private lateinit var ocrResultText:TextView
 private lateinit var pairingTokenText:TextView
 private lateinit var pairingTokenInput:EditText
 private val mainHandler=Handler(Looper.getMainLooper())
 private val previewExecutor=Executors.newSingleThreadExecutor()
 private val previewBusy=AtomicBoolean(false)
 private val nativeRefreshBusy=AtomicBoolean(false)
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
       it.getOutputStream().write((PairingStore.token(this@MainActivity)+"\n").toByteArray(Charsets.UTF_8))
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
       } else if(previewActive) {
        mainHandler.post {
         val detail=ProjectionService.frameSnapshotError
         previewText.text=if(!detail.isNullOrBlank()) "画面帧初始化失败：$detail" else "屏幕采集已运行，正在等待首帧解码…"
        }
       }
      }
     } catch(_:Exception) {
      if(previewActive) mainHandler.post {
       val detail=ProjectionService.frameSnapshotError
       previewText.text=if(!detail.isNullOrBlank()) "画面帧初始化失败：$detail" else "等待首帧解码…"
      }
     } finally { previewBusy.set(false) }
    }
   } else if(!ProjectionService.isRunning) {
    previewText.text="启动屏幕视频后，这里会显示实时画面。"
   }
   mainHandler.postDelayed(this,1000)
  }
 }
 private val requestCode=4101
 private val agreementVersion="4.3.0"
 private var agreementViewed=false
 private var agreementAccepted=false
 private var bg=Color.BLACK; private var panel=Color.rgb(18,18,18)
 private var accent=Color.rgb(130,183,245); private var muted=Color.rgb(180,180,180); private var primary = Color.WHITE
 private fun applyPalette() {
  val p=FaarAppearance.resolve(this)
  bg=p.background; panel=p.surface; accent=p.accent; muted=p.muted; primary=p.text
  FaarAppearance.applyWindow(this,p)
 }
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState); applyPalette(); applyDisplayPreferences()
  agreementAccepted=hasAcceptedAgreement()
  if(!agreementAccepted) {
   // All entry points share one legal gate and one agreement version.
   startActivity(Intent(this,FaarLegalActivity::class.java))
   finish()
   return
  }
  if(intent.getBooleanExtra("open_screen_capture",false)) {
   buildDashboard()
   window.decorView.post {
    if(!isFinishing && !isDestroyed) requestScreenCapture()
   }
  } else if(intent.getBooleanExtra("open_ai_center",false)) buildAiCenter()
  else if(intent.getBooleanExtra("open_developer",false)) buildDeveloperMode()
  else buildDashboard()
 }
 override fun onResume() {
  super.onResume()
  applyPalette()
  agreementAccepted=hasAcceptedAgreement()
  applyDisplayPreferences()
  val runtimeEnabled=getSharedPreferences("faar_settings",Context.MODE_PRIVATE)
   .getBoolean("runtime_master_enabled",false)
  if(agreementAccepted && runtimeEnabled && nativeRefreshBusy.compareAndSet(false,true)) {
   try {
    Thread({
     try {
      val runtimePrefs=getSharedPreferences("faar_settings",Context.MODE_PRIVATE)
      if(runtimePrefs.getBoolean("runtime_master_enabled",false)) {
       NativeCapabilityRuntime.initialize(applicationContext)
       if(runtimePrefs.getBoolean("runtime_master_enabled",false)) {
        NativeCapabilityRuntime.refresh()
       }
      }
     } catch(error:Exception) {
      try {
       AuditLog.record(applicationContext,"原生能力","主界面生命周期刷新","FAILED",
        (error.message ?: error.javaClass.simpleName).take(240))
      } catch(_:Exception) { }
     } finally {
      nativeRefreshBusy.set(false)
      mainHandler.post {
       if(!isFinishing && !isDestroyed && agreementAccepted && ::statusText.isInitialized) refreshStatus()
      }
     }
    },"FAAR-Main-Capability-Refresh").start()
   } catch(error:Exception) {
    nativeRefreshBusy.set(false)
    if(::statusText.isInitialized) statusText.text="原生能力刷新未能启动；可稍后手动刷新。"
    try {
     AuditLog.record(applicationContext,"原生能力","主界面刷新线程","FAILED",
      (error.message ?: error.javaClass.simpleName).take(240))
    } catch(_:Exception) { }
   }
  }
  if(agreementAccepted && ::statusText.isInitialized) refreshStatus()
  if(agreementAccepted && ::previewImage.isInitialized && ::previewText.isInitialized) { previewActive=true; mainHandler.post(previewLoop) }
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
  applyPalette()
  window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
  val gutter=dp(FaarAppearance.horizontalGutterDp(this))
  val maxWidth=FaarAppearance.contentMaxWidthDp(this)
  val scroll=ScrollView(this).apply { setBackgroundColor(bg); isFillViewport=true; clipToPadding=false }
  root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(gutter,dp(22),gutter,dp(32)) }
  val contentWidth=if(maxWidth==Int.MAX_VALUE) -1 else dp(maxWidth)
  scroll.addView(root,android.widget.FrameLayout.LayoutParams(contentWidth,-2).apply { if(contentWidth>0) gravity=android.view.Gravity.CENTER_HORIZONTAL })
  setContentView(scroll)
  // newRoot() is followed by synchronous page composition in its callers.
  // Defer the shared pass until those controls have actually been attached.
  window.decorView.post {
   if(!isFinishing && !isDestroyed) {
    FaarAppearance.applyRoundedClipping(window.decorView)
    FaarAppearance.applyThemeInteractions(window.decorView)
   }
  }
  FaarAppearance.applyTextContrastWhenLaidOut(this,bg)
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
  applyDisplayPreferences()
  return root
 }
 private fun buildAgreementGate() {
  agreementViewed=false
  newRoot()
  root.addView(label("FAAR",30f,primary,true))
  root.addView(label("FEIYU ANDROID AGENT RUNTIME",11f,accent,true))
  card {
   addView(label("欢迎使用 FAAR",21f,primary,true))
   addView(label("本软件是面向开发者、研究人员及具备相关技术能力使用者的专业工具，并非面向普通消费者设计。",14f,muted))
   addView(label("首次使用前，请先打开并阅读用户协议。阅读后返回此页面，方可同意并进入软件。",14f,primary))
   button("查看用户协议",accent) { buildAgreementDocument() }
   button("我已阅读并同意，继续",accent) {
    if (!agreementViewed) {
     android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@MainActivity))
      .setTitle("请先阅读用户协议")
      .setMessage("请先点击“查看用户协议”，阅读完毕后返回，再确认同意。")
      .setPositiveButton("知道了", null).create().also { FaarAppearance.showReadableDialog(it) }
    } else {
     acceptAgreementAndContinue()
    }
   }
   button("不同意并退出",panel) { finish() }
  }
 }
 private fun buildAgreementDocument() {
  newRoot()
  root.addView(label("用户协议与免责声明",23f,primary,true))
  root.addView(label("FAAR（Feiyu Android Agent Runtime）是一款将 Android 部分原生功能接入 AI 的专业技术应用，面向开发者、研究人员及具备相关技术能力的使用者。它把屏幕感知、无障碍界面信息、蓝牙数据和设备状态等能力，通过受权限控制的接口提供给 AI，使 AI 能在用户授权范围内理解设备上下文并调用相应功能。\n\n一、使用者责任\n使用者应自行了解软件功能，并对自己的安装、配置、授权、部署及实际使用行为负责。使用者必须确保其行为符合所在地法律法规、设备所有者授权及相关平台规则。\n\n二、自动化与 AI 风险\nAI 模型可能产生错误判断或不适当的操作指令。使用者应自行评估并监督自动化操作，对通过本软件发起的点击、滑动、输入及其他设备操作负责。请勿在未经监督的情况下将本软件用于可能造成重大损失或不可逆后果的场景。\n\n三、权限与隐私\n屏幕采集及无障碍控制需要使用者主动授予 Android 系统权限。使用者应确保已取得必要授权，并妥善处理屏幕画面、个人信息、凭据及其他数据。配对密钥不得泄露给不可信对象。\n\n四、第三方组件\nAI 模型、连接器、插件及外部服务可能由第三方独立提供和维护。使用者应自行核实来源、许可、权限及安全性。项目发布者不控制第三方组件的行为、服务可用性或其输出结果。\n\n五、软件现状与责任边界\n本项目按现状提供，可能存在错误、中断或与特定设备、系统版本及第三方服务不兼容的情况。项目发布者不对使用者自行部署、修改、组合或超出项目控制范围的使用结果作出保证。适用法律不允许排除或限制的责任不受本条影响。\n\n六、禁止用途\n不得利用本软件侵犯他人隐私、未经授权控制设备、规避安全措施、破坏服务或从事其他违法活动。\n\n继续使用即表示你确认已阅读并理解本协议。若不同意，请退出软件。",14f,primary))
  button("我已阅读，返回",accent) { agreementViewed=true; buildAgreementGateAfterReading() }
  button("返回并退出",panel) { finish() }
 }
 private fun acceptAgreementAndContinue() {
  if (!agreementViewed) {
   android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this))
    .setTitle("请先阅读用户协议")
    .setMessage("请先打开并阅读用户协议，再确认同意。")
    .setPositiveButton("知道了", null).create().also { FaarAppearance.showReadableDialog(it) }
   return
  }
  getSharedPreferences("faar_legal",Context.MODE_PRIVATE).edit()
   .putString("accepted_version",agreementVersion).apply()
  agreementAccepted=true
  when {
   intent.getBooleanExtra("open_ai_center",false) -> buildAiCenter()
   intent.getBooleanExtra("open_screen_capture",false) -> { buildDashboard(); requestScreenCapture() }
   intent.getBooleanExtra("open_developer",false) -> buildDeveloperMode()
   else -> buildDashboard()
  }
  if (::previewImage.isInitialized && ::previewText.isInitialized) {
   previewActive=true
   mainHandler.post(previewLoop)
  }
 }
 private fun buildAgreementGateAfterReading() {
  newRoot()
  root.addView(label("FAAR",30f,primary,true))
  root.addView(label("FEIYU ANDROID AGENT RUNTIME",11f,accent,true))
  card {
   addView(label("用户协议",20f,primary,true))
   addView(label("已打开用户协议。请确认你已阅读并同意全部条款。",14f,muted))
   button("再次查看用户协议",accent) { buildAgreementDocument() }
   button("我已阅读并同意，继续",accent) { acceptAgreementAndContinue() }
   button("不同意并退出",panel) { finish() }
  }
 }
 private fun buildDashboard() {
  window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
  val gutter=dp(FaarAppearance.horizontalGutterDp(this))
  val maxWidth=FaarAppearance.contentMaxWidthDp(this)
  val scroll=ScrollView(this).apply { setBackgroundColor(bg); isFillViewport=true; clipToPadding=false }
  root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(gutter,dp(18),gutter,dp(28)) }
  val contentWidth=if(maxWidth==Int.MAX_VALUE) -1 else dp(maxWidth)
  scroll.addView(root,android.widget.FrameLayout.LayoutParams(contentWidth,-2).apply { if(contentWidth>0) gravity=android.view.Gravity.CENTER_HORIZONTAL })
  root.addView(label("屏幕会话",25f,primary,true))
  root.addView(label("SCREEN CAPTURE · LIVE PREVIEW · LOCAL PAIRING",10f,accent,true))
  root.addView(label("本页面只管理屏幕采集、实时画面与本机配对；模型连接和应用设置请从主控制中心进入。",12f,muted))
  card {
   addView(label("运行状态",18f,primary,true))
   statusText=label("正在读取状态…",13f,muted); addView(statusText)
   videoText=label("",14f,primary,true); addView(videoText)
   accessText=label("",14f,primary,true); addView(accessText)
  }
  card {
   addView(label("屏幕视频",18f,primary,true))
   addView(label("通过 Android 系统授权捕获真实屏幕，编码为 H.264 视频流。",13f,muted))
   button("授权并启动视频",accent) { requestScreenCapture() }
   button("停止屏幕采集",panel) {
    stopService(Intent(this@MainActivity,ProjectionService::class.java)); previewImage.setImageDrawable(null); previewText.text="屏幕采集已停止；无障碍服务与本机命令桥保持独立运行。"; refreshStatus()
   }
  }
  card {
   addView(label("实时画面预览",18f,primary,true))
   previewImage=ImageView(this@MainActivity).apply {
    setBackgroundColor(Color.BLACK)
    scaleType=ImageView.ScaleType.FIT_CENTER
    adjustViewBounds=true
    maxHeight=dp(420)
   }
   addView(previewImage,LinearLayout.LayoutParams(-1,dp(360)))
   previewText=label("启动屏幕视频后，这里会显示实时画面。",12f,muted)
   addView(previewText)
   button("本机识别屏幕文字",accent) { confirmAndRunScreenOcr() }
   ocrResultText=label("识别结果将在此显示；仅本机处理。",13f,primary).apply { setTextIsSelectable(true) }
   addView(ocrResultText)
  }
  card {
   addView(label("触控控制",18f,primary,true))
   addView(label("启用无障碍后，已配对的本机 AI 客户端可在授权范围内发送 tap 与 swipe 指令。",13f,muted))
   button("打开无障碍授权设置",accent) { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
  }
  card {
   addView(label("本机连接与配对",18f,primary,true))
   addView(label("视频：127.0.0.1:18765 · H.264\n画面帧：127.0.0.1:18767 · JPEG\n指令：127.0.0.1:18766 · JSON Lines",13f,muted))
   addView(label("配对密钥（仅本机显示）",12f,muted,true))
   val pairingToken=try { PairingStore.token(this@MainActivity) } catch(error:Exception) { null }
   pairingTokenText=label(pairingToken ?: "暂不可用：Android 安全存储无法读取。若有旧密钥，请粘贴并导入。",13f,if(pairingToken!=null) primary else muted).apply {
    typeface=Typeface.MONOSPACE
    setTextIsSelectable(true)
   }
   addView(pairingTokenText)
   button("复制配对密钥",accent) {
    val value=pairingTokenText.text.toString()
    if(value.length!=48 || !value.matches(Regex("^[0-9a-fA-F]{48}$"))) {
     statusTextOrToast("当前配对密钥不可读取；请导入已保存的旧密钥后再复制。")
    } else {
     val clipboard=getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
     clipboard.setPrimaryClip(ClipData.newPlainText("FAAR pairing token",value))
     statusText.text="配对密钥已复制。请在重装前保存好它。"
    }
   }
   addView(label("迁移旧版本配对密钥",12f,muted,true))
   pairingTokenInput=EditText(this@MainActivity).apply {
    hint="粘贴旧版本的 48 位配对密钥"
    isSingleLine=true
    textSize=14f
    minHeight=dp(48)
    setPadding(dp(12),dp(9),dp(12),dp(9))
    background=android.graphics.drawable.GradientDrawable().apply {
     setColor(panel); cornerRadius=dp(12).toFloat()
     setStroke(dp(1),Color.argb(38,Color.red(accent),Color.green(accent),Color.blue(accent)))
    }
    setTextColor(primary)
    setHintTextColor(muted)
    typeface=Typeface.MONOSPACE
    setSelectAllOnFocus(true)
   }
   addView(pairingTokenInput,LinearLayout.LayoutParams(-1,-2))
   button("导入并保留旧配对",accent) {
    val imported=pairingTokenInput.text.toString().trim()
    if(PairingStore.importToken(this@MainActivity,imported)) {
     pairingTokenText.text=imported.lowercase()
     pairingTokenInput.text.clear()
     statusText.text="旧配对密钥已导入，原有客户端配对信息无需更换。"
    } else {
     statusText.text="导入失败：请确认密钥为完整的 48 位十六进制字符，并检查 Android 安全存储是否可用。"
    }
   }
   addView(label("安全提示：三个端口只监听 127.0.0.1，视频、画面与控制接口均须通过配对密钥验证。",12f,muted))
  }
  card {
   addView(label("运行说明",18f,primary,true))
   addView(label("无需 Root、ADB、Shizuku 或开发者选项。屏幕捕获每次启动均需系统确认。",13f,muted))
   button("刷新状态",accent) { refreshStatus() }
  }
  setContentView(scroll)
  FaarAppearance.applyRoundedClipping(window.decorView)
            FaarAppearance.applyThemeInteractions(window.decorView)
  FaarAppearance.applyTextContrastWhenLaidOut(this,bg)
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
  applyDisplayPreferences(); refreshStatus()
 }

 private fun buildSettings() {
  // Keep one canonical settings surface across the launcher and legacy
  // AI/developer workspace. This avoids duplicate controls drifting apart.
  startActivity(Intent(this,FaarControlCenterActivity::class.java).putExtra("page","settings"))
  finish()
 }
 private fun applyDisplayPreferences() = FaarAppearance.applyDisplayPreferences(this)

 private fun buildDeveloperMode() {
  newRoot()
  root.addView(label("开发者中心",25f,primary,true))
  root.addView(label("按主题分区。只展开你当前需要查看的内容，避免把所有技术细节堆在首页。",13f,muted))
  card {
   addView(label("运行与接口",17f,primary,true))
   developerEntry(this,"运行架构","屏幕采集、H.264 编码、帧预览、无障碍控制和本机桥接的工作关系。")
   developerEntry(this,"本机通信协议","端口、JSON Lines 指令、配对密钥、视频流与帧快照接口。")
   developerEntry(this,"权限与安全","MediaProjection、无障碍权限、回环地址限制、配对与风险边界。")
   developerEntry(this,"日志与故障排查","运行状态、常见连接失败、权限检查和问题报告建议。")
  }
  card {
   addView(label("Android 原生能力",17f,primary,true))
   addView(label("FAAR 核心负责 Android 原生能力的封装、授权与执行；外部工具服务只补充 AI 可调用的工具，不构成另一套设备运行平台。",13f,muted))
   developerEntry(this,"Android 能力目录与状态","查看已接入的原生能力、权限状态及尚未完成的适配。")
   developerEntry(this,"原生能力适配规范","能力声明、权限边界、版本兼容、调用结果与错误恢复规范。")
  }
  card {
   addView(label("扩展与诊断",17f,primary,true))
   developerEntry(this,"自定义 AI 接口与工具服务","配置本地模型 API、局域网模型接口和外部 MCP 工具服务。")
   developerEntry(this,"调试与实验选项","实验功能的启用原则、日志脱敏和安全停止机制。")
  }
  button("返回设置",accent) { buildSettings() }
 }
 private fun developerEntry(target:LinearLayout,title:String,description:String) {
  buttonIn(target,title+"  ›",accent) { buildDeveloperDetail(title,description) }
 }
 private fun buildDeveloperDetail(title:String,description:String) {
  newRoot()
  root.addView(label(title,23f,primary,true))
  root.addView(label(description,14f,muted))
  when(title) {
   "运行架构" -> root.addView(label("1. Android MediaProjection 在用户授权后采集屏幕。\n2. MediaCodec 将画面编码为 H.264 视频流。\n3. 本机帧桥提供最新解码帧预览，供需要单帧视觉输入的客户端读取。\n4. 无障碍服务执行经用户授权的点击、滑动等操作。\n5. 本机桥接层负责配对校验与指令分发。\n\n视频流与单帧预览是两种不同接口，不应把连续截图描述成视频。",14f,primary))
   "本机通信协议" -> root.addView(label("视频流：127.0.0.1:18765（H.264）\n帧快照：127.0.0.1:18767（JPEG）\n控制指令：127.0.0.1:18766（JSON Lines）\n\n服务仅应绑定回环地址。视频流、帧快照与控制指令均须携带配对密钥；不得将端口直接暴露到公网或不可信局域网。协议字段以仓库内接口实现为准。",14f,primary))
   "权限与安全" -> root.addView(label("屏幕采集需要 Android 每次会话授权；触控操作需要用户主动启用 FAAR 无障碍服务。配对密钥用于本机视频流、帧快照与控制接口认证。插件应声明所需权限、用途和数据流向；默认最小权限，提供停用与撤销入口。",14f,primary))
   "日志与故障排查" -> root.addView(label("建议按顺序确认：屏幕采集授权状态、ProjectionService 是否运行、无障碍服务是否启用、客户端地址与端口、配对密钥是否一致。日志不得输出 API Key、配对密钥、屏幕敏感内容或完整个人数据。",14f,primary))
   "Android 能力目录与状态" -> {
    root.addView(label("当前已接入的 Android 能力",16f,accent,true))
    root.addView(label("设备状态：读取电量、温度、内存、存储与网络等受支持信息。\n\n屏幕感知：通过 Android MediaProjection 获取用户授权的屏幕会话与画面。\n\n无障碍交互：读取可访问的界面结构，并在授权后执行点击与滑动。\n\n蓝牙：由用户在原生蓝牙面板发起扫描、连接和采样，再将有限数据交给 AI 分析。",14f,primary))
    root.addView(label("能力扩展原则",16f,accent,true))
    root.addView(label("后续优先接入 Android 原生系统能力。每项能力必须声明所需权限、可读取或可执行的范围、数据去向、失败状态和撤销方式；未实现的能力不得显示为可用。",14f,primary))
   }
   "原生能力适配规范" -> root.addView(label("每个 Android 能力适配器都应提供：稳定的能力 ID、功能说明、Android 版本要求、权限声明、输入与输出 Schema、执行副作用、错误状态、超时策略、审计信息和撤销方式。AI 只能调用能力总线明确注册且通过授权检查的功能；适配器不得自行绕过系统权限或扩大授权范围。",14f,primary))
   "自定义 AI 接口与工具服务" -> root.addView(label("允许开发者配置本机或局域网模型 API，以及受信任的 MCP 工具服务。模型请求、设备上下文和工具参数的数据去向由所选服务及用户配置决定；使用本机或局域网地址时，也应启用认证并明确网络边界，避免开放无认证端口。",14f,primary))
   "调试与实验选项" -> root.addView(label("实验功能应默认关闭，并标明实验状态、风险和兼容范围。提供一键停止采集与控制的入口。调试日志应脱敏；任何插件安装、权限授予和远程控制都必须由用户明确确认。",14f,primary))
  }
  button("返回开发者中心",accent) { buildDeveloperMode() }
 }
 private val aiProviders=AiProviderCatalog.providers
  private fun confirmAndRunScreenOcr() {
  if(!ProjectionService.isRunning) {
   previewText.text="屏幕识别不可用：请先完成 Android 屏幕共享授权。"
   return
  }
  if(!ProjectionService.hasFreshFrame()) {
   val detail=ProjectionService.frameSnapshotError
   previewText.text=if(!detail.isNullOrBlank()) "屏幕帧尚未就绪：$detail" else "屏幕帧尚未就绪：正在等待真实 JPEG 画面。"
   return
  }
  android.app.AlertDialog.Builder(this)
   .setTitle("识别当前屏幕文字")
   .setMessage("FAAR 将仅在本机处理最近一帧授权画面。识别出的文字会显示在本页面；不会发送截图。屏幕文字可能包含私人信息。是否仅本次允许？")
   .setNegativeButton("取消",null)
   .setPositiveButton("仅本次允许") { _,_ ->
    ocrResultText.text="正在本机识别屏幕文字…"
    Thread({
     val result=ScreenTextRecognition.recognizeLatest()
     val available=result.optBoolean("available")
     val reason=result.optString("reason","")
     val detail=result.optString("detail","")
     val recognizedText=result.optString("text","")
     val frameAge=result.optLong("frameAgeMs",-1L)
     val blockCount=result.optInt("blockCount",0)
     Log.i("FAAR_SCREEN_OCR","available=$available reason=$reason frameAgeMs=$frameAge blockCount=$blockCount detail=${detail.take(160)}")
     mainHandler.post {
      if(!isFinishing && !isDestroyed) {
       ocrResultText.text=if(available) "屏幕文字识别成功（本机处理）\n$recognizedText"
        else "屏幕识别失败：${if(reason.isNotBlank()) reason else "SCREEN_OCR_FAILED"}\n$detail"
       revealScreenOcrResult()
      }
     }
    },"FAAR-OnDevice-Screen-OCR").start()
   }
   .show()
 }
 private fun revealScreenOcrResult() {
  var parent:android.view.ViewParent?=ocrResultText.parent
  while(parent!=null && parent !is ScrollView) parent=parent.parent
  val scroll=parent as? ScrollView ?: return
  val bounds=android.graphics.Rect()
  ocrResultText.getDrawingRect(bounds)
  scroll.offsetDescendantRectToMyCoords(ocrResultText,bounds)
  scroll.post { scroll.smoothScrollTo(0,bounds.top) }
 }
 private fun requestScreenCapture() {
  if(ProjectionService.isRunning) {
   statusTextOrToast("屏幕采集已在运行，无需重复授权。")
   if(::statusText.isInitialized) refreshStatus()
   return
  }
  if(!getSharedPreferences("faar_settings",Context.MODE_PRIVATE).getBoolean("runtime_master_enabled",false)) {
   if(::statusText.isInitialized) statusText.text="屏幕采集尚未启动：请先回到大厅开启 FAAR 总开关。当前页面不会自动退出。"
   statusTextOrToast("请先开启 FAAR 总开关")
   return
  }
  val manager=getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
  startActivityForResult(createScreenCaptureIntent(manager),requestCode)
 }
   private fun createScreenCaptureIntent(manager:MediaProjectionManager):Intent {
   // Android 14+ defaults to single-app sharing unless the caller supplies a
   // capture configuration. This app needs the full display for its preview
   // and agent bridge, so request the default display explicitly.
   return if(Build.VERSION.SDK_INT>=34) {
    manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
   } else manager.createScreenCaptureIntent()
  }
  private fun buildAiCenter() {
  newRoot()
  root.addView(label("AI 接入管理",25f,primary,true))
  root.addView(label("在同一个面板查看和管理全部服务商、模型与当前使用模型。选择服务商后可编辑连接信息和模型；不再拆分提供商管理与模型管理。",13f,muted))
  val prefs=getSharedPreferences("faar_ai_provider_config",Context.MODE_PRIVATE)
  val chatPrefs=getSharedPreferences("faar_ai_chat_preferences",Context.MODE_PRIVATE)
  val choices=aiProviders.flatMap { provider ->
   val base=prefs.getString(provider.id+"_base",provider.baseUrl).orEmpty()
   val key=AiProviderStore.get(this,provider.id)
   AiModelSelectionStore.read(prefs.getString(provider.id+"_models",null),prefs.getString(provider.id+"_model",""))
    .filter { AiProviderPolicy.isChatReady(provider.id,base,it,key) }
    .map { AiModelChoice(provider.id,it) }
  }
  card {
   addView(label("当前默认模型",16f,primary,true))
   addView(label(if(choices.isEmpty()) "尚未配置可用模型" else "已接入 ${choices.size} 个可用模型",12f,muted))
   val modelPicker=android.widget.Spinner(this@MainActivity).apply {
    if(Build.VERSION.SDK_INT>=16) setPopupBackgroundDrawable(android.graphics.drawable.ColorDrawable(panel))
    adapter=android.widget.ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_item,
     if(choices.isEmpty()) listOf("先添加服务商和模型") else choices.map {
      "${AiProviderCatalog.names[it.providerId] ?: it.providerId} · ${it.modelId}"
     }).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
    isEnabled=choices.isNotEmpty()
   }
   addView(modelPicker,LinearLayout.LayoutParams(-1,-2))
   val selectedProvider=chatPrefs.getString("selected_provider_id",null)
   val selectedModel=chatPrefs.getString("selected_model_id",null)
   val selectedIndex=choices.indexOfFirst { it.providerId==selectedProvider && it.modelId==selectedModel }
   if(selectedIndex>=0) modelPicker.setSelection(selectedIndex)
   modelPicker.onItemSelectedListener=object:android.widget.AdapterView.OnItemSelectedListener {
    override fun onNothingSelected(parent:android.widget.AdapterView<*>?)=Unit
    override fun onItemSelected(parent:android.widget.AdapterView<*>?,view:android.view.View?,position:Int,id:Long) {
     choices.getOrNull(position)?.let { choice ->
      chatPrefs.edit().putString("selected_provider_id",choice.providerId)
       .putString("selected_model_id",choice.modelId).apply()
     }
    }
   }
   addView(label("此处选择的模型会作为大厅聊天的默认模型；聊天中仍可临时切换。",11f,muted))
  }
  card {
   addView(label("全部 AI 服务商与模型",17f,primary,true))
   aiProviders.filter { it.id != "custom" }.forEach { provider ->
    val base=prefs.getString(provider.id+"_base",provider.baseUrl).orEmpty()
    val key=AiProviderStore.get(this@MainActivity,provider.id)
    val models=AiModelSelectionStore.read(prefs.getString(provider.id+"_models",null),
     prefs.getString(provider.id+"_model",""))
    val ready=models.filter { AiProviderPolicy.isChatReady(provider.id,base,it,key) }
    val savedBase=prefs.getString(provider.id+"_base",null)
    val configured=savedBase!=null || models.isNotEmpty() || key.isNotBlank()
    val row=LinearLayout(this@MainActivity).apply {
     orientation=LinearLayout.VERTICAL
     setPadding(dp(10),dp(9),dp(10),dp(9))
     background=FaarAppearance.artSurface(this@MainActivity,panel,12,accent)
     clipToOutline=Build.VERSION.SDK_INT>=21
     clipChildren=true
     clipToPadding=true
    }
    val heading=LinearLayout(this@MainActivity).apply {
     orientation=LinearLayout.HORIZONTAL
     gravity=android.view.Gravity.CENTER_VERTICAL
    }
    heading.addView(label(provider.name,14f,primary,true),LinearLayout.LayoutParams(0,-2,1f))
    heading.addView(label(if(ready.isNotEmpty()) "可用 · ${ready.size} 个模型" else if(configured) "待完善" else "未配置",
     11f,if(ready.isNotEmpty()) Color.rgb(35,170,112) else muted,true))
    row.addView(heading)
    row.addView(label(
     if(models.isEmpty()) "尚未添加模型" else models.joinToString("、"),
     11f,muted
    ))
    row.addView(label(provider.protocol+" · "+provider.region,10f,muted))
    buttonIn(row,if(configured) "管理服务商与模型" else "配置服务商",accent) {
     buildProviderConfig(provider)
    }
    root.addView(row,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(8) })
   }
  }
  card {
   addView(label("自定义接入",16f,primary,true))
   addView(label("接入企业网关、自建服务或本机 Ollama 等 OpenAI 兼容模型。",12f,muted))
   buttonIn(this,"添加自定义服务",accent) { buildProviderConfig(aiProviders.first { it.id=="custom" }) }
  }
  card {
   addView(label("连接安全",15f,primary,true))
   addView(label("API Key 使用 Android Keystore 加密保存在本机；页面不回显密钥。远程 API 必须使用 HTTPS，本机 localhost 服务按现有安全策略处理。删除服务商会清理其模型与关联偏好。",12f,muted))
  }
  button("返回控制中心",accent) { finish() }
 }
 private fun buildProviderConfig(p:AiProviderDefinition) {
  newRoot()
  root.addView(label(p.name,24f,primary,true))
  root.addView(label(p.region+" · "+p.protocol,12f,accent,true))
  root.addView(label(p.note,13f,muted))
  val prefs=getSharedPreferences("faar_ai_provider_config",Context.MODE_PRIVATE)
  val fieldBackground = {
   android.graphics.drawable.GradientDrawable().apply {
    setColor(panel); cornerRadius=dp(12).toFloat()
    setStroke(dp(1),Color.argb(38,Color.red(accent),Color.green(accent),Color.blue(accent)))
   }
  }
  val base=EditText(this).apply {
   hint="API Base URL"; setText(prefs.getString(p.id+"_base",p.baseUrl))
   textSize=14f; setTextColor(primary); setHintTextColor(muted); isSingleLine=true
   minHeight=dp(48); setPadding(dp(12),dp(9),dp(12),dp(9)); background=fieldBackground()
   inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
   imeOptions=android.view.inputmethod.EditorInfo.IME_ACTION_NEXT
  }
  val key=EditText(this).apply {
   hint=if(p.id=="custom") "API Key（本机 localhost Ollama 可留空）" else "API Key（仅保存在本机加密存储）"
   textSize=14f; setTextColor(primary); setHintTextColor(muted); isSingleLine=true
   minHeight=dp(48); setPadding(dp(12),dp(9),dp(12),dp(9)); background=fieldBackground()
   inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
   imeOptions=android.view.inputmethod.EditorInfo.IME_ACTION_DONE
  }
  val model=EditText(this).apply {
   hint="模型 ID / 推理接入点 ID"
   setText(prefs.getString(p.id+"_model",p.model))
   textSize=14f; setTextColor(primary); setHintTextColor(muted); isSingleLine=true
   minHeight=dp(48); setPadding(dp(12),dp(9),dp(12),dp(9)); background=fieldBackground()
   inputType=android.text.InputType.TYPE_CLASS_TEXT
   imeOptions=android.view.inputmethod.EditorInfo.IME_ACTION_DONE
  }
  if(AiProviderStore.get(this,p.id).isNotEmpty()) key.hint="已保存密钥；输入新密钥可替换"
  val currentModels=AiModelSelectionStore.read(
   prefs.getString(p.id+"_models",null),prefs.getString(p.id+"_model","")
  )
  card {
   addView(label("API Base URL",14f,muted,true))
   addView(base,LinearLayout.LayoutParams(-1,-2))
   addView(label("API Key",14f,muted,true))
   addView(key,LinearLayout.LayoutParams(-1,-2))
   addView(label("模型 ID / 推理接入点 ID",14f,muted,true))
   addView(model,LinearLayout.LayoutParams(-1,-2))
   buttonIn(this,"保存当前模型配置",panel) {
    val endpoint=base.text.toString().trim()
    val modelId=model.text.toString().trim()
    val enteredKey=key.text.toString()
    val existingKey=AiProviderStore.get(this@MainActivity,p.id)
    val effectiveKey=enteredKey.ifBlank { existingKey }
    val endpointError=if(endpoint.isBlank()) null else runCatching {
     AiProviderPolicy.validateEndpoint(URL(endpoint))
    }.exceptionOrNull()
    when {
     endpoint.isBlank() -> statusTextOrToast("请填写 API Base URL")
     modelId.isBlank() -> statusTextOrToast("请填写模型 ID 或推理接入点 ID")
     endpointError!=null -> statusTextOrToast(endpointError.message ?: "API 地址不符合安全要求")
     effectiveKey.isBlank() && !AiProviderPolicy.allowsEmptyApiKey(p.id,endpoint) ->
      statusTextOrToast("请填写 API Key；只有本机 localhost 模型服务允许留空。")
     modelId.length > 160 || modelId.any { it.isISOControl() } ->
      statusTextOrToast("模型 ID 长度或字符格式无效。")
     else -> {
      val existing=AiModelSelectionStore.read(
       prefs.getString(p.id+"_models",null),prefs.getString(p.id+"_model","")
      )
      val merged=runCatching { AiModelSelectionStore.mergeCatalog(existing,listOf(modelId)) }
       .getOrElse { statusTextOrToast(it.message ?: "模型 ID 无效"); return@buttonIn }
      if(enteredKey.isNotBlank() && !AiProviderStore.put(this@MainActivity,p.id,enteredKey)) {
       statusTextOrToast("API Key 加密保存失败；模型配置未写入。")
       return@buttonIn
      }
      val saved=prefs.edit().putString(p.id+"_base",endpoint)
       .putString(p.id+"_models",AiModelSelectionStore.encode(merged))
       .putString(p.id+"_model",modelId).commit()
      if(!saved) statusTextOrToast("模型配置写入失败，请检查设备存储空间。")
      else {
       key.text.clear()
       statusTextOrToast("模型配置已保存；当前提供商共保留 "+merged.size+" 个模型。")
       if(intent.getBooleanExtra("open_ai_center",false)) {
        setResult(RESULT_OK,Intent().putExtra("configured_provider_id",p.id)
         .putExtra("configured_model_id",modelId))
        finish()
       } else buildProviderConfig(p)
      }
     }
    }
   }
   addView(label(
    if(currentModels.isEmpty()) "尚未导入模型目录" else "已配置 "+currentModels.size+" 个模型；添加或刷新时会一次性导入完整目录。",
    12f,muted
   ))
   buttonIn(this,"同步模型目录",accent) {
    importProviderCatalog(p,base.text.toString().trim(),key.text.toString())
   }
   if(currentModels.isNotEmpty()) {
    buttonIn(this,"管理已添加模型（"+currentModels.size+"）",panel) {
     android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@MainActivity))
      .setTitle(p.name+" · 选择要删除的模型")
      .setItems(currentModels.toTypedArray()) { _, index ->
       val target = currentModels[index]
       android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@MainActivity))
        .setTitle("删除模型配置？")
        .setMessage("将从本机移除“"+target+"”及其思考强度偏好；API Key 和服务商地址会保留。")
        .setNegativeButton("取消",null)
        .setPositiveButton("删除") { _, _ ->
         val remaining = currentModels.filterNot { it == target }
         val current = prefs.getString(p.id+"_model","").orEmpty()
         val next = if (current == target) remaining.firstOrNull().orEmpty() else current
         val edit = prefs.edit()
         if (remaining.isEmpty()) edit.remove(p.id+"_models").remove(p.id+"_model")
         else edit.putString(p.id+"_models",AiModelSelectionStore.encode(remaining))
             .putString(p.id+"_model",next)
         if (!edit.commit()) {
          statusTextOrToast("模型删除失败，配置未改变。")
         } else {
          val chatPrefs = getSharedPreferences("faar_ai_chat_preferences",Context.MODE_PRIVATE)
          val chatEdit = chatPrefs.edit().remove("effort_"+p.id+"_"+target)
          if (chatPrefs.getString("selected_provider_id",null) == p.id &&
              chatPrefs.getString("selected_model_id",null) == target) {
           if (next.isNotBlank()) chatEdit.putString("selected_model_id",next)
           else chatEdit.remove("selected_provider_id").remove("selected_model_id")
          }
          chatEdit.apply()
          statusTextOrToast("已删除模型配置："+target)
          if (intent.getBooleanExtra("open_ai_center",false)) {
           setResult(RESULT_OK,Intent().putExtra("model_removed_provider_id",p.id)
            .putExtra("model_removed_id",target))
           finish()
          } else buildProviderConfig(p)
         }
        }.create().also { FaarAppearance.showReadableDialog(it) }
      }.setNegativeButton("关闭",null).create().also { FaarAppearance.showReadableDialog(it) }
    }
   }
  }
  card {
   addView(label("API Key",15f,primary,true))
   addView(label("密钥使用 Android Keystore 加密保存在本机；删除服务商配置时会同时清理密钥和关联偏好。",12f,muted))
   if(p.consoleUrl.isNotBlank()) buttonIn(this,"获取 API Key",accent) {
    try { startActivity(Intent(Intent.ACTION_VIEW,android.net.Uri.parse(p.consoleUrl))) }
    catch(_:Exception) { statusTextOrToast("无法打开浏览器") }
   }
  }
  card {
   addView(label("服务商配置管理",15f,primary,true))
   addView(label("删除后会清理 API Key、Base URL、模型列表、思考强度偏好和模型目录缓存；不会影响其他服务商。",12f,muted))
   buttonIn(this,"删除此服务商配置",panel) {
    android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@MainActivity))
     .setTitle("删除 "+p.name+"？")
     .setMessage("此操作会移除该服务商的全部本机配置和密钥，不能撤销。")
     .setNegativeButton("取消",null)
     .setPositiveButton("删除服务商") { _, _ ->
      val keys = prefs.all.keys.filter { it == p.id || it.startsWith(p.id+"_") }
      val removed = prefs.edit().also { editor -> keys.forEach { editor.remove(it) } }.commit()
      if (!removed) {
       statusTextOrToast("服务商配置删除失败，原配置保留。")
      } else {
       AiProviderStore.remove(this@MainActivity,p.id)
       val chatPrefs = getSharedPreferences("faar_ai_chat_preferences",Context.MODE_PRIVATE)
       val chatEdit = chatPrefs.edit()
       chatPrefs.all.keys.filter { it.startsWith("effort_"+p.id+"_") }.forEach { chatEdit.remove(it) }
       if (chatPrefs.getString("selected_provider_id",null) == p.id) {
        chatEdit.remove("selected_provider_id").remove("selected_model_id")
       }
       chatEdit.apply()
       ProviderModelCatalog.clearCachedData(this@MainActivity)
       statusTextOrToast("已删除 "+p.name+" 的全部本机配置。")
       if (intent.getBooleanExtra("open_ai_center",false)) {
        setResult(RESULT_OK,Intent().putExtra("provider_deleted_id",p.id))
        finish()
       } else buildAiCenter()
      }
     }.create().also { FaarAppearance.showReadableDialog(it) }
   }
  }
  button("返回 AI 接入中心",accent) { buildAiCenter() }
 }

private fun importProviderCatalog(p:AiProviderDefinition,endpoint:String,enteredKey:String) {
  val endpointError=if(endpoint.isBlank()) null else runCatching {
   AiProviderPolicy.validateEndpoint(URL(endpoint))
  }.exceptionOrNull()
  val existingKey=AiProviderStore.get(this,p.id)
  val effectiveKey=enteredKey.ifBlank { existingKey }
  val localEmptyKeyAllowed=AiProviderPolicy.allowsEmptyApiKey(p.id,endpoint)
  when {
   endpoint.isBlank() -> { statusTextOrToast("请填写 API Base URL"); return }
   endpointError!=null -> { statusTextOrToast(endpointError.message ?: "API 地址不符合安全要求"); return }
   p.id=="baidu" -> {
    statusTextOrToast("百度千帆当前使用平台专用目录/鉴权方式，尚未接入可验证的完整模型目录接口；暂不能将其标记为已添加。")
    return
   }
   effectiveKey.isBlank() && !localEmptyKeyAllowed -> {
    statusTextOrToast("请填写 API Key；只有本机 localhost 模型服务允许留空。"); return
   }
   !(p.protocol.contains("兼容") || p.id=="custom" || p.id=="anthropic" || p.id=="gemini") -> {
    statusTextOrToast("该服务商暂未实现完整模型目录适配，不能保证导入全部模型。"); return
   }
  }
  statusTextOrToast("正在读取 "+p.name+" 的完整模型目录…")
  Thread({
   try {
    val catalog=ProviderModelCatalog.refreshCached(
     this@MainActivity,p.id,endpoint,effectiveKey
    ) {
     when(p.id) {
      "anthropic" -> ProviderModelCatalog.fetchAnthropic(endpoint,effectiveKey)
      "gemini" -> ProviderModelCatalog.fetchGemini(endpoint,effectiveKey)
      else -> ProviderModelCatalog.fetch(endpoint,effectiveKey)
     }
    }
    if(catalog.models.isEmpty()) {
     throw IllegalStateException(catalog.error ?: "服务商未返回可用模型目录。")
    }
    if(enteredKey.isNotBlank() && !AiProviderStore.put(this,p.id,enteredKey)) {
     throw IllegalStateException("API Key 加密保存失败；未写入提供商配置。")
    }
    val configPrefs=getSharedPreferences("faar_ai_provider_config",Context.MODE_PRIVATE)
    val existing=AiModelSelectionStore.read(
     configPrefs.getString(p.id+"_models",null),configPrefs.getString(p.id+"_model","")
    )
    val merged=AiModelSelectionStore.mergeCatalog(existing,catalog.models)
    val defaultModel=configPrefs.getString(p.id+"_model","").orEmpty()
     .takeIf { it.isNotBlank() && merged.contains(it) } ?: merged.first()
    val saved=configPrefs.edit()
     .putString(p.id+"_base",endpoint)
     .putString(p.id+"_models",AiModelSelectionStore.encode(merged))
     .putString(p.id+"_model",defaultModel)
     .commit()
    if(!saved) throw IllegalStateException("模型目录写入失败，请检查设备存储空间。")
    runOnUiThread {
     if(!isFinishing && !isDestroyed) {
      val message=if(catalog.stale) {
       "已保留上次成功的目录并导入 "+merged.size+" 个模型；本次刷新失败："+(catalog.error ?: "未知原因")
      } else {
       "提供商已添加，完整导入 "+catalog.models.size+" 个模型（当前共 "+merged.size+" 个）。"
      }
      statusTextOrToast(message)
      if(intent.getBooleanExtra("open_ai_center",false)) {
       setResult(RESULT_OK,Intent().putExtra("configured_provider_id",p.id)
        .putExtra("configured_model_id",defaultModel))
       finish()
      } else {
       buildProviderConfig(p)
      }
     }
    }
   } catch(error:Exception) {
    runOnUiThread {
     if(!isFinishing && !isDestroyed) statusTextOrToast(
      error.message ?: "读取模型目录失败；未将提供商标记为已添加。"
     )
    }
   }
  },"FAAR-Model-Catalog-Import").start()
 }

private fun statusTextOrToast(message:String) {
  android.widget.Toast.makeText(this,message,android.widget.Toast.LENGTH_LONG).show()
 }
 private fun refreshStatus() {
  val video=ProjectionService.isRunning
  val prefs=getSharedPreferences("faar_settings",Context.MODE_PRIVATE)
  val access=FaarAccessibilityService.isConnected()
  val accessibilityEnabledInSettings=FaarAccessibilityService.isEnabledInSystemSettings(this)
  val accessibilityCanRead=FaarAccessibilityService.canRetrieveWindowContent()
  val accessibilityCanGesture=FaarAccessibilityService.canPerformGestures()
  val pairedTouchAllowed=PairedAutomationPolicy.isAllowed(
   runtimeMasterEnabled=prefs.getBoolean("runtime_master_enabled",false),
   highPrivilegeEnabled=prefs.getBoolean("high_privilege_mode",false),
   consentEnabled=prefs.getBoolean("allow_paired_automation",false),
   accessibilityServiceEnabled=access,
   accessibilityGesturesAvailable=accessibilityCanGesture
  )
  videoText.text=if(video) "● 视频采集：运行中" else "○ 视频采集：未启动"
  videoText.setTextColor(if(video) Color.rgb(104,220,164) else muted)
  accessText.text=when {
   access && accessibilityCanRead && accessibilityCanGesture -> "● Android 无障碍：已连接 · 界面读取与手势可用"
   access && accessibilityCanRead -> "◐ Android 无障碍：已连接 · 窗口读取可用，手势不可用"
   access && accessibilityCanGesture -> "◐ Android 无障碍：已连接 · 手势可用，窗口读取不可用"
   access -> "◐ Android 无障碍：已连接，但读取与手势能力不可用"
   accessibilityEnabledInSettings -> "◐ Android 无障碍：系统已启用，服务未连接"
   else -> "○ Android 无障碍服务：未启用"
  }
  accessText.setTextColor(if(access && accessibilityCanRead && accessibilityCanGesture) Color.rgb(104,220,164) else if(access || accessibilityEnabledInSettings) accent else muted)
  statusText.text=buildString {
   append("本机指令桥 18766 · ")
   append(if(BridgeServer.isRunning()) "已监听" else "未监听")
   append("\n配对 Agent 点击/滑动：")
   append(if(pairedTouchAllowed) "持续授权中（不会逐次弹窗）" else "未完整授权")
   if(video) append("\n视频端口 18765 · 画面快照端口 18767 · H.264 采集运行中")
   else {
    append("\n屏幕采集未启动；设备数据与命令桥状态受 FAAR 运行总开关管理。")
    val reason=ProjectionService.lastStopReason
     ?: prefs.getString("projection_last_stop_reason",null)
    val detail=ProjectionService.lastStartupError
     ?: prefs.getString("projection_last_error",null)
    if(!reason.isNullOrBlank()) append("\n最近一次投屏结束原因：").append(reason)
    if(!detail.isNullOrBlank()) append("\n诊断信息：").append(detail.take(180))
   }
   if(accessibilityEnabledInSettings && !access)
    append("\n无障碍系统开关已启用，但 FAAR 服务尚未完成绑定。")
  }
 }
 private fun card(content:LinearLayout.()->Unit) {
  val box=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL
   setPadding(dp(18),dp(18),dp(18),dp(18))
   background=FaarAppearance.artSurface(this@MainActivity,panel,18,accent)
   clipToOutline=Build.VERSION.SDK_INT>=21
   clipChildren=true
   clipToPadding=true
   content()
  }
  root.addView(box,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(11) })
 }
 private fun buttonIn(target:LinearLayout,title:String,color:Int,action:()->Unit) {
  val b=Button(this).apply { text=title; isAllCaps=false; textSize=14f; typeface=FaarAppearance.typefaceFor(this@MainActivity); setPadding(dp(12),dp(8),dp(12),dp(8)); minHeight=dp(48); setTextColor(FaarAppearance.contentColorFor(color)); background=FaarAppearance.artSurface(this@MainActivity,color,14,accent); setOnClickListener { action() }; FaarAppearance.applyInteractiveFeedback(this,14,accent) }
  target.addView(b,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(8) })
 }
 private fun button(title:String,color:Int,enabled:Boolean=true,action:()->Unit) {
  val b=Button(this).apply { text=title; isAllCaps=false; isEnabled=enabled; textSize=14f; setPadding(dp(12),dp(8),dp(12),dp(8)); minHeight=dp(48); setTextColor(FaarAppearance.contentColorFor(color)); background=FaarAppearance.artSurface(this@MainActivity,color,14,accent); setOnClickListener { action() }; FaarAppearance.applyInteractiveFeedback(this,14,accent) }
  root.addView(b,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(8) })
 }
 private fun label(value:String,size:Float,color:Int,bold:Boolean=false)=TextView(this@MainActivity).apply {
  text=value; textSize=size; setTextColor(color); typeface=FaarAppearance.typefaceFor(this@MainActivity,bold); setPadding(0,dp(5),0,dp(5)); letterSpacing=if(size<=12f) 0.015f else 0f
 }
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun confirmProjectionStartup(attempt:Int) {
  if(isFinishing || isDestroyed || !::statusText.isInitialized) return
  if(ProjectionService.isRunning) {
   statusText.text="屏幕采集已启动并正在运行。"
   refreshStatus()
   return
  }
  val error=ProjectionService.lastStartupError
  val reason=ProjectionService.lastStopReason
  if(!error.isNullOrBlank() || !reason.isNullOrBlank()) {
   statusText.text="屏幕采集未能保持运行：${reason ?: "启动失败"}" +
    if(error.isNullOrBlank()) "" else "\n$error"
   refreshStatus()
   return
  }
  if(attempt<12) mainHandler.postDelayed({ confirmProjectionStartup(attempt+1) },500L)
  else {
   statusText.text="系统授权已返回，但尚未确认屏幕采集服务运行。请检查前台服务通知与系统后台限制。"
   refreshStatus()
  }
 }
 @Deprecated("Legacy result callback retained for compatibility")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
  super.onActivityResult(requestCode,resultCode,data)
  if(requestCode!=this.requestCode) return
  if(resultCode==RESULT_OK && data!=null) {
   val serviceIntent=Intent(this,ProjectionService::class.java).apply {
    putExtra(ProjectionService.EXTRA_RESULT_CODE,resultCode); putExtra(ProjectionService.EXTRA_RESULT_DATA,data)
   }
   try {
    startForegroundService(serviceIntent)
    if(::statusText.isInitialized) statusText.text="屏幕授权已开启，正在启动视频与控制服务…"
    statusTextOrToast("屏幕采集正在启动…")
    mainHandler.postDelayed({ confirmProjectionStartup(0) },500L)
   } catch(error:Exception) {
    val detail=error.message?.take(160) ?: error.javaClass.simpleName
    if(::statusText.isInitialized) statusText.text="屏幕采集启动失败：$detail"
    statusTextOrToast("屏幕采集启动失败：$detail")
   }
  } else {
   if(::statusText.isInitialized) statusText.text="你未授予屏幕采集权限，FAAR 未读取屏幕。可返回控制中心后重新启动。"
   statusTextOrToast("未授权屏幕采集，FAAR 未读取屏幕。")
  }
 }
}