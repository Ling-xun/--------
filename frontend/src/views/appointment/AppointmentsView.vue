<script setup>
// 现场挂号页面：后台人员可创建预约、取消预约、完成接诊并分页筛选记录。
import { computed, onMounted, reactive, ref } from 'vue'
import { CheckCircle2, Plus, Search, XCircle } from 'lucide-vue-next'
import { appointmentApi, patientApi, scheduleApi } from '../../api'
import ModalPanel from '../../components/ModalPanel.vue'
import PageHeader from '../../components/PageHeader.vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { maskPhone, money, periodLabel, remainingSlots, statusLabel, statusTone, today } from '../../utils/format'

const appointments = ref([])
const patients = ref([])
const schedules = ref([])
const loading = ref(false)
const error = ref('')
const showModal = ref(false)
const pagination = reactive({
  page: 0,
  size: 10,
  total: 0,
  totalPages: 0
})

const filters = reactive({
  status: '',
  visitDate: '',
  patientId: ''
})

const form = reactive({
  patientId: '',
  scheduleId: '',
  note: ''
})

const availableSchedules = computed(() =>
  schedules.value.filter((item) => item.enabled && remainingSlots(item) > 0)
)

function resetForm() {
  form.patientId = patients.value[0]?.id || ''
  form.scheduleId = availableSchedules.value[0]?.id || ''
  form.note = ''
}

function scheduleText(item) {
  return `${item.workDate} ${periodLabel[item.period]} · ${item.doctor?.name || '-'} · 余 ${remainingSlots(item)}`
}

async function loadPatients() {
  patients.value = await patientApi.list()
}

async function loadSchedules() {
  schedules.value = await scheduleApi.list({ from: today() })
}

async function loadAppointments(page = pagination.page) {
  loading.value = true
  error.value = ''
  try {
    const params = { page, size: pagination.size }
    if (filters.status) params.status = filters.status
    if (filters.visitDate) params.visitDate = filters.visitDate
    if (filters.patientId) params.patientId = filters.patientId
    const result = await appointmentApi.page(params)
    appointments.value = result.records
    pagination.page = result.page
    pagination.size = result.size
    pagination.total = result.total
    pagination.totalPages = result.totalPages
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

function openCreate() {
  resetForm()
  showModal.value = true
}

async function save() {
  error.value = ''
  try {
    await appointmentApi.create({
      patientId: Number(form.patientId),
      scheduleId: Number(form.scheduleId),
      note: form.note
    })
    showModal.value = false
    await Promise.all([loadAppointments(0), loadSchedules()])
  } catch (err) {
    error.value = err.message
  }
}

async function cancel(item) {
  if (!window.confirm(`确认取消预约：${item.appointmentNo}？`)) return
  try {
    await appointmentApi.cancel(item.id)
    await Promise.all([loadAppointments(), loadSchedules()])
  } catch (err) {
    error.value = err.message
  }
}

async function complete(item) {
  try {
    await appointmentApi.complete(item.id)
    await loadAppointments()
  } catch (err) {
    error.value = err.message
  }
}

onMounted(async () => {
  await Promise.all([loadPatients(), loadSchedules()])
  await loadAppointments(0)
})
</script>

<template>
  <section class="page">
    <PageHeader title="挂号预约" subtitle="创建挂号记录，并处理取消、就诊完成状态">
      <button class="btn primary" type="button" @click="openCreate">
        <Plus :size="17" />
        新增预约
      </button>
    </PageHeader>

    <div v-if="error" class="alert">{{ error }}</div>

    <section class="panel toolbar">
      <div class="filters">
        <label class="field">
          <span>状态</span>
          <select v-model="filters.status" class="select">
            <option value="">全部状态</option>
            <option value="BOOKED">已预约</option>
            <option value="CANCELLED">已取消</option>
            <option value="COMPLETED">已完成</option>
          </select>
        </label>
        <label class="field">
          <span>就诊日期</span>
          <input v-model="filters.visitDate" class="input" type="date" />
        </label>
        <label class="field">
          <span>患者</span>
          <select v-model="filters.patientId" class="select">
            <option value="">全部患者</option>
            <option v-for="item in patients" :key="item.id" :value="item.id">
              {{ item.name }} · {{ maskPhone(item.phone) }}
            </option>
          </select>
        </label>
      </div>
      <button class="btn" type="button" @click="loadAppointments(0)">
        <Search :size="17" />
        查询
      </button>
    </section>

    <section class="panel">
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>预约号</th>
              <th>患者</th>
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
              <td>{{ item.patient?.name || '-' }}</td>
              <td>{{ item.doctor?.name || '-' }}</td>
              <td>{{ item.doctor?.department?.name || '-' }}</td>
              <td>{{ item.visitDate }} {{ periodLabel[item.period] }}</td>
              <td>{{ money(item.fee) }}</td>
              <td>
                <StatusBadge :label="statusLabel[item.status]" :tone="statusTone[item.status]" />
              </td>
              <td>
                <div class="button-row">
                  <button
                    class="btn icon"
                    type="button"
                    title="完成"
                    :disabled="item.status !== 'BOOKED'"
                    @click="complete(item)"
                  >
                    <CheckCircle2 :size="16" />
                  </button>
                  <button
                    class="btn icon danger"
                    type="button"
                    title="取消"
                    :disabled="item.status !== 'BOOKED'"
                    @click="cancel(item)"
                  >
                    <XCircle :size="16" />
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-if="!loading && appointments.length === 0" class="empty-state">暂无预约数据</div>
      <div class="pagination-bar">
        <span>共 {{ pagination.total }} 条</span>
        <div class="button-row">
          <button class="btn" type="button" :disabled="pagination.page <= 0" @click="loadAppointments(pagination.page - 1)">
            上一页
          </button>
          <span>第 {{ pagination.page + 1 }} / {{ Math.max(pagination.totalPages, 1) }} 页</span>
          <button
            class="btn"
            type="button"
            :disabled="pagination.page + 1 >= pagination.totalPages"
            @click="loadAppointments(pagination.page + 1)"
          >
            下一页
          </button>
        </div>
      </div>
    </section>

    <ModalPanel v-if="showModal" title="新增预约" @close="showModal = false">
      <form class="form-grid" @submit.prevent="save">
        <label class="field">
          <span>患者</span>
          <select v-model="form.patientId" class="select" required>
            <option value="" disabled>请选择患者</option>
            <option v-for="item in patients" :key="item.id" :value="item.id">
              {{ item.name }} · {{ maskPhone(item.phone) }}
            </option>
          </select>
        </label>
        <label class="field">
          <span>排班</span>
          <select v-model="form.scheduleId" class="select" required>
            <option value="" disabled>请选择排班</option>
            <option v-for="item in availableSchedules" :key="item.id" :value="item.id">{{ scheduleText(item) }}</option>
          </select>
        </label>
        <label class="field span-2">
          <span>备注</span>
          <textarea v-model.trim="form.note" class="textarea" maxlength="300" />
        </label>
        <div class="button-row span-2">
          <button class="btn" type="button" @click="showModal = false">取消</button>
          <button class="btn primary" type="submit">保存</button>
        </div>
      </form>
    </ModalPanel>
  </section>
</template>
