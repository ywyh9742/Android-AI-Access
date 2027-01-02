# Android 工程结构说明

> 本文按当前活动工程中实际存在的文件归类。它描述工程内部结构，不改变 Gradle 源集、包名或构建行为。

## 工程根目录

| 文件/目录 | 职责 |
|---|---|
| `settings.gradle.kts` | Gradle 工程与模块设置 |
| `build.gradle.kts` | 工程级插件声明 |
| `gradle.properties` | Gradle JVM 与构建行为配置 |
| `gradlew`、`gradle/wrapper/gradle-wrapper.properties` | Wrapper 启动入口与 Gradle 版本/校验配置 |
| `app/build.gradle.kts` | Android 应用模块、SDK、依赖、构建变体与测试配置 |
| `README.md`、`BUILDING.md` | 产品工程说明与构建验证说明 |
| `PROTOCOL.md` | 本地视频、帧与命令桥接协议 |
| `UI_ASSET_SOURCING.md` | UI 素材来源、授权和引入规则 |

## App 模块

- `app/src/main/java/dev/feiyu/faar/`：正式 Kotlin 应用实现，包含 Activity、服务、AI Provider、跨服务商联网搜索适配器、工具运行时、原生能力、BLE、配对、桥接、文件读取和审计等代码。
- `app/src/main/res/`：Android drawable、mipmap、values、xml 等应用资源。
- `app/src/main/AndroidManifest.xml`：应用组件、权限和系统集成声明。

## 测试

| 路径 | 类型 | 说明 |
|---|---|---|
| `app/src/test/` | JVM 单元测试 | 不需要 Android 设备的策略、协议、分析器和纯逻辑测试；包括联网搜索结果解析、网页正文清理与 URL 安全策略测试 |
| `app/src/androidTest/` | Android instrumentation tests | 需要 Android 测试运行环境的 UI、服务生命周期、存储和平台集成测试 |

测试源集必须留在 App 模块内，不能归入仓库级 `experiments/development-and-testing/`。

## 工程内 CI 辅助脚本

- `ci/run-local-validation.sh`：从仓库根目录运行 Python 分析工具测试、Android JVM 测试、Lint 和 Debug APK 构建。
- `ci/run-emulator-smoke.sh`：模拟器 Smoke Test 入口。

这些脚本直接服务于本 Android 工程，留在 development/android/ci/。当前活动验证流程为 GitHub Actions 的 android-0.0.23-validation.yml；旧 Buildkite/Bitrise 与历史版本 workflow 不作为本轮活动构建入口。

## 独立工具边界

以下内容不属于 Gradle App 工程，已从活动工程或实验目录独立归类：

- `experiments/development-and-testing/androguard-mcp-bridge/`：Python MCP APK/DEX 静态分析工具及其测试。
- `experiments/android/adapters/faar-local-client.mjs`：Node.js 外部客户端，连接 Android App 的 loopback 视频、帧和命令接口。

## 分类原则

1. Kotlin 源码、Android 资源、Manifest、Gradle、应用测试和工程内 CI 脚本共同组成完整 Android 开发工程。
2. 工程内配置文件仍属于工程，不因文件内容是配置就整体移入 `config/`。
3. 可独立运行、独立依赖管理的外部工具放在仓库级 `experiments/development-and-testing/`。
4. 纯研究方案、技术比较和未形成可运行工具的材料放在 `experiments/`。
5. 不为目录整洁改变运行代码的包路径、Gradle source set 或运行行为。

## Natural-language interaction additions

- `app/src/main/java/dev/feiyu/faar/CoordinateConverter.kt`: normalized screen-region coordinate conversion.
- `app/src/main/java/dev/feiyu/faar/SemanticActionPolicy.kt`: live UI label resolution, ambiguity rejection and scroll-path planning.
- Matching JVM tests live beside the existing policy/schema tests under `app/src/test/java/dev/feiyu/faar/`.

## Vision and visual-action additions

- `app/src/main/java/dev/feiyu/faar/ScreenVisualSnapshot.kt`: fresh MediaProjection frame capture, local sensitive-input redaction, bounded JPEG encoding.
- `app/src/main/java/dev/feiyu/faar/AiVisionCapabilityPolicy.kt`: separates visual-tool request availability from advisory model-capability hints; model names do not gate tool registration.
- `app/src/main/java/dev/feiyu/faar/AiToolVisualPayload.kt`: ephemeral image extraction from tool results.
- `app/src/test/java/dev/feiyu/faar/AiVisionCapabilityPolicyTest.kt` and `AiToolVisualPayloadTest.kt`: model eligibility and image-payload safety tests.
