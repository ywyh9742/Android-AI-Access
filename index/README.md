# Android AI Access

> 仓库总入口。当前目录结构以 GitHub `main` 实际路径为准；不把历史路径或规划路径当作现存目录。

> **项目入口：先看这里。** Android AI Access 是将 Android 原生能力通过受控接口提供给 AI 使用的 Android 项目。功能是否完成，以实现状态和可复核测试结果为准。

> **唯一 AI 入口：[AI 工作总入口](../AI-START-HERE.md)。** 先读这一份，再按任务打开专项资料。

> [仓库根 README](../README.md) 是 GitHub 首页入口；本页提供完整文档导航。

## 快速导航

| 想查找什么 | 直接打开 |
|---|---|
| **AI 从零了解仓库、规则和工作流程（首选）** | [AI 工作总入口](../AI-START-HERE.md) |
| 仓库工作指南（兼容旧链接） | [仓库工作指南](WORKING-GUIDE.md) |
| **每次工作结束后的任务摘要** | [持续工作日志](../WORK-LOG.md) |
| **逐项修复记录、Commit 与验证证据（长期溯源）** | [修复登记总账](../fixes/REPAIR-LEDGER.md) |

| 想查找什么 | 直接打开 |
|---|---|
| **查找当前文件路径与用途** | [完整文件目录](FILE-CATALOG.md) |

| 想了解什么 | 直接打开 |
|---|---|
| 项目功能完成到哪里 | [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) |
| 系统架构与模块关系 | [ANDROID_AI_ACCESS_SYSTEM_MAP.md](ANDROID_AI_ACCESS_SYSTEM_MAP.md) |
| 产品定位与规划 | [PRODUCT_VISION.md](PRODUCT_VISION.md) |
| Android 完整应用工程 | [development/android/](../development/android/) |
| Android 工程内部结构与测试分类 | [STRUCTURE.md](../development/android/STRUCTURE.md) |
| 独立开发、分析和测试工具 | [tools/README.md](../tools/README.md) |
| 研究与实验资料 | [experiments/README.md](../experiments/README.md) |
| 正式发行版、维修发行版、APK 与构建追溯（维修版必须有 APK 才成立） | [release/INDEX.md](../release/INDEX.md)；规则见 [AI 工作规则](AGENTS.md) |
| 维修过程、缺陷原因、修复 Commit 与验证证据 | [修复登记总账](../fixes/REPAIR-LEDGER.md) |
| 仓库目录与管理规则 | [history/docs/REPOSITORY-ORGANIZATION.md](history/docs/REPOSITORY-ORGANIZATION.md) |
| 当前文件导航 | [完整文件目录](FILE-CATALOG.md) |
| 配置速查 | [CONFIGURATION-INDEX.md](history/docs/CONFIGURATION-INDEX.md) |

## 目录分类

| 目录 | 职责 |
|---|---|
| `development/android/` | 完整 Android App 工程：源码、资源、Gradle、测试、构建脚本 |
| `config/` | 仓库级 CI、构建环境和维护配置 |
| `tools/` | 独立开发、分析、测试工具 |
| `experiments/` | 研究资料和实验方案 |
| `fixes/` | 工程审计与修复记录 |
| `index/` | 项目导航、架构、实现状态和管理文档 |
| `insurance/` | 已归档的重要二进制产物及校验材料 |
| `release/` | 正式发行版本与独立维修发行版本；保存版本包、发行配置、构建来源和版本清单。维修过程记录仍归 `fixes/`。 |
| `trash/` | 暂存保留区，不自动视为可删除内容 |

**工具归类已完成：** Python APK 分析 MCP 服务位于 `tools/android-analysis/androguard-mcp-bridge/`；Node.js 外部客户端位于 `tools/client-integrations/faar-local-client.mjs`。

## 产品定位

Android AI Access 将选定的 Android 原生能力通过受控接口提供给 AI。外部客户端和分析工具属于仓库开发生态，不因此成为 Android App 的产品架构层。

## 状态判断

- 设计文档不等于功能已实现。
- 独立工具测试不等于 Android App 功能验证。
- 模拟器测试不等于真实设备测试。
- APK 构建成功不等于所有设备能力均已验证。

Android 工程的构建和验证说明见 [BUILDING.md](../development/android/BUILDING.md)。
