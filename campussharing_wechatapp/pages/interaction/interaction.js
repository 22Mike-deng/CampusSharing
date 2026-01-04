// pages/interaction/interaction.js
// 获取应用实例
const app = getApp();

Page({

  /**
   * 页面的初始数据
   */
  data: {
    interactionList: [], // 互动列表
    page: 1, // 当前页码
    pageSize: 10, // 每页条数
    hasMore: true, // 是否有更多数据
    loading: false, // 是否正在加载
    isEmpty: false // 是否为空
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    // 检查登录状态
    if (!app.checkLoginStatus()) {
      return;
    }
    // 加载互动列表
    this.loadInteractionList();
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    // 页面显示时重新加载数据，确保数据最新
    this.refreshInteractionList();
  },

  /**
   * 加载互动列表
   */
  loadInteractionList() {
    // 如果正在加载或没有更多数据，直接返回
    if (this.data.loading || !this.data.hasMore) {
      return;
    }

    this.setData({
      loading: true
    });

    // 获取用户ID
    let userId = app.globalData.userId || app.globalData.userInfo?.id;
    
    // 双重检查：从本地存储再次获取userInfo，确保userId存在
    const localUserInfo = wx.getStorageSync('userInfo');
    if (!userId && localUserInfo) {
      userId = localUserInfo.id;
      // 更新全局userId
      app.globalData.userId = userId;
      app.globalData.userInfo = localUserInfo;
    }
    
    // 检查userId是否存在
    if (!userId) {
      console.error('获取互动列表失败：userId不存在');
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      
      // 跳转到登录页
      wx.reLaunch({
        url: '/pages/login/login'
      });
      
      this.setData({
        isLoading: false
      });
      return;
    }
    
    // 调用后端接口获取互动列表
    app.request({
      url: '/api/notice/unread',
      method: 'GET',
      data: {
        receiver_id: userId,
        page: this.data.page,
        pageSize: this.data.pageSize
      },
      success: (res) => {
        if (res.data.code === 200) {
          let newData = res.data.data;
          
          // 过滤出评论和回复类型的通知（type为2或3）
          newData = newData.filter(item => item.type === 2 || item.type === 3);
          
          // 数据去重：根据id去重，避免重复数据
          const existingIds = new Set(this.data.interactionList.map(item => item.id));
          const uniqueNewData = newData.filter(item => !existingIds.has(item.id));
          
          let updatedList = [];
          // 如果是第一页，直接赋值，否则追加
          if (this.data.page === 1) {
            updatedList = uniqueNewData;
            this.setData({
              interactionList: updatedList,
              isEmpty: updatedList.length === 0
            });
          } else {
            updatedList = [...this.data.interactionList, ...uniqueNewData];
            this.setData({
              interactionList: updatedList
            });
          }
          
          // 判断是否有更多数据：如果返回的数据少于pageSize，说明没有更多数据了
          this.setData({
            hasMore: uniqueNewData.length === this.data.pageSize
          });
        } else {
          wx.showToast({
            title: res.data.msg || '获取互动列表失败',
            icon: 'none'
          });
          // 如果请求失败，确保hasMore设置为false，避免无限重试
          this.setData({
            hasMore: false
          });
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络错误，获取互动列表失败',
          icon: 'none'
        });
        // 如果请求失败，确保hasMore设置为false，避免无限重试
        this.setData({
          hasMore: false
        });
      },
      complete: () => {
        this.setData({
          loading: false
        });
        // 停止下拉刷新
        wx.stopPullDownRefresh();
      }
    });
  },

  /**
   * 刷新互动列表
   */
  refreshInteractionList() {
    // 重置分页参数
    this.setData({
      page: 1,
      hasMore: true
    });
    // 重新加载数据
    this.loadInteractionList();
  },

  /**
   * 跳转到资料详情页
   */
  goToDetail(e) {
    const { materialId } = e.currentTarget.dataset;
    if (materialId) {
      // 跳转到资料详情页
      wx.navigateTo({
        url: `/pages/detail/detail?id=${materialId}&scrollToComment=true`
      });
    }
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    this.refreshInteractionList();
  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {
    // 如果有更多数据，加载下一页
    if (this.data.hasMore && !this.data.loading) {
      this.setData({
        page: this.data.page + 1
      });
      this.loadInteractionList();
    }
  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage() {
    return {
      title: '我的互动',
      path: '/pages/interaction/interaction'
    };
  }
});
