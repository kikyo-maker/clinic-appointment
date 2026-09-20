<template>
  <el-card shadow="never" class="page-card">
    <template #header><span class="page-title">科室管理</span></template>
    <el-form inline>
      <el-form-item label="科室名称"><el-input v-model="query.name" placeholder="名称" clearable style="width: 160px" /></el-form-item>
      <el-form-item label="分类">
        <el-select v-model="query.category" placeholder="全部" clearable style="width: 140px">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="success" @click="openAdd">新增科室</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="records" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="科室名称" width="160" />
      <el-table-column prop="category" label="分类" width="110" />
      <el-table-column prop="location" label="位置" width="140" />
      <el-table-column prop="intro" label="简介" min-width="220" show-overflow-tooltip />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="query.size" :current-page="query.current" @current-change="onPage" />

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑科室' : '新增科室'" width="520px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="科室名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="分类" prop="category"><el-input v-model="form.category" placeholder="如：内科/外科/儿科" /></el-form-item>
        <el-form-item label="位置"><el-input v-model="form.location" placeholder="如：门诊楼3层" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.intro" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deptPage, deptSave, deptUpdate, deptDelete } from '../api'

const records = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, name: '', category: '' })
const categories = ['内科', '外科', '儿科', '妇产科', '五官科', '皮肤科', '中医科']
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, name: '', category: '', location: '', intro: '' })
const rules = {
  name: [{ required: true, message: '请输入科室名称', trigger: 'blur' }],
  category: [{ required: true, message: '请输入分类', trigger: 'blur' }]
}

async function load() {
  const res = await deptPage(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) { query.current = p; load() }
function openAdd() {
  Object.assign(form, { id: null, name: '', category: '', location: '', intro: '' })
  dialogVisible.value = true
}
function openEdit(row) {
  Object.assign(form, row)
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  if (form.id) await deptUpdate(form)
  else await deptSave(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除科室「${row.name}」？`, '提示', { type: 'warning' })
  await deptDelete(row.id)
  ElMessage.success('已删除')
  load()
}
onMounted(load)
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
