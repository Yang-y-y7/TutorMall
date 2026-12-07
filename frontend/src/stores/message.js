import { defineStore } from 'pinia'
import { getUnreadCount } from '@/api/interaction'

export const useMessageStore = defineStore('message', {
  state: () => ({
    unread: 0
  }),
  actions: {
    async refresh() {
      try {
        const res = await getUnreadCount()
        this.unread = Number(res.data || 0)
      } catch (e) {
        this.unread = 0
      }
    },
    setUnread(value) {
      this.unread = Number(value) || 0
    },
    decrease(step = 1) {
      this.unread = Math.max(0, this.unread - step)
    }
  }
})
