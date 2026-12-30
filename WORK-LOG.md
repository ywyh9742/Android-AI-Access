> 较早工作记录已按时间原文迁入 [2026 年历史工作日志](index/history/work-logs/WORK-LOG-2026.md)；此文件仅保留最近 20 条。
- **2026-12-30｜整理仓库剩余文档与日志** — main 与现有工作分支的 `WORK-LOG.md` 均整理为最近 20 条，较早记录原文迁入 2026 年历史日志；按工作分支当前源码更新 main 的 `index/IMPLEMENTATION_STATUS.md`，明确 0.0.20 已归档 APK/源码快照与当前 RGBA 修正源码不一致，屏幕识别修复仍未实测确认；在 `index/AGENTS.md` 与 `AI-START-HERE.md` 增加已归档版本不可覆盖、重建必须提升 versionName/versionCode 的规则。补记提交：`b4e3a88b2759ad3783532a9eb7bbcb63b98b7bb2`（修复文档死链）、`c08fb8bd6410c1cee58da169ade6c84defefedb0`（更新快速查找与文件目录）、`ad2c0b24108ec9c62b60e400e97f8f9f00270670`（合并 0.0.20 开发记录）、`dd76b4b7c421883b4540d6ddf10840bd7fa9beae`（main 移出重复版本索引）、`7176c50c47287db9b78288618ad158fc930a29d9`（main 移出已合并开发记录）、`010e446d22e08ee0da262e60e74c18e6b632f09f`（main 移出测试记录）、`71cd821afd8134833d87aac217cf2861fb27f3b3`（同步文件目录）。未修改应用源码、APK、源码快照或分支结构；未运行测试、未触发构建/CI。

- **2026-12-30｜补录 0.0.20 Redmi K80 实机界面反馈** — 用户反馈界面仍有一些优化问题；因未提供具体页面/复现步骤，仅按原意记录。同步测试记录、版本总表、manifest 与缺陷索引；既有 APK、SHA-256 和精确源码快照保持不变，未触发构建。
- **2026-12-30｜构建并归档 Android-AI-Access 0.0.20** — GitHub Actions Run 52654526530；桥接工具 9 项、JVM 178 项测试通过，Lint 与 Debug APK 构建通过；模拟器矩阵 pending；APK/SHA-256/精确源码快照已归档并核验路径、tree SHA、文件数与二进制大小；Redmi K80 实机待测。
- **2026-12-30｜0.0.20 二次代码审查补强** — 修正 JPEG 降级与 H.264 解码器共用 ImageReader Surface 的潜在 BufferQueue 多生产者冲突；改为独立 ImageReader，并屏蔽旧解码迟到帧。修正归档流程对已存在 0.0.20 开发索引行的错误拒绝，确保成功构建后替换为正式归档信息；仍待 CI 与实机验证。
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


- **2026-12-26｜整理测试构建遗留** — 修正版本索引表格格式及 0.0.11/0.0.12 实测摘要口径；确认两版本的用户实测记录存在，未错误标记为“未测试”。核对 18 个远端分支：`archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 已完全落后于 main、无独有提交；两条 0.0.11 测试分支彼此分叉，各有 4 个独有提交，暂保留；两个 recovery 分支彼此分叉，暂保留；0.2.10 测试分支包含 0.2.9 分支的全部提交并多 13 个提交；0.2.11/0.2.12 仅保留为历史分支，不列为版本归档。停用已完成归档的 0.0.11、0.2.9/0.2.10 手动恢复 workflow；将批量恢复说明改为暂停状态（Buildkite #1550 曾遇 401），明确只剩 0.0.12 APK 待处理。未删除分支、APK、源码或测试证据；未触发 CI。相关整理提交：`011ebf81e5860de88cb605dce211af495c0158e4`。

- **2026-12-26｜完成 0.0.12 APK 仓库归档** — 从 Buildkite #1497 精确 Artifact 恢复唯一 APK，核对 SHA-256 与 SHA256SUMS 一致，并验证 APK versionName=0.0.12、versionCode=7；确认源码快照 tree SHA 与来源一致。APK、sidecar、manifest、版本索引、保险目录说明及文件目录同步提交 main。

- **2026-12-30｜按 Redmi K80 / Android 16 原生崩溃堆栈修正 0.0.20 帧读取路径** — tombstone_28 定位到 `ImageReader$SurfaceImage.getPlanes → FrameSnapshotBridge.toNv21` 的 JNI SIGABRT；两个 YUV_420_888 Reader 改为 RGBA_8888 单平面读取，新增 stride/容量边界单测，并将 ImageReader 读取与释放串行化；同步 0.0.20 开发与测试记录。尚未运行 JVM/Lint/构建、模拟器或实机验证；既有 0.0.20 APK 与不可变源码快照未覆盖，未触发 CI。
