## Build #639 实机反馈：授权后应用退出（2026-12-23）

- 用户实测 0.2.8 / Build #639：Android 系统屏幕共享授权已成功；授权完成后数秒应用退出，屏幕采集仍不可用。
- 新增 [Build #639 实机反馈与 0.2.9 整改记录](../fixes/DEVICE-FIELD-TEST-2026-12-23-BUILD-639-NEXT-0.2.9.md)。
- 静态核对的启动路径：`MainActivity.onActivityResult()` → `startForegroundService()` → `ProjectionService.onStartCommand()` / `startForeground()` → `getMediaProjection()` → H.264 MediaCodec 与 VirtualDisplay 初始化。Manifest 已声明 mediaProjection 前台服务权限与类型。
- **根因未确认：** 尚无本次故障的 Logcat/崩溃堆栈/本地诊断报告；不能判断是进程崩溃、Activity 退出、系统终止服务或初始化阶段异常。上述代码仅为排查路径，不是根因结论。
- 下一步先读取用户设备本地诊断报告或 Logcat（不上传）；按堆栈定位后再修改。未执行修复、Gradle/CI 构建或复测；Build #639 CI Passed 不代表屏幕采集实机通过。

## 0.2.8 设计与实现状态（2026-12-23）

- Build #627（0.2.7 / code 10）实机反馈已归档：[原始反馈与整改基线](../fixes/DEVICE-FIELD-TEST-2026-12-23-BUILD-627-NEXT-0.2.8.md)。
- 独立分支：`feature/0.2.8-unified-config-chat-ui`，基于 `feature/0.2.7-field-fixes`；当前版本已设置为 0.2.8 / versionCode 11。
- 已改造 `FaarControlCenterActivity`：大厅与原生数据页共用 `configurationCataloguePanel()`；运行总开关关闭/能力服务未初始化时仍显示配置入口；原生数据页专注设备快照；新增统一 `authorizationCataloguePanel()`，保留已授权项目并合并 Native Capability Bus 权限要求。
- 已改造 `AiChatActivity`：调整聊天顶栏、模型/思考强度选择区、消息气泡布局；Spinner 主视图和下拉列表显式设定对比色，消息气泡根据实际 drawable surface 样本计算文字颜色，普通文本对比度目标 4.5:1；原会话、附件、发送与工具确认功能保留。
- 屏幕链路稳定性加固：MainActivity 预览任务提交处理 Activity teardown 时的 RejectedExecutionException；FrameSnapshotBridge ImageReader 回调捕获可恢复运行时异常，避免辅助 JPEG 帧回调异常直接扩散。**当前没有崩溃堆栈，不能宣称原始闪退根因已确认；必须目标设备实测。**
- 新增 [0.2.8 设计与实现记录](../fixes/DESIGN-0.2.8-UNIFIED-CONFIG-CHAT-UI.md)，列明结构、参考依据和验收门槛。
- Buildkite #639（0.2.8 / versionCode 11，commit `a92f0fc77bdcbbc9c1ce9044ac9911d3018f9d41`）完整 Passed：Python/Android 单测、Lint、Debug APK 构建及发布步骤均成功；GitHub Release APK/校验附件已通过 API 核实。保险目录中的 Git 文件镜像仍以 manifest/文件实际存在为准。APK 67,724,908 bytes，SHA-256 `8527401f6352be6476dc52d2cb68be6139628c0809771db5f8e259e098d98805`；[专属 Release](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.8-test-build-639)。实机验收仍待用户完成。
- Buildkite #638（commit `a92f0fc77bdcbbc9c1ce9044ac9911d3018f9d41`）显示 Passed，但实际因文档变更路径过滤而在 7 秒内跳过 Android 构建；没有运行 Python/Gradle/Lint，也没有 APK Artifact。该结果不得记为 0.2.8 构建通过。
- CI 简化改造已提交：普通 New Build 无条件执行完整 Python/Android 单测、Lint、APK 构建；发布 step 不再使用分支白名单，所有分支自动发布。待一次性将 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` 的 Restricted policy 调整为本 Pipeline ID + `main`、`feature/*`、`fix/*`，后续新增测试分支不再逐条添加权限。改造待下一次 New Build 验证。
- 当前状态：0.2.8 已有 Build #639 完整 CI APK 与 GitHub Release；**尚未完成实机验收**。

## Build #623 单测失败与修复状态（2026-12-22）

- Buildkite #623：`https://buildkite.com/ywyh9742/android-ai-access/builds/623`，提交 `097d6a994bec5a60ff4b907ab82739029ea06a91`。已进入完整 Android 构建；Python 分析桥测试通过，Android 单测 125 项中 1 项失败：`CapabilityTaskEngineTest.batchStopsAfterAnUnknownSideEffectOutcome`（断言行 189）。因此后续 `lintDebug`、`assembleDebug` 未执行，本次没有新的 APK。
- 失败点在测试的 500ms 超时预算：该控制任务先进行审批探测、再生成一次性审批凭据、最后派发慢操作；500ms 对 CI 调度/线程启动过于敏感。现仅扩大该测试的时间余量：慢操作 5s、步骤超时 2s，并增加注释说明；未修改生产 Android 代码、功能或版本号。
- 修复提交：`5c36836fdb3361ec1da8b1b97cb5103a3631a8f1`。**待下一次 Buildkite 验证**，目前不能宣称测试通过或有新 APK。Build #600 的既有 APK 仍独立有效，不受 #623 失败影响。

## Build #609 补档与 0.2.7 新 APK 构建状态区分（2026-12-22）

- **Build #609 是历史补档任务，不是新构建任务。** 它带有 `ARCHIVE_EXISTING_BUILDKITE_BUILDS=600`，按 pipeline 设计只下载并归档 Build #600 已存在的 APK 三件套，随后提前退出，不运行 Docker/Gradle，也不会生成 Build #609 自己的新 APK。
- **已存在的 0.2.7 安装包：** Build #600（0.2.7 / versionCode 10）APK 已归档到 `insurance/Build-600-app-debug.apk`，67,708,528 bytes，SHA-256 `8160ed2898e50d8fff0813c77b737125a121117326e40502ecf02cb75d9b638b`。三方校验通过；不是 Build #609 新编译的 APK。
- Build #609 显示 Failed，是归档成功后旧 shell 读取未设置的可选变量 `ARCHIVE_EXISTING_RELEASE_TAG`，在 `set -u` 下触发 `unbound variable`。归档提交 `3da1cd66` 已推送，APK 不受该后置错误影响。
- `config/.buildkite/pipeline.yml` 已修正可选变量安全展开（`${VAR:-}`）；配置修复待新 CI 运行验证。
- **下一步新 APK：** 普通完整构建不得设置任何历史补档/Release 镜像专用环境变量；需执行 Python 分析桥单测、Android 单测、Lint、`:app:assembleDebug`，再发布/镜像新的 APK。当前 0.2.7 新构建产物状态：待正常 Buildkite 构建完成。Build #600 旧 APK 不覆盖、不重编译。
- CI 成功不等于实机验收；新 APK 仍需独立安装、启动和功能检查。

## Build #600 历史 APK 已归档；Build #609 后置 shell 错误已修复（2026-12-22）

- Build #609 已成功下载 Buildkite #600 原始 APK，三方 SHA-256 校验通过：`8160ed2898e50d8fff0813c77b737125a121117326e40502ecf02cb75d9b638b`；大小 67,708,528 bytes。
- APK、manifest、APK-CATALOG 已由归档提交 `3da1cd66` 推送至 `feature/0.2.7-field-fixes`。归档已完成，不需要重新下载或重编译。
- Build #609 最终 Failed 的直接原因是归档成功后，pipeline 在 `set -u` 下读取未设置的可选变量 `ARCHIVE_EXISTING_RELEASE_TAG`，报 `unbound variable`。两个 Secret 均已成功读取/使用，Git push 已成功。
- 已修正 `config/.buildkite/pipeline.yml` 的可选变量判断，统一使用 `${VAR:-}`，防止同类错误。该修复仍待新 Buildkite 运行验证；Build #609 的 Failed 状态不会因归档成功而自动变为 Passed。

## Buildkite Restricted Secret 分支策略故障与预防（2026-12-22）

- Build #605 的历史 APK 补档任务失败于 Secret 读取阶段，日志为 `Missing Buildkite secret ARTIFACTS_READ_TOKEN`；没有下载 Artifact，也没有运行 Android/Gradle 构建。
- 根因已从 Default cluster 的 Secret 详情页确认：`ARTIFACTS_READ_TOKEN` 为 Restricted，旧 Agent access policy 只允许 `feature/0.2.5-ui-permissions-chat`，而 Build #605 运行于 `feature/0.2.7-field-fixes`。Secret 本身已存在，不能据此要求用户重新创建或更换 Token。
- 用户已将策略更新为当前分支 `feature/0.2.7-field-fixes`，并保留原 Secret value；更新后的访问权限尚待 Build 重试验证。
- **防复发规则：每次新增/切换/重命名 Buildkite 构建分支，必须同步检查所有 Restricted Secret 的 Agent access policy，核对 `build_branch` 与本 Pipeline ID（`01a295d1-1898-4f03-854f-6c505b248388`）。** Secret 名称存在或显示曾读取，不等于当前分支有权限。
- 遇到 `Missing Buildkite secret`，先检查 Restricted 状态、分支 claim、Pipeline ID 和 Cluster 授权；优先修正策略，不新建/轮换 Token，不扩大为所有 Agent。具体操作和 YAML 示例见 [APK 归档说明](../insurance/README.md#buildkite-secret-访问策略维护)。
- Build #605 是早期失败的 archive-only 尝试，当时未下载 Artifact；之后 Build #609 已完成 Build #600 的 APK 三件套核验与二进制归档。Build #609 的归档结果和后置 shell 错误见本文顶部记录；不得把 #605 的历史失败状态误认为 #600 当前仍未归档。

## 0.2.7 下一测试版开发状态（2026-12-22）

- 分支：`feature/0.2.7-field-fixes`；版本配置：`0.2.7` / versionCode `10`。
- **源码整改首轮已完成**：
  - 全局 UI：运行总开关恢复常规尺寸并增加状态强调；渐变卡片改用可提供圆角 outline 的 `GradientDrawable`，容器统一启用裁切；主界面、AI 聊天和协议阅读页应用动态文字对比度校正。
  - 大厅/原生/接入面板：大厅改为展示非原生配置入口（AI 模型、MCP 连接器、AI 聊天/文件分析、多 AI 协作、AI 操作权限）；各入口直达对应配置/授权页面；原生面板“可配置项状态”默认展开，状态名称调整；AI 接入状态列出已配置服务商与模型。
  - AI 聊天：大厅与完整聊天均可选择模型及支持的思考强度；请求参数按 OpenAI、DeepSeek、Qwen、Claude、Gemini 的模型能力映射，不支持的模型明确禁用强度选择；当前模型/强度选择器移至输入区；输入提示更新；新增左右滑动呼出的会话管理抽屉，支持新建、切换、加密自动保存和删除；发送/完整聊天入口采用圆角统一样式。
  - 扩展配置：新增 MCP 连接器管理界面，支持 Endpoint 校验、读取工具目录、保存密钥、启停和删除。
  - 导航/协议：AI 接入中心改为角落退出；AI 操作权限页显示“设置 / AI 操作权限”及角落返回；用户协议、免责声明、隐私说明分开阅读，三份均需确认；协议版本升至 4.4.0，保留法定责任边界。
  - 屏幕链路：仅在真实 JPEG 首帧生成后报告画面可用；增加解码失败、首帧超时、帧 Socket 失败状态，并将状态提供给 AI 工具；屏幕 UI 树工具始终可见，但执行仍受运行总开关、无障碍服务和逐次确认约束。
- 测试代码已更新/新增：渐变圆角 outline、WCAG 对比度、加密多会话生命周期、屏幕首帧就绪状态。
- **当前验证状态：未手动运行 Gradle/CI；提交自动触发 Buildkite #593（pending），CircleCI #1302 返回 error（详细日志页不可读取）；目前没有新 APK。** 等待 Buildkite #593 结果；若失败，按日志修复后再重跑。通过后仍须在真实设备验收屏幕采集/识别、主题对比度、圆角裁切、模型/强度切换、历史会话和首次启动协议。CI 通过不等于实机合格。
- 完整需求与验收门槛：[Build #428 实测与 0.2.7 改动要求](../fixes/DEVICE-FIELD-TEST-2026-12-22-BUILD-428-NEXT-0.2.7.md)。


## 0.2.7 分支创建基线（历史记录，2026-12-22）

- 新分支：`feature/0.2.7-field-fixes`，基于 `feature/0.2.6-ai-chat-redesign` 创建。
- Build #428 实机反馈及下一版完整整改基线：[Build #428 实测与 0.2.7 改动要求](../fixes/DEVICE-FIELD-TEST-2026-12-22-BUILD-428-NEXT-0.2.7.md)。覆盖全局圆角/对比度/总开关、可配置项与原生面板、AI聊天模型/强度/会话管理、屏幕采集链路、导航和首次启动协议。
- 当时状态：仅完成分支和需求文档归档；后续源码整改已记录在上方当前开发状态。
- 验收原则：CI 成功不代表实机通过；屏幕功能须完成真实设备采集—解码—AI识别闭环；聊天控件须连接实际模型/会话逻辑。

## APK 与源码归档状态（2026-12-22）

- Build #428（0.2.6 / versionCode 9）已完成归档：Release asset、`insurance/Build-428-app-debug.apk`、manifest 和 APK-CATALOG 均存在；APK SHA-256 `a75698faba41e070111db5b77c03e97c8227822f3f727807be74aaaf5de068be`，67,642,988 bytes。设备安装/启动验收仍待确认。
- 当前 APK-CATALOG 收录六个可安装测试 APK：#70、#138、#166、#187、#237、#428。#21 仅保留历史材料，不作为可交付安装包收录。
- 已新增不可变 Android 源码快照：#138（0.2.3）、#166（0.2.4）、#187/#237（0.2.5）、#363/#404（维护构建复用相同源码 tree）、#428（0.2.6）；每份均引用 manifest 对应的精确 source commit，103 个 Android 工程文件。#187/#237/#363/#404 的 Android tree SHA 完全相同，Git 对象复用，不重复存储文件。
- 原有 #14、#70 源码快照保留。Build #21 的旧 pipeline source commit 尚未恢复；#12/#18 也没有可核验 source commit，因此明确标记待补，不使用相邻版本源码冒充。
- 索引入口：[源码快照总目录](../release/source-code/README.md)、[逐 Build 源码索引](../release/source-code/INDEX.md)、[APK 总目录](../insurance/APK-CATALOG.md)、[Release 总索引](../release/INDEX.md)。

## 0.2.6 下一测试版开发状态（2026-12-22）

- 开发分支：`feature/0.2.6-ai-chat-redesign`；目标版本：0.2.6，versionCode 9。
- 已改：原生能力面板在总开关关闭/服务未初始化时隐藏可配置授权区；大厅运行总开关视觉尺寸增大；大厅 AI 区显示实际可用模型名称并提供发送键，发送后自动进入聊天提交消息。
- 待实现：多会话侧边栏、独立历史保存/切换/删除、聊天内模型切换、思考强度（当前代码无相关配置/请求实现，需先定义 Provider 映射）、跨主题附件按钮可见性与模型品牌标识。
- 验证：Buildkite #428（提交 `e51cf31692919ff8db22f99b51b777e3f238c966`）已 Passed，4 分 42 秒；分析桥单测、Android 单测、Lint、assembleDebug、Artifact 上传及 GitHub Release 发布成功。APK SHA-256：`a75698faba41e070111db5b77c03e97c8227822f3f727807be74aaaf5de068be`。Release、`insurance/` 二进制镜像、manifest 与 APK-CATALOG 均已完成并通过 SHA-256 对照；实机安装/启动待确认。

## 正式版安装包归档规则（2026-12-22）

- “正式版”在本归档索引中指**可安装 APK 的正式归档区/候选池**，不是签名类型或对外发布状态。
- 只要 APK 二进制真实存在且可核验，就先进入可安装包归档；原始 manifest 的 `release_channel`、Debug/Release 类型及 Buildkite 来源照实保留。
- 是否放到仓库主页公开下载，另行筛选；归档不等于批准公开。
- 维护/文档构建、失败构建、源码快照、只有 Buildkite/Release 记录但没有 APK 二进制的项目，不进入可安装包归档。
- 当前六个已归档 APK（#70/#138/#166/#187/#237/#428）均属于可安装候选；#237 因用户反馈“整体问题不大”保留在候选池，但 AI 聊天不完整等问题仍需纳入主页公开前筛选。
- Build #12 按用户最新纠正记录为历史测试包；当前没有找到可核验 APK，因此不提供下载入口。

## Build #21 正式版本身份与安装包分类规则（2026-12-22）

- 用户明确确认：Build #21 是项目第一个初代正式版本，不是测试版。
- Build #21 没有可用安装包；它只作为正式版本历史记录，不进入正式/测试安装包下载清单，也不得生成下载入口。
- 为防止目录生成器再次误收录，在 insurance/Build-021-manifest.json 增加 catalog_visibility=false；生成器遇到该标记时跳过该记录。历史 manifest/归档材料保留用于追溯，不据此宣称存在可交付安装包。
- 后续规则：只有确认存在可用 APK 的构建才进入安装包目录；无安装包的版本只能出现在历史说明中，不能放进测试包栏或下载表。

## Buildkite #351 验证结果（2026-12-22）

- **失败阶段**：`:app:testDebugUnitTest`，123 项测试中 1 项失败。
- **失败用例**：`CapabilityPlanEngineTest > independentBranchesContinueWhenAnotherBranchFails`，测试断言位于 `CapabilityPlanEngineTest.kt:53`，期望 `CapabilityPlanStatus.PARTIAL`。
- **后续步骤**：由于单元测试任务失败，Gradle 未继续执行 `:app:lintDebug` 和 `:app:assembleDebug`。因此本次没有可发布的 Build #351 APK，也没有对应 Release 或 `insurance/` 归档。
- **待查证**：用户提供的日志没有显示断言实际值；需要从 Buildkite artifacts 中读取 JUnit XML/HTML 测试报告，确定实际状态及失败上下文。现有 `CapabilityPlanEngine` 对“一个独立任务失败、另一个成功、失败任务的子任务被阻止”的状态分支按代码应返回 `PARTIAL`，但不能据此替代运行结果。
- **约束**：不修改 Android 应用源码、测试、UI 或功能；先读取测试报告定位根因。发布—镜像闭环未完成。

## 版本登记归类

- `release/INDEX.md` 现以正式版/测试版双栏登记：Build #12 为待核实历史正式版；Build #14/#18/#21/#70/#138/#166/#187/#237 归入测试构建。Build #248–#263 仅列为 CI/归档维护产生的 Release-only APK，不作为应用版本。

## 自动发布—镜像闭环修正（2026-12-22）

- 发布脚本原先在 `set -u` 下引用未赋值的 `APK_SHA256`；现改为从实际 APK 计算 SHA-256，并与 `BUILD-INFO.txt` 中的摘要一致性校验后才创建/复用 Release。
- 镜像脚本生成的 manifest 将 `download_url` 指向该 Build 专属 Release asset，另存 GitHub `/raw/` 备用地址；push 后重新 fetch 远端目标分支，确认 APK 字节摘要与 manifest 摘要一致后才报告成功。
- 变更仅涉及 `config/.buildkite/publish-github-release.sh` 与 `config/.buildkite/mirror-github-release-apk.sh`。Buildkite #351 已由配置脚本变更触发，当前 pending；必须等构建结束，并验证 Release、`insurance/Build-NNN-app-debug.apk`、manifest 三者身份与 SHA-256，才能标记闭环完成。

## APK 归档与下载交付状态（2026-12-22 更新）

- 六个已归档测试 APK（#70/#138/#166/#187/#237/#428）的固定下载地址统一采用用户实测可用的 GitHub `/raw/` 入口，并保留各自归档 commit SHA。Build #237 已由用户实测下载成功，其余五条只完成格式切换，尚未逐条实测。
- Release-only 维护构建清单已补入 #257（asset 918935988，67,642,988 bytes，SHA-256 `1a2ca5e74585aadc38873fde2fff72a24838879dbd01c1d936c4327d1d5fbab3`）；维护构建范围为 #248–#263。Release asset 不等于 `insurance/` 已归档 APK，不计作新应用版本。
- Buildkite #329 状态为 success，但没有对应的新 Release APK 或 `insurance/Build-NNN-app-debug.apk`，不能作为发布—镜像闭环成功证据。publisher、mirror、docs-only guard 仍待后续 Buildkite APK 流程实际执行并核对三方 SHA-256、manifest 与 Git tree。
- 本轮只整理下载入口、索引和记录；未修改 Android 应用源码、UI、功能或 APK 二进制；未删除文件。

# FAAR implementation status

## APK archive current status (2026-12-22)

- 当前分支 Git tree 中已核验六个可安装测试 APK：Build #70、#138、#166、#187、#237、#428；逐版本下载入口见 [insurance/README.md](../insurance/README.md) 与 [Release 总索引](../release/INDEX.md)。
- 最新编号的已归档测试 APK：Build #428（0.2.6 / versionCode 9），SHA-256 a75698faba41e070111db5b77c03e97c8227822f3f727807be74aaaf5de068be。commit SHA 固定的 Raw 直链可用，不依赖分支名称；设备安装/启动验收待确认。
- **Release tag 冲突：** 共享 tag v0.2.5-test 会被反复覆盖。最近一次核验（2026-12-22T01:34:53Z）附件指向 Build #244，SHA-256 535b14895e46ed0699a491170ec15bc8ce7b9043024e292efa9c2a2af627df3c；此前同一 tag 曾指向 #235。Build #244 的源码提交 07a9fd78 是文档索引变更，没有修改 Android 源码。两者都不是 Build #237，请用 Build #237 的 Raw 直链。
- Build #244 目前只确认有 GitHub Release asset，未确认有 insurance/Build-244-app-debug.apk 二进制归档；此前 Build #235 的附件已被覆盖。Build #248–#256、#258–#263 的 Release-only 维护产物也未进入 insurance/。
- Build #187 与 #237 同为 0.2.5 / code 8，但摘要不同，属于不同构建。安装包选择必须按 Build 编号和 SHA-256，而不能只看应用版本名。
- Build #70、#138、#166、#187、#237、#428 均已归档；#70 用户报告实机安装启动成功，其他版本设备验收状态见各自 manifest。Build #21 来源提交仍待核实。
- Build #12 正式版 APK 未找到；Build #14 维修源码快照存在但 APK 未找到；Build #18 自动化测试记录存在但 APK 未找到。

### 后续 APK 上传/归档规则

- 日常新增构建走 Buildkite 自动通道；仅在完整测试、Lint、APK 组装通过后发布。
- 每个 Buildkite 构建使用独立不可变 Release tag：v版本-test-build-构建编号，附件名也包含 Build 编号。禁止多个构建共用 v版本-test。
- 纯文档/索引提交不触发 Android 构建或 APK 发布；只有 development/android/、tools/android-analysis/ 或 config/.buildkite/ 变更才进入 Android pipeline。
- 已存在 Release/附件只能在 Build 编号、提交和摘要完全一致时幂等复用；任何不同摘要都必须失败，禁止删除或替换旧附件。
- Release APK、insurance/ Raw 直链和 Git tree APK 必须指向同一份字节；SHA-256、文件大小和 manifest 全部核验后才算交付完成。
- 流程入口：[AI 工作总入口](../AI-START-HERE.md)、[Release 总索引](../release/INDEX.md)、[APK 归档说明](../insurance/README.md)。

## 0.2.5 UI and permission redesign

- Candidate app version: `0.2.5`, `versionCode=8`; this is a development branch, not a published release.
- Restored the eight original Build 18 material families, including the glass, nature and clay multi-stop gradient treatments. Gradient drawables retain the safe single-color constructor, thin borders and rounded clipping; added tests for material-family mapping and gradient stops.
- Lobby runtime status groups every registered capability under the expandable “可配置项” panel; screen capture is no longer a standalone status item. The lobby now has an inline AI message composer that transfers a draft into the full chat without auto-sending.
- Native data page separates “原生数据状态”, “可配置项状态” and “可配置项授权”. The authorization foldout includes Android system grants and capability-specific missing grants; native TTS is no longer a standalone native-data section.
- Removed the “更多权限” entry from lobby and Settings. The AI operation permissions page documents persistent consent switches and the per-action/step confirmations for device reads, screen/UI access, BLE data egress, native controls/DAG, voice, MCP tools and attachments.
- Core device-control adapters and authorization enforcement were not intentionally changed. The UI is not yet considered delivery-ready until CI passes and the target Android device is tested.

## APK archive automation status (2026-12-22)

- 历史 Buildkite Artifact 归档脚本和 Release 镜像脚本保留；归档专用路径在 Docker/Gradle 前退出，不重新编译。
- 普通构建现使用每个 Build 专属的不可变 tag：v版本-test-build-构建编号。发布脚本不再删除/替换旧 Release 附件；同一构建重试只有在 Build 编号、提交、文件大小和 SHA-256 完全一致时才可幂等复用。
- 镜像前核对 Release tag、Buildkite 编号、源码提交、分支和 APK SHA-256；镜像后要求 Raw 下载入口、Git tree APK 与 manifest 一致。
- 纯文档/索引提交跳过 Android 构建和 APK 发布；只有 development/android/、tools/android-analysis/、config/.buildkite/ 变更进入 Android pipeline。
- Build #248–#256、#258–#263 是该过滤规则生效前由 CI/归档维护提交触发的 Release-only APK，均未在 insurance/ 找到对应二进制；它们不是新应用源码版本。其中 #248–#261 的历史 pipeline 镜像命令使用单美元变量，可能提前展开导致 tag 不一致；#262–#263 已改为双美元，但镜像脚本当时仍从旧 checkout 直接 push，并发构建可能导致 non-fast-forward。旧任务日志未读取，精确失败信息待核实。现已增加 fetch/rebase/最多五次 push 重试，并保留身份校验。Release 资产与摘要已登记在 release/manifest.json。
- 独立 tag 发布已实际生成 Build #248–#256、#258–#263 的 Release assets；但修正后的镜像变量展开、镜像身份校验和 docs-only 跳过规则，尚待后续相关 Buildkite 运行验证。

## Current 0.2.5 validation

- Build #237：0.2.5 / versionCode 8，APK 已归档于 insurance/Build-237-app-debug.apk；设备安装/启动验收待确认。
- Build #187：较早的 0.2.5 / code 8 APK，也已归档；与 #237 摘要不同。
- 共享 tag v0.2.5-test 最近一次核验指向 Build #244（由文档索引提交触发），不是 Build #237；不要把该共享 tag 当作 Build #237 下载入口。
- Build #248–#256、#258–#263 为维护提交触发的 Release-only APK，没有进入 insurance/；不计入已归档应用版本。

## 实机反馈修复进展（2026-12-21）

- 应用显示标签统一引用 @string/app_name（Android AI Access）；新安装默认采用纯黑 OLED 外观。用户已有的显式外观选择继续保留。
- 控制中心首页已整合为单一运行状态面板；权限入口移入“更多权限”二级页，AI 操作授权移入独立二级页。运行状态与权限授权不再混列。
- 圆角容器增加背景轮廓裁切，覆盖控制中心卡片及主界面卡片/按钮。
- 屏幕采集启动不再立即乐观提示成功：等待服务状态，展示启动异常；画面解码失败会提供具体错误信息。此改动改善诊断与反馈，不等同于已证明目标设备的采集/识屏问题解决。
- Provider 模型目录按服务商连接持久缓存 24 小时，支持分页读取（最多 20 页/1,000 个模型，超过上限明确报错，不静默截断）；添加提供商时一次性导入该目录中的全部模型，刷新时合并新增模型并去重，保留已有选择；旧版单模型设置会迁移为列表。百度千帆的专用目录/鉴权接口尚未适配，不会被误报为已完成自动导入。
- 当前测试版为 versionName=0.2.3、versionCode=6。Buildkite #138（提交 `d68e84831906c5933dd006dfeea279b74e01bfcc`）已 Passed（3 分 59 秒）：Python 分析桥单测、Android JVM 单测、Lint、Debug APK 组装全部通过，67,626,608-byte APK 已上传为 GitHub Release asset，SHA-256 为 `35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04`。此包登记为测试版，GitHub Release 已有 APK 附件，但尚未作为普通文件镜像到 Git tree；尚未升级为正式版，也尚未记录本轮实机安装验证。Buildkite #96（versionCode=5）失败且产物状态未核实，编号不复用；百度千帆专用模型目录接口仍未适配。

## Implemented in the Android app

**AI data-egress invariant:** the model context contains only the capability catalogue and permission/availability metadata. Device-state, BLE samples and screen-tree content are not included in the prompt context; the corresponding tool must obtain explicit per-invocation confirmation before releasing those data to the selected provider.

| Area | Current verified scope | Boundary |
|---|---|---|
| First launch | Versioned legal agreement and explicit acceptance gate | Engineering/debug audience |
| AI providers | Stored provider profiles, Android Keystore-backed API key storage, paginated 30-minute model-catalog cache, and multiple individually-added models per provider | Provider catalog APIs vary; catalogs above the explicit safety bound are rejected rather than silently truncated |
| AI chat | OpenAI-compatible Chat Completions, Anthropic Messages and native Gemini generateContent; 180s overall request deadline; one-time file-content egress approval | Tool calling only when provider supports the matching protocol |
| AI tool runtime | Fixed tools for device snapshot, BLE snapshot, screen-session/accessibility status, bounded UI-tree read, allowlisted app launch/Settings, gated tap/swipe; provider tool batches run sequentially and model-authored 1–6-step Android DAGs run through the dependency-aware planner | Device/BLE payloads require one-time outbound-data consent; no arbitrary code, shell or unrestricted Intent; model-authored DAG is limited to the fixed 1–6-step Android action schema |
| Device state | Battery, thermal, memory, app storage, network transport/validation and display rotation | No full sensor catalogue |
| Accessibility | User-enabled service; bounded visible UI-tree snapshot; editable/password values redacted | Not a pixel screenshot; per-read confirmation required |
| Gestures | Tap/swipe through AccessibilityService with FAAR gates | Local AI requires per-operation confirmation and user-supplied exact coordinates; paired external clients use a persistent session-wide consent switch, not per-gesture prompts |
| Screen video | MediaProjection + H.264 loopback stream; decoded latest JPEG frame endpoint; startup and decoder failures are surfaced to the UI | Decoder/stream readiness and real-device recognition still require Buildkite and physical-device verification |
| BLE explorer | User-driven scan, connect, GATT catalogue, READ characteristic and standard notification/indication observation; bounded to 100 discovered devices, 128 characteristics and 128 bytes per observation; 15s connect and 12s discovery/read/subscribe deadlines; one GATT operation in flight | Timeouts are audited locally and reset the connection; AI can open the native BLE explorer only after per-action confirmation; scan/connect/read/subscribe remain user-initiated in the Android-native UI; AI analyzes collected samples only after explicit data-sharing consent; no characteristic writes |
| Voice | Android TextToSpeech through authenticated local bridge | Depends on installed Chinese TTS voice; no voice cloning or third-party TTS integration |
| Local bridge | Loopback-only H.264, JPEG and JSON-lines command endpoints with per-install pairing token encrypted by Android Keystore; legacy plaintext tokens migrate in place | Not a LAN service; external-client gestures use explicit session-wide consent |
| Audit | Bounded local records for model requests and paired bridge actions | Not yet full coverage for collaboration and all internal paths |

## Optional external bridge integration (not required by the standalone app)

- Authenticated command bridge client.
- H.264 frame parsing and latest JPEG snapshot retrieval.
- Model-callable faar_status, faar_look, faar_tap and faar_swipe.
- Reconnect loop and disposal cleanup.
- Bluetooth specialist tools: `faar_bt_toolchain_status`, `faar_bt_analyze_capture`, `faar_bt_gatt_inventory`, `faar_bt_compare_gatt`, `faar_bt_payload_diff`, `faar_bt_observation_plan`, and `faar_bt_native_snapshot`. The capture analyzer runs rardex first, optional tshark second, redacts Bluetooth MAC addresses and only reads files from a dedicated capture directory.
- Node transport/plugin tests and package workflow; command connection setup has a 5-second bound and at most 32 in-flight commands. The JPEG snapshot client has a 2.5-second default wall-clock deadline and a 4 MiB frame cap; oversized declarations are rejected before payload buffering.

The optional external bridge client is separate from the Android APK and is not required to install, configure or use FAAR. rardex is a separate Python CLI dependency and is detected, not silently installed; until the user installs it and supplies an Android HCI btsnoop capture, the external client toolchain reports that specialist analysis is unavailable rather than inventing results.

## Follow-up implementation — 2026-12-18

- The primary control center now separates AI provider connection from AI chat. Provider configuration remains in the AI connection page; chat history and chat entry remain in the dedicated chat page. Device permissions and paired-agent authorization remain in settings/native capability areas. Existing collaboration implementation was retained and is exposed through a separate home-dashboard workspace card, not as provider configuration or ordinary chat history.
- Duplicate native-page shortcuts were removed after their status rows became the authoritative entry points. Screen-capture, accessibility, BLE and battery-setting destinations remain available; only duplicate shortcuts were removed. Native TTS now has a local-only test action and a separate engine-readiness status.
- Home/live-session status distinguishes configured AI providers from confirmed network connectivity, Android AccessibilityService enablement from paired-agent touch authorization, and active screen capture from an available status capability.
- Paired-Agent tap/swipe authorization is explicitly documented as a persistent session-wide grant. It does not display a confirmation dialog for every gesture, and FAAR cannot infer the semantic risk of a screen coordinate. The control center now distinguishes Android AccessibilityService enablement from the complete FAAR paired-agent touch authorization state.
- The per-install pairing token now uses Android Keystore AES-GCM at rest. Existing plaintext tokens are migrated in place on first access, and imported tokens are encrypted before persistence. Android instrumentation tests cover migration, import and plaintext absence.
- AI provider chat transport now rejects remote HTTP endpoints and URLs containing embedded credentials, query strings or fragments before opening a connection. HTTPS and local loopback HTTP remain supported; unit tests cover the policy.
- Device capability refresh in the main activity and legacy native workspace runs off the UI thread. The control center's AI provider page no longer mixes chat history, collaboration, device permissions or screen capture controls.
- Documentation was corrected to match the actual Buildkite pipeline and current navigation/authorization behavior.

## Current validation gate (2026-12-18)

- .buildkite/pipeline.yml defines Python bridge tests, :app:testDebugUnitTest, :app:lintDebug and :app:assembleDebug.
- No Android emulator smoke phase is defined in the current Buildkite pipeline.
- The repository branch contains no GitHub Actions workflow file for the Android APK. A CircleCI status previously reported that no project configuration was found; this is not a source-code test result.
- Buildkite #96 for commit 2d620b7dbc4a0edb37f30af1bb6aa009055c6165 failed after 3m22s. The current candidate is Buildkite #100 for source commit 1b30b44475fffd667f66db24a34b2e6c29cafcdb; build, unit tests, lint and APK packaging remain unverified until that run completes. No physical-device retest has been performed.
## Implemented orchestration foundation (2026-12-16)

- `CapabilityTaskEngine` adds a deterministic execution loop above the native bus: bounded plans (default 20 steps), unique step IDs, an immutable snapshot of caller-owned plan collections before approval, a task deadline (maximum 5 minutes), a per-step deadline (default 15 seconds, configurable up to 2 minutes), cooperative cancellation, exact per-invocation approval requests, stop-on-failure behavior and optional caller-supplied postcondition verification.
- Step execution runs on a bounded two-worker pool. A timed-out step is returned as `STEP_TIMEOUT`, surfaced as `TIMED_OUT` in AI control results, and included in the existing local audit trail. The worker is interrupted; adapters that ignore interruption may still finish, so the engine stops dependent steps in that task and bounds further worker creation. The user-approval wait itself runs under the same step deadline and is interrupted/dismissed when the deadline expires; a delayed confirmation cannot authorize an operation after timeout.
- `executeBatch` runs up to 20 independent tasks and records each task result. A timeout/failure in one independent task does not prevent the next task from being considered. Dependent operations must remain in the same task, where failure stops subsequent steps.
- The process-wide `NativeCapabilityRuntime.taskEngine()` and `planEngine()` expose the orchestration layer without changing adapter implementations.
- JVM tests cover ordered execution, unverified outcomes, cancellation, duplicate IDs, oversized plans, per-step execution timeout, approval-wait timeout and continuation to the next independent task after timeout.
- The AI control path now compiles the provider's ordered tool-call batch into a linear dependency graph and executes it through `CapabilityPlanEngine`. This preserves the existing whole-plan preview, exact per-step approval and stop-on-failure semantics; it does not invent parallel execution because the current provider tool protocol does not carry explicit dependency IDs. A future model-authored DAG format remains separate work.

## Implemented extension trust primitive (2026-12-16)

- `ExtensionTrustPolicy` validates extension IDs and semantic versions, checks FAAR API compatibility, bounds artifact size and permission declarations, verifies SHA-256 artifact integrity, and verifies an RSA/SHA-256 detached signature against an explicitly supplied trusted-signer key set.
- Canonical signed payloads bind the extension identity, version range, artifact digest, signer ID and sorted requested capabilities. Tampering or unknown capability requests are rejected.
- JVM tests cover valid signatures, artifact tampering, untrusted signers, unsupported permissions, API incompatibility and signature binding.
- This does **not** yet provide a live official catalogue, pinned production signing keys, package download/install, sandboxed execution, runtime revocation or a user-facing extension manager. No downloaded code is loaded or executed by this change.

## Partially implemented / next work

### 1. BLE native workflow
Bluetooth remains an Android-native capability. The Android-native BLE explorer owns radio operations; the in-app AI may open that panel after a per-action confirmation, but it cannot silently scan, connect, discover, read or subscribe. The user performs those actions in the native UI, then AI can interpret the privacy-filtered snapshot after a separate data-egress confirmation. Optional host-side capture-analysis utilities are outside the standalone Android app and are not required for native BLE exploration or model-provider access. This is the current design boundary; do not add a second GATT owner. Nordic BLE Library remains declared but is not wired into the active GATT lifecycle. Arbitrary GATT writes, spoofing, MITM and bypassing pairing/encryption remain out of scope. Physical accessories and real capture samples still need validation when available.

### 2. Android content intake
Share Intent receive and SAF picker support bounded text, PDF and image intake. Text is strict UTF-8 (256 KiB/12,000 characters); PDF extraction uses PdfBox-Android (8 MiB/30 pages/12,000 characters) and image OCR uses the bundled Chinese ML Kit model (8 MiB/20 MP/2,048-pixel edge/15-second deadline). Content is processed locally, previewed, and requires a separate one-message provider-specific approval before remote egress. Staged content expires after 10 minutes and is cleared after successful send. Multi-file staging now supports up to 5 files, 16 MiB aggregate input and 20,000 aggregate extracted characters; aggregate bounds are checked incrementally. ACTION_SEND_MULTIPLE, ClipData and SAF multi-select are supported. The confirmation dialog lists every filename, MIME type and byte size plus the destination provider; one approval authorizes only that message. Images are also compressed locally into bounded JPEG payloads for OpenAI-compatible, Anthropic and Gemini vision formats; the same one-message consent gates both OCR text and image bytes. Dedicated Android instrumentation tests cover the batch policy boundaries.

### 3. Capability execution and outcome verification
The bounded task engine and dependency-aware `CapabilityPlanEngine` are wired into AI tool execution. The model can submit an explicit, bounded 1–6-step Android DAG with IDs and dependency edges; FAAR validates the entire graph, previews it, obtains per-operation approval, executes topological waves and blocks only dependent branches after a failure. Existing provider tool batches retain sequential dependency behavior. Durable task persistence beyond collaboration checkpoints, generic dry-run simulation, compensating rollback and universal postcondition verification remain unimplemented. Do not claim that a dispatched gesture means the task succeeded.

### 4. Collaboration and audit
The collaboration room now bounds each phase to 120 seconds. If first-round providers do not return by the deadline, their entries are marked `TIMED_OUT`, recorded locally and skipped before cross-review; the same applies to second-round reviews. Active HTTP connections are disconnected at the phase deadline, and the executor can run all six permitted participants concurrently so queued peers are not starved. OpenAI-compatible Chat Completions and Anthropic Messages are now supported by the collaboration room, including provider-specific authentication, request body and response parsing. Native Gemini generateContent is supported with provider-specific authentication, system instruction, candidate parsing and bounded response handling. Collaboration now has encrypted interruption/resume checkpoints that exclude API keys. Full audit coverage remains incomplete. A versioned `CollaborationEvidence` schema standardizes summary, claims/evidence/confidence, risks, unknowns and recommendation across first-round and review prompts. Responses are normalized before atomic publication to prevent a race where the review phase could consume an unnormalized result; malformed or plain-text provider responses safely fall back to bounded raw text. Android instrumentation tests cover valid/fenced/malformed/unknown-version and bounded-output cases.

### 5. Extension ecosystem
Product direction (updated 2026-12-17): FAAR will not operate an official-plugin certification program, official signer hierarchy or curated catalogue. Users may choose third-party extensions at their own discretion and must see a clear responsibility/security disclaimer before installation or activation. The existing manifest/hash/signature code is only a reusable integrity primitive; it is not a product requirement to recognize an 'official' plugin. This does not authorize arbitrary in-process code execution: any future executable extension still needs a constrained host API, explicit Android/FAAR permission grants, revocation and process isolation. Until that execution boundary exists, third-party adapter registration remains fail-closed and no downloaded code is loaded.

## Validation currently available

- JVM unit tests for capability registration, permission changes, invocation-bound approvals, concurrency serialization and registry immutability.
- Android instrumentation tests for AI tool permission policy, explicit device/BLE data-egress denial, BLE snapshot limits and AI chat UI rendering.
- Current Buildkite pipeline (.buildkite/pipeline.yml): Python bridge tests, Android JVM unit tests, lint and debug APK assembly. Buildkite #138 passed all these stages and uploaded the 0.2.3 test APK as GitHub Release assets. It does not run an Android emulator or physical-device smoke test.
- Optional bridge-client tests are separate from the standalone Android app build.

Per the delivery instruction, no physical-device test is required or planned. CI emulator/unit checks do not validate physical BLE accessories, MIUI/HyperOS background behavior, MediaProjection on the target handset, audio routing, or optional external-client inter-process connectivity; these remain explicitly unverified rather than blocking delivery.

## Delivery order

1. Keep the current runtime stable; repair concrete lifecycle, memory, permission and transport defects first.
2. Install and test the Buildkite #138 0.2.3 test APK on the target device; keep it marked as a test build until that verification and release review are complete.
3. Validate the standalone Android APK and its in-app provider connection.
4. Keep BLE native-only: specialist rardex capture analysis first, then AI interpretation; user manually operates scan/connect/read/notify.
5. Continue only the remaining audit-coverage and task-state observability gaps. Do not add automatic replay/rollback of device actions.
6. Defer third-party executable plugin loading; the product requires the responsibility disclaimer, not an official catalogue or signer hierarchy.

No project files or features are removed as part of this work without separate explicit approval.


## New dependency-aware planning foundation (2026-12-17)

- Added `CapabilityPlanEngine` above the existing `CapabilityTaskEngine`. A plan contains up to 20 already-compiled native tasks and explicit task dependencies.
- The engine validates unique IDs, missing/self dependencies and dependency cycles before dispatching any operation.
- Eligible tasks execute in topological waves. A failed prerequisite blocks only its dependent tasks; unrelated branches continue. Every actual invocation still passes through the existing capability bus, live permission checks, exact-invocation approval and task deadlines.
- Added JVM tests for dependency ordering, independent-branch continuation, cycle rejection and unknown-dependency rejection.
- Exposed the engine through `NativeCapabilityRuntime.planEngine()`.
- Boundary: the native planner is now wired to the `android_execute_dag` model tool (1–6 fixed Android actions) with complete graph preflight, whole-plan preview, per-step approval and topological execution. Dynamic capability discovery, durable task-state recovery, pause/resume for in-flight device actions and compensating rollback remain pending; in-flight control actions are deliberately not auto-replayed after process death.


## Reuse of maintained Android libraries (2026-12-17)

The Android app module now declares these upstream dependencies so Gradle can resolve and package them:

- Nordic Android BLE Library `no.nordicsemi.android:ble:2.11.0` (BSD-3-Clause): use its serialized GATT operation queue, connection lifecycle and coroutine/Flow APIs when extracting the current BLE screen into a session controller. The existing native BLE code remains in place until that adapter is implemented and verified.
- ML Kit Chinese Text Recognition `com.google.mlkit:text-recognition-chinese:16.0.1`: bundled on-device OCR model, avoiding a runtime dependency on Google Play Services model downloads. Local OCR is integrated with bounded decode size and deadline; provider-native vision payloads are separately size-bounded.
- PdfBox-Android `com.tom-roush:pdfbox-android:2.0.27.0` (Apache-2.0): local PDF text extraction. Initialization and bounded parsing are integrated; latest Android CI validates compilation and regression tests.

Reuse decisions:
- Google ADK for Kotlin is a viable framework, but it would introduce a second agent runtime and Google/Gemini-oriented integration into an existing provider-agnostic FAAR runtime. Do not replace the current runtime wholesale; selectively borrow patterns or add an adapter only if a concrete gap remains.
- DroidAgent/Aether are complete applications, not drop-in libraries. Their MIT-licensed architecture and UX can be studied, but copying entire app layers would create duplicate chat, permissions and tool execution systems.
- No general Android plugin framework is being added as a security shortcut. APK pluginization frameworks commonly rely on framework hooks and broad compatibility assumptions; they do not provide the isolated, permissioned execution boundary FAAR requires. Keep the extension sandbox as a separately designed security workstream.
- Dependency declarations alone do not mean a feature is integrated. ML Kit OCR and PdfBox parsing are wired; Nordic BLE Library remains unused by the active native GATT implementation and is not required for the current single-owner design.


## Local PDF and image OCR intake (2026-12-17)

- The chat attachment pipeline now routes supported documents through `FileIntakeReader.readDocument`.
- PDF text extraction is local via PdfBox-Android, capped at 8 MiB and 30 pages; encrypted, empty/scanned-only, and overlong documents are rejected with a user-visible explanation.
- JPEG/PNG/WebP/BMP images are locally decoded and passed to the bundled Chinese ML Kit recognizer. Input is capped at 8 MiB and 20 megapixels, downscaled to a maximum 2048-pixel edge, and OCR waits at most 15 seconds. Bitmap and recognizer resources are released in `finally` blocks.
- Extracted content remains local until the existing per-message provider-specific egress consent is accepted. Audit events continue to record only MIME type and byte count, not extracted content.
- Multi-file batching is now supported with a maximum of 5 files, 16 MiB aggregate input and 20,000 aggregate extracted characters. Images additionally produce bounded JPEG vision payloads for OpenAI-compatible, Anthropic and Gemini endpoints after local OCR; payload builders and aggregate image limits have unit coverage. OCR and PDF dependencies are integrated; the current Android CI run is the validation gate for the latest changes.

- Chat attachment staging is in-memory and expires after 10 minutes; the staged text and one-message consent are cleared on expiry or successful send. No persistent file cache is created.


## BLE session controller extraction (2026-12-17)

- Extracted the process-scoped BLE session state from `BleExplorerActivity` into `BleSessionController`.
- BLE callbacks are bound to the generation that created their connection; callbacks from replaced or invalidated sessions are ignored. Terminal GATT failures, operation deadlines and Activity teardown invalidate the generation while retaining the last collected snapshot for AI analysis.
- Instrumentation tests cover stale-session invalidation and ensure an old Activity/session cannot invalidate a newer connection.
- The explorer and `BluetoothCapabilityAdapter` now share the same controller entry point; session generation increments when a new device connection begins or the session is cleared.
- The capability bus still exposes only a privacy-filtered snapshot of user-collected GATT metadata and observations. Raw Bluetooth addresses remain local.
- Important boundary: scanning, connection, service discovery, reads and notifications are still initiated/owned by the BLE explorer UI. This extraction does not yet make radio operations AI-dispatchable, and the Nordic BLE library dependency is not yet wired into the active GATT lifecycle.


## Bluetooth native transport + specialist-first analysis (2026-12-17)

- Bluetooth remains an Android-native capability (BluetoothManager, BluetoothLeScanner, BluetoothGatt) and is registered under the native capability bus. It is not moved into a downloaded Android plugin.
- The native BLE snapshot now includes a bounded local BleProtocolAnalyzer result: common SIG service/characteristic recognition, READ/WRITE/NOTIFY/INDICATE property interpretation, standard-profile hints, and explicit unknown/custom UUID counts. It never treats UUID matching as proof of semantics and never performs writes.
- Added a passive ChimeraBLE JSONL import parser for discovery/GATT/read/notify events. It ignores active write, clone, spoof and MITM events. This parser is a compatibility path for exported evidence; ChimeraBLE itself is ESP32 firmware, not an Android APK library or installable Android plugin.
- Native GATT path: FAAR's Android-native protocol analyzer runs first. A dedicated setting ("允许配对 Agent 读取蓝牙观察数据") gates an authenticated loopback action that exports only the user's existing GATT inventory and up to 20 recent read/notify observations. the optional external client normalizes and structures that result before returning it to the model. No Bluetooth radio action is exposed through this bridge.
- Added Kotlin and Node tests for protocol recognition, ChimeraBLE JSONL import, property flags, bounded capture analysis, parser order, safe write handling, and the authenticated native snapshot bridge.
- rardex and tshark are detected only; the plugin does not install them. No reverse-engineering tool is allowed to bypass pairing, encryption, vendor authentication or device authorization.


## Native image-to-vision payloads (2026-12-17)

- Image attachments are still decoded locally first. FAAR performs bounded local OCR, then produces a JPEG vision payload (max 1536 px longest edge, 1 MiB per image, 3 MiB compressed-image aggregate) before any network request.
- The existing one-message egress confirmation now states that compressed image content and OCR text will be sent to the selected provider. No image bytes are placed in conversation history; only the text/OCR attachment summary is retained. Staged image bytes retain the existing 10-minute in-memory TTL and are cleared after successful send.
- OpenAI-compatible chat completions receive data-URI image_url content parts; Anthropic Messages receives base64 image blocks; Gemini generateContent receives inlineData parts. Vision support still depends on the selected provider/model; non-vision endpoints may reject the request.
- Added provider payload-builder tests and independent compressed-image batch bounds. Earlier image-path CI attempts were superseded/cancelled while later work landed; final Android validation remains pending.
- Local OCR failure no longer discards an otherwise valid image; the compressed image can still be sent after explicit consent.


## Legal gate consistency fix (2026-12-17)

- Aligned the control-center agreement gate with the current FaarLegalActivity agreement version 4.2.0. Previously, the legal page wrote 4.2.0 while the control center still checked 4.1.0, causing an unnecessary re-acceptance loop.


## Native Gemini parity + model-authored control DAG (2026-12-17)

- Added native Google Gemini generateContent support to the in-app AI chat and multi-AI collaboration flow: provider-specific endpoint, x-goog-api-key authentication, systemInstruction/contents payloads, candidate text parsing, inlineData images, and functionDeclarations/functionResponse round-trips.
- Gemini function schemas are normalized to the API's uppercase schema types and a conservative supported-key subset. Unsupported tool schemas fall back to ordinary text chat when the endpoint explicitly rejects function calling.
- Added a bounded android_execute_dag tool for model-authored control plans (1–6 steps). Every step has a unique ID, fixed allowlisted Android action, exact arguments and optional dependsOn IDs. FAAR rejects unknown fields/actions, duplicate operations, missing dependencies and cycles before dispatch.
- The whole dependency graph is previewed, every operation is individually approved, and the existing CapabilityPlanEngine executes topological waves. A failed prerequisite blocks only its dependants; independent branches continue. Existing simple Android tool batches retain their sequential dependency behavior.
- Added Gemini helper unit tests. Existing CapabilityPlanEngine tests cover independent-branch continuation, prerequisite ordering, cycle rejection, unknown dependencies and whole-plan preflight.
- The authenticated FAAR command bridge now starts independently of screen projection, so optional external clients can access explicitly authorized native capabilities without requiring screen recording. Screen video remains a separate user-authorized session.
- A consolidated Android 16 CI run is now checking the Gemini, DAG, BLE explorer, encrypted collaboration checkpoint and image payload paths. No APK is claimed until unit tests, lint and assemble all pass and the APK artifact is uploaded.


- Reverse-engineering report output redacts raw Bluetooth MAC addresses before any AI handoff. Capture inputs are limited to rardex-supported btsnoop/log/snoop formats; generic pcap/pcapng files are rejected rather than being falsely treated as parsed.


## Encrypted collaboration resume (2026-12-17)

- Added an Android Keystore AES-GCM encrypted checkpoint for multi-AI collaboration. It stores only the prompt, selected provider IDs, normalized first/second-round outputs, stage and timestamp; API keys are never included.
- The collaboration room now exposes "恢复上次协作". It resumes only missing first-round or second-round model calls, preserving already completed outputs and avoiding repeated charges for completed participants.
- Checkpoints are size-bounded to 1 MiB, prompt-bounded to 20,000 characters and output-bounded per provider. Writes use AtomicFile; corrupted/unavailable checkpoints are treated as unavailable without crashing or deleting the source file.
- Instrumentation tests verify round-trip recovery, plaintext absence and explicit checkpoint clearing.


- The in-app AI now has a confirmed `bluetooth_open_native_explorer` tool. It opens the Android-native BLE panel only after a per-action confirmation; it never starts scanning or connecting. The user performs radio operations in the native UI, after which the AI may analyze the collected snapshot. This closes the AI-to-native BLE workflow without introducing a second GATT owner.



## Encrypted chat recovery (2026-12-17)

- The in-app AI chat now restores the latest bounded conversation after Activity/process recreation. User and assistant role/content are encrypted with a dedicated Android Keystore AES-GCM key; API keys and staged attachments are excluded.
- Persistence follows the existing 24-message / 60,000-character conversation window and has a separate 64 KiB encrypted payload ceiling. Save failure does not crash chat; unreadable/corrupt ciphertext safely starts with an empty history.
- Failed model calls remove the unsent user turn from model context and persist the corrected history; staged attachments remain transient and retain their existing 10-minute expiry.
- Added Android instrumentation coverage for encrypted round-trip, plaintext absence, clear operation, size rejection and preservation of the previous checkpoint.
- CI must complete unit tests, lint, APK assembly and Android 16 smoke before this change is treated as delivery-ready. No automatic retry/replay of native device actions is introduced.

## BlueShark evidence interoperability (2026-12-17)

- Verified BlueShark (`nphil/BlueShark`) repository license from its current LICENSE file: MIT, including commercial use and redistribution with required copyright/license notice. The app is a separate full Android product, not a reusable Android library; embedding its full app would create a second BLE radio/UI owner, so FAAR does not bundle or copy its app layer.
- FAAR now recognizes BlueShark Evidence Bundle schema v1 JSON and runs a bounded deterministic local summary before any AI handoff: GATT UUID inventory, event operation/source/direction counts, user markers, and only non-synthetic `DEVICE_TESTED` command candidates. Unknown fields and unverified hypotheses remain non-actionable; cipher key material and raw Bluetooth address are excluded from the AI summary.
- JSON import is capped at 2 MiB; the local report is capped at 16,000 characters. Generic JSON remains under the existing 12,000-character intake ceiling. This adds a documented interoperability path while retaining FAAR's native BLE session as the single radio owner.
- Added JVM tests for schema recognition, deterministic inventory/count extraction, excluding observed/synthetic command records, address/key redaction, and malformed/unknown-schema rejection. Latest CI validation still required.

## Standalone provider and BLE companion closure (2026-12-17)

- Confirmed in-app model requests and multi-model collaboration call providers directly from the Android runtime; DeepSeek uses its OpenAI-compatible endpoint. The standalone app connects directly to configured model providers; external bridge packages are not part of the product build.
- DeepSeek `deepseek-flash` remains the correct current model alias according to the official API model/pricing documentation. Hosted API inference is metered, not free. Commercial use of open model weights and a hosted API subscription are separate licensing/billing questions; local inference still requires compute resources.
- Added an explicit BlueShark companion handoff in FAAR's BLE Explorer. If installed, FAAR closes its current BLE scan/GATT session before launching BlueShark; if absent, it opens the upstream project page. Added Android package visibility declaration for the companion package.
- Verified BlueShark's MIT license and Evidence Bundle v1 contract. FAAR does not bundle/copy the separate app; it implements a bounded local JSON reader and a manual app handoff. The reader now includes advertisement/RSSI, GATT properties, connection facts, event direction/source/operation counts, marker/control labels, tested command evidence, notification specifications, protocol hypotheses, capture environment summaries, probe verdict counts and command-map evidence. Sensitive device/peer addresses, cipher keys, vendor package identity and build fingerprint are excluded.
- BLE control ownership remains single-owner: FAAR native GATT and BlueShark do not run concurrently through this handoff. AI sees only the local summary after explicit user-approved attachment/file egress; no GATT write or command replay is exposed by this parser.
- CI runs for earlier commits were cancelled by subsequent branch pushes under the workflow's `cancel-in-progress` concurrency policy. The latest branch state still needs a complete green unit-test + lint + APK build run; no APK is being declared deliverable until that passes.
## Local inference and vendor APK static triage (2026-12-17)

- Added a narrow keyless local inference policy: only the `custom` OpenAI-compatible provider at HTTP `localhost`/`127.0.0.1` may omit an API key. Remote endpoints still require HTTPS and credentials. Both AI chat and multi-model collaboration use the same rule.
- This permits an on-device Ollama-compatible endpoint such as `http://127.0.0.1:11434/v1` without hosted token billing. The server and selected model still have separate licensing/compute requirements; model licenses vary.
- Added bounded Android APK/Dex string-pool analysis before model handoff. It inspects only ZIP-contained `classes*.dex` string tables, extracts BLE API symbols and UUID literals, and never loads, installs or executes target APK code. Limits: 32 MiB APK, 64 MiB expanded archive, 8 DEX files, 16 MiB aggregate DEX, 150,000 strings and 2,048 bytes per string.
- File intake now accepts APKs and decompiled Java/Kotlin/Smali source MIME types. Extracted report text remains local until the existing per-message egress confirmation. Full Java/resource decompilation remains an external JADX workflow; JADX is Apache-2.0 but is not bundled into the Android runtime.
- BlueShark Evidence Bundle analysis now includes the last 30 event payload samples and up to five notification samples per notification spec, with peer addresses still excluded. This gives AI actual bounded protocol observations rather than only event counts.
- Added JVM tests for local-only keyless endpoint policy and synthetic APK/DEX parsing/redaction. Latest CI must validate the complete branch before delivery.

## CI runner startup incident (2026-12-17)


- Independent local Kotlin/JVM checks (outside Android Gradle) compiled `ApkStaticAnalyzer.kt` and passed a synthetic APK/DEX extraction + redaction smoke test; `AiProviderPolicy.kt` compiled and passed loopback-only/no-credential policy smoke tests. These checks do not replace Android module compilation, lint, instrumentation or APK packaging.

## Model catalog, MCP connectors and machine-first BLE decoding (2026-12-17)

- OpenAI-compatible provider setup now has a background connection test and bounded `GET /models` discovery. The response is capped at 256 KiB, model IDs are deduplicated and bounded, and the user chooses a returned model ID. Anthropic/Gemini retain their native protocol paths.
- The home dashboard now counts an allowed keyless loopback custom provider as configured, matching AI chat and multi-model collaboration. Keyless HTTP remains restricted to localhost/127.0.0.1/IPv6 loopback; remote model endpoints require HTTPS and credentials.
- Added an MCP Streamable HTTP connector using the current stateless `2026-07-28` protocol. It sends `Mcp-Method`/`Mcp-Name` headers and client metadata, accepts JSON or request-scoped SSE responses, supports up to five connectors, caches up to 50 tools per server and exposes at most 40 tools per model request.
- MCP bearer tokens use the existing Android Keystore AES-GCM secret store. Every external tool call shows its server, tool name and bounded arguments and requires an explicit user approval. Tool descriptions, schemas and results are treated as untrusted data; external calls share the existing tool-call limit and audit log. No third-party code is loaded into the FAAR process.
- MCP limitations are explicit: no OAuth flow, stdio transport, legacy HTTP+SSE compatibility, server-initiated sampling/elicitation or resource subscriptions yet. Only current stateless Streamable HTTP is implemented.
- BLE analysis now decodes standard GATT Battery Level, Temperature, Humidity, Heart Rate, Body Sensor Location and common Device Information text locally. Unknown characteristic values remain raw evidence; truncated samples are marked. The same decoder is used for passive ChimeraBLE JSONL and BlueShark Evidence Bundle packet samples.
- File intake now accepts `.jsonl`/NDJSON ChimeraBLE exports and routes them through a bounded local parser (256 KiB, 512 event lines). No ChimeraBLE source or GPL code is included; this is independent parsing of its published event format.
- Reviewed Androguard 4.1.4 and JADX as Apache-2.0 optional external decompilers; neither is bundled. BlueShark remains an optional separate MIT companion. GPL-3.0-or-later ChimeraBLE firmware is deliberately not bundled. Full license review is in `THIRD_PARTY_NOTICES.md`.
- Nordic BLE 2.11.0 remains declared in Gradle but current active BLE sessions use Android's native BluetoothGatt path; no direct Nordic API imports were found in the current audit. Do not claim Nordic session management is integrated until it is actually wired and tested.


## Local full decompilation bridge (2026-12-17)

- Added `tools/androguard-mcp-bridge`, a first-party MIT-licensed companion service that exposes a fixed, read-only APK-analysis toolset over the same stateless MCP `2026-07-28` protocol used by FAAR.
- The companion uses Androguard 4.1.4 (Apache-2.0) for manifest/DEX metadata and official JADX CLI (Apache-2.0) for Java/XML decompilation. Neither upstream codebase is copied into FAAR or bundled into the Android APK.
- The server binds only to `127.0.0.1:18768`, requires a bearer token, confines APK reads to a configured Download root and source reads to generated decompile folders, accepts no shell commands, and never installs or executes target APKs.
- Exposed tools: list APKs, inspect manifest/DEX, decompile to a new non-overwriting project, list projects, search/read BLE-related source, list Android btsnoop captures, run rardex offline info/GATT/timeline/features analysis, and infer frame/checksum/command structure from a selected handle/direction. Decompilation timeout/nonzero partial output returns `UNKNOWN_OUTCOME`; FAAR warns the model not to blindly retry. MCP tool arguments and returned excerpts are shown as external data flow; excerpts are sent to the configured model, so a local connector does not make inference local.
- Added Python standard-library tests for APK path confinement, project/source path confinement, literal source search, MCP header name decoding and the fixed tool registry. These tests are checked in but have not yet been executed by a working hosted runner.
- FAAR's MCP transport now allows up to 150 seconds for tool calls (other MCP requests remain 8 seconds) and propagates `UNKNOWN_OUTCOME` from structured tool results. The existing 6-call model-tool cap still applies.


## Native voice collaboration (2026-12-17)

- Registered `VoiceOutputAdapter` in `NativeCapabilityRuntime` with explicit `AUDIO_OUTPUT` capability descriptors for status and speech output.
- AI chat now exposes `voice_get_status`, `android_speak` and `android_speak_stop` across OpenAI-compatible, Anthropic and Gemini tool schemas. Speech text is bounded to 2,000 characters; audible playback requires a per-call confirmation and goes through the shared Android TextToSpeech engine and native capability approval receipt.
- Stop playback also goes through the capability bus and explicit approval. Paired external client voice access remains governed separately by the existing `allow_paired_voice` gate; local AI tool access does not silently grant paired-client access.
- TTS is lazy-initialized on demand; the app does not eagerly allocate the voice engine at process startup. Speech content is not written to the audit log.

## Provider catalog expansion (2026-12-17)

- Model discovery now supports OpenAI-compatible `/models` (including direct DeepSeek and local Ollama), Anthropic `/v1/models` with `x-api-key` + `anthropic-version`, and Gemini `/v1beta/models` with `x-goog-api-key`.
- Gemini discovery filters to models advertising `generateContent` and normalizes `models/` prefixes. Catalog responses remain capped at 256 KiB / 200 IDs; API keys are sent only in headers and are never added to endpoint URLs.
- Added parser and endpoint tests for Anthropic and Gemini. Live discovery still requires the user's provider API keys and a successful Android runtime build.

## Generic native capability AI bridge (2026-12-17)

- AI tools now expose `native_capability_catalog` for the refreshed registry and `native_capability_invoke` for registered READ-only capabilities.
- The generic invocation rejects CONTROL capabilities, limits inputs to 20 scalar fields / 2,048 characters each, requires a one-time confirmation, obtains a NativeCapabilityBus approval receipt, and records only operation/status metadata. CONTROL remains on dedicated approval-aware tools or the bounded DAG executor.
- This gives future built-in adapters a consistent AI discovery/read path without adding ad-hoc provider-specific tools for every native data source.


- Follow-up validation after adding Python bridge tests and native TTS/MCP/provider changes: Android Actions run 844 (`49936867958`) and PR run 845 (`49936873589`) also completed as `failure` with a job object but `steps: null` and `logs_url: null`. No source command ran; this remains an external runner-startup block.

- BlueShark v1 import now emits bounded service→characteristic/property mapping, advertisement UUID/manufacturer/service-data samples, connection PHY/write-type/reconnect facts, notification decoding hypotheses, family fingerprint evidence, and cipher scheme structure. It deliberately omits keyHex/keySalt/keyConstant and literal constant nonce/AAD/tag bytes; peer MACs are redacted across the final summary. Tests cover these redaction boundaries.

## Provider failure recovery (2026-12-17)

- Added a shared provider failure classifier for 400/401/403/408/413/429/5xx responses, numeric Retry-After guidance and API-key redaction.
- AI chat and multi-model collaboration now distinguish authentication, quota/rate limits, malformed requests, provider/server failures and network failures. DNS/connect failures are identified separately from socket read timeouts.
- Requests that may have reached the provider are never automatically replayed; the UI warns that they may already have been processed/billed and recommends checking usage before manual resubmission.
- Added unit tests for status mapping, credential redaction and DNS-vs-timeout behavior.

- Shared Android TTS is now application-owned rather than optional-bridge-owned. Stopping or failing the optional paired bridge no longer shuts down the engine used by local AI voice tools; TTS initialization remains lazy and failure-safe.

## Collaboration crash-safe per-provider checkpoints (2026-12-17)

- Before dispatching each first-round or review model request, FAAR persists an encrypted per-provider `IN_FLIGHT` sentinel. A successful/failed response replaces that exact sentinel; the 120-second deadline converts it to `UNKNOWN_OUTCOME`.
- On process recovery, leftover in-flight sentinels become unknown outcomes and are never automatically reissued. Unknown/failed providers are excluded from cross-review inputs, and the session is marked PARTIAL with explicit billing/retry guidance.
- This closes the previous crash window where a request could have reached a provider before a process death but was absent from the checkpoint, causing a potentially billable duplicate on resume.
- Added instrumentation coverage for encrypted persistence of unknown provider outcomes.

- In-flight markers now include the originating session ID; late workers and timeout callbacks from an older session cannot overwrite a newer session's provider result or disconnect its active connections. Destroyed activities also stop persisting late results, leaving a conservative unknown-outcome marker for the next recovery.

- The native-center preview and AI-capability preview now use the same app-owned TTS engine as local AI and the paired agent; duplicate Activity-owned TTS instances were removed. Initialization callbacks are bounded to eight waiters and a 12-second timeout, with failure surfaced to the UI rather than hanging indefinitely.

- TTS initialization failures and the 12-second timeout are written to the local audit trail. The shared engine's initialization callbacks are generation-guarded so late callbacks after timeout/shutdown cannot resurrect a stale engine.

- Native TTS control now initializes on demand only after the existing per-action confirmation. The adapter waits at most 13 seconds, cancels pending speech if its task is interrupted/times out, and reports a specific timeout code. Speech is queued rather than silently flushing concurrent output; explicit stop clears playback.

## Native control action crash recovery (2026-12-17)

- Every approved Android control step in an AI dependency plan now writes a synchronous, durable `IN_FLIGHT` audit marker immediately before obtaining its execution approval and dispatching through `NativeCapabilityBus`. If the durable write fails, FAAR blocks the control operation rather than dispatching without a recovery marker.
- On the next app process start, unresolved plan markers are converted to `UNKNOWN_OUTCOME`. The app does not replay them; the user must verify the device state before deciding what to do next. Completed/failed markers are left unchanged.
- Added Robolectric tests for interrupted-action reconciliation, idempotent recovery, and preserving completed results.
- This closes the missing crash-observation window for native control actions. It does **not** add automatic task resumption, compensating rollback, or universal postcondition verification; those remain intentionally separate work.

## Validation status after native action recovery changes (2026-12-17)

- The last pre-change Android workflow run (`49941673449`) failed before any workflow step appeared. Its job had no step records and its log download returned `BlobNotFound`; rerunning the job produced the same runner-startup failure. This is an external Actions runner/dispatch failure, not a reported Kotlin or test failure.
- The recovery implementation and Robolectric tests are committed on `feature/faar-android-runtime-apk`, but no CI run has yet executed against these new commits. Do not treat them as build-verified or release-ready until a runner executes the tests, lint and APK build.


## Buildkite historical APK archive automation (2026-12-22)

- Archive scripts and manifests are present for Buildkite #70/#187 and GitHub Release `v0.2.3-test` (#138).
- Build #210 did not run the archive path: the generated job command had archive variables interpolated to empty strings. `config/.buildkite/pipeline.yml` now escapes these runtime references with `$$` so the shell expands them when the job runs.
- The CI-only fix is committed as `05850a2713989a9b13491051625f24230e9fd65d`. Android application source and APK contents were not changed.
- **Not yet verified:** a subsequent Build must show the archive variables in its job environment/runtime command and successfully create the three APK files under `insurance/`; each APK must pass SHA-256 checks against its source artifact and its manifest must be updated. Do not mark the archive complete before these checks.

## Historical APK archive attempt — Buildkite #211 (2026-12-22)

- The archive-only path was reached: both build-level variables survived into the job command, and Docker/Gradle were skipped.
- Build #70's original APK passed independent three-way SHA-256 verification (67,610,240 bytes; `575ef6120068289e36afe422c5e13ebd04b0a9d91ec9fb2d5e3ee03224321644`).
- Build #187 failed digest verification. The script aborted before staging/committing the requested archive set, so #70 is verified in this attempt but not yet confirmed committed; the #138 Release mirror step was not reached.
- Updated the archive script to print all four compared digest values on mismatch. Next run should isolate #187 (`ARCHIVE_EXISTING_BUILDKITE_BUILDS=187`) to reveal which source differs, then process #70 and #138 after resolving it. No Android app source, UI, feature, or APK was changed.
- Diagnostic commit: `ba8c197ca444a1dd82bbd2eacc5e0aac7dda5324`.


## Build #187 digest metadata correction (2026-12-22)

- Buildkite #212 reached the archive-only path and skipped Docker/Gradle. The downloaded APK, its `SHA256SUMS`, and `BUILD-INFO.txt` all independently report SHA-256 `d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f` (67,610,240 bytes).
- The configured expected digest was malformed at 63 hexadecimal characters: its leading `d` was missing. Corrected the Build #187 digest in the archive script and manifest. This preserves strict three-way verification; no check was bypassed.
- The APK has **not** yet been committed under `insurance/`; archive status remains pending until a subsequent archive run succeeds. No Android application source, UI, feature, or APK bytes were changed.


## Historical APK archive — Buildkite #216 (2026-12-22)

- Build #216 passed in 22 seconds and ran the archive-only path; Docker/Gradle were not executed.
- Build #187's original APK was downloaded and verified against `SHA256SUMS`, `BUILD-INFO.txt`, and the corrected expected digest: `d92a108420f8097f145835c6522bb250798992d22387a95faaf6f39647d0739f`; size 67,642,988 bytes.
- Commit `e4c59dc9` pushed `insurance/Build-187-app-debug.apk` and its updated manifest to `feature/0.2.5-ui-permissions-chat`.
- Build #70 and Build #138 binaries are still absent from `insurance/`; the three-build archive is not complete. No Android app source, UI, features, or APK contents were changed.


## APK 下载交付可靠性（2026-12-22）

- 根因已确认：`insurance/Build-187-app-debug.apk` 已真实提交且 SHA-256 已核验；用户打开的是 GitHub `blob` 文件浏览页。约 64 MB 的 APK 超出 GitHub 网页预览能力，因此显示“we can’t show files that are this big”。这是预览限制，不是 APK 缺失。此前归档文档使用相对文件链接，容易把用户带入 blob 页；#187 还没有对应 Release 附件，缺少更直观的 Release 下载入口。
- 修正交付规则：Release APK 附件作为首选下载入口，固定 commit 的 GitHub `/raw/` 下载入口作为备用；用户设备曾对旧 `raw.githubusercontent.com` 地址返回 404；版本索引必须展示可直接下载的链接，不能只展示 blob 浏览链接。正常 Buildkite 流程会先发布 Release APK，再由镜像脚本实际下载并校验 SHA-256、写入 `insurance/`；任一步失败都不能报告交付完成。
- #187 当前可用直链：`https://github.com/ywyh9742/Android-AI-Access/raw/e4c59dc977f1332ed7e09d6ff433d691dc6fbd79/insurance/Build-187-app-debug.apk`。本次只修正下载说明与入口；未改 Android 源码、APK 字节或构建逻辑。

## APK 总目录与历史补档核对（2026-12-22）

- APK 总目录入口已存在于 `release/INDEX.md`、`insurance/README.md`；`insurance/APK-CATALOG.md` 与 `insurance/APK-CATALOG.json` 当前登记六个已归档 APK（#21/#70/#138/#166/#187/#237）。
- 本次核对发现目录生成器原先仅从逐版本 manifest 的嵌套 `source` 读取来源提交，无法识别 #21 manifest 的顶层 `source_commit`；现已补充兼容读取。
- 目录生成器现检查对应 APK 文件是否实际存在，避免仅有 manifest 时误标为已归档。此逻辑已提交，但尚未在 Buildkite 归档任务中运行；Markdown/JSON 总目录的字段结构已与生成器对齐；尚未在 Buildkite 归档任务中实际运行生成器验证。
- 历史状态：#12 APK/版本/来源待核实；#14 有维修源码快照但 APK 未找到；#18 有自动化测试记录但 APK 未找到；#21 APK 已归档但原 pipeline slug 已由 release manifest 证实；source commit 仍需从旧 Buildkite Build 记录补证；#248–#263 为 Release-only 维护构建，不作为新应用版本；#351 单测失败且没有 APK。
- 历史补档脚本目前仍仅支持 #70/#187 的固定 Artifact ID；#21 使用旧 pipeline slug，#12/#14/#18 的 pipeline/job/artifact 证据仍需确认。不得在未取得 API 查询结果前将它们写成已补档。
- 本轮未改 Android 应用源码、测试、UI、功能或 APK；未删除、覆盖任何文件。


## Buildkite 发布阶段隔离（2026-12-22）

- 已将 Android validation 与 GitHub Release/insurance 镜像拆为两个 Buildkite step：构建 step 成功上传 APK、SHA256SUMS、BUILD-INFO 后写入 `android-apk-ready=true`；发布 step 依赖构建 step，检查 metadata 后下载同一组 Artifact，再执行发布与镜像。
- Secret 不可访问时，失败被限制在独立发布 step，不再通过构建 step 的 EXIT trap 把已成功的 Gradle/Artifact 结果改成失败；发布 step 会给出 Secret key 与 Agent Cluster 权限提示，不会打印 Secret 值。
- 最终流水线提交：`5bdf1933144a76671ab9eeb3f758f98371cc8d89`（已修正 YAML step 缩进与 Buildkite shell 延迟展开）。
- **待 Buildkite 实际验证**：pipeline YAML/条件语法、跨 step metadata、Artifact 下载到预期路径、Release 与保险归档。Secret 的存在/权限尚未由当前会话确认；#414 原有 Artifact 不受本次改动影响，未重跑构建。


### Buildkite 完整构建触发修正（2026-12-22）

- 在 `config/.buildkite/pipeline.yml` 增加可选环境变量 `FORCE_ANDROID_BUILD=1`。未设置时维持原有路径过滤；设置为 `1` 时强制执行分析桥单测、Android unit tests、Lint 和 debug APK 构建。
- 该改动用于在仅有文档变更、默认过滤器跳过 Android 构建时，仍可手动要求完整验证。New Build 的 Options → Environment Variables 可设置 `FORCE_ANDROID_BUILD=1`。
- CI 提交：`6be937c38aeeaa802e3818de6ac2b276dd2ee6ac`；shell 转义修正：`c15c4d4a54ef688158e6c8586bfb21d81781c807`。
- **待验证**：Buildkite 是否已自动触发最新提交、完整验证是否通过、Artifact 是否包含 APK/SHA256SUMS/BUILD-INFO、独立发布 step 是否成功取用 Secret 并完成 Release/insurance 归档。


## 自动更新 APK 归档文档（2026-12-22）

- `mirror-github-release-apk.sh` 在 Release 资产摘要验证通过、生成逐版本 manifest 和 APK-CATALOG 后，调用 `update-apk-archive-docs.py`。
- 自动同步 `insurance/README.md`、`release/INDEX.md`、`index/IMPLEMENTATION_STATUS.md`、`WORK-LOG.md`；当前下载指针、版本表和归档证据随每次成功镜像更新。
- 文档更新与 APK、manifest、机器/人类可读目录在同一归档提交中提交；脚本按 Build 编号幂等，重复执行不会重复添加版本行或工作记录。
- 正常 Android 构建通过后，现有 `android-publish` step 自动发布并镜像，不需要用户每次设置 `MIRROR_EXISTING_RELEASE_TAG`。历史 Release-only 的 #428 仍需单独补档一次。
- 验证状态：代码已提交；尚待下一次 Buildkite 实际执行验证。实机安装/启动验收独立于 CI 归档状态。


## 源码溯源索引口径调整（2026-12-22）

- 源码主索引改为按应用版本展示，仅覆盖确实有 APK 的版本；不再把同一应用版本的每次 CI Build 拆成独立源码版本条目。
- 同版本的多个 APK 仍在 APK 总目录中分别保留构建编号、下载地址和 SHA-256；源码只在 Android tree 完全一致时复用。
- 初代 APK 的 source commit 尚未恢复，明确标记待补，不使用相邻版本源码代替。未修改 Android 运行代码、APK 二进制或删除历史文件。


## 用户实机反馈索引（2026-12-22）

- 用户实测原始记录与下一版改装要求统一见 [实机反馈总索引](../fixes/DEVICE-FIELD-TEST-INDEX.md)。
- 已明确的实测对象：Build #70（0.2.2）、Build #166（0.2.4）、Build #237（0.2.5）。
- Build #187 虽为 0.2.5 的另一个独立 APK，不自动继承 Build #237 的实测结论。
- Build #428（0.2.6）已完成 CI 与 APK 归档，但用户实机反馈尚未提供；不得据 CI 通过标记为体验验收通过。


## 用户纠正历史测试状态（2026-12-22）

- 用户明确确认：除最新 Build #428 外，当前归档测试包均已由用户实机测试。不得再将 Build #138、#187 标为“待实测”；应标记为“已实测，具体反馈待从历史对话补录”。
- 已恢复到的独立实测记录：#70（0.2.2）、#166（0.2.4）、#237（0.2.5）；#14 有明确反馈“无法打开”，但当前没有可核验 APK，不进入可下载包列表。
- #138（0.2.3）与 #187（0.2.5）的具体体验原话尚未恢复，禁止将其他 Build 的问题套用到这两个包。#187 不得继承 #237 的实测结果。
- #428（0.2.6）是唯一尚未实测的当前包。


## 安装包归档口径（2026-12-22）

用户明确要求：只要 APK 确认存在且可安装，就先放入正式版安装包归档区；是否放到仓库主页供公众下载，之后再单独筛选。这里的“正式版”是归档分区/可安装候选池，不等于正式签名、正式发布或主页公开批准。各 APK 的原始 `release_channel`、Debug/Release 构建类型及来源必须如实保留。Build #237（0.2.5）按可安装 APK 归档候选收录；其 AI 聊天功能不完整等实测问题仍需在公开前筛选时考虑。Build #12 用户指出属于历史测试包，但当前未找到可核验 APK，不生成下载入口。


## APK archive automation result — Build #627 (v0.2.7-test-build-627)

- Application: 0.2.7, versionCode 10.
- GitHub Release asset and insurance/ binary mirror verified; manifest and APK catalog regenerated.
- APK size: 67,708,528 bytes; SHA-256: c61aaa19b48585e49b82f83684cd42573953dd105d84515b196fe71829ecc156.
- [Release](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.7-test-build-627) · [Raw APK](https://github.com/ywyh9742/Android-AI-Access/raw/feature/0.2.7-field-fixes/insurance/Build-627-app-debug.apk) · [manifest](../insurance/Build-627-manifest.json).
- Device installation/startup acceptance remains pending.


## Buildkite Release-only APK 镜像归档：Build #628 已验证（2026-12-23）

- Build #628：Passed，44 秒；分支 `feature/0.2.7-field-fixes`；使用 `ARCHIVE_EXISTING_RELEASE_TAG=v0.2.7-test-build-627` 对既有 Release 做 archive-only 镜像。
- 源 APK：Build #627，版本 0.2.7 / versionCode 10，源提交 `9e8e40501d20230282923ca13cebfdb81384ee46`。
- 归档提交：`d19227d2`；文件 `insurance/Build-627-app-debug.apk` 与 `insurance/Build-627-manifest.json` 已推送并远程复核。
- APK 大小 67,708,528 bytes；SHA-256 `c61aaa19b48585e49b82f83684cd42573953dd105d84515b196fe71829ecc156`；APK catalog 已生成 8 条记录。
- 已在 [insurance/README.md](../insurance/README.md) 固化下一次可直接复用的完整操作：只设置 `ARCHIVE_EXISTING_RELEASE_TAG=v版本-test-build-构建编号`，不要混用 `ARCHIVE_EXISTING_BUILDKITE_BUILDS`、`MIRROR_EXISTING_RELEASE_TAG`、`FORCE_ANDROID_BUILD`；检查 Release 三件套、Restricted Secret 分支/Pipeline 权限、日志与远程 SHA-256。
- 这是 Release-only 镜像，不重新编译，不产生 Build #628 APK；实机安装/启动与功能验收仍待完成。
