# FAAR 总导航

先按任务找入口，不要先遍历整个仓库。

## 按任务查找
| 要做什么 | 直接查看 |
|---|---|
| 快速了解项目 | `AGENTS.md`、`history/index/overview/project-overview.md` |
| 看整体架构、模块边界 | `FAAR_SYSTEM_MAP.md` |
| 找原生能力接口和调用约定 | `NATIVE_CAPABILITY_BUS.md` |
| 判断功能是否完成 | `IMPLEMENTATION_STATUS.md` |
| 了解产品目标和规划 | `PRODUCT_VISION.md` |
| 开发 Android 主应用 | `android-runtime/`、`android-runtime/README.md` |
| 编译 Android 应用 | `android-runtime/BUILDING.md`、`android-runtime/ci/` |
| 查 Android 通信协议 | `android-runtime/PROTOCOL.md` |
| 开发 DSH 插件 | `dsh-plugin/`、`dsh-plugin/README.md` |
| 查蓝牙研究实现 | `dsh-plugin/bluetooth/` |
| 使用 APK 分析工具 | `tools/androguard-mcp-bridge/` |
| 查历史 APK 和构建编号 | `release/INDEX.md`、`release/manifest.json` |
| 查版本来源和历史证据 | `release/TRACEABILITY.md` |
| 查工程问题和审计 | `ENGINEERING_AUDIT_2026-12-18.md`、`ENGINEERING_AUDIT_2026-12-17.md` |
| 查可靠性与刷新机制 | `RELIABILITY_AND_REFRESH.md` |
| 查构建、自动化和依赖配置 | `.github/`、`.buildkite/`、`workflows/` |
| 查全部文件的详细清单 | `history/docs/REPOSITORY-INDEX.md` |
| 查配置细节 | `history/docs/CONFIGURATION-INDEX.md` |
| 查第三方许可 | `THIRD_PARTY_NOTICES.md` |

## 七类内容归属
| 分类 | 现有内容位置 |
|---|---|
| 索引 | `AGENTS.md`、`history/index/`、现有项目说明文档、`docs/` |
| 发行 | `release/` |
| 试验 | `android-runtime/`、`dsh-plugin/`、`tools/` |
| 修复 | 根目录工程审计和各工程测试 |
| 配置 | Android/插件配置、`.github/`、`.buildkite/`、`workflows/` |
| 保险 | `release/TRACEABILITY.md`、`release/manifest.json`、`THIRD_PARTY_NOTICES.md` |
| 垃圾 | 暂无自动归档；未经确认的内容不得移入或删除 |

## 路径保护
上表是逻辑分类和查找入口，不代表现有目录已经迁移。Android 工程、插件工程、自动化平台固定目录及其相对路径暂时保持原样。完整文件路径以 `history/docs/REPOSITORY-INDEX.md` 和当前 Git 树为准。
