<template>
  <div>
    <!-- 数字卡片 -->
    <el-row :gutter="16" class="cards">
      <el-col :xs="12" :sm="8" :md="6" v-for="card in cards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 趋势图 -->
    <el-card shadow="never" class="chart-card">
      <template #header>近 7 天预约趋势</template>
      <div ref="chartRef" class="chart"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getStats } from '../api/dashboard'

const stats = ref(null)
const chartRef = ref(null)
let chart = null

const cards = computed(() => [
  { label: '总注册用户', value: stats.value?.totalUser ?? '-', color: '#d4789f' },
  { label: '套餐总数', value: stats.value?.totalPackage ?? '-', color: '#67c23a' },
  { label: '上架套餐数', value: stats.value?.onShelfPackage ?? '-', color: '#409eff' },
  { label: '预约总数量', value: stats.value?.totalBook ?? '-', color: '#e6a23c' },
  { label: '今日新增预约', value: stats.value?.todayBook ?? '-', color: '#f56c6c' }
])

function renderChart(trend) {
  if (!chartRef.value) return
  chart = echarts.init(chartRef.value)
  const dates = trend.map(t => t.date)
  const counts = trend.map(t => t.count)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '预约数',
        type: 'line',
        smooth: true,
        data: counts,
        areaStyle: { opacity: 0.15 },
        itemStyle: { color: '#e8a0bf' },
        lineStyle: { color: '#d4789f', width: 3 }
      }
    ]
  })
}

function onResize() {
  chart && chart.resize()
}

onMounted(async () => {
  try {
    stats.value = await getStats()
    if (stats.value?.trend) renderChart(stats.value.trend)
  } catch (e) {}
  window.addEventListener('resize', onResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  chart && chart.dispose()
})
</script>

<style scoped>
.cards {
  margin-bottom: 18px;
}
.stat-card {
  text-align: center;
  margin-bottom: 12px;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
}
.stat-label {
  margin-top: 6px;
  font-size: 13px;
  color: #909399;
}
.chart-card {
  margin-top: 6px;
}
.chart {
  height: 340px;
}
</style>
