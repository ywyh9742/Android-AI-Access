# APK 保险归档

> 本目录是 Android-AI-Access 已保留 APK 的仓库内备份区，用于离线取回、还原和校验；不是公开发行目录。

## 查找规则

- 内部测试/正式验证 APK 按内部软件版本命名：`Android-AI-Access-<版本>-test.apk`。
- 外部发行 APK 使用带 `v` 前缀的外部版本号，并在发行记录中映射到内部来源版本；本目录仍是备份区，不代表公开发行。
- 完整编号规则见 [版本编号规范](../release/VERSIONING.md)。
- 每个 APK 配套一个同版本 `.sha256` 文件。
- 同一软件版本只保留一个唯一 APK，不按构建编号重复存包。
- APK 来源、版本实测和当前归档状态以 [版本总表](../release/INDEX.md) 为准。
- APK 的对应源码快照见 [源码快照导航](../release/source-code/README.md)。

## 版本号调整（已生效）

新测试序列已经从旧的 `0.2.x` 编号方式切换为 `0.0.x`，当前为 `0.0.11`、`0.0.12`、`0.0.13`。历史 `0.2.1–0.2.10` 不改名、不覆盖；版本总表按历史版本在前、新测试序列在后的固定顺序排列。Buildkite 构建编号不是软件版本号。

## 当前归档范围

- 历史版本：0.2.1–0.2.10。
- 新测试序列（版本号已调整为 `0.0.x`）：0.0.11、0.0.12、0.0.13（APK、SHA-256 sidecar 与源码快照均已进入本仓库）。历史版本 `0.2.1–0.2.10` 保留原号，按历史序列归档。
- 0.2.1 是候选 APK，二进制内部版本身份仍待独立核验。
- 0.0.12 唯一 APK 来自 Buildkite [#1497](https://buildkite.com/ywyh9742/android-ai-access/builds/1497)，由 [#1595](https://buildkite.com/ywyh9742/android-ai-access/builds/1595) 恢复入库；已核验 APK SHA-256 与来源 SHA256SUMS 一致。#1595 未独立读取 APK 内 versionName/versionCode，不能把源码配置字段当作二进制核验结果。
- 其他版本的具体文件完整性和 SHA-256 以版本总表及对应 sidecar 为准。

## 校验

先进入保险目录，再校验对应 sidecar：

```sh
cd insurance
sha256sum -c Android-AI-Access-<版本>-test.sha256
```

sidecar 内记录的是 APK 文件名（相对 insurance/ 目录），因此必须在该目录执行；校验失败时不要安装或覆盖原有备份。

- 0.0.13（唯一 APK、SHA-256 sidecar 与精确源码快照已归档；Buildkite #1660 CI Passed，实机状态单独记录）。
