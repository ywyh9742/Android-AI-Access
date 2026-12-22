# 应用版本源码溯源索引

> 这里只按**应用版本**整理有 APK 的版本源码，不把每次 CI Build 都拆成一条版本记录。APK 构建编号、下载地址和 SHA-256 仍以 [APK 总目录](../../insurance/APK-CATALOG.md)及各自 manifest 为准。

| 应用版本 | Version code | APK 状态 | 对应源码 | 溯源结论 |
|---|---:|---|---|---|
| 初代正式版（应用版本号未确认） | 未确认 | 历史 APK 已留存，版本元数据不完整 | 暂无可核验源码快照 | Build #21 的 APK 身份已留档，但原始 source commit 尚未恢复；不拿相邻版本源码代替 |
| 0.2.2 | 4 | 已归档 | [Android 源码](repair-version/build-070/development/android/) | 精确来源提交 `4a4cfb64fa94c14370eaf2f86310b421a2534f58`，100 个文件 |
| 0.2.3 | 6 | 已归档 | [Android 源码](test-version/build-138/development/android/) | 精确来源提交 `d68e84831906c5933dd006dfeea279b74e01bfcc`，103 个文件 |
| 0.2.4 | 7 | 已归档 | [Android 源码](test-version/build-166/development/android/) | 精确来源提交 `95fa63a2a6db388863eeb273d6f53fcaf5c08871`，103 个文件 |
| 0.2.5 | 8 | 已归档 | [Android 源码](test-version/build-187/development/android/) | 基准来源提交 `92660c3390a3655ea8e76cc92121ae3cf15daa91`，103 个文件；后续同版本构建对应的 Android tree 经核验完全相同，复用同一份源码内容 |
| 0.2.6 | 9 | 已归档 | [Android 源码](test-version/build-428/development/android/) | 精确来源提交 `e51cf31692919ff8db22f99b51b777e3f238c966`，103 个文件 |

## 源码复用与版本边界

- 0.2.5 后续构建的来源提交虽不同，但 Android 工程 tree SHA 均为 `4e784ce0208e6756a64deb36a4b7e3b163d042e9`，内容完全相同，因此只按一个应用版本展示，不重复列出 CI 编号。
- 0.2.1 的 APK 留存不代表源码已恢复；在取得准确提交前，继续标记为待补。
- 0.2.2 之前的维修快照（Build #14）没有确认对应 APK，因此不作为一个有 APK 的应用版本列入上表。

## 追溯入口

- [APK 总目录](../../insurance/APK-CATALOG.md)
- [Release 总索引](../INDEX.md)
- [机器可读 Release manifest](../manifest.json)
