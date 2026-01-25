<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 顶部导航栏 -->
    <header class="bg-white shadow-sm">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex items-center">
            <h1 class="text-xl font-bold text-gray-900">仪表盘</h1>
          </div>
        </div>
      </div>
    </header>

    <!-- 主要内容区域 -->
    <main class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
      <!-- 右侧悬浮导航 -->
      <div class="fixed right-8 top-24 z-10 flex flex-col gap-4">
        <el-tooltip content="未处理反馈" placement="left">
          <div class="relative">
            <el-button 
              type="primary" 
              round 
              :icon="Message"
              size="large"
              @click="navigateToFeedback"
            >
              <span class="absolute -top-1 -right-1 bg-red-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
                {{ unprocessedFeedbackCount }}
              </span>
            </el-button>
          </div>
        </el-tooltip>
        <el-tooltip content="未处理举报" placement="left">
          <div class="relative">
            <el-button 
              type="warning" 
              round 
              :icon="Warning"
              size="large"
              @click="navigateToReport"
            >
              <span class="absolute -top-1 -right-1 bg-red-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
                {{ unprocessedReportCount }}
              </span>
            </el-button>
          </div>
        </el-tooltip>
      </div>

      <!-- 统计卡片 -->
      <div class="grid grid-cols-1 md:grid-cols-3 lg:grid-cols-5 gap-6 mb-8" v-loading="loading">
        <el-card shadow="hover" class="cursor-pointer" @click="navigateToUser">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-500">用户总数</p>
              <h3 class="text-2xl font-bold text-gray-900 mt-1">{{ totalStats.userCount }}</h3>
            </div>
            <div class="bg-blue-100 p-3 rounded-full">
              <User class="text-blue-600 text-xl" />
            </div>
          </div>
        </el-card>

        <el-card shadow="hover" class="cursor-pointer" @click="navigateToMaterial">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-500">资料总数</p>
              <h3 class="text-2xl font-bold text-gray-900 mt-1">{{ totalStats.materialCount }}</h3>
            </div>
            <div class="bg-green-100 p-3 rounded-full">
              <Document class="text-green-600 text-xl" />
            </div>
          </div>
        </el-card>

        <el-card shadow="hover" class="cursor-pointer" @click="navigateToTag">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-500">标签总数</p>
              <h3 class="text-2xl font-bold text-gray-900 mt-1">{{ totalStats.tagCount }}</h3>
            </div>
            <div class="bg-purple-100 p-3 rounded-full">
              <CollectionTag class="text-purple-600 text-xl" />
            </div>
          </div>
        </el-card>

        <el-card shadow="hover" class="cursor-pointer" @click="navigateToCategory">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-500">分类总数</p>
              <h3 class="text-2xl font-bold text-gray-900 mt-1">{{ totalStats.categoryCount }}</h3>
            </div>
            <div class="bg-orange-100 p-3 rounded-full">
              <Grid class="text-orange-600 text-xl" />
            </div>
          </div>
        </el-card>
        
        <el-card shadow="hover" class="cursor-pointer" @click="navigateToMaterial">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-sm text-gray-500">下载次数</p>
              <h3 class="text-2xl font-bold text-gray-900 mt-1">{{ totalStats.downloadCount }}</h3>
            </div>
            <div class="bg-teal-100 p-3 rounded-full">
              <Download class="text-teal-600 text-xl" />
            </div>
          </div>
        </el-card>
      </div>

      <!-- 第二行：下载次数趋势图 -->
      <div class="grid grid-cols-1 gap-6 mt-8">
        <el-card shadow="hover">
          <template #header>
            <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-2">
              <span class="text-lg font-medium">下载次数趋势</span>
              <div class="flex flex-wrap gap-2 w-full md:w-auto">
                <el-select v-model="downloadChartType" placeholder="图表类型" size="small" style="width: 100px;">
                  <el-option label="折线图" value="line" />
                  <el-option label="柱状图" value="bar" />
                </el-select>
              </div>
            </div>
          </template>
          <div ref="downloadChartRef" class="w-full h-80" v-loading="chartLoading"></div>
        </el-card>
      </div>

      <!-- 第三行：用户总数趋势图和资料总数趋势图 -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
        <!-- 用户总数趋势图 -->
        <el-card shadow="hover">
          <template #header>
            <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-2">
              <span class="text-lg font-medium">用户总数趋势</span>
              <div class="flex flex-wrap gap-2 w-full md:w-auto">
                <el-select v-model="userChartType" placeholder="图表类型" size="small" style="width: 100px;">
                  <el-option label="折线图" value="line" />
                  <el-option label="曲线图" value="smooth" />
                  <el-option label="柱状图" value="bar" />
                  <el-option label="饼状图" value="pie" />
                </el-select>
                <el-select v-model="userFilterType" placeholder="筛选条件" size="small" style="width: 110px;">
                  <el-option label="用户总数" value="" />
                  <el-option label="登录状态" value="login" />
                  <el-option label="禁用状态" value="disable" />
                  <el-option label="用户性别" value="gender" />
                </el-select>
                <el-select v-model="userFilterValue" placeholder="筛选值" size="small" :disabled="!userFilterType" style="width: 100px;">
                  <el-option label="全部" value="" />
                  <template v-if="userFilterType === 'login'">
                    <el-option label="未登录" value="0" />
                    <el-option label="已登录" value="1" />
                  </template>
                  <template v-else-if="userFilterType === 'disable'">
                    <el-option label="正常" value="0" />
                    <el-option label="禁言" value="1" />
                    <el-option label="封禁" value="2" />
                  </template>
                  <template v-else-if="userFilterType === 'gender'">
                    <el-option label="男" value="0" />
                    <el-option label="女" value="1" />
                    <el-option label="未知" value="2" />
                  </template>
                </el-select>
              </div>
            </div>
          </template>
          <div ref="userChartRef" class="w-full h-80" v-loading="chartLoading"></div>
        </el-card>

        <!-- 资料总数趋势图 -->
        <el-card shadow="hover">
          <template #header>
            <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-2">
              <span class="text-lg font-medium">资料总数趋势</span>
              <div class="flex flex-wrap gap-2 w-full md:w-auto">
                <el-select v-model="materialChartType" placeholder="图表类型" size="small" style="width: 100px;">
                  <el-option label="折线图" value="line" />
                  <el-option label="曲线图" value="smooth" />
                  <el-option label="柱状图" value="bar" />
                  <el-option label="饼状图" value="pie" />
                </el-select>
                <el-select v-model="materialFilterType" placeholder="筛选条件" size="small" style="width: 110px;">
                  <el-option label="资料总数" value="" />
                  <el-option label="公开状态" value="isPublic" />
                </el-select>
                <el-select v-model="materialFilter" placeholder="筛选值" size="small" :disabled="!materialFilterType" style="width: 100px;">
                  <el-option label="全部" value="" />
                  <el-option label="公开" value="1" />
                  <el-option label="不公开" value="0" />
                </el-select>
              </div>
            </div>
          </template>
          <div ref="materialChartRef" class="w-full h-80" v-loading="chartLoading"></div>
        </el-card>
      </div>

      <!-- 第四行：标签总数趋势图和分类总数趋势图 -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <!-- 标签总数趋势图 -->
        <el-card shadow="hover">
          <template #header>
            <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-2">
              <span class="text-lg font-medium">标签总数趋势</span>
              <div class="flex flex-wrap gap-2 w-full md:w-auto">
                <el-select v-model="tagChartType" placeholder="图表类型" size="small" style="width: 100px;">
                  <el-option label="折线图" value="line" />
                  <el-option label="曲线图" value="smooth" />
                  <el-option label="柱状图" value="bar" />
                  <el-option label="饼状图" value="pie" />
                </el-select>
              </div>
            </div>
          </template>
          <div ref="tagChartRef" class="w-full h-80" v-loading="chartLoading"></div>
        </el-card>

        <!-- 分类总数趋势图 -->
        <el-card shadow="hover">
          <template #header>
            <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-2">
              <span class="text-lg font-medium">分类总数趋势</span>
              <div class="flex flex-wrap gap-2 w-full md:w-auto">
                <el-select v-model="categoryChartType" placeholder="图表类型" size="small" style="width: 100px;">
                  <el-option label="折线图" value="line" />
                  <el-option label="曲线图" value="smooth" />
                  <el-option label="柱状图" value="bar" />
                  <el-option label="饼状图" value="pie" />
                </el-select>
              </div>
            </div>
          </template>
          <div ref="categoryChartRef" class="w-full h-80" v-loading="chartLoading"></div>
        </el-card>
      </div>
      
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import * as echarts from 'echarts';
import {
  Message,
  Warning,
  User,
  Document,
  CollectionTag,
  Grid,
  Download
} from '@element-plus/icons-vue';

// 定义统计数据类型
interface TotalStats {
  userCount: number;
  materialCount: number;
  tagCount: number;
  categoryCount: number;
  downloadCount: number;
}

// 定义趋势数据类型
interface TrendData {
  date: string;
  count: number;
}

// 状态管理
const router = useRouter();
const isLoggingOut = ref(false);

// 加载状态
const loading = ref(true);
const chartLoading = ref(true);

// 基础统计数据
const totalStats = ref<TotalStats>({
  userCount: 0,
  materialCount: 0,
  tagCount: 0,
  categoryCount: 0,
  downloadCount: 0
});

// 未处理数量
const unprocessedFeedbackCount = ref(0);
const unprocessedReportCount = ref(0);

// 图表类型
const userChartType = ref('line');
const materialChartType = ref('line');
const tagChartType = ref('line');
const categoryChartType = ref('line');

// 筛选条件
const userFilterType = ref('');
const userFilterValue = ref('');
const materialFilterType = ref('');
const materialFilter = ref('');

// 图表实例
let userChart: echarts.ECharts | null = null;
let materialChart: echarts.ECharts | null = null;
let tagChart: echarts.ECharts | null = null;
let categoryChart: echarts.ECharts | null = null;
let downloadChart: echarts.ECharts | null = null;

// 图表容器引用
const userChartRef = ref<HTMLElement | null>(null);
const materialChartRef = ref<HTMLElement | null>(null);
const tagChartRef = ref<HTMLElement | null>(null);
const categoryChartRef = ref<HTMLElement | null>(null);
const downloadChartRef = ref<HTMLElement | null>(null);

// 下载图表类型
const downloadChartType = ref('line');

// 获取基础统计数据
async function fetchTotalStats() {
  try {
    const response = await axios.get('/api/admin/count/total');
    totalStats.value = response.data;
  } catch (error) {
    console.error('获取统计数据失败:', error);
  }
}

// 获取未处理反馈数量
async function fetchUnprocessedFeedbackCount() {
  try {
    const response = await axios.get('/api/admin/count/feedback/unprocessed');
    unprocessedFeedbackCount.value = response.data.count;
  } catch (error) {
    console.error('获取未处理反馈数量失败:', error);
  }
}

// 获取未处理举报数量
async function fetchUnprocessedReportCount() {
  try {
    const response = await axios.get('/api/admin/count/report/unprocessed');
    unprocessedReportCount.value = response.data.count;
  } catch (error) {
    console.error('获取未处理举报数量失败:', error);
  }
}

// 获取用户趋势数据
async function fetchUserTrend() {
  try {
    const params: any = {};
    let chartTitle = '用户总数趋势';
    
    // 如果选择了筛选类型，发送type参数并更新标题
    if (userFilterType.value) {
      params.type = userFilterType.value;
      
      // 根据筛选类型动态更新标题
      if (userFilterType.value === 'login') {
        chartTitle = '用户登录趋势';
      } else if (userFilterType.value === 'disable') {
        chartTitle = '用户禁用趋势';
      } else if (userFilterType.value === 'gender') {
        chartTitle = '用户性别趋势';
      }
      
      // 只有当有筛选值时才发送value参数
      if (userFilterValue.value !== '') {
        params.value = userFilterValue.value;
        
        // 如果选择了具体筛选值，更新标题显示具体分类
        if (userFilterType.value === 'login') {
          chartTitle += ` - ${userFilterValue.value === '0' ? '未登录' : '已登录'}`;
        } else if (userFilterType.value === 'disable') {
          const statusMap: any = { '0': '正常', '1': '禁言', '2': '封禁' };
          chartTitle += ` - ${statusMap[userFilterValue.value] || ''}`;
        } else if (userFilterType.value === 'gender') {
          const genderMap: any = { '0': '男', '1': '女', '2': '未知' };
          chartTitle += ` - ${genderMap[userFilterValue.value] || ''}`;
        }
      }
    }
    
    const response = await axios.get('/api/admin/count/user/trend', { params });
    const trendData = response.data.trendData;
    const chartType = response.data.chartType || 'single';
    renderChart(userChartRef, userChart, trendData, userChartType.value, chartTitle, chartType);
  } catch (error) {
    console.error('获取用户趋势数据失败:', error);
  }
}

// 获取资料趋势数据
async function fetchMaterialTrend() {
  try {
    const params: any = {};
    let chartTitle = '资料总数趋势';
    
    // 如果选择了筛选类型，发送type参数并更新标题
    if (materialFilterType.value === 'isPublic') {
      // 只有当有筛选值时才发送参数
      if (materialFilter.value !== '') {
        params.isPublic = materialFilter.value;
        
        // 如果选择了具体筛选值，更新标题显示具体分类
        if (materialFilter.value === '0') {
          chartTitle = '资料总数趋势 - 不公开';
        } else if (materialFilter.value === '1') {
          chartTitle = '资料总数趋势 - 公开';
        }
      } else {
        chartTitle = '资料公开状态趋势';
      }
    }
    
    const response = await axios.get('/api/admin/count/material/trend', { params });
    const trendData = response.data.trendData;
    const chartType = response.data.chartType || 'single';
    renderChart(materialChartRef, materialChart, trendData, materialChartType.value, chartTitle, chartType);
  } catch (error) {
    console.error('获取资料趋势数据失败:', error);
  }
}

// 获取标签趋势数据
async function fetchTagTrend() {
  try {
    const response = await axios.get('/api/admin/count/tag/trend');
    const trendData = response.data.trendData;
    const chartType = response.data.chartType || 'single';
    renderChart(tagChartRef, tagChart, trendData, tagChartType.value, '标签总数趋势', chartType);
  } catch (error) {
    console.error('获取标签趋势数据失败:', error);
  }
}

// 获取分类趋势数据
async function fetchCategoryTrend() {
  try {
    const response = await axios.get('/api/admin/count/category/trend');
    const trendData = response.data.trendData;
    const chartType = response.data.chartType || 'single';
    renderChart(categoryChartRef, categoryChart, trendData, categoryChartType.value, '分类总数趋势', chartType);
  } catch (error) {
    console.error('获取分类趋势数据失败:', error);
  }
}

// 获取下载趋势数据
async function fetchDownloadTrend() {
  try {
    const response = await axios.get('/api/admin/count/download/trend');
    const trendData = response.data.trendData;
    const chartType = response.data.chartType || 'single';
    renderChart(downloadChartRef, downloadChart, trendData, downloadChartType.value, '下载次数趋势', chartType);
  } catch (error) {
    console.error('获取下载趋势数据失败:', error);
  }
}

// 渲染图表
function renderChart(
  chartRef: any, 
  chartInstance: echarts.ECharts | null, 
  data: any[], 
  type: string, 
  title: string,
  chartType: string = 'single'
) {
  if (!chartRef.value) return;
  
  // 初始化图表实例
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value);
  }
  
  // 图表配置基础部分
  const option: echarts.EChartsOption = {
    title: {
      text: title,
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#ccc',
      borderWidth: 1,
      textStyle: {
        color: '#333'
      }
    },
    legend: {
      data: [],
      top: 30,
      left: 'center',
      textStyle: {
        fontSize: 12
      },
      backgroundColor: 'rgba(255, 255, 255, 0.8)',
      borderRadius: 4,
      padding: [5, 10]
    },
    grid: {
      top: 80,
      bottom: 30,
      left: 60,
      right: 30,
      containLabel: true
    },
    xAxis: type !== 'pie' ? {
      type: 'category',
      data: [],
      axisLabel: {
        rotate: 45,
        fontSize: 12
      },
      axisLine: {
        lineStyle: {
          color: '#ccc'
        }
      }
    } : undefined,
    yAxis: type !== 'pie' ? {
      type: 'value',
      axisLabel: {
        fontSize: 12
      },
      axisLine: {
        lineStyle: {
          color: '#ccc'
        }
      },
      splitLine: {
        lineStyle: {
          color: '#f0f0f0',
          type: 'dashed'
        }
      }
    } : undefined,
    series: []
  };
  
  // 处理数据
  if (chartType === 'single') {
    // 单趋势数据
    const safeData = Array.isArray(data) ? data : [];
    const dates = safeData.map(item => item?.date || '');
    const counts = safeData.map(item => item?.count || 0);
    
    // 更新X轴数据
    if (type !== 'pie' && option.xAxis) {
      (option.xAxis as any).data = dates;
    }
    
    // 添加单系列数据
    option.series?.push({
      name: '数量',
      type: type === 'smooth' ? 'line' : type,
      smooth: type === 'smooth',
      data: type === 'pie' ? 
        safeData.map(item => ({ name: item?.date || '', value: item?.count || 0 })) : 
        counts,
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    });
    
    // 更新图例
    if (type === 'pie') {
      option.legend = {
        data: safeData.map(item => item?.date || ''),
        top: 30
      };
    }
  } else {
    // 多趋势数据
    const safeData = Array.isArray(data) ? data : [];
    
    // 收集所有日期，确保X轴包含所有数据点
    const allDates = new Set<string>();
    safeData.forEach(item => {
      const itemData = item?.data || [];
      itemData.forEach((dataItem: any) => {
        allDates.add(dataItem?.date || '');
      });
    });
    
    // 将日期排序
    const sortedDates = Array.from(allDates).sort();
    
    // 更新X轴数据
    if (type !== 'pie' && option.xAxis) {
      (option.xAxis as any).data = sortedDates;
    }
    
    // 为每个趋势添加系列数据
    safeData.forEach((item: any, index: number) => {
      const seriesName = item?.name || `系列${index + 1}`;
      const itemData = item?.data || [];
      
      // 准备系列数据
      let seriesData;
      if (type === 'pie') {
        // 饼图数据处理
        seriesData = itemData.map((dataItem: any) => ({
          name: dataItem?.date || '',
          value: dataItem?.count || 0
        }));
      } else {
        // 折线图/柱状图数据处理，确保每个日期都有对应的数据点
        seriesData = sortedDates.map(date => {
          const dataItem = itemData.find((d: any) => d?.date === date);
          return dataItem?.count || 0;
        });
      }
      
      // 添加系列
      option.series?.push({
        name: seriesName,
        type: type === 'smooth' ? 'line' : type,
        smooth: type === 'smooth',
        data: seriesData,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      });
      
      // 更新图例
      option.legend?.data?.push(seriesName);
    });
  }
  
  // 设置图表配置
  chartInstance.setOption(option);
}

// 监听窗口大小变化，调整图表大小
function handleResize() {
  userChart?.resize();
  materialChart?.resize();
  tagChart?.resize();
  categoryChart?.resize();
  downloadChart?.resize();
}

// 导航方法
function navigateToFeedback() {
  router.push('/feedbacks');
}

function navigateToReport() {
  router.push('/reports');
}

function navigateToUser() {
  router.push('/users');
}

function navigateToMaterial() {
  router.push('/materials');
}

function navigateToTag() {
  router.push('/tags');
}

function navigateToCategory() {
  router.push('/categories');
}

// 监听图表类型变化
watch(userChartType, () => {
  fetchUserTrend();
});

watch(materialChartType, () => {
  fetchMaterialTrend();
});

watch(tagChartType, () => {
  fetchTagTrend();
});

watch(categoryChartType, () => {
  fetchCategoryTrend();
});

watch(downloadChartType, () => {
  fetchDownloadTrend();
});

// 监听用户筛选类型变化，重置筛选值
watch(userFilterType, (newType, oldType) => {
  if (newType !== oldType) {
    userFilterValue.value = '';
    fetchUserTrend();
  }
});

// 监听用户筛选值变化
watch(userFilterValue, () => {
  fetchUserTrend();
});

// 监听资料筛选类型变化，重置筛选值
watch(materialFilterType, (newType, oldType) => {
  if (newType !== oldType) {
    materialFilter.value = '';
    fetchMaterialTrend();
  }
});

// 监听资料筛选值变化
watch(materialFilter, () => {
  fetchMaterialTrend();
});

// 组件挂载时执行
onMounted(() => {
  // 检查是否已登录
  const token = localStorage.getItem('adminToken');
  if (!token) {
    router.push('/login');
    return;
  }
  
  // 获取数据
  loadAllData();
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize);
});

// 加载所有数据
async function loadAllData() {
  loading.value = true;
  chartLoading.value = true;
  
  try {
    // 并行获取基础数据
    await Promise.all([
      fetchTotalStats(),
      fetchUnprocessedFeedbackCount(),
      fetchUnprocessedReportCount()
    ]);
    loading.value = false;
    
    // 初始化图表
    await Promise.all([
      fetchUserTrend(),
      fetchMaterialTrend(),
      fetchTagTrend(),
      fetchCategoryTrend(),
      fetchDownloadTrend()
    ]);
  } catch (error) {
    console.error('数据加载失败:', error);
  } finally {
    chartLoading.value = false;
  }
}

// 组件卸载时执行
onUnmounted(() => {
  // 销毁图表实例
  userChart?.dispose();
  materialChart?.dispose();
  tagChart?.dispose();
  categoryChart?.dispose();
  downloadChart?.dispose();
  
  // 移除事件监听
  window.removeEventListener('resize', handleResize);
});
</script>

<style scoped>
/* 额外的样式可以在这里添加 */
</style>