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

The repository location of the pipeline file does not prove which path is configured in the Buildkite web interface. Confirm the pipeline's configured YAML path there before relying on automatic builds.

## What local validation does not prove

A successful run proves compilation, JVM tests, lint, and debug APK packaging in that environment. It does not replace emulator or physical-device tests for BLE hardware, MediaProjection, accessibility behavior, background execution, or OEM-specific Android behavior.


## APK archive workflow (required for every test/release build)

**Do not treat a green Buildkite build as an archived APK.** The pipeline currently uploads build artifacts to Buildkite; the checked-in `config/.buildkite/pipeline.yml` does not publish GitHub Releases or update the repository's release index. A Buildkite environment variable by itself does not enable mirroring unless the checked-in pipeline explicitly consumes it.

### 1. Freeze the build identity

Before triggering or rerunning a build, record:
- app `versionName` and `versionCode` from `development/android/app/build.gradle.kts`;
- exact source commit SHA and branch;
- Android project Git tree SHA for that commit;
- intended Buildkite build number and archive tag (for example, `v0.2.9-test-build-679`).

Never rebuild from the moving `main` branch when the goal is to archive an earlier build. Rerun the exact source commit/branch. If that commit is no longer buildable, report the blocker and obtain a new explicitly identified build; do not silently substitute newer source.

### 2. Obtain and verify the APK

After Buildkite reports Passed, open that build's **Artifacts** and retrieve the APK, `SHA256SUMS`, and `BUILD-INFO.txt`. Verify that:
- all three artifacts belong to the same Buildkite build/job;
- the APK path is `development/android/app/build/outputs/apk/debug/app-debug.apk`;
- the SHA-256 in `SHA256SUMS` matches the actual APK bytes (recompute after download);
- `BUILD-INFO.txt` commit and branch match the frozen source identity;
- APK package metadata reports the expected `versionName` / `versionCode`.

If the artifact is unavailable, expired, incomplete, or fails any check, **rerun Buildkite against the exact same source commit** and repeat this verification. A rerun creates a new Buildkite build number; record the new number and hash, and mark the old build as historical. Never claim the rerun is byte-identical without comparing hashes.

### 3. Publish one canonical GitHub Release asset

Create or update the release tag for the app version and selected Buildkite build, then attach the verified APK, `SHA256SUMS`, and `BUILD-INFO.txt`. Use a stable, build-specific filename and URL. Do not overwrite a different build's asset or create multiple canonical APK links for the same app version. Older builds remain historical evidence only.

**Automation now implemented in** `config/.buildkite/pipeline.yml`: after all tests, lint, and APK assembly succeed, the EXIT handler uploads the APK/SHA256SUMS/BUILD-INFO.txt to Buildkite and publishes those same verified files as a prerelease in `ywyh9742/Android-AI-Access`. The release tag is `v<versionName>-test-build-<Buildkite build number>`; the publisher reads versionName/versionCode from the checked-out build's Gradle file, verifies the APK hash and BUILD-INFO commit, and refuses to overwrite existing assets.

Required Buildkite secret: `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`. It must have permission to create releases and upload release assets in the target repository (Contents: read/write). Configure it in Buildkite's secret/environment settings; do not put its value in YAML, commands, logs, commits, or chat. Missing secret or any publication/API failure makes the Buildkite step fail rather than silently leaving an unarchived green build. The publisher runs inside the same Docker image and receives only the required environment variables.

A successful pipeline publication is the automated upload step, but archive completion still requires reopening the GitHub Release and verifying the APK download bytes, SHA-256, size, source provenance, and repository indexes. If a run partially creates a release and fails before all assets upload, do not overwrite an existing asset: rerun under a new Buildkite build number and mark the partial release as historical/incomplete.

### 4. Update repository records in the same task

Update `release/INDEX.md`, `release/README.md`, `release/manifest.json`, `release/source-code/README.md` (only when a source snapshot is required), `index/FILE-CATALOG.md`, and the relevant test ledger. Record:
- the single canonical APK URL for that app version;
- Buildkite build/job/artifact IDs and release tag;
- app versionName/versionCode, exact source commit and Android tree SHA;
- exact APK byte size and verified SHA-256;
- CI result separately from emulator/device result;
- any prior build retained as historical evidence and why it is not canonical.

For versions whose policy is APK + test record only, do not create a source snapshot. For versions requiring source, snapshot only the exact Android tree. Never infer missing source from a nearby commit.

### 5. Close the archive gate

A version is **archived** only when the canonical GitHub APK URL works, the downloaded bytes match the recorded SHA-256 and size, source provenance satisfies that version's policy, and the index/manifest/ledger agree. CI Passed alone is not archive completion; archive completion alone is not real-device acceptance.
