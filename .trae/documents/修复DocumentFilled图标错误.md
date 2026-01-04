# 修复DocumentFilled图标错误

## 问题分析

错误信息：`Uncaught SyntaxError: The requested module '/node_modules/.vite/deps/@element-plus_icons-vue.js?v=df6ac150' does not provide an export named 'DocumentFilled'`

原因：@element-plus/icons-vue库中没有DocumentFilled这个图标，需要使用正确的图标名称。

## 解决方案

1. **查找正确的图标名称**：从Element Plus官方图标文档中，找到了适合资料的图标是Document

2. **修改导入语句**：将DashboardView.vue文件中的DocumentFilled替换为Document

3. **修改模板使用**：更新资料统计卡片中的图标使用

## 实现步骤

1. 打开DashboardView.vue文件
2. 将第222行的DocumentFilled替换为Document
3. 将第80行的DocumentFilled替换为Document

## 文件修改

- **文件**：`h:\Resources\FNDesign\campusshring_admin\src\views\DashboardView.vue`
- **修改内容**：
  - 第222行：将DocumentFilled替换为Document
  - 第80行：将DocumentFilled替换为Document

## 预期效果

修复后，仪表盘页面能够正常加载，资料统计卡片显示正确的图标。

## 替代方案

如果用户希望不使用图标，也可以选择完全移除图标：
1. 移除第222行的DocumentFilled导入
2. 删除第80行的图标元素

但考虑到页面美观性，建议保留图标并使用正确的名称。