# 修复小程序获取不到当前用户ID的问题

## 问题分析

1. **问题现象**：小程序页面中使用 `app.globalData.userId` 获取当前用户ID时返回 `undefined`

2. **根本原因**：

   * 登录成功后，用户信息被存储在 `userInfo` 对象中，包含 `id` 字段

   * `app.globalData` 中没有直接的 `userId` 属性，只有 `userInfo` 对象

   * 中直接访问 `app.globalData.userId` 导致获取不到用户ID

   * 页面

3. **代码证据**：

   * 在 `login.js` 中，登录成功后将用户信息存储为包含 `id` 字段的对象

   * 在 `app.js` 中，`initLoginStatus` 方法只更新了 `token` 和 `userInfo`，没有提取 `userId`

## 解决方案

### 修改 app.js

1. **在 globalData 中添加 userId 属性**
2. **在 initLoginStatus 方法中更新 userId**
3. **在登录相关方法中确保 userId 被正确设置**

### 修改页面代码

1. **更新所有使用** **`app.globalData.userId`** **的页面**
2. **改为使用** **`app.globalData.userInfo?.id`** **或直接使用** **`app.globalData.userId`（在修复后）**

## 具体修改点

### 1. 修改 app.js

```javascript
// 全局数据
globalData: {
  userInfo: null,
  token: null,
  userId: null, // 添加userId属性
  baseUrl: 'http://localhost:8080' // 后端接口基础地址
},

// 初始化登录状态（不强制跳转）
initLoginStatus() {
  const token = wx.getStorageSync('token')
  const userInfo = wx.getStorageSync('userInfo')
  
  // 更新全局数据
  this.globalData.token = token
  this.globalData.userInfo = userInfo
  this.globalData.userId = userInfo?.id // 从userInfo中提取userId
  
  console.log('初始化登录状态，token存在：', !!token)
  console.log('初始化登录状态，userId：', this.globalData.userId)
  
  // 如果有token，说明用户已登录，不需要跳转到登录页
  if (token) {
    console.log('用户已登录，保持在当前页面')
  } else {
    console.log('用户未登录，但不在应用启动时强制跳转')
  }
}
```

### 2. 修改页面中的 userId 获取方式

对于以下页面中的 `userId` 获取逻辑进行检查和更新：

* `pages/detail/detail.js`

* `pages/favorite/favorite.js`

* `pages/myupload/myupload.js`

将 `app.globalData.userId` 替换为 `app.globalData.userInfo?.id`，或者保持 `app.globalData.userId`（在修复 app.js 后即可正常工作）

## 预期效果

1. 登录成功后，`app.globalData.userId` 会被正确设置为当前用户的ID
2. 各个页面可以通过 `app.globalData.userId` 或 `app.globalData.userInfo.id` 获取到正确的用户ID
3. 收藏功能、我的上传功能等需要用户ID的功能可以正常工作

