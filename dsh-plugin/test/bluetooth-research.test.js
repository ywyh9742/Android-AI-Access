import assert from 'node:assert/strict'
import { test } from 'node:test'
import { analyzePayloadSamples, compareGattSnapshots, normalizeGattSnapshot, proposeGattObservations } from '../bluetooth/research-engine.js'

const baseline = { device: { name: 'Test earbuds' }, services: [{ uuid: '180f', characteristics: [
  { uuid: '2a19', properties: ['read','notify'], valueHex: '50' },
  { uuid: '12345678-1234-4234-8234-123456789abc', properties: ['write','notify'] },
]}] }

test('normalizes inventory and does not invent custom UUID meanings', () => {
  const value = normalizeGattSnapshot(baseline)
  assert.equal(value.summary.characteristicCount, 2)
  assert.equal(value.summary.customUuidCount, 1)
  assert.equal(value.services[0].characteristics[1].uuidClass, 'custom-128-bit')
})
test('rejects malformed UUIDs and unsupported properties', () => {
  assert.throws(() => normalizeGattSnapshot({ services: [{ uuid: 'bad', characteristics: [] }] }), /valid/)
  assert.throws(() => normalizeGattSnapshot({ services: [{ uuid: '180f', characteristics: [{ uuid: '2a19', properties: ['magic'] }] }] }), /unsupported/)
})
test('compares snapshots and labels results as observations', () => {
  const after = structuredClone(baseline)
  after.services[0].characteristics[0].valueHex = '64'
  after.services[0].characteristics.push({ uuid: '2a24', properties: ['read'] })
  const result = compareGattSnapshots(baseline, after)
  assert.deepEqual(result.summary, { added: 1, removed: 0, changed: 1 })
  assert.equal(result.changed[0].valueChanged, true)
  assert.match(result.interpretation, /not by itself proof/)
})
test('finds varying payload offsets without assigning meanings', () => {
  const result = analyzePayloadSamples(['aa0100ff','aa0200ff','aa0300ff'])
  assert.equal(result.commonPrefixBytes, 1)
  assert.equal(result.commonSuffixBytes, 2)
  assert.deepEqual(result.varyingOffsets, [{ offset: 1, values: ['01','02','03'] }])
})
test('proposes read/notify observations and marks writes for manual review', () => {
  const result = proposeGattObservations(baseline)
  assert.equal(result.transport, 'not-connected')
  assert.deepEqual(result.candidates.map(x => x.action), ['read-observation','subscribe-observation','subscribe-observation','manual-review-required'])
  assert.match(result.safety, /does not scan/)
})
