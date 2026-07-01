<script setup>
// 操作日志页面：分页查看后台关键操作，并按角色、动作和日期筛选。
import { onMounted, reactive, ref } from 'vue'
import { Search } from 'lucide-vue-next'
import { operationLogApi } from '../../api'
import PageHeader from '../../components/PageHeader.vue'

const logs = ref([])
const loading = ref(false)
const error = ref('')

const pagination = reactive({
  page: 0,
  size: 10,
  total: 0,
  totalPages: 0
})

const filters = reactive({
  actorRole: '',
  action: '',
  from: '',
  to: ''
})

function roleLabel(role) {
  return {
    ADMIN: '管理员',
    REGISTRAR: '挂号员',
    PATIENT: '病人',
    DOCTOR: '医生'
  }[role] || role
}

async function load(page = pagination.page) {
  loading.value = true
  error.value = ''
  try {
    const params = {
      page,
      size: pagination.size
    }
    if (filters.actorRole) params.actorRole = filters.actorRole
    if (filters.action) params.action = filters.action
    if (filters.from) params.from = filters.from
    if (filters.to) params.to = filters.to
    const result = await operationLogApi.page(params)
    logs.value = result.records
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

onMounted(() => load(0))
</script>

<template>
  <section class="page">
    <PageHeader title="操作日志" subtitle="查看人员登录、建档、现场挂号和预约状态变更记录" />

    <div v-if="error" class="alert">{{ error }}</div>

    <section class="panel toolbar">
      <div class="filters">
        <label class="field">
          <span>角色</span>
          <select v-model="filters.actorRole" class="select">
            <option value="">全部角色</option>
            <option value="ADMIN">管理员</option>
            <option value="REGISTRAR">挂号员</option>
            <option value="PATIENT">病人</option>
            <option value="DOCTOR">医生</option>
          </select>
        </label>
        <label class="field">
          <span>动作</span>
          <input v-model.trim="filters.action" class="input" placeholder="输入动作关键词" @keyup.enter="load(0)" />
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
              <th>时间</th>
              <th>角色</th>
              <th>操作人</th>
              <th>动作</th>
              <th>对象</th>
              <th>说明</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in logs" :key="item.id">
              <td>{{ item.createdAt }}</td>
              <td>{{ roleLabel(item.actorRole) }}</td>
              <td>{{ item.actorName }}</td>
              <td>{{ item.action }}</td>
              <td>{{ item.targetType }} #{{ item.targetId || '-' }}</td>
              <td>{{ item.detail || '-' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-if="!loading && logs.length === 0" class="empty-state">暂无日志数据</div>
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
  </section>
</template>
