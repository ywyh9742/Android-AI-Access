# 源码版本归档

本目录保存按软件版本组织的不可变源码快照，分别区分 `test-version/`、`formal-validation/` 与 `public-release/`。内部正式验证版 `0.1.0` 对应测试版 `0.0.21`，`0.2.0` 对应测试版 `0.0.22`；公开发行版 `v1.0.0` 基于同一功能基线，单独记录发行版本元数据和正式签名配置。v1.0.0 的 APK 已重新构建为 versionName/versionCode 1.0.0/20，正式签名验证通过；不是复制内部 APK。其完整 138 文件源码快照位于 `public-release/1.0.0/`。Android 活动开发工作区固定在现有分支 `integration/repository-cleanup-2026-12-26` 的 `development/android/`；禁止在 `main` 上进行应用源码开发。需要继续开发时，应在该开发工作区进行，不得直接修改本目录中的版本快照。快照只用于版本还原和追溯。版本规则见 [版本编号规范](../../index/standards/VERSIONING.md)，完整版本状态见 [版本总表](../INDEX.md)。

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
| 0.0.15 | 6433459bdd3172280f9c50a347b002a8aa635636 | 4c7b1c68b1e694598cd55fe81f6ba045e2a79c9d | 118 |
| 0.0.16 | `3e0e164a12a53de57109f6d93f0ccad3c62a5bb8` | `d9e7df8d26db0ffdfe37c97f67cef833150c2a2a` | 118 |
| 0.0.17 | dfc70ad80c52f15564dddaa294bc1c1c7376af01 | abcaa24bdfa7f4d2de71045f0d99c8e7e0d31dc2 | 119 |

测试版完整工程位于 `test-version/<版本>/development/android/`；内部正式验证版完整工程位于 `formal-validation/<版本>/development/android/`；版本级来源说明位于同目录的 `README.md`。0.0.16、0.0.17 唯一 APK、SHA-256 sidecar 与精确源码快照均已归档；快照已清理 Gradle/build 生成产物。


| v1.0.0 | `99f8b0430805072ccec95a7e36eeb1c9e84a4d2a`（功能基线） | `4547811602d56e05fb2e93792143a78bfeaf2fb4`（公开发行快照） | 138 |

## 维护规则

1. 目录只使用软件版本号，不按 Build/Job/Artifact 建立副本。
2. 同一软件版本只保存一份精确源码树；相同 tree 复用。
3. 来源 commit、Android tree SHA、文件数写在对应版本 README 和 manifest。
4. 归档快照不可修改；修复必须进入新的内部测试版本。
5. APK 与源码状态以 [版本总表](../INDEX.md) 和 [manifest](../manifest.json) 为准。


| 0.0.18 | 0f1d68a2c25fa2626a7a65adf700586b13a5bf83 | ceed3d01739eeebe6cd4dbec84ebb37fa61bdf3c | 120 |

| 0.0.19 | b17e7f18f8ac2fac596744a32a49e09bcaed8515 | 1e8f0871ed62b8b25444a91b407aa692e5232aca | 120 |
| 0.0.20 | 936e60d7f86ae32c25cd929f66f42b85b22b0774 | 3b1557cd3f0c4e98a908ecc8f2ecdf6cbcd051c6 | 120 |
| 0.0.21 | 27f651dfdb2482adf4b57b5b55fe668b8d2542e2 | c9526c987af9ad88b9904343e54a85e098b5f1c4 | 122 |
| 0.0.22 | 99f8b0430805072ccec95a7e36eeb1c9e84a4d2a | 5bd66031c2721bcd7816a9b11c18447a99c7e855 | 138 |
| 0.0.23 | 9a37185f56dd78aedf28b1d21af002c79a528c98 | f8764f4b61197fd9dcdb04d4eb305d9176bd76f0 | 1808 |
| 0.0.24 | 9cbc3d727462abd9436d6b4027f61109d75b84b9 | d5ffac7abf9ba4225fc128dc0e7b0ec5d492d87f | 139 |
| 0.1.0 | 1c77262ee093a1fc3685ba0ce18d6b42277bb5d9 | 1337970f593503bbe1ebc8811b1bc93b728c8ad2 | 122 |
| 0.2.0 | 99f8b0430805072ccec95a7e36eb1c9e84a4d2a（仅版本元数据晋升） | 57335f4fbcebfb02083c19a55c6a4a6ff92c4080 | 138 |


## 未来公开发行源码关系

公开发行快照必须与实际 Release APK 对应；记录来源功能基线 commit、发行快照 tree SHA、APK 身份、签名证书指纹和 SHA-256。发行快照不可原位修改；后续版本建立新目录。


0.0.24 源码快照排除已跟踪的 Gradle 缓存与 build 输出，仅保留源码/工程文件；完整来源 commit、原始 Android tree SHA、排除规则与文件数记录在版本 README/manifest。
