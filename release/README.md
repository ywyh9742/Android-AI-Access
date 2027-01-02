# 软件版本归档

唯一权威版本台账见 [release/INDEX.md](INDEX.md)，机器可读清单见 [manifest.json](manifest.json)，源码快照导航见 [source-code/README.md](source-code/README.md)。

## 强制规则

- 版本编号唯一规范：[VERSIONING.md](VERSIONING.md)。

- 版本只指应用软件版本，以 APK 内 `versionName/versionCode` 核实；源码侧值必须明确标为源码证据，不能冒充 APK 二进制核验。
- 内部测试版使用 `0.0.x`，内部正式验证版使用 `0.x.0`；`0.1.0` 对应测试版 `0.0.21`，`0.2.0` 对应测试版 `0.0.22`。公开阶段使用 `vX.Y.Z`。`v1.0.0` 已完成真实 Release 构建、正式签名和 APK 身份验证，APK、SHA-256 sidecar 与精确源码快照均已归档在本仓库；GitHub Release/Tag 尚待创建，当前不代表已在 GitHub Releases 页面公开发布。历史 APK `0.2.1–0.2.10` 保留原样。
- 每个软件版本的唯一 APK 二进制、SHA-256 校验文件、完整源码快照和测试记录必须实际存放在本仓库 Git 文件树中；仅有 Release、Buildkite Artifact、外部仓库或 commit 链接不算归档完成。
- CI 构建、Job、Artifact 和流水线运行都不是软件版本。不得为它们单独建目录、文件、索引表或归档记录；必要的来源编号仅放在对应软件版本条目中。
- 用户实际使用后反馈的内容，就是该软件版本的实测结果；用户给出的判断按原意记录，不另设推断出来的验收结论。
- CI、模拟器、实机结果与用户实测反馈分别记录，不能相互替代；不按构建次数拆分。
- APK 归档仅用于备份和还原，不创建新的 GitHub Release/Tag。历史外部下载地址仅作为来源证据，不能作为用户取回文件的必经入口。
