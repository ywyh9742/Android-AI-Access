# Android AI Access

> 仓库总入口。当前目录结构以仓库统一工作分支的实际 Git tree 为准；不把历史路径或规划路径当作现存目录。

> **项目入口：先看这里。** Android AI Access 是将 Android 原生能力通过受控接口提供给 AI 使用的 Android 项目。功能是否完成，以实现状态和可复核测试结果为准。

> **唯一 AI 入口：[项目总入口](../README.md)。** 先读这一份，再按任务打开专项资料。

> [仓库根 README](../README.md) 是 GitHub 首页入口；本页提供完整文档导航。

## 快速导航

- **按任务快速查找：** [分类速查表](QUICK-FIND.md)
- **Git 分支结构：** [分支树与清理状态](BRANCH-TREE.md)

| 想查找什么 | 直接打开 |
|---|---|
| **AI 从零了解仓库、规则和工作流程（首选）** | [项目总入口](../README.md) |
| 仓库工作指南（兼容旧链接） | [仓库工作指南](WORKING-GUIDE.md) |
| **每次工作结束后的持续记录** | [持续工作日志](../WORK-LOG.md) |
| **按任务分类查找** | [分类速查表](QUICK-FIND.md) |
| **查找当前文件路径与用途** | [完整文件目录](FILE-CATALOG.md) |

| 想了解什么 | 直接打开 |
|---|---|
| 项目功能完成到哪里 | [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) |
| 系统架构与模块关系 | [ANDROID_AI_ACCESS_SYSTEM_MAP.md](ANDROID_AI_ACCESS_SYSTEM_MAP.md) |
| 产品定位与规划 | [PRODUCT_VISION.md](PRODUCT_VISION.md) |
| Android 完整应用工程 | [development/android/](../experiments/android/) |
| Android 工程内部结构与测试分类 | [STRUCTURE.md](../experiments/android/STRUCTURE.md) |
| 独立开发、分析和测试工具 | [tools/README.md](../experiments/README.md) |
| 研究与实验资料 | [experiments/README.md](../experiments/README.md) |
| 版本编号规则（内部编号与外部发行号） | [版本编号规范](../release/VERSIONING.md) |
| 当前软件版本、APK 归档和实测结论 | [release/INDEX.md](../release/INDEX.md) |
| 不可变历史源码快照 | [release/source-code/README.md](../release/source-code/README.md) |
| 仓库目录与管理规则 | [仓库组织规范](history/docs/REPOSITORY-ORGANIZATION.md) |
| 当前文件导航 | [完整文件目录](FILE-CATALOG.md) |
| 配置速查 | [配置索引](history/docs/CONFIGURATION-INDEX.md) |

## 固定目录分类

| 目录 | 职责 |
|---|---|
| `experiments/android/` | 完整 Android App 工程：源码、资源、Gradle、测试、构建脚本 |
| `config/` | 仓库级 CI、构建环境和维护配置 |
| `experiments/development-and-testing/` | 独立开发、分析、测试工具 |
| `experiments/` | 研究资料和实验方案 |
| `fixes/` | 工程审计与修复记录 |
| `index/` | 项目导航、架构、实现状态和管理文档 |
| `insurance/` | 已归档的重要二进制产物及校验材料 |
| `release/` | 构建来源记录、版本清单和溯源资料 |

**工具归类已完成：** Python APK 分析 MCP 服务位于 `experiments/development-and-testing/androguard-mcp-bridge/`；Node.js 外部客户端位于 `experiments/android/adapters/faar-local-client.mjs`。

## 产品定位

Android AI Access 将选定的 Android 原生能力通过受控接口提供给 AI。外部客户端和分析工具属于仓库开发生态，不因此成为 Android App 的产品架构层。

## 状态判断

- 设计文档不等于功能已实现。
- 独立工具测试不等于 Android App 功能验证。
- 模拟器测试不等于真实设备测试。
- APK 构建成功不等于所有设备能力均已验证。

Android 工程的构建和验证说明见 [BUILDING.md](../experiments/android/BUILDING.md)。
