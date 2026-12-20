# 独立开发工具索引

> 本目录只收录可独立运行、服务于开发/分析/验证的工具。它们不是 Android APK 的组成部分，也不自动代表产品功能。

## 分类

| 子目录 | 工具类型 | 归类条件 |
|---|---|---|
| `android-analysis/` | APK、Manifest、DEX 等静态分析工具 | 可独立运行，不依赖 Android App 进程 |
| `android-testing/` | 工程外部测试辅助工具 | 为 Android 工程提供独立测试能力 |
| `client-integrations/` | 外部客户端与协议适配器 | 连接 Android AI Access 本地接口，供外部运行环境调用 |

## 已归类工具

| 当前路径 | 目标分类 | 用途 | 约束 |
|---|---|---|---|

**当前状态：** `android-analysis/androguard-mcp-bridge/` 与 `client-integrations/faar-local-client.mjs` 已归入本目录；迁移仅调整仓库路径，不改变工具行为。

## 收录规则

1. Android 应用源码、资源、Gradle、应用内单元测试和 Android instrumentation tests 留在 `development/android/`。
2. 独立 Python/Node 工具不放入 Android Gradle 工程。
3. 纯研究方案、技术比较和未形成可运行工具的材料放在 `experiments/`。
4. 每个工具目录应有 README、依赖说明、运行方式和测试方式；适用时保留许可证。
5. 工具测试通过不等于 Android App 功能已实现或通过实机验证。
