# 2026 年工作日志归档

> 从根目录 WORK-LOG.md 原样迁入的较早记录；仅移动，不改写事实。

- **2026-12-23｜将 0.2.9 Buildkite 归档改为仅保存 APK** — 测试分支与 main 的 `config/.buildkite/pipeline.yml` 移除 GitHub Release、版本 tag 和 token 依赖，改为将 APK、SHA256SUMS、BUILD-INFO.txt 分别上传到 Buildkite Artifacts，单项最多重试 3 次；同步更新两分支 `development/android/BUILDING.md`，并在 0.2.9 台账记录 #737 失败与待验证事项。Pipeline 提交：测试分支 `5cb6ee8`、main `015b731`；文档提交：测试分支 `665360a` / `f971c11`，main `4ee734b`。尚未触发新构建，上传重试未在 runner 实测。
