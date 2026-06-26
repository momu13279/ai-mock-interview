<template>
  <div class="report-page">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-icon class="loading-icon" :size="40"><Loading /></el-icon>
      <p>正在加载报告...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-container">
      <el-icon :size="40" color="#f56c6c"><CircleClose /></el-icon>
      <p>{{ error }}</p>
      <el-button type="primary" @click="loadReport">重新加载</el-button>
      <el-button @click="router.push('/improve/history')">返回历史记录</el-button>
    </div>

    <!-- 报告内容 -->
    <template v-else-if="report">
      <el-card class="report-header">
        <div class="report-title">
          <h2>面试评估报告</h2>
          <el-tag size="large">{{ report.positionName }}</el-tag>
          <el-tag size="large" :type="difficultyType(report.difficulty)">{{ report.difficulty }}</el-tag>
        </div>
        
        <div class="total-score">
          <div class="score-circle">
            <el-progress
              type="dashboard"
              :percentage="report.totalScore"
              :color="scoreColor"
              :stroke-width="12"
            />
            <div class="score-label">综合得分</div>
          </div>
        </div>
      </el-card>
      
      <el-row :gutter="20" class="mt-20">
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>能力雷达图</span>
            </template>
            <v-chart class="radar-chart" :option="radarOption" autoresize />
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>维度得分</span>
            </template>
            <div class="dimension-scores">
              <div class="dimension-item">
                <span class="dimension-name">技术正确性</span>
                <el-progress :percentage="report.techScore" :color="'#409eff'" />
                <span class="dimension-value">{{ report.techScore }}分</span>
              </div>
              <div class="dimension-item">
                <span class="dimension-name">表达逻辑性</span>
                <el-progress :percentage="report.logicScore" :color="'#67c23a'" />
                <span class="dimension-value">{{ report.logicScore }}分</span>
              </div>
              <div class="dimension-item">
                <span class="dimension-name">回答自信度</span>
                <el-progress :percentage="report.confidenceScore" :color="'#e6a23c'" />
                <span class="dimension-value">{{ report.confidenceScore }}分</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-card class="mt-20">
        <template #header>
          <span>综合评价</span>
        </template>
        <p class="summary">{{ report.summary }}</p>
      </el-card>
      
      <el-row :gutter="20" class="mt-20">
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>优势</span>
            </template>
            <ul class="list">
              <li v-for="(item, index) in report.strengths" :key="index" class="strength-item">
                <el-icon color="#67c23a"><CircleCheck /></el-icon>
                {{ item }}
              </li>
            </ul>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>改进建议</span>
            </template>
            <ul class="list">
              <li v-for="(item, index) in report.suggestions" :key="index" class="suggestion-item">
                <el-icon color="#409eff"><InfoFilled /></el-icon>
                {{ item }}
              </li>
            </ul>
          </el-card>
        </el-col>
      </el-row>
      
      <el-card class="mt-20" v-if="report.questionDetails && report.questionDetails.length > 0">
        <template #header>
          <span>题目详情</span>
        </template>
        <el-collapse>
          <el-collapse-item 
            v-for="(item, index) in report.questionDetails" 
            :key="index"
            :title="`题目 ${index + 1}: ${(item.content || '').substring(0, 50)}${(item.content || '').length > 50 ? '...' : ''}`"
          >
            <p class="question-content">{{ item.content }}</p>
            <div class="question-scores">
              <el-tag>技术: {{ item.techScore || '-' }}分</el-tag>
              <el-tag type="success">逻辑: {{ item.logicScore || '-' }}分</el-tag>
              <el-tag type="warning">自信: {{ item.confidenceScore || '-' }}分</el-tag>
            </div>
            <p class="question-comment">{{ item.comment }}</p>
          </el-collapse-item>
        </el-collapse>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { RadarChart } from 'echarts/charts'
import { RadarComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { CircleCheck, InfoFilled, Loading, CircleClose } from '@element-plus/icons-vue'
import { getReport } from '@/api/report'

use([CanvasRenderer, RadarChart, RadarComponent, TooltipComponent, LegendComponent])

const route = useRoute()
const router = useRouter()
const report = ref(null)
const loading = ref(true)
const error = ref(null)

const scoreColor = computed(() => {
  const score = report.value?.totalScore || 0
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
})

const radarOption = computed(() => ({
  radar: {
    indicator: [
      { name: '技术正确性', max: 100 },
      { name: '表达逻辑性', max: 100 },
      { name: '回答自信度', max: 100 }
    ]
  },
  series: [{
    type: 'radar',
    data: [{
      value: [
        report.value?.techScore || 0,
        report.value?.logicScore || 0,
        report.value?.confidenceScore || 0
      ],
      name: '能力评估',
      areaStyle: { color: 'rgba(64, 158, 255, 0.3)' },
      lineStyle: { color: '#409eff' },
      itemStyle: { color: '#409eff' }
    }]
  }]
}))

const difficultyType = (d) => {
  const map = { '初级': 'success', '中级': 'warning', '高级': 'danger' }
  return map[d] || 'info'
}

const loadReport = async () => {
  loading.value = true
  error.value = null
  try {
    const reportId = route.params.id
    console.log('Loading report with id:', reportId)
    const data = await getReport(reportId)
    console.log('Report data received:', data)
    if (data) {
      report.value = data
    } else {
      error.value = '报告数据为空，请返回重试'
    }
  } catch (e) {
    console.error('Failed to load report:', e)
    error.value = '加载报告失败: ' + (e.message || '未知错误')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadReport()
})
</script>

<style scoped>
.report-page {
  max-width: 1200px;
  margin: 0 auto;
}

.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: 16px;
  color: #909399;
}

.loading-icon {
  animation: spin 1.5s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.report-header {
  text-align: center;
}

.report-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 20px;
}

.report-title h2 {
  margin: 0;
}

.total-score {
  display: flex;
  justify-content: center;
}

.score-circle {
  text-align: center;
}

.score-label {
  margin-top: 8px;
  font-size: 16px;
  color: #606266;
}

.mt-20 {
  margin-top: 20px;
}

.radar-chart {
  height: 300px;
}

.dimension-scores {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.dimension-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dimension-name {
  width: 100px;
  flex-shrink: 0;
}

.dimension-item .el-progress {
  flex: 1;
}

.dimension-value {
  width: 60px;
  text-align: right;
  font-weight: bold;
}

.summary {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
}

.list {
  list-style: none;
  padding: 0;
}

.strength-item, .suggestion-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px solid #ebeef5;
}

.strength-item:last-child, .suggestion-item:last-child {
  border-bottom: none;
}

.question-content {
  font-weight: bold;
  margin-bottom: 12px;
}

.question-scores {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.question-comment {
  color: #606266;
  background: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
}
</style>
