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
  return Math.max(0, Number(schedule.totalSlots || 0) - Number(schedule.bookedSlots || 0))
}

export function today() {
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
  const text = String(value)
  if (text.length <= 8) return `${text.slice(0, 2)}****`
  return `${text.slice(0, 4)}********${text.slice(-4)}`
}

export function normalizePhone(value) {
  return String(value || '').replace(/\D/g, '').slice(0, 11)
}

export function formatPhone(value) {
  const digits = normalizePhone(value)
  if (digits.length <= 3) return digits
  if (digits.length <= 7) return `${digits.slice(0, 3)} ${digits.slice(3)}`
  return `${digits.slice(0, 3)} ${digits.slice(3, 7)} ${digits.slice(7)}`
}

export function isPhoneValid(value) {
  return /^1\d{10}$/.test(normalizePhone(value))
}
