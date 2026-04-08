<template>
  <div class="welcome-page">
    <canvas id="welcome-bg-canvas"></canvas>
    <canvas id="welcome-mouse-canvas"></canvas>
    
    <!-- 导航栏 -->
    <nav class="nav-bar">
      <div class="logo">
        <img src="/favicon.ico" alt="Logo" />
        <span>AI面试助手</span>
      </div>
      <div class="nav-links">
        <a href="#features">功能介绍</a>
        <a href="#about">关于我们</a>
        <a href="#contact">联系反馈</a>
        <el-button type="primary" class="login-btn highlight-btn" @click="goToLogin">登录 / 注册</el-button>
      </div>
    </nav>

    <!-- 主要内容区 -->
    <main class="main-content">
      <div class="hero-section">
        <h1 class="glow-text">AI 智能面试助手</h1>
        <p class="subtitle">基于多模态AI技术，提供专业面试评测与个性化反馈</p>
        <div class="cta-buttons">
          <el-button type="primary" class="btn-glow" @click="goToLogin">立即开始</el-button>
          <el-button class="btn-outline" @click="scrollToFeatures">了解更多</el-button>
        </div>
      </div>

      <!-- 特性展示 -->
      <section id="features" class="features-section">
        <h2>核心功能</h2>
        <div class="features-grid">
          <div class="feature-card glass-card">
            <i class="el-icon-mic"></i>
            <h3>AI面试评估</h3>
            <p>结合语音、表情和内容分析，全方位评估面试表现与专业能力</p>
          </div>
          <div class="feature-card glass-card">
            <i class="el-icon-data-analysis"></i>
            <h3>个性化反馈</h3>
            <p>提供专业度、表达能力、应变能力等多维度评分与改进建议</p>
          </div>
          <div class="feature-card glass-card">
            <i class="el-icon-monitor"></i>
            <h3>真实场景模拟</h3>
            <p>覆盖前端、后端、AI等多种岗位，提供针对性的面试问题与场景</p>
          </div>
          <div class="feature-card glass-card">
            <i class="el-icon-reading"></i>
            <h3>学习资源推荐</h3>
            <p>根据面试表现智能推荐学习资料，帮助有针对性地提升能力</p>
          </div>
          <div class="feature-card glass-card">
            <i class="el-icon-document"></i>
            <h3>进度追踪分析</h3>
            <p>可视化展示历次面试数据，清晰呈现能力提升轨迹与成长空间</p>
          </div>
          <div class="feature-card glass-card">
            <i class="el-icon-edit-outline"></i>
            <h3>简历优化指导</h3>
            <p>分析简历亮点与不足，提供针对性的修改建议与行业最佳实践</p>
          </div>
        </div>
      </section>

      <!-- 关于我们 -->
      <section id="about" class="about-section">
        <h2>关于我们</h2>
        <div class="about-content glass-card">
          <p>我们的团队致力于运用人工智能技术解决高校学生在就业面试中遇到的实际问题。通过结合大数据分析、自然语言处理和计算机视觉技术，我们开发了这款多模态面试评测智能体，帮助学生在真实面试前充分准备，提升面试成功率。</p>
        </div>
      </section>

      <!-- 联系我们 -->
      <section id="contact" class="contact-section">
        <h2>联系我们</h2>
        <div class="contact-form glass-card">
          <el-form>
            <el-form-item label="您的姓名">
              <el-input 
                placeholder="请输入您的姓名" 
                class="contact-input"
              ></el-input>
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input 
                type="email" 
                placeholder="请输入您的邮箱" 
                class="contact-input"
              ></el-input>
            </el-form-item>
            <el-form-item label="留言内容">
              <el-input 
                type="textarea" 
                rows="4" 
                placeholder="请详细描述您的问题或建议，我们会尽快回复" 
                class="contact-input"
              ></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="contact-btn">提交反馈</el-button>
            </el-form-item>
          </el-form>
        </div>
      </section>
    </main>

    <!-- 固定在右下角的登录引导 -->
    <div class="floating-login">
      <el-button type="primary" size="large" round @click="goToLogin">
        <i class="el-icon-right"></i> 开始使用
      </el-button>
    </div>

    <!-- 页脚 -->
   
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();

const goToLogin = () => {
  router.push('/login');
};

const scrollToFeatures = () => {
  document.getElementById('features')?.scrollIntoView({ behavior: 'smooth' });
};

let bgAnimationId: number | null = null;
let mouseAnimationId: number | null = null;
let isPageVisible = true;
let resizeTimer: number | null = null;

// 在这里声明handleResize
let handleResize: () => void;

let points: {x: number, y: number, t: number, color: string, alpha: number}[] = [];
const maxPoints = 25;
const colors = ['#00ffe7','#5f72bd','#ff3cac','#38f9d7','#409eff'];
let lastMouseMove = Date.now();
const fadeOutDelay = 100;
const fadeOutSpeed = 0.02;

// 先声明函数变量
let drawGrid: () => void;
let drawMouse: () => void;
let onMouseMove: (e: MouseEvent) => void;

function handleVisibilityChange() {
  isPageVisible = !document.hidden;
  if (isPageVisible) {
    drawGrid();
    if (points.length > 0) drawMouse();
  }
}

onMounted(() => {
  document.addEventListener('visibilitychange', handleVisibilityChange);
  // 背景互联网网格/数据流特效
  const bgCanvas = document.getElementById('welcome-bg-canvas') as HTMLCanvasElement;
  if (bgCanvas) {
    // 使用完整窗口大小
    let w = window.innerWidth;
    let h = window.innerHeight;
    const dpr = window.devicePixelRatio || 1;
    
    // 设置正确的画布大小
    bgCanvas.width = w * dpr;
    bgCanvas.height = h * dpr;
    
    // 确保画布样式正确覆盖整个视窗
    bgCanvas.style.width = '100%';
    bgCanvas.style.height = '100%';
    bgCanvas.style.position = 'fixed';
    bgCanvas.style.left = '0';
    bgCanvas.style.top = '0';
    bgCanvas.style.zIndex = '-1';
    bgCanvas.style.pointerEvents = 'none';
    
    const ctx = bgCanvas.getContext('2d')!;
    ctx.scale(dpr, dpr);
    
    // 调整网格密度
    const gridX = Math.floor(w / 60);
    const gridY = Math.floor(h / 60);
    const spacing = Math.max(w/gridX, h/gridY);
    let t = 0;
    let lastDraw = 0;
    const frameInterval = 33;
    
    drawGrid = function() {
      if (!isPageVisible) return;
      const now = Date.now();
      if (now - lastDraw < frameInterval) {
        bgAnimationId = requestAnimationFrame(drawGrid);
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
          ctx.arc(x, y, 2.5 + pulse, 0, Math.PI*2);
          ctx.fillStyle = `rgba(0,255,255,${0.18+0.12*Math.abs(pulse)})`;
          ctx.shadowColor = '#00ffe7';
          ctx.shadowBlur = 8;
          ctx.fill();
        }
      }
      
      // 绘制网格线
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
            x1 + Math.sin(t/40+i)*8, y1 + Math.cos(t/40+j)*8,
            x2 + Math.cos(t/30+j)*8, y2 + Math.sin(t/30+i)*8,
            x2, y2
          );
          ctx.strokeStyle = `rgba(0,255,255,0.08)`;
          ctx.lineWidth = 1;
          ctx.stroke();
        }
      }
      t++;
      bgAnimationId = requestAnimationFrame(drawGrid);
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

  // 鼠标轨迹多色粒子发光特效
  const canvas = document.getElementById('welcome-mouse-canvas') as HTMLCanvasElement;
  if (!canvas) return;
  
  const ctx = canvas.getContext('2d');
  if (!ctx) return;
  
  let width = window.innerWidth;
  let height = window.innerHeight;
  const dpr = window.devicePixelRatio || 1;
  
  canvas.width = width * dpr;
  canvas.height = height * dpr;
  
  // 确保鼠标画布也正确覆盖整个视窗
  canvas.style.width = '100%';
  canvas.style.height = '100%';
  canvas.style.position = 'fixed';
  canvas.style.left = '0';
  canvas.style.top = '0';
  canvas.style.zIndex = '1';
  canvas.style.pointerEvents = 'none';
  
  ctx.scale(dpr, dpr);
  
  let lastDraw = 0;
  const frameInterval = 33;
  
  drawMouse = function() {
    if (!isPageVisible) return;
    const now = Date.now();
    if (now - lastDraw < frameInterval) {
      mouseAnimationId = requestAnimationFrame(drawMouse);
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
      ctx.globalAlpha = p2.alpha * 0.7;
      ctx.lineWidth = 2 + (maxPoints-i)*0.09;
      ctx.beginPath();
      ctx.moveTo(p1.x, p1.y);
      const midX = (p1.x+p2.x)/2 + Math.sin(i+Date.now()/200)*8;
      const midY = (p1.y+p2.y)/2 + Math.cos(i+Date.now()/200)*8;
      ctx.quadraticCurveTo(midX, midY, p2.x, p2.y);
      ctx.shadowColor = color;
      ctx.shadowBlur = 12;
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(p2.x, p2.y, 3+(maxPoints-i)*0.08, 0, Math.PI*2);
      ctx.fillStyle = color;
      ctx.globalAlpha = p2.alpha * 0.5;
      ctx.fill();
    }
    ctx.globalAlpha = 1;
    ctx.shadowBlur = 0;
    if (points.length > 0) {
      mouseAnimationId = requestAnimationFrame(drawMouse);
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
});

onUnmounted(() => {
  document.removeEventListener('visibilitychange', handleVisibilityChange);
  window.removeEventListener('mousemove', onMouseMove);
  if (bgAnimationId) cancelAnimationFrame(bgAnimationId);
  if (mouseAnimationId) cancelAnimationFrame(mouseAnimationId);
  if (resizeTimer) clearTimeout(resizeTimer);
});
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
}

a {
  text-decoration: none;
  color: #e1e1e1;
  transition: 0.3s;
}

a:hover {
  color: var(--ai-primary);
}
</style>

<style scoped>
.welcome-page {
  min-height: 100vh;
  width: 100%;
  background-color: transparent;
  overflow-x: hidden;
  position: relative;
  margin: 0;
  padding: 0;
}

#welcome-bg-canvas,
#welcome-mouse-canvas {
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

#welcome-bg-canvas {
  z-index: -1;
}

#welcome-mouse-canvas {
  z-index: 0;
}

.nav-bar {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 2rem;
  z-index: 10;
  backdrop-filter: blur(15px);
  background-color: rgba(5, 11, 23, 0.4);
  box-shadow: 0 0 20px rgba(0, 255, 247, 0.15);
  border-bottom: 1px solid rgba(0, 255, 247, 0.1);
  box-sizing: border-box;
}

.logo {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.logo img {
  height: 30px;
  width: 30px;
}

.logo span {
  font-size: 1.2rem;
  font-weight: 600;
  color: #f8f9fa;
  text-shadow: 0 0 10px rgba(0, 255, 247, 0.5);
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.nav-links a {
  color: #e1e1e1;
  text-decoration: none;
  font-size: 0.95rem;
  transition: color 0.3s;
  text-shadow: 0 0 8px rgba(0, 255, 247, 0.3);
}

.nav-links a:hover {
  color: #00ffe7;
  text-shadow: 0 0 12px rgba(0, 255, 247, 0.7);
}

.login-btn {
  min-width: 100px;
}

.highlight-btn {
  background: linear-gradient(135deg, rgba(63, 135, 255, 0.8), rgba(0, 212, 255, 0.8));
  border: none;
  box-shadow: 0 0 15px rgba(0, 217, 255, 0.5);
  font-weight: 600;
  transition: all 0.3s;
  backdrop-filter: blur(5px);
}

.highlight-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 0 20px rgba(0, 217, 255, 0.7);
  background: linear-gradient(135deg, rgba(63, 135, 255, 0.9), rgba(0, 212, 255, 0.9));
}

.main-content {
  padding-top: 60px;
  z-index: 2;
  position: relative;
  width: 100%;
  max-width: 100%;
  margin: 0;
  padding-left: 0;
  padding-right: 0;
  box-sizing: border-box;
}

.hero-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
  text-align: center;
  padding: 0 1rem;
  width: 100%;
  box-sizing: border-box;
  background-color: rgba(5, 11, 23, 0.1);
  backdrop-filter: blur(5px);
}

.glow-text {
  font-size: 2.8rem;
  font-weight: 700;
  background: linear-gradient(135deg, #00ffe7, #7367f0);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  text-shadow: 0 0 15px rgba(0, 217, 255, 0.7);
  margin-bottom: 1rem;
}

.subtitle {
  color: #ffffff;
  font-size: 1.2rem;
  max-width: 600px;
  margin-bottom: 2rem;
  text-shadow: 0 0 10px rgba(0, 255, 247, 0.5);
}

.cta-buttons {
  display: flex;
  gap: 1rem;
}

.btn-glow {
  background: linear-gradient(135deg, rgba(63, 135, 255, 0.8), rgba(0, 212, 255, 0.8));
  border: none;
  box-shadow: 0 0 15px rgba(0, 217, 255, 0.5);
  font-weight: 600;
  padding: 0.8rem 2rem;
  font-size: 1rem;
  transition: all 0.3s;
  backdrop-filter: blur(5px);
}

.btn-glow:hover {
  transform: translateY(-3px);
  box-shadow: 0 0 20px rgba(0, 217, 255, 0.7);
  background: linear-gradient(135deg, rgba(63, 135, 255, 0.9), rgba(0, 212, 255, 0.9));
}

.btn-outline {
  border: 2px solid rgba(0, 255, 231, 0.7);
  color: #00ffe7;
  background: rgba(0, 255, 231, 0.1);
  padding: 0.8rem 2rem;
  font-size: 1rem;
  transition: all 0.3s;
  backdrop-filter: blur(5px);
}

.btn-outline:hover {
  background: rgba(0, 255, 231, 0.2);
  transform: translateY(-3px);
  box-shadow: 0 0 15px rgba(0, 255, 231, 0.3);
}

.features-section, .about-section, .contact-section {
  padding: 5rem 2rem;
  text-align: center;
  width: 100%;
  box-sizing: border-box;
  margin: 0 auto;
  position: relative;
  z-index: 2;
}

.features-section h2, .about-section h2, .contact-section h2 {
  font-size: 2rem;
  color: #f8f9fa;
  margin-bottom: 3rem;
  position: relative;
  display: inline-block;
  text-shadow: 0 0 15px rgba(0, 255, 247, 0.5);
}

.features-section h2::after, .about-section h2::after, .contact-section h2::after {
  content: '';
  position: absolute;
  bottom: -12px;
  left: 50%;
  transform: translateX(-50%);
  width: 50px;
  height: 3px;
  background: linear-gradient(90deg, #00ffe7, #7367f0);
  box-shadow: 0 0 10px rgba(0, 255, 247, 0.7);
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 2rem;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
}

.feature-card {
  padding: 2rem;
  border-radius: 15px;
  transition: all 0.3s;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.glass-card {
  background-color: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(15px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15), 0 0 15px rgba(0, 255, 247, 0.1);
}

.feature-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2), 0 0 20px rgba(0, 255, 247, 0.15);
  background-color: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(0, 255, 247, 0.2);
}

.feature-card i {
  font-size: 2.5rem;
  color: #00ffe7;
  margin-bottom: 1.5rem;
  text-shadow: 0 0 15px rgba(0, 255, 247, 0.8);
}

.feature-card h3 {
  color: #f8f9fa;
  font-size: 1.2rem;
  margin-bottom: 1rem;
  text-shadow: 0 0 8px rgba(0, 255, 247, 0.3);
}

.feature-card p {
  color: #e1e1e1;
  font-size: 0.95rem;
  line-height: 1.6;
}

.about-content, .contact-form {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
  border-radius: 15px;
}

.about-content p {
  color: #e1e1e1;
  line-height: 1.8;
  font-size: 1.05rem;
  text-shadow: 0 0 5px rgba(0, 255, 247, 0.2);
}

.contact-section {
  padding: 5rem 2rem;
  text-align: center;
  width: 100%;
  box-sizing: border-box;
  margin: 0 auto;
  position: relative;
  z-index: 2;
  background-color: rgba(5, 11, 23, 0.4);
}

.contact-form.glass-card {
  max-width: 700px;
  margin: 0 auto;
  padding: 2.5rem;
  border-radius: 16px;
  background-color: rgba(24, 28, 36, 0.7);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.contact-form .el-form {
  text-align: left;
}

.contact-form .el-form-item {
  margin-bottom: 22px;
}

.contact-form .el-form-item__label {
  color: #e1e1e1;
  font-size: 16px;
  font-weight: 500;
  padding-bottom: 8px;
  text-shadow: none;
}

.contact-input .el-input__inner,
.contact-input .el-textarea__inner {
  background-color: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 8px;
  color: #ffffff;
  font-size: 15px;
  padding: 10px 15px;
  transition: all 0.3s ease;
  box-shadow: none;
}

.contact-input .el-input__inner:focus,
.contact-input .el-textarea__inner:focus {
  border-color: rgba(0, 255, 231, 0.4);
  box-shadow: 0 0 3px rgba(0, 255, 231, 0.1);
  background-color: rgba(255, 255, 255, 0.08);
}

.contact-input .el-input__inner::placeholder,
.contact-input .el-textarea__inner::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.contact-btn {
  background: linear-gradient(90deg, rgba(0, 255, 231, 0.6), rgba(95, 114, 189, 0.6));
  border: none;
  padding: 12px 28px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  color: #ffffff;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
  box-shadow: 0 0 8px rgba(0, 255, 231, 0.2);
  margin-top: 10px;
}

.contact-btn:hover {
  background: linear-gradient(90deg, rgba(0, 255, 231, 0.7), rgba(95, 114, 189, 0.7));
  transform: translateY(-2px);
  box-shadow: 0 0 12px rgba(0, 255, 231, 0.25);
}

.contact-btn:active {
  transform: translateY(1px);
  box-shadow: 0 0 5px rgba(0, 255, 231, 0.15);
}

.floating-login {
  position: fixed;
  bottom: 2rem;
  right: 2rem;
  z-index: 10;
}

.floating-login button {
  padding: 0.8rem 1.5rem;
  box-shadow: 0 0 20px rgba(0, 217, 255, 0.5);
  background: linear-gradient(135deg, rgba(63, 135, 255, 0.8), rgba(0, 212, 255, 0.8));
  backdrop-filter: blur(5px);
}

.floating-login button:hover {
  box-shadow: 0 0 25px rgba(0, 217, 255, 0.7);
  transform: translateY(-3px);
}

.footer {
  background-color: rgba(5, 11, 23, 0.4);
  color: #b9b9b9;
  text-align: center;
  padding: 1.5rem;
  font-size: 0.9rem;
  backdrop-filter: blur(15px);
  border-top: 1px solid rgba(0, 255, 247, 0.1);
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
  background: rgba(0, 255, 231, 0.5);
  border-radius: 4px;
  backdrop-filter: blur(5px);
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(95, 114, 189, 0.7);
}

/* 响应式调整 */
@media (max-width: 768px) {
  .glow-text {
    font-size: 2.2rem;
  }
  .features-grid {
    grid-template-columns: 1fr;
  }
  .nav-bar {
    padding: 1rem;
  }
  .nav-links a {
    display: none;
  }
  .login-btn {
    min-width: auto;
  }
}
</style> 