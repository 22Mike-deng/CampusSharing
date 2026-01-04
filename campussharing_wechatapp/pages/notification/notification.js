// pages/notification/notification.js
// 获取应用实例
const app = getApp();

Page({

  /**
   * 页面的初始数据
   */
  data: {
    notificationList: [], // 通知列表
    page: 1, // 当前页码
    pageSize: 10, // 每页条数
    hasMore: true, // 是否有更多数据
    loading: false, // 是否正在加载
    isEmpty: false, // 是否为空
    showDetailModal: false, // 是否显示通知详情弹窗
    currentNotification: null // 当前显示的通知详情
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    // 检查登录状态
    if (!app.checkLoginStatus()) {
      return;
    }
    // 加载通知列表
    this.loadNotificationList();
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    // 页面显示时重新加载数据，确保数据最新
    this.refreshNotificationList();
  },

  /**
   * 加载通知列表
   */
  loadNotificationList() {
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
      console.error('获取通知列表失败：userId不存在');
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      
      // 跳转到登录页
      wx.reLaunch({
        url: '/pages/login/login'
      });
      
      this.setData({
        loading: false
      });
      return;
    }
    
    // 调用后端接口获取通知列表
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
          let notificationList = res.data.data;
          
          // 对通知列表进行处理，格式化时间字段
          notificationList = notificationList.map(item => {
            // 格式化创建时间
            const createTime = item.createTime || item.create_time || '';
            return {
              ...item,
              create_time: this.formatTime(createTime)
            };
          });
          
          // 对通知进行排序：未读优先，然后按类型排序（0-系统通知，1-审核通知，2-评论通知，3-回复评论通知）
          notificationList.sort((a, b) => {
            // 未读优先
            if (a.is_read !== b.is_read) {
              return a.is_read - b.is_read;
            }
            // 类型排序
            if (a.type !== b.type) {
              return a.type - b.type;
            }
            // 最后按创建时间倒序
            return new Date(b.create_time) - new Date(a.create_time);
          });
          
          // 如果是第一页，直接赋值，否则追加并去重
          if (this.data.page === 1) {
            this.setData({
              notificationList: notificationList,
              isEmpty: notificationList.length === 0
            });
          } else {
            // 过滤掉已存在的通知项，避免重复
            const newNotifications = notificationList.filter(newItem => 
              !this.data.notificationList.some(existingItem => existingItem.id === newItem.id)
            );
            this.setData({
              notificationList: [...this.data.notificationList, ...newNotifications]
            });
          }
          
          // 判断是否有更多数据：只有当返回的数据量等于pageSize时，才可能有更多数据
          this.setData({
            hasMore: notificationList.length === this.data.pageSize
          });
        } else {
          wx.showToast({
            title: res.data.msg || '获取通知列表失败',
            icon: 'none'
          });
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络错误，获取通知列表失败',
          icon: 'none'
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
   * 刷新通知列表
   */
  refreshNotificationList() {
    // 重置分页参数
    this.setData({
      page: 1,
      hasMore: true
    });
    // 重新加载数据
    this.loadNotificationList();
  },

  /**
   * 跳转到我的互动页
   */
  goToInteraction() {
    wx.navigateTo({
      url: '/pages/interaction/interaction'
    });
  },

  /**
   * 处理通知点击事件
   */
  handleNotificationTap(e) {
    const notification = e.currentTarget.dataset.item;
    
    // 标记通知为已读
    this.markNotificationAsRead(notification.id);
    
    // 根据通知类型跳转到对应页面
    if (notification.type === 2 || notification.type === 3) {
      // 评论通知或回复评论通知，跳转到资料详情页
      if (notification.material_id) {
        wx.navigateTo({
          url: `/pages/detail/detail?id=${notification.material_id}&scrollToComment=true`
        });
      }
    } else if (notification.type === 1) {
      // 审核通知，跳转到我的上传页
      wx.navigateTo({
        url: '/pages/myupload/myupload'
      });
    } else {
      // 系统通知，显示详情弹窗
      this.setData({
        currentNotification: notification,
        showDetailModal: true
      });
    }
  },

  /**
   * 标记通知为已读
   */
  markNotificationAsRead(notificationId) {
    // 调用后端接口标记为已读
    app.request({
      url: '/api/notice/markRead',
      method: 'POST',
      data: {
        id: notificationId
      },
      success: (res) => {
        if (res.data.code === 200) {
          // 更新本地数据
          const notificationList = this.data.notificationList.map(item => {
            if (item.id === notificationId) {
              return {
                ...item,
                is_read: 1
              };
            }
            return item;
          });
          
          this.setData({
            notificationList: notificationList
          });
        }
      }
    });
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    // 刷新通知列表
    this.refreshNotificationList();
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
      this.loadNotificationList();
    }
  },

  /**
   * 格式化时间
   * @param {string} timeStr 时间字符串，支持ISO格式和其他常见格式
   * @returns {string} 格式化后的时间字符串，格式为YYYY-MM-DD HH:mm:ss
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
   * 关闭通知详情弹窗
   */
  closeDetailModal() {
    this.setData({
      showDetailModal: false,
      currentNotification: null
    });
  },

  /**
   * 全部已读
   */
  markAllAsRead() {
    // 调用后端接口将所有未读通知标记为已读
    app.request({
      url: '/api/notice/markAllRead',
      method: 'POST',
      data: {
        receiverId: app.globalData.userId || app.globalData.userInfo?.id
      },
      success: (res) => {
        if (res.data.code === 200) {
          // 提示操作成功
          wx.showToast({
            title: '全部已读成功',
            icon: 'success'
          });
          // 刷新通知列表
          this.refreshNotificationList();
        } else {
          wx.showToast({
            title: res.data.msg || '全部已读失败',
            icon: 'none'
          });
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络错误，全部已读失败',
          icon: 'none'
        });
      }
    });
  },

  /**
   * 清除已读
   */
  clearAllRead() {
    // 调用后端接口清除所有已读通知
    app.request({
      url: '/api/notice/clearRead',
      method: 'POST',
      data: {
        receiverId: app.globalData.userId || app.globalData.userInfo?.id
      },
      success: (res) => {
        if (res.data.code === 200) {
          // 提示操作成功
          wx.showToast({
            title: '清除已读成功',
            icon: 'success'
          });
          // 刷新通知列表
          this.refreshNotificationList();
        } else {
          wx.showToast({
            title: res.data.msg || '清除已读失败',
            icon: 'none'
          });
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络错误，清除已读失败',
          icon: 'none'
        });
      }
    });
  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage() {
    return {
      title: '通知消息',
      path: '/pages/notification/notification'
    };
  }
})