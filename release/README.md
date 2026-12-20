# FAAR 历史 APK 归档

本目录保存 Buildkite 历史 APK 的**来源查询记录**，不保存 APK 文件本体。

## 从哪里开始

- **找构建、找 APK 记录：** [INDEX.md](INDEX.md)
- **机器读取全部记录：** [manifest.json](manifest.json)
- **字段和溯源规则：** [TRACEABILITY.md](TRACEABILITY.md)

## 当前归档状态

- 共 12 个构建：#21、#24、#26–#32、#37、#39、#40。
- 12/12 个 Artifact 已按文件名和文件大小唯一匹配，状态均为 `finished`。
- 每个构建有独立的 `.link.json`，记录 Artifact ID、Job ID、SHA-1 和固定 API 查询入口。
- APK 二进制没有上传到 GitHub；下载需要 Buildkite token（至少 `read_artifacts` 权限）。
- 固定 API 地址是查询入口，不是公开直链；实际下载地址需认证后重新获取，且为临时地址。

**注意：** “初始错误版本”只是归档分类，不代表已确认闪退。实机测试状态仍为 unknown，闪退归因为 unconfirmed。
