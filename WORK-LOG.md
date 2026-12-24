- **2026-12-24｜归档 0.2.2 Buildkite #776** — 将 #776 设为 0.2.2 当前唯一 APK 下载入口，保留 #762 历史记录；新增 `fixes/0.2.2_BUILD_776_ARCHIVE_2026-12-24.md`，更新 `release/manifest.json`、`release/INDEX.md`、`release/README.md`、`index/FILE-CATALOG.md`。Buildkite Passed 3m41s；APK Artifact 64.5 MB；触发提交 `25576dac3fa333d4cabef6b5189ed5825409004e`；Android 子树 SHA `a27117aa9af00ccc44f35b40311b0e5c30e415df`，102 文件，与 #762 来源一致。Artifact 摘要取自 Buildkite 页面，未本地复算；未执行实机测试。相关文档提交：f38ca95d76d1b5aa2f9cf0caf70d12056f39c77c、2bce634d4fa25e78434651d04e10a645c65683eb、7df83394f90682c7d8482359eb1a7675a19c1d75、38c9acaaf68947a2559ba1f29af068a97d6afecc、951c646b1eb4a4c9c04bf2a664e2ce09ac4e0cb4。



- **2026-12-24｜记录 APK 错发事故并建立强制交付门禁** — 复核确认 Buildkite #776 来自 main、应用版本 0.2.2/versionCode 4，Manifest Launcher 仍为旧 `FaarControlCenterActivity`；目标 0.2.10 分支已将新版 `FaarHomeActivity` 设为 Launcher。错发原因是交付前未核对目标版本、Build 分支/commit、APK 内版本和启动入口的一致性。新增 `fixes/2026-12-24_APK-WRONG-BUILD-INCIDENT.md`，并将强制门禁写入统一入口、发行索引、README、manifest 和文件目录。未改 Android 运行代码；未触发构建或实机测试。



- **2026-12-24｜归档 0.2.10 Buildkite #790** — 核对分支 `test/0.2.10-test-build-001`、触发提交 `c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780`、Gradle 版本 0.2.10/versionCode 6、Manifest Launcher `FaarHomeActivity`；Buildkite #790 Passed（3m45s），Artifact 64.5 MB，页面摘要 `cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5`。固定 Android 源码 commit 与 tree SHA `42221dd70378469ac17036b5a8343fdb0a2ae6be`（102 文件），登记唯一 APK 直链并更新 release 索引/清单。实机验收待用户执行；未重新计算 APK 摘要、未进行实机测试。



- **2026-12-24｜更正 0.2.10 #790 归档验收状态** — 用户实机确认仍进入旧版界面；将 #790 从“唯一可交付修复包”更正为“CI 通过、UI 实机验收失败的历史测试产物”。更新 release 索引、说明、manifest 和归档证据；根因及 0.2.11 修复记录见 `fixes/0.2.10_UI_LAUNCHER_REGRESSION_2026-12-24.md` 与 0.2.11 分支。未删除 APK 或源码追溯。



- **2026-12-24｜登记 Buildkite #825 APK（身份待核验）** — 新增 `fixes/BUILD_825_APK_ARCHIVE_PENDING_IDENTITY_2026-12-24.md`，同步 `release/INDEX.md` 与 `release/README.md`。记录 APK Artifact 直链、64.5 MB、Buildkite 页面 SHA-256、Build #825 Passed、页面分支 `test/0.2.12-test-build-001` 与提交 `c6ffd154a45eebd29f17bd42622986ebcdcbc0b3`。由于提交说明关联 0.2.11 修复但构建页面分支显示 0.2.12，APK 内 versionName/versionCode/Manifest 未核验，故只登记待核验产物，不认定为任一版本的 canonical APK；模拟器/实机未验证。未修改 Android 运行代码。归档记录提交：`641938b3d113b4f73fcf8328c9613d1c4890b0b3`；索引提交：`8b2d7fa2e249eac8f5480e7319ca0ad5f21663e4`；README 提交：`292634496a224a663e7f932c7d72d787487db269`。



- **2026-12-24｜全仓归档索引恢复与检索范围纠错** — 复核 main 递归 Git tree（593 项，`truncated=false`）、release manifest、仓库文件和 GitHub Releases API（49 条 Release）。发现此前仅检查 main 索引/目录，未查询 Releases API，导致 0.2.3–0.2.6 的 APK 明明存在却被误写为“未找到”。从 Release 正文恢复：0.2.3/#138（commit `d68e848...`）、0.2.4/#166（`95fa63a...`）、0.2.5/#404（`8601f57...`）、0.2.6/#444（`046c518...`）的 APK 下载、来源分支/commit、大小和 SHA-256；0.2.5/0.2.6 历史 Release 分别有 26/13 条，按最大 Build 编号选一个 canonical 下载入口。新增 `fixes/0.2.3-0.2.6_ARCHIVE_RECOVERY_2026-12-24.md`；更新 `release/INDEX.md`、`release/README.md`、`release/manifest.json`、`release/source-code/README.md`、`release/TRACEABILITY.md`、`fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md` 和 `index/FILE-CATALOG.md`。另澄清 Build #21 APK 本体在 `insurance/`，但 Build #21 精确源码快照并未保存；Build #14 源码快照有 100 个文件。未改 Android 运行代码、未删除历史 Release、未创建新 Release/Tag、未触发构建。APK SHA 取自 Release 正文，尚未下载独立复算；模拟器/实机状态不据此推定。



- **2026-12-24｜补强版本台账的离线可复核性** — 更新 `AI-START-HERE.md`、`release/INDEX.md`、`release/README.md`、`release/TRACEABILITY.md`：明确仓库内版本台账是离线状态入口，外部网页仅作维护取证/可选下载；将 0.2.11 的源码版本号、versionCode、Launcher 与法律同意跳转证据写入版本行；将 0.2.12 的分支 HEAD、versionName/versionCode 与 Launcher 记录入库；修正 0.2.9 仍依赖 GitHub Release token 的过期说明。补列 #12/#14/#18/#21 和 #825 仍缺的原始证据，不把远端未取回内容伪装成已归档。核验 main 递归 Git tree 594 项、`truncated=false`；可见分支 11 条；未修改 Android 运行代码、未删除文件、未触发构建。APK 身份与远端 Buildkite Artifact 仍有待恢复项。



- **2026-12-24｜同步机器可读版本清单** — 更新 `release/manifest.json`：纠正 0.2.3 已恢复 APK/源码记录后的旧状态，补入 0.2.11 与 0.2.12 已核实的分支源码版本信息，并登记 #825 Artifact 身份冲突和未知字段；JSON 重新解析通过。未更改 APK、源码或构建配置。



- **2026-12-24｜追回 Build #14 APK 线索与模拟器原始证据** — 在辅助仓库 `APK-Test-Warning` 的 Git 历史树中定位 `apks/build-014-app-debug.apk`：commit `844b1b0fd0c930c8492f7d498029f025559a9e33`，67,610,240 bytes，Git blob SHA `fac69d3db2e66b161bf3410583a8c01c778f0562`。下载并检查两份 Build 014 模拟器诊断包（Actions artifact IDs `17436260663`、`17438010987`），确认安装成功、启动至 `FaarLegalActivity` 后崩溃，原始 logcat 异常为 `IllegalArgumentException: needs >= 2 number of colors`，栈位于 `GradientDrawable` 绘制。更新版本索引与 manifest。APK 原始字节尚未复制进主仓库，SHA-256/versionName/versionCode 尚未验证，不将 Git blob SHA 误称 APK SHA-256。



- **2026-12-24｜发行归档整理最终核验** — 复核 main 递归 Git tree：596 项、`truncated=false`；`release/manifest.json` 可正常解析；根日志保留 20 条、历史日志归档 17 条；`release/INDEX.md`、README、源码索引、追溯规则、统一入口和文件目录中的相对链接均通过路径核验。未执行 Android 构建、自动化测试或实机测试；本次仅整理归档文档和索引。



- **2026-12-24｜清理重复导航并修正过期归档说明** — 合并 `index/README.md` 中重复导航表，移除 `index/FILE-CATALOG.md` 重复表头，修正 `release/TRACEABILITY.md` 中与当前 Artifact-only Buildkite 流程冲突的 GitHub Release 自动发布说明。仅清理重复/过期文字；未删除文件、未改 Android 源码或构建配置，未触发构建。



- **2026-12-24｜补齐 Build #14 包内版本的源码侧证据** — 从已归档的 100 文件精确源码快照读取 Gradle 与 Manifest：versionName `0.2.1`、versionCode `3`、Launcher `FaarControlCenterActivity`；与 APK-Test-Warning 原始模拟器启动记录中的组件一致。更新 `release/INDEX.md` 与 `release/manifest.json`。注意这些值来自构建源码，尚未对 APK 二进制独立读取验证。



- **2026-12-24｜继续整理版本台账与历史日志** — 将 `release/INDEX.md` 按 Build 编号重新排序，明确 Build #14 对应源码侧版本 0.2.1；在 `release/manifest.json` 补入 Build #14 辅助仓库 APK 的精确历史位置、Git blob SHA、字节数、源码侧版本身份和模拟器崩溃证据，并明确 Git blob SHA 不等于 APK SHA-256。将根目录 `WORK-LOG.md` 压缩为最近 20 条，较早记录原文迁入 `index/history/work-logs/WORK-LOG-2026.md`。验证：manifest JSON 解析通过；归档与保留条数复核；未改 Android 运行代码、未删除 APK/源码/历史 Release、未触发构建或测试。索引提交：`24be825a638f33ae53b28e60d4a86531a38b0092`；manifest 提交：`b1f25bcf4385c06630a577efa9dfe512a4307fb0`。



- **2026-12-24｜精简发行索引重复内容** — 将三条版本路线（测试 `0.2.x`、正式 `0.x.0`、实际发行 `x.0.0`）集中写入 `release/INDEX.md`，删除重复的 Build 分类/安装包/源码清单段落，保留 #18 CI 细节、#21 UI 待办及各版本专属追溯记录；增加 Build #14 辅助仓库 APK 原始文件直链。将 `release/README.md` 改为简短入口，不再复制 0.2.3–0.2.6 版本表。验证：索引主表按 Build 编号排序；相关专属记录保留；未删除任何 APK、源码或历史 Release，未改 Android 运行代码、未触发构建。索引提交：`2c6c8bb5c7ad5fca78ce0eaa9d207a0b8050937c`、`697517a2ef2e3e4fa42c7c06f31137e8136bff8b`；README 提交：`03bccf0ecc5f34201c0b66b5606844ecbea6b151`。

- **2026-12-24｜按软件版本清理独立构建档案** — 清理无明确软件版本归属的待核验构建记录，以及与 0.2.2 同一源码树重复的旧构建记录；保留 0.2.2 唯一 APK/源码入口、0.2.10 版本记录及必要来源字段。同步版本索引与机器清单；未删除 APK、源码快照或既有 GitHub Releases，未触发 Android 构建/测试。

- **2026-12-24｜清除独立构建档案并统一版本目录** — 将 0.2.1、0.2.7、0.2.8 源码快照目录改为软件版本号；移除无法确认软件版本的旧初始包及其构建元数据；删除独立的 0.2.2/0.2.10 构建归档说明，将必要状态并入版本总表；将 0.2.9 测试记录改为版本记录。重写源码导航、版本索引和机器清单，移除独立历史构建台账。未改 Android 运行代码，未触发构建/测试；保留既有版本 APK 下载入口和有价值的版本测试结论。

- **2026-12-24｜纠正实测记录口径并核验版本索引** — 更新 `release/INDEX.md` 与 `release/TRACEABILITY.md`：明确“未关联摘要≠未实测”，禁止将实测写成“待修缮/维修中”；用户确认已有的历史测试统一标记为已实测，缺少摘要只列为关联待办。纠正 0.2.3–0.2.6、0.2.9、0.2.11、0.2.12 的实测状态表述；将 0.2.12 Build #825 明确标为身份待核验候选，不认定为 0.2.11 或 0.2.12 的正式归档 APK。核对入口规则后仅修改索引/追溯/工作日志，未改 Android 运行代码、APK 或源码。

- **2026-12-24｜恢复版本实测摘要并纠正归档状态** — 更新 `release/INDEX.md`、`release/manifest.json`、`fixes/0.2.3-0.2.6_VERSION_ARCHIVE.md`、`fixes/0.2.9_TEST_RECORD.md` 与 APK 错发事故记录：补入 0.2.4/#166、0.2.5/#237、0.2.6/#428 的用户实测现象；补回 0.2.9 UI 回退和 0.2.10/#790 协议确认后仍跳旧控制中心的实测结论；记录 0.2.11/#819 部分修复及残留问题；明确 #825 身份冲突。0.2.3 已确认实测，不因摘要展示情况标记未测。仅修改归档文档/机器清单，未修改 Android 运行代码、APK 或源码；未运行构建。

- **2026-12-24｜复核并纠正 0.2.1–0.2.12 版本总表** — 重新以当前 main 为准检查 `AI-START-HERE.md`、release 规则、版本索引、manifest、源码导航及版本实测原始记录；发现索引中 0.2.4–0.2.6、0.2.9、0.2.11、0.2.12 仍有旧的“待关联”摘要，且 0.2.2 未区分 Build #70 版本级实测与 #776 唯一归档 APK。已同步修正 `release/INDEX.md` 与 `release/manifest.json`：分别记录 APK/源码归档、用户实测、CI、设备验收及身份待核验；明确 0.2.8 的 #639 实测不等于 #644 独立验收，0.2.10/#790 实机失败，0.2.11/#819 部分修复仍未整包通过，0.2.12/#825 身份冲突。未修改 Android 运行代码、APK 或源码；未触发构建。


- **2026-12-24｜统一用户实测反馈口径并纠正版本归档** — 按用户确认，明确用户实际使用后反馈的内容就是该版本实测结果；用户明确给出的判断按原意记录，不另设推断验收层，不将观察到的问题擅自扩大为整包不通过。修正 0.2.7、0.2.10、0.2.11 的错误验收措辞；将 0.2.12 从有效版本总表移至未确认历史线索，保留其分支与 #825 身份冲突证据。同步更新 `AI-START-HERE.md`、`release/INDEX.md`、`release/README.md`、`release/manifest.json` 和 APK 错发事故记录。manifest JSON 解析与版本分组复核通过；未改 Android 运行代码、APK 或源码，未执行构建/模拟器/实机测试。


- **2026-12-24｜补建 0.2.11 用户实测专页并关联版本索引** — 新增 `fixes/0.2.11_TEST_RECORD.md`，按用户反馈原意记录 Build #819 的部分首页跳转修复及旧协议、旧页面、旧版本信息和旧控制中心残留；区分源码侧版本身份、CI、模拟器、实机和 APK 归档状态。更新 `release/INDEX.md` 与 `index/FILE-CATALOG.md` 建立入口。提交：记录 `8b7801168d3742b7d7b85e91fb9bfec9ef2fdd3b`；索引 `89b4244d3d9b2e6444903a7dc012314aa1e78635`；目录 `2d641764bcf979ada67428e365bcd2f10c613944`。未修改 APK 或 Android 运行代码，未执行构建/模拟器测试。


- **2026-12-24｜补齐版本级实测记录与来源索引** — 新增 `fixes/0.2.10_TEST_RECORD.md`，归纳用户安装 0.2.10 后仍进入旧界面、协议同意后跳旧 `FaarControlCenterActivity` 的实测反馈，并区分 #790 CI、源码身份和未镜像 APK；新增 `fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`，保留源码分支与 #825 页面 commit 冲突、APK 内版本和独立用户实测尚未确认的事实。更新 `release/INDEX.md`、`release/manifest.json`、`release/source-code/README.md`、`index/FILE-CATALOG.md`，将 0.2.10/0.2.11 实测专页和 0.2.12 候选核查链接接入版本导航。0.2.9、0.2.10、0.2.11 APK 原始字节仍无法从当前可用工具直接取回，未伪称已镜像；对应远端 Artifact/来源链接与 SHA 记录保留。未改 Android 运行代码、未改 APK、未执行构建/模拟器/实机测试。提交：0.2.10 记录 `22ffa69f77010435cfbcd43adec5625bcdcd1292`；0.2.12 记录 `6dbae509ae74f84bd8def2675f331b9c753cd075`；索引 `fbeb5dde3e276d93e480f4f9ebcfc3d87cbc1bbb`；manifest `0709a0051a90d20a29a76dc5073c4934afdb32ef`；源码导航 `67476a6636d8b4d500ae53d86fc16e146164e320`；文件目录 `792e4d1997b4f2ca9b054ff405d168a5cc53b544`。


- **2026-12-24｜恢复完整逐文件目录并补齐版本记录入口** — 回读发现 `index/FILE-CATALOG.md` 在前序更新中被截断为局部条目；从 Git 历史提交 `972b8f895fce2b1a90d2cf35a3bc1410ceee9460` 恢复完整 32 KB 文件目录，并补入 0.2.10、0.2.11、0.2.12 实测/候选记录入口。恢复后文件约 33 KB，原有逐文件导航与目录说明保留。未改 APK、Android 运行代码或源码。提交 `385cbbd84dce1c03317e8e20c4cf5967f3e3f237`。


- **2026-12-24｜补齐 0.2.12 候选构建证据并同步索引** — 从历史对话重新取回 Buildkite #825 的准确来源信息：CI Passed（分析桥测试、Android JVM 单测、Lint、Debug APK 组装）；Artifact `app-debug.apk`，约 64.5 MB，页面登记 SHA-256 `4ff3083b3b03bd3292e837975ec6587e7e6ec60c85ee51992d81df349c70a6ab`，摘要尚未独立复算。将 Build #825 页面、CI 检查、APK 文件名/大小/摘要及模拟器/用户实测未知状态补入 `fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`、`release/manifest.json` 和 `release/INDEX.md`。仍因页面 commit 与候选源码 HEAD 冲突，未认定 APK 属于 0.2.12 或 0.2.11。记录提交 `f94b26d14e656357553337dbf1f8023d33ade9c9`；manifest `93d5a8c63bc71852b02a4ebd82b401e3ca656653`；索引 `0c8621d180aded6df652ee40cd69b0a509863525`。未下载 APK 原始字节，未执行实机测试。


- **2026-12-24｜按用户决定移除 0.2.11 与 0.2.12 版本归档** — 从 `release/INDEX.md`、`release/manifest.json`、`release/source-code/README.md`、`index/FILE-CATALOG.md` 移除版本行、候选线索与记录导航；删除 `fixes/0.2.11_TEST_RECORD.md`、`fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`。更新 manifest 版本统计为 10 个已归档版本。远端源码分支和 Buildkite 历史运行未删除。未能通过当前工具下载 Buildkite APK 二进制；0.2.9/0.2.10 尚未镜像。
- **2026-12-24｜建立 0.2.9/0.2.10 GitHub Actions 历史 APK 恢复入口** — 新增 `.github/workflows/archive-recovery.yml` 与 `tools/archive-recovery/recover-0.2.9-0.2.10.sh`，只处理 Buildkite #679（0.2.9）和 #790（0.2.10），下载后分别校验已记录 SHA-256，再将 APK 与校验文件提交至 `insurance/`；不重新编译、不涉及其他历史版本。工作流与脚本提交：`cc5855de7ba5888f3a08b3a24385add0588c4cad`、`c8e0fc65047dd374e422fd2c25db9c47c5e2b804`。尚未触发运行；需要仓库 Actions secret `BUILDKITE_API_TOKEN`（Buildkite `read_artifacts` 权限），运行成功前不标记 APK 已归档。

- **2026-12-24｜建立 ARM64 历史 APK 恢复任务** — 确认 Default cluster 存在 `linux-arm64-small` Hosted Linux ARM64 队列；在 `config/.buildkite/pipeline.yml` 增加仅当 `main` 分支且显式设置 `RECOVER_HISTORICAL_APKS=1` 时运行的恢复步骤，限定 ARM64 队列，并仅向该步骤注入现有 `ARTIFACTS_READ_TOKEN` 与 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`。新增 `tools/archive-recovery/run-buildkite-recovery.sh`：只下载 #679/0.2.9 与 #790/0.2.10，校验既有 SHA-256，先上传 Buildkite 备份 Artifact，再尝试将 APK/校验文件推入仓库。提交：pipeline `95dc885f88c7fe8a61988d00ef8da48d1c8b2b96`；脚本 `32d5bd3e2b520dda893d78d45b794e8ba9d4fc54`。**尚未运行**；GitHub 写入 Secret 的访问策略/权限仍需由实际任务验证；尚未更新版本索引/manifest，只有在 APK 成功进入仓库后再同步归档台账。
- **2026-12-24｜修正历史 APK 恢复任务的队列隔离** — 根据 Buildkite #1079 页面，失败发生在 `Load Android CI`（0 秒，分配到 `linux-small`/AMD64），恢复步骤尚未启动；该页面不能证明恢复环境变量已传入。将 pipeline 上传/默认队列改为 `linux-arm64-small`，普通 Android validation 显式保留 `linux-small`，并在 `RECOVER_HISTORICAL_APKS=1` 时跳过普通 AMD64 构建，避免恢复任务误触发耗尽额度的队列。先阅读 `AI-START-HERE.md`、工作指南及 `development/android/BUILDING.md`。Pipeline 修复提交：`1033853a668cc4b102cfaae873ca2a9ca403bc0d`。尚未触发或验证新的 Build；0.2.9/0.2.10 APK 尚未恢复归档。


- **2026-12-24｜诊断历史 APK 恢复任务的 Buildkite 401** — 根据 #1083 的首个 Artifact 列表请求返回 HTTP 401，调整 `tools/archive-recovery/run-buildkite-recovery.sh`：下载前先调用无需额外 scope 的 `GET /v2/access-token`，仅输出 Token 描述、scope 与过期信息并验证 `read_artifacts`；随后对 Artifact 列表请求输出 HTTP 状态及错误响应正文，绝不输出凭据或 Authorization header。核对 Buildkite 官方 REST 文档，Artifact 列表路径、Build number 用法及 `read_artifacts` 要求与当前请求一致。脚本提交：`d202d6862fe1b23c1975efc199ea426167c041a5`；诊断输出修正提交：`4d6f2e6ae787f58613c09ae6b6b1cc4702777b01`。尚未重跑；尚未下载或归档 0.2.9/0.2.10 APK，根因待诊断运行结果确认。


- **2026-12-24｜修复历史 APK 下载请求缺少 Buildkite 认证头** — Buildkite #1087 诊断结果：Token preflight HTTP 200，身份为 `APK-Archive-Reader` 且包含 `read_artifacts`；Build #679 Artifact 列表 HTTP 200，说明注入 Secret、Token 身份、权限和列表接口均正常。随后下载请求 HTTP 401，根因是恢复脚本取得 `download_url` 后使用 curl 下载时漏传 `Authorization: Bearer`。已在下载请求加入现有只读 Token，并保留 HTTPS 重定向跟随；curl 默认不会向不同主机转发 Authorization 凭据。修改脚本提交：`f84ade7a0af43482f81eb6523d2b28e2ddf34308`。Buildkite 官方文档确认 Artifact 下载接口要求 `read_artifacts`，返回 302 到临时下载地址。尚未重跑；两个 APK 仍未下载、未归档，需下一次恢复任务验证。


- **2026-12-24｜恢复并归档历史 APK 0.2.9、0.2.10** — Buildkite #1090 Passed（40 秒）；ARM64 恢复步骤成功完成。将 Buildkite #679 的 0.2.9 APK（67,610,240 bytes，SHA-256 `8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`）与 #790 的 0.2.10 APK（67,610,244 bytes，SHA-256 `cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5`）及各自 `.sha256` 校验文件写入 `insurance/`。恢复脚本按预存摘要执行校验；GitHub main 目录已回读确认四个文件存在且大小正确。更新 `release/INDEX.md`、`release/manifest.json`、`index/FILE-CATALOG.md`。未修改 Android 源码；未执行新的模拟器或实机测试；0.2.10 原有 UI 实测问题不变。