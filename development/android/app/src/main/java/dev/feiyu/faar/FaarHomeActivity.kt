package dev.feiyu.faar

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.os.PowerManager
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.media.AudioManager
import java.util.Locale

// FAAR visual system: compact launchpad, focused workspaces, and native Android surfaces.
class FaarHomeActivity : Activity() {
 private var pendingVoicePreviewCancel: (() -> Unit)? = null
 private var voicePreviewGeneration = 0L
 private var bg=Color.rgb(5,7,12); private var surface=Color.rgb(18,22,30)
 private var blue=Color.rgb(112,178,255); private var white=Color.rgb(222,229,239); private var muted=Color.rgb(139,151,169)
 private var navColor=Color.rgb(10,13,19); private var heroStart=Color.rgb(20,38,61); private var heroEnd=Color.rgb(14,21,33)
 private var selectedTheme="system"
 private var darkAppearance=false
 private lateinit var body:LinearLayout; private lateinit var nav:LinearLayout; private var page="home"
 private var activeScrollView:ScrollView?=null
 private var nativeCenterGeneration=0L
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  selectedTheme=getSharedPreferences("faar_settings",MODE_PRIVATE).getString("appearance","system") ?: "system"
  applyPalette()
  applyWindowPalette()
  val legal=getSharedPreferences("faar_legal",MODE_PRIVATE)
  if(legal.getString("accepted_version","")!="4.3.0") {
   // Reuse the single canonical legal gate; do not show a second, abbreviated
   // consent dialog that can overwrite the current agreement version.
   startActivity(Intent(this,FaarLegalActivity::class.java))
   finish()
   return
  }
  show(intent.getStringExtra("page") ?: "home")
 }
 private fun previewVoice(text: String) {
  val generation = ++voicePreviewGeneration
  pendingVoicePreviewCancel?.invoke()
  var completed = false
  val cancel = VoiceOutputEngine.speakWhenReady(this, text) { started ->
   if (generation == voicePreviewGeneration) {
    completed = true
    pendingVoicePreviewCancel = null
    if(!started && !isFinishing && !isDestroyed) runOnUiThread { dialog("语音引擎不可用", VoiceOutputEngine.lastError() ?: "请检查 Android 系统 TTS 引擎和中文语音数据。") }
   }
  }
  if (generation == voicePreviewGeneration) pendingVoicePreviewCancel = if (completed) null else cancel
 }
 override fun onDestroy() { voicePreviewGeneration++; pendingVoicePreviewCancel?.invoke(); pendingVoicePreviewCancel=null; super.onDestroy() }
 override fun onResume() {
  super.onResume()
  if (::body.isInitialized) {
   selectedTheme=getSharedPreferences("faar_settings",MODE_PRIVATE).getString("appearance","system") ?: "system"
   applyPalette()
   applyWindowPalette()
   applyDisplayPreferences()
   show(page)
  }
 }
 private fun show(id:String) {
  val previousScrollY=if(id==page) activeScrollView?.scrollY ?: 0 else 0
  page=id
  val shell=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(bg) }
  val scroll=ScrollView(this).apply { isFillViewport=true; clipToPadding=false }
  activeScrollView=scroll
  val gutter=dp(FaarAppearance.horizontalGutterDp(this))
  val maxWidth=FaarAppearance.contentMaxWidthDp(this)
  body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(gutter,dp(18),gutter,dp(24)) }
  val bodyWidth=if(maxWidth==Int.MAX_VALUE) -1 else dp(maxWidth)
  scroll.addView(body,android.widget.FrameLayout.LayoutParams(bodyWidth,-2).apply { if(bodyWidth>0) gravity=Gravity.CENTER_HORIZONTAL })
  shell.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  val compactHeight=FaarAppearance.isCompactHeight(this)
  nav=LinearLayout(this).apply {
   orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER
   background=FaarAppearance.artSurface(this@FaarHomeActivity,navColor,18,blue)
   setPadding(dp(5),dp(if(compactHeight) 3 else 7),dp(5),dp(if(compactHeight) 3 else 7))
  }
  shell.addView(nav,LinearLayout.LayoutParams(-1,-2)); setContentView(shell)
  // Android 15+ enforces edge-to-edge for modern target SDKs. Keep the entire
  // app shell (including its own bottom tab bar) inside the system-bar safe area.
  shell.setOnApplyWindowInsetsListener { view, insets ->
   if (android.os.Build.VERSION.SDK_INT >= 30) {
    val bars = insets.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout())
    view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
   } else {
    @Suppress("DEPRECATION")
    view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
     insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
   }
   insets
  }
  shell.requestApplyInsets()
  scroll.post { scroll.scrollTo(0,previousScrollY) }
  when(id) { "device"->device(); "native"->nativeCenter(); "ai"->ai(); "ai_capabilities"->aiCapabilities(); "collaboration"->collaboration(); "permissions"->permissionsCenter(); "activity"->activityCenter(); "plugins"->plugins(); "settings"->settings(); else->overview() }
  val selectedTab=when(page) {
   "device" -> "native"
   "ai_capabilities" -> "ai"
   "permissions","activity","plugins","settings" -> "settings"
   "collaboration" -> "home"
   else -> page
  }
  listOf(
   Triple("home","⌂","大厅"),
   Triple("native","◈","原生"),
   Triple("ai","✳","接入"),
   Triple("chat","☰","聊天"),
   Triple("settings","⚙","设置")
  ).forEach { (key,glyph,title)->
   val selected=selectedTab==key
   val item=LinearLayout(this).apply {
    orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER
    setPadding(0,dp(if(compactHeight) 3 else 5),0,dp(if(compactHeight) 3 else 5))
    minimumHeight=dp(48); background=null
    isClickable=true; isFocusable=true
    setOnClickListener {
     if(key=="chat") startActivity(Intent(this@FaarHomeActivity,AiChatActivity::class.java))
     else show(key)
    }
   }
   item.addView(t(glyph,19f,if(selected) blue else muted,true).apply { gravity=Gravity.CENTER })
   item.addView(t(title,10.5f,if(selected) white else muted,selected).apply { gravity=Gravity.CENTER })
   item.addView(View(this).apply {
    setBackgroundColor(if(selected) blue else Color.TRANSPARENT)
   },LinearLayout.LayoutParams(dp(if(selected) 20 else 8),dp(2)).apply { topMargin=dp(4) })
   nav.addView(item,LinearLayout.LayoutParams(0,-2,1f).apply {
    leftMargin=dp(3); rightMargin=dp(3)
   })
  }
  val renderedShell = shell
  val renderedBackground = bg
  renderedShell.post {
   if (renderedShell.isAttachedToWindow) {
    runCatching { FaarAppearance.applyTextContrast(renderedShell, renderedBackground) }
   }
  }
 }
 private fun overview() {
  // Guided setup: make the next useful action unmistakable.
  val pm=getSystemService(POWER_SERVICE) as PowerManager
  val batteryReady=android.os.Build.VERSION.SDK_INT<23 || pm.isIgnoringBatteryOptimizations(packageName)
  val accessibilityReady=FaarAccessibilityService.active!=null
  val captureReady=ProjectionService.isRunning && ProjectionService.frameSnapshotAvailable
  val bridgeReady=BridgeServer.isRunning()
  val aiConfigured=AiProviderCatalog.hasConfiguredProvider(this)
  val runtimeEnabled=getSharedPreferences("faar_settings",MODE_PRIVATE).getBoolean("runtime_master_enabled",false)
  val next=when {
   !runtimeEnabled -> 0
   !accessibilityReady -> 1
   !batteryReady -> 2
   !captureReady -> 3
   !aiConfigured -> 4
   else -> 5
  }

  val brand=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  val top=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
  val name=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  name.addView(t("FAAR",27f,white,true))
  name.addView(t("FEIYU ANDROID AGENT RUNTIME",9f,muted,true))
  top.addView(name,LinearLayout.LayoutParams(0,-2,1f))
  top.addView(t(if(bridgeReady) "● ONLINE" else "○ STANDBY",10f,if(bridgeReady) Color.rgb(82,190,145) else muted,true))
  brand.addView(top)
  brand.addView(t("让 AI 安全地理解并操作 Android。",13f,muted).apply{setPadding(0,dp(8),0,0)})
  body.addView(brand,lp().apply{bottomMargin=dp(14)})
  runtimeMasterCard(runtimeEnabled)

  val hero=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(20),dp(20),dp(20),dp(20));background=FaarAppearance.artSurface(this@FaarHomeActivity,surface,22,blue)}
  hero.addView(t("FAAR  /  GETTING STARTED",9f,blue,true).apply{setPadding(0,0,0,dp(8))})
  hero.addView(t(when(next) { 0 -> "先启用 FAAR"; 5 -> "设备已准备就绪"; else -> "完成初始化" },22f,white,true))
  hero.addView(t(when(next) {
   0 -> "打开运行总开关后，FAAR 才会启动本机能力服务；系统权限和具体操作授权仍由你分别控制。"
   1 -> "先启用无障碍服务。经你逐次确认后，FAAR 可读取可访问的界面结构并执行授权交互。"
   2 -> "再调整后台限制，降低系统中断采集与本机服务的概率。"
   3 -> "启动屏幕采集，建立实时画面会话。"
   4 -> "配置 AI 服务，让模型开始接入设备能力。"
   else -> "核心环境已就绪。现在可以进入 AI 会话，调用已授权的 Android 原生能力。"
  },12f,muted).apply{setPadding(0,dp(6),0,dp(15))})
  val primary=android.widget.Button(this).apply {
   text=when(next){0->"启用 FAAR 运行总开关";1->"第 1 步 · 启用无障碍";2->"第 2 步 · 设置后台运行";3->"第 3 步 · 启动屏幕采集";4->"第 4 步 · 配置 AI 服务";else->"打开实时会话"}
   isAllCaps=false;textSize=13f;minHeight=dp(46);setTextColor(FaarAppearance.contentColorFor(blue));background=rounded(blue,12);setPadding(dp(12),dp(4),dp(12),dp(4))
   setOnClickListener{when(next){0->setRuntimeMasterEnabled(true);1->startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));2->openBatterySettings();3->startActivity(Intent(this@FaarHomeActivity,MainActivity::class.java));4->show("ai");else->startActivity(Intent(this@FaarHomeActivity,MainActivity::class.java))}}
  }
  hero.addView(primary,LinearLayout.LayoutParams(-1,dp(46)))
  body.addView(hero,lp())

  section("初始化流程","按顺序完成。每一步都会显示当前状态。")
  setupStep(0,"启用 FAAR 运行总开关","控制本机服务是否运行；不会替你授予 Android 系统权限",runtimeEnabled,"启用 FAAR"){setRuntimeMasterEnabled(true)}
  setupStep(1,"启用无障碍服务","允许 FAAR 在逐次确认后读取界面结构、执行授权的点击与滑动",accessibilityReady,"打开系统无障碍设置"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}
  setupStep(2,"允许后台运行","减少系统回收，保持本机服务稳定",batteryReady,"调整电池限制"){openBatterySettings()}
  setupStep(3,"启动屏幕采集","由 Android 系统确认屏幕共享授权",captureReady,"进入实时会话"){startActivity(Intent(this,MainActivity::class.java))}
  setupStep(4,"配置 AI 服务","填写兼容 API 地址、模型 ID 与密钥",aiConfigured,"配置 AI 服务"){show("ai")}
  setupStep(5,"可选：本机能力接口","仅供外部 AI 客户端按需连接；应用内 AI 使用 Android 原生能力不依赖此配对",bridgeReady,"查看接口状态"){show("device")}

  section("协作工作区","需要多个模型独立分析与交叉复核时再进入")
  dashboardEntry("多 AI 协作","选择已配置模型，执行独立分析与结果交叉复核","collaboration")
  aiChatLobbyPanel()
 }
 private fun aiChatLobbyPanel() {
  section("AI 聊天","在大厅直接输入消息；完整聊天保留历史、附件与工具审批。")
  val hasModel=AiProviderCatalog.hasConfiguredProvider(this)
  val panel=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL
   setPadding(dp(14),dp(13),dp(14),dp(13))
   background=FaarAppearance.artSurface(this@FaarHomeActivity,surface,18,blue)
   clipChildren=true
   clipToPadding=true
  }
  panel.addView(t(if(hasModel) "模型服务已配置" else "尚未配置模型",
   12f,if(hasModel) Color.rgb(91,190,145) else blue,true))
  panel.addView(t(if(hasModel) "当前模型：${configuredAiSummary()}" else "先在“接入”中配置服务商、模型 ID 和 API Key。",
   11f,muted))
  val draft=android.widget.EditText(this).apply {
   hint="输入消息…"
   textSize=14f
   minLines=2
   maxLines=4
   setTextColor(white)
   setHintTextColor(muted)
   setPadding(dp(11),dp(9),dp(11),dp(9))
   background=FaarAppearance.artSurface(this@FaarHomeActivity,navColor,12,blue)
  }
  panel.addView(draft,lp().apply { topMargin=dp(9) })
  val actions=LinearLayout(this).apply {
   orientation=LinearLayout.HORIZONTAL
   gravity=Gravity.CENTER_VERTICAL
  }
  val sendDraft=android.widget.Button(this)
  sendDraft.text="发送"
  sendDraft.isAllCaps=false
  sendDraft.minHeight=dp(46)
  sendDraft.setTextColor(FaarAppearance.contentColorFor(blue))
  sendDraft.background=rounded(blue,12)
  sendDraft.setOnClickListener {
   val message=draft.text.toString().trim()
   if(message.isBlank()) {
    Toast.makeText(this@FaarHomeActivity,"先输入一条消息。",Toast.LENGTH_SHORT).show()
   } else if(sendDraft.isEnabled) {
    sendDraft.isEnabled=false
    val autoSend=AiProviderCatalog.hasConfiguredProvider(this@FaarHomeActivity)
    try {
     startActivity(Intent(this@FaarHomeActivity,AiChatActivity::class.java)
      .putExtra("draft_prompt",message).putExtra("auto_send",autoSend))
    } catch(error:Exception) {
     sendDraft.isEnabled=true
     Toast.makeText(this@FaarHomeActivity,
      "无法打开聊天页面：${error.message ?: error.javaClass.simpleName}",
      Toast.LENGTH_LONG).show()
    }
   }
  }
  actions.addView(sendDraft,LinearLayout.LayoutParams(0,dp(46),1f))
  val openChat=android.widget.Button(this).apply {
   text=if(hasModel) "完整聊天" else "配置模型"
   isAllCaps=false
   minHeight=dp(46)
   setTextColor(FaarAppearance.contentColorFor(navColor))
   background=FaarAppearance.artSurface(this@FaarHomeActivity,navColor,12,blue)
   setOnClickListener {
    if(!AiProviderCatalog.hasConfiguredProvider(this@FaarHomeActivity)) show("ai")
    else startActivity(Intent(this@FaarHomeActivity,AiChatActivity::class.java)
     .putExtra("draft_prompt",draft.text.toString().trim()))
   }
  }
  actions.addView(openChat,LinearLayout.LayoutParams(0,dp(46),1f).apply { leftMargin=dp(7) })
  panel.addView(actions,lp().apply { topMargin=dp(8) })
  panel.addView(t("只有点击“发送”才会把这条消息交给当前模型；屏幕、设备状态和文件不会自动附加。",
   10f,muted).apply { setPadding(0,dp(7),0,0) })
  body.addView(panel,lp())
 }

 private fun runtimeMasterCard(enabled:Boolean) {
  val card=LinearLayout(this).apply {
   orientation=LinearLayout.HORIZONTAL
   gravity=Gravity.CENTER_VERTICAL
   setPadding(dp(14),dp(10),dp(12),dp(10))
   background=FaarAppearance.artSurface(this@FaarHomeActivity,surface,15,blue)
  }
  val labels=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
  labels.addView(t("FAAR 运行总开关",14f,white,true))
  labels.addView(t(if(enabled) "已启用 · 本机服务可按授权运行" else "已关闭 · 自动化与本机服务暂停",11f,muted))
  card.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
  val toggle=android.widget.Switch(this).apply {
   text="运行"
   contentDescription="FAAR 运行总开关"
   textSize=11f
   setTextColor(white)
   minHeight=dp(44)
   minimumWidth=dp(64)
   setPadding(dp(3),0,dp(3),0)
   isChecked=enabled
   if(android.os.Build.VERSION.SDK_INT>=21) {
    thumbTintList=android.content.res.ColorStateList.valueOf(if(enabled) blue else muted)
    trackTintList=android.content.res.ColorStateList.valueOf(
     if(enabled) Color.argb(150,Color.red(blue),Color.green(blue),Color.blue(blue))
     else Color.argb(90,Color.red(muted),Color.green(muted),Color.blue(muted))
    )
   }
   setOnCheckedChangeListener { _, checked -> setRuntimeMasterEnabled(checked) }
  }
  card.addView(toggle)
  body.addView(card,lp().apply{bottomMargin=dp(12)})
 }
 private fun setRuntimeMasterEnabled(enabled:Boolean) {
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  synchronized(PairedAutomationPolicy) {
   prefs.edit().putBoolean("runtime_master_enabled",enabled).apply()
   if(!enabled) prefs.edit()
    .putBoolean("allow_paired_automation",false)
    .putBoolean("allow_paired_voice",false)
    .putBoolean("allow_paired_ble_export",false)
    .putBoolean("allow_ai_intents",false)
    .putBoolean("high_privilege_mode",false).apply()
  }
  if(!enabled) {
   stopService(Intent(this,ProjectionService::class.java))
   VoiceOutputEngine.stop()
  } else {
   try {
    Thread({
     try {
      BridgeServer.start(applicationContext)
      NativeCapabilityRuntime.initialize(applicationContext)
      NativeCapabilityRuntime.refresh()
     } catch(error:Exception) {
      try { AuditLog.record(applicationContext,"原生能力","首页运行总开关启动","FAILED",(error.message ?: error.javaClass.simpleName).take(240)) } catch(_:Exception) { }
     }
     runOnUiThread { if(!isFinishing && !isDestroyed && page=="home") show("home") }
    },"FAAR-Home-Runtime-Start").start()
   } catch(error:Exception) {
    try { AuditLog.record(applicationContext,"原生能力","首页运行总开关线程","FAILED",(error.message ?: error.javaClass.simpleName).take(240)) } catch(_:Exception) { }
   }
  }
  Toast.makeText(this,if(enabled) "FAAR 已启用；各项权限仍由你单独控制。" else "FAAR 已关闭，内部授权已撤销。",Toast.LENGTH_SHORT).show()
  show(page)
 }
 private fun setupStep(number:Int,title:String,detail:String,ready:Boolean,action:String,click:()->Unit) {
  val item=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(14),dp(13),dp(14),dp(13));background=FaarAppearance.artSurface(this@FaarHomeActivity,surface,14,blue);isClickable=true;isFocusable=true;setOnClickListener{click()}}
  val marker=TextView(this).apply{text=if(ready) "✓" else if(number==0) "●" else number.toString();textSize=13f;gravity=Gravity.CENTER;setTextColor(if(ready) Color.rgb(91,190,145) else blue);typeface=Typeface.DEFAULT_BOLD;background=rounded(navColor,10)}
  item.addView(marker,LinearLayout.LayoutParams(dp(34),dp(34)))
  val labels=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),0,dp(6),0)}
  labels.addView(t(title,13f,white,true))
  labels.addView(t(detail,10f,muted))
  item.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
  item.addView(t(if(ready) "已完成" else action,10f,if(ready) Color.rgb(91,190,145) else blue,true))
  body.addView(item,lp().apply{topMargin=dp(7)})
 }
 private fun dashboardEntry(title:String,detail:String,target:String) {
  val item=LinearLayout(this).apply {
   orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(15),dp(15),dp(14),dp(15))
   background=FaarAppearance.artSurface(this@FaarHomeActivity,surface,14,blue)
   isClickable=true;isFocusable=true;setOnClickListener{show(target)}
  }
  val labels=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  labels.addView(t(title,14f,white,true));labels.addView(t(detail,10f,muted))
  item.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
  item.addView(t("→",16f,muted,true))
  body.addView(item,lp().apply{bottomMargin=dp(7)})
 }
 private fun quickTile(title:String,subtitle:String,glyph:String,click:()->Unit):LinearLayout {
  val tile=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(13),dp(10),dp(9),dp(10));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(surface,Color.rgb((Color.red(surface)*0.94).toInt(),(Color.green(surface)*0.96).toInt(),(Color.blue(surface)*0.98).toInt()))).apply{cornerRadius=dp(18).toFloat();setStroke(dp(1),if(darkAppearance) Color.rgb(55,55,55) else Color.rgb(210,210,210))};isClickable=true;isFocusable=true;setOnClickListener{click()}}
  tile.addView(TextView(this).apply{text=glyph;textSize=22f;gravity=Gravity.CENTER;setTextColor(blue);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(heroStart,navColor)).apply{cornerRadius=dp(13).toFloat();setStroke(dp(1),Color.argb(38,Color.red(blue),Color.green(blue),Color.blue(blue)))}},LinearLayout.LayoutParams(dp(42),dp(46)))
  val labels=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(8),0,0,0)}
  labels.addView(t(title,14f,white,true))
  labels.addView(t(subtitle,10f,muted))
  tile.addView(labels)
  tile.elevation=dp(3).toFloat()
  return tile
 }
 private fun statusPill(label:String,ready:Boolean):LinearLayout {
  val pill=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(dp(7),dp(10),dp(7),dp(10));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(surface,navColor)).apply{cornerRadius=dp(14).toFloat();setStroke(dp(1),Color.argb(30,Color.red(blue),Color.green(blue),Color.blue(blue)))};elevation=dp(3).toFloat()}
  pill.addView(t(label,10f,muted,true))
  pill.addView(t(if(ready) "● 正常" else "○ 未启用",10f,if(ready) Color.rgb(91,219,165) else muted,true))
  return pill
 }

 private fun nativeCenter() {
  val generation=++nativeCenterGeneration
  header("原生能力中心","ANDROID NATIVE CAPABILITIES","FAAR 将 Android 系统与设备能力封装为统一接口；每项能力都会报告权限、可用性与执行边界。")
  nativeWorkspaceEntries()
  val runtimeEnabled=getSharedPreferences("faar_settings",MODE_PRIVATE).getBoolean("runtime_master_enabled",false)
  if(!runtimeEnabled) {
   section("设备状态","运行总开关关闭，设备数据读取已暂停")
   info("当前状态","FAAR 不会主动读取电量、温度、内存、存储、网络或屏幕状态。")
   info("权限状态","Android 已授予的系统权限仍保留；开启总开关后才会恢复设备数据读取。")
   return
  }
  section("设备状态","正在读取 Android 原生能力状态…")
  info("检测状态","正在检测设备能力，请稍候。")
  try {
   Thread({
    val result=try {
     val bus=NativeCapabilityRuntime.initialize(applicationContext)
     val states=NativeCapabilityRuntime.refresh()
     val device=states.firstOrNull { it.capability.id==AndroidDeviceAdapter.DEVICE_STATE }
     val values=if(device!=null) bus.invoke(CapabilityInvocation(AndroidDeviceAdapter.DEVICE_STATE,"snapshot")).output else emptyMap()
     Pair(values,null)
    } catch(error:Exception) {
     try { AuditLog.record(applicationContext,"原生能力","旧版原生中心刷新","FAILED",(error.message ?: error.javaClass.simpleName).take(240)) } catch(_:Exception) { }
     Pair(emptyMap<String,String>(),error.message ?: "原生能力检测失败")
    }
    runOnUiThread {
     if(!isFinishing && !isDestroyed && page=="native" && generation==nativeCenterGeneration) {
      body.removeAllViews()
      header("原生能力中心","ANDROID NATIVE CAPABILITIES","FAAR 将 Android 系统与设备能力封装为统一接口；每项能力都会报告权限、可用性与执行边界。")
      renderNativeCenterContent(result.first,result.second)
     }
    }
   },"FAAR-Legacy-Native-Center").start()
  } catch(error:Exception) {
   body.removeAllViews()
   header("原生能力中心","ANDROID NATIVE CAPABILITIES","FAAR 将 Android 系统与设备能力封装为统一接口；每项能力都会报告权限、可用性与执行边界。")
   renderNativeCenterContent(emptyMap(),error.message ?: "原生能力检测线程未能启动")
  }
 }
 private fun nativeWorkspaceEntries() {
  section("原生工作区","这些入口始终可见；具体操作仍会独立检查系统权限与运行状态")
  card("实时屏幕会话","屏幕采集授权、实时画面预览、帧状态与本机配对信息","LIVE SESSION"){startActivity(Intent(this,MainActivity::class.java))}
  card("本机接口与配对状态","查看 loopback 视频、帧与控制桥状态","LOCAL BRIDGE"){show("device")}
  card("BLE 探索器","扫描附近设备、连接 GATT 并查看服务/特征/通知","BLUETOOTH LE"){startActivity(Intent(this,BleExplorerActivity::class.java))}
  card("无障碍服务","查看并启用 Android AI Access 的界面读取与交互服务","ACCESSIBILITY"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}
 }
 private fun renderNativeCenterContent(values:Map<String,String>,error:String?) {
  nativeWorkspaceEntries()
  section("设备状态","只读信息，不会修改系统设置")
  if(error!=null) info("检测状态","读取失败：$error")
  info("电量",values["batteryPercent"]?.let { "$it%" } ?: "暂不可用")
  info("温度状态",values["thermalStatus"] ?: "暂不可用")
  info("可用内存",values["memoryAvailableBytes"]?.toLongOrNull()?.let { "%.1f GB".format(it/1073741824.0) } ?: "暂不可用")
  info("可用存储",values["storageAvailableBytes"]?.toLongOrNull()?.let { "%.1f GB".format(it/1073741824.0) } ?: "暂不可用")
  info("网络",values["networkTransport"] ?: "暂不可用")
  info("屏幕方向",when(values["displayRotation"]) { "0"->"竖屏 / 0°"; "1"->"横屏 / 90°"; "2"->"竖屏倒置 / 180°"; "3"->"横屏倒置 / 270°"; else->"未知" })
  section("Android 系统设置","通过 Android Intent 请求系统处理；需要用户自行确认的步骤不会被绕过")
  card("应用与权限详情","打开 FAAR 的系统应用信息页面","APP SETTINGS"){openAppSettings()}
  card("Wi-Fi 设置","进入 Android Wi-Fi 设置页","ANDROID SETTINGS"){startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))}
  card("蓝牙设置","进入 Android 蓝牙设置页","ANDROID SETTINGS"){startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))}
  card("显示设置","进入 Android 显示设置页","ANDROID SETTINGS"){startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))}
  card("声音设置","进入 Android 声音设置页","ANDROID SETTINGS"){startActivity(Intent(Settings.ACTION_SOUND_SETTINGS))}
  section("能力边界","FAAR 不会假装拥有系统级权限")
  info("可以直接读取","电量、热状态、内存、存储、网络传输类型与屏幕方向。")
  info("需要用户参与","应用启动、系统设置跳转、蓝牙/音频设备连接及敏感权限授权。")
  info("不承诺静默控制","普通 APK 不能任意切换飞行模式、移动数据、强制停止其他应用或绕过系统确认。")
 }
 private fun device() {
  header("设备运行","DEVICE RUNTIME","屏幕感知、视频会话与交互权限。")
  status("屏幕采集会话",ProjectionService.isRunning); status("无障碍服务",FaarAccessibilityService.active!=null); status("本机交互服务",BridgeServer.isRunning())
  
  card("打开实时会话","屏幕采集、画面预览、配对信息与交互状态","LIVE SESSION"){startActivity(Intent(this,MainActivity::class.java))}
  card("无障碍授权","在 Android 系统设置中启用 FAAR 交互服务","ANDROID PERMISSION"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}
  card("应用权限详情","查看 Android 管理的权限与特殊访问","SYSTEM SETTINGS"){openAppSettings()}
  section("本机接口","仅供本机可信客户端使用")
  info("视频流","127.0.0.1:18765 · H.264"); info("画面帧","127.0.0.1:18767 · JPEG"); info("控制指令","127.0.0.1:18766 · JSON Lines")
 }
 private fun automationConsent() {
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  val enabled=prefs.getBoolean("allow_paired_automation",false) &&
   prefs.getBoolean("runtime_master_enabled",false) && prefs.getBoolean("high_privilege_mode",false)
  val panel=LinearLayout(this).apply {
   orientation=LinearLayout.VERTICAL; setPadding(dp(14),dp(12),dp(14),dp(12)); background=rounded(surface,15)
  }
  panel.addView(t("配对客户端自动化授权",14f,white,true))
  panel.addView(t("默认关闭。开启后，持有配对密钥的本机客户端可在授权期间直接点击与滑动，不会逐次弹窗；还需要 FAAR 总开关、高权限模式和 Android 无障碍服务同时启用。请只授权可信客户端。",11f,muted))
  val toggle=android.widget.Switch(this).apply {
   text="允许免逐次确认的自动控制"
   textSize=13f; setTextColor(white); isChecked=enabled
   setOnCheckedChangeListener { button, checked ->
    if(checked && !prefs.getBoolean("high_privilege_mode",false)) {
     button.isChecked=false
     Toast.makeText(this@FaarHomeActivity,"请先在权限设置中解锁高权限模式。",Toast.LENGTH_LONG).show()
    } else if(checked) {
     android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@FaarHomeActivity))
      .setTitle("启用配对客户端自动控制？")
      .setMessage("启用后，任何持有当前配对密钥的本机客户端都可以通过 FAAR 无障碍服务点击和滑动屏幕。请确保密钥未泄露，并在不需要时关闭。")
      .setPositiveButton("启用") { _, _ -> synchronized(PairedAutomationPolicy) { prefs.edit().putBoolean("allow_paired_automation",true).apply() } }
      .setNegativeButton("暂不开启") { _, _ -> button.isChecked=false; synchronized(PairedAutomationPolicy) { prefs.edit().putBoolean("allow_paired_automation",false).apply() } }
      .setOnCancelListener { button.isChecked=false; synchronized(PairedAutomationPolicy) { prefs.edit().putBoolean("allow_paired_automation",false).apply() } }
      .create().also { FaarAppearance.showReadableDialog(it) }
    } else {
     synchronized(PairedAutomationPolicy) { prefs.edit().putBoolean("allow_paired_automation",false).apply() }
    }
   }
  }
  panel.addView(toggle)
  body.addView(panel,lp().apply{topMargin=dp(10)})
 }
 private fun configuredAiSummary():String {
  val ids=AiProviderCatalog.configuredProviderIds(this)
  if(ids.isEmpty()) return "尚未配置可用模型"
  val prefs=getSharedPreferences("faar_ai_provider_config",MODE_PRIVATE)
  return ids.joinToString("、") { id ->
   val model=prefs.getString(id+"_model","").orEmpty()
   "${AiProviderCatalog.names[id] ?: id} · ${model.ifBlank { "模型 ID 未填写" }}"
  }
 }
 private fun ai() {
  header("AI 工作区","AI WORKSPACE","模型连接与 AI 能力目录分开管理；设备权限始终由独立授权中心控制。")
  card("AI 模型与服务","配置模型供应商、API 地址、模型 ID 与密钥","MODEL PROVIDERS"){startActivity(Intent(this,MainActivity::class.java).putExtra("open_ai_center",true))}
  info("当前模型",configuredAiSummary())
  card("打开完整 AI 聊天","进入独立对话界面，可切换已配置模型、发送消息和添加文件","FULL CHAT"){startActivity(Intent(this,AiChatActivity::class.java))}
  card("AI 能力目录","查看语音、感知、创作与 Agent 工具的实际实现状态","CAPABILITY CATALOG"){show("ai_capabilities")}
  section("连接边界","模型接入不会自动获得设备权限")
  info("模型服务","只提供推理，不自动获得屏幕、麦克风或设备控制权限。")
  info("密钥保护","API Key 使用 Android Keystore 加密后保存在本机。")
  info("网络与成本","模型请求发送至所配置的服务商；费用和数据处理遵循服务商政策。")
 }
 private fun aiCapabilities() {
  header("AI 能力目录","AI CAPABILITY CATALOG","按 AI 能做的事情分类。每项能力标明当前实现状态，不把计划中的功能当成已上线。")
  section("表达 · 语音输出","让 AI 通过设备或外部语音服务表达内容")
    section("AI 语音输出","使用设备当前默认音频路由；可连接蓝牙耳机或音箱")
    val voicePrefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
    val pairedVoice=android.widget.Switch(this).apply {
     text="允许已配对 Agent 远程调用语音输出"
     textSize=12f; setTextColor(white); isChecked=voicePrefs.getBoolean("allow_paired_voice",false) && voicePrefs.getBoolean("runtime_master_enabled",false) && voicePrefs.getBoolean("high_privilege_mode",false)
     setOnCheckedChangeListener { button, checked ->
      if(checked && !voicePrefs.getBoolean("high_privilege_mode",false)) {
       button.isChecked=false
       Toast.makeText(this@FaarHomeActivity,"请先在权限设置中解锁高权限模式。",Toast.LENGTH_LONG).show()
      } else if(checked) android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@FaarHomeActivity))
       .setTitle("允许 Agent 通过手机说话？")
       .setMessage("开启后，持有本机配对密钥的客户端可以让 FAAR 朗读最多 2000 个字符的文本。语音会通过 Android 当前音频路由播放，可能从扬声器或蓝牙设备发出。")
       .setPositiveButton("允许") { _, _ -> synchronized(PairedAutomationPolicy) { voicePrefs.edit().putBoolean("allow_paired_voice",true).apply() } }
       .setNegativeButton("取消") { _, _ -> button.isChecked=false; synchronized(PairedAutomationPolicy) { voicePrefs.edit().putBoolean("allow_paired_voice",false).apply(); VoiceOutputEngine.stop() } }
       .setOnCancelListener { button.isChecked=false; synchronized(PairedAutomationPolicy) { voicePrefs.edit().putBoolean("allow_paired_voice",false).apply(); VoiceOutputEngine.stop() } }.create().also { FaarAppearance.showReadableDialog(it) }
      else synchronized(PairedAutomationPolicy) { voicePrefs.edit().putBoolean("allow_paired_voice",false).apply(); VoiceOutputEngine.stop() }
     }
    }
    body.addView(pairedVoice,lp().apply{topMargin=dp(8)})
    info("Agent 接口","配对桥接端口 18766 新增 speak、stopSpeech、voiceStatus。默认关闭，必须在此处主动授权。")
    info("本机 AI 接口","AI 对话可通过 NativeCapabilityBus 调用 android_speak / android_speak_stop；每次播报都单独确认。")
    val speech=android.widget.EditText(this).apply { hint="输入一段话，让 FAAR 说出来"; textSize=14f; setTextColor(white); setHintTextColor(muted); minLines=2; setPadding(dp(12),dp(10),dp(12),dp(10)); background=rounded(surface,12) }
    body.addView(speech,lp().apply{topMargin=dp(8)})
    val controls=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
    val speak=android.widget.Button(this).apply { text="朗读"; isAllCaps=false; setOnClickListener {
     val phrase=speech.text.toString().trim()
     if(phrase.isBlank()) { dialog("还没有文字","先输入要朗读的内容。"); return@setOnClickListener }
     previewVoice(phrase)
    }}
    val stop=android.widget.Button(this).apply { text="停止"; isAllCaps=false; setOnClickListener{VoiceOutputEngine.stop()} }
    controls.addView(speak,LinearLayout.LayoutParams(0,dp(46),1f).apply{rightMargin=dp(6)})
    controls.addView(stop,LinearLayout.LayoutParams(0,dp(46),1f).apply{leftMargin=dp(6)})
    body.addView(controls,lp().apply{topMargin=dp(8)})
    info("外接设备","Android 默认音频路由会将语音送往当前扬声器、耳机或已连接的蓝牙音箱。当前版本不强制抢占通话/蓝牙路由。")
    info("语音引擎","使用系统 TextToSpeech；声音与离线能力取决于设备安装的 TTS 引擎和语言包。")
  info("外接 TTS","当前已具备系统 TextToSpeech 输出与 Agent 远程调用接口；第三方 TTS Provider 适配、音频响应播放和独立配置仍待实现。")
  section("感知 · 理解输入","模型能力取决于接入的服务商与设备授权")
  info("图像与视频理解","屏幕采集由 Android 原生能力提供；将画面交给视觉模型的统一适配尚待完善。")
  info("语音识别","尚未接入统一 ASR Provider。")
  section("模型辅助工具","可选功能")
  info("模型接入","支持配置兼容服务与模型。")
  info("模型交叉验证","可选的多模型结果比对功能；FAAR 的核心仍是 Android 原生能力接入 AI。")
  section("创作与执行","扩展方向，未作为已完成能力展示")
  info("内容生成","图片、音频、视频生成 Provider 尚待接入。")
  info("Agent 工具","通过连接器和原生能力总线扩展；每项调用仍受独立权限策略约束。")
 }
 private fun permissionsCenter() {
  header("权限与授权","PERMISSION CENTER","这里管理 FAAR 能否调用设备能力。系统权限、FAAR 内部授权和 Agent 配对是不同层级。")
  section("Android 系统授权","状态会在页面打开时重新读取")
  status("无障碍交互服务",FaarAccessibilityService.active!=null)
  status("屏幕采集会话",ProjectionService.isRunning)
  val bluetoothReady = if(android.os.Build.VERSION.SDK_INT>=31) {
   checkSelfPermission(android.Manifest.permission.BLUETOOTH_SCAN)==android.content.pm.PackageManager.PERMISSION_GRANTED &&
    checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT)==android.content.pm.PackageManager.PERMISSION_GRANTED
  } else if(android.os.Build.VERSION.SDK_INT>=23) {
   checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)==android.content.pm.PackageManager.PERMISSION_GRANTED
  } else true
  status("蓝牙扫描与连接权限",bluetoothReady)
  val notificationsReady = android.os.Build.VERSION.SDK_INT<33 ||
   checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED
  status("通知权限",notificationsReady)
  val pm=getSystemService(POWER_SERVICE) as PowerManager
  status("忽略电池优化",android.os.Build.VERSION.SDK_INT<23 || pm.isIgnoringBatteryOptimizations(packageName))
  card(if(bluetoothReady) "蓝牙权限已授予" else "授予蓝牙扫描与连接权限","扫描设备需要 Android 运行时授权；拒绝后仍可使用其他功能","BLUETOOTH PERMISSION"){requestBluetoothPermissions()}
  card(if(notificationsReady) "通知权限已授予" else "授予通知权限","用于显示持续运行服务状态；Android 13 及以上需要单独确认","NOTIFICATION PERMISSION"){requestNotificationPermission()}
  card("无障碍设置","由 Android 系统管理点击、滑动等交互授权","ANDROID PERMISSION"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}
  card("屏幕采集授权","进入实时会话，由 Android 系统弹窗确认","MEDIA PROJECTION"){startActivity(Intent(this,MainActivity::class.java).putExtra("open_screen_capture",true))}
  card("电池后台设置","调整后台运行限制，不代表获得设备控制权限","BATTERY"){openBatterySettings()}
  card("应用权限详情","查看 Android 管理的其他应用权限","APP SETTINGS"){openAppSettings()}
  section("FAAR 内部授权","这些开关只控制已配对 Agent 的调用范围")
  automationConsent()
  val voicePrefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  val voiceEnabled=voicePrefs.getBoolean("allow_paired_voice",false)
  val voiceEffective=voiceEnabled && voicePrefs.getBoolean("runtime_master_enabled",false) && voicePrefs.getBoolean("high_privilege_mode",false)
  status("配对 Agent 语音输出",voiceEffective)
  info("语音授权",if(voiceEffective) "FAAR 总开关、高权限模式和语音单项授权均已开启。" else "实际调用需要同时开启 FAAR 总开关、高权限模式和语音单项授权。")
  card("管理语音调用授权","在 AI 能力中心开启或关闭远程语音输出","AI VOICE"){show("ai_capabilities")}
  section("授权原则","授权不等于正在使用")
  info("系统授权","由 Android 管理；FAAR 只能读取状态并引导用户进入系统设置。")
  info("Agent 授权","配对身份、自动化授权和语音授权分别控制，不互相继承。")
  info("撤销方式","可在本页关闭 FAAR 内部授权，系统权限需在 Android 设置中撤销。")
 }
 private fun collaboration() {
  header("多 AI 协作","MULTI-AI COLLABORATION","独立工作区。返回时仍停留在当前新版首页，不会重复自动打开。")
  card("打开多 AI 协作工作区","选择至少两个已配置模型，进行独立分析与交叉复核","COLLABORATION WORKSPACE"){startActivity(Intent(this,CollaborationActivity::class.java))}
  info("费用与数据","每个模型都会收到任务内容并可能产生服务费用；请先确认服务商的数据政策和价格。")
 }
 private fun activityCenter() {
  header("AI 活动记录","AI ACTIVITY & AUDIT","记录 FAAR 已接入的模型请求与配对 Agent 操作。记录保存在本机，最多保留最近 100 条。")
  val events=AuditLog.read(this)
  section("最近活动","不记录提示词正文、语音内容、屏幕画面、坐标或 API 密钥")
  if(events.length()==0) {
   info("暂无活动","模型请求或配对 Agent 调用完成后，会在这里留下记录。")
  } else {
   for(i in events.length()-1 downTo 0) {
    val event=events.optJSONObject(i) ?: continue
    val time=java.text.SimpleDateFormat("MM-dd HH:mm:ss",Locale.getDefault()).format(java.util.Date(event.optLong("time")))
    val detail=event.optString("detail").takeIf { it.isNotBlank() } ?: "无附加信息"
    info("${event.optString("actor")} · ${event.optString("action")}",
      "$time  |  ${event.optString("result")}\n$detail")
   }
   val clear=android.widget.Button(this).apply {
    text="清空本机活动记录"; isAllCaps=false
    setOnClickListener {
     android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@FaarHomeActivity))
      .setTitle("清空活动记录？")
      .setMessage("只清空 FAAR 本机保存的活动记录，不影响模型配置、授权或其他数据。")
      .setNegativeButton("取消",null)
      .setPositiveButton("清空") { _, _ -> AuditLog.clear(this@FaarHomeActivity); show("activity") }
      .create().also { FaarAppearance.showReadableDialog(it) }
    }
   }
   body.addView(clear,lp().apply{topMargin=dp(10)})
  }
  section("记录范围","当前已接入的审计事件")
  info("模型对话","记录模型供应商、模型 ID 与成功/失败状态，不保存对话正文。")
  info("配对 Agent","记录 speak、stopSpeech、tap、swipe 等已认证请求及结果，不保存语音文本或屏幕坐标。")
  info("覆盖范围","多 AI 协作室、第三方插件和尚未接入审计接口的内部操作暂不保证完整记录。")
 }
 private fun plugins() {
  header("外部工具服务","EXTERNAL AI TOOLS","为 AI 接入外部工具；Android 原生能力由 FAAR 直接提供，并统一管理权限与执行边界。")
  info("FAAR 原生能力","屏幕、无障碍、蓝牙和设备状态等能力由 Android 应用本身提供，不依赖外部 Agent 平台。")
  section("MCP 外部连接器","连接兼容 MCP Streamable HTTP 的外部工具服务；远程地址必须 HTTPS。")
  val mcpId=android.widget.EditText(this).apply { hint="连接器 ID，例如 local-tools"; setSingleLine(true); setTextColor(white); setHintTextColor(muted); setPadding(dp(12),dp(10),dp(12),dp(10)); background=rounded(surface,12) }
  val mcpName=android.widget.EditText(this).apply { hint="显示名称"; setSingleLine(true); setTextColor(white); setHintTextColor(muted); setPadding(dp(12),dp(10),dp(12),dp(10)); background=rounded(surface,12) }
  val mcpEndpoint=android.widget.EditText(this).apply { hint="MCP URL，例如 https://host.example/mcp"; setSingleLine(true); inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI; setTextColor(white); setHintTextColor(muted); setPadding(dp(12),dp(10),dp(12),dp(10)); background=rounded(surface,12) }
  val mcpToken=android.widget.EditText(this).apply { hint="Bearer Token（可选，密钥加密保存）"; setSingleLine(true); inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD; setTextColor(white); setHintTextColor(muted); setPadding(dp(12),dp(10),dp(12),dp(10)); background=rounded(surface,12) }
  val mcpForm=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(14),dp(14),dp(14),dp(14)); background=rounded(surface,15) }
  mcpForm.addView(mcpId,lp().apply{bottomMargin=dp(7)})
  mcpForm.addView(mcpName,lp().apply{bottomMargin=dp(7)})
  mcpForm.addView(mcpEndpoint,lp().apply{bottomMargin=dp(7)})
  mcpForm.addView(mcpToken,lp().apply{bottomMargin=dp(10)})
  val connectButton=android.widget.Button(this).apply { text="测试连接并发现工具"; isAllCaps=false; setOnClickListener {
   val id=mcpId.text.toString().trim()
   val name=mcpName.text.toString().trim().ifBlank { id }
   val endpoint=mcpEndpoint.text.toString().trim()
   val token=mcpToken.text.toString()
   if(id.isBlank() || endpoint.isBlank()) { dialog("还缺少信息","请填写连接器 ID 和 MCP URL。"); return@setOnClickListener }
   isEnabled=false; text="正在连接…"
   Thread({
    try {
     val tools=McpHttpClient.listTools(endpoint,token)
     McpConnectorStore.save(this@FaarHomeActivity,id,name,endpoint,token,tools)
     runOnUiThread { if(!isFinishing && !isDestroyed) { show("plugins"); dialog("MCP 连接成功","已发现 " + tools.size + " 个工具。AI 每次调用外部工具前都会要求你确认。") } }
    } catch(error:Exception) {
     runOnUiThread { if(!isFinishing && !isDestroyed) { mcpForm.getChildAt(mcpForm.childCount-1)?.let { view -> (view as? android.widget.Button)?.apply { isEnabled=true; text="测试连接并发现工具" } }; dialog("MCP 连接失败",error.message ?: "请检查地址、认证和服务器状态。") } }
    }
   },"FAAR-MCP-Connect").start()
  } }
  mcpForm.addView(connectButton,lp())
  body.addView(mcpForm,lp().apply{topMargin=dp(8)})
  McpConnectorStore.all(this).forEach { connector ->
   info(connector.name,connector.endpoint + " · " + connector.toolCount + " 个工具 · " + if(connector.enabled) "已启用" else "已停用")
   card(if(connector.enabled) "停用连接器" else "启用连接器","控制此 MCP 服务的工具是否提供给 AI","MCP"){ McpConnectorStore.setEnabled(this,connector.id,!connector.enabled); show("plugins") }
   card("移除 " + connector.name,"删除本机连接配置和加密保存的令牌","REMOVE"){
    android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@FaarHomeActivity)).setTitle("移除 MCP 连接器？").setMessage("只移除 FAAR 本机保存的地址、工具缓存和令牌，不会修改远端服务器。")
     .setNegativeButton("取消",null).setPositiveButton("移除"){_,_->McpConnectorStore.remove(this@FaarHomeActivity,connector.id);show("plugins")}.create().also { FaarAppearance.showReadableDialog(it) }
   }
  }
  section("外部 AI 客户端","需要由其他 AI 客户端调用 FAAR 时，可使用本机配对接口；这不改变 FAAR 以 Android 原生能力接入 AI 为核心的定位。")
  info("FAAR Agent Bridge",(if(BridgeServer.isRunning()) "本机桥接服务运行中" else "桥接服务待启动") + " · 127.0.0.1:18766 · 配对密钥认证")
  info("自定义 AI 客户端","可通过实现 FAAR Bridge 协议接入本机能力服务；配对身份与操作授权分别管理。")
  info("MCP 工具服务","可连接兼容 MCP Streamable HTTP 的工具服务；每次调用仍需经过 FAAR 的权限与确认策略。")
  section("扩展安全","外部工具每次调用都需要用户确认；第三方代码不会直接加载进 FAAR 进程。")
  info("MCP 权限边界","只导入工具描述和 JSON Schema；每次工具执行前展示服务器、工具名和参数，并要求确认。")
  info("第三方插件","签名与 SHA-256 校验目前只验证包身份；未验证的代码不执行，第三方原生适配器尚未开放动态加载。")
  info("数据流","MCP 工具参数会发送到所配置的服务器，工具结果会回传给当前 AI 模型；localhost 只代表连接器本地，不代表模型推理也在本机。请只连接可信服务。")

  section("能力状态说明","仅展示已经接入的能力；尚未完成的 Android 适配不会标记为可用。")
  info("原生能力扩展","后续工作以 Android 系统能力适配、统一权限声明和可靠执行反馈为主。")
  info("插件动态加载","暂不执行第三方插件代码；后续需完成签名、沙箱、权限隔离和撤销闭环。")
 }
 private fun settings() {
  header("设置","PREFERENCES","管理 FAAR 本身的偏好；系统级权限仍由 Android 管理。")
  section("外观与显示","白天纯白、夜间纯黑；可跟随系统或手动指定。")
  appearanceOption("跟随系统","自动随 Android 日间与夜间模式切换。","system")
  appearanceOption("纯黑 · 夜间","使用纯黑背景。","dark")
  appearanceOption("纯白 · 日间","使用纯白背景。","light")
  section("显示与运行","针对长时间采集与控制场景")
  preferenceSwitch("保持屏幕常亮","仅 FAAR 位于前台时保持亮屏；会增加耗电。","keep_screen_awake")
  preferenceSwitch("沉浸式全屏","隐藏系统状态栏与导航栏；从屏幕边缘滑动可临时呼出。","immersive_console")
  section("视频性能","按设备温度与网络条件选择合适的采集档位")
  videoProfileOption("省电 · 低发热","720p / 15 FPS / 1.2 Mbps","economy")
  videoProfileOption("均衡 · 推荐","720p / 20 FPS / 2.5 Mbps","balanced")
  videoProfileOption("清晰 · 高负载","1080p / 30 FPS / 5 Mbps","quality")
  info("动态降载","系统温度达到严重等级时，编码码率自动降低；温度恢复后回到所选档位。切换视频档位需重新启动屏幕采集。")
  section("管理中心","每项设置只有一个权威入口，不在不同页面复制开关")
  card("权限与授权","Android 系统权限、配对 Agent 范围与撤销入口","PERMISSIONS"){show("permissions")}
  card("MCP 外部工具","配置受信任的外部 MCP 服务与工具","MCP CONNECTORS"){show("plugins")}
  card("AI 活动记录","查看模型请求与配对客户端操作的本机审计记录","ACTIVITY LOG"){show("activity")}
  info("系统授权","Android 权限、无障碍、屏幕采集、电池后台和通知授权统一在“权限与授权”中心查看；此处不重复创建第二套状态或开关。")
  section("开发者选项","默认保持简洁，按需展开")
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE); val enabled=prefs.getBoolean("developer_mode",false)
  card(if(enabled) "关闭开发者模式" else "开启开发者模式","运行架构、协议说明、连接器规范与诊断信息","DEVELOPER MODE"){prefs.edit().putBoolean("developer_mode",!enabled).apply(); if(!enabled) startActivity(Intent(this,MainActivity::class.java).putExtra("open_developer",true)); show("settings")}
  section("隐私与关于","重要信息始终容易找到")
  card("隐私与数据流","屏幕画面、模型请求、API 密钥与本机通信","PRIVACY"){dialog("隐私与数据流","屏幕采集仅在 Android 系统授权并启动会话后运行。若向外部 AI 发送画面或文本，数据将按该服务商政策处理。API Key 使用 Android Keystore 加密保存在本机。配对密钥用于本机客户端认证。")}
  card("用户协议与免责声明","使用边界与风险说明","LEGAL"){dialog("用户协议与免责声明","FAAR 面向开发者、研究人员及具备相关技术能力使用者。设备操作须获授权并遵守所在地法律与平台规则。AI 输出可能错误，请监督自动化操作。屏幕采集与无障碍控制需主动授权。第三方模型、插件与连接器由其提供方维护。不得用于侵犯隐私或未经授权控制设备。")}
  info("版本","Android AI Access · ${BuildConfig.VERSION_NAME}")
 }
 private fun preferenceSwitch(title:String,description:String,key:String) {
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(14),dp(10),dp(14),dp(10));background=rounded(surface,15)}
  box.addView(t(title,14f,white,true)); box.addView(t(description,11f,muted))
  val toggle=android.widget.Switch(this).apply {
   text=title; textSize=12f; setTextColor(white); isChecked=prefs.getBoolean(key,false)
   setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key,checked).apply(); applyDisplayPreferences() }
  }
  box.addView(toggle); body.addView(box,lp().apply{topMargin=dp(8)})
 }
 private fun videoProfileOption(name:String,description:String,key:String) {
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  val active=(prefs.getString("video_profile","balanced") ?: "balanced")==key
  val box=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(14),dp(12),dp(14),dp(12));background=rounded(surface,14);isClickable=true;setOnClickListener{prefs.edit().putString("video_profile",key).apply();show("settings")}}
  val labels=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  labels.addView(t(name,13f,white,true));labels.addView(t(description,11f,muted))
  box.addView(labels,LinearLayout.LayoutParams(0,-2,1f));box.addView(t(if(active)"✓ 当前档位" else "选择",11f,if(active)blue else muted,true))
  body.addView(box,lp().apply{topMargin=dp(7)})
 }
 private fun applyDisplayPreferences() {
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  if(prefs.getBoolean("keep_screen_awake",false)) window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) else window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  val immersive=prefs.getBoolean("immersive_console",true)
  if(android.os.Build.VERSION.SDK_INT>=30) {
   window.insetsController?.let { controller ->
    controller.systemBarsBehavior=android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    if(immersive) controller.hide(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars()) else controller.show(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars())
   }
  } else {
   @Suppress("DEPRECATION")
   window.decorView.systemUiVisibility=if(immersive) (android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY) else 0
  }
  if(android.os.Build.VERSION.SDK_INT>=28) {
   val attrs=window.attributes
   @Suppress("DEPRECATION")
   attrs.layoutInDisplayCutoutMode=if(immersive) android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES else android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
   window.attributes=attrs
  }
 }
 private fun requestBluetoothPermissions() {
  val permissions = if(android.os.Build.VERSION.SDK_INT>=31) arrayOf(
   android.Manifest.permission.BLUETOOTH_SCAN, android.Manifest.permission.BLUETOOTH_CONNECT
  ) else if(android.os.Build.VERSION.SDK_INT>=23) arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION) else emptyArray()
  if(permissions.isNotEmpty()) requestPermissions(permissions, 702)
 }
 private fun requestNotificationPermission() {
  if(android.os.Build.VERSION.SDK_INT>=33) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 703)
  else Toast.makeText(this,"当前 Android 版本不需要单独申请通知权限。",Toast.LENGTH_SHORT).show()
 }
 override fun onRequestPermissionsResult(requestCode:Int,permissions:Array<out String>,grantResults:IntArray) {
  super.onRequestPermissionsResult(requestCode,permissions,grantResults)
  if(requestCode==702 || requestCode==703) {
   val granted=grantResults.isNotEmpty() && grantResults.all { it==android.content.pm.PackageManager.PERMISSION_GRANTED }
   Toast.makeText(this,if(granted) "权限已授予，相关功能现在可以使用。" else "权限未授予；对应功能会保持不可用，其他功能不受影响。",Toast.LENGTH_LONG).show()
   show(page)
  }
 }
 private fun openBatterySettings() {
  try { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } catch(_:Exception) { openAppSettings() }
 }
 private fun appearanceOption(name:String,desc:String,key:String) {
  val active=selectedTheme==key
  val box=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(dp(14),dp(12),dp(14),dp(12)); background=rounded(surface,15); isClickable=true; isFocusable=true; minimumHeight=dp(66); setOnClickListener {
   getSharedPreferences("faar_settings",MODE_PRIVATE).edit().putString("appearance",key).apply()
   selectedTheme=key; applyPalette(); applyWindowPalette(); show("settings")
  } }
  val labels=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
  labels.addView(t(name,14f,white,true)); labels.addView(t(desc,11f,muted))
  box.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
  box.addView(t(if(active) "✓ 已选择" else "选择",11f,if(active) blue else muted,true))
  body.addView(box,lp().apply { topMargin=dp(8) })
 }

 private fun applyWindowPalette() {
  FaarAppearance.applyTextContrastWhenLaidOut(this,bg)
  window.statusBarColor=bg
  window.navigationBarColor=navColor
  val dark=darkAppearance
  @Suppress("DEPRECATION")
  window.decorView.systemUiVisibility=if(dark) 0 else (android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR)
 }
 private fun applyPalette() {
  val palette=FaarAppearance.resolve(this)
  darkAppearance=palette.isDark
  bg=palette.background
  surface=palette.surface
  blue=palette.accent
  white=palette.text
  muted=palette.muted
  navColor=if(palette.isDark) Color.rgb(22,27,36) else Color.rgb(235,237,242)
  heroStart=if(palette.isDark) Color.rgb(30,40,58) else Color.rgb(231,237,249)
  heroEnd=if(palette.isDark) Color.rgb(22,27,36) else Color.rgb(250,251,253)
 }
 private fun brand(){
  val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
  val mark=TextView(this).apply{text="F";textSize=21f;gravity=Gravity.CENTER;setTextColor(FaarAppearance.contentColorFor(blue));setTypeface(typeface,Typeface.BOLD);background=rounded(blue,9);elevation=dp(2).toFloat()}
  row.addView(mark,LinearLayout.LayoutParams(dp(44),dp(44)))
  val name=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(11),0,0,0)}
  name.addView(t("FAAR",23f,white,true)); name.addView(t("FEIYU ANDROID AGENT RUNTIME  /  01",8f,muted,true))
  row.addView(name); body.addView(row,lp().apply{bottomMargin=dp(25)})
  body.addView(t("ANDROID NATIVE CAPABILITY RUNTIME",9f,blue,true).apply{setPadding(0,dp(10),0,dp(2))})
  body.addView(t("让 AI 调用 Android 原生能力",27f,white,true).apply{setPadding(0,dp(4),0,dp(7))})
  body.addView(t("将设备感知与系统功能转化为受权限控制的 AI 接口。",12f,muted))
 }
 private fun header(title:String,eyebrow:String,desc:String){body.addView(t(eyebrow,9f,blue,true));body.addView(t(title,26f,white,true).apply{setPadding(0,dp(3),0,dp(2))});body.addView(t(desc,12f,muted))}
 private fun section(a:String,b:String){
  val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(0,dp(4),0,dp(5))}
  val marker=TextView(this).apply{setBackgroundColor(blue);minimumWidth=dp(3);minimumHeight=dp(22)}
  row.addView(marker,LinearLayout.LayoutParams(dp(3),dp(22)).apply{rightMargin=dp(10)})
  row.addView(t(a,18f,white,true),LinearLayout.LayoutParams(0,-2,1f))
  row.addView(t("FAAR  /  WORKSPACE",8f,muted,true))
  body.addView(row,lp().apply{topMargin=dp(20)})
  body.addView(t(b,13f,muted).apply{setPadding(0,dp(3),0,dp(6))})
 }
 private fun card(a:String,b:String,tag:String,click:()->Unit){
  val box=LinearLayout(this).apply{
   orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL
   setPadding(dp(17),dp(17),dp(15),dp(17))
   background=FaarAppearance.artSurface(this@FaarHomeActivity,surface,10,blue)
   isClickable=true;isFocusable=true;minimumHeight=dp(76);setOnClickListener{click()}
  }
  val labels=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  labels.addView(t(a,16f,white,true))
  labels.addView(t(b,12f,muted))
  box.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
  box.addView(t("→",17f,muted,true))
  body.addView(box,lp().apply{topMargin=dp(8)})
 }
 private fun info(a:String,b:String){val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(16),dp(13),dp(16),dp(13));background=FaarAppearance.artSurface(this@FaarHomeActivity,surface,10,blue)};box.addView(t(a,14f,white,true));box.addView(t(b,11f,muted));body.addView(box,lp().apply{topMargin=dp(7)})}
 private fun status(a:String,on:Boolean){val box=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(15),dp(12),dp(15),dp(12));background=FaarAppearance.artSurface(this@FaarHomeActivity,surface,9,blue)};box.addView(t(a,13f,white,true),LinearLayout.LayoutParams(0,-2,1f));box.addView(t(if(on)"● 已就绪" else "○ 未启用",11f,if(on) Color.rgb(91,219,165) else muted,true));body.addView(box,lp().apply{topMargin=dp(7)})}
 private fun dialog(a:String,b:String){android.app.AlertDialog.Builder(FaarAppearance.dialogContext(this@FaarHomeActivity)).setTitle(a).setMessage(b).setPositiveButton("知道了",null).create().also { FaarAppearance.showReadableDialog(it) }}
 private fun openAppSettings(){startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:$packageName")))}
 private fun t(s:String,size:Float,c:Int,bold:Boolean=false)=TextView(this).apply{text=s;textSize=size;setTextColor(FaarAppearance.readableTextColor(c,surface));typeface=FaarAppearance.typefaceFor(this@FaarHomeActivity,bold);includeFontPadding=true;setPadding(0,dp(3),0,dp(3))}
 private fun rounded(c:Int,r:Int):android.graphics.drawable.Drawable=FaarAppearance.artSurface(this,c,r,blue)
 private fun lp()=LinearLayout.LayoutParams(-1,-2)
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
}