<template>
  <div class="history-page">
    <h2>面试历史</h2>
    
    <el-card>
      <el-table :data="historyList" v-loading="loading">
        <el-table-column prop="positionName" label="岗位" />
        <el-table-column prop="difficulty" label="难度">
          <template #default="{ row }">
            <el-tag :type="difficultyType(row.difficulty)">{{ difficultyText(row.difficulty) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="mode" label="模式">
          <template #default="{ row }">
            <el-tag type="info">{{ row.mode === 1 ? '文字' : '语音' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="得分">
          <template #default="{ row }">
            <el-progress :percentage="row.totalScore || 0" :status="scoreStatus(row.totalScore)" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '已完成' ? 'success' : 'warning'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewReport(row)">查看报告</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        class="pagination"
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @change="loadHistory"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getHistory } from '@/api/improve'

const router = useRouter()
const loading = ref(false)
const historyList = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const difficultyType = (d) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[d] || 'info'
}

const difficultyText = (d) => {
  const map = { 1: '初级', 2: '中级', 3: '高级' }
  return map[d] || '未知'
}

const scoreStatus = (score) => {
  if (!score) return ''
  if (score >= 80) return 'success'
  if (score >= 60) return 'warning'
  return 'exception'
}

const viewReport = (row) => {
  if (row.reportId) {
    router.push(`/report/${row.reportId}`)
  }
}

const loadHistory = async () => {
  loading.value = true
  try {
    const res = await getHistory({ page: page.value, size: size.value })
    historyList.value = res.list || []
    total.value = res.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

onMounted(loadHistory)
</script>

<style scoped>
.history-page {
  max-width: 1200px;
  margin: 0 auto;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
