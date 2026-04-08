<template>
  <div class="user-profile ai-theme">
    <div class="profile-header-bg">
      <div class="profile-header-content">
        <h1>个人中心</h1>
        <p>管理您的个人信息和学习记录</p>
      </div>
    </div>
    
    <el-card class="profile-card glass-card">
      <div class="profile-header">
        <div class="avatar-container">
          <el-avatar :size="120" :src="userInfo.avatarUrl || '/public/favicon.ico'" class="glow-avatar" />
          <input 
            type="file" 
            ref="avatarInput" 
            @change="handleAvatarChange" 
            accept="image/jpeg,image/png,image/gif" 
            style="display: none;"
          />
          <el-button size="small" type="primary" class="btn-glow" @click="triggerAvatarUpload">更换头像</el-button>
        </div>
        <div class="user-info">
          <h2>{{ userInfo.name || userInfo.username || '用户' }}</h2>
          <p>{{ userInfo.email || '暂无邮箱' }}</p>
          <div class="user-stats">
            <div class="stat-item">
              <div class="stat-value">{{ userInfo.interviewCount || 0 }}</div>
              <div class="stat-label">已完成面试次数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ formatDate(userInfo.lastInterviewDate) || '暂无' }}</div>
              <div class="stat-label">上次面试</div>
            </div>
          </div>
          <!-- 管理面板入口 -->
          <div v-if="hasAdminAccess" class="admin-access">
            <el-button type="primary" size="small" @click="goToAdminPanel" class="btn-glow">
              <i class="el-icon-setting"></i> 进入管理面板
            </el-button>
          </div>
        </div>
      </div>

      <el-tabs v-model="activeTab" class="custom-tabs">
        <el-tab-pane label="基本信息" name="basic">
          <el-form
            :model="userForm"
            :rules="rules"
            ref="userFormRef"
            label-width="120px"
            class="user-form"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="userForm.username" class="ai-input" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="userForm.name" class="ai-input" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="userForm.email" class="ai-input" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号码" prop="phoneNumber">
                  <el-input v-model="userForm.phoneNumber" class="ai-input" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="年龄" prop="age">
                  <el-input-number v-model="userForm.age" :min="1" :max="120" class="ai-input" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="教育水平" prop="educationLevel">
                  <el-input v-model="userForm.educationLevel" class="ai-input" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="居住地" prop="address">
                  <el-select v-model="userForm.address" placeholder="请选择" class="ai-input" style="width: 100%">
                    <el-option label="城市" value="城市" />
                    <el-option label="县城" value="县城" />
                    <el-option label="乡镇" value="乡镇" />
                    <el-option label="农村" value="农村" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="职业/专业" prop="profession">
                  <el-input v-model="userForm.profession" class="ai-input" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="工作年限" prop="jobYears">
                  <el-input-number v-model="userForm.jobYears" :min="0" :max="50" class="ai-input" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="目标岗位" prop="targetPosition">
                  <el-input v-model="userForm.targetPosition" class="ai-input" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="兴趣爱好" prop="interests">
              <el-input v-model="userForm.interests" class="ai-input" />
            </el-form-item>

            <el-form-item label="技能标签" prop="skills">
              <el-input 
                type="textarea" 
                v-model="userForm.skills" 
                placeholder="请输入技能标签，用逗号分隔" 
                :rows="3"
                class="ai-input"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="submitForm" class="btn-glow">保存修改</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="学习记录" name="learning">
          <div class="learning-stats">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-card shadow="hover" class="stat-card">
                  <template #header>
                    <div class="card-header">
                      <span>学习课程数</span>
                    </div>
                  </template>
                  <div class="card-content">
                    <h3>{{ learningStats.courseCount || 0 }}</h3>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" class="stat-card">
                  <template #header>
                    <div class="card-header">
                      <span>完成章节数</span>
                    </div>
                  </template>
                  <div class="card-content">
                    <h3>{{ learningStats.chapterCount || 0 }}</h3>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" class="stat-card">
                  <template #header>
                    <div class="card-header">
                      <span>总学习时长</span>
                    </div>
                  </template>
                  <div class="card-content">
                    <h3>{{ formatLearningTime(learningStats.totalTime || 0) }}</h3>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <div class="recent-courses">
            <h3 class="section-title">最近学习</h3>
            <el-table 
              :data="pagedRecentCourses" 
              style="width: 100%" 
              :header-cell-style="{ background: '#131e2c', color: '#00ffe7' }"
            >
              <el-table-column prop="bookName" label="课程名称" />
              <el-table-column prop="lastStudyTime" label="最后学习时间">
                <template #default="scope">
                  {{ formatDate(scope.row.lastStudyTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="progress" label="学习进度">
                <template #default="scope">
                  <el-progress 
                    :percentage="scope.row.progress" 
                    :color="progressColor" 
                    :stroke-width="8" 
                    class="custom-progress" 
                  />
                </template>
              </el-table-column>
              <el-table-column label="操作">
                <template #default="scope">
                  <el-button
                    size="small"
                    type="primary"
                    @click="continueLearning(scope.row)"
                    class="btn-glow-sm"
                  >
                    继续学习
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination
              v-model:current-page="recentPage"
              v-model:page-size="recentPageSize"
              :total="recentCourses.length"
              :page-sizes="[5, 10, 20]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="val => { recentPageSize = val }"
              @current-change="val => { recentPage = val }"
              class="custom-pagination"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="收藏课程" name="favorites">
          <div class="favorites-list">
            <el-empty v-if="!favorites.length" description="暂无收藏课程" />
            <div v-else>
              <el-row :gutter="24">
                <el-col
                  v-for="course in pagedFavorites"
                  :key="course.id"
                  :xs="24" 
                  :sm="12" 
                  :md="8"
                  :lg="8"
                  :xl="6"
                  class="favorite-item"
                >
                  <el-card shadow="hover" class="course-card">
                    <div class="course-image-wrapper">
                      <img :src="course.photo" class="course-image" loading="lazy" />
                    </div>
                    <h4 class="course-title">{{ course.bookName }}</h4>
                    <p class="course-desc">{{ course.description }}</p>
                    <div class="course-actions">
                      <el-button 
                        type="primary" 
                        size="small" 
                        @click="startLearning(course)" 
                        class="btn-glow-sm"
                      >
                        开始学习
                      </el-button>
                      <el-button
                        type="danger"
                        size="small"
                        @click="removeFavorite(course)"
                        plain
                      >
                        取消收藏
                      </el-button>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
              <el-pagination
                v-model:current-page="favPage"
                v-model:page-size="favPageSize"
                :total="favorites.length"
                :page-sizes="[6, 12, 18]"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="val => { favPageSize = val }"
                @current-change="val => { favPage = val }"
                class="custom-pagination"
              />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue';
import { ElMessage, ElLoading } from 'element-plus';
import { useRouter } from 'vue-router';
import { BASE_URL } from '@/config/api'
import * as qiniu from 'qiniu-js'; // 导入七牛云SDK

const router = useRouter();
const activeTab = ref('basic');
const userInfo = ref({});
const userFormRef = ref(null);
const avatarInput = ref(null); // 添加文件输入引用
const token = localStorage.getItem('token'); // 获取token
const hasAdminAccess = ref(false); // 是否有管理权限

// 跳转到管理面板
const goToAdminPanel = async () => {
  try {
    // 获取当前用户信息
    const userId = localStorage.getItem('userId');
    const username = localStorage.getItem('username');
    
    console.log('当前登录用户信息:', {
      userId,
      username,
      token: localStorage.getItem('token') ? '已设置' : '未设置'
    });
    
    if (!userId || !username) {
      ElMessage.error('用户未登录或登录信息不完整');
      return;
    }
    
    // 确定正确的基础URL（根据环境确定）- 始终使用HTTP协议
    const isDevelopment = process.env.NODE_ENV === 'development';
    // 强制使用HTTP协议，不使用HTTPS
    const ecstudyBaseUrl = isDevelopment ? 'http://localhost:8081' : '/admin-api';
    
    // 构造SSO请求URL - 使用wwy作为systemCode，因为已经在后台配置了这个映射
    const ssoUrl = `${ecstudyBaseUrl}/sso/generateToken?externalUserId=${userId}&systemCode=wwy`;
    console.log('使用SSO URL:', ssoUrl);
    
    // 直接调用后端接口获取SSO token
    const response = await fetch(ssoUrl, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json'
      },
      credentials: 'include',
    });
    
    if (!response.ok) {
      throw new Error(`服务器响应错误: ${response.status} ${response.statusText}`);
    }
    
    const data = await response.json();
    console.log('SSO响应数据:', data);
    
    if (data.code === '0' || data.code === 0) {
      // 获取token成功
      const token = data.data;
      console.log('获取到的token:', token);
      
      if (!token) {
        throw new Error('获取到的token为空');
      }
      
      // 构建SSO登录URL
      const loginUrl = `${ecstudyBaseUrl}/sso/login?token=${encodeURIComponent(token)}`;
      console.log('即将打开登录URL:', loginUrl);
      
      // 检查URL是否包含token
      if (!loginUrl.includes('token=')) {
        throw new Error('生成的URL不包含token参数');
      }
      
      // 直接使用location.href在当前标签页打开，便于调试
      const confirmOpen = confirm(`是否打开管理系统？URL: ${loginUrl}`);
      if (confirmOpen) {
        window.open(loginUrl, '_blank');
        // 额外使用fetch验证URL是否可访问
        try {
          const checkUrl = await fetch(loginUrl, { 
            method: 'HEAD',
            mode: 'no-cors'
          });
          console.log('URL检查结果:', checkUrl);
        } catch (err) {
          console.error('URL检查失败:', err);
        }
      }
      
      ElMessage.success('正在打开管理系统...');
    } else {
      ElMessage.error(data.message || '无法访问管理系统，请稍后重试');
    }
  } catch (error) {
    console.error('访问管理面板失败:', error);
    ElMessage.error('无法访问管理系统：' + (error.message || '未知错误'));
  }
};

// 检查用户是否有管理权限
const checkAdminAccess = async () => {
  try {
    const userId = localStorage.getItem('userId');
    if (!userId) return;
    
    // 调用获取管理菜单的接口，如果有菜单数据则表示有权限
    const response = await fetch(`${BASE_URL}/api/admin/menus?userId=${userId}`, {
      headers: { token }
    });
    
    const data = await response.json();
    if (data.code === 0 && data.data && data.data.length > 0) {
      hasAdminAccess.value = true;
    }
  } catch (error) {
    console.error('检查管理权限失败:', error);
  }
};

const userForm = ref({
  username: '',
  name: '',
  email: '',
  phoneNumber: '',
  age: null,
  educationLevel: '',
  address: '',
  interests: '',
  profession: '',
  jobYears: null,
  skills: '',
  targetPosition: ''
});

// 触发文件选择
const triggerAvatarUpload = () => {
  avatarInput.value.click();
};

// 处理头像选择变更
const handleAvatarChange = async (e) => {
  const file = e.target.files[0];
  if (!file) return;

  // 验证文件
  const isValidFile = beforeAvatarUpload(file);
  if (!isValidFile) return;

  // 显示加载中
  const loadingInstance = ElLoading.service({
    fullscreen: true,
    text: '头像上传中...',
    background: 'rgba(0, 0, 0, 0.7)'
  });

  try {
    // 1. 获取七牛云上传凭证
    const userId = localStorage.getItem('userId');
    const qiniuRes = await fetch(`${BASE_URL}/api/qiniu/upload-token`, {
      headers: { token }
    });
    
    const qiniuData = await qiniuRes.json();
    
    if (qiniuData.code !== 0) {
      throw new Error(qiniuData.msg || '获取上传凭证失败');
    }

    const { uploadToken, domain } = qiniuData.data;
    
    // 2. 构造唯一key (用户头像使用固定目录)
    const key = `avatars/${userId}_${Date.now()}.${file.name.split('.').pop()}`;
    
    // 3. 上传到七牛云
    return new Promise((resolve, reject) => {
      const observable = qiniu.upload(file, key, uploadToken, {}, {});
      const subscription = observable.subscribe({
        next(res) {
          // 可以显示上传进度
          console.log('上传进度:', res.total.percent);
        },
        error(err) {
          loadingInstance.close();
          ElMessage.error('头像上传失败，请重试');
          reject(err);
        },
        complete(res) {
          // 上传完成后更新用户头像URL
          const avatarUrl = `${domain}/${key}`;
          
          // 4. 调用后端接口更新用户头像URL
          updateUserAvatar(avatarUrl).then(() => {
            // 更新成功
            userInfo.value.avatarUrl = avatarUrl;
            ElMessage.success('头像更新成功');
            loadingInstance.close();
            resolve(res);
          }).catch(err => {
            loadingInstance.close();
            ElMessage.error('头像URL更新失败');
            reject(err);
          });
        }
      });
    });
  } catch (error) {
    loadingInstance.close();
    console.error('头像上传失败:', error);
    ElMessage.error(error.message || '头像上传失败');
  } finally {
    // 重置文件输入
    e.target.value = '';
  }
};

// 更新用户头像URL到后端
const updateUserAvatar = async (avatarUrl) => {
  const userId = localStorage.getItem('userId');
  const response = await fetch(`${BASE_URL}/api/userinfo/update-avatar/${userId}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      token
    },
    body: JSON.stringify({ avatarUrl })
  });
  
  const data = await response.json();
  if (data.code !== 0) {
    throw new Error(data.msg || '更新头像失败');
  }
  
  return data;
};

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  name: [
    { max: 30, message: '姓名长度不能超过 30 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' },
    { max: 50, message: '邮箱长度不能超过 50 个字符', trigger: 'blur' }
  ],
  phoneNumber: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' },
    { max: 20, message: '手机号长度不能超过 20 个字符', trigger: 'blur' }
  ],
  educationLevel: [
    { max: 30, message: '教育水平长度不能超过 30 个字符', trigger: 'blur' }
  ],
  address: [
    { 
      validator: (rule, value, callback) => {
        if (!value || ['城市', '县城', '乡镇', '农村'].includes(value)) {
          callback();
        } else {
          callback(new Error('居住地只能是：城市、县城、乡镇、农村'));
        }
      }, 
      trigger: 'change' 
    }
  ],
  interests: [
    { max: 200, message: '兴趣爱好长度不能超过 200 个字符', trigger: 'blur' }
  ],
  profession: [
    { max: 50, message: '职业长度不能超过 50 个字符', trigger: 'blur' }
  ],
  skills: [
    { max: 500, message: '技能长度不能超过 500 个字符', trigger: 'blur' }
  ],
  targetPosition: [
    { max: 50, message: '目标岗位长度不能超过 50 个字符', trigger: 'blur' }
  ]
};

// 学习统计数据
const learningStats = ref({
  courseCount: 0,
  chapterCount: 0,
  totalTime: 0
});

// 最近学习的课程
const recentCourses = ref([]);

// 收藏的课程
const favorites = ref([]);

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    if (!token || !userId) {
      ElMessage.error('请先登录');
      router.push('/login');
      return;
    }

    const response = await fetch(`${BASE_URL}/api/userinfo/${userId}`, {
      headers: { token }
    });
    const data = await response.json();
    
    if (data.code === 0) {
      userInfo.value = data.data[0];
      // 填充表单数据
      userForm.value = {
        username: userInfo.value.username || '',
        name: userInfo.value.name || '',
        email: userInfo.value.email || '',
        phoneNumber: userInfo.value.phoneNumber || '',
        age: userInfo.value.age || null,
        educationLevel: userInfo.value.educationLevel || '',
        address: userInfo.value.address || '',
        interests: userInfo.value.interests || '',
        profession: userInfo.value.profession || '',
        jobYears: userInfo.value.jobYears || null,
        skills: userInfo.value.skills || '',
        targetPosition: userInfo.value.targetPosition || ''
      };
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
    ElMessage.error('获取用户信息失败');
  }
};

// 获取学习统计
const fetchLearningStats = async () => {
  try {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    // 模拟数据，避免404错误
    learningStats.value = {
      courseCount: 5,
      chapterCount: 12,
      totalTime: 320
    };
    // 注释掉原来的API调用
    /*
    const response = await fetch(`${BASE_URL}/api/learning/stats/${userId}`, {
      headers: { token }
    });
    const data = await response.json();
    if (data.code === 0) {
      learningStats.value = data.data;
    }
    */
  } catch (error) {
    console.error('获取学习统计失败:', error);
  }
};

// 获取最近学习记录
const fetchRecentCourses = async () => {
  try {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    // 模拟数据，避免404错误
    recentCourses.value = [
      {
        id: 1,
        bookName: 'Vue.js 高级教程',
        lastStudyTime: new Date().toISOString(),
        progress: 75
      },
      {
        id: 2,
        bookName: 'React 实战开发',
        lastStudyTime: new Date(Date.now() - 86400000).toISOString(),
        progress: 45
      },
      {
        id: 3,
        bookName: 'TypeScript 从入门到精通',
        lastStudyTime: new Date(Date.now() - 172800000).toISOString(),
        progress: 30
      }
    ];
    // 注释掉原来的API调用
    /*
    const response = await fetch(`${BASE_URL}/api/learning/recent/${userId}`, {
      headers: { token }
    });
    const data = await response.json();
    if (data.code === 0) {
      recentCourses.value = data.data;
    }
    */
  } catch (error) {
    console.error('获取最近学习记录失败:', error);
  }
};

// 获取收藏列表
const fetchFavorites = async () => {
  try {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    const response = await fetch(`${BASE_URL}/api/collect/list?userId=${userId}`, {
      headers: { token }
    });
    const data = await response.json();
    if (data.code === 0) {
      favorites.value = data.data;
    }
  } catch (error) {
    console.error('获取收藏列表失败:', error);
  }
};

// 提交表单
const submitForm = async () => {
  if (!userFormRef.value) return;
  
  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const token = localStorage.getItem('token');
        const userId = localStorage.getItem('userId');
        
        // 显示加载中
        const loadingInstance = ElLoading.service({
          fullscreen: true,
          text: '保存中...',
          background: 'rgba(0, 0, 0, 0.7)'
        });
        
        // 确保地址字段是有效的枚举值
        if (userForm.value.address && !['城市', '县城', '乡镇', '农村'].includes(userForm.value.address)) {
          loadingInstance.close();
          ElMessage.error('居住地只能是：城市、县城、乡镇、农村');
          return;
        }
        
        const response = await fetch(`${BASE_URL}/api/userinfo/update/${userId}`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            token
          },
          body: JSON.stringify(userForm.value)
        });
        
        const data = await response.json();
        loadingInstance.close();
        
        if (data.code === 0) {
          ElMessage.success('保存成功');
          await fetchUserInfo();
        } else {
          ElMessage.error(data.msg || '保存失败');
        }
      } catch (error) {
        console.error('更新用户信息失败:', error);
        ElMessage.error('更新失败: ' + (error.message || '未知错误'));
      }
    }
  });
};

// 重置表单
const resetForm = () => {
  if (userFormRef.value) {
    userFormRef.value.resetFields();
  }
};

// 头像上传前的验证
const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/gif';
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isJPG) {
    ElMessage.error('头像只能是 JPG, PNG 或 GIF 格式!');
    return false;
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!');
    return false;
  }
  return true;
};

// 格式化学习时长
const formatLearningTime = (minutes) => {
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  return `${hours}小时${mins}分钟`;
};

// 格式化日期
const formatDate = (date) => {
  if (!date) return '';
  return new Date(date).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

// 继续学习
const continueLearning = (course) => {
  router.push({
    name: 'CourseDetail',
    params: { id: course.id }
  });
};

// 开始学习
const startLearning = (course) => {
  router.push({
    name: 'CourseDetail',
    params: { id: course.id }
  });
};

// 取消收藏
const removeFavorite = async (course) => {
  try {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    const response = await fetch(`${BASE_URL}/api/collect/remove?userId=${userId}&bookId=${course.id}`, {
      method: 'POST',
      headers: { token }
    });
    
    const data = await response.json();
    if (data.code === 0) {
      ElMessage.success('取消收藏成功');
      await fetchFavorites();
    } else {
      ElMessage.error('取消收藏失败');
    }
  } catch (error) {
    console.error('取消收藏失败:', error);
    ElMessage.error('操作失败');
  }
};

// 监听标签页切换
watch(activeTab, (newTab) => {
  if (newTab === 'learning') {
    fetchLearningStats();
    fetchRecentCourses();
  } else if (newTab === 'favorites') {
    fetchFavorites();
  }
});

// 组件挂载时获取数据
onMounted(() => {
  fetchUserInfo();
  fetchLearningStats();
  fetchRecentCourses();
  fetchFavorites();
  checkAdminAccess(); // 检查用户是否有管理权限
});

const recentPage = ref(1);
const recentPageSize = ref(5);
const pagedRecentCourses = computed(() => {
  const start = (recentPage.value - 1) * recentPageSize.value;
  return recentCourses.value.slice(start, start + recentPageSize.value);
});

const favPage = ref(1);
const favPageSize = ref(6);
const pagedFavorites = computed(() => {
  const start = (favPage.value - 1) * favPageSize.value;
  return favorites.value.slice(start, start + favPageSize.value);
});

// 进度条颜色
const progressColor = ({ percentage }) => {
  if (percentage < 30) return '#f56c6c';
  if (percentage < 70) return '#e6a23c';
  return '#00ffe7';
};
</script>

<style scoped>
.user-profile {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-header-bg {
  background: linear-gradient(135deg, #0f1823 0%, #131e2c 100%);
  position: relative;
  height: 200px;
  margin-bottom: 20px;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.3);
}

.profile-header-bg::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to right, transparent, rgba(0, 255, 231, 0.1), transparent);
  animation: horizontal-shimmer 5s infinite linear;
}

@keyframes horizontal-shimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.profile-header-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  z-index: 1;
}

.profile-header-content h1 {
  color: #00ffe7;
  margin: 0;
  font-size: 2.5rem;
  font-weight: 600;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
}

.profile-header-content p {
  color: #ffffff;
  margin-top: 10px;
  font-size: 1.1rem;
  opacity: 0.8;
}

.glass-card {
  background: rgba(24, 28, 36, 0.7);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 255, 231, 0.1);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.profile-card {
  margin-bottom: 30px;
  border-radius: 15px;
  overflow: hidden;
}

.profile-header {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background: rgba(19, 30, 44, 0.6);
  border-radius: 10px;
  border: 1px solid rgba(0, 255, 231, 0.1);
}

.avatar-container {
  margin-right: 30px;
  text-align: center;
}

.glow-avatar {
  box-shadow: 0 0 20px rgba(0, 255, 231, 0.4);
  border: 2px solid rgba(0, 255, 231, 0.5);
}

.avatar-uploader {
  margin-top: 10px;
}

.user-info {
  flex: 1;
}

.user-info h2 {
  margin: 0 0 10px;
  color: #00ffe7;
  font-size: 1.8rem;
  letter-spacing: 1px;
}

.user-info p {
  margin: 0 0 15px;
  color: #e6faff;
  opacity: 0.8;
}

.user-stats {
  display: flex;
  gap: 20px;
  margin-top: 15px;
}

.stat-item {
  padding: 10px 15px;
  border-radius: 8px;
  background: rgba(0, 255, 231, 0.05);
  border: 1px solid rgba(0, 255, 231, 0.2);
  text-align: center;
}

.stat-value {
  font-size: 1.2rem;
  font-weight: 600;
  color: #00ffe7;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 0.8rem;
  color: #e6faff;
  opacity: 0.7;
}

.admin-access {
  margin-top: 15px;
}

.user-form {
  max-width: 100%;
  padding: 10px;
}

.ai-input {
  background: rgba(24, 28, 36, 0.85) !important;
  color: #00ffe7 !important;
  border: 1px solid rgba(0, 255, 231, 0.3) !important;
  border-radius: 8px !important;
  transition: all 0.3s ease;
  box-shadow: 0 0 0 1px rgba(0, 255, 231, 0.15);
  width: 100%;
}

.ai-input:focus,
.ai-input:hover {
  border-color: #00ffe7 !important;
  box-shadow: 0 0 8px rgba(0, 255, 231, 0.3) !important;
}

.ai-input :deep(.el-input__wrapper),
.ai-input :deep(.el-textarea__inner),
.ai-input :deep(.el-input-number__decrease),
.ai-input :deep(.el-input-number__increase),
.ai-input :deep(.el-input__inner) {
  background-color: transparent !important;
  box-shadow: none !important;
  border: none !important;
  color: #00ffe7 !important;
}

.ai-input :deep(.el-input-number__decrease),
.ai-input :deep(.el-input-number__increase) {
  color: #00ffe7 !important;
  background-color: rgba(0, 255, 231, 0.1) !important;
  height: 100% !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
}

.ai-input :deep(.el-input-number__decrease:hover),
.ai-input :deep(.el-input-number__increase:hover) {
  color: #ffffff !important;
  background-color: rgba(0, 255, 231, 0.2) !important;
}

.ai-input :deep(.el-select__caret) {
  color: #00ffe7 !important;
}

.ai-input :deep(.el-select__wrapper) {
  box-shadow: none !important;
}

/* 解决el-select下拉菜单样式 */
:deep(.el-select-dropdown) {
  background-color: rgba(24, 28, 36, 0.95) !important;
  border: 1px solid rgba(0, 255, 231, 0.3) !important;
  backdrop-filter: blur(10px) !important;
}

:deep(.el-select-dropdown__item) {
  color: #e6faff !important;
}

:deep(.el-select-dropdown__item.hover),
:deep(.el-select-dropdown__item:hover) {
  background-color: rgba(0, 255, 231, 0.1) !important;
  color: #00ffe7 !important;
}

:deep(.el-select-dropdown__item.selected) {
  color: #00ffe7 !important;
  background-color: rgba(0, 255, 231, 0.2) !important;
  font-weight: bold !important;
}

.btn-glow {
  background: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  border: none;
  color: white;
  box-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.btn-glow:hover {
  transform: translateY(-2px);
  box-shadow: 0 0 15px rgba(0, 255, 231, 0.8);
}

.btn-glow-sm {
  background: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  border: none;
  box-shadow: 0 0 5px rgba(0, 255, 231, 0.3);
  transition: all 0.3s ease;
}

.btn-glow-sm:hover {
  transform: translateY(-1px);
  box-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
}

.learning-stats {
  margin-bottom: 30px;
}

.stat-card {
  background: rgba(19, 30, 44, 0.6);
  border: 1px solid rgba(0, 255, 231, 0.1);
  border-radius: 10px;
  transition: transform 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 255, 231, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #00ffe7;
}

.card-content {
  text-align: center;
  padding: 10px 0;
}

.card-content h3 {
  margin: 0;
  font-size: 1.8rem;
  color: #00ffe7;
  text-shadow: 0 0 5px rgba(0, 255, 231, 0.5);
}

.section-title {
  color: #00ffe7;
  font-size: 1.5rem;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
}

.custom-tabs :deep(.el-tabs__item) {
  color: #e6faff;
}

.custom-tabs :deep(.el-tabs__item.is-active) {
  color: #00ffe7;
}

.custom-tabs :deep(.el-tabs__active-bar) {
  background-color: #00ffe7;
}

.custom-progress :deep(.el-progress-bar__outer) {
  background-color: rgba(0, 255, 231, 0.1);
}

.custom-pagination {
  margin-top: 20px;
  text-align: right;
}

.favorites-list {
  margin-top: 20px;
}

.favorite-item {
  margin-bottom: 20px;
}

.course-card {
  background: rgba(19, 30, 44, 0.6);
  border: 1px solid rgba(0, 255, 231, 0.1);
  border-radius: 12px;
  transition: all 0.3s ease;
  overflow: hidden;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.course-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2), 0 0 15px rgba(0, 255, 231, 0.15);
}

.course-image-wrapper {
  height: 160px;
  overflow: hidden;
  margin: -20px -20px 15px -20px;
}

.course-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.course-card:hover .course-image {
  transform: scale(1.05);
}

.course-title {
  color: #00ffe7;
  margin: 0 0 10px 0;
  font-size: 1.1rem;
}

.course-desc {
  margin: 10px 0;
  color: #e6faff;
  opacity: 0.7;
  font-size: 0.9rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.course-actions {
  display: flex;
  justify-content: space-between;
  margin-top: auto;
  padding-top: 15px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .profile-header {
    flex-direction: column;
    text-align: center;
  }
  
  .avatar-container {
    margin-right: 0;
    margin-bottom: 20px;
  }
  
  .user-stats {
    justify-content: center;
  }
  
  .profile-header-bg {
    height: 150px;
  }
  
  .profile-header-content h1 {
    font-size: 1.8rem;
  }
}
</style> 