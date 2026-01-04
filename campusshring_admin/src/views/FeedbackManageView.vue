<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElLoading } from 'element-plus'
import request from '@/utils/request'
import { Edit, View } from '@element-plus/icons-vue'

// 定义反馈类型
interface Feedback {
  id?: number
  reporterId?: number
  materialId?: number
  content?: string
  contactInfo?: string
  status?: number // 0-待处理，1-已处理
  adminId?: number
  handleResult?: string
  createTime?: string
  handleTime?: string
}

// 定义分页类型
interface PageResult {
  records: Feedback[]
  total: number
  size: number
  current: number
  pages: number
}

// 响应式数据
const loading = ref(false)
const feedbackList = ref<Feedback[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const handleDialogVisible = ref(false)
const currentFeedback = ref<Feedback>({})

// 处理表单
const handleForm = reactive({
  handleResult: ''
})

// 获取反馈列表
const getFeedbackList = async () => {
  loading.value = true
  try {
    const response = await request.get('/admin/feedback/page', {
      params: {
        pageNum: currentPage.value,
        pageSize: pageSize.value
      }
    })
    
    if (response.code === 200) {
      const data = response.data as PageResult
      feedbackList.value = data.records
      total.value = data.total
    } else {
      ElMessage.error('获取反馈列表失败：' + response.msg)
    }
  } catch (error) {
    console.error('获取反馈列表失败：', error)
    ElMessage.error('获取反馈列表失败')
  } finally {
    loading.value = false
  }
}

// 处理反馈 - 打开处理弹窗
const handleFeedback = (feedback: Feedback) => {
  currentFeedback.value = { ...feedback }
  handleForm.handleResult = ''
  handleDialogVisible.value = true
}

// 提交处理结果
const submitHandle = async () => {
  // 表单验证
  if (!handleForm.handleResult.trim()) {
    ElMessage.warning('请填写处理结果描述')
    return
  }
  
  try {
    const response = await request.put(`/admin/feedback/${currentFeedback.value.id}/handle`, {
      handleResult: handleForm.handleResult
    })
    
    if (response.code === 200) {
      ElMessage.success('处理成功')
      handleDialogVisible.value = false
      // 刷新列表
      getFeedbackList()
    } else {
      ElMessage.error('处理失败：' + response.msg)
    }
  } catch (error) {
    console.error('处理反馈失败：', error)
    ElMessage.error('处理反馈失败')
  }
}

// 获取状态文本
const getStatusText = (status: number) => {
  switch (status) {
    case 0: return '待处理'
    case 1: return '已处理'
    default: return '未知状态'
  }
}

// 获取状态样式
const getStatusClass = (status: number) => {
  switch (status) {
    case 0: return 'status-pending'
    case 1: return 'status-processed'
    default: return ''
  }
}

// 格式化时间，将ISO时间字符串转换为YYYY-MM-DD HH:mm:ss格式
const formatDateTime = (dateTime: string | undefined) => {
  if (!dateTime) return ''
  
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 分页变化处理
const handlePageChange = (page: number) => {
  currentPage.value = page
  getFeedbackList()
}

// 每页条数变化处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  getFeedbackList()
}

// 初始化数据
onMounted(() => {
  getFeedbackList()
})
</script>

<template>
  <div class="feedback-manage-container">
    <div class="feedback-manage-header">
      <h2>反馈管理</h2>
    </div>
    
    <div class="feedback-manage-content">
      <!-- 反馈列表 -->
      <div class="feedback-list">
        <el-table
          v-loading="loading"
          :data="feedbackList"
          stripe
          border
          style="width: 100%"
        >
          <el-table-column prop="id" label="反馈ID" width="80" />
          <el-table-column prop="username" label="反馈账号" width="150" />
          <el-table-column prop="content" label="反馈内容" min-width="300" show-overflow-tooltip />
          <el-table-column prop="contactInfo" label="联系方式" width="180" />
          <el-table-column label="状态" width="120">
            <template #default="scope">
              <el-tag :class="getStatusClass(scope.row.status || 0)">
                {{ getStatusText(scope.row.status || 0) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="反馈时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="处理时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.handleTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="handleResult" label="处理结果" min-width="200" show-overflow-tooltip />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === 0"
                type="primary"
                size="small"
                @click="handleFeedback(scope.row)"
                :icon="Edit"
              >
                处理
              </el-button>
              <el-button
                v-else
                type="info"
                size="small"
                disabled
                :icon="View"
              >
                已处理
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>
    
    <!-- 处理反馈弹窗 -->
    <el-dialog
      v-model="handleDialogVisible"
      title="处理反馈"
      width="500px"
    >
      <el-form
        :model="handleForm"
        label-width="100px"
      >
        <el-form-item label="反馈内容">
          <el-input
            :value="currentFeedback.content"
            type="textarea"
            rows="4"
            readonly
            placeholder="无反馈内容"
          />
        </el-form-item>
        
        <el-form-item label="联系方式">
          <el-input
            :value="currentFeedback.contactInfo"
            readonly
            placeholder="无联系方式"
          />
        </el-form-item>
        
        <el-form-item label="处理结果" required>
          <el-input
            v-model="handleForm.handleResult"
            type="textarea"
            rows="4"
            placeholder="请输入处理结果描述"
          />
        </el-form-item>
      </el-form>
      
      <!-- 弹窗底部按钮 -->
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitHandle">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.feedback-manage-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.feedback-manage-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.feedback-manage-content {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.feedback-list {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

/* 状态标签样式 */
.status-pending {
  background-color: #e6a23c;
  color: #fff;
}

.status-processed {
  background-color: #67c23a;
  color: #fff;
}
</style>