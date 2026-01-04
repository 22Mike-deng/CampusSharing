### 实现方案
1. **修复响应拦截器**：添加对`responseType: 'text'`的处理，解决TXT文件查看失败问题
2. **创建FileView.vue页面**：实现文件查看功能
3. **集成mammoth.js库**：用于Word文档转换为HTML
4. **修改MaterialManageView.vue**：跳转到新页面查看文件

### 具体代码修改
1. **修改request.ts**：
   - 在响应拦截器中添加对`responseType: 'text'`的处理
   - 确保文本响应能正确返回

2. **创建FileView.vue页面**：
   - 实现文件内容显示布局
   - 集成mammoth.js库
   - 实现Word文档转换和显示
   - 支持多种文件类型

3. **修改MaterialManageView.vue**：
   - 更新viewMaterialFile方法，跳转到FileView页面
   - 传递文件ID参数

4. **安装依赖**：
   - 安装mammoth.js库

### 预期效果
- ✅ TXT文件可以正常查看
- ✅ Word文档可以转换为HTML查看
- ✅ 提供良好的文件查看体验
- ✅ 支持多种文件类型
- ✅ 页面布局合理

### 技术要点
1. **响应拦截器优化**：处理不同responseType的响应
2. **mammoth.js集成**：Word文档转换为HTML
3. **路由传参**：页面间传递文件信息
4. **文件类型判断**：根据文件类型选择查看方式
5. **错误处理**：添加加载状态和错误提示