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


## 0.2.2 / Buildkite #762

- APK（64.5 MB）：[Buildkite Artifact 下载](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/762/jobs/01a2a48b-441d-45fe-a393-1f2a6f7381cc/artifacts/01a2a48e-8d29-498c-b1e4-5017beea056a)
- 精确源码 commit：[`446069d65c88660f428c93d6988629d33c8579b5`](https://github.com/ywyh9742/Android-AI-Access/tree/446069d65c88660f428c93d6988629d33c8579b5/development/android)；[源码 ZIP](https://github.com/ywyh9742/Android-AI-Access/archive/446069d65c88660f428c93d6988629d33c8579b5.zip)
- CI Passed（3m41s）；versionName 0.2.2 / versionCode 4。实机验收待测。
- 源码核验：精确触发 commit `446069d65c88660f428c93d6988629d33c8579b5`；Android 子树 SHA `a27117aa9af00ccc44f35b40311b0e5c30e415df`，102 个文件。与其父提交（Manifest 修复提交）逐文件一致，确认构建源码包含主题修复；触发提交本身只增加 WORK-LOG 记录。
- 追溯详情：[Build #762 记录](../fixes/0.2.2_BUILD_762_ARCHIVE_2026-12-24.md)。