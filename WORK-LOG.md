# 持续工作日志

> 只记实际仓库工作；每项一条、简短可核验。保留最近 20 条，更早记录按年份归档到 `index/history/work-logs/`，不删除历史。

格式：`日期｜任务 — 改动路径；验证结果；待办/风险；commit SHA`。未执行的验证明确写“未执行”；无改动写“无”。

## 最近记录

- **2026-12-23｜修复 0.2.9 自动归档变量插值问题** — Buildkite #730 Android 验证 Passed、Artifacts 31，但未发布 GitHub Release；执行命令显示局部变量 `status` 与 `IMAGE` 被 Buildkite 提前插值为空。修正测试分支 Pipeline（`ebbb79d`）和 main Pipeline（`0ca57e2`），更新构建说明与 0.2.9 台账。复读 Pipeline 确认双美元转义已保留；修正后新 Build、Release 三资产和下载校验尚未执行。#730 APK 保留，SHA-256 `9cd7e017aedd13607f2a534355f7b9dfa41edf3576e9b98805305f2838d9cf86`。

- **2026-12-23｜修复 0.2.9 Manifest 主题资源链接并产出 APK** — Buildkite #675 日志确认 `:app:processDebugResources` 因 Manifest 主题名不存在而失败；核对资源定义后将引用修正为 `@style/Theme.FAAR`，提交 `b337962`。Buildkite #679 对该提交 Passed（3m09s），31 个 Artifacts；产出 64.5 MB APK，SHA-256 `8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`，并有 BUILD-INFO、SHA256SUMS、Lint 与单测报告。尚未执行 API 35 模拟器或 Redmi K80 实机屏幕采集验证。

- **2026-12-23｜校正 0.2.9 构建版本身份并记录 CI 失败** — 核实 Buildkite #671 对源码提交 `a3327b3` 的状态为 Failed，但当前无法取得原始 job log，失败步骤/根因未知；检查 Gradle 配置发现版本仍标为 `0.2.2`、versionCode `4`，与目标 `0.2.9-test-build-001` 不符，已改为 `0.2.9` / `5`。提交 `4851d91`；同步更新 0.2.9 测试台账。该提交 CI 状态尚未返回；未取得 APK，未执行模拟器/实机验证。

- **2026-12-23｜校正并归并 0.2.9 测试故障记录** — 将 Run #24–#28 的详细事实统一放在 `fixes/0.2.9_TEST_TRACKING_2026-12-23.md`；补入 Run #28 原始 job log 结论：使用旧 Build 639，API 35 模拟器在点击授权后未保留归属应用的活动 MediaProjection 会话，测试按严格断言失败，Artifact `android-emulator-diagnostics-28`（ID `17637320375`）。技术修复说明改为引用该台账，避免重复维护时间线；`index/IMPLEMENTATION_STATUS.md` 明确区分旧 APK 的失败结果与 0.2.9 待验证状态。未推断 Buildkite #658/#659 失败根因，因原始日志尚未取得。未新增文件、未改源码/CI、未执行新构建。提交：台账 `efcb675`、技术说明 `250a558`、实现状态 `eb7c7e0`；本日志提交待回填。


- **2026-12-23｜建立 0.2.9 测试追踪分支与故障台账** — 创建 `test/0.2.9-test-build-001`，新增 `fixes/0.2.9_TEST_TRACKING_2026-12-23.md`，登记 0.2.8 Build 639 的 Redmi K80 / Android 16 实测故障、APK-Test-Warning Run #24–#28 的授权按钮识别/Python 缺少 sys/Run #27 假阳性经过，以及 Buildkite #658/#659 已确认失败但日志根因待查的状态；同步更新文件目录。0.2.9 APK 尚未构建，模拟器与实机复测均待执行。分支提交：`cf5fdb3`、`7c266ab`；本日志更新提交待回填。

- **2026-12-23｜修复屏幕采集授权流程并统一 AI 服务目录** — Android 14+ 屏幕采集明确请求默认显示屏，所有入口统一走总开关/授权流程；新增 `AiProviderCatalog.kt`，统一接入页、聊天页、首页和控制中心的服务商元数据与就绪状态，补齐百度千帆状态漏检，并新增目录单测。复核 APK-Test-Warning Run #27（`51269487412`）Artifact 后确认原 Success 为假阳性：点击 Start 后停在单应用选择页，MediaProjection 为 null、ProjectionService 不存在；修正公开测试脚本为严格验证应用归属的活动会话和 ProjectionService。新增 `fixes/MEDIA_PROJECTION_AND_PROVIDER_CATALOG_2026-12-23.md` 并更新实现状态/文件索引。Android 源码与文档提交：`d5ec696`、`8c25a17`、`5769668`、`7db7f35`、`7cd58fd`、`8208cce`、`22070e0`、`ba4fa9c`、`4950ed2`、`f228e2b`、`38d75bf`；公开测试仓库脚本提交：`f46bac3`。Buildkite #658 与公开 API 35 Run #28 当时仍在运行；Run #28 使用旧 Build 639，仅验证新断言会识别旧流程问题。未声称新 APK 已构建或真机已通过。

- **2026-12-23｜修正 Build #639 云端诊断下载链路** — 在公开测试仓库 `ywyh9742/APK-Test-Warning` 将 APK 下载由 Release `browser_download_url` 改为 GitHub Release Asset API（asset ID `924433718`，`Accept: application/octet-stream`）；新增 67,724,908 bytes 文件大小与既有 SHA-256 双重校验，下载失败时保留诊断结果；修正 Artifact 步骤名称。测试脚本提交 `d3f0aa4796542f0f75797d0bf873bf74b9a8abcf`，工作流提交 `43d8c8b5b065452bf48f6085128cd2b1aca1dd3e`。脚本与工作流分两次提交，分别触发 GitHub Actions run #3（`51200821211`）和 run #4（`51200825873`）；两轮均已进入模拟器步骤，当前仍在运行，待结果；未改 Android 源码、未重新构建 APK、未完成实机验证。

- **2026-12-22｜记录 Build #21 UI 显示问题与调整基准** — 用户实机反馈：部分文字与背景同色，导致文字不可见；当前 UI 背景色对界面边框/圆角的强调过强。后续显示方案以 Build #18 的 UI 为基准，保留原有布局与视觉结构，仅轻微调整 UI 背景色，弱化背景对边框及圆角的突出感，并确保文字与背景有足够对比度。此项为待处理记录；未改运行代码、未触发构建或测试。

- **2026-12-22｜按确认结果整理版本分类** — 更新 `release/INDEX.md`、`release/README.md`、`release/manifest.json`、`release/source-code/README.md`；Build #12 归正式版，Build #14/#18/#21 归测试版，其中 #21 等待用户实机验收后再决定是否转正。保留原 APK、源码快照和路径，不改 Android 运行代码、不删文件、不触发构建；注明 #12 当前缺少可核验的 APK/Artifact 归档记录。

- **2026-12-22｜全仓结构与索引审计** — 核对 `main` 完整 Git tree（未截断：316 项，242 文件、74 目录）；补齐历史源码快照与根目录资源的文件目录登记，移除已不存在目录的空索引标题，修复失效发行索引链接和过期目录说明；校正 Build #21 查询 JSON 与 APK 本体的大小/哈希字段归属，并核对发行清单 Git blob SHA。未改 Android 源码、构建配置或分支；未触发构建/测试。
- **2026-12-22｜补全 Buildkite #18 实验记录** — 更新 `release/INDEX.md`、`release/README.md`、`release/manifest.json`；补录 CI 实际执行的 androguard-mcp-bridge unittest、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug`，以及 Passed、运行时长 3m23s、APK 约 64.5 MB 和 SHA-256。#18 对应提交 `62d92e4` 的说明是“Buildkite #14 APK unable to open”，不能把该提交误写成 APK 源码版本；未找到 #18 APK 的人工安装/打开/实机操作记录。未改源码/运行代码；未触发新构建。

- **2026-12-21｜清理未构建的 Build 015 测试归档** — 删除 `release/source-code/repair-version/build-015/` 下两份记录；同步清理 `release/INDEX.md`、`release/README.md`、`release/source-code/README.md` 与 `release/manifest.json`。保留 `development/android/` 修复源码、修复分支与 Git 历史；保留 Build #14/#21 归档。验证：待提交后复核完整 Git tree、索引与 JSON。归档清理提交：`5e5b9b8a25fc3da2686bb321307f40b6d655c259`。

- **2026-12-21｜建立统一 AI 入口** — 新增 `AI-START-HERE.md`；更新根 README、index 导航、工作规则和两份文件索引。验证：入口与索引核对、完整 Git tree 未截断；未执行 Android 构建/测试/Lint/实机验证。提交：`677f8a0a913d04df5cf3079e5f9f852aebd4093b`。
- **2026-12-21｜压缩统一手册** — 精简 `AI-START-HERE.md`，保留架构、规则、目录、导航、验证和安全边界；未删除专项资料、未改运行代码。验证：主分支文件及完整 Git tree 核对；未执行 Android 构建/测试/Lint/实机验证。提交：`c067fddd0ad6d785ccb1d03f8e27f5171b4a9a2b`。


- **2026-12-21｜清理冗余占位与配置副本** — 删除 `config/.github/dependabot.yml`、`config/.gitignore`、`trash/.gitkeep`；保留根目录实际生效配置。验证：删除后重新读取完整 Git tree（未截断），共 189 项；未执行 Android 构建/测试/Lint。提交：`b230fcda5e75170f2730fdb4acdbd1f24014c733`。

- **2026-12-21｜清理过期索引与重复文档** — 删除 `index/history/docs/REPOSITORY-INDEX.md`、`index/history/index/navigation/master-index.md`、`index/history/index/overview/project-overview.md`、`index/history/index/standards/development-rules.md`、`index/FILE-RELATION-INDEX.md`；同步移除失效引用，保留当前目录清单与 GitHub 提交历史作为导航/追溯入口。未改运行代码。验证：最新 Git tree 未截断，共 180 项（138 文件、42 目录）；8 个已确认删除路径均不存在；未执行 Android 构建/测试/Lint/实机验证。

- **2026-12-23｜0.2.9 屏幕采集启动状态与错误反馈** — 在 `ProjectionService` 暴露最近启动/编码错误，在 `MainActivity` 系统授权回调后等待服务及帧解码器状态，避免仅凭授权回调就提示采集成功；15 秒内未就绪时显示明确失败/降级状态。改动：`development/android/app/src/main/java/dev/feiyu/faar/ProjectionService.kt`、`MainActivity.kt`；更新 0.2.9 台账与实现状态。Buildkite #671 已触发、检查时 Pending；未取得 APK，未执行新 APK 模拟器测试或 Redmi K80 实测。提交：`0fe5578`、`7c15562`、`a3327b3`；文档提交待回填。

- **2026-12-23｜修复 0.2.9 独立分支测试隔离并简化 APK 归档** — 阅读统一入口、工作指南、AGENTS、测试/实现及 Pipeline。为 `CapabilityTaskEngine` 增加可注入 worker semaphore，生产默认仍使用全局容量 2；独立分支单测隔离测试工作槽并补充失败诊断。Pipeline 归档仅保留 APK，报告仍可作为诊断 Artifact；更新 `BUILDING.md` 与 0.2.9 测试台账。根因仍待新一轮 CI 输出验证；修正后的最终源码提交为 `29d8e05d7ae4f6c2d65665e39e0c8e51051689f5`，Pipeline 最终提交为 `2b47feb1db57ef7214355e7d1474ddbd24482235`；未执行本地测试、Lint、APK 构建或实机验证。

- **2026-12-23｜扩大 0.2.9 任务引擎测试隔离范围** — Buildkite #757 的 114 项单测中，`adapterReportedUnknownOutcomeStopsTheEntireBatch` 失败于 `TIMED_OUT` 状态断言；发现 #745 修复只隔离了计划引擎测试的单个 worker pool，任务引擎测试类其余用例仍共享全局池。将 `CapabilityTaskEngineTest` 全部实例改用测试专属 `Semaphore(2)`，不改变生产默认并发限制。源码提交 `5eb7da87ae263402207473f23910d02ec7c79f61`；新 Buildkite 验证尚未执行。

- **2026-12-24｜创建 0.2.10 并修正启动 UI 回退** — 从 0.2.9 测试分支末端提交 44233cfb062925dd134e02331d286e180f446c55 创建 test/0.2.10-test-build-001；Gradle 版本更新为 0.2.10 / versionCode 6（提交 e0d24f1）。源码核对发现 Manifest 原先将 Launcher 指向旧 FaarControlCenterActivity，而 FaarHomeActivity 未注册为 Launcher；已将启动入口切换到 FaarHomeActivity，旧控制中心保留为内部 Activity（Manifest 提交 6b3ec2b）。新增 0.2.10 修复记录并同步版本三线规则、0.2.9 实机反馈、实现状态与文件目录。未执行 Buildkite、单测、Lint、APK 安装或实机复验；UI 回退修复待 CI 和设备确认。

- **2026-12-24｜修复 0.2.10 协议确认后仍进入旧界面** — 用户实机反馈 Build #790 仍显示旧控制中心。追踪完整启动链后发现 `FaarLegalActivity` 的“同意并进入”仍启动 `FaarControlCenterActivity`，覆盖了 Manifest 的新版 Launcher 路由。创建 `test/0.2.11-test-build-001`，协议确认改为进入 `FaarHomeActivity`，版本升至 0.2.11 / versionCode 7。代码提交 `81a43fc80c879c6c345b491d80f1816f40f4120a`，版本提交 `ddc9d483c50e2c067f266470b2ba61c6abde8171`。Buildkite 和实机复验待执行；0.2.10 #790 标记为 UI 验收失败的历史产物。
- **2026-12-24｜0.2.12 全面 UI/协议入口清理** — 从 0.2.11 提交 `c6ffd154` 创建 `test/0.2.12-test-build-001`，版本升至 0.2.12 / versionCode 8。统一法律版本常量为 4.3.0；删除 MainActivity 不可达的重复协议 UI；Home 法律入口改为完整只读法律页，版本标签改读安装包 versionName；旧控制中心最后调用方已改路由后，删除 `FaarControlCenterActivity` 与 Manifest 注册；保留仍承载实时屏幕会话的 MainActivity 及 Build #14 历史源码快照。同步修正文档、协议称呼、实现状态和文件目录。源码提交：`ee0dbec`、`6d23e1f`、`864c7d5`、`329a01a`、`4e024e5`、`051918a`；审计记录：`9ea437a`。0.2.12 CI、APK 身份检查、模拟器和实机验证尚未执行；Buildkite #819 仅为 0.2.11 CI Passed。
