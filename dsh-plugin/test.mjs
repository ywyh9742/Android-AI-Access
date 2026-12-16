import test from "node:test";
import assert from "node:assert/strict";
import net from "node:net";
import { once } from "node:events";
import { FaarLocalClient } from "./faar-local-client.mjs";

const TEST_TOKEN = "0123456789abcdef0123456789abcdef0123456789abcdef";

test("FAAR command client authenticates and correlates JSON-line responses", async () => {
  const server = net.createServer(socket => {
    let input = "";
    socket.setEncoding("utf8");
    socket.on("data", chunk => {
      input += chunk;
      while (true) {
        const newline = input.indexOf("\n");
        if (newline < 0) break;
        const request = JSON.parse(input.slice(0, newline));
        input = input.slice(newline + 1);
        assert.equal(request.token, TEST_TOKEN);
        socket.write(JSON.stringify({
          ok: true,
          requestId: request.requestId,
          video: true,
          action: request.action,
          snapshot: { services: [] }
        }) + "\n");
      }
    });
  });
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const port = server.address().port;
  const client = new FaarLocalClient({ token: TEST_TOKEN, commandPort: port });
  try {
    client.connectCommands();
    await once(client, "commandConnect");
    const response = await client.status();
    assert.equal(response.ok, true);
    assert.equal(response.video, true);
    const ble = await client.bluetoothSnapshot();
    assert.equal(ble.ok, true);
    assert.equal(ble.action, "bluetoothSnapshot");
  } finally {
    client.close();
    server.close();
  }
});

test("FAAR client surfaces the explicit paired-automation consent gate", async () => {
  const server = net.createServer(socket => {
    let input = "";
    socket.setEncoding("utf8");
    socket.on("data", chunk => {
      input += chunk;
      const newline = input.indexOf("\n");
      if (newline < 0) return;
      const request = JSON.parse(input.slice(0, newline));
      assert.equal(request.action, "tap");
      socket.write(JSON.stringify({
        ok: false,
        error: "user_consent_required",
        message: "Enable paired-client automation in FAAR device settings first.",
        requestId: request.requestId
      }) + "\n");
    });
  });
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const client = new FaarLocalClient({ token: TEST_TOKEN, commandPort: server.address().port });
  try {
    client.connectCommands();
    await once(client, "commandConnect");
    await assert.rejects(client.tap(10, 20), error => {
      assert.equal(error.response.error, "user_consent_required");
      return true;
    });
  } finally {
    client.close();
    server.close();
  }
});

test("FAAR video parser preserves timestamp, flags, and H.264 bytes", async () => {
  const server = net.createServer(socket => {
    let auth = "";
    socket.on("data", chunk => {
      auth += chunk.toString("utf8");
      const newline = auth.indexOf("\n");
      if (newline < 0) return;
      assert.equal(auth.slice(0, newline), TEST_TOKEN);
      const header = Buffer.alloc(16);
    header.writeBigInt64BE(123456n, 0);
    header.writeInt32BE(1, 8);
    header.writeInt32BE(4, 12);
    socket.write(Buffer.concat([header, Buffer.from([0, 0, 0, 1])]));
    });
  });
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const client = new FaarLocalClient({
    token: TEST_TOKEN,
    videoPort: server.address().port
  });
  try {
    const framePromise = once(client, "videoFrame");
    client.connectVideo();
    const [frame] = await framePromise;
    assert.equal(frame.ptsUs, 123456);
    assert.equal(frame.flags, 1);
    assert.deepEqual([...frame.data], [0, 0, 0, 1]);
  } finally {
    client.close();
    server.close();
  }
});


test("FAAR command client bounds outstanding requests", async () => {
  const server = net.createServer(() => {});
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const client = new FaarLocalClient({ token: TEST_TOKEN, commandPort: server.address().port });
  try {
    client.connectCommands();
    await once(client, "commandConnect");
    const pending = Array.from({ length: 32 }, (_, index) => client.command("status", { sequence: index }));
    await assert.rejects(client.command("status"), /Too many pending FAAR commands/);
    client.close();
    const settled = await Promise.allSettled(pending);
    assert.equal(settled.length, 32);
    assert.ok(settled.every(item => item.status === "rejected"));
  } finally {
    client.close();
    server.close();
  }
});

test("FAAR client rejects non-loopback hosts", () => {
  assert.throws(() => new FaarLocalClient({
    token: TEST_TOKEN,
    host: "0.0.0.0"
  }), /loopback/);
});

test("FAAR latest-frame client reads timestamp and JPEG payload", async () => {
  const jpeg = Buffer.from([0xff, 0xd8, 0xff, 0xd9]);
  const server = net.createServer(socket => {
    let auth = "";
    socket.on("data", chunk => {
      auth += chunk.toString("utf8");
      const newline = auth.indexOf("\n");
      if (newline < 0) return;
      assert.equal(auth.slice(0, newline), TEST_TOKEN);
      const header = Buffer.alloc(12);
    header.writeBigInt64BE(1735689600000n, 0);
    header.writeInt32BE(jpeg.length, 8);
    // Deliberately split the header and payload to exercise TCP framing.
    socket.write(header.subarray(0, 5));
    setTimeout(() => socket.write(Buffer.concat([header.subarray(5), jpeg])), 5);
    });
  });
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const client = new FaarLocalClient({
    token: TEST_TOKEN,
    framePort: server.address().port
  });
  try {
    const frame = await client.latestFrame();
    assert.equal(frame.timestampMs, 1735689600000);
    assert.equal(frame.mediaType, "image/jpeg");
    assert.deepEqual(frame.data, jpeg);
  } finally {
    client.close();
    server.close();
  }
});

test("FAAR latest-frame client rejects oversized JPEG declarations", async () => {
  const server = net.createServer(socket => {
    let auth = "";
    socket.on("data", chunk => {
      auth += chunk.toString("utf8");
      const newline = auth.indexOf("\n");
      if (newline < 0) return;
      assert.equal(auth.slice(0, newline), TEST_TOKEN);
      const header = Buffer.alloc(12);
      header.writeBigInt64BE(1n, 0);
      header.writeInt32BE(4 * 1024 * 1024 + 1, 8);
      socket.write(header);
    });
  });
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const client = new FaarLocalClient({ token: TEST_TOKEN, framePort: server.address().port });
  try {
    await assert.rejects(client.latestFrame(), /invalid JPEG size/);
  } finally {
    client.close();
    server.close();
  }
});

test("FAAR latest-frame client rejects an empty frame", async () => {
  const server = net.createServer(socket => {
    let auth = "";
    socket.on("data", chunk => {
      auth += chunk.toString("utf8");
      const newline = auth.indexOf("\n");
      if (newline < 0) return;
      assert.equal(auth.slice(0, newline), TEST_TOKEN);
      const header = Buffer.alloc(12);
    header.writeBigInt64BE(0n, 0);
    header.writeInt32BE(0, 8);
    socket.end(header);
    });
  });
  server.listen(0, "127.0.0.1");
  await once(server, "listening");
  const client = new FaarLocalClient({
    token: TEST_TOKEN,
    framePort: server.address().port
  });
  try {
    await assert.rejects(client.latestFrame(), /no decoded frame/);
  } finally {
    client.close();
    server.close();
  }
});

import { apply as applyPlugin, name as pluginName } from "./index.js";

test("plugin registers model-callable status and touch tools", () => {
  const tools = [];
  const handlers = new Map();
  const ctx = {
    attachments: { saveImage: async () => ({ attachmentId: "sha256:test", mediaType: "image/jpeg", bytes: 10, width: 2, height: 2 }) },
    tools: { register: tool => tools.push(tool) },
    logger: { warn: () => {} },
    emit: () => {},
    on: (event, callback) => handlers.set(event, callback)
  };
  applyPlugin(ctx, {
    token: TEST_TOKEN,
    videoPort: 18765,
    commandPort: 18766,
    commandTimeoutMs: 1000
  });
  assert.equal(pluginName, "dsh-faar-android-runtime");
  assert.deepEqual(tools.map(tool => tool.name).sort(), [
    "faar_bt_analyze_capture",
    "faar_bt_compare_gatt",
    "faar_bt_gatt_inventory",
    "faar_bt_native_snapshot",
    "faar_bt_observation_plan",
    "faar_bt_payload_diff",
    "faar_bt_toolchain_status",
    "faar_look",
    "faar_status",
    "faar_swipe",
    "faar_tap"
  ]);
  handlers.get("dispose")?.();
});
