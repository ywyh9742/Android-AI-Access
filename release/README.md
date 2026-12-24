# 软件版本归档

唯一权威版本台账见 [release/INDEX.md](INDEX.md)，机器可读清单见 [manifest.json](manifest.json)，源码快照导航见 [source-code/README.md](source-code/README.md)。

## 强制规则

- 版本只指应用软件版本，以 APK 内 `versionName/versionCode` 核实；源码侧值必须明确标为源码证据，不能冒充 APK 二进制核验。
- 测试版本使用 `0.0.x`，正式版本使用 `0.x.0`，实际发行版本使用 `x.0.0`。历史 APK 的 `0.2.x` 保留原样。
- 每个软件版本只保留一个 APK 下载入口和一份对应源码（源码快照或精确 commit）。
- CI 构建、Job、Artifact 和流水线运行都不是软件版本。不得为它们单独建目录、文件、索引表或归档记录；必要的来源编号仅放在对应软件版本条目中。
- CI、模拟器、实机结果属于软件版本测试状态，合并记录到对应版本，不按构建次数拆分。
- APK 归档仅用于备份和还原，不创建新的 GitHub Release/Tag。既有下载地址继续保留。
