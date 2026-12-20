# FAAR 发布归档与历史 APK 查询

本目录保存历史 APK 的可检索来源记录，不保存 APK 二进制本体。请从 [INDEX.md](INDEX.md) 查找构建，再打开对应分组中的单文件 `.link.json`。

## 查找规则

- 每个 Buildkite 构建均有一份独立查询记录，包含该构建专属的稳定 REST API artifacts 列表入口。
- 固定 API 入口不会像签名下载地址那样短时失效，但查询需要有效 token 和 `read_artifacts` 权限，且 Buildkite 产物可能因保留策略而过期或被删除。
- Buildkite 下载接口返回的签名下载地址是临时地址，不作为长期链接。
- 只有当 API 返回的 artifact 同时满足原始文件名和预期字节数，且唯一命中时，才可确认对应关系。
- Artifact ID、Job ID、SHA-256 和实机测试结果未知时明确留空或标记 pending，不填猜测值。

## 文件
- [总索引](INDEX.md)
- [溯源规范](TRACEABILITY.md)
- [机器清单](manifest.json)
- [Build #21 初始版本](initial-version/README.md)
- [11 个历史错误版本](initial-error-versions/README.md)
