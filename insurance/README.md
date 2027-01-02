# APK 保险归档

> 本目录是仓库内唯一 APK 归档区，用于离线取回、还原和 SHA-256 校验。内部 APK 归档不代表公开发行；公开发行 APK 需满足真实构建、正式签名和身份验证。

## 命名与规则

- 内部测试 APK：`Android-AI-Access-<版本>-test.apk`。
- 内部正式验证 APK：`Android-AI-Access-<版本>-internal.apk`；不代表公开发行。
- 每个 APK 配套同版本 `.sha256` sidecar。
- 同一软件版本只保留一个唯一 APK，不按 CI Build 重复存包。
- 内部测试版与内部正式验证版分开管理。
- `0.1.0`：首个内部正式验证版；与 0.0.21 属于同一功能版本，仅版本标识不同。两套 APK/SHA/源码快照分别保留，不互相覆盖。
- `0.2.0`：内部正式验证版，对应测试版 0.0.22；同一功能版本，仅版本标识不同。APK 已归档，67,954,424 bytes；SHA-256 `9c70e59489b8c4f32304472ec11917c9412b338e7bec06d8c69612ba7ceac888`。
- 外部发行包使用 `vX.Y.Z`；公开 APK 的 Android `versionName` 使用数字版本号。v1.0.0 已真实构建并使用正式密钥签名，APK 身份及签名验证通过；APK 与 SHA-256 sidecar 已归档。GitHub Releases 页面仍须单独创建并核实。

## 当前已归档 APK

- 历史测试版：`0.2.1–0.2.10`（其中 0.2.1 仍为候选包，APK 内部版本身份待独立核验）。
- 新测试序列：`0.0.11`、`0.0.12`、`0.0.13`、`0.0.14`、`0.0.15`、`0.0.16`、`0.0.17`、`0.0.18`、`0.0.19`、`0.0.20`、`0.0.21`、`0.0.22`、`0.0.23`、`0.0.24` 均已归档唯一 APK 与 SHA-256 sidecar。0.0.21/0.1.0 与 0.0.22/0.2.0 分别是同一功能版本的测试/正式验证阶段编号。
- `0.1.0`：内部正式验证版已归档，对应测试版 0.0.21。
- `0.2.0`：[内部正式验证 APK](Android-AI-Access-0.2.0-internal.apk)；67,954,424 bytes；SHA-256 `9c70e59489b8c4f32304472ec11917c9412b338e7bec06d8c69612ba7ceac888`。


- `v1.0.0`：[正式签名公开发行 APK](Android-AI-Access-1.0.0-public.apk)；65,088,595 bytes；SHA-256 `86c15110e644df44d9969bda1b7e5e5a38d66b340a408bb86bd81ef007a0502f`；versionName/versionCode `1.0.0/20`；签名 alias `aa-release`，RSA 3072，APK v2 验证通过。对应源码快照：`release/source-code/public-release/1.0.0/`。CI Run 53110611234，Attempt 4。GitHub Release/Tag 待创建。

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
- 0.0.21：67,823,356 bytes；SHA-256 9f9b23cb973223ee412e23ea2fdca359d991c8d269d76b87d21608f89d147745。
- 0.1.0：67,823,352 bytes；SHA-256 bbe7512623e90c0401f5a96ccdbcdff8e7d64e68a17d9ce923e29fc44d0b66c9。
- `0.0.22`：[唯一测试 APK](Android-AI-Access-0.0.22-test.apk)；67,954,428 bytes；SHA-256 `d91a5a3e0855a63b4ef98b1955b75d475b462c93f11d300d1fcfbc07ad19c7b3`。
- 0.0.23：[唯一测试 APK](Android-AI-Access-0.0.23-test.apk)；67,954,424 bytes；SHA-256 deb929f6d8b6d7d24ac1d48a12ba2d7c03ed0fc124a83dd45e0e8ac9e86b63ca。
- 0.0.24：[唯一测试 APK](Android-AI-Access-0.0.24-test.apk)；67,954,428 bytes；SHA-256 9036ffe75143a5b8445092fea21801ac8d74762b65cdfe69bea0ed1bffc107d6。
