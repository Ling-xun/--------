import axios from 'axios'

const http = axios.create({
  baseURL: '/api',
  timeout: 12000
})

// 请求发出前自动携带 token。患者/医生门户和后台管理使用不同的本地存储键，互不影响。
http.interceptors.request.use((config) => {
  const url = config.url || ''
  // 以 /public/patient、/public/doctor 开头的接口属于门户端，使用 portal_token。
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
    // 后端统一返回 ApiResponse，这里把成功响应拆成 data，让页面代码更简洁。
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
      // 401 统一按登录失效处理，避免各个页面分别写跳转逻辑。
      // 后台 token 失效时清理本地登录态，并带上 redirect 方便重新登录后返回原页面。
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
