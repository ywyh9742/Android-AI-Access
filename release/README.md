# 软件版本归档

本目录统一管理软件版本身份、来源追溯、不可变源码快照与归档状态。

- **唯一权威版本台账：** [release/INDEX.md](INDEX.md)
- **机器可读清单：** [manifest.json](manifest.json)
- **源码快照导航：** [source-code/README.md](source-code/README.md)
- **版本编号规则：** [VERSIONING.md](VERSIONING.md)
- **来源与归档规则：** [TRACEABILITY.md](TRACEABILITY.md)

## 强制规则

- 版本只指应用软件版本，以 APK 内 `versionName/versionCode` 核实；源码侧值必须明确标为源码证据，不能冒充 APK 二进制核验。
- 内部测试版本使用 `0.0.x`，内部正式验证版本使用 `0.x.0`；只有真正对外发行才使用独立的 `vX.Y.Z`。内外编号映射规则见 [VERSIONING.md](VERSIONING.md)。历史 APK `0.2.1–0.2.10` 保留原样。
- 每个软件版本只保留一个唯一 APK、对应 SHA-256、完整源码快照和测试记录；它们必须实际存放在本仓库 Git 文件树中。
- CI 构建、Job、Artifact 和流水线运行都不是软件版本；必要的来源编号只放在对应版本条目中。
- 用户实际使用后的反馈就是该版本实测结果；用户给出的判断按原意记录。不得把记录摘要暂未关联误写成用户未实测。
- CI、模拟器、实机和用户实测分别记录，不能相互替代。
- APK 归档仅用于备份和还原，不创建新的 GitHub Release/Tag；外部链接只作为来源证据。

## 当前归档范围

- 内部测试版本：`0.0.11`、`0.0.12`、`0.0.13`。
- 历史测试版本：`0.2.1–0.2.10`。
- 具体文件、SHA-256、源码来源、测试状态和未核验项，以 [版本总表](INDEX.md) 与 [机器清单](manifest.json) 为准。
- `0.0.12` APK 已由 Buildkite [#1595](https://buildkite.com/ywyh9742/android-ai-access/builds/1595) 恢复入库；SHA-256 与来源 #1497 的 SHA256SUMS 一致。APK 内 versionName/versionCode 尚未由 #1595 独立读取。
- 归档状态不代表实机验证通过；请分别查看版本实测记录。

## 校验

在仓库根目录运行：

```sh
sha256sum -c insurance/Android-AI-Access-<版本>-test.sha256
```

校验失败时不要安装或覆盖原有备份。
