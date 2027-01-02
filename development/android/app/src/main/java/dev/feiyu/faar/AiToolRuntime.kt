package dev.feiyu.faar

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AiPendingToolCall(val id: String, val name: String, val arguments: JSONObject)

/**
 * Only exposes fixed, registered FAAR capabilities to model tool-calling.
 * No model-provided code, shell commands, arbitrary intents or BLE writes run here.
 */
object AiToolRuntime {
    fun openAiTools(context: Context, includeWebSearch: Boolean = false, includeVisualScreen: Boolean = false): JSONArray {
        val tools = JSONArray()
        if (includeWebSearch) {
            AiToolSchemas.addOpenAiTool(tools, "web_search",
                "Search the public web for current information. Use only when web search is enabled and the question needs current or externally verifiable facts. Return sources with URLs; never invent citations.",
                AiToolSchemas.webSearchSchema())
        }
        if (runtimeMasterEnabled(context)) {
        AiToolSchemas.addOpenAiTool(tools, "device_get_snapshot",
            "Read a fresh, read-only snapshot of battery, thermal, memory, storage and network state.",
            AiToolSchemas.emptyObjectSchema())
        AiToolSchemas.addOpenAiTool(tools, "native_capability_catalog",
            "List registered FAAR Android native capabilities with category, access level, risk, availability and supported operations. Metadata only; no device data is read.",
            AiToolSchemas.emptyObjectSchema())
        AiToolSchemas.addOpenAiTool(tools, "native_capability_invoke",
            "Invoke a registered READ-only native capability when the user has enabled the persistent AI native-read permission. CONTROL capabilities are rejected here and must use their dedicated permission-gated tools or android_execute_dag.",
            AiToolSchemas.nativeReadSchema())
        AiToolSchemas.addOpenAiTool(tools, "voice_get_status",
            "Read whether Android native text-to-speech is ready. If unavailable, initialize the shared system TTS engine and report its status.",
            AiToolSchemas.emptyObjectSchema())
        AiToolSchemas.addOpenAiTool(tools, "android_speak",
            "Speak Chinese text using Android native TextToSpeech only when explicitly requested and the persistent AI voice permission is enabled. Never read secrets or private content aloud.",
            AiToolSchemas.speechSchema())
        AiToolSchemas.addOpenAiTool(tools, "android_speak_stop",
            "Stop current FAAR Android TTS playback when the persistent AI voice permission is enabled.",
            AiToolSchemas.emptyObjectSchema())
        AiToolSchemas.addOpenAiTool(tools, "bluetooth_get_session_snapshot",
            "Read recent BLE services and observations already collected in FAAR, including bounded local protocol triage (standard UUID labels, access properties and unknown UUID counts). Local analysis runs before model interpretation. This does not scan, connect or write to a device.",
            AiToolSchemas.objectSchema("maxObservations", "integer", "Maximum number of recent observations to return (1-20).", required = false))
        if (context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_BLUETOOTH_LE)) {
            AiToolSchemas.addOpenAiTool(tools, "bluetooth_open_native_explorer",
                "Open FAAR's Android-native BLE explorer when AI BLE permission is enabled. It never starts scan or connection itself; the user manually performs each radio action in the native UI.",
                AiToolSchemas.emptyObjectSchema())
        }
        }
        AiToolSchemas.addOpenAiTool(tools, "screen_get_session_status",
            "Check whether the user-authorized screen capture session is currently active. Does not start capture or read pixels.",
            AiToolSchemas.emptyObjectSchema())
        AiToolSchemas.addOpenAiTool(tools, "accessibility_get_status",
            "Read whether FAAR accessibility service and its operation gates are enabled. Does not perform gestures or read the UI tree.",
            AiToolSchemas.emptyObjectSchema())
        if (canControlIntents(context)) {
            AiToolSchemas.addOpenAiTool(tools, "android_app_launch",
                "Launch a user-specified Android package when persistent AI app-launch permission is enabled. Never guess a package name; ask if it was not provided.",
                AiToolSchemas.objectSchema("packageName", "string", "Exact Android package name supplied by the user.", required = true))
            AiToolSchemas.addOpenAiTool(tools, "android_settings_open",
                "Open a supported Android Settings page when persistent AI intent permission is enabled.",
                AiToolSchemas.enumObjectSchema("page", listOf("app", "wifi", "bluetooth", "display", "sound"), "Settings page to open."))
        }
        if (canReadScreen(context)) {
            AiToolSchemas.addOpenAiTool(tools, "screen_get_ui_snapshot",
                "Read a bounded snapshot of visible accessibility UI labels and controls when persistent AI screen-data permission is enabled. Editable and password fields are redacted; Android accessibility must be active.",
                AiToolSchemas.emptyObjectSchema())
        }
        if (canReadScreen(context) && canControlGestures(context)) {
            AiToolSchemas.addOpenAiTool(tools, "ui_tap",
                "Tap a visible UI control by its current text or content description. FAAR resolves the label against a fresh Accessibility tree and derives the tap point from live bounds; exact matches are preferred and ambiguous targets are never guessed. Requires screen-data and gesture authorization.",
                AiToolSchemas.semanticTapSchema())
            AiToolSchemas.addOpenAiTool(tools, "ui_scroll",
                "Scroll the current or named visible scrollable region using its live bounds. direction describes page-content movement (down means reveal later content); amount is small, medium or large. If a named target is ambiguous or absent, no gesture is dispatched. Without a target, FAAR chooses the largest current scrollable region, or a bounded center-content fallback when none is exposed. Requires screen-data and gesture authorization.",
                AiToolSchemas.semanticScrollSchema())
        }
        if (includeVisualScreen && canCaptureVisualScreen(context)) {
            AiToolSchemas.addOpenAiTool(tools, "screen_get_visual_snapshot",
                "Request the newest fresh Android screen image. The image is sent to the currently selected provider as native image input; call only when the current model endpoint accepts image input. If the endpoint rejects images, report the API error rather than claiming the image was analyzed. FAAR redacts editable/password regions locally and refuses truncated or unavailable accessibility trees; the redacted image is sent to the selected provider for this task only.",
                AiToolSchemas.emptyObjectSchema())
        }
        if (canRecognizeScreen(context)) {
            AiToolSchemas.addOpenAiTool(tools, "screen_recognize_text",
                "Run on-device Chinese OCR on the newest user-authorized screen frame when persistent AI screen-data permission is enabled. Only recognized text is returned to the current AI provider; no screenshot image is sent. Editable/password regions are excluded when accessibility bounds are available, but OCR may still contain private information.",
                AiToolSchemas.emptyObjectSchema())
        }
        if (canControlIntents(context) || canControlGestures(context)) {
            AiToolSchemas.addOpenAiTool(tools, "android_execute_dag",
                "Submit a bounded dependency-aware plan of up to six exact Android actions. Each step needs a unique id, allowed action, exact arguments and optional dependsOn step IDs. FAAR validates graph, permissions, system access, arguments and dependencies; actions execute directly only when their persistent AI permission is already granted. Unapproved steps are blocked or require explicit approval. Independent branches may proceed in dependency waves; failed prerequisites block dependants. Never invent coordinates or bypass normal gates.",
                AiToolSchemas.controlDagSchema(canControlIntents(context), canControlGestures(context)))
        }
        if (canControlGestures(context)) {
            AiToolSchemas.addOpenAiTool(tools, "android_tap",
                "Tap a screen coordinate only when the user explicitly supplied that exact coordinate in the current conversation and persistent AI gesture permission plus Android accessibility are active. Never infer coordinates.",
                AiToolSchemas.coordinateSchema("x", "y"))
            AiToolSchemas.addOpenAiTool(tools, "android_swipe",
                "Swipe between exact user-supplied coordinates only with persistent AI gesture permission and Android accessibility active. Never infer coordinates.",
                AiToolSchemas.swipeSchema())
        }
        return tools
    }

    fun anthropicTools(context: Context, includeWebSearch: Boolean = false, includeVisualScreen: Boolean = false): JSONArray {
        val openAi = openAiTools(context, includeWebSearch, includeVisualScreen)
        val tools = JSONArray()
        for (index in 0 until openAi.length()) {
            val fn = openAi.getJSONObject(index).getJSONObject("function")
            tools.put(JSONObject()
                .put("name", fn.getString("name"))
                .put("description", fn.getString("description"))
                .put("input_schema", fn.getJSONObject("parameters")))
        }
        return tools
    }

    private fun runtimeMasterEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
            .getBoolean("runtime_master_enabled", false)

    private fun requiresRuntimeMaster(name: String): Boolean = name in setOf(
        "device_get_snapshot", "native_capability_catalog", "native_capability_invoke",
        "voice_get_status", "android_speak", "android_speak_stop",
        "bluetooth_open_native_explorer", "bluetooth_get_session_snapshot",
        "screen_recognize_text", "screen_get_ui_snapshot", "screen_get_visual_snapshot",
        "android_app_launch", "android_settings_open", "android_execute_dag",
        "android_tap", "android_swipe", "ui_tap", "ui_scroll"
    )

    fun canReadScreen(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        return prefs.getBoolean("runtime_master_enabled", false) &&
            FaarAccessibilityService.isConnected() &&
            FaarAccessibilityService.canRetrieveWindowContent()
    }

    fun canCaptureVisualScreen(context: Context): Boolean =
        canReadScreen(context) && canRecognizeScreen(context)

    fun canRecognizeScreen(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        return prefs.getBoolean("runtime_master_enabled", false) &&
            ProjectionService.isRunning &&
            ProjectionService.hasFreshFrame()
    }

    fun canControlGestures(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        return PairedAutomationPolicy.isAllowed(
            runtimeMasterEnabled = prefs.getBoolean("runtime_master_enabled", false),
            highPrivilegeEnabled = prefs.getBoolean("high_privilege_mode", false),
            consentEnabled = prefs.getBoolean("allow_paired_automation", false),
            accessibilityServiceEnabled = FaarAccessibilityService.isConnected(),
            accessibilityGesturesAvailable = FaarAccessibilityService.canPerformGestures()
        )
    }

    private fun gesturePermissionBlockReason(context: Context): String? {
        val prefs = context.applicationContext.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        return PairedAutomationPolicy.blockReason(
            runtimeMasterEnabled = prefs.getBoolean("runtime_master_enabled", false),
            highPrivilegeEnabled = prefs.getBoolean("high_privilege_mode", false),
            consentEnabled = prefs.getBoolean("allow_paired_automation", false),
            accessibilityServiceEnabled = FaarAccessibilityService.isConnected(),
            accessibilityGesturesAvailable = FaarAccessibilityService.canPerformGestures()
        )
    }

    private fun screenReadBlockReason(context: Context): String? {
        val prefs = context.applicationContext.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        return when {
            !prefs.getBoolean("runtime_master_enabled", false) -> PairedAutomationPolicy.RUNTIME_MASTER_DISABLED
            !FaarAccessibilityService.isConnected() -> PairedAutomationPolicy.ACCESSIBILITY_NOT_ENABLED
            !FaarAccessibilityService.canRetrieveWindowContent() -> "accessibility_window_content_unavailable"
            else -> null
        }
    }

    fun canControlIntents(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        return prefs.getBoolean("runtime_master_enabled", false) &&
            prefs.getBoolean("high_privilege_mode", false) &&
            prefs.getBoolean("allow_ai_intents", false)
    }

    /** Persistent, user-visible AI permission grants replace per-call dialogs for approved local capabilities. */
    fun isToolPreAuthorized(context: Context, name: String, arguments: JSONObject = JSONObject()): Boolean {
        val prefs = context.applicationContext.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("runtime_master_enabled", false) || !prefs.getBoolean("high_privilege_mode", false)) return false
        fun granted(key: String) = prefs.getBoolean(key, false)
        return when (name) {
            "device_get_snapshot" -> granted("allow_ai_device_data")
            "native_capability_invoke" -> granted("allow_ai_native_read")
            "bluetooth_get_session_snapshot", "bluetooth_open_native_explorer" -> granted("allow_ai_bluetooth_data")
            "screen_recognize_text", "screen_get_ui_snapshot", "screen_get_visual_snapshot" -> granted("allow_ai_screen_data")
            "ui_tap", "ui_scroll" -> granted("allow_ai_screen_data") && canControlGestures(context)
            "android_app_launch", "android_settings_open" -> canControlIntents(context)
            "android_tap", "android_swipe" -> canControlGestures(context)
            "android_execute_dag" -> {
                val steps = arguments.optJSONArray("steps") ?: return false
                if (steps.length() == 0 || steps.length() > 6) return false
                (0 until steps.length()).all { index ->
                    when (steps.optJSONObject(index)?.optString("action")) {
                        "android_app_launch", "android_settings_open" -> canControlIntents(context)
                        "android_tap", "android_swipe" -> canControlGestures(context)
                        else -> false
                    }
                }
            }
            "android_speak", "android_speak_stop" -> granted("allow_ai_voice_output")
            else -> false
        }
    }

    fun execute(
        context: Context,
        name: String,
        arguments: JSONObject,
        confirm: (title: String, detail: String) -> Boolean
    ): JSONObject {
        if (!runtimeMasterEnabled(context) && requiresRuntimeMaster(name)) {
            return resultJson(
                "NOT_STARTED",
                "FAAR 运行总开关已关闭；原生能力、设备数据和相关操作不会启动。",
                JSONObject(),
                "RUNTIME_MASTER_DISABLED"
            )
        }
        return try {
            when (name) {
                "web_search" -> {
                    val query = arguments.optString("query", "").trim()
                    val enabled = context.applicationContext
                        .getSharedPreferences("faar_ai_chat_preferences", Context.MODE_PRIVATE)
                        .getBoolean("web_search_enabled", false)
                    when {
                        !enabled -> resultJson("NOT_STARTED", "Web search is disabled in chat settings.", JSONObject(), "WEB_SEARCH_DISABLED")
                        query.isBlank() || query.length > 300 ->
                            resultJson("NOT_STARTED", "Search query must contain 1-300 characters.", JSONObject(), "INVALID_INVOCATION")
                        else -> {
                            val result = AiWebSearch.search(query)
                            try {
                                val sourceCount = result.optJSONObject("output")?.optJSONArray("sources")?.length() ?: 0
                                AuditLog.record(context, "联网搜索", "web_search", result.optString("status", "UNKNOWN"),
                                    "query_length=" + query.length + "; sources=" + sourceCount)
                            } catch (_: Exception) { }
                            result
                        }
                    }
                }
                "voice_get_status" -> {
                    if (!VoiceOutputEngine.isReady()) VoiceOutputEngine.initialize(context)
                    val status = NativeCapabilityRuntime.initialize(context).invoke(
                        CapabilityInvocation(VoiceOutputAdapter.VOICE_STATUS, "status")
                    )
                    resultJson(status.status.name, status.summary, JSONObject(status.output), status.errorCode)
                }
                "android_speak" -> {
                    val phrase = arguments.optString("text", "").trim()
                    when {
                        phrase.isBlank() || phrase.length > 2000 ->
                            resultJson("NOT_STARTED", "Speech text must contain 1-2000 characters.", JSONObject(), "INVALID_INVOCATION")
                        else -> executeApprovedVoice(
                            context,
                            "android_speak",
                            CapabilityInvocation(VoiceOutputAdapter.VOICE_OUTPUT, "speak", input = mapOf("text" to phrase)),
                            "使用安卓原生语音播报",
                            "将通过系统 TTS 播报以下文本，并遵循当前系统音频路由（扬声器或已连接的蓝牙音频设备）：\n\n" + phrase.take(1000),
                            confirm
                        )
                    }
                }
                "android_speak_stop" -> executeApprovedVoice(
                    context,
                    "android_speak_stop",
                    CapabilityInvocation(VoiceOutputAdapter.VOICE_OUTPUT, "stop"),
                    "停止安卓原生语音播报",
                    "将立即停止 FAAR 当前正在播放的系统 TTS 音频。",
                    confirm
                )
                "native_capability_catalog" -> {
                    val bus = NativeCapabilityRuntime.initialize(context)
                    val capabilities = JSONArray()
                    bus.refresh().take(100).forEach { state ->
                        val capability = state.capability
                        capabilities.put(JSONObject()
                            .put("id", capability.id)
                            .put("title", capability.title)
                            .put("description", capability.description)
                            .put("category", capability.category.name)
                            .put("source", capability.source.name)
                            .put("access", capability.access.name)
                            .put("risk", capability.risk.name)
                            .put("availability", capability.availability.name)
                            .put("availabilityReason", capability.availabilityReason.orEmpty())
                            .put("supportedInput", capability.supportedInput.orEmpty())
                            .put("supportedOutput", capability.supportedOutput.orEmpty())
                            .put("adapter", state.adapter.name))
                    }
                    resultJson("COMPLETED", "Registered Android native capabilities.", JSONObject()
                        .put("generation", bus.generation())
                        .put("capabilities", capabilities))
                }
                "native_capability_invoke" -> {
                    val capabilityId = arguments.optString("capability_id", "").trim()
                    val operation = arguments.optString("operation", "").trim()
                    val inputObject = arguments.optJSONObject("input") ?: JSONObject()
                    if (capabilityId.isBlank() || capabilityId.length > 160 || operation.isBlank() || operation.length > 80) {
                        resultJson("NOT_STARTED", "Capability ID or operation is invalid.", JSONObject(), "INVALID_INVOCATION")
                    } else {
                        val input = linkedMapOf<String, String>()
                        val keys = inputObject.keys()
                        var invalidInput = false
                        while (keys.hasNext()) {
                            val key = keys.next()
                            val value = inputObject.opt(key)
                            if (key.isBlank() || key.length > 80 || value is JSONObject || value is JSONArray) {
                                invalidInput = true
                                break
                            }
                            val text = if (value == JSONObject.NULL) "" else value?.toString().orEmpty()
                            if (text.length > 2048 || input.size >= 20) {
                                invalidInput = true
                                break
                            }
                            input[key] = text
                        }
                        val bus = NativeCapabilityRuntime.initialize(context)
                        val state = bus.refresh().firstOrNull { it.capability.id == capabilityId }
                        when {
                            invalidInput -> resultJson("NOT_STARTED", "Capability input accepts at most 20 scalar fields, each no longer than 2048 characters.", JSONObject(), "INVALID_INVOCATION")
                            state == null -> resultJson("NOT_STARTED", "Capability is not registered.", JSONObject(), "CAPABILITY_NOT_FOUND")
                            state.capability.availability != CapabilityAvailability.AVAILABLE ->
                                resultJson("NOT_STARTED", state.capability.availabilityReason ?: "Capability is unavailable.", JSONObject(), "CAPABILITY_UNAVAILABLE")
                            state.capability.access != CapabilityAccess.READ ->
                                resultJson("NOT_STARTED", "This is a CONTROL capability. Use its dedicated approval-aware tool or android_execute_dag; generic invocation cannot control devices.", JSONObject(), "CONTROL_REQUIRES_APPROVAL")
                            !confirm("读取安卓原生能力", "能力：${state.capability.title} (${capabilityId})\n操作：${operation}\n参数：${JSONObject(input)}\n读取结果会返回当前 AI 模型。") -> {
                                try { AuditLog.record(context, "本机 AI", "native_capability_invoke", "DENIED", "用户拒绝读取原生能力") } catch (_: Exception) { }
                                resultJson("NOT_STARTED", "The user declined this native data read.", JSONObject(), "USER_DENIED")
                            }
                            else -> {
                                val invocation = CapabilityInvocation(capabilityId, operation, input)
                                try {
                                    val approval = bus.approve(invocation)
                                    val result = bus.invoke(invocation, approval)
                                    try { AuditLog.record(context, "本机 AI", "native_capability_invoke", result.status.name, result.errorCode ?: capabilityId) } catch (_: Exception) { }
                                    resultJson(result.status.name, result.summary, JSONObject(result.output), result.errorCode)
                                } catch (error: Exception) {
                                    try { AuditLog.record(context, "本机 AI", "native_capability_invoke", "FAILED", capabilityId) } catch (_: Exception) { }
                                    val busy = error.message?.contains("adapter is busy", ignoreCase = true) == true
                                    resultJson("NOT_STARTED", error.message ?: "Native capability invocation failed.", JSONObject(),
                                        if (busy) "ADAPTER_BUSY" else "CAPABILITY_INVOCATION_FAILED")
                                }
                            }
                        }
                    }
                }
                "device_get_snapshot" -> {
                    if (!confirm("向 AI 提供设备状态", "将把电池电量、温度等级、可用内存/存储、网络类型和屏幕方向发送给当前 AI 服务商。不会发送网络地址、SSID 或文件内容。")) {
                        try { AuditLog.record(context, "本机 AI", "device_get_snapshot", "DENIED", "用户拒绝设备状态外发") } catch (_: Exception) { }
                        resultJson("NOT_STARTED", "The user denied sharing device state with the AI provider.", JSONObject(), "USER_DENIED")
                    } else {
                        val result = NativeCapabilityRuntime.initialize(context).invoke(
                            CapabilityInvocation(AndroidDeviceAdapter.DEVICE_STATE, "snapshot")
                        )
                        try { AuditLog.record(context, "本机 AI", "device_get_snapshot", result.status.name, "设备状态摘要已按用户确认提供给当前 AI 服务商") } catch (_: Exception) { }
                        resultJson(result.status.name, result.summary, JSONObject(result.output), result.errorCode)
                    }
                }
                "bluetooth_open_native_explorer" -> {
                    if (!context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_BLUETOOTH_LE)) {
                        resultJson("NOT_STARTED", "This Android device does not report BLE hardware support.", JSONObject(), "CAPABILITY_UNAVAILABLE")
                    } else if (!confirm("打开原生蓝牙探索面板", "将打开 FAAR 原生 BLE 面板。面板不会自动扫描；你需要自行点击扫描、选择设备，并手动发起连接、读取或订阅。AI 只能在你采集后分析数据，不会执行 GATT 写入。")) {
                        try { AuditLog.record(context, "本机 AI", "bluetooth_open_native_explorer", "DENIED", "用户拒绝打开原生 BLE 面板") } catch (_: Exception) { }
                        resultJson("NOT_STARTED", "The user declined to open the native BLE explorer.", JSONObject(), "USER_DENIED")
                    } else {
                        context.startActivity(android.content.Intent(context, BleExplorerActivity::class.java))
                        try { AuditLog.record(context, "本机 AI", "bluetooth_open_native_explorer", "COMPLETED", "已打开原生 BLE 探索面板；无线操作仍由用户手动发起") } catch (_: Exception) { }
                        resultJson("COMPLETED", "Opened the native BLE explorer. No scan, connection, read, subscription or write was initiated by AI.", JSONObject(), null)
                    }
                }
                "bluetooth_get_session_snapshot" -> {
                    val limit = arguments.optInt("maxObservations", 12).coerceIn(1, 20)
                    if (!confirm("向 AI 提供蓝牙数据", "将向当前 AI 服务商发送已采集的 BLE 服务 UUID、特征属性、本机先行生成的协议初步分析，以及最近 $limit 条读取/通知样本（十六进制和有限 UTF-8 文本）。不会发送蓝牙 MAC 地址，也不会执行扫描、连接或写入。")) {
                        try { AuditLog.record(context, "本机 AI", "bluetooth_get_session_snapshot", "DENIED", "用户拒绝 BLE 数据外发") } catch (_: Exception) { }
                        resultJson("NOT_STARTED", "The user denied sharing BLE observations with the AI provider.", JSONObject(), "USER_DENIED")
                    } else {
                        val snapshot = BleSessionController.snapshot(limit)
                        try { AuditLog.record(context, "本机 AI", "bluetooth_get_session_snapshot", "COMPLETED", "BLE 元数据和有限观测样本已按用户确认提供给当前 AI 服务商") } catch (_: Exception) { }
                        resultJson("COMPLETED", "Returned user-collected BLE metadata and bounded observations after explicit data-sharing approval; no radio operation was started.", snapshot)
                    }
                }
                "screen_get_session_status" -> JSONObject()
                    .put("status", "COMPLETED")
                    .put("summary", "Read the current screen capture session state.")
                    .put("output", JSONObject()
                        .put("active", ProjectionService.isRunning)
                        .put("frameSnapshotAvailable", ProjectionService.hasFreshFrame())
                        .put("frameSnapshotError", ProjectionService.frameSnapshotError.orEmpty()))
                "screen_get_visual_snapshot" -> {
                    if (!canCaptureVisualScreen(context)) {
                        resultJson("NOT_STARTED", "Fresh screen capture and Accessibility are both required for a safely redacted visual snapshot.", JSONObject(), "VISUAL_SCREEN_UNAVAILABLE")
                    } else if (!confirm("向 AI 提供当前屏幕画面", "FAAR 会在本机遮盖可访问性树中识别到的密码框和可编辑区域，然后把最近一帧截图发送给当前 AI 服务商。若界面结构不完整或无法确认隐私区域，会拒绝发送。画面其他可见内容仍可能包含私人信息。是否仅为本次任务授权？")) {
                        try { AuditLog.record(context, "本机 AI", "screen_get_visual_snapshot", "DENIED", "用户拒绝屏幕图像外发") } catch (_: Exception) { }
                        resultJson("NOT_STARTED", "The user denied sending a redacted screen image to the selected provider.", JSONObject(), "USER_DENIED")
                    } else {
                        val visual = ScreenVisualSnapshot.captureLatest()
                        val available = visual.optBoolean("available")
                        try { AuditLog.record(context, "本机 AI", "screen_get_visual_snapshot", if (available) "COMPLETED" else "FAILED", visual.optString("reason", "redacted visual snapshot")) } catch (_: Exception) { }
                        resultJson(
                            if (available) "COMPLETED" else "FAILED",
                            if (available) "Returned a locally redacted fresh screen image to the current vision-capable model." else "Visual screen capture failed safely: " + visual.optString("detail", visual.optString("reason", "VISUAL_SCREEN_FAILED")),
                            visual,
                            if (available) null else visual.optString("reason", "VISUAL_SCREEN_FAILED")
                        )
                    }
                }
                "screen_recognize_text" -> {
                    if (!canRecognizeScreen(context)) {
                        resultJson("NOT_STARTED", "Start the user-authorized screen capture session first.", JSONObject(), "SCREEN_CAPTURE_REQUIRED")
                    } else if (!confirm("识别当前屏幕文字", "FAAR 将在本机对最近一帧屏幕画面执行中文 OCR，并把识别出的文字发送给当前 AI 服务商；不会发送截图图片。文字可能包含私人信息、验证码或屏幕中显示的秘密。若无障碍节点可用，会尽量排除密码框和可编辑区域。是否仅为本次读取授权？")) {
                        try { AuditLog.record(context, "本机 AI", "screen_recognize_text", "DENIED", "用户拒绝屏幕文字识别") } catch (_: Exception) { }
                        resultJson("NOT_STARTED", "The user denied this one-time screen OCR request.", JSONObject(), "USER_DENIED")
                    } else {
                        val recognized = ScreenTextRecognition.recognizeLatest()
                        val available = recognized.optBoolean("available")
                        try {
                            AuditLog.record(context, "本机 AI", "screen_recognize_text",
                                if (available) "COMPLETED" else "FAILED",
                                recognized.optString("reason", "on-device screen OCR"))
                        } catch (_: Exception) { }
                        resultJson(
                            if (available) "COMPLETED" else "FAILED",
                            if (available) {
                                "Returned on-device OCR text from the newest authorized screen frame; the screenshot image itself was not sent."
                            } else {
                                "Screen OCR could not complete: ${recognized.optString("detail", recognized.optString("reason", "SCREEN_OCR_FAILED"))}"
                            },
                            recognized,
                            if (available) null else recognized.optString("reason", "SCREEN_OCR_FAILED")
                        )
                    }
                }
                "screen_get_ui_snapshot" -> {
                    if (!canReadScreen(context)) {
                        resultJson("NOT_STARTED", "Enable the FAAR master switch and Android accessibility service first.", JSONObject(), "PERMISSION_REQUIRED")
                    } else if (!confirm("读取当前屏幕结构", "FAAR 将读取当前前台窗口的可访问性节点。密码框和可编辑输入内容会被隐藏；请确认当前屏幕没有不希望发送给 AI 的私人信息。")) {
                        try { AuditLog.record(context, "本机 AI", "screen_get_ui_snapshot", "DENIED", "用户拒绝读取屏幕结构") } catch (_: Exception) { }
                        resultJson("NOT_STARTED", "The user denied this one-time screen read.", JSONObject(), "USER_DENIED")
                    } else {
                        val snapshot = FaarAccessibilityService.snapshotUi()
                        try { AuditLog.record(context, "本机 AI", "screen_get_ui_snapshot", if (snapshot.optBoolean("available")) "COMPLETED" else "FAILED", snapshot.optString("reason", "visible UI snapshot")) } catch (_: Exception) { }
                        resultJson(if (snapshot.optBoolean("available")) "COMPLETED" else "FAILED", "Returned a bounded accessibility snapshot; editable and password fields are redacted.", snapshot, if (snapshot.optBoolean("available")) null else snapshot.optString("reason", "UI_SNAPSHOT_UNAVAILABLE"))
                    }
                }
                "accessibility_get_status" -> {
                    val prefs = context.applicationContext.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
                    val serviceEnabled = FaarAccessibilityService.active != null
                    val masterEnabled = prefs.getBoolean("runtime_master_enabled", false)
                    val highPrivilegeEnabled = prefs.getBoolean("high_privilege_mode", false)
                    val consentEnabled = prefs.getBoolean("allow_paired_automation", false)
                    val blockReason = PairedAutomationPolicy.blockReason(
                        masterEnabled, highPrivilegeEnabled, consentEnabled, serviceEnabled,
                        FaarAccessibilityService.canPerformGestures()
                    )
                    val screenReadBlock = screenReadBlockReason(context)
                    JSONObject()
                        .put("status", "COMPLETED")
                        .put("summary", "Read current accessibility and FAAR operation gates.")
                        .put("output", JSONObject()
                            .put("serviceEnabled", serviceEnabled)
                            .put("enabledInSystemSettings", FaarAccessibilityService.isEnabledInSystemSettings(context))
                            .put("serviceConnected", serviceEnabled)
                            .put("canRetrieveWindowContent", FaarAccessibilityService.canRetrieveWindowContent())
                            .put("canPerformGestures", FaarAccessibilityService.canPerformGestures())
                            .put("masterEnabled", masterEnabled)
                            .put("highPrivilegeEnabled", highPrivilegeEnabled)
                            .put("automationConsentEnabled", consentEnabled)
                            .put("automationAllowed", blockReason == null)
                            .put("automationBlockReason", blockReason ?: "")
                            .put("screenReadAllowed", screenReadBlock == null)
                            .put("screenReadBlockReason", screenReadBlock ?: ""))
                }
                "android_execute_dag" -> {
                    executeControlDag(
                        context,
                        arguments.optJSONArray("steps"),
                        confirmPlan = confirm,
                        confirmStep = confirm
                    )
                }
                "android_app_launch" -> {
                    val packageName = arguments.optString("packageName", "").trim()
                    if (packageName.isBlank()) {
                        resultJson("NOT_STARTED", "A packageName is required.", JSONObject(), "INVALID_INVOCATION")
                    } else {
                        executeApprovedIntent(
                            context,
                            "android.app.launch",
                            CapabilityInvocation(AndroidDeviceAdapter.APP_LAUNCH, "launch", target = packageName),
                            "启动指定应用",
                            "目标应用包名：$packageName",
                            confirm
                        )
                    }
                }
                "ui_tap" -> {
                    val target = arguments.optString("target", "").trim()
                    val hasVisual = arguments.has("x") || arguments.has("y") ||
                        arguments.has("frameTimestampMs") || arguments.has("screenWidthPx") || arguments.has("screenHeightPx")
                    when {
                        !canReadScreen(context) || !canControlGestures(context) -> {
                            val blockReason = screenReadBlockReason(context)
                                ?: gesturePermissionBlockReason(context)
                                ?: "screen_or_gesture_permission_unavailable"
                            resultJson("NOT_STARTED", "界面读取或手势授权当前不可用：$blockReason",
                                JSONObject().put("blockReason", blockReason), "PERMISSION_REQUIRED")
                        }
                        target.isNotBlank() && !hasVisual && target.length <= 120 ->
                            executeApprovedGesture(context, "tap_target", mapOf("target" to target),
                                "按界面文字点击", "当前界面目标：$target", confirm)
                        target.isBlank() && hasVisual -> {
                            val x = arguments.opt("x")?.let { (it as? Number)?.toInt() }
                            val y = arguments.opt("y")?.let { (it as? Number)?.toInt() }
                            val timestamp = arguments.opt("frameTimestampMs")?.let { (it as? Number)?.toLong() }
                            val width = arguments.opt("screenWidthPx")?.let { (it as? Number)?.toInt() }
                            val height = arguments.opt("screenHeightPx")?.let { (it as? Number)?.toInt() }
                            if (x == null || y == null || timestamp == null || width == null || height == null ||
                                x !in 0..999 || y !in 0..999 || timestamp <= 0L || width <= 0 || height <= 0) {
                                resultJson("NOT_STARTED", "视觉点击需要 0-999 归一化坐标、截图时间戳和原始屏幕尺寸。", JSONObject(), "INVALID_VISUAL_TARGET")
                            } else executeApprovedGesture(context, "tap_visual",
                                mapOf("x" to x.toString(), "y" to y.toString(),
                                    "frameTimestampMs" to timestamp.toString(),
                                    "screenWidthPx" to width.toString(), "screenHeightPx" to height.toString()),
                                "按截图位置点击", "截图归一化坐标：($x, $y)，截图时间：$timestamp", confirm)
                        }
                        else -> resultJson("NOT_STARTED", "ui_tap 必须提供唯一文字目标，或提供完整的视觉坐标和截图上下文。", JSONObject(), "INVALID_INVOCATION")
                    }
                }
                "ui_scroll" -> {
                    val direction = arguments.optString("direction", "").trim().lowercase(java.util.Locale.ROOT)
                    val amount = arguments.optString("amount", "").trim().lowercase(java.util.Locale.ROOT)
                    val target = arguments.optString("target", "").trim()
                    when {
                        !canReadScreen(context) || !canControlGestures(context) ->
                            resultJson("NOT_STARTED", "界面读取或手势授权当前不可用。", JSONObject(), "PERMISSION_REQUIRED")
                        direction !in setOf("up", "down", "left", "right") ||
                            amount !in setOf("small", "medium", "large") || target.length > 120 ->
                            resultJson("NOT_STARTED", "滚动方向、幅度或目标无效。", JSONObject(), "INVALID_INVOCATION")
                        else -> executeApprovedGesture(
                            context, "scroll",
                            mapOf("direction" to direction, "amount" to amount, "target" to target),
                            "滚动当前界面", "内容方向：$direction；幅度：$amount" +
                                if (target.isBlank()) "" else "；区域：$target", confirm
                        )
                    }
                }
                "android_tap" -> {
                    val x = numberArgument(arguments, "x")
                    val y = numberArgument(arguments, "y")
                    if (x == null || y == null) {
                        resultJson("NOT_STARTED", "Both x and y must be finite numbers.", JSONObject(), "INVALID_INVOCATION")
                    } else {
                        executeApprovedGesture(
                            context, "tap", mapOf("x" to x.toString(), "y" to y.toString()),
                            "点击屏幕", "用户指定坐标：($x, $y)", confirm
                        )
                    }
                }
                "android_swipe" -> {
                    val x1 = numberArgument(arguments, "x1")
                    val y1 = numberArgument(arguments, "y1")
                    val x2 = numberArgument(arguments, "x2")
                    val y2 = numberArgument(arguments, "y2")
                    val duration = durationArgument(arguments)
                    if (x1 == null || y1 == null || x2 == null || y2 == null || duration == null) {
                        resultJson("NOT_STARTED", "Swipe coordinates must be finite numbers and durationMs must be an integer from 80 to 2000.", JSONObject(), "INVALID_INVOCATION")
                    } else {
                        executeApprovedGesture(
                            context, "swipe",
                            mapOf("x1" to x1.toString(), "y1" to y1.toString(), "x2" to x2.toString(), "y2" to y2.toString(), "durationMs" to duration.toString()),
                            "滑动屏幕", "用户指定路径：($x1, $y1) → ($x2, $y2)，时长 $duration ms", confirm
                        )
                    }
                }
                "android_settings_open" -> {
                    val page = arguments.optString("page", "").trim()
                    val pageLabel = when (page) {
                        "app" -> "FAAR 应用详情"
                        "wifi" -> "Wi-Fi 设置"
                        "bluetooth" -> "蓝牙设置"
                        "display" -> "显示设置"
                        "sound" -> "声音设置"
                        else -> ""
                    }
                    if (pageLabel.isBlank()) {
                        resultJson("NOT_STARTED", "Unsupported Settings page.", JSONObject(), "INVALID_INVOCATION")
                    } else {
                        executeApprovedIntent(
                            context,
                            "android.settings.open",
                            CapabilityInvocation(AndroidDeviceAdapter.SETTINGS_INTENT, "open", input = mapOf("page" to page)),
                            "打开系统设置",
                            "目标页面：$pageLabel",
                            confirm
                        )
                    }
                }
                else -> resultJson("FAILED", "Tool is not registered.", JSONObject(), "TOOL_NOT_FOUND")
            }
        } catch (error: Exception) {
            resultJson("FAILED", error.message ?: "Tool execution failed.", JSONObject(), "TOOL_EXECUTION_FAILED")
        }
    }


    /**
     * Executes a model-emitted batch of control calls as a reviewed sequential
     * task. The whole plan is previewed, then every exact invocation is
     * approved separately; the first denial/failure stops all later steps.
     */
    fun executeControlDag(
        context: Context,
        steps: JSONArray?,
        confirmPlan: (String, String) -> Boolean,
        confirmStep: (String, String) -> Boolean
    ): JSONObject {
        fun invalid(message: String, code: String = "INVALID_PLAN") =
            resultJson("NOT_STARTED", message, JSONObject(), code)
        if (steps == null || steps.length() !in 1..6) {
            return invalid("依赖计划必须包含 1 到 6 个操作步骤。")
        }
        val allowedActions = setOf("android_app_launch", "android_settings_open", "android_tap", "android_swipe")
        val ids = mutableListOf<String>()
        val actionNames = mutableListOf<String>()
        val arguments = mutableListOf<JSONObject>()
        val dependencyIds = mutableListOf<Set<String>>()
        val actionKeys = mutableSetOf<String>()
        for (index in 0 until steps.length()) {
            val item = steps.optJSONObject(index) ?: return invalid("第 ${index + 1} 步不是有效对象。")
            val itemKeys = item.keys()
            while (itemKeys.hasNext()) {
                if (itemKeys.next() !in setOf("id", "action", "arguments", "dependsOn")) {
                    return invalid("第 ${index + 1} 步包含未声明字段。")
                }
            }
            val id = item.optString("id", "").trim()
            val action = item.optString("action", "").trim()
            val args = item.optJSONObject("arguments") ?: JSONObject()
            if (id.isBlank() || id.length > 80 || id in ids) return invalid("步骤 ID 为空、过长或重复。")
            if (action !in allowedActions) return invalid("步骤 $id 使用了不支持的 Android 操作。")
            if (!actionKeys.add(action + ":" + args.toString())) return invalid("步骤 $id 与同一计划中的其他步骤重复。")
            val rawDependencies = item.optJSONArray("dependsOn") ?: JSONArray()
            if (rawDependencies.length() > 6) return invalid("步骤 $id 的依赖数量超过上限。")
            val deps = linkedSetOf<String>()
            for (depIndex in 0 until rawDependencies.length()) {
                val dependency = rawDependencies.optString(depIndex, "").trim()
                if (dependency.isBlank() || dependency == id || !deps.add(dependency)) {
                    return invalid("步骤 $id 包含无效、自依赖或重复依赖。")
                }
            }
            ids += id
            actionNames += action
            arguments += JSONObject(args.toString())
            dependencyIds += deps
        }
        val idToTaskId = ids.mapIndexed { index, id -> id to "action-${index + 1}" }.toMap()
        if (dependencyIds.flatten().any { it !in idToTaskId }) {
            return invalid("依赖图引用了不存在的步骤 ID。")
        }
        val unresolved = ids.toMutableSet()
        val resolved = mutableSetOf<String>()
        while (unresolved.isNotEmpty()) {
            val ready = unresolved.filter { id ->
                val index = ids.indexOf(id)
                resolved.containsAll(dependencyIds[index])
            }
            if (ready.isEmpty()) return invalid("依赖图包含循环，未执行任何操作。")
            ready.forEach { unresolved.remove(it); resolved.add(it) }
        }
        val actions = ids.indices.map { index ->
            AiPendingToolCall(idToTaskId.getValue(ids[index]), actionNames[index], arguments[index])
        }
        val dependencies = ids.indices.associate { index ->
            idToTaskId.getValue(ids[index]) to dependencyIds[index].map { idToTaskId.getValue(it) }.toSet()
        }
        val results = executeControlPlan(context, actions, confirmPlan, confirmStep, dependencies)
        val resultArray = JSONArray()
        actions.forEachIndexed { index, action ->
            resultArray.put(JSONObject()
                .put("id", ids[index])
                .put("action", action.name)
                .put("dependsOn", JSONArray(dependencyIds[index].toList()))
                .put("result", results[action.id] ?: resultJson("NOT_STARTED", "未生成该步骤结果。", JSONObject(), "MISSING_STEP_RESULT")))
        }
        val statuses = actions.mapNotNull { results[it.id]?.optString("status") }
        val completed = statuses.count { it == "COMPLETED" }
        val status = when {
            completed == actions.size -> "COMPLETED"
            completed > 0 -> "PARTIAL"
            statuses.any { it == "FAILED" || it == "TIMED_OUT" } -> "FAILED"
            else -> "NOT_STARTED"
        }
        return JSONObject()
            .put("status", status)
            .put("summary", "依赖计划执行结果：完成 $completed/${actions.size} 项；未完成的依赖分支已阻断。")
            .put("steps", resultArray)
    }

    fun executeControlPlan(
        context: Context,
        actions: List<AiPendingToolCall>,
        confirmPlan: (String, String) -> Boolean,
        confirmStep: (String, String) -> Boolean,
        dependencies: Map<String, Set<String>>? = null
    ): Map<String, JSONObject> {
        if (actions.isEmpty()) return emptyMap()
        fun failedAll(code: String, summary: String): Map<String, JSONObject> =
            actions.associate { it.id to resultJson("NOT_STARTED", summary, JSONObject(), code) }

        if (actions.size > 6 || actions.any { it.id.isBlank() } ||
            actions.map { it.id }.toSet().size != actions.size) {
            return failedAll("INVALID_PLAN", "计划包含无效或重复的工具调用标识，未执行任何操作。")
        }
        if (actions.any { it.name in setOf("android_app_launch", "android_settings_open") } &&
            !canControlIntents(context)) {
            return failedAll("PERMISSION_REQUIRED", "应用与系统设置控制权限未全部开启，计划未执行。")
        }
        if (actions.any { it.name in setOf("android_tap", "android_swipe") } &&
            !canControlGestures(context)) {
            return failedAll("PERMISSION_REQUIRED", "无障碍服务、总开关、高权限模式或手势授权未开启，计划未执行。")
        }

        val compiled = mutableListOf<CompiledControlAction>()
        actions.forEach { action ->
            val item = compileControlAction(context, action)
                ?: return failedAll("INVALID_PLAN", "计划包含无效或未知的控制参数，整组计划已取消。")
            compiled += item
        }

        val effectiveDependencies = dependencies ?: compiled.indices.associate { index ->
            "action-${index + 1}" to if (index == 0) emptySet() else setOf("action-$index")
        }
        val planSummary = buildString {
            append("将审核 ").append(compiled.size).append(" 项 Android 操作及其依赖关系：\n\n")
            compiled.forEachIndexed { index, item ->
                val taskId = "action-${index + 1}"
                val deps = effectiveDependencies[taskId].orEmpty()
                append(index + 1).append(". ").append(item.title).append(" [").append(taskId).append("]\n")
                append(item.detail).append("\n")
                append("依赖：").append(if (deps.isEmpty()) "无（可独立执行）" else deps.joinToString()).append("\n\n")
            }
            append("FAAR 会先验证依赖图，再按依赖波次执行。每个具体操作仍需单独确认；某一步失败只阻断依赖它的后续步骤。")
        }
        if (!confirmPlan("审核 AI 操作计划", planSummary)) {
            return failedAll("USER_DENIED", "用户拒绝了整组操作计划，未执行任何步骤。")
        }

        val bus = try { NativeCapabilityRuntime.initialize(context.applicationContext) }
        catch (_: Exception) {
            return failedAll("RUNTIME_UNAVAILABLE", "原生能力运行时当前不可用，未执行任何步骤。")
        }
        val compiledByInvocation = compiled.associateBy { it.invocation }
        val planId = "ai-plan-${UUID.randomUUID().toString().take(12)}"
        val auditActionByInvocation = compiled.mapIndexed { index, item ->
            val shortPlanId = planId.removePrefix("ai-plan-")
            item.invocation to "plan:$shortPlanId:${item.title.take(18)}:${index + 1}"
        }.toMap()
        val nodes = compiled.mapIndexed { index, item ->
            val taskId = "action-${index + 1}"
            CapabilityPlanNode(
                task = CapabilityTask(
                    id = taskId,
                    steps = listOf(CapabilityTaskStep("step-${index + 1}", item.invocation, timeoutMs = 30_000L)),
                    timeoutMs = 30_000L
                ),
                dependsOn = effectiveDependencies[taskId].orEmpty()
            )
        }
        val planResult = try {
            NativeCapabilityRuntime.planEngine().execute(
                CapabilityPlan(planId, nodes),
                approvalProvider = { invocation ->
                    val item = compiledByInvocation[invocation]
                    if (item == null || !confirmStep(item.title, item.detail)) null
                    else {
                        val auditAction = auditActionByInvocation[invocation]
                            ?: throw IllegalStateException("Native action recovery key is missing.")
                        val persisted = AuditLog.record(
                            context, "本机 AI", auditAction, "IN_FLIGHT",
                            "已获本次操作确认；等待执行结果。", durable = true
                        )
                        if (!persisted) throw IllegalStateException("无法持久化原生操作恢复标记；已阻止本次操作。")
                        bus.approve(invocation)
                    }
                }
            )
        } catch (_: Exception) {
            return failedAll("TASK_EXECUTION_FAILED", "任务计划执行器异常退出，未能确认完整执行结果。")
        }

        try {
            AuditLog.record(
                context, "本机 AI", "AI 控制任务", planResult.status.name,
                "plan=$planId; completed=${planResult.taskResults.count { it.status == CapabilityTaskStatus.COMPLETED }}/${compiled.size}; blocked=${planResult.blockedTaskReasons.size}"
            )
        } catch (_: Exception) { }
        val tasksById = planResult.taskResults.associateBy { it.taskId }
        return compiled.mapIndexed { index, item ->
            val taskId = "action-${index + 1}"
            val taskResult = tasksById[taskId]
            val step = taskResult?.stepResults?.firstOrNull()
            val blockedReason = planResult.blockedTaskReasons[taskId]
            val status = when {
                step?.errorCode == "STEP_TIMEOUT" -> "TIMED_OUT"
                step != null -> step.status.name
                blockedReason != null -> "NOT_STARTED"
                else -> "NOT_STARTED"
            }
            val detail = "plan=$planId; action=${index + 1}/${compiled.size}; ${step?.errorCode ?: step?.summary ?: blockedReason ?: "not started"}"
            try {
                val auditAction = auditActionByInvocation[item.invocation]
                    ?: "${item.invocation.capabilityId}/${item.invocation.operation}"
                AuditLog.record(context, "本机 AI", auditAction, status, detail, durable = true)
            } catch (_: Exception) { }
            val result = if (step == null) {
                resultJson("NOT_STARTED", "前置操作未完成，依赖计划已阻断此步骤；此操作没有执行。", JSONObject(), "TASK_STOPPED")
            } else {
                resultJson(
                    if (step.errorCode == "STEP_TIMEOUT") "TIMED_OUT" else step.status.name,
                    step.summary,
                    JSONObject(step.output),
                    step.errorCode
                ).put("evidence", JSONArray(step.evidence))
                    .put("outcomeUnknown", step.outcomeUnknown)
            }
            result.put("taskId", planId)
                .put("taskStatus", planResult.status.name)
                .put("stepIndex", index + 1)
                .put("stepCount", compiled.size)
                .put("taskSummary", planResult.summary)
            item.callId to result
        }.toMap()
    }

    private data class CompiledControlAction(
        val callId: String,
        val invocation: CapabilityInvocation,
        val title: String,
        val detail: String
    )

    private fun compileControlAction(
        context: Context,
        action: AiPendingToolCall
    ): CompiledControlAction? {
        val args = action.arguments
        fun hasOnly(vararg allowed: String): Boolean {
            val iterator = args.keys()
            while (iterator.hasNext()) if (iterator.next() !in allowed) return false
            return true
        }
        return when (action.name) {
            "android_app_launch" -> {
                if (!canControlIntents(context) || !hasOnly("packageName")) return null
                val packageName = args.optString("packageName", "").trim()
                if (packageName.length !in 3..255 ||
                    !packageName.matches(Regex("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+"))) return null
                CompiledControlAction(
                    action.id,
                    CapabilityInvocation(AndroidDeviceAdapter.APP_LAUNCH, "launch", target = packageName),
                    "启动指定应用",
                    "目标应用包名：$packageName"
                )
            }
            "android_settings_open" -> {
                if (!canControlIntents(context) || !hasOnly("page")) return null
                val page = args.optString("page", "").trim()
                val label = when (page) {
                    "app" -> "FAAR 应用详情"
                    "wifi" -> "Wi-Fi 设置"
                    "bluetooth" -> "蓝牙设置"
                    "display" -> "显示设置"
                    "sound" -> "声音设置"
                    else -> return null
                }
                CompiledControlAction(
                    action.id,
                    CapabilityInvocation(AndroidDeviceAdapter.SETTINGS_INTENT, "open", input = mapOf("page" to page)),
                    "打开系统设置",
                    "目标页面：$label"
                )
            }
            "android_tap" -> {
                if (!canControlGestures(context) || !hasOnly("x", "y")) return null
                val x = numberArgument(args, "x") ?: return null
                val y = numberArgument(args, "y") ?: return null
                CompiledControlAction(
                    action.id,
                    CapabilityInvocation(AndroidInteractionAdapter.ACCESSIBILITY_CONTROL, "tap",
                        input = mapOf("x" to x.toString(), "y" to y.toString())),
                    "点击屏幕",
                    "操作坐标：($x, $y)"
                )
            }
            "android_swipe" -> {
                if (!canControlGestures(context) || !hasOnly("x1", "y1", "x2", "y2", "durationMs")) return null
                val x1 = numberArgument(args, "x1") ?: return null
                val y1 = numberArgument(args, "y1") ?: return null
                val x2 = numberArgument(args, "x2") ?: return null
                val y2 = numberArgument(args, "y2") ?: return null
                val duration = durationArgument(args) ?: return null
                CompiledControlAction(
                    action.id,
                    CapabilityInvocation(AndroidInteractionAdapter.ACCESSIBILITY_CONTROL, "swipe",
                        input = mapOf(
                            "x1" to x1.toString(), "y1" to y1.toString(),
                            "x2" to x2.toString(), "y2" to y2.toString(),
                            "durationMs" to duration.toString()
                        )),
                    "滑动屏幕",
                    "操作路径：($x1, $y1) → ($x2, $y2)，时长 $duration ms"
                )
            }
            else -> null
        }
    }

    private fun executeApprovedGesture(
        context: Context,
        operation: String,
        input: Map<String, String>,
        title: String,
        detail: String,
        confirm: (String, String) -> Boolean
    ): JSONObject {
        val gestureBlockReason = gesturePermissionBlockReason(context)
        if (gestureBlockReason != null) {
            return resultJson(
                "NOT_STARTED",
                "手势操作未启动，权限门禁未满足：$gestureBlockReason",
                JSONObject().put("blockReason", gestureBlockReason),
                gestureBlockReason
            )
        }
        if (!confirm(title, detail)) {
            try { AuditLog.record(context, "本机 AI", "android_$operation", "DENIED", "用户拒绝了单次操作确认") } catch (_: Exception) { }
            return resultJson("NOT_STARTED", "The user denied this one-time operation.", JSONObject(), "USER_DENIED")
        }
        val bus = NativeCapabilityRuntime.initialize(context)
        val result = try {
            val invocation = CapabilityInvocation(AndroidInteractionAdapter.ACCESSIBILITY_CONTROL, operation, input = input)
            val approval = bus.approve(invocation)
            bus.invoke(invocation, approval)
        } catch (error: IllegalArgumentException) {
            val detailMessage = error.message ?: "Invalid operation."
            val permissionBlocked = detailMessage.contains("permission", true) ||
                detailMessage.contains("NEEDS_PERMISSION", true) ||
                detailMessage.contains("not available", true)
            return resultJson("NOT_STARTED", detailMessage, JSONObject(), if (permissionBlocked) "PERMISSION_REQUIRED" else "INVALID_INVOCATION")
        } catch (error: IllegalStateException) {
            return approvalFailure(error, "PERMISSION_REQUIRED")
        }
        try { AuditLog.record(context, "本机 AI", "android_$operation", result.status.name, result.errorCode ?: result.summary) }
        catch (_: Exception) { }
        return resultJson(result.status.name, result.summary, JSONObject(result.output), result.errorCode)
    }

    private fun numberArgument(arguments: JSONObject, key: String): Float? {
        val raw = arguments.opt(key) ?: return null
        val value = when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.toDoubleOrNull() ?: return null
            else -> return null
        }
        if (!value.isFinite() || value < 0.0 || value > Float.MAX_VALUE.toDouble()) return null
        return value.toFloat()
    }

    private fun durationArgument(arguments: JSONObject): Long? {
        if (!arguments.has("durationMs")) return 350L
        val raw = arguments.opt("durationMs") ?: return null
        val value = when (raw) {
            is Number -> raw.toDouble().takeIf { it.isFinite() && it % 1.0 == 0.0 }?.toLong()
            is String -> raw.toLongOrNull()
            else -> null
        } ?: return null
        return value.takeIf { it in 80L..2000L }
    }

    private fun executeApprovedVoice(
        context: Context,
        toolName: String,
        invocation: CapabilityInvocation,
        title: String,
        detail: String,
        confirm: (String, String) -> Boolean
    ): JSONObject {
        if (!confirm(title, detail)) {
            try { AuditLog.record(context, "本机 AI", toolName, "DENIED", "用户拒绝语音操作") } catch (_: Exception) { }
            return resultJson("NOT_STARTED", "The user denied this one-time voice operation.", JSONObject(), "USER_DENIED")
        }
        val bus = NativeCapabilityRuntime.initialize(context)
        val result = try {
            val approval = bus.approve(invocation)
            bus.invoke(invocation, approval)
        } catch (error: IllegalArgumentException) {
            return resultJson("NOT_STARTED", error.message ?: "Voice operation is not available.", JSONObject(), "VOICE_CAPABILITY_UNAVAILABLE")
        } catch (error: IllegalStateException) {
            return approvalFailure(error, "VOICE_CAPABILITY_UNAVAILABLE")
        }
        try { AuditLog.record(context, "本机 AI", toolName, result.status.name, result.errorCode ?: result.summary) } catch (_: Exception) { }
        return resultJson(result.status.name, result.summary, JSONObject(result.output), result.errorCode)
    }

    private fun executeApprovedIntent(
        context: Context,
        toolName: String,
        invocation: CapabilityInvocation,
        title: String,
        detail: String,
        confirm: (String, String) -> Boolean
    ): JSONObject {
        if (!canControlIntents(context)) {
            return resultJson("NOT_STARTED", "Enable the FAAR master switch, high privilege mode and local AI intent permission first.", JSONObject(), "PERMISSION_REQUIRED")
        }
        if (!confirm(title, detail)) {
            try { AuditLog.record(context, "本机 AI", toolName, "DENIED", "用户拒绝了单次操作确认") } catch (_: Exception) { }
            return resultJson("NOT_STARTED", "The user denied this one-time operation.", JSONObject(), "USER_DENIED")
        }
        val bus = NativeCapabilityRuntime.initialize(context)
        val result = try {
            val approval = bus.approve(invocation)
            bus.invoke(invocation, approval)
        } catch (error: IllegalArgumentException) {
            val detail = error.message ?: "Invalid operation."
            val permissionBlocked = detail.contains("permission", ignoreCase = true) ||
                detail.contains("NEEDS_PERMISSION", ignoreCase = true) ||
                detail.contains("not available", ignoreCase = true)
            return resultJson(
                "NOT_STARTED",
                detail,
                JSONObject(),
                if (permissionBlocked) "PERMISSION_REQUIRED" else "INVALID_INVOCATION"
            )
        } catch (error: IllegalStateException) {
            return approvalFailure(error, "PERMISSION_REQUIRED")
        }
        try { AuditLog.record(context, "本机 AI", toolName, result.status.name, result.errorCode ?: result.summary) }
        catch (_: Exception) { }
        return resultJson(result.status.name, result.summary, JSONObject(result.output), result.errorCode)
    }

    private fun approvalFailure(error: IllegalStateException, fallbackCode: String): JSONObject {
        val message = error.message ?: "Capability approval is unavailable."
        val code = if (message.contains("adapter is busy", ignoreCase = true)) "ADAPTER_BUSY" else fallbackCode
        return resultJson("NOT_STARTED", message, JSONObject(), code)
    }

    private fun resultJson(status: String, summary: String, output: JSONObject, errorCode: String? = null) =
        JSONObject()
            .put("status", status)
            .put("summary", summary)
            .put("output", output)
            .put("errorCode", errorCode ?: JSONObject.NULL)


}
