## 实现计划

### 一、需求分析

1. **新增username显示和修改**：在基本信息区域，昵称前面新增username账号显示和修改功能
2. **修改时间限制**：如果username值发生变化，检查距离上次修改的时间是否超过2小时
   - 超过2小时：允许修改
   - 不超过2小时：提示"请勿多次修改账号！请于XX时间后修改账号"
3. **保存确认提示**：点击"保存修改"按钮时，显示确认提示框，询问是否取消或确定

### 二、实现方案

1. **修改WXML页面结构**
   - 在基本信息区域，昵称前面新增username输入项
   - 保持与现有信息项相同的样式和布局

2. **修改JS文件**
   - 添加username输入事件处理函数
   - 在保存用户信息时，添加username修改检查逻辑
   - 实现时间差计算和提示功能
   - 添加保存确认提示框
   - 确保username字段被包含在保存的数据中

3. **数据处理**
   - 前端接收后端返回的username数据
   - 发送更新请求时，包含username字段
   - 处理后端返回的更新结果

### 三、具体修改步骤

1. **修改 `personal-settings.wxml` 文件**
   - 在基本信息区域，昵称前面新增username信息项
   - 添加输入框和绑定事件

2. **修改 `personal-settings.js` 文件**
   - 添加 `onUsernameInput` 函数处理username输入
   - 修改 `saveUserInfo` 函数：
     - 检查username是否变化
     - 计算与上次修改的时间差
     - 实现时间限制逻辑
     - 添加保存确认提示
     - 更新发送给后端的数据，包含username字段

3. **测试修改效果**
   - 进入个人设置页面，检查username是否显示
   - 修改username，检查时间限制功能
   - 测试保存确认提示
   - 验证修改是否成功

### 四、技术要点

1. **时间差计算**
   - 解析后端返回的 `updateTime` 字符串为Date对象
   - 计算与当前时间的差值（毫秒）
   - 转换为小时和分钟，用于提示信息

2. **表单验证**
   - 确保username不为空
   - 可添加长度限制（如3-20字符）

3. **用户体验优化**
   - 友好的提示信息
   - 清晰的操作反馈
   - 符合用户预期的交互流程

### 五、预期效果

- 个人设置页面显示username输入框
- 修改username时，检查时间限制
- 保存时显示确认提示
- 成功修改后显示提示
- 超出时间限制时显示剩余时间

### 六、代码结构

**WXML结构**：
```xml
<!-- 账号 -->
<view class="info-item">
  <text class="info-label">账号</text>
  <view class="info-content">
    <input type="text" class="info-input" placeholder="请输入账号" value="{{userInfo.username || ''}}" bindinput="onUsernameInput" />
  </view>
</view>
```

**JS逻辑**：
- `onUsernameInput` 处理输入
- `saveUserInfo` 中添加username修改检查和时间验证
- 使用 `wx.showModal` 显示确认提示

### 七、注意事项

1. 保持与现有代码风格一致
2. 确保前后端数据格式一致
3. 处理各种边界情况
4. 优化用户体验
5. 测试完整的修改流程

这个计划将实现用户需求的所有功能，同时确保代码的可维护性和用户体验。