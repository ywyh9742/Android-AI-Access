# 软件版本归档索引

> **版本编号分内外两套。** 内部测试使用 `0.0.x`，内部正式验证使用 `0.x.0`；只有真正对外发行才使用带 `v` 前缀的独立编号（如 `v1.0.0`、`v1.0.1`、`v1.1.0`）。内外编号通过发行映射关联，不互相改写。历史 APK `0.2.1–0.2.10` 保留原始身份。完整规则见[版本编号规范](VERSIONING.md)。CI 构建编号、Job、Artifact、流水线运行记录都不是软件版本。


## 实测记录口径（强制）

- **实测记录是否存在，与索引当前能否展示出摘要，是两回事。** 用户已明确确认各软件版本的实测记录完整；不得因为当前索引没有关联到原始反馈、截图或日志，就写成“未实测”“没有实测记录”或“实测不存在”。若当前页面未能展示，应明确这是助手尚未正确检索/关联，不能归咎于用户记录缺失。
- **实测不是修缮状态。** 实测栏只记录该版本实际执行过的测试及结果，不使用“待修缮”“修缮中”“维修中”等状态描述实测本身。测试发现的问题，作为后续版本的修复目标单独记录；不能把前一版本的实测结果改写成修缮状态，也不能因后续版本准备修复就推定问题已经解决。
- **用户反馈就是实测结果。** 用户实际使用后告诉我的内容，直接作为该版本的实测结果记录；如果用户同时给出通过、不通过或其他判断，也按原话记录。不得另设一层“验收结论待确认”，不得擅自把某项问题扩大成整包不通过，也不得把用户明确给出的结论弱化成单纯现象。
- 实测反馈摘要若当前未正确关联，应标明“助手尚未正确关联”，不能写成用户记录缺失或未实测。
- CI/自动化、模拟器、实机和用户实测反馈分别记录；任何一项不得代替另一项。

## 版本总表

| 软件版本 | APK 归档 | 源码归档 | 用户实测摘要 |
|---|---|---|---|
| **0.2.1**（历史候选） | [候选 APK](../insurance/Android-AI-Access-0.2.1-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.1-test.sha256) | [源码快照](source-code/test-version/0.2.1/README.md) | 已实测；历史模拟器在法律页启动阶段崩溃。APK 内部版本身份待核验。 |
| **0.2.2** | [唯一 APK](../insurance/Android-AI-Access-0.2.2-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.2-test.sha256) | [源码快照](source-code/test-version/0.2.2/README.md) | 已实测：可打开、未观察闪退；应用名称、圆角贴图、屏幕识别及面板布局存在问题。 |
| **0.2.3** | [唯一 APK](../insurance/Android-AI-Access-0.2.3-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.3-test.sha256) | [源码快照](source-code/test-version/0.2.3/README.md) | 已实测；完整历史记录存在，摘要由助手继续关联。 |
| **0.2.4** | [唯一 APK](../insurance/Android-AI-Access-0.2.4-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.4-test.sha256) | [源码快照](source-code/test-version/0.2.4/README.md) | 已实测：界面无渐变、观感较差；权限面板分类错误。 |
| **0.2.5** | [唯一 APK](../insurance/Android-AI-Access-0.2.5-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.5-test.sha256) | [源码快照](source-code/test-version/0.2.5/README.md) | 已实测：原生界面逻辑有少量问题；AI 聊天面板观感差且功能不完整。 |
| **0.2.6** | [唯一 APK](../insurance/Android-AI-Access-0.2.6-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.6-test.sha256) | [源码快照](source-code/test-version/0.2.6/README.md) | 已实测：主开关过大、卡片背景越界、文字对比不足、聊天和屏幕功能有问题。 |
| **0.2.7** | [唯一 APK](../insurance/Android-AI-Access-0.2.7-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.7-test.sha256) | [源码快照](source-code/test-version/0.2.7/README.md) | 已实测：配置混乱、屏幕识别不可用、入口闪退、聊天观感和主题对比有问题。 |
| **0.2.8** | [唯一 APK](../insurance/Android-AI-Access-0.2.8-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.8-test.sha256) | [源码快照](source-code/test-version/0.2.8/README.md) | 已实测：屏幕检测授权成功后，随后退出授权面板；不推断为整个应用闪退。 |
| **0.2.9** | [唯一 APK](../insurance/Android-AI-Access-0.2.9-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.9-test.sha256) | [源码快照](source-code/test-version/0.2.9/README.md) | 已实测：界面回退旧版原生控制中心，并出现“连接/启用”操作。详见[测试记录](../fixes/0.2.9_TEST_RECORD.md)。 |
| **0.2.10** | [唯一 APK](../insurance/Android-AI-Access-0.2.10-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.10-test.sha256) | [源码快照](source-code/test-version/0.2.10/README.md) | 已实测：同意协议后仍进入旧控制中心。详见[测试记录](../fixes/0.2.10_TEST_RECORD.md)。
| **0.0.11**（内部测试恢复 UI） | [唯一 APK](../insurance/Android-AI-Access-0.0.11-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.11-test.sha256) | [完整 Android 源码快照](source-code/test-version/0.0.11/README.md) | 仓库内 APK 与源码均已归档；CI #1363 Passed（JVM 单测、androidTest 编译、Lint、Debug APK）；设备实测尚未记录。 |
| **0.0.12**（内部测试开发中） | 暂无 APK | 开发分支，尚未形成不可变源码归档 | 正在恢复 0.2.8 面板与历史功能，并吸收 0.0.11 的 UI 优化。 #1488（来源 commit `d66151db5748abaf3e1f3acd05be75f6c58f1682`）在 ARM64 上执行 127 项 JVM 测试，126 通过、1 失败：`CapabilityTaskEngineTest.batchStopsAfterAnUnknownSideEffectOutcome`，断言期望 `TIMED_OUT`、实际 `FAILED`；androidTest 编译、Lint、APK 组装未执行。源码分析发现 FutureTask 结果发布早于 worker wrapper 释放 semaphore permit，连续执行“初始检查→审批→批准后执行”可能瞬时耗尽 worker 容量。已在 `CapabilityTaskEngine.kt` 增加 worker 退出同步，保留超时 worker 的 permit 直到其真实退出；修复提交 `26ee5fe199b11ee927ac8f91e88ee78ec7b26a82`，Android tree SHA `92dc5404ecc424bcc1bbfb62a77270468f393db2`（133 项）。该修复尚未经过 CI 验证；无 0.0.12 APK，未进行模拟器/实机测试。#1458 ARM64 AAPT2 覆盖有效；#1459 ProjectionService 诊断字段已补齐；#1460 帧新鲜度接口已补齐；#1461 Robolectric ARM64 原生运行时问题通过升级 4.18.1 解决；#1462 127 项 JVM 测试中 126 项通过，唯一失败的过期导航断言已修正。#1466 Python bridge 与 Kotlin 编译通过，但依赖解析 nativeruntime-dist-compat:1.0.20 时 Maven Central 返回 HTTP 429，JVM 测试尚未执行，无 APK。Pipeline 已增加最多 3 次、仅对 HTTP 429 生效的 Gradle 重试（20s/40s 间隔），其他失败不重试；待单次 CI 验证。尚无 APK，未进行模拟器/实机验证。 #1477 Pipeline 插值与 ARM64 容器启动成功，9 项 Python bridge 测试通过；但内层 bash 脚本被 grep 表达式中的单引号提前截断，Gradle 未启动，无 APK。已将表达式改为双引号，待单次 CI 验证。 |

## 仓库归档核验（2026-12-24，Buildkite #1133）

已从 main 递归 Git tree 核验：0.2.1–0.2.10 共 **10 个 APK + 10 个 SHA-256 sidecar** 均实际存在于 insurance/；0.2.1–0.2.8 在 #1133 恢复任务中逐包 SHA-256 校验通过，0.2.9–0.2.10 此前已校验。十个版本对应源码快照均位于 release/source-code/test-version/<版本>/。0.2.1 仍为候选包，APK 内部版本身份未核验，不提升为确认版。

[打开仓库内 APK 归档目录](../tree/main/insurance/)

## 版本清理说明

用户决定不再保留 0.2.11 与 0.2.12 版本归档。两者已从版本总表、源码导航和机器清单移除；Buildkite 历史运行与远端源码分支不在本次仓库归档清理范围内。

## 版本分类

- **内部测试版：** `0.0.x`，仅用于内部开发、测试和修复。
- **内部正式验证版：** `0.x.0`，用于内部完整验证与发行候选确认，不对外显示为发行号。
- **实际发行版：** 仅真正对外发行时分配 `vX.Y.Z`，例如 `v1.0.0`、`v1.0.1`、`v1.1.0`；按语义版本规则递增。
- 内部版本与外部发行版本分别记录，并在 manifest 中建立映射；未实际发行不得预占外部编号。
- 历史 APK `0.2.1–0.2.10` 保留原始身份，不追溯改名。

## 外部发行映射

目前尚无已确认的对外发行版本。未来每次实际发行时，在版本总表与 [manifest.json](manifest.json) 中记录外部 `vX.Y.Z`、对应内部正式验证版本、精确源码 commit/tree、APK 内 `versionName/versionCode`、SHA-256 和仓库内归档路径。内部测试包与正式验证包不得标注外部 `v` 版本号。

## 归档边界（强制：必须在本仓库内）

每个软件版本只保留一个唯一 APK，APK 二进制、SHA-256 校验文件、对应完整源码快照、版本索引和测试记录必须实际存放在本仓库 Git 文件树中。推荐统一使用 `insurance/` 存放唯一 APK 与校验文件，使用 `release/source-code/test-version/<软件版本>/` 存放对应源码快照；索引只链接本仓库路径。

**以下情况一律不算完成仓库归档：** 只有 GitHub Release 资产（未进入 Git 文件树）、Buildkite/GitHub Actions Artifact、其他仓库中的 APK、外部网页/下载链接、临时签名 URL，或仅记录源码 commit 而未保存源码快照。它们可以保留为来源追溯信息，但不能成为用户取回 APK/源码的必经入口。不得要求用户再去 Buildkite、其他仓库或其他网站寻找归档文件。

每个版本必须分别标记 APK 是否已进入本仓库、源码是否已进入本仓库；两者任一缺失，整体状态就是“仓库内归档未完成”，并列出明确缺项。不得用 Release 资产或链接将状态写成“已归档”。同一软件版本只保留一个仓库内 APK，不按构建编号复制。测试结果直接归入对应软件版本；CI、模拟器和实机结果分开记录。

APK 归档用于备份、还原和查找，不等于公开发行；不以 GitHub Releases、Buildkite 或其他外部页面作为归档存储。

## 交付门禁

交付 APK 前核对目标软件版本、来源分支和完整 commit、APK 内版本号、Manifest 启动入口及下载 Artifact 对应关系。任一项不符或未知，不交付。CI 通过不等于模拟器或实机通过。

相关版本级测试与设备反馈见 [0.2.7/0.2.8 版本记录](../fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md)、[0.2.3–0.2.6 版本归档记录](../fixes/0.2.3-0.2.6_VERSION_ARCHIVE.md)。


## 0.0.11 仓库归档核验（2026-12-25）

- 来源分支：`test/0.0.11-screen-ui-recovery`
- 来源 commit：[`a5cf3ad09987a23d4690e7f206293e42f926c0b5`](https://github.com/ywyh9742/Android-AI-Access/commit/a5cf3ad09987a23d4690e7f206293e42f926c0b5)
- Android 源码树 SHA：`2c77c04ef60e4d23c0b000fb11c43b75a2feeef7`（133 项路径；精确源码快照已提交）
- CI 来源：[#1363 Passed](https://buildkite.com/ywyh9742/android-ai-access/builds/1363)
- APK 与 SHA-256 sidecar 已进入本仓库 `insurance/`；SHA-256：`485f579489ce40807dd99a01e180e62c0d7dec429567a50ea1cf581afa037e7f`。
- 归档提交：[`c23615deb77e56b2cf212e0ad029a22d61ad7821`](https://github.com/ywyh9742/Android-AI-Access/commit/c23615deb77e56b2cf212e0ad029a22d61ad7821)。
- APK 内 `versionName/versionCode` 尚未从二进制独立读取；CI 通过不代表设备实测通过。

## 0.0.12 开发记录（2026-12-25）

- **面板结构基线：** 历史测试版 0.2.8，来源 commit `df23224c6a822a9848be04273beef8354f6faa00`，Android tree SHA `cfee1275f0477e72f855e205c63728dd0fca9c72`。使用其控制中心分区、配置目录、授权目录和权限边界作为结构依据；不是 0.0.8。
- **视觉与交互参考：** 内部测试版 0.0.11，来源 commit `a5cf3ad09987a23d4690e7f206293e42f926c0b5`，Android tree SHA `2c77c04ef60e4d23c0b000fb11c43b75a2feeef7`。保留 0.0.11 的界面质感与交互优化，不继承其被精简掉的功能。
- **已写入开发分支的源码改动：** 恢复控制中心运行状态、配置/授权目录、大厅 AI 内嵌聊天、独立系统权限与 AI 操作权限页面；总开关采用 0.0.11 的紧凑横向样式，聊天消息气泡保留 0.0.11 的视觉风格；恢复多模型选择、手动模型录入、完整目录导入及不保存密钥的持久化 last-known-good 模型缓存；完整聊天页恢复思考强度、多会话历史抽屉、会话切换/删除和入口草稿参数；八套主题的深浅配色已重新校准，并保留文字对比度约束。
- **开发分支：** [`test/0.0.12-panel-logic-rebuild`](https://github.com/ywyh9742/Android-AI-Access/tree/test/0.0.12-panel-logic-rebuild)。
- **Android 源码树：** `ef3d2a6210b08bb785a28fb8d120319f3957cd96`（本次 AAPT2 覆盖修改前的 Android 工程树；不是不可变版本归档）。
- **CI 记录：** Buildkite [#1428](https://buildkite.com/ywyh9742/android-ai-access/builds/1428) Failed（33 秒）：YAML 命令块中的双反斜杠续行导致 Buildx 参数解析失败；未进入 Android 验证。已修正为单反斜杠续行（pipeline commit `06044fb79817d6bacd9d0f7f3d9fa3e2604f8a48`）。Buildkite [#1436](https://buildkite.com/ywyh9742/android-ai-access/builds/1436) Failed（8 分 57 秒）：Docker 镜像构建本身完成，但 Buildx 输出/导入后，后续 `docker run` 无法在 agent Docker daemon 中找到对应 tag（`Unable to find image ... locally`）；容器未启动，因此 Python bridge、Gradle/JVM、androidTest 编译、Lint 与 APK 组装均未执行。随后 #1441（46 秒）确认 Docker archive 已 `docker load`，但 `docker run` 仍无法解析 tag，容器未启动；本次仍未执行 Python bridge、Gradle/JVM、androidTest 编译、Lint 或 APK 组装。Pipeline 现改为从 `docker image inspect` 读取不可变 image ID，记录镜像清单，并使用 `docker run --pull=never` 按 image ID 启动；退出处理器也修正本地变量转义。等待下一次单次 CI 验证。 随后 #1452（50 秒）确认镜像已加载并取得正确 image ID，但 ARM64 Agent 默认以 linux/arm64 启动容器，与镜像的 linux/amd64 不匹配，容器仍未启动；Python/Gradle/Android 验证均未执行。Pipeline 已在 docker run 显式指定 --platform linux/amd64，下一次需验证 Agent 是否提供 amd64 仿真支持。#1436/#1441 页面均显示 Linux AMD64 Evaluation Plan 分钟已用尽，但实际 ARM64 Agent 上 Buildx 曾完成镜像构建，不据此推断配额限制已解除。
- **CI #1458：** [Buildkite #1458](https://buildkite.com/ywyh9742/android-ai-access/builds/1458) Failed（4 分 19 秒）：原生 ARM64 容器成功启动，Python bridge 测试通过；Gradle 在 `:app:processDebugResources` 失败。根因是 AGP 8.10.1 默认从 Maven 下载并调用 x86_64 的 `aapt2-8.10.1-12782657-linux`，在 ARM64 上无法执行。JVM 单测、androidTest 编译、Lint 与 APK 组装未完成，无 Artifact。Pipeline 已追加 `-Pandroid.aapt2FromMavenOverride=/opt/android-sdk/build-tools/36.0.0/aapt2`，强制 AGP 使用已校验的 ARM64 SDK AAPT2；尚待下一次单次 CI 验证。
- **CI #1459：** [Buildkite #1459](https://buildkite.com/ywyh9742/android-ai-access/builds/1459) Failed（4 分 40 秒）：原生 ARM64 容器与 AAPT2 覆盖均正常，资源处理通过；Kotlin 编译在 `FaarControlCenterActivity.kt` 报 `ProjectionService.lastStartupError`、`ProjectionService.frameSnapshotError` 未定义。Python bridge 已执行；JVM 单测、androidTest 编译、Lint、APK 组装未执行，无 Artifact。根因是控制中心配置目录引用了未在屏幕采集服务中实现的诊断字段。后续为服务补充只读诊断状态并记录启动/帧快照桥接错误，保留现有诊断 UI；待下一次单次 CI 验证。
- **CI #1460：** [Buildkite #1460](https://buildkite.com/ywyh9742/android-ai-access/builds/1460) Failed（4 分 30 秒）：原生 ARM64 容器、AAPT2 资源处理及主源码 Kotlin 编译通过；JVM 测试源码编译因 `FrameSnapshotBridgeTest` 引用不存在的 `FrameSnapshotBridge.hasFreshFrame` 而失败。JVM 测试未执行，androidTest 编译、Lint、APK 组装未完成，无 Artifact。后续补充只读帧新鲜度属性，按服务端既有 5 秒有效窗口判断；待下一次单次 CI 验证。
- **归档状态：** 当前代码提交：`901647096402480d8547a073a45afe4de9a56768`（本次修复前 HEAD）。尚无 0.0.12 APK、SHA-256 sidecar 或不可变源码快照；不创建 Release/Tag。完成验证后再按既有归档方式保留唯一 APK 与源码快照。


### Buildkite #1461

[Buildkite #1461](https://buildkite.com/ywyh9742/android-ai-access/builds/1461) ran on the native ARM64 agent. Python bridge and main Kotlin compilation completed; 127 JVM tests started and 40 failed at Robolectric's `DefaultNativeRuntimeLoader.java:159` during native runtime initialization. Failures affected unrelated test classes, indicating a shared test-runtime issue. AndroidTest compilation, Lint, and APK assembly did not run; no APK was produced. The test dependency is updated to Robolectric 4.18.1, whose 4.18 line adds Linux ARM64 native-runtime support and SDK 36+ native-resource support. Application source and test assertions are unchanged. Pending one ARM64 CI verification.


### Buildkite #1462

[Buildkite #1462](https://buildkite.com/ywyh9742/android-ai-access/builds/1462) ran on the native ARM64 agent. Robolectric 4.18.1 loaded successfully and all 127 JVM tests executed: 126 passed, one failed because a stale navigation test launched the default `MainActivity` but expected live-session labels that are absent from the current dashboard. The test now checks the actual AI access-centre, settings, and screen-video entry actions; application UI behavior is unchanged. The Gradle task stopped at the JVM test failure, so androidTest compilation, Lint, and APK assembly did not run; no APK was produced. Awaiting one CI run for verification.


### 0.0.12 状态更新（Buildkite #1482 与版本身份修正）

- **Buildkite #1482：** [Passed](https://buildkite.com/ywyh9742/android-ai-access/builds/1482)，来源分支 `test/0.0.12-panel-logic-rebuild`，来源 commit `56f7c9a02d232bd67120e869ff80e80969117b40`。Artifacts 包含 64.6 MB Debug APK、`SHA256SUMS`、`BUILD-INFO.txt` 和测试/Lint 报告。
- **身份门禁：** #1482 对应源码的 Gradle 字段仍为 `versionName = "0.2.2"`、`versionCode = 4`，所以该 APK 不能作为 0.0.12 归档包；不将其计入 0.0.12 唯一 APK，也不覆盖任何历史 APK。
- **已修正源码：** `development/android/app/build.gradle.kts` 现为 `versionName = "0.0.12"`、`versionCode = 7`。采用 7 是因为仓库历史清单已记录 0.2.9 的 versionCode 5、0.2.10 的 versionCode 6，保持 Android versionCode 单调递增；不采用先前误提的 5。
- **修正提交：** `99ab13aca73a1584bb429ec47c210fbdefbf53ae`；Android tree SHA：`4b7be0aeb8431044b9f1fe118e01258fe01f04ea`（134 项路径）。后续文档同步提交在同一分支。
- **当前归档状态：** 仓库内 APK、SHA-256 sidecar 和 0.0.12 不可变源码快照均尚未完成。#1482 的远端 Artifact 仅作为构建来源证据；修正版本字段后须再执行一次单独 CI，确认新 APK 内版本身份，再按软件版本归档唯一 APK、校验文件和完整源码快照。CI 通过不代表模拟器或实机通过。
