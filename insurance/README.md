# APK 二进制归档

本目录只保存已通过构建的原始 APK 文件及其来源/完整性清单。文件名使用 Buildkite 构建编号，禁止覆盖不同构建的二进制。

## 当前归档状态

| 构建 | 应用版本 | APK 路径 | 状态 |
|---|---|---|---|
| #21 | 历史初始版 | `Build-021-app-debug.apk` | 已入库 |
| #70 | 0.2.2 / code 4 | 待下载镜像 | pending |
| #138 | 0.2.3 / code 6 | `Build-138-app-debug.apk` | Release 已上传；普通文件镜像待执行 |

每个构建配套 `Build-NNN-manifest.json`。只有 APK 字节写入 Git tree 并完成 SHA-256 与 Git blob SHA 校验后，才可标记为 archived。Release 附件和 Buildkite Artifact 均不等于本目录中的普通文件。

Build #138 的无重编译镜像入口：`config/.buildkite/mirror-github-release-apk.sh`；在 Buildkite 新建一次构建并设置 `MIRROR_EXISTING_RELEASE_TAG=v0.2.3-test`，该分支只下载、校验、提交，不运行 Gradle。
