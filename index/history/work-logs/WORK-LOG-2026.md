# WORK-LOG 历史归档｜2026

> 从根目录 `WORK-LOG.md` 按原文迁入的较早记录。只归档，不改写事实；当前最近 20 条仍保留在根目录工作日志。

- **2026-12-23｜补齐 0.2.7 / 0.2.8 版本归档与实机记录** — 0.2.7 唯一归档 APK 选 Build #627，恢复实机问题反馈并引用精确 Android tree；0.2.8 唯一归档 APK 选最新 Build #644，Build #639 保留为已实测历史记录（授权后数秒退出），#639/#644 Android tree 完全相同，共用一份源码快照。新增归档门禁：每个应用版本仅一个 canonical APK，源码必须指向精确 Git tree，CI 与实机结果分开。0.2.3 Build #138 仅保留历史路径线索，明确标记不完整。未改 Android 运行代码；未执行新构建、自动化测试或实机验证。归档内容提交：`8eb1366c218233e3a2d9e433bb187a286b7f7bc9`；索引/规则更新：`f7c59b3`、`53d7815`、`832c222`、`e9172db`、`02ba477`、`df3a05e`。

- **2026-12-23｜将 Buildkite 归档限定为 APK Artifacts** — main 的 `config/.buildkite/pipeline.yml` 移除 GitHub Release 发布步骤及 token 依赖；APK、SHA256SUMS、BUILD-INFO.txt 改为 Buildkite Artifact 上传并各自最多重试 3 次。同步更新 `development/android/BUILDING.md`。Pipeline 提交 `015b731dcc8b73d437af61d229ce77b55ffc3cdd`，构建文档提交 `4ee734bb0987d0f397d5161ea9e98f66faa21cec`。未触发新构建，上传重试尚未实测。

- **2026-12-23｜为 0.2.9 分支接入自动归档并准备重跑** — 将已修正的 `config/.buildkite/pipeline.yml` 同步到 `test/0.2.9-test-build-001`，分支提交 `0425fdd5b10da03126acb63aee5501be522d6942`；通过 GitHub tree API 核实 `development/android/` 子树 `09b06289811610c50141d47c6fdcfa8cd41bb383` 与原始 #679 来源完全一致，仅 CI 配置变化。更新 0.2.9 台账；Buildkite 重跑尚未触发，等待首次端到端验证发布逻辑。

- **2026-12-23｜接入 Buildkite GitHub Release 自动发布** — 更新 `config/.buildkite/pipeline.yml`：成功完成单测、Lint、APK 组装后，在 EXIT 发布阶段校验 APK SHA-256 与 BUILD-INFO commit，并通过 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` 创建版本/Build 唯一 prerelease，上传 APK、SHA256SUMS、BUILD-INFO.txt；拒绝覆盖已有 asset，发布失败使构建失败。发布脚本在构建 Docker 镜像内执行并显式传入必要环境变量。同步更新 `development/android/BUILDING.md`、`release/TRACEABILITY.md`、`release/INDEX.md`。提交：`e35abef`、`8aca4f8`、`6087a4b`、`b7392d0`、`7335a1a`、`051a8d9`（以各文件对应提交为准）。未触发 Buildkite 实际运行；secret 是否已配置及端到端发布尚待首次运行验证。

- **2026-12-23｜补充 Buildkite APK 归档标准流程** — 更新 `development/android/BUILDING.md`、`release/TRACEABILITY.md`、`release/INDEX.md`：明确 Buildkite Passed 不等于 APK 已归档；冻结版本/提交/tree 身份；同一构建核验 APK、SHA256SUMS、BUILD-INFO；产物缺失或校验失败时仅允许对同一精确源码提交重跑；发布唯一 canonical GitHub Release APK 并复核下载字节；同步 manifest、索引和测试台账。注明当前 pipeline 只上传 Buildkite Artifacts，尚无 GitHub Release 自动镜像步骤，禁止把环境变量误认为已启用自动发布。未触发构建或上传；未改 Android 源码。

- **2026-12-23｜登记 0.2.9 Buildkite #679 测试进度** — 新增 `fixes/0.2.9_TEST_TRACKING_2026-12-23.md`；记录版本 0.2.9/versionCode 5、来源提交、APK SHA-256、CI Passed，并澄清 APK-Test-Warning Run #27/#28 实际测试的是 0.2.8 Build #639。同步 `release/INDEX.md`、`release/README.md`、`index/FILE-CATALOG.md`；遵守测试版本只留 APK 和测试记录、不制作源码快照。APK 尚未下载归档；模拟器和实机测试均未完成。提交：`aa04872`、`9ccd34e`、`7bb746c`、`52c9327`、`1e8a52e`、`3a00e82`、`464808b`。验证：JSON 可解析；#679 记录已登记；未创建 0.2.9 源码快照。

- **2026-12-23｜修正 0.2.8 实机记录措辞** — 根据用户校正，将 Build #639 的结果准确改为“点击屏幕检测授权并成功授权后，随后退出授权面板”；不再写成“应用数秒内退出”或推断应用闪退。版本状态统一使用“有记录”，Build #644 仍是唯一归档 APK。更新 `release/INDEX.md`、`release/README.md`、实机记录和 `release/manifest.json`；未改 APK/源码，未执行构建或新实机测试。

- **2026-12-23｜澄清 0.2.8 版本级实机测试状态** — 更新 `release/INDEX.md`、`release/README.md`、`fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md`：明确 0.2.8 已由用户实测 Build #639，屏幕检测授权成功后数秒应用退出；Build #644 仍是唯一归档 APK，且没有独立实测记录。区分“版本已有实测”与“当前唯一归档构建已单独验收”，避免再次将 0.2.8 标成未测试。仅更新文档；未改 APK/源码，未执行构建或新实机测试。提交：`47b04c3`、`fa47920`、`a6d529a`。

- **2026-12-23｜修复屏幕采集授权流程并统一 AI 服务目录** — Android 14+ 屏幕采集明确请求默认显示屏，所有入口统一走总开关/授权流程；新增 `AiProviderCatalog.kt`，统一接入页、聊天页、首页和控制中心的服务商元数据与就绪状态，补齐百度千帆状态漏检，并新增目录单测。复核 APK-Test-Warning Run #27（`51269487412`）Artifact 后确认原 Success 为假阳性：点击 Start 后停在单应用选择页，MediaProjection 为 null、ProjectionService 不存在；修正公开测试脚本为严格验证应用归属的活动会话和 ProjectionService。新增 `fixes/MEDIA_PROJECTION_AND_PROVIDER_CATALOG_2026-12-23.md` 并更新实现状态/文件索引。Android 源码与文档提交：`d5ec696`、`8c25a17`、`5769668`、`7db7f35`、`7cd58fd`、`8208cce`、`22070e0`、`ba4fa9c`、`4950ed2`、`f228e2b`、`38d75bf`；公开测试仓库脚本提交：`f46bac3`。Buildkite #658 与公开 API 35 Run #28 当时仍在运行；Run #28 使用旧 Build 639，仅验证新断言会识别旧流程问题。未声称新 APK 已构建或真机已通过。

- **2026-12-23｜修正 Build #639 云端诊断下载链路** — 在公开测试仓库 `ywyh9742/APK-Test-Warning` 将 APK 下载由 Release `browser_download_url` 改为 GitHub Release Asset API（asset ID `924433718`，`Accept: application/octet-stream`）；新增 67,724,908 bytes 文件大小与既有 SHA-256 双重校验，下载失败时保留诊断结果；修正 Artifact 步骤名称。测试脚本提交 `d3f0aa4796542f0f75797d0bf873bf74b9a8abcf`，工作流提交 `43d8c8b5b065452bf48f6085128cd2b1aca1dd3e`。脚本与工作流分两次提交，分别触发 GitHub Actions run #3（`51200821211`）和 run #4（`51200825873`）；两轮均已进入模拟器步骤，当前仍在运行，待结果；未改 Android 源码、未重新构建 APK、未完成实机验证。

- **2026-12-22｜补全 Buildkite #18 实验记录** — 更新 `release/INDEX.md`、`release/README.md`、`release/manifest.json`；补录 CI 实际执行的 androguard-mcp-bridge unittest、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug`，以及 Passed、运行时长 3m23s、APK 约 64.5 MB 和 SHA-256。#18 对应提交 `62d92e4` 的说明是“Buildkite #14 APK unable to open”，不能把该提交误写成 APK 源码版本；未找到 #18 APK 的人工安装/打开/实机操作记录。未改源码/运行代码；未触发新构建。

- **2026-12-22｜记录 Build #21 UI 显示问题与调整基准** — 用户实机反馈：部分文字与背景同色，导致文字不可见；当前 UI 背景色对界面边框/圆角的强调过强。后续显示方案以 Build #18 的 UI 为基准，保留原有布局与视觉结构，仅轻微调整 UI 背景色，弱化背景对边框及圆角的突出感，并确保文字与背景有足够对比度。此项为待处理记录；未改运行代码、未触发构建或测试。

- **2026-12-22｜按确认结果整理版本分类** — 更新 `release/INDEX.md`、`release/README.md`、`release/manifest.json`、`release/source-code/README.md`；Build #12 归正式版，Build #14/#18/#21 归测试版，其中 #21 等待用户实机验收后再决定是否转正。保留原 APK、源码快照和路径，不改 Android 运行代码、不删文件、不触发构建；注明 #12 当前缺少可核验的 APK/Artifact 归档记录。

- **2026-12-22｜全仓结构与索引审计** — 核对 `main` 完整 Git tree（未截断：316 项，242 文件、74 目录）；补齐历史源码快照与根目录资源的文件目录登记，移除已不存在目录的空索引标题，修复失效发行索引链接和过期目录说明；校正 Build #21 查询 JSON 与 APK 本体的大小/哈希字段归属，并核对发行清单 Git blob SHA。未改 Android 源码、构建配置或分支；未触发构建/测试。

- **2026-12-21｜清理未构建的 Build 015 测试归档** — 删除 `release/source-code/repair-version/build-015/` 下两份记录；同步清理 `release/INDEX.md`、`release/README.md`、`release/source-code/README.md` 与 `release/manifest.json`。保留 `development/android/` 修复源码、修复分支与 Git 历史；保留 Build #14/#21 归档。验证：待提交后复核完整 Git tree、索引与 JSON。归档清理提交：`5e5b9b8a25fc3da2686bb321307f40b6d655c259`。

- **2026-12-21｜建立统一 AI 入口** — 新增 `AI-START-HERE.md`；更新根 README、index 导航、工作规则和两份文件索引。验证：入口与索引核对、完整 Git tree 未截断；未执行 Android 构建/测试/Lint/实机验证。提交：`677f8a0a913d04df5cf3079e5f9f852aebd4093b`。

- **2026-12-21｜压缩统一手册** — 精简 `AI-START-HERE.md`，保留架构、规则、目录、导航、验证和安全边界；未删除专项资料、未改运行代码。验证：主分支文件及完整 Git tree 核对；未执行 Android 构建/测试/Lint/实机验证。提交：`c067fddd0ad6d785ccb1d03f8e27f5171b4a9a2b`。

- **2026-12-21｜清理冗余占位与配置副本** — 删除 `config/.github/dependabot.yml`、`config/.gitignore`、`trash/.gitkeep`；保留根目录实际生效配置。验证：删除后重新读取完整 Git tree（未截断），共 189 项；未执行 Android 构建/测试/Lint。提交：`b230fcda5e75170f2730fdb4acdbd1f24014c733`。

- **2026-12-21｜清理过期索引与重复文档** — 删除 `index/history/docs/REPOSITORY-INDEX.md`、`index/history/index/navigation/master-index.md`、`index/history/index/overview/project-overview.md`、`index/history/index/standards/development-rules.md`、`index/FILE-RELATION-INDEX.md`；同步移除失效引用，保留当前目录清单与 GitHub 提交历史作为导航/追溯入口。未改运行代码。验证：最新 Git tree 未截断，共 180 项（138 文件、42 目录）；8 个已确认删除路径均不存在；未执行 Android 构建/测试/Lint/实机验证。

- **2026-12-24｜更正版本号路线并校正 Build #14 原始提交** — 按用户最新确认，测试版本规则统一为 `0.0.x`，正式版本 `0.x.0`，实际发行版本 `x.0.0`；历史 APK 包内 `0.2.x` versionName 保留原始事实，不追溯改写。另从 APK-Test-Warning Git 历史确认 Build #14 APK 实际上传提交为 `06fdfacca69b537311e00656f6bc5797ca7c5296`，之后在 `fbda903414eb27a464c5809d1ab73c64f204e057` 被移除；已修正原始文件直链及 manifest，文件二进制尚未镜像进主仓库。

- **2026-12-24｜建立历史 APK 自动恢复通道** — 在独立分支 `recovery/restore-missing-apk-archives-2026-12-24` 增加一次性 Buildkite 恢复步骤：从同一 pipeline 取回 #679、#776、#790、#825 并校验 Buildkite SHA-256；从 APK-Test-Warning 不可变 Git 历史取回 #14 并校验 Git blob SHA/文件大小；仅将 #825 放入未分配目录，其余按历史 Build 归档。该分支的 Buildkite Android 编译步骤被条件跳过；恢复脚本只在恢复分支执行，并使用已有 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` 推送二进制到 main。尚未确认 Buildkite 是否已自动触发/恢复成功；失败时会上传已取回 APK 作为 Buildkite Artifact 备用。没有创建 Release/Tag。

- **2026-12-24｜完成发行索引入口去重与排序标注** — 将版本台账表头明确标注按 Build 编号排序，方便按构建时间离线查阅。验证：主表排序与三条版本路线说明一致；未改运行代码、未删除任何历史文件或产物、未触发构建。提交：`e96edc715761c339b7f8d41bc1331b73c9f19a35`。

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

- **2026-12-24｜补齐历史版本源码快照并准备 APK 全量镜像** — 将 0.2.2–0.2.6、0.2.9、0.2.10 的精确 Android Git tree（共 7 个版本、718 个文件）写入 `release/source-code/test-version/<version>/development/android/`；核对 0.2.1–0.2.10 十个版本的源码快照路径均存在，tree SHA 与对应来源 commit 一致。更新 0.2.9/0.2.10 测试记录，纠正已归档 APK/源码状态；更新 manifest、版本索引与文件目录。扩展 `tools/archive-recovery/run-buildkite-recovery.sh`，准备从历史来源取回 0.2.1–0.2.8 APK，校验后写入本仓库 `insurance/`；恢复步骤超时提高至 60 分钟，新增恢复说明。修正入口文档中的换行格式。**本次尚未实际执行 APK 全量下载/镜像**；0.2.1 APK 仍标记为历史候选、内部版本身份待核验；0.2.2–0.2.8 APK 镜像待 Buildkite 恢复任务成功。源码快照提交 `cab65964287755f12617e1e91c63da1d90d2c0bf`；恢复脚本 `97031bea1aebf9dd81bef0a1e52e289fb9e5421b`；Pipeline `3e68afcecf510a38d383d79d38456a5d6945c232`；manifest `7d0cba5012566c5aef2f711586338d04a07ccad1`；版本索引 `e3a7d71dfbae3081b276da7a92fc29eb1cfe06d6`；恢复说明 `496ba1c94198695925af6823173d6765b1ea92bc`；文件目录 `26a018b4f98ccc7156610f5aadc4d039c29b30cc`；归档规则/导航收尾提交：release README `8047fd3746ec98667ff6fc3baaca4ec36b36d94f`、源码导航 `8aced072e84d646d40012f1f78c92a5c4913f9dc`、溯源规范 `ae771882773497f45cf89369ccfb7795989afb76`、版本索引最终格式 `0e71101a793bb2f65f158c2d0f19bf330a58f958`、Pipeline 标签 `526a0ef8b1b852887c20cb8ed5fdbd9fb8a0d14d`、0.2.10 测试记录 `e927c6c1adaef7e634f651946ce0d5691773d2f3`、工作日志历史归档 `497b4b0698396e3f734f0390162107fc4edc9a80`。

- **2026-12-24｜恢复并归档历史 APK 0.2.9、0.2.10** — Buildkite #1090 Passed（40 秒）；ARM64 恢复步骤成功完成。将 Buildkite #679 的 0.2.9 APK（67,610,240 bytes，SHA-256 `8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`）与 #790 的 0.2.10 APK（67,610,244 bytes，SHA-256 `cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5`）及各自 `.sha256` 校验文件写入 `insurance/`。恢复脚本按预存摘要执行校验；GitHub main 目录已回读确认四个文件存在且大小正确。更新 `release/INDEX.md`、`release/manifest.json`、`index/FILE-CATALOG.md`。未修改 Android 源码；未执行新的模拟器或实机测试；0.2.10 原有 UI 实测问题不变。

- **2026-12-24｜统一版本归档存储位置要求** — 按用户澄清，归档必须实际位于 `ywyh9742/Android-AI-Access` 仓库 Git 文件树中；仅有 GitHub Release 资产、Buildkite/GitHub Actions Artifact、其他仓库文件或外链不算完成。要求每个版本的唯一 APK、SHA-256、对应完整源码快照和测试记录均可从本仓库直接取得；缺项标记“仓库内归档未完成”。同步 `AI-START-HERE.md` 与 `release/INDEX.md`。本次只修订规则，尚未迁移历史二进制；历史版本归档差异仍待按版本逐项补齐，未声称全部完成。提交：规则入口 fff33649d8f3e553cf906af41f13fe6119c7f591；版本索引 536553e72869914904709433ed270e8065ca2576。

- **2026-12-24｜修正私有仓库 Release APK 下载认证** — Buildkite #1130 重跑后仍在 0.2.3 下载阶段收到 HTTP 404。进一步核实仓库 `visibility=private`：之前 Release Asset API 请求未携带 GitHub 凭据，GitHub 对未认证的私有资源返回 404；因此此前仅切换 API 下载地址不足以解决问题。现已在资产下载请求中加入已有 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` Bearer 认证及 GitHub API 版本头，未创建新 Token、未更改权限。修复提交：`c3a30b0925db5645c0e08f53f9c0a4143778eb1f`。尚待下一次 Buildkite 运行验证下载、校验及推送；APK 归档状态未改变。

- **2026-12-24｜修复历史 APK 下载请求缺少 Buildkite 认证头** — Buildkite #1087 诊断结果：Token preflight HTTP 200，身份为 `APK-Archive-Reader` 且包含 `read_artifacts`；Build #679 Artifact 列表 HTTP 200，说明注入 Secret、Token 身份、权限和列表接口均正常。随后下载请求 HTTP 401，根因是恢复脚本取得 `download_url` 后使用 curl 下载时漏传 `Authorization: Bearer`。已在下载请求加入现有只读 Token，并保留 HTTPS 重定向跟随；curl 默认不会向不同主机转发 Authorization 凭据。修改脚本提交：`f84ade7a0af43482f81eb6523d2b28e2ddf34308`。Buildkite 官方文档确认 Artifact 下载接口要求 `read_artifacts`，返回 302 到临时下载地址。尚未重跑；两个 APK 仍未下载、未归档，需下一次恢复任务验证。

- **2026-12-24｜确立内外双轨版本编号并同步仓库规范** — 新增 `release/VERSIONING.md`：内部测试使用 `0.0.x`、内部正式验证使用 `0.x.0`；只有真正对外发行才分配带小写 `v` 前缀的独立版本号（如 `v1.0.0`），并要求记录外部发行号到内部验证版本、源码树、APK 身份及 SHA-256 的映射。同步 `AI-START-HERE.md`、`release/INDEX.md`、`release/TRACEABILITY.md`、release/insurance/source-code 说明、`release/manifest.json`、快速导航与文件目录。历史 `0.2.1–0.2.10` 未改名，未修改 Android 运行代码、Gradle 版本字段、APK 或源码快照；未触发构建/测试。回读确认规则文档、机器清单、导航、文件目录和历史日志归档均已更新；manifest JSON 解析通过，根日志保持最近 20 条。


- **2026-12-24｜轻量整理索引并修正查找路径** — 检查当前 main 递归 Git tree（1536 项，`truncated=false`）、快速导航和工作日志；修正 `index/QUICK-FIND.md` 中两条历史规范链接的相对路径，并按规则将根日志收敛为最近 20 条，较早 3 条原文追加至年度历史日志。未改 Android 运行代码、APK、源码快照或构建流程；未执行构建/测试。

- **2026-12-24｜补齐 0.0.11 权限中心的蓝牙与通知授权入口** — 检查 `FaarHomeActivity`、`BleExplorerActivity`、Manifest 与现有权限测试；确认 BLE 页面已有 Android 原生运行时请求，但统一权限中心此前未显示/提供蓝牙与 Android 13+ 通知权限的直接请求。现增加蓝牙权限状态与请求（Android 12+ SCAN/CONNECT，Android 6–11 定位权限）、通知权限状态与请求、请求结果反馈和页面刷新；保留无障碍、MediaProjection、电池优化等系统专属授权路径，不绕过系统确认。新增权限中心 Robolectric UI 断言及 `fixes/0.0.11_PERMISSION-CENTER-USABILITY.md`，同步实现状态和文件目录。提交：实现 `64d5e6f`、测试 `0e45209`、状态文档 `01fff911`、修复记录 `900f3d5`、文件目录 `PENDING`。Gradle、Lint、APK、Buildkite 与设备授权实测均未执行；当前仅完成源码和记录整理，不能宣称功能已实测可用。

- **2026-12-24｜修复 0.0.11 BuildConfig 未生成导致 Kotlin 编译失败** — Buildkite #1248 验证原生 ARM64 AAPT2 已正常工作，Python 分析桥 9/9 通过，Android 资源处理完成；随后 `FaarHomeActivity.kt:610` 引用 `BuildConfig.VERSION_NAME` 时编译失败。检查 app 模块 Gradle 配置确认未启用 AGP 8 默认关闭的 BuildConfig 生成。仅在 `development/android/app/build.gradle.kts` 增加 `buildFeatures { buildConfig = true }`，同步 `BUILDING.md` 与 #1227 专题记录。未改业务代码、依赖或版本号；未本地运行 Gradle。下一次单次 CI 验证 Kotlin 编译、JVM 单测、Lint、APK 与 Artifact。

- **2026-12-24｜修复 0.0.11 CI 缓存卷变量展开错误** — #1245 在约 1 分钟内完成 binfmt 注册、ARM64 镜像构建与导入；启动容器前因 Buildkite YAML 将单美元变量 `$GRADLE_CACHE_VOLUME` 当作环境插值，渲染成空值，Docker 报 `invalid value for 'source': value is empty`。Python 与 Gradle 均未启动，无 APK。将其改为 Buildkite 转义形式 `$GRADLE_CACHE_VOLUME`，并同步构建说明与专题修复记录。下一轮验证变量展开及完整测试流程；未在本地执行 Docker/QEMU。

- **2026-12-24｜修复 Buildkite #1243 仍残留的远程工作区挂载** — #1243 的 Dockerfile 已成功把 Android 工程和 Python bridge 复制进镜像，镜像内文件检查、Buildx TAR 导出、docker load、image inspect、AMD64 容器启动均成功；但实际 pipeline 仍给 docker run 传入 `--volume "$PWD:/work"`。远程 Docker daemon 在自身主机解析 agent 本地路径，该挂载覆盖镜像内已有的 `/work`，导致 Python 测试目录再次不可见。移除该挂载，直接使用镜像内 `/work`；同步更新构建说明和 #1227 专题记录。#1243 未启动 Python/Gradle/Lint/APK，Artifacts 0；本次修复提交后只触发一次 CI 验证。

- **2026-12-24｜修复 Buildkite #1227 ARM64 容器运行 AAPT2 失败** — Python 分析桥 9 项通过；Gradle 在 Android 资源处理阶段启动 x86_64 AAPT2 时因 ARM64 环境不兼容失败，Lint/APK/Artifact 未完成。保持 `linux-arm64-small` hosted agent，Pipeline 先安装 AMD64 QEMU/binfmt，再以 `linux/amd64` 构建并运行 Android CI 容器，避免申请独立 AMD64 hosted agent；更新 `development/android/BUILDING.md`，新增 `fixes/0.0.11_BUILDKITE-1227-AAPT2-ARM64-FIX.md`，同步修复索引与目录。提交：Pipeline `ec34ac7`、构建文档 `2643b4d`、修复记录 `e0b4f67`、修复索引 `ddb045d`、文件目录 `1d3c81b`。已回读配置和文档；未执行本地 Docker/QEMU 验证，方案尚未经 CI 证实，需新 Buildkite run 验证 binfmt、Gradle 单测、Lint、APK 及 Artifact。

- **2026-12-24｜0.0.11 收敛为唯一新版主界面** — 按用户要求不保留两套主 UI：确认 0.0.11 的 Launcher 已指向 `FaarHomeActivity`，但旧 `FaarControlCenterActivity` 仍残留在源码与 Manifest，且实时会话页的“设置”还会跳回旧控制中心。现将该入口改为新版首页设置、从 Manifest 注销并删除旧控制中心 Activity；保留 `MainActivity` 作为独立实时屏幕会话/MediaProjection 页面，不把它误删为重复首页。新增 Robolectric 断言，要求应用唯一 Launcher 解析到 `FaarHomeActivity`。同步新增 `fixes/0.0.11_UI_CONSOLIDATION.md`、更新实现状态与文件目录。源码提交：MainActivity `9a8062f`、Manifest `31bd2f4`、旧 Activity 删除 `43e66df`、Launcher 测试 `b447c12`。尚未执行 Buildkite、模拟器渲染或实机验收；旧 #1193 的具体失败日志仍未取得。

- **2026-12-24｜诊断历史 APK 恢复任务的 Buildkite 401** — 根据 #1083 的首个 Artifact 列表请求返回 HTTP 401，调整 `tools/archive-recovery/run-buildkite-recovery.sh`：下载前先调用无需额外 scope 的 `GET /v2/access-token`，仅输出 Token 描述、scope 与过期信息并验证 `read_artifacts`；随后对 Artifact 列表请求输出 HTTP 状态及错误响应正文，绝不输出凭据或 Authorization header。核对 Buildkite 官方 REST 文档，Artifact 列表路径、Build number 用法及 `read_artifacts` 要求与当前请求一致。脚本提交：`d202d6862fe1b23c1975efc199ea426167c041a5`；诊断输出修正提交：`4d6f2e6ae787f58613c09ae6b6b1cc4702777b01`。尚未重跑；尚未下载或归档 0.2.9/0.2.10 APK，根因待诊断运行结果确认。

- **2026-12-24｜修正历史 APK 恢复任务的队列隔离** — 根据 Buildkite #1079 页面，失败发生在 `Load Android CI`（0 秒，分配到 `linux-small`/AMD64），恢复步骤尚未启动；该页面不能证明恢复环境变量已传入。将 pipeline 上传/默认队列改为 `linux-arm64-small`，普通 Android validation 显式保留 `linux-small`，并在 `RECOVER_HISTORICAL_APKS=1` 时跳过普通 AMD64 构建，避免恢复任务误触发耗尽额度的队列。先阅读 `AI-START-HERE.md`、工作指南及 `development/android/BUILDING.md`。Pipeline 修复提交：`1033853a668cc4b102cfaae873ca2a9ca403bc0d`。尚未触发或验证新的 Build；0.2.9/0.2.10 APK 尚未恢复归档。

- **2026-12-24｜建立 ARM64 历史 APK 恢复任务** — 确认 Default cluster 存在 `linux-arm64-small` Hosted Linux ARM64 队列；在 `config/.buildkite/pipeline.yml` 增加仅当 `main` 分支且显式设置 `RECOVER_HISTORICAL_APKS=1` 时运行的恢复步骤，限定 ARM64 队列，并仅向该步骤注入现有 `ARTIFACTS_READ_TOKEN` 与 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`。新增 `tools/archive-recovery/run-buildkite-recovery.sh`：只下载 #679/0.2.9 与 #790/0.2.10，校验既有 SHA-256，先上传 Buildkite 备份 Artifact，再尝试将 APK/校验文件推入仓库。提交：pipeline `95dc885f88c7fe8a61988d00ef8da48d1c8b2b96`；脚本 `32d5bd3e2b520dda893d78d45b794e8ba9d4fc54`。**尚未运行**；GitHub 写入 Secret 的访问策略/权限仍需由实际任务验证；尚未更新版本索引/manifest，只有在 APK 成功进入仓库后再同步归档台账。

- **2026-12-24｜建立 0.2.9/0.2.10 GitHub Actions 历史 APK 恢复入口** — 新增 `.github/workflows/archive-recovery.yml` 与 `tools/archive-recovery/recover-0.2.9-0.2.10.sh`，只处理 Buildkite #679（0.2.9）和 #790（0.2.10），下载后分别校验已记录 SHA-256，再将 APK 与校验文件提交至 `insurance/`；不重新编译、不涉及其他历史版本。工作流与脚本提交：`cc5855de7ba5888f3a08b3a24385add0588c4cad`、`c8e0fc65047dd374e422fd2c25db9c47c5e2b804`。尚未触发运行；需要仓库 Actions secret `BUILDKITE_API_TOKEN`（Buildkite `read_artifacts` 权限），运行成功前不标记 APK 已归档。

- **2026-12-24｜按用户决定移除 0.2.11 与 0.2.12 版本归档** — 从 `release/INDEX.md`、`release/manifest.json`、`release/source-code/README.md`、`index/FILE-CATALOG.md` 移除版本行、候选线索与记录导航；删除 `fixes/0.2.11_TEST_RECORD.md`、`fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`。更新 manifest 版本统计为 10 个已归档版本。远端源码分支和 Buildkite 历史运行未删除。未能通过当前工具下载 Buildkite APK 二进制；0.2.9/0.2.10 尚未镜像。

- **2026-12-24｜补齐 0.2.12 候选构建证据并同步索引** — 从历史对话重新取回 Buildkite #825 的准确来源信息：CI Passed（分析桥测试、Android JVM 单测、Lint、Debug APK 组装）；Artifact `app-debug.apk`，约 64.5 MB，页面登记 SHA-256 `4ff3083b3b03bd3292e837975ec6587e7e6ec60c85ee51992d81df349c70a6ab`，摘要尚未独立复算。将 Build #825 页面、CI 检查、APK 文件名/大小/摘要及模拟器/用户实测未知状态补入 `fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`、`release/manifest.json` 和 `release/INDEX.md`。仍因页面 commit 与候选源码 HEAD 冲突，未认定 APK 属于 0.2.12 或 0.2.11。记录提交 `f94b26d14e656357553337dbf1f8023d33ade9c9`；manifest `93d5a8c63bc71852b02a4ebd82b401e3ca656653`；索引 `0c8621d180aded6df652ee40cd69b0a509863525`。未下载 APK 原始字节，未执行实机测试。

- **2026-12-24｜恢复完整逐文件目录并补齐版本记录入口** — 回读发现 `index/FILE-CATALOG.md` 在前序更新中被截断为局部条目；从 Git 历史提交 `972b8f895fce2b1a90d2cf35a3bc1410ceee9460` 恢复完整 32 KB 文件目录，并补入 0.2.10、0.2.11、0.2.12 实测/候选记录入口。恢复后文件约 33 KB，原有逐文件导航与目录说明保留。未改 APK、Android 运行代码或源码。提交 `385cbbd84dce1c03317e8e20c4cf5967f3e3f237`。

- **2026-12-24｜补齐版本级实测记录与来源索引** — 新增 `fixes/0.2.10_TEST_RECORD.md`，归纳用户安装 0.2.10 后仍进入旧界面、协议同意后跳旧 `FaarControlCenterActivity` 的实测反馈，并区分 #790 CI、源码身份和未镜像 APK；新增 `fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`，保留源码分支与 #825 页面 commit 冲突、APK 内版本和独立用户实测尚未确认的事实。更新 `release/INDEX.md`、`release/manifest.json`、`release/source-code/README.md`、`index/FILE-CATALOG.md`，将 0.2.10/0.2.11 实测专页和 0.2.12 候选核查链接接入版本导航。0.2.9、0.2.10、0.2.11 APK 原始字节仍无法从当前可用工具直接取回，未伪称已镜像；对应远端 Artifact/来源链接与 SHA 记录保留。未改 Android 运行代码、未改 APK、未执行构建/模拟器/实机测试。提交：0.2.10 记录 `22ffa69f77010435cfbcd43adec5625bcdcd1292`；0.2.12 记录 `6dbae509ae74f84bd8def2675f331b9c753cd075`；索引 `fbeb5dde3e276d93e480f4f9ebcfc3d87cbc1bbb`；manifest `0709a0051a90d20a29a76dc5073c4934afdb32ef`；源码导航 `67476a6636d8b4d500ae53d86fc16e146164e320`；文件目录 `792e4d1997b4f2ca9b054ff405d168a5cc53b544`。

- **2026-12-24｜补建 0.2.11 用户实测专页并关联版本索引** — 新增 `fixes/0.2.11_TEST_RECORD.md`，按用户反馈原意记录 Build #819 的部分首页跳转修复及旧协议、旧页面、旧版本信息和旧控制中心残留；区分源码侧版本身份、CI、模拟器、实机和 APK 归档状态。更新 `release/INDEX.md` 与 `index/FILE-CATALOG.md` 建立入口。提交：记录 `8b7801168d3742b7d7b85e91fb9bfec9ef2fdd3b`；索引 `89b4244d3d9b2e6444903a7dc012314aa1e78635`；目录 `2d641764bcf979ada67428e365bcd2f10c613944`。未修改 APK 或 Android 运行代码，未执行构建/模拟器测试。

- **2026-12-24｜统一用户实测反馈口径并纠正版本归档** — 按用户确认，明确用户实际使用后反馈的内容就是该版本实测结果；用户明确给出的判断按原意记录，不另设推断验收层，不将观察到的问题擅自扩大为整包不通过。修正 0.2.7、0.2.10、0.2.11 的错误验收措辞；将 0.2.12 从有效版本总表移至未确认历史线索，保留其分支与 #825 身份冲突证据。同步更新 `AI-START-HERE.md`、`release/INDEX.md`、`release/README.md`、`release/manifest.json` 和 APK 错发事故记录。manifest JSON 解析与版本分组复核通过；未改 Android 运行代码、APK 或源码，未执行构建/模拟器/实机测试。

- **2026-12-25｜修复 #1284 渐变层仍导致中心透明** — #1284 再次执行 122 项 JVM 测试，唯一失败仍是 glass 浅色卡片中心 alpha=0；上一轮 LayerDrawable 底层方案没有在 Robolectric 的该绘制路径中提供可见填充。改为继承原生 GradientDrawable：先由原生 Drawable 绘制不透明圆角底色与边框，再将装饰性 LinearGradient 绘制到内缩的同圆角裁剪路径中；即使渐变 shader 不可用，底色也不会依赖渐变层。保持原测试断言不变。仅提交源码与追踪文档，等待下一次单独 ARM64 CI 验证。

- **2026-12-25｜修复 #1283 渐变卡片中心像素透明** — #1283 已通过 Kotlin 编译并执行 122 项 JVM 测试，其中 121 项通过、1 项失败：glass 浅色模式中心 alpha 为 0，圆角透明断言未失败。原因是仅依赖颜色数组 GradientDrawable 的渐变层在 Robolectric 栅格路径未产生不透明中心。为渐变卡片增加同圆角的纯色 GradientDrawable 底层，保留上层渐变与描边；原测试断言不变。复核 Lint：同步 commit 用于需要确认持久化成功的加密凭据/历史写入；BridgeServer 单例只持有 applicationContext；BouncyCastle 信任管理器告警来自依赖缓存。其他本地化、SDK 分支和控件告警列为后续质量清理，不作为已确认运行缺陷。源码及记录待单次 ARM64 CI 验证。

# Work Log

- **2026-12-25｜修复 #1282 Kotlin 编译缺少 return，并纠正 CI 缺失报告的解释** — #1282 的 Python bridge 通过，但 Kotlin 在 `FaarAppearance.kt:323` 报 `Missing return statement`，导致 JUnit 与 Lint 阶段未产生报告。为 block-bodied Drawable 工厂函数补上 `return surfaceDrawable`；同步调整 CI 汇总脚本，将缺失的 JUnit/Lint 报告明确标记为阶段未运行/结果不可用，而不是“没有问题”。未修改测试断言或应用行为；待下一次单次 ARM64 CI 验证。

- **2026-12-25｜修复 #1276 渐变卡片中心被裁剪为透明** — 汇总诊断显示 122 项 JVM 测试仅 1 项失败：圆角渐变 Drawable 的中心像素 alpha 预期 255、实际 0；Python bridge 通过，Gradle 已继续执行后续任务。定位到 `RoundedClipDrawable` 的离屏 `saveLayer + DST_IN` 蒙版在 Robolectric 栅格路径中将整个图层清空。移除额外蒙版包装，直接返回具有原生 `cornerRadius` 的 `GradientDrawable`，由系统同时裁剪渐变填充和描边；保留圆角透明与中心不透明断言，只增强中心断言的失败定位信息。源码和测试已提交，尚未运行 Gradle/Lint/APK/Buildkite 验证；下一步只触发一次 ARM64 CI。

# Work Log

- **2026-12-25｜汇总 Android CI 全部错误到单一诊断文件** — 根据 #1275 的诊断过程，为 ARM64 验证脚本增加 Python/Gradle 完整日志捕获，并生成 `CI-DIAGNOSTICS.txt`：遍历所有 JUnit XML 汇总失败/错误用例及堆栈，提取 Android Lint XML 问题、Python 失败标记、Gradle 依赖/编译/任务诊断；Buildkite 在容器清理前复制并单独上传该文件，原始 XML/HTML 报告与 APK 归档保持不变。仅修改 CI 脚本和文档，不改应用源码、UI、测试断言或测试选择。静态检查完成，尚未运行 CI；推送后由活跃测试分支自动触发一次 ARM64 构建。

- **2026-12-25｜修复 Buildkite #1274 Maven Central 限流并缓解 Gradle Metaspace 压力** — #1274 成功编译 Android instrumentation APK 并组装 Debug APK；JVM 单测及 Lint 模型任务因 Maven Central 对 Robolectric `nativeruntime-dist-compat:1.0.20` 返回 HTTP 429 而无法解析依赖，并非测试断言失败。将 Google 托管的 Maven Central 镜像置于中央仓库之前，同时保留 Maven Central 回退；Gradle Metaspace 从 384 MiB 调整为 512 MiB，保留 1 GiB heap、单 worker 和进程内 Kotlin 编译。同步构建指南、实现状态、修复索引和文件目录。未触发下一轮 CI；需在当前提交完成后进行一次集中验证。#1274：Buildkite 失败，AndroidTest 编译与 Debug APK 组装通过，JVM/Lint 依赖解析受 429 阻断。

- **2026-12-25｜启用 0.0.11 活跃测试分支自动执行完整 Android CI** — 用户无法打开 Buildkite New Build 页面，取消手动设置 `RUN_ANDROID_CI=1` 的流程。将完整 Android CI 限定为 `test/0.0.11-test-build-001` 分支每次 push 自动执行；其他分支及历史 APK 恢复任务不触发 Android Agent。后续按单次构建结果逐项修复，不并发推送。该提交推送后应自动触发一次完整 ARM64 CI；构建结果尚待核验。

- **2026-12-25｜修复 Buildkite #1266 嵌套 Shell 变量被提前展开** — #1266 的 Android 容器已启动，Kotlin 主源码编译完成并进入单测 Kotlin 编译；任务随后以 status 2 退出。Buildkite 输出中的嵌套脚本已变成 `if [ "" -ne 0 ]; then exit ""; fi`，表明 `python_status`/`gradle_status` 在内层 Bash 执行前被命令插值清空，导致空字符串数值比较返回 2；这不是已确认的 Android 单测失败。将 Python 与 Gradle 验证逻辑移入 `config/.buildkite/run-android-validation.sh`，由 Dockerfile 复制进 ARM64 镜像并直接调用，避免 YAML 命令二次插值；保留 Python、JVM 单测、Lint、APK 组装及两组状态独立收集。新增专项修复记录并更新索引。仅完成静态修改，尚未触发新 CI；#1266 仍为失败，下一轮需从新提交执行一次完整 ARM64 CI。

- **2026-12-25｜根据 Buildkite #1256 修复圆角像素与 ARM64 构建内存** — #1256 使用旧提交 32306a902f067417b011fa250a1b39c9ebe2aab0 执行 122 项 JVM 测试，失败为圆角角点仍有非透明像素、以及当时包装器尚未继承 LayerDrawable；后者已由后续提交 fac1c658b7044fa5e02e1e9d0fdd2547ea63011f 修正。进一步将圆角处理改为隔离图层 + 抗锯齿 DST_IN 圆角 Alpha 蒙版，明确清除轮廓外像素；针对 4 GB ARM64 Agent 的 Gradle daemon 消失，将 Gradle heap 降至 1 GiB、Metaspace 降至 384 MiB，并将 Kotlin 编译改为进程内执行以避免独立 Kotlin daemon。更新专项修复记录和实现状态。尚未执行新 Gradle、Lint、APK、Buildkite、模拟器或实机验证；需下一次单独 ARM64 完整 CI。提交待回读。

- **2026-12-25｜修正圆角裁剪包装器的 Drawable 类型兼容性** — 回查 0.0.11 渐变卡片修复后的现有测试契约，发现 `everyPresetUsesNativeDrawableSurfacesInBothColorModes` 明确要求每个预设返回 `GradientDrawable` 或 `LayerDrawable`；此前新增的包装器直接继承 `Drawable`，会破坏该契约。将包装器改为继承 `LayerDrawable`，继续对完整内容执行圆角路径裁剪，同时保留原生 Drawable 类型。同步更新专项修复记录。未执行 Gradle、Lint、APK、Buildkite、模拟器或实机验证；需要下一次单独的 ARM64 完整 CI 验证。提交待回读。

- **2026-12-24｜修复 0.0.11 的三项 Buildkite #1251 单测失败** — #1251 在 ARM64 上成功初始化 Robolectric 并执行 122 项 JVM 测试，3 项失败；Lint 与 Debug APK 组装完成，上传 58 项 Artifact。修正 CONTROL 审批超短超时测试的调度假设（1,000 ms step / 2,000 ms task budget，模拟副作用延长至 2,000 ms）；移除渐变卡片的冗余底色 Drawable 层，将 clay 的基础填充色纳入同一圆角渐变；为协作路由 UI 测试补齐协议接受状态，避免被法律协议页提前拦截。保留原断言，不删除或放宽测试。已同步专项修复记录、实现状态与年度日志归档。静态修改待回读；未执行新 CI、模拟器或实机验证。提交：`5aef246a40f66de8be93bd00b2c0fdd943e948ec`。

- **2026-12-24｜一次性修复 0.0.11 ARM64 测试运行库与 CI 产物回传** — #1249 的 41 项失败共同指向 Robolectric Native Runtime；确认 app target SDK 为 API 35，而 4.14.1 不支持 Linux ARM64 原生运行库，升级至支持 API 35–37 ARM64 的 4.18.1。重构 Buildkite 容器生命周期，先停止容器并将 APK、Gradle HTML 报告和 JUnit XML 复制回 Agent，再清理；Python 与 Gradle 独立执行，Gradle 使用 `--continue` 保留 lint/APK 结果。增加 `RUN_ANDROID_CI=1` 手动门禁，避免普通提交消耗 CI 额度。同步构建说明、专题修复记录与年度日志归档。未手动触发 Android CI；提交 webhook 自动创建 Buildkite #1250，Android 验证步骤受 `RUN_ANDROID_CI` 门禁控制。Robolectric 运行、远程 `docker cp`、报告上传及 APK Artifact 仍待一次受控端到端验证。 主修复提交：`a936fd02e10557e55703e09e540e644ab1141758`。提交推送后 GitHub webhook 自动创建 Buildkite #1250；由于未设置 `RUN_ANDROID_CI=1`，Android 验证步骤按门禁条件跳过，本次没有执行 Android CI 测试。

- **2026-12-24｜修复 #1247 Dockerfile 的 printf 换行转义** — #1247 已成功下载并校验 ARM64 AAPT2 压缩包、提取二进制且通过 `aapt2 version`，但 Dockerfile 最后一层将 printf 的换行写成双重反斜杠，输出了字面量 `\\n`，导致 gradle.properties 追加内容后的精确 grep 失败。改为 Dockerfile 源码中的单层 `\n` 转义，保留 grep 断言；同步更新 Pipeline 注释、专题修复记录和工作日志。#1247 未启动容器或测试、未生成 APK。修复后待一次 CI 验证。

- **2026-12-24｜改用原生 ARM64 AAPT2 修复 #1246** — #1246 的 ARM64 容器、Gradle 缓存卷和 Gradle 启动均成功，但 AGP 下载的 x86_64 AAPT2 在 QEMU 下异常退出，未生成 APK。移除 binfmt/QEMU 依赖；Dockerfile 固定安装 AOSP Android 16.0.0_r1 / android-sdk-tools 36.0.0 ARM64 AAPT2，校验 SHA-256 并执行版本启动检查；仅在 CI 镜像内设置 `android.aapt2FromMavenOverride`，不改变开发者本机 Gradle 配置。同步更新 Pipeline、BUILDING、专题修复记录和修复索引。静态内容已回读；尚未执行新 CI，AGP 兼容、完整测试和 APK 仍待单次构建验证。技术修复提交：`2bf60db835c4905e85e2cfa2879efb861e92c7f2`。

- **2026-12-24｜优化 0.0.11 CI 的 ARM64 执行路径** — #1244 Python bridge 9/9 通过并进入 Gradle Android 资源任务，但整套 AMD64 容器在 ARM64 2-vCPU agent 上通过 QEMU 模拟，JVM/Gradle/Python 均承担模拟开销，运行时间过长后取消；未能据此判断 Android 源码测试失败。将下一轮 CI 容器改为原生 ARM64，仅注册 AMD64 binfmt 供 x86_64 AAPT2 使用；为 Docker daemon 配置 Gradle named volume 复用 wrapper/依赖缓存；保留 Python、Android JVM 单测、Lint、APK 组装、SHA-256 与 Artifact 检查，并将单步超时由 45 分钟收紧至 30 分钟。同步更新 `config/.buildkite/pipeline.yml`、`development/android/BUILDING.md`、`fixes/0.0.11_BUILDKITE-1227-AAPT2-ARM64-FIX.md` 和 `fixes/README.md`。本次仅完成静态配置/文档修改，未在当前环境执行 Docker/QEMU；AAPT2 在 ARM64 容器中的实际启动与完整构建仍待一次 CI 验证。

- **2026-12-24｜修复 Buildkite #1242 远程 Docker 工作区未挂载** — #1242 的 QEMU/binfmt、Buildx Docker TAR 导出/导入、镜像检查和 AMD64 容器启动全部成功；Python 测试命令因容器内缺少 `/work/tools/android-analysis/androguard-mcp-bridge` 退出。根因是 Buildkite agent 的工作区路径被当作 bind-mount source，但 Docker daemon 位于远端；bind mount 在 daemon 主机解析，无法看到 agent 本地 checkout。Python/Gradle/Lint/APK 均未执行，0 artifacts，不能归类为代码测试失败。修复方案：Dockerfile 只将 `development/android/` 与 `tools/android-analysis/androguard-mcp-bridge/` 从 Buildx 构建上下文复制进镜像，并在镜像构建时检查 Gradle wrapper 与 Python 测试文件；移除 `docker run` 的 agent 本地 bind mount。同步更新 Dockerfile、Pipeline、BUILDING、专题修复记录与修复索引。未触发下一次 CI；修复待单次 CI 验证。

- **2026-12-24｜修复 Buildkite #1241 Python unittest 发现路径错误** — #1241 已成功完成 QEMU/binfmt、AMD64 Docker TAR 导出/导入、镜像检查及 `docker run --platform linux/amd64`；容器实际启动后，Python `unittest discover -s tools/android-analysis/androguard-mcp-bridge` 因目录名含连字符且不是可导入包而报 `Start directory is not importable`。测试文件实际为 `test_server.py`，并以同目录 `import server`，因此改为进入该目录执行 `python3 -m unittest -v test_server`。同步修正 Buildkite pipeline 与本地验证脚本，并更新构建说明、专题修复记录、修复索引、文件目录和工作日志。#1241 未启动 Gradle/Lint/APK，0 artifacts；本修复待下一次单次 CI 验证。

- **2026-12-24｜修复 Buildkite #1240 ARM64 主机未显式选择 AMD64 容器平台** — #1240 日志确认 Buildx Docker TAR 导出成功，`docker load` 已加载带正确 tag 的镜像，`docker image inspect` 也成功；失败发生在 `docker run`，ARM64 daemon 未收到平台参数，转而尝试查找 ARM64 镜像并访问 Docker Hub，最终 exit 125。QEMU/binfmt 已成功安装，因此修复是在实际 Android 容器启动命令增加 `--platform linux/amd64`，让 ARM64 主机通过 QEMU 执行 AMD64 容器。同步更新 `development/android/BUILDING.md`、#1227 专题记录、修复索引和文件目录。#1240 未启动 Python/Gradle/Lint/APK，0 artifacts；本修复尚未 CI 验证。按单次提交更新全部文件，之后只触发一次 CI。

- **2026-12-24｜修复 Buildkite #1239 远程镜像未导入 Agent 的问题** — #1239 日志确认 `docker build` 实际仍使用远程 Buildx builder，镜像仅留在远端缓存，后续 `docker run` 因本地无镜像退出 125；Python、Gradle、Lint、APK 均未启动。将 pipeline 改为显式使用 Buildx Docker archive exporter 输出单平台 TAR，Agent 执行 `docker load` 并通过 `docker image inspect` 后才运行容器；EXIT 清理临时 TAR。同步更新 BUILDING、#1227 专题记录、修复索引和文件目录。提交后仅触发一次 CI；结果待该次构建验证。

- **2026-12-24｜修复 Buildkite #1228 的远端 Buildx 镜像加载失败** — 日志确认 QEMU/binfmt AMD64 安装成功，AMD64 镜像构建完整结束；但 Buildx 使用 hosted remote builder 的 OCI 导出路径，`--load` 后镜像标签未出现在 Agent Docker daemon，导致 `docker run` 报 image not found（exit 125），Android job process 未启动，0 artifacts。将 pipeline 改为在 Agent Docker daemon 上直接执行 `docker build --platform linux/amd64`，再 `docker run`；同步更新 BUILDING、#1227/#1228 专题记录、修复索引和文件目录。尚未执行新 CI；Gradle、Lint、APK 与 Artifact 仍未验证。

- **2026-12-24｜修复 Buildkite #1220 的命令续行与架构不匹配** — 根据用户提供的完整日志确认失败发生在 Docker 构建启动前：YAML literal block 中 Docker 命令使用双反斜杠，导致 Docker 将 `\\` 当成错误构建上下文（`path "\\" not found`）；同时 ARM64 队列仍请求 `linux/amd64`，页面显示 AMD64 vCPU 配额耗尽。已将 `docker buildx build`/`docker run` 的续行修正为单反斜杠，将镜像平台改为 `linux/arm64`，并修正 APK 元数据换行转义。修复记录：`fixes/0.0.11_BUILDKITE-1220-PIPELINE-FIX.md`。提交：`9aed686`、`4640330`。回读确认续行符数量正确；未在本地执行 YAML/shell 验证，未重跑 Buildkite，Gradle/测试/Lint/APK/Artifact 仍待新 CI 验证。

> 最近 20 条任务记录；更早记录按年份原文归档至 `index/history/work-logs/`。

- **2026-12-24｜审计并修正 0.0.11 页面跳转与旧面板残留** — 核对 Manifest 中全部 Activity、首页路由、屏幕授权、BLE、AI 聊天、协作页及系统设置返回路径。修复协作页在首页 onResume 时重复自动启动的问题；实时屏幕会话页增加返回新版首页入口，并移除重复的旧 AI 接入/设置首页卡片，保留专用模型配置路径。新增 `fixes/0.0.11_NAVIGATION-CONSISTENCY.md` 与 Robolectric UI 测试 `MainActivityNavigationUiTest.kt`，更新系统地图、实现状态和文件目录。提交：Home `4b55898`、MainActivity `589b74e`/`c452fb8`、测试 `c3f80fd`/`c9e66d6`、审计记录 `c72ed1c`、状态 `3b4775c`、系统地图 `caaf817`、目录 `fc7f559`。未执行 Gradle、Lint、APK、Buildkite、模拟器或实机屏幕授权验证。

- **2026-12-24｜恢复构建备份并建立分类速查导航** — 纠正此前误删普通构建产物上传步骤的问题：保留现有 ARM64 队列和历史 APK 恢复步骤，恢复 Debug APK、SHA-256、BUILD-INFO 与测试报告的 Buildkite Artifact 上传。新增 `index/QUICK-FIND.md` 按任务分类导航，并新增 `fixes/README.md`、`insurance/README.md`、`config/README.md`；同步 `index/README.md` 与 `index/FILE-CATALOG.md` 的入口。未移动或删除现有源码、APK、历史记录；未执行 CI/Android 构建，需后续运行验证 Pipeline。提交：Pipeline `c3e049f4a5f69727395515e80777f55d87901606`；分类导航 `9b6ce79e70ea384a1de9572be47b1bfb65990685`、`71d05fc0bf20ba85745ccff125c18d5b06cbfe55`、`1f51819fd91b2903bf1abedd6877fe87c752a1ac`、`082f583f298e2266c45f7eb77b7591604cba087e`。\n\n- **2026-12-24｜完成 0.2.1–0.2.8 历史 APK 镜像并核验全量仓库归档** — Buildkite #1133 Passed（1m21s），恢复脚本逐包校验 0.2.1–0.2.8 SHA-256 全部通过，并将 8 个 APK、对应 sidecar 及 0.2.1 Git blob SHA 辅助记录提交至 insurance/；远端推送成功，main 从 0332676e 更新至 57f4b208。随后读取 main 递归 Git tree（未截断），确认 0.2.1–0.2.10 共 10 个 APK 与 10 个 SHA-256 sidecar 均真实存在于仓库；十个版本源码快照均已存在。同步修正 manifest、版本索引、逐文件目录和本日志：0.2.1 标记候选包/二进制身份待核验；0.2.2–0.2.8 标记 APK+源码已入库；0.2.9–0.2.10 原归档状态保持。未把 GitHub 大文件警告（约 64.5 MB，超过推荐 50 MB）误判为推送失败；GitHub 已确认 push 成功。未修改 Android 运行代码，未触发新构建或设备测试。

- **2026-12-24｜精简发行索引重复内容** — 将三条版本路线（测试 `0.2.x`、正式 `0.x.0`、实际发行 `x.0.0`）集中写入 `release/INDEX.md`，删除重复的 Build 分类/安装包/源码清单段落，保留 #18 CI 细节、#21 UI 待办及各版本专属追溯记录；增加 Build #14 辅助仓库 APK 原始文件直链。将 `release/README.md` 改为简短入口，不再复制 0.2.3–0.2.6 版本表。验证：索引主表按 Build 编号排序；相关专属记录保留；未删除任何 APK、源码或历史 Release，未改 Android 运行代码、未触发构建。索引提交：`2c6c8bb5c7ad5fca78ce0eaa9d207a0b8050937c`、`697517a2ef2e3e4fa42c7c06f31137e8136bff8b`；README 提交：`03bccf0ecc5f34201c0b66b5606844ecbea6b151`。

- **2026-12-24｜修正历史 APK 镜像下载的 404** — Buildkite #1124 在 ARM64 恢复步骤中成功校验 0.2.1 候选与 0.2.2 APK，随后下载 0.2.3 时收到 HTTP 404；任务在首个 Release APK 下载处停止，未提交任何新 APK，仓库归档状态未改变。通过 GitHub Release API 核对 0.2.3–0.2.8 的实际资产 ID、文件名、大小与 SHA-256，确认资产元数据仍存在；将恢复脚本改为使用稳定的 Release Asset API（`Accept: application/octet-stream`）下载，并保留逐包 SHA-256 校验。脚本提交：`b6d09b69184441fb4086c35e4f04fa11e18811fe`。尚未重跑，下载重定向及后续推送仍待 Buildkite 验证；未修改 APK、源码快照或实测结论。
