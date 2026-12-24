# 软件版本归档索引

> **唯一口径：软件版本才是版本。** 测试版本按现行规则使用 `0.0.x`，正式版本使用 `0.x.0`，实际发行版本使用 `x.0.0`。历史 APK 内已经写入的 `0.2.x` 版本号作为历史事实保留，不追溯改名。CI 构建编号、Job、Artifact、流水线运行记录都不是版本，不单独建立版本行、目录或归档文件；只在对应软件版本的来源字段中保留必要追溯信息。


## 实测记录口径（强制）

- **实测记录是否存在，与索引当前能否展示出摘要，是两回事。** 用户已明确确认各软件版本的实测记录完整；不得因为当前索引没有关联到原始反馈、截图或日志，就写成“未实测”“没有实测记录”或“实测不存在”。若当前页面未能展示，应明确这是助手尚未正确检索/关联，不能归咎于用户记录缺失。
- **实测不是修缮状态。** 实测栏只记录该版本实际执行过的测试及结果，不使用“待修缮”“修缮中”“维修中”等状态描述实测本身。测试发现的问题，作为后续版本的修复目标单独记录；不能把前一版本的实测结果改写成修缮状态，也不能因后续版本准备修复就推定问题已经解决。
- **用户反馈就是实测结果。** 用户实际使用后告诉我的内容，直接作为该版本的实测结果记录；如果用户同时给出通过、不通过或其他判断，也按原话记录。不得另设一层“验收结论待确认”，不得擅自把某项问题扩大成整包不通过，也不得把用户明确给出的结论弱化成单纯现象。
- 实测反馈摘要若当前未正确关联，应标明“助手尚未正确关联”，不能写成用户记录缺失或未实测。
- CI/自动化、模拟器、实机和用户实测反馈分别记录；任何一项不得代替另一项。

## 版本总表

| 软件版本 | APK / 唯一下载入口 | 对应源码 | 实测记录 / 自动化状态 |
|---|---|---|---|
| **0.2.1**（历史测试版本） | [历史 APK 候选链接](https://raw.githubusercontent.com/ywyh9742/APK-Test-Warning/06fdfacca69b537311e00656f6bc5797ca7c5296/apks/build-014-app-debug.apk)；67,610,240 bytes，Git blob SHA `fac69d3db2e66b161bf3410583a8c01c778f0562`；尚未镜像到本仓库，APK 二进制内部版本尚未独立读取 | [版本源码快照](source-code/test-version/0.2.1/README.md)，来源 commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`；源码 Gradle 声明 versionName `0.2.1` / versionCode `3` | 已实测；历史模拟器安装后在法律页启动阶段崩溃，logcat 为 `IllegalArgumentException: needs >= 2 number of colors`（GradientDrawable）。APK 二进制身份仍待独立核验。 |
| **0.2.2** | [唯一 APK 下载入口](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/776/jobs/01a2a494-4abf-44c7-912a-11c4d23efbff/artifacts/01a2a497-93e3-4ad8-81e1-f9bb99c96430)；页面记录 SHA-256 `cbd0071aa6b78d9a7676227954ea08c88ad5cb76a36430f84add0acd47dc09e7` | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/25576dac3fa333d4cabef6b5189ed5825409004e/development/android)，versionCode `4` | 版本级实测记录（历史 Build #70，非当前 #776 归档 APK 的独立验收）：实机可打开、未观察到闪退；应用名称错误、圆角贴图越界、屏幕识别不可用并出现错误面板，连接/启动与就绪面板挤压。#776 CI 通过；不可把 #70 的实测结果直接当作 #776 APK 验收。 |
| **0.2.3** | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.3-test/Android-AI-Access-0.2.3-test.apk)；67,626,608 bytes；SHA-256 `35711863692e1abe9884b57a2ba52709d4aa89de6b3123d12008f1cd80edfd04` | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/d68e84831906c5933dd006dfeea279b74e01bfcc/development/android) | 已实测；用户确认历史实测记录完整，当前索引摘要尚未由助手正确关联；Build #138 仅作来源追溯。 |
| **0.2.4** | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.4-test/Android-AI-Access-0.2.4-test.apk)；67,626,608 bytes；SHA-256 `9a48e2724b47ec902fd8ce0654b6fc86890b58d9ee05bca2c38ec03b84ba1ecb` | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/95fa63a2a6db388863eeb273d6f53fcaf5c08871/development/android) | 已实测（Build #166）：界面无渐变、观感较差；权限面板分类错误。 |
| **0.2.5** | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.5-test-build-404/Android-AI-Access-0.2.5-test-build-404.apk)；67,642,988 bytes；SHA-256 `ff243d2ef7e795263ed409a0f3fde6f283a8ddf15f1128a84fc2ecfae790457d` | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/8601f5745e76a80d1f2cf882750c617c0c14a091/development/android) | 已实测（Build #237）：原生界面逻辑有少量问题；AI 聊天面板观感差且功能不完整。 |
| **0.2.6** | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.6-test-build-444/Android-AI-Access-0.2.6-test-build-444.apk)；67,642,988 bytes；SHA-256 `525b35c08b6d17757d452b987ca00d0098cfeb4208bc1649b4120cb3e8d5d97a` | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/046c51816299c6d5bbd8ab7bac60d1242cd6b456/development/android) | 已实测（Build #428）：主开关过大、卡片背景越过圆角、文字对比不足、AI 聊天功能缺失、屏幕功能不可用。 |
| **0.2.7** | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.7-test-build-627/Android-AI-Access-0.2.7-test-build-627.apk)；67,708,528 bytes；SHA-256 `c61aaa19b48585e49b82f83684cd42573953dd105d84515b196fe71829ecc156` | [版本源码快照](source-code/test-version/0.2.7/README.md)，来源 commit `9e8e40501d20230282923ca13cebfdb81384ee46` | 已实测：配置项混乱、屏幕识别不可用、点击入口闪退、AI 聊天界面观感差、主题文字与背景对比不足。 |
| **0.2.8** | [唯一 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.8-test-build-644/Android-AI-Access-0.2.8-test-build-644.apk)；67,724,908 bytes；SHA-256 `09f96c70232ffeca8a1f40965b0be069d4b7634bc7b4ed417dfb383c8f73d71b` | [版本源码快照](source-code/test-version/0.2.8/README.md)，来源 commit `df23224c6a822a9848be04273beef8354f6faa00` | 版本已实测（历史 #639）：屏幕检测授权成功后，随后退出授权面板；不推断为整个应用闪退。当前唯一归档 APK #644 没有独立验收记录。 |
| **0.2.9** | [APK Artifact 下载入口](https://buildkite.com/ywyh9742/android-ai-access/builds/679/summary)；CI 记录 SHA-256 `8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`；尚未镜像到主仓库 | 来源分支 `test/0.2.9-test-build-001`；精确 commit `b337962f417dd1c115a32fe83de14ff3830dd049`；versionCode `5` | 已实测：实机 UI 回退旧版原生界面并出现“连接/启用”操作；自动化通过。模拟器结论未独立复核。详见[0.2.9 测试记录](../fixes/0.2.9_TEST_RECORD.md)。 |
| **0.2.10** | [历史 APK Artifact](https://buildkite.com/organizations/ywyh9742/pipelines/android-ai-access/builds/790/jobs/01a2a4a1-3ebe-4399-a42b-49a13b7ada4a/artifacts/01a2a4a4-9a08-466b-8539-42171771e975)；尚未镜像到仓库 | [精确源码 commit](https://github.com/ywyh9742/Android-AI-Access/tree/c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780/development/android)；versionCode `6`；tree SHA `42221dd70378469ac17036b5a8343fdb0a2ae6be` | [用户实测记录](../fixes/0.2.10_TEST_RECORD.md)：正确安装后仍进入旧界面；协议同意后跳旧 `FaarControlCenterActivity`。#790 CI Passed；不推导整包结论。 |
| **0.2.11** | APK 身份待核验；当前无可确认的唯一 APK | 分支 `test/0.2.11-test-build-001`；HEAD `c6ffd154a45eebd29f17bd42622986ebcdcbc0b3`；versionCode `7`；Launcher 与同意后跳转均为 `FaarHomeActivity` | [用户实测记录](../fixes/0.2.11_TEST_RECORD.md)：用户反馈：Build #819 修复部分首页跳转，但仍残留旧协议、旧页面、旧版本信息和旧控制中心。 |

## 尚未确认的软件版本线索

[0.2.12 候选身份核查记录](../fixes/0.2.12_VERSION_CANDIDATE_RECORD.md)：[Buildkite #825 CI 页面](https://buildkite.com/ywyh9742/android-ai-access/builds/825/summary) Passed，Artifact 约 64.5 MB，页面 SHA-256 `4ff3083b3b03bd3292e837975ec6587e7e6ec60c85ee51992d81df349c70a6ab`；源码分支/页面 commit 冲突，APK 内版本与用户实测仍未确认。

- **0.2.12 暂不列为已成立的软件测试版本。** 当前仅核实到源码分支 `test/0.2.12-test-build-001`（HEAD `f56ea8252e52cf887c2671c8a2a0dcb4b900f2ec`，源码声明 versionName `0.2.12` / versionCode `8`）及 Buildkite #825 页面线索。#825 页面分支与来源 commit 记录冲突，APK 内部版本未核验，也没有足够证据确认这是用户实际使用过的独立软件版本。保留这些历史线索，不将其计入有效版本总表、不归档为正式版本 APK，也不据此推断实测状态。

## 版本分类

- **测试版本：** 新测试序列使用 `0.0.x`。
- **正式版本：** 使用 `0.x.0`，内部验收稳定后确认。
- **实际发行版本：** 使用 `x.0.0`，仅用于真正对外发行。
- 历史 APK 已写入的 `0.2.x` 只保留原始版本身份，不追溯改名。

## 归档边界

每个软件版本只保留一个当前 APK 下载入口和一份对应源码（源码快照或不可变 commit 引用）。测试结果直接归入对应软件版本，不另建构建编号台账。构建编号、Job/Artifact ID 只作为版本来源字段，不单独建立文件、目录、索引或版本行。CI、模拟器和实机结果分开记录。

APK 归档用于备份、还原和查找，不等于公开发行；既有 GitHub Releases 保留为下载地址，不新增 Release/Tag 作为归档流程。

## 交付门禁

交付 APK 前核对目标软件版本、来源分支和完整 commit、APK 内版本号、Manifest 启动入口及下载 Artifact 对应关系。任一项不符或未知，不交付。CI 通过不等于模拟器或实机通过。

相关版本级测试与设备反馈见 [0.2.7/0.2.8 版本记录](../fixes/VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md)、[0.2.3–0.2.6 版本归档记录](../fixes/0.2.3-0.2.6_VERSION_ARCHIVE.md)。
