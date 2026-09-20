<template>
  <el-card shadow="never" class="page-card">
    <template #header><span class="page-title">我的病历</span></template>
    <el-table :data="records" stripe>
      <el-table-column prop="id" label="病历号" width="90" />
      <el-table-column prop="departmentName" label="科室" width="130" />
      <el-table-column prop="doctorName" label="就诊医生" width="110" />
      <el-table-column prop="appointmentDate" label="就诊日期" width="120" />
      <el-table-column prop="diagnosis" label="诊断" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button type="primary" link @click="view(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="query.size" :current-page="query.current" @current-change="onPage" />

    <el-dialog v-model="dialogVisible" title="病历详情" width="640px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="科室">{{ current.departmentName }}</el-descriptions-item>
        <el-descriptions-item label="医生">{{ current.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="就诊日期">{{ current.appointmentDate }}</el-descriptions-item>
        <el-descriptions-item label="患者">{{ current.patientName }}</el-descriptions-item>
        <el-descriptions-item label="主诉" :span="2">{{ current.chiefComplaint }}</el-descriptions-item>
        <el-descriptions-item label="现病史" :span="2">{{ current.presentIllness }}</el-descriptions-item>
        <el-descriptions-item label="诊断" :span="2">{{ current.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="医嘱" :span="2">{{ current.advice }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { recordMy } from '../api'

const records = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10 })
const dialogVisible = ref(false)
const current = ref({})

async function load() {
  const res = await recordMy(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) {
  query.current = p
  load()
}
function view(row) {
  current.value = row
  dialogVisible.value = true
}
onMounted(load)
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
