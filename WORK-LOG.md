# 持续工作日志

> 只记实际仓库工作；每项一条、简短可核验。保留最近 20 条，更早记录按年份归档到 `index/history/work-logs/`，不删除历史。

格式：`日期｜任务 — 改动路径；验证结果；待办/风险；commit SHA`。未执行的验证明确写“未执行”；无改动写“无”。

## 最近记录

- **2026-12-21｜Build #14 使用问题备注** — 用户反馈 Build #14 APK 无法打开；已在维修版 README、Artifact 链接记录、release 索引、manifest、Repair Ledger 中标记为用户报告/不可用待诊断。失败阶段、设备详情和根因尚未确认；原始 Artifact、下载链接、SHA-256 与 #13/#14 修复记录全部保留。未改运行代码，未触发 CI。


- **2026-12-21｜R-20261221-006 Build #14 维修版 APK 归档** — 新增 `release/repair-version/build-014/README.md` 与 Artifact 链接 JSON；登记 Buildkite #14 Passed、Job/Artifact ID、构建 Commit、APK SHA-256 和固定下载地址；同步 release 索引/manifest。CI Python bridge 单测、Android 单测、Lint、Debug APK 构建通过；模拟器/Redmi K80 实机未执行。保留 Build #13/#14 原始修复记录。

- **2026-12-21｜R-20261221-006 Manifest 主题资源引用修复** — 修改 `development/android/app/src/main/AndroidManifest.xml`，将不存在的 `@style/Theme.Android AI Access` 改为 `styles.xml` 已定义的 `@style/Theme.FAAR`；根因由 Buildkite #3 的 AAPT 错误确认。源码资源名已交叉核对；修复后构建/APK/测试/Lint/模拟器/实机均待执行。无 APK，未建立维修发行版；Buildkite #3 失败记录保留作审计证据。代码提交：`be80519289a410356e9ac6dd352107948d180728`。详见 `fixes/REPAIR-LEDGER.md`。

- **2026-12-21｜补充维修发行版 APK 交付门槛** — 更新 `index/AGENTS.md`、`index/README.md`、`index/FILE-CATALOG.md`；规定最终没有可确认 APK Artifact 时维修发行版不成立，清理本次维修在 `release/` 的临时版本目录/登记并同步索引；保留 `fixes/` 中真实维修过程、Repair ID、Commit 和失败构建审计证据。仅更新规则，未清理现有文件、未创建版本目录、未生成 APK、未改运行代码。验证：待提交后回读规则和索引。

- **2026-12-21｜确立正式发行版与维修发行版分离规则** — 更新 `index/README.md`、`index/AGENTS.md`、`index/FILE-CATALOG.md`；明确正式版本保留、维修版本独立归档于 `release/repair-version/`、维修过程留在 `fixes/`，并要求发行配置/Commit/构建号/Artifact/SHA-256/验证状态可追溯。仅更新规则与导航，未创建发行目录、未生成 APK、未改运行代码、未删除文件。验证：提交后回读索引与规则，待核对实际链接和新规则一致性。

- **2026-12-21｜R-20261221-001 屏幕采集状态与启动反馈** — 修改 `ProjectionService.kt`、`MainActivity.kt`；状态持久化、失败原因回传、重复启动保护、启动确认轮询；源码回读，未执行构建/测试/Lint/模拟器/实机。代码提交：`017bd9bb`、`2a6da761`、`ba8a5bf1`、`115e04ad`、`2365c41a`、`6077ee4b`。状态：待验证。详见 `fixes/REPAIR-LEDGER.md`。
- **2026-12-21｜R-20261221-002 统一视觉材质与主题行为** — 修改 `FaarAppearance.kt`、`FaarControlCenterActivity.kt`；统一视觉家族，保留 8 种强调色；源码回读，未执行构建/UI 对比/实机验收。代码提交：`f80efb35`、`1bb958f4`、`1fc9768e`、`43b0f5d1`。状态：待逐页验收。详见 `fixes/REPAIR-LEDGER.md`。
- **2026-12-21｜R-20261221-003 JPEG 快照错误可观测性** — 修改 `FrameSnapshotBridge.kt`、`ProjectionService.kt`、`MainActivity.kt`；透传解码器初始化/运行错误并在预览显示；源码回读，未执行构建/设备故障注入。代码提交：`30d5f6af`、`15135f3e`、`7e429f44`、`c8b513ed`、`a3e412d0`、`8020ba4c`。状态：待实机验证。详见 `fixes/REPAIR-LEDGER.md`。
- **2026-12-21｜R-20261221-004 视觉一致性回归测试** — 修改 `FaarAppearanceStyleTest.kt`；增加统一视觉家族、背景/表面/圆角/强调色断言；源码回读，JUnit/Robolectric 未执行。代码提交：`c5919da1`、`1b886642`、`21de1c3a`。状态：测试待运行。详见 `fixes/REPAIR-LEDGER.md`。
- **2026-12-21｜R-20261221-005 屏幕状态代码格式整理** — 修改 `ProjectionService.kt`，只整理缩进、不改变功能；源码回读，未编译。提交：`22d274c7`。详见 `fixes/REPAIR-LEDGER.md`。

- **2026-12-21｜屏幕接入与视觉回归首轮审查** — 新增 `fixes/SCREEN_AND_VISUAL_REGRESSION_2026-12-21.md`；确认视觉系统存在多套风格并行、全局对比度修正可能覆盖语义色；确认屏幕服务启动后立即提示成功、未等待服务确认，真实采集失败根因仍待设备日志。未改运行代码、未删除文件。验证：只读核对 main 源码/Manifest/状态文档；未执行 Android 构建、单测、Lint、模拟器或实机测试。待办：补齐服务状态反馈并实测 H.264/JPEG 两条链路。审查记录提交：`87eab033e92a4a6096f63dab48f2963a0438987c`。
- **2026-12-21｜建立统一 AI 入口** — 新增 `AI-START-HERE.md`；更新根 README、index 导航、工作规则和两份文件索引。验证：入口与索引核对、完整 Git tree 未截断；未执行 Android 构建/测试/Lint/实机验证。提交：`677f8a0a913d04df5cf3079e5f9f852aebd4093b`。
- **2026-12-21｜压缩统一手册** — 精简 `AI-START-HERE.md`，保留架构、规则、目录、导航、验证和安全边界；未删除专项资料、未改运行代码。验证：主分支文件及完整 Git tree 核对；未执行 Android 构建/测试/Lint/实机验证。提交：`c067fddd0ad6d785ccb1d03f8e27f5171b4a9a2b`。

## 历史归档

暂无。达到 20 条记录后按规则归档。

- **2026-12-21｜清理冗余占位与配置副本** — 删除 `config/.github/dependabot.yml`、`config/.gitignore`、`trash/.gitkeep`；保留根目录实际生效配置。验证：删除后重新读取完整 Git tree（未截断），共 189 项；未执行 Android 构建/测试/Lint。提交：`b230fcda5e75170f2730fdb4acdbd1f24014c733`。

- **2026-12-21｜清理过期索引与重复文档** — 删除 `index/history/docs/REPOSITORY-INDEX.md`、`index/history/index/navigation/master-index.md`、`index/history/index/overview/project-overview.md`、`index/history/index/standards/development-rules.md`、`index/FILE-RELATION-INDEX.md`；同步移除失效引用，保留当前目录清单与 GitHub 提交历史作为导航/追溯入口。未改运行代码。验证：最新 Git tree 未截断，共 180 项（138 文件、42 目录）；8 个已确认删除路径均不存在；未执行 Android 构建/测试/Lint/实机验证。

- **2026-12-21｜修复记录制度与入口索引完善** — 新增 `fixes/REPAIR-LEDGER.md`，将首轮修复拆为 R-001～R-005；同步在根 `README.md`、`AI-START-HERE.md`、`index/README.md`、`index/AGENTS.md`、`index/FILE-CATALOG.md` 增加修复总账入口和逐项留痕规则，并在缺陷记录中加入总账链接。验证：逐项回读入口和索引文本、核对相对链接目标及 Repair ID；未执行 Android 构建/测试/Lint/模拟器/实机。文档提交：`4c9f20cb`（总账）、`f0ecdab7`（缺陷页链接）、`84cd1375`、`37878ddb`、`f159ec92`、`0d404fe6`、`b49921fc`（入口与索引）。状态：文档与规则已提交；后续每项修复按唯一编号持续追加。
