- **2026-12-25｜完成 0.0.11 UI 恢复测试版本仓库归档** — 按既有 Buildkite 历史 APK 恢复机制执行归档；恢复脚本从 #1363 的 SHA256SUMS 读取摘要并校验 APK，随后将唯一 APK 与 sidecar 提交至 main。归档提交：`c23615deb77e56b2cf212e0ad029a22d61ad7821`；APK SHA-256：`485f579489ce40807dd99a01e180e62c0d7dec429567a50ea1cf581afa037e7f`。同步更新 `release/INDEX.md`、`release/manifest.json` 与 `index/FILE-CATALOG.md`，将 APK/源码归档状态标记为已入库。来源分支 `test/0.0.11-screen-ui-recovery`，来源 commit `a5cf3ad09987a23d4690e7f206293e42f926c0b5`，Android tree SHA `2c77c04ef60e4d23c0b000fb11c43b75a2feeef7`。CI #1363 Passed；APK 内 versionName/versionCode 未从二进制独立读取。用户已确认该版本历史实测记录完整；当时日志未关联具体摘要，不应表述为设备实测未记录。未执行新构建或设备测试。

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

- **2026-12-26｜整理测试构建遗留** — 修正版本索引表格格式及 0.0.11/0.0.12 实测摘要口径；确认两版本的用户实测记录存在，未错误标记为“未测试”。核对 18 个远端分支：`archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 已完全落后于 main、无独有提交；两条 0.0.11 测试分支彼此分叉，各有 4 个独有提交，暂保留；两个 recovery 分支彼此分叉，暂保留；0.2.10 测试分支包含 0.2.9 分支的全部提交并多 13 个提交；0.2.11/0.2.12 仅保留为历史分支，不列为版本归档。停用已完成归档的 0.0.11、0.2.9/0.2.10 手动恢复 workflow；将批量恢复说明改为暂停状态（Buildkite #1550 曾遇 401），明确只剩 0.0.12 APK 待处理。未删除分支、APK、源码或测试证据；未触发 CI。相关整理提交：`011ebf81e5860de88cb605dce211af495c0158e4`。

- **2026-12-26｜完成 0.0.12 APK 仓库归档** — 从 Buildkite #1497 精确 Artifact 恢复唯一 APK，核对 SHA-256 与 SHA256SUMS 一致；确认源码快照 tree SHA 与来源一致。APK、sidecar、manifest、版本索引、保险目录说明及文件目录同步提交 main。注意：恢复流程只独立验证了 APK 字节 SHA-256，未读取 APK 内 versionName/versionCode；二进制内部版本身份仍待独立核验，源码侧 0.0.12/7 不替代该项核验。

- **2026-12-26｜核对 0.0.12 APK 来源并收敛归档状态** — 直接核验 Buildkite #1497 Artifact 列表：唯一 APK Artifact `01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1`、Job `01a2ae30-716e-4d8e-8908-621ee6d94b24`，页面显示 64.6 MB，来源 SHA-256 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`；来源分支/commit 与已入库 108 文件源码快照一致。同步 `release/INDEX.md`、`release/manifest.json`、`insurance/README.md`、`index/FILE-CATALOG.md`，把 Artifact 元数据记为来源证据，明确 APK 二进制仍未进入仓库，不伪造 sidecar 或已归档状态。尝试从当前执行环境直接取回 Buildkite 二进制失败；未改动 APK/源码/历史记录，未触发 CI。

- **2026-12-26｜完成 0.0.12 归档后的仓库状态整理** — 以 main 当前文件树和总入口规则为准，统一 `release/INDEX.md`、`release/manifest.json`、`insurance/README.md` 对 0.0.12 的归档状态；明确 Buildkite #1595 只验证 APK SHA-256 与来源 SHA256SUMS 一致，未独立读取 APK 内 versionName/versionCode，避免将源码配置误写为二进制核验。修正 `index/FILE-CATALOG.md` 中不存在的单版本恢复脚本说明，并标明旧批量恢复脚本禁止执行。核对 main 递归 Git tree 共 1,816 项（未截断），根目录结构符合既定分类；核对 20 条分支（含 main；19 条非 main），其中 `archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 均无独有提交、仅落后于 main，列为待批准清理候选。按日志规则将最旧 3 条记录原文迁入年度历史日志，根日志保留最近 20 条。未删除文件、分支、APK 或历史证据；未触发 CI、未运行构建。

- **2026-12-26｜完成仓库文档与归档逻辑一致性整理** — 修正 `release/INDEX.md` 中 0.0.12 仍显示未归档的旧段落；同步版本总表、manifest、保险目录、源码导航及 0.0.12 源码快照说明，明确 #1595 的 SHA256SUMS 校验事实和 APK 内 versionName/versionCode 未独立核验的边界。更新恢复工具说明，明确无待恢复任务且旧批量脚本禁止执行；修复保险目录 SHA-256 校验命令、源码快照相对链接、版本目录链接和追溯规则编号；更新根 README 导航、文件目录及 0.2.3 实测记录表述。核验 main Git tree 1,816 项（1,434 个文件，未截断），manifest 12 个版本条目对应的 APK/sidecar/源码 README 路径均存在，版本索引 12 行，检查的权威文档无遗留 0.0.12 未归档表述。检查 20 条分支（含 main）；`archive/0.0.12-buildkite-recovery` 与 `fixes/build-015-gradient-drawable-startup-crash` 均无独有提交，分别落后 main 40/472 个提交。用户已授权删除，但当前 GitHub 连接不支持删除分支，故未声称已删除。未修改 Android 运行代码、APK 或源码快照；未触发 CI、未运行构建/测试。

- **2026-12-26｜记录 0.0.12 用户实机测试反馈** — 根据用户对 0012 的实际使用反馈，记录三项明确 UI 问题：板块嵌套重复、缺少渐变质感、背景超出圆角边框。测试记录位于 `fixes/0.0.12_TEST_RECORD.md`，设备信息按既有设备上下文记为 Redmi K80 / Android 16；不扩大为整包验收结论。同步更新 `release/INDEX.md`、`fixes/README.md` 与 `index/FILE-CATALOG.md`。本次仅维护测试证据和索引，未修改 Android 源码，未运行 CI/构建。

- **2026-12-26｜归档 Android-AI-Access 0.0.13** — 从 Buildkite #1660 精确恢复 APK，按同构建 SHA256SUMS 校验，并独立核验 versionName=0.0.13、versionCode=8；从来源 commit 70fecf0b37822a2ef44085b6c5a272636eddec42 导出 Android tree 212d819daea81553dc91fa190ab116542966378d（108 文件），同步版本清单、索引、保险目录说明、源码导航和文件目录。CI Passed；实机测试未记录。本记录由单版本恢复任务写入。

- **2026-12-26｜校正 0.0.11 实测状态表述** — 用户已确认 0.0.11 历史实测记录完整；将 manifest 与源码快照说明改为“实测记录存在、具体摘要尚待助手关联”，并修正旧日志中“设备实测未记录”的错误表述。未补造具体测试结论，未修改 APK/源码工程，未触发 CI。

- **2026-12-26｜区分 0.2.6 实测包与唯一归档包** — 用户实测记录对应 Buildkite #428，当前仓库唯一 APK 来源为 #444；两份历史 SHA-256 分别为 `a75698faba41e070111db5b77c03e97c8227822f3f727807be74aaaf5de068be` 与 `525b35c08b6d17757d452b987ca00d0098cfeb4208bc1649b4120cb3e8d5d97a`，不一致。已在 manifest、版本总表及 0.2.3–0.2.6 归档说明中分开记录实测证据与归档二进制，不推定两者相同。未替换 APK、未删除历史反馈、未触发 CI。

- **2026-12-26｜明确 0.2.8 两次构建的测试与归档边界** — 版本实测来自 Buildkite #639，唯一归档 APK 来自 #644；两次构建 Android tree 相同，但不能据此认定 APK 二进制相同。已在版本总表和 0.2.8 源码 README 中明确：#639 的授权面板退出反馈仅属于历史测试包，#644 尚无独立设备验收。manifest 原有区分保留。未替换 APK、未触发 CI。

- **2026-12-26｜统一 0.2.7/0.2.8 源码导航中的 APK 入口** — 将两个源码快照 README 中指向旧 GitHub Release 构建编号资产的链接，改为 `insurance/` 内对应软件版本的唯一 APK 与 SHA-256 sidecar 相对路径；保留 Buildkite/Release 构建信息作为来源追溯，不再让旧外链成为取回入口。未移动或替换 APK，未触发 CI。

- **2026-12-26｜补回 0.0.11 已找回的实测摘要** — 根据用户历史明确反馈，补充“总开关、聊天界面的 UI 优化很好，但整体逻辑性很差”至版本总表、manifest 与源码快照导航。用户已确认完整历史实测记录存在；本次只补入已找回的摘要，不声称覆盖完整记录，也不补造测试设备、构建编号或未找回的细节。
- **2026-12-26｜明确版本号调整已生效并统一版本展示顺序** — 在版本编号规范、归档总说明、保险目录说明和版本总表中明确：新测试序列已从旧的 0.2.x 编号方式切换为 0.0.x，当前已使用 0.0.11、0.0.12、0.0.13；历史 0.2.1–0.2.10 保留原始身份，不重命名、不覆盖。将版本总表与 manifest 中的软件版本记录统一为历史 0.2.1–0.2.10 在前、新测试序列 0.0.11–0.0.13 在后的顺序；Buildkite 构建编号仍仅作来源追溯。未修改 APK、源码、版本身份或测试结果；未触发 CI、未运行构建。

- **2026-12-26｜撤销内部正式验证版本分类并保留历史编号槽** — 按用户决定，将内部正式验证轨道撤销，所有内部版本统一按测试版管理；保留原编号槽 0.1.0、0.2.0，并在版本总表与 manifest 中作为历史测试占位记录登记，明确当前仓库尚无可核验 APK/源码归档，不伪造来源。同步更新 AI 工作总入口、版本编号规范、版本归档索引、机器清单和工作日志。未改动历史 APK、源码快照、测试结果、分支或标签；未触发 CI、未运行构建/测试。
