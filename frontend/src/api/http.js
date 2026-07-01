import axios from 'axios'

const http = axios.create({
  baseURL: '/api',
  timeout: 12000
})

http.interceptors.request.use((config) => {
  const url = config.url || ''
  const portalPath = url.startsWith('/public/patient')
    || url.startsWith('/public/doctor')
    || url.startsWith('/auth/portal')
  const token = portalPath
    ? localStorage.getItem('portal_token')
    : localStorage.getItem('admin_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && Object.prototype.hasOwnProperty.call(body, 'success')) {
      if (!body.success) {
        return Promise.reject(new Error(body.message || '请求失败'))
      }
      return body.data
    }
    return body
  },
  (error) => {
    const message = error.response?.data?.message || error.message || '网络异常'
    if (error.response?.status === 401) {
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_user')
      if (window.location.pathname !== '/admin/login') {
        const redirect = encodeURIComponent(window.location.pathname + window.location.search)
        window.location.href = `/admin/login?redirect=${redirect}`
      }
    }
    return Promise.reject(new Error(message))
  }
)

export default http
