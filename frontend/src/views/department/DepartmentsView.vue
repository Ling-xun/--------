<script setup>
// 科室管理页面：维护科室名称、位置、简介和启用状态。
import { onMounted, reactive, ref } from 'vue'
import { Edit, Plus, Trash2 } from 'lucide-vue-next'
import { departmentApi } from '../../api'
import ModalPanel from '../../components/ModalPanel.vue'
import PageHeader from '../../components/PageHeader.vue'
import StatusBadge from '../../components/StatusBadge.vue'

const departments = ref([])
const loading = ref(false)
const error = ref('')
const showModal = ref(false)
const editingId = ref(null)

const form = reactive({
  name: '',
  location: '',
  description: '',
  enabled: true
})

function resetForm() {
  editingId.value = null
  form.name = ''
  form.location = ''
  form.description = ''
  form.enabled = true
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    departments.value = await departmentApi.list()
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
  form.location = item.location || ''
  form.description = item.description || ''
  form.enabled = item.enabled
  showModal.value = true
}

async function save() {
  error.value = ''
  try {
    const payload = { ...form }
    if (editingId.value) {
      await departmentApi.update(editingId.value, payload)
    } else {
      await departmentApi.create(payload)
    }
    showModal.value = false
    await load()
  } catch (err) {
    error.value = err.message
  }
}

async function remove(item) {
  if (!window.confirm(`确认删除科室：${item.name}？`)) return
  try {
    await departmentApi.remove(item.id)
    await load()
  } catch (err) {
    error.value = err.message
  }
}

onMounted(load)
</script>

<template>
  <section class="page">
    <PageHeader title="科室列表" subtitle="维护门诊科室、楼层位置和启用状态">
      <button class="btn primary" type="button" @click="openCreate">
        <Plus :size="17" />
        新增科室
      </button>
    </PageHeader>

    <div v-if="error" class="alert">{{ error }}</div>

    <section class="panel">
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>科室名称</th>
              <th>位置</th>
              <th>状态</th>
              <th>说明</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in departments" :key="item.id">
              <td>{{ item.name }}</td>
              <td>{{ item.location || '-' }}</td>
              <td>
                <StatusBadge :label="item.enabled ? '启用' : '停用'" :tone="item.enabled ? 'success' : 'neutral'" />
              </td>
              <td>{{ item.description || '-' }}</td>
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
      <div v-if="!loading && departments.length === 0" class="empty-state">暂无科室数据</div>
    </section>

    <ModalPanel v-if="showModal" :title="editingId ? '编辑科室' : '新增科室'" @close="showModal = false">
      <form class="form-grid" @submit.prevent="save">
        <label class="field">
          <span>科室名称</span>
          <input v-model.trim="form.name" class="input" required maxlength="80" />
        </label>
        <label class="field">
          <span>位置</span>
          <input v-model.trim="form.location" class="input" maxlength="80" />
        </label>
        <label class="field span-2">
          <span>说明</span>
          <textarea v-model.trim="form.description" class="textarea" maxlength="500" />
        </label>
        <label class="field">
          <span>启用状态</span>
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
