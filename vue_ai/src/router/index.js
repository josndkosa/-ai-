// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import Welcome from '@/views/Welcome.vue'
import AiIndex from '@/views/AiIndex.vue'
import login from '@/views/login.vue'
import HotCourses from '@/views/HotCourses.vue'
import { isValidAuth, clearAuth } from '@/utils/auth'

// 作为主页下的子页面
import Interview from '@/views/Interview.vue'
import InterviewSim from '@/views/InterviewSim.vue'
import InterviewHistory from '@/views/InterviewHistory.vue'
import InterviewResult from '@/views/InterviewResult.vue'
import TopicTest from '@/views/TopicTest.vue'
import UserProfile from '@/views/UserProfile.vue'
import CodeEditor from '@/views/CodeEditor.vue'
import ResumeBuilder from '@/views/ResumeBuilder.vue'
import AiVirtualInterview from '@/views/AiVirtualInterview.vue'
import AdminPanel from '@/views/AdminPanel.vue'

// 定义严格认证路由列表，便于后续判断
const STRICT_AUTH_ROUTES = [
  '/interview-history-standalone',
  '/ai-interview-virtual'
];

const routes = [
  {
    path: '/',
    name: 'welcome',
    component: Welcome
  },
  {
    path: '/login',
    name: 'login',
    component: login
  },
  {
    path: '/ai-resume',
    name: 'ResumeBuilder',
    component: ResumeBuilder,
    meta: { requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'AdminPanel',
    component: AdminPanel,
    meta: { requiresAuth: false },
    // 管理面板的子路由
    children: [
      {
        path: '',
        name: 'AdminDefault',
        component: {
          template: '<div class="admin-welcome"><h2>欢迎使用管理功能</h2><p>请从左侧菜单选择功能</p></div>'
        }
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: {
          template: '<div><h2>用户管理</h2><p>用户管理功能正在开发中...</p></div>'
        }
      },
      {
        path: 'dict',
        name: 'AdminDict',
        component: {
          template: '<div><h2>字典管理</h2><p>字典管理功能正在开发中...</p></div>'
        }
      },
      {
        path: 'menu',
        name: 'AdminMenu',
        component: {
          template: '<div><h2>菜单管理</h2><p>菜单管理功能正在开发中...</p></div>'
        }
      },
      {
        path: 'role',
        name: 'AdminRole',
        component: {
          template: '<div><h2>角色管理</h2><p>角色管理功能正在开发中...</p></div>'
        }
      },
      // 捕获所有其他子路由
      {
        path: ':pathMatch(.*)*',
        name: 'AdminNotFound',
        component: {
          template: '<div><h2>功能开发中</h2><p>您访问的管理功能正在开发中...</p></div>'
        }
      }
    ]
  },
  {
    path: '/aiindex',
    name: 'AiIndex',
    component: AiIndex,
    meta: { requiresAuth: true },
    children: [
      {
        path: 'hot-courses',
        name: 'HotCourses',
        component: HotCourses,
        meta: { requiresAuth: true }
      },
      {
        path: 'my-collection',
        name: 'MyCollection',
        component: AiIndex,
        meta: { requiresAuth: true }
      },
      {
        path: 'online-courses',
        name: 'OnlineCourses',
        component: AiIndex,
        meta: { requiresAuth: true }
      },
      {
        path: 'interview',
        name: 'Interview',
        component: Interview,
        meta: { requiresAuth: true },
        children: [
          {
            path: 'result',
            name: 'InterviewResult',
            component: InterviewResult,
            meta: { requiresAuth: true, title: '面试结果' }
          }
        ]
      },
      {
        path: 'interview-sim',
        name: 'InterviewSim',
        component: InterviewSim,
        meta: { requiresAuth: true }
      },
      {
        path: 'interview-history',
        name: 'InterviewHistory',
        component: InterviewHistory,
        meta: { requiresAuth: true }
      },
      {
        path: 'topic-test',
        name: 'TopicTest',
        component: TopicTest,
        meta: { requiresAuth: true },
        props: (route) => ({
          chaptersId: route.query.chaptersId,
          type: route.query.type
        })
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: UserProfile,
        meta: { requiresAuth: true }
      },
      {
        path: 'code-editor',
        name: 'CodeEditor',
        component: CodeEditor,
        meta: { requiresAuth: true }
      }
    ]
  },
  {
    path: '/topic-test',
    redirect: to => {
      return { path: '/aiindex/topic-test', query: to.query };
    }
  },
  {
    path: '/job-list',
    redirect: to => {
      return { path: '/aiindex', query: { view: 'job-list' } };
    }
  },
  {
    path: '/interview-history-standalone',
    name: 'InterviewHistoryStandalone',
    component: InterviewHistory,
    meta: { requiresAuth: true, strictAuth: true },
    beforeEnter: (to, from, next) => {
      // 额外的路由级别验证
      if (!isValidAuth()) {
        console.error('直接拦截对严格认证路由的访问:', to.path);
        next('/login');
        return;
      }
      next();
    }
  },
  {
    path: '/ai-interview-virtual',
    name: 'AiVirtualInterview',
    component: AiVirtualInterview,
    meta: { requiresAuth: true, strictAuth: true },
    beforeEnter: (to, from, next) => {
      // 额外的路由级别验证
      if (!isValidAuth()) {
        console.error('直接拦截对严格认证路由的访问:', to.path);
        next('/login');
        return;
      }
      next();
    }
  },
  // 任何未匹配的路由都重定向到欢迎页
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 全局变量跟踪是否已经检查过认证
let hasCheckedAuth = false;

// 路由守卫
router.beforeEach((to, from, next) => {
  console.log('路由导航:', { from: from.path, to: to.path });
  
  // 强制每次导航重新检查认证状态
  const isAuthenticated = isValidAuth()
  hasCheckedAuth = true;
  
  // 欢迎页面不需要认证，任何人都可以访问
  if (to.path === '/') {
    next()
    return
  }
  
  // 登录页面处理逻辑
  if (to.path === '/login') {
    // 如果已经登录，重定向到首页
    if (isAuthenticated) {
      next('/aiindex/hot-courses')
    } else {
      next()
    }
    return
  }
  
  // 检查是否在严格认证路由列表中
  if (STRICT_AUTH_ROUTES.includes(to.path)) {
    console.log('严格认证路由拦截检查:', to.path);
    if (!isAuthenticated) {
      console.error('未授权访问严格认证路由，强制重定向到登录页');
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }
  }
  
  // 检查是否有strictAuth标记的路由，这些路由必须严格验证
  if (to.matched.some(record => record.meta.strictAuth)) {
    console.log('严格认证路由元数据检查:', to.path);
    if (!isAuthenticated) {
      console.error('未授权访问strictAuth路由，重定向到登录页');
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }
  }
  
  // 其他需要认证的页面
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!isAuthenticated) {
      next('/login')
    } else {
      next()
    }
    return
  }
  
  // 默认行为
  next()
})

// 路由后置钩子，在每次导航后检查是否应该访问当前页面
router.afterEach((to) => {
  // 如果是严格认证路由，导航完成后再次检查
  if (STRICT_AUTH_ROUTES.includes(to.path) || to.matched.some(record => record.meta.strictAuth)) {
    if (!isValidAuth()) {
      console.error('导航后检测到未授权访问，强制重定向');
      router.push('/login');
    }
  }
});

export default router
