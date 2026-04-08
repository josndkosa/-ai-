import axios from 'axios'
import { ElMessage } from 'element-plus'
import { BASE_URL } from '@/config/api'
import router from '@/router'

// 创建axios实例
const service = axios.create({
  baseURL: BASE_URL, // 使用配置文件中的BASE_URL
  timeout: 30000, // 请求超时时间
  withCredentials: true, // 允许跨域携带cookie
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    console.log('Request config:', {
      url: config.url,
      method: config.method,
      headers: config.headers,
      data: config.data
    })
    
    // 从localStorage获取token和用户信息
    const token = localStorage.getItem('token')
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    
    if (token) {
      // 设置 token 到请求头
      config.headers['token'] = token
      config.headers['Authorization'] = `Bearer ${token}`
    }
    
    // 设置用户ID到请求头
    if (userInfo && userInfo.id) {
      config.headers['userId'] = userInfo.id
    }
    
    console.log('Request headers:', config.headers)
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    console.log('Response:', response)
    const res = response.data
    // 如果状态码不是0，统一处理错误情况
    if (res.code !== 0) {
      // 处理token过期或无效情况
      if (res.code === 401 || res.code === 403 || res.code === 'NOT_LOGIN' || 
          res.message?.includes('token') || res.msg?.includes('token') || 
          res.message?.includes('登录') || res.msg?.includes('登录') ||
          res.message === 'NOT_LOGIN' || res.msg === 'NOT_LOGIN') {
        ElMessage.error('登录已过期，请重新登录')
        // 清除token等登录信息
        localStorage.removeItem('token')
        localStorage.removeItem('userId')
        localStorage.removeItem('username')
        localStorage.removeItem('rememberedUsername')
        localStorage.removeItem('rememberedPassword')
        
        // 使用window.location强制跳转到登录页，避免路由缓存
        window.location.href = '/login'
        return Promise.reject(new Error(res.message || res.msg || '登录已过期'))
      }
      
      // 其他业务错误
      ElMessage.error(res.message || res.msg || '请求失败')
      return Promise.reject(new Error(res.message || res.msg || '请求失败'))
    }
    return res
  },
  error => {
    console.error('Response error:', error)
    if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请检查网络连接')
    } else if (error.response) {
      // 服务器返回了错误状态码
      if (error.response.status === 401 || error.response.status === 403 || 
          error.response.data?.code === 'NOT_LOGIN' || 
          error.response.data?.message === 'NOT_LOGIN' || 
          error.response.data?.msg === 'NOT_LOGIN') {
        ElMessage.error('登录已过期，请重新登录')
        // 清除token等登录信息
        localStorage.removeItem('token')
        localStorage.removeItem('userId')
        localStorage.removeItem('username')
        localStorage.removeItem('rememberedUsername')
        localStorage.removeItem('rememberedPassword')
        
        // 使用window.location强制跳转到登录页，避免路由缓存
        window.location.href = '/login'
      } else {
        ElMessage.error('请求失败: ' + (error.response.data?.message || error.message || '未知错误'))
      }
    } else {
      // 请求未发出或网络错误
      ElMessage.error('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default service 