> 较早工作记录已按时间原文迁入 [2026 年历史工作日志](index/history/work-logs/WORK-LOG-2026.md)；此文件仅保留最近 20 条。
- **2026-12-31｜避免旧聊天记录把新口吻带回机械风格** — 区分用户表达与历史助手回复：用户的用词/节奏可作为交流参考，旧助手回复仅作上下文，不再作为模仿范本；当前口吻示例优先。同步提示词测试，候选 no-archive。
- **2026-12-31｜第二轮重做 AI 自然对话模板** — 参考 SillyTavern 的 Main Prompt + 对话历史 + Example Messages 结构，以及 Dify 的 persona prompt / ideal output 示例方法；将密集的禁令式口吻规则改为正向交流原则与多轮中文 few-shot 对话，保留 FAAR 任务执行和授权规则；移除恢复历史时插入的系统播报气泡，简化新聊天开场。只改表达层，候选 no-archive，不覆盖 0.0.22 归档。
- **2026-12-31｜重做 AI 对话模板并统一工具执行预算** — 参考 BetterAIChat 的 Chat/Plan/Build/Max 职责分层与 Maid Native 的按会话思考控制方式，新增自然对话/Agent 执行模板并移除强制报告腔；工具循环统一 8 轮、每请求 12 次调用；“深度”映射到各服务商实际最高档（GPT-6 xhigh、Claude max、DeepSeek max、Qwen xhigh、Gemini 2.5 最大预算），提高输出上限；AI 权限开关触控高度 52dp，测试同步覆盖 9 项授权。候选 CI 使用 [no-archive]，不替换 0.0.22 唯一归档。 Run 52（215 项 JVM 测试）发现提示词遗漏 allow_ai_bluetooth_data，已补齐；该次未产出 APK，归档未触碰。
- **2026-12-31｜修复大厅快捷聊天联网搜索开关缺失并启动 Android 15 实测** — 定位到开关此前只存在于独立 AiChatActivity，大厅快捷聊天面板未创建该控件；已在大厅补入共享偏好 `web_search_enabled` 的 Switch，默认关闭，并补充两入口可见性/点击/状态同步 instrumentation。Run 52948437983：桥接 9 项、JVM 204 项、Lint、Instrumentation 编译与 Debug APK 构建通过；归档步骤按 `[no-archive]` 跳过，0.0.22 唯一归档不变。候选 APK SHA-256 `2ed5e05de2a8af23f2eede9870e9165a8c313f632fdadcd4c8f764f229aad57c`。Android 15 API 35 Run 52948716830 已通过宿主/KVM 检查，UI 与 live web-search instrumentation 仍在执行；未声称模拟器或实机验收通过。
- **2026-12-30｜完成 Android-AI-Access 0.0.22 CI 与归档** — Run 52922958875；桥接 9 项、JVM 204 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。
- **2026-12-31｜修正 0.0.22 Android 15 模拟器 CI 启动环境** — Run 52890814865 在 Ubuntu 26.04.1 runner 启动模拟器失败，ADB 未发现 emulator-5554，600 秒后超时，Instrumentation 未执行；确认不是应用崩溃证据。工作流改用 Ubuntu 24.04、冷启动并启用 Emulator/QEMU verbose 日志；提交 `30a6e381fe1854294856e1734e7a49ca4fd370a6`，等待 API 35 smoke 复测。未修改应用源码、APK 或 0.0.22 归档。

- **2026-12-31｜修正 0.0.22 联网搜索开关可见性并完成候选构建** — 在聊天模型面板为开关显式设置主题色、轨道色和 48dp 触控高度；扩展 Android instrumentation 回归测试，验证 Switch 可见、默认关闭、点击与偏好保存。Run 52890814825：桥接 9 项、JVM 203 项、Lint、Instrumentation APK 编译与 Debug APK 构建通过；候选 APK SHA-256 00bca4d4229db727c963517421a180c82b40df1b3e9360bbbed2d5496bd25f48，未替换不可变 0.0.22 归档。Android 15 UI smoke Run 52890814865 仍在运行；未创建 0.0.23。

- **2026-12-30｜完成 Android-AI-Access 0.0.22 CI 与归档** — Run 52772616107；桥接 9 项、JVM 203 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。

- **2026-12-30｜纠正 AA 版本身份** — 统一 AI 接入管理总面板归入 0.0.22（versionCode 18）；按维护者授权重新构建并替换原 0.0.22 APK、SHA-256 与源码快照，清除误标版本记录。

- **2026-12-30｜完成 Android-AI-Access 0.0.22 CI 与归档** — Run 52757839764；桥接 9 项、JVM 202 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。

- **2026-12-30｜开始 Android-AI-Access 0.0.22 开发** — 基于 0.0.21 功能基线，在现有 integration 工作区增加跨服务商联网搜索工具、默认关闭的联网搜索开关、有限网页读取、来源链接与安全回归测试；CI 尚未运行，未覆盖 0.0.21/0.1.0 归档。

- **2026-12-30｜完成 Android-AI-Access 0.1.0 CI 与归档** — Run 52745252544；桥接 9 项、JVM 197 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。

- **2026-12-30｜完成 Android-AI-Access 0.0.21 CI 与归档** — Run 52732819302；桥接 9 项、JVM 197 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。

- **2026-12-30｜纠正版本编号并完成 0.0.21 同版本 UI 修复** — 按维护者要求保持 versionName=0.0.21 / versionCode 16；原生总开关关闭态仅显示提示文本、全屏按钮简化、外部设置返回恢复页面、应用信息直达系统应用详情。补充回归测试；CI 将仅产出临时 Artifact，禁用归档以保护既有 0.0.21 APK/SHA/源码快照。

- **2026-12-30｜完成 Android-AI-Access 0.0.21 CI 与归档** — Run 52723469199；桥接 9 项、JVM 196 项、Lint 与 APK 构建通过；APK/SHA-256/精确源码快照已归档；模拟器与实机待测。

- **2026-12-30｜整理仓库剩余文档与日志** — main 与现有工作分支的 `WORK-LOG.md` 均整理为最近 20 条，较早记录原文迁入 2026 年历史日志；按工作分支当前源码更新 main 的 `index/IMPLEMENTATION_STATUS.md`，明确 0.0.20 已归档 APK/源码快照与当前 RGBA 修正源码不一致，屏幕识别修复仍未实测确认；在 `index/AGENTS.md` 与 `AI-START-HERE.md` 增加已归档版本不可覆盖、重建必须提升 versionName/versionCode 的规则。补记提交：`b4e3a88b2759ad3783532a9eb7bbcb63b98b7bb2`（修复文档死链）、`c08fb8bd6410c1cee58da169ade6c84defefedb0`（更新快速查找与文件目录）、`ad2c0b24108ec9c62b60e400e97f8f9f00270670`（合并 0.0.20 开发记录）、`dd76b4b7c421883b4540d6ddf10840bd7fa9beae`（main 移出重复版本索引）、`7176c50c47287db9b78288618ad158fc930a29d9`（main 移出已合并开发记录）、`010e446d22e08ee0da262e60e74c18e6b632f09f`（main 移出测试记录）、`71cd821afd8134833d87aac217cf2861fb27f3b3`（同步文件目录）。未修改应用源码、APK、源码快照或分支结构；未运行测试、未触发构建/CI。

- **2026-12-30｜补录 0.0.20 Redmi K80 实机界面反馈** — 用户反馈界面仍有一些优化问题；因未提供具体页面/复现步骤，仅按原意记录。同步测试记录、版本总表、manifest 与缺陷索引；既有 APK、SHA-256 和精确源码快照保持不变，未触发构建。

- **2026-12-30｜构建并归档 Android-AI-Access 0.0.20** — GitHub Actions Run 52654526530；桥接工具 9 项、JVM 178 项测试通过，Lint 与 Debug APK 构建通过；模拟器矩阵 pending；APK/SHA-256/精确源码快照已归档并核验路径、tree SHA、文件数与二进制大小；Redmi K80 实机待测。

- **2026-12-30｜0.0.20 二次代码审查补强** — 修正 JPEG 降级与 H.264 解码器共用 ImageReader Surface 的潜在 BufferQueue 多生产者冲突；改为独立 ImageReader，并屏蔽旧解码迟到帧。修正归档流程对已存在 0.0.20 开发索引行的错误拒绝，确保成功构建后替换为正式归档信息；仍待 CI 与实机验证。

- **2026-12-29｜创建并修正 Android-AI-Access 0.0.19** — 基于 0.0.18 精确源码快照，精简大厅状态、原生关闭态、前置并扩大全屏开关；屏幕采集无首帧 3 秒后切换直接 JPEG，并加入系统进程退出原因诊断。首轮 Run 52513383445 的桥接与版本检查通过，Kotlin 编译发现两处新增诊断代码错误（nullable processName、MediaProjection 回调 Context 接收者），已修正；该轮未生成 APK。同步测试记录与大厅整体状态文案；修复后待下一轮单次验证。

- **2026-12-29｜归档 0.0.18 Redmi K80 实机复测反馈** — 记录界面内容仍有错误、屏幕识别仍不可用；补入屏幕采集/H.264 报告启动成功后约 4.6 秒再次出现应用进程启动的日志时间线，并明确退出原因未知。同步测试记录、版本索引与 manifest；核实模拟器矩阵已结束但三项均失败（Pixel 2/6 UI 层级读取超时，Pixel 8 脚本退出码 1）。未修改应用源码、APK、源码快照或目录结构，未触发 CI；归档内容提交：`6662e43cd6690dfc2bf61c9999222bdfc44fbb28`。

- **2026-12-29｜归档 Android-AI-Access 0.0.18** — APK/SHA-256 与精确源码快照已归档；桥接 9 项、JVM 176 项、Lint 通过；模拟器矩阵归档时进行中，Redmi K80 实机验收待执行。Run 52502313052。

- **2026-12-31｜对话口吻专项修正** — 参考 Claude、ChatGPT Friendly/Candid/Efficient、Droy Companion Chat 的表达设计，重点减少客服腔、报告腔、复述、无必要列表和机械追问；加入中文正反例测试，调整新聊天开场。只改表达，不改推理、权限或工具预算；CI 待验证，0.0.22 归档不动。
