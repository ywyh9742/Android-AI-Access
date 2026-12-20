# Release archive

This directory contains the retained Build #21 starting-point artifact record, the Build #14 repair APK download record, and general traceability documentation.

## Retained archive

- `initial-version/Build-021-app-debug.apk.link.json`: Buildkite source-artifact lookup record for Build #21.
- `../insurance/Build-021-app-debug.apk`: archived APK binary.
- `../insurance/Build-021-manifest.json`: APK integrity and build metadata.

## Repair build

- `repair-version/build-014/`: Buildkite #14 repair APK record and fixed artifact download link. The APK remains hosted by Buildkite; the repository records its source URL, build/job/artifact IDs, commit and SHA-256. Build #14 is a CI build number, not the Android app version. Device verification is still pending.

## General documentation

- `INDEX.md`: retained archive index.
- `TRACEABILITY.md`: artifact provenance and traceability conventions.
- `manifest.json`: machine-readable metadata for the retained Build #21 artifact.

Build #21 remains the retained starting-point archive. Build #14 is separately recorded as a repair build; its successful CI result does not imply real-device verification. Consult each build's evidence.
