const UUID_RE = /^(?:[0-9a-f]{4}|[0-9a-f]{8}|[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})$/i
const PROPERTIES = new Set(['read','write','writeWithoutResponse','notify','indicate','authenticatedSignedWrites','broadcast','extendedProperties'])
const STANDARD = new Set(['1800','1801','180a','180f','1812','1816','181a','1826','1827','1828','1829','2a00','2a01','2a04','2a05','2a19','2a24','2a25','2a26','2a27','2a28','2a29'])

function uuid(value, label) {
  if (typeof value !== 'string') throw new TypeError(label + ' must be a UUID string.')
  const result = value.trim().toLowerCase().replace(/^\{|\}$/g, '')
  if (!UUID_RE.test(result)) throw new TypeError(label + ' is not a valid 16-, 32-, or 128-bit UUID.')
  return result
}
function hex(value, label) {
  if (value === undefined || value === null || value === '') return undefined
  if (typeof value !== 'string' || value.length > 8192 || !/^(?:[0-9a-fA-F]{2})*$/.test(value)) throw new TypeError(label + ' must be even-length hexadecimal, up to 4096 bytes.')
  return value.toLowerCase()
}
function props(value, label) {
  if (!Array.isArray(value)) throw new TypeError(label + ' must be an array.')
  const aliases = {
    READ: 'read', WRITE: 'write', WRITE_NO_RESPONSE: 'writeWithoutResponse',
    NOTIFY: 'notify', INDICATE: 'indicate', SIGNED_WRITE: 'authenticatedSignedWrites',
    BROADCAST: 'broadcast', EXTENDED_PROPERTIES: 'extendedProperties'
  }
  return [...new Set(value.map(item => {
    if (typeof item !== 'string') throw new TypeError(label + ' contains an unsupported GATT property.')
    const normalized = aliases[item.toUpperCase()] || item
    if (!PROPERTIES.has(normalized)) throw new TypeError(label + ' contains an unsupported GATT property.')
    return normalized
  }))].sort()
}

export function normalizeGattSnapshot(snapshot) {
  if (!snapshot || typeof snapshot !== 'object' || Array.isArray(snapshot)) throw new TypeError('snapshot must be an object.')
  if (!Array.isArray(snapshot.services) || snapshot.services.length > 128) throw new TypeError('snapshot.services must contain at most 128 services.')
  const services = snapshot.services.map((service, si) => {
    const serviceUuid = uuid(service?.uuid, 'services[' + si + '].uuid')
    if (!Array.isArray(service.characteristics) || service.characteristics.length > 512) throw new TypeError('Each service must contain at most 512 characteristics.')
    const characteristics = service.characteristics.map((item, ci) => {
      const label = 'services[' + si + '].characteristics[' + ci + ']'
      const id = uuid(item?.uuid, label + '.uuid')
      const properties = props(item?.properties ?? [], label + '.properties')
      const descriptors = (item?.descriptors ?? []).map((d, di) => ({ uuid: uuid(d?.uuid, label + '.descriptors[' + di + '].uuid') }))
      const valueHex = hex(item?.valueHex, label + '.valueHex')
      return {
        uuid: id, properties, descriptors,
        ...(valueHex !== undefined ? { valueHex } : {}),
        access: {
          readable: properties.includes('read'),
          writable: properties.includes('write') || properties.includes('writeWithoutResponse'),
          observable: properties.includes('notify') || properties.includes('indicate'),
        },
        uuidClass: STANDARD.has(id) ? 'known-standard-candidate' : id.length === 4 || id.length === 8 ? 'short-assigned-or-vendor' : 'custom-128-bit',
      }
    })
    return { uuid: serviceUuid, characteristics }
  })
  const all = services.flatMap(s => s.characteristics)
  return {
    device: Object.fromEntries(['name','manufacturer','model','firmwareVersion'].filter(k => typeof snapshot.device?.[k] === 'string').map(k => [k, snapshot.device[k].slice(0, 128)])),
    services,
    summary: {
      serviceCount: services.length, characteristicCount: all.length,
      readableCount: all.filter(c => c.access.readable).length,
      writableCount: all.filter(c => c.access.writable).length,
      observableCount: all.filter(c => c.access.observable).length,
      customUuidCount: all.filter(c => c.uuidClass === 'custom-128-bit').length,
    },
    limitations: [
      'GATT properties describe access flags, not a characteristic business meaning.',
      'A writable characteristic is not proof that an arbitrary write is safe or accepted.',
      'Raw Bluetooth addresses are omitted from the normalized AI-facing inventory. This inventory does not bypass pairing, encryption, authentication, permissions, or vendor authorization.',
    ],
  }
}
function charMap(snapshot) {
  const normalized = normalizeGattSnapshot(snapshot)
  return new Map(normalized.services.flatMap(s => s.characteristics.map(c => [s.uuid + '/' + c.uuid, c])))
}
export function compareGattSnapshots(before, after) {
  const left = charMap(before), right = charMap(after)
  const added = [], removed = [], changed = []
  for (const [key, value] of right) {
    if (!left.has(key)) added.push({ key, after: value })
    else {
      const prior = left.get(key)
      const propertyChanged = JSON.stringify(prior.properties) !== JSON.stringify(value.properties)
      const valueChanged = prior.valueHex !== value.valueHex
      const descriptorsChanged = JSON.stringify(prior.descriptors) !== JSON.stringify(value.descriptors)
      if (propertyChanged || valueChanged || descriptorsChanged) changed.push({ key, propertyChanged, valueChanged, descriptorsChanged, before: prior, after: value })
    }
  }
  for (const [key, value] of left) if (!right.has(key)) removed.push({ key, before: value })
  return {
    summary: { added: added.length, removed: removed.length, changed: changed.length }, added, removed, changed,
    interpretation: 'Differences are observations only. A changed value may reflect device state, timing, privacy filtering, or a real setting change; it is not by itself proof of a command or hidden feature.',
  }
}
function fromHex(value) {
  if (typeof value !== 'string' || value.length > 8192 || value.length % 2 || !/^[0-9a-fA-F]*$/.test(value)) throw new TypeError('Each sample must be even-length hexadecimal, up to 4096 bytes.')
  return Buffer.from(value, 'hex')
}
export function analyzePayloadSamples(samples) {
  if (!Array.isArray(samples) || samples.length < 2 || samples.length > 32) throw new TypeError('samples must contain between 2 and 32 hexadecimal payloads.')
  const buffers = samples.map(fromHex)
  const maxLength = Math.max(...buffers.map(b => b.length)), minLength = Math.min(...buffers.map(b => b.length))
  const varyingOffsets = []
  for (let offset = 0; offset < maxLength; offset++) {
    const values = new Set(buffers.map(b => offset < b.length ? b[offset] : null))
    if (values.size > 1) varyingOffsets.push({ offset, values: [...values].map(v => v === null ? null : v.toString(16).padStart(2, '0')) })
  }
  let commonPrefixBytes = 0
  while (commonPrefixBytes < minLength && buffers.every(b => b[commonPrefixBytes] === buffers[0][commonPrefixBytes])) commonPrefixBytes++
  let commonSuffixBytes = 0
  while (commonSuffixBytes < minLength - commonPrefixBytes && buffers.every(b => b[b.length - 1 - commonSuffixBytes] === buffers[0][buffers[0].length - 1 - commonSuffixBytes])) commonSuffixBytes++
  return {
    sampleCount: buffers.length, lengths: buffers.map(b => b.length), minLength, maxLength,
    commonPrefixBytes, commonSuffixBytes, varyingOffsets,
    observations: [
      'Varying offsets are candidate fields, not decoded meanings.',
      'Change one variable per capture and repeat before assigning semantics.',
      'Do not replay inferred payloads until their effect and reversibility are understood.',
    ],
  }
}
export function proposeGattObservations(snapshot) {
  const inventory = normalizeGattSnapshot(snapshot), candidates = []
  for (const service of inventory.services) for (const c of service.characteristics) {
    if (c.access.readable) candidates.push({ action: 'read-observation', serviceUuid: service.uuid, characteristicUuid: c.uuid, reason: 'Advertises read; observe only after OS permissions and link security are satisfied.' })
    if (c.access.observable) candidates.push({ action: 'subscribe-observation', serviceUuid: service.uuid, characteristicUuid: c.uuid, reason: 'Advertises notify or indicate; observe state changes without writing.' })
    if (c.access.writable) candidates.push({ action: 'manual-review-required', serviceUuid: service.uuid, characteristicUuid: c.uuid, reason: 'Write property exists, but no write is generated or executed automatically.' })
  }
  return { transport: 'not-connected', candidates, inventory: inventory.summary, safety: 'Planning only. This function does not scan, connect, read, subscribe, write, pair, or alter a device.' }
}
