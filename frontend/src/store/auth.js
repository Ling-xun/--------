import { defineStore } from 'pinia'
import { authApi } from '../api'

// 刷新页面时从 localStorage 恢复管理员信息，避免页面一刷新就丢失侧边栏状态。
function readAdmin() {
  const value = localStorage.getItem('admin_user')
  if (!value) return null
  try {
    return JSON.parse(value)
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('admin_token') || '',
    admin: readAdmin(),
    verified: false,
    loading: false,
    error: ''
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token)
  },
  actions: {
    async login(payload) {
      this.loading = true
      this.error = ''
      try {
        const result = await authApi.login(payload)
        this.token = result.token
        this.admin = {
          username: result.username,
          displayName: result.displayName,
          role: result.role
        }
        this.verified = true
        localStorage.setItem('admin_token', result.token)
        localStorage.setItem('admin_user', JSON.stringify(this.admin))
      } catch (error) {
        this.error = error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    async logout() {
      try {
        if (this.token) {
          await authApi.logout()
        }
      } catch {
        // Local session cleanup should still happen when the server token has expired.
      } finally {
        this.clear()
      }
    },
    async verify() {
      // 首次进入受保护页面时向后端确认 token 是否仍有效。
      if (!this.token) {
        return false
      }
      if (this.verified) {
        return true
      }
      try {
        const result = await authApi.me()
        this.admin = {
          username: result.username,
          displayName: result.displayName,
          role: result.role
        }
        this.verified = true
        localStorage.setItem('admin_user', JSON.stringify(this.admin))
        return true
      } catch {
        this.clear()
        return false
      }
    },
    clear() {
      this.token = ''
      this.admin = null
      this.verified = false
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_user')
    }
  }
})
