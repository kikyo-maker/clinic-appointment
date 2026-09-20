<template>
  <el-row :gutter="16">
    <el-col :span="8">
      <el-card shadow="never" class="page-card">
        <template #header><span class="page-title">选择患者</span></template>
        <el-input v-model="keyword" placeholder="搜索患者姓名" clearable style="margin-bottom: 12px" />
        <div class="patient-list">
          <div v-for="a in filtered" :key="a.id" class="patient-item" :class="{ active: current && current.id === a.id }" @click="pick(a)">
            <div class="p-name">{{ a.patientName }} <el-tag size="small" effect="plain">{{ a.queueNo }}号</el-tag></div>
            <div class="p-meta">{{ a.departmentName }} · {{ a.period === 'AM' ? '上午' : '下午' }}</div>
          </div>
          <el-empty v-if="!filtered.length" description="暂无患者" />
        </div>
      </el-card>
    </el-col>
    <el-col :span="16">
      <el-card shadow="never" class="page-card">
        <template #header><span class="page-title">填写病历</span></template>
        <el-empty v-if="!current" description="请选择左侧患者" />
        <el-form v-else :model="form" label-width="90px">
          <el-form-item label="患者">
            <el-input :model-value="current.patientName" disabled />
          </el-form-item>
          <el-form-item label="主诉" required>
            <el-input v-model="form.chiefComplaint" placeholder="如：咳嗽咳痰3天" />
          </el-form-item>
          <el-form-item label="现病史">
            <el-input v-model="form.presentIllness" type="textarea" :rows="3" placeholder="现病史描述" />
          </el-form-item>
          <el-form-item label="诊断" required>
            <el-input v-model="form.diagnosis" placeholder="如：急性支气管炎" />
          </el-form-item>
          <el-form-item label="医嘱">
            <el-input v-model="form.advice" type="textarea" :rows="3" placeholder="用药及注意事项" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="submit">保存病历</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { appointmentToday, recordSave } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const records = ref([])
const current = ref(null)
const keyword = ref('')
const saving = ref(false)
const form = reactive({ appointmentId: null, chiefComplaint: '', presentIllness: '', diagnosis: '', advice: '' })

const filtered = computed(() => {
  if (!keyword.value) return records.value
  return records.value.filter(r => r.patientName && r.patientName.includes(keyword.value))
})

function pick(a) {
  current.value = a
  form.appointmentId = a.id
  form.chiefComplaint = ''
  form.presentIllness = ''
  form.diagnosis = ''
  form.advice = ''
}

async function load() {
  const res = await appointmentToday({ doctorId: userStore.userInfo.doctorId, date: dayjs().format('YYYY-MM-DD') })
  records.value = res.data.filter(r => r.status !== 3 && r.status !== 4)
}

async function submit() {
  if (!form.appointmentId) return
  if (!form.chiefComplaint || !form.diagnosis) {
    ElMessage.warning('请填写主诉和诊断')
    return
  }
  saving.value = true
  try {
    await recordSave({ ...form })
    ElMessage.success('病历保存成功')
    load()
    pick({ ...current.value, patientName: '' })
    current.value = null
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.patient-list { max-height: 480px; overflow: auto; }
.patient-item {
  padding: 12px 14px;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s;
}
.patient-item:hover, .patient-item.active {
  border-color: #0d9488;
  background: #f0fdfa;
}
.p-name { font-weight: 600; color: #134e4a; }
.p-meta { font-size: 12px; color: #64748b; margin-top: 4px; }
</style>
