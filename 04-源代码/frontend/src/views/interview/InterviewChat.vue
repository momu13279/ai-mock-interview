<template>
  <div class="interview-chat">
    <div class="chat-header">
      <div class="interview-info">
        <h3>{{ interviewInfo.positionName }}</h3>
        <el-tag :type="difficultyType(interviewInfo.difficulty)">{{ difficultyText(interviewInfo.difficulty) }}</el-tag>
        <el-tag type="info">{{ interviewInfo.mode === 1 ? '文字模式' : '语音模式' }}</el-tag>
      </div>
      <div class="interview-progress">
        <span>题目 {{ currentQuestion }}/{{ totalQuestions }}</span>
        <el-button type="danger" size="small" @click="finishInterview">结束面试</el-button>
      </div>
    </div>
    
    <div class="chat-messages" ref="messagesRef">
      <div 
        v-for="msg in messages" 
        :key="msg.messageId || msg.id"
        class="message"
        :class="msg.role === 1 ? 'user-message' : 'ai-message'"
      >
        <div class="message-avatar">
          <el-avatar :size="36" :icon="msg.role === 1 ? UserFilled : Service" />
        </div>
        <div class="message-content">
          <div class="message-bubble">
            <div v-if="msg.messageType === 1" class="question-label">面试题 #{{ getQuestionNum(msg) }}</div>
            <div v-if="msg.messageType === 3" class="follow-up-label">追问</div>
            <div v-if="msg.messageType === 4" class="finish-label">面试结束</div>
            <p>{{ msg.content }}</p>
          </div>
          <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
        </div>
      </div>
      
      <div v-if="aiTyping" class="message ai-message">
        <div class="message-avatar">
          <el-avatar :size="36" :icon="Service" />
        </div>
        <div class="message-content">
          <div class="message-bubble typing">
            <el-icon class="is-loading"><Loading /></el-icon>
            AI思考中...
          </div>
        </div>
      </div>
    </div>
    
    <div class="chat-input" v-if="!interviewFinished">
      <!-- 文字模式 -->
      <template v-if="interviewInfo.mode === 1">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="3"
          placeholder="请输入你的回答..."
          resize="none"
          @keyup.enter.ctrl="sendMessage"
        />
        <el-button type="primary" @click="sendMessage" :loading="sending" :disabled="!inputMessage.trim()">
          <el-icon><Promotion /></el-icon>
          发送
        </el-button>
      </template>
      
      <!-- 语音模式 -->
      <template v-else>
        <div class="voice-input">
          <div class="voice-status">
            <div v-if="isRecording" class="recording-indicator">
              <span class="pulse-dot"></span>
              <span class="pulse-dot"></span>
              <span class="pulse-dot"></span>
            </div>
            <el-button 
              v-if="!isRecording"
              type="primary" 
              size="large" 
              circle
              @click="startSpeechRecognition"
            >
              <el-icon size="28"><Microphone /></el-icon>
            </el-button>
            <el-button 
              v-else
              type="danger" 
              size="large" 
              circle
              @click="stopSpeechRecognition"
            >
              <el-icon size="28"><VideoPause /></el-icon>
            </el-button>
          </div>
          <div class="voice-text">
            <p v-if="!isRecording && !recognizedText" class="recording-tip">点击麦克风按钮开始语音回答</p>
            <p v-else-if="isRecording" class="recording-tip recording-active">正在聆听中，请说话...</p>
            <div v-else class="recognized-result">
              <p class="recognized-label">识别结果：</p>
              <p class="recognized-text">{{ recognizedText }}</p>
              <div class="recognized-actions">
                <el-button type="primary" size="small" @click="sendVoiceAnswer" :loading="sending">
                  <el-icon><Promotion /></el-icon>
                  发送回答
                </el-button>
                <el-button size="small" @click="resetVoice">
                  <el-icon><RefreshRight /></el-icon>
                  重新录制
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </template>
    </div>

    <div class="chat-finished" v-else>
      <el-result icon="success" title="面试已完成" sub-title="感谢你的参与，面试报告正在生成中">
        <template #extra>
          <el-button type="primary" @click="goToReport">查看面试报告</el-button>
          <el-button @click="goToHome">返回首页</el-button>
        </template>
      </el-result>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled, Service, Loading, Promotion, Microphone, VideoPause, RefreshRight } from '@element-plus/icons-vue'
import { getMessages, submitAnswer, finishInterview as apiFinishInterview, getInterviewStatus } from '@/api/interview'

const route = useRoute()
const router = useRouter()
const interviewId = route.params.id

const messages = ref([])
const inputMessage = ref('')
const sending = ref(false)
const aiTyping = ref(false)
const isRecording = ref(false)
const interviewFinished = ref(false)
const reportId = ref(null)
const messagesRef = ref()

// 语音模式相关
const recognizedText = ref('')
const speechRecognition = ref(null)
const speechSynthesis = window.speechSynthesis

const interviewInfo = ref({
  positionName: 'Java后端开发工程师',
  difficulty: 2,
  mode: 1
})

const currentQuestion = ref(1)
const totalQuestions = ref(5)

const difficultyType = (d) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[d] || 'info'
}

const difficultyText = (d) => {
  const map = { 1: '初级', 2: '中级', 3: '高级' }
  return map[d] || '未知'
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const getQuestionNum = (msg) => {
  return msg.questionId || '?'
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

// ==================== 语音播报（TTS）====================
const speakText = (text) => {
  if (!text || interviewInfo.value.mode !== 2) return
  // 停止之前的播报
  speechSynthesis.cancel()
  const utterance = new SpeechSynthesisUtterance(text)
  utterance.lang = 'zh-CN'
  utterance.rate = 1.0
  utterance.pitch = 1.0
  speechSynthesis.speak(utterance)
}

// ==================== 文字模式发送 ====================
const sendMessage = async () => {
  if (!inputMessage.value.trim()) return
  
  // 先找到当前题目
  const currentMsg = messages.value.slice().reverse().find(msg => msg.role === 2)
  if (!currentMsg || !currentMsg.questionId) {
    ElMessage.error('当前没有可回答的题目')
    return
  }

  const answerContent = inputMessage.value
  
  // 1. 立即添加用户回答到消息列表（先显示用户答案）
  const userMsg = {
    messageId: Date.now(),
    role: 1,
    content: answerContent,
    messageType: 2,
    questionId: currentMsg.questionId,
    roundNum: currentMsg.roundNum || 1,
    createdAt: new Date().toISOString()
  }
  messages.value.push(userMsg)
  inputMessage.value = ''
  scrollToBottom()
  
  // 2. 显示AI思考中气泡
  sending.value = true
  aiTyping.value = true
  scrollToBottom()
  
  try {
    // 3. 调用API提交答案（120秒超时，AI生成报告可能较慢）
    const res = await submitAnswer(interviewId, {
      questionId: currentMsg.questionId,
      content: answerContent,
      roundNum: currentMsg.roundNum || 1
    }, { timeout: 120000 })
    
    // 4. 将后端返回的Map转换为消息对象格式并添加
    const aiMsg = {
      messageId: res.messageId || Date.now(),
      role: res.role || 2,
      content: res.content || '',
      messageType: res.messageType || 3,
      questionId: res.questionId,
      roundNum: res.roundNum || 1,
      createdAt: res.createdAt || new Date().toISOString()
    }
    messages.value.push(aiMsg)
    
    if (res.currentQuestion) {
      currentQuestion.value = res.currentQuestion
    }
    
    if (res.finished) {
      interviewFinished.value = true
      reportId.value = res.reportId || null
    }
    
    scrollToBottom()
  } catch (error) {
    console.error('submitAnswer error:', error)
    ElMessage.error('提交答案失败: ' + (error.message || '未知错误'))
  } finally {
    sending.value = false
    aiTyping.value = false
  }
}

// ==================== 语音模式发送 ====================
const initSpeechRecognition = () => {
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
  if (!SpeechRecognition) {
    ElMessage.warning('当前浏览器不支持语音识别，请使用Chrome浏览器')
    return false
  }

  speechRecognition.value = new SpeechRecognition()
  speechRecognition.value.lang = 'zh-CN'
  speechRecognition.value.continuous = true
  speechRecognition.value.interimResults = true

  speechRecognition.value.onresult = (event) => {
    let finalTranscript = ''
    let interimTranscript = ''
    for (let i = event.resultIndex; i < event.results.length; i++) {
      const transcript = event.results[i][0].transcript
      if (event.results[i].isFinal) {
        finalTranscript += transcript
      } else {
        interimTranscript += transcript
      }
    }
    // 实时显示识别结果
    recognizedText.value = finalTranscript || interimTranscript
  }

  speechRecognition.value.onerror = (event) => {
    console.error('Speech recognition error:', event.error)
    if (event.error === 'not-allowed') {
      ElMessage.error('请允许麦克风权限')
    }
    isRecording.value = false
  }

  speechRecognition.value.onend = () => {
    // 如果还在录音状态但识别结束了，自动停止
    if (isRecording.value) {
      isRecording.value = false
    }
  }

  return true
}

const startSpeechRecognition = () => {
  if (!speechRecognition.value) {
    if (!initSpeechRecognition()) return
  }
  
  recognizedText.value = ''
  try {
    speechRecognition.value.start()
    isRecording.value = true
  } catch (error) {
    console.error('Failed to start speech recognition:', error)
    ElMessage.error('语音识别启动失败，请重试')
  }
}

const stopSpeechRecognition = () => {
  if (speechRecognition.value && isRecording.value) {
    speechRecognition.value.stop()
    isRecording.value = false
  }
}

const resetVoice = () => {
  recognizedText.value = ''
}

// ==================== 语音模式发送 ====================
const sendVoiceAnswer = async () => {
  if (!recognizedText.value.trim()) {
    ElMessage.warning('没有识别到语音内容')
    return
  }
  
  // 先找到当前题目
  const currentMsg = messages.value.slice().reverse().find(msg => msg.role === 2)
  if (!currentMsg || !currentMsg.questionId) {
    ElMessage.error('当前没有可回答的题目')
    return
  }

  const answerContent = recognizedText.value
  
  // 1. 立即添加用户回答到消息列表（先显示用户答案）
  const userMsg = {
    messageId: Date.now(),
    role: 1,
    content: answerContent,
    messageType: 2,
    questionId: currentMsg.questionId,
    roundNum: currentMsg.roundNum || 1,
    createdAt: new Date().toISOString()
  }
  messages.value.push(userMsg)
  recognizedText.value = ''
  scrollToBottom()
  
  // 2. 显示AI思考中气泡
  sending.value = true
  aiTyping.value = true
  scrollToBottom()
  
  try {
    // 3. 调用API提交答案（120秒超时，AI生成报告可能较慢）
    const res = await submitAnswer(interviewId, {
      questionId: currentMsg.questionId,
      content: answerContent,
      roundNum: currentMsg.roundNum || 1
    }, { timeout: 120000 })
    
    // 4. 将后端返回的Map转换为消息对象格式并添加
    const aiMsg = {
      messageId: res.messageId || Date.now(),
      role: res.role || 2,
      content: res.content || '',
      messageType: res.messageType || 3,
      questionId: res.questionId,
      roundNum: res.roundNum || 1,
      createdAt: res.createdAt || new Date().toISOString()
    }
    messages.value.push(aiMsg)
    
    if (res.currentQuestion) {
      currentQuestion.value = res.currentQuestion
    }
    
    if (res.finished) {
      interviewFinished.value = true
      reportId.value = res.reportId || null
    } else {
      // 语音播报AI回复
      speakText(res.content)
    }
    
    scrollToBottom()
  } catch (error) {
    console.error('submitVoiceAnswer error:', error)
    ElMessage.error('提交答案失败: ' + (error.message || '未知错误'))
  } finally {
    sending.value = false
    aiTyping.value = false
  }
}

// ==================== 通用功能 ====================
const finishInterview = async () => {
  try {
    await ElMessageBox.confirm('确定要结束本次面试吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await apiFinishInterview(interviewId)
    interviewFinished.value = true
    ElMessage.success('面试已结束')
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const goToReport = () => {
  if (reportId.value) {
    router.push(`/improve/report/${reportId.value}`)
  } else {
    // 如果没有reportId，通过interviewId查询报告
    router.push(`/improve/history`)
  }
}

const goToHome = () => {
  router.push('/dashboard')
}

onMounted(async () => {
  try {
    // 获取面试信息（包括mode和difficulty）
    const status = await getInterviewStatus(interviewId)
    if (status) {
      interviewInfo.value.mode = status.mode || 1
      interviewInfo.value.difficulty = status.difficulty || 2
      totalQuestions.value = status.questionCount || 5
      if (status.status === 2 || status.status === 5) {
        interviewFinished.value = true
      }
    }

    const res = await getMessages(interviewId)
    messages.value = res || []
    
    // 计算当前题目编号
    const questionMsgs = messages.value.filter(msg => msg.messageType === 1)
    if (questionMsgs.length > 0) {
      currentQuestion.value = questionMsgs.length
    }
    
    // 检查是否有结束消息
    const finishMsg = messages.value.find(msg => msg.messageType === 4)
    if (finishMsg) {
      interviewFinished.value = true
    }
    
    scrollToBottom()
    
    // 语音模式：播报最后一条AI消息
    if (interviewInfo.value.mode === 2 && messages.value.length > 0) {
      const lastAiMsg = messages.value.slice().reverse().find(msg => msg.role === 2)
      if (lastAiMsg) {
        speakText(lastAiMsg.content)
      }
    }
  } catch (error) {
    console.error(error)
  }
})

onUnmounted(() => {
  // 清理语音资源
  if (speechRecognition.value) {
    speechRecognition.value.abort()
  }
  speechSynthesis.cancel()
})
</script>

<style scoped>
.interview-chat {
  height: calc(100vh - 140px);
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 8px;
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.interview-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.interview-info h3 {
  margin: 0;
}

.interview-progress {
  display: flex;
  align-items: center;
  gap: 16px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.user-message {
  flex-direction: row-reverse;
}

.message-content {
  max-width: 70%;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  background: #f4f4f5;
}

.user-message .message-bubble {
  background: #409eff;
  color: #fff;
}

.ai-message .message-bubble {
  background: #f4f4f5;
  color: #303133;
}

.question-label, .follow-up-label, .finish-label {
  font-size: 12px;
  color: #409eff;
  margin-bottom: 4px;
  font-weight: bold;
}

.finish-label {
  color: #67c23a;
}

.user-message .question-label,
.user-message .follow-up-label {
  color: #fff;
  opacity: 0.9;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.user-message .message-time {
  text-align: right;
}

.typing {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #909399;
}

.chat-input {
  padding: 16px 20px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  gap: 12px;
}

.chat-input .el-textarea {
  flex: 1;
}

.chat-finished {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 语音模式样式 */
.voice-input {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 8px 0;
}

.voice-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.recording-indicator {
  display: flex;
  gap: 6px;
  align-items: center;
  height: 24px;
}

.pulse-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #f56c6c;
  animation: pulse 1.2s ease-in-out infinite;
}

.pulse-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.pulse-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes pulse {
  0%, 100% { transform: scale(0.8); opacity: 0.5; }
  50% { transform: scale(1.2); opacity: 1; }
}

.voice-text {
  flex: 1;
  text-align: center;
}

.recording-tip {
  color: #909399;
  font-size: 14px;
}

.recording-active {
  color: #f56c6c;
  font-weight: bold;
}

.recognized-result {
  text-align: center;
}

.recognized-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.recognized-text {
  font-size: 15px;
  color: #303133;
  background: #f5f7fa;
  padding: 12px 16px;
  border-radius: 8px;
  line-height: 1.6;
  min-height: 44px;
  margin-bottom: 12px;
  border: 1px solid #e4e7ed;
}

.recognized-actions {
  display: flex;
  gap: 8px;
  justify-content: center;
}
</style>
