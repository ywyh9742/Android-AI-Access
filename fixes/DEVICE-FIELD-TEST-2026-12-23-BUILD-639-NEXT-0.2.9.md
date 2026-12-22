# Build #639 实机反馈与 0.2.9 屏幕采集故障整改记录

日期：2026-12-23  
实测对象：Android AI Access 0.2.8 / Build #639（用户实机反馈）  
设备环境：Redmi K80 / Android 16（既有设备环境记录；本次未重新采集设备诊断信息）  
下一目标：0.2.9（待定，以后续源码配置为准）

## 本次实机反馈

- 用户确认：点击屏幕采集入口后，Android 系统屏幕共享授权弹窗正常出现，并已完成授权。
- 授权完成后数秒，应用退出，屏幕采集无法使用。
- 当前尚未取得本次故障的崩溃堆栈、Logcat 或本地诊断报告；尚不能确认是应用未捕获异常、系统终止服务、前台服务启动限制，还是编码器/虚拟屏幕初始化失败。
- 本次反馈只确认“授权成功后应用数秒内退出”；尚未确认应用是否整个进程崩溃、是否仅 Activity 退出，亦未确认是否存在后台服务残留。

## 已核对的 0.2.8 源码路径（线索，不是根因结论）

- `MainActivity.onActivityResult()` 收到授权结果后，将 result code 与授权 Intent 交给 `ProjectionService`，并调用 `startForegroundService()`。
- `ProjectionService.onStartCommand()` 检查运行总开关，调用 `startForeground(..., FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)`，随后调用 `MediaProjectionManager.getMediaProjection()` 并初始化编码器/虚拟屏幕。
- `ProjectionService.startEncoder()` 使用 MediaCodec H.264 编码器、输入 Surface 和 `MediaProjection.createVirtualDisplay()`。
- Manifest 已声明 `FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_MEDIA_PROJECTION`，服务类型为 `mediaProjection`。
- `FaarApplication` 已安装本地未捕获异常处理器；本次尚未读取其生成的诊断报告。
- 当前源码中存在上述启动阶段的异常捕获与清理逻辑，但仅凭静态代码不能解释用户实机退出现象。

## 下一步排查要求

1. 先获取本次崩溃的本地诊断报告或 Logcat，确认异常类型、堆栈、进程退出原因和最后成功执行的启动阶段；遵守用户“不上传诊断数据”的要求，只在本地读取，由用户决定是否粘贴报告。
2. 逐项核验 Android 16 上 MediaProjection 授权结果传递、授权 token 生命周期/单次使用、前台服务启动时机与类型、通知权限及服务启动限制。
3. 检查 MediaCodec 创建/配置/启动、编码 Surface、VirtualDisplay 创建、首帧输出和资源清理；区分主进程崩溃、服务启动失败、系统撤销投影及 Activity 生命周期结束。
4. 根据堆栈定位后再做最小修复，并补充对应单测/诊断状态；不得仅增加宽泛 catch 后宣称修复。
5. 生成下一测试 APK 后，在 Redmi K80 / Android 16 实机完成授权、服务持续运行、首帧生成、预览和 AI 识别闭环验收。

## 当前状态

- **已确认：** 系统授权成功；授权后数秒应用退出；屏幕采集不可用。
- **未确认：** 退出的具体机制、崩溃根因、失败发生于服务启动/MediaProjection/编码器/虚拟屏幕/帧桥哪一阶段。
- **未执行：** 本次 Logcat/诊断报告读取、源码修复、Gradle/CI 构建及修复后实机验证。
- Build #639 的 CI Passed 与 APK Release 记录不代表屏幕采集实机验收通过。
