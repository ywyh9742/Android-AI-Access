import { spawn } from 'node:child_process'
import { promises as fs } from 'node:fs'
import path from 'node:path'

const [adbPath, serial, intervalText, bufferText, directory, statePath] = process.argv.slice(2)
const intervalMs = Number(intervalText)
const bufferFrames = Number(bufferText)
let stopping = false
let sequence = 0
let lastError = ''

async function writeState(status) {
  let state = {}
  try { state = JSON.parse(await fs.readFile(statePath, 'utf8')) } catch {}
  state.status = status
  state.frames = (await fs.readdir(directory).catch(() => [])).filter(name => name.endsWith('.png')).length
  if (lastError) state.error = lastError
  await fs.writeFile(statePath, JSON.stringify(state)).catch(() => {})
}

function capture() {
  return new Promise((resolve, reject) => {
    const child = spawn(adbPath, ['-s', serial, 'exec-out', 'screencap', '-p'], { stdio: ['ignore', 'pipe', 'pipe'] })
    const chunks = []
    let bytes = 0
    let stderr = ''
    const timer = setTimeout(() => child.kill('SIGKILL'), 20000)
    child.stdout.on('data', chunk => { bytes += chunk.length; if (bytes > 24 * 1024 * 1024) child.kill('SIGKILL'); else chunks.push(chunk) })
    child.stderr.on('data', chunk => { if (stderr.length < 4096) stderr += chunk.toString() })
    child.on('error', error => { clearTimeout(timer); reject(error) })
    child.on('close', code => {
      clearTimeout(timer)
      const data = Buffer.concat(chunks)
      if (code !== 0 || data.length < 24 || data.subarray(0, 8).toString('hex') !== '89504e470d0a1a0a') reject(new Error(stderr.trim() || 'ADB screenshot failed or returned invalid PNG data.'))
      else resolve(data)
    })
  })
}

process.on('SIGTERM', async () => { stopping = true; await writeState('stopped'); process.exit(0) })
process.on('SIGINT', async () => { stopping = true; await writeState('stopped'); process.exit(0) })

await writeState('running')
while (!stopping) {
  const started = Date.now()
  try {
    const png = await capture()
    sequence += 1
    const name = `frame-${Date.now()}-${String(sequence).padStart(6, '0')}.png`
    await fs.writeFile(path.join(directory, name), png)
    const names = (await fs.readdir(directory)).filter(item => item.endsWith('.png')).sort()
    while (names.length > bufferFrames) await fs.unlink(path.join(directory, names.shift())).catch(() => {})
    lastError = ''
    let state = {}
    try { state = JSON.parse(await fs.readFile(statePath, 'utf8')) } catch {}
    state.status = 'running'
    state.frames = Math.min(sequence, bufferFrames)
    state.lastCaptureAt = new Date().toISOString()
    delete state.error
    await fs.writeFile(statePath, JSON.stringify(state))
  } catch (error) { lastError = error.message; await writeState('error') }
  const remaining = Math.max(0, intervalMs - (Date.now() - started))
  if (!stopping) await new Promise(resolve => setTimeout(resolve, remaining))
}
await writeState('stopped')
