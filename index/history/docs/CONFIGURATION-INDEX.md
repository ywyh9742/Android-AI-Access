# FAAR 配置总索引

> **用途：** 不论要找的是包版本、Gradle、Android 权限、网络策略、运行端口、超时、AI Provider、MCP、DSH 插件、CI、依赖更新，还是应用内保存的设置，都从这份索引进入。
>
> **重要区别：** 配置不一定存在独立的 YAML/XML 文件。部分配置保存在 Kotlin 运行时策略、源码常量或 Android 本地设置中。本文标明真实生效位置；涉及安全限制时，同时检查策略、调用入口和测试。

## 一、按目的快速定位

### Android 构建、SDK、包名和版本

| 要找什么 | 文件 | 关键内容 |
|---|---|---|
| Android / Kotlin 插件版本 | [android-runtime/build.gradle.kts](../android-runtime/build.gradle.kts) | Android Gradle Plugin、Kotlin Android 插件 |
| Gradle 发行版本和校验 | [gradle-wrapper.properties](../android-runtime/gradle/wrapper/gradle-wrapper.properties) | distribution URL、SHA-256、缓存位置 |
| 应用包名、SDK、版本号 | [app/build.gradle.kts](../android-runtime/app/build.gradle.kts) | namespace、applicationId、compileSdk、minSdk、targetSdk、versionCode、versionName、Java/Kotlin 目标版本 |
| Gradle 内存和并发 | [gradle.properties](../android-runtime/gradle.properties) | JVM heap、Metaspace、workers、parallel、AndroidX |
| 工程模块与仓库源 | [settings.gradle.kts](../android-runtime/settings.gradle.kts) | rootProject.name、模块 include、Google/Maven 仓库 |
| Termux/受限环境构建行为 | [gradlew](../android-runtime/gradlew) | 自定义 Wrapper 启动逻辑；替换前先核对兼容性 |
| 本地/模拟器验证命令 | [run-local-validation.sh](../android-runtime/ci/run-local-validation.sh)、[run-emulator-smoke.sh](../android-runtime/ci/run-emulator-smoke.sh) | 本地验证和模拟器 Smoke Test |

### Android 权限、服务、网络和数据保护

| 要找什么 | 文件 | 关键内容 |
|---|---|---|
| Android 权限、硬件特性、Activity、Service | [AndroidManifest.xml](../android-runtime/app/src/main/AndroidManifest.xml) | Bluetooth、网络、前台服务、通知权限；组件导出边界；Intent 过滤器 |
| 网络明文策略 | [network_security_config.xml](../android-runtime/app/src/main/res/xml/network_security_config.xml) | 默认禁止明文；localhost / 127.0.0.1 HTTP 例外 |
| 无障碍服务能力 | [faar_accessibility_service.xml](../android-runtime/app/src/main/res/xml/faar_accessibility_service.xml) | 事件类型、手势、读取窗口内容、通知延迟 |
| 云备份和设备迁移排除 | [data_extraction_rules.xml](../android-runtime/app/src/main/res/xml/data_extraction_rules.xml) | root、file、database、sharedpref、external |
| 应用名称和无障碍说明 | [strings.xml](../android-runtime/app/src/main/res/values/strings.xml) | app_name、accessibility_description |
| 主题、状态栏和对话框 | [styles.xml](../android-runtime/app/src/main/res/values/styles.xml) | Theme.FAAR、深/浅色对话框样式 |
| 资源颜色 | [colors.xml](../android-runtime/app/src/main/res/values/colors.xml) | Android 资源颜色值 |

### AI Provider、模型、密钥和网络安全

| 要找什么 | 文件 | 关键内容 |
|---|---|---|
| Provider API Key 加密存储 | [AiProviderStore.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/AiProviderStore.kt) | Android Keystore AES-GCM 与本地加密存储 |
| Provider endpoint 安全校验 | [AiProviderPolicy.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/AiProviderPolicy.kt) | 远程 HTTPS、本机 HTTP 白名单、URL 凭据/查询参数限制 |
| 模型列表发现与缓存 | [ProviderModelCatalog.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/ProviderModelCatalog.kt) | 模型 ID 解析、响应大小/数量限制、缓存 TTL |
| Provider HTTP 请求实现 | [AiProviderHttpClient.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/AiProviderHttpClient.kt) | Provider 请求与响应处理 |
| Gemini API 适配 | [GeminiApi.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/GeminiApi.kt) | Gemini 原生 API 适配 |

### MCP、扩展信任与控制权限

| 要找什么 | 文件 | 关键内容 |
|---|---|---|
| MCP 连接器配置 | [McpConnectorStore.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/McpConnectorStore.kt) | endpoint、名称、启用状态、工具缓存、数量上限 |
| MCP endpoint / HTTP 限制 | [McpHttpClient.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/McpHttpClient.kt) | 连接与传输安全校验 |
| 扩展签名和信任规则 | [ExtensionTrustPolicy.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/ExtensionTrustPolicy.kt) | API 版本范围、可信签名者、公钥、能力白名单、大小和 SHA-256 校验 |
| 成对客户端自动化总闸 | [PairedAutomationPolicy.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/PairedAutomationPolicy.kt) | Runtime 总开关、高权限模式、用户同意、无障碍服务 |
| 手势请求约束 | [GestureRequestPolicy.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/GestureRequestPolicy.kt) | 默认 350ms；外部时长限制 80–2000ms |
| AI 工具输入 Schema | [AiToolSchemas.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/AiToolSchemas.kt) | 模型可以提交的工具参数结构；不等同于执行授权 |
| AI 工具执行层 | [AiToolRuntime.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/AiToolRuntime.kt)、[AiRuntimeContext.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/AiRuntimeContext.kt) | 工具执行与运行时上下文 |
| 原生能力注册/调用 | [CapabilityHub.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/CapabilityHub.kt)、[NativeCapabilityBus.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/NativeCapabilityBus.kt) | 能力注册、发现、授权、调用和结果边界 |

### 端口、超时、并发和运行时常量

| 要找什么 | 文件 | 当前可见值/用途 |
|---|---|---|
| Android 本地命令桥端口 | [BridgeServer.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/BridgeServer.kt) | 源码常量 PORT = 18766；绑定 127.0.0.1；最多 4 个并发客户端 |
| DSH 视频端口 | [cordis.patch.yml](../dsh-plugin/cordis.patch.yml) | videoPort = 18765 |
| DSH 命令端口 | [cordis.patch.yml](../dsh-plugin/cordis.patch.yml) | commandPort = 18766 |
| DSH 帧端口 | [cordis.patch.yml](../dsh-plugin/cordis.patch.yml) | framePort = 18767 |
| DSH 命令超时 | [cordis.patch.yml](../dsh-plugin/cordis.patch.yml) | commandTimeoutMs = 5000 |
| 配对 Token | [PairingStore.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/PairingStore.kt) | 配对凭据生成、读取和校验 |
| 屏幕采集生命周期 | [ProjectionService.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/ProjectionService.kt)、[FrameSnapshotBridge.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/FrameSnapshotBridge.kt) | MediaProjection 和帧快照桥接 |
| 语音输出 | [VoiceOutputEngine.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/VoiceOutputEngine.kt)、[VoiceOutputAdapter.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/VoiceOutputAdapter.kt) | Android TextToSpeech 初始化、状态与调用 |
| 外观/主题运行时逻辑 | [FaarAppearance.kt](../android-runtime/app/src/main/java/dev/feiyu/faar/FaarAppearance.kt) | 应用外观与主题行为 |

### DSH 插件、Node 和打包

| 要找什么 | 文件 | 关键内容 |
|---|---|---|
| 插件名、版本、入口、Node 要求 | [package.json](../dsh-plugin/package.json) | name、version、main、exports、files、engines |
| 插件依赖与测试命令 | [package.json](../dsh-plugin/package.json) | dependencies、scripts |
| DSH 注入配置 | [cordis.patch.yml](../dsh-plugin/cordis.patch.yml) | 插件 ID、名称、token 和端口默认值 |
| 插件注册逻辑 | [index.js](../dsh-plugin/index.js) | DSH 工具与服务注册 |
| 本地客户端协议 | [faar-local-client.mjs](../dsh-plugin/faar-local-client.mjs) | 插件与 FAAR 的本地连接 |
| 蓝牙研究参数/逻辑 | [research-engine.mjs](../dsh-plugin/bluetooth/research-engine.mjs)、[toolchain.mjs](../dsh-plugin/bluetooth/toolchain.mjs) | 蓝牙分析与工具链实现 |

### CI、依赖管理、发布和仓库配置

| 要找什么 | 文件 | 关键内容 |
|---|---|---|
| Buildkite Android 流水线 | [.buildkite/pipeline.yml](../.buildkite/pipeline.yml) | 单测、Lint、APK 构建、APK/SHA256SUMS/BUILD-INFO 和报告上传 |
| Buildkite 容器环境 | [.buildkite/Dockerfile.android](../.buildkite/Dockerfile.android) | Ubuntu、JDK、Android SDK/Build Tools 版本 |
| GitHub Actions 实际工作流 | [.github/workflows/dsh-plugin.yml](../.github/workflows/dsh-plugin.yml) | DSH 插件验证、打包、Artifact 上传和 Release 更新 |
| 工作流参考副本 | [workflows/dsh-plugin.yml](../workflows/dsh-plugin.yml) | 仓库内参考 YAML；GitHub Actions 不执行此目录下普通 YAML |
| Dependabot 策略 | [.github/dependabot.yml](../.github/dependabot.yml) | Gradle/GitHub Actions 检查周期、时间、标签、PR 数量上限 |
| Git 忽略规则 | [.gitignore](../.gitignore) | node_modules、tgz、log、.env、系统文件 |
| APK 历史构建元数据 | [release/manifest.json](../release/manifest.json)、[release/INDEX.md](../release/INDEX.md) | Buildkite 构建编号、Artifact 查询记录、归档分组 |
| 历史产物溯源规则 | [release/TRACEABILITY.md](../release/TRACEABILITY.md) | 产物身份核验、证据边界和下载限制 |
| 仓库分支/配置治理 | [REPOSITORY-ORGANIZATION.md](REPOSITORY-ORGANIZATION.md) | 分支分类、配置用途登记与变更治理 |

## 二、应用内设置在哪里

不是所有开关都能在仓库中找到一个固定 YAML。部分设置由用户在 FAAR App 内修改，并写入 Android 私有 SharedPreferences；敏感凭据则由 Store 调用 Android Keystore 加密保存。

已核实的设置入口示例：
- `AndroidDeviceAdapter.kt` 使用 `faar_settings`，并读取 `runtime_master_enabled`。
- Provider API Key 由 `AiProviderStore.kt` 管理。
- MCP 连接器配置由 `McpConnectorStore.kt` 管理，Token 复用加密存储。
- 配对凭据由 `PairingStore.kt` 管理。

查找其他设置时，从对应界面的 Activity 出发，追踪它调用的 Store、SharedPreferences 和 Policy。不要把运行时用户配置误认为 Git 仓库里的默认配置。

## 三、快速全文搜索

| 想找什么 | 搜索关键词 |
|---|---|
| 配置文件 | `gradle.properties`、`*.yml`、`*.yaml`、`*.xml`、`package.json` |
| 端口/网络/超时 | `PORT`、`port`、`timeout`、`InetSocketAddress`、`validateEndpoint` |
| 应用内开关 | `SharedPreferences`、`getBoolean`、`putBoolean`、`runtime_master_enabled` |
| 权限和授权 | `uses-permission`、`Permission`、`Policy`、`Consent`、`Approval` |
| AI 模型 | `Provider`、`modelId`、`apiKey`、`modelsEndpoint` |
| 外部连接 | `McpConnector`、`endpoint`、`Bearer` |
| CI 和构建 | `gradlew`、`sdkmanager`、`buildkite-agent`、`upload-artifact` |
| 测试 | `src/test`、`src/androidTest`、`run-local-validation`、`run-emulator-smoke` |

## 四、配置修改原则

1. 先从本索引找到配置入口，再阅读该文件上下文，不要只凭文件名猜用途。
2. 安全边界要同时检查 Policy、调用入口和测试；修改 UI 或 JSON Schema 不等于放宽/收紧了实际执行权限。
3. 密钥、Token、个人设备凭据不写入 Git；检查 `.gitignore` 和对应 Store。
4. 修改端口时，同时核对客户端、服务端和 DSH 默认配置，避免端口不一致。
5. 修改构建版本时，同时检查 Gradle Wrapper、Android Gradle Plugin、Kotlin 插件和 CI 镜像兼容性。
6. 只有经过验证的值才标为当前生效配置；未验证的设计或规划不能当作已启用配置。

## 五、总入口

- [仓库完整文件索引](REPOSITORY-INDEX.md)
- [项目总说明](../README.md)
- [功能实现状态](../IMPLEMENTATION_STATUS.md)
- [系统架构](../FAAR_SYSTEM_MAP.md)
