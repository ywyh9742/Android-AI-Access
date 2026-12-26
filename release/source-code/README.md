# 源码版本归档

本目录只按**内部软件版本**保存不可变源码快照；外部发行版本通过发行清单映射到对应内部源码版本，不另造或覆盖源码快照目录。版本编号规则见[VERSIONING.md](../VERSIONING.md)。构建编号不作为目录名、归档 ID 或源码版本；必要时只放在版本源码的来源说明中。

## 版本快照

- **0.2.1** — [Android 工程源码](test-version/0.2.1/development/android/)；来源 commit `91086cbaa0dbc66c9d3554119e405058fc47f35e`；100 个文件；源码 Gradle 声明 versionName `0.2.1` / versionCode `3`。APK 二进制内部身份尚未独立核验。
- **0.2.7** — [Android 工程源码](test-version/0.2.7/development/android/)；来源 commit `9e8e40501d20230282923ca13cebfdb81384ee46`；Android tree SHA `9802a136a0b7727f6aa4aa11be3f71cacb2795ba`。
- **0.2.8** — [Android 工程源码](test-version/0.2.8/development/android/)；来源 commit `df23224c6a822a9848be04273beef8354f6faa00`；Android tree SHA `cfee1275f0477e72f855e205c63728dd0fca9c72`。同版本另一次测试的 Android tree 完全相同，因此只保存这一份源码快照。

## 完整源码快照（全部已存入本仓库）

以下版本均已按来源 commit 将完整 `development/android/` Git tree 镜像为不可变源码快照：

- **0.2.2** — [仓库内快照](test-version/0.2.2/README.md)；来源 commit `25576dac3fa333d4cabef6b5189ed5825409004e`
- **0.2.3** — [仓库内快照](test-version/0.2.3/README.md)；来源 commit `d68e84831906c5933dd006dfeea279b74e01bfcc`
- **0.2.4** — [仓库内快照](test-version/0.2.4/README.md)；来源 commit `95fa63a2a6db388863eeb273d6f53fcaf5c08871`
- **0.2.5** — [仓库内快照](test-version/0.2.5/README.md)；来源 commit `8601f5745e76a80d1f2cf882750c617c0c14a091`
- **0.2.6** — [仓库内快照](test-version/0.2.6/README.md)；来源 commit `046c51816299c6d5bbd8ab7bac60d1242cd6b456`
- **0.2.9** — [仓库内快照](test-version/0.2.9/README.md)；来源 commit `b337962f417dd1c115a32fe83de14ff3830dd049`
- **0.2.10** — [仓库内快照](test-version/0.2.10/README.md)；来源 commit `c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780`；[版本实测与归档记录](../../fixes/0.2.10_TEST_RECORD.md)

0.2.11 和 0.2.12 已按此前决定从有效版本归档中移除。

## 规则

1. 目录只使用软件版本号；不建立 Build 编号目录或独立构建源码档案。
2. 每个软件版本最多保存一份源码快照；相同源码 tree 复用同一快照。
3. 需要追溯来源时，在该版本 README 中记录 commit/tree，不额外建立构建记录文件。
4. 当前开发继续在 `development/android/`；版本快照不可直接修改。

返回[软件版本总表](../INDEX.md)和[机器清单](../manifest.json)。


## 0.0.11（内部测试｜UI 恢复）

- [完整源码快照说明](test-version/0.0.11/README.md)
- 来源分支：`test/0.0.11-screen-ui-recovery`
- 来源 commit：`a5cf3ad09987a23d4690e7f206293e42f926c0b5`
- Android tree SHA：`2c77c04ef60e4d23c0b000fb11c43b75a2feeef7`（133 项路径）
- 快照直接复用该 commit 的完整 `development/android/` Git tree，保留文件内容及目录结构。

- **0.0.12** — [仓库内完整源码快照](test-version/0.0.12/README.md)；来源 commit `c7537ca5883a3f87295b18f195443a66f42298df`；Android tree SHA `d5af494cf0243d365d987b56f6df0805a46685f7`；108 个文件。Buildkite #1497 全流程 Passed；唯一 APK 已由 #1595 恢复并归档，SHA-256 与来源 SHA256SUMS 一致。

- **0.0.13** — [完整源码快照](test-version/0.0.13/README.md)；来源 commit `70fecf0b37822a2ef44085b6c5a272636eddec42`；Android tree SHA `212d819daea81553dc91fa190ab116542966378d`；108 个文件。
