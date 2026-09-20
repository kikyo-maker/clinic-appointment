<template>
  <el-card shadow="never" class="page-card">
    <template #header><span class="page-title">排班管理</span></template>
    <el-form inline>
      <el-form-item label="科室">
        <el-select v-model="query.departmentId" placeholder="全部" clearable style="width: 170px" @change="load">
          <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="日期">
        <el-date-picker v-model="query.date" type="date" value-format="YYYY-MM-DD" placeholder="日期" @change="load" style="width: 160px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="success" @click="openBatch">批量排班</el-button>
        <el-button @click="openAdd">新增排班</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="records" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="doctorName" label="医生" width="110" />
      <el-table-column prop="departmentName" label="科室" width="140" />
      <el-table-column prop="scheduleDate" label="日期" width="120" />
      <el-table-column label="时段" width="80">
        <template #default="{ row }">{{ row.period === 'AM' ? '上午' : '下午' }}</template>
      </el-table-column>
      <el-table-column label="号源" width="120">
        <template #default="{ row }">{{ row.remain }} / {{ row.total }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '停诊' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="180">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" type="warning" link @click="toggleStatus(row, 0)">停诊</el-button>
          <el-button v-else type="success" link @click="toggleStatus(row, 1)">恢复</el-button>
          <el-button type="danger" link @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="query.size" :current-page="query.current" @current-change="onPage" />

    <el-dialog v-model="batchVisible" title="批量排班" width="520px">
      <el-form :model="batch" label-width="90px">
        <el-form-item label="医生" required>
          <el-select v-model="batch.doctorId" filterable style="width: 100%">
            <el-option v-for="doc in doctors" :key="doc.id" :label="`${doc.name}（${doc.departmentName}）`" :value="doc.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" required>
          <el-date-picker v-model="batch.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" required>
          <el-date-picker v-model="batch.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="时段" required>
          <el-checkbox-group v-model="batch.periods">
            <el-checkbox label="AM">上午</el-checkbox>
            <el-checkbox label="PM">下午</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="号源总数">
          <el-input-number v-model="batch.total" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBatch">生成排班</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="addVisible" title="新增排班" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="医生" required>
          <el-select v-model="form.doctorId" filterable style="width: 100%">
            <el-option v-for="doc in doctors" :key="doc.id" :label="`${doc.name}（${doc.departmentName}）`" :value="doc.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" required>
          <el-date-picker v-model="form.scheduleDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="时段" required>
          <el-radio-group v-model="form.period">
            <el-radio label="AM">上午</el-radio>
            <el-radio label="PM">下午</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="号源总数">
          <el-input-number v-model="form.total" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { schedulePage, scheduleSave, scheduleBatch, scheduleStatus, scheduleDelete, deptList, doctorList } from '../api'

const records = ref([])
const total = ref(0)
const departments = ref([])
const doctors = ref([])
const query = reactive({ current: 1, size: 10, departmentId: null, date: '' })

const batchVisible = ref(false)
const addVisible = ref(false)
const batch = reactive({ doctorId: null, startDate: '', endDate: '', periods: ['AM', 'PM'], total: 20 })
const form = reactive({ doctorId: null, scheduleDate: '', period: 'AM', total: 20 })

async function load() {
  const res = await schedulePage(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) { query.current = p; load() }
function openBatch() {
  Object.assign(batch, { doctorId: null, startDate: '', endDate: '', periods: ['AM', 'PM'], total: 20 })
  batchVisible.value = true
}
function openAdd() {
  Object.assign(form, { doctorId: null, scheduleDate: '', period: 'AM', total: 20 })
  addVisible.value = true
}
async function submitBatch() {
  if (!batch.doctorId || !batch.startDate || !batch.endDate || !batch.periods.length) {
    return ElMessage.warning('请完整填写排班信息')
  }
  const res = await scheduleBatch(batch)
  ElMessage.success(`成功生成 ${res.data.count} 条排班`)
  batchVisible.value = false
  load()
}
async function submitAdd() {
  if (!form.doctorId || !form.scheduleDate || !form.period) {
    return ElMessage.warning('请完整填写排班信息')
  }
  await scheduleSave(form)
  ElMessage.success('新增成功')
  addVisible.value = false
  load()
}
async function toggleStatus(row, status) {
  await scheduleStatus(row.id, status)
  ElMessage.success(status === 1 ? '已恢复' : '已停诊')
  load()
}
async function remove(row) {
  await ElMessageBox.confirm('确定删除该排班？', '提示', { type: 'warning' })
  await scheduleDelete(row.id)
  ElMessage.success('已删除')
  load()
}
onMounted(async () => {
  load()
  const d = await deptList()
  departments.value = d.data
  const dd = await doctorList()
  doctors.value = dd.data
})
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
