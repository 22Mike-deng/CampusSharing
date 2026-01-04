// pages/profile/profile.js
const app = getApp()

Page({

  /**
   * 页面的初始数据
   */
  data: {
    userInfo: null,
    isLoggedIn: false,
    userStats: {
      uploadCount: 0,
      downloadCount: 0,
      favoriteCount: 0
    },
    unreadCount: 3
 },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    // 直接检查登录状态，不使用app.checkLoginStatus()避免强制跳转
    this.checkLoginStatus();
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    // 直接检查登录状态，不使用app.checkLoginStatus()避免强制跳转
    this.checkLoginStatus();
  },

  /**
   * 检查登录状态
   */
  checkLoginStatus() {
    const userInfo = wx.getStorageSync('userInfo');
    const token = wx.getStorageSync('token');
    
    // 打印调试信息，检查用户信息是否正确获取
    console.log('检查登录状态 - 用户信息:', userInfo);
    console.log('检查登录状态 - Token:', token ? '已获取' : '未获取');
    
    if (userInfo && token) {
      // 处理头像URL，如果是相对路径则添加服务器地址
      if (userInfo.avatar && !userInfo.avatar.startsWith('http')) {
        // 获取app.js中的baseUrl
        const app = getApp();
        const baseUrl = app.globalData.baseUrl || 'http://localhost:8080';
        userInfo.avatar = baseUrl + userInfo.avatar;
        console.log('处理后的头像URL:', userInfo.avatar);
      }
      
      this.setData({
        userInfo: userInfo,
        isLoggedIn: true
      });
      
      // 如果用户信息中没有id字段，尝试从其他字段获取
      if (!userInfo.id && userInfo.userId) {
        this.setData({
          'userInfo.id': userInfo.userId
        });
      }
      
      // 加载用户信息
      this.loadUserInfo();
      
      // 加载用户统计数据
      this.loadUserStats();
    } else {
      this.setData({
        userInfo: null,
        isLoggedIn: false
      });
    }
  },

  /**
   * 加载用户详细信息
   */
  loadUserInfo() {
    const token = wx.getStorageSync('token');
    const userInfo = wx.getStorageSync('userInfo');
    
    console.log('加载用户信息，token:', token);
    console.log('加载用户信息，userInfo:', userInfo);
    
    if (!token || !userInfo || !userInfo.id) {
      console.log('Token或用户ID不存在，无法加载用户信息');
      return;
    }
    
    // 调用后端接口获取用户详细信息
    app.request({
      url: '/api/wechat/info',
      method: 'GET',
      data: {
        userId: userInfo.id
      },
      success: (res) => {
        console.log('获取用户信息响应:', res);
        if (res.data.code === 200 && res.data.data) {
          const userData = res.data.data;
          // 处理头像URL，如果是相对路径则添加服务器地址
          if (userData.avatar && !userData.avatar.startsWith('http')) {
            // 获取app.js中的baseUrl
            const app = getApp();
            const baseUrl = app.globalData.baseUrl || 'http://localhost:8080';
            userData.avatar = baseUrl + userData.avatar;
            console.log('处理后的头像URL:', userData.avatar);
          }
          // 更新本地存储的用户信息
          wx.setStorageSync('userInfo', userData);
          // 更新页面数据
          this.setData({
            userInfo: userData
          });
          console.log('用户信息更新成功:', userData);
        } else {
          console.error('获取用户信息失败:', res.data.message || '未知错误');
        }
      },
      fail: (err) => {
        console.error('获取用户信息请求失败:', err);
      }
    });
  },

  /**
   * 加载用户统计数据
   */
  loadUserStats() {
    console.log('开始加载用户统计数据...');
    
    // 获取当前用户ID
    const userInfo = this.data.userInfo;
    const userId = userInfo.id || userInfo.userId;
    
    if (!userId) {
      console.error('无法获取用户ID，无法加载统计数据');
      return;
    }
    
    // 初始化统计数据
    const userStats = {
      uploadCount: 0,
      downloadCount: 0,
      favoriteCount: 0
    };
    
    // 并行调用三个统计接口
    Promise.all([
      // 获取上传资料数量
      this.getUserStat('/api/count/material', userId),
      // 获取收藏数量
      this.getUserStat('/api/count/favorite', userId),
      // 获取下载数量
      this.getUserStat('/api/count/download', userId)
    ]).then(results => {
      // 更新统计数据
      userStats.uploadCount = results[0] || 0;
      userStats.favoriteCount = results[1] || 0;
      userStats.downloadCount = results[2] || 0;
      
      // 更新页面数据
      this.setData({
        userStats: userStats
      });
      console.log('用户统计数据已更新：', userStats);
    }).catch(err => {
      console.error('加载统计数据失败：', err);
      // 即使有接口失败，也更新已获取到的数据
      this.setData({
        userStats: userStats
      });
    });
  },
  
  /**
   * 封装获取用户统计数据的方法
   * @param {string} url 接口地址
   * @param {number} userId 用户ID
   * @returns {Promise<number>} 统计数量
   */
  getUserStat(url, userId) {
    return new Promise((resolve, reject) => {
      app.request({
        url: url,
        method: 'GET',
        data: {
          userId: userId
        },
        success: (res) => {
          console.log(`获取${url}统计数据响应：`, res);
          if (res.statusCode === 200 && res.data.code === 200) {
            // 返回统计数量
            resolve(res.data.data || 0);
          } else {
            // 接口返回错误，返回默认值0
            resolve(0);
          }
        },
        fail: (err) => {
          console.error(`获取${url}统计数据失败：`, err);
          // 请求失败，返回默认值0
          resolve(0);
        }
      });
    });
  },

  /**
   * 用户登出
   */
  logout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          // 调用后端登出接口
          app.request({
            url: '/api/user/logout',
            method: 'POST',
            success: (res) => {
              // 无论后端返回如何，都清除本地存储
              wx.removeStorageSync('token');
              wx.removeStorageSync('userInfo');
              
              // 更新页面状态
              this.setData({
                userInfo: null,
                isLoggedIn: false
              });
              
              wx.showToast({
                title: '已退出登录',
                icon: 'success',
                duration: 1500,
                complete: () => {
                  // 跳转到登录页面
                  setTimeout(() => {
                    wx.reLaunch({
                      url: '/pages/login/login'
                    });
                  }, 1500);
                }
              });
            },
            fail: (err) => {
              // 即使接口调用失败，也清除本地存储
              wx.removeStorageSync('token');
              wx.removeStorageSync('userInfo');
              
              // 更新页面状态
              this.setData({
                userInfo: null,
                isLoggedIn: false
              });
              
              wx.showToast({
                title: '已退出登录',
                icon: 'success',
                duration: 1500,
                complete: () => {
                  // 跳转到登录页面
                  setTimeout(() => {
                    wx.reLaunch({
                      url: '/pages/login/login'
                    });
                  }, 1500);
                }
              });
            }
          });
        }
      }
    });
  },

  /**
   * 跳转到登录页面
   */
  goToLogin() {
    wx.navigateTo({
      url: '/pages/login/login'
    });
  },

  /**
   * 跳转到我的资料页面
   */
  navigateToMyMaterials() {
    wx.navigateTo({
      url: '/pages/myupload/myupload'
    });
  },

  /**
   * 跳转到我的收藏页面
   */
  navigateToMyFavorites() {
    wx.navigateTo({
      url: '/pages/favorite/favorite'
    });
  },

  /**
   * 跳转到我的下载页面
   */
  navigateToMyDownloads() {
    wx.navigateTo({
      url: '/pages/download/download'
    });
  },

  /**
   * 跳转到个人设置页面
   */
  navigateToPersonalSettings() {
    wx.navigateTo({
      url: '/pages/personal-settings/personal-settings'
    });
  },

  /**
   * 跳转到隐私设置页面
   */
  navigateToPrivacySettings() {
    wx.navigateTo({
      url: '/pages/privacy-settings/privacy-settings'
    });
  },

  /**
   * 跳转到关于我们页面
   */
  navigateToAbout() {
    wx.navigateTo({
      url: '/pages/about/about'
    });
  },

  /**
   * 跳转到反馈中心页面
   */
  navigateToFeedback() {
    wx.navigateTo({
      url: '/pages/feedback/feedback'
    });
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    console.log('下拉刷新，重新检查登录状态');
    this.checkLoginStatus();
    wx.stopPullDownRefresh();
  }
})