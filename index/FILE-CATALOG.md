# 文件目录与关键路径

> 本页是关键路径导航，不是完整逐文件清单。规则唯一来源为 [根 README](../README.md)；精确文件存在性以当前 Git tree 为准。

## 根目录

| 路径 | 用途 |
|---|---|
| `README.md` | 唯一项目入口与完整工作规则 |
| `WORK-LOG.md` | 持续工作日志，不是入口 |
| `.gitignore` | Git 忽略规则 |
| `wechat-pay.png` | 历史图片资源；用途尚未核实，暂不移动或删除 |

## 固定七个顶层业务目录

| 路径 | 职责 | 主要内容 |
|---|---|---|
| `config/` | 仓库级配置 | Buildkite pipeline、CI Dockerfile |
| `experiments/` | 研发工作区 | `android/` 活动工程、独立工具、研究资料 |
| `fixes/` | 缺陷与修复 | 审计、修复方案、版本实测记录 |
| `index/` | 项目索引 | 架构、状态、导航、关键路径 |
| `insurance/` | 保险归档 | APK、SHA-256、历史恢复资料 |
| `release/` | 版本管理 | manifest、版本总表、不可变源码快照 |
| `trash/` | 待清理区 | 仅放已确认无效或废弃的内容 |

`.github/` 是 GitHub 平台配置，不属于业务目录。

## Android 活动工程

`experiments/android/` 是唯一活动 Android Gradle 工程，包含源码、资源、Gradle、JVM 测试、instrumentation 测试和工程内 CI 脚本。

历史源码快照保留其原始内部路径 `development/android/`，位于 `release/source-code/test-version/<版本>/`；这是不可变历史内容，不是当前工程路径。

## 独立工具与客户端

- `experiments/development-and-testing/androguard-mcp-bridge/`：Python APK/DEX 静态分析 MCP 服务及测试。
- `experiments/android/adapters/faar-local-client.mjs`：Node.js 本地客户端适配器。
- `insurance/archive-recovery/`：已退役的历史 APK 恢复脚本，仅供追溯，禁止运行。

## 版本与 APK

当前仓库内有 13 个唯一 APK、13 个 SHA-256 sidecar 和 13 份不可变源码快照。版本身份、来源与状态以 [release/manifest.json](../release/manifest.json) 和 [release/INDEX.md](../release/INDEX.md) 为准。

## 关键入口

- [根 README：唯一工作规则](../README.md)
- [快速查找](QUICK-FIND.md)
- [版本总表](../release/INDEX.md)
- [历史工作日志](history/work-logs/WORK-LOG-2026.md)
