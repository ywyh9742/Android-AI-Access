# Android 源码快照总索引

> 本目录保存 Build 对应的精确源码快照。源码快照不是 APK；每条记录均以 Build manifest 的 source commit 为准。

| Build | 应用版本 | Source commit | 快照目录 | Android 文件数 | 状态 |
|---:|---|---|---|---:|---|
| #14 | 维修版（历史） | `91086cbaa0dbc66c9d3554119e405058fc47f35e` | [repair-version/build-014](repair-version/build-014/) | 100（原记录） | 已归档 |
| #21 | 初代正式版 | 未恢复 | [initial-version/build-021](initial-version/build-021/) | — | **待补：旧 Buildkite source commit 缺失** |
| #70 | 0.2.2 / code 4 | `4a4cfb64fa94c14370eaf2f86310b421a2534f58` | [repair-version/build-070](repair-version/build-070/) | 100（原记录） | 已归档 |
| #138 | 0.2.3 / code 6 | `d68e84831906c5933dd006dfeea279b74e01bfcc` | [test-version/build-138](test-version/build-138/) | 103 | 已归档 |
| #166 | 0.2.4 / code 7 | `95fa63a2a6db388863eeb273d6f53fcaf5c08871` | [test-version/build-166](test-version/build-166/) | 103 | 已归档 |
| #187 | 0.2.5 / code 8 | `92660c3390a3655ea8e76cc92121ae3cf15daa91` | [test-version/build-187](test-version/build-187/) | 103 | 已归档 |
| #237 | 0.2.5 / code 8 | `cd9bb6478f62af520c81cfb2e750d09a5a8f4478` | [test-version/build-237](test-version/build-237/) | 103 | 已归档；与 #187 的 Android tree 完全相同 |
| #363 | 维护构建 / 0.2.5 | `8fd94c6ab5c48efb7972b439c9a4813202aefa99` | [test-version/build-363](test-version/build-363/) | 103 | 已归档；复用相同源码 tree |
| #404 | 维护构建 / 0.2.5 | `8601f5745e76a80d1f2cf882750c617c0c14a091` | [test-version/build-404](test-version/build-404/) | 103 | 已归档；复用相同源码 tree |
| #428 | 0.2.6 / code 9 | `e51cf31692919ff8db22f99b51b777e3f238c966` | [test-version/build-428](test-version/build-428/) | 103 | 已归档 |

## 树对象复用说明

Build #187、#237、#363、#404 的 `development/android` tree SHA 均为 `4e784ce0208e6756a64deb36a4b7e3b163d042e9`，内容完全相同。为避免仓库膨胀，四个 Build 目录引用同一份不可变 Git tree，不重复复制文件。

## 尚未补齐

- **Build #21**：旧 pipeline 为 `https-github-dot-com-ywyh9742-feiyu-android-agent-runtime-dot-git`。已确认 APK Artifact 身份，但当前可见材料没有 source commit；需要恢复旧 Buildkite #21 的构建元数据或原始仓库提交。
- **Build #12 / #18**：目前没有可核验的 APK 与 source commit；只保留历史线索，不创建伪造快照。
- **Build #21 之外的 APK 构建**：当前可归档 APK 对应的 #70、#138、#166、#187、#237、#428 均有精确提交快照；#363/#404 的源码树已验证与 #187/#237 相同。

## 追溯入口

- [APK 总目录](../../insurance/APK-CATALOG.md)
- [Release 总索引](../INDEX.md)
- [机器可读 Release manifest](../manifest.json)
