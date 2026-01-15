// pages/login/login.js
const app = getApp()
const { debounce } = require('../../utils/util')

Page({
  data: {
    // 当前登录方式：wechat-微信登录，phone-手机号登录
    loginType: 'wechat',
    // 手机号登录表单数据
    loginForm: {
      username: '',
      password: '',
      captcha: ''
    },

    // 注册表单数据
    registerForm: {
      username: '',
      email: '',
      password: '',
      confirmPassword: '',
      code: ''
    },
    
    // 微信注册表单数据
    wechatRegisterForm: {
      password: '',
      confirmPassword: ''
    },
    
    // 忘记密码表单数据
    forgotPasswordForm: {
      username: '',
      email: '',
      code: '',
      newPassword: ''
    },
    
    // 微信登录code
    wechatCode: '',
    
    // 微信OpenID
    wechatOpenid: '',
    
    // 是否显示注册表单
    showRegister: false,
    // 图形验证码文本
    captchaText: '',
    // 用户信息
    userInfo: null,
    // 是否正在加载
    loading: false,
    
    // 验证码相关
    isCountingDown: false, // 是否正在倒计时
    countdown: 60, // 倒计时时间（秒）
    timer: null, // 倒计时定时器
    
    // 忘记密码相关
    showForgotPasswordModal: false, // 是否显示忘记密码弹窗
    
    // 反馈相关数据
    showFeedbackModal: false, // 是否显示反馈弹窗
    feedbackForm: {
      username: '', // 账号
      content: '', // 反馈内容
      contactInfo: '' // 联系方式
    },
    submitting: false // 反馈提交状态
  },

  onLoad() {
    // 检查是否已登录
    this.checkLoginStatus()
    // 生成图形验证码
    this.generateCaptcha()
  },

  // 检查登录状态
  checkLoginStatus() {
    const token = wx.getStorageSync('token')
    if (token) {
      // 已登录，跳转到首页
      wx.redirectTo({
        url: '/pages/index/index'
      })
    }
  },

  // 切换登录方式
  switchLoginType(e) {
    const type = e.currentTarget.dataset.type
    this.setData({
      loginType: type,
      showRegister: false
    })
  },

  // 切换到注册表单
  switchToRegister() {
    this.setData({
      showRegister: true
    })
  },

  // 切换到登录表单
  switchToLogin() {
    this.setData({
      showRegister: false
    })
  },

  // 输入框值改变
  onInputChange(e) {
    const field = e.currentTarget.dataset.field
    const value = e.detail.value
    const formType = e.currentTarget.dataset.form
    
    if (formType === 'login' || formType === 'toLogin') {
      this.setData({
        [`loginForm.${field}`]: value
      })
    } else if (formType === 'register' || formType === 'toRegister') {
      this.setData({
        [`registerForm.${field}`]: value
      })
    } else if (formType === 'wechatRegister') {
      this.setData({
        [`wechatRegisterForm.${field}`]: value
      })
    } else if (formType === 'forgotPassword') {
      this.setData({
        [`forgotPasswordForm.${field}`]: value
      })
    }
  },

  // 生成图形验证码
  generateCaptcha() {
    // 生成4位随机数字验证码
    const captcha = Math.floor(1000 + Math.random() * 9000).toString()
    this.setData({
      captchaText: captcha
    })
  },
  
  // 发送邮箱验证码
  sendEmailCode() {
    const { email } = this.data.registerForm
    
    // 验证邮箱格式
    if (!email || !/^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/.test(email)) {
      wx.showToast({
        title: '请输入正确的邮箱地址',
        icon: 'none'
      })
      return
    }
    
    // 调用后端接口发送验证码
    app.request({
      url: '/api/user/send-email-code',
      method: 'POST',
      data: {
        email: email
      },
      success: (res) => {
        if (res.data && res.data.code === 200) {
          wx.showToast({
            title: '验证码发送成功',
            icon: 'success'
          })
          
          // 开始倒计时
          this.startCountdown()
        } else {
          wx.showToast({
            title: res.data.msg || '验证码发送失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
      }
    })
  },
  
  // 开始倒计时
  startCountdown() {
    let countdown = this.data.countdown
    this.setData({
      isCountingDown: true
    })
    
    // 创建定时器
    const timer = setInterval(() => {
      countdown--
      if (countdown <= 0) {
        // 倒计时结束
        clearInterval(timer)
        this.setData({
          isCountingDown: false,
          countdown: 60
        })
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
   * 显示忘记密码弹窗
   */
  showForgotPasswordModal() {
    this.setData({
      showForgotPasswordModal: true
    })
  },

  /**
   * 隐藏忘记密码弹窗
   */
  hideForgotPasswordModal() {
    this.setData({
      showForgotPasswordModal: false
    })
  },

  /**
   * 发送忘记密码验证码
   */
  sendForgotPasswordCode() {
    const { username, email } = this.data.forgotPasswordForm
    
    // 验证表单
    if (!username) {
      wx.showToast({
        title: '请输入账号',
        icon: 'none'
      })
      return
    }
    
    // 验证邮箱格式
    if (!email || !/^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/.test(email)) {
      wx.showToast({
        title: '请输入正确的邮箱地址',
        icon: 'none'
      })
      return
    }
    
    // 调用后端接口发送验证码
    app.request({
      url: '/api/user/send-forgot-password-code',
      method: 'POST',
      data: {
        username: username,
        email: email
      },
      success: (res) => {
        if (res.data && res.data.code === 200) {
          wx.showToast({
            title: '验证码发送成功',
            icon: 'success'
          })
          
          // 开始倒计时
          this.startCountdown()
        } else {
          wx.showToast({
            title: res.data.msg || res.data.message || '验证码发送失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
      }
    })
  },

  /**
   * 重置密码
   */
  resetPassword() {
    const { username, email, code, newPassword } = this.data.forgotPasswordForm
    
    // 验证表单
    if (!username) {
      wx.showToast({
        title: '请输入账号',
        icon: 'none'
      })
      return
    }
    
    if (!email || !/^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/.test(email)) {
      wx.showToast({
        title: '请输入正确的邮箱地址',
        icon: 'none'
      })
      return
    }
    
    if (!code) {
      wx.showToast({
        title: '请输入验证码',
        icon: 'none'
      })
      return
    }
    
    if (!newPassword) {
      wx.showToast({
        title: '请输入新密码',
        icon: 'none'
      })
      return
    }
    
    if (newPassword.length < 6) {
      wx.showToast({
        title: '新密码长度不能少于6位',
        icon: 'none'
      })
      return
    }
    
    this.setData({
      loading: true
    })
    
    // 调用后端接口重置密码
    app.request({
      url: '/api/user/reset-password',
      method: 'POST',
      data: {
        username: username,
        email: email,
        code: code,
        newPassword: newPassword
      },
      success: (res) => {
        this.setData({
          loading: false
        })
        
        if (res.data && res.data.code === 200) {
          wx.showToast({
            title: '密码重置成功',
            icon: 'success'
          })
          
          // 隐藏弹窗
          this.hideForgotPasswordModal()
        } else {
          wx.showToast({
            title: res.data.msg || res.data.message || '密码重置失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        this.setData({
          loading: false
        })
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
      }
    })
  },

  // 切换到账号登录
  switchToAccountLogin() {
    this.setData({
      loginType: 'toLogin',
    })
  },

  // 切换到注册表单
  switchToRegister() {
    this.setData({
      loginType: 'toRegister',
    })
  },

  switchToWechatLogin(){
    this.setData({
      loginType: 'wechat',
    })
  },

  switchToWechatRegister(){
    this.setData({
      loginType: 'wechatRegister',
    })
  },

  // 微信授权登录（使用防抖）
  wechatLogin: debounce(function() {
    // console.log('=== 开始微信授权登录流程 ===')
    this.setData({
      loading: true
    })
    
    // 直接获取微信登录凭证
    // console.log('调用wx.login获取微信登录凭证...')
    wx.login({
      success: (loginRes) => {
        // console.log('wx.login成功，返回数据：', loginRes)
        if (loginRes.code) {
          // console.log('获取到微信登录code：', loginRes.code)
          // console.log('准备调用后端微信登录接口：/api/wechat/login')
          
          // 调用后端微信登录接口
          app.request({
            url: '/api/wechat/login',
            method: 'POST',
            data: {
              code: loginRes.code,
              nickname: '微信用户',
              avatarUrl: '',
              gender: 0
            },
            success: (res) => {
              // console.log('后端微信登录接口调用成功，返回数据：', res)
              this.setData({
                loading: false
              })
              
              // 处理后端返回的数据结构
              if (res.statusCode === 200 && res.data && res.data.code === 200) {
                  // console.log('微信登录成功，处理登录数据：', res.data.data)
                  const loginData = res.data.data
                  
                  // 保存token和用户信息
                  // console.log('保存token和用户信息到本地存储')
                  wx.setStorageSync('token', loginData.token)
                  const userInfo = {
                    id: loginData.userId,
                    username: loginData.username,
                    nickname: loginData.nickname,
                    avatar: loginData.avatar,
                    role: loginData.role,
                    status: loginData.status,
                    phone: loginData.phone,
                    email: loginData.email
                  }
                  wx.setStorageSync('userInfo', userInfo)
                  
                  // 更新全局数据
                  app.globalData.userInfo = userInfo
                  app.globalData.token = loginData.token
                  app.globalData.userId = loginData.userId
                  
                  // 检查是否为新用户
                  if (loginData.isNewUser) {
                    // console.log('新用户自动注册成功')
                    wx.showToast({
                      title: '注册成功',
                      icon: 'success',
                      duration: 1500
                    })
                  }
                  
                  // 检查是否需要绑定手机号
                  if (loginData.needBindPhone) {
                    // console.log('需要绑定手机号，但直接跳转到首页')
                    // 不再强制绑定手机号，直接跳转到首页
                    setTimeout(() => {
                      wx.switchTab({
                        url: '/pages/index/index'
                      })
                    }, loginData.isNewUser ? 1500 : 0) // 如果是新用户，等待注册成功提示显示完
                  } else {
                    // console.log('直接跳转到首页')
                    // 直接跳转到首页
                    setTimeout(() => {
                      wx.switchTab({
                        url: '/pages/index/index'
                      })
                    }, loginData.isNewUser ? 1500 : 0) // 如果是新用户，等待注册成功提示显示完
                  }
                } else if (res.statusCode === 401) {
                  // 处理用户不存在的情况，需要注册
                  // console.log('用户不存在，需要注册，完整响应数据：', res)
                  // console.log('响应数据类型：', typeof res.data)
                  
                  let openid = null
                  let errorMessage = ''
                  
                  // 尝试获取错误消息
                  if (res.data) {
                    errorMessage = res.data.message || res.data.msg || ''
                    // console.log('错误消息：', errorMessage)
                    
                    // 首先从返回的数据中获取openid
                    if (res.data.data && res.data.data.openid) {
                      openid = res.data.data.openid
                      // console.log('从返回数据中获取到openid:', openid)
                    } else if (errorMessage.includes('openid=')) {
                      // 从错误信息中提取openid
                      const openidMatch = errorMessage.match(/openid=([^&\s]+)/)
                      if (openidMatch && openidMatch[1]) {
                        openid = openidMatch[1]
                        // console.log('从错误信息中提取到openid:', openid)
                      }
                    }
                  }
                  
                  if (openid) {
                    // 保存当前code和openid，用于后续注册
                    this.setData({
                      wechatCode: loginRes.code,
                      wechatOpenid: openid
                    })
                    // console.log('准备切换到微信注册表单，openid:', openid)
                    this.switchToWechatRegister()
                  } else {
                    // 没有获取到openid，显示错误信息
                    // console.log('未能获取到openid，错误信息:', errorMessage)
                    wx.showToast({
                      title: errorMessage || '登录失败',
                      icon: 'none'
                    })
                  }
                } else {
                  // console.log('微信登录失败，错误信息：', res.data ? (res.data.message || res.data.msg) : '未知错误')
                  // console.log('完整响应数据：', res)
                  
                  const errorMessage = res.data ? (res.data.message || res.data.msg) : '未知错误'
                  wx.showToast({
                    title: errorMessage,
                    icon: 'none'
                  })
                  
                  // 检查是否是账号封禁错误
                  if (errorMessage && errorMessage.includes('您的账号已被封禁！')) {
                    // 账号被封禁，直接显示错误提示
                    wx.showToast({
                      title: errorMessage,
                      icon: 'none'
                    })
                  } else if (errorMessage && errorMessage.includes('用户不存在')) {
                    // 如果是用户不存在的错误，切换到微信注册表单
                    // console.log('检测到用户不存在，切换到微信注册表单')
                    // 尝试从错误信息中提取openid
                    let openid = '';
                    const openidMatch = errorMessage.match(/openid=([^&\s]+)/);
                    if (openidMatch && openidMatch[1]) {
                      openid = openidMatch[1];
                      // console.log('从错误信息中提取到openid:', openid);
                    }
                    
                    // 保存当前code和openid，用于后续注册
                    this.setData({
                      wechatCode: loginRes.code,
                      wechatOpenid: openid
                    })
                    this.switchToWechatRegister()
                  }
                }
            },
            fail: (err) => {
              // console.log('后端微信登录接口调用失败：', err)
              this.setData({
                loading: false
              })
              wx.showToast({
                title: '网络请求失败',
                icon: 'none'
              })
            }
          })
        } else {
          // console.log('wx.login返回失败，未获取到code：', loginRes)
          this.setData({
            loading: false
          })
          wx.showToast({
            title: '获取登录凭证失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        // console.log('wx.login调用失败：', err)
        this.setData({
          loading: false
        })
        wx.showToast({
          title: '微信登录失败',
          icon: 'none'
        })
      }
    })
  }),

  // 微信注册方法
  wechatRegister: debounce(function() {
    // console.log('=== 开始微信注册流程 ===')
    const { password, confirmPassword } = this.data.wechatRegisterForm
    const { wechatOpenid } = this.data
    
    // 验证表单
    if (!password) {
      wx.showToast({
        title: '请输入密码',
        icon: 'none'
      })
      return
    }
    
    if (password.length < 6) {
      wx.showToast({
        title: '密码长度不能少于6位',
        icon: 'none'
      })
      return
    }
    
    if (password !== confirmPassword) {
      wx.showToast({
        title: '两次输入的密码不一致',
        icon: 'none'
      })
      return
    }
    
    if (!wechatOpenid) {
      wx.showToast({
        title: '微信授权已过期，请重新授权',
        icon: 'none'
      })
      // 切换回微信登录页面
      this.setData({
        loginType: 'wechat'
      })
      return
    }
    
    this.setData({
      loading: true
    })
    
    // 调用后端微信注册接口
    app.request({
      url: '/api/wechat/register',
      method: 'POST',
      data: {
        wechatOpenid: wechatOpenid,
        password: password,
        nickname: '微信用户',
        avatar: '',
        gender: 0
      },
      success: (res) => {
        // console.log('微信注册接口调用成功，返回数据：', res)
        this.setData({
          loading: false
        })
        
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          // console.log('微信注册成功，处理登录数据：', res.data.data)
          const loginData = res.data.data
          
          // 保存token和用户信息
          // console.log('保存token和用户信息到本地存储')
          wx.setStorageSync('token', loginData.token)
          const userInfo = {
            id: loginData.userId,
            username: loginData.username,
            nickname: loginData.nickname,
            avatar: loginData.avatar,
            role: loginData.role,
            status: loginData.status,
            phone: loginData.phone,
            email: loginData.email
          }
          wx.setStorageSync('userInfo', userInfo)
          
          // 更新全局数据
          app.globalData.userInfo = userInfo
          app.globalData.token = loginData.token
          app.globalData.userId = loginData.userId
          
          // 显示注册成功提示
          wx.showToast({
            title: '注册成功',
            icon: 'success',
            duration: 1500
          })
          
          // 注册成功后直接跳转到首页
          // console.log('注册成功，直接跳转到首页')
          setTimeout(() => {
            wx.switchTab({
              url: '/pages/index/index'
            })
          }, 1500) // 等待注册成功提示显示完
        } else {
          // console.log('微信注册失败，错误信息：', res.data ? res.data.msg : '未知错误')
          wx.showToast({
            title: res.data ? res.data.msg : '注册失败',
            icon: 'none'
          })
          
          // 如果是授权过期，重新获取code
          if (res.data && res.data.msg && res.data.msg.includes('授权已过期')) {
            this.setData({
              loginType: 'wechat'
            })
          }
        }
      },
      fail: (err) => {
        // console.log('微信注册接口调用失败：', err)
        this.setData({
          loading: false
        })
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
      }
    })
  }),

  // 账号登录（使用防抖）
  usernameLogin: debounce(function() {
    const { username, password, captcha } = this.data.loginForm
    
    // 验证表单
    if (!username) {
      wx.showToast({
        title: '请输入账号',
        icon: 'none'
      })
      return
    }
    
    if (!password) {
      wx.showToast({
        title: '请输入密码',
        icon: 'none'
      })
      return
    }
    
    if (!captcha) {
      wx.showToast({
        title: '请输入验证码',
        icon: 'none'
      })
      return
    }
    
    // 验证验证码
    if (captcha.toLowerCase() !== this.data.captchaText.toLowerCase()) {
      wx.showToast({
        title: '验证码错误',
        icon: 'none'
      })
      this.generateCaptcha()
      return
    }
    
    this.setData({
      loading: true
    })
    
    // 调用后端账号登录接口
    app.request({
      url: '/api/user/login',
      method: 'POST',
      data: {
        username: username,
        password: password,
        loginType: 0  // 0表示普通用户登录
      },
      success: (res) => {
        this.setData({
          loading: false
        })
        
        if (res.data.code === 200) {
          const loginData = res.data.data
          
          // 保存token和用户信息，转换为与微信登录一致的数据结构
          wx.setStorageSync('token', loginData.token)
          const userInfo = {
            id: loginData.userId, // 转换为与微信登录一致的id字段
            username: loginData.username,
            nickname: loginData.nickname,
            avatar: loginData.avatar,
            role: loginData.role,
            status: loginData.status,
            phone: loginData.phone,
            email: loginData.email
          }
          wx.setStorageSync('userInfo', userInfo)
          
          // 更新全局数据
          app.globalData.userInfo = userInfo
          app.globalData.token = loginData.token
          app.globalData.userId = loginData.userId
          
          // 显示登录成功提示
          wx.showToast({
            title: '登录成功',
            icon: 'success',
            duration: 1500
          })
          
          // 延迟后跳转到首页，与微信登录保持一致
          setTimeout(() => {
            wx.switchTab({
              url: '/pages/index/index'
            })
          }, 1500)
        } else {
          wx.showToast({
            title: res.data.msg || res.data.message || '登录失败',
            icon: 'none'
          })
          // 刷新验证码
          this.generateCaptcha()
        }
      },
      fail: (err) => {
        this.setData({
          loading: false
        })
        wx.showToast({
          title: '网络错误，请检查后端服务是否启动',
          icon: 'none'
        })
        // 刷新验证码
        this.generateCaptcha()
      }
    })
  }),

  // 注册（使用防抖）
  register: debounce(function() {
    // console.log('=== 开始注册流程 ===')
    const { username, email, password, confirmPassword, code } = this.data.registerForm
    // console.log('注册表单数据：', { username, email, password: '***', confirmPassword: '***', code })
    
    // 验证表单
    if (!username) {
      // console.log('验证失败：用户名为空')
      wx.showToast({
        title: '请输入账号',
        icon: 'none'
      })
      return
    }
    
    if (!email || !/^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/.test(email)) {
      // console.log('验证失败：邮箱格式不正确')
      wx.showToast({
        title: '请输入正确的邮箱地址',
        icon: 'none'
      })
      return
    }
    
    if (!password) {
      // console.log('验证失败：密码为空')
      wx.showToast({
        title: '请输入密码',
        icon: 'none'
      })
      return
    }
    
    if (password.length < 6) {
      // console.log('验证失败：密码长度不足6位')
      wx.showToast({
        title: '密码长度不能少于6位',
        icon: 'none'
      })
      return
    }
    
    if (password !== confirmPassword) {
      // console.log('验证失败：两次输入的密码不一致')
      wx.showToast({
        title: '两次输入的密码不一致',
        icon: 'none'
      })
      return
    }
    
    if (!code) {
      // console.log('验证失败：验证码为空')
      wx.showToast({
        title: '请输入验证码',
        icon: 'none'
      })
      return
    }
    
    // console.log('表单验证通过，准备提交注册请求')
    this.setData({
      loading: true
    })
    
    // 调用后端注册接口
    // console.log('准备调用后端注册接口：/api/user/register')
    app.request({
      url: '/api/user/register',
      method: 'POST',
      data: {
        username: username,
        email: email,
        password: password,
        code: code
      },
      success: (res) => {
        // console.log('后端注册接口调用成功，返回数据：', res)
        this.setData({
          loading: false
        })
        
        if (res.data && res.data.code === 200) {
          // console.log('注册成功')
          wx.showToast({
            title: '注册成功',
            icon: 'success'
          })
          
          // 注册成功后切换到登录表单
          // console.log('切换到登录表单，并填充用户名')
          this.setData({
            showRegister: false,
            loginForm: {
              username: username,
              password: '',
              captcha: ''
            }
          })
        } else {
          // console.log('注册失败，错误信息：', res.data ? (res.data.msg || res.data.message) : '未知错误')
          wx.showToast({
            title: res.data ? (res.data.msg || res.data.message) : '注册失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        // console.log('后端注册接口调用失败：', err)
        this.setData({
          loading: false
        })
        wx.showToast({
          title: '网络错误，请检查后端服务是否启动',
          icon: 'none'
        })
      }
    })
  }),
  
  /**
   * 显示反馈弹窗
   */
  showFeedbackModal() {
    this.setData({
      showFeedbackModal: true
    })
  },
  
  /**
   * 隐藏反馈弹窗
   */
  hideFeedbackModal() {
    this.setData({
      showFeedbackModal: false
    })
  },
  
  /**
   * 微信授权获取账号
   * 用于未登录用户通过微信授权获取账号信息
   */
  getWechatAccount: debounce(function() {
    wx.showLoading({
      title: '正在获取账号信息...'
    })
    
    // 调用wx.login获取微信登录凭证
    wx.login({
      success: (loginRes) => {
        if (loginRes.code) {
          // 调用后端专门的获取用户名接口
          app.request({
            url: '/api/feedback/get-username',
            method: 'POST',
            data: {
              code: loginRes.code
            },
            success: (res) => {
              wx.hideLoading()
              
              if (res.statusCode === 200 && res.data && res.data.code === 200) {
                // 用户存在，获取账号信息
                const data = res.data.data
                if (data && data.username) {
                  // 将账号自动填入反馈表单
                  this.setData({
                    'feedbackForm.username': data.username
                  })
                  wx.showToast({
                    title: '账号获取成功',
                    icon: 'success'
                  })
                }
              } else {
                // 处理错误
                const errorMessage = res.data ? (res.data.message || res.data.msg) : '获取账号失败'
                wx.showToast({
                  title: errorMessage,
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
        } else {
          wx.hideLoading()
          wx.showToast({
            title: '获取微信授权失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        wx.hideLoading()
        wx.showToast({
          title: '微信授权失败',
          icon: 'none'
        })
      }
    })
  }),
  
  
  /**
   * 反馈表单输入事件
   */
  onFeedbackInput(e) {
    const field = e.currentTarget.dataset.field
    const value = e.detail.value
    
    this.setData({
      [`feedbackForm.${field}`]: value
    })
  },
  
  /**
   * 提交反馈
   */
  submitFeedback: debounce(function() {
    const { username, content, contactInfo } = this.data.feedbackForm
    
    // 验证表单
    if (!username.trim()) {
      wx.showToast({
        title: '请输入账号',
        icon: 'none'
      })
      return
    }
    
    if (!content.trim()) {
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
    
    // 调用后端专门的登录反馈接口
    app.request({
      url: '/api/feedback/login-feedback',
      method: 'POST',
      data: {
        username: username.trim(),
        content: content.trim(),
        contactInfo: contactInfo.trim()
      },
      success: (res) => {
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          wx.showToast({
            title: '反馈成功，我们会尽快处理',
            icon: 'success'
          })
          
          // 清空表单并关闭弹窗
          this.setData({
            feedbackForm: {
              username: '',
              content: '',
              contactInfo: ''
            },
            showFeedbackModal: false
          })
        } else {
          wx.showToast({
            title: res.data ? (res.data.msg || res.data.message) : '反馈失败',
            icon: 'none'
          })
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络请求失败，请稍后重试',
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
  })
})