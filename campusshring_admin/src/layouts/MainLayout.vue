<script setup lang="ts">
// 主布局组件，包含侧边栏和主内容区域
import Sidebar from '../components/Sidebar.vue';
import { ref, provide, onMounted, onUnmounted } from 'vue';
import request from '../utils/request';

// 侧边栏折叠状态
const sidebarCollapsed = ref(false);

// 切换侧边栏折叠状态
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value;
};

// 获取当前登录用户信息
const currentUser = ref(JSON.parse(localStorage.getItem('adminUser') || '{}'));

// 头像刷新键，用于强制重新渲染头像组件
const avatarKey = ref(Date.now());

// 监听localStorage的变化，更新当前用户信息
const updateCurrentUser = () => {
  currentUser.value = JSON.parse(localStorage.getItem('adminUser') || '{}');
};

// 初始化时获取用户信息
updateCurrentUser();

// 组件挂载时从后端获取最新用户信息
onMounted(() => {
  refreshUserInfo();
});

// 创建一个强制刷新的函数
let forceRefreshTimer: number | null = null;

// 刷新当前用户信息
const refreshUserInfo = async () => {
  // console.log('刷新用户信息'); // 添加调试信息
  
  try {
    // 从localStorage获取当前用户ID
    const currentUserData = JSON.parse(localStorage.getItem('adminUser') || '{}');
    // console.log('当前用户数据:', currentUserData); // 添加调试信息
    
    // 兼容处理：登录时返回的是userId，详情接口返回的是id
    const userId = currentUserData.id || currentUserData.userId;
    // console.log('当前用户ID:', userId); // 添加调试信息
    
    if (!userId) {
      console.error('无法获取当前用户ID');
      return;
    }
    
    // 调用后端接口获取最新用户信息
    // console.log('开始请求后端接口:', `/admin/user/${userId}`); // 添加调试信息
    const response = await request.get(`/admin/user/${userId}`);
    // console.log('后端接口响应:', response); // 添加调试信息
    
    if (response.code === 200) {
      // 更新localStorage中的用户信息
      localStorage.setItem('adminUser', JSON.stringify(response.data));
      // console.log('更新localStorage中的用户信息:', response.data); // 添加调试信息
      
      // 直接更新用户信息，不在这里处理缓存问题
      // 缓存问题由getAvatarUrl函数统一处理
      currentUser.value = response.data;
      // console.log('更新currentUser.value:', currentUser.value); // 添加调试信息
      
      // 更新头像键，强制重新渲染头像组件
      avatarKey.value = Date.now();
      // console.log('更新avatarKey:', avatarKey.value); // 添加调试信息
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
    // 如果API调用失败，回退到localStorage方式
    const userData = JSON.parse(localStorage.getItem('adminUser') || '{}');
    currentUser.value = userData;
  }
  
  // 如果有之前的定时器，清除它
  if (forceRefreshTimer) {
    clearTimeout(forceRefreshTimer);
  }
  
  // 设置一个定时器，确保更新生效
  forceRefreshTimer = setTimeout(() => {
    // 再次检查并更新
    const latestUserData = JSON.parse(localStorage.getItem('adminUser') || '{}');
    if (JSON.stringify(latestUserData) !== JSON.stringify(currentUser.value)) {
      currentUser.value = latestUserData;
      //console.log('定时器更新currentUser.value:', currentUser.value); // 添加调试信息
      
      // 更新头像键，强制重新渲染头像组件
      avatarKey.value = Date.now();
      // console.log('定时器更新avatarKey:', avatarKey.value); // 添加调试信息
    }
  }, 100);
};

// 获取头像URL
const getAvatarUrl = (avatar: string) => {
  // console.log('获取头像URL, 原始头像路径:', avatar); // 添加调试信息
  
  if (!avatar) {
    console.log('头像为空，返回空字符串'); // 添加调试信息
    return '';
  }
  
  // 如果是默认头像路径（/default-avatar/），直接返回（已通过Vite代理配置）
  if (avatar.startsWith('/default-avatar/')) {
    // console.log('默认头像路径，直接返回:', avatar); // 添加调试信息
    return avatar;
  }
  
  // 如果是上传的头像路径（/avatar/），直接返回（已通过Vite代理配置）
  if (avatar.startsWith('/avatar/')) {
    // 添加时间戳避免缓存问题，使用随机数确保每次都不同
    const timestamp = new Date().getTime() + Math.random();
    const url = `${avatar}?t=${timestamp}`;
    // console.log('上传头像路径，添加时间戳:', url); // 添加调试信息
    return url;
  }
  
  // 如果是旧的uploads/路径格式，也处理一下
  if (avatar.startsWith('uploads/')) {
    const timestamp = new Date().getTime() + Math.random();
    const url = `/api/${avatar}?t=${timestamp}`;
    // console.log('旧格式头像路径，添加时间戳:', url); // 添加调试信息
    return url;
  }
  
  // 如果是相对路径（不以/开头），添加/api前缀
  if (!avatar.startsWith('/') && !avatar.startsWith('http://') && !avatar.startsWith('https://')) {
    const timestamp = new Date().getTime() + Math.random();
    const url = `/api/${avatar}?t=${timestamp}`;
    // console.log('相对路径，添加前缀和时间戳:', url); // 添加调试信息
    return url;
  }
  
  // 如果是完整URL，直接返回
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    // 添加时间戳避免缓存问题，使用随机数确保每次都不同
    const timestamp = new Date().getTime() + Math.random();
    const url = `${avatar}?t=${timestamp}`;
    // console.log('完整URL头像，添加时间戳:', url); // 添加调试信息
    return url;
  }
  
  // 其他情况，假设是绝对路径，添加时间戳
  const timestamp = new Date().getTime() + Math.random();
  const url = `${avatar}?t=${timestamp}`;
  // console.log('绝对路径，添加时间戳:', url); // 添加调试信息
  return url;
};

// 退出登录
const logout = () => {
  localStorage.removeItem('adminToken');
  localStorage.removeItem('adminUser');
  window.location.href = '/login';
};

// 提供刷新用户信息的方法给子组件
provide('refreshUserInfo', refreshUserInfo);

// 组件卸载时清理定时器
onUnmounted(() => {
  if (forceRefreshTimer) {
    clearTimeout(forceRefreshTimer);
  }
});
</script>

<template>
  <div class="main-layout">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-left">
        <button class="menu-toggle" @click="toggleSidebar">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M3 12H21M3 6H21M3 18H21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        <h1 class="logo">校园资料分享平台后台管理</h1>
      </div>
      <div class="header-right">
        <!-- 用户头像 -->
        <div class="user-avatar">
          <el-avatar :src="getAvatarUrl(currentUser.avatar)" :key="avatarKey" :size="36" shape="circle">
            {{ currentUser.username ? currentUser.username.charAt(0).toUpperCase() : 'A' }}
          </el-avatar>
        </div>
        <span class="user-info">{{ currentUser.username }}</span>
        <button class="logout-btn" @click="logout">退出</button>
      </div>
    </header>
    
    <div class="layout-content">
      <!-- 侧边栏 -->
      <Sidebar :collapsed="sidebarCollapsed" />
      
      <!-- 主内容区域 -->
      <main class="main-content" :class="{ 'sidebar-collapsed': sidebarCollapsed }">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.main-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  padding: 0 20px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.menu-toggle {
  background: none;
  border: none;
  cursor: pointer;
  color: #333;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.menu-toggle:hover {
  background-color: #f5f5f5;
}

.logo {
  font-size: 20px;
  font-weight: 600;
  margin: 0;
  color: #1890ff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-avatar {
  display: flex;
  align-items: center;
}

.user-info {
  color: #666;
}

.logout-btn {
  padding: 6px 16px;
  background-color: #fff;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.logout-btn:hover {
  color: #1890ff;
  border-color: #1890ff;
}

.layout-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.main-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  transition: all 0.3s;
}

.main-content.sidebar-collapsed {
  margin-left: 64px;
}
</style>