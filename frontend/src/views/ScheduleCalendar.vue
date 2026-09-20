<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="head-row">
        <span class="page-title">我的排班（时间轴）</span>
        <div class="week-nav">
          <el-button size="small" @click="shiftWeek(-1)">上一周</el-button>
          <span class="week-label">{{ startDate }} ~ {{ endDate }}</span>
          <el-button size="small" @click="shiftWeek(1)">下一周</el-button>
        </div>
      </div>
    </template>
    <div class="timeline">
      <div class="day-col" v-for="d in week" :key="d.value">
        <div class="day-head" :class="{ today: d.value === today }">
          <div class="day-week">{{ d.week }}</div>
          <div class="day-date">{{ d.day }}</div>
        </div>
        <div class="slot" :class="slotClass(d.value, 'AM')">
          <div class="slot-period">上午</div>
          <div class="slot-state">{{ slotText(d.value, 'AM') }}</div>
        </div>
        <div class="slot" :class="slotClass(d.value, 'PM')">
          <div class="slot-period">下午</div>
          <div class="slot-state">{{ slotText(d.value, 'PM') }}</div>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import { scheduleList } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const weekStart = ref(dayjs().startOf('week').add(1, 'day')) // 周一起
const schedules = ref([])
const today = dayjs().format('YYYY-MM-DD')

const startDate = computed(() => weekStart.value.format('YYYY-MM-DD'))
const endDate = computed(() => weekStart.value.add(6, 'day').format('YYYY-MM-DD'))
const week = computed(() => {
  const arr = []
  const weekMap = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  for (let i = 0; i < 7; i++) {
    const d = weekStart.value.add(i, 'day')
    arr.push({ value: d.format('YYYY-MM-DD'), week: weekMap[d.day()], day: d.format('MM-DD') })
  }
  return arr
})

function find(date, period) {
  return schedules.value.find(s => s.scheduleDate === date && s.period === period)
}
function slotClass(date, period) {
  const s = find(date, period)
  if (!s) return 'empty'
  if (s.status !== 1) return 'closed'
  return 'open'
}
function slotText(date, period) {
  const s = find(date, period)
  if (!s) return '未排班'
  if (s.status !== 1) return '停诊'
  return `余 ${s.remain} / 共 ${s.total}`
}
function shiftWeek(n) {
  weekStart.value = weekStart.value.add(n * 7, 'day')
  load()
}
async function load() {
  const res = await scheduleList({
    doctorId: userStore.userInfo.doctorId,
    startDate: startDate.value,
    endDate: endDate.value
  })
  schedules.value = res.data
}
onMounted(load)
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.head-row { display: flex; align-items: center; justify-content: space-between; }
.week-nav { display: flex; align-items: center; gap: 10px; }
.week-label { color: #64748b; font-size: 14px; }
.timeline {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 12px;
  position: relative;
}
.timeline::before {
  content: '';
  position: absolute;
  top: 46px;
  left: 4px;
  right: 4px;
  height: 3px;
  background: #99f6e4;
  border-radius: 2px;
}
.day-col {
  position: relative;
}
.day-head {
  text-align: center;
  margin-bottom: 16px;
  padding: 8px;
  border-radius: 12px;
  background: #f0fdfa;
}
.day-head.today {
  background: #0d9488;
  color: #fff;
}
.day-week { font-size: 13px; }
.day-date { font-size: 16px; font-weight: 700; }
.slot {
  border-radius: 12px;
  padding: 14px 10px;
  text-align: center;
  margin-bottom: 10px;
  border: 1px solid #e2e8f0;
  background: #fff;
}
.slot.open {
  border-color: #0d9488;
  background: #ecfdf5;
}
.slot.closed {
  border-color: #fca5a5;
  background: #fef2f2;
}
.slot.empty {
  background: #f8fafc;
  color: #94a3b8;
}
.slot-period { font-weight: 600; font-size: 15px; color: #134e4a; margin-bottom: 6px; }
.slot-state { font-size: 12px; color: #64748b; }
</style>
