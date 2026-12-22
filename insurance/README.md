# APK 二进制归档

本目录只保存已通过构建的原始 APK 文件及其来源/完整性清单。文件名使用 Buildkite 构建编号，禁止覆盖不同构建的二进制。

## 当前归档状态

| 构建 | 应用版本 | APK 本体 | 来源/完整性清单 | 状态 |
|---|---|---|---|---|
| #21 | 历史初始版 | [Build-021-app-debug.apk](Build-021-app-debug.apk) | [Build-021-manifest.json](Build-021-manifest.json) | 已入库 |
| #70 | 0.2.2 / code 4 | [Build-070-app-debug.apk](Build-070-app-debug.apk) | [Build-070-manifest.json](Build-070-manifest.json) | 已归档 |
| #138 | 0.2.3 / code 6 | [Build-138-app-debug.apk](Build-138-app-debug.apk) | [Build-138-manifest.json](Build-138-manifest.json) | 已归档 |
| #187 | 0.2.5 / code 8 | [直接下载 APK](https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/feature/0.2.5-ui-permissions-chat/insurance/Build-187-app-debug.apk) | [Build-187-manifest.json](Build-187-manifest.json) | 已归档 |

三个 APK 均已写入当前分支 `feature/0.2.5-ui-permissions-chat` 的 Git tree，并保留各自来源构建/Release 的原始信息。#70、#138、#187 的 APK 字节均已通过来源 SHA-256 校验；各 manifest 记录文件大小、SHA-256 与 Git blob SHA。

- Build #70：67,610,240 bytes；SHA-256 `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`。
- Build #138：67,626,608 bytes；SHA-256 `35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`。来源 Release：[v0.2.3-test](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.3-test)。
- Build #187：67,642,988 bytes；SHA-256 `d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f`。

## APK 下载说明

- **所有测试版安装包总入口：** [GitHub Releases](https://github.com/ywyh9742/Android-AI-Access/releases)。以后每次成功构建自动生成测试 Release，直接进入该页面找最新测试版，在 Assets 中点击 `.apk` 文件下载。

- **下载时优先点击“直接下载 APK”或 GitHub Release 的 APK 附件链接，不要点文件名进入 `blob` 预览页。** 约 64 MB 的 APK 属于二进制大文件，GitHub 网页可能显示“Sorry… we can’t show files that are this big”；这是网页预览限制，不代表 APK 丢失或损坏。
- 当前 #187 的直接下载地址：<https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/feature/0.2.5-ui-permissions-chat/insurance/Build-187-app-debug.apk>。打开后若浏览器未自动保存，使用浏览器菜单中的“下载/保存链接”；不要把 APK 当网页预览。
- 后续构建以 GitHub Release 的 `browser_download_url` 作为首选下载入口，`insurance/` 中的 Raw 文件作为备用入口；每次归档必须同时验证 Release 资产下载、SHA-256 与仓库镜像一致。未生成可用下载入口时不得宣告发布完成。

## 归档规则

## 日常上传流程（默认自动）

1. 将应用源码提交并推送到以下任一已接入分支：`main`、`fix/android-theme-resource-linking`、`feature/0.2.5-ui-permissions-chat`。
2. 等待 Buildkite 完整通过 Python 分析桥单测、Android 单测、Lint 和 Debug APK 组装。
3. CI 成功后自动上传 APK、`BUILD-INFO.txt`、`SHA256SUMS` 到测试版 GitHub Release。
4. 随后自动下载该 Release 资产、重新计算并核对 SHA-256，按 Buildkite 编号写入本目录，同时更新对应 manifest 并提交 Git。
5. 检查 Buildkite 最终为 Passed，且本目录出现 APK 与 `mirror_status: archived` 的 manifest，才算完成。

**日常不需要手动上传 APK。** 自动流程不安装 APK、不修改 APK 字节，也不修改 Android 应用源码。Buildkite Artifact、GitHub Release asset 和本目录 Git 文件是三个不同位置；仅前两者存在不代表已归档。

## 异常/历史补档入口

- 已存在测试 Release：在 Buildkite 新建一次任务，选择目标归档分支，设置 `ARCHIVE_EXISTING_RELEASE_TAG=v版本-test`。流水线会在 Docker/Gradle 前执行镜像，不重新编译。
- 已存在 Buildkite Artifact：使用 `ARCHIVE_EXISTING_BUILDKITE_BUILDS=构建编号`。当前下载脚本显式登记了 #70、#187 的来源 Artifact ID 和摘要；其他历史 Build 不能直接假设已支持，需先核实来源并将元数据纳入脚本。
- 仅当原始构建/Release 无法使用且 APK 确实缺失时，才考虑增加独立上传入口；不得跳过 SHA-256 校验，不得覆盖同名不同摘要的旧 APK。

Buildkite Secrets：`ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` 用于 Release/仓库写入；`ARTIFACTS_READ_TOKEN`（仅 `read_artifacts`）用于读取历史 Buildkite artifacts。凭据只保存在 Buildkite Secret 中，不写入仓库、命令记录或聊天。


每个构建配套 `Build-NNN-manifest.json`。只有 APK 字节实际写入 Git tree，且来源 SHA-256、文件大小与 Git blob 信息均核验后，才可标记为 archived。Buildkite Artifact、GitHub Release asset 与本目录普通文件是不同存储位置，必须分别记录。

## 后续自动发布与镜像

当前流水线在 `main`、`fix/android-theme-resource-linking`、`feature/0.2.5-ui-permissions-chat` 三个指定分支的普通构建完整成功后，会自动发布测试版 GitHub Release，并将本次 Build 编号 APK 镜像进 `insurance/`。因此后续符合条件的新构建不需要再手动补档；历史补档、CI 失败或分支迁移时才使用专用归档入口。

历史 Buildkite Artifact 无重编译归档使用 `ARCHIVE_EXISTING_BUILDKITE_BUILDS`；既有 GitHub Release 镜像使用 `ARCHIVE_EXISTING_RELEASE_TAG`。归档任务在 Docker/Gradle 之前早退，不重新编译、不安装 APK。需要的凭据通过 Buildkite Secret 提供，不得写入仓库或聊天。
