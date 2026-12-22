# APK 二进制归档

本目录只保存已通过构建的原始 APK 文件及其来源/完整性清单。文件名使用 Buildkite 构建编号，禁止覆盖不同构建的二进制。

## 当前归档状态

| 构建 | 应用版本 | APK 本体 | 来源/完整性清单 | 状态 |
|---|---|---|---|---|
| #21 | 历史初始版 | [Build-021-app-debug.apk](Build-021-app-debug.apk) | [Build-021-manifest.json](Build-021-manifest.json) | 已入库 |
| #70 | 0.2.2 / code 4 | [Build-070-app-debug.apk](Build-070-app-debug.apk) | [Build-070-manifest.json](Build-070-manifest.json) | 已归档 |
| #138 | 0.2.3 / code 6 | [Build-138-app-debug.apk](Build-138-app-debug.apk) | [Build-138-manifest.json](Build-138-manifest.json) | 已归档 |
| #187 | 0.2.5 / code 8 | [Build-187-app-debug.apk](Build-187-app-debug.apk) | [Build-187-manifest.json](Build-187-manifest.json) | 已归档 |

三个 APK 均已写入当前分支 `feature/0.2.5-ui-permissions-chat` 的 Git tree，并保留各自来源构建/Release 的原始信息。#70、#138、#187 的 APK 字节均已通过来源 SHA-256 校验；各 manifest 记录文件大小、SHA-256 与 Git blob SHA。

- Build #70：67,610,240 bytes；SHA-256 `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`。
- Build #138：67,626,608 bytes；SHA-256 `35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`。来源 Release：[v0.2.3-test](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.3-test)。
- Build #187：67,642,988 bytes；SHA-256 `d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f`。

## 归档规则

每个构建配套 `Build-NNN-manifest.json`。只有 APK 字节实际写入 Git tree，且来源 SHA-256、文件大小与 Git blob 信息均核验后，才可标记为 archived。Buildkite Artifact、GitHub Release asset 与本目录普通文件是不同存储位置，必须分别记录。

## 后续自动发布与镜像

当前流水线在 `main`、`fix/android-theme-resource-linking`、`feature/0.2.5-ui-permissions-chat` 三个指定分支的普通构建完整成功后，会自动发布测试版 GitHub Release，并将本次 Build 编号 APK 镜像进 `insurance/`。因此后续符合条件的新构建不需要再手动补档；历史补档、CI 失败或分支迁移时才使用专用归档入口。

历史 Buildkite Artifact 无重编译归档使用 `ARCHIVE_EXISTING_BUILDKITE_BUILDS`；既有 GitHub Release 镜像使用 `ARCHIVE_EXISTING_RELEASE_TAG`。归档任务在 Docker/Gradle 之前早退，不重新编译、不安装 APK。需要的凭据通过 Buildkite Secret 提供，不得写入仓库或聊天。
