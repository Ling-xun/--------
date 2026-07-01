import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import PatientLoginView from '../views/PatientLoginView.vue'
import DoctorLoginView from '../views/DoctorLoginView.vue'
import UserHomeView from '../views/user/UserHomeView.vue'
import DoctorWorkbenchView from '../views/doctor/DoctorWorkbenchView.vue'
import PatientPortalView from '../views/patient/PatientPortalView.vue'
import DashboardView from '../views/admin/DashboardView.vue'
import DepartmentsView from '../views/department/DepartmentsView.vue'
import DoctorsView from '../views/doctor/DoctorsView.vue'
import PatientsView from '../views/patient/PatientsView.vue'
import SchedulesView from '../views/schedule/SchedulesView.vue'
import AppointmentsView from '../views/appointment/AppointmentsView.vue'
import OperationLogsView from '../views/admin/OperationLogsView.vue'
import { useAuthStore } from '../store/auth'
import { usePortalAuthStore } from '../store/portalAuth'

const routes = [
  // publicLayout 表示使用患者/医生端的简洁布局；requiresAuth 表示需要后台管理员登录。
  { path: '/', name: 'user-home', component: UserHomeView, meta: { title: '用户挂号', publicLayout: true } },
  { path: '/user', redirect: '/patient/login' },
  { path: '/patient/login', name: 'patient-login', component: PatientLoginView, meta: { title: '病人登录', publicLayout: true } },
  { path: '/patient', name: 'patient-portal', component: PatientPortalView, meta: { title: '病人中心', publicLayout: true, portalRole: 'PATIENT' } },
  { path: '/doctor/login', name: 'doctor-login', component: DoctorLoginView, meta: { title: '医生登录', publicLayout: true } },
  { path: '/doctor', name: 'doctor-workbench', component: DoctorWorkbenchView, meta: { title: '医生工作台', publicLayout: true, portalRole: 'DOCTOR' } },
  { path: '/admin', redirect: '/dashboard' },
  { path: '/login', redirect: '/admin/login' },
  { path: '/admin/login', name: 'login', component: LoginView, meta: { title: '管理员登录', publicLayout: true } },
  { path: '/dashboard', name: 'dashboard', component: DashboardView, meta: { title: '管理看板', requiresAuth: true, adminRoles: ['ADMIN'] } },
  { path: '/departments', name: 'departments', component: DepartmentsView, meta: { title: '科室管理', requiresAuth: true, adminRoles: ['ADMIN'] } },
  { path: '/doctors', name: 'doctors', component: DoctorsView, meta: { title: '医生管理', requiresAuth: true, adminRoles: ['ADMIN'] } },
  { path: '/patients', name: 'patients', component: PatientsView, meta: { title: '患者管理', requiresAuth: true, adminRoles: ['ADMIN', 'REGISTRAR'] } },
  { path: '/schedules', name: 'schedules', component: SchedulesView, meta: { title: '排班管理', requiresAuth: true, adminRoles: ['ADMIN'] } },
  { path: '/appointments', name: 'appointments', component: AppointmentsView, meta: { title: '现场挂号', requiresAuth: true, adminRoles: ['ADMIN', 'REGISTRAR'] } },
  { path: '/operation-logs', name: 'operation-logs', component: OperationLogsView, meta: { title: '操作日志', requiresAuth: true, adminRoles: ['ADMIN'] } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

function portalHomeName(role) {
  return role === 'DOCTOR' ? 'doctor-workbench' : 'patient-portal'
}

function portalLoginName(role) {
  return role === 'DOCTOR' ? 'doctor-login' : 'patient-login'
}

function isPortalLogin(name) {
  return name === 'patient-login' || name === 'doctor-login'
}

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  const portalAuth = usePortalAuthStore()
  // 患者中心和医生工作台先校验门户 token，并根据路由要求限制角色。
  if (to.meta.portalRole) {
    const expectedRole = String(to.meta.portalRole)
    const verified = await portalAuth.verify()
    if (!verified) {
      return { name: portalLoginName(expectedRole), query: { redirect: to.fullPath } }
    }
    if (portalAuth.role !== expectedRole) {
      return { name: portalHomeName(portalAuth.role) }
    }
  }
  if (isPortalLogin(to.name) && portalAuth.isLoggedIn) {
    const verified = await portalAuth.verify()
    if (verified) {
      return { name: portalHomeName(portalAuth.role) }
    }
  }
  if (to.meta.requiresAuth) {
    // 管理后台路由需要管理员 token；不同页面再通过 adminRoles 做角色授权。
    if (!auth.isLoggedIn) {
      return { name: 'login', query: { redirect: to.fullPath } }
    }
    const verified = await auth.verify()
    if (!verified) {
      return { name: 'login', query: { redirect: to.fullPath } }
    }
    if (to.meta.adminRoles && !to.meta.adminRoles.includes(auth.admin?.role || 'ADMIN')) {
      return { name: 'appointments' }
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
