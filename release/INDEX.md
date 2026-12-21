# Release 归档索引

发行区分为两类：**安装包归档**与**源码归档**。两者按版本对应，互不混放。

## 最新已通过测试构建：Buildkite #70

- <badge>passed</badge> **Buildkite #70**：Python 分析桥单测、Android JVM 单测、Lint 与 Debug APK 组装均随流水线通过；[查看构建](https://buildkite.com/ywyh9742/android-ai-access/builds/70)。耗时 3 分 44 秒。
- 源码分支：`fix/android-theme-resource-linking`；构建源码提交：`4a4cfb64fa94c14370eaf2f86310b421a2534f58`；实际资源修复提交：`7f95c12ff146112797700f296e37117c94ccc4d8`。
- 应用版本：`0.2.2`（`versionCode=4`）。Buildkite 编号 `70` 不代表应用版本号。
- APK：Buildkite Artifact 已完成，Buildkite 页面显示 SHA-256 `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`；本地重新下载、复算及写入 `insurance/` 尚待完成。详见 [Build #70 APK 来源记录](repair-version/Build-070-app-debug.apk.link.json) 与 [完整性记录](../insurance/Build-070-manifest.json)。
- 源码快照：已按构建提交归档 100 个 `development/android/` 文件，见 [Build #70 源码快照](source-code/repair-version/build-070/)。
- 设备安装与启动：**已通过用户实测**，应用可打开且本轮未观察到闪退；屏幕识别、UI 和权限/模型接入问题仍待修复，详见 [Build #70 实机反馈](../fixes/DEVICE-FIELD-TEST-2026-12-21.md)。
- **长期保存的安装包定位地址：** [Buildkite Artifact 页面](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/70/jobs/01a298af-a5a7-4a78-bb49-a2b89cb77d7f/artifacts/01a298b2-fcf0-4334-9b78-a130036f5a9b)；[稳定 Artifact 查询 API](https://api.buildkite.com/v2/organizations/ywyh9742/pipelines/android-ai-access/builds/70/artifacts)。这是稳定定位入口，不是永久免登录直链；Artifact 保留策略及访问权限仍适用。

### 较早的测试运行

- Buildkite #67：同一资源修复提交的较早 CI 运行；后续 #70 已在最终登记提交 `4a4cfb6` 上通过。保留 [Build #67 构建记录](https://buildkite.com/ywyh9742/android-ai-access/builds/67) 作为历史运行，不作为当前归档版本。


## 应用版本与 CI 编号规则

- 当前测试候选应用版本：**0.2.3**，`versionCode=6`。
- `versionName` 是面向用户的版本显示；`versionCode` 是 Android 安装更新用的递增编号。当前版本名保持 0.2.3，本轮新候选使用 code 6。
- Buildkite `#70`、`#89`、`#93`、`#96`、`#97`、`#98`、`#99`、`#100`、`#101`、`#102`、`#103`、`#108`、`#109` 是流水线运行序号，不是应用版本号；同一个应用版本可有多次构建。
- Buildkite #96（versionCode=5）已失败；因产物是否曾上传尚未核实，versionCode=5 不复用。Buildkite #101（模型目录存储改动提交）已失败；#102、#103 与最新候选 #108 在最近核验时仍为 pending。当前版本使用 versionCode=6。

## 当前测试构建候选

- 目标应用版本：0.2.3（versionCode=6），源码分支 `fix/android-theme-resource-linking`。
- 模型管理（当前源码候选）：添加提供商时自动读取并一次性导入完整分页模型目录；刷新时合并新增模型、去重并保留已有模型；聊天页按服务商和模型 ID 选择；兼容旧版单模型设置迁移。百度千帆专用目录接口尚未适配。
- Buildkite #100 对应此前的旧模型交互实现，不覆盖本次完整目录批量导入改动。最新代码候选为 Buildkite #109（提交 `fcc2fe1d29ff1cdb84dacadea8fc49b075702aac`；截至最近核验为 scheduled）；[查看 Build #109](https://buildkite.com/ywyh9742/android-ai-access/builds/109)。#101、#102 已失败（失败原因尚未从构建日志核实）；#103/#108/#109 最近核验仍 pending。新候选通过并取得 APK Artifact 前，Build #70 仍是最新已确认通过的测试安装包。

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
