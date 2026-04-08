<template>
  <div class="interview-process">
    <div class="interview-header">
      <h2>{{ interviewType }} - 进行中</h2>
      <div class="interview-stats">
        <span>问题 {{ currentQuestionIndex + 1 }}/{{ totalQuestions }}</span>
        <span>用时: {{ formatTime(elapsedTime) }}</span>
      </div>
    </div>

    <div class="question-section" v-if="currentQuestion">
      <h3>当前问题</h3>
      <div class="question-content">
        {{ currentQuestion.question }}
      </div>
    </div>

    <div class="answer-section">
      <h3>你的回答</h3>
      <el-input
        v-model="userAnswer"
        type="textarea"
        :rows="6"
        placeholder="请输入你的回答..."
      />
      
      <div class="button-group">
        <el-button @click="submitAnswer" type="primary" :loading="isSubmitting">
          提交回答
        </el-button>
        <el-button @click="endInterview" type="danger">
          结束面试
        </el-button>
      </div>
    </div>

    <el-dialog
      v-model="showFeedback"
      title="AI 反馈"
      width="50%"
      :close-on-click-modal="false"
    >
      <div class="feedback-content">
        <div class="score-section">
          <h4>得分: {{ currentFeedback.score }}</h4>
          <el-rate
            v-model="currentFeedback.score"
            :max="5"
            disabled
            show-score
          />
        </div>
        
        <div class="analysis-section">
          <h4>回答分析</h4>
          <p>{{ currentFeedback.analysis }}</p>
        </div>
        
        <div class="suggestions-section">
          <h4>改进建议</h4>
          <ul>
            <li v-for="(suggestion, index) in currentFeedback.suggestions" :key="index">
              {{ suggestion }}
            </li>
          </ul>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="nextQuestion" type="primary">
            继续
          </el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showEndConfirm"
      title="确认结束"
      width="30%"
    >
      <span>确定要结束本次面试吗？</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEndConfirm = false">取消</el-button>
          <el-button type="primary" @click="confirmEndInterview">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const interviewType = ref(sessionStorage.getItem('interviewType') || '技术面试')
const currentQuestionIndex = ref(0)
const totalQuestions = ref(5)
const elapsedTime = ref(0)
const userAnswer = ref('')
const isSubmitting = ref(false)
const showFeedback = ref(false)
const showEndConfirm = ref(false)

const currentQuestion = ref(null)
const currentFeedback = ref({
  score: 0,
  analysis: '',
  suggestions: []
})

let timer = null

onMounted(() => {
  startTimer()
  loadQuestion()
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})

const startTimer = () => {
  timer = setInterval(() => {
    elapsedTime.value++
  }, 1000)
}

const formatTime = (seconds) => {
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = seconds % 60
  return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`
}

const loadQuestion = async () => {
  try {
    // 这里替换为实际的API调用
    const response = await axios.get(`/api/interview/question`, {
      params: {
        type: interviewType.value,
        index: currentQuestionIndex.value
      }
    })
    currentQuestion.value = response.data
  } catch (error) {
    console.error('加载问题失败:', error)
    ElMessage.error('加载问题失败，请重试')
  }
}

const submitAnswer = async () => {
  if (!userAnswer.value.trim()) {
    ElMessage.warning('请输入你的回答')
    return
  }

  isSubmitting.value = true
  try {
    // 这里替换为实际的API调用
    const response = await axios.post('/api/interview/answer', {
      questionId: currentQuestion.value.id,
      answer: userAnswer.value
    })
    
    currentFeedback.value = response.data
    showFeedback.value = true
  } catch (error) {
    console.error('提交答案失败:', error)
    ElMessage.error('提交答案失败，请重试')
  } finally {
    isSubmitting.value = false
  }
}

const nextQuestion = () => {
  showFeedback.value = false
  userAnswer.value = ''
  
  if (currentQuestionIndex.value < totalQuestions.value - 1) {
    currentQuestionIndex.value++
    loadQuestion()
  } else {
    endInterview()
  }
}

const endInterview = () => {
  showEndConfirm.value = true
}

const confirmEndInterview = async () => {
  try {
    // 这里替换为实际的API调用
    await axios.post('/api/interview/end', {
      duration: elapsedTime.value,
      questionCount: currentQuestionIndex.value + 1
    })
    
    router.push('/interview-result')
  } catch (error) {
    console.error('结束面试失败:', error)
    ElMessage.error('结束面试失败，请重试')
  }
}
</script>

<style scoped>
.interview-process {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
}

.interview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.interview-stats {
  display: flex;
  gap: 20px;
}

.question-section,
.answer-section {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
  margin-bottom: 20px;
}

.question-content {
  font-size: 16px;
  line-height: 1.6;
  margin: 15px 0;
}

.button-group {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 20px;
}

.feedback-content {
  padding: 20px;
}

.score-section,
.analysis-section,
.suggestions-section {
  margin-bottom: 20px;
}

.suggestions-section ul {
  padding-left: 20px;
}

.suggestions-section li {
  margin: 8px 0;
}
</style> 