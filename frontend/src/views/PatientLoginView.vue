<script setup>
// 患者登录页面：使用手机号和密码进入患者中心查看自己的预约。
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Hospital, LockKeyhole, LogIn, Stethoscope, UserRound } from 'lucide-vue-next'
import { usePortalAuthStore } from '../store/portalAuth'
import { formatPhone, isPhoneValid, normalizePhone } from '../utils/format'

const route = useRoute()
const router = useRouter()
const portalAuth = usePortalAuthStore()
const formError = ref('')

const form = reactive({
  phone: '',
  password: ''
})

async function submit() {
  formError.value = ''
  if (!isPhoneValid(form.phone)) {
    formError.value = '请输入1开头的11位手机号'
    return
  }
  try {
    await portalAuth.loginPatient({
      phone: normalizePhone(form.phone),
      password: form.password
    })
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/patient'
    await router.replace(redirect)
  } catch (error) {
    formError.value = error.message
  }
}

function onPhoneInput(event) {
  form.phone = formatPhone(event.target.value)
}
</script>

<template>
  <main class="login-page">
    <section class="login-visual patient-login-visual">
      <div class="login-brand">
        <Hospital :size="32" />
        <div>
          <strong>病人登录</strong>
          <span>Patient Portal</span>
        </div>
      </div>
      <div class="login-metrics">
        <RouterLink to="/" class="login-metric-link">
          <strong>继续挂号</strong>
          <span>无需登录也可以提交预约</span>
        </RouterLink>
        <RouterLink to="/doctor/login" class="login-metric-link">
          <strong>医生入口</strong>
          <span>医生查看自己的预约安排</span>
        </RouterLink>
      </div>
    </section>

    <section class="login-panel" aria-labelledby="patient-login-title">
      <div class="login-card">
        <div class="login-heading">
          <p class="eyebrow">Patient</p>
          <h1 id="patient-login-title">病人登录</h1>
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
            <span>手机号</span>
            <div class="input-with-icon">
              <UserRound :size="18" />
              <input
                v-model="form.phone"
                class="input plain"
                autocomplete="tel"
                required
                maxlength="13"
                inputmode="numeric"
                placeholder="191 9285 2121"
                pattern="1[0-9]{2} [0-9]{4} [0-9]{4}"
                @input="onPhoneInput"
              />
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
                maxlength="80"
              />
            </div>
          </label>

          <div v-if="formError || portalAuth.error" class="alert">{{ formError || portalAuth.error }}</div>

          <button class="btn primary login-submit" type="submit" :disabled="portalAuth.loading">
            <LogIn :size="18" />
            {{ portalAuth.loading ? '登录中' : '进入病人中心' }}
          </button>

          <p class="login-hint">示例：13900000001 / 123456</p>
        </form>
      </div>
    </section>
  </main>
</template>
