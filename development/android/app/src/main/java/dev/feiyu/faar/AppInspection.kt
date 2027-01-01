package dev.feiyu.faar

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject

/**
 * Read-only, local-first application inspection.
 *
 * This intentionally does not send prompts, scan Bluetooth devices, start screen
 * capture, perform gestures, speak aloud, or contact MCP endpoints. Those actions
 * require an explicit, separately initiated live test.
 */
object AppInspection {
    data class Check(
        val id: String,
        val title: String,
        val state: String,
        val detail: String
    )

    private fun check(id: String, title: String, state: String, detail: String) =
        Check(id, title, state, DeviceDiagnostics.sanitize(detail).take(360))

    fun inspect(context: Context): List<Check> {
        val app = context.applicationContext
        val settings = app.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val master = settings.getBoolean("runtime_master_enabled", false)
        val checks = ArrayList<Check>()

        checks += runCatching {
            val info = app.packageManager.getPackageInfo(app.packageName, 0)
            val accepted = app.getSharedPreferences("faar_legal", Context.MODE_PRIVATE)
                .getString("accepted_version", "") == "4.3.0"
            check("app", "应用与启动", if (accepted) "正常" else "需确认协议",
                "${info.versionName ?: "unknown"} / ${if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode}；协议${if (accepted) "已确认" else "未确认"}。")
        }.getOrElse { check("app", "应用与启动", "异常", it.message ?: it.javaClass.simpleName) }

        val providerPrefs = app.getSharedPreferences("faar_ai_provider_config", Context.MODE_PRIVATE)
        val configured = AiProviderCatalog.providers.flatMap { provider ->
            val base = providerPrefs.getString(provider.id + "_base", "").orEmpty()
            val key = AiProviderStore.get(app, provider.id)
            AiModelSelectionStore.read(
                providerPrefs.getString(provider.id + "_models", null),
                providerPrefs.getString(provider.id + "_model", "")
            ).filter { AiProviderPolicy.isChatReady(provider.id, base, it, key) }
                .map { AiModelChoice(provider.id, it) }
        }
        checks += check(
            "ai_provider", "AI 服务与模型",
            if (configured.isNotEmpty()) "已配置" else "需配置",
            if (configured.isEmpty()) "没有可用的服务商/模型配置；已配置不代表网络调用成功。"
            else "${configured.size} 个可用模型，覆盖 ${configured.map { it.providerId }.distinct().size} 个服务商；网络连通与真实生成需单独发起测试。"
        )

        val reasoning = configured.map { choice ->
            val body = JSONObject().put("model", choice.modelId)
            AiThinkingStrengthPolicy.apply(body, choice, "deep")
            choice to (AiThinkingStrengthPolicy.supports(choice) && body.length() > 1)
        }
        val reasoningReady = reasoning.count { it.second }
        checks += check(
            "thinking", "思考参数映射",
            when {
                reasoningReady > 0 -> "本地检查通过"
                configured.isEmpty() -> "需先配置模型"
                else -> "当前模型不支持"
            },
            when {
                reasoningReady > 0 -> "$reasoningReady / ${configured.size} 个已配置模型可生成对应的 Deep 请求参数；这只验证本地参数构造，不代表服务端已接受或模型实际推理质量。"
                configured.isEmpty() -> "没有模型可供检查。"
                else -> "已配置模型均未通过当前思考参数白名单；请求不会伪造思考参数。"
            }
        )

        val searchEnabled = app.getSharedPreferences("faar_ai_chat_preferences", Context.MODE_PRIVATE)
            .getBoolean("web_search_enabled", false)
        val openAiSearch = hasFunction(AiToolRuntime.openAiTools(app, includeWebSearch = searchEnabled), "web_search")
        val anthropicSearch = hasNamedFunction(AiToolRuntime.anthropicTools(app, includeWebSearch = searchEnabled), "web_search")
        val geminiSearch = hasFunction(GeminiApi.functionDeclarations(
            AiToolRuntime.openAiTools(app, includeWebSearch = searchEnabled)
        ), "web_search")
        checks += check(
            "web_search", "联网搜索",
            if (!searchEnabled) "已关闭" else if (openAiSearch && anthropicSearch && geminiSearch) "工具注册正常" else "注册异常",
            if (!searchEnabled) "联网搜索开关当前关闭；不会向模型暴露搜索工具。"
            else "开关已开启；OpenAI-compatible=$openAiSearch、Anthropic=$anthropicSearch、Gemini=$geminiSearch。真实搜索网络连通性尚未发起。"
        )

        val advertised = AiToolRuntime.openAiTools(app, includeWebSearch = searchEnabled, includeVisualScreen = true)
        val names = functionNames(advertised)
        checks += check(
            "ai_tools", "AI 工具注册与权限门控",
            if (names.isNotEmpty() && names.size == names.distinct().size) "注册正常" else "需检查",
            "${names.size} 个工具已注册；${names.distinct().size} 个名称唯一。设备数据、屏幕和控制工具仍按总开关、权限与授权动态门控。"
        )

        val nativeState = when {
            !master -> "已暂停"
            !NativeCapabilityRuntime.isInitialized() -> "待初始化"
            else -> runCatching {
                val count = NativeCapabilityRuntime.bus().snapshot().size
                if (count > 0) "已注册" else "无已注册能力"
            }.getOrElse { "异常：${it.javaClass.simpleName}" }
        }
        checks += check("native", "原生能力总线", nativeState,
            if (!master) "运行总开关关闭，未主动启动或刷新原生适配器。"
            else "只读取当前注册快照，不触发设备操作；需要运行总开关与各自系统权限。")

        val accessibilityEnabled = runCatching { FaarAccessibilityService.isEnabledInSystemSettings(app) }.getOrDefault(false)
        val accessibilityConnected = runCatching { FaarAccessibilityService.isConnected() }.getOrDefault(false)
        val accessibilityRead = runCatching { FaarAccessibilityService.canRetrieveWindowContent() }.getOrDefault(false)
        val accessibilityGesture = runCatching { FaarAccessibilityService.canPerformGestures() }.getOrDefault(false)
        checks += check(
            "accessibility", "无障碍与交互",
            when {
                accessibilityConnected && accessibilityRead -> "服务已连接"
                accessibilityEnabled -> "系统已启用但未连接"
                else -> "需要授权"
            },
            "系统开关=$accessibilityEnabled；服务连接=$accessibilityConnected；界面读取=$accessibilityRead；手势接口=$accessibilityGesture。未执行真实点击或滑动。"
        )

        val projection = runCatching { ProjectionService.isRunning }.getOrDefault(false)
        val freshFrame = runCatching { ProjectionService.hasFreshFrame() }.getOrDefault(false)
        checks += check(
            "screen", "屏幕采集、OCR 与视觉",
            when {
                projection && freshFrame -> "画面帧就绪"
                projection -> "等待首帧"
                else -> "未启动"
            },
            when {
                projection && freshFrame -> "MediaProjection 会话运行且存在新鲜帧；未读取或外发截图。OCR/视觉模型的端到端结果仍需单独测试。"
                projection -> DeviceDiagnostics.sanitize(ProjectionService.frameSnapshotError ?: "采集会话已运行，但尚无可用画面帧。")
                else -> "屏幕采集需要用户主动完成 Android 单次授权；检修不会擅自弹出授权或启动采集。"
            }
        )

        val bleSupported = app.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
        val blePermissions = if (Build.VERSION.SDK_INT >= 31) {
            listOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        val bleGranted = blePermissions.all {
            runCatching { app.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)
        }
        val bleEnabled = runCatching {
            (app.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter?.isEnabled == true
        }.getOrDefault(false)
        checks += check(
            "bluetooth", "蓝牙 BLE 与 GATT",
            when {
                !bleSupported -> "设备不支持"
                !bleGranted -> "需要权限"
                !bleEnabled -> "系统蓝牙已关闭"
                else -> "基础条件正常"
            },
            "BLE 硬件=$bleSupported；所需权限=$bleGranted；系统蓝牙=$bleEnabled。未扫描、连接或读取外设。"
        )

        val ttsReady = runCatching { VoiceOutputEngine.isReady() }.getOrDefault(false)
        checks += check(
            "voice", "原生语音输出",
            when {
                ttsReady -> "引擎就绪"
                !VoiceOutputEngine.error().isNullOrBlank() -> "初始化异常"
                else -> "尚未初始化"
            },
            VoiceOutputEngine.error() ?: "Android TextToSpeech 中文引擎状态；检修不会自动播报声音。"
        )

        val bridgeRunning = runCatching { BridgeServer.isRunning() }.getOrDefault(false)
        checks += check(
            "bridge", "本机配对命令桥",
            when {
                !master -> "已暂停"
                bridgeRunning -> "监听中"
                else -> "未启动"
            },
            "仅允许 loopback 本机连接；总开关关闭时桥接应停止。检修不读取或显示配对密钥。"
        )

        val connectors = runCatching { McpConnectorStore.all(app) }.getOrDefault(emptyList())
        val enabledConnectors = connectors.count { it.enabled }
        checks += check(
            "mcp", "MCP 外部连接器",
            when {
                connectors.isEmpty() -> "未配置"
                enabledConnectors > 0 -> "已配置"
                else -> "全部停用"
            },
            "${connectors.size} 个连接器，${enabledConnectors} 个启用；未向外部服务器发起请求，令牌不会进入诊断。"
        )

        val fileIntake = runCatching {
            Class.forName("dev.feiyu.faar.FileIntakeReader")
            Class.forName("dev.feiyu.faar.ApkStaticAnalyzer")
            Class.forName("dev.feiyu.faar.BleProtocolAnalyzer")
            true
        }.getOrDefault(false)
        val collaboration = runCatching {
            Class.forName("dev.feiyu.faar.CollaborationActivity")
            Class.forName("dev.feiyu.faar.CollaborationSessionStore")
            true
        }.getOrDefault(false)
        checks += check(
            "workspace", "文件分析与多模型协作",
            if (fileIntake && collaboration) "组件可加载" else "组件缺失",
            "文件导入/APK 静态分析/BLE 证据分析=$fileIntake；协作工作区/加密会话存储=$collaboration。未读取用户文件或协作内容。"
        )

        val permissionSnapshot = runCatching { DeviceDiagnostics.snapshot(app).optJSONArray("permissions") }.getOrNull()
        val permissionTotal = permissionSnapshot?.length() ?: 0
        val permissionGranted = if (permissionSnapshot == null) 0 else
            (0 until permissionTotal).count { permissionSnapshot.optJSONObject(it)?.optBoolean("granted", false) == true }
        checks += check(
            "permissions", "Android 权限与配置",
            if (permissionTotal > 0) "已读取" else "读取受限",
            "$permissionGranted / $permissionTotal 项 Manifest 权限已授予；特殊访问、无障碍和屏幕会话另行显示，不把未授权能力误判为故障。"
        )

        val events = DeviceDiagnostics.read(app)
        val crash = DeviceDiagnostics.crash(app)
        val errors = events.count { it.level.equals("ERROR", true) }
        val warnings = events.count { it.level.equals("WARN", true) || it.level.equals("WARNING", true) }
        checks += check(
            "stability", "运行稳定性与日志",
            when {
                crash != "No retained crash report." -> "存在崩溃报告"
                errors > 0 -> "存在错误记录"
                else -> "未发现保留的错误"
            },
            "日志记录 ${events.size} 条，错误 $errors 条，警告 $warnings 条；${if (crash != "No retained crash report.") "存在崩溃报告" else "没有保留的崩溃报告"}。"
        )

        return checks
    }

    fun toJson(checks: List<Check>): JSONObject {
        val items = JSONArray()
        checks.forEach { items.put(JSONObject().put("id", it.id).put("title", it.title)
            .put("state", it.state).put("detail", it.detail)) }
        return JSONObject().put("capturedAt", System.currentTimeMillis()).put("checks", items)
    }

    fun format(checks: List<Check>): String {
        val ok = checks.count { it.state in setOf("正常", "本地检查通过", "工具注册正常", "注册正常", "服务已连接", "画面帧就绪", "基础条件正常", "引擎就绪", "监听中", "组件可加载", "已读取") }
        val lines = checks.joinToString("\n") { "${it.title}｜${it.state}\n  ${it.detail}" }
        return "功能检查：$ok / ${checks.size} 项具备本地正常证据；其余为需配置、权限、暂停或待实测。\n\n$lines"
    }

    private fun functionNames(tools: JSONArray): List<String> = (0 until tools.length()).mapNotNull { index ->
        tools.optJSONObject(index)?.optJSONObject("function")?.optString("name")?.takeIf { it.isNotBlank() }
    }

    private fun hasFunction(tools: JSONArray, name: String): Boolean = name in functionNames(tools)

    private fun hasNamedFunction(tools: JSONArray, name: String): Boolean =
        (0 until tools.length()).any { tools.optJSONObject(it)?.optString("name") == name }
}
