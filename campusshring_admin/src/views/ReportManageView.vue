<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import request from '@/utils/request'
import { Check, Close, Edit, View, ArrowRight, ArrowLeft } from '@element-plus/icons-vue'

// 定义举报类型
interface Report {
  id?: number
  reporterId?: number
  reportedUserId?: number
  materialId?: number
  commentId?: number
  reason?: number
  description?: string
  status?: number // 0-待处理，1-已处理，2-已驳回
  adminId?: number
  handleResult?: string
  createTime?: string
  handleTime?: string
}

// 定义分页类型
interface PageResult {
  records: Report[]
  total: number
  size: number
  current: number
  pages: number
}

// 定义资料类型
interface Material {
  id?: number
  title?: string
  status?: number // 0-正常，1-违规禁用
  // 其他资料字段...
}

// 定义用户类型
interface User {
  id?: number
  username?: string
  status?: number // 0-正常，1-禁用，2-封禁
  // 其他用户字段...
}

// 定义评论类型
interface Comment {
  id?: number
  content?: string
  userId?: number
  userStatus?: number // 0-正常，1-禁言
  // 其他评论字段...
}

// 响应式数据
const loading = ref(false)
const reports = ref<Report[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const handleDialogVisible = ref(false)
const currentReport = ref<Report>({})

// 处理流程状态
const currentStep = ref(1) // 1-查看详情，2-填写处理结果
const detailLoading = ref(false)
const actionLoading = ref(false)

// 详情数据
const detailData = ref<Material | User | Comment>({})
const originalStatus = ref(0) // 原始状态
const currentStatus = ref(0) // 当前操作后的状态

// 处理表单
const handleForm = reactive({
  status: 1, // 默认已处理
  handleResult: ''
})

// 计算当前操作是否已改变状态
const statusChanged = computed(() => {
  return originalStatus.value !== currentStatus.value
})

// 获取举报列表
const getReports = async () => {
  loading.value = true
  try {
    const response = await request.get('/admin/report/page', {
      params: {
        pageNum: currentPage.value,
        pageSize: pageSize.value
      }
    })
    
    if (response.code === 200) {
      const data = response.data as PageResult
      reports.value = data.records
      total.value = data.total
    } else {
      ElMessage.error('获取举报列表失败：' + response.msg)
    }
  } catch (error) {
    console.error('获取举报列表失败：', error)
    ElMessage.error('获取举报列表失败')
  } finally {
    loading.value = false
  }
}

// 处理举报 - 打开处理弹窗
const handleReport = async (report: Report) => {
  // 重置流程
  currentStep.value = 1
  currentReport.value = { ...report }
  detailData.value = {}
  handleForm.status = 1
  handleForm.handleResult = ''
  
  // 获取详情数据
  await fetchDetailData(report)
  
  // 打开弹窗
  handleDialogVisible.value = true
}

// 获取详情数据
const fetchDetailData = async (report: Report) => {
  detailLoading.value = true
  try {
    if (report.materialId) {
      // 获取资料详情
      const response = await request.get(`/admin/material/${report.materialId}`)
      if (response.code === 200) {
        detailData.value = response.data
        originalStatus.value = (detailData.value as Material).status || 0
        currentStatus.value = originalStatus.value
      }
    } else if (report.reportedUserId) {
      // 获取用户详情
      const response = await request.get(`/admin/user/${report.reportedUserId}`)
      if (response.code === 200) {
        detailData.value = response.data
        originalStatus.value = (detailData.value as User).status || 0
        currentStatus.value = originalStatus.value
      }
    } else if (report.commentId) {
      // 获取评论详情
      const response = await request.get('/api/comment/detail', {
        params: { id: report.commentId }
      })
      if (response.code === 200) {
        detailData.value = response.data
        originalStatus.value = (detailData.value as Comment).userStatus || 0
        currentStatus.value = originalStatus.value
      }
    }
  } catch (error) {
    console.error('获取详情失败：', error)
    ElMessage.error('获取详情失败')
  } finally {
    detailLoading.value = false
  }
}

// 更新资料状态
const updateMaterialStatus = async (materialId: number, status: number) => {
  actionLoading.value = true
  try {
    const response = await request.put('/admin/report/material/status', {
      materialId,
      status
    })
    if (response.code === 200) {
      ElMessage.success('资料状态更新成功')
      currentStatus.value = status
      // 重新获取资料详情，确保UI显示最新状态
      await fetchDetailData(currentReport.value)
      return true
    } else {
      ElMessage.error('资料状态更新失败：' + response.msg)
      return false
    }
  } catch (error) {
    console.error('更新资料状态失败：', error)
    ElMessage.error('更新资料状态失败')
    return false
  } finally {
    actionLoading.value = false
  }
}

// 更新用户状态
const updateUserStatus = async (userId: number, status: number) => {
  actionLoading.value = true
  try {
    const response = await request.put('/admin/report/user/status', {
      userId,
      status
    })
    if (response.code === 200) {
      ElMessage.success('用户状态更新成功')
      currentStatus.value = status
      // 重新获取用户详情，确保UI显示最新状态
      await fetchDetailData(currentReport.value)
      return true
    } else {
      ElMessage.error('用户状态更新失败：' + response.msg)
      return false
    }
  } catch (error) {
    console.error('更新用户状态失败：', error)
    ElMessage.error('更新用户状态失败')
    return false
  } finally {
    actionLoading.value = false
  }
}

// 更新评论相关状态
const updateCommentStatus = async (commentId: number, userId: number, status: number) => {
  actionLoading.value = true
  try {
    // 使用新的举报相关接口，一次性完成禁言用户和删除评论操作
    const response = await request.put('/admin/report/comment/status', {
      commentId,
      userId,
      status
    })
    if (response.code === 200) {
      ElMessage.success('操作成功，用户已禁言，评论已删除')
      currentStatus.value = status
      // 重新获取评论详情，确保UI显示最新状态
      await fetchDetailData(currentReport.value)
      return true
    } else {
      ElMessage.error('操作失败：' + response.msg)
      return false
    }
  } catch (error) {
    console.error('操作失败：', error)
    ElMessage.error('操作失败')
    return false
  } finally {
    actionLoading.value = false
  }
}

// 进入下一步
const goToNextStep = () => {
  // 根据状态变化自动设置处理结果状态
  if (statusChanged.value) {
    handleForm.status = 1 // 已处理
  } else {
    handleForm.status = 2 // 已驳回
  }
  
  currentStep.value = 2
}

// 返回上一步
const goToPrevStep = () => {
  currentStep.value = 1
}

// 提交处理结果
const submitHandle = async () => {
  // 表单验证
  if (!handleForm.handleResult.trim()) {
    ElMessage.warning('请填写处理结果描述')
    return
  }
  
  try {
    const response = await request.put(`/admin/report/${currentReport.value.id}/handle`, {
      status: handleForm.status,
      handleResult: handleForm.handleResult,
      adminId: 1 // 这里应该从登录信息中获取管理员ID
    })
    
    if (response.code === 200) {
      ElMessage.success('处理成功')
      handleDialogVisible.value = false
      // 刷新列表
      getReports()
    } else {
      ElMessage.error('处理失败：' + response.msg)
    }
  } catch (error) {
    console.error('处理举报失败：', error)
    ElMessage.error('处理举报失败')
  }
}

// 获取状态文本
const getStatusText = (status: number) => {
  switch (status) {
    case 0: return '待处理'
    case 1: return '已处理'
    case 2: return '已驳回'
    default: return '未知状态'
  }
}

// 获取状态样式
const getStatusClass = (status: number) => {
  switch (status) {
    case 0: return 'status-pending'
    case 1: return 'status-processed'
    case 2: return 'status-rejected'
    default: return ''
  }
}

// 获取举报类型文本
const getReportTypeText = (report: Report) => {
  if (report.materialId) return '资料举报'
  if (report.reportedUserId) return '用户举报'
  if (report.commentId) return '评论举报'
  return '未知类型'
}

// 获取原因文本
const getReasonText = (reason: number) => {
  if (!reason) return ''
  
  // 用户举报原因（100-199）
  const userReasons = {
    100: '恶意骚扰',
    101: '违规推广',
    102: '不良行为',
    103: '其他违规行为'
  }
  
  // 资料举报原因（200-299）
  const materialReasons = {
    200: '侵权盗版',
    201: '低俗含色情暴力等',
    202: '内容虚假信息',
    203: '其他违规内容'
  }
  
  // 评论举报原因（300-399）
  const commentReasons = {
    300: '人身攻击',
    301: '违规推广',
    302: '不良信息',
    303: '无关评论',
    304: '其他违规内容'
  }
  
  if (reason >= 100 && reason < 200) {
    return userReasons[reason as keyof typeof userReasons] || '未知原因'
  } else if (reason >= 200 && reason < 300) {
    return materialReasons[reason as keyof typeof materialReasons] || '未知原因'
  } else if (reason >= 300 && reason < 400) {
    return commentReasons[reason as keyof typeof commentReasons] || '未知原因'
  }
  
  return '未知原因'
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
  getReports()
}

// 每页条数变化处理
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  getReports()
}

// 初始化数据
onMounted(() => {
  getReports()
})
</script>

<template>
  <div class="report-manage-container">
    <div class="report-manage-header">
      <h2>举报管理</h2>
    </div>
    
    <div class="report-manage-content">
      <!-- 举报列表 -->
      <div class="report-list">
        <el-table
          v-loading="loading"
          :data="reports"
          stripe
          border
          style="width: 100%"
        >
          <el-table-column prop="id" label="举报ID" width="80" />
          <el-table-column label="举报类型" width="120">
            <template #default="scope">
              {{ getReportTypeText(scope.row) }}
            </template>
          </el-table-column>
          <el-table-column label="举报原因" width="150">
            <template #default="scope">
              {{ getReasonText(scope.row.reason || 0) }}
            </template>
          </el-table-column>
          <el-table-column prop="description" label="举报描述" min-width="200" show-overflow-tooltip />
          <el-table-column label="状态" width="120">
            <template #default="scope">
              <el-tag :class="getStatusClass(scope.row.status || 0)">
                {{ getStatusText(scope.row.status || 0) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="举报时间" width="180">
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
                @click="handleReport(scope.row)"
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
    
    <!-- 处理举报弹窗 -->
    <el-dialog
      v-model="handleDialogVisible"
      :title="`处理举报 - ${getReportTypeText(currentReport)}`"
      width="700px"
      :before-close="() => currentStep = 1"
    >
      <!-- 步骤指示器 -->
      <div class="step-indicator">
        <div class="step" :class="{ active: currentStep === 1, completed: currentStep > 1 }">
          <div class="step-number">{{ currentStep === 1 ? '1' : '<el-icon><Check /></el-icon>' }}</div>
          <div class="step-title">查看详情</div>
        </div>
        <div class="step-line"></div>
        <div class="step" :class="{ active: currentStep === 2 }">
          <div class="step-number">{{ currentStep === 2 ? '2' : '2' }}</div>
          <div class="step-title">填写处理结果</div>
        </div>
      </div>
      
      <!-- 第一步：查看详情 -->
      <div v-if="currentStep === 1" class="step-content">
        <div class="detail-section">
          <h3>举报详情</h3>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="举报类型">{{ getReportTypeText(currentReport) }}</el-descriptions-item>
            <el-descriptions-item label="举报原因">{{ getReasonText(currentReport.reason || 0) }}</el-descriptions-item>
            <el-descriptions-item label="举报描述">{{ currentReport.description }}</el-descriptions-item>
            <el-descriptions-item label="举报时间">{{ currentReport.createTime }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div class="target-detail-section">
          <h3>被举报对象详情</h3>
          <el-skeleton :loading="detailLoading" animated :rows="5">
            <!-- 资料详情 -->
            <template v-if="currentReport.materialId && detailData.id">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="资料标题">{{ (detailData as Material).title }}</el-descriptions-item>
                <el-descriptions-item label="当前状态">
                  <el-tag :type="(detailData as Material).status === 0 ? 'success' : 'danger'">
                    {{ (detailData as Material).status === 0 ? '正常' : '违规禁用' }}
                  </el-tag>
                </el-descriptions-item>
              </el-descriptions>
              <div class="action-section">
                <el-button
                  v-if="(detailData as Material).status === 0"
                  type="primary"
                  size="small"
                  @click="updateMaterialStatus((detailData as Material).id!, 1)"
                  :loading="actionLoading"
                >
                  设为违规禁用
                </el-button>
                <el-button
                  v-else
                  type="success"
                  size="small"
                  @click="updateMaterialStatus((detailData as Material).id!, 0)"
                  :loading="actionLoading"
                >
                  设为正常
                </el-button>
              </div>
            </template>
            
            <!-- 用户详情 -->
            <template v-else-if="currentReport.reportedUserId && detailData.id">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="用户名">{{ (detailData as User).username }}</el-descriptions-item>
                <el-descriptions-item label="当前状态">
                  <el-tag :type="(detailData as User).status === 0 ? 'success' : (detailData as User).status === 2 ? 'danger' : 'warning'">
                    {{ (detailData as User).status === 0 ? '正常' : (detailData as User).status === 2 ? '封禁' : '禁用' }}
                  </el-tag>
                </el-descriptions-item>
              </el-descriptions>
              <div class="action-section">
                <el-button
                  v-if="(detailData as User).status === 0"
                  type="primary"
                  size="small"
                  @click="updateUserStatus((detailData as User).id!, 2)"
                  :loading="actionLoading"
                >
                  设为封禁
                </el-button>
                <el-button
                  v-else
                  type="success"
                  size="small"
                  @click="updateUserStatus((detailData as User).id!, 0)"
                  :loading="actionLoading"
                >
                  设为正常
                </el-button>
              </div>
            </template>
            
            <!-- 评论详情 -->
            <template v-else-if="currentReport.commentId && detailData.id">
              <el-descriptions :column="1" border>
                <el-descriptions-item label="评论内容">{{ (detailData as Comment).content }}</el-descriptions-item>
                <el-descriptions-item label="用户状态">
                  <el-tag :type="(detailData as Comment).userStatus === 0 ? 'success' : 'warning'">
                    {{ (detailData as Comment).userStatus === 0 ? '正常' : '禁言' }}
                  </el-tag>
                </el-descriptions-item>
              </el-descriptions>
              <div class="action-section">
                <el-button
                  v-if="(detailData as Comment).userStatus === 0"
                  type="primary"
                  size="small"
                  @click="updateCommentStatus((detailData as Comment).id!, (detailData as Comment).userId!, 1)"
                  :loading="actionLoading"
                >
                  设为禁用
                </el-button>
                <el-button
                  v-else
                  type="success"
                  size="small"
                  @click="updateCommentStatus((detailData as Comment).id!, (detailData as Comment).userId!, 0)"
                  :loading="actionLoading"
                >
                  设为正常
                </el-button>
              </div>
            </template>
            
            <template v-else>
              <div class="empty-detail">未找到相关详情数据</div>
            </template>
          </el-skeleton>
        </div>
      </div>
      
      <!-- 第二步：填写处理结果 -->
      <div v-else-if="currentStep === 2" class="step-content">
        <el-form
          :model="handleForm"
          label-width="100px"
        >
          <el-form-item label="处理状态">
            <el-radio-group v-model="handleForm.status">
              <el-radio label="1">已处理</el-radio>
              <el-radio label="2">已驳回</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item label="处理结果描述">
            <el-input
              v-model="handleForm.handleResult"
              type="textarea"
              rows="6"
              placeholder="请输入处理结果描述"
            />
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 弹窗底部按钮 -->
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleDialogVisible = false; currentStep = 1">取消</el-button>
          
          <template v-if="currentStep === 1">
            <el-button type="primary" @click="goToNextStep">
              下一步
              <el-icon><ArrowRight /></el-icon>
            </el-button>
          </template>
          
          <template v-else>
            <el-button @click="goToPrevStep">
              <el-icon><ArrowLeft /></el-icon>
              上一步
            </el-button>
            <el-button type="primary" @click="submitHandle">确定</el-button>
          </template>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.report-manage-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.report-manage-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.report-manage-content {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.report-list {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

/* 步骤指示器样式 */
.step-indicator {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px 0;
  border-bottom: 1px solid #eee;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
}

.step-number {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background-color: #e0e0e0;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin-bottom: 8px;
  transition: all 0.3s;
}

.step-title {
  font-size: 14px;
  color: #666;
}

.step-line {
  flex: 1;
  height: 2px;
  background-color: #e0e0e0;
  margin: 0 20px;
}

.step.active .step-number {
  background-color: #409eff;
  color: #fff;
}

.step.active .step-title {
  color: #409eff;
  font-weight: bold;
}

.step.completed .step-number {
  background-color: #67c23a;
  color: #fff;
}

.step.completed .step-title {
  color: #67c23a;
}

.step-content {
  padding: 10px 0;
}

.detail-section {
  margin-bottom: 20px;
}

.target-detail-section {
  margin-bottom: 20px;
}

.action-section {
  margin-top: 20px;
  padding: 15px;
  background-color: #fafafa;
  border-radius: 4px;
}

.empty-detail {
  text-align: center;
  padding: 50px 0;
  color: #999;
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

.status-rejected {
  background-color: #f56c6c;
  color: #fff;
}
</style>