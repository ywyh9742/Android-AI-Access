# 独立开发工具索引

> 本目录只收录可独立运行、服务于开发/分析/验证的工具。它们不是 Android APK 的组成部分，也不自动代表产品功能。

## 分类

| 子目录 | 工具类型 | 归类条件 |
|---|---|---|
| `android-analysis/` | APK、Manifest、DEX 等静态分析工具 | 可独立运行，不依赖 Android App 进程 |
| `android-testing/` | 工程外部测试辅助工具 | 为 Android 工程提供独立测试能力 |
| `client-integrations/` | 外部客户端与协议适配器 | 连接 Android AI Access 本地接口，供外部运行环境调用 |

## 当前迁移候选（尚未移动）

| 当前路径 | 目标分类 | 用途 | 约束 |
|---|---|---|---|
| `experiments/development-and-testing/androguard-mcp-bridge/` | `tools/android-analysis/androguard-mcp-bridge/` | Python MCP APK 静态分析服务及单元测试 | 被 Android 本地验证脚本和 Buildkite 调用；迁移前必须同步更新两处入口 |
| `development/android/adapters/faar-local-client.mjs` | `tools/client-integrations/faar-local-client.mjs` | Node.js 外部客户端，连接 Android 本地视频/帧/命令桥接服务 | 当前位于 Android 工程目录内，但不是 Android Gradle 工程源码；迁移前必须检查全部引用 |

**当前状态：** 上述两个候选仍保留在原路径。本索引先明确归属，不把规划路径伪装成当前路径。路径迁移需单独完成依赖和引用核验。

## 收录规则

1. Android 应用源码、资源、Gradle、应用内单元测试和 Android instrumentation tests 留在 `development/android/`。
2. 独立 Python/Node 工具不放入 Android Gradle 工程。
3. 纯研究方案、技术比较和未形成可运行工具的材料放在 `experiments/`。
4. 每个工具目录应有 README、依赖说明、运行方式和测试方式；适用时保留许可证。
5. 工具测试通过不等于 Android App 功能已实现或通过实机验证。
