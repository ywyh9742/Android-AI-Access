# 完整文件目录

> 本页用于定位仓库中的目录和文件。可独立阅读的说明、规范和导航集中在 index/；工程、版本数据和历史证据见工作分支 `integration/repository-cleanup-2026-12-26`。

## 根目录文件

| 路径 | 用途 |
|---|---|
| README.md | 面向访客的项目介绍与使用警告 |
| WORK-LOG.md | 持续工作记录 |
| .gitignore | 根目录忽略规则 |
| wechat-pay.png | 主页使用的项目支持二维码图片 |

## 固定七个业务目录

| 路径 | 实际用途 | main 上的内容 |
|---|---|---|
| config/ | 仓库级配置目录 | 仅保留目录占位；活动构建与平台配置位于开发区 |
| experiments/ | 实验与独立分析工具目录 | 仅保留目录占位；独立 APK/DEX 分析工具位于开发区 `tools/android-analysis/` |
| fixes/ | 修复记录目录 | .gitkeep |
| index/ | 项目文档中心 | 产品与架构说明、实现状态、工作规则、配置指南、研究资料、维护导航、文件索引 |
| insurance/ | 重要产物备份目录 | .gitkeep |
| release/ | 版本归档目录 | .gitkeep |
| trash/ | 废弃/临时内容区 | 仅占位文件 |

七个业务目录的名称、数量和位置固定。

## Android 活动开发工作区

- 开发分支：`integration/repository-cleanup-2026-12-26`。
- 工程路径：`development/android/`（仅存在于该分支）。
- `main` 不保存 Android 应用源码、构建配置副本、APK、版本源码快照、版本台账或测试/修复归档。

## 开发区配置与工具位置

- `config/.buildkite/`：活动 Buildkite 流水线与构建容器配置，位于开发分支。
- `.github/dependabot.yml`：活动 Dependabot 配置，位于开发分支。
- `.github/workflows/`：版本验证工作流，位于开发分支。
- `tools/android-analysis/androguard-mcp-bridge/`：独立 APK/DEX 与蓝牙抓包分析工具，位于开发分支。
- main 曾保留的旧配置副本已清理；旧 Android 验证工作流引用不存在的工程路径，不迁入活动工作流。

## index/ 文档分类

main 上：

- index/README.md：内部文档总入口。
- index/configuration/：仓库级配置说明。
- index/research/：架构研究、产品研究和技术调研。
- index/maintenance/：缺陷、修复与实测记录导航。
- index/ 根部：产品愿景、系统地图、实现状态、AI 工作规则、工作指南和辅助索引。

仅在工作分支上：

- [index/archives/](https://github.com/ywyh9742/Android-AI-Access/tree/integration/repository-cleanup-2026-12-26/index/archives)：版本归档和 APK 备份指南。
- [index/standards/](https://github.com/ywyh9742/Android-AI-Access/tree/integration/repository-cleanup-2026-12-26/index/standards)：版本编号、文件溯源规范。
- [index/history/](https://github.com/ywyh9742/Android-AI-Access/tree/integration/repository-cleanup-2026-12-26/index/history)：历史规范和较早工作日志。

## 归档资料位置（工作分支）

- [版本总表](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/INDEX.md)
- [机器可读 manifest](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/manifest.json)
- [源码快照导航](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/source-code/README.md)
- [APK 保险区说明](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/insurance/README.md)
- [修复与实测记录索引](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/fixes/README.md)

## 版本资料与 APK 的边界

- release/ 保存版本身份、版本索引、机器可读版本数据和源码快照。
- insurance/ 保存 APK 备份及 SHA-256 校验文件。
- fixes/ 保存版本测试反馈、缺陷调查和修复证据。
- 版本状态以版本总表和 manifest 为准；APK 备份不等于对外发行。

## 关键索引

- [项目文档总入口](README.md)
- [按任务快速查找](QUICK-FIND.md)
- [远端分支事实清单](BRANCH-TREE.md)
- [仓库组织规范](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/index/history/docs/REPOSITORY-ORGANIZATION.md)
- [配置总索引](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/index/history/docs/CONFIGURATION-INDEX.md)
- [2026 年历史工作日志](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/index/history/work-logs/WORK-LOG-2026.md)
