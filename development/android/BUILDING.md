# Building Android AI Access

## Local validation (Linux / macOS / Termux)

Requirements:

- JDK 17 or newer.
- Android SDK with `platforms;android-36` and `build-tools;36.0.0`.
- Python 3 for the optional local analysis bridge tests.

From the repository root, run:

```sh
./development/android/ci/run-local-validation.sh
```

The runner executes the Python bridge unit tests, Android JVM unit tests, Android instrumentation-test compilation, Android Lint, and debug APK assembly. JVM tests use Robolectric 4.18.1. The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

## Active CI

The active 0.0.20 validation and APK workflow is [GitHub Actions](../../.github/workflows/android-0.0.20-validation.yml). It is limited to the existing integration/repository-cleanup-2026-12-26 work branch and runs one validation at a time. The strict sequence is CI bridge/JVM tests, Lint and APK build; canonical APK/SHA-256/exact-source archive in this repository; then optional, non-blocking Pixel 2/API 29, Pixel 6/API 34 and Pixel 8/API 36 emulator diagnostics. Emulator results are retained as diagnostic evidence but are not a prerequisite for APK/source archiving or version archive completion; they do not replace physical-device acceptance.

## What CI does not prove

A successful CI run proves only the steps actually executed in that run. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior. In particular, screen capture and AccessibilityService must be verified on a real device.

## APK archive workflow

- A Bitrise artifact is a run-scoped build output, not a public app release or a canonical software-version archive.
- Verify the exact run's APK artifact is present and downloadable; do not infer artifact availability from a green status alone.
- When a software version is accepted for backup, retain only that version's single APK and matching SHA-256 sidecar, together with its source snapshot and version record.
- Do not create a public release, tag or additional archive entry merely because CI passed.
- Keep CI, emulator, physical-device and user acceptance results separate in the version record.
