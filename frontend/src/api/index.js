import http from './http'

// API 模块按业务域分组，页面只调用语义化方法，不直接拼接 URL。
export const authApi = {
  login: (data) => http.post('/auth/login', data),
  me: () => http.get('/auth/me'),
  logout: () => http.post('/auth/logout')
}

export const portalAuthApi = {
  patientLogin: (data) => http.post('/auth/patient/login', data),
  doctorLogin: (data) => http.post('/auth/doctor/login', data),
  me: () => http.get('/auth/portal/me'),
  logout: () => http.post('/auth/portal/logout')
}

export const publicApi = {
  departments: () => http.get('/public/departments'),
  doctors: (params = {}) => http.get('/public/doctors', { params }),
  schedules: (params = {}) => http.get('/public/schedules', { params }),
  createAppointment: (data) => http.post('/public/appointments', data),
  appointmentsByPhone: (phone) => http.get('/public/appointments', { params: { phone } }),
  appointment: (appointmentNo, phone) => http.get(`/public/appointments/${appointmentNo}`, { params: { phone } })
}

export const doctorPortalApi = {
  appointments: (params = {}) => http.get('/public/doctor/appointments', { params }),
  completeAppointment: (id, params = {}) => http.post(`/public/doctor/appointments/${id}/complete`, null, { params })
}

export const patientPortalApi = {
  appointments: (params = {}) => http.get('/public/patient/appointments', { params }),
  cancelAppointment: (id) => http.post(`/public/patient/appointments/${id}/cancel`)
}

export const dashboardApi = {
  stats: () => http.get('/dashboard/stats')
}

export const departmentApi = {
  list: () => http.get('/departments'),
  create: (data) => http.post('/departments', data),
  update: (id, data) => http.put(`/departments/${id}`, data),
  remove: (id) => http.delete(`/departments/${id}`)
}

export const doctorApi = {
  list: (params = {}) => http.get('/doctors', { params }),
  page: (params = {}) => http.get('/doctors/page', { params }),
  create: (data) => http.post('/doctors', data),
  update: (id, data) => http.put(`/doctors/${id}`, data),
  remove: (id) => http.delete(`/doctors/${id}`)
}

export const patientApi = {
  list: (params = {}) => http.get('/patients', { params }),
  page: (params = {}) => http.get('/patients/page', { params }),
  create: (data) => http.post('/patients', data),
  update: (id, data) => http.put(`/patients/${id}`, data),
  remove: (id) => http.delete(`/patients/${id}`)
}

export const scheduleApi = {
  list: (params = {}) => http.get('/schedules', { params }),
  create: (data) => http.post('/schedules', data),
  update: (id, data) => http.put(`/schedules/${id}`, data),
  remove: (id) => http.delete(`/schedules/${id}`)
}

export const appointmentApi = {
  list: (params = {}) => http.get('/appointments', { params }),
  page: (params = {}) => http.get('/appointments/page', { params }),
  create: (data) => http.post('/appointments', data),
  cancel: (id) => http.post(`/appointments/${id}/cancel`),
  complete: (id) => http.post(`/appointments/${id}/complete`)
}

export const operationLogApi = {
  page: (params = {}) => http.get('/operation-logs', { params })
}
