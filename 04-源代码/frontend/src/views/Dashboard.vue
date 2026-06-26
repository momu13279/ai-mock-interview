<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #409eff;">
            <el-icon size="32" color="#fff"><VideoPlay /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.interviewCount || 0 }}</div>
            <div class="stat-label">已完成面试</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #67c23a;">
            <el-icon size="32" color="#fff"><Trophy /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.avgScore || 0 }}</div>
            <div class="stat-label">平均得分</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #e6a23c;">
            <el-icon size="32" color="#fff"><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.improvement || 0 }}%</div>
            <div class="stat-label">能力提升</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>最近面试记录</span>
          </template>
          <el-table :data="recentInterviews" v-loading="loading">
            <el-table-column prop="positionName" label="岗位" />
            <el-table-column prop="difficulty" label="难度">
              <template #default="{ row }">
                <el-tag :type="difficultyType(row.difficulty)">{{ difficultyText(row.difficulty) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="totalScore" label="得分">
              <template #default="{ row }">
                <el-progress :percentage="row.totalScore" :status="scoreStatus(row.totalScore)" />
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button link type="primary" @click="viewReport(row)">查看报告</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>快速开始</span>
          </template>
          <div class="quick-start">
            <p>准备好提升面试技巧了吗？</p>
            <el-button type="primary" size="large" class="mt-16" @click="$router.push('/interview/start')">
              <el-icon><VideoPlay /></el-icon>
              开始模拟面试
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { VideoPlay, Trophy, TrendCharts } from '@element-plus/icons-vue'
import { getHistory } from '@/api/improve'

const router = useRouter()
const loading = ref(false)
const stats = ref({})
const recentInterviews = ref([])

const difficultyType = (d) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[d] || 'info'
}

const difficultyText = (d) => {
  const map = { 1: '初级', 2: '中级', 3: '高级' }
  return map[d] || '未知'
}

const scoreStatus = (score) => {
  if (score >= 80) return 'success'
  if (score >= 60) return 'warning'
  return 'exception'
}

const viewReport = (row) => {
  const reportId = row.reportId || row.interviewId
  if (!reportId) {
    ElMessage.warning('暂无报告数据')
    return
  }
  router.push(`/report/${reportId}`)
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getHistory({ page: 1, size: 5 })
    recentInterviews.value = res.list || []
    stats.value = {
      interviewCount: res.total || 0,
      avgScore: recentInterviews.value.length > 0
        ? Math.round(recentInterviews.value.reduce((sum, i) => sum + (i.totalScore || 0), 0) / recentInterviews.value.length)
        : 0,
      improvement: 0
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.mt-20 {
  margin-top: 20px;
}

.mt-16 {
  margin-top: 16px;
}

.quick-start {
  text-align: center;
  padding: 20px 0;
}

.quick-start p {
  color: #606266;
  margin-bottom: 16px;
}
</style>
