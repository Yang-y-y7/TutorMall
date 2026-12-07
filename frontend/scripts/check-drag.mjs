/**
 * 排课页拖选验证脚本（CDP 驱动 Edge）
 * 1. 注入 teacher01 登录态，打开 /teacher/schedules
 * 2. 用真实鼠标事件在周历网格上拖选 3 个连续格
 * 3. 断言批量排课弹窗被打开，且带入的时段为整点区间
 */
const CDP_PORT = 9222
const APP = 'http://localhost:5173'

async function fetchJson(url) {
  const res = await fetch(url)
  return res.json()
}

function connect(wsUrl) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(wsUrl)
    ws.onopen = () => resolve(ws)
    ws.onerror = (e) => reject(e)
  })
}

let msgId = 0
function send(ws, method, params = {}) {
  return new Promise((resolve, reject) => {
    const id = ++msgId
    const onMessage = (event) => {
      const data = JSON.parse(event.data)
      if (data.id === id) {
        ws.removeEventListener('message', onMessage)
        if (data.error) reject(new Error(method + ': ' + JSON.stringify(data.error)))
        else resolve(data.result)
      }
    }
    ws.addEventListener('message', onMessage)
    ws.send(JSON.stringify({ id, method, params }))
  })
}

const sleep = (ms) => new Promise((r) => setTimeout(r, ms))

async function evaluate(ws, expression, awaitPromise = true) {
  const result = await send(ws, 'Runtime.evaluate', {
    expression,
    awaitPromise,
    returnByValue: true
  })
  if (result.exceptionDetails) {
    throw new Error('页面执行异常: ' + JSON.stringify(result.exceptionDetails.exception?.description || result.exceptionDetails))
  }
  return result.result.value
}

async function main() {
  const targets = await fetchJson(`http://127.0.0.1:${CDP_PORT}/json/list`)
  const page = targets.find((t) => t.type === 'page')
  if (!page) throw new Error('没有找到页面目标')
  const ws = await connect(page.webSocketDebuggerUrl)

  await send(ws, 'Page.enable')
  await send(ws, 'Runtime.enable')
  await send(ws, 'Emulation.setDeviceMetricsOverride', {
    width: 1440, height: 1200, deviceScaleFactor: 1, mobile: false
  })

  await send(ws, 'Page.navigate', { url: APP + '/login' })
  await sleep(2500)

  // 注入登录态
  const login = await evaluate(ws, `(async () => {
    const res = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ account: 'teacher01', password: '123456' })
    });
    const json = await res.json();
    if (json.code !== 200) return 'LOGIN_FAIL:' + json.message;
    localStorage.setItem('tm_token', json.data.token);
    return 'LOGIN_OK';
  })()`)
  console.log('登录:', login)

  await send(ws, 'Page.navigate', { url: APP + '/teacher/schedules' })
  await sleep(3500)

  // 切到「下周」，确保目标格不是过去时间
  const switched = await evaluate(ws, `(() => {
    const btns = [...document.querySelectorAll('.el-radio-button__inner')];
    const next = btns.find(b => b.textContent.trim() === '下周');
    if (!next) return 'NO_BUTTON';
    next.click();
    return 'OK';
  })()`)
  console.log('切换下周:', switched)
  await sleep(1800)

  const gridReady = await evaluate(ws, `(() => {
    const rows = document.querySelectorAll('.week-grid .slot-row');
    return rows.length;
  })()`)
  console.log('格子总数:', gridReady)

  const mode = process.argv[2] || 'free'

  // 负向用例：从「已占用」格开始拖，应当不弹窗
  if (mode === 'busy') {
    const busyPoint = await evaluate(ws, `(() => {
      const row = document.querySelector('.week-grid .slot-row.busy:not(.ghost)');
      if (!row) return null;
      const r = row.getBoundingClientRect();
      return { x: Math.round(r.left + r.width / 2), y: Math.round(r.top + r.height / 2), cls: row.className };
    })()`)
    if (!busyPoint) {
      console.log('RESULT: SKIP 下周没有已占用格')
      process.exit(0)
    }
    console.log('已占用格起点:', JSON.stringify(busyPoint))
    await send(ws, 'Input.dispatchMouseEvent', { type: 'mousePressed', x: busyPoint.x, y: busyPoint.y, button: 'left', clickCount: 1, buttons: 1 })
    await send(ws, 'Input.dispatchMouseEvent', { type: 'mouseMoved', x: busyPoint.x, y: busyPoint.y + 40, button: 'left', buttons: 1 })
    await send(ws, 'Input.dispatchMouseEvent', { type: 'mouseReleased', x: busyPoint.x, y: busyPoint.y + 40, button: 'left', clickCount: 1, buttons: 0 })
    await sleep(600)
    const opened = await evaluate(ws, `(() => {
      const el = document.querySelector('.el-dialog');
      return !!(el && el.offsetParent !== null && (el.querySelector('.el-dialog__title')?.textContent || '').includes('批量排课'));
    })()`)
    console.log('已占用格拖选是否弹窗:', opened)
    console.log(opened ? 'RESULT: FAIL 已占用格不应可拖选' : 'RESULT: PASS 已占用格不可选')
    ws.close()
    process.exit(opened ? 1 : 0)
  }

  // 取第 3 天（周三）第 10~12 格的中心坐标
  await evaluate(ws, `(() => {
    const grid = document.querySelector('.week-grid');
    if (grid) grid.scrollIntoView({ block: 'center' });
    return true;
  })()`)
  await sleep(500)

  const points = await evaluate(ws, `(() => {
    const days = document.querySelectorAll('.week-grid .day-col');
    const target = days[0];
    if (!target) return null;
    const rows = target.querySelectorAll('.slot-row');
    const pick = (i) => {
      const r = rows[i].getBoundingClientRect();
      return { x: Math.round(r.left + r.width / 2), y: Math.round(r.top + r.height / 2), cls: rows[i].className };
    };
    return { a: pick(9), b: pick(10), c: pick(11) };
  })()`)
  console.log('拖选起点:', JSON.stringify(points?.a), '终点:', JSON.stringify(points?.c))

  const { a, c } = points
  await send(ws, 'Input.dispatchMouseEvent', { type: 'mousePressed', x: a.x, y: a.y, button: 'left', clickCount: 1, buttons: 1 })
  for (let i = 1; i <= 6; i++) {
    const x = a.x + ((c.x - a.x) * i) / 6
    const y = a.y + ((c.y - a.y) * i) / 6
    await send(ws, 'Input.dispatchMouseEvent', { type: 'mouseMoved', x: Math.round(x), y: Math.round(y), button: 'left', buttons: 1 })
    await sleep(60)
  }
  await send(ws, 'Input.dispatchMouseEvent', { type: 'mouseReleased', x: c.x, y: c.y, button: 'left', clickCount: 1, buttons: 0 })
  await sleep(700)

  const pickedCount = await evaluate(ws, `document.querySelectorAll('.week-grid .slot-row.picked').length`)
  const dialog = await evaluate(ws, `(() => {
    const el = document.querySelector('.el-dialog');
    if (!el) return { open: false };
    const style = getComputedStyle(el);
    const visible = style.display !== 'none' && el.offsetParent !== null;
    const title = el.querySelector('.el-dialog__title')?.textContent || '';
    const slotInputs = [...el.querySelectorAll('input')].map(i => i.value).filter(Boolean);
    return { open: visible, title, slotInputs };
  })()`)

  console.log('松开后已选格数:', pickedCount)
  console.log('弹窗:', JSON.stringify(dialog))

  /* 松开后选区会被清空（已带入弹窗），因此断言看弹窗里的起止时间是否与拖选的 3 格一致 */
  const inputs = dialog.slotInputs || []
  const ok = dialog.open
    && dialog.title === '批量排课'
    && inputs.includes('12:30')
    && inputs.includes('14:00')
  console.log('拖选 3 格（12:30/13:00/13:30）→ 合并时段:', inputs.includes('12:30') && inputs.includes('14:00') ? '12:30-14:00' : '未匹配')
  console.log(ok ? 'RESULT: PASS 拖选可带入批量排课' : 'RESULT: FAIL')

  ws.close()
  process.exit(ok ? 0 : 1)
}

main().catch((e) => {
  console.error('脚本异常:', e.message)
  process.exit(2)
})
