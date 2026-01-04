/**
 * API接口封装
 */

const app = getApp();

const api = {
  //第一个内标签开始---------

  /**
   * 获取热门资料（根据浏览次数和下载次数）
   */
  getHotMaterials() {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/material/hot',
        method: 'GET',
        data: {
          limit: 100 // 获取前100个热门资料
        },
        success: (res) => {
          // 直接返回后端已排序的数据
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 获取最新上传的资料
   * @param {number} page 页码，默认为1
   * @param {number} pageSize 每页数量，默认为10
   */
  getLatestMaterials(page = 1, pageSize = 10) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/material/latest',
        method: 'GET',
        data: {
          page: page,
          pageSize: pageSize,
          limit: 100 
        },
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 根据分类ID获取资料列表
   * @param {number} categoryId 分类ID
   * @param {number} page 页码，默认为1
   * @param {number} pageSize 每页数量，默认为10
   */
  getMaterialsByCategoryId(categoryId, page = 1, pageSize = 10) {
    return new Promise((resolve, reject) => {
      app.request({
        url: `/api/material/category/${categoryId}`,
        method: 'GET',
        data: {
          page: page,
          pageSize: pageSize
        },
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 获取所有分类列表
   */
  getCategoryList() {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/category/list',
        method: 'GET',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 根据ID获取分类详情
   * @param {number} id 分类ID
   */
  getCategoryById(id) {
    return new Promise((resolve, reject) => {
      app.request({
        url: `/api/category/${id}`,
        method: 'GET',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   *  根据资料ID获取资料详情
   * @param {number} id 资料ID
   * url: /api/material/detail/{id}
   * @returns {object} 资料详情
   */  getMaterialById(id) {
    return new Promise((resolve, reject) => {
      app.request({
        url: `/api/material/detail/${id}`,
        method: 'GET',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
    },

  /**
   * 搜索资料（根据标题或标签模糊搜索）
   * @param {string} keyword 搜索关键词
   * @param {number} page 页码，默认为1
   * @param {number} pageSize 每页数量，默认为10
   */
  searchMaterials(keyword, page = 1, pageSize = 10) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/material/search',
        method: 'GET',
        data: {
          keyword: keyword,
          page: page,
          pageSize: pageSize
        },
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 获取全部资料列表（所有分类）
   * @param {number} page 页码，默认为1
   * @param {number} pageSize 每页数量，默认为10
   */
  getAllMaterials(page = 1, pageSize = 10) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/material/list',
        method: 'GET',
        data: {
          page: page,
          pageSize: pageSize
        },
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 增加资料浏览量
   * @param {number} id 资料ID
   */
  incrementViewCount(id) {
    return new Promise((resolve, reject) => {
      app.request({
        url: `/api/material/view/${id}`,
        method: 'POST',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 更新收藏状态
   * @param {number} userId 用户ID
   * @param {number} materialId 资料ID
   * @param {number} status 收藏状态：0-收藏，1-取消收藏
   */
  updateFavoriteStatus(userId, materialId, status) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/favorite/status',
        method: 'POST',
        data: {
          userId: userId,
          materialId: materialId,
          status: status
        },
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 查询收藏状态
   * @param {number} userId 用户ID
   * @param {number} materialId 资料ID
   */
  getFavoriteStatus(userId, materialId) {
    return new Promise((resolve, reject) => {
      app.request({
        url: `/api/favorite/status/${userId}/${materialId}`,
        method: 'GET',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 获取用户收藏的资料列表
   * @param {number} userId 用户ID
   */
  getFavoriteMaterials(userId) {
    return new Promise((resolve, reject) => {
      app.request({
        url: `/api/favorite/user/${userId}`,
        method: 'GET',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 获取用户上传的资料列表
   * @param {number} userId 用户ID
   */
  getUserUploadedMaterials(userId) {
    return new Promise((resolve, reject) => {
      app.request({
        url: `/api/material/user/${userId}`,
        method: 'GET',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 根据资料ID获取关联标签
   * @param {number} materialId 资料ID
   */
  getMaterialTags(materialId) {
    return new Promise((resolve, reject) => {
      app.request({
        url: `/api/material/Mtags/${materialId}`,
        method: 'GET',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 获取资料的评论列表
   * @param {number} materialId 资料ID
   * @param {number} page 页码，默认为1
   * @param {number} pageSize 每页数量，默认为10
   */
  getCommentList(materialId, page = 1, pageSize = 10) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/comment/list',
        method: 'GET',
        data: {
          materialId: materialId,
          page: page,
          pageSize: pageSize
        },
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 添加评论或回复
   * @param {object} commentData 评论数据
   * commentData格式：
   * {
   *   master_id: 资料ID,
   *   user_id: 用户ID,
   *   content: 评论内容,
   *   parent_id: 父评论ID，一级评论为null或0
   * }
   */
  addComment(commentData) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/comment/add',
        method: 'POST',
        data: commentData,
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 删除评论
   * @param {object} commentData 评论数据对象，包含id字段
   * commentData格式：
   * {
   *   id: 评论ID
   * }
   */
  deleteComment(commentData) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/comment/delete',
        method: 'POST',
        data: commentData,
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 创建评论通知
   * @param {object} notification 通知数据
   * notification格式：
   * {
   *   title: 通知标题,
   *   content: 通知内容,
   *   receiver_id: 接收者ID,
   *   sender_id: 发送者ID,
   *   master_id: 资料ID,
   *   material_id: 资料ID,
   *   type: 通知类型，2-评论通知，3-回复通知
   * }
   */
  createCommentNotification(notification) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/notice/comment',
        method: 'POST',
        data: notification,
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 删除资料（支持单个删除和批量删除）
   * @param {Array} materialIds 资料ID数组
   */
  deleteMaterial(materialIds) {
    return new Promise((resolve, reject) => {
      // 将ID数组转换为逗号分隔的字符串
      const idsString = materialIds.join(',');
      
      app.request({
        url: `/api/material/delete/${idsString}`,
        method: 'DELETE',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 提交举报
   * @param {string} apiUrl 举报API地址
   * @param {object} reportData 举报数据
   */
  submitReport(apiUrl, reportData) {
    return new Promise((resolve, reject) => {
      app.request({
        url: apiUrl,
        method: 'POST',
        data: reportData,
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 用户下载资料
   * @param {number} userId 用户ID
   * @param {number} materialId 资料ID
   */
  downloadMaterial(userId, materialId) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/download',
        method: 'POST',
        data: {
          userId: userId,
          materialId: materialId
        },
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },

  /**
   * 查询用户下载记录
   * @param {number} userId 用户ID
   * @param {number} page 页码，默认为1
   * @param {number} pageSize 每页数量，默认为10
   */
  getDownloadRecords(userId, page = 1, pageSize = 10) {
    return new Promise((resolve, reject) => {
      app.request({
        url: '/api/download/records',
        method: 'GET',
        data: {
          userId: userId,
          page: page,
          pageSize: pageSize
        },
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  },
  
  /**
   * 根据用户ID获取用户信息
   * @param {number} userId 用户ID
   */
  getUserInfo(userId) {
    return new Promise((resolve, reject) => {
      app.request({
        url: `/api/user/info/${userId}`,
        method: 'GET',
        success: (res) => {
          resolve(res.data);
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  }
//第一个内标签结束---------
};

module.exports = api;