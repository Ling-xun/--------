<script setup>
// 医生管理页面：维护医生资料、所属科室、挂号费、状态和门户登录密码。
import { onMounted, reactive, ref } from 'vue'
import { Edit, Plus, Search, Trash2 } from 'lucide-vue-next'
import { departmentApi, doctorApi } from '../../api'
import ModalPanel from '../../components/ModalPanel.vue'
import PageHeader from '../../components/PageHeader.vue'
import StatusBadge from '../../components/StatusBadge.vue'
import { doctorStatusLabel, formatPhone, isPhoneValid, maskPhone, money, normalizePhone } from '../../utils/format'

const doctors = ref([])
const departments = ref([])
const loading = ref(false)
const error = ref('')
const showModal = ref(false)
const editingId = ref(null)
const pagination = reactive({
  page: 0,
  size: 10,
  total: 0,
  totalPages: 0
})

const filters = reactive({
  departmentId: '',
  keyword: ''
})

const form = reactive({
  name: '',
  title: '',
  specialty: '',
  phone: '',
  password: '',
  consultationFee: 20,
  status: 'ACTIVE',
  departmentId: ''
})

function resetForm() {
  editingId.value = null
  form.name = ''
  form.title = ''
  form.specialty = ''
  form.phone = ''
  form.password = ''
  form.consultationFee = 20
  form.status = 'ACTIVE'
  form.departmentId = departments.value[0]?.id || ''
}

async function loadDepartments() {
  departments.value = await departmentApi.list()
}

async function loadDoctors(page = pagination.page) {
  loading.value = true
  error.value = ''
  try {
    const params = { page, size: pagination.size }
    if (filters.departmentId) params.departmentId = filters.departmentId
    if (filters.keyword) params.keyword = filters.keyword
    const result = await doctorApi.page(params)
    doctors.value = result.records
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

function openEdit(item) {
  editingId.value = item.id
  form.name = item.name
  form.title = item.title
  form.specialty = item.specialty || ''
  form.phone = formatPhone(item.phone || '')
  form.password = ''
  form.consultationFee = Number(item.consultationFee || 0)
  form.status = item.status
  form.departmentId = item.department?.id || ''
  showModal.value = true
}

async function save() {
  error.value = ''
  if (form.phone && !isPhoneValid(form.phone)) {
    error.value = '请输入1开头的11位手机号'
    return
  }
  try {
    const payload = {
      ...form,
      phone: form.phone ? normalizePhone(form.phone) : null,
      consultationFee: Number(form.consultationFee),
      departmentId: Number(form.departmentId)
    }
    if (editingId.value) {
      await doctorApi.update(editingId.value, payload)
    } else {
      await doctorApi.create(payload)
    }
    showModal.value = false
    await loadDoctors(editingId.value ? pagination.page : 0)
  } catch (err) {
    error.value = err.message
  }
}

function onPhoneInput(event) {
  form.phone = formatPhone(event.target.value)
}

async function remove(item) {
  if (!window.confirm(`确认删除医生：${item.name}？`)) return
  try {
    await doctorApi.remove(item.id)
    await loadDoctors()
  } catch (err) {
    error.value = err.message
  }
}

onMounted(async () => {
  await loadDepartments()
  await loadDoctors(0)
})
</script>

<template>
  <section class="page">
    <PageHeader title="医生档案" subtitle="维护医生科室、职称、挂号费与在诊状态">
      <button class="btn primary" type="button" @click="openCreate">
        <Plus :size="17" />
        新增医生
      </button>
    </PageHeader>

    <div v-if="error" class="alert">{{ error }}</div>

    <section class="panel toolbar">
      <div class="filters">
        <label class="field">
          <span>科室</span>
          <select v-model="filters.departmentId" class="select">
            <option value="">全部科室</option>
            <option v-for="item in departments" :key="item.id" :value="item.id">{{ item.name }}</option>
          </select>
        </label>
        <label class="field">
          <span>医生姓名</span>
          <input v-model.trim="filters.keyword" class="input" placeholder="输入姓名" />
        </label>
      </div>
      <button class="btn" type="button" @click="loadDoctors(0)">
        <Search :size="17" />
        查询
      </button>
    </section>

    <section class="panel">
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>医生</th>
              <th>科室</th>
              <th>职称</th>
              <th>联系电话</th>
              <th>专长</th>
              <th>挂号费</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in doctors" :key="item.id">
              <td>{{ item.name }}</td>
              <td>{{ item.department?.name || '-' }}</td>
              <td>{{ item.title }}</td>
              <td>{{ maskPhone(item.phone) }}</td>
              <td>{{ item.specialty || '-' }}</td>
              <td>{{ money(item.consultationFee) }}</td>
              <td>
                <StatusBadge
                  :label="doctorStatusLabel[item.status]"
                  :tone="item.status === 'ACTIVE' ? 'success' : 'neutral'"
                />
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
      <div v-if="!loading && doctors.length === 0" class="empty-state">暂无医生数据</div>
      <div class="pagination-bar">
        <span>共 {{ pagination.total }} 条</span>
        <div class="button-row">
          <button class="btn" type="button" :disabled="pagination.page <= 0" @click="loadDoctors(pagination.page - 1)">
            上一页
          </button>
          <span>第 {{ pagination.page + 1 }} / {{ Math.max(pagination.totalPages, 1) }} 页</span>
          <button
            class="btn"
            type="button"
            :disabled="pagination.page + 1 >= pagination.totalPages"
            @click="loadDoctors(pagination.page + 1)"
          >
            下一页
          </button>
        </div>
      </div>
    </section>

    <ModalPanel v-if="showModal" :title="editingId ? '编辑医生' : '新增医生'" @close="showModal = false">
      <form class="form-grid" @submit.prevent="save">
        <label class="field">
          <span>姓名</span>
          <input v-model.trim="form.name" class="input" required maxlength="60" />
        </label>
        <label class="field">
          <span>科室</span>
          <select v-model="form.departmentId" class="select" required>
            <option value="" disabled>请选择科室</option>
            <option v-for="item in departments" :key="item.id" :value="item.id">{{ item.name }}</option>
          </select>
        </label>
        <label class="field">
          <span>职称</span>
          <input v-model.trim="form.title" class="input" required maxlength="60" />
        </label>
        <label class="field">
          <span>联系电话</span>
          <input
            v-model="form.phone"
            class="input"
            maxlength="13"
            autocomplete="tel"
            inputmode="numeric"
            placeholder="191 9285 2121"
            pattern="1[0-9]{2} [0-9]{4} [0-9]{4}"
            @input="onPhoneInput"
          />
        </label>
        <label class="field">
          <span>登录密码</span>
          <input
            v-model="form.password"
            class="input"
            type="password"
            maxlength="80"
            :placeholder="editingId ? '留空则不修改' : '默认 123456'"
          />
        </label>
        <label class="field">
          <span>挂号费</span>
          <input v-model.number="form.consultationFee" class="input" type="number" min="0" step="0.01" required />
        </label>
        <label class="field">
          <span>状态</span>
          <select v-model="form.status" class="select">
            <option value="ACTIVE">在诊</option>
            <option value="INACTIVE">停诊</option>
          </select>
        </label>
        <label class="field span-2">
          <span>专长</span>
          <input v-model.trim="form.specialty" class="input" maxlength="100" />
        </label>
        <div class="button-row span-2">
          <button class="btn" type="button" @click="showModal = false">取消</button>
          <button class="btn primary" type="submit">保存</button>
        </div>
      </form>
    </ModalPanel>
  </section>
</template>
