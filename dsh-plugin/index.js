import Schema from "@deepseek-ai/schemastery";
import { defineTool } from "@deepseek-ai/dsh-tools";
import { FaarLocalClient } from "./faar-local-client.mjs";

export const name = "dsh-faar-android-runtime";
export const inject = ["tools", "attachments"];

export const Config = Schema.object({
  token: Schema.string().required(),
  videoPort: Schema.number().default(18765),
  commandPort: Schema.number().default(18766),
  framePort: Schema.number().default(18767),
  commandTimeoutMs: Schema.number().default(5000)
});

export function apply(ctx, config) {
  if (!config.token || config.token.length < 20) {
    throw new Error("FAAR pairing token is missing or invalid; set it in cordis.patch.yml");
  }

  const client = new FaarLocalClient({
    token: config.token,
    host: "127.0.0.1",
    videoPort: config.videoPort,
    commandPort: config.commandPort,
    framePort: config.framePort,
    commandTimeoutMs: config.commandTimeoutMs
  });

  let framesReceived = 0;
  let lastFrameAt = 0;
  let lastPtsUs = 0;
  let videoConnected = false;

  client.on("videoConnect", () => { videoConnected = true; });
  client.on("videoClose", () => { videoConnected = false; });
  client.on("videoFrame", frame => {
    framesReceived += 1;
    lastFrameAt = Date.now();
    lastPtsUs = frame.ptsUs;
    // Preserve the original H.264 access unit for downstream video decoders.
    ctx.emit("faar/video-frame", frame);
  });
  client.on("transportError", error => ctx.logger.warn("[FAAR] " + error.message));
  client.on("protocolError", error => ctx.logger.warn("[FAAR] protocol: " + error.message));

  const connect = () => {
    if (!client.commandSocket || client.commandSocket.destroyed) client.connectCommands();
    if (!client.videoSocket || client.videoSocket.destroyed) client.connectVideo();
  };
  connect();
  const reconnectTimer = setInterval(connect, 3000);
  reconnectTimer.unref?.();
  ctx.on("dispose", () => {
    clearInterval(reconnectTimer);
    client.close();
  });

  ctx.tools.register(defineTool({
    name: "faar_status",
    description: "Check FAAR capture, Accessibility, paired-client automation authorization, and live H.264 delivery on this Android device.",
    parameters: {},
    output: {
      schema: {
        type: "object",
        properties: {
          captureRunning: { type: "boolean", required: true },
          accessibilityEnabled: { type: "boolean", required: true },
          automationAllowed: { type: "boolean", required: true },
          videoConnected: { type: "boolean", required: true },
          framesReceived: { type: "number", required: true },
          lastFrameAt: { type: "number", required: true },
          lastPtsUs: { type: "number", required: true }
        },
        additionalProperties: false
      },
      render: (_args, value) => [{
        type: "text",
        text: [
          "FAAR screen capture: " + (value.captureRunning ? "running" : "stopped"),
          "Android Accessibility: " + (value.accessibilityEnabled ? "enabled" : "not connected"),
          "Paired automation: " + (value.automationAllowed ? "enabled" : "disabled (enable in FAAR > Device)"),
          "H.264 stream: " + (value.videoConnected ? "connected" : "disconnected"),
          "H.264 frames received by DSH: " + value.framesReceived,
          "Last frame timestamp (unix ms): " + (value.lastFrameAt || "none"),
          "Last video PTS (µs): " + value.lastPtsUs
        ].join("\n")
      }]
    },
    async execute() {
      const status = await client.status();
      return {
        captureRunning: Boolean(status.video),
        accessibilityEnabled: Boolean(status.accessibility),
        automationAllowed: Boolean(status.automationAllowed),
        videoConnected,
        framesReceived,
        lastFrameAt,
        lastPtsUs
      };
    }
  }));


  ctx.tools.register(defineTool({
    name: "faar_look",
    description: "Inspect the current Android screen. FAAR continuously captures and encodes the real screen as H.264 video; this tool returns the newest decoded frame from that live stream as an image so an image-capable model can visually inspect the current screen before deciding what to do.",
    parameters: {},
    output: {
      schema: {
        type: "object",
        properties: {
          capturedAt: { type: "number", required: true },
          attachment: {
            type: "object",
            required: true,
            properties: {
              attachmentId: { type: "string", required: true },
              mediaType: { type: "string", required: true },
              bytes: { type: "number", required: true },
              width: { type: "number", required: true },
              height: { type: "number", required: true },
              name: { type: "string" }
            },
            additionalProperties: false,
          }
        },
        additionalProperties: false,
      },
      render: (_args, value) => [
        { type: "text", text: "Latest decoded frame from FAAR's live H.264 stream. Captured at " + new Date(value.capturedAt).toISOString() + " (" + value.attachment.width + "×" + value.attachment.height + ")." },
        { type: "image", attachment: value.attachment }
      ]
    },
    async execute(_args, exec) {
      if (exec.signal.aborted) throw exec.signal.reason ?? new Error("FAAR frame request canceled");
      const frame = await client.latestFrame();
      if (exec.signal.aborted) throw exec.signal.reason ?? new Error("FAAR frame request canceled");
      const saved = await ctx.attachments.saveImage({
        data: frame.data,
        mediaType: "image/jpeg",
        name: "FAAR live screen frame"
      });
      return {
        capturedAt: frame.timestampMs,
        attachment: {
          attachmentId: saved.attachmentId,
          mediaType: saved.mediaType,
          bytes: saved.bytes,
          width: saved.width,
          height: saved.height,
          ...(saved.name ? { name: saved.name } : {})
        }
      };
    }
  }));

  ctx.tools.register(defineTool({
    name: "faar_tap",
    description: "Tap the Android screen at physical pixel coordinates. Requires FAAR AccessibilityService and explicit paired-automation authorization in FAAR > Device; otherwise the request is rejected. A successful result confirms gesture dispatch, not the target app response.",
    parameters: {
      x: { type: "number", required: true, description: "Horizontal screen coordinate in physical pixels from the left edge." },
      y: { type: "number", required: true, description: "Vertical screen coordinate in physical pixels from the top edge." }
    },
    output: {
      schema: { type: "string" },
      render: (_args, value) => [{ type: "text", text: value }]
    },
    async execute(args) {
      await client.tap(args.x, args.y);
      return "FAAR tap gesture completed at (" + args.x + ", " + args.y + "). This does not verify the app's semantic response.";
    }
  }));

  ctx.tools.register(defineTool({
    name: "faar_swipe",
    description: "Swipe on the Android screen using FAAR AccessibilityService. Requires explicit paired-automation authorization in FAAR > Device; otherwise the request is rejected.",
    parameters: {
      x1: { type: "number", required: true, description: "Start horizontal coordinate in physical pixels." },
      y1: { type: "number", required: true, description: "Start vertical coordinate in physical pixels." },
      x2: { type: "number", required: true, description: "End horizontal coordinate in physical pixels." },
      y2: { type: "number", required: true, description: "End vertical coordinate in physical pixels." },
      durationMs: { type: "number", description: "Gesture duration in milliseconds; Android clamps to 80–2000 ms." }
    },
    output: {
      schema: { type: "string" },
      render: (_args, value) => [{ type: "text", text: value }]
    },
    async execute(args) {
      await client.swipe(args.x1, args.y1, args.x2, args.y2, args.durationMs ?? 350);
      return "FAAR swipe gesture dispatched. The target app's semantic response is not verified.";
    }
  }));
}
