<template>
  <div class="statistics">
    <div class="header-section">
      <h2>数据统计</h2>
      <div class="total-count">已发布新闻总数: {{ statistics.totalPublished || 0 }}</div>
    </div>

    <div class="charts-grid">
      <div class="chart-box">
        <div class="chart-title">各类型新闻信息浏览量统计</div>
        <div ref="categoryViewChartRef" class="chart-container"></div>
      </div>

      <div class="chart-box">
        <div class="chart-title">每日新闻发布数量（最近30天）</div>
        <div ref="dailyChartRef" class="chart-container"></div>
      </div>

      <div class="chart-box">
        <div class="chart-title">新闻栏目包含新闻数量统计</div>
        <div ref="categoryChartRef" class="chart-container"></div>
      </div>

      <div class="chart-box">
        <div class="chart-title">记者发布新闻数量统计</div>
        <div ref="reporterChartRef" class="chart-container"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getStatistics } from '../api/index'

const statistics = ref({})
const categoryViewChartRef = ref(null)
const dailyChartRef = ref(null)
const categoryChartRef = ref(null)
const reporterChartRef = ref(null)

let categoryViewChart = null
let dailyChart = null
let categoryChart = null
let reporterChart = null

const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    if (res.code === 200) {
      statistics.value = res.data
      await nextTick()
      initAllCharts()
    }
  } catch (error) {
    console.error('加载统计失败', error)
  }
}

const initAllCharts = () => {
  initCategoryViewChart()
  initDailyChart()
  initCategoryChart()
  initReporterChart()
}

// 各类型新闻信息浏览量统计图
const initCategoryViewChart = () => {
  if (!categoryViewChartRef.value) return
  
  categoryViewChart = echarts.init(categoryViewChartRef.value)
  
  const categoryViewCount = statistics.value.categoryViewCount || {}
  const categories = Object.keys(categoryViewCount)
  const values = Object.values(categoryViewCount)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: categories
    },
    yAxis: {
      type: 'value'
    },
    series: [{
      data: values,
      type: 'bar',
      itemStyle: {
        color: '#409EFF'
      }
    }]
  }
  
  categoryViewChart.setOption(option)
}

// 每日新闻发布数量曲线图
const initDailyChart = () => {
  if (!dailyChartRef.value) return
  
  dailyChart = echarts.init(dailyChartRef.value)
  
  const dailyCount = statistics.value.dailyCount || {}
  const dates = Object.keys(dailyCount).sort()
  const values = dates.map(date => dailyCount[date] || 0)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value'
    },
    series: [{
      data: values,
      type: 'line',
      itemStyle: {
        color: '#67C23A'
      }
    }]
  }
  
  dailyChart.setOption(option)
}

// 栏目新闻数量柱状图
const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  
  categoryChart = echarts.init(categoryChartRef.value)
  
  const categoryCount = statistics.value.categoryCount || {}
  const categories = Object.keys(categoryCount)
  const values = Object.values(categoryCount)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: categories
    },
    yAxis: {
      type: 'value'
    },
    series: [{
      data: values,
      type: 'bar',
      itemStyle: {
        color: '#E6A23C'
      }
    }]
  }
  
  categoryChart.setOption(option)
}

// 记者发布新闻数量统计图
const initReporterChart = () => {
  if (!reporterChartRef.value) return
  
  reporterChart = echarts.init(reporterChartRef.value)
  
  const reporterCount = statistics.value.reporterCount || {}
  const reporters = Object.keys(reporterCount)
  const values = Object.values(reporterCount)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: reporters,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value'
    },
    series: [{
      data: values,
      type: 'bar',
      itemStyle: {
        color: '#F56C6C'
      }
    }]
  }
  
  reporterChart.setOption(option)
}

onMounted(() => {
  loadStatistics()
  // 窗口大小改变时重新渲染图表
  window.addEventListener('resize', () => {
    if (categoryViewChart) categoryViewChart.resize()
    if (dailyChart) dailyChart.resize()
    if (categoryChart) categoryChart.resize()
    if (reporterChart) reporterChart.resize()
  })
})

onBeforeUnmount(() => {
  if (categoryViewChart) categoryViewChart.dispose()
  if (dailyChart) dailyChart.dispose()
  if (categoryChart) categoryChart.dispose()
  if (reporterChart) reporterChart.dispose()
  window.removeEventListener('resize', () => {})
})
</script>

<style scoped>
.statistics {
  padding: 15px;
}

.header-section {
  margin-bottom: 20px;
  padding: 10px;
  border-bottom: 1px solid #ddd;
}

.header-section h2 {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: normal;
}

.total-count {
  font-size: 14px;
  color: #333;
}

.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.chart-box {
  border: 1px solid #ddd;
  padding: 10px;
  background: #fff;
}

.chart-title {
  font-size: 14px;
  margin-bottom: 10px;
  color: #333;
}

.chart-container {
  width: 100%;
  height: 300px;
}
</style>

