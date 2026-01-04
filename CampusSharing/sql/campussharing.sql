-- 创建campussharing数据库
CREATE DATABASE IF NOT EXISTS campussharing DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE campussharing;
SET FOREIGN_KEY_CHECKS = 0;
-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `parent_id` int(0) NULL DEFAULT 0 COMMENT '父分类ID（0表示顶级分类）',
  `sort_order` int(0) NULL DEFAULT 0 COMMENT '排序序号',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间（自动更新）',
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '状态：0-启用，1-禁用',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_name`(`name`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE,
  INDEX `idx_sort_order`(`sort_order`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `material_id` int(0) NOT NULL COMMENT '资料ID（关联Material表）',
  `user_id` int(0) NOT NULL COMMENT '评论人ID（关联User表）',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `parent_id` int(0) NULL DEFAULT 0 COMMENT '父评论ID（0表示一级评论）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间（自动更新）',
  `is_deleted` tinyint(0) NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_material_id`(`material_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  CONSTRAINT `fk_comment_material` FOREIGN KEY (`material_id`) REFERENCES `material` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 35 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for download
-- ----------------------------
DROP TABLE IF EXISTS `download`;
CREATE TABLE `download`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int(0) NOT NULL COMMENT '用户ID（关联User表）',
  `material_id` int(0) NOT NULL COMMENT '资料ID（关联Material表）',
  `download_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '下载时间',
  `ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '下载IP地址',
  `device_info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '设备信息',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_material_id`(`material_id`) USING BTREE,
  INDEX `idx_download_time`(`download_time`) USING BTREE,
  CONSTRAINT `fk_download_material` FOREIGN KEY (`material_id`) REFERENCES `material` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_download_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '下载记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for favorite
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int(0) NOT NULL COMMENT '用户ID（关联User表）',
  `material_id` int(0) NOT NULL COMMENT '资料ID（关联Material表）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '收藏时间',
  `favorite_status` tinyint(0) NOT NULL DEFAULT 0 COMMENT '收藏状态：0-收藏，1-取消收藏',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_material`(`user_id`, `material_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_material_id`(`material_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  CONSTRAINT `fk_favorite_material` FOREIGN KEY (`material_id`) REFERENCES `material` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for feedback
-- ----------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reporter_id` int(0) NOT NULL COMMENT '反馈人ID（关联User表）',
  `material_id` int(0) NULL DEFAULT NULL COMMENT '被反馈资料ID（关联Material表）',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '反馈内容',
  `contact_info` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式（邮箱/电话）',
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '处理状态：0-待处理，1-已处理，2-已回复',
  `admin_id` int(0) NULL DEFAULT NULL COMMENT '处理人ID（关联User表）',
  `handle_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '处理结果描述',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '反馈时间',
  `handle_time` datetime(0) NULL DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_reporter_id`(`reporter_id`) USING BTREE,
  INDEX `idx_material_id`(`material_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `fk_feedback_admin`(`admin_id`) USING BTREE,
  CONSTRAINT `fk_feedback_admin` FOREIGN KEY (`admin_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_feedback_material` FOREIGN KEY (`material_id`) REFERENCES `material` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_feedback_reporter` FOREIGN KEY (`reporter_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '反馈表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for material
-- ----------------------------
DROP TABLE IF EXISTS `material`;
CREATE TABLE `material`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '简介',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面URL',
  `file_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件URL',
  `file_size` int(0) NULL DEFAULT NULL COMMENT '文件大小（字节）',
  `file_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件类型',
  `uploader_id` int(0) NOT NULL COMMENT '上传者ID（关联User表）',
  `category_id` int(0) NOT NULL COMMENT '分类ID（关联Category表）',
  `upload_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '上传时间',
  `review_status` tinyint(0) NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-通过，2-驳回',
  `review_time` datetime(0) NULL DEFAULT NULL COMMENT '审核时间',
  `reviewer_id` int(0) NULL DEFAULT NULL COMMENT '审核人ID（关联User表）',
  `is_public` tinyint(0) NULL DEFAULT 1 COMMENT '是否公开：0-不公开，1-公开',
  `is_deleted` tinyint(0) NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '状态：0-正常，1-违规禁用',
  `download_count` int(0) NULL DEFAULT 0 COMMENT '下载次数',
  `view_count` int(0) NULL DEFAULT 0 COMMENT '浏览次数',
  `sort_order` int(0) NULL DEFAULT 0 COMMENT '排序序号',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间（自动更新）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_uploader_id`(`uploader_id`) USING BTREE,
  INDEX `idx_category_id`(`category_id`) USING BTREE,
  INDEX `idx_review_status`(`review_status`) USING BTREE,
  INDEX `idx_upload_time`(`upload_time`) USING BTREE,
  INDEX `fk_material_reviewer`(`reviewer_id`) USING BTREE,
  CONSTRAINT `fk_material_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_material_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_material_uploader` FOREIGN KEY (`uploader_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '资料表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for material_tag
-- ----------------------------
DROP TABLE IF EXISTS `material_tag`;
CREATE TABLE `material_tag`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `material_id` int(0) NOT NULL COMMENT '资料ID（关联Material表）',
  `tag_id` int(0) NOT NULL COMMENT '标签ID（关联Tag表）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_material_tag`(`material_id`, `tag_id`) USING BTREE,
  INDEX `idx_material_id`(`material_id`) USING BTREE,
  INDEX `idx_tag_id`(`tag_id`) USING BTREE,
  CONSTRAINT `fk_mtag_material` FOREIGN KEY (`material_id`) REFERENCES `material` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_mtag_tag` FOREIGN KEY (`tag_id`) REFERENCES `tag` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 39 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '资料标签关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for notification
-- ----------------------------
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知内容',
  `type` tinyint(0) NULL DEFAULT 0 COMMENT '通知类型：0-系统公告，1-审核结果，2-评论通知，3-举报处理结果',
  `receiver_id` int(0) NULL DEFAULT NULL COMMENT '接收者ID（关联User表，为空表示全员通知）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `is_read` tinyint(0) NULL DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `sender_id` int(0) NULL DEFAULT NULL COMMENT '发送者ID（关联User表，系统通知为0）',
  `material_id` int(0) NULL DEFAULT NULL COMMENT '资料的ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_receiver_id`(`receiver_id`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_is_read`(`is_read`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  INDEX `fk_notify_sender`(`sender_id`) USING BTREE,
  CONSTRAINT `fk_notify_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_notify_sender` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 51 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for report
-- ----------------------------
DROP TABLE IF EXISTS `report`;
CREATE TABLE `report`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `reporter_id` int(0) NOT NULL COMMENT '举报人ID（关联User表）',
  `reported_user_id` int(0) NULL DEFAULT NULL COMMENT '被举报用户ID（关联User表）',
  `material_id` int(0) NULL DEFAULT NULL COMMENT '被举报资料ID（关联Material表）',
  `comment_id` int(0) NULL DEFAULT NULL COMMENT '被举报评论ID（关联Comment表）',
  `reason` int(0) NOT NULL DEFAULT 0 COMMENT '举报原因：0-违规用户，1-违规内容，2-恶意言语，3-其他',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '举报描述',
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '处理状态：0-待处理，1-已处理，2-已驳回',
  `admin_id` int(0) NULL DEFAULT NULL COMMENT '处理人ID（关联User表）',
  `handle_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '处理结果描述',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '举报时间',
  `handle_time` datetime(0) NULL DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_reporter_id`(`reporter_id`) USING BTREE,
  INDEX `idx_reported_user`(`reported_user_id`) USING BTREE,
  INDEX `idx_material_id`(`material_id`) USING BTREE,
  INDEX `idx_comment_id`(`comment_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `fk_report_admin`(`admin_id`) USING BTREE,
  CONSTRAINT `fk_report_admin` FOREIGN KEY (`admin_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_report_comment` FOREIGN KEY (`comment_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_report_material` FOREIGN KEY (`material_id`) REFERENCES `material` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_report_reported` FOREIGN KEY (`reported_user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_report_reporter` FOREIGN KEY (`reporter_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '举报表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for tag
-- ----------------------------
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标签名称',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `create_user_id` int(0) NULL DEFAULT NULL COMMENT '创建人ID（关联User表）',
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '状态：0-启用，1-禁用',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_name`(`name`) USING BTREE,
  INDEX `idx_create_user`(`create_user_id`) USING BTREE,
  CONSTRAINT `fk_tag_creator` FOREIGN KEY (`create_user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '标签表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `wechat_openid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '微信OpenID',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `gender` tinyint(0) NULL DEFAULT 2 COMMENT '性别：0-男，1-女，2-未知',
  `role` tinyint(0) NULL DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员',
  `birth_date` date NULL DEFAULT NULL COMMENT '出生日期',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间（自动更新）',
  `status` tinyint(0) NULL DEFAULT 0 COMMENT '状态：0-正常，1-禁言，2-封禁',
  `last_login_time` datetime(0) NULL DEFAULT NULL COMMENT '最后登录时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE,
  UNIQUE INDEX `uk_email`(`email`) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone`) USING BTREE,
  UNIQUE INDEX `uk_wechat_openid`(`wechat_openid`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1198781606 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

USE campussharing;

-- 1. 插入User表初始化数据
-- 管理员账号：admin，密码：123456，角色：管理员（1）
INSERT INTO User (username, password, nickname, role, status, create_time, update_time)
VALUES ('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', 1, 0, NOW(), NOW())
ON DUPLICATE KEY UPDATE 
    password = VALUES(password), 
    nickname = VALUES(nickname), 
    role = VALUES(role), 
    status = VALUES(status), 
    update_time = NOW();

-- 普通用户账号：user1，密码：123456，角色：普通用户（0）
INSERT INTO User (username, password, nickname, role, status, create_time, update_time)
VALUES ('user1', 'e10adc3949ba59abbe56e057f20f883e', '张三', 0, 0, NOW(), NOW())
ON DUPLICATE KEY UPDATE 
    password = VALUES(password), 
    nickname = VALUES(nickname), 
    role = VALUES(role), 
    status = VALUES(status), 
    update_time = NOW();

-- 2. 插入Category表分类数据
INSERT INTO Category (name, parent_id, sort_order, status, create_time, update_time)
VALUES 
    ('计算机类', 0, 1, 0, NOW(), NOW()), 
    ('电子工程类', 0, 2, 0, NOW(), NOW()), 
    ('数学类', 0, 3, 0, NOW(), NOW()), 
    ('物理类', 0, 4, 0, NOW(), NOW()),
    ('语言类', 0, 5, 0, NOW(), NOW())
ON DUPLICATE KEY UPDATE 
    parent_id = VALUES(parent_id), 
    sort_order = VALUES(sort_order), 
    status = VALUES(status), 
    update_time = NOW();


-- 3. 插入Tag表标签数据
INSERT INTO Tag (name, create_user_id, status, create_time)
VALUES 
    ('2022年考研数学', 1, 0, NOW()), 
    ('2023年英语四六级', 1, 0, NOW()), 
    ('计算机二级', 1, 0, NOW()), 
    ('专业课', 1, 0, NOW()), 
    ('2024年期末复习', 1, 0, NOW()), 
    ('PS教程', 1, 0, NOW()), 
    ('Python入门', 1, 0, NOW()), 
    ('PPT制作', 1, 0, NOW()), 
    ('Excel技巧', 1, 0, NOW()), 
    ('优质资源', 1, 0, NOW()), 
    ('新手必备', 1, 0, NOW()), 
    ('免费分享', 1, 0, NOW())
ON DUPLICATE KEY UPDATE 
    create_user_id = VALUES(create_user_id), 
    status = VALUES(status), 
    create_time = VALUES(create_time);

SET FOREIGN_KEY_CHECKS = 1;
