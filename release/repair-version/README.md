# 修复版本构建记录

本目录保存修复类构建的来源查询记录；APK 二进制统一归档在仓库根目录 insurance/。

| Build | 应用版本 | APK 状态 | 说明 |
|---|---|---|---|
| #70 | 0.2.2 / code 4 | [已归档并可下载](https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/3bc64d9e033ad5cf18221a12ea9da64cfd29fe9a/insurance/Build-070-app-debug.apk) | 用户实机安装并成功启动，未观察到闪退 |
| #166 | 0.2.4 / code 7 | [已归档并可下载](https://raw.githubusercontent.com/ywyh9742/Android-AI-Access/93476c1072e0e78dd3f8d625ab639433627352a2/insurance/Build-166-app-debug.apk) | 修复 Build #164 测试中 FaarAppearanceStyleTest.kt 调用不可用 getStroke 的问题 |

## 来源与源码

- Build #70：[Artifact 查询记录](Build-070-app-debug.apk.link.json)、[APK manifest](../../insurance/Build-070-manifest.json)、[源码快照](../source-code/repair-version/build-070/)。
- Build #166：[APK manifest](../../insurance/Build-166-manifest.json)。当前未登记 Build #166 独立源码快照。

Buildkite 构建编号与 Android 应用版本号分别记录。CI 通过、APK 归档和实机验证是三个独立状态，不相互替代。
