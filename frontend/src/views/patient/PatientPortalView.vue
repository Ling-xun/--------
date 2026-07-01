<script setup>
// 患者中心页面：患者登录后查看个人预约、按条件筛选并取消未就诊预约。
import { computed, onMounted, reactive, ref } from 'vue'
import { CalendarCheck2, Hospital, LogOut, Plus, RefreshCw, UserRound, XCircle } from 'lucide-vue-next'
import { useRouter } from 'vue-router'
import { patientPortalApi } from '../../api'
import StatusBadge from '../../components/StatusBadge.vue'
import { money, periodLabel, statusLabel, statusTone, today } from '../../utils/format'
import { usePortalAuthStore } from '../../store/portalAuth'

const router = useRouter()
const portalAuth = usePortalAuthStore()
const appointments = ref([])
const loading = ref(false)
const error = ref('')
const success = ref('')

const filters = reactive({
  status: '',
  from: '',
  to: ''
})

const stats = computed(() => ({
  booked: appointments.value.filter((item) => item.status === 'BOOKED').length,
  completed: appointments.value.filter((item) => item.status === 'COMPLETED').length,
  cancelled: appointments.value.filter((item) => item.status === 'CANCELLED').length
}))

async function loadAppointments() {
  loading.value = true
  error.value = ''
  try {
    const params = {}
    if (filters.status) params.status = filters.status
    if (filters.from) params.from = filters.from
    if (filters.to) params.to = filters.to
    appointments.value = await patientPortalApi.appointments(params)
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

async function cancelAppointment(item) {
  if (!window.confirm(`确认取消预约：${item.appointmentNo}？`)) return
  error.value = ''
  success.value = ''
  try {
    await patientPortalApi.cancelAppointment(item.id)
    success.value = `已取消预约：${item.appointmentNo}`
    await loadAppointments()
  } catch (err) {
    error.value = err.message
  }
}

async function logout() {
  await portalAuth.logout()
  await router.replace('/patient/login')
}

onMounted(loadAppointments)
</script>

<template>
  <main class="patient-system">
    <header class="user-header">
      <RouterLink to="/patient" class="user-brand">
        <Hospital :size="28" />
        <div>
          <strong>病人中心</strong>
          <span>{{ portalAuth.user?.displayName || 'Patient Portal' }}</span>
        </div>
      </RouterLink>

      <nav class="role-nav" aria-label="人员入口">
        <span class="role-link role-current">
          <UserRound :size="16" />
          病人
        </span>
        <button class="role-link button-like" type="button" @click="logout">
          <LogOut :size="16" />
          退出
        </button>
      </nav>
    </header>

    <section class="patient-hero">
      <div>
        <p class="eyebrow">Patient Portal</p>
        <h1>我的预约</h1>
        <p>查看挂号记录、就诊安排和当前状态，未就诊预约可在线取消。</p>
      </div>
    </section>

    <section class="user-content">
      <div v-if="error" class="alert">{{ error }}</div>
      <div v-if="success" class="success-alert">{{ success }}</div>

      <div class="doctor-summary">
        <article class="stat-card compact">
          <span>待就诊</span>
          <strong>{{ stats.booked }}</strong>
        </article>
        <article class="stat-card compact">
          <span>已完成</span>
          <strong>{{ stats.completed }}</strong>
        </article>
        <article class="stat-card compact">
          <span>已取消</span>
          <strong>{{ stats.cancelled }}</strong>
        </article>
      </div>

      <section class="panel toolbar">
        <div class="filters">
          <label class="field">
            <span>状态</span>
            <select v-model="filters.status" class="select">
              <option value="">全部状态</option>
              <option value="BOOKED">已预约</option>
              <option value="COMPLETED">已完成</option>
              <option value="CANCELLED">已取消</option>
            </select>
          </label>
          <label class="field">
            <span>开始日期</span>
            <input v-model="filters.from" class="input" type="date" :min="today()" />
          </label>
          <label class="field">
            <span>结束日期</span>
            <input v-model="filters.to" class="input" type="date" />
          </label>
        </div>
        <div class="button-row">
          <RouterLink to="/" class="btn">
            <Plus :size="17" />
            继续挂号
          </RouterLink>
          <button class="btn" type="button" @click="loadAppointments">
            <RefreshCw :size="17" />
            查询
          </button>
        </div>
      </section>

      <section class="panel">
        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th>预约号</th>
                <th>医生</th>
                <th>科室</th>
                <th>就诊时间</th>
                <th>费用</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in appointments" :key="item.id">
                <td>{{ item.appointmentNo }}</td>
                <td>{{ item.doctor?.name || '-' }}</td>
                <td>{{ item.doctor?.department?.name || '-' }}</td>
                <td>{{ item.visitDate }} {{ periodLabel[item.period] }}</td>
                <td>{{ money(item.fee) }}</td>
                <td>
                  <StatusBadge :label="statusLabel[item.status]" :tone="statusTone[item.status]" />
                </td>
                <td>
                  <button
                    class="btn icon danger"
                    type="button"
                    title="取消预约"
                    :disabled="item.status !== 'BOOKED'"
                    @click="cancelAppointment(item)"
                  >
                    <XCircle :size="16" />
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-if="!loading && appointments.length === 0" class="empty-state">
          <CalendarCheck2 :size="24" />
          <span>暂无预约记录</span>
        </div>
      </section>
    </section>
  </main>
</template>
