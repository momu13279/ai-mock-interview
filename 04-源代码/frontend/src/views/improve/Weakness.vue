<template>
  <div class="weakness-page">
    <h2>薄弱点诊断</h2>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>薄弱知识点</span>
          </template>
          <div v-if="weaknessData.weakPoints?.length === 0" class="empty-state">
            <el-empty description="暂无薄弱点，继续保持！" />
          </div>
          <div v-else class="weak-points">
            <div 
              v-for="point in weaknessData.weakPoints" 
              :key="point.tag"
              class="weak-point-item"
              @click="selectWeakPoint(point)"
            >
              <div class="point-header">
                <span class="point-name">{{ point.tag }}</span>
                <el-tag :type="point.scoreRate < 40 ? 'danger' : 'warning'">
                  得分率 {{ point.scoreRate }}%
                </el-tag>
              </div>
              <el-progress 
                :percentage="point.scoreRate" 
                :color="point.scoreRate < 40 ? '#f56c6c' : '#e6a23c'"
              />
              <p class="point-desc">{{ point.description }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>优势知识点</span>
          </template>
          <div class="strong-points">
            <div 
              v-for="point in weaknessData.strongPoints" 
              :key="point.tag"
              class="strong-point-item"
            >
              <div class="point-header">
                <span class="point-name">{{ point.tag }}</span>
                <el-tag type="success">得分率 {{ point.scoreRate }}%</el-tag>
              </div>
              <el-progress :percentage="point.scoreRate" color="#67c23a" />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="mt-20" v-if="selectedPoint">
      <template #header>
        <span>{{ selectedPoint.tag }} - 推荐学习资源</span>
      </template>
      <el-timeline>
        <el-timeline-item 
          v-for="resource in resources" 
          :key="resource.id"
          :type="resource.type === 4 ? 'primary' : 'success'"
        >
          <h4>{{ resource.title }}</h4>
          <p>{{ resource.description }}</p>
          <div class="resource-meta">
            <el-tag size="small">{{ resource.typeName }}</el-tag>
            <el-tag size="small" type="info">{{ resource.duration }}</el-tag>
            <el-link type="primary" :href="resource.url" target="_blank">查看资源</el-link>
          </div>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getWeakness, getResources } from '@/api/improve'

const weaknessData = ref({ weakPoints: [], strongPoints: [] })
const selectedPoint = ref(null)
const resources = ref([])

const selectWeakPoint = async (point) => {
  selectedPoint.value = point
  try {
    resources.value = await getResources({ tag: point.tag })
  } catch (error) {
    console.error(error)
  }
}

onMounted(async () => {
  try {
    weaknessData.value = await getWeakness()
  } catch (error) {
    console.error(error)
  }
})
</script>

<style scoped>
.weakness-page {
  max-width: 1200px;
  margin: 0 auto;
}

.mt-20 {
  margin-top: 20px;
}

.empty-state {
  padding: 40px 0;
}

.weak-point-item, .strong-point-item {
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background 0.3s;
}

.weak-point-item:hover {
  background: #f5f7fa;
}

.weak-point-item:last-child, .strong-point-item:last-child {
  border-bottom: none;
}

.point-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.point-name {
  font-weight: bold;
  font-size: 15px;
}

.point-desc {
  color: #909399;
  font-size: 13px;
  margin-top: 8px;
}

.resource-meta {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-top: 8px;
}
</style>
