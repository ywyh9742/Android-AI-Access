package dev.feiyu.faar

import android.content.Context

/**
 * First built-in adapter bundle.
 *
 * It wraps the existing accessibility and MediaProjection runtime without
 * changing their service implementations or their local bridge protocol.
 */
class AndroidInteractionAdapter(private val context: Context) : NativeCapabilityAdapter {
    override val info = CapabilityAdapterInfo(
        id = "faar.android.interaction",
        name = "FAAR Android Interaction",
        version = "1.0.0"
    )

    override fun discover(): List<AndroidCapability> = listOf(
        accessibilityCapability(),
        screenSessionCapability()
    )

    override fun inspect(capabilityId: String): AndroidCapability? = when (capabilityId) {
        ACCESSIBILITY_CONTROL -> accessibilityCapability()
        SCREEN_SESSION_STATUS -> screenSessionCapability()
        else -> null
    }

    override fun invoke(invocation: CapabilityInvocation): CapabilityInvocationResult =
        when (invocation.capabilityId) {
            ACCESSIBILITY_CONTROL -> invokeAccessibility(invocation)
            SCREEN_SESSION_STATUS -> {
                if (invocation.operation != "status") {
                    invalid("Screen session status supports only the status operation.")
                } else {
                    CapabilityInvocationResult(
                        status = ExecutionStatus.COMPLETED,
                        summary = if (ProjectionService.isRunning) {
                            "Screen capture session is active."
                        } else {
                            "Screen capture session is not active."
                        },
                        output = mapOf("active" to ProjectionService.isRunning.toString()),
                        evidence = listOf("ProjectionService.isRunning")
                    )
                }
            }
            else -> CapabilityInvocationResult(
                ExecutionStatus.FAILED,
                "Unsupported capability.",
                errorCode = "CAPABILITY_NOT_FOUND"
            )
        }

    private fun accessibilityCapability(): AndroidCapability {
        val prefs = context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        val serviceEnabled = FaarAccessibilityService.isConnected()
        val serviceEnabledInSettings = FaarAccessibilityService.isEnabledInSystemSettings(context)
        val masterEnabled = prefs.getBoolean("runtime_master_enabled", false)
        val highPrivilegeEnabled = prefs.getBoolean("high_privilege_mode", false)
        val automationAllowed = prefs.getBoolean("allow_paired_automation", false)
        val blockReason = PairedAutomationPolicy.blockReason(
            runtimeMasterEnabled = masterEnabled,
            highPrivilegeEnabled = highPrivilegeEnabled,
            consentEnabled = automationAllowed,
            accessibilityServiceEnabled = serviceEnabled
        )
        val enabled = blockReason == null
        val reason = when (blockReason) {
            PairedAutomationPolicy.RUNTIME_MASTER_DISABLED -> "请先开启 FAAR 总开关。"
            PairedAutomationPolicy.HIGH_PRIVILEGE_REQUIRED -> "请先解锁高权限模式。"
            PairedAutomationPolicy.CONSENT_REQUIRED -> "请在控制中心单独允许 Agent 点击与滑动。"
            PairedAutomationPolicy.ACCESSIBILITY_NOT_ENABLED -> if (serviceEnabledInSettings)
                "Android 设置已启用 FAAR 无障碍，但服务尚未连接；请重新启用该服务或检查系统绑定状态。"
                else "请先在 Android 设置中启用 FAAR 无障碍服务。"
            else -> null
        }
        return AndroidCapability(
            id = ACCESSIBILITY_CONTROL,
            title = "无障碍手势控制",
            description = "通过已连接的 FAAR 无障碍服务执行点击和滑动；不读取界面树。",
            category = CapabilityCategory.ACCESSIBILITY,
            source = CapabilitySource.ANDROID_ACCESSIBILITY,
            access = CapabilityAccess.CONTROL,
            risk = RiskLevel.MODERATE,
            reversibility = Reversibility.UNKNOWN,
            permissionRequirements = listOf(
                PermissionRequirement(
                    permissionId = "android.accessibility.enabled",
                    userFacingName = "FAAR 无障碍服务",
                    explanation = "需要用户在 Android 无障碍设置中主动启用，并等待 FAAR 服务完成系统绑定。",
                    kind = PermissionKind.ACCESSIBILITY_SERVICE,
                    state = if (serviceEnabledInSettings) PermissionState.GRANTED else PermissionState.NOT_GRANTED
                ),
                PermissionRequirement(
                    permissionId = "faar.runtime.master",
                    userFacingName = "FAAR 运行总开关",
                    explanation = "必须开启 FAAR 总开关。",
                    kind = PermissionKind.OPTIONAL_PRIVILEGED,
                    state = if (masterEnabled) PermissionState.GRANTED else PermissionState.NOT_GRANTED
                ),
                PermissionRequirement(
                    permissionId = "faar.runtime.high_privilege",
                    userFacingName = "高权限模式",
                    explanation = "必须先通过长按与风险确认解锁。",
                    kind = PermissionKind.OPTIONAL_PRIVILEGED,
                    state = if (highPrivilegeEnabled) PermissionState.GRANTED else PermissionState.NOT_GRANTED
                ),
                PermissionRequirement(
                    permissionId = "faar.agent.automation",
                    userFacingName = "Agent 点击与滑动授权",
                    explanation = "需要在控制中心单独允许。",
                    kind = PermissionKind.OPTIONAL_PRIVILEGED,
                    state = if (automationAllowed) PermissionState.GRANTED else PermissionState.NOT_GRANTED
                )
            ),
            availability = if (enabled) CapabilityAvailability.AVAILABLE else CapabilityAvailability.NEEDS_PERMISSION,
            availabilityReason = reason,
            supportedInput = "tap: x,y; swipe: x1,y1,x2,y2,durationMs; tap_target: target; tap_visual: normalized x,y,frameTimestampMs,screenWidthPx,screenHeightPx; scroll: direction,amount,target",
            supportedOutput = "Gesture dispatch completion"
        )
    }

    private fun screenSessionCapability() = AndroidCapability(
        id = SCREEN_SESSION_STATUS,
        title = "屏幕采集会话状态",
        description = "读取现有 MediaProjection 服务是否正在运行；不启动采集，也不读取屏幕内容。",
        category = CapabilityCategory.SCREEN_CAPTURE,
        source = CapabilitySource.ANDROID_MEDIA_PROJECTION,
        access = CapabilityAccess.READ,
        risk = RiskLevel.LOW,
        reversibility = Reversibility.REVERSIBLE,
        availability = CapabilityAvailability.AVAILABLE,
        supportedInput = "status",
        supportedOutput = "active: boolean"
    )

    private fun invokeAccessibility(invocation: CapabilityInvocation): CapabilityInvocationResult {
        val service = FaarAccessibilityService.active ?: run {
            val enabledInSettings = FaarAccessibilityService.isEnabledInSystemSettings(context)
            return CapabilityInvocationResult(
                ExecutionStatus.NOT_STARTED,
                if (enabledInSettings)
                    "Android 设置已启用 FAAR 无障碍，但服务尚未连接；请重新启用服务或检查系统绑定状态。"
                else "FAAR 无障碍服务尚未在 Android 设置中启用。",
                errorCode = if (enabledInSettings) "ACCESSIBILITY_SERVICE_NOT_BOUND" else "ACCESSIBILITY_NOT_ENABLED"
            )
        }

        if (invocation.operation == "tap_target") {
            val target = invocation.input["target"]?.trim().orEmpty()
            if (target.isBlank() || target.length > 120) return invalid("tap_target requires a target label of 1-120 characters.")
            return semanticResult(FaarAccessibilityService.performSemanticTapOutcome(target))
        }
        if (invocation.operation == "tap_visual") {
            val x = invocation.input["x"]?.toIntOrNull()
            val y = invocation.input["y"]?.toIntOrNull()
            val timestamp = invocation.input["frameTimestampMs"]?.toLongOrNull()
            val width = invocation.input["screenWidthPx"]?.toIntOrNull()
            val height = invocation.input["screenHeightPx"]?.toIntOrNull()
            if (x == null || y == null || timestamp == null || width == null || height == null) {
                return invalid("tap_visual requires normalized x/y, frame timestamp and original screen dimensions.")
            }
            return semanticResult(FaarAccessibilityService.performVisualTapOutcome(x, y, timestamp, width, height))
        }
        if (invocation.operation == "scroll") {
            val direction = invocation.input["direction"]?.trim().orEmpty()
            val amount = invocation.input["amount"]?.trim().orEmpty()
            val target = invocation.input["target"]?.trim().orEmpty()
            if (direction !in setOf("up", "down", "left", "right") ||
                amount !in setOf("small", "medium", "large") || target.length > 120) {
                return invalid("scroll requires direction up/down/left/right, amount small/medium/large, and an optional target.")
            }
            return semanticResult(FaarAccessibilityService.performSemanticScrollOutcome(direction, amount, target))
        }

        val outcome = when (invocation.operation) {
            "tap" -> {
                val x = invocation.input.floatValue("x") ?: return invalid("tap requires finite x and y.")
                val y = invocation.input.floatValue("y") ?: return invalid("tap requires finite x and y.")
                if (x < 0f || y < 0f) return invalid("Coordinates must not be negative.")
                FaarAccessibilityService.performTapOutcome(x, y)
            }
            "swipe" -> {
                val x1 = invocation.input.floatValue("x1") ?: return invalid("swipe requires finite x1,y1,x2,y2.")
                val y1 = invocation.input.floatValue("y1") ?: return invalid("swipe requires finite x1,y1,x2,y2.")
                val x2 = invocation.input.floatValue("x2") ?: return invalid("swipe requires finite x1,y1,x2,y2.")
                val y2 = invocation.input.floatValue("y2") ?: return invalid("swipe requires finite x1,y1,x2,y2.")
                if (listOf(x1, y1, x2, y2).any { it < 0f }) return invalid("Coordinates must not be negative.")
                val durationRaw = invocation.input["durationMs"]
                val duration = if (durationRaw == null) 350L else
                    durationRaw.toLongOrNull()?.takeIf { it in 80L..2000L }
                        ?: return invalid("durationMs must be an integer between 80 and 2000.")
                FaarAccessibilityService.performSwipeOutcome(x1, y1, x2, y2, duration)
            }
            else -> return invalid("Accessibility supports tap and swipe operations.")
        }

        return when (outcome) {
            GestureDispatchOutcome.COMPLETED -> CapabilityInvocationResult(
                ExecutionStatus.COMPLETED,
                "Android accepted and completed the accessibility gesture callback.",
                output = mapOf("operation" to invocation.operation, "outcome" to "completed"),
                evidence = listOf("AccessibilityService.GestureResultCallback.onCompleted")
            )
            GestureDispatchOutcome.NOT_DISPATCHED -> CapabilityInvocationResult(
                ExecutionStatus.FAILED,
                "The accessibility gesture was not dispatched.",
                output = mapOf("outcome" to "not_dispatched", "retrySafe" to "true"),
                errorCode = "GESTURE_NOT_DISPATCHED"
            )
            GestureDispatchOutcome.UNKNOWN -> CapabilityInvocationResult(
                ExecutionStatus.TIMED_OUT,
                "Android may have partially or fully applied the gesture, but completion was not confirmed. Reconcile the screen before retrying.",
                output = mapOf("outcome" to "unknown", "retrySafe" to "false"),
                errorCode = "GESTURE_OUTCOME_UNKNOWN"
            )
        }
    }

    private fun semanticResult(outcome: AccessibilityActionResult) = CapabilityInvocationResult(
        status = outcome.status,
        summary = outcome.summary,
        output = outcome.output,
        errorCode = outcome.errorCode
    )

    private fun Map<String, String>.floatValue(key: String): Float? =
        this[key]?.toFloatOrNull()?.takeIf { it.isFinite() }

    private fun invalid(message: String) = CapabilityInvocationResult(
        ExecutionStatus.NOT_STARTED,
        message,
        errorCode = "INVALID_INVOCATION"
    )

    companion object {
        const val ACCESSIBILITY_CONTROL = "android.accessibility.control"
        const val SCREEN_SESSION_STATUS = "android.screen.capture.session.status"
    }
}
