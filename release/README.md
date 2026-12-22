# Release archive

本目录负责版本索引、构建来源追溯和不可变源码快照导航。APK 二进制不放在本目录，统一保存在仓库根目录 insurance/。

- **唯一版本/下载入口：** [release/INDEX.md](INDEX.md)
- **APK 二进制归档：** [insurance/README.md](../insurance/README.md)
- **机器可读追溯清单：** [manifest.json](manifest.json)
- **字段规范：** [TRACEABILITY.md](TRACEABILITY.md)
- **源码快照：** [source-code/README.md](source-code/README.md)

## 目录职责

| 路径 | 内容 |
|---|---|
| initial-version/ | Build #21 原始 Artifact 查询记录 |
| repair-version/ | Build #70 来源记录和修复版本导航 |
| next-version/ | 历史 Build #187 Artifact 查询记录；目录名沿用历史路径，不代表它仍是最新版本 |
| source-code/ | 按构建来源提交保存的不可变 Android 工程快照 |

## 重要区分

- Buildkite Artifact：构建服务中的产物，受登录、权限和保留策略影响。
- GitHub Release asset：公开下载附件；新构建必须使用独立 Build 专属 tag。
- insurance/Build-NNN-app-debug.apk：仓库 Git tree 中的 APK 归档副本。
- release/source-code/：源码快照，不是安装包。

只有 APK 实际进入 Git tree、来源摘要核验通过且 manifest 状态为 archived，才算仓库归档完成。实机安装/启动状态单独记录。
