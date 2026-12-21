# Release archive

This directory stores version records, build provenance, and immutable source snapshots. APK binaries are stored separately in [`insurance/`](../insurance/README.md).

## Current test candidate

- App version: `0.2.3` (`versionCode=6`), source branch: `fix/android-theme-resource-linking`.
- Latest known successful build: Buildkite #119, commit `0299220963d710fb89ea4da7b80ded75fab841b5`; [build details](https://buildkite.com/ywyh9742/android-ai-access/builds/119).
- Build #119 APK was attached to an accidentally-created GitHub Release. The replacement pipeline mirrors its APK into `insurance/Build-119-app-debug.apk` before removing that Release and its tag. This remains pending until the next successful Buildkite run completes.
- The same pipeline attempts to backfill Build #70 and #109 from their retained Buildkite artifacts. If an artifact is unavailable, its mirror remains explicitly pending.
- Future successful builds upload `insurance/Build-NNN-app-debug.apk` and `insurance/Build-NNN-manifest.json`; the manifest records the exact app version, source commit, byte size, SHA-256, Git blob SHA, and download address.
- GitHub Releases are not used for APK distribution. Buildkite Artifacts remain as secondary build evidence and are subject to their own retention/access rules.

## Version and build numbering

- `versionName` is the user-facing Android version; `versionCode` is the monotonically increasing Android update code.
- Buildkite build numbers are CI run identifiers, not Android app versions.
- Build #96 failed; because artifact presence was not verified, `versionCode=5` remains reserved and is not reused.
- Build #70 is the previous `0.2.2` test package. Its device installation/startup was user-reported as successful; follow-up UI issues are recorded in [the device field test](../fixes/DEVICE-FIELD-TEST-2026-12-21.md).

## Existing package and source archives

- Build #21 original APK: [`insurance/Build-021-app-debug.apk`](../insurance/Build-021-app-debug.apk)
- Build #21 integrity manifest: [`insurance/Build-021-manifest.json`](../insurance/Build-021-manifest.json)
- Build #70 source snapshot: [`source-code/repair-version/build-070/`](source-code/repair-version/build-070/)
- Build #14 repair source: [`source-code/repair-version/build-014/`](source-code/repair-version/build-014/)

See [`INDEX.md`](INDEX.md) for version navigation and [`manifest.json`](manifest.json) for machine-readable provenance.
