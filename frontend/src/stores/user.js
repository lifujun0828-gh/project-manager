import { defineStore } from 'pinia'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { login, logout, getInfo, getRouters } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    userInfo: null,
    roles: [],
    permissions: [],
    menus: []
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    userName: (state) => state.userInfo?.realName || state.userInfo?.username || '未知用户',
    avatar: (state) => state.userInfo?.avatar || ''
  },

  actions: {
    async login(loginForm) {
      const res = await login(loginForm)
      if (res.code === 200) {
        this.token = res.data.token
        setToken(res.data.token)
        if (res.data.userInfo) {
          this.userInfo = res.data.userInfo
          this.roles = res.data.userInfo.roles || []
          this.permissions = res.data.userInfo.permissions || []
        }
      }
      return res
    },

    async getInfo() {
      const res = await getInfo()
      if (res.code === 200) {
        this.userInfo = res.data
        this.roles = res.data.roles || []
        this.permissions = res.data.permissions || []
      }
      return res
    },

    async getRouters() {
      const res = await getRouters()
      if (res.code === 200) {
        this.menus = res.data || []
      }
      return res.data || res
    },

    async logout() {
      try {
        await logout()
      } catch {
        // ignore
      }
      this.resetToken()
    },

    resetToken() {
      this.token = ''
      this.userInfo = null
      this.roles = []
      this.permissions = []
      this.menus = []
      removeToken()
      // Reset routes loaded flag for fresh login
      import('@/permission.js').then(m => { if (m.setRoutesLoaded) m.setRoutesLoaded(false) })
    }
  }
})
