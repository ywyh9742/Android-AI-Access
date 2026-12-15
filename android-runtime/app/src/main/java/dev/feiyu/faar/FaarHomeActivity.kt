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
   applyDisplayPreferences()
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
  listOf("home" to "首页","device" to "运行","ai" to "AI","plugins" to "连接","settings" to "设置").forEach { (key,title)->
   nav.addView(TextView(this).apply { text=title; gravity=Gravity.CENTER; textSize=11f; setPadding(dp(4),0,dp(4),0); setTextColor(if(page==key) blue else muted); setTypeface(typeface,if(page==key) Typeface.BOLD else Typeface.NORMAL); background=if(page==key) rounded(surface,13) else null; setOnClickListener{show(key)} },LinearLayout.LayoutParams(0,-1,1f).apply{setMargins(dp(2),0,dp(2),0)})
  }
 }
 private fun overview() {
  // Guided setup: make the next useful action unmistakable.
  val pm=getSystemService(POWER_SERVICE) as PowerManager
  val batteryReady=android.os.Build.VERSION.SDK_INT<23 || pm.isIgnoringBatteryOptimizations(packageName)
  val accessibilityReady=FaarAccessibilityService.active!=null
  val captureReady=ProjectionService.isRunning
  val bridgeReady=BridgeServer.isRunning()
  val aiConfigured=getSharedPreferences("faar_ai",MODE_PRIVATE).getString("base_url","")?.isNotBlank()==true
  val next=when {
   !accessibilityReady -> 1
   !batteryReady -> 2
   !captureReady -> 3
   !aiConfigured -> 4
   else -> 5
  }

  val brand=LinearLayout(this).apply{orientation=1}
  val top=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL}
  val name=LinearLayout(this).apply{orientation=1}
  name.addView(t("FAAR",27f,white,true))
  name.addView(t("FEIYU ANDROID AGENT RUNTIME",9f,muted,true))
  top.addView(name,LinearLayout.LayoutParams(0,-2,1f))
  top.addView(t(if(bridgeReady) "● ONLINE" else "○ STANDBY",10f,if(bridgeReady) Color.rgb(82,190,145) else muted,true))
  brand.addView(top)
  brand.addView(t("让 AI 安全地理解并操作 Android。",13f,muted).apply{setPadding(0,dp(8),0,0)})
  body.addView(brand,lp().apply{bottomMargin=dp(25)})

  val hero=LinearLayout(this).apply{orientation=1;setPadding(dp(18),dp(18),dp(18),dp(18));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(heroStart,surface)).apply{cornerRadius=dp(20).toFloat();setStroke(dp(1),Color.argb(42,blue))}}
  hero.addView(t(if(next==5) "设备已准备就绪" else "完成初始化",19f,white,true))
  hero.addView(t(when(next) {
   1 -> "先启用无障碍服务，允许 FAAR 执行你明确授权的交互。"
   2 -> "再调整后台限制，降低系统中断采集与本机服务的概率。"
   3 -> "启动屏幕采集，建立实时画面会话。"
   4 -> "配置 AI 服务，让模型开始接入设备能力。"
   else -> "核心环境已就绪。现在可以进入实时会话，或连接其他 Agent。"
  },12f,muted).apply{setPadding(0,dp(6),0,dp(15))})
  val primary=android.widget.Button(this).apply {
   text=when(next){1->"第 1 步 · 启用无障碍";2->"第 2 步 · 设置后台运行";3->"第 3 步 · 启动屏幕采集";4->"第 4 步 · 配置 AI 服务";else->"打开实时会话"}
   isAllCaps=false;textSize=13f;setTextColor(Color.WHITE);background=rounded(blue,12);setPadding(dp(12),dp(4),dp(12),dp(4))
   setOnClickListener{when(next){1->startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));2->openBatterySettings();3->startActivity(Intent(this@FaarHomeActivity,MainActivity::class.java));4->show("ai");else->startActivity(Intent(this@FaarHomeActivity,MainActivity::class.java))}}
  }
  hero.addView(primary,LinearLayout.LayoutParams(-1,dp(46)))
  body.addView(hero,lp())

  section("初始化流程","按顺序完成。每一步都会显示当前状态。")
  setupStep(1,"启用无障碍服务","允许 Agent 在授权后执行点击与滑动",accessibilityReady,"打开系统无障碍设置"){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}
  setupStep(2,"允许后台运行","减少系统回收，保持本机服务稳定",batteryReady,"调整电池限制"){openBatterySettings()}
  setupStep(3,"启动屏幕采集","由 Android 系统确认屏幕共享授权",captureReady,"进入实时会话"){startActivity(Intent(this,MainActivity::class.java))}
  setupStep(4,"配置 AI 服务","填写兼容 API 地址、模型 ID 与密钥",aiConfigured,"配置 AI 服务"){show("ai")}
  setupStep(5,"连接 Agent / DSH","通过连接器把已配置的 Agent 接入 FAAR",bridgeReady,"查看连接器"){show("plugins")}

  section("工作区","核心能力与偏好设置")
  dashboardEntry("实时会话","屏幕画面 · 配对信息 · 交互状态","device")
  dashboardEntry("AI 服务","模型配置 · 多 AI 协作","ai")
  dashboardEntry("连接器","DSH · Agent 接入 · 扩展能力","plugins")
  dashboardEntry("偏好设置","外观 · 视频质量 · 系统选项","settings")
 }
 private fun setupStep(number:Int,title:String,detail:String,ready:Boolean,action:String,click:()->Unit) {
  val item=LinearLayout(this).apply{orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(13),dp(12),dp(12),dp(12));background=GradientDrawable().apply{setColor(surface);cornerRadius=dp(14).toFloat();setStroke(dp(1),if(ready) Color.argb(35,91,190,145) else Color.argb(24,blue))};isClickable=true;isFocusable=true;setOnClickListener{click()}}
  val marker=TextView(this).apply{text=if(ready) "✓" else number.toString();textSize=13f;gravity=Gravity.CENTER;setTextColor(if(ready) Color.rgb(91,190,145) else blue);typeface=Typeface.DEFAULT_BOLD;background=rounded(navColor,10)}
  item.addView(marker,LinearLayout.LayoutParams(dp(34),dp(34)))
  val labels=LinearLayout(this).apply{orientation=1;setPadding(dp(12),0,dp(6),0)}
  labels.addView(t(title,13f,white,true))
  labels.addView(t(detail,10f,muted))
  item.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
  item.addView(t(if(ready) "已完成" else action,10f,if(ready) Color.rgb(91,190,145) else blue,true))
  body.addView(item,lp().apply{topMargin=dp(7)})
 }
 private fun dashboardEntry(title:String,detail:String,target:String) {
  val item=LinearLayout(this).apply {
   orientation=0;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(14),dp(14),dp(12),dp(14))
   background=GradientDrawable().apply{setColor(surface);cornerRadius=dp(13).toFloat();setStroke(dp(1),Color.argb(22,white))}
   isClickable=true;isFocusable=true;setOnClickListener{show(target)}
  }
  val labels=LinearLayout(this).apply{orientation=1}
  labels.addView(t(title,14f,white,true));labels.addView(t(detail,10f,muted))
  item.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
  item.addView(t("→",16f,muted,true))
  body.addView(item,lp().apply{bottomMargin=dp(7)})
 }
 private fun card(a:String,b:String,tag:String,click:()->Unit){
  val box=LinearLayout(this).apply{
   orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL
   setPadding(dp(15),dp(15),dp(13),dp(15))
   background=GradientDrawable().apply{setColor(surface);cornerRadius=dp(14).toFloat();setStroke(dp(1),Color.argb(24,white))}
   isClickable=true;isFocusable=true;minimumHeight=dp(76);setOnClickListener{click()}
  }
  val labels=LinearLayout(this).apply{orientation=1}
  labels.addView(t(a,14f,white,true))
  labels.addView(t(b,11f,muted))
  box.addView(labels,LinearLayout.LayoutParams(0,-2,1f))
  box.addView(t("→",17f,muted,true))
  body.addView(box,lp().apply{topMargin=dp(8)})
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