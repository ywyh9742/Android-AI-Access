# 0.0.11 功能—入口—状态—授权矩阵

> 本文件是重设计期间的防丢功能清单。依据 `test/0.0.11-test-build-001` 的 Android Manifest、首页路由、主要 Activity、工程结构和逐文件目录核对。矩阵记录的是代码归属与现有证据，不把页面展示等同于功能可用；标为“需实测”的项目不能视为已验收。

## 1. 五个主入口

| 主入口 | 页面/子工作区 | 现有入口与实现归属 | 状态源 / 持久化 | 授权与安全边界 | 现有验证 |
|---|---|---|---|---|---|
| 大厅 | 全局运行总开关、启动引导、就绪摘要与大厅 inline chat composer | `FaarHomeActivity.overview/runtimeMasterCard/setRuntimeMasterEnabled` | `faar_settings.runtime_master_enabled`；运行状态由服务/能力运行时读取 | 关闭总开关会停止 ProjectionService，并撤销配对自动化、语音、BLE 导出、AI intent、高权限等内部授权；不代替 Android 系统权限 | `FaarHomeActivityUiTest`：主开关与引导、五入口与子工作区可达 |
| 原生 | 实时会话、配对状态、视频帧、控制状态与本机接口状态 | 原生子路由 `device`（loopback 状态）与实时会话 `MainActivity`；`ProjectionService`、`FrameSnapshotBridge`、`BridgeServer`、`PairingStore` | 服务运行状态、帧快照、配对存储；本机回环端口由协议文档定义 | MediaProjection 系统同意；配对令牌与客户端范围独立授权；桥接仅限 loopback | `MainActivityNavigationUiTest`、`BridgeServerLifecycleTest`、`PairingStoreTest`；系统弹窗/实机流仍需设备验证 |
| 原生 | 设备状态与系统设置入口 | 首页主路由 `native`；`AndroidDeviceAdapter`、`NativeCapabilityRuntime`、`NativeCapabilityBus` | 能力总线刷新结果；设备状态即时读取 | 总开关关闭时暂停主动设备数据读取；系统设置由 Android 自己处理 | `NativeCapabilityBusTest`；设备读数需实机验证 |
| 原生 | 无障碍树读取、点击/滑动 | `FaarAccessibilityService`、`AndroidInteractionAdapter`、`GestureRequestPolicy` | Android 无障碍服务连接状态；策略由请求上下文评估 | 必须由用户在 Android 设置启用服务；敏感动作仍受调用策略/确认控制 | `GestureRequestPolicyTest`、相关 instrumentation 覆盖；系统授权与 HyperOS 行为需实测 |
| 原生 | 屏幕采集、实时预览、视频/帧服务 | `MainActivity`、`ProjectionService`、`FrameSnapshotBridge` | MediaProjection 生命周期与帧快照状态 | 每次由 Android 系统弹窗授权；总开关、前台服务与数据外发同意分别处理 | `MainActivityNavigationUiTest`；需真机验证系统授权、前后台和帧传输 |
| 原生 | BLE 扫描、连接、GATT、通知与分析 | `BleExplorerActivity`、`BleSessionController`、`BluetoothCapabilityAdapter`、`BleProtocolAnalyzer`、`BlueSharkEvidenceAnalyzer` | BLE 会话控制器；扫描/连接状态由 Android BLE API 返回 | Android 12+ SCAN/CONNECT；旧系统定位权限；配对与 GATT 由系统协议管理 | `BleSessionControllerTest`、`BleProtocolAnalyzerTest`、`BlueSharkEvidenceAnalyzerTest`；需外设实测 |
| 原生 | Android TTS、本机语音输出 | `VoiceOutputAdapter`、`VoiceOutputEngine`；AI 能力目录中的本机预览 | Android TTS 引擎运行状态；配对语音开关存于 `faar_settings.allow_paired_voice` | 本机 AI 调用逐次确认；外部 Agent 语音默认关闭，需独立授权和高权限模式 | `NativeCapabilityBusTest` / 配对策略相关测试；设备语音与蓝牙音频路由需实测 |
| 接入 | Provider 列表、端点、模型 ID、密钥与模型发现 | `MainActivity` 的 `open_ai_center` 路由；`AiProviderCatalog`、`AiProviderStore`、`AiProviderPolicy`、`ProviderModelCatalog` | Provider 配置持久化与 Keystore 加密凭据；目录统一提供 ID/协议元数据 | 配置模型不授予设备权限；请求数据发送到所选服务商 | `AiProviderCatalogTest`、`ProviderModelCatalogTest`、`AiProviderPolicyTest`、`AiProviderHttpClientTest` |
| 接入 | AI 能力目录 | 首页子路由 `ai_capabilities`；`FaarHomeActivity.aiCapabilities`，能力实现分散在各 adapter/runtime | 对应能力自己的真实运行状态，不另造“目录状态” | 每项能力沿用所属原生/Provider/Agent 授权边界 | 能力策略/模块测试覆盖底层逻辑；`FaarHomeActivityUiTest.aiWorkspaceShowsFullChatEntryAndConfiguredModelStatus` 覆盖目录入口可达性；目录逐项实测待补 |
| 聊天 | 完整对话、模型切换、历史、新对话 | 主入口启动 `AiChatActivity`；`ChatHistoryStore`、`AiProviderHttpClient` | `ChatHistoryStore`；当前页面请求/消息状态 | 每次请求遵守 Provider 数据目的地与用户选择；工具调用另行审批 | `AiChatUiSmokeTest`、`AiChatActivityDraftTest`、`ChatHistoryStoreTest`、Provider HTTP 测试 |
| 聊天 | 图片/文件导入、分享接收、取消 | `AiChatActivity`、`FileIntakeReader`、`FileIntakeBatchPolicy`、`AiImagePayloadBuilder`；Manifest SEND/SEND_MULTIPLE | 当前待发送文件状态；URI 权限与批处理策略 | 选择文件后仅读取用户选定内容；发送到模型前需明确数据外发同意；请求可取消 | `FileIntakeBatchPolicyTest`、`AiImagePayloadBuilderTest`、`AiChatUiSmokeTest` |
| 聊天 | AI 工具调用、动作审批与执行结果 | `AiToolRuntime`、`AiToolSchemas`、`AiRuntimeContext`、`AiChatActivity` | 请求上下文、能力总线、审计记录 | 固定工具 allowlist、参数校验、逐次确认/策略检查；模型不能自行授予权限 | `AiToolSchemasTest`、`GestureRequestPolicyTest`、instrumentation policy test |
| 设置 | Android 权限中心 | 首页子路由 `permissions`；`FaarHomeActivity.permissionsCenter` | Android PackageManager/Settings 与服务实际状态；内部授权单独存储 | 蓝牙/通知运行时权限；无障碍、MediaProjection、电池优化等走系统授权页 | `FaarHomeActivityUiTest.permissionsCenterExposesActionableBluetoothAndNotificationGrants`；需实机逐项授予/撤销 |
| 设置 | 配对客户端授权、高权限模式、撤销 | 首页 `permissions` / `automationConsent`；`PairedAutomationPolicy`、`PairingStore` | `faar_settings` 内部授权项 + 配对存储 | 默认关闭；高权限模式、运行总开关、Android 无障碍和配对令牌分别生效 | `PairedAutomationPolicyTest`、`PairingStoreTest` |
| 设置 | MCP / 外部工具连接器 | 首页子路由 `plugins`；`McpConnectorStore`、`McpHttpClient`、`ExtensionTrustPolicy` | MCP 连接配置与信任策略存储 | 连接器不授予 Android 权限；工具调用仍需逐次确认；扩展信任策略不可绕过 | `McpHttpClientTest`、`ExtensionTrustPolicyTest` |
| 设置 | AI 活动记录 | 首页子路由 `activity`；`AuditLog` | 本地有界审计日志 | 不记录 prompt、凭据、屏幕图像、触摸坐标或播报正文；覆盖范围需如实披露 | `AuditLogTest` |
| 设置 | 多 AI 协作 | 首页子路由 `collaboration` → `CollaborationActivity`；`CollaborationSessionStore`、`CollaborationEvidence` | 协作会话与证据存储 | 需要至少两个已配置模型；模型请求仍遵循 Provider 数据边界 | `CollaborationEvidenceTest`、`CollaborationSessionStoreTest`；多模型联网流程需实测 |
| 设置 | 外观、显示、视频偏好、开发者诊断、法律信息 | `FaarHomeActivity.settings`、`FaarAppearance`、`FaarLegalActivity`、`MainActivity` developer route | `faar_settings`、`faar_legal.accepted_version` | 首次协议同意；显示偏好不改变运行权限 | `FaarAppearanceStyleTest`、`FaarHomeActivityUiTest.settingsDisplaysTheBuiltApplicationVersion` |

## 2. 保留的独立工作区与 Activity

- 唯一 Launcher：`FaarHomeActivity`。
- 首次协议：`FaarLegalActivity`；不得建立第二套简化协议门控。
- 屏幕会话：`MainActivity`；不是第二个首页。
- 聊天：`AiChatActivity`；同时保留系统分享 Intent。
- BLE：`BleExplorerActivity`。
- 多 AI 协作：`CollaborationActivity`。
- 后台服务：`ProjectionService`、`FaarAccessibilityService`。
- 以上组件、Manifest 权限、Intent、服务生命周期和外部协议均不因导航重设计而删除或改名。

## 3. 状态与安全不变量

1. 可用、已配置、已授权、已启用、运行中、失败/不可用必须分别显示，不用单一“就绪”布尔值替代。
2. 模型配置、Android 系统权限、FAAR 内部同意、配对客户端授权、数据外发同意互不替代。
3. 运行总开关关闭时撤销高权限配对授权并停止受控服务；不得通过导航改造改变此行为。
4. 本地桥接仅 loopback；视频/帧/控制协议端口与消息格式保持兼容。
5. 文件导入、历史记录、Provider 凭据、配对密钥、协作记录、偏好设置均不得因重建 UI 而清空或迁移。
6. 不以删除测试、弱化断言、伪造状态或用静态卡片代替真实运行路径来“通过”。

## 4. 当前已知验证缺口

- Robolectric/JVM 测试覆盖策略、外观和部分导航；ARM64 CI 不启动 Android 模拟器。
- MediaProjection 系统授权、HyperOS 无障碍与后台策略、BLE 外设/GATT、TTS 音频路由、真实 Provider 网络、MCP 外部服务和多模型协作仍需设备/服务端实测。
- 0.2.6 历史样本 APK 已定位，但目前只有源码结构已核对，APK 实际页面画面尚未完成检查；不能把源码参考冒充 APK 视觉验收。

## 5. 每次改动的核对顺序

改动前：读项目规则 → 核对目标分支源码/Manifest/调用方/测试 → 对照本矩阵。
改动后：检查对应矩阵行 → 保留测试并补回归 → 检查 Manifest/权限/协议/持久化 → 更新权威文档、索引和工作日志 → 最后只运行一次完整 CI。
