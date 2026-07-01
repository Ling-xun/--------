import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { usePortalAuthStore } from './store/portalAuth'
import './assets/styles.css'

// 前端应用入口：创建 Vue 应用、注册 Pinia 和 Router，并挂载到 index.html 的 #app。
const pinia = createPinia()

createApp(App).use(pinia).use(router).mount('#app')

// 监听其他标签页的门户登录状态变化，保证患者端/医生端多标签页行为一致。
window.addEventListener('storage', (event) => {
  if (!['portal_token', 'portal_user'].includes(event.key)) return

  const portalAuth = usePortalAuthStore(pinia)
  portalAuth.syncFromStorage()

  const currentRoute = router.currentRoute.value
  const requiredRole = currentRoute.meta.portalRole ? String(currentRoute.meta.portalRole) : ''
  if (!requiredRole) return

  if (!portalAuth.token) {
    router.replace({
      name: requiredRole === 'DOCTOR' ? 'doctor-login' : 'patient-login',
      query: { redirect: currentRoute.fullPath }
    })
    return
  }

  if (portalAuth.role && portalAuth.role !== requiredRole) {
    router.replace({ name: portalAuth.role === 'DOCTOR' ? 'doctor-workbench' : 'patient-portal' })
  }
})
