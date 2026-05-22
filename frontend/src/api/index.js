import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  me: () => http.get('/auth/me'),
  logout: () => http.post('/auth/logout')
}

export const publicApi = {
  departments: () => http.get('/public/departments'),
  doctors: (params = {}) => http.get('/public/doctors', { params }),
  schedules: (params = {}) => http.get('/public/schedules', { params }),
  createAppointment: (data) => http.post('/public/appointments', data),
  appointment: (appointmentNo, phone) => http.get(`/public/appointments/${appointmentNo}`, { params: { phone } })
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
  create: (data) => http.post('/doctors', data),
  update: (id, data) => http.put(`/doctors/${id}`, data),
  remove: (id) => http.delete(`/doctors/${id}`)
}

export const patientApi = {
  list: (params = {}) => http.get('/patients', { params }),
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
  create: (data) => http.post('/appointments', data),
  cancel: (id) => http.post(`/appointments/${id}/cancel`),
  complete: (id) => http.post(`/appointments/${id}/complete`)
}
