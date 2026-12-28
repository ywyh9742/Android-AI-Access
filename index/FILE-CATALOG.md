# 完整文件目录

> 本页记录当前活动工程、关键配置和索引入口；历史源码快照不逐文件展开。精确文件存在性以当前查看分支的文件树为准。

## 根目录

| 路径 | 用途 |
|---|---|
| `README.md` | 唯一项目与 AI 工作入口 |
| `WORK-LOG.md` | 持续工作日志，不是入口 |
| `.gitignore` | Git 忽略规则 |
| `wechat-pay.png` | 历史图片资源；用途未核实，暂不移动或删除 |

## 固定七个顶层业务目录

| 路径 | 职责 | 主要内容 |
|---|---|---|
| `config/` | 仓库级配置 | 历史构建容器资料；当前 CI 工作流由 Bitrise 管理 |
| `experiments/` | 研发工作区 | `android/` 活动工程、`development-and-testing/` 独立工具、研究资料 |
| `fixes/` | 缺陷与修复 | 审计、修复方案、版本实测记录 |
| `index/` | 项目索引 | 架构、状态、导航、规范、历史日志 |
| `insurance/` | 保险归档 | APK、SHA-256、历史恢复资料 |
| `release/` | 版本管理 | manifest、版本总表、不可变源码快照 |
| `trash/` | 待清理区 | 仅放已确认无效或废弃的内容 |

`.github/` 是 GitHub 平台配置，不属于业务目录；根目录不再设置其他业务目录。

## Android 活动工程

`experiments/android/` 是唯一活动 Android Gradle 工程，包含源码、资源、Gradle、JVM 测试、instrumentation 测试和工程内 CI 脚本。

历史版本源码快照仍保留其原始内部路径 `development/android/`，位于 `release/source-code/test-version/<版本>/`，不可修改。

- `experiments/android/app/src/main/java/dev/feiyu/faar/ScreenTextRecognition.kt`：从 MediaProjection 最新帧执行本机 ML Kit 中文 OCR，将物理屏幕坐标缩放到帧像素后尽力排除无障碍节点标记的密码/可编辑区域。
- `experiments/android/app/src/test/java/dev/feiyu/faar/ScreenTextRecognitionTest.kt`：覆盖敏感区域坐标缩放和无效尺寸拒绝。

## 独立工具与客户端

- `experiments/development-and-testing/androguard-mcp-bridge/`：Python APK/DEX 静态分析 MCP 服务及测试。
- `experiments/android/adapters/faar-local-client.mjs`：Node.js 本地客户端适配器。
- `insurance/archive-recovery/`：已退役的历史 APK 恢复脚本，仅供追溯，禁止运行。

## 版本与 APK

当前仓库内有 14 个唯一 APK 和 14 个 SHA-256 sidecar；版本身份、来源与状态以 `release/manifest.json` 和 `release/INDEX.md` 为准。当前已归档 14 份不可变源码快照；0.0.14 来源 commit `713c03c3b73c9e1246485ed491c579e550f5d3e6`，Android tree SHA `fa2830e5fe45676cb7017e0b2456a58552fd7203`。具体版本列表见 `release/source-code/README.md`。

## 关键索引

- `fixes/0.0.15_DEVELOPMENT_RECORD.md`：0.0.15 当前开发范围、修复状态与 CI 前验收清单。
- `index/BRANCH-TREE.md`：现有分支事实清单；不代表允许擅自创建分支。
- `index/QUICK-FIND.md`：按任务查找入口。
- `index/IMPLEMENTATION_STATUS.md`：历史实现能力盘点。
- `index/ANDROID_AI_ACCESS_SYSTEM_MAP.md`：系统架构与模块关系。
- `index/PRODUCT_VISION.md`：产品定位与规划。
- `index/history/docs/REPOSITORY-ORGANIZATION.md`：目录、分支与维护规则。
- `index/history/docs/CONFIGURATION-INDEX.md`：配置索引。
- `index/history/work-logs/WORK-LOG-2026.md`：较早工作日志。
