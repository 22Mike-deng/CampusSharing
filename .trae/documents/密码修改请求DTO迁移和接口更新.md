## 密码修改请求DTO迁移和接口更新计划

### 1. 创建密码修改请求DTO类
- **文件路径**：`H:/Resources/FNDesign/CampusSharing/src/main/java/com/my/campussharing/dto/PasswordUpdateRequestDTO.java`
- **类名**：`PasswordUpdateRequestDTO`
- **功能**：接收密码修改请求参数，包含旧密码和新密码字段
- **规范**：
  - 添加Javadoc注释
  - 为字段添加验证注解（`@NotBlank`）
  - 包含无参构造方法和全参构造方法
  - 包含getter和setter方法
  - 包含toString方法

### 2. 更新UserInfoController.java
- **文件路径**：`H:/Resources/FNDesign/CampusSharing/src/main/java/com/my/campussharing/controller/api/UserInfoController.java`
- **修改内容**：
  - 导入新创建的`PasswordUpdateRequestDTO`类
  - 修改`updateUserPassword`方法，将参数类型从内部类`PasswordRequest`改为`PasswordUpdateRequestDTO`
  - 移除内部类`PasswordRequest`的定义
  - 保持原有业务逻辑不变

### 3. 验证修改
- 确保代码编译通过
- 确保接口功能正常
- 保持原有API文档的完整性

### 4. 代码规范
- 遵循项目现有的命名规范和代码风格
- 添加适当的中文注释
- 确保代码可读性和可维护性

通过以上步骤，将密码修改请求DTO从控制器内部移到dto文件夹下，实现更好的代码组织和复用。