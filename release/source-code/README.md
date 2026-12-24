# 源码版本归档

本目录只按**软件版本**保存不可变源码快照。构建编号不作为目录名、归档 ID 或源码版本；必要时只放在版本源码的来源说明中。

## 版本快照

- **0.2.1** — [Android 工程源码](test-version/0.2.1/development/android/)；来源 commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`；100 个文件；源码 Gradle 声明 versionName `0.2.1` / versionCode `3`。APK 二进制内部身份尚未独立核验。
- **0.2.7** — [Android 工程源码](test-version/0.2.7/development/android/)；来源 commit `9e8e40501d20230282923ca13cebfdb81384ee46`；Android tree SHA `9802a136a0b7727f6aa4aa11be3f71cacb2795ba`。
- **0.2.8** — [Android 工程源码](test-version/0.2.8/development/android/)；来源 commit `df23224c6a822a9848be04273beef8354f6faa00`；Android tree SHA `cfee1275f0477e72f855e205c63728dd0fca9c72`。同版本另一次测试的 Android tree 完全相同，因此只保存这一份源码快照。

## 仅引用精确 commit 的版本

以下版本不复制第二份源码，直接引用不可变 Git commit：

- **0.2.2** — `25576dac3fa333d4cabef6b5189ed5825409004e`
- **0.2.3** — `d68e84831906c5933dd006dfeea279b74e01bfcc`
- **0.2.4** — `95fa63a2a6db388863eeb273d6f53fcaf5c08871`
- **0.2.5** — `8601f5745e76a80d1f2cf882750c617c0c14a091`
- **0.2.6** — `046c51816299c6d5bbd8ab7bac60d1242cd6b456`
- **0.2.9** — `b337962f417dd1c115a32fe83de14ff3830dd049`（按用户要求不另存源码快照）
- **0.2.10** — `c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780`；[版本实测与归档记录](../../fixes/0.2.10_TEST_RECORD.md)
- **0.2.11** — `c6ffd154a45eebd29f17bd42622986ebcdcbc0b3`；[版本实测记录](../../fixes/0.2.11_TEST_RECORD.md)
- **0.2.12（候选，未确认）** — `f56ea8252e52cf887c2671c8a2a0dcb4b900f2ec`；[身份核查记录](../../fixes/0.2.12_VERSION_CANDIDATE_RECORD.md)

0.2.11 和 0.2.12 当前只有各自版本分支源码状态，尚未建立 APK 归档；见[软件版本总表](../INDEX.md)。

## 规则

1. 目录只使用软件版本号；不建立 Build 编号目录或独立构建源码档案。
2. 每个软件版本最多保存一份源码快照；相同源码 tree 复用同一快照。
3. 需要追溯来源时，在该版本 README 中记录 commit/tree，不额外建立构建记录文件。
4. 当前开发继续在 `development/android/`；版本快照不可直接修改。

返回[软件版本总表](../INDEX.md)和[机器清单](../manifest.json)。
