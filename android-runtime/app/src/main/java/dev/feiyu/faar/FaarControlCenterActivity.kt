package dev.feiyu.faar
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.EditText
import android.widget.Switch
import android.widget.Toast

class FaarControlCenterActivity:Activity(){
 private val bg=Color.rgb(7,11,18);private val surface=Color.rgb(18,26,38);private val accent=Color.rgb(117,177,245);private val white=Color.rgb(231,237,246);private val muted=Color.rgb(145,161,183)
 private lateinit var content:LinearLayout;private var page="home"
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);if(!legalAccepted()){startActivity(Intent(this,FaarLegalActivity::class.java));finish();return};page=intent.getStringExtra("page")?:"home";render()}
 override fun onResume(){super.onResume();if(::content.isInitialized)render()}
 private fun legalAccepted()=getSharedPreferences("faar_legal",MODE_PRIVATE).getString("accepted_version","")=="2.0.0"
 private fun render(){
  val shell=LinearLayout(this).apply{orientation=1;setBackgroundColor(bg)}
  val head=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(18),dp(20),dp(10))}
  head.addView(txt("FAAR  /  ANDROID AGENT RUNTIME",9f,accent,true));head.addView(txt(title(),25f,white,true).apply{setPadding(0,dp(4),0,dp(2))});head.addView(txt(subtitle(),11f,muted))
  shell.addView(head)
  val scroll=ScrollView(this);content=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(4),dp(20),dp(20))};scroll.addView(content);shell.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  val navScroll=HorizontalScrollView(this).apply{isHorizontalScrollBarEnabled=false;setBackgroundColor(Color.rgb(12,18,28))}
  val nav=LinearLayout(this).apply{orientation=0;setPadding(dp(8),dp(8),dp(8),dp(8))}
  listOf("home" to "总览","data" to "原生数据","nativeperm" to "原生权限","ai" to "AI 管理","aiperm" to "AI 权限","tasks" to "AI 工作台","feedback" to "反馈").forEach{(key,name)->nav.addView(txt(name,11f,if(page==key)accent else muted,page==key).apply{gravity=Gravity.CENTER;setPadding(dp(12),dp(10),dp(12),dp(10));background=if(page==key)rounded(Color.rgb(29,46,67),12)else null;setOnClickListener{page=key;render()}},LinearLayout.LayoutParams(-2,dp(40)).apply{rightMargin=dp(5)})}
  navScroll.addView(nav);shell.addView(navScroll,LinearLayout.LayoutParams(-1,dp(56)));setContentView(shell)
  when(page){"data"->nativeData();"nativeperm"->nativePermissions();"ai"->aiPanel();"aiperm"->aiPermissions();"tasks"->tasks();"feedback"->feedback();else->overview()}
 }
 private fun overview(){
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE);val enabled=prefs.getBoolean("runtime_master_enabled",false)
  panel("设备运行总开关","关闭后，FAAR 拒绝已配对 Agent 的语音与自动化操作，并停止屏幕采集。不会替你修改 Android 系统权限。"){
   addView(Switch(this@FaarControlCenterActivity).apply{text=if(enabled)"FAAR 运行能力已启用" else "FAAR 运行能力已关闭";textSize=13f;setTextColor(white);isChecked=enabled;setOnCheckedChangeListener{_,checked->prefs.edit().putBoolean("runtime_master_enabled",checked).apply();if(!checked){prefs.edit().putBoolean("allow_paired_automation",false).putBoolean("allow_paired_voice",false).apply();stopService(Intent(this@FaarControlCenterActivity,ProjectionService::class.java))};toast(if(checked)"运行能力已启用；各项权限仍需单独授权。" else "运行能力已关闭。");render()}})
  }
  status("屏幕采集",ProjectionService.isRunning);status("无障碍服务",FaarAccessibilityService.active!=null);status("本机桥接",BridgeServer.isRunning());status("AI 服务配置",hasAi())
  section("首次使用顺序","先理解授权，再逐项开启；不需要的能力可以一直关闭。")
  step("01 · 阅读用户协议","了解屏幕数据、外部 AI、配对密钥与自动化风险",true)
  step("02 · 开启运行总开关","只启用 FAAR 自身运行能力，不会自动授予 Android 权限",enabled)
  step("03 · 完成原生权限","按需启用无障碍、屏幕采集与后台运行",FaarAccessibilityService.active!=null)
  step("04 · 配置 AI 服务","选择模型提供方并配置 API 地址、模型与密钥",hasAi())
  step("05 · 选择 AI 权限","屏幕读取、自动化和语音分别授权",false)
  step("06 · 进入 AI 工作台","由用户发起任务，检查执行结果",false)
  section("功能分区","每个面板只处理一类事情")
  entry("原生数据面板","设备状态、性能、网络、屏幕方向","data");entry("原生权限面板","Android 系统授权、状态与设置入口","nativeperm");entry("AI 管理面板","模型接入、连接状态与服务配置","ai");entry("AI 权限面板","控制 AI 能读取什么、能执行什么","aiperm");entry("AI 工作台","把已授权能力组合成用户发起的任务","tasks");entry("反馈与问题报告","提交问题描述与可选诊断摘要","feedback")
  if(!enabled)note("当前总开关关闭","Agent 操作接口不可用。你仍可浏览面板、阅读说明和检查权限。")
 }
 private fun nativeData(){
  val bus=NativeCapabilityRuntime.initialize(this);val states=bus.refresh();val state=states.firstOrNull{it.capability.id==AndroidDeviceAdapter.DEVICE_STATE};val snap=if(state!=null)bus.invoke(CapabilityInvocation(AndroidDeviceAdapter.DEVICE_STATE,"snapshot"))else null;val v=snap?.output.orEmpty()
  section("设备实时快照","只读信息，不需要无障碍权限。")
  metric("电量",v["batteryPercent"]?.plus("%")?:"暂不可用");metric("充电",if(v["charging"]=="true")"正在充电" else "未充电");metric("温度",thermal(v["thermalStatus"]));metric("可用内存",v["memoryAvailableBytes"]?.toLongOrNull()?.let{"%.1f GB".format(it/1073741824.0)}?:"暂不可用");metric("可用存储",v["storageAvailableBytes"]?.toLongOrNull()?.let{"%.1f GB".format(it/1073741824.0)}?:"暂不可用");metric("网络",v["networkTransport"]?:"暂不可用");metric("屏幕方向",v["displayRotation"]?:"未知")
  section("原生能力目录","能力会报告可用状态、权限要求与执行边界。")
  states.forEach{note(it.capability.title,"${it.capability.description}\n状态：${it.capability.availability} · 风险：${it.capability.risk}")}
  button("刷新设备数据"){render()}
 }
 private fun nativePermissions(){
  section("Android 原生权限","由 Android 系统管理。FAAR 只能说明用途并打开系统页面，不能静默批准。")
  permission("无障碍服务","在你授权自动化后执行点击与滑动。",FaarAccessibilityService.active!=null){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}
  permission("屏幕采集","读取实时屏幕画面；启动时由 Android 弹窗确认。",ProjectionService.isRunning){startActivity(Intent(this,MainActivity::class.java))}
  val pm=getSystemService(Context.POWER_SERVICE) as PowerManager
  permission("后台电池限制","降低系统回收服务的概率。",Build.VERSION.SDK_INT<23||pm.isIgnoringBatteryOptimizations(packageName)){startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))}
  permission("通知权限","显示前台服务运行通知。",Build.VERSION.SDK_INT<33||checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED){if(Build.VERSION.SDK_INT>=26)startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,packageName))else openAppSettings()}
  permission("应用信息与特殊访问","查看 FAAR 的系统权限与版本信息。",true){openAppSettings()}
  note("按需授权","首次进入不一次性索取全部权限。只有启用对应功能时，才引导你完成授权。")
 }
 private fun aiPanel(){
  section("模型与 Agent","AI 负责推理；FAAR 提供有边界的 Android 能力。");status("已配置 AI 服务",hasAi())
  entry("管理模型服务","API 地址、模型 ID、密钥与多模型协作","legacy_ai");entry("连接器与 Agent","DSH 等外部 Agent 的接入与配对","legacy_plugins")
  note("数据发送提醒","你选择的模型服务可能收到提示词、文本或屏幕内容。发送前确认画面没有密码、验证码、支付信息或他人隐私。")
  note("密钥保护","API Key 由现有 AI 配置模块管理。不要把密钥复制给不可信 Agent 或插件。")
 }
 private fun aiPermissions(){
  val prefs=getSharedPreferences("faar_settings",MODE_PRIVATE)
  section("Agent 可用权限","总开关之外，再逐项决定 AI 能读取或执行什么。")
  permission("屏幕读取与视频会话","启动屏幕采集；仍需 Android 系统逐次授权。",ProjectionService.isRunning){if(!prefs.getBoolean("runtime_master_enabled",false))toast("请先开启运行总开关")else startActivity(Intent(this,MainActivity::class.java))}
  consent("允许 Agent 自动点击与滑动","高风险操作。持有配对密钥的客户端可调用无障碍点击与滑动。","allow_paired_automation")
  consent("允许 Agent 调用语音输出","允许手机扬声器或当前蓝牙音频设备朗读文本。","allow_paired_voice")
  note("两道授权","无障碍授权属于 Android 原生权限；这里的开关是 FAAR 对 Agent 的额外授权闸门。两者缺一不可。")
 }
 private fun tasks(){
  section("AI 工作台","由用户发起任务；高风险操作或向外发送数据前应再次确认。")
  entry("屏幕理解与交互","打开实时画面、配对信息与控制状态","live");entry("多 AI 协作","多个模型独立分析并互相质疑","collab");entry("设备状态检查","读取电量、温度、内存、存储与网络","data");entry("原生设置助手","打开 Wi-Fi、蓝牙、显示或声音设置","nativeperm");entry("语音播报","测试系统 TTS 语音输出","legacy_native")
  note("当前边界","任务入口只打开现有功能或 Android 设置，不把尚未实现的自动任务包装成已可用功能。")
 }
 private fun feedback(){
  section("反馈与问题报告","诊断信息由你检查后，再决定是否分享。")
  val input=EditText(this).apply{hint="描述问题、复现步骤和预期结果";setTextColor(white);setHintTextColor(muted);textSize=13f;minLines=4;setPadding(dp(12),dp(10),dp(12),dp(10));background=rounded(surface,13)}
  content.addView(input,lp().apply{bottomMargin=dp(8)})
  button("通过系统分享反馈"){val send=Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT,"FAAR 反馈").putExtra(Intent.EXTRA_TEXT,input.text.toString().ifBlank{"FAAR 反馈：请补充问题描述。"});startActivity(Intent.createChooser(send,"选择分享方式"))}
  button("复制基础诊断摘要"){val summary="FAAR\nAndroid SDK: ${Build.VERSION.SDK_INT}\nCapture: ${ProjectionService.isRunning}\nAccessibility: ${FaarAccessibilityService.active!=null}\nBridge: ${BridgeServer.isRunning()}";val cm=getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager;cm.setPrimaryClip(android.content.ClipData.newPlainText("FAAR diagnostics",summary));toast("诊断摘要已复制，请检查后再分享。")}
  note("隐私提示","摘要不包含 API Key、配对密钥、屏幕截图或用户文件。不要公开粘贴密码或个人隐私。")
 }
 private fun consent(title:String,detail:String,key:String){
  panel(title,detail){
   addView(Switch(this@FaarControlCenterActivity).apply{text="允许";textSize=13f;setTextColor(white);isChecked=getSharedPreferences("faar_settings",MODE_PRIVATE).getBoolean(key,false);setOnCheckedChangeListener{button,checked->val p=getSharedPreferences("faar_settings",MODE_PRIVATE);if(checked&&!p.getBoolean("runtime_master_enabled",false)){button.isChecked=false;toast("请先开启运行总开关")}else if(checked)android.app.AlertDialog.Builder(this@FaarControlCenterActivity).setTitle("确认授权").setMessage(detail+"\n\n仅允许可信且已配对的 Agent 使用。").setPositiveButton("允许"){_,_->p.edit().putBoolean(key,true).apply()}.setNegativeButton("取消"){_,_->button.isChecked=false;p.edit().putBoolean(key,false).apply()}.setOnCancelListener{button.isChecked=false;p.edit().putBoolean(key,false).apply()}.show()else p.edit().putBoolean(key,false).apply()}})
  }
 }
 private fun permission(title:String,detail:String,ready:Boolean,click:()->Unit){panel(title,detail){addView(txt(if(ready)"当前状态：已启用 / 可用" else "当前状态：尚未启用",11f,if(ready)Color.rgb(103,208,160)else accent,true));addView(action(if(ready)"查看或管理"else"前往授权",click))}}
 private fun step(title:String,detail:String,done:Boolean)=note(title,"$detail\n状态：${if(done)"已完成" else "待完成"}")
 private fun entry(title:String,detail:String,target:String)=panel(title,detail){addView(action("打开面板"){navigate(target)})}
 private fun metric(title:String,value:String)=panel(title,value){}
 private fun status(title:String,ready:Boolean)=panel(title,if(ready)"● 已就绪"else"○ 未启用",if(ready)Color.rgb(103,208,160)else muted){}
 private fun note(title:String,detail:String)=panel(title,detail){}
 private fun section(title:String,detail:String){content.addView(txt(title,17f,white,true).apply{setPadding(0,dp(16),0,dp(2))});content.addView(txt(detail,11f,muted).apply{setPadding(0,0,0,dp(7))})}
 private fun panel(title:String,detail:String,color:Int=white,block:LinearLayout.()->Unit){val box=LinearLayout(this).apply{orientation=1;setPadding(dp(14),dp(12),dp(14),dp(12));background=rounded(surface,15)};box.addView(txt(title,14f,color,true));box.addView(txt(detail,11f,muted).apply{setPadding(0,dp(3),0,dp(5))});box.block();content.addView(box,lp().apply{bottomMargin=dp(8)})}
 private fun action(title:String,click:()->Unit)=TextView(this).apply{text=title;textSize=12f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);setPadding(dp(12),dp(10),dp(12),dp(10));background=rounded(Color.rgb(38,83,130),11);setOnClickListener{click()};layoutParams=LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(5)}}
 private fun button(title:String,click:()->Unit){content.addView(action(title,click),lp().apply{bottomMargin=dp(8)})}
 private fun navigate(target:String){when(target){"live"->startActivity(Intent(this,MainActivity::class.java));"collab"->startActivity(Intent(this,CollaborationActivity::class.java));"legacy_ai"->startActivity(Intent(this,FaarHomeActivity::class.java).putExtra("page","ai"));"legacy_plugins"->startActivity(Intent(this,FaarHomeActivity::class.java).putExtra("page","plugins"));"legacy_native"->startActivity(Intent(this,FaarHomeActivity::class.java).putExtra("page","native"));else->{page=target;render()}}}
 private fun openAppSettings(){startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:$packageName")))}
 private fun hasAi():Boolean{val p=getSharedPreferences("faar_ai_provider_config",MODE_PRIVATE);return listOf("deepseek","qwen","zhipu","moonshot","siliconflow","volcengine","openai","gemini","custom").any{id->p.getString(id+"_base","")?.isNotBlank()==true&&p.getString(id+"_model","")?.isNotBlank()==true&&AiProviderStore.get(this,id).isNotBlank()}}
 private fun thermal(v:String?)=when(v){"0"->"正常";"1"->"轻微";"2"->"中等";"3"->"严重";"4"->"临界";"5"->"紧急";"6"->"关机";"unsupported"->"系统不支持";else->"未知"}
 private fun title()=when(page){"data"->"原生数据";"nativeperm"->"原生权限";"ai"->"AI 管理";"aiperm"->"AI 权限";"tasks"->"AI 工作台";"feedback"->"反馈中心";else->"设备总览"}
 private fun subtitle()=when(page){"data"->"NATIVE DEVICE DATA";"nativeperm"->"ANDROID PERMISSIONS";"ai"->"MODEL & AGENT";"aiperm"->"AGENT ACCESS CONTROL";"tasks"->"USER-INITIATED TASKS";"feedback"->"FEEDBACK & DIAGNOSTICS";else->"ONE CONTROL SURFACE"}
 private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_SHORT).show()
 private fun txt(s:String,z:Float,c:Int,b:Boolean=false)=TextView(this).apply{text=s;textSize=z;setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD;includeFontPadding=true}
 private fun rounded(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat()}
 private fun lp()=LinearLayout.LayoutParams(-1,-2)
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
}