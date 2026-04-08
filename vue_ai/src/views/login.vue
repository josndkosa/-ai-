<template>
  <div class="ai-login-bg">
    <div class="bg-gradient"></div>
    <canvas id="login-bg-canvas"></canvas>
    <canvas id="login-mouse-canvas"></canvas>
    <div class="login-container">
    <div class="login-card glass-card">
      <el-button 
        class="back-welcome-btn" 
        type="text" 
        @click="goToWelcome"
        style="margin-bottom: 18px; color: #00ffe7;"
      >
        返回首页
      </el-button>
      <div class="login-header">
        <img src="/favicon.ico" alt="Logo" class="logo" />
        <h2 class="login-title">AI智能面试助手</h2>
      </div>
        <p class="login-description">登录后体验智能面试评估与个性化学习指导</p>
      <el-form :model="loginForm" class="login-form" v-if="!isRegistering">
        <el-form-item>
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名/邮箱" 
            clearable
            :prefix-icon="User"
            class="ai-input"
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            clearable
            :prefix-icon="Lock"
            class="ai-input"
          />
        </el-form-item>
        <el-form-item class="remember-me">
          <el-checkbox v-model="loginForm.rememberMe">记住登录</el-checkbox>
          <el-button type="text" @click="forgotPassword">找回密码</el-button>
        </el-form-item>
        <el-form-item>
          <el-button
            class="btn-glow"
            type="primary"
            :loading="isLoading"
            @click="login"
          >
            登录系统
          </el-button>
        </el-form-item>
        <el-form-item class="register-link">
          <span>首次使用？</span>
          <el-button type="text" @click="toggleRegister">创建账号</el-button>
        </el-form-item>
      </el-form>
      <el-form :model="registerForm" class="login-form" v-else>
        <el-form-item>
          <el-input 
            v-model="registerForm.username" 
            placeholder="请设置用户名（字母、数字组合）" 
            clearable
            :prefix-icon="User"
            class="ai-input"
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请设置密码（8位以上）"
            show-password
            clearable
            :prefix-icon="Lock"
            class="ai-input"
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
            clearable
            :prefix-icon="Lock"
            class="ai-input"
          />
        </el-form-item>
        <el-form-item>
          <el-input 
            v-model="registerForm.name" 
            placeholder="请输入真实姓名" 
            clearable
            :prefix-icon="UserFilled"
            class="ai-input"
          />
        </el-form-item>
        <el-form-item>
          <el-input 
            v-model="registerForm.phoneNumber" 
            placeholder="请输入手机号码" 
            clearable
            :prefix-icon="Phone"
            class="ai-input"
          />
        </el-form-item>
        <el-form-item>
          <el-input 
            v-model="registerForm.email" 
            placeholder="请输入常用邮箱" 
            clearable
            :prefix-icon="Message"
            class="ai-input"
          />
        </el-form-item>
        <el-form-item class="register-tip">
          <p>注册成功后可在个人中心完善更多信息</p>
        </el-form-item>
        <el-form-item>
          <el-button
            class="btn-glow"
            type="primary"
            :loading="isLoading"
            @click="register"
          >
            完成注册
          </el-button>
        </el-form-item>
        <el-form-item class="back-to-login">
          <el-button type="text" @click="toggleRegister">返回登录</el-button>
        </el-form-item>
      </el-form>
      <div v-if="message" class="message">{{ message }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import axios from "axios";
import { ref, onMounted, onUnmounted } from "vue";
import { setAuth } from '@/utils/auth'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  User, 
  Lock, 
  UserFilled, 
  Phone, 
  Message, 
  Calendar, 
  School, 
  Location, 
  Star 
} from '@element-plus/icons-vue'
import { BASE_URL } from '@/config/api'

const router = useRouter()

const loginForm = ref({ 
  username: "", 
  password: "",
  rememberMe: false 
});
const registerForm = ref({
  username: "",
  password: "",
  confirmPassword: "",
  name: "",
  phoneNumber: "",
  email: "",
});
const message = ref("");
const isLoading = ref(false);
const isRegistering = ref(false);

// 动画控制变量
let animationFrameId: number | null = null;
let mouseAnimationFrameId: number | null = null;
let isPageVisible = true;
let resizeTimer: number | null = null;

// 粒子参数
let points: {x: number, y: number, t: number, color: string, alpha: number}[] = [];
const maxPoints = 25;
const colors = ['#00ffe7','#5f72bd','#ff3cac','#38f9d7','#409eff'];
let lastMouseMove = Date.now();
const fadeOutDelay = 100;
const fadeOutSpeed = 0.02;

// 声明函数变量
let drawGrid: () => void;
let handleResize: () => void;
let drawMouse: () => void;
let onMouseMove: (e: MouseEvent) => void;

// 页面可见性控制
function handleVisibilityChange() {
  isPageVisible = !document.hidden;
  if (isPageVisible) {
    drawGrid();
    if (points.length > 0) drawMouse();
  }
}

onMounted(() => {
  const savedUsername = localStorage.getItem('rememberedUsername');
  const savedPassword = localStorage.getItem('rememberedPassword');
  if (savedUsername && savedPassword) {
    loginForm.value.username = savedUsername;
    loginForm.value.password = savedPassword;
    loginForm.value.rememberMe = true;
  }

  document.addEventListener('visibilitychange', handleVisibilityChange);

  // 背景互联网网格/数据流特效 - 修改ID引用
  const bgCanvas = document.getElementById('login-bg-canvas') as HTMLCanvasElement;
  if (bgCanvas) {
    let w = window.innerWidth;
    let h = window.innerHeight;
    const dpr = window.devicePixelRatio || 1;
    
    // 正确设置画布大小，考虑设备像素比
    bgCanvas.width = w * dpr;
    bgCanvas.height = h * dpr;
    bgCanvas.style.width = '100%';
    bgCanvas.style.height = '100%';
    bgCanvas.style.position = 'fixed';
    bgCanvas.style.left = '0';
    bgCanvas.style.top = '0';
    bgCanvas.style.zIndex = '0';
    bgCanvas.style.pointerEvents = 'none';
    
    const ctx = bgCanvas.getContext('2d')!;
    ctx.scale(dpr, dpr);
    
    // 调整网格密度
    const gridX = Math.floor(w / 60);
    const gridY = Math.floor(h / 60);
    const spacing = Math.max(w/gridX, h/gridY);
    let t = 0;
    let lastDraw = 0;
    const frameInterval = 33; // 约30fps
    
    drawGrid = function() {
      if (!isPageVisible) return;
      const now = Date.now();
      if (now - lastDraw < frameInterval) {
        animationFrameId = requestAnimationFrame(drawGrid);
        return;
      }
      lastDraw = now;
      ctx.clearRect(0, 0, w, h);
      
      // 绘制点
      for(let i=0; i<gridX; i++){
        for(let j=0; j<gridY; j++){
          const x = i*spacing + spacing/2;
          const y = j*spacing + spacing/2;
          const pulse = Math.sin(t/30 + i*0.3 + j*0.5)*2;
          ctx.beginPath();
          ctx.arc(x, y, 2 + pulse, 0, Math.PI*2);
          ctx.fillStyle = `rgba(0,255,255,${0.15+0.1*Math.abs(pulse)})`;
          ctx.shadowColor = '#00ffe7';
          ctx.shadowBlur = 6;
          ctx.fill();
        }
      }
      
      // 绘制连接线
      ctx.shadowBlur = 0;
      for(let i=0; i<gridX-1; i++){
        for(let j=0; j<gridY-1; j++){
          const x1 = i*spacing + spacing/2;
          const y1 = j*spacing + spacing/2;
          const x2 = (i+1)*spacing + spacing/2;
          const y2 = (j+1)*spacing + spacing/2;
          ctx.beginPath();
          ctx.moveTo(x1, y1);
          ctx.bezierCurveTo(
            x1 + Math.sin(t/40+i)*6, y1 + Math.cos(t/40+j)*6,
            x2 + Math.cos(t/30+j)*6, y2 + Math.sin(t/30+i)*6,
            x2, y2
          );
          ctx.strokeStyle = `rgba(0,255,255,0.08)`;
          ctx.lineWidth = 1;
          ctx.stroke();
        }
      }
      t++;
      animationFrameId = requestAnimationFrame(drawGrid);
    }
    
    handleResize = function() {
      if (resizeTimer) {
        clearTimeout(resizeTimer);
      }
      resizeTimer = window.setTimeout(() => {
        w = window.innerWidth;
        h = window.innerHeight;
        const dpr = window.devicePixelRatio || 1;
        bgCanvas.width = w * dpr;
        bgCanvas.height = h * dpr;
        ctx.scale(dpr, dpr);
      }, 100);
    }
    window.addEventListener('resize', handleResize);
    drawGrid();
  }

  // 鼠标轨迹多色粒子发光特效 - 修改ID引用
  const canvas = document.getElementById('login-mouse-canvas') as HTMLCanvasElement;
  if (!canvas) return;
  
  const ctx = canvas.getContext('2d');
  let width = window.innerWidth;
  let height = window.innerHeight;
  const dpr = window.devicePixelRatio || 1;
  
  // 正确设置画布大小，考虑设备像素比
  canvas.width = width * dpr;
  canvas.height = height * dpr;
  canvas.style.width = '100%';
  canvas.style.height = '100%';
  canvas.style.position = 'fixed';
  canvas.style.left = '0';
  canvas.style.top = '0';
  canvas.style.zIndex = '1';
  canvas.style.pointerEvents = 'none';
  
  if (ctx) {
    ctx.scale(dpr, dpr);
    
  let lastDraw = 0;
  const frameInterval = 33;
    
  drawMouse = function() {
    if (!isPageVisible) return;
    const now = Date.now();
    if (now - lastDraw < frameInterval) {
      mouseAnimationFrameId = requestAnimationFrame(drawMouse);
      return;
    }
    lastDraw = now;
      ctx.clearRect(0, 0, width, height);
    const isMouseMoving = now - lastMouseMove < fadeOutDelay;
    for (let i = 0; i < points.length; i++) {
      if (!isMouseMoving) {
        points[i].alpha = Math.max(0, points[i].alpha - fadeOutSpeed);
      }
    }
    points = points.filter(p => p.alpha > 0);
    for (let i = 1; i < points.length; i++) {
      const p1 = points[i-1];
      const p2 = points[i];
      const color = colors[i%colors.length];
        ctx.strokeStyle = color;
        ctx.globalAlpha = p2.alpha * 0.8;
        ctx.lineWidth = 2 + (maxPoints-i)*0.1;
        ctx.beginPath();
        ctx.moveTo(p1.x, p1.y);
        const midX = (p1.x+p2.x)/2 + Math.sin(i+Date.now()/200)*8;
        const midY = (p1.y+p2.y)/2 + Math.cos(i+Date.now()/200)*8;
        ctx.quadraticCurveTo(midX, midY, p2.x, p2.y);
        ctx.shadowColor = color;
        ctx.shadowBlur = 10;
        ctx.stroke();
        ctx.beginPath();
        ctx.arc(p2.x, p2.y, 3+(maxPoints-i)*0.08, 0, Math.PI*2);
        ctx.fillStyle = color;
        ctx.globalAlpha = p2.alpha * 0.6;
        ctx.fill();
    }
      ctx.globalAlpha = 1;
      ctx.shadowBlur = 0;
    if (points.length > 0) {
      mouseAnimationFrameId = requestAnimationFrame(drawMouse);
    }
  }
    
  onMouseMove = function(e: MouseEvent) {
    if (!isPageVisible) return;
    lastMouseMove = Date.now();
    points.push({
        x: e.clientX, 
        y: e.clientY, 
      t: Date.now(), 
      color: colors[Math.floor(Math.random()*colors.length)],
      alpha: 1
    });
    if (points.length > maxPoints) points.shift();
    if (points.length === 1) {
      drawMouse();
    }
  }
  window.addEventListener('mousemove', onMouseMove);
  }
});

// 清理事件监听和动画
onUnmounted(() => {
  document.removeEventListener('visibilitychange', handleVisibilityChange);
  window.removeEventListener('resize', handleResize);
  window.removeEventListener('mousemove', onMouseMove);
  if (animationFrameId) {
    cancelAnimationFrame(animationFrameId);
  }
  if (mouseAnimationFrameId) {
    cancelAnimationFrame(mouseAnimationFrameId);
  }
  if (resizeTimer) {
    clearTimeout(resizeTimer);
  }
});

const login = async () => {
  if (isLoading.value) return;

  if (!loginForm.value.username.trim()) {
    ElMessage.warning("请输入用户名/邮箱");
    return;
  }
  
  if (!loginForm.value.password.trim()) {
    ElMessage.warning("请输入密码");
    return;
  }

  isLoading.value = true;
  message.value = "";

  try {
    const res = await axios.post(
      `${BASE_URL}/api/login`,
      {
        username: loginForm.value.username,
        password: loginForm.value.password,
      },
      {
        headers: { "Content-Type": "application/json" },
      }
    );

    if (res.data.code === 0) {
      const { token, userId } = res.data.data;
      // 使用认证工具函数保存登录信息
      setAuth(token, userId, loginForm.value.username);
      
      // 处理"记住我"功能
      if (loginForm.value.rememberMe) {
        localStorage.setItem('rememberedUsername', loginForm.value.username);
        localStorage.setItem('rememberedPassword', loginForm.value.password);
      } else {
        localStorage.removeItem('rememberedUsername');
        localStorage.removeItem('rememberedPassword');
      }
      
      // 使用路由导航到首页
      router.push('/aiindex/hot-courses');
      // 显示登录成功提示
      ElMessage.success('登录成功，正在进入系统...');
    } else {
      message.value = res.data.message || "登录失败，请检查账号和密码是否正确";
      ElMessage.error(message.value);
    }
  } catch (error) {
    const resp = (error as any)?.response;
    const serverMsg =
      resp?.data?.message ||
      resp?.data?.msg ||
      resp?.data?.error ||
      (typeof resp?.data === 'string' ? resp.data : '');

    message.value = serverMsg
      ? `登录失败：${serverMsg}`
      : "登录失败，请检查网络连接或稍后重试";

    console.error("登录失败:", error);
    ElMessage.error(message.value);
  } finally {
    isLoading.value = false;
  }
};

const register = async () => {
  if (isLoading.value) return;

  // 表单验证
  if (!registerForm.value.username.trim()) {
    ElMessage.warning("请设置用户名");
    return;
  }

  if (!registerForm.value.password.trim()) {
    ElMessage.warning("请设置密码");
    return;
  }
  
  if (registerForm.value.password.length < 8) {
    ElMessage.warning("密码长度需要至少8位");
    return;
  }

  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    ElMessage.warning("两次输入的密码不一致");
    return;
  }
  
  if (!registerForm.value.name.trim()) {
    ElMessage.warning("请输入您的姓名");
    return;
  }
  
  // 手机号格式验证
  const phoneRegex = /^1[3-9]\d{9}$/;
  if (registerForm.value.phoneNumber && !phoneRegex.test(registerForm.value.phoneNumber)) {
    ElMessage.warning("请输入有效的手机号码");
    return;
  }
  
  // 邮箱格式验证
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (registerForm.value.email && !emailRegex.test(registerForm.value.email)) {
    ElMessage.warning("请输入有效的邮箱地址");
    return;
  }

  isLoading.value = true;
  message.value = "";

  const { username, password, name, phoneNumber, email } = registerForm.value;

  try {
    const res = await axios.post(
      `${BASE_URL}/api/register`,
      {
        username,
        password,
        role: "staff",
        name: name || "未命名",
        phoneNumber,
        email
      },
      {
        headers: { "Content-Type": "application/json" },
      }
    );

    if (res.data.code === 0) {
      ElMessage.success("注册成功，请登录");
      toggleRegister();
    } else {
      message.value = res.data.message || "注册失败，请稍后重试";
      ElMessage.error(message.value);
    }
  } catch (error) {
    message.value = "注册失败，请检查网络连接或稍后重试";
    console.error("注册失败:", error);
    ElMessage.error(message.value);
  } finally {
    isLoading.value = false;
  }
};

const toggleRegister = () => {
  isRegistering.value = !isRegistering.value;
  loginForm.value.username = "";
  loginForm.value.password = "";
  registerForm.value.username = "";
  registerForm.value.password = "";
  registerForm.value.confirmPassword = "";
  message.value = "";
};

const forgotPassword = () => {
  ElMessage.info('请联系客服或使用邮箱找回功能重置密码');
};

const goToWelcome = () => {
  router.push('/');
};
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
  --ai-card-bg: rgba(24, 28, 36, 0.7);
  --ai-btn-shadow: 0 0 15px rgba(0, 217, 255, 0.5);
  --ai-font-glow: 0 0 16px #00ffe7;
  --ai-border-glow: 0 0 32px #00ffe7, 0 0 64px #5f72bd;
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
</style>

<style scoped>
body, html, #app {
  background: none !important;
  margin: 0;
  padding: 0;
  width: 100%;
}

/* 登录页背景 */
.ai-login-bg {
  min-height: 100vh;
  width: 100%;
  position: relative;
  overflow: hidden;
  background-color: #050b17;
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 登录容器 - 确保居中显示 */
.login-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
  width: 100%;
  padding: 0;
  margin: 0;
}

/* 固定渐变背景 */
.bg-gradient {
  position: fixed;
  left: 0; top: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  pointer-events: none;
  background: radial-gradient(ellipse at 60% 40%, rgba(95, 114, 189, 0.5) 0%, #050b17 80%);
}

/* 画布设置 */
#login-bg-canvas, #login-mouse-canvas {
  position: fixed;
  left: 0; top: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  margin: 0;
  padding: 0;
}

#login-bg-canvas {
  z-index: 0;
}

#login-mouse-canvas {
  z-index: 1;
}

/* 登录卡片样式增强 */
.glass-card {
  background: rgba(24, 28, 36, 0.85);
  border-radius: 18px;
  box-shadow: 0 8px 32px 0 rgba(31, 38, 135, 0.37);
  border: 1.5px solid rgba(0,255,231,0.18);
  border-left: 2px solid #00ffe7;
  border-right: 2px solid #00ffe7;
  padding: 40px 35px 30px 35px;
  min-width: 340px;
  max-width: 400px;
  width: 90%;
  z-index: 1;
}

.glass-card:hover {
  box-shadow: 0 12px 40px 0 rgba(31, 38, 135, 0.45);
}

.login-title {
  color: #00ffe7;
  font-size: 28px;
  font-family: 'Fira Sans', 'Inter', 'Roboto', 'Helvetica Neue', Arial, sans-serif;
  text-align: center;
  margin-bottom: 16px;
  letter-spacing: 1px;
  text-shadow: 0 0 8px #00ffe7;
}

.login-description {
  color: #e1e1e1;
  text-align: center;
  margin-bottom: 24px;
  font-size: 15px;
  line-height: 1.5;
}

.ai-input .el-input__inner {
  background: rgba(24,28,36,0.85);
  color: #e1e1e1;
  border: 1.5px solid rgba(0, 255, 231, 0.5);
  border-radius: 8px;
  font-size: 15px;
  padding: 12px 15px;
  height: 44px;
  transition: all 0.3s ease;
}

.ai-input .el-input__inner:focus {
  border-color: #00ffe7;
  box-shadow: 0 0 0 2px rgba(0, 255, 231, 0.2);
  color: #fff;
}

.ai-input .el-input__prefix {
  color: #00ffe7;
}

.btn-glow {
  background: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  color: #fff;
  border: none;
  box-shadow: 0 0 8px #00ffe7, 0 0 16px #5f72bd;
  font-weight: bold;
  letter-spacing: 1px;
  transition: all 0.3s ease;
  border-radius: 8px;
  padding: 12px 0;
  width: 100%;
  margin-top: 18px;
}

.btn-glow:hover {
  box-shadow: 0 0 16px #00ffe7, 0 0 32px #5f72bd;
  transform: translateY(-2px) scale(1.02);
  background: linear-gradient(90deg, #00ffe7 10%, #5f72bd 90%);
}

.btn-glow:active {
  transform: translateY(1px) scale(0.98);
  box-shadow: 0 0 8px #00ffe7, 0 0 16px #5f72bd;
}

.message {
  text-align: center;
  color: #ff3cac;
  margin-top: 16px;
  font-size: 15px;
  letter-spacing: 1px;
}

.logo {
  width: 64px;
  height: 64px;
  margin-bottom: 16px;
  filter: drop-shadow(0 0 8px #00ffe7);
}

.back-welcome-btn {
  font-size: 16px;
  color: #00ffe7;
  margin-bottom: 18px;
  transition: color 0.2s;
}

.back-welcome-btn:hover {
  color: #5f72bd;
  text-decoration: underline;
}

.login-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

.remember-me {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.register-link, .back-to-login {
  text-align: center;
}

/* 添加适配移动设备的响应式样式 */
@media (max-width: 768px) {
  .glass-card {
    padding: 30px 20px;
    min-width: 300px;
    width: 85%;
    margin: 0 15px;
  }
  
  .login-title {
    font-size: 24px;
  }
}

.register-tip {
  text-align: center;
  color: #e1e1e1;
  font-size: 14px;
  margin-top: 5px;
  margin-bottom: 5px;
}
</style>

