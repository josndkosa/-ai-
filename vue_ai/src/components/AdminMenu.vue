<template>
  <div class="admin-menu">
    <h3 class="menu-title">管理菜单</h3>
    <div v-if="loading" class="loading">
      <span>加载中...</span>
    </div>
    <div v-else-if="error" class="error">
      <span>{{ error }}</span>
    </div>
    <div v-else-if="menus.length === 0" class="empty">
      <span>暂无管理菜单权限</span>
    </div>
    <el-menu v-else class="menu-list" :router="true">
      <template v-for="menu in filteredMenus" :key="menu.id">
        <!-- 有子菜单的情况 -->
        <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path || String(menu.id)">
          <template #title>
            <i v-if="menu.icon" :class="menu.icon"></i>
            <span>{{ menu.name }}</span>
          </template>
          <!-- 递归渲染子菜单 -->
          <template v-for="child in menu.children" :key="child.id">
            <el-menu-item v-if="!child.children || child.children.length === 0" :index="formatPath(child.path)" @click="handleMenuClick(formatPath(child.path))">
              <i v-if="child.icon" :class="child.icon"></i>
              <span>{{ child.name }}</span>
            </el-menu-item>
            <el-sub-menu v-else :index="formatPath(child.path)">
              <template #title>
                <i v-if="child.icon" :class="child.icon"></i>
                <span>{{ child.name }}</span>
              </template>
              <!-- 第三级菜单 -->
              <el-menu-item v-for="grandChild in child.children" :key="grandChild.id" :index="formatPath(grandChild.path)" @click="handleMenuClick(formatPath(grandChild.path))">
                <i v-if="grandChild.icon" :class="grandChild.icon"></i>
                <span>{{ grandChild.name }}</span>
              </el-menu-item>
            </el-sub-menu>
          </template>
        </el-sub-menu>
        
        <!-- 没有子菜单的情况 -->
        <el-menu-item v-else :index="formatPath(menu.path)" @click="handleMenuClick(formatPath(menu.path))">
          <i v-if="menu.icon" :class="menu.icon"></i>
          <span>{{ menu.name }}</span>
        </el-menu-item>
      </template>
    </el-menu>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'AdminMenu',
  data() {
    return {
      menus: [],
      loading: true,
      error: null,
      // ecstudy管理系统的基础URL
      ecstudyBaseUrl: 'http://localhost:8081',
      // 当前用户角色
      userRole: null
    };
  },
  computed: {
    // 根据用户角色过滤菜单
    filteredMenus() {
      if (!this.menus || this.menus.length === 0) {
        return [];
      }
      
      // 如果没有角色信息，返回所有菜单
      if (!this.userRole) {
        return this.menus;
      }
      
      // 根据角色过滤菜单
      return this.filterMenusByRole(this.menus, this.userRole);
    }
  },
  created() {
    // 获取用户角色
    this.getUserRole();
    // 获取菜单数据
    this.fetchAdminMenus();
  },
  methods: {
    // 获取用户角色
    getUserRole() {
      const userInfo = localStorage.getItem('userInfo');
      if (userInfo) {
        try {
          const user = JSON.parse(userInfo);
          this.userRole = user.role || null;
          console.log('当前用户角色:', this.userRole);
        } catch (e) {
          console.error('解析用户信息失败', e);
        }
      }
    },
    
    // 根据角色过滤菜单
    filterMenusByRole(menus, role) {
      if (role === 'admin') {
        // 管理员可以看到所有菜单
        return menus;
      } else if (role === 'teacher') {
        // 教师可以看到部分菜单
        return menus.filter(menu => {
          // 过滤基础信息菜单，保留特定子菜单
          if (menu.name === '基础信息') {
            const filteredChildren = menu.children.filter(child => 
              ['统计分析', '面试题目管理', '面试数据管理'].includes(child.name)
            );
            
            if (filteredChildren.length > 0) {
              return { ...menu, children: filteredChildren };
            }
            return false;
          }
          return false;
        });
      } else if (role === 'student') {
        // 学生只能看到特定菜单
        return []; // 学生不显示管理菜单
      }
      
      // 默认返回空数组
      return [];
    },
    
    async fetchAdminMenus() {
      try {
        this.loading = true;
        this.error = null;
        
        // 从localStorage或vuex获取当前用户ID
        const userId = this.getCurrentUserId();
        
        // 调用管理菜单API，如果有userId则传递，否则使用后端默认值
        let url = '/api/admin/menus';
        if (userId) {
          url += `?userId=${userId}`;
        }
        
        const response = await axios.get(url);
        
        if (response.data.code === 0) {
          this.menus = response.data.data || [];
          console.log('获取到的菜单数据:', this.menus);
        } else {
          this.error = response.data.msg || '获取菜单失败';
        }
      } catch (error) {
        console.error('获取管理菜单失败', error);
        this.error = '获取菜单失败，请稍后重试';
      } finally {
        this.loading = false;
      }
    },
    
    getCurrentUserId() {
      // 根据项目实际情况获取用户ID
      // 可以从localStorage、sessionStorage或vuex中获取
      const userInfo = localStorage.getItem('userInfo');
      if (userInfo) {
        try {
          const user = JSON.parse(userInfo);
          return user.userId;
        } catch (e) {
          console.error('解析用户信息失败', e);
        }
      }
      return null;
    },
    
    // 格式化路径
    formatPath(path) {
      if (!path) return '/admin';
      
      // 检查是否是ecstudy管理系统的路径
      if (path.startsWith('/tcms/') || path.startsWith('/sys/') || path.startsWith('/admin/menu') || path.startsWith('/admin/dict') || path.startsWith('/admin/user') || path.startsWith('/admin/role')) {
        // 直接返回原始路径，不添加前缀
        return path;
      }
      
      // 其他路径处理保持不变
      if (path.startsWith('/admin')) {
        return path;
      }
      
      if (path.startsWith('/')) {
        return `/admin${path}`;
      }
      
      return `/admin/${path}`;
    },
    
    handleMenuClick(path) {
      console.log('点击菜单项，路径:', path);
      
      // 检查是否是ecstudy管理系统的路径
      if (path.startsWith('/tcms/') || path.startsWith('/sys/') || path.startsWith('/admin/menu') || path.startsWith('/admin/dict') || path.startsWith('/admin/user') || path.startsWith('/admin/role')) {
        // 使用单点登录功能
        this.handleSsoLogin(path);
        
        // 阻止默认行为
        if (event) event.preventDefault();
        return;
      }
      
      // 其他路径的处理保持不变
      if (path && path.startsWith('http')) {
        // 外部链接，在新窗口打开
        window.open(path, '_blank');
      } else if (path) {
        // 阻止默认行为，防止重定向到欢迎页
        if (event) event.preventDefault();
        
        // 内部路由，使用router导航
        this.$router.push(path).catch(err => {
          console.error('路由导航失败:', err);
        });
      }
    },
    
    // 处理单点登录
    async handleSsoLogin(path) {
      try {
        // 获取当前用户信息
        const userInfo = localStorage.getItem('userInfo');
        if (!userInfo) {
          console.error('用户未登录');
          this.$message.error('请先登录');
          return;
        }
        
        const user = JSON.parse(userInfo);
        const userId = user.userId;
        
        if (!userId) {
          console.error('用户ID不存在');
          this.$message.error('用户信息不完整，请重新登录');
          return;
        }
        
        // 调用后端接口获取SSO token
        console.log('获取SSO Token: userId=', userId);
        const response = await axios.get(`${this.ecstudyBaseUrl}/sso/generateToken`, {
          params: {
            externalUserId: userId,
            systemCode: 'vue_ai',
            targetUrl: path
          }
        });
        
        console.log('SSO Token响应:', response.data);
        
        if (response.data.code === 0) {
          const token = response.data.data;
          
          // 构建SSO URL
          const ssoUrl = `${this.ecstudyBaseUrl}/sso/login?token=${token}`;
          
          console.log('SSO登录URL:', ssoUrl);
          
          // 在新窗口打开
          window.open(ssoUrl, '_blank');
        } else {
          console.error('获取SSO Token失败:', response.data.message);
          this.$message.error(response.data.message || '无法访问管理系统，请稍后重试');
        }
      } catch (error) {
        console.error('SSO登录失败', error);
        this.$message.error('无法访问管理系统，请稍后重试');
      }
    }
  }
};
</script>

<style scoped>
.admin-menu {
  margin: 20px 0;
}

.menu-title {
  font-size: 18px;
  margin-bottom: 15px;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.loading, .error, .empty {
  text-align: center;
  padding: 20px;
  color: #666;
}

.error {
  color: #f56c6c;
}

.menu-list {
  border-radius: 4px;
  overflow: hidden;
}
</style> 