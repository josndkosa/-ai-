<template>
  <div class="ai-theme">
  <el-container class="app-container ai-glass-card">
    <el-skeleton v-if="loading" :rows="6" animated style="margin: 40px;" />
    <template v-else>
  <el-container class="app-container">
        <el-header class="main-header ai-glass-card">
      <div class="header-left">
            <img src="/favicon.ico" alt="网站Logo" class="logo-img ai-glow" />
            <h2 class="site-title ai-glow-text">AI 教育平台</h2>
      </div>

      <div class="header-right">
            <el-avatar :size="40" :src="userAvatar" class="ai-glow" />
        <el-dropdown>
              <span class="el-dropdown-link ai-glow-text">
            {{ userName }} <i class="el-icon-arrow-down el-icon--right"></i>
          </span>
          <template #dropdown>
                <el-dropdown-menu class="ai-glass-card">
              <el-dropdown-item @click="goToProfile">个人主页</el-dropdown-item>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-container class="main-container">
          <el-aside class="main-sidebar ai-sidebar">
            <h3 class="ai-glow-text">功能栏</h3>
            <el-skeleton v-if="loading" :rows="6" animated style="margin: 20px;" />
        <el-menu
              v-else
          :default-active="activeIndex"
          class="el-menu-vertical"
          @select="handleSelect">
          
              <el-menu-item index="hot-courses">
            <el-icon><Document /></el-icon>
            <span>热门课程</span>
          </el-menu-item>

              <el-menu-item index="my-collection">
            <el-icon><Star /></el-icon>
            <span>我的收藏</span>
          </el-menu-item>

              <el-menu-item index="online-courses">
            <el-icon><VideoPlay /></el-icon>
            <span>在线课程</span>
          </el-menu-item>

              <el-menu-item index="interview">
            <el-icon><ChatLineRound /></el-icon>
            <span>面试中心</span>
          </el-menu-item>

              <el-menu-item index="interview-history" @click="openInterviewHistory">
            <el-icon><Histogram /></el-icon>
            <span>面试历史</span>
          </el-menu-item>

              <el-menu-item index="topic-test">
            <el-icon><Edit /></el-icon>
            <span>主题测试</span>
          </el-menu-item>

              <el-menu-item index="profile">
            <el-icon><User /></el-icon>
            <span>个人主页</span>
          </el-menu-item>

              <el-menu-item index="code-editor">
            <el-icon><Monitor /></el-icon>
            <span>代码编辑器</span>
          </el-menu-item>

              <el-menu-item index="job-list">
                <el-icon><Document /></el-icon>
                <span>招聘信息</span>
              </el-menu-item>

              <el-menu-item index="ai-resume">
                <el-icon><Edit /></el-icon>
                <span>AI简历制作</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

          <el-container class="content-container ai-glass-card">
        <el-main class="main-content ai-glass-card">
              <template v-if="isRouterView">
                <el-skeleton v-if="routerViewLoading || loading" :rows="4" animated style="margin: 40px;" />
                <router-view v-else />
              </template>
              <div v-else>
                <el-skeleton v-if="loading" :rows="8" animated style="margin: 40px;" />
                <div v-else>
                  <div v-if="isShowJobList">
                    <el-card class="job-list-card" style="border-radius: 16px; box-shadow: 0 4px 24px rgba(0,255,231,0.2); padding: 32px 24px; background: var(--ai-card-bg); border: 1px solid #4c5a7a;">
                      <h2 style="margin-bottom: 24px; font-size: 26px; font-weight: 600; color: #00ffe7; text-shadow: 0 0 16px #00ffe7;">招聘信息</h2>
                      
                      <!-- 加载动画 -->
                      <div v-if="jobLoading" class="job-loading-container">
                        <div class="ai-loading-spinner">
                          <div class="spinner-container">
                            <div class="spinner-circle"></div>
                            <div class="spinner-circle-outer"></div>
                          </div>
                          <div class="spinner-text">加载中...</div>
                        </div>
                      </div>
                      
                      <!-- 职位列表内容 -->
                      <div v-else>
                        <div style="margin-bottom: 24px; display: flex; gap: 16px; align-items: center; background: #232b3a; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,255,231,0.2); padding: 18px 20px;">
                        <el-input v-model="jobSearch.company" placeholder="公司" clearable style="width: 180px; border-radius: 8px;" @keyup.enter="handleJobSearch" />
                        <el-input v-model="jobSearch.jobName" placeholder="职位名称" clearable style="width: 180px; border-radius: 8px;" @keyup.enter="handleJobSearch" />
                        <el-input v-model="jobSearch.location" placeholder="地点" clearable style="width: 180px; border-radius: 8px;" @keyup.enter="handleJobSearch" />
                        <el-button type="primary" @click="handleJobSearch" style="border-radius: 8px;">查询</el-button>
                        <el-button @click="resetJobSearch" style="border-radius: 8px;">重置</el-button>
                      </div>
                        <div class="table-container" style="margin-bottom: 24px; padding: 16px; background: #1a1f2c; border-radius: 12px; box-shadow: 0 4px 16px rgba(0,255,231,0.15);">
                          <h3 style="margin-bottom: 16px; font-size: 20px; font-weight: 600; color: #00ffe7; text-shadow: 0 0 10px rgba(0,255,231,0.4);">职位列表</h3>
                          <el-table 
                            :data="pagedJobList" 
                            style="width: 100%; font-size: 16px; background-color: #181c24;" 
                            stripe 
                            border 
                            highlight-current-row 
                            row-class-name="job-table-row" 
                            class="job-listing-table" 
                            @row-click="showJobDetail"
                            :row-style="{cursor: 'pointer'}"
                          >
                            <el-table-column prop="company" label="公司" width="120" show-overflow-tooltip>
                              <template #header>
                                <span class="column-header">公司</span>
                              </template>
                            </el-table-column>
                            <el-table-column prop="jobName" label="职位名称" width="180" show-overflow-tooltip>
                              <template #header>
                                <span class="column-header">职位名称</span>
                              </template>
                            </el-table-column>
                            <el-table-column prop="salary" label="薪资" width="100" show-overflow-tooltip>
                              <template #header>
                                <span class="column-header">薪资</span>
                              </template>
                            </el-table-column>
                            <el-table-column prop="location" label="地点" width="100" show-overflow-tooltip>
                              <template #header>
                                <span class="column-header">地点</span>
                              </template>
                            </el-table-column>
                            <el-table-column prop="degree" label="学历" width="100" show-overflow-tooltip>
                              <template #header>
                                <span class="column-header">学历</span>
                              </template>
                            </el-table-column>
                            <el-table-column prop="experience" label="经验" width="100" show-overflow-tooltip>
                              <template #header>
                                <span class="column-header">经验</span>
                              </template>
                            </el-table-column>
                            <el-table-column prop="skills" label="技能要求" width="180" show-overflow-tooltip>
                              <template #header>
                                <span class="column-header">技能要求</span>
                              </template>
                            </el-table-column>
                        <el-table-column prop="jobDesc" label="职位描述" width="400">
                              <template #header>
                                <span class="column-header">职位描述</span>
                              </template>
                          <template #default="scope">
                                <div style="white-space: pre-line; max-height: 120px; overflow-y: auto; background: #232b3a; border-radius: 6px; padding: 12px 14px; font-size: 15px; line-height: 1.7; color: #e6faff; border: 1px solid #4c5a7a; box-shadow: 0 0 10px rgba(0,255,231,0.1);">{{ scope.row.jobDesc }}</div>
                          </template>
                        </el-table-column>
                        <el-table-column prop="url" label="链接" width="100">
                              <template #header>
                                <span class="column-header">链接</span>
                              </template>
                          <template #default="scope">
                                <a :href="scope.row.url" target="_blank" style="color: #00ffe7; text-decoration: underline; font-weight: bold; text-shadow: 0 0 5px rgba(0,255,231,0.5);">查看</a>
                          </template>
                        </el-table-column>
                      </el-table>
                        </div>
                        <div style="margin-top: 24px; text-align: center; padding: 16px; background: #1a1f2c; border-radius: 12px; box-shadow: 0 4px 16px rgba(0,255,231,0.15);">
                        <el-pagination
                          v-model:current-page="jobPage.current"
                          v-model:page-size="jobPage.size"
                          :total="filteredJobList.length"
                          :page-sizes="[10, 20, 50, 100]"
                          layout="total, sizes, prev, pager, next, jumper"
                          @size-change="handleJobPageSizeChange"
                          @current-change="handleJobPageChange"
                            background
                            class="ai-pagination"
                        />
                      </div>
                      </div>
                      
                    <JobDetail
                      v-model="jobDetailVisible"
                      :job="currentJob"
                      :is-favorite="currentJob ? isFavorite(currentJob.id) : false"
                      @apply="handleApply"
                      @favorite="toggleFavorite"
                        class="job-detail-popup"
                    />
                    </el-card>
                  </div>
          <div v-else>
            <div v-if="!currentComponent">
              <div v-if="!selectedCourse">
                <div v-if="showAnnouncement" class="announcement-container">
                  <el-alert
                    v-for="announcement in announcements"
                    :key="announcement.id"
                    :title="announcement.title"
                    :type="announcement.type"
                    :closable="true"
                    show-icon
                    @close="closeAnnouncement(announcement.id)"
                    class="announcement-item"
                  >
                    <template #default>
                      <div class="announcement-content">
                        <span>{{ announcement.content }}</span>
                        <span class="announcement-date">{{ announcement.date }}</span>
                      </div>
                    </template>
                  </el-alert>
                </div>

                <div class="course-content">
                  <div class="course-header">
                    <div class="course-header-top">
                      <h2 v-if="isCollectView">我的收藏</h2>
                      <h2 v-else>热门课程</h2>
                      
                      <div class="search-container">
                        <el-input
                          placeholder="搜索课程或章节"
                          v-model="searchText"
                          @keyup.enter="handleSearch"
                          clearable
                          @clear="resetSearch"
                        >
                          <template #prefix>
                            <el-icon><Search /></el-icon>
                          </template>
                        </el-input>
                        <el-button type="primary" @click="handleSearch" :disabled="!searchText">搜索</el-button>
                        <el-button @click="resetSearch" :disabled="!isSearchActive">重置</el-button>
                      </div>
                    </div>

                    <div class="course-filters">
                      <el-select v-model="selectedCategory" placeholder="课程分类" clearable @change="filterCourses">
                        <el-option
                          v-for="category in categories"
                          :key="category.value"
                          :label="category.label"
                          :value="category.value"
                        />
                      </el-select>
                    </div>
                  </div>

                  <div class="course-grid">
                    <el-card 
                              v-for="(course, index) in pagedCourses" 
                      :key="course.courseId"
                      class="course-card ai-glass-card"
                      :style="{'--i': index % 10}"
                      shadow="hover"
                    >
                      <div class="course-card-content">
                      <div class="course-image">
                        <el-image 
                          :src="course.photo || 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'"
                          fit="cover"
                                  lazy
                        >
                          <template #error>
                            <div class="image-slot">
                              <el-icon><picture-filled /></el-icon>
                            </div>
                          </template>
                        </el-image>
                        <div class="course-category" v-if="course.category">
                          <el-tag :type="getCategoryType(course.category)">{{ getCategoryLabel(course.category) }}</el-tag>
                        </div>
                      </div>
                      
                      <div class="course-info">
                        <h3 class="course-title ai-glow-text">{{ course.bookName }}</h3>
                        
                        <div class="course-meta">
                          <span class="author">作者：{{ course.author }}</span>
                          <span class="date">出版日期：{{ formatDate(course.publicationDate) }}</span>
                          <span class="publisher">出版社：{{ course.publisher }}</span>
                        </div>
                        
                        <div class="course-description">
                          {{ truncateText(course.description, 100) }}
                        </div>
                        
                        <div class="course-actions">
                          <el-button 
                            type="primary" 
                            size="small" 
                            @click="startLearning(course)"
                          >
                            开始学习
                          </el-button>
                          <el-button 
                            :type="isCollected(course.id) ? 'danger' : 'primary'"
                            size="small" 
                            @click.stop="toggleCollect(course)"
                          >
                            {{ isCollected(course.id) ? '取消收藏' : '收藏' }}
                          </el-button>
                          </div>
                        </div>
                      </div>
                    </el-card>
                  </div>
                  
                  <div class="pagination-container">
                    <el-pagination
                      v-model:current-page="currentPage"
                      v-model:page-size="pageSize"
                      :page-sizes="[8, 16, 24, 32]"
                      :total="totalCourses"
                      layout="total, sizes, prev, pager, next, jumper"
                      @size-change="handleSizeChange"
                      @current-change="handleCurrentChange"
                    />
                  </div>
                </div>
              </div>
              <div v-if="selectedCourse">
                <div class="chapter-header">
                  <el-page-header @back="returnToCourseList" :content="selectedCourse.bookName" />
                </div>
                
                <div class="chapter-container">
                  <el-row :gutter="20">
                    <el-col :span="6" v-for="(chapter, index) in chapters" :key="chapter.bookId">
                      <el-card 
                        class="chapter-card ai-glass-card" 
                        :class="{ 'active': selectedChapter && selectedChapter.id === chapter.id }"
                        shadow="hover"
                        @click="showChapterContent(chapter)"
                      >
                        <div class="chapter-card-content">
                          <div class="chapter-number">第 {{ chapter.chapterNumber || index + 1 }} 章</div>
                          <div class="chapter-description" v-if="chapter.chapters && chapter.chapters !== '第' + (chapter.chapterNumber || index + 1) + '章'">{{ chapter.chapters }}</div>
                          <div class="chapter-progress">
                            <el-progress :percentage="chapter.progress || 30" status="success" />
                          </div>
                        </div>
                      </el-card>
                    </el-col>
                  </el-row>
                </div>

                <el-dialog
                  v-model="showChapterDialog"
                  :title="selectedChapter?.chapters"
                  width="85%"
                  class="chapter-dialog ai-glass-card"
                  :before-close="handleCloseChapter"
                  top="5vh"
                  fullscreen
                >
                  <div class="chapter-content-container">
                    <div class="chapter-sidebar">
                      <div class="chapter-nav">
                        <h3>章节导航</h3>
                        <el-menu
                          :default-active="activeSection"
                          class="chapter-menu"
                        >
                          <el-menu-item 
                            v-for="(section, index) in chapterSections" 
                            :key="index"
                            :index="String(index)"
                            @click="scrollToSection(section.id)"
                          >
                            {{ section.title }}
                          </el-menu-item>
                        </el-menu>
                      </div>
                      
                      <div class="chapter-tools">
                        <h3>阅读设置</h3>
                        <div class="tools-group">
                          <el-button type="primary" @click="toggleNightMode" class="tool-button">
                            <el-icon><Moon v-if="isNightMode" /><Sunny v-else /></el-icon>
                            {{ isNightMode ? '日间模式' : '夜间模式' }}
                          </el-button>
                          
                          <div class="font-size-control">
                            <span class="size-label">字体大小</span>
                            <div class="size-buttons">
                              <el-button type="primary" @click="adjustFontSize('decrease')" :disabled="baseFontSize <= 12" class="tool-button">
                                <el-icon><ZoomOut /></el-icon>
                              </el-button>
                              <span class="current-size">{{ baseFontSize }}px</span>
                              <el-button type="primary" @click="adjustFontSize('increase')" :disabled="baseFontSize >= 24" class="tool-button">
                                <el-icon><ZoomIn /></el-icon>
                              </el-button>
                            </div>
                          </div>
                          
                          <el-button type="primary" @click="goToTopicTest(selectedChapter)" class="practice-button">
                            <el-icon><Edit /></el-icon>开始练习
                          </el-button>
                        </div>
                      </div>
                    </div>

                    <div class="chapter-main-content" :class="{ 'night-mode': isNightMode }">
                      <div class="content-header">
                        <h2>{{ selectedChapter?.chapters }}</h2>
                        <div class="chapter-meta">
                          <span class="meta-item"><el-icon><Timer /></el-icon> 阅读时间：约 {{ estimatedReadingTime }} 分钟</span>
                          <span class="meta-item"><el-icon><Document /></el-icon> 字数：{{ wordCount }} 字</span>
                        </div>
                      </div>

                      <div 
                        ref="contentWrapper"
                        class="content-wrapper"
                        :style="{ fontSize: `${baseFontSize}px` }"
                      >
                        <div v-html="formattedContent" class="formatted-content"></div>
                      </div>

                      <div class="content-footer">
                        <div class="action-buttons">
                          <el-button @click="handleCloseChapter">
                            <el-icon><Close /></el-icon> 返回章节列表
                          </el-button>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-dialog>
              </div>
            </div>
            <component :is="currentComponent" v-else />
                  </div>
                </div>
          </div>
        </el-main>

        <el-aside class="chat-container">
          <div class="ai-chat-container">
            <div class="ai-chat-header">
              <div class="ai-icon"></div>
              <h2 class="ai-glow-text">AI 对话</h2>
              <div class="ai-chat-actions">
                <el-tooltip content="清空对话" placement="top">
                  <button class="ai-btn-glow" @click="clearChat">
                    <el-icon><Delete /></el-icon>
                  </button>
                </el-tooltip>
              </div>
                </div>
            
            <div class="ai-chat-messages" ref="chatMessages">
              <div v-for="message in visibleMessages" :key="message.id" class="ai-chat-bubble" :class="message.sender">
                <img v-if="message.sender==='ai'" src="/favicon.ico" class="ai-glow-avatar" alt="AI头像" />
                <img v-else :src="userAvatar" class="ai-glow-avatar" alt="用户头像" />
                <div class="message-content">
                  <div class="message-text" v-html="formatMessage(message.text)"></div>
                  <div class="message-time">{{ formatTime(message.timestamp) }}</div>
                </div>
              </div>
              
              <div v-if="isLoading" class="loading-message">
                <div class="typing-indicator">
                  <span></span>
                  <span></span>
                  <span></span>
            </div>
                AI 正在思考...
              </div>
              
              <el-button 
                v-if="Array.isArray(messages.value) && messages.value.length > visibleMessages.length" 
                @click="loadMoreMessages" 
                class="load-more-btn ai-btn-glow"
              >
                加载更多对话
              </el-button>
            </div>
            
            <div class="ai-chat-input-bar">
              <input 
                class="ai-input" 
                v-model="inputText" 
                placeholder="输入你的问题..." 
                :disabled="isLoading"
                @keyup.enter="sendMessage"
              />
              <button 
                class="ai-btn-glow" 
                @click="sendMessage" 
                :disabled="isLoading || !inputText.trim()"
              >
                <el-icon v-if="!isLoading"><Position /></el-icon>
                <span>{{ isLoading ? '发送中...' : '发送' }}</span>
              </button>
            </div>
          </div>
        </el-aside>
      </el-container>
    </el-container>
  </el-container>
    </template>
  </el-container>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, computed, watch, defineAsyncComponent } from 'vue';
import CodeEditor from "@/views/CodeEditor.vue";
import Interview from "@/views/Interview.vue";
import InterviewHistory from "@/views/InterviewHistory.vue";
import TopicTest from "@/views/TopicTest.vue";
import UserProfile from "@/views/UserProfile.vue";
import { ElMessageBox, ElMessage } from 'element-plus';
import { onUnmounted } from 'vue';
import { mountReactApp } from '@/ReactWrapper';
import { Moon, Sunny, ZoomIn, ZoomOut, Search, PictureFilled, Menu, Star, Edit, Close, ChatLineRound, Document, VideoPlay, Histogram, Timer, User, Monitor, Download, Delete, Position } from '@element-plus/icons-vue';
import { useRouter, useRoute } from 'vue-router';
import { getJobList } from '@/api/job';
import * as XLSX from 'xlsx';
import JobDetail from '@/components/JobDetail.vue';
import { BASE_URL } from '@/config/api'

const router = useRouter();
const route = useRoute();

const loading = ref(true);
// 设置默认激活的菜单项
const activeIndex = ref('hot-courses');
// 定义isRouterView变量
const isRouterView = ref(false);

// 根据当前路由路径设置激活的菜单项
const updateActiveIndex = () => {
  const path = route.path;
  console.log('当前路由路径:', path);
  
  if (path.includes('/aiindex/')) {
    // 从路径中提取子路由
    const subPath = path.split('/aiindex/')[1];
    console.log('子路由:', subPath);
    
    // 设置激活的菜单项
    if (subPath) {
      activeIndex.value = subPath.split('/')[0]; // 取第一段作为菜单项
    } else {
      activeIndex.value = 'hot-courses'; // 默认值
    }
  } else if (path === '/ai-resume') {
    activeIndex.value = 'ai-resume';
  } else if (path.includes('/job-list')) {
    activeIndex.value = 'job-list';
  }
  
  console.log('设置激活的菜单项:', activeIndex.value);
};

// 监听路由变化
watch(() => route.path, () => {
  updateActiveIndex();
}, { immediate: true });

// 监听完整的路由变化，包括查询参数
watch(() => route.fullPath, (newPath) => {
  console.log('路由完整路径变化:', newPath);
  
  // 检查是否是主题测试页面
  if (newPath.includes('/aiindex/topic-test')) {
    console.log('检测到主题测试路径，启用路由视图');
    isRouterView.value = true;
    activeIndex.value = 'topic-test';
  }
}, { immediate: true });

onMounted(async () => {
  loading.value = true;
  updateActiveIndex(); // 初始化激活的菜单项

  try {
    // 检查用户是否登录
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    const storedUsername = localStorage.getItem('username');
    
    if (!token || !userId) {
      // 未登录，清除可能存在的残留信息并强制重定向
      localStorage.removeItem('token');
      localStorage.removeItem('userId');
      localStorage.removeItem('username');
      localStorage.removeItem('rememberedUsername');
      localStorage.removeItem('rememberedPassword');
      
      // 使用window.location强制跳转
      window.location.href = '/login';
      loading.value = false;
      return; // 立即终止后续代码执行
    }
    
    // 如果有存储的用户名，先显示它
    if (storedUsername) {
      userName.value = storedUsername;
    }

    // 同时获取用户信息和课程列表
    const [userInfoRes, coursesRes] = await Promise.all([
      fetch(`${BASE_URL}/api/userinfo/${userId}`, { headers: { token } }),
      fetch(`${BASE_URL}/api/course/all`, { headers: { token } })
    ]);

    // 解析用户信息
    if (!userInfoRes.ok) {
      if (userInfoRes.status === 401 || userInfoRes.status === 403) {
        // token失效，清除所有信息并重定向
        localStorage.removeItem('token');
        localStorage.removeItem('userId');
        localStorage.removeItem('username');
        localStorage.removeItem('rememberedUsername');
        localStorage.removeItem('rememberedPassword');
        router.replace('/login');
        throw new Error('登录已过期，请重新登录');
      }
      throw new Error('获取用户信息失败');
    }
    
    const userInfoData = await userInfoRes.json();
    if (userInfoData.code !== 0) {
      if (userInfoData.code === 401 || userInfoData.code === 403 || 
          userInfoData.msg?.includes('token') || userInfoData.msg?.includes('登录')) {
        // token失效，清除所有信息并重定向
        localStorage.removeItem('token');
        localStorage.removeItem('userId');
        localStorage.removeItem('username'); 
        localStorage.removeItem('rememberedUsername');
        localStorage.removeItem('rememberedPassword');
        router.replace('/login');
      }
      throw new Error(userInfoData.msg || '获取用户信息失败');
    }
    
    const userInfo = userInfoData.data[0];
    userAvatar.value = userInfo.avatarUrl || '/favicon.ico'; // 修正默认头像路径
    userName.value = userInfo.username || storedUsername || '用户';

    // 更新localStorage中的用户名（以防后端返回的用户名与本地存储不一致）
    if (userInfo.username && userInfo.username !== storedUsername) {
      localStorage.setItem('username', userInfo.username);
    }

    // 解析课程列表
    if (!coursesRes.ok) {
      if (coursesRes.status === 401 || coursesRes.status === 403) {
        // token失效，清除所有信息并重定向
        localStorage.removeItem('token');
        localStorage.removeItem('userId');
        localStorage.removeItem('username');
        localStorage.removeItem('rememberedUsername');
        localStorage.removeItem('rememberedPassword');
        router.replace('/login');
        throw new Error('登录已过期，请重新登录');
      }
      throw new Error('获取课程列表失败');
    }
    
    const dataCourses = await coursesRes.json();
    if (dataCourses.code === 0) {
      courses.value = dataCourses.data;
      originalCourses.value = [...dataCourses.data];
    } else {
      if (dataCourses.code === 401 || dataCourses.code === 403 || 
          dataCourses.msg?.includes('token') || dataCourses.msg?.includes('登录')) {
        // token失效，清除所有信息并重定向
        localStorage.removeItem('token');
        localStorage.removeItem('userId');
        localStorage.removeItem('username');
        localStorage.removeItem('rememberedUsername');
        localStorage.removeItem('rememberedPassword');
        router.replace('/login');
      }
      throw new Error(dataCourses.msg || '获取课程失败');
    }
  } catch (error) {
    console.error('页面初始化失败:', error);
    ElMessage.error(error.message || '获取数据失败，请重新登录');
    // 清除登录信息并强制重定向到登录页
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('username');
    localStorage.removeItem('rememberedUsername');
    localStorage.removeItem('rememberedPassword');
    
    // 使用window.location进行强制跳转，避免Vue路由可能的缓存问题
    window.location.href = '/login';
    return; // 防止继续执行后续代码
  } finally {
    loading.value = false;
  }
});

onUnmounted(() => {
  const container = document.getElementById('react-app');
  if (container) {
    container.innerHTML = '';
  }
});

const searchText = ref('');
const userAvatar = ref('/favicon.ico');
const userName = ref(localStorage.getItem('username') || '用户');

const handleSearch = () => {
  if (!searchText.value.trim()) {
    return;
  }
  
  const searchQuery = searchText.value.toLowerCase();
  const searchResults = courses.value.filter(course => 
    course.bookName?.toLowerCase().includes(searchQuery) ||
    course.description?.toLowerCase().includes(searchQuery) ||
    course.author?.toLowerCase().includes(searchQuery)
  );
  
  if (searchResults.length === 0) {
    ElMessage.info('未找到相关课程');
    return;
  }
  
  courses.value = searchResults;
};

const goToProfile = () => {
  router.push('/profile');
};

const logout = async () => {
  try {
    // 完全清除所有认证信息，包括记住密码的信息
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('username');
    localStorage.removeItem('rememberedUsername');
    localStorage.removeItem('rememberedPassword');
    
    ElMessage.success('已退出登录');
    // 直接导航到欢迎页而不是登录页
    await router.push('/');
  } catch (error) {
    console.error('退出登录失败:', error);
    ElMessage.error('退出登录失败');
  }
};

const truncateText = (text, maxLength) => {
  if (!text || text.length <= maxLength) return text;
  return `${text.slice(0, maxLength)}...`;
}

const inputText = ref('');
const messages = ref([]);
const isLoading = ref(false);
const chatMessages = ref(null);

const formatMessage = (text) => {
  if (typeof text !== 'string') {
    console.error('Text is not a string:', text);
    return '';
  }
  const formattedText = text.replace(/\\n/g, '<br>').replace(/\\t/g, '\t').replace(/\n/g, '<br>');
  console.log('Formatted Text:', formattedText);
  return formattedText;
}

const sendMessage = async () => {
  const msg = inputText.value.trim();

  if (!msg || isLoading.value) return;

  isLoading.value = true;

  const userMessage = {
    id: Date.now(),
    sender: 'user',
    text: msg,
    timestamp: new Date().toISOString()
  };
  messages.value.push(userMessage);
  inputText.value = '';

  try {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    if (!token && !userId) {
      throw new Error('未找到 token或用户id，请先登录。');
    }

    const response = await fetch(`${BASE_URL}/api/send-message`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'token': token,
        'userId': userId,
      },
      body: JSON.stringify({ userInput: msg })
    });

    if (!response.ok) {
      throw new Error('网络响应错误');
    }

    const data = await response.json();
    const fullResponse = data.data;

    if (typeof fullResponse !== 'string') {
      console.error('fullResponse 不是字符串:', fullResponse);
      isLoading.value = false;
      return;
    }

    const aiMessage = ref({
      id: Date.now() + 1,
      sender: 'ai',
      text: '',
      timestamp: new Date().toISOString()
    });
    messages.value.push(aiMessage.value);

    let index = 0;
    const animateScroll = () => {
      if (index < fullResponse.length) {
        aiMessage.value.text += fullResponse[index];
        index++;
        nextTick(() => {
          const container = chatMessages.value;
          if (container) {
            container.scrollTop = container.scrollHeight;
          }
        });
        setTimeout(animateScroll, 20);
      } else {
        isLoading.value = false;
        nextTick(() => {
          const container = chatMessages.value;
          if (container) {
            container.scrollTop = container.scrollHeight;
          }
        });
      }
    };

    animateScroll();
  } catch (error) {
    console.error('发送消息失败:', error);
    isLoading.value = false;
  }
};

const currentComponent = ref(null);
const showCodeEditor = () => {
  currentComponent.value = CodeEditor;
};

const courses = ref([]);
const chapters = ref([]);
const selectedCourse = ref(null);
const selectedChapter = ref(null);
const book_type = ref(null);

const isCollectView = ref(false);

const showCollectList = () => {
  currentComponent.value = null;
  selectedCourse.value = null;
  isCollectView.value = true;
  fetchCollectList();
};

const showCourses = () => {
  currentComponent.value = null;
  selectedCourse.value = null;
  isCollectView.value = false;
};

const isCollected = (bookId) => {
  return collectList.value.some(item => item.bookId === bookId);
};

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  return dateStr;
};

const toggleCollect = async (course) => {
  try {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    if (!token || !userId) {
      ElMessage.error('请先登录');
      return;
    }

    const isCurrentlyCollected = isCollected(course.id);

    if (isCurrentlyCollected) {
      const removeResponse = await fetch(`${BASE_URL}/api/collect/remove?userId=${userId}&bookId=${course.id}`, {
        method: 'POST',
        headers: {
          'token': token
        }
      });
      const removeData = await removeResponse.json();
      if (removeData.code === 0) {
        ElMessage.success('已取消收藏');
        collectList.value = collectList.value.filter(item => item.bookId !== course.id);
      } else {
        ElMessage.error('取消收藏失败');
      }
    } else {
      const addResponse = await fetch(`${BASE_URL}/api/collect/add?userId=${userId}&bookId=${course.id}`, {
        method: 'POST',
        headers: {
          'token': token
        }
      });
      const addData = await addResponse.json();
      if (addData.code === 0) {
        ElMessage.success('收藏成功');
        await fetchCollectList();
      } else {
        ElMessage.error('收藏失败');
      }
    }
  } catch (error) {
    console.error('收藏操作失败:', error);
    ElMessage.error('操作失败，请稍后重试');
  }
};

const fetchCollectList = async () => {
  try {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    if (!token || !userId) {
      return;
    }

    const response = await fetch(`${BASE_URL}/api/collect/list?userId=${userId}`, {
      headers: {
        'token': token
      }
    });
    const data = await response.json();
    if (data.code === 0) {
      collectList.value = data.data;
    }
  } catch (error) {
    console.error('获取收藏列表失败:', error);
  }
};

const collectList = ref([]);

onMounted(() => {
  fetchCollectList();
});

const showCourseChapters = async (course) => {
  selectedCourse.value = course;

  try {
    const token = localStorage.getItem('token');
    const bookId = selectedCourse.value.id;

    // 直接使用字符串拼接构造URL
    const baseUrlPrefix = BASE_URL || window.location.origin;
    const urlString = `${baseUrlPrefix}/api/course/chapter?courseId=${bookId}`;

    const responseChapters = await fetch(urlString, {
      headers: {
        'token': token
      }
    });
    const dataChapters = await responseChapters.json();
    if (dataChapters.code === 0) {
      chapters.value = dataChapters.data;
      console.log(333, chapters.value);
    } else {
      console.error('获取章节信息失败:', dataChapters.msg);
    }
  } catch (error) {
    console.error('获取章节信息失败:', error);
  }
};

const showChapterDialog = ref(false);

const returnToCourseList = () => {
  selectedCourse.value = null;
  selectedChapter.value = null;
};

const showChapterContent = (chapter) => {
  console.log('Clicked Chapter:', chapter);
  if (chapter && chapter.body) {
    selectedChapter.value = {
      ...chapter,
      points: chapter.body.split('* ').filter(Boolean),
    };
    showChapterDialog.value = true;
    console.log('Selected Chapter:', selectedChapter.value.body);
  } else {
    console.error('Invalid chapter:', chapter);
  }
};

const handleCloseChapter = () => {
  showChapterDialog.value = false;
  selectedChapter.value = null;
};

const handleContextMenu = (event) => {
  const selectedText = window.getSelection().toString();
  console.log('选中的文本:', selectedText);
  inputText.value = selectedText;
  sendMessage()
  inputText.value = '';
};

const goToTopicTest = (chapter, event) => {
  if (event) {
    event.stopPropagation();
  }
  
  console.log('开始练习，章节信息:', chapter);
  
  // 使用window.location.href强制页面完全刷新
  const baseUrl = window.location.origin;
  window.location.href = `${baseUrl}/aiindex/topic-test?chaptersId=${chapter.id}&type=1`;
};

const showAiCheck = async (event, course) => {
  event.stopPropagation();
  try {
    const bookInfo = `请帮我生成这本书的练习题：\n书名：${course.bookName}\n作者：${course.author}\n出版社：${course.publisher}\n简介：${course.description}`;
    inputText.value = bookInfo;
    await sendMessage();
  } catch (error) {
    console.error('AI真题检验失败:', error);
    ElMessage.error('AI真题检验失败，请稍后重试');
  }
};

const categories = [
  { label: '编程语言', value: 'programming' },
  { label: '数据结构', value: 'data-structure' },
  { label: '算法', value: 'algorithm' },
  { label: '人工智能', value: 'ai' },
  { label: '数据库', value: 'database' }
];

const selectedCategory = ref('');
const currentPage = ref(1);
const pageSize = ref(8);
const totalCourses = ref(0);

const pagedCourses = computed(() => {
  let result = isCollectView.value ? collectList.value : courses.value;
  if (selectedCategory.value) {
    result = result.filter(course => course.category === selectedCategory.value);
  }
  totalCourses.value = result.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return result.slice(start, end);
});

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1;
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
};

const startLearning = (course) => {
  showCourseChapters(course);
};

const isNightMode = ref(false);
const baseFontSize = ref(16);
const activeSection = ref('0');
const contentWrapper = ref(null);

const formattedContent = computed(() => {
  if (!selectedChapter.value?.body) return '';
  
  const paragraphs = selectedChapter.value.body.split('\n').filter(p => p.trim());
  return paragraphs.map((p, index) => {
    if (p.startsWith('#')) {
      const level = p.match(/^#+/)[0].length;
      const title = p.replace(/^#+\s*/, '');
      return `<h${level} id="section-${index}" class="content-heading">${title}</h${level}>`;
    }
    if (p.startsWith('*')) {
      return `<li id="section-${index}" class="content-list-item">${p.replace(/^\*\s*/, '')}</li>`;
    }
    if (p.startsWith('- ')) {
      return `<li id="section-${index}" class="content-list-item dash">${p.replace(/^-\s*/, '')}</li>`;
    }
    if (p.startsWith('```')) {
      const codeContent = p.replace(/^```/, '').replace(/```$/, '');
      return `<pre id="section-${index}" class="code-block"><code>${codeContent}</code></pre>`;
    }
    return `<p id="section-${index}" class="content-paragraph">${p}</p>`;
  }).join('');
});

const chapterSections = computed(() => {
  if (!selectedChapter.value?.body) return [];
  
  return selectedChapter.value.body
    .split('\n')
    .filter(p => p.trim())
    .map((p, index) => ({
      id: `section-${index}`,
      title: p.replace(/^#+\s*/, '').substring(0, 20) + '...',
    }));
});

const estimatedReadingTime = computed(() => {
  if (!selectedChapter.value?.body) return 0;
  const words = selectedChapter.value.body.length;
  return Math.ceil(words / 500);
});

const wordCount = computed(() => {
  if (!selectedChapter.value?.body) return 0;
  return selectedChapter.value.body.length;
});

const toggleNightMode = () => {
  isNightMode.value = !isNightMode.value;
};

const adjustFontSize = (action) => {
  if (action === 'increase' && baseFontSize.value < 24) {
    baseFontSize.value += 2;
  } else if (action === 'decrease' && baseFontSize.value > 12) {
    baseFontSize.value -= 2;
  }
};

const scrollToSection = (sectionId) => {
  const element = document.getElementById(sectionId);
  if (element) {
    element.scrollIntoView({ behavior: 'smooth' });
  }
};

let scrollTimeout;
const handleScroll = () => {
  if (scrollTimeout) {
    clearTimeout(scrollTimeout);
  }
  
  scrollTimeout = setTimeout(() => {
    const sections = chapterSections.value;
    for (let i = sections.length - 1; i >= 0; i--) {
      const element = document.getElementById(sections[i].id);
      if (element && element.getBoundingClientRect().top <= 100) {
        activeSection.value = String(i);
        break;
      }
    }
  }, 100);
};

onMounted(() => {
  if (contentWrapper.value) {
    contentWrapper.value.addEventListener('scroll', handleScroll);
  }
});

const getCategoryType = (category) => {
  const types = {
    'programming': 'primary',
    'data-structure': 'success',
    'algorithm': 'warning',
    'ai': 'danger',
    'database': 'info'
  };
  return types[category] || 'info';
};

const getCategoryLabel = (category) => {
  const labels = {
    'programming': '编程语言',
    'data-structure': '数据结构',
    'algorithm': '算法',
    'ai': '人工智能',
    'database': '数据库'
  };
  return labels[category] || category;
};

const originalCourses = ref([]);
const isSearchActive = ref(false);

const resetSearch = () => {
  searchText.value = '';
  courses.value = [...originalCourses.value];
  isSearchActive.value = false;
  ElMessage.success('已重置课程列表');
};

const showAnnouncement = ref(true);
const announcements = ref([
  {
    id: 1,
    type: 'success',
    title: '新功能上线',
    content: '🎉 AI助手功能全新升级，支持更多智能对话场景！',
    date: '2026-03-20'
  },
  {
    id: 2,
    type: 'info',
    title: '系统维护通知',
    content: '系统将于本周六凌晨2点进行例行维护，预计持续2小时',
    date: '2026-03-21'
  }
]);

const closeAnnouncement = (id) => {
  announcements.value = announcements.value.filter(item => item.id !== id);
  if (announcements.value.length === 0) {
    showAnnouncement.value = false;
  }
};

// 添加更新用户信息的函数
const updateUserInfo = async () => {
  try {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    
    if (!token || !userId) {
      return;
    }

    const response = await fetch(`${BASE_URL}/api/userinfo/${userId}`, {
      headers: { token }
    });

    if (!response.ok) {
      throw new Error('网络响应错误');
    }

    const data = await response.json();
    if (data.code === 0) {
      const userInfo = data.data[0];
      userAvatar.value = userInfo.avatarUrl || '/public/favicon.ico';
      userName.value = userInfo.username || '用户';
    } else {
      throw new Error(data.msg || '获取用户信息失败');
    }
  } catch (error) {
    console.error('更新用户信息失败:', error);
  }
};

const showInterview = () => {
  router.push('/interview')
}

const isShowJobList = ref(false);
const jobList = ref([]);
const jobPage = ref({
  current: 1,
  size: 10
});

const jobDetailVisible = ref(false);
const currentJob = ref(null);
const favoriteJobs = ref([]);
const jobLoading = ref(false); // 添加招聘信息加载状态

const jobSearch = ref({
  company: '',
  jobName: '',
  location: '',
  salaryRange: '',
  experience: '',
  sortBy: ''
});

const filteredJobList = computed(() => {
  let arr = jobList.value;
  
  // 基础筛选
  if (jobSearch.value.company) {
    arr = arr.filter(j => j.company && j.company.includes(jobSearch.value.company));
  }
  if (jobSearch.value.jobName) {
    arr = arr.filter(j => j.jobName && j.jobName.includes(jobSearch.value.jobName));
  }
  if (jobSearch.value.location) {
    arr = arr.filter(j => j.location && j.location.includes(jobSearch.value.location));
  }
  
  // 薪资范围筛选
  if (jobSearch.value.salaryRange) {
    const [min, max] = jobSearch.value.salaryRange.split('-').map(s => parseInt(s));
    arr = arr.filter(j => {
      const salary = parseInt(j.salary);
      return salary >= min && (!max || salary <= max);
    });
  }
  
  // 工作经验筛选
  if (jobSearch.value.experience) {
    arr = arr.filter(j => j.experience === jobSearch.value.experience);
  }
  
  // 排序
  if (jobSearch.value.sortBy) {
    arr.sort((a, b) => {
      switch (jobSearch.value.sortBy) {
        case 'salary-desc':
          return parseInt(b.salary) - parseInt(a.salary);
        case 'salary-asc':
          return parseInt(a.salary) - parseInt(b.salary);
        case 'date-desc':
          return new Date(b.createTime) - new Date(a.createTime);
        default:
          return 0;
      }
    });
  }
  
  return arr;
});

const pagedJobList = computed(() => {
  const start = (jobPage.value.current - 1) * jobPage.value.size;
  return filteredJobList.value.slice(start, start + jobPage.value.size);
});

function handleJobSearch() {
  jobPage.value.current = 1;
}
function resetJobSearch() {
  jobSearch.value.company = '';
  jobSearch.value.jobName = '';
  jobSearch.value.location = '';
  jobPage.value.current = 1;
}
function handleJobPageSizeChange(size) {
  jobPage.value.size = size;
  jobPage.value.current = 1;
}
function handleJobPageChange(page) {
  jobPage.value.current = page;
}

const handleSelect = (index) => {
  console.log('handleSelect被调用，index:', index);
  activeIndex.value = index;
  
  // 清除旧的组件和状态
  isShowJobList.value = false;
  
  // 根据路径处理不同的导航逻辑
  switch (index) {
    case 'job-list':
    isShowJobList.value = true;
    fetchJobList();
    isRouterView.value = false;
      break;
    
    case 'ai-resume':
    isRouterView.value = true;
      router.push('/ai-resume');
      break;
      
    case 'topic-test':
      console.log('导航到主题测试页面');
      isRouterView.value = true;
      router.push('/aiindex/topic-test');
      break;
      
    case 'interview':
    case 'interview-history':
    case 'profile':
    case 'code-editor':
      isRouterView.value = true;
      router.push(`/aiindex/${index}`);
      break;
      
    case 'hot-courses':
      isRouterView.value = false;
          showHotCourses();
      // 更新URL路径，但不重新加载页面
      router.replace('/aiindex/hot-courses', () => {}, () => {});
          break;
      
    case 'my-collection':
      isRouterView.value = false;
          showMyCollection();
      // 更新URL路径，但不重新加载页面
      router.replace('/aiindex/my-collection', () => {}, () => {});
          break;
      
    case 'online-courses':
      isRouterView.value = false;
          showOnlineCourses();
      // 更新URL路径，但不重新加载页面
      router.replace('/aiindex/online-courses', () => {}, () => {});
          break;
      
        default:
          isRouterView.value = true;
      router.push(`/aiindex/${index}`);
          break;
  }
};

// 添加路由监听
watch(() => route.query.view, (newView) => {
  if (newView) {
    switch (newView) {
      case 'hot-courses':
        showHotCourses();
        break;
      case 'my-collection':
        showMyCollection();
        break;
      case 'online-courses':
        showOnlineCourses();
        break;
    }
  }
}, { immediate: true });

// 修改showHotCourses函数
const showHotCourses = () => {
  currentComponent.value = null;
  selectedCourse.value = null;
  isCollectView.value = false;
};

// 修改showMyCollection函数
const showMyCollection = () => {
  currentComponent.value = null;
  selectedCourse.value = null;
  isCollectView.value = true;
  fetchCollectList();
};

// 修改showOnlineCourses函数
const showOnlineCourses = () => {
  currentComponent.value = null;
  selectedCourse.value = null;
  isCollectView.value = false;
};

const filterCourses = () => {
  if (!selectedCategory.value) {
    courses.value = [...originalCourses.value]
  } else {
    courses.value = originalCourses.value.filter(course => course.category === selectedCategory.value)
  }
}

async function fetchJobList() {
  jobLoading.value = true; // 开始加载，显示加载动画
  
  try {
    const res = await getJobList();
    if (Array.isArray(res)) {
      jobList.value = res;
    } else if (res && Array.isArray(res.data)) {
      jobList.value = res.data;
    } else {
      jobList.value = [];
    }
  } catch (e) {
    jobList.value = [];
    console.error('fetchJobList error:', e);
    ElMessage.error('获取招聘信息失败，请稍后重试');
  } finally {
    // 无论成功还是失败，延迟一点时间再关闭加载动画，以避免闪烁
    setTimeout(() => {
      jobLoading.value = false; // 加载完成，隐藏加载动画
    }, 500);
  }
}

const isFavorite = (jobId) => {
  return favoriteJobs.value.includes(jobId);
};

const toggleFavorite = (job) => {
  const index = favoriteJobs.value.indexOf(job.id);
  if (index === -1) {
    favoriteJobs.value.push(job.id);
    ElMessage.success('收藏成功');
  } else {
    favoriteJobs.value.splice(index, 1);
    ElMessage.success('已取消收藏');
  }
};

const handleApply = (job) => {
  ElMessage({
    message: `已成功申请职位：${job.jobName}`,
    type: 'success',
    customClass: 'ai-message',
    duration: 3000
  });
};

const showJobDetail = (job) => {
  // 保存当前滚动位置
  const scrollPosition = window.scrollY;
  
  // 设置当前职位和显示弹窗
  currentJob.value = job;
  jobDetailVisible.value = true;
  
  // 使用nextTick确保DOM更新后执行
  nextTick(() => {
    // 恢复滚动位置
    window.scrollTo({
      top: scrollPosition,
      behavior: 'auto'
    });
    
    // 添加弹窗打开的类，用于样式调整
    document.body.classList.add('el-popup-parent--hidden');
  });
};

const exportToExcel = () => {
  const data = filteredJobList.value.map(job => ({
    公司: job.company,
    职位名称: job.jobName,
    薪资: job.salary,
    地点: job.location,
    学历: job.degree,
    经验: job.experience,
    技能要求: job.skills,
    职位描述: job.jobDesc
  }));

  const ws = XLSX.utils.json_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, '招聘信息');
  XLSX.writeFile(wb, '招聘信息.xlsx');
};

const visibleMessageCount = ref(20);
const visibleMessages = computed(() => {
  return Array.isArray(messages.value)
    ? messages.value.slice(-visibleMessageCount.value)
    : [];
});
function loadMoreMessages() {
  visibleMessageCount.value += 20;
}

const clearChat = () => {
  ElMessageBox.confirm('确定要清空所有对话记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    messages.value = [];
    visibleMessages.value = [];
    ElMessage.success('对话记录已清空');
  }).catch(() => {});
};

const formatTime = (timestamp) => {
  if (!timestamp) return '';
  const date = new Date(timestamp);
  const now = new Date();
  const diff = now - date;
  
  // 1分钟内
  if (diff < 60000) {
    return '刚刚';
  }
  // 1小时内
  if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`;
  }
  // 24小时内
  if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`;
  }
  // 超过24小时
  return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
};

const openInterviewHistory = () => {
  window.open('/interview-history-standalone',"_self")
}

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
  --ai-bg-gradient: linear-gradient(120deg, #181c24 0%, #232b3a 100%);
  --ai-card-bg: rgba(24, 28, 36, 0.88);
  --ai-card-blur: 22px;
  --ai-border-glow: 0 0 32px #00ffe7, 0 0 64px #5f72bd;
  --ai-btn-gradient: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  --ai-btn-shadow: 0 0 18px #00ffe7, 0 0 36px #5f72bd;
  --ai-font-glow: 0 0 16px #00ffe7;
  --ai-table-header-bg: #232b3a;
  --ai-table-row-hover: rgba(0,255,231,0.10);
  --ai-sidebar-bg: rgba(24, 28, 36, 0.96);
  --ai-sidebar-blur: 28px;
  --ai-sidebar-border: 3px solid #00ffe7;
  --ai-header-gradient: linear-gradient(90deg, #232b3a 0%, #00ffe7 100%);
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

/* Element Plus 主题覆盖 */
.el-card, .el-card__body,
.el-table, .el-table th, .el-table td, .el-table__header, .el-table__body,
.el-input__wrapper, .el-input__inner,
.el-pagination, .el-select-dropdown, .el-dropdown-menu,
.el-form-item, .el-form-item__content,
.el-select, .el-select__wrapper, .el-select-dropdown__item,
.el-dialog, .el-dialog__body, .el-dialog__header,
.el-message-box, .el-message-box__content {
  background: transparent !important;
  background-color: transparent !important;
  box-shadow: none !important;
  color: #e6faff !important;
}

.el-table th, .el-table td {
  color: #e6faff !important;
  background: transparent !important;
}

.el-input__wrapper, .el-input__inner {
  background: rgba(24,28,36,0.98) !important;
  border-radius: 14px !important;
  border: 2.5px solid #00ffe7 !important;
  box-shadow: 0 0 12px #00ffe7 !important;
  color: #00ffe7 !important;
  font-size: 18px !important;
}

.el-button, .el-button--primary, .el-button--default {
  background: var(--ai-btn-gradient) !important;
  color: #fff !important;
  border: none !important;
  box-shadow: var(--ai-btn-shadow) !important;
  border-radius: 16px !important;
  font-weight: bold !important;
  letter-spacing: 2px !important;
  transition: box-shadow 0.22s, transform 0.22s, filter 0.22s !important;
}

.el-button:hover, .el-button:focus {
  box-shadow: 0 0 48px #00ffe7, 0 0 96px #5f72bd !important;
  filter: brightness(1.18) !important;
}

.el-select-dropdown__item {
  color: #00ffe7 !important;
  background: rgba(24,28,36,0.98) !important;
}

.el-pagination {
  background: transparent !important;
  color: #00ffe7 !important;
}

.el-dialog, .el-dialog__body, .el-dialog__header {
  background: rgba(24,28,36,0.98) !important;
  color: #e6faff !important;
  border-radius: 18px !important;
  box-shadow: 0 0 32px #00ffe7cc !important;
}

/* 分页组件样式 */
.ai-pagination {
  --el-pagination-bg-color: #232b3a;
  --el-pagination-text-color: #e6faff;
  --el-pagination-button-color: #e6faff;
  --el-pagination-button-bg-color: #232b3a;
  --el-pagination-button-disabled-color: #606266;
  --el-pagination-button-disabled-bg-color: #181c24;
  --el-pagination-hover-color: #00ffe7;
}

.ai-pagination :deep(.el-pagination__total) {
  color: #e6faff;
}

.ai-pagination :deep(.el-pagination__sizes) {
  margin-right: 16px;
}

.ai-pagination :deep(.el-select .el-input) {
  --el-select-input-color: #e6faff;
  --el-select-input-bg-color: #232b3a;
}

.ai-pagination :deep(.el-pager li) {
  background-color: #232b3a;
  color: #e6faff;
  border: 1px solid #4c5a7a;
  margin: 0 2px;
}

.ai-pagination :deep(.el-pager li.is-active) {
  background-color: #00ffe7;
  color: #181c24;
  font-weight: bold;
}

.ai-pagination :deep(.btn-prev),
.ai-pagination :deep(.btn-next) {
  background-color: #232b3a;
  color: #e6faff;
  border: 1px solid #4c5a7a;
}

.ai-pagination :deep(.el-pagination__jump) {
  color: #e6faff;
  margin-left: 16px;
}

.ai-pagination :deep(.el-input__inner) {
  background-color: #232b3a;
  color: #e6faff;
  border: 1px solid #4c5a7a;
}

/* 全局消息通知样式 */
:deep(.el-message) {
  background-color: #232b3a;
  border-color: #4c5a7a;
  box-shadow: 0 0 20px rgba(0, 255, 231, 0.3);
}

:deep(.el-message--success) {
  background-color: rgba(0, 255, 231, 0.1);
  border-color: #00ffe7;
}

:deep(.el-message--error) {
  background-color: rgba(245, 108, 108, 0.1);
  border-color: #f56c6c;
}

:deep(.el-message__content) {
  color: #e6faff;
}

:deep(.el-message__icon) {
  color: #00ffe7;
}

:deep(.el-message--success .el-message__icon) {
  color: #00ffe7;
}

:deep(.el-message--error .el-message__icon) {
  color: #f56c6c;
}

/* AI主题消息 */
:deep(.ai-message) {
  background: linear-gradient(90deg, rgba(0,255,231,0.05) 0%, rgba(0,255,231,0.2) 50%, rgba(0,255,231,0.05) 100%);
  border: 1px solid #00ffe7;
  box-shadow: 0 0 20px rgba(0, 255, 231, 0.3);
}

:deep(.ai-message .el-message__content) {
  color: #00ffe7;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.5);
}

/* 全局弹窗样式 */
:deep(.el-overlay) {
  overflow: hidden;
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 2000;
  background-color: rgba(0, 0, 0, 0.8);
  backdrop-filter: blur(5px);
}

:deep(.el-overlay-dialog) {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  overflow: auto;
  margin: 0;
  z-index: 2001;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 防止弹窗打开时页面滚动 */
body.el-popup-parent--hidden {
  overflow: hidden;
  padding-right: 8px; /* 滚动条宽度 */
}
</style>

<style scoped>
/* 页面特定样式 */
.ai-theme {
  background-color: #050b17;
  min-height: 100vh;
  width: 100%;
  color: #e6faff;
  margin: 0;
  padding: 0;
  overflow-x: hidden;
  background: var(--ai-bg-gradient);
  font-family: 'Orbitron', 'Fira Sans', 'Inter', 'Roboto', Arial, sans-serif;
}

.app-container,
.main-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.main-header {
  flex-shrink: 0;
  background: var(--ai-header-gradient);
  box-shadow: 0 4px 32px #00ffe7cc;
  border-bottom: 2.5px solid #00ffe7;
  border-radius: 0 0 24px 24px;
  padding: 0 36px;
  min-height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: sticky;
  top: 0;
  z-index: 10;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: row;
  min-height: 0;
  overflow: hidden;
  height: calc(100vh - 80px);
  margin: 0 16px;
}

.main-sidebar {
  flex-shrink: 0;
  height: 100%;
  overflow-y: auto;
  width: 240px !important;
  padding: 20px 0;
  margin-right: 16px;
  border-radius: 16px;
  transition: all 0.3s;
  background: var(--ai-sidebar-bg);
  backdrop-filter: blur(var(--ai-sidebar-blur));
  border-right: var(--ai-sidebar-border);
  box-shadow: 0 0 48px #00ffe7, 0 0 96px #5f72bd55;
  color: #00ffe7;
  position: relative;
  overflow: hidden;
}

.main-sidebar::before {
  content: '';
  position: absolute;
  inset: 0;
  border-right: 6px solid #00ffe7cc;
  border-radius: 0 24px 24px 0;
  opacity: 0.16;
  pointer-events: none;
}

.main-sidebar h3 {
  padding: 0 20px;
  margin-bottom: 20px;
}

.content-container {
  flex: 1;
  display: flex;
  flex-direction: row;
  min-width: 0;
  min-height: 0;
  border-radius: 16px;
  overflow: hidden;
  background: var(--ai-card-bg);
  backdrop-filter: blur(var(--ai-card-blur));
}

.main-content {
  padding: 24px;
  overflow-y: auto;
}

.main-content.ai-glass-card {
  flex: 1 1 0%;
  min-width: 0;
  min-height: 0;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  padding: 24px;
}

/* AI玻璃卡片 */
.ai-glass-card {
  background: var(--ai-card-bg);
  border-radius: 28px;
  box-shadow: 0 2px 12px #00ffe755 !important;
  backdrop-filter: blur(6px) !important;
  border: 2.5px solid rgba(0,255,255,0.22);
  border-image: linear-gradient(120deg, #00ffe7 10%, #5f72bd 90%) 1;
  padding: 44px 38px 32px 38px;
  position: relative;
  transition: box-shadow 0.35s, border-color 0.35s, transform 0.25s;
  overflow: hidden;
}

.ai-glass-card:hover {
  box-shadow: 0 0 64px #00ffe7, 0 0 128px #5f72bd;
  border-color: #00ffe7;
}

/* AI Glow Effects */
.ai-glow {
  box-shadow: var(--ai-btn-shadow);
  transition: all 0.3s;
}

.ai-glow:hover {
  box-shadow: var(--ai-border-glow);
}

.ai-glow-text {
  color: #00ffe7;
  text-shadow: var(--ai-font-glow);
  letter-spacing: 3px;
  font-family: 'Orbitron', 'Fira Sans', 'Inter', Arial, sans-serif;
  font-weight: 800;
  font-size: 1.3em;
}

/* 头部样式 */
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  box-shadow: var(--ai-btn-shadow);
  filter: drop-shadow(0 0 16px #00ffe7cc);
  border-radius: 50%;
  background: #232b3a;
  padding: 4px;
}

.site-title {
  font-size: 24px;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-left: auto;
}

.header-right .el-avatar {
  border: 2.5px solid #00ffe7;
  box-shadow: 0 0 24px #00ffe7cc;
  background: #232b3a;
}

.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 16px;
  transition: all 0.3s;
  background: rgba(0,255,231,0.1);
  box-shadow: 0 0 12px rgba(0,255,231,0.2);
}

.el-dropdown-link:hover {
  background: rgba(0,255,231,0.2);
  box-shadow: 0 0 18px rgba(0,255,231,0.4);
}

/* 菜单样式 */
.el-menu {
  border: none;
  background: transparent;
}

.el-menu-item {
  margin: 8px 12px;
  border-radius: 8px;
  height: 50px;
  line-height: 50px;
  color: #e6faff;
}

.el-menu-item:hover, .el-menu-item.is-active {
  background: rgba(0, 255, 231, 0.1);
  box-shadow: var(--ai-btn-shadow);
}

.el-menu-item i {
  color: var(--ai-primary);
}

/* 侧边栏菜单项样式 */
.ai-sidebar .el-menu-item {
  color: #e6faff;
  border-radius: 14px;
  margin: 12px 0;
  transition: background 0.22s, box-shadow 0.22s, filter 0.22s;
  position: relative;
  overflow: hidden;
  font-size: 19px;
  font-family: 'Orbitron', 'Fira Sans', 'Inter', Arial, sans-serif;
  letter-spacing: 1.5px;
}

.ai-sidebar .el-menu-item.is-active,
.ai-sidebar .el-menu-item:hover {
  background: rgba(0,255,231,0.22);
  box-shadow: 0 0 28px #00ffe7, 0 0 56px #5f72bd;
  color: #00ffe7;
  filter: brightness(1.25);
}

.ai-sidebar .el-menu-item::after {
  content: '';
  position: absolute;
  left: 0; top: 0; bottom: 0;
  width: 6px;
  background: linear-gradient(180deg, #00ffe7, #5f72bd);
  border-radius: 6px;
  opacity: 0.85;
  transition: opacity 0.3s;
  z-index: 2;
  pointer-events: none;
  display: none;
}

.ai-sidebar .el-menu-item.is-active::after,
.ai-sidebar .el-menu-item:hover::after {
  display: block;
}

/* 聊天区域样式 */
.chat-container {
  width: 450px !important;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
  height: 100%;
  overflow: hidden;
  padding: 20px;
  background: transparent;
}

.ai-chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
  height: calc(100vh - 120px);
  background: rgba(24,28,36,0.92);
  border-radius: 32px;
  box-shadow: 0 8px 48px #00ffe799, 0 0 0 2px #5f72bd33;
  padding: 28px;
  position: relative;
  overflow: hidden;
}

.ai-chat-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}

.ai-chat-header .ai-icon {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #00ffe7 0%, #5f72bd 100%);
  border-radius: 50%;
  box-shadow: 0 0 24px #00ffe7;
}

.ai-chat-header .ai-glow-text {
  font-size: 1.8rem;
  font-weight: 700;
  background: linear-gradient(90deg, #00ffe7 10%, #5f72bd 90%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  letter-spacing: 1px;
}

.ai-chat-messages {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 20px;
  margin: -16px;
  border-radius: 24px;
  background: rgba(24,28,36,0.5);
  margin-bottom: 16px;
  scrollbar-width: thin;
  scrollbar-color: #00ffe7 rgba(24,28,36,0.5);
}

.ai-chat-bubble {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  margin-bottom: 24px;
  padding: 18px;
  border-radius: 20px;
  transition: transform 0.2s, box-shadow 0.2s;
  position: relative;
  max-width: 92%;
  animation: bubbleAppear 0.3s ease-out forwards;
}

@keyframes bubbleAppear {
  from {
    opacity: 0;
    transform: scale(0.8) translateY(20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.ai-chat-bubble:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,255,231,0.2);
}

.ai-chat-bubble.user {
  margin-left: auto;
  background: rgba(0,255,231,0.15);
  border-left: 4px solid #00ffe7;
  box-shadow: 0 2px 10px rgba(0,255,231,0.15);
}

.ai-chat-bubble.ai {
  margin-right: auto;
  background: rgba(95,114,189,0.15);
  border-left: 4px solid #5f72bd;
  box-shadow: 0 2px 10px rgba(95,114,189,0.15);
}

.message-content {
  color: #e6faff;
  font-size: 1.1em;
  line-height: 1.5;
  white-space: pre-wrap;
}

.ai-chat-input-bar {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: rgba(24,28,36,0.98);
  border-radius: 20px;
  box-shadow: 0 -4px 32px rgba(0,0,0,0.1);
}

.ai-input {
  flex: 1;
  background: transparent;
  border: 2px solid #00ffe7;
  border-radius: 16px;
  padding: 12px 20px;
  color: #00ffe7;
  font-size: 1.1em;
  box-shadow: 0 0 12px #00ffe7;
  transition: box-shadow 0.2s, border-color 0.2s;
}

.ai-input:focus {
  box-shadow: 0 0 24px #00ffe7, 0 0 48px #5f72bd;
  border-color: #5f72bd;
  outline: none;
}

.ai-btn-glow {
  background: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  color: #fff;
  border: none;
  border-radius: 16px;
  padding: 12px 28px;
  font-size: 1.1em;
  font-weight: bold;
  box-shadow: 0 0 18px #00ffe7, 0 0 36px #5f72bd;
  cursor: pointer;
  transition: box-shadow 0.2s, transform 0.2s;
  animation: ai-btn-breath 2.5s infinite alternate;
}

@keyframes ai-btn-breath {
  0% { box-shadow: 0 0 18px #00ffe7, 0 0 36px #5f72bd; }
  100% { box-shadow: 0 0 48px #00ffe7, 0 0 96px #5f72bd; }
}

.ai-btn-glow:hover {
  box-shadow: 0 0 48px #00ffe7, 0 0 96px #5f72bd;
  transform: translateY(-2px) scale(1.04);
}

.ai-btn-glow:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.loading-message {
  text-align: center;
  color: #00ffe7;
  font-size: 1.1em;
  margin: 16px 0;
  padding: 12px;
  background: rgba(0,255,231,0.1);
  border-radius: 12px;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0% { opacity: 0.6; }
  50% { opacity: 1; }
  100% { opacity: 0.6; }
}

/* 打字指示器动画 */
.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 8px 16px;
  background: rgba(0,255,231,0.1);
  border-radius: 16px;
  margin: 8px 0;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background: #00ffe7;
  border-radius: 50%;
  display: inline-block;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-indicator span:nth-child(1) { animation-delay: 0s; }
.typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
.typing-indicator span:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-6px); }
}

.ai-glow-avatar {
  width: 36px !important;
  height: 36px !important;
  border-radius: 50% !important;
  box-shadow: 0 0 12px #00ffe7 !important;
  object-fit: cover !important;
  animation: avatarGlow 2s infinite !important;
}

@keyframes avatarGlow {
  0%, 100% { box-shadow: 0 0 12px #00ffe7; }
  50% { box-shadow: 0 0 24px #00ffe7, 0 0 48px #5f72bd; }
}

.load-more-btn {
  width: 100%;
  margin: 16px 0;
  background: transparent;
  border: 2px solid #00ffe7;
  color: #00ffe7;
  transition: all 0.3s;
}

.load-more-btn:hover {
  background: rgba(0,255,231,0.1);
  transform: translateY(-2px);
  box-shadow: 0 0 24px #00ffe7;
}

.message-time {
  font-size: 0.8em;
  color: rgba(230,250,255,0.6);
  margin-top: 4px;
}

.ai-chat-actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.ai-chat-actions .ai-btn-glow {
  padding: 8px;
  font-size: 1em;
  border-radius: 12px;
}

.message-text {
  color: #e6faff !important;
  text-shadow: 0 1px 4px rgba(0,0,0,0.7);
  font-size: 1.15em;
  line-height: 1.7;
  word-break: break-word;
  letter-spacing: 0.02em;
}

/* 课程卡片样式 */
.course-content {
  margin-top: 20px;
}

.course-header {
  margin-bottom: 20px;
}

.course-header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.course-filters {
  margin-bottom: 20px;
}

.course-grid {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 30px;
}

.course-card {
  border-radius: 15px;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
  margin-bottom: 16px;
  padding: 16px;
  width: 100%;
}

.course-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 0 25px rgba(0, 255, 231, 0.3);
}

.course-card-content {
  display: flex;
  flex-direction: row;
  height: 100%;
  gap: 16px;
}

.course-image {
  position: relative;
  width: 140px;
  height: 140px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 8px;
}

.course-info {
  display: flex;
  flex-direction: column;
  flex: 1;
  justify-content: space-between;
}

.course-title {
  margin-top: 0;
  margin-bottom: 8px;
  font-size: 1.2rem;
}

.course-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 8px;
  font-size: 0.85rem;
  color: #b9b9b9;
}

.course-description {
  margin-bottom: 12px;
  color: #e1e1e1;
  font-size: 0.9rem;
  line-height: 1.4;
  flex-grow: 1;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.course-actions {
  display: flex;
  justify-content: flex-start;
  gap: 10px;
  margin-top: auto;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

/* 响应式调整 */
@media (max-width: 900px) {
  .ai-glass-card, .ai-chat-container {
    padding: 18px 8px;
  }
  .main-sidebar {
    border-radius: 0 16px 16px 0;
}
  .main-header {
    border-radius: 0 0 12px 12px;
    padding: 0 12px;
  }
  .course-header-top {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  .search-container {
    width: 100%;
  }
}

/* 修改表格样式以适应深色主题 */
.job-listing-table {
  --el-table-border-color: #4c5a7a;
  --el-table-header-bg-color: #232b3a;
  --el-table-row-hover-bg-color: #2c3548;
  border: 1px solid #4c5a7a;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 0 20px rgba(0,255,231,0.1);
}

/* 表格外边框 */
.job-listing-table :deep(.el-table__inner-wrapper) {
  border: none;
}

/* 表格内边框 */
.job-listing-table :deep(.el-table__border-left-patch) {
  background-color: #232b3a;
}

.job-listing-table :deep(.el-table__border-right-patch) {
  background-color: #232b3a;
}

.job-listing-table :deep(th) {
  background-color: #232b3a;
  color: #00ffe7;
  font-weight: 600;
  padding: 12px 8px;
  font-size: 16px;
  border-bottom: 1px solid #4c5a7a;
  text-shadow: 0 0 8px rgba(0,255,231,0.4);
  letter-spacing: 1px;
}

.job-listing-table :deep(th .cell) {
  color: #00ffe7;
  font-weight: 600;
}

/* 表头行背景 */
.job-listing-table :deep(.el-table__header) {
  background-color: #232b3a;
}

.job-listing-table :deep(.el-table__header-wrapper) {
  background-color: #232b3a;
}

/* 数据单元格样式 */
.job-listing-table :deep(td) {
  color: #e6faff;
  padding: 12px 8px;
  background-color: #181c24;
  border-bottom: 1px solid #4c5a7a;
  font-size: 15px;
}

/* 数据单元格内容居中显示 */
.job-listing-table :deep(td .cell) {
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
}

/* 修改未选中行的样式 */
.job-listing-table :deep(.el-table__row) {
  background-color: #181c24;
}

.job-listing-table :deep(.el-table__row:nth-child(even)) {
  background-color: #1e2330;
}

.job-listing-table :deep(.el-table__row:hover) {
  background-color: #2c3548;
}

.job-listing-table :deep(.el-table__row:hover > td) {
  background-color: #2c3548 !important;
}

.job-listing-table :deep(.cell) {
  color: #e6faff;
}

/* 确保表格内所有文字都有足够的对比度 */
.job-listing-table :deep(.el-table) {
  background-color: #181c24;
  color: #e6faff;
}

.job-listing-table :deep(.el-table__empty-block) {
  background-color: #181c24;
}

.job-listing-table :deep(.el-table__empty-text) {
  color: #e6faff;
}

.job-table-row {
  cursor: pointer;
}

/* 修改职位描述单元格样式 */
.job-listing-table :deep(.el-table__row td:nth-child(8) .cell div) {
  background-color: #232b3a !important;
  color: #e6faff !important;
  border: 1px solid #4c5a7a !important;
}

/* 修改搜索区域样式 */
.job-list-card {
  background: var(--ai-card-bg) !important;
}

.job-list-card h2 {
  color: #00ffe7;
  text-shadow: var(--ai-font-glow);
}

/* 修复分页样式 */
.job-list-card :deep(.el-pagination) {
  color: #e6faff;
}

.job-list-card :deep(.el-pagination .el-pagination__total) {
  color: #e6faff;
}

.job-list-card :deep(.el-pagination .btn-prev),
.job-list-card :deep(.el-pagination .btn-next),
.job-list-card :deep(.el-pagination .el-pager li) {
  background-color: #232b3a;
  color: #e6faff;
}

.job-list-card :deep(.el-pagination .el-pager li.is-active) {
  color: #00ffe7;
  font-weight: bold;
}

/* 表头自定义样式 */
.column-header {
  color: #00ffe7;
  font-weight: 600;
  font-size: 16px;
  text-shadow: 0 0 8px rgba(0,255,231,0.5);
  letter-spacing: 1px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  padding: 4px 0;
  background: linear-gradient(90deg, rgba(0,255,231,0.05) 0%, rgba(0,255,231,0.2) 50%, rgba(0,255,231,0.05) 100%);
  border-radius: 4px;
}

/* 职位详情弹窗样式 */
.job-detail-popup {
  z-index: 3000 !important;
}

.job-detail-popup :deep(.el-dialog) {
  margin: 0 auto !important;
  position: relative;
  top: 5vh !important;
  max-width: 900px;
  width: 80%;
}

/* 加载动画样式 */
.job-loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  width: 100%;
}

.ai-loading-spinner {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.spinner-container {
  position: relative;
  width: 100px;
  height: 100px;
}

.spinner-circle, .spinner-circle-outer {
  position: absolute;
  border-radius: 50%;
  border: 4px solid transparent;
  border-top-color: var(--ai-primary);
  width: 100%;
  height: 100%;
  box-shadow: 0 0 20px rgba(0, 255, 231, 0.5);
  animation: ai-spin 1.5s linear infinite;
}

.spinner-circle-outer {
  border-top-color: transparent;
  border-right-color: var(--ai-primary);
  animation: ai-spin-reverse 1.2s linear infinite;
}

.spinner-text {
  margin-top: 24px;
  color: var(--ai-primary);
  font-size: 20px;
  font-weight: 500;
  letter-spacing: 2px;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
  animation: ai-pulse 1.5s infinite;
  }

@keyframes ai-spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@keyframes ai-spin-reverse {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(-360deg); }
}

@keyframes ai-pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 全局弹窗样式 */
:deep(.el-overlay) {
  overflow: hidden;
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 2000;
  background-color: rgba(0, 0, 0, 0.8);
  backdrop-filter: blur(5px);
  }

.course-image img, .course-image .el-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.course-category {
  position: absolute;
  top: 5px;
  right: 5px;
  z-index: 2;
}
@media (max-width: 768px) {
  .ai-theme {
    padding: 0 !important;
    min-width: 0 !important;
    width: 100vw !important;
    overflow-x: hidden !important;
  }
  .app-container,
  .main-container,
  .content-container {
    flex-direction: column !important;
    width: 100vw !important;
    min-width: 0 !important;
    max-width: 100vw !important;
    height: auto !important;
    border-radius: 0 !important;
    margin: 0 !important;
    padding: 0 !important;
  }
  .main-header {
    min-height: 56px !important;
    padding: 0 8px !important;
    border-radius: 0 !important;
    font-size: 16px !important;
  }
  .main-sidebar {
    width: 100vw !important;
    min-width: 0 !important;
    max-width: 100vw !important;
    height: auto !important;
    border-radius: 0 !important;
    margin: 0 !important;
    padding: 8px 0 !important;
    box-shadow: none !important;
    border: none !important;
    position: static !important;
    overflow-x: auto !important;
    overflow-y: visible !important;
  }
  .el-menu-vertical {
    flex-direction: row !important;
    overflow-x: auto !important;
    white-space: nowrap !important;
    width: 100vw !important;
    min-width: 0 !important;
    max-width: 100vw !important;
  }
  .el-menu-item {
    display: inline-block !important;
    min-width: 80px !important;
    font-size: 14px !important;
    padding: 0 8px !important;
    height: 40px !important;
    line-height: 40px !important;
  }
  .main-content {
    padding: 4px !important;
    width: 100vw !important;
    min-width: 0 !important;
    max-width: 100vw !important;
    font-size: 15px !important;
  }
  .course-card {
    width: calc(100% - 16px) !important;
    margin: 0 8px 8px 8px !important;
    padding: 8px !important;
    font-size: 15px !important;
  }
  .course-card-content {
    flex-direction: row !important; /* 保持水平布局 */
    gap: 8px !important;
  }
  .course-image {
    width: 80px !important; /* 调整图片尺寸 */
    height: 80px !important;
    min-width: 80px !important; /* 确保不会缩小 */
  }
  .course-info {
    font-size: 15px !important;
    min-width: 0 !important; /* 允许内容区域收缩 */
  }
  .pagination-container {
    margin-top: 10px !important;
  }
  .chapter-container {
    gap: 8px !important;
  }
  .chapter-card {
    width: 98vw !important;
    min-width: 0 !important;
    max-width: 99vw !important;
    margin-bottom: 8px !important;
    padding: 8px !important;
    font-size: 15px !important;
  }
  .job-list-card {
    padding: 8px !important;
    border-radius: 8px !important;
  }
  .job-listing-table {
    font-size: 12px !important;
    overflow-x: auto !important;
    width: 100vw !important;
    min-width: 0 !important;
    max-width: 100vw !important;
  }
  .el-pagination,
  .pagination-container {
    font-size: 12px !important;
    padding: 0 !important;
    margin: 0 !important;
  }
  .chat-container,
  .ai-chat-container {
    width: 100vw !important;
    min-width: 0 !important;
    max-width: 100vw !important;
    height: auto !important;
    border-radius: 0 !important;
    padding: 12px !important;
    margin: 0 !important;
    box-shadow: none !important;
  }
  .ai-chat-header {
    font-size: 16px !important;
    padding-bottom: 8px !important;
  }
  .ai-chat-messages {
    padding: 12px !important;
    margin: 0 !important;
    border-radius: 8px !important;
    font-size: 16px !important;
  }
  .ai-chat-bubble {
    padding: 12px !important;
    font-size: 16px !important;
    max-width: 90% !important;
    margin-bottom: 16px !important;
  }
  .message-text {
    font-size: 16px !important;
    line-height: 1.6 !important;
  }
  .ai-chat-input-bar {
    padding: 10px !important;
    gap: 8px !important;
    border-radius: 8px !important;
  }
  .ai-input {
    font-size: 16px !important;
    padding: 10px 12px !important;
    border-radius: 8px !important;
  }
  .ai-btn-glow {
    padding: 10px 16px !important;
    font-size: 16px !important;
    border-radius: 8px !important;
  }
  .job-detail-popup :deep(.el-dialog) {
    width: 98vw !important;
    max-width: 99vw !important;
    min-width: 0 !important;
    left: 0 !important;
    right: 0 !important;
    margin: 0 auto !important;
    border-radius: 8px !important;
    padding: 0 !important;
  }
  .el-dialog__body {
    padding: 8px !important;
  }
  .announcement-container {
    margin: 0 0 8px 0 !important;
  }
  .site-title {
    font-size: 16px !important;
  }
  .logo-img {
    width: 28px !important;
    height: 28px !important;
  }
}

/* 添加章节卡片样式 */
.chapter-container {
  padding: 20px 0;
}

.chapter-card {
  height: 180px;
  margin-bottom: 20px;
  transition: all 0.3s;
  cursor: pointer;
}

.chapter-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 0 30px rgba(0, 255, 231, 0.4);
}

.chapter-card.active {
  border: 2px solid #00ffe7;
  box-shadow: 0 0 30px rgba(0, 255, 231, 0.5);
}

.chapter-card-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  justify-content: space-between;
  padding: 10px;
}

.chapter-number {
  font-size: 1.8rem;
  color: #00ffe7;
  font-weight: bold;
  margin-bottom: 10px;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
  text-align: center;
}

.chapter-description {
  font-size: 1.2rem;
  margin: 15px 0;
  flex-grow: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  line-height: 1.4;
  color: #e6faff;
}

.chapter-progress {
  margin-top: 15px;
}

/* 响应式布局优化 */
@media (max-width: 1200px) {
  .el-col[class*='el-col-'] {
    width: 33.33% !important;
  }
}

@media (max-width: 900px) {
  .el-col[class*='el-col-'] {
    width: 50% !important;
  }
}

@media (max-width: 600px) {
  .el-col[class*='el-col-'] {
    width: 100% !important;
  }
  
  .chapter-card {
    height: auto;
    min-height: 120px;
  }
}

/* 添加章节阅读器的样式 */
.chapter-dialog {
  --chapter-sidebar-width: 280px;
}

/* 全屏对话框样式 */
.chapter-dialog :deep(.el-dialog) {
  display: flex;
  flex-direction: column;
  margin: 0 !important;
  height: 100vh;
  max-height: 100vh;
  width: 100% !important;
  max-width: 100% !important;
  background: var(--ai-bg-gradient) !important;
  border-radius: 0 !important;
}

.chapter-dialog :deep(.el-dialog__header) {
  padding: 15px 20px;
  margin: 0;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  background: rgba(35, 43, 58, 0.9) !important;
  border-bottom: 2px solid #00ffe7;
}

.chapter-dialog :deep(.el-dialog__title) {
  color: #00ffe7;
  font-weight: bold;
  font-size: 1.5em;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
}

.chapter-dialog :deep(.el-dialog__body) {
  padding: 0;
  margin: 0;
  flex: 1;
  overflow: hidden;
}

.chapter-dialog :deep(.el-dialog__headerbtn) {
  font-size: 1.5em;
}

.chapter-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #00ffe7;
}

.chapter-content-container {
  display: flex;
  height: 100%;
  overflow: hidden;
}

.chapter-sidebar {
  width: var(--chapter-sidebar-width);
  flex-shrink: 0;
  background: rgba(24, 28, 36, 0.95);
  border-right: 2px solid #00ffe7;
  box-shadow: 5px 0 15px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding: 0;
}

.chapter-nav {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 15px;
  overflow: hidden;
}

.chapter-nav h3 {
  color: #00ffe7;
  margin-bottom: 15px;
  font-weight: bold;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.4);
  padding: 5px 10px;
  border-left: 3px solid #00ffe7;
}

.chapter-menu {
  flex: 1;
  overflow-y: auto;
  border-right: none;
  background: transparent;
}

.chapter-menu :deep(.el-menu-item) {
  color: #e6faff;
  height: auto;
  padding: 8px 15px;
  line-height: 1.5;
  border-radius: 6px;
  margin: 5px 0;
  white-space: normal;
}

.chapter-menu :deep(.el-menu-item.is-active) {
  background-color: rgba(0, 255, 231, 0.15);
  color: #00ffe7;
  border-right: 3px solid #00ffe7;
}

.chapter-tools {
  padding: 15px;
  background: rgba(35, 43, 58, 0.8);
  border-top: 1px solid rgba(0, 255, 231, 0.3);
}

.chapter-tools h3 {
  color: #00ffe7;
  margin-bottom: 15px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.4);
  padding: 5px 10px;
  border-left: 3px solid #00ffe7;
}

.tools-group {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.tool-button {
  width: 100%;
  justify-content: flex-start;
  padding: 10px 15px;
}

.font-size-control {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.size-label {
  color: #e6faff;
  font-size: 14px;
}

.size-buttons {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.size-buttons .tool-button {
  width: auto;
}

.current-size {
  color: #00ffe7;
  font-size: 16px;
  font-weight: bold;
  min-width: 50px;
  text-align: center;
}

.practice-button {
  margin-top: 10px;
  padding: 12px 15px;
  font-size: 16px;
  font-weight: bold;
  background: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  border: none;
}

.chapter-main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #181c24;
  overflow: hidden;
  transition: background 0.3s ease;
}

.chapter-main-content.night-mode {
  background: #121722;
  color: #cad8e0;
}

.content-header {
  padding: 20px 30px;
  background: rgba(35, 43, 58, 0.8);
  border-bottom: 1px solid rgba(0, 255, 231, 0.3);
}

.content-header h2 {
  margin: 0 0 10px;
  color: #00ffe7;
  font-weight: bold;
  font-size: 1.8em;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
}

.chapter-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  color: #e6faff;
  font-size: 14px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.content-wrapper {
  flex: 1;
  padding: 30px 40px;
  overflow-y: auto;
  line-height: 1.8;
  color: #e6faff;
  background: rgba(24, 28, 36, 0.95);
}

.night-mode .content-wrapper {
  background: rgba(18, 23, 34, 0.98);
  color: #cad8e0;
}

.formatted-content {
  max-width: 900px;
  margin: 0 auto;
}

.content-heading {
  color: #00ffe7;
  margin: 30px 0 15px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.3);
  font-weight: bold;
  border-bottom: 1px solid rgba(0, 255, 231, 0.3);
  padding-bottom: 8px;
}

.content-heading:first-child {
  margin-top: 0;
}

.content-paragraph {
  margin: 15px 0;
  text-indent: 2em;
}

.content-list-item {
  margin: 10px 0 10px 20px;
  list-style-type: disc;
  padding-left: 10px;
}

.content-list-item.dash {
  list-style-type: none;
  position: relative;
  padding-left: 20px;
}

.content-list-item.dash:before {
  content: "—";
  position: absolute;
  left: 0;
  color: #00ffe7;
}

.code-block {
  background: rgba(35, 43, 58, 0.8);
  border-radius: 6px;
  padding: 15px;
  margin: 15px 0;
  overflow-x: auto;
  border-left: 3px solid #00ffe7;
  font-family: 'Fira Code', monospace;
  line-height: 1.5;
  color: #e6faff;
}

.night-mode .code-block {
  background: rgba(12, 16, 25, 0.8);
  border-left: 3px solid #00ffe7;
}

.content-footer {
  padding: 15px 30px;
  background: rgba(35, 43, 58, 0.8);
  border-top: 1px solid rgba(0, 255, 231, 0.3);
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 900px) {
  .chapter-content-container {
    flex-direction: column;
  }
  
  .chapter-sidebar {
    width: 100%;
    height: auto;
    border-right: none;
    border-bottom: 2px solid #00ffe7;
  }
  
  .chapter-tools {
    padding: 10px;
  }
  
  .tools-group {
    flex-direction: row;
    flex-wrap: wrap;
  }
  
  .tool-button {
    width: auto;
  }
  
  .content-wrapper {
    padding: 15px 20px;
  }
  
  .content-header {
    padding: 15px;
  }
  
  .content-footer {
    padding: 10px 15px;
  }
}
</style>
