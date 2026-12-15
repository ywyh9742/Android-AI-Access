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
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView

// FAAR visual system: compact launchpad, focused workspaces, and native Android surfaces.
class FaarHomeActivity : Activity() {
 private var bg=Color.rgb(5,7,12); private var surface=Color.rgb(18,22,30)
 private var blue=Color.rgb(112,178,255); private var white=Color.rgb(222,229,239); private var muted=Color.rgb(139,151,169)
 private var navColor=Color.rgb(10,13,19); private var heroStart=Color.rgb(20,38,61); private var heroEnd=Color.rgb(14,21,33)
 private var selectedTheme="system"
 private lateinit var body:LinearLayout; private lateinit var nav:LinearLayout; private var page="home"
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  selectedTheme=getSharedPreferences("faar_settings",MODE_PRIVATE).getString("appearance","system") ?: "system"
  applyPalette()
  applyWindowPalette()
  val legal=getSharedPreferences("faar_legal",MODE_PRIVATE)
  if(legal.getString("accepted_version","")!="1.0.0") {
   android.app.AlertDialog.Builder(this)
    .setTitle("FAAR 使用协议与免责声明")
    .setMessage("FAAR 是面向开发者与研究人员的专业工具。\n\n使用者须确保设备操作已获授权，并遵守所在地法律、设备所有者授权及第三方平台规则。AI 输出可能错误，请监督自动化操作。屏幕采集与无障碍控制需由用户主动授权。向外部 AI 服务发送的内容将由对应服务商处理。第三方模型、插件与连接器由其提供方独立维护。不得用于侵犯隐私或未经授权控制设备。\n\n继续即表示你确认已阅读并理解上述使用边界。")
    .setPositiveButton("我已阅读并同意") { _, _ -> legal.edit().putString("accepted_version","1.0.0").apply(); show(intent.getStringExtra("page") ?: "home") }
    .setNegativeButton("不同意并退出") { _, _ -> finish() }
    .setCancelable(false).show()
  } else show(intent.getStringExtra("page") ?: "home")
 }
 override fun onResume() {
  super.onResume()
  if (::body.isInitialized) {
   selectedTheme=getSharedPreferences("faar_settings",MODE_PRIVATE).getString("appearance","system") ?: "system"
   applyPalette()
   applyWindowPalette()
   show(page)
  }
 }
 private fun show(id:String) {
  page=id
  val shell=LinearLayout(this).apply { orientation=1; setBackgroundColor(bg) }
  val scroll=ScrollView(this)
  body=LinearLayout(this).apply { orientation=1; setPadding(dp(20),dp(20),dp(20),dp(28)) }
  scroll.addView(body); shell.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  nav=LinearLayout(this).apply { gravity=Gravity.CENTER; setBackgroundColor(navColor); setPadding(dp(8),dp(8),dp(8),dp(8)); elevation=dp(10).toFloat() }
  shell.addView(nav,LinearLayout.LayoutParams(-1,dp(62))); setContentView(shell)
  // Android 15+ enforces edge-to-edge for modern target SDKs. Keep the entire
  // app shell (including its own bottom tab bar) inside the system-bar safe area.
  shell.setOnApplyWindowInsetsListener { view, insets ->
   val bars = if (android.os.Build.VERSION.SDK_INT >= 30) {
    insets.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout())
   } else {
    @Suppress("DEPRECATION")
    android.graphics.Insets.of(
     insets.systemWindowInsetLeft,
     insets.systemWindowInsetTop,
     insets.systemWindowInsetRight,
     insets.systemWindowInsetBottom
    )
   }
   view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
   insets
  }
  shell.requestApplyInsets()
  when(id) { "device"->device(); "ai"->ai(); "plugins"->plugins(); "settings"->settings(); else->overview() }
  listOf("home" to "总览","device" to "设备","ai" to "AI","plugins" to "扩展","settings" to "设置").forEach { (key,title)->
   nav.addView(TextView(this).apply { text=title; gravity=Gravity.CENTER; textSize=11f; setPadding(dp(4),0,dp(4),0); setTextColor(if(page==key) blue else muted); setTypeface(typeface,if(page==key) Typeface.BOLD else Typeface.NORMAL); background=if(page==key) rounded(surface,13) else null; setOnClickListener{show(key)} },LinearLayout.LayoutParams(0,-1,1f).apply{setMargins(dp(2),0,dp(2),0)})
  }
 }
 private fun overview() {
  // Keep the home screen as a launchpad: frequent actions first, details on their own pages.
  val top=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL}
  val mark=TextView(this).apply{text="F";textSize=22f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);setTypeface(typeface,Typeface.BOLD);background=rounded(blue,13)}
  top.addView(mark,LinearLayout.LayoutParams(dp(42),dp(42)))
  val name=LinearLayout(this).apply{orientation=1;setPadding(dp(10),0,0,0)}
  name.addView(t("FAAR",20f,white,true))
  name.addView(t("ANDROID AGENT RUNTIME",8f,muted,true))
  top.addView(name,LinearLayout.LayoutParams(0,-2,1f))
  top.addView(t("●  "+if(BridgeServer.isRunning()) "在线" else "待机",10f,if(BridgeServer.isRunning()) Color.rgb(91,219,165) else muted,true))
  body.addView(top,lp().apply{bottomMargin=dp(18)})

  section("常用面板","")
  val grid=LinearLayout(this).apply{orientation=1}
  val row1=LinearLayout(this).apply{orientation=0}
  row1.addView(quickTile("设备控制","屏幕 · 触控","▣"){show("device")},LinearLayout.LayoutParams(0,dp(94),1f).apply{rightMargin=dp(6)})
  row1.addView(quickTile("AI 接入","模型 · 协作","✳"){show("ai")},LinearLayout.LayoutParams(0,dp(94),1f).apply{leftMargin=dp(6)})
  val row2=LinearLayout(this).apply{orientation=0}
  row2.addView(quickTile("插件扩展","DSH · MCP","◇"){show("plugins")},LinearLayout.LayoutParams(0,dp(94),1f).apply{rightMargin=dp(6)})
  row2.addView(quickTile("控制台","实时画面 · 配对","⌘"){startActivity(Intent(this,MainActivity::class.java))},LinearLayout.LayoutParams(0,dp(94),1f).apply{leftMargin=dp(6)})
  grid.addView(row1);grid.addView(row2,lp().apply{topMargin=dp(10)})
  body.addView(grid,lp())

  val hero=LinearLayout(this).apply{
   orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(18),dp(16),dp(10),dp(14))
   background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(
    if(selectedTheme=="ocean") Color.rgb(24,57,91) else if(bg==Color.BLACK) Color.rgb(25,39,59) else Color.rgb(221,235,251),
    heroStart,heroEnd,navColor
   )).apply{cornerRadius=dp(24).toFloat();setStroke(dp(1),Color.argb(65,blue))}
   elevation=dp(5).toFloat()
  }
  val heroCopy=LinearLayout(this).apply{orientation=1}
  heroCopy.addView(t("FEIYU  /  DEVICE INTELLIGENCE",9f,blue,true))
  heroCopy.addView(t("让 AI 真正理解\n并操作 Android。",18f,white,true).apply{setPadding(0,dp(7),0,dp(5))})
  heroCopy.addView(t("A native runtime for intelligent agents.",10f,muted))
  hero.addView(heroCopy,LinearLayout.LayoutParams(0,-2,1f))
  hero.addView(ImageView(this).apply{
   setImageResource(R.drawable.faar_hero_art)
   scaleType=ImageView.ScaleType.FIT_CENTER
   alpha=0.96f
  },LinearLayout.LayoutParams(dp(112),dp(112)))
  body.addView(hero,lp().apply{topMargin=dp(18)})

  section("运行状态","")
  val states=LinearLayout(this).apply{orientation=0}
  states.addView(statusPill("采集",ProjectionService.isRunning),LinearLayout.LayoutParams(0,-2,1f).apply{rightMargin=dp(5)})
  states.addView(statusPill("无障碍",FaarAccessibilityService.active!=null),LinearLayout.LayoutParams(0,-2,1f).apply{leftMargin=dp(3);rightMargin=dp(3)})
  states.addView(statusPill("桥接",BridgeServer.isRunning()),LinearLayout.LayoutParams(0,-2,1f).apply{leftMargin=dp(5)})
  body.addView(states,lp().apply{topMargin=dp(8)})
 }
 private fun quickTile(title:String,subtitle:String,glyph:String,click:()->Unit):LinearLayout {
  val tile=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(13),dp(10),dp(9),dp(10));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(surface,Color.rgb((Color.red(surface)*0.94).toInt(),(Color.green(surface)*0.96).toInt(),(Color.blue(surface)*0.98).toInt()))).apply{cornerRadius=dp(18).toFloat();setStroke(dp(1),if(selectedTheme=="ocean") Color.rgb(34,57,82) else Color.rgb(35,43,55))};isClickable=true;isFocusable=true;setOnClickListener{click()}}
  tile.addView(TextView(this).apply{text=glyph;textSize=22f;gravity=Gravity.CENTER;setTextColor(blue);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(heroStart,navColor)).apply{cornerRadius=dp(13).toFloat();setStroke(dp(1),Color.argb(48,blue))}},LinearLayout.LayoutParams(dp(42),dp(46)))
  val labels=LinearLayout(this).apply{orientation=1;setPadding(dp(8),0,0,0)}
  labels.addView(t(title,14f,white,true))
  labels.addView(t(subtitle,10f,muted))
  tile.addView(labels)
  tile.elevation=dp(3).toFloat()
  return tile
 }
 private fun statusPill(label:String,ready:Boolean):LinearLayout {
  val pill=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(dp(7),dp(10),dp(7),dp(10));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(surface,navColor)).apply{cornerRadius=dp(14).toFloat();setStroke(dp(1),Color.argb(35,blue))};elevation=dp(3).toFloat()}
  pill.addView(t(label,10f,muted,true))
  pill.addView(t(if(ready) "● 正常" else "○ 未启用",10f,if(ready) Color.rgb(91,219,165) else muted,true))
  return pill
 }
 private fun device() {
  header("设备控制","DEVICE RUNTIME","屏幕感知、视频会话与交互权限。")
  status("屏幕采集会话",ProjectionService.isRunning); status("无障碍服务",FaarAccessibilityService.active!=null); status("本机控制桥",BridgeServer.isRunning())
  automationConsent()
  card("打开设备控制台","完整屏幕视频、实时预览、配对密钥与控制操作","OPEN CONSOLE"){startActivity(Intent(this,MainActivity::class.java))}
  card("无障碍授权","在 Android 系统设置中启用 FAAR Touch Control","ANDROID PERMISSION"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}
  card("应用权限详情","查看 Android 管理的权限与特殊访问","SYSTEM SETTINGS"){openAppSettings()}
  section("本机接口","仅供本机可信客户端使用")
  info("视频流","127.0.0.1:18765 · H.264"); info("画面帧","127.0.0.1:18767 · JPEG"); info("控制指令","127.0.0.1:18766 · JSON Lines")
 }
 private fun automationConsent() {
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  val enabled=prefs.getBoolean("allow_paired_automation",false)
  val panel=LinearLayout(this).apply {
   orientation=1; setPadding(dp(14),dp(12),dp(14),dp(12)); background=rounded(surface,15)
  }
  panel.addView(t("配对客户端自动化授权",14f,white,true))
  panel.addView(t("默认关闭。开启后，已通过配对密钥认证的 DSH 等本机客户端可以直接执行点击与滑动，不再逐次弹出确认。请只配对可信客户端。",11f,muted))
  val toggle=android.widget.Switch(this).apply {
   text="允许免逐次确认的自动控制"
   textSize=13f; setTextColor(white); isChecked=enabled
   setOnCheckedChangeListener { button, checked ->
    if(checked) {
     android.app.AlertDialog.Builder(this@FaarHomeActivity)
      .setTitle("启用配对客户端自动控制？")
      .setMessage("启用后，任何持有当前配对密钥的本机客户端都可以通过 FAAR 无障碍服务点击和滑动屏幕。请确保密钥未泄露，并在不需要时关闭。")
      .setPositiveButton("启用") { _, _ -> prefs.edit().putBoolean("allow_paired_automation",true).apply() }
      .setNegativeButton("暂不开启") { _, _ -> button.isChecked=false; prefs.edit().putBoolean("allow_paired_automation",false).apply() }
      .setOnCancelListener { button.isChecked=false; prefs.edit().putBoolean("allow_paired_automation",false).apply() }
      .show()
    } else {
     prefs.edit().putBoolean("allow_paired_automation",false).apply()
    }
   }
  }
  panel.addView(toggle)
  body.addView(panel,lp().apply{topMargin=dp(10)})
 }
 private fun ai() {
  header("AI 接入中心","MODEL & AGENT","模型是可替换的推理端；FAAR 核心负责 Android 原生设备能力。")
  card("配置 AI 服务","管理 API 地址、模型 ID 与本机加密保存的密钥","MODEL PROVIDERS"){startActivity(Intent(this,MainActivity::class.java).putExtra("open_ai_center",true))}
  card("多 AI 协作室","多个模型独立分析、交叉质疑，再形成修订结论","MULTI-AGENT"){startActivity(Intent(this,CollaborationActivity::class.java))}
  section("接入原则","模型服务与设备能力分离")
  info("密钥保护","API Key 使用 Android Keystore 加密后保存在本机。")
  info("网络边界","模型请求会直接发送至你配置的服务商；大陆可达性取决于服务商与网络。")
  info("成本透明","多模型讨论会产生服务商 API 费用，FAAR 不提供免费推理额度。")
  info("自定义服务","支持配置兼容接口与自建 Agent 网关。")
 }
 private fun plugins() {
  header("插件与扩展","EXTENSION ECOSYSTEM","让不同 Agent 接入同一套原生能力，而不是把模型写进核心。")
  card("FAAR for DSH","DSH 适配方向：把屏幕读取与设备控制能力提供给 DSH Agent。","DSH CONNECTOR"){dialog("FAAR for DSH","这是独立连接器方向。此处不代表插件已自动安装或已连接；实际状态以 DSH 端安装与握手结果为准。")}
  section("扩展目录","明确区分规划中与已可用")
  info("MCP 通用连接器","规划中 · 面向支持 MCP 的 Agent")
  info("OpenClaw 适配器","规划中 · 独立适配层")
  info("自定义 Agent 网关","规划中 · HTTP / WebSocket")
  info("第三方能力适配器","规划中 · 声明权限、数据流与兼容版本")
  section("安全规则","扩展不能绕过核心安全边界")
  info("来源校验","目录来源、版本、签名与 SHA-256 校验。")
  info("权限声明","安装前展示权限、用途、风险等级和数据去向。")
  info("可撤销","支持停用、撤销授权与版本回退设计。")
 }
 private fun settings() {
  header("设置","PREFERENCES","管理 FAAR 本身的偏好；系统级权限仍由 Android 管理。")
  section("外观与显示","两种外观模式：跟随系统或切换为深海蓝；选择会立即保存。")
  appearanceOption("跟随系统","系统开启深色模式时使用 OLED 黑；关闭时使用柔和浅色。","system")
  appearanceOption("深海蓝","手动切换为低亮度蓝黑主题，保留 FAAR 品牌氛围。","ocean")
  section("显示与运行","针对长时间采集与控制场景")
  preferenceSwitch("保持屏幕常亮","仅 FAAR 位于前台时保持亮屏；会增加耗电。","keep_screen_awake")
  preferenceSwitch("沉浸式全屏","隐藏系统状态栏与导航栏；从屏幕边缘滑动可临时呼出。","immersive_console")
  section("视频性能","按设备温度与网络条件选择合适的采集档位")
  videoProfileOption("省电 · 低发热","720p / 15 FPS / 1.2 Mbps","economy")
  videoProfileOption("均衡 · 推荐","720p / 20 FPS / 2.5 Mbps","balanced")
  videoProfileOption("清晰 · 高负载","1080p / 30 FPS / 5 Mbps","quality")
  info("动态降载","系统温度达到严重等级时，编码码率自动降低；温度恢复后回到所选档位。切换视频档位需重新启动屏幕采集。")
  section("系统与权限","检查权限状态并打开 Android 对应设置")
  val pm=getSystemService(POWER_SERVICE) as PowerManager
  status("电池后台限制",if(android.os.Build.VERSION.SDK_INT>=23) pm.isIgnoringBatteryOptimizations(packageName) else true)
  status("无障碍服务",FaarAccessibilityService.active!=null)
  status("屏幕采集",ProjectionService.isRunning)
  card("电池优化设置","为 FAAR 检查并调整后台电池限制","BATTERY"){openBatterySettings()}
  card("应用权限","打开 FAAR 系统应用详情","APP INFO"){openAppSettings()}
  card("无障碍服务","管理 FAAR Touch Control 授权","ACCESSIBILITY"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}
  card("通知设置","管理 FAAR 通知权限与通知渠道","NOTIFICATIONS"){if(android.os.Build.VERSION.SDK_INT>=26) startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,packageName)) else openAppSettings()}
  section("开发者选项","默认保持简洁，按需展开")
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE); val enabled=prefs.getBoolean("developer_mode",false)
  card(if(enabled) "关闭开发者模式" else "开启开发者模式","运行架构、协议说明、连接器规范与诊断信息","DEVELOPER MODE"){prefs.edit().putBoolean("developer_mode",!enabled).apply(); if(!enabled) startActivity(Intent(this,MainActivity::class.java).putExtra("open_developer",true)); show("settings")}
  section("隐私与关于","重要信息始终容易找到")
  card("隐私与数据流","屏幕画面、模型请求、API 密钥与本机通信","PRIVACY"){dialog("隐私与数据流","屏幕采集仅在 Android 系统授权并启动会话后运行。若向外部 AI 发送画面或文本，数据将按该服务商政策处理。API Key 使用 Android Keystore 加密保存在本机。配对密钥用于本机客户端认证。")}
  card("用户协议与免责声明","使用边界与风险说明","LEGAL"){dialog("用户协议与免责声明","FAAR 面向开发者与研究人员。设备操作须获授权并遵守所在地法律与平台规则。AI 输出可能错误，请监督自动化操作。屏幕采集与无障碍控制需主动授权。第三方模型、插件与连接器由其提供方维护。不得用于侵犯隐私或未经授权控制设备。")}
  info("版本","FAAR Android Runtime · 0.2.1")
 }
 private fun preferenceSwitch(title:String,description:String,key:String) {
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  val box=LinearLayout(this).apply{orientation=1;setPadding(dp(14),dp(10),dp(14),dp(10));background=rounded(surface,15)}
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
  val box=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(14),dp(12),dp(14),dp(12));background=rounded(surface,14);isClickable=true;setOnClickListener{prefs.edit().putString("video_profile",key).apply();show("settings")}}
  val labels=LinearLayout(this).apply{orientation=1}
  labels.addView(t(name,13f,white,true));labels.addView(t(description,11f,muted))
  box.addView(labels,LinearLayout.LayoutParams(0,-2,1f));box.addView(t(if(active)"✓ 当前档位" else "选择",11f,if(active)blue else muted,true))
  body.addView(box,lp().apply{topMargin=dp(7)})
 }
 private fun applyDisplayPreferences() {
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  if(prefs.getBoolean("keep_screen_awake",false)) window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) else window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  val immersive=prefs.getBoolean("immersive_console",false)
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
 private fun openBatterySettings() {
  try { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } catch(_:Exception) { openAppSettings() }
 }
 private fun appearanceOption(name:String,desc:String,key:String) {
  val active=selectedTheme==key
  val box=LinearLayout(this).apply { orientation=0; gravity=Gravity.CENTER_VERTICAL; setPadding(dp(14),dp(12),dp(14),dp(12)); background=rounded(surface,15); isClickable=true; isFocusable=true; minimumHeight=dp(66); setOnClickListener {
   getSharedPreferences("faar_settings",MODE_PRIVATE).edit().putString("appearance",key).apply()
   selectedTheme=key; applyPalette(); applyWindowPalette(); show("settings")
  } }
  val labels=LinearLayout(this).apply { orientation=1 }
  labels.addView(t(name,14f,white,true)); labels.addView(t(desc,11f,muted))
  box.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
  box.addView(t(if(active) "✓ 已选择" else "选择",11f,if(active) blue else muted,true))
  body.addView(box,lp().apply { topMargin=dp(8) })
 }
 override fun onResume() {
  super.onResume()
  if(::body.isInitialized) applyDisplayPreferences()
 }
 private fun applyWindowPalette() {
  window.statusBarColor=bg
  window.navigationBarColor=navColor
  val lightSystem=selectedTheme!="ocean" &&
   (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_NO
  window.decorView.systemUiVisibility=if(lightSystem)
   (android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR) else 0
 }
 private fun applyPalette() {
  val systemDark=(resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES
  val useDark=if(selectedTheme=="ocean") true else systemDark
  if(selectedTheme=="ocean") {
   bg=Color.rgb(8,14,23); surface=Color.rgb(19,29,43); blue=Color.rgb(112,178,255); white=Color.rgb(220,230,243); muted=Color.rgb(143,162,184); navColor=Color.rgb(12,20,31); heroStart=Color.rgb(20,42,67); heroEnd=Color.rgb(13,25,41)
  } else if(useDark) {
   bg=Color.rgb(0,0,0); surface=Color.rgb(17,19,23); blue=Color.rgb(130,183,245); white=Color.rgb(218,224,233); muted=Color.rgb(137,145,157); navColor=Color.rgb(5,6,8); heroStart=Color.rgb(17,24,34); heroEnd=Color.rgb(8,11,16)
  } else {
   bg=Color.rgb(239,242,246); surface=Color.rgb(255,255,255); blue=Color.rgb(38,105,174); white=Color.rgb(35,45,58); muted=Color.rgb(104,116,132); navColor=Color.rgb(229,234,240); heroStart=Color.rgb(218,231,246); heroEnd=Color.rgb(235,240,247)
  }
 }
 private fun brand(){
  val row=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL}
  val mark=TextView(this).apply{text="F";textSize=24f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);setTypeface(typeface,Typeface.BOLD);background=rounded(Color.rgb(37,103,180),15)}
  mark.background=rounded(blue,15); row.addView(mark,LinearLayout.LayoutParams(dp(44),dp(44)))
  val name=LinearLayout(this).apply{orientation=1;setPadding(dp(11),0,0,0)}
  name.addView(t("FAAR",21f,white,true)); name.addView(t("FEIYU ANDROID AGENT RUNTIME",8f,muted,true))
  row.addView(name); body.addView(row,lp().apply{bottomMargin=dp(25)})
  body.addView(t("DEVICE AGENT PLATFORM",9f,blue,true))
  body.addView(t("你的 Android Agent 工作台",25f,white,true).apply{setPadding(0,dp(4),0,dp(5))})
  body.addView(t("把设备能力组织起来，让 AI 与 Android 以清晰、可控的方式协作。",12f,muted))
 }
 private fun header(title:String,eyebrow:String,desc:String){body.addView(t(eyebrow,9f,blue,true));body.addView(t(title,26f,white,true).apply{setPadding(0,dp(3),0,dp(2))});body.addView(t(desc,12f,muted))}
 private fun section(a:String,b:String){
  val row=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL}
  row.addView(t(a,16f,white,true),LinearLayout.LayoutParams(0,-2,1f))
  row.addView(t("FAAR  /  WORKSPACE",8f,Color.rgb(91,119,155),true))
  body.addView(row,lp().apply{topMargin=dp(20)})
  body.addView(t(b,11f,muted).apply{setPadding(0,dp(2),0,dp(4))})
 }
 private fun card(a:String,b:String,tag:String,click:()->Unit){
  val box=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(14),dp(13),dp(14),dp(13));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(surface,navColor)).apply{cornerRadius=dp(18).toFloat();setStroke(dp(1),Color.argb(35,130,170,220))};isClickable=true;isFocusable=true;minimumHeight=dp(82);setOnClickListener{click()}}
  val glyph=when(tag){"DEVICE RUNTIME","OPEN CONSOLE","ANDROID PERMISSION"->"▣";"MODEL & AGENT","MODEL PROVIDERS","MULTI-AGENT"->"✳";"ECOSYSTEM","DSH CONNECTOR"->"◇";else->"⚙"}
  box.addView(TextView(this).apply{text=glyph;textSize=21f;gravity=Gravity.CENTER;setTextColor(blue);background=rounded(navColor,14)},LinearLayout.LayoutParams(dp(46),dp(46)))
  val labels=LinearLayout(this).apply{orientation=1;setPadding(dp(12),0,dp(5),0)}
  labels.addView(t(a,15f,white,true));labels.addView(t(b,11f,muted))
  box.addView(labels,LinearLayout.LayoutParams(0,-2,1f));box.addView(t("›",24f,Color.rgb(111,143,183),true))
  body.addView(box,lp().apply{topMargin=dp(9)}); box.elevation=dp(2).toFloat()
 }
 private fun info(a:String,b:String){val box=LinearLayout(this).apply{orientation=1;setPadding(dp(14),dp(11),dp(14),dp(11));background=rounded(surface,14)};box.addView(t(a,14f,white,true));box.addView(t(b,11f,muted));body.addView(box,lp().apply{topMargin=dp(7)})}
 private fun status(a:String,on:Boolean){val box=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(13),dp(11),dp(13),dp(11));background=rounded(surface,13)};box.addView(t(a,13f,white,true),LinearLayout.LayoutParams(0,-2,1f));box.addView(t(if(on)"● 已就绪" else "○ 未启用",11f,if(on) Color.rgb(91,219,165) else muted,true));body.addView(box,lp().apply{topMargin=dp(7)})}
 private fun dialog(a:String,b:String){android.app.AlertDialog.Builder(this).setTitle(a).setMessage(b).setPositiveButton("知道了",null).show()}
 private fun openAppSettings(){startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:$packageName")))}
 private fun t(s:String,size:Float,c:Int,bold:Boolean=false)=TextView(this).apply{text=s;textSize=size;setTextColor(c);if(bold)setTypeface(typeface,Typeface.BOLD);includeFontPadding=true;setPadding(0,dp(3),0,dp(3))}
 private fun rounded(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat()}
 private fun lp()=LinearLayout.LayoutParams(-1,-2)
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
}