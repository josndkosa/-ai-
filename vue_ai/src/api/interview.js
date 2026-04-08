import request from './request'
import { BASE_URL } from '@/config/api'

// 获取最近的面试记录
export function getRecentInterviews() {
  return request({
    url: '/api/interview/recent',
    method: 'get'
  })
}

// 开始传统面试
export function startTraditionalInterview(data) {
  return request({
    url: '/api/interview/traditional/start',
    method: 'post',
    data
  })
}

// 获取下一个问题
export function getNextQuestion(index) {
  return request({
    url: '/api/interview/traditional/question',
    method: 'get',
    params: { index }
  })
}

// 提交答案
export function submitAnswer(data) {
  return request({
    url: '/api/interview/traditional/submit',
    method: 'post',
    data
  })
}

// 完成面试
export function completeInterview(data) {
  return request({
    url: '/api/interview/traditional/complete',
    method: 'post',
    data
  })
}

// 获取面试历史详情
export function getInterviewHistory(id) {
  return request({
    url: `/api/interview/history/${id}`,
    method: 'get'
  })
}

// 获取面试报告
export function getInterviewReport(params) {
  return request({
    url: '/api/interview/report',
    method: 'get',
    params
  })
}

// AI 模拟面试相关接口

// 开始 AI 模拟面试
export function startAIInterview() {
  return request({
    url: '/api/interview/ai/start',
    method: 'get'
  })
}

// 获取 AI 面试问题
export function getAIQuestion() {
  return request({
    url: '/api/interview/ai/question',
    method: 'get'
  })
}

// 提交 AI 面试答案
export function submitAIAnswer(data) {
  return request({
    url: '/api/interview/ai/submit',
    method: 'post',
    data
  })
}

// 完成 AI 面试
export function completeAIInterview(data) {
  return request({
    url: '/api/interview/ai/complete',
    method: 'post',
    data
  })
}

// 获取 AI 面试反馈
export function getAIFeedback(data) {
  return request({
    url: '/api/interview/ai/feedback',
    method: 'post',
    data
  })
}

// 获取面试选项
export function getInterviewOptions() {
  return request({
    url: '/api/interview/options',
    method: 'get'
  })
}

// 获取AI面试统计数据
export function getAIInterviewStatistics() {
  return request({
    url: `${BASE_URL}/api/ai-interview/statistics`,
    method: 'get'
  })
}

// 获取AI面试历史记录列表
export function getAIInterviewHistory() {
  return request({
    url: `${BASE_URL}/api/ai-interview/history`,
    method: 'get'
  })
}

// 获取AI面试详情(包含answers)
export function getAIInterviewDetail(id) {
  return request({
    url: `${BASE_URL}/api/ai-interview/detail/${id}`,
    method: 'get'
  })
}

// 获取AI面试能力成长趋势
export function getAIInterviewGrowthTrend() {
  return request({
    url: `${BASE_URL}/api/ai-interview/growth-trend`,
    method: 'get'
  })
}

// 获取AI面试类型分布
export function getAIInterviewTypeDistribution() {
  return request({
    url: `${BASE_URL}/api/ai-interview/type-distribution`,
    method: 'get'
  })
} 