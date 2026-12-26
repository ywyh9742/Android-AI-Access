# Android 工程、独立工具与研究实验索引

本目录是固定研发工作区，容纳唯一活动 Android 工程、独立开发/分析/测试工具，以及研究和实验资料。研究文档不自动代表功能已经实现。

## 固定结构

- `android/`：唯一活动 Android Gradle 工程，含源码、资源、测试、Gradle 和工程内 CI 脚本。
- `android/adapters/`：供外部运行环境使用的客户端适配器。
- `development-and-testing/`：独立开发、分析和测试工具。
- 本目录根部：研究、架构探索和实验方案。

## 当前研究资料

| 路径 | 类型 | 说明 |
|---|---|---|
| `NATIVE_CAPABILITY_BUS.md` | 架构研究/设计资料 | 原生能力总线的研究与设计背景；当前实现状态以 `index/IMPLEMENTATION_STATUS.md` 和 Android 源码为准 |
| `RESEARCH_TOOL_DIFFERENTIATORS.md` | 技术调研 | 研究工具的差异点与技术方向 |

## 分类边界

- 已进入 Android App 正式实现的源码和测试归入 `experiments/android/`。
- 可独立运行的开发、分析、测试工具归入 `development-and-testing/`；APK 分析 MCP 工具已迁至 `experiments/development-and-testing/android-analysis/androguard-mcp-bridge/`。
- 研究文档、实验记录和尚未形成可运行交付物的方案留在本目录。
- 不因目录名称包含“development-and-testing”就把独立工具视为研究资料。
- 迁移任何现有文件前，先核对 CI、本地脚本、文档链接和工具自身相对路径；不得只改目录名。
