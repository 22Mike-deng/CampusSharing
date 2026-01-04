<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

// 分类响应接口定义
interface CategoryResponse {
  id: number
  name: string
  parentId: number
  sortOrder: number
  createTime: string
  updateTime: string
  status: number
  statusName: string
  parentName: string
  children?: CategoryResponse[]
  materialCount?: number
}

// 查询参数
const queryParams = reactive({
  name: '',
  parentId: undefined,
  status: undefined,
  pageNum: 1,
  pageSize: 10
})

// 分类列表数据
const categoryList = ref<CategoryResponse[]>([])
const total = ref(0)
const loading = ref(false)

// 统计数据
const statistics = reactive({
  total: 0,
  enabled: 0,
  disabled: 0,
  parentCategories: 0,
  childCategories: 0
})

// 表单数据
const categoryForm = reactive({
  id: null,
  name: '',
  parentId: 0,
  sortOrder: 0,
  status: 0
})

// 弹窗控制
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')

// 选项数据
const statusOptions = [
  { label: '启用', value: 0 },
  { label: '禁用', value: 1 }
]

// 父分类选项
const parentOptions = ref<CategoryResponse[]>([])

// 获取完整统计数据
const getFullStatistics = async () => {
  try {
    // 获取所有分类数据用于统计
    const response = await request.get('/admin/category/page', { 
      params: { 
        pageNum: 1, 
        pageSize: 10000 // 获取足够大的数据量来统计
      } 
    })
    
    if (response.code === 200) {
      const allCategories = response.data.records
      statistics.parentCategories = allCategories.filter(item => item.parentId === 0).length
      statistics.childCategories = allCategories.filter(item => item.parentId !== 0).length
      // 修复：统计所有启用的分类，而不仅仅是当前页的
      statistics.enabled = allCategories.filter(item => item.status === 0).length
      statistics.disabled = allCategories.filter(item => item.status === 1).length
    }
  } catch (error) {
    console.error('获取完整统计数据失败:', error)
  }
}

// 获取分类列表
const getCategoryList = async () => {
  loading.value = true
  try {
    // 构建查询参数
    const params: any = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize,
      name: queryParams.name || undefined,
      status: queryParams.status
    }
    
    // 只有当parentId不是undefined时才添加到参数中
    if (queryParams.parentId !== undefined) {
      params.parentId = queryParams.parentId
    }
    
    console.log('===== 开始获取分类列表 =====')
    console.log('查询参数详情:')
    console.log('- queryParams.parentId:', queryParams.parentId, '(类型:', typeof queryParams.parentId, ')')
    console.log('- params.parentId:', params.parentId, '(类型:', typeof params.parentId, ')')
    console.log('- 完整参数对象:', params)
    
    // 打印请求URL和参数
    const requestUrl = '/admin/category/page'
    const queryString = new URLSearchParams(params as any).toString()
    console.log('- 请求URL:', requestUrl + '?' + queryString)
    
    const response = await request.get('/admin/category/page', { params })
    console.log('分类列表响应:', response)
    if (response.code === 200) {
      console.log('分类列表数据:', response.data.records)
      console.log('总记录数:', response.data.total)
      categoryList.value = response.data.records
      total.value = response.data.total
      
      // 计算统计数据
      calculateStatistics(response.data.records, response.data.total)
      
      // 获取完整的统计数据
      getFullStatistics()
      
      // 打印每个分类的详细信息
      console.log('===== 分类详细信息 =====')
      response.data.records.forEach((item, index) => {
        console.log(`分类 ${index + 1}:`, {
          id: item.id,
          name: item.name,
          parentId: item.parentId,
          parentName: item.parentName
        })
      })
      console.log('===== 分类详细信息结束 =====')
    } else {
      console.error('获取分类列表失败:', response.msg)
      ElMessage.error(response.msg || '获取分类列表失败')
    }
  } catch (error) {
    console.error('获取分类列表异常:', error)
    ElMessage.error('获取分类列表失败')
  } finally {
    loading.value = false
  }
}

// 计算统计数据
const calculateStatistics = (data: CategoryResponse[], totalCount: number) => {
  // 使用总记录数而不是当前页面记录数
  statistics.total = totalCount
  
  // 注意：启用和禁用数量、父分类和子分类的数量将在getFullStatistics中计算
  // 这里不再重复计算，避免数据不一致
}

// 获取分类树形结构
const getCategoryTree = async () => {
  try {
    console.log('===== 开始获取分类树形结构 =====')
    const response = await request.get('/admin/category/tree')
    console.log('分类树形结构响应:', response)
    if (response.code === 200) {
      console.log('原始分类数据:', response.data)
      console.log('原始分类数据数量:', response.data.length)
      
      // 只将顶级分类作为父分类选项
      parentOptions.value = response.data.filter((category: CategoryResponse) => category.parentId === 0)
      console.log('过滤后的父分类选项:', parentOptions.value)
      console.log('父分类选项数量:', parentOptions.value.length)
      
      // 打印每个父分类选项的详细信息
      console.log('===== 父分类选项详细信息 =====')
      parentOptions.value.forEach((item, index) => {
        console.log(`父分类选项 ${index + 1}:`, {
          id: item.id,
          name: item.name,
          parentId: item.parentId
        })
      })
      console.log('===== 父分类选项详细信息结束 =====')
    } else {
      console.error('获取分类树形结构失败:', response.msg)
      ElMessage.error(response.msg || '获取分类树形结构失败')
    }
  } catch (error) {
    console.error('获取分类树形结构异常:', error)
    ElMessage.error('获取分类树形结构失败')
  }
}

// 处理父分类选择变化
const handleParentIdChange = (value) => {
  console.log('===== 父分类选择变化 =====')
  console.log('新值:', value, '(类型:', typeof value, ')')
  console.log('修改前 queryParams.parentId:', queryParams.parentId, '(类型:', typeof queryParams.parentId, ')')
  
  // 当用户清除选择时，value为null，我们将其设置为undefined
  // 这样在getCategoryList中就不会传递parentId参数
  queryParams.parentId = value === null ? undefined : value
  
  console.log('修改后 queryParams.parentId:', queryParams.parentId, '(类型:', typeof queryParams.parentId, ')')
  console.log('===== 父分类选择变化结束 =====')
}

// 查询
const handleSearch = () => {
  queryParams.pageNum = 1
  getCategoryList()
}

// 重置
const handleReset = () => {
  queryParams.name = ''
  queryParams.parentId = undefined
  queryParams.status = undefined
  queryParams.pageNum = 1
  getCategoryList()
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  getCategoryList()
}

// 当前页变化
const handleCurrentChange = (page: number) => {
  queryParams.pageNum = page
  getCategoryList()
}

// 打开新增分类弹窗
const openAddCategoryDialog = () => {
  dialogTitle.value = '新增分类'
  resetForm()
  dialogVisible.value = true
}

// 打开编辑分类弹窗
const openEditCategoryDialog = async (id: number) => {
  dialogTitle.value = '编辑分类'
  try {
    console.log('开始获取分类详情，ID:', id)
    const response = await request.get(`/admin/category/${id}`)
    console.log('分类详情响应:', response)
    if (response.code === 200) {
      const category = response.data
      console.log('分类详情数据:', category)
      categoryForm.id = category.id
      categoryForm.name = category.name
      categoryForm.parentId = category.parentId
      categoryForm.sortOrder = category.sortOrder
      categoryForm.status = category.status
      console.log('设置后的表单数据:', categoryForm)
      dialogVisible.value = true
    } else {
      console.error('获取分类详情失败:', response.msg)
      ElMessage.error(response.msg || '获取分类详情失败')
    }
  } catch (error) {
    console.error('获取分类详情异常:', error)
    ElMessage.error('获取分类详情失败')
  }
}

// 重置表单
const resetForm = () => {
  categoryForm.id = null
  categoryForm.name = ''
  categoryForm.parentId = 0
  categoryForm.sortOrder = 0
  categoryForm.status = 0
}

// 保存分类
const saveCategory = async () => {
  // 表单验证
  if (!categoryForm.name.trim()) {
    ElMessage.error('分类名称不能为空')
    return
  }
  
  console.log('开始保存分类，表单数据:', categoryForm)
  
  try {
    let response
    if (categoryForm.id) {
      // 更新分类 - 使用正确的URL格式，包含ID参数
      console.log('执行更新分类操作，ID:', categoryForm.id)
      response = await request.put(`/admin/category/${categoryForm.id}`, categoryForm)
    } else {
      // 新增分类
      console.log('执行新增分类操作')
      response = await request.post('/admin/category', categoryForm)
    }
    
    console.log('保存分类响应:', response)
    if (response.code === 200) {
      ElMessage.success(response.msg || '操作成功')
      dialogVisible.value = false
      getCategoryList()
      getCategoryTree()
    } else {
      console.error('保存分类失败:', response.msg)
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error) {
    console.error('保存分类异常:', error)
    ElMessage.error('保存分类失败')
  }
}

// 删除分类
const deleteCategory = (id: number) => {
  ElMessageBox.confirm('确定要删除该分类吗？如果该分类下有子分类或资料，将无法删除。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.delete(`/admin/category/${id}`)
      if (response.code === 200) {
        ElMessage.success(response.msg || '删除成功')
        getCategoryList()
        getCategoryTree()
      } else {
        ElMessage.error(response.msg || '删除失败')
      }
    } catch (error) {
      console.error('删除分类失败:', error)
      ElMessage.error('删除分类失败')
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 更新分类状态
const updateCategoryStatus = (id: number, status: number) => {
  const statusText = status === 0 ? '启用' : '禁用'
  ElMessageBox.confirm(`确定要${statusText}该分类吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.put(`/admin/category/${id}/status/${status}`)
      if (response.code === 200) {
        ElMessage.success(response.msg || '更新状态成功')
        getCategoryList()
        getCategoryTree()
      } else {
        ElMessage.error(response.msg || '更新状态失败')
      }
    } catch (error) {
      console.error('更新分类状态失败:', error)
      ElMessage.error('更新分类状态失败')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 格式化日期时间
const formatDateTime = (date: string) => {
  if (!date) return ''
  return new Date(date).toLocaleString()
}

// 初始加载
onMounted(() => {
  getCategoryList()
  getCategoryTree()
})
</script>

<template>
  <div class="category-manage">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" @click="openAddCategoryDialog">新增分类</el-button>
        </div>
      </template>
      
      <!-- 统计卡片区域 -->
      <div class="statistics-container">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="statistics-card">
              <div class="statistics-item">
                <div class="statistics-value">{{ statistics.total }}</div>
                <div class="statistics-label">分类总数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="statistics-card">
              <div class="statistics-item">
                <div class="statistics-value">{{ statistics.enabled }}</div>
                <div class="statistics-label">启用数量</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="statistics-card">
              <div class="statistics-item">
                <div class="statistics-value">{{ statistics.disabled }}</div>
                <div class="statistics-label">禁用数量</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="statistics-card">
              <div class="statistics-item">
                <div class="statistics-value">{{ statistics.parentCategories }}</div>
                <div class="statistics-label">父分类数量</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <!-- 搜索区域 -->
      <div class="search-box">
        <el-form :inline="true" :model="queryParams" class="demo-form-inline">
          <el-form-item label="分类名称">
            <el-input v-model="queryParams.name" placeholder="请输入分类名称" clearable />
          </el-form-item>
          <el-form-item label="父分类">
            <el-select 
              v-model="queryParams.parentId" 
              placeholder="请选择父分类" 
              clearable
              @change="handleParentIdChange"
              style="width: 200px"
            >
              <el-option label="无父分类" :value="0" />
              <el-option
                v-for="item in parentOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 120px">
              <el-option
                v-for="item in statusOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 表格区域 -->
      <el-table :data="categoryList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="parentName" label="父分类" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
              {{ scope.row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              @click="openEditCategoryDialog(scope.row.id)"
            >
              编辑
            </el-button>
            <el-button
              :type="scope.row.status === 0 ? 'warning' : 'success'"
              size="small"
              @click="updateCategoryStatus(scope.row.id, scope.row.status === 0 ? 1 : 0)"
            >
              {{ scope.row.status === 0 ? '禁用' : '启用' }}
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="deleteCategory(scope.row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页区域 -->
      <div class="pagination-box">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :small="false"
          :disabled="loading"
          :background="true"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 新增/编辑分类弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        label-width="80px"
        style="padding-right: 20px"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="父分类" prop="parentId">
          <el-select v-model="categoryForm.parentId" placeholder="请选择父分类" style="width: 100%">
            <el-option label="无父分类" :value="0" />
            <el-option
              v-for="item in parentOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
              :disabled="categoryForm.id === item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="categoryForm.sortOrder" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="categoryForm.status">
            <el-radio :label="0">启用</el-radio>
            <el-radio :label="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveCategory">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.category-manage {
  padding: 20px;
}

.box-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-box {
  margin-bottom: 20px;
}

.pagination-box {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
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
</style>