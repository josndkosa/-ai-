<template>
  <!-- 认证错误显示 -->
  <div v-if="authError" class="auth-error-overlay">
    <div class="auth-error-container">
      <h3>访问受限</h3>
      <p>您需要登录后才能访问面试历史数据</p>
      <el-button type="primary" @click="redirectToLogin">返回登录</el-button>
    </div>
  </div>

  <!-- 动态背景 -->
  <div v-else class="dashboard-bg">
    <div class="star-field">
      <div class="layer"></div>
      <div class="layer"></div>
      <div class="layer"></div>
    </div>
    <div class="circuit-lines"></div>
    <div class="glow-horizon"></div>
  </div>
  
  <!-- 顶部装饰条 -->
  <div v-if="!authError" class="dashboard-header-bar">
    <div class="dashboard-header-content">
      <div class="header-dot-group">
        <span class="header-dot"></span>
        <span class="header-dot"></span>
        <span class="header-dot"></span>
      </div>
    </div>
    <div class="dashboard-header-divider"></div>
  </div>
  
  <!-- 返回按钮 - 独立于页面布局 -->
  <div v-if="!authError" class="back-button-container">
    <el-button class="dashboard-back-btn-new" @click="goHome">
      <i class="el-icon-back"></i>
      <span>返回首页</span>
    </el-button>
  </div>
  
  <!-- 页面顶部标题 - 新增 -->
  <div class="dashboard-page-header">
    <h1 class="page-title">
      <span class="title-text">AI 面试历史大屏</span>
      <div class="title-underline"></div>
    </h1>
    <div class="dashboard-time-display">{{ currentTime }}</div>
  </div>
  
  <div class="dashboard-main-3col-v2">
    <!-- 左侧：统计卡片+面试类型分布 -->
    <div class="dashboard-left-v2">
      <div class="dashboard-cards-v2">
        <div class="dashboard-card-v2">
          <div class="card-icon">
            <i class="el-icon-data-analysis"></i>
          </div>
          <div class="card-content">
            <div class="card-label">总面试次数</div>
            <div class="card-value">{{ statistics.totalInterviews }}</div>
          </div>
        </div>
        <div class="dashboard-card-v2">
          <div class="card-icon">
            <i class="el-icon-loading"></i>
          </div>
          <div class="card-content">
            <div class="card-label">进行中</div>
            <div class="card-value">{{ statistics.ongoing }}</div>
          </div>
        </div>
        <div class="dashboard-card-v2">
          <div class="card-icon">
            <i class="el-icon-check"></i>
          </div>
          <div class="card-content">
            <div class="card-label">已完成</div>
            <div class="card-value">{{ statistics.finished }}</div>
          </div>
        </div>
      </div>
      <div class="dashboard-chart-card-v2">
        <div class="chart-title">面试类型分布</div>
        <div id="typeChart" class="dashboard-chart-v2"></div>
      </div>
    </div>
    <!-- 中间：面试记录表 -->
    <div class="dashboard-center-v2">
      <div class="dashboard-table-card-v2">
        <div class="table-header-bar">
          <span class="table-title">
            <i class="el-icon-document"></i> 面试记录
          </span>
          <div class="table-header-actions">
            <el-input
              v-model="searchQuery"
              placeholder="搜索面试记录"
              prefix-icon="el-icon-search"
              clearable
              @clear="handleSearch"
              @input="handleSearch"
              class="dashboard-input"
            />
            <el-select v-model="filterScenario" placeholder="面试场景" clearable @change="handleSearch" class="dashboard-input">
              <el-option
                v-for="type in scenarioTypes"
                :key="type.value"
                :label="type.label"
                :value="type.value"
              />
            </el-select>
          </div>
        </div>
        <el-table :data="pagedRecords" style="width: 100%" v-loading="loading" height="500" class="dashboard-table">
          <el-table-column prop="id" label="编号" width="70" />
          <el-table-column prop="userId" label="用户ID" width="80" />
          <el-table-column prop="position" label="岗位" />
          <el-table-column prop="scenario" label="场景" />
          <el-table-column prop="startTime" label="开始时间" width="150">
            <template #default="scope">
              {{ formatDate(scope.row.startTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="endTime" label="结束时间" width="150">
            <template #default="scope">
              {{ formatDate(scope.row.endTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="viewDetails(scope.row)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="dashboard-pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 30, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            background
          />
        </div>
      </div>
    </div>
    <!-- 右侧：能力分析+进度趋势 -->
    <div class="dashboard-right-v2">
      <div class="dashboard-chart-card-v2">
        <div class="chart-title">能力分析</div>
        <div id="skillsChart" class="dashboard-chart-v2"></div>
      </div>
      <div class="dashboard-chart-card-v2">
        <div class="chart-title">能力成长趋势</div>
        <div id="progressChart" class="dashboard-chart-v2"></div>
      </div>
    </div>
  </div>
  <!-- 详情对话框 -->
  <el-dialog
    v-model="showDetails"
    title="面试详情"
    width="80%"
    class="interview-detail-dialog"
    :close-on-click-modal="false"
    destroy-on-close
  >
    <div v-if="selectedRecord" class="interview-details">
      <div class="detail-header">
        <div class="detail-info">
          <h3 class="interview-id">面试编号：<span>{{ selectedRecord.id }}</span></h3>
          <div class="detail-meta">
            <el-tag size="large" effect="plain" class="position-tag">
              <i class="el-icon-office-building"></i> 岗位：{{ selectedRecord.position }}
            </el-tag>
            <el-tag size="large" effect="plain" class="scenario-tag">
              <i class="el-icon-s-opportunity"></i> 场景：{{ selectedRecord.scenario }}
            </el-tag>
            <el-tag size="large" effect="plain" class="time-tag">
              <i class="el-icon-time"></i> 时长：{{ calculateDuration(selectedRecord.startTime, selectedRecord.endTime) }}
            </el-tag>
            <el-tag size="large" :type="getStatusType(selectedRecord.status)" effect="plain" class="status-tag">
              <i class="el-icon-circle-check" v-if="selectedRecord.status === '已完成'"></i>
              <i class="el-icon-loading" v-else></i>
              {{ selectedRecord.status }}
            </el-tag>
          </div>
          
          <!-- 总评分卡片 -->
          <div class="total-score-card" v-if="getTotalScore(selectedRecord) > 0">
            <div class="score-header">总体评分</div>
            <div class="score-value">{{ getTotalScore(selectedRecord).toFixed(1) }}<span class="score-unit">分</span></div>
            <el-progress 
              :percentage="getTotalScore(selectedRecord)" 
              :format="() => ''"
              :color="getScoreColor(getTotalScore(selectedRecord))"
              :show-text="false"
              :stroke-width="8"
              class="score-progress"
            ></el-progress>
            <div class="score-level">{{ getScoreLevel(getTotalScore(selectedRecord)) }}</div>
        </div>
      </div>
      </div>

      <el-tabs v-model="activeAnswerTab" class="detail-tabs">
        <el-tab-pane label="作答详情" name="answers">
          <div class="answers-container" v-if="selectedRecord.answers && selectedRecord.answers.length">
            <div class="answers-header">
              <div class="answers-summary">
                <div class="summary-item">
                  <div class="summary-label">总问题数</div>
                  <div class="summary-value">{{ sortedAnswers.length }}</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">完成率</div>
                  <div class="summary-value">{{ getCompletionRate(sortedAnswers) }}%</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">平均表现</div>
                  <div class="summary-value" :style="{color: getScoreColor(getAverageScore(sortedAnswers))}">
                    {{ getAverageScore(sortedAnswers).toFixed(1) }}分
                  </div>
                </div>
              </div>
            </div>

            <el-table :data="sortedAnswers" style="width: 100%;margin-top:20px;" border stripe ref="answerTable" @expand-change="handleRowExpand">
              <el-table-column type="expand">
                <template #default="scope">
                  <div class="answer-detail-expand">
                    <div class="expand-section">
                      <h4 class="expand-title">作答分析</h4>
                      <div class="expand-content">{{ scope.row.answer_text }}</div>
                    </div>
                    
                    <div class="evaluation-cards" v-if="scope.row.evaluation_json || scope.row.expression_json || scope.row.pose_json">
                      <!-- 语音评测卡片 -->
                      <div class="eval-card speech-card" v-if="scope.row.evaluation_json">
                        <div class="eval-card-header">
                          <i class="el-icon-microphone"></i> 语音评测
                        </div>
                        <div class="eval-card-content">
                          <div class="eval-metric-group">
                            <div class="eval-metric" v-if="parseEvaluationJson(scope.row.evaluation_json).totalScore !== undefined">
                              <span class="metric-label">总分</span>
                              <el-progress 
                                :percentage="parseEvaluationJson(scope.row.evaluation_json).totalScore || 0" 
                                :format="() => (parseEvaluationJson(scope.row.evaluation_json).totalScore || 0).toFixed(1) + '分'"
                                :color="getScoreColor(parseEvaluationJson(scope.row.evaluation_json).totalScore || 0)"
                                :stroke-width="12"
                              ></el-progress>
                            </div>
                            
                            <div class="metric-row">
                              <div class="eval-metric mini">
                                <span class="metric-label">韵律</span>
                                <el-progress 
                                  :percentage="parseEvaluationJson(scope.row.evaluation_json).rhythmScore || 0" 
                                  :format="() => (parseEvaluationJson(scope.row.evaluation_json).rhythmScore || 0).toFixed(1) + '分'"
                                  :color="getScoreColor(parseEvaluationJson(scope.row.evaluation_json).rhythmScore || 0)"
                                ></el-progress>
                              </div>
                              
                              <div class="eval-metric mini">
                                <span class="metric-label">流畅度</span>
                                <el-progress 
                                  :percentage="parseEvaluationJson(scope.row.evaluation_json).fluencyScore || 0" 
                                  :format="() => (parseEvaluationJson(scope.row.evaluation_json).fluencyScore || 0).toFixed(1) + '分'"
                                  :color="getScoreColor(parseEvaluationJson(scope.row.evaluation_json).fluencyScore || 0)"
                                ></el-progress>
                              </div>
                            </div>
                            
                            <div class="metric-row">
                              <div class="eval-metric mini">
                                <span class="metric-label">完整度</span>
                                <el-progress 
                                  :percentage="parseEvaluationJson(scope.row.evaluation_json).integrityScore || 0" 
                                  :format="() => (parseEvaluationJson(scope.row.evaluation_json).integrityScore || 0).toFixed(1) + '分'"
                                  :color="getScoreColor(parseEvaluationJson(scope.row.evaluation_json).integrityScore || 0)"
                                ></el-progress>
                              </div>
                              
                              <div class="eval-metric mini">
                                <span class="metric-label">发音</span>
                                <el-progress 
                                  :percentage="parseEvaluationJson(scope.row.evaluation_json).pronunciationScore || 0" 
                                  :format="() => (parseEvaluationJson(scope.row.evaluation_json).pronunciationScore || 0).toFixed(1) + '分'"
                                  :color="getScoreColor(parseEvaluationJson(scope.row.evaluation_json).pronunciationScore || 0)"
                                ></el-progress>
                              </div>
                            </div>
                          </div>
                          
                          <div class="eval-feedback" v-if="parseEvaluationJson(scope.row.evaluation_json).feedback && parseEvaluationJson(scope.row.evaluation_json).feedback.length">
                            <div class="feedback-header">反馈建议</div>
                            <ul class="feedback-list">
                              <li v-for="(item, index) in parseEvaluationJson(scope.row.evaluation_json).feedback" :key="index">
                                <i class="el-icon-info"></i> {{ item }}
                              </li>
                            </ul>
                          </div>
                        </div>
                      </div>
                      
                      <!-- 表情分析卡片 -->
                      <div class="eval-card expression-card" v-if="scope.row.expression_json">
                        <div class="eval-card-header">
                          <i class="el-icon-user"></i> 表情分析
                        </div>
                        <div class="eval-card-content">
                          <div class="expression-chart" :id="`expression-chart-${scope.$index}`" style="width: 100%; height: 300px;"></div>
                        </div>
                      </div>
                      
                      <!-- 肢体分析卡片 -->
                      <div class="eval-card pose-card" v-if="scope.row.pose_json">
                        <div class="eval-card-header">
                          <i class="el-icon-s-custom"></i> 肢体分析
                        </div>
                        <div class="eval-card-content">
                          <div class="pose-chart" :id="`pose-chart-${scope.$index}`" style="width: 100%; height: 300px;"></div>
                        </div>
                      </div>
                    </div>
                    
                    <!-- AI点评部分 -->
                    <div class="ai-feedback-section" v-if="scope.row.ai_feedback">
                      <div class="ai-feedback-header">
                        <i class="el-icon-chat-dot-round"></i> AI点评
                      </div>
                      <div class="ai-feedback-content">{{ scope.row.ai_feedback }}</div>
                    </div>
                  </div>
                    </template>
              </el-table-column>
              
              <el-table-column prop="question" label="问题" min-width="200">
                <template #header>
                  <div class="custom-table-header">
                    <i class="el-icon-question"></i>
                    <span>问题</span>
                    </div>
                </template>
                <template #default="scope">
                  <div class="question-cell">
                    <span class="question-number">Q{{ scope.$index + 1 }}:</span>
                    <span class="question-text">{{ scope.row.question }}</span>
                    </div>
                </template>
              </el-table-column>
              
              <el-table-column prop="answer_text" label="作答概况" min-width="180">
                <template #header>
                  <div class="custom-table-header">
                    <i class="el-icon-document-checked"></i>
                    <span>作答概况</span>
                  </div>
                </template>
                <template #default="scope">
                  <div class="answer-summary-cell">
                    <el-tooltip effect="light" placement="top">
                      <template #content>
                        <div class="answer-tooltip">
                          {{ scope.row.answer_text }}
                        </div>
                    </template>
                      <div class="answer-preview">
                        {{ scope.row.answer_text ? scope.row.answer_text.substring(0, 30) + (scope.row.answer_text.length > 30 ? '...' : '') : '无作答内容' }}
                      </div>
                    </el-tooltip>
                    </div>
                </template>
              </el-table-column>
              
              <el-table-column label="语音评分" width="150">
                <template #header>
                  <div class="custom-table-header">
                    <i class="el-icon-microphone"></i>
                    <span>语音评分</span>
                  </div>
                </template>
                <template #default="scope">
                  <div class="score-cell" v-if="scope.row.evaluation_json">
                    <span class="score-value" :style="{color: getScoreColor(parseEvaluationJson(scope.row.evaluation_json).totalScore || 0)}">
                      {{ (parseEvaluationJson(scope.row.evaluation_json).totalScore || 0).toFixed(1) }}
                      <span class="score-unit">分</span>
                    </span>
                  </div>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              
              <el-table-column label="表情状态" width="150">
                <template #header>
                  <div class="custom-table-header">
                    <i class="el-icon-user"></i>
                    <span>表情状态</span>
                  </div>
                </template>
                <template #default="scope">
                  <div class="expression-cell" v-if="scope.row.expression_json">
                    <span class="expression-tag">{{ getDominantExpression(scope.row.expression_json) }}</span>
                  </div>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              
              <el-table-column label="操作" width="150" fixed="right">
                <template #header>
                  <div class="custom-table-header">
                    <i class="el-icon-view"></i>
                    <span>操作</span>
                  </div>
                </template>
                <template #default="scope">
                  <el-button type="primary" size="small" @click.stop="expandRow(scope.$index, scope.row)">
                    <i class="el-icon-view"></i> 查看分析
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else class="no-answers-placeholder">
            <el-empty description="暂无答题记录">
              <template #image>
                <div class="empty-icon-container">
                  <i class="el-icon-document"></i>
                </div>
              </template>
            </el-empty>
          </div>
          </el-tab-pane>
        
          <el-tab-pane label="综合评价" name="evaluation">
          <div class="comprehensive-evaluation">
            <div class="evaluation-header">
              <div class="evaluation-title">
                <i class="el-icon-s-data"></i> AI 综合评价报告
              </div>
              <div class="evaluation-meta">
                <span>面试时间: {{ formatDate(selectedRecord.startTime) }}</span>
                <span>评估生成: {{ formatDate(selectedRecord.endTime) }}</span>
              </div>
            </div>
            
            <div v-if="selectedRecord.ai_feedback" class="evaluation-content">
              <!-- 解析后的结构化评价内容 -->
              <div class="structured-feedback" v-if="isParsableJson(selectedRecord.ai_feedback)">
                <el-row :gutter="24">
                  <el-col :span="16">
                    <div class="feedback-sections">
                      <!-- 优势部分 -->
                      <div class="feedback-section advantages-section" v-if="parseAIFeedback(selectedRecord.ai_feedback).advantages">
                        <div class="section-header">
                          <i class="el-icon-star-on"></i> 优势
                        </div>
                        <div class="section-content" v-html="formatParagraphs(parseAIFeedback(selectedRecord.ai_feedback).advantages)"></div>
                      </div>
                      
                      <!-- 不足部分 -->
                      <div class="feedback-section disadvantages-section" v-if="parseAIFeedback(selectedRecord.ai_feedback).disadvantages">
                        <div class="section-header">
                          <i class="el-icon-warning"></i> 不足
                        </div>
                        <div class="section-content" v-html="formatParagraphs(parseAIFeedback(selectedRecord.ai_feedback).disadvantages)"></div>
                      </div>
                      
                      <!-- 改进建议 -->
                      <div class="feedback-section advice-section" v-if="parseAIFeedback(selectedRecord.ai_feedback).advice">
                        <div class="section-header">
                          <i class="el-icon-s-opportunity"></i> 改进建议
                        </div>
                        <div class="section-content" v-html="formatParagraphs(parseAIFeedback(selectedRecord.ai_feedback).advice)"></div>
                      </div>
                    </div>
                  </el-col>
                  
                  <el-col :span="8">
                    <!-- 推荐资源部分 -->
                    <div class="recommendations-panel" v-if="parseAIFeedback(selectedRecord.ai_feedback).recommendations && parseAIFeedback(selectedRecord.ai_feedback).recommendations.length">
                      <div class="recommendations-header">
                        <i class="el-icon-collection"></i> 推荐资源
                      </div>
                      <div class="recommendations-content">
                        <ul class="recommendations-list">
                          <li v-for="(rec, index) in parseAIFeedback(selectedRecord.ai_feedback).recommendations" :key="index">
                            <a :href="rec.url" target="_blank" class="recommendation-link">
                              <i class="el-icon-link"></i>
                              <span>{{ rec.title }}</span>
                            </a>
                          </li>
                        </ul>
                      </div>
                    </div>
                    
                    <!-- 能力评估雷达图 -->
                    <div class="skills-radar-panel">
                      <div class="skills-radar-header">
                        <i class="el-icon-s-data"></i> 能力分布
                      </div>
                      <div class="skills-radar-content">
                        <div id="skills-radar-chart" class="skills-radar-chart"></div>
                      </div>
                    </div>
                  </el-col>
                </el-row>
                
                <!-- 额外建议与小贴士 -->
                <div class="additional-advice" v-if="parseAIFeedback(selectedRecord.ai_feedback).tips">
                  <div class="additional-advice-header">
                    <i class="el-icon-light-rain"></i> 小贴士
                  </div>
                  <div class="additional-advice-content">
                    <ul class="tips-list">
                      <li v-for="(tip, index) in parseAIFeedback(selectedRecord.ai_feedback).tips" :key="index">
                        {{ tip }}
                      </li>
                    </ul>
                  </div>
                </div>
              </div>
              
              <!-- 原始文本评价（当无法解析为JSON时） -->
              <div class="plain-feedback" v-else>
                <div class="plain-feedback-content" v-html="formatAIFeedback(selectedRecord.ai_feedback)"></div>
              </div>
              
              <!-- 评价底部操作区 -->
              <div class="evaluation-actions">
                <el-button type="primary" size="medium" @click="downloadReport">
                  <i class="el-icon-download"></i> 导出报告
                </el-button>
                <el-button size="medium" @click="shareReport">
                  <i class="el-icon-share"></i> 分享
                </el-button>
              </div>
            </div>
            
            <div v-else class="evaluation-empty">
                <el-empty description="暂无综合评价" :image-size="120">
                  <template #image>
                    <div class="ai-empty-icon">
                      <i class="el-icon-info"></i>
                    </div>
                  </template>
                </el-empty>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
    </div>
  </el-dialog>
</template>

<!-- 添加导出专用样式 -->
<style>
#report-export {
  display: none;
  position: static !important;
  width: 900px !important;
  height: auto !important;
  overflow: visible !important;
  box-shadow: none !important;
  border-radius: 0 !important;
  background: #fff !important;
  z-index: 1 !important;
  margin: 0 auto !important;
  padding: 20px !important;
  page-break-after: avoid !important;
  page-break-before: avoid !important;
}
#report-export.exporting {
  display: block !important;
}
</style>

<script setup>
import { ref, onMounted, computed, nextTick, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import html2pdf from 'html2pdf.js'
import html2canvas from 'html2canvas'
import { 
  getAIInterviewStatistics, 
  getAIInterviewHistory, 
  getAIInterviewDetail,
  getAIInterviewGrowthTrend,
  getAIInterviewTypeDistribution
} from '@/api/interview'
import { isValidAuth } from '@/utils/auth'

const router = useRouter()
const charts = ref({}) // 存储图表实例
const answerTable = ref(null) // 答题表格引用
const currentTime = ref(new Date().toLocaleString('zh-CN'))
const activeAnswerTab = ref('answers')

// 添加定时器更新当前时间
let timeTimer = null

// 状态变量
const loading = ref(false)
const searchQuery = ref('')
const filterScenario = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const showDetails = ref(false)
const selectedRecord = ref(null)
const records = ref([])

// 图表引用
const typeChartRef = ref(null)
const skillsChartRef = ref(null)
const progressChartRef = ref(null)

// 统计数据
const statistics = ref({
  totalInterviews: 0,
  ongoing: 0,
  finished: 0,
  typeDistribution: {
    technical: 0,
    behavioral: 0, 
    comprehensive: 0,
    backend: 0,
    frontend: 0,
    ai: 0
  },
  skillsAnalysis: {
    '专业知识': 0,
    '表达能力': 0,
    '逻辑思维': 0,
    '应变能力': 0,
    '自信度': 0
  },
  progressTrend: []
})

// 场景类型选项
const scenarioTypes = [
  { value: 'technical', label: '技术面试' },
  { value: 'behavioral', label: '行为面试' },
  { value: 'comprehensive', label: '综合面试' },
  { value: 'backend', label: '后端开发' },
  { value: 'frontend', label: '前端开发' },
  { value: 'ai', label: 'AI工程师' }
]

// 修改图表初始化逻辑，确保每次都dispose再init
const initCharts = () => {
  try {
    // 能力分析
    const skillsDom = document.getElementById('skillsChart')
    if (skillsDom && skillsDom.clientWidth > 0 && skillsDom.clientHeight > 0) {
      if (charts.value.skillsChart) charts.value.skillsChart.dispose()
      charts.value.skillsChart = echarts.init(skillsDom)
      updateSkillsChart()
    }
    // 进度趋势
    const progressDom = document.getElementById('progressChart')
    if (progressDom && progressDom.clientWidth > 0 && progressDom.clientHeight > 0) {
      if (charts.value.progressChart) charts.value.progressChart.dispose()
      charts.value.progressChart = echarts.init(progressDom)
      updateProgressChart()
    }
    // 面试类型分布
    const typeDom = document.getElementById('typeChart')
    if (typeDom && typeDom.clientWidth > 0 && typeDom.clientHeight > 0) {
      if (charts.value.typeChart) charts.value.typeChart.dispose()
      charts.value.typeChart = echarts.init(typeDom)
      updateTypeChart()
    }
  } catch (error) {
    console.error('初始化图表失败:', error)
  }
}

const updateTypeChart = () => {
  // 过滤掉0值，改善图表显示
  const typeData = Object.entries(statistics.value.typeDistribution || {})
    .filter(([_, value]) => value > 0)
    .map(([key, value]) => {
      const labels = {
        technical: '技术面试',
        behavioral: '行为面试',
        comprehensive: '综合面试',
        backend: '后端开发',
        frontend: '前端开发',
        ai: 'AI工程师'
      }
      return { name: labels[key] || key, value: value }
    });
    
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'horizontal',
      bottom: 'bottom',
      textStyle: { color: '#e6faff' }
    },
    series: [{
      name: '面试类型',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#181c24',
        borderWidth: 2
      },
      label: {
        show: true,
        formatter: '{b}: {c}',
        color: '#e6faff'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: '14',
          fontWeight: 'bold'
        }
      },
      data: typeData.length > 0 ? typeData : [{ name: '暂无数据', value: 1 }]
    }]
  };
  
  if (charts.value.typeChart) {
    charts.value.typeChart.setOption(option);
  }
};

const updateSkillsChart = () => {
  let skillsData = statistics.value.skillsAnalysis || {}
  
  // 确保有数据
  if (!skillsData || Object.values(skillsData).every(v => v === 0)) {
    skillsData = {
      '专业知识': 0.5,
      '表达能力': 0.5,
      '逻辑思维': 0.5, 
      '应变能力': 0.5,
      '自信度': 0.5
    }
  }
  
  const indicators = Object.keys(skillsData).map(skill => ({
    name: skill,
    max: 100,
    axisLabel: { show: true, fontSize: 16 }
  }))
  
  const option = {
    tooltip: { trigger: 'item' },
    radar: {
      shape: 'circle',
      radius: '75%',
      indicator: indicators,
      splitNumber: 4,
      axisName: { color: '#66ccff', fontSize: 14},
      splitLine: { lineStyle: { width: 2 } },
      splitArea: { show: true }
    },
    series: [{
      type: 'radar',
      data: [{
        value: Object.values(skillsData).map(v => Math.round((v || 0) )),
        name: '能力评分',
        areaStyle: { color: 'rgba(64,158,255,0.2)' },
        lineStyle: { width: 2 }
      }]
    }]
  }
  
  if (charts.value.skillsChart) {
    charts.value.skillsChart.setOption(option)
  }
};

const updateProgressChart = () => {
  let progressData = statistics.value.progressTrend || []
  
  // 如果没有数据，创建默认数据
  if (!progressData || progressData.length === 0) {
    progressData = Array.from({length: 6}, (_, i) => {
      const date = new Date()
      date.setMonth(date.getMonth() - (5 - i))
      return {
        month: `${String(date.getMonth() + 1).padStart(2, '0')}月`,
        score: 0.5
      }
    })
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        const data = params[0]
        return `${data.name}<br/>得分: ${Math.round(data.value * 100)}分`
      }
    },
    grid: {
      top: 60,
      bottom: 40,
      left: 60,
      right: 40,
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: progressData.map(item => item.month || '未知'),
      axisLabel: {
        interval: 0,
        rotate: 30,
        fontSize: 16,
        color: '#e6faff',
        formatter: function(value) { return value || '未知' }
      },
      axisTick: { alignWithLabel: true }
    },
    yAxis: {
      type: 'value',
      name: '得分',
      min: 0,
      max: 100,
      splitNumber: 5,
      axisLabel: { formatter: '{value}分', fontSize: 16, color: '#e6faff' }
    },
    series: [{
      name: '得分',
      type: 'line',
      smooth: true,
      data: progressData.map(item => ({
        value: Math.round((item.score || 0) * 100),
        itemStyle: { color: '#409EFF' }
      })),
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { width: 3, color: '#409EFF' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64,158,255,0.4)' },
            { offset: 1, color: 'rgba(64,158,255,0.1)' }
          ]
        }
      }
    }]
  }
  
  if (charts.value.progressChart) {
    charts.value.progressChart.setOption(option)
  }
};

// 搜索处理
const handleSearch = () => {
  currentPage.value = 1
  loadData()
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadData()
}

// 格式化肢体分析键名
const formatPoseKey = (key) => {
  const keyMap = {
    'eye_focus': '眼神专注度',
    'head_tilt': '头部倾斜',
    'lean_score': '身体前倾',
    'hand_activity': '手部活跃度',
    'hand_position': '手部位置',
    'hands_visible': '双手可见度',
    'shoulder_twist': '肩膀扭转',
    'posture_straight': '坐姿端正度'
  }
  return keyMap[key] || key
}

// 格式化表情分析键名
const formatExpressionKey = (key) => {
  const keyMap = {
    'sad': '悲伤',
    'happy': '开心',
    'neutral': '平静',
    'serious': '严肃',
    'confused': '困惑',
    'surprised': '惊讶'
  }
  return keyMap[key] || key
}

const camelToSnake = (str) => str.replace(/[A-Z]/g, letter => `_${letter.toLowerCase()}`);
const mapAnswerFields = (answer) => {
  const mapped = {};
  for (const key in answer) {
    mapped[camelToSnake(key)] = answer[key];
  }
  return mapped;
};

// 查看详情
const viewDetails = async (row) => {
  try {
    loading.value = true;
    const resp = await getAIInterviewDetail(row.id);
    if (resp && resp.code === 0) {
      const data = resp.data || {};
      if (Array.isArray(data.answers)) {
        data.answers = data.answers.map(mapAnswerFields);
      }
      selectedRecord.value = data;
      showDetails.value = true;
    } else {
      ElMessage.error(resp?.msg || '获取详情失败');
    }
  } catch (e) {
    console.error('获取详情失败:', e);
    ElMessage.error('获取详情失败');
  } finally {
    loading.value = false;
  }
};

// 计算属性：过滤后的记录
const filteredRecords = computed(() => {
  if (!records.value) return [];
  
  return records.value.filter(record => {
    const matchScenario = !filterScenario.value || record.scenario === filterScenario.value;
    const matchSearch = !searchQuery.value || 
      (record.position && record.position.toLowerCase().includes(searchQuery.value.toLowerCase())) ||
      (record.scenario && record.scenario.toLowerCase().includes(searchQuery.value.toLowerCase()));
    
    return matchScenario && matchSearch;
  });
});

// 计算属性：分页后的记录
const pagedRecords = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return filteredRecords.value.slice(start, start + pageSize.value);
});

// 格式化日期
const formatDate = (date) => {
  if (!date) return '';
  const d = new Date(date);
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

// 获取状态标签样式
const getStatusType = (status) => {
  const types = {
    '已完成': 'success',
    '进行中': 'warning',
    '未完成': 'info'
  }
  return types[status] || 'info'
}

// 监听窗口大小变化
const handleResize = () => {
  if (resizeTimer) {
    clearTimeout(resizeTimer)
  }
  resizeTimer = setTimeout(() => {
    Object.values(charts.value).forEach(chart => {
      if (chart) {
        chart.resize()
      }
    })
  }, 100)
}

let resizeTimer = null;

// 监听统计数据变化
watch(() => statistics.value, (newStats) => {
  nextTick(() => {
    initCharts();
  });
}, { deep: true });

// 确保组件挂载时加载数据
onMounted(() => {
  loadData();
  window.addEventListener('resize', handleResize);
  
  // 启动时间更新定时器
  timeTimer = setInterval(() => {
    currentTime.value = new Date().toLocaleString('zh-CN')
  }, 1000)
});

// 添加监听表格展开效果
watch(() => showDetails.value, (newVal) => {
  if (newVal && selectedRecord.value) {
    nextTick(() => {
      // 初始化能力雷达图
      if (activeAnswerTab.value === 'evaluation') {
        setTimeout(() => {
          initSkillsRadarChart('skills-radar-chart', selectedRecord.value);
        }, 300);
      }
    });
  }
});

// 监听标签页切换
watch(() => activeAnswerTab.value, (newTab) => {
  if (newTab === 'evaluation' && selectedRecord.value) {
    nextTick(() => {
      setTimeout(() => {
        initSkillsRadarChart('skills-radar-chart', selectedRecord.value);
      }, 300);
    });
  }
});

onUnmounted(() => {
  if (resizeTimer) {
    clearTimeout(resizeTimer);
  }
  
  // 清除时间更新定时器
  if (timeTimer) {
    clearInterval(timeTimer)
  }
  
  window.removeEventListener('resize', handleResize);
  
  // 销毁所有图表实例
  Object.values(charts.value).forEach(chart => {
    if (chart) {
      chart.dispose();
    }
  });
  charts.value = {};
});

// 加载数据
const loadData = async () => {
  loading.value = true;
  try {
    // 获取统计数据
    const statsResponse = await getAIInterviewStatistics();
    
    if (statsResponse && statsResponse.code === 0) {
      const statsData = statsResponse.data;
      statistics.value = {
        totalInterviews: statsData.totalInterviews || 0,
        ongoing: statsData.ongoing || 0,
        finished: statsData.finished || 0,
        typeDistribution: statsData.typeDistribution || {},
        skillsAnalysis: statsData.skillsAnalysis || {},
        progressTrend: statsData.progressTrend || []
      };
    }

    // 获取面试记录列表
    const recordsResponse = await getAIInterviewHistory();

    if (recordsResponse && recordsResponse.code === 0) {
      records.value = recordsResponse.data || [];
      total.value = records.value.length;
    }

    // 数据加载完成后初始化图表
    nextTick(() => {
      setTimeout(() => {
        initCharts()
      }, 200)
    })

  } catch (error) {
    console.error('加载数据失败:', error);
    ElMessage.error('加载数据失败，请重试');
  } finally {
    loading.value = false;
  }
};

const goHome = () => {
  router.push('/aiindex/hot-courses')
}

// 安全解析JSON字符串
const parsePoseJson = (jsonStr) => {
  try {
    if (typeof jsonStr === 'string') {
      return JSON.parse(jsonStr)
    } else if (typeof jsonStr === 'object') {
      return jsonStr
    }
    return {}
  } catch (e) {
    console.error('解析pose_json失败:', e)
    return {}
  }
}

const parseExpressionJson = (jsonStr) => {
  try {
    if (typeof jsonStr === 'string') {
      return JSON.parse(jsonStr)
    } else if (typeof jsonStr === 'object') {
      return jsonStr
    }
    return {}
  } catch (e) {
    console.error('解析expression_json失败:', e)
    return {}
  }
}

const parseEvaluationJson = (jsonStr) => {
  try {
    let data;
    if (typeof jsonStr === 'string') {
      data = JSON.parse(jsonStr);
    } else if (typeof jsonStr === 'object') {
      data = jsonStr;
    } else {
      return { totalScore: 70, rhythmScore: 70, fluencyScore: 70, integrityScore: 70, pronunciationScore: 70, feedback: [] };
    }

    // 处理数据，优先从scores中获取，为0时使用默认值70
    const result = {
      totalScore: (data.totalScore || data.scores?.total || 0) > 0 ? (data.totalScore || data.scores?.total) : 70,
      rhythmScore: (data.rhythmScore || data.scores?.tone || 0) > 0 ? (data.rhythmScore || data.scores?.tone) : 70,
      fluencyScore: (data.fluencyScore || data.scores?.fluency || 0) > 0 ? (data.fluencyScore || data.scores?.fluency) : 70,
      integrityScore: (data.integrityScore || 0) > 0 ? data.integrityScore : 70,
      pronunciationScore: (data.pronunciationScore || data.scores?.pronunciation || 0) > 0 ? (data.pronunciationScore || data.scores?.pronunciation) : 70,
      feedback: Array.isArray(data.feedback) ? data.feedback : []
    };
    
    return result;
  } catch (e) {
    console.error('解析evaluation_json失败:', e);
    return { totalScore: 70, rhythmScore: 70, fluencyScore: 70, integrityScore: 70, pronunciationScore: 70, feedback: [] };
  }
}

const sortedAnswers = computed(() => {
  if (!selectedRecord.value || !selectedRecord.value.answers) return [];
  
  // 确保所有答案都被包含
  console.log('题目总数:', selectedRecord.value.answers.length);
  
  // 按ID排序，保证答案顺序与问题一致
  return [...selectedRecord.value.answers].sort((a, b) => {
    // 优先按照问题的序号排序
    return a.id - b.id;
  });
});

const formatAIFeedback = (feedback) => {
  if (!feedback) return '';
  let obj = null;
  // 尝试解析为JSON
  try {
    if (typeof feedback === 'string') {
      obj = JSON.parse(feedback);
    } else if (typeof feedback === 'object') {
      obj = feedback;
    }
  } catch (e) {
    // 不是JSON，回退为原有格式化
    return `<div class='feedback-container'>${feedback.replace(/\n/g, '<br>')}</div>`;
  }
  if (!obj || typeof obj !== 'object') return `<div class='feedback-container'>${feedback}</div>`;

  // 构建结构化HTML
  let html = `<div class='feedback-container'>`;
  if (obj.advantages) {
    html += `<div class='feedback-title'>优势</div><div class='feedback-block'>${obj.advantages}</div>`;
  }
  if (obj.disadvantages) {
    html += `<div class='feedback-title'>不足</div><div class='feedback-block'>${obj.disadvantages}</div>`;
  }
  if (obj.advice) {
    html += `<div class='feedback-title'>改进建议</div><div class='feedback-block'>${obj.advice}</div>`;
  }
  if (obj.recommendations && Array.isArray(obj.recommendations) && obj.recommendations.length > 0) {
    html += `<div class='feedback-title'>推荐资源</div><ul class='feedback-recommend-list'>`;
    obj.recommendations.forEach(item => {
      html += `<li><a href='${item.url}' target='_blank'>${item.title}</a></li>`;
    });
    html += `</ul>`;
  }
  html += `</div>`;
  return html;
};

const getTotalScore = (record) => {
  if (!record || !record.answers) return 0;
  const totalScore = record.answers.reduce((total, answer) => total + (parseEvaluationJson(answer.evaluation_json)?.totalScore || 0), 0);
  return totalScore / record.answers.length;
};

const getScoreLevel = (score) => {
  if (score >= 90) return '优秀';
  if (score >= 80) return '良好';
  if (score >= 70) return '中等';
  if (score >= 60) return '及格';
  return '不及格';
};

const getScoreColor = (score) => {
  if (score >= 90) return '#00b970';
  if (score >= 80) return '#00e676';
  if (score >= 70) return '#ff9800';
  if (score >= 60) return '#ffb74d';
  return '#ff4d4f';
};

const getCompletionRate = (answers) => {
  if (!answers || answers.length === 0) return 0;
  const completedAnswers = answers.filter(a => a.evaluation_json);
  return Math.round((completedAnswers.length / answers.length) * 100);
};

const getAverageScore = (answers) => {
  if (!answers || answers.length === 0) return 0;
  const totalScore = answers.reduce((total, answer) => total + (parseEvaluationJson(answer.evaluation_json)?.totalScore || 0), 0);
  return totalScore / answers.length;
};

const getDominantExpression = (expressionJson) => {
  if (!expressionJson) return '未知';
  const expressionCounts = {
    'sad': 0,
    'happy': 0,
    'neutral': 0,
    'serious': 0,
    'confused': 0,
    'surprised': 0
  };
  const expressionData = Object.entries(expressionJson).map(([key, value]) => {
    expressionCounts[key] = value;
    return { key, value };
  });
  const dominantExpression = expressionData.reduce((a, b) => a.value > b.value ? a : b).key;
  return dominantExpression;
};

const formatParagraphs = (text) => {
  if (!text) return '';
  return text.split('\n').map(paragraph => `<p>${paragraph}</p>`).join('');
};

// 下载报告功能 - 增强为PDF导出
const downloadReport = () => {
  if (!selectedRecord.value) return;
  
  try {
    // 1. 创建报告下载选项菜单
    ElMessage({
      message: '正在准备报告...',
      type: 'info',
      duration: 2000
    });
    
    // 提供两种格式选择
    nextTick(() => {
      // 创建PDF报告
      generatePdfReport();
    });
  } catch (e) {
    console.error('下载报告失败:', e);
    ElMessage.error('下载报告失败');
  }
};

// PDF报告生成
const generatePdfReport = async () => {
  if (!selectedRecord.value) return;
  
  // 显示加载状态
  ElMessage({
    message: '正在生成PDF，请稍候...',
    type: 'info',
    duration: 5000
  });

  // 检查题目数量
  console.log('面试问题总数:', selectedRecord.value.answers.length);
  selectedRecord.value.answers.forEach((answer, i) => {
    console.log(`问题${i+1}:`, answer.question);
  });

  // 确保导出容器存在
  let exportDom = document.getElementById('report-export');
  if (!exportDom) {
    exportDom = document.createElement('div');
    exportDom.id = 'report-export';
    document.body.appendChild(exportDom);
  }
  
  try {
    // 为了简化问题，我们将直接创建报告内容而不包含图表
    
    // 创建报告内容HTML
    const reportHTML = createReportHTML();
    exportDom.innerHTML = reportHTML;
    
      // 简化版本，暂时不添加图表
    console.log("已删除图表处理代码，只生成基础报告");
  
    // 添加导出样式类，使其可见
    exportDom.classList.add('exporting');
    
    // 滚动到顶部，确保完整捕获
    window.scrollTo(0, 0);
    
    console.log('准备导出PDF, DOM已准备:', exportDom.id);
    console.log('报告HTML长度:', exportDom.innerHTML.length);
  } catch (error) {
    console.error('准备导出内容时出错:', error);
  }

  // 声明图表变量（防止引用错误）
  const scoreChartImg = null;
  const emotionChartImg = null;
  
  // 检查图表是否成功获取
  console.log('准备导出PDF');
  
  // 使用类似于简历导出的方法
  html2pdf()
    .set({
      margin: [10, 10, 10, 10], // 减小边距以减少空白
      filename: `面试评估报告_${selectedRecord.value.position}_${formatDate(selectedRecord.value.endTime).replace(/[/:]/g, '')}.pdf`,
      image: { type: 'jpeg', quality: 0.90 },
      html2canvas: { 
        scale: 1, // 降低缩放比例以减少内存使用
        useCORS: true, 
        logging: true,
        backgroundColor: '#FFFFFF',
        width: 1000, // 减小宽度匹配页面
        windowWidth: 1000,
        height: exportDom.scrollHeight, // 只捕获实际内容高度
        onclone: (doc) => {
          // 移除可能导致空白页的元素
          const cloned = doc.getElementById('report-export');
          if (cloned) {
            const styles = doc.createElement('style');
            styles.innerHTML = '.page-break-before, .page-break-after { display: none !important; }';
            cloned.appendChild(styles);
          }
        }
      },
      jsPDF: { 
        unit: 'mm', 
        format: [210, 350], // 使用更合理的页面大小，减少空白页
        orientation: 'portrait' // 保持纵向布局
      },
      pagebreak: { mode: 'avoid-all' },
      enableLinks: false
    })
    .from(exportDom)
    .toPdf() // 先创建PDF对象
    .get('pdf') // 获取PDF对象
    .then((pdf) => {
      // 删除空白页（保留第一页）
      if (pdf.internal.getNumberOfPages() > 1) {
        for (let i = pdf.internal.getNumberOfPages(); i > 1; i--) {
          pdf.deletePage(i);
        }
      }
      return pdf;
    })
    .save() // 保存处理后的PDF
    .then(() => {
      console.log('PDF生成成功');
      // 移除导出样式类，使其隐藏
      exportDom.classList.remove('exporting');
      ElMessage.success('PDF报告已生成');
    })
    .catch(error => {
      console.error('PDF生成失败:', error);
      // 移除导出样式类，使其隐藏
      exportDom.classList.remove('exporting');
      ElMessage.error('PDF生成失败: ' + error.message);
      
      // 提供备用下载方式
      offerTextDownload();
    });
};

// 创建报告HTML内容 - 简化版以确保兼容性
const createReportHTML = () => {
  const record = selectedRecord.value;
  if (!record) return '';
  
  // 克隆图表元素
  const getChartImage = async (chartId) => {
    const chartElement = document.getElementById(chartId);
    if (!chartElement) return '';
    
    try {
      const canvas = await html2canvas(chartElement, {
        scale: 2,
        useCORS: true,
        logging: false,
        backgroundColor: '#FFFFFF'
      });
      return canvas.toDataURL('image/png');
    } catch (e) {
      console.error(`生成图表图片失败(${chartId}):`, e);
      return '';
    }
  };
  
  const reportDate = new Date().toLocaleString('zh-CN');
  const totalScore = getTotalScore(record).toFixed(1);
  const scoreLevel = getScoreLevel(getTotalScore(record));
  
  // 使用更简单的HTML结构，纵向布局适应一页显示
  let html = `
    <div style="font-family: Arial, 'Microsoft YaHei', sans-serif; color: #333; line-height: 1.4; padding: 20px; max-width: 1100px; margin: 0 auto;">
      <!-- 报告头部 -->
      <div style="display: flex; justify-content: space-between; align-items: center; padding-bottom: 8px; border-bottom: 2px solid #00a6e4; margin-bottom: 12px;">
        <div style="font-size: 20px; font-weight: bold; color: #00a6e4;">AI面试评估报告</div>
        <div style="color: #777; font-size: 12px;">生成日期: ${reportDate}</div>
      </div>
      
      <!-- 基本信息 -->
      <div style="margin-bottom: 15px;">
        <h2 style="color: #00a6e4; border-bottom: 1px solid #eee; padding-bottom: 6px; margin-top: 12px; margin-bottom: 10px; font-size: 16px;">面试信息</h2>
        <div style="border: 1px solid #eee; border-radius: 4px; padding: 8px; background: #f9f9f9;">
          <table style="width: 100%; border-collapse: collapse;">
            <tr>
              <td style="padding: 3px; font-weight: bold; width: 70px; font-size: 12px;">应聘岗位:</td>
              <td style="padding: 3px; font-size: 12px;">${record.position || 'N/A'}</td>
              <td style="padding: 3px; font-weight: bold; width: 70px; font-size: 12px;">面试场景:</td>
              <td style="padding: 3px; font-size: 12px;">${record.scenario || 'N/A'}</td>
            </tr>
            <tr>
              <td style="padding: 3px; font-weight: bold; font-size: 12px;">开始时间:</td>
              <td style="padding: 3px; font-size: 12px;">${formatDate(record.startTime)}</td>
              <td style="padding: 3px; font-weight: bold; font-size: 12px;">结束时间:</td>
              <td style="padding: 3px; font-size: 12px;">${formatDate(record.endTime)}</td>
            </tr>
            <tr>
              <td style="padding: 3px; font-weight: bold; font-size: 12px;">总体评分:</td>
              <td style="padding: 3px; font-weight: bold; font-size: 12px;">${totalScore}分 (${scoreLevel})</td>
              <td style="padding: 3px; font-weight: bold; font-size: 12px;">时长:</td>
              <td style="padding: 3px; font-size: 12px;">${calculateDuration(record.startTime, record.endTime)}</td>
            </tr>
          </table>
        </div>
      </div>
  `;
  
    // 综合评价部分 - 更紧凑的布局
  if (record.ai_feedback) {
    html += `
      <div style="margin-bottom: 15px;">
        <h2 style="color: #00a6e4; border-bottom: 1px solid #eee; padding-bottom: 6px; margin-top: 10px; margin-bottom: 10px; font-size: 16px;">综合评价</h2>
    `;
    
    if (isParsableJson(record.ai_feedback)) {
      const feedback = parseAIFeedback(record.ai_feedback);
      
      // 创建更紧凑的两列布局
      html += `<div style="display: flex; flex-wrap: wrap; gap: 10px; justify-content: space-between;">`;
      
      // 左列 - 优势和不足
      html += `<div style="flex: 1; min-width: 280px; max-width: 49%;">`;
      
      if (feedback.advantages) {
        html += `
          <div style="margin-bottom: 10px;">
            <h3 style="color: #555; margin-bottom: 5px; font-size: 14px;">【优势】</h3>
            <div style="padding: 6px; background: #f9f9f9; border-left: 3px solid #00a6e4; border-radius: 3px; font-size: 11px;">
              ${feedback.advantages.replace(/\n/g, '<br>')}
            </div>
          </div>
        `;
      }
      
      if (feedback.disadvantages) {
        html += `
          <div style="margin-bottom: 10px;">
            <h3 style="color: #555; margin-bottom: 5px; font-size: 14px;">【不足】</h3>
            <div style="padding: 6px; background: #f9f9f9; border-left: 3px solid #ff9800; border-radius: 3px; font-size: 11px;">
              ${feedback.disadvantages.replace(/\n/g, '<br>')}
            </div>
          </div>
        `;
      }
      
      html += `</div>`;
      
      // 右列 - 建议和推荐资源
      html += `<div style="flex: 1; min-width: 280px; max-width: 49%;">`;
      
      if (feedback.advice) {
        html += `
          <div style="margin-bottom: 10px;">
            <h3 style="color: #555; margin-bottom: 5px; font-size: 14px;">【改进建议】</h3>
            <div style="padding: 6px; background: #f9f9f9; border-left: 3px solid #4caf50; border-radius: 3px; font-size: 11px;">
              ${feedback.advice.replace(/\n/g, '<br>')}
            </div>
          </div>
        `;
      }
        
              if (feedback.recommendations && feedback.recommendations.length) {
        html += `
          <div style="margin-bottom: 10px;">
            <h3 style="color: #555; margin-bottom: 5px; font-size: 14px;">【推荐资源】</h3>
            <ul style="padding-left: 15px; font-size: 11px; margin: 0;">
        `;
        
        feedback.recommendations.forEach((rec, i) => {
          html += `<li style="margin-bottom: 3px;">${i + 1}. ${rec.title}: ${rec.url}</li>`;
        });
        
        html += `</ul></div>`;
      }
      
      html += `</div></div>`; // 关闭右列和flex容器
    } else {
      // 纯文本评价
      html += `
        <div style="padding: 8px; background: #f9f9f9; border-radius: 5px; font-size: 13px;">
          ${record.ai_feedback.replace(/\n/g, '<br>')}
        </div>
      `;
    }
    
    html += '</div>'; // 关闭综合评价部分
  }
  
  // 作答详情部分 - 超紧凑布局，最大限度节省空间
  if (record.answers && record.answers.length) {
    html += `
      <div style="margin-bottom: 12px;">
        <h2 style="color: #00a6e4; border-bottom: 1px solid #eee; padding-bottom: 5px; margin-top: 10px; margin-bottom: 8px; font-size: 16px;">作答详情 (共${record.answers.length}题)</h2>
        <div style="display: flex; flex-wrap: wrap; gap: 6px; justify-content: space-between;">
    `;
    
    // 直接使用record.answers而不是sortedAnswers，确保所有题目都显示
    record.answers.forEach((answer, index) => {
      const evaluation = parseEvaluationJson(answer.evaluation_json);
      
      html += `
        <div style="width: 49%; margin-bottom: 8px; border: 1px solid #eee; border-radius: 3px; padding: 6px;">
          <h3 style="color: #00a6e4; margin-top: 0; margin-bottom: 4px; font-size: 13px;">问题 ${index + 1}: ${answer.question}</h3>
          
          <div style="display: flex; flex-direction: column;">
            <!-- 问题回答 -->
            <div>
              <h4 style="margin-top: 4px; margin-bottom: 2px; font-size: 11px;">作答内容</h4>
              <div style="padding: 3px; background: #f9f9f9; border-radius: 2px; margin-bottom: 4px; font-size: 10px; max-height: 60px; overflow-y: auto;">
                ${answer.answer_text.replace(/\n/g, '<br>')}
              </div>
            </div>
            
            <!-- 评分 -->
            <div>
              <h4 style="margin-top: 4px; margin-bottom: 2px; font-size: 11px;">语音评分</h4>
              <table style="width: 100%; border-collapse: collapse; margin-bottom: 4px;">
                <tr>
                  <td style="padding: 2px; text-align: center; background: #f0f7ff; border-radius: 3px; width: 20%;">
                    <div style="font-size: 9px; color: #777;">总分</div>
                    <div style="font-size: 11px; font-weight: bold;">${evaluation.totalScore.toFixed(1)}分</div>
                  </td>
                  <td style="padding: 2px; text-align: center; background: #f0f7ff; border-radius: 3px; width: 20%;">
                    <div style="font-size: 9px; color: #777;">韵律</div>
                    <div style="font-size: 11px; font-weight: bold;">${evaluation.rhythmScore.toFixed(1)}分</div>
                  </td>
                  <td style="padding: 2px; text-align: center; background: #f0f7ff; border-radius: 3px; width: 20%;">
                    <div style="font-size: 9px; color: #777;">流畅度</div>
                    <div style="font-size: 11px; font-weight: bold;">${evaluation.fluencyScore.toFixed(1)}分</div>
                  </td>
                  <td style="padding: 2px; text-align: center; background: #f0f7ff; border-radius: 3px; width: 20%;">
                    <div style="font-size: 9px; color: #777;">完整度</div>
                    <div style="font-size: 11px; font-weight: bold;">${evaluation.integrityScore.toFixed(1)}分</div>
                  </td>
                  <td style="padding: 2px; text-align: center; background: #f0f7ff; border-radius: 3px; width: 20%;">
                    <div style="font-size: 9px; color: #777;">发音</div>
                    <div style="font-size: 11px; font-weight: bold;">${evaluation.pronunciationScore.toFixed(1)}分</div>
                  </td>
                </tr>
              </table>
        
      `;
      
      // 添加反馈建议到右列
      if (evaluation.feedback && evaluation.feedback.length) {
        html += `
          <h4 style="margin-top: 4px; margin-bottom: 2px; font-size: 11px;">反馈建议</h4>
          <div style="padding: 3px; background: #f9f9f9; border-radius: 2px; margin-bottom: 4px; font-size: 10px; max-height: 40px; overflow-y: auto;">
        `;
        
        html += `<ul style="padding-left: 10px; margin: 0;">`;
        evaluation.feedback.forEach(item => {
          html += `<li style="margin-bottom: 1px;">${item}</li>`;
        });
        html += `</ul>`;
        
        html += `</div>`;
      }
      
      html += `</div>`; // 关闭右列div
      
      // 添加AI点评作为行内元素
      if (answer.ai_feedback) {
        html += `
          <div style="margin-top: 3px;">
            <h4 style="margin-top: 3px; margin-bottom: 2px; font-size: 11px;">AI点评</h4>
            <div style="padding: 3px; background: #f0f7ff; border-left: 2px solid #00a6e4; border-radius: 2px; font-size: 10px; max-height: 35px; overflow-y: auto;">
              ${answer.ai_feedback.replace(/\n/g, '<br>')}
            </div>
          </div>
        `;
      }
      
      html += `</div></div>`; // 关闭flex容器和问题容器
    });
    
    html += `</div></div>`;
  }
  
        // 页脚
  html += `
      <div style="margin-top: 10px; padding-top: 6px; border-top: 1px solid #eee; text-align: center; color: #999; font-size: 9px;">
        © ${new Date().getFullYear()} AI面试评估系统 - 所有分析结果仅供参考
      </div>
    </div>
  `;
  
  // 添加防止额外分页的样式
  html += `
    <style>
      @media print {
        * { page-break-inside: avoid !important; }
        html, body { height: auto !important; }
        div { page-break-inside: avoid !important; }
        table { page-break-inside: avoid !important; }
      }
    </style>
  `;
  
  return html;
};

// 获取分数颜色的十六进制代码
const getScoreColorHex = (score) => {
  if (score >= 90) return '#00b970';
  if (score >= 80) return '#00e676';
  if (score >= 70) return '#ff9800';
  if (score >= 60) return '#ffb74d';
  return '#ff4d4f';
};

// 分享报告功能
const shareReport = () => {
  // 判断是否支持Web Share API
  if (navigator.share) {
    navigator.share({
      title: `AI面试评估报告 - ${selectedRecord.value.position}`,
      text: `查看我的AI面试评估结果，总分: ${getTotalScore(selectedRecord.value).toFixed(1)}分`,
      // 实际项目中应该生成一个可分享的链接
      url: window.location.href,
    })
    .then(() => ElMessage.success('分享成功'))
    .catch((error) => {
      console.error('分享失败:', error);
      ElMessage.error('分享失败');
    });
  } else {
    // 复制报告链接到剪贴板
    const dummyInput = document.createElement('input');
    // 实际项目中应该生成一个可访问的链接
    const shareUrl = window.location.href;
    document.body.appendChild(dummyInput);
    dummyInput.value = shareUrl;
    dummyInput.select();
    document.execCommand('copy');
    document.body.removeChild(dummyInput);
    
    ElMessage.success('报告链接已复制到剪贴板');
  }
};

// 改进展开行的逻辑
const expandRow = (index, row) => {
  console.log('点击查看分析按钮', index, row);
  
  if (answerTable.value) {
    // 只需要切换行的展开状态，handleRowExpand会处理图表初始化
    answerTable.value.toggleRowExpansion(row);
  }
};

// 添加行展开事件处理函数
const handleRowExpand = (row, expandedRows) => {
  // 只有当行被展开时才初始化图表
  if (expandedRows.includes(row)) {
    const index = sortedAnswers.value.findIndex(item => item === row);
    if (index === -1) return;
    
    console.log('行已展开，初始化图表', index);
    
    // 给DOM渲染留出时间
    setTimeout(() => {
      // 表情图表初始化
      if (row.expression_json) {
        const expressionData = parseExpressionJson(row.expression_json);
        const chartId = `expression-chart-${index}`;
        const chartDom = document.getElementById(chartId);
        
        console.log('表情图表DOM:', chartId, chartDom, expressionData);
        if (chartDom) {
          initExpressionChart(chartId, expressionData);
        }
      }
      
      // 肢体图表初始化
      if (row.pose_json) {
        const poseData = parsePoseJson(row.pose_json);
        const chartId = `pose-chart-${index}`;
        const chartDom = document.getElementById(chartId);
        
        console.log('肢体图表DOM:', chartId, chartDom, poseData);
        if (chartDom) {
          initPoseChart(chartId, poseData);
        }
      }
    }, 300);
  }
};

// 解析AI反馈为JSON结构
const parseAIFeedback = (feedback) => {
  try {
    if (typeof feedback === 'string') {
      return JSON.parse(feedback);
    } else if (typeof feedback === 'object') {
      return feedback;
    }
    return {};
  } catch (e) {
    console.error('解析AI反馈失败:', e);
    return {};
  }
};

// 检查是否可以解析为JSON
const isParsableJson = (str) => {
  if (!str) return false;
  try {
    if (typeof str === 'object') return true;
    JSON.parse(str);
    return true;
  } catch (e) {
    return false;
  }
};

// 计算面试时长
const calculateDuration = (startTime, endTime) => {
  if (!startTime || !endTime) return '未知';
  
  const start = new Date(startTime);
  const end = new Date(endTime);
  const diffMs = end - start;
  
  const diffHours = Math.floor(diffMs / (1000 * 60 * 60));
  const diffMinutes = Math.floor((diffMs % (1000 * 60 * 60)) / (1000 * 60));
  
  if (diffHours > 0) {
    return `${diffHours}小时${diffMinutes}分钟`;
  } else {
    return `${diffMinutes}分钟`;
  }
};

// 表情图表初始化
const initExpressionChart = (chartId, expressionData) => {
  if (!expressionData) return null;
  
  try {
    const chartDom = document.getElementById(chartId);
    if (!chartDom) {
      console.error(`未找到表情图表容器: ${chartId}`);
      return null;
    }
    
    console.log(`初始化表情图表: ${chartId}`, expressionData);
    
    // 确保echarts实例存在
    if (charts.value[chartId]) {
      charts.value[chartId].dispose();
    }
    
    const chart = echarts.init(chartDom);
    charts.value[chartId] = chart;
    
    const labels = {
      'sad': '悲伤',
      'happy': '开心',
      'neutral': '平静',
      'serious': '严肃',
      'confused': '困惑',
      'surprised': '惊讶'
    };
    
    // 准备雷达图数据
    const indicators = [];
    const values = [];
    
    for (const [key, value] of Object.entries(expressionData)) {
      const label = labels[key] || key;
      indicators.push({ name: label, max: 100 });
      values.push(Math.round(value * 100));
    }
    
    const option = {
      color: ['#00ffe7'],
      tooltip: {
        trigger: 'item'
      },
      radar: {
        indicator: indicators,
        shape: 'circle',
        splitNumber: 4,
        axisName: {
          color: '#e6faff'
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(0, 255, 231, 0.2)'
          }
        },
        splitArea: {
          show: false
        },
        axisLine: {
          lineStyle: {
            color: 'rgba(0, 255, 231, 0.2)'
          }
        }
      },
      series: [{
        name: '表情分析',
        type: 'radar',
        data: [{
          value: values,
          name: '表情占比',
          areaStyle: {
            color: 'rgba(0, 255, 231, 0.2)'
          },
          lineStyle: {
            color: '#00ffe7',
            width: 2
          },
          symbolSize: 5,
          itemStyle: {
            color: '#00ffe7'
          }
        }]
      }]
    };
    
    chart.setOption(option);
    return chart;
  } catch (e) {
    console.error('初始化表情图表失败:', e);
    return null;
  }
};

// 姿态图表初始化
const initPoseChart = (chartId, poseData) => {
  if (!poseData) return null;
  
  try {
    const chartDom = document.getElementById(chartId);
    if (!chartDom) {
      console.error(`未找到姿态图表容器: ${chartId}`);
      return null;
    }
    
    console.log(`初始化姿态图表: ${chartId}`, poseData);
    
    // 确保echarts实例存在
    if (charts.value[chartId]) {
      charts.value[chartId].dispose();
    }
    
    const chart = echarts.init(chartDom);
    charts.value[chartId] = chart;
    
    const labels = {
      'eye_focus': '眼神专注度',
      'head_tilt': '头部倾斜',
      'lean_score': '身体前倾',
      'hand_activity': '手部活跃度',
      'hand_position': '手部位置',
      'hands_visible': '双手可见度',
      'shoulder_twist': '肩膀扭转',
      'posture_straight': '坐姿端正度'
    };
    
    const data = Object.entries(poseData).map(([key, value]) => ({
      name: labels[key] || key,
      value: Math.round(value * 100)
    }));
    
    const option = {
      tooltip: {
        trigger: 'axis',
        formatter: '{b}: {c}%',
        axisPointer: {
          type: 'shadow'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'value',
        max: 100,
        axisLine: {
          lineStyle: {
            color: 'rgba(230, 250, 255, 0.3)'
          }
        },
        axisLabel: {
          color: '#e6faff',
          formatter: '{value}%'
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(0, 255, 231, 0.1)'
          }
        }
      },
      yAxis: {
        type: 'category',
        data: data.map(item => item.name),
        axisLine: {
          lineStyle: {
            color: 'rgba(230, 250, 255, 0.3)'
          }
        },
        axisLabel: {
          color: '#e6faff'
        }
      },
      series: [{
        name: '肢体分析',
        type: 'bar',
        data: data.map(item => item.value),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#00ffe7' },
            { offset: 1, color: '#5f72bd' }
          ])
        },
        barWidth: '60%',
        label: {
          show: true,
          position: 'right',
          formatter: '{c}%',
          color: '#e6faff'
        }
      }]
    };
    
    chart.setOption(option);
    return chart;
  } catch (e) {
    console.error('初始化姿态图表失败:', e);
    return null;
  }
};

// 能力雷达图初始化
const initSkillsRadarChart = (chartId, record) => {
  if (!record || !record.answers) return;
  
  try {
    const chartDom = document.getElementById(chartId);
    if (!chartDom) return;
    
    // 模拟能力数据，实际项目中应从记录中提取
    const skills = {
      '专业知识': 85,
      '表达能力': parseEvaluationJson(record.answers[0]?.evaluation_json)?.totalScore || 75,
      '逻辑思维': 80,
      '应变能力': 70,
      '自信度': 75
    };
    
    const chart = echarts.init(chartDom);
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}分'
      },
      radar: {
        shape: 'circle',
        radius: '70%',
        center: ['50%', '50%'],
        indicator: Object.keys(skills).map(key => ({
          name: key,
          max: 100
        })),
        splitNumber: 4,
        axisName: {
          color: '#e6faff',
          fontSize: 14
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(0, 255, 231, 0.2)',
            width: 1
          }
        },
        splitArea: {
          show: true,
          areaStyle: {
            color: ['rgba(0, 255, 231, 0.02)', 'rgba(0, 255, 231, 0.05)', 'rgba(0, 255, 231, 0.08)', 'rgba(0, 255, 231, 0.1)']
          }
        },
        axisLine: {
          lineStyle: {
            color: 'rgba(0, 255, 231, 0.2)'
          }
        }
      },
      series: [{
        type: 'radar',
        data: [{
          value: Object.values(skills),
          name: '能力评估',
          areaStyle: {
            color: 'rgba(0, 255, 231, 0.2)'
          },
          lineStyle: {
            color: '#00ffe7',
            width: 2
          },
          symbolSize: 6,
          itemStyle: {
            color: '#00ffe7'
          }
        }]
      }]
    };
    
    chart.setOption(option);
    return chart;
  } catch (e) {
    console.error('初始化能力雷达图失败:', e);
    return null;
  }
};

// 提供文本下载备用方式
const offerTextDownload = () => {
  const record = selectedRecord.value;
  if (!record) return;
  
  try {
    // 创建文本报告内容
    const reportDate = new Date().toLocaleString('zh-CN');
    let content = `AI面试评估报告 - ${reportDate}\n\n`;
    content += `应聘岗位: ${record.position}\n`;
    content += `面试场景: ${record.scenario}\n`;
    content += `面试时间: ${formatDate(record.startTime)}\n`;
    content += `评估时间: ${formatDate(record.endTime)}\n\n`;
    content += `总体评分: ${getTotalScore(record).toFixed(1)}分 (${getScoreLevel(getTotalScore(record))})\n\n`;
    
    // 添加综合评价
    if (record.ai_feedback) {
      content += `============= 综合评价 =============\n\n`;
      
      if (isParsableJson(record.ai_feedback)) {
        const feedback = parseAIFeedback(record.ai_feedback);
        if (feedback.advantages) {
          content += `【优势】\n${feedback.advantages}\n\n`;
        }
        if (feedback.disadvantages) {
          content += `【不足】\n${feedback.disadvantages}\n\n`;
        }
        if (feedback.advice) {
          content += `【改进建议】\n${feedback.advice}\n\n`;
        }
        if (feedback.recommendations && feedback.recommendations.length) {
          content += `【推荐资源】\n`;
          feedback.recommendations.forEach((rec, index) => {
            content += `${index + 1}. ${rec.title}: ${rec.url}\n`;
          });
          content += '\n';
        }
      } else {
        content += record.ai_feedback;
        content += '\n\n';
      }
    }
    
    // 添加每道题目的评价
    if (record.answers && record.answers.length) {
      content += `============= 详细问答 =============\n\n`;
      
      sortedAnswers.value.forEach((answer, index) => {
        content += `问题 ${index + 1}: ${answer.question}\n`;
        content += `回答: ${answer.answer_text}\n`;
        
        if (answer.evaluation_json) {
          const evaluation = parseEvaluationJson(answer.evaluation_json);
          content += `语音评分: ${evaluation.totalScore.toFixed(1)}分\n`;
          content += `韵律: ${evaluation.rhythmScore.toFixed(1)}分, 流畅度: ${evaluation.fluencyScore.toFixed(1)}分\n`;
          content += `完整度: ${evaluation.integrityScore.toFixed(1)}分, 发音: ${evaluation.pronunciationScore.toFixed(1)}分\n`;
          
          if (evaluation.feedback && evaluation.feedback.length) {
            content += `语音建议:\n`;
            evaluation.feedback.forEach(item => {
              content += `- ${item}\n`;
            });
          }
        }
        
        if (answer.ai_feedback) {
          content += `AI点评: ${answer.ai_feedback}\n`;
        }
        
        content += '\n----------------------------------------\n\n';
      });
    }
    
    // 创建下载链接
    const blob = new Blob([content], { type: 'text/plain;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `面试评估报告_${record.position}_${formatDate(record.endTime).replace(/[/:]/g, '')}.txt`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
    
    ElMessage({
      message: 'PDF生成失败，已为您提供文本格式报告',
      type: 'warning',
      duration: 5000
    });
  } catch (e) {
    console.error('文本报告生成失败:', e);
    ElMessage.error('报告生成失败');
  }
};

  // 获取图表快照（简化版，防止错误）
const getChartSnapshot = async (chartId) => {
  try {
    const chartDom = document.getElementById(chartId);
    if (!chartDom) {
      console.log(`图表元素未找到: ${chartId}`);
      return null;
    }
    
    console.log(`尝试捕获图表: ${chartId}`);
    return null; // 暂时返回null，避免错误
  } catch (error) {
    console.error(`获取图表快照失败:`, error);
    return null;
  }
};

// 认证状态检查
const authError = ref(false)

// 重定向到登录页
const redirectToLogin = () => {
  router.push('/login')
}

// 检查是否已登录
const checkAuth = () => {
  authError.value = !isValidAuth()
}

// 在组件挂载时检查登录状态
onMounted(() => {
  checkAuth()
})
</script>

<style scoped>
.dashboard-main-3col-v2 {
  display: flex;
  flex-direction: row;
  gap: 32px;
  padding: 20px 48px 30px 48px;
  min-height: 80vh;
  max-width: 1800px;
  margin: 0 auto;
  box-sizing: border-box;
  justify-content: space-between;
  position: relative;
  z-index: 10;
}
.dashboard-left-v2 {
  flex: 1.1;
  min-width: 340px;
  max-width: 400px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}
.dashboard-cards-v2 {
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.dashboard-card-v2 {
  background: rgba(24, 28, 36, 0.75);
  border: 1px solid rgba(0, 255, 231, 0.3);
  box-shadow: 0 0 20px rgba(0, 255, 231, 0.15);
  backdrop-filter: blur(10px);
  border-radius: 15px;
  padding: 20px;
  transition: all 0.3s ease;
}
.dashboard-card-v2:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0, 255, 231, 0.25);
  border-color: rgba(0, 255, 231, 0.5);
}
.card-icon {
  font-size: 32px;
  color: #00ffe7;
  margin-bottom: 10px;
  text-shadow: 0 0 15px rgba(0, 255, 231, 0.5);
}
.card-content {
  text-align: center;
}
.card-label {
  font-size: 16px;
  font-weight: 500;
  color: rgba(0, 255, 231, 0.8);
  margin-bottom: 10px;
}
.card-value {
  font-size: 36px;
  font-weight: 700;
  background: linear-gradient(to right, #00ffe7, #5f72bd);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.3);
}
.dashboard-chart-card-v2 {
  background: rgba(24, 28, 36, 0.75);
  border: 1px solid rgba(0, 255, 231, 0.3);
  border-radius: 15px;
  padding: 20px;
  margin-top: 20px;
  box-shadow: 0 0 30px rgba(0, 255, 231, 0.15);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}
.dashboard-chart-card-v2:hover {
  box-shadow: 0 10px 30px rgba(0, 255, 231, 0.25);
}
.chart-title {
  font-size: 18px;
  font-weight: 600;
  color: #00ffe7;
  margin-bottom: 15px;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.3);
}
.dashboard-chart-v2 {
  width: 100%;
  min-width: 320px;
  height: 260px;
  min-height: 180px;
  box-sizing: border-box;
  overflow: visible;
}
.dashboard-center-v2 {
  flex: 2.2;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
}
.dashboard-table-card-v2 {
  background: rgba(24, 28, 36, 0.75);
  border: 1px solid rgba(0, 255, 231, 0.3);
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 0 30px rgba(0, 255, 231, 0.15);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}
.table-header-bar {
  background: linear-gradient(90deg, rgba(0, 255, 231, 0.15), rgba(95, 114, 189, 0.15));
  border-radius: 12px 12px 0 0;
  border-bottom: 1px solid rgba(0, 255, 231, 0.3);
  padding: 15px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.table-title {
  font-size: 20px;
  font-weight: 600;
  color: #00ffe7;
  display: flex;
  align-items: center;
  gap: 8px;
}
.table-title i {
  font-size: 22px;
  margin-right: 5px;
}
.table-header-actions {
  display: flex;
  gap: 10px;
}
.dashboard-input {
  margin-left: 10px;
  max-width: 200px;
}
.dashboard-input :deep(.el-input__wrapper) {
  background: rgba(35, 43, 58, 0.7);
  border: 1px solid rgba(0, 255, 231, 0.3);
  box-shadow: none;
}
.dashboard-input :deep(.el-input__inner) {
  color: #e6f7ff;
}
.dashboard-table {
  background: transparent;
}
.dashboard-table :deep(.el-table__inner-wrapper) {
  background: transparent;
}
.dashboard-table :deep(.el-table__header) {
  background: rgba(0, 255, 231, 0.1);
}
.dashboard-table :deep(.el-table__header-wrapper th) {
  background: rgba(35, 43, 58, 0.9);
  color: rgba(0, 255, 231, 0.8);
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
}
.dashboard-table :deep(.el-table__body-wrapper) {
  background: transparent;
}
.dashboard-table :deep(.el-table__row) {
  background: rgba(35, 43, 58, 0.5);
  border-bottom: 1px solid rgba(0, 255, 231, 0.1);
  color: #e6f7ff;
  transition: all 0.2s ease;
}
.dashboard-table :deep(.el-table__row:hover) {
  background: rgba(0, 255, 231, 0.1) !important;
}
.dashboard-table :deep(.el-table__row td) {
  border-bottom: 1px solid rgba(0, 255, 231, 0.1);
}
.dashboard-pagination {
  padding: 15px;
  background: rgba(24, 28, 36, 0.7);
  border-top: 1px solid rgba(0, 255, 231, 0.2);
  border-radius: 0 0 12px 12px;
}
.dashboard-pagination :deep(.el-pagination) {
  justify-content: center;
  color: #e6f7ff;
}
.dashboard-pagination :deep(.el-pagination.is-background .el-pager li:not(.disabled).active) {
  background-color: rgba(0, 255, 231, 0.8);
}
.dashboard-pagination :deep(.el-pagination.is-background .el-pager li:not(.disabled):hover) {
  color: #00ffe7;
}
.dashboard-right-v2 {
  flex: 1.1;
  min-width: 340px;
  max-width: 420px;
  display: flex;
  flex-direction: column;
  gap: 32px;
  justify-content: flex-start;
  height: 100%;
}
@media (max-width: 1200px) {
  .dashboard-main-3col-v2 {
    flex-direction: column;
    gap: 24px;
    padding: 80px 2vw 30px 2vw;
  }
  .dashboard-left-v2, .dashboard-right-v2, .dashboard-center-v2 {
    min-width: 0;
    width: 100%;
    max-width: 100%;
  }
  .dashboard-title-anim {
    font-size: 1.8rem;
    letter-spacing: 4px;
  }
  .dashboard-table-title-area {
    flex-wrap: wrap;
    justify-content: center;
  }
  .dashboard-time-glow {
    margin-top: 10px;
    width: 100%;
    text-align: center;
  }
}
@media (max-width: 768px) {
  .dashboard-main-3col-v2 {
    padding: 70px 1vw 20px 1vw;
  }
  .dashboard-header-bar {
    padding: 0 15px;
  }
  .table-header-actions {
    flex-direction: column;
    gap: 10px;
    width: 100%;
  }
  .table-header-bar {
    flex-direction: column;
    align-items: flex-start;
  }
  .table-title {
    margin-bottom: 15px;
    font-size: 1.5rem;
  }
}
.dashboard-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(ellipse at bottom, #0d1d31 0%, #020307 100%);
  overflow: hidden;
  z-index: -2;
}
.star-field {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: -1;
}
.star-field .layer {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 100%;
  background-image: 
    radial-gradient(2px 2px at 20px 30px, #eef 100%, transparent),
    radial-gradient(2px 2px at 40px 70px, #fff 100%, transparent),
    radial-gradient(1px 1px at 90px 40px, #fff 100%, transparent),
    radial-gradient(2px 2px at 160px 120px, #ddf 100%, transparent),
    radial-gradient(1px 1px at 200px 80px, #fff 100%, transparent),
    radial-gradient(1px 1px at 300px 160px, #fff 100%, transparent),
    radial-gradient(2px 2px at 400px 240px, #fff 100%, transparent),
    radial-gradient(1px 1px at 500px 350px, #eef 100%, transparent),
    radial-gradient(2px 2px at 50px 370px, #fff 100%, transparent),
    radial-gradient(2px 2px at 450px 50px, #fff 100%, transparent);
  background-repeat: repeat;
  background-size: 600px 600px;
  opacity: 0;
  animation: stars-move-in 10s infinite;
}
.star-field .layer:nth-child(1) {
  animation-duration: 15s;
  animation-delay: 0s;
}
.star-field .layer:nth-child(2) {
  background-size: 400px 400px;
  animation-duration: 30s;
  animation-delay: 1s;
}
.star-field .layer:nth-child(3) {
  background-size: 200px 200px;
  animation-duration: 45s;
  animation-delay: 2s;
}
@keyframes stars-move-in {
  0% {
    opacity: 0;
    transform: translateY(0);
  }
  25% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
  75% {
    opacity: 1;
  }
  100% {
    opacity: 0;
    transform: translateY(-600px);
  }
}
.circuit-lines {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(to right, rgba(0, 255, 231, 0.1) 1px, transparent 1px),
    linear-gradient(to bottom, rgba(0, 255, 231, 0.1) 1px, transparent 1px);
  background-size: 50px 50px;
  background-position: center center;
  z-index: -1;
  opacity: 0.3;
  animation: circuit-pulse 8s infinite;
}
@keyframes circuit-pulse {
  0% {
    opacity: 0.2;
    background-image: 
      linear-gradient(to right, rgba(0, 255, 231, 0.1) 1px, transparent 1px),
      linear-gradient(to bottom, rgba(0, 255, 231, 0.1) 1px, transparent 1px);
  }
  50% {
    opacity: 0.4;
    background-image: 
      linear-gradient(to right, rgba(0, 255, 231, 0.2) 1px, transparent 1px),
      linear-gradient(to bottom, rgba(0, 255, 231, 0.2) 1px, transparent 1px);
  }
  100% {
    opacity: 0.2;
    background-image: 
      linear-gradient(to right, rgba(0, 255, 231, 0.1) 1px, transparent 1px),
      linear-gradient(to bottom, rgba(0, 255, 231, 0.1) 1px, transparent 1px);
  }
}
.back-button-container {
  position: fixed;
  top: 20px;
  left: 20px;
  z-index: 100;
}
.dashboard-back-btn-new {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 255, 231, 0.1);
  color: #00ffe7;
  border: 1px solid #00ffe7;
  border-radius: 8px;
  font-size: 16px;
  padding: 10px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 0 15px rgba(0, 255, 231, 0.3);
  backdrop-filter: blur(5px);
}
.dashboard-back-btn-new:hover {
  background: rgba(0, 255, 231, 0.3);
  box-shadow: 0 0 20px rgba(0, 255, 231, 0.5), 0 0 40px rgba(0, 255, 231, 0.2);
  transform: translateY(-2px);
}
.dashboard-back-btn-new i {
  margin-right: 8px;
  font-size: 18px;
}
.dashboard-title-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  padding: 15px 0;
}
.dashboard-title-glow {
  position: relative;
  font-size: 36px;
  font-weight: 700;
  color: #00ffe7;
  text-shadow: 0 0 20px rgba(0, 255, 231, 0.6);
  letter-spacing: 4px;
  margin-bottom: 10px;
  padding: 0 15px;
  display: inline-block;
}
.dashboard-title-anim {
  background: linear-gradient(to right, #00ffe7, #5f72bd, #00ffe7);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  animation: shine 4s linear infinite;
  background-size: 200% auto;
  text-shadow: 0 0 20px rgba(0, 255, 231, 0.3);
}
@keyframes shine {
  to {
    background-position: 200% center;
  }
}
.dashboard-title-glow-effect {
  position: absolute;
  top: 50%;
  left: 0;
  width: 100%;
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(0, 255, 231, 0.1),
    rgba(0, 255, 231, 0.3),
    rgba(0, 255, 231, 0.5), 
    rgba(0, 255, 231, 0.3),
    rgba(0, 255, 231, 0.1),
    transparent
  );
  transform: translateY(20px);
  animation: glow-pulse 3s infinite;
}
@keyframes glow-pulse {
  0% {
    opacity: 0.3;
    transform: translateY(20px) scale(0.8);
  }
  50% {
    opacity: 1;
    transform: translateY(20px) scale(1);
  }
  100% {
    opacity: 0.3;
    transform: translateY(20px) scale(0.8);
  }
}
.dashboard-time-glow {
  font-size: 18px;
  font-weight: 500;
  color: rgba(0, 255, 231, 0.8);
  background: rgba(0, 0, 0, 0.2);
  padding: 5px 15px;
  border-radius: 20px;
  border: 1px solid rgba(0, 255, 231, 0.3);
  box-shadow: 0 0 10px rgba(0, 255, 231, 0.2);
  animation: time-pulse 2s infinite alternate;
}
@keyframes time-pulse {
  from {
    box-shadow: 0 0 10px rgba(0, 255, 231, 0.2);
  }
  to {
    box-shadow: 0 0 15px rgba(0, 255, 231, 0.4);
  }
}
.ai-evaluation {
  padding: 20px;
  background: rgba(35, 43, 58, 0.7);
  border-radius: 12px;
  border: 1px solid rgba(0, 255, 231, 0.2);
  box-shadow: 0 0 15px rgba(0, 0, 0, 0.2);
}

.ai-evaluation-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.3);
}

.ai-evaluation-header h3 {
  color: #00ffe7;
  font-size: 22px;
  margin: 0;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
}

.ai-evaluation-content {
  padding: 20px;
  background: rgba(24, 28, 36, 0.6);
  border-radius: 10px;
  border: 1px solid rgba(0, 255, 231, 0.15);
}

.ai-evaluation-text {
  color: #e6f7ff;
  font-size: 16px;
  line-height: 1.8;
  white-space: pre-line;
}

.ai-evaluation-text p {
  margin: 0 0 16px;
}

.ai-evaluation-text strong,
.ai-evaluation-text b {
  color: #00ffe7;
  font-weight: 600;
}

.ai-evaluation-empty {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(230, 247, 255, 0.5);
}

.ai-empty-icon {
  font-size: 48px;
  color: rgba(0, 255, 231, 0.3);
  text-shadow: 0 0 15px rgba(0, 255, 231, 0.5);
}

/* 格式化评价内容样式 */
.feedback-container {
  font-size: 16px;
  line-height: 1.8;
  padding: 5px 0;
}

.feedback-title {
  display: block;
  font-size: 18px;
  color: #00ffe7;
  margin: 20px 0 10px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.3);
  border-left: 3px solid #00ffe7;
  padding-left: 10px;
  font-weight: bold;
}

.feedback-title:first-child {
  margin-top: 0;
}

.feedback-number {
  display: inline-block;
  color: #00ffe7;
  font-weight: bold;
  margin-right: 5px;
  text-shadow: 0 0 5px rgba(0, 255, 231, 0.3);
}

.feedback-score {
  font-weight: bold;
  color: #00ffe7;
  font-size: 18px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.4);
}

.feedback-rating {
  font-weight: bold;
  padding: 2px 8px;
  border-radius: 4px;
  background-color: rgba(0, 255, 231, 0.1);
  border: 1px solid rgba(0, 255, 231, 0.3);
  text-shadow: 0 0 5px rgba(0, 255, 231, 0.3);
}

.feedback-quote {
  font-style: italic;
  color: #e6f7ff;
  background-color: rgba(0, 255, 231, 0.05);
  padding: 0 5px;
  border-radius: 3px;
}

/* 添加结构化内容样式 */
.feedback-block {
  margin-bottom: 16px;
  color: #e6f7ff;
  font-size: 16px;
  line-height: 1.8;
  background: rgba(0,255,231,0.04);
  border-radius: 6px;
  padding: 10px 14px;
}
.feedback-recommend-list {
  margin: 0 0 16px 0;
  padding-left: 20px;
}
.feedback-recommend-list li {
  margin-bottom: 8px;
  color: #00ffe7;
  font-size: 15px;
}
.feedback-recommend-list a {
  color: #00ffe7;
  text-decoration: underline;
  transition: color 0.2s;
}
.feedback-recommend-list a:hover {
  color: #5f72bd;
}

/* 优化顶部标题样式 */
.dashboard-page-header {
  text-align: center;
  padding: 15px 0 30px;
  position: relative;
  z-index: 10;
}

.page-title {
  position: relative;
  display: inline-block;
  margin: 0 0 10px;
}

.title-text {
  font-size: 42px;
  font-weight: 700;
  background: linear-gradient(120deg, #00ffe7, #5f72bd, #00ffe7);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  display: inline-block;
  position: relative;
  letter-spacing: 4px;
  animation: title-shimmer 6s infinite linear;
  text-shadow: 0 0 30px rgba(0, 255, 231, 0.4);
  background-size: 200% auto;
}

@keyframes title-shimmer {
  0% {
    background-position: 0% center;
  }
  100% {
    background-position: 200% center;
  }
}

.title-underline {
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(0, 255, 231, 0.3),
    rgba(0, 255, 231, 0.7),
    rgba(0, 255, 231, 0.3), 
    transparent);
  animation: line-pulse 3s infinite;
}

@keyframes line-pulse {
  0% {
    width: 40%;
    opacity: 0.5;
  }
  50% {
    width: 80%;
    opacity: 1;
  }
  100% {
    width: 40%;
    opacity: 0.5;
  }
}

.dashboard-time-glow {
  font-size: 18px;
  font-weight: 500;
  color: rgba(0, 255, 231, 0.8);
  background: rgba(0, 0, 0, 0.2);
  padding: 5px 15px;
  border-radius: 20px;
  border: 1px solid rgba(0, 255, 231, 0.3);
  box-shadow: 0 0 10px rgba(0, 255, 231, 0.2);
  animation: time-pulse 2s infinite alternate;
}

@keyframes time-pulse {
  from {
    box-shadow: 0 0 10px rgba(0, 255, 231, 0.2);
  }
  to {
    box-shadow: 0 0 15px rgba(0, 255, 231, 0.4);
  }
}

.ai-evaluation {
  padding: 20px;
  background: rgba(35, 43, 58, 0.7);
  border-radius: 12px;
  border: 1px solid rgba(0, 255, 231, 0.2);
  box-shadow: 0 0 15px rgba(0, 0, 0, 0.2);
}

.ai-evaluation-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.3);
}

.ai-evaluation-header h3 {
  color: #00ffe7;
  font-size: 22px;
  margin: 0;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
}

.ai-evaluation-content {
  padding: 20px;
  background: rgba(24, 28, 36, 0.6);
  border-radius: 10px;
  border: 1px solid rgba(0, 255, 231, 0.15);
}

.ai-evaluation-text {
  color: #e6f7ff;
  font-size: 16px;
  line-height: 1.8;
  white-space: pre-line;
}

.ai-evaluation-text p {
  margin: 0 0 16px;
}

.ai-evaluation-text strong,
.ai-evaluation-text b {
  color: #00ffe7;
  font-weight: 600;
}

.ai-evaluation-empty {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(230, 247, 255, 0.5);
}

.ai-empty-icon {
  font-size: 48px;
  color: rgba(0, 255, 231, 0.3);
  text-shadow: 0 0 15px rgba(0, 255, 231, 0.5);
}

/* 格式化评价内容样式 */
.feedback-container {
  font-size: 16px;
  line-height: 1.8;
  padding: 5px 0;
}

.feedback-title {
  display: block;
  font-size: 18px;
  color: #00ffe7;
  margin: 20px 0 10px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.3);
  border-left: 3px solid #00ffe7;
  padding-left: 10px;
  font-weight: bold;
}

.feedback-title:first-child {
  margin-top: 0;
}

.feedback-number {
  display: inline-block;
  color: #00ffe7;
  font-weight: bold;
  margin-right: 5px;
  text-shadow: 0 0 5px rgba(0, 255, 231, 0.3);
}

.feedback-score {
  font-weight: bold;
  color: #00ffe7;
  font-size: 18px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.4);
}

.feedback-rating {
  font-weight: bold;
  padding: 2px 8px;
  border-radius: 4px;
  background-color: rgba(0, 255, 231, 0.1);
  border: 1px solid rgba(0, 255, 231, 0.3);
  text-shadow: 0 0 5px rgba(0, 255, 231, 0.3);
}

.feedback-quote {
  font-style: italic;
  color: #e6f7ff;
  background-color: rgba(0, 255, 231, 0.05);
  padding: 0 5px;
  border-radius: 3px;
}

/* 添加结构化内容样式 */
.feedback-block {
  margin-bottom: 16px;
  color: #e6f7ff;
  font-size: 16px;
  line-height: 1.8;
  background: rgba(0,255,231,0.04);
  border-radius: 6px;
  padding: 10px 14px;
}
.feedback-recommend-list {
  margin: 0 0 16px 0;
  padding-left: 20px;
}
.feedback-recommend-list li {
  margin-bottom: 8px;
  color: #00ffe7;
  font-size: 15px;
}
.feedback-recommend-list a {
  color: #00ffe7;
  text-decoration: underline;
  transition: color 0.2s;
}
.feedback-recommend-list a:hover {
  color: #5f72bd;
}

/* 优化顶部标题样式 */
.dashboard-page-header {
  text-align: center;
  padding: 15px 0 30px;
  position: relative;
  z-index: 10;
}

.page-title {
  position: relative;
  display: inline-block;
  margin: 0 0 10px;
}

.title-text {
  font-size: 42px;
  font-weight: 700;
  background: linear-gradient(120deg, #00ffe7, #5f72bd, #00ffe7);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  display: inline-block;
  position: relative;
  letter-spacing: 4px;
  animation: title-shimmer 6s infinite linear;
  text-shadow: 0 0 30px rgba(0, 255, 231, 0.4);
  background-size: 200% auto;
}

@keyframes title-shimmer {
  0% {
    background-position: 0% center;
  }
  100% {
    background-position: 200% center;
  }
}

.title-underline {
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(0, 255, 231, 0.3),
    rgba(0, 255, 231, 0.7),
    rgba(0, 255, 231, 0.3), 
    transparent);
  animation: line-pulse 3s infinite;
}

@keyframes line-pulse {
  0% {
    width: 40%;
    opacity: 0.5;
  }
  50% {
    width: 80%;
    opacity: 1;
  }
  100% {
    width: 40%;
    opacity: 0.5;
  }
}

.dashboard-time-glow {
  font-size: 18px;
  font-weight: 500;
  color: rgba(0, 255, 231, 0.8);
  background: rgba(0, 0, 0, 0.2);
  padding: 5px 15px;
  border-radius: 20px;
  border: 1px solid rgba(0, 255, 231, 0.3);
  box-shadow: 0 0 10px rgba(0, 255, 231, 0.2);
  animation: time-pulse 2s infinite alternate;
}

@keyframes time-pulse {
  from {
    box-shadow: 0 0 10px rgba(0, 255, 231, 0.2);
  }
  to {
    box-shadow: 0 0 15px rgba(0, 255, 231, 0.4);
  }
}

.ai-evaluation {
  padding: 20px;
  background: rgba(35, 43, 58, 0.7);
  border-radius: 12px;
  border: 1px solid rgba(0, 255, 231, 0.2);
  box-shadow: 0 0 15px rgba(0, 0, 0, 0.2);
}

.ai-evaluation-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.3);
}

.ai-evaluation-header h3 {
  color: #00ffe7;
  font-size: 22px;
  margin: 0;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
}

.ai-evaluation-content {
  padding: 20px;
  background: rgba(24, 28, 36, 0.6);
  border-radius: 10px;
  border: 1px solid rgba(0, 255, 231, 0.15);
}

.ai-evaluation-text {
  color: #e6f7ff;
  font-size: 16px;
  line-height: 1.8;
  white-space: pre-line;
}

.ai-evaluation-text p {
  margin: 0 0 16px;
}

.ai-evaluation-text strong,
.ai-evaluation-text b {
  color: #00ffe7;
  font-weight: 600;
}

.ai-evaluation-empty {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(230, 247, 255, 0.5);
}

.ai-empty-icon {
  font-size: 48px;
  color: rgba(0, 255, 231, 0.3);
  text-shadow: 0 0 15px rgba(0, 255, 231, 0.5);
}

/* 格式化评价内容样式 */
.feedback-container {
  font-size: 16px;
  line-height: 1.8;
  padding: 5px 0;
}

.feedback-title {
  display: block;
  font-size: 18px;
  color: #00ffe7;
  margin: 20px 0 10px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.3);
  border-left: 3px solid #00ffe7;
  padding-left: 10px;
  font-weight: bold;
}

.feedback-title:first-child {
  margin-top: 0;
}

.feedback-number {
  display: inline-block;
  color: #00ffe7;
  font-weight: bold;
  margin-right: 5px;
  text-shadow: 0 0 5px rgba(0, 255, 231, 0.3);
}

.feedback-score {
  font-weight: bold;
  color: #00ffe7;
  font-size: 18px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.4);
}

.feedback-rating {
  font-weight: bold;
  padding: 2px 8px;
  border-radius: 4px;
  background-color: rgba(0, 255, 231, 0.1);
  border: 1px solid rgba(0, 255, 231, 0.3);
  text-shadow: 0 0 5px rgba(0, 255, 231, 0.3);
}

.feedback-quote {
  font-style: italic;
  color: #e6f7ff;
  background-color: rgba(0, 255, 231, 0.05);
  padding: 0 5px;
  border-radius: 3px;
}

/* 添加结构化内容样式 */
.feedback-block {
  margin-bottom: 16px;
  color: #e6f7ff;
  font-size: 16px;
  line-height: 1.8;
  background: rgba(0,255,231,0.04);
  border-radius: 6px;
  padding: 10px 14px;
}
.feedback-recommend-list {
  margin: 0 0 16px 0;
  padding-left: 20px;
}
.feedback-recommend-list li {
  margin-bottom: 8px;
  color: #00ffe7;
  font-size: 15px;
}
.feedback-recommend-list a {
  color: #00ffe7;
  text-decoration: underline;
  transition: color 0.2s;
}
.feedback-recommend-list a:hover {
  color: #5f72bd;
}

/* 优化顶部标题样式 */
.dashboard-page-header {
  text-align: center;
  padding: 15px 0 30px;
  position: relative;
  z-index: 10;
}

.page-title {
  position: relative;
  display: inline-block;
  margin: 0 0 10px;
}

.title-text {
  font-size: 42px;
  font-weight: 700;
  background: linear-gradient(120deg, #00ffe7, #5f72bd, #00ffe7);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  display: inline-block;
  position: relative;
  letter-spacing: 4px;
  animation: title-shimmer 6s infinite linear;
  text-shadow: 0 0 30px rgba(0, 255, 231, 0.4);
  background-size: 200% auto;
}

@keyframes title-shimmer {
  0% {
    background-position: 0% center;
  }
  100% {
    background-position: 200% center;
  }
}

.title-underline {
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(0, 255, 231, 0.3),
    rgba(0, 255, 231, 0.7),
    rgba(0, 255, 231, 0.3), 
    transparent);
  animation: line-pulse 3s infinite;
}

@keyframes line-pulse {
  0% {
    width: 40%;
    opacity: 0.5;
  }
  50% {
    width: 80%;
    opacity: 1;
  }
  100% {
    width: 40%;
    opacity: 0.5;
  }
}

.dashboard-time-glow {
  font-size: 18px;
  font-weight: 500;
  color: rgba(0, 255, 231, 0.8);
  background: rgba(0, 0, 0, 0.2);
  padding: 5px 15px;
  border-radius: 20px;
  border: 1px solid rgba(0, 255, 231, 0.3);
  box-shadow: 0 0 10px rgba(0, 255, 231, 0.2);
  animation: time-pulse 2s infinite alternate;
}

@keyframes time-pulse {
  from {
    box-shadow: 0 0 10px rgba(0, 255, 231, 0.2);
  }
  to {
    box-shadow: 0 0 15px rgba(0, 255, 231, 0.4);
  }
}

.ai-evaluation {
  padding: 20px;
  background: rgba(35, 43, 58, 0.7);
  border-radius: 12px;
  border: 1px solid rgba(0, 255, 231, 0.2);
  box-shadow: 0 0 15px rgba(0, 0, 0, 0.2);
}

.ai-evaluation-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.3);
}

.ai-evaluation-header h3 {
  color: #00ffe7;
  font-size: 22px;
  margin: 0;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
}

.ai-evaluation-content {
  padding: 20px;
  background: rgba(24, 28, 36, 0.6);
  border-radius: 10px;
  border: 1px solid rgba(0, 255, 231, 0.15);
}

.ai-evaluation-text {
  color: #e6f7ff;
  font-size: 16px;
  line-height: 1.8;
  white-space: pre-line;
}

.ai-evaluation-text p {
  margin: 0 0 16px;
}

.ai-evaluation-text strong,
.ai-evaluation-text b {
  color: #00ffe7;
  font-weight: 600;
}

.ai-evaluation-empty {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(230, 247, 255, 0.5);
}

.ai-empty-icon {
  font-size: 48px;
  color: rgba(0, 255, 231, 0.3);
  text-shadow: 0 0 15px rgba(0, 255, 231, 0.5);
}

/* 格式化评价内容样式 */
.feedback-container {
  font-size: 16px;
  line-height: 1.8;
  padding: 5px 0;
}

.feedback-title {
  display: block;
  font-size: 18px;
  color: #00ffe7;
  margin: 20px 0 10px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.3);
  border-left: 3px solid #00ffe7;
  padding-left: 10px;
  font-weight: bold;
}

.feedback-title:first-child {
  margin-top: 0;
}

.feedback-number {
  display: inline-block;
  color: #00ffe7;
  font-weight: bold;
  margin-right: 5px;
  text-shadow: 0 0 5px rgba(0, 255, 231, 0.3);
}

.feedback-score {
  font-weight: bold;
  color: #00ffe7;
  font-size: 18px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.4);
}

.feedback-rating {
  font-weight: bold;
  padding: 2px 8px;
  border-radius: 4px;
  background-color: rgba(0, 255, 231, 0.1);
  border: 1px solid rgba(0, 255, 231, 0.3);
  text-shadow: 0 0 5px rgba(0, 255, 231, 0.3);
}

.feedback-quote {
  font-style: italic;
  color: #e6f7ff;
  background-color: rgba(0, 255, 231, 0.05);
  padding: 0 5px;
  border-radius: 3px;
}

/* 添加结构化内容样式 */
.feedback-block {
  margin-bottom: 16px;
  color: #e6f7ff;
  font-size: 16px;
  line-height: 1.8;
  background: rgba(0,255,231,0.04);
  border-radius: 6px;
  padding: 10px 14px;
}
.feedback-recommend-list {
  margin: 0 0 16px 0;
  padding-left: 20px;
}
.feedback-recommend-list li {
  margin-bottom: 8px;
  color: #00ffe7;
  font-size: 15px;
}
.feedback-recommend-list a {
  color: #00ffe7;
  text-decoration: underline;
  transition: color 0.2s;
}
.feedback-recommend-list a:hover {
  color: #5f72bd;
}

/* 优化顶部标题样式 */
.dashboard-page-header {
  text-align: center;
  padding: 15px 0 30px;
  position: relative;
  z-index: 10;
}

.page-title {
  position: relative;
  display: inline-block;
  margin: 0 0 10px;
}

.title-text {
  font-size: 42px;
  font-weight: 700;
  background: linear-gradient(120deg, #00ffe7, #5f72bd, #00ffe7);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  display: inline-block;
  position: relative;
  letter-spacing: 4px;
  animation: title-shimmer 6s infinite linear;
  text-shadow: 0 0 30px rgba(0, 255, 231, 0.4);
  background-size: 200% auto;
}

@keyframes title-shimmer {
  0% {
    background-position: 0% center;
  }
  100% {
    background-position: 200% center;
  }
}

.title-underline {
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 2px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(0, 255, 231, 0.3),
    rgba(0, 255, 231, 0.7),
    rgba(0, 255, 231, 0.3), 
    transparent);
  animation: line-pulse 3s infinite;
}

@keyframes line-pulse {
  0% {
    width: 40%;
    opacity: 0.5;
  }
  50% {
    width: 80%;
    opacity: 1;
  }
  100% {
    width: 40%;
    opacity: 0.5;
  }
}

.dashboard-time-display {
  font-size: 20px;
  color: #00ffe7;
  font-weight: 500;
  background: rgba(24, 28, 36, 0.7);
  backdrop-filter: blur(5px);
  padding: 6px 20px;
  border-radius: 20px;
  border: 1px solid rgba(0, 255, 231, 0.3);
  box-shadow: 0 0 15px rgba(0, 255, 231, 0.2);
  display: inline-block;
  letter-spacing: 1px;
}

/* 添加地平线发光效果 */
.glow-horizon {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 1px;
  background: linear-gradient(90deg, 
    transparent 0%, 
    rgba(0, 255, 231, 0.3) 20%, 
    rgba(0, 255, 231, 0.5) 50%, 
    rgba(0, 255, 231, 0.3) 80%, 
    transparent 100%);
  box-shadow: 0 0 30px 10px rgba(0, 255, 231, 0.3);
  opacity: 0.6;
  z-index: -1;
}

/* 美化表格状态标签 */
.dashboard-table :deep(.el-tag) {
  border-radius: 12px;
  padding: 2px 10px;
  font-weight: 500;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.2);
}

.dashboard-table :deep(.el-tag--success) {
  background: linear-gradient(120deg, #00b970, #00e676);
  border: none;
}

.dashboard-table :deep(.el-tag--warning) {
  background: linear-gradient(120deg, #ff9800, #ffb74d);
  border: none;
}

.dashboard-table :deep(.el-tag--info) {
  background: linear-gradient(120deg, #455a64, #607d8b);
  border: none;
}

/* 按钮样式增强 */
.dashboard-table :deep(.el-button--primary) {
  background: linear-gradient(120deg, #00bcd4, #00ffe7);
  border: none;
  box-shadow: 0 0 10px rgba(0, 255, 231, 0.3);
  transition: all 0.3s;
}

.dashboard-table :deep(.el-button--primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0, 255, 231, 0.5);
}

/* 优化表格内容 */
.dashboard-table :deep(.el-table__cell) {
  padding: 12px 0;
  font-size: 14px;
}

/* 优化对话框样式 */
:deep(.interview-detail-dialog .el-dialog) {
  background: rgba(24, 28, 36, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 255, 231, 0.3);
  border-radius: 15px;
  box-shadow: 0 0 30px rgba(0, 0, 0, 0.5), 0 0 60px rgba(0, 255, 231, 0.2);
}

:deep(.interview-detail-dialog .el-dialog__header) {
  background: linear-gradient(90deg, rgba(0, 255, 231, 0.15), rgba(95, 114, 189, 0.15));
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
  border-radius: 15px 15px 0 0;
  padding: 15px 20px;
}

:deep(.interview-detail-dialog .el-dialog__title) {
  color: #00ffe7;
  font-size: 20px;
  font-weight: 600;
}

/* 详情对话框样式增强 */
.interview-detail-dialog :deep(.el-dialog) {
  background: rgba(24, 28, 36, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 255, 231, 0.3);
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 0 40px rgba(0, 0, 0, 0.6), 0 0 80px rgba(0, 255, 231, 0.2);
}

.interview-detail-dialog :deep(.el-dialog__header) {
  background: linear-gradient(90deg, rgba(0, 255, 231, 0.15), rgba(95, 114, 189, 0.15));
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
  padding: 16px 20px;
}

.interview-detail-dialog :deep(.el-dialog__title) {
  color: #00ffe7;
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 1px;
}

.interview-detail-dialog :deep(.el-dialog__body) {
  padding: 0;
  background: rgba(35, 43, 58, 0.5);
}

/* 面试详情头部样式 */
.detail-header {
  background: rgba(24, 28, 36, 0.8);
  padding: 24px 30px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
  position: relative;
}

.interview-id {
  font-size: 22px;
  color: #e6faff;
  margin: 0 0 16px 0;
}

.interview-id span {
  color: #00ffe7;
  font-weight: 600;
  letter-spacing: 1px;
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
}

.position-tag, .scenario-tag, .time-tag, .status-tag {
  padding: 6px 12px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(35, 43, 58, 0.8);
  border: 1px solid rgba(0, 255, 231, 0.2);
  color: #e6faff;
}

/* 总评分卡片样式 */
.total-score-card {
  background: linear-gradient(135deg, rgba(35, 43, 58, 0.8), rgba(24, 28, 36, 0.8));
  border: 1px solid rgba(0, 255, 231, 0.3);
  border-radius: 10px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: absolute;
  top: 24px;
  right: 30px;
  width: 140px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.3);
}

.score-header {
  color: #e6faff;
  font-size: 16px;
  margin-bottom: 10px;
  text-align: center;
}

.score-value {
  font-size: 32px;
  font-weight: 700;
  background: linear-gradient(to right, #00ffe7, #5f72bd);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.3);
  margin-bottom: 10px;
}

.score-unit {
  font-size: 18px;
  font-weight: 400;
}

.score-progress {
  width: 100%;
  margin-bottom: 10px;
}

.score-level {
  font-size: 16px;
  font-weight: 600;
  color: #00ffe7;
  text-align: center;
  padding: 4px 12px;
  background: rgba(0, 255, 231, 0.1);
  border-radius: 20px;
  letter-spacing: 1px;
}

/* 标签页样式 */
.detail-tabs {
  padding: 20px;
}

.detail-tabs :deep(.el-tabs__header) {
  background: rgba(24, 28, 36, 0.6);
  border-radius: 8px;
  padding: 10px;
  border-bottom: none;
  margin-bottom: 20px;
}

.detail-tabs :deep(.el-tabs__item) {
  color: rgba(230, 250, 255, 0.7);
  height: 40px;
  line-height: 40px;
  font-size: 16px;
  transition: all 0.3s;
}

.detail-tabs :deep(.el-tabs__item.is-active) {
  color: #00ffe7;
  font-weight: 600;
}

.detail-tabs :deep(.el-tabs__active-bar) {
  background-color: #00ffe7;
  height: 3px;
  border-radius: 3px;
}

.detail-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background: rgba(0, 255, 231, 0.1);
}

/* 答案摘要部分样式 */
.answers-container {
  margin-top: 20px;
}

.answers-header {
  margin-bottom: 24px;
}

.answers-summary {
  display: flex;
  justify-content: space-around;
  background: rgba(35, 43, 58, 0.7);
  border: 1px solid rgba(0, 255, 231, 0.2);
  border-radius: 8px;
  padding: 16px;
  margin-top: 10px;
}

.summary-item {
  text-align: center;
  flex: 1;
}

.summary-label {
  font-size: 16px;
  color: rgba(230, 250, 255, 0.8);
  margin-bottom: 8px;
}

.summary-value {
  font-size: 24px;
  font-weight: 600;
  color: #00ffe7;
}

/* 表格样式优化 */
.detail-tabs :deep(.el-table) {
  background: transparent;
  border-radius: 8px;
  overflow: hidden;
}

.detail-tabs :deep(.el-table th) {
  background: linear-gradient(90deg, rgba(24, 28, 36, 0.8), rgba(35, 43, 58, 0.8));
  color: #00ffe7;
  font-weight: 600;
  padding: 16px 0;
  border-bottom: 2px solid rgba(0, 255, 231, 0.3);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  position: relative;
}

.detail-tabs :deep(.el-table th:after) {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 30%;
  height: 2px;
  background: rgba(0, 255, 231, 0.6);
  border-radius: 2px;
}

.detail-tabs :deep(.el-table th.is-leaf) {
  border-bottom: none;
}

.detail-tabs :deep(.el-table--border th) {
  border-right: 1px solid rgba(0, 255, 231, 0.1);
}

.detail-tabs :deep(.el-table__header) {
  border-top-left-radius: 8px;
  border-top-right-radius: 8px;
  overflow: hidden;
}

.detail-tabs :deep(.el-table td) {
  background: rgba(35, 43, 58, 0.6);
  color: #e6faff;
  border-bottom: 1px solid rgba(0, 255, 231, 0.1);
  padding: 14px 0;
}

.detail-tabs :deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: rgba(24, 28, 36, 0.6);
}

.detail-tabs :deep(.el-table--enable-row-hover .el-table__body tr:hover > td) {
  background: rgba(0, 255, 231, 0.1);
}

/* 问题单元格样式 */
.question-cell {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.question-number {
  color: #00ffe7;
  font-weight: 600;
  white-space: nowrap;
}

.question-text {
  word-break: break-word;
}

/* 答案预览单元格样式 */
.answer-summary-cell {
  max-width: 300px;
  cursor: pointer;
}

.answer-preview {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  padding: 4px 8px;
  border-radius: 4px;
  background: rgba(24, 28, 36, 0.4);
  transition: all 0.3s;
}

.answer-preview:hover {
  background: rgba(0, 255, 231, 0.1);
}

.answer-tooltip {
  max-width: 400px;
  max-height: 200px;
  overflow-y: auto;
  padding: 10px;
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.6;
  background-color: #121212;
  color: #00ffe7;
  border: 1px solid #2c2c2c;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.8);
}

/* 分数单元格样式 */
.score-cell {
  text-align: center;
}

.score-cell .score-value {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.score-cell .score-unit {
  font-size: 14px;
}

/* 表情状态标签 */
.expression-cell {
  text-align: center;
}

.expression-tag {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 16px;
  font-size: 14px;
  background: rgba(0, 255, 231, 0.1);
  border: 1px solid rgba(0, 255, 231, 0.3);
  color: #00ffe7;
}

/* 扩展行内容样式 */
.answer-detail-expand {
  padding: 24px;
  background: rgba(24, 28, 36, 0.4);
}

.expand-section {
  margin-bottom: 24px;
}

.expand-title {
  color: #00ffe7;
  font-size: 18px;
  margin: 0 0 12px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
}

.expand-content {
  color: #e6faff;
  line-height: 1.6;
  white-space: pre-wrap;
  background: rgba(35, 43, 58, 0.6);
  padding: 16px;
  border-radius: 6px;
  border: 1px solid rgba(0, 255, 231, 0.1);
  max-height: 200px;
  overflow-y: auto;
}

/* 评估卡片样式 */
.evaluation-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin: 24px 0;
}

.eval-card {
  background: rgba(35, 43, 58, 0.7);
  border: 1px solid rgba(0, 255, 231, 0.2);
  border-radius: 10px;
  overflow: hidden;
}

.eval-card-header {
  background: rgba(24, 28, 36, 0.8);
  color: #00ffe7;
  font-size: 16px;
  font-weight: 600;
  padding: 10px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
}

.eval-card-content {
  padding: 16px;
}

.eval-metric-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.metric-row {
  display: flex;
  gap: 20px;
}

.eval-metric {
  flex: 1;
}

.eval-metric.mini {
  margin-bottom: 10px;
}

.metric-label {
  display: inline-block;
  color: rgba(230, 250, 255, 0.9);
  margin-bottom: 8px;
  font-size: 14px;
}

.eval-feedback {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(0, 255, 231, 0.1);
}

.feedback-header {
  color: #00ffe7;
  font-size: 16px;
  margin-bottom: 12px;
}

.feedback-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.feedback-list li {
  padding: 6px 0;
  color: rgba(230, 250, 255, 0.9);
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.feedback-list li i {
  color: #00ffe7;
  font-size: 16px;
  margin-top: 3px;
}

/* AI点评部分样式 */
.ai-feedback-section {
  background: rgba(35, 43, 58, 0.7);
  border: 1px solid rgba(0, 255, 231, 0.2);
  border-radius: 10px;
  overflow: hidden;
}

.ai-feedback-header, .followup-header {
  background: rgba(24, 28, 36, 0.8);
  color: #00ffe7;
  font-size: 16px;
  font-weight: 600;
  padding: 10px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
}

.ai-feedback-content, .followup-content {
  padding: 16px;
  color: #e6faff;
  line-height: 1.6;
  white-space: pre-wrap;
}

/* 图表容器样式 */
.expression-chart, .pose-chart {
  height: 300px;
  width: 100%;
}

/* 空状态样式 */
.no-answers-placeholder {
  padding: 48px 0;
  text-align: center;
}

.empty-icon-container {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  font-size: 48px;
  color: rgba(0, 255, 231, 0.3);
}

/* 综合评价标签页样式 */
.comprehensive-evaluation {
  padding: 20px 0;
}

.evaluation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 0 24px;
}

.evaluation-title {
  font-size: 24px;
  color: #00ffe7;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 12px;
}

.evaluation-meta {
  color: rgba(230, 250, 255, 0.7);
  font-size: 14px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 5px;
}

.evaluation-content {
  padding: 24px;
  background: rgba(35, 43, 58, 0.5);
  border-radius: 10px;
  margin: 0 12px;
}

/* 结构化反馈样式 */
.structured-feedback {
  color: #e6faff;
}

.feedback-sections {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.feedback-section {
  background: rgba(24, 28, 36, 0.6);
  border: 1px solid rgba(0, 255, 231, 0.1);
  border-radius: 8px;
  overflow: hidden;
}

.section-header {
  background: rgba(24, 28, 36, 0.8);
  color: #00ffe7;
  font-size: 18px;
  font-weight: 600;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
}

.section-content {
  padding: 16px;
  line-height: 1.7;
}

.section-content p {
  margin: 0 0 12px;
}

.section-content p:last-child {
  margin-bottom: 0;
}

.advantages-section .section-header i {
  color: #00e676;
}

.disadvantages-section .section-header i {
  color: #ff4d4f;
}

.advice-section .section-header i {
  color: #ffc107;
}

/* 推荐资源面板样式 */
.recommendations-panel, .skills-radar-panel {
  background: rgba(24, 28, 36, 0.6);
  border: 1px solid rgba(0, 255, 231, 0.1);
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 24px;
}

.recommendations-header, .skills-radar-header {
  background: rgba(24, 28, 36, 0.8);
  color: #00ffe7;
  font-size: 18px;
  font-weight: 600;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
}

.recommendations-content {
  padding: 16px;
}

.recommendations-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.recommendations-list li {
  padding: 8px 0;
  border-bottom: 1px solid rgba(0, 255, 231, 0.1);
}

.recommendations-list li:last-child {
  border-bottom: none;
}

.recommendation-link {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #00ffe7;
  text-decoration: none;
  padding: 6px 8px;
  border-radius: 4px;
  transition: all 0.3s;
}

.recommendation-link:hover {
  background: rgba(0, 255, 231, 0.1);
  text-decoration: underline;
}

/* 能力雷达图样式 */
.skills-radar-content {
  padding: 16px;
}

.skills-radar-chart {
  height: 300px;
  width: 100%;
}

/* 小贴士样式 */
.additional-advice {
  margin-top: 24px;
  background: rgba(24, 28, 36, 0.6);
  border: 1px solid rgba(0, 255, 231, 0.1);
  border-radius: 8px;
  overflow: hidden;
}

.additional-advice-header {
  background: rgba(24, 28, 36, 0.8);
  color: #00ffe7;
  font-size: 18px;
  font-weight: 600;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
}

.additional-advice-content {
  padding: 16px;
}

.tips-list {
  padding-left: 24px;
  margin: 0;
}

.tips-list li {
  padding: 6px 0;
  color: #e6faff;
}

/* 评价操作区域样式 */
.evaluation-actions {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid rgba(0, 255, 231, 0.1);
  display: flex;
  justify-content: center;
  gap: 16px;
}

.evaluation-actions .el-button {
  padding: 12px 24px;
  font-size: 16px;
}

.evaluation-actions .el-button i {
  margin-right: 8px;
}

/* 原始文本评价样式 */
.plain-feedback-content {
  line-height: 1.8;
  white-space: pre-line;
}

/* 优化进度条样式 */
.detail-tabs :deep(.el-progress-bar__outer) {
  background-color: rgba(230, 250, 255, 0.1);
  border-radius: 6px;
}

.detail-tabs :deep(.el-progress-bar__inner) {
  border-radius: 6px;
}

.detail-tabs :deep(.el-progress__text) {
  color: #e6faff;
}

/* 优化Media查询 */
@media (max-width: 1200px) {
  .detail-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .total-score-card {
    position: relative;
    top: 0;
    right: 0;
    width: 100%;
    margin-top: 20px;
  }
  
  .evaluation-cards {
    grid-template-columns: 1fr;
  }
  
  .metric-row {
    flex-direction: column;
    gap: 12px;
  }
  
  .evaluation-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .evaluation-meta {
    align-items: flex-start;
  }
}

/* 表格表头样式优化 */
.custom-table-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-weight: 600;
  color: #00ffe7;
  font-size: 16px;
}

.custom-table-header i {
  font-size: 18px;
}

/* 认证错误覆盖层 */
.auth-error-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(27, 35, 56, 0.95);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.auth-error-container {
  background: #1e2433;
  border: 1px solid #304156;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  width: 400px;
  max-width: 90%;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.5);
}

.auth-error-container h3 {
  color: #f56c6c;
  font-size: 24px;
  margin-bottom: 15px;
}

.auth-error-container p {
  color: #eee;
  margin-bottom: 25px;
  font-size: 16px;
}
</style>



