<script setup>
// 患者公开挂号首页：提供科室/医生/排班筛选、预约提交和手机号查询预约。
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { CalendarCheck2, CircleCheck, Hospital, LogIn, Search, Stethoscope, UserRound } from 'lucide-vue-next'
import { publicApi } from '../../api'
import StatusBadge from '../../components/StatusBadge.vue'
import {
  formatIdCard,
  formatPhone,
  genderLabel,
  isIdCardValid,
  isPhoneValid,
  money,
  normalizeIdCard,
  normalizePhone,
  periodLabel,
  remainingSlots,
  statusLabel,
  statusTone,
  today
} from '../../utils/format'

const departments = ref([])
const doctors = ref([])
const schedules = ref([])
const error = ref('')
const success = ref('')
const submitting = ref(false)
const selectedDepartmentId = ref('')
const selectedDoctorId = ref('')
const selectedScheduleId = ref('')
const appointmentResults = ref([])
const querySearched = ref(false)

const patientForm = reactive({
  patientName: '',
  gender: 'OTHER',
  phone: '',
  idCard: '',
  birthday: '',
  address: '',
  note: ''
})

const queryForm = reactive({
  phone: ''
})

const selectedSchedule = computed(() => schedules.value.find((item) => item.id === Number(selectedScheduleId.value)))

// 首页加载科室后，再按筛选条件联动加载医生和可预约排班。
async function loadDepartments() {
  departments.value = await publicApi.departments()
}

async function loadDoctors() {
  const params = {}
  if (selectedDepartmentId.value) params.departmentId = selectedDepartmentId.value
  doctors.value = await publicApi.doctors(params)
  if (selectedDoctorId.value && !doctors.value.some((item) => item.id === Number(selectedDoctorId.value))) {
    selectedDoctorId.value = ''
  }
}

async function loadSchedules() {
  const params = { from: today() }
  if (selectedDepartmentId.value) params.departmentId = selectedDepartmentId.value
  if (selectedDoctorId.value) params.doctorId = selectedDoctorId.value
  schedules.value = await publicApi.schedules(params)
  if (selectedScheduleId.value && !schedules.value.some((item) => item.id === Number(selectedScheduleId.value))) {
    selectedScheduleId.value = ''
  }
}

async function reloadOptions() {
  error.value = ''
  try {
    await loadDoctors()
    await loadSchedules()
  } catch (err) {
    error.value = err.message
  }
}

async function submitAppointment() {
  // 提交前先做前端基础校验，后端仍会再次校验号源、手机号和患者信息。
  error.value = ''
  success.value = ''
  appointmentResults.value = []
  querySearched.value = false
  if (!isPhoneValid(patientForm.phone)) {
    error.value = '请输入1开头的11位手机号'
    return
  }
  if (patientForm.idCard && !isIdCardValid(patientForm.idCard)) {
    error.value = '请输入18位身份证号，格式为xxxxxx xxxx xxxx xxxx'
    return
  }
  if (!selectedScheduleId.value) {
    error.value = '请选择可预约排班'
    return
  }
  submitting.value = true
  try {
    const payload = {
      ...patientForm,
      phone: normalizePhone(patientForm.phone),
      birthday: patientForm.birthday || null,
      idCard: patientForm.idCard ? normalizeIdCard(patientForm.idCard) : null,
      scheduleId: Number(selectedScheduleId.value)
    }
    const result = await publicApi.createAppointment(payload)
    appointmentResults.value = [result]
    success.value = `预约成功，预约号：${result.appointmentNo}`
    await loadSchedules()
  } catch (err) {
    error.value = err.message
  } finally {
    submitting.value = false
  }
}

async function queryAppointment() {
  error.value = ''
  success.value = ''
  appointmentResults.value = []
  querySearched.value = false
  if (!isPhoneValid(queryForm.phone)) {
    error.value = '请输入1开头的11位手机号'
    return
  }
  const phone = normalizePhone(queryForm.phone)
  try {
    appointmentResults.value = await publicApi.appointmentsByPhone(phone)
    querySearched.value = true
  } catch (err) {
    error.value = err.message
  }
}

function onPatientPhoneInput(event) {
  patientForm.phone = formatPhone(event.target.value)
}

function onQueryPhoneInput(event) {
  queryForm.phone = formatPhone(event.target.value)
}

function onIdCardInput(event) {
  patientForm.idCard = formatIdCard(event.target.value)
}

watch(selectedDepartmentId, async () => {
  // 科室变化会影响可选医生和排班，需要清空下级选择后重新加载。
  selectedDoctorId.value = ''
  selectedScheduleId.value = ''
  await reloadOptions()
})

watch(selectedDoctorId, async () => {
  selectedScheduleId.value = ''
  await loadSchedules()
})

onMounted(async () => {
  try {
    await loadDepartments()
    await reloadOptions()
  } catch (err) {
    error.value = err.message
  }
})
</script>

<template>
  <main class="user-system">
    <header class="user-header">
      <RouterLink to="/" class="user-brand">
        <Hospital :size="28" />
        <div>
          <strong>医院挂号服务</strong>
          <span>线上预约挂号</span>
        </div>
      </RouterLink>

      <nav class="role-nav" aria-label="人员入口">
        <RouterLink to="/patient/login" class="role-link">
          <UserRound :size="16" />
          病人登录
        </RouterLink>
        <RouterLink to="/doctor/login" class="role-link">
          <Stethoscope :size="16" />
          医生登录
        </RouterLink>
        <RouterLink to="/admin/login" class="role-link">
          <LogIn :size="16" />
          管理员
        </RouterLink>
      </nav>
    </header>

    <section class="user-hero">
      <div class="user-hero-copy">
        <p class="eyebrow">Patient Registration</p>
        <h1>病人预约挂号</h1>
        <p>选择科室、医生和可用排班，填写就诊人信息后提交预约，也可以用手机号查询就诊状态。</p>
      </div>
      <div class="hero-steps">
        <span>1 选科室</span>
        <span>2 选排班</span>
        <span>3 填信息</span>
      </div>
    </section>

    <section class="user-content">
      <div v-if="error" class="alert">{{ error }}</div>
      <div v-if="success" class="success-alert">{{ success }}</div>

      <section class="booking-grid">
        <div class="booking-main">
          <section class="panel">
            <div class="section-title">
              <Stethoscope :size="20" />
              <h2>选择就诊安排</h2>
            </div>

            <div class="filters user-filters">
              <label class="field">
                <span>科室</span>
                <select v-model="selectedDepartmentId" class="select">
                  <option value="">全部科室</option>
                  <option v-for="item in departments" :key="item.id" :value="item.id">{{ item.name }}</option>
                </select>
              </label>
              <label class="field">
                <span>医生</span>
                <select v-model="selectedDoctorId" class="select">
                  <option value="">全部医生</option>
                  <option v-for="item in doctors" :key="item.id" :value="item.id">
                    {{ item.name }} · {{ item.department?.name || '-' }}
                  </option>
                </select>
              </label>
            </div>

            <div class="schedule-list">
              <button
                v-for="item in schedules"
                :key="item.id"
                type="button"
                class="schedule-option"
                :class="{ active: selectedScheduleId === item.id }"
                @click="selectedScheduleId = item.id"
              >
                <span class="schedule-date">{{ item.workDate }} {{ periodLabel[item.period] }}</span>
                <strong>{{ item.doctor?.name || '-' }}</strong>
                <span>{{ item.doctor?.department?.name || '-' }} · 余号 {{ remainingSlots(item) }}</span>
                <small>挂号费 {{ money(item.doctor?.consultationFee) }}</small>
              </button>
            </div>

            <div v-if="schedules.length === 0" class="empty-state">暂无可预约排班</div>
          </section>

          <section class="panel">
            <div class="section-title">
              <UserRound :size="20" />
              <h2>填写就诊人信息</h2>
            </div>

            <form class="form-grid" @submit.prevent="submitAppointment">
              <label class="field">
                <span>姓名</span>
                <input v-model.trim="patientForm.patientName" class="input" required maxlength="60" />
              </label>
              <label class="field">
                <span>性别</span>
                <select v-model="patientForm.gender" class="select" required>
                  <option value="MALE">男</option>
                  <option value="FEMALE">女</option>
                  <option value="OTHER">其他</option>
                </select>
              </label>
              <label class="field">
                <span>手机号</span>
                <input
                  v-model="patientForm.phone"
                  class="input"
                  required
                  maxlength="13"
                  autocomplete="tel"
                  inputmode="numeric"
                  placeholder="191 9285 2121"
                  pattern="1[0-9]{2} [0-9]{4} [0-9]{4}"
                  @input="onPatientPhoneInput"
                />
              </label>
              <label class="field">
                <span>证件号</span>
                <input
                  v-model="patientForm.idCard"
                  class="input"
                  maxlength="21"
                  inputmode="text"
                  placeholder="110101 1990 0101 001X"
                  pattern="[0-9]{6} [0-9]{4} [0-9]{4} [0-9]{3}[0-9X]"
                  @input="onIdCardInput"
                />
              </label>
              <label class="field">
                <span>出生日期</span>
                <input v-model="patientForm.birthday" class="input" type="date" />
              </label>
              <label class="field">
                <span>联系地址</span>
                <input v-model.trim="patientForm.address" class="input" maxlength="200" />
              </label>
              <label class="field span-2">
                <span>备注</span>
                <textarea v-model.trim="patientForm.note" class="textarea" maxlength="300" />
              </label>

              <div class="selected-summary span-2">
                <CalendarCheck2 :size="19" />
                <span v-if="selectedSchedule">
                  已选择：{{ selectedSchedule.workDate }} {{ periodLabel[selectedSchedule.period] }}，
                  {{ selectedSchedule.doctor?.name }}，{{ money(selectedSchedule.doctor?.consultationFee) }}
                </span>
                <span v-else>请选择上方可预约排班</span>
              </div>

              <div class="button-row span-2">
                <button class="btn primary submit-booking" type="submit" :disabled="submitting">
                  <CircleCheck :size="18" />
                  {{ submitting ? '提交中' : '提交预约' }}
                </button>
              </div>
            </form>
          </section>
        </div>

        <aside class="booking-side">
          <section class="panel">
            <div class="section-title">
              <Search :size="20" />
              <h2>查询预约</h2>
            </div>
            <form class="lookup-form" @submit.prevent="queryAppointment">
              <label class="field">
                <span>手机号</span>
                <input
                  v-model="queryForm.phone"
                  class="input"
                  required
                  maxlength="13"
                  autocomplete="tel"
                  inputmode="numeric"
                  placeholder="191 9285 2121"
                  pattern="1[0-9]{2} [0-9]{4} [0-9]{4}"
                  @input="onQueryPhoneInput"
                />
              </label>
              <button class="btn" type="submit">查询</button>
            </form>
          </section>

          <section v-if="appointmentResults.length || querySearched" class="panel appointment-card">
            <div class="section-title">
              <CalendarCheck2 :size="20" />
              <h2>预约信息</h2>
            </div>
            <div v-if="querySearched && appointmentResults.length === 0" class="empty-state compact">
              暂无预约记录
            </div>
            <dl v-for="item in appointmentResults" :key="item.id">
              <div>
                <dt>预约号</dt>
                <dd>{{ item.appointmentNo }}</dd>
              </div>
              <div>
                <dt>患者</dt>
                <dd>{{ item.patient?.name }} · {{ genderLabel[item.patient?.gender] }}</dd>
              </div>
              <div>
                <dt>医生</dt>
                <dd>{{ item.doctor?.name }} · {{ item.doctor?.department?.name }}</dd>
              </div>
              <div>
                <dt>就诊时间</dt>
                <dd>{{ item.visitDate }} {{ periodLabel[item.period] }}</dd>
              </div>
              <div>
                <dt>费用</dt>
                <dd>{{ money(item.fee) }}</dd>
              </div>
              <div>
                <dt>状态</dt>
                <dd>
                  <StatusBadge
                    :label="statusLabel[item.status]"
                    :tone="statusTone[item.status]"
                  />
                </dd>
              </div>
            </dl>
          </section>
        </aside>
      </section>
    </section>
  </main>
</template>
