<script setup lang="ts">
// 侧边栏组件，包含导航菜单
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';

// 定义折叠状态属性
defineProps<{
  collapsed: boolean;
}>();

const route = useRoute();
const router = useRouter();

// 菜单配置
const menuItems = [
  {
    key: 'dashboard',
    path: '/dashboard',
    title: '仪表盘',
    icon: '📊'
  },
  {
    key: 'users',
    path: '/users',
    title: '用户管理',
    icon: '👥'
  },
  {
    key: 'categories',
    path: '/categories',
    title: '分类管理',
    icon: '📂'
  },
  {
    key: 'materials',
    path: '/materials',
    title: '资料管理',
    icon: '📚'
  },
  {
    key: 'tags',
    path: '/tags',
    title: '标签管理',
    icon: '🏷️'
  },
  {    
    key: 'reports',
    path: '/reports',    
    title: '举报管理',    
    icon: '⚠️'  
  },  
  {    
    key: 'feedbacks',    
    path: '/feedbacks',    
    title: '反馈管理',    
    icon: '💬'  
  }
];

// 计算当前激活的菜单
const activeKey = computed(() => {
  const currentPath = route.path;
  return menuItems.find(item => currentPath.includes(item.path))?.key || '';
});

// 导航到指定路由
const navigateTo = (path: string) => {
  router.push(path);
};
</script>

<template>
  <aside class="sidebar" :class="{ 'collapsed': collapsed }">
    <nav class="menu">
      <ul class="menu-list">
        <li 
          v-for="item in menuItems" 
          :key="item.key"
          class="menu-item"
          :class="{ 'active': activeKey === item.key }"
          @click="navigateTo(item.path)"
        >
          <div class="menu-item-content">
            <span class="menu-icon">{{ item.icon }}</span>
            <span v-if="!collapsed" class="menu-title">{{ item.title }}</span>
          </div>
        </li>
      </ul>
    </nav>
  </aside>
</template>

<style scoped>
.sidebar {
  width: 240px;
  background-color: #001529;
  color: #fff;
  transition: all 0.3s;
  overflow: hidden;
}

.sidebar.collapsed {
  width: 64px;
}

.menu {
  height: 100%;
}

.menu-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.menu-item {
  cursor: pointer;
  transition: all 0.2s;
}

.menu-item:hover {
  background-color: #1890ff;
}

.menu-item.active {
  background-color: #1890ff;
  border-right: 3px solid #fff;
}

.menu-item-content {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  gap: 12px;
}

.menu-icon {
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
}

.menu-title {
  flex: 1;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    width: 64px;
  }
  
  .menu-title {
    display: none;
  }
}
</style>