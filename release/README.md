# Release archive

本目录负责记录 Android 安装包的构建来源、版本关系和源码快照。**APK 本体、Buildkite Artifact 查询记录、源码快照是三种不同内容，不互相替代。**

## 当前最新成功测试构建：Buildkite #109

- **状态：Passed**。Python 分析桥单测、Android JVM 单测、Lint 与 Debug APK 组装全部通过；耗时 3 分 59 秒。
- **应用版本：** `0.2.3`，`versionCode=6`；这是测试版，不是正式发布版。
- **来源提交：** `fcc2fe1d29ff1cdb84dacadea8fc49b075702aac`，分支 `fix/android-theme-resource-linking`。
- **APK：** Buildkite Artifact 已生成并上传，约 64.5 MB；SHA-256：`26a9881ff4a454b0e9f6582f8b5597f68e51273f4d2e18cbba86dc2c0c0eb056`。
- **下载入口：** [Build #109 APK Artifact](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/109/jobs/01a2993f-6a20-4708-9cf9-22cc257a0326/artifacts/01a29942-fce3-4fbb-9b62-07f77a73cc11)；[构建信息](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/109/jobs/01a2993f-6a20-4708-9cf9-22cc257a0326/artifacts/01a29943-018c-4cba-a740-fe63ab5cc065)。
- **设备验证：** Build #109 APK 尚无新一轮实机安装验证记录；不要把 CI 通过等同于实机验证通过。

Buildkite Artifact 页面是稳定查询入口，不保证永久免登录直链；下载权限和保留期限由 Buildkite 控制。

## 历史测试构建

### Buildkite #70 — 0.2.2（versionCode=4）

- CI 通过；Python 分析桥单测、Android JVM 单测、Lint 与 Debug APK 组装通过。
- 来源提交：`4a4cfb64fa94c14370eaf2f86310b421a2534f58`。
- APK Artifact：[Build #70 安装包](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/70/jobs/01a298af-a5a7-4a78-bb49-a2b89cb77d7f/artifacts/01a298b2-fcf0-4334-9b78-a130036f5a9b)。
- APK 本体尚未镜像到仓库；来源和校验状态见 [Build-070-manifest.json](../insurance/Build-070-manifest.json)。
- 用户报告已安装并成功启动，未观察到闪退；其他界面和功能问题见 [实机反馈](../fixes/DEVICE-FIELD-TEST-2026-12-21.md)。
- 对应源码快照位于 [build-070](source-code/repair-version/build-070/)。

### Buildkite #21 — 初始版本

- APK 本体已保存在 [insurance/Build-021-app-debug.apk](../insurance/Build-021-app-debug.apk)。
- 来源查询记录：[Build-021-app-debug.apk.link.json](initial-version/Build-021-app-debug.apk.link.json)。
- 完整性信息：[Build-021-manifest.json](../insurance/Build-021-manifest.json)。

## 版本与构建编号

- `versionName` 是应用显示版本；`versionCode` 是 Android 安装更新使用的递增编号。
- Buildkite #21、#70、#109 等是 CI 运行编号，不是应用版本号。
- Buildkite #96（versionCode=5）失败；由于产物是否上传未核实，versionCode=5 不复用。
- #109 是当前最新成功测试构建；不是正式发布声明。

## 源码快照

源码快照与 APK 分开保存，按构建来源提交归档：

- [源码归档总目录](source-code/README.md)
- Build #21：来源提交仍待核实，不以当前开发目录代替原始快照。
- Build #14：100 个 Android 工程文件，来源提交 `91086cbaa0dbc66c9d3554119e405058fc47f35e`。
- Build #70：100 个 Android 工程文件，来源提交 `4a4cfb64fa94c14370eaf2f86310b421a2534f58`。

字段定义与追溯规则见 [TRACEABILITY.md](TRACEABILITY.md)；机器可读来源索引见 [manifest.json](manifest.json)。
