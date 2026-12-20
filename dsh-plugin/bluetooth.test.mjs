import assert from 'node:assert/strict'
import { test } from 'node:test'
import { analyzePayloadSamples, compareGattSnapshots, normalizeGattSnapshot, proposeGattObservations } from './bluetooth/research-engine.mjs'
import { analyzeBluetoothCapture, bluetoothToolchainStatus } from './bluetooth/toolchain.mjs'
import { mkdtemp, writeFile, rm } from 'node:fs/promises'
import os from 'node:os'
import path from 'node:path'

const baseline = { device: { name: 'Test sensor' }, services: [{ uuid: '180f', characteristics: [
  { uuid: '2a19', properties: ['read','notify'], valueHex: '50' },
  { uuid: '12345678-1234-4234-8234-123456789abc', properties: ['write','notify'] },
]}] }

test('normalizes GATT inventory and keeps custom UUIDs unknown', () => {
  const value = normalizeGattSnapshot(baseline)
  assert.equal(value.summary.characteristicCount, 2)
  assert.equal(value.summary.customUuidCount, 1)
  assert.equal(value.services[0].characteristics[1].uuidClass, 'custom-128-bit')
})
test('redacts raw Bluetooth addresses from normalized AI-facing inventory', () => {
  const value = normalizeGattSnapshot({
    device: { name: 'Private test device', address: 'AA:BB:CC:DD:EE:FF' },
    services: [{ uuid: '180f', characteristics: [] }]
  })
  assert.equal(value.device.name, 'Private test device')
  assert.equal(Object.hasOwn(value.device, 'address'), false)
})
test('accepts native Android uppercase GATT property labels', () => {
  const value = normalizeGattSnapshot({ services: [{ uuid: '180f', characteristics: [
    { uuid: '2a19', properties: ['READ', 'NOTIFY', 'WRITE_NO_RESPONSE'] }
  ] }] })
  const access = value.services[0].characteristics[0].access
  assert.equal(access.readable, true)
  assert.equal(access.observable, true)
  assert.equal(access.writable, true)
})
test('rejects malformed UUIDs and unsupported properties', () => {
  assert.throws(() => normalizeGattSnapshot({ services: [{ uuid: 'bad', characteristics: [] }] }), /valid/)
  assert.throws(() => normalizeGattSnapshot({ services: [{ uuid: '180f', characteristics: [{ uuid: '2a19', properties: ['magic'] }] }] }), /unsupported/)
})
test('compares GATT snapshots without assigning command meanings', () => {
  const after = structuredClone(baseline)
  after.services[0].characteristics[0].valueHex = '64'
  after.services[0].characteristics.push({ uuid: '2a24', properties: ['read'] })
  const result = compareGattSnapshots(baseline, after)
  assert.deepEqual(result.summary, { added: 1, removed: 0, changed: 1 })
  assert.equal(result.changed[0].valueChanged, true)
  assert.match(result.interpretation, /not by itself proof/)
})
test('finds varying payload offsets but does not infer their meanings', () => {
  const result = analyzePayloadSamples(['aa0100ff','aa0200ff','aa0300ff'])
  assert.equal(result.commonPrefixBytes, 1)
  assert.equal(result.commonSuffixBytes, 2)
  assert.deepEqual(result.varyingOffsets, [{ offset: 1, values: ['01','02','03'] }])
})
test('plans only read/notify observations and marks writes for manual review', () => {
  const result = proposeGattObservations(baseline)
  assert.equal(result.transport, 'not-connected')
  assert.deepEqual(result.candidates.map(x => x.action), ['read-observation','subscribe-observation','subscribe-observation','manual-review-required'])
  assert.match(result.safety, /does not scan/)
})
test('reports available specialist tools without pretending to install them', async () => {
  const result = await bluetoothToolchainStatus(async (_command, args) => {
    if (args[0] === 'rardex' || args[0] === 'tshark') return Buffer.from('/usr/bin/' + args[0])
    throw new Error('not installed')
  })
  assert.equal(result.primaryBluetoothParser, 'rardex')
  assert.equal(result.tools.find(x => x.name === 'jadx').available, false)
})
test('runs rardex before tshark and exposes reports for later AI handoff', async () => {
  const dir = await mkdtemp(path.join(os.tmpdir(), 'faar-bt-'))
  const file = path.join(dir, 'capture.btsnoop')
  await writeFile(file, Buffer.from('test capture'))
  const calls = []
  try {
    const result = await analyzeBluetoothCapture(file, async (command, args) => {
      calls.push(command + ' ' + args.slice(0, 2).join(' '))
      if (command === 'rardex' || command === 'tshark') return Buffer.from('device AA:BB:CC:DD:EE:FF specialist report')
      throw new Error('unexpected command')
    }, { captureRoot: dir })
    assert.equal(result.phase, 'specialist-tools-first')
    assert.equal(result.completedSpecialistReports, 4)
    assert.equal(result.aiHandoff.ready, true)
    assert.ok(result.reports.every(report => !report.output.includes('AA:BB:CC:DD:EE:FF')))
    assert.ok(result.reports.every(report => report.output.includes('[REDACTED_BLUETOOTH_ADDRESS]')))
    assert.ok(calls.slice(0, 4).every(x => x.startsWith('rardex snoop')))
    assert.ok(calls[4].startsWith('tshark'))
  } finally { await rm(dir, { recursive: true, force: true }) }
})
test('rejects capture paths outside the dedicated directory before invoking tools', async () => {
  const root = await mkdtemp(path.join(os.tmpdir(), 'faar-bt-root-'))
  const outside = await mkdtemp(path.join(os.tmpdir(), 'faar-bt-outside-'))
  const file = path.join(outside, 'capture.btsnoop')
  await writeFile(file, Buffer.from('capture'))
  let invoked = false
  try {
    await assert.rejects(() => analyzeBluetoothCapture(file, async () => {
      invoked = true
      return Buffer.from('')
    }, { captureRoot: root }), /inside the dedicated Bluetooth capture directory/)
    assert.equal(invoked, false)
  } finally {
    await rm(root, { recursive: true, force: true })
    await rm(outside, { recursive: true, force: true })
  }
})
test('does not start AI handoff when rardex cannot parse the capture', async () => {
  const dir = await mkdtemp(path.join(os.tmpdir(), 'faar-bt-'))
  const file = path.join(dir, 'capture.btsnoop')
  await writeFile(file, Buffer.from('invalid capture'))
  const calls = []
  try {
    await assert.rejects(() => analyzeBluetoothCapture(file, async command => {
      calls.push(command)
      if (command === 'rardex') throw new Error('parser rejected input')
      throw new Error('tshark must not run after primary parser failure')
    }, { captureRoot: dir }), /No AI interpretation was started/)
    assert.equal(calls.includes('tshark'), false)
  } finally { await rm(dir, { recursive: true, force: true }) }
})
test('rejects unsupported capture files before invoking parsers', async () => {
  const dir = await mkdtemp(path.join(os.tmpdir(), 'faar-bt-'))
  const file = path.join(dir, 'capture.pcap')
  await writeFile(file, 'not a capture')
  try {
    await assert.rejects(() => analyzeBluetoothCapture(file, async () => Buffer.from(''), { captureRoot: dir }), /Supported capture extensions/)
  } finally { await rm(dir, { recursive: true, force: true }) }
})
