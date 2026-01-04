<script setup lang="ts">
// 用户管理页面
import { ref, reactive, onMounted, inject } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import request from '../utils/request';

// 用户数据接口定义
interface UserResponseDTO {
  id: number;
  username: string;
  nickname: string;
  avatar: string;
  gender: number;
  birthDate: any;
  email: string;
  phone: string;
  roleName: string;
  status: number;
  statusName: string;
  createTime: any;
  lastLoginTime: any;
}

// 上传相关配置
const uploadUrl = ref('/api/admin/user/avatar/upload')
const uploadHeaders = ref({
  'Authorization': 'Bearer ' + (localStorage.getItem('adminToken') || '')
})

// 获取父组件提供的刷新用户信息方法
const refreshUserInfo: any = inject('refreshUserInfo');

// 头像上传前的验证
const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg'
  const isPNG = file.type === 'image/png'
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isJPG && !isPNG) {
    ElMessage.error('上传头像图片只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('上传头像图片大小不能超过 5MB!')
    return false
  }
  return true
}

// 头像上传成功回调
const handleAvatarSuccess = (response) => {
  console.log('头像上传响应:', response); // 添加调试信息
  if (response.code === 200) {
    userForm.avatar = response.data
    ElMessage.success('头像上传成功')
    
    // 如果是当前登录用户更新头像，更新localStorage中的用户信息并刷新MainLayout中的用户信息
    const currentUser = JSON.parse(localStorage.getItem('adminUser') || '{}');
    console.log('当前登录用户:', currentUser); // 添加调试信息
    console.log('正在编辑的用户ID:', userForm.id); // 添加调试信息
    
    // 兼容处理：登录时返回的是userId，详情接口返回的是id
    const currentUserId = currentUser.id || currentUser.userId;
    
    if (currentUserId === userForm.id) {
      // 直接调用refreshUserInfo函数，从后端获取最新用户信息
      console.log('调用refreshUserInfo函数，从后端获取最新用户信息'); // 添加调试信息
      refreshUserInfo && refreshUserInfo();
    }
  } else {
    ElMessage.error(response.msg || '头像上传失败')
  }
}

// 头像上传失败回调
const handleAvatarError = (error) => {
  console.error('头像上传错误:', error); // 添加调试信息
  ElMessage.error('头像上传失败，请检查网络连接或文件大小')
}

// 获取系统默认头像列表
const defaultAvatars = ref([])
const avatarDialogVisible = ref(false)

// 获取默认头像
const getDefaultAvatars = async () => {
  try {
    const response = await request.get('/admin/user/default-avatars')
    if (response.code === 200) {
      defaultAvatars.value = response.data
    } else {
      ElMessage.error('获取默认头像失败')
    }
  } catch (error) {
    console.error('获取默认头像错误:', error)
    ElMessage.error('获取默认头像失败')
  }
}

// 打开头像选择对话框
const openAvatarDialog = () => {
  avatarDialogVisible.value = true
  if (defaultAvatars.value.length === 0) {
    getDefaultAvatars()
  }
}

// 选择默认头像
const selectDefaultAvatar = (avatarUrl) => {
  userForm.avatar = avatarUrl
  avatarDialogVisible.value = false
  ElMessage.success('已选择默认头像')
  
  // 如果是当前登录用户更新头像，更新localStorage中的用户信息并刷新MainLayout中的用户信息
  const currentUser = JSON.parse(localStorage.getItem('adminUser') || '{}');
  console.log('当前登录用户:', currentUser); // 添加调试信息
  console.log('正在编辑的用户ID:', userForm.id); // 添加调试信息
  
  // 兼容处理：登录时返回的是userId，详情接口返回的是id
  const currentUserId = currentUser.id || currentUser.userId;
  
  if (currentUserId === userForm.id) {
    // 直接调用refreshUserInfo函数，从后端获取最新用户信息
    console.log('调用refreshUserInfo函数，从后端获取最新用户信息'); // 添加调试信息
    refreshUserInfo && refreshUserInfo();
  }
}

// 查询参数
const queryParams = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  role: undefined,
  status: undefined,
  pageNum: 1,
  pageSize: 5
});

// 分页数据
const userList = ref<UserResponseDTO[]>([]);
const total = ref(0);
const loading = ref(false);

// 统计数据
const statistics = reactive({
  total: 0,
  normal: 0,
  muted: 0,
  banned: 0,
  admin: 0,
  regular: 0
});

// 表单数据
const userForm = reactive({
  id: undefined as number | undefined,
  username: '',
  nickname: '',
  password: '',
  avatar: '',
  gender: 2,
  birthDate: '',
  email: '',
  phone: '',
  role: 0,
  status: 0
});

// 存储原始头像，用于比较是否有变化
const userFormOriginalAvatar = ref('');

// 弹窗控制
const dialogVisible = ref(false);
const dialogTitle = ref('');
const selectedUsers = ref<number[]>([]);

// 角色列表
const roleOptions = [
  { label: '普通用户', value: 0 },
  { label: '管理员', value: 1 }
];

// 状态选项
const statusOptions = [
  { label: '正常', value: 0 },
  { label: '禁言', value: 1 },
  { label: '封禁', value: 2 }
];

// 性别选项
const genderOptions = [
  { label: '男', value: 0 },
  { label: '女', value: 1 },
  { label: '未知', value: 2 }
];

// 获取用户列表
const getUserList = async () => {
  loading.value = true;
    try {
      const response = await request.get('/admin/user/page', { params: queryParams });
      // 响应拦截器已经处理了非200的情况，并返回了data部分
      userList.value = response.data?.records || [];
      total.value = response.data?.total || 0;
      
      // 计算统计数据
      calculateStatistics(response.data?.records || [], response.data?.total || 0);
      
      // 获取完整的统计数据
      getFullStatistics();
    } catch (error) {
      // 错误已经在拦截器中处理
      console.error('获取用户列表失败:', error);
    } finally {
      loading.value = false;
    }
};

// 计算统计数据
const calculateStatistics = (data: UserResponseDTO[], totalCount: number) => {
  // 使用总记录数而不是当前页面记录数
  statistics.total = totalCount
  
  // 注意：其他统计数据将在getFullStatistics中计算
  // 这里不再重复计算，避免数据不一致
};

// 获取完整的统计数据
const getFullStatistics = async () => {
  try {
    // 获取所有用户数据用于统计
    const response = await request.get('/admin/user/page', {
      params: {
        pageNum: 1,
        pageSize: 10000 // 设置一个足够大的值来获取所有数据
      }
    });
    
    const allUsers = response.data?.records || [];
    
    // 计算各种统计数据
    statistics.normal = allUsers.filter(item => item.status === 0).length;
    statistics.muted = allUsers.filter(item => item.status === 1).length;
    statistics.banned = allUsers.filter(item => item.status === 2).length;
    statistics.admin = allUsers.filter(item => item.roleName === '管理员').length;
    statistics.regular = allUsers.filter(item => item.roleName === '普通用户').length;
  } catch (error) {
    console.error('获取完整统计数据失败:', error);
  }
};

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1;
  getUserList();
};

// 重置搜索
const handleReset = () => {
  Object.assign(queryParams, {
    username: '',
    nickname: '',
    email: '',
    phone: '',
    role: undefined,
    status: undefined,
    pageNum: 1,
    pageSize: 10
  });
  getUserList();
};

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size;
  getUserList();
};

const handleCurrentChange = (current: number) => {
  queryParams.pageNum = current;
  getUserList();
};

// 打开新增用户弹窗
const openAddUserDialog = () => {
  // 更新上传请求头，确保使用最新的token
  uploadHeaders.value = {
    'Authorization': 'Bearer ' + (localStorage.getItem('adminToken') || '')
  };
  
  resetForm();
  dialogTitle.value = '新增用户';
  dialogVisible.value = true;
};

// 打开编辑用户弹窗
const openEditUserDialog = async (id: number) => {
  try {
    // 更新上传请求头，确保使用最新的token
    uploadHeaders.value = {
      'Authorization': 'Bearer ' + (localStorage.getItem('adminToken') || '')
    };
    
    const response = await request.get(`/admin/user/${id}`);
    // 响应拦截器已经处理了非200的情况，并返回了data部分
    const user = response.data;
    Object.assign(userForm, {
      id: user.id,
      username: user.username,
      nickname: user.nickname,
      avatar: user.avatar || '',
      gender: user.gender !== undefined ? user.gender : 2,
      birthDate: user.birthDate || '',
      email: user.email,
      phone: user.phone,
      role: user.role || 0,
      status: user.status
    });
    userFormOriginalAvatar.value = user.avatar || ''; // 保存原始头像
    dialogTitle.value = '编辑用户';
    dialogVisible.value = true;
  } catch (error) {
    // 错误已经在拦截器中处理
    console.error('获取用户详情失败:', error);
  }
};

// 重置表单
const resetForm = () => {
  Object.assign(userForm, {
    id: undefined,
    username: '',
    nickname: '',
    password: '',
    avatar: '',
    gender: 2,
    birthDate: '',
    email: '',
    phone: '',
    role: 0,
    status: 0
  });
  userFormOriginalAvatar.value = ''; // 重置原始头像
};

// 保存用户
  const saveUser = async () => {
    // 表单验证
    if (!userForm.username.trim()) {
      ElMessage.warning('请输入用户名');
      return;
    }
    if (!userForm.id && !userForm.password) {
      ElMessage.warning('新增用户请输入密码');
      return;
    }
    if (userForm.password && userForm.password.length < 6) {
      ElMessage.warning('密码长度不能少于6位');
      return;
    }
    if (userForm.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(userForm.email)) {
      ElMessage.warning('请输入正确的邮箱格式');
      return;
    }

    try {
      if (userForm.id) {
        // 更新用户信息
        await request.put('/admin/user', userForm);
        
        // 如果有头像更新，单独调用头像更新接口
        if (userForm.avatar && userForm.avatar !== userFormOriginalAvatar.value) {
          await request.put(`/admin/user/${userForm.id}/avatar`, null, {
            params: { avatar: userForm.avatar }
          });
        }
      } else {
        // 新增用户
        await request.post('/admin/user', userForm);
      }
      
      // 响应拦截器已经处理了非200的情况
      ElMessage.success('操作成功');
      dialogVisible.value = false;
      getUserList();
      
      // 如果是当前登录用户更新信息，刷新MainLayout中的用户信息
      const currentUser = JSON.parse(localStorage.getItem('adminUser') || '{}');
      // 兼容处理：登录时返回的是userId，详情接口返回的是id
      const currentUserId = currentUser.id || currentUser.userId;
      
      if (currentUserId === userForm.id) {
        console.log('当前登录用户信息已更新，调用refreshUserInfo从后端获取最新数据'); // 添加调试信息
        // 直接调用refreshUserInfo函数，从后端获取最新用户信息
        refreshUserInfo && refreshUserInfo();
      }
    } catch (error) {
      // 错误已经在拦截器中处理
      console.error('保存用户失败:', error);
    }
  };

// 删除用户
  const deleteUser = async (id: number) => {
    try {
      await ElMessageBox.confirm('确定要删除该用户吗？', '确认删除', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      });
      
      await request.delete(`/admin/user/${id}`);
      // 响应拦截器已经处理了非200的情况
      ElMessage.success('删除成功');
      getUserList();
    } catch (error: any) {
      if (error.toString() !== 'Error: cancel') {
        // 错误已经在拦截器中处理，但需要捕获MessageBox的取消错误
        console.error('删除用户失败:', error);
      }
    }
  };

// 批量删除
  const batchDelete = async () => {
    if (selectedUsers.value.length === 0) {
      ElMessage.warning('请选择要删除的用户');
      return;
    }
    
    try {
      await ElMessageBox.confirm(`确定要删除选中的 ${selectedUsers.value.length} 个用户吗？`, '确认删除', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      });
      
      await request.delete('/admin/user/batch', { data: selectedUsers.value });
      // 响应拦截器已经处理了非200的情况
      ElMessage.success('批量删除成功');
      selectedUsers.value = [];
      getUserList();
    } catch (error: any) {
      if (error.toString() !== 'Error: cancel') {
        // 错误已经在拦截器中处理，但需要捕获MessageBox的取消错误
        console.error('批量删除用户失败:', error);
      }
    }
  };

// 更新用户状态
  const updateUserStatus = async (id: number, currentStatus: number) => {
    // 正常状态(0)切换到禁言(1)，非0状态切换到正常(0)
    const newStatus = currentStatus === 0 ? 1 : 0;
    const statusText = currentStatus === 0 ? '禁言' : '恢复正常';
    
    try {
      await ElMessageBox.confirm(`确定要${statusText}该用户吗？`, '确认操作', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      });
      
      await request.put(`/admin/user/${id}/status/${newStatus}`);
      // 响应拦截器已经处理了非200的情况
      ElMessage.success(`用户${statusText}成功`);
      getUserList();
    } catch (error: any) {
      if (error.toString() !== 'Error: cancel') {
        // 错误已经在拦截器中处理，但需要捕获MessageBox的取消错误
        console.error('更新用户状态失败:', error);
      }
    }
  };

// 表格选择变化
const handleSelectionChange = (selection: any[]) => {
  selectedUsers.value = selection.map(item => item.id);
};

// 格式化性别显示
const formatGender = (gender: number) => {
  switch(gender) {
    case 0: return '男';
    case 1: return '女';
    case 2: return '未知';
    default: return '未知';
  }
};

// 格式化出生日期
const formatDate = (dateValue: any) => {
  if (!dateValue) return '-';
  let date: Date;
  
  // 如果是字符串，尝试解析
  if (typeof dateValue === 'string') {
    // 处理已经格式化的字符串
    if (dateValue.includes('-') && dateValue.length === 10) {
      return dateValue;
    }
    date = new Date(dateValue);
  } else {
    // 如果是Date对象或其他类型，直接转换为Date
    date = new Date(dateValue);
  }
  
  // 检查日期是否有效
  if (isNaN(date.getTime())) return '-';
  
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
};

// 格式化日期时间
const formatDateTime = (dateTimeValue: any) => {
  if (!dateTimeValue) return '-';
  let date: Date;
  
  // 如果是字符串，尝试解析
  if (typeof dateTimeValue === 'string') {
    // 处理已经格式化的字符串
    if (dateTimeValue.includes('-') && dateTimeValue.includes(':')) {
      return dateTimeValue;
    }
    date = new Date(dateTimeValue);
  } else {
    // 如果是Date对象或其他类型，直接转换为Date
    date = new Date(dateTimeValue);
  }
  
  // 检查日期是否有效
  if (isNaN(date.getTime())) return '-';
  
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}:${String(date.getSeconds()).padStart(2, '0')}`;
};

// 获取头像URL
const getAvatarUrl = (avatar: string) => {
  if (!avatar) return '';
  
  // 如果是默认头像路径（/default-avatar/），直接返回（已通过Vite代理配置）
  if (avatar.startsWith('/default-avatar/')) {
    return avatar;
  }
  
  // 如果是上传的头像路径（/avatar/），直接返回（已通过Vite代理配置）
  if (avatar.startsWith('/avatar/')) {
    // 添加时间戳避免缓存问题
    const timestamp = new Date().getTime();
    return `${avatar}?t=${timestamp}`;
  }
  
  // 旧的uploads/路径格式，也处理一下
  if (avatar.startsWith('uploads/')) {
    return `/api/${avatar}`;
  }
  
  // 如果已经是完整URL，直接返回
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    // 添加时间戳避免缓存问题
    const timestamp = new Date().getTime();
    return `${avatar}?t=${timestamp}`;
  }
  
  // 其他情况，假设是相对路径，直接返回
  return avatar;
};

// 初始加载
onMounted(() => {
  getUserList();
});
</script>

<template>
  <div class="user-manage-container">
    <h2 class="page-title">用户管理</h2>
    
    <!-- 统计卡片区域 -->
    <div class="statistics-container">
      <el-row :gutter="20">
        <el-col :span="4">
          <el-card class="statistics-card">
            <div class="statistics-item">
              <div class="statistics-value">{{ statistics.total }}</div>
              <div class="statistics-label">用户总数</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="statistics-card">
            <div class="statistics-item">
              <div class="statistics-value">{{ statistics.normal }}</div>
              <div class="statistics-label">正常用户</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="statistics-card">
            <div class="statistics-item">
              <div class="statistics-value">{{ statistics.muted }}</div>
              <div class="statistics-label">禁言用户</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="statistics-card">
            <div class="statistics-item">
              <div class="statistics-value">{{ statistics.banned }}</div>
              <div class="statistics-label">封禁用户</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="statistics-card">
            <div class="statistics-item">
              <div class="statistics-value">{{ statistics.admin }}</div>
              <div class="statistics-label">管理员</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="statistics-card">
            <div class="statistics-item">
              <div class="statistics-value">{{ statistics.regular }}</div>
              <div class="statistics-label">普通用户</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 搜索和操作区 -->
    <div class="search-bar">
      <div class="search-fields">
        <el-input
          v-model="queryParams.username"
          placeholder="用户名"
          class="search-input"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-input
          v-model="queryParams.nickname"
          placeholder="昵称"
          class="search-input"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-input
          v-model="queryParams.email"
          placeholder="邮箱"
          class="search-input"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="queryParams.role"
          placeholder="角色"
          class="search-select"
          clearable
        >
          <el-option
            v-for="option in roleOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-select
          v-model="queryParams.status"
          placeholder="状态"
          class="search-select"
          clearable
        >
          <el-option
            v-for="option in statusOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
        <el-button type="primary" @click="handleSearch" icon="el-icon-search">搜索</el-button>
        <el-button @click="handleReset" icon="el-icon-refresh">重置</el-button>
      </div>
      <div class="action-buttons">
        <el-button type="primary" @click="openAddUserDialog" icon="el-icon-plus">新增用户</el-button>
        <el-button type="danger" @click="batchDelete" icon="el-icon-delete" :disabled="selectedUsers.length === 0">批量删除</el-button>
      </div>
    </div>
    
    <!-- 用户列表 -->
    <el-table
      v-loading="loading"
      :data="userList"
      style="width: 100%"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="用户ID" width="80" />
      <el-table-column label="头像" width="80">
        <template #default="{ row }">
          <el-avatar :src="getAvatarUrl(row.avatar)" :size="50" shape="circle">
            {{ row.nickname ? row.nickname.charAt(0).toUpperCase() : 'U' }}
          </el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column label="性别" width="80">
        <template #default="{ row }">
          {{ formatGender(row.gender) }}
        </template>
      </el-table-column>
      <el-table-column label="出生日期" width="120">
        <template #default="{ row }">
          {{ formatDate(row.birthDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="roleName" label="角色" />
      <el-table-column prop="statusName" label="状态" />
      <el-table-column label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="最后登录时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.lastLoginTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="openEditUserDialog(row.id)">编辑</el-button>
          <el-button 
            :type="row.status === 0 ? 'danger' : 'success'"
            size="small"
            @click="updateUserStatus(row.id, row.status)"
          >
            {{ row.status === 0 ? '禁言' : '恢复正常' }}
          </el-button>
          <el-button type="danger" size="small" @click="deleteUser(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[5, 10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 用户表单弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      center
    >
      <el-form :model="userForm" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" :disabled="!!userForm.id" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码（编辑时可不填）" show-password />
        </el-form-item>
        <el-form-item label="头像" prop="avatar">
          <div class="avatar-container">
            <el-upload
              class="avatar-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :on-error="handleAvatarError"
              :before-upload="beforeAvatarUpload"
              name="file"
            >
              <img v-if="userForm.avatar" :src="getAvatarUrl(userForm.avatar)" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <el-button 
              type="primary" 
              size="small" 
              @click="openAvatarDialog"
              style="margin-left: 10px;"
            >
              选择系统头像
            </el-button>
          </div>
          <div class="avatar-tip">
            <p>支持jpg、png格式，大小不超过5MB</p>
          </div>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="userForm.gender" placeholder="请选择性别">
            <el-option
              v-for="option in genderOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker
            v-model="userForm.birthDate"
            type="date"
            placeholder="请选择出生日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色">
            <el-option
              v-for="option in roleOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="userForm.status" placeholder="请选择状态">
            <el-option
              v-for="option in statusOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveUser">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 系统头像选择对话框 -->
    <el-dialog
      v-model="avatarDialogVisible"
      title="选择系统头像"
      width="80%"
      center
    >
      <div class="avatar-grid">
        <div 
          v-for="(avatar, index) in defaultAvatars" 
          :key="index"
          class="avatar-item"
          @click="selectDefaultAvatar(avatar)"
        >
          <img :src="getAvatarUrl(avatar)" :alt="'头像' + (index + 1)" />
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="avatarDialogVisible = false">取消</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.user-manage-container {
  height: 100%;
  padding-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 24px 0;
  color: #333;
}

/* 统计卡片样式 */
.statistics-container {
  margin-bottom: 20px;
}

.statistics-card {
  text-align: center;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.statistics-item {
  padding: 10px 0;
}

.statistics-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 5px;
}

.statistics-label {
  font-size: 14px;
  color: #909399;
}

.search-bar {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.search-fields {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.search-input {
  width: 200px;
}

.search-select {
  width: 150px;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

/* 操作列按钮样式 */
.el-table-fixed-column--right .el-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .search-fields {
    flex-direction: column;
  }
  
  .search-input,
  .search-select {
    width: 100%;
  }
  
  .action-buttons {
    justify-content: center;
  }
}

/* 头像上传样式 */
.avatar-uploader {
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader:hover {
  border-color: var(--el-color-primary);
}

.avatar-container {
  display: flex;
  align-items: center;
}

.avatar-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 15px;
  max-height: 400px;
  overflow-y: auto;
  padding: 10px;
}

.avatar-item {
  width: 100px;
  height: 100px;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.3s;
}

.avatar-item:hover {
  border-color: var(--el-color-primary);
  transform: scale(1.05);
}

.avatar-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
  line-height: 100px;
}

.avatar {
  width: 100px;
  height: 100px;
  display: block;
  object-fit: cover;
}

.avatar-tip {
  margin-top: 5px;
  font-size: 12px;
  color: #999;
}
</style>