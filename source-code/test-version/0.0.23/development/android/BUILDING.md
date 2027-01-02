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

The active 0.0.23 validation workflow is [GitHub Actions](../../.github/workflows/android-0.0.23-validation.yml). It validates versionName=0.0.23 and versionCode=21, runs bridge tests, Android JVM tests, Lint, instrumentation-test APK compilation and Debug APK build, verifies the Android debug/test signature, then archives the single 0.0.23 test APK, SHA-256 sidecar and exact source snapshot only after all build checks pass. CI results do not replace emulator or Redmi K80 / Android 16 physical-device acceptance.

## What CI does not prove

A successful CI run proves only the steps actually executed in that run. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior. In particular, screen capture and AccessibilityService must be verified on a real device.

## APK archive workflow

- A Bitrise artifact is a run-scoped build output, not a public app release or a canonical software-version archive.
- Verify the exact run's APK artifact is present and downloadable; do not infer artifact availability from a green status alone.
- When a software version is accepted for backup, retain only that version's single APK and matching SHA-256 sidecar, together with its source snapshot and version record.
- Do not create a public release, tag or additional archive entry merely because CI passed.
- Keep CI, emulator, physical-device and user acceptance results separate in the version record.

## Internal test signing

Internal test (0.0.x) and internal formal-validation (0.x.0) builds use the normal Debug build and Android's debug signing key. They do not read the public release keystore.

## Public release signing

Only a pushed public-version tag matching `v[1-9]*` starts `.github/workflows/android-public-release.yml`. Before creating such a tag, set the app's versionName to the tag version without the v prefix and increase versionCode beyond the previous release. The workflow checks both values, decodes the JKS from GitHub Actions Secrets into the ephemeral runner, runs :app:assembleRelease, and verifies the APK signature.

Required repository Actions secrets: RELEASE_KEYSTORE_BASE64, RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS, and RELEASE_KEY_PASSWORD. The keystore itself is never committed to Git.

The workflow uploads a short-lived Actions artifact only. It does not create a GitHub Release, publish the APK, change version archives, or replace any existing APK; those steps require a separate release/archival decision.
