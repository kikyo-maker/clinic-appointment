<template>
  <el-card shadow="never" class="page-card">
    <template #header><span class="page-title">缴费记录</span></template>
    <el-table :data="records" stripe>
      <el-table-column prop="id" label="流水号" width="90" />
      <el-table-column prop="prescriptionId" label="处方号" width="90" />
      <el-table-column prop="patientName" label="患者" width="120" />
      <el-table-column prop="amount" label="金额" width="110" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '已缴费' : '已退费' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="payTime" label="缴费时间" width="180" />
    </el-table>
    <el-pagination class="pager" layout="total, prev, pager, next" :total="total" :page-size="query.size" :current-page="query.current" @current-change="onPage" />
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { paymentPage } from '../api'

const records = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10 })

async function load() {
  const res = await paymentPage(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) { query.current = p; load() }
onMounted(load)
</script>

<style scoped>
.page-card { border-radius: 16px; border: none; }
.page-title { font-weight: 600; color: #134e4a; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
