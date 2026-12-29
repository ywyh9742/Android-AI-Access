# 远端分支现状

> 核验日期：2026-12-29。以下是当前远端可见分支事实清单，不代表用户授权对其进行结构性操作。

## 主线与开发区分工

- `main` 是唯一主线及默认分支，只维护稳定项目规则与入口文档；不保存 APK、版本源码快照、版本台账或测试/修复归档。
- **禁止在 `main` 上进行 Android 应用源码开发、日常代码修改或构建工作区维护。**
- Android 应用唯一活动开发工作区位于现有分支 `integration/repository-cleanup-2026-12-26` 的 `development/android/`。
- 后续 Android 源码开发、修复和构建准备均在该现有开发工作区进行；版本归档统一维护在现有工作区 `integration/repository-cleanup-2026-12-26` 的 `insurance/`、`release/`、`fixes/` 与 `index/` 中。
- 不得创建新分支，不得擅自删除、重命名、切换、移动、合并或重分类任何分支。
- `trunk` 是独立历史 ref，不是主线，不得自动同步或合并。

## 当前远端分支清单

- `archive/mainline-pre-unification-2026-12-26`
- `archive/0.0.12-buildkite-recovery`
- `design/0.0.11-unified-experience`
- `feature/0.2.5-ui-permissions-chat`
- `feature/0.2.6-ai-chat-redesign`
- `feature/0.2.7-field-fixes`
- `feature/0.2.8-unified-config-chat-ui`
- `fix/android-theme-resource-linking`
- `fix/0.0.14-rounded-outline-test`
- `fixes/build-015-gradient-drawable-startup-crash`
- `fixes/screen-visual-regression-2026-12-21`
- `freeze/0.0.14-2026-12-26`
- `integration/repository-cleanup-2026-12-26`（当前 Android 活动开发工作区）
- `main`
- `recovery/restore-missing-apk-archives-2026-12-24`
- `recovery/restore-missing-apks-clean-2026-12-24`
- `recovery/0.0.12-only`
- `recovery/0.0.13-only`
- `test/0.0.11-screen-ui-recovery`
- `test/0.0.11-test-build-001`
- `test/0.0.12-panel-logic-rebuild`
- `test/0.0.13-ui-hierarchy-gradient`
- `test/0.0.14-interactive-theme-refresh`
- `test/0.0.15-core-ui-recovery`
- `test/0.2.9-test-build-001`
- `test/0.2.10-test-build-001`
- `test/0.2.11-test-build-001`
- `test/0.2.12-test-build-001`
- `trunk`

## 管理边界

1. 本清单只记录远端实际存在的分支，不授权创建、删除或调整分支结构。
2. 分支存在不等于用户授权，也不等于它们属于当前开发流程。
3. Android 开发固定使用上述已存在的开发分支和 `development/android/`；不得在主线开工。
4. 主线不接收版本归档材料；归档索引和证据均维护在现有工作区。
5. 任何分支结构或默认分支设置变更，都必须先取得用户对具体操作的明确授权。
