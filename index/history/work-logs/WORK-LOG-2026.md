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

- **2026-12-24｜修正历史 APK 恢复任务的队列隔离** — 根据 Buildkite #1079 页面，失败发生在 `Load Android CI`（0 秒，分配到 `linux-small`/AMD64），恢复步骤尚未启动；该页面不能证明恢复环境变量已传入。将 pipeline 上传/默认队列改为 `linux-arm64-small`，普通 Android validation 显式保留 `linux-small`，并在 `RECOVER_HISTORICAL_APKS=1` 时跳过普通 AMD64 构建，避免恢复任务误触发耗尽额度的队列。先阅读 `AI-START-HERE.md`、工作指南及 `development/android/BUILDING.md`。Pipeline 修复提交：`1033853a668cc4b102cfaae873ca2a9ca403bc0d`。尚未触发或验证新的 Build；0.2.9/0.2.10 APK 尚未恢复归档。

- **2026-12-24｜诊断历史 APK 恢复任务的 Buildkite 401** — 根据 #1083 的首个 Artifact 列表请求返回 HTTP 401，调整 `tools/archive-recovery/run-buildkite-recovery.sh`：下载前先调用无需额外 scope 的 `GET /v2/access-token`，仅输出 Token 描述、scope 与过期信息并验证 `read_artifacts`；随后对 Artifact 列表请求输出 HTTP 状态及错误响应正文，绝不输出凭据或 Authorization header。核对 Buildkite 官方 REST 文档，Artifact 列表路径、Build number 用法及 `read_artifacts` 要求与当前请求一致。脚本提交：`d202d6862fe1b23c1975efc199ea426167c041a5`；诊断输出修正提交：`4d6f2e6ae787f58613c09ae6b6b1cc4702777b01`。尚未重跑；尚未下载或归档 0.2.9/0.2.10 APK，根因待诊断运行结果确认。

- **2026-12-24｜建立 0.2.9/0.2.10 GitHub Actions 历史 APK 恢复入口** — 新增 `.github/workflows/archive-recovery.yml` 与 `tools/archive-recovery/recover-0.2.9-0.2.10.sh`，只处理 Buildkite #679（0.2.9）和 #790（0.2.10），下载后分别校验已记录 SHA-256，再将 APK 与校验文件提交至 `insurance/`；不重新编译、不涉及其他历史版本。工作流与脚本提交：`cc5855de7ba5888f3a08b3a24385add0588c4cad`、`c8e0fc65047dd374e422fd2c25db9c47c5e2b804`。尚未触发运行；需要仓库 Actions secret `BUILDKITE_API_TOKEN`（Buildkite `read_artifacts` 权限），运行成功前不标记 APK 已归档。

- **2026-12-24｜建立 ARM64 历史 APK 恢复任务** — 确认 Default cluster 存在 `linux-arm64-small` Hosted Linux ARM64 队列；在 `config/.buildkite/pipeline.yml` 增加仅当 `main` 分支且显式设置 `RECOVER_HISTORICAL_APKS=1` 时运行的恢复步骤，限定 ARM64 队列，并仅向该步骤注入现有 `ARTIFACTS_READ_TOKEN` 与 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`。新增 `tools/archive-recovery/run-buildkite-recovery.sh`：只下载 #679/0.2.9 与 #790/0.2.10，校验既有 SHA-256，先上传 Buildkite 备份 Artifact，再尝试将 APK/校验文件推入仓库。提交：pipeline `95dc885f88c7fe8a61988d00ef8da48d1c8b2b96`；脚本 `32d5bd3e2b520dda893d78d45b794e8ba9d4fc54`。**尚未运行**；GitHub 写入 Secret 的访问策略/权限仍需由实际任务验证；尚未更新版本索引/manifest，只有在 APK 成功进入仓库后再同步归档台账。

- **2026-12-25｜启动 0.0.12 面板、功能恢复与主题重设计** — 以 0.2.8 的控制中心结构（来源 commit `df23224c6a822a9848be04273beef8354f6faa00`、Android tree `cfee1275f0477e72f855e205c63728dd0fca9c72`）为面板基线，以 0.0.11（来源 commit `a5cf3ad09987a23d4690e7f206293e42f926c0b5`、Android tree `2c77c04ef60e4d23c0b000fb11c43b75a2feeef7`）为视觉参考。恢复控制中心运行状态、配置/授权目录、大厅 AI 内嵌聊天、独立权限页面；恢复多模型选择、手动模型录入、完整目录导入及不保存密钥的持久化 last-known-good 模型缓存；完整聊天页恢复思考强度、多会话历史抽屉、会话切换/删除和入口草稿参数；采用 0.0.11 的紧凑横向运行总开关并保留其聊天消息气泡风格；重新校准八套明暗主题配色。新增/恢复 `AiModelSelectionStoreTest`、`ProviderModelCatalogPersistenceTest`、`FrameSnapshotBridgeTest`、`AiChatActivityDraftTest`、`MainActivityNavigationUiTest`，更新多会话和主题回归测试；Buildkite/本地验证脚本已加入 `:app:assembleDebugAndroidTest`，确保 instrumentation 测试至少完成编译。Android 源码树 SHA：`b739a22ee65ff226143908e8dd30b88e2a725f2a`，代码提交：`d4e504a71a86913337c69bb0f122f9f38cd760e0`；文件目录提交：`f8dded373605fbd85a368a2237b3b4c05d83963c`；版本索引提交：`14c8b6a8f4b11307b9aaaf745b3f4ca01ee17d10`。**尚未执行 Gradle、Buildkite CI、模拟器或实机验证**，不标记为通过；尚无 0.0.12 APK 或不可变源码归档。


## 从根目录迁入的较早记录（2026-12-25）

> 按根日志最近 20 条规则，将以下五条较早记录原文迁入；未删除历史事实。

- **2026-12-24｜补建 0.2.11 用户实测专页并关联版本索引** — 新增 `fixes/0.2.11_TEST_RECORD.md`，按用户反馈原意记录 Build #819 的部分首页跳转修复及旧协议、旧页面、旧版本信息和旧控制中心残留；区分源码侧版本身份、CI、模拟器、实机和 APK 归档状态。更新 `release/INDEX.md` 与 `index/FILE-CATALOG.md` 建立入口。提交：记录 `8b7801168d3742b7d7b85e91fb9bfec9ef2fdd3b`；索引 `89b4244d3d9b2e6444903a7dc012314aa1e78635`；目录 `2d641764bcf979ada67428e365bcd2f10c613944`。未修改 APK 或 Android 运行代码，未执行构建/模拟器测试。

- **2026-12-24｜补齐版本级实测记录与来源索引** — 新增 `fixes/0.2.10_TEST_RECORD.md`，归纳用户安装 0.2.10 后仍进入旧界面、协议同意后跳旧 `FaarControlCenterActivity` 的实测反馈，并区分 #790 CI、源码身份和未镜像 APK；新增 `fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`，保留源码分支与 #825 页面 commit 冲突、APK 内版本和独立用户实测尚未确认的事实。更新 `release/INDEX.md`、`release/manifest.json`、`release/source-code/README.md`、`index/FILE-CATALOG.md`，将 0.2.10/0.2.11 实测专页和 0.2.12 候选核查链接接入版本导航。0.2.9、0.2.10、0.2.11 APK 原始字节仍无法从当前可用工具直接取回，未伪称已镜像；对应远端 Artifact/来源链接与 SHA 记录保留。未改 Android 运行代码、未改 APK、未执行构建/模拟器/实机测试。提交：0.2.10 记录 `22ffa69f77010435cfbcd43adec5625bcdcd1292`；0.2.12 记录 `6dbae509ae74f84bd8def2675f331b9c753cd075`；索引 `fbeb5dde3e276d93e480f4f9ebcfc3d87cbc1bbb`；manifest `0709a0051a90d20a29a76dc5073c4934afdb32ef`；源码导航 `67476a6636d8b4d500ae53d86fc16e146164e320`；文件目录 `792e4d1997b4f2ca9b054ff405d168a5cc53b544`。

- **2026-12-24｜恢复完整逐文件目录并补齐版本记录入口** — 回读发现 `index/FILE-CATALOG.md` 在前序更新中被截断为局部条目；从 Git 历史提交 `972b8f895fce2b1a90d2cf35a3bc1410ceee9460` 恢复完整 32 KB 文件目录，并补入 0.2.10、0.2.11、0.2.12 实测/候选记录入口。恢复后文件约 33 KB，原有逐文件导航与目录说明保留。未改 APK、Android 运行代码或源码。提交 `385cbbd84dce1c03317e8e20c4cf5967f3e3f237`。

- **2026-12-24｜补齐 0.2.12 候选构建证据并同步索引** — 从历史对话重新取回 Buildkite #825 的准确来源信息：CI Passed（分析桥测试、Android JVM 单测、Lint、Debug APK 组装）；Artifact `app-debug.apk`，约 64.5 MB，页面登记 SHA-256 `4ff3083b3b03bd3292e837975ec6587e7e6ec60c85ee51992d81df349c70a6ab`，摘要尚未独立复算。将 Build #825 页面、CI 检查、APK 文件名/大小/摘要及模拟器/用户实测未知状态补入 `fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`、`release/manifest.json` 和 `release/INDEX.md`。仍因页面 commit 与候选源码 HEAD 冲突，未认定 APK 属于 0.2.12 或 0.2.11。记录提交 `f94b26d14e656357553337dbf1f8023d33ade9c9`；manifest `93d5a8c63bc71852b02a4ebd82b401e3ca656653`；索引 `0c8621d180aded6df652ee40cd69b0a509863525`。未下载 APK 原始字节，未执行实机测试。

- **2026-12-24｜按用户决定移除 0.2.11 与 0.2.12 版本归档** — 从 `release/INDEX.md`、`release/manifest.json`、`release/source-code/README.md`、`index/FILE-CATALOG.md` 移除版本行、候选线索与记录导航；删除 `fixes/0.2.11_TEST_RECORD.md`、`fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`。更新 manifest 版本统计为 10 个已归档版本。远端源码分支和 Buildkite 历史运行未删除。未能通过当前工具下载 Buildkite APK 二进制；0.2.9/0.2.10 尚未镜像。

- **2026-12-25｜补正 Buildkite #1441 修复中的 Shell 转义** — 复核 #1441 命令回显后发现 Buildkite 会在 Shell 执行前展开单美元符号的本地变量；前一轮补丁仍有 `$IMAGE`、`$IMAGE_ID`、`$IMAGE_TAR` 未转义，且 EXIT 清理中变量被提前替换为空。现统一将本地变量及命令替换写为 `$$...`，确保 Buildkite 将其保留给运行时 Shell；镜像 ID 获取、打印、列表筛选、`docker run` 和 EXIT 清理均已逐行回读。Pipeline 修正提交：`d405d85a9c3f0c5e25dcd73a5dbe32e4dcf8b648`。尚未触发新 CI；未修改 Android 应用源码。

- **2026-12-25｜为 0.0.12 ARM64 CI 增加 Maven 429 定向重试** — 复核 AI-START-HERE.md、index/AGENTS.md、Android 构建说明、Buildkite Pipeline、Gradle 仓库配置与版本索引。#1466 的根因是 Maven Central 下载 nativeruntime-dist-compat:1.0.20 返回 HTTP 429，Python bridge 与 Kotlin 编译已通过，JVM 测试尚未开始；不是应用断言失败。仅在 Pipeline 的完整 Gradle 验证命令外增加最多 3 次执行：仅检测到 HTTP 429/Too Many Requests 才重试，间隔 20s、40s；其他 Gradle 错误立即失败，持续限流仍明确失败。保留所有单测、androidTest 编译、Lint、APK 组装与 ARM64 队列，不改 Maven 仓库顺序、不加第三方镜像、不触发并发或额外 Buildkite。Pipeline commit 5628b68ca712fbdf8b0aadd16a7752db2dcaf735；同步 BUILDING 故障记录。待下一次单次 CI 验证 Pipeline shell 和网络重试；当前无 APK、无模拟器/实机测试。\n\n- **2026-12-25｜修复 0.0.12 帧快照新鲜度接口缺失** — Buildkite #1460 已通过 ARM64 AAPT2 资源处理及主源码 Kotlin 编译；JVM 测试源码编译因 `FrameSnapshotBridgeTest` 引用缺失的 `FrameSnapshotBridge.hasFreshFrame` 失败。补充只读属性：仅当已有 JPEG 且时间戳处于服务端既有 5 秒有效窗口内才返回 true；同步更新构建故障说明与 0.0.12 版本索引。JVM 测试、androidTest 编译、Lint、APK 组装未完成；无 APK。待下一次单次 CI 验证。来源父提交 `901647096402480d8547a073a45afe4de9a56768`。

- **2026-12-25｜修复 0.0.12 屏幕采集诊断字段缺失** — Buildkite #1459 已验证原生 ARM64 AAPT2 覆盖有效：资源处理通过并进入 Kotlin 编译；随后因控制中心引用的 `ProjectionService.lastStartupError`、`frameSnapshotError` 未定义而失败。为保留现有诊断目录 UI，在 `ProjectionService.kt` 补充只读 volatile 诊断字段，记录启动异常与可选 JPEG 帧快照桥接异常，并在新会话/快照恢复时清理对应状态；同步更新 Android 构建说明与 0.0.12 版本 CI 记录。Python bridge 已执行；JVM 单测、androidTest 编译、Lint、APK 组装未执行；无 APK。尚待下一次单次 CI 验证。来源父提交 `8a2a90fcdbe510a037ca0e03bc88ed3340b69ded`。

- **2026-12-25｜修复 0.0.12 原生 ARM64 构建调用 x86 AAPT2** — 分析 Buildkite #1458：ARM64 容器成功启动，Python bridge 通过；Gradle 资源处理阶段却调用 AGP 从 Maven 下载的 x86_64 AAPT2，导致 `processDebugResources` 失败，JVM 单测、androidTest 编译、Lint 和 APK 组装未完成。Pipeline 的 Gradle 命令增加 `-Pandroid.aapt2FromMavenOverride=/opt/android-sdk/build-tools/36.0.0/aapt2`，让 AGP 使用 Docker 镜像内已校验的 ARM64 AAPT2；本地构建不写死容器路径。同步更新 `config/.buildkite/pipeline.yml`、`development/android/BUILDING.md`、`release/INDEX.md`、`index/FILE-CATALOG.md`。依据 Android Gradle Plugin 官方源码确认该覆盖选项有效；未升级 AGP/Gradle/Kotlin，未修改应用 Kotlin/资源/Manifest。修复尚未经过 CI 验证；无 APK，无模拟器/实机测试。来源父提交 `0d1ad8d4bdf4bf0130451d235a8746108bb464a5`。

- **2026-12-25｜将 0.0.12 Android CI 改为原生 Linux ARM64 构建** — 按仓库规则先复核统一入口、工作指南、Android 构建说明、目录结构、版本索引和历史日志。#1457 的 `exec format error` 证明 ARM64 Agent 无可用 AMD64 仿真，且容器未启动、Android 验证任务均未执行。为避免升级 AGP/Gradle/Kotlin 带来的额外迁移，保留 AGP 8.10.1、Gradle 8.11.1、Kotlin 2.1.20 与 JDK 17；将应用 Build Tools 固定为 36.0.0，并在 Ubuntu 24.04 ARM64 镜像中使用 Java sdkmanager 安装 SDK，再以固定 SHA-256 校验 AOSP 衍生的 `aapt2`、`aidl`、`zipalign`、`split-select`。Buildkite build/run 平台均切换为 linux/arm64，不再依赖 QEMU。同步更新 `config/.buildkite/Dockerfile.android`、`config/.buildkite/pipeline.yml`、`development/android/app/build.gradle.kts`、`development/android/BUILDING.md`、`release/INDEX.md`、`index/FILE-CATALOG.md`。未修改 Kotlin/资源/Manifest 应用功能代码；尚未触发或验证新 CI，尚无 APK，模拟器与实机未测试。

- **2026-12-25｜完成 0.0.11 UI 恢复测试版本仓库归档** — 按既有 Buildkite 历史 APK 恢复机制执行归档；恢复脚本从 #1363 的 SHA256SUMS 读取摘要并校验 APK，随后将唯一 APK 与 sidecar 提交至 main。归档提交：`c23615deb77e56b2cf212e0ad029a22d61ad7821`；APK SHA-256：`485f579489ce40807dd99a01e180e62c0d7dec429567a50ea1cf581afa037e7f`。同步更新 `release/INDEX.md`、`release/manifest.json` 与 `index/FILE-CATALOG.md`，将 APK/源码归档状态标记为已入库。来源分支 `test/0.0.11-screen-ui-recovery`，来源 commit `a5cf3ad09987a23d4690e7f206293e42f926c0b5`，Android tree SHA `2c77c04ef60e4d23c0b000fb11c43b75a2feeef7`。CI #1363 Passed；APK 内 versionName/versionCode 未从二进制独立读取，设备实测未记录；未执行新构建或设备测试。

- **2026-12-25｜开始归档 0.0.11 UI 恢复测试版本源码并更新索引** — 按 `AI-START-HERE.md` 的仓库内归档规则核对 main、来源分支与版本文档。Buildkite #1363 Passed，来源 commit `a5cf3ad09987a23d4690e7f206293e42f926c0b5`；完整 `development/android/` tree SHA `2c77c04ef60e4d23c0b000fb11c43b75a2feeef7`（133 项路径）作为精确源码快照挂入 `release/source-code/test-version/0.0.11/development/android/`，新增快照说明并同步 `release/INDEX.md`、`release/manifest.json`、源码导航和逐文件目录。APK Artifact 约 64.4 MB，尚未取回原始二进制、计算 SHA-256 或写入 `insurance/`；版本状态仍为仓库内归档未完成。CI 结果与设备实测分开记录；未执行新测试/构建。

- **2026-12-24｜确立内外双轨版本编号并同步仓库规范** — 新增 `release/VERSIONING.md`：内部测试使用 `0.0.x`、内部正式验证使用 `0.x.0`；只有真正对外发行才分配带小写 `v` 前缀的独立版本号（如 `v1.0.0`），并要求记录外部发行号到内部验证版本、源码树、APK 身份及 SHA-256 的映射。同步 `AI-START-HERE.md`、`release/INDEX.md`、`release/TRACEABILITY.md`、release/insurance/source-code 说明、`release/manifest.json`、快速导航与文件目录。历史 `0.2.1–0.2.10` 未改名，未修改 Android 运行代码、Gradle 版本字段、APK 或源码快照；未触发构建/测试。回读确认规则文档、机器清单、导航、文件目录和历史日志归档均已更新；manifest JSON 解析通过，根日志保持最近 20 条。

- **2026-12-25｜建立 0.0.12 设计继承基线** — 用户明确纠正面板结构参考为历史版本 `0.2.8`（不是 `0.0.8`），并要求把来源写入版本索引。更新 `release/INDEX.md`：记录 0.2.8 精确源码快照 commit/tree SHA 作为面板结构基线；记录 0.0.11 作为视觉与交互优化参考，重点保留首页总开关和 AI 聊天界面的优点，同时明确重做其面板逻辑、状态/权限边界与导航；明确 0.0.12 为新测试版本，历史版本不改名。已创建分支 `test/0.0.12-panel-logic-rebuild`（基于 main）；本次仅记录基线，尚未移植代码、修改 Android 运行实现或运行测试。

- **2026-12-26｜修复 ARM64 CI 的 AAPT2 架构不匹配** — Buildkite #1531 已通过 Docker 构建并完成 9 项 Python bridge 测试，但 Android 资源处理阶段调用 Gradle Maven 下载的 x86-64 AAPT2，ARM64 容器将其当作 shell 文本执行并报 `Syntax error: "(" unexpected`。参考已通过的 ARM64 构建配置，Pipeline Gradle 命令增加 `-Pandroid.aapt2FromMavenOverride=/opt/android-sdk/build-tools/36.0.0/aapt2`，强制使用 SDK Build Tools 内的 ARM64 AAPT2；同步更新 `development/android/BUILDING.md`。Pipeline 提交：`bacbf8e30913b77272bf6ea4cb5aecf8d4ac34fc`；构建文档提交：`b6726cc3d3b3aeaff45c82cc355c99f2faba7001`。尚未重跑 CI，恢复脚本及 0.0.12 APK 归档未验证。

- **2026-12-26｜修复归档 PR 的 Buildkite 命令展开错误** — 检查 PR #18 对应 Buildkite #1528 日志，确认失败发生在 Docker 构建启动前：YAML 中多重反斜杠被传入 shell，Buildx 将反斜杠误作构建上下文路径，报错 `unable to prepare context: path "\\" not found`；同时构建目标仍指定 linux/amd64，与该任务实际分配的 ARM64 agent 不一致。已将 `config/.buildkite/pipeline.yml` 的 Docker build/run 命令改为单行，移除续行转义，并将平台改为 `linux/arm64`。提交：`aa6381f1681532acda084eb66beb370bcef1c8d1`。尚未重跑 Buildkite；恢复脚本与 0.0.12 APK 归档状态未改变。

- **2026-12-26｜接入 0.0.12（Buildkite #1497）精确 APK 恢复** — 从 main 创建独立归档分支 `archive/0.0.12-buildkite-recovery`，未合并 0.0.12 的大规模开发分支。恢复脚本新增 #1497 构建状态/分支/commit、精确 Artifact/Job ID、SHA256SUMS 与 APK 内 `versionName/versionCode` 校验；同步恢复说明、版本索引、manifest 与保险目录说明。未下载 APK、未触发 CI、未将 APK/源码快照写入 main；当前归档仍未完成。

- **2026-12-26｜修正 ARM64 SDK 工具实际仍为 x86-64** — Buildkite #1535 证明上一轮判断错误：SDK Build Tools 36.0.0 内的 `aapt2` 同样是 x86-64，强制路径仍报 `Syntax error: newline unexpected`；9 项 Python bridge 测试通过，Android 资源处理失败，未生成 APK Artifact。核对上游 AOSP 派生的 `Commit451/android-arm-build-tools` `platform-tools-36.0.0` 发布资产，改为下载 `aapt2`、`aidl`、`zipalign`、`split-select` 四个 Linux ARM64 二进制，逐个固定 SHA-256，并在 Docker 构建阶段用 `readelf` 校验 AArch64、执行 `aapt2 version`。同步更新 `config/.buildkite/Dockerfile.android` 与 `development/android/BUILDING.md`；未触发下一次 CI，待检查提交后单次验证。0.0.12 APK 归档状态不变。

- **2026-12-26｜修复 ARM64 CI 的 Robolectric 原生运行时初始化失败** — Buildkite #1539 已成功构建 Docker 镜像、执行 9 项 Python bridge 测试并完成 AAPT2 资源处理，随后 Android JVM 单测 114 项中 33 项在 `DefaultNativeRuntimeLoader.java:159` 初始化阶段失败；未到 Lint/APK 组装，未生成 APK Artifact。对比确认归档分支沿用 main 的 Robolectric 4.14.1，而已通过 Buildkite #1497 的 0.0.12 源码明确使用 4.18.1。将归档分支 `development/android/app/build.gradle.kts` 的测试依赖升级至已验证的 4.18.1（不改应用版本号及运行代码），并在 `BUILDING.md` 记录 ARM64 测试运行时版本依据。未跳过或删除失败测试；未触发下一次 CI。0.0.12 APK 归档状态不变。

- **2026-12-26｜规避 Maven Central 对 ARM64 CI 的临时限流** — Buildkite #1543 已通过 ARM64 Docker 构建、9 项 Python bridge 测试及 Android Kotlin 编译，但在 `:app:testDebugUnitTest` 解析 Robolectric `nativeruntime-dist-compat:1.0.20` 时，Maven Central 返回 HTTP 429；测试运行、Lint 与 APK 组装均未开始，未产生 Artifact。确认这是依赖仓库限流，不是 Robolectric 4.18.1 或应用测试失败。调整 `development/android/settings.gradle.kts`：Android 依赖优先从 Google Maven Central mirror 解析，保留 `google()` 与 `mavenCentral()` 后备；插件仓库不变。同步 `development/android/BUILDING.md` 与本日志。未跳过测试、未改应用代码/版本号；本次提交后由 PR 自动触发单次验证，等待结果。0.0.12 APK 归档状态不变。\n

- **2026-12-26｜修正计划引擎未知执行结果测试的超时设置** — Buildkite #1544 的 114 项 JVM 单测中仅 `unknownSideEffectOutcomeStopsUnrelatedPlanBranches` 失败：预期 `FAILED`、实际 `PARTIAL`。报告与执行流程表明，原测试 20ms step budget 被审批工作线程启动/审批等待消耗，操作尚未派发，因此其他分支继续执行；这不是计划引擎在未知副作用后的阻断逻辑失效。调整测试为预先生成针对同一调用的审批凭证，并将执行超时设为 1,000ms、适配器延迟设为 1,500ms，确保测试真正覆盖“操作已派发但结果未知”的路径。仅修改测试，不改运行逻辑；尚未重跑 CI，等待 PR 自动验证。

- **2026-12-26｜整理测试构建遗留** — 修正版本索引表格格式及 0.0.11/0.0.12 实测摘要口径；确认两版本的用户实测记录存在，未错误标记为“未测试”。核对 18 个远端分支：`archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 已完全落后于 main、无独有提交；两条 0.0.11 测试分支彼此分叉，各有 4 个独有提交，暂保留；两个 recovery 分支彼此分叉，暂保留；0.2.10 测试分支包含 0.2.9 分支的全部提交并多 13 个提交；0.2.11/0.2.12 仅保留为历史分支，不列为版本归档。停用已完成归档的 0.0.11、0.2.9/0.2.10 手动恢复 workflow；将批量恢复说明改为暂停状态（Buildkite #1550 曾遇 401），明确只剩 0.0.12 APK 待处理。未删除分支、APK、源码或测试证据；未触发 CI。相关整理提交：待回写。

- **2026-12-26｜修正计划引擎未知执行结果测试的超时设置** — Buildkite #1544 的 114 项 JVM 单测中仅 `unknownSideEffectOutcomeStopsUnrelatedPlanBranches` 失败：预期 `FAILED`、实际 `PARTIAL`。报告与执行流程表明，原测试 20ms step budget 被审批工作线程启动/审批等待消耗，操作尚未派发，因此其他分支继续执行；这不是计划引擎在未知副作用后的阻断逻辑失效。调整测试为预先生成针对同一调用的审批凭证，并将执行超时设为 1,000ms、适配器延迟设为 1,500ms，确保测试真正覆盖“操作已派发但结果未知”的路径。仅修改测试，不改运行逻辑；尚未重跑 CI，等待 PR 自动验证。

- **2026-12-26｜按新旧版本体系重排版本总表** — 将内部测试版本 0.0.11、0.0.12 放在历史编号 0.2.1–0.2.10 之前，与机器清单的版本顺序一致；仅调整索引展示顺序，不改版本身份、APK、源码或测试结果。未运行 CI。

- **2026-12-26｜统一版本机器清单项目标识** — 将 `release/manifest.json` 的历史项目标识 `FAAR` 校正为当前仓库项目名 `Android-AI-Access`；不改变历史 APK 名称、版本身份、来源 commit 或测试结论。未运行 CI。

- **2026-12-26｜消除 0.0.12 归档说明冲突** — 复核版本索引发现旧待办段仍称源码快照只在测试分支，与 main 中已存在的 108 文件快照矛盾；现改为准确状态：源码快照已入库、APK 二进制未入库。版本总表按 0.0.11、0.0.12 顺序排列；未改变 APK、源码或历史测试证据，未运行 CI。

- **2026-12-26｜校正内部版本归档状态** — 对照 main Git tree、版本索引、机器清单与源码快照说明，确认 0.0.11 APK/SHA-256 与源码均已在仓库，修正其源码 README 中仍称 APK 待恢复的过期描述；补齐 manifest 中缺失的 0.0.12 条目，并将其状态明确为“源码快照已入库、APK 未归档”，同步版本总表、保险目录说明与源码导航。0.0.12 来源 commit `c7537ca5883a3f87295b18f195443a66f42298df`，Android tree SHA `d5af494cf0243d365d987b56f6df0805a46685f7`（108 文件），Buildkite #1497 Passed；未将 CI Artifact 误记为仓库 APK。未删除任何历史 APK、源码、测试证据或构建记录；未运行 CI/构建。

- **2026-12-26｜记录 0.0.14 首次 CI 结果** — 最终审查提交后 GitHub 状态显示 Buildkite #1828 Failed，链接 https://buildkite.com/ywyh9742/android-ai-access/builds/1828；当前连接无法读取 Buildkite 步骤日志，故失败阶段、JVM/Lint/AndroidTest/APK 阶段结果及 APK Artifact 是否上传均标记为待核实，不猜测具体失败原因。GitHub 同时报告 CircleCI Pipeline #2491 error，链接 https://app.circleci.com/pipelines/gh/ywyh9742/Android-AI-Access/2491。同步 0.0.14 测试记录、版本索引和 manifest；未重跑 CI，等待失败日志分析后再决定下一次构建。


## 从历史主线迁入的补充工作记录（保留原始日期）

- **2026-12-27｜0.0.14 APK 保险归档** — 保存原始 APK 与 SHA-256 sidecar，校验通过。来源 Bitrise Build #6；源码快照待精确匹配，实机安装结果待确认。未改变分支结构，未触发 CI、未运行构建或测试。

- **2026-12-27｜同步 0.0.14 版本索引** — 将 Build #6 APK、SHA-256、来源和待核实源码状态同步至机器可读 manifest、版本总表、源码导航与文件目录；修正 APK/sidecar 数量为 14，保留 13 份已核验源码快照。去除重复归档日志；未修改源码、测试证据或分支结构，未触发 CI、未运行构建或测试。

- **2026-12-26｜完成 0.0.14 CI 前代码与构建审查** — 重新核对 AI-START-HERE、系统地图、工程结构、BUILDING、版本规则和当前 main。检查八主题材质、交互动画、圆角裁切、页面遍历时序及 33 项主题测试源码；选择性吸收 main 的 Maven Central 镜像 fallback 与确定性能力计划超时测试。将 `:app:assembleDebugAndroidTest` 加入 Buildkite 与本地验证任务；同步 BUILDING、测试记录、版本索引、manifest。关键提交：能力计划测试 9e9fafaa835b830d4bda9c64b2a32aac879d2365，Maven 镜像 d4bd067e8456fbdf9bc3020aba43f03d59994d82，CI instrumentation 编译 38044dcf594ff4eed239663d5d3a2d75ee725fe2，manifest 109cb076f7aeabbda9cae2730ddf3a7360ea4de4，测试记录 9d890a4caa2ecc06c9644d6180ca37b136443ff6。静态审查完成；JVM、instrumentation 编译、Lint、APK 构建、模拟器/实机尚未执行。

- **2026-12-27｜恢复固定七目录并统一项目入口** — 以历史提交 `491432135037508024110d04f560870df03bde6a` 的原始七目录结构为依据，将当前 Android 工程迁入 `experiments/android/`，APK 分析工具迁入 `experiments/development-and-testing/androguard-mcp-bridge/`，Node 客户端迁入 `experiments/android/adapters/`，退役恢复脚本迁入 `insurance/archive-recovery/`；恢复 `trash/`。移除根级重复入口 `AI-START-HERE.md`，将完整工作规则并入根 `README.md`；更新 Buildkite pipeline、工程脚本、恢复脚本和导航索引中的路径。明确未经用户明确要求不得创建、删除、重命名、切换或重分类任何分支。核对固定七目录与关键路径；未触发 CI、未构建 APK、未运行测试；未改 APK、历史源码快照或实测记录。

- **2026-12-26｜核对 0.0.14 与 main 的分支差异** — 按仓库总入口要求核对当前 main，并比较分支。当前 0.0.14 开发分支相对 main 有 244 个独有提交，main 有 110 个本分支尚未包含的提交；Android UI 源文件及 Gradle 配置存在不同版本。确认本轮继续以 0.0.13 精确源码为开发基线，不整分支 merge/rebase；在 UI 完成后、CI 前逐项审查 main 的运行逻辑和构建配置，只选择性整合必要变更。同步 0.0.14 测试记录、版本索引、manifest。测试记录提交 07dbd17c2d038898534ce93fc0511e4723f98192，版本索引 7a297509d3418a6202e6f6a2978bf985f7e85b89，manifest f129827d54fb899b34876843a13635ccc8ef0e87。未运行测试/Lint/构建/设备验证，未触发 CI，无 APK。


- **2026-12-29｜归档 Android-AI-Access 0.0.16** — 在现有 integration 工作分支归档唯一 APK、SHA-256 sidecar 与 118 文件精确源码快照；同步 manifest、版本索引、测试/开发记录、保险目录说明、文件目录和源码导航。Run 52450310315；单元测试 168,0,0,0，Lint 与 APK 构建通过；模拟器及实机验收待执行。


## 根工作日志较早条目归档（2026-12-29）

- **2026-12-26｜核对 0.0.14 与 main 的分支差异** — 按仓库总入口要求核对当前 main，并比较分支。当前 0.0.14 开发分支相对 main 有 244 个独有提交，main 有 110 个本分支尚未包含的提交；Android UI 源文件及 Gradle 配置存在不同版本。确认本轮继续以 0.0.13 精确源码为开发基线，不整分支 merge/rebase；在 UI 完成后、CI 前逐项审查 main 的运行逻辑和构建配置，只选择性整合必要变更。同步 0.0.14 测试记录、版本索引、manifest。测试记录提交 07dbd17c2d038898534ce93fc0511e4723f98192，版本索引 7a297509d3418a6202e6f6a2978bf985f7e85b89，manifest f129827d54fb899b34876843a13635ccc8ef0e87。未运行测试/Lint/构建/设备验证，未触发 CI，无 APK。

- **2026-12-26｜完成 0.0.14 CI 前代码与构建审查** — 重新核对 AI-START-HERE、系统地图、工程结构、BUILDING、版本规则和当前 main。检查八主题材质、交互动画、圆角裁切、页面遍历时序及 33 项主题测试源码；选择性吸收 main 的 Maven Central 镜像 fallback 与确定性能力计划超时测试。将 `:app:assembleDebugAndroidTest` 加入 Buildkite 与本地验证任务；同步 BUILDING、测试记录、版本索引、manifest。关键提交：能力计划测试 9e9fafaa835b830d4bda9c64b2a32aac879d2365，Maven 镜像 d4bd067e8456fbdf9bc3020aba43f03d59994d82，CI instrumentation 编译 38044dcf594ff4eed239663d5d3a2d75ee725fe2，manifest 109cb076f7aeabbda9cae2730ddf3a7360ea4de4，测试记录 9d890a4caa2ecc06c9644d6180ca37b136443ff6。静态审查完成；JVM、instrumentation 编译、Lint、APK 构建、模拟器/实机尚未执行。

- **2026-12-29｜修复 0.0.16 CI Artifact 路径** — Run #52448046720 中 JVM 单测、Lint、Android Instrumentation APK 编译、Debug APK 构建及 APK 身份核验均成功；失败原因仅为上传步骤将 `${{ runner.temp }}` 写成带反斜杠的字面路径，导致找不到已生成的文件，归档步骤因此跳过。修正 `.github/workflows/android-0.0.16-validation.yml` 中三条 Artifact 路径表达式，移除多余转义。未修改 Android 应用源码、main、目录结构或分支结构；修复提交后由工作流自动触发下一轮验证，待确认 Artifact 上传与 APK 仓库归档。

- **2026-12-29｜定位 0.0.16 归档步骤失败** — Run #52449062898 中测试、Lint、Debug APK、身份核验与 Artifact 上传均成功，归档脚本启动即以 exit 1 退出，日志未暴露失败命令。仅为归档脚本启用 Bash 跟踪输出（`set -x`），下一轮明确定位首个失败门禁；未更改 APK、应用源码、main 内容或目录结构。
- **2026-12-26｜为 0.0.14 建立八套主题差异化交互语言** — `FaarAppearance.kt` 新增八种独立交互参数与 StateListAnimator：瑞士精准轻触、纸感压印位移、终端快速脉冲、玻璃悬浮抬升、自然柔性回弹、复古硬边瞬击、柔陶压缩形变、OLED 边缘微光；各自配置涟漪强度、遮罩圆角、缩放/位移/层级和动画时长。共享机制接入首页、AI 主界面/聊天、原生能力中心和协议页可点击目标；保留 Switch、EditText、SeekBar 原生反馈。主题描述、测试记录、版本索引、文件目录和 manifest 已同步。源码提交：`45177b9d236c7289cf1d412f6429f71d2ba56103`；测试提交：`67b0ab04cc0edfdd721d97e13b0eba17ed92e3b5`；manifest 提交：`981d11a8d8ac9baeac38e27a71b413591658ff52`。新增参数唯一性、交互动画安装和原生控件保护测试；尚未运行 JVM、Lint、构建或设备测试，未触发 CI，无 APK。

- **2026-12-26｜细化 0.0.14 八套主题的独立动作反馈** — 将主题交互参数从单一缩放扩展为 X/Y 独立缩放、横纵位移、按压透明度、Z 层级、涟漪强度/遮罩和时长；终端采用快速横向脉冲，柔陶采用横向鼓起与纵向压缩，复古采用下压瞬击，玻璃采用放大抬升，其他主题各有独立节奏。补充双轴动作/透明度测试，并同步测试记录、版本总表和 manifest。源码提交：`70cf76caea7b4fa7bfa0f257965bb9871b3c72ad`；测试提交：`8cda6019bc7be1b371f259168e3e6d02114b4c74`；manifest 提交：`5b784772d77a490e741517d3ab1c9d610f92ead1`。未运行 JVM、Lint、构建或设备测试；未触发 CI，无 APK。

- **2026-12-26｜审查 0.0.14 主题交互并吸收高级交互设计原则** — 阅读仓库总入口、工作指南、文件目录、Android 结构、系统地图及版本记录；参考 Apple Design Awards 2026 与 Core77 2026 Interaction 案例，提炼触觉控制、层次材质、状态因果清晰和动效克制原则。代码审查发现旧回归测试仍错误期待已移除的 LayerDrawable；修正为验证单层圆角材质。修复主题动画覆盖既有 StateListAnimator、将禁用态 alpha/自定义缩放位移硬重置、嵌套可点击容器重复动画及自定义 foreground 被覆盖的问题：动画以控件原始状态为基准，保留原生动画，嵌套父容器只保留涟漪、由最内层目标执行按压动画。新增回归用例，FaarAppearanceStyleTest 共 32 项，尚未执行。同步 0.0.14 测试记录、版本索引和 manifest；源码提交 a8e52b651c9330272659a8b6ef332b32901ef613，测试提交 1c4c3cda890c39f464c222d8b01e7d82de80bd47，测试记录 727a45d639ff02a570df2971aeb7933461f904c6，版本索引 4eac7b3c71fd56972dcdb1414269ebedbd2695ea，manifest 97a058de2a919ba14c63f3087caa62ca8273d886。未运行 JVM/Lint/构建/模拟器/实机，未触发 CI，无 APK。

- **2026-12-26｜修正 0.0.14 页面交互遍历时序** — 继续逐页审查发现首页在创建正文/底部导航之前、AI 页面在 newRoot() 刚 setContentView 后就执行全局交互遍历，导致后续生成的控件可能漏掉主题动画与圆角裁切。将首页共享遍历移至页面与导航创建完成后；AI 页面改为同步页面构建结束后延迟执行。同步 0.0.14 测试记录、版本索引、manifest。首页源码提交 9f3a7958e34772ef92d6d7cb1b73eba0523b1fae，AI 页面源码提交 eb87e9d046669162cc3f4006eb9b823e968c835b，测试记录 5702bb5ba0b875e08148bca24e0d17a763d8fbd5，版本索引 e8ee9f7c7e94c2f11ebdba4d89782cc3882aa236，manifest 1cc21637968c5aa9ae0337535d0cb04b1c75d8e9。未运行测试/Lint/构建/设备验证，未触发 CI，无 APK。

- **2026-12-26｜补齐 0.0.14 自定义前景控件的主题动效** — 进一步细化全局交互遍历：将按压动画与 Ripple 的缺失状态独立判断，控件已有自定义 foreground 时仍保留原前景并补齐缺失动画；已有 StateListAnimator 时仍可单独补齐 Ripple。新增对应回归测试，FaarAppearanceStyleTest 共 33 项源码测试，尚未执行。同步测试记录、版本索引和 manifest。源码提交 ef018a80cc40c78d8972cffa7cba55a14923f53a，测试提交 20c657b34e44e8f715e883e100c590bce981315d，测试记录 f237cb55c3ab33847a68f5a3905b1ce66ca6bfd9，版本索引 149294848cc6ca27d75ae27fa767524173e0c52b，manifest ff8c2b181721ca236628e05749cc70b55ed46cf8。未运行 JVM/Lint/构建/模拟器/实机，未触发 CI，无 APK。
- **2026-12-26｜补齐 0.0.14 全页面圆角裁切与 AI 文字对比度** — 将共享圆角裁切接入 `FaarHomeActivity`、`MainActivity`、`FaarControlCenterActivity` 每次完整渲染及 `FaarLegalActivity`；修正协议页重复调用；AI 主界面/聊天完成布局后追加渐变感知文字对比度校正。测试覆盖八主题明暗模式圆角 Outline、裁切工具行为和各渐变停止色对比度。应用源码最新提交：`e4d532dd1f5c8a140ef5bc36f7f443d6a68c170c`；manifest 已同步。静态源码核对完成；JVM 测试、Lint、APK 构建、模拟器/实机均未执行；未触发 CI，尚无 APK。

- **2026-12-26｜统一 0.0.14 主要交互控件的触控反馈** — 新增 `FaarAppearance.applyInteractiveFeedback()`，按控件圆角生成 Ripple 遮罩；接入首页工作区卡片、AI 主界面主要操作按钮和原生能力控制中心按钮，保持涟漪不越过圆角。首页交互反馈改用共享实现；增加 Ripple 前景回归测试。应用源码提交：`e2bbc625a3b48ecb9571fbf309d763071c6e7dbf`；回归测试提交：`a28b4bcf055a47fa5745892c730aa9dc611b5e7b`；manifest、版本索引、测试记录、文件目录已同步。未运行 JVM 测试、Lint、APK 构建或设备测试；未触发 CI，尚无 APK。
- **2026-12-26｜将 0.0.14 圆角裁切修复扩展到全应用主要页面** — 将裁切逻辑抽为 `FaarAppearance.applyRoundedClipping()` 共享工具，在首页工作区、AI 主界面/聊天、原生能力控制中心每次渲染及协议页面接入；仅对自带圆角 GradientDrawable/RippleDrawable 背景的视图启用 Outline 裁切，普通容器保留原始阴影与溢出行为。新增共享裁切行为测试。应用源码最新提交：`0dcf9b9224bce3325b9ff97097f936b366feb58b`；主题/裁切回归测试提交：`113752bba8b4def24ff101afcfb11172abfb3ac4`；manifest 已同步来源提交。JVM 测试、Lint、APK 构建、模拟器/实机均未执行；未触发 CI，尚无 APK。
- **2026-12-29｜0.0.17 原位增加全面设备诊断中心** — 设置页底部增加实时诊断窗口，整合应用日志、Activity 生命周期、AuditLog 操作记录、设备/权限/服务状态、搜索筛选、复制与 ZIP 导出；敏感字段脱敏；归档脚本改为校验后替换。等待本轮 CI 与实机验证。

- **2026-12-26｜开发 Android-AI-Access 0.0.14 主题与运行总开关修复** — 基于 0.0.13 来源 commit `70fecf0b37822a2ef44085b6c5a272636eddec42` 创建分支 `test/0.0.14-interactive-theme-refresh`。恢复 0.0.11 横向运行总开关及对应服务启停/授权撤销逻辑；瑞士极简主题卡片改为纯色，其余七种主题加强渐变层次；移除圆角渐变下方矩形 ColorDrawable 底层，避免其绘制到圆角外；Gradle 版本更新为 0.0.14 / versionCode 9，并增加主题与圆角底层回归测试。记录 0.0.13 用户实测反馈，新增 0.0.13/0.0.14 测试记录及索引。设计参考 Figma Glassmorphism 与 LogRocket Neumorphism。代码提交：`1bf4015987630169021d11eff5fea44d9e289bc8`。JVM 测试、Lint、APK 构建、模拟器/实机验证均未执行；未触发 CI。
- **2026-12-26｜继续完善 0.0.14 UI 与运行状态可靠性** — 对照 0.0.11 原始首页总开关实现，保留既有偏好键、服务启动入口和授权撤销边界；为异步启动增加代次保护，避免快速切换时旧任务覆盖新状态，启动失败时回滚总开关并撤销配对自动化/语音/高权限授权。为首页整页动态视图递归启用圆角背景自身的 Outline 裁切，且只对带圆角背景的容器启用裁切，不改变普通布局容器阴影；增加八主题明暗模式圆角 Outline 回归测试。同步 0.0.14 测试记录、版本索引、manifest 与文件目录。源码提交：`297d04b3622133d6d0216d073baddf0a9cf9eea2`；manifest 提交：`3d44bc4af679dd63f7db90e1d9f851d7259c3519`。JVM 测试、Lint、APK 构建、模拟器/实机均未执行；未触发 CI，尚无 APK。

- **2026-12-26｜启动 0.0.13 UI 结构与视觉修复** — 以 0.0.12 精确源码 commit `c7537ca5883a3f87295b18f195443a66f42298df` 为开发基线；先将 0.0.12 用户实机反馈记录同步到本分支。重构 `FaarControlCenterActivity` 的配置/系统授权目录，移除重复标题和始终展开的外层折叠卡片，直接展示单层目录行，并移除已无调用点的旧目录渲染器；为八种主题补齐多色渐变；为大厅、主页及主要卡片容器启用圆角轮廓裁切；增加渐变层与圆角半径回归测试。将内部版本更新为 `0.0.13` / versionCode `8`，同步当前 ARM64 Buildkite Pipeline、Dockerfile 与构建说明。当前已提交源码修改，尚未运行 JVM 测试、Lint、APK 构建或实机验证；下一步先检查差异并执行一次 CI。
- **2026-12-26｜记录 0.0.12 用户实机测试反馈** — 根据用户对 0012 的实际使用反馈，记录三项明确 UI 问题：板块嵌套重复、缺少渐变质感、背景超出圆角边框。测试记录位于 `fixes/0.0.12_TEST_RECORD.md`，设备信息按既有设备上下文记为 Redmi K80 / Android 16；不扩大为整包验收结论。同步更新 `release/INDEX.md`、`fixes/README.md` 与 `index/FILE-CATALOG.md`。本次仅维护测试证据和索引，未修改 Android 源码，未运行 CI/构建。
- **2026-12-29｜修复 0.0.19 第二轮构建编译错误** — GitHub Actions Run 52526035257 失败日志确认 `FaarApplication.kt` 对可空的 `ApplicationExitInfo.description` 直接调用 `.take(180)`，导致 Kotlin 编译失败。已改为安全调用并仅在非空时追加系统说明；未改变进程退出诊断逻辑。修复后自动触发的验证待完成；本轮未手动重复触发，未归档 APK。
- **2026-12-29｜修正 0.0.19 大厅状态标题回归测试失败** — Run 52527251027 中 Kotlin 主源码编译已通过，但 177 项 JVM 测试有 1 项失败：`defaultLaunchShowsDirectHallChatComposerWithoutMultiAiPanel` 在第 82 行找不到精确标题“运行状态”。核对界面发现实际标题为“核心运行状态”；将其精简为“运行状态”，不改变状态内容或功能。新一轮验证由源码更新自动触发，待结果；未生成或归档 APK。
- **2026-12-26｜整合主干归档并建立统一工作线** — 从冻结的 0.0.14 开发状态创建 `integration/repository-cleanup-2026-12-26`，将旧 `main` 独有的 222 个归档文件迁入：0.0.12/0.0.13 APK、SHA-256 sidecar 与完整源码快照；保留开发线独有的 8 个文件，不以旧主干源码覆盖当前 0.0.14 工程。统一版本索引与 manifest：16 个版本槽（14 个实际软件版本、0.1.0/0.2.0 两个历史测试占位），内部正式验证轨道撤销；同步 AI 总入口、根 README、版本索引、源码导航、保险目录、文件目录、归档规则、分支规范和 0.0.14 测试记录。核对 Git tree 1,964 项（1,554 文件、410 目录）；13 个 APK 与 13 个 SHA-256 sidecar 均存在，sidecar 内容与 manifest SHA 一致；13 个历史版本源码快照路径存在，Android 文件数与版本记录核对一致（0.0.11 为 108 文件/133 路径）。旧 `main` 与 0.0.14 冻结线相差 267/118 个独有提交、76 个内容不同路径；只迁移已确认的归档数据，未整分支合并，避免覆盖当前源码。未触发 CI、未构建 APK、未运行测试；未删除分支或历史证据。GitHub 连接不提供默认分支切换和分支删除操作，`main` 退役待将统一分支设为默认后手动删除。关键整合提交：`266d0adffd78a3d8cd0154168af59c6b381e67d0`；本轮文档整理提交至 `4a4d70663ed668117ed44948c56d3c37242e08a9`。

- **2026-12-30｜开始制作 Android-AI-Access 0.0.20** — 仅在现有工作区基于 0.0.19 精确源码快照推进；修复热状态回调等待 codecLock、将 dequeueOutputBuffer 移出锁、增加独立帧看门狗、先切换 JPEG Surface 再异步清理编码器，并加入 JPEG 无帧诊断/一次 Surface 重绑定与陈旧帧策略测试。新增 0.0.20 开发/测试记录、版本 manifest 与索引、手动验证流程；0.0.19 验证流程改为仅手动触发以避免重复构建。代码最近提交：92eecb7cca2257347f53864b53e9519908d977a4。尚未运行测试、Lint、构建、模拟器或实机验证，未生成 APK，未触发 CI。

- **2026-12-30｜完成 Android-AI-Access 0.0.19 归档文档收口** — 在现有工作区核对远端文件树，确认唯一 APK、SHA-256 sidecar 与 120 文件精确 Android 源码快照均已入库；统一版本总表、保险归档说明、归档导航、修复记录索引与机器清单的状态，移除重复的“待构建/待归档”条目，补齐 0.0.18 索引并记录 0.0.19 的构建、模拟器和实机待测边界。未修改 Android 源码、APK 或源码快照，未触发构建/测试。

- **2026-12-30｜调整 0.0.20 CI 顺序并修正模拟器滚动定位** — 首轮 Run 52650642769 的 CI 构建通过（桥接 9 项、JVM 178 项、Lint、APK 构建）；Pixel 2/API 29 在屏幕授权前因自动化滑动起点落在 ScrollView 外而未找到入口，未形成 MediaProjection 会话，不能据此判断应用采集失败。已将工作流改为 CI 构建→仓库内归档→模拟器测试→回写结果，并让滚动坐标按真实 ScrollView 边界计算；旧运行由新运行替代。所有修改仅在现有工作区，main 未触碰。
- **2026-12-26｜完成仓库文档与归档逻辑一致性整理** — 修正 `release/INDEX.md` 中 0.0.12 仍显示未归档的旧段落；同步版本总表、manifest、保险目录、源码导航及 0.0.12 源码快照说明，明确 #1595 的 SHA256SUMS 校验事实和 APK 内 versionName/versionCode 未独立核验的边界。更新恢复工具说明，明确无待恢复任务且旧批量脚本禁止执行；修复保险目录 SHA-256 校验命令、源码快照相对链接、版本目录链接和追溯规则编号；更新根 README 导航、文件目录及 0.2.3 实测记录表述。核验 main Git tree 1,816 项（1,434 个文件，未截断），manifest 12 个版本条目对应的 APK/sidecar/源码 README 路径均存在，版本索引 12 行，检查的权威文档无遗留 0.0.12 未归档表述。检查 20 条分支（含 main）；`archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 均无独有提交，分别落后 main 40/472 个提交。用户已授权删除，但当前 GitHub 连接不支持删除分支，故未声称已删除。未修改 Android 运行代码、APK 或源码快照；未触发 CI、未运行构建/测试。

- **2026-12-26｜核对 0.0.12 APK 来源并收敛归档状态** — 直接核验 Buildkite #1497 Artifact 列表：唯一 APK Artifact `01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1`、Job `01a2ae30-716e-4d8e-8908-621ee6d94b24`，页面显示 64.6 MB，来源 SHA-256 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`；来源分支/commit 与已入库 108 文件源码快照一致。同步 `release/INDEX.md`、`release/manifest.json`、`insurance/README.md`、`index/FILE-CATALOG.md`，把 Artifact 元数据记为来源证据，明确 APK 二进制仍未进入仓库，不伪造 sidecar 或已归档状态。尝试从当前执行环境直接取回 Buildkite 二进制失败；未改动 APK/源码/历史记录，未触发 CI。

- **2026-12-26｜完成 0.0.12 归档后的仓库状态整理** — 以 main 当前文件树和总入口规则为准，统一 `release/INDEX.md`、`release/manifest.json`、`insurance/README.md` 对 0.0.12 的归档状态；明确 Buildkite #1595 只验证 APK SHA-256 与来源 SHA256SUMS 一致，未独立读取 APK 内 versionName/versionCode，避免将源码配置误写为二进制核验。修正 `index/FILE-CATALOG.md` 中不存在的单版本恢复脚本说明，并标明旧批量恢复脚本禁止执行。核对 main 递归 Git tree 共 1,816 项（未截断），根目录结构符合既定分类；核对 20 条分支（含 main；19 条非 main），其中 `archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 均无独有提交、仅落后于 main，列为待批准清理候选。按日志规则将最旧 3 条记录原文迁入年度历史日志，根日志保留最近 20 条。未删除文件、分支、APK 或历史证据；未触发 CI、未运行构建。
- **2026-12-30｜按 Redmi K80 / Android 16 原生崩溃堆栈修正 0.0.20 帧读取路径** — tombstone_28 定位到 `ImageReader$SurfaceImage.getPlanes → FrameSnapshotBridge.toNv21` 的 JNI SIGABRT；两个 YUV_420_888 Reader 改为 RGBA_8888 单平面读取，新增 stride/容量边界单测，并将 ImageReader 读取与释放串行化；同步 0.0.20 开发与测试记录。尚未运行 JVM/Lint/构建、模拟器或实机验证；既有 0.0.20 APK 与不可变源码快照未覆盖，未触发 CI。
- **2026-12-26｜整理测试构建遗留** — 修正版本索引表格格式及 0.0.11/0.0.12 实测摘要口径；确认两版本的用户实测记录存在，未错误标记为“未测试”。核对 18 个远端分支：`archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 已完全落后于 main、无独有提交；两条 0.0.11 测试分支彼此分叉，各有 4 个独有提交，暂保留；两个 recovery 分支彼此分叉，暂保留；0.2.10 测试分支包含 0.2.9 分支的全部提交并多 13 个提交；0.2.11/0.2.12 仅保留为历史分支，不列为版本归档。停用已完成归档的 0.0.11、0.2.9/0.2.10 手动恢复 workflow；将批量恢复说明改为暂停状态（Buildkite #1550 曾遇 401），明确只剩 0.0.12 APK 待处理。未删除分支、APK、源码或测试证据；未触发 CI。相关整理提交：`011ebf81e5860de88cb605dce211af495c0158e4`。
- **2026-12-26｜完成 0.0.12 APK 仓库归档** — 从 Buildkite #1497 精确 Artifact 恢复唯一 APK，核对 SHA-256 与 SHA256SUMS 一致，并验证 APK versionName=0.0.12、versionCode=7；确认源码快照 tree SHA 与来源一致。APK、sidecar、manifest、版本索引、保险目录说明及文件目录同步提交 main。
- **2026-12-29｜修复 0.0.16 构建中的两处测试编译错误** — 按 CI #52408542105 日志定位：Android 公共 SDK 不提供测试引用的 `AccessibilityServiceInfo.FLAG_DEFAULT`，测试改为验证 XML `flagDefault` 对应的 `0x1` 标志位；导航 UI 测试不再直接调用受保护的 `Activity.onResume()`，改由 Robolectric ActivityController 的 pause/resume 生命周期触发。仅修改两项 JVM 测试与本工作日志；未改应用运行源码、main 或目录结构。修复后 JVM/Lint/APK 构建待 CI 验证。
- **2026-12-30｜校正内部正式验证版本编号** — 将误设的 0.3.0 更正为 0.1.0；0.1.0 空位由本轮正式填入，0.2.0 继续保留为空位标记；不对外发行。
- **2026-12-29｜完成历史归档迁移与索引校正** — 将 main 独有的 0.0.14/0.0.15 APK、SHA-256、完整源码快照、测试记录、归档指南和版本规范迁入现有工作区；补齐 0.0.14–0.0.16 版本总表、manifest、保险说明、源码导航与测试索引。0.0.16 快照清除 1,562 个 Gradle/build 生成文件，保留 118 个源码文件。归档资料已在目标工作区核对后，再清理 main 中对应归档内容；未触发 CI，未修改 Android 活动源码。
- **2026-12-30｜明确 0.0.21 与 0.1.0 的同版本关系** — 保留 0.0.21 原始 APK、源码和完整测试记录；说明 0.1.0 是同一功能版本的内部正式验证编号，仅调整 versionName/versionCode；同步版本规范、总表、两份测试记录及归档脚本。
- **2026-12-30｜版本关系复核** — 对照 0.0.21 与 0.1.0 的 Android Git tree，确认唯一源码文件差异为 `app/build.gradle.kts` 的 versionName/versionCode；两套 APK、SHA、源码快照与原始测试记录均分别保留。对应文档提交：`64ad8b214da9445e96a950ec64dc01c8b66b34c1`、`51fc5f319fb266dbd0f5faa542e6b0886f73fc32`。
- **2026-12-29｜归档 0.0.16 Redmi K80 实机反馈** — 用户安装 0.0.16 后反馈：板块错误、特定情况下 UI 消失、屏幕识别无法使用。已将原意及待补充的复现条件写入 `fixes/0.0.16_TEST_RECORD.md`，并同步 `fixes/README.md`、`release/INDEX.md`、`release/manifest.json` 与 `index/FILE-CATALOG.md`。将 0.0.16 实机状态明确标记为验收未通过；根因未确认，未声称修复，未触发构建；所有修改仅在指定工作区进行。
- **2026-12-29｜完成 Android-AI-Access 0.0.17 开发修改** — 基于 0.0.16 将 0.0.11 旧版大厅 AI 直聊面板恢复到大厅；恢复原生总开关关闭时的旧版说明文字并合并为单一提示；为反馈分享返回增加页面状态恢复；将屏幕识别入口改为控制中心内页，明确授权/首帧条件，并增加 AVC 软件解码与 JPEG 直采降级；补充 UI/生命周期回归测试及 API 29/34/36 顺序模拟器诊断。版本号 0.0.17 / versionCode 12。构建与多机型验证待执行；未在 main 上开发，未创建新分支。
- **2026-12-29｜修正 0.0.17 首轮测试编译错误** — 首轮构建确认应用主源码已完成 Kotlin 编译；唯一错误为新增测试直接调用 Activity 的 protected onActivityResult。已将回归测试改为反射触发回调，不改应用运行逻辑；等待下一轮构建验证。
- **2026-12-29｜修正 0.0.17 模拟器 CI 环境** — 首轮 Pixel 2 模拟器因 GitHub Linux runner 无硬件加速、且未启用 TCG 软件 CPU 仿真而无法启动；未进入 APK 安装和应用测试。已在模拟器任务设置 `ANDROID_I_WANT_MY_TCG=yes`、延长启动等待时间，并启用同一验证组的新任务自动取消旧任务，避免并行消耗。
- **2026-12-29｜归档 Android-AI-Access 0.0.17** — APK、SHA-256 与精确源码快照已归档；JVM tests 171,0,0,0、Lint 与构建通过；多机型模拟器矩阵 failure（Pixel 2 / Android 10 API 29; Pixel 6 / Android 14 API 34; Pixel 8 / Android 16 API 36）；Redmi K80 实机复测待执行。Run 52469294764。
- **2026-12-29｜修正 0.0.17 模拟器诊断脚本调用** — TCG 已使 Pixel 2/API29、Pixel 6/API34、Pixel 8/API36 模拟器全部启动；三套任务均在安装 APK 前因 emulator-runner 逐行执行 script、误将 APK_PATH 行末反斜杠作为命令而 exit 127。已改为独立 export 与 bash 调用，并同步测试记录、开发记录、manifest、版本索引及保险目录说明；待重跑应用诊断。

- **2026-12-31｜全仓审查并修复 0.0.22 联网搜索与验证/归档流程** — 增加 DuckDuckGo HTML/Lite 双入口回退、搜索解析和跨 OpenAI/Anthropic/Gemini 工具暴露测试；新增 API 35 真联网搜索 instrumentation；修正本地验证脚本指向已迁移的 Android 工程/分析桥路径；按维护者本轮授权替换唯一 0.0.22 APK、SHA-256 与源码快照。CI/模拟器与归档结果以本次 Run 和测试记录为准。
- **2026-12-29｜修正 0.0.17 模拟器 APK 路径传递** — emulator-runner 将 script 多行按单独 shell 命令执行，先前 export 变量无法跨行继承；已改为 action step 级 APK_PATH 环境变量，诊断脚本只保留单行 bash 调用。

- **2026-12-29｜创建 Android-AI-Access 0.0.18 修复版本** — 根据 0.0.17 Redmi K80 实测反馈，修复屏幕会话入口在总开关关闭时被隐藏的问题；诊断窗口补充整体运行与设备状态、日志长按复制保护及刷新控制；调整大厅运行状态、总开关颜色、反馈取消返回和原生可配置项展示。版本配置更新为 0.0.18 / versionCode 13；新增 UI/诊断回归测试与模拟器检查。同步 0.0.17 实机失败反馈和 0.0.18 开发/测试记录。尚未执行构建、Lint、自动化、模拟器或实机验证，未生成 APK/SHA/源码快照。
- **2026-12-31｜修正 0.0.22 联网搜索开关回归测试并切换实测流程** — Hall 的联网搜索文字标签与 Switch 已拆分，修正旧测试仍按 Switch.text 查找导致的 JVM 失败；Android 15 模拟器工作流改为仅手动触发，后续不随源码提交自动运行。提交：`fe45f51f0f8b736753ecf177138505aa42fca630`、`f6e539ad4731889684bd57ebce3de7c050432ad8`。新一轮构建待完成；APK 未归档、未实机验证。
- **2026-12-31｜提升 0.0.22 AI 权限效率与推理能力** — 在现有 AI 权限面板增加设备状态/原生只读/屏幕/蓝牙/TTS 持续授权；授权期间本机工具免逐次确认，关闭总开关或高权限模式会撤销，Android 系统授权与外部 MCP 确认保留。支持推理的模型默认最高可用思考档，强化 Agent 任务规划、工具结果核验、失败恢复与依赖执行；工具循环 3→8 轮、调用上限 6→12；联网搜索开关宽度 64→80dp。参考 OpenAI Agents guardrails 与 MagicPhone/Gotcha/OpenRing Android Agent 模式，未移植其独立框架。新增授权撤销/深度默认单测；源码提交 c514c835、0baf40d7、7f5e9224、cb42de67、a6f4da19、8ae1ee4a、6ec4e2e0、2d852cda、34635fe4、0716e394、8835a1bc、312f518e、664337ba、7c0d38cf、f288f8f0、22495d89、96852253、382c162d、6575b580、00e84951、4612afe2、ffc71cb4、48e4233e。新增 context 权限状态和 Android 数据策略测试，调整大厅运行状态说明，BLE 面板入口也遵循 AI 蓝牙持续授权。CI 与 APK 尚未运行；0.0.22 唯一归档保持不变，未创建 0.0.23。

- **2026-12-29｜创建并修正 Android-AI-Access 0.0.19** — 基于 0.0.18 精确源码快照，精简大厅状态、原生关闭态、前置并扩大全屏开关；屏幕采集无首帧 3 秒后切换直接 JPEG，并加入系统进程退出原因诊断。首轮 Run 52513383445 的桥接与版本检查通过，Kotlin 编译发现两处新增诊断代码错误（nullable processName、MediaProjection 回调 Context 接收者），已修正；该轮未生成 APK。同步测试记录与大厅整体状态文案；修复后待下一轮单次验证。

- **2026-12-29｜归档 0.0.18 Redmi K80 实机复测反馈** — 记录界面内容仍有错误、屏幕识别仍不可用；补入屏幕采集/H.264 报告启动成功后约 4.6 秒再次出现应用进程启动的日志时间线，并明确退出原因未知。同步测试记录、版本索引与 manifest；核实模拟器矩阵已结束但三项均失败（Pixel 2/6 UI 层级读取超时，Pixel 8 脚本退出码 1）。未修改应用源码、APK、源码快照或目录结构，未触发 CI；归档内容提交：`6662e43cd6690dfc2bf61c9999222bdfc44fbb28`。

- **2026-12-29｜归档 Android-AI-Access 0.0.18** — APK/SHA-256 与精确源码快照已归档；桥接 9 项、JVM 176 项、Lint 通过；模拟器矩阵归档时进行中，Redmi K80 实机验收待执行。Run 52502313052。

- **2026-12-31｜对话口吻专项修正** — 参考 Claude、ChatGPT Friendly/Candid/Efficient、Droy Companion Chat 的表达设计，重点减少客服腔、报告腔、复述、无必要列表和机械追问；加入中文正反例测试，调整新聊天开场。只改表达，不改推理、权限或工具预算；CI 待验证，0.0.22 归档不动。

- **2026-12-30｜0.0.20 二次代码审查补强** — 修正 JPEG 降级与 H.264 解码器共用 ImageReader Surface 的潜在 BufferQueue 多生产者冲突；改为独立 ImageReader，并屏蔽旧解码迟到帧。修正归档流程对已存在 0.0.20 开发索引行的错误拒绝，确保成功构建后替换为正式归档信息；仍待 CI 与实机验证。
- **2026-12-30｜构建并归档 Android-AI-Access 0.0.20** — GitHub Actions Run 52654526530；桥接工具 9 项、JVM 178 项测试通过，Lint 与 Debug APK 构建通过；模拟器矩阵 pending；APK/SHA-256/精确源码快照已归档并核验路径、tree SHA、文件数与二进制大小；Redmi K80 实机待测。
- **2026-12-30｜补录 0.0.20 Redmi K80 实机界面反馈** — 用户反馈界面仍有一些优化问题；因未提供具体页面/复现步骤，仅按原意记录。同步测试记录、版本总表、manifest 与缺陷索引；既有 APK、SHA-256 和精确源码快照保持不变，未触发构建。
- **2026-12-30｜完成 Android-AI-Access 0.0.21 CI 与归档** — Run 52723469199；桥接 9 项、JVM 196 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。
- **2026-12-30｜整理仓库剩余文档与日志** — main 与现有工作分支的 `WORK-LOG.md` 均整理为最近 20 条，较早记录原文迁入 2026 年历史日志；按工作分支当前源码更新 main 的 `index/IMPLEMENTATION_STATUS.md`，明确 0.0.20 已归档 APK/源码快照与当前 RGBA 修正源码不一致，屏幕识别修复仍未实测确认；在 `index/AGENTS.md` 与 `AI-START-HERE.md` 增加已归档版本不可覆盖、重建必须提升 versionName/versionCode 的规则。补记提交：`b4e3a88b2759ad3783532a9eb7bbcb63b98b7bb2`（修复文档死链）、`c08fb8bd6410c1cee58da169ade6c84defefedb0`（更新快速查找与文件目录）、`ad2c0b24108ec9c62b60e400e97f8f9f00270670`（合并 0.0.20 开发记录）、`dd76b4b7c421883b4540d6ddf10840bd7fa9beae`（main 移出重复版本索引）、`7176c50c47287db9b78288618ad158fc930a29d9`（main 移出已合并开发记录）、`010e446d22e08ee0da262e60e74c18e6b632f09f`（main 移出测试记录）、`71cd821afd8134833d87aac217cf2861fb27f3b3`（同步文件目录）。未修改应用源码、APK、源码快照或分支结构；未运行测试、未触发构建/CI。

- **2026-12-31｜全仓审查并修复 0.0.22 联网搜索与验证/归档流程** — 增加 DuckDuckGo HTML/Lite 双入口回退、搜索解析和跨 OpenAI/Anthropic/Gemini 工具暴露测试；新增 API 35 真联网搜索 instrumentation；修正本地验证脚本指向已迁移的 Android 工程/分析桥路径；按维护者本轮授权替换唯一 0.0.22 APK、SHA-256 与源码快照。CI/模拟器与归档结果以本次 Run 和测试记录为准。
- **2026-12-30｜纠正版本编号并完成 0.0.21 同版本 UI 修复** — 按维护者要求保持 versionName=0.0.21 / versionCode 16；原生总开关关闭态仅显示提示文本、全屏按钮简化、外部设置返回恢复页面、应用信息直达系统应用详情。补充回归测试；CI 将仅产出临时 Artifact，禁用归档以保护既有 0.0.21 APK/SHA/源码快照。
- **2027-01-01｜建立 0.2.0 内部正式验证版** — 按 0.0.21→0.1.0 相同方式，以 0.0.22 为唯一功能基线，仅提升 versionName/versionCode 至 0.2.0/19；原测试 APK、SHA-256、源码快照和记录保留；独立 CI 与归档待执行。

- **2026-12-30｜完成 Android-AI-Access 0.0.22 CI 与归档** — Run 52757839764；桥接 9 项、JVM 202 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。
- **2026-12-30｜开始 Android-AI-Access 0.0.22 开发** — 基于 0.0.21 功能基线，在现有 integration 工作区增加跨服务商联网搜索工具、默认关闭的联网搜索开关、有限网页读取、来源链接与安全回归测试；CI 尚未运行，未覆盖 0.0.21/0.1.0 归档。
- **2026-12-30｜完成 Android-AI-Access 0.1.0 CI 与归档** — Run 52745252544；桥接 9 项、JVM 197 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。
- **2026-12-30｜完成 Android-AI-Access 0.0.21 CI 与归档** — Run 52732819302；桥接 9 项、JVM 197 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。

- **2026-12-30｜纠正 AA 版本身份** — 统一 AI 接入管理总面板归入 0.0.22（versionCode 18）；按维护者授权重新构建并替换原 0.0.22 APK、SHA-256 与源码快照，清除误标版本记录。

- **2027-01-01｜配置公开发行签名入口** — 在现有 `integration/repository-cleanup-2026-12-26` 工作分支为 Gradle `release` 构建接入 GitHub Actions Secrets，并新增仅由 `v[1-9]*` 标签触发的签名构建工作流；内部 Debug 构建与既有归档流程不使用正式密钥。工作流只上传短期 Actions Artifact，不创建 Release、不公开分发、不改写任何版本归档。配置提交跳过 CI；未执行构建、未触发 CI、未发布 APK。

- **2026-12-30｜完成 Android-AI-Access 0.0.22 CI 与归档** — Run 52922958875；桥接 9 项、JVM 204 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。
