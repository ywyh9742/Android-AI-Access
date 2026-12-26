# Git 分支树与清理状态

> 盘点日期：2026-12-27；共核对 28 条远端分支（含 `main` 与 `trunk`）。此图按分支用途分组，不代表 Git commit 的父子关系。各历史分支的独有提交数沿用 2026-12-26 的比较基点 `28c7173e09e2922a9c94dde3017ac354a3767643`；它们是历史盘点数据，不应当作当前实时 ahead/behind 数。

## 当前工作主线

- `trunk`：唯一活动开发主线。
- `main`：GitHub 默认分支，当前仍保留为默认分支 ref。
- 本次文档整理只提交到 `trunk`，未执行任何分支操作。因此当前 `main` 指向 `f501543c832ff726b6d9594e0b779c18c7dc3f1f`，`trunk` 在本次文档整理后指向更新提交；两者目前并非同一提交。
- 未经用户明确要求，不得创建、删除、重命名、切换或移动任何分支。不得自行切换 GitHub 默认分支，也不得为了同步而擅自移动 `main`。
- 原始旧主干保存在 `archive/mainline-pre-unification-2026-12-26`。

## 历史与来源分支

```text
archive/
├── archive/mainline-pre-unification-2026-12-26   [保留：旧主干原始快照]
└── archive/0.0.12-buildkite-recovery             [保留：恢复来源，29 个独有提交]

design/
└── design/0.0.11-unified-experience              [保留：186 个独有提交]

feature/
├── feature/0.2.5-ui-permissions-chat              [保留：472 个独有提交]
├── feature/0.2.6-ai-chat-redesign                 [保留：556 个独有提交]
├── feature/0.2.7-field-fixes                      [保留：680 个独有提交]
└── feature/0.2.8-unified-config-chat-ui           [保留：732 个独有提交]

fix/
├── fix/android-theme-resource-linking             [保留：201 个独有提交]
└── fix/0.0.14-rounded-outline-test                [保留：1 个独有提交]

fixes/
├── fixes/screen-visual-regression-2026-12-21       [保留：51 个独有提交]
└── fixes/build-015-gradient-drawable-startup-crash [清理候选：0 个独有提交]

freeze/
└── freeze/0.0.14-2026-12-26                       [保留：0.0.14 冻结来源]

recovery/
├── recovery/restore-missing-apk-archives-2026-12-24 [保留：9 个独有提交]
├── recovery/restore-missing-apks-clean-2026-12-24  [保留：5 个独有提交]
├── recovery/0.0.12-only                            [保留：62 个独有提交]
└── recovery/0.0.13-only                            [保留：82 个独有提交]

test/
├── test/0.0.11-screen-ui-recovery                  [保留：122 个独有提交]
├── test/0.0.11-test-build-001                     [保留：122 个独有提交]
├── test/0.0.12-panel-logic-rebuild                [保留：22 个独有提交]
├── test/0.0.13-ui-hierarchy-gradient              [清理候选：0 个独有提交]
├── test/0.0.14-interactive-theme-refresh          [重复候选：与 freeze/0.0.14 指向同一 commit]
├── test/0.2.9-test-build-001                      [保留：50 个独有提交]
├── test/0.2.10-test-build-001                     [保留：63 个独有提交]
├── test/0.2.11-test-build-001                     [保留：70 个独有提交]
└── test/0.2.12-test-build-001                     [保留：137 个独有提交]

integration/
└── integration/repository-cleanup-2026-12-26      [清理候选：已并入 trunk，无独有提交]
```

## 清理盘点（非操作授权）

| 分支 | 盘点判断 | 原因 |
|---|---|---|
| `integration/repository-cleanup-2026-12-26` | 候选 | 已并入 trunk；历史盘点无独有提交 |
| `fixes/build-015-gradient-drawable-startup-crash` | 候选 | 历史盘点相对 trunk 无独有提交 |
| `test/0.0.13-ui-hierarchy-gradient` | 候选 | 历史盘点相对 trunk 无独有提交 |
| `test/0.0.14-interactive-theme-refresh` | 重复候选 | 与冻结分支指向同一 commit |
| 其他历史分支 | 暂保留 | 含独有提交或有明确来源追溯价值 |

以上仅为历史比较结果，不构成删除授权。分支操作必须先得到用户明确要求；任何清理前还须复核当前 ref、PR、部署和自动化依赖。

## 核验入口

- [GitHub 分支列表](https://github.com/ywyh9742/Android-AI-Access/branches)
- [仓库设置](https://github.com/ywyh9742/Android-AI-Access/settings)

本页为人工盘点快照；执行分支操作前必须重新读取 GitHub 实际 refs，不能直接照抄本页旧提交数。
