# FAAR 历史 APK 链接总索引

> 每个构建都有独立的 `.link.json`，放在对应分组目录内；本页负责总查找，`manifest.json` 负责机器可读的完整登记。

## 构建索引

| 分组 | 构建 | 预期文件大小 | 单文件查询记录 |
|---|---:|---:|---|
| 初始版本 | #21 | 67,593,852 bytes | [Build-021-app-debug.apk.link.json](initial-version/Build-021-app-debug.apk.link.json) |
| 初始错误版本 | #24 | 67,593,852 bytes | [Build-024-app-debug.apk.link.json](initial-error-versions/Build-024-app-debug.apk.link.json) |
| 初始错误版本 | #26 | 67,610,236 bytes | [Build-026-app-debug.apk.link.json](initial-error-versions/Build-026-app-debug.apk.link.json) |
| 初始错误版本 | #27 | 67,610,236 bytes | [Build-027-app-debug.apk.link.json](initial-error-versions/Build-027-app-debug.apk.link.json) |
| 初始错误版本 | #28 | 67,610,236 bytes | [Build-028-app-debug.apk.link.json](initial-error-versions/Build-028-app-debug.apk.link.json) |
| 初始错误版本 | #29 | 67,610,236 bytes | [Build-029-app-debug.apk.link.json](initial-error-versions/Build-029-app-debug.apk.link.json) |
| 初始错误版本 | #30 | 67,610,236 bytes | [Build-030-app-debug.apk.link.json](initial-error-versions/Build-030-app-debug.apk.link.json) |
| 初始错误版本 | #31 | 67,610,236 bytes | [Build-031-app-debug.apk.link.json](initial-error-versions/Build-031-app-debug.apk.link.json) |
| 初始错误版本 | #32 | 67,610,236 bytes | [Build-032-app-debug.apk.link.json](initial-error-versions/Build-032-app-debug.apk.link.json) |
| 初始错误版本 | #37 | 67,610,236 bytes | [Build-037-app-debug.apk.link.json](initial-error-versions/Build-037-app-debug.apk.link.json) |
| 初始错误版本 | #39 | 67,610,236 bytes | [Build-039-app-debug.apk.link.json](initial-error-versions/Build-039-app-debug.apk.link.json) |
| 初始错误版本 | #40 | 67,610,236 bytes | [Build-040-app-debug.apk.link.json](initial-error-versions/Build-040-app-debug.apk.link.json) |

## 链接类型与有效期

- 每个 `.link.json` 保存 Buildkite REST API 的固定“列出该构建 artifacts”入口。它不是临时签名下载地址。
- 查询需要 Buildkite API token，且至少有 `read_artifacts` scope；仓库公开不代表 Buildkite 私有产物公开。
- Buildkite 的 artifact 下载接口会返回临时下载地址。官方文档要求假设该地址约 60 秒有效，因此不把它当永久链接保存。
- 查询结果必须同时匹配原始文件名 `app-debug.apk` 和清单中的字节数，并且唯一命中。零命中或多命中都标记为未解决，不猜 Artifact ID。
- 当前 12 个记录已创建；Artifact ID / Job ID / 实际下载地址尚未完成认证查询，状态保持待核验。

## 其他文档

- [总说明](README.md)
- [字段规范](TRACEABILITY.md)
- [机器清单](manifest.json)
- [初始版本说明](initial-version/README.md)
- [初始错误版本说明](initial-error-versions/README.md)

## 核验结果（2026-12-20）

- Buildkite API 已对 #21、#24、#26–#32、#37、#39、#40 完成认证查询。
- 12/12 均以 `app-debug.apk` 文件名和预期字节数唯一匹配，Artifact 状态均为 `finished`。
- 每个构建的独立 `.link.json` 已记录 Artifact ID、Job ID、固定 Artifact API 地址和 Buildkite SHA-1；`manifest.json` 同步登记。
- GitHub 回读核验：12/12 独立记录均包含唯一匹配状态和 Artifact/Job ID。
- APK 二进制尚未复制进 GitHub；Buildkite 的临时签名下载 URL 未保存，下载时需重新认证获取。
