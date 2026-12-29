# 完整文件目录

> 本页用于精确定位仓库中的目录和文件。可独立阅读的项目说明、规范、配置指南、研发研究和维护导航集中在 index/；工程说明、版本数据和历史证据留在所属目录。

## 根目录文件

| 路径 | 用途 |
|---|---|
| README.md | 面向访客的项目介绍与使用警告 |
| WORK-LOG.md | 最近的持续工作记录 |
| .gitignore | 根目录忽略规则 |
| wechat-pay.png | 主页使用的项目支持二维码图片 |

## 固定七个业务目录

| 路径 | 实际用途 | 主要内容 |
|---|---|---|
| config/ | 仓库级配置及历史配置存放处 | 历史流水线定义、构建容器文件和迁移归档的平台配置副本；不代表当前活动验证入口 |
| experiments/ | 研究资料与独立分析工具 | development-and-testing/androguard-mcp-bridge/ 是独立的 APK/DEX 与蓝牙抓包分析工具；Android 活动开发工作区位于现有开发分支 `integration/repository-cleanup-2026-12-26` 的 `development/android/` |
| fixes/ | 固定归档目录占位 | main 仅保留目录占位；实际测试记录、开发/模拟器记录和修复证据统一维护在现有工作区 `integration/repository-cleanup-2026-12-26/fixes/`。|
| index/ | 项目文档中心 | 产品与架构说明、实现状态、工作规则、配置指南、研究资料、维护导航、版本规范和文件索引 |
| insurance/ | 固定归档目录占位 | main 仅保留目录占位；APK、SHA-256、第三方许可和历史恢复资料统一维护在现有工作区 `integration/repository-cleanup-2026-12-26/insurance/`。|
| release/ | 固定归档目录占位 | main 仅保留目录占位；版本总表、manifest 和不可变源码快照统一维护在现有工作区 `integration/repository-cleanup-2026-12-26/release/`。|
| trash/ | 预留的废弃/临时内容存放区 | 当前仅有目录占位文件，没有实际归档内容；不得把它当作普通资料目录 |

七个业务目录的名称、数量和位置固定，不因本说明更新而调整。

## Android 活动开发工作区\n\n- 开发分支：`integration/repository-cleanup-2026-12-26`。\n- 工程路径：`development/android/`（仅存在于该开发分支，不属于 main 的根目录结构）。\n- `main` 不保存 APK、版本源码快照、版本台账或测试/修复归档。归档目录和完整文件清单维护在现有工作区 `integration/repository-cleanup-2026-12-26`。\n\n## 仓库平台配置

- `config/platform/github/workflows/android-validation.yml`：迁入配置区的历史 Android 验证工作流文件；GitHub Actions 不会从该路径自动识别。
- `config/platform/github/dependabot.yml`：迁入配置区的历史依赖更新配置；Dependabot 不会从该路径自动识别。
- .gitignore：仓库根目录的忽略规则文件。
- config/.buildkite/：保留的历史流水线和容器配置，不作为当前验证入口。

平台配置文件已归入 `config/`，不占用仓库根部一级目录；迁移归档不代表平台仍会执行这些文件。

## index/ 文档分类

- index/README.md：内部文档唯一总入口。
- index/configuration/：仓库级配置说明。
- index/research/：架构研究、产品研究和技术调研。
- index/maintenance/：缺陷、修复与实测记录导航。
- index/archives/：版本归档和 APK 备份指南。
- index/standards/：版本编号、文件溯源等通用规范。
- index/history/：历史规范和较早工作日志。
- index/ 根部：产品愿景、系统地图、实现状态、AI 工作规则、工作指南和辅助索引。

## 与所属内容放在一起的资料

- release/source-code/test-version/<版本>/development/android/：对应软件版本的完整 Android 工程源码、资源、测试、Gradle 配置及工程说明。
- experiments/development-and-testing/androguard-mcp-bridge/：独立 Python 分析工具的程序、依赖清单、测试和自身 README。
- fixes/：具体版本或问题的原始调查、修复和实测记录；0.0.15 同时保存最终测试记录与完整开发/模拟器验证记录。
- fixes/0.0.15_TEST_RECORD.md：最终 APK、正式 CI、模拟器证据边界和归档清单。
- fixes/0.0.15_DEVELOPMENT_RECORD.md：0.0.15 逐轮开发记录、模拟器诊断、失败根因与最终证据复核。
- fixes/0.0.16_DEVELOPMENT_RECORD.md：0.0.16 源码修复范围、无障碍故障诊断边界与验证进度。
- fixes/0.0.16_TEST_RECORD.md：0.0.16 待验收项目及自动化/模拟器/实机状态。
- insurance/Android-AI-Access-0.0.15-test.apk 与同名 `.sha256`：0.0.15 当前归档 APK 及校验文件。
- release/source-code/test-version/0.0.16/：基于 0.0.15 创建的 0.0.16 完整 Android 源码快照；APK 尚未构建。
- release/：版本台账、manifest 和不可变源码快照。
- insurance/：APK、校验文件、第三方许可和历史归档恢复工具资料。
- 根目录 WORK-LOG.md：持续追加的近期工作记录。

## 版本资料与 APK 的边界

- release/ 保存版本身份、版本索引、机器可读版本数据和对应源码快照。
- insurance/ 保存实际 APK 备份及其 SHA-256 校验文件。
- fixes/ 保存版本测试反馈、缺陷调查和修复证据。
- 当前版本状态以 [版本总表](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/INDEX.md) 和 [manifest](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/manifest.json) 为准；APK 备份不等于对外发行。

## 关键索引

- [项目文档总入口](README.md)
- [按任务快速查找](QUICK-FIND.md)
- [远端分支事实清单](BRANCH-TREE.md)
- [仓库组织规范](history/docs/REPOSITORY-ORGANIZATION.md)
- [配置总索引](history/docs/CONFIGURATION-INDEX.md)
- [2026 年历史工作日志](history/work-logs/WORK-LOG-2026.md)


## 归档资料位置

main 不保存 APK、SHA-256、不可变源码快照、版本测试记录或归档台账。完整归档资料及文件索引位于现有工作区：

- [版本总表](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/INDEX.md)
- [机器可读 manifest](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/manifest.json)
- [源码快照导航](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/source-code/README.md)
- [APK 保险区说明](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/insurance/README.md)
- [修复与实测记录索引](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/fixes/README.md)
