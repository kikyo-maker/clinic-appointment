<template>
  <div>
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="c in cards" :key="c.label">
        <div class="stat-card" :style="{ background: c.bg }">
          <div class="stat-icon"><el-icon :size="26"><component :is="c.icon" /></el-icon></div>
          <div>
            <div class="stat-value">{{ c.value }}</div>
            <div class="stat-label">{{ c.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="card-title">各科室就诊量对比</span></template>
          <div ref="deptChart" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="card-title">近 7 天预约趋势</span></template>
          <div ref="trendChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="24">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="card-title">医生工作量排行</span></template>
          <div ref="workChart" class="chart tall"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { statsDashboard, statsCharts } from '../api'

const deptChart = ref()
const trendChart = ref()
const workChart = ref()
let charts = []

const cards = reactive([
  { label: '科室数量', value: 0, icon: 'OfficeBuilding', bg: 'linear-gradient(135deg,#0d9488,#14b8a6)' },
  { label: '医生人数', value: 0, icon: 'UserFilled', bg: 'linear-gradient(135deg,#0ea5e9,#38bdf8)' },
  { label: '患者人数', value: 0, icon: 'Avatar', bg: 'linear-gradient(135deg,#8b5cf6,#a78bfa)' },
  { label: '今日挂号', value: 0, icon: 'Calendar', bg: 'linear-gradient(135deg,#f59e0b,#fbbf24)' }
])

function render() {
  const chart1 = echarts.init(deptChart.value)
  const chart2 = echarts.init(trendChart.value)
  const chart3 = echarts.init(workChart.value)
  charts = [chart1, chart2, chart3]
  const opt1 = {
    color: ['#0d9488'],
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: [], axisLabel: { rotate: 30 } },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: [], barWidth: '45%', itemStyle: { borderRadius: [6, 6, 0, 0] } }]
  }
  const opt2 = {
    color: ['#14b8a6'],
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: [], boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'line', data: [], smooth: true, areaStyle: { opacity: 0.15 } }]
  }
  const opt3 = {
    color: ['#0d9488'],
    tooltip: { trigger: 'axis' },
    grid: { left: 90, right: 40, top: 20, bottom: 30 },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: { type: 'category', data: [] },
    series: [{ type: 'bar', data: [], barWidth: '55%', itemStyle: { borderRadius: [0, 6, 6, 0] } }]
  }
  chart1.setOption(opt1)
  chart2.setOption(opt2)
  chart3.setOption(opt3)
}

async function load() {
  const [dash, chartData] = await Promise.all([statsDashboard(), statsCharts()])
  cards[0].value = dash.data.departmentCount ?? 0
  cards[1].value = dash.data.doctorCount ?? 0
  cards[2].value = dash.data.patientCount ?? 0
  cards[3].value = dash.data.todayAppointments ?? 0

  charts[0].setOption({
    xAxis: { data: chartData.data.deptVisits.map(i => i.name) },
    series: [{ data: chartData.data.deptVisits.map(i => i.value) }]
  })
  charts[1].setOption({
    xAxis: { data: chartData.data.trend.map(i => i.day) },
    series: [{ data: chartData.data.trend.map(i => i.cnt) }]
  })
  charts[2].setOption({
    yAxis: { data: chartData.data.doctorWorkload.map(i => i.name) },
    series: [{ data: chartData.data.doctorWorkload.map(i => i.value) }]
  })
}

function onResize() {
  charts.forEach(c => c.resize())
}

onMounted(() => {
  render()
  load()
  window.addEventListener('resize', onResize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  charts.forEach(c => c.dispose())
})
</script>

<style scoped>
.stat-card {
  color: #fff;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 6px 18px rgba(13, 148, 136, 0.15);
}
.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
}
.stat-label {
  font-size: 13px;
  opacity: 0.9;
}
.chart-card {
  border-radius: 16px;
  border: none;
  margin-bottom: 16px;
}
.card-title {
  font-weight: 600;
  color: #134e4a;
}
.chart {
  height: 320px;
}
.chart.tall {
  height: 300px;
}
</style>
