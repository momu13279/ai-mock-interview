<template>
  <div class="growth-page">
    <h2>成长曲线</h2>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-value">{{ growthData.trend.length }}</div>
          <div class="stat-label">面试次数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-value" :class="improvementClass">{{ growthData.improvement > 0 ? '+' : '' }}{{ growthData.improvement }}</div>
          <div class="stat-label">较首次提升</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-value">{{ growthData.averageScore }}</div>
          <div class="stat-label">平均得分</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 维度切换 -->
    <el-card class="chart-card">
      <template #header>
        <div class="chart-header">
          <span>得分趋势</span>
          <el-radio-group v-model="currentDimension" size="small" @change="loadGrowth">
            <el-radio-button :label="0">综合得分</el-radio-button>
            <el-radio-button :label="1">技术能力</el-radio-button>
            <el-radio-button :label="2">逻辑思维</el-radio-button>
            <el-radio-button :label="3">表达自信</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <div ref="chartRef" style="width: 100%; height: 400px;"></div>
    </el-card>

    <!-- 面试记录 -->
    <el-card class="history-card">
      <template #header>
        <span>面试记录</span>
      </template>
      <el-table :data="growthData.trend" style="width: 100%">
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="score" label="得分" width="100">
          <template #default="{ row }">
            <el-tag :type="getScoreType(row.score)">{{ row.score }}分</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewReport(row.interviewId)">查看报告</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getGrowth } from '@/api/improve'

const router = useRouter()
const chartRef = ref(null)
let chartInstance = null

const currentDimension = ref(0)
const growthData = ref({
  trend: [],
  improvement: 0,
  averageScore: 0
})

const improvementClass = computed(() => {
  if (growthData.value.improvement > 0) return 'positive'
  if (growthData.value.improvement < 0) return 'negative'
  return ''
})

const getScoreType = (score) => {
  if (score >= 80) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

const loadGrowth = async () => {
  try {
    const res = await getGrowth(currentDimension.value)
    growthData.value = res
    updateChart()
  } catch (error) {
    console.error(error)
  }
}

const updateChart = () => {
  if (!chartInstance) return
  
  const dates = growthData.value.trend.map(item => item.date)
  const scores = growthData.value.trend.map(item => item.score)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        const data = params[0]
        return `${data.name}<br/>${growthData.value.dimensionName}: ${data.value}分`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        formatter: function(value) {
          return value.substring(5) // 只显示 MM-DD
        }
      }
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 100,
      axisLabel: {
        formatter: '{value}分'
      }
    },
    series: [{
      name: growthData.value.dimensionName,
      type: 'line',
      data: scores,
      smooth: true,
      symbol: 'circle',
      symbolSize: 10,
      lineStyle: {
        width: 3,
        color: '#409eff'
      },
      itemStyle: {
        color: '#409eff',
        borderWidth: 2,
        borderColor: '#fff'
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ]
        }
      },
      markLine: {
        data: [{
          type: 'average',
          name: '平均分',
          label: {
            formatter: '平均: {c}分'
          }
        }]
      }
    }]
  }
  
  chartInstance.setOption(option, true)
}

const viewReport = (interviewId) => {
  router.push(`/report/${interviewId}`)
}

onMounted(() => {
  chartInstance = echarts.init(chartRef.value)
  loadGrowth()
  
  window.addEventListener('resize', () => {
    chartInstance?.resize()
  })
})

onUnmounted(() => {
  chartInstance?.dispose()
})
</script>

<style scoped>
.growth-page {
  padding: 20px;
}

.growth-page h2 {
  margin-bottom: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
  padding: 20px;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 8px;
}

.stat-value.positive {
  color: #67c23a;
}

.stat-value.negative {
  color: #f56c6c;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-card {
  margin-bottom: 20px;
}
</style>
