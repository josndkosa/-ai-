// main.js
import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import router from './router'
import 'core-js/stable';
import DataVVue3 from '@kjgl77/datav-vue3'
import { isValidAuth } from '@/utils/auth'
// 引入请求拦截器
import '@/utils/request'

// 添加全局认证检查，拦截任何未认证用户对受保护路由的访问
const originalPush = router.push;
router.push = function(location) {
  const isAuth = isValidAuth();
  const route = typeof location === 'string' ? { path: location } : location;
  
  // 检查是否访问需要严格认证的路径
  if (route.path && (
      route.path === '/interview-history-standalone' || 
      route.path === '/ai-interview-virtual'
    ) && !isAuth) {
    console.warn('拦截未认证用户访问受保护路由:', route.path);
    return originalPush.call(this, '/login');
  }
  
  return originalPush.call(this, location);
};

// 拦截直接URL访问 - 重写window.location.href的赋值操作
const originalLocationDescriptor = Object.getOwnPropertyDescriptor(window, 'location');
const newLocationProxy = new Proxy(window.location, {
  set(target, prop, value) {
    if (prop === 'href') {
      // 检查是否尝试直接访问受保护的路由
      if (typeof value === 'string' && (
          value.includes('/interview-history-standalone') || 
          value.includes('/ai-interview-virtual')
        )) {
        const isAuth = isValidAuth();
        if (!isAuth) {
          console.warn('拦截直接URL访问受保护路由:', value);
          target[prop] = '/login';
          return true;
        }
      }
    }
    target[prop] = value;
    return true;
  }
});

try {
  Object.defineProperty(window, 'location', {
    get() { return newLocationProxy; },
    set(value) { originalLocationDescriptor.set.call(this, value); },
    configurable: true
  });
} catch (error) {
  console.error('无法重写window.location，降级使用标准认证检查', error);
}

const app = createApp(App)

app.use(ElementPlus)
app.use(router)  // 使用路由
app.use(DataVVue3)

// 全局错误处理
app.config.errorHandler = (err, vm, info) => {
  console.error('Vue全局错误:', err);
  if (err && err.message && (
      err.message.includes('authentication') || 
      err.message.includes('unauthorized') ||
      err.message.includes('auth')
    )) {
    router.push('/login');
  }
};

app.mount('#app')