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
   if (ProjectionService.isRunning && !ProjectionService.frameSnapshotAvailable) {
    previewText.text = ProjectionService.frameSnapshotError?.let { "画面解码失败：$it" }
     ?: "屏幕视频已启动，正在等待画面解码器输出首帧…"
   } else if(ProjectionService.isRunning && previewBusy.compareAndSet(false,true)) {
    try {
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
        } else if(previewActive) mainHandler.post {
         previewText.text="收到画面数据，但 JPEG 解码失败。"
        }
       } else if(previewActive) mainHandler.post {
        previewText.text=ProjectionService.frameSnapshotError?.let { "画面解码失败：$it" }
         ?: "屏幕视频已启动，正在等待首张有效画面…"
       }
      }
     } catch(error:Exception) {
      if(previewActive) mainHandler.post {
       previewText.text="画面帧连接失败："+(error.message ?: error.javaClass.simpleName).take(120)
      }
     } finally { previewBusy.set(false) }
     }
    } catch (rejected: java.util.concurrent.RejectedExecutionException) {
     previewBusy.set(false)
     if (previewActive) mainHandler.post { previewText.text = "画面预览任务已停止，请重新打开屏幕面板。" }
    }
   } else if(!ProjectionService.isRunning) {
    previewImage.setImageDrawable(null)
    previewText.text=ProjectionService.lastStartupError?.let { "屏幕采集未启动：$it" }
     ?: "启动屏幕视频后，这里会显示实时画面。"
   }
   mainHandler.postDelayed(this,1000)
  }
 }
 private val requestCode=4101
 private val agreementVersion="4.4.0"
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
   requestScreenCapture()
  } else if(intent.getBooleanExtra("open_ai_center",false)) buildAiCenter()
  else if(intent.getBooleanExtra("open_mcp_manager",false)) buildMcpConnectorManager()
  else if(intent.getBooleanExtra("open_developer",false)) buildDeveloperMode()
  else buildDashboard()
 }
 override fun onResume() {
  super.onResume()
  applyPalette()
  agreementAccepted=hasAcceptedAgreement()
  applyDisplayPreferences()
  if(agreementAccepted && nativeRefreshBusy.compareAndSet(false,true)) {
   try {
    Thread({
     try {
      NativeCapabilityRuntime.initialize(applicationContext)
      NativeCapabilityRuntime.refresh()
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
  root.post { if (!isFinishing && !isDestroyed) FaarAppearance.applyTextContrast(root,bg) }
  return root
 }
 private fun buildAgreementGate() {
  agreementViewed=false
  newRoot()
  root.addView(label("Android AI Access",25f,primary,true))
  root.addView(label("ANDROID NATIVE AI ACCESS",11f,accent,true))
  card {
   addView(label("欢迎使用 Android AI Access",21f,primary,true))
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
  root.addView(label("FAAR（Feiyu Android Agent Runtime）是一款将 Android 部分原生功能接入 AI 的专业技术应用，面向开发者、研究人员及具备相关技术能力的使用者。它把屏幕感知、无障碍界面信息、蓝牙数据和设备状态等能力，通过受权限控制的接口提供给 AI，使 AI 能在用户授权范围内理解设备上下文并调用相应功能。\n\n一、使用者责任\n使用者应自行了解软件功能，并对自己的安装、配置、授权、部署及实际使用行为负责。使用者必须确保其行为符合所在地法律法规、设备所有者授权及相关平台规则。\n\n二、自动化与 AI 风险\nAI 模型可能产生错误判断或不适当的操作指令。使用者应自行评估并监督自动化操作，对通过本软件发起的点击、滑动、输入及其他设备操作负责。请勿在未经监督的情况下将本软件用于可能造成重大损失或不可逆后果的场景。\n\n三、权限与隐私\n屏幕采集及无障碍控制需要使用者主动授予 Android 系统权限。使用者应确保已取得必要授权，并妥善处理屏幕画面、个人信息、凭据及其他数据。配对密钥不得泄露给不可信对象。\n\n四、第三方组件\nAI 模型、连接器、插件及外部服务可能由第三方独立提供和维护。使用者应自行核实来源、许可、权限及安全性。项目发布者不控制第三方组件的行为、服务可用性或其输出结果。\n\n五、软件现状与责任边界\n本项目按现状提供，可能存在错误、中断或与特定设备、系统版本及第三方服务不兼容的情况。项目发布者不对使用者自行部署、修改、组合或超出项目控制范围的使用结果作出保证。适用法律不允许排除或限制的责任不受本条影响。\n\n六、禁止用途\n不得利用本软件侵犯他人隐私、未经授权控制设备、规避安全措施、破坏服务或从事其他违法活动。\n\n七、用户行为与责任边界\n你对自己通过本软件发起、配置、授权或监督的操作及其后果负责，包括 AI 输出、自动化指令、第三方模型、插件和连接器调用，以及由此造成的设备变化、数据损失、账户或财产影响。开发者不控制你的具体使用行为，不对你违法、违规、未经授权或违反第三方规则的使用行为承担责任；第三方服务的行为、处理方式和结果由相应提供方负责。对于开发者依法应承担或法律不得排除的责任，不作免责承诺。\n\n继续使用即表示你确认已阅读并理解本协议。若不同意，请退出软件。",14f,primary))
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
   intent.getBooleanExtra("open_mcp_manager",false) -> buildMcpConnectorManager()
   else -> buildDashboard()
  }
  if (::previewImage.isInitialized && ::previewText.isInitialized) {
   previewActive=true
   mainHandler.post(previewLoop)
  }
 }
 private fun buildAgreementGateAfterReading() {
  newRoot()
  root.addView(label("Android AI Access",25f,primary,true))
  root.addView(label("ANDROID NATIVE AI ACCESS",11f,accent,true))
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
  root.addView(label("Android AI Access",25f,primary,true))
  root.addView(label("ANDROID NATIVE AI ACCESS",11f,accent,true))
  card {
   addView(label("AI 接入中心",18f,primary,true))
   addView(label("管理 AI 模型 API 与工具服务。优先提供中国大陆可访问的平台，同时保留国际服务和自定义接口。",13f,muted))
   button("打开 AI 接入中心",accent) { buildAiCenter() }
  }
  card {
   addView(label("设置",18f,primary,true))
   addView(label("常规选项与开发者功能入口。",13f,muted))
   button("打开设置",accent) { buildSettings() }
  }
  card {
   addView(label("运行总览",18f,primary,true))
   statusText=label("正在读取状态…",13f,muted); addView(statusText)
   videoText=label("",14f,primary,true); addView(videoText)
   accessText=label("",14f,primary,true); addView(accessText)
  }
  card {
   addView(label("屏幕视频",18f,primary,true))
   addView(label("通过 Android 系统授权捕获真实屏幕，编码为 H.264 视频流。",13f,muted))
   button("授权并启动视频",accent) {
    val manager=getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    startActivityForResult(manager.createScreenCaptureIntent(),requestCode)
   }
   button("停止视频与控制桥",panel) {
    stopService(Intent(this@MainActivity,ProjectionService::class.java)); previewImage.setImageDrawable(null); previewText.text="屏幕视频已停止。"; refreshStatus()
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
  root.post { if (!isFinishing && !isDestroyed) FaarAppearance.applyTextContrast(root,bg) }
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
 private fun applyDisplayPreferences() {
  val prefs=getSharedPreferences("faar_settings",Context.MODE_PRIVATE)
  if(prefs.getBoolean("keep_screen_awake",false)) window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  else window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  val immersive=prefs.getBoolean("immersive_console",true)
  if(android.os.Build.VERSION.SDK_INT>=30) {
   val controller=window.insetsController ?: return
   controller.systemBarsBehavior=android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
   if(immersive) controller.hide(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars())
   else controller.show(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars())
  } else {
   @Suppress("DEPRECATION")
   window.decorView.systemUiVisibility=if(immersive) (android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY) else 0
  }
  if(android.os.Build.VERSION.SDK_INT>=28) {
   val attrs=window.attributes
   attrs.layoutInDisplayCutoutMode=if(immersive) android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES else android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
   window.attributes=attrs
  }
 }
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
   developerEntry(this,"MCP 连接器管理","添加远程或本机 MCP 服务，读取工具目录并管理启用状态。")
   developerEntry(this,"调试与实验选项","实验功能的启用原则、日志脱敏和安全停止机制。")
  }
  button("返回设置",accent) { buildSettings() }
 }
 private fun developerEntry(target:LinearLayout,title:String,description:String) {
  buttonIn(target,title+"  ›",accent) {
   if(title=="MCP 连接器管理") buildMcpConnectorManager() else buildDeveloperDetail(title,description)
  }
 }
 private fun buildMcpConnectorManager() {
  newRoot()
  root.addView(label("MCP 连接器管理",24f,primary,true))
  root.addView(label("管理 AI 可调用的外部工具服务。添加时会读取 tools/list；工具执行前仍会逐次显示服务、工具和参数并等待你确认。",13f,muted))
  val connectors=McpConnectorStore.all(this)
  if(connectors.isEmpty()) {
   card {
    addView(label("尚未添加连接器",16f,primary,true))
    addView(label("可添加 HTTPS 远程服务，或本机 localhost/127.0.0.1 服务。远程 HTTP 地址会被拒绝。",12f,muted))
   }
  }
  connectors.forEach { connector ->
   card {
    addView(label(connector.name,16f,primary,true))
    addView(label(connector.endpoint,11f,muted))
    addView(label("${if(connector.enabled) "已启用" else "已停用"} · ${connector.toolCount} 个工具",12f,if(connector.enabled) accent else muted,true))
    button(if(connector.enabled) "停用连接器" else "启用连接器",panel) {
     McpConnectorStore.setEnabled(this@MainActivity,connector.id,!connector.enabled)
     buildMcpConnectorManager()
    }
    button("删除连接器",panel) {
     android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@MainActivity))
      .setTitle("删除 MCP 连接器")
      .setMessage("删除「${connector.name}」及本机保存的连接器密钥？")
      .setNegativeButton("取消",null)
      .setPositiveButton("删除") { _,_ ->
       McpConnectorStore.remove(this@MainActivity,connector.id)
       buildMcpConnectorManager()
      }.create().also { FaarAppearance.showReadableDialog(it) }
    }
   }
  }
  button("＋ 添加 MCP 连接器",accent) { buildMcpConnectorEditor() }
  button("返回开发者中心",panel) { buildDeveloperMode() }
 }

 private fun buildMcpConnectorEditor() {
  newRoot()
  root.addView(label("添加 MCP 连接器",24f,primary,true))
  root.addView(label("只接受 HTTPS 远程地址，或 localhost/127.0.0.1 本机地址。保存前会读取工具目录；密钥使用 Android Keystore 加密。",13f,muted))
  fun addField(title:String,hintText:String,secret:Boolean=false):EditText {
   root.addView(label(title,13f,primary,true))
   val input=EditText(this).apply {
    hint=hintText
    textSize=14f
    setTextColor(primary)
    setHintTextColor(muted)
    setPadding(dp(12),dp(10),dp(12),dp(10))
    background=FaarAppearance.artSurface(this@MainActivity,panel,12,accent)
    if(secret) inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
   }
   root.addView(input,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(5); bottomMargin=dp(10) })
   return input
  }
  val name=addField("连接器名称","例如：本机开发工具")
  val id=addField("连接器 ID（小写字母/数字/连字符）","例如：local-tools")
  val endpoint=addField("MCP Endpoint URL","https://example.com/mcp")
  val token=addField("Bearer Token（可选）","仅在服务要求时填写",true)
  val status=label("填写信息后添加。",12f,muted)
  root.addView(status)
  val save=Button(this).apply {
   text="读取工具目录并保存"; isAllCaps=false
   setTextColor(FaarAppearance.contentColorFor(accent))
   background=FaarAppearance.artSurface(this@MainActivity,accent,14,accent)
   setOnClickListener {
    val n=name.text.toString().trim()
    val key=id.text.toString().trim()
    val url=endpoint.text.toString().trim()
    val secret=token.text.toString()
    if(n.isBlank()||key.isBlank()||url.isBlank()) {
     status.text="名称、ID 和 Endpoint URL 都必须填写。"; return@setOnClickListener
    }
    isEnabled=false
    status.text="正在连接 MCP 服务并读取 tools/list…"
    Thread({
     try {
      val tools=McpHttpClient.listTools(url,secret)
      McpConnectorStore.save(this@MainActivity,key,n,url,secret,tools)
      runOnUiThread {
       if(!isFinishing&&!isDestroyed) {
        status.text="已读取 ${tools.size} 个工具并保存连接器。"
        buildMcpConnectorManager()
       }
      }
     } catch(error:Exception) {
      runOnUiThread {
       if(!isFinishing&&!isDestroyed) {
        isEnabled=true
        status.text="添加失败：${error.message ?: error.javaClass.simpleName}"
       }
      }
     }
    },"FAAR-MCP-Connector-Discovery").start()
   }
  }
  root.addView(save,LinearLayout.LayoutParams(-1,dp(50)).apply { topMargin=dp(10) })
  button("取消",panel) { buildMcpConnectorManager() }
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
 private data class AiProvider(val id:String,val name:String,val region:String,val baseUrl:String,val model:String,val consoleUrl:String,val protocol:String,val note:String)
 private val aiProviders=listOf(
  AiProvider("deepseek","DeepSeek","中国大陆","https://api.deepseek.com","","https://platform.deepseek.com/api_keys","OpenAI 兼容","通过 HTTPS API 直接连接；模型名称和可用性以控制台为准，托管 API 按服务商政策计费。"),
  AiProvider("qwen","阿里云百炼 / Qwen","中国大陆","https://dashscope.aliyuncs.com/compatible-mode/v1","","https://bailian.console.aliyun.com/","OpenAI 兼容","北京地域 API Key 与国际地域 Key 不通用。"),
  AiProvider("zhipu","智谱 BigModel / GLM","中国大陆","https://open.bigmodel.cn/api/paas/v4","","https://open.bigmodel.cn/","OpenAI 兼容","以智谱控制台当前开放的模型 ID 为准。"),
  AiProvider("moonshot","月之暗面 / Kimi","中国大陆","https://api.moonshot.cn/v1","","https://platform.moonshot.cn/","OpenAI 兼容","大陆站与国际站账号、端点可能不同。"),
  AiProvider("siliconflow","硅基流动 SiliconFlow","中国大陆","https://api.siliconflow.cn/v1","","https://cloud.siliconflow.cn/","OpenAI 兼容","模型 ID 从控制台模型广场复制。"),
  AiProvider("volcengine","火山引擎方舟 / 豆包","中国大陆","https://ark.cn-beijing.volces.com/api/v3","","https://console.volcengine.com/ark","OpenAI 兼容","通常需要填写控制台创建的推理接入点 ID 作为模型名。"),
  AiProvider("baidu","百度智能云千帆","中国大陆","","","https://qianfan.baidubce.com/","平台专用 / 兼容接口","不同模型和接口版本可能使用不同鉴权方式，暂需按控制台填写完整端点。"),
  AiProvider("tencent","腾讯混元（兼容端点）","中国大陆","","","https://console.cloud.tencent.com/hunyuan","OpenAI 兼容端点（需手动填写）","请在控制台确认兼容接口地址，并填写对应模型或推理接入点 ID；未填写端点时无法调用。"),
  AiProvider("openai","OpenAI API","国际服务","https://api.openai.com/v1","","https://platform.openai.com/api-keys","OpenAI 兼容","需要服务所在地支持访问；不保证中国大陆网络可直连。"),
  AiProvider("anthropic","Anthropic API / Claude","国际服务","https://api.anthropic.com/v1","","https://console.anthropic.com/","Anthropic Messages","使用独立协议，不能直接当作 OpenAI Chat Completions。"),
  AiProvider("gemini","Google AI Studio / Gemini","国际服务","https://generativelanguage.googleapis.com/v1beta","","https://aistudio.google.com/apikey","Gemini generateContent","Google 服务在中国大陆可能无法直接访问；也可手动填写 /v1beta/openai 兼容端点。"),
  AiProvider("custom","自定义 OpenAI 兼容服务","自定义","https://your-endpoint.example/v1","","","OpenAI 兼容","可填写本地模型服务、企业网关或其他兼容端点。")
 )
 private fun verifyProjectionStartup(attempt:Int=0) {
  if (isFinishing || isDestroyed) return
  when {
   ProjectionService.isRunning -> {
    when {
     ProjectionService.frameSnapshotAvailable -> {
      if (::statusText.isInitialized) statusText.text = "屏幕采集、解码与 JPEG 首帧均已就绪。"
      if (attempt == 0) statusTextOrToast("屏幕画面已就绪")
     }
     !ProjectionService.frameSnapshotError.isNullOrBlank() -> {
      if (::statusText.isInitialized) statusText.text = "屏幕视频已运行，但画面解码失败：${ProjectionService.frameSnapshotError}"
      if (attempt == 0) statusTextOrToast("屏幕服务已启动，但画面解码失败")
     }
     attempt < 12 -> {
      if (::statusText.isInitialized) statusText.text = "屏幕视频服务已运行，正在等待第一张有效画面…"
      if (attempt == 0) statusTextOrToast("屏幕服务已启动，正在等待首帧")
      mainHandler.postDelayed({ verifyProjectionStartup(attempt + 1) }, 500)
     }
     else -> {
      if (::statusText.isInitialized) statusText.text = "屏幕服务已运行，但 6 秒内没有收到有效画面帧；请查看解码/帧快照错误状态。"
     }
    }
   }
   !ProjectionService.lastStartupError.isNullOrBlank() -> {
    val detail = ProjectionService.lastStartupError!!
    if (::statusText.isInitialized) statusText.text = "屏幕采集启动失败：$detail"
    statusTextOrToast("屏幕采集启动失败：$detail")
   }
   attempt < 12 -> mainHandler.postDelayed({ verifyProjectionStartup(attempt + 1) }, 500)
   else -> {
    val detail = "服务未能在 6 秒内进入运行状态；请查看本机活动记录中的屏幕采集失败原因。"
    if (::statusText.isInitialized) statusText.text = detail
    statusTextOrToast(detail)
   }
  }
 }
 private fun requestScreenCapture() {
  if(ProjectionService.isRunning) {
   statusTextOrToast("屏幕采集已在运行，无需重复授权。")
   if(::statusText.isInitialized) refreshStatus()
   return
  }
  if(!getSharedPreferences("faar_settings",Context.MODE_PRIVATE).getBoolean("runtime_master_enabled",false)) {
   statusTextOrToast("请先开启 FAAR 总开关"); finish(); return
  }
  val manager=getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
  startActivityForResult(manager.createScreenCaptureIntent(),requestCode)
 }
 private fun buildAiCenter() {
  newRoot()
  val header=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=android.view.Gravity.END }
  val exit=TextView(this).apply {
   text="×"
   textSize=25f
   gravity=android.view.Gravity.CENTER
   setTextColor(primary)
   minWidth=dp(48)
   minHeight=dp(44)
   contentDescription="退出 AI 接入中心"
   setOnClickListener { finish() }
  }
  header.addView(exit)
  root.addView(header,LinearLayout.LayoutParams(-1,dp(44)))
  root.addView(label("AI 接入中心",25f,primary,true))
  root.addView(label("FAAR 不绑定任何单一模型厂商。你可以选择下方服务商，也可以填写兼容 API、自建网关或本地模型端点。",13f,muted))
   root.addView(label("可配置托管 API、自建网关或本地模型端点。托管服务的费用由对应服务商决定；本地模型则由你自行提供算力。",12f,muted))
  card {
   addView(label("中国大陆 · 优先",17f,primary,true))
   aiProviders.filter { it.region=="中国大陆" }.forEach { p ->
    buttonIn(this,p.name+"  ·  "+p.protocol,accent) { buildProviderConfig(p) }
   }
  }
  card {
   addView(label("国际服务 · 需自行确认网络可达",17f,primary,true))
   aiProviders.filter { it.region=="国际服务" }.forEach { p ->
    buttonIn(this,p.name,accent) { buildProviderConfig(p) }
   }
  }
  card {
   addView(label("自定义与本地模型",17f,primary,true))
   buttonIn(this,"自定义 OpenAI 兼容接口",accent) { buildProviderConfig(aiProviders.first { it.id=="custom" }) }
   addView(label("本机 Ollama 等 OpenAI 兼容服务可使用 http://127.0.0.1:11434/v1，localhost 自定义端点可不填 API Key；远程服务必须使用 HTTPS 并配置密钥。请勿将无认证的本地推理端口暴露到公网。",12f,muted))
  }
 }
 private fun buildProviderConfig(p:AiProvider) {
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
  if(AiProviderStore.get(this,p.id).isNotEmpty()) key.hint="已保存密钥；输入新密钥可替换"
  val currentModels=AiModelSelectionStore.read(
   prefs.getString(p.id+"_models",null),prefs.getString(p.id+"_model","")
  )
  card {
   addView(label("API Base URL",14f,muted,true))
   addView(base,LinearLayout.LayoutParams(-1,-2))
   addView(label("API Key",14f,muted,true))
   addView(key,LinearLayout.LayoutParams(-1,-2))
   addView(label(
    if(currentModels.isEmpty()) "尚未导入模型目录" else "已配置 "+currentModels.size+" 个模型；添加或刷新时会一次性导入完整目录。",
    12f,muted
   ))
   buttonIn(this,"添加提供商并导入全部模型",accent) {
    importProviderCatalog(p,base.text.toString().trim(),key.text.toString())
   }
   buttonIn(this,"刷新完整模型目录",panel) {
    importProviderCatalog(p,base.text.toString().trim(),key.text.toString())
   }
   if(currentModels.isNotEmpty()) {
    buttonIn(this,"查看已导入模型（"+currentModels.size+"）",panel) {
     android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@MainActivity))
      .setTitle(p.name+" · 已导入模型")
      .setItems(currentModels.toTypedArray(),null)
      .setPositiveButton("关闭",null).create().also { FaarAppearance.showReadableDialog(it) }
    }
   }
  }
  card {
   addView(label("API Key",15f,primary,true))
   addView(label("前往模型厂商获取 API Key，再返回这里填写。密钥使用 Android Keystore 加密保存在本机。",12f,muted))
   if(p.consoleUrl.isNotBlank()) buttonIn(this,"前往厂商获取 API Key",accent) {
    try { startActivity(Intent(Intent.ACTION_VIEW,android.net.Uri.parse(p.consoleUrl))) }
    catch(_:Exception) { statusTextOrToast("无法打开浏览器") }
   }
   buttonIn(this,"删除本机保存的密钥",panel) {
    AiProviderStore.remove(this@MainActivity,p.id)
    statusTextOrToast("已删除本机保存的密钥")
   }
  }
  button("返回 AI 接入中心",accent) { buildAiCenter() }
 }

 private fun importProviderCatalog(p:AiProvider,endpoint:String,enteredKey:String) {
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
     this,p.id,endpoint,effectiveKey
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
  val access=FaarAccessibilityService.active!=null
  val pairedTouchAllowed=PairedAutomationPolicy.isAllowed(
   runtimeMasterEnabled=prefs.getBoolean("runtime_master_enabled",false),
   highPrivilegeEnabled=prefs.getBoolean("high_privilege_mode",false),
   consentEnabled=prefs.getBoolean("allow_paired_automation",false),
   accessibilityServiceEnabled=access
  )
  videoText.text=if(video) "● 视频采集：运行中" else "○ 视频采集：未启动"
  videoText.setTextColor(if(video) Color.rgb(104,220,164) else muted)
  accessText.text=if(access) "● Android 无障碍服务：已启用" else "○ Android 无障碍服务：未启用"
  accessText.setTextColor(if(access) Color.rgb(104,220,164) else muted)
  statusText.text=buildString {
   append("本机指令桥 18766 · ")
   append(if(BridgeServer.isRunning()) "已监听" else "未监听")
   append("\n配对 Agent 点击/滑动：")
   append(if(pairedTouchAllowed) "持续授权中（不会逐次弹窗）" else "未完整授权")
   if(video) append("\n视频端口 18765 · 画面快照端口 18767 · H.264 采集运行中")
   else append("\n屏幕采集未启动；原生设备数据桥仍可独立使用。")
  }
 }
 private fun card(content:LinearLayout.()->Unit) {
  val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(18),dp(18),dp(18),dp(18)); background=FaarAppearance.artSurface(this@MainActivity,panel,18,accent); clipToOutline=true; clipChildren=true; clipToPadding=true; content() }
  root.addView(box,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(11) })
 }
 private fun buttonIn(target:LinearLayout,title:String,color:Int,action:()->Unit) {
  val b=Button(this).apply { text=title; isAllCaps=false; textSize=14f; typeface=FaarAppearance.typefaceFor(this@MainActivity); setPadding(dp(12),dp(8),dp(12),dp(8)); minHeight=dp(48); setTextColor(FaarAppearance.contentColorFor(color)); background=FaarAppearance.artSurface(this@MainActivity,color,14,accent); clipToOutline=true; setOnClickListener { action() } }
  target.addView(b,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(8) })
 }
 private fun button(title:String,color:Int,enabled:Boolean=true,action:()->Unit) {
  val b=Button(this).apply { text=title; isAllCaps=false; isEnabled=enabled; textSize=14f; setPadding(dp(12),dp(8),dp(12),dp(8)); minHeight=dp(48); setTextColor(FaarAppearance.contentColorFor(color)); background=FaarAppearance.artSurface(this@MainActivity,color,14,accent); clipToOutline=true; setOnClickListener { action() } }
  root.addView(b,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(8) })
 }
 private fun label(value:String,size:Float,color:Int,bold:Boolean=false)=TextView(this@MainActivity).apply {
  text=value; textSize=size; setTextColor(color); typeface=FaarAppearance.typefaceFor(this@MainActivity,bold); setPadding(0,dp(5),0,dp(5)); letterSpacing=if(size<=12f) 0.015f else 0f
 }
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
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
    if(::statusText.isInitialized) statusText.text="屏幕授权已收到，正在检查采集服务与首帧解码…"
    verifyProjectionStartup()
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