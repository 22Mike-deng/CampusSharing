// pages/download/download.js
// 获取应用实例和API工具
const app = getApp();
const api = require('../../utils/api');

Page({

  /**
   * 页面的初始数据
   */
  data: {
    downloadRecords: [], // 下载记录列表
    isLoading: true, // 是否正在加载
    page: 1, // 当前页码
    pageSize: 10, // 每页记录数
    hasMoreRecords: true, // 是否还有更多记录
    baseUrl: '', // 后端接口基础地址
    currentUserId: 0, // 当前登录用户ID
    downloadProgress: {}, // 下载进度映射，key为materialId，value为进度值（0-100）
    isRefreshing: false // 是否正在刷新
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad() {
    // 检查登录状态
    if (!app.checkLoginStatus()) {
      return;
    }
    
    // 初始化基础URL和当前用户ID
    this.setData({
      baseUrl: app.globalData.baseUrl,
      currentUserId: app.globalData.userId || app.globalData.userInfo?.id || 0
    });
    
    // 获取下载记录
    this.getDownloadRecords();
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    // 当页面显示时，重新获取下载记录
    this.setData({
      page: 1,
      downloadRecords: [],
      hasMoreRecords: true
    });
    this.getDownloadRecords();
  },

  /**
   * 获取下载记录
   */
  getDownloadRecords() {
    const self = this;
    const { currentUserId, page, pageSize, hasMoreRecords } = self.data;
    
    // 如果没有更多记录，直接返回
    if (!hasMoreRecords) {
      return;
    }
    
    // 显示加载状态
    self.setData({
      isLoading: true
    });
    
    // 调用API获取下载记录
    api.getDownloadRecords(currentUserId, page, pageSize)
      .then(data => {
        if (data && data.code === 200 && data.data) {
          const { records, total, size, current } = data.data;
          
          // 处理下载记录，添加资料详情
          self.processDownloadRecords(records)
            .then(processedRecords => {
              // 更新下载记录列表
              let updatedRecords = [];
              if (page === 1) {
                // 第一页，直接替换列表
                updatedRecords = processedRecords;
              } else {
                // 非第一页，追加到现有列表
                updatedRecords = [...self.data.downloadRecords, ...processedRecords];
              }
              
              // 判断是否还有更多记录
              const hasMore = updatedRecords.length < total;
              
              // 更新页面数据
              self.setData({
                downloadRecords: updatedRecords,
                hasMoreRecords: hasMore,
                page: current + 1
              });
            });
        } else {
          console.error('获取下载记录失败：', data);
          self.setData({
            hasMoreRecords: false
          });
        }
      })
      .catch(err => {
        console.error('获取下载记录异常：', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
      })
      .finally(() => {
        // 隐藏加载状态
        self.setData({
          isLoading: false,
          isRefreshing: false
        });
        
        // 停止下拉刷新
        wx.stopPullDownRefresh();
      });
  },

  /**
   * 处理下载记录，获取关联的资料详情
   * @param {Array} records 下载记录列表
   * @returns {Promise} 处理后的下载记录列表
   */
  processDownloadRecords(records) {
    const self = this;
    return new Promise((resolve, reject) => {
      if (!records || records.length === 0) {
        resolve([]);
        return;
      }
      
      // 获取所有资料ID
      const materialIds = records.map(record => record.materialId);
      
      // 调用API获取所有资料详情
      // 注意：这里需要根据实际API接口调整，可能需要多次请求
      const promises = materialIds.map(materialId => {
        return api.getMaterialById(materialId)
          .then(data => {
            if (data && data.code === 200 && data.data) {
              return data.data;
            }
            return null;
          })
          .catch(err => {
            console.error(`获取资料详情失败：${materialId}`, err);
            return null;
          });
      });
      
      // 等待所有请求完成
      Promise.all(promises)
        .then(materials => {
          // 将资料详情合并到下载记录中
        const processedRecords = records.map((record, index) => {
          return {
            ...record,
            material: materials[index],
            downloadTime: self.formatTime(record.downloadTime), // 格式化下载时间
            downloadProgress: self.data.downloadProgress[record.materialId] || 100 // 默认进度为100%
          };
        });
        resolve(processedRecords);
        })
        .catch(err => {
          console.error('处理下载记录失败：', err);
          resolve(records);
        });
    });
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    // 重置页码和下载记录列表
    this.setData({
      page: 1,
      downloadRecords: [],
      hasMoreRecords: true,
      isRefreshing: true
    });
    
    // 重新获取下载记录
    this.getDownloadRecords();
  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {
    // 加载更多下载记录
    this.getDownloadRecords();
  },

  /**
   * 跳转到资料详情页
   */
  navigateToMaterialDetail(e) {
    const materialId = e.currentTarget.dataset.materialid;
    wx.navigateTo({
      url: `/pages/detail/detail?id=${materialId}`
    });
  },

  /**
   * 重新下载资料
   */
  reDownloadMaterial(e) {
    const self = this;
    const materialId = e.currentTarget.dataset.materialid;
    const { currentUserId } = self.data;
    
    // 更新下载进度为0
    self.setData({
      [`downloadProgress[${materialId}]`]: 0
    });
    
    // 调用API记录下载行为
    api.downloadMaterial(currentUserId, materialId)
      .then(data => {
        if (data && data.code === 200) {
          // 下载记录成功，开始实际下载文件
          self.startFileDownload(materialId);
        } else {
          // 下载失败，可能是超过限制
          wx.showToast({
            title: data.msg || '下载失败，检测到频繁下载，请稍后重试',
            icon: 'none'
          });
          // 更新下载进度为100%（表示下载失败）
          self.setData({
            [`downloadProgress[${materialId}]`]: 100
          });
        }
      })
      .catch(err => {
        console.error('记录下载行为失败：', err);
        wx.showToast({
          title: '下载失败，请稍后重试',
          icon: 'none'
        });
        // 更新下载进度为100%（表示下载失败）
        self.setData({
          [`downloadProgress[${materialId}]`]: 100
        });
      });
  },

  /**
   * 格式化时间
   */
  formatTime(timeStr) {
    if (!timeStr) return '';
    
    // 尝试转换时间格式
    const date = new Date(timeStr);
    if (isNaN(date.getTime())) {
      // 如果转换失败，直接返回原字符串
      return timeStr;
    }
    
    // 格式化时间为YYYY-MM-DD HH:mm:ss
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  },
  
  /**
   * 开始下载文件
   * @param {number} materialId 资料ID
   */
  startFileDownload(materialId) {
    const self = this;
    
    // 查找对应的资料信息
    const record = self.data.downloadRecords.find(item => item.materialId === materialId);
    if (!record || !record.material) {
      return;
    }
    
    // 创建下载任务
    const downloadTask = wx.downloadFile({
      url: this.data.baseUrl + record.material.fileUrl,
      success: function(res) {
        if (res.statusCode === 200) {
          // 下载成功
          wx.openDocument({
            filePath: res.tempFilePath,
            showMenu: true,
            success: function() {
              // 打开文件成功，提示用户下载成功
              wx.showToast({
                title: '下载成功',
                icon: 'success'
              });
            }
          });
        } else {
          // 下载失败
          wx.showToast({
            title: '文件下载失败',
            icon: 'none'
          });
        }
      },
      fail: function(err) {
        console.error('文件下载失败：', err);
        wx.showToast({
          title: '文件下载失败',
          icon: 'none'
        });
      },
      complete: function() {
        // 无论成功失败，都将下载进度设置为100%
        self.setData({
          [`downloadProgress[${materialId}]`]: 100
        });
      }
    });
    
    // 监听下载进度
    downloadTask.onProgressUpdate(function(res) {
      self.setData({
        [`downloadProgress[${materialId}]`]: res.progress
      });
    });
  }
})