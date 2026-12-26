# Android AI Access 配置索引

> 本页只提供配置文件导航。仓库级配置位于 `config/`；完整 Android 工程及其 Gradle、Manifest、资源配置位于 `experiments/android/`。

## 仓库级配置

| 用途 | 文件 |
|---|---|
| Buildkite Android 流水线 | [config/.buildkite/pipeline.yml](../../../config/.buildkite/pipeline.yml) |
| Android CI 容器 | [config/.buildkite/Dockerfile.android](../../../config/.buildkite/Dockerfile.android) |
| Dependabot 生效配置 | [/.github/dependabot.yml](../../../.github/dependabot.yml) |
| Git 忽略规则 | [/.gitignore](../../../.gitignore) |

## Android 工程配置

| 用途 | 文件 |
|---|---|
| 工程级 Gradle 插件配置 | [build.gradle.kts](../../../experiments/android/build.gradle.kts) |
| Gradle Wrapper 版本与校验 | [gradle-wrapper.properties](../../../experiments/android/gradle/wrapper/gradle-wrapper.properties) |
| Gradle JVM/并发设置 | [gradle.properties](../../../experiments/android/gradle.properties) |
| 模块与仓库源 | [settings.gradle.kts](../../../experiments/android/settings.gradle.kts) |
| 应用模块、SDK、依赖和版本 | [app/build.gradle.kts](../../../experiments/android/app/build.gradle.kts) |
| 本地构建与验证 | [run-local-validation.sh](../../../experiments/android/ci/run-local-validation.sh) |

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

## 运行时策略

运行时策略属于应用实现，不是仓库级配置。按当前源码搜索以下责任点，并结合调用入口与测试审查：

| 领域 | 责任点 |
|---|---|
| Provider 密钥与配置 | Provider store / policy |
| 模型发现和缓存 | Provider model catalog |
| MCP 连接器 | Connector store / HTTP client |
| 扩展信任策略 | Extension trust policy |
| 配对凭据 | Pairing store |
| 手势请求约束 | Gesture request policy |
| 自动化授权 | Paired automation policy |
| 原生能力注册和调用 | Capability hub / Native capability bus |
| 屏幕采集生命周期 | Projection service / frame bridge |
| 本地桥接端口 | Bridge server |

具体类名可能随实现变化；本索引不把类名当作永久路径清单。

## 维护规则

1. `config/` 只放仓库级配置；Android 工程内部配置仍留在 `experiments/android/`。
2. 修改 CI 时核对触发路径、测试、Lint、APK 组装、校验和 Artifact 上传步骤。
3. 修改端口、权限、Provider 或授权策略时，同时检查 Android 端、客户端、调用入口和测试。
4. 只有实际执行并通过的验证才可标记为通过。

返回 [仓库导航](../../README.md)。
