# Android AI Access

> 仓库导航入口。新接手工作先读 [AI 工作总入口](../AI-START-HERE.md)，再按任务进入专项资料。

## 快速入口

| 任务 | 入口 |
|---|---|
| 理解项目、规则和工作流程 | [AI-START-HERE.md](../AI-START-HERE.md) |
| 查找文件和目录用途 | [FILE-CATALOG.md](FILE-CATALOG.md) |
| 查看功能实现与验证状态 | [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) |
| 查看系统架构、页面和权限边界 | [ANDROID_AI_ACCESS_SYSTEM_MAP.md](ANDROID_AI_ACCESS_SYSTEM_MAP.md) |
| 查看产品定位和规划 | [PRODUCT_VISION.md](PRODUCT_VISION.md) |
| 查看实机测试反馈、Bug 与下一版改装要求 | [实机反馈总索引](../fixes/DEVICE-FIELD-TEST-INDEX.md) |\n| 查找 APK 版本、下载链接和来源 | [Release 总索引](../release/INDEX.md) · [APK 自动归档总目录](../insurance/APK-CATALOG.md) |
| 查看 APK 文件和 SHA-256 归档 | [insurance/README.md](../insurance/README.md) |
| 查看最近 20 条持续工作记录 | [WORK-LOG.md](../WORK-LOG.md) |
| 查看较早的年度工作记录 | [2026 历史日志](history/work-logs/2026.md) |

## 工程与工具

| 路径 | 职责 |
|---|---|
| development/android/ | 完整 Android 工程：Kotlin 源码、资源、Manifest、Gradle、测试和构建脚本 |
| config/ | 仓库级 CI、Buildkite、构建和维护配置 |
| tools/ | 独立开发、APK 分析和外部客户端工具 |
| experiments/ | 研究资料与实验方案，不代表产品功能已实现 |
| fixes/ | 工程审计、缺陷分析和实机反馈 |
| index/ | 项目导航、架构、实现状态和文件索引 |
| insurance/ | 已核验 APK 二进制与逐构建 manifest |
| release/ | 版本索引、构建来源记录和不可变源码快照 |

## 关键边界

- APK、源码快照、Buildkite Artifact 和 GitHub Release asset 是不同对象。
- CI 通过不等于实机安装通过；归档完成不等于功能已验收。
- GitHub 大型 APK 的 blob 页面不提供预览；下载请使用 [Release 总索引](../release/INDEX.md) 中的 Raw/Release 直链。
- 不以整理为由删除历史文件、源码快照、APK 或构建证据；删除前必须取得明确同意。
