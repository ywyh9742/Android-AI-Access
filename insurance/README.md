# APK 安装包归档

本目录保存 Android APK 二进制文件及其独立完整性清单。**安装包以普通仓库文件保存，不使用 GitHub Release 分发。**

## 历史归档范围

| Buildkite 构建 | 应用版本 | 当前归档状态 |
|---|---|---|
| #21 | 初始版本 | APK 与 manifest 已入库 |
| #70 | 0.2.2（versionCode 4） | 待从原始 Buildkite Artifact 补档 |
| #109 | 0.2.3（versionCode 6） | 待从原始 Buildkite Artifact 补档 |
| #119 | 0.2.3（versionCode 6） | 待从原误建 Release 资产镜像；镜像成功后删除该 Release 与标签 |
| 后续成功构建 | 以构建 manifest 为准 | 流水线自动归档 |

仅将已确认成功且确有 APK 产物的构建列为补档目标。#67、#89、#93、#96–#103、#108 等历史运行编号不自动视为可发布安装包；失败构建或无法确认 APK 的运行不生成虚假归档记录。

## 命名与下载

- APK：`Build-NNN-app-debug.apk`，NNN 为三位 Buildkite 编号。
- 对应清单：`Build-NNN-manifest.json`，记录应用版本、来源提交、字节数、SHA-256、Git blob SHA 和下载地址。
- 从本目录打开对应 APK 文件下载；manifest 提供 SHA-256 与 raw 下载地址。私有仓库仍要求访问权限。

## 归档规则

- 仅在测试、Lint、Debug APK 组装全部成功后归档新构建。
- 历史补档必须从原始构建产物或已知原始发布资产取回，并重新计算 SHA-256。
- 不覆盖不同构建编号的历史 APK；同一构建重复执行时只更新同编号文件。
- 不将 Buildkite 编号当作 Android 应用版本号。
- 未实际取得并校验的历史 APK 不得标记为已归档。
- Buildkite Artifact 仅作构建追溯副本；仓库 APK 文件作为稳定下载入口。
