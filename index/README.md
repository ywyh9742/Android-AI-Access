# Android AI Access

> 仓库总入口。当前目录结构以 GitHub `main` 实际路径为准；不把历史路径或规划路径当作现存目录。

> **项目入口：先看这里。** Android AI Access 是将 Android 原生能力通过受控接口提供给 AI 使用的 Android 项目。本文档是仓库导航；功能是否完成，以实现状态文档和实际测试证据为准。

> **AI 首次进入仓库：先读 [AGENTS.md](AGENTS.md)。** 项目概览、文件定位和开发规则分别见 [索引/说明](history/index/overview/project-overview.md)、[索引/导航](history/index/navigation/master-index.md)、[索引/规范](history/index/standards/development-rules.md)。

## 快速导航

| 想了解什么 | 直接打开 |
|---|---|
| 项目功能完成到哪里 | [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) |
| 系统架构与模块关系 | [ANDROID_AI_ACCESS_SYSTEM_MAP.md](ANDROID_AI_ACCESS_SYSTEM_MAP.md) |
| 产品定位与规划 | [PRODUCT_VISION.md](PRODUCT_VISION.md) |
| Android 应用源码与说明 | [development/android/](../development/android/) |
| 历史 APK、构建编号和下载查询 | [release/INDEX.md](release/INDEX.md) |
| 仓库目录与管理规则 | [history/docs/REPOSITORY-ORGANIZATION.md](history/docs/REPOSITORY-ORGANIZATION.md) |
| **全部文件与完整导航（无上下文入口）** | [history/docs/REPOSITORY-INDEX.md](history/docs/REPOSITORY-INDEX.md) |
| **所有配置速查（含运行时设置）** | [history/docs/CONFIGURATION-INDEX.md](history/docs/CONFIGURATION-INDEX.md) |

## 三条快速识别规则

- **项目名称：** Android AI Access，全称 Android AI Access。
- **核心方向：** Android 原生能力 → Android AI Access 能力接口 → AI；
- **状态判断：** 设计文档不等于功能已实现；以实现状态和可复核测试结果为准。

---


Android AI Access brings selected Android-native capabilities directly into AI workflows. Through an Android application, AI can understand and use supported device functions—such as screen context, accessibility information, Bluetooth and other system capabilities—subject to Android permissions and Android AI Access's own authorization controls. The product is about connecting Android capabilities to AI; it is not built around any particular automation platform or external runtime.

## AI-led development

Android AI Access is built entirely with AI as the primary development executor. AI carries out the product and architecture design, code implementation, interface development and documentation. The project maintainer sets goals, provides requirements and feedback, reviews the results and makes the final decisions. AI-generated code and documentation should not be taken as proof that every feature has been fully tested; implementation status and verified test results are documented separately.

## Project structure

The current top-level areas are `development/` (the complete Android application project), `config/` (build and repository configuration), `experiments/` (research and experimental designs), `fixes/` (engineering audits and reliability/fix records), `index/` (project navigation and status documents), `insurance/` (preserved artifacts and integrity/third-party records), `release/` (build lookup records and release manifests), `tools/` (standalone developer utilities, when present), and `trash/` (reserved holding area; contents are not assumed disposable).

The complete Android application project is located at `development/android/`. Its source, resources, Gradle project files, tests and local validation runner belong together. `config/` contains repository/build configuration, not the application itself. Do not infer other paths from older documentation; verify them against the current Git tree.

## Product architecture

Android AI Access is organized around two essential parts:

- **Android capability layer:** adapts selected Android system and device functions into well-defined capabilities, while enforcing platform permissions, user consent and execution boundaries.
- **AI layer:** connects to supported model providers so AI can understand context, plan tasks and invoke the capabilities exposed by the Android layer.

The key relationship is Android capabilities → Android AI Access capability interfaces → AI. External automation platforms are not a product layer or a product direction. Repository utilities and compatibility connectors do not change this architecture.

Third-party extensions are user-selected; Android AI Access does not run an official certification program, official signer hierarchy or curated catalogue. The first-launch agreement discloses third-party risks and user responsibility. The current runtime does not load arbitrary third-party executable code inside the app: that remains disabled until a genuine isolation boundary and revocation path exist.

## Implemented runtime boundary

The Android AI chat supports OpenAI-compatible Chat Completions, Anthropic Messages and native Gemini generateContent, including provider-specific tool calling and image payload formats where supported by the selected model. Unsupported tool endpoints fall back to ordinary chat. This is a **fixed allowlist of Android AI Access tools**, not arbitrary code execution or a general-purpose natural-language action engine.

Currently exposed model tools:
- Read device diagnostics or user-collected BLE session data only after a separate, one-time confirmation that identifies the fields/samples sent to the configured AI provider.
- Read the active screen-capture session state.
- Read a bounded accessibility UI-tree snapshot after per-read confirmation, with editable and password fields redacted.
- Request app launch or supported Android Settings pages when the relevant Android AI Access gates are enabled; each operation requires confirmation.
- Request tap/swipe only when the user supplied the exact coordinates in the current conversation; each operation requires confirmation and the Android accessibility gates.

The Android application exposes its own native capability interfaces to the configured AI model. Repository compatibility code for older external integrations is maintained separately and does not form part of Android AI Access's product architecture or development direction.

## BLE and native capability status

BLE discovery, connection, GATT enumeration, characteristic reads and notification subscriptions are currently initiated by the user in the BLE Explorer UI. The AI can analyze the resulting bounded UUID/property/sample snapshot, but **cannot yet initiate BLE scanning, connection, reads or subscriptions itself**. No GATT characteristic writes or vendor commands are implemented.

The native capability bus currently registers device-state, accessibility/screen-session and BLE-session adapters. Document-provider selection, Android share receive/send, notification access, generic app-intent dispatch, sensor adapters, and third-party plugin loading remain incomplete. Capability descriptors or roadmap documents do not imply an operational adapter or UI flow.

Android mobile intake should use system file selection and Android Share Intent rather than desktop-style drag and drop. These intake paths must not be advertised as implemented until their permission, preview and data-egress confirmation flows are present.

## Build and validation

The Android workflow runs JVM unit tests, Android lint, an Android 16 emulator UI smoke test and uploads a debug APK. Emulator success does not replace physical-device testing for MediaProjection, BLE hardware, OEM power management, audio routing, cross-process local capability-bridge connectivity or end-to-end control.

The repository also contains connector-specific build and test workflows for compatibility and development. They are separate from the core Android application and do not represent a product feature direction.

## Security and operating limits

- Local bridge listeners bind to loopback; they are not intended as LAN services.
- Pairing uses a per-installation random token. Keep it private.
- Screen capture requires Android's explicit MediaProjection consent.
- Accessibility gestures require the Android AccessibilityService and the relevant Android AI Access authorization gates.
- AI model API keys are stored locally using Android Keystore-backed encryption.
- Remote model endpoints must use HTTPS; redirects are rejected to avoid forwarding credentials to another origin.
- Android AI Access does not bypass Android permissions, device pairing, encryption, application sandboxing or manufacturer restrictions.
- AI-generated protocol interpretations are hypotheses until independently verified.

Android AI Access is currently an engineering/debug build, not a Play Store release.


---

# 中文说明

Android AI Access（Android AI Access）的核心定位，是**把 Android 的部分原生功能接入 AI，让 AI 能够在明确授权和安全边界内理解、调用这些能力**。例如屏幕信息、无障碍界面、蓝牙和其他系统功能，都可以通过 Android AI Access 统一的能力接口提供给 AI。项目关注的是 Android 原生能力与 AI 之间的连接，不围绕某一种自动化平台或外部运行环境展开。

## AI 主导开发

**Android AI Access 是一款完全由 AI 承担开发工作的应用。** 从产品与架构设计、代码编写、界面实现，到技术文档整理，均由 AI 作为主要开发执行者完成。项目维护者负责提出目标和需求、提供反馈、审阅开发结果，并决定项目方向与功能取舍。

这并不意味着所有功能都已完成或通过验证。AI 生成的代码仍需经过测试；实际完成情况以项目中的功能状态说明和可核实的测试结果为准。

## 项目结构

- `development/android/`：完整 Android 应用开发工程，包含源码、资源、Gradle 构建文件、测试及本地验证脚本。
- ``：仓库中保留的连接器代码，用于开发联调和兼容性维护；它不代表 Android AI Access 的产品方向，也不属于核心功能定位。
- `ANDROID_AI_ACCESS_SYSTEM_MAP.md`：系统架构及各界面的职责边界。
- `NATIVE_CAPABILITY_BUS.md`：原生能力的注册、状态查看、授权与调用规范。
- `PRODUCT_VISION.md`：产品规划与差异化方向。
- `IMPLEMENTATION_STATUS.md`：功能实现状态、未完成事项及后续开发顺序。

## 产品架构

Android AI Access 围绕两个核心部分构建：

- **Android 原生能力层**：将系统和设备功能封装为边界清晰的能力接口，并负责 Android 权限、用户授权和操作执行约束。
- **AI 层**：连接受支持的模型服务，使 AI 能够理解设备上下文、规划任务，并调用 Android 能力层开放的功能。

整体关系是：**Android 原生能力 → Android AI Access 统一能力接口 → AI**。外部自动化平台不属于产品架构层，也不是产品发展方向。仓库中为开发联调或兼容性保留的工具和连接器，不改变这一定位。

第三方扩展由用户自行选择。Android AI Access 目前尚未建立官方认证体系、官方签名者等级或精选插件目录。首次启动时会说明第三方扩展的风险及用户责任。现阶段，应用不会在内部加载任意第三方可执行代码；在具备可靠的隔离机制和撤销能力之前，这项功能不会开放。

## 当前已实现的 AI 能力与操作边界

Android AI 聊天目前支持 OpenAI 兼容的 Chat Completions、Anthropic Messages，以及 Gemini 原生的 generateContent 接口。所选模型支持时，还可使用对应的工具调用和图像输入格式；不支持工具调用的接口则使用普通聊天模式。

**AI 只能调用 Android AI Access 明确开放的固定工具集**，不能任意执行代码，也不能仅凭自然语言就不受限制地操控设备。

目前向模型开放的工具包括：

- 在单独确认后，读取设备诊断信息或用户已采集的 BLE 会话数据。确认时会列明将发送给所配置 AI 服务商的数据字段或样本。
- 查看当前屏幕采集会话的状态。
- 每次经用户确认后，读取范围受限的无障碍界面树信息；可编辑内容和密码字段会被隐藏。
- 在相应 Android AI Access 权限开关已开启的前提下，请求启动应用或打开受支持的 Android 设置页面；每次操作都需要确认。
- 只有在用户于当前对话中提供准确坐标时，才可以请求点击或滑动；每次操作都需要确认，并受 Android 无障碍权限控制。



## BLE 与 Android 原生能力现状

目前，BLE 扫描、设备连接、GATT 枚举、特征读取和通知订阅，都需要用户在 BLE Explorer 界面中主动发起。AI 可以分析采集完成后的 UUID、属性和样本快照，但**暂时不能独立发起 BLE 扫描、连接、读取或订阅**。GATT 特征写入和厂商自定义命令也尚未实现。

原生能力总线目前已注册设备状态、无障碍/屏幕会话和 BLE 会话适配器。以下能力仍在开发或规划中：系统文件选择器、Android 分享接收与发送、通知访问、通用应用 Intent 分发、传感器适配器，以及第三方插件加载。文档中列出某项能力或规划，不代表对应功能已经可以在应用中使用。

Android 手机上的文件导入应通过系统文件选择器或 Android Share Intent 完成，而不是使用桌面端的拖放方式。在权限申请、内容预览和数据外发确认流程完善之前，不会将这些导入能力标记为已完成。

## 构建与测试

Android 工作流包含 JVM 单元测试、Android Lint、Android 16 模拟器界面冒烟测试，并会上传 Debug APK。模拟器测试不能代替真实设备验证。MediaProjection、BLE 硬件、厂商电源管理、音频路由、跨进程本机能力桥接通信及完整设备控制流程，仍需在实际设备上测试。

仓库还包含少量连接器相关的构建与测试流程，用于开发联调和兼容性维护。这些流程独立于核心 Android 应用，不代表产品功能方向。

## 安全机制与使用限制

- 本地桥接服务仅监听 loopback（本机回环地址），不作为局域网服务开放。
- 设备配对使用每次安装时随机生成的令牌，请勿向他人泄露。
- 屏幕采集必须经过 Android 系统的 MediaProjection 授权。
- 无障碍操作必须启用 Android AccessibilityService，并通过 Android AI Access 对应的权限控制。
- AI 模型 API 密钥使用 Android Keystore 提供的加密能力保存在本地。
- 远程模型接口必须使用 HTTPS；系统会拒绝 HTTP 重定向，避免凭据被转发到其他来源。
- Android AI Access 不会绕过 Android 权限、设备配对、加密机制、应用沙箱或厂商限制。
- AI 对设备通信协议的分析结果，在得到独立验证之前都只能视为推测，不能直接当作已确认的设备能力。

Android AI Access 目前仍是工程调试版本，尚未作为正式应用发布到 Google Play。

## Repository management

The current repository uses `config/`, `experiments/`, `fixes/`, `index/`, `insurance/`, `release/`, and `trash/` as its top-level management areas. `main` remains the only permanent development trunk. See [history/docs/REPOSITORY-ORGANIZATION.md](history/docs/REPOSITORY-ORGANIZATION.md) for branch naming, release tags, and history-preservation rules.
