# Release archive

This directory separates release installables from immutable source snapshots.

## Latest test build: Buildkite #70
- **Passed** in 3m 44s: Python bridge unit tests, Android JVM unit tests, lint, and debug APK assembly. [Build details](https://buildkite.com/ywyh9742/android-ai-access/builds/70).
- Source branch: `fix/android-theme-resource-linking`; build source commit: `4a4cfb64fa94c14370eaf2f86310b421a2534f58`; resource fix commit: `7f95c12ff146112797700f296e37117c94ccc4d8`.
- App version: `0.2.2` (`versionCode=4`). Build number `70` is not the app version.
- APK artifact is finished. Buildkite displays SHA-256 `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`; local re-download/recalculation and mirroring into `insurance/` remain pending. See `repair-version/Build-070-app-debug.apk.link.json` and `../insurance/Build-070-manifest.json`.
- Immutable source snapshot: 100 Android project files copied by Git blob identity from the exact Build #70 source commit into `source-code/repair-version/build-070/`.
- Device installation/startup: **user-reported passed**; the app opens and no crash was observed in this test. Screen recognition, UI overflow, readiness panels, permission navigation and model-catalog issues remain open; see [Build #70 device field test](../fixes/DEVICE-FIELD-TEST-2026-12-21.md).
- Stable package locator: [Buildkite artifact page](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/70/jobs/01a298af-a5a7-4a78-bb49-a2b89cb77d7f/artifacts/01a298b2-fcf0-4334-9b78-a130036f5a9b); [artifact-list API](https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds/70/artifacts). These are stable lookup addresses, not a permanent unauthenticated direct-download guarantee; Buildkite permissions and artifact retention still apply.

### Earlier test run
Buildkite #67 is retained as the earlier CI run for the resource fix. Build #70 is the successful run against the final indexed source commit: [Build #67](https://buildkite.com/ywyh9742/android-ai-access/builds/67).

## Current test candidate

- App version: `0.2.3` (`versionCode=6`).
- Provider model discovery reads paginated catalogs where the provider endpoint supports it. Each add action stores exactly one model; multiple models from the same provider are independent chat choices. Legacy single-model settings migrate automatically.
- Buildkite #96 failed; because artifact presence was not verified, `versionCode=5` is reserved and not reused.
- Buildkite #97 started for the model-selection source/test commit. Buildkite #100 is the latest run, started for commit `1b30b44475fffd667f66db24a34b2e6c29cafcdb`, which includes persistent catalog caching, saved-key reuse on subsequent discovery, and the final model-selection wording. Builds #97–#99 were earlier CI runs. The latest build is pending.
- Buildkite run numbers are CI sequence numbers, not Android app versions. See [versioning policy](../development/android/BUILDING.md#app-version-numbering).

## Install packages
- Build #21 original APK artifact lookup: `initial-version/Build-021-app-debug.apk.link.json`
- Mirrored Build #21 APK: `../insurance/Build-021-app-debug.apk`
- Build #21 integrity manifest: `../insurance/Build-021-manifest.json`
- Build #14 repair package records: `repair-version/`

## Source archives
- Source archive index: `source-code/README.md`
- Build #21 original source: `source-code/initial-version/build-021/` — exact source commit is still unverified; no guessed snapshot is stored.
- Build #14 repair source: `source-code/repair-version/build-014/` — 100 Android project files archived from commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`.

See `INDEX.md` for navigation and `manifest.json` for machine-readable provenance.
