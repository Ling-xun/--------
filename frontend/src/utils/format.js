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

export function money(value) {
  const number = Number(value || 0)
  return `￥${number.toFixed(2)}`
}

export function remainingSlots(schedule) {
  return Math.max(0, Number(schedule.totalSlots || 0) - Number(schedule.bookedSlots || 0))
}

export function today() {
  return new Date().toISOString().slice(0, 10)
}
