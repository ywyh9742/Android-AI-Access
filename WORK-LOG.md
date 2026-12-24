- **2026-12-24｜恢复构建备份并建立分类速查导航** — 纠正此前误删普通构建产物上传步骤的问题：保留现有 ARM64 队列和历史 APK 恢复步骤，恢复 Debug APK、SHA-256、BUILD-INFO 与测试报告的 Buildkite Artifact 上传。新增 `index/QUICK-FIND.md` 按任务分类导航，并新增 `fixes/README.md`、`insurance/README.md`、`config/README.md`；同步 `index/README.md` 与 `index/FILE-CATALOG.md` 的入口。未移动或删除现有源码、APK、历史记录；未执行 CI/Android 构建，需后续运行验证 Pipeline。提交：Pipeline `c3e049f4a5f69727395515e80777f55d87901606`；分类导航 `9b6ce79e70ea384a1de9572be47b1bfb65990685`、`71d05fc0bf20ba85745ccff125c18d5b06cbfe55`、`1f51819fd91b2903bf1abedd6877fe87c752a1ac`、`082f583f298e2266c45f7eb77b7591604cba087e`。\n\n- **2026-12-24｜完成 0.2.1–0.2.8 历史 APK 镜像并核验全量仓库归档** — Buildkite #1133 Passed（1m21s），恢复脚本逐包校验 0.2.1–0.2.8 SHA-256 全部通过，并将 8 个 APK、对应 sidecar 及 0.2.1 Git blob SHA 辅助记录提交至 insurance/；远端推送成功，main 从 0332676e 更新至 57f4b208。随后读取 main 递归 Git tree（未截断），确认 0.2.1–0.2.10 共 10 个 APK 与 10 个 SHA-256 sidecar 均真实存在于仓库；十个版本源码快照均已存在。同步修正 manifest、版本索引、逐文件目录和本日志：0.2.1 标记候选包/二进制身份待核验；0.2.2–0.2.8 标记 APK+源码已入库；0.2.9–0.2.10 原归档状态保持。未把 GitHub 大文件警告（约 64.5 MB，超过推荐 50 MB）误判为推送失败；GitHub 已确认 push 成功。未修改 Android 运行代码，未触发新构建或设备测试。

- **2026-12-24｜精简发行索引重复内容** — 将三条版本路线（测试 `0.2.x`、正式 `0.x.0`、实际发行 `x.0.0`）集中写入 `release/INDEX.md`，删除重复的 Build 分类/安装包/源码清单段落，保留 #18 CI 细节、#21 UI 待办及各版本专属追溯记录；增加 Build #14 辅助仓库 APK 原始文件直链。将 `release/README.md` 改为简短入口，不再复制 0.2.3–0.2.6 版本表。验证：索引主表按 Build 编号排序；相关专属记录保留；未删除任何 APK、源码或历史 Release，未改 Android 运行代码、未触发构建。索引提交：`2c6c8bb5c7ad5fca78ce0eaa9d207a0b8050937c`、`697517a2ef2e3e4fa42c7c06f31137e8136bff8b`；README 提交：`03bccf0ecc5f34201c0b66b5606844ecbea6b151`。


- **2026-12-24｜修正历史 APK 镜像下载的 404** — Buildkite #1124 在 ARM64 恢复步骤中成功校验 0.2.1 候选与 0.2.2 APK，随后下载 0.2.3 时收到 HTTP 404；任务在首个 Release APK 下载处停止，未提交任何新 APK，仓库归档状态未改变。通过 GitHub Release API 核对 0.2.3–0.2.8 的实际资产 ID、文件名、大小与 SHA-256，确认资产元数据仍存在；将恢复脚本改为使用稳定的 Release Asset API（`Accept: application/octet-stream`）下载，并保留逐包 SHA-256 校验。脚本提交：`b6d09b69184441fb4086c35e4f04fa11e18811fe`。尚未重跑，下载重定向及后续推送仍待 Buildkite 验证；未修改 APK、源码快照或实测结论。

- **2026-12-24｜按软件版本清理独立构建档案** — 清理无明确软件版本归属的待核验构建记录，以及与 0.2.2 同一源码树重复的旧构建记录；保留 0.2.2 唯一 APK/源码入口、0.2.10 版本记录及必要来源字段。同步版本索引与机器清单；未删除 APK、源码快照或既有 GitHub Releases，未触发 Android 构建/测试。


- **2026-12-24｜清除独立构建档案并统一版本目录** — 将 0.2.1、0.2.7、0.2.8 源码快照目录改为软件版本号；移除无法确认软件版本的旧初始包及其构建元数据；删除独立的 0.2.2/0.2.10 构建归档说明，将必要状态并入版本总表；将 0.2.9 测试记录改为版本记录。重写源码导航、版本索引和机器清单，移除独立历史构建台账。未改 Android 运行代码，未触发构建/测试；保留既有版本 APK 下载入口和有价值的版本测试结论。


- **2026-12-24｜纠正实测记录口径并核验版本索引** — 更新 `release/INDEX.md` 与 `release/TRACEABILITY.md`：明确“未关联摘要≠未实测”，禁止将实测写成“待修缮/维修中”；用户确认已有的历史测试统一标记为已实测，缺少摘要只列为关联待办。纠正 0.2.3–0.2.6、0.2.9、0.2.11、0.2.12 的实测状态表述；将 0.2.12 Build #825 明确标为身份待核验候选，不认定为 0.2.11 或 0.2.12 的正式归档 APK。核对入口规则后仅修改索引/追溯/工作日志，未改 Android 运行代码、APK 或源码。


- **2026-12-24｜恢复版本实测摘要并纠正归档状态** — 更新 `release/INDEX.md`、`release/manifest.json`、`fixes/0.2.3-0.2.6_VERSION_ARCHIVE.md`、`fixes/0.2.9_TEST_RECORD.md` 与 APK 错发事故记录：补入 0.2.4/#166、0.2.5/#237、0.2.6/#428 的用户实测现象；补回 0.2.9 UI 回退和 0.2.10/#790 协议确认后仍跳旧控制中心的实测结论；记录 0.2.11/#819 部分修复及残留问题；明确 #825 身份冲突。0.2.3 已确认实测，不因摘要展示情况标记未测。仅修改归档文档/机器清单，未修改 Android 运行代码、APK 或源码；未运行构建。


- **2026-12-24｜复核并纠正 0.2.1–0.2.12 版本总表** — 重新以当前 main 为准检查 `AI-START-HERE.md`、release 规则、版本索引、manifest、源码导航及版本实测原始记录；发现索引中 0.2.4–0.2.6、0.2.9、0.2.11、0.2.12 仍有旧的“待关联”摘要，且 0.2.2 未区分 Build #70 版本级实测与 #776 唯一归档 APK。已同步修正 `release/INDEX.md` 与 `release/manifest.json`：分别记录 APK/源码归档、用户实测、CI、设备验收及身份待核验；明确 0.2.8 的 #639 实测不等于 #644 独立验收，0.2.10/#790 实机失败，0.2.11/#819 部分修复仍未整包通过，0.2.12/#825 身份冲突。未修改 Android 运行代码、APK 或源码；未触发构建。


- **2026-12-24｜统一用户实测反馈口径并纠正版本归档** — 按用户确认，明确用户实际使用后反馈的内容就是该版本实测结果；用户明确给出的判断按原意记录，不另设推断验收层，不将观察到的问题擅自扩大为整包不通过。修正 0.2.7、0.2.10、0.2.11 的错误验收措辞；将 0.2.12 从有效版本总表移至未确认历史线索，保留其分支与 #825 身份冲突证据。同步更新 `AI-START-HERE.md`、`release/INDEX.md`、`release/README.md`、`release/manifest.json` 和 APK 错发事故记录。manifest JSON 解析与版本分组复核通过；未改 Android 运行代码、APK 或源码，未执行构建/模拟器/实机测试。


- **2026-12-24｜补建 0.2.11 用户实测专页并关联版本索引** — 新增 `fixes/0.2.11_TEST_RECORD.md`，按用户反馈原意记录 Build #819 的部分首页跳转修复及旧协议、旧页面、旧版本信息和旧控制中心残留；区分源码侧版本身份、CI、模拟器、实机和 APK 归档状态。更新 `release/INDEX.md` 与 `index/FILE-CATALOG.md` 建立入口。提交：记录 `8b7801168d3742b7d7b85e91fb9bfec9ef2fdd3b`；索引 `89b4244d3d9b2e6444903a7dc012314aa1e78635`；目录 `2d641764bcf979ada67428e365bcd2f10c613944`。未修改 APK 或 Android 运行代码，未执行构建/模拟器测试。


- **2026-12-24｜补齐版本级实测记录与来源索引** — 新增 `fixes/0.2.10_TEST_RECORD.md`，归纳用户安装 0.2.10 后仍进入旧界面、协议同意后跳旧 `FaarControlCenterActivity` 的实测反馈，并区分 #790 CI、源码身份和未镜像 APK；新增 `fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`，保留源码分支与 #825 页面 commit 冲突、APK 内版本和独立用户实测尚未确认的事实。更新 `release/INDEX.md`、`release/manifest.json`、`release/source-code/README.md`、`index/FILE-CATALOG.md`，将 0.2.10/0.2.11 实测专页和 0.2.12 候选核查链接接入版本导航。0.2.9、0.2.10、0.2.11 APK 原始字节仍无法从当前可用工具直接取回，未伪称已镜像；对应远端 Artifact/来源链接与 SHA 记录保留。未改 Android 运行代码、未改 APK、未执行构建/模拟器/实机测试。提交：0.2.10 记录 `22ffa69f77010435cfbcd43adec5625bcdcd1292`；0.2.12 记录 `6dbae509ae74f84bd8def2675f331b9c753cd075`；索引 `fbeb5dde3e276d93e480f4f9ebcfc3d87cbc1bbb`；manifest `0709a0051a90d20a29a76dc5073c4934afdb32ef`；源码导航 `67476a6636d8b4d500ae53d86fc16e146164e320`；文件目录 `792e4d1997b4f2ca9b054ff405d168a5cc53b544`。


- **2026-12-24｜恢复完整逐文件目录并补齐版本记录入口** — 回读发现 `index/FILE-CATALOG.md` 在前序更新中被截断为局部条目；从 Git 历史提交 `972b8f895fce2b1a90d2cf35a3bc1410ceee9460` 恢复完整 32 KB 文件目录，并补入 0.2.10、0.2.11、0.2.12 实测/候选记录入口。恢复后文件约 33 KB，原有逐文件导航与目录说明保留。未改 APK、Android 运行代码或源码。提交 `385cbbd84dce1c03317e8e20c4cf5967f3e3f237`。


- **2026-12-24｜补齐 0.2.12 候选构建证据并同步索引** — 从历史对话重新取回 Buildkite #825 的准确来源信息：CI Passed（分析桥测试、Android JVM 单测、Lint、Debug APK 组装）；Artifact `app-debug.apk`，约 64.5 MB，页面登记 SHA-256 `4ff3083b3b03bd3292e837975ec6587e7e6ec60c85ee51992d81df349c70a6ab`，摘要尚未独立复算。将 Build #825 页面、CI 检查、APK 文件名/大小/摘要及模拟器/用户实测未知状态补入 `fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`、`release/manifest.json` 和 `release/INDEX.md`。仍因页面 commit 与候选源码 HEAD 冲突，未认定 APK 属于 0.2.12 或 0.2.11。记录提交 `f94b26d14e656357553337dbf1f8023d33ade9c9`；manifest `93d5a8c63bc71852b02a4ebd82b401e3ca656653`；索引 `0c8621d180aded6df652ee40cd69b0a509863525`。未下载 APK 原始字节，未执行实机测试。


- **2026-12-24｜按用户决定移除 0.2.11 与 0.2.12 版本归档** — 从 `release/INDEX.md`、`release/manifest.json`、`release/source-code/README.md`、`index/FILE-CATALOG.md` 移除版本行、候选线索与记录导航；删除 `fixes/0.2.11_TEST_RECORD.md`、`fixes/0.2.12_VERSION_CANDIDATE_RECORD.md`。更新 manifest 版本统计为 10 个已归档版本。远端源码分支和 Buildkite 历史运行未删除。未能通过当前工具下载 Buildkite APK 二进制；0.2.9/0.2.10 尚未镜像。


- **2026-12-24｜建立 0.2.9/0.2.10 GitHub Actions 历史 APK 恢复入口** — 新增 `.github/workflows/archive-recovery.yml` 与 `tools/archive-recovery/recover-0.2.9-0.2.10.sh`，只处理 Buildkite #679（0.2.9）和 #790（0.2.10），下载后分别校验已记录 SHA-256，再将 APK 与校验文件提交至 `insurance/`；不重新编译、不涉及其他历史版本。工作流与脚本提交：`cc5855de7ba5888f3a08b3a24385add0588c4cad`、`c8e0fc65047dd374e422fd2c25db9c47c5e2b804`。尚未触发运行；需要仓库 Actions secret `BUILDKITE_API_TOKEN`（Buildkite `read_artifacts` 权限），运行成功前不标记 APK 已归档。


- **2026-12-24｜建立 ARM64 历史 APK 恢复任务** — 确认 Default cluster 存在 `linux-arm64-small` Hosted Linux ARM64 队列；在 `config/.buildkite/pipeline.yml` 增加仅当 `main` 分支且显式设置 `RECOVER_HISTORICAL_APKS=1` 时运行的恢复步骤，限定 ARM64 队列，并仅向该步骤注入现有 `ARTIFACTS_READ_TOKEN` 与 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN`。新增 `tools/archive-recovery/run-buildkite-recovery.sh`：只下载 #679/0.2.9 与 #790/0.2.10，校验既有 SHA-256，先上传 Buildkite 备份 Artifact，再尝试将 APK/校验文件推入仓库。提交：pipeline `95dc885f88c7fe8a61988d00ef8da48d1c8b2b96`；脚本 `32d5bd3e2b520dda893d78d45b794e8ba9d4fc54`。**尚未运行**；GitHub 写入 Secret 的访问策略/权限仍需由实际任务验证；尚未更新版本索引/manifest，只有在 APK 成功进入仓库后再同步归档台账。


- **2026-12-24｜修正历史 APK 恢复任务的队列隔离** — 根据 Buildkite #1079 页面，失败发生在 `Load Android CI`（0 秒，分配到 `linux-small`/AMD64），恢复步骤尚未启动；该页面不能证明恢复环境变量已传入。将 pipeline 上传/默认队列改为 `linux-arm64-small`，普通 Android validation 显式保留 `linux-small`，并在 `RECOVER_HISTORICAL_APKS=1` 时跳过普通 AMD64 构建，避免恢复任务误触发耗尽额度的队列。先阅读 `AI-START-HERE.md`、工作指南及 `development/android/BUILDING.md`。Pipeline 修复提交：`1033853a668cc4b102cfaae873ca2a9ca403bc0d`。尚未触发或验证新的 Build；0.2.9/0.2.10 APK 尚未恢复归档。


- **2026-12-24｜诊断历史 APK 恢复任务的 Buildkite 401** — 根据 #1083 的首个 Artifact 列表请求返回 HTTP 401，调整 `tools/archive-recovery/run-buildkite-recovery.sh`：下载前先调用无需额外 scope 的 `GET /v2/access-token`，仅输出 Token 描述、scope 与过期信息并验证 `read_artifacts`；随后对 Artifact 列表请求输出 HTTP 状态及错误响应正文，绝不输出凭据或 Authorization header。核对 Buildkite 官方 REST 文档，Artifact 列表路径、Build number 用法及 `read_artifacts` 要求与当前请求一致。脚本提交：`d202d6862fe1b23c1975efc199ea426167c041a5`；诊断输出修正提交：`4d6f2e6ae787f58613c09ae6b6b1cc4702777b01`。尚未重跑；尚未下载或归档 0.2.9/0.2.10 APK，根因待诊断运行结果确认。


- **2026-12-24｜修复历史 APK 下载请求缺少 Buildkite 认证头** — Buildkite #1087 诊断结果：Token preflight HTTP 200，身份为 `APK-Archive-Reader` 且包含 `read_artifacts`；Build #679 Artifact 列表 HTTP 200，说明注入 Secret、Token 身份、权限和列表接口均正常。随后下载请求 HTTP 401，根因是恢复脚本取得 `download_url` 后使用 curl 下载时漏传 `Authorization: Bearer`。已在下载请求加入现有只读 Token，并保留 HTTPS 重定向跟随；curl 默认不会向不同主机转发 Authorization 凭据。修改脚本提交：`f84ade7a0af43482f81eb6523d2b28e2ddf34308`。Buildkite 官方文档确认 Artifact 下载接口要求 `read_artifacts`，返回 302 到临时下载地址。尚未重跑；两个 APK 仍未下载、未归档，需下一次恢复任务验证。


- **2026-12-24｜恢复并归档历史 APK 0.2.9、0.2.10** — Buildkite #1090 Passed（40 秒）；ARM64 恢复步骤成功完成。将 Buildkite #679 的 0.2.9 APK（67,610,240 bytes，SHA-256 `8c03d9d470971b4ea42a235091281dee284f04a125e7db92c69d0a28fe5a7669`）与 #790 的 0.2.10 APK（67,610,244 bytes，SHA-256 `cd4f9d8612628b876135708351364c15ccfbc815912f432afef5314d6e037bb5`）及各自 `.sha256` 校验文件写入 `insurance/`。恢复脚本按预存摘要执行校验；GitHub main 目录已回读确认四个文件存在且大小正确。更新 `release/INDEX.md`、`release/manifest.json`、`index/FILE-CATALOG.md`。未修改 Android 源码；未执行新的模拟器或实机测试；0.2.10 原有 UI 实测问题不变。


- **2026-12-24｜统一版本归档存储位置要求** — 按用户澄清，归档必须实际位于 `ywyh9742/Android-AI-Access` 仓库 Git 文件树中；仅有 GitHub Release 资产、Buildkite/GitHub Actions Artifact、其他仓库文件或外链不算完成。要求每个版本的唯一 APK、SHA-256、对应完整源码快照和测试记录均可从本仓库直接取得；缺项标记“仓库内归档未完成”。同步 `AI-START-HERE.md` 与 `release/INDEX.md`。本次只修订规则，尚未迁移历史二进制；历史版本归档差异仍待按版本逐项补齐，未声称全部完成。提交：规则入口 fff33649d8f3e553cf906af41f13fe6119c7f591；版本索引 536553e72869914904709433ed270e8065ca2576。

- **2026-12-24｜修正私有仓库 Release APK 下载认证** — Buildkite #1130 重跑后仍在 0.2.3 下载阶段收到 HTTP 404。进一步核实仓库 `visibility=private`：之前 Release Asset API 请求未携带 GitHub 凭据，GitHub 对未认证的私有资源返回 404；因此此前仅切换 API 下载地址不足以解决问题。现已在资产下载请求中加入已有 `ANDROID_AI_ACCESS_GITHUB_RELEASE_TOKEN` Bearer 认证及 GitHub API 版本头，未创建新 Token、未更改权限。修复提交：`c3a30b0925db5645c0e08f53f9c0a4143778eb1f`。尚待下一次 Buildkite 运行验证下载、校验及推送；APK 归档状态未改变。
