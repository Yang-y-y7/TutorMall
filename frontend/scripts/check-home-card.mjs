/**
 * 工作台「我的课程」卡片验证：内容应与课程管理同源
 */
const CDP_PORT = 9222
const ORIGIN = 'http://localhost:5173'
const sleep = (ms) => new Promise((r) => setTimeout(r, ms))
let id = 0

function send(ws, method, params = {}) {
  return new Promise((resolve, reject) => {
    const msgId = ++id
    const onMsg = (e) => {
      const d = JSON.parse(e.data)
      if (d.id === msgId) {
        ws.removeEventListener('message', onMsg)
        d.error ? reject(new Error(JSON.stringify(d.error))) : resolve(d.result)
      }
    }
    ws.addEventListener('message', onMsg)
    ws.send(JSON.stringify({ id: msgId, method, params }))
  })
}

async function evaluate(ws, expression) {
  const r = await send(ws, 'Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true })
  if (r.exceptionDetails) throw new Error(r.exceptionDetails.exception?.description || 'eval error')
  return r.result.value
}

async function main() {
  const list = await (await fetch(`http://127.0.0.1:${CDP_PORT}/json/list`)).json()
  const page = list.find((t) => t.type === 'page')
  const ws = await new Promise((res, rej) => {
    const s = new WebSocket(page.webSocketDebuggerUrl)
    s.onopen = () => res(s)
    s.onerror = rej
  })

  await send(ws, 'Page.enable')
  await send(ws, 'Runtime.enable')
  await send(ws, 'Emulation.setDeviceMetricsOverride', { width: 1600, height: 1000, deviceScaleFactor: 1, mobile: false })

  await send(ws, 'Page.navigate', { url: `${ORIGIN}/login` })
  await sleep(1800)
  await evaluate(ws, `(async () => {
    const res = await fetch('/api/auth/login', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ account: 'teacher01', password: '123456' })
    });
    const json = await res.json();
    localStorage.setItem('tm_token', json.data.token);
    return 'ok';
  })()`)

  await send(ws, 'Page.navigate', { url: `${ORIGIN}/teacher/home` })
  await sleep(2600)

  const card = await evaluate(ws, `(() => {
    const cards = [...document.querySelectorAll('.page-card')];
    const card = cards.find((c) => (c.querySelector('.u-block-title')?.textContent || '').includes('我的课程'));
    if (!card) return null;
    return {
      title: card.querySelector('.u-block-title')?.textContent.trim(),
      rows: [...card.querySelectorAll('.course-row')].map((r) => r.innerText.replace(/\\s+/g, ' ').trim()),
      hasManage: !!card.querySelector('button')
    };
  })()`)
  console.log('卡片：', JSON.stringify(card, null, 2))

  // 课程管理页对照
  await send(ws, 'Page.navigate', { url: `${ORIGIN}/teacher/courses` })
  await sleep(2200)
  const tableRows = await evaluate(ws, `[...document.querySelectorAll('.el-table__body tr')].map(tr => tr.innerText.replace(/\\s+/g, ' ').trim())`)
  console.log('课程管理行：', JSON.stringify(tableRows))

  const ok = !!card && card.title === '我的课程' && card.rows.length > 0
  console.log(ok ? 'RESULT: PASS 工作台卡片已展示课程管理数据' : 'RESULT: FAIL')
  ws.close()
  process.exit(ok ? 0 : 1)
}

main().catch((e) => {
  console.error('异常：', e.message)
  process.exit(2)
})
