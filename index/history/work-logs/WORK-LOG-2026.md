# 2026 年工作日志归档

> 从根目录 WORK-LOG.md 原样迁入的较早记录；仅移动，不改写事实。

- **2026-12-23｜将 0.2.9 Buildkite 归档改为仅保存 APK** — 测试分支与 main 的 `config/.buildkite/pipeline.yml` 移除 GitHub Release、版本 tag 和 token 依赖，改为将 APK、SHA256SUMS、BUILD-INFO.txt 分别上传到 Buildkite Artifacts，单项最多重试 3 次；同步更新两分支 `development/android/BUILDING.md`，并在 0.2.9 台账记录 #737 失败与待验证事项。Pipeline 提交：测试分支 `5cb6ee8`、main `015b731`；文档提交：测试分支 `665360a` / `f971c11`，main `4ee734b`。尚未触发新构建，上传重试未在 runner 实测。

- **2026-12-23｜修复 0.2.9 自动归档变量插值问题** — Buildkite #730 Android 验证 Passed、Artifacts 31，但未发布 GitHub Release；执行命令显示局部变量 `status` 与 `IMAGE` 被 Buildkite 提前插值为空。修正测试分支 Pipeline（`ebbb79d`）和 main Pipeline（`0ca57e2`），更新构建说明与 0.2.9 台账。复读 Pipeline 确认双美元转义已保留；修正后新 Build、Release 三资产和下载校验尚未执行。#730 APK 保留，SHA-256 `9cd7e017aedd13607f2a534355f7b9dfa41edf3576e9b98805305f2838d9cf86`。
- **2026-12-23｜修复 0.2.9 Manifest 主题资源链接并产出 APK** — Buildkite #675 日志确认 `:app:processDebugResources` 因 Manifest 主题名不存在而失败；核对资源定义后将引用修正为 `@style/Theme.FAAR`，提交 `b337962`。Buildkite #679 对该提交 Passed（3m09s），31 个 Artifacts；产出 64.5 MB APK，SHA-256 `8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`，并有 BUILD-INFO、SHA256SUMS、Lint 与单测报告。尚未执行 API 35 模拟器或 Redmi K80 实机屏幕采集验证。
