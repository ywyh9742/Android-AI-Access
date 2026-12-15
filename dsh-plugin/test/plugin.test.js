import assert from 'node:assert/strict'
import { after, before, test } from 'node:test'
import { chmod, mkdtemp, rm, writeFile } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { PNG } from 'pngjs'

let tempDir
let plugin
let originalAdb
let originalPng
let originalInput
let pngPath
let validPng
let savedImageInputs = []
const registrations = new Map()

function createContext() {
  return {
    agents: { currentInitiator() { return undefined } },
    tools: {
      register(definition) {
        registrations.set(definition.name, definition)
        return () => registrations.delete(definition.name)
      },
    },
    attachments: {
      async saveImages(images) {
        savedImageInputs = images
        return images.map(image => {
          const data = Buffer.from(image.data)
          const decoded = PNG.sync.read(data)
          return {
            attachmentId: 'sha256:test-image',
            mediaType: image.mediaType,
            bytes: data.length,
            width: decoded.width,
            height: decoded.height,
          }
        })
      },
    },
  }
}

async function mount() {
  registrations.clear()
  const dispose = plugin.apply(createContext())
  return {
    tools: registrations,
    dispose,
  }
}

before(async () => {
  tempDir = await mkdtemp(join(tmpdir(), 'skypilot-test-'))
  originalAdb = process.env.SKYPILOT_ADB
  originalPng = process.env.SKYPILOT_TEST_PNG
  originalInput = process.env.SKYPILOT_ALLOW_INPUT

  pngPath = join(tempDir, 'screen.png')
  validPng = PNG.sync.write({ width: 1080, height: 2400, data: Buffer.alloc(1080 * 2400 * 4, 255) })
  await writeFile(pngPath, validPng)

  const adbPath = join(tempDir, 'adb')
  const script = `#!/bin/sh
if [ "$1" = "version" ]; then
  echo "Android Debug Bridge version 1.0.41"
elif [ "$1" = "devices" ]; then
  printf "List of devices attached\\n127.0.0.1:5555 device model:Test_Phone\\n"
elif [ "$1" = "connect" ]; then
  echo "connected to $2"
elif [ "$1" = "-s" ] && [ "$3" = "shell" ] && [ "$4" = "wm" ]; then
  echo "Physical size: 1080x2400"
elif [ "$1" = "-s" ] && [ "$3" = "exec-out" ]; then
  cat "$SKYPILOT_TEST_PNG"
elif [ "$1" = "-s" ] && [ "$3" = "shell" ] && [ "$4" = "input" ]; then
  exit 0
else
  echo "Unexpected fake ADB command: $*" >&2
  exit 2
fi
`
  await writeFile(adbPath, script)
  await chmod(adbPath, 0o755)
  process.env.SKYPILOT_ADB = adbPath
  process.env.SKYPILOT_TEST_PNG = pngPath
  delete process.env.SKYPILOT_ALLOW_INPUT

  plugin = await import('../index.js')
})


after(async () => {
  if (originalAdb === undefined) delete process.env.SKYPILOT_ADB
  else process.env.SKYPILOT_ADB = originalAdb
  if (originalPng === undefined) delete process.env.SKYPILOT_TEST_PNG
  else process.env.SKYPILOT_TEST_PNG = originalPng
  if (originalInput === undefined) delete process.env.SKYPILOT_ALLOW_INPUT
  else process.env.SKYPILOT_ALLOW_INPUT = originalInput
  if (tempDir) await rm(tempDir, { recursive: true, force: true })
})

test('exports a DSH plugin and registers the Android agent tools', async () => {
  assert.equal(plugin.name, 'feiyu-android-agent-toolkit')
  assert.deepEqual(plugin.inject, ['tools', 'attachments', 'agents'])

  const mounted = await mount()
  assert.deepEqual([...mounted.tools.keys()].sort(), ["skypilot_autopilot_start","skypilot_autopilot_status","skypilot_autopilot_stop","skypilot_capture_screen","skypilot_connect","skypilot_device_status","skypilot_full_diagnostic","skypilot_input_lock","skypilot_input_unlock","skypilot_swipe","skypilot_tap","skypilot_watch_analyze","skypilot_watch_start","skypilot_watch_status","skypilot_watch_stop"])
  mounted.dispose()
  assert.equal(registrations.size, 0)
})

test('declares explicit object JSON schemas for every registered tool', async () => {
  const mounted = await mount()
  for (const [name, definition] of mounted.tools) {
    assert.equal(definition.parameters?.type, 'object', name + ' parameters must declare type object')
    assert.equal(typeof definition.parameters.properties, 'object', name + ' parameters must declare properties')
    assert.equal(definition.parameters.additionalProperties, false, name + ' must reject unknown arguments')
  }
  mounted.dispose()
})

test('exposes selectable DSH-native, automatic, and standalone ADB autopilot backends', async () => {
  const mounted = await mount()
  const schema = mounted.tools.get('skypilot_autopilot_start').parameters.properties.controlBackend
  assert.deepEqual(schema.enum, ['auto', 'dsha', 'adb'])
  assert.match(schema.description, /existing dsha-computer-use-android tools/)
  assert.equal(mounted.tools.get('skypilot_autopilot_status').output.schema.properties.controlBackend.type, 'string')
  mounted.dispose()
})

test('reports the connected Android device through ADB', async () => {
  const mounted = await mount()
  const result = await mounted.tools.get('skypilot_device_status').execute({}, {
    signal: new AbortController().signal,
  })

  assert.equal(result.adbAvailable, true)
  assert.equal(result.devices[0].serial, '127.0.0.1:5555')
  assert.equal(result.devices[0].state, 'device')
  assert.equal(result.selectedSerial, '127.0.0.1:5555')
  assert.equal(result.inputEnabled, false)
  mounted.dispose()
})

test('connects only to a syntactically valid Wireless debugging endpoint', async () => {
  const mounted = await mount()
  const tool = mounted.tools.get('skypilot_connect')
  await assert.rejects(
    tool.execute({ endpoint: 'not-an-endpoint' }, { signal: new AbortController().signal }),
    /Invalid endpoint/,
  )

  const result = await tool.execute(
    { endpoint: '192.168.1.20:37123' },
    { signal: new AbortController().signal },
  )
  assert.equal(result.ok, true)
  assert.equal(result.message, 'connected to 192.168.1.20:37123')
  mounted.dispose()
})

test('full diagnostic reports actual DSH attachment media type and keeps input locked', async () => {
  const mounted = await mount()
  const result = JSON.parse(await mounted.tools.get('skypilot_full_diagnostic').execute({}, {
    signal: new AbortController().signal,
  }))
  assert.equal(result.mode, 'read-only')
  assert.equal(result.version, '0.7.0')
  for (const name of ['runtime_node', 'png_decoder', 'observer_worker_file', 'temporary_storage', 'touch_environment', 'device_selection']) assert.ok(result.checks.some(item => item.name === name), `missing diagnostic check: ${name}`)
  assert.equal(result.checks.find(item => item.name === 'adb_authorized_device').status, 'PASS')
  assert.equal(result.checks.find(item => item.name === 'adb_screenshot_capture').status, 'PASS')
  const attachment = result.checks.find(item => item.name === 'dsh_saveImages_normalization')
  assert.equal(attachment.status, 'PASS')
  assert.equal(attachment.detail.actualMediaType, 'image/png')
  assert.equal(attachment.detail.pngToolImageCompatible, true)
  assert.equal(result.checks.find(item => item.name === 'touch_control').status, 'LOCKED')
  assert.equal(process.env.SKYPILOT_ALLOW_INPUT, undefined)
  mounted.dispose()
})

test('converts screenshots to PNG-compatible attachments for DSH image output', async () => {
  const mounted = await mount()
  const result = await mounted.tools.get('skypilot_capture_screen').execute({}, {
    signal: new AbortController().signal,
  })

  assert.equal(result.serial, '127.0.0.1:5555')
  assert.equal(result.attachment.mediaType, 'image/png')
  assert.equal(result.attachment.width, 1080)
  assert.equal(result.attachment.height, 2400)
  assert.equal(savedImageInputs[0].mediaType, 'image/png')
  assert.equal(savedImageInputs[0].data[25], 2, 'stored source must be RGB PNG without alpha')
  assert.ok(savedImageInputs[0].data.length <= 3.5 * 1024 * 1024)

  const rendered = mounted.tools.get('skypilot_capture_screen').output.render({}, result)
  assert.equal(rendered[0].type, 'image')
  assert.equal(rendered[0].attachment.attachmentId, 'sha256:test-image')
  mounted.dispose()
})

test('downscales high-resolution screenshots while preserving PNG output limits', async () => {
  const mounted = await mount()
  const highResolution = PNG.sync.write({
    width: 1440,
    height: 3200,
    data: Buffer.alloc(1440 * 3200 * 4, 255),
  })
  await writeFile(pngPath, highResolution)
  const result = await mounted.tools.get('skypilot_capture_screen').execute({}, {
    signal: new AbortController().signal,
  })

  assert.ok(result.attachment.width * result.attachment.height <= 3_800_000)
  assert.ok(result.attachment.width < 1440 || result.attachment.height < 3200)
  assert.equal(savedImageInputs[0].data[25], 2)
  assert.ok(savedImageInputs[0].data.length <= 3.5 * 1024 * 1024)

  await writeFile(pngPath, validPng)
  mounted.dispose()
})

test('keeps touch input locked unless explicitly enabled', async () => {
  process.env.SKYPILOT_ALLOW_INPUT = '0'
  const mounted = await mount()
  await assert.rejects(
    mounted.tools.get('skypilot_tap').execute(
      { x: 10, y: 10 },
      { signal: new AbortController().signal },
    ),
    /Touch control is locked/,
  )
  mounted.dispose()
})

test('runtime unlock enables touch and runtime lock disables it again', async () => {
  const mounted = await mount()
  const signal = new AbortController().signal
  await mounted.tools.get('skypilot_input_unlock').execute({}, { signal })
  const tapped = await mounted.tools.get('skypilot_tap').execute({ x: 10, y: 10 }, { signal })
  assert.equal(tapped.ok, true)
  await mounted.tools.get('skypilot_input_lock').execute({}, { signal })
  await assert.rejects(
    mounted.tools.get('skypilot_tap').execute({ x: 10, y: 10 }, { signal }),
    /Touch control is locked/,
  )
  mounted.dispose()
})

test('rejects oversized screenshots before PNG decoding', async () => {
  const mounted = await mount()
  const oversized = Buffer.from(validPng)
  oversized.writeUInt32BE(5000, 16)
  oversized.writeUInt32BE(5000, 20)
  await writeFile(pngPath, oversized)
  await assert.rejects(
    mounted.tools.get('skypilot_capture_screen').execute({}, {
      signal: new AbortController().signal,
    }),
    /safe image limit/,
  )
  await writeFile(pngPath, validPng)
  mounted.dispose()
})

test('validates swipe duration and screen coordinates before sending input', async () => {
  const mounted = await mount()
  const signal = new AbortController().signal
  await mounted.tools.get('skypilot_input_unlock').execute({}, { signal })
  await assert.rejects(
    mounted.tools.get('skypilot_swipe').execute(
      { x1: 10, y1: 10, x2: 20, y2: 20, durationMs: 50 },
      { signal },
    ),
    /durationMs must be between 100 and 5000/,
  )
  await assert.rejects(
    mounted.tools.get('skypilot_tap').execute(
      { x: 1080, y: 10 },
      { signal },
    ),
    /x must be an integer from 0 to 1079/,
  )
  mounted.dispose()
})
