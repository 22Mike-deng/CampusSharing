// app.js
App({
  onLaunch() {
    // 展示本地存储能力
    const logs = wx.getStorageSync('logs') || []
    logs.unshift(Date.now())
    wx.setStorageSync('logs', logs)

    // 初始化时检查登录状态，但不强制跳转
    this.initLoginStatus()
  },
  
  onShow() {
    // 小程序显示时不再强制检查登录状态
    // 只在特定页面需要时检查
    // this.checkLoginStatus()
  },

  // 全局数据
  globalData: {
    userInfo: null,
    token: null,
    userId: null, // 添加userId属性
    baseUrl: 'http://localhost:8080', // 后端接口基础地址
    editMaterialId: null // 用于编辑模式的资料ID
  },
  
  // 初始化登录状态（不强制跳转）
  initLoginStatus() {
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    
    // 更新全局数据
    this.globalData.token = token
    this.globalData.userInfo = userInfo
    // 从userInfo中提取userId，兼容id和userId两种字段名
    this.globalData.userId = userInfo?.id || userInfo?.userId || null
    
    console.log('初始化登录状态，token存在：', !!token)
    console.log('初始化登录状态，userId：', this.globalData.userId)
    
    // 如果有token，说明用户已登录，不需要跳转到登录页
    if (token) {
      console.log('用户已登录，保持在当前页面')
    } else {
      console.log('用户未登录，但不在应用启动时强制跳转')
    }
  },
  
  // 检查登录状态（强制跳转）
  checkLoginStatus() {
    const token = wx.getStorageSync('token')
    if (!token) {
      // 未登录，跳转到登录页
      wx.reLaunch({
        url: '/pages/login/login'
      })
      return false
    }
    return true
  },
  
  // 封装请求方法
  request(options) {
    const token = wx.getStorageSync('token')
    
    // 设置请求头
    const header = options.header || {}
    if (token) {
      header['Authorization'] = 'Bearer ' + token
    }
    
    // 合并请求参数
    const params = {
      url: this.globalData.baseUrl + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: header,
      success: (res) => {
        console.log('=== 请求响应 ===')
        console.log('请求URL：', this.globalData.baseUrl + options.url)
        console.log('请求方法：', options.method || 'GET')
        console.log('请求数据：', options.data || {})
        console.log('响应状态码：', res.statusCode)
        console.log('响应数据：', res.data)
        
        // 处理响应
        if (res.statusCode === 200) {
          if (options.success) {
            options.success(res)
          }
        } else if (res.statusCode === 401) {
          console.log('响应状态码401：未授权')
          
          // 如果是微信登录接口，直接传递给success回调处理
          if (options.url && options.url.includes('/api/wechat/login')) {
            console.log('微信登录接口返回401，传递给success回调处理')
            if (options.success) {
              options.success(res)
            }
          } else {
            // 其他接口的401错误，清除token并跳转到登录页
            wx.removeStorageSync('token')
            wx.removeStorageSync('userInfo')
            this.globalData.token = null
            this.globalData.userInfo = null
            
            wx.reLaunch({
              url: '/pages/login/login'
            })
            
            if (options.fail) {
              options.fail(res)
            }
          }
        } else {
          console.log('响应状态码非200：', res.statusCode)
          // 其他错误
          if (options.fail) {
            options.fail(res)
          }
        }
      },
      fail: (err) => {
        console.log('=== 请求失败 ===')
        console.log('请求URL：', this.globalData.baseUrl + options.url)
        console.log('请求方法：', options.method || 'GET')
        console.log('请求数据：', options.data || {})
        console.log('错误信息：', err)
        
        // 网络错误
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
        
        if (options.fail) {
          options.fail(err)
        }
      },
      complete: options.complete || null
    }
    
    console.log('=== 发起请求 ===')
    console.log('请求URL：', params.url)
    console.log('请求方法：', params.method)
    console.log('请求数据：', options.data || {})
    console.log('请求头：', params.header)
    
    // 发起请求
    wx.request(params)
  }
})