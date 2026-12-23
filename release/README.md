# Release archive

The canonical version ledger is [release/INDEX.md](INDEX.md); machine-readable provenance is [manifest.json](manifest.json). These repository files are the offline source of truth for current status, source provenance, hashes and test evidence. External GitHub/Buildkite records may be used during maintenance to recover evidence, but relevant results must be copied into repository records so readers do not need to open those pages. A missing repository entry is an unresolved evidence gap, not proof that the remote artifact never existed.

## Restored historical test versions

The historical APKs for 0.2.3–0.2.6 were recovered from existing GitHub Releases. Their single canonical download links, exact source commits, sizes, recorded SHA-256 values and evidence notes are maintained in the [offline release index](INDEX.md) and [recovery record](../fixes/0.2.3-0.2.6_ARCHIVE_RECOVERY_2026-12-24.md). This README intentionally does not duplicate the version table.

## Version identity rule (mandatory)

- The application semantic version is the only version identity shown to users and used as the primary key for version tables, archive grouping, and development status: test `0.0.x`, formal `0.x.0`, actual public release `x.0.0`.
- Buildkite/GitHub Actions run numbers, Job IDs, Artifact IDs, commit SHAs and Release build suffixes are provenance only. They are never software versions, never primary version labels, and never a basis for version ordering. Never report `Build #679` as a version.
- If the APK's embedded `versionName`/`versionCode` cannot be verified, label it `application version unknown (historical build evidence)`; do not infer a version from a build number, branch name, filename or nearby record.
- Keep build identifiers only inside the relevant app-version entry's provenance/history details. Historical references remain intact but must not be presented as versions.

## Archive rules

- One canonical APK download per app version; older builds remain historical evidence.
- Keep the exact source commit/tree reference with the APK.
- Keep CI, emulator and physical-device acceptance as separate statuses.
- APK archive is backup and recovery, not a public-release workflow. GitHub Release records that already exist are preserved as historical download locations; do not create new Releases or tags just for backup.
- “Not listed in the index” means index gap, not “file does not exist”. Check the full repository tree, Releases API, Buildkite artifacts and historical records before reporting absence. Record the recovered evidence locally; routine version-state lookup must work from repository files alone.

See [source archive index](source-code/README.md) and [traceability rules](TRACEABILITY.md).
