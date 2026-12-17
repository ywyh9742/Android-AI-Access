# Feiyu-Android-Agent-Runtime (FAAR)

FAAR is an Android-native runtime for AI agents. It exposes a bounded set of permission-aware device capabilities through an on-device app and a paired local DSH bridge.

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

FAAR（Feiyu-Android-Agent-Runtime）是一个面向 AI 智能体的 Android 原生运行时。它通过设备端应用和配对的本地 DSH 桥接服务，向 AI 提供一组受权限控制、范围受限的设备能力。

## 项目结构

- `android-runtime/` — Android 应用，包含原生能力总线、MediaProjection 屏幕采集、无障碍服务、BLE 探索器和本地桥接服务。
- `dsh-plugin/` — 与本地桥接服务配对的 DSH 连接器，提供状态查询、实时画面帧查看、点击和滑动操作。
- `FAAR_SYSTEM_MAP.md` — 系统架构与界面职责边界。
- `NATIVE_CAPABILITY_BUS.md` — 能力注册、实时查看、授权和调用规范。
- `PRODUCT_VISION.md` — 产品方向与差异化设计。
- `IMPLEMENTATION_STATUS.md` — 已实现、部分实现和计划中功能的状态及后续交付顺序。

## 内部能力与外部生态的边界

FAAR 将内置 Android 能力生态与外部 AI 服务及连接器分开管理。内部部分负责 Android 权限、原生适配器、能力发现、受限任务规划、授权、执行和结果证据。外部部分目前包括模型 API（兼容 OpenAI 的接口、Anthropic 和 Gemini）、配对的 DSH 连接器，以及运行在 DSH 主机上的专业蓝牙采集与分析工具。

第三方扩展由用户自行选择。FAAR 目前没有官方认证体系、官方签名者层级或精选插件目录。首次启动协议会说明第三方扩展的风险及用户责任。目前运行时不会在应用内部加载任意第三方可执行代码；在真正具备隔离边界和撤销机制之前，该能力保持关闭。

## 当前已实现的运行时边界

Android AI 聊天支持兼容 OpenAI 的 Chat Completions、Anthropic Messages，以及 Gemini 原生的 generateContent 接口；在所选模型支持的情况下，也支持对应的工具调用和图像载荷格式。不支持工具调用的接口会退回普通聊天模式。

这里使用的是 **FAAR 固定白名单工具集**，并不代表支持任意代码执行，也不是通用的自然语言自动操作引擎。

目前向模型开放的工具包括：

- 在单独的一次性确认后，读取设备诊断信息或用户采集的 BLE 会话数据；确认内容会明确列出将发送给所配置 AI 服务商的字段或样本。
- 读取当前屏幕采集会话的状态。
- 在每次读取前经过确认后，读取受限的无障碍 UI 树快照；可编辑字段和密码字段会被隐藏。
- 在相应 FAAR 权限开关开启时，请求启动应用或打开受支持的 Android 设置页面；每次操作都需要确认。
- 只有当用户在当前对话中提供了准确坐标时，才能请求点击或滑动；每次操作都需要确认，并且必须通过 Android 无障碍权限控制。

DSH 插件另行提供经过认证的实时 H.264 状态与画面帧查看，以及配对后的点击和滑动操作。配对自动化默认关闭，必须由用户在 FAAR 中明确开启。DSH 手势受这一会话级授权控制；与应用内 AI 工具不同，DSH 不会对每一个手势单独弹出确认框。DSH 传输层会限制连接建立时间和未完成命令数量。

## BLE 与原生能力状态

目前，BLE 扫描、连接、GATT 枚举、特征读取和通知订阅，均需要用户在 BLE Explorer 界面中主动发起。AI 可以分析由此产生的、范围受限的 UUID、属性和样本快照，但**目前还不能自行发起 BLE 扫描、连接、读取或订阅**。尚未实现 GATT 特征写入或厂商自定义命令。

原生能力总线目前注册了设备状态、无障碍/屏幕会话和 BLE 会话适配器。文档选择器、Android 分享接收与发送、通知访问、通用应用 Intent 分发、传感器适配器和第三方插件加载仍未完成。文档中存在能力描述或路线图，并不代表对应适配器或界面流程已经可以实际使用。

Android 手机上的文件导入应使用系统文件选择器和 Android Share Intent，而不是桌面端的拖放交互。在权限、预览和数据外发确认流程完成之前，不应将这些导入方式宣传为已实现功能。

## 构建与验证

Android 工作流会运行 JVM 单元测试、Android Lint、Android 16 模拟器 UI 冒烟测试，并上传 Debug APK。模拟器测试成功不能代替真实设备测试；MediaProjection、BLE 硬件、厂商电源管理、音频路由、跨进程 DSH/proot 连接和端到端控制仍需在实际设备上验证。

DSH 插件工作流会运行 Node 传输层及插件测试、打包插件，并上传 `.tgz` 文件。使用该插件还需要单独安装并完成配对的 FAAR Android 应用。

## 安全与运行限制

- 本地桥接服务只监听 loopback（本机回环地址），不作为局域网服务使用。
- 配对使用每次安装随机生成的令牌，请妥善保密。
- 屏幕采集需要 Android 系统明确授予 MediaProjection 权限。
- 无障碍手势需要启用 Android AccessibilityService，并通过 FAAR 对应的授权开关。
- AI 模型 API 密钥使用 Android Keystore 支持的加密方式保存在本地。
- 远程模型接口必须使用 HTTPS；系统会拒绝重定向，避免凭据被转发到其他来源。
- FAAR 不会绕过 Android 权限、设备配对、加密、应用沙箱或厂商限制。
- AI 对设备协议生成的解释，在经过独立验证前都只能视为推测。

FAAR 目前属于工程/调试版本，尚不是 Google Play 商店正式发行版。
