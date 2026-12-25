# 完整文件目录与关联信息

> 本文按当前分支 Git tree 维护逐文件目录。每个已跟踪文件均按 Git tree 精确路径登记，并附所属模块与用途说明；可用浏览器页面内搜索（文件名、类名、目录名或关键词）定位。新增、移动或改名文件后，必须同步更新本文。本文只登记文件，不替代源码、测试或协议本身。

- 仓库：`ywyh9742/Android-AI-Access`
- 核验规则：文件数量与路径以每次更新时重新读取的 `main` Git tree 为准，不把固定 tree SHA 当作永久基准。
- 本次 0.0.12 开发分支递归 Git tree 核验为 1683 项（`truncated=false`）；合并后以 main 的最新递归树再次核验。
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

## 逐文件目录

### 仓库根目录

- `README.md` — GitHub 仓库首页入口；说明项目定位、核心架构、目录导航和验证命令，并指向完整工作指南。

### .github

- `.github/dependabot.yml` — GitHub Dependabot 实际生效配置，管理依赖更新。

### 仓库根目录

- `.gitignore` — Git 根目录实际生效的忽略规则。

### config

- `config/README.md` — 仓库级配置分类与维护导航。

### config/.buildkite

- `config/.buildkite/Dockerfile.android` — Ubuntu 24.04/JDK 17 的原生 Linux ARM64 Android 构建镜像；固定 SDK 36.0.0，并校验 AOSP 衍生 ARM64 原生工具的 SHA-256 与 ELF 架构。
- `config/.buildkite/pipeline.yml` — Buildkite 原生 linux/arm64 测试、Lint、APK 构建与产物步骤；Gradle 显式使用 SDK Build Tools 中经校验的 ARM64 AAPT2，避免 AGP 下载 x86_64 Maven AAPT2；Shell 多行续行使用单反斜杠。

### development/android

- `development/android/BUILDING.md` — Android 工程构建环境、命令、验证范围、原生 ARM64 工具链来源/校验及 Buildkite 故障排查说明（含 AGP Maven AAPT2 架构覆盖和 #1459 Kotlin 编译问题）。
- `development/android/PROTOCOL.md` — Android App 与外部客户端之间的本地通信协议。
- `development/android/README.md` — Android 完整工程说明、功能入口和开发文档导航。
- `development/android/STRUCTURE.md` — Android 工程源码、资源、测试、Gradle 和 CI 的结构说明。
- `development/android/UI_ASSET_SOURCING.md` — 界面素材来源、许可与资源使用说明。
- `development/android/build.gradle.kts` — Android 工程级 Gradle 插件配置。
- `development/android/gradle.properties` — Gradle 构建参数。
- `development/android/gradlew` — Gradle Wrapper Unix 启动脚本。
- `development/android/settings.gradle.kts` — Gradle 工程名称、模块包含和插件仓库设置。

### development/android/app

- `development/android/app/build.gradle.kts` — Android app 模块 SDK、固定 Build Tools 36.0.0、应用依赖及测试依赖（Robolectric 4.18.1 提供 Linux ARM64 原生测试运行时）。

### development/android/app/src/androidTest/java/dev/feiyu/faar

- `development/android/app/src/androidTest/java/dev/feiyu/faar/AiChatUiSmokeTest.kt` — Android instrumentation 测试：AiChatUiSmoke；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/AiToolRuntimePolicyTest.kt` — Android instrumentation 测试：AiToolRuntimePolicy；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/BleSessionControllerTest.kt` — Android instrumentation 测试：BleSessionController；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/BridgeServerLifecycleTest.kt` — Android instrumentation 测试：BridgeServerLifecycle；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/ChatHistoryStoreTest.kt` — Android instrumentation 测试：ChatHistoryStore；验证加密往返、多会话隔离、单条删除、会话上限和容量边界。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationEvidenceTest.kt` — Android instrumentation 测试：CollaborationEvidence；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationSessionStoreTest.kt` — Android instrumentation 测试：CollaborationSessionStore；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/FileIntakeBatchPolicyTest.kt` — Android instrumentation 测试：FileIntakeBatchPolicy；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/PairingStoreTest.kt` — Android instrumentation 测试：PairingStore；验证设备/系统集成路径。

### development/android/app/src/main

- `development/android/app/src/main/AndroidManifest.xml` — 应用组件、权限、服务和系统集成声明。

### development/android/app/src/main/java/dev/feiyu/faar

- `development/android/app/src/main/java/dev/feiyu/faar/AiChatActivity.kt` — 保留 0.0.11 消息气泡风格的 AI 聊天界面，支持多会话历史、模型选择、思考强度与受控工具调用；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiProviderCatalog.kt` — AI 服务商、显示名称、协议元数据与配置就绪状态的统一目录；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiImagePayloadBuilder.kt` — 图片输入载荷构造；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiModelSelectionStore.kt` — Provider 多模型列表读取、旧单模型设置迁移与模型目录合并；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiProviderHttpClient.kt` — AI Provider HTTP 请求传输；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiProviderPolicy.kt` — Provider endpoint 与连接安全策略；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiProviderStore.kt` — Provider 配置与凭据持久化；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiRequestFailureClassifier.kt` — AI 请求失败分类；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiRuntimeContext.kt` — AI 运行时上下文与可见能力元数据；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt` — 模型可调用的受控 Android 工具运行时；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiToolSchemas.kt` — AI 工具参数 Schema；所属主应用源码模块。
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
- `development/android/app/src/main/java/dev/feiyu/faar/ChatHistoryStore.kt` — Android Keystore AES-GCM 加密的多会话历史存储，支持旧记录迁移、会话切换和单条删除；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CollaborationActivity.kt` — 多 AI 协作工作区界面；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CollaborationEvidence.kt` — 协作过程证据模型；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/CollaborationSessionStore.kt` — 协作会话存储；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/ExtensionTrustPolicy.kt` — 扩展包完整性、签名和权限信任策略；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarAccessibilityService.kt` — Android 无障碍服务与 UI 树读取/交互；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt` — 八套明暗配色主题、对比度约束和卡片材质样式；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarApplication.kt` — Application 级初始化；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt` — 大厅、0.0.11 紧凑运行总开关、原生能力、配置/授权目录、AI 聊天与独立权限页面；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarHomeActivity.kt` — 应用首页与工作区入口；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FaarLegalActivity.kt` — 首次启动法律声明与同意界面；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FileIntakeReader.kt` — 用户文件导入和受控读取；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/FrameSnapshotBridge.kt` — 屏幕视频帧/快照桥接；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/GeminiApi.kt` — Gemini 原生 API 请求适配；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/GestureRequestPolicy.kt` — 点击/滑动请求安全策略；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt` — 主界面、服务商配置、手动模型配置与完整模型目录导入；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/McpConnectorStore.kt` — MCP 连接器配置存储；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/McpHttpClient.kt` — MCP HTTP 客户端；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityBus.kt` — Android 原生能力总线；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityRuntime.kt` — 原生能力运行时装配；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/PairedAutomationPolicy.kt` — 配对客户端自动化授权策略；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/PairingStore.kt` — 配对凭据与授权状态存储；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt` — MediaProjection 屏幕采集服务；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/ProviderModelCatalog.kt` — Provider 模型目录发现、分页安全上限及不含密钥的持久化 last-known-good 缓存；所属主应用源码模块。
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

- `development/android/app/src/test/java/dev/feiyu/faar/AiChatActivityDraftTest.kt` — Robolectric 回归测试：聊天入口草稿预填与自动发送参数。
- `development/android/app/src/test/java/dev/feiyu/faar/AiImagePayloadBuilderTest.kt` — JVM 单元测试：AiImagePayloadBuilder；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiModelSelectionStoreTest.kt` — JVM 单元测试：AiModelSelectionStore；验证多模型目录读取、合并、迁移与输入校验。
- `development/android/app/src/test/java/dev/feiyu/faar/AiProviderHttpClientTest.kt` — JVM 单元测试：AiProviderHttpClient；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiProviderPolicyTest.kt` — JVM 单元测试：AiProviderPolicy；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiRequestFailureClassifierTest.kt` — JVM 单元测试：AiRequestFailureClassifier；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiToolSchemasTest.kt` — JVM 单元测试：AiToolSchemas；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiProviderCatalogTest.kt` — JVM 单元测试：AiProviderCatalog；验证服务商 ID、名称目录一致性。
- `development/android/app/src/test/java/dev/feiyu/faar/ApkStaticAnalyzerTest.kt` — JVM 单元测试：ApkStaticAnalyzer；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AuditLogTest.kt` — JVM 单元测试：AuditLog；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/BleProtocolAnalyzerTest.kt` — JVM 单元测试：BleProtocolAnalyzer；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzerTest.kt` — JVM 单元测试：BlueSharkEvidenceAnalyzer；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/CapabilityPlanEngineTest.kt` — JVM 单元测试：CapabilityPlanEngine；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/CapabilityTaskEngineTest.kt` — JVM 单元测试：CapabilityTaskEngine；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/ExtensionTrustPolicyTest.kt` — JVM 单元测试：ExtensionTrustPolicy；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/FaarAppearanceStyleTest.kt` — JVM 单元测试：FaarAppearanceStyle；验证八套主题的颜色区分、明暗适配与文字对比度。
- `development/android/app/src/test/java/dev/feiyu/faar/FrameSnapshotBridgeTest.kt` — JVM 单元测试：FrameSnapshotBridge；验证帧解码就绪与新帧状态。
- `development/android/app/src/test/java/dev/feiyu/faar/GeminiApiTest.kt` — JVM 单元测试：GeminiApi；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/GestureRequestPolicyTest.kt` — JVM 单元测试：GestureRequestPolicy；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/MainActivityNavigationUiTest.kt` — Robolectric 回归测试：主 Activity 导航与新版首页入口。
- `development/android/app/src/test/java/dev/feiyu/faar/MainActivityNavigationUiTest.kt` — Robolectric 回归测试：主 Activity 导航与新版首页入口。
- `development/android/app/src/test/java/dev/feiyu/faar/McpHttpClientTest.kt` — JVM 单元测试：McpHttpClient；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/NativeCapabilityBusTest.kt` — JVM 单元测试：NativeCapabilityBus；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/PairedAutomationPolicyTest.kt` — JVM 单元测试：PairedAutomationPolicy；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/ProviderModelCatalogPersistenceTest.kt` — Robolectric 回归测试：持久化模型目录缓存、进程内缓存重置后的复用及离线回退。
- `development/android/app/src/test/java/dev/feiyu/faar/ProviderModelCatalogTest.kt` — JVM 单元测试：ProviderModelCatalog；验证对应逻辑与策略。

### development/android/app/src/androidTest/java/dev/feiyu/faar

- `development/android/app/src/androidTest/java/dev/feiyu/faar/AiChatUiSmokeTest.kt` — Android instrumentation 冒烟测试：聊天页面启动与基础 UI。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/AiToolRuntimePolicyTest.kt` — Android instrumentation 测试：AI 工具执行授权与策略边界。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/BleSessionControllerTest.kt` — Android instrumentation 测试：BLE 会话控制与状态转换。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/BridgeServerLifecycleTest.kt` — Android instrumentation 测试：本地桥接服务生命周期。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/ChatHistoryStoreTest.kt` — Android instrumentation 测试：加密历史往返、多会话隔离、单条删除、会话上限与容量边界。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationEvidenceTest.kt` — Android instrumentation 测试：协作证据结构与完整性。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationSessionStoreTest.kt` — Android instrumentation 测试：协作会话持久化与状态恢复。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/FileIntakeBatchPolicyTest.kt` — Android instrumentation 测试：批量文件输入策略与限制。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/PairingStoreTest.kt` — Android instrumentation 测试：设备配对数据持久化。

### development/android/ci

- `development/android/ci/run-emulator-smoke.sh` — 模拟器烟雾验证脚本。
- `development/android/ci/run-local-validation.sh` — 本地 Android 工程验证入口脚本，覆盖 JVM 测试、androidTest 编译、Lint 和 Debug APK。

### development/android/gradle/wrapper

- `development/android/gradle/wrapper/gradle-wrapper.properties` — Gradle Wrapper 发行版与校验配置。

### experiments

- `experiments/NATIVE_CAPABILITY_BUS.md` — 原生能力总线的研究设计和边界说明。
- `experiments/README.md` — 研究与实验资料导航。
- `experiments/RESEARCH_TOOL_DIFFERENTIATORS.md` — 研究工具能力差异与定位分析。

### fixes
- `fixes/0.2.3-0.2.6_VERSION_ARCHIVE.md` — 从 GitHub Releases API 恢复 0.2.3–0.2.6 的 APK 下载、Build、来源分支/commit、大小与 SHA-256，并记录此前索引漏项的原因和完整检索规则。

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

- `index/history/docs/CONFIGURATION-INDEX.md` — 历史配置索引；用于配置入口追溯，路径须以当前 main 为准。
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

- `release/source-code/test-version/0.0.12/README.md` — 0.0.12 不可变源码快照说明，记录来源 commit、Android tree SHA 与归档边界。
- `release/source-code/test-version/0.0.12/development/android/BUILDING.md` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/PROTOCOL.md` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/README.md` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/STRUCTURE.md` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/UI_ASSET_SOURCING.md` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/build.gradle.kts` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/androidTest/java/dev/feiyu/faar/AiChatUiSmokeTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/androidTest/java/dev/feiyu/faar/AiToolRuntimePolicyTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/androidTest/java/dev/feiyu/faar/BleSessionControllerTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/androidTest/java/dev/feiyu/faar/BridgeServerLifecycleTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/androidTest/java/dev/feiyu/faar/ChatHistoryStoreTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationEvidenceTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationSessionStoreTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/androidTest/java/dev/feiyu/faar/FileIntakeBatchPolicyTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/androidTest/java/dev/feiyu/faar/PairingStoreTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/AndroidManifest.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiChatActivity.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiImagePayloadBuilder.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiModelSelectionStore.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiProviderCatalog.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiProviderHttpClient.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiProviderPolicy.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiProviderStore.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiRequestFailureClassifier.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiRuntimeContext.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AiToolSchemas.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AndroidDeviceAdapter.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AndroidInteractionAdapter.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/ApkStaticAnalyzer.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/AuditLog.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/BleExplorerActivity.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/BleProtocolAnalyzer.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/BleSessionController.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzer.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/BluetoothCapabilityAdapter.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/BridgeServer.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/CapabilityHub.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/CapabilityPlanEngine.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/CapabilityTaskEngine.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/ChatHistoryStore.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/CollaborationActivity.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/CollaborationEvidence.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/CollaborationSessionStore.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/ExtensionTrustPolicy.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/FaarAccessibilityService.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/FaarApplication.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/FaarHomeActivity.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/FaarLegalActivity.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/FileIntakeReader.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/FrameSnapshotBridge.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/GeminiApi.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/GestureRequestPolicy.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/McpConnectorStore.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/McpHttpClient.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityBus.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityRuntime.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/PairedAutomationPolicy.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/PairingStore.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/ProviderModelCatalog.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/VoiceOutputAdapter.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/java/dev/feiyu/faar/VoiceOutputEngine.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/drawable/faar_hero_art.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/drawable/faar_icon_foreground.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/drawable/faar_icon_monochrome.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/values/colors.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/values/strings.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/values/styles.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/xml/data_extraction_rules.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/xml/faar_accessibility_service.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/main/res/xml/network_security_config.xml` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/AiChatActivityDraftTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/AiImagePayloadBuilderTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/AiModelSelectionStoreTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/AiProviderCatalogTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/AiProviderHttpClientTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/AiProviderPolicyTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/AiRequestFailureClassifierTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/AiToolSchemasTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/ApkStaticAnalyzerTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/AuditLogTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/BleProtocolAnalyzerTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzerTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/CapabilityPlanEngineTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/CapabilityTaskEngineTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/ExtensionTrustPolicyTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/FaarAppearanceStyleTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/FrameSnapshotBridgeTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/GeminiApiTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/GestureRequestPolicyTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/MainActivityNavigationUiTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/McpHttpClientTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/NativeCapabilityBusTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/PairedAutomationPolicyTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/ProviderModelCatalogPersistenceTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/app/src/test/java/dev/feiyu/faar/ProviderModelCatalogTest.kt` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/build.gradle.kts` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/ci/run-emulator-smoke.sh` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/ci/run-local-validation.sh` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/gradle.properties` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/gradle/wrapper/gradle-wrapper.properties` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/gradlew` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。
- `release/source-code/test-version/0.0.12/development/android/settings.gradle.kts` — 0.0.12 不可变 Android 工程快照文件；保持来源路径与 Git blob 内容用于版本还原。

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
- `tools/archive-recovery/README.md` — 历史 APK 全量镜像说明；Buildkite 执行后将 0.2.1–0.2.8 APK 与 SHA-256 校验文件写入本仓库 `insurance/`。


### release/source-code/test-version/0.0.11

- `release/source-code/test-version/0.0.11/README.md` — 0.0.11 内部测试版本源码快照说明，记录精确来源分支、commit 与 Android tree SHA。
- `release/source-code/test-version/0.0.11/development/android/` — 完整 Android Gradle 工程源码快照（133 项路径），对应 UI 恢复分支 CI #1363。

### 0.0.11 归档追溯

- `insurance/Android-AI-Access-0.0.11-test.apk` — 目标唯一 APK 路径；Buildkite #1363 Artifact 尚未写入 Git 文件树，当前未归档完成。
- `insurance/Android-AI-Access-0.0.11-test.sha256` — APK 原始字节取回并校验后生成；尚未创建。
- `release/source-code/test-version/0.0.11/README.md` — 已入库源码快照与来源说明。
