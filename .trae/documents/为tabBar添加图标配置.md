# 为tabBar添加图标配置

## 一、图标需求清单

根据您的app.json文件，目前有5个tabBar项，每个项需要2个图标（默认状态和选中状态）。建议将图标存放在项目已有的 `images/icons` 目录中。

| Tab项 | 默认图标   | 选中图标   | 建议图标名称                                   | 建议图标路径                                                            |
| ---- | ------ | ------ | ---------------------------------------- | ----------------------------------------------------------------- |
| 首页   | 首页默认图标 | 首页选中图标 | home.svg home-active.svg                 | images/icons/home.svgimages/icons/home-active.svg                 |
| 分类   | 分类默认图标 | 分类选中图标 | category.svg category-active.svg         | images/icons/category.svgimages/icons/category-active.svg         |
| 上传   | 上传默认图标 | 上传选中图标 | upload.svg upload-active.svg             | images/icons/upload.svgimages/icons/upload-active.svg             |
| 通知   | 通知默认图标 | 通知选中图标 | bell1.svg bell1-active.svg               | images/icons/bell1.svgimages/icons/bell1-active.svg               |
| 我的   | 我的默认图标 | 我的选中图标 | user-circle1.svg user-circle1-active.svg | images/icons/user-circle1.svgimages/icons/user-circle1-active.svg |

## 二、图标要求

1. **尺寸建议**：40px × 40px（小程序官方推荐）
2. **格式支持**：PNG、JPG、SVG（建议使用SVG，矢量图缩放不失真）
3. **颜色建议**：

   * 默认状态：与tabBar的color (#999999) 协调

   * 选中状态：与tabBar的selectedColor (#07c160) 匹配
4. **风格统一**：所有图标保持相同的设计风格

## 三、app.json配置示例

图标准备好后，需要在app.json的tabBar配置中添加 `iconPath` 和 `selectedIconPath` 字段：

```json
"tabBar": {
  "color": "#999999",
  "selectedColor": "#07c160",
  "backgroundColor": "#ffffff",
  "borderStyle": "black",
  "list": [
    {
      "pagePath": "pages/index/index",
      "text": "首页",
      "iconPath": "images/icons/home.svg",
      "selectedIconPath": "images/icons/home-active.svg"
    },
    {
      "pagePath": "pages/category/category",
      "text": "分类",
      "iconPath": "images/icons/category.svg",
      "selectedIconPath": "images/icons/category-active.svg"
    },
    {
      "pagePath": "pages/upload/upload",
      "text": "上传",
      "iconPath": "images/icons/upload.svg",
      "selectedIconPath": "images/icons/upload-active.svg"
    },
    {
      "pagePath": "pages/notification/notification",
      "text": "通知",
      "iconPath": "images/icons/bell1.svg",
      "selectedIconPath": "images/icons/bell1-active.svg"
    },
    {
      "pagePath": "pages/profile/profile",
      "text": "我的",
      "iconPath": "images/icons/user-circle1.svg",
      "selectedIconPath": "images/icons/user-circle1-active.svg"
    }
  ]
}
```

## 四、注意事项

1. 确保图标文件路径正确，相对于项目根目录
2. 图标文件名区分大小写，请保持一致
3. 建议使用SVG格式，加载更快且缩放不失真
4. 如果使用PNG/JPG格式，建议压缩图标大小以提高加载速度
5. 图标颜色应与tabBar的color和selectedColor属性协调

## 五、现有图标利用

项目中已有的 `images/icons` 目录中，您可以直接使用：

* `bell.svg` 作为通知默认图标

* `user-circle.svg` 作为我的默认图标

其他图标需要您新准备。

准备好图标后，将它们放入 `images/icons` 目录，然后按照上述配置示例修改app.json文件即可。
