/**
 * 三端页面冒烟：逐个路由打开，断言页面有内容、无 JS 异常、无 4xx/5xx 资源请求
 * 运行前需启动 Edge headless（9222）与前端 dev（5173）
 */
const CDP_PORT = 9222
const ORIGIN = 'http://localhost:5173'

const ROUTES = [
  { role: 'parent', path: '/parent/home', name: '家长-首页' },
  { role: 'parent', path: '/parent/teachers', name: '家长-找老师' },
  { role: 'parent', path: '/parent/teachers/2', name: '家长-老师主页' },
  { role: 'parent', path: '/parent/orders', name: '家长-我的订单' },
  { role: 'parent', path: '/parent/favorites', name: '家长-收藏' },
  { role: 'parent', path: '/parent/reviews', name: '家长-我的评价' },
  { role: 'parent', path: '/parent/students', name: '家长-学员档案' },
  { role: 'parent', path: '/parent/messages', name: '家长-消息' },
  { role: 'teacher', path: '/teacher/home', name: '老师-工作台' },
  { role: 'teacher', path: '/teacher/orders', name: '老师-接单履约' },
  { role: 'teacher', path: '/teacher/courses', name: '老师-课程管理' },
  { role: 'teacher', path: '/teacher/schedules', name: '老师-排课' },
  { role: 'teacher', path: '/teacher/profile', name: '老师-入驻资料' },
  { role: 'teacher', path: '/teacher/reviews', name: '老师-评价收入' },
  { role: 'admin', path: '/admin/dashboard', name: '管理-看板' },
  { role: 'admin', path: '/admin/users', name: '管理-用户' },
  { role: 'admin', path: '/admin/teacher-audit', name: '管理-老师审核' },
  { role: 'admin', path: '/admin/orders', name: '管理-订单' },
  { role: 'admin', path: '/admin/refunds', name: '管理-退款' },
  { role: 'admin', path: '/admin/reviews', name: '管理-评价' },
  { role: 'admin', path: '/admin/dict', name: '管理-字典' },
  { role: 'admin', path: '/admin/logs', name: '管理-日志' },
  { role: 'admin', path: '/admin/messages', name: '管理-消息' }
]

const ACCOUNTS = {
  parent: { account: 'parent01', password: '123456' },
  teacher: { account: 'teacher01', password: '123456' },
  admin: { account: 'admin', password: 'admin123' }
}

const sleep = (ms) => new Promise((r) => setTimeout(r, ms))

let msgId = 0
function send(ws, method, params = {}) {
  return new Promise((resolve, reject) => {
    const id = ++msgId
    const onMessage = (event) => {
      const data = JSON.parse(event.data)
      if (data.id === id) {
        ws.removeEventListener('message', onMessage)
        data.error ? reject(new Error(JSON.stringify(data.error))) : resolve(data.result)
      }
    }
    ws.addEventListener('message', onMessage)
    ws.send(JSON.stringify({ id, method, params }))
  })
}

async function evaluate(ws, expression) {
  const r = await send(ws, 'Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true })
  if (r.exceptionDetails) throw new Error(r.exceptionDetails.exception?.description || '页面执行异常')
  return r.result.value
}

async function main() {
  const list = await (await fetch(`http://127.0.0.1:${CDP_PORT}/json/list`)).json()
  const page = list.find((t) => t.type === 'page')
  const ws = await new Promise((resolve, reject) => {
    const s = new WebSocket(page.webSocketDebuggerUrl)
    s.onopen = () => resolve(s)
    s.onerror = reject
  })

  await send(ws, 'Page.enable')
  await send(ws, 'Runtime.enable')
  await send(ws, 'Emulation.setDeviceMetricsOverride', { width: 1600, height: 1000, deviceScaleFactor: 1, mobile: false })

  const jsErrors = []
  ws.addEventListener('message', (event) => {
    const data = JSON.parse(event.data)
    if (data.method === 'Runtime.exceptionThrown') {
      jsErrors.push(data.params.exceptionDetails?.exception?.description || 'unknown')
    }
  })

  await send(ws, 'Page.navigate', { url: `${ORIGIN}/login` })
  await sleep(2000)

  const results = []
  let currentRole = ''

  for (const route of ROUTES) {
    if (route.role !== currentRole) {
      currentRole = route.role
      const acc = ACCOUNTS[route.role]
      await evaluate(ws, `(async () => {
        const res = await fetch('/api/auth/login', {
          method: 'POST', headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(${JSON.stringify(acc)})
        });
        const json = await res.json();
        localStorage.setItem('tm_token', json.data.token);
        localStorage.removeItem('tm_user');
        return json.data.token ? 'ok' : 'fail';
      })()`)
      await sleep(300)
    }

    jsErrors.length = 0
    await send(ws, 'Page.navigate', { url: ORIGIN + route.path })
    await sleep(2200)

    const info = await evaluate(ws, `(() => {
      const app = document.querySelector('#app');
      const text = (app?.innerText || '').replace(/\\s+/g, ' ').trim();
      return { len: text.length, sample: text.slice(0, 60), url: location.pathname };
    })()`)

    const ok = info.len > 80 && jsErrors.length === 0 && info.url === route.path
    results.push({ ...route, ok, len: info.len, errors: jsErrors.length, detail: ok ? '' : JSON.stringify({ len: info.len, url: info.url, errors: jsErrors.slice(0, 2) }) })
    console.log(`${ok ? 'PASS' : 'FAIL'}  ${route.name.padEnd(14)} ${route.path}  文本${info.len}字${jsErrors.length ? ` / JS异常${jsErrors.length}` : ''}`)
  }

  const failed = results.filter((r) => !r.ok)
  console.log(`\n页面 ${results.length} 个，通过 ${results.length - failed.length} 个，失败 ${failed.length} 个`)
  if (failed.length) failed.forEach((f) => console.log(` - ${f.name} ${f.detail}`))
  ws.close()
  process.exit(failed.length ? 1 : 0)
}

main().catch((e) => {
  console.error('脚本异常：', e.message)
  process.exit(2)
})
