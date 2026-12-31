<template>
  <div>
    <!-- 统计卡片 -->
    <el-row :gutter="16">
      <el-col :span="4" v-for="card in cards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>案件状态分布</template>
          <div ref="statusChart" style="height: 320px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>案件类型分布</template>
          <div ref="typeChart" style="height: 320px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>近 6 个月新增案件</template>
          <div ref="monthChart" style="height: 320px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getDashboard } from '../api'

const data = ref({})
const cards = ref([])

const statusChart = ref(null)
const typeChart = ref(null)
const monthChart = ref(null)
let charts = []

const render = () => {
  cards.value = [
    { label: '案件总数', value: data.value.totalCases ?? 0, color: '#409EFF' },
    { label: '进行中案件', value: data.value.activeCases ?? 0, color: '#E6A23C' },
    { label: '已结案件', value: data.value.closedCases ?? 0, color: '#67C23A' },
    { label: '客户总数', value: data.value.totalClients ?? 0, color: '#909399' },
    { label: '律师人数', value: data.value.totalLawyers ?? 0, color: '#F56C6C' },
    { label: '待办任务', value: data.value.pendingTasks ?? 0, color: '#9C27B0' }
  ]

  charts.forEach(c => c.dispose())
  charts = []

  // 状态分布
  const c1 = echarts.init(statusChart.value)
  c1.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      data: (data.value.statusDist || []).map(i => ({ name: i.name, value: i.value })),
      label: { formatter: '{b}: {c}' }
    }]
  })
  charts.push(c1)

  // 类型分布
  const c2 = echarts.init(typeChart.value)
  c2.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      data: (data.value.typeDist || []).map(i => ({ name: i.name, value: i.value })),
      label: { formatter: '{b}: {c}' }
    }]
  })
  charts.push(c2)

  // 月度趋势
  const months = (data.value.monthTrend || []).map(i => i.month)
  const values = (data.value.monthTrend || []).map(i => i.value)
  const c3 = echarts.init(monthChart.value)
  c3.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'bar',
      data: values,
      barWidth: 28,
      itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] },
      label: { show: true, position: 'top' }
    }]
  })
  charts.push(c3)
}

onMounted(async () => {
  data.value = await getDashboard()
  render()
  window.addEventListener('resize', () => charts.forEach(c => c.resize()))
})

onUnmounted(() => {
  charts.forEach(c => c.dispose())
})
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-value { font-size: 30px; font-weight: 700; }
.stat-label { margin-top: 6px; color: #909399; font-size: 13px; }
</style>
