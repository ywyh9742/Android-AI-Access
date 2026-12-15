import { Schema } from "koishi";
import { FaarLocalClient } from "./faar-local-client.mjs";

export const name = "dsh-faar-android-runtime";
export const inject = [];
export const Config = Schema.object({
  token: Schema.string().description("FAAR 面板显示的本机配对密钥").required(),
  videoPort: Schema.number().default(18765),
  commandPort: Schema.number().default(18766),
  commandTimeoutMs: Schema.number().default(5000)
});

export function apply(ctx, config = {}) {
  const token = config.token?.trim();
  if (!token) throw new Error("FAAR 配对密钥未配置");

  const client = new FaarLocalClient({
    token,
    host: "127.0.0.1",
    videoPort: config.videoPort ?? 18765,
    commandPort: config.commandPort ?? 18766,
    commandTimeoutMs: config.commandTimeoutMs ?? 5000
  });

  let connected = false;
  let lastVideoAt = 0;
  let frames = 0;

  client.on("videoConnect", () => {
    connected = true;
    ctx.logger("faar").info("FAAR H.264 视频连接已建立");
  });
  client.on("videoClose", () => {
    connected = false;
    ctx.logger("faar").warn("FAAR 视频连接已断开");
  });
  client.on("videoFrame", frame => {
    frames += 1;
    lastVideoAt = Date.now();
    // Original H.264 access unit; downstream consumers must decode it.
    ctx.emit("faar/video-frame", frame);
  });
  client.on("transportError", error => ctx.logger("faar").warn(error.message));
  client.on("protocolError", error => ctx.logger("faar").warn("FAAR 协议错误：" + error.message));

  const service = {
    client,
    get videoConnected() { return connected; },
    get framesReceived() { return frames; },
    get lastVideoAt() { return lastVideoAt; },
    status: () => client.status(),
    tap: (x, y) => client.tap(x, y),
    swipe: (x1, y1, x2, y2, durationMs) => client.swipe(x1, y1, x2, y2, durationMs),
    connect: () => {
      client.connectCommands();
      client.connectVideo();
    },
    close: () => client.close()
  };

  // Trusted local DSH extensions / model adapters use ctx.faar.
  ctx.faar = service;
  ctx.command("faar.status", "查看 FAAR 安卓运行状态")
    .action(async () => {
      try {
        const status = await service.status();
        return [
          "屏幕采集：" + (status.video ? "运行中" : "未运行"),
          "无障碍：" + (status.accessibility ? "已连接" : "未连接"),
          "H.264 客户端：" + (connected ? "已连接" : "未连接"),
          "已收视频帧：" + frames
        ].join("\n");
      } catch (error) {
        return "FAAR 连接失败：" + error.message;
      }
    });

  ctx.on("ready", () => {
    service.connect();
    ctx.logger("faar").info("FAAR DSH 适配器已启动；等待安卓端本机服务");
  });
  ctx.on("dispose", () => service.close());
}
