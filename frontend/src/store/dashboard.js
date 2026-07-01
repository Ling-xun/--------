import { defineStore } from 'pinia'
import { dashboardApi } from '../api'

// 管理看板状态仓库：集中保存首页统计数据、加载状态和错误信息。
export const useDashboardStore = defineStore('dashboard', {
  state: () => ({
    stats: {
      departmentCount: 0,
      activeDoctorCount: 0,
      patientCount: 0,
      todayScheduleCount: 0,
      bookedAppointmentCount: 0,
      todayAppointmentCount: 0
    },
    loading: false,
    error: ''
  }),
  actions: {
    async load() {
      this.loading = true
      this.error = ''
      try {
        this.stats = await dashboardApi.stats()
      } catch (error) {
        this.error = error.message
      } finally {
        this.loading = false
      }
    }
  }
})
