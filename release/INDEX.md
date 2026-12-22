# Release 与 APK 归档总索引

- **所有已归档安装包总目录：** [APK 自动归档目录](../insurance/APK-CATALOG.md) · [机器可读 JSON](../insurance/APK-CATALOG.json)

> 本页是版本、安装包下载和来源追溯的唯一权威入口。APK 本体在 insurance/；源码快照在 release/source-code/；Buildkite 查询记录不等于 APK 文件。

## 当前可下载版本

<badge color="success">最新已归档：Build #428 · 0.2.6 / versionCode 9</badge>

- **[直接下载 Build #428 APK（GitHub Release）](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.6-test-build-428/Android-AI-Access-0.2.6-test-build-428.apk)**
- [备用 Raw 下载（固定归档提交）](https://github.com/ywyh9742/Android-AI-Access/raw/d2bf7c69ce907efd8467f2a6599ad92c184bd5e7/insurance/Build-428-app-debug.apk)
- [Build #428 来源与 SHA-256 manifest](../insurance/Build-428-manifest.json) · [Buildkite 完整构建](https://buildkite.com/ywyh9742/android-ai-access/builds/428)
- SHA-256：`a75698faba41e070111db5b77c03e97c8227822f3f727807be74aaaf5de068be`
- 文件大小：67,642,988 bytes；Git blob：`22e00cbb0a648a352460fda8fb76b38f0473dcda`
- 归档核验：Release asset 已存在，insurance/ APK 与 manifest 已提交，SHA-256 与 Release asset 一致。实机安装/启动验收仍待确认。

## 正式版 / 测试版对照\n\n实机反馈统一入口：[实机测试反馈总索引](../fixes/DEVICE-FIELD-TEST-INDEX.md)。

| 正式包 | 测试包 |
|---|---|
| **Build #21：初代正式版本**。这是项目第一个正式版本，但没有可用安装包，因此只作为正式版本历史记录，不提供下载。 | **Build #70**：0.2.2 / code 4；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/3bc64d9e033ad5cf18221a12ea9da64cfd29fe9a/insurance/Build-070-app-debug.apk)；用户实测安装、启动成功；[实测与改装记录](../fixes/DEVICE-FIELD-TEST-2026-12-21.md)。 |
| — | **Build #138**：0.2.3 / code 6；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/81459bda6c1c88778fd0bd6e660b6c1669502fed/insurance/Build-138-app-debug.apk)；用户已实测，具体反馈待从历史对话补录。 |
| — | **Build #166**：0.2.4 / code 7；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/93476c1072e0e78dd3f8d625ab639433627352a2/insurance/Build-166-app-debug.apk)；[用户实测反馈与下一版改装要求](../fixes/DEVICE-FIELD-TEST-2026-12-21-BUILD-166.md)。 |
| — | **Build #187**：0.2.5 / code 8；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/e4c59dc977f1332ed7e09d6ff433d691dc6fbd79/insurance/Build-187-app-debug.apk)；用户已实测；独立反馈待补录，不继承 #237 结果。 |
| — | **Build #237**：0.2.5 / code 8；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/b60b229a188dd55f818f20c48c78ac9272ca1312/insurance/Build-237-app-debug.apk)；[用户实测反馈与下一版改装要求](../fixes/DEVICE-FIELD-TEST-2026-12-22-BUILD-237.md)。 |
| — | **Build #428**：0.2.6 / code 9；[Release 下载](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.6-test-build-428/Android-AI-Access-0.2.6-test-build-428.apk)；已归档，**用户实机验收待进行**；对应上一轮改装要求见 [Build #237 实测记录](../fixes/DEVICE-FIELD-TEST-2026-12-22-BUILD-237.md)。 |

**正式包 / 测试包收录边界（必须遵守）：**

- **正式包**：必须同时满足“确实存在可用 APK”与“有明确正式发布依据”。仅有版本号、Build 记录、源码、manifest 或历史称谓，都不能自动认定为正式包。
- **测试包**：必须确实存在可用 APK，且该构建明确用于应用功能、界面、权限或兼容性测试。仅有 CI 记录、维护提交产生的附件、失败构建、源码快照或未找到 APK 的记录，一律不进入测试包列表。
- **不收录**：没有 APK 二进制、APK 无法确认可用、仅有 Release/Buildkite 记录、维护/文档构建、失败构建，以及无法确认身份的产物。不得为了凑齐编号而补行。
- **目录准入采用显式标记**：每份 APK manifest 必须明确标注 `catalog_visibility: true`、`artifact_kind: "installable_apk"` 和 `release_channel: "official"` 或 `"test"`，并且对应 APK 文件真实存在，才允许进入安装包目录。缺少任一标记或文件不存在，默认排除；不得自动猜测分类。
- Buildkite Build 编号只是 CI 构建编号，不是应用版本号，也不是正式/测试身份的证明。每个 APK 独立核对版本号、Build 编号、文件和 SHA-256。

**分类规则（必须遵守）：** Build 编号不等于应用版本号；只有确认存在可用 APK 的构建，才进入可下载安装包列表。没有安装包的版本可以记录在正式版本历史说明中，但不得塞进测试包栏、不得生成下载入口，也不得因为存在构建记录或历史归档元数据就推断它有安装包。Build #21 是初代正式版本，不是测试版；它没有可用安装包，因此只在本说明中记录，不进入 APK 下载目录。

Build #187 与 #237 使用相同 versionName/versionCode，但 APK SHA-256 不同，是两个独立测试构建。安装包选择必须按 Build 编号和 SHA-256，而不能只看应用版本名。

## Release 资产冲突记录（重要）

GitHub 共享 tag [v0.2.5-test](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.5-test) 会被不同构建反复覆盖。最近一次核验（2026-12-22T01:34:53Z）当前 APK 附件指向 **Build #244**，asset ID 918901477，SHA-256 535b14895e46ed0699a491170ec15bc8ce7b9043024e292efa9c2a2af627df3c，源码提交 07a9fd78d1b367b39ef7d10cb4a271e9e182da15。该提交只修改了文档索引，没有修改 Android 源码。此前同一 tag 曾指向 Build #235（asset 918890931，SHA-256 2519c176...）。

Build #237 的归档 manifest 曾记录该 tag 下的 asset ID 918878061，随后被 #235、#244 的附件替换。**该 Release 下载链接不是 Build #237 的下载链接。** Build #237 请使用上表 Raw 直链；Build #244 当前只确认存在于 Release 中，尚未镜像到 insurance/。

## CI/归档维护期间生成的附件（不是新应用版本）

在 Buildkite pipeline 增加纯文档提交跳过规则之前，仓库文档/归档维护提交也触发了 APK 构建，生成了以下独立 Release 附件： #248–#263。#257 也有独立 Release APK asset（SHA-256 `1a2ca5e74585aadc38873fde2fff72a24838879dbd01c1d936c4327d1d5fbab3`，asset ID `918935988`）。其中 #257 的 Release APK asset 也已核实存在（asset ID `918935988`，SHA-256 `1a2ca5e74585aadc38873fde2fff72a24838879dbd01c1d936c4327d1d5fbab3`）。它们的源码提交涉及 CI 脚本或文档/索引维护，没有修改 Android 应用源码；应用版本仍为 0.2.5 / code 8。每个 Release 附件的摘要不同，但均未找到对应 insurance/Build-NNN-app-debug.apk，因此**不计入已归档版本，也不作为新的应用功能版本**。机器可读来源与摘要见 [manifest.json](manifest.json)。

**未镜像的原因线索：** #248–#261 对应的历史 pipeline.yml 使用单美元变量 v${VERSION}-test-build-${BUILDKITE_BUILD_NUMBER}，可能在 Buildkite 处理阶段提前展开，造成镜像 tag 与发布 tag 不一致。#262–#263 的 pipeline 已改为双美元延迟展开，但镜像脚本当时仍从构建开始时的旧 checkout 直接 push；多次 Buildkite 构建并发更新同一分支时，可能出现 non-fast-forward。旧 job 日志未取得，具体失败原因不能冒充已证实。现已修正镜像脚本：先 fetch 最新目标分支、rebase 归档提交，并对并发 push 最多重试五次。纯文档跳过规则也已加入 pipeline；仍需后续 Buildkite run 验证。

最新一个维护构建附件：[Build #263 APK](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.5-test-build-263/Android-AI-Access-0.2.5-test-build-263.apk)。这是维护提交产生的测试产物，不替代已归档的应用测试版本 Build #428。

## 历史构建补档状态

| Build | 当前证据 | 归档判断 | 下一步 |
|---:|---|---|---|
| #12 | 历史索引称正式版；未找到可核验 APK/版本/来源记录 | 未归档、待核实 | 先确认原 pipeline 与 Buildkite Artifact，再决定是否补档 |
| #14 | 维修源码快照存在于 `release/source-code/repair-version/build-014/` | APK 未找到 | 保留源码快照，继续查 Artifact；不得用源码包替代 APK |
| #18 | 自动化测试记录存在 | APK 未找到 | 查原始构建记录及 Artifact；不视为正式发布 |
| #21 | 原始 APK 已归档；记录的旧 pipeline slug 为 `https-github-dot-com-ywyh9742-feiyu-android-agent-runtime-dot-git` | 二进制已归档，source commit 待核实 | 用旧 pipeline 的 Build #21 元数据补齐来源提交和应用版本 |
| #248–#263 | Build 专属 Release 附件；部分构建仅有 Release 记录 | Release-only，不计入应用版本/insurance 归档 | 只有确有长期追溯价值且身份可验证时才镜像，不批量冒充新版本 |
| #351 | 单元测试失败，未执行 APK 组装 | 无 APK | 仅保留失败记录，等待 JUnit 报告；不进入 APK 目录 |

## 正式版与未归档历史构建

- Build #12：历史记录中被称为正式版，但对应 APK、应用版本号和修复记录尚未核实；不提供猜测链接。
- Build #14：维修源码快照存在于 release/source-code/repair-version/build-014/；当前 insurance/ 未找到对应 APK。
- Build #18：自动化测试记录存在；当前 insurance/ 未找到对应 APK。
- Build #235：曾短暂占用共享 v0.2.5-test Release 附件；现已被 Build #244 替换，未找到 insurance/Build-235-app-debug.apk。
- Build #244：最近一次核验时占用共享 v0.2.5-test Release 附件；提交只改了文档索引，未找到 insurance/Build-244-app-debug.apk。

## 自动发布与归档流程

日常构建无需人工下载/上传。已接入分支为 main、fix/android-theme-resource-linking、feature/0.2.5-ui-permissions-chat、feature/0.2.6-ai-chat-redesign。纯文档/索引提交会跳过 Android 构建和 APK 发布；只有 Android 工程、分析桥或 Buildkite CI 配置变更才进入构建流程。

1. Buildkite 完整通过 Python 分析桥单测、Android 单测、Lint 和 Debug APK 组装。
2. 自动创建 Build 专属 Release：v版本-test-build-构建编号，并上传 APK、BUILD-INFO.txt、SHA256SUMS。
3. 上传脚本验证 Release 附件的名称、大小、SHA-256；已存在附件只允许完全相同的幂等重试，禁止删除或替换。
4. 镜像脚本从该 Build 专属 Release 下载 APK 和校验材料，验证 SHA-256 后 fetch 最新目标分支、rebase 归档提交，并安全重试 push，写入 insurance/Build-NNN-app-debug.apk 与 manifest。
5. Release APK 可下载、Raw 备用链接可下载、摘要一致、Git tree 文件存在且 manifest 为 archived，才算完成。
6. 每次成功镜像后自动更新 APK-CATALOG、insurance/README、release/INDEX、IMPLEMENTATION_STATUS 与 WORK-LOG；无需人工重复补写索引。

**历史共享 tag v版本-test 不再用于新构建。** 历史补档仍须核对 Release notes 中的 Buildkite 编号与 SHA-256，不能只凭 tag 推断构建身份。

## 源码快照与追溯

- [源码快照总目录](source-code/README.md) · [按应用版本整理的源码溯源索引](source-code/INDEX.md)
- [Build #21 初始版本源码记录](source-code/initial-version/build-021/README.md)
- [Build #14 维修版本源码快照](source-code/repair-version/build-014/README.md)
- [Build #70 维修版本源码快照](source-code/repair-version/build-070/README.md)
- [字段与溯源规则](TRACEABILITY.md)
- [机器可读索引](manifest.json)
- [APK 二进制目录](../insurance/README.md)

## 相关操作文档

- [AI 工作总入口](../AI-START-HERE.md)
- [Buildkite 发布脚本](../config/.buildkite/publish-github-release.sh)
- [Buildkite 镜像脚本](../config/.buildkite/mirror-github-release-apk.sh)
- [持续工作日志](../WORK-LOG.md)
