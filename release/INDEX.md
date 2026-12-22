# Release 与 APK 归档总索引

- **所有已归档安装包总目录：** [APK 自动归档目录](../insurance/APK-CATALOG.md) · [机器可读 JSON](../insurance/APK-CATALOG.json)

> 本页是版本、安装包下载和来源追溯的唯一权威入口。APK 本体在 insurance/；源码快照在 release/source-code/；Buildkite 查询记录不等于 APK 文件。

## 当前可下载版本

<badge color="success">最新已归档：Build #600 · 0.2.7 / versionCode 10</badge>

- **[直接下载 Build #600 APK（Raw 归档）](https://github.com/ywyh9742/Android-AI-Access/raw/feature/0.2.7-field-fixes/insurance/Build-600-app-debug.apk)**
- [Build #600 来源与 SHA-256 manifest](../insurance/Build-600-manifest.json) · [Buildkite 原始构建](https://buildkite.com/ywyh9742/android-ai-access/builds/600)
- SHA-256：`8160ed2898e50d8fff0813c77b737125a121117326e40502ecf02cb75d9b638b`
- 文件大小：67,708,528 bytes；Build #600 已归档，来源为 0.2.7 / versionCode 10 Debug APK。
- **注意：** Build #609 是历史补档任务，只归档 Build #600 已生成的 APK，不会构建 Build #609 自己的新 APK。新的 0.2.7 CI APK 仍须通过不带历史补档变量的正常完整构建生成；实机验收另行进行。

### 上一已归档版本：Build #428 · 0.2.6 / versionCode 9

- **[直接下载 Build #428 APK（GitHub Release）](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.6-test-build-428/Android-AI-Access-0.2.6-test-build-428.apk)**
- [备用 Raw 下载（固定归档提交）](https://github.com/ywyh9742/Android-AI-Access/raw/d2bf7c69ce907efd8467f2a6599ad92c184bd5e7/insurance/Build-428-app-debug.apk)
- [Build #428 来源与 SHA-256 manifest](../insurance/Build-428-manifest.json) · [Buildkite 完整构建](https://buildkite.com/ywyh9742/android-ai-access/builds/428)
- SHA-256：`a75698faba41e070111db5b77c03e97c8227822f3f727807be74aaaf5de068be`
- 文件大小：67,642,988 bytes；Git blob：`22e00cbb0a648a352460fda8fb76b38f0473dcda`
- 归档核验：Release asset 已存在，insurance/ APK 与 manifest 已提交，SHA-256 与 Release asset 一致。实机安装/启动验收仍待确认。

## 正式版安装包归档 / 主页公开下载筛选

实机反馈统一入口：[实机测试反馈总索引](../fixes/DEVICE-FIELD-TEST-INDEX.md)。

**本项目的“正式版”在此处指可安装 APK 的正式归档区/候选池，不代表已经作为正式产品对外发布，也不代表已获准放到仓库主页供所有人下载。** 用户明确要求：只要确认是可安装的 APK，就先归入正式版安装包归档；是否放到主页公开下载，之后再单独筛选。原始构建属性（例如 Debug 构建、Buildkite test Release）仍如实保留在 manifest 和来源记录中，不因归档位置而伪装成正式签名或正式发布。

| 正式版安装包归档（可安装候选） | 尚未进入安装包归档 |
|---|---|
| **Build #70**：0.2.2 / code 4；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/3bc64d9e033ad5cf18221a12ea9da64cfd29fe9a/insurance/Build-070-app-debug.apk)；用户实测安装、启动成功；[实测与改装记录](../fixes/DEVICE-FIELD-TEST-2026-12-21.md)。 | **Build #12**：用户指出该历史版本同样属于测试包；目前仓库尚未找到可核验的 APK 二进制，因此暂不提供下载，也不进入可安装包归档。 |
| **Build #138**：0.2.3 / code 6；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/81459bda6c1c88778fd0bd6e660b6c1669502fed/insurance/Build-138-app-debug.apk)；用户已实测，具体反馈待从历史对话补录。 | **Build #14**：维修源码快照存在，但未找到可核验 APK。 |
| **Build #166**：0.2.4 / code 7；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/93476c1072e0e78dd3f8d625ab639433627352a2/insurance/Build-166-app-debug.apk)；[用户实测反馈与下一版改装要求](../fixes/DEVICE-FIELD-TEST-2026-12-21-BUILD-166.md)。 | **Build #18**：自动化测试记录存在，但未找到可核验 APK。 |
| **Build #187**：0.2.5 / code 8；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/e4c59dc977f1332ed7e09d6ff433d691dc6fbd79/insurance/Build-187-app-debug.apk)；用户已实测；独立反馈待补录，不继承 #237 结果。 | **Build #351**：构建失败，未生成可用 APK。 |
| **Build #237**：0.2.5 / code 8；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/b60b229a188dd55f818f20c48c78ac9272ca1312/insurance/Build-237-app-debug.apk)；[用户实测反馈与下一版改装要求](../fixes/DEVICE-FIELD-TEST-2026-12-22-BUILD-237.md)。 | **Build #248–#263**：维护/文档构建产生的 Release-only 附件，未归档为可核验 APK，不作为独立应用版本。 |
| **Build #428**：0.2.6 / code 9；[Release 下载](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.6-test-build-428/Android-AI-Access-0.2.6-test-build-428.apk)；APK 已归档，用户实机验收待进行；对应上一轮改装要求见 [Build #237 实测记录](../fixes/DEVICE-FIELD-TEST-2026-12-22-BUILD-237.md)。 | — |
| **Build #600**：0.2.7 / code 10；[下载 APK](https://github.com/ywyh9742/Android-AI-Access/raw/feature/0.2.7-field-fixes/insurance/Build-600-app-debug.apk)；已完成二进制归档，实机验收待进行。 | — |

**主页公开下载名单另行筛选。** 进入本归档区只要求 APK 二进制存在且可核验；主页公开前再根据实机表现、功能完整度、兼容性、风险和发布说明逐项筛选。Build #237 因用户反馈“原生界面有些小问题，但整体没什么大碍”而纳入可安装包归档候选，不代表 AI 聊天未完成项已解决或已批准公开推广。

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

## 未归档历史构建

- Build #12：用户确认属于历史测试包；当前尚未找到可核验 APK 二进制，不提供猜测链接。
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
