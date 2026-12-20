# 研究与实验资料索引

本目录保存技术研究、实验方案和尚未形成正式开发组件的探索材料。这里的文档不自动代表功能已经实现。

## 当前内容

| 路径 | 类型 | 说明 |
|---|---|---|
| `NATIVE_CAPABILITY_BUS.md` | 架构研究/设计资料 | 原生能力总线的研究与设计背景；当前实现状态以 `index/IMPLEMENTATION_STATUS.md` 和 Android 源码为准 |
| `RESEARCH_TOOL_DIFFERENTIATORS.md` | 技术调研 | 研究工具的差异点与技术方向 |
| `development-and-testing/androguard-mcp-bridge/` | 独立可运行工具（历史错位） | Python MCP APK 静态分析服务和测试；实际职责属于独立开发工具，计划归入 `tools/android-analysis/`，目前尚未移动 |

## 分类边界

- 已进入 Android App 正式实现的源码和测试归入 `development/android/`。
- 可独立运行的开发、分析、测试工具归入 `tools/`。
- 研究文档、实验记录和尚未形成可运行交付物的方案留在本目录。
- 不因目录名称包含“development-and-testing”就把独立工具视为研究资料。
- 迁移任何现有文件前，先核对 CI、本地脚本、文档链接和工具自身相对路径；不得只改目录名。
