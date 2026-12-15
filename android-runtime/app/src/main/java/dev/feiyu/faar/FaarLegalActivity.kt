package dev.feiyu.faar
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class FaarLegalActivity:Activity(){
 private val bg=Color.rgb(7,11,18); private val panel=Color.rgb(18,26,38); private val accent=Color.rgb(117,177,245); private val muted=Color.rgb(164,179,199)
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);render()}
 private fun render(){
  val root=LinearLayout(this).apply{orientation=1;setPadding(dp(22),dp(22),dp(22),dp(20));setBackgroundColor(bg)}
  val scroll=ScrollView(this);val body=LinearLayout(this).apply{orientation=1}
  scroll.addView(body)
  body.addView(txt("FAAR  /  TRUST & SAFETY",10f,accent,true))
  body.addView(txt("在启用设备能力之前",27f,Color.WHITE,true).apply{setPadding(0,dp(8),0,dp(5))})
  body.addView(txt("请先了解 FAAR 会做什么、不会做什么，以及你始终可以控制哪些事情。",14f,muted))
  section(body,"产品定位","FAAR（Feiyu Android Agent Runtime）是面向开发者、研究人员及具备相关技术能力使用者的 Android Agent 运行环境。它可在用户授权后读取设备状态、采集屏幕、调用部分 Android 原生能力，并向受信任的 AI Agent 提供接口。它不是系统应用，也不具有 Root 或系统签名权限。")
  section(body,"1. 设备与权限","屏幕采集必须由 Android MediaProjection 系统界面授权；无障碍服务必须由你在 Android 设置中主动启用。电池后台设置、通知访问、麦克风、文件访问等能力只应在相应功能需要时请求。拒绝或撤销授权可能使对应功能不可用，但不代表你同意其他权限。")
  section(body,"2. AI 与数据传输","如果你配置外部 AI 服务，发送给该服务的提示词、文本、屏幕图像或其他内容将由你选择的服务商接收，并依其条款和隐私政策处理。FAAR 不代表该服务商，也不能替你保证其数据保存、训练或跨境处理方式。发送屏幕内容前，请确认画面中没有密码、验证码、支付信息或他人隐私。未配置外部服务时，FAAR 不会因展示 AI 面板就自动上传数据。")
  section(body,"3. 本机连接与密钥","本机桥接接口设计为仅监听设备回环地址，并使用配对密钥验证客户端。不要把配对密钥发送给陌生人、公开粘贴到网络或交给不可信插件。获得有效配对密钥的客户端，可能在你开启对应授权后调用相应接口。")
  section(body,"4. AI 自动化风险","AI 可能误读画面、理解错误、生成不完整指令，或在界面变化后执行不合适的操作。点击、滑动、启动应用、朗读等操作可能产生真实后果。请核对操作目标并保持必要监督。不要将实验性功能用于紧急、安全关键、医疗、金融交易或其他不可逆场景。")
  section(body,"5. 第三方组件","模型服务、TTS 引擎、DSH 适配器、插件和连接器可能由第三方独立提供。安装或连接前，请核对来源、权限声明、数据去向、版本与许可。FAAR 核心不代表对第三方代码、服务可用性或输出质量作出担保。")
  section(body,"6. Android 能力边界","普通 Android 应用无法任意静默切换飞行模式、移动数据、强制停止其他应用、绕过锁屏或修改所有安全设置。部分能力需要系统授权、用户确认、设备管理身份或厂商支持。FAAR 应显示能力不可用或权限不足，而不是伪装成执行成功。")
  section(body,"7. 使用者责任与禁止用途","你必须拥有设备或取得设备所有者明确授权，并遵守所在地法律、应用平台规则、第三方服务条款及他人隐私权。不得利用 FAAR 进行未经授权的监控、控制、数据窃取、骚扰、破坏或其他违法活动。你应自行备份重要数据并评估实验性软件风险。")
  section(body,"8. 软件状态与责任边界","FAAR 仍在持续开发，可能出现错误、中断、兼容性问题或功能变化。功能说明以当前版本实际提供的能力为准。适用法律不允许排除或限制的消费者权利或责任，不因本说明而被排除。")
  section(body,"9. 你的控制权","你可以关闭 FAAR 总开关、单独关闭 Agent 自动化或语音授权，也可以在 Android 系统设置中撤销无障碍、通知等权限，或停止屏幕采集。关闭总开关会阻止受支持的 Agent 操作接口继续执行；它不会替你撤销 Android 系统设置中的授权。")
  body.addView(txt("本说明是产品使用规则与风险告知，不替代适用地区的正式法律意见。完整隐私与数据流说明应在软件内持续可查。",12f,muted).apply{setPadding(0,dp(12),0,dp(14))})
  root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  root.addView(txt("继续即表示你确认已阅读并同意《FAAR 用户协议与风险说明》。",12f,muted).apply{setPadding(0,dp(12),0,dp(8))})
  root.addView(action("我已阅读并同意",accent){getSharedPreferences("faar_legal",MODE_PRIVATE).edit().putString("accepted_version","2.0.0").apply();startActivity(Intent(this,FaarControlCenterActivity::class.java));finish()})
  root.addView(action("暂不同意，退出软件",Color.rgb(49,59,75)){finish()})
  setContentView(root)
 }
 private fun section(parent:LinearLayout,title:String,body:String){val box=LinearLayout(this).apply{orientation=1;setPadding(dp(15),dp(13),dp(15),dp(13));background=GradientDrawable().apply{setColor(panel);cornerRadius=dp(15).toFloat();setStroke(dp(1),Color.argb(28,140,170,210))}};box.addView(txt(title,15f,Color.WHITE,true));box.addView(txt(body,12f,muted).apply{setPadding(0,dp(5),0,0)});parent.addView(box,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(9)})}
 private fun action(s:String,c:Int,click:()->Unit)=TextView(this).apply{text=s;textSize=14f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);typeface=Typeface.DEFAULT_BOLD;background=GradientDrawable().apply{setColor(c);cornerRadius=dp(13).toFloat()};setPadding(dp(14),dp(14),dp(14),dp(14));setOnClickListener{click()};layoutParams=LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(8)}}
 private fun txt(s:String,z:Float,c:Int,b:Boolean=false)=TextView(this).apply{text=s;textSize=z;setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD;includeFontPadding=true}
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
}