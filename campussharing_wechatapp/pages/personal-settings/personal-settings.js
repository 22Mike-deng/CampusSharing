// pages/personal-settings/personal-settings.js
const app = getApp()

Page({

  /**
   * 页面的初始数据
   */
  data: {
    userInfo: null,
    isLoading: true,
    canSave: false,
    genderRange: ['男', '女', '未知'],
    birthDateValue: '',
    birthDateDisplay: '请选择生日',
    originalUserInfo: null,
    avatarUrl: '', // 用于存储完整的头像URL
    // 邮箱绑定相关
    showBindEmailModal: false, // 是否显示邮箱绑定/换绑弹窗
    bindEmailForm: {
      email: '',
      verificationCode: ''
    },
    isCountingDown: false, // 是否正在倒计时
    countdown: 60, // 倒计时时间（秒）
    timer: null // 倒计时定时器
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.checkLoginStatus()
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    this.checkLoginStatus()
  },

  /**
   * 检查登录状态
   */
  checkLoginStatus() {
    let userInfo = wx.getStorageSync('userInfo')
    const token = wx.getStorageSync('token')
    
    if (userInfo && token) {
      // 确保userInfo.id存在，如果不存在，尝试从userInfo.userId获取
      if (!userInfo.id && userInfo.userId) {
        userInfo = {
          ...userInfo,
          id: userInfo.userId
        }
        // 更新本地存储，确保后续操作能获取到有效的用户ID
        wx.setStorageSync('userInfo', userInfo)
      }
      
      this.setData({
        userInfo: userInfo
      })
      this.loadUserInfo()
    } else {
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
   * 加载用户详细信息
   */
  loadUserInfo() {
    this.setData({
      isLoading: true
    })
    
    let userInfo = this.data.userInfo
    const token = wx.getStorageSync('token')
    
    // 确保userInfo.id存在，如果不存在，尝试从userInfo.userId获取
    if (!userInfo.id && userInfo.userId) {
      userInfo = {
        ...userInfo,
        id: userInfo.userId
      }
      // 更新页面数据，确保后续操作能获取到有效的用户ID
      this.setData({
        userInfo: userInfo
      })
    }
    
    if (!token || !userInfo || !userInfo.id) {
      this.setData({
        isLoading: false
      })
      return
    }
    
    // 调用后端接口获取用户详细信息
    app.request({
      url: `/api/user/info/${userInfo.id}`,
      method: 'GET',
      success: (res) => {
        // 检查响应数据格式是否正确
        if (res.data && res.data.code === 200) {
          // 处理头像URL，如果是相对路径则添加服务器地址
          let avatar = res.data.data.avatar || ''
          let avatarUrl = avatar
          if (avatar && !avatar.startsWith('http')) {
            // 如果是相对路径，添加服务器基础地址
            const baseUrl = app.globalData.baseUrl || 'http://localhost:8080'
            avatarUrl = baseUrl + avatar
          } else if (!avatar) {
            // 如果没有头像，使用默认头像
            avatarUrl = '/images/default-avatar.svg'
          }
          
          // 处理生日日期
          let birthDateValue = ''
          let birthDateDisplay = '请选择生日'
          if (res.data.data.birthDate) {
            // 后端返回的是日期字符串，直接使用
            birthDateValue = res.data.data.birthDate
            birthDateDisplay = birthDateValue
          }
          
          // 更新页面数据
          this.setData({
            userInfo: res.data.data,
            originalUserInfo: JSON.parse(JSON.stringify(res.data.data)),
            birthDateValue: birthDateValue,
            birthDateDisplay: birthDateDisplay,
            avatarUrl: avatarUrl,
            isLoading: false
          })
          // 更新本地存储的用户信息，确保后续操作能获取到有效的用户ID
          wx.setStorageSync('userInfo', res.data.data)
        } else {
          // 显示更明确的错误信息
          const errorMessage = res.data && res.data.message ? res.data.message : '获取用户信息失败'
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
        console.error('获取用户信息失败：', err)
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
        this.setData({
          isLoading: false
        })
      }
    })
  },

  /**
   * 预览头像
   */
  previewAvatar() {
    const avatarUrl = this.data.userInfo.avatar || '/images/default-avatar.svg'
    // 确保头像URL是完整的URL
    let fullAvatarUrl = avatarUrl
    if (avatarUrl && !avatarUrl.startsWith('http')) {
      // 如果是相对路径，添加服务器基础地址
      const baseUrl = app.globalData.baseUrl || 'http://localhost:8080'
      fullAvatarUrl = baseUrl + avatarUrl
    }
    wx.previewImage({
      urls: [fullAvatarUrl],
      current: fullAvatarUrl
    })
  },

  /**
   * 选择头像
   */
  chooseAvatar() {
    const that = this
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePath = res.tempFilePaths[0]
        // 上传头像到服务器
        that.uploadAvatar(tempFilePath)
      },
      fail: (err) => {
        console.error('选择头像失败：', err)
      }
    })
  },

  /**
   * 上传头像
   */
  uploadAvatar(tempFilePath) {
    this.setData({
      isLoading: true
    })
    
    const token = wx.getStorageSync('token')
    
    wx.uploadFile({
      url: app.globalData.baseUrl + '/api/user/avatar/upload',
      filePath: tempFilePath,
      name: 'file',
      header: {
        'Authorization': 'Bearer ' + token
      },
      success: (res) => {
        try {
          const result = JSON.parse(res.data)
          if (result.code === 200 && result.data) {
            // 更新用户头像
            this.updateUserAvatar(result.data)
          } else {
            wx.showToast({
              title: '上传头像失败',
              icon: 'none'
            })
            this.setData({
              isLoading: false
            })
          }
        } catch (e) {
          console.error('解析上传头像响应失败：', e)
          wx.showToast({
            title: '上传头像失败',
            icon: 'none'
          })
          this.setData({
            isLoading: false
          })
        }
      },
      fail: (err) => {
        console.error('上传头像失败：', err)
        wx.showToast({
          title: '上传头像失败',
          icon: 'none'
        })
        this.setData({
          isLoading: false
        })
      }
    })
  },

  /**
   * 更新用户头像
   */
  updateUserAvatar(avatarUrl) {
    // 尝试从多个来源获取用户ID，提高可靠性
    let userId = this.data.userInfo?.id // 从页面数据获取
    if (!userId) {
      const storageUserInfo = wx.getStorageSync('userInfo') // 从本地存储获取
      userId = storageUserInfo?.id
    }
    if (!userId) {
      userId = app.globalData.userInfo?.id // 从全局数据获取
    }
    
    const token = wx.getStorageSync('token')
    
    if (!userId) {
      wx.showToast({
        title: '用户信息无效，请重新登录',
        icon: 'none'
      })
      this.setData({
        isLoading: false
      })
      return
    }
    
    app.request({
      url: `/api/user/avatar/${userId}`,
      method: 'PUT',
      data: {
        avatarUrl: avatarUrl
      },
      success: (res) => {
        // 检查响应数据格式和状态码
        if (res.data && res.data.code === 200) {
          // 更新本地用户信息
          // 从可靠来源获取当前用户信息
          let currentUserInfo = this.data.userInfo
          if (!currentUserInfo) {
            currentUserInfo = wx.getStorageSync('userInfo')
          }
          const updatedUserInfo = {
            ...currentUserInfo,
            avatar: avatarUrl
          }
          
          // 构建完整的头像URL
          let fullAvatarUrl = avatarUrl
          if (avatarUrl && !avatarUrl.startsWith('http')) {
            fullAvatarUrl = app.globalData.baseUrl + avatarUrl
          }
          
          this.setData({
            userInfo: updatedUserInfo,
            avatarUrl: fullAvatarUrl,
            canSave: true
          })
          
          // 更新本地存储
          wx.setStorageSync('userInfo', updatedUserInfo)
          
          wx.showToast({
            title: '头像更新成功',
            icon: 'success'
          })
        } else {
          // 显示更明确的错误信息
          const errorMessage = res.data?.message || '更新头像失败'
          wx.showToast({
            title: errorMessage,
            icon: 'none'
          })
        }
        this.setData({
          isLoading: false
        })
      },
      fail: (err) => {
        console.error('更新头像失败：', err)
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
        this.setData({
          isLoading: false
        })
      }
    })
  },

  /**
   * 账号输入事件
   */
  onUsernameInput(e) {
    this.setData({
      'userInfo.username': e.detail.value,
      canSave: true
    })
  },

  /**
   * 昵称输入事件
   */
  onNicknameInput(e) {
    this.setData({
      'userInfo.nickname': e.detail.value,
      canSave: true
    })
  },

  /**
   * 性别选择事件
   */
  onGenderChange(e) {
    this.setData({
      'userInfo.gender': parseInt(e.detail.value),
      canSave: true
    })
  },

  /**
   * 生日选择事件
   */
  onBirthDateChange(e) {
    this.setData({
      birthDateValue: e.detail.value,
      birthDateDisplay: e.detail.value,
      'userInfo.birthDate': e.detail.value,
      canSave: true
    })
  },

  /**
   * 邮箱输入事件
   */
  onEmailInput(e) {
    this.setData({
      'userInfo.email': e.detail.value,
      canSave: true
    })
  },

  /**
   * 手机号输入事件
   */
  onPhoneInput(e) {
    this.setData({
      'userInfo.phone': e.detail.value,
      canSave: true
    })
  },

  /**
   * 保存用户信息
   */
  saveUserInfo() {
    if (!this.data.canSave) {
      return
    }
    
    // 显示保存确认提示
    wx.showModal({
      title: '保存确认',
      content: '确定要保存修改吗？',
      cancelText: '取消',
      confirmText: '确定',
      success: (modalRes) => {
        if (modalRes.confirm) {
          this.doSaveUserInfo()
        }
      }
    })
  },

  /**
   * 执行保存用户信息的实际逻辑
   */
  doSaveUserInfo() {
    this.setData({
      isLoading: true
    })
    
    const userInfo = this.data.userInfo
    const originalUserInfo = this.data.originalUserInfo
    const token = wx.getStorageSync('token')
    
    // 表单验证
    if (!this.validateForm()) {
      this.setData({
        isLoading: false
      })
      return
    }
    
    // 检查username是否修改
    let isUsernameChanged = false
    if (userInfo.username && originalUserInfo.username) {
      isUsernameChanged = userInfo.username !== originalUserInfo.username
    } else if ((userInfo.username && !originalUserInfo.username) || (!userInfo.username && originalUserInfo.username)) {
      isUsernameChanged = true
    }
    
    // 如果username修改，检查时间限制
    if (isUsernameChanged) {
      const updateTime = originalUserInfo.updateTime || originalUserInfo.update_time
      if (updateTime) {
        // 解析更新时间为Date对象
        const lastUpdateTime = new Date(updateTime)
        const currentTime = new Date()
        const timeDiff = currentTime - lastUpdateTime
        const twoHoursInMs = 2 * 60 * 60 * 1000
        
        // 如果距离上次修改不足2小时
        if (timeDiff < twoHoursInMs) {
          // 计算剩余时间
          const remainingTimeMs = twoHoursInMs - timeDiff
          const remainingHours = Math.floor(remainingTimeMs / (60 * 60 * 1000))
          const remainingMinutes = Math.floor((remainingTimeMs % (60 * 60 * 1000)) / (60 * 1000))
          
          // 构建提示信息
          let remainingTimeStr = ''
          if (remainingHours > 0) {
            remainingTimeStr += remainingHours + '小时'
          }
          if (remainingMinutes > 0) {
            remainingTimeStr += remainingMinutes + '分钟'
          }
          
          wx.showToast({
            title: '请勿多次修改账号！请于' + remainingTimeStr + '后修改账号',
            icon: 'none',
            duration: 2000
          })
          
          this.setData({
            isLoading: false
          })
          return
        }
      }
    }
    
    // 构建只包含变化字段的数据对象
    const updateData = {}
    
    // 只传递与原始数据不同的字段
    if (userInfo.username !== originalUserInfo.username) {
      updateData.username = userInfo.username
    }
    if (userInfo.nickname !== originalUserInfo.nickname) {
      updateData.nickname = userInfo.nickname
    }
    if (userInfo.gender !== originalUserInfo.gender) {
      updateData.gender = userInfo.gender
    }
    if (userInfo.birthDate !== originalUserInfo.birthDate) {
      updateData.birthDate = userInfo.birthDate
    }
    if (userInfo.email !== originalUserInfo.email) {
      updateData.email = userInfo.email
    }
    if (userInfo.phone !== originalUserInfo.phone) {
      updateData.phone = userInfo.phone
    }
    
    // 调用后端接口更新用户信息
    app.request({
      url: `/api/user/info/${userInfo.id}`,
      method: 'PUT',
      data: updateData,
      success: (res) => {
        // 检查响应数据格式是否正确
        if (res.data && res.data.code === 200) {
          // 更新本地存储的用户信息
          wx.setStorageSync('userInfo', userInfo)
          
          // 更新原始用户信息，用于判断是否有修改
          this.setData({
            originalUserInfo: JSON.parse(JSON.stringify(userInfo)),
            canSave: false
          })
          
          // 使用后端返回的消息或默认消息
          const successMessage = res.data.message || '保存成功'
          wx.showToast({
            title: successMessage,
            icon: 'success'
          })
        } else {
          // 显示更明确的错误信息
          let errorMessage = '保存失败'
          if (res.data && res.data.message) {
            const message = res.data.message
            // 检测邮箱唯一性冲突错误
            if (message.includes('Duplicate entry') && (message.includes('uk_email') || message.includes('email'))) {
              errorMessage = '该邮箱已被绑定，请重新修改'
            } else {
              errorMessage = message
            }
          }
          wx.showToast({
            title: errorMessage,
            icon: 'none'
          })
        }
        this.setData({
          isLoading: false
        })
      },
      fail: (err) => {
        console.error('保存用户信息失败：', err)
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
        this.setData({
          isLoading: false
        })
      }
    })
  },

  /**
   * 表单验证
   */
  validateForm() {
    const userInfo = this.data.userInfo
    
    // 验证昵称
    if (userInfo.nickname && userInfo.nickname.length > 20) {
      wx.showToast({
        title: '昵称不能超过20个字符',
        icon: 'none'
      })
      return false
    }
    
    // 验证邮箱格式
    if (userInfo.email) {
      const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
      if (!emailRegex.test(userInfo.email)) {
        wx.showToast({
          title: '邮箱格式不正确',
          icon: 'none'
        })
        return false
      }
    }
    
    // 验证手机号格式
    if (userInfo.phone) {
      const phoneRegex = /^1[3-9]\d{9}$/
      if (!phoneRegex.test(userInfo.phone)) {
        wx.showToast({
          title: '手机号格式不正确',
          icon: 'none'
        })
        return false
      }
    }
    
    return true
  },

  /**
   * 跳转到修改密码页面
   */
  navigateToChangePassword() {
    wx.navigateTo({
      url: '/pages/change-password/change-password'
    })
  },

  /**
   * 显示邮箱绑定/换绑弹窗
   */
  showBindEmailModal() {
    this.setData({
      showBindEmailModal: true,
      bindEmailForm: {
        email: '',
        verificationCode: ''
      }
    })
  },

  /**
   * 隐藏邮箱绑定/换绑弹窗
   */
  hideBindEmailModal() {
    this.setData({
      showBindEmailModal: false
    })
    // 清除倒计时
    this.clearCountdown()
  },

  /**
   * 邮箱输入事件
   */
  onBindEmailInput(e) {
    const { userInfo } = this.data
    if (userInfo.email && userInfo.email !== '') {
      // 换绑流程，输入的是新邮箱
      this.setData({
        'bindEmailForm.newEmail': e.detail.value
      })
    } else {
      // 绑定流程，输入的是邮箱
      this.setData({
        'bindEmailForm.email': e.detail.value
      })
    }
  },

  /**
   * 验证码输入事件
   */
  onVerificationCodeInput(e) {
    this.setData({
      'bindEmailForm.verificationCode': e.detail.value
    })
  },

  /**
   * 发送邮箱绑定验证码
   */
  sendBindEmailCode() {
    const { bindEmailForm, userInfo } = this.data
    let email, newEmail
    
    // 验证userInfo.id是否存在
    if (!userInfo || !userInfo.id) {
      wx.showToast({
        title: '用户信息无效，请重新登录',
        icon: 'none'
      })
      return
    }
    
    // 判断是绑定还是换绑流程
    if (userInfo.email && userInfo.email !== '') {
      // 换绑流程
      newEmail = bindEmailForm.newEmail
      email = userInfo.email // 原邮箱
      
      // 验证新邮箱格式
      if (!newEmail || !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(newEmail)) {
        wx.showToast({
          title: '请输入正确的新邮箱地址',
          icon: 'none'
        })
        return
      }
    } else {
      // 绑定流程
      email = bindEmailForm.email
      
      // 验证邮箱格式
      if (!email || !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(email)) {
        wx.showToast({
          title: '请输入正确的邮箱地址',
          icon: 'none'
        })
        return
      }
    }

    // 开始倒计时
    this.startCountdown()

    // 调用后端发送验证码接口
    app.request({
      url: `/api/user/send-bind-email-code/${userInfo.id}`,
      method: 'POST',
      data: {
        email: email, // 原邮箱
        newEmail: newEmail // 新邮箱（换绑时才有）
      },
      success: (res) => {
        if (res.data && res.data.code === 200) {
          wx.showToast({
            title: '验证码发送成功，请查收邮箱',
            icon: 'success'
          })
        } else {
          wx.showToast({
            title: res.data.message || '发送验证码失败，请稍后重试',
            icon: 'none'
          })
          // 停止倒计时
          this.clearCountdown()
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络请求失败，请稍后重试',
          icon: 'none'
        })
        // 停止倒计时
        this.clearCountdown()
      }
    })
  },

  /**
   * 开始倒计时
   */
  startCountdown() {
    let countdown = 60
    this.setData({
      isCountingDown: true,
      countdown: countdown
    })

    // 创建倒计时定时器
    const timer = setInterval(() => {
      countdown--
      if (countdown <= 0) {
        // 倒计时结束
        this.clearCountdown()
      } else {
        this.setData({
          countdown: countdown
        })
      }
    }, 1000)

    this.setData({
      timer: timer
    })
  },

  /**
   * 清除倒计时
   */
  clearCountdown() {
    if (this.data.timer) {
      clearInterval(this.data.timer)
      this.setData({
        timer: null
      })
    }
    this.setData({
      isCountingDown: false,
      countdown: 60
    })
  },

  /**
   * 空函数，用于阻止事件冒泡
   */
  noop() {
    // 空函数，用于阻止事件冒泡
  },

  /**
   * 邮箱绑定/换绑
   */
  bindEmail() {
    const { bindEmailForm, userInfo } = this.data
    let email, newEmail
    
    // 验证userInfo.id是否存在
    if (!userInfo || !userInfo.id) {
      wx.showToast({
        title: '用户信息无效，请重新登录',
        icon: 'none'
      })
      return
    }
    
    // 判断是绑定还是换绑流程
    if (userInfo.email && userInfo.email !== '') {
      // 换绑流程
      email = userInfo.email // 原邮箱
      newEmail = bindEmailForm.newEmail // 新邮箱
      
      // 验证新邮箱格式
      if (!newEmail || !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(newEmail)) {
        wx.showToast({
          title: '请输入正确的新邮箱地址',
          icon: 'none'
        })
        return
      }
    } else {
      // 绑定流程
      email = bindEmailForm.email // 邮箱
    }

    // 验证验证码
    if (!bindEmailForm.verificationCode || bindEmailForm.verificationCode.length !== 6) {
      wx.showToast({
        title: '请输入6位验证码',
        icon: 'none'
      })
      return
    }

    // 显示加载提示
    wx.showLoading({
      title: '绑定中...'
    })

    // 调用后端邮箱绑定接口
    app.request({
      url: `/api/user/bind-email/${userInfo.id}`,
      method: 'POST',
      data: {
        email: email, // 原邮箱
        newEmail: newEmail, // 新邮箱（换绑时才有）
        verificationCode: bindEmailForm.verificationCode
      },
      success: (res) => {
        wx.hideLoading()
        if (res.data && res.data.code === 200) {
          wx.showToast({
            title: '邮箱绑定成功',
            icon: 'success'
          })
          
          // 更新用户信息
          this.loadUserInfo()
          // 隐藏弹窗
          this.hideBindEmailModal()
        } else {
          wx.showToast({
            title: res.data.message || '邮箱绑定失败，请稍后重试',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        wx.hideLoading()
        wx.showToast({
          title: '网络请求失败，请稍后重试',
          icon: 'none'
        })
      }
    })
  }
})