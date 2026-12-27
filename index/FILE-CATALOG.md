# 完整文件目录

> 本页是文件定位工具，不是第二个文档入口。所有说明、规范和专题导航统一从 [项目文档总入口](README.md) 进入；本页只记录路径与职责。

## 根目录

| 路径 | 用途 |
|---|---|
| `README.md` | 面向访客的项目首页，链接到唯一文档总入口 |
| `WORK-LOG.md` | 持续工作记录，不承担导航入口职责 |
| `.gitignore` | 根目录忽略规则 |
| `wechat-pay.png` | 项目支持二维码资源 |

## 固定七个业务目录

| 路径 | 职责 | 专题说明 |
|---|---|---|
| `config/` | 仓库级配置 | [配置说明](../config/README.md) |
| `experiments/` | 活动工程、独立工具、研究实验 | [研发资料导航](../experiments/README.md) |
| `fixes/` | 缺陷、修复与版本实测 | [修复记录导航](../fixes/README.md) |
| `index/` | 唯一内部文档入口、规范、架构、状态和历史索引 | [项目文档总入口](README.md) |
| `insurance/` | APK 与 SHA-256 保险归档 | [保险归档说明](../insurance/README.md) |
| `release/` | 版本台账、manifest、源码快照 | [版本归档说明](../release/README.md) |
| `trash/` | 经确认的待清理内容 | 无独立文档入口 |

`.github/` 是平台配置，不属于七个业务目录。七个业务目录的名称、数量和位置固定。

## Android 活动工程

`experiments/android/` 是活动 Android 工程，包含源码、资源、Gradle、测试和工程内验证脚本。历史源码快照位于 `release/source-code/test-version/<版本>/`，按版本保留，不在本次导航整理中移动。

## 版本与 APK

版本身份、APK、SHA-256、来源和实测状态以 [版本总表](../release/INDEX.md) 与 [manifest](../release/manifest.json) 为准。APK 备份位于 `insurance/`；不可变源码快照位于 `release/source-code/`。

## 关键索引

- [项目文档总入口](README.md)
- [按任务快速查找](QUICK-FIND.md)
- [远端分支事实清单](BRANCH-TREE.md)
- [仓库组织规范](history/docs/REPOSITORY-ORGANIZATION.md)
- [配置总索引](history/docs/CONFIGURATION-INDEX.md)
- [2026 年历史工作日志](history/work-logs/WORK-LOG-2026.md)
