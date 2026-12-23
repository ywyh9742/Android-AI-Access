# Release 归档索引

> **版本身份强制规则：** 本索引只以应用语义版本号作为版本主键和表格首列。测试版本为 `0.0.x`，正式版本为 `0.x.0`，实际发行版本为 `x.0.0`。Buildkite/Actions 构建编号不是软件版本，不得写成版本名、版本行或版本排序依据；它们只能留在对应软件版本条目的来源追溯信息中。APK 内版本号未核实的历史产物必须标为“应用版本未知（历史构建证据）”，不能拿构建编号补位。历史 Build 编号仅保留作追溯。

## 2026-12-24｜全仓与 GitHub Releases 复核后的统一版本台账

> 本表是版本级总入口，也是离线状态查询入口。每个版本只列一个当前 canonical APK；其他构建保留为历史证据。APK 是否存在、源码是否可追溯、CI、模拟器和实机验收分别判断。版本身份、哈希、源码 commit/tree、已知测试结果和未知项均记录在本仓库；查看当前状态不需要打开网页。外部 URL 仅作为可选下载/来源地址。恢复证据见[0.2.3–0.2.6 历史归档恢复记录](../fixes/0.2.3-0.2.6_ARCHIVE_RECOVERY_2026-12-24.md)。

| 应用软件版本（唯一版本标识） | APK 安装包与唯一下载入口 | 对应源码 | CI / 自动化 | 模拟器 / 实机 |
|---|---|---|---|---|
| 应用版本未知（历史正式分类证据；原构建编号仅作追溯） | APK/Artifact 尚无可核验记录 | 未核实 | 未核实 | 未核实 |
| 0.2.1（历史维修测试；APK 内身份待二进制复核） | APK 已在辅助仓库 Git 历史定位：`APK-Test-Warning` commit `06fdfacca69b537311e00656f6bc5797ca7c5296`，路径 [APK 原始文件](https://raw.githubusercontent.com/ywyh9742/APK-Test-Warning/06fdfacca69b537311e00656f6bc5797ca7c5296/apks/build-014-app-debug.apk)，67,610,240 bytes，Git blob SHA `fac69d3db2e66b161bf3410583a8c01c778f0562`；源码确认 versionName `0.2.1` / versionCode `3`，Launcher=`FaarControlCenterActivity`；尚未复制进主仓库 | [精确源码快照，100 个文件](source-code/repair-version/build-014/README.md)；commit `91086cbaa0dbc66c9d3554119e405058fc47f35e` | APK-Test-Warning 的 Build 014 run #7/#8 安装成功并进入法律页，随后均崩溃；logcat：`IllegalArgumentException: needs >= 2 number of colors`，发生于 `GradientDrawable` 绘制 | 模拟器崩溃原因已从原始日志恢复；APK SHA-256 仍待读取；包内版本由精确源码确认是 `0.2.1` / code `3`，仍待 APK 二进制独立复核 |
| 应用版本未知（历史自动化测试证据） | 有 APK 构建记录（约 64.5 MB）；当前索引未恢复可用下载入口 | APK 源码 commit 未确认；不能把文档提交 `62d92e4` 当源码版本 | Passed，3m23s；SHA-256 `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f` | 未找到人工安装验收 |
| 应用版本未知（历史初始测试证据） | [仓库内 APK](../insurance/Build-021-app-debug.apk)；67,593,852 bytes；[Artifact 查询记录](initial-version/Build-021-app-debug.apk.link.json) | 仅有目录说明，未保存完整源码快照；精确来源 commit 未确认 | Artifact 唯一匹配，state=finished | 安装/启动结果未知 |
| 0.2.3 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.3-test/Android-AI-Access-0.2.3-test.apk) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/d68e84831906c5933dd006dfeea279b74e01bfcc/development/android) | Release 正文记录 Build #138、SHA；设备验证待定 | 未找到明确实机结果 |
| 0.2.4 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.4-test/Android-AI-Access-0.2.4-test.apk) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/95fa63a2a6db388863eeb273d6f53fcaf5c08871/development/android) | Release 正文记录 Build #166、SHA；设备验证待定 | 未找到明确实机结果 |
| 0.2.5 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.5-test-build-404/Android-AI-Access-0.2.5-test-build-404.apk) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/8601f5745e76a80d1f2cf882750c617c0c14a091/development/android) | Release 正文记录 Build #404、SHA；该版本共有 26 个历史 Release，#404 为最大编号 | 未找到明确实机结果 |
| 0.2.6 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.6-test-build-444/Android-AI-Access-0.2.6-test-build-444.apk) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/046c51816299c6d5bbd8ab7bac60d1242cd6b456/development/android) | Release 正文记录 Build #444、SHA；该版本共有 13 个历史 Release，#444 为最大编号 | 未找到明确实机结果 |
| 0.2.7 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.7-test-build-627/Android-AI-Access-0.2.7-test-build-627.apk) | [精确源码快照](source-code/test-version/build-627/README.md) | 已有 SHA、来源和构建记录 | 有实机问题反馈，非通过 |
| 0.2.8 | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.8-test-build-644/Android-AI-Access-0.2.8-test-build-644.apk) | [精确源码快照](source-code/test-version/build-644/README.md) | 已有 SHA、来源和构建记录 | 版本级有 #639 实测：授权成功后退出授权面板；#644 自身未单独验收 |
| 0.2.9 | [Buildkite APK Artifact](https://buildkite.com/ywyh9742/android-ai-access/builds/679/summary)；主仓库未建立唯一下载入口 | commit `b337962f417dd1c115a32fe83de14ff3830dd049` 可追溯；按规则不复制源码快照 | Passed；SHA 已记录 | 模拟器/实机未完成 |
| 0.2.2 | [唯一 APK](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/776/jobs/01a2a494-4abf-44c7-912a-11c4d23efbff/artifacts/01a2a497-93e3-4ad8-81e1-f9bb99c96430) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/25576dac3fa333d4cabef6b5189ed5825409004e/development/android) | Passed，3m41s；versionCode 4 | 历史错发事故中确认旧控制中心；仅作 0.2.2 历史包 |
| 0.2.10 | [历史 APK Artifact](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/790/jobs/01a2a4a1-3ebe-4399-a42b-49a13b7ada4a/artifacts/01a2a4a4-9a08-466b-8539-42171771e975) | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780/development/android) | Passed；versionName 0.2.10 / code 6 | 实机进入旧界面，UI 验收失败；不作修复交付 |
| 0.2.11 | #825 Artifact 暂不分配；无已确认 canonical APK | 分支 HEAD `c6ffd154a45eebd29f17bd42622986ebcdcbc0b3`；Gradle `versionName=0.2.11`、`versionCode=7`；Manifest Launcher=`FaarHomeActivity`；同意后启动首页 | #814、#825 status 曾为 Passed；#825 页面分支标记与提交所属分支冲突 | 源码修复路径已核实；#825 APK 内身份未知；首次同意/升级冷启动实机验收待测 |
| 0.2.12 | 分支已存在，尚无可确认 APK | `test/0.2.12-test-build-001` HEAD `f56ea8252e52cf887c2671c8a2a0dcb4b900f2ec`；Gradle `versionName=0.2.12`、`versionCode=8`；Manifest Launcher=`FaarHomeActivity` | 未发现可归属该版本的独立 Build 证据；#825 不得归入 | 待测 |

**检索完整性说明：** 本次已检查 main 分支递归 Git tree（593 项，未截断）、Release API（49 个 Release 条目）及对应 Release 正文/Assets。此前把 0.2.3–0.2.6 写成“未找到”是检索范围错误：APK 实际存在于 GitHub Releases，且 Release 正文包含 Build、commit、分支和 SHA。今后索引缺项不再等同于文件不存在。

---


版本身份与验收状态分开管理。当前分类按确认结果登记；Build 编号从上到下递增。

## 版本路线与分类

- **测试版本：** `0.0.x`，用于日常修复、构建和验证。 新测试序列按此规则编号；历史 APK 内已经写入的 `0.2.x` 版本号仅作为历史事实保留，不追溯重命名。
- **正式版本：** `0.x.0`，内部验收稳定后确认；不自动由测试版本升级。
- **实际发行版本：** `x.0.0`，仅用于真正对外发行。
- **Build #12：** 用户确认属于正式版本路线，但应用语义版本号及 APK/Artifact 尚未恢复；Build 编号不能直接当作应用版本号。
- **历史构建证据（应用版本源码侧为 0.2.1）、#18、#21：** 历史测试路线记录。

## 安装包与归档记录

- 历史构建证据（应用版本未知） APK、Artifact 查询信息已在本仓库；完整性清单：[Build-021-manifest.json](../insurance/Build-021-manifest.json)。
- Build #14 APK 已定位于辅助仓库历史 Git 对象，但尚未镜像进本仓库；精确位置、Git blob SHA 和模拟器证据见上方版本台账及 [manifest.json](manifest.json)。
- 所有版本的唯一 APK 入口以本页顶部版本台账为准；源码快照与不可变 commit 入口见[源码归档索引](source-code/README.md)。

## 历史构建与使用记录

- Buildkite #18 自动化测试记录：**Passed**，耗时 **3m23s**；关联提交 `62d92e4`（提交说明为“Buildkite #14 APK unable to open”，属于记录 #14 APK 无法打开的文档提交，不应当作 #18 APK 源码版本）。CI 执行：`androguard-mcp-bridge` unittest、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug`。产物 Debug APK 约 64.5 MB，SHA-256 `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f`。目前只有自动化构建/测试通过记录，没有人工安装、启动或实机操作证据。

## 源码归档

源码快照、精确 commit/tree 引用及各版本复用关系统一见[源码归档索引](source-code/README.md)。版本台账只记录每个版本对应的源码来源，不重复复制同一份源码。

## 通用追溯规则

构建来源、Artifact 元数据和完整性证据字段定义见 [TRACEABILITY.md](TRACEABILITY.md)。机器可读索引见 [manifest.json](manifest.json)。

## Build #21 实机反馈与 UI 调整待办

- **已发现问题**：实机显示时，部分文字与背景颜色相同或过于接近，造成文字无法辨认。
- **调整基准**：显示方面沿用 历史构建证据（应用版本未知） 的 UI，不重做整体布局。
- **微调要求**：仅轻微调整 UI 背景色，降低背景对 UI 边框及圆角的强调；同时保证文字与背景具有清晰对比度。
- **状态**：待后续修正并重新实机验收；当前仅记录需求，未修改运行代码。


## 0.2.7 / 0.2.8 归档与实机记录

- **0.2.7 唯一归档下载包：Build #627**；APK、SHA-256、来源提交、源码树和实机反馈见[版本补档记录](../fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md)。
- **0.2.8 唯一归档下载包：Build #644**。注意：**0.2.8 版本已有实机测试记录**，测试包是历史构建 **Build #639**；用户实测记录：点击屏幕检测授权并成功授权后，随后退出授权面板。Build #644 是当前唯一归档下载包，但没有独立的 #644 安装验收记录。不能把“#644 未单独测试”写成“0.2.8 没有实测”。
- **0.2.3 / Build #138**：APK、来源 commit 和 SHA 已从 GitHub Release 正文恢复；[下载入口与源码追溯](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.3-test)。旧记录所称“APK/源码副本未找到”仅指本地仓库副本/快照缺失，不代表 Release APK 不存在。


## 0.2.9 测试进度

- **0.2.9 / Buildkite #679：CI 已通过，APK 尚未归档。** 来源分支 `test/0.2.9-test-build-001`，来源提交 `b337962f417dd1c115a32fe83de14ff3830dd049`，Buildkite 记录 SHA-256：`8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`。当前没有主仓库 APK 下载入口，不标记为已归档。
- 0.2.9 测试只保留 APK 和测试记录，不制作源码快照；详细进度见 [0.2.9 测试追踪台账](../fixes/0.2.9_TEST_TRACKING_2026-12-23.md)。当前 Buildkite 仅上传同次构建 Artifacts，不创建 GitHub Release/Tag，也不依赖 GitHub Release token。
- APK-Test-Warning Run #28 测试的是旧版 0.2.8 Build #639，不是 0.2.9；它在 API 35 的第二层单应用选择器处未选择 Android AI Access，不能作为 0.2.9 结果。 另有 Buildkite #737：Gradle 显示 BUILD SUCCESSFUL，但 APK Artifact 上传在第 8/10 个分片处中断，Build 以 exit status 1 结束；仅保留 Artifact UUID `01a2a243-77e7-49c2-8d36-2eda863a66f6` 作为失败上传线索，不能当作完整 APK。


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
- **历史 APK 内版本身份：** 0.2.10 / versionCode 6；这是历史测试产物，保留 APK 实际写入的版本号。现行测试版本路线为 `0.0.x`，正式版本为 `0.x.0`，实际发行版本为 `x.0.0`；历史 `0.2.x` 不追溯改名，也不据此改变现行编号规则。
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


## 离线可查询范围与仍未恢复的证据（2026-12-24）

本仓库的版本状态以本文和 `release/manifest.json` 为入口。离线查看时，直接阅读本文件、对应 fixes 记录、源码 commit/tree 摘要和 `insurance/` 文件即可；无需打开 Buildkite、GitHub Release 或其他网页。下载链接只是外部文件传输地址，不是理解版本状态的前提。

| 记录 | 已从仓库/可见 Git 数据恢复 | 仍无法仅凭当前仓库确认 |
|---|---|---|
| 应用版本未知（用户确认属于正式版本路线） | 正式分类；无已登记 APK/Artifact 元数据 | APK 本体、构建来源 commit、CI、安装/验收证据；当前仓库无足够材料恢复 |
| Build #14 | 精确源码快照 100 文件；APK 已定位于辅助仓库 Git 历史：commit `06fdfacca69b537311e00656f6bc5797ca7c5296`，路径 `apks/build-014-app-debug.apk`，67,610,240 bytes，Git blob SHA `fac69d3db2e66b161bf3410583a8c01c778f0562`；两次模拟器日志确认 GradientDrawable 颜色数不足导致崩溃 | APK 尚未镜像进主仓库；APK SHA-256 待读取；源码已确认 versionName `0.2.1` / versionCode `3`、Launcher `FaarControlCenterActivity`，待 APK 二进制独立复核 |
| Build #18 | CI Passed 3m23s；APK SHA-256 `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f`；测试命令见本索引历史记录 | APK 二进制/Artifact 下载地址、准确源码 commit/tree、人工安装与实机结果 |
| Build #21 | APK 在 `insurance/Build-021-app-debug.apk`，67,593,852 bytes；SHA-256 `fcd415780a41675898ecb75ce8c885308f6e01856a999418f6a3287558ac0beb`；完整性清单及 Artifact 查询 JSON 在仓库 | 对应源码 commit/tree、包内 versionName/versionCode、安装启动结果 |
| 0.2.11 | 分支源码已确认 versionName `0.2.11` / code `7`、Launcher `FaarHomeActivity`、同意后转首页；#814 CI 状态记录 | #825 APK 内版本身份及其与实际构建源码的对应关系；真实设备验收 |
| 0.2.12 | 分支 HEAD `f56ea8252e52cf887c2671c8a2a0dcb4b900f2ec`；versionName `0.2.12` / code `8`；Launcher `FaarHomeActivity` | 独立 Buildkite 构建/Artifact、APK 校验值和测试结果 |

**边界：**“当前仓库没有记录”不等于历史上从未存在。若证据仅存于 Buildkite 远端 Artifact、已删除分支或用户设备，必须先把原始证据取回并校验后才能补录；不能把分支源码推断成某个 APK 的构建来源。当前未恢复项目已明确列出，不再笼统写“未找到”。
