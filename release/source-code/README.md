# Source Code Archives

这里保存与具体 Build 对应的、不可变 Android 工程源码快照。每份快照都从 manifest 记录的精确 source commit 中引用 Git tree，不从当前开发分支复制，也不重新拼装代码。

## 目录

- `INDEX.md`：逐 Build 源码快照总索引、提交 SHA、文件数和缺失项。
- `initial-version/build-021/`：Build #21 初代正式版。**待补**：旧 Buildkite pipeline 的 source commit 尚未恢复，目录保留为空，不用邻近版本冒充。
- `repair-version/build-014/`：Build #14 维修版源码，已归档。
- `repair-version/build-070/`：Build #70 维修/测试版源码，已归档。
- `test-version/build-138/`：0.2.3 / Build #138。
- `test-version/build-166/`：0.2.4 / Build #166。
- `test-version/build-187/`：0.2.5 / Build #187。
- `test-version/build-237/`：0.2.5 / Build #237。
- `test-version/build-363/`、`build-404/`：维护阶段构建；源码树与 #187/#237 完全相同，目录复用相同 Git tree，不重复存储 blob。
- `test-version/build-428/`：0.2.6 / Build #428。

## 归档规则

1. 每份快照记录精确 source commit、Build 编号、应用版本和文件数。
2. 相同 Android tree SHA 的快照允许共享 Git 对象，但保留各自 Build 目录和追溯记录。
3. 未取得准确 source commit 的版本标记为 pending，不猜测、不用当前源码代替。
4. 日常开发只在 `development/android/` 进行；历史快照不随开发变化。

详见 [源码快照总索引](INDEX.md)、[Release 总索引](../INDEX.md) 和[机器可读 manifest](../manifest.json)。
