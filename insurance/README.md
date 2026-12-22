# APK 二进制归档

- [自动生成的 APK 总目录（Markdown）](APK-CATALOG.md)
- [机器可读 APK 总目录（JSON）](APK-CATALOG.json)

本目录只保存真实 APK 二进制及其来源/完整性清单。APK、源码快照、Buildkite Artifact 查询记录分开管理。文件名按 Buildkite 编号命名，不覆盖不同构建的二进制。

## 安装包目录准入规则

- 本目录是**可安装 APK 的正式归档区/候选池**：只要确认 APK 二进制存在、可核验，就可以归档；不要求它最初就是正式发布构建。
- manifest 中的 `release_channel` 继续记录真实来源（`official` 或 `test`），不因归档位置而改变；Debug APK 也不得伪装成 Release 签名包。
- 是否将某个归档包放到仓库主页公开下载，另设筛选步骤，不由本目录自动决定。
- 维护/文档构建、失败构建、源码快照、只有 Buildkite/Release 记录但没有 APK 文件的项目，全部不进入安装包列表。
- 每个 manifest 必须显式设置 `catalog_visibility: true`、`artifact_kind: "installable_apk"`、`release_channel: "official"` 或 `"test"`；生成器只收录满足全部条件且 APK 文件存在的记录。未标记或无法确认的，一律不收录，不猜测。
- Buildkite Build 编号不是应用版本号，也不能单独证明正式/测试身份。

**版本归档规则：** 用户明确要求，所有可安装、可核验的 APK 先进入本正式归档区；主页公开下载再单独筛选。Build #12 用户确认属于历史测试包，但当前未找到可核验 APK，因此不列入下载表。没有实际可用 APK 的版本只写入历史说明，不进入 APK 下载表。

## 已归档 APK（可安装候选；不代表已批准主页公开）

| Build | 应用版本 | 直接下载 APK | 来源/校验清单 | 状态 |
|---|---|---|---|---|
| #70 | 0.2.2 / code 4 | [Raw 下载](https://github.com/ywyh9742/Android-AI-Access/raw/3bc64d9e033ad5cf18221a12ea9da64cfd29fe9a/insurance/Build-070-app-debug.apk) | [manifest](Build-070-manifest.json) | 已归档；实机安装启动成功 |
| #627 | 0.2.7 / code 10 | [Release 下载](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.7-test-build-627) | [manifest](Build-627-manifest.json) | 已归档；实机验收待确认 |
| #138 | 0.2.3 / code 6 | [Raw 下载](https://github.com/ywyh9742/Android-AI-Access/raw/81459bda6c1c88778fd0bd6e660b6c1669502fed/insurance/Build-138-app-debug.apk) | [manifest](Build-138-manifest.json) | 已归档；用户已实测，详细反馈待补录 |
| #166 | 0.2.4 / code 7 | [Raw 下载](https://github.com/ywyh9742/Android-AI-Access/raw/93476c1072e0e78dd3f8d625ab639433627352a2/insurance/Build-166-app-debug.apk) | [manifest](Build-166-manifest.json) | 已归档；用户实测反馈已记录 |
| #187 | 0.2.5 / code 8 | [Raw 下载](https://github.com/ywyh9742/Android-AI-Access/raw/e4c59dc977f1332ed7e09d6ff433d691dc6fbd79/insurance/Build-187-app-debug.apk) | [manifest](Build-187-manifest.json) | 已归档；用户已实测，详细反馈待补录 |
| #237 | 0.2.5 / code 8 | [Raw 下载](https://github.com/ywyh9742/Android-AI-Access/raw/b60b229a188dd55f818f20c48c78ac9272ca1312/insurance/Build-237-app-debug.apk) | [manifest](Build-237-manifest.json) | 已归档；用户实测反馈已记录 |
| #428 | 0.2.6 / code 9 | [Release 下载](https://github.com/ywyh9742/Android-AI-Access/releases/download/v0.2.6-test-build-428/Android-AI-Access-0.2.6-test-build-428.apk) · [Raw 备用](https://github.com/ywyh9742/Android-AI-Access/raw/d2bf7c69ce907efd8467f2a6599ad92c184bd5e7/insurance/Build-428-app-debug.apk) | [manifest](Build-428-manifest.json) | 已归档；实机验收待确认 |

Build #187 与 #237 都是 0.2.5 / versionCode 8，但 APK 字节摘要不同，是两个独立构建。Build #428（0.2.6 / code 9）是当前最新已归档 APK。

## 特别注意：v0.2.5-test Release 资产与 Build #237 不一致

GitHub 共享 Release tag [v0.2.5-test](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.5-test) 会被不同构建反复覆盖。最近一次核验（2026-12-22T01:34:53Z）当前 APK 附件指向 Build #244，asset ID 918901477，SHA-256 535b14895e46ed0699a491170ec15bc8ce7b9043024e292efa9c2a2af627df3c；此前同一 tag 曾指向 Build #235（asset 918890931，SHA-256 2519c176...）。两者都不是 Build #237。Build #237 的 SHA-256 为 2afa988997656f708951954725e9a1acf2fd7f5e07cc3ef85240f1c388adffcb。请使用上表 #237 Raw 下载链接。Build #244 目前只确认存在于 Release 附件，尚未登记为 insurance 二进制归档。

## 非应用代码变更产生的测试附件

Buildkite #248–#263 曾由 CI/归档维护提交触发，GitHub Releases 中存在各自的 Build 专属 APK 附件，但这些提交没有修改 Android 应用源码，且没有对应 insurance/ 二进制归档。它们不属于新的应用功能版本；本目录的最新已归档 APK 仍是 Build #237。#257 的 Release asset 已核实存在，SHA-256 为 `1a2ca5e74585aadc38873fde2fff72a24838879dbd01c1d936c4327d1d5fbab3`；仍无对应 insurance 二进制归档。#257 的 Release asset 已核实存在，SHA-256 为 `1a2ca5e74585aadc38873fde2fff72a24838879dbd01c1d936c4327d1d5fbab3`；仍无对应 insurance 二进制归档。详见 [Release 总索引](../release/INDEX.md)。

历史 pipeline 的镜像命令曾使用单美元变量，可能导致镜像 tag 不一致；之后多个 Buildkite 任务并发 push 时，镜像脚本也缺少 fetch/rebase 重试，可能出现 non-fast-forward。旧任务日志未读取，精确失败信息待核实。现已修正 tag 展开、镜像身份校验和并发 push 重试。

## 下载规则

- 上表 Raw 下载链接固定到 APK 归档提交的 commit SHA，不依赖分支名称或后续文档更新；优先使用这些直链，或对应 Build 专属 Release 的 APK 附件。
- 不要点击 GitHub blob 文件预览页；约 64 MB 的 APK 不支持网页预览。预览失败不代表文件损坏。
- 如果 Raw 链接在浏览器中显示二进制内容而没有自动保存，请使用浏览器菜单的“下载/保存链接”。
- GitHub Releases 总入口：[打开所有测试版 Releases](https://github.com/ywyh9742/Android-AI-Access/releases)。按 Release 说明核对 Buildkite 编号和 SHA-256，不要只看相同的应用版本名。

## 自动归档规则

1. **默认每次完整构建：** `config/.buildkite/pipeline.yml` 将 `FORCE_ANDROID_BUILD` 默认设为 `1`，New Build 时无需重复添加环境变量；每次普通构建都会运行 Python 单测、Android 单测、Lint 和 Debug APK 组装。只有明确设置 `FORCE_ANDROID_BUILD=0` 时，才启用路径过滤并允许纯文档/索引提交跳过 Android 构建。
2. 自动发布 APK、BUILD-INFO.txt、SHA256SUMS 到该 Build 专属、不可变的 GitHub test Release。
3. 镜像脚本实际下载 Release 资产，核对 APK、BUILD-INFO 和 SHA256SUMS 的 SHA-256。
4. 将同一 APK 写入 insurance/Build-NNN-app-debug.apk，生成 manifest；提交前 fetch 最新目标分支、rebase 归档提交，并对并发 push 最多重试五次。
5. Release APK 可下载、Raw 备用链接可下载、摘要一致、Git tree 文件存在、manifest 标记 archived，才算交付完成。
6. 成功镜像后自动更新 APK-CATALOG、保险归档说明、Release 总索引、实现状态和工作日志；正常发布不需要人工重复整理。

**每个 Build 必须使用独立 Release tag：** v版本-test-build-构建编号。禁止复用 v版本-test 作为多个构建的可变发布入口，禁止删除/替换旧 Release 资产。相同构建重试时只能验证并复用完全相同的附件；摘要不同必须失败。

Buildkite Secrets 只保存在 Buildkite：ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN 用于 GitHub Release/仓库写入，ARTIFACTS_READ_TOKEN 用于历史 Artifact 读取。不要把凭据写入仓库或聊天。

### Buildkite Secret 访问策略维护（必须遵守）

- 这两个 Secret 可能配置为 **Restricted**，其 Agent access policy 会按 Buildkite job token claims 限制可读取的分支和 Pipeline。Secret 已存在、曾被读取，不代表当前分支的 job 一定有权读取。
- **每次新建、切换或重命名构建分支时，必须检查并同步所有相关 Restricted Secret 的 `build_branch` 规则**；同时确认 `pipeline_id` 是本 Pipeline 的 ID（当前为 `01a295d1-1898-4f03-854f-6c505b248388`）。不要只检查 Secret 名称是否存在。
- 本次故障实例如下：`ARTIFACTS_READ_TOKEN` 的旧策略只允许 `feature/0.2.5-ui-permissions-chat`，而历史补档任务运行在 `feature/0.2.7-field-fixes`，因此 Build #605 无法读取 Secret 并报 `Missing Buildkite secret ARTIFACTS_READ_TOKEN`。用户已将该 Secret 的分支规则改为 `feature/0.2.7-field-fixes`；这是访问策略调整，不是重新创建或更换 Token。后续仍需由成功重试验证。
- 0.2.8 新分支 `feature/0.2.8-unified-config-chat-ui` 已加入 pipeline 的发布分支白名单；但 Buildkite Restricted Secret 的 Agent access policy 仍需在 Buildkite 控制台为两个现有 Secret 分别追加该分支规则。**运行 CI 前必须完成这一步**，保留原有 `feature/0.2.7-field-fixes` 规则和 Token value，不创建/轮换 Token。
- 策略示例（分别应用到 `ARTIFACTS_READ_TOKEN` 与 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`；保留已有规则并追加新分支）：

```yaml
---
- build_branch: feature/0.2.7-field-fixes
  pipeline_id: 01a295d1-1898-4f03-854f-6c505b248388
- build_branch: feature/0.2.8-unified-config-chat-ui
  pipeline_id: 01a295d1-1898-4f03-854f-6c505b248388
```

- 遇到 `Missing Buildkite secret KEY` 时，先检查 Secret 是否存在、是否为 Restricted、Agent access policy 是否匹配当前 `BUILDKITE_BRANCH` 与 Pipeline ID、该 job 所属 Cluster 是否能访问；**优先修正策略，不要直接新建 Token、覆盖 Secret value 或放宽为所有 Agent**。
- 变更分支策略后，重试原 Build/归档任务即可；不需要重新编译历史 APK。不要把 Token 值粘贴到聊天、日志或仓库。


### Build #609 历史 APK 补档结果与 shell 防复发（2026-12-22）

- Build #609 已成功下载 Build #600 的原始 APK，并通过 Buildkite 显示摘要、`BUILD-INFO.txt`、`SHA256SUMS` 三方 SHA-256 校验；APK 为 67,708,528 bytes，SHA-256 `8160ed2898e50d8fff0813c77b737125a121117326e40502ecf02cb75d9b638b`。
- `insurance/Build-600-app-debug.apk`、manifest 与 APK 总目录已提交到 `feature/0.2.7-field-fixes`，归档提交 `3da1cd66`。因此归档本体已完成；Build #609 整体显示 Failed 是归档完成后 shell 又读取未设置的可选变量 `ARCHIVE_EXISTING_RELEASE_TAG`，在 `set -u` 下触发 `unbound variable`，不是 Token 权限或 APK 校验失败。
- 已修正 `config/.buildkite/pipeline.yml`：所有可选归档变量在条件判断中统一使用 `${VAR:-}` 默认空值，避免 `set -u` 把未设置变量当作致命错误。后续归档重试只需验证已有同摘要文件，不得覆盖或重编译历史 APK。
- 本次确认 `ARTIFACTS_READ_TOKEN` 可读取历史 Artifact，`ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` 可推送归档提交；两个 Restricted Secret 的当前分支访问策略均已生效。不得在聊天或仓库记录 Secret 值。


### Build #609 为什么没有重新构建 APK（重要：历史补档与新版本构建是两件事）

> **直接结论：没有问题，Build #609 本来就不应该生成自己的新 APK。** 它是历史补档任务；当前可安装的 0.2.7 / versionCode 10 安装包来自 Build #600。可直接下载：[Build #600 · 0.2.7 Debug APK](https://github.com/ywyh9742/Android-AI-Access/raw/feature/0.2.7-field-fixes/insurance/Build-600-app-debug.apk)。也可从 [APK-CATALOG.md](APK-CATALOG.md) 查看所有已归档安装包。


Build #609 的环境变量为 `ARCHIVE_EXISTING_BUILDKITE_BUILDS=600`。这属于**历史 Artifact 补档模式**，不是 0.2.7 新构建任务。pipeline 在检测到该变量后，会调用 `archive-buildkite-apks.sh 600`，下载 Build #600 当时已经生成的 APK、`BUILD-INFO.txt` 和 `SHA256SUMS`，完成身份与摘要核验、写入保险归档并提前退出；按设计不会运行 Docker、Python/Gradle 测试、Lint 或 `:app:assembleDebug`，因此 Build #609 不会产生一份新的安装包。

这不是漏产物，也不代表 Build #600 的 APK 不可安装。Build #609 归档的是 **Build #600 已经构建好的 0.2.7 / versionCode 10 Debug APK**：

- 归档文件：`insurance/Build-600-app-debug.apk`；大小 67,708,528 bytes。
- SHA-256：`8160ed2898e50d8fff0813c77b737125a121117326e40502ecf02cb75d9b638b`。
- Build #600 原始来源：[Buildkite #600](https://buildkite.com/ywyh9742/android-ai-access/builds/600)；原始构建提交 `453895aa3a0bf5e9513c3052a3fe94eca184d6f4`。
- [APK 自动归档目录](APK-CATALOG.md) 已收录 #600；[Build #600 manifest](Build-600-manifest.json) 记录了来源、文件大小和完整性校验。
- 归档只复制并核验原始二进制，不会重新编译、签名或改变 APK 内容；Debug APK 的来源属性仍如实保留。

**Build #609 的 Failed 状态与 APK 归档结果需要分开理解。** 日志已证明 APK 下载、三方 SHA-256 校验、归档提交均成功；最终失败是旧版 archive-only shell 在归档结束后读取未设置的可选变量 `ARCHIVE_EXISTING_RELEASE_TAG`，触发 `set -u` 的 `unbound variable`。该错误发生在归档提交之后，不会撤销已推送的 APK。pipeline 已改为用 `${VAR:-}` 安全读取可选变量，修复待新构建验证。

**接下来要获得新的 0.2.7 构建产物，必须运行普通完整构建，而不是再次执行历史补档：** 不设置 `ARCHIVE_EXISTING_BUILDKITE_BUILDS`、`ARCHIVE_EXISTING_RELEASE_TAG` 或 `MIRROR_EXISTING_RELEASE_TAG`；让 Android 工程/CI 配置变更触发正常流程。正常流程才会执行 Python 分析桥单测、Android 单测、Lint、`:app:assembleDebug`，上传新的 APK 三件套，并进入 GitHub Release/insurance 镜像步骤。只有该流程成功且产物摘要核验通过，才能登记为新的 Build；实机安装与功能验收仍须单独进行。



## 最近自动归档：Build #627 · 0.2.7 / versionCode 10

- [GitHub Release 下载 APK](https://github.com/ywyh9742/Android-AI-Access/releases/tag/v0.2.7-test-build-627)；[Raw 备用下载](https://github.com/ywyh9742/Android-AI-Access/raw/feature/0.2.7-field-fixes/insurance/Build-627-app-debug.apk)。
- 文件：Build-627-app-debug.apk，大小 67,708,528 bytes。
- SHA-256：c61aaa19b48585e49b82f83684cd42573953dd105d84515b196fe71829ecc156。
- [逐版本 manifest](Build-627-manifest.json)；Release tag：v0.2.7-test-build-627。
- Release 资产下载、摘要校验、insurance/ 镜像提交和目录更新均已完成；实机安装/启动验收待确认。


## Build #628：Release-only 镜像归档成功（可复用操作范例）

本节记录一次完整成功的“已有 GitHub Release APK → insurance/ 普通 Git 文件”归档流程。以后遇到**APK 已经由 Buildkite 构建并上传到专属 Release，但尚未进入仓库 insurance/** 的情况，优先复用此流程；不要重新编译、重新签名、手工下载上传或覆盖旧 APK。

### 本次成功实例

- 触发 Buildkite：[#628](https://buildkite.com/ywyh9742/android-ai-access/builds/628)，状态 **Passed**，耗时 44 秒；分支 `feature/0.2.7-field-fixes`。
- 目标 Release tag：`v0.2.7-test-build-627`；原始 APK 来源是 Build #627，而不是 Build #628。
- 源码构建提交：`9e8e40501d20230282923ca13cebfdb81384ee46`。
- 归档提交：`d19227d2`（推送到 `feature/0.2.7-field-fixes`）。
- 归档文件：`insurance/Build-627-app-debug.apk`；大小 67,708,528 bytes。
- SHA-256：`c61aaa19b48585e49b82f83684cd42573953dd105d84515b196fe71829ecc156`。
- Manifest：`insurance/Build-627-manifest.json`；APK 总目录已生成 8 条记录。
- 日志明确显示：Release APK 下载、SHA-256 校验、manifest/catalog/说明更新、Git 提交与 push、远程分支 APK/manifest 摘要复核均成功。Build #628 没有运行 Docker/Gradle，也没有生成新的 APK；它只是把 #627 已有的 APK 镜像进 Git。

### 下次快速操作：只镜像一个已存在的 Release

1. 先确认 GitHub Release 存在，且包含同一 Build 的 APK、`BUILD-INFO.txt`、`SHA256SUMS` 三项资产；Release tag 应使用唯一格式 `v版本-test-build-构建编号`。
2. 在 Buildkite 的 `android-ai-access` Pipeline 点击 New Build，选择 APK 来源分支（必须与 Release 的 `BUILD-INFO.txt` 中 branch 一致；如需跨分支归档，必须由维护者明确设置归档目标分支，不要自行猜测）。
3. 在 Environment Variables 中**只设置**：

   ```text
   ARCHIVE_EXISTING_RELEASE_TAG=v版本-test-build-构建编号
   ```

   例如本次：`ARCHIVE_EXISTING_RELEASE_TAG=v0.2.7-test-build-627`。
4. 不要同时设置 `ARCHIVE_EXISTING_BUILDKITE_BUILDS`、`MIRROR_EXISTING_RELEASE_TAG` 或 `FORCE_ANDROID_BUILD=1`。本流程由 `ARCHIVE_EXISTING_RELEASE_TAG` 进入 archive-only 分支，自动下载并镜像 Release；无需 Docker、Gradle 或新 APK。
5. 等 Buildkite 结束后检查日志，必须看到类似：
   - `Generated APK catalog for ... manifest records.`
   - `Updated archive documentation for Build #...`
   - `archive: mirror Build #... APK`
   - `Mirrored and remotely verified insurance/Build-...-app-debug.apk (SHA-256 ...)`
   - 最终退出状态为 0、Build 为 Passed。
6. 再检查目标分支上 APK 与 manifest 均存在，manifest 的 `file.sha256` 与 Release APK、`SHA256SUMS`、`BUILD-INFO.txt` 的摘要一致；APK-CATALOG、`insurance/README.md`、`release/INDEX.md`、`index/IMPLEMENTATION_STATUS.md`、`WORK-LOG.md` 已自动更新。全部满足才标记 archived。

### 出错时的判断

- `Missing Buildkite secret ...`：先检查 Restricted Secret 是否允许当前 `build_branch` 与本 Pipeline ID（`01a295d1-1898-4f03-854f-6c505b248388`），并检查 `linux-small` Agent Cluster 权限。需要时只补充正确分支策略；不要新建/替换 Token，不要开放给所有 Agent，也不要把 Secret 值贴到聊天。
- SHA-256 不一致、Release 缺少校验附件、Release tag 与 Build number/commit/branch 不匹配：脚本应停止，不得绕过校验或覆盖现有 APK。
- push 遇到分支并发更新：镜像脚本会 fetch/rebase 并最多重试五次；不要 force-push。
- Build 显示 Passed 但日志没有远程校验成功：不能宣称归档完成，继续核查 Git tree 和 manifest。
- 归档任务成功不等于 APK 实机验收成功；安装、启动和功能检查必须单独记录。

本次 #628 已实际验证上述流程可用。正常的后续应用构建在发布 step 成功后也会自动镜像；只有已有 Release 需要补归档时才手动运行本节流程。
