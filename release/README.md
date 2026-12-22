# Release archive

## 最新成功测试候选：Buildkite #187 — 0.2.5

- **CI：Passed**，耗时 4 分 07 秒；Python 分析桥单测、Android 单测、Lint、Debug APK 组装全部通过。
- **版本：** `0.2.5`，`versionCode=8`；分支 `feature/0.2.5-ui-permissions-chat`，提交 `92660c3390a3655ea8e76cc92121ae3cf15daa91`。这是 CI 通过的测试候选，尚未创建对应 GitHub Release。
- **APK 下载：** [直接下载 Build #187 / 0.2.5 APK](https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/feature/0.2.5-ui-permissions-chat/insurance/Build-187-app-debug.apk)；[Buildkite 原始 Artifact 页面](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/187/jobs/01a299f4-7750-4712-83fc-0a0af213a74c/artifacts/01a299f8-265c-4c4d-b955-ec6b881011e5)。SHA-256：`d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f`。
- **归档：** `insurance/Build-187-app-debug.apk` 已进入 Git tree，manifest 状态为 `archived`；[来源/完整性清单](../insurance/Build-187-manifest.json)。不要点击 APK 文件名进入 blob 预览页；GitHub 无法预览大文件是正常现象，请使用上方 Raw 直链。
- **来源查询记录：** [Build-187-app-debug.apk.link.json](next-version/Build-187-app-debug.apk.link.json)。设备安装验收待做。


本目录负责记录 Android 安装包的构建来源、版本关系和源码快照。**APK 本体、Buildkite Artifact 查询记录、源码快照是三种不同内容，不互相替代。**

## 当前最新成功测试构建：Buildkite #138

- **状态：Passed**。Python 分析桥单测、Android JVM 单测、Lint 与 Debug APK 组装全部通过；耗时 3 分 59 秒。
- **应用版本：** `0.2.3`，`versionCode=6`；这是测试版，不是正式发布版。
- **来源提交：** `d68e84831906c5933dd006dfeea279b74e01bfcc`，分支 `fix/android-theme-resource-linking`。
- **APK：** GitHub Release 资产已生成并上传，67,626,608 bytes（约 64.5 MiB）；SHA-256：`35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`。
- **下载入口：** [0.2.3 测试 APK 下载](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.3-test/Android-AI-Access-0.2.3-test.apk)；[构建信息](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.3-test)。
- **设备验证：** Build #138 APK 尚无新一轮实机安装验证记录；不要把 CI 通过等同于实机验证通过。

GitHub Release 资产已上传至 `v0.2.3-test`；这是 Release 附件，不是 Git 文件树中的 APK 文件。普通仓库文件已归档至 `insurance/Build-138-app-debug.apk`，元数据位于 `insurance/Build-138-manifest.json`，状态为 `archived`。

## 自动归档机制

### 当前默认自动通道（无需手动上传）

在 `main`、`fix/android-theme-resource-linking`、`feature/0.2.5-ui-permissions-chat` 三个分支，正常 CI 完整成功后会自动发布测试 Release，再调用镜像脚本将 APK 写入 `insurance/`。Release 资产是首选下载入口，`insurance/` Raw 直链是备用入口；镜像脚本会实际下载 Release APK 并与 BUILD-INFO/SHA256SUMS 校验，任何一步失败都会使 Buildkite 失败。最终以 Release 附件可下载、Raw 备用链接可下载、摘要一致、Git tree 中 APK 存在且 manifest 标记 archived 为准。


默认自动流程：在 `main`、`fix/android-theme-resource-linking`、`feature/0.2.5-ui-permissions-chat` 分支上，CI 全部成功后自动发布测试 Release，再将同一 APK 校验并镜像到 `insurance/Build-NNN-app-debug.apk`。历史/异常补档才使用 `ARCHIVE_EXISTING_RELEASE_TAG` 或 `MIRROR_EXISTING_RELEASE_TAG` 进入 Docker/Gradle 前的独立镜像流程；不会重新编译。镜像提交使用 `[skip ci]`，并拒绝覆盖同名但摘要不同的 APK。新增长期发布分支时，需将分支名加入 `config/.buildkite/pipeline.yml` 的成功发布分支条件。

## 历史测试构建

### Buildkite #70 — 0.2.2（versionCode=4）

- CI 通过；Python 分析桥单测、Android JVM 单测、Lint 与 Debug APK 组装通过。
- 来源提交：`4a4cfb64fa94c14370eaf2f86310b421a2534f58`。
- APK Artifact：[Build #70 安装包](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/70/jobs/01a298af-a5a7-4a78-bb49-a2b89cb77d7f/artifacts/01a298b2-fcf0-4334-9b78-a130036f5a9b)。
- APK 本体已镜像到仓库： [Build-070-app-debug.apk](../insurance/Build-070-app-debug.apk)；来源和校验状态见 [Build-070-manifest.json](../insurance/Build-070-manifest.json)。
- 用户报告已安装并成功启动，未观察到闪退；其他界面和功能问题见 [实机反馈](../fixes/DEVICE-FIELD-TEST-2026-12-21.md)。
- 对应源码快照位于 [build-070](source-code/repair-version/build-070/)。

### Buildkite #21 — 初始版本

- APK 本体已保存在 [insurance/Build-021-app-debug.apk](../insurance/Build-021-app-debug.apk)。
- 来源查询记录：[Build-021-app-debug.apk.link.json](initial-version/Build-021-app-debug.apk.link.json)。
- 完整性信息：[Build-021-manifest.json](../insurance/Build-021-manifest.json)。

## 版本与构建编号

- Buildkite #187 是当前最新成功测试候选（0.2.5 / code 8）；其 APK 仍待写入 `insurance/` 普通文件，详见上方记录。Build #138（0.2.3 / code 6）为上一成功测试构建。
- `versionName` 是应用显示版本；`versionCode` 是 Android 安装更新使用的递增编号。
- Buildkite #21、#70、#109、#138 等是 CI 运行编号，不是应用版本号。
- Buildkite #96（versionCode=5）失败；由于产物是否上传未核实，versionCode=5 不复用。
- #187 是当前最新成功测试候选；不是正式发布声明。普通仓库文件 `insurance/Build-187-app-debug.apk` 已归档，manifest 状态为 `archived`。

## 源码快照

源码快照与 APK 分开保存，按构建来源提交归档：

- [源码归档总目录](source-code/README.md)
- Build #21：来源提交仍待核实，不以当前开发目录代替原始快照。
- Build #14：100 个 Android 工程文件，来源提交 `91086cbaa0dbc66c9d3554119e405058fc47f35e`。
- Build #70：100 个 Android 工程文件，来源提交 `4a4cfb64fa94c14370eaf2f86310b421a2534f58`。

字段定义与追溯规则见 [TRACEABILITY.md](TRACEABILITY.md)；机器可读来源索引见 [manifest.json](manifest.json)。
