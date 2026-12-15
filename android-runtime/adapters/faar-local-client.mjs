import net from "node:net";
import { EventEmitter } from "node:events";

/**
 * Minimal Node adapter for FAAR's loopback H.264 and JSON-lines bridge.
 * Keep the token local; never expose these sockets through a public proxy.
 */
export class FaarLocalClient extends EventEmitter {
  constructor({ token, host = "127.0.0.1", videoPort = 18765, commandPort = 18766 }) {
    super();
    if (!token) throw new Error("FAAR pairing token is required");
    this.token = token;
    this.host = host;
    this.videoPort = videoPort;
    this.commandPort = commandPort;
    this.videoSocket = null;
    this.commandSocket = null;
    this.commandBuffer = "";
    this.videoBuffer = Buffer.alloc(0);
    this.pending = [];
    this.nextId = 1;
  }

  connectVideo() {
    if (this.videoSocket) return this.videoSocket;
    const socket = net.createConnection({ host: this.host, port: this.videoPort });
    this.videoSocket = socket;
    socket.on("data", chunk => this.#consumeVideo(chunk));
    socket.on("close", () => { this.videoSocket = null; this.emit("videoClose"); });
    socket.on("error", error => this.emit("error", error));
    socket.on("connect", () => this.emit("videoConnect"));
    return socket;
  }

  connectCommands() {
    if (this.commandSocket) return this.commandSocket;
    const socket = net.createConnection({ host: this.host, port: this.commandPort });
    this.commandSocket = socket;
    socket.setEncoding("utf8");
    socket.on("data", chunk => this.#consumeCommands(chunk));
    socket.on("close", () => {
      this.commandSocket = null;
      for (const item of this.pending.splice(0)) item.reject(new Error("FAAR command bridge closed"));
    });
    socket.on("error", error => this.emit("error", error));
    socket.on("connect", () => this.emit("commandConnect"));
    return socket;
  }

  command(action, fields = {}) {
    if (!this.commandSocket || this.commandSocket.destroyed) {
      return Promise.reject(new Error("Connect to FAAR command bridge first"));
    }
    const id = this.nextId++;
    return new Promise((resolve, reject) => {
      this.pending.push({ id, resolve, reject });
      this.commandSocket.write(JSON.stringify({ token: this.token, action, ...fields, requestId: id }) + "\n");
    });
  }

  status() { return this.command("status"); }
  tap(x, y) { return this.command("tap", { x, y }); }
  swipe(x1, y1, x2, y2, durationMs = 350) {
    return this.command("swipe", { x1, y1, x2, y2, durationMs });
  }

  close() {
    this.videoSocket?.destroy();
    this.commandSocket?.destroy();
    this.videoSocket = null;
    this.commandSocket = null;
  }

  #consumeCommands(chunk) {
    this.commandBuffer += chunk;
    let index;
    while ((index = this.commandBuffer.indexOf("\n")) >= 0) {
      const line = this.commandBuffer.slice(0, index);
      this.commandBuffer = this.commandBuffer.slice(index + 1);
      let response;
      try { response = JSON.parse(line); }
      catch (error) { this.emit("protocolError", error); continue; }
      const requestId = response.requestId;
      const pendingIndex = this.pending.findIndex(item => item.id === requestId);
      if (pendingIndex >= 0) {
        const [item] = this.pending.splice(pendingIndex, 1);
        response.ok ? item.resolve(response) : item.reject(Object.assign(new Error(response.error || "FAAR command failed"), { response }));
      }
      this.emit("command", response);
    }
  }

  #consumeVideo(chunk) {
    this.videoBuffer = Buffer.concat([this.videoBuffer, chunk]);
    while (this.videoBuffer.length >= 16) {
      const ptsUs = Number(this.videoBuffer.readBigInt64BE(0));
      const flags = this.videoBuffer.readInt32BE(8);
      const length = this.videoBuffer.readInt32BE(12);
      if (length < 0 || length > 16 * 1024 * 1024) {
        this.emit("protocolError", new Error("Invalid FAAR video frame length"));
        this.videoSocket?.destroy();
        return;
      }
      if (this.videoBuffer.length < 16 + length) return;
      const data = Buffer.from(this.videoBuffer.subarray(16, 16 + length));
      this.videoBuffer = this.videoBuffer.subarray(16 + length);
      this.emit("videoFrame", { ptsUs, flags, data });
    }
  }
}
