# Release 归档索引

## 2026-12-24｜全仓与 GitHub Releases 复核后的统一版本台账

> 本表是版本级总入口。每个版本只列一个当前 canonical APK；其他构建保留为历史证据。APK 是否存在、源码是否可追溯、CI、模拟器和实机验收分别判断。详细恢复证据见[0.2.3–0.2.6 历史归档恢复记录](../fixes/0.2.3-0.2.6_ARCHIVE_RECOVERY_2026-12-24.md)。

| 应用版本 / Build | APK 安装包与唯一下载入口 | 对应源码 | CI / 自动化 | 模拟器 / 实机 |
|---|---|---|---|---|
| Build #12（正式分类） | APK/Artifact 尚无可核验记录 | 未核实 | 未核实 | 未核实 |
| Build #14（维修测试） | 当前归档树未见 APK 二进制 | [精确源码快照，100 个文件](source-code/repair-version/build-014/README.md)；commit `91086cbaa0dbc66c9d3554119e405058fc47f35e` | 历史维修构建；APK 曾无法打开 | 有“无法打开”问题记录 |
| Build #18（自动化测试） | 有 APK 构建记录（约 64.5 MB）；当前索引未恢复可用下载入口 | APK 源码 commit 未确认；不能把文档提交 `62d92e4` 当源码版本 | Passed，3m23s；SHA-256 `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f` | 未找到人工安装验收 |
| Build #21（初始测试） | [仓库内 APK](../insurance/Build-021-app-debug.apk)；67,593,852 bytes；[Artifact 查询记录](initial-version/Build-021-app-debug.apk.link.json) | 仅有目录说明，未保存完整源码快照；精确来源 commit 未确认 | Artifact 唯一匹配，state=finished | 安装/启动结果未知 |
| 0.2.2 / #776 | [唯一 APK](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/776/jobs/01a2a494-4abf-44c7-912a-11c4d23efbff/artifacts/01a2a497-93e3-4ad8-81e1-f9bb99c96430) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/25576dac3fa333d4cabef6b5189ed5825409004e/development/android) | Passed，3m41s；versionCode 4 | 历史错发事故中确认旧控制中心；仅作 0.2.2 历史包 |
| 0.2.3 / #138 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.3-test/Android-AI-Access-0.2.3-test.apk) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/d68e84831906c5933dd006dfeea279b74e01bfcc/development/android) | Release 正文记录 Build #138、SHA；设备验证待定 | 未找到明确实机结果 |
| 0.2.4 / #166 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.4-test/Android-AI-Access-0.2.4-test.apk) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/95fa63a2a6db388863eeb273d6f53fcaf5c08871/development/android) | Release 正文记录 Build #166、SHA；设备验证待定 | 未找到明确实机结果 |
| 0.2.5 / #404 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.5-test-build-404/Android-AI-Access-0.2.5-test-build-404.apk) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/8601f5745e76a80d1f2cf882750c617c0c14a091/development/android) | Release 正文记录 Build #404、SHA；该版本共有 26 个历史 Release，#404 为最大编号 | 未找到明确实机结果 |
| 0.2.6 / #444 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.6-test-build-444/Android-AI-Access-0.2.6-test-build-444.apk) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/046c51816299c6d5bbd8ab7bac60d1242cd6b456/development/android) | Release 正文记录 Build #444、SHA；该版本共有 13 个历史 Release，#444 为最大编号 | 未找到明确实机结果 |
| 0.2.7 / #627 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.7-test-build-627/Android-AI-Access-0.2.7-test-build-627.apk) | [精确源码快照](source-code/test-version/build-627/README.md) | 已有 SHA、来源和构建记录 | 有实机问题反馈，非通过 |
| 0.2.8 / #644 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.8-test-build-644/Android-AI-Access-0.2.8-test-build-644.apk) | [精确源码快照](source-code/test-version/build-644/README.md) | 已有 SHA、来源和构建记录 | 版本级有 #639 实测：授权成功后退出授权面板；#644 自身未单独验收 |
| 0.2.9 / #679 | [Buildkite APK Artifact](https://buildkite.com/ywyh9742/android-ai-access/builds/679/summary)；主仓库未建立唯一下载入口 | commit `b337962f417dd1c115a32fe83de14ff3830dd049` 可追溯；按规则不复制源码快照 | Passed；SHA 已记录 | 模拟器/实机未完成 |
| 0.2.10 / #790 | [历史 APK Artifact](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/790/jobs/01a2a4a1-3ebe-4399-a42b-49a13b7ada4a/artifacts/01a2a4a4-9a08-466b-8539-42171771e975) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780/development/android) | Passed；versionName 0.2.10 / code 6 | 实机进入旧界面，UI 验收失败；不作修复交付 |
| 0.2.11 / #814、#825 | #825 有 APK Artifact，但不先指定为 0.2.11 下载包 | #825 commit `c6ffd154a45eebd29f17bd42622986ebcdcbc0b3` 对应 0.2.11 分支 HEAD；Build 页面却显示 0.2.12 分支 | #814、#825 状态曾显示 Passed | APK 内版本、versionCode、Manifest 和实机均待核验 |
| 0.2.12 | 当前只保留分支记录；不提前选定最终包 | 分支 `test/0.2.12-test-build-001` 可查 | #825 页面分支标签存在冲突；后续构建状态另行核验 | 待测 |

**检索完整性说明：** 本次已检查 main 分支递归 Git tree（593 项，未截断）、Release API（49 个 Release 条目）及对应 Release 正文/Assets。此前把 0.2.3–0.2.6 写成“未找到”是检索范围错误：APK 实际存在于 GitHub Releases，且 Release 正文包含 Build、commit、分支和 SHA。今后索引缺项不再等同于文件不存在。

---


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
- **0.2.3 / Build #138**：APK、来源 commit 和 SHA 已从 GitHub Release 正文恢复；[下载入口与源码追溯](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.3-test)。旧记录所称“APK/源码副本未找到”仅指本地仓库副本/快照缺失，不代表 Release APK 不存在。


## 0.2.9 测试进度

- **0.2.9 / Buildkite #679：CI 已通过，APK 尚未归档。** 来源分支 `test/0.2.9-test-build-001`，来源提交 `b337962f417dd1c115a32fe83de14ff3830dd049`，Buildkite 记录 SHA-256：`8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`。当前没有主仓库 APK 下载入口，不标记为已归档。
- 0.2.9 测试只保留 APK 和测试记录，不制作源码快照；详细进度见 [0.2.9 测试追踪台账](../fixes/0.2.9_TEST_TRACKING_2026-12-23.md)。Buildkite Artifact 获取、校验、GitHub Release 自动发布、失败重跑和索引更新统一遵循 [APK 归档流程](../development/android/BUILDING.md#apk-archive-workflow-required-for-every-testrelease-build)。自动发布依赖 Buildkite secret `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`。
- APK-Test-Warning Run #28 测试的是旧版 0.2.8 Build #639，不是 0.2.9；它在 API 35 的第二层单应用选择器处未选择 Android AI Access，不能作为 0.2.9 结果。


## 0.2.2 归档追溯

- **当前唯一 APK 下载入口：** [Buildkite #776 APK（64.5 MB）](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/776/jobs/01a2a494-4abf-44c7-912a-11c4d23efbff/artifacts/01a2a497-93e3-4ad8-81e1-f9bb99c96430)
- **对应源码：** [精确 commit `25576dac3fa333d4cabef6b5189ed5825409004e` 的 Android 工程](https://github.com/ywyh9742/Android-AI-Access/tree/25576dac3fa333d4cabef6b5189ed5825409004e/development/android)；[完整仓库源码 ZIP](https://github.com/ywyh9742/Android-AI-Access/archive/25576dac3fa333d4cabef6b5189ed5825409004e.zip)
- 应用版本 `0.2.2` / versionCode `4`；CI Passed，3m41s。Buildkite 页面显示 Artifact SHA-256：`cbd0071aa6b78d9a7676227954ea08c88ad5cb76a36430f84add0acd47dc09e7`（未本地复算）。
- **源码树核验：** Android 子树 SHA `a27117aa9af00ccc44f35b40311b0e5c30e415df`，共 102 个文件；与此前 #762 已核验源码树完全一致。#776 触发提交仅修改归档清单。
- Build #762 保留为历史构建记录，不再作为 0.2.2 下载入口。实机安装/启动/功能验收待用户实测。
- 详细记录：[Build #776 APK 与源码追溯](../fixes/0.2.2_BUILD_776_ARCHIVE_2026-12-24.md)。


## APK 错发事故与交付门禁

- 2026-12-24 曾误将 main 分支 Build #776（应用版本 0.2.2，旧 Launcher）交给用户作为新版 UI 修复包；该包不是 0.2.10。事故原因、证据和永久交付门禁见[事故记录](../fixes/2026-12-24_APK-WRONG-BUILD-INCIDENT.md)。
- **强制规则：** 每次给出 APK 下载链接前，必须核对目标应用版本、Build 分支、完整 commit SHA、APK 内版本号、关键 Manifest 启动入口和 Artifact 来源一致。任何一项不符或未知都不得交付。#776 只保留为 0.2.2 历史归档，不得再用于 0.2.10 验收。


## 0.2.10 测试版本归档

- **唯一 APK 下载入口：** [Buildkite #790 APK（64.5 MB）](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/790/jobs/01a2a4a1-3ebe-4399-a42b-49a13b7ada4a/artifacts/01a2a4a4-9a08-466b-8539-42171771e975)。
- **应用版本：** 0.2.10 / versionCode 6；测试版本（0.2.x），不提升为 0.3.x 正式版本或 1.0.0 实际发行版本。
- **构建来源：** `test/0.2.10-test-build-001`，commit `c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780`；Buildkite #790 Passed（3m45s）。
- **APK 摘要：** Buildkite Artifact 页面显示 `cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5`；64.5 MB，未本地重新计算摘要。
- **精确源码：** [Android 工程](https://github.com/ywyh9742/Android-AI-Access/tree/c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780/development/android)；[源码 ZIP](https://github.com/ywyh9742/Android-AI-Access/archive/c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780.zip)。Android tree SHA `42221dd70378469ac17036b5a8343fdb0a2ae6be`，102 files。
- **版本/入口核对：** Gradle 为 0.2.10 / versionCode 6；Manifest Launcher 为 `FaarHomeActivity`，旧控制中心为内部 Activity。
- **验收状态：** CI 通过；手机实机待测。完整证据见[Build #790 归档记录](../fixes/0.2.10_BUILD_790_ARCHIVE_2026-12-24.md)。


### 0.2.10 Build #790 状态更正（2026-12-24）

用户实机安装后仍进入旧版控制中心，故该包 **UI 实机验收失败**。Buildkite CI Passed 仅代表自动化任务成功，不能代表 UI 修复正确。APK 与精确源码记录保留为历史追溯，不再作为修复成功包交付。根因是协议页 `FaarLegalActivity` 的确认按钮仍跳转 `FaarControlCenterActivity`，后续修复版本为 0.2.11。


## Buildkite #825 APK（身份待核验）

- [Build #825 APK（64.5 MB）](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/825/jobs/01a2a4d5-e896-478b-93ab-30aba7068e71/artifacts/01a2a4d9-469f-4f2b-99dd-f26957cefa8d)；Buildkite SHA-256：`4ff3083b3b03bd3292e837975ec6587e7e6ec60c85ee51992d81df349c70a6ab`（页面值，未重新计算）。
- 页面分支为 `test/0.2.12-test-build-001`，提交 `c6ffd154a45eebd29f17bd42622986ebcdcbc0b3`。由于该提交说明与 0.2.11 修复相关、页面分支却标为 0.2.12，且 APK 内版本号/Manifest 尚未读取，暂列“待核验 APK”，不冒充 0.2.11 或 0.2.12 的已确认归档包。
- 详细记录：[Build #825 APK 归档记录](../fixes/BUILD_825_APK_ARCHIVE_PENDING_IDENTITY_2026-12-24.md)。CI Passed；模拟器和实机结果待验证。
