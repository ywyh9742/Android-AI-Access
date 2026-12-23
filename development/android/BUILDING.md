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

The runner executes the Python bridge unit tests, Android JVM unit tests, Android Lint, debug APK assembly, and `ci/verify-apk-identity.sh`.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

## Build configuration

The Buildkite pipeline definition is stored at `config/.buildkite/pipeline.yml`; its Android build image is `config/.buildkite/Dockerfile.android`. The pipeline runs bridge tests, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`, then `ci/verify-apk-identity.sh`. The identity gate compares the APK's actual package/version/versionCode/launcher against Gradle and rejects version rollback against the parent commit.

The pipeline archives only the debug APK as a Buildkite artifact; test and lint reports may also be uploaded for diagnosis. The APK upload is retried up to three times. Source recovery uses the exact Buildkite commit SHA and its GitHub repository history; no source bundle, checksum file, build-info file, GitHub Release, version tag, or release token is required. A green Buildkite result alone does not prove that the APK archive is complete.

The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.
