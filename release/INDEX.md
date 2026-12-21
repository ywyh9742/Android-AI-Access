# Release 归档索引

发行区分为两类：**安装包归档**与**源码归档**。两者按版本对应，互不混放。

## 安装包归档

- 初始版本 Build #21：Artifact 记录 [Build-021-app-debug.apk.link.json](initial-version/Build-021-app-debug.apk.link.json)
- Build #21 APK：[insurance/Build-021-app-debug.apk](../insurance/Build-021-app-debug.apk)
- Build #21 完整性清单：[insurance/Build-021-manifest.json](../insurance/Build-021-manifest.json)
- 维修版本 Build #14：见 [Build #14 维修源码](source-code/repair-version/build-014/README.md)

## 历史构建与使用记录

- Buildkite #18 实验记录：**Passed**，耗时 **3m23s**；关联提交 `62d92e4`（提交说明为“Buildkite #14 APK unable to open”，属于记录 #14 APK 无法打开的文档提交，不应当作 #18 APK 源码版本）。CI 实际执行：`androguard-mcp-bridge` unittest、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug`。产物 Debug APK 约 64.5 MB，SHA-256 `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f`，并含 `BUILD-INFO.txt`、`SHA256SUMS`。目前找回的是自动化构建/测试记录；没有证据证明该 APK 曾被人工安装、打开或完成实机操作测试。

## 源码归档

- [源码归档总目录](source-code/README.md)
- **Build #21 原始源码**：[source-code/initial-version/build-021/](source-code/initial-version/build-021/) — 源码提交号仍待从 Buildkite Build #21 记录确认；当前不以开发目录冒充原始快照。
- **Build #14 维修源码**：[source-code/repair-version/build-014/](source-code/repair-version/build-014/) — 已归档 100 个 Android 工程文件；来源提交 `91086cbaa0dbc66c9d3554119e405058fc47f35e`。

## 通用追溯规则

构建来源、Artifact 元数据和完整性证据字段定义见 [TRACEABILITY.md](TRACEABILITY.md)。机器可读索引见 [manifest.json](manifest.json)。
