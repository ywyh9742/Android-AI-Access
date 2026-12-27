# Android AI Access 配置总索引

> 本文索引当前仓库中实际存在的配置入口。完整 Android 应用工程位于 experiments/android/；config/ 只存放仓库级历史配置，不存放整个应用工程。

## 仓库级配置

| 用途 | 文件 |
|---|---|
| 当前 Android 验证工作流 | [/.github/workflows/android-validation.yml](../../../.github/workflows/android-validation.yml) |
| Dependabot（GitHub 实际读取入口） | [/.github/dependabot.yml](../../../.github/dependabot.yml) |
| 历史流水线定义（仅供追溯） | [config/.buildkite/pipeline.yml](../../../config/.buildkite/pipeline.yml) |
| 历史 Android CI 容器（仅供追溯） | [config/.buildkite/Dockerfile.android](../../../config/.buildkite/Dockerfile.android) |
| Dependabot 参考副本（非生效入口） | [config/.github/dependabot.yml](../../../config/.github/dependabot.yml) |
| 根目录忽略规则（实际读取入口） | [/.gitignore](../../../.gitignore) |
| 忽略规则参考副本（非生效入口） | [config/.gitignore](../../../config/.gitignore) |

## Android 工程构建配置

| 用途 | 文件 |
|---|---|
| 工程级 Gradle 插件配置 | [build.gradle.kts](../../../experiments/android/build.gradle.kts) |
| Gradle Wrapper 版本与校验 | [gradle-wrapper.properties](../../../experiments/android/gradle/wrapper/gradle-wrapper.properties) |
| Gradle JVM/并发设置 | [gradle.properties](../../../experiments/android/gradle.properties) |
| 模块与仓库源 | [settings.gradle.kts](../../../experiments/android/settings.gradle.kts) |
| 应用模块、SDK、依赖和版本 | [app/build.gradle.kts](../../../experiments/android/app/build.gradle.kts) |
| 本地构建与单元测试 | [run-local-validation.sh](../../../experiments/android/ci/run-local-validation.sh) |
| 模拟器 UI Smoke Test | [run-emulator-smoke.sh](../../../experiments/android/ci/run-emulator-smoke.sh) |

## Android 权限、服务和资源

| 用途 | 文件 |
|---|---|
| 权限、组件和硬件声明 | [AndroidManifest.xml](../../../experiments/android/app/src/main/AndroidManifest.xml) |
| 网络安全策略 | [network_security_config.xml](../../../experiments/android/app/src/main/res/xml/network_security_config.xml) |
| 无障碍服务声明 | [faar_accessibility_service.xml](../../../experiments/android/app/src/main/res/xml/faar_accessibility_service.xml) |
| 数据提取规则 | [data_extraction_rules.xml](../../../experiments/android/app/src/main/res/xml/data_extraction_rules.xml) |
| 应用名称和无障碍文案 | [strings.xml](../../../experiments/android/app/src/main/res/values/strings.xml) |
| 主题样式 | [styles.xml](../../../experiments/android/app/src/main/res/values/styles.xml) |
| 资源颜色 | [colors.xml](../../../experiments/android/app/src/main/res/values/colors.xml) |

## Android 运行时策略与配置

运行时策略不一定是独立配置文件。以下配置由 Android Kotlin 源码实现，应结合调用入口和测试一起审查：

| 领域 | 实现位置 |
|---|---|
| AI Provider 密钥与配置 | AiProviderStore.kt、AiProviderPolicy.kt |
| 模型发现和缓存 | ProviderModelCatalog.kt |
| MCP 连接器 | McpConnectorStore.kt、McpHttpClient.kt |
| 扩展信任策略 | ExtensionTrustPolicy.kt |
| 配对凭据 | PairingStore.kt |
| 手势请求约束 | GestureRequestPolicy.kt |
| 自动化权限策略 | PairedAutomationPolicy.kt |
| 原生能力注册和调用 | CapabilityHub.kt、NativeCapabilityBus.kt |
| 屏幕采集生命周期 | ProjectionService.kt、FrameSnapshotBridge.kt |
| 本地桥接端口 | BridgeServer.kt |

上述 Kotlin 文件均位于 experiments/android/app/src/main/java/dev/feiyu/faar/。

## 分类规则

1. experiments/android/ 是完整开发工程，即使内部包含配置文件，也不应整体移入 config/。
2. config/ 仅保存仓库级配置。
3. 应用运行时策略属于应用实现的一部分，不要把 Kotlin 源码误分类为仓库配置。
4. 修改端口、权限、Provider 或授权策略时，同时检查客户端、服务端、调用入口和测试。
5. 只有实际执行并通过的验证才可标记为通过。

返回 [仓库总索引](../README.md)。
