# 文件溯源与关系规范

## 版本身份与构建来源严格分离（强制）

- 软件版本唯一使用应用包内的语义版本身份：测试 `0.0.x`、正式 `0.x.0`、实际发行 `x.0.0`。版本索引的主键、标题、分组、排序及面向用户的进度汇报都必须使用软件版本。
- Buildkite/GitHub Actions Build 编号、Job ID、Artifact ID、Git commit SHA、Release tag 后缀均是构建/来源元数据，不是软件版本。禁止创建“Build #N 版本”、按 Build 编号排列软件版本，或用 Build 编号代替未知的 `versionName`。
- 只有读取并核对 APK 二进制内的 `versionName` 与 `versionCode` 后，才可确认该 APK 的应用版本。仅有源码值、构建页面、分支名或文件名时，明确写“APK 内版本身份待核验”。完全未知时写“应用版本未知（历史构建证据）”。
- 构建编号仅可作为已确认软件版本条目中的来源追溯字段；历史文档中的旧编号保留，不得继续作为版本名或版本目录名。

## 每个文件必须回答的问题

1. **身份**：唯一归档 ID、文件名、扩展名、MIME/媒体类型。
2. **属性**：字节数、SHA-256、Git blob SHA、是否压缩、是否可执行、内容格式。
3. **来源**：来源平台、仓库/Pipeline、构建编号、Job/Artifact ID（可获得时）、原始文件名、生成时间。
4. **位置**：仓库路径、所属目录、父级目录、直接子项。
5. **作用**：文件用途、适用对象、是否为原始产物/副本/索引/说明。
6. **关系**：由哪个构建产生、属于哪个版本组、被哪个压缩包收录、对应哪个索引条目。
7. **验证**：完整性校验、安装/启动测试、测试设备和结果；未知项必须写 unknown 或 pending。
8. **状态**：planned、pending-upload、archived、verified、superseded 等明确状态。

## 关系模型

- `parent`：直接上级目录或容器文件。
- `children`：直接包含的文件/目录。
- `derived_from`：由哪个原始构建产物生成。
- `contained_in`：被哪个 ZIP/归档文件包含。
- `indexed_by`：由哪个索引或清单登记。
- `related_to`：相关源码提交、修复记录或测试记录。
- `source_ref`：Buildkite 构建编号及 Artifact 标识。
- `sha256`：对实际文件字节计算的 SHA-256；不得根据文件名或大小推算。

## 文件类型提示

- `.apk`：Android 安装包；不等于源码，不代表通过真实设备测试。
- `.zip`：归档容器；必须有内部文件清单，并保留每个 APK 的构建编号。
- `.md`：人工阅读说明/索引。
- `.json`：机器可读元数据；字段定义应稳定并可解析。
- `.txt`：校验值或纯文本记录。

## 归档与变更规则

- 不覆盖同名不同构建的文件；用 Buildkite 编号作为文件名或独立目录。
- 不能将构建号当作 app version；两者分别记录。
- 二进制入库后计算 SHA-256，并记录 Git blob SHA。
- ZIP 内外都应有清单；外部 manifest 与 ZIP 内清单的 SHA-256 必须一致。
- 移动文件时同步更新路径、parent/children、contained_in 和索引。
- 删除前必须先取得用户明确同意；本目录规范不授予删除权限。
- 未验证的测试状态不得写成通过；没有闪退构建编号证据时不得把某一构建标为“已确认闪退”。

## Mandatory release archive gate (one APK per app version)

Before marking an application version archived, verify all of the following against actual release/build records:

1. Exactly one canonical APK download entry is selected for that app version. Build numbers are not app versions. Older builds may remain as historical evidence, but must be labelled historical/superseded and must not appear as parallel canonical downloads.
2. The canonical APK has an immutable download URL, exact byte size, SHA-256 from the uploaded asset or independently downloaded bytes, build number, versionName/versionCode, and release tag. Never derive a hash from metadata or infer a package from a filename.
3. The source snapshot points to the exact build/source commit and exact Android Git tree. If two builds have identical Android tree SHA, one immutable source snapshot may be shared; record both build references. Never substitute current main or a nearby commit.
4. The user/device test record is separate from CI. Record device, build number, observed behavior and result; unknown details stay unknown. CI Passed is never a device pass.
5. Update `release/INDEX.md`, `release/README.md`, `release/source-code/README.md`, `release/manifest.json`, `index/FILE-CATALOG.md`, and the device-test ledger in the same archive task.
6. A version cannot be labelled complete while its canonical APK, exact source tree, integrity data, or test-status field is missing. Historical-only notes must be explicitly labelled incomplete.

Do not delete historical releases or artifacts while selecting a canonical APK unless the maintainer separately authorizes deletion.


## 操作流程入口

Buildkite 只负责运行自动化检查、构建 Debug APK，并将 APK、`SHA256SUMS`、`BUILD-INFO.txt` 上传为该次构建的 Artifacts；当前流程不创建 GitHub Release 或 Tag，也不依赖 GitHub Release token。构建后按 [Android 构建说明](../development/android/BUILDING.md#apk-archive-workflow) 核对同一 Build 的产物。仓库内版本索引与历史归档仅在需要整理时单独维护。


## Completeness of historical archive searches

An absent row in `release/INDEX.md` is an index defect until the other evidence sources have been checked. Before declaring an APK, source snapshot, build, or test record missing, inspect all of:

1. The complete recursive Git tree for the default branch (confirm `truncated=false`).
2. `release/manifest.json`, `release/INDEX.md`, `release/README.md`, source archive navigation, and `insurance/`.
3. During maintenance, query every page of the GitHub Releases API, including release body, tag, assets, and download URLs; copy recovered metadata into the repository so routine status lookup remains offline.
4. During maintenance, inspect Buildkite build metadata/artifacts where accessible; preserve artifact identity, exact build/job/commit and checksums in repository records. API/tool retrieval is preferred; opening a webpage is not required.
5. Version-specific records under `fixes/` and `WORK-LOG.md`, plus exact source commits and branches.

Record the search scope and evidence in the repository. Distinguish “not indexed”, “not present in the current Git tree”, “not present in GitHub Releases”, “Buildkite artifact link unavailable”, “remote evidence not yet copied into repository”, and “no source commit recovered”. Never collapse these into a generic “not found”. Do not claim emulator or physical-device acceptance from CI or a Release description alone.
