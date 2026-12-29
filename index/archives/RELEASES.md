# 软件版本归档

唯一权威版本台账见 [release/INDEX.md](../../release/INDEX.md)，机器可读清单见 [manifest.json](../../release/manifest.json)，源码快照导航见 [source-code/README.md](../../release/source-code/README.md)。

## 强制规则

- 版本编号唯一规范：[VERSIONING.md](../standards/VERSIONING.md)。

- 版本只指应用软件版本，以 APK 内 `versionName/versionCode` 核实；源码侧值必须明确标为源码证据，不能冒充 APK 二进制核验。
- 所有内部版本统一按测试版管理，新测试序列使用 `0.0.x`；原 `0.1.0`、`0.2.0` 正式验证编号槽已撤销正式属性并保留为历史测试占位；只有真正对外发行才使用独立的 `vX.Y.Z`（如 `v1.0.0`）。内外编号映射规则见 [VERSIONING.md](../standards/VERSIONING.md)。历史 APK 的 `0.2.1–0.2.10` 保留原样。
- 每个软件版本的唯一 APK 二进制、SHA-256 校验文件、完整源码快照和测试记录必须实际存放在本仓库 Git 文件树中；仅有 Release、Buildkite Artifact、外部仓库或 commit 链接不算归档完成。
- CI 构建、Job、Artifact 和流水线运行都不是软件版本。不得为它们单独建目录、文件、索引表或归档记录；必要的来源编号仅放在对应软件版本条目中。
- 用户实际使用后反馈的内容，就是该软件版本的实测结果；用户给出的判断按原意记录，不另设推断出来的验收结论。
- CI、模拟器、实机结果与用户实测反馈分别记录，不能相互替代；不按构建次数拆分。
- APK 归档仅用于备份和还原，不创建新的 GitHub Release/Tag。历史外部下载地址仅作为来源证据，不能作为用户取回文件的必经入口。


## 0.0.19 当前归档状态

0.0.19 唯一 APK、SHA-256 sidecar、精确源码快照及测试记录均已进入本仓库文件树。APK 为 67,790,588 bytes，SHA-256 为 `0b303b9bf2539c9822d9e6e80098b82be8dfb831dbf74c91765e2c0f33a273dd`；来源 commit `b17e7f18f8ac2fac596744a32a49e09bcaed8515`，Android tree SHA `1e8f0871ed62b8b25444a91b407aa692e5232aca`（120 个文件）。Run 52528902665 的桥接 9 项、JVM 177 项、Lint 与 Debug APK 构建通过；模拟器诊断因 `uiautomator dump` 超时失败，Redmi K80 / Android 16 实机待测。归档任务 Run 52629603046 已完成。详见 [版本总表](../../release/INDEX.md) 与 [0.0.19 测试记录](../../fixes/0.0.19_TEST_RECORD.md)。
