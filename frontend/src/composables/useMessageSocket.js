import { onMounted, onUnmounted } from 'vue'
import { ElNotification } from 'element-plus'
import { useMessageStore } from '@/stores/message'

/**
 * 站内信实时推送
 * 登录后建立 WebSocket 连接，收到消息时弹通知并更新未读数；断线 5 秒后自动重连。
 */
export function useMessageSocket() {
  const messageStore = useMessageStore()
  let socket = null
  let retryTimer = null
  let manualClosed = false

  function connect() {
    const token = localStorage.getItem('tm_token')
    if (!token) {
      return
    }
    const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
    const url = `${protocol}://${window.location.host}/ws/message?token=${token}`

    try {
      socket = new WebSocket(url)
    } catch (e) {
      scheduleRetry()
      return
    }

    socket.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        if (data.type === 'message') {
          messageStore.setUnread(data.unread ?? messageStore.unread + 1)
          ElNotification({
            title: data.title || '新消息',
            message: data.content || '',
            type: 'info',
            duration: 4000,
            position: 'bottom-right'
          })
        }
      } catch (e) {
        // 非 JSON 消息直接忽略
      }
    }

    socket.onclose = () => {
      if (!manualClosed) {
        scheduleRetry()
      }
    }
    socket.onerror = () => {
      if (socket) {
        socket.close()
      }
    }
  }

  function scheduleRetry() {
    clearTimeout(retryTimer)
    retryTimer = setTimeout(connect, 5000)
  }

  onMounted(() => {
    messageStore.refresh()
    connect()
  })

  onUnmounted(() => {
    manualClosed = true
    clearTimeout(retryTimer)
    if (socket) {
      socket.close()
    }
  })
}
