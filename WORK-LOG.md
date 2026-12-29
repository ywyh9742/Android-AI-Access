> 较早工作记录已按时间原文迁入 [2026 年历史工作日志](index/history/work-logs/WORK-LOG-2026.md)；此文件仅保留最近 20 条。
- **2026-12-29｜创建并修正 Android-AI-Access 0.0.19** — 基于 0.0.18 精确源码快照，精简大厅状态、原生关闭态、前置并扩大全屏开关；屏幕采集无首帧 3 秒后切换直接 JPEG，并加入系统进程退出原因诊断。首轮 Run 52513383445 的桥接与版本检查通过，Kotlin 编译发现两处新增诊断代码错误（nullable processName、MediaProjection 回调 Context 接收者），已修正；该轮未生成 APK。同步测试记录与大厅整体状态文案；修复后待下一轮单次验证。
- **2026-12-29｜归档 0.0.18 Redmi K80 实机复测反馈** — 记录界面内容仍有错误、屏幕识别仍不可用；补入屏幕采集/H.264 报告启动成功后约 4.6 秒再次出现应用进程启动的日志时间线，并明确退出原因未知。同步测试记录、版本索引与 manifest；核实模拟器矩阵已结束但三项均失败（Pixel 2/6 UI 层级读取超时，Pixel 8 脚本退出码 1）。未修改应用源码、APK、源码快照或目录结构，未触发 CI；归档内容提交：`6662e43cd6690dfc2bf61c9999222bdfc44fbb28`。
- **2026-12-29｜归档 Android-AI-Access 0.0.18** — APK/SHA-256 与精确源码快照已归档；桥接 9 项、JVM 176 项、Lint 通过；模拟器矩阵归档时进行中，Redmi K80 实机验收待执行。Run 52502313052。
- **2026-12-29｜创建 Android-AI-Access 0.0.18 修复版本** — 根据 0.0.17 Redmi K80 实测反馈，修复屏幕会话入口在总开关关闭时被隐藏的问题；诊断窗口补充整体运行与设备状态、日志长按复制保护及刷新控制；调整大厅运行状态、总开关颜色、反馈取消返回和原生可配置项展示。版本配置更新为 0.0.18 / versionCode 13；新增 UI/诊断回归测试与模拟器检查。同步 0.0.17 实机失败反馈和 0.0.18 开发/测试记录。尚未执行构建、Lint、自动化、模拟器或实机验证，未生成 APK/SHA/源码快照。
- **2026-12-29｜修正 0.0.17 模拟器 APK 路径传递** — emulator-runner 将 script 多行按单独 shell 命令执行，先前 export 变量无法跨行继承；已改为 action step 级 APK_PATH 环境变量，诊断脚本只保留单行 bash 调用。

- **2026-12-29｜修正 0.0.17 模拟器诊断脚本调用** — TCG 已使 Pixel 2/API29、Pixel 6/API34、Pixel 8/API36 模拟器全部启动；三套任务均在安装 APK 前因 emulator-runner 逐行执行 script、误将 APK_PATH 行末反斜杠作为命令而 exit 127。已改为独立 export 与 bash 调用，并同步测试记录、开发记录、manifest、版本索引及保险目录说明；待重跑应用诊断。

- **2026-12-29｜归档 Android-AI-Access 0.0.17** — APK、SHA-256 与精确源码快照已归档；JVM tests 171,0,0,0、Lint 与构建通过；多机型模拟器矩阵 failure（Pixel 2 / Android 10 API 29; Pixel 6 / Android 14 API 34; Pixel 8 / Android 16 API 36）；Redmi K80 实机复测待执行。Run 52469294764。

- **2026-12-29｜修正 0.0.17 模拟器 CI 环境** — 首轮 Pixel 2 模拟器因 GitHub Linux runner 无硬件加速、且未启用 TCG 软件 CPU 仿真而无法启动；未进入 APK 安装和应用测试。已在模拟器任务设置 `ANDROID_I_WANT_MY_TCG=yes`、延长启动等待时间，并启用同一验证组的新任务自动取消旧任务，避免并行消耗。

- **2026-12-29｜修正 0.0.17 首轮测试编译错误** — 首轮构建确认应用主源码已完成 Kotlin 编译；唯一错误为新增测试直接调用 Activity 的 protected onActivityResult。已将回归测试改为反射触发回调，不改应用运行逻辑；等待下一轮构建验证。

- **2026-12-29｜完成 Android-AI-Access 0.0.17 开发修改** — 基于 0.0.16 将 0.0.11 旧版大厅 AI 直聊面板恢复到大厅；恢复原生总开关关闭时的旧版说明文字并合并为单一提示；为反馈分享返回增加页面状态恢复；将屏幕识别入口改为控制中心内页，明确授权/首帧条件，并增加 AVC 软件解码与 JPEG 直采降级；补充 UI/生命周期回归测试及 API 29/34/36 顺序模拟器诊断。版本号 0.0.17 / versionCode 12。构建与多机型验证待执行；未在 main 上开发，未创建新分支。

- **2026-12-29｜归档 0.0.16 Redmi K80 实机反馈** — 用户安装 0.0.16 后反馈：板块错误、特定情况下 UI 消失、屏幕识别无法使用。已将原意及待补充的复现条件写入 `fixes/0.0.16_TEST_RECORD.md`，并同步 `fixes/README.md`、`release/INDEX.md`、`release/manifest.json` 与 `index/FILE-CATALOG.md`。将 0.0.16 实机状态明确标记为验收未通过；根因未确认，未声称修复，未触发构建；所有修改仅在指定工作区进行。

- **2026-12-29｜完成历史归档迁移与索引校正** — 将 main 独有的 0.0.14/0.0.15 APK、SHA-256、完整源码快照、测试记录、归档指南和版本规范迁入现有工作区；补齐 0.0.14–0.0.16 版本总表、manifest、保险说明、源码导航与测试索引。0.0.16 快照清除 1,562 个 Gradle/build 生成文件，保留 118 个源码文件。归档资料已在目标工作区核对后，再清理 main 中对应归档内容；未触发 CI，未修改 Android 活动源码。

- **2026-12-29｜修复 0.0.16 构建中的两处测试编译错误** — 按 CI #52408542105 日志定位：Android 公共 SDK 不提供测试引用的 `AccessibilityServiceInfo.FLAG_DEFAULT`，测试改为验证 XML `flagDefault` 对应的 `0x1` 标志位；导航 UI 测试不再直接调用受保护的 `Activity.onResume()`，改由 Robolectric ActivityController 的 pause/resume 生命周期触发。仅修改两项 JVM 测试与本工作日志；未改应用运行源码、main 或目录结构。修复后 JVM/Lint/APK 构建待 CI 验证。

- **2026-12-26｜整合主干归档并建立统一工作线** — 从冻结的 0.0.14 开发状态创建 `integration/repository-cleanup-2026-12-26`，将旧 `main` 独有的 222 个归档文件迁入：0.0.12/0.0.13 APK、SHA-256 sidecar 与完整源码快照；保留开发线独有的 8 个文件，不以旧主干源码覆盖当前 0.0.14 工程。统一版本索引与 manifest：16 个版本槽（14 个实际软件版本、0.1.0/0.2.0 两个历史测试占位），内部正式验证轨道撤销；同步 AI 总入口、根 README、版本索引、源码导航、保险目录、文件目录、归档规则、分支规范和 0.0.14 测试记录。核对 Git tree 1,964 项（1,554 文件、410 目录）；13 个 APK 与 13 个 SHA-256 sidecar 均存在，sidecar 内容与 manifest SHA 一致；13 个历史版本源码快照路径存在，Android 文件数与版本记录核对一致（0.0.11 为 108 文件/133 路径）。旧 `main` 与 0.0.14 冻结线相差 267/118 个独有提交、76 个内容不同路径；只迁移已确认的归档数据，未整分支合并，避免覆盖当前源码。未触发 CI、未构建 APK、未运行测试；未删除分支或历史证据。GitHub 连接不提供默认分支切换和分支删除操作，`main` 退役待将统一分支设为默认后手动删除。关键整合提交：`266d0adffd78a3d8cd0154168af59c6b381e67d0`；本轮文档整理提交至 `4a4d70663ed668117ed44948c56d3c37242e08a9`。

- **2026-12-26｜整理测试构建遗留** — 修正版本索引表格格式及 0.0.11/0.0.12 实测摘要口径；确认两版本的用户实测记录存在，未错误标记为“未测试”。核对 18 个远端分支：`archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 已完全落后于 main、无独有提交；两条 0.0.11 测试分支彼此分叉，各有 4 个独有提交，暂保留；两个 recovery 分支彼此分叉，暂保留；0.2.10 测试分支包含 0.2.9 分支的全部提交并多 13 个提交；0.2.11/0.2.12 仅保留为历史分支，不列为版本归档。停用已完成归档的 0.0.11、0.2.9/0.2.10 手动恢复 workflow；将批量恢复说明改为暂停状态（Buildkite #1550 曾遇 401），明确只剩 0.0.12 APK 待处理。未删除分支、APK、源码或测试证据；未触发 CI。相关整理提交：`011ebf81e5860de88cb605dce211af495c0158e4`。

- **2026-12-26｜完成 0.0.12 APK 仓库归档** — 从 Buildkite #1497 精确 Artifact 恢复唯一 APK，核对 SHA-256 与 SHA256SUMS 一致，并验证 APK versionName=0.0.12、versionCode=7；确认源码快照 tree SHA 与来源一致。APK、sidecar、manifest、版本索引、保险目录说明及文件目录同步提交 main。

- **2026-12-26｜核对 0.0.12 APK 来源并收敛归档状态** — 直接核验 Buildkite #1497 Artifact 列表：唯一 APK Artifact `01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1`、Job `01a2ae30-716e-4d8e-8908-621ee6d94b24`，页面显示 64.6 MB，来源 SHA-256 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`；来源分支/commit 与已入库 108 文件源码快照一致。同步 `release/INDEX.md`、`release/manifest.json`、`insurance/README.md`、`index/FILE-CATALOG.md`，把 Artifact 元数据记为来源证据，明确 APK 二进制仍未进入仓库，不伪造 sidecar 或已归档状态。尝试从当前执行环境直接取回 Buildkite 二进制失败；未改动 APK/源码/历史记录，未触发 CI。

- **2026-12-26｜完成 0.0.12 归档后的仓库状态整理** — 以 main 当前文件树和总入口规则为准，统一 `release/INDEX.md`、`release/manifest.json`、`insurance/README.md` 对 0.0.12 的归档状态；明确 Buildkite #1595 只验证 APK SHA-256 与来源 SHA256SUMS 一致，未独立读取 APK 内 versionName/versionCode，避免将源码配置误写为二进制核验。修正 `index/FILE-CATALOG.md` 中不存在的单版本恢复脚本说明，并标明旧批量恢复脚本禁止执行。核对 main 递归 Git tree 共 1,816 项（未截断），根目录结构符合既定分类；核对 20 条分支（含 main；19 条非 main），其中 `archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 均无独有提交、仅落后于 main，列为待批准清理候选。按日志规则将最旧 3 条记录原文迁入年度历史日志，根日志保留最近 20 条。未删除文件、分支、APK 或历史证据；未触发 CI、未运行构建。

- **2026-12-26｜完成仓库文档与归档逻辑一致性整理** — 修正 `release/INDEX.md` 中 0.0.12 仍显示未归档的旧段落；同步版本总表、manifest、保险目录、源码导航及 0.0.12 源码快照说明，明确 #1595 的 SHA256SUMS 校验事实和 APK 内 versionName/versionCode 未独立核验的边界。更新恢复工具说明，明确无待恢复任务且旧批量脚本禁止执行；修复保险目录 SHA-256 校验命令、源码快照相对链接、版本目录链接和追溯规则编号；更新根 README 导航、文件目录及 0.2.3 实测记录表述。核验 main Git tree 1,816 项（1,434 个文件，未截断），manifest 12 个版本条目对应的 APK/sidecar/源码 README 路径均存在，版本索引 12 行，检查的权威文档无遗留 0.0.12 未归档表述。检查 20 条分支（含 main）；`archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 均无独有提交，分别落后 main 40/472 个提交。用户已授权删除，但当前 GitHub 连接不支持删除分支，故未声称已删除。未修改 Android 运行代码、APK 或源码快照；未触发 CI、未运行构建/测试。

- **2026-12-26｜记录 0.0.12 用户实机测试反馈** — 根据用户对 0012 的实际使用反馈，记录三项明确 UI 问题：板块嵌套重复、缺少渐变质感、背景超出圆角边框。测试记录位于 `fixes/0.0.12_TEST_RECORD.md`，设备信息按既有设备上下文记为 Redmi K80 / Android 16；不扩大为整包验收结论。同步更新 `release/INDEX.md`、`fixes/README.md` 与 `index/FILE-CATALOG.md`。本次仅维护测试证据和索引，未修改 Android 源码，未运行 CI/构建。

- **2026-12-29｜修复 0.0.19 第二轮构建编译错误** — GitHub Actions Run 52526035257 失败日志确认 `FaarApplication.kt` 对可空的 `ApplicationExitInfo.description` 直接调用 `.take(180)`，导致 Kotlin 编译失败。已改为安全调用并仅在非空时追加系统说明；未改变进程退出诊断逻辑。修复后自动触发的验证待完成；本轮未手动重复触发，未归档 APK。

- **2026-12-29｜修正 0.0.19 大厅状态标题回归测试失败** — Run 52527251027 中 Kotlin 主源码编译已通过，但 177 项 JVM 测试有 1 项失败：`defaultLaunchShowsDirectHallChatComposerWithoutMultiAiPanel` 在第 82 行找不到精确标题“运行状态”。核对界面发现实际标题为“核心运行状态”；将其精简为“运行状态”，不改变状态内容或功能。新一轮验证由源码更新自动触发，待结果；未生成或归档 APK。
