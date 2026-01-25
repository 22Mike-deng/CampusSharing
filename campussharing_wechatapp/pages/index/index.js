// 获取应用实例和API工具
const app = getApp();
const api = require('../../utils/api');

Page({

  /**
   * 页面的初始数据
   */
  data: {
    hotMaterials: [], // 热门资料列表
    categories: [], // 分类列表
    subcategories: {}, // 子分类列表，按父分类ID分组
    currentCategory: null, // 当前选中的分类
    currentSubcategory: null, // 当前选中的子分类
    latestMaterials: [], // 最新上传资料列表
    hasMore: true, // 是否还有更多资料
    loading: false, // 是否正在加载中，防止并发请求
    page: 1, // 当前页码
    pageSize: 10, // 每页数量
    searchValue: '', // 搜索关键词
    showLoading: true, // 全局加载状态
    hotMaterialsLoading: true, // 热门资料加载状态
    categoriesLoading: true, // 分类列表加载状态
    latestMaterialsLoading: true // 最新资料加载状态
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad: function (options) {
    // 初始化同步加载标志，防止重复请求
    this.isLoading = false;
    
    // 检查登录状态
    if (!app.checkLoginStatus()) {
      return;
    }
    
    // 加载热门资料
    this.loadHotMaterials();
    // 加载分类列表
    this.loadCategories();
    // 加载最新资料（默认显示前10条）
    this.loadLatestMaterials(true);
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow: function() {
    // 页面显示时检查登录状态
    if (!app.checkLoginStatus()) {
      return;
    }
  },

  /**
   * 加载热门资料
   */
  loadHotMaterials: function() {
    const self = this;
    
    api.getHotMaterials()
      .then(data => {
        if (data && data.code === 200 && data.data) {
          // 处理资料封面路径，添加后端基础地址
          const materials = data.data.map(item => {
            if (item.cover && !item.cover.startsWith('http')) {
              item.cover = app.globalData.baseUrl + item.cover;
            }
            return item;
          });
          
          self.setData({
            hotMaterials: materials,
            hotMaterialsLoading: false
          });
        } else {
          console.error('获取热门资料失败：', data);
          wx.showToast({
            title: '获取热门资料失败',
            icon: 'none'
          });
          self.setData({
            hotMaterialsLoading: false
          });
        }
      })
      .catch(err => {
        console.error('获取热门资料异常：', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
        self.setData({
          hotMaterialsLoading: false
        });
      })
      .finally(() => {
        // 检查是否所有初始数据都已加载完成
        self.checkAllDataLoaded();
      });
  },

  /**
   * 加载分类列表
   */
  loadCategories: function() {
    const self = this;
    
    api.getCategoryList()
      .then(data => {
        if (data && data.code === 200 && data.data) {
          // 处理分类数据，构建父子级关系
          const categories = [];
          const subcategories = {};
          
          data.data.forEach(item => {
            if (item.parentId === 0) {
              // 顶级分类
              categories.push(item);
            } else {
              // 子分类
              if (!subcategories[item.parentId]) {
                subcategories[item.parentId] = [];
              }
              subcategories[item.parentId].push(item);
            }
          });
          
          // 将子分类关联到父分类
          categories.forEach(category => {
            if (subcategories[category.id]) {
              category.children = subcategories[category.id];
            }
          });
          
          self.setData({
            categories: categories,
            subcategories: subcategories,
            categoriesLoading: false
          });
        } else {
          console.error('获取分类列表失败：', data);
          wx.showToast({
            title: '获取分类列表失败',
            icon: 'none'
          });
          self.setData({
            categoriesLoading: false
          });
        }
      })
      .catch(err => {
        console.error('获取分类列表异常：', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
        self.setData({
          categoriesLoading: false
        });
      })
      .finally(() => {
        // 检查是否所有初始数据都已加载完成
        self.checkAllDataLoaded();
      });
  },

  /**
   * 加载最新资料
   */
  loadLatestMaterials: function(refresh) {
    // 处理默认参数
    refresh = refresh || false;
    const self = this;
    
    // 如果正在加载中，直接返回，防止并发请求
    if ((self.data.loading || self.isLoading) && !refresh) {
      return;
    }
    
    // 设置同步加载状态为true
    self.isLoading = true;
    
    // 设置加载状态为true
    self.setData({
      loading: true
    });
    
    // 如果是刷新，重置页码
    if (refresh) {
      self.setData({
        page: 1,
        hasMore: true
      });
    }
    
    // 如果有选中的分类，加载分类下的资料
    if (self.data.currentCategory) {
      // 如果点击的是"全部"，需要加载父类及其子类的所有资料
      if (!self.data.currentSubcategory && self.data.currentCategory.children && self.data.currentCategory.children.length > 0) {
        self.loadCategoryAndChildrenMaterials(refresh);
        return;
      }
      
      const categoryId = self.data.currentSubcategory ? 
        self.data.currentSubcategory.id : 
        self.data.currentCategory.id;
      
      api.getMaterialsByCategoryId(categoryId, self.data.page, self.data.pageSize)
        .then(data => {
          let materials = [];
          if (data && data.code === 200 && data.data) {
            // 处理资料封面路径，添加后端基础地址
            materials = data.data.map(item => {
              if (item.cover && !item.cover.startsWith('http')) {
                item.cover = app.globalData.baseUrl + item.cover;
              }
              return item;
            });
            
            if (refresh) {
              // 刷新时直接替换数据，无需去重
              self.setData({
                latestMaterials: materials,
                hasMore: materials.length === self.data.pageSize, // 只有当返回的数据等于pageSize时，才可能有更多数据
                page: 2 // 刷新后页码设为2，准备加载下一页
              });
            } else {
              // 追加数据时去重，避免重复
              const existingIds = {};
              self.data.latestMaterials.forEach(function(item) {
                existingIds[item.id] = true;
              });
              const newMaterials = [];
              materials.forEach(function(item) {
                if (!existingIds[item.id]) {
                  newMaterials.push(item);
                }
              });
              
              self.setData({
                latestMaterials: self.data.latestMaterials.concat(newMaterials),
                hasMore: materials.length === self.data.pageSize, // 只有当返回的数据等于pageSize时，才可能有更多数据
                page: self.data.page + 1 // 页码+1，准备加载下一页
              });
            }
          } else {
            // 如果返回的数据为空或失败，设置hasMore为false
            if (!refresh) {
              self.setData({
                hasMore: false
              });
            }
            console.error('获取分类资料失败：', data);
            wx.showToast({
              title: '获取资料失败',
              icon: 'none'
            });
          }
        })
        .catch(err => {
          console.error('获取分类资料异常：', err);
          wx.showToast({
            title: '网络错误，请重试',
            icon: 'none'
          });
        })
        .finally(() => {
            // 无论成功失败，重置加载状态
            self.isLoading = false;
            self.setData({
              loading: false,
              latestMaterialsLoading: false
            });
            // 检查是否所有初始数据都已加载完成
            self.checkAllDataLoaded();
          });
    } else {
      // 没有选中分类时，加载最新上传的资料
      api.getLatestMaterials(self.data.page, self.data.pageSize)
        .then(data => {
          let materials = [];
          if (data && data.code === 200 && data.data) {
            // 处理资料封面路径，添加后端基础地址
            materials = data.data.map(item => {
              if (item.cover && !item.cover.startsWith('http')) {
                item.cover = app.globalData.baseUrl + item.cover;
              }
              return item;
            });
            
            if (refresh) {
              // 刷新时直接替换数据，无需去重
              self.setData({
                latestMaterials: materials,
                hasMore: materials.length === self.data.pageSize, // 只有当返回的数据等于pageSize时，才可能有更多数据
                page: 2 // 刷新后页码设为2，准备加载下一页
              });
            } else {
              // 追加数据时去重，避免重复
              const existingIds = {};
              self.data.latestMaterials.forEach(function(item) {
                existingIds[item.id] = true;
              });
              const newMaterials = [];
              materials.forEach(function(item) {
                if (!existingIds[item.id]) {
                  newMaterials.push(item);
                }
              });
              
              self.setData({
                latestMaterials: self.data.latestMaterials.concat(newMaterials),
                hasMore: materials.length === self.data.pageSize, // 只有当返回的数据等于pageSize时，才可能有更多数据
                page: self.data.page + 1 // 页码+1，准备加载下一页
              });
            }
          } else {
            // 如果返回的数据为空或失败，设置hasMore为false
            if (!refresh) {
              self.setData({
                hasMore: false
              });
            }
            console.error('获取最新资料失败：', data);
            wx.showToast({
              title: '获取资料失败',
              icon: 'none'
            });
          }
        })
        .catch(err => {
          console.error('获取最新资料异常：', err);
          wx.showToast({
            title: '网络错误，请重试',
            icon: 'none'
          });
        })
        .finally(() => {
          // 无论成功失败，重置加载状态
          self.isLoading = false;
          self.setData({
            loading: false,
            latestMaterialsLoading: false
          });
          // 检查是否所有初始数据都已加载完成
          self.checkAllDataLoaded();
        });
  }},

  /**
   * 检查是否所有初始数据都已加载完成
   */
  checkAllDataLoaded: function() {
    const self = this;
    // 如果所有初始数据都已加载完成，隐藏全局加载动画
    if (!self.data.hotMaterialsLoading && !self.data.categoriesLoading && !self.data.latestMaterialsLoading) {
      self.setData({
        showLoading: false
      });
    }
  },

  /**
   * 加载父类及其子类的所有资料
   */
  loadCategoryAndChildrenMaterials: function(refresh) {
    // 处理默认参数
    refresh = refresh || false;
    const self = this;
    
    // 如果正在加载中，直接返回，防止并发请求
    if ((self.data.loading || self.isLoading) && !refresh) {
      return;
    }
    
    // 设置同步加载状态为true
    self.isLoading = true;
    
    // 设置加载状态为true
    self.setData({
      loading: true
    });
    
    const currentCategory = self.data.currentCategory;
    
    // 获取父类及其所有子分类的ID
    const categoryIds = [currentCategory.id];
    if (currentCategory.children && currentCategory.children.length > 0) {
      currentCategory.children.forEach(child => {
        categoryIds.push(child.id);
      });
    }
    
    // 并行请求所有分类的资料
    const promises = categoryIds.map(categoryId => {
      return api.getMaterialsByCategoryId(categoryId, self.data.page, self.data.pageSize);
    });
    
    Promise.all(promises)
      .then(results => {
        let allMaterials = [];
        
        // 合并所有分类的资料，并使用对象去重
        const materialMap = {};
        
        results.forEach(function(result) {
          if (result && result.code === 200 && result.data) {
            const materials = result.data.map(function(item) {
              if (item.cover && !item.cover.startsWith('http')) {
                item.cover = app.globalData.baseUrl + item.cover;
              }
              return item;
            });
            
            // 使用对象根据id去重，保留最新的（后面的覆盖前面的）
            materials.forEach(function(material) {
              materialMap[material.id] = material;
            });
          }
        });
        
        // 将对象转换为数组
        for (const key in materialMap) {
          if (materialMap.hasOwnProperty(key)) {
            allMaterials.push(materialMap[key]);
          }
        }
        
        // 根据上传时间排序（最新的在前）
        allMaterials.sort(function(a, b) {
          return new Date(b.uploadTime) - new Date(a.uploadTime);
        });
        
        // 如果是刷新，直接替换数据
        if (refresh) {
          self.setData({
            latestMaterials: allMaterials,
            hasMore: allMaterials.length === self.data.pageSize, // 只有当返回的数据等于pageSize时，才可能有更多数据
            page: 2 // 刷新后页码设为2，准备加载下一页
          });
        } else {
          // 否则追加数据
          self.setData({
            latestMaterials: self.data.latestMaterials.concat(allMaterials),
            hasMore: allMaterials.length === self.data.pageSize, // 只有当返回的数据等于pageSize时，才可能有更多数据
            page: self.data.page + 1 // 页码+1，准备加载下一页
          });
        }
      })
      .catch(err => {
        console.error('获取分类及子分类资料异常：', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
        
        // 如果请求失败，设置hasMore为false，防止无限重试
        self.setData({
          hasMore: false
        });
      })
      .finally(() => {
          // 无论成功失败，重置加载状态
          self.isLoading = false;
          self.setData({
            loading: false,
            latestMaterialsLoading: false
          });
          // 检查是否所有初始数据都已加载完成
          self.checkAllDataLoaded();
        });
  },

  /**
   * 分类选择事件
   */
  onCategorySelect: function(e) {
    const category = e.currentTarget.dataset.category;
    
    // 更新当前选中的分类
    this.setData({
      currentCategory: category,
      currentSubcategory: null // 重置子分类选择
    });
    
    // 加载对应分类的资料
    this.loadLatestMaterials(true);
    
    // 显示选中的分类名称
    wx.showToast({
      title: `已选择：${category.name}`,
      icon: 'none'
    });
  },

  /**
   * 子分类选择事件
   */
  onSubcategorySelect: function(e) {
    const category = e.currentTarget.dataset.category;
    const subcategory = e.currentTarget.dataset.subcategory;
    
    // 更新当前选中的分类（用于加载资料）
    this.setData({
      currentCategory: category,
      currentSubcategory: subcategory
    });
    
    // 加载对应分类的资料
    this.loadLatestMaterials(true);
    
    // 显示选中的分类名称
    const categoryName = subcategory ? subcategory.name : `${category.name}（全部）`;
    wx.showToast({
      title: `已选择：${categoryName}`,
      icon: 'none'
    });
  },

  /**
   * 搜索输入事件
   */
  onSearchInput: function(e) {
    this.setData({
      searchValue: e.detail.value
    });
  },

  /**
   * 搜索事件
   */
  onSearch: function() {
    const searchValue = this.data.searchValue.trim();
    if (!searchValue) {
      wx.showToast({
        title: '请输入搜索关键词',
        icon: 'none'
      });
      return;
    }
    
    // 跳转到搜索结果页
    wx.navigateTo({
      url: `/pages/search/search?keyword=${encodeURIComponent(searchValue)}`
    });
  },

  /**
   * 加载更多资料
   */
  loadMore: function() {
    // 如果正在加载中或者没有更多数据，直接返回
    if (this.data.loading || this.isLoading || !this.data.hasMore) return;
    
    // 如果当前选择的是"全部"，则调用加载父类及其子类资料的方法
    if (this.data.currentCategory && !this.data.currentSubcategory && 
        this.data.currentCategory.children && this.data.currentCategory.children.length > 0) {
      this.loadCategoryAndChildrenMaterials(false);
    } else {
      this.loadLatestMaterials(false);
    }
  },

  /**
   * 点击资料卡片事件
   */
  onMaterialClick: function(e) {
    const material = e.currentTarget.dataset.material;
    if (material && material.id) {
      // 跳转到资料详情页
      wx.navigateTo({
        url: `/pages/detail/detail?id=${material.id}`
      });
      // 增加浏览量
      api.incrementViewCount(material.id);
    }
  },

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady: function () {
    
  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow: function () {
    
  },

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide: function () {
    
  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload: function () {
    
  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh: function () {
    // 下拉刷新时重置选择状态和数据
    this.setData({
      currentCategory: null,
      currentSubcategory: null,
      latestMaterials: [], // 清空最新资料列表
      page: 1,
      hasMore: true,
      loading: false
    });
    
    // 重置同步加载标志
    this.isLoading = false;
    
    // 使用setTimeout确保UI更新后再加载数据
    setTimeout(() => {
      // 重新加载数据
      this.loadHotMaterials();
      this.loadCategories();
      this.loadLatestMaterials(true); // 刷新最新资料
      wx.stopPullDownRefresh();
    }, 100);
  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom: function () {
    // 加载更多资料
    this.loadMore();
  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage: function () {
    
  }
})