import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import UserHomeView from '../views/user/UserHomeView.vue'
import DashboardView from '../views/admin/DashboardView.vue'
import DepartmentsView from '../views/department/DepartmentsView.vue'
import DoctorsView from '../views/doctor/DoctorsView.vue'
import PatientsView from '../views/patient/PatientsView.vue'
import SchedulesView from '../views/schedule/SchedulesView.vue'
import AppointmentsView from '../views/appointment/AppointmentsView.vue'
import { useAuthStore } from '../store/auth'

const routes = [
  { path: '/', name: 'user-home', component: UserHomeView, meta: { title: '用户挂号', publicLayout: true } },
  { path: '/user', redirect: '/' },
  { path: '/admin', redirect: '/dashboard' },
  { path: '/login', redirect: '/admin/login' },
  { path: '/admin/login', name: 'login', component: LoginView, meta: { title: '管理员登录', publicLayout: true } },
  { path: '/dashboard', name: 'dashboard', component: DashboardView, meta: { title: '管理看板', requiresAuth: true } },
  { path: '/departments', name: 'departments', component: DepartmentsView, meta: { title: '科室管理', requiresAuth: true } },
  { path: '/doctors', name: 'doctors', component: DoctorsView, meta: { title: '医生管理', requiresAuth: true } },
  { path: '/patients', name: 'patients', component: PatientsView, meta: { title: '患者管理', requiresAuth: true } },
  { path: '/schedules', name: 'schedules', component: SchedulesView, meta: { title: '排班管理', requiresAuth: true } },
  { path: '/appointments', name: 'appointments', component: AppointmentsView, meta: { title: '挂号预约', requiresAuth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth) {
    if (!auth.isLoggedIn) {
      return { name: 'login', query: { redirect: to.fullPath } }
    }
    const verified = await auth.verify()
    if (!verified) {
      return { name: 'login', query: { redirect: to.fullPath } }
    }
  }
  if (to.name === 'login' && auth.isLoggedIn) {
    const verified = await auth.verify()
    if (verified) {
      return { name: 'dashboard' }
    }
  }
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
