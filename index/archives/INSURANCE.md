# APK 保险归档

> APK 实际文件统一保存在仓库内唯一备份区 insurance/，用于离线取回、还原和 SHA-256 校验；不代表公开发行。

## 命名与规则

- 内部测试 APK：`Android-AI-Access-<版本>-test.apk`。
- 每个 APK 配套同版本 `.sha256` sidecar。
- 同一软件版本只保留一个唯一 APK，不按 CI Build 重复存包。
- 内部测试版使用 `0.0.x`；`0.1.0` 与 `0.2.0` 是已归档的内部正式验证版本，分别对应测试版 `0.0.21` 与 `0.0.22`。
- 外部发行包仅在真实对外发行时使用 `vX.Y.Z`，并与内部来源版本建立映射。

## 当前已归档 APK

- 历史测试版：`0.2.1–0.2.10`（其中 0.2.1 仍为候选包，APK 内部版本身份待独立核验）。
- 新测试序列：`0.0.11`–`0.0.23`；各版本唯一 APK 与 SHA-256 sidecar 均已按实际文件树归档。
- 内部正式验证版 `0.1.0`、`0.2.0` 的 APK、SHA-256 sidecar 与对应源码快照均已归档，版本关系以 [版本总表](../../release/INDEX.md) 为准。
- 公开发行版 `v1.0.0` 的正式签名 APK、SHA-256 sidecar 与源码快照已归档；GitHub Release/Tag 尚未创建。
- 本页下方保留的 0.0.14–0.0.19 记录为历史版本细节；完整当前清单以 [insurance/README.md](../../insurance/README.md) 和 [版本总表](../../release/INDEX.md) 为准。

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
- Redmi K80 / Android 16 实测反馈：板块错误、特定情况下 UI 消失、屏幕识别不可用；实机验收未通过。

## 0.0.17 测试版

- APK：`insurance/Android-AI-Access-0.0.17-test.apk`；67,757,816 bytes。
- SHA-256：`a599b49c8de6e0347bbe1a82c4360545411ce8140fa830fb6dd3f397c634b0f5`。
- 来源：GitHub Actions Run 52489435086；171 项 JVM 测试、Lint 与 Debug APK 构建通过；Instrumentation APK 仅编译，未执行。
- 精确源码快照：`release/source-code/test-version/0.0.17/`；来源 commit `dfc70ad80c52f15564dddaa294bc1c1c7376af01`；Android tree SHA `abcaa24bdfa7f4d2de71045f0d99c8e7e0d31dc2`（119 个文件）。
- Redmi K80 / Android 16 实测未通过；详见 [测试记录](../../fixes/0.0.17_TEST_RECORD.md)。

## 0.0.18 测试版

- APK：`insurance/Android-AI-Access-0.0.18-test.apk`；67,790,588 bytes。
- SHA-256：`3e23beeb5e36cea329281180c846636786819b1a8e2956017cb33413fa9544c9`。
- 来源：GitHub Actions Run 52502313052；桥接 9 项、JVM 176 项、Lint 与 Debug APK 构建通过。
- 精确源码快照：`release/source-code/test-version/0.0.18/`；来源 commit `0f1d68a2c25fa2626a7a65adf700586b13a5bf83`；Android tree SHA `ceed3d01739eeebe6cd4dbec84ebb37fa61bdf3c`（120 个文件）。
- Pixel 模拟器矩阵失败；Redmi K80 / Android 16 实测反馈界面内容仍有错误、屏幕识别仍不可用；详见 [测试记录](../../fixes/0.0.18_TEST_RECORD.md)。

## 0.0.19 测试版

- 唯一 APK：`insurance/Android-AI-Access-0.0.19-test.apk`；67,790,588 bytes。
- SHA-256 sidecar：`insurance/Android-AI-Access-0.0.19-test.sha256`；SHA-256 `0b303b9bf2539c9822d9e6e80098b82be8dfb831dbf74c91765e2c0f33a273dd`。
- APK 身份：package `dev.feiyu.faar`；versionName `0.0.19`；versionCode `14`。
- 来源：GitHub Actions Run 52528902665；桥接 9 项、JVM 177 项、Lint 与 Debug APK 构建通过；Instrumentation APK 已编译、未执行。
- 精确源码快照：`release/source-code/test-version/0.0.19/`；来源 commit `b17e7f18f8ac2fac596744a32a49e09bcaed8515`；Android tree SHA `1e8f0871ed62b8b25444a91b407aa692e5232aca`（120 个文件）。
- 模拟器诊断因 `uiautomator dump` 超时失败；Redmi K80 / Android 16 实机待测。
- 归档任务：[GitHub Actions Run 52629603046](https://github.com/ywyh9742/Android-AI-Access/actions/runs/52629603046)；归档仅用于备份、还原与追溯，不代表公开发行。
