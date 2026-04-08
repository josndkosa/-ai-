<template>
  <div class="interview-result">
    <div class="result-header">
      <h2>面试结果详情</h2>
      <div class="interview-info">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="面试类型">{{ record.type }}</el-descriptions-item>
          <el-descriptions-item label="面试场景">{{ record.scenarioType }}</el-descriptions-item>
          <el-descriptions-item label="难度级别">{{ record.difficulty }}</el-descriptions-item>
          <el-descriptions-item label="题目数量">{{ record.questionCount }}</el-descriptions-item>
          <el-descriptions-item label="总分">
            <span class="score">{{ record.overallScore }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="record.status === 'COMPLETED' ? 'success' : 'warning'">
              {{ record.status === 'COMPLETED' ? '已完成' : '进行中' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </div>

    <div class="skill-analysis" v-if="record.skillAnalysis">
      <h3>技能分析</h3>
      <el-row :gutter="20">
        <el-col :span="8" v-for="(score, skill) in skillScores" :key="skill">
          <div class="skill-item">
            <div class="skill-name">{{ skill }}</div>
            <el-progress 
              :percentage="Math.round(score * 100)" 
              :color="getScoreColor(score)"
            />
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="qa-list">
      <h3>问答详情</h3>
      <el-timeline>
        <el-timeline-item
          v-for="(qa, index) in record.qaList"
          :key="index"
          :type="getTimelineItemType(qa.score)"
        >
          <template #dot>
            <el-tag size="small" :type="getScoreType(qa.score)">
              {{ Math.round(qa.score * 100) }}
            </el-tag>
          </template>
          <div class="qa-item">
            <div class="question">
              <h4>问题 {{ index + 1 }}</h4>
              <p>{{ qa.question }}</p>
            </div>
            <div class="answer">
              <h4>你的回答</h4>
              <p>{{ qa.answer }}</p>
            </div>
            <div class="feedback" v-if="qa.feedback">
              <h4>面试官点评</h4>
              <p>{{ qa.feedback }}</p>
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>
    </div>

    <div class="action-buttons">
      <el-button @click="goBack">返回</el-button>
      <el-button type="primary" @click="exportRecord">导出记录</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const record = ref({})
const skillScores = ref({})

// 获取面试记录详情
const fetchRecord = async () => {
  try {
    const res = await request.get(`/api/interview/traditional/record/${route.query.id}`)
    if (res.code === 0) {
      record.value = res.data
      if (record.value.skillAnalysis) {
        skillScores.value = JSON.parse(record.value.skillAnalysis)
      }
    }
  } catch (error) {
    ElMessage.error('获取面试记录失败')
  }
}

// 根据分数获取时间线项目类型
const getTimelineItemType = (score) => {
  if (score >= 0.8) return 'success'
  if (score >= 0.6) return 'warning'
  return 'danger'
}

// 根据分数获取标签类型
const getScoreType = (score) => {
  if (score >= 0.8) return 'success'
  if (score >= 0.6) return 'warning'
  return 'danger'
}

// 获取进度条颜色
const getScoreColor = (score) => {
  if (score >= 0.8) return '#67C23A'
  if (score >= 0.6) return '#E6A23C'
  return '#F56C6C'
}

// 返回上一页
const goBack = () => {
  router.back()
}

// 导出记录
const exportRecord = async () => {
  try {
    const res = await request.get(`/api/interview/traditional/export/${route.query.id}`, {
      responseType: 'blob'
    })
    const blob = new Blob([res], { type: 'application/pdf' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `面试记录_${route.query.id}.pdf`
    link.click()
    window.URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error('导出记录失败')
  }
}

onMounted(() => {
  if (route.query.id) {
    fetchRecord()
  }
})
</script>

<style scoped>
.interview-result {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.result-header {
  margin-bottom: 30px;
}

.interview-info {
  margin-top: 20px;
}

.score {
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}

.skill-analysis {
  margin: 30px 0;
}

.skill-item {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.skill-name {
  margin-bottom: 10px;
  font-weight: bold;
}

.qa-list {
  margin: 30px 0;
}

.qa-item {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.question, .answer, .feedback {
  margin-bottom: 15px;
}

.question h4, .answer h4, .feedback h4 {
  color: #409EFF;
  margin-bottom: 10px;
}

.feedback {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}
</style> 