# Release 归档索引

发行区分为两类：**安装包归档**与**源码归档**。两者按版本对应，互不混放。

## 安装包归档

- 初始版本 Build #21：Artifact 记录 [Build-021-app-debug.apk.link.json](initial-version/Build-021-app-debug.apk.link.json)
- Build #21 APK：[insurance/Build-021-app-debug.apk](../insurance/Build-021-app-debug.apk)
- Build #21 完整性清单：[insurance/Build-021-manifest.json](../insurance/Build-021-manifest.json)
- 维修版本 Build #14：见 [repair-version/](repair-version/)

## 源码归档

- [源码归档总目录](source-code/README.md)
- **Build #21 原始源码**：[source-code/initial-version/build-021/](source-code/initial-version/build-021/) — 源码提交号仍待从 Buildkite Build #21 记录确认；当前不以开发目录冒充原始快照。
- **Build #14 维修源码**：[source-code/repair-version/build-014/](source-code/repair-version/build-014/) — 已归档 100 个 Android 工程文件；来源提交 `91086cbaa0dbc66c9d3554119e405058fc47f35e`。
- **Build 015 修复版本记录**：[source-code/repair-version/build-015/](source-code/repair-version/build-015/) — FAAR 0.2.2，源码提交 `694713a39ff3d9a32af61928231248d897131955`；构建、测试、APK 与完整源码快照均待验证。此处 Build 015 是修复版本标识，不代表已确认的 Buildkite 编号。

## 通用追溯规则

构建来源、Artifact 元数据和完整性证据字段定义见 [TRACEABILITY.md](TRACEABILITY.md)。机器可读索引见 [manifest.json](manifest.json)。
