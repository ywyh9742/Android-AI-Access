# Feiyu-Android-Agent-Runtime (FAAR)

FAAR is an Android-native runtime for AI agents. It exposes permission-aware device capabilities through a local runtime and a paired-agent bridge.

## Project structure

- `android-runtime/` — Android application, native capability registry, MediaProjection capture, accessibility gesture service, BLE inspection, and local bridge.
- `dsh-plugin/` — DSH connector for the paired local bridge, including status, live-frame inspection, tap, and swipe tools.
- `FAAR_SYSTEM_MAP.md` — system architecture and component boundaries.
- `NATIVE_CAPABILITY_BUS.md` — capability registration, inspection, approval, and invocation contract.
- `PRODUCT_VISION.md` — product direction and constraints.

## Current implementation boundary

The current AI chat sends a live, permission-aware runtime context to a configured model. It supports OpenAI-compatible Chat Completions endpoints and Anthropic Messages API; Tencent Hunyuan requires a user-supplied OpenAI-compatible endpoint. It does **not** yet provide general model tool-calling or arbitrary natural-language device execution. DSH exposes a separate set of explicit bridge tools for status, frame inspection, tap, and swipe.

BLE exploration is currently read-oriented: scan, connect, inspect GATT services and characteristics, read readable characteristics, and observe notifications. It does not automatically write vendor commands, bypass pairing, or defeat encryption.

Android mobile intake is designed around Android document selection, system sharing, app selection, and device discovery—not desktop-style drag and drop. Only flows implemented in the application should be treated as available; capability descriptors alone do not imply a working UI or adapter.

## Build Android APK

Requirements: JDK 17, Android SDK platform 36, and Gradle 8.11.1.

```sh
gradle --no-daemon -p android-runtime :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

The debug APK is generated at:

`android-runtime/app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions runs unit tests, Android lint, an Android 16 emulator smoke test for the AI chat UI, and uploads a debug APK artifact for commits to `feature/faar-android-runtime-apk`. Emulator success does not replace physical-device testing for MediaProjection, BLE hardware, OEM power management, audio routing, or accessibility behavior.

## Test DSH connector

Requirements: Node.js 22.

```sh
cd dsh-plugin
npm install --ignore-scripts --no-audit --no-fund
npm test
npm pack
```

The generated `.tgz` is the DSH connector package. It requires a separately installed and paired FAAR Android application.

## Security and operating limits

- The local bridge binds to loopback; it is not intended as a LAN service.
- Pairing uses a per-installation random token. Keep it private.
- Screen capture requires the Android system's explicit MediaProjection consent.
- Device gestures require the user to enable the relevant accessibility service and paired automation setting.
- AI model API keys are encrypted with Android Keystore-backed AES-GCM storage.
- Remote model endpoints must use HTTPS; redirects are rejected to avoid forwarding credentials to another origin.
- AI-generated interpretations are not proof of device protocol behavior. Unknown adapters must be reviewed and validated before being trusted.

FAAR does not bypass Android permissions, device pairing, encryption, application sandboxing, or manufacturer restrictions.
