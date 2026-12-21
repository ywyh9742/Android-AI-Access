# Release archive

This directory separates release installables from immutable source snapshots.

## Install packages
- Build #21 original APK artifact lookup: `initial-version/Build-021-app-debug.apk.link.json`
- Mirrored Build #21 APK: `../insurance/Build-021-app-debug.apk`
- Build #21 integrity manifest: `../insurance/Build-021-manifest.json`
- Build #14 repair package records: `repair-version/`
- Build 015 / FAAR 0.2.2 APK: **pending** — no verified Buildkite artifact is registered yet.

## Source archives
- Source archive index: `source-code/README.md`
- Build #21 original source: `source-code/initial-version/build-021/` — exact source commit is still unverified; no guessed snapshot is stored.
- Build #14 repair source: `source-code/repair-version/build-014/` — 100 Android project files archived from commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`.
- Build 015 repair record: `source-code/repair-version/build-015/` — FAAR 0.2.2 source commit `694713a39ff3d9a32af61928231248d897131955`; build, validation, APK artifacts, and immutable full-source snapshot remain pending.

See `INDEX.md` for navigation and `manifest.json` for machine-readable provenance.
