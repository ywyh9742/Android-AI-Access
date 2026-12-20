# 初始版本：Buildkite #21

- 归档 ID：`faar-bk-21-apk`
- 原始产物：`app-debug.apk`，预期大小 67,593,852 bytes
- 本构建独立查询记录：[Build-021-app-debug.apk.link.json](Build-021-app-debug.apk.link.json)
- 查询入口：Buildkite REST API 的 build artifacts 列表端点（见同目录 JSON）。
- 状态：查询入口已登记；Artifact ID / Job ID 尚待使用具备 `read_artifacts` 权限的 token 核验。
- 实机安装/启动：未知；闪退归因：未确认。

固定查询入口不等于直接下载地址。需要下载时应重新请求 Buildkite 的 artifact 下载接口获取临时地址。
