# 完整文件目录与关联信息

> 本文是当前统一工作分支的活动工程、配置、维护文档与关键归档文件目录，列出精确路径及用途。不可变历史源码快照不在此重复展开全部内部文件：每个版本以 `release/source-code/README.md` 和对应版本 `README.md` 登记来源 commit、Android tree SHA、文件数及快照目录；快照内部文件以 Git tree 中的实际路径为准。新增、移动或改名活动文件后，必须同步更新本文。本文不替代源码、测试或协议本身。

- 仓库：`ywyh9742/Android-AI-Access`
- 核验规则：文件数量与路径以每次更新时重新读取的统一工作分支 Git tree 为准，不把固定 tree SHA 当作永久基准。
- Git tree 数量以最新统一工作分支递归树核验结果为准，避免手工维护过期计数。
- 二进制文件仅登记路径、类别和关联元数据，不把二进制内容伪装成可读源码。

## 按任务查找

| 快速分类导航 | `index/QUICK-FIND.md` |

| 任务 | 入口 |
|---|---|
| 快速理解项目与规则 | `index/README.md`、`index/AGENTS.md` |
| 找架构/页面/权限边界 | `index/ANDROID_AI_ACCESS_SYSTEM_MAP.md` |
| 查功能实现状态与限制 | `index/IMPLEMENTATION_STATUS.md` |
| 查产品方向 | `index/PRODUCT_VISION.md` |
| 找 Android 源码、资源和测试 | `development/android/STRUCTURE.md`、`development/android/README.md` |
| 查本地通信接口 | `development/android/PROTOCOL.md` |
| 构建和验证 | `development/android/BUILDING.md`、`development/android/ci/`、`config/.buildkite/` |
| 查独立 APK 分析工具 | `tools/android-analysis/androguard-mcp-bridge/` |
| 查 Node 外部客户端 | `tools/client-integrations/faar-local-client.mjs` |
| 查研究/实验 | `experiments/` |
| 查审计和修复 | `fixes/` |
| 查 APK 和构建追溯 | `insurance/`、`release/` |
| 查配置入口 | `.github/`、`.gitignore`、`config/`、Android Gradle 文件 |

### index

- `index/QUICK-FIND.md` — 按项目、架构、版本归档、构建验证、修复记录等任务分类的快速查找入口。

### index/history/work-logs

- `index/history/work-logs/WORK-LOG-2026.md` — 2026 年较早工作日志原文归档；根目录 `WORK-LOG.md` 仅保留最近 20 条。

- `index/WORKING-GUIDE.md` — 无历史上下文时的完整工作指南：解释系统工作方式、目录职责、代码入口、任务导航、构建验证、安全边界和重新进入工作流程。

- `index/FILE-CATALOG.md` — 当前完整逐文件用途目录。

## 活动文件与关键归档目录

> 本节列出当前活动文件和关键归档文件。不可变历史源码快照按版本目录汇总，精确内部文件清单以 Git tree 为准；版本级来源、tree SHA 与文件数见 [源码快照导航](../release/source-code/README.md)。


### 仓库根目录

- `README.md` — GitHub 仓库首页入口；说明项目定位、核心架构、目录导航和验证命令，并指向完整工作指南。

### .github

- `.github/dependabot.yml` — GitHub Dependabot 实际生效配置，管理依赖更新。
- `.github/workflows/archive-0.0.11.yml` — 已停用的历史归档 workflow；0.0.11 APK 已在保险目录，原流程引用的恢复脚本不存在。
- `.github/workflows/archive-recovery.yml` — 已停用的旧 0.2.9/0.2.10 恢复 workflow；对应 APK 已归档。
- `.github/workflows/android-0.0.22-validation.yml` — 0.0.22 历史内部测试版验证与归档 workflow，非当前活动入口。
- `.github/workflows/android-0.0.23-validation.yml` — 当前活动的 0.0.23 桥接/JVM/Lint/Instrumentation APK 编译/Debug APK 构建、签名验证与归档 workflow。
- `.github/workflows/android-0.2.0-validation.yml` — 0.2.0 内部正式验证版 Debug APK 构建、身份核验与归档。
- `.github/workflows/android-public-release.yml` — 仅由 `v[1-9]*` 公开版本标签触发的正式 JKS 签名 Release APK 构建；不自动公开发布或改写版本归档。
- `.github/scripts/archive-0.0.22.py` — 0.0.22 历史 APK、SHA-256、精确源码快照、manifest 和版本记录归档/授权替换脚本。
- `.github/scripts/archive-0.0.23.py` — 0.0.23 APK、SHA-256、精确源码快照、manifest 和版本记录归档脚本。

### 仓库根目录

- `.gitignore` — Git 根目录实际生效的忽略规则。

### config

- `config/README.md` — 仓库级配置分类与维护导航。

### insurance/archive-recovery

- `insurance/archive-recovery/README.md` — 历史 APK 恢复工具状态、0.0.12 已完成归档的证据、脚本禁用边界与后续单版本恢复规则。
- `insurance/archive-recovery/run-buildkite-recovery.sh` — 历史批量恢复脚本；明确禁止执行，不得用于任何归档任务。
- `insurance/archive-recovery/recover-0.2.9-0.2.10.sh` — 已归档版本的旧恢复脚本，保留作历史追溯，不再执行。

### config/.buildkite

- `config/.buildkite/Dockerfile.android` — Buildkite Android 构建容器环境定义。
- `config/.buildkite/pipeline.yml` — Buildkite 测试、Lint、APK 构建与产物步骤。

### development/android

- `development/android/BUILDING.md` — Android 工程构建环境、命令和验证说明。
- `development/android/PROTOCOL.md` — Android App 与外部客户端之间的本地通信协议。
- `development/android/README.md` — Android 完整工程说明、功能入口和开发文档导航。
- `development/android/STRUCTURE.md` — Android 工程源码、资源、测试、Gradle 和 CI 的结构说明。
- `development/android/UI_ASSET_SOURCING.md` — 界面素材来源、许可与资源使用说明。
- `development/android/build.gradle.kts` — Android 工程级 Gradle 插件配置。
- `development/android/gradle.properties` — Gradle 构建参数。
- `development/android/gradlew` — Gradle Wrapper Unix 启动脚本。
- `development/android/settings.gradle.kts` — Gradle 工程名称、模块包含和插件仓库设置。

### development/android/app

- `development/android/app/build.gradle.kts` — Android app 模块 SDK、依赖、构建类型和测试配置。

### development/android/app/src/androidTest/java/dev/feiyu/faar

- `development/android/app/src/androidTest/java/dev/feiyu/faar/AiChatUiSmokeTest.kt` — Android instrumentation 测试：AiChatUiSmoke；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/AiToolRuntimePolicyTest.kt` — Android instrumentation 测试：AiToolRuntimePolicy；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/BleSessionControllerTest.kt` — Android instrumentation 测试：BleSessionController；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/BridgeServerLifecycleTest.kt` — Android instrumentation 测试：BridgeServerLifecycle；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/ChatHistoryStoreTest.kt` — Android instrumentation 测试：ChatHistoryStore；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationEvidenceTest.kt` — Android instrumentation 测试：CollaborationEvidence；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationSessionStoreTest.kt` — Android instrumentation 测试：CollaborationSessionStore；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/FileIntakeBatchPolicyTest.kt` — Android instrumentation 测试：FileIntakeBatchPolicy；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/PairingStoreTest.kt` — Android instrumentation 测试：PairingStore；验证设备/系统集成路径。

### development/android/app/src/main

- `development/android/app/src/main/AndroidManifest.xml` — 应用组件、权限、服务和系统集成声明。

### development/android/app/src/main/java/dev/feiyu/faar

- `development/android/app/src/main/java/dev/feiyu/faar/AiChatActivity.kt` — AI 聊天界面、对话流程及模型工具调用入口；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiAssistantPrompt.kt` — 默认自然对话、任务执行与本机授权边界的统一提示词模板；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiProviderCatalog.kt` — AI 服务商、显示名称、协议元数据与配置就绪状态的统一目录；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiImagePayloadBuilder.kt` — 图片输入载荷构造；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiProviderHttpClient.kt` — AI Provider HTTP 请求传输；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiProviderPolicy.kt` — Provider endpoint 与连接安全策略；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiProviderStore.kt` — Provider 配置与凭据持久化；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiRequestFailureClassifier.kt` — AI 请求失败分类；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiRuntimeContext.kt` — AI 运行时上下文与可见能力元数据；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt` — 模型可调用的受控 Android 工具运行时；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiVisionCapabilityPolicy.kt` — 分离视觉工具申请权与模型能力提示；模型名称不作为工具开放门槛。
- `development/android/app/src/main/java/dev/feiyu/faar/AiToolVisualPayload.kt` — 将临时视觉工具图像从文本工具结果中剥离，避免 Base64 混入聊天记录。
- `development/android/app/src/main/java/dev/feiyu/faar/AiWebSearch.kt` — Provider-neutral 联网搜索、网页正文读取和公网 URL 安全策略；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiToolSchemas.kt` — AI 工具参数 Schema；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CoordinateConverter.kt` — 归一化坐标到当前屏幕像素的安全换算；适配自 MobileAgent-Android MIT 代码。
- `development/android/app/src/main/java/dev/feiyu/faar/SemanticActionPolicy.kt` — 无障碍控件目标消歧、滚动区域选择、截图点位命中与相对手势路径规划。
- `development/android/app/src/main/java/dev/feiyu/faar/ScreenVisualSnapshot.kt` — MediaProjection 最新帧截图、本机密码/输入框遮盖、图像压缩与隐私失败关闭。
- `development/android/app/src/main/java/dev/feiyu/faar/AndroidDeviceAdapter.kt` — Android 设备状态适配；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AndroidInteractionAdapter.kt` — Android 交互能力适配；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/ApkStaticAnalyzer.kt` — APK 静态分析能力；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AuditLog.kt` — 本地审计记录；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/BleExplorerActivity.kt` — 原生蓝牙探索界面；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/BleProtocolAnalyzer.kt` — 蓝牙协议/观察数据分析；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/BleSessionController.kt` — BLE 会话生命周期控制；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzer.kt` — 蓝牙捕获证据分析；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/BluetoothCapabilityAdapter.kt` — 蓝牙原生能力适配；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/BridgeServer.kt` — 本地配对客户端通信桥服务端；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CapabilityHub.kt` — 原生能力注册与调度中心；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CapabilityPlanEngine.kt` — 有依赖关系的能力计划执行引擎；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CapabilityTaskEngine.kt` — 有界任务执行、超时和取消控制；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/ChatHistoryStore.kt` — 聊天历史本地存储；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CollaborationActivity.kt` — 多 AI 协作工作区界面；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CollaborationEvidence.kt` — 协作过程证据模型；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CollaborationSessionStore.kt` — 协作会话存储；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/ExtensionTrustPolicy.kt` — 扩展包完整性、签名和权限信任策略；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarAccessibilityService.kt` — Android 无障碍服务与 UI 树读取/交互；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt` — 应用外观主题配置；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarApplication.kt` — Application 级初始化；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt` — 原生能力与授权控制中心；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarHomeActivity.kt` — 应用首页与工作区入口；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarLegalActivity.kt` — 首次启动法律声明与同意界面；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FileIntakeReader.kt` — 用户文件导入和受控读取；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FrameSnapshotBridge.kt` — 屏幕视频帧/快照桥接；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/GeminiApi.kt` — Gemini 原生 API 请求适配；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/GestureRequestPolicy.kt` — 点击/滑动请求安全策略；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt` — 主界面/应用入口 Activity；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/McpConnectorStore.kt` — MCP 连接器配置存储；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/McpHttpClient.kt` — MCP HTTP 客户端；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityBus.kt` — Android 原生能力总线；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityRuntime.kt` — 原生能力运行时装配；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/PairedAutomationPolicy.kt` — 配对客户端自动化授权策略；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/PairingStore.kt` — 配对凭据与授权状态存储；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt` — MediaProjection 屏幕采集服务；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/ProviderModelCatalog.kt` — Provider 模型目录与发现；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/VoiceOutputAdapter.kt` — 本地语音输出能力适配；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/VoiceOutputEngine.kt` — Android TextToSpeech 输出引擎；所属主应用源码模块。

### development/android/app/src/main/res/drawable

- `development/android/app/src/main/res/drawable/faar_hero_art.xml` — Android 应用资源：faar_hero_art.xml；供界面、图标、主题或系统配置引用。
- `development/android/app/src/main/res/drawable/faar_icon_foreground.xml` — Android 应用资源：faar_icon_foreground.xml；供界面、图标、主题或系统配置引用。
- `development/android/app/src/main/res/drawable/faar_icon_monochrome.xml` — Android 应用资源：faar_icon_monochrome.xml；供界面、图标、主题或系统配置引用。

### development/android/app/src/main/res/mipmap-anydpi-v26

- `development/android/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` — Android 应用资源：ic_launcher.xml；供界面、图标、主题或系统配置引用。

### development/android/app/src/main/res/values

- `development/android/app/src/main/res/values/colors.xml` — Android 应用资源：colors.xml；供界面、图标、主题或系统配置引用。
- `development/android/app/src/main/res/values/strings.xml` — Android 应用资源：strings.xml；供界面、图标、主题或系统配置引用。
- `development/android/app/src/main/res/values/styles.xml` — Android 应用资源：styles.xml；供界面、图标、主题或系统配置引用。

### development/android/app/src/main/res/xml

- `development/android/app/src/main/res/xml/data_extraction_rules.xml` — Android 应用资源：data_extraction_rules.xml；供界面、图标、主题或系统配置引用。
- `development/android/app/src/main/res/xml/faar_accessibility_service.xml` — Android 应用资源：faar_accessibility_service.xml；供界面、图标、主题或系统配置引用。
- `development/android/app/src/main/res/xml/network_security_config.xml` — Android 应用资源：network_security_config.xml；供界面、图标、主题或系统配置引用。

### development/android/app/src/test/java/dev/feiyu/faar

- development/android/app/src/test/java/dev/feiyu/faar/AiWebSearchTest.kt — 联网搜索结果解析、网页正文清理与 HTTPS URL 策略单元测试。

- `development/android/app/src/test/java/dev/feiyu/faar/AiImagePayloadBuilderTest.kt` — JVM 单元测试：AiImagePayloadBuilder；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiVisionCapabilityPolicyTest.kt` — JVM 单元测试：视觉模型白名单与文本模型隔离。
- `development/android/app/src/test/java/dev/feiyu/faar/AiToolVisualPayloadTest.kt` — JVM 单元测试：临时图像载荷提取、Base64 剥离和大小/类型边界。
- `development/android/app/src/test/java/dev/feiyu/faar/AiAssistantPromptTest.kt` — 默认对话模板、权限边界、联网搜索状态与工具预算回归测试。
- `development/android/app/src/test/java/dev/feiyu/faar/AiProviderHttpClientTest.kt` — JVM 单元测试：AiProviderHttpClient；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiProviderPolicyTest.kt` — JVM 单元测试：AiProviderPolicy；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiRequestFailureClassifierTest.kt` — JVM 单元测试：AiRequestFailureClassifier；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiToolSchemasTest.kt` — JVM 单元测试：AiToolSchemas；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/CoordinateConverterTest.kt` — JVM 单元测试：归一化坐标转换与屏幕边界校验。
- `development/android/app/src/test/java/dev/feiyu/faar/SemanticActionPolicyTest.kt` — JVM 单元测试：语义目标匹配、歧义拒绝与滚动路径规划。
- `development/android/app/src/test/java/dev/feiyu/faar/AiProviderCatalogTest.kt` — JVM 单元测试：AiProviderCatalog；验证服务商 ID、名称目录一致性。
- `development/android/app/src/test/java/dev/feiyu/faar/ApkStaticAnalyzerTest.kt` — JVM 单元测试：ApkStaticAnalyzer；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AuditLogTest.kt` — JVM 单元测试：AuditLog；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/BleProtocolAnalyzerTest.kt` — JVM 单元测试：BleProtocolAnalyzer；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzerTest.kt` — JVM 单元测试：BlueSharkEvidenceAnalyzer；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/CapabilityPlanEngineTest.kt` — JVM 单元测试：CapabilityPlanEngine；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/CapabilityTaskEngineTest.kt` — JVM 单元测试：CapabilityTaskEngine；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/ExtensionTrustPolicyTest.kt` — JVM 单元测试：ExtensionTrustPolicy；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/FaarAppearanceStyleTest.kt` — JVM 单元测试：FaarAppearanceStyle；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/GeminiApiTest.kt` — JVM 单元测试：GeminiApi；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/GestureRequestPolicyTest.kt` — JVM 单元测试：GestureRequestPolicy；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/McpHttpClientTest.kt` — JVM 单元测试：McpHttpClient；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/NativeCapabilityBusTest.kt` — JVM 单元测试：NativeCapabilityBus；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/PairedAutomationPolicyTest.kt` — JVM 单元测试：PairedAutomationPolicy；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/ProviderModelCatalogTest.kt` — JVM 单元测试：ProviderModelCatalog；验证对应逻辑与策略。

### development/android/ci

- `development/android/ci/run-emulator-smoke.sh` — 模拟器烟雾验证脚本。
- `development/android/ci/run-local-validation.sh` — 本地 Android 工程验证入口脚本。

### development/android/gradle/wrapper

- `development/android/gradle/wrapper/gradle-wrapper.properties` — Gradle Wrapper 发行版与校验配置。

### experiments

- `experiments/NATIVE_CAPABILITY_BUS.md` — 原生能力总线的研究设计和边界说明。
- `experiments/README.md` — 研究与实验资料导航。
- `experiments/RESEARCH_TOOL_DIFFERENTIATORS.md` — 研究工具能力差异与定位分析。

### fixes
- `fixes/0.2.3-0.2.6_VERSION_ARCHIVE.md` — 从 GitHub Releases API 恢复 0.2.3–0.2.6 的 APK 下载、Build、来源分支/commit、大小与 SHA-256，并记录此前索引漏项的原因和完整检索规则。
- `fixes/0.0.12_TEST_RECORD.md` — Android-AI-Access 0.0.12 用户实机测试反馈：板块重复嵌套、渐变质感不足、背景越过圆角边框。
- `fixes/0.0.13_TEST_RECORD.md` — Android-AI-Access 0.0.13 用户实测反馈：界面风格有问题、背景超出圆角边框。
- `fixes/0.0.14_TEST_RECORD.md` — Android-AI-Access 0.0.14 运行总开关、主题材质交互与圆角背景修复目标及验证状态。

- `fixes/ENGINEERING_AUDIT_2026-12-17.md` — 2026-12-17 工程审计记录。
- `fixes/ENGINEERING_AUDIT_2026-12-18.md` — 2026-12-18 工程审计记录。
- `fixes/MEDIA_PROJECTION_AND_PROVIDER_CATALOG_2026-12-23.md` — MediaProjection Run #24–#27 故障经过、假阳性根因、屏幕采集修复和 AI 服务目录整理记录。
- `fixes/RELIABILITY_AND_REFRESH.md` — 可靠性、状态刷新和生命周期问题分析。

### index

- `index/AGENTS.md` — AI 工作入口、仓库分类和不可破坏性规则。
- `index/ANDROID_AI_ACCESS_SYSTEM_MAP.md` — 当前 UI 页面、能力域、权限和外部集成边界图。
- `index/IMPLEMENTATION_STATUS.md` — 功能实现、部分实现、限制和验证状态记录；状态需结合当前代码复核。
- `index/PRODUCT_VISION.md` — 产品定位、目标用户、设计原则和规划。
- `index/README.md` — 当前索引总入口。

### index/history/docs

- `index/history/docs/CONFIGURATION-INDEX.md` — 历史配置索引；用于配置入口追溯，路径须以当前统一工作分支为准。
- `index/history/docs/REPOSITORY-ORGANIZATION.md` — 目录分类、分支治理和配置管理规则记录。

### index/history/index/navigation


### index/history/index/overview


### index/history/index/standards


### insurance

- `insurance/Android-AI-Access-0.2.1-test.apk` — 软件版本 0.2.1 的唯一 APK 归档（候选包，二进制版本身份待核验）。
- `insurance/Android-AI-Access-0.2.1-test.sha256` — 软件版本 0.2.1 的 SHA-256 校验文件。
- `insurance/Android-AI-Access-0.2.2-test.apk` — 软件版本 0.2.2 的唯一 APK 归档。
- `insurance/Android-AI-Access-0.2.2-test.sha256` — 软件版本 0.2.2 的 SHA-256 校验文件。
- `insurance/Android-AI-Access-0.2.3-test.apk` — 软件版本 0.2.3 的唯一 APK 归档。
- `insurance/Android-AI-Access-0.2.3-test.sha256` — 软件版本 0.2.3 的 SHA-256 校验文件。
- `insurance/Android-AI-Access-0.2.4-test.apk` — 软件版本 0.2.4 的唯一 APK 归档。
- `insurance/Android-AI-Access-0.2.4-test.sha256` — 软件版本 0.2.4 的 SHA-256 校验文件。
- `insurance/Android-AI-Access-0.2.5-test.apk` — 软件版本 0.2.5 的唯一 APK 归档。
- `insurance/Android-AI-Access-0.2.5-test.sha256` — 软件版本 0.2.5 的 SHA-256 校验文件。
- `insurance/Android-AI-Access-0.2.6-test.apk` — 软件版本 0.2.6 的唯一 APK 归档。
- `insurance/Android-AI-Access-0.2.6-test.sha256` — 软件版本 0.2.6 的 SHA-256 校验文件。
- `insurance/Android-AI-Access-0.2.7-test.apk` — 软件版本 0.2.7 的唯一 APK 归档。
- `insurance/Android-AI-Access-0.2.7-test.sha256` — 软件版本 0.2.7 的 SHA-256 校验文件。
- `insurance/Android-AI-Access-0.2.8-test.apk` — 软件版本 0.2.8 的唯一 APK 归档。
- `insurance/Android-AI-Access-0.2.8-test.sha256` — 软件版本 0.2.8 的 SHA-256 校验文件。
- `insurance/Android-AI-Access-0.2.9-test.apk` — 软件版本 0.2.9 的唯一 APK 归档。
- `insurance/Android-AI-Access-0.2.9-test.sha256` — 软件版本 0.2.9 的 SHA-256 校验文件。
- `insurance/Android-AI-Access-0.2.10-test.apk` — 软件版本 0.2.10 的唯一 APK 归档。
- `insurance/Android-AI-Access-0.2.10-test.sha256` — 软件版本 0.2.10 的 SHA-256 校验文件。


- `insurance/Android-AI-Access-0.2.9-test.apk` — 0.2.9 历史测试 APK 唯一归档文件（Buildkite #679 恢复，SHA-256 已校验）。
- `insurance/Android-AI-Access-0.2.9-test.sha256` — 0.2.9 APK SHA-256 校验值。
- `insurance/Android-AI-Access-0.2.10-test.apk` — 0.2.10 历史测试 APK 唯一归档文件（Buildkite #790 恢复；保留历史实测问题，不作为修复成功包交付）。
- `insurance/Android-AI-Access-0.2.10-test.sha256` — 0.2.10 APK SHA-256 校验值。
- `insurance/THIRD_PARTY_NOTICES.md` — 第三方组件、许可证和声明汇总。

### fixes

- `fixes/README.md` — 缺陷调查、修复说明和版本实测专题索引。

### insurance

- `insurance/README.md` — APK 保险归档规则、文件命名和 SHA-256 校验入口。

### release

- `release/INDEX.md` — 当前软件版本、APK 归档与实测结论总表。
- `release/VERSIONING.md` — 内部测试/正式验证编号与外部 `vX.Y.Z` 发行编号的唯一规范。
- `release/README.md` — Release 目录用途和记录约定。
- `release/TRACEABILITY.md` — 软件版本身份、内外版本映射、Artifact 和来源追溯说明。
- `release/manifest.json` — 发行/构建产物机器可读清单。
- `release/source-code/public-release/1.0.0/README.md` — v1.0.0 正式发行源码快照入口、来源与 APK 对应关系。
- `release/source-code/public-release/1.0.0/BUILD-INFO.txt` — v1.0.0 APK 身份、构建来源、SHA-256 与源码 tree 信息。
- `release/source-code/public-release/1.0.0/SIGNATURE-VERIFICATION.txt` — v1.0.0 APK 签名验证报告。



### tools

- `tools/README.md` — 独立开发、分析和客户端集成工具索引。

### tools/android-analysis/androguard-mcp-bridge

- `tools/android-analysis/androguard-mcp-bridge/LICENSE` — APK 分析 MCP 工具许可证。
- `tools/android-analysis/androguard-mcp-bridge/README.md` — APK/DEX 静态分析 MCP 服务使用说明。
- `tools/android-analysis/androguard-mcp-bridge/requirements.txt` — Python APK 分析 MCP 服务依赖。
- `tools/android-analysis/androguard-mcp-bridge/server.py` — APK/DEX 静态分析 MCP 服务实现。
- `tools/android-analysis/androguard-mcp-bridge/test_server.py` — APK/DEX 静态分析 MCP 服务测试。

### tools/client-integrations

- `tools/client-integrations/faar-local-client.mjs` — Node.js 外部客户端，连接 FAAR loopback 视频帧和命令桥。

### 仓库根目录（AI 统一入口）

- `AI-START-HERE.md` — AI 与新开发者的唯一首要入口；集中说明项目定位、仓库目录、统一工作规则、安全边界、任务导航、验证流程和信息可信顺序。

### 仓库根目录（持续维护记录）

- `WORK-LOG.md` — 追加式工作日志；记录每次仓库工作的目标、改动路径、验证结果、待办风险和提交号，供后续 AI 无上下文接手。


### release/source-code（不可变源码快照）

以下文件均属于历史归档，不是当前开发目录；0.2.1 Android 工程快照共 100 个文件，另含归档说明文件。

- `release/source-code/README.md` — 源码快照归档导航。
- `release/source-code/test-version/0.2.1/README.md` — 0.2.1 不可变源码快照的归档说明。
- `release/source-code/test-version/0.2.1/development/android/BUILDING.md` — 0.2.1 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/test-version/0.2.1/development/android/PROTOCOL.md` — 0.2.1 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/test-version/0.2.1/development/android/README.md` — 0.2.1 不可变源码快照的归档说明。
- `release/source-code/test-version/0.2.1/development/android/STRUCTURE.md` — 0.2.1 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/test-version/0.2.1/development/android/UI_ASSET_SOURCING.md` — 0.2.1 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/test-version/0.2.1/development/android/app/build.gradle.kts` — 0.2.1 不可变快照中的 Gradle 构建配置。
- `release/source-code/test-version/0.2.1/development/android/app/src/androidTest/java/dev/feiyu/faar/AiChatUiSmokeTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/androidTest/java/dev/feiyu/faar/AiToolRuntimePolicyTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/androidTest/java/dev/feiyu/faar/BleSessionControllerTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/androidTest/java/dev/feiyu/faar/BridgeServerLifecycleTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/androidTest/java/dev/feiyu/faar/ChatHistoryStoreTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationEvidenceTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationSessionStoreTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/androidTest/java/dev/feiyu/faar/FileIntakeBatchPolicyTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/androidTest/java/dev/feiyu/faar/PairingStoreTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/AndroidManifest.xml` — 0.2.1 不可变快照中的 Android Manifest。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AiChatActivity.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AiImagePayloadBuilder.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AiProviderHttpClient.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AiProviderPolicy.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AiProviderStore.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AiRequestFailureClassifier.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AiRuntimeContext.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AiToolSchemas.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AndroidDeviceAdapter.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AndroidInteractionAdapter.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/ApkStaticAnalyzer.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/AuditLog.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/BleExplorerActivity.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/BleProtocolAnalyzer.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/BleSessionController.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzer.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/BluetoothCapabilityAdapter.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/BridgeServer.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/CapabilityHub.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/CapabilityPlanEngine.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/CapabilityTaskEngine.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/ChatHistoryStore.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/CollaborationActivity.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/CollaborationEvidence.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/CollaborationSessionStore.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/ExtensionTrustPolicy.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/FaarAccessibilityService.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/FaarApplication.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/FaarHomeActivity.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/FaarLegalActivity.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/FileIntakeReader.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/FrameSnapshotBridge.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/GeminiApi.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/GestureRequestPolicy.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/McpConnectorStore.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/McpHttpClient.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityBus.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityRuntime.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/PairedAutomationPolicy.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/PairingStore.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/ProviderModelCatalog.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/VoiceOutputAdapter.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/java/dev/feiyu/faar/VoiceOutputEngine.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/drawable/faar_hero_art.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/drawable/faar_icon_foreground.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/drawable/faar_icon_monochrome.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/values/colors.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/values/strings.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/values/styles.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/xml/data_extraction_rules.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/xml/faar_accessibility_service.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/main/res/xml/network_security_config.xml` — 0.2.1 不可变快照中的 Android 资源文件。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/AiImagePayloadBuilderTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/AiProviderHttpClientTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/AiProviderPolicyTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/AiRequestFailureClassifierTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/AiToolSchemasTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/ApkStaticAnalyzerTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/AuditLogTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/BleProtocolAnalyzerTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzerTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/CapabilityPlanEngineTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/CapabilityTaskEngineTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/ExtensionTrustPolicyTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/FaarAppearanceStyleTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/GeminiApiTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/GestureRequestPolicyTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/McpHttpClientTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/NativeCapabilityBusTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/PairedAutomationPolicyTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/app/src/test/java/dev/feiyu/faar/ProviderModelCatalogTest.kt` — 0.2.1 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/test-version/0.2.1/development/android/build.gradle.kts` — 0.2.1 不可变快照中的 Gradle 构建配置。
- `release/source-code/test-version/0.2.1/development/android/ci/run-emulator-smoke.sh` — 0.2.1 不可变快照中的构建/验证脚本。
- `release/source-code/test-version/0.2.1/development/android/ci/run-local-validation.sh` — 0.2.1 不可变快照中的构建/验证脚本。
- `release/source-code/test-version/0.2.1/development/android/gradle.properties` — 0.2.1 不可变快照中的 Gradle 配置。
- `release/source-code/test-version/0.2.1/development/android/gradle/wrapper/gradle-wrapper.properties` — 0.2.1 不可变快照中的 Gradle 配置。
- `release/source-code/test-version/0.2.1/development/android/gradlew` — 0.2.1 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/test-version/0.2.1/development/android/settings.gradle.kts` — 0.2.1 不可变快照中的 Gradle 构建配置。

### 仓库根目录资源

- `wechat-pay.png` — 根 README 使用的自愿支持收款二维码图片资源。


### 2026-12-23 版本归档补档

- `fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md` — 0.2.7、0.2.8 的版本实机反馈、唯一归档包、SHA-256 与 0.2.3 历史归档线索。
- `release/source-code/test-version/0.2.7/README.md` — 0.2.7 0.2.7 的不可变 Android 源码树说明。
- `release/source-code/test-version/0.2.7/development/android/` — 0.2.7 的精确 Android Git tree 快照。
- `release/source-code/test-version/0.2.8/README.md` — 0.2.8 0.2.8 的不可变 Android 源码树说明；与 #639 共用相同 Android tree。
- `release/source-code/test-version/0.2.8/development/android/` — 0.2.8 的精确 Android Git tree 快照。


### 2026-12-23｜0.2.9 测试追踪

- `fixes/0.2.9_TEST_RECORD.md` — 0.2.9 的用户实测、CI、仓库内 APK 与精确源码快照。
- `fixes/0.2.10_TEST_RECORD.md` — 0.2.10 用户实测、CI、仓库内 APK 与精确源码快照。




### 0.2.2 软件版本归档



### 2026-12-24｜APK 错发事故与交付门禁

- `fixes/2026-12-24_APK-WRONG-VERSION-INCIDENT.md` — 记录 0.2.2 历史 APK 被误当成新版 UI 修复包交付的原因、证据及版本/分支/commit/Manifest/Artifact 一致性检查。


## 版本归档清理（2026-12-24）

- 用户决定移除 0.2.11、0.2.12 版本归档；对应测试/候选记录文件与归档导航条目已删除。远端源码分支和 Buildkite 历史运行未删除。

### 历史版本仓库内源码快照（2026-12-24）

- `release/source-code/test-version/0.2.1/` — 0.2.1 精确 Android 源码快照（100 个文件）。
- `release/source-code/test-version/0.2.2/` 至 `0.2.6/` — 0.2.2–0.2.6 精确 Android 源码快照，分别对应来源 commit；每个目录包含 README、完整 `development/android/` Git tree。
- `release/source-code/test-version/0.2.7/`、`0.2.8/` — 已有精确 Android 源码快照。
- `release/source-code/test-version/0.2.9/`、`0.2.10/` — 新增精确 Android 源码快照。
- `insurance/archive-recovery/README.md` — 历史 APK 恢复工具说明；0.0.11、0.0.12、0.2.1–0.2.10 的唯一 APK 均已归档；旧批量恢复脚本禁止执行。


### release/source-code/test-version/0.0.11

- `release/source-code/test-version/0.0.11/README.md` — 0.0.11 内部测试版本源码快照说明，记录精确来源分支、commit 与 Android tree SHA。
- `release/source-code/test-version/0.0.11/development/android/` — 完整 Android Gradle 工程源码快照（133 项路径），对应 UI 恢复分支 CI #1363。

### 0.0.11–0.0.13 归档追溯

- `insurance/Android-AI-Access-0.0.11-test.apk`、`insurance/Android-AI-Access-0.0.11-test.sha256` — Buildkite #1363 的唯一 APK 与 SHA-256 sidecar，均已进入 main；APK 67,561,064 bytes。源码快照位于 `release/source-code/test-version/0.0.11/`。
- `release/source-code/test-version/0.0.12/README.md` 与 `development/android/` — Buildkite #1497 精确来源源码快照，108 个文件，tree SHA `d5af494cf0243d365d987b56f6df0805a46685f7`。
- `release/source-code/test-version/0.0.13/README.md` 与 `development/android/` — Buildkite #1660 精确来源源码快照，108 个文件，tree SHA `212d819daea81553dc91fa190ab116542966378d`。
- `insurance/Android-AI-Access-0.0.12-test.apk` — 0.0.12 唯一 APK；来源为 Buildkite #1497 精确 Artifact，已由 #1595 恢复入库；文件 67,708,544 bytes，SHA-256 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`。
- `insurance/Android-AI-Access-0.0.11-test.sha256` — 0.0.11 唯一 APK 的 SHA-256 sidecar。
- `insurance/Android-AI-Access-0.0.12-test.sha256` — 0.0.12 唯一 APK 的 SHA-256 sidecar；与来源 SHA256SUMS 一致。
- `insurance/Android-AI-Access-0.0.13-test.apk`、`insurance/Android-AI-Access-0.0.13-test.sha256` — 0.0.13 唯一测试 APK 与 SHA-256 sidecar；APK versionName=0.0.13、versionCode=8 已独立核验。
- `insurance/Android-AI-Access-0.2.1-test.git-blob-sha1` — 历史 0.2.1 APK 的 Git blob SHA-1 辅助身份记录；不替代 SHA-256 sidecar。
- `insurance/archive-recovery/run-buildkite-recovery.sh` — 历史批量恢复脚本，明确禁止执行；0.0.12 已恢复完成，不得重复运行。
- `insurance/Android-AI-Access-0.0.13-test.apk` — 0.0.13 唯一测试 APK 归档。
- `insurance/Android-AI-Access-0.0.13-test.sha256` — 对应 APK SHA-256 sidecar。
- `release/source-code/test-version/0.0.13/` — 来源 commit `$COMMIT` 的完整 Android 源码快照（tree `$TREE`，108 文件）。


### 2026-12-26｜0.0.14 UI 修复开发

- `fixes/0.0.14_TEST_RECORD.md` — 0.0.14 的主题、运行总开关、圆角裁切目标与独立验证状态。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt` — 八套主题的画布、表面、渐变材质、文字对比度、圆角裁切，以及八种差异化触控动画/涟漪策略。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarHomeActivity.kt` — 首页横向运行总开关、异步服务启停保护及页面级圆角轮廓裁切。
- `development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt`、`FaarControlCenterActivity.kt`、`FaarLegalActivity.kt` — AI 主界面/聊天、原生能力控制中心与协议页面接入共享圆角裁切。
- `development/android/app/src/test/java/dev/feiyu/faar/FaarAppearanceStyleTest.kt` — 八套主题、明暗模式、文字对比、圆角 Outline 与差异化交互回归测试。

### 0.0.16 归档

- insurance/Android-AI-Access-0.0.16-test.apk 与 insurance/Android-AI-Access-0.0.16-test.sha256 — 唯一测试 APK 与 SHA-256 sidecar。
- release/source-code/test-version/0.0.16/ — 本次构建对应的完整 Android 源码快照。
- fixes/0.0.16_TEST_RECORD.md 与 fixes/0.0.16_DEVELOPMENT_RECORD.md — 测试和开发记录；测试记录已归档 Redmi K80 实机的板块错误、特定情况下 UI 消失及屏幕识别不可用反馈，实机验收未通过。


## 本轮归档文件导航（2026-12-29）

- APK 与校验文件：`insurance/`，包括 0.0.11–0.0.16 和历史 0.2.1–0.2.10。
- 版本总表与机器清单：`release/INDEX.md`、`release/manifest.json`。
- 精确源码快照：`release/source-code/README.md`，逐版本目录位于 `release/source-code/test-version/`。
- 版本修复、开发和实测证据：`fixes/README.md`。
- 归档规则与导航：`index/archives/`、`index/standards/`。
- 历史恢复脚本资料：`insurance/archive-recovery/`，仅作追溯，不作为常规恢复入口。


### 历史说明文件（已标记为旧版）

- `index/history/docs/CONFIGURATION-INDEX-2026-12-26-legacy.md` — 2026-12-26 旧版配置入口索引；保留当时的配置路径和结构记录，不作为当前配置入口。
- `index/history/docs/REPOSITORY-ORGANIZATION-2026-12-26-legacy.md` — 2026-12-26 旧版仓库组织规则快照；仅用于历史追溯，现行归档位置以本文件及 `index/archives/` 现行指南为准。


### 0.0.17 开发与归档

- development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt — 大厅 AI 直聊、原生关闭提示、反馈返回恢复与屏幕识别内页。
- development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt、FrameSnapshotBridge.kt — AVC 编解码兼容与 JPEG 本机识别降级。
- development/android/ci/run-emulator-diagnostics.sh — UI、分享返回、MediaProjection、JPEG 首帧和中文 OCR 多设备诊断。
- .github/workflows/android-0.0.17-validation.yml 与 .github/scripts/archive-0.0.17.sh — 0.0.17 单次构建、多机型模拟器验证及归档流程。
- fixes/0.0.17_TEST_RECORD.md、fixes/0.0.17_DEVELOPMENT_RECORD.md — 本版本测试与开发记录。


### 0.0.17 归档

- insurance/Android-AI-Access-0.0.17-test.apk 与 insurance/Android-AI-Access-0.0.17-test.sha256 — 唯一测试 APK 与 SHA-256 sidecar。
- release/source-code/test-version/0.0.17/ — 本次构建对应的精确 Android 源码快照。
- fixes/0.0.17_TEST_RECORD.md 与 fixes/0.0.17_DEVELOPMENT_RECORD.md — 测试和开发记录。


### 0.0.17 全面设备诊断中心

- `development/android/app/src/main/java/dev/feiyu/faar/DeviceDiagnosticsActivity.kt` — 诊断日志、操作审计汇总、设备状态、实时检查界面、搜索筛选、复制和 ZIP 导出。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarApplication.kt` — 应用启动、崩溃与 Activity 生命周期记录。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt` — 设置入口及控制中心页面记录。


### 0.0.18 构建、归档与回归测试

- `development/android/app/build.gradle.kts` — 内部测试版本配置 0.0.18 / versionCode 13。
- `development/android/app/src/main/java/dev/feiyu/faar/DeviceDiagnosticsActivity.kt` — 全面运行状态与设备环境/权限概览、日志长按选区保护、刷新暂停/恢复及手动刷新。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt` — 屏幕会话入口可达性、暂停/运行时完整可配置项清单（含 AI 高权限模式、配对 Agent 授权）、大厅运行状态布局、总开关状态色及反馈取消返回恢复。
- `development/android/app/src/test/java/dev/feiyu/faar/MainActivityNavigationUiTest.kt` — 原生配置项、屏幕会话入口、反馈取消与八种主题下总开关状态色回归测试。
- `development/android/app/src/test/java/dev/feiyu/faar/DeviceDiagnosticsUiTest.kt` — 总体运行诊断内容与日志选区刷新保护回归测试。
- `development/android/ci/run-emulator-diagnostics.sh` — 增加反馈取消/重新打开、总开关关闭后的原生配置项与屏幕会话入口检查。
- `fixes/0.0.18_DEVELOPMENT_RECORD.md`、`fixes/0.0.18_TEST_RECORD.md` — 本版开发范围与待执行验收清单。
- `.github/workflows/android-0.0.17-validation.yml` — 历史 0.0.17 验证流程改为仅手动触发，避免 0.0.18 源码更新误触发 0.0.17 版本校验。
- insurance/Android-AI-Access-0.0.18-test.apk 与 insurance/Android-AI-Access-0.0.18-test.sha256 — 唯一测试 APK 与 SHA-256 sidecar（67790588 bytes）。
- release/source-code/test-version/0.0.18/ — 来源 commit 0f1d68a2c25fa2626a7a65adf700586b13a5bf83 的精确 Android 源码快照（tree ceed3d01739eeebe6cd4dbec84ebb37fa61bdf3c，120 个文件）。


### 0.0.19 开发与验证

- `.github/workflows/android-0.0.19-validation.yml` — 0.0.19 单次构建、桥接/JVM/Lint、顺序多机型模拟器诊断与版本归档。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt` — 大厅运行状态精简、原生暂停态单条说明、设置页全屏开关前置与显式尺寸。
- `development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt` — 3 秒无首帧时切换直接 JPEG 采集的策略与首帧诊断。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarApplication.kt` — Android 历史进程退出原因诊断。
- `development/android/app/src/test/java/dev/feiyu/faar/MainActivityNavigationUiTest.kt`、`ScreenTextRecognitionTest.kt` — 大厅/原生/开关可见性与首帧降级策略回归测试。
- `development/android/ci/run-emulator-diagnostics.sh` — 同步原生暂停态预期，保留屏幕采集与 OCR 诊断。
- `fixes/0.0.19_DEVELOPMENT_RECORD.md`、`fixes/0.0.19_TEST_RECORD.md` — 0.0.19 开发范围与测试状态。


### 0.0.19 APK 与源码归档

- insurance/Android-AI-Access-0.0.19-test.apk 与 insurance/Android-AI-Access-0.0.19-test.sha256 — 唯一测试 APK 与 SHA-256 sidecar。
- release/source-code/test-version/0.0.19/ — 来源 commit b17e7f18f8ac2fac596744a32a49e09bcaed8515 的精确 Android 源码快照（tree 1e8f0871ed62b8b25444a91b407aa692e5232aca，120 文件）。
- fixes/0.0.19_DEVELOPMENT_RECORD.md 与 fixes/0.0.19_TEST_RECORD.md — 开发、构建、归档及验证记录。


### 0.0.20 屏幕识别可靠性修复

- `.github/workflows/android-0.0.20-validation.yml` — 0.0.20 手动触发的桥接/JVM/Lint/构建、顺序模拟器诊断与版本归档流程；代码审查完成前不触发。
- `development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt` — 热状态回调与 MediaCodec 操作解耦、无锁编码输出读取、独立帧看门狗、直接 JPEG 降级及 Surface 自恢复。
- `development/android/app/src/test/java/dev/feiyu/faar/ScreenTextRecognitionTest.kt` — 帧变陈旧时降级策略回归测试。
- `fixes/0.0.20_DEVELOPMENT_RECORD.md`、`fixes/0.0.20_TEST_RECORD.md` — 本版修复范围、验证清单和未验证边界。


### 0.0.20 canonical archive and validation

- .github/workflows/android-0.0.20-validation.yml — 0.0.20 GitHub Actions build, JVM/Lint checks, sequential multi-API emulator diagnostics and version-scoped archive workflow.
- insurance/Android-AI-Access-0.0.20-test.apk — 0.0.20 唯一测试 APK（67790588 bytes；SHA-256 331c531ba8efae439976be213583f6957ceef5059d25a4390a7f00593c80c76a）。
- insurance/Android-AI-Access-0.0.20-test.sha256 — 对应 APK 的 SHA-256 sidecar。
- release/source-code/test-version/0.0.20/ — 对应来源 commit 的精确 Android 源码快照；tree SHA e008448bc0a34bad6e48d61b75d7e940760b8436。
- fixes/0.0.20_DEVELOPMENT_RECORD.md、fixes/0.0.20_TEST_RECORD.md — 版本开发与 CI/模拟器/实机状态记录。

## Android-AI-Access 0.0.21

- fixes/0.0.21_DEVELOPMENT_RECORD.md：第21版基线、实现范围与 CI/实机验收边界。
- fixes/0.0.21_TEST_RECORD.md：第21版回归清单与验证证据。
- development/android/app/src/main/java/dev/feiyu/faar/AiThinkingStrengthPolicy.kt：按服务商与模型 ID 生成真实可用的思考强度请求参数。
- development/android/app/src/test/java/dev/feiyu/faar/AiThinkingStrengthPolicyTest.kt：OpenAI、Anthropic、DeepSeek、Qwen 与 Gemini 思考参数回归测试。
- development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt：大厅模型选择、三段原生状态、运行状态与设置导航修复。
- development/android/app/src/main/java/dev/feiyu/faar/AiChatActivity.kt：聊天模型选择持久化及请求强度应用。
- development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt：模型/服务商删除及配置清理。
- .github/workflows/android-0.0.21-validation.yml：第21版专用 CI、APK 构建与归档流程。
- .github/scripts/archive-0.0.21.py：第21版 APK、SHA-256、精确源码快照和索引归档脚本。

## 内部正式验证版本

- `fixes/0.1.0_DEVELOPMENT_RECORD.md`：0.1.0 开发来源与晋升范围。
- `fixes/0.1.0_TEST_RECORD.md`：0.1.0 CI、模拟器与实机验收。
- `release/source-code/formal-validation/0.1.0/`：不可变源码快照。
- `insurance/Android-AI-Access-0.1.0-internal.apk`：唯一内部正式验证 APK。



- `development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt` — 将 AI 接入中心改为单一总面板，统一展示服务商、模型列表、可用状态与默认模型选择；沿用现有服务商配置详情流程。
- `development/android/app/src/test/java/dev/feiyu/faar/MainActivityNavigationUiTest.kt` — 新增统一 AI 接入管理面板的 UI 回归测试。


## Android-AI-Access 0.0.22

- `development/android/app/build.gradle.kts` — 当前 0.2.0 / versionCode 19 构建身份；对应 0.0.22 功能源码基线，仅版本元数据不同。
- `fixes/0.0.22_DEVELOPMENT_RECORD.md`、`fixes/0.0.22_TEST_RECORD.md` — 联网搜索、统一 AI 接入管理总面板及 CI/实机状态。

### 0.0.22 应用检修面板

- `development/android/app/src/main/java/dev/feiyu/faar/AppInspection.kt` — 15 项应用功能只读检修。
- `development/android/app/src/test/java/dev/feiyu/faar/AppInspectionTest.kt` — 检修项与状态映射回归测试。
- `development/android/app/src/main/java/dev/feiyu/faar/DeviceDiagnosticsActivity.kt` — 设置内检修入口、检查结果与报告导出。

- .github/workflows/android-0.2.0-validation.yml — 0.2.0 独立正式验证构建与归档。
- .github/scripts/archive-0.2.0.py — 校验版本对应关系并归档 APK、SHA-256、精确源码快照及索引。
- insurance/Android-AI-Access-0.2.0-internal.apk 与对应 SHA-256 — 正式验证 APK。
- insurance/Android-AI-Access-1.0.0-public.apk — v1.0.0 正式签名公开发行 APK；65,088,595 bytes，versionName=1.0.0、versionCode=20，APK v2 签名已验证。
- insurance/Android-AI-Access-1.0.0-public.sha256 — v1.0.0 APK 的 SHA-256 sidecar。
- release/source-code/formal-validation/0.2.0/ — 0.2.0 精确源码快照。

### 0.0.23 视觉通道资格修复与归档

- .github/workflows/android-0.0.23-validation.yml — 0.0.23 统一 CI、Debug/Test 签名验证与归档。
- .github/scripts/archive-0.0.23.py — 0.0.23 APK、SHA-256、精确源码快照和版本索引归档脚本（支持更新同版本最新验证产物）。
- development/android/app/src/main/java/dev/feiyu/faar/ScreenVisualSnapshot.kt — 可变 ARGB 图像副本与本机隐私遮挡。
- development/android/app/src/main/java/dev/feiyu/faar/FaarAccessibilityService.kt — 无障碍组件状态规范化。
- development/android/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt — 屏幕读取/手势门禁的具体阻断原因。
- development/android/app/src/main/java/dev/feiyu/faar/AiWebSearch.kt — 联网搜索失败类型与详情诊断。
- insurance/Android-AI-Access-0.0.23-test.apk 与 insurance/Android-AI-Access-0.0.23-test.sha256 — 0.0.23 唯一测试 APK 与 SHA-256。
- release/source-code/test-version/0.0.23/README.md — 0.0.23 精确源码快照来源记录。
- fixes/0.0.23_DEVELOPMENT_RECORD.md、fixes/0.0.23_TEST_RECORD.md — 0.0.23 开发与验证记录。

### 0.0.24 图像优先链路与源码快照

- .github/workflows/android-0.0.24-validation.yml — 0.0.24 统一 CI、Debug/Test 签名验证与归档。
- .github/scripts/archive-0.0.24.py — 0.0.24 APK、SHA-256、精确源码快照和版本索引归档脚本（支持更新同版本最新验证产物）。
- development/android/app/src/main/java/dev/feiyu/faar/ScreenVisualSnapshot.kt — 可变 ARGB 图像副本与本机隐私遮挡。
- development/android/app/src/main/java/dev/feiyu/faar/FaarAccessibilityService.kt — 无障碍组件状态规范化。
- development/android/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt — 屏幕读取/手势门禁的具体阻断原因。
- development/android/app/src/main/java/dev/feiyu/faar/AiWebSearch.kt — 联网搜索失败类型与详情诊断。
- insurance/Android-AI-Access-0.0.24-test.apk 与 insurance/Android-AI-Access-0.0.24-test.sha256 — 0.0.24 唯一测试 APK 与 SHA-256。
- release/source-code/test-version/0.0.24/README.md — 0.0.24 精确源码快照来源记录。
- fixes/0.0.24_DEVELOPMENT_RECORD.md、fixes/0.0.24_TEST_RECORD.md — 0.0.24 开发与验证记录。
