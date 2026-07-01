<script setup>
// 医生登录页面：使用手机号和密码进入医生工作台。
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
    await portalAuth.loginDoctor({
      phone: normalizePhone(form.phone),
      password: form.password
    })
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/doctor'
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
    <section class="login-visual doctor-login-visual">
      <div class="login-brand">
        <Hospital :size="32" />
        <div>
          <strong>医生登录</strong>
          <span>Doctor Workbench</span>
        </div>
      </div>
      <div class="login-metrics">
        <RouterLink to="/patient/login" class="login-metric-link">
          <strong>病人入口</strong>
          <span>查看自己的预约记录</span>
        </RouterLink>
        <RouterLink to="/admin/login" class="login-metric-link">
          <strong>管理员入口</strong>
          <span>管理科室、医生、排班和预约</span>
        </RouterLink>
      </div>
    </section>

    <section class="login-panel" aria-labelledby="doctor-login-title">
      <div class="login-card">
        <div class="login-heading">
          <p class="eyebrow">Doctor</p>
          <h1 id="doctor-login-title">医生登录</h1>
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
            {{ portalAuth.loading ? '登录中' : '进入医生工作台' }}
          </button>

          <p class="login-hint">示例：13800000001 / 123456</p>
        </form>
      </div>
    </section>
  </main>
</template>
