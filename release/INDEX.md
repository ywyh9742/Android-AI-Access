# Android AI Access 历史 APK 来源索引

本目录用于查找和追溯 Android AI Access 历史 Android APK 的 Buildkite 来源记录。  
来源平台：**Buildkite**；所属仓库：[`ywyh9742/Feiyu-Android-Agent-Runtime`](https://github.com/ywyh9742/Feiyu-Android-Agent-Runtime)。

> **重要：** GitHub 这里只保存 APK 的来源信息和查询记录（`.link.json`），没有保存 APK 二进制文件。构建编号是 Buildkite build number，不是应用版本号。

## 1. 构建记录

> **重要分类区别：** 本目录保存历史构建的来源查询 JSON；已取得并实际归档的 APK 二进制放在仓库根目录的 `insurance/`，两者通过 Buildkite 构建编号关联。

共登记 **12 个构建**，每个构建都有独立 JSON 记录。点击记录即可查看该 APK 的来源、Artifact ID、Job ID、文件大小、Buildkite SHA-1 和查询入口。

### 初始版本

| Buildkite 构建 | 预期 APK 大小 | 来源记录 |
|---:|---:|---|
| #21 | 67,593,852 bytes | [来源查询记录](initial-version/Build-021-app-debug.apk.link.json)；[已归档 APK 与 manifest](../insurance/) |

### 初始错误版本归档组

| Buildkite 构建 | 预期 APK 大小 | 来源记录 |
|---:|---:|---|
| #24 | 67,593,852 bytes | [Build-024-app-debug.apk.link.json](initial-error-versions/Build-024-app-debug.apk.link.json) |
| #26 | 67,610,236 bytes | [Build-026-app-debug.apk.link.json](initial-error-versions/Build-026-app-debug.apk.link.json) |
| #27 | 67,610,236 bytes | [Build-027-app-debug.apk.link.json](initial-error-versions/Build-027-app-debug.apk.link.json) |
| #28 | 67,610,236 bytes | [Build-028-app-debug.apk.link.json](initial-error-versions/Build-028-app-debug.apk.link.json) |
| #29 | 67,610,236 bytes | [Build-029-app-debug.apk.link.json](initial-error-versions/Build-029-app-debug.apk.link.json) |
| #30 | 67,610,236 bytes | [Build-030-app-debug.apk.link.json](initial-error-versions/Build-030-app-debug.apk.link.json) |
| #31 | 67,610,236 bytes | [Build-031-app-debug.apk.link.json](initial-error-versions/Build-031-app-debug.apk.link.json) |
| #32 | 67,610,236 bytes | [Build-032-app-debug.apk.link.json](initial-error-versions/Build-032-app-debug.apk.link.json) |
| #37 | 67,610,236 bytes | [Build-037-app-debug.apk.link.json](initial-error-versions/Build-037-app-debug.apk.link.json) |
| #39 | 67,610,236 bytes | [Build-039-app-debug.apk.link.json](initial-error-versions/Build-039-app-debug.apk.link.json) |
| #40 | 67,610,236 bytes | [Build-040-app-debug.apk.link.json](initial-error-versions/Build-040-app-debug.apk.link.json) |

“初始错误版本”是历史归档分组名称，**不代表这些 APK 均已被实机确认闪退**。目前实机测试状态为 unknown，闪退归因为 unconfirmed。

## 2. 核验状态

核验日期：**2026-12-20**

- Buildkite API 查询范围：#21、#24、#26–#32、#37、#39、#40。
- **12/12 个构建均已唯一匹配**：原始文件名为 `app-debug.apk`，且文件大小与记录一致。
- 12 个 Artifact 均处于 `finished` 状态。
- 每条 JSON 均已记录对应 Artifact ID、Job ID、固定 Artifact API 地址及 Buildkite 提供的 SHA-1。
- GitHub 回读检查：**12/12 条 JSON 记录通过**，均包含唯一匹配状态及 Artifact/Job ID。
- Build #21 APK 本体另已提交至 `insurance/Build-021-app-debug.apk`；SHA-256 为 `fcd415780a41675898ecb75ce8c885308f6e01856a999418f6a3287558ac0beb`。对应机器清单为 `insurance/Build-021-manifest.json`。
- Build #21 对应源码 commit 尚未从 Buildkite build 详情确认，当前标记为 pending；不得以本仓库当前 `main` 提交代替。

这里的 SHA-1 是 Buildkite 返回的产物元数据；本次没有下载全部 APK 并在本地重新计算哈希，也没有据此确认 APK 的安装或运行结果。

## 3. 如何查询或下载 APK

1. 在上方表格中找到目标 Buildkite 构建。
2. 打开该构建对应的 `.link.json`，查看其中的 Artifact ID、Job ID 和固定 API 地址。
3. 使用有权限的 Buildkite API token 查询该 Artifact。所需权限至少包括 `read_artifacts`。
4. 下载时通过认证 API 重新获取下载地址，再使用返回的临时签名 URL 下载文件。

**链接说明：**
- JSON 中的固定 Artifact API 地址是查询入口，不是免认证的直接下载链接。
- Buildkite 返回的签名下载 URL 是临时地址，不应作为永久链接保存。
- Buildkite 仍可能按其产物保留策略清理历史 Artifact；GitHub 中的记录本身不能保证源 APK 永久可下载。

## 4. 目录与文件说明

- [`initial-version/`](initial-version/README.md)：初始版本构建记录。
- [`initial-error-versions/`](initial-error-versions/README.md)：初始错误版本归档组的构建记录。
- [`manifest.json`](manifest.json)：供程序读取的完整机器清单。
- [`README.md`](README.md)：本归档目录的使用说明。
- [`TRACEABILITY.md`](TRACEABILITY.md)：文件字段、来源关系和核验规则。

## 5. 来源标识

- 项目：Android AI Access
- GitHub 保险归档仓库：[`ywyh9742/Android-AI-Access`](https://github.com/ywyh9742/Android-AI-Access)；Buildkite 来源 pipeline 仍保留原始 slug 作为历史来源标识
- 分支：`main`
- Buildkite Pipeline slug：`https-github-dot-com-ywyh9742-feiyu-android-agent-runtime-dot-git`
- 原始 APK 文件名：`app-debug.apk`

**归档原则：** 不根据构建编号推断应用版本，不根据分组名称推断闪退，不猜测 Artifact 身份；任何未验证的信息都明确标记为未知。