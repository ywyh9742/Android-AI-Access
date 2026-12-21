# Release archive

This directory separates release installables from immutable source snapshots.

## Current test build (pending verification)
- Buildkite #67 is running the Android unit tests, lint, and debug APK build: [build details](https://buildkite.com/ywyh9742/android-ai-access/builds/67).
- Source branch: `fix/android-theme-resource-linking`; commit: `76730e69b07d65d6af4e9257c88f5a0ce9256b55`.
- App version: `0.2.2` (`versionCode=4`). Build number `67` is not the app version.
- Status: **pending**. Test results, APK artifact, SHA-256, and device installation/startup have not been verified.
- This is a build-in-progress pointer, not a release record. Add artifact and immutable source-snapshot records only after the actual Buildkite source commit and artifact metadata have been verified under `TRACEABILITY.md`.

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
