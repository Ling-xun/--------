<script setup>
// 排班管理页面：维护医生出诊日期、时段、总号源和启用状态。
import { onMounted, reactive, ref } from 'vue'
import { Edit, Plus, Search, Trash2 } from 'lucide-vue-next'
import { doctorApi, scheduleApi } from '../../api'
import ModalPanel from '../../components/ModalPanel.vue'
import PageHeader from '../../components/PageHeader.vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { periodLabel, remainingSlots, today } from '../../utils/format'

const schedules = ref([])
const doctors = ref([])
const loading = ref(false)
const error = ref('')
const showModal = ref(false)
const editingId = ref(null)

const filters = reactive({
  doctorId: '',
  from: '',
  to: ''
})

const form = reactive({
  doctorId: '',
  workDate: today(),
  period: 'MORNING',
  totalSlots: 20,
  enabled: true
})

function resetForm() {
  editingId.value = null
  form.doctorId = doctors.value[0]?.id || ''
  form.workDate = today()
  form.period = 'MORNING'
  form.totalSlots = 20
  form.enabled = true
}

async function loadDoctors() {
  doctors.value = await doctorApi.list()
}

async function loadSchedules() {
  loading.value = true
  error.value = ''
  try {
    const params = {}
    if (filters.doctorId) params.doctorId = filters.doctorId
    if (filters.from) params.from = filters.from
    if (filters.to) params.to = filters.to
    schedules.value = await scheduleApi.list(params)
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

function openEdit(item) {
  editingId.value = item.id
  form.doctorId = item.doctor?.id || ''
  form.workDate = item.workDate
  form.period = item.period
  form.totalSlots = item.totalSlots
  form.enabled = item.enabled
  showModal.value = true
}

async function save() {
  error.value = ''
  try {
    const payload = {
      ...form,
      doctorId: Number(form.doctorId),
      totalSlots: Number(form.totalSlots)
    }
    if (editingId.value) {
      await scheduleApi.update(editingId.value, payload)
    } else {
      await scheduleApi.create(payload)
    }
    showModal.value = false
    await loadSchedules()
  } catch (err) {
    error.value = err.message
  }
}

async function remove(item) {
  if (!window.confirm(`确认删除 ${item.doctor?.name || ''} 的排班？`)) return
  try {
    await scheduleApi.remove(item.id)
    await loadSchedules()
  } catch (err) {
    error.value = err.message
  }
}

onMounted(async () => {
  await loadDoctors()
  await loadSchedules()
})
</script>

<template>
  <section class="page">
    <PageHeader title="排班管理" subtitle="维护医生每日出诊时段和号源数量">
      <button class="btn primary" type="button" @click="openCreate">
        <Plus :size="17" />
        新增排班
      </button>
    </PageHeader>

    <div v-if="error" class="alert">{{ error }}</div>

    <section class="panel toolbar">
      <div class="filters">
        <label class="field">
          <span>医生</span>
          <select v-model="filters.doctorId" class="select">
            <option value="">全部医生</option>
            <option v-for="item in doctors" :key="item.id" :value="item.id">{{ item.name }}</option>
          </select>
        </label>
        <label class="field">
          <span>开始日期</span>
          <input v-model="filters.from" class="input" type="date" />
        </label>
        <label class="field">
          <span>结束日期</span>
          <input v-model="filters.to" class="input" type="date" />
        </label>
      </div>
      <button class="btn" type="button" @click="loadSchedules">
        <Search :size="17" />
        查询
      </button>
    </section>

    <section class="panel">
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>日期</th>
              <th>时段</th>
              <th>医生</th>
              <th>科室</th>
              <th>号源</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in schedules" :key="item.id">
              <td>{{ item.workDate }}</td>
              <td>{{ periodLabel[item.period] }}</td>
              <td>{{ item.doctor?.name || '-' }}</td>
              <td>{{ item.doctor?.department?.name || '-' }}</td>
              <td>{{ item.bookedSlots }} / {{ item.totalSlots }}，余 {{ remainingSlots(item) }}</td>
              <td>
                <StatusBadge :label="item.enabled ? '开放' : '关闭'" :tone="item.enabled ? 'success' : 'neutral'" />
              </td>
              <td>
                <div class="button-row">
                  <button class="btn icon" type="button" title="编辑" @click="openEdit(item)">
                    <Edit :size="16" />
                  </button>
                  <button class="btn icon danger" type="button" title="删除" @click="remove(item)">
                    <Trash2 :size="16" />
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-if="!loading && schedules.length === 0" class="empty-state">暂无排班数据</div>
    </section>

    <ModalPanel v-if="showModal" :title="editingId ? '编辑排班' : '新增排班'" @close="showModal = false">
      <form class="form-grid" @submit.prevent="save">
        <label class="field">
          <span>医生</span>
          <select v-model="form.doctorId" class="select" required>
            <option value="" disabled>请选择医生</option>
            <option v-for="item in doctors" :key="item.id" :value="item.id">
              {{ item.name }} · {{ item.department?.name || '未分配科室' }}
            </option>
          </select>
        </label>
        <label class="field">
          <span>日期</span>
          <input v-model="form.workDate" class="input" type="date" required />
        </label>
        <label class="field">
          <span>时段</span>
          <select v-model="form.period" class="select">
            <option value="MORNING">上午</option>
            <option value="AFTERNOON">下午</option>
            <option value="EVENING">晚上</option>
          </select>
        </label>
        <label class="field">
          <span>总号源</span>
          <input v-model.number="form.totalSlots" class="input" type="number" min="1" required />
        </label>
        <label class="field">
          <span>开放状态</span>
          <input v-model="form.enabled" type="checkbox" />
        </label>
        <div class="button-row span-2">
          <button class="btn" type="button" @click="showModal = false">取消</button>
          <button class="btn primary" type="submit">保存</button>
        </div>
      </form>
    </ModalPanel>
  </section>
</template>
