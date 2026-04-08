import { ElMessage } from 'element-plus'
import router from '@/router'

// 记录上次认证检查的时间
let lastAuthCheck = 0;
let cachedAuthResult = null;
const MAX_CACHE_AGE = 5000; // 5秒内不重复进行完整检查

// 检查用户是否已登录
export function checkAuth() {
  const token = localStorage.getItem('token')
  const userId = localStorage.getItem('userId')
  
  if (!token || !userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

// 清除用户登录信息
export function clearAuth() {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('rememberedUsername')
  localStorage.removeItem('rememberedPassword')
  
  // 清除缓存结果
  lastAuthCheck = 0;
  cachedAuthResult = null;
  
  // 确保路由器已初始化
  if (router && router.push) {
    router.push('/login')
  } else {
    // 降级方案，直接使用window.location
    window.location.href = '/login';
  }
}

// 设置用户登录信息
export function setAuth(token, userId, username) {
  if (!token || !userId || !username) {
    console.error('Invalid auth data')
    return false
  }
  localStorage.setItem('token', token)
  localStorage.setItem('userId', userId)
  localStorage.setItem('username', username)
  
  // 更新缓存
  lastAuthCheck = Date.now();
  cachedAuthResult = true;
  
  return true
}

// 获取用户信息
export function getAuth() {
  const token = localStorage.getItem('token')
  const userId = localStorage.getItem('userId')
  const username = localStorage.getItem('username')
  
  if (!token || !userId || !username) {
    return null
  }
  
  return {
    token,
    userId,
    username
  }
}

// 验证token是否有效
export function isValidAuth() {
  // 使用缓存的结果，减少频繁检查对性能的影响
  const now = Date.now();
  if (cachedAuthResult !== null && now - lastAuthCheck < MAX_CACHE_AGE) {
    return cachedAuthResult;
  }
  
  const token = localStorage.getItem('token')
  const userId = localStorage.getItem('userId')
  
  const isValid = Boolean(token && userId && token.length > 10);
  
  if (!isValid) {
    console.warn('认证无效：token或userId不存在或无效')
    // 如果检测到无效，强制清除可能存在的过期数据
    if (token || userId) {
      console.error('清除无效的认证数据');
      localStorage.removeItem('token');
      localStorage.removeItem('userId');
    }
  }
  
  // 更新缓存
  lastAuthCheck = now;
  cachedAuthResult = isValid;
  
  return isValid
}

// 验证指定URL是否需要严格认证
export function requiresStrictAuth(url) {
  if (!url) return false;
  return url.includes('/interview-history-standalone') || 
         url.includes('/ai-interview-virtual');
}

// 附加到window对象，确保任何时候都可以从控制台检查认证状态
window.__checkAuth = isValidAuth; 


