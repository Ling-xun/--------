<script setup>
// 医生工作台页面：医生登录后查看自己的排班和预约，并完成接诊操作。
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { CalendarClock, CheckCircle2, Hospital, LogOut, RefreshCw, Search, Stethoscope } from 'lucide-vue-next'
import { useRouter } from 'vue-router'
import { doctorPortalApi, publicApi } from '../../api'
import StatusBadge from '../../components/StatusBadge.vue'
import { formatPhone, money, periodLabel, remainingSlots, statusLabel, statusTone, today } from '../../utils/format'
import { usePortalAuthStore } from '../../store/portalAuth'

const router = useRouter()
const portalAuth = usePortalAuthStore()
const doctors = ref([])
const schedules = ref([])
const appointments = ref([])
const error = ref('')
const success = ref('')
const loading = ref(false)
const selectedDoctorId = ref('')

const form = reactive({
  from: today(),
  to: '',
  status: ''
})

const selectedDoctor = computed(() =>
  doctors.value.find((item) => item.id === Number(selectedDoctorId.value)) || portalAuth.user
)

const appointmentStats = computed(() => {
  const booked = appointments.value.filter((item) => item.status === 'BOOKED').length
  const completed = appointments.value.filter((item) => item.status === 'COMPLETED').length
  const cancelled = appointments.value.filter((item) => item.status === 'CANCELLED').length
  return { booked, completed, cancelled }
})

function doctorParams() {
  return {
    status: form.status || undefined,
    from: form.from || undefined,
    to: form.to || undefined
  }
}

async function loadDoctors() {
  doctors.value = await publicApi.doctors()
  selectedDoctorId.value = portalAuth.user?.id || ''
}

async function loadSchedules() {
  if (!selectedDoctorId.value) {
    schedules.value = []
    return
  }
  schedules.value = await publicApi.schedules({
    doctorId: selectedDoctorId.value,
    from: today()
  })
}

async function loadAppointments() {
  error.value = ''
  success.value = ''
  if (!selectedDoctorId.value) {
    error.value = '请先登录医生账号'
    return
  }
  loading.value = true
  try {
    appointments.value = await doctorPortalApi.appointments(doctorParams())
  } catch (err) {
    appointments.value = []
    error.value = err.message
  } finally {
    loading.value = false
  }
}

async function completeAppointment(item) {
  error.value = ''
  success.value = ''
  try {
    await doctorPortalApi.completeAppointment(item.id)
    success.value = `已完成预约：${item.appointmentNo}`
    await loadAppointments()
  } catch (err) {
    error.value = err.message
  }
}

async function logout() {
  await portalAuth.logout()
  await router.replace('/doctor/login')
}

watch(selectedDoctorId, async () => {
  appointments.value = []
  await loadSchedules()
})

onMounted(async () => {
  selectedDoctorId.value = portalAuth.user?.id || ''
  try {
    await loadDoctors()
    await loadSchedules()
    await loadAppointments()
  } catch (err) {
    error.value = err.message
  }
})
</script>

<template>
  <main class="doctor-system">
    <header class="user-header">
      <RouterLink to="/" class="user-brand">
        <Hospital :size="28" />
        <div>
          <strong>医院挂号服务</strong>
          <span>医生工作台</span>
        </div>
      </RouterLink>

      <nav class="role-nav" aria-label="人员入口">
        <span class="role-link role-current">
          <Stethoscope :size="16" />
          医生
        </span>
        <button class="role-link button-like" type="button" @click="logout">
          <LogOut :size="16" />
          退出
        </button>
      </nav>
    </header>

    <section class="doctor-hero">
      <div>
        <p class="eyebrow">Doctor Workbench</p>
        <h1>医生工作台</h1>
        <p>查看本人预约、今日排班和就诊状态，完成接诊后及时更新记录。</p>
      </div>
    </section>

    <section class="user-content">
      <div v-if="error" class="alert">{{ error }}</div>
      <div v-if="success" class="success-alert">{{ success }}</div>

      <section class="doctor-layout">
        <aside class="doctor-side">
          <section class="panel">
            <div class="section-title">
              <Stethoscope :size="20" />
              <h2>医生身份</h2>
            </div>
            <form class="lookup-form" @submit.prevent="loadAppointments">
              <div class="identity-card">
                <strong>{{ portalAuth.user?.displayName || selectedDoctor?.name || '医生' }}</strong>
                <span>{{ selectedDoctor?.department?.name || '医生账号' }} · {{ formatPhone(portalAuth.user?.phone) }}</span>
              </div>
              <label class="field">
                <span>开始日期</span>
                <input v-model="form.from" class="input" type="date" />
              </label>
              <label class="field">
                <span>结束日期</span>
                <input v-model="form.to" class="input" type="date" />
              </label>
              <label class="field">
                <span>预约状态</span>
                <select v-model="form.status" class="select">
                  <option value="">全部状态</option>
                  <option value="BOOKED">已预约</option>
                  <option value="COMPLETED">已完成</option>
                  <option value="CANCELLED">已取消</option>
                </select>
              </label>
              <button class="btn primary" type="submit" :disabled="loading">
                <Search :size="17" />
                {{ loading ? '查询中' : '查询预约' }}
              </button>
            </form>
          </section>

          <section class="panel">
            <div class="section-title">
              <CalendarClock :size="20" />
              <h2>近期排班</h2>
            </div>
            <div class="doctor-schedule-list">
              <article v-for="item in schedules" :key="item.id" class="schedule-mini">
                <strong>{{ item.workDate }} {{ periodLabel[item.period] }}</strong>
                <span>余号 {{ remainingSlots(item) }} / {{ item.totalSlots }}</span>
              </article>
              <div v-if="schedules.length === 0" class="empty-state compact">暂无开放排班</div>
            </div>
          </section>
        </aside>

        <section class="doctor-main">
          <div class="doctor-summary">
            <article class="stat-card compact">
              <span>待接诊</span>
              <strong>{{ appointmentStats.booked }}</strong>
            </article>
            <article class="stat-card compact">
              <span>已完成</span>
              <strong>{{ appointmentStats.completed }}</strong>
            </article>
            <article class="stat-card compact">
              <span>已取消</span>
              <strong>{{ appointmentStats.cancelled }}</strong>
            </article>
          </div>

          <section class="panel">
            <div class="toolbar">
              <div>
                <strong>{{ selectedDoctor?.name || '医生' }} 的预约</strong>
                <p class="eyebrow">按日期和时段排序</p>
              </div>
              <button class="btn" type="button" @click="loadAppointments">
                <RefreshCw :size="17" />
                刷新
              </button>
            </div>

            <div class="table-wrap doctor-table-wrap">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>预约号</th>
                    <th>患者</th>
                    <th>手机号</th>
                    <th>就诊时间</th>
                    <th>费用</th>
                    <th>状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in appointments" :key="item.id">
                    <td>{{ item.appointmentNo }}</td>
                    <td>{{ item.patient?.name || '-' }}</td>
                    <td>{{ formatPhone(item.patient?.phone) || '-' }}</td>
                    <td>{{ item.visitDate }} {{ periodLabel[item.period] }}</td>
                    <td>{{ money(item.fee) }}</td>
                    <td>
                      <StatusBadge :label="statusLabel[item.status]" :tone="statusTone[item.status]" />
                    </td>
                    <td>
                      <button
                        class="btn icon"
                        type="button"
                        title="完成接诊"
                        :disabled="item.status !== 'BOOKED'"
                        @click="completeAppointment(item)"
                      >
                        <CheckCircle2 :size="16" />
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div v-if="!loading && appointments.length === 0" class="empty-state">暂无预约数据</div>
          </section>
        </section>
      </section>
    </section>
  </main>
</template>
