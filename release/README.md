# Android AI Access 历史 APK 来源记录

本目录保存 Buildkite 历史 APK 的**来源查询记录**。已实际取得并归档的 APK 本体单独存放于仓库根目录 `insurance/`，避免把来源元数据误认为二进制备份。

## 从哪里开始

- **查找构建来源记录：** [INDEX.md](INDEX.md)
- **查找已归档 APK 本体：** [保险归档目录](../insurance/)
- **机器读取全部记录：** [manifest.json](manifest.json)
- **字段和溯源规则：** [TRACEABILITY.md](TRACEABILITY.md)

## 当前归档状态

- 共 12 个构建：#21、#24、#26–#32、#37、#39、#40。
- 12/12 个 Artifact 已按文件名和文件大小唯一匹配，状态均为 `finished`。
- 每个构建有独立的 `.link.json`，记录 Artifact ID、Job ID、SHA-1 和固定 API 查询入口。
- 除 Build #21 外，其余历史 APK 本体目前未在本目录保存；对应来源记录仍需 Buildkite token（至少 `read_artifacts` 权限）查询下载。
- Build #21 APK 本体已存入 `insurance/Build-021-app-debug.apk`，并有 `insurance/Build-021-manifest.json` 记录 SHA-1/SHA-256 和固定仓库路径。
- 固定 API 地址是查询入口，不是公开直链；实际下载地址需认证后重新获取，且为临时地址。

**注意：** “初始错误版本”只是归档分类，不代表已确认闪退。实机测试状态仍为 unknown，闪退归因为 unconfirmed。
