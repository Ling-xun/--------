<script setup>
// 患者管理页面：后台维护患者档案，并支持手机号、姓名关键字分页查询。
import { onMounted, reactive, ref } from 'vue'
import { Edit, Plus, Search, Trash2 } from 'lucide-vue-next'
import { patientApi } from '../../api'
import ModalPanel from '../../components/ModalPanel.vue'
import PageHeader from '../../components/PageHeader.vue'
import {
  formatIdCard,
  formatPhone,
  genderLabel,
  isIdCardValid,
  isPhoneValid,
  maskIdCard,
  maskPhone,
  normalizeIdCard,
  normalizePhone
} from '../../utils/format'

const patients = ref([])
const loading = ref(false)
const error = ref('')
const showModal = ref(false)
const editingId = ref(null)
const keyword = ref('')
const pagination = reactive({
  page: 0,
  size: 10,
  total: 0,
  totalPages: 0
})

const form = reactive({
  name: '',
  gender: 'OTHER',
  phone: '',
  idCard: '',
  password: '',
  birthday: '',
  address: ''
})

function resetForm() {
  editingId.value = null
  form.name = ''
  form.gender = 'OTHER'
  form.phone = ''
  form.idCard = ''
  form.password = ''
  form.birthday = ''
  form.address = ''
}

async function load(page = pagination.page) {
  loading.value = true
  error.value = ''
  try {
    const params = { page, size: pagination.size }
    if (keyword.value) params.keyword = keyword.value
    const result = await patientApi.page(params)
    patients.value = result.records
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
  form.gender = item.gender
  form.phone = formatPhone(item.phone)
  form.idCard = formatIdCard(item.idCard || '')
  form.password = ''
  form.birthday = item.birthday || ''
  form.address = item.address || ''
  showModal.value = true
}

async function save() {
  error.value = ''
  if (!isPhoneValid(form.phone)) {
    error.value = '请输入1开头的11位手机号'
    return
  }
  if (form.idCard && !isIdCardValid(form.idCard)) {
    error.value = '请输入18位身份证号，格式为xxxxxx xxxx xxxx xxxx'
    return
  }
  try {
    const payload = {
      ...form,
      phone: normalizePhone(form.phone),
      birthday: form.birthday || null,
      idCard: form.idCard ? normalizeIdCard(form.idCard) : null
    }
    if (editingId.value) {
      await patientApi.update(editingId.value, payload)
    } else {
      await patientApi.create(payload)
    }
    showModal.value = false
    await load(editingId.value ? pagination.page : 0)
  } catch (err) {
    error.value = err.message
  }
}

function onPhoneInput(event) {
  form.phone = formatPhone(event.target.value)
}

function onIdCardInput(event) {
  form.idCard = formatIdCard(event.target.value)
}

async function remove(item) {
  if (!window.confirm(`确认删除患者：${item.name}？`)) return
  try {
    await patientApi.remove(item.id)
    await load()
  } catch (err) {
    error.value = err.message
  }
}

onMounted(() => load(0))
</script>

<template>
  <section class="page">
    <PageHeader title="患者档案" subtitle="登记患者联系方式、证件号和基础信息">
      <button class="btn primary" type="button" @click="openCreate">
        <Plus :size="17" />
        新增患者
      </button>
    </PageHeader>

    <div v-if="error" class="alert">{{ error }}</div>

    <section class="panel toolbar">
      <label class="field">
        <span>姓名或手机号</span>
        <input v-model.trim="keyword" class="input" placeholder="输入关键词" @keyup.enter="load(0)" />
      </label>
      <button class="btn" type="button" @click="load(0)">
        <Search :size="17" />
        查询
      </button>
    </section>

    <section class="panel">
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>姓名</th>
              <th>性别</th>
              <th>手机号</th>
              <th>证件号</th>
              <th>出生日期</th>
              <th>地址</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in patients" :key="item.id">
              <td>{{ item.name }}</td>
              <td>{{ genderLabel[item.gender] }}</td>
              <td>{{ maskPhone(item.phone) }}</td>
              <td>{{ maskIdCard(item.idCard) }}</td>
              <td>{{ item.birthday || '-' }}</td>
              <td>{{ item.address || '-' }}</td>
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
      <div v-if="!loading && patients.length === 0" class="empty-state">暂无患者数据</div>
      <div class="pagination-bar">
        <span>共 {{ pagination.total }} 条</span>
        <div class="button-row">
          <button class="btn" type="button" :disabled="pagination.page <= 0" @click="load(pagination.page - 1)">
            上一页
          </button>
          <span>第 {{ pagination.page + 1 }} / {{ Math.max(pagination.totalPages, 1) }} 页</span>
          <button
            class="btn"
            type="button"
            :disabled="pagination.page + 1 >= pagination.totalPages"
            @click="load(pagination.page + 1)"
          >
            下一页
          </button>
        </div>
      </div>
    </section>

    <ModalPanel v-if="showModal" :title="editingId ? '编辑患者' : '新增患者'" @close="showModal = false">
      <form class="form-grid" @submit.prevent="save">
        <label class="field">
          <span>姓名</span>
          <input v-model.trim="form.name" class="input" required maxlength="60" />
        </label>
        <label class="field">
          <span>性别</span>
          <select v-model="form.gender" class="select" required>
            <option value="MALE">男</option>
            <option value="FEMALE">女</option>
            <option value="OTHER">其他</option>
          </select>
        </label>
        <label class="field">
          <span>手机号</span>
          <input
            v-model="form.phone"
            class="input"
            required
            maxlength="13"
            autocomplete="tel"
            inputmode="numeric"
            placeholder="191 9285 2121"
            pattern="1[0-9]{2} [0-9]{4} [0-9]{4}"
            @input="onPhoneInput"
          />
        </label>
        <label class="field">
          <span>证件号</span>
          <input
            v-model="form.idCard"
            class="input"
            maxlength="21"
            inputmode="text"
            placeholder="110101 1990 0101 001X"
            pattern="[0-9]{6} [0-9]{4} [0-9]{4} [0-9]{3}[0-9X]"
            @input="onIdCardInput"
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
          <span>出生日期</span>
          <input v-model="form.birthday" class="input" type="date" />
        </label>
        <label class="field span-2">
          <span>地址</span>
          <input v-model.trim="form.address" class="input" maxlength="200" />
        </label>
        <div class="button-row span-2">
          <button class="btn" type="button" @click="showModal = false">取消</button>
          <button class="btn primary" type="submit">保存</button>
        </div>
      </form>
    </ModalPanel>
  </section>
</template>
