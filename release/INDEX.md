# Release 归档索引

## 当前已归档测试候选：Buildkite #187（0.2.5）

> **APK 转存处理规则：** 不要默认要求用户手动上传。历史构建 #138 已由 Buildkite 流水线自动发布 APK、`BUILD-INFO.txt`、`SHA256SUMS` 至 GitHub Release（历史 #119 亦有自动发布记录）。新构建归档前，先检查现有流水线是否已自动发布，以及能否复用既有发布/转存流程；只有确认自动通道无法完成且目标二进制确实缺失，才提出人工上传。Release asset / Buildkite Artifact 不等于 Git tree 普通文件，索引必须分别标明状态。

- <badge>passed</badge> **Buildkite #187**：Python 分析桥单测、Android 单测、Lint、Debug APK 组装全部通过；耗时 4 分 07 秒。[查看构建](https://buildkite.com/ywyh9742/android-ai-access/builds/187)。
- 应用版本：`0.2.5`（`versionCode=8`）；分支 `feature/0.2.5-ui-permissions-chat`；提交 `92660c3390a3655ea8e76cc92121ae3cf15daa91`。这是 CI 通过的测试候选，尚非正式发布。
- APK：64.5 MB，已归档到 Git tree；SHA-256 与 Git blob 信息见 [Build-187-manifest.json](../insurance/Build-187-manifest.json)。
- **[直接下载 Build #187 / 0.2.5 APK](https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/feature/0.2.5-ui-permissions-chat/insurance/Build-187-app-debug.apk)**。不要进入 APK 的 `blob` 预览页；GitHub 对约 64 MB 二进制文件不提供网页预览，页面提示无法显示不代表文件不可下载。
- #187 当前尚无对应 GitHub Release 附件；本次先使用 Raw 直链。设备安装验收是独立事项。
- 稳定 Artifact 查询记录：[Build-187-app-debug.apk.link.json](next-version/Build-187-app-debug.apk.link.json)。


发行区分为两类：**安装包归档**与**源码归档**。两者按版本对应，互不混放。

## APK 自动发布、上传与归档（操作说明）

**长期下载总入口：** [Android AI Access · GitHub Releases](https://github.com/ywyh9742/Android-AI-Access/releases)。后续每个成功测试构建都会自动上传 APK 到对应测试 Release；从 Releases 页面进入最新版本的 Assets 下载 `.apk`。当前 #187 尚无 Release 附件，使用本页列出的 Raw 备用直链。

**正常情况只需推送代码，不需要手动上传 APK。** 每次成功构建必须同时提供 Release 附件下载入口与 `insurance/` Raw 备用直链；镜像流程通过实际下载 Release 附件并校验 SHA-256，失败则 Buildkite 失败，不得把仅有构建记录或网页预览页当作可交付安装包。

1. 推送到 `main`、`fix/android-theme-resource-linking` 或 `feature/0.2.5-ui-permissions-chat`。
2. Buildkite 自动运行分析桥单测、Android 单测、Lint 和 Debug APK 构建。
3. 只有完整成功后，流水线才上传 APK、`BUILD-INFO.txt`、`SHA256SUMS` 到测试版 GitHub Release。
4. 接着自动镜像到 `insurance/Build-NNN-app-debug.apk`，重新计算 SHA-256，核对 Release 附件摘要，更新 `insurance/Build-NNN-manifest.json` 并提交仓库。
5. 以 Buildkite Passed、Release APK 附件可下载、`insurance/` Raw 直链可下载、两份文件 SHA-256 一致、manifest 的 `mirror_status=archived` 共同确认完成。**下载入口必须写入版本索引；不能只留下 GitHub blob 文件浏览页。**

**历史/异常补档：**
- Release 已存在：Buildkite 新建任务，选目标分支并设置 `ARCHIVE_EXISTING_RELEASE_TAG=v版本-test`。
- 只有 Buildkite Artifact：设置 `ARCHIVE_EXISTING_BUILDKITE_BUILDS=编号`。当前脚本仅内置 #70、#187 的固定来源元数据；其他编号需先核实并登记，不能盲目套用。
- 这两种 archive-only 入口均在 Docker/Gradle 前退出，不重新编译、不安装 APK。令牌使用 Buildkite Secrets：`ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` 与历史 Artifact 读取用的 `ARTIFACTS_READ_TOKEN`（`read_artifacts`）。
- 不同摘要的同名 APK 一律拒绝覆盖；任何下载/校验/上传失败都不能登记为已归档。


## 最新成功测试构建：Buildkite #138（0.2.3 测试版）

- <badge>passed</badge> **Buildkite #138**：Python 分析桥单测、Android JVM 单测、Lint 与 Debug APK 组装全部通过；耗时 3 分 59 秒。该构建正式登记为当前 **0.2.3 测试版**，不是正式发布版；[查看构建](https://buildkite.com/ywyh9742/android-ai-access/builds/138)。
- 源码分支：`fix/android-theme-resource-linking`；构建源码提交：`d68e84831906c5933dd006dfeea279b74e01bfcc`。
- 应用版本：`0.2.3`（`versionCode=6`），状态：测试版。Buildkite 编号 `138` 不代表应用版本号。此前 `0.2.2`（`versionCode=4`，Build #70）保留为上一已验证版本。
- APK：67,626,608 bytes (约 64.5 MiB)，GitHub Release 资产已上传；SHA-256：`35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`。 [下载 0.2.3 测试 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.3-test/Android-AI-Access-0.2.3-test.apk)；[GitHub Release 页面](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.3-test)。
- 源码快照：Build #138 对应源码提交尚未单独归档；当前已有的 Build #70 快照属于上一代 0.2.2，不能代替 #138。现存快照见 [Build #70 源码快照](source-code/repair-version/build-070/)。
- 设备安装与启动：Build #138 APK 尚未完成新一轮实机安装验证；此前 Build #70（0.2.2）已通过用户实测。
- **仓库普通文件归档目标：** [已归档：`insurance/Build-138-app-debug.apk`](../insurance/Build-138-app-debug.apk)；[来源与完整性清单](../insurance/Build-138-manifest.json)。当前 Release 附件不等于 Git tree 文件。
- GitHub Release 是现有安装包下载入口；仓库普通文件镜像完成后，下载地址将改为仓库内固定路径。

### 较早的测试运行

- Buildkite #67：同一资源修复提交的较早 CI 运行；后续 #70 已在最终登记提交 `4a4cfb6` 上通过。保留 [Build #67 构建记录](https://buildkite.com/ywyh9742/android-ai-access/builds/67) 作为历史运行，不作为当前归档版本。


## 应用版本与 CI 编号规则

- 当前测试候选应用版本：**0.2.3**，`versionCode=6`。
- `versionName` 是面向用户的版本显示；`versionCode` 是 Android 安装更新用的递增编号。当前版本名保持 0.2.3，本轮新候选使用 code 6。
- Buildkite `#70`、`#89`、`#93`、`#96`、`#97`、`#98`、`#99`、`#100`、`#101`、`#102`、`#103`、`#108`、`#109`、`#138` 是流水线运行序号，不是应用版本号；同一个应用版本可有多次构建。
- Buildkite #96（versionCode=5）已失败；因产物是否曾上传尚未核实，versionCode=5 不复用。Buildkite #101、#102 已失败；#103、#108 的状态属于历史运行。当前版本使用 versionCode=6。

## 当前测试版本（已生成安装包）

- 目标应用版本：0.2.3（versionCode=6），源码分支 `fix/android-theme-resource-linking`。
- 模型管理（当前源码候选）：添加提供商时自动读取并一次性导入完整分页模型目录；刷新时合并新增模型、去重并保留已有模型；聊天页按服务商和模型 ID 选择；兼容旧版单模型设置迁移。百度千帆专用目录接口尚未适配。
- Buildkite #100 对应此前的旧模型交互实现，不覆盖本次完整目录批量导入改动。最新代码候选为 Buildkite #138（提交 `d68e84831906c5933dd006dfeea279b74e01bfcc`；已 Passed，APK Artifact 已上传）；[查看 Build #138](https://buildkite.com/ywyh9742/android-ai-access/builds/138)。#101、#102 已失败（失败原因尚未从构建日志核实）；#138 已通过单测、Lint、APK 组装并上传安装包，现为最新成功测试构建；Build #70 是上一代 0.2.2 测试包。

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
