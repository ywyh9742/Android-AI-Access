# APK 安装包归档

本目录保存由 Buildkite 成功构建的 APK 二进制文件及其独立完整性清单。

## 命名与下载

- 新构建：`Build-NNN-app-debug.apk`，NNN 为三位 Buildkite 编号。
- 对应清单：`Build-NNN-manifest.json`，记录应用版本、来源提交、字节数、SHA-256、Git blob SHA 和下载地址。
- 下载原始 APK：打开对应文件页面，或使用清单中的 `raw_download_url`。私有仓库仍要求访问权限。

## 归档规则

- 仅在测试、Lint、Debug APK 组装全部成功后归档。
- 不覆盖不同构建编号的历史 APK；同一构建重复执行时只更新同编号文件。
- 不将 Buildkite 编号当作 Android 应用版本号。
- 每次上传前重新计算 SHA-256；未实际取得的历史 APK 不得标记为已归档。
- 原有 Build #21 APK 保留；Build #70、#109 等历史产物仅在原始 Artifact 可下载且校验成功后补档。
- 不通过 GitHub Release 分发；APK 直接作为仓库文件保存。
