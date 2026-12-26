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
| **0.2.3** | [唯一 APK](../insurance/Android-AI-Access-0.2.3-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.3-test.sha256) | [源码快照](source-code/test-version/0.2.3/README.md) | 已实测；用户已确认完整历史记录存在，助手尚未正确关联原始摘要。 |
| **0.2.4** | [唯一 APK](../insurance/Android-AI-Access-0.2.4-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.4-test.sha256) | [源码快照](source-code/test-version/0.2.4/README.md) | 已实测：界面无渐变、观感较差；权限面板分类错误。 |
| **0.2.5** | [唯一 APK](../insurance/Android-AI-Access-0.2.5-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.5-test.sha256) | [源码快照](source-code/test-version/0.2.5/README.md) | 已实测：原生界面逻辑有少量问题；AI 聊天面板观感差且功能不完整。 |
| **0.2.6** | [唯一 APK](../insurance/Android-AI-Access-0.2.6-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.6-test.sha256)（归档来源 #444） | [源码快照](source-code/test-version/0.2.6/README.md) | 用户实测反馈来自 #428；记录 SHA 与 #444 唯一归档 APK 不同，未证明为同一二进制。问题：主开关过大、卡片背景越界、文字对比不足、聊天和屏幕功能有问题。 |
| **0.2.7** | [唯一 APK](../insurance/Android-AI-Access-0.2.7-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.7-test.sha256) | [源码快照](source-code/test-version/0.2.7/README.md) | 已实测：配置混乱、屏幕识别不可用、入口闪退、聊天观感和主题对比有问题。 |
| **0.2.8** | [唯一 APK](../insurance/Android-AI-Access-0.2.8-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.8-test.sha256)（归档来源 #644） | [源码快照](source-code/test-version/0.2.8/README.md) | 历史实测来自 #639：屏幕检测授权成功后退出授权面板；#644 是唯一归档 APK，尚无独立设备验收。两次构建 Android tree 相同，不代表 APK 二进制相同。 |
| **0.2.9** | [唯一 APK](../insurance/Android-AI-Access-0.2.9-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.9-test.sha256) | [源码快照](source-code/test-version/0.2.9/README.md) | 已实测：界面回退旧版原生控制中心，并出现“连接/启用”操作。详见[测试记录](../fixes/0.2.9_TEST_RECORD.md)。 |
| **0.2.10** | [唯一 APK](../insurance/Android-AI-Access-0.2.10-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.2.10-test.sha256) | [源码快照](source-code/test-version/0.2.10/README.md) | 已实测：同意协议后仍进入旧控制中心。详见[测试记录](../fixes/0.2.10_TEST_RECORD.md)。 |
| **0.0.11**（内部测试恢复 UI） | [唯一 APK](../insurance/Android-AI-Access-0.0.11-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.11-test.sha256) | [完整 Android 源码快照](source-code/test-version/0.0.11/README.md) | 用户实测反馈：总开关、聊天界面的 UI 优化很好，但整体逻辑性很差；用户确认完整历史记录存在。CI #1363 Passed；APK 与源码均已归档。 |
| **0.0.12**（内部测试） | [唯一 APK](../insurance/Android-AI-Access-0.0.12-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.12-test.sha256) | [完整 Android 源码快照](source-code/test-version/0.0.12/README.md) | 实机反馈：板块嵌套重复、缺少渐变质感、背景超出圆角边框；详见[0.0.12 实机测试记录](../fixes/0.0.12_TEST_RECORD.md)。CI：Buildkite [#1497 Passed](https://buildkite.com/ywyh9742/android-ai-access/builds/1497)、[#1595 Passed](https://buildkite.com/ywyh9742/android-ai-access/builds/1595)，APK SHA-256 与来源 SHA256SUMS 一致并已入库。CI 与实机反馈分别记录。 |
| **0.0.13**（内部测试） | [唯一 APK](../insurance/Android-AI-Access-0.0.13-test.apk) · [SHA-256](../insurance/Android-AI-Access-0.0.13-test.sha256) | [完整 Android 源码快照](source-code/test-version/0.0.13/README.md) | Buildkite #1660 CI Passed；用户实测反馈：界面风格有问题、背景超出圆角边框；详见[0.0.13 实测记录](../fixes/0.0.13_TEST_RECORD.md)。 |
| **0.0.14**（内部测试开发中） | 尚未生成 APK | 开发分支 `test/0.0.14-interactive-theme-refresh` | 恢复横向长条运行总开关并增加异步启停竞态保护；八主题独立材质与触控语言；首页、AI 聊天、原生能力中心及协议页圆角裁切。代码审查修复旧测试断言冲突、动画覆盖原生状态、禁用态透明度复位、嵌套点击动画叠加、自定义前景覆盖，并修正首页/AI 页面过早执行全局交互遍历。33 项主题回归 JVM 测试源码尚未运行；另已吸收 main 的 Maven 镜像 fallback 与确定性超时回归测试修复，并将 instrumentation-test 编译加入 CI。开发分支与 main 仍分叉（本分支独有 249 提交、main 独有 110 提交），仅选择性整合必要变更。Buildkite #1828 Failed（失败阶段和 Artifact 状态待日志核实）；模拟器和实机未验证。详见[测试记录](../fixes/0.0.14_TEST_RECORD.md)。

## 0.0.12 设计继承基线与版本状态

- **面板结构基线：** 历史测试版本 `0.2.8`（不是 `0.0.8`）。本次按用户明确指定的 0.2.8 面板构建作为结构基础；对应不可变源码快照：[`release/source-code/test-version/0.2.8/`](source-code/test-version/0.2.8/)，来源 commit `df23224c6a822a9848be04273beef8354f6faa00`，Android tree SHA `cfee1275f0477e72f855e205c63728dd0fca9c72`。
- **视觉与交互优化参考：** 内部测试版本 `0.0.11`。保留用户认可的 UI 风格和优化方向，重点包括首页总开关、AI 聊天界面的视觉与交互表现；不将 0.0.11 的页面逻辑直接视为正确实现。
- **本轮目标：** 以 0.2.8 面板结构为骨架，选择性吸收 0.0.11 的视觉与交互优化，重新梳理面板职责、状态来源、权限边界、入口跳转和操作反馈，修复 0.0.11 中逻辑性差的问题；保留已有原生能力和可用功能，不另起炉灶、不因 UI 调整删减功能。
- **版本身份：** `0.0.12` 是新内部测试版本。0.2.8 与 0.0.11 仅作为历史设计/源码参考，历史版本号、APK 和源码快照均不改名、不覆盖。
- **源码快照：** Buildkite #1497 实际构建来源 commit `c7537ca5883a3f87295b18f195443a66f42298df`，Android tree SHA `d5af494cf0243d365d987b56f6df0805a46685f7`，108 个文件已保存于本仓库 `release/source-code/test-version/0.0.12/`。CI 全流程 Passed。APK 来源 Artifact：[Buildkite #1497 APK](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/1497/jobs/01a2ae30-716e-4d8e-8908-621ee6d94b24/artifacts/01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1)，Job `01a2ae30-716e-4d8e-8908-621ee6d94b24`，Artifact `01a2ae3b-4b45-4b57-9e6c-8625d51e9bc1`，页面显示 64.6 MB，来源 SHA-256 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`。Buildkite #1595 从该来源恢复 APK，按 SHA256SUMS 核验后提交至 `insurance/`；APK 文件大小为 67,708,544 bytes。#1595 的恢复流程未独立读取 APK 内 versionName/versionCode，故二进制内部元数据仍以待独立核验处理。

## 仓库归档核验（2026-12-24，Buildkite #1133）

已从 main 递归 Git tree 核验：0.2.1–0.2.10 共 **10 个 APK + 10 个 SHA-256 sidecar** 均实际存在于 insurance/；0.2.1–0.2.8 在 #1133 恢复任务中逐包 SHA-256 校验通过，0.2.9–0.2.10 此前已校验。十个版本对应源码快照均位于 release/source-code/test-version/<版本>/。0.2.1 仍为候选包，APK 内部版本身份未核验，不提升为确认版。

[打开仓库内 APK 归档目录](../insurance/)


## 版本号调整说明（重要）

**版本编号体系已经调整并已实际采用，不是待办计划。** 从新测试序列开始，内部测试软件版本号已改为 `0.0.x`：当前序列为 `0.0.11`、`0.0.12`、`0.0.13`、`0.0.14`，后续内部测试继续沿用该规则递增。此前的 `0.2.1–0.2.10` 是历史版本，必须保留 APK、源码和记录中的原始版本号，不追溯改名、不覆盖，也不把它们重新解释为新序列。

因此，版本总表固定按**历史版本 0.2.1–0.2.10 在前，新测试序列 0.0.11–0.0.14 在后**展示；不能按数字大小混排。版本号是软件自身的版本标识，Buildkite 构建编号不是版本号。内部正式验证版本采用 `0.x.0`，真正对外发行时才另行使用 `vX.Y.Z`。详见[版本编号规范](VERSIONING.md)。

## 版本清理说明

用户决定不再保留 0.2.11 与 0.2.12 版本归档。两者不列入正式版本总表和机器清单；相关 Buildkite 历史运行与远端分支仅作为历史测试证据，不构成保留的软件版本。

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

## 0.0.12 仓库归档状态

Buildkite #1497（Passed，来源分支 `test/0.0.12-panel-logic-rebuild`，commit `c7537ca5883a3f87295b18f195443a66f42298df`）的 Android 源码快照（108 个文件）已按精确 tree SHA `d5af494cf0243d365d987b56f6df0805a46685f7` 保存于本仓库 `release/source-code/test-version/0.0.12/`。唯一 APK 已由 Buildkite [#1595](https://buildkite.com/ywyh9742/android-ai-access/builds/1595) 从精确来源 Artifact 恢复，并提交至 `insurance/`；恢复脚本按来源 SHA256SUMS 核验 APK 字节。APK 文件大小为 67,708,544 bytes，SHA-256 为 `4c41c930463388ce469c40f12a5427ed674173b2abfa5762e350c7228463d5e0`。#1595 未独立读取 APK 内 versionName/versionCode，因此该二进制身份项仍待独立核验；仓库内 APK 与源码归档本身已完成。

## 0.0.13（内部测试）
- 唯一 APK：`insurance/Android-AI-Access-0.0.13-test.apk`
- SHA-256：`insurance/Android-AI-Access-0.0.13-test.sha256`
- 完整源码快照：`source-code/test-version/0.0.13/`
- 来源：Buildkite [#1660](https://buildkite.com/ywyh9742/android-ai-access/builds/1660)，来源 commit `70fecf0b37822a2ef44085b6c5a272636eddec42`；APK 二进制 versionName=0.0.13、versionCode=8 与 SHA-256 已独立核验。CI Passed 不代表实机测试。
