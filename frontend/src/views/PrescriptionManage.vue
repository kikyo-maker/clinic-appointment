<template>
  <el-card shadow="never" class="page-card">
    <template #header><span class="page-title">处方与收费</span></template>
    <el-tabs v-model="tab">
      <el-tab-pane v-if="role === 'DOCTOR'" label="开处方" name="create">
        <el-row :gutter="16">
          <el-col :span="10">
            <div class="sub-title">选择就诊患者</div>
            <div class="patient-list">
              <div v-for="a in patients" :key="a.id" class="patient-item" :class="{ active: form.appointmentId === a.id }" @click="pickPatient(a)">
                <div class="p-name">{{ a.patientName }} <el-tag size="small" effect="plain">{{ a.queueNo }}号</el-tag></div>
                <div class="p-meta">{{ a.departmentName }}</div>
              </div>
              <el-empty v-if="!patients.length" description="今日暂无患者" />
            </div>
          </el-col>
          <el-col :span="14">
            <div class="sub-title">药品明细</div>
            <el-table :data="form.items" size="small">
              <el-table-column label="药品" min-width="180">
                <template #default="{ row }">
                  <el-select v-model="row.drugId" filterable placeholder="选择药品" @change="onDrugChange(row)" style="width: 100%">
                    <el-option v-for="d in drugs" :key="d.id" :label="d.name" :value="d.id" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="单价" width="90">
                <template #default="{ row }">{{ row.unitPrice }}</template>
              </el-table-column>
              <el-table-column label="数量" width="130">
                <template #default="{ row }">
                  <el-input-number v-model="row.quantity" :min="1" size="small" />
                </template>
              </el-table-column>
              <el-table-column label="小计" width="90">
                <template #default="{ row }">{{ (row.unitPrice * row.quantity).toFixed(2) }}</template>
              </el-table-column>
              <el-table-column label="" width="60">
                <template #default="{ $index }">
                  <el-button type="danger" link @click="form.items.splice($index, 1)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-button style="margin-top: 10px" @click="addItem">+ 添加药品</el-button>
            <div class="total-bar">合计金额：<span class="total-amount">¥{{ totalAmount }}</span></div>
            <el-button type="primary" :loading="saving" :disabled="!form.appointmentId || !form.items.length" @click="submit">保存处方</el-button>
          </el-col>
        </el-row>
      </el-tab-pane>

      <el-tab-pane label="处方列表" name="list">
        <el-form inline>
          <el-form-item label="状态">
            <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px" @change="loadList">
              <el-option label="待缴费" :value="0" />
              <el-option label="已缴费" :value="1" />
              <el-option label="已退费" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadList">查询</el-button>
          </el-form-item>
        </el-form>
        <el-table :data="list" stripe>
          <el-table-column prop="id" label="处方号" width="90" />
          <el-table-column prop="patientName" label="患者" width="110" />
          <el-table-column prop="doctorName" label="医生" width="110" />
          <el-table-column prop="totalAmount" label="金额" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="['warning', 'success', 'danger'][row.status]">{{ ['待缴费', '已缴费', '已退费'][row.status] }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="开方时间" width="170" />
          <el-table-column label="操作" min-width="200">
            <template #default="{ row }">
              <el-button type="primary" link @click="view(row)">详情</el-button>
              <el-button v-if="row.status === 0" type="success" link @click="pay(row)">收费</el-button>
              <el-button v-if="row.status === 1" type="danger" link @click="refund(row)">退费</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination class="pager" layout="total, prev, pager, next" :total="listTotal" :page-size="query.size" :current-page="query.current" @current-change="onListPage" />
      </el-tab-pane>

      <el-tab-pane v-if="role === 'ADMIN'" label="缴费记录" name="payment">
        <el-table :data="payments" stripe>
          <el-table-column prop="id" label="流水号" width="90" />
          <el-table-column prop="patientName" label="患者" width="120" />
          <el-table-column prop="amount" label="金额" width="110" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '已缴费' : '已退费' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="payTime" label="缴费时间" width="180" />
        </el-table>
        <el-pagination class="pager" layout="total, prev, pager, next" :total="payTotal" :page-size="payQuery.size" :current-page="payQuery.current" @current-change="onPayPage" />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="detailVisible" title="处方详情" width="560px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="患者">{{ current.patientName }}</el-descriptions-item>
        <el-descriptions-item label="医生">{{ current.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ ['待缴费', '已缴费', '已退费'][current.status] }}</el-descriptions-item>
        <el-descriptions-item label="合计">¥{{ current.totalAmount }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="current.items" size="small" style="margin-top: 14px">
        <el-table-column prop="drugName" label="药品" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="unitPrice" label="单价" width="100" />
        <el-table-column prop="amount" label="小计" width="100" />
      </el-table>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import dayjs from 'dayjs'
import { ElMessage, ElMessageBox } from 'element-plus'
import { appointmentToday, drugList, rxCreate, rxPage, rxDetail, rxPay, rxRefund, paymentPage } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const role = computed(() => userStore.role)
const tab = ref(role.value === 'DOCTOR' ? 'create' : 'list')

// 开处方
const patients = ref([])
const drugs = ref([])
const saving = ref(false)
const form = reactive({ appointmentId: null, items: [] })

const totalAmount = computed(() => form.items.reduce((s, i) => s + (i.unitPrice || 0) * (i.quantity || 0), 0).toFixed(2))

function addItem() {
  form.items.push({ drugId: null, drugName: '', quantity: 1, unitPrice: 0 })
}
function onDrugChange(row) {
  const d = drugs.value.find(x => x.id === row.drugId)
  if (d) {
    row.drugName = d.name
    row.unitPrice = Number(d.price)
  }
}
function pickPatient(a) {
  form.appointmentId = a.id
}
async function submit() {
  if (!form.appointmentId) return ElMessage.warning('请选择患者')
  if (!form.items.length) return ElMessage.warning('请添加药品')
  if (form.items.some(i => !i.drugId)) return ElMessage.warning('请选择药品')
  saving.value = true
  try {
    await rxCreate({
      appointmentId: form.appointmentId,
      items: form.items.map(i => ({ drugId: i.drugId, drugName: i.drugName, quantity: i.quantity, unitPrice: i.unitPrice }))
    })
    ElMessage.success('处方保存成功')
    form.appointmentId = null
    form.items = []
    loadPatients()
  } finally {
    saving.value = false
  }
}

// 处方列表
const list = ref([])
const listTotal = ref(0)
const query = reactive({ current: 1, size: 10, status: null })
const detailVisible = ref(false)
const current = ref({ items: [] })

async function loadList() {
  const res = await rxPage(query)
  list.value = res.data.records
  listTotal.value = res.data.total
}
function onListPage(p) { query.current = p; loadList() }
async function view(row) {
  const res = await rxDetail(row.id)
  current.value = res.data
  detailVisible.value = true
}
async function pay(row) {
  await ElMessageBox.confirm('确认收取该笔费用？', '收费', { type: 'info' })
  await rxPay(row.id)
  ElMessage.success('收费成功')
  loadList()
}
async function refund(row) {
  await ElMessageBox.confirm('确认退费？', '退费', { type: 'warning' })
  await rxRefund(row.id)
  ElMessage.success('已退费')
  loadList()
}

// 缴费记录
const payments = ref([])
const payTotal = ref(0)
const payQuery = reactive({ current: 1, size: 10 })
async function loadPayments() {
  const res = await paymentPage(payQuery)
  payments.value = res.data.records
  payTotal.value = res.data.total
}
function onPayPage(p) { payQuery.current = p; loadPayments() }

async function loadPatients() {
  if (role.value !== 'DOCTOR') return
  const res = await appointmentToday({ doctorId: userStore.userInfo.doctorId, date: dayjs().format('YYYY-MM-DD') })
  patients.value = res.data.filter(r => r.status !== 3 && r.status !== 4)
}

onMounted(async () => {
  const d = await drugList()
  drugs.value = d.data
  loadPatients()
  loadList()
  loadPayments()
})
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.sub-title { font-weight: 600; color: #134e4a; margin-bottom: 12px; }
.patient-list { max-height: 400px; overflow: auto; }
.patient-item {
  padding: 12px 14px;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  margin-bottom: 10px;
  cursor: pointer;
}
.patient-item.active { border-color: #0d9488; background: #f0fdfa; }
.p-name { font-weight: 600; color: #134e4a; }
.p-meta { font-size: 12px; color: #64748b; margin-top: 4px; }
.total-bar { margin: 14px 0; font-size: 14px; color: #475569; }
.total-amount { font-size: 22px; font-weight: 700; color: #f59e0b; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
