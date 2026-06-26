<template>
  <div class="interview-start">
    <h2>选择面试岗位</h2>
    <p class="subtitle">选择你想练习的岗位，开始模拟面试</p>
    
    <el-row :gutter="20" class="position-list">
      <el-col :span="8" v-for="pos in positions" :key="pos.id">
        <el-card 
          class="position-card" 
          :class="{ active: selectedPosition?.id === pos.id }"
          @click="selectPosition(pos)"
        >
          <div class="position-icon">
            <el-icon size="48" color="#409eff"><Monitor /></el-icon>
          </div>
          <h3>{{ pos.name }}</h3>
          <p class="position-desc">{{ pos.description }}</p>
          <div class="position-meta">
            <el-tag size="small" type="info">{{ pos.skillRequirements }}</el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card v-if="selectedPosition" class="config-card">
      <template #header>
        <span>面试配置</span>
      </template>
      
      <el-form :model="config" label-width="100px">
        <!-- 题库选择 -->
        <el-form-item label="选择题库" required>
          <el-select 
            v-model="config.bankId" 
            placeholder="请选择题库" 
            style="width: 100%"
            @change="onBankChange"
          >
            <el-option
              v-for="bank in bankList"
              :key="bank.id"
              :label="bank.name + (bank.isDefault ? ' (默认)' : '')"
              :value="bank.id"
            />
          </el-select>
          <div class="bank-actions">
            <el-button link type="primary" @click="showUploadDialog = true">
              <el-icon><Upload /></el-icon>
              上传自定义题库
            </el-button>
          </div>
        </el-form-item>
        
        <el-form-item label="难度选择">
          <el-radio-group v-model="config.difficulty">
            <el-radio-button :label="1">初级</el-radio-button>
            <el-radio-button :label="2">中级</el-radio-button>
            <el-radio-button :label="3">高级</el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="面试模式">
          <el-radio-group v-model="config.mode">
            <el-radio-button :label="1">
              <el-icon><ChatLineRound /></el-icon> 文字模式
            </el-radio-button>
            <el-radio-button :label="2">
              <el-icon><Microphone /></el-icon> 语音模式
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <div class="start-btn-wrapper">
        <el-button type="primary" size="large" @click="startInterview" :loading="loading" :disabled="!config.bankId">
          <el-icon><VideoPlay /></el-icon>
          开始面试
        </el-button>
      </div>
    </el-card>

    <!-- 上传题库对话框 -->
    <el-dialog
      v-model="showUploadDialog"
      title="上传自定义题库"
      width="600px"
    >
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="题库名称" required>
          <el-input v-model="uploadForm.name" placeholder="请输入题库名称" />
        </el-form-item>
        <el-form-item label="题库描述">
          <el-input v-model="uploadForm.description" type="textarea" :rows="2" placeholder="请输入题库描述" />
        </el-form-item>
        <el-form-item label="题目列表" required>
          <div class="question-list">
            <div v-for="(q, index) in uploadForm.questions" :key="index" class="question-item">
              <el-input
                v-model="q.content"
                type="textarea"
                :rows="2"
                :placeholder="`题目 ${index + 1}`"
              />
              <el-select v-model="q.difficulty" placeholder="难度" style="width: 100px; margin-top: 8px;">
                <el-option label="初级" :value="1" />
                <el-option label="中级" :value="2" />
                <el-option label="高级" :value="3" />
              </el-select>
              <el-button link type="danger" @click="removeQuestion(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
            <el-button type="primary" plain @click="addQuestion">
              <el-icon><Plus /></el-icon>
              添加题目
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUploadDialog = false">取消</el-button>
        <el-button type="primary" @click="submitUpload" :loading="uploadLoading">创建题库</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Monitor, ChatLineRound, Microphone, VideoPlay, Upload, Plus, Delete } from '@element-plus/icons-vue'
import { getPositionList } from '@/api/position'
import { createInterview } from '@/api/interview'
import { getQuestionBanks, createQuestionBank } from '@/api/questionBank'

const router = useRouter()
const positions = ref([])
const selectedPosition = ref(null)
const loading = ref(false)
const bankList = ref([])
const showUploadDialog = ref(false)
const uploadLoading = ref(false)

const config = reactive({
  difficulty: 2,
  mode: 1,
  bankId: null
})

const uploadForm = reactive({
  name: '',
  description: '',
  questions: [
    { content: '', difficulty: 2 }
  ]
})

const selectPosition = (pos) => {
  selectedPosition.value = pos
  loadBanks(pos.id)
}

const loadBanks = async (positionId) => {
  try {
    const res = await getQuestionBanks(positionId)
    bankList.value = res || []
    // 如果没有选择题库，重置
    if (!config.bankId || !bankList.value.find(b => b.id === config.bankId)) {
      config.bankId = null
    }
  } catch (error) {
    console.error(error)
  }
}

const onBankChange = (val) => {
  const bank = bankList.value.find(b => b.id === val)
  if (bank && !bank.isDefault) {
    // 自定义题库不限制难度
    config.difficulty = 2
  }
}

const addQuestion = () => {
  uploadForm.questions.push({ content: '', difficulty: 2 })
}

const removeQuestion = (index) => {
  if (uploadForm.questions.length <= 1) {
    ElMessage.warning('至少需要一道题目')
    return
  }
  uploadForm.questions.splice(index, 1)
}

const submitUpload = async () => {
  if (!uploadForm.name.trim()) {
    ElMessage.warning('请输入题库名称')
    return
  }
  const validQuestions = uploadForm.questions.filter(q => q.content.trim())
  if (validQuestions.length === 0) {
    ElMessage.warning('请至少添加一道有效题目')
    return
  }

  uploadLoading.value = true
  try {
    const res = await createQuestionBank({
      positionId: selectedPosition.value.id,
      name: uploadForm.name,
      description: uploadForm.description,
      questions: validQuestions
    })
    ElMessage.success('题库创建成功')
    showUploadDialog.value = false
    // 刷新题库列表并选中新创建的题库
    await loadBanks(selectedPosition.value.id)
    config.bankId = res.id
    // 重置表单
    uploadForm.name = ''
    uploadForm.description = ''
    uploadForm.questions = [{ content: '', difficulty: 2 }]
  } catch (error) {
    console.error(error)
  } finally {
    uploadLoading.value = false
  }
}

const startInterview = async () => {
  if (!selectedPosition.value) {
    ElMessage.warning('请选择面试岗位')
    return
  }
  if (!config.bankId) {
    ElMessage.warning('请选择题库')
    return
  }
  
  loading.value = true
  try {
    const res = await createInterview({
      positionId: selectedPosition.value.id,
      difficulty: config.difficulty,
      mode: config.mode,
      questionCount: 5,
      bankId: config.bankId
    })
    console.log('createInterview response:', res)
    const interviewId = res?.interviewId || res?.id
    if (interviewId) {
      ElMessage.success('面试开始')
      router.push(`/interview/chat/${interviewId}`)
    } else {
      ElMessage.error('创建面试失败，未获取到面试ID')
      console.error('Unexpected response:', res)
    }
  } catch (error) {
    console.error('startInterview error:', error)
    ElMessage.error('创建面试失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    positions.value = await getPositionList()
  } catch (error) {
    console.error(error)
  }
})
</script>

<style scoped>
.interview-start {
  max-width: 1200px;
  margin: 0 auto;
}

.subtitle {
  color: #909399;
  margin-bottom: 24px;
}

.position-list {
  margin-bottom: 24px;
}

.position-card {
  cursor: pointer;
  text-align: center;
  transition: all 0.3s;
  margin-bottom: 20px;
}

.position-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.position-card.active {
  border: 2px solid #409eff;
}

.position-icon {
  margin-bottom: 16px;
}

.position-desc {
  color: #606266;
  font-size: 14px;
  margin: 8px 0;
  min-height: 40px;
}

.position-meta {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}

.config-card {
  margin-top: 24px;
}

.bank-actions {
  margin-top: 8px;
}

.start-btn-wrapper {
  text-align: center;
  margin-top: 24px;
}

.question-list {
  max-height: 400px;
  overflow-y: auto;
}

.question-item {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
</style>
