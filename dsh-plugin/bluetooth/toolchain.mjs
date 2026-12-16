import { promises as fs } from 'node:fs'
import path from 'node:path'
import os from 'node:os'

const TOOL_NAMES = ['rardex', 'tshark', 'jadx', 'apktool', 'binwalk', 'ghidraRun', 'btmon']
const MAX_CAPTURE_BYTES = 128 * 1024 * 1024
const MAX_REPORT_BYTES = 512 * 1024

export async function bluetoothToolchainStatus(run) {
  const tools = await Promise.all(TOOL_NAMES.map(async name => {
    try {
      const output = await run('which', [name], { timeoutMs: 3000, maxBytes: 4096 })
      return { name, available: true, executable: output.toString('utf8').trim().split('\n')[0] }
    } catch {
      return { name, available: false }
    }
  }))
  return {
    order: ['rardex', 'tshark', 'jadx', 'apktool', 'binwalk', 'ghidraRun'],
    tools,
    primaryBluetoothParser: tools.find(item => item.name === 'rardex')?.available ? 'rardex' : null,
    note: 'Specialist tools run before AI interpretation. Missing tools are reported, never silently replaced by model guesses.',
  }
}

function redactBluetoothAddresses(value) {
  return value.replace(/\b(?:[0-9a-f]{2}:){5}[0-9a-f]{2}\b/gi, '[REDACTED_BLUETOOTH_ADDRESS]')
}

export async function analyzeBluetoothCapture(capturePath, run, options = {}) {
  if (typeof capturePath !== 'string' || !capturePath.trim() || capturePath.length > 4096) throw new TypeError('capturePath must be a local file path.')
  const captureRoot = path.resolve(options.captureRoot || process.env.FAAR_BT_CAPTURE_DIR || path.join(os.homedir(), '.dsh', 'faar', 'bluetooth-captures'))
  let realRoot
  try { realRoot = await fs.realpath(captureRoot) }
  catch { throw new Error('Bluetooth capture directory is not available. Create ~/.dsh/faar/bluetooth-captures or set FAAR_BT_CAPTURE_DIR.') }
  const absolutePath = path.resolve(captureRoot, capturePath)
  const realPath = await fs.realpath(absolutePath)
  const relativePath = path.relative(realRoot, realPath)
  if (!relativePath || relativePath.startsWith('..') || path.isAbsolute(relativePath)) {
    throw new Error('Capture must be inside the dedicated Bluetooth capture directory.')
  }
  const stat = await fs.stat(realPath)
  if (!stat.isFile()) throw new TypeError('Capture path must point to a regular file.')
  if (stat.size <= 0 || stat.size > MAX_CAPTURE_BYTES) throw new RangeError('Capture must be non-empty and no larger than 128 MiB.')
  const extension = path.extname(realPath).toLowerCase()
  if (!['.btsnoop', '.log', '.snoop'].includes(extension)) throw new TypeError('Supported capture extensions: .btsnoop, .log, .snoop.')

  const reports = []
  const commands = [
    ['snoop', 'info', absolutePath],
    ['snoop', 'gatt', absolutePath],
    ['snoop', 'features', absolutePath],
    ['snoop', 'timeline', absolutePath, '--gap', '2'],
  ]
  for (const args of commands) {
    const label = args.slice(0, 2).join(' ')
    try {
      const output = await run('rardex', args.map(value => value === absolutePath ? realPath : value), { timeoutMs: 30000, maxBytes: MAX_REPORT_BYTES })
      reports.push({ tool: 'rardex', command: label, status: 'completed', output: redactBluetoothAddresses(output.toString('utf8')) })
    } catch (error) {
      reports.push({ tool: 'rardex', command: label, status: 'unavailable-or-failed', error: String(error.message || error).slice(0, 1200) })
    }
  }
  const successful = reports.filter(report => report.status === 'completed').length
  if (successful === 0) throw new Error('rardex was found but could not parse this capture. No AI interpretation was started; inspect the capture format and tool output.')

  let tsharkReport
  try {
    const output = await run('tshark', ['-r', realPath, '-q', '-z', 'io,phs'], { timeoutMs: 30000, maxBytes: MAX_REPORT_BYTES })
    tsharkReport = { status: 'completed', output: redactBluetoothAddresses(output.toString('utf8')) }
  } catch (error) {
    tsharkReport = { status: 'not-available-or-failed', error: String(error.message || error).slice(0, 1200) }
  }
  return {
    phase: 'specialist-tools-first',
    capture: { fileName: path.basename(realPath), bytes: stat.size },
    primaryTool: 'rardex', reports, secondaryTool: 'tshark', tsharkReport,
    completedSpecialistReports: successful,
    aiHandoff: { ready: true, instruction: 'Interpret only the specialist-tool reports above. Separate observed facts, derived protocol structure, hypotheses, and unknowns. Do not invent command meanings. Request additional evidence only for unresolved fields.' },
    safety: 'Offline capture analysis only. This operation does not scan, pair, connect to, write to, or modify a Bluetooth device.',
  }
}
