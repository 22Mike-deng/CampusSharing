// pages/search/search.js
// 获取应用实例和API工具
const app = getApp();
const api = require('../../utils/api');

Page({
  /**
   * 页面的初始数据
   */
  data: {
    keyword: '', // 搜索关键词
    searchResult: [], // 搜索结果
    isLoading: false, // 是否正在加载
    hasMore: true, // 是否还有更多数据
    page: 1, // 当前页码
    pageSize: 10 // 每页数量
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    // 检查登录状态
    if (!app.checkLoginStatus()) {
      return;
    }
    
    // 获取传递的搜索关键词
    const keyword = options.keyword;
    if (keyword) {
      // 设置关键词并执行搜索
      this.setData({
        keyword: decodeURIComponent(keyword)
      });
      this.searchMaterials(decodeURIComponent(keyword), true);
    }
  },

  /**
   * 搜索输入事件
   */
  onSearchInput(e) {
    this.setData({
      keyword: e.detail.value
    });
  },

  /**
   * 搜索事件
   */
  onSearch() {
    const keyword = this.data.keyword.trim();
    if (!keyword) {
      wx.showToast({
        title: '请输入搜索关键词',
        icon: 'none'
      });
      return;
    }
    
    // 执行搜索
    this.searchMaterials(keyword, true);
  },

  /**
   * 搜索资料
   * @param {string} keyword 搜索关键词
   * @param {boolean} refresh 是否刷新数据
   */
  searchMaterials(keyword, refresh = false) {
    const self = this;
    
    // 如果是刷新，重置页码和数据
    if (refresh) {
      self.setData({
        page: 1,
        hasMore: true,
        searchResult: [],
        isLoading: true
      });
    } else {
      // 如果不是刷新，只显示加载状态
      self.setData({
        isLoading: true
      });
    }
    
    // 调用API搜索资料
    api.searchMaterials(keyword, self.data.page, self.data.pageSize)
      .then(data => {
        if (data && data.code === 200 && data.data) {
          let materials = data.data;
          
          // 处理资料封面路径，添加后端基础地址
          materials = materials.map(item => {
            if (item.cover && !item.cover.startsWith('http')) {
              item.cover = app.globalData.baseUrl + item.cover;
            }
            return item;
          });
          
          // 更新搜索结果
          self.setData({
            searchResult: refresh ? materials : [...self.data.searchResult, ...materials],
            hasMore: materials.length >= self.data.pageSize,
            page: self.data.page + 1,
            isLoading: false
          });
        } else {
          console.error('搜索资料失败：', data);
          self.setData({
            isLoading: false,
            hasMore: false
          });
        }
      })
      .catch(err => {
        console.error('搜索资料异常：', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
        self.setData({
          isLoading: false
        });
      });
  },

  /**
   * 点击资料卡片事件
   */
  onMaterialClick(e) {
    const material = e.currentTarget.dataset.material;
    if (material && material.id) {
      // 跳转到资料详情页
      wx.navigateTo({
        url: `/pages/detail/detail?id=${material.id}`
      });
      // 增加浏览量
      api.incrementViewCount(material.id);
    }
  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {
    // 如果还有更多数据，加载下一页
    if (this.data.hasMore && !this.data.isLoading) {
      this.searchMaterials(this.data.keyword, false);
    }
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    // 下拉刷新时，重置页码并重新搜索
    this.searchMaterials(this.data.keyword, true);
    // 停止下拉刷新动画
    wx.stopPullDownRefresh();
  }
})