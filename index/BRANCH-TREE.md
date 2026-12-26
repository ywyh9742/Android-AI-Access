# Git 分支树与清理状态

> 盘点日期：2026-12-26；共核对 28 条远端分支（含 `main` 与 `trunk`）。此图按分支用途分组，不代表 Git commit 的父子关系。比较数据以盘点基点 `28c7173e09e2922a9c94dde3017ac354a3767643` 对比 `trunk` 得出；文档整理提交只会让旧分支的 behind 数增加，不改变其独有提交判断。

## 当前工作主线

```text
trunk  [唯一活动开发主线]
main   [GitHub 默认分支别名；整理完成后与 trunk 指向同一提交]
```

- 只在 `trunk` 开发。
- `main` 当前仍是 GitHub 默认分支，必须保持与 `trunk` 同步；切换默认分支到 `trunk` 后才可删除。
- 原始旧主干已单独保存在 `archive/mainline-pre-unification-2026-12-26`。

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

## 清理结论

| 分支 | 当前判断 | 原因 |
|---|---|---|
| `main` | 待默认分支切换后删除 | 仅作默认分支别名，与 `trunk` 同步 |
| `integration/repository-cleanup-2026-12-26` | 可删除 | 已并入 `trunk`，无独有提交 |
| `fixes/build-015-gradient-drawable-startup-crash` | 可删除 | 相对 `trunk` 无独有提交 |
| `test/0.0.13-ui-hierarchy-gradient` | 可删除 | 相对 `trunk` 无独有提交 |
| `test/0.0.14-interactive-theme-refresh` | 可删除 | 与冻结分支 `freeze/0.0.14-2026-12-26` 指向同一 commit |
| 其他历史分支 | 暂时保留 | 含独有提交或有明确来源追溯价值 |

**重要：** 以上“可删除”只表示分支 ref 没有独有提交需要迁移，不表示其内容已经从历史提交、tag 或其他证据中抹除。删除前仍应确认没有打开的 PR、部署或外部自动化依赖。

## 当前工具限制

本次连接可以读取、比较和创建分支，也能移动分支 ref，但不提供 GitHub 默认分支设置和删除分支 ref 的操作。因此已完成分支盘点与安全候选识别，未伪称已删除分支。默认分支切换入口：[仓库设置](https://github.com/ywyh9742/Android-AI-Access/settings)；分支管理：[Branches](https://github.com/ywyh9742/Android-AI-Access/branches)。
