# WORK-LOG 历史归档｜2026

> 从根目录 `WORK-LOG.md` 按原文迁入的较早记录。只归档，不改写事实；当前最近 20 条仍保留在根目录工作日志。

- **2026-12-24｜清理重复导航并修正过期归档说明** — 合并 `index/README.md` 中重复导航表，移除 `index/FILE-CATALOG.md` 重复表头，修正 `release/TRACEABILITY.md` 中与当前 Artifact-only Buildkite 流程冲突的 GitHub Release 自动发布说明。仅清理重复/过期文字；未删除文件、未改 Android 源码或构建配置，未触发构建。


- **2026-12-23｜将 Buildkite 归档限定为 APK Artifacts** — main 的 `config/.buildkite/pipeline.yml` 移除 GitHub Release 发布步骤及 token 依赖；APK、SHA256SUMS、BUILD-INFO.txt 改为 Buildkite Artifact 上传并各自最多重试 3 次。同步更新 `development/android/BUILDING.md`。Pipeline 提交 `015b731dcc8b73d437af61d229ce77b55ffc3cdd`，构建文档提交 `4ee734bb0987d0f397d5161ea9e98f66faa21cec`。未触发新构建，上传重试尚未实测。


- **2026-12-23｜为 0.2.9 分支接入自动归档并准备重跑** — 将已修正的 `config/.buildkite/pipeline.yml` 同步到 `test/0.2.9-test-build-001`，分支提交 `0425fdd5b10da03126acb63aee5501be522d6942`；通过 GitHub tree API 核实 `development/android/` 子树 `09b06289811610c50141d47c6fdcfa8cd41bb383` 与原始 #679 来源完全一致，仅 CI 配置变化。更新 0.2.9 台账；Buildkite 重跑尚未触发，等待首次端到端验证发布逻辑。


- **2026-12-23｜接入 Buildkite GitHub Release 自动发布** — 更新 `config/.buildkite/pipeline.yml`：成功完成单测、Lint、APK 组装后，在 EXIT 发布阶段校验 APK SHA-256 与 BUILD-INFO commit，并通过 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` 创建版本/Build 唯一 prerelease，上传 APK、SHA256SUMS、BUILD-INFO.txt；拒绝覆盖已有 asset，发布失败使构建失败。发布脚本在构建 Docker 镜像内执行并显式传入必要环境变量。同步更新 `development/android/BUILDING.md`、`release/TRACEABILITY.md`、`release/INDEX.md`。提交：`e35abef`、`8aca4f8`、`6087a4b`、`b7392d0`、`7335a1a`、`051a8d9`（以各文件对应提交为准）。未触发 Buildkite 实际运行；secret 是否已配置及端到端发布尚待首次运行验证。


- **2026-12-23｜补充 Buildkite APK 归档标准流程** — 更新 `development/android/BUILDING.md`、`release/TRACEABILITY.md`、`release/INDEX.md`：明确 Buildkite Passed 不等于 APK 已归档；冻结版本/提交/tree 身份；同一构建核验 APK、SHA256SUMS、BUILD-INFO；产物缺失或校验失败时仅允许对同一精确源码提交重跑；发布唯一 canonical GitHub Release APK 并复核下载字节；同步 manifest、索引和测试台账。注明当前 pipeline 只上传 Buildkite Artifacts，尚无 GitHub Release 自动镜像步骤，禁止把环境变量误认为已启用自动发布。未触发构建或上传；未改 Android 源码。


- **2026-12-23｜登记 0.2.9 Buildkite #679 测试进度** — 新增 `fixes/0.2.9_TEST_TRACKING_2026-12-23.md`；记录版本 0.2.9/versionCode 5、来源提交、APK SHA-256、CI Passed，并澄清 APK-Test-Warning Run #27/#28 实际测试的是 0.2.8 Build #639。同步 `release/INDEX.md`、`release/README.md`、`index/FILE-CATALOG.md`；遵守测试版本只留 APK 和测试记录、不制作源码快照。APK 尚未下载归档；模拟器和实机测试均未完成。提交：`aa04872`、`9ccd34e`、`7bb746c`、`52c9327`、`1e8a52e`、`3a00e82`、`464808b`。验证：JSON 可解析；#679 记录已登记；未创建 0.2.9 源码快照。


- **2026-12-23｜修正 0.2.8 实机记录措辞** — 根据用户校正，将 Build #639 的结果准确改为“点击屏幕检测授权并成功授权后，随后退出授权面板”；不再写成“应用数秒内退出”或推断应用闪退。版本状态统一使用“有记录”，Build #644 仍是唯一归档 APK。更新 `release/INDEX.md`、`release/README.md`、实机记录和 `release/manifest.json`；未改 APK/源码，未执行构建或新实机测试。


- **2026-12-23｜澄清 0.2.8 版本级实机测试状态** — 更新 `release/INDEX.md`、`release/README.md`、`fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md`：明确 0.2.8 已由用户实测 Build #639，屏幕检测授权成功后数秒应用退出；Build #644 仍是唯一归档 APK，且没有独立实测记录。区分“版本已有实测”与“当前唯一归档构建已单独验收”，避免再次将 0.2.8 标成未测试。仅更新文档；未改 APK/源码，未执行构建或新实机测试。提交：`47b04c3`、`fa47920`、`a6d529a`。


- **2026-12-23｜修复屏幕采集授权流程并统一 AI 服务目录** — Android 14+ 屏幕采集明确请求默认显示屏，所有入口统一走总开关/授权流程；新增 `AiProviderCatalog.kt`，统一接入页、聊天页、首页和控制中心的服务商元数据与就绪状态，补齐百度千帆状态漏检，并新增目录单测。复核 APK-Test-Warning Run #27（`51269487412`）Artifact 后确认原 Success 为假阳性：点击 Start 后停在单应用选择页，MediaProjection 为 null、ProjectionService 不存在；修正公开测试脚本为严格验证应用归属的活动会话和 ProjectionService。新增 `fixes/MEDIA_PROJECTION_AND_PROVIDER_CATALOG_2026-12-23.md` 并更新实现状态/文件索引。Android 源码与文档提交：`d5ec696`、`8c25a17`、`5769668`、`7db7f35`、`7cd58fd`、`8208cce`、`22070e0`、`ba4fa9c`、`4950ed2`、`f228e2b`、`38d75bf`；公开测试仓库脚本提交：`f46bac3`。Buildkite #658 与公开 API 35 Run #28 当时仍在运行；Run #28 使用旧 Build 639，仅验证新断言会识别旧流程问题。未声称新 APK 已构建或真机已通过。


- **2026-12-23｜修正 Build #639 云端诊断下载链路** — 在公开测试仓库 `ywyh9742/APK-Test-Warning` 将 APK 下载由 Release `browser_download_url` 改为 GitHub Release Asset API（asset ID `924433718`，`Accept: application/octet-stream`）；新增 67,724,908 bytes 文件大小与既有 SHA-256 双重校验，下载失败时保留诊断结果；修正 Artifact 步骤名称。测试脚本提交 `d3f0aa4796542f0f75797d0bf873bf74b9a8abcf`，工作流提交 `43d8c8b5b065452bf48f6085128cd2b1aca1dd3e`。脚本与工作流分两次提交，分别触发 GitHub Actions run #3（`51200821211`）和 run #4（`51200825873`）；两轮均已进入模拟器步骤，当前仍在运行，待结果；未改 Android 源码、未重新构建 APK、未完成实机验证。


- **2026-12-22｜记录 Build #21 UI 显示问题与调整基准** — 用户实机反馈：部分文字与背景同色，导致文字不可见；当前 UI 背景色对界面边框/圆角的强调过强。后续显示方案以 Build #18 的 UI 为基准，保留原有布局与视觉结构，仅轻微调整 UI 背景色，弱化背景对边框及圆角的突出感，并确保文字与背景有足够对比度。此项为待处理记录；未改运行代码、未触发构建或测试。


- **2026-12-22｜按确认结果整理版本分类** — 更新 `release/INDEX.md`、`release/README.md`、`release/manifest.json`、`release/source-code/README.md`；Build #12 归正式版，Build #14/#18/#21 归测试版，其中 #21 等待用户实机验收后再决定是否转正。保留原 APK、源码快照和路径，不改 Android 运行代码、不删文件、不触发构建；注明 #12 当前缺少可核验的 APK/Artifact 归档记录。


- **2026-12-22｜全仓结构与索引审计** — 核对 `main` 完整 Git tree（未截断：316 项，242 文件、74 目录）；补齐历史源码快照与根目录资源的文件目录登记，移除已不存在目录的空索引标题，修复失效发行索引链接和过期目录说明；校正 Build #21 查询 JSON 与 APK 本体的大小/哈希字段归属，并核对发行清单 Git blob SHA。未改 Android 源码、构建配置或分支；未触发构建/测试。

- **2026-12-24｜补齐 Build #14 包内版本的源码侧证据** — 从已归档的 100 文件精确源码快照读取 Gradle 与 Manifest：versionName `0.2.1`、versionCode `3`、Launcher `FaarControlCenterActivity`；与 APK-Test-Warning 原始模拟器启动记录中的组件一致。更新 `release/INDEX.md` 与 `release/manifest.json`。注意这些值来自构建源码，尚未对 APK 二进制独立读取验证。

- **2026-12-24｜继续整理版本台账与历史日志** — 将 `release/INDEX.md` 按 Build 编号重新排序，明确 Build #14 对应源码侧版本 0.2.1；在 `release/manifest.json` 补入 Build #14 辅助仓库 APK 的精确历史位置、Git blob SHA、字节数、源码侧版本身份和模拟器崩溃证据，并明确 Git blob SHA 不等于 APK SHA-256。将根目录 `WORK-LOG.md` 压缩为最近 20 条，较早记录原文迁入 `index/history/work-logs/WORK-LOG-2026.md`。验证：manifest JSON 解析通过；归档与保留条数复核；未改 Android 运行代码、未删除 APK/源码/历史 Release、未触发构建或测试。索引提交：`24be825a638f33ae53b28e60d4a86531a38b0092`；manifest 提交：`b1f25bcf4385c06630a577efa9dfe512a4307fb0`。

- **2026-12-24｜精简发行索引重复内容** — 将三条版本路线（测试 `0.2.x`、正式 `0.x.0`、实际发行 `x.0.0`）集中写入 `release/INDEX.md`，删除重复的 Build 分类/安装包/源码清单段落，保留 #18 CI 细节、#21 UI 待办及各版本专属追溯记录；增加 Build #14 辅助仓库 APK 原始文件直链。将 `release/README.md` 改为简短入口，不再复制 0.2.3–0.2.6 版本表。验证：索引主表按 Build 编号排序；相关专属记录保留；未删除任何 APK、源码或历史 Release，未改 Android 运行代码、未触发构建。索引提交：`2c6c8bb5c7ad5fca78ce0eaa9d207a0b8050937c`、`697517a2ef2e3e4fa42c7c06f31137e8136bff8b`；README 提交：`03bccf0ecc5f34201c0b66b5606844ecbea6b151`。

- **2026-12-24｜完成发行索引入口去重与排序标注** — 将版本台账表头明确标注按 Build 编号排序，方便按构建时间离线查阅。验证：主表排序与三条版本路线说明一致；未改运行代码、未删除任何历史文件或产物、未触发构建。提交：`e96edc715761c339b7f8d41bc1331b73c9f19a35`。
