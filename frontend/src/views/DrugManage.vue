<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="head-row">
        <span class="page-title">药品管理</span>
        <el-button type="success" @click="exportExcel">导出 Excel</el-button>
      </div>
    </template>
    <el-form inline>
      <el-form-item label="药品名称"><el-input v-model="query.name" placeholder="名称" clearable style="width: 170px" /></el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="success" @click="openAdd">新增药品</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="records" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="药品名称" width="180" />
      <el-table-column prop="spec" label="规格" width="150" />
      <el-table-column prop="unit" label="单位" width="80" />
      <el-table-column prop="price" label="单价" width="90" />
      <el-table-column prop="stock" label="库存" width="90" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="query.size" :current-page="query.current" @current-change="onPage" />

    <el-dialog v-model="visible" :title="form.id ? '编辑药品' : '新增药品'" width="480px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="规格"><el-input v-model="form.spec" placeholder="如：0.25g*24粒" /></el-form-item>
        <el-form-item label="单位"><el-input v-model="form.unit" placeholder="如：盒" /></el-form-item>
        <el-form-item label="单价" prop="price"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { drugPage, drugSave, drugUpdate, drugDelete, exportDrugs } from '../api'

const records = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, name: '' })
const visible = ref(false)
const formRef = ref()
const form = reactive({ id: null, name: '', spec: '', unit: '盒', price: 0, stock: 0 })
const rules = {
  name: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入单价', trigger: 'blur' }]
}

async function load() {
  const res = await drugPage(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) { query.current = p; load() }
function openAdd() {
  Object.assign(form, { id: null, name: '', spec: '', unit: '盒', price: 0, stock: 0 })
  visible.value = true
}
function openEdit(row) {
  Object.assign(form, row)
  visible.value = true
}
async function submit() {
  await formRef.value.validate()
  if (form.id) await drugUpdate(form)
  else await drugSave(form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除药品「${row.name}」？`, '提示', { type: 'warning' })
  await drugDelete(row.id)
  ElMessage.success('已删除')
  load()
}
async function exportExcel() {
  const res = await exportDrugs()
  const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '药品清单.xlsx'
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}
onMounted(load)
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.head-row { display: flex; align-items: center; justify-content: space-between; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
