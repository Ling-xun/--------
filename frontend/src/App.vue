<script setup>
// 后台管理主布局组件：根据路由 meta 决定显示管理框架还是公共页面。
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  CalendarClock,
  CalendarPlus,
  ClipboardList,
  FileClock,
  Hospital,
  LayoutDashboard,
  LogOut,
  Stethoscope,
  UserRound,
  UsersRound
} from 'lucide-vue-next'
import { useAuthStore } from './store/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

// 侧边栏菜单集中声明，roles 控制不同后台角色可见的功能入口。
const navItems = [
  { to: '/dashboard', label: '管理看板', icon: LayoutDashboard, roles: ['ADMIN'] },
  { to: '/departments', label: '科室管理', icon: Hospital, roles: ['ADMIN'] },
  { to: '/doctors', label: '医生管理', icon: Stethoscope, roles: ['ADMIN'] },
  { to: '/patients', label: '患者管理', icon: UsersRound, roles: ['ADMIN', 'REGISTRAR'] },
  { to: '/schedules', label: '排班管理', icon: CalendarClock, roles: ['ADMIN'] },
  { to: '/appointments', label: '现场挂号', icon: CalendarPlus, roles: ['ADMIN', 'REGISTRAR'] },
  { to: '/operation-logs', label: '操作日志', icon: FileClock, roles: ['ADMIN'] }
]

const title = computed(() => route.meta.title || '医院挂号管理系统')
const publicLayout = computed(() => Boolean(route.meta.publicLayout))
const visibleNavItems = computed(() => {
  // 挂号员只显示患者管理和现场挂号，管理员可看到全部后台模块。
  const role = auth.admin?.role || 'ADMIN'
  return navItems.filter((item) => item.roles.includes(role))
})

async function logout() {
  await auth.logout()
  await router.replace('/admin/login')
}
</script>

<template>
  <RouterView v-if="publicLayout" />

  <div v-else class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <ClipboardList :size="24" />
        <div>
          <strong>医院挂号</strong>
          <span>管理系统</span>
        </div>
      </div>

      <nav class="nav-list" aria-label="主导航">
        <RouterLink v-for="item in visibleNavItems" :key="item.to" :to="item.to" class="nav-link">
          <component :is="item.icon" :size="19" />
          <span>{{ item.label }}</span>
        </RouterLink>
      </nav>
    </aside>

    <main class="main-area">
      <header class="topbar">
        <div>
          <p class="eyebrow">Hospital Registration</p>
          <h1>{{ title }}</h1>
        </div>
        <div class="top-actions">
          <div class="admin-chip">
            <UserRound :size="17" />
            <span>{{ auth.admin?.displayName || '管理员' }}</span>
          </div>
          <button class="btn" type="button" @click="logout">
            <LogOut :size="17" />
            退出
          </button>
        </div>
      </header>

      <RouterView />
    </main>
  </div>
</template>
