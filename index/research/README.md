# 研发资料导航

本专题集中存放可独立阅读的产品研究、架构设计和技术调研。Android 活动工程位于工作分支，独立工具位于 experiments/。

## 固定结构

- 工作分支 `integration/repository-cleanup-2026-12-26` 的 `development/android/`：唯一活动 Android Gradle 工程，包含源码、资源、测试、Gradle 和工程内 CI 脚本。
- 同一分支的 `development/android/adapters/`：供外部运行环境使用的客户端适配器。
- `experiments/development-and-testing/androguard-mcp-bridge/`：独立 Python APK/DEX 静态分析 MCP 工具及其测试。

## 文档边界

- Android 工程 README、BUILDING、PROTOCOL、STRUCTURE 和 UI 资源说明依赖工程内部路径、构建环境或协议，继续放在 `development/android/` 内。
- 独立工具的 README 继续放在对应工具目录，确保工具脱离总文档中心仍可理解和运行。
- 通用架构研究、产品假设和技术调研统一从本专题进入。
- 修改工程或工具路径前，先核对 CI、本地脚本、文档链接和工具自身相对路径。
