# Release 归档索引

本目录保留 Build #21 初始归档，以及 Build #14 已成功生成的维修版 APK 来源记录。Build #14 独立归档，不覆盖 Build #21；构建号不等于 Android 应用版本号。

## Build #21

- Artifact 来源记录：[Build-021-app-debug.apk.link.json](initial-version/Build-021-app-debug.apk.link.json)
- 已归档 APK：[insurance/Build-021-app-debug.apk](../insurance/Build-021-app-debug.apk)
- 完整性清单：[insurance/Build-021-manifest.json](../insurance/Build-021-manifest.json)
- 机器可读记录：[manifest.json](manifest.json)

Build #21 的 APK 来源与归档信息保留；测试状态以对应验证证据为准，不因归档存在而推定测试通过。

## 维修版本 Build #14

- 版本说明：[README.md](repair-version/build-014/README.md)
- 固定下载入口：[Build-014-app-debug.apk.link.json](repair-version/build-014/Build-014-app-debug.apk.link.json)
- Buildkite 状态：Passed（3m 24s）；APK Artifact 已生成，页面显示 64.5 MB。**用户反馈该 APK 无法打开，当前标记为不可用/待排查，不可视为验收通过版本。**
- APK SHA-256：`af972e504b7da8f35d6f7cb914c7c0f9fdaf993f3932909a455599ceafa186a9`
- 构建提交：`91086cbaa0dbc66c9d3554119e405058fc47f35e`；Manifest 主题引用代码修复：`be80519289a410356e9ac6dd352107948d180728`。
- 验证边界：CI 单测、Lint、Debug APK 构建通过；用户反馈 APK 无法打开，失败阶段和原因尚未确认，设备端验证未通过/待诊断。

## 通用追溯规则

构建来源、Artifact 元数据和完整性证据的字段定义见 [TRACEABILITY.md](TRACEABILITY.md)。本目录的通用追溯说明与第三方声明不属于单一构建版本，继续保留。
