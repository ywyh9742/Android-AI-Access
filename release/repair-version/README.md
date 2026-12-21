# 修复版本构建记录

本目录保存修复版本的 Buildkite 来源记录。每个构建使用独立编号，不覆盖其他构建。

- **Build #70**：CI 已通过；[Buildkite 构建](https://buildkite.com/ywyh9742/android-ai-access/builds/70)。
- **应用版本：** `0.2.2`（`versionCode=4`）。
- APK 来源与 Artifact 身份：[Build-070-app-debug.apk.link.json](Build-070-app-debug.apk.link.json)。
- APK 完整性与镜像状态：[insurance/Build-070-manifest.json](../../insurance/Build-070-manifest.json)。APK 本体仍由 Buildkite 托管，仓库二进制镜像待完成。
- 对应源码快照：[build-070/](../source-code/repair-version/build-070/)；来源提交 `4a4cfb64fa94c14370eaf2f86310b421a2534f58`，共 100 个 Android 工程文件。
- **设备反馈：** 用户报告已安装并成功启动，未观察到闪退；其他待处理问题见 [Build #70 实机反馈](../../fixes/DEVICE-FIELD-TEST-2026-12-21.md)。

Buildkite 构建编号与应用版本号分别记录。CI 通过与实机验证分别记录，不相互替代。
