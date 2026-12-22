# 完整文件目录与关联信息

> 本文是仓库导航与主要文件目录，按 Git tree 中的实际路径登记核心源码、配置、文档和归档入口。不可变历史源码快照按构建目录整体索引，不重复展开其中数百个与当前工程相同路径的历史副本。新增、移动或改名的活动文件后，必须同步更新本文。本文不替代源码、测试或协议本身。

- 仓库：`ywyh9742/Android-AI-Access`
- 核验规则：路径以当前检查的分支 Git tree 为准；历史源码快照以各自 README 中记录的构建来源提交为准。
- 本目录不维护容易过期的全仓库文件总数；需要精确盘点时直接读取 Git tree。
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
| 查审计和修复 | `fixes/`（含 `fixes/DEVICE-FIELD-TEST-2026-12-21.md`） |
| 查 APK 和构建追溯 | `insurance/`、`release/`、`insurance/APK-CATALOG.md`、`insurance/APK-CATALOG.json` |
| 查配置入口 | `.github/`、`.gitignore`、`config/`、Android Gradle 文件 |

### index

- `AI-START-HERE.md` — 唯一 AI 工作总入口；包含 APK 自动发布、归档与手动补档规则。
- `insurance/README.md` — APK 归档状态、自动化规则、完整性校验和补档说明。
- `release/INDEX.md` — 安装包版本、来源追溯、下载入口及自动归档操作说明。

- `index/WORKING-GUIDE.md` — 无历史上下文时的完整工作指南：解释系统工作方式、目录职责、代码入口、任务导航、构建验证、安全边界和重新进入工作流程。

- `index/FILE-CATALOG.md` — 当前完整逐文件用途目录。

## 逐文件目录

### fixes

- `fixes/DEVICE-FIELD-TEST-2026-12-23-BUILD-627-NEXT-0.2.8.md` — Build #627 用户实机反馈归档，作为 0.2.8 整改来源与验收基线。
- `fixes/DESIGN-0.2.8-UNIFIED-CONFIG-CHAT-UI.md` — 0.2.8 统一配置目录、原生授权、屏幕链路加固、聊天 UI 设计/实现与 CI/实机验收记录。
- `fixes/DEVICE-FIELD-TEST-2026-12-22-BUILD-428-NEXT-0.2.7.md` — Build #428 最新实机反馈与下一测试版完整整改/验收基线。

### 仓库根目录

- `README.md` — GitHub 仓库首页入口；说明项目定位、核心架构、目录导航和验证命令，并指向完整工作指南。

### .github

- `.github/dependabot.yml` — GitHub Dependabot 实际生效配置，管理依赖更新。

### 仓库根目录

- `.gitignore` — Git 根目录实际生效的忽略规则。

### config/.buildkite

- `config/.buildkite/archive-buildkite-apks.sh` — 历史 Buildkite APK 无重编译归档；按 Buildkite Artifact API 查找 APK/BUILD-INFO/SHA256SUMS，核验来源和摘要后写入 `insurance/`；Build #600 已完成历史补档。
- `config/.buildkite/update-apk-catalog.py` — 从逐版本 manifest 生成 APK Markdown/JSON 总目录，并检查 APK 二进制是否实际存在。

- `config/.buildkite/Dockerfile.android` — Buildkite Android 构建容器环境定义。
- `config/.buildkite/pipeline.yml` — Buildkite 测试、Lint、APK 构建与产物步骤；纯文档提交跳过 Android 构建和发布。
- `config/.buildkite/publish-github-release.sh` — Buildkite 成功后将当前 APK 发布为 GitHub Release assets。
- `config/.buildkite/mirror-github-release-apk.sh` — 下载已发布 Release APK、校验构建身份与摘要；fetch 最新目标分支、rebase 归档提交并重试 push 到 `insurance/`；不运行 Gradle、不重新编译。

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
- `development/android/app/src/androidTest/java/dev/feiyu/faar/ChatHistoryStoreTest.kt` — Android instrumentation 测试：ChatHistoryStore；覆盖加密历史、多会话独立保存/切换/删除。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationEvidenceTest.kt` — Android instrumentation 测试：CollaborationEvidence；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/CollaborationSessionStoreTest.kt` — Android instrumentation 测试：CollaborationSessionStore；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/FileIntakeBatchPolicyTest.kt` — Android instrumentation 测试：FileIntakeBatchPolicy；验证设备/系统集成路径。
- `development/android/app/src/androidTest/java/dev/feiyu/faar/PairingStoreTest.kt` — Android instrumentation 测试：PairingStore；验证设备/系统集成路径。

### development/android/app/src/main

- `development/android/app/src/main/AndroidManifest.xml` — 应用组件、权限、服务和系统集成声明。

### development/android/app/src/test/java/dev/feiyu/faar

- `development/android/app/src/test/java/dev/feiyu/faar/FrameSnapshotBridgeTest.kt` — Robolectric 测试：确认屏幕采集在解码器产出真实首帧前不会报告可用。

### development/android/app/src/main/java/dev/feiyu/faar

- `development/android/app/src/main/java/dev/feiyu/faar/AiChatActivity.kt` — AI 聊天界面、模型/思考强度选择、加密多会话管理与模型工具调用入口；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiImagePayloadBuilder.kt` — 图片输入载荷构造；所属主应用源码模块。
- `development/android/app/src/main/java/dev/feiyu/faar/AiModelSelectionStore.kt` — Provider 完整模型目录批量导入、刷新去重合并及旧单模型配置迁移；所属主应用源码模块。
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
- `development/android/app/src/test/java/dev/feiyu/faar/AiModelSelectionStoreTest.kt` — JVM 单元测试：多模型列表迁移、逐项添加与重复项拒绝。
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
- `development/android/app/src/test/java/dev/feiyu/faar/ProviderModelCatalogPersistenceTest.kt` — Robolectric 单元测试：模型目录缓存持久化、凭据不落盘及刷新失败回退。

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
- `fixes/DEVICE-FIELD-TEST-2026-12-21.md` — Build #70 实机安装反馈、界面缺陷与后续改进需求；记录对应 Artifact 的稳定定位地址。
- `fixes/DEVICE-FIELD-TEST-2026-12-21-BUILD-166.md` — Build #166（0.2.4）实机反馈及下一版 UI/权限改装要求。
- `fixes/DEVICE-FIELD-TEST-2026-12-22-BUILD-237.md` — Build #237（0.2.5）实机体验、AI 聊天缺陷及下一测试版要求。
- `fixes/DEVICE-FIELD-TEST-INDEX.md` — 实机测试反馈总索引，区分用户实测、后续改装和复测状态。

### index

- `index/AGENTS.md` — AI 工作入口、仓库分类和不可破坏性规则。
- `index/ANDROID_AI_ACCESS_SYSTEM_MAP.md` — 当前 UI 页面、能力域、权限和外部集成边界图。
- `index/IMPLEMENTATION_STATUS.md` — 功能实现、部分实现、限制和验证状态记录；状态需结合当前代码复核。
- `index/PRODUCT_VISION.md` — 产品定位、目标用户、设计原则和规划。
- `index/README.md` — 当前索引总入口。

### index/history/work-logs

- `index/history/work-logs/2026.md` — 从根目录 WORK-LOG.md 转存的较早 2026 年记录；根目录仅保留最近 20 条。

### index/history/docs

- `index/history/docs/CONFIGURATION-INDEX.md` — 历史配置索引；用于配置入口追溯，路径须以当前 main 为准。
- `index/history/docs/REPOSITORY-ORGANIZATION.md` — 目录分类、分支治理和配置管理规则记录。

### insurance

- `insurance/Build-021-app-debug.apk`、`Build-070-app-debug.apk`、`Build-138-app-debug.apk`、`Build-166-app-debug.apk`、`Build-187-app-debug.apk`、`Build-237-app-debug.apk` — 已归档 APK 二进制；不是源码。
- `insurance/Build-NNN-manifest.json` — 对应构建的来源、文件大小、SHA-256、Git blob 和归档状态；当前包括 #21、#70、#138、#166、#187、#237。
- `insurance/README.md` — APK 下载总表、Raw 直链、Release tag 冲突说明和归档验收规则。
- `insurance/THIRD_PARTY_NOTICES.md` — 第三方组件、许可证和声明汇总。

### release

- `release/INDEX.md` — 唯一版本/下载权威索引；记录 Build #235/#237 的共享 tag 资产不一致及后续不可变 tag 规则。
- `release/README.md` — Release 目录职责与索引导航。
- `release/TRACEABILITY.md` — 构建编号、Artifact 和来源追溯字段规范。
- `release/manifest.json` — 包含 APK 二进制归档与外部 Release 资产的机器可读清单。
- `release/repair-version/README.md` — Build #70/#166 修复构建导航。
- `release/repair-version/Build-070-app-debug.apk.link.json` — Build #70 原始 Buildkite Artifact 来源及已归档状态。
- `release/next-version/Build-187-app-debug.apk.link.json` — Build #187 历史 Artifact 查询记录；当前已归档，不再代表最新版本。
- `release/source-code/README.md` — 不可变 Android 源码快照总导航。
- `release/source-code/repair-version/build-070/README.md` — Build #70 精确源码快照说明（100 个 Android 工程文件）。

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
- `wechat-pay.png` — 根 README 自愿支持说明中引用的微信收款二维码图片资源。


### APK 归档总目录

- `insurance/APK-CATALOG.md` — 根据逐版本 manifest 生成的人类可读 APK 总目录，列出 Build、应用版本、versionCode、文件大小、SHA-256、下载入口和归档状态。
- `insurance/APK-CATALOG.json` — 与 Markdown 总目录对应的机器可读索引。
- `config/.buildkite/update-apk-catalog.py` — 自动重建 APK Markdown/JSON 总目录；检查 APK 文件实际存在，避免 manifest 单独存在时误报已归档。

| `fixes/DEVICE-FIELD-TEST-2026-12-23-BUILD-627-NEXT-0.2.8.md` | Build #627 实机反馈与 0.2.8 整改/验收基线 |
