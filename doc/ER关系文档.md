# 校园共享系统ER关系文档

## 1. 实体关系图

```
+-----------------+       +-----------------+       +-----------------+
|     user        |<------|     comment     |<------|     report      |
+-----------------+       +-----------------+       +-----------------+
|  id (PK)        |       |  id (PK)        |       |  id (PK)        |
|  username       |       |  material_id    |       |  reporter_id    |
|  password       |       |  user_id (FK)   |       |  reported_user_id|
|  nickname       |       |  content        |       |  material_id    |
|  avatar         |       |  parent_id      |       |  comment_id     |
|  wechat_openid  |       |  create_time    |       |  reason         |
|  email          |       |  update_time    |       |  description    |
|  phone          |       |  is_deleted     |       |  status         |
|  gender         |       +-----------------+       |  admin_id       |
|  role           |                                 |  handle_result  |
|  birth_date     |                                 |  create_time    |
|  create_time    |                                 |  handle_time    |
|  update_time    |                                 +-----------------+
|  status         |
|  last_login_time|
+-----------------+
        ^
        |
        v
+-----------------+       +-----------------+       +-----------------+
|    material     |<------|    download     |       |   favorite      |
+-----------------+       +-----------------+       +-----------------+
|  id (PK)        |       |  id (PK)        |       |  id (PK)        |
|  title          |       |  user_id (FK)   |       |  user_id (FK)   |
|  description    |       |  material_id (FK)|       |  material_id (FK)|
|  cover          |       |  download_time  |       |  create_time    |
|  file_url       |       |  ip_address     |       |  favorite_status|
|  file_size      |       |  device_info    |       |  update_time    |
|  file_type      |       +-----------------+       +-----------------+
|  uploader_id (FK)|              ^
|  category_id (FK)|              |
|  upload_time    |              |
|  review_status  |              |
|  review_time    |              |
|  reviewer_id (FK)|             |
|  is_public      |              |
|  is_deleted     |              |
|  status         |              |
|  download_count |              |
|  view_count     |              |
|  sort_order     |              |
|  create_time    |              |
|  update_time    |              |
+-----------------+              |
        ^                        |
        |                        |
        v                        |
+-----------------+       +-----------------+       +-----------------+
|    category     |       |  material_tag   |<------|      tag        |
+-----------------+       +-----------------+       +-----------------+
|  id (PK)        |       |  id (PK)        |       |  id (PK)        |
|  name           |       |  material_id (FK)|       |  name           |
|  parent_id      |       |  tag_id (FK)    |       |  create_time    |
|  sort_order     |       |  create_time    |       |  create_user_id (FK)|
|  create_time    |       +-----------------+       |  status         |
|  update_time    |                                 +-----------------+
|  status         |
+-----------------+
        ^
        |
        v
+-----------------+       +-----------------+
|   feedback      |       |  notification   |
+-----------------+       +-----------------+
|  id (PK)        |       |  id (PK)        |
|  reporter_id (FK)|       |  title          |
|  material_id    |       |  content        |
|  content        |       |  type           |
|  contact_info   |       |  receiver_id (FK)|
|  status         |       |  create_time    |
|  admin_id (FK)  |       |  is_read        |
|  handle_result  |       |  sender_id (FK) |
|  create_time    |       |  material_id    |
|  handle_time    |       +-----------------+
+-----------------+
```

## 2. 实体详细关系

### 2.1 用户 (user) 与其他实体的关系

1. **用户 - 评论** (1:N)
   - 一个用户可以发表多条评论
   - 一条评论只能由一个用户发表
   - 外键：comment.user_id -> user.id

2. **用户 - 资料** (1:N)
   - 一个用户可以上传多个资料
   - 一个资料只能由一个用户上传
   - 外键：material.uploader_id -> user.id

3. **用户 - 下载** (1:N)
   - 一个用户可以下载多个资料
   - 一个下载记录只能对应一个用户
   - 外键：download.user_id -> user.id

4. **用户 - 收藏** (1:N)
   - 一个用户可以收藏多个资料
   - 一个收藏记录只能对应一个用户
   - 外键：favorite.user_id -> user.id

5. **用户 - 反馈** (1:N)
   - 一个用户可以提交多个反馈
   - 一个反馈只能由一个用户提交
   - 外键：feedback.reporter_id -> user.id

6. **用户 - 反馈处理** (1:N)
   - 一个管理员可以处理多个反馈
   - 一个反馈只能由一个管理员处理
   - 外键：feedback.admin_id -> user.id

7. **用户 - 通知** (1:N)
   - 一个用户可以接收多条通知
   - 一条通知可以发送给多个用户（或全员）
   - 外键：notification.receiver_id -> user.id

8. **用户 - 通知发送** (1:N)
   - 一个用户可以发送多条通知
   - 一条通知只能由一个用户发送（或系统）
   - 外键：notification.sender_id -> user.id

9. **用户 - 举报** (1:N)
   - 一个用户可以提交多个举报
   - 一个举报只能由一个用户提交
   - 外键：report.reporter_id -> user.id

10. **用户 - 被举报** (1:N)
    - 一个用户可以被多次举报
    - 一个举报只能对应一个被举报用户
    - 外键：report.reported_user_id -> user.id

11. **用户 - 举报处理** (1:N)
    - 一个管理员可以处理多个举报
    - 一个举报只能由一个管理员处理
    - 外键：report.admin_id -> user.id

12. **用户 - 标签** (1:N)
    - 一个用户可以创建多个标签
    - 一个标签只能由一个用户创建
    - 外键：tag.create_user_id -> user.id

### 2.2 资料 (material) 与其他实体的关系

1. **资料 - 评论** (1:N)
   - 一个资料可以有多条评论
   - 一条评论只能对应一个资料
   - 外键：comment.material_id -> material.id

2. **资料 - 下载** (1:N)
   - 一个资料可以被多次下载
   - 一次下载只能对应一个资料
   - 外键：download.material_id -> material.id

3. **资料 - 收藏** (1:N)
   - 一个资料可以被多个用户收藏
   - 一个收藏记录只能对应一个资料
   - 外键：favorite.material_id -> material.id

4. **资料 - 反馈** (1:N)
   - 一个资料可以被多次反馈
   - 一个反馈可以对应一个资料
   - 外键：feedback.material_id -> material.id

5. **资料 - 举报** (1:N)
   - 一个资料可以被多次举报
   - 一个举报可以对应一个资料
   - 外键：report.material_id -> material.id

6. **资料 - 通知** (1:N)
   - 一个资料可以关联多条通知
   - 一条通知可以关联一个资料
   - 外键：notification.material_id -> material.id

7. **资料 - 标签** (N:M)
   - 一个资料可以有多个标签
   - 一个标签可以对应多个资料
   - 关联表：material_tag
   - 外键：material_tag.material_id -> material.id, material_tag.tag_id -> tag.id

### 2.3 分类 (category) 与其他实体的关系

1. **分类 - 资料** (1:N)
   - 一个分类可以包含多个资料
   - 一个资料只能属于一个分类
   - 外键：material.category_id -> category.id

### 2.4 标签 (tag) 与其他实体的关系

1. **标签 - 资料** (N:M)
   - 一个标签可以对应多个资料
   - 一个资料可以有多个标签
   - 关联表：material_tag
   - 外键：material_tag.tag_id -> tag.id, material_tag.material_id -> material.id

### 2.5 评论 (comment) 与其他实体的关系

1. **评论 - 举报** (1:N)
   - 一个评论可以被多次举报
   - 一个举报可以对应一个评论
   - 外键：report.comment_id -> comment.id

## 3. 实体属性说明

### 3.1 用户 (user)
- **id**: 主键ID
- **username**: 用户名（唯一）
- **password**: 密码
- **nickname**: 昵称
- **avatar**: 头像URL
- **wechat_openid**: 微信OpenID（唯一）
- **email**: 邮箱（唯一）
- **phone**: 手机号（唯一）
- **gender**: 性别（0-男，1-女，2-未知）
- **role**: 角色（0-普通用户，1-管理员）
- **birth_date**: 出生日期
- **create_time**: 创建时间
- **update_time**: 更新时间（自动更新）
- **status**: 状态（0-正常，1-禁言，2-封禁）
- **last_login_time**: 最后登录时间

### 3.2 资料 (material)
- **id**: 主键ID
- **title**: 标题
- **description**: 简介
- **cover**: 封面URL
- **file_url**: 文件URL
- **file_size**: 文件大小（字节）
- **file_type**: 文件类型
- **uploader_id**: 上传者ID（外键）
- **category_id**: 分类ID（外键）
- **upload_time**: 上传时间
- **review_status**: 审核状态（0-待审核，1-通过，2-驳回）
- **review_time**: 审核时间
- **reviewer_id**: 审核人ID（外键）
- **is_public**: 是否公开（0-不公开，1-公开）
- **is_deleted**: 是否删除（0-未删除，1-已删除）
- **status**: 状态（0-正常，1-违规禁用）
- **download_count**: 下载次数
- **view_count**: 浏览次数
- **sort_order**: 排序序号
- **create_time**: 创建时间
- **update_time**: 更新时间（自动更新）

### 3.3 分类 (category)
- **id**: 主键ID
- **name**: 分类名称（唯一）
- **parent_id**: 父分类ID（0表示顶级分类）
- **sort_order**: 排序序号
- **create_time**: 创建时间
- **update_time**: 更新时间（自动更新）
- **status**: 状态（0-启用，1-禁用）

### 3.4 标签 (tag)
- **id**: 主键ID
- **name**: 标签名称（唯一）
- **create_time**: 创建时间
- **create_user_id**: 创建人ID（外键）
- **status**: 状态（0-启用，1-禁用）

### 3.5 评论 (comment)
- **id**: 主键ID
- **material_id**: 资料ID（外键）
- **user_id**: 评论人ID（外键）
- **content**: 评论内容
- **parent_id**: 父评论ID（0表示一级评论）
- **create_time**: 创建时间
- **update_time**: 更新时间（自动更新）
- **is_deleted**: 是否删除（0-未删除，1-已删除）

### 3.6 下载 (download)
- **id**: 主键ID
- **user_id**: 用户ID（外键）
- **material_id**: 资料ID（外键）
- **download_time**: 下载时间
- **ip_address**: 下载IP地址
- **device_info**: 设备信息

### 3.7 收藏 (favorite)
- **id**: 主键ID
- **user_id**: 用户ID（外键）
- **material_id**: 资料ID（外键）
- **create_time**: 收藏时间
- **favorite_status**: 收藏状态（0-收藏，1-取消收藏）
- **update_time**: 更新时间（自动更新）

### 3.8 反馈 (feedback)
- **id**: 主键ID
- **reporter_id**: 反馈人ID（外键）
- **material_id**: 被反馈资料ID（外键）
- **content**: 反馈内容
- **contact_info**: 联系方式（邮箱/电话）
- **status**: 处理状态（0-待处理，1-已处理，2-已回复）
- **admin_id**: 处理人ID（外键）
- **handle_result**: 处理结果描述
- **create_time**: 反馈时间
- **handle_time**: 处理时间

### 3.9 通知 (notification)
- **id**: 主键ID
- **title**: 通知标题
- **content**: 通知内容
- **type**: 通知类型（0-系统公告，1-审核结果，2-评论通知，3-举报处理结果）
- **receiver_id**: 接收者ID（外键，为空表示全员通知）
- **create_time**: 创建时间
- **is_read**: 是否已读（0-未读，1-已读）
- **sender_id**: 发送者ID（外键，系统通知为0）
- **material_id**: 资料的ID

### 3.10 举报 (report)
- **id**: 主键ID
- **reporter_id**: 举报人ID（外键）
- **reported_user_id**: 被举报用户ID（外键）
- **material_id**: 被举报资料ID（外键）
- **comment_id**: 被举报评论ID（外键）
- **reason**: 举报原因（0-违规用户，1-违规内容，2-恶意言语，3-其他）
- **description**: 举报描述
- **status**: 处理状态（0-待处理，1-已处理，2-已驳回）
- **admin_id**: 处理人ID（外键）
- **handle_result**: 处理结果描述
- **create_time**: 举报时间
- **handle_time**: 处理时间

### 3.11 资料标签关联 (material_tag)
- **id**: 主键ID
- **material_id**: 资料ID（外键）
- **tag_id**: 标签ID（外键）
- **create_time**: 创建时间

## 4. 关系完整性约束

### 4.1 外键约束

1. **comment表**
   - `fk_comment_material`: material_id -> material.id (级联删除)
   - `fk_comment_user`: user_id -> user.id (级联删除)

2. **download表**
   - `fk_download_material`: material_id -> material.id (级联删除)
   - `fk_download_user`: user_id -> user.id (级联删除)

3. **favorite表**
   - `fk_favorite_material`: material_id -> material.id (级联删除)
   - `fk_favorite_user`: user_id -> user.id (级联删除)

4. **feedback表**
   - `fk_feedback_admin`: admin_id -> user.id (设置为NULL)
   - `fk_feedback_material`: material_id -> material.id (级联删除)
   - `fk_feedback_reporter`: reporter_id -> user.id (级联删除)

5. **material表**
   - `fk_material_category`: category_id -> category.id (限制更新)
   - `fk_material_reviewer`: reviewer_id -> user.id (设置为NULL)
   - `fk_material_uploader`: uploader_id -> user.id (级联删除)

6. **material_tag表**
   - `fk_mtag_material`: material_id -> material.id (级联删除)
   - `fk_mtag_tag`: tag_id -> tag.id (级联删除)

7. **notification表**
   - `fk_notify_receiver`: receiver_id -> user.id (级联删除)
   - `fk_notify_sender`: sender_id -> user.id (设置为NULL)

8. **report表**
   - `fk_report_admin`: admin_id -> user.id (设置为NULL)
   - `fk_report_comment`: comment_id -> comment.id (级联删除)
   - `fk_report_material`: material_id -> material.id (级联删除)
   - `fk_report_reported`: reported_user_id -> user.id (设置为NULL)
   - `fk_report_reporter`: reporter_id -> user.id (级联删除)

9. **tag表**
   - `fk_tag_creator`: create_user_id -> user.id (设置为NULL)

### 4.2 唯一约束

1. **user表**
   - `uk_username`: username (唯一)
   - `uk_email`: email (唯一)
   - `uk_phone`: phone (唯一)
   - `uk_wechat_openid`: wechat_openid (唯一)

2. **category表**
   - `uk_name`: name (唯一)

3. **tag表**
   - `uk_name`: name (唯一)

4. **favorite表**
   - `uk_user_material`: (user_id, material_id) (唯一)

5. **material_tag表**
   - `uk_material_tag`: (material_id, tag_id) (唯一)

## 5. 总结

校园共享系统包含11个核心实体，它们之间通过外键约束建立了复杂的关联关系。系统的核心是用户实体，它与其他大多数实体都有直接关联。资料实体是系统的核心业务对象，与评论、下载、收藏等操作相关联。分类和标签用于对资料进行组织和管理，提高系统的可用性。

系统通过ER关系设计，实现了以下主要功能：
- 用户管理：注册、登录、个人信息管理
- 资料管理：上传、下载、收藏、评论
- 内容审核：资料审核、举报处理
- 通知系统：系统公告、审核结果通知、评论通知
- 反馈系统：用户反馈提交与处理

这种设计既保证了数据的完整性和一致性，又为系统的功能扩展提供了良好的基础。


- USER与其他实体的关系 ：

- USER -> COMMENT (1:N)：用户发表评论
- USER -> MATERIAL (1:N)：用户上传资料
- USER -> DOWNLOAD (1:N)：用户下载资料
- USER -> FAVORITE (1:N)：用户收藏资料
- USER -> FEEDBACK (1:N)：用户提交反馈
- USER -> NOTIFICATION (1:N)：用户接收通知
- USER -> REPORT (1:N)：用户提交举报
- USER -> TAG (1:N)：用户创建标签
- MATERIAL与其他实体的关系 ：

- MATERIAL -> COMMENT (1:N)：资料有评论
- MATERIAL -> DOWNLOAD (1:N)：资料被下载
- MATERIAL -> FAVORITE (1:N)：资料被收藏
- MATERIAL -> FEEDBACK (1:N)：资料被反馈
- MATERIAL -> REPORT (1:N)：资料被举报
- MATERIAL -> NOTIFICATION (1:N)：资料关联通知
- MATERIAL -> TAG (N:M)：资料有标签（通过MATERIAL_TAG）
- 其他重要关系 ：

- CATEGORY -> MATERIAL (1:N)：分类包含资料
- COMMENT -> REPORT (1:N)：评论被举报