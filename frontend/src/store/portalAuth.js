import { defineStore } from 'pinia'
import { portalAuthApi } from '../api'

// 患者和医生共用门户登录态，role 字段用于区分进入哪个工作区。
function readUser() {
  const value = localStorage.getItem('portal_user')
  if (!value) return null
  try {
    return JSON.parse(value)
  } catch {
    return null
  }
}

export const usePortalAuthStore = defineStore('portalAuth', {
  state: () => ({
    token: localStorage.getItem('portal_token') || '',
    user: readUser(),
    verified: false,
    loading: false,
    error: ''
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    role: (state) => state.user?.role || ''
  },
  actions: {
    syncFromStorage() {
      this.token = localStorage.getItem('portal_token') || ''
      this.user = readUser()
      this.verified = false
      this.error = ''
    },
    async loginPatient(payload) {
      return this.login(() => portalAuthApi.patientLogin(payload))
    },
    async loginDoctor(payload) {
      return this.login(() => portalAuthApi.doctorLogin(payload))
    },
    async login(request) {
      // loginPatient/loginDoctor 传入不同 API，但成功后统一写入 portal_token 和 portal_user。
      this.loading = true
      this.error = ''
      try {
        const result = await request()
        this.token = result.token
        this.user = {
          role: result.role,
          id: result.id,
          displayName: result.displayName,
          phone: result.phone
        }
        this.verified = true
        localStorage.setItem('portal_token', result.token)
        localStorage.setItem('portal_user', JSON.stringify(this.user))
        return this.user
      } catch (error) {
        this.error = error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    async verify(expectedRole = '') {
      // expectedRole 用于防止患者 token 访问医生工作台，或医生 token 访问患者中心。
      if (!this.token) return false
      if (this.verified && (!expectedRole || this.role === expectedRole)) return true
      try {
        const result = await portalAuthApi.me()
        this.user = {
          role: result.role,
          id: result.id,
          displayName: result.displayName,
          phone: result.phone
        }
        this.verified = true
        localStorage.setItem('portal_user', JSON.stringify(this.user))
        return !expectedRole || this.role === expectedRole
      } catch {
        this.clear()
        return false
      }
    },
    async logout() {
      try {
        if (this.token) {
          await portalAuthApi.logout()
        }
      } catch {
        // Local cleanup is still useful when the session already expired.
      } finally {
        this.clear()
      }
    },
    clear() {
      this.token = ''
      this.user = null
      this.verified = false
      localStorage.removeItem('portal_token')
      localStorage.removeItem('portal_user')
    }
  }
})
