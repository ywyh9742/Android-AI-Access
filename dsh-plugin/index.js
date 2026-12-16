import { spawn } from 'node:child_process'
import { promises as fs } from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { PNG } from 'pngjs'
import { analyzePayloadSamples, compareGattSnapshots, normalizeGattSnapshot, proposeGattObservations } from './bluetooth/research-engine.js'
import { analyzeBluetoothCapture, bluetoothToolchainStatus } from './bluetooth/toolchain.js'

const ADB = process.env.FAAR_ADB || 'adb'
const FFMPEG = process.env.FAAR_FFMPEG || 'ffmpeg'
const MAX_OUTPUT = 24 * 1024 * 1024

function run(command, args, options = {}) {
  const { timeoutMs = 12000, signal, maxBytes = MAX_OUTPUT } = options
  return new Promise((resolve, reject) => {
    let settled = false
    let timer
    const stdout = []
    const stderr = []
    let total = 0
    const child = spawn(command, args, { stdio: ['ignore', 'pipe', 'pipe'] })

    const finish = (error, value) => {
      if (settled) return
      settled = true
      if (timer) clearTimeout(timer)
      signal?.removeEventListener('abort', abort)
      if (error) reject(error)
      else resolve(value)
    }
    const abort = () => {
      child.kill('SIGKILL')
      finish(signal.reason instanceof Error ? signal.reason : new Error('Operation cancelled.'))
    }

    if (signal?.aborted) return abort()
    signal?.addEventListener('abort', abort, { once: true })
    timer = setTimeout(() => {
      child.kill('SIGKILL')
      finish(new Error(`Command timed out after ${timeoutMs} ms.`))
    }, timeoutMs)

    child.stdout.on('data', chunk => {
      total += chunk.length
      if (total > maxBytes) {
        child.kill('SIGKILL')
        finish(new Error('Command output exceeded the safety limit.'))
      } else stdout.push(chunk)
    })
    child.stderr.on('data', chunk => {
      if (Buffer.concat(stderr).length < 65536) stderr.push(chunk)
    })
    child.on('error', error => finish(new Error(`Cannot start ${command}: ${error.message}`)))
    child.on('close', code => {
      if (settled) return
      const out = Buffer.concat(stdout)
      const err = Buffer.concat(stderr).toString('utf8').trim()
      if (code !== 0) finish(new Error(err || `${command} exited with code ${code}.`))
      else finish(null, out)
    })
  })
}

async function adb(args, options = {}) {
  return run(ADB, args, options)
}

const MAX_ATTACHMENT_PIXELS = 3_800_000
const MAX_ATTACHMENT_DIMENSION = 8192
const MAX_ATTACHMENT_BYTES = 3.5 * 1024 * 1024

function encodeRgbPng(decoded, width, height) {
  const source = decoded.data
  const rgb = Buffer.allocUnsafe(width * height * 3)
  const scaleX = decoded.width / width
  const scaleY = decoded.height / height

  for (let y = 0; y < height; y += 1) {
    const sourceY = (y + 0.5) * scaleY - 0.5
    const y0 = Math.max(0, Math.floor(sourceY))
    const y1 = Math.min(decoded.height - 1, y0 + 1)
    const fy = Math.max(0, sourceY - y0)
    for (let x = 0; x < width; x += 1) {
      const sourceX = (x + 0.5) * scaleX - 0.5
      const x0 = Math.max(0, Math.floor(sourceX))
      const x1 = Math.min(decoded.width - 1, x0 + 1)
      const fx = Math.max(0, sourceX - x0)
      const offsets = [
        (y0 * decoded.width + x0) * 4,
        (y0 * decoded.width + x1) * 4,
        (y1 * decoded.width + x0) * 4,
        (y1 * decoded.width + x1) * 4,
      ]
      const weights = [(1 - fx) * (1 - fy), fx * (1 - fy), (1 - fx) * fy, fx * fy]
      const target = (y * width + x) * 3
      for (let channel = 0; channel < 3; channel += 1) {
        let value = 0
        for (let sample = 0; sample < 4; sample += 1) {
          const offset = offsets[sample]
          value += source[offset + channel] * (source[offset + 3] / 255) * weights[sample]
        }
        rgb[target + channel] = Math.max(0, Math.min(255, Math.round(value)))
      }
    }
  }

  return PNG.sync.write(
    { width, height, data: rgb },
    { inputColorType: 2, colorType: 2, deflateLevel: 9 },
  )
}

function attachmentPng(data) {
  const source = Buffer.from(data)
  if (source.length < 24 || source.subarray(0, 8).toString('hex') !== '89504e470d0a1a0a') {
    throw new Error('Screenshot is not a valid PNG stream.')
  }
  const sourceWidth = source.readUInt32BE(16)
  const sourceHeight = source.readUInt32BE(20)
  if (!sourceWidth || !sourceHeight || sourceWidth > 12000 || sourceHeight > 12000 || sourceWidth * sourceHeight > 16 * 1024 * 1024) {
    throw new Error(`Screenshot dimensions exceed the safe image limit (${sourceWidth}×${sourceHeight}).`)
  }

  const decoded = PNG.sync.read(source)
  let scale = Math.min(
    1,
    Math.sqrt(MAX_ATTACHMENT_PIXELS / (decoded.width * decoded.height)),
    MAX_ATTACHMENT_DIMENSION / Math.max(decoded.width, decoded.height),
  )

  for (let attempt = 0; attempt < 8; attempt += 1) {
    const width = Math.max(1, Math.floor(decoded.width * scale))
    const height = Math.max(1, Math.floor(decoded.height * scale))
    const png = encodeRgbPng(decoded, width, height)
    if (png.length <= MAX_ATTACHMENT_BYTES && width * height <= MAX_ATTACHMENT_PIXELS
      && Math.max(width, height) <= MAX_ATTACHMENT_DIMENSION) {
      if (png[25] !== 2) throw new Error('Screenshot encoder did not produce an RGB PNG.')
      return png
    }
    const byteScale = Math.sqrt(MAX_ATTACHMENT_BYTES / png.length) * 0.9
    scale *= Math.min(0.85, byteScale)
  }

  throw new Error('Could not prepare a PNG screenshot within DSH attachment limits.')
}

function parseDevices(text) {
  return text.split(/\r?\n/)
    .slice(1)
    .map(line => line.trim())
    .filter(Boolean)
    .map(line => {
      const [serial, state, ...details] = line.split(/\s+/)
      const model = details.find(part => part.startsWith('model:'))?.slice(6)
      return { serial, state, ...(model ? { model } : {}) }
    })
}

async function getDevice(signal) {
  const raw = await adb(['devices', '-l'], { signal, timeoutMs: 8000 })
  const devices = parseDevices(raw.toString('utf8')).filter(device => device.state === 'device')
  const preferred = process.env.FAAR_DEVICE_SERIAL
  if (preferred) {
    const found = devices.find(device => device.serial === preferred)
    if (!found) throw new Error(`Configured device "${preferred}" is not online. Run faar_device_status and check adb devices.`)
    return found
  }
  if (devices.length === 0) throw new Error('No authorized Android device is connected. Pair Android Wireless debugging with adb, then run faar_device_status.')
  if (devices.length > 1) throw new Error('More than one Android device is connected. Set FAAR_DEVICE_SERIAL to the intended device serial.')
  return devices[0]
}

async function screenSize(serial, signal) {
  const raw = await adb(['-s', serial, 'shell', 'wm', 'size'], { signal, timeoutMs: 8000 })
  const matches = [...raw.toString('utf8').matchAll(/(?:Physical|Override) size:\s*(\d+)x(\d+)/g)]
  if (!matches.length) return undefined
  const last = matches[matches.length - 1]
  return { width: Number(last[1]), height: Number(last[2]) }
}

function objectOutput(properties, required = []) {
  return { type: 'object', properties, required, additionalProperties: false }
}

const textOutput = {
  schema: { type: 'string' },
  render: (_args, value) => [{ type: 'text', text: value }],
}

const statusOutput = objectOutput({
  adbAvailable: { type: 'boolean' },
  adbVersion: { type: 'string' },
  devices: {
    type: 'array',
    items: objectOutput({
      serial: { type: 'string' },
      state: { type: 'string' },
      model: { type: 'string' },
    }, ['serial', 'state']),
  },
  selectedSerial: { type: 'string' },
  inputEnabled: { type: 'boolean' },
  message: { type: 'string' },
}, ['adbAvailable', 'devices', 'inputEnabled', 'message'])

const actionOutput = objectOutput({
  ok: { type: 'boolean' },
  serial: { type: 'string' },
  message: { type: 'string' },
}, ['ok', 'message'])

function assertInputEnabled(unlocked) {
  if (!unlocked) {
    throw new Error('Touch control is locked. Set FAAR_ALLOW_INPUT=1 in the DSH environment only after you intentionally enable device control.')
  }
}

function assertCoordinate(value, limit, name) {
  if (!Number.isInteger(value) || value < 0 || value >= limit) {
    throw new Error(`${name} must be an integer from 0 to ${limit - 1}.`)
  }
}

export const name = 'feiyu-android-agent-runtime'
export const inject = ['tools', 'attachments', 'agents']

export function apply(ctx) {
  const disposers = []
  let inputUnlocked = process.env.FAAR_ALLOW_INPUT === '1'
  let autopilot = null
  let autopilotSequence = 0
  const watchStatePath = path.join(os.tmpdir(), 'dsh-faar-watch.json')
  const workerPath = fileURLToPath(new URL('./watch-worker.js', import.meta.url))
  const register = tool => disposers.push(ctx.tools.register(tool))
  register({
    name: 'faar_bt_toolchain_status',
    description: 'Detect specialist Bluetooth reverse-engineering tools available on the DSH host. Always run this before AI protocol interpretation so specialist parsers are used first.',
    parameters: objectOutput({}, []),
    output: textOutput,
    async execute() { return JSON.stringify(await bluetoothToolchainStatus(run), null, 2) },
  })

  register({
    name: 'faar_bt_analyze_capture',
    description: 'Run specialist reverse-engineering software FIRST (rardex, then optional tshark) on a user-provided local Bluetooth capture. Returns parser reports for AI to interpret afterward. Offline and read-only; does not connect to or modify devices.',
    parameters: objectOutput({ capturePath: { type: 'string', minLength: 1, maxLength: 4096 } }, ['capturePath']),
    output: textOutput,
    async execute(args) { return JSON.stringify(await analyzeBluetoothCapture(args.capturePath, run), null, 2) },
  })

  const gattSnapshotSchema = objectOutput({
    device: objectOutput({
      name: { type: 'string' }, address: { type: 'string' }, manufacturer: { type: 'string' },
      model: { type: 'string' }, firmwareVersion: { type: 'string' },
    }),
    services: {
      type: 'array',
      items: objectOutput({
        uuid: { type: 'string' },
        characteristics: {
          type: 'array',
          items: objectOutput({
            uuid: { type: 'string' },
            properties: { type: 'array', items: { type: 'string', enum: ['read','write','writeWithoutResponse','notify','indicate','authenticatedSignedWrites','broadcast','extendedProperties'] } },
            valueHex: { type: 'string' },
            descriptors: { type: 'array', items: objectOutput({ uuid: { type: 'string' } }, ['uuid']) },
          }, ['uuid']),
        },
      }, ['uuid','characteristics']),
    },
  }, ['services'])

  register({
    name: 'faar_bt_gatt_inventory',
    description: 'Analyze an imported Bluetooth GATT inventory. Classifies advertised read/write/notify/indicate properties and custom UUIDs; does not connect to or modify a device.',
    parameters: objectOutput({ snapshot: gattSnapshotSchema }, ['snapshot']),
    output: textOutput,
    async execute(args) { return JSON.stringify(normalizeGattSnapshot(args.snapshot), null, 2) },
  })

  register({
    name: 'faar_bt_compare_gatt',
    description: 'Compare two imported GATT inventories and report added, removed, or changed characteristics. Differences are evidence, not proof of hidden functionality.',
    parameters: objectOutput({ before: gattSnapshotSchema, after: gattSnapshotSchema }, ['before','after']),
    output: textOutput,
    async execute(args) { return JSON.stringify(compareGattSnapshots(args.before, args.after), null, 2) },
  })

  register({
    name: 'faar_bt_payload_diff',
    description: 'Analyze 2–32 captured hexadecimal Bluetooth payloads and highlight differing byte offsets without guessing their meaning. Offline analysis only.',
    parameters: objectOutput({ samples: { type: 'array', minItems: 2, maxItems: 32, items: { type: 'string' } } }, ['samples']),
    output: textOutput,
    async execute(args) { return JSON.stringify(analyzePayloadSamples(args.samples), null, 2) },
  })

  register({
    name: 'faar_bt_observation_plan',
    description: 'Create a conservative read/notify observation plan from an imported GATT inventory. Writable characteristics are flagged for manual review; no writes or device operations are performed.',
    parameters: objectOutput({ snapshot: gattSnapshotSchema }, ['snapshot']),
    output: textOutput,
    async execute(args) { return JSON.stringify(proposeGattObservations(args.snapshot), null, 2) },
  })


  async function isObserverProcess(state) {
    if (!Number.isInteger(state?.pid) || state.pid <= 1 || !state.directory) return false
    try {
      process.kill(state.pid, 0)
      const commandLine = (await fs.readFile(`/proc/${state.pid}/cmdline`)).toString().split('\0')
      return commandLine.includes(workerPath) &&
        commandLine.includes(state.directory) &&
        commandLine.includes(watchStatePath)
    } catch {
      return false
    }
  }

  register({
    name: 'faar_device_status',
    description: 'Check whether ADB is available, list authorized Android devices, and report whether FAAR touch control is unlocked. Does not change the device.',
    parameters: objectOutput({}),
    output: {
      schema: statusOutput,
      render: (_args, value) => [{ type: 'text', text: JSON.stringify(value, null, 2) }],
    },
    async execute(_args, exec) {
      let version = ''
      let devices = []
      try {
        version = (await adb(['version'], { signal: exec.signal, timeoutMs: 6000 })).toString('utf8').trim().split(/\r?\n/)[0] || 'ADB available'
        devices = parseDevices((await adb(['devices', '-l'], { signal: exec.signal, timeoutMs: 8000 })).toString('utf8'))
        const online = devices.filter(device => device.state === 'device')
        const selectedSerial = process.env.FAAR_DEVICE_SERIAL || (online.length === 1 ? online[0].serial : '')
        return {
          adbAvailable: true,
          adbVersion: version,
          devices,
          ...(selectedSerial ? { selectedSerial } : {}),
          inputEnabled: inputUnlocked,
          message: online.length
            ? 'ADB is ready. Use faar_capture_screen to inspect the current display.'
            : 'ADB is installed, but no authorized device is online. Pair Android Wireless debugging first.',
        }
      } catch (error) {
        return {
          adbAvailable: false,
          devices,
          inputEnabled: process.env.FAAR_ALLOW_INPUT === '1',
          message: error.message,
        }
      }
    },
  })

  register({
    name: 'faar_connect',
    description: 'Connect to an Android device that has already been paired through Android Wireless debugging. Supply the device connect host and port, not the separate pairing port. This changes only the ADB connection.',
    parameters: objectOutput({
      endpoint: { type: 'string', description: 'Android Wireless debugging device endpoint, such as 127.0.0.1:37123 or 192.168.1.20:37123.' },
    }, ['endpoint']),
    output: {
      schema: objectOutput({ ok: { type: 'boolean' }, message: { type: 'string' } }, ['ok', 'message']),
      render: (_args, value) => [{ type: 'text', text: value.message }],
    },
    async execute(args, exec) {
      if (!/^(?:\[[0-9a-fA-F:]+\]|[a-zA-Z0-9.-]+):\d{1,5}$/.test(args.endpoint)) {
        throw new Error('Invalid endpoint. Use host:port from Android Wireless debugging.')
      }
      const port = Number(args.endpoint.slice(args.endpoint.lastIndexOf(':') + 1))
      if (port < 1 || port > 65535) throw new Error('Port must be between 1 and 65535.')
      const message = (await adb(['connect', args.endpoint], { signal: exec.signal, timeoutMs: 10000 })).toString('utf8').trim()
      return { ok: /connected to|already connected to/i.test(message), message: message || 'ADB connect completed.' }
    },
  })

  register({
    name: 'faar_full_diagnostic',
    description: 'Run a read-only engineering diagnostic across DSH attachment normalization, actual returned media metadata, ADB availability, device authorization, screenshot capture, PNG decoding and limits. Does not unlock touch or send device input. Reports unsupported routes explicitly.',
    parameters: objectOutput({}),
    output: {
      schema: { type: 'string' },
      render: (_args, value) => [{ type: 'text', text: value }],
    },
    async execute(_args, exec) {
      const checks = []
      const add = (name, status, detail) => checks.push({ name, status, detail })
      add('runtime_node', Number(process.versions.node.split('.')[0]) >= 18 ? 'PASS' : 'FAIL', { version: process.versions.node, platform: process.platform, arch: process.arch })
      add('runtime_memory', Number.isFinite(os.totalmem()) && os.totalmem() > 0 ? 'PASS' : 'WARN', { totalBytes: os.totalmem(), freeBytes: os.freemem(), heapLimitBytes: Number(process.resourceUsage?.().maxRSS || 0) * 1024 })
      add('png_decoder', typeof PNG.sync?.read === 'function' && typeof PNG.sync?.write === 'function' ? 'PASS' : 'FAIL', 'PNG decoder/encoder exports are available.')
      try {
        const version = (await run(FFMPEG, ['-version'], { signal: exec.signal, timeoutMs: 5000, maxBytes: 65536 })).toString('utf8').split(/\r?\n/)[0]
        add('ffmpeg_binary', 'PASS', version || 'FFmpeg available')
      } catch (error) { add('ffmpeg_binary', 'WARN', error.message) }
      try {
        await fs.access(workerPath)
        add('observer_worker_file', 'PASS', workerPath)
      } catch (error) { add('observer_worker_file', 'FAIL', error.message) }
      try {
        const probe = path.join(os.tmpdir(), `faar-diagnostic-${process.pid}-${Date.now()}.tmp`)
        await fs.writeFile(probe, 'ok', { flag: 'wx', mode: 0o600 })
        const value = await fs.readFile(probe, 'utf8')
        await fs.unlink(probe)
        add('temporary_storage', value === 'ok' ? 'PASS' : 'FAIL', { directory: os.tmpdir(), roundTrip: value === 'ok' })
      } catch (error) { add('temporary_storage', 'FAIL', error.message) }
      add('touch_environment', process.env.FAAR_ALLOW_INPUT === '1' ? 'WARN' : 'PASS', process.env.FAAR_ALLOW_INPUT === '1' ? 'Environment variable pre-unlocks touch input; review this intentional configuration.' : 'Touch is not pre-unlocked by environment.')
      add('device_selection', process.env.FAAR_DEVICE_SERIAL ? 'PASS' : 'WARN', process.env.FAAR_DEVICE_SERIAL ? 'A preferred device serial is configured.' : 'No preferred serial is configured; multiple online devices will be rejected safely.')
      let device
      try {
        const version = (await adb(['version'], { signal: exec.signal, timeoutMs: 6000 })).toString('utf8').trim().split(/\r?\n/)[0]
        add('adb_binary', 'PASS', version)
      } catch (error) {
        add('adb_binary', 'FAIL', error.message)
      }
      try {
        device = await getDevice(exec.signal)
        add('adb_authorized_device', 'PASS', { serial: device.serial, model: device.model || null })
      } catch (error) {
        add('adb_authorized_device', 'FAIL', error.message)
      }
      if (device) {
        try {
          const raw = await adb(['-s', device.serial, 'exec-out', 'screencap', '-p'], { signal: exec.signal, timeoutMs: 15000, maxBytes: 24 * 1024 * 1024 })
          if (raw.length < 24 || raw.subarray(0, 8).toString('hex') !== '89504e470d0a1a0a') throw new Error('ADB returned data without a valid PNG signature.')
          const width = raw.readUInt32BE(16)
          const height = raw.readUInt32BE(20)
          if (!width || !height || width > 12000 || height > 12000 || width * height > 16 * 1024 * 1024) throw new Error('Screenshot dimensions exceed source safety limits.')
          add('adb_screenshot_capture', 'PASS', { width, height, bytes: raw.length })
          try {
            const clean = attachmentPng(raw)
            const [stored] = await ctx.attachments.saveImages([{
              data: new Uint8Array(clean), mediaType: 'image/png', name: 'faar-diagnostic.png',
            }])
            if (!stored || typeof stored.mediaType !== 'string' || !stored.mediaType) throw new Error('saveImages returned no actual mediaType.')
            const pngCompatible = stored.mediaType.toLowerCase() === 'image/png'
            add('dsh_saveImages_normalization', pngCompatible ? 'PASS' : 'WARN', {
              requestedMediaType: 'image/png',
              actualMediaType: stored.mediaType,
              bytes: stored.bytes,
              width: stored.width,
              height: stored.height,
              pngToolImageCompatible: pngCompatible,
            })
          } catch (error) {
            add('dsh_saveImages_normalization', 'FAIL', error.message)
          }
        } catch (error) {
          add('adb_screenshot_capture', 'FAIL', error.message)
        }
      } else {
        add('adb_screenshot_capture', 'SKIP', 'No authorized ADB device; screenshot route was not attempted.')
        add('dsh_saveImages_normalization', 'SKIP', 'Requires a real screenshot input.')
      }
      add('dsha_entity_screen_api', 'UNAVAILABLE', 'No verified public DSH/DSHA entity-screen API is wired into this plugin build. No endpoint is guessed or called.')
      add('mediaProjection_route', 'NOT_IMPLEMENTED', 'This plugin does not request Android MediaProjection permission; no permission or capture bypass is attempted.')
      add('adb_policy_boundary', 'ENFORCED', 'If Android/DSHA returns POLICY_BLOCKED, this build reports it and does not attempt a bypass.')
      add('touch_control', 'LOCKED', 'Diagnostic is read-only; it does not unlock touch input or invoke tap/swipe.')
      const failed = checks.filter(item => item.status === 'FAIL').length
      const warnings = checks.filter(item => item.status === 'WARN').length
      const summary = {
        version: '0.8.0',
        mode: 'read-only',
        passed: checks.filter(item => item.status === 'PASS').length,
        failed,
        warnings,
        checks,
        interpretation: failed ? 'One or more executable checks failed. Resolve the listed failure before relying on screen capture.' : warnings ? 'Core checks ran with warnings. Inspect actual media metadata and unsupported routes before use.' : 'All executable checks passed. This does not prove unattended gameplay or real-time video performance.'
      }
      return JSON.stringify(summary, null, 2)
    },
  })

  register({
    name: 'faar_capture_screen',
    description: 'Capture the connected Android device screen and attach a bounded RGB PNG that remains PNG through DSH attachment normalization for image inspection. Read-only; does not send input.',
    parameters: objectOutput({}),
    output: {
      schema: objectOutput({
        serial: { type: 'string' },
        attachment: objectOutput({
          attachmentId: { type: 'string' },
          mediaType: { type: 'string' },
          bytes: { type: 'integer' },
          width: { type: 'integer' },
          height: { type: 'integer' },
          name: { type: 'string' },
          originalDimensions: objectOutput({
            width: { type: 'integer' },
            height: { type: 'integer' },
          }, ['width', 'height']),
        }, ['attachmentId', 'mediaType', 'bytes', 'width', 'height']),
        message: { type: 'string' },
      }, ['serial', 'attachment', 'message']),
      render: (_args, value) => [
        { type: 'image', attachment: value.attachment },
        { type: 'text', text: value.message },
      ],
    },
    async execute(_args, exec) {
      const device = await getDevice(exec.signal)
      const png = await adb(['-s', device.serial, 'exec-out', 'screencap', '-p'], {
        signal: exec.signal,
        timeoutMs: 15000,
        maxBytes: 24 * 1024 * 1024,
      })
      if (png.length < 24 || png.subarray(0, 8).toString('hex') !== '89504e470d0a1a0a') {
        throw new Error('The device did not return a valid PNG screenshot.')
      }
      const originalWidth = png.readUInt32BE(16)
      const originalHeight = png.readUInt32BE(20)
      if (!originalWidth || !originalHeight || originalWidth > 12000 || originalHeight > 12000) throw new Error('Screenshot dimensions are invalid.')
      const cleanPng = attachmentPng(png)
      const [attachment] = await ctx.attachments.saveImages([{
        data: new Uint8Array(cleanPng),
        mediaType: 'image/png',
        name: 'faar-screen.png',
      }])
      if (!attachment || typeof attachment.mediaType !== 'string' || attachment.mediaType.toLowerCase() !== 'image/png') {
        throw new Error(`DSH attachment storage returned an incompatible media type: ${attachment?.mediaType ?? 'missing'}; expected image/png.`)
      }
      if (!Number.isInteger(attachment.width) || !Number.isInteger(attachment.height) || attachment.width < 1 || attachment.height < 1) {
        throw new Error('DSH attachment storage returned invalid image dimensions.')
      }
      return {
        serial: device.serial,
        attachment,
        message: `Captured ${originalWidth}×${originalHeight} screen from ${device.serial}; attached a ${attachment.width}×${attachment.height} RGB PNG for inspection.`,
      }
    },
  })

  register({
    name: 'faar_video_analyze',
    description: 'Record a short real Android screen video with ADB screenrecord, extract timestamped frames locally with FFmpeg, and attach those frames in chronological order for the DSH vision model. This is video-sourced temporal observation, not native MP4 model input or a zero-latency live stream.',
    parameters: objectOutput({
      durationSeconds: { type: 'integer', description: 'Video segment length, 2–10 seconds. Default 4.' },
      fps: { type: 'integer', description: 'Frames sampled from the recorded video per second, 1–4. Default 2.' },
      maxFrames: { type: 'integer', description: 'Maximum timestamped frames attached to the vision model, 2–12. Default 8.' },
    }),
    output: {
      schema: objectOutput({
        serial: { type: 'string' },
        durationSeconds: { type: 'integer' },
        fps: { type: 'integer' },
        videoBytes: { type: 'integer' },
        frames: { type: 'array', items: objectOutput({
          attachment: objectOutput({ attachmentId: { type: 'string' }, mediaType: { type: 'string' }, bytes: { type: 'integer' }, width: { type: 'integer' }, height: { type: 'integer' }, name: { type: 'string' } }, ['attachmentId', 'mediaType', 'bytes', 'width', 'height']),
          timestampSeconds: { type: 'number' },
        }) },
        message: { type: 'string' },
      }, ['serial', 'durationSeconds', 'fps', 'videoBytes', 'frames', 'message']),
      render: (_args, value) => [...value.frames.map((frame, index) => ({ type: 'image', attachment: frame.attachment, caption: `Video frame ${index + 1} at ${frame.timestampSeconds.toFixed(2)} s` })), { type: 'text', text: value.message }],
    },
    async execute(args, exec) {
      const durationSeconds = args.durationSeconds ?? 4
      const fps = args.fps ?? 2
      const maxFrames = args.maxFrames ?? 8
      if (!Number.isInteger(durationSeconds) || durationSeconds < 2 || durationSeconds > 10) throw new Error('durationSeconds must be between 2 and 10.')
      if (!Number.isInteger(fps) || fps < 1 || fps > 4) throw new Error('fps must be between 1 and 4.')
      if (!Number.isInteger(maxFrames) || maxFrames < 2 || maxFrames > 12) throw new Error('maxFrames must be between 2 and 12.')
      if (fps * durationSeconds > maxFrames) throw new Error('fps × durationSeconds must not exceed maxFrames; lower fps or duration, or raise maxFrames.')
      const device = await getDevice(exec.signal)
      const directory = await fs.mkdtemp(path.join(os.tmpdir(), 'faar-video-'))
      const remotePath = `/sdcard/faar-${process.pid}-${Date.now()}.mp4`
      const videoPath = path.join(directory, 'screen.mp4')
      const framePattern = path.join(directory, 'frame-%03d.png')
      try {
        await adb(['-s', device.serial, 'shell', 'screenrecord', '--time-limit', String(durationSeconds), '--bit-rate', '4000000', remotePath], {
          signal: exec.signal, timeoutMs: (durationSeconds + 20) * 1000, maxBytes: 1024 * 1024,
        })
        await adb(['-s', device.serial, 'pull', remotePath, videoPath], {
          signal: exec.signal, timeoutMs: 15000, maxBytes: 1024 * 1024,
        })
        const stat = await fs.stat(videoPath)
        if (!stat.isFile() || stat.size < 12 || stat.size > 64 * 1024 * 1024) throw new Error('Recorded MP4 is empty or exceeds the 64 MiB safety limit.')
        const header = await fs.readFile(videoPath)
        if (header.subarray(4, 8).toString('ascii') !== 'ftyp') throw new Error('Android screenrecord did not produce a valid MP4 container.')
        await run(FFMPEG, [
          '-hide_banner', '-loglevel', 'error', '-i', videoPath,
          '-vf', `fps=${fps},scale=1280:1280:force_original_aspect_ratio=decrease`,
          '-frames:v', String(maxFrames), '-vsync', '0', framePattern,
        ], { signal: exec.signal, timeoutMs: 20000, maxBytes: 1024 * 1024 })
        const names = (await fs.readdir(directory)).filter(name => /^frame-\d{3}\.png$/.test(name)).sort()
        if (names.length < 2 || names.length > maxFrames) throw new Error(`FFmpeg extracted ${names.length} frame(s); expected 2–${maxFrames}.`)
        const images = []
        for (let i = 0; i < names.length; i += 1) {
          const raw = await fs.readFile(path.join(directory, names[i]))
          const clean = attachmentPng(raw)
          images.push({ data: new Uint8Array(clean), mediaType: 'image/png', name: `faar-video-${String(i + 1).padStart(2, '0')}.png` })
        }
        const attachments = await ctx.attachments.saveImages(images)
        if (!Array.isArray(attachments) || attachments.length !== images.length) throw new Error(`Attachment storage returned ${attachments?.length ?? 0} attachment(s) for ${images.length} video frame(s).`)
        const incompatible = attachments.find(item => !item || typeof item.mediaType !== 'string' || item.mediaType.toLowerCase() !== 'image/png')
        if (incompatible) throw new Error(`DSH attachment storage returned incompatible video-frame media type: ${incompatible?.mediaType ?? 'missing'}; expected image/png.`)
        const frames = attachments.map((attachment, index) => ({ attachment, timestampSeconds: index / fps }))
        return {
          serial: device.serial, durationSeconds, fps, videoBytes: stat.size, frames,
          message: `Recorded a ${durationSeconds}-second MP4 screen segment from ${device.serial} (${stat.size} bytes), then attached ${frames.length} timestamped frames at ${fps} fps in chronological order. The model is seeing frames extracted from an actual video, not a native video attachment. Use the sequence to infer motion and screen changes before choosing one bounded action.`,
        }
      } finally {
        await adb(['-s', device.serial, 'shell', 'rm', '-f', remotePath], { timeoutMs: 5000, maxBytes: 65536 }).catch(() => {})
        await fs.rm(directory, { recursive: true, force: true }).catch(() => {})
      }
    },
  })

  register({
    name: 'faar_watch_start',
    description: 'Start a detached background screen observer. It captures Android screenshots continuously, keeps a bounded rolling frame buffer, and survives the current tool call. Use faar_watch_analyze to send recent frames to the vision model.',
    parameters: objectOutput({
      intervalMs: { type: 'integer', description: 'Capture interval in milliseconds, 500–5000. Default 1000.' },
      bufferFrames: { type: 'integer', description: 'Maximum rolling frame count, 3–30. Default 12.' },
    }),
    output: {
      schema: objectOutput({ ok: { type: 'boolean' }, pid: { type: 'integer' }, serial: { type: 'string' }, intervalMs: { type: 'integer' }, bufferFrames: { type: 'integer' }, message: { type: 'string' } }, ['ok', 'pid', 'serial', 'intervalMs', 'bufferFrames', 'message']),
      render: (_args, value) => [{ type: 'text', text: value.message }],
    },
    async execute(args, exec) {
      const intervalMs = args.intervalMs ?? 1000
      const bufferFrames = args.bufferFrames ?? 12
      if (!Number.isInteger(intervalMs) || intervalMs < 500 || intervalMs > 5000) throw new Error('intervalMs must be between 500 and 5000.')
      if (!Number.isInteger(bufferFrames) || bufferFrames < 3 || bufferFrames > 30) throw new Error('bufferFrames must be between 3 and 30.')
      const device = await getDevice(exec.signal)
      let previous
      try { previous = JSON.parse(await fs.readFile(watchStatePath, 'utf8')) } catch {}
      if (await isObserverProcess(previous)) {
        throw new Error('A FAAR background observer is already running. Call faar_watch_status or faar_watch_stop first.')
      }
      const directory = await fs.mkdtemp(path.join(os.tmpdir(), 'faar-watch-'))
      let state = { serial: device.serial, directory, intervalMs, bufferFrames, startedAt: new Date().toISOString(), status: 'starting', frames: 0 }
      await fs.writeFile(watchStatePath, JSON.stringify(state))
      const child = spawn(process.execPath, [workerPath, ADB, device.serial, String(intervalMs), String(bufferFrames), directory, watchStatePath], { detached: true, stdio: 'ignore', env: process.env })
      try {
        await new Promise((resolve, reject) => {
          child.once('spawn', resolve)
          child.once('error', reject)
        })
      } catch (error) {
        state.status = 'error'
        state.error = error.message
        await fs.writeFile(watchStatePath, JSON.stringify(state))
        throw new Error(`Could not start the background observer: ${error.message}`)
      }
      if (!Number.isInteger(child.pid)) throw new Error('Background observer started without a valid process ID.')
      let latest = {}
      try { latest = JSON.parse(await fs.readFile(watchStatePath, 'utf8')) } catch {}
      state = { ...latest, serial: device.serial, directory, intervalMs, bufferFrames, pid: child.pid }
      await fs.writeFile(watchStatePath, JSON.stringify(state))
      child.unref()
      return { ok: true, pid: child.pid, serial: device.serial, intervalMs, bufferFrames, message: `Background screen observer started (PID ${child.pid}). Capturing ${device.serial} every ${intervalMs} ms; rolling buffer holds up to ${bufferFrames} frames. Call faar_watch_analyze to inspect recent frames.` }
    },
  })

  register({
    name: 'faar_watch_status',
    description: 'Inspect the detached background observer: running state, captured frame count, latest frame time, and recent capture error.',
    parameters: objectOutput({}),
    output: {
      schema: objectOutput({ running: { type: 'boolean' }, status: { type: 'string' }, pid: { type: 'integer' }, serial: { type: 'string' }, frames: { type: 'integer' }, intervalMs: { type: 'integer' }, latestFrame: { type: 'string' }, error: { type: 'string' }, message: { type: 'string' } }, ['running', 'status', 'frames', 'message']),
      render: (_args, value) => [{ type: 'text', text: value.message }],
    },
    async execute() {
      let state
      try { state = JSON.parse(await fs.readFile(watchStatePath, 'utf8')) } catch { return { running: false, status: 'stopped', frames: 0, message: 'No background observer session exists.' } }
      const running = await isObserverProcess(state)
      let names = []
      try { names = (await fs.readdir(state.directory)).filter(name => name.endsWith('.png')).sort() } catch {}
      const latestFrame = names.at(-1) || ''
      return { running, status: running ? (state.status || 'running') : (state.status === 'error' ? 'error' : 'stopped'), ...(state.pid ? { pid: state.pid } : {}), ...(state.serial ? { serial: state.serial } : {}), frames: names.length, ...(state.intervalMs ? { intervalMs: state.intervalMs } : {}), ...(latestFrame ? { latestFrame } : {}), ...(state.error ? { error: state.error } : {}), message: `Observer ${running ? 'running' : 'stopped'}; ${names.length} frame(s) buffered.${state.error ? ' Last error: ' + state.error : ''}` }
    },
  })

  register({
    name: 'faar_watch_analyze',
    description: 'Attach the newest buffered screenshots in chronological order so the vision model can recognize screen contents and compare changes over time.',
    parameters: objectOutput({ count: { type: 'integer', description: 'Number of newest frames to attach, 1–12. Default 6.' } }),
    output: {
      schema: objectOutput({
        serial: { type: 'string' },
        frames: { type: 'array', items: objectOutput({
          attachment: objectOutput({ attachmentId: { type: 'string' }, mediaType: { type: 'string' }, bytes: { type: 'integer' }, width: { type: 'integer' }, height: { type: 'integer' }, name: { type: 'string' }, originalDimensions: objectOutput({ width: { type: 'integer' }, height: { type: 'integer' } }, ['width', 'height']) }, ['attachmentId', 'mediaType', 'bytes', 'width', 'height']),
          capturedAt: { type: 'string' },
        }) },
        message: { type: 'string' },
      }, ['serial', 'frames', 'message']),
      render: (_args, value) => [...value.frames.map((frame, index) => ({ type: 'image', attachment: frame.attachment, caption: `Frame ${index + 1} — ${frame.capturedAt}` })), { type: 'text', text: value.message }],
    },
    async execute(args) {
      const count = args.count ?? 6
      if (!Number.isInteger(count) || count < 1 || count > 12) throw new Error('count must be between 1 and 12.')
      let state
      try { state = JSON.parse(await fs.readFile(watchStatePath, 'utf8')) } catch { throw new Error('No observer session found. Call faar_watch_start first.') }
      if (typeof state.directory !== 'string' || typeof state.serial !== 'string') throw new Error('Observer state is incomplete. Stop it and start a new observer session.')
      const names = (await fs.readdir(state.directory)).filter(name => name.endsWith('.png')).sort().slice(-count)
      if (!names.length) throw new Error('The observer has not captured a frame yet. Wait a moment and check faar_watch_status.')
      const images = []
      for (const name of names) {
        const data = await fs.readFile(path.join(state.directory, name))
        if (data.length >= 24 && data.subarray(0, 8).toString('hex') === '89504e470d0a1a0a') images.push({ data: new Uint8Array(attachmentPng(data)), mediaType: 'image/png', name })
      }
      if (!images.length) throw new Error('No valid PNG frames are available.')
      if (images.length > count) throw new Error('Observer frame selection exceeded the requested limit.')
      const attachments = await ctx.attachments.saveImages(images)
      if (!Array.isArray(attachments) || attachments.length !== images.length) {
        throw new Error(`Attachment storage returned ${attachments?.length ?? 0} attachment(s) for ${images.length} frame(s).`)
      }
      const incompatible = attachments.find(item => !item || typeof item.mediaType !== 'string' || item.mediaType.toLowerCase() !== 'image/png')
      if (incompatible) throw new Error(`DSH attachment storage returned incompatible frame media type: ${incompatible?.mediaType ?? 'missing'}; expected image/png.`)
      const frames = attachments.map((attachment, index) => ({ attachment, capturedAt: images[index].name.replace(/^frame-/, '').replace(/-\d+\.png$/, '') }))
      return { serial: state.serial, frames, message: `Attached ${frames.length} recent frames from ${state.serial} in chronological order. Interpret the sequence, identify the current screen state and changes, then choose a bounded next action. This is sampled screen observation, not a full-frame-rate video stream.` }
    },
  })

  register({
    name: 'faar_watch_stop',
    description: 'Stop the detached background screen observer. Keeps its last buffered frames available for analysis until a new session starts.',
    parameters: objectOutput({}),
    output: {
      schema: objectOutput({ ok: { type: 'boolean' }, message: { type: 'string' } }, ['ok', 'message']),
      render: (_args, value) => [{ type: 'text', text: value.message }],
    },
    async execute() {
      let state
      try { state = JSON.parse(await fs.readFile(watchStatePath, 'utf8')) } catch { return { ok: true, message: 'No observer session is active.' } }
      const running = await isObserverProcess(state)
      if (running) {
        try { process.kill(state.pid, 'SIGTERM') } catch {}
        state.status = 'stopping'
      } else {
        state.status = 'stopped'
      }
      await fs.writeFile(watchStatePath, JSON.stringify(state))
      return { ok: true, message: running ? 'Stop signal sent. Buffered frames are retained for analysis.' : 'No matching observer process is running; buffered frames are retained.' }
    },
  })


  const autopilotOutput = objectOutput({
    active: { type: 'boolean' },
    iterations: { type: 'integer' },
    maxIterations: { type: 'integer' },
    intervalMs: { type: 'integer' },
    controlBackend: { type: 'string', enum: ['auto', 'dsha', 'adb'] },
    message: { type: 'string' },
  }, ['active', 'iterations', 'maxIterations', 'intervalMs', 'controlBackend', 'message'])

  async function stopObserverWorker() {
    try {
      const state = JSON.parse(await fs.readFile(watchStatePath, 'utf8'))
      if (await isObserverProcess(state)) {
        try { process.kill(state.pid, 'SIGTERM') } catch {}
        state.status = 'stopping'
        await fs.writeFile(watchStatePath, JSON.stringify(state))
      }
    } catch {}
  }

  async function autopilotLoop(state) {
    const dshaPrompt = [
      'You are controlling the physical Android display through the existing DSH Android computer-use integration.',
      'On cycle 1 only, call mcp__dsha-android__android_control using its registered schema to begin a bounded phone-control task; do not repeat begin on later cycles.',
      'In each cycle call mcp__dsha-android__android_screenshot and inspect the returned image. Use mcp__dsha-android__android_get_state or mcp__dsha-android__android_node when semantic state is useful.',
      'Perform at most one small, reversible action per cycle using mcp__dsha-android__android_click or mcp__dsha-android__android_swipe and their registered schemas. Do not use dsh-tool-vscreen: this workflow owns the physical main display.',
      'If the screen is unclear, the device is disconnected, a permission dialog appears, or the next action could purchase, delete, send, publish, change account/security settings, or otherwise cause an irreversible effect, do not act; explain and stop.',
      'Never guess coordinates. Use only coordinates grounded in the latest screenshot or semantic node data. After an action, take a fresh screenshot before deciding again.',
      'On the final cycle, or immediately before stopping, call mcp__dsha-android__android_control using its registered schema to finish the phone-control task.',
    ].join(' ')
    const adbPrompt = [
      'You are controlling the Android device through FAAR autonomous mode.',
      'At the start of each cycle, call faar_video_analyze with durationSeconds 4, fps 2, and maxFrames 8. This records a real MP4 screen segment and supplies timestamped frames extracted from that video. Inspect the complete sequence before deciding.',
      'If the screen is unclear, the device is disconnected, a permission dialog appears, or the next action could purchase, delete, send, publish, change account/security settings, or otherwise cause an irreversible effect, do not act; explain and stop by calling faar_autopilot_stop.',
      'Before the first FAAR tap or swipe, call faar_input_unlock. Otherwise perform at most one small, reversible tap or swipe based only on the newest video-derived frame. After acting, record and analyze a new video segment before another action.',
      'If no useful action is needed, report the current state and wait for the next cycle. Never guess coordinates.',
    ].join(' ')
    const autoPrompt = [
      'Prefer the FAAR ADB video route: call faar_video_analyze for a 4-second MP4 segment at 2 fps, inspect the timestamped extracted frames, unlock FAAR input before the first action, and use only FAAR tap/swipe tools. This is video-sourced temporal observation, not native MP4 model input.',
      'If FAAR video capture is unavailable because ADB or FFmpeg is missing, fall back to the existing DSH Android tools: begin the phone-control task on cycle 1 with mcp__dsha-android__android_control, inspect with mcp__dsha-android__android_screenshot, optionally use mcp__dsha-android__android_get_state or mcp__dsha-android__android_node, take at most one reversible action, and finish the task on the final cycle with mcp__dsha-android__android_control. Do not mix backends within a cycle.',
      'Control only the physical main display. Do not use dsh-tool-vscreen. Follow the selected route’s safety rules and never guess coordinates.',
      'If a route becomes unavailable after selection, stop and report the problem instead of switching control routes mid-session.',
    ].join(' ')
    const prompt = state.controlBackend === 'dsha' ? dshaPrompt : state.controlBackend === 'adb' ? adbPrompt : autoPrompt
    try {
      while (state.active && state.iterations < state.maxIterations) {
        await state.agent.whenIdle()
        if (!state.active) break
        state.iterations += 1
        state.agent.followup({
          content: [{ type: 'text', text: prompt + ` Cycle ${state.iterations} of ${state.maxIterations}. Continue only while autonomous mode remains active.` }],
          source: { kind: 'user' },
        })
        await state.agent.whenIdle()
        if (!state.active) break
        await new Promise(resolve => setTimeout(resolve, state.intervalMs))
      }
      if (state.active && state.iterations >= state.maxIterations) state.reason = 'iteration-limit'
    } catch (error) {
      state.reason = error?.message || String(error)
    } finally {
      state.active = false
      if (state.controlBackend !== 'adb') {
        try {
          await state.agent.whenIdle()
          state.agent.followup({
            content: [{ type: 'text', text: 'The FAAR autonomous session has ended. If you began a DSHA phone-control task, call mcp__dsha-android__android_control with its registered schema to finish it. Do not perform any further game actions; only close any active control task and report completion.' }],
            source: { kind: 'user' },
          })
          await state.agent.whenIdle()
        } catch {}
      }
      if (autopilot === state) {
        await stopObserverWorker()
        inputUnlocked = false
        autopilot = null
      }
    }
  }

  register({
    name: 'faar_autopilot_start',
    description: 'Start a bounded autonomous Android control loop on the current DSH agent. Prefers FAAR video-derived ADB observation, with an optional DSH Android screenshot fallback. Repeatedly wakes the same AI agent for at most one reversible action per cycle. Stop with faar_autopilot_stop.',
    parameters: objectOutput({
      intervalMs: { type: 'integer', description: 'Pause between AI cycles, 3000–30000 ms. Default 6000.' },
      maxIterations: { type: 'integer', description: 'Hard limit on AI cycles, 1–120. Default 20.' },
      controlBackend: { type: 'string', enum: ['auto', 'dsha', 'adb'], description: 'auto prefers FAAR video-derived ADB route and falls back to existing dsha-computer-use-android tools if ADB or FFmpeg is unavailable; dsha uses the existing DSH Android screenshot tools only; adb uses FAAR video-derived ADB backend. Default auto.' },
    }),
    output: { schema: autopilotOutput, render: (_args, value) => [{ type: 'text', text: value.message }] },
    async execute(args) {
      if (autopilot) throw new Error('Autopilot is already active or stopping. Call faar_autopilot_status or wait for shutdown to finish.')
      const agent = ctx.agents.currentInitiator()
      if (!agent) throw new Error('Autopilot must be started by the active DSH agent; no initiating agent was found.')
      const intervalMs = args.intervalMs ?? 6000
      const maxIterations = args.maxIterations ?? 20
      const controlBackend = args.controlBackend ?? 'auto'
      if (!['auto', 'dsha', 'adb'].includes(controlBackend)) throw new Error('controlBackend must be auto, dsha, or adb.')
      if (!Number.isInteger(intervalMs) || intervalMs < 3000 || intervalMs > 30000) throw new Error('intervalMs must be between 3000 and 30000.')
      if (!Number.isInteger(maxIterations) || maxIterations < 1 || maxIterations > 120) throw new Error('maxIterations must be between 1 and 120.')
      const state = { id: ++autopilotSequence, agent, active: true, iterations: 0, maxIterations, intervalMs, controlBackend, startedAt: new Date().toISOString() }
      autopilot = state
      inputUnlocked = controlBackend === 'adb'
      void autopilotLoop(state)
      return { active: true, iterations: 0, maxIterations, intervalMs, controlBackend, message: controlBackend === 'dsha'
        ? `Autopilot enabled with the existing DSH Android backend. FAAR ADB input remains locked. The same DSH agent will run up to ${maxIterations} cycles; stop with faar_autopilot_stop.`
        : `Autopilot enabled with ${controlBackend} backend. ${controlBackend === 'adb' ? 'FAAR touch input is unlocked.' : 'Existing DSH Android tools are preferred when available.'} The same DSH agent will run up to ${maxIterations} cycles, with ${intervalMs} ms between cycles. Stop with faar_autopilot_stop.` }
    },
  })

  register({
    name: 'faar_autopilot_status',
    description: 'Report whether autonomous Android control is active and how many AI cycles have been started.',
    parameters: objectOutput({}),
    output: { schema: autopilotOutput, render: (_args, value) => [{ type: 'text', text: value.message }] },
    async execute() {
      const state = autopilot
      return {
        active: Boolean(state?.active),
        iterations: state?.iterations ?? 0,
        maxIterations: state?.maxIterations ?? 0,
        intervalMs: state?.intervalMs ?? 0,
        controlBackend: state?.controlBackend ?? 'auto',
        message: state?.active
          ? `Autopilot active: cycle ${state.iterations}/${state.maxIterations}; backend ${state.controlBackend}; interval ${state.intervalMs} ms.`
          : 'Autopilot is stopped and touch input is locked.',
      }
    },
  })

  register({
    name: 'faar_autopilot_stop',
    description: 'Stop FAAR autonomous scheduling and lock FAAR ADB tap/swipe input. When using the separate DSHA MCP backend, an already-running Agent turn may finish its current response; FAAR cannot revoke that other plugin’s tool permissions.',
    parameters: objectOutput({}),
    output: { schema: objectOutput({ active: { type: 'boolean' }, inputLocked: { type: 'boolean' }, message: { type: 'string' } }, ['active', 'inputLocked', 'message']), render: (_args, value) => [{ type: 'text', text: value.message }] },
    async execute() {
      const backend = autopilot?.controlBackend ?? 'adb'
      if (autopilot) {
        autopilot.active = false
        autopilot.reason = 'user-stop'
      }
      inputUnlocked = false
      await stopObserverWorker()
      const message = backend === 'dsha' || backend === 'auto'
        ? 'Stop accepted. No further autonomous cycles will be scheduled and FAAR ADB input is locked. The separate DSHA Android tools are not governed by FAAR’s input lock; an already-running Agent turn may finish before the session finalizer closes its phone-control task.'
        : 'Stop accepted. No further autonomous cycles will be scheduled, and FAAR ADB tap/swipe input is locked immediately. The current model response may finish, but FAAR tap/swipe calls are blocked.'
      return { active: false, inputLocked: true, message }
    },
  })

  register({
    name: 'faar_input_unlock',
    description: 'Unlock touch input for this DSH plugin process after the user explicitly requests device control. The unlock is not persisted across plugin restarts.',
    parameters: objectOutput({}),
    output: { schema: objectOutput({ unlocked: { type: 'boolean' }, message: { type: 'string' } }, ['unlocked', 'message']), render: (_args, value) => [{ type: 'text', text: value.message }] },
    async execute() { inputUnlocked = true; return { unlocked: true, message: 'Touch input unlocked for this DSH process. Use fresh analyzed frames and bounded coordinates; call faar_input_lock when finished.' } },
  })

  register({
    name: 'faar_input_lock',
    description: 'Immediately lock all FAAR touch input for this DSH plugin process.',
    parameters: objectOutput({}),
    output: { schema: objectOutput({ unlocked: { type: 'boolean' }, message: { type: 'string' } }, ['unlocked', 'message']), render: (_args, value) => [{ type: 'text', text: value.message }] },
    async execute() { inputUnlocked = false; return { unlocked: false, message: 'Touch input is locked.' } },
  })

  register({
    name: 'faar_tap',
    description: 'Tap one pixel coordinate on the connected Android screen. Requires an explicit faar_input_unlock call or FAAR_ALLOW_INPUT=1. Always inspect a fresh screenshot first and derive coordinates from that exact frame.',
    parameters: objectOutput({
      x: { type: 'integer', description: 'Horizontal pixel coordinate from the latest screenshot.' },
      y: { type: 'integer', description: 'Vertical pixel coordinate from the latest screenshot.' },
    }, ['x', 'y']),
    output: {
      schema: actionOutput,
      render: (_args, value) => [{ type: 'text', text: value.message }],
    },
    async execute(args, exec) {
      assertInputEnabled(inputUnlocked)
      const device = await getDevice(exec.signal)
      const size = await screenSize(device.serial, exec.signal)
      if (!size) throw new Error('Could not read screen dimensions; refusing coordinate input.')
      assertCoordinate(args.x, size.width, 'x')
      assertCoordinate(args.y, size.height, 'y')
      assertInputEnabled(inputUnlocked)
      await adb(['-s', device.serial, 'shell', 'input', 'tap', String(args.x), String(args.y)], {
        signal: exec.signal,
        timeoutMs: 8000,
      })
      return { ok: true, serial: device.serial, message: `Tapped (${args.x}, ${args.y}) on ${device.serial}.` }
    },
  })

  register({
    name: 'faar_swipe',
    description: 'Perform one bounded Android swipe gesture. Requires FAAR_ALLOW_INPUT=1. Always inspect a fresh screenshot first; keep gestures short and never guess coordinates.',
    parameters: objectOutput({
      x1: { type: 'integer', description: 'Start horizontal pixel coordinate.' },
      y1: { type: 'integer', description: 'Start vertical pixel coordinate.' },
      x2: { type: 'integer', description: 'End horizontal pixel coordinate.' },
      y2: { type: 'integer', description: 'End vertical pixel coordinate.' },
      durationMs: { type: 'integer', description: 'Gesture duration, 100–5000 milliseconds.' },
    }, ['x1', 'y1', 'x2', 'y2', 'durationMs']),
    output: {
      schema: actionOutput,
      render: (_args, value) => [{ type: 'text', text: value.message }],
    },
    async execute(args, exec) {
      assertInputEnabled(inputUnlocked)
      if (args.durationMs < 100 || args.durationMs > 5000) throw new Error('durationMs must be between 100 and 5000.')
      const device = await getDevice(exec.signal)
      const size = await screenSize(device.serial, exec.signal)
      if (!size) throw new Error('Could not read screen dimensions; refusing coordinate input.')
      assertCoordinate(args.x1, size.width, 'x1')
      assertCoordinate(args.x2, size.width, 'x2')
      assertCoordinate(args.y1, size.height, 'y1')
      assertCoordinate(args.y2, size.height, 'y2')
      assertInputEnabled(inputUnlocked)
      await adb(['-s', device.serial, 'shell', 'input', 'swipe', String(args.x1), String(args.y1), String(args.x2), String(args.y2), String(args.durationMs)], {
        signal: exec.signal,
        timeoutMs: 9000,
      })
      return { ok: true, serial: device.serial, message: `Swiped from (${args.x1}, ${args.y1}) to (${args.x2}, ${args.y2}) over ${args.durationMs} ms.` }
    },
  })

  return () => {
    if (autopilot) autopilot.active = false
    autopilot = null
    inputUnlocked = false
    void stopObserverWorker()
    for (const dispose of disposers.reverse()) dispose()
  }
}
