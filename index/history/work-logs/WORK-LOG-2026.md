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
