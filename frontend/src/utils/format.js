export const periodLabel = {
  MORNING: '上午',
  AFTERNOON: '下午',
  EVENING: '晚上'
}

export const statusLabel = {
  BOOKED: '已预约',
  CANCELLED: '已取消',
  COMPLETED: '已完成'
}

export const statusTone = {
  BOOKED: 'warning',
  CANCELLED: 'danger',
  COMPLETED: 'success'
}

export const genderLabel = {
  MALE: '男',
  FEMALE: '女',
  OTHER: '其他'
}

export const doctorStatusLabel = {
  ACTIVE: '在诊',
  INACTIVE: '停诊'
}

// 这里集中处理页面展示格式，避免各个组件重复写手机号、金额、状态等转换逻辑。
export function money(value) {
  const number = Number(value || 0)
  return `￥${number.toFixed(2)}`
}

export function remainingSlots(schedule) {
  // 后端返回 totalSlots/bookedSlots，前端展示时兜底避免负数余号。
  return Math.max(0, Number(schedule.totalSlots || 0) - Number(schedule.bookedSlots || 0))
}

export function today() {
  // input[type=date] 和接口日期参数都使用 yyyy-MM-dd 格式。
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export function maskPhone(value) {
  if (!value) return '-'
  const text = normalizePhone(value)
  if (text.length < 7) return formatPhone(value)
  return `${text.slice(0, 3)} **** ${text.slice(-4)}`
}

export function maskIdCard(value) {
  if (!value) return '-'
  const text = normalizeIdCard(value)
  if (text.length <= 8) return `${text.slice(0, 2)}****`
  return `${text.slice(0, 4)}********${text.slice(-4)}`
}

export function normalizeIdCard(value) {
  // 输入时允许用户带空格分组，真正校验前先压缩为 18 位标准格式。
  const text = String(value || '').toUpperCase().replace(/[^0-9X]/g, '')
  const body = text.slice(0, 17).replace(/\D/g, '')
  const tail = text.length > 17 ? text.slice(17).replace(/[^0-9X]/g, '').slice(0, 1) : ''
  return `${body}${tail}`.slice(0, 18)
}

export function formatIdCard(value) {
  const text = normalizeIdCard(value)
  if (text.length <= 6) return text
  if (text.length <= 10) return `${text.slice(0, 6)} ${text.slice(6)}`
  if (text.length <= 14) return `${text.slice(0, 6)} ${text.slice(6, 10)} ${text.slice(10)}`
  return `${text.slice(0, 6)} ${text.slice(6, 10)} ${text.slice(10, 14)} ${text.slice(14)}`
}

export function isIdCardValid(value) {
  return /^\d{17}[\dX]$/.test(normalizeIdCard(value))
}

export function normalizePhone(value) {
  return String(value || '').replace(/\D/g, '').slice(0, 11)
}

export function formatPhone(value) {
  // 表单展示为 3-4-4 分组，提交接口前再通过 normalizePhone 去空格。
  const digits = normalizePhone(value)
  if (digits.length <= 3) return digits
  if (digits.length <= 7) return `${digits.slice(0, 3)} ${digits.slice(3)}`
  return `${digits.slice(0, 3)} ${digits.slice(3, 7)} ${digits.slice(7)}`
}

export function isPhoneValid(value) {
  return /^1\d{10}$/.test(normalizePhone(value))
}
