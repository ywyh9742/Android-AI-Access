# 持续工作日志

> 只记实际仓库工作；每项一条、简短可核验。保留最近 20 条，更早记录按年份归档到 `index/history/work-logs/`，不删除历史。

格式：`日期｜任务 — 改动路径；验证结果；待办/风险；commit SHA`。未执行的验证明确写“未执行”；无改动写“无”。

## 最近记录

- **2026-12-21｜屏幕接入与视觉回归第一阶段修复** — 在 `fixes/screen-visual-regression-2026-12-21` 分支更新 `ProjectionService.kt`、`FrameSnapshotBridge.kt`、`MainActivity.kt`、`FaarAppearance.kt`、`FaarControlCenterActivity.kt`、`FaarAppearanceStyleTest.kt`，并更新缺陷记录；新增采集状态/错误回传与启动确认轮询、JPEG 解码器错误反馈，统一页面背景/卡片/字体/圆角，保留 8 个强调色入口并增加一致性回归断言。源码回读核对：启动成功/失败状态、JPEG 解码异常传递、UI 轮询引用和主题测试断言一致；未执行 Android 构建、单测、Lint、模拟器或 Redmi K80 实机测试。风险：H.264 实际帧、JPEG 首帧和 DSH 客户端接收仍待设备验证；不得视为端到端修复。最新代码测试提交：`21de1c3a8ad838fddcd0e0e8bdb57cbcdc4470f8`；相关运行代码提交：`a3e412d0d0a56349763730fae36a9f7a6f6c4fd7`。

- **2026-12-21｜屏幕接入与视觉回归首轮审查** — 新增 `fixes/SCREEN_AND_VISUAL_REGRESSION_2026-12-21.md`；确认视觉系统存在多套风格并行、全局对比度修正可能覆盖语义色；确认屏幕服务启动后立即提示成功、未等待服务确认，真实采集失败根因仍待设备日志。未改运行代码、未删除文件。验证：只读核对 main 源码/Manifest/状态文档；未执行 Android 构建、单测、Lint、模拟器或实机测试。待办：补齐服务状态反馈并实测 H.264/JPEG 两条链路。审查记录提交：`87eab033e92a4a6096f63dab48f2963a0438987c`。
- **2026-12-21｜建立统一 AI 入口** — 新增 `AI-START-HERE.md`；更新根 README、index 导航、工作规则和两份文件索引。验证：入口与索引核对、完整 Git tree 未截断；未执行 Android 构建/测试/Lint/实机验证。提交：`677f8a0a913d04df5cf3079e5f9f852aebd4093b`。
- **2026-12-21｜压缩统一手册** — 精简 `AI-START-HERE.md`，保留架构、规则、目录、导航、验证和安全边界；未删除专项资料、未改运行代码。验证：主分支文件及完整 Git tree 核对；未执行 Android 构建/测试/Lint/实机验证。提交：`c067fddd0ad6d785ccb1d03f8e27f5171b4a9a2b`。

## 历史归档

暂无。达到 20 条记录后按规则归档。

- **2026-12-21｜清理冗余占位与配置副本** — 删除 `config/.github/dependabot.yml`、`config/.gitignore`、`trash/.gitkeep`；保留根目录实际生效配置。验证：删除后重新读取完整 Git tree（未截断），共 189 项；未执行 Android 构建/测试/Lint。提交：`b230fcda5e75170f2730fdb4acdbd1f24014c733`。

- **2026-12-21｜清理过期索引与重复文档** — 删除 `index/history/docs/REPOSITORY-INDEX.md`、`index/history/index/navigation/master-index.md`、`index/history/index/overview/project-overview.md`、`index/history/index/standards/development-rules.md`、`index/FILE-RELATION-INDEX.md`；同步移除失效引用，保留当前目录清单与 GitHub 提交历史作为导航/追溯入口。未改运行代码。验证：最新 Git tree 未截断，共 180 项（138 文件、42 目录）；8 个已确认删除路径均不存在；未执行 Android 构建/测试/Lint/实机验证。
