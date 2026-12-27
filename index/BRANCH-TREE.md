# 远端 Git 分支现状

> 核验日期：2026-12-28。以下是 GitHub 远端当前可见的 29 条分支 ref 清单，不表示这些分支均经用户授权创建，也不构成保留、删除或改动它们的授权。

## 唯一主线

- **`main`** — 唯一活动主线，也是 GitHub 默认分支。
- 所有仓库整理、开发、修复、版本索引和工作日志均以 `main` 为准。
- 其他分支不作为并行主线。不得擅自创建、删除、重命名、切换、移动、合并或重分类任何分支。
- `trunk` 当前仍是远端存在的独立 ref；它不是主线，不得自动与 `main` 同步或合并。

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
- `integration/repository-cleanup-2026-12-26`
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

1. 本清单只用于说明 GitHub 当前可见的远端分支名称。
2. 分支存在不等于用户授权，也不等于它们属于当前开发流程。
3. 不根据分支名称、提交数量、相似 SHA 或整理便利推断可以删除或合并。
4. 任何分支结构或默认分支设置变更，都必须先取得用户对具体操作的明确授权。
5. 本文只记录现状；若未来经授权发生变化，再按实际结果更新本页。
