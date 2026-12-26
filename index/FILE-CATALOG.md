# 文件目录与关键路径

> 本页是人工维护的关键路径导航，不是逐文件完整清单。精确文件存在性以 `trunk` 当前 Git tree 为准；历史源码快照不逐文件展开。

## 根目录

| 路径 | 用途 |
|---|---|
| `README.md` | 唯一项目与 AI 工作入口 |
| `WORK-LOG.md` | 持续工作日志，不是入口 |
| `.gitignore` | Git 忽略规则 |
| `wechat-pay.png` | 历史图片资源；用途尚未核实，暂不移动或删除 |

## 固定七个顶层业务目录

| 路径 | 职责 | 主要内容 |
|---|---|---|
| `config/` | 仓库级配置 | Buildkite pipeline、CI Dockerfile |
| `experiments/` | 研发工作区 | `android/` 活动工程、独立工具、研究资料 |
| `fixes/` | 缺陷与修复 | 审计、修复方案、版本实测记录 |
| `index/` | 项目索引 | 架构、状态、导航、规范、历史日志 |
| `insurance/` | 保险归档 | APK、SHA-256、历史恢复资料 |
| `release/` | 版本管理 | manifest、版本总表、不可变源码快照 |
| `trash/` | 待清理区 | 仅放已确认无效或废弃的内容 |

`.github/` 是 GitHub 平台配置，不属于业务目录；根目录不再设置其他业务目录。

## Android 活动工程

`experiments/android/` 是唯一活动 Android Gradle 工程，包含源码、资源、Gradle、JVM 测试、instrumentation 测试和工程内 CI 脚本。

历史版本源码快照保留其原始内部路径 `development/android/`，位于 `release/source-code/test-version/<版本>/`，属于不可变历史内容，不是当前工程路径。

## 独立工具与客户端

- `experiments/development-and-testing/androguard-mcp-bridge/`：Python APK/DEX 静态分析 MCP 服务及测试。
- `experiments/android/adapters/faar-local-client.mjs`：Node.js 本地客户端适配器。
- `insurance/archive-recovery/`：已退役的历史 APK 恢复脚本，仅供追溯，禁止运行。

## 版本与 APK

当前仓库内有 13 个唯一 APK、13 个 SHA-256 sidecar 和 13 份不可变源码快照；版本身份、来源与状态以 [release/manifest.json](../release/manifest.json) 和 [release/INDEX.md](../release/INDEX.md) 为准。版本总表是当前版本状态的权威入口。

## 关键索引

- [index/AGENTS.md](AGENTS.md)：AI 工作规则。
- [index/BRANCH-TREE.md](BRANCH-TREE.md)：分支盘点快照，不代表允许擅自操作分支。
- [index/QUICK-FIND.md](QUICK-FIND.md)：按任务查找入口。
- [index/IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md)：历史实现能力盘点，不是当前构建/实测状态。
- [index/ANDROID_AI_ACCESS_SYSTEM_MAP.md](ANDROID_AI_ACCESS_SYSTEM_MAP.md)：系统架构与模块关系。
- [index/PRODUCT_VISION.md](PRODUCT_VISION.md)：产品定位与规划。
- [index/history/docs/REPOSITORY-ORGANIZATION.md](history/docs/REPOSITORY-ORGANIZATION.md)：目录、分支与维护规则。
- [index/history/docs/CONFIGURATION-INDEX.md](history/docs/CONFIGURATION-INDEX.md)：配置文件导航。
- [index/history/work-logs/WORK-LOG-2026.md](history/work-logs/WORK-LOG-2026.md)：较早工作日志。
