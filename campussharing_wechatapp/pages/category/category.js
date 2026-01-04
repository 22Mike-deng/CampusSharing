const app = getApp();
const api = require('../../utils/api');

Page({
  /**
   * 页面的初始数据
   */
  data: {
    // 分类列表数据
    categoryList: [],
    materials: [],       // 资料列表数据
    page: 1,             // 当前页码
    pageSize: 10,        // 每页数量
    hasMore: true,       // 是否还有更多数据
    isLoading: false,    // 加载锁（避免重复请求）
    isHotActive: true,   // 热门分类是否选中
    searchValue: ''      // 搜索关键词
  },

  /**
     * 生命周期函数--监听页面加载
     */
  onLoad(options) {
    const self = this;
    // 初始化分页参数
    self.setData({
      page: 1,
      pageSize: 10,
      hasMore: true,
      materials: [],
      categoryList: [],
      isHotActive: true // 默认选中热门分类
    });
    // 加载分类 + 默认热门资料
    self.loadCategories();
    self.loadHotMaterials();
  },
  /**
   * 加载分类列表
   */
  // category.js 中修改 loadCategories 方法
  loadCategories() {
    const self = this;
    api.getCategoryList().then(data => {
      if (data && data.code === 200 && data.data) {
        const rawList = data.data.map(item => ({
          ...item,
          id: String(item.id),
          parentId: String(item.parentId),
          isActive: false,
          isExpanded: false
        }));
  
        const categories = [];
        const subcategories = {};
        // 拆分父/子分类
        rawList.forEach(item => {
          if (item.parentId === '0') {
            categories.push({ ...item, children: [] });
          } else {
            if (!subcategories[item.parentId]) subcategories[item.parentId] = [];
            subcategories[item.parentId].push(item);
          }
        });
        // 关联子分类到父分类
        categories.forEach(category => {
          category.children = subcategories[category.id] || [];
        });
  
        self.setData({ categoryList: categories });
      } else {
        wx.showToast({ title: '获取分类失败', icon: 'none' });
      }
    }).catch(err => {
      console.error('加载分类失败：', err);
      wx.showToast({ title: '网络错误', icon: 'none' });
    });
  },

  /**
   * 点击父级分类事件
   */
  handleParentClick(e) {
    const { parentId } = e.currentTarget.dataset;
    const parentIdStr = String(parentId || '');
    if (!parentIdStr) return;
  
    // 1. 重置分类选中态 + 切换折叠
    const newCategoryList = this.data.categoryList.map(item => {
      const newItem = { ...item, isActive: false };
      if (newItem.children) {
        newItem.children = newItem.children.map(child => ({ ...child, isActive: false }));
      }
      if (newItem.id === parentIdStr) {
        newItem.isExpanded = !newItem.isExpanded;
        newItem.isActive = true;
      } else {
        newItem.isExpanded = false;
      }
      return newItem;
    });
    
    // 取消热门分类选中
    this.setData({ 
      categoryList: newCategoryList,
      isHotActive: false
    });
  
    // 2. 核心：加载父+子分类资料
    this.loadParentAndChildrenMaterials(parentIdStr, true);
  },

  /**
   * 点击热门分类事件
   */
  handleHotClick() {
    // 1. 设置热门分类为选中状态，取消所有普通分类选中
    const newCategoryList = this.data.categoryList.map(item => {
      const newItem = { ...item, isActive: false };
      if (newItem.children) {
        newItem.children = newItem.children.map(child => ({ ...child, isActive: false }));
      }
      newItem.isExpanded = false;
      return newItem;
    });
    
    this.setData({
      categoryList: newCategoryList,
      isHotActive: true
    });
    
    // 2. 加载热门资料
    this.loadHotMaterials();
  },
  
  /**
   * 加载热门资料
   */
  loadHotMaterials() {
    const self = this;
    if (self.data.isLoading) return;
    
    self.setData({ 
      isLoading: true,
      hasMore: false // 热门资料只有一页
    });
    
    api.getHotMaterials().then(data => {
      if (data && data.code === 200 && data.data) {
        // 处理资料封面路径
        const materials = data.data.map(item => {
          if (item.cover && !item.cover.startsWith('http')) {
            item.cover = app.globalData.baseUrl + item.cover;
          }
          return item;
        });
        
        self.setData({
          materials: materials,
          isLoading: false
        });
      } else {
        console.error('获取热门资料失败：', data);
        wx.showToast({ title: '获取热门资料失败', icon: 'none' });
        self.setData({ isLoading: false });
      }
    }).catch(err => {
      console.error('获取热门资料异常：', err);
      wx.showToast({ title: '网络错误，请重试', icon: 'none' });
      self.setData({ isLoading: false });
    });
  },
  
  /**
   * 点击子级分类事件
   */
  handleChildClick(e) {
    const { parentId, childId } = e.currentTarget.dataset;
    const parentIdStr = String(parentId || '');
    const childIdStr = String(childId || '');
    if (!parentIdStr || !childIdStr) return;
  
    // 1. 重置选中态 + 标记当前子分类
    const newCategoryList = this.data.categoryList.map(parent => {
      const newParent = { ...parent, isActive: parent.id === parentIdStr };
      if (newParent.children) {
        newParent.children = newParent.children.map(child => ({
          ...child,
          isActive: child.id === childIdStr
        }));
      }
      newParent.isExpanded = newParent.id === parentIdStr;
      return newParent;
    });
    
    // 取消热门分类选中
    this.setData({ 
      categoryList: newCategoryList,
      isHotActive: false
    });
  
    // 2. 加载单个子分类资料
    this.loadSingleCategoryMaterials(childIdStr, true);
  },

  // 添加加载资料的方法
  loadMaterialsByCategoryId(categoryId, refresh = false) {
    if (refresh) {
      this.setData({
        page: 1,
        hasMore: true
      });
    }
    
    api.getMaterialsByCategoryId(categoryId, this.data.page, this.data.pageSize)
      .then(data => {
        if (data && data.code === 200 && data.data) {
          // 处理资料封面路径
          const materials = data.data.map(item => {
            if (item.cover && !item.cover.startsWith('http')) {
              item.cover = app.globalData.baseUrl + item.cover;
            }
            return item;
          });
          
          // 刷新或追加数据
          this.setData({
            materials: refresh ? materials : [...this.data.materials, ...materials],
            hasMore: materials.length >= this.data.pageSize
          });
        } else {
          console.error('获取分类资料失败：', data);
          wx.showToast({ title: '获取资料失败', icon: 'none' });
        }
      })
      .catch(err => {
        console.error('获取分类资料异常：', err);
        wx.showToast({ title: '网络错误，请重试', icon: 'none' });
      });
  },

  // 核心：加载父分类 + 所有子分类的资料
  loadParentAndChildrenMaterials(parentId, refresh = false) {
    const self = this;
    // 加载中/无更多，直接拦截
    if (self.data.isLoading || (!refresh && !self.data.hasMore)) return;

    // 1. 刷新时重置状态（对齐 index.js）
    if (refresh) {
      self.setData({
        page: 1,
        hasMore: true,
        materials: [],
        isLoading: true
      });
    } else {
      self.setData({ isLoading: true });
    }

    // 2. 找到当前父分类及所有子分类ID
    const parentCategory = self.data.categoryList.find(item => String(item.id) === String(parentId));
    if (!parentCategory) {
      self.setData({ isLoading: false });
      wx.showToast({ title: '分类不存在', icon: 'none' });
      return;
    }
    // 父ID + 所有子ID 组成待请求列表
    const categoryIds = [parentId];
    if (parentCategory.children && parentCategory.children.length > 0) {
      parentCategory.children.forEach(child => {
        categoryIds.push(child.id);
      });
    }

    // 3. 循环请求每个分类的资料（复用 index.js 的单个分类接口）
    const requestList = categoryIds.map(categoryId => {
      return api.getMaterialsByCategoryId(
        categoryId,
        self.data.page,
        self.data.pageSize
      ).then(res => {
        // 兼容 index.js 的返回格式
        return res.code === 200 ? res.data || [] : [];
      }).catch(() => []); // 单个分类请求失败，返回空数组不影响整体
    });

    // 4. 合并所有分类的资料（对齐 index.js 数据处理）
    Promise.all(requestList).then(allData => {
      // 扁平化数组 + 去重（避免不同分类下重复资料）
      // 确保 allData 是数组，避免 concat 出错
      if (!Array.isArray(allData)) {
        console.error('allData 格式异常:', allData);
        this.setData({ isLoading: false });
        return;
      }

      let mergeMaterials = [].concat(...allData);
      // 强制转为数组（防止 concat 后非数组）
      if (!Array.isArray(mergeMaterials)) {
        mergeMaterials = [];
      }
      // 确保 mergeMaterials 是数组后再执行 map
      const formatMaterials = mergeMaterials.map(item => {
        // 处理可能的 undefined 项
        if (!item) return null;
        return {
          ...item,
          cover: item.cover && !item.cover.startsWith('http') 
            ? app.globalData.baseUrl + item.cover 
            : item.cover,
          createTime: item.createTime || item.uploadTime || '',
          viewCount: item.viewCount || 0
        };
      }).filter(Boolean); // 过滤 null 项

      // 5. 更新页面数据（对齐 index.js 分页逻辑）
      this.setData({
        materials: refresh ? formatMaterials : [...this.data.materials, ...formatMaterials],
        hasMore: formatMaterials.length >= this.data.pageSize,
        page: this.data.page + 1,
        isLoading: false
      });
      
      // 在处理完数据后添加打印
      console.log("格式化后的资料数据：", formatMaterials);
    }).catch(err => {
      console.error('加载资料失败：', err);
      self.setData({ isLoading: false });
      wx.showToast({ title: '加载失败', icon: 'none' });
    });
  },


  // 保留：加载单个分类（子分类）的资料
  loadSingleCategoryMaterials(categoryId, refresh = false) {
    const self = this;
    if (self.data.isLoading) return;

    if (refresh) {
      self.setData({
        page: 1,
        hasMore: true,
        materials: [],
        isLoading: true
      });
    } else {
      self.setData({ isLoading: true });
    }

    // 直接复用 index.js 的单个分类请求逻辑
    api.getMaterialsByCategoryId(
      categoryId,
      self.data.page,
      self.data.pageSize
    ).then(res => {
      if (res.code === 200 && res.data) {
        const formatMaterials = res.data.map(item => ({
          ...item,
          cover: item.cover && !item.cover.startsWith('http') 
            ? app.globalData.baseUrl + item.cover 
            : item.cover
        }));
        self.setData({
          materials: refresh 
            ? formatMaterials 
            : [...self.data.materials, ...formatMaterials],
          hasMore: formatMaterials.length >= self.data.pageSize,
          page: self.data.page + 1
        });
        
        // 在处理完数据后添加打印
        console.log("格式化后的资料数据：", formatMaterials);
      } else {
        self.setData({ hasMore: false });
      }
      self.setData({ isLoading: false });
    }).catch(err => {
      console.error('加载子分类资料失败：', err);
      self.setData({ isLoading: false });
      wx.showToast({ title: '加载失败', icon: 'none' });
    });
  },

// 添加加载更多方法
  loadMore() {
    // 如果是热门分类，不需要加载更多
    if (this.data.isHotActive || !this.data.hasMore) return;

    this.setData({ page: this.data.page + 1 });

    // 查找当前选中的分类
    let currentParentId = null;
    let currentChildId = null;

    for (const parent of this.data.categoryList) {
      if (parent.isActive) {
        currentParentId = parent.id;
        for (const child of parent.children) {
          if (child.isActive) {
            currentChildId = child.id;
            break;
          }
        }
        break;
      }
    }

    if (currentChildId && currentChildId.startsWith('all_')) {
      this.loadParentAndChildrenMaterials(currentParentId, false);
    } else if (currentChildId) {
      this.loadSingleCategoryMaterials(currentChildId, false);
    } else if (currentParentId) {
      this.loadParentAndChildrenMaterials(currentParentId, false);
    }
  },

// 资料项点击事件
  onMaterialClick(e) {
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
  onReady() {},

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {},

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide() {},

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload() {},

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {},

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {
    const self = this;
    // 如果是热门分类或没有更多数据，不需要加载更多
    if (self.data.isHotActive || !self.data.hasMore) return;

    // 找到当前选中的分类
    let activeParentId = '';
    let activeChildId = '';
    self.data.categoryList.forEach(parent => {
      if (parent.isActive) {
        activeParentId = parent.id;
        parent.children.forEach(child => {
          if (child.isActive) activeChildId = child.id;
        });
      }
    });

    // 有选中的子分类：加载子分类更多；否则加载父分类+子分类更多
    if (activeChildId) {
      self.loadSingleCategoryMaterials(activeChildId, false);
    } else if (activeParentId) {
      self.loadParentAndChildrenMaterials(activeParentId, false);
    }
  },

  /**
   * 搜索输入事件
   */
  onSearchInput(e) {
    this.setData({
      searchValue: e.detail.value
    });
  },

  /**
   * 搜索事件
   */
  onSearch() {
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
   * 用户点击右上角分享
   */
  onShareAppMessage() {}
});