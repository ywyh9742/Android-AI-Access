# Release 归档索引

版本身份与验收状态分开管理。当前分类按确认结果登记；Build 编号从上到下递增。

## 版本分类

| 正式版 | 测试版 |
|---|---|
| Build #12（正式版） | — |
| — | Build #14（维修版本） |
| — | Build #18（自动化测试版） |
| — | Build #21（初始版本，待实机验收） |

Build #21 在完成实际安装、启动和功能验收前，保持测试版身份；验收后再决定是否转为正式版。Build 编号不等同于应用版本号。

## 安装包与归档记录

- Build #12：分类为正式版；当前归档索引尚未找到对应 APK / Artifact 文件记录，不能据此生成下载入口。
- Build #21 APK：[insurance/Build-021-app-debug.apk](../insurance/Build-021-app-debug.apk)
- Build #21 Artifact 查询记录：[Build-021-app-debug.apk.link.json](initial-version/Build-021-app-debug.apk.link.json)
- Build #21 完整性清单：[insurance/Build-021-manifest.json](../insurance/Build-021-manifest.json)
- Build #14 维修源码：[Build #14 维修源码](source-code/repair-version/build-014/README.md)

## 历史构建与使用记录

- Buildkite #18 自动化测试记录：**Passed**，耗时 **3m23s**；关联提交 `62d92e4`（提交说明为“Buildkite #14 APK unable to open”，属于记录 #14 APK 无法打开的文档提交，不应当作 #18 APK 源码版本）。CI 执行：`androguard-mcp-bridge` unittest、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug`。产物 Debug APK 约 64.5 MB，SHA-256 `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f`。目前只有自动化构建/测试通过记录，没有人工安装、启动或实机操作证据。

## 源码归档

- [源码归档总目录](source-code/README.md)
- **Build #21 测试候选源码**：[source-code/initial-version/build-021/](source-code/initial-version/build-021/) — 源码提交号仍待从 Buildkite 记录确认；当前不以开发目录冒充原始快照。
- **Build #14 维修源码**：[source-code/repair-version/build-014/](source-code/repair-version/build-014/) — 已归档 100 个 Android 工程文件；来源提交 `91086cbaa0dbc66c9d3554119e405058fc47f35e`。

## 通用追溯规则

构建来源、Artifact 元数据和完整性证据字段定义见 [TRACEABILITY.md](TRACEABILITY.md)。机器可读索引见 [manifest.json](manifest.json)。

## Build #21 实机反馈与 UI 调整待办

- **已发现问题**：实机显示时，部分文字与背景颜色相同或过于接近，造成文字无法辨认。
- **调整基准**：显示方面沿用 Build #18 的 UI，不重做整体布局。
- **微调要求**：仅轻微调整 UI 背景色，降低背景对 UI 边框及圆角的强调；同时保证文字与背景具有清晰对比度。
- **状态**：待后续修正并重新实机验收；当前仅记录需求，未修改运行代码。


## 0.2.7 / 0.2.8 归档与实机记录

- **0.2.7 唯一归档下载包：Build #627**；APK、SHA-256、来源提交、源码树和实机反馈见[版本补档记录](../fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md)。
- **0.2.8 唯一归档下载包：Build #644**。注意：**0.2.8 版本已有实机测试记录**，测试包是历史构建 **Build #639**；用户实测记录：点击屏幕检测授权并成功授权后，随后退出授权面板。Build #644 是当前唯一归档下载包，但没有独立的 #644 安装验收记录。不能把“#644 未单独测试”写成“0.2.8 没有实测”。
- **0.2.3 / Build #138**：保留历史线索记录；APK、源码、哈希及实机细节仍待核验，不伪造归档完整度。


## 0.2.9 测试进度

- **0.2.9 / Buildkite #679：CI 已通过，APK 尚未归档。** 来源分支 `test/0.2.9-test-build-001`，来源提交 `b337962f417dd1c115a32fe83de14ff3830dd049`，Buildkite 记录 SHA-256：`8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`。当前没有主仓库 APK 下载入口，不标记为已归档。
- 0.2.9 测试只保留 APK 和测试记录，不制作源码快照；详细进度见 [0.2.9 测试追踪台账](../fixes/0.2.9_TEST_TRACKING_2026-12-23.md)。Buildkite Artifact 获取、校验、GitHub Release 自动发布、失败重跑和索引更新统一遵循 [APK 归档流程](../development/android/BUILDING.md#apk-archive-workflow-required-for-every-testrelease-build)。自动发布依赖 Buildkite secret `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`。
- APK-Test-Warning Run #28 测试的是旧版 0.2.8 Build #639，不是 0.2.9；它在 API 35 的第二层单应用选择器处未选择 Android AI Access，不能作为 0.2.9 结果。


## 0.2.2 / Buildkite #762 归档追溯

- **唯一 APK 下载入口：** [Buildkite #762 APK（64.5 MB）](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/762/jobs/01a2a48b-441d-45fe-a393-1f2a6f7381cc/artifacts/01a2a48e-8d29-498c-b1e4-5017beea056a)
- **对应源码：** [精确 commit `446069d65c88660f428c93d6988629d33c8579b5`](https://github.com/ywyh9742/Android-AI-Access/tree/446069d65c88660f428c93d6988629d33c8579b5/development/android)；[完整仓库源码 ZIP](https://github.com/ywyh9742/Android-AI-Access/archive/446069d65c88660f428c93d6988629d33c8579b5.zip)
- 应用版本 `0.2.2` / versionCode `4`；CI Passed，3m41s。APK SHA-256：`15b0917422444fc617f45cdac61ad7e7883c1c7eac7dafba2e25b75483bb570f`。
- **源码已逐文件核验：** Android 子树 SHA `a27117aa9af00ccc44f35b40311b0e5c30e415df`，共 102 个文件。构建触发提交 `446069d65c88660f428c93d6988629d33c8579b5` 的父提交是 Manifest 修复提交 `7b5a0d0`；触发提交只改 WORK-LOG，前后 Android 子树 102 个文件完全一致。
- 实机安装/启动/功能验收待用户实测；本条为备份与追溯，不代表发布或实机通过。
- 详细记录：[Build #762 APK 与源码追溯](../fixes/0.2.2_BUILD_762_ARCHIVE_2026-12-24.md)。