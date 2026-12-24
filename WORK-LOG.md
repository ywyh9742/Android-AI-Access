- **2026-12-24｜修复 Buildkite #1220 的命令续行与架构不匹配** — 根据用户提供的完整日志确认失败发生在 Docker 构建启动前：YAML literal block 中 Docker 命令使用双反斜杠，导致 Docker 将 `\\` 当成错误构建上下文（`path "\\" not found`）；同时 ARM64 队列仍请求 `linux/amd64`，页面显示 AMD64 vCPU 配额耗尽。已将 `docker buildx build`/`docker run` 的续行修正为单反斜杠，将镜像平台改为 `linux/arm64`，并修正 APK 元数据换行转义。修复记录：`fixes/0.0.11_BUILDKITE-1220-PIPELINE-FIX.md`。提交：`9aed686`、`4640330`。回读确认续行符数量正确；未在本地执行 YAML/shell 验证，未重跑 Buildkite，Gradle/测试/Lint/APK/Artifact 仍待新 CI 验证。

> 最近 20 条任务记录；更早记录按年份原文归档至 `index/history/work-logs/`。

- **2026-12-24｜审计并修正 0.0.11 页面跳转与旧面板残留** — 核对 Manifest 中全部 Activity、首页路由、屏幕授权、BLE、AI 聊天、协作页及系统设置返回路径。修复协作页在首页 onResume 时重复自动启动的问题；实时屏幕会话页增加返回新版首页入口，并移除重复的旧 AI 接入/设置首页卡片，保留专用模型配置路径。新增 `fixes/0.0.11_NAVIGATION-CONSISTENCY.md` 与 Robolectric UI 测试 `MainActivityNavigationUiTest.kt`，更新系统地图、实现状态和文件目录。提交：Home `4b55898`、MainActivity `589b74e`/`c452fb8`、测试 `c3f80fd`/`c9e66d6`、审计记录 `c72ed1c`、状态 `3b4775c`、系统地图 `caaf817`、目录 `fc7f559`。未执行 Gradle、Lint、APK、Buildkite、模拟器或实机屏幕授权验证。

- **2026-12-24｜恢复构建备份并建立分类速查导航** — 纠正此前误删普通构建产物上传步骤的问题：保留现有 ARM64 队列和历史 APK 恢复步骤，恢复 Debug APK、SHA-256、BUILD-INFO 与测试报告的 Buildkite Artifact 上传。新增 `index/QUICK-FIND.md` 按任务分类导航，并新增 `fixes/README.md`、`insurance/README.md`、`config/README.md`；同步 `index/README.md` 与 `index/FILE-CATALOG.md` 的入口。未移动或删除现有源码、APK、历史记录；未执行 CI/Android 构建，需后续运行验证 Pipeline。提交：Pipeline `c3e049f4a5f69727395515e80777f55d87901606`；分类导航 `9b6ce79e70ea384a1de9572be47b1bfb65990685`、`71d05fc0bf20ba85745ccff125c18d5b06cbfe55`、`1f51819fd91b2903bf1abedd6877fe87c752a1ac`、`082f583f298e2266c45f7eb77b7591604cba087e`。\n\n- **2026-12-24｜完成 0.2.1–0.2.8 历史 APK 镜像并核验全量仓库归档** — Buildkite #1133 Passed（1m21s），恢复脚本逐包校验 0.2.1–0.2.8 SHA-256 全部通过，并将 8 个 APK、对应 sidecar 及 0.2.1 Git blob SHA 辅助记录提交至 insurance/；远端推送成功，main 从 0332676e 更新至 57f4b208。随后读取 main 递归 Git tree（未截断），确认 0.2.1–0.2.10 共 10 个 APK 与 10 个 SHA-256 sidecar 均真实存在于仓库；十个版本源码快照均已存在。同步修正 manifest、版本索引、逐文件目录和本日志：0.2.1 标记候选包/二进制身份待核验；0.2.2–0.2.8 标记 APK+源码已入库；0.2.9–0.2.10 原归档状态保持。未把 GitHub 大文件警告（约 64.5 MB，超过推荐 50 MB）误判为推送失败；GitHub 已确认 push 成功。未修改 Android 运行代码，未触发新构建或设备测试。

- **2026-12-24｜精简发行索引重复内容** — 将三条版本路线（测试 `0.2.x`、正式 `0.x.0`、实际发行 `x.0.0`）集中写入 `release/INDEX.md`，删除重复的 Build 分类/安装包/源码清单段落，保留 #18 CI 细节、#21 UI 待办及各版本专属追溯记录；增加 Build #14 辅助仓库 APK 原始文件直链。将 `release/README.md` 改为简短入口，不再复制 0.2.3–0.2.6 版本表。验证：索引主表按 Build 编号排序；相关专属记录保留；未删除任何 APK、源码或历史 Release，未改 Android 运行代码、未触发构建。索引提交：`2c6c8bb5c7ad5fca78ce0eaa9d207a0b8050937c`、`697517a2ef2e3e4fa42c7c06f31137e8136bff8b`；README 提交：`03bccf0ecc5f34201c0b66b5606844ecbea6b151`。

- **2026-12-24｜修正历史 APK 镜像下载的 404** — Buildkite #1124 在 ARM64 恢复步骤中成功校验 0.2.1 候选与 0.2.2 APK，随后下载 0.2.3 时收到 HTTP 404；任务在首个 Release APK 下载处停止，未提交任何新 APK，仓库归档状态未改变。通过 GitHub Release API 核对 0.2.3–0.2.8 的实际资产 ID、文件名、大小与 SHA-256，确认资产元数据仍存在；将恢复脚本改为使用稳定的 Release Asset API（`Accept: application/octet-stream`）下载，并保留逐包 SHA-256 校验。脚本提交：`b6d09b69184441fb4086c35e4f04fa11e18811fe`。尚未重跑，下载重定向及后续推送仍待 Buildkite 验证；未修改 APK、源码快照或实测结论。

- **2026-12-24｜按软件版本清理独立构建档案** — 清理无明确软件版本归属的待核验构建记录，以及与 0.2.2 同一源码树重复的旧构建记录；保留 0.2.2 唯一 APK/源码入口、0.2.10 版本记录及必要来源字段。同步版本索引与机器清单；未删除 APK、源码快照或既有 GitHub Releases，未触发 Android 构建/测试。

- **2026-12-24｜清除独立构建档案并统一版本目录** — 将 0.2.1、0.2.7、0.2.8 源码快照目录改为软件版本号；移除无法确认软件版本的旧初始包及其构建元数据；删除独立的 0.2.2/0.2.10 构建归档说明，将必要状态并入版本总表；将 0.2.9 测试记录改为版本记录。重写源码导航、版本索引和机器清单，移除独立历史构建台账。未改 Android 运行代码，未触发构建/测试；保留既有版本 APK 下载入口和有价值的版本测试结论。

- **2026-12-24｜纠正实测记录口径并核验版本索引** — 更新 `release/INDEX.md` 与 `release/TRACEABILITY.md`：明确“未关联摘要≠未实测”，禁止将实测写成“待修缮/维修中”；用户确认已有的历史测试统一标记为已实测，缺少摘要只列为关联待办。纠正 0.2.3–0.2.6、0.2.9、0.2.11、0.2.12 的实测状态表述；将 0.2.12 Build #825 明确标为身份待核验候选，不认定为 0.2.11 或 0.2.12 的正式归档 APK。核对入口规则后仅修改索引/追溯/工作日志，未改 Android 运行代码、APK 或源码。

- **2026-12-24｜恢复版本实测摘要并纠正归档状态** — 更新 `release/INDEX.md`、`release/manifest.json`、`fixes/0.2.3-0.2.6_VERSION_ARCHIVE.md`、`fixes/0.2.9_TEST_RECORD.md` 与 APK 错发事故记录：补入 0.2.4/#166、0.2.5/#237、0.2.6/#428 的用户实测现象；补回 0.2.9 UI 回退和 0.2.10/#790 协议确认后仍跳旧控制中心的实测结论；记录 0.2.11/#819 部分修复及残留问题；明确 #825 身份冲突。0.2.3 已确认实测，不因摘要展示情况标记未测。仅修改归档文档/机器清单，未修改 Android 运行代码、APK 或源码；未运行构建。

- **2026-12-24｜复核并纠正 0.2.1–0.2.12 版本总表** — 重新以当前 main 为准检查 `AI-START-HERE.md`、release 规则、版本索引、manifest、源码导航及版本实测原始记录；发现索引中 0.2.4–0.2.6、0.2.9、0.2.11、0.2.12 仍有旧的“待关联”摘要，且 0.2.2 未区分 Build #70 版本级实测与 #776 唯一归档 APK。已同步修正 `release/INDEX.md` 与 `release/manifest.json`：分别记录 APK/源码归档、用户实测、CI、设备验收及身份待核验；明确 0.2.8 的 #639 实测不等于 #644 独立验收，0.2.10/#790 实机失败，0.2.11/#819 部分修复仍未整包通过，0.2.12/#825 身份冲突。未修改 Android 运行代码、APK 或源码；未触发构建。


> 最近 20 条任务记录；更早记录按年份原文归档至 `index/history/work-logs/`。

- **2026-12-25｜修复 0.0.11 渐变卡片圆角外溢并强化失败诊断** — 针对 Buildkite #1253 唯一失败的渐变圆角测试，为 glass/nature/clay 渐变背景增加 RoundedClipDrawable，将渐变与描边统一裁剪在圆角矩形边界内，避免底色/渐变绘制超出卡片轮廓；测试失败消息明确输出主题、亮暗模式和实际角点 alpha，方便 CI 日志直接定位。同步实现状态。静态核对已完成；未执行 Gradle、Lint、APK、CI、模拟器或实机验证，修复提交：`c17f91e4fec06a12bdfe32ae468df5a792576e47`。修复有效性仍待下一次 ARM64 完整 CI。



> 最近 20 条任务记录；更早记录按年份原文归档至 `index/history/work-logs/`。

- **2026-12-25｜修复 Buildkite 测试报告回传可能静默失败的问题** — 静态审查发现远程 Docker 输出目录复制失败只打印警告且返回成功，HTML/JUnit 报告上传使用 `|| true`，可能导致测试证据缺失却不影响构建结果。现将必需目录复制失败纳入失败状态，HTML 测试报告与 JUnit XML 上传改为三次重试，并要求报告文件实际存在；新增专项记录并同步构建说明、修复索引、文件目录和实现状态。仅修改 CI/文档，不改 Android 功能、界面或测试断言。未触发 CI，待集中审查结束后统一验证。

- **2026-12-25｜补齐 Android CI 的 instrumentation 测试编译覆盖** — 检查发现工程有 `src/androidTest` 测试源码及 AndroidJUnitRunner 依赖，但 Buildkite 和本地验证只执行 JVM 单测、Lint、Debug APK 组装，完全没有编译 androidTest 源码。现将 `:app:assembleDebugAndroidTest` 加入两套验证任务，并在 BUILDING 中明确区分“编译 instrumentation APK”和“模拟器执行测试”。仅涉及构建/测试配置与文档，不改应用功能和测试断言。静态修改待提交；未触发新 CI。

- **2026-12-25｜Buildkite #1285：自定义 GradientDrawable 子类仍未绘制中心底色** — #1285 执行提交 48c80ab2，122 项 JVM 测试中仍只有圆角渐变中心 alpha 失败（glass light：0/255）；Python bridge 通过，Gradle 验证因单测失败退出。复核发现此前方案仍继承 Android GradientDrawable，依赖其框架绘制实现；在当前 Robolectric raster 路径中，原生底色绘制并未形成像素。下一次改为直接继承 Drawable，使用 Canvas.drawRoundRect 分别绘制不透明底色、内缩渐变和描边，不再调用 GradientDrawable.draw 或依赖 clipPath/saveLayer。保持圆角角点透明、中心不透明的原测试断言不变；尚未运行新 CI，不能宣称修复通过。

- **2026-12-25｜修正渐变卡片像素测试的图形模式与 Drawable 类型契约** — 复核 #1286 的两项失败及当前实现：生产代码返回合法 Android `Drawable` 子类，但测试错误地把实现限定为 `GradientDrawable/LayerDrawable`；像素测试则在 Robolectric legacy graphics 模式读取 Bitmap，不能可靠验证自定义 Canvas `drawRoundRect`。仅调整测试：移除具体实现类断言并将测试命名改为实际验证的文字对比行为；只为读取真实 Bitmap 像素的圆角测试启用 Robolectric NATIVE graphics mode，保留角点 alpha=0、中心 alpha=255 两项原断言。同步构建说明、实现状态与专项诊断记录。未执行本地 Gradle/CI；需一次 ARM64 CI 验证 native runtime 和真实像素结果。

- **2026-12-25｜修复 #1287 暴露的自定义渐变背景识别缺口** — #1287 的 122 项 JVM 测试中 121 项通过，唯一失败是 glass-retro 浅色模式文字对比度。根因不是卡片颜色本身，而是对比度扫描器只识别系统 Drawable 类型；自定义渐变 Drawable 未提供其实际绘制色，因此扫描器错误回退到外层背景。为自绘 Drawable 增加一个最小颜色提供接口，返回底色与所有渐变 stops；统一扫描器优先读取该接口，保留原有渐变绘制、圆角、描边及 4.5:1 WCAG 阈值。新增回归测试验证自定义渐变的底色/stops 全部进入对比度判断。同步专项诊断、构建指南、实现状态与工作日志；未改 UI 布局或弱化断言。

- **2026-12-25｜整理 0.0.11 统一重设计计划** — 建立独立分支 `design/0.0.11-unified-experience`；核对当前 0.0.11 的 `FaarHomeActivity` 启动结构及旧参考分支 `feature/0.2.6-ai-chat-redesign` 的 `FaarControlCenterActivity` 五入口结构。将旧参考的“大厅/原生/接入/聊天/设置”作为待样本复核的导航起点，明确页面归属、共享视觉规范、功能保留清单、状态唯一来源和单次 CI 交付流程。新增 `development/android/REDESIGN-PLAN-0.0.11.md` 与 `APP-EXPERIENCE-0.0.11.md`，同步快速查找和文件目录。仅整理规划文档，未修改应用源码、未删除 APK、未运行 CI；已定位 0.2.6 仓库 APK、SHA-256、源码快照和旧五入口控制中心；尚未完成 APK 画面级检查。下一步核对样本页面与逐项路由/功能矩阵。提交：`ddf172b2`（计划文档）、`fcd4cbe0`（统一体验规范）、`19e0b818`（初始规范）。

- **2026-12-25｜启动 0.0.11 五入口统一重设计** — 在独立分支 `design/0.0.11-unified-experience` 对照候选分支 Manifest、`FaarHomeActivity`、`MainActivity`、`AiChatActivity`、BLE 工作区、服务/存储 owner 和现有测试，新增 `FEATURE-ROUTE-MATRIX-0.0.11.md`，逐项记录入口、源码归属、状态源、授权边界与测试证据。底部导航统一为“大厅/原生/接入/聊天/设置”；大厅移除重复的模块入口，原生页补回实时屏幕会话、BLE 探索器和无障碍入口（运行总开关暂停时仍可查看/进入）；设置页集中提供权限中心、MCP 和活动记录入口。保留原有子工作区、Activity/Service、Manifest 权限、数据存储、协议和授权逻辑；新增导航、原生入口、设置路由回归测试，未删除或弱化既有测试。同步统一体验契约、重设计计划、文件目录和快速查找。提交：`8f1319e2`、`a7debc2d`、`0c02d3bc`、`085954ed`、`1fc98cb6`、`8cc8a0e8`、`309427ba`、`ff4d600b`、`1fc93750`、`5787a329`。本轮未运行 Gradle、Lint、APK、Buildkite、模拟器或实机测试；未触发 CI。旧 0.2.6 APK 的实际画面级检查仍未完成，后续需继续核验视觉、已知渐变测试问题与页面可用性后，再进行唯一一次完整 CI。

- **2026-12-25｜补齐原生子工作区异步刷新与权限入口唯一归属** — 复核导航重排后的实际渲染路径，发现原生能力状态异步返回会清空初始内容，因此将实时会话、BLE 探索器和无障碍入口收敛为共享渲染函数，确保设备状态刷新后仍然可见；同时移除偏好设置页重复的权限开关/系统跳转，权限状态统一由权限中心管理。系统地图补充五入口归属。提交：`b226eed6`、`175be066`、`04b3fd70`。未运行测试或 CI。

- **2026-12-25｜补齐接入页能力目录回归并同步协议导航说明** — 接入页回归测试增加 AI 能力目录可达性断言；系统地图、体验契约和协议说明统一使用“设置 → 权限与授权”作为权限中心路径，未更改本机通信端口、消息字段或授权协议。提交：`c7b978a6`、`8828815a`、`969e3774`、`09d09615`。未运行测试或 CI。
