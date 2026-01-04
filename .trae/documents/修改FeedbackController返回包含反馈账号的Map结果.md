# 修改FeedbackController返回包含反馈账号的Map结果

## 1. 修改目标

- 修改`FeedbackController.java`文件，将直接返回的`Feedback`对象转换为包含反馈账号字段的`Map`结果
- 在反馈列表和详情中添加反馈账号字段
- 参考`CommentController.java`中的实现方式，使用`Map`存储结果

## 2. 具体修改内容

### 2.1 添加必要的导入
在`FeedbackController.java`中添加`HashMap`的导入：
```java
import java.util.HashMap;
```

### 2.2 修改分页查询反馈列表方法
修改`getFeedbackPage`方法，将`Feedback`对象转换为包含反馈账号字段的`Map`：

1. 查询反馈列表后，遍历结果列表
2. 为每个反馈对象创建`Map`，添加所有原有字段
3. 根据`reporterId`获取对应的用户信息，添加用户名到`Map`中
4. 将转换后的结果存储到新的分页对象中
5. 更新Redis缓存

### 2.3 修改根据ID查询反馈详情方法
修改`getFeedbackById`方法，将`Feedback`对象转换为包含反馈账号字段的`Map`：

1. 查询反馈详情后，创建`Map`对象
2. 添加所有原有字段
3. 根据`reporterId`获取对应的用户信息，添加用户名到`Map`中
4. 更新Redis缓存

### 2.4 示例代码片段
```java
// 创建返回结果Map，包含反馈账号信息
Map<String, Object> resultMap = new HashMap<>();

// 添加反馈基本信息
resultMap.put("id", feedback.getId());
resultMap.put("reporterId", feedback.getReporterId());
resultMap.put("content", feedback.getContent());
resultMap.put("contactInfo", feedback.getContactInfo());
resultMap.put("status", feedback.getStatus());
resultMap.put("adminId", feedback.getAdminId());
resultMap.put("handleResult", feedback.getHandleResult());
resultMap.put("createTime", feedback.getCreateTime());
resultMap.put("handleTime", feedback.getHandleTime());

// 获取用户信息，添加反馈账号字段
User user = userService.getById(feedback.getReporterId());
if (user != null) {
    resultMap.put("username", user.getUsername()); // 反馈账号字段
} else {
    resultMap.put("username", "未知用户");
}
```

## 3. 预期效果

- 反馈列表和详情中添加反馈账号字段
- 前端页面显示反馈ID、反馈账号、反馈内容、联系方式、状态、反馈时间、处理时间、处理结果等字段
- 保持与CommentController.java一致的代码风格
- 确保Redis缓存正常工作

## 4. 实现注意事项

- 确保在转换过程中，所有原有字段都被正确添加到Map中
- 处理用户不存在的情况，避免空指针异常
- 保持分页查询的性能，避免过多的数据库查询
- 更新Redis缓存时，使用转换后的Map结果
- 确保清除缓存的逻辑正常工作

## 5. 测试计划

- 测试反馈列表接口，验证包含反馈账号字段
- 测试反馈详情接口，验证包含反馈账号字段
- 测试处理反馈功能，验证缓存清除逻辑
- 测试Redis缓存功能，验证缓存更新正常

通过以上修改，我们将实现反馈列表显示反馈账号字段的需求，同时保持代码的一致性和可维护性。