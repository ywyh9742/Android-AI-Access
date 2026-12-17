# Feiyu-Android-Agent-Runtime (FAAR)

FAAR is an Android-native runtime for AI agents. It exposes a bounded set of permission-aware device capabilities through an on-device app and a paired local DSH bridge.

## AI-led development

FAAR is built entirely with AI as the primary development executor. AI carries out the product and architecture design, code implementation, interface development and documentation. The project maintainer sets goals, provides requirements and feedback, reviews the results and makes the final decisions. AI-generated code and documentation should not be taken as proof that every feature has been fully tested; implementation status and verified test results are documented separately.

## Project structure

- `android-runtime/` — Android application, native capability bus, MediaProjection capture, accessibility service, BLE explorer and local bridge.
- `dsh-plugin/` — DSH connector for the paired local bridge: status, live-frame inspection, tap and swipe.
- `FAAR_SYSTEM_MAP.md` — system architecture and UI ownership boundaries.
- `NATIVE_CAPABILITY_BUS.md` — capability registration, live inspection, approval and invocation contract.
- `PRODUCT_VISION.md` — product direction and proposed differentiators.
- `IMPLEMENTATION_STATUS.md` — explicit implemented/partial/planned feature status and next delivery order.

## Internal and external ecosystem boundary

FAAR separates its built-in Android capability ecosystem from external AI providers and connectors. The internal side owns Android permissions, native adapters, capability discovery, bounded task planning, approval, execution and evidence. The external side currently includes provider APIs (OpenAI-compatible, Anthropic and Gemini), the paired DSH connector, and specialist Bluetooth capture-analysis tools running on the DSH host.

Third-party extensions are user-selected; FAAR does not run an official certification program, official signer hierarchy or curated catalogue. The first-launch agreement discloses third-party risks and user responsibility. The current runtime does not load arbitrary third-party executable code inside the app: that remains disabled until a genuine isolation boundary and revocation path exist.

## Implemented runtime boundary

The Android AI chat supports OpenAI-compatible Chat Completions, Anthropic Messages and native Gemini generateContent, including provider-specific tool calling and image payload formats where supported by the selected model. Unsupported tool endpoints fall back to ordinary chat. This is a **fixed allowlist of FAAR tools**, not arbitrary code execution or a general-purpose natural-language action engine.

Currently exposed model tools:
- Read device diagnostics or user-collected BLE session data only after a separate, one-time confirmation that identifies the fields/samples sent to the configured AI provider.
- Read the active screen-capture session state.
- Read a bounded accessibility UI-tree snapshot after per-read confirmation, with editable and password fields redacted.
- Request app launch or supported Android Settings pages when the relevant FAAR gates are enabled; each operation requires confirmation.
- Request tap/swipe only when the user supplied the exact coordinates in the current conversation; each operation requires confirmation and the Android accessibility gates.

The DSH plugin separately exposes authenticated live H.264 status/frame inspection and paired tap/swipe. Paired automation is disabled by default and must be explicitly enabled in FAAR. DSH gestures are gated by this session-wide consent; unlike in-app AI tools, they do not show a confirmation dialog for every individual gesture. The DSH transport bounds connection setup time and outstanding commands.

## BLE and native capability status

BLE discovery, connection, GATT enumeration, characteristic reads and notification subscriptions are currently initiated by the user in the BLE Explorer UI. The AI can analyze the resulting bounded UUID/property/sample snapshot, but **cannot yet initiate BLE scanning, connection, reads or subscriptions itself**. No GATT characteristic writes or vendor commands are implemented.

The native capability bus currently registers device-state, accessibility/screen-session and BLE-session adapters. Document-provider selection, Android share receive/send, notification access, generic app-intent dispatch, sensor adapters, and third-party plugin loading remain incomplete. Capability descriptors or roadmap documents do not imply an operational adapter or UI flow.

Android mobile intake should use system file selection and Android Share Intent rather than desktop-style drag and drop. These intake paths must not be advertised as implemented until their permission, preview and data-egress confirmation flows are present.

## Build and validation

The Android workflow runs JVM unit tests, Android lint, an Android 16 emulator UI smoke test and uploads a debug APK. Emulator success does not replace physical-device testing for MediaProjection, BLE hardware, OEM power management, audio routing, cross-process DSH/proot connectivity or end-to-end control.

The DSH plugin workflow runs Node transport/plugin tests, packages the plugin and uploads a `.tgz` artifact. It requires a separately installed and paired FAAR Android app.

## Security and operating limits

- Local bridge listeners bind to loopback; they are not intended as LAN services.
- Pairing uses a per-installation random token. Keep it private.
- Screen capture requires Android's explicit MediaProjection consent.
- Accessibility gestures require the Android AccessibilityService and the relevant FAAR authorization gates.
- AI model API keys are stored locally using Android Keystore-backed encryption.
- Remote model endpoints must use HTTPS; redirects are rejected to avoid forwarding credentials to another origin.
- FAAR does not bypass Android permissions, device pairing, encryption, application sandboxing or manufacturer restrictions.
- AI-generated protocol interpretations are hypotheses until independently verified.

FAAR is currently an engineering/debug build, not a Play Store release.


---

# 中文说明

FAAR（Feiyu-Android-Agent-Runtime）是一套面向 AI 智能体的 Android 原生运行环境。它通过安装在设备上的应用，以及与之配对的本地 DSH 桥接服务，为 AI 提供一组有明确权限边界的设备能力。

## AI 主导开发

**FAAR 是一款完全由 AI 承担开发工作的应用。** 从产品与架构设计、代码编写、界面实现，到技术文档整理，均由 AI 作为主要开发执行者完成。项目维护者负责提出目标和需求、提供反馈、审阅开发结果，并决定项目方向与功能取舍。

这并不意味着所有功能都已完成或通过验证。AI 生成的代码仍需经过测试；实际完成情况以项目中的功能状态说明和可核实的测试结果为准。

## 项目结构

- `android-runtime/`：Android 应用主体，包含原生能力总线、屏幕采集（MediaProjection）、无障碍服务、BLE 探索器和本地桥接服务。
- `dsh-plugin/`：连接本地桥接服务的 DSH 插件，提供状态查询、实时画面帧查看、点击和滑动操作。
- `FAAR_SYSTEM_MAP.md`：系统架构及各界面的职责边界。
- `NATIVE_CAPABILITY_BUS.md`：原生能力的注册、状态查看、授权与调用规范。
- `PRODUCT_VISION.md`：产品规划与差异化方向。
- `IMPLEMENTATION_STATUS.md`：功能实现状态、未完成事项及后续开发顺序。

## 内部能力与外部生态

FAAR 将 Android 内置能力与外部 AI 服务、连接器分层管理。

- **内部能力**负责 Android 权限管理、原生功能适配、能力发现、任务规划、操作授权、执行及结果记录。
- **外部生态**目前包括 OpenAI 兼容接口、Anthropic 和 Gemini 模型服务、配对的 DSH 插件，以及运行在 DSH 主机上的蓝牙数据采集与分析工具。

第三方扩展由用户自行选择。FAAR 目前尚未建立官方认证体系、官方签名者等级或精选插件目录。首次启动时会说明第三方扩展的风险及用户责任。现阶段，应用不会在内部加载任意第三方可执行代码；在具备可靠的隔离机制和撤销能力之前，这项功能不会开放。

## 当前已实现的 AI 能力与操作边界

Android AI 聊天目前支持 OpenAI 兼容的 Chat Completions、Anthropic Messages，以及 Gemini 原生的 generateContent 接口。所选模型支持时，还可使用对应的工具调用和图像输入格式；不支持工具调用的接口则使用普通聊天模式。

**AI 只能调用 FAAR 明确开放的固定工具集**，不能任意执行代码，也不能仅凭自然语言就不受限制地操控设备。

目前向模型开放的工具包括：

- 在单独确认后，读取设备诊断信息或用户已采集的 BLE 会话数据。确认时会列明将发送给所配置 AI 服务商的数据字段或样本。
- 查看当前屏幕采集会话的状态。
- 每次经用户确认后，读取范围受限的无障碍界面树信息；可编辑内容和密码字段会被隐藏。
- 在相应 FAAR 权限开关已开启的前提下，请求启动应用或打开受支持的 Android 设置页面；每次操作都需要确认。
- 只有在用户于当前对话中提供准确坐标时，才可以请求点击或滑动；每次操作都需要确认，并受 Android 无障碍权限控制。

DSH 插件还提供经过身份验证的实时 H.264 状态与画面帧查看，以及配对后的点击和滑动操作。配对自动化默认关闭，必须由用户在 FAAR 中主动开启。DSH 手势采用会话级授权，不会像应用内 AI 工具那样对每一次手势都单独弹出确认框。DSH 传输层同时限制连接建立时间和未完成命令的数量。

## BLE 与 Android 原生能力现状

目前，BLE 扫描、设备连接、GATT 枚举、特征读取和通知订阅，都需要用户在 BLE Explorer 界面中主动发起。AI 可以分析采集完成后的 UUID、属性和样本快照，但**暂时不能独立发起 BLE 扫描、连接、读取或订阅**。GATT 特征写入和厂商自定义命令也尚未实现。

原生能力总线目前已注册设备状态、无障碍/屏幕会话和 BLE 会话适配器。以下能力仍在开发或规划中：系统文件选择器、Android 分享接收与发送、通知访问、通用应用 Intent 分发、传感器适配器，以及第三方插件加载。文档中列出某项能力或规划，不代表对应功能已经可以在应用中使用。

Android 手机上的文件导入应通过系统文件选择器或 Android Share Intent 完成，而不是使用桌面端的拖放方式。在权限申请、内容预览和数据外发确认流程完善之前，不会将这些导入能力标记为已完成。

## 构建与测试

Android 工作流包含 JVM 单元测试、Android Lint、Android 16 模拟器界面冒烟测试，并会上传 Debug APK。模拟器测试不能代替真实设备验证。MediaProjection、BLE 硬件、厂商电源管理、音频路由、跨进程 DSH/proot 通信及完整设备控制流程，仍需在实际设备上测试。

DSH 插件工作流会运行 Node.js 传输层和插件测试、打包插件，并上传 `.tgz` 安装包。使用该插件还需要单独安装并完成配对的 FAAR Android 应用。

## 安全机制与使用限制

- 本地桥接服务仅监听 loopback（本机回环地址），不作为局域网服务开放。
- 设备配对使用每次安装时随机生成的令牌，请勿向他人泄露。
- 屏幕采集必须经过 Android 系统的 MediaProjection 授权。
- 无障碍操作必须启用 Android AccessibilityService，并通过 FAAR 对应的权限控制。
- AI 模型 API 密钥使用 Android Keystore 提供的加密能力保存在本地。
- 远程模型接口必须使用 HTTPS；系统会拒绝 HTTP 重定向，避免凭据被转发到其他来源。
- FAAR 不会绕过 Android 权限、设备配对、加密机制、应用沙箱或厂商限制。
- AI 对设备通信协议的分析结果，在得到独立验证之前都只能视为推测，不能直接当作已确认的设备能力。

FAAR 目前仍是工程调试版本，尚未作为正式应用发布到 Google Play。
