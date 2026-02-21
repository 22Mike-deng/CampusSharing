# CampusSharing 校园共享平台

## 项目简介

CampusSharing 是一个校园资料共享平台，旨在为校园用户提供便捷的资料分享、下载和交流服务。系统采用前后端分离架构，包含三个子系统：

- **CampusSharing**: 后端服务（Spring Boot）
- **campussharing_wechatapp**: 微信小程序端
- **campusshring_admin**: 管理后台（Vue 3）

## 技术栈

### 后端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.6 | 基础框架 |
| MyBatis-Plus | 3.4.2 | ORM框架 |
| MySQL | 8.0 | 关系型数据库 |
| Redis | - | 缓存数据库 |
| JWT | 0.9.1 | 身份认证 |
| Lombok | 1.18.26 | 简化代码 |
| Druid | 1.2.8 | 数据库连接池 |
| Hutool | 5.7.4 | Java工具库 |
| Spring Mail | - | 邮件服务 |

### 微信小程序技术

| 技术 | 说明 |
|------|------|
| 微信小程序原生框架 | 小程序开发框架 |
| miniprogram-api-promise | API Promise化 |

### 管理后台技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5.24 | 前端框架 |
| TypeScript | 5.9.3 | 类型支持 |
| Vite | 7.2.2 | 构建工具 |
| Element Plus | 2.11.7 | UI组件库 |
| ECharts | 6.0.0 | 图表库 |
| TailwindCSS | 3.4.18 | CSS框架 |
| Axios | 1.13.2 | HTTP客户端 |
| Vue Router | 4.6.3 | 路由管理 |

## 项目结构

```
FNDesign/
├── CampusSharing/                  # 后端服务
│   ├── sql/                        # 数据库脚本
│   │   ├── campussharing.sql       # 完整数据库脚本
│   │   └── campussharing_jiegou.sql # 数据库结构脚本
│   └── src/main/
│       ├── java/com/my/campussharing/
│       │   ├── annotation/         # 自定义注解
│       │   ├── common/             # 通用响应类
│       │   ├── config/             # 配置类
│       │   ├── controller/         # 控制器层
│       │   │   ├── admin/          # 管理端接口
│       │   │   └── api/            # 小程序端接口
│       │   ├── domain/             # 实体类
│       │   ├── dto/                # 数据传输对象
│       │   ├── exception/          # 异常处理
│       │   ├── interceptor/        # 拦截器
│       │   ├── mapper/             # 数据访问层
│       │   ├── service/            # 服务层
│       │   ├── task/               # 定时任务
│       │   └── utils/              # 工具类
│       └── resources/
│           ├── mapper/             # MyBatis XML映射文件
│           └── application.yml     # 配置文件
│
├── campussharing_wechatapp/        # 微信小程序
│   ├── images/                     # 图片资源
│   ├── pages/                      # 页面
│   │   ├── index/                  # 首页
│   │   ├── category/               # 分类页
│   │   ├── upload/                 # 上传页
│   │   ├── notification/           # 通知页
│   │   ├── profile/                # 个人中心
│   │   ├── detail/                 # 资料详情
│   │   ├── search/                 # 搜索页
│   │   ├── favorite/               # 收藏页
│   │   ├── download/               # 下载记录
│   │   ├── myupload/               # 我的上传
│   │   ├── interaction/            # 我的互动
│   │   ├── feedback/               # 反馈页
│   │   └── ...                     # 其他页面
│   ├── utils/                      # 工具函数
│   └── app.json                    # 小程序配置
│
└── campusshring_admin/             # 管理后台
    └── src/
        ├── components/             # 组件
        ├── layouts/                # 布局
        ├── router/                 # 路由配置
        ├── utils/                  # 工具函数
        └── views/                  # 页面视图
            ├── DashboardView.vue   # 仪表盘
            ├── MaterialManageView.vue # 资料管理
            ├── CategoryManageView.vue # 分类管理
            ├── ReportManageView.vue   # 举报管理
            ├── FeedbackManageView.vue # 反馈管理
            └── LoginView.vue       # 登录页
```

## 数据库设计

### 主要数据表

| 表名 | 说明 |
|------|------|
| user | 用户表 |
| category | 分类表（支持多级分类） |
| material | 资料表 |
| tag | 标签表 |
| material_tag | 资料标签关联表 |
| comment | 评论表 |
| favorite | 收藏表 |
| download | 下载记录表 |
| notification | 通知表 |
| report | 举报表 |
| feedback | 反馈表 |

### ER关系

详细ER关系请参考 [ER关系文档.md](./ER关系文档.md)

## 功能模块

### 微信小程序端

- **用户认证**: 微信授权登录、账号密码登录、邮箱验证码注册
- **资料浏览**: 首页推荐、分类浏览、搜索功能
- **资料详情**: 查看详情、在线预览、下载、收藏、评论
- **资料上传**: 上传资料、编辑资料、关联标签和分类
- **个人中心**: 个人信息管理、我的上传、我的收藏、下载记录、我的互动
- **消息通知**: 系统通知、审核结果、评论回复通知
- **举报反馈**: 资料举报、意见反馈

### 管理后台

- **仪表盘**: 数据统计、趋势图表
- **资料管理**: 资料审核、资料列表管理
- **分类管理**: 分类增删改查、多级分类
- **标签管理**: 标签增删改查
- **用户管理**: 用户列表、用户状态管理
- **举报管理**: 举报处理
- **反馈管理**: 反馈处理

## 环境要求

- JDK 1.8+
- MySQL 8.0+
- Redis
- Node.js 16+
- 微信开发者工具

## 快速开始

### 1. 数据库配置

```bash
# 创建数据库并导入数据
mysql -u root -p < CampusSharing/sql/campussharing.sql
```

### 2. 后端配置与启动

修改 `CampusSharing/src/main/resources/application-dev.yml` 配置文件：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campussharing
    username: your_username
    password: your_password
  redis:
    host: localhost
    port: 6379
```

在 IDEA 中运行 `CampusSharingApplication.java`

### 3. 微信小程序配置

1. 使用微信开发者工具打开 `campussharing_wechatapp` 目录
2. 修改 `utils/api.js` 中的后端接口地址
3. 在 `project.config.json` 中配置你的 AppID

### 4. 管理后台配置与启动

```bash
cd campusshring_admin

# 安装依赖
npm install

# 开发模式运行
npm run dev

# 生产构建
npm run build
```

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |

## 开发规范

- 后端使用 MyBatis-Plus 条件构造器进行数据库操作
- 密码使用 MD5 加密存储和验证
- 使用 JWT 进行身份认证
- 代码注释使用中文

## 许可证

MIT License
