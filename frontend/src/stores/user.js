import { defineStore } from 'pinia'
import { login as loginApi, smsLogin as smsLoginApi, getMe, logout as logoutApi } from '@/api/auth'

const TOKEN_KEY = 'tm_token'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    userInfo: null,
    routesLoaded: false
  }),

  getters: {
    userType: (state) => state.userInfo?.userType || 0,
    permissions: (state) => state.userInfo?.permissions || [],
    nickname: (state) => state.userInfo?.nickname || state.userInfo?.username || '未登录',
    isAdmin: (state) => state.userInfo?.userType === 3
  },

  actions: {
    applyLogin(data) {
      this.token = data.token
      this.userInfo = data.userInfo
      localStorage.setItem(TOKEN_KEY, data.token)
    },

    async login(form) {
      const res = await loginApi(form)
      this.applyLogin(res.data)
      return res.data
    },

    async smsLogin(form) {
      const res = await smsLoginApi(form)
      this.applyLogin(res.data)
      return res.data
    },

    async fetchUserInfo() {
      const res = await getMe()
      this.userInfo = res.data
      return res.data
    },

    hasPermission(code) {
      return this.permissions.includes(code)
    },

    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // 退出失败也要清理本地状态
      }
      this.reset()
      window.location.href = '/login'
    },

    reset() {
      this.token = ''
      this.userInfo = null
      this.routesLoaded = false
      localStorage.removeItem(TOKEN_KEY)
    }
  }
})
