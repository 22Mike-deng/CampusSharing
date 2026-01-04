## 实现计划

### 问题分析

前端发送的请求数据使用下划线命名法（如`receiver_id`），而后端Notification类使用驼峰命名法（如`receiverId`），由于没有配置Jackson进行下划线到驼峰的转换，导致JSON解析错误。

### 解决方案

修改前端代码，将请求数据中的下划线命名法改为驼峰命名法，具体修改以下几个地方：

1. **修改`markAllAsRead`函数**：将请求数据中的`receiver_id`改为`receiverId`
2. **修改`clearAllRead`函数**：将请求数据中的`receiver_id`改为`receiverId`

### 具体实现步骤

1. 修改`notification.js`中的`markAllAsRead`函数
2. 修改`notification.js`中的`clearAllRead`函数
3. 测试修复效果，确保接口能够正常解析请求数据

### 技术要点

* 保持前后端命名方式一致

* 遵循驼峰命名法的最佳实践

* 不修改全局Jackson配置，避免影响其他代码

