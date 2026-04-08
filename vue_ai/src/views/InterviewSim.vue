<template>
  <div class="interview-container">
    <!-- 面试准备阶段 -->
    <div v-if="!isInterviewing" class="interview-setup">
      <h1>AI模拟面试</h1>
      
      <el-form :model="interviewConfig" label-width="120px" class="setup-form">
        <el-form-item label="面试类型">
          <el-select v-model="interviewConfig.type" placeholder="选择面试类型">
            <el-option label="技术面试" value="technical" />
            <el-option label="行为面试" value="behavioral" />
            <el-option label="综合面试" value="comprehensive" />
          </el-select>
        </el-form-item>

        <el-form-item label="岗位方向">
          <el-select v-model="interviewConfig.position" placeholder="选择岗位方向">
            <el-option label="前端开发" value="frontend" />
            <el-option label="后端开发" value="backend" />
            <el-option label="全栈开发" value="fullstack" />
            <el-option label="算法工程师" value="algorithm" />
            <el-option label="DevOps" value="devops" />
          </el-select>
        </el-form-item>

        <el-form-item label="面试时长">
          <el-select v-model="interviewConfig.duration" placeholder="选择面试时长">
            <el-option label="15分钟" :value="15" />
            <el-option label="30分钟" :value="30" />
            <el-option label="45分钟" :value="45" />
            <el-option label="60分钟" :value="60" />
          </el-select>
        </el-form-item>

        <el-form-item label="难度级别">
          <el-rate v-model="interviewConfig.difficulty" :max="3" show-score />
        </el-form-item>

        <el-form-item label="交互方式">
          <el-radio-group v-model="interviewConfig.interactionMode">
            <el-radio label="text">文字对话</el-radio>
            <el-radio label="voice">语音对话</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="startInterview" :loading="loading">
            开始面试
          </el-button>
          <el-button @click="showGuide">查看指南</el-button>
          <el-button @click="openVirtualInterview">AI模拟面试</el-button>
        </el-form-item>
      </el-form>

      <!-- 面试指南对话框 -->
      <el-dialog v-model="guideVisible" title="面试指南" width="60%">
        <div class="interview-guide">
          <h3>面试准备</h3>
          <ul>
            <li>确保网络连接稳定</li>
            <li>准备好相关简历和项目材料</li>
            <li>选择安静的环境</li>
            <li>如选择语音模式，请测试麦克风</li>
          </ul>
          
          <h3>面试流程</h3>
          <ol>
            <li>开场自我介绍（2-3分钟）</li>
            <li>技术/行为问题问答</li>
            <li>项目经验讨论</li>
            <li>反问环节</li>
          </ol>

          <h3>评分标准</h3>
          <ul>
            <li>专业知识掌握程度</li>
            <li>问题解决能力</li>
            <li>沟通表达能力</li>
            <li>逻辑思维能力</li>
          </ul>
        </div>
      </el-dialog>
    </div>

    <!-- 面试进行中 -->
    <div v-else class="interview-session">
      <div class="session-header">
        <div class="interview-info">
          <span>{{ getInterviewTypeLabel(interviewConfig.type) }}</span>
          <span>{{ getPositionLabel(interviewConfig.position) }}</span>
          <el-tag>第 {{ currentQuestionIndex + 1 }}/{{ totalQuestions }} 题</el-tag>
        </div>
        
        <!-- 添加进度指示器 -->
        <div class="progress-indicator">
          <el-steps :active="currentQuestionIndex + 1" finish-status="success" simple>
            <el-step v-for="n in totalQuestions" :key="n" :title="`问题 ${n}`" />
          </el-steps>
        </div>

        <div class="timer-section">
          <el-progress
            type="circle"
            :percentage="timeProgress"
            :status="getTimerStatus"
            :width="40"
          />
          <span class="time-text" :class="{ 'warning': remainingTime <= 300 }">
            {{ formatTime(remainingTime) }}
          </span>
        </div>
      </div>

      <div class="main-content">
        <div class="question-section">
          <h2>面试官提问</h2>
          <div class="question-box" :class="{ 'thinking': isThinking }">
            <p>{{ currentQuestion }}</p>
            <div v-if="isThinking" class="thinking-indicator">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>

        <div class="answer-section">
          <h2>你的回答</h2>
          <template v-if="interviewConfig.interactionMode === 'text'">
            <el-input
              v-model="userAnswer"
              type="textarea"
              :rows="6"
              placeholder="请输入你的回答..."
              :disabled="isSubmitting"
            />
            <div class="answer-actions">
              <el-button 
                type="primary" 
                @click="submitAnswer"
                :loading="isSubmitting"
                :disabled="!userAnswer.trim()"
              >
                提交回答
              </el-button>
            </div>
          </template>
          <template v-else>
            <div class="voice-interaction">
              <div class="voice-status" :class="{ 'recording': isRecording }">
                {{ isRecording ? '正在录音...' : '准备就绪' }}
              </div>
              <div class="voice-actions">
                <el-button 
                  type="primary" 
                  :icon="isRecording ? 'Stop' : 'Microphone'" 
                  @click="toggleRecording"
                >
                  {{ isRecording ? '停止录音' : '开始录音' }}
                </el-button>
              </div>
              <div v-if="recognizedText" class="recognized-text">
                {{ recognizedText }}
              </div>
            </div>
          </template>
        </div>

        <div v-if="showFeedback" class="feedback-section">
          <h2>AI反馈</h2>
          <div class="feedback-content">
            <div class="feedback-scores">
              <el-row :gutter="20">
                <el-col :span="8" v-for="(score, aspect) in currentFeedback.scores" :key="aspect">
                  <div class="score-item">
                    <div class="score-label">{{ getScoreLabel(aspect) }}</div>
                    <el-progress
                      type="dashboard"
                      :percentage="Math.round(score * 100)"
                      :color="getScoreColor(score)"
                    />
                  </div>
                </el-col>
              </el-row>
            </div>
            
            <div class="feedback-details">
              <h3>详细点评</h3>
              <div class="feedback-text">{{ currentFeedback.comment }}</div>
              
              <h3>改进建议</h3>
              <ul class="suggestions-list">
                <li v-for="(suggestion, index) in currentFeedback.suggestions" :key="index">
                  {{ suggestion }}
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 面试完成对话框 -->
    <el-dialog v-model="showResult" title="面试完成" width="70%" :close-on-click-modal="false">
      <div class="interview-result">
        <div class="result-header">
          <h2>面试总结</h2>
          <div class="overall-score">
            综合得分：<span>{{ Math.round(overallScore * 100) }}</span>
          </div>
        </div>

        <div class="result-content">
          <el-tabs>
            <el-tab-pane label="能力评估">
              <div class="skill-assessment">
                <el-row :gutter="20">
                  <el-col :span="8" v-for="(score, skill) in skillScores" :key="skill">
                    <div class="skill-item">
                      <div class="skill-name">{{ getSkillLabel(skill) }}</div>
                      <el-progress
                        :percentage="Math.round(score * 100)"
                        :color="getScoreColor(score)"
                      />
                    </div>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>

            <el-tab-pane label="问答记录">
              <div class="qa-record">
                <el-timeline>
                  <el-timeline-item
                    v-for="(qa, index) in pagedQaList"
                    :key="index"
                    :type="getTimelineItemType(index)"
                  >
                    <h4>问题 {{ (qaPage-1)*qaPageSize + index + 1 }}</h4>
                    <p class="qa-question">{{ qa.question }}</p>
                    <p class="qa-answer">{{ qa.answer }}</p>
                    <div class="qa-score">
                      得分：<el-rate v-model="qa.score" disabled show-score />
                    </div>
                  </el-timeline-item>
                </el-timeline>
                <el-pagination
                  v-if="qaList.length > qaPageSize"
                  v-model:current-page="qaPage"
                  v-model:page-size="qaPageSize"
                  :total="qaList.length"
                  :page-sizes="[5, 10, 20]"
                  layout="total, sizes, prev, pager, next, jumper"
                  @size-change="(val: number) => qaPageSize = val"
                  @current-change="(val: number) => qaPage = val"
                  style="margin-top: 10px; text-align: right;"
                />
              </div>
            </el-tab-pane>

            <el-tab-pane label="改进建议">
              <div class="improvement-suggestions">
                <el-collapse>
                  <el-collapse-item
                    v-for="(category, index) in pagedImprovementSuggestions"
                    :key="index"
                    :title="category.title"
                  >
                    <ul>
                      <li v-for="(suggestion, i) in category.items" :key="i">
                        {{ suggestion }}
                      </li>
                    </ul>
                  </el-collapse-item>
                </el-collapse>
                <el-pagination
                  v-if="improvementSuggestions.length > improvementPageSize"
                  v-model:current-page="improvementPage"
                  v-model:page-size="improvementPageSize"
                  :total="improvementSuggestions.length"
                  :page-sizes="[2, 3, 5]"
                  layout="total, sizes, prev, pager, next, jumper"
                  @size-change="(val: number) => improvementPageSize = val"
                  @current-change="(val: number) => improvementPage = val"
                  style="margin-top: 10px; text-align: right;"
                />
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>

        <div class="result-actions">
          <el-button type="primary" @click="exportReport">导出报告</el-button>
          <el-button @click="restartInterview">重新开始</el-button>
          <el-button @click="backToHome">返回首页</el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showVirtualInterview" width="900px" :close-on-click-modal="false" @close="onCloseVirtualInterview">
      <div id="react-interview-modal" style="height:700px"></div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts" >

import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { mountReactApp } from '@/ReactWrapper'

const router = useRouter()

// 类型定义
interface InterviewConfig {
  type: 'technical' | 'behavioral' | 'comprehensive'
  position: 'frontend' | 'backend' | 'fullstack' | 'algorithm' | 'devops'
  duration: number
  difficulty: number
  interactionMode: 'text' | 'voice'
}

interface FeedbackScores {
  relevance: number
  clarity: number
  depth: number
}

interface Feedback {
  scores: FeedbackScores
  comment: string
  suggestions: string[]
}

interface QARecord {
  question: string
  answer: string
  score: number
}

interface SkillScores {
  professionalKnowledge: number
  problemSolving: number
  communication: number
  logicalThinking: number
  learning: number
}

interface ImprovementCategory {
  title: string
  items: string[]
}

// 状态变量
const loading = ref(false)
const isInterviewing = ref(false)
const isThinking = ref(false)
const isSubmitting = ref(false)
const isRecording = ref(false)
const guideVisible = ref(false)
const showFeedback = ref(false)
const showResult = ref(false)
const showVirtualInterview = ref(false)

// 面试配置
const interviewConfig = ref<InterviewConfig>({
  type: '' as InterviewConfig['type'],
  position: '' as InterviewConfig['position'],
  duration: 30,
  difficulty: 2,
  interactionMode: 'text'
})

// 面试数据
const currentQuestion = ref('')
const currentQuestionIndex = ref(0)
const userAnswer = ref('')
const recognizedText = ref('')
const remainingTime = ref(0)
const currentFeedback = ref<Feedback>({
  scores: {
    relevance: 0,
    clarity: 0,
    depth: 0
  },
  comment: '',
  suggestions: []
})

// 面试结果数据
const overallScore = ref(0)
const skillScores = ref<SkillScores>({
  professionalKnowledge: 0,
  problemSolving: 0,
  communication: 0,
  logicalThinking: 0,
  learning: 0
})
const qaList = ref<QARecord[]>([])
const improvementSuggestions = ref<ImprovementCategory[]>([])

// 新增状态变量
const totalQuestions = ref(5) // 默认面试题目数量
const questionDifficulty = ref(2) // 当前问题难度等级
const averageAnswerTime = ref(0) // 平均答题时间
const qaPage = ref(1)
const qaPageSize = ref(5)
const pagedQaList = computed(() => {
  const start = (qaPage.value - 1) * qaPageSize.value
  return qaList.value.slice(start, start + qaPageSize.value)
})
const improvementPage = ref(1)
const improvementPageSize = ref(2)
const pagedImprovementSuggestions = computed(() => {
  const start = (improvementPage.value - 1) * improvementPageSize.value
  return improvementSuggestions.value.slice(start, start + improvementPageSize.value)
})

// 计算属性
const timeProgress = computed(() => {
  return Math.round((remainingTime.value / (interviewConfig.value.duration * 60)) * 100)
})

const getTimerStatus = computed(() => {
  if (remainingTime.value <= 300) return 'exception'
  if (remainingTime.value <= 600) return 'warning'
  return 'success'
})

// 语音识别相关
let recognition: SpeechRecognition | null = null
if (window.webkitSpeechRecognition) {
  recognition = new window.webkitSpeechRecognition()
  recognition.continuous = true
  recognition.interimResults = true
  recognition.lang = 'zh-CN'

  recognition.onresult = (event: SpeechRecognitionEvent) => {
    const result = event.results[event.results.length - 1]
    if (result.isFinal) {
      recognizedText.value = result[0].transcript
    }
  }

  recognition.onerror = (event: SpeechRecognitionErrorEvent) => {
    console.error('语音识别错误:', event.error)
    isRecording.value = false
    ElMessage.error('语音识别出错，请重试')
  }
}

// 方法
const showGuide = () => {
  guideVisible.value = true
}

const startInterview = async () => {
  if (!interviewConfig.value.type || !interviewConfig.value.position) {
    ElMessage.warning('请完善面试配置')
    return
  }

  loading.value = true
  try {
    const token = localStorage.getItem('token')
    if (!token) {
      ElMessage.error('请先登录')
      router.push('/login')
      return
    }

    const response = await axios.post('/api/interview/start', {
      ...interviewConfig.value
    }, {
      headers: { token }
    })

    if (response.data.code === 0) {
      const interview = response.data.data
      currentQuestion.value = interview.currentQuestion
      remainingTime.value = interviewConfig.value.duration * 60
      isInterviewing.value = true
      startTimer()
    } else {
      ElMessage.error(response.data.msg || '开始面试失败')
    }
  } catch (error) {
    console.error('开始面试失败:', error)
    ElMessage.error('开始面试失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const submitAnswer = async () => {
  if (!userAnswer.value.trim() && !recognizedText.value.trim()) {
    ElMessage.warning('请输入或说出你的回答')
    return
  }

  const answerStartTime = performance.now()
  isSubmitting.value = true
  try {
    const token = localStorage.getItem('token')
    const answer = interviewConfig.value.interactionMode === 'text' 
      ? userAnswer.value 
      : recognizedText.value

    const response = await axios.post('/api/interview/submit', {
      answer,
      questionIndex: currentQuestionIndex.value,
      difficulty: questionDifficulty.value,
      answerTime: (performance.now() - answerStartTime) / 1000
    }, {
      headers: { token }
    })

    if (response.data.code === 0) {
      const result = response.data.data
      
      // 更新反馈
      currentFeedback.value = result.feedback
      showFeedback.value = true
      
      // 动态调整难度
      if (result.feedback.scores.depth > 0.8) {
        questionDifficulty.value = Math.min(questionDifficulty.value + 1, 5)
      } else if (result.feedback.scores.depth < 0.4) {
        questionDifficulty.value = Math.max(questionDifficulty.value - 1, 1)
      }
      
      // 更新平均答题时间
      const currentAnswerTime = (performance.now() - answerStartTime) / 1000
      averageAnswerTime.value = (averageAnswerTime.value * currentQuestionIndex.value + currentAnswerTime) / (currentQuestionIndex.value + 1)
      
      // 清空答案
      userAnswer.value = ''
      recognizedText.value = ''

      // 检查是否结束面试
      if (result.isComplete || currentQuestionIndex.value >= totalQuestions.value - 1) {
        endInterview(result)
      } else {
        // 准备下一题
        setTimeout(() => {
          currentQuestionIndex.value++
          currentQuestion.value = result.nextQuestion
          showFeedback.value = false
          isThinking.value = false
          
          // 根据平均答题时间给出提示
          if (averageAnswerTime.value > 180) {
            ElMessage.info('建议：尽量控制答题时间，简明扼要地表达核心观点')
          }
        }, 3000)
      }
    } else {
      ElMessage.error(response.data.msg || '提交回答失败')
    }
  } catch (error) {
    console.error('提交回答失败:', error)
    ElMessage.error('提交回答失败，请稍后重试')
  } finally {
    isSubmitting.value = false
  }
}

const toggleRecording = () => {
  if (!recognition) {
    ElMessage.error('你的浏览器不支持语音识别')
    return
  }

  if (isRecording.value) {
    recognition.stop()
    isRecording.value = false
    if (recognizedText.value) {
      submitAnswer()
    }
  } else {
    recognizedText.value = ''
    recognition.start()
    isRecording.value = true
  }
}

let timer: any = null

const startTimer = () => {
  timer = setInterval(() => {
    if (remainingTime.value > 0) {
      remainingTime.value--
      if (remainingTime.value <= 300 && remainingTime.value % 60 === 0) {
        ElMessage.warning(`还剩${Math.floor(remainingTime.value / 60)}分钟`)
      }
    } else {
      clearInterval(timer)
      endInterview()
    }
  }, 1000)
}

const endInterview = async (result?: any) => {
  clearInterval(timer)
  
  if (!result) {
    try {
      const token = localStorage.getItem('token')
      const response = await axios.post('/api/interview/complete', null, {
        headers: { token }
      })
      if (response.data.code === 0) {
        result = response.data.data
      }
    } catch (error) {
      console.error('获取面试结果失败:', error)
    }
  }

  if (result) {
    overallScore.value = result.overallScore
    skillScores.value = result.skillScores
    qaList.value = result.qaList
    improvementSuggestions.value = result.improvementSuggestions
  }

  showResult.value = true
}

const exportReport = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await axios.get('/api/interview/export', {
      responseType: 'blob',
      headers: { token }
    })

    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', '面试报告.pdf')
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  } catch (error) {
    console.error('导出报告失败:', error)
    ElMessage.error('导出报告失败，请重试')
  }
}

const restartInterview = () => {
  showResult.value = false
  isInterviewing.value = false
  resetState()
}

const backToHome = () => {
  router.push('/')
}

const resetState = () => {
  currentQuestion.value = ''
  currentQuestionIndex.value = 0
  userAnswer.value = ''
  recognizedText.value = ''
  showFeedback.value = false
  currentFeedback.value = {
    scores: {
      relevance: 0,
      clarity: 0,
      depth: 0
    },
    comment: '',
    suggestions: []
  }
}

// 辅助方法
const formatTime = (seconds: number) => {
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = seconds % 60
  return `${String(minutes).padStart(2, '0')}:${String(remainingSeconds).padStart(2, '0')}`
}

const getInterviewTypeLabel = (type: InterviewConfig['type']): string => {
  const types: Record<InterviewConfig['type'], string> = {
    technical: '技术面试',
    behavioral: '行为面试',
    comprehensive: '综合面试'
  }
  return types[type] || type
}

const getPositionLabel = (position: InterviewConfig['position']): string => {
  const positions: Record<InterviewConfig['position'], string> = {
    frontend: '前端开发',
    backend: '后端开发',
    fullstack: '全栈开发',
    algorithm: '算法工程师',
    devops: 'DevOps'
  }
  return positions[position] || position
}

const getScoreLabel = (aspect: keyof FeedbackScores): string => {
  const labels: Record<keyof FeedbackScores, string> = {
    relevance: '相关性',
    clarity: '清晰度',
    depth: '深度'
  }
  return labels[aspect]
}

const getSkillLabel = (skill: keyof SkillScores): string => {
  const labels: Record<keyof SkillScores, string> = {
    professionalKnowledge: '专业知识',
    problemSolving: '问题解决',
    communication: '沟通能力',
    logicalThinking: '逻辑思维',
    learning: '学习能力'
  }
  return labels[skill]
}

const getScoreColor = (score: number) => {
  if (score >= 0.8) return '#67C23A'
  if (score >= 0.6) return '#E6A23C'
  return '#F56C6C'
}

const getTimelineItemType = (index: number) => {
  const types = ['primary', 'success', 'warning', 'danger']
  return types[index % types.length]
}

// 生命周期钩子
onMounted(() => {
  window.addEventListener('beforeunload', handleBeforeUnload)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
  if (recognition) {
    recognition.stop()
  }
  window.removeEventListener('beforeunload', handleBeforeUnload)
})

const handleBeforeUnload = (e: BeforeUnloadEvent) => {
  if (isInterviewing.value) {
    e.preventDefault()
    e.returnValue = ''
  }
}

function openVirtualInterview() {
  showVirtualInterview.value = true
}

function onCloseVirtualInterview() {
  const container = document.getElementById('react-interview-modal')
  if (container) container.innerHTML = ''
}

watch(showVirtualInterview, (val) => {
  if (val) {
    setTimeout(() => {
      const container = document.getElementById('react-interview-modal')
      if (container) {
        mountReactApp(container, 'interview')
      }
    }, 0)
  }
})
</script>

<style scoped>
.interview-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.interview-setup {
  max-width: 600px;
  margin: 0 auto;
}

.setup-form {
  margin-top: 30px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.interview-guide {
  h3 {
    margin-top: 20px;
    color: #409EFF;
  }

  ul, ol {
    padding-left: 20px;
    margin: 10px 0;
  }

  li {
    margin: 8px 0;
    color: #606266;
  }
}

.session-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.interview-info {
  display: flex;
  align-items: center;
  gap: 15px;

  span {
    font-size: 16px;
    color: #606266;
  }
}

.timer-section {
  display: flex;
  align-items: center;
  gap: 10px;

  .time-text {
    font-size: 18px;
    font-weight: bold;
    color: #409EFF;
  }
}

.main-content {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.question-section,
.answer-section,
.feedback-section {
  margin-bottom: 30px;

  h2 {
    margin-bottom: 15px;
    color: #303133;
  }
}

.question-box {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 4px;
  min-height: 100px;
  position: relative;

  &.thinking {
    opacity: 0.7;
  }
}

.thinking-indicator {
  position: absolute;
  bottom: 10px;
  left: 20px;
  display: flex;
  gap: 5px;

  span {
    width: 8px;
    height: 8px;
    background: #409EFF;
    border-radius: 50%;
    animation: thinking 1s infinite;

    &:nth-child(2) {
      animation-delay: 0.2s;
    }

    &:nth-child(3) {
      animation-delay: 0.4s;
    }
  }
}

@keyframes thinking {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-5px);
  }
}

.answer-actions {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}

.voice-interaction {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

.voice-status {
  margin-bottom: 15px;
  font-size: 16px;
  color: #606266;

  &.recording {
    color: #409EFF;
    animation: pulse 1s infinite;
  }
}

@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
  100% {
    opacity: 1;
  }
}

.recognized-text {
  margin-top: 15px;
  padding: 10px;
  background: #fff;
  border-radius: 4px;
  min-height: 60px;
  text-align: left;
}

.feedback-content {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

.feedback-scores {
  margin-bottom: 20px;
}

.score-item {
  text-align: center;
  padding: 10px;

  .score-label {
    margin-bottom: 10px;
    color: #606266;
  }
}

.feedback-details {
  h3 {
    margin: 15px 0;
    color: #303133;
  }

  .feedback-text {
    line-height: 1.6;
    color: #606266;
  }

  .suggestions-list {
    padding-left: 20px;
    
    li {
      margin: 8px 0;
      color: #606266;
    }
  }
}

.interview-result {
  .result-header {
    text-align: center;
    margin-bottom: 30px;

    .overall-score {
      font-size: 24px;
      color: #409EFF;
      margin-top: 10px;

      span {
        font-weight: bold;
      }
    }
  }
}

.skill-assessment {
  padding: 20px 0;
}

.skill-item {
  margin-bottom: 15px;

  .skill-name {
    margin-bottom: 8px;
    color: #606266;
  }
}

.qa-record {
  padding: 20px 0;

  .qa-question {
    color: #409EFF;
    margin: 10px 0;
  }

  .qa-answer {
    color: #606266;
    margin: 10px 0;
  }

  .qa-score {
    margin-top: 10px;
  }
}

.improvement-suggestions {
  padding: 20px 0;

  ul {
    padding-left: 20px;
    
    li {
      margin: 8px 0;
      color: #606266;
    }
  }
}

.result-actions {
  margin-top: 30px;
  text-align: center;
  
  .el-button {
    margin: 0 10px;
  }
}

.progress-indicator {
  flex: 1;
  margin: 0 20px;
  
  :deep(.el-steps) {
    background: transparent;
  }
}

.time-text {
  &.warning {
    color: #E6A23C;
    animation: blink 1s infinite;
  }
}

@keyframes blink {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}
</style> 