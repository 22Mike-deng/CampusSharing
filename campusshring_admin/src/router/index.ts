import { createRouter, createWebHistory } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router';
import axios from 'axios';
import LoginView from '../views/LoginView.vue';
import DashboardView from '../views/DashboardView.vue';
import UserManageView from '../views/UserManageView.vue';
import CategoryManageView from '../views/CategoryManageView.vue';
import MaterialManageView from '../views/MaterialManageView.vue';
import TagManageView from '../views/TagManageView.vue';
import ReportManageView from '../views/ReportManageView.vue';
import FeedbackManageView from '../views/FeedbackManageView.vue';
import FileView from '../views/FileView.vue';
import MainLayout from '../layouts/MainLayout.vue';

// 路由配置
const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: MainLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: '/dashboard',
        name: 'dashboard',
        component: DashboardView
      },
      {
        path: '/users',
        name: 'users',
        component: UserManageView
      },
      {
        path: '/categories',
        name: 'categories',
        component: CategoryManageView
      },
      {
        path: '/materials',
        name: 'materials',
        component: MaterialManageView
      },
      {
        path: '/tags',
        name: 'tags',
        component: TagManageView
      },
      {
        path: '/reports',
        name: 'reports',
        component: ReportManageView
      },
      {
        path: '/feedbacks',
        name: 'feedbacks',
        component: FeedbackManageView
      }
    ]
  },
  // 文件查看页面，独立页面，不需要侧边栏
  {
    path: '/file-view',
    name: 'file-view',
    component: FileView,
    meta: { requiresAuth: true }
  }];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// 请求拦截器 - 添加token到请求头
axios.interceptors.request.use(
  config => {
    const token = localStorage.getItem('adminToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器 - 处理token过期等错误
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      // token过期或无效，清除localStorage并重定向到登录页
      localStorage.removeItem('adminToken');
      localStorage.removeItem('adminUser');
      router.push('/login');
    }
    return Promise.reject(error);
  }
);

// 路由守卫
router.beforeEach((to, _from, next) => {
  // 检查是否需要认证
  if (to.matched.some(record => record.meta.requiresAuth)) {
    // 检查localStorage中是否有token
    const token = localStorage.getItem('adminToken');
    
    if (token) {
      // 有token，允许访问
      next();
    } else {
      // 没有token，重定向到登录页
      next({ name: 'login' });
    }
  } else {
    // 如果已经登录，访问登录页时重定向到仪表盘
    if (to.name === 'login' && localStorage.getItem('adminToken')) {
      next({ name: 'dashboard' });
    } else {
      next();
    }
  }
});

export default router;