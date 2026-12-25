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

The runner executes the Python bridge unit tests, Android JVM unit tests, Android instrumentation-test APK compilation, Android Lint, and debug APK assembly.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

## Build configuration

The Buildkite pipeline definition is stored at `config/.buildkite/pipeline.yml`; its Android build image is `config/.buildkite/Dockerfile.android`. The pipeline runs bridge tests, `:app:testDebugUnitTest`, `:app:assembleDebugAndroidTest` (compile/package instrumentation tests without running them), `:app:lintDebug`, and `:app:assembleDebug`.

The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## Native Linux ARM64 Buildkite environment

The Android validation job now builds and runs a **linux/arm64** container on the `linux-arm64-small` agent. It no longer builds an AMD64 image or depends on QEMU/binfmt emulation.

The image uses Ubuntu 24.04 (glibc 2.39) and JDK 17. The SDK manager is pinned to the Java-based Google Command-line Tools package `11076708`; the newer Rust-based Android CLI is not used because its Linux ARM64 support is not available in the currently documented toolchain. The image installs only `platforms;android-36` and `build-tools;36.0.0`.

AGP 8.10.1 defaults to Build Tools 35.0.0. This project explicitly pins `buildToolsVersion = "36.0.0"` because the selected ARM64 native binaries are published for that exact Build Tools release. The image replaces only the four native executables used by the normal AGP app-build path: `aapt2`, `aidl`, `zipalign`, and `split-select`. Java-based tools remain from Google's SDK package. The legacy `aapt` binary is not part of this build path.

The ARM64 executables come from the third-party [Commit451/android-arm-build-tools](https://github.com/Commit451/android-arm-build-tools) release `platform-tools-36.0.0`, built from the corresponding AOSP Build Tools source. This is **not a Google-published binary package**. The Dockerfile pins the SHA-256 of the release checksum file (`59201e95c7092875bf21a77332cf746ba66baf3c0416758ef90590afc411335e`), verifies all four executable checksums, and checks each ELF header reports AArch64 before installation. The upstream project documents its build process in [DEV.md](https://github.com/Commit451/android-arm-build-tools/blob/main/DEV.md).

The AGP/Gradle/Kotlin versions and application source are otherwise unchanged. A successful native ARM64 run must still pass the Python bridge tests, Gradle JVM tests, androidTest APK compilation, Lint, and Debug APK assembly; merely starting the container is not a successful validation.

## Buildkite #1457: AMD64 emulation unavailable

Build #1457 loaded and inspected the AMD64 image, but the ARM64 agent failed to execute it with `exec /usr/bin/bash: exec format error`. This confirms the agent does not provide usable AMD64 emulation. The container never started, so no Python bridge tests, Gradle/JVM tests, androidTest compilation, Lint, or APK assembly ran. The pipeline has therefore moved to a native ARM64 image and container instead of retrying AMD64 with another platform flag.

### Buildkite #1458: AGP Maven AAPT2 is x86_64 on the ARM64 agent

Build #1458 successfully built and started the native `linux/arm64` container. The Python bridge test command completed because the shell proceeded to Gradle. Gradle then failed at `:app:processDebugResources`: AGP 8.10.1 downloaded its own `aapt2-8.10.1-12782657-linux` executable from Maven and attempted to run it, even though the Docker image had already installed and verified the ARM64 Build Tools `aapt2`. The shell reported `Syntax error: "(" unexpected`, consistent with trying to execute an incompatible x86_64 binary on ARM64. JVM unit tests, androidTest APK compilation, Lint, and APK assembly did not complete; no APK/artifacts were produced.

The fix is to pass AGP's supported `android.aapt2FromMavenOverride` project option to Gradle, pointing directly at `/opt/android-sdk/build-tools/36.0.0/aapt2`. This makes AGP use the already checksum-verified ARM64 SDK executable instead of the Maven-hosted Linux binary. The override is supplied only by the Buildkite command so local builds are not tied to the container's absolute SDK path. This option is documented in the [Android Gradle Plugin source](https://android.googlesource.com/platform/tools/base/+/studio-master-dev/build-system/gradle-core/src/main/java/com/android/build/gradle/internal/res/Aapt2MavenUtils.kt).

## Buildkite shell troubleshooting

The pipeline uses a YAML literal block for its shell command. Shell line continuations in that block must end with **one** backslash; two backslashes escape each other and leave a literal `\\` argument, causing Buildx to treat it as a build-context path. Build #1428 stopped at `docker buildx build` with `unable to prepare context: path "\\" not found`; Docker image creation and all Android validation tasks were therefore never reached. The pipeline continuation syntax was corrected in commit `06044fb79817d6bacd9d0f7f3d9fa3e2604f8a48`. No Android source failure can be inferred from that run.

## Bounded task worker completion ordering

Buildkite #1488 exposed a race in `CapabilityTaskEngine`: `FutureTask.get()` can return as soon as the task result is published, just before the worker wrapper releases its semaphore permit. A step that immediately moves from the initial capability check to approval and approved execution could therefore see a transiently exhausted worker pool and report `FAILED` without dispatching the side effect.

The engine now waits for the worker wrapper to exit after normal completion (including approval-provider completion) before starting the next phase. Timed-out workers are not awaited: their permit remains held until the worker actually exits, preserving the bounded-worker safety limit when an operation ignores interruption. The existing timeout and unknown-outcome behavior is unchanged. The regression test is `CapabilityTaskEngineTest.batchStopsAfterAnUnknownSideEffectOutcome`; rerun the complete CI validation before treating the fix as verified.

### Buildkite #1497: 0.0.12 full ARM64 validation passed

Buildkite [#1497](https://buildkite.com/ywyh9742/android-ai-access/builds/1497) ran on `linux-arm64-small` from commit `c7537ca5883a3f87295b18f195443a66f42298df`. The Python bridge tests, JVM unit tests, `:app:assembleDebugAndroidTest`, `:app:lintDebug`, and `:app:assembleDebug` all completed successfully. This also verifies the #1488 worker-permit regression test now passes. The Debug APK Artifact is 64.6 MB; Buildkite reports SHA-256 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`. The source Gradle configuration declares `versionName=0.0.12` and `versionCode=7`, but the APK binary identity has not yet been independently read. The Artifact, checksum sidecar, and exact source snapshot have not yet been committed into this repository, so the version remains **not archived**. No emulator or physical-device validation is implied.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.


## APK archive workflow

Every Buildkite run archives the generated Debug APK directly as a Buildkite artifact. No GitHub Release, version publication, release tag, or GitHub release token is required.

When an APK exists, the EXIT handler creates and uploads the APK, `SHA256SUMS`, and `BUILD-INFO.txt` from that same build. Each upload is retried up to three times. A failed APK or metadata upload makes the step fail and is reported explicitly; test reports are uploaded separately and cannot turn a failed APK archive into a success. If the build fails after producing an APK, the EXIT handler still attempts to archive it, while the overall Buildkite result remains failed.

After a build, verify all three artifacts under that exact Buildkite build's **Artifacts** tab. Recompute the APK SHA-256 after download and compare it with `SHA256SUMS`; confirm the source commit and branch in `BUILD-INFO.txt`. A green build alone is not proof that the APK artifact is present and complete.

The Buildkite artifact is the build output archive, not a public app release. Version classification, canonical APK selection, and repository release indexes are maintained separately when explicitly required.


### Buildx image handoff troubleshooting

Build #1436 successfully completed the Buildx image build, but the subsequent `docker run` could not find the tagged image. The log showed an OCI image export/import handoff rather than a usable local image tag. The pipeline now requests an explicit Docker archive with `--output type=docker,dest=...`, loads it into the agent daemon using `docker load`, and verifies the exact tag with `docker image inspect` before starting tests. The temporary image archive is removed by the EXIT handler. Build #1436 did not start the container, so no Python bridge, Gradle, JVM, androidTest compilation, Lint, or APK task ran.


### Build #1441: local image tag resolution

Build #1441 loaded the exported Docker archive successfully, but `docker run` still attempted to resolve the tag through the daemon and failed with `Unable to find image ... locally`. The pipeline now captures the loaded image's immutable Docker image ID with `docker image inspect`, logs that ID and the matching image listing, and starts the test container by image ID with `--pull=never`. The EXIT handler also uses Buildkite-escaped shell variables when removing the image and temporary archive. #1441 did not start the test container; no Android validation task ran.


### Build #1452: container platform mismatch

Build #1452 successfully loaded and inspected the linux/amd64 image on the linux-arm64-small agent, but Docker selected the host platform (linux/arm64) when starting the container and rejected the image because it did not provide linux/arm64. No container process started; Python bridge, Gradle/JVM tests, androidTest compilation, Lint, and APK assembly did not run. The pipeline now passes --platform linux/amd64 explicitly to docker run, matching the image built for the Android SDK toolchain. This requires the agent Docker runtime to support amd64 emulation; the next run must verify that before Android tasks can proceed.


### Buildkite #1459: ARM64 AAPT2 override succeeded; Kotlin source exposed stale diagnostics

Build #1459 ran on `linux-arm64-small` and the ARM64 AAPT2 override worked: resource processing completed and Kotlin compilation began. Compilation then failed in `FaarControlCenterActivity.kt` because the configuration catalogue referenced `ProjectionService.lastStartupError` and `ProjectionService.frameSnapshotError`, but those diagnostic properties were absent from the service. Python bridge tests had completed before Gradle; JVM tests, androidTest compilation, Lint, and APK assembly did not complete. No APK/artifacts were produced. The follow-up source fix adds volatile, read-only diagnostic properties to `ProjectionService`, records projection startup and optional JPEG snapshot-bridge errors, clears them on a new session, and clears the snapshot error once snapshots become available. This preserves the existing control-centre diagnostics rather than removing their UI. Pending CI verification.


### Buildkite #1460: missing fresh-frame state accessor

Build #1460 ran on the native ARM64 agent. Resource processing and main Kotlin compilation completed; the JVM test source compilation then failed because `FrameSnapshotBridgeTest` referenced `FrameSnapshotBridge.hasFreshFrame`, which the bridge did not expose. No JVM tests executed, and androidTest compilation, Lint, and APK assembly did not complete; no APK/artifacts were produced. The bridge now exposes a read-only freshness check that requires a non-null JPEG and a timestamp no older than five seconds, matching the snapshot server's existing freshness window. Pending the next single CI run.


### Buildkite #1461: Robolectric native runtime does not support Linux ARM64

Build #1461 ran on `linux-arm64-small`; Python bridge and main Kotlin compilation completed. JVM tests started (127 tests) but 40 failed at `DefaultNativeRuntimeLoader.java:159` while Robolectric attempted to load its native runtime. The failures span unrelated theme, frame bridge, Gemini, navigation, and model-catalog tests, so they are a shared test-runtime initialization failure rather than evidence of 40 independent application defects. AndroidTest compilation, Lint, and APK assembly did not run; no APK was produced.

The test dependency is upgraded from Robolectric 4.14.1 to 4.18.1. Robolectric 4.18 added Linux ARM64 native-runtime libraries and SDK 36+ native-resource support; 4.18.1 is the patch release. This changes only the JVM test dependency; AGP 8.10.1, Gradle 8.11.1, Kotlin 2.1.20, application code, and test assertions remain unchanged. The next single ARM64 CI run must confirm the native runtime loads and then evaluate the actual test assertions. No emulator or physical-device validation is implied.


### Buildkite #1462: Robolectric ARM64 runtime fixed; stale navigation assertion

Build #1462 confirms the Robolectric 4.18.1 native runtime now loads on the native Linux ARM64 agent: the JVM suite executed all 127 tests, with 126 passing and one failure in `MainActivityNavigationUiTest.liveSessionHasOneClearReturnToUnifiedHomeAction`. The test launched a plain `MainActivity` with no navigation intent, then asserted labels (`实时屏幕会话` and `返回新版首页`) that do not exist anywhere in the current `MainActivity` implementation. The actual default launch builds the unified dashboard with the AI access-centre, settings, and screen-video entry actions. This is a stale test expectation, not evidence that the app's main activity crashed or that the live-session flow regressed.

The test is updated to assert the actual default dashboard entry actions. No application UI or navigation behavior is changed. Because `:app:testDebugUnitTest` failed, the Gradle command stopped before androidTest APK compilation, Lint, and Debug APK assembly; no APK was produced. The next single ARM64 CI run must verify all 127 JVM tests and continue through the remaining tasks.


## Buildkite #1466: Maven Central HTTP 429 and targeted retry

Buildkite [#1466](https://buildkite.com/ywyh9742/android-ai-access/builds/1466) ran on the native ARM64 agent; Python bridge tests and Kotlin source compilation completed. Gradle stopped before JVM tests could execute while resolving org.robolectric:nativeruntime-dist-compat:1.0.20, because Maven Central returned HTTP 429 Too Many Requests. This is an external dependency-download rate limit, not a failed application assertion or evidence of an ARM64 runtime defect. No APK was produced.

The pipeline now wraps the same complete Gradle validation command in at most three attempts, with 20-second then 40-second backoff. It retries only when the captured Gradle output contains an HTTP 429 / Too Many Requests signature. Other Gradle failures return immediately without retry; a persistent 429 fails after the third attempt. JVM tests, androidTest APK compilation, Lint, and APK assembly remain enabled and unchanged. This is an in-job network recovery, not another Buildkite build. Pending one CI run to validate the pipeline shell and confirm dependency resolution; no APK or device validation yet.


### Buildkite #1477: nested Gradle retry script quoting

Buildkite [#1477](https://buildkite.com/ywyh9742/android-ai-access/builds/1477) loaded the pipeline and ran on the native ARM64 agent. Docker image creation/loading succeeded and all 9 Python bridge tests passed. The nested `bash -lc '…'` script was then terminated early because the single-quoted grep expression `'HTTP 429|status code 429|Too Many Requests'` prematurely closed the outer shell quote. The remaining words were interpreted as commands (including `Too`), and the truncated inner shell reported an unexpected end of file; Gradle validation never began and no APK/artifacts were produced. The grep expression now uses double quotes, leaving no single-quote characters inside the nested script. This is a shell-quoting fix only; retry behavior and validation tasks are unchanged. Pending one CI run to verify the fix.


### Buildkite #1482: CI passed, APK application identity did not match 0.0.12

Buildkite [#1482](https://buildkite.com/ywyh9742/android-ai-access/builds/1482) passed on the native Linux ARM64 agent and uploaded the Debug APK (64.6 MB), `SHA256SUMS`, and `BUILD-INFO.txt`. The source commit used by that build still declared `versionName = "0.2.2"` and `versionCode = 4` in `app/build.gradle.kts`; therefore the produced APK is not a correctly identified 0.0.12 package and must not be archived or delivered as 0.0.12. The build's CI result remains valid for the source and tasks it actually tested, but does not override the APK identity mismatch. Historical manifest records show versionCode 5 for 0.2.9 and 6 for 0.2.10, so the next internal test package uses the next monotonic value, `versionCode = 7`, together with `versionName = "0.0.12"`. This correction is committed on `test/0.0.12-panel-logic-rebuild`; one new CI run is required to validate the corrected package. No emulator or physical-device validation is implied.


### 0.0.12 仓库源码快照归档（2026-12-26）

Buildkite [#1497](https://buildkite.com/ywyh9742/android-ai-access/builds/1497) 的来源 Android tree（`92dc5404ecc424bcc1bbfb62a77270468f393db2`）已将 108 个文件完整镜像至 `release/source-code/test-version/0.0.12/development/android/`，源码内容复用原 Git blob，未改写。来源 commit：`c7537ca5883a3f87295b18f195443a66f42298df`。APK Artifact 与 `SHA256SUMS` 当前无法由工具环境取回，尚未入库；Buildkite Artifact 列表摘要不替代 APK 二进制 SHA-256 核验。CI 通过不代表模拟器或实机验证。
