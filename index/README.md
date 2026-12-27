# 项目文档总入口

> 仓库内可独立存在的项目说明、规范、配置指南、研发研究和维护导航，统一收纳在本目录。根目录 [README.md](../README.md) 是访客首页；本页是唯一的内部文档入口。

## 项目与规则

- [产品愿景](PRODUCT_VISION.md)
- [系统地图](ANDROID_AI_ACCESS_SYSTEM_MAP.md)
- [实现状态](IMPLEMENTATION_STATUS.md)
- [仓库组织规范](history/docs/REPOSITORY-ORGANIZATION.md)
- [AI 工作规则](AGENTS.md)
- [人工工作指南](WORKING-GUIDE.md)

## 专题资料

| 分类 | 入口 |
|---|---|
| 配置指南与清单 | [配置说明](configuration/README.md) · [配置总索引](history/docs/CONFIGURATION-INDEX.md) |
| 架构研究与技术调研 | [研发资料导航](research/README.md) |
| 版本编号与溯源规范 | [版本编号规范](standards/VERSIONING.md) · [版本溯源规范](standards/TRACEABILITY.md) |
| 版本归档说明 | [版本归档指南](archives/RELEASES.md) |
| APK 保险归档说明 | [APK 备份指南](archives/INSURANCE.md) |
| 缺陷、修复与实测导航 | [修复记录导航](maintenance/FIXES.md) |

## 与项目紧密关联、留在原位的资料

以下文件必须与对应工程、数据或操作目录放在一起，不属于可独立拆分的通用说明：

- experiments/android/ 内的工程说明、构建指南、协议和结构文档：依赖工程内相对路径与实际构建环境。
- experiments/development-and-testing/ 内独立工具的 README：描述该工具自身的安装、运行和测试。
- release/INDEX.md、release/manifest.json、release/source-code/：版本台账、机器数据和不可变源码快照必须与版本归档保持紧邻。
- fixes/ 内的版本实测与修复记录：属于具体版本的历史证据。
- insurance/ 内的第三方许可声明、归档恢复工具说明：与实际归档内容或工具目录绑定。
- 根目录 WORK-LOG.md：持续工作日志保留在仓库根部，便于每次维护直接追加。

## 查找与目录

- [按任务快速查找](QUICK-FIND.md)
- [完整文件目录](FILE-CATALOG.md)
- [当前远端分支事实清单](BRANCH-TREE.md)
- [历史工作日志](history/work-logs/WORK-LOG-2026.md)
- [持续工作日志](../WORK-LOG.md)

## 固定目录

七个业务目录 config/、experiments/、fixes/、index/、insurance/、release/、trash/ 的名称、数量和位置保持不变。本次只将可独立的说明文档物理归入 index/，不移动源码、APK、版本台账、测试记录或历史证据。

## 使用方式

1. 从本页选择主题。
2. 在专题目录中继续阅读详细说明。
3. 当前状态以对应权威资料为准；工作日志只记录变更经过。
4. 精确路径以 [完整文件目录](FILE-CATALOG.md) 和仓库实际文件为准。
