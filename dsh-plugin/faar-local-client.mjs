import net from "node:net";
import { EventEmitter } from "node:events";

const MAX_FRAME_BYTES = 16 * 1024 * 1024;
const MAX_JPEG_BYTES = 4 * 1024 * 1024;
const MAX_COMMAND_LINE = 8192;
const MAX_PENDING_COMMANDS = 32;
const CONNECT_TIMEOUT_MS = 5000;

/**
 * Node-side FAAR transport. Use from the DSH process on the same Android
 * device: FAAR deliberately binds to 127.0.0.1 and is not a LAN service.
 */
export class FaarLocalClient extends EventEmitter {
  constructor({ token, host = "127.0.0.1", videoPort = 18765, commandPort = 18766, framePort = 18767, commandTimeoutMs = 5000 }) {
    super();
    if (typeof token !== "string" || !/^[a-f0-9]{48}$/i.test(token)) throw new Error("A valid 48-character FAAR pairing token is required");
    if (host !== "127.0.0.1" && host !== "::1" && host !== "localhost") {
      throw new Error("FAAR only supports loopback connections");
    }
    this.token = token;
    this.host = host;
    this.videoPort = videoPort;
    this.commandPort = commandPort;
    this.framePort = framePort;
    this.commandTimeoutMs = commandTimeoutMs;
    this.videoSocket = null;
    this.commandSocket = null;
    this.commandBuffer = "";
    this.videoBuffer = Buffer.alloc(0);
    this.pending = new Map();
    this.nextId = 1;
  }

  connectVideo() {
    if (this.videoSocket && !this.videoSocket.destroyed) return this.videoSocket;
    const socket = net.createConnection({ host: this.host, port: this.videoPort });
    this.videoSocket = socket;
    const connectTimer = setTimeout(() => socket.destroy(new Error("FAAR video connection timed out")), CONNECT_TIMEOUT_MS);
    connectTimer.unref?.();
    socket.once("connect", () => clearTimeout(connectTimer));
    socket.once("close", () => clearTimeout(connectTimer));
    socket.on("data", chunk => this.#consumeVideo(chunk));
    socket.on("close", () => {
      if (this.videoSocket === socket) this.videoSocket = null;
      this.videoBuffer = Buffer.alloc(0);
      this.emit("videoClose");
    });
    socket.on("error", error => this.#reportError(error));
    socket.on("connect", () => { socket.write(this.token + "\n"); this.emit("videoConnect"); });
    return socket;
  }

  connectCommands() {
    if (this.commandSocket && !this.commandSocket.destroyed) return this.commandSocket;
    const socket = net.createConnection({ host: this.host, port: this.commandPort });
    this.commandSocket = socket;
    const connectTimer = setTimeout(() => socket.destroy(new Error("FAAR command connection timed out")), CONNECT_TIMEOUT_MS);
    connectTimer.unref?.();
    socket.once("connect", () => clearTimeout(connectTimer));
    socket.once("close", () => clearTimeout(connectTimer));
    socket.setEncoding("utf8");
    socket.on("data", chunk => this.#consumeCommands(chunk));
    socket.on("close", () => {
      if (this.commandSocket === socket) this.commandSocket = null;
      this.commandBuffer = "";
      for (const [id, item] of this.pending) {
        clearTimeout(item.timer);
        item.reject(new Error("FAAR command bridge closed"));
        this.pending.delete(id);
      }
      this.emit("commandClose");
    });
    socket.on("error", error => this.#reportError(error));
    socket.on("connect", () => this.emit("commandConnect"));
    return socket;
  }

  command(action, fields = {}) {
    if (!this.commandSocket || this.commandSocket.destroyed || !this.commandSocket.writable) {
      return Promise.reject(new Error("Connect to FAAR command bridge first"));
    }
    if (this.pending.size >= MAX_PENDING_COMMANDS) {
      return Promise.reject(new Error("Too many pending FAAR commands; wait for existing requests to finish"));
    }
    const id = this.nextId++;
    const payload = JSON.stringify({ ...fields, token: this.token, action, requestId: id });
    if (Buffer.byteLength(payload, "utf8") > MAX_COMMAND_LINE) {
      return Promise.reject(new Error("FAAR command exceeds the protocol limit"));
    }
    return new Promise((resolve, reject) => {
      const timer = setTimeout(() => {
        this.pending.delete(id);
        reject(new Error(`FAAR command timed out: ${action}`));
      }, this.commandTimeoutMs);
      this.pending.set(id, { resolve, reject, timer });
      this.commandSocket.write(payload + "\n", error => {
        if (!error) return;
        const item = this.pending.get(id);
        if (!item) return;
        clearTimeout(item.timer);
        this.pending.delete(id);
        reject(error);
      });
    });
  }

  status() { return this.command("status"); }
  bluetoothSnapshot() { return this.command("bluetoothSnapshot"); }
  tap(x, y) { return this.command("tap", { x, y }); }
  swipe(x1, y1, x2, y2, durationMs = 350) {
    return this.command("swipe", { x1, y1, x2, y2, durationMs });
  }

  latestFrame({ timeoutMs = 2500 } = {}) {
    return new Promise((resolve, reject) => {
      const socket = net.createConnection({ host: this.host, port: this.framePort });
      let buffer = Buffer.alloc(0);
      let expected = null;
      let timestampMs = 0;
      let settled = false;
      const deadline = setTimeout(() => finish(new Error("FAAR frame snapshot timed out")), timeoutMs);
      deadline.unref?.();
      const finish = (error, value) => {
        if (settled) return;
        settled = true;
        clearTimeout(deadline);
        socket.destroy();
        error ? reject(error) : resolve(value);
      };
      socket.setTimeout(timeoutMs, () => finish(new Error("FAAR frame snapshot timed out")));
      socket.on("connect", () => socket.write(this.token + "\n"));
      socket.on("error", error => finish(error));
      socket.on("data", chunk => {
        if (buffer.length + chunk.length > MAX_JPEG_BYTES + 12) {
          finish(new Error("FAAR JPEG frame exceeds the 4 MiB snapshot limit"));
          return;
        }
        buffer = buffer.length ? Buffer.concat([buffer, chunk]) : Buffer.from(chunk);
        if (expected === null && buffer.length >= 12) {
          timestampMs = Number(buffer.readBigInt64BE(0));
          expected = buffer.readInt32BE(8);
          if (expected < 1 || expected > MAX_JPEG_BYTES) {
            finish(new Error("FAAR has no decoded frame yet or returned an invalid JPEG size"));
            return;
          }
        }
        if (expected !== null && buffer.length >= 12 + expected) {
          finish(null, {
            timestampMs,
            data: Buffer.from(buffer.subarray(12, 12 + expected)),
            mediaType: "image/jpeg"
          });
        }
      });
    });
  }

  close() {
    this.videoSocket?.destroy();
    this.commandSocket?.destroy();
    this.videoSocket = null;
    this.commandSocket = null;
    this.commandBuffer = "";
    this.videoBuffer = Buffer.alloc(0);
    for (const [id, item] of this.pending) {
      clearTimeout(item.timer);
      item.reject(new Error("FAAR client closed"));
      this.pending.delete(id);
    }
  }

  #reportError(error) {
    // EventEmitter's special "error" event throws when nobody subscribes.
    if (this.listenerCount("error")) this.emit("error", error);
    else this.emit("transportError", error);
  }

  #consumeCommands(chunk) {
    this.commandBuffer += chunk;
    if (Buffer.byteLength(this.commandBuffer, "utf8") > MAX_COMMAND_LINE * 4) {
      this.commandSocket?.destroy(new Error("FAAR response buffer limit exceeded"));
      return;
    }
    let index;
    while ((index = this.commandBuffer.indexOf("\n")) >= 0) {
      const line = this.commandBuffer.slice(0, index);
      this.commandBuffer = this.commandBuffer.slice(index + 1);
      if (Buffer.byteLength(line, "utf8") > MAX_COMMAND_LINE) {
        this.emit("protocolError", new Error("FAAR response line too large"));
        continue;
      }
      let response;
      try { response = JSON.parse(line); }
      catch (error) { this.emit("protocolError", error); continue; }
      const item = this.pending.get(response.requestId);
      if (item) {
        clearTimeout(item.timer);
        this.pending.delete(response.requestId);
        response.ok ? item.resolve(response) : item.reject(Object.assign(
          new Error(response.error || "FAAR command failed"), { response }
        ));
      }
      this.emit("command", response);
    }
  }

  #consumeVideo(chunk) {
    if (this.videoBuffer.length + chunk.length > MAX_FRAME_BYTES + 16) {
      this.emit("protocolError", new Error("FAAR video buffer limit exceeded"));
      this.videoSocket?.destroy();
      return;
    }
    this.videoBuffer = this.videoBuffer.length
      ? Buffer.concat([this.videoBuffer, chunk])
      : Buffer.from(chunk);
    while (this.videoBuffer.length >= 16) {
      const ptsUs = Number(this.videoBuffer.readBigInt64BE(0));
      const flags = this.videoBuffer.readInt32BE(8);
      const length = this.videoBuffer.readInt32BE(12);
      if (length < 0 || length > MAX_FRAME_BYTES) {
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
