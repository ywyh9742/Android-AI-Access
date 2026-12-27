# 研发资料导航

本专题集中存放可独立阅读的产品研究、架构设计和技术调研。实际 Android 工程与独立工具仍位于 experiments/，其工程内说明继续与对应项目放在一起。

## 固定结构

- experiments/android/：唯一活动 Android Gradle 工程，包含源码、资源、测试、Gradle 和工程内 CI 脚本。
- experiments/android/adapters/：供外部运行环境使用的客户端适配器。
- experiments/development-and-testing/androguard-mcp-bridge/：独立 Python APK/DEX 静态分析 MCP 工具及其测试。

## 文档边界

- Android 工程 README、BUILDING、PROTOCOL、STRUCTURE 和 UI 资源说明依赖工程内部路径、构建环境或协议，继续放在 experiments/android/ 内。
- 独立工具的 README 继续放在对应工具目录，确保工具脱离总文档中心仍可理解和运行。
- 通用架构研究、产品假设和技术调研统一从本专题进入。
- 修改工程或工具路径前，先核对 CI、本地脚本、文档链接和工具自身相对路径。
