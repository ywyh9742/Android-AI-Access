# APK 保险归档

> 本目录是仓库内唯一 APK 备份区，用于离线取回、还原和 SHA-256 校验；不代表公开发行。

## 命名与规则

- 内部测试 APK：`Android-AI-Access-<版本>-test.apk`。
- 每个 APK 配套同版本 `.sha256` sidecar。
- 同一软件版本只保留一个唯一 APK，不按 CI Build 重复存包。
- 所有内部版本均为测试版；`0.1.0`、`0.2.0` 只是保留的历史测试编号槽。
- 外部发行包仅在真实对外发行时使用 `vX.Y.Z`，并与内部来源版本建立映射。

## 当前已归档 APK

- 历史测试版：`0.2.1–0.2.10`（其中 0.2.1 仍为候选包，APK 内部版本身份待独立核验）。
- 新测试序列：`0.0.11`、`0.0.12`、`0.0.13`、`0.0.14`、`0.0.15`。
- `0.0.14` APK、SHA-256 sidecar 与精确源码快照均已归档；实机安装结果待确认。
- `0.1.0`、`0.2.0` 无 APK，保留占位，不代表归档完成。

## 校验

在仓库根目录执行：

```sh
sha256sum -c insurance/Android-AI-Access-<版本>-test.sha256
```

校验失败时不要安装或覆盖备份。每个版本的实际状态、SHA-256 和来源以 [版本总表](../release/INDEX.md) 及 [manifest](../release/manifest.json) 为准。

## 0.0.14 测试版

- APK：`Android-AI-Access-0.0.14-test.apk`
- 大小：67,724,924 bytes
- SHA-256：`4d322b4dcf496cee7c50eef004aefb6484cdcef3f399ad444f778095c1efa417`
- 来源：Bitrise Build #6
- 包名：`dev.feiyu.faar`
- versionCode：9
- 源码快照：[0.0.14 精确源码快照](../release/source-code/test-version/0.0.14/README.md)；来源 commit `713c03c3b73c9e1246485ed491c579e550f5d3e6`。
- 用途：备份与还原，不代表公开发行。


## 0.0.15 测试版

- APK：`Android-AI-Access-0.0.15-test.apk`
- 大小：67,724,928 bytes
- SHA-256：`ba41e8fdc5315d8d9bfda06963e61f2d173c259ee981202d2c79bfaf9017d22c`
- 来源：GitHub Actions Run 52260075862。
- 源码快照：[0.0.15 精确源码快照](../../release/source-code/test-version/0.0.15/README.md)。
- 用途：备份与还原，不代表公开发行；CI 通过不代表实机验收通过。
