- **2026-12-21｜实现服务商多模型逐个添加与版本号整理** — 新增 `AiModelSelectionStore`，兼容迁移旧单模型配置；服务商目录可读取完整分页模型列表，用户每次只添加一个模型；聊天模型选择器按服务商+模型组合列出；新增逐个添加、迁移、去重与编码测试。下一测试 APK 版本 `0.2.3` / `versionCode=6`；Buildkite #96（旧 code5 候选）失败，待对当前代码触发新构建。代码提交：`aa6195d`、`f767f46`、`2740824`、`c3d6717`、`a2e6018`、`c578399`、`973cb77`。

# 持续工作日志

> 只记实际仓库工作；每项一条、简短可核验。保留最近 20 条，更早记录按年份归档到 `index/history/work-logs/`，不删除历史。

格式：`日期｜任务 — 改动路径；验证结果；待办/风险；commit SHA`。未执行的验证明确写“未执行”；无改动写“无”。

## 最近记录

- **2026-12-21｜明确多模型添加语义并整理应用版本号** — 新增 `AiModelSelectionStore.kt` 与测试；服务商模型目录分页读取并缓存，同一服务商可保存多个模型，每次添加一项；聊天模型选择改为具体服务商+模型 ID；旧单模型设置自动兼容迁移。应用候选 `versionName=0.2.3`、`versionCode=6`；Buildkite #96 失败且 Artifact 是否上传未核实，保留 code 5 不复用，当前改动将触发 #97。测试未执行；等待 CI。相关提交：`aa6195d`、`f767f46`、`2740824`、`a2e6018`、`c3d6717`、`973cb77`。

- **2026-12-21｜修复 Build #70 实机反馈并启动 0.2.3 测试构建** — 修改 Android Manifest/应用标题、OLED 默认主题、圆角裁切、首页运行状态面板、更多权限与 AI 操作权限二级页、屏幕采集启动/解码诊断、Provider 模型目录 30 分钟缓存；版本升至 0.2.3（versionCode 5）。Buildkite #96 对应最终代码提交 2d620b7dbc4a0edb37f30af1bb6aa009055c6165，状态 pending；本地构建/单测/Lint 与实机复测未执行。用户已明确：每次添加一个模型；同一服务商可逐个添加多个模型。代码提交：5fb7624f53d3b25ec2605898909bf66b2035405e。

- **2026-12-21｜归档 Build #70 实机反馈与安装包定位地址** — 新增 `fixes/DEVICE-FIELD-TEST-2026-12-21.md`；更新 `release/INDEX.md`、`release/README.md`、Build #70 Artifact/保险记录及索引。验证：用户实测确认可打开、未观察到闪退；449 项 Git tree 未截断；JSON/路径/索引已随提交核对。APK 二进制镜像与本地 SHA-256 复算仍待完成。归档内容提交：`6a0d33348a679c7626cc4ba3d13cebddef4e05fd`。

- **2026-12-21｜归档 Buildkite #70 成功测试构建** — 更新 `release/INDEX.md`、`release/README.md`、`release/manifest.json`、源码归档导航、`index/FILE-CATALOG.md`；新增 Build #70 Artifact 来源记录、保险清单及 100 文件精确 Android 源码快照。验证：Buildkite #70 页面显示 Passed（3m 44s），Python/Android 单测、Lint、Debug APK 组装流水线完成；来源提交与 100 个 Git blob/文件模式核对。APK 二进制尚未下载镜像，实机安装/启动未执行。 归档内容提交：`864f354928fabc44199a3c7af561da76a235abcd`。


- **2026-12-21｜修复测试版资源链接阻断** — 在 `development/android/app/src/main/AndroidManifest.xml` 将不存在的 `@style/Theme.Android AI Access` 改为已定义的 `@style/Theme.FAAR`；未改应用版本号、运行逻辑或其他资源。验证：Manifest 引用与 `res/values/styles.xml` 定义一致；Android 构建、单测、Lint、APK 生成及设备验证尚未执行，等待 CI/构建环境。

- **2026-12-21｜清理未构建的 Build 015 测试归档** — 删除 `release/source-code/repair-version/build-015/` 下两份记录；同步清理 `release/INDEX.md`、`release/README.md`、`release/source-code/README.md` 与 `release/manifest.json`。保留 `development/android/` 修复源码、修复分支与 Git 历史；保留 Build #14/#21 归档。验证：待提交后复核完整 Git tree、索引与 JSON。归档清理提交：`5e5b9b8a25fc3da2686bb321307f40b6d655c259`。

- **2026-12-21｜建立统一 AI 入口** — 新增 `AI-START-HERE.md`；更新根 README、index 导航、工作规则和两份文件索引。验证：入口与索引核对、完整 Git tree 未截断；未执行 Android 构建/测试/Lint/实机验证。提交：`677f8a0a913d04df5cf3079e5f9f852aebd4093b`。
- **2026-12-21｜压缩统一手册** — 精简 `AI-START-HERE.md`，保留架构、规则、目录、导航、验证和安全边界；未删除专项资料、未改运行代码。验证：主分支文件及完整 Git tree 核对；未执行 Android 构建/测试/Lint/实机验证。提交：`c067fddd0ad6d785ccb1d03f8e27f5171b4a9a2b`。

## 历史归档

暂无。达到 20 条记录后按规则归档。

- **2026-12-21｜清理冗余占位与配置副本** — 删除 `config/.github/dependabot.yml`、`config/.gitignore`、`trash/.gitkeep`；保留根目录实际生效配置。验证：删除后重新读取完整 Git tree（未截断），共 189 项；未执行 Android 构建/测试/Lint。提交：`b230fcda5e75170f2730fdb4acdbd1f24014c733`。

- **2026-12-21｜清理过期索引与重复文档** — 删除 `index/history/docs/REPOSITORY-INDEX.md`、`index/history/index/navigation/master-index.md`、`index/history/index/overview/project-overview.md`、`index/history/index/standards/development-rules.md`、`index/FILE-RELATION-INDEX.md`；同步移除失效引用，保留当前目录清单与 GitHub 提交历史作为导航/追溯入口。未改运行代码。验证：最新 Git tree 未截断，共 180 项（138 文件、42 目录）；8 个已确认删除路径均不存在；未执行 Android 构建/测试/Lint/实机验证。
