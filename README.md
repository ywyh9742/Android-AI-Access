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
