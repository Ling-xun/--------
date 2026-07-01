<script setup>
// 管理员登录页面：后台管理员或挂号员登录后进入管理系统。
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Hospital, LockKeyhole, LogIn, Stethoscope, UserRound } from 'lucide-vue-next'
import { useAuthStore } from '../store/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const formError = ref('')

const form = reactive({
  username: 'admin',
  password: ''
})

async function submit() {
  formError.value = ''
  try {
    await auth.login({
      username: form.username,
      password: form.password
    })
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard'
    await router.replace(redirect)
  } catch (error) {
    formError.value = error.message
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-visual">
      <div class="login-brand">
        <Hospital :size="32" />
        <div>
          <strong>医院挂号管理系统</strong>
          <span>Hospital Registration</span>
        </div>
      </div>
      <div class="login-metrics">
        <RouterLink to="/patient/login" class="login-metric-link">
          <strong>病人挂号</strong>
          <span>登录后查看自己的预约记录</span>
        </RouterLink>
        <RouterLink to="/doctor/login" class="login-metric-link">
          <strong>医生工作台</strong>
          <span>查看预约并更新接诊状态</span>
        </RouterLink>
      </div>
    </section>

    <section class="login-panel" aria-labelledby="login-title">
      <div class="login-card">
        <div class="login-heading">
          <p class="eyebrow">Administrator</p>
          <h1 id="login-title">管理员登录</h1>
        </div>

        <nav class="login-role-nav" aria-label="人员入口">
          <RouterLink to="/patient/login" class="role-link">
            <UserRound :size="16" />
            病人
          </RouterLink>
          <RouterLink to="/doctor/login" class="role-link">
            <Stethoscope :size="16" />
            医生
          </RouterLink>
          <RouterLink to="/admin/login" class="role-link">
            <LogIn :size="16" />
            管理员
          </RouterLink>
        </nav>

        <form class="login-form" @submit.prevent="submit">
          <label class="field">
            <span>管理员账号</span>
            <div class="input-with-icon">
              <UserRound :size="18" />
              <input v-model.trim="form.username" class="input plain" autocomplete="username" required />
            </div>
          </label>

          <label class="field">
            <span>密码</span>
            <div class="input-with-icon">
              <LockKeyhole :size="18" />
              <input
                v-model="form.password"
                class="input plain"
                type="password"
                autocomplete="current-password"
                required
              />
            </div>
          </label>

          <div v-if="formError || auth.error" class="alert">{{ formError || auth.error }}</div>

          <button class="btn primary login-submit" type="submit" :disabled="auth.loading">
            <LogIn :size="18" />
            {{ auth.loading ? '登录中' : '进入管理员界面' }}
          </button>

          <p class="login-hint">默认账号：admin，密码：admin123</p>
        </form>
      </div>
    </section>
  </main>
</template>
