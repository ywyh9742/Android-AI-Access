# APK 保险归档

> APK 实际文件统一保存在仓库内唯一备份区 insurance/，用于离线取回、还原和 SHA-256 校验；不代表公开发行。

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

校验失败时不要安装或覆盖备份。每个版本的实际状态、SHA-256 和来源以 [版本总表](../../release/INDEX.md) 及 [manifest](../../release/manifest.json) 为准。

## 0.0.14 测试版

- APK：`Android-AI-Access-0.0.14-test.apk`
- 大小：67,724,924 bytes
- SHA-256：`4d322b4dcf496cee7c50eef004aefb6484cdcef3f399ad444f778095c1efa417`
- 来源：Bitrise Build #6
- 包名：`dev.feiyu.faar`
- versionCode：9
- 源码快照：[0.0.14 精确源码快照](../../release/source-code/test-version/0.0.14/README.md)；来源 commit `713c03c3b73c9e1246485ed491c579e550f5d3e6`。
- 用途：备份与还原，不代表公开发行。


## 0.0.15 测试版

- 唯一 APK：Android-AI-Access-0.0.15-test.apk
- SHA-256 sidecar：Android-AI-Access-0.0.15-test.sha256
- 大小：67675860 bytes
- SHA-256：2dd15c773a90e37c04db5b3f231463e0085bedd14d23b539b045c383b976155e
- 来源：GitHub Actions Run 52384012340，提交 6433459bdd3172280f9c50a347b002a8aa635636。
- 精确源码快照：[0.0.15](../../release/source-code/test-version/0.0.15/README.md)，Android tree SHA 4c7b1c68b1e694598cd55fe81f6ba045e2a79c9d（118 个文件）。
- 自动化：166 项 JVM 单测通过；Lint 0 errors, 150 warnings。
- Android 16 模拟器：与本轮 APK 同一来源；安装、16 项 UI、MediaProjection/JPEG 预览、中文 OCR（17 个文字块）通过。
- Redmi K80 / Android 16 实机已测试：部分面板内容缺失，Android 无障碍无法正常使用；实机验收未通过。
- 真实 AI 工具端到端、长时间采集与 MediaCodec 故障注入仍待验证。归档仅用于备份、还原和追溯，不代表公开发行。


## 0.0.16 测试版

- 唯一 APK：`insurance/Android-AI-Access-0.0.16-test.apk`，67,692,244 bytes。
- SHA-256：`710184b441c6df7482056de8d9d0f0e004ae9f03627825a2c0a032e06a738cd7`。
- 来源：GitHub Actions Run 52450310315；168 项 JVM 单测通过，Lint 和 Debug APK 构建通过。
- 精确源码快照：`release/source-code/test-version/0.0.16/`，tree SHA `d9e7df8d26db0ffdfe37c97f67cef833150c2a2a`，118 个源码文件；已清理生成产物。
- 模拟器与 Redmi K80 实机验收待执行。
