// pages/upload/upload.js
const app = getApp()

/**
 * 格式化文件大小
 * @param {number} size 文件大小（字节）
 * @returns {string} 格式化后的文件大小
 */
function formatFileSize(size) {
  if (size <= 0) return '0 B'
  
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  const digitGroups = Math.floor(Math.log10(size) / Math.log10(1024))
  const index = Math.min(digitGroups, units.length - 1)
  
  return (size / Math.pow(1024, index)).toFixed(2) + ' ' + units[index]
}

Page({
  /**
   * 页面的初始数据
   */
  data: {
    title: '',
    titleLength: 0,
    description: '',
    descriptionLength: 0,
    coverInfo: {
      fileName: '',
      fileUrl: '',
      tempFilePath: '',
      fileSize: 0
    },
    fileInfo: {
      fileName: '',
      fileType: '',
      fileSize: 0,
      filePath: '',
      tempFilePath: ''
    },
    categories: [],
    categoryIndex: -1,
    // 分类选择相关
    showCategoryModal: false,
    parentCategories: [],
    selectedParentCategory: null,
    currentChildCategories: [],
    selectedChildCategory: null,
    isPublic: false,
    selectedTags: [],
    selectedTagIds: [], // 用于快速判断标签是否被选中
    showTagModalFlag: false,
    tags: [],
    userTags: [],
    filteredTags: [],
    searchKeyword: '',
    canSubmit: false,
    debounceTimer: null, // 防抖定时器
    showMaxTags: 10, // 显示的最大标签数量
    uploadedFiles: [], // 已上传的文件列表，用于清理
    uploadedCovers: [] // 已上传的封面列表，用于清理
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    
    this.loadTags()
    this.loadUserTags()
    
    // 检查是否是编辑模式（优先检查全局变量，再检查options）
    const materialId = options.materialId || app.globalData.editMaterialId;
    if (materialId) {
      console.log("进入编辑模式，materialId:", materialId);
      this.setData({
        materialId: materialId,
        isEditMode: true
      })
      console.log("设置编辑模式完成");
      // 清除全局变量，避免影响后续页面加载
      app.globalData.editMaterialId = null;
      // 先加载分类，分类加载完成后再加载资料详情和标签
      this.loadCategories(() => {
        // 加载资料详情
        this.loadMaterialDetail(materialId)
        // 加载资料标签
        this.loadMaterialTags(materialId)
      })
    } else {
      // 非编辑模式，直接加载分类
      this.loadCategories()
    }
  },
  
  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {
    
    // 检查全局变量中是否有materialId（用于从其他页面切换过来的情况）
    const materialId = app.globalData.editMaterialId;
    if (materialId) {
      this.setData({
        materialId: materialId,
        isEditMode: true
      })
      // 清除全局变量，避免影响后续页面加载
      app.globalData.editMaterialId = null;

      // 先加载分类，分类加载完成后再加载资料详情和标签
      this.loadCategories(() => {

        // 加载资料详情
        this.loadMaterialDetail(materialId)
        // 加载资料标签
        this.loadMaterialTags(materialId)
      })
    }
  },

  /**
   * 加载分类列表
   * @param {function} callback 加载完成回调函数
   */
  loadCategories(callback) {
    const that = this
    app.request({
      url: '/api/category/list',
      method: 'GET',
      success: function(res) {
        if (res.statusCode === 200 && res.data.code === 200) {
          let categories = res.data.data;
          
          // 处理父子分类关系
          let parentCategories = [];
          let categoryMap = {};
          
          // 首先创建所有分类的映射
          categories.forEach(category => {
            categoryMap[category.id] = category;
            category.children = [];
          });
          
          // 然后构建父子关系
          categories.forEach(category => {
            if (category.parentId === 0 || !category.parentId) {
              // 父分类
              parentCategories.push(category);
            } else {
              // 子分类，添加到父分类的children数组
              if (categoryMap[category.parentId]) {
                categoryMap[category.parentId].children.push(category);
              }
            }
          });
          
          that.setData({
            categories: categories,
            parentCategories: parentCategories,
            categoriesLoaded: true
          })
          
          // 编辑模式下，如果已有分类ID，自动选中对应的分类
          if (that.data.isEditMode && that.data.materialId) {
            that.setSelectedCategory();
          }
          
          // 调用回调函数
          if (callback) {
            callback()
          }
        } else {
          wx.showToast({
            title: '加载分类失败',
            icon: 'none'
          })
        }
      },
      fail: function() {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
      }
    })
  },

  /**
   * 加载标签列表
   */
  loadTags() {
    const that = this
    app.request({
      url: '/api/tag/list',
      method: 'GET',
      success: function(res) {
        if (res.statusCode === 200 && res.data.code === 200) {
          const allTags = res.data.data
          // 只取前10个标签显示
          const limitedTags = allTags.slice(0, that.data.showMaxTags)
          that.setData({
            tags: allTags,
            filteredTags: limitedTags
          })
        } else {
          wx.showToast({
            title: '加载标签失败',
            icon: 'none'
          })
        }
      },
      fail: function() {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
      }
    })
  },

  /**
   * 加载用户标签列表
   */
  loadUserTags() {
    const that = this
    // 直接检查 app.globalData.userId 是否存在
    console.log('app.globalData.userId', app.globalData.userId)
    if (!app.globalData.userId) {
      console.log('用户未登录，无法加载用户标签')
      return
    }
    
    app.request({
      url: '/api/tag/user/' + app.globalData.userId,
      method: 'GET',
      success: function(res) {
        if (res.statusCode === 200 && res.data.code === 200) {
          that.setData({
            userTags: res.data.data
          })
        } else {
          wx.showToast({
            title: '加载用户标签失败',
            icon: 'none'
          })
        }
      },
      fail: function() {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
      }
    })
  },
  
  /**
   * 加载资料详情
   */
  loadMaterialDetail(materialId) {
    const that = this
    wx.showLoading({
      title: '加载资料详情...',
      mask: true
    })
    
    app.request({
      url: '/api/material/detail/' + materialId,
      method: 'GET',
      success: function(res) {
        wx.hideLoading()
        console.log("资料详情返回数据:", res.data);
        if (res.statusCode === 200 && res.data.code === 200) {
          let material = res.data.data
          console.log("原始material数据:", material);
          
          // 处理封面图片路径，添加后端基础地址
          if (material.cover && !material.cover.startsWith('http')) {
            material.cover = app.globalData.baseUrl + material.cover;
            console.log("处理后封面URL:", material.cover);
          }
          
          // 处理文件URL，确保完整
          if (material.fileUrl && !material.fileUrl.startsWith('http')) {
            material.fileUrl = app.globalData.baseUrl + material.fileUrl;
            console.log("处理后文件URL:", material.fileUrl);
          }
          
          // 查找分类索引
          let categoryIndex = -1
          that.data.categories.forEach((category, index) => {
            if (category.id === material.categoryId) {
              categoryIndex = index
            }
          })
          console.log("分类索引:", categoryIndex);
          
          // 设置封面信息
          const coverInfo = {
            fileName: '封面.jpg',
            fileUrl: material.cover || '',
            tempFilePath: material.cover ? material.cover : '',
            fileSize: 0
          }
          console.log("封面信息:", coverInfo);
          
          // 设置文件信息
          const fileInfo = {
            fileName: material.title + '.' + material.fileType,
            fileType: material.fileType,
            fileSize: material.fileSize,
            fileSizeStr: formatFileSize(material.fileSize),
            filePath: material.fileUrl,
            tempFilePath: ''
          }
          console.log("文件信息:", fileInfo);
          
          // 更新表单数据
          that.setData({
            title: material.title || '',
            titleLength: material.title ? material.title.length : 0,
            description: material.description || '',
            descriptionLength: material.description ? material.description.length : 0,
            coverInfo: coverInfo,
            fileInfo: fileInfo,
            categoryIndex: categoryIndex,
            isPublic: material.isPublic === 1,
            // 保存资料ID，用于编辑时区分新增和更新
            materialId: material.id,
            // 设置为编辑模式
            isEditMode: true,
            // 保存原始material对象，用于编辑时作为默认值
            originalMaterial: material,
            // 初始化时文件已经上传，所以可以提交
            canSubmit: true
          })
          console.log("表单数据设置完成");
        } else {
          wx.showToast({
            title: '加载资料详情失败',
            icon: 'none'
          })
          // 不返回上一页，让用户可以手动返回
        }
      },
      fail: function(err) {
        wx.hideLoading()
        console.log("加载资料详情失败:", err);
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
        // 不返回上一页，让用户可以手动返回
      }
    })
  },
  
  /**
   * 加载资料标签
   */
  loadMaterialTags(materialId) {
    const that = this
    
    app.request({
      url: '/api/material/Mtags/' + materialId,
      method: 'GET',
      success: function(res) {
        if (res.statusCode === 200 && res.data.code === 200) {
          const tags = res.data.data
          const selectedTagIds = tags.map(tag => tag.id)
          
          that.setData({
            selectedTags: tags,
            selectedTagIds: selectedTagIds
          })
        } else {
          wx.showToast({
            title: '加载资料标签失败',
            icon: 'none'
          })
        }
      },
      fail: function() {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
      }
    })
  },

  /**
   * 标题输入事件
   */
  onTitleInput(e) {
    this.setData({
      title: e.detail.value,
      titleLength: e.detail.value.length
    })
    this.checkSubmitStatus()
  },

  /**
   * 描述输入事件
   */
  onDescriptionInput(e) {
    this.setData({
      description: e.detail.value,
      descriptionLength: e.detail.value.length
    })
    this.checkSubmitStatus()
  },

  /**
   * 选择封面
   */
  chooseCover() {
    const that = this
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success(res) {
        // 清理之前上传的封面
        if (that.data.coverInfo.fileUrl) {
          that.deleteFile(that.data.coverInfo.fileUrl)
        }
        
        const tempFilePath = res.tempFilePaths[0]
        const tempFile = res.tempFiles[0]
        
        // 先更新封面信息，显示预览
        that.setData({
          coverInfo: {
            fileName: tempFile.name || '封面.jpg',
            fileUrl: '',
            tempFilePath: tempFilePath,
            fileSize: tempFile.size
          }
        })
        
        // 上传封面到服务器
        that.uploadCover(tempFilePath)
      }
    })
  },

  /**
   * 上传封面
   */
  uploadCover(tempFilePath) {
    const that = this
    wx.showLoading({
      title: '上传封面中...',
      mask: true
    })
    
    wx.uploadFile({
      url: app.globalData.baseUrl + '/api/material/upload',
      filePath: tempFilePath,
      name: 'file',
      header: {
        'Authorization': 'Bearer ' + wx.getStorageSync('token')
      },
      success: function(uploadRes) {
        try {
          const resData = JSON.parse(uploadRes.data)
          if (uploadRes.statusCode === 200 && resData.code === 200) {
            const fileUrl = resData.data
            
            // 更新封面信息，包含服务器返回的URL
            that.setData({
              coverInfo: {
                ...that.data.coverInfo,
                fileUrl: fileUrl
              },
              // 将封面URL添加到已上传列表
              uploadedCovers: [...that.data.uploadedCovers, fileUrl]
            })
            
            wx.hideLoading()
          } else {
            wx.hideLoading()
            wx.showToast({
              title: '封面上传失败',
              icon: 'none'
            })
          }
        } catch (e) {
          wx.hideLoading()
          wx.showToast({
            title: '封面上传失败',
            icon: 'none'
          })
        }
      },
      fail: function() {
        wx.hideLoading()
        wx.showToast({
          title: '封面上传失败',
          icon: 'none'
        })
      }
    })
  },

  /**
   * 预览封面
   */
  previewCover(e) {
    // 阻止事件冒泡，避免触发chooseCover
    if (e && e.stopPropagation) {
      e.stopPropagation()
    }
    wx.previewImage({
      urls: [this.data.coverInfo.tempFilePath]
    })
  },

  /**
   * 删除封面
   */
  deleteCover(e) {
    // 阻止事件冒泡，避免触发chooseCover
    if (e && e.stopPropagation) {
      e.stopPropagation()
    }
    
    // 先删除服务器上的封面文件
    if (this.data.coverInfo.fileUrl) {
      this.deleteFile(this.data.coverInfo.fileUrl)
    }
    
    // 重置本地封面信息
    this.setData({
      coverInfo: {
        fileName: '',
        fileUrl: '',
        tempFilePath: '',
        fileSize: 0
      }
    })
  },

  /**
   * 选择文件
   */
  chooseFile() {
    const that = this
    wx.chooseMessageFile({
      count: 1,
      type: 'file',
      success(res) {
        // 清理之前上传的文件
        if (that.data.fileInfo.filePath) {
          that.deleteFile(that.data.fileInfo.filePath)
        }
        
        const file = res.tempFiles[0]
        const fileName = file.name
        const fileExtension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase()
        
        that.setData({
          fileInfo: {
            fileName: fileName,
            fileType: fileExtension,
            fileSize: file.size,
            fileSizeStr: formatFileSize(file.size),
            filePath: '',
            tempFilePath: file.path
          }
        })
        that.checkSubmitStatus()
      }
    })
  },
  
  /**
   * 删除文件
   * @param {string} fileUrl 文件URL
   */
  deleteFile(fileUrl) {
    // 调用后端API删除文件，将fileUrl作为查询参数传递
    app.request({
      url: '/api/material/delete-file?fileUrl=' + encodeURIComponent(fileUrl),
      method: 'DELETE',
      success: function(res) {
        console.log('文件删除成功:', res)
      },
      fail: function(err) {
        console.error('文件删除失败:', err)
      }
    })
  },

  /**
   * 设置已选择的分类（编辑模式）
   */
  setSelectedCategory() {
    const that = this;
    // 从originalMaterial中获取资料详情，而不是material
    const material = this.data.originalMaterial;
    if (material && material.categoryId) {
      // 查找当前分类及其父分类
      let currentCategory = null;
      let parentCategory = null;
      
      that.data.categories.forEach(category => {
        if (category.id === material.categoryId) {
          currentCategory = category;
        }
      });
      
      if (currentCategory && currentCategory.parentId && currentCategory.parentId !== 0) {
        // 查找父分类
        that.data.parentCategories.forEach(parent => {
          if (parent.id === currentCategory.parentId) {
            parentCategory = parent;
          }
        });
      }
      
      that.setData({
        selectedParentCategory: parentCategory,
        selectedChildCategory: currentCategory,
        currentChildCategories: parentCategory ? parentCategory.children : that.data.parentCategories
      });
      
      // 重新检查是否可以提交
      that.checkSubmitStatus();
    }
  },
  
  /**
   * 显示分类选择模态框
   */
  showCategoryModal() {
    this.setData({
      showCategoryModal: true,
      // 默认选中第一个父分类
      selectedParentCategory: this.data.parentCategories[0] || null,
      currentChildCategories: (this.data.parentCategories[0] && this.data.parentCategories[0].children) || [],
      selectedChildCategory: null
    });
  },
  
  /**
   * 隐藏分类选择模态框
   */
  hideCategoryModal() {
    this.setData({
      showCategoryModal: false
    });
  },
  
  /**
   * 选择父分类
   */
  selectParentCategory(e) {
    const parentCategory = e.currentTarget.dataset.category;
    this.setData({
      selectedParentCategory: parentCategory,
      currentChildCategories: parentCategory.children || [],
      selectedChildCategory: null
    });
  },
  
  /**
   * 选择子分类
   */
  selectChildCategory(e) {
    const childCategory = e.currentTarget.dataset.category;
    const categoryIndex = this.data.categories.findIndex(cat => cat.id === childCategory.id);
    
    this.setData({
      selectedChildCategory: childCategory,
      categoryIndex: categoryIndex,
      showCategoryModal: false
    });
    
    // 检查是否可以提交
    this.checkSubmitStatus();
  },
  
  /**
   * 分类选择事件（兼容原有代码）
   */
  onCategoryChange(e) {
    const categoryIndex = e.detail.value;
    
    this.setData({
      categoryIndex: categoryIndex,
      // 清除选中的子分类，避免冲突
      selectedChildCategory: null
    })
    this.checkSubmitStatus()
  },

  /**
   * 公开状态切换事件
   */
  onPublicChange(e) {
    this.setData({
      isPublic: e.detail.value
    })
  },

  /**
   * 显示标签选择弹窗
   */
  showTagModal() {
    // 初始化选中标签ID数组
    const selectedTagIds = this.data.selectedTags.map(tag => tag.id)
    
    this.setData({
      showTagModalFlag: true,
      selectedTagIds: selectedTagIds,
      // 初始化显示标签数量，最多显示10个
      showMaxTags: 10,
      // 重置为前10个标签
      filteredTags: this.data.tags.slice(0, 10)
    })
  },

  /**
   * 隐藏标签选择弹窗
   */
  hideTagModal() {
    this.setData({
      showTagModalFlag: false,
      searchKeyword: '',
      filteredTags: this.data.tags
    })
  },

  /**
   * 标签搜索事件（带防抖）
   */
  onTagSearch(e) {
    const keyword = e.detail.value
    
    this.setData({
      searchKeyword: keyword
    })
    
    // 清除之前的定时器
    if (this.data.debounceTimer) {
      clearTimeout(this.data.debounceTimer)
    }
    
    // 设置新的定时器，300ms后执行搜索
    const timer = setTimeout(() => {
      if (!keyword) {
        // 当关键词为空时，只显示前10个标签
        this.setData({
          filteredTags: this.data.tags.slice(0, this.data.showMaxTags)
        })
        return
      }
      
      const filtered = this.data.tags.filter(tag => {
        return tag.name.includes(keyword)
      })
      
      this.setData({
        filteredTags: filtered
      })
    }, 300)
    
    this.setData({
      debounceTimer: timer
    })
  },

  /**
   * 选择标签（支持切换选中/取消选中状态）
   */
  selectTag(e) {
    const tag = e.currentTarget.dataset.tag
    let selectedTags = [...this.data.selectedTags]
    let selectedTagIds = [...this.data.selectedTagIds]
    
    // 检查标签是否已选中
    const index = selectedTags.findIndex(t => t.id === tag.id)
    if (index === -1) {
      // 未选中，添加到选中列表
      selectedTags.push(tag)
      selectedTagIds.push(tag.id)
    } else {
      // 已选中，从列表中移除
      selectedTags.splice(index, 1)
      selectedTagIds.splice(selectedTagIds.indexOf(tag.id), 1)
    }
    
    // 立即更新选中状态，确保UI同步
    this.setData({
      selectedTags: selectedTags,
      selectedTagIds: selectedTagIds
    }, () => {
      // 强制刷新UI，确保选中状态正确显示
      this.setData({});
    })
  },

  /**
   * 移除标签
   */
  removeTag(e) {
    const index = e.currentTarget.dataset.index
    let selectedTags = [...this.data.selectedTags]
    const removedTag = selectedTags[index]
    selectedTags.splice(index, 1)
    
    // 更新选中标签ID数组
    let selectedTagIds = [...this.data.selectedTagIds]
    if (removedTag) {
      selectedTagIds.splice(selectedTagIds.indexOf(removedTag.id), 1)
    }
    
    this.setData({
      selectedTags: selectedTags,
      selectedTagIds: selectedTagIds
    })
  },
  
  /**
   * 显示更多标签
   */
  showMoreTags() {
    // 显示所有标签
    this.setData({
      showMaxTags: this.data.tags.length
    })
  },
  
  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload() {
    // 清除定时器
    if (this.data.debounceTimer) {
      clearTimeout(this.data.debounceTimer)
    }
  },

  /**
   * 添加新标签
   */
  addNewTag() {
    const keyword = this.data.searchKeyword.trim()
    if (!keyword) return
    
    const that = this
    app.request({
      url: '/api/tag/add',
      method: 'POST',
      data: {
        name: keyword,
        create_user_id: app.globalData.userId
      },
      success: function(res) {
        if (res.statusCode === 200 && res.data.code === 200) {
          // 重新加载标签列表
          that.loadTags()
          // 重新加载用户标签列表
          that.loadUserTags()
          // 隐藏弹窗
          that.hideTagModal()
        } else {
          wx.showToast({
            title: res.data.msg || '添加标签失败或标签已存在！',
            icon: 'none'
          })
        }
      },
      fail: function() {
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
      }
    })
  },

  /**
   * 检查标签是否已存在
   */
  isTagExists(tagName) {
    return this.data.tags.some(tag => tag.name === tagName)
  },

  /**
   * 检查是否可以提交
   */
  checkSubmitStatus() {
    const { title, categoryIndex, selectedChildCategory, isEditMode, fileInfo, originalMaterial } = this.data
    
    // 检查分类是否已选择，编辑模式下允许使用原始分类
    const isCategorySelected = categoryIndex !== -1 || !!selectedChildCategory || (originalMaterial && originalMaterial.categoryId);
    
    // 编辑模式下：需要分类已选择，如果标题为空但有原始标题，也允许提交
    // 上传模式下：需要标题不为空、分类已选择、且上传了新文件
    let canSubmit = false
    if (isEditMode) {
      // 编辑模式：需要分类已选择或有原始分类，如果标题为空但有原始标题，也允许提交
      const hasTitle = title.trim() !== '' || (originalMaterial && originalMaterial.title);
      canSubmit = hasTitle && isCategorySelected
    } else {
      // 上传模式：需要标题不为空、分类已选择、且上传了新文件
      canSubmit = title.trim() !== '' && isCategorySelected && fileInfo.tempFilePath !== ''
    }
    
    console.log("是否可以提交:", canSubmit);
    
    this.setData({
      canSubmit: canSubmit
    })
  },

  /**
   * 表单提交事件
   */
  onSubmit(e) {
    const that = this
    const { title, description, fileInfo, categories, categoryIndex, isPublic, selectedTags, materialId, isEditMode, selectedChildCategory } = this.data
    
    // 显示加载提示
    wx.showLoading({
      title: isEditMode ? '正在保存...' : '正在上传...',
      mask: true
    })
    
    // 根据是否是编辑模式来决定后续操作
    if (isEditMode) {
      // 编辑模式：先检查是否需要上传新文件
      
      // 处理URL，移除baseUrl前缀，只存储相对路径到数据库
      const processUrl = (url) => {
        if (url && url.startsWith(app.globalData.baseUrl)) {
          return url.replace(app.globalData.baseUrl, '');
        }
        return url;
      };
      
      // 获取选中的分类ID
      let categoryId = categories[categoryIndex] ? categories[categoryIndex].id : null;
      if (selectedChildCategory) {
        categoryId = selectedChildCategory.id;
      }
      
      // 从原始material对象中获取默认值，确保未修改的字段不会被清空
      const originalMaterial = that.data.originalMaterial || {};
      
      // 如果用户选择了新文件，先上传文件
      if (that.data.fileInfo.tempFilePath) {
        // 上传新文件
        wx.uploadFile({
          url: app.globalData.baseUrl + '/api/material/upload',
          filePath: fileInfo.tempFilePath,
          name: 'file',
          header: {
            'Authorization': 'Bearer ' + wx.getStorageSync('token')
          },
          success: function(uploadRes) {
            try {
              const resData = JSON.parse(uploadRes.data)
              if (uploadRes.statusCode === 200 && resData.code === 200) {
                const fileUrl = resData.data
                
                // 更新fileInfo.filePath，以便下次上传时能检测到并清理
                that.setData({
                  fileInfo: {
                    ...that.data.fileInfo,
                    filePath: fileUrl
                  }
                })
                
                // 上传成功后检查是否可以提交
                that.checkSubmitStatus();
                
                // 处理封面字段，确保使用正确的值
                let cover = that.data.coverInfo.fileUrl;
                
                // 确保封面信息正确，优先使用当前coverInfo.fileUrl，否则使用原始封面信息
                if (!cover && originalMaterial) {
                  cover = originalMaterial.cover;
                }
                
                // 确保封面值不为空
                cover = cover || '';
                
                // 确保描述值不为空
                const desc = description || originalMaterial.description || '';
                
                const material = {
                  id: materialId,
                  title: title || originalMaterial.title || '',
                  description: desc,
                  fileUrl: processUrl(fileUrl),
                  fileType: that.data.fileInfo.fileType || originalMaterial.fileType || '',
                  fileSize: that.data.fileInfo.fileSize || originalMaterial.fileSize || 0,
                  cover: processUrl(cover),
                  categoryId: categoryId || originalMaterial.categoryId,
                  isPublic: isPublic ? 1 : (originalMaterial.isPublic || 0)
                }
                
                // 调用更新接口
                that.updateMaterial(material, materialId, selectedTags);
              } else {
                wx.hideLoading()
                wx.showToast({
                  title: '文件上传失败',
                  icon: 'none'
                })
              }
            } catch (e) {
              wx.hideLoading()
              wx.showToast({
                title: '文件上传失败',
                icon: 'none'
              })
            }
          },
          fail: function() {
            wx.hideLoading()
            wx.showToast({
              title: '文件上传失败',
              icon: 'none'
            })
          }
        })
      } else {
        // 用户没有选择新文件，使用原始文件信息或当前信息
        // 处理文件相关字段，确保使用正确的值
        let fileUrl = that.data.fileInfo.filePath || originalMaterial.fileUrl || '';
        let fileType = that.data.fileInfo.fileType || originalMaterial.fileType || '';
        let fileSize = that.data.fileInfo.fileSize || originalMaterial.fileSize || 0;
        
        // 处理封面字段，确保使用正确的值
        let cover = that.data.coverInfo.fileUrl;
        
        // 确保封面信息正确，优先使用当前coverInfo.fileUrl，否则使用原始封面信息
        if (!cover && originalMaterial) {
          cover = originalMaterial.cover;
        }
        
        // 确保封面值不为空
        cover = cover || '';
        
        // 确保描述值不为空
        const desc = description || originalMaterial.description || '';
        
        // 确保标题值不为空
        const materialTitle = title || originalMaterial.title || '';
        
        const material = {
          id: materialId,
          title: materialTitle,
          description: desc,
          fileUrl: processUrl(fileUrl),
          fileType: fileType,
          fileSize: fileSize,
          cover: processUrl(cover),
          categoryId: categoryId || originalMaterial.categoryId,
          isPublic: isPublic ? 1 : (originalMaterial.isPublic || 0)
        }
        
        // 调用更新接口
        that.updateMaterial(material, materialId, selectedTags);
      }
    } else {
      // 上传模式：原有的上传逻辑
      // 1. 先上传文件
      wx.uploadFile({
        url: app.globalData.baseUrl + '/api/material/upload',
        filePath: fileInfo.tempFilePath,
        name: 'file',
        header: {
          'Authorization': 'Bearer ' + wx.getStorageSync('token')
        },
        success: function(uploadRes) {
          try {
            const resData = JSON.parse(uploadRes.data)
            if (uploadRes.statusCode === 200 && resData.code === 200) {
              const fileUrl = resData.data
              
              // 更新fileInfo.filePath，以便下次上传时能检测到并清理
              that.setData({
                fileInfo: {
                  ...that.data.fileInfo,
                  filePath: fileUrl
                }
              })
              
              // 2. 上传成功后，保存资料信息
              
              // 获取选中的分类ID
              let categoryId = categories[categoryIndex] ? categories[categoryIndex].id : null;
              if (selectedChildCategory) {
                categoryId = selectedChildCategory.id;
              }
              
              const material = {
                title: title,
                description: description,
                fileUrl: fileUrl,
                fileType: fileInfo.fileType,
                fileSize: fileInfo.fileSize,
                cover: that.data.coverInfo.fileUrl || '',
                uploaderId: app.globalData.userId,
                categoryId: categoryId,
                isPublic: isPublic ? 1 : 0
              }
              
              app.request({
                url: '/api/material',
                method: 'POST',
                data: material,
                success: function(res) {
                  if (res.statusCode === 200 && res.data.code === 200) {
                    const materialId = res.data.data.id
                    
                    // 3. 如果有标签，关联标签
                      if (selectedTags.length > 0) {
                        const tagIds = selectedTags.map(tag => tag.id)
                        
                        app.request({
                          url: '/api/material/Mtags',
                          method: 'POST',
                          data: {
                            materialId: materialId,
                            tagId: tagIds
                          },
                          success: function() {
                            wx.hideLoading()
                            wx.showToast({
                              title: '上传成功',
                              icon: 'success'
                            })
                            // 上传成功后重置表单，允许用户继续上传
                            setTimeout(() => {
                              that.setData({
                                uploadedFiles: [],
                                uploadedCovers: []
                              })
                              that.onReset()
                            }, 1500)
                          },
                          fail: function() {
                            wx.hideLoading()
                            wx.showToast({
                              title: '上传成功，但标签关联失败',
                              icon: 'none'
                            })
                            // 上传成功后重置表单，允许用户继续上传
                            setTimeout(() => {
                              that.onReset()
                            }, 1500)
                          }
                        })
                      } else {
                        // 没有标签，直接重置表单
                        wx.hideLoading()
                        wx.showToast({
                          title: '上传成功',
                          icon: 'success'
                        })
                        // 上传成功后重置表单，允许用户继续上传
                        setTimeout(() => {
                          that.onReset()
                        }, 1500)
                      }
                  } else {
                    wx.hideLoading()
                    wx.showToast({
                      title: '保存资料失败',
                      icon: 'none'
                    })
                  }
                },
                fail: function() {
                  wx.hideLoading()
                  wx.showToast({
                    title: '网络错误',
                    icon: 'none'
                  })
                }
              })
            } else {
              wx.hideLoading()
              wx.showToast({
                title: '文件上传失败',
                icon: 'none'
              })
            }
          } catch (e) {
            wx.hideLoading()
            wx.showToast({
              title: '文件上传失败',
              icon: 'none'
            })
          }
        },
        fail: function() {
          wx.hideLoading()
          wx.showToast({
            title: '文件上传失败',
            icon: 'none'
          })
        }
      })
    }
  },

  /**
   * 更新资料信息和标签关联
   * @param {object} material 资料对象
   * @param {number} materialId 资料ID
   * @param {array} selectedTags 选中的标签数组
   */
  updateMaterial(material, materialId, selectedTags) {
    const that = this;
    
    // 调用更新接口
    app.request({
      url: '/api/material/update',
      method: 'PUT',
      data: material,
      success: function(res) {
        if (res.statusCode === 200 && res.data.code === 200) {
          // 资料信息更新成功后，更新标签关联
          const tagIds = selectedTags.map(tag => tag.id);
          
          app.request({
            url: '/api/material/UpdateMtags',
            method: 'PUT',
            data: {
              materialId: materialId,
              tagId: tagIds
            },
            success: function(tagRes) {
              wx.hideLoading()
              if (tagRes.statusCode === 200 && tagRes.data.code === 200) {
                wx.showToast({
                  title: '保存成功',
                  icon: 'success'
                })
              } else {
                wx.showToast({
                  title: '资料保存成功，标签更新失败',
                  icon: 'none'
                })
              }
              // 保存成功后重置表单并返回我的上传页面
              setTimeout(() => {
                // 调用重置表单方法，清空所有表单数据和状态
                that.onReset();
                wx.navigateTo({
                  url: '/pages/myupload/myupload'
                })
              }, 1500)
            },
            fail: function() {
              wx.hideLoading()
              // 资料更新成功，但标签更新失败，也显示成功，因为主体资料已经更新
              wx.showToast({
                title: '资料保存成功，标签更新失败',
                icon: 'none'
              })
              // 保存成功后重置表单并返回我的上传页面
              setTimeout(() => {
                // 调用重置表单方法，清空所有表单数据和状态
                that.onReset();
                wx.navigateTo({
                  url: '/pages/myupload/myupload'
                })
              }, 1500)
            }
          })
        } else {
          wx.hideLoading()
          wx.showToast({
            title: '保存失败',
            icon: 'none'
          })
        }
      },
      fail: function() {
        wx.hideLoading()
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
      }
    })
  },
  
  /**
   * 表单重置事件
   */
  onReset() {
    this.setData({
      title: '',
      titleLength: 0,
      description: '',
      descriptionLength: 0,
      coverInfo: {
        fileName: '',
        fileUrl: '',
        tempFilePath: '',
        fileSize: 0
      },
      fileInfo: {
        fileName: '',
        fileType: '',
        fileSize: 0,
        fileSizeStr: '',
        filePath: '',
        tempFilePath: ''
      },
      categoryIndex: -1,
      isPublic: false,
      selectedTags: [],
      canSubmit: false,
      // 重置编辑模式相关状态
      materialId: null,
      isEditMode: false,
      // 重置原始material对象
      originalMaterial: null
    })
  }
})