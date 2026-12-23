# Release archive

The canonical version ledger is [release/INDEX.md](INDEX.md); machine-readable provenance is [manifest.json](manifest.json). These repository files are the offline source of truth for current status, source provenance, hashes and test evidence. External GitHub/Buildkite records may be used during maintenance to recover evidence, but relevant results must be copied into repository records so readers do not need to open those pages. A missing repository entry is an unresolved evidence gap, not proof that the remote artifact never existed.

## Restored historical test versions

The following APKs were present in GitHub Releases but had been omitted from the previous index. They are now restored as one canonical download per app version:

| Version | Build | APK | Exact source commit |
|---|---:|---|---|
| 0.2.3 | #138 | [Download](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.3-test/Android-AI-Access-0.2.3-test.apk) | [d68e8483](https://github.com/ywyh9742/Android-AI-Access/tree/d68e84831906c5933dd006dfeea279b74e01bfcc/development/android) |
| 0.2.4 | #166 | [Download](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.4-test/Android-AI-Access-0.2.4-test.apk) | [95fa63a2](https://github.com/ywyh9742/Android-AI-Access/tree/95fa63a2a6db388863eeb273d6f53fcaf5c08871/development/android) |
| 0.2.5 | #404 | [Download](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.5-test-build-404/Android-AI-Access-0.2.5-test-build-404.apk) | [8601f574](https://github.com/ywyh9742/Android-AI-Access/tree/8601f5745e76a80d1f2cf882750c617c0c14a091/development/android) |
| 0.2.6 | #444 | [Download](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.6-test-build-444/Android-AI-Access-0.2.6-test-build-444.apk) | [046c5181](https://github.com/ywyh9742/Android-AI-Access/tree/046c51816299c6d5bbd8ab7bac60d1242cd6b456/development/android) |

Evidence, sizes, SHA-256 values and historical Release counts: [recovery record](../fixes/0.2.3-0.2.6_ARCHIVE_RECOVERY_2026-12-24.md).

## Archive rules

- One canonical APK download per app version; older builds remain historical evidence.
- Keep the exact source commit/tree reference with the APK.
- Keep CI, emulator and physical-device acceptance as separate statuses.
- APK archive is backup and recovery, not a public-release workflow. GitHub Release records that already exist are preserved as historical download locations; do not create new Releases or tags just for backup.
- “Not listed in the index” means index gap, not “file does not exist”. Check the full repository tree, Releases API, Buildkite artifacts and historical records before reporting absence. Record the recovered evidence locally; routine version-state lookup must work from repository files alone.

See [source archive index](source-code/README.md) and [traceability rules](TRACEABILITY.md).
