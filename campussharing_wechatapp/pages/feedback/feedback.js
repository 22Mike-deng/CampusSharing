// pages/feedback/feedback.js
const app = getApp()

Page({

  /**
   * 页面的初始数据
   */
  data: {
    feedbackContent: '', // 反馈内容
    contactInfo: '', // 联系方式
    submitting: false, // 提交状态
    feedbackList: [], // 反馈记录列表
    showDetailModal: false, // 是否显示详情弹窗
    currentFeedback: null, // 当前查看的反馈详情
    userId: null // 用户ID
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    // 检查登录状态
    this.checkLoginStatus()
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    // 检查登录状态
    this.checkLoginStatus()
    // 加载反馈记录
    if (this.data.userId) {
      this.loadFeedbackList()
    }
  },

  /**
   * 检查登录状态
   */
  checkLoginStatus() {
    const userInfo = wx.getStorageSync('userInfo')
    const token = wx.getStorageSync('token')
    
    if (userInfo && token) {
      // 获取用户ID
      const userId = userInfo.id || userInfo.userId
      this.setData({
        userId: userId
      })
    } else {
      // 未登录，跳转到登录页
      wx.reLaunch({
        url: '/pages/login/login'
      })
    }
  },

  /**
   * 反馈内容输入事件
   */
  onContentInput(e) {
    this.setData({
      feedbackContent: e.detail.value
    })
  },

  /**
   * 联系方式输入事件
   */
  onContactInput(e) {
    this.setData({
      contactInfo: e.detail.value
    })
  },

  /**
   * 提交反馈
   */
  submitFeedback() {
    // 验证表单
    if (!this.data.feedbackContent.trim()) {
      wx.showToast({
        title: '请输入反馈内容',
        icon: 'none'
      })
      return
    }

    // 设置提交状态
    this.setData({
      submitting: true
    })

    // 构建请求数据
    const feedbackData = {
      reporterId: this.data.userId,
      content: this.data.feedbackContent.trim(),
      contactInfo: this.data.contactInfo.trim()
    }

    // 调用后端接口提交反馈
    app.request({
      url: '/api/feedback/add',
      method: 'POST',
      data: feedbackData,
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          wx.showToast({
            title: '反馈成功',
            icon: 'success'
          })
          // 清空表单
          this.setData({
            feedbackContent: '',
            contactInfo: ''
          })
          // 重新加载反馈记录
          this.loadFeedbackList()
        } else {
          wx.showToast({
            title: res.data.msg || '反馈失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '反馈失败，请稍后重试',
          icon: 'none'
        })
      },
      complete: () => {
        // 恢复提交状态
        this.setData({
          submitting: false
        })
      }
    })
  },

  /**
   * 加载反馈记录列表
   */
  loadFeedbackList() {
    app.request({
      url: '/api/feedback/list',
      method: 'GET',
      data: {
        reporterId: this.data.userId
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          const feedbackList = res.data.data || []
          // 格式化时间
          const formattedList = feedbackList.map(item => {
            return {
              ...item,
              createTime: this.formatTime(item.createTime),
              handleTime: item.handleTime ? this.formatTime(item.handleTime) : ''
            }
          })
          this.setData({
            feedbackList: formattedList
          })
        }
      },
      fail: (err) => {
        console.error('加载反馈记录失败:', err)
      }
    })
  },

  /**
   * 显示反馈详情
   */
  showFeedbackDetail(e) {
    const index = e.currentTarget.dataset.index
    const feedback = this.data.feedbackList[index]
    this.setData({
      currentFeedback: feedback,
      showDetailModal: true
    })
  },

  /**
   * 隐藏反馈详情
   */
  hideFeedbackDetail() {
    this.setData({
      showDetailModal: false,
      currentFeedback: null
    })
  },

  /**
   * 格式化时间
   */
  formatTime(timeStr) {
    if (!timeStr) return ''
    
    // 尝试转换时间格式
    const date = new Date(timeStr)
    if (isNaN(date.getTime())) {
      // 如果转换失败，直接返回原字符串
      return timeStr
    }
    
    // 格式化时间为YYYY-MM-DD HH:mm:ss
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    // 加载反馈记录
    this.loadFeedbackList()
    wx.stopPullDownRefresh()
  }
})
