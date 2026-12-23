# 完整文件目录与关联信息

> 本文是当前 `main` 分支的逐文件目录。每个已跟踪文件均按 Git tree 精确路径登记，并附所属模块与用途说明；可用浏览器页面内搜索（文件名、类名、目录名或关键词）定位。新增、移动或改名文件后，必须同步更新本文。本文只登记文件，不替代源码、测试或协议本身。

- 仓库：`ywyh9742/Android-AI-Access`
- 核验规则：文件数量与路径以每次更新时重新读取的 `main` Git tree 为准，不把固定 tree SHA 当作永久基准。
- Git tree 数量以最新 main 分支递归树核验结果为准，避免手工维护过期计数。
- 二进制文件仅登记路径、类别和关联元数据，不把二进制内容伪装成可读源码。

## 按任务查找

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
- `development/android/app/src/main/java/dev/feiyu/faar/AiProviderCatalog.kt` — AI 服务商、显示名称、协议元数据与配置就绪状态的统一目录；所属主应用源码模块。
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
- `fixes/0.2.3-0.2.6_ARCHIVE_RECOVERY_2026-12-24.md` — 从 GitHub Releases API 恢复 0.2.3–0.2.6 的 APK 下载、Build、来源分支/commit、大小与 SHA-256，并记录此前索引漏项的原因和完整检索规则。
- `fixes/0.2.10_BUILD_790_ARCHIVE_2026-12-24.md` — 0.2.10 Buildkite #790 APK、版本身份、Artifact 摘要、精确源码树与实机待验收记录。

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

- `insurance/Build-021-app-debug.apk` — Build #21 原始 APK 归档；二进制产物，不是源码。
- `insurance/Build-021-manifest.json` — Build #21 APK 的构建/完整性元数据。
- `insurance/THIRD_PARTY_NOTICES.md` — 第三方组件、许可证和声明汇总。

### release

- `release/INDEX.md` — 构建产物、版本和来源记录导航。
- `release/README.md` — Release 目录用途和记录约定。
- `release/TRACEABILITY.md` — 构建编号、Artifact 和来源追溯说明。
- `release/manifest.json` — 发行/构建产物机器可读清单。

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

### 仓库根目录（AI 统一入口）

- `AI-START-HERE.md` — AI 与新开发者的唯一首要入口；集中说明项目定位、仓库目录、统一工作规则、安全边界、任务导航、验证流程和信息可信顺序。

### 仓库根目录（持续维护记录）

- `WORK-LOG.md` — 追加式工作日志；记录每次仓库工作的目标、改动路径、验证结果、待办风险和提交号，供后续 AI 无上下文接手。


### release/source-code（不可变源码快照）

以下文件均属于历史归档，不是当前开发目录；Build #14 Android 工程快照共 100 个文件，另含归档说明文件。

- `release/source-code/README.md` — 源码快照归档导航。
- `release/source-code/initial-version/build-021/README.md` — Build #21 原始源码快照的待核验说明。
- `release/source-code/repair-version/build-014/README.md` — Build #14 不可变源码快照的归档说明。
- `release/source-code/repair-version/build-014/development/android/BUILDING.md` — Build #14 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/repair-version/build-014/development/android/PROTOCOL.md` — Build #14 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/repair-version/build-014/development/android/README.md` — Build #14 不可变源码快照的归档说明。
- `release/source-code/repair-version/build-014/development/android/STRUCTURE.md` — Build #14 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/repair-version/build-014/development/android/UI_ASSET_SOURCING.md` — Build #14 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/repair-version/build-014/development/android/app/build.gradle.kts` — Build #14 不可变快照中的 Gradle 构建配置。
- `release/source-code/repair-version/build-014/development/android/app/src/androidTest/java/dev/feiyu/faar/AiChatUiSmokeTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/androidTest/java/dev/feiyu/faar/AiToolRuntimePolicyTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/androidTest/java/dev/feiyu/faar/BleSessionControllerTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/androidTest/java/dev/feiyu/faar/BridgeServerLifecycleTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/androidTest/java/dev/feiyu/faar/ChatHistoryStoreTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationEvidenceTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationSessionStoreTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/androidTest/java/dev/feiyu/faar/FileIntakeBatchPolicyTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/androidTest/java/dev/feiyu/faar/PairingStoreTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/AndroidManifest.xml` — Build #14 不可变快照中的 Android Manifest。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AiChatActivity.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AiImagePayloadBuilder.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AiProviderHttpClient.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AiProviderPolicy.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AiProviderStore.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AiRequestFailureClassifier.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AiRuntimeContext.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AiToolSchemas.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AndroidDeviceAdapter.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AndroidInteractionAdapter.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/ApkStaticAnalyzer.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/AuditLog.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/BleExplorerActivity.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/BleProtocolAnalyzer.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/BleSessionController.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzer.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/BluetoothCapabilityAdapter.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/BridgeServer.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/CapabilityHub.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/CapabilityPlanEngine.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/CapabilityTaskEngine.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/ChatHistoryStore.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/CollaborationActivity.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/CollaborationEvidence.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/CollaborationSessionStore.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/ExtensionTrustPolicy.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/FaarAccessibilityService.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/FaarApplication.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/FaarHomeActivity.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/FaarLegalActivity.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/FileIntakeReader.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/FrameSnapshotBridge.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/GeminiApi.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/GestureRequestPolicy.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/MainActivity.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/McpConnectorStore.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/McpHttpClient.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityBus.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/NativeCapabilityRuntime.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/PairedAutomationPolicy.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/PairingStore.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/ProviderModelCatalog.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/VoiceOutputAdapter.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/java/dev/feiyu/faar/VoiceOutputEngine.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/drawable/faar_hero_art.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/drawable/faar_icon_foreground.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/drawable/faar_icon_monochrome.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/values/colors.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/values/strings.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/values/styles.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/xml/data_extraction_rules.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/xml/faar_accessibility_service.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/main/res/xml/network_security_config.xml` — Build #14 不可变快照中的 Android 资源文件。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/AiImagePayloadBuilderTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/AiProviderHttpClientTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/AiProviderPolicyTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/AiRequestFailureClassifierTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/AiToolSchemasTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/ApkStaticAnalyzerTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/AuditLogTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/BleProtocolAnalyzerTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzerTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/CapabilityPlanEngineTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/CapabilityTaskEngineTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/ExtensionTrustPolicyTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/FaarAppearanceStyleTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/GeminiApiTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/GestureRequestPolicyTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/McpHttpClientTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/NativeCapabilityBusTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/PairedAutomationPolicyTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/app/src/test/java/dev/feiyu/faar/ProviderModelCatalogTest.kt` — Build #14 不可变快照中的 Kotlin 源码；仅用于历史版本追溯，不作为当前开发目录。
- `release/source-code/repair-version/build-014/development/android/build.gradle.kts` — Build #14 不可变快照中的 Gradle 构建配置。
- `release/source-code/repair-version/build-014/development/android/ci/run-emulator-smoke.sh` — Build #14 不可变快照中的构建/验证脚本。
- `release/source-code/repair-version/build-014/development/android/ci/run-local-validation.sh` — Build #14 不可变快照中的构建/验证脚本。
- `release/source-code/repair-version/build-014/development/android/gradle.properties` — Build #14 不可变快照中的 Gradle 配置。
- `release/source-code/repair-version/build-014/development/android/gradle/wrapper/gradle-wrapper.properties` — Build #14 不可变快照中的 Gradle 配置。
- `release/source-code/repair-version/build-014/development/android/gradlew` — Build #14 不可变 Android 工程快照文件；保持原路径用于版本追溯。
- `release/source-code/repair-version/build-014/development/android/settings.gradle.kts` — Build #14 不可变快照中的 Gradle 构建配置。

### 仓库根目录资源

- `wechat-pay.png` — 根 README 使用的自愿支持收款二维码图片资源。


### 2026-12-23 版本归档补档

- `fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md` — 0.2.7 Build #627、0.2.8 Build #639/#644 的已恢复实机反馈、唯一归档包、SHA-256 与 0.2.3 Build #138 历史线索。
- `release/source-code/test-version/build-627/README.md` — 0.2.7 Build #627 的不可变 Android 源码树说明。
- `release/source-code/test-version/build-627/development/android/` — Build #627 的精确 Android Git tree 快照。
- `release/source-code/test-version/build-644/README.md` — 0.2.8 Build #644 的不可变 Android 源码树说明；与 #639 共用相同 Android tree。
- `release/source-code/test-version/build-644/development/android/` — Build #644 的精确 Android Git tree 快照。


### 2026-12-23｜0.2.9 测试追踪

- `fixes/0.2.9_TEST_TRACKING_2026-12-23.md` — Buildkite #679 的 CI、APK SHA-256、源码来源标识及模拟器测试时间线；APK 尚未归档，未创建源码快照。


### 2026-12-24｜Buildkite #762 归档追溯

- `fixes/0.2.2_BUILD_762_ARCHIVE_2026-12-24.md` — Build #762 APK Artifact 下载、精确源码 commit/ZIP、CI 结果与实机验收边界。


### 2026-12-24｜Buildkite #762 源码一致性复核

- `fixes/0.2.2_BUILD_762_ARCHIVE_2026-12-24.md` — 补充 Build #762 的提交父子关系、Android 子树 SHA `a27117aa9af00ccc44f35b40311b0e5c30e415df`、102 个文件的逐文件 blob 一致性核验，以及 Manifest 修复前后差异。


### 2026-12-24｜Buildkite #776 归档

- `fixes/0.2.2_BUILD_776_ARCHIVE_2026-12-24.md` — 0.2.2 Build #776 APK 下载入口、Artifact 摘要、精确源码 commit/tree 和 CI/实机验收状态。


### 2026-12-24｜APK 错发事故与交付门禁

- `fixes/2026-12-24_APK-WRONG-BUILD-INCIDENT.md` — 记录 Buildkite #776 被误交付为新版 UI 修复包的直接原因、证据及每次交付 APK 前必须执行的版本/分支/commit/Manifest/Artifact 一致性检查。
