## 实现计划

### 问题分析

前端发送的请求数据使用下划线命名法（如`receiver_id`），而后端Notification类使用驼峰命名法（如`receiverId`），Jackson默认不会自动将下划线命名转换为驼峰命名，导致JSON解析错误。

### 解决方案

修改`JacksonConfig.java`配置类，添加下划线到驼峰的转换配置，实现全局的下划线到驼峰命名转换。

### 具体实现步骤

1. **查看JacksonConfig.java文件**：了解现有配置
2. **修改JacksonConfig.java**：添加下划线到驼峰的转换配置
3. **测试修复效果**：确保接口能够正常解析请求数据

### 技术要点

- 使用Jackson的`PropertyNamingStrategies.SNAKE_CASE`配置
- 确保配置全局生效
- 保持与现有配置的兼容性