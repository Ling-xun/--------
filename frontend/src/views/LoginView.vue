<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Hospital, LockKeyhole, LogIn, UserRound } from 'lucide-vue-next'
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
        <div>
          <strong>门诊挂号</strong>
          <span>排班、号源、预约统一管理</span>
        </div>
        <div>
          <strong>后台管理</strong>
          <span>管理员账号登录后进入系统</span>
        </div>
      </div>
    </section>

    <section class="login-panel" aria-labelledby="login-title">
      <div class="login-card">
        <div class="login-heading">
          <p class="eyebrow">Administrator</p>
          <h1 id="login-title">管理员登录</h1>
        </div>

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
