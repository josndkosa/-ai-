<template>
  <div class="admin-panel">
    <el-container>
      <el-aside width="250px">
        <!-- 引入管理菜单组件 -->
        <AdminMenu />
      </el-aside>
      <el-main>
        <div class="admin-content">
          <!-- 使用router-view显示子路由内容 -->
          <router-view></router-view>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import AdminMenu from '../components/AdminMenu.vue';

export default {
  name: 'AdminPanel',
  components: {
    AdminMenu
  },
  data() {
    return {
      // 页面数据
    };
  },
  created() {
    // 检查用户是否有权限访问管理页面
    this.checkPermission();
    console.log('AdminPanel组件已创建');
  },
  methods: {
    checkPermission() {
      // 从localStorage获取用户信息
      const userInfo = localStorage.getItem('userInfo');
      
      // 不再强制要求用户必须登录
      // 菜单API已经配置为无需登录即可访问
      // 具体的权限控制由后端返回的菜单数据决定
      
      if (userInfo) {
        try {
          const user = JSON.parse(userInfo);
          // 这里可以根据用户角色进行额外的权限判断
          console.log('当前用户:', user);
        } catch (e) {
          console.error('解析用户信息失败', e);
        }
      } else {
        console.log('用户未登录，使用默认菜单');
      }
    }
  }
};
</script>

<style scoped>
.admin-panel {
  height: 100vh;
  background-color: #f5f7fa;
}

.el-aside {
  background-color: #304156;
  color: #fff;
  height: 100%;
  overflow-x: hidden;
}

.el-main {
  padding: 20px;
}

.admin-content {
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  padding: 20px;
  min-height: calc(100vh - 80px);
}
</style> 