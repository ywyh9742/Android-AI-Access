import { spawn } from 'node:child_process'

const ADB = process.env.SKYPILOT_ADB || 'adb'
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
  const preferred = process.env.SKYPILOT_DEVICE_SERIAL
  if (preferred) {
    const found = devices.find(device => device.serial === preferred)
    if (!found) throw new Error(`Configured device "${preferred}" is not online. Run skypilot_device_status and check adb devices.`)
    return found
  }
  if (devices.length === 0) throw new Error('No authorized Android device is connected. Pair Android Wireless debugging with adb, then run skypilot_device_status.')
  if (devices.length > 1) throw new Error('More than one Android device is connected. Set SKYPILOT_DEVICE_SERIAL to the intended device serial.')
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

function assertInputEnabled() {
  if (process.env.SKYPILOT_ALLOW_INPUT !== '1') {
    throw new Error('Touch control is locked. Set SKYPILOT_ALLOW_INPUT=1 in the DSH environment only after you intentionally enable device control.')
  }
}

function assertCoordinate(value, limit, name) {
  if (!Number.isInteger(value) || value < 0 || value >= limit) {
    throw new Error(`${name} must be an integer from 0 to ${limit - 1}.`)
  }
}

export const name = 'dsh-skypilot'
export const inject = ['tools', 'attachments']

export function apply(ctx) {
  const disposers = []
  const register = tool => disposers.push(ctx.tools.register(tool))

  register({
    name: 'skypilot_device_status',
    description: 'Check whether ADB is available, list authorized Android devices, and report whether SkyPilot touch control is unlocked. Does not change the device.',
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
        const selectedSerial = process.env.SKYPILOT_DEVICE_SERIAL || (online.length === 1 ? online[0].serial : '')
        return {
          adbAvailable: true,
          adbVersion: version,
          devices,
          ...(selectedSerial ? { selectedSerial } : {}),
          inputEnabled: process.env.SKYPILOT_ALLOW_INPUT === '1',
          message: online.length
            ? 'ADB is ready. Use skypilot_capture_screen to inspect the current display.'
            : 'ADB is installed, but no authorized device is online. Pair Android Wireless debugging first.',
        }
      } catch (error) {
        return {
          adbAvailable: false,
          devices,
          inputEnabled: process.env.SKYPILOT_ALLOW_INPUT === '1',
          message: error.message,
        }
      }
    },
  })

  register({
    name: 'skypilot_connect',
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
    name: 'skypilot_capture_screen',
    description: 'Capture the connected Android device screen and attach the image through DSH storage so a vision-capable model can inspect the actual frame. DSH may normalize the stored attachment format. Read-only; does not send input.',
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
      const width = png.readUInt32BE(16)
      const height = png.readUInt32BE(20)
      if (!width || !height || width > 12000 || height > 12000) throw new Error('Screenshot dimensions are invalid.')
      const [attachment] = await ctx.attachments.saveImages([{
        data: new Uint8Array(png),
        mediaType: 'image/png',
        name: 'skypilot-screen.png',
      }])
      return {
        serial: device.serial,
        attachment,
        message: `Captured ${width}×${height} screen from ${device.serial}. The attached image is the current frame (DSH may normalize its stored format); inspect it before planning any action.`,
      }
    },
  })

  register({
    name: 'skypilot_tap',
    description: 'Tap one pixel coordinate on the connected Android screen. Requires SKYPILOT_ALLOW_INPUT=1. Always inspect a fresh screenshot first and derive coordinates from that exact frame.',
    parameters: objectOutput({
      x: { type: 'integer', description: 'Horizontal pixel coordinate from the latest screenshot.' },
      y: { type: 'integer', description: 'Vertical pixel coordinate from the latest screenshot.' },
    }, ['x', 'y']),
    output: {
      schema: actionOutput,
      render: (_args, value) => [{ type: 'text', text: value.message }],
    },
    async execute(args, exec) {
      assertInputEnabled()
      const device = await getDevice(exec.signal)
      const size = await screenSize(device.serial, exec.signal)
      if (!size) throw new Error('Could not read screen dimensions; refusing coordinate input.')
      assertCoordinate(args.x, size.width, 'x')
      assertCoordinate(args.y, size.height, 'y')
      await adb(['-s', device.serial, 'shell', 'input', 'tap', String(args.x), String(args.y)], {
        signal: exec.signal,
        timeoutMs: 8000,
      })
      return { ok: true, serial: device.serial, message: `Tapped (${args.x}, ${args.y}) on ${device.serial}.` }
    },
  })

  register({
    name: 'skypilot_swipe',
    description: 'Perform one bounded Android swipe gesture. Requires SKYPILOT_ALLOW_INPUT=1. Always inspect a fresh screenshot first; keep gestures short and never guess coordinates.',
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
      assertInputEnabled()
      if (args.durationMs < 100 || args.durationMs > 5000) throw new Error('durationMs must be between 100 and 5000.')
      const device = await getDevice(exec.signal)
      const size = await screenSize(device.serial, exec.signal)
      if (!size) throw new Error('Could not read screen dimensions; refusing coordinate input.')
      assertCoordinate(args.x1, size.width, 'x1')
      assertCoordinate(args.x2, size.width, 'x2')
      assertCoordinate(args.y1, size.height, 'y1')
      assertCoordinate(args.y2, size.height, 'y2')
      await adb(['-s', device.serial, 'shell', 'input', 'swipe', String(args.x1), String(args.y1), String(args.x2), String(args.y2), String(args.durationMs)], {
        signal: exec.signal,
        timeoutMs: 9000,
      })
      return { ok: true, serial: device.serial, message: `Swiped from (${args.x1}, ${args.y1}) to (${args.x2}, ${args.y2}) over ${args.durationMs} ms.` }
    },
  })

  return () => {
    for (const dispose of disposers.reverse()) dispose()
  }
}
