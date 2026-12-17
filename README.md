# Feiyu Android Agent Runtime (FAAR)

FAAR is a standalone Android application and runtime that gives AI models permission-aware access to selected Android device capabilities. It installs and runs as its own Android app and does not require DSH or another agent platform.

## Product architecture

`Android system APIs → FAAR native capability adapters → capability and permission bus → configured AI provider`

- `android-runtime/` — standalone Android application, AI chat, provider configuration, native capability bus, screen capture, accessibility, BLE explorer and local services.
- `tools/androguard-mcp-bridge/` — developer-side APK analysis and verification utilities; not required by the installed app.
- `.buildkite/` — current Android build and validation pipeline. No CircleCI configuration is present in this branch.
- `FAAR_SYSTEM_MAP.md` — architecture and UI ownership boundaries.
- `NATIVE_CAPABILITY_BUS.md` — capability registration, permission, approval and invocation contract.
- `PRODUCT_VISION.md` — product direction and proposed differentiators.
- `IMPLEMENTATION_STATUS.md` — implemented, partial and planned feature status.

## AI provider connection

FAAR connects directly from the Android app to the provider configured by the user. Supported integrations include OpenAI-compatible Chat Completions (including DeepSeek's compatible API), Anthropic Messages and Gemini generateContent. Provider support and tool-calling behavior depend on the selected endpoint and model.

The model performs interpretation and planning. FAAR owns Android permissions, capability discovery, consent, execution and result reporting. API keys and the per-install pairing credential are stored using Android Keystore-backed encryption. Remote model endpoints must use HTTPS; plain HTTP is restricted to local loopback inference. Sensitive device context is sent only after the relevant in-app confirmation.

## Runtime boundary

FAAR exposes a fixed, permission-aware set of Android capabilities. It does not grant the model unrestricted device access, arbitrary shell execution or arbitrary code execution. Screen capture requires Android MediaProjection consent; local-AI control actions use per-action approval. Paired-Agent tap/swipe is different: it requires a persistent, explicit authorization switch and does not prompt for every gesture, so it must be enabled only for trusted clients and disabled before sensitive operations. A dispatched gesture is not treated as proof that the target app completed the intended task.

BLE radio operations remain in the Android-native BLE Explorer and are user initiated. AI can analyze the bounded collected snapshot only after a separate data-sharing confirmation. Android permissions, pairing, encryption, app sandboxing and manufacturer restrictions are not bypassed.

## Build and validation

The current Buildkite pipeline (`.buildkite/pipeline.yml`) runs Python bridge tests, Android JVM unit tests, Android lint and a debug APK build. It does not currently run an Android emulator smoke test. CI success does not replace physical-device validation for MediaProjection, BLE hardware, OEM power management, audio routing or real-world device behavior.

## Security and operating limits

- Device access is performed by the Android app through public Android APIs and explicit user-granted permissions.
- Local service endpoints bind to loopback and use per-installation authentication where applicable.
- AI provider credentials are protected by Android Keystore-backed encryption.
- Data sent to a remote provider is limited by per-feature consent and the configured provider.
- FAAR does not bypass Android security boundaries or manufacturer restrictions.

FAAR is currently an engineering/debug build, not a Play Store release.
