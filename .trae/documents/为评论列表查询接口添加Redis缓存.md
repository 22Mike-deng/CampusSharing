# 为评论列表查询接口添加Redis缓存

## 1. 缓存策略设计

### 适合缓存的接口
- **评论列表接口**：`GET /api/comment/list?materialId={materialId}`
- **缓存键格式**：`comment:list:{materialId}`
- **过期时间**：30分钟
- **缓存内容**：包含用户名信息的完整评论列表

### 缓存更新策略
- **添加评论时**：清除对应资料的评论列表缓存
- **删除评论时**：清除对应资料的评论列表缓存
- **回复评论时**：清除对应资料的评论列表缓存

### 缓存穿透处理
- 对于不存在的materialId，返回空列表并缓存，避免恶意请求穿透到数据库

## 2. 代码修改方案

### 2.1 注入RedisService

在CommentController中注入RedisService：

```java
@Resource
private RedisService redisService;
```

### 2.2 修改getCommentList方法

为getCommentList方法添加缓存逻辑：
1. 先从缓存中获取评论列表
2. 如果缓存存在，直接返回
3. 如果缓存不存在，从数据库查询，处理后存入缓存

### 2.3 修改addComment方法

在addComment方法中添加缓存清除逻辑：
- 当添加评论或回复评论时，清除对应资料的评论列表缓存

### 2.4 修改deleteComment方法

在deleteComment方法中添加缓存清除逻辑：
- 当删除评论时，清除对应资料的评论列表缓存

## 3. 代码修改详情

### 3.1 注入RedisService

在CommentController.java中注入RedisService：

```java
@Resource
private RedisService redisService;
```

### 3.2 修改getCommentList方法

修改getCommentList方法，添加缓存逻辑：

```java
@RequestMapping("/list")
public AjaxResult getCommentList(@RequestParam("materialId") Integer materialId) {
    // 构建缓存键
    String cacheKey = "comment:list:" + materialId;
    
    // 先从缓存中获取
    List<Map<String, Object>> cachedCommentList = (List<Map<String, Object>>) redisService.getCache(cacheKey);
    if (cachedCommentList != null) {
        return AjaxResult.success(cachedCommentList);
    }
    
    // 缓存中没有，从数据库查询
    // 根据materialId查询评论列表
    List<Comment> commentList = commentService.list(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Comment>()
                    .eq("material_id", materialId)
                    .eq("is_deleted", 0)
                    .orderByDesc("create_time")
    );
    
    // 创建返回结果列表，包含用户名信息
    List<Map<String, Object>> resultList = new ArrayList<>();
    
    // 遍历评论列表，为每个评论添加用户名信息
    for (Comment comment : commentList) {
        // 创建Map存储评论信息和用户名
        Map<String, Object> commentMap = new HashMap<>();
        // 将评论信息转换为Map
        commentMap.put("id", comment.getId());
        commentMap.put("materialId", comment.getMaterialId());
        commentMap.put("userId", comment.getUserId());
        commentMap.put("content", comment.getContent());
        commentMap.put("parentId", comment.getParentId());
        commentMap.put("createTime", comment.getCreateTime());
        commentMap.put("updateTime", comment.getUpdateTime());
        commentMap.put("isDeleted", comment.getIsDeleted());
        
        // 根据userId获取用户信息
        User user = userService.getById(comment.getUserId());
        if (user != null) {
            // 添加用户名和昵称信息
            commentMap.put("username", user.getUsername());
            commentMap.put("nickname", user.getNickname());
            commentMap.put("avatar", user.getAvatar());
        } else {
            // 如果用户不存在，添加默认值
            commentMap.put("username", "未知用户");
            commentMap.put("nickname", "未知用户");
            commentMap.put("avatar", "");
        }
        
        // 将包含用户名信息的评论添加到结果列表
        resultList.add(commentMap);
    }
    
    // 将结果存入缓存，设置过期时间为30分钟
    redisService.setCache(cacheKey, resultList, 1800);
    
    // 返回包含用户名信息的评论列表
    return AjaxResult.success(resultList);
}
```

### 3.3 修改addComment方法

在addComment方法中添加缓存清除逻辑：

```java
// 新增评论
boolean success = commentService.addComment(comment);
if (success) {
    // 清除对应资料的评论列表缓存
    String cacheKey = "comment:list:" + comment.getMaterialId();
    redisService.deleteCache(cacheKey);
    
    // 创建评论通知
    // ... 原有通知逻辑 ...
}
```

### 3.4 修改deleteComment方法

在deleteComment方法中添加缓存清除逻辑：

```java
try {
    boolean success = commentService.updateById(existingComment);
    // 遍历检查评论下是否有回复评论，有则一并删除
    for (Comment replyComment : commentService.list(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Comment>()
                   .eq("parent_id", comment.getId())
                   .eq("is_deleted", 0)
    )) {
        replyComment.setIsDeleted(1);
        commentService.updateById(replyComment);
    }
    
    if (success) {
        // 清除对应资料的评论列表缓存
        String cacheKey = "comment:list:" + existingComment.getMaterialId();
        redisService.deleteCache(cacheKey);
    }
    
    if (!success) {
        return AjaxResult.error("删除失败");
    }
} catch (Exception e) {
    return AjaxResult.error("删除失败：" + e.getMessage());
}
```

## 4. 预期效果

1. **性能提升**：评论列表查询接口响应时间从几百毫秒降低到几毫秒
2. **数据库压力降低**：热门资料的评论列表查询次数大幅减少
3. **用户体验提升**：资料详情页的评论列表加载速度更快
4. **系统稳定性提高**：降低了数据库崩溃的风险

## 5. 测试要点

1. 测试评论列表查询接口，确认缓存生效
2. 测试添加评论后，缓存被正确清除
3. 测试删除评论后，缓存被正确清除
4. 测试回复评论后，缓存被正确清除
5. 测试缓存过期后，自动从数据库重新加载
6. 测试不同materialId的缓存隔离

## 6. 代码修改范围

- 只修改了`CommentController.java`文件，添加了Redis缓存支持
- 无其他文件需要修改

## 7. 风险评估

1. **缓存一致性风险**：通过在所有评论修改操作中添加缓存清除逻辑，确保了缓存与数据库的一致性
2. **缓存雪崩风险**：为不同materialId的缓存设置了统一的过期时间（30分钟），后续可考虑添加随机偏移量避免同时过期
3. **缓存穿透风险**：对不存在的materialId，返回空列表并缓存，避免恶意请求穿透到数据库
4. **内存占用风险**：设置了合理的过期时间，定期清理过期缓存，避免内存占用过高

通过以上方案，可以为评论列表查询接口添加高效、可靠的Redis缓存支持，提升系统性能和用户体验。