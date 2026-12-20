# 屏幕接入与视觉回归问题｜2026-12-21

状态：第一阶段代码修复已提交到独立分支；真实设备端到端验证仍未完成。

## 修复登记

本问题拆分为独立 Repair ID，逐项记录改动文件、Commit SHA、验证结果与未完成风险：[`fixes/REPAIR-LEDGER.md`](./REPAIR-LEDGER.md)。后续同一问题的补丁追加到原编号；新问题另建编号。不得只用一条“本轮修复”概括多个修复项。

## 用户反馈

当前版本存在两组明显回归：
1. 页面颜色、整体视觉风格与画面表现严重不符合预期。
2. Android 实际屏幕接入不可用，不能把“界面显示已启动”视为屏幕帧已成功采集或送达客户端。

## 审查基线

- 仓库：`ywyh9742/Android-AI-Access`
- 基线分支：`main`
- 基线提交：`dcbaba7ba6fdd90899cb9dc96d6a018b7c2fdafb`
- 本次工作分支：`fixes/screen-visual-regression-2026-12-21`
- 只读检查了统一入口、工作日志、实现状态、系统地图、Manifest、外观系统、控制中心、主界面、ProjectionService 与 FrameSnapshotBridge。

## 已确认的问题与风险

### A. 视觉系统

- `FaarAppearance.kt` 同时提供 8 套差异很大的视觉家族（瑞士、纸感、终端、玻璃、自然、复古、陶土、OLED），页面又大量通过原生 View 手工拼装。它们共享布局逻辑，却没有形成统一的产品视觉语言，容易出现页面之间材质、颜色、密度不一致。
- 全局 `applyTextContrast` 会遍历页面控件；当文字在采样背景上达不到对比度阈值时，会将文字强制替换为纯黑或纯白。这虽然保护可读性，但会覆盖部分设计色，造成强调色与语义色不连续。
- 当前页面默认样式和系统深浅色还会叠加影响结果。需要按同一套设计 token 统一背景、表面、文字、强调色、状态色、圆角和间距，并逐页核验；不应继续叠加更多风格预设。

### B. 屏幕接入链路

当前源码的预期链路为：

`MainActivity 授权 → ProjectionService 前台服务 → MediaProjection → VirtualDisplay/MediaCodec H.264 → 127.0.0.1:18765`

辅助 JPEG 链路为：

`H.264 解码 → FrameSnapshotBridge/ImageReader → 127.0.0.1:18767`

已确认：
- Manifest 已声明 `FOREGROUND_SERVICE_MEDIA_PROJECTION`，服务类型为 `mediaProjection`。
- 当前实现先启动对应前台服务，再调用 `getMediaProjection`，并注册 `MediaProjection.Callback.onStop`；不能仅凭静态阅读认定此处就是根因。
- `ProjectionService.onStartCommand` 在运行总开关关闭、授权数据缺失、MediaProjection/编码器/端口启动异常时会停止服务；启动异常主要写入本地审计日志。
- `MainActivity.onActivityResult` 在调用 `startForegroundService` 后立即提示“屏幕采集已启动”，并未等待服务确认采集成功。该提示存在确定的状态误报窗口。
- `ProjectionService.isRunning` 只在编码器、视频服务器和辅助桥接初始化后置为 true；启动中、启动失败没有完整反馈给发起页面。
- JPEG 预览依赖 H.264 编码器输出格式、辅助解码器和 ImageReader；它与 H.264 主流是不同链路。辅助 JPEG 失败不应误判 H.264 主流一定失败，反之亦然。

## 修复顺序

1. 先修复屏幕会话状态反馈：区分授权中、启动中、运行中、失败、用户停止/系统撤销；只有服务确认运行后才报告成功，并把失败原因反馈到页面。保留现有授权和安全边界。
2. 分别验证 H.264 主流和 JPEG 最新帧：检查端口监听、配对认证、首帧时间戳、帧尺寸/字节数、帧新鲜度；不能用单一布尔状态代表整条链路。
3. 对照 Android 14+ MediaProjection 约束检查每次会话使用新授权结果、单次创建 VirtualDisplay、前台服务类型和 onStop 资源释放。不得绕过系统授权。
4. 视觉修复采用一套统一、克制的深色科技视觉系统；保留语义状态色和品牌强调色，只对确实不满足对比度的文字做色彩修正。逐页检查控制中心、首页、原生能力、AI 接入、聊天、设置和弹窗。
5. 执行 JVM 单测、Lint、Debug APK 构建；随后在真实 Android 设备验证授权、H.264 连续帧、JPEG 快照、客户端接收与 AI 视觉输入。

## 第一阶段修复进展｜2026-12-21

已在工作分支完成：
- `ProjectionService` 持久化记录启动中、运行中、失败和停止状态；启动失败原因写入本机设置，并保留原有审计日志。JPEG 辅助解码器的初始化/运行时错误也会传回控制中心和实时预览区域。
- `MainActivity` 不再在 `startForegroundService` 返回后立即提示采集成功，而是等待服务状态确认；失败时展示服务返回的原因。状态页分别显示 H.264 服务与 JPEG 解码器状态。
- 视觉系统统一为同一背景、卡片材质、圆角和字体体系；原有 8 个主题入口保留为强调色选择，避免继续切换整套材质/排版语言。
- 更新对应外观回归测试，约束 8 个强调色共享同一视觉家族。

尚未证明屏幕画面已成功送达 DSH：服务“运行中”只代表服务和监听器完成初始化，不等于已经收到 H.264 帧或 JPEG 首帧；JPEG 解码错误已可见，但 H.264 连续帧和 DSH 端消费仍待验证。必须继续做 Redmi K80 / Android 16 实机授权、首帧、连续帧、配对接收验证。

## 当前限制与待验证项

- 本轮没有 Redmi K80/Android 16 实机、ADB logcat 或应用内审计日志可用。
- 没有证据确定 MediaProjection、MediaCodec、loopback socket、配对认证或客户端消费中的哪一环实际失败。
- 未执行 Android 构建、单测、Lint、模拟器或实机测试。
- 因此本文件是缺陷登记与首轮审查，不是“已修复”声明。下一轮应优先取得服务启动失败审计事件及客户端接收端错误，再对运行代码做最小修复。
- 未删除、移动或覆盖任何现有文件、代码、构建产物或历史证据。
