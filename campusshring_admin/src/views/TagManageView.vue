<template>
  <div class="tag-manage-container">
    <!-- 搜索区域 -->
    <div class="search-container">
      <el-form :model="searchForm" inline>
        <el-form-item label="标签名称">
          <el-input v-model="searchForm.name" placeholder="请输入标签名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="0" />
            <el-option label="禁用" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 操作按钮区域 -->
    <div class="operation-container">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增标签
      </el-button>
      <el-button type="danger" @click="handleBatchDelete" :disabled="selectedTags.length === 0">
        <el-icon><Delete /></el-icon>
        批量删除
      </el-button>
    </div>
    
    <!-- 表格区域 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="tags"
        style="width: 100%"
        @selection-change="selection => selectedTags = selection.map(item => item.id!)"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="标签名称" min-width="150" />
        <el-table-column prop="creator_nickname" label="创建者" width="120" />
        <el-table-column prop="create_time" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.create_time) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
              {{ scope.row.status === 0 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button 
              :type="scope.row.status === 0 ? 'warning' : 'success'" 
              size="small" 
              @click="handleUpdateStatus(scope.row)"
            >
              {{ scope.row.status === 0 ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form
        ref="tagFormRef"
        :model="tagForm"
        :rules="tagFormRules"
        label-width="80px"
      >
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="tagForm.name" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="tagForm.status">
            <el-radio :label="0">启用</el-radio>
            <el-radio :label="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'

// 标签类型定义
interface Tag {
  id?: number
  name: string
  status: number
  createTime?: string
  updateTime?: string
}

// 响应式数据
const loading = ref(false)
const tags = ref<Tag[]>([])
const selectedTags = ref<number[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const tagFormRef = ref<FormInstance>()

// 搜索表单
const searchForm = reactive({
  name: '',
  status: undefined as number | undefined
})

// 分页参数
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 标签表单数据
const tagForm = reactive({
  id: undefined as number | undefined,
  name: '',
  status: 0,
  create_user_id: undefined as number | undefined
})

// 表单验证规则
const tagFormRules = {
  name: [
    { required: true, message: '请输入标签名称', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 获取标签列表
const getTagListData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      name: searchForm.name || undefined,
      status: searchForm.status !== undefined ? searchForm.status : undefined
    }
    
    const response = await request.get('/admin/tag/page', { params })
    // 响应拦截器已经处理了code不为200的情况
    // 需要从response.data中获取实际数据
    if (response.code === 200) {
      tags.value = response.data.records || []
      pagination.total = response.data.total || 0
    }
  } catch (error) {
    console.error('获取标签列表失败:', error)
    ElMessage.error('获取标签列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.pageNum = 1
  getTagListData()
}

// 重置搜索
const resetSearch = () => {
  searchForm.name = ''
  searchForm.status = undefined
  pagination.pageNum = 1
  getTagListData()
}

// 分页大小变化
const handleSizeChange = (val: number) => {
  pagination.pageSize = val
  pagination.pageNum = 1
  getTagListData()
}

// 当前页变化
const handleCurrentChange = (val: number) => {
  pagination.pageNum = val
  getTagListData()
}

// 新增标签
const handleAdd = () => {
  dialogTitle.value = '新增标签'
  dialogVisible.value = true
  // 重置表单
  tagForm.id = undefined
  tagForm.name = ''
  tagForm.status = 0
  
  // 获取当前登录用户ID
  const currentUser = JSON.parse(localStorage.getItem('adminUser') || '{}');
  console.log('当前登录用户信息:', currentUser); // 添加调试信息
  
  // 兼容处理：登录时返回的是userId，详情接口返回的是id
  const userId = currentUser.id || currentUser.userId;
  console.log('获取到的用户ID:', userId); // 添加调试信息
  
  if (!userId) {
    console.error('无法获取当前用户ID');
    ElMessage.error('无法获取当前用户信息，请重新登录');
    return;
  }
  
  tagForm.create_user_id = userId;
  console.log('设置create_user_id为:', userId); // 添加调试信息
}

// 编辑标签
const handleEdit = async (row: Tag) => {
  dialogTitle.value = '编辑标签'
  dialogVisible.value = true
  
  try {
    // 先获取标签详情
    const response = await request.get(`/admin/tag/${row.id}`)
    // 响应拦截器已经处理了code不为200的情况
    if (response.code === 200) {
      // 填充表单
      tagForm.id = response.data.id
      tagForm.name = response.data.name
      tagForm.status = response.data.status
    }
  } catch (error) {
    console.error('获取标签详情失败:', error)
    ElMessage.error('获取标签详情失败')
    dialogVisible.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!tagFormRef.value) return
  
  await tagFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let response
        if (tagForm.id) {
          // 更新标签 - 不包含create_user_id
          const updateData = {
            id: tagForm.id,
            name: tagForm.name,
            status: tagForm.status
          }
          console.log('更新标签数据:', updateData)
          response = await request.put('/admin/tag', updateData)
        } else {
          // 新增标签 - 包含create_user_id
          console.log('新增标签数据:', tagForm)
          console.log('tagForm.create_user_id:', tagForm.create_user_id)
          response = await request.post('/admin/tag', tagForm)
        }
        
        if (response.code === 200) {
          ElMessage.success(response.msg || (tagForm.id ? '更新成功' : '添加成功'))
          dialogVisible.value = false
          getTagListData()
        }
      } catch (error) {
        console.error('操作失败:', error)
        ElMessage.error('操作失败')
      }
    }
  })
}

// 更新状态
const handleUpdateStatus = async (row: Tag) => {
  const newStatus = row.status === 0 ? 1 : 0
  const statusText = newStatus === 0 ? '启用' : '禁用'
  
  try {
    const response = await request.put(`/admin/tag/${row.id}/status?status=${newStatus}`)
    if (response.code === 200) {
      ElMessage.success(response.msg || `${statusText}成功`)
      getTagListData()
    }
  } catch (error) {
    console.error(`${statusText}失败:`, error)
    ElMessage.error(`${statusText}失败`)
  }
}

// 删除标签
const handleDelete = async (row: Tag) => {
  try {
    await ElMessageBox.confirm('确定要删除该标签吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await request.delete(`/admin/tag/${row.id}`)
    if (response.code === 200) {
      ElMessage.success(response.msg || '删除成功')
      getTagListData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 批量删除标签
const handleBatchDelete = async () => {
  if (selectedTags.value.length === 0) {
    ElMessage.warning('请选择要删除的标签')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除选中的标签吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await request.delete('/admin/tag/batch', { data: selectedTags.value })
    if (response.code === 200) {
      ElMessage.success(response.msg || '批量删除成功')
      selectedTags.value = []
      getTagListData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 对话框关闭事件
const handleDialogClose = () => {
  if (tagFormRef.value) {
    tagFormRef.value.resetFields()
  }
}

// 格式化日期
const formatDate = (date: string) => {
  if (!date) return ''
  return new Date(date).toLocaleString()
}

// 初始化
onMounted(() => {
  getTagListData()
})
</script>

<style scoped>
.tag-manage-container {
  padding: 20px;
}

.search-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.operation-container {
  margin-bottom: 20px;
}

.table-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>