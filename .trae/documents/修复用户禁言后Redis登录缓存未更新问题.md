## 问题分析
当管理员通过后台将用户设为禁言状态时，只更新了数据库中的用户状态，但没有更新Redis中的用户登录缓存（wechat:user:${userId}），导致小程序用户仍从缓存中获取到未禁言的状态。

## 解决方案
1. **优化缓存更新策略**：不直接清除登录缓存，而是更新缓存中的用户状态字段
2. **确保登录状态保持**：用户仍保持登录状态，但获取到的用户信息包含最新的禁言状态
3. **修改方式**：
   - 查询数据库获取最新用户信息
   - 更新Redis缓存中的用户状态
   - 确保所有更新用户状态的地方都使用相同的策略

## 修复步骤
1. **修改UserController.java**：
   - 在updateUserStatus方法中，添加更新Redis用户缓存的逻辑
   - 不清除缓存，而是先获取最新用户信息，然后更新缓存中的状态

2. **检查其他更新用户状态的地方**：
   - 确保ReportController.java中的updateCommentStatusForReport方法使用相同的缓存更新策略
   - 如有其他更新用户状态的方法，同样优化缓存处理逻辑

3. **具体实现**：
   ```java
   // 更新用户状态
   boolean result = userService.updateUserStatus(id, status);
   if (result) {
       // 获取最新用户信息
       User updatedUser = userService.getById(id);
       if (updatedUser != null) {
           // 更新Redis中的用户缓存
           String loginCacheKey = "wechat:user:" + id;
           redisService.setCache(loginCacheKey, updatedUser, 1800); // 30分钟过期时间
           
           // 清除用户详情缓存（如果存在）
           String detailCacheKey = "user:detail:" + id;
           redisService.deleteCache(detailCacheKey);
       }
       return AjaxResult.success("更新用户状态成功");
   }
   ```

## 预期效果
修复后，当管理员更新用户状态（包括禁言）时，会更新Redis中的用户缓存，确保用户状态的实时同步，同时用户保持登录状态，不会被突然退出登录。小程序用户再次请求用户信息时会获取到最新的状态，提升用户体验。