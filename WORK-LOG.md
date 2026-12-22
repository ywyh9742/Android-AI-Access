- **2026-12-22｜重排正式版/测试版登记并归位版本证据** — `release/INDEX.md` 改为正式版、测试版双栏登记：Build #12 单列为历史正式版待核实；#14/#18/#21/#70/#138/#166/#187/#237 逐条归入测试版，下载入口与验收状态放在对应 Build 行；#248–#263 Release-only 维护附件仍独立放在维护构建章节，不混入应用版本。未删除历史记录或文件。
- **2026-12-22｜修复 APK 发布闭环中的摘要变量缺失并加强远端归档验收** — 复核发布脚本发现 `set -u` 模式下使用了尚未赋值的 `APK_SHA256`，会使 Release 创建阶段提前失败；现从实际 APK 计算摘要，并与 pipeline 写入的 `BUILD-INFO.txt` 摘要比对后才允许发布。同步修正镜像 manifest：Release 下载地址指向该 Build 专属 Release asset，备用地址采用 GitHub `/raw/` 入口；镜像 push 后重新 fetch 目标分支，核对远端 APK 与 manifest SHA-256 一致才返回成功。仅改 `config/.buildkite/publish-github-release.sh`、`config/.buildkite/mirror-github-release-apk.sh`；未改 Android 源码、APK 或功能。Buildkite #351 已触发，当前状态 pending；完整发布—镜像闭环仍须等待该构建完成并检查 Release asset、`insurance/` 文件和 manifest。


- **2026-12-22｜统一 APK 下载入口并补齐维护构建索引** — 用户实测 Build #237 的 GitHub `/raw/` 下载入口可用，旧 `raw.githubusercontent.com` 在其设备返回 404；将六个已归档 APK 的固定下载链接统一改为 `github.com/.../raw/<archive-commit>/insurance/...`，同步更新各 APK manifest、Release 索引、修复版本入口与 Build #70 实机记录。复核 Release API，补入此前漏登记的 Build #257 独立 APK asset（asset 918935988，67,642,988 bytes，SHA-256 `1a2ca5e74585aadc38873fde2fff72a24838879dbd01c1d936c4327d1d5fbab3`）；维护构建范围统一为 #248–#263，均与已归档应用版本分开。Build #237 新格式由用户实测，其余五条尚未逐条实测。未改 Android 源码、APK 二进制或功能；未删除文件。Buildkite #329 status 为 success，但没有对应的新 Release/insurance APK；发布—镜像闭环仍待实际 Buildkite APK 流程验证。
# 持续工作日志

> 只记实际仓库工作；每项一条、简短可核验。保留最近 20 条，更早记录按年份归档到 `index/history/work-logs/`，不删除历史。

格式：`日期｜任务 — 改动路径；验证结果；待办/风险；commit SHA`。未执行的验证明确写“未执行”；无改动写“无”。

较早记录已按年度转存：[2026 历史工作日志](index/history/work-logs/2026.md)。

## 最近记录

- **2026-12-22｜全仓库文件索引与 APK 发布链路整理** — 核对当前分支完整 Git tree（468 项，未截断）及 GitHub Release API。发现 #237 已归档，但共享 tag v0.2.5-test 会被覆盖：核验时先指向 #235，随后又变为 #244（asset 918901477，SHA-256 535b1489...）。#244 来自只修改文档索引的提交 07a9fd78，说明文档提交也触发了 Android 构建；根因包括共享 tag 复用、镜像命令单美元变量提前展开，以及镜像脚本从旧 checkout 直接 push 时可能遇到并发 non-fast-forward；旧 Buildkite job 日志未取得，后两项为基于配置和缺失归档结果的原因分析，精确报错待核实。修正发布脚本为每个 Build 使用独立 tag/附件名，核对 Build/commit/size/SHA-256，禁止替换已存在附件；pipeline 镜像改用对应唯一 tag，并增加路径过滤：纯文档提交跳过 Android 构建和 APK 发布；镜像脚本增加 fetch/rebase/五次 push 重试，解决并发构建向同一分支提交时的潜在 non-fast-forward；路径过滤无法读取 commit diff 时会 fail-safe 执行完整构建，不会误跳过代码变更。整理 APK 总表、Release 索引、机器清单、Build #70/#187 来源查询记录、修复版本导航、主导航、文件目录和实现状态；六个 APK 下载链接全部固定到各自归档 commit SHA，避免分支更新或改名影响直链；将 Build #248–#256、#258–#263 十五个维护提交触发的 Release-only APK 单独登记（未镜像到 insurance，不计入应用版本），明确 #244 Release-only 与 #237 Raw archive 的区别。未删除任何历史文件；较早 14 条工作记录已完整转存至年度日志。未改 Android 应用源码、UI、功能或 APK 字节。更新后的发布/镜像脚本和 docs-only 过滤尚未由后续 Buildkite run 验证；未做手机浏览器下载/安装测试。

  关键提交：发布脚本 1d44ed49eeb623c63a403ec67298bec0091cf390；镜像脚本 ad02f9a263e2bfb72c2be594d38fe28d557aafcf；Buildkite pipeline 70406ecdc6cfa1a5a8a18b05c27423d400d45664；APK 目录说明 e1381f31b56736c322c93e338015cef8c6d784d7；Release 总索引 d11e8ba111f282a7844f2ddfa62d7a97e11f8e5e；机器清单 c17df09ed03d9593c7de482f4cdbe84f39a5aa7e；实现状态 356b05dc809424daf04409d72437e05f9ab117d8；Build #21 manifest 746232d3503ba44199f8ebdbf1600a123e3c7b19；Build #70 manifest 5dbb10ae8dfd85b46cafb3aa462a0fe94ac8a909；Build #138 manifest 768afb9b8112e2cf0c9813c7ea48a719914200a6；Build #166 manifest 5379b727c7847e5cef5f60575a0b84d764fcf0a7；Build #187 manifest a1a850c3c1c68301a08043d39ceac1f7b0dfdcb6；Build #237 manifest 595b53e45e2fc2f66e063e5b9da4a4fbbe308dc7；Build #70 field report cd597df8fd0c1fc3b44ee5269c92d180d9742570；repair index 37e5009c83f67b199553357527589f08ed314736；annual log archive 2625e25136325c603ac64e29efce5bc2f8e27e8b。

- **2026-12-22｜排查 APK 页面无法预览/下载并修正交付入口** — 根因：Build #187 APK 已在 Git tree 且 SHA-256 已核验；用户打开 GitHub `blob` 页面，约 64 MB APK 超出网页预览能力，显示无法展示；此前目录链接容易导向预览页，且 #187 尚无 Release 附件。更新 `insurance/README.md`、`release/INDEX.md`、`release/README.md`、`index/IMPLEMENTATION_STATUS.md`：将 Raw 直链设为 #187 当前下载入口，增加 GitHub Releases 长期总入口，明确 Release 附件首选、Raw 备用、禁止只提供 blob 页，并把后续归档验收条件扩展为可下载与摘要一致。仅改文档；未改 Android 源码、APK、CI pipeline 或构建逻辑；未执行真实手机浏览器下载/安装验证。

- **2026-12-22｜完成历史 APK #70/#138/#187 批量归档** — Buildkite #220 Passed（29 秒）；归档脚本核验 #70 原始 APK 三方 SHA-256 后提交 `insurance/Build-070-app-debug.apk`（67,610,240 bytes，SHA-256 `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`），再镜像既有 Release #138 至 `insurance/Build-138-app-debug.apk`（67,626,608 bytes，SHA-256 `35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`）；两次 Git push 均成功。与此前 #187 一并核对后，三个 APK 均存在于当前分支 Git tree，manifest 均为 archived。仅归档自动化和记录文件更新；未改 Android 应用源码、UI、功能或 APK 内容，未重新编译/安装。Buildkite：`https://buildkite.com/ywyh9742/android-ai-access/builds/220`。

- **2026-12-22｜Buildkite #216 成功归档 #187 原始 APK** — Build #216（22 秒，Passed）运行归档专用早退流程，未执行 Docker/Gradle；下载并通过 APK、SHA256SUMS、BUILD-INFO 三方 SHA-256 校验，确认文件大小 67,642,988 bytes、摘要 `d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f`。提交 `e4c59dc9` 已推送至 `feature/0.2.5-ui-permissions-chat`，新增 `insurance/Build-187-app-debug.apk` 并更新 manifest。#70 与 #138 APK 本体仍缺失，尚未完成三件套归档。未改 Android 软件源码、UI、功能或 APK 内容。

- **2026-12-22｜定位并修正 Build #187 摘要元数据** — Buildkite #212 仅执行归档诊断，未运行 Docker/Gradle。下载 APK、SHA256SUMS、BUILD-INFO 三者的 SHA-256 完全一致：`d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f`（67,610,240 bytes）；归档脚本原配置值只有 63 位，漏记首位 `d`，因此触发了正确的安全拒绝。已修正 CI 归档脚本与 #187 manifest 的来源摘要；APK 尚未提交归档，状态仍为 pending。未修改 Android 软件源码、UI、功能或 APK，未删除/覆盖任何文件。Build #212：`https://buildkite.com/ywyh9742/android-ai-access/builds/212`。

- **2026-12-22｜Buildkite #211 历史 APK 归档验证** — 已确认两项 Build 级环境变量成功传入，归档专用早退生效，未运行 Docker/Gradle。Build #70 原始 APK 下载并通过三方 SHA-256 校验（67,610,240 bytes，摘要 `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`）；随后 Build #187 校验失败，脚本安全中止，未提交任何归档文件，#138 Release 镜像步骤因此尚未执行。更新归档脚本，失败时打印下载文件、配置值、SHA256SUMS 与 BUILD-INFO 四项摘要以定位差异。未改 Android 软件源码、功能或 APK；未删除/覆盖文件。Build #211：`https://buildkite.com/ywyh9742/android-ai-access/builds/211`；脚本诊断更新 commit：`ba8c197ca444a1dd82bbd2eacc5e0aac7dda5324`。

- **2026-12-22｜修复 Buildkite 归档参数插值** — Build #210 的 job command 将归档变量提前插值为空，导致归档早退逻辑未触发。依据 Buildkite 动态 pipeline 插值规则，对 `config/.buildkite/pipeline.yml` 中归档/镜像变量引用使用 `$$` 延迟到 job shell 运行时展开；提交 `05850a2713989a9b13491051625f24230e9fd65d`。仅改 CI YAML，不改 Android 源码、测试、功能或 APK。已回读确认转义文本保存；尚未由新 Build 验证，三个历史 APK 尚未完成归档。

- **2026-12-22｜完善 APK 自动上传/归档操作索引** — 更新 `AI-START-HERE.md`、`index/README.md`、`index/FILE-CATALOG.md`、`release/INDEX.md`、`release/README.md`、`insurance/README.md`、`index/IMPLEMENTATION_STATUS.md`：明确日常推送后由 Buildkite 自动发布测试 Release 并镜像 APK 到 `insurance/`；补充手动历史补档入口、Secret 用途、校验与完成标准，并纠正 #187 已归档状态。仅更新索引/说明；未改 Android 源码、APK、构建配置或上传凭据，未触发构建。分支：`feature/0.2.5-ui-permissions-chat`。

- **2026-12-22｜建立历史 APK 无重编译归档入口并接入 0.2.5 后续自动归档** — 新增 `config/.buildkite/archive-buildkite-apks.sh`，支持按 Build 编号下载 Buildkite 原始 APK、BUILD-INFO 与 SHA256SUMS，核验三方 SHA-256 后写入 `insurance/` 并更新 manifest；`config/.buildkite/pipeline.yml` 增加 `ARCHIVE_EXISTING_BUILDKITE_BUILDS` 早退入口，并将 0.2.5 开发分支纳入后续成功构建的自动 Release/镜像条件；更新 `insurance/README.md`。本次仅提交脚本、流水线配置和文档；未执行归档任务、未下载或提交 APK 二进制、未安装 APK。历史归档待用户在 Buildkite 配置 `ARTIFACTS_READ_TOKEN`（`read_artifacts`）后手动运行一次；同一归档入口现可通过 `ARCHIVE_EXISTING_RELEASE_TAG=v0.2.3-test` 同时镜像 #138。

- **2026-12-22｜补充 APK 自动发布与转存优先规则** — 更新 `index/IMPLEMENTATION_STATUS.md`、`release/INDEX.md`、`insurance/README.md`：明确历史 Buildkite #138 已由流水线自动发布 APK 及校验附件到 GitHub Release（#119 亦有自动发布记录）；处理 #187 等新构建时，先检查并复用现有自动发布/转存流程，不得未经核查就要求用户手动下载上传。区分 Buildkite Artifact、GitHub Release asset 与 Git tree 普通文件；未改代码、未触发 CI、未上传或删除二进制。

- **2026-12-22｜整理 0.2.5 / Buildkite #187 安装包归档记录** — 新建 `insurance/Build-187-manifest.json` 与 `release/next-version/Build-187-app-debug.apk.link.json`；更新 `insurance/README.md`、`release/INDEX.md`、`release/README.md`、`release/manifest.json`，登记版本 `0.2.5 / versionCode=8`、来源提交、Buildkite job/artifact ID、Artifact 入口及目标路径 `insurance/Build-187-app-debug.apk`。Buildkite #187 CI Passed，APK Artifact 页面显示 64.5 MB；本会话下载 Artifact 字节失败，因此 APK 本体尚未写入 Git tree，精确字节数、独立 SHA-256 与 Git blob SHA 留空，状态明确标为 mirror pending。未创建 Release、未触发 CI、未删除或覆盖任何文件。

- **2026-12-22｜0.2.5 候选通过 CI** — Buildkite #187（提交 `92660c3390a3655ea8e76cc92121ae3cf15daa91`）Passed，耗时 4m07s；Python 分析桥单测、Android `testDebugUnitTest`、`lintDebug`、`assembleDebug` 全部通过。Buildkite 已上传 `app-debug.apk`（64.5 MB）、`SHA256SUMS`、`BUILD-INFO.txt` 及测试/Lint 报告。APK 尚未下载并独立核验 SHA-256，也未进行 Redmi K80 实机安装验收；因此为 CI 通过的 0.2.5 测试候选，不等于正式发布。Buildkite：`https://buildkite.com/ywyh9742/android-ai-access/builds/187`。

- **2026-12-22｜修复 0.2.5 未知副作用后的计划派发** — Buildkite #186 的 123 项 Android 单测中，`unknownSideEffectOutcomeStopsUnrelatedPlanBranches` 失败：计划执行器把同一就绪波次整体交给批处理器，首个控制任务结果未知后，后续未派发任务被记为取消结果而非计划阻断。改为逐个派发就绪任务，遇到 `outcomeUnknown` 立即停止并将所有未派发任务登记为阻断；未修改测试断言。Build #186 仍为失败；修复后 CI 尚未运行。提交：`92660c3390a3655ea8e76cc92121ae3cf15daa91`。

- **2026-12-22｜修正 0.2.5 材质描述测试断言** — Buildkite #182 已执行 123 个 Android 单元测试，其中仅 `everyThemeExplainsItsRestoredBuild18MaterialTreatment` 失败；根因是测试断言使用“陶土暖调”，而 `FaarAppearance.styleDescription()` 的实际文案为“暖陶渐层”。仅修正 `FaarAppearanceStyleTest.kt` 的断言，不改生产代码；待重新运行 CI 验证。

- **2026-12-22｜按 Build #18 UI 基准制作 0.2.4 测试候选** — 在 `fix/android-theme-resource-linking` 上恢复 Build #18 的统一视觉系统（统一画布/卡片/16dp 圆角，仅保留强调色差异），背景色轻微柔化，卡片描边降为低对比细线；保留文本对比度保护并补充默认主题、文字可读性和描边测试。应用版本升至 `0.2.4`（`versionCode=7`）；Buildkite 成功后自动发布 `v0.2.4-test` 并镜像 APK 到 `insurance/`。CI 尚待本次提交触发；未进行实机验收。

- **2026-12-22｜建立 APK 普通文件无重编译镜像通道** — 沿用 `insurance/Build-<编号>-app-debug.apk` 与同目录 manifest 约定；新增 `config/.buildkite/mirror-github-release-apk.sh`，下载已有 Release APK 并校验 BUILD-INFO/SHA256SUMS 后提交到保险目录；Buildkite pipeline 增加 `MIRROR_EXISTING_RELEASE_TAG` 分支，在 Docker/Gradle 之前退出，不重新编译。登记 Build #138 目标路径与 pending 状态，更新 `insurance/README.md`、`insurance/Build-138-manifest.json`、release manifest、发布索引和文件目录。当前会话无法直接读取私有 Release 二进制，因此 APK 本体尚未入 Git tree；需在 Buildkite 手动触发镜像分支。未修改 APK、Android 源码或版本号；所有提交使用 `[skip ci]`，未触发构建或测试。

- **2026-12-22｜核对 GitHub Release 并纠正最新构建记录** — GitHub Release API 确认 `v0.2.3-test` 当前 APK 为 Buildkite #138；核对流水线发现其在构建成功后已自动执行 `publish-github-release.sh`，上传 APK 与校验附件（commit `d68e848`），大小 67,626,608 bytes，SHA-256 `35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`；APK、BUILD-INFO.txt、SHA256SUMS 均已作为 Release assets 上传。同步更新 manifest、发布索引、README 与实现状态；明确 Release asset 不等于 Git tree 内普通文件。未改 APK、Android 工程或构建流水线；文档提交使用 `[skip ci]`，未执行 Android 测试。

- **2026-12-21｜修复 Build #70 实机反馈并启动 0.2.3 测试构建** — 修改 Android Manifest/应用标题、OLED 默认主题、圆角裁切、首页运行状态面板、更多权限与 AI 操作权限二级页、屏幕采集启动/解码诊断、Provider 模型目录 30 分钟缓存；版本升至 0.2.3（versionCode 5）。Buildkite #96 对应代码提交 2d620b7dbc4a0edb37f30af1bb6aa009055c6165，已失败（3 分 22 秒）；本地构建/单测/Lint 与实机复测未执行。该条当时按逐项添加理解；用户随后明确纠正为添加提供商时一次性导入完整模型目录，当前实现与文档均以后一语义为准。代码提交：5fb7624f53d3b25ec2605898909bf66b2035405e。

- **2026-12-21｜归档 Build #70 实机反馈与安装包定位地址** — 新增 `fixes/DEVICE-FIELD-TEST-2026-12-21.md`；更新 `release/INDEX.md`、`release/README.md`、Build #70 Artifact/保险记录及索引。验证：用户实测确认可打开、未观察到闪退；449 项 Git tree 未截断；JSON/路径/索引已随提交核对。APK 二进制镜像与本地 SHA-256 复算仍待完成。归档内容提交：`6a0d33348a679c7626cc4ba3d13cebddef4e05fd`。

- **2026-12-21｜归档 Buildkite #70 成功测试构建** — 更新 `release/INDEX.md`、`release/README.md`、`release/manifest.json`、源码归档导航、`index/FILE-CATALOG.md`；新增 Build #70 Artifact 来源记录、保险清单及 100 文件精确 Android 源码快照。验证：Buildkite #70 页面显示 Passed（3m 44s），Python/Android 单测、Lint、Debug APK 组装流水线完成；来源提交与 100 个 Git blob/文件模式核对。APK 二进制尚未下载镜像，实机安装/启动未执行。 归档内容提交：`864f354928fabc44199a3c7af561da76a235abcd`。
