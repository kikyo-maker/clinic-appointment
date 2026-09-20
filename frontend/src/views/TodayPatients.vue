<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="head-row">
          <span class="page-title">今日患者 · 叫号队列</span>
          <div>
            <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" @change="load" style="width: 160px" />
            <el-button type="primary" style="margin-left: 10px" @click="load">刷新</el-button>
          </div>
        </div>
      </template>

      <div v-if="currentPatient" class="calling">
        <div class="calling-label">当前叫号</div>
        <div class="calling-no">{{ currentPatient.queueNo }}</div>
        <div class="calling-info">
          <div class="calling-name">{{ currentPatient.patientName }}</div>
          <div class="calling-dept">{{ currentPatient.departmentName }} · 待就诊</div>
        </div>
      </div>

      <el-table :data="records" stripe>
        <el-table-column prop="queueNo" label="排队号" width="90" />
        <el-table-column prop="patientName" label="患者" width="120" />
        <el-table-column prop="departmentName" label="科室" width="130" />
        <el-table-column label="时段" width="80">
          <template #default="{ row }">{{ row.period === 'AM' ? '上午' : '下午' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="挂号时间" width="170" />
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" size="small" @click="call(row)">叫号</el-button>
            <el-button v-if="row.status === 0" type="warning" size="small" @click="pass(row)">过号</el-button>
            <el-button v-if="row.status === 1" type="success" size="small" @click="done(row)">完成</el-button>
            <el-button v-if="row.status === 1" type="warning" size="small" @click="pass(row)">过号</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { appointmentToday, appointmentStatus } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const date = ref(dayjs().format('YYYY-MM-DD'))
const records = ref([])

const statusText = s => ['待就诊', '就诊中', '已完成', '已过号', '已取消'][s] || s
const statusTag = s => ['warning', 'primary', 'success', 'danger', 'info'][s] || 'info'
const currentPatient = computed(() => records.value.find(r => r.status === 1) || records.value.find(r => r.status === 0) || null)

async function load() {
  const res = await appointmentToday({ doctorId: userStore.userInfo.doctorId, date: date.value })
  records.value = res.data
}
async function call(row) {
  await appointmentStatus(row.id, 1)
  ElMessage.success(`已叫号 ${row.patientName}（${row.queueNo} 号）`)
  load()
}
async function pass(row) {
  await appointmentStatus(row.id, 3)
  ElMessage.success('已标记过号')
  load()
}
async function done(row) {
  await appointmentStatus(row.id, 2)
  ElMessage.success('已完成就诊')
  load()
}
onMounted(load)
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.head-row { display: flex; align-items: center; justify-content: space-between; }
.calling {
  display: flex;
  align-items: center;
  gap: 20px;
  background: linear-gradient(135deg, #0d9488, #14b8a6);
  color: #fff;
  border-radius: 16px;
  padding: 20px 26px;
  margin-bottom: 20px;
}
.calling-label { font-size: 14px; opacity: 0.9; }
.calling-no {
  font-size: 44px;
  font-weight: 800;
  background: rgba(255, 255, 255, 0.2);
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.calling-name { font-size: 20px; font-weight: 700; }
.calling-dept { font-size: 13px; opacity: 0.85; margin-top: 4px; }
</style>
