<template>
  <div class="flex items-center justify-center min-h-screen bg-gray-100">
    <div class="w-full max-w-md bg-white rounded-lg shadow-md p-8">
      <div class="text-center mb-8">
        <h1 class="text-3xl font-bold text-gray-800">校园共享平台</h1>
        <p class="text-gray-600 mt-2">后台管理系统登录</p>
      </div>
      
      <form @submit.prevent="handleLogin">
        <div class="mb-4">
          <label for="username" class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
          <input
            type="text"
            id="username"
            v-model="form.username"
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
            placeholder="请输入用户名"
            required
          />
        </div>
        
        <div class="mb-6">
          <label for="password" class="block text-sm font-medium text-gray-700 mb-1">密码</label>
          <input
            type="password"
            id="password"
            v-model="form.password"
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
            placeholder="请输入密码"
            required
          />
        </div>
        
        <div v-if="errorMessage" class="mb-4 text-red-500 text-sm">
          {{ errorMessage }}
        </div>
        
        <button
          type="submit"
          :disabled="isLoading"
          class="w-full bg-blue-500 text-white py-2 px-4 rounded-md hover:bg-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 transition-colors"
        >
          {{ isLoading ? '登录中...' : '登录' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import request from '../utils/request';

// 定义表单数据类型
interface LoginForm {
  username: string;
  password: string;
}

// 定义登录响应类型
interface LoginResponse {
  code: number;
  message: string;
  data: {
    token: string;
    userId: number;
    username: string;
    nickname: string;
    avatar: string;
    role: number;
    status: number;
    email: string;
    phone: string;
  };
}

// 表单数据
const form = ref<LoginForm>({
  username: '',
  password: ''
});

// 状态管理
const isLoading = ref(false);
const errorMessage = ref('');
const router = useRouter();

// 处理登录
async function handleLogin() {
  isLoading.value = true;
  errorMessage.value = '';
  
  try {
    // 表单验证
    if (!form.value.username.trim()) {
      errorMessage.value = '请输入用户名';
      return;
    }
    if (!form.value.password.trim()) {
      errorMessage.value = '请输入密码';
      return;
    }

    // 调用后端登录API，使用相对路径通过代理访问
    const response = await request.post('/admin/login', {
      username: form.value.username,
      password: form.value.password,
      loginType: 1 // 管理员登录类型
    }, {
      headers: {
        'Content-Type': 'application/json'
      },
      withCredentials: true // 允许携带cookies
    });

    // 处理响应（request拦截器已经处理了code非200的情况）
    // 登录成功，保存token和用户信息到localStorage
    localStorage.setItem('adminToken', response.data.token);
    localStorage.setItem('adminUser', JSON.stringify(response.data));
    
    // 跳转到仪表盘页面
    router.push('/dashboard');
  } catch (error: any) {
    // 处理网络错误或服务器错误
    if (error.response) {
      errorMessage.value = error.response.data?.message || '登录失败，请检查网络连接';
    } else if (error.request) {
      errorMessage.value = '服务器无响应，请稍后重试';
    } else {
      errorMessage.value = error.message || '登录失败，请重试';
    }
    console.error('Login error:', error);
  } finally {
    isLoading.value = false;
  }
}
</script>

<style scoped>
/* 额外的样式可以在这里添加 */
</style>