import axios from 'axios'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { BASE_URL } from '@/config/api'

// 创建axios实例
const service = axios.create({
  baseURL: BASE_URL || '',
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['token'] = token
    }
    const userId = localStorage.getItem('userId')
    if (userId) {
      config.headers['userId'] = userId
    }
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
    const res = response.data
    if (res.code === 401) {
      ElMessage.error('登录已过期，请重新登录')
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      router.push('/login')
      return Promise.reject(new Error('登录已过期'))
    }
    return res
  },
  error => {
    console.error('响应错误:', error)
    if (error.response?.status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      router.push('/login')
    } else {
      ElMessage.error(error.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

export default service 
 