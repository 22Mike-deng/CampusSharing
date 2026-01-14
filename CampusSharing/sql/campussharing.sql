
-- ----------------------------
-- 创建数据库
-- ----------------------------
DROP DATABASE IF EXISTS `campussharing`;
CREATE DATABASE `campussharing` CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `campussharing`;

SET NAMES utf8mb4;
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
) ENGINE = InnoDB AUTO_INCREMENT = 131 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '计算机类', 0, 1, '2025-12-21 20:58:08', '2025-12-21 21:19:57', 0);
INSERT INTO `category` VALUES (2, '电子信息类', 0, 2, '2025-12-21 20:58:08', '2025-12-21 21:20:08', 0);
INSERT INTO `category` VALUES (3, '数学类', 0, 3, '2025-12-21 20:58:08', '2025-12-21 21:20:11', 0);
INSERT INTO `category` VALUES (4, '物理学类', 0, 4, '2025-12-21 20:58:08', '2025-12-21 21:20:16', 0);
INSERT INTO `category` VALUES (5, '外语类', 0, 5, '2025-12-21 20:58:08', '2025-12-21 21:20:19', 0);
INSERT INTO `category` VALUES (6, '计算机科学与技术', 1, 101, '2025-12-21 21:28:06', '2025-12-21 21:28:06', 0);
INSERT INTO `category` VALUES (7, '软件工程', 1, 102, '2025-12-21 21:28:22', '2025-12-21 21:28:22', 0);
INSERT INTO `category` VALUES (8, '网络工程', 1, 103, '2025-12-21 21:28:38', '2025-12-21 21:28:38', 0);
INSERT INTO `category` VALUES (9, '信息安全', 1, 104, '2025-12-21 21:29:01', '2025-12-21 21:29:01', 0);
INSERT INTO `category` VALUES (10, '物联网工程', 1, 105, '2025-12-21 21:29:17', '2025-12-21 21:29:17', 0);
INSERT INTO `category` VALUES (11, '数字媒体技术', 1, 106, '2025-12-21 21:29:34', '2025-12-21 21:29:34', 0);
INSERT INTO `category` VALUES (12, '智能科学与技术', 1, 107, '2025-12-21 21:29:57', '2025-12-21 21:29:57', 0);
INSERT INTO `category` VALUES (13, '空间信息与数字技术', 1, 108, '2025-12-21 21:30:11', '2025-12-21 21:30:11', 0);
INSERT INTO `category` VALUES (14, '电子与计算机工程', 1, 109, '2025-12-21 21:30:29', '2025-12-21 21:30:29', 0);
INSERT INTO `category` VALUES (15, '数据科学与大数据技术', 1, 110, '2025-12-21 21:30:41', '2025-12-21 21:30:41', 0);
INSERT INTO `category` VALUES (16, '网络空间安全', 1, 111, '2025-12-21 21:30:58', '2025-12-21 21:30:58', 0);
INSERT INTO `category` VALUES (17, '新媒体技术', 1, 112, '2025-12-21 21:31:09', '2025-12-21 21:31:09', 0);
INSERT INTO `category` VALUES (18, '电影制作', 1, 113, '2025-12-21 21:31:30', '2025-12-21 21:31:30', 0);
INSERT INTO `category` VALUES (19, '保密技术', 1, 114, '2025-12-21 21:31:46', '2025-12-21 21:31:46', 0);
INSERT INTO `category` VALUES (20, '服务科学与工程', 1, 115, '2025-12-21 21:32:00', '2025-12-21 21:32:00', 0);
INSERT INTO `category` VALUES (21, '虚拟现实技术', 1, 116, '2025-12-21 21:32:12', '2025-12-21 21:32:12', 0);
INSERT INTO `category` VALUES (22, '区块链工程', 1, 117, '2025-12-21 21:32:24', '2025-12-21 21:32:24', 0);
INSERT INTO `category` VALUES (23, '密码科学与技术', 1, 118, '2025-12-21 21:32:37', '2025-12-21 21:32:37', 0);
INSERT INTO `category` VALUES (24, '工业软件', 1, 119, '2025-12-21 21:32:50', '2025-12-21 21:32:50', 0);
INSERT INTO `category` VALUES (25, '电子信息工程', 2, 201, '2025-12-21 21:33:33', '2025-12-21 21:33:33', 0);
INSERT INTO `category` VALUES (26, '电子科学与技术', 2, 202, '2025-12-21 21:33:45', '2025-12-21 21:33:45', 0);
INSERT INTO `category` VALUES (27, '通信工程', 2, 203, '2025-12-21 21:34:01', '2025-12-21 21:34:01', 0);
INSERT INTO `category` VALUES (28, '微电子科学与工程', 2, 204, '2025-12-21 21:34:15', '2025-12-21 21:34:15', 0);
INSERT INTO `category` VALUES (29, '光电信息科学与工程', 2, 205, '2025-12-21 21:34:31', '2025-12-21 21:34:31', 0);
INSERT INTO `category` VALUES (30, '信息工程', 2, 206, '2025-12-21 21:34:47', '2025-12-21 21:34:47', 0);
INSERT INTO `category` VALUES (31, '广播电视工程', 2, 207, '2025-12-21 21:35:02', '2025-12-21 21:35:02', 0);
INSERT INTO `category` VALUES (32, '水声工程', 2, 208, '2025-12-21 21:35:18', '2025-12-21 21:35:18', 0);
INSERT INTO `category` VALUES (33, '电子封装技术', 2, 209, '2025-12-21 21:35:31', '2025-12-21 21:35:31', 0);
INSERT INTO `category` VALUES (34, '集成电路设计与集成系统', 2, 210, '2025-12-21 21:36:18', '2025-12-21 21:36:18', 0);
INSERT INTO `category` VALUES (35, '医学信息工程', 2, 211, '2025-12-21 21:36:37', '2025-12-21 21:36:37', 0);
INSERT INTO `category` VALUES (36, '电磁场与无线技术', 2, 212, '2025-12-21 21:36:59', '2025-12-21 21:36:59', 0);
INSERT INTO `category` VALUES (37, '电波传播与天线', 2, 213, '2025-12-21 21:37:20', '2025-12-21 21:37:20', 0);
INSERT INTO `category` VALUES (38, '电子信息科学与技术', 2, 214, '2025-12-21 21:37:39', '2025-12-21 21:37:39', 0);
INSERT INTO `category` VALUES (39, '电信工程及管理', 2, 215, '2025-12-21 21:37:55', '2025-12-21 21:37:55', 0);
INSERT INTO `category` VALUES (40, '应用电子技术教育', 2, 216, '2025-12-21 21:38:19', '2025-12-21 21:38:19', 0);
INSERT INTO `category` VALUES (41, '人工智能', 2, 217, '2025-12-21 21:38:32', '2025-12-21 21:38:32', 0);
INSERT INTO `category` VALUES (42, '海洋信息工程', 2, 218, '2025-12-21 21:38:45', '2025-12-21 21:38:45', 0);
INSERT INTO `category` VALUES (43, '柔性电子学', 2, 220, '2025-12-21 21:39:18', '2025-12-21 21:39:18', 0);
INSERT INTO `category` VALUES (44, '智能测控工程', 2, 219, '2025-12-21 21:39:32', '2025-12-21 21:39:32', 0);
INSERT INTO `category` VALUES (45, '智能视觉工程', 2, 221, '2025-12-21 21:39:42', '2025-12-21 21:39:42', 0);
INSERT INTO `category` VALUES (46, '智能视听工程', 2, 212, '2025-12-21 21:39:53', '2025-12-21 21:39:53', 0);
INSERT INTO `category` VALUES (47, '数学与应用数学', 3, 301, '2025-12-21 21:41:31', '2025-12-21 21:41:31', 0);
INSERT INTO `category` VALUES (48, '信息与计算科学', 3, 302, '2025-12-21 21:41:46', '2025-12-21 21:41:46', 0);
INSERT INTO `category` VALUES (49, '数理基础科学', 3, 303, '2025-12-21 21:42:03', '2025-12-21 21:42:03', 0);
INSERT INTO `category` VALUES (50, '数据计算及应用', 3, 304, '2025-12-21 21:42:21', '2025-12-21 21:42:21', 0);
INSERT INTO `category` VALUES (51, '物理学', 4, 401, '2025-12-21 21:42:39', '2025-12-21 21:42:39', 0);
INSERT INTO `category` VALUES (52, '应用物理学', 4, 402, '2025-12-21 21:42:49', '2025-12-21 21:42:49', 0);
INSERT INTO `category` VALUES (53, '声学', 4, 403, '2025-12-21 21:43:02', '2025-12-21 21:43:02', 0);
INSERT INTO `category` VALUES (54, '系统科学与工程', 4, 404, '2025-12-21 21:43:16', '2025-12-21 21:43:16', 0);
INSERT INTO `category` VALUES (55, '量子信息科学', 4, 405, '2025-12-21 21:43:30', '2025-12-21 21:43:30', 0);
INSERT INTO `category` VALUES (56, '英语', 5, 501, '2025-12-21 21:45:12', '2025-12-21 21:45:12', 0);
INSERT INTO `category` VALUES (57, '俄语', 5, 502, '2025-12-21 21:45:30', '2025-12-21 21:45:30', 0);
INSERT INTO `category` VALUES (58, '德语', 5, 503, '2025-12-21 21:45:43', '2025-12-21 21:45:43', 0);
INSERT INTO `category` VALUES (59, '法语', 5, 504, '2025-12-21 21:46:01', '2025-12-21 21:46:01', 0);
INSERT INTO `category` VALUES (60, '西班牙语', 5, 505, '2025-12-21 21:46:13', '2025-12-21 21:46:13', 0);
INSERT INTO `category` VALUES (61, '阿拉伯语', 5, 506, '2025-12-21 21:46:30', '2025-12-21 21:46:30', 0);
INSERT INTO `category` VALUES (62, '日语', 5, 508, '2025-12-21 21:46:40', '2025-12-21 21:47:14', 0);
INSERT INTO `category` VALUES (63, '朝鲜语', 5, 507, '2025-12-21 21:47:07', '2025-12-21 21:47:07', 0);
INSERT INTO `category` VALUES (64, '葡萄牙语', 5, 509, '2025-12-21 21:47:42', '2025-12-21 21:47:42', 0);
INSERT INTO `category` VALUES (65, '意大利语', 5, 510, '2025-12-21 21:47:53', '2025-12-21 21:47:53', 0);
INSERT INTO `category` VALUES (66, '工商管理类', 0, 6, '2025-12-21 21:49:41', '2025-12-21 21:49:41', 0);
INSERT INTO `category` VALUES (67, '工商管理', 66, 601, '2025-12-21 21:50:16', '2025-12-21 21:50:16', 0);
INSERT INTO `category` VALUES (68, '市场营销', 66, 602, '2025-12-21 21:50:27', '2025-12-21 21:50:27', 0);
INSERT INTO `category` VALUES (69, '会计学', 66, 603, '2025-12-21 21:50:39', '2025-12-21 21:50:39', 0);
INSERT INTO `category` VALUES (70, '财务管理', 66, 604, '2025-12-21 21:50:47', '2025-12-21 21:50:47', 0);
INSERT INTO `category` VALUES (71, '国际商务', 66, 605, '2025-12-21 21:50:57', '2025-12-21 21:50:57', 0);
INSERT INTO `category` VALUES (72, '人力资源管理', 66, 606, '2025-12-21 21:51:10', '2025-12-21 21:51:10', 0);
INSERT INTO `category` VALUES (73, '审计学', 66, 607, '2025-12-21 21:51:19', '2025-12-21 21:51:19', 0);
INSERT INTO `category` VALUES (74, '资产评估', 66, 608, '2025-12-21 21:51:29', '2025-12-21 21:51:41', 0);
INSERT INTO `category` VALUES (75, '物业管理', 66, 610, '2025-12-21 21:51:54', '2025-12-21 21:51:54', 0);
INSERT INTO `category` VALUES (76, '文化产业管理', 66, 611, '2025-12-21 21:52:03', '2025-12-21 21:52:03', 0);
INSERT INTO `category` VALUES (77, '劳动关系', 66, 609, '2025-12-21 21:52:52', '2025-12-21 21:52:52', 0);
INSERT INTO `category` VALUES (78, '体育经济与管理', 66, 612, '2025-12-21 21:53:14', '2025-12-21 21:53:14', 0);
INSERT INTO `category` VALUES (79, '财务会计教育', 66, 613, '2025-12-21 21:53:27', '2025-12-21 21:53:27', 0);
INSERT INTO `category` VALUES (80, '市场营销教育', 66, 614, '2025-12-21 21:53:44', '2025-12-21 21:53:44', 0);
INSERT INTO `category` VALUES (81, '电子商务类', 0, 7, '2025-12-21 21:54:12', '2025-12-21 21:54:12', 0);
INSERT INTO `category` VALUES (82, '电子商务', 81, 701, '2025-12-21 21:54:28', '2025-12-21 21:54:28', 0);
INSERT INTO `category` VALUES (83, '电子商务及法律', 81, 702, '2025-12-21 21:54:39', '2025-12-21 21:54:39', 0);
INSERT INTO `category` VALUES (84, '跨境电子商务', 81, 703, '2025-12-21 21:54:48', '2025-12-21 21:54:48', 0);
INSERT INTO `category` VALUES (85, '旅游管理类', 0, 8, '2025-12-21 21:55:24', '2025-12-21 21:55:24', 0);
INSERT INTO `category` VALUES (86, '旅游管理', 85, 801, '2025-12-21 21:55:37', '2025-12-21 21:55:37', 0);
INSERT INTO `category` VALUES (87, '酒店管理', 85, 802, '2025-12-21 21:55:48', '2025-12-21 21:55:48', 0);
INSERT INTO `category` VALUES (88, '会展经济与管理', 85, 803, '2025-12-21 21:56:00', '2025-12-21 21:56:00', 0);
INSERT INTO `category` VALUES (89, '旅游管理与服务教育', 85, 805, '2025-12-21 21:56:13', '2025-12-21 21:56:13', 0);
INSERT INTO `category` VALUES (90, '国际邮轮管理', 85, 804, '2025-12-21 21:56:26', '2025-12-21 21:56:26', 0);
INSERT INTO `category` VALUES (91, '音乐与舞蹈学类', 0, 9, '2025-12-21 21:57:02', '2025-12-21 21:57:02', 0);
INSERT INTO `category` VALUES (92, '音乐表演', 91, 901, '2025-12-21 21:57:19', '2025-12-21 21:57:19', 0);
INSERT INTO `category` VALUES (93, '音乐学', 91, 902, '2025-12-21 21:57:40', '2025-12-21 21:57:40', 0);
INSERT INTO `category` VALUES (94, '作曲与作曲技术理论', 91, 903, '2025-12-21 21:57:52', '2025-12-21 21:57:52', 0);
INSERT INTO `category` VALUES (95, '舞蹈表演', 91, 904, '2025-12-21 21:58:05', '2025-12-21 21:58:05', 0);
INSERT INTO `category` VALUES (96, '舞蹈学', 91, 905, '2025-12-21 21:58:16', '2025-12-21 21:58:16', 0);
INSERT INTO `category` VALUES (97, '流行音乐', 91, 906, '2025-12-21 21:58:29', '2025-12-21 21:58:29', 0);
INSERT INTO `category` VALUES (98, '音乐治疗', 91, 907, '2025-12-21 21:58:45', '2025-12-21 21:58:45', 0);
INSERT INTO `category` VALUES (99, '流行舞蹈', 91, 908, '2025-12-21 21:59:00', '2025-12-21 21:59:00', 0);
INSERT INTO `category` VALUES (100, '音乐科技', 91, 909, '2025-12-21 21:59:14', '2025-12-21 21:59:14', 0);
INSERT INTO `category` VALUES (101, '舞蹈编导', 91, 911, '2025-12-21 21:59:50', '2025-12-21 21:59:50', 0);
INSERT INTO `category` VALUES (102, '冰雪舞蹈表演', 91, 910, '2025-12-21 22:00:06', '2025-12-21 22:00:06', 0);
INSERT INTO `category` VALUES (103, '戏剧与影视学类', 0, 10, '2025-12-21 22:00:27', '2025-12-21 22:00:27', 0);
INSERT INTO `category` VALUES (104, '表演', 103, 1000, '2025-12-21 22:01:09', '2025-12-21 22:01:09', 0);
INSERT INTO `category` VALUES (105, '戏剧学', 103, 1001, '2025-12-21 22:01:25', '2025-12-21 22:01:25', 0);
INSERT INTO `category` VALUES (106, '电影学', 103, 1002, '2025-12-21 22:01:40', '2025-12-21 22:01:40', 0);
INSERT INTO `category` VALUES (107, '戏剧影视文学', 103, 1003, '2025-12-21 22:01:52', '2025-12-21 22:01:52', 0);
INSERT INTO `category` VALUES (108, '广播电视编导', 103, 1004, '2025-12-21 22:02:08', '2025-12-21 22:02:08', 0);
INSERT INTO `category` VALUES (109, '戏剧影视导演', 103, 1005, '2025-12-21 22:02:23', '2025-12-21 22:02:23', 0);
INSERT INTO `category` VALUES (110, '戏剧影视美术设计', 103, 1006, '2025-12-21 22:02:39', '2025-12-21 22:02:39', 0);
INSERT INTO `category` VALUES (111, '录音艺术', 103, 1007, '2025-12-21 22:02:50', '2025-12-21 22:02:50', 0);
INSERT INTO `category` VALUES (112, '播音与主持艺术', 103, 1009, '2025-12-21 22:03:00', '2025-12-21 22:03:00', 0);
INSERT INTO `category` VALUES (113, '动画', 103, 1010, '2025-12-21 22:03:15', '2025-12-21 22:03:15', 0);
INSERT INTO `category` VALUES (114, '影视摄影与制作', 103, 1008, '2025-12-21 22:03:36', '2025-12-21 22:03:36', 0);
INSERT INTO `category` VALUES (115, '影视技术', 103, 1011, '2025-12-21 22:03:54', '2025-12-21 22:03:54', 0);
INSERT INTO `category` VALUES (116, '戏剧教育', 103, 1012, '2025-12-21 22:04:05', '2025-12-21 22:04:05', 0);
INSERT INTO `category` VALUES (117, '曲艺', 103, 1013, '2025-12-21 22:04:17', '2025-12-21 22:04:17', 0);
INSERT INTO `category` VALUES (118, '音乐剧', 103, 1014, '2025-12-21 22:04:27', '2025-12-21 22:04:27', 0);
INSERT INTO `category` VALUES (119, '数字戏剧', 103, 1015, '2025-12-21 22:04:41', '2025-12-21 22:04:41', 0);
INSERT INTO `category` VALUES (120, '数字演艺设计', 103, 1016, '2025-12-21 22:04:53', '2025-12-21 22:04:53', 0);
INSERT INTO `category` VALUES (121, '智能影像艺术', 103, 1017, '2025-12-21 22:05:11', '2025-12-21 22:05:18', 0);
INSERT INTO `category` VALUES (122, '综合类', 0, 0, '2025-12-21 22:10:08', '2025-12-21 22:10:08', 0);
INSERT INTO `category` VALUES (123, '文学小说-w', 122, 9000, '2025-12-21 22:11:08', '2025-12-21 22:11:33', 0);
INSERT INTO `category` VALUES (124, '音乐-y', 122, 9003, '2025-12-21 22:12:59', '2025-12-23 12:08:44', 0);
INSERT INTO `category` VALUES (125, '视频-s', 122, 9002, '2025-12-21 22:13:41', '2025-12-23 12:08:39', 0);
INSERT INTO `category` VALUES (126, '思政类', 0, 11, '2025-12-21 22:36:56', '2025-12-23 11:34:27', 0);
INSERT INTO `category` VALUES (127, '科学社会主义', 126, 1101, '2025-12-21 22:37:21', '2025-12-21 22:37:21', 0);
INSERT INTO `category` VALUES (128, '马克思主义理论', 126, 1102, '2025-12-21 22:37:36', '2025-12-21 22:37:36', 0);
INSERT INTO `category` VALUES (129, '思想政治教育', 126, 1103, '2025-12-21 22:37:49', '2025-12-21 22:37:49', 0);
INSERT INTO `category` VALUES (130, '中国共产党历史', 126, 1104, '2025-12-21 22:38:01', '2025-12-21 22:38:01', 0);
INSERT INTO `category` VALUES (131, '软考-r', 122, 9001, '2025-12-23 12:08:35', '2025-12-23 12:08:35', 0);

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
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment
-- ----------------------------
INSERT INTO `comment` VALUES (35, 32, 1198781608, '好看', 0, '2025-12-23 04:25:46', '2025-12-23 04:35:06', 0);
INSERT INTO `comment` VALUES (36, 32, 1198781609, '回复@微信用户：确实是一篇好看的小说', 35, '2025-12-23 04:35:06', '2025-12-23 04:35:06', 1);
INSERT INTO `comment` VALUES (37, 34, 1198781609, '1', 0, '2025-12-23 04:55:48', '2025-12-23 04:55:53', 1);
INSERT INTO `comment` VALUES (38, 34, 1198781609, '回复@微信用户：1', 37, '2025-12-23 04:55:53', '2025-12-23 04:55:53', 1);
INSERT INTO `comment` VALUES (39, 34, 1198781609, '1', 0, '2025-12-23 04:56:01', '2025-12-23 04:56:06', 1);
INSERT INTO `comment` VALUES (40, 34, 1198781609, '回复@微信用户：1', 39, '2025-12-23 04:56:06', '2025-12-23 04:56:06', 1);
INSERT INTO `comment` VALUES (41, 34, 1198781608, '1', 0, '2025-12-24 11:09:42', '2025-12-24 11:09:42', 1);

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
-- Records of download
-- ----------------------------
INSERT INTO `download` VALUES (13, 1198781609, 32, '2025-12-23 04:36:16', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/2.01.2511212 MicroMessenger/8.0.5 Language/zh_CN webview/ hash/1914788228 sid/JhPXkJPwBf');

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
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of favorite
-- ----------------------------
INSERT INTO `favorite` VALUES (8, 1198781608, 32, '2025-12-23 04:25:53', 0, '2025-12-23 04:25:53');
INSERT INTO `favorite` VALUES (9, 1198781609, 32, '2025-12-23 04:36:34', 0, '2025-12-23 04:36:34');
INSERT INTO `favorite` VALUES (10, 1198781609, 34, '2025-12-23 04:56:12', 0, '2025-12-23 04:56:12');
INSERT INTO `favorite` VALUES (11, 1198781609, 33, '2025-12-23 04:56:17', 0, '2025-12-23 04:56:17');
INSERT INTO `favorite` VALUES (12, 1198781608, 34, '2025-12-24 11:09:39', 0, '2025-12-24 11:09:39');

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
-- Records of feedback
-- ----------------------------
INSERT INTO `feedback` VALUES (3, 1198781609, NULL, '请增加一些分类', '2644073630@qq.com', 1, 1198781606, 'OK，已处理', '2025-12-23 04:54:21', '2025-12-23 04:54:50');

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
  `file_size` int(  0) NULL DEFAULT NULL COMMENT '文件大小（字节）',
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
) ENGINE = InnoDB AUTO_INCREMENT = 35 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '资料表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of material
-- ----------------------------
INSERT INTO `material` VALUES (25, '霸王枪', '霸王枪，测试测试', '/document/2025/12/21/e9ffb5e9-338c-4fbf-927d-f03c1c0fe04e.png', '/document/2025/12/21/05a70f29-2952-4808-ba8c-bc5236943436.txt', 407924, '文本文件', 1198781608, 123, '2025-12-21 14:22:23', 1, '2025-12-23 12:24:39', 1198781606, 1, 0, 0, 0, 0, 0, '2025-12-21 14:22:23', '2025-12-23 12:24:39');
INSERT INTO `material` VALUES (26, '霸王枪1', '111111', '/document/2025/12/21/9849bc1f-dffd-4e48-800d-b31d7c86ceec.png', '/document/2025/12/22/6428d448-4026-4c04-b717-afe45a5b1f0b.txt', 407924, 'txt', 1198781608, 123, '2025-12-21 23:00:33', 2, '2025-12-23 12:24:30', 1198781606, 1, 0, 0, 0, 0, 0, '2025-12-21 23:00:33', '2025-12-23 12:24:30');
INSERT INTO `material` VALUES (27, '飞鹰', '飞鹰2025', '/document/2025/12/21/c3217b3a-7023-4e73-bf2a-12f7652c861c.png', '/document/2025/12/21/83f08c23-a661-44fc-9458-d6eadcc3ea74.txt', 569688, 'txt', 1198781608, 123, '2025-12-21 23:51:28', 2, '2025-12-23 12:24:30', 1198781606, 1, 0, 0, 0, 0, 0, '2025-12-21 23:51:28', '2025-12-23 12:24:30');
INSERT INTO `material` VALUES (32, '九月鹰飞', '九月鹰飞', '/document/2025/12/22/1caf6083-f855-4106-8b5d-2580c0d70e19.png', '/document/2025/12/22/224c9853-8960-40e2-bb60-d29242d218e7.txt', 569688, 'txt', 1198781608, 123, '2025-12-22 00:36:30', 1, '2025-12-23 12:24:39', 1198781606, 1, 0, 0, 1, 6, 0, '2025-12-22 00:36:30', '2025-12-23 12:56:49');
INSERT INTO `material` VALUES (33, '软件工程', '软件工程', '/document/2025/12/23/80b2e812-c66c-4c60-b8ea-2007ffb1132e.png', '/document/2025/12/23/df78c3eb-949b-419f-9caa-d25f4608c6d0.pdf', 384458, 'pdf', 1198781609, 7, '2025-12-23 12:37:58', 1, '2025-12-23 12:40:29', 1198781606, 1, 0, 0, 0, 1, 0, '2025-12-23 12:37:58', '2025-12-23 12:56:13');
INSERT INTO `material` VALUES (34, '2025年软考题库50题选择题（含答案）', '2025年软考题库50题选择题（含答案）', '/document/2025/12/23/44ca8514-c003-4ef9-b124-2e164b94f7b2.png', '/document/2025/12/23/e68bd7f1-b70c-4138-8071-c784fafc3dac.pdf', 248801, 'pdf', 1198781609, 131, '2025-12-23 12:39:17', 1, '2025-12-23 12:40:21', 1198781606, 1, 0, 0, 0, 3, 0, '2025-12-23 12:39:17', '2025-12-24 19:09:34');
INSERT INTO `material` VALUES (35, '视频剪辑教程', '视频剪辑教程', '/document/2025/12/23/7368c750-8dfe-4e37-9e7f-2c9aacca9048.png', '/document/2025/12/23/d3bd69e7-dab5-49ad-9fec-c0de84be31c9.mp4', 16650411, 'mp4', 1198781609, 125, '2025-12-23 12:58:39', 1, '2025-12-23 12:59:47', 1198781606, 1, 0, 0, 0, 1, 0, '2025-12-23 12:58:39', '2025-12-23 13:00:15');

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
) ENGINE = InnoDB AUTO_INCREMENT = 55 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '资料标签关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of material_tag
-- ----------------------------
INSERT INTO `material_tag` VALUES (43, 25, 41, '2025-12-21 14:56:36');
INSERT INTO `material_tag` VALUES (47, 27, 41, '2025-12-21 16:33:01');
INSERT INTO `material_tag` VALUES (49, 32, 41, '2025-12-21 16:37:00');
INSERT INTO `material_tag` VALUES (50, 32, 42, '2025-12-21 16:37:00');
INSERT INTO `material_tag` VALUES (51, 26, 42, '2025-12-21 16:58:42');
INSERT INTO `material_tag` VALUES (52, 26, 41, '2025-12-21 16:58:42');
INSERT INTO `material_tag` VALUES (53, 33, 43, '2025-12-23 04:37:58');
INSERT INTO `material_tag` VALUES (54, 34, 44, '2025-12-23 04:39:17');
INSERT INTO `material_tag` VALUES (55, 35, 45, '2025-12-23 04:58:39');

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
) ENGINE = InnoDB AUTO_INCREMENT = 66 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通知表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notification
-- ----------------------------
INSERT INTO `notification` VALUES (51, '资料审核结果：驳回', '驳回，内容不符合规范', 1, 1198781608, '2025-12-23 12:24:30', 2, 1198781606, NULL);
INSERT INTO `notification` VALUES (52, '资料审核结果：驳回', '驳回，内容不符合规范', 1, 1198781608, '2025-12-23 12:24:30', 2, 1198781606, NULL);
INSERT INTO `notification` VALUES (53, '资料审核结果：通过', '通过', 1, 1198781608, '2025-12-23 12:24:39', 2, 1198781606, NULL);
INSERT INTO `notification` VALUES (54, '资料审核结果：通过', '通过', 1, 1198781608, '2025-12-23 12:24:39', 2, 1198781606, NULL);
INSERT INTO `notification` VALUES (55, '用户：微信用户评论了您的九月鹰飞', '好看', 2, 1198781608, '2025-12-23 04:25:46', 2, 1198781608, 32);
INSERT INTO `notification` VALUES (56, '用户：wx_user_1766464475629回复了您在九月鹰飞的评论', '回复@微信用户：确实是一篇好看的小说', 3, 1198781608, '2025-12-23 04:35:06', 0, 1198781609, 32);
INSERT INTO `notification` VALUES (57, '资料审核结果：通过', '2025年软考题库50题选择题（含答案），通过', 1, 1198781609, '2025-12-23 12:40:20', 1, 1198781606, 34);
INSERT INTO `notification` VALUES (58, '资料审核结果：通过', '通过', 1, 1198781609, '2025-12-23 12:40:29', 1, 1198781606, NULL);
INSERT INTO `notification` VALUES (59, '你举报处理结果是已驳回', '您举报的评论内容：好看，处理结果：正常评论', 4, 1198781609, '2025-12-23 04:51:18', 1, 1198781606, NULL);
INSERT INTO `notification` VALUES (60, '反馈结果', 'OK，已处理', 0, 1198781609, '2025-12-23 04:54:51', 0, 1198781606, NULL);
INSERT INTO `notification` VALUES (61, '用户：微信用户评论了您的2025年软考题库50题选择题（含答案）', '1', 2, 1198781609, '2025-12-23 04:55:48', 0, 1198781609, 34);
INSERT INTO `notification` VALUES (62, '用户：wx_user_1766464475629回复了您在2025年软考题库50题选择题（含答案）的评论', '回复@微信用户：1', 3, 1198781609, '2025-12-23 04:55:53', 0, 1198781609, 34);
INSERT INTO `notification` VALUES (63, '用户：微信用户评论了您的2025年软考题库50题选择题（含答案）', '1', 2, 1198781609, '2025-12-23 04:56:01', 0, 1198781609, 34);
INSERT INTO `notification` VALUES (64, '用户：wx_user_1766464475629回复了您在2025年软考题库50题选择题（含答案）的评论', '回复@微信用户：1', 3, 1198781609, '2025-12-23 04:56:06', 0, 1198781609, 34);
INSERT INTO `notification` VALUES (65, '资料审核结果：通过', '视频剪辑教程，通过', 1, 1198781609, '2025-12-23 12:59:46', 0, 1198781606, 35);
INSERT INTO `notification` VALUES (66, '用户：微信用户评论了您的2025年软考题库50题选择题（含答案）', '1', 2, 1198781609, '2025-12-24 11:09:42', 0, 1198781608, 34);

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
-- Records of report
-- ----------------------------
INSERT INTO `report` VALUES (5, 1198781609, NULL, NULL, 35, 301, '', 2, 1198781606, '正常评论', '2025-12-23 12:41:27', '2025-12-23 04:51:17');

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
) ENGINE = InnoDB AUTO_INCREMENT = 45 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '标签表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tag
-- ----------------------------
INSERT INTO `tag` VALUES (29, '2022年考研数学', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (30, '2023年英语四六级', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (31, '计算机二级', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (32, '专业课', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (33, '2024年期末复习', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (34, 'PS教程', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (35, 'Python入门', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (36, 'PPT制作', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (37, 'Excel技巧', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (38, '优质资源', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (39, '新手必备', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (40, '免费分享', '2025-12-21 20:58:08', 1, 0);
INSERT INTO `tag` VALUES (41, '文学小说', '2025-12-21 14:22:14', 1198781608, 0);
INSERT INTO `tag` VALUES (42, '中国文学', '2025-12-21 16:36:54', 1198781608, 0);
INSERT INTO `tag` VALUES (43, '软件工程', '2025-12-23 04:37:52', 1198781609, 0);
INSERT INTO `tag` VALUES (44, '2025年软考', '2025-12-23 04:39:10', 1198781609, 0);
INSERT INTO `tag` VALUES (45, '视频剪辑', '2025-12-23 04:58:20', 1198781609, 0);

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
) ENGINE = InnoDB AUTO_INCREMENT = 1198781609 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1198781606, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', '/default-avatar/3d108992-e03e-4f76-8b6c-a353ae2ba4d4_2025_0013.png', NULL, NULL, NULL, 0, 1, '2025-12-19', '2025-12-21 20:58:08', '2025-12-21 13:27:07', 0, '2025-12-24 11:12:57');
INSERT INTO `user` VALUES (1198781607, 'user1', 'e10adc3949ba59abbe56e057f20f883e', '张三', '/default-avatar/396dead7-1d5a-4553-9040-7da1d3918c57_2025_0004.png', NULL, NULL, NULL, 0, 0, '2025-12-21', '2025-12-21 20:58:08', '2025-12-21 13:27:02', 0, NULL);
INSERT INTO `user` VALUES (1198781608, 'wx_user_1766326646427', 'e10adc3949ba59abbe56e057f20f883e', '微信用户', '/avatar/4a4277c7-28bc-4aec-8402-0d7bd031dff0.png', 'oVv3865RW0A8b4hvUgSEHRmdWf_o', '3291614511@qq.com', NULL, 0, 0, '2006-08-11', '2025-12-21 14:17:26', '2025-12-21 14:20:15', 0, '2025-12-24 11:09:19');
INSERT INTO `user` VALUES (1198781609, 'wx_user_1766464475629', 'e10adc3949ba59abbe56e057f20f883e', '微信用户', '/avatar/a197f720-3856-44b2-8f1b-cec49f930892.png', 'oVv386z6tW9e-PhlV7D7ACM3UtMc', NULL, NULL, 0, 0, '2010-12-23', '2025-12-23 04:34:36', '2025-12-23 04:35:49', 0, '2025-12-23 04:34:36');

SET FOREIGN_KEY_CHECKS = 1;
