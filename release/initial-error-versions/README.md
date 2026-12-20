# 初始错误版本：Buildkite 历史 APK 查询记录

本目录逐个登记以下 11 个构建，每个构建的查询 JSON 与其对应，不合并成 ZIP：

| 构建 | 预期大小 | 独立查询记录 |
|---:|---:|---|
| #24 | 67,593,852 bytes | [Build-024-app-debug.apk.link.json](Build-024-app-debug.apk.link.json) |
| #26 | 67,610,236 bytes | [Build-026-app-debug.apk.link.json](Build-026-app-debug.apk.link.json) |
| #27 | 67,610,236 bytes | [Build-027-app-debug.apk.link.json](Build-027-app-debug.apk.link.json) |
| #28 | 67,610,236 bytes | [Build-028-app-debug.apk.link.json](Build-028-app-debug.apk.link.json) |
| #29 | 67,610,236 bytes | [Build-029-app-debug.apk.link.json](Build-029-app-debug.apk.link.json) |
| #30 | 67,610,236 bytes | [Build-030-app-debug.apk.link.json](Build-030-app-debug.apk.link.json) |
| #31 | 67,610,236 bytes | [Build-031-app-debug.apk.link.json](Build-031-app-debug.apk.link.json) |
| #32 | 67,610,236 bytes | [Build-032-app-debug.apk.link.json](Build-032-app-debug.apk.link.json) |
| #37 | 67,610,236 bytes | [Build-037-app-debug.apk.link.json](Build-037-app-debug.apk.link.json) |
| #39 | 67,610,236 bytes | [Build-039-app-debug.apk.link.json](Build-039-app-debug.apk.link.json) |
| #40 | 67,610,236 bytes | [Build-040-app-debug.apk.link.json](Build-040-app-debug.apk.link.json) |

“初始错误版本”只是归档分组名，不表示这些构建均已被实机确认闪退。当前每条记录的测试状态为 unknown、闪退归因为 unconfirmed。

每条 JSON 保存稳定的 Buildkite artifacts 列表 API 入口、文件名和预期字节数。必须通过认证查询唯一匹配文件名与大小后，才能填写 Artifact ID 和 Job ID。没有唯一命中时不得猜测。
