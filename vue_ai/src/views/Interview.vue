<template>
  <div class="interview-container">
    <router-view />
    <div v-if="route.path === '/aiindex/interview'">
      <h2>面试中心</h2>
      <div class="interview-cards">
        <el-card class="interview-card" @click="startAIInterview">
          <template #header>
            <div class="card-header">
              <h3>AI 模拟面试</h3>
            </div>
          </template>
          <div class="card-content">
            <el-icon class="card-icon"><Monitor /></el-icon>
            <p class="description">智能模拟真实面试场景，动态调整难度</p>
            <ul class="feature-list">
              <li>智能问题生成</li>
              <li>实时语音交互</li>
              <li>深度评估反馈</li>
              <li>个性化建议</li>
            </ul>
            <el-button type="primary" class="start-btn">开始面试</el-button>
          </div>
        </el-card>
        
        <el-card class="interview-card info-card">
          <template #header>
            <div class="card-header">
              <h3>面试准备指南</h3>
            </div>
          </template>
          <div class="card-content">
            <el-icon class="card-icon"><Document /></el-icon>
            <div class="prep-tips">
              <div class="prep-tip">
                <div class="tip-number">01</div>
                <div class="tip-content">
                  <h4>面试前准备</h4>
                  <p>确保网络稳定，环境安静，着装得体</p>
                </div>
              </div>
              <div class="prep-tip">
                <div class="tip-number">02</div>
                <div class="tip-content">
                  <h4>回答技巧</h4>
                  <p>使用STAR法则：情境、任务、行动、结果</p>
                </div>
              </div>
              <div class="prep-tip">
                <div class="tip-number">03</div>
                <div class="tip-content">
                  <h4>肢体语言</h4>
                  <p>保持眼神接触，坐姿端正，适当手势</p>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
      
      <div class="interview-intro">
        <p class="intro-main">欢迎使用AI模拟面试系统，点击上方卡片即可开启智能面试体验。系统将根据你的表现动态调整难度，并给出专业反馈与建议，助你高效提升面试能力！</p>
        <el-button type="primary" class="view-history-btn" @click="viewHistory">查看历史记录</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Monitor, Document } from '@element-plus/icons-vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { BASE_URL } from '@/config/api'

const router = useRouter()
const route = useRoute()
const recentInterviews = ref([])

function formatDate(val) {
  if (!val) return '-';
  // 兼容字符串和Date对象
  const d = typeof val === 'string' ? new Date(val) : val;
  if (isNaN(d.getTime())) return '-';
  const pad = n => n < 10 ? '0' + n : n;
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

// 添加路由监听
watch(() => route.path, (newPath) => {
  console.log('Current route path:', newPath)
  console.log('Route matched:', route.matched)
}, { immediate: true })

const startAIInterview = () => {
    router.push('/ai-interview-virtual')
}

const getStatusType = (status) => {
  const types = {
    '已完成': 'success',
    '进行中': 'warning',
    '未完成': 'info'
  }
  return types[status] || 'info'
}

const viewInterviewDetail = (id) => {
  router.push({ 
    name: 'InterviewHistory',
    query: { id }
  })
}

const viewHistory = () => {
  router.push('/interview-history-standalone')
}

onMounted(async () => {
  try {
    const userId = localStorage.getItem('userId')
    const token = localStorage.getItem('token')
    // 获取面试历史
    const response = await axios.get(`${BASE_URL}/api/ai-interview/history`, {
      headers: { userId, token }
    })
    if (response.data.code === 0) {
      // 只取session字段，字段名与数据库一致
      const list = (response.data.data || []).map(item => {
        const s = item.session || {}
        return {
          id: s.id,
          position: s.position,
          scenario: s.scenario,
          startTime: s.startTime,
          endTime: s.endTime,
          status: s.status
        }
      })
      recentInterviews.value = list
    }
  } catch (error) {
    console.error('获取最近面试记录失败:', error)
  }
})
</script>

<style>
/* 基础样式 - 不使用scoped以确保应用于整个页面 */
*,
*::before,
*::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
  font-weight: normal;
}

html, body {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
  overflow-x: hidden;
  font-family: 'Inter', 'Roboto', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

body {
  background-color: #050b17;
  color: #e6faff;
  line-height: 1.6;
}

#app {
  width: 100%;
  min-height: 100vh;
  margin: 0;
  padding: 0;
  overflow-x: hidden;
}

/* AI主题样式变量 */
:root {
  --ai-primary: #00ffe7;
  --ai-secondary: #5f72bd;
  --ai-bg-dark: #050b17;
  --ai-bg-gradient: linear-gradient(120deg, #181c24 0%, #232b3a 100%);
  --ai-card-bg: rgba(24, 28, 36, 0.88);
  --ai-card-blur: 22px;
  --ai-border-glow: 0 0 32px #00ffe7, 0 0 64px #5f72bd;
  --ai-btn-gradient: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  --ai-btn-shadow: 0 0 18px #00ffe7, 0 0 36px #5f72bd;
  --ai-font-glow: 0 0 16px #00ffe7;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 255, 231, 0.1);
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #00ffe7;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #5f72bd;
}

/* Element Plus 主题覆盖 */
.el-card, .el-card__body,
.el-table, .el-table th, .el-table td,
.el-button {
  background: transparent !important;
  color: #e6faff !important;
}

.el-button--primary {
  background: var(--ai-btn-gradient) !important;
  border: none !important;
  box-shadow: var(--ai-btn-shadow) !important;
}

.el-button--text {
  color: var(--ai-primary) !important;
}

.el-tag {
  border: 1px solid var(--ai-primary) !important;
}

.el-tag--success {
  background-color: rgba(0, 255, 231, 0.1) !important;
  border-color: var(--ai-primary) !important;
}

.el-tag--warning {
  background-color: rgba(230, 162, 60, 0.1) !important;
}

.el-tag--info {
  background-color: rgba(144, 147, 153, 0.1) !important;
}

.el-table, .el-table__header, .el-table__body, .el-table th, .el-table td {
  background: #181c24 !important;
  color: #e6faff !important;
  font-weight: 500;
  border-color: #232a3b !important;
}

.el-table th, .el-table__header-wrapper, .el-table__header .cell {
  background: #181c24 !important;
  color: #00ffe7 !important;
  font-weight: 700;
  border-bottom: 2px solid #232a3b !important;
  font-size: 1.08rem;
}

.el-table__header-wrapper {
  background: #181c24 !important;
}

.el-table__header .cell {
  color: #00ffe7 !important;
  font-weight: 700;
  font-size: 1.08rem;
}

.el-table__body tr:hover > td {
  background: rgba(0,255,231,0.08) !important;
}

.el-table .cell {
  color: #e6faff !important;
}

.el-table__row {
  background: #181c24 !important;
}

.el-table__empty-block {
  background: #181c24 !important;
}
</style>

<style scoped>
.interview-container {
  padding: 40px 0 0 0;
  max-width: 900px;
  width: 100%;
  margin: 0 auto;
  background-color: #050b17;
  color: #e6faff;
  box-sizing: border-box;
  min-height: 80vh;
  display: flex;
  flex-direction: column;
  align-items: center;
}

h2 {
  color: #00ffe7;
  font-size: 2.4rem;
  margin-bottom: 2.5rem;
  text-align: center;
  text-shadow: 0 0 18px #00ffe7;
}

.interview-cards {
  display: flex;
  justify-content: center;
  align-items: stretch;
  gap: 30px;
  margin: 30px 0 0 0;
  width: 100%;
}

.interview-card {
  flex: 1;
  max-width: 420px;
  cursor: pointer;
  transition: transform 0.3s ease;
  background-color: rgba(24, 28, 36, 0.85);
  border-radius: 16px;
  border: 1.5px solid rgba(0, 255, 231, 0.18);
  box-shadow: 0 0 24px #00ffe7, 0 0 48px #5f72bd33;
}

.info-card {
  cursor: default;
}

.interview-card:hover {
  transform: translateY(-8px) scale(1.03);
  box-shadow: 0 0 32px #00ffe7, 0 0 64px #5f72bd66;
}

.info-card:hover {
  transform: translateY(-4px);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 255, 231, 0.12) !important;
  border-bottom: 1px solid rgba(0, 255, 231, 0.22) !important;
  padding: 18px !important;
}

.card-header h3 {
  margin: 0;
  color: #00ffe7;
  font-size: 1.7rem;
  text-shadow: 0 0 12px #00ffe7;
}

.card-content {
  text-align: center;
  padding: 28px 18px 18px 18px;
}

.card-icon {
  font-size: 54px;
  color: #00ffe7;
  margin-bottom: 22px;
  filter: drop-shadow(0 0 12px #00ffe7cc);
}

.description {
  color: #e6faff;
  margin-bottom: 22px;
  font-size: 1.18rem;
  font-weight: 500;
}

.feature-list {
  text-align: left;
  padding-left: 24px;
  margin: 0;
  font-size: 1.08rem;
}

.feature-list li {
  margin: 12px 0;
  color: #b3e5fc;
  font-weight: 400;
}

.start-btn {
  margin-top: 20px;
  padding: 12px 32px;
  font-size: 16px;
  font-weight: 600;
}

.prep-tips {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 10px;
}

.prep-tip {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  text-align: left;
}

.tip-number {
  background: rgba(0, 255, 231, 0.15);
  color: #00ffe7;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 14px;
  flex-shrink: 0;
}

.tip-content {
  flex: 1;
}

.tip-content h4 {
  color: #00ffe7;
  margin: 0 0 4px 0;
  font-size: 16px;
}

.tip-content p {
  color: #b3e5fc;
  margin: 0;
  font-size: 14px;
  line-height: 1.4;
}

.interview-intro {
  margin-top: 48px;
  background: rgba(0,255,231,0.08);
  border-radius: 14px;
  padding: 32px 36px;
  border: 1.5px solid #00ffe7;
  max-width: 900px;
  width: 100%;
  text-align: center;
  box-shadow: 0 2px 18px #00ffe744;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
}

.intro-main {
  color: #00ffe7;
  font-size: 1.25rem;
  font-weight: 600;
  letter-spacing: 1px;
  text-shadow: 0 0 8px #00ffe7;
}

.view-history-btn {
  padding: 10px 24px;
}

@media (max-width: 768px) {
  .interview-cards {
    flex-direction: column;
    gap: 18px;
  }
  .interview-card {
    max-width: 100%;
    margin-bottom: 18px;
  }
  .interview-intro {
    padding: 18px 8px;
    font-size: 1.05rem;
  }
}
</style> 