# 源码版本归档

本目录只保存按软件版本组织的不可变源码快照。当前开发源码位于 `experiments/android/`；历史快照只用于还原和追溯，禁止直接修改。版本规则见 [VERSIONING.md](../VERSIONING.md)，完整版本状态见 [版本总表](../INDEX.md)。

## 已归档快照

| 软件版本 | 来源 commit | Android tree SHA | 文件数 |
|---|---|---|---:|
| 0.2.1 | `91086cbaa0dbc66c9d3554119e405058fc47f35e` | `3e33960a51281ebb451060f9f75c7d23d3e6d8e8` | 100 |
| 0.2.2 | `25576dac3fa333d4cabef6b5189ed5825409004e` | `a27117aa9af00ccc44f35b40311b0e5c30e415df` | 102 |
| 0.2.3 | `d68e84831906c5933dd006dfeea279b74e01bfcc` | `24066ffe4692faca5323434811ca5fb4318e41c0` | 103 |
| 0.2.4 | `95fa63a2a6db388863eeb273d6f53fcaf5c08871` | `8d18bff1d4ad3e309a7c1237a04018869fe3d396` | 103 |
| 0.2.5 | `8601f5745e76a80d1f2cf882750c617c0c14a091` | `4e784ce0208e6756a64deb36a4b7e3b163d042e9` | 103 |
| 0.2.6 | `046c51816299c6d5bbd8ab7bac60d1242cd6b456` | `021e8196a706eb13fc3bdf02a6938713728c0740` | 103 |
| 0.2.7 | `9e8e40501d20230282923ca13cebfdb81384ee46` | `9802a136a0b7727f6aa4aa11be3f71cacb2795ba` | 104 |
| 0.2.8 | `df23224c6a822a9848be04273beef8354f6faa00` | `cfee1275f0477e72f855e205c63728dd0fca9c72` | 104 |
| 0.2.9 | `b337962f417dd1c115a32fe83de14ff3830dd049` | `09b06289811610c50141d47c6fdcfa8cd41bb383` | 102 |
| 0.2.10 | `c2b75837b7cd0fbbf81a0cf7c55bb44b286a0780` | `42221dd70378469ac17036b5a8343fdb0a2ae6be` | 102 |
| 0.0.11 | `a5cf3ad09987a23d4690e7f206293e42f926c0b5` | `2c77c04ef60e4d23c0b000fb11c43b75a2feeef7` | 108 files / 133 paths |
| 0.0.12 | `c7537ca5883a3f87295b18f195443a66f42298df` | `d5af494cf0243d365d987b56f6df0805a46685f7` | 108 |
| 0.0.13 | `70fecf0b37822a2ef44085b6c5a272636eddec42` | `212d819daea81553dc91fa190ab116542966378d` | 108 |
| 0.0.14 | `713c03c3b73c9e1246485ed491c579e550f5d3e6` | `fa2830e5fe45676cb7017e0b2456a58552fd7203` | 108 |
| 0.0.15 | `a5864935872040858daebfa33e6f0971ad89df8f` | `4b63dfae98e0570665867522a3a360d1d1674cee` | 109 |

每个版本的完整工程位于对应的 `test-version/<版本>/development/android/`；版本级来源说明位于同目录的 `README.md`。

## 尚无源码快照

- **0.1.0、0.2.0：** 历史测试编号槽；没有可核验的源码快照，不得创建虚假占位源码。

## 维护规则

1. 目录只使用软件版本号，不按 Build/Job/Artifact 建立副本。
2. 同一软件版本只保存一份精确源码树；相同 tree 复用。
3. 来源 commit、Android tree SHA、文件数写在对应版本 README 和 manifest。
4. 归档快照不可修改；修复必须进入新的内部测试版本。
5. APK 与源码状态以 [版本总表](../INDEX.md) 和 [manifest](../manifest.json) 为准。

