### 问题分析
1. **TXT文件乱码问题**：
   - 后端已正确设置Content-Type为"text/plain; charset=UTF-8"
   - 前端使用responseType: 'blob'获取文件，然后直接转换为URL打开
   - 浏览器可能无法正确识别Blob URL的文件编码，导致乱码

2. **图片不能在线预览问题**：
   - 后端已将图片格式添加到previewableTypes数组
   - 前端previewableTypes数组中缺少图片格式，导致图片被当作不可预览文件处理

### 修复方案
1. **修复TXT文件乱码**：
   - 针对TXT文件，先读取为文本，再创建Blob对象并指定编码
   - 或直接使用文本方式处理TXT文件

2. **修复图片不能在线预览**：
   - 在前端previewableTypes数组中添加图片格式
   - 确保图片文件正确使用Blob URL预览

### 具体代码修改
1. **修改MaterialManageView.vue**：
   - 在previewableTypes数组中添加图片格式：".png", ".jpeg", ".jpg", ".gif"
   - 优化TXT文件处理逻辑，确保正确编码
   - 添加适当的调试信息

### 预期效果
- ✅ TXT文件在线预览不再乱码
- ✅ 图片文件可以在线预览，不再触发下载
- ✅ 保持其他文件类型的正常预览和下载功能
- ✅ 提供良好的用户体验