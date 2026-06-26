<template>
  <div class="questions-page">
    <h2>题库管理</h2>
    
    <el-card>
      <template #header>
        <div class="card-header">
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            新增题目
          </el-button>
        </div>
      </template>
      
      <el-table :data="questionList" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="difficulty" label="难度" width="100">
          <template #default="{ row }">
            <el-tag :type="difficultyType(row.difficulty)">{{ difficultyText(row.difficulty) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="题型" width="120">
          <template #default="{ row }">
            {{ typeText(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="标签" width="150">
          <template #default="{ row }">
            <el-tag v-for="tag in row.tags?.split(',')" :key="tag" size="small" class="tag-item">
              {{ tag }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="editQuestion(row)">编辑</el-button>
            <el-button link type="danger" @click="deleteQuestion(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        class="pagination"
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @change="loadQuestions"
      />
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑题目' : '新增题目'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="所属岗位" prop="positionId">
          <el-select v-model="form.positionId" placeholder="选择岗位">
            <el-option 
              v-for="pos in positions" 
              :key="pos.id" 
              :label="pos.name" 
              :value="pos.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="参考答案" prop="answerReference">
          <el-input v-model="form.answerReference" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="难度" prop="difficulty">
          <el-radio-group v-model="form.difficulty">
            <el-radio-button :label="1">初级</el-radio-button>
            <el-radio-button :label="2">中级</el-radio-button>
            <el-radio-button :label="3">高级</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题型" prop="type">
          <el-select v-model="form.type" placeholder="选择题型">
            <el-option label="技术问答" :value="1" />
            <el-option label="算法设计" :value="2" />
            <el-option label="项目经验" :value="3" />
            <el-option label="场景分析" :value="4" />
            <el-option label="行为面试" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-input v-model="form.tags" placeholder="逗号分隔，如：Java基础,Spring" />
        </el-form-item>
        <el-form-item label="评分标准" prop="scoreStandard">
          <el-input v-model="form.scoreStandard" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getPositionList } from '@/api/position'

const loading = ref(false)
const questionList = ref([])
const positions = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref()

const form = ref({
  positionId: '',
  content: '',
  answerReference: '',
  difficulty: 1,
  type: 1,
  tags: '',
  scoreStandard: ''
})

const rules = {
  positionId: [{ required: true, message: '请选择岗位', trigger: 'change' }],
  content: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
  type: [{ required: true, message: '请选择题型', trigger: 'change' }]
}

const difficultyType = (d) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[d] || 'info'
}

const difficultyText = (d) => {
  const map = { 1: '初级', 2: '中级', 3: '高级' }
  return map[d] || '未知'
}

const typeText = (t) => {
  const map = { 1: '技术问答', 2: '算法设计', 3: '项目经验', 4: '场景分析', 5: '行为面试' }
  return map[t] || '未知'
}

const loadQuestions = async () => {
  loading.value = true
  try {
    // Mock data for demo
    questionList.value = [
      {
        id: 1,
        content: '请介绍一下Java中的HashMap原理？',
        difficulty: 2,
        type: 1,
        tags: 'Java基础,集合框架'
      },
      {
        id: 2,
        content: '什么是线程安全？如何保证线程安全？',
        difficulty: 2,
        type: 1,
        tags: '并发编程,线程安全'
      }
    ]
    total.value = 2
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  isEdit.value = false
  form.value = {
    positionId: '',
    content: '',
    answerReference: '',
    difficulty: 1,
    type: 1,
    tags: '',
    scoreStandard: ''
  }
  dialogVisible.value = true
}

const editQuestion = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const deleteQuestion = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这道题吗？', '提示', {
      type: 'warning'
    })
    ElMessage.success('删除成功')
    loadQuestions()
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
    dialogVisible.value = false
    loadQuestions()
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  loadQuestions()
  try {
    positions.value = await getPositionList()
  } catch (error) {
    console.error(error)
  }
})
</script>

<style scoped>
.questions-page {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: flex-end;
}

.tag-item {
  margin-right: 4px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
