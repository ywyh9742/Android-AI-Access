# 完整文件目录

> 本页只登记当前活动工程、关键配置、索引和归档入口；历史源码快照不重复列出内部每个文件。精确文件存在性以 `trunk` 的 Git tree 为准。新增、移动、删除文件后必须在同一任务中更新本页。

## 仓库根目录

| 路径 | 用途 |
|---|---|
| `README.md` | 唯一 AI 工作入口与强制维护规则 |
| `README.md` | 唯一项目与 AI 工作入口 |
| `WORK-LOG.md` | 最近 20 条工作记录；更早记录迁入年度历史日志 |
| `.gitignore` | Git 忽略规则 |
| `wechat-pay.png` | 历史图片资源；当前用途尚未核实，暂不移动或删除 |

## 顶层目录

| 路径 | 职责 | 主要入口 |
|---|---|---|
| `.github/` | GitHub 依赖更新配置；不保留已退役的 APK 恢复 workflow | `.github/dependabot.yml` |
| `config/` | 仓库级 CI 与构建容器 | [README](../config/README.md)、`.buildkite/pipeline.yml`、`.buildkite/Dockerfile.android` |
| `experiments/android/` | 唯一活动 Android Gradle 工程 | [README](../experiments/android/README.md)、[STRUCTURE](../experiments/android/STRUCTURE.md)、[BUILDING](../experiments/android/BUILDING.md) |
| `experiments/` | 研究资料与实验方案，不代表已实现功能 | [README](../experiments/README.md) |
| `fixes/` | 缺陷调查、工程审计、修复和版本实测记录 | [README](../fixes/README.md) |
| `index/` | 项目导航、架构、实现状态、维护指南和历史日志 | [README](README.md)、[快速查找](QUICK-FIND.md) |
| `insurance/` | 唯一 APK 备份与 SHA-256 校验文件 | [README](../insurance/README.md) |
| `release/` | 版本总表、manifest、编号规则、来源追溯和不可变源码快照 | [版本总表](../release/INDEX.md) |
| `experiments/development-and-testing/` | 独立开发、分析、客户端和已退役恢复工具 | [README](../tools/README.md) |

## 核心文档

| 路径 | 用途 |
|---|---|
| `README.md` | 工作总入口、版本/归档/测试/安全规则 |
| `index/BRANCH-TREE.md` | 当前分支树、来源分组与清理候选 |
| `index/FILE-CATALOG.md` | 本文件：完整文件目录 |
| `index/QUICK-FIND.md` | 按任务快速定位资料 |
| `index/IMPLEMENTATION_STATUS.md` | 历史实现能力盘点；不是当前构建/实测状态 |
| `index/ANDROID_AI_ACCESS_SYSTEM_MAP.md` | 系统架构与模块关系 |
| `index/PRODUCT_VISION.md` | 产品定位与规划 |
| `index/WORKING-GUIDE.md` | 旧链接兼容入口；实际规则以 AI 总入口为准 |
| `index/history/docs/REPOSITORY-ORGANIZATION.md` | 目录职责、分支治理和修改闭环 |
| `index/history/docs/CONFIGURATION-INDEX.md` | 配置索引 |
| `index/history/work-logs/WORK-LOG-2026.md` | 较早工作日志 |

## Android 活动工程

`experiments/android/` 是唯一活动 Android 工程，包含：

- 根 Gradle 配置、Gradle Wrapper 与依赖声明；
- `app/src/main/`：Kotlin 应用源码、资源和清单；
- `app/src/test/`：JVM 单元测试；
- `app/src/androidTest/`：Android instrumentation 测试；
- `ci/`：模拟器和本地验证脚本；
- `BUILDING.md`、`PROTOCOL.md`、`STRUCTURE.md`、`UI_ASSET_SOURCING.md`：构建、协议、结构和素材来源说明。

历史版本源码只读保存在 `release/source-code/test-version/<版本>/experiments/android/`，不得在历史快照内直接修复。

## 版本与 APK 归档

当前仓库内有 13 个唯一 APK 和 13 个 SHA-256 sidecar：

- 历史测试序列：`0.2.1–0.2.10`；
- 新测试序列：`0.0.11–0.0.13`；
- `0.1.0`、`0.2.0`：仅保留历史测试编号槽，无 APK；
- `0.0.14`：尚无确认可安装并归档的 APK。

APK 的实际文件名、SHA-256、来源和状态以 `release/manifest.json` 与 `release/INDEX.md` 为准；不得仅凭文件名推定 APK 内部 versionName/versionCode。

## 源码快照

当前已归档 13 个不可变源码快照：

- `0.2.1–0.2.10`
- `0.0.11–0.0.13`

每个版本在 `release/source-code/test-version/<版本>/` 下有版本 README 和完整 Android 工程树。来源 commit、Android tree SHA 与文件数见 [源码快照导航](../release/source-code/README.md)。`0.0.14` 尚未建立快照；`0.1.0`、`0.2.0` 不得建立虚假占位快照。

## 缺陷与实测记录

当前 `fixes/` 中的版本级记录：

- `0.0.12_TEST_RECORD.md`
- `0.0.13_TEST_RECORD.md`
- `0.0.14_TEST_RECORD.md`
- `0.2.9_TEST_RECORD.md`
- `0.2.10_TEST_RECORD.md`
- `0.2.3-0.2.6_VERSION_ARCHIVE.md`
- `VERSION-ARCHIVE-AND-DEVICE-RECORDS-2026-12-23.md`

其他工程记录包括 APK 错发事故、工程审计、MediaProjection/provider catalog、可靠性与刷新问题。具体清单以 Git tree 和 [fixes README](../fixes/README.md) 为准。

## 独立工具

- `experiments/development-and-testing/androguard-mcp-bridge/`：Python APK/DEX 静态分析 MCP 服务，含 README、依赖、许可证和测试。
- `experiments/android/adapters/faar-local-client.mjs`：Node.js 本地客户端。
- `insurance/archive-recovery/`：已退役的历史 APK 恢复脚本，仅作追溯，禁止运行。

## 已停用的自动化

旧的 `.github/workflows/archive-0.0.11.yml` 和 `.github/workflows/archive-recovery.yml` 已从活动主线删除：它们仍可手动触发，其中一个还引用不存在的脚本，并可能写回旧 `main`。当前 APK 备份不通过这些 workflow 自动执行。
