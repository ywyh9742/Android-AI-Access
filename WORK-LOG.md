- **2026-12-24｜确立软件版本与 CI 构建编号分离规则** — 将强制规则写入 `AI-START-HERE.md`、`release/README.md`、`release/TRACEABILITY.md` 和 `release/INDEX.md`：版本主键、版本表和进度汇报只使用应用语义版本；Build 编号仅作为来源追溯元数据；APK 内版本身份未核实则标为未知，禁止用构建编号补位。同步将发行索引主表首列改为软件版本，并移除已知版本行中的 Build 编号式版本标签；历史构建记录保留为证据。未修改 Android 运行代码，未触发构建或测试。提交后复核：四份规则/索引文档均可重新读取；未执行 Android 构建或测试。

- **2026-12-24｜继续追回历史 APK 并校正测试版本路线** — 按统一入口先核对仓库规则、发行索引、追溯规范和 Buildkite 配置。确认现行测试版本路线为 `0.0.x`；历史 APK 内已有的 `0.2.x` 仅保留为历史二进制身份，不追溯改名。检索辅助仓库 GitHub Actions 的 36 个 Artifact，均为模拟器诊断数据，没有 APK 构建包；主仓库 Actions Artifact 为 0。尝试经 GitHub 文件接口取回 Build #14 APK 时，约 90 MB 的 Base64 响应超过接口 64 MiB 上限，未取得二进制；Buildkite Artifact 下载接口当前没有可用连接器/认证通道，因此 #12、#18、#825 等远端 APK 暂未取回。Build #21 APK 本体仍已在 `insurance/`。同步修正 `release/INDEX.md` 中 0.2.10 的旧路线表述。未改 Android 运行代码、未创建 Release/Tag、未触发构建或测试；未删除任何历史文件。

# 持续工作日志

> 只记实际仓库工作；每项一条、简短可核验。保留最近 20 条，更早记录按年份归档到 `index/history/work-logs/`，不删除历史。

格式：`日期｜任务 — 改动路径；验证结果；待办/风险；commit SHA`。未执行的验证明确写“未执行”；无改动写“无”。

## 最近记录

- **2026-12-24｜校正工作日志分层与时间顺序** — 将此前混合在根日志与历史文件中的记录重新合并去重，按日期归位：根目录保留本次 20 条 2026-12-24 记录，12-21 至 12-23 的 19 条原文统一迁入年度历史日志；不改写历史事实、不丢弃记录。



- **2026-12-24｜补录 0.2.9 Build #737 失败上传线索** — 将历史 Build #737 的 Gradle 成功但 APK Artifact 上传中断记录写入 `release/manifest.json` 和 `release/INDEX.md`：保留分支、短 commit、Artifact UUID 与第 8/10 分片中断信息，明确最终 APK 可用性未知，不能当作完整产物；0.2.9 唯一已确认 CI Passed 产物仍为 #679。未改运行代码、未触发构建。manifest 提交：`695026112e931fa06aedecdae0806ce032561319`；索引提交：`979b2023ee20dd8ce4b4b53cf5aa9932a4f1632f`。



- **2026-12-24｜修复 Buildkite #744 Android 资源链接失败** — `AndroidManifest.xml` 将无效的 `@style/Theme.Android AI Access` 改为工程中实际定义的 `@style/Theme.FAAR`；Build #744 在 `processDebugResources` 因找不到主题资源失败，单测/Lint/APK 组装均未执行。仅修正主题引用；本地构建未执行，等待 Buildkite 复验。Manifest 提交：`7b5a0d0eb52de43d0966ffea134ecf5612795b91`。



- **2026-12-24｜整理 Buildkite #762 APK 与源码链接** — 新增 `fixes/0.2.2_BUILD_762_ARCHIVE_2026-12-24.md`；同步 `release/INDEX.md`、`release/README.md`、`release/source-code/README.md`、`index/FILE-CATALOG.md`。记录 APK Artifact 直链、源码精确 commit `446069d65c88660f428c93d6988629d33c8579b5` 与 ZIP 下载链接、应用版本 0.2.2/versionCode 4、CI Passed 和 SHA-256；实机验收标待测。未复制源码快照、未改 APK、未执行新构建或实机测试。



- **2026-12-24｜复核 Buildkite #762 源码与 APK 对应关系** — 通过 GitHub commit/tree API 核对 #762 页面显示的触发提交 `446069d65c88660f428c93d6988629d33c8579b5`、父提交 `7b5a0d0eb52de43d0966ffea134ecf5612795b91` 和失败构建前提交 `2c17232db4fbe3370d9a666730bd95be78f6ae79`。确认 `2c17232` → `7b5a0d0` 只修改 `development/android/app/src/main/AndroidManifest.xml` 的主题引用；`7b5a0d0` → `446069d` 只修改 `WORK-LOG.md`。递归比较 `development/android/` 的 102 个 tracked 文件，`7b5a0d0` 与 #762 触发提交的路径及 blob SHA 全部一致；精确 Android 子树 SHA 为 `a27117aa9af00ccc44f35b40311b0e5c30e415df`。因此 #762 构建源码已包含 `@style/Theme.FAAR` 修复，后续 WORK-LOG 变更未改变 APK 源码。同步修正 Build #762 归档追溯、release 索引/README、源码导航和文件目录。未改 Android 运行代码、未重新构建 APK。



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