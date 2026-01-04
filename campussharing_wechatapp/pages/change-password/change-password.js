// pages/change-password/change-password.js
const app = getApp()

Page({

  /**
   * 页面的初始数据
   */
  data: {
    // 密码修改方式：'oldPassword'（原密码验证）或'verifyCode'（邮箱验证码）
    changePasswordType: 'oldPassword',
    oldPassword: '',
    newPassword: '',
    confirmPassword: '',
    isLoading: false,
    canSave: false,
    showOldPassword: false,
    showNewPassword: false,
    showConfirmPassword: false,
    passwordMismatch: false,
    // 邮箱验证码相关
    userEmail: '',
    verificationCode: '',
    countdown: 0,
    timer: null
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.checkLoginStatus()
    this.getUserInfo()
  },

  /**
   * 检查登录状态
   */
  checkLoginStatus() {
    const userInfo = wx.getStorageSync('userInfo')
    const token = wx.getStorageSync('token')
    
    if (!userInfo || !token) {
      wx.showToast({
        title: '请先登录',
        icon: 'none',
        duration: 1500,
        complete: () => {
          setTimeout(() => {
            wx.navigateBack()
          }, 1500)
        }
      })
    }
  },

  /**
   * 获取用户信息
   */
  getUserInfo() {
    const userInfo = wx.getStorageSync('userInfo')
    const token = wx.getStorageSync('token')
    
    if (!userInfo || !token || !userInfo.id) {
      return
    }
    
    this.setData({
      userEmail: userInfo.email || ''
    })
  },

  /**
   * 旧密码输入事件
   */
  onOldPasswordInput(e) {
    this.setData({
      oldPassword: e.detail.value
    })
    this.checkFormValidity()
  },

  /**
   * 新密码输入事件
   */
  onNewPasswordInput(e) {
    this.setData({
      newPassword: e.detail.value
    })
    this.checkFormValidity()
  },

  /**
   * 确认新密码输入事件
   */
  onConfirmPasswordInput(e) {
    this.setData({
      confirmPassword: e.detail.value
    })
    this.checkFormValidity()
  },

  /**
   * 切换旧密码可见性
   */
  toggleOldPasswordVisibility() {
    this.setData({
      showOldPassword: !this.data.showOldPassword
    })
  },

  /**
   * 切换新密码可见性
   */
  toggleNewPasswordVisibility() {
    this.setData({
      showNewPassword: !this.data.showNewPassword
    })
  },

  /**
   * 切换确认新密码可见性
   */
  toggleConfirmPasswordVisibility() {
    this.setData({
      showConfirmPassword: !this.data.showConfirmPassword
    })
  },

  /**
   * 切换密码修改方式
   */
  switchChangePasswordType(e) {
    const type = e.currentTarget.dataset.type
    this.setData({
      changePasswordType: type,
      verificationCode: '',
      countdown: 0
    })
    this.checkFormValidity()
  },

  /**
   * 验证码输入事件
   */
  onVerificationCodeInput(e) {
    this.setData({
      verificationCode: e.detail.value
    })
    this.checkFormValidity()
  },

  /**
   * 发送验证码
   */
  sendVerificationCode() {
    const userInfo = wx.getStorageSync('userInfo')
    const token = wx.getStorageSync('token')
    
    if (!userInfo || !token || !userInfo.id) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      return
    }
    
    if (!this.data.userEmail) {
      wx.showToast({
        title: '用户未绑定邮箱',
        icon: 'none'
      })
      return
    }
    
    // 调用后端接口发送验证码
    app.request({
      url: `/api/user/send-verify-code/${userInfo.id}`,
      method: 'GET',
      success: (res) => {
        if (res.data && res.data.code === 200) {
          wx.showToast({
            title: res.data.message || '验证码发送成功',
            icon: 'success'
          })
          // 开始倒计时
          this.startCountdown()
        } else {
          wx.showToast({
            title: res.data.message || '发送验证码失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        console.error('发送验证码失败：', err)
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
      }
    })
  },

  /**
   * 开始倒计时
   */
  startCountdown() {
    let countdown = 60
    this.setData({
      countdown: countdown
    })
    
    const timer = setInterval(() => {
      countdown--
      this.setData({
        countdown: countdown
      })
      
      if (countdown <= 0) {
        clearInterval(timer)
        this.setData({
          timer: null
        })
      }
    }, 1000)
    
    this.setData({
      timer: timer
    })
  },

  /**
   * 检查表单有效性
   */
  checkFormValidity() {
    const { changePasswordType, oldPassword, newPassword, confirmPassword, verificationCode } = this.data
    
    // 检查密码是否匹配
    const passwordMismatch = newPassword !== confirmPassword && confirmPassword.length > 0
    
    let canSave = false
    
    // 根据不同的密码修改方式检查表单有效性
    if (changePasswordType === 'oldPassword') {
      // 原密码验证方式
      canSave = oldPassword.length > 0 && 
                newPassword.length >= 6 && 
                newPassword === confirmPassword && 
                confirmPassword.length >= 6
    } else if (changePasswordType === 'verifyCode') {
      // 邮箱验证码方式
      canSave = verificationCode.length === 6 && 
                newPassword.length >= 6 && 
                newPassword === confirmPassword && 
                confirmPassword.length >= 6
    }
    
    this.setData({
      passwordMismatch: passwordMismatch,
      canSave: canSave
    })
  },

  /**
   * 保存新密码
   */
  saveNewPassword() {
    if (!this.data.canSave) {
      return
    }
    
    this.setData({
      isLoading: true
    })
    
    const userInfo = wx.getStorageSync('userInfo')
    const token = wx.getStorageSync('token')
    const { changePasswordType, oldPassword, newPassword, verificationCode } = this.data
    
    if (!token || !userInfo || !userInfo.id) {
      this.setData({
        isLoading: false
      })
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      return
    }
    
    let url, data
    
    // 根据不同的密码修改方式设置请求参数
    if (changePasswordType === 'oldPassword') {
      // 原密码验证方式
      url = `/api/user/password/${userInfo.id}`
      data = {
        oldPassword: oldPassword,
        newPassword: newPassword
      }
    } else if (changePasswordType === 'verifyCode') {
      // 邮箱验证码方式
      url = `/api/user/password/verify-code/${userInfo.id}`
      data = {
        newPassword: newPassword,
        verificationCode: verificationCode
      }
    }
    
    // 调用后端接口修改密码
    app.request({
      url: url,
      method: 'PUT',
      data: data,
      success: (res) => {
        // 检查响应数据格式是否正确
        if (res.data && res.data.code === 200) {
          // 使用后端返回的消息或默认消息
          const successMessage = res.data.message || '密码修改成功'
          wx.showToast({
            title: successMessage,
            icon: 'success',
            duration: 1500,
            complete: () => {
              setTimeout(() => {
                wx.navigateBack()
              }, 1500)
            }
          })
        } else {
          // 显示更明确的错误信息
          const errorMessage = res.data && res.data.message ? res.data.message : '密码修改失败'
          wx.showToast({
            title: errorMessage,
            icon: 'none'
          })
          this.setData({
            isLoading: false
          })
        }
      },
      fail: (err) => {
        console.error('修改密码失败：', err)
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
        this.setData({
          isLoading: false
        })
      }
    })
  }

})