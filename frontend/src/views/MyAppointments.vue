<template>
  <el-card shadow="never" class="page-card">
    <template #header><span class="page-title">我的挂号</span></template>
    <el-form inline>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width: 150px" @change="load">
          <el-option label="待就诊" :value="0" />
          <el-option label="就诊中" :value="1" />
          <el-option label="已完成" :value="2" />
          <el-option label="已过号" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="records" stripe>
      <el-table-column prop="id" label="挂号单号" width="90" />
      <el-table-column prop="departmentName" label="科室" width="130" />
      <el-table-column prop="doctorName" label="医生" width="110" />
      <el-table-column label="职称" width="110">
        <template #default="{ row }">{{ row.doctorTitle }}</template>
      </el-table-column>
      <el-table-column prop="appointmentDate" label="就诊日期" width="120" />
      <el-table-column label="时段" width="80">
        <template #default="{ row }">{{ row.period === 'AM' ? '上午' : '下午' }}</template>
      </el-table-column>
      <el-table-column prop="queueNo" label="排队号" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="fee" label="挂号费" width="90" />
      <el-table-column label="操作" min-width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="danger" link @click="cancel(row)">取消预约</el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="query.size" :current-page="query.current" @current-change="onPage" />
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { appointmentMy, appointmentCancel } from '../api'

const records = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, status: null })

const statusText = s => ['待就诊', '就诊中', '已完成', '已过号', '已取消'][s] || s
const statusTag = s => ['warning', 'primary', 'success', 'danger', 'info'][s] || 'info'

async function load() {
  const res = await appointmentMy(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) {
  query.current = p
  load()
}
async function cancel(row) {
  await ElMessageBox.confirm('确定取消该预约吗？取消后将释放号源。', '提示', { type: 'warning' })
  await appointmentCancel(row.id)
  ElMessage.success('已取消')
  load()
}
onMounted(load)
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
