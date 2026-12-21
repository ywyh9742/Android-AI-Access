# Release 归档索引

发行区分为两类：**安装包归档**与**源码归档**。两者按版本对应，互不混放。

## 当前测试构建（待验证）

- **Buildkite #67**：正在执行 Android 单测、Lint 与 Debug APK 构建；[查看构建状态](https://buildkite.com/ywyh9742/android-ai-access/builds/67)。
- 源码分支：`fix/android-theme-resource-linking`；提交：`76730e69b07d65d6af4e9257c88f5a0ce9256b55`。
- 应用版本：`0.2.2`（`versionCode=4`；来自 `development/android/app/build.gradle.kts`）。Buildkite 编号 `67` 不代表应用版本号。
- 当前状态：**pending / 构建结果未确认**。尚未确认单测、Lint、APK 产物、SHA-256、设备安装与启动结果。
- 本条仅为进行中的构建导航，不是已发布版本或正式归档。CI 完成后，须按 `TRACEABILITY.md` 核验构建来源和 Artifact；证据齐全后再登记安装包与源码快照。不得提前生成或猜测 APK、校验值及源码快照。

## 安装包归档

- 初始版本 Build #21：Artifact 记录 [Build-021-app-debug.apk.link.json](initial-version/Build-021-app-debug.apk.link.json)
- Build #21 APK：[insurance/Build-021-app-debug.apk](../insurance/Build-021-app-debug.apk)
- Build #21 完整性清单：[insurance/Build-021-manifest.json](../insurance/Build-021-manifest.json)
- 维修版本 Build #14：见 [repair-version/](repair-version/)

## 源码归档

- [源码归档总目录](source-code/README.md)
- **Build #21 原始源码**：[source-code/initial-version/build-021/](source-code/initial-version/build-021/) — 源码提交号仍待从 Buildkite Build #21 记录确认；当前不以开发目录冒充原始快照。
- **Build #14 维修源码**：[source-code/repair-version/build-014/](source-code/repair-version/build-014/) — 已归档 100 个 Android 工程文件；来源提交 `91086cbaa0dbc66c9d3554119e405058fc47f35e`。

## 通用追溯规则

构建来源、Artifact 元数据和完整性证据字段定义见 [TRACEABILITY.md](TRACEABILITY.md)。机器可读索引见 [manifest.json](manifest.json)。
