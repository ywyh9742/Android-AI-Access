# APK 二进制归档

本目录只保存已通过构建的原始 APK 文件及其来源/完整性清单。文件名使用 Buildkite 构建编号，禁止覆盖不同构建的二进制。

## 当前归档状态

| 构建 | 应用版本 | APK 本体 | 来源/完整性清单 | 状态 |
|---|---|---|---|---|
| #21 | 历史初始版 | [Build-021-app-debug.apk](Build-021-app-debug.apk) | [Build-021-manifest.json](Build-021-manifest.json) | 已入库 |
| #70 | 0.2.2 / code 4 | 尚未入库 | [Build-070-manifest.json](Build-070-manifest.json) | pending |
| #138 | 0.2.3 / code 6 | `Build-138-app-debug.apk`（目标路径） | [Build-138-manifest.json](Build-138-manifest.json) | Release 已上传；普通文件镜像待执行 |
| #187 | 0.2.5 / code 8 | `Build-187-app-debug.apk`（目标路径） | [Build-187-manifest.json](Build-187-manifest.json) | Buildkite Artifact 已上传；仓库二进制镜像待执行 |

Build #138 当前 Release 下载入口：[v0.2.3-test](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.3-test)。

Build #187（0.2.5 / code 8）已通过完整 CI，APK 为 64.5 MB：[Buildkite Artifact](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/187/jobs/01a299f4-7750-4712-83fc-0a0af213a74c/artifacts/01a299f8-265c-4c4d-b955-ec6b881011e5)；来源与状态见 [Build-187-manifest.json](Build-187-manifest.json)。Build #187 的原始 APK 已于 2026-12-22 通过三方 SHA-256 校验并写入 Git tree；Build #70 与 #138 的 APK 本体仍待归档。

每个构建配套 `Build-NNN-manifest.json`。只有 APK 字节写入 Git tree 并完成 SHA-256 与 Git blob SHA 校验后，才可标记为 archived。Release 附件和 Buildkite Artifact 均不等于本目录中的普通文件。

## APK 自动发布与转存规则

不要默认要求用户手动下载并上传 APK。历史 Buildkite #138 已通过现有流水线自动发布 APK、`BUILD-INFO.txt` 与 `SHA256SUMS` 到 GitHub Release；历史 #119 也存在自动发布记录。处理新构建（如 #187）时，应先核对该构建的自动发布状态，并检查现有流水线能否复用发布或转存机制；只有确认自动通道不可用且二进制确实缺失后，才向用户提出人工上传。注意：Buildkite Artifact、GitHub Release asset 和本目录/Git tree 普通文件是三个不同位置，必须分别记录，不能把 Release 上传误记为普通文件已入库。

## 历史 Buildkite Artifact 无重编译归档

已新增 `config/.buildkite/archive-buildkite-apks.sh`，并在 `config/.buildkite/pipeline.yml` 增加独立归档入口。手动运行 Buildkite 时可一次设置 `ARCHIVE_EXISTING_BUILDKITE_BUILDS=70,187` 与 `ARCHIVE_EXISTING_RELEASE_TAG=v0.2.3-test`，同一归档任务会在 Docker/Gradle 之前退出：先下载 #70/#187 的原始 APK、`BUILD-INFO.txt` 与 `SHA256SUMS` 并核验，再镜像 #138 的既有 GitHub Release APK；三个版本都提交到当前目标分支。已有文件只有在 SHA-256 完全一致时才跳过；不同则拒绝覆盖。

该入口需要 Buildkite Secret `ARTIFACTS_READ_TOKEN`（仅需 `read_artifacts`）以及现有 GitHub Secret `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`（用于推送归档提交）。不要把 Token 写入仓库或发到聊天中。该任务不会安装 APK，也不会重新编译。

当前 0.2.5 分支后续成功构建已纳入现有自动发布/镜像分支条件：构建通过后自动更新测试版 Release 并将本次 Build 编号 APK 镜像进 `insurance/`。历史 #70/#138/#187 可在同一次无重编译归档任务中完成；#138 的 Release 来源分支仍会在 manifest 中如实记录，归档文件可提交到当前目标分支。

## 无重编译镜像

单独镜像 #138 时仍可使用 `MIRROR_EXISTING_RELEASE_TAG=v0.2.3-test`。与 #70/#187 合并处理时，使用上面的 `ARCHIVE_EXISTING_RELEASE_TAG` 变量。Build #138 的镜像脚本：`config/.buildkite/mirror-github-release-apk.sh`。在 Buildkite 的 `android-ai-access` Pipeline 中，选择分支 `fix/android-theme-resource-linking`，新建一次 Build 并设置环境变量 `MIRROR_EXISTING_RELEASE_TAG=v0.2.3-test`。该分支只下载已发布 APK、核验 `BUILD-INFO.txt` 与 `SHA256SUMS`、提交到本目录；会在 Docker/Gradle 之前退出，不会重新编译。镜像提交带 `[skip ci]`，不会再次触发构建。
