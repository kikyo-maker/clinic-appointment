<template>
  <el-card shadow="never" class="page-card">
    <template #header><span class="page-title">医生管理</span></template>
    <el-form inline>
      <el-form-item label="姓名"><el-input v-model="query.name" placeholder="姓名" clearable style="width: 150px" /></el-form-item>
      <el-form-item label="科室">
        <el-select v-model="query.departmentId" placeholder="全部" clearable style="width: 180px">
          <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="success" @click="openAdd">新增医生</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="records" stripe>
      <el-table-column label="头像" width="80">
        <template #default="{ row }">
          <el-avatar :size="44" :src="row.avatar || ''" class="avatar">{{ row.name?.slice(0, 1) }}</el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="title" label="职称" width="120" />
      <el-table-column prop="departmentName" label="所属科室" width="140" />
      <el-table-column prop="specialty" label="擅长领域" min-width="200" show-overflow-tooltip />
      <el-table-column prop="regFee" label="挂号费" width="90" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="query.size" :current-page="query.current" @current-change="onPage" />

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑医生' : '新增医生'" width="620px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="职称" prop="title">
              <el-select v-model="form.title" style="width: 100%">
                <el-option label="主任医师" value="主任医师" />
                <el-option label="副主任医师" value="副主任医师" />
                <el-option label="主治医师" value="主治医师" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="所属科室" prop="departmentId">
          <el-select v-model="form.departmentId" style="width: 100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="擅长领域"><el-input v-model="form.specialty" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.intro" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="挂号费" prop="regFee"><el-input-number v-model="form.regFee" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="头像">
          <el-upload :show-file-list="false" :http-request="doUpload" accept="image/*">
            <div class="upload-box">
              <img v-if="form.avatar" :src="form.avatar" class="avatar-preview" />
              <el-icon v-else :size="24"><Plus /></el-icon>
              <span>上传头像</span>
            </div>
          </el-upload>
        </el-form-item>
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
import { doctorPage, doctorSave, doctorUpdate, doctorDelete, deptList, uploadAvatar } from '../api'

const records = ref([])
const total = ref(0)
const departments = ref([])
const query = reactive({ current: 1, size: 10, name: '', departmentId: null })
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, name: '', title: '主治医师', departmentId: null, specialty: '', intro: '', regFee: 10, avatar: '' })
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  title: [{ required: true, message: '请选择职称', trigger: 'change' }],
  departmentId: [{ required: true, message: '请选择科室', trigger: 'change' }]
}

async function load() {
  const res = await doctorPage(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) { query.current = p; load() }
function openAdd() {
  Object.assign(form, { id: null, name: '', title: '主治医师', departmentId: null, specialty: '', intro: '', regFee: 10, avatar: '' })
  dialogVisible.value = true
}
function openEdit(row) {
  Object.assign(form, row)
  dialogVisible.value = true
}
async function doUpload(opt) {
  const fd = new FormData()
  fd.append('file', opt.file)
  const res = await uploadAvatar(fd)
  form.avatar = res.data.url
  ElMessage.success('上传成功')
}
async function submit() {
  await formRef.value.validate()
  if (form.id) await doctorUpdate(form)
  else await doctorSave(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除医生「${row.name}」？`, '提示', { type: 'warning' })
  await doctorDelete(row.id)
  ElMessage.success('已删除')
  load()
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
.pager { margin-top: 16px; justify-content: flex-end; }
.avatar { background: #0d9488; color: #fff; }
.upload-box {
  width: 100px;
  height: 100px;
  border: 1px dashed #0d9488;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #0d9488;
  cursor: pointer;
  overflow: hidden;
}
.avatar-preview { width: 100%; height: 100%; object-fit: cover; }
</style>
