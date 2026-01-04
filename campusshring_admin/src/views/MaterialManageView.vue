<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import request from '@/utils/request'
import type { UploadProps } from 'element-plus'
import { Plus, Edit, Delete, View, Download, Check, Close, Picture } from '@element-plus/icons-vue'

// 定义资料类型
interface Material {
  id?: number
  title: string
  description?: string
  cover?: string
  fileUrl: string
  fileSize?: number
  fileType?: string
  uploaderId?: number
  uploaderName?: string
  categoryId?: number
  categoryName?: string
  uploadTime?: string
  reviewStatus?: number // 0-待审核，1-通过，2-驳回
  reviewTime?: string
  reviewerId?: number
  reviewerName?: string
  isPublic?: number // 0-不公开，1-公开
  isDeleted?: number // 0-未删除，1-已删除
  status?: number // 0-正常，1-违规禁用
  downloadCount?: number
  viewCount?: number
  sortOrder?: number
  createTime?: string
  updateTime?: string
}

// 定义分页类型
interface PageResult {
  records: Material[]
  total: number
  size: number
  current: number
  pages: number
}

// 响应式数据
const loading = ref(false)
const materials = ref<Material[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const dialogVisible = ref(false)
const uploadDialogVisible = ref(false)
const uploadRef = ref()
const editUploadRef = ref()
const previewDialogVisible = ref(false)
const currentMaterial = ref<Material>({})
const previewMaterial = ref<Material>({})
const selectedMaterials = ref<number[]>([])

// 搜索表单
const searchForm = reactive({
  title: '',
  categoryId: null,
  reviewStatus: null,
  isPublic: null
})

// 资料表单
const materialForm = reactive<Material>({
  title: '',
  description: '',
  fileUrl: '',
  categoryId: 1,
  isPublic: 1,
  file: null,
  coverFile: null,
  coverUrl: '',
  fileSize: 0,
  fileType: '',
  sortOrder: 0
})

// 上传表单
const uploadForm = reactive({
  file: null,
  title: '',
  cover: '',
  coverFile: null,
  description: '',
  categoryId: 1,
  fileSize: 0,
  fileType: '',
  fileUrl: '', // 用于存储预上传后的文件URL
  coverUrl: '',  // 用于存储预上传后的封面URL
  sortOrder: 0
})

// 分类树形数据
const categoryTree = ref([])

// 获取分类树形数据
const getCategoryTree = async () => {
  try {
    const response = await request.get('/admin/category/tree')
    if (response.data) {
      categoryTree.value = response.data
    }
  } catch (error) {
    console.error('获取分类树形数据失败:', error)
    ElMessage.error('获取分类数据失败')
  }
}

// 获取资料列表
const getMaterialList = async () => {
  loading.value = true
  try {
    // 构建查询参数
    const params = new URLSearchParams()
    params.append('pageNum', currentPage.value.toString())
    params.append('pageSize', pageSize.value.toString())
    
    // 只有当值不为null、undefined和空字符串时才添加到参数中
    if (searchForm.title) {
      params.append('title', searchForm.title)
    }
    if (searchForm.categoryId !== null && searchForm.categoryId !== undefined) {
      params.append('categoryId', searchForm.categoryId.toString())
    }
    if (searchForm.reviewStatus !== null && searchForm.reviewStatus !== undefined) {
      params.append('reviewStatus', searchForm.reviewStatus.toString())
    }
    if (searchForm.isPublic !== null && searchForm.isPublic !== undefined) {
      params.append('isPublic', searchForm.isPublic.toString())
    }
    
    // 调用API获取资料列表
    const response = await request.get(`/admin/material/list?${params.toString()}`)
    
    // 处理数据，添加分类名称
    const records = response.data.records || []
    records.forEach(item => {
      if (item.categoryId && categoryTree.value.length > 0) {
        item.categoryName = findCategoryName(item.categoryId, categoryTree.value)
      } else {
        item.categoryName = '未知分类'
      }
    })
    
    materials.value = records
    total.value = response.data.total
  } catch (error) {
    console.error('获取资料列表失败:', error)
    ElMessage.error('获取资料列表失败')
  } finally {
    loading.value = false
  }
}

// 根据分类ID查找分类名称
const findCategoryName = (categoryId: number, categories: any[]): string => {
  for (const category of categories) {
    // 确保类型匹配，将category.id转换为数字后再比较
    if (Number(category.id) === categoryId) {
      return category.name
    }
    if (category.children && category.children.length > 0) {
      const name = findCategoryName(categoryId, category.children)
      if (name && name !== '未知分类') {
        return name
      }
    }
  }
  return '未知分类'
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  getMaterialList()
}

// 重置搜索
const resetSearch = () => {
  Object.assign(searchForm, {
    title: '',
    categoryId: null,
    reviewStatus: null,
    isPublic: null
  })
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (val: number) => {
  pageSize.value = val
  getMaterialList()
}

// 当前页改变
const handleCurrentChange = (val: number) => {
  currentPage.value = val
  getMaterialList()
}

// 打开新增/编辑对话框
const openDialog = (material?: Material) => {
  dialogVisible.value = true
  if (material) {
    Object.assign(materialForm, material)
    // 初始化封面URL
    if (material.cover) {
      materialForm.coverUrl = material.cover
    } else {
      materialForm.coverUrl = ''
    }
    // 重置文件相关字段
    materialForm.file = null
    materialForm.coverFile = null
  } else {
    Object.assign(materialForm, {
      title: '',
      description: '',
      fileUrl: '',
      categoryId: 1,
      isPublic: 1,
      file: null,
      coverFile: null,
      coverUrl: '',
      fileSize: 0,
      fileType: ''
    })
  }
}

// 保存资料
const saveMaterial = async () => {
  if (!materialForm.title) {
    ElMessage.error('请输入标题')
    return
  }
  
  try {
    // 显示加载状态
    const loadingInstance = ElLoading.service({
      lock: true,
      text: '正在保存资料，请稍候...',
      background: 'rgba(0, 0, 0, 0.7)'
    })
    
    try {
      let fileUrl = materialForm.fileUrl || ''
      let coverUrl = materialForm.cover || ''
      
      // 如果有新选择的文件，上传文件
      if (materialForm.file) {
        fileUrl = await uploadFileToServer(materialForm.file)
      }
      
      // 如果有新选择的封面，上传封面
      if (materialForm.coverFile) {
        coverUrl = await uploadFileToServer(materialForm.coverFile)
      }
      
      // 处理日期格式，确保符合LocalDateTime格式要求
      const submitData = {
        id: materialForm.id,
        title: materialForm.title,
        description: materialForm.description,
        cover: coverUrl,
        fileUrl: fileUrl,
        fileSize: materialForm.fileSize,
        fileType: materialForm.fileType,
        uploaderId: materialForm.uploaderId,
        categoryId: materialForm.categoryId,
        uploadTime: materialForm.uploadTime ? 
          new Date(materialForm.uploadTime).toISOString().substring(0, 19) : 
          null,
        reviewTime: materialForm.reviewTime ? 
          new Date(materialForm.reviewTime).toISOString().substring(0, 19) : 
          null,
        reviewStatus: materialForm.reviewStatus,
        reviewerId: materialForm.reviewerId,
        isPublic: materialForm.isPublic,
        isDeleted: materialForm.isDeleted,
        status: materialForm.status,
        downloadCount: materialForm.downloadCount,
        viewCount: materialForm.viewCount,
        sortOrder: materialForm.sortOrder,
        createTime: materialForm.createTime ? 
          new Date(materialForm.createTime).toISOString().substring(0, 19) : 
          null,
        updateTime: materialForm.updateTime ? 
          new Date(materialForm.updateTime).toISOString().substring(0, 19) : 
          null
      }
      
      if (materialForm.id) {
        await request.put('/admin/material', submitData)
        ElMessage.success('更新成功')
      } else {
        await request.post('/admin/material', submitData)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      getMaterialList()
    } finally {
      loadingInstance.close()
    }
  } catch (error) {
    console.error('保存资料失败:', error)
    ElMessage.error('保存资料失败')
  }
}

// 删除资料
const deleteMaterial = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该资料吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await request.delete(`/admin/material/${id}`)
    ElMessage.success('删除成功')
    getMaterialList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除资料失败:', error)
      ElMessage.error('删除资料失败')
    }
  }
}

// 批量删除
const batchDelete = async () => {
  if (selectedMaterials.value.length === 0) {
    ElMessage.warning('请选择要删除的资料')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除选中的资料吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 修改请求方式，直接发送ID数组作为路径参数
    await request.delete(`/admin/material/${selectedMaterials.value.join(',')}`)
    ElMessage.success('批量删除成功')
    selectedMaterials.value = []
    getMaterialList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 批量审核
const batchReview = async (status: number) => {
  if (selectedMaterials.value.length === 0) {
    ElMessage.warning('请选择要审核的资料')
    return
  }
  
  const statusText = status === 1 ? '通过' : '驳回'
  try {
    // 获取批量审核意见
    const { value: reviewComment } = await ElMessageBox.prompt(`请输入${statusText}审核意见`, '批量审核', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputValidator: (value) => {
        if (!value || value.trim() === '') {
          return '审核意见不能为空';
        }
      }
    });
    
    // 使用URL查询参数格式发送请求，每个ID作为一个参数
    const params = new URLSearchParams()
    selectedMaterials.value.forEach(id => params.append('ids', id.toString()))
    params.append('reviewStatus', status.toString())
    params.append('reviewComment', reviewComment)
    
    await request.put(`/admin/material/batch/review?${params.toString()}`)
    ElMessage.success(`批量审核${statusText}成功`)
    selectedMaterials.value = []
    getMaterialList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量审核失败:', error)
      ElMessage.error('批量审核失败')
    }
  }
}

// 审核资料
const reviewMaterial = async (id: number, status: number) => {
  try {
    // 获取审核意见
    const { value: reviewComment } = await ElMessageBox.prompt('请输入审核意见', '审核', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputValidator: (value) => {
        if (!value || value.trim() === '') {
          return '审核意见不能为空';
        }
      }
    });
    
    // 获取当前用户ID作为审核人ID，这里使用常量，实际应用中应从用户上下文获取
    const currentUserId = 1
    await request.put(`/admin/material/review/${id}?reviewStatus=${status}&reviewComment=${encodeURIComponent(reviewComment)}&reviewerId=${currentUserId}`)
    ElMessage.success('审核成功')
    getMaterialList()
  } catch (error) {
    console.error('审核失败:', error)
    if (error !== 'cancel') {
      ElMessage.error('审核失败')
    }
  }
}

// 更新状态
const updateStatus = async (id: number, status: number) => {
  try {
    await request.put(`/admin/material/status/${id}?status=${status}`)
    ElMessage.success('状态更新成功')
    getMaterialList()
  } catch (error) {
    console.error('状态更新失败:', error)
    ElMessage.error('状态更新失败')
  }
}

// 更新公开状态
const updatePublic = async (id: number, isPublic: number) => {
  try {
    await request.put(`/admin/material/public/${id}?isPublic=${isPublic === 1 ? true : false}`)
    ElMessage.success('公开状态更新成功')
    getMaterialList()
  } catch (error) {
    console.error('公开状态更新失败:', error)
    ElMessage.error('公开状态更新失败')
  }
}

// 预览资料
const previewMaterialDetail = (material: Material) => {
  previewMaterial.value = material
  previewDialogVisible.value = true
}

// 查看资料文件
const viewMaterialFile = (material: Material) => {
    if (!material.id) {
      ElMessage.error('资料ID不存在')
      return
    }
    
    // 在新标签页跳转到文件查看页面，传递文件ID
    window.open(`/file-view?id=${material.id}`, '_blank')
  }

// 下载资料
const downloadMaterial = async (material: Material) => {
  if (!material.id) {
    ElMessage.error('资料ID不存在')
    return
  }
  
  try {
    // 调用后端下载接口
    window.location.href = `/api/admin/material/download/file/${material.id}`
    
    // 更新下载次数
    await request.put(`/admin/material/download/${material.id}`)
    
    // 下载成功，刷新列表
    getMaterialList()
  } catch (error) {
    console.error('下载资料失败:', error)
    ElMessage.error('下载资料失败')
  }
}

// 上传文件前的处理
const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  const isLt100M = file.size / 1024 / 1024 < 100
  if (!isLt100M) {
    ElMessage.error('上传文件大小不能超过 100MB!')
  }
  return isLt100M
}

// 打开上传对话框
const openUploadDialog = () => {
  uploadDialogVisible.value = true
  Object.assign(uploadForm, {
    file: null,
    title: '',
    cover: '',
    coverFile: null,
    description: '',
    categoryId: 1,
    fileSize: 0,
    fileType: '',
    fileUrl: '',
    coverUrl: ''
  })
}

// 文件选择变化处理
const handleFileChange = (file: any) => {
  // 验证文件大小
  const isLt100M = file.size / 1024 / 1024 < 100
  if (!isLt100M) {
    ElMessage.error('上传文件大小不能超过 100MB!')
    return
  }
  
  // 自动提取文件名作为标题（如果标题为空）
  if (!uploadForm.title) {
    // 移除文件扩展名作为标题
    const fileName = file.name.substring(0, file.name.lastIndexOf('.'))
    uploadForm.title = fileName
  }
  
  // 保存文件对象和信息
  uploadForm.file = file.raw || file
  uploadForm.fileSize = file.size
  uploadForm.fileType = file.type || getFileTypeFromName(file.name)
}

// 从文件名获取文件类型
const getFileTypeFromName = (fileName: string): string => {
  const extension = fileName.split('.').pop()?.toLowerCase()
  if (!extension) return '未知'
  
  const typeMap: Record<string, string> = {
    'pdf': 'PDF文档',
    'doc': 'Word文档',
    'docx': 'Word文档',
    'xls': 'Excel表格',
    'xlsx': 'Excel表格',
    'ppt': 'PowerPoint演示文稿',
    'pptx': 'PowerPoint演示文稿',
    'txt': '文本文件',
    'jpg': '图片',
    'jpeg': '图片',
    'png': '图片',
    'gif': '图片',
    'mp4': '视频',
    'avi': '视频',
    'mov': '视频',
    'mp3': '音频',
    'wav': '音频',
    'zip': '压缩文件',
    'rar': '压缩文件',
    '7z': '压缩文件'
  }
  
  return typeMap[extension] || '未知类型'
}

// 编辑对话框文件选择变化处理
const handleEditFileChange = (file: any) => {
  // 验证文件大小
  const isLt100M = file.size / 1024 / 1024 < 100
  if (!isLt100M) {
    ElMessage.error('上传文件大小不能超过 100MB!')
    return
  }
  
  // 自动提取文件名作为标题（如果标题为空）
  if (!materialForm.title) {
    // 移除文件扩展名作为标题
    const fileName = file.name.substring(0, file.name.lastIndexOf('.'))
    materialForm.title = fileName
  }
  
  // 保存文件对象和信息
  materialForm.file = file.raw || file
  materialForm.fileSize = file.size
  materialForm.fileType = file.type || getFileTypeFromName(file.name)
}

// 编辑对话框封面选择变化处理
const handleEditCoverChange = (file: any) => {
  // 验证文件类型和大小
  // 获取文件扩展名
  const extension = file.name.split('.').pop()?.toLowerCase()
  // 检查MIME类型和文件扩展名
  const isImageByType = file.type === 'image/jpeg' || file.type === 'image/png'
  const isImageByExt = extension === 'jpg' || extension === 'jpeg' || extension === 'png'
  const isImage = isImageByType || isImageByExt
  const isLt5M = file.size / 1024 / 1024 < 5
  
  if (!isImage) {
    ElMessage.error('封面只能是 JPG 或 PNG 格式!')
    return
  }
  if (!isLt5M) {
    ElMessage.error('封面大小不能超过 5MB!')
    return
  }
  
  // 保存封面文件对象
  materialForm.coverFile = file.raw || file
  
  // 创建预览URL
  const reader = new FileReader()
  reader.onload = (e) => {
    materialForm.coverUrl = e.target?.result as string
  }
  reader.readAsDataURL(file.raw || file)
}

// 封面选择变化处理
const handleCoverChange = (file: any) => {
  // 验证文件类型和大小
  // 获取文件扩展名
  const extension = file.name.split('.').pop()?.toLowerCase()
  // 检查MIME类型和文件扩展名
  const isImageByType = file.type === 'image/jpeg' || file.type === 'image/png'
  const isImageByExt = extension === 'jpg' || extension === 'jpeg' || extension === 'png'
  const isImage = isImageByType || isImageByExt
  const isLt5M = file.size / 1024 / 1024 < 5
  
  if (!isImage) {
    ElMessage.error('封面只能是 JPG 或 PNG 格式!')
    return
  }
  if (!isLt5M) {
    ElMessage.error('封面大小不能超过 5MB!')
    return
  }
  
  // 保存封面文件对象
  uploadForm.coverFile = file.raw || file
  
  // 创建预览URL
  const reader = new FileReader()
  reader.onload = (e) => {
    uploadForm.coverUrl = e.target?.result as string
  }
  reader.readAsDataURL(file.raw || file)
}

// 上传文件到服务器
const uploadFileToServer = async (file: File): Promise<string> => {
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const response = await request.post('/admin/material/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    // 响应拦截器已经处理了code !== 200的情况，这里直接返回data
    return response.data
  } catch (error) {
    console.error('文件上传失败:', error)
    throw error
  }
}

// 提交上传
const submitUpload = async () => {
  try {
    // 验证表单
    if (!uploadForm.title) {
      ElMessage.error('请输入标题')
      return
    }
    
    if (!uploadForm.file) {
      ElMessage.error('请先选择文件')
      return
    }
    
    if (!uploadForm.categoryId) {
      ElMessage.error('请选择分类')
      return
    }
    
    // 显示加载状态
    const loadingInstance = ElLoading.service({
      lock: true,
      text: '正在上传文件，请稍候...',
      background: 'rgba(0, 0, 0, 0.7)'
    })
    
    try {
      // 上传主文件
      const fileUrl = await uploadFileToServer(uploadForm.file)
      uploadForm.fileUrl = fileUrl
      
      // 上传封面（如果有）
      let coverUrl = ''
      if (uploadForm.coverFile) {
        coverUrl = await uploadFileToServer(uploadForm.coverFile)
        uploadForm.coverUrl = coverUrl
      }
      
      // 提交资料信息
      await request.post('/admin/material', {
        title: uploadForm.title,
        description: uploadForm.description,
        cover: coverUrl,
        fileUrl: fileUrl,
        fileSize: uploadForm.fileSize,
        fileType: uploadForm.fileType,
        categoryId: uploadForm.categoryId,
        isPublic: 1,
        sortOrder: uploadForm.sortOrder
      })
      
      ElMessage.success('资料上传成功')
      uploadDialogVisible.value = false
      
      // 重置上传表单
      Object.assign(uploadForm, {
        file: null,
        title: '',
        cover: '',
        coverFile: null,
        description: '',
        categoryId: 1,
        fileSize: 0,
        fileType: '',
        fileUrl: '',
        coverUrl: ''
      })
      
      // 清空上传组件的文件列表
      if (uploadRef.value) {
        uploadRef.value.clearFiles()
      }
      
      getMaterialList()
    } finally {
      loadingInstance.close()
    }
  } catch (error) {
    console.error('资料上传失败:', error)
    ElMessage.error('资料上传失败: ' + (error as Error).message)
  }
}

// 取消上传
const cancelUpload = () => {
  // 重置上传表单
  Object.assign(uploadForm, {
    file: null,
    title: '',
    cover: '',
    coverFile: null,
    description: '',
    categoryId: 1,
    fileSize: 0,
    fileType: '',
    fileUrl: '',
    coverUrl: ''
  })
  
  // 清空上传组件的文件列表
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
  
  // 关闭对话框
  uploadDialogVisible.value = false
}

// 格式化文件大小
const formatFileSize = (size: number) => {
  if (!size) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let index = 0
  let fileSize = size
  
  while (fileSize >= 1024 && index < units.length - 1) {
    fileSize /= 1024
    index++
  }
  
  return `${fileSize.toFixed(2)} ${units[index]}`
}

// 处理封面URL，确保正确显示
const getCoverUrl = (cover: string) => {
  if (!cover || cover.trim() === '') return ''
  
  // 去除首尾空白字符
  const trimmedCover = cover.trim()
  
  // 如果已经是完整的URL，直接返回
  if (trimmedCover.startsWith('http://') || trimmedCover.startsWith('https://')) {
    return trimmedCover
  }
  
  // 如果是绝对路径（以/开头），直接返回
  if (trimmedCover.startsWith('/')) {
    return trimmedCover
  }
  
  // 如果是相对路径，添加document路径前缀
  return `/document/${trimmedCover}`
}

// 格式化审核状态
const formatReviewStatus = (status: number) => {
  switch (status) {
    case 0:
      return '待审核'
    case 1:
      return '通过'
    case 2:
      return '驳回'
    default:
      return '未知'
  }
}

// 格式化公开状态
const formatPublicStatus = (status: number) => {
  return status === 1 ? '公开' : '不公开'
}

// 格式化资料状态
const formatMaterialStatus = (status: number) => {
  return status === 0 ? '正常' : '违规禁用'
}

// 初始化
onMounted(async () => {
  // 先获取分类树形数据，再获取资料列表
  await getCategoryTree()
  getMaterialList()
})

// 监听上传对话框的关闭事件，重置表单
watch(uploadDialogVisible, (newVal) => {
  if (!newVal) {
    // 对话框关闭时重置表单
    Object.assign(uploadForm, {
      file: null,
      title: '',
      cover: '',
      coverFile: null,
      description: '',
      categoryId: 1,
      fileSize: 0,
      fileType: '',
      fileUrl: '',
      coverUrl: ''
    })
    
    // 清空上传组件的文件列表
    if (uploadRef.value) {
      uploadRef.value.clearFiles()
    }
  }
})
</script>

<template>
  <div class="material-manage-container">
    <h2 class="page-title">资料管理</h2>
    
    <!-- 搜索区域 -->
    <div class="search-container">
      <el-form :model="searchForm" inline>
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="请输入标题" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-tree-select
            v-model="searchForm.categoryId"
            :data="categoryTree"
            placeholder="请选择分类"
            clearable
            check-strictly
            :props="{ label: 'name', value: 'id', children: 'children' }"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.reviewStatus" placeholder="请选择审核状态" clearable style="width: 150px">
            <el-option label="待审核" :value="0" />
            <el-option label="通过" :value="1" />
            <el-option label="驳回" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="公开状态">
          <el-select v-model="searchForm.isPublic" placeholder="请选择公开状态" clearable style="width: 150px">
            <el-option label="公开" :value="1" />
            <el-option label="不公开" :value="0" />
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
      <el-button type="primary" @click="openUploadDialog">
        <el-icon><Plus /></el-icon>
        上传资料
      </el-button>
      <el-button type="success" @click="batchReview(1)" :disabled="selectedMaterials.length === 0">
        <el-icon><Check /></el-icon>
        批量审核通过
      </el-button>
      <el-button type="warning" @click="batchReview(2)" :disabled="selectedMaterials.length === 0">
        <el-icon><Close /></el-icon>
        批量审核驳回
      </el-button>
      <el-button type="danger" @click="batchDelete" :disabled="selectedMaterials.length === 0">
        <el-icon><Delete /></el-icon>
        批量删除
      </el-button>
    </div>
    
    <!-- 表格区域 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="materials"
        style="width: 100%"
        @selection-change="selection => selectedMaterials = selection.map(item => item.id!)"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip />
        <el-table-column label="封面" width="100">
          <template #default="scope">
            <el-image 
              v-if="scope.row.cover" 
              :src="getCoverUrl(scope.row.cover)" 
              :preview-src-list="[getCoverUrl(scope.row.cover)]"
              fit="cover"
              style="width: 60px; height: 80px; border-radius: 4px;"
              preview-teleported="true"
            >
              <template #error>
                <div class="image-slot">
                  <el-icon><Picture /></el-icon>
                  <span>加载失败</span>
                </div>
              </template>
            </el-image>
            <div v-else class="no-cover-mini">无封面</div>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="fileSize" label="文件大小" width="100">
          <template #default="scope">
            {{ formatFileSize(scope.row.fileSize || 0) }}
          </template>
        </el-table-column>
        <el-table-column prop="fileType" label="文件类型" width="120" />
        <el-table-column prop="reviewStatus" label="审核状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.reviewStatus === 1 ? 'success' : scope.row.reviewStatus === 2 ? 'danger' : 'warning'">
              {{ formatReviewStatus(scope.row.reviewStatus || 0) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="uploadTime" label="上传时间" width="180" />
        <el-table-column prop="isPublic" label="公开状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isPublic === 1 ? 'success' : 'info'">
              {{ formatPublicStatus(scope.row.isPublic || 0) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
              {{ formatMaterialStatus(scope.row.status || 0) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="downloadCount" label="下载次数" width="100" />
        <el-table-column prop="viewCount" label="浏览次数" width="100" />
        <el-table-column prop="sortOrder" label="排序号" width="100" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="previewMaterialDetail(scope.row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button size="small" type="warning" @click="openDialog(scope.row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteMaterial(scope.row.id!)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="materialForm.id ? '编辑资料' : '新增资料'"
      width="600px"
    >
      <el-form :model="materialForm" label-width="100px">
        <el-form-item label="标题">
          <el-input v-model="materialForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="当前文件" v-if="materialForm.id && materialForm.fileUrl">
          <div class="current-file-info">
            <div class="file-link">
              <el-link type="primary" :href="materialForm.fileUrl" target="_blank">
                <i class="el-icon el-icon--document">
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
                    <path fill="currentColor" d="M832 384H576V128H192v768h640zm-26.496-64L640 154.496V320zM160 64h480l256 256v608a32 32 0 0 1-32 32H160a32 32 0 0 1-32-32V96a32 32 0 0 1 32-32m160 448h384v64H320zm0-192h160v64H320zm0 384h384v64H320z"></path>
                  </svg>
                </i>
                {{ materialForm.title || '未知文件名' }}
              </el-link>
            </div>
            <div>文件大小: {{ formatFileSize(materialForm.fileSize || 0) }}</div>
            <div>文件类型: {{ materialForm.fileType || '未知' }}</div>
          </div>
        </el-form-item>
        <el-form-item label="替换文件">
          <el-upload
            ref="editUploadRef"
            class="upload-demo"
            action=""
            :auto-upload="false"
            :show-file-list="true"
            :on-change="handleEditFileChange"
            :limit="1"
            :before-upload="beforeUpload"
            accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.zip,.rar,.7z,.jpg,.jpeg,.png,.gif,.mp4,.avi,.mov"
          >
            <el-button type="primary">选择新文件</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持格式：PDF、Word、Excel、PPT、TXT、压缩包、图片、视频等，单个文件不超过100MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="文件信息" v-if="materialForm.file">
          <div class="file-info">
            <div>文件大小: {{ formatFileSize(materialForm.fileSize || 0) }}</div>
            <div>文件类型: {{ materialForm.fileType || '未知' }}</div>
          </div>
        </el-form-item>
        <el-form-item label="当前封面" v-if="materialForm.id && materialForm.cover">
          <div class="current-cover-info">
            <el-image 
              v-if="materialForm.cover" 
              :src="getCoverUrl(materialForm.cover)" 
              :preview-src-list="[getCoverUrl(materialForm.cover)]"
              class="current-cover-preview"
              fit="cover"
              preview-teleported="true">
              <template #error>
                <div class="image-slot">
                  <el-icon><Picture /></el-icon>
                  <span>加载失败</span>
                </div>
              </template>
            </el-image>
            <div v-else class="no-cover">暂无封面</div>
          </div>
        </el-form-item>
        <el-form-item label="替换封面">
          <el-upload
            class="cover-uploader"
            action=""
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleEditCoverChange"
            accept=".jpg,.jpeg,.png,.gif"
          >
            <img v-if="materialForm.coverUrl" :src="materialForm.coverUrl" class="cover-preview" />
            <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="el-upload__tip">支持格式：JPG、PNG、GIF，建议尺寸300x400</div>
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="materialForm.description"
            type="textarea"
            placeholder="请输入描述"
            :rows="4"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-tree-select
            v-model="materialForm.categoryId"
            :data="categoryTree"
            placeholder="请选择分类"
            check-strictly
            :props="{ label: 'name', value: 'id', children: 'children' }"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="公开状态">
          <el-radio-group v-model="materialForm.isPublic">
            <el-radio :label="1">公开</el-radio>
            <el-radio :label="0">不公开</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number
            v-model="materialForm.sortOrder"
            :min="0"
            :precision="0"
            placeholder="请输入排序号"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveMaterial">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 上传对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传资料"
      width="600px"
    >
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="标题">
          <el-input
            v-model="uploadForm.title"
            placeholder="请输入标题"
            clearable
          />
        </el-form-item>
        <el-form-item label="选择文件">
          <el-upload
            ref="uploadRef"
            class="upload-demo"
            action=""
            :auto-upload="false"
            :show-file-list="true"
            :on-change="handleFileChange"
            :limit="1"
            :before-upload="beforeUpload"
            accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.zip,.rar,.7z,.jpg,.jpeg,.png,.gif,.mp4,.avi,.mov"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持格式：PDF、Word、Excel、PPT、TXT、压缩包、图片、视频等，单个文件不超过100MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="文件信息" v-if="uploadForm.file">
          <div class="file-info">
            <div>文件大小: {{ formatFileSize(uploadForm.fileSize) }}</div>
            <div>文件类型: {{ uploadForm.fileType || '未知' }}</div>
          </div>
        </el-form-item>
        <el-form-item label="封面">
          <el-upload
            class="cover-uploader"
            action=""
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleCoverChange"
            accept=".jpg,.jpeg,.png,.gif"
          >
            <img v-if="uploadForm.coverUrl" :src="uploadForm.coverUrl" class="cover-preview" />
            <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="el-upload__tip">支持格式：JPG、PNG、GIF，建议尺寸300x400</div>
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="uploadForm.description"
            type="textarea"
            placeholder="请输入描述"
            :rows="4"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-tree-select
            v-model="uploadForm.categoryId"
            :data="categoryTree"
            placeholder="请选择分类"
            check-strictly
            :props="{ label: 'name', value: 'id', children: 'children' }"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number
            v-model="uploadForm.sortOrder"
            :min="0"
            :precision="0"
            placeholder="请输入排序号"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cancelUpload">取消</el-button>
          <el-button type="primary" @click="submitUpload">确定上传</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 查看对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="资料详情"
      width="800px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ previewMaterial.id }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ previewMaterial.title }}</el-descriptions-item>
        <el-descriptions-item label="文件大小">
          {{ formatFileSize(previewMaterial.fileSize || 0) }}
        </el-descriptions-item>
        <el-descriptions-item label="文件类型">{{ previewMaterial.fileType }}</el-descriptions-item>
        <el-descriptions-item label="封面" v-if="previewMaterial.cover">
          <el-image 
            :src="getCoverUrl(previewMaterial.cover)" 
            :preview-src-list="[getCoverUrl(previewMaterial.cover)]"
            style="width: 120px; height: 160px; object-fit: cover; border-radius: 4px;"
            fit="cover"
            :hide-on-click-modal="true"
            preview-teleported="true"
            lazy>
            <template #error>
              <div class="image-slot">
                <el-icon><Picture /></el-icon>
                <span>加载失败</span>
              </div>
            </template>
          </el-image>
        </el-descriptions-item>
        <el-descriptions-item label="上传时间">{{ previewMaterial.uploadTime }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="previewMaterial.reviewStatus === 1 ? 'success' : previewMaterial.reviewStatus === 2 ? 'danger' : 'warning'">
            {{ formatReviewStatus(previewMaterial.reviewStatus || 0) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="公开状态">
          <el-tag :type="previewMaterial.isPublic === 1 ? 'success' : 'info'">
            {{ formatPublicStatus(previewMaterial.isPublic || 0) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="previewMaterial.status === 0 ? 'success' : 'danger'">
            {{ formatMaterialStatus(previewMaterial.status || 0) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下载次数">{{ previewMaterial.downloadCount }}</el-descriptions-item>
        <el-descriptions-item label="浏览次数">{{ previewMaterial.viewCount }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ previewMaterial.description }}</el-descriptions-item>
      </el-descriptions>
      
      <div class="preview-operations" v-if="previewMaterial.id">
        <el-divider />
        <div class="operation-buttons">
          <el-button type="primary" @click="viewMaterialFile(previewMaterial)">
            <el-icon><View /></el-icon>
            查看文件
          </el-button>
          <el-button type="warning" @click="openDialog(previewMaterial)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button type="success" @click="reviewMaterial(previewMaterial.id!, 1)" v-if="previewMaterial.reviewStatus === 0">
            审核通过
          </el-button>
          <el-button type="danger" @click="reviewMaterial(previewMaterial.id!, 2)" v-if="previewMaterial.reviewStatus === 0">
            审核驳回
          </el-button>
          <el-button type="info" @click="updatePublic(previewMaterial.id!, previewMaterial.isPublic === 1 ? 0 : 1)">
            {{ previewMaterial.isPublic === 1 ? '设为不公开' : '设为公开' }}
          </el-button>
          <el-button type="warning" @click="updateStatus(previewMaterial.id!, previewMaterial.status === 0 ? 1 : 0)">
            {{ previewMaterial.status === 0 ? '设为违规禁用' : '设为正常' }}
          </el-button>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="previewDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.material-manage-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0;
  color: #333;
}

.search-container {
  background-color: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.operation-container {
  display: flex;
  gap: 8px;
}

.table-container {
  background-color: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  flex: 1;
  display: flex;
  flex-direction: column;
}

.pagination-container {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}

.preview-operations {
  margin-top: 16px;
}

.operation-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.upload-demo {
  width: 100%;
}

.cover-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.cover-uploader:hover {
  border-color: var(--el-color-primary);
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 60px;
  height: 80px;
  text-align: center;
  line-height: 80px;
}

.cover-preview {
  width: 60px;
  height: 80px;
  display: block;
  object-fit: cover;
}

.file-info {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
}

.file-info div {
  margin-bottom: 5px;
}

.file-info div:last-child {
  margin-bottom: 0;
}

.current-file-info {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
}

.current-file-info div {
  margin-bottom: 5px;
}

.current-file-info div:last-child {
  margin-bottom: 0;
}

.file-link {
  margin-top: 8px;
  margin-bottom: 8px;
}

.file-link .el-link {
  display: flex;
  align-items: center;
  font-size: 14px;
}

.file-link .el-link .el-icon {
  margin-right: 8px;
}

.current-cover-info {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.current-cover-preview {
  width: 60px;
  height: 80px;
  display: block;
  object-fit: cover;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.no-cover {
  width: 60px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  color: #909399;
  font-size: 14px;
}

.no-cover-mini {
  width: 60px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  color: #909399;
  font-size: 12px;
  text-align: center;
}

.image-slot {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 60px;
  height: 80px;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 12px;
}

.image-slot .el-icon {
  margin-bottom: 4px;
  font-size: 16px;
}
</style>