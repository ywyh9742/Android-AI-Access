# FAAR Android Runtime

Independent Android application for Feiyu Android Agent Runtime, with an on-device dashboard, screen capture, and authenticated local command bridge.

## Implemented
- First-launch agreement gate: users must open the full user agreement, return to the gate, and explicitly accept the current agreement version before entering the dashboard.
- Dashboard for capture and AccessibilityService status, start/stop controls, connection details, and pairing token.
- AI connection center profiles for DeepSeek, Alibaba Cloud Model Studio/Qwen, Zhipu BigModel, Moonshot/Kimi, SiliconFlow, Volcano Ark, Tencent Hunyuan, OpenAI, Anthropic, Gemini, and custom OpenAI-compatible endpoints. Tencent requires a user-supplied OpenAI-compatible endpoint.
- Provider profiles include regional endpoint defaults, model ID fields, official console links, and locally encrypted API-key storage backed by Android Keystore.
- User-approved MediaProjection capture with MediaCodec AVC/H.264 encoding.
- Pairing-token-authenticated H.264 access units over loopback TCP `127.0.0.1:18765`.
- Android MediaCodec decodes the same H.264 stream and exposes the newest pairing-token-authenticated JPEG frame on `127.0.0.1:18767` for image-capable DSH tools.
- Authenticated JSON-lines command bridge at `127.0.0.1:18766`, supporting `status`, `tap`, and `swipe`.
- Per-install random pairing token shown in the dashboard.
- Accessibility gestures require explicit Android Settings authorization.
- Native Capability Center: a shared capability bus currently registers device-state inspection, accessibility tap/swipe, screen-session status, and a BLE exploration snapshot. Android Settings entry points are opened directly by the UI; generic app-launch, document-provider and share-receive adapters are not implemented yet.
- Device diagnostics currently report battery level/charging, thermal status, available memory/storage, network transport/validation, and display rotation.
- Built-in AI voice output uses Android TextToSpeech and the system's current audio route, including connected Bluetooth audio devices when Android routes output there. The authenticated loopback command bridge supports `speak`, `stopSpeech`, and `voiceStatus`; remote Agent voice output is disabled by default and requires a separate explicit user opt-in under Settings → AI 操作权限. Speech text is limited to 2,000 characters per request. Voice-engine availability and language packs depend on the device.
- Adapter extensions are grouped by Android integration surfaces; adding a capability bundle does not require changing the bus or existing screen-control internals.
- Permission requirements distinguish runtime grants, special system access, AccessibilityService enablement, and per-session consent; live permission state is authoritative.
- No ADB, root, Shizuku, USB debugging, or developer-options dependency.

## Security and validation
The first-launch agreement is versioned (`4.1.0`) and its acceptance is stored locally; increment the version when the agreement materially changes so users are asked again. The agreement describes the developer/research audience, user authorization duties, AI automation risks, third-party components, privacy, and responsibility boundaries. All three listeners bind to loopback only and require the per-install pairing token before exchanging video, frame, or command data. MediaProjection consent is required for every capture session. Never share the pairing token or expose these ports through a proxy. The AI connection center stores provider settings and encrypted API keys locally. The AI chat supports OpenAI-compatible Chat Completions endpoints and Anthropic Messages API. Tencent Hunyuan requires a user-supplied OpenAI-compatible endpoint. The multi-AI collaboration room currently supports only its separately implemented provider path; do not assume every AI chat provider is available there. Remote model endpoints must use HTTPS; cleartext HTTP is permitted only for `localhost` and `127.0.0.1`. FAAR does not download external Agent connectors or install plugins into DSH automatically. Baidu Qianfan and Tencent Hunyuan are marked as platform-specific because authentication and endpoint formats may vary by product/API version. China-mainland users should prefer mainland service endpoints; international providers may be unreachable without supported network access. CI now runs unit tests, lint and an Android 16 emulator smoke test for the AI chat layout. Emulator success is not hardware validation: cross-process DSH/proot connectivity, MediaProjection capture, BLE peripherals, hardware decoding, Android vendor behavior, audio routing and end-to-end AI control still require physical-device validation. Debug APK is for engineering testing, not Play Store distribution.

Build via `.github/workflows/faar-android-apk.yml`.


## Debug APK upgrades and pairing migration

GitHub Actions preserves the debug signing key between builds so later APKs can be installed as in-place updates. The first CI build created before this signing-key cache may have a different signature. If Android refuses an update from that earlier build, copy the 48-character pairing token from the old dashboard before uninstalling it, install the new APK, then paste the old token into **迁移旧版本配对密钥** and import it. This keeps the DSH pairing configuration valid.


## AI runtime context

The AI chat now receives a fresh, compact runtime context with each request:
- Android manufacturer/model/version and current screen-capture/accessibility session state.
- Live registered capability IDs, descriptions, availability, risk levels and permission requirements.
- Read-only device diagnostics exposed by the built-in device adapter (battery, thermal state, memory, app storage and active network transport).

The context is deliberately scoped. After the user explicitly explores BLE, the device name, GATT service/characteristic structure and collected read/notification samples are included for protocol analysis; the raw Bluetooth address is excluded. Personal files, notification contents, clipboard contents, and screen pixels are not silently uploaded. Screen content still requires the existing explicit capture session and bridge flow. The model is instructed to prefer native capabilities, never assume unavailable permissions, and ask for confirmation before risky/control/data-egress operations.

This release exposes the capability catalogue and device snapshot to the model for grounded assistance. It does not yet implement general-purpose model tool-calling or automatic execution of arbitrary natural-language plans; only operations already implemented by FAAR's adapters and bridges can be performed.


## Bluetooth protocol exploration

The Native panel includes a user-driven BLE explorer. It requests Android's Nearby Devices permissions (or fine-location permission on Android 11 and earlier), scans locally, connects to a selected device, enumerates GATT services/characteristics and their properties, reads characteristics that advertise READ, and can subscribe to standard CCCD notifications/indications. It records a bounded set of recent samples as hex and UTF-8 previews.

The BLE capability is registered in the native capability bus and its current session snapshot is included in AI context. AI can compare observations and propose protocol hypotheses and further safe sampling. This initial implementation is read-only: it does not write characteristics, send vendor commands, bypass pairing/encryption, or claim access to undocumented device functions. BLE discovery and GATT enumeration are device- and permission-dependent; this does not imply universal control of Bluetooth accessories.
