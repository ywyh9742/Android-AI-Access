package dev.feiyu.faar

import java.util.Collections

/**
 * FAAR's permission-aware capability contract.
 *
 * This layer describes what an adapter can do; it does not grant permissions
 * or execute Android operations. Concrete adapters must report live availability
 * before an ActionPlan can be executed.
 */
enum class CapabilityCategory {
    FILES, SHARING, APP_INTEGRATION, CLIPBOARD, NOTIFICATIONS, BLUETOOTH, AUDIO_OUTPUT,
    DEVICE_STATE, ACCESSIBILITY, SCREEN_CAPTURE, EXTERNAL_TOOL
}

enum class CapabilitySource {
    ANDROID_DOCUMENT_PROVIDER, ANDROID_INTENT, ANDROID_CLIPBOARD,
    ANDROID_NOTIFICATION_LISTENER, ANDROID_SENSOR_API,
    ANDROID_ACCESSIBILITY, ANDROID_MEDIA_PROJECTION, ANDROID_BLUETOOTH_GATT, ANDROID_TEXT_TO_SPEECH, PLUGIN
}

enum class CapabilityAccess { READ, WRITE, READ_WRITE, CONTROL }
enum class CapabilityAvailability { AVAILABLE, NEEDS_PERMISSION, UNAVAILABLE, NOT_CONNECTED, UNKNOWN }
enum class RiskLevel { LOW, MODERATE, HIGH, CRITICAL }
enum class Reversibility { REVERSIBLE, PARTIALLY_REVERSIBLE, IRREVERSIBLE, UNKNOWN }
enum class ExecutionStatus { COMPLETED, PARTIAL, FAILED, TIMED_OUT, UNVERIFIED, NOT_STARTED }

enum class PermissionKind { RUNTIME, SPECIAL_ACCESS, ACCESSIBILITY_SERVICE, SESSION_CONSENT, OPTIONAL_PRIVILEGED }

enum class PermissionState { GRANTED, NOT_GRANTED, UNKNOWN, EXPIRED, REVOKED }

data class PermissionRequirement(
    val permissionId: String,
    val userFacingName: String,
    val explanation: String,
    val kind: PermissionKind = PermissionKind.RUNTIME,
    val state: PermissionState = PermissionState.UNKNOWN
) {
    val granted: Boolean
        get() = state == PermissionState.GRANTED
}

data class DataEgress(
    val destination: String,
    val dataCategories: List<String>,
    val isExternal: Boolean = true
)

data class AndroidCapability(
    val id: String,
    val title: String,
    val description: String,
    val category: CapabilityCategory,
    val source: CapabilitySource,
    val access: CapabilityAccess,
    val risk: RiskLevel,
    val reversibility: Reversibility,
    val permissionRequirements: List<PermissionRequirement> = emptyList(),
    val availability: CapabilityAvailability = CapabilityAvailability.UNKNOWN,
    val availabilityReason: String? = null,
    val supportedInput: String? = null,
    val supportedOutput: String? = null
)

data class CapabilityRegistrySnapshot(
    val revision: Long,
    val capabilities: List<AndroidCapability>
)

class CapabilityRegistry {
    private val entries = LinkedHashMap<String, AndroidCapability>()
    private var revision: Long = 0

    @Synchronized
    fun register(capability: AndroidCapability) {
        require(capability.id.isNotBlank()) { "Capability id must not be blank" }
        require(!entries.containsKey(capability.id)) {
            "Capability already registered: ${capability.id}. Use replace() explicitly."
        }
        entries[capability.id] = capability.immutableCopy()
        revision++
    }

    @Synchronized
    fun replace(capability: AndroidCapability) {
        require(capability.id.isNotBlank()) { "Capability id must not be blank" }
        require(entries.containsKey(capability.id)) {
            "Cannot replace an unknown capability: ${capability.id}"
        }
        entries[capability.id] = capability.immutableCopy()
        revision++
    }

    @Synchronized
    fun snapshot(): CapabilityRegistrySnapshot =
        CapabilityRegistrySnapshot(revision, immutableCapabilities(entries.values))

    @Synchronized
    fun get(id: String): AndroidCapability? = entries[id]?.immutableCopy()

    @Synchronized
    fun all(): List<AndroidCapability> = immutableCapabilities(entries.values)

    @Synchronized
    fun available(): List<AndroidCapability> =
        immutableCapabilities(entries.values.filter { it.availability == CapabilityAvailability.AVAILABLE })

    companion object {
        /**
         * Descriptors only. Availability remains UNKNOWN until a real Android
         * adapter checks the device and the current permission state.
         */
        fun androidDefaults(): CapabilityRegistry = CapabilityRegistry().apply {
            register(AndroidCapability(
                id = "android.document.open",
                title = "选择文件或文档",
                description = "通过系统文档选择器读取用户明确选择的文件。",
                category = CapabilityCategory.FILES,
                source = CapabilitySource.ANDROID_DOCUMENT_PROVIDER,
                access = CapabilityAccess.READ,
                risk = RiskLevel.LOW,
                reversibility = Reversibility.REVERSIBLE,
                supportedInput = "MIME type / picker options",
                supportedOutput = "User-selected content URI"
            ))
            register(AndroidCapability(
                id = "android.share.receive",
                title = "接收系统分享",
                description = "接收用户从其他应用主动分享给 FAAR 的内容。",
                category = CapabilityCategory.SHARING,
                source = CapabilitySource.ANDROID_INTENT,
                access = CapabilityAccess.READ,
                risk = RiskLevel.LOW,
                reversibility = Reversibility.REVERSIBLE,
                supportedInput = "ACTION_SEND / ACTION_SEND_MULTIPLE",
                supportedOutput = "Shared text, stream URI or URI list"
            ))
            register(AndroidCapability(
                id = "android.app.intent",
                title = "调用其他应用",
                description = "通过显式 Intent 或 Deep Link 请求其他应用处理任务。",
                category = CapabilityCategory.APP_INTEGRATION,
                source = CapabilitySource.ANDROID_INTENT,
                access = CapabilityAccess.CONTROL,
                risk = RiskLevel.MODERATE,
                reversibility = Reversibility.UNKNOWN,
                supportedInput = "Allowlisted Intent action / URI",
                supportedOutput = "Launch result; target-app outcome may be unverified"
            ))
            register(AndroidCapability(
                id = "android.clipboard.read",
                title = "读取剪贴板",
                description = "仅在 Android 系统允许的前台或用户交互场景读取。",
                category = CapabilityCategory.CLIPBOARD,
                source = CapabilitySource.ANDROID_CLIPBOARD,
                access = CapabilityAccess.READ,
                risk = RiskLevel.HIGH,
                reversibility = Reversibility.REVERSIBLE,
                supportedInput = "Foreground user-initiated request",
                supportedOutput = "Clipboard text or clip metadata"
            ))
            register(AndroidCapability(
                id = "android.notifications.read",
                title = "读取通知",
                description = "需要用户在系统设置中单独授予通知访问权限。",
                category = CapabilityCategory.NOTIFICATIONS,
                source = CapabilitySource.ANDROID_NOTIFICATION_LISTENER,
                access = CapabilityAccess.READ,
                risk = RiskLevel.HIGH,
                reversibility = Reversibility.REVERSIBLE,
                permissionRequirements = listOf(PermissionRequirement(
                    "android.special_access.notification_listener",
                    "通知使用权",
                    "需要用户在系统设置中单独启用通知访问；Manifest 服务绑定声明本身不代表已获授权。",
                    kind = PermissionKind.SPECIAL_ACCESS
                ))
            ))
            register(AndroidCapability(
                id = "android.sensors.read",
                title = "读取设备传感器",
                description = "按具体传感器类型、权限和采样频率读取设备状态。",
                category = CapabilityCategory.DEVICE_STATE,
                source = CapabilitySource.ANDROID_SENSOR_API,
                access = CapabilityAccess.READ,
                risk = RiskLevel.MODERATE,
                reversibility = Reversibility.REVERSIBLE
            ))
            register(AndroidCapability(
                id = "android.accessibility.control",
                title = "无障碍交互",
                description = "通过用户在系统设置中主动启用的无障碍服务执行界面操作。",
                category = CapabilityCategory.ACCESSIBILITY,
                source = CapabilitySource.ANDROID_ACCESSIBILITY,
                access = CapabilityAccess.CONTROL,
                risk = RiskLevel.HIGH,
                reversibility = Reversibility.UNKNOWN,
                permissionRequirements = listOf(PermissionRequirement(
                    "android.accessibility.enabled",
                    "无障碍服务",
                    "需要用户在 Android 无障碍设置中主动启用 FAAR。",
                    kind = PermissionKind.ACCESSIBILITY_SERVICE
                ))
            ))
            register(AndroidCapability(
                id = "android.screen.capture",
                title = "屏幕采集",
                description = "通过 Android MediaProjection 在系统授权后采集屏幕。",
                category = CapabilityCategory.SCREEN_CAPTURE,
                source = CapabilitySource.ANDROID_MEDIA_PROJECTION,
                access = CapabilityAccess.READ,
                risk = RiskLevel.HIGH,
                reversibility = Reversibility.REVERSIBLE,
                permissionRequirements = listOf(PermissionRequirement(
                    "android.session.media_projection",
                    "本次屏幕采集授权",
                    "MediaProjection 是会话级授权；每次新采集会话都必须按 Android 系统流程重新请求用户同意。",
                    kind = PermissionKind.SESSION_CONSENT
                ))
            ))
        }
    }
}

data class ActionStep(
    val id: String,
    val capabilityId: String,
    val action: String,
    val target: String? = null,
    val dataObjects: List<String> = emptyList(),
    val egress: List<DataEgress> = emptyList(),
    val expectedResult: String? = null
)

data class ActionPlan(
    val id: String,
    val title: String,
    val requestedBy: String,
    val steps: List<ActionStep>,
    val createdAtEpochMs: Long,
    val userApprovalRequired: Boolean = true
)

data class ActionStepPreview(
    val stepId: String,
    val capabilityTitle: String,
    val sourceLabel: String,
    val action: String,
    val target: String?,
    val dataToReadOrChange: List<String>,
    val permissions: List<PermissionRequirement>,
    val externalDestinations: List<DataEgress>,
    val risk: RiskLevel,
    val reversibility: Reversibility,
    val availability: CapabilityAvailability,
    val availabilityReason: String?,
    val expectedResult: String?
)

data class ActionPreview(
    val planId: String,
    val title: String,
    val requestedBy: String,
    val steps: List<ActionStepPreview>,
    val requiresUserApproval: Boolean,
    /** Prerequisites are satisfied; this is not itself a user-approval receipt. */
    val canExecute: Boolean,
    val blockers: List<String>,
    val registryRevision: Long = 0,
    val readyForApproval: Boolean = canExecute
)

object ActionPreviewBuilder {
    fun build(plan: ActionPlan, registry: CapabilityRegistry): ActionPreview {
        val snapshot = registry.snapshot()
        val capabilities = snapshot.capabilities.associateBy { it.id }
        val blockers = mutableListOf<String>()
        if (plan.id.isBlank()) blockers += "任务计划 ID 不能为空"
        if (plan.title.isBlank()) blockers += "任务标题不能为空"
        if (plan.requestedBy.isBlank()) blockers += "请求来源不能为空"
        if (plan.steps.isEmpty()) blockers += "任务计划没有任何步骤"
        if (plan.steps.any { it.id.isBlank() }) blockers += "步骤 ID 不能为空"
        if (plan.steps.map { it.id }.size != plan.steps.map { it.id }.toSet().size) {
            blockers += "任务计划包含重复步骤 ID"
        }
        if (plan.steps.any { it.capabilityId.isBlank() || it.action.isBlank() }) {
            blockers += "步骤能力 ID 和操作名称不能为空"
        }
        val previews = plan.steps.map { step ->
            val capability = capabilities[step.capabilityId]
            if (capability == null) {
                blockers += "步骤「${step.action}」引用了未注册能力：${step.capabilityId}"
                return@map ActionStepPreview(
                    stepId = step.id,
                    capabilityTitle = "未知能力",
                    sourceLabel = "未注册",
                    action = step.action,
                    target = step.target,
                    dataToReadOrChange = step.dataObjects,
                    permissions = emptyList(),
                    externalDestinations = step.egress,
                    risk = RiskLevel.CRITICAL,
                    reversibility = Reversibility.UNKNOWN,
                    availability = CapabilityAvailability.UNAVAILABLE,
                    availabilityReason = "能力未注册，禁止执行。",
                    expectedResult = step.expectedResult
                )
            }

            if (capability.availability != CapabilityAvailability.AVAILABLE) {
                blockers += "${capability.title}：${capability.availabilityReason ?: capability.availability.name}"
            }
            if (capability.permissionRequirements.any { !it.granted }) {
                blockers += "${capability.title}：仍有未满足的权限要求"
            }

            ActionStepPreview(
                stepId = step.id,
                capabilityTitle = capability.title,
                sourceLabel = sourceLabel(capability.source),
                action = step.action,
                target = step.target,
                dataToReadOrChange = step.dataObjects,
                permissions = capability.permissionRequirements,
                externalDestinations = step.egress,
                risk = capability.risk,
                reversibility = capability.reversibility,
                availability = capability.availability,
                availabilityReason = capability.availabilityReason,
                expectedResult = step.expectedResult
            )
        }
        return ActionPreview(
            planId = plan.id,
            title = plan.title,
            requestedBy = plan.requestedBy,
            steps = previews,
            requiresUserApproval = plan.userApprovalRequired,
            canExecute = previews.isNotEmpty() && blockers.isEmpty(),
            blockers = blockers.distinct(),
            registryRevision = snapshot.revision,
            readyForApproval = previews.isNotEmpty() && blockers.isEmpty()
        )
    }

    private fun sourceLabel(source: CapabilitySource): String = when (source) {
        CapabilitySource.ANDROID_DOCUMENT_PROVIDER -> "Android 文档提供器"
        CapabilitySource.ANDROID_INTENT -> "Android Intent / Deep Link"
        CapabilitySource.ANDROID_CLIPBOARD -> "Android 剪贴板 API"
        CapabilitySource.ANDROID_NOTIFICATION_LISTENER -> "Android 通知监听服务"
        CapabilitySource.ANDROID_SENSOR_API -> "Android Sensor API"
        CapabilitySource.ANDROID_ACCESSIBILITY -> "Android 无障碍服务"
        CapabilitySource.ANDROID_MEDIA_PROJECTION -> "Android MediaProjection"
        CapabilitySource.ANDROID_BLUETOOTH_GATT -> "Android Bluetooth GATT"
        CapabilitySource.ANDROID_TEXT_TO_SPEECH -> "Android TextToSpeech"
        CapabilitySource.PLUGIN -> "外部插件"
    }
}

data class ActionStepResult(
    val stepId: String,
    val status: ExecutionStatus,
    val detail: String,
    val evidence: List<String> = emptyList()
)

data class ExecutionReport(
    val planId: String,
    val results: List<ActionStepResult>,
    val finishedAtEpochMs: Long,
    val expectedStepIds: List<String> = emptyList()
) {
    val overallStatus: ExecutionStatus
        get() = when {
            results.isEmpty() -> ExecutionStatus.UNVERIFIED
            results.map { it.stepId }.size != results.map { it.stepId }.toSet().size -> ExecutionStatus.UNVERIFIED
            expectedStepIds.isNotEmpty() && (
                expectedStepIds.size != expectedStepIds.toSet().size ||
                    results.map { it.stepId }.toSet() != expectedStepIds.toSet()
                ) -> ExecutionStatus.UNVERIFIED
            results.all { it.status == ExecutionStatus.COMPLETED } -> ExecutionStatus.COMPLETED
            results.any { it.status == ExecutionStatus.FAILED } -> ExecutionStatus.FAILED
            results.any { it.status == ExecutionStatus.PARTIAL } -> ExecutionStatus.PARTIAL
            else -> ExecutionStatus.UNVERIFIED
        }
}


private fun AndroidCapability.immutableCopy(): AndroidCapability = copy(
    permissionRequirements = Collections.unmodifiableList(
        permissionRequirements.map { it.copy() }
    )
)

private fun immutableCapabilities(
    values: Collection<AndroidCapability>
): List<AndroidCapability> = Collections.unmodifiableList(
    values.map { it.immutableCopy() }
)
