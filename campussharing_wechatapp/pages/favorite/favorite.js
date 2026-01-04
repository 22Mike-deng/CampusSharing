// pages/favorite/favorite.js
// 获取应用实例和API工具
const app = getApp();
const api = require('../../utils/api');

Page({

  /**
   * 页面的初始数据
   */
  data: {
    favoriteMaterials: [], // 收藏的资料列表
    isLoading: true // 是否正在加载
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad() {
    // 检查登录状态
    if (!app.checkLoginStatus()) {
      return;
    }
    
    // 获取用户收藏的资料列表
    this.getFavoriteMaterials();
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    // 页面显示时重新获取收藏列表，确保数据最新
    this.getFavoriteMaterials();
  },

  /**
   * 获取用户收藏的资料列表
   */
  getFavoriteMaterials() {
    const self = this;
    
    // 显示加载状态
    self.setData({
      isLoading: true
    });
    
    // 获取用户ID（实际项目中应该从登录状态获取）
    const userId = app.globalData.userId || app.globalData.userInfo?.id || 1; // 优先使用userId，其次从userInfo中获取id，最后使用默认值
    
    // 调用API获取收藏资料列表
    api.getFavoriteMaterials(userId)
      .then(data => {
        if (data && data.code === 200 && data.data) {
          let favoriteMaterials = data.data;
          
          // 处理封面图片路径和文件路径，添加后端基础地址
          favoriteMaterials = favoriteMaterials.map(material => {
            // 处理封面图片路径
            if (material.cover && !material.cover.startsWith('http')) {
              material.cover = app.globalData.baseUrl + material.cover;
            }
            
            // 处理文件路径
            if (material.fileUrl && !material.fileUrl.startsWith('http')) {
              material.fileUrl = app.globalData.baseUrl + material.fileUrl;
            }
            
            return material;
          });
          
          // 设置收藏资料列表
          self.setData({
            favoriteMaterials: favoriteMaterials,
            isLoading: false
          });
        } else {
          console.error('获取收藏资料列表失败：', data);
          self.setData({
            favoriteMaterials: [],
            isLoading: false
          });
        }
      })
      .catch(err => {
        console.error('获取收藏资料列表异常：', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
        self.setData({
          favoriteMaterials: [],
          isLoading: false
        });
      });
  },

  /**
   * 格式化文件大小
   * @param {number} bytes 文件大小（字节）
   * @returns {string} 格式化后的文件大小
   */
  formattedFileSize(bytes) {
    if (bytes < 1024) {
      return bytes + ' B';
    } else if (bytes < 1024 * 1024) {
      return (bytes / 1024).toFixed(2) + ' KB';
    } else {
      return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
    }
  },

  /**
   * 跳转到资料详情页
   * @param {object} e 事件对象
   */
  goToDetail(e) {
    const materialId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/detail/detail?id=${materialId}`
    });
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    // 下拉刷新时重新获取收藏列表
    this.getFavoriteMaterials();
    wx.stopPullDownRefresh();
  }
});