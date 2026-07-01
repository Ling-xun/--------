<script setup>
// 管理看板页面：展示系统核心统计指标，并支持手动刷新数据。
import { computed, onMounted } from 'vue'
import { RefreshCw } from 'lucide-vue-next'
import PageHeader from '../../components/PageHeader.vue'
import { useDashboardStore } from '../../store/dashboard'

const store = useDashboardStore()

const cards = computed(() => [
  { label: '启用科室', value: store.stats.departmentCount, hint: '可挂号科室数量' },
  { label: '在诊医生', value: store.stats.activeDoctorCount, hint: '当前可排班医生' },
  { label: '患者档案', value: store.stats.patientCount, hint: '已登记患者总数' },
  { label: '今日排班', value: store.stats.todayScheduleCount, hint: '今天可预约班次' },
  { label: '有效预约', value: store.stats.bookedAppointmentCount, hint: '未取消未完成预约' },
  { label: '今日挂号', value: store.stats.todayAppointmentCount, hint: '今日预约记录' }
])

onMounted(() => store.load())
</script>

<template>
  <section class="page">
    <PageHeader title="运营概览" subtitle="实时查看医院挂号业务的关键数量">
      <button class="btn" type="button" title="刷新" @click="store.load">
        <RefreshCw :size="17" />
        刷新
      </button>
    </PageHeader>

    <div v-if="store.error" class="alert">{{ store.error }}</div>

    <div class="stats-grid">
      <article v-for="card in cards" :key="card.label" class="stat-card">
        <span>{{ card.label }}</span>
        <strong>{{ card.value }}</strong>
        <small>{{ card.hint }}</small>
      </article>
    </div>

    <section class="panel">
      <div class="toolbar">
        <div>
          <strong>系统状态</strong>
          <p class="eyebrow">接口、数据库与前端代理保持分离部署结构</p>
        </div>
        <span class="badge success">运行中</span>
      </div>
    </section>
  </section>
</template>
