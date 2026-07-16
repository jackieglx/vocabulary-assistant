import { spawn } from 'node:child_process'
import { createInterface } from 'node:readline'

const jar = new URL('../target/vocabulary-assistant-0.0.1-SNAPSHOT.jar', import.meta.url).pathname.slice(1)
const restPort = process.env.MCP_SMOKE_REST_PORT ?? '18080'
const server = spawn('java', ['-jar', jar, `--server.port=${restPort}`], {
  cwd: new URL('..', import.meta.url).pathname.slice(1),
  env: { ...process.env, SPRING_DATASOURCE_URL: process.env.SPRING_DATASOURCE_URL ?? 'jdbc:postgresql://localhost:5432/vocabulary', SPRING_DATASOURCE_USERNAME: process.env.SPRING_DATASOURCE_USERNAME ?? 'vocabulary', SPRING_DATASOURCE_PASSWORD: process.env.SPRING_DATASOURCE_PASSWORD ?? 'change-me' },
  stdio: ['pipe', 'pipe', 'pipe'],
})

const pending = new Map()
let nextId = 1
let stderr = ''
server.stderr.on('data', (data) => { stderr += data })
createInterface({ input: server.stdout }).on('line', (line) => {
  const message = JSON.parse(line)
  if (message.id !== undefined && pending.has(message.id)) {
    const { resolve, reject } = pending.get(message.id)
    pending.delete(message.id)
    message.error ? reject(new Error(JSON.stringify(message.error))) : resolve(message.result)
  }
})

function request(method, params) {
  const id = nextId++
  server.stdin.write(`${JSON.stringify({ jsonrpc: '2.0', id, method, params })}\n`)
  return new Promise((resolve, reject) => {
    pending.set(id, { resolve, reject })
    setTimeout(() => { if (pending.delete(id)) reject(new Error(`Timed out waiting for ${method}; stderr: ${stderr}`)) }, 30000)
  })
}

function toolArguments(request) { return { request } }
function textResult(result) {
  const text = result.content?.find((content) => content.type === 'text')?.text
  if (!text) throw new Error(`MCP tool did not return text content: ${JSON.stringify(result)}`)
  return JSON.parse(text)
}
async function call(name, request) {
  return textResult(await globals.request('tools/call', { name, arguments: toolArguments(request) }))
}
async function rest(path) {
  for (let attempt = 0; attempt < 20; attempt += 1) {
    try { const response = await fetch(`http://127.0.0.1:${restPort}${path}`); if (response.ok) return response.json(); } catch { }
    await new Promise((resolve) => setTimeout(resolve, 250))
  }
  throw new Error(`REST endpoint was not available: ${path}`)
}

const globals = { request }

try {
  const initialized = await request('initialize', { protocolVersion: '2025-06-18', capabilities: {}, clientInfo: { name: 'vocabulary-smoke', version: '1.0.0' } })
  server.stdin.write(`${JSON.stringify({ jsonrpc: '2.0', method: 'notifications/initialized' })}\n`)
  const tools = await request('tools/list', {})
  const names = tools.tools.map((tool) => tool.name).sort()
  const required = ['upsert_vocabulary_item', 'get_vocabulary_item', 'search_vocabulary_items', 'list_recent_vocabulary_items', 'delete_vocabulary_item']
  if (JSON.stringify(names) !== JSON.stringify(required.sort())) throw new Error(`Unexpected tools: ${names.join(', ')}`)

  await call('delete_vocabulary_item', { term: 'unwind' })
  await call('delete_vocabulary_item', { term: 'take something for granted' })
  const word = { term: 'unwind', termType: 'WORD', phonetic: null, partOfSpeech: 'verb', meaningZh: '放松；解开', exampleEn: null, exampleZh: null }
  const first = await call('upsert_vocabulary_item', word)
  const second = await call('upsert_vocabulary_item', word)
  const phrase = await call('upsert_vocabulary_item', { term: 'take something for granted', termType: 'PHRASE', phonetic: null, partOfSpeech: 'phrase', meaningZh: '认为…是理所当然的', exampleEn: null, exampleZh: null })
  const get = await call('get_vocabulary_item', { term: 'unwind' })
  const recent = await call('list_recent_vocabulary_items', { limit: 20 })
  const search = await call('search_vocabulary_items', { keyword: 'unwind', termType: 'WORD', page: 0, size: 20, sort: 'lastQueriedAt,desc' })
  const restItem = await rest('/api/vocabulary-items/by-term?term=unwind')
  if (!first.success || first.item.created !== true || first.item.queryCount !== 1) throw new Error(`Unexpected first upsert: ${JSON.stringify(first)}`)
  if (!second.success || second.item.created !== false || second.item.queryCount !== 2) throw new Error(`Unexpected duplicate upsert: ${JSON.stringify(second)}`)
  if (!phrase.success || phrase.item.termType !== 'PHRASE' || !get.success || get.item.queryCount !== 2) throw new Error(`Unexpected phrase/get result`)
  if (!search.success || search.page.totalElements < 1 || !recent.success || restItem.queryCount !== 2) throw new Error(`Read verification failed`)
  const deletedPhrase = await call('delete_vocabulary_item', { term: 'take something for granted' })
  if (!deletedPhrase.success || deletedPhrase.deletion.deleted !== true) throw new Error(`Delete verification failed: ${JSON.stringify(deletedPhrase)}`)
  console.log(JSON.stringify({ initialized: initialized.protocolVersion, tools: names, first, second, phrase, get, recentCount: recent.page.items.length, searchCount: search.page.totalElements, restCrossRead: { term: restItem.term, queryCount: restItem.queryCount }, deletedPhrase }, null, 2))
} finally {
  server.kill()
}
