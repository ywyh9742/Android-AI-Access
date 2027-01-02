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

The runner executes the Python bridge unit tests from inside the bridge directory (the directory name contains hyphens and is not a valid Python package path), Android JVM unit tests, instrumentation-test APK compilation, Android Lint, and debug APK assembly. Instrumentation tests are compiled but not executed without an emulator/device.

Expected APK:

`development/android/app/build/outputs/apk/debug/app-debug.apk`

The first invocation may download the pinned Gradle 8.11.1 distribution and verifies its published SHA-256 before use.

## Build configuration

The Buildkite pipeline definition is stored at `config/.buildkite/pipeline.yml`; its Android build image is `config/.buildkite/Dockerfile.android`. The pipeline runs the bridge suite by entering `tools/android-analysis/androguard-mcp-bridge` and invoking `python3 -m unittest -v test_server`, followed by `:app:testDebugUnitTest`, `:app:assembleDebugAndroidTest`, `:app:lintDebug`, and `:app:assembleDebug`. This compiles the instrumentation-test APK as part of CI, so errors in `src/androidTest` are caught even though this ARM64 job does not boot an emulator or execute device instrumentation tests. The Python and Gradle suites run independently; Gradle uses `--continue` so lint and APK packaging still run when unit tests fail. The hosted agent and Android build container are ARM64, so Python, the JDK, Gradle, and Android build tasks run natively. Google Maven's Linux AAPT2 is x86_64 and cannot be used directly on this ARM64 host. The Docker image installs the pinned ARM64 AAPT2 from `lzhiyong/android-sdk-tools` release `36.0.0` (AOSP Android 16.0.0_r1), verifies the published SHA-256, checks that the executable starts, and sets the CI image's copied `development/android/gradle.properties` to `android.aapt2FromMavenOverride=/usr/local/bin/aapt2`. This removes the failed QEMU/binfmt dependency seen in #1246 and avoids emulating the entire Android container, which caused the excessive runtime in #1244. The image is exported as a Docker archive, imported with `docker load`, and checked with `docker image inspect`. The job creates a named container, attaches to its output, then uses `docker cp` to stream APK outputs, Gradle reports, and JUnit XML results from the remote Docker daemon back to the Buildkite agent before removing the stopped container; it does not use `docker run --rm` for outputs that must survive. The Docker daemon is remote from the Buildkite agent: a bind mount of the agent checkout is not visible inside the container (Buildkite #1242 and #1243). The source trees are copied into the image at build time, so `docker run` must not bind-mount the agent checkout; use the image's `/work` directory directly. Gradle's user cache is stored in a named Docker volume so wrapper distributions and dependencies can be reused when the hosted daemon retains volumes. The CI step has a 30-minute timeout; all existing test tasks remain enabled. For the active `test/0.0.11-test-build-001` branch, every pushed commit automatically runs the complete Android validation (Python bridge tests, JVM unit tests, lint and Debug APK assembly); no manual Buildkite New Build page or `RUN_ANDROID_CI` variable is required. Other branches and historical recovery runs do not allocate an Android agent.

The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## Dependency resolution and CI memory

The dependency repositories place Google's Maven Central mirror before the canonical Maven Central endpoint. This reduces the impact of transient HTTP 429 rate limiting from `repo.maven.apache.org` on hosted ARM64 runners while retaining Maven Central as a fallback. The mirror is a transport source only; dependency coordinates and versions remain declared by the project.

Gradle runs with a 1 GiB heap, 512 MiB Metaspace, one worker and in-process Kotlin compilation. The Metaspace limit was raised from 384 MiB after #1273 and #1274 reported Gradle's daemon-expiry warning. Keep worker parallelism disabled on the 4 GB hosted runner unless resource measurements justify changing it.

Buildkite #1274 successfully compiled `:app:assembleDebugAndroidTest` and assembled the Debug APK. Its JVM test and lint-model tasks could not resolve Robolectric's `nativeruntime-dist-compat:1.0.20` artifact because Maven Central returned HTTP 429. This is a repository rate-limit failure, not a failed test assertion or Android source compilation error.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.


## APK archive workflow

Every Buildkite run archives the generated Debug APK directly as a Buildkite artifact. No GitHub Release, version publication, release tag, or GitHub release token is required.

When an APK exists, the EXIT handler creates and uploads the APK, `SHA256SUMS`, and `BUILD-INFO.txt` from that same build. Each upload is retried up to three times. A failed APK or metadata upload makes the step fail and is reported explicitly; test reports are uploaded separately and cannot turn a failed APK archive into a success. If the build fails after producing an APK, the EXIT handler still attempts to archive it, while the overall Buildkite result remains failed.

After a build, verify all three artifacts under that exact Buildkite build's **Artifacts** tab. Recompute the APK SHA-256 after download and compare it with `SHA256SUMS`; confirm the source commit and branch in `BUILD-INFO.txt`. A green build alone is not proof that the APK artifact is present and complete.

The Buildkite artifact is the build output archive, not a public app release. Version classification, canonical APK selection, and repository release indexes are maintained separately when explicitly required.


## BuildConfig generation

The app module explicitly enables `android.buildFeatures.buildConfig` because application code reads `BuildConfig.VERSION_NAME`. Android Gradle Plugin 8 does not generate the class by default when this feature is disabled; keep this setting enabled unless all `BuildConfig` references are removed deliberately.


## Robolectric on the ARM64 CI host

The Android JVM tests use Robolectric with the app manifest's target SDK (API 35). Robolectric 4.14.1 did not provide the Linux ARM64 native runtime needed for Android V/API 35, so the ARM64 CI host failed during `DefaultNativeRuntimeLoader` initialization before affected test bodies ran. Robolectric 4.18 added Linux ARM64 native-runtime support for API 35–37; the project pins the compatible patch release 4.18.1. See the [Robolectric 4.18 release notes](https://github.com/robolectric/robolectric/releases/tag/robolectric-4.18), [4.18.1 release notes](https://github.com/robolectric/robolectric/releases/tag/robolectric-4.18.1), and [compatibility table](https://robolectric.org/compatibility_table/).

The CI archive handler copies `app/build/outputs/apk/debug`, `app/build/reports`, and `app/build/test-results` out of the stopped container before cleanup. It also generates one `CI-DIAGNOSTICS.txt` artifact aggregating every JUnit failure/error, Android Lint issue, Python bridge failure marker, Gradle dependency/compiler diagnostic and task outcome. Complete Python/Gradle console logs and original XML/HTML reports remain available for deeper inspection. A failed test run can therefore still provide consolidated diagnostics and, when assembly succeeds, the APK plus SHA-256 metadata. Copy failures for required outputs and failed report uploads fail the CI step. The exit handler requires the consolidated summary, Gradle HTML report and at least one JUnit `TEST-*.xml` file before successful artifact collection.


## Robolectric pixel-rendering assertions

The rounded gradient-surface test uses `@GraphicsMode(GraphicsMode.Mode.NATIVE)` because it reads actual ARGB pixels from a Bitmap after drawing. Robolectric's legacy graphics shadow path does not reliably rasterize the custom Canvas `drawRoundRect` implementation; a zero-alpha pixel there is not evidence that Android's Canvas failed to draw. Keep both pixel assertions active: the outer corner must remain transparent and the center must be fully opaque. Other unit tests retain the default graphics mode. Drawable implementation-class checks are not used as a proxy for rendering correctness; the suite verifies the visible contrast and pixel output instead.


## Custom drawable contrast sampling

Custom surface Drawables that paint their own fills or gradients implement `SurfaceColorProvider` so the shared text-contrast pass evaluates the actual base fill and gradient stops. Keep the contrast guard independent of concrete framework Drawable classes; preserve the 4.5:1 minimum against every sampled opaque surface color.
