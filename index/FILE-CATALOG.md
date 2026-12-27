# 完整文件目录

> 本页用于精确定位文件。所有可独立存在的项目说明、规范、配置指南、研发研究和维护导航统一位于 index/；本页不作为第二个文档入口。

## 根目录

| 路径 | 用途 |
|---|---|
| README.md | 面向访客的项目首页，链接至唯一内部文档入口 |
| WORK-LOG.md | 持续工作日志，保留在根目录 |
| .gitignore | 根目录忽略规则 |
| wechat-pay.png | 项目支持二维码资源 |

## 固定七个业务目录

| 路径 | 职责 | 保留在原位的内容 |
|---|---|---|
| config/ | 仓库级配置 | 实际配置文件 |
| experiments/ | 活动工程、独立工具 | Android 工程、独立工具及其自带说明 |
| fixes/ | 缺陷、修复与版本实测 | 具体版本的修复记录和实测证据 |
| index/ | 唯一文档中心 | 所有可独立的项目说明、规范、指南、研究和索引 |
| insurance/ | APK 与 SHA-256 保险归档 | APK、校验文件、许可声明及归档工具资料 |
| release/ | 版本台账、manifest、源码快照 | 与版本数据绑定的台账、机器数据和源码快照 |
| trash/ | 经确认的待清理内容 | 按原有规则管理 |

.github/ 是平台配置，不属于七个业务目录。七个业务目录的名称、数量和位置固定。

## 文档中心

- index/README.md：唯一内部文档入口。
- index/configuration/：仓库级配置说明。
- index/research/：研发资料导航、架构研究与技术调研。
- index/maintenance/：缺陷与实测记录导航。
- index/archives/：版本归档与 APK 备份指南。
- index/standards/：版本编号、文件溯源等通用规范。
- index/history/：历史规范与较早工作日志。
- index/ 根部：产品、架构、状态、AI 协作规则、工作指南和辅助索引。

## 必须与项目内容放在一起的文档

- experiments/android/：工程 README、BUILDING、PROTOCOL、STRUCTURE、UI 资源说明；依赖工程上下文和相对路径。
- experiments/development-and-testing/androguard-mcp-bridge/：独立工具自身 README。
- fixes/：按软件版本归属的测试记录、修复报告和历史证据。
- release/：版本总表、manifest、源码快照导航及不可变源码快照。
- insurance/：第三方许可声明、归档恢复工具状态和实际 APK/校验文件。
- 根目录 WORK-LOG.md：持续追加的仓库工作日志。

## 版本与 APK

版本身份、APK、SHA-256、来源和实测状态以 [版本总表](../release/INDEX.md) 与 [manifest](../release/manifest.json) 为准。APK 位于 insurance/；不可变源码快照位于 release/source-code/。

## 关键索引

- [项目文档总入口](README.md)
- [按任务快速查找](QUICK-FIND.md)
- [远端分支事实清单](BRANCH-TREE.md)
- [仓库组织规范](history/docs/REPOSITORY-ORGANIZATION.md)
- [配置总索引](history/docs/CONFIGURATION-INDEX.md)
- [2026 年历史工作日志](history/work-logs/WORK-LOG-2026.md)
