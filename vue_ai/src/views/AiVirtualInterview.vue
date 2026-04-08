<template>
  <div class="ai-virtual-interview-page">
    <div v-if="authError" class="auth-error">
      <h3>访问受限</h3>
      <p>您需要登录后才能访问此页面</p>
      <button @click="redirectToLogin">返回登录</button>
    </div>
    <div v-else id="react-interview-virtual" style="width:100%;height:100vh;"></div>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { mountReactApp } from '@/ReactWrapper'
import { isValidAuth } from '@/utils/auth'
import { useRouter } from 'vue-router'

const router = useRouter()
const authError = ref(false)

// 重定向到登录页
const redirectToLogin = () => {
  router.push('/login')
}

onMounted(() => {
  // 在组件级别再次检查认证状态
  if (!isValidAuth()) {
    console.error('AiVirtualInterview组件拦截：未认证用户')
    authError.value = true
    return
  }
  
  // 认证通过，挂载React组件
  const container = document.getElementById('react-interview-virtual')
  if (container) {
    try {
      mountReactApp(container, 'interview')
    } catch (error) {
      console.error('挂载React组件失败:', error)
      authError.value = true
    }
  }
})

onUnmounted(() => {
  const container = document.getElementById('react-interview-virtual')
  if (container) container.innerHTML = ''
})
</script>

<style scoped>
.ai-virtual-interview-page {
  width: 100vw;
  height: 100vh;
  background: #181c24;
}

.auth-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #f56c6c;
  background: #1e2433;
}

.auth-error h3 {
  font-size: 24px;
  margin-bottom: 10px;
}

.auth-error button {
  margin-top: 20px;
  padding: 8px 16px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.auth-error button:hover {
  background: #66b1ff;
}
</style> 