// pages/detail/detail.js
// 获取应用实例和API工具
const app = getApp();
const api = require('../../utils/api');

Page({

  /**
   * 页面的初始数据
   */
  data: {
    material: null, // 资料详情
    isLoading: true, // 是否正在加载
    isCollected: false, // 收藏状态
    formattedFileSize: '', // 格式化后的文件大小
    tags: [], // 资料关联标签
    comments: [], // 评论列表
    commentInput: '', // 评论输入内容
    replyTo: null, // 回复对象信息
    isCommenting: false, // 是否正在评论
    isLoadingComments: false, // 是否正在加载评论
    isReplyVisible: false, // 回复输入框是否可见
    page: 1, // 当前页码
    hasMoreComments: true, // 是否还有更多评论
    pageSize: 10, // 每页评论数量
    baseUrl: '', // 后端接口基础地址
    // 举报相关状态
    isReportMaterialVisible: false, // 资料举报弹窗可见性
    isReportCommentVisible: false, // 评论举报弹窗可见性
    reportType: 'comment', // 举报类型（user/comment）
    reportReason: null, // 举报原因
    reportDescription: '', // 举报描述
    currentReportComment: null, // 当前举报的评论对象
    currentUserId: 0, // 当前登录用户ID
    reportReasons: {
      // 资料举报原因
      material: [
        { value: 200, label: '侵权内容' },
        { value: 201, label: '垃圾广告' },
        { value: 202, label: '违法违规' },
        { value: 203, label: '其他原因' }
      ],
      // 用户举报原因
      user: [
        { value: 100, label: '骚扰信息' },
        { value: 101, label: '垃圾广告' },
        { value: 102, label: '违法违规' },
        { value: 103, label: '其他原因' }
      ],
      // 评论举报原因
      comment: [
        { value: 300, label: '人身攻击' },
        { value: 301, label: '垃圾广告' },
        { value: 302, label: '违法违规' },
        { value: 303, label: '色情低俗' },
        { value: 304, label: '其他原因' }
      ]
    },
    // 下载相关状态
    isDownloadConfirmVisible: false, // 下载确认弹窗可见性
    isDownloading: false, // 是否正在下载
    downloadProgress: 0, // 下载进度（0-100）
    downloadTask: null, // 下载任务对象
    isDownloadProgressVisible: false, // 下载进度弹窗可见性
    isDownloadCanceled: false // 是否已取消下载
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    // 检查登录状态
    if (!app.checkLoginStatus()) {
      return;
    }
    
    // 获取当前登录用户ID
    const currentUserId = app.globalData.userId || app.globalData.userInfo?.id || 0;
    
    // 初始化基础URL和当前用户ID
    this.setData({
      baseUrl: app.globalData.baseUrl,
      currentUserId: currentUserId
    });
    
    // 获取传递的资料ID
    const materialId = options.id;
    if (materialId) {
      // 获取资料详情
      this.getMaterialDetail(materialId);
    } else {
      // 没有资料ID，返回上一页
      wx.showToast({
        title: '参数错误',
        icon: 'none'
      });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }
  },

  /**
   * 获取资料详情
   * @param {number} id 资料ID
   */
  getMaterialDetail(id) {
    const self = this;
    
    // 显示加载状态
    self.setData({
      isLoading: true
    });
    
    // 调用API获取资料详情
    api.getMaterialById(id)
      .then(data => {
        if (data && data.code === 200 && data.data) {
          let material = data.data;
          
          // 处理封面图片路径，添加后端基础地址
          if (material.cover && !material.cover.startsWith('http')) {
            material.cover = app.globalData.baseUrl + material.cover;
          }
          
          // 处理文件路径，添加后端基础地址
          if (material.fileUrl && !material.fileUrl.startsWith('http')) {
            material.fileUrl = app.globalData.baseUrl + material.fileUrl;
          }
          
          // 格式化文件大小
          const formattedFileSize = self.formatFileSize(material.fileSize);
          
          // 设置资料数据
          self.setData({
            material: material,
            formattedFileSize: formattedFileSize,
            isLoading: false
          });
          
          // 获取资料关联标签
          self.getMaterialTags(material.id);
          
          // 获取用户ID（实际项目中应该从登录状态获取）
          const userId = app.globalData.userId || app.globalData.userInfo?.id || 1; // 优先使用userId，其次从userInfo中获取id，最后使用默认值
          
          // 查询收藏状态
          self.getFavoriteStatus(userId, material.id);
          
          // 获取评论列表
          self.getComments();
        } else {
          console.error('获取资料详情失败：', data);
          wx.showToast({
            title: '获取资料详情失败',
            icon: 'none'
          });
          self.setData({
            isLoading: false
          });
        }
      })
      .catch(err => {
        console.error('获取资料详情异常：', err);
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
   * 查询收藏状态
   * @param {number} userId 用户ID
   * @param {number} materialId 资料ID
   */
  getFavoriteStatus(userId, materialId) {
    const self = this;
    
    api.getFavoriteStatus(userId, materialId)
      .then(data => {
        if (data && data.code === 200) {
          // 设置收藏状态，0或null表示未收藏，1表示已收藏
          const isCollected = data.data === 0;
          self.setData({
            isCollected: isCollected
          });
        } else {
          console.error('查询收藏状态失败：', data);
        }
      })
      .catch(err => {
        console.error('查询收藏状态异常：', err);
      });
  },

  /**
   * 返回上一页
   */
  backToPrevious() {
    wx.navigateBack();
  },

  /**
   * 格式化文件大小
   * @param {number} bytes 文件大小（字节）
   * @returns {string} 格式化后的文件大小
   */
  formatFileSize(bytes) {
    if (bytes < 1024) {
      return bytes + ' B';
    } else if (bytes < 1024 * 1024) {
      return (bytes / 1024).toFixed(2) + ' KB';
    } else {
      return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
    }
  },

  /**
   * 获取资料关联标签
   * @param {number} materialId 资料ID
   */
  getMaterialTags(materialId) {
    const self = this;
    
    api.getMaterialTags(materialId)
      .then(data => {
        if (data && data.code === 200 && data.data) {
          self.setData({
            tags: data.data
          });
        } else {
          console.error('获取资料标签失败：', data);
          self.setData({
            tags: []
          });
        }
      })
      .catch(err => {
        console.error('获取资料标签异常：', err);
        self.setData({
          tags: []
        });
      });
  },

  /**
   * 切换收藏状态
   */
  toggleCollect() {
    const self = this;
    const { isCollected, material } = self.data;
    
    // 获取用户ID（实际项目中应该从登录状态获取）
    const userId = app.globalData.userId || app.globalData.userInfo?.id || 1; // 优先使用userId，其次从userInfo中获取id，最后使用默认值
    
    // 计算新的收藏状态，0表示收藏，1表示取消收藏
    const newStatus = isCollected ? 1 : 0;
    
    // 调用API更新收藏状态
    api.updateFavoriteStatus(userId, material.id, newStatus)
      .then(data => {
        if (data && data.code === 200 && data.data) {
          // 更新成功，切换收藏状态
          self.setData({
            isCollected: !isCollected
          });
          
          // 显示操作结果
          wx.showToast({
            title: isCollected ? '取消收藏成功' : '收藏成功',
            icon: 'success'
          });
        } else {
          console.error('更新收藏状态失败：', data);
          wx.showToast({
            title: '操作失败，请重试',
            icon: 'none'
          });
        }
      })
      .catch(err => {
        console.error('更新收藏状态异常：', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
      });
  },

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady() {

  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {

  },

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide() {

  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload() {

  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {

  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {

  },

  /**
   * 获取评论列表
   */
  getComments() {
    const self = this;
    const { material, page, pageSize } = self.data;

    console.log(self.data);
    
    // 如果正在加载评论或者没有更多评论，直接返回
    if (self.data.isLoadingComments || !self.data.hasMoreComments) {
      return;
    }
    
    // 显示加载状态
    self.setData({
      isLoadingComments: true
    });
    
    // 调用API获取评论列表
    api.getCommentList(material.id, page, pageSize)
      .then(data => {
        if (data && data.code === 200) {
          let comments = data.data || [];
          
          // 处理评论列表，过滤掉无效评论并将null值转换为0
          comments = comments.filter(comment => comment.id).map(comment => {
            // 将null值转换为0，确保前端渲染正常，同时支持驼峰命名和下划线命名
            // 格式化时间字段
            const createTime = comment.createTime || comment.create_time || '';
            const updateTime = comment.updateTime || comment.update_time || '';
            
            return {
              ...comment,
              materialId: comment.materialId || comment.material_id || 0,
              userId: comment.userId || comment.user_id || 0,
              parentId: comment.parentId || comment.parent_id || 0,
              username: comment.username || comment.userName || comment.user_name || '匿名用户',
              nickname: comment.nickname || comment.nick_name || '',
              avatar: comment.avatar || comment.avatar_url || '',
              createTime: self.formatTime(createTime),
              updateTime: self.formatTime(updateTime),
              isDeleted: comment.isDeleted || comment.is_deleted || 0,
              replies: [] // 添加回复列表字段，用于存储所有嵌套回复
            };
          });
          
          // 判断是否还有更多评论
          const hasMore = comments.length > 0 && comments.length === pageSize;
          
          // 如果没有评论，直接更新状态
          if (comments.length === 0) {
            self.setData({
              hasMoreComments: false,
              isLoadingComments: false
            });
            return;
          }
          
          // 构建评论映射表，用于快速查找评论
          const commentMap = new Map();
          comments.forEach(comment => {
            commentMap.set(comment.id, comment);
          });
          
          // 处理嵌套回复，将所有嵌套回复添加到对应的主评论中
          const newMainComments = [];
          comments.forEach(comment => {
            if (comment.parentId === 0) {
              // 主评论，直接添加到新主评论列表
              newMainComments.push(comment);
            } else {
              // 子评论或嵌套评论
              const parentComment = commentMap.get(comment.parentId);
              if (parentComment) {
                // 递归查找主评论
                let mainComment = parentComment;
                while (mainComment.parentId !== 0 && commentMap.get(mainComment.parentId)) {
                  mainComment = commentMap.get(mainComment.parentId);
                }
                // 将嵌套评论添加到主评论的回复列表中
                if (mainComment.replies) {
                  mainComment.replies.push(comment);
                } else {
                  mainComment.replies = [comment];
                }
              }
            }
          });
          
          // 处理评论列表
          if (page === 1) {
            // 第一页，直接替换评论列表
            self.setData({
              comments: newMainComments
            });
          } else {
            // 非第一页，追加新的主评论到现有评论列表
            self.setData(prevData => {
              const updatedComments = [...prevData.comments];
              // 只添加新的主评论，确保不重复添加
              newMainComments.forEach(newMainComment => {
                const exists = updatedComments.some(existingComment => existingComment.id === newMainComment.id);
                if (!exists) {
                  updatedComments.push(newMainComment);
                }
              });
              return {
                comments: updatedComments
              };
            });
          }
          
          self.setData({
            hasMoreComments: hasMore,
            page: hasMore ? page + 1 : page
          });
        } else {
          console.error('获取评论列表失败：', data);
          // 请求失败时，标记没有更多评论，避免无限请求
          self.setData({
            hasMoreComments: false
          });
        }
      })
      .catch(err => {
        console.error('获取评论列表异常：', err);
      })
      .finally(() => {
        // 隐藏加载状态
        self.setData({
          isLoadingComments: false
        });
        
        // 停止下拉刷新
        wx.stopPullDownRefresh();
      });
  },

  /**
   * 加载更多评论
   */
  loadMoreComments() {
    this.getComments();
  },

  /**
   * 页面下拉刷新
   */
  onPullDownRefresh() {
    console.log('下拉刷新页面');
    
    // 重置页码和评论列表
    this.setData({
      page: 1,
      comments: [],
      hasMoreComments: true
    });
    
    // 重新获取资料详情
    this.getMaterialDetail(this.data.material.id);
    
    // 重新获取评论列表
    this.getComments();
  },

  /**
   * 输入评论内容
   */
  onCommentInput(e) {
    this.setData({
      commentInput: e.detail.value
    });
  },

  /**
   * 提交评论或回复
   */
  submitComment() {
    const self = this;
    const { commentInput, material, replyTo, isCommenting } = self.data;
    
    // 如果正在评论中，直接返回，防止重复提交
    if (isCommenting) {
      return;
    }
    
    // 获取用户ID（实际项目中应该从登录状态获取）
    const userId = app.globalData.userId || app.globalData.userInfo?.id || 1;
    
    // 验证内容
    if (!commentInput.trim()) {
      wx.showToast({
        title: replyTo ? '回复内容不能为空' : '评论内容不能为空',
        icon: 'none'
      });
      return;
    }
    
    // 显示评论中状态
    self.setData({
      isCommenting: true
    });
    
    // 提交评论前获取最新用户状态
    api.getUserInfo(userId)
      .then(userData => {
        if (userData && userData.code === 200 && userData.data) {
          const latestUserInfo = userData.data;
          // 更新全局用户信息和本地存储
          app.globalData.userInfo = latestUserInfo;
          wx.setStorageSync('userInfo', latestUserInfo);
          
          // 检查用户是否被禁言
          if (latestUserInfo.status === 1) {
            wx.showToast({
              title: '您已被禁言，无法发布评论',
              icon: 'none'
            });
            // 隐藏评论中状态
            self.setData({
              isCommenting: false
            });
            // 返回一个空的Promise，不执行后续的then块
            return Promise.resolve();
          }
          
          // 构造评论/回复数据
          const commentData = {
            materialId: material.id,
            userId: userId,
            content: commentInput.trim(),
            parentId: replyTo ? replyTo.id : 0 // 如果有回复目标，使用父评论ID，否则为一级评论
          };
          
          // 调用API添加评论/回复
          return api.addComment(commentData);
        } else {
          // 获取用户信息失败，使用本地缓存信息继续，但显示警告
          console.warn('获取用户信息失败，使用本地缓存信息');
          const userInfo = app.globalData.userInfo;
          if (userInfo && userInfo.status === 1) {
            wx.showToast({
              title: '您已被禁言，无法发布评论',
              icon: 'none'
            });
            // 隐藏评论中状态
            self.setData({
              isCommenting: false
            });
            // 返回一个空的Promise，不执行后续的then块
            return Promise.resolve();
          }
          
          // 构造评论/回复数据
          const commentData = {
            materialId: material.id,
            userId: userId,
            content: commentInput.trim(),
            parentId: replyTo ? replyTo.id : 0 // 如果有回复目标，使用父评论ID，否则为一级评论
          };
          
          // 调用API添加评论/回复
          return api.addComment(commentData);
        }
      })
      .then(data => {
        // 如果data为undefined，说明用户被禁言，直接返回，不执行后续逻辑
        if (!data) {
          return;
        }
        if (data && data.code === 200) {
          // 成功，清空输入框和回复状态
          self.setData({
            commentInput: '',
            replyTo: null,
            isReplyVisible: false
          });
          
          // 显示成功提示
          wx.showToast({
            title: replyTo ? '回复成功' : '评论成功',
            icon: 'success'
          });
          
          // 刷新评论列表
          self.setData({
            page: 1,
            comments: [],
            hasMoreComments: true
          });
          self.getComments();
        } else {
          console.error('添加' + (replyTo ? '回复' : '评论') + '失败：', data);
          wx.showToast({
            title: replyTo ? '回复失败，请重试' : '评论失败，请重试',
            icon: 'none'
          });
        }
      })
      .catch(err => {
        console.error('添加' + (replyTo ? '回复' : '评论') + '异常：', err);
        // 只有在API调用失败时才显示网络错误
        if (err && err.message !== '获取用户信息失败') {
          wx.showToast({
            title: '网络错误，请重试',
            icon: 'none'
          });
        }
      })
      .finally(() => {
        // 隐藏评论中状态
        self.setData({
          isCommenting: false
        });
      });
  },

  /**
   * 显示回复输入框
   */
  showReplyInput(comment) {
    // 检查参数类型，确保是事件对象还是直接传递的评论对象
    const commentItem = comment.currentTarget ? comment.currentTarget.dataset.comment : comment;
    
    // 在输入框中添加"回复@用户名："的前缀
    this.setData({
      replyTo: commentItem,
      isReplyVisible: true,
      commentInput: `回复@${commentItem.nickname || commentItem.username || '匿名用户'}：`
    });
  },

  /**
   * 取消回复
   */
  cancelReply() {
    this.setData({
      replyTo: null,
      isReplyVisible: false,
      commentInput: ''
    });
  },

  /**
   * 创建评论通知
   * @param {number} type 通知类型：2-评论通知，3-回复通知
   * @param {object} commentData 评论数据
   * @param {object} replyTo 回复对象（仅回复时需要）
   */
  createCommentNotification(type, commentData, replyTo = null) {
    const self = this;
    const { material } = self.data;
    
    // 获取用户ID（实际项目中应该从登录状态获取）
    const userId = app.globalData.userId || app.globalData.userInfo?.id || 1;
    
    // 构造通知数据
    const notification = {
      content: commentData.content,
      receiverId: type === 2 ? material.uploaderId : replyTo.userId,
      senderId: userId,
      materialId: material.id,
      type: type
    };
    
    // 调用API创建评论通知
    api.createCommentNotification(notification)
      .then(data => {
        if (data && data.code === 200) {
          console.log('评论通知创建成功');
        } else {
          console.error('创建评论通知失败：', data);
        }
      })
      .catch(err => {
        console.error('创建评论通知异常：', err);
      });
  },

  /**
   * 删除评论或回复
   * @param {object} e 事件对象，包含评论ID和是否为回复
   */
  deleteComment(e) {
    const self = this;
    const { commentId, isReply } = e.currentTarget.dataset;
    
    // 弹出确认对话框
    wx.showModal({
      title: '确认删除',
      content: isReply ? '确定要删除这条回复吗？' : '确定要删除这条评论吗？',
      success(res) {
        if (res.confirm) {
          // 用户确认删除，调用API删除评论
          // 将commentId转换为数字
          const id = parseInt(commentId);
          api.deleteComment({
            id: id
          })
            .then(data => {
              if (data && data.code === 200) {
                // 删除成功，刷新评论列表
                wx.showToast({
                  title: isReply ? '回复删除成功' : '评论删除成功',
                  icon: 'success'
                });
                
                // 刷新评论列表
                self.setData({
                  page: 1,
                  comments: [],
                  hasMoreComments: true
                });
                self.getComments();
              } else {
                // 删除失败
                wx.showToast({
                  title: isReply ? '回复删除失败，请重试' : '评论删除失败，请重试',
                  icon: 'none'
                });
              }
            })
            .catch(err => {
              // 网络错误
              wx.showToast({
                title: '网络错误，请重试',
                icon: 'none'
              });
            });
        }
      }
    });
  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {
    // 加载更多评论
    this.loadMoreComments();
  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage() {

  },

  /**
   * 显示资料举报弹窗
   */
  showReportMaterialModal() {
    this.setData({
      isReportMaterialVisible: true,
      reportReason: null,
      reportDescription: ''
    });
  },

  /**
   * 显示评论举报弹窗
   */
  showReportCommentModal(e) {
    const comment = e.currentTarget.dataset.comment;
    this.setData({
      isReportCommentVisible: true,
      currentReportComment: comment,
      reportType: 'comment',
      reportReason: null,
      reportDescription: ''
    });
  },

  /**
   * 隐藏举报弹窗
   */
  hideReportModal() {
    this.setData({
      isReportMaterialVisible: false,
      isReportCommentVisible: false,
      currentReportComment: null
    });
  },

  /**
   * 切换举报类型
   */
  changeReportType(e) {
    this.setData({
      reportType: e.detail.value,
      reportReason: ''
    });
  },

  /**
   * 选择举报原因
   */
  changeReportReason(e) {
    this.setData({
      reportReason: parseInt(e.detail.value)
    });
  },

  /**
   * 输入举报描述
   */
  inputReportDescription(e) {
    this.setData({
      reportDescription: e.detail.value
    });
  },

  /**
   * 提交举报
   */
  submitReport() {
    const self = this;
    const { 
      isReportMaterialVisible, 
      isReportCommentVisible, 
      reportType, 
      reportReason, 
      reportDescription, 
      currentReportComment, 
      material, 
      currentUserId 
    } = self.data;

    // 验证举报原因
    if (!reportReason) {
      wx.showToast({
        title: '请选择举报原因',
        icon: 'none'
      });
      return;
    }

    // 构造举报数据
    let reportData = {
      reporterId: currentUserId,
      reason: reportReason,
      description: reportDescription
    };

    // 确定举报类型和API接口
    let apiUrl = '';
    if (isReportMaterialVisible) {
      // 资料举报
      reportData.materialId = material.id;
      apiUrl = '/api/report/material';
    } else if (isReportCommentVisible) {
      // 评论举报
      if (reportType === 'user') {
        // 举报用户
        reportData.reportedUserId = currentReportComment.userId;
        apiUrl = '/api/report/user';
      } else {
        // 举报评论
        reportData.commentId = currentReportComment.id;
        apiUrl = '/api/report/comment';
      }
    }

    // 显示加载提示
    wx.showLoading({
      title: '提交中...'
    });

    // 调用API提交举报
    api.submitReport(apiUrl, reportData)
      .then(data => {
        // 处理不同格式的后端响应：布尔值true或包含code属性的对象
        if (data === true || (data && data.code === 200)) {
          // 举报成功
          wx.showToast({
            title: '举报成功',
            icon: 'success'
          });
          // 隐藏举报弹窗
          self.hideReportModal();
        } else {
          // 举报失败
          console.error('举报失败：', data);
          wx.showToast({
            title: '举报失败，请重试',
            icon: 'none'
          });
        }
      })
      .catch(err => {
        // 网络错误
        console.error('举报异常：', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
      })
      .finally(() => {
        // 隐藏加载提示
        wx.hideLoading();
      });
  },

  /**
   * 显示下载确认弹窗
   */
  showDownloadConfirmModal() {
    this.setData({
      isDownloadConfirmVisible: true
    });
  },

  /**
   * 隐藏下载确认弹窗
   */
  hideDownloadConfirmModal() {
    this.setData({
      isDownloadConfirmVisible: false
    });
  },

  /**
   * 确认下载资料
   */
  confirmDownload() {
    const self = this;
    const { material, currentUserId } = self.data;

    // 隐藏确认弹窗
    self.hideDownloadConfirmModal();

    // 显示下载进度弹窗
    self.setData({
      isDownloadProgressVisible: true,
      isDownloading: true,
      downloadProgress: 0,
      isDownloadCanceled: false
    });

    // 调用API记录下载行为
    api.downloadMaterial(currentUserId, material.id)
      .then(data => {
        if (data && data.code === 200) {
          // 下载记录成功，开始实际下载文件
          self.startFileDownload(material.fileUrl);
        } else {
          // 下载失败，可能是超过限制
          wx.showToast({
            title: data.msg || '下载失败，每小时最多下载同一资料3次',
            icon: 'none'
          });
          // 隐藏下载进度弹窗
          self.setData({
            isDownloadProgressVisible: false,
            isDownloading: false
          });
        }
      })
      .catch(err => {
        console.error('记录下载行为失败：', err);
        wx.showToast({
          title: '下载失败，请稍后重试',
          icon: 'none'
        });
        // 隐藏下载进度弹窗
        self.setData({
          isDownloadProgressVisible: false,
          isDownloading: false
        });
      });
  },

  /**
   * 开始下载文件
   * @param {string} fileUrl 文件下载地址
   */
  startFileDownload(fileUrl) {
    const self = this;

    // 创建下载任务
    const downloadTask = wx.downloadFile({
      url: fileUrl,
      success: function(res) {
        if (res.statusCode === 200) {
          // 下载成功
          wx.openDocument({
            filePath: res.tempFilePath,
            showMenu: true,
            success: function() {
              // 打开文件成功，提示用户下载成功
              wx.showToast({
                title: '下载成功',
                icon: 'success'
              });
            }
          });
        } else {
          // 下载失败
          wx.showToast({
            title: '文件下载失败',
            icon: 'none'
          });
        }
      },
      fail: function(err) {
        console.error('文件下载失败：', err);
        // 如果不是用户取消下载，显示错误提示
        if (!self.data.isDownloadCanceled) {
          wx.showToast({
            title: '文件下载失败',
            icon: 'none'
          });
        }
      },
      complete: function() {
        // 无论成功失败，都隐藏下载进度弹窗
        self.setData({
          isDownloadProgressVisible: false,
          isDownloading: false,
          downloadProgress: 0
        });
      }
    });

    // 监听下载进度
    downloadTask.onProgressUpdate(function(res) {
      self.setData({
        downloadProgress: res.progress
      });
    });

    // 保存下载任务对象
    self.setData({
      downloadTask: downloadTask
    });
  },

  /**
   * 取消下载
   */
  cancelDownload() {
    const self = this;
    const { downloadTask } = self.data;

    // 如果有下载任务，取消它
    if (downloadTask) {
      downloadTask.abort();
    }

    // 设置取消状态
    self.setData({
      isDownloadCanceled: true,
      isDownloadProgressVisible: false,
      isDownloading: false,
      downloadProgress: 0
    });

    wx.showToast({
      title: '下载已取消',
      icon: 'none'
    });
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
   * 关闭下载进度弹窗
   */
  closeDownloadProgressModal() {
    const self = this;
    const { isDownloading } = self.data;

    // 如果正在下载，提示用户可以在下载记录中查看进度
    if (isDownloading) {
      wx.showModal({
        title: '提示',
        content: '下载正在进行中，关闭后可在下载记录中查看进度',
        confirmText: '确定关闭',
        cancelText: '继续下载',
        success: function(res) {
          if (res.confirm) {
            // 用户确认关闭，隐藏弹窗
            self.setData({
              isDownloadProgressVisible: false
            });
          }
        }
      });
    } else {
      // 如果没有在下载，直接隐藏弹窗
      self.setData({
        isDownloadProgressVisible: false
      });
    }
  }
})