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

The runner executes the Python bridge unit tests, Android JVM unit tests, Android Lint, and debug APK assembly.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

## Build configuration

The Buildkite pipeline definition is stored at `config/.buildkite/pipeline.yml`; its Android build image is `config/.buildkite/Dockerfile.android`. The pipeline runs bridge tests, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`.

After a successful Android validation step, the pipeline uploads the APK, `SHA256SUMS`, and `BUILD-INFO.txt` as Buildkite artifacts. It then publishes a prerelease to the `ywyh9742/Android-AI-Access` GitHub repository, tagged `v<versionName>-test-build-<build number>`, using the `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` Buildkite secret. The publisher verifies the APK checksum and source commit before uploading the three release assets. A green Buildkite result alone does not prove publication: confirm the Release exists and contains all three assets, then verify the downloaded APK bytes and checksum.

The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.
