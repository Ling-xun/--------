<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Edit, Plus, Search, Trash2 } from 'lucide-vue-next'
import { patientApi } from '../../api'
import ModalPanel from '../../components/ModalPanel.vue'
import PageHeader from '../../components/PageHeader.vue'
import { genderLabel } from '../../utils/format'

const patients = ref([])
const loading = ref(false)
const error = ref('')
const showModal = ref(false)
const editingId = ref(null)
const keyword = ref('')

const form = reactive({
  name: '',
  gender: 'OTHER',
  phone: '',
  idCard: '',
  birthday: '',
  address: ''
})

function resetForm() {
  editingId.value = null
  form.name = ''
  form.gender = 'OTHER'
  form.phone = ''
  form.idCard = ''
  form.birthday = ''
  form.address = ''
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    patients.value = await patientApi.list(keyword.value ? { keyword: keyword.value } : {})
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
  form.phone = item.phone
  form.idCard = item.idCard || ''
  form.birthday = item.birthday || ''
  form.address = item.address || ''
  showModal.value = true
}

async function save() {
  error.value = ''
  try {
    const payload = { ...form, birthday: form.birthday || null, idCard: form.idCard || null }
    if (editingId.value) {
      await patientApi.update(editingId.value, payload)
    } else {
      await patientApi.create(payload)
    }
    showModal.value = false
    await load()
  } catch (err) {
    error.value = err.message
  }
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

onMounted(load)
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
        <input v-model.trim="keyword" class="input" placeholder="输入关键词" @keyup.enter="load" />
      </label>
      <button class="btn" type="button" @click="load">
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
              <td>{{ item.phone }}</td>
              <td>{{ item.idCard || '-' }}</td>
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
          <input v-model.trim="form.phone" class="input" required maxlength="30" />
        </label>
        <label class="field">
          <span>证件号</span>
          <input v-model.trim="form.idCard" class="input" maxlength="30" />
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
