> 较早记录见 [2026 年工作日志归档](index/history/work-logs/WORK-LOG-2026.md)。本文件仅保留最近 20 条任务记录。

- **2026-12-24｜精简发行索引重复内容** — 将三条版本路线（测试 `0.2.x`、正式 `0.x.0`、实际发行 `x.0.0`）集中写入 `release/INDEX.md`，删除重复的 Build 分类/安装包/源码清单段落，保留 #18 CI 细节、#21 UI 待办及各版本专属追溯记录；增加 Build #14 辅助仓库 APK 原始文件直链。将 `release/README.md` 改为简短入口，不再复制 0.2.3–0.2.6 版本表。验证：索引主表按 Build 编号排序；相关专属记录保留；未删除任何 APK、源码或历史 Release，未改 Android 运行代码、未触发构建。索引提交：`2c6c8bb5c7ad5fca78ce0eaa9d207a0b8050937c`、`697517a2ef2e3e4fa42c7c06f31137e8136bff8b`；README 提交：`03bccf0ecc5f34201c0b66b5606844ecbea6b151`。


- **2026-12-24｜修正历史 APK 镜像下载的 404** — Buildkite #1124 在 ARM64 恢复步骤中成功校验 0.2.1 候选与 0.2.2 APK，随后下载 0.2.3 时收到 HTTP 404；任务在首个 Release APK 下载处停止，未提交任何新 APK，仓库归档状态未改变。通过 GitHub Release API 核对 0.2.3–0.2.8 的实际资产 ID、文件名、大小与 SHA-256，确认资产元数据仍存在；将恢复脚本改为使用稳定的 Release Asset API（`Accept: application/octet-stream`）下载，并保留逐包 SHA-256 校验。脚本提交：`b6d09b69184441fb4086c35e4f04fa11e18811fe`。尚未重跑，下载重定向及后续推送仍待 Buildkite 验证；未修改 APK、源码快照或实测结论。


- **2026-12-24｜按软件版本清理独立构建档案** — 清理无明确软件版本归属的待核验构建记录，以及与 0.2.2 同一源码树重复的旧构建记录；保留 0.2.2 唯一 APK/源码入口、0.2.10 版本记录及必要来源字段。同步版本索引与机器清单；未删除 APK、源码快照或既有 GitHub Releases，未触发 Android 构建/测试。


- **2026-12-24｜清除独立构建档案并统一版本目录** — 将 0.2.1、0.2.7、0.2.8 源码快照目录改为软件版本号；移除无法确认软件版本的旧初始包及其构建元数据；删除独立的 0.2.2/0.2.10 构建归档说明，将必要状态并入版本总表；将 0.2.9 测试记录改为版本记录。重写源码导航、版本索引和机器清单，移除独立历史构建台账。未改 Android 运行代码，未触发构建/测试；保留既有版本 APK 下载入口和有价值的版本测试结论。


- **2026-12-24｜纠正实测记录口径并核验版本索引** — 更新 `release/INDEX.md` 与 `release/TRACEABILITY.md`：明确“未关联摘要≠未实测”，禁止将实测写成“待修缮/维修中”；用户确认已有的历史测试统一标记为已实测，缺少摘要只列为关联待办。纠正 0.2.3–0.2.6、0.2.9、0.2.11、0.2.12 的实测状态表述；将 0.2.12 Build #825 明确标为身份待核验候选，不认定为 0.2.11 或 0.2.12 的正式归档 APK。核对入口规则后仅修改索引/追溯/工作日志，未改 Android 运行代码、APK 或源码。


- **2026-12-24｜恢复版本实测摘要并纠正归档状态** — 更新 `release/INDEX.md`、`release/manifest.json`、`fixes/0.2.3-0.2.6_VERSION_ARCHIVE.md`、`fixes/0.2.9_TEST_RECORD.md` 与 APK 错发事故记录：补入 0.2.4/#166、0.2.5/#237、0.2.6/#428 的用户实测现象；补回 0.2.9 UI 回退和 0.2.10/#790 协议确认后仍跳旧控制中心的实测结论；记录 0.2.11/#819 部分修复及残留问题；明确 #825 身份冲突。0.2.3 已确认实测，不因摘要展示情况标记未测。仅修改归档文档/机器清单，未修改 Android 运行代码、APK 或源码；未运行构建。


- **2026-12-24｜复核并纠正 0.2.1–0.2.12 版本总表** — 重新以当前 main 为准检查 `AI-START-HERE.md`、release 规则、版本索引、manifest、源码导航及版本实测原始记录；发现索引中 0.2.4–0.2.6、0.2.9、0.2.11、0.2.12 仍有旧的“待关联”摘要，且 0.2.2 未区分 Build #70 版本级实测与 #776 唯一归档 APK。已同步修正 `release/INDEX.md` 与 `release/manifest.json`：分别记录 APK/源码归档、用户实测、CI、设备验收及身份待核验；明确 0.2.8 的 #639 实测不等于 #644 独立验收，0.2.10/#790 实机失败，0.2.11/#819 部分修复仍未整包通过，0.2.12/#825 身份冲突。未修改 Android 运行代码、APK 或源码；未触发构建。


- **2026-12-24｜统一用户实测反馈口径并纠正版本归档** — 按用户确认，明确用户实际使用后反馈的内容就是该版本实测结果；用户明确给出的判断按原意记录，不另设推断验收层，不将观察到的问题擅自扩大为整包不通过。修正 0.2.7、0.2.10、0.2.11 的错误验收措辞；将 0.2.12 从有效版本总表移至未确认历史线索，保留其分支与 #825 身份冲突证据。同步更新 `AI-START-HERE.md`、`release/INDEX.md`、`release/README.md`、`release/manifest.json` 和 APK 错发事故记录。manifest JSON 解析与版本分组复核通过；未改 Android 运行代码、APK 或源码，未执行构建/模拟器/实机测试。


- **2026-12-25｜修复 0.0.12 Buildkite #1428 流水线命令解析错误** — 用户提供 #1428 日志：失败于 `docker buildx build`，错误 `unable to prepare context: path "\\\\" not found`。根因为 YAML literal command block 的续行符被写成双反斜杠，Shell 将其解析为独立字面参数；Docker 镜像构建未开始，Gradle/JVM 测试、androidTest 编译、Lint 与 APK 组装均未执行，不能归因为 Android 源码失败。将 `config/.buildkite/pipeline.yml` 中 8 处命令续行统一改为单反斜杠，提交 `06044fb79817d6bacd9d0f7f3d9fa3e2604f8a48`；在 `development/android/BUILDING.md` 增加故障说明（提交 `13209676c51ed9f527f97d0cca2875564ce444b7`），更新 `release/INDEX.md`（`3fd7d5c2c587a8d37938a17697f1e5daf5553c58`）与 `index/FILE-CATALOG.md`（`9227e1d63bcb053a266e1ee4811009e7faf51108`）。#1428 页面另显示 Linux AMD64 Evaluation Plan 分钟已用尽；修复后尚未重跑，未生成 APK。当前分支提交以 `test/0.0.12-panel-logic-rebuild` HEAD 为准；Android tree SHA `57bbd3728334c5454d5bc233992916513a7d058c`。


- **2026-12-25｜修复 0.0.12 Buildkite #1436 镜像交接问题** — #1436 的 Buildx 镜像构建完成（503 秒），但其 OCI 导出/导入未使预期 tag 出现在 agent Docker daemon，随后 `docker run` 报 `Unable to find image ... locally` 并以 125 退出。容器未启动，Python bridge、Gradle/JVM、androidTest 编译、Lint 和 APK 组装均未执行；无 Artifact/APK。将 Pipeline 改为显式导出 Docker archive（`--output type=docker,dest=...`），再 `docker load`、`docker image inspect` 验证 tag，退出处理器清理临时 tar；同步 BUILDING 故障说明与 0.0.12 版本索引。Pipeline commit：`d9d227703a4df2196ee780699c2ae3840a8323da`；BUILDING：`2172637c7609282051378a2ef2ab341e49cd1ec6`；版本索引：`9de7299613b1c82f11f408db04d16d3981d76849`。未触发下一次 CI，未修改 Android 应用源码。


- **2026-12-25｜修复 0.0.12 Buildkite #1441 镜像标签解析问题** — #1441（46 秒）中 Docker archive 成功加载并报告目标 tag，但 `docker run` 仍无法解析该 tag，容器未启动；Python bridge、Gradle/JVM、androidTest 编译、Lint 与 APK 组装均未执行。Pipeline 改为从 `docker image inspect` 捕获不可变 image ID，记录镜像清单，并以 `docker run --pull=never` 按 image ID 启动；退出处理器的本地变量引用改为 Buildkite 转义形式，避免被预先展开为空。同步 `development/android/BUILDING.md`、`release/INDEX.md`。Pipeline 提交：c64ec86b70de86e775a084ee7be312c6d04e5c41；BUILDING 提交：414ae8fb1ec7a7b9e5e46df7856cd921399f9dff；索引提交：00cbf3d1810a09327b4b0821c016db7f28ff0d54。未修改 Android 应用源码，未触发下一次 CI。


- **2026-12-25｜修复 0.0.12 Buildkite #1452 容器平台不匹配** — #1452（50 秒）已成功构建、导入并检查 linux/amd64 镜像，但 linux-arm64-small Agent 的 Docker 默认按 linux/arm64 启动，报 image does not provide specified platform linux/arm64；容器未启动，Python bridge、Gradle/JVM、androidTest 编译、Lint 和 APK 组装均未执行。Pipeline 的 docker run 现显式指定 --platform linux/amd64；同步 development/android/BUILDING.md 与 release/INDEX.md。Pipeline：71006b554a4bca6909097e1b23f17802289cce70；BUILDING：dca10a994e12972787a1246fa7b6b675970e2e9b；索引：09376e76c850a4effb29625ef9107efbe6f5894d。下一次需验证 Agent 是否支持 amd64 仿真；未修改 Android 应用源码，未触发下一次 CI。


- **2026-12-25｜修复 0.0.12 Robolectric 在 Linux ARM64 的原生运行时加载失败** — Buildkite [#1461](https://buildkite.com/ywyh9742/android-ai-access/builds/1461)：Python bridge 与主源码 Kotlin 编译通过；127 项 JVM 测试启动，40 项在 `DefaultNativeRuntimeLoader.java:159` 加载原生运行时失败，错误横跨多个无关测试类。androidTest 编译、Lint、APK 组装未执行，无 APK。将测试依赖 Robolectric 从 4.14.1 升至 4.18.1；4.18 系列加入 Linux ARM64 原生运行时及 SDK 36+ 原生资源支持。未改应用源码、测试断言、AGP/Gradle/Kotlin 版本。待单次 ARM64 CI 验证；未进行模拟器/实机验证。


- **2026-12-25｜修正 0.0.12 Buildkite #1462 的过期导航测试断言** — [#1462](https://buildkite.com/ywyh9742/android-ai-access/builds/1462) 在 ARM64 上成功加载 Robolectric 4.18.1，127 项 JVM 测试中 126 项通过；唯一失败的测试无导航 Intent 地启动默认 `MainActivity`，却断言当前源码不存在的“实时屏幕会话/返回新版首页”文案。核对主界面源码后确认默认入口实际为统一首页，含 AI 接入中心、设置与屏幕视频入口；因此只修正测试断言与测试名，不改应用 UI/导航行为。同步 BUILDING 与 0.0.12 版本索引。#1462 在 JVM 测试阶段终止，androidTest 编译、Lint、APK 组装未执行，无 APK。下一步仅触发一次 ARM64 CI 验证；未进行模拟器/实机测试。


- **2026-12-25｜修复 0.0.12 Buildkite #1477 内层 Shell 引号截断** — #1477 在原生 ARM64 Agent 成功加载 Pipeline、构建并启动容器，9 项 Python bridge 测试全部通过；随后内层 `bash -lc '…'` 被 grep 正则中的单引号提前闭合，导致脚本截断、Gradle 未启动、无 APK/Artifact。将该正则改为双引号，未改变 429 定向重试策略、Gradle 任务或 ARM64 队列。Pipeline 提交 `869b4879e25a667bb329725926a8e0360e900019`；同步 BUILDING 与 0.0.12 版本索引。修复尚未经过 CI 验证；未进行模拟器/实机测试。


- **2026-12-26｜修正 0.0.12 APK 内部版本身份并记录 #1482 结果** — 先阅读当前 main 的 `AI-START-HERE.md`、工作指南、`index/AGENTS.md`、版本编号规范、文件目录、版本索引与 manifest，再核对目标分支的 Android 构建说明、Gradle 配置及版本台账。Buildkite #1482（来源 commit `56f7c9a02d232bd67120e869ff80e80969117b40`）Passed，上传 APK、SHA256SUMS 与 BUILD-INFO；但该提交 Gradle 仍声明 `versionName=0.2.2`/`versionCode=4`，因此产物不能作为 0.0.12 归档。核对历史 manifest 后发现 0.2.9 已使用 versionCode 5、0.2.10 使用 6，故将目标分支 `development/android/app/build.gradle.kts` 修正为 `versionName=0.0.12`、`versionCode=7`（不是此前误提的 5）。Gradle 修复提交 `99ab13aca73a1584bb429ec47c210fbdefbf53ae`，Android tree SHA `4b7be0aeb8431044b9f1fe118e01258fe01f04ea`；同步 `development/android/BUILDING.md`、`release/INDEX.md`、`release/manifest.json`。修正源码尚未经过 CI；未触发新构建，未将 #1482 APK/摘要写入保险归档，未生成 0.0.12 源码快照，模拟器/实机未测试。待一次单独 CI 验证修正后的 APK 身份后再完成仓库归档。


- **2026-12-26｜修复 0.0.12 批处理测试暴露的 worker permit 竞态** — 用户提供 Buildkite #1488 的测试报告：127 项 JVM 测试中 126 通过、1 失败，`batchStopsAfterAnUnknownSideEffectOutcome` 期望 `TIMED_OUT`、实际 `FAILED`；测试类共 13 项，androidTest 编译、Lint 与 APK 组装未执行。检查 `CapabilityTaskEngine` 后发现 `FutureTask.get()` 可先于 worker wrapper 的 semaphore permit 释放而返回，连续进入审批/批准执行阶段时可能瞬时耗尽 worker 容量。增加 `CountDownLatch`：正常完成后等待 worker wrapper 释放 permit，再进入下一阶段；超时则不等待，permit 仍由实际运行中的 worker 持有，避免破坏并发上限。未改测试断言、超时门限或安全策略。源码提交 `26ee5fe199b11ee927ac8f91e88ee78ec7b26a82`，Android tree SHA `92dc5404ecc424bcc1bbfb62a77270468f393db2`（133 项）。同步 BUILDING、版本索引和 manifest。未执行本地测试，未触发下一次 CI；修复待单次 CI 验证，无 APK，模拟器/实机未测试。


- **2026-12-26｜0.0.12 ARM64 CI 全流程通过（#1497）** — Buildkite [#1497](https://buildkite.com/ywyh9742/android-ai-access/builds/1497) 在 `linux-arm64-small` 上 Passed（12m05s），来源 commit `c7537ca5883a3f87295b18f195443a66f42298df`；Python bridge、JVM 单测、androidTest 编译、Lint、Debug APK 组装全部通过，#1488 暴露的 `batchStopsAfterAnUnknownSideEffectOutcome` 回归测试通过。APK Artifact 64.6 MB，Buildkite 展示 SHA-256 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`，Artifact ID `01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1`；BUILD-INFO 与 SHA256SUMS Artifact ID 已记入 manifest。源码配置为 `versionName=0.0.12`/`versionCode=7`，APK 二进制身份尚未独立读取。未能从当前工具环境取回 Buildkite Artifact；APK、sidecar、源码快照尚未提交仓库，故仍未归档。未进行模拟器/实机测试。同步 `release/INDEX.md`、`release/manifest.json`、`development/android/BUILDING.md`；待取回 APK 后核验身份、SHA-256 并完成唯一版本归档。


- **2026-12-26｜归档 0.0.12 完整 Android 源码快照** — 先阅读仓库入口、工作规则、版本规范及相关索引。以来源 Android tree `92dc5404ecc424bcc1bbfb62a77270468f393db2` 为准，将 108 个文件按 `development/android/` 原路径完整镜像至 `release/source-code/test-version/0.0.12/`，复用原 Git blob；快照说明与导航、机器清单、版本索引、文件目录及 BUILDING 已同步。源码快照提交：`d05e8561c203512619a027db926c4bd599f76025`（目录结构对齐）；文档同步提交：见各文件 Git 历史。Buildkite #1497 的 APK Artifact 与 SHA256SUMS 当前无法由工具环境取回，APK 二进制身份及 SHA-256 未核验，故 0.0.12 整体归档仍未完成；未触发 CI，未进行模拟器/实机测试。

- **2026-12-26｜复核并规范 0.0.12 部分归档状态** — 重新阅读 AI 工作总入口、版本编号/溯源规范、版本索引、manifest、源码导航、保险目录说明及文件目录。逐项比较来源 Android tree `92dc5404ecc424bcc1bbfb62a77270468f393db2` 与仓库快照：133 项路径、108 个文件，全部 108 个 blob 路径及 Git SHA 精确匹配，无缺失或额外文件。修正快照 README 路径说明，更新 `release/INDEX.md` 与 manifest，明确源码已归档、APK 与 SHA-256 sidecar 未入库、APK 二进制身份未核验；更新 `insurance/README.md` 和工作日志历史入口。未下载/提交 APK，未触发 CI，未执行模拟器或实机测试。源码快照仍是部分归档，整体仓库归档未完成。
