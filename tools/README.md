# 独立开发工具索引

> 本目录只收录可独立运行、服务于开发/分析/验证的工具。它们不是 Android APK 的组成部分，也不自动代表产品功能。

## 分类

| 子目录 | 工具类型 | 归类条件 |
|---|---|---|
| `android-analysis/` | APK、Manifest、DEX 等静态分析工具 | 可独立运行，不依赖 Android App 进程 |
| `android-testing/` | 工程外部测试辅助工具 | 为 Android 工程提供独立测试能力 |
| `client-integrations/` | 外部客户端与协议适配器 | 连接 Android AI Access 本地接口，供外部运行环境调用 |

## 已归类工具

| 当前路径 | 类型 | 用途 | 入口 |
|---|---|---|---|
| `android-analysis/androguard-mcp-bridge/` | Python MCP 服务 | APK/DEX 静态分析、JADX 解编排、离线蓝牙捕获分析；含单元测试和 MIT 许可证 | `README.md`、`server.py` |
| `client-integrations/faar-local-client.mjs` | Node.js 客户端 | 连接 Android App 的 loopback H.264、JPEG 帧和 JSON 命令桥接接口 | `faar-local-client.mjs` |

**当前状态：** 两项工具均已从原目录迁入本目录；Android App 本身不依赖它们才能独立运行。

## 收录规则

1. Android 应用源码、资源、Gradle、应用内单元测试和 Android instrumentation tests 留在 `development/android/`。
2. 独立 Python/Node 工具不放入 Android Gradle 工程。
3. 纯研究方案、技术比较和未形成可运行工具的材料放在 `experiments/`。
4. 每个工具目录应有 README、依赖说明、运行方式和测试方式；适用时保留许可证。
5. 工具测试通过不等于 Android App 功能已实现或通过实机验证。
