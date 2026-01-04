<template>
  <div class="file-view-container">
    <!-- 顶部导航栏 -->
    <el-header class="file-view-header">
      <div class="header-left">
        <el-button type="primary" plain @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>
      <div class="header-center">
        <h2>{{ fileName }}</h2>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="downloadFile">
          <el-icon><Download /></el-icon>
          下载
        </el-button>
      </div>
    </el-header>
    
    <!-- 内容区域 -->
    <el-main class="file-view-content">
      <!-- 加载状态 -->
      <el-skeleton :rows="10" animated v-if="loading"></el-skeleton>
      
      <!-- 错误提示 -->
      <el-empty description="文件查看失败" v-else-if="error">
        <el-button type="primary" @click="loadFile">重新加载</el-button>
      </el-empty>
      
      <!-- TXT文件内容 -->
      <el-card shadow="never" v-else-if="fileType === 'txt'">
        <pre class="txt-content">{{ fileContent }}</pre>
      </el-card>
      
      <!-- Word文件内容 -->
      <el-card shadow="never" v-else-if="['doc', 'docx'].includes(fileType)">
        <div class="word-content" v-html="fileContent"></div>
      </el-card>
      
      <!-- PDF文件内容 -->
      <el-card shadow="never" v-else-if="fileType === 'pdf'">
        <div class="pdf-content">
          <iframe :src="pdfUrl" width="100%" height="800px"></iframe>
        </div>
      </el-card>
      
      <!-- 图片文件内容 -->
      <el-card shadow="never" v-else-if="['png', 'jpeg', 'jpg', 'gif'].includes(fileType)">
        <div class="image-content">
          <el-image
            :src="imageUrl"
            fit="contain"
            preview-teleported="true"
          ></el-image>
        </div>
      </el-card>
      
      <!-- 音频文件内容 -->
      <el-card shadow="never" v-else-if="['mp3', 'wav'].includes(fileType)">
        <div class="audio-content">
          <audio controls :src="audioUrl" style="width: 100%;"></audio>
        </div>
      </el-card>
      
      <!-- 视频文件内容 -->
      <el-card shadow="never" v-else-if="['mp4', 'avi', 'mov'].includes(fileType)">
        <div class="video-content">
          <video controls :src="videoUrl" style="width: 100%; height: 800px;"></video>
        </div>
      </el-card>
      
      <!-- 其他文件类型 -->
      <el-empty v-else description="不支持的文件类型" />
    </el-main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import mammoth from 'mammoth'

// 路由相关
const route = useRoute()
const router = useRouter()

// 状态管理
const loading = ref(true)
const error = ref(false)
const fileContent = ref('')
const fileName = ref('')
const fileType = ref('')
const fileId = ref(0)

// 临时URL管理
const pdfUrl = ref('')
const imageUrl = ref('')
const audioUrl = ref('')
const videoUrl = ref('')
const tempUrls = ref<string[]>([])

// 组件挂载时加载文件
onMounted(() => {
  // 获取路由参数
  const id = Number(route.query.id)
  if (id) {
    fileId.value = id
    loadFile()
  } else {
    ElMessage.error('文件ID不存在')
    goBack()
  }
})

// 组件卸载前清理临时URL
onBeforeUnmount(() => {
  // 释放所有临时URL
  tempUrls.value.forEach(url => {
    URL.revokeObjectURL(url)
  })
})

// 返回上一页
const goBack = () => {
  router.back()
}

// 加载文件内容
const loadFile = async () => {
  loading.value = true
  error.value = false
  
  try {
    // 获取文件信息
    const fileInfoResponse = await request.get(`/admin/material/${fileId.value}`)
    const fileInfo = fileInfoResponse.data
    
    console.log("文件信息:", fileInfo)
    console.log("fileInfo.fileType:", fileInfo.fileType)
    console.log("fileInfo.fileUrl:", fileInfo.fileUrl)
    
    // 从fileUrl中提取真实的文件扩展名
    let realFileExtension = ''
    if (fileInfo.fileUrl && fileInfo.fileUrl.includes('.')) {
      realFileExtension = fileInfo.fileUrl.substring(fileInfo.fileUrl.lastIndexOf('.') + 1).toLowerCase()
      console.log("从fileUrl提取的真实扩展名:", realFileExtension)
    }
    
    // 设置文件名和类型
    fileName.value = fileInfo.title
    // 优先使用从fileUrl提取的真实扩展名，否则使用fileType
    fileType.value = realFileExtension || fileInfo.fileType?.toLowerCase() || ''
    
    console.log("设置后的fileType:", fileType.value)
    
    // 根据文件类型加载内容
    await loadFileContent(fileInfo)
  } catch (err) {
    console.error('加载文件失败:', err)
    error.value = true
    ElMessage.error('加载文件失败')
  } finally {
    loading.value = false
  }
}

// 根据文件类型加载内容
const loadFileContent = async (fileInfo: any) => {
  const currentFileType = fileType.value
  const chineseFileType = fileInfo.fileType?.toLowerCase() || ''
  
  console.log("currentFileType:", currentFileType)
  console.log("chineseFileType:", chineseFileType)
  
  // 定义支持的中文文件类型映射
  const chineseTypeMap: Record<string, string[]> = {
    '文本文件': ['txt', 'text'],
    'word文档': ['doc', 'docx'],
    'pdf文件': ['pdf'],
    '图片文件': ['png', 'jpeg', 'jpg', 'gif'],
    '音频文件': ['mp3', 'wav'],
    '视频文件': ['mp4', 'avi', 'mov']
  }
  
  // 获取中文类型对应的扩展名
  let chineseTypeExtensions: string[] = []
  for (const [chineseType, extensions] of Object.entries(chineseTypeMap)) {
    if (chineseFileType.includes(chineseType)) {
      chineseTypeExtensions = extensions
      break
    }
  }
  
  console.log("chineseTypeExtensions:", chineseTypeExtensions)
  
  // 优先使用从fileUrl提取的真实扩展名，或者中文类型映射的扩展名
  if (currentFileType === 'txt' || 
      chineseFileType.includes('文本文件') || 
      chineseTypeExtensions.includes('txt')) {
    console.log("识别为TXT文件，调用loadTxtContent")
    await loadTxtContent()
  } else if (['doc', 'docx'].includes(currentFileType) || 
             chineseFileType.includes('word') || 
             chineseTypeExtensions.some(ext => ['doc', 'docx'].includes(ext))) {
    console.log("识别为Word文件，调用loadWordContent")
    await loadWordContent()
  } else if (currentFileType === 'pdf' || 
             chineseFileType.includes('pdf') || 
             chineseTypeExtensions.includes('pdf')) {
    console.log("识别为PDF文件，调用loadPdfContent")
    await loadPdfContent()
  } else if (['png', 'jpeg', 'jpg', 'gif'].includes(currentFileType) || 
             chineseFileType.includes('图片') || 
             chineseTypeExtensions.some(ext => ['png', 'jpeg', 'jpg', 'gif'].includes(ext))) {
    console.log("识别为图片文件，调用loadImageContent")
    await loadImageContent()
  } else if (['mp3', 'wav'].includes(currentFileType) || 
             chineseFileType.includes('音频') || 
             chineseTypeExtensions.some(ext => ['mp3', 'wav'].includes(ext))) {
    console.log("识别为音频文件，调用loadAudioContent")
    await loadAudioContent()
  } else if (['mp4', 'avi', 'mov'].includes(currentFileType) || 
             chineseFileType.includes('视频') || 
             chineseTypeExtensions.some(ext => ['mp4', 'avi', 'mov'].includes(ext))) {
    console.log("识别为视频文件，调用loadVideoContent")
    await loadVideoContent()
  } else {
    console.log("识别为不支持的文件类型")
    fileContent.value = '不支持的文件类型'
  }
}

// 加载TXT文件内容
const loadTxtContent = async () => {
  console.log("开始加载TXT文件内容")
  console.log("请求URL:", `/admin/material/view/${fileId.value}`)
  
  try {
    const response = await request.get(`/admin/material/view/${fileId.value}`, {
      responseType: 'text'
    })
    
    console.log("TXT文件请求成功")
    console.log("响应类型:", response.config.responseType)
    console.log("响应数据长度:", response.data.length)
    console.log("响应数据前100字符:", response.data.substring(0, 100))
    
    fileContent.value = response.data
    console.log("TXT文件内容设置成功")
  } catch (err) {
    console.error("加载TXT文件失败:", err)
    fileContent.value = '加载TXT文件失败'
  }
}

// 加载Word文件内容
const loadWordContent = async () => {
  const response = await request.get(`/admin/material/view/${fileId.value}`, {
    responseType: 'blob'
  })
  
  // 使用mammoth.js转换Word文档为HTML
  try {
    const arrayBuffer = await response.data.arrayBuffer()
    const result = await mammoth.convertToHtml({
      arrayBuffer: arrayBuffer
    })
    
    fileContent.value = result.value
  } catch (err) {
    console.error('Word文档转换失败:', err)
    fileContent.value = 'Word文档转换失败，请下载查看'
  }
}

// 加载PDF文件内容
const loadPdfContent = async () => {
  const response = await request.get(`/admin/material/view/${fileId.value}`, {
    responseType: 'blob'
  })
  
  // 创建临时URL
  const blobUrl = URL.createObjectURL(response.data)
  pdfUrl.value = blobUrl
  tempUrls.value.push(blobUrl)
}

// 加载图片文件内容
const loadImageContent = async () => {
  const response = await request.get(`/admin/material/view/${fileId.value}`, {
    responseType: 'blob'
  })
  
  // 创建临时URL
  const blobUrl = URL.createObjectURL(response.data)
  imageUrl.value = blobUrl
  tempUrls.value.push(blobUrl)
}

// 加载音频文件内容
const loadAudioContent = async () => {
  const response = await request.get(`/admin/material/view/${fileId.value}`, {
    responseType: 'blob'
  })
  
  // 创建临时URL
  const blobUrl = URL.createObjectURL(response.data)
  audioUrl.value = blobUrl
  tempUrls.value.push(blobUrl)
}

// 加载视频文件内容
const loadVideoContent = async () => {
  const response = await request.get(`/admin/material/view/${fileId.value}`, {
    responseType: 'blob'
  })
  
  // 创建临时URL
  const blobUrl = URL.createObjectURL(response.data)
  videoUrl.value = blobUrl
  tempUrls.value.push(blobUrl)
}

// 下载文件
const downloadFile = async () => {
  try {
    const response = await request.get(`/admin/material/download/${fileId.value}`, {
      responseType: 'blob'
    })
    
    // 创建下载链接
    const blob = response.data
    const blobUrl = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = blobUrl
    link.download = fileName.value + '.' + fileType.value
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    // 释放临时URL
    setTimeout(() => {
      URL.revokeObjectURL(blobUrl)
    }, 5000)
  } catch (err) {
    console.error('下载文件失败:', err)
    ElMessage.error('下载文件失败')
  }
}
</script>

<style scoped>
.file-view-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100%;
}

.file-view-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-left, .header-right {
  display: flex;
  align-items: center;
}

.header-center {
  flex: 1;
  text-align: center;
}

.header-center h2 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.file-view-content {
  flex: 1;
  overflow: auto;
  background-color: #f5f7fa;
  padding: 20px;
}

.txt-content {
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: monospace;
  line-height: 1.6;
  padding: 16px;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.word-content {
  padding: 16px;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  line-height: 1.6;
}

.pdf-content, .image-content, .audio-content, .video-content {
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  padding: 16px;
  text-align: center;
}

.word-content img {
  max-width: 100%;
  height: auto;
}

.word-content table {
  border-collapse: collapse;
  width: 100%;
  margin: 16px 0;
}

.word-content table, .word-content th, .word-content td {
  border: 1px solid #ddd;
  padding: 8px;
}

.word-content th {
  background-color: #f2f2f2;
}
</style>
