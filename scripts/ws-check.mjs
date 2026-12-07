// WebSocket 实时推送自检：连接后等待 8 秒，收到消息则退出码 0
// 用法：node scripts/ws-check.mjs <token>
const token = process.argv[2]
if (!token) {
  console.error('缺少 token')
  process.exit(2)
}

let received = 0
const socket = new WebSocket(`ws://127.0.0.1:8080/ws/message?token=${token}`)

socket.addEventListener('open', () => console.log('WS_OPEN'))
socket.addEventListener('message', (event) => {
  received += 1
  console.log('WS_MESSAGE ' + event.data)
})
socket.addEventListener('error', () => console.log('WS_ERROR'))

setTimeout(() => {
  console.log('WS_TOTAL ' + received)
  process.exit(received > 0 ? 0 : 1)
}, 8000)
