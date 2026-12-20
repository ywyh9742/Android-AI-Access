# Android AI Access 项目概览

## 项目定位
Android AI Access（Android AI Access）是一个 Android AI Agent 运行环境。核心链路是：

**Android 原生能力 → Android AI Access 受控能力接口 → AI**

Android AI Access 核心是 Android 应用及其原生能力层；DSH 插件只是可选连接器，不决定产品方向。

## 主要组成
| 组成 | 作用 | 当前实际位置 |
|---|---|---|
| Android 主应用 | 屏幕感知、无障碍交互、设备状态、蓝牙能力、AI 接入和本地通信 | `android-runtime/` |
| DSH 连接器 | 把 Android AI Access 的部分能力接入 DSH，提供屏幕与蓝牙相关工具 | `dsh-plugin/` |
| 辅助工具 | APK 静态分析桥接服务 | `tools/androguard-mcp-bridge/` |
| 发行与历史 | APK 构建记录、版本清单和下载溯源 | `release/` |
| 自动化 | Android/插件构建和检查 | `.github/`、`.buildkite/`、`workflows/` |

## 重要技术边界
- Android 权限、Android AI Access 授权和能力运行状态是不同概念，不能互相替代。
- 屏幕采集、外部客户端连接和操作权限均受独立授权控制。
- AI 只能调用明确暴露的工具，不等于任意代码执行。
- 蓝牙研究工具主要处理用户已有的观察数据或捕获文件；不能把分析能力描述成自动扫描、配对或写入能力。
- 设计、接口描述和路线图不代表功能已经实现。

## 继续阅读
- 系统模块和界面归属：`FAAR_SYSTEM_MAP.md`
- 原生能力接口：`NATIVE_CAPABILITY_BUS.md`
- 功能实现状态：`IMPLEMENTATION_STATUS.md`
- 产品定位：`PRODUCT_VISION.md`
- Android 工程说明：`android-runtime/README.md`
- DSH 插件说明：`dsh-plugin/README.md`
