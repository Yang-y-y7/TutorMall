/**
 * 简单压测：3 个读接口 × 3 档并发，输出平均 / P90 / 吞吐 / 错误率
 * 用法：node scripts/loadtest.mjs
 */
const BASE = 'http://127.0.0.1:8080/api'
const CONCURRENCY = [10, 20, 50]
const ROUNDS = 5

async function login() {
  const r = await fetch(`${BASE}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ account: 'admin', password: 'admin123' })
  })
  const d = await r.json()
  if (d.code !== 200) throw new Error('登录失败: ' + d.message)
  return d.data.token
}

function percentile(arr, p) {
  const a = [...arr].sort((x, y) => x - y)
  const idx = Math.min(a.length - 1, Math.ceil((p / 100) * a.length) - 1)
  return a[Math.max(0, idx)]
}

async function run(name, path, token, concurrency) {
  const headers = token ? { Authorization: `Bearer ${token}` } : {}
  const latencies = []
  let errors = 0
  const started = Date.now()
  for (let round = 0; round < ROUNDS; round++) {
    await Promise.all(
      Array.from({ length: concurrency }, async () => {
        const t0 = performance.now()
        try {
          const r = await fetch(`${BASE}${path}`, { headers })
          await r.text()
          if (!r.ok) errors++
        } catch (e) {
          errors++
        }
        latencies.push(performance.now() - t0)
      })
    )
  }
  const elapsed = (Date.now() - started) / 1000
  const total = latencies.length
  const avg = latencies.reduce((s, v) => s + v, 0) / total
  return {
    concurrency,
    name,
    avg: Math.round(avg),
    p90: Math.round(percentile(latencies, 90)),
    throughput: Math.round(total / elapsed),
    errorRate: ((errors / total) * 100).toFixed(2)
  }
}

const token = await login()
const endpoints = [
  ['老师列表', '/teachers?pageSize=10', null],
  ['老师详情', '/teachers/2', null],
  ['数据看板', '/admin/dashboard/overview', token]
]

console.log('并发\t接口\t平均(ms)\tP90(ms)\t吞吐(次/秒)\t错误率')
for (const c of CONCURRENCY) {
  for (const [name, path, tk] of endpoints) {
    const r = await run(name, path, tk, c)
    console.log(`${r.concurrency}\t${r.name}\t${r.avg}\t${r.p90}\t${r.throughput}\t${r.errorRate}%`)
  }
}
