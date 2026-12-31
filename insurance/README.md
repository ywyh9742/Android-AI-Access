# APK 保险归档

> 本目录是仓库内唯一 APK 备份区，用于离线取回、还原和 SHA-256 校验；不代表公开发行。

## 命名与规则

- 内部测试 APK：`Android-AI-Access-<版本>-test.apk`。
- 内部正式验证 APK：`Android-AI-Access-<版本>-internal.apk`；不代表公开发行。
- 每个 APK 配套同版本 `.sha256` sidecar。
- 同一软件版本只保留一个唯一 APK，不按 CI Build 重复存包。
- 内部测试版与内部正式验证版分开管理。
- `0.1.0`：首个内部正式验证版；与 0.0.21 属于同一功能版本，仅版本标识不同。两套 APK/SHA/源码快照分别保留，不互相覆盖。
- `0.2.0`：仅为空位标记，尚未分配。
- 外部发行包仅在真实对外发行时使用 `vX.Y.Z`，并与内部来源版本建立映射。

## 当前已归档 APK

- 历史测试版：`0.2.1–0.2.10`（其中 0.2.1 仍为候选包，APK 内部版本身份待独立核验）。
- `0.1.0`：本轮正式验证版已归档；`0.2.0` 仍为空位标记。


## 校验

在仓库根目录执行：

```sh
sha256sum -c insurance/Android-AI-Access-<版本>-test.sha256
```

校验失败时不要安装或覆盖备份。每个版本的实际状态、SHA-256 和来源以 [版本总表](../release/INDEX.md) 及 [manifest](../release/manifest.json) 为准。

## 最新归档版本

- `0.0.14`：67,724,924 bytes；SHA-256 `4d322b4dcf496cee7c50eef004aefb6484cdcef3f399ad444f778095c1efa417`。
- `0.0.15`：67,675,860 bytes；SHA-256 `2dd15c773a90e37c04db5b3f231463e0085bedd14d23b539b045c383b976155e`。
- `0.0.16`：67,692,244 bytes；SHA-256 `710184b441c6df7482056de8d9d0f0e004ae9f03627825a2c0a032e06a738cd7`。
- `0.0.17`：67,757,816 bytes；SHA-256 `a599b49c8de6e0347bbe1a82c4360545411ce8140fa830fb6dd3f397c634b0f5`。



- 0.0.18 唯一 APK：67790588 bytes；SHA-256 3e23beeb5e36cea329281180c846636786819b1a8e2956017cb33413fa9544c9。

- 0.0.19 唯一 APK：67790588 bytes；SHA-256 0b303b9bf2539c9822d9e6e80098b82be8dfb831dbf74c91765e2c0f33a273dd。
- 0.0.20：67,806,972 bytes；SHA-256 72275fcc006029d843c6d66d4984d33ebc15d774d1fce2246f340d7b6e7e148a。
- 0.1.0：67,823,352 bytes；SHA-256 bbe7512623e90c0401f5a96ccdbcdff8e7d64e68a17d9ce923e29fc44d0b66c9。
- `0.0.22`：[唯一测试 APK](Android-AI-Access-0.0.22-test.apk)；67,839,740 bytes；SHA-256 `b7fa6bb229357f1d211d28812a659416385b2f9911a4b1d396cc147b829e4ab6`。
