# FAAR 仓库完整导航与文件索引

> **历史快照警告（2026-12-21）：** 本文件保留旧仓库布局下生成的历史文件清单，路径、文件数量、项目名称和 GitHub URL 均可能过期。**不要将下方旧路径当作当前导航或构建依据。** 当前入口请使用 [仓库总索引](../../README.md)；当前 Android 工程位于 [development/android/](../../../development/android/)，仓库级配置位于 [config/](../../../config/)。
>
> **用途：** 这是仓库的单一完整目录入口。即使没有此前对话或项目背景，也可以从这里识别 FAAR、按任务找到文档/源码/测试/构建配置/历史产物记录。
>
> **扫描基准：** `main` 分支，GitHub 递归文件树返回 `truncated=false`。当前共登记 **156 个文件**，包含新增的 AI 入口与三份索引文档。本索引只登记 Git 仓库当前可见文件，不代表外部 Buildkite 二进制仍可下载，也不包含未提交到 Git 的本地文件。

## 从零开始：先看这 6 项

1. [项目总说明与入口](../README.md)
2. [功能实现状态](../IMPLEMENTATION_STATUS.md) —— 判断功能已实现、部分实现还是计划中。
3. [系统架构图谱](../FAAR_SYSTEM_MAP.md) —— 理解组件、数据流和边界。
4. [产品定位与规划](../PRODUCT_VISION.md) —— 理解项目目标与非目标。
5. [原生能力总线规范](../NATIVE_CAPABILITY_BUS.md) —— 理解 Android 能力如何注册、授权和调用。
6. [工程审计记录](../ENGINEERING_AUDIT_2026-12-18.md) —— 查看近期工程审查；另有 [12 月 17 日审计](../ENGINEERING_AUDIT_2026-12-17.md)。

## 按任务找内容

| 你要做什么 | 从这里进入 |
| 查找任何配置：Gradle、Android 权限、网络、端口、AI、MCP、DSH、CI、应用内设置 | [CONFIGURATION-INDEX.md](CONFIGURATION-INDEX.md) |
|---|---|
| 了解项目是什么、如何理解仓库 | [根 README](../README.md) |
| 判断某项功能是否真的完成 | [IMPLEMENTATION_STATUS.md](../IMPLEMENTATION_STATUS.md) |
| 看系统模块关系和界面边界 | [FAAR_SYSTEM_MAP.md](../FAAR_SYSTEM_MAP.md) |
| 看产品方向、规划和差异化 | [PRODUCT_VISION.md](../PRODUCT_VISION.md)、[RESEARCH_TOOL_DIFFERENTIATORS.md](../RESEARCH_TOOL_DIFFERENTIATORS.md) |
| 理解原生能力总线 | [NATIVE_CAPABILITY_BUS.md](../NATIVE_CAPABILITY_BUS.md) |
| 理解稳定性、刷新与可靠性 | [RELIABILITY_AND_REFRESH.md](../RELIABILITY_AND_REFRESH.md) |
| 编译 Android APK | [Android 构建说明](../android-runtime/BUILDING.md)、[Gradle 工程](../android-runtime/) |
| 理解 Android 通信协议 | [PROTOCOL.md](../android-runtime/PROTOCOL.md) |
| 查找 Android UI 资源来源 | [UI_ASSET_SOURCING.md](../android-runtime/UI_ASSET_SOURCING.md) |
| 查看 Android 原生代码与测试 | [Android Runtime 文件清单](#android-runtime-完整文件清单) |
| 使用或维护 DSH 连接器 | [DSH 插件说明](../dsh-plugin/README.md) |
| 查看 APK 历史构建编号、元数据和下载方式 | [release/INDEX.md](../release/INDEX.md) |
| 核对历史构建来源和证据链 | [TRACEABILITY.md](../release/TRACEABILITY.md)、[manifest.json](../release/manifest.json) |
| 使用 APK 静态分析 MCP 工具 | [androguard-mcp-bridge 说明](../tools/androguard-mcp-bridge/README.md) |
| 查看 CI、自动化和依赖配置 | [.buildkite](../.buildkite/)、[.github](../.github/)、[workflows](../workflows/) |
| 理解仓库目录、分支与配置管理 | [REPOSITORY-ORGANIZATION.md](REPOSITORY-ORGANIZATION.md) |
| 查看第三方许可证与声明 | [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md) |

## 文档与专题入口

| 文件 | 内容 |
|---|---|
| [ENGINEERING_AUDIT_2026-12-18.md](../ENGINEERING_AUDIT_2026-12-18.md) | 2026-12-18 工程审计 |
| [ENGINEERING_AUDIT_2026-12-17.md](../ENGINEERING_AUDIT_2026-12-17.md) | 2026-12-17 工程审计 |
| [IMPLEMENTATION_STATUS.md](../IMPLEMENTATION_STATUS.md) | 功能状态、限制与开发顺序 |
| [FAAR_SYSTEM_MAP.md](../FAAR_SYSTEM_MAP.md) | 系统架构、组件关系 |
| [PRODUCT_VISION.md](../PRODUCT_VISION.md) | 产品定位、目标和规划 |
| [NATIVE_CAPABILITY_BUS.md](../NATIVE_CAPABILITY_BUS.md) | 原生能力接口契约 |
| [RELIABILITY_AND_REFRESH.md](../RELIABILITY_AND_REFRESH.md) | 可靠性与刷新机制 |
| [RESEARCH_TOOL_DIFFERENTIATORS.md](../RESEARCH_TOOL_DIFFERENTIATORS.md) | 研究工具差异点 |
| [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md) | 第三方组件与许可声明 |
| [仓库分类与分支规范](REPOSITORY-ORGANIZATION.md) | 目录、分支、配置和工作流管理规则 |

## 完整文件清单（150 项）

以下清单由 `main` 分支递归 Git Tree 自动生成；每个条目都是仓库内的实际文件路径。点击文件名可直接打开 GitHub 文件页。


### .buildkite

Buildkite Android 构建环境与流水线。

- [`Dockerfile.android`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/.buildkite/Dockerfile.android)
- [`pipeline.yml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/.buildkite/pipeline.yml)

### .github

GitHub 自动化与依赖维护配置。

- [`dependabot.yml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/.github/dependabot.yml)

### .github/workflows

- [`dsh-plugin.yml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/.github/workflows/dsh-plugin.yml)

### 仓库根目录

项目说明、架构、产品规划、状态与工程审计。

- [`.gitignore`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/.gitignore)
- [`ENGINEERING_AUDIT_2026-12-17.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/ENGINEERING_AUDIT_2026-12-17.md)
- [`ENGINEERING_AUDIT_2026-12-18.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/ENGINEERING_AUDIT_2026-12-18.md)
- [`FAAR_SYSTEM_MAP.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/FAAR_SYSTEM_MAP.md)
- [`IMPLEMENTATION_STATUS.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/IMPLEMENTATION_STATUS.md)
- [`NATIVE_CAPABILITY_BUS.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/NATIVE_CAPABILITY_BUS.md)
- [`PRODUCT_VISION.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/PRODUCT_VISION.md)
- [`README.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/README.md)
- [`RELIABILITY_AND_REFRESH.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/RELIABILITY_AND_REFRESH.md)
- [`RESEARCH_TOOL_DIFFERENTIATORS.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/RESEARCH_TOOL_DIFFERENTIATORS.md)
- [`THIRD_PARTY_NOTICES.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/THIRD_PARTY_NOTICES.md)

### android-runtime

Android 应用工程、构建、协议与验证。

- [`BUILDING.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/BUILDING.md)
- [`PROTOCOL.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/PROTOCOL.md)
- [`README.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/README.md)
- [`UI_ASSET_SOURCING.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/UI_ASSET_SOURCING.md)
- [`build.gradle.kts`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/build.gradle.kts)
- [`gradle.properties`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/gradle.properties)
- [`gradlew`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/gradlew)
- [`settings.gradle.kts`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/settings.gradle.kts)

### android-runtime/adapters

Android Runtime 外部适配器。

- [`faar-local-client.mjs`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/adapters/faar-local-client.mjs)

### android-runtime/app

Android 应用模块、界面、服务、资源与测试。

- [`build.gradle.kts`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/build.gradle.kts)

### android-runtime/app/src/androidTest/java/dev/feiyu/faar

设备/模拟器集成测试。

- [`AiChatUiSmokeTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/androidTest/java/dev/feiyu/faar/AiChatUiSmokeTest.kt)
- [`AiToolRuntimePolicyTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/androidTest/java/dev/feiyu/faar/AiToolRuntimePolicyTest.kt)
- [`BleSessionControllerTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/androidTest/java/dev/feiyu/faar/BleSessionControllerTest.kt)
- [`BridgeServerLifecycleTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/androidTest/java/dev/feiyu/faar/BridgeServerLifecycleTest.kt)
- [`ChatHistoryStoreTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/androidTest/java/dev/feiyu/faar/ChatHistoryStoreTest.kt)
- [`CollaborationEvidenceTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/androidTest/java/dev/feiyu/faar/CollaborationEvidenceTest.kt)
- [`CollaborationSessionStoreTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/androidTest/java/dev/feiyu/faar/CollaborationSessionStoreTest.kt)
- [`FileIntakeBatchPolicyTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/androidTest/java/dev/feiyu/faar/FileIntakeBatchPolicyTest.kt)
- [`PairingStoreTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/androidTest/java/dev/feiyu/faar/PairingStoreTest.kt)

### android-runtime/app/src/main

Android Manifest、原生 Kotlin 源码与资源。

- [`AndroidManifest.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/AndroidManifest.xml)

### android-runtime/app/src/main/java/dev/feiyu/faar

Android Runtime 核心 Kotlin 实现。

- [`AiChatActivity.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AiChatActivity.kt)
- [`AiImagePayloadBuilder.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AiImagePayloadBuilder.kt)
- [`AiProviderHttpClient.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AiProviderHttpClient.kt)
- [`AiProviderPolicy.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AiProviderPolicy.kt)
- [`AiProviderStore.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AiProviderStore.kt)
- [`AiRequestFailureClassifier.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AiRequestFailureClassifier.kt)
- [`AiRuntimeContext.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AiRuntimeContext.kt)
- [`AiToolRuntime.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt)
- [`AiToolSchemas.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AiToolSchemas.kt)
- [`AndroidDeviceAdapter.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AndroidDeviceAdapter.kt)
- [`AndroidInteractionAdapter.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AndroidInteractionAdapter.kt)
- [`ApkStaticAnalyzer.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/ApkStaticAnalyzer.kt)
- [`AuditLog.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/AuditLog.kt)
- [`BleExplorerActivity.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/BleExplorerActivity.kt)
- [`BleProtocolAnalyzer.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/BleProtocolAnalyzer.kt)
- [`BleSessionController.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/BleSessionController.kt)
- [`BlueSharkEvidenceAnalyzer.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzer.kt)
- [`BluetoothCapabilityAdapter.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/BluetoothCapabilityAdapter.kt)
- [`BridgeServer.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/BridgeServer.kt)
- [`CapabilityHub.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/CapabilityHub.kt)
- [`CapabilityPlanEngine.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/CapabilityPlanEngine.kt)
- [`CapabilityTaskEngine.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/CapabilityTaskEngine.kt)
- [`ChatHistoryStore.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/ChatHistoryStore.kt)
- [`CollaborationActivity.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/CollaborationActivity.kt)
- [`CollaborationEvidence.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/CollaborationEvidence.kt)
- [`CollaborationSessionStore.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/CollaborationSessionStore.kt)
- [`ExtensionTrustPolicy.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/ExtensionTrustPolicy.kt)
- [`FaarAccessibilityService.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/FaarAccessibilityService.kt)
- [`FaarAppearance.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt)
- [`FaarApplication.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/FaarApplication.kt)
- [`FaarControlCenterActivity.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/FaarControlCenterActivity.kt)
- [`FaarHomeActivity.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/FaarHomeActivity.kt)
- [`FaarLegalActivity.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/FaarLegalActivity.kt)
- [`FileIntakeReader.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/FileIntakeReader.kt)
- [`FrameSnapshotBridge.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/FrameSnapshotBridge.kt)
- [`GeminiApi.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/GeminiApi.kt)
- [`GestureRequestPolicy.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/GestureRequestPolicy.kt)
- [`MainActivity.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/MainActivity.kt)
- [`McpConnectorStore.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/McpConnectorStore.kt)
- [`McpHttpClient.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/McpHttpClient.kt)
- [`NativeCapabilityBus.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/NativeCapabilityBus.kt)
- [`NativeCapabilityRuntime.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/NativeCapabilityRuntime.kt)
- [`PairedAutomationPolicy.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/PairedAutomationPolicy.kt)
- [`PairingStore.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/PairingStore.kt)
- [`ProjectionService.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/ProjectionService.kt)
- [`ProviderModelCatalog.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/ProviderModelCatalog.kt)
- [`VoiceOutputAdapter.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/VoiceOutputAdapter.kt)
- [`VoiceOutputEngine.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/java/dev/feiyu/faar/VoiceOutputEngine.kt)

### android-runtime/app/src/main/res/drawable

- [`faar_hero_art.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/drawable/faar_hero_art.xml)
- [`faar_icon_foreground.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/drawable/faar_icon_foreground.xml)
- [`faar_icon_monochrome.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/drawable/faar_icon_monochrome.xml)

### android-runtime/app/src/main/res/mipmap-anydpi-v26

- [`ic_launcher.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml)

### android-runtime/app/src/main/res/values

- [`colors.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/values/colors.xml)
- [`strings.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/values/strings.xml)
- [`styles.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/values/styles.xml)

### android-runtime/app/src/main/res/xml

- [`data_extraction_rules.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/xml/data_extraction_rules.xml)
- [`faar_accessibility_service.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/xml/faar_accessibility_service.xml)
- [`network_security_config.xml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/main/res/xml/network_security_config.xml)

### android-runtime/app/src/test/java/dev/feiyu/faar

JVM 单元测试。

- [`AiImagePayloadBuilderTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/AiImagePayloadBuilderTest.kt)
- [`AiProviderHttpClientTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/AiProviderHttpClientTest.kt)
- [`AiProviderPolicyTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/AiProviderPolicyTest.kt)
- [`AiRequestFailureClassifierTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/AiRequestFailureClassifierTest.kt)
- [`AiToolSchemasTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/AiToolSchemasTest.kt)
- [`ApkStaticAnalyzerTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/ApkStaticAnalyzerTest.kt)
- [`AuditLogTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/AuditLogTest.kt)
- [`BleProtocolAnalyzerTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/BleProtocolAnalyzerTest.kt)
- [`BlueSharkEvidenceAnalyzerTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/BlueSharkEvidenceAnalyzerTest.kt)
- [`CapabilityPlanEngineTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/CapabilityPlanEngineTest.kt)
- [`CapabilityTaskEngineTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/CapabilityTaskEngineTest.kt)
- [`ExtensionTrustPolicyTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/ExtensionTrustPolicyTest.kt)
- [`FaarAppearanceStyleTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/FaarAppearanceStyleTest.kt)
- [`GeminiApiTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/GeminiApiTest.kt)
- [`GestureRequestPolicyTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/GestureRequestPolicyTest.kt)
- [`McpHttpClientTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/McpHttpClientTest.kt)
- [`NativeCapabilityBusTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/NativeCapabilityBusTest.kt)
- [`PairedAutomationPolicyTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/PairedAutomationPolicyTest.kt)
- [`ProviderModelCatalogTest.kt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/app/src/test/java/dev/feiyu/faar/ProviderModelCatalogTest.kt)

### android-runtime/ci

本地与模拟器验证脚本。

- [`run-emulator-smoke.sh`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/ci/run-emulator-smoke.sh)
- [`run-local-validation.sh`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/ci/run-local-validation.sh)

### android-runtime/gradle/wrapper

Gradle Wrapper 配置。

- [`gradle-wrapper.properties`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/android-runtime/gradle/wrapper/gradle-wrapper.properties)

### docs

仓库组织、导航与维护规则。

- [CONFIGURATION-INDEX.md](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/docs/CONFIGURATION-INDEX.md) — 所有配置入口速查。
- [REPOSITORY-INDEX.md](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/docs/REPOSITORY-INDEX.md) — 本完整索引自身。
- [`REPOSITORY-ORGANIZATION.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/docs/REPOSITORY-ORGANIZATION.md)

### dsh-plugin

DSH 兼容性连接器源码、配置与测试。

- [`README.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/README.md)
- [`bluetooth.test.mjs`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/bluetooth.test.mjs)
- [`cordis.patch.yml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/cordis.patch.yml)
- [`faar-local-client.mjs`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/faar-local-client.mjs)
- [`index.js`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/index.js)
- [`package.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/package.json)
- [`pnpm-workspace.yaml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/pnpm-workspace.yaml)
- [`test.mjs`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/test.mjs)

### dsh-plugin/bluetooth

DSH 插件蓝牙研究模块。

- [`research-engine.mjs`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/bluetooth/research-engine.mjs)
- [`toolchain.mjs`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/dsh-plugin/bluetooth/toolchain.mjs)

### release

构建产物索引、溯源记录与版本元数据。

- [`INDEX.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/INDEX.md)
- [`README.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/README.md)
- [`TRACEABILITY.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/TRACEABILITY.md)
- [`manifest.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/manifest.json)

### release/initial-error-versions

历史构建 #24、#26–#32、#37、#39、#40 的 Artifact 引用记录。

- [`Build-024-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-024-app-debug.apk.link.json)
- [`Build-026-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-026-app-debug.apk.link.json)
- [`Build-027-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-027-app-debug.apk.link.json)
- [`Build-028-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-028-app-debug.apk.link.json)
- [`Build-029-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-029-app-debug.apk.link.json)
- [`Build-030-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-030-app-debug.apk.link.json)
- [`Build-031-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-031-app-debug.apk.link.json)
- [`Build-032-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-032-app-debug.apk.link.json)
- [`Build-037-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-037-app-debug.apk.link.json)
- [`Build-039-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-039-app-debug.apk.link.json)
- [`Build-040-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/Build-040-app-debug.apk.link.json)
- [`README.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-error-versions/README.md)

### release/initial-version

历史构建 #21 的 Artifact 引用记录。

- [`Build-021-app-debug.apk.link.json`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-version/Build-021-app-debug.apk.link.json)
- [`README.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/release/initial-version/README.md)

### tools/androguard-mcp-bridge

APK 静态分析 MCP 工具及测试。

- [`LICENSE`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/tools/androguard-mcp-bridge/LICENSE)
- [`README.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/tools/androguard-mcp-bridge/README.md)
- [`requirements.txt`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/tools/androguard-mcp-bridge/requirements.txt)
- [`server.py`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/tools/androguard-mcp-bridge/server.py)
- [`test_server.py`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/tools/androguard-mcp-bridge/test_server.py)

### workflows

仓库工作流配置。

- [`dsh-plugin.yml`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/workflows/dsh-plugin.yml)

## 目录浏览与索引规则

- [仓库根目录](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime)
- [Android Runtime 目录](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/tree/main/android-runtime)
- [DSH 插件目录](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/tree/main/dsh-plugin)
- [Release 目录](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/tree/main/release)
- [Tools 目录](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/tree/main/tools)
- [Docs 目录](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/tree/main/docs)

**阅读原则：** README/索引负责定位；技术规范负责解释接口；源码才是实现本身；测试只证明其覆盖范围内的行为；状态文档不能替代测试证据。若索引描述与当前源码不一致，以当前 `main` 文件为准，并更新本索引。新增文件后应同步登记到此索引。


### AI 入口与索引

- [`AGENTS.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/AGENTS.md) — AI 首次进入仓库时阅读的项目概况与核心规则。
- [`索引/说明/项目概览.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/索引/说明/项目概览.md) — 项目组成、技术边界和核心关系。
- [`索引/导航/总索引.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/索引/导航/总索引.md) — 按任务定位文件的快速导航。
- [`索引/规范/开发规则.md`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime/blob/main/索引/规范/开发规则.md) — 修改、删除、路径保护和验证规则。
