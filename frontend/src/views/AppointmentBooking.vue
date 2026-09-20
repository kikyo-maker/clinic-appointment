<template>
  <div class="booking">
    <el-card shadow="never" class="wizard-card">
      <el-steps :active="step" align-center finish-status="success" class="steps">
        <el-step title="选择科室" />
        <el-step title="选择医生" />
        <el-step title="选择日期时段" />
        <el-step title="确认预约" />
      </el-steps>

      <!-- 步骤1：选科室 -->
      <div v-if="step === 0" class="step-body">
        <div class="section-title">请选择就诊科室</div>
        <div class="dept-grid">
          <div v-for="d in departments" :key="d.id" class="dept-card" @click="chooseDept(d)">
            <el-icon :size="30" class="dept-icon"><OfficeBuilding /></el-icon>
            <div class="dept-name">{{ d.name }}</div>
            <div class="dept-meta">{{ d.location }}</div>
          </div>
        </div>
      </div>

      <!-- 步骤2：选医生 -->
      <div v-if="step === 1" class="step-body">
        <div class="section-title">
          已选科室：<span class="highlight">{{ selectedDept.name }}</span>
          <el-button link type="primary" @click="step = 0">返回重选</el-button>
        </div>
        <div class="doctor-list">
          <div v-for="doc in doctors" :key="doc.id" class="doctor-card" @click="chooseDoctor(doc)">
            <el-avatar :size="56" class="doc-avatar">{{ doc.name.slice(0, 1) }}</el-avatar>
            <div class="doc-info">
              <div class="doc-name">{{ doc.name }} <el-tag size="small" effect="plain">{{ doc.title }}</el-tag></div>
              <div class="doc-specialty">擅长：{{ doc.specialty }}</div>
            </div>
            <div class="doc-fee">挂号费 ¥{{ doc.regFee }}</div>
          </div>
        </div>
      </div>

      <!-- 步骤3：选日期时段 -->
      <div v-if="step === 2" class="step-body">
        <div class="section-title">
          已选：<span class="highlight">{{ selectedDept.name }}</span> · {{ selectedDoctor.name }}
          <el-button link type="primary" @click="step = 1">返回重选</el-button>
        </div>
        <div class="date-row">
          <div v-for="d in dates" :key="d.value" class="date-item" :class="{ active: d.value === date }" @click="pickDate(d.value)">
            <div class="date-week">{{ d.week }}</div>
            <div class="date-day">{{ d.day }}</div>
          </div>
        </div>
        <div class="period-row">
          <div v-for="p in periods" :key="p.key" class="period-card" :class="periodState(p.key)" @click="pickPeriod(p.key)">
            <div class="period-name">{{ p.label }}</div>
            <div class="period-state">{{ periodText(p.key) }}</div>
          </div>
        </div>
      </div>

      <!-- 步骤4：确认 -->
      <div v-if="step === 3" class="step-body">
        <div class="confirm-box">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="就诊科室">{{ selectedDept.name }}</el-descriptions-item>
            <el-descriptions-item label="就诊医生">{{ selectedDoctor.name }}（{{ selectedDoctor.title }}）</el-descriptions-item>
            <el-descriptions-item label="就诊日期">{{ date }}</el-descriptions-item>
            <el-descriptions-item label="就诊时段">{{ period === 'AM' ? '上午' : '下午' }}</el-descriptions-item>
            <el-descriptions-item label="挂号费用">¥{{ selectedDoctor.regFee }}</el-descriptions-item>
            <el-descriptions-item label="剩余号源">{{ selectedSchedule ? selectedSchedule.remain : '-' }}</el-descriptions-item>
          </el-descriptions>
          <div class="confirm-actions">
            <el-button size="large" @click="step = 2">上一步</el-button>
            <el-button type="primary" size="large" :loading="submitting" @click="confirmBook">确认预约</el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { deptList, doctorList, scheduleList, appointmentBook } from '../api'

const step = ref(0)
const departments = ref([])
const doctors = ref([])
const schedules = ref([])
const selectedDept = ref({})
const selectedDoctor = ref({})
const selectedSchedule = ref(null)
const date = ref('')
const period = ref('')
const submitting = ref(false)

const dates = computed(() => {
  const arr = []
  const weekMap = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  for (let i = 0; i < 7; i++) {
    const d = dayjs().add(i, 'day')
    arr.push({ value: d.format('YYYY-MM-DD'), week: i === 0 ? '今天' : weekMap[d.day()], day: d.format('MM-DD') })
  }
  return arr
})
const periods = [{ key: 'AM', label: '上午' }, { key: 'PM', label: '下午' }]

function scheduleOf(p) {
  return schedules.value.find(s => s.period === p && s.scheduleDate === date.value)
}
function periodState(p) {
  const s = scheduleOf(p)
  if (!s) return 'disabled'
  if (s.status !== 1 || s.remain <= 0) return 'disabled'
  if (period.value === p) return 'active'
  return ''
}
function periodText(p) {
  const s = scheduleOf(p)
  if (!s) return '未排班'
  if (s.status !== 1) return '停诊'
  if (s.remain <= 0) return '已约满'
  return `剩余 ${s.remain} 号`
}
function chooseDept(d) {
  selectedDept.value = d
  step.value = 1
  loadDoctors()
}
function chooseDoctor(doc) {
  selectedDoctor.value = doc
  date.value = dates.value[0].value
  period.value = ''
  step.value = 2
  loadSchedules()
}
function pickDate(v) {
  date.value = v
  period.value = ''
  loadSchedules()
}
function pickPeriod(p) {
  const s = scheduleOf(p)
  if (!s || s.status !== 1 || s.remain <= 0) return
  period.value = p
  selectedSchedule.value = s
}
async function confirmBook() {
  if (!selectedSchedule.value) {
    ElMessage.warning('请选择时段')
    return
  }
  submitting.value = true
  try {
    await appointmentBook({ scheduleId: selectedSchedule.value.id })
    ElMessage.success('预约成功，请按时就诊')
    selectedSchedule.value = null
    period.value = ''
    step.value = 0
    loadSchedules()
  } finally {
    submitting.value = false
  }
}

async function loadDoctors() {
  const res = await doctorList({ departmentId: selectedDept.value.id })
  doctors.value = res.data
}
async function loadSchedules() {
  if (!selectedDoctor.value.id || !date.value) return
  const res = await scheduleList({ doctorId: selectedDoctor.value.id, startDate: date.value, endDate: date.value })
  schedules.value = res.data
  selectedSchedule.value = null
}

onMounted(async () => {
  const res = await deptList()
  departments.value = res.data
})
</script>

<style scoped>
.booking {
  max-width: 1100px;
  margin: 0 auto;
}
.wizard-card {
  border-radius: 16px;
  border: none;
  padding: 10px 20px 30px;
}
.steps {
  margin: 20px 0 30px;
}
.step-body {
  min-height: 320px;
}
.section-title {
  font-size: 16px;
  color: #134e4a;
  margin-bottom: 18px;
  font-weight: 600;
}
.highlight {
  color: #0d9488;
  margin-right: 12px;
}
.dept-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}
.dept-card {
  background: #f0fdfa;
  border: 1px solid #ccfbf1;
  border-radius: 14px;
  padding: 22px 10px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}
.dept-card:hover {
  background: #ccfbf1;
  transform: translateY(-3px);
  box-shadow: 0 8px 18px rgba(13, 148, 136, 0.15);
}
.dept-icon {
  color: #0d9488;
  margin-bottom: 10px;
}
.dept-name {
  font-size: 15px;
  color: #134e4a;
  font-weight: 600;
}
.dept-meta {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 4px;
}
.doctor-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.doctor-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.2s;
}
.doctor-card:hover {
  border-color: #0d9488;
  background: #f0fdfa;
}
.doc-avatar {
  background: #0d9488;
  color: #fff;
  font-size: 22px;
}
.doc-info {
  flex: 1;
}
.doc-name {
  font-size: 16px;
  color: #134e4a;
  font-weight: 600;
  margin-bottom: 6px;
}
.doc-specialty {
  font-size: 13px;
  color: #64748b;
}
.doc-fee {
  color: #f59e0b;
  font-weight: 700;
}
.date-row {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}
.date-item {
  width: 84px;
  text-align: center;
  padding: 12px 0;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}
.date-item.active {
  border-color: #0d9488;
  background: #0d9488;
  color: #fff;
}
.date-week {
  font-size: 13px;
  margin-bottom: 6px;
}
.date-day {
  font-size: 16px;
  font-weight: 700;
}
.period-row {
  display: flex;
  gap: 16px;
}
.period-card {
  width: 200px;
  padding: 18px;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  text-align: center;
}
.period-card.active {
  border-color: #0d9488;
  background: #f0fdfa;
  color: #0d9488;
}
.period-card.disabled {
  opacity: 0.45;
  cursor: not-allowed;
}
.period-name {
  font-size: 16px;
  font-weight: 600;
}
.period-state {
  font-size: 12px;
  margin-top: 6px;
}
.confirm-box {
  max-width: 700px;
  margin: 0 auto;
}
.confirm-actions {
  margin-top: 24px;
  text-align: center;
}
</style>
