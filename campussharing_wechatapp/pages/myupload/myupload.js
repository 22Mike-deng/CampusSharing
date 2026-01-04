// pages/myupload/myupload.js
// 获取应用实例和API工具
const app = getApp();
const api = require('../../utils/api');

Page({

  /**
   * 页面的初始数据
   */
  data: {
    uploadedMaterials: [], // 上传的资料列表
    isLoading: true, // 是否正在加载
    isSelectMode: false, // 是否处于选择模式
    selectedMaterials: [], // 选中的资料ID数组
    currentSlideIndex: -1, // 当前展开左滑菜单的项索引
    startX: 0, // 触摸起始X坐标
    endX: 0, // 触摸结束X坐标
    slideDistance: 0, // 滑动距离
    maxSlideDistance: 400 // 最大滑动距离（三个按钮的总宽度）
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad() {
    // 检查登录状态
    if (!app.checkLoginStatus()) {
      return;
    }
    
    // 获取用户上传的资料列表
    this.getUploadedMaterials();
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    // 页面显示时重新获取上传列表，确保数据最新
    this.getUploadedMaterials();
  },

  /**
   * 获取用户上传的资料列表
   */
  getUploadedMaterials() {
    const self = this;
    
    // 显示加载状态
    self.setData({
      isLoading: true
    });
    
    // 获取用户ID（实际项目中应该从登录状态获取）
    let userId = app.globalData.userId || app.globalData.userInfo?.id || app.globalData.userInfo?.userId || null; // 兼容多种userId获取方式
    
    // 双重检查：从本地存储再次获取userInfo，确保userId存在
    const localUserInfo = wx.getStorageSync('userInfo');
    if (!userId && localUserInfo) {
      // 兼容id和userId两种字段名
      userId = localUserInfo.id || localUserInfo.userId;
      // 更新全局userId
      app.globalData.userId = userId;
      app.globalData.userInfo = localUserInfo;
    }
    
    // 检查userId是否存在
    if (!userId) {
      console.error('获取上传资料列表失败：userId不存在');
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      
      // 跳转到登录页
      wx.reLaunch({
        url: '/pages/login/login'
      });
      
      self.setData({
        isLoading: false
      });
      return;
    }
    
    console.log('获取上传资料列表，userId：', userId);
    
    // 调用API获取用户上传的资料列表
    api.getUserUploadedMaterials(userId)
      .then(data => {
        if (data && data.code === 200 && data.data) {
          let uploadedMaterials = data.data;
          
          // 处理封面图片路径和文件路径，添加后端基础地址
          uploadedMaterials = uploadedMaterials.map(material => {
            // 处理封面图片路径
            if (material.cover && !material.cover.startsWith('http')) {
              material.cover = app.globalData.baseUrl + material.cover;
            }
            
            // 处理文件路径
            if (material.fileUrl && !material.fileUrl.startsWith('http')) {
              material.fileUrl = app.globalData.baseUrl + material.fileUrl;
            }
            
            // 添加选中状态字段
            material.isSelected = false;
            
            return material;
          });
          
          // 设置上传资料列表
          self.setData({
            uploadedMaterials: uploadedMaterials,
            isLoading: false
          });
        } else {
          console.error('获取上传资料列表失败：', data);
          self.setData({
            uploadedMaterials: [],
            isLoading: false
          });
        }
      })
      .catch(err => {
        console.error('获取上传资料列表异常：', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
        self.setData({
          uploadedMaterials: [],
          isLoading: false
        });
      });
  },

  /**
   * 格式化文件大小
   * @param {number} bytes 文件大小（字节）
   * @returns {string} 格式化后的文件大小
   */
  formattedFileSize(bytes) {
    if (bytes < 1024) {
      return bytes + ' B';
    } else if (bytes < 1024 * 1024) {
      return (bytes / 1024).toFixed(2) + ' KB';
    } else {
      return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
    }
  },

  /**
   * 跳转到资料详情页
   * @param {object} e 事件对象
   */
  goToDetail(e) {
    const materialId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/detail/detail?id=${materialId}`
    });
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {
    // 下拉刷新时重新获取上传列表
    this.getUploadedMaterials();
    wx.stopPullDownRefresh();
  },

  /**
   * 切换选择模式
   */
  toggleSelectMode() {
    let isSelectMode = !this.data.isSelectMode;
    
    // 如果退出选择模式，重置所有选中状态
    if (!isSelectMode) {
      let uploadedMaterials = this.data.uploadedMaterials.map(material => {
        material.isSelected = false;
        return material;
      });
      
      this.setData({
        isSelectMode: isSelectMode,
        uploadedMaterials: uploadedMaterials,
        selectedMaterials: []
      });
    } else {
      // 进入选择模式
      this.setData({
        isSelectMode: isSelectMode
      });
    }
  },

  /**
   * 切换资料项的选择状态
   * @param {object} e 事件对象
   */
  toggleMaterialSelect(e) {
    const materialId = e.currentTarget.dataset.id;
    const index = e.currentTarget.dataset.index;
    
    // 获取当前资料项
    let uploadedMaterials = this.data.uploadedMaterials;
    let material = uploadedMaterials[index];
    
    // 切换选择状态
    material.isSelected = !material.isSelected;
    
    // 更新selectedMaterials数组
    let selectedMaterials = this.data.selectedMaterials;
    if (material.isSelected) {
      // 添加到选中数组
      selectedMaterials.push(materialId);
    } else {
      // 从选中数组中移除
      selectedMaterials = selectedMaterials.filter(id => id !== materialId);
    }
    
    // 更新页面数据
    this.setData({
      uploadedMaterials: uploadedMaterials,
      selectedMaterials: selectedMaterials
    });
  },

  /**
   * 批量删除资料
   */
  batchDelete() {
    const self = this;
    const selectedMaterials = this.data.selectedMaterials;
    
    if (selectedMaterials.length === 0) {
      wx.showToast({
        title: '请选择要删除的资料',
        icon: 'none'
      });
      return;
    }
    
    // 弹出确认对话框
    wx.showModal({
      title: '确认删除',
      content: `确定要删除选中的${selectedMaterials.length}个资料吗？`,
      success(res) {
        if (res.confirm) {
          // 用户确认删除，调用API
          wx.showLoading({
            title: '删除中...',
            mask: true
          });
          
          // 调用删除API
          api.deleteMaterial(selectedMaterials)
            .then(data => {
              wx.hideLoading();
              
              if (data && data.code === 200) {
                // 删除成功
                wx.showToast({
                  title: '删除成功',
                  icon: 'success'
                });
                
                // 重置选择模式和选中状态
                self.setData({
                  isSelectMode: false,
                  selectedMaterials: []
                });
                
                // 重新获取上传列表
                self.getUploadedMaterials();
              } else {
                // 删除失败
                wx.showToast({
                  title: data?.msg || '删除失败',
                  icon: 'none'
                });
              }
            })
            .catch(err => {
              wx.hideLoading();
              wx.showToast({
                title: '网络错误，请重试',
                icon: 'none'
              });
              console.error('批量删除资料失败：', err);
            });
        }
      }
    });
  },

  /**
   * 触摸开始事件
   * @param {object} e 事件对象
   */
  touchStart(e) {
    // 如果已经有展开的左滑菜单，先关闭
    if (this.data.currentSlideIndex !== -1 && this.data.currentSlideIndex !== e.currentTarget.dataset.index) {
      this.setData({
        currentSlideIndex: -1,
        slideDistance: 0
      });
    }
    
    // 记录触摸起始X坐标
    this.setData({
      startX: e.touches[0].clientX
    });
  },

  /**
   * 触摸移动事件
   * @param {object} e 事件对象
   */
  touchMove(e) {
    const currentIndex = e.currentTarget.dataset.index;
    const endX = e.touches[0].clientX;
    const startX = this.data.startX;
    let slideDistance = endX - startX;
    
    // 限制滑动距离，只能向左滑（负值），最大滑动距离为-420rpx
    if (slideDistance > 0) {
      slideDistance = 0;
    } else if (slideDistance < -this.data.maxSlideDistance) {
      slideDistance = -this.data.maxSlideDistance;
    }
    
    // 更新滑动距离
    this.setData({
      endX: endX,
      currentSlideIndex: currentIndex,
      slideDistance: slideDistance
    });
  },

  /**
   * 触摸结束事件
   * @param {object} e 事件对象
   */
  touchEnd(e) {
    const currentIndex = e.currentTarget.dataset.index;
    const slideDistance = this.data.slideDistance;
    
    // 如果滑动距离超过一半，则展开左滑菜单，否则关闭
    if (slideDistance < -this.data.maxSlideDistance / 2) {
      // 展开左滑菜单，滑动距离为-420rpx
      this.setData({
        currentSlideIndex: currentIndex,
        slideDistance: -this.data.maxSlideDistance
      });
    } else {
      // 关闭左滑菜单
      this.setData({
        currentSlideIndex: -1,
        slideDistance: 0
      });
    }
  },

  /**
   * 关闭左滑菜单
   * @param {object} e 事件对象
   */
  slideCancel(e) {
    this.setData({
      currentSlideIndex: -1,
      slideDistance: 0
    });
  },

  /**
   * 编辑资料
   * @param {object} e 事件对象
   */
  editMaterial(e) {
    try {
      const materialId = e.currentTarget.dataset.id;
      console.log("点击编辑按钮，materialId:", materialId);
      console.log("事件对象:", e);

      // 将materialId存储到全局变量中
      app.globalData.editMaterialId = materialId;
      console.log("全局变量editMaterialId设置为:", materialId);
      
      // 使用switchTab跳转到上传页面（tabbar页面）
      wx.switchTab({
        url: '/pages/upload/upload',
        success: function(res) {
          console.log("switchTab跳转成功", res);
        },
        fail: function(err) {
          console.log("switchTab跳转失败", err);
        }
      });
      
      // 关闭左滑菜单
      this.setData({
        currentSlideIndex: -1,
        slideDistance: 0
      });
    } catch (error) {
      console.log("编辑函数出错", error);
    }
  },

  /**
   * 单个删除资料
   * @param {object} e 事件对象
   */
  deleteMaterial(e) {
    const self = this;
    const materialId = e.currentTarget.dataset.id;
    
    // 关闭左滑菜单
    this.setData({
      currentSlideIndex: -1,
      slideDistance: 0
    });
    
    // 弹出确认对话框
    wx.showModal({
      title: '确认删除',
      content: '确定要删除这个资料吗？',
      success(res) {
        if (res.confirm) {
          // 用户确认删除，调用API
          wx.showLoading({
            title: '删除中...',
            mask: true
          });
          
          // 调用删除API
          api.deleteMaterial([materialId])
            .then(data => {
              wx.hideLoading();
              
              if (data && data.code === 200) {
                // 删除成功
                wx.showToast({
                  title: '删除成功',
                  icon: 'success'
                });
                
                // 重新获取上传列表
                self.getUploadedMaterials();
              } else {
                // 删除失败
                wx.showToast({
                  title: data?.msg || '删除失败',
                  icon: 'none'
                });
              }
            })
            .catch(err => {
              wx.hideLoading();
              wx.showToast({
                title: '网络错误，请重试',
                icon: 'none'
              });
              console.error('单个删除资料失败：', err);
            });
        }
      }
    });
  }
});