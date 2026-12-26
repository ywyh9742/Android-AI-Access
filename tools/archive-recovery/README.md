# 历史 APK 恢复工具（维护状态：暂停）

> **当前不可直接运行。** 该工具最初用于批量补齐历史 APK；目前 0.0.11 与 0.2.1–0.2.10 的 APK 已在仓库，唯一尚缺的是 0.0.12 APK。Buildkite #1550 曾因 API 返回 401 Unauthorized 在下载阶段失败，未恢复 APK。修复并验证 Buildkite 读取凭据前，不要手动触发批量恢复流程。

## 当前真实状态

- 已归档：0.0.11、0.2.1–0.2.10 的唯一 APK 与 SHA-256 sidecar。
- 部分归档：0.0.12 的 108 文件源码快照已在仓库；APK 二进制仍未进入 `insurance/`。
- 旧恢复流程覆盖了大量已归档版本，不能再按原 README 的“批量恢复”范围执行。
- 旧的 0.0.11 单独 workflow 引用了不存在的 `archive-0.0.11-build-1363.sh`，已标记停用。
- 0.2.9/0.2.10 单独 workflow 对应的 APK 已存在于 `insurance/`，已标记停用。

## 后续恢复边界

只允许针对 0.0.12 这一软件版本做单版本恢复；先修复并验证只读 Buildkite Artifact 认证，再校验来源 commit、Artifact/Job、APK 内 versionName/versionCode、SHA-256。不得重复归档其他版本，不得按 Buildkite build number 建立独立档案，不得创建 GitHub Release。

脚本保留为历史维护材料；本 README 不提供可直接执行的批量触发命令。
