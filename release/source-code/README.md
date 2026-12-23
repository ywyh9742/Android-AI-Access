# Source Code Archives

This directory stores immutable Android project source snapshots corresponding to builds. It is separate from installable APK and artifact records elsewhere under `release/`.

## Layout

- `initial-version/build-021/` — Build #21 lookup/description folder only; it contains a README, not an Android source snapshot. The APK binary is present at `insurance/Build-021-app-debug.apk` (67,593,852 bytes), with its Artifact lookup JSON at `release/initial-version/Build-021-app-debug.apk.link.json` and integrity manifest at `insurance/Build-021-manifest.json`. Exact source commit remains unverified; do not substitute the current development tree.
- `repair-version/build-014/` — Build #14 repair source. **Archived**: 100 Android project files copied blob-for-blob from source commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`.

## Historical build evidence (build identifiers are not versions)

- Historical build record #12 — user-confirmed as belonging to the formal track; the application's semantic version and APK identity remain unknown.
- Historical build record #14 — test/repair track; its source snapshot declares app version `0.2.1`, but the APK binary has not been independently checked.
- Historical build record #18 — test/automation evidence; embedded application version is unknown and no manual device acceptance evidence was found.
- Historical build record #21 — test/initial evidence; embedded application version and exact source remain unknown.

## Archive rules

1. Each build directory is immutable after verification.
2. Record the exact source commit, build number, artifact identity, and snapshot file count.
3. Never label a guessed or merely nearby commit as the build's source.
4. Continue development in `development/android/`; release snapshots remain independent.

See [release index](../INDEX.md) and [machine-readable manifest](../manifest.json).


## Recovered version snapshots

- **0.2.7 / Build #627** — [Android source snapshot](test-version/build-627/development/android/); exact source/release commit `9e8e40501d20230282923ca13cebfdb81384ee46`; Android tree `9802a136a0b7727f6aa4aa11be3f71cacb2795ba`. Immutable Git tree reference, not current development code.
- **0.2.8 / Build #644** — [Android source snapshot](test-version/build-644/development/android/); exact release target commit `df23224c6a822a9848be04273beef8354f6faa00`; Android tree `cfee1275f0477e72f855e205c63728dd0fca9c72`. Build #639 has the identical Android tree; one snapshot is shared.
- **0.2.3 / Build #138** — APK and exact source commit were recovered from GitHub Release `v0.2.3-test`; source commit `d68e84831906c5933dd006dfeea279b74e01bfcc`. No duplicate source snapshot is stored in this directory.

The single canonical APK download per app version is listed in [release index](../INDEX.md). Historical builds are evidence, not additional canonical downloads.


## Buildkite #762 / 0.2.2 对应源码

- 精确来源 commit：`446069d65c88660f428c93d6988629d33c8579b5`（main，Build #762 触发提交；Buildkite 页面显示的 commit）。
- **精确 Android 子树 SHA：** `a27117aa9af00ccc44f35b40311b0e5c30e415df`；递归 Git tree 中 `development/android/` 共 102 个文件。
- **修改链核验：** `2c17232` → `7b5a0d0` 只修改 AndroidManifest 主题引用；`7b5a0d0` → `446069d` 只修改 WORK-LOG。后一次提交前后 Android 子树 102 个文件的路径和 blob SHA 完全相同。因此 Build #762 对应的 Android 源码确实是带有 `@style/Theme.FAAR` 修复的那一版。
- [Android 工程源码浏览](https://github.com/ywyh9742/Android-AI-Access/tree/446069d65c88660f428c93d6988629d33c8579b5/development/android)
- [完整仓库源码 ZIP 下载](https://github.com/ywyh9742/Android-AI-Access/archive/446069d65c88660f428c93d6988629d33c8579b5.zip)
- APK：[Buildkite #762 Artifact](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/762/jobs/01a2a48b-441d-45fe-a393-1f2a6f7381cc/artifacts/01a2a48e-8d29-498c-b1e4-5017beea056a)。源码按 commit 固定，不复制一份与 Git 重复的快照。

## 0.2.10 / Buildkite #790 source

The exact source revision is `c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780` on `test/0.2.10-test-build-001`. The Android project tree SHA is `42221dd70378469ac17036b5a8343fdb0a2ae6be` (102 files; recursive tree not truncated). [Browse Android source](https://github.com/ywyh9742/Android-AI-Access/tree/c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780/development/android) · [Download repository ZIP](https://github.com/ywyh9742/Android-AI-Access/archive/c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780.zip). This immutable Git commit is the source archive; no duplicate source copy is created.


## Recovered source references: 0.2.3–0.2.6

These application versions have downloadable APKs and exact source commits recorded in their GitHub Release descriptions. Build identifiers below are provenance only, not version labels. Per the archive rule, source is referenced by immutable commit rather than copied again:

- **0.2.3 / #138** — `d68e84831906c5933dd006dfeea279b74e01bfcc`.
- **0.2.4 / #166** — `95fa63a2a6db388863eeb273d6f53fcaf5c08871`.
- **0.2.5 / #404** — `8601f5745e76a80d1f2cf882750c617c0c14a091`.
- **0.2.6 / #444** — `046c51816299c6d5bbd8ab7bac60d1242cd6b456`.

See [the recovery record](../../fixes/0.2.3-0.2.6_ARCHIVE_RECOVERY_2026-12-24.md) and [canonical release index](../INDEX.md). Older builds/releases remain historical evidence; only the selected build for each version is the canonical APK entry.
