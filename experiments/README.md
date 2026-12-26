# Android 工程、独立工具与研究实验索引

本目录是固定研发工作区，容纳唯一活动 Android 工程、独立开发/分析/测试工具，以及研究和实验资料。研究文档不自动代表功能已经实现。

## 固定结构

- `android/`：唯一活动 Android Gradle 工程，含源码、资源、测试、Gradle 和工程内 CI 脚本。
- `android/adapters/`：供外部运行环境使用的客户端适配器。
- `development-and-testing/androguard-mcp-bridge/`：独立 Python APK/DEX 静态分析 MCP 工具及测试。
- 本目录根部：研究、架构探索和实验方案。

## 当前研究资料

| 路径 | 类型 | 说明 |
|---|---|---|
| `NATIVE_CAPABILITY_BUS.md` | 架构研究/设计资料 | 原生能力总线的研究与设计背景；实现状态以源码和实现状态索引为准 |
| `RESEARCH_TOOL_DIFFERENTIATORS.md` | 技术调研 | 研究工具的差异点与技术方向 |

## 分类边界

- Android App 源码、资源、Gradle、测试和工程内 CI 脚本统一位于 `android/`。
- 可独立运行的开发、分析、测试工具位于 `development-and-testing/`。
- 客户端适配器位于 `android/adapters/`，与 Android 工程协议保持一致。
- 研究文档、实验记录和尚未形成可运行交付物的方案留在本目录根部。
- 修改路径前先核对 CI、本地脚本、文档链接和工具自身相对路径；不得只改目录名。
