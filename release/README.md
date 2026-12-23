# Release archive

Version classification and test/acceptance status are tracked separately. Build numbers are build identifiers, not application version numbers.

## Current classification

| Official | Test |
|---|---|
| Build #12 (official) | — |
| — | Build #14 (repair build) |
| — | Build #18 (automated CI test) |
| — | Build #21 (initial build; awaiting on-device acceptance) |

Build #21 remains a test candidate until installation, launch, and functional checks are completed. The user will decide whether to promote it afterward.

## Install packages and records
- Build #12 is classified as official, but its APK/Artifact file record is not currently present in the release archive index; no download entry is inferred.
- Build #21 APK: `../insurance/Build-021-app-debug.apk`
- Build #21 Artifact lookup: `initial-version/Build-021-app-debug.apk.link.json`
- Build #21 integrity manifest: `../insurance/Build-021-manifest.json`
- Build #14 repair source: `source-code/repair-version/build-014/`

## Build #18 automated test record
Buildkite #18 passed in 3m23s. Its triggering commit `62d92e4` documents the Build #14 APK-open failure; it is not verified as the APK source revision. CI ran `androguard-mcp-bridge` unittest, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug`. Debug APK SHA-256: `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f`. No manual install, launch, or device-operation evidence was found.

## Source archives
- Source archive index: `source-code/README.md`
- Build #21 test-candidate source: `source-code/initial-version/build-021/` — exact source commit remains unverified.
- Build #14 repair source: `source-code/repair-version/build-014/` — 100 Android project files from commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`.

See `INDEX.md` for navigation and `manifest.json` for machine-readable provenance.


## 0.2.7 / 0.2.8 唯一下载包

- 0.2.7：Build #627 — [下载 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.7-test-build-627/Android-AI-Access-0.2.7-test-build-627.apk)。
- 0.2.8：Build #644 — [下载 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.8-test-build-644/Android-AI-Access-0.2.8-test-build-644.apk)。**0.2.8 已有实机测试**：用户测试过历史构建 Build #639，点击屏幕检测授权并成功授权后，随后退出授权面板；Build #639 仅作为实测证据，不列为第二个版本下载入口。Build #644 是唯一归档下载包，尚无它自身的独立安装验收记录。
- 0.2.3 / Build #138 目前只列历史线索，不能视为 APK 与源码已完整入库。

详细反馈与哈希见 [版本补档记录](../fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md)。


## 0.2.9 测试进度

Buildkite #679 已通过构建、单元测试和 Lint，版本身份为 0.2.9 / versionCode 5，来源提交 `b337962f417dd1c115a32fe83de14ff3830dd049`，APK SHA-256：`8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`。APK 仍在 Buildkite Artifact，尚未镜像入主仓库；因此暂不提供下载链接或标记为已归档。测试阶段只保留 APK 与测试记录，不制作源码快照。进度见 [0.2.9 测试追踪台账](../fixes/0.2.9_TEST_TRACKING_2026-12-23.md)。


## 0.2.2 / Buildkite #776

- 当前唯一归档 APK（64.5 MB）：[Buildkite Artifact 下载](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/776/jobs/01a2a494-4abf-44c7-912a-11c4d23efbff/artifacts/01a2a497-93e3-4ad8-81e1-f9bb99c96430)
- 精确源码 commit：[`25576dac3fa333d4cabef6b5189ed5825409004e`](https://github.com/ywyh9742/Android-AI-Access/tree/25576dac3fa333d4cabef6b5189ed5825409004e/development/android)；[源码 ZIP](https://github.com/ywyh9742/Android-AI-Access/archive/25576dac3fa333d4cabef6b5189ed5825409004e.zip)
- CI Passed（3m41s）；versionName 0.2.2 / versionCode 4。Buildkite 页面显示 Artifact SHA-256：`cbd0071aa6b78d9a7676227954ea08c88ad5cb76a36430f84add0acd47dc09e7`（未本地复算）。
- Android 源码树 SHA `a27117aa9af00ccc44f35b40311b0e5c30e415df`，102 个文件，与 #762 已核验源码树一致。#762 保留为历史构建，不再作为下载入口。
- 实机验收待测。详细记录见 [Build #776 归档记录](../fixes/0.2.2_BUILD_776_ARCHIVE_2026-12-24.md)。


## APK handoff safety gate

A successful build or an available artifact does not make it the correct package for the current task. Before sharing any APK, verify the requested app version, Buildkite branch, full commit SHA, APK versionName/versionCode, relevant Manifest launcher activity, and that the artifact belongs to that exact build. Stop if any field mismatches or is unknown. The 2026-12-24 wrong-build incident is documented in [the incident record](../fixes/2026-12-24_APK-WRONG-BUILD-INCIDENT.md). Build #776 is a 0.2.2 historical package, not a 0.2.10 UI-fix package.


## 0.2.10 test build / Buildkite #790

- Canonical APK: [Download app-debug.apk (64.5 MB)](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/790/jobs/01a2a4a1-3ebe-4399-a42b-49a13b7ada4a/artifacts/01a2a4a4-9a08-466b-8539-42171771e975). This is the only 0.2.10 APK archive entry.
- App identity: versionName 0.2.10, versionCode 6; test track only (0.2.x), not an official 0.3.x version or public 1.0.0 release.
- Source: branch `test/0.2.10-test-build-001`, commit `c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780`; [Android project](https://github.com/ywyh9742/Android-AI-Access/tree/c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780/development/android), [repository ZIP](https://github.com/ywyh9742/Android-AI-Access/archive/c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780.zip). Android tree SHA `42221dd70378469ac17036b5a8343fdb0a2ae6be`, 102 files.
- Artifact SHA-256 as displayed by Buildkite: `cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5` (not independently recalculated); size shown: 64.5 MB.
- Buildkite #790 passed in 3m45s. Gradle and Manifest source checks confirm 0.2.10 / code 6 and `FaarHomeActivity` as launcher. On-device acceptance remains pending. See [archive evidence](../fixes/0.2.10_BUILD_790_ARCHIVE_2026-12-24.md).


### 0.2.10 Build #790 — UI acceptance failed

Buildkite #790 passed CI, but the user installed it and still reached the legacy control-center UI. The APK is retained as a historical traceable artifact only; it is **not approved as a successful UI-fix delivery**. Root cause: `FaarLegalActivity` still launched `FaarControlCenterActivity` after consent. The follow-up fix is tracked as test version 0.2.11.


## Buildkite #825 APK — identity verification pending

- [Download Build #825 APK (64.5 MB)](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/825/jobs/01a2a4d5-e896-478b-93ab-30aba7068e71/artifacts/01a2a4d9-469f-4f2b-99dd-f26957cefa8d). Buildkite-reported SHA-256: `4ff3083b3b03bd3292e837975ec6587e7e6ec60c85ee51992d81df349c70a6ab` (not independently recalculated).
- Build page branch: `test/0.2.12-test-build-001`; commit: `c6ffd154a45eebd29f17bd42622986ebcdcbc0b3`. The commit note relates to the 0.2.11 legal handoff fix, while the Buildkite page labels the branch 0.2.12. APK-internal version and Manifest have not been verified, so this is recorded as a pending-identity artifact, not yet assigned as the canonical APK for either app version.
- CI passed; emulator and device acceptance remain unverified. See `../fixes/BUILD_825_APK_ARCHIVE_PENDING_IDENTITY_2026-12-24.md`.
