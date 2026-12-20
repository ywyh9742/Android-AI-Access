# 完整文件目录与关联信息

> 本文是当前 `main` 分支的逐文件目录。每个已跟踪文件均按 Git tree 精确路径登记，并附所属模块与用途说明；可用浏览器页面内搜索（文件名、类名、目录名或关键词）定位。新增、移动或改名文件后，必须同步更新本文。本文只登记文件，不替代源码、测试或协议本身。

- 仓库：`ywyh9742/Android-AI-Access`
- 核验规则：文件数量与路径以每次更新时重新读取的 `main` Git tree 为准，不把固定 tree SHA 当作永久基准。
- Git tree：205 项（包含目录节点）；文件：156 项
- 二进制文件仅登记路径、类别和关联元数据，不把二进制内容伪装成可读源码。

## 按任务查找

| 任务 | 直接打开 |
|---|---|
| 查任意文件的关联源码、测试、架构/审计/构建记录及修改历史 | [文件关联与记录索引](FILE-RELATION-INDEX.md) |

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

- `index/WORKING-GUIDE.md` — 无历史上下文时的完整工作指南：解释系统工作方式、目录职责、代码入口、任务导航、构建验证、安全边界和重新进入工作流程。

- `index/FILE-CATALOG.md` — 当前完整逐文件用途目录。
- `index/FILE-RELATION-INDEX.md` — 每个文件的内容入口、Git 提交历史和相关记录交叉索引。

## 逐文件目录

### 仓库根目录

- `README.md` — GitHub 仓库首页入口；说明项目定位、核心架构、目录导航和验证命令，并指向完整工作指南。


### .github

- `.github/dependabot.yml` — GitHub Dependabot 实际生效配置，管理依赖更新。

### 仓库根目录

- `.gitignore` — Git 根目录实际生效的忽略规则。

### config/.buildkite

- `config/.buildkite/Dockerfile.android` — Buildkite Android 构建容器环境定义。
- `config/.buildkite/pipeline.yml` — Buildkite 测试、Lint、APK 构建与产物步骤。

### config/.github

- `config/.github/dependabot.yml` — Dependabot 配置参考副本；GitHub 实际入口在根目录 .github/。

### config

- `config/.gitignore` — 忽略规则参考副本；Git 实际入口在仓库根目录。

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
- `development/android/app/src/main/java/dev/feiyu/faar/AiImagePayloadBuilder.kt` — 图片输入载荷构造；所属主应用源码模块。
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

- `development/android/app/src/test/java/dev/feiyu/faar/AiImagePayloadBuilderTest.kt` — JVM 单元测试：AiImagePayloadBuilder；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiProviderHttpClientTest.kt` — JVM 单元测试：AiProviderHttpClient；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiProviderPolicyTest.kt` — JVM 单元测试：AiProviderPolicy；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiRequestFailureClassifierTest.kt` — JVM 单元测试：AiRequestFailureClassifier；验证对应逻辑与策略。
- `development/android/app/src/test/java/dev/feiyu/faar/AiToolSchemasTest.kt` — JVM 单元测试：AiToolSchemas；验证对应逻辑与策略。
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

- `fixes/ENGINEERING_AUDIT_2026-12-17.md` — 2026-12-17 工程审计记录。
- `fixes/ENGINEERING_AUDIT_2026-12-18.md` — 2026-12-18 工程审计记录。
- `fixes/RELIABILITY_AND_REFRESH.md` — 可靠性、状态刷新和生命周期问题分析。

### index

- `index/AGENTS.md` — AI 工作入口、仓库分类和不可破坏性规则。
- `index/ANDROID_AI_ACCESS_SYSTEM_MAP.md` — 当前 UI 页面、能力域、权限和外部集成边界图。
- `index/IMPLEMENTATION_STATUS.md` — 功能实现、部分实现、限制和验证状态记录；状态需结合当前代码复核。
- `index/PRODUCT_VISION.md` — 产品定位、目标用户、设计原则和规划。
- `index/README.md` — 当前索引总入口。

### index/history/docs

- `index/history/docs/CONFIGURATION-INDEX.md` — 历史配置索引；用于配置入口追溯，路径须以当前 main 为准。
- `index/history/docs/REPOSITORY-INDEX.md` — 历史完整仓库索引快照；含旧仓库名/路径，不能作为当前路径依据。
- `index/history/docs/REPOSITORY-ORGANIZATION.md` — 目录分类、分支治理和配置管理规则记录。

### index/history/index/navigation

- `index/history/index/navigation/master-index.md` — 历史总导航快照；引用路径可能过期，需对照当前索引。

### index/history/index/overview

- `index/history/index/overview/project-overview.md` — 历史项目概览快照；仅供背景追溯。

### index/history/index/standards

- `index/history/index/standards/development-rules.md` — 历史开发规则快照；当前规则以 index/AGENTS.md 为准。

### insurance

- `insurance/Build-021-app-debug.apk` — Build #21 原始 APK 归档；二进制产物，不是源码。
- `insurance/Build-021-manifest.json` — Build #21 APK 的构建/完整性元数据。
- `insurance/THIRD_PARTY_NOTICES.md` — 第三方组件、许可证和声明汇总。

### release

- `release/INDEX.md` — 构建产物、版本和来源记录导航。
- `release/README.md` — Release 目录用途和记录约定。
- `release/TRACEABILITY.md` — 构建编号、Artifact 和来源追溯说明。
- `release/manifest.json` — 发行/构建产物机器可读清单。

### release/initial-error-versions

- `release/initial-error-versions/Build-024-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-026-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-027-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-028-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-029-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-030-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-031-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-032-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-037-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-039-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/Build-040-app-debug.apk.link.json` — 历史错误版本 Buildkite Artifact 引用元数据；记录构建编号和产物定位，不是 APK 本体。
- `release/initial-error-versions/README.md` — 历史错误版本构建记录说明。

### release/initial-version

- `release/initial-version/Build-021-app-debug.apk.link.json` — 初始版本 Build #21 Artifact 引用元数据；用于历史产物追溯。
- `release/initial-version/README.md` — 初始版本（Build #21）记录说明。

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

### trash

- `trash/.gitkeep` — 保留空暂存目录的 Git 占位文件。

## 文件关系与判读规则

- `development/android/app/src/main/java/dev/feiyu/faar/` 是 Android Kotlin 主实现；同名 `app/src/test/` 文件是 JVM 单元测试，同名 `app/src/androidTest/` 文件是 Android instrumentation 测试。测试文件验证其覆盖范围，不自动证明真实设备行为。
- `development/android/app/src/main/res/` 与 `AndroidManifest.xml`、Gradle 模块配置共同构成可安装应用；不能把其中单个配置文件视作完整工程。
- `tools/client-integrations/faar-local-client.mjs` 消费 Android App 暴露的本地桥接协议；协议定义见 `development/android/PROTOCOL.md`，实现入口见 `development/android/app/src/main/java/dev/feiyu/faar/BridgeServer.kt` 与 `FrameSnapshotBridge.kt`。
- `tools/android-analysis/androguard-mcp-bridge/server.py` 是独立主机侧 APK/DEX 分析工具，不属于 Android APK 的运行时源码。
- `.github/dependabot.yml` 和根 `.gitignore` 是仓库实际入口；`config/.github/dependabot.yml` 与 `config/.gitignore` 是参考副本。Buildkite 配置位于 `config/.buildkite/`。
- `insurance/Build-021-app-debug.apk` 是归档 APK；`insurance/Build-021-manifest.json` 与 `release/` 记录提供追溯信息。APK 本身不等于源码，Build 编号也不等于应用版本。
- `index/history/` 下文档明确作为历史快照保留，可能包含旧项目名、旧路径或旧目录结构；当前路径以本文件和 GitHub `main` 实际 tree 为准。

## 维护规则

1. 新增文件：在本目录登记准确路径、用途、所属模块和关联入口。
2. 移动/改名：同步更新本文、相关 README、构建脚本和所有路径引用；核验旧路径引用为零。
3. 删除：必须先说明具体对象与原因，并取得用户明确同意；本索引不得用来默许删除。
4. 源码职责不确定时，先读文件内容与调用方，不根据文件名臆测；此处描述是导航摘要，不替代实现事实。
5. 二进制、Artifact 和来源记录应标清类型；不可将其误认为源码或可直接构建的工程。
