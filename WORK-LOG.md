> 较早工作记录已按时间原文迁入 [2026 年历史工作日志](index/history/work-logs/WORK-LOG-2026.md)；此文件仅保留最近 20 条。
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

- **2026-12-26｜启动 0.0.13 UI 结构与视觉修复** — 以 0.0.12 精确源码 commit `c7537ca5883a3f87295b18f195443a66f42298df` 为开发基线；先将 0.0.12 用户实机反馈记录同步到本分支。重构 `FaarControlCenterActivity` 的配置/系统授权目录，移除重复标题和始终展开的外层折叠卡片，直接展示单层目录行，并移除已无调用点的旧目录渲染器；为八种主题补齐多色渐变；为大厅、主页及主要卡片容器启用圆角轮廓裁切；增加渐变层与圆角半径回归测试。将内部版本更新为 `0.0.13` / versionCode `8`，同步当前 ARM64 Buildkite Pipeline、Dockerfile 与构建说明。当前已提交源码修改，尚未运行 JVM 测试、Lint、APK 构建或实机验证；下一步先检查差异并执行一次 CI。

- **2026-12-26｜开发 Android-AI-Access 0.0.14 主题与运行总开关修复** — 基于 0.0.13 来源 commit `70fecf0b37822a2ef44085b6c5a272636eddec42` 创建分支 `test/0.0.14-interactive-theme-refresh`。恢复 0.0.11 横向运行总开关及对应服务启停/授权撤销逻辑；瑞士极简主题卡片改为纯色，其余七种主题加强渐变层次；移除圆角渐变下方矩形 ColorDrawable 底层，避免其绘制到圆角外；Gradle 版本更新为 0.0.14 / versionCode 9，并增加主题与圆角底层回归测试。记录 0.0.13 用户实测反馈，新增 0.0.13/0.0.14 测试记录及索引。设计参考 Figma Glassmorphism 与 LogRocket Neumorphism。代码提交：`1bf4015987630169021d11eff5fea44d9e289bc8`。JVM 测试、Lint、APK 构建、模拟器/实机验证均未执行；未触发 CI。

- **2026-12-26｜继续完善 0.0.14 UI 与运行状态可靠性** — 对照 0.0.11 原始首页总开关实现，保留既有偏好键、服务启动入口和授权撤销边界；为异步启动增加代次保护，避免快速切换时旧任务覆盖新状态，启动失败时回滚总开关并撤销配对自动化/语音/高权限授权。为首页整页动态视图递归启用圆角背景自身的 Outline 裁切，且只对带圆角背景的容器启用裁切，不改变普通布局容器阴影；增加八主题明暗模式圆角 Outline 回归测试。同步 0.0.14 测试记录、版本索引、manifest 与文件目录。源码提交：`297d04b3622133d6d0216d073baddf0a9cf9eea2`；manifest 提交：`3d44bc4af679dd63f7db90e1d9f851d7259c3519`。JVM 测试、Lint、APK 构建、模拟器/实机均未执行；未触发 CI，尚无 APK。

- **2026-12-26｜将 0.0.14 圆角裁切修复扩展到全应用主要页面** — 将裁切逻辑抽为 `FaarAppearance.applyRoundedClipping()` 共享工具，在首页工作区、AI 主界面/聊天、原生能力控制中心每次渲染及协议页面接入；仅对自带圆角 GradientDrawable/RippleDrawable 背景的视图启用 Outline 裁切，普通容器保留原始阴影与溢出行为。新增共享裁切行为测试。应用源码最新提交：`0dcf9b9224bce3325b9ff97097f936b366feb58b`；主题/裁切回归测试提交：`113752bba8b4def24ff101afcfb11172abfb3ac4`；manifest 已同步来源提交。JVM 测试、Lint、APK 构建、模拟器/实机均未执行；未触发 CI，尚无 APK。

- **2026-12-26｜补齐 0.0.14 全页面圆角裁切与 AI 文字对比度** — 将共享圆角裁切接入 `FaarHomeActivity`、`MainActivity`、`FaarControlCenterActivity` 每次完整渲染及 `FaarLegalActivity`；修正协议页重复调用；AI 主界面/聊天完成布局后追加渐变感知文字对比度校正。测试覆盖八主题明暗模式圆角 Outline、裁切工具行为和各渐变停止色对比度。应用源码最新提交：`e4d532dd1f5c8a140ef5bc36f7f443d6a68c170c`；manifest 已同步。静态源码核对完成；JVM 测试、Lint、APK 构建、模拟器/实机均未执行；未触发 CI，尚无 APK。

- **2026-12-26｜统一 0.0.14 主要交互控件的触控反馈** — 新增 `FaarAppearance.applyInteractiveFeedback()`，按控件圆角生成 Ripple 遮罩；接入首页工作区卡片、AI 主界面主要操作按钮和原生能力控制中心按钮，保持涟漪不越过圆角。首页交互反馈改用共享实现；增加 Ripple 前景回归测试。应用源码提交：`e2bbc625a3b48ecb9571fbf309d763071c6e7dbf`；回归测试提交：`a28b4bcf055a47fa5745892c730aa9dc611b5e7b`；manifest、版本索引、测试记录、文件目录已同步。未运行 JVM 测试、Lint、APK 构建或设备测试；未触发 CI，尚无 APK。

- **2026-12-26｜为 0.0.14 建立八套主题差异化交互语言** — `FaarAppearance.kt` 新增八种独立交互参数与 StateListAnimator：瑞士精准轻触、纸感压印位移、终端快速脉冲、玻璃悬浮抬升、自然柔性回弹、复古硬边瞬击、柔陶压缩形变、OLED 边缘微光；各自配置涟漪强度、遮罩圆角、缩放/位移/层级和动画时长。共享机制接入首页、AI 主界面/聊天、原生能力中心和协议页可点击目标；保留 Switch、EditText、SeekBar 原生反馈。主题描述、测试记录、版本索引、文件目录和 manifest 已同步。源码提交：`45177b9d236c7289cf1d412f6429f71d2ba56103`；测试提交：`67b0ab04cc0edfdd721d97e13b0eba17ed92e3b5`；manifest 提交：`981d11a8d8ac9baeac38e27a71b413591658ff52`。新增参数唯一性、交互动画安装和原生控件保护测试；尚未运行 JVM、Lint、构建或设备测试，未触发 CI，无 APK。

- **2026-12-26｜细化 0.0.14 八套主题的独立动作反馈** — 将主题交互参数从单一缩放扩展为 X/Y 独立缩放、横纵位移、按压透明度、Z 层级、涟漪强度/遮罩和时长；终端采用快速横向脉冲，柔陶采用横向鼓起与纵向压缩，复古采用下压瞬击，玻璃采用放大抬升，其他主题各有独立节奏。补充双轴动作/透明度测试，并同步测试记录、版本总表和 manifest。源码提交：`70cf76caea7b4fa7bfa0f257965bb9871b3c72ad`；测试提交：`8cda6019bc7be1b371f259168e3e6d02114b4c74`；manifest 提交：`5b784772d77a490e741517d3ab1c9d610f92ead1`。未运行 JVM、Lint、构建或设备测试；未触发 CI，无 APK。

- **2026-12-26｜审查 0.0.14 主题交互并吸收高级交互设计原则** — 阅读仓库总入口、工作指南、文件目录、Android 结构、系统地图及版本记录；参考 Apple Design Awards 2026 与 Core77 2026 Interaction 案例，提炼触觉控制、层次材质、状态因果清晰和动效克制原则。代码审查发现旧回归测试仍错误期待已移除的 LayerDrawable；修正为验证单层圆角材质。修复主题动画覆盖既有 StateListAnimator、将禁用态 alpha/自定义缩放位移硬重置、嵌套可点击容器重复动画及自定义 foreground 被覆盖的问题：动画以控件原始状态为基准，保留原生动画，嵌套父容器只保留涟漪、由最内层目标执行按压动画。新增回归用例，FaarAppearanceStyleTest 共 32 项，尚未执行。同步 0.0.14 测试记录、版本索引和 manifest；源码提交 a8e52b651c9330272659a8b6ef332b32901ef613，测试提交 1c4c3cda890c39f464c222d8b01e7d82de80bd47，测试记录 727a45d639ff02a570df2971aeb7933461f904c6，版本索引 4eac7b3c71fd56972dcdb1414269ebedbd2695ea，manifest 97a058de2a919ba14c63f3087caa62ca8273d886。未运行 JVM/Lint/构建/模拟器/实机，未触发 CI，无 APK。

- **2026-12-26｜修正 0.0.14 页面交互遍历时序** — 继续逐页审查发现首页在创建正文/底部导航之前、AI 页面在 newRoot() 刚 setContentView 后就执行全局交互遍历，导致后续生成的控件可能漏掉主题动画与圆角裁切。将首页共享遍历移至页面与导航创建完成后；AI 页面改为同步页面构建结束后延迟执行。同步 0.0.14 测试记录、版本索引、manifest。首页源码提交 9f3a7958e34772ef92d6d7cb1b73eba0523b1fae，AI 页面源码提交 eb87e9d046669162cc3f4006eb9b823e968c835b，测试记录 5702bb5ba0b875e08148bca24e0d17a763d8fbd5，版本索引 e8ee9f7c7e94c2f11ebdba4d89782cc3882aa236，manifest 1cc21637968c5aa9ae0337535d0cb04b1c75d8e9。未运行测试/Lint/构建/设备验证，未触发 CI，无 APK。

- **2026-12-26｜补齐 0.0.14 自定义前景控件的主题动效** — 进一步细化全局交互遍历：将按压动画与 Ripple 的缺失状态独立判断，控件已有自定义 foreground 时仍保留原前景并补齐缺失动画；已有 StateListAnimator 时仍可单独补齐 Ripple。新增对应回归测试，FaarAppearanceStyleTest 共 33 项源码测试，尚未执行。同步测试记录、版本索引和 manifest。源码提交 ef018a80cc40c78d8972cffa7cba55a14923f53a，测试提交 20c657b34e44e8f715e883e100c590bce981315d，测试记录 f237cb55c3ab33847a68f5a3905b1ce66ca6bfd9，版本索引 149294848cc6ca27d75ae27fa767524173e0c52b，manifest ff8c2b181721ca236628e05749cc70b55ed46cf8。未运行 JVM/Lint/构建/模拟器/实机，未触发 CI，无 APK。





