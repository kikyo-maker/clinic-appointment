<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="head-row">
        <span class="page-title">挂号管理</span>
        <el-button type="success" @click="exportExcel">导出 Excel</el-button>
      </div>
    </template>
    <el-form inline>
      <el-form-item label="科室">
        <el-select v-model="query.departmentId" placeholder="全部" clearable style="width: 170px" @change="load">
          <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px" @change="load">
          <el-option label="待就诊" :value="0" />
          <el-option label="就诊中" :value="1" />
          <el-option label="已完成" :value="2" />
          <el-option label="已过号" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item label="日期">
        <el-date-picker v-model="query.date" type="date" value-format="YYYY-MM-DD" @change="load" style="width: 160px" />
      </el-form-item>
      <el-form-item label="患者"><el-input v-model="query.patientName" placeholder="姓名" clearable style="width: 130px" /></el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="records" stripe>
      <el-table-column prop="id" label="单号" width="80" />
      <el-table-column prop="patientName" label="患者" width="100" />
      <el-table-column prop="doctorName" label="医生" width="100" />
      <el-table-column prop="departmentName" label="科室" width="130" />
      <el-table-column prop="appointmentDate" label="日期" width="110" />
      <el-table-column label="时段" width="70">
        <template #default="{ row }">{{ row.period === 'AM' ? '上午' : '下午' }}</template>
      </el-table-column>
      <el-table-column prop="queueNo" label="排队号" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="['warning', 'primary', 'success', 'danger', 'info'][row.status]">{{ ['待就诊', '就诊中', '已完成', '已过号', '已取消'][row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="fee" label="挂号费" width="90" />
      <el-table-column prop="createTime" label="挂号时间" width="170" />
    </el-table>
    <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="query.size" :current-page="query.current" @current-change="onPage" />
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { appointmentPage, deptList, exportAppointments } from '../api'

const records = ref([])
const total = ref(0)
const departments = ref([])
const query = reactive({ current: 1, size: 10, departmentId: null, status: null, date: '', patientName: '' })

async function load() {
  const res = await appointmentPage(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) { query.current = p; load() }
async function exportExcel() {
  const res = await exportAppointments()
  const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '挂号记录.xlsx'
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}
onMounted(async () => {
  load()
  const d = await deptList()
  departments.value = d.data
})
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.head-row { display: flex; align-items: center; justify-content: space-between; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
