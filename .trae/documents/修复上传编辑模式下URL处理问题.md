1. **问题分析**：在upload.js的编辑模式下，加载资料详情时会将相对路径转换为完整URL用于前端显示，但在提交编辑时直接使用了这些完整URL，导致数据库中存储了带有<http://localhost:8080前缀的URL。>

2. **解决方案**：修改编辑模式的提交逻辑，在提交前将完整URL转换回相对路径，只存储相对路径到数据库。

3. **具体修改**：

   * 在upload.js的编辑模式提交代码中，添加URL处理逻辑

   * 从fileUrl和cover字段中移除app.globalData.baseUrl前缀

   * 确保只将相对路径提交到后端API

4. **修改位置**：

   * 文件：h:/Resources/FNDesign/campussharing\_wechatapp/pages/upload/upload.js

   * 函数：onSubmit中的编辑模式分支

   * 具体代码：第741-753行附近

5. **修改内容**：

   ```javascript
   if (isEditMode) {
     // 编辑模式：直接更新资料信息，不重新上传文件
     
     // 处理URL，移除baseUrl前缀
     const processUrl = (url) => {
       if (url && url.startsWith(app.globalData.baseUrl)) {
         return url.replace(app.globalData.baseUrl, '');
       }
       return url;
     };
     
     const material = {
       id: materialId,
       title: title,
       description: description,
       fileUrl: processUrl(that.data.fileInfo.filePath),
       fileType: that.data.fileInfo.fileType,
       fileSize: that.data.fileInfo.fileSize,
       cover: processUrl(that.data.coverInfo.fileUrl || ''),
       categoryId: categories[categoryIndex].id,
       isPublic: isPublic ? 1 : 0
     };
     // 后续提交逻辑...
   }
   ```

6. **预期效果**：

   * 数据库中只存储相对路径，不包含完整的<http://localhost:8080前缀>

   * 前端显示时仍然使用完整URL

   * 编辑功能正常工作，不会导致URL无限增长

7. **其他检查**：

   * 确保该修改不会影响其他功能

   * 测试新增资料和编辑资料的功能都正常

   * 验证数据库中存储的URL格式正确

