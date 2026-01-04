import axios from 'axios';
import { ElMessage } from 'element-plus';

// 创建axios实例
const request = axios.create({
  baseURL: '/api', // 设置基础URL
  timeout: 10000, // 请求超时时间
  withCredentials: true // 允许携带cookies
});

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 从localStorage中获取token
    const token = localStorage.getItem('adminToken');
    // 如果token存在，添加到请求头
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    console.error('请求错误:', error);
    return Promise.reject(error);
  }
);

// 响应拦截器
request.interceptors.response.use(
  response => {
    // 检查responseType
    if (response.config.responseType === 'blob' || 
        response.config.responseType === 'arraybuffer' || 
        response.config.responseType === 'text') {
      // 如果是blob、arraybuffer或text类型，直接返回完整的响应对象
      return response;
    }
    
    // 检查后端返回的code
    const res = response.data;
    
    // 如果后端返回的code不是200，则认为是错误
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败');
      return Promise.reject(new Error(res.message || '请求失败'));
    }
    
    // 返回后端data部分
    return res;
  },
  error => {
    console.error('响应错误:', error);
    
    // 处理不同类型的错误
    if (error.response) {
      switch (error.response.status) {
        case 401:
          ElMessage.error('未授权，请重新登录');
          localStorage.removeItem('adminToken');
          localStorage.removeItem('adminUser');
          window.location.href = '/login';
          break;
        case 403:
          ElMessage.error('拒绝访问');
          break;
        case 404:
          ElMessage.error('请求的资源不存在');
          break;
        case 500:
          ElMessage.error('服务器内部错误');
          break;
        default:
          ElMessage.error(error.response.data?.message || '请求失败');
      }
    } else if (error.request) {
      ElMessage.error('服务器无响应');
    } else {
      ElMessage.error(error.message || '请求失败');
    }
    
    return Promise.reject(error);
  }
);

export default request;