# 项目文档总入口

> 本目录集中保存可独立阅读的项目说明、规范、配置指南、研发研究和维护导航，是项目内部文档的唯一总入口。根目录 [README.md](../README.md) 是访客首页。平台配置集中存放于 `config/platform/github/`。

## 项目与规则

- [产品愿景](PRODUCT_VISION.md)
- [系统地图](ANDROID_AI_ACCESS_SYSTEM_MAP.md)
- [实现状态](IMPLEMENTATION_STATUS.md)
- [仓库组织规范](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/index/history/docs/REPOSITORY-ORGANIZATION.md)
- [AI 工作规则](AGENTS.md)
- [人工工作指南](WORKING-GUIDE.md)

## 专题资料

| 分类 | 入口 |
|---|---|
| 配置指南与清单 | [配置说明](configuration/README.md) · [配置总索引](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/index/history/docs/CONFIGURATION-INDEX.md) |
| 架构研究与技术调研 | [研发资料导航](research/README.md) |
| 版本编号与溯源规范 | [版本编号规范](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/index/standards/VERSIONING.md) · [版本溯源规范](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/index/standards/TRACEABILITY.md) |
| 版本资料归档说明 | [版本归档指南](https://github.com/ywyh9742/Android-AI-Access/tree/integration/repository-cleanup-2026-12-26/index/archives/RELEASES.md) |
| APK 备份说明 | [APK 备份指南](https://github.com/ywyh9742/Android-AI-Access/tree/integration/repository-cleanup-2026-12-26/index/archives/INSURANCE.md) |
| 缺陷、修复与实测导航 | [修复记录导航](maintenance/FIXES.md) |

## 与项目内容放在一起的资料

- Android 应用活动开发工作区固定在现有分支 `integration/repository-cleanup-2026-12-26` 的 `development/android/`；禁止在 `main` 上进行应用源码开发。归档工作区中的各版本源码位于 [不可变源码快照](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/source-code/README.md)，仅用于版本追溯和归档，不直接修改。
- `experiments/development-and-testing/androguard-mcp-bridge/`：独立 APK/DEX 与蓝牙抓包分析工具；程序、依赖、测试和工具自身 README 放在一起。
- 版本修复与实测证据：https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/fixes/README.md
- 版本总表、manifest 和不可变源码快照：https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/INDEX.md · https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/manifest.json · https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/source-code/README.md
- APK、SHA-256 与许可备份：https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/insurance/README.md
- 根目录 `WORK-LOG.md`：近期持续工作记录，便于维护时直接追加。

## 仓库目录职责

仓库根部的七个业务目录各有明确分工：

- `config/`：仓库级构建配置文件。
- `experiments/`：研究资料与独立 APK/DEX、蓝牙抓包分析工具；Android 活动开发工作区位于既有开发分支的 `development/android/`，主线只保存版本源码快照。
- 缺陷调查、修复记录和版本实测证据：https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/fixes/README.md
- `index/`：项目文档、规范和导航。
- APK 与校验文件备份：https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/insurance/README.md
- 版本台账、manifest 和源码快照：https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/release/INDEX.md
- `trash/`：预留的废弃/临时内容区，目前只有占位文件。

仓库根部的一级目录严格限定为七个业务目录。GitHub 平台配置资料已归入 `config/platform/github/`；根目录仍保留必要的项目首页和维护文件。

## 查找与目录

- [按任务快速查找](QUICK-FIND.md)
- [完整文件目录](FILE-CATALOG.md)
- [当前远端分支事实清单](BRANCH-TREE.md)
- [历史工作日志](https://github.com/ywyh9742/Android-AI-Access/blob/integration/repository-cleanup-2026-12-26/index/history/work-logs/WORK-LOG-2026.md)
- [持续工作日志](../WORK-LOG.md)

## 使用方式

1. 从本页选择主题。
2. 在专题目录中阅读详细说明。
3. 当前状态以对应权威资料为准；工作日志只记录变更经过。
4. 精确路径以 [完整文件目录](FILE-CATALOG.md) 和仓库实际文件为准。
