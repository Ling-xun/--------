import { defineStore } from 'pinia'
import { dashboardApi } from '../api'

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
