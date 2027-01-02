# Android AI Access

> 0.0.23 内部测试源码：基于 0.0.22，修正屏幕截图视觉工具的开放资格，不再以模型名称白名单作为工具注册门槛；实际图片能力仍取决于服务商端点是否接受图像请求。Run 53248183039 的桥接/JVM/Lint/Instrumentation APK 编译/Debug APK 构建与 Debug/Test 签名验证通过；真实模型图片请求、模拟器和 Redmi K80 实机尚未验证。详见 [0.0.23 测试记录](../../fixes/0.0.23_TEST_RECORD.md)。

工程目录结构与源码/测试分类见 [STRUCTURE.md](STRUCTURE.md)。

Independent Android application that exposes selected Android-native capabilities to AI through permission-controlled interfaces, including device context, screen perception, accessibility and connectivity.

## Implemented
- First-launch agreement gate: users must open the full user agreement, return to the gate, and explicitly accept the current agreement version before entering the dashboard.
- Dashboard for capture and AccessibilityService status, start/stop controls, connection details, and pairing token.
- AI connection center profiles for DeepSeek, Alibaba Cloud Model Studio/Qwen, Zhipu BigModel, Moonshot/Kimi, SiliconFlow, Volcano Ark, Tencent Hunyuan, OpenAI, Anthropic, Gemini, and custom OpenAI-compatible endpoints. Tencent requires a user-supplied OpenAI-compatible endpoint.
- Provider profiles include regional endpoint defaults, model ID fields, official console links, and locally encrypted API-key storage backed by Android Keystore.
- User-approved MediaProjection capture with MediaCodec AVC/H.264 encoding.
- Pairing-token-authenticated H.264 access units over loopback TCP `127.0.0.1:18765`.
- Android MediaCodec decodes the same H.264 stream and exposes the newest pairing-token-authenticated JPEG frame on `127.0.0.1:18767` for compatible external AI clients that explicitly pair with Android AI Access.
- Direct JPEG fallback uses a second, independent ImageReader Surface rather than reusing the H.264 decoder's output Surface; once fallback is active, delayed H.264 decoder frames are ignored so they cannot overwrite current direct-capture frames.
- In-app screen recognition: after MediaProjection is active, AI chat can run one-shot ML Kit Chinese OCR on the newest fresh frame locally; each read requires confirmation and only bounded text—not the screenshot image—is returned to the selected model. The normal H.264 frame path is monitored independently; if frames are missing or stale, the VirtualDisplay is redirected to the JPEG ImageReader without waiting for codec teardown. Editable/password regions are excluded when Accessibility exposes their bounds; physical display coordinates are scaled to the actual frame dimensions before overlap filtering.
- Authenticated JSON-lines command bridge at `127.0.0.1:18766`, supporting `status`, `tap`, `swipe`, `speak`, `stopSpeech`, `voiceStatus`, and an opt-in, read-only `bluetoothSnapshot` export.
- Per-install random 192-bit pairing token shown in the dashboard and encrypted at rest with Android Keystore AES-GCM; legacy plaintext tokens are migrated in place, and explicit token import can recover from an unusable old Keystore entry.
- Accessibility gestures require explicit Android Settings authorization. The app distinguishes the system-enabled component from a live service binding, checks window-content/gesture service flags, bounds gestures using real display pixels, and redacts editable/password node text from UI snapshots.
- Native Capability Center: a shared capability bus currently registers device-state inspection, accessibility tap/swipe, screen-session status, BLE exploration snapshots, and Android TextToSpeech output. AI tools can request app launch and a small allowlist of Android Settings pages when the required Android AI Access gates are enabled; these are not arbitrary Intent execution. Document-provider and share-receive adapters are not implemented yet.
- Device diagnostics currently report battery level/charging, thermal status, available memory/storage, network transport/validation, and display rotation.
- Built-in AI voice output uses Android TextToSpeech and the system's current audio route, including connected Bluetooth audio devices when Android routes output there. The authenticated loopback command bridge supports `speak`, `stopSpeech`, and `voiceStatus`; remote Agent voice output is disabled by default and requires a separate explicit user opt-in under Settings → AI 操作权限. Speech text is limited to 2,000 characters per request. Voice-engine availability and language packs depend on the device.
- Adapter extensions are grouped by Android integration surfaces; adding a capability bundle does not require changing the bus or existing screen-control internals.
- Permission requirements distinguish runtime grants, special system access, AccessibilityService enablement, and per-session consent; live permission state is authoritative.
- No ADB, root, Shizuku, USB debugging, or developer-options dependency.

## Security and validation
The first-launch agreement is versioned (`4.2.0`) and its acceptance is stored locally; increment the version when the agreement materially changes so users are asked again. The agreement describes the developer/research audience, user authorization duties, AI automation risks, third-party components, privacy, and responsibility boundaries. All three listeners bind to loopback only and require the per-install pairing token before exchanging video, frame, or command data. MediaProjection consent is required for every capture session. Never share the pairing token or expose these ports through a proxy. The AI connection center stores provider settings and API keys locally using encrypted storage. The AI chat and multi-AI collaboration room support direct DeepSeek API access (no DSH plugin/configuration required), OpenAI-compatible providers, Anthropic Messages, and native Google Gemini generateContent. Model discovery uses each provider's native catalog endpoint where supported. A custom OpenAI-compatible profile can use local Ollama at `http://127.0.0.1:11434/v1` without an API key; keyless HTTP is restricted to `localhost`, `127.0.0.1` and `::1`, while remote endpoints require HTTPS and credentials. The chat transport also rejects remote cleartext endpoints before sending provider credentials. Hosted inference is billed by the provider; local inference still requires hardware and a model whose license permits the intended use. Collaboration sessions are checkpointed with AES-GCM and an Android Keystore key. Each provider call is persisted as in-flight before dispatch; interrupted or timed-out calls become unknown outcomes and are never automatically replayed, preventing possible duplicate charges or repeated device actions. Resume only dispatches calls that were not started; check provider usage before manually retrying an unknown outcome. External Connectors support MCP Streamable HTTP with encrypted bearer tokens, HTTPS for remote servers and loopback HTTP for local servers; every tool call requires per-call confirmation and its result is returned to the active model. Provider failures are classified (authentication, malformed request, quota/rate limit, server error, DNS/connect failure and read timeout); Retry-After is surfaced where numeric. Requests with an uncertain outcome are never automatically retried, and echoed credentials are redacted from provider error details. Android AI Access does not download external Agent connectors or install plugins into DSH automatically. Baidu Qianfan and Tencent Hunyuan are marked as platform-specific because authentication and endpoint formats may vary by product/API version. China-mainland users should prefer mainland service endpoints; international providers may be unreachable without supported network access. The active GitHub Actions 0.0.23 workflow runs Python bridge tests, Android JVM unit tests, lint, instrumentation APK compilation, debug APK assembly, Debug/Test signature verification and version-scoped archive checks. Instrumentation APK is compiled but not executed; this run did not perform emulator or physical-device testing. Cross-process client connectivity, MediaProjection capture, BLE peripherals, hardware decoding, Android vendor behavior, audio routing and end-to-end AI control still require physical-device validation. Debug APK is for engineering testing, not Play Store distribution.

Current build validation is defined in `.github/workflows/android-0.0.23-validation.yml`; it runs bridge tests, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebugAndroidTest` and `:app:assembleDebug`, verifies the Debug/Test signature, then archives the version APK, SHA-256 sidecar and exact Android source snapshot when validation succeeds. Emulator and physical-device testing are separate and were not performed in Run 53248183039.


## Debug APK upgrades and pairing migration

The current Buildkite container does not persist a debug signing key between builds, so do not assume APKs from separate builds can be installed as in-place updates. Before uninstalling an older build, copy the 48-character pairing token from the dashboard. After installing the new APK, import it through **迁移旧版本配对密钥** to preserve local-client pairing. Uninstalling also removes app-private provider settings, encrypted API keys, chat history and other local data; record the provider details needed to configure the app again before uninstalling.


## AI runtime context

The AI chat now receives a fresh, compact runtime context with each request:
- Android manufacturer/model/version and current screen-capture/accessibility session state.
- Live registered capability IDs, descriptions, availability, risk levels and permission requirements.
- Read-only device diagnostics exposed by the built-in device adapter (battery, thermal state, memory, app storage and active network transport).

The context is deliberately scoped. After the user explicitly explores BLE, the device name, GATT service/characteristic structure and collected read/notification samples are included for protocol analysis; the raw Bluetooth address is excluded. Personal files, notification contents, clipboard contents, and screen pixels are not silently uploaded. Screen content still requires the existing explicit capture session and bridge flow. The model is instructed to prefer native capabilities, never assume unavailable permissions, and ask for confirmation before risky/control/data-egress operations.

The AI chat now supports fixed, allowlisted tool calling for OpenAI-compatible Chat Completions, Anthropic Messages, and Gemini generateContent endpoints when the provider supports the corresponding protocol. Available tools include device diagnostics, native capability catalog and confirmed read-only invocation, BLE session snapshot, screen-session status, Android TTS status/speak/stop, accessibility status, bounded accessibility UI-tree snapshot, app launch, supported Settings pages, and gated tap/swipe. Unsupported tool-call endpoints fall back to ordinary chat. Gemini images use inlineData; OpenAI-compatible routes use data-URI image_url blocks; Anthropic uses base64 image blocks. Image payloads are locally downscaled and compressed under strict size limits and require one-message egress consent. This is not arbitrary code execution or an unrestricted natural-language action engine. Local-AI control actions are individually confirmed; the model may submit an explicit dependency DAG (up to six fixed Android actions with IDs and dependsOn edges), which Android AI Access validates, previews and individually approves. Paired-Agent tap/swipe instead uses a persistent user-enabled authorization gate and does not request per-gesture confirmation. Tap/swipe from local AI require exact coordinates supplied by the user in the current conversation, and UI-tree bounds do not authorize gestures. Provider compatibility varies; the fallback mode cannot execute tools.


## Bluetooth protocol exploration

The Native panel includes a user-driven BLE explorer. It requests Android's Nearby Devices permissions (or fine-location permission on Android 11 and earlier), scans locally, connects to a selected device, enumerates GATT services/characteristics and their properties, reads characteristics that advertise READ, and can subscribe to standard CCCD notifications/indications. It records a bounded set of recent samples as hex and UTF-8 previews.

The BLE capability is registered in the native capability bus and its current session snapshot includes local protocol triage (SIG UUID hints, access properties and unknown UUID counts). The in-app AI can open the native BLE explorer after per-action confirmation, but the user manually starts each scan/connect/read/notify action. The DSH plugin can retrieve this existing snapshot over the authenticated loopback bridge only after the user enables high-privilege mode and the dedicated paired-agent BLE export permission. The optional DSH-side specialist-first tools can parse user-provided HCI/btsnoop captures with rardex before AI interpretation. Android AI Access also provides a separate loopback-only local MCP companion for APK/DEX and HCI capture analysis without requiring DSH. AI can compare observations and propose protocol hypotheses and further safe sampling. DSH's `faar_bt_native_snapshot` normalizes the Android-collected GATT evidence before returning it to the model; `faar_bt_analyze_capture` runs rardex first and optional tshark second for user-supplied captures. Scanning, connection, GATT enumeration, characteristic reads and notification subscriptions are still initiated by the user in the BLE Explorer UI; AI cannot yet initiate those BLE operations itself. This implementation is read-oriented: it does not write characteristics, send vendor commands, bypass pairing/encryption, or claim access to undocumented device functions. BLE discovery and GATT enumeration are device- and permission-dependent; this does not imply universal control of Bluetooth accessories.


## Explicitly incomplete native capabilities

The following are planned, not operational in this build:
- Android Share Intent receive/send and a reviewable import queue.
- SAF/document picker integration for AI-assisted file inspection.
- AI-assisted BLE workflow: the user initiates scanning and connection in the native UI; AI can interpret the collected, authorized session data. The optional compatibility bridge cannot own a second radio session.
- Notification-listener and sensor adapters.
- Third-party adapter/plugin loading, signature verification and sandbox isolation.
- Full audit coverage for collaboration, plugin and all internal execution paths.

Do not infer support from capability categories or roadmap descriptions. Each item needs an adapter, permission lifecycle, UI entry point, tests and documented failure behavior before being marked implemented.

## Direct model APIs and standalone operation

- The Android app calls model providers directly. DeepSeek is preconfigured with `https://api.deepseek.com` and model `deepseek-flash`; it uses the OpenAI-compatible Chat Completions protocol. No DSH runtime, plugin package, or DSH-side model configuration is required for in-app chat or the multi-AI collaboration room. The DSH bridge remains optional for separate external-agent workflows.
- The same provider registry supports Qwen, GLM, Kimi, SiliconFlow, Volcano Ark, Tencent-compatible endpoints, OpenAI, Anthropic Messages, Gemini generateContent, and custom OpenAI-compatible/local endpoints. API credentials remain encrypted on-device with Android Keystore.
- Hosted inference is not universally free. DeepSeek's hosted API is metered and billed by token usage; a zero-inference-fee option requires running a commercially licensed open-weight model locally or on infrastructure you control, which still has hardware/electricity/hosting costs. Do not describe API access as free just because the model weights have an open license.

## BLE reverse-engineering companion

- Android AI Access's BLE Explorer now offers an explicit handoff to [BlueShark](https://github.com/nphil/BlueShark), a separate Android BLE capture/reverse-engineering companion under the MIT license. The current project does not bundle or copy BlueShark's application code; it checks for package `dev.nphil.blueshark`, offers the upstream project when absent, and stops Android AI Access's current scan/GATT session before launching the companion to avoid competing radio owners.
- BlueShark supports GATT exploration, vendor-app traffic capture, HCI/btsnoop parsing, packet/ATT dissection, user markers, command evidence stages and JSON Evidence Bundle export. Shizuku is optional for privileged snoop capture; availability depends on the Android OEM/build and the user's setup. BlueShark explicitly does not crack proprietary encryption, extract keys, bypass authentication or prove command semantics.
- Export the BlueShark Evidence Bundle JSON and share/open it with Android AI Access. Android AI Access processes schema v1 locally before any model call: advertisement/RSSI, GATT UUIDs/properties, connection facts, event counts, markers, protocol hypotheses, notification specs and tested-command evidence are extracted deterministically. MAC/peer addresses, cipher keys, vendor package identity and build fingerprint are not sent in this summary. Only non-synthetic `DEVICE_TESTED` commands are shown as human-review candidates; Android AI Access never automatically replays them.
- BlueShark is a separate app and has its own permissions, release/signing and privacy surface. Verify the upstream release and license before installing. MIT permits commercial use subject to retaining the license/copyright notice when redistributing its software; Android AI Access's current integration is an optional launcher plus an independently implemented JSON schema reader, not a redistribution of its APK or source.

## Local inference and vendor APK triage

- The custom OpenAI-compatible profile can connect to a local Ollama-compatible server at `http://127.0.0.1:11434/v1` without an API key. Empty keys are allowed only for the custom provider on `localhost` or `127.0.0.1`; remote endpoints remain HTTPS-only and require credentials. Ollama's local OpenAI-compatible API supports chat completions and tool calling, with vision depending on the chosen model/server version.
- Hosted inference is metered. Local inference avoids hosted per-token charges but still consumes device/host compute, storage and electricity. Check each downloaded model's own license before commercial deployment; an inference server's license does not automatically license every model.
- File intake accepts vendor APKs for bounded, read-only DEX string-pool triage. It extracts BLE-related API symbols and UUID literals locally, without loading, installing or executing the APK. This is a quick machine-first index, not full Java decompilation.
- For full source/resource decompilation, use upstream [JADX](https://github.com/skylot/jadx) (Apache-2.0) as an external desktop/CLI specialist. It does not guarantee 100% decompilation and is not bundled into Android AI Access. Exported `.java`, `.kt`, `.smali` and XML files can be imported into Android AI Access for local analysis.
## Optional external tool connectors

- Android AI Access includes a stateless MCP Streamable HTTP client for protocol `2026-07-28`. Configure up to five MCP endpoints in the Plugins & Extensions page; each can expose at most 50 cached tools and Android AI Access exposes at most 40 tools to a model per request.
- Remote endpoints must use HTTPS. Plain HTTP is allowed only for `localhost` or `127.0.0.1`. Optional bearer tokens are stored through the same Android Keystore AES-GCM secret store as model API keys.
- Tool discovery is performed locally by the MCP client and cached. Every remote `tools/call` is shown to the user with the server, tool name and bounded arguments before the request is sent. A declined call is not sent. Tool results and server-provided names/descriptions/schemas are treated as untrusted data.
- MCP tools join the existing OpenAI-compatible, Anthropic and Gemini tool-call schemas. They share the same per-request tool-call cap and failure reporting. The connector does not load third-party code into Android AI Access.
- This first transport supports JSON and request-scoped SSE responses. It does not yet support MCP OAuth authorization flows, server-initiated sampling/elicitation, resource subscriptions, stdio transports, or legacy HTTP+SSE endpoints. Use a trusted MCP server and do not expose an unauthenticated local MCP listener to the network.

## Android package reverse engineering

- The built-in APK intake is a bounded read-only DEX string-pool triage step; it does not claim to be a complete decompiler.
- For deeper static analysis, Androguard 4.1.4 is available as an optional external Python CLI under Apache-2.0. Its source and package are not bundled in the Android APK. The current Android AI Access intake accepts the resulting Java/Kotlin/Smali/XML files for local follow-up.
- JADX is also Apache-2.0 and can be used as an external desktop/CLI decompiler. Neither tool executes the target application. Review the upstream version and dependencies before redistributing an external toolchain.

## Model discovery

- OpenAI-compatible providers expose a `测试连接并获取模型列表` action in their configuration page. Android AI Access requests `GET {baseUrl}/models`, limits the response to 256 KiB and offers returned model IDs for selection.
- This is discovery only: a successful `/models` response does not guarantee that the selected model supports vision, tool calling or the exact request options used by Android AI Access. Anthropic and Gemini keep their protocol-specific request adapters.

## Optional local reverse-engineering bridge
- The optional Python MCP companion runs on loopback and connects from Android AI Access's External Connectors page. It uses Androguard 4.1.4 (Apache-2.0) for bounded APK/DEX metadata, official JADX CLI (Apache-2.0) for local source/resource decompilation, and rardex pinned to a reviewed MIT commit for offline btsnoop analysis.
- AI can list/inspect APKs, request a non-overwriting decompile project, search/read bounded Bluetooth source excerpts, inspect HCI capture info/GATT/timeline/features, and run frame/checksum/command inference for a selected GATT handle and direction.
- rardex is installed without its optional `bleak` extra. Android AI Access does not expose rardex live scan/GATT/ctl commands; it remains an offline parser and never takes ownership of the BLE radio. Captured peer MAC addresses are redacted before model egress.
- The companion is optional and uses a pinned dependency list. Androguard's 4.1.4 PyPI wheel currently has no build provenance; verify the documented SHA-256 before installing. JADX is not bundled into the APK; preserve its upstream NOTICE and bundled dependency notices if redistributing its binary.
- Hosted DeepSeek/Anthropic/Gemini inference remains subject to provider pricing and terms. Local Ollama avoids hosted per-token billing, but each downloaded model has its own license and hardware requirements.

## Machine-first BLE decoding

- Android AI Access locally decodes standard GATT values when UUID and payload length match the Bluetooth SIG format: Battery Level (2A19), Temperature (2A6E), Humidity (2A6F), Heart Rate Measurement (2A37), Body Sensor Location (2A38), and common Device Information strings.
- Unknown/proprietary values remain raw hex observations with UUID and source metadata. Android AI Access does not invent semantics from unknown bytes. AI is only used after the local report is available and the user explicitly approves sending the attachment.
- ChimeraBLE JSONL exports are accepted as passive evidence (bounded to 256 KiB / 512 lines). The parser ignores active/security event types and never invokes cloning, spoofing, MITM or write operations. ChimeraBLE itself is GPL-3.0-or-later and is not bundled; only its public JSONL event format is parsed independently.

## Full local APK analysis bridge (optional)

- The repository now includes `experiments/development-and-testing/androguard-mcp-bridge`, a small MIT-licensed local MCP server. It exposes fixed read-only analysis operations using Androguard 4.1.4 (Apache-2.0) and JADX (Apache-2.0): list APKs, inspect manifest/DEX metadata, decompile to a new project folder, search Bluetooth source symbols, list projects and read bounded source excerpts.
- It binds only to `127.0.0.1:18768`, requires a random bearer token, restricts APK access to a configured Download directory and source reads to generated decompile folders. It never accepts arbitrary shell commands, installs or executes the target APK, and never overwrites an existing decompile project.
- Configure it in Termux/proot, then connect Android AI Access to `http://127.0.0.1:18768/mcp` from Plugins & Extensions. The setup steps and limitations are in `experiments/development-and-testing/androguard-mcp-bridge/README.md`.
- Decompilation can take up to 120 seconds. If interrupted, the bridge preserves partial output and reports `UNKNOWN_OUTCOME`; inspect existing projects before retrying. MCP tool results are returned to the configured model, so use a local model if source excerpts must remain on-device.

## Native voice output

- Android TextToSpeech is registered as a built-in `AUDIO_OUTPUT` capability in `NativeCapabilityRuntime`. AI chat and multi-model collaboration can query `voice_get_status`, request `android_speak`, or request `android_speak_stop`.
- Every audible speak/stop operation obtains a fresh NativeCapabilityBus approval after a one-time user confirmation. Speech text is limited to 2,000 characters and is not stored in the audit log.
- Playback follows Android's current system audio route (speaker, headset or Bluetooth audio device). Android AI Access does not force-route audio or take over call audio. Paired Agent speech remains separately controlled by the existing paired-voice consent switch.
- The system TTS engine is initialized on demand; language and voice quality depend on installed Android TTS engines and Chinese voice data.

## 0.0.20 archive replacement validation

A successful same-version corrective rebuild updates the existing canonical 0.0.20 APK, SHA-256 sidecar and exact Android source snapshot in place. The archive workflow verifies the prior canonical files and the unchanged 0.0.19 archive first; it replaces only the 0.0.20 snapshot subtree and then refreshes the version index, manifest and test/development records. CI success alone is not Redmi K80 / Android 16 physical-device acceptance.


## Natural-language UI operation

- The chat runtime exposes `ui_tap` and `ui_scroll` when Accessibility and FAAR gesture gates are available. The model describes a visible label or a content-movement direction; the device resolves the current Accessibility tree and derives the actual touch bounds.
- Exact labels take priority over partial matches. Multiple distinct targets are rejected as ambiguous. Editable and password nodes are excluded from target matching. After each action, the model is instructed to observe the updated screen again rather than reuse old bounds.
- `ui_scroll` accepts up/down/left/right and small/medium/large. It prefers the largest current scrollable region, accepts an optional target label, and uses a bounded center-content fallback only when no named target was requested and no scrollable node is exposed.
- `CoordinateConverter.kt` adapts the normalized 0–999 to pixel conversion from [MobileAgent-Android](https://github.com/GiggleWang/MobileAgent-Android), Copyright (c) 2026 Yixiao Wang, MIT License. The source file retains the license notice; the conversion additionally validates bounds and clamps the final pixel inside the active region.
- The wider Manager → Executor → Reflector pattern in MobileAgent-Android informed the observe/act/verify loop. AA keeps its existing NativeCapabilityBus, Android permission gates, provider adapters and audit path; the separate upstream agent framework is not imported.


## Vision-assisted Android interaction

- Vision-capable models can request `screen_get_visual_snapshot` when a fresh MediaProjection frame and Accessibility service are available. The screenshot is encoded using the provider-native image format for OpenAI-compatible Chat Completions, Anthropic Messages, or Gemini generateContent.
- Before egress, FAAR requires a complete bounded Accessibility tree and locally blacks out all detected editable/password bounds. If the tree is unavailable or truncated, screenshot egress fails closed. The rest of the visible screen can still contain private content; the existing AI screen-data grant or one-time confirmation governs egress.
- For labeled controls, use semantic `ui_tap(target)`. For an unlabeled visual icon, the model may use `ui_tap(x,y,frameTimestampMs,screenWidthPx,screenHeightPx)` with 0–999 normalized coordinates from the exact screenshot. The device checks screenshot age, display geometry, and that the point maps to one unique clickable Accessibility node before dispatching a gesture.
- Visual images are ephemeral tool payloads, stripped from textual tool results and local chat history. A request may send at most three visual snapshots.
- This is a constrained screenshot/Accessibility hybrid, not a full OpenAI Responses computer-use implementation. Visual-tool exposure is no longer gated by a recognized-model-name allowlist: a configured model with a non-empty model ID can receive the tool. This does not imply that its endpoint supports images; unsupported image requests must be reported from the provider response. The 0.0.23 CI run did not make a real model image request.
