# Release 归档索引

发行区分为两类：**安装包归档**与**源码归档**。两者按版本对应，互不混放。

## 最新成功测试构建：Buildkite #109（0.2.3 测试版）

- <badge>passed</badge> **Buildkite #109**：Python 分析桥单测、Android JVM 单测、Lint 与 Debug APK 组装全部通过；耗时 3 分 59 秒。该构建正式登记为当前 **0.2.3 测试版**，不是正式发布版；[查看构建](https://buildkite.com/ywyh9742/android-ai-access/builds/109)。
- 源码分支：`fix/android-theme-resource-linking`；构建源码提交：`fcc2fe1d29ff1cdb84dacadea8fc49b075702aac`。
- 应用版本：`0.2.3`（`versionCode=6`），状态：测试版。Buildkite 编号 `109` 不代表应用版本号。此前 `0.2.2`（`versionCode=4`，Build #70）保留为上一已验证版本。
- APK：64.5 MB，Buildkite Artifact 已上传；SHA-256：`26a9881ff4a454b0e9f6582f8b5597f68e51273f4d2e18cbba86dc2c0c0eb056`。 [下载 0.2.3 测试 APK](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/109/jobs/01a2993f-6a20-4708-9cf9-22cc257a0326/artifacts/01a29942-fce3-4fbb-9b62-07f77a73cc11)；[Build #109 构建信息](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/109/jobs/01a2993f-6a20-4708-9cf9-22cc257a0326/artifacts/01a29943-018c-4cba-a740-fe63ab5cc065)。
- 源码快照：Build #109 对应源码提交尚未单独归档；当前已有的 Build #70 快照属于上一代 0.2.2，不能代替 #109。现存快照见 [Build #70 源码快照](source-code/repair-version/build-070/)。
- 设备安装与启动：Build #109 APK 尚未完成新一轮实机安装验证；此前 Build #70（0.2.2）已通过用户实测。
- Buildkite Artifact 页面是安装包定位入口，不是永久免登录直链；Artifact 保留策略及访问权限仍适用。

### 较早的测试运行

- Buildkite #67：同一资源修复提交的较早 CI 运行；后续 #70 已在最终登记提交 `4a4cfb6` 上通过。保留 [Build #67 构建记录](https://buildkite.com/ywyh9742/android-ai-access/builds/67) 作为历史运行，不作为当前归档版本。


## 应用版本与 CI 编号规则

- 当前测试候选应用版本：**0.2.3**，`versionCode=6`。
- `versionName` 是面向用户的版本显示；`versionCode` 是 Android 安装更新用的递增编号。当前版本名保持 0.2.3，本轮新候选使用 code 6。
- Buildkite `#70`、`#89`、`#93`、`#96`、`#97`、`#98`、`#99`、`#100`、`#101`、`#102`、`#103`、`#108`、`#109` 是流水线运行序号，不是应用版本号；同一个应用版本可有多次构建。
- Buildkite #96（versionCode=5）已失败；因产物是否曾上传尚未核实，versionCode=5 不复用。Buildkite #101、#102 已失败；#103、#108 的状态属于历史运行。当前版本使用 versionCode=6。

## 当前测试版本（已生成安装包）

- 目标应用版本：0.2.3（versionCode=6），源码分支 `fix/android-theme-resource-linking`。
- 模型管理（当前源码候选）：添加提供商时自动读取并一次性导入完整分页模型目录；刷新时合并新增模型、去重并保留已有模型；聊天页按服务商和模型 ID 选择；兼容旧版单模型设置迁移。百度千帆专用目录接口尚未适配。
- Buildkite #100 对应此前的旧模型交互实现，不覆盖本次完整目录批量导入改动。最新代码候选为 Buildkite #109（提交 `fcc2fe1d29ff1cdb84dacadea8fc49b075702aac`；已 Passed，APK Artifact 已上传）；[查看 Build #109](https://buildkite.com/ywyh9742/android-ai-access/builds/109)。#101、#102 已失败（失败原因尚未从构建日志核实）；#109 已通过单测、Lint、APK 组装并上传安装包，现为最新成功测试构建；Build #70 是上一代 0.2.2 测试包。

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
