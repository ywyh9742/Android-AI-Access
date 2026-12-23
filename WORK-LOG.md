# 持续工作日志

> 只记实际仓库工作；每项一条、简短可核验。保留最近 20 条，更早记录按年份归档到 `index/history/work-logs/`，不删除历史。

格式：`日期｜任务 — 改动路径；验证结果；待办/风险；commit SHA`。未执行的验证明确写“未执行”；无改动写“无”。

## 最近记录

- **2026-12-22｜补全 Buildkite #18 实验记录** — 更新 `release/INDEX.md`、`release/README.md`、`release/manifest.json`；补录 CI 实际执行的 androguard-mcp-bridge unittest、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug`，以及 Passed、运行时长 3m23s、APK 约 64.5 MB 和 SHA-256。#18 对应提交 `62d92e4` 的说明是“Buildkite #14 APK unable to open”，不能把该提交误写成 APK 源码版本；未找到 #18 APK 的人工安装/打开/实机操作记录。未改源码/运行代码；未触发新构建。



- **2026-12-21｜清理未构建的 Build 015 测试归档** — 删除 `release/source-code/repair-version/build-015/` 下两份记录；同步清理 `release/INDEX.md`、`release/README.md`、`release/source-code/README.md` 与 `release/manifest.json`。保留 `development/android/` 修复源码、修复分支与 Git 历史；保留 Build #14/#21 归档。验证：待提交后复核完整 Git tree、索引与 JSON。归档清理提交：`5e5b9b8a25fc3da2686bb321307f40b6d655c259`。



- **2026-12-21｜建立统一 AI 入口** — 新增 `AI-START-HERE.md`；更新根 README、index 导航、工作规则和两份文件索引。验证：入口与索引核对、完整 Git tree 未截断；未执行 Android 构建/测试/Lint/实机验证。提交：`677f8a0a913d04df5cf3079e5f9f852aebd4093b`。


- **2026-12-21｜压缩统一手册** — 精简 `AI-START-HERE.md`，保留架构、规则、目录、导航、验证和安全边界；未删除专项资料、未改运行代码。验证：主分支文件及完整 Git tree 核对；未执行 Android 构建/测试/Lint/实机验证。提交：`c067fddd0ad6d785ccb1d03f8e27f5171b4a9a2b`。




- **2026-12-21｜清理冗余占位与配置副本** — 删除 `config/.github/dependabot.yml`、`config/.gitignore`、`trash/.gitkeep`；保留根目录实际生效配置。验证：删除后重新读取完整 Git tree（未截断），共 189 项；未执行 Android 构建/测试/Lint。提交：`b230fcda5e75170f2730fdb4acdbd1f24014c733`。



- **2026-12-21｜清理过期索引与重复文档** — 删除 `index/history/docs/REPOSITORY-INDEX.md`、`index/history/index/navigation/master-index.md`、`index/history/index/overview/project-overview.md`、`index/history/index/standards/development-rules.md`、`index/FILE-RELATION-INDEX.md`；同步移除失效引用，保留当前目录清单与 GitHub 提交历史作为导航/追溯入口。未改运行代码。验证：最新 Git tree 未截断，共 180 项（138 文件、42 目录）；8 个已确认删除路径均不存在；未执行 Android 构建/测试/Lint/实机验证。



- **2026-12-23｜补齐 0.2.7 / 0.2.8 版本归档与实机记录** — 0.2.7 唯一归档 APK 选 Build #627，恢复实机问题反馈并引用精确 Android tree；0.2.8 唯一归档 APK 选最新 Build #644，Build #639 保留为已实测历史记录（授权后数秒退出），#639/#644 Android tree 完全相同，共用一份源码快照。新增归档门禁：每个应用版本仅一个 canonical APK，源码必须指向精确 Git tree，CI 与实机结果分开。0.2.3 Build #138 仅保留历史路径线索，明确标记不完整。未改 Android 运行代码；未执行新构建、自动化测试或实机验证。归档内容提交：`8eb1366c218233e3a2d9e433bb187a286b7f7bc9`；索引/规则更新：`f7c59b3`、`53d7815`、`832c222`、`e9172db`、`02ba477`、`df3a05e`。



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

- **2026-12-24｜继续整理版本台账与历史日志** — 将 `release/INDEX.md` 按 Build 编号重新排序，明确 Build #14 对应源码侧版本 0.2.1；在 `release/manifest.json` 补入 Build #14 辅助仓库 APK 的精确历史位置、Git blob SHA、字节数、源码侧版本身份和模拟器崩溃证据，并明确 Git blob SHA 不等于 APK SHA-256。将根目录 `WORK-LOG.md` 压缩为最近 20 条，较早记录原文迁入 `index/history/work-logs/WORK-LOG-2026.md`。验证：manifest JSON 解析通过；归档与保留条数复核；未改 Android 运行代码、未删除 APK/源码/历史 Release、未触发构建或测试。索引提交：`24be825a638f33ae53b28e60d4a86531a38b0092`；manifest 提交：`b1f25bcf4385c06630a577efa9dfe512a4307fb0`。
