# Release 归档索引

版本身份与验收状态分开管理。当前分类按确认结果登记；Build 编号从上到下递增。

## 版本分类

| 正式版 | 测试版 |
|---|---|
| Build #12（正式版） | — |
| — | Build #14（维修版本） |
| — | Build #18（自动化测试版） |
| — | Build #21（初始版本，待实机验收） |

Build #21 在完成实际安装、启动和功能验收前，保持测试版身份；验收后再决定是否转为正式版。Build 编号不等同于应用版本号。

## 安装包与归档记录

- Build #12：分类为正式版；当前归档索引尚未找到对应 APK / Artifact 文件记录，不能据此生成下载入口。
- Build #21 APK：[insurance/Build-021-app-debug.apk](../insurance/Build-021-app-debug.apk)
- Build #21 Artifact 查询记录：[Build-021-app-debug.apk.link.json](initial-version/Build-021-app-debug.apk.link.json)
- Build #21 完整性清单：[insurance/Build-021-manifest.json](../insurance/Build-021-manifest.json)
- Build #14 维修源码：[Build #14 维修源码](source-code/repair-version/build-014/README.md)

## 历史构建与使用记录

- Buildkite #18 自动化测试记录：**Passed**，耗时 **3m23s**；关联提交 `62d92e4`（提交说明为“Buildkite #14 APK unable to open”，属于记录 #14 APK 无法打开的文档提交，不应当作 #18 APK 源码版本）。CI 执行：`androguard-mcp-bridge` unittest、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug`。产物 Debug APK 约 64.5 MB，SHA-256 `70f00c813c08ab25d4434fdbb7689772e9398f19b2a18f9554b5d6c19244a87f`。目前只有自动化构建/测试通过记录，没有人工安装、启动或实机操作证据。

## 源码归档

- [源码归档总目录](source-code/README.md)
- **Build #21 测试候选源码**：[source-code/initial-version/build-021/](source-code/initial-version/build-021/) — 源码提交号仍待从 Buildkite 记录确认；当前不以开发目录冒充原始快照。
- **Build #14 维修源码**：[source-code/repair-version/build-014/](source-code/repair-version/build-014/) — 已归档 100 个 Android 工程文件；来源提交 `91086cbaa0dbc66c9d3554119e405058fc47f35e`。

## 通用追溯规则

构建来源、Artifact 元数据和完整性证据字段定义见 [TRACEABILITY.md](TRACEABILITY.md)。机器可读索引见 [manifest.json](manifest.json)。

## Build #21 实机反馈与 UI 调整待办

- **已发现问题**：实机显示时，部分文字与背景颜色相同或过于接近，造成文字无法辨认。
- **调整基准**：显示方面沿用 Build #18 的 UI，不重做整体布局。
- **微调要求**：仅轻微调整 UI 背景色，降低背景对 UI 边框及圆角的强调；同时保证文字与背景具有清晰对比度。
- **状态**：待后续修正并重新实机验收；当前仅记录需求，未修改运行代码。


## 三条独立版本线

| 类型 | 编号规则 | 含义 |
|---|---|---|
| 测试版本 | 0.2.x | 日常开发、修复、CI/模拟器/实机测试；例如 0.2.10。 |
| 正式版本 | 0.3.x | 内部确认稳定、可作为正式使用版本；不等于对外发行。 |
| 实际发行版本 | 1.0.0 起独立递增 | 经单独筛选并明确批准后，面向外部用户提供下载。 |

三条版本线独立登记。测试通过不自动转正式；正式版本不自动转为实际发行版本。

## 0.2.10 测试版本

- 分支：test/0.2.10-test-build-001；应用版本 0.2.10 / versionCode 6。
- 目标：修正 0.2.9 启动时进入旧版原生控制界面的路由回退；将 Launcher 指向 FaarHomeActivity，当时保留 FaarControlCenterActivity 作为内部页面；该重复控制中心已在 0.2.12 测试分支退役。
- 状态：源码修改已写入测试分支；CI、APK 安装及实机 UI 验收待执行。该版本目前不是正式版本或实际发行版本。
- 详细记录：[0.2.10 UI 启动入口回退修复](../fixes/0.2.10_UI_LAUNCHER_REGRESSION_2026-12-24.md)。


## 0.2.10 Build #790 验收状态更正

Buildkite #790 虽然 CI Passed，但用户安装后仍进入旧版控制中心，故 **UI 实机验收失败**，不得作为修复成功包交付。历史 APK 与源码追溯保留，不删除、不冒充通过。后续 0.2.11 分支修正了协议确认后的跳转，Buildkite #819 CI 已通过；但完整 UI/法律入口审计发现仍有重复旧页面和过期版本信息，因此不作为最终验收。0.2.12 分支继续统一并清理这些入口，CI 与实机验收待完成。详见 [根因与修复记录](../fixes/0.2.10_UI_LAUNCHER_REGRESSION_2026-12-24.md)。


## 0.2.11 测试版本

- 分支：`test/0.2.11-test-build-001`；应用版本 0.2.11 / versionCode 7。
- Buildkite #819：CI Passed；仅证明自动化构建/测试通过，不代表实机 UI 或整包验收通过。
- 审计结论：协议同意后的入口已指向 `FaarHomeActivity`，但仍存在重复旧控制中心、重复协议 UI 和过期版本显示；由 0.2.12 继续清理。

## 0.2.12 测试版本

- 分支：`test/0.2.12-test-build-001`；应用版本 0.2.12 / versionCode 8。
- 变更：统一协议版本常量与法律文件入口；移除不可达的重复协议 UI；设置入口统一回到新版首页；删除已无调用方的旧控制中心 Activity；版本显示和 MCP 客户端元数据改为读取安装包真实 versionName；外部分享进入 AI 聊天前也必须通过同一协议/隐私同意门禁；法律文本和本机桥接协议已同步到当前实现，法律版本为 4.5.0；Buildkite 与本地构建均执行 APK 本体身份和父提交版本回退检查。
- 状态：源码已提交；Buildkite、APK 内身份核对和实机验证待完成。不得使用 #819 或 #790 APK 冒充 0.2.12。
- 详细记录：[0.2.12 旧 UI 与法律入口清理](../fixes/0.2.12_LEGACY_UI_AND_LEGAL_CLEANUP_2026-12-24.md)。
