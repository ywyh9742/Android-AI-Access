# Source Code Archives

这里保存与**实际有 APK 的应用版本**对应的 Android 工程源码快照。主索引按应用版本展示，不按每次 CI Build 重复列行；构建编号与 APK 文件的细节仍由 APK 目录和 manifest 保留。

## 按应用版本查找

- **初代正式版（应用版本号未确认）**：APK 历史文件已留存，但原始 source commit 尚未恢复；不使用邻近版本源码冒充。
- **0.2.2**：`repair-version/build-070/development/android/`
- **0.2.3**：`test-version/build-138/development/android/`
- **0.2.4**：`test-version/build-166/development/android/`
- **0.2.5**：`test-version/build-187/development/android/`；后续同版本构建的 Android tree 已核验完全相同，复用同一份源码内容。
- **0.2.6**：`test-version/build-428/development/android/`

## 归档规则

1. 每个应用版本只保留一条主索引记录，精确记录来源 commit 和源码目录。
2. 同一应用版本的不同 APK 构建仍在 APK 总目录分别记录文件、构建编号和 SHA-256；不重复制造源码版本条目。
3. 只有在确认 Android tree 内容相同时才允许复用源码快照；仅仅版本号相同不代表源码相同。
4. 未取得准确 source commit 的版本标记为 pending，不猜测、不用当前源码代替。
5. 历史快照不可随日常开发变化。

详见 [应用版本源码溯源索引](INDEX.md)、[Release 总索引](../INDEX.md) 和[机器可读 manifest](../manifest.json)。
