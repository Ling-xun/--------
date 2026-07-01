import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { usePortalAuthStore } from './store/portalAuth'
import './assets/styles.css'

const pinia = createPinia()

createApp(App).use(pinia).use(router).mount('#app')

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
