/*
 Navicat Premium Data Transfer

 Source Server         : qzbm生产
 Source Server Type    : MySQL
 Source Server Version : 80036 (8.0.36)
 Source Host           : rm-uf68v47n392o851zn.mysql.rds.aliyuncs.com:3306
 Source Schema         : emode

 Target Server Type    : MySQL
 Target Server Version : 80036 (8.0.36)
 File Encoding         : 65001

 Date: 04/01/2026 14:38:02
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for auth_permission
-- ----------------------------
DROP TABLE IF EXISTS `auth_permission`;
CREATE TABLE `auth_permission`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '上级ID，一级菜单为0',
  `menu_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单名称',
  `menu_path` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单path',
  `menu_url` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '菜单URL',
  `permissions` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '授权(多个用逗号分隔，如：sys:user:list,sys:user:save)',
  `menu_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型：目录、按钮、菜单',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除-1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统权限详细记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of auth_permission
-- ----------------------------
INSERT INTO `auth_permission` VALUES (1, 0, '机构管理', 'org', '', '', 'Directory', 'table', 1, 1);
INSERT INTO `auth_permission` VALUES (2, 0, '课程管理', 'course', '', '', 'Directory', 'documentation', 2, 1);
INSERT INTO `auth_permission` VALUES (3, 0, '售课核销', 'sale', '', '', 'Directory', 'shopping', 3, 1);
INSERT INTO `auth_permission` VALUES (4, 0, '家校一体', 'edu', '', '', 'Directory', 'wechat', 4, 1);
INSERT INTO `auth_permission` VALUES (5, 0, '学生端管理', 'stu', '', '', 'Directory', 'peoples', 5, 1);
INSERT INTO `auth_permission` VALUES (6, 0, '运营管理', 'operate', '', '', 'Directory', 'dashboard', 6, 1);
INSERT INTO `auth_permission` VALUES (7, 0, '系统管理', 'system', '', '', 'Directory', 'system', 7, 1);
INSERT INTO `auth_permission` VALUES (100, 1, '学生管理', 'stu', '/org/stu/index', 'org:stu:list', 'Menu', NULL, 1, 1);
INSERT INTO `auth_permission` VALUES (101, 1, '家长管理', 'patriarch', '/org/patriarch/index', 'org:patriarch:list', 'Menu', NULL, 2, 1);
INSERT INTO `auth_permission` VALUES (102, 1, '教师管理', 'tea', '/org/tea/index', 'org:tea:list', 'Menu', NULL, 3, 1);
INSERT INTO `auth_permission` VALUES (103, 1, '教室管理', 'room', '/org/room/index', 'org:room:list', 'Menu', NULL, 4, 1);
INSERT INTO `auth_permission` VALUES (104, 1, '校区管理', 'school', '/org/school/index', 'org:school:list', 'Menu', NULL, 5, 1);
INSERT INTO `auth_permission` VALUES (105, 2, '待核销管理', 'class', '/course/class/index', 'course:class:list', 'Menu', NULL, 1, 1);
INSERT INTO `auth_permission` VALUES (106, 2, '班级管理', 'grade', '/course/grade/index', 'course:grade:list', 'Menu', NULL, 2, 1);
INSERT INTO `auth_permission` VALUES (107, 2, '课表管理', 'schedule', '/course/schedule/index', 'course:schedule:list', 'Menu', NULL, 3, 1);
INSERT INTO `auth_permission` VALUES (108, 2, '上课管理', 'up', '/course/up/index', 'course:up:list', 'Menu', NULL, 4, 1);
INSERT INTO `auth_permission` VALUES (109, 2, '缺课管理', 'lack', '/course/lack/index', 'course:lack:list', 'Menu', NULL, 5, 1);
INSERT INTO `auth_permission` VALUES (110, 2, '补课管理', 'repair', '/course/repair/index', 'course:repair:list', 'Menu', NULL, 6, 1);
INSERT INTO `auth_permission` VALUES (111, 3, '商品管理', 'product', '/sale/product/index', 'sale:product:list', 'Menu', NULL, 1, 1);
INSERT INTO `auth_permission` VALUES (112, 3, '订单管理', 'order', '/sale/order/index', 'sale:order:list', 'Menu', NULL, 2, 1);
INSERT INTO `auth_permission` VALUES (113, 3, '线下收款', 'patch', '/sale/patch/index', 'sale:patcht:list', 'Menu', NULL, 3, 1);
INSERT INTO `auth_permission` VALUES (114, 4, '家教老师', 'tutorTeacher', '/edu/tutorTeacher/index', 'edu:tutorTeacher:list', 'Menu', NULL, 1, 1);
INSERT INTO `auth_permission` VALUES (115, 4, '家教申请', 'tutorApply', '/edu/tutorApply/index', 'edu:tutorApply:list', 'Menu', NULL, 2, 1);
INSERT INTO `auth_permission` VALUES (116, 4, '安心到家', NULL, NULL, NULL, 'Menu', NULL, 3, -1);
INSERT INTO `auth_permission` VALUES (117, 5, '标签管理', 'label', '/stu/label/index', 'stu:label:list', 'Menu', NULL, 1, 1);
INSERT INTO `auth_permission` VALUES (118, 6, '总账管理', 'bill', '/operation/bill/index', 'operation:bill:list', 'Menu', NULL, 1, 1);
INSERT INTO `auth_permission` VALUES (119, 6, '数据报表', 'report', '/operation/report/index', 'operation:report:list', 'Menu', NULL, 2, 1);
INSERT INTO `auth_permission` VALUES (120, 6, '海报管理', 'poster', '/operation/poster/index', 'operation:poster:list', 'Menu', NULL, 3, 1);
INSERT INTO `auth_permission` VALUES (121, 6, '拉新管理', 'pullNew', '/operation/pullNew/index', 'operation:pullNew:list', 'Menu', NULL, 4, 1);
INSERT INTO `auth_permission` VALUES (122, 6, '意见箱管理', 'idea', '/operation/idea/index', 'operation:idea:list', 'Menu', NULL, 5, 1);
INSERT INTO `auth_permission` VALUES (123, 7, '用户管理', 'user', '/system/user/index', 'system:user:list', 'Menu', 'people', 1, 1);
INSERT INTO `auth_permission` VALUES (124, 7, '角色管理', 'role', '/system/role/index', 'system:role:list', 'Menu', 'component', 2, 1);
INSERT INTO `auth_permission` VALUES (125, 7, '权限管理', 'auth', '/system/auth/index', 'system:auth:list', 'Menu', 'eye-open', 3, 1);
INSERT INTO `auth_permission` VALUES (126, 7, '参数配置', 'config', '/system/config/index', 'system:config:list', 'Menu', 'swagger', 4, 1);
INSERT INTO `auth_permission` VALUES (127, 7, '文件管理', 'file', '/system/file/index', 'system:file:list', 'Menu', 'upload', 5, 1);
INSERT INTO `auth_permission` VALUES (128, 7, '日志管理', 'log', '', '', 'Menu', 'log', 6, 1);
INSERT INTO `auth_permission` VALUES (129, 7, '站内信', 'notice', '/system/notice/index', 'system:notice:list', 'Menu', 'date', 7, 1);
INSERT INTO `auth_permission` VALUES (200, 128, '登录日志', 'login_log', '/system/login_log/index', 'system:login_log:list', 'Menu', '404', 1, 1);
INSERT INTO `auth_permission` VALUES (201, 128, '操作日志', 'opt_log', '/system/opt_log/index', 'system:opt_log:list', 'Menu', 'bug', 2, 1);
INSERT INTO `auth_permission` VALUES (1000, 123, '用户查询', NULL, NULL, 'system:user:query', 'Button', '#', 1, 1);
INSERT INTO `auth_permission` VALUES (1001, 123, '用户新增', NULL, NULL, 'system:user:add', 'Button', '#', 2, 1);
INSERT INTO `auth_permission` VALUES (1002, 123, '用户修改', NULL, NULL, 'system:user:edit', 'Button', '#', 3, 1);
INSERT INTO `auth_permission` VALUES (1003, 124, '角色查询', NULL, NULL, 'system:role:query', 'Button', '#', 1, 1);
INSERT INTO `auth_permission` VALUES (1004, 124, '角色新增', NULL, NULL, 'system:role:add', 'Button', '#', 2, 1);
INSERT INTO `auth_permission` VALUES (1005, 124, '角色修改', NULL, NULL, 'system:role:edit', 'Button', '#', 3, 1);
INSERT INTO `auth_permission` VALUES (1006, 124, '角色删除', NULL, NULL, 'system:role:remove', 'Button', '#', 4, 1);
INSERT INTO `auth_permission` VALUES (1007, 125, '权限查询', NULL, NULL, 'system:auth:query', 'Button', '#', 1, 1);
INSERT INTO `auth_permission` VALUES (1008, 125, '权限新增', NULL, NULL, 'system:auth:add', 'Button', '#', 2, 1);
INSERT INTO `auth_permission` VALUES (1009, 125, '权限修改', NULL, NULL, 'system:auth:edit', 'Button', '#', 3, 1);
INSERT INTO `auth_permission` VALUES (1010, 125, '权限删除', NULL, NULL, 'system:auth:remove', 'Button', '#', 4, 1);
INSERT INTO `auth_permission` VALUES (1011, 126, '参数查询', NULL, NULL, 'system:config:query', 'Button', '#', 1, 1);
INSERT INTO `auth_permission` VALUES (1012, 126, '参数新增', NULL, NULL, 'system:config:add', 'Button', '#', 2, 1);
INSERT INTO `auth_permission` VALUES (1013, 126, '参数修改', NULL, NULL, 'system:config:edit', 'Button', '#', 3, 1);
INSERT INTO `auth_permission` VALUES (1014, 126, '参数删除', NULL, NULL, 'system:config:remove', 'Button', '#', 4, 1);
INSERT INTO `auth_permission` VALUES (1015, 127, '文件查询', NULL, NULL, 'system:file:query', 'Button', '#', 1, 1);
INSERT INTO `auth_permission` VALUES (1016, 127, '文件新增', NULL, NULL, 'system:file:add', 'Button', '#', 2, 1);
INSERT INTO `auth_permission` VALUES (1017, 127, '文件预览', NULL, NULL, 'system:file:detail', 'Button', '#', 3, 1);
INSERT INTO `auth_permission` VALUES (1018, 127, '文件删除', NULL, NULL, 'system:file:remove', 'Button', '#', 4, 1);
INSERT INTO `auth_permission` VALUES (1021, 200, '登录日志查询', NULL, NULL, 'system:login_log:query', 'Button', '#', 1, 1);
INSERT INTO `auth_permission` VALUES (1022, 200, '登录日志查看', NULL, NULL, 'system:login_log:detail', 'Button', '#', 2, 1);
INSERT INTO `auth_permission` VALUES (1023, 201, '操作日志查询', NULL, NULL, 'system:opt_log:query', 'Button', '#', 1, 1);
INSERT INTO `auth_permission` VALUES (1024, 201, '操作日志查看', NULL, NULL, 'system:opt_log:detail', 'Button', '#', 2, 1);
INSERT INTO `auth_permission` VALUES (1025, 129, '站内信查询', NULL, NULL, 'system:notice:query', 'Button', '#', 1, 1);
INSERT INTO `auth_permission` VALUES (1026, 129, '站内信发送', NULL, NULL, 'system:notice:add', 'Button', '#', 2, 1);
INSERT INTO `auth_permission` VALUES (1027, 129, '站内信查看', NULL, NULL, 'system:notice:detail', 'Button', '#', 3, 1);
INSERT INTO `auth_permission` VALUES (1118, 5, '分类管理', 'category', '/stu/category/index', 'stu:category:list', 'Menu', NULL, 1, 1);
INSERT INTO `auth_permission` VALUES (1119, 5, '问题管理', 'question', '/stu/question/index', 'stu:question:list', 'Menu', NULL, 1, 1);
INSERT INTO `auth_permission` VALUES (1120, 5, '试卷管理', 'paper', '/stu/paper/index', 'stu:paper:list', 'Menu', NULL, 1, 1);
INSERT INTO `auth_permission` VALUES (1686287497035808, 105, '一键分班', '', '', 'course:handlerClass:placement', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696745939533856, 100, '学生新增', '', '', 'org:stu:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746101014560, 100, '学生修改', '', '', 'org:stu:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746126180384, 100, '学生删除', '', '', 'org:stu:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746153443360, 100, '学生家长信息', '', '', 'org:stu:patriarch', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746186997792, 100, '课时转换', '', '', 'org:stu:convert', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746300244000, 101, '家长新增', '', '', 'org:patriarch:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746333798432, 101, '家长修改', '', '', 'org:patriarch:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746358964256, 101, '家长删除', '', '', 'org:patriarch:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746386227232, 101, '家长孩子信息', '', '', 'org:patriarch:children', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746444947488, 102, '教师新增', '', '', 'org:teacher:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746474307616, 102, '教师修改', '', '', 'org:teacher:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746499473440, 102, '教师删除', '', '', 'org:teacher:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746528833568, 102, '教师详情', '', '', 'org:teacher:detail', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746570776608, 102, '同步教师意向时间', '', '', 'org:teacher:syncIntention', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746602233888, 103, '教室新增', '', '', 'org:classroom:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746627399712, 103, '教室修改', '', '', 'org:classroom:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746656759840, 103, '教室删除', '', '', 'org:classroom:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746688217120, 103, '教室详情', '', '', 'org:classroom:detail', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746725965856, 103, '同步教室意向时间', '', '', 'org:classroom:syncIntention', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746757423136, 104, '校区新增', '', '', 'org:org:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746786783264, 104, '校区修改', '', '', 'org:org:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696746814046240, 104, '校区删除', '', '', 'org:org:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747269128224, 105, '待分班详情', '', '', 'course:handlerClass:detail', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747527077920, 108, '课程新增', '', '', 'course:up:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747558535200, 108, '课程修改', '', '', 'course:up:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747587895328, 108, '课程删除', '', '', 'course:up:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747617255456, 108, '上课', '', '', 'course:up:up', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747652907040, 107, '课表新增', '', '', 'course:schedule:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747682267168, 107, '课表修改', '', '', 'course:schedule:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747709530144, 107, '课表删除', '', '', 'course:schedule:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747738890272, 107, '课表预览', '', '', 'course:schedule:preview', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747774541856, 109, '缺课新增', '', '', 'course:lack:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747805999136, 109, '缺课修改', '', '', 'course:lack:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747829067808, 109, '缺课删除', '', '', 'course:lack:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747860525088, 110, '补课新增', '', '', 'course:repair:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747889885216, 110, '补课修改', '', '', 'course:repair:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747915051040, 110, '补课删除', '', '', 'course:repair:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747938119712, 110, '补课', '', '', 'course:repair:repair', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696747975868448, 111, '商品新增', '', '', 'sale:product:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748001034272, 111, '商品修改', '', '', 'sale:product:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748026200096, 111, '商品删除', '', '', 'sale:product:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748053463072, 112, '订单新增', '', '', 'sale:order:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748082823200, 112, '订单修改', '', '', 'sale:order:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748110086176, 112, '订单删除', '', '', 'sale:order:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748147834912, 113, '补单新增', '', '', 'sale:patch:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748170903584, 113, '补单修改', '', '', 'sale:patch:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748193972256, 113, '补单删除', '', '', 'sale:patch:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748229623840, 114, '家教老师新增', '', '', 'edu:tutorteacher:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748261081120, 114, '家教老师修改', '', '', 'edu:tutorteacher:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748286246944, 114, '家教老师删除', '', '', 'edu:tutorteacher:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748344967200, 115, '家教申请新增', '', '', 'edu:tutorapply:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748378521632, 115, '家教申请修改', '', '', 'edu:tutorapply:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748403687456, 115, '家教申请删除', '', '', 'edu:tutorapply:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748449824800, 120, '海报新增', '', '', 'operation:poster:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748481282080, 120, '海报修改', '', '', 'operation:poster:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748510642208, 120, '海报删除', '', '', 'operation:poster:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748544196640, 121, '拉新新增', '', '', 'operation:pullnew:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748571459616, 121, '拉新修改', '', '', 'operation:pullnew:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748594528288, 121, '拉新删除', '', '', 'operation:pullnew:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748628082720, 122, '意见箱新增', '', '', 'operation:idea:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748661637152, 122, '意见箱修改', '', '', 'operation:idea:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748686802976, 122, '意见箱删除', '', '', 'operation:idea:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696748995084320, 117, '标签新增', '', '', 'bmoj:label:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749024444448, 117, '标签修改', '', '', 'bmoj:label:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749047513120, 117, '标签删除', '', '', 'bmoj:label:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749074776096, 1118, '分类新增', '', '', 'bmoj:category:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749099941920, 1118, '分类修改', '', '', 'bmoj:category:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749125107744, 1118, '分类删除', '', '', 'bmoj:category:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749158662176, 1119, '问题新增', '', '', 'bmoj:question:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749183828000, 1119, '问题修改', '', '', 'bmoj:question:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749225771040, 1119, '问题删除', '', '', 'bmoj:question:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749253034016, 1119, '问题答案', '', '', 'bmoj:question:answer', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749276102688, 1120, '试卷新增', '', '', 'bmoj:paper:add', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749301268512, 1120, '试卷修改', '', '', 'bmoj:paper:edit', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1696749328531488, 1120, '试卷删除', '', '', 'bmoj:paper:remove', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1703816942583840, 107, '同步新增班级', '', '', 'course:schedule:refresh', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1703817179562016, 112, '订单退款', '', '', 'sale:order:refunded', 'Button', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1711115992039456, 5, '作业完成情况', '', '/stu/homework/index', 'stu:homework:list', 'Menu', '', 0, 1);
INSERT INTO `auth_permission` VALUES (1716861559373856, 1120, '试卷详情', '', '', 'bmoj:paper:detail', 'Button', '', 0, 1);

-- ----------------------------
-- Table structure for auth_role
-- ----------------------------
DROP TABLE IF EXISTS `auth_role`;
CREATE TABLE `auth_role`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色码值',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除-1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统角色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of auth_role
-- ----------------------------
INSERT INTO `auth_role` VALUES (1715592608350240, '教师', 'teacher', 1);

-- ----------------------------
-- Table structure for auth_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `auth_role_permission`;
CREATE TABLE `auth_role_permission`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `role_id` bigint NULL DEFAULT NULL COMMENT '角色id',
  `permission_id` bigint NULL DEFAULT NULL COMMENT '权限详情id',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除-1已经删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE COMMENT '关联'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色权限关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of auth_role_permission
-- ----------------------------
INSERT INTO `auth_role_permission` VALUES (1716862568103968, 1715592608350240, 1, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104000, 1715592608350240, 2, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104032, 1715592608350240, 3, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104064, 1715592608350240, 4, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104096, 1715592608350240, 6, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104128, 1715592608350240, 100, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104160, 1715592608350240, 101, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104192, 1715592608350240, 102, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104224, 1715592608350240, 103, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104256, 1715592608350240, 104, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104288, 1715592608350240, 1696746101014560, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104320, 1715592608350240, 1696745939533856, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104352, 1715592608350240, 1696746126180384, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104384, 1715592608350240, 1696746153443360, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104416, 1715592608350240, 1696746186997792, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104448, 1715592608350240, 1696746300244000, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104480, 1715592608350240, 1696746333798432, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104512, 1715592608350240, 1696746358964256, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104544, 1715592608350240, 1696746386227232, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104576, 1715592608350240, 1696746444947488, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104608, 1715592608350240, 1696746474307616, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104640, 1715592608350240, 1696746499473440, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104672, 1715592608350240, 1696746528833568, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104704, 1715592608350240, 1696746570776608, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104736, 1715592608350240, 1696746602233888, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104768, 1715592608350240, 1696746627399712, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104800, 1715592608350240, 1696746656759840, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104832, 1715592608350240, 1696746688217120, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104864, 1715592608350240, 1696746725965856, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104896, 1715592608350240, 1696746757423136, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104928, 1715592608350240, 1696746786783264, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104960, 1715592608350240, 1696746814046240, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568104992, 1715592608350240, 105, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105024, 1715592608350240, 106, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105056, 1715592608350240, 107, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105088, 1715592608350240, 108, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105120, 1715592608350240, 109, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105152, 1715592608350240, 110, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105184, 1715592608350240, 1686287497035808, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105216, 1715592608350240, 1696747269128224, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105248, 1715592608350240, 1696747682267168, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105280, 1715592608350240, 1696747652907040, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105312, 1715592608350240, 1696747709530144, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105344, 1715592608350240, 1696747738890272, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105376, 1715592608350240, 1703816942583840, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105408, 1715592608350240, 1696747527077920, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105440, 1715592608350240, 1696747558535200, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105472, 1715592608350240, 1696747587895328, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105504, 1715592608350240, 1696747617255456, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105536, 1715592608350240, 1696747774541856, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105568, 1715592608350240, 1696747805999136, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105600, 1715592608350240, 1696747829067808, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105632, 1715592608350240, 1696747860525088, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105664, 1715592608350240, 1696747889885216, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105696, 1715592608350240, 1696747915051040, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105728, 1715592608350240, 1696747938119712, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105760, 1715592608350240, 111, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105792, 1715592608350240, 112, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105824, 1715592608350240, 113, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105856, 1715592608350240, 1696747975868448, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105888, 1715592608350240, 1696748001034272, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105920, 1715592608350240, 1696748026200096, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105952, 1715592608350240, 1696748053463072, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568105984, 1715592608350240, 1696748082823200, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106016, 1715592608350240, 1696748110086176, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106048, 1715592608350240, 1703817179562016, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106080, 1715592608350240, 1696748147834912, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106112, 1715592608350240, 1696748170903584, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106144, 1715592608350240, 1696748193972256, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106176, 1715592608350240, 114, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106208, 1715592608350240, 115, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106240, 1715592608350240, 116, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106272, 1715592608350240, 1696748229623840, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106304, 1715592608350240, 1696748261081120, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106336, 1715592608350240, 1696748286246944, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106368, 1715592608350240, 1696748344967200, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106400, 1715592608350240, 1696748378521632, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106432, 1715592608350240, 1696748403687456, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106464, 1715592608350240, 118, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106496, 1715592608350240, 119, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106528, 1715592608350240, 120, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106560, 1715592608350240, 121, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106592, 1715592608350240, 122, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106624, 1715592608350240, 1696748449824800, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106656, 1715592608350240, 1696748481282080, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106688, 1715592608350240, 1696748510642208, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106720, 1715592608350240, 1696748544196640, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106752, 1715592608350240, 1696748571459616, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106784, 1715592608350240, 1696748594528288, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106816, 1715592608350240, 1696748628082720, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106848, 1715592608350240, 1696748661637152, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106880, 1715592608350240, 1696748686802976, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106912, 1715592608350240, 5, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106944, 1715592608350240, 117, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568106976, 1715592608350240, 1118, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107008, 1715592608350240, 1119, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107040, 1715592608350240, 1120, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107072, 1715592608350240, 1711115992039456, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107104, 1715592608350240, 1696748995084320, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107136, 1715592608350240, 1696749024444448, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107168, 1715592608350240, 1696749047513120, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107200, 1715592608350240, 1696749074776096, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107232, 1715592608350240, 1696749099941920, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107264, 1715592608350240, 1696749125107744, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107296, 1715592608350240, 1696749158662176, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107328, 1715592608350240, 1696749183828000, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107360, 1715592608350240, 1696749225771040, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107392, 1715592608350240, 1696749253034016, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107424, 1715592608350240, 1696749276102688, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107456, 1715592608350240, 1696749301268512, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107488, 1715592608350240, 1696749328531488, 1);
INSERT INTO `auth_role_permission` VALUES (1716862568107520, 1715592608350240, 1716861559373856, 1);

-- ----------------------------
-- Table structure for auth_user
-- ----------------------------
DROP TABLE IF EXISTS `auth_user`;
CREATE TABLE `auth_user`  (
  `id` bigint NOT NULL COMMENT '用户表主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '昵称',
  `sex` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '性别 male：男 female：女',
  `avatar_id` bigint NULL DEFAULT NULL COMMENT '头像id',
  `phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `user_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户类型，pc mini manager',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `del_flag` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识1未删除-1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of auth_user
-- ----------------------------
INSERT INTO `auth_user` VALUES (1, 'admin', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '超级管理员', 'male', 1703815709458464, '15312665707', 'manager', '2024-07-14 01:06:28', NULL, '2024-07-17 21:42:06', 1623626795188256, 1);
INSERT INTO `auth_user` VALUES (1715590060310592, 'tzhl', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '仲寒露', 'male', 1715590056116256, '15312665707', 'manager', '2025-12-03 14:04:49', 1, '2025-12-03 14:16:01', 1, 1);
INSERT INTO `auth_user` VALUES (1715591429750848, 'twsl', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '王斯亮', 'male', 1715591427653664, '15251468365', 'manager', '2025-12-03 14:15:43', 1, '2025-12-03 14:16:07', 1, 1);
INSERT INTO `auth_user` VALUES (1715593378005088, '仲寒露#1', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '仲寒露', 'male', 1715593369616416, '', 'pc', '2025-12-03 14:31:12', NULL, '2025-12-03 14:31:12', NULL, 1);
INSERT INTO `auth_user` VALUES (1715593449308256, '王斯亮#2', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '王斯亮', 'male', 1715593443016736, '', 'pc', '2025-12-03 14:31:46', NULL, '2025-12-03 14:31:46', NULL, 1);

-- ----------------------------
-- Table structure for auth_user_role
-- ----------------------------
DROP TABLE IF EXISTS `auth_user_role`;
CREATE TABLE `auth_user_role`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `role_id` bigint NULL DEFAULT NULL COMMENT '角色id',
  `role_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名',
  `user_id` bigint NULL DEFAULT NULL COMMENT '用户id',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除 -1 已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE COMMENT '关联'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户角色关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of auth_user_role
-- ----------------------------
INSERT INTO `auth_user_role` VALUES (1715592641904672, 1715592608350240, '教师', 1715591429750848, 'twsl', 1);
INSERT INTO `auth_user_role` VALUES (1716861754408992, 1715592608350240, '教师', 1715590060310592, 'tzhl', 1);

-- ----------------------------
-- Table structure for bm_class_grade
-- ----------------------------
DROP TABLE IF EXISTS `bm_class_grade`;
CREATE TABLE `bm_class_grade`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `class_grade_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '班级名称',
  `tea_id` bigint NULL DEFAULT NULL COMMENT '教师 id',
  `tea_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教师名称',
  `classroom_id` bigint NULL DEFAULT NULL COMMENT '教室 id',
  `classroom_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教室名',
  `cur_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程类型',
  `class_grade_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '班级类型 长期 体验',
  `intention_cur_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '意向上课时间',
  `special_intention_cur_time` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '寒暑假特殊上课时间',
  `class_grade_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '班级状态',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '班级数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_class_grade
-- ----------------------------

-- ----------------------------
-- Table structure for bm_class_hour_convert
-- ----------------------------
DROP TABLE IF EXISTS `bm_class_hour_convert`;
CREATE TABLE `bm_class_hour_convert`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生id',
  `from_id` bigint NULL DEFAULT NULL COMMENT 'fromid',
  `from_class_hour` bigint NULL DEFAULT NULL COMMENT 'from课时',
  `from_cur_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'from类型',
  `to_id` bigint NULL DEFAULT NULL COMMENT 'toid',
  `to_class_hour` bigint NULL DEFAULT NULL COMMENT 'to课时',
  `to_cur_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'to类型',
  `modify_time` datetime NULL DEFAULT NULL COMMENT '操作时间',
  `modify_by` bigint NULL DEFAULT NULL COMMENT '操作人',
  `modify_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课时转换记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_class_hour_convert
-- ----------------------------

-- ----------------------------
-- Table structure for bm_classroom
-- ----------------------------
DROP TABLE IF EXISTS `bm_classroom`;
CREATE TABLE `bm_classroom`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `room_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教室名称',
  `room_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教室状态',
  `room_size` int NULL DEFAULT NULL COMMENT '教室空间（最大容纳人数）',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教室表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_classroom
-- ----------------------------

-- ----------------------------
-- Table structure for bm_classroom_intention
-- ----------------------------
DROP TABLE IF EXISTS `bm_classroom_intention`;
CREATE TABLE `bm_classroom_intention`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `classroom_id` bigint NULL DEFAULT NULL COMMENT '教室 id',
  `classroom_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教室名称',
  `room_size` int NULL DEFAULT NULL COMMENT '房间大小',
  `intention_cur_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '意向上课时间',
  `class_grade_id` bigint NULL DEFAULT NULL COMMENT '班级 id',
  `class_grade_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '班级名称',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人 id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人 id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教室与意向时间关系表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_classroom_intention
-- ----------------------------

-- ----------------------------
-- Table structure for bm_course
-- ----------------------------
DROP TABLE IF EXISTS `bm_course`;
CREATE TABLE `bm_course`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `course_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程类型',
  `course_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程名称',
  `week_one` int NULL DEFAULT NULL COMMENT '周几',
  `course_start_time` datetime NULL DEFAULT NULL COMMENT '课程开始时间',
  `course_end_time` datetime NULL DEFAULT NULL COMMENT '课程结束时间',
  `class_person_size` int NULL DEFAULT NULL COMMENT '班级人数',
  `class_room_id` bigint NULL DEFAULT NULL COMMENT '教室 id',
  `class_room_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教室名称',
  `tea_id` bigint NULL DEFAULT NULL COMMENT '教师 id',
  `tea_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教师名称',
  `class_grade_id` bigint NULL DEFAULT NULL COMMENT '班级 id',
  `class_grade_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '班级名称',
  `course_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程状态 待上课 已上课 已结束 已过期',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_course
-- ----------------------------

-- ----------------------------
-- Table structure for bm_course_notes
-- ----------------------------
DROP TABLE IF EXISTS `bm_course_notes`;
CREATE TABLE `bm_course_notes`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `course_id` bigint NULL DEFAULT NULL COMMENT '课程id',
  `file_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件类型：讲义；作业',
  `file_id` bigint NULL DEFAULT NULL COMMENT '文件id',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程讲义与课堂作业' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_course_notes
-- ----------------------------

-- ----------------------------
-- Table structure for bm_course_ration
-- ----------------------------
DROP TABLE IF EXISTS `bm_course_ration`;
CREATE TABLE `bm_course_ration`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `cur_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课时类型',
  `ratio` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '比例',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '机构课程类型比例表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_course_ration
-- ----------------------------
INSERT INTO `bm_course_ration` VALUES (1, 'cpp', '2');
INSERT INTO `bm_course_ration` VALUES (2, 'python', '1.5');
INSERT INTO `bm_course_ration` VALUES (3, 'scratch', '1');

-- ----------------------------
-- Table structure for bm_course_schedule
-- ----------------------------
DROP TABLE IF EXISTS `bm_course_schedule`;
CREATE TABLE `bm_course_schedule`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `cur_schedule_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课表名称',
  `cur_schedule_star_time` datetime NULL DEFAULT NULL COMMENT '课表开始时间',
  `cur_schedule_end_time` datetime NULL DEFAULT NULL COMMENT '课表结束时间',
  `cur_schedule_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课表类型：日常、假期',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课表主表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_course_schedule
-- ----------------------------

-- ----------------------------
-- Table structure for bm_course_schedule_item
-- ----------------------------
DROP TABLE IF EXISTS `bm_course_schedule_item`;
CREATE TABLE `bm_course_schedule_item`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `range_start_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `range_end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `cur_id` bigint NULL DEFAULT NULL COMMENT '课程 id',
  `cur_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程名称',
  `cur_schedule_id` bigint NULL DEFAULT NULL COMMENT '课表主体 id',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课表内容主体表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_course_schedule_item
-- ----------------------------

-- ----------------------------
-- Table structure for bm_course_stu_pic
-- ----------------------------
DROP TABLE IF EXISTS `bm_course_stu_pic`;
CREATE TABLE `bm_course_stu_pic`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `course_id` bigint NULL DEFAULT NULL COMMENT '课程id',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生id',
  `pic_id` bigint NULL DEFAULT NULL COMMENT '图片id',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生上课图片信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_course_stu_pic
-- ----------------------------

-- ----------------------------
-- Table structure for bm_course_stu_sign
-- ----------------------------
DROP TABLE IF EXISTS `bm_course_stu_sign`;
CREATE TABLE `bm_course_stu_sign`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `course_id` bigint NULL DEFAULT NULL COMMENT '课程id',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生id',
  `sign_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '签到状态',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生上课签到表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_course_stu_sign
-- ----------------------------

-- ----------------------------
-- Table structure for bm_handler_class
-- ----------------------------
DROP TABLE IF EXISTS `bm_handler_class`;
CREATE TABLE `bm_handler_class`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生 id',
  `stu_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生姓名',
  `intention_cur_time` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '意向上课时间',
  `consume_time` datetime NULL DEFAULT NULL COMMENT '核销时间',
  `cur_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程类型',
  `product_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程类型 长期 体验',
  `handler_class_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分班状态：待分班、已分班',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '待分班数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_handler_class
-- ----------------------------

-- ----------------------------
-- Table structure for bm_handler_class_order_relation
-- ----------------------------
DROP TABLE IF EXISTS `bm_handler_class_order_relation`;
CREATE TABLE `bm_handler_class_order_relation`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `handler_class_id` bigint NULL DEFAULT NULL COMMENT '核销人（待分班）id',
  `order_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单类型：补单 普通订单',
  `cur_order_id` bigint NULL DEFAULT NULL COMMENT '课程订单 id',
  `cur_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程名称',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '待分班与课程订单关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_handler_class_order_relation
-- ----------------------------

-- ----------------------------
-- Table structure for bm_idea
-- ----------------------------
DROP TABLE IF EXISTS `bm_idea`;
CREATE TABLE `bm_idea`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `idea_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '意见类型',
  `idea_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '意见内容',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '意见箱表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_idea
-- ----------------------------

-- ----------------------------
-- Table structure for bm_lack_course
-- ----------------------------
DROP TABLE IF EXISTS `bm_lack_course`;
CREATE TABLE `bm_lack_course`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `class_grade_id` bigint NULL DEFAULT NULL COMMENT '班级id',
  `class_grade_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '班级名称',
  `cur_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程类型',
  `cur_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程名称',
  `cur_id` bigint NULL DEFAULT NULL COMMENT '课程 id',
  `week_one` int NULL DEFAULT NULL COMMENT '周几',
  `lack_start_time` datetime NULL DEFAULT NULL COMMENT '缺课开始时间',
  `lack_end_time` datetime NULL DEFAULT NULL COMMENT '缺课结束时间',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生姓名 id',
  `stu_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生姓名',
  `lack_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态（未补课，已补课）',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '缺课数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_lack_course
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_answer
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_answer`;
CREATE TABLE `bm_oj_answer`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `problem_id` bigint NULL DEFAULT NULL COMMENT '问题id',
  `answer_val` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '答案',
  `answer_option_id` bigint NULL DEFAULT NULL COMMENT '答案选项id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '单选、多选、判断答案表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_answer
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_case
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_case`;
CREATE TABLE `bm_oj_case`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `problem_id` bigint NULL DEFAULT NULL COMMENT '问题 id',
  `input_case` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '输入',
  `output_case` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '输出',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '测试用例表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_case
-- ----------------------------
INSERT INTO `bm_oj_case` VALUES (1715735910940800, 1715735910940704, '4 4\n1 2 3 4\n5 6 5 8\n9 1 11 10\n13 4 5 16', '6\n11');
INSERT INTO `bm_oj_case` VALUES (1715777174503456, 1715750872023072, '2 2\n2 3\n4 6', '1 3');
INSERT INTO `bm_oj_case` VALUES (1715777195474976, 1715750872023072, '2 3\n1 2 3\n4 5 6', '3 3');
INSERT INTO `bm_oj_case` VALUES (1715777386315808, 1715775396118560, '3 3\n1 0 1\n0 0 1\n1 1 0\n1 1 0\n0 0 1\n0 0 1', '44.44');
INSERT INTO `bm_oj_case` VALUES (1715777403093024, 1715775396118560, '2 2\n1 0\n0 1\n1 1\n1 1', '50.00');
INSERT INTO `bm_oj_case` VALUES (1715777818329120, 1715735910940704, '4 4\n1 2 3 4\n5 6 4 2\n1 2 3 4\n1 1 1 1', '6');
INSERT INTO `bm_oj_case` VALUES (1715788117442688, 1715788117442592, '3 3\n*??\n???\n?*?', '*10\n221\n1*1');
INSERT INTO `bm_oj_case` VALUES (1715788117442720, 1715788117442592, '2 3\n?*?\n*??', '2*1\n*21');
INSERT INTO `bm_oj_case` VALUES (1715789035995264, 1715789035995168, '5', '  1  2  3  4  5\n  6  7  8  9 10\n 11 12 13 14 15\n 16 17 18 19 20\n 21 22 23 24 25');
INSERT INTO `bm_oj_case` VALUES (1715789035995296, 1715789035995168, '3', '  1  2  3\n  4  5  6\n  7  8  9');
INSERT INTO `bm_oj_case` VALUES (1715790277509248, 1715790277509152, '5', ' 21 22 23 24 25\n 16 17 18 19 20\n 11 12 13 14 15\n  6  7  8  9 10\n  1  2  3  4  5');
INSERT INTO `bm_oj_case` VALUES (1715790277509280, 1715790277509152, '3', '  7  8  9\n  4  5  6\n  1  2  3');
INSERT INTO `bm_oj_case` VALUES (1715791074427008, 1715791074426912, '5', '  1  6 11 16 21\n  2  7 12 17 22\n  3  8 13 18 23\n  4  9 14 19 24\n  5 10 15 20 25');
INSERT INTO `bm_oj_case` VALUES (1715791074427040, 1715791074426912, '3', '  1  4  7\n  2  5  8\n  3  6  9');
INSERT INTO `bm_oj_case` VALUES (1715791804235904, 1715791804235808, '5', ' 21 16 11  6  1\n 22 17 12  7  2\n 23 18 13  8  3\n 24 19 14  9  4\n 25 20 15 10  5');
INSERT INTO `bm_oj_case` VALUES (1715791804235936, 1715791804235808, '3', '  7  4  1\n  8  5  2\n  9  6  3');
INSERT INTO `bm_oj_case` VALUES (1715792571793536, 1715792571793440, '5', ' 25 24 23 22 21\n 20 19 18 17 16\n 15 14 13 12 11\n 10  9  8  7  6\n  5  4  3  2  1');
INSERT INTO `bm_oj_case` VALUES (1715792571793568, 1715792571793440, '3', '  9  8  7\n  6  5  4\n  3  2  1');
INSERT INTO `bm_oj_case` VALUES (1716831922421888, 1716831922421792, '6\n5 2 2 3 4 6', '3.67 2 3.5');
INSERT INTO `bm_oj_case` VALUES (1716831922421920, 1716831922421792, '5\n1 3 5 7 8', '4.80 1 5.0');

-- ----------------------------
-- Table structure for bm_oj_category
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_category`;
CREATE TABLE `bm_oj_category`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `ancestors` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父级包含字段',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父级id',
  `category_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '题目的分类标签' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_category
-- ----------------------------
INSERT INTO `bm_oj_category` VALUES (1712703783567392, '0', 0, '中国电子学会');
INSERT INTO `bm_oj_category` VALUES (1712703848579104, '0', 0, 'GESP-CCF');
INSERT INTO `bm_oj_category` VALUES (1712703903105056, '0', 0, '信息学奥赛');
INSERT INTO `bm_oj_category` VALUES (1712703926173728, '0', 0, '蓝桥杯');
INSERT INTO `bm_oj_category` VALUES (1712703982796832, '0', 0, '信息素养');
INSERT INTO `bm_oj_category` VALUES (1712704037322784, '0', 0, 'NOC');
INSERT INTO `bm_oj_category` VALUES (1712704064585760, '0', 0, '各校各地真题');
INSERT INTO `bm_oj_category` VALUES (1712704085557280, '0', 0, '人工智能AI');
INSERT INTO `bm_oj_category` VALUES (1712704158957600, '0,1712703783567392', 1712703783567392, '图形化');
INSERT INTO `bm_oj_category` VALUES (1712704179929120, '0,1712703783567392', 1712703783567392, 'C语言');
INSERT INTO `bm_oj_category` VALUES (1712704194609184, '0,1712703783567392', 1712703783567392, 'Python');
INSERT INTO `bm_oj_category` VALUES (1712704213483552, '0,1712703783567392', 1712703783567392, '机器人技术');
INSERT INTO `bm_oj_category` VALUES (1712704238649376, '0,1712703848579104', 1712703848579104, '图形化');
INSERT INTO `bm_oj_category` VALUES (1712704253329440, '0,1712703848579104', 1712703848579104, 'C/C++');
INSERT INTO `bm_oj_category` VALUES (1712704268009504, '0,1712703848579104', 1712703848579104, 'Python');
INSERT INTO `bm_oj_category` VALUES (1712704312049696, '0,1712703903105056', 1712703903105056, '专项训练');
INSERT INTO `bm_oj_category` VALUES (1712704328826912, '0,1712703903105056', 1712703903105056, 'NOI');
INSERT INTO `bm_oj_category` VALUES (1712704349798432, '0,1712703903105056', 1712703903105056, 'NOIP');
INSERT INTO `bm_oj_category` VALUES (1712704381255712, '0,1712703903105056', 1712703903105056, 'CSP-J');
INSERT INTO `bm_oj_category` VALUES (1712704412712992, '0,1712703903105056', 1712703903105056, 'CSP-S');
INSERT INTO `bm_oj_category` VALUES (1712704431587360, '0,1712703903105056', 1712703903105056, 'CSP-X');
INSERT INTO `bm_oj_category` VALUES (1714294894886944, '0', 0, '阶段练习题');

-- ----------------------------
-- Table structure for bm_oj_course_stu_paper
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_course_stu_paper`;
CREATE TABLE `bm_oj_course_stu_paper`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `course_id` bigint NULL DEFAULT NULL COMMENT '课程id',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生id',
  `paper_id` bigint NULL DEFAULT NULL COMMENT '试卷id',
  `status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '完成状态',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程试卷学生关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_course_stu_paper
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_label
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_label`;
CREATE TABLE `bm_oj_label`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `category_id` bigint NULL DEFAULT NULL COMMENT '分类id',
  `category_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类名称',
  `category_ancestors` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '包含的分类id',
  `label_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '题目标签值' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_label
-- ----------------------------
INSERT INTO `bm_oj_label` VALUES (1712704530153504, 1712704194609184, 'Python', '0,1712703783567392,1712704194609184', '输入输出');
INSERT INTO `bm_oj_label` VALUES (1712704542736416, 1712704194609184, 'Python', '0,1712703783567392,1712704194609184', '分支结构');
INSERT INTO `bm_oj_label` VALUES (1712704555319328, 1712704194609184, 'Python', '0,1712703783567392,1712704194609184', '循环结构');
INSERT INTO `bm_oj_label` VALUES (1714295205265440, 1714294894886944, '阶段练习题', '0,1714294894886944', '二维数组');
INSERT INTO `bm_oj_label` VALUES (1716831666569248, 1714294894886944, '阶段练习题', '0,1714294894886944', '一维数组');

-- ----------------------------
-- Table structure for bm_oj_language
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_language`;
CREATE TABLE `bm_oj_language`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `language` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语言名称',
  `compile_args` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编译请求参数',
  `run_args` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '运行请求参数',
  `compile_env` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编译环境',
  `run_env` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '运行环境',
  `compile_copy_in` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编译输入文件名',
  `run_copy_in` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '运行输入文件名',
  `copy_out_cached` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '缓存名',
  `template` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '默认模板',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '语言参数配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_language
-- ----------------------------
INSERT INTO `bm_oj_language` VALUES (1, 'java', '/usr/bin/javac@Main.java', '/usr/bin/java,Main', 'PATH=/usr/bin:/bin, LANG=en_US.UTF-8, LC_ALL=en_US.UTF-8, LANGUAGE=en_US:en', 'PATH=/usr/bin:/bin, LANG=en_US.UTF-8, LC_ALL=en_US.UTF-8, LANGUAGE=en_US:en', 'Main.java', 'Main.class', 'Main.class', 'import java.util.Scanner;\r\npublic class Main{\r\n    public static void main(String[] args){\r\n        Scanner in=new Scanner(System.in);\r\n        int a=in.nextInt();\r\n        int b=in.nextInt();\r\n        System.out.println((a+b));\r\n    }\r\n}', 1);
INSERT INTO `bm_oj_language` VALUES (2, 'python', '/usr/bin/python3@-c@import py_compile; py_compile.compile(\'a.py\', \'a.pyc\', doraise=True)', '/usr/bin/python3,a.py', 'PATH=/usr/bin:/bin,LANG=en_US.UTF-8,LANGUAGE=en_US:en, LC_ALL=en_US.UTF-8, PYTHONIOENCODING=utf-8', 'PATH=/usr/bin:/bin, LANG=en_US.UTF-8,LANGUAGE=en_US:en, LC_ALL=en_US.UTF-8, PYTHONIOENCODING=utf-8', 'a.py', 'a.py', 'a.py', 'a, b = map(int, input().split())\r\nprint(a + b)', 2);
INSERT INTO `bm_oj_language` VALUES (3, 'cpp', '/usr/bin/g++@a.cc@-o@a', 'a', 'PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin,LANG=en_US.UTF-8,LC_ALL=en_US.UTF-8,LANGUAGE=en_US:en,HOME=/w', 'PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin,LANG=en_US.UTF-8,LC_ALL=en_US.UTF-8,LANGUAGE=en_US:en,HOME=/w', 'a.cc', 'a', 'a', '#include<iostream>\r\nusing namespace std;\r\nint main()\r\n{\r\n    int a,b;\r\n    cin >> a >> b;\r\n    cout << a + b;\r\n    return 0;\r\n}', 3);

-- ----------------------------
-- Table structure for bm_oj_operation
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_operation`;
CREATE TABLE `bm_oj_operation`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `problem_id` bigint NULL DEFAULT NULL COMMENT '操作题的问题id',
  `memory_limit` int NULL DEFAULT NULL COMMENT '内存限制',
  `time_limit` int NULL DEFAULT NULL COMMENT '时间限制',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '题目标题',
  `input` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '输入',
  `output` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '输出',
  `example_input` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '样例输入',
  `example_output` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '样例输出',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '编程题目详情' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_operation
-- ----------------------------
INSERT INTO `bm_oj_operation` VALUES (1715735910940768, 1715735910940704, 16, 1, '1384: 【编程入门】靶心数', '4 4\n1 2 3 4\n5 6 5 8\n9 1 11 10\n13 4 5 16', '6\n11', '4 4\n1 2 3 4\n5 6 4 2\n1 2 3 4\n1 1 1 1', '6');
INSERT INTO `bm_oj_operation` VALUES (1715750872023136, 1715750872023072, 16, 1, '1398: 【编程入门】奇偶统计？', '2 3\n1 2 3\n4 5 6', '3 3', '2 2\n2 3\n4 6', '1 3');
INSERT INTO `bm_oj_operation` VALUES (1715775396118624, 1715775396118560, 16, 1, '1407: 【入门】图像相似度？', '第一行有两个整数n和m，分别代表地图的大小有n行m列（n和m都是10~100之间的整数）\n接下来n行，每行有m个整数，代表是否有地雷的标记数（这些标记数都是<=9999的整数）', '一个整数，代表该区域总共埋了多少颗地雷。', '3 3\n1 0 1\n0 0 1\n1 1 0\n1 1 0\n0 0 1\n0 0 1', '44.44');
INSERT INTO `bm_oj_operation` VALUES (1715788117442656, 1715788117442592, 16, 1, '1580: 【编程基础】扫雷（mine）', '输入文件第一行是用一个空格隔开的两个整数n和m，分别表示雷区的行数和列数。\n接下来 n行，每行m 个字符，描述了雷区中的地雷分布情况。字符’*’表示相应格子是地雷格，字符’?’表示相应格子是非地雷格。相邻字符之间无分隔符。', '输出文件包含 n 行，每行 m 个字符，描述整个雷区。用’*’表示地雷格，用周围的地雷个数表示非地雷格。相邻字符之间无分隔符。', '3 3\n*??\n???\n?*?', '*10\n221\n1*1');
INSERT INTO `bm_oj_operation` VALUES (1715789035995232, 1715789035995168, 16, 1, '### 1184: 【编程入门】数字走向I', '一个整数N。（ 0 < n < 10 )', '一个方阵，每个数字的场宽为3。', '5', '  1  2  3  4  5\n  6  7  8  9 10\n 11 12 13 14 15\n 16 17 18 19 20\n 21 22 23 24 25');
INSERT INTO `bm_oj_operation` VALUES (1715790277509216, 1715790277509152, 16, 1, '1185: 【编程入门】数字走向II', '一个整数N。（ 0 < n < 10 )', '一个方阵，每个数字的场宽为3。', '5', ' 21 22 23 24 25\n 16 17 18 19 20\n 11 12 13 14 15\n  6  7  8  9 10\n  1  2  3  4  5');
INSERT INTO `bm_oj_operation` VALUES (1715791074426976, 1715791074426912, 16, 1, '1186: 【编程入门】数字走向III', '一个整数N。（ 0 < n < 10 )', '一个方阵，每个数字的场宽为3。', '5', '  1  6 11 16 21\n  2  7 12 17 22\n  3  8 13 18 23\n  4  9 14 19 24\n  5 10 15 20 25');
INSERT INTO `bm_oj_operation` VALUES (1715791804235872, 1715791804235808, 16, 1, '1187: 【编程入门】数字走向IV', '一个整数N。（ 0 < n < 10 )', '一个方阵，每个数字的场宽为3。', '5', ' 21 16 11  6  1\n 22 17 12  7  2\n 23 18 13  8  3\n 24 19 14  9  4\n 25 20 15 10  5');
INSERT INTO `bm_oj_operation` VALUES (1715792571793504, 1715792571793440, 16, 1, '1188: 【编程入门】数字走向V', '一个整数N。（ 0 < n < 10 )', '一个方阵，每个数字的场宽为3。', '5', ' 25 24 23 22 21\n 20 19 18 17 16\n 15 14 13 12 11\n 10  9  8  7  6\n  5  4  3  2  1');
INSERT INTO `bm_oj_operation` VALUES (1716831922421856, 1716831922421792, 16, 1, '1179: 【编程入门】求N个整数的平均数、众数和中位数', '第一行为整数N（5 <= N <= 10000 ) 第二行为空格隔开的N个数Ai（0 <= Ai <= 100 )', '输出空格隔开的平均数 众数 中位数（平均数保留两位小数，中位数保留一位小数）。', '6\n5 2 2 3 4 6', '3.67 2 3.5');

-- ----------------------------
-- Table structure for bm_oj_option_submit
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_option_submit`;
CREATE TABLE `bm_oj_option_submit`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `problem_id` bigint NULL DEFAULT NULL COMMENT '问题id',
  `answer_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '作答状态 yes no对与错',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '提交的学生',
  `submit_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '提交类型：试卷，普通提交',
  `only_relation_id` bigint NULL DEFAULT NULL COMMENT '唯一关联键',
  `paper_id` bigint NULL DEFAULT NULL COMMENT '试卷id',
  `option_input` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户输入',
  `option_answer` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '问题答案',
  `score` int NULL DEFAULT NULL COMMENT '得分',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生选择题提交记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_option_submit
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_p_label
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_p_label`;
CREATE TABLE `bm_oj_p_label`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `problem_id` bigint NULL DEFAULT NULL COMMENT '问题id',
  `label_id` bigint NULL DEFAULT NULL COMMENT '标签id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '问题关联标签表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_p_label
-- ----------------------------
INSERT INTO `bm_oj_p_label` VALUES (1715745383776320, 1715745383776288, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1715777199669280, 1715750872023072, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1715777407287328, 1715775396118560, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1715777820426272, 1715735910940704, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1715788117442624, 1715788117442592, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1715789035995200, 1715789035995168, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1715790277509184, 1715790277509152, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1715791074426944, 1715791074426912, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1715791900704800, 1715791804235808, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1715792571793472, 1715792571793440, 1714295205265440);
INSERT INTO `bm_oj_p_label` VALUES (1716861196566560, 1716831922421792, 1716831666569248);

-- ----------------------------
-- Table structure for bm_oj_p_option
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_p_option`;
CREATE TABLE `bm_oj_p_option`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `problem_id` bigint NULL DEFAULT NULL COMMENT '问题id',
  `problem_option` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '问题选项：例如A、B、C；判断为yes,no',
  `problem_o_content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '问题选项内容,选择为选择内容，判断值为yes，no',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '单选、多选、判断选项表\r\n' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_p_option
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_problem
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_problem`;
CREATE TABLE `bm_oj_problem`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `problem_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION',
  `problem_description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '问题描述',
  `problem_score` int NULL DEFAULT NULL COMMENT '问题分值',
  `problem_level` int NULL DEFAULT NULL COMMENT '问题难易等级',
  `problem_category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '多级',
  `problem_category_id` bigint NULL DEFAULT NULL COMMENT '分类id，本级id',
  `problem_category_ancestors` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '分类id 逗号隔开',
  `problem_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否启用',
  `problem_sub_num` int NULL DEFAULT NULL COMMENT '题目提交量',
  `problem_ac_num` int NULL DEFAULT NULL COMMENT '题目ac量',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除-1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '问题表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_problem
-- ----------------------------
INSERT INTO `bm_oj_problem` VALUES (1715735910940704, 'operation', '# 描述\n\n```\nJames同学发现了在二维数组中有这样一类数，这个数正好比自己上下左右四个方向的数都大（由于\n需要比四个方向的数都大，因此这个数不可能在第一行、最后一行、第一列、最后一列），James把\n它们称为靶心数，请你编程求出一个二维数组的靶心数有哪些，输出他们。\n```\n\n## 输入\n\n```\n第一行是两个整数n和m（n和m都是4~100之间的整数），代表接下来的二维数组有n行m列。\n接下来n行，每行有m个整数。\n```\n\n# 输出\n\n```\n请按照输入的顺序输出满足条件的靶心数，每行1个。\n```', 100, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 7, 7, 1715591429750848, '2025-12-04 09:23:56', 1715782926991456, '2025-12-10 14:18:12', 1);
INSERT INTO `bm_oj_problem` VALUES (1715750872023072, 'operation', '# 描述\n\n```\n在一个n行m列的二维数组中，有若干奇数和偶数，请编程统计出这个二维数组中，奇数和偶数分别有多少个？\n```\n\n## 输入\n\n```\n第一行是两个整数n和m（n和m都是4~100之间的整数），代表接下来的二维数组有n行m列。\n接下来n行，每行有m个整数。（这些整数都是0~9999之间的整数）\n```\n\n# 输出\n\n```\n第一行是两个整数n和m（n和m都是4~100之间的整数），代表接下来的二维数组有n行m列。\n接下来n行，每行有m个整数。（这些整数都是0~9999之间的整数）\n```', 0, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 2, 2, 1715591429750848, '2025-12-04 11:22:51', 1715782926991456, '2025-12-10 14:18:12', 1);
INSERT INTO `bm_oj_problem` VALUES (1715775396118560, 'operation', '# 描述\n\n```\n给出两幅相同大小的黑白图像（用0-1矩阵，0代表白色，1代表黑色）表示，求它们的相似度。\n说明：若两幅图像在相同位置上的像素点颜色的值相同，则称它们在该位置具有相同的像素点。两幅图像的相似度定义为相同像素点数占总像素点数的百分比。\n比如：输入\n2 2\n1 0\n0 1\n1 1\n1 1\n数据解释：第一行的2 2表示图像的尺寸是2行，每行2个整数；接下来的两行数据1 0和0 1表示第一幅图片的数值，再接下来两行数据1 1和1 1表示第二幅图片的数值；从数据上可以看出，两幅图片有2个数是相等的，因此两幅图片的相似度为50%，实际输出不需要输出百分号，结果保留2位小数，因此实际输出50.00。\n```\n\n## 输入\n\n```\n第一行包含两个整数n和m，表示图像的行数和列数，中间用单个空格隔开。1 <= n <= 100，1 <= m <= 100。\n之后n行，每行m个整数0或1，表示第一幅黑白图像上各像素点的颜色。相邻两个数之间用单个空格隔开。\n之后n行，每行m个整数0或1，表示第二幅黑白图像上各像素点的颜色。相邻两个数之间用单个空格隔开。\n```\n\n# 输出\n\n```\n一个小数，表示相似度（以百分比的形式给出，但百分号不需要显式），精确到小数点后两位。\n```', 100, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 1, 1, 1715591429750848, '2025-12-04 14:37:45', 1715593449308256, '2025-12-04 14:53:53', 1);
INSERT INTO `bm_oj_problem` VALUES (1715788117442592, 'operation', '# 描述\n\n```\n扫雷游戏是一款十分经典的单机小游戏。在 n行 m 列的雷区中有一些格子含有地雷（称之为地雷格），其他格子不含地雷（称之为非地雷格）。玩家翻开一个非地雷格时，该格将会出现一个数字——提示周围格子中有多少个是地雷格。游戏的目标是在不翻出任何地雷格的条件下，找出所有的非地雷格。\n现在给出n行m列的雷区中的地雷分布，要求计算出每个非地雷格周围的地雷格数。\n注：一个格子的周围格子包括其上、下、左、右、左上、右上、左下、右下八个方向上与之直接相邻的格子。\n```\n\n## 输入\n\n```\n输入文件第一行是用一个空格隔开的两个整数n和m，分别表示雷区的行数和列数。\n接下来 n行，每行m 个字符，描述了雷区中的地雷分布情况。字符’*’表示相应格子是地雷格，字符’?’表示相应格子是非地雷格。相邻字符之间无分隔符。\n```\n\n# 输出\n\n```\n输出文件包含 n 行，每行 m 个字符，描述整个雷区。用’*’表示地雷格，用周围的地雷个数表示非地雷格。相邻字符之间无分隔符。\n```', 100, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 1, 1, 1715591429750848, '2025-12-04 16:18:51', 1715593449308256, '2025-12-04 16:19:37', 1);
INSERT INTO `bm_oj_problem` VALUES (1715789035995168, 'operation', '# 描述\n\n```\n输入整数N，输出相应方阵。\n```\n\n## 输入\n\n```\n一个整数N。（ 0 < n < 10 )\n```\n\n# 输出\n\n```\n一个方阵，每个数字的场宽为3。\n```', 100, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 1, 1, 1715591429750848, '2025-12-04 16:26:08', 1715593449308256, '2025-12-04 16:26:25', 1);
INSERT INTO `bm_oj_problem` VALUES (1715790277509152, 'operation', '# 描述\n\n```\n输入整数N，输出相应方阵。\n```\n\n## 输入\n\n```\n一个整数N。（ 0 < n < 10 )\n```\n\n# 输出\n\n```\n一个方阵，每个数字的场宽为3。\n```\n\n', 100, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 2, 2, 1715591429750848, '2025-12-04 16:36:01', 1715593449308256, '2025-12-04 16:48:59', 1);
INSERT INTO `bm_oj_problem` VALUES (1715791074426912, 'operation', '# 描述\n\n```\n输入整数N，输出相应方阵。\n```\n\n## 输入\n\n```\n一个整数N。（ 0 < n < 10 )\n```\n\n# 输出\n\n```\n一个方阵，每个数字的场宽为3。\n```', 100, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 1, 1, 1715591429750848, '2025-12-04 16:42:20', 1715593449308256, '2025-12-04 16:42:38', 1);
INSERT INTO `bm_oj_problem` VALUES (1715791804235808, 'operation', '# 描述\n\n```\n输入整数N，输出相应方阵。\n```\n\n## 输入\n\n```\n一个整数N。（ 0 < n < 10 )\n```\n\n# 输出\n\n```\n一个方阵，每个数字的场宽为3。\n```', 100, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 1, 1, 1715591429750848, '2025-12-04 16:48:09', 1715591429750848, '2025-12-04 16:48:55', 1);
INSERT INTO `bm_oj_problem` VALUES (1715792571793440, 'operation', '# 描述\n\n```\n输入整数N，输出相应方阵。\n```\n\n## 输入\n\n```\n一个整数N。（ 0 < n < 10 )\n```\n\n# 输出\n\n```\n一个方阵，每个数字的场宽为3。\n```', 100, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 1, 1, 1715591429750848, '2025-12-04 16:54:14', 1715593449308256, '2025-12-04 16:55:01', 1);
INSERT INTO `bm_oj_problem` VALUES (1716831922421792, 'operation', '# 描述\n\n```\n求N个整数的平均数，众数和中位数。 \n小知识： \n* 众数\n 　如有9个数：17 13 17 9 17 17 3 16 17 　17出现的次数最多，即为这组数的众数。 \n* 中位数\n 　如有9个数：102 170 96 90 97 106 110 182 100\n 　将这9个数按一定的顺序（从大到小或从小到大）排列后得到：\n 　182 170 110 106 102 100 97 96 90 　正中间的一个数是102，102是这组数的中位数。\n 　而这10个数：106 99 104 120 107 112 33 102 97 100\n 　按一定顺序排列后得到：120 112 107 106 104 102 100 99 97 33\n 　正中间有两个数：104 102，中位数就是这两个数的平均数，即（104+102）/ 2 = 103。\n```\n\n## 输入\n\n```\n第一行为整数N（5 <= N <= 10000 ) 第二行为空格隔开的N个数Ai（0 <= Ai <= 100 )\n```\n\n# 输出\n\n```\n输出空格隔开的平均数 众数 中位数（平均数保留两位小数，中位数保留一位小数）。\n```', 100, 1, '阶段练习题', 1714294894886944, '0,1714294894886944', 'yes', 0, 0, 1, '2025-12-10 10:34:15', 1, '2025-12-10 14:26:55', 1);

-- ----------------------------
-- Table structure for bm_oj_problem_explain
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_problem_explain`;
CREATE TABLE `bm_oj_problem_explain`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `explain_id` bigint NULL DEFAULT NULL COMMENT '题解人id',
  `explain_username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '题解人',
  `explain_problem_id` bigint NULL DEFAULT NULL COMMENT '题解题目id',
  `explain_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '题解主体',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除-1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '题解表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_problem_explain
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_stu_paper_temp
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_stu_paper_temp`;
CREATE TABLE `bm_oj_stu_paper_temp`  (
  `id` bigint NULL DEFAULT NULL COMMENT '主键id',
  `only_relation_id` bigint NULL DEFAULT NULL COMMENT '用户与试卷的唯一关联键 bm_oj_course_stu_paper的主键',
  `paper_id` bigint NULL DEFAULT NULL COMMENT '试卷id',
  `problem_id` bigint NULL DEFAULT NULL COMMENT '问题id',
  `problem_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '问题类型',
  `course_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语言类型',
  `input` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '用户输入',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '用户id',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识'
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户试卷草稿表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_stu_paper_temp
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_submit
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_submit`;
CREATE TABLE `bm_oj_submit`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `problem_id` bigint NULL DEFAULT NULL COMMENT '问题id',
  `submit_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '提交类型',
  `paper_id` bigint NULL DEFAULT NULL COMMENT '试卷id',
  `only_relation_id` bigint NULL DEFAULT NULL COMMENT '唯一关联键',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '提交的学生',
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '提交状态',
  `opt_time` bigint NULL DEFAULT NULL COMMENT '作答时间ms',
  `opt_memory` bigint NULL DEFAULT NULL COMMENT '占用内存kb',
  `score` int NULL DEFAULT NULL COMMENT '得分',
  `code_input` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '代码输入',
  `code_output` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '代码输出',
  `language` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '语种',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人id',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '问题提交表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_submit
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_test_paper
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_test_paper`;
CREATE TABLE `bm_oj_test_paper`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `pic_id` bigint NULL DEFAULT NULL COMMENT '图片id',
  `pic_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片地址',
  `test_paper_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '试卷名称',
  `tp_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '系统评定、他评',
  `tp_category_id` bigint NULL DEFAULT NULL COMMENT '试卷分类id',
  `tp_category_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '试卷分类名称',
  `tp_category_ancestors` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '试卷分类多级id',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '试卷表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_test_paper
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_tp_item
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_tp_item`;
CREATE TABLE `bm_oj_tp_item`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `problem_id` bigint NULL DEFAULT NULL COMMENT '问题id',
  `tp_id` bigint NULL DEFAULT NULL COMMENT '试卷id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '试卷从表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_tp_item
-- ----------------------------

-- ----------------------------
-- Table structure for bm_oj_tp_label
-- ----------------------------
DROP TABLE IF EXISTS `bm_oj_tp_label`;
CREATE TABLE `bm_oj_tp_label`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `tp_id` bigint NULL DEFAULT NULL COMMENT '试卷id',
  `label_id` bigint NULL DEFAULT NULL COMMENT '标签id',
  `label_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '试卷标签关系表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_oj_tp_label
-- ----------------------------

-- ----------------------------
-- Table structure for bm_order
-- ----------------------------
DROP TABLE IF EXISTS `bm_order`;
CREATE TABLE `bm_order`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `pay_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付号',
  `pay_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付时间',
  `order_create_time` datetime NULL DEFAULT NULL COMMENT '订单创建时间',
  `order_price` int NULL DEFAULT NULL COMMENT '订单总金额',
  `order_reduced_price` int NULL DEFAULT NULL COMMENT '拉新优惠金额',
  `order_actual_price` int NULL DEFAULT NULL COMMENT '订单实际支付价格',
  `order_product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单商品名称',
  `order_consume` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单核销人',
  `consume_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '核销单号',
  `order_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单状态',
  `prepay_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '预支付id',
  `order_phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单人手机号',
  `order_consumed_id` bigint NULL DEFAULT NULL COMMENT '被核销人（此处指学生）',
  `order_consumed_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生姓名',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_order
-- ----------------------------

-- ----------------------------
-- Table structure for bm_order_item
-- ----------------------------
DROP TABLE IF EXISTS `bm_order_item`;
CREATE TABLE `bm_order_item`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `order_id` bigint NULL DEFAULT NULL COMMENT '订单id',
  `product_id` bigint NULL DEFAULT NULL COMMENT '商品id',
  `product_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品名称',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单详细商品表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_order_item
-- ----------------------------

-- ----------------------------
-- Table structure for bm_order_refund
-- ----------------------------
DROP TABLE IF EXISTS `bm_order_refund`;
CREATE TABLE `bm_order_refund`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `refund_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信方退款id',
  `out_refund_no` bigint NULL DEFAULT NULL COMMENT '关联退款订单号id',
  `transaction_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信方唯一id',
  `out_trade_no` bigint NULL DEFAULT NULL COMMENT '下单的订单id',
  `channel` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退款渠道\r\nORIGINAL: 原路退款\r\n\r\nBALANCE: 退回到余额\r\n\r\nOTHER_BALANCE: 原账户异常退到其他余额账户\r\n\r\nOTHER_BANKCARD: 原银行卡异常退到其他银行卡(发起异常退款成功后返回)\r\n\r\n',
  `user_received_account` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退款入账账户',
  `success_time` datetime NULL DEFAULT NULL COMMENT '退款成功时间',
  `create_time` datetime NULL DEFAULT NULL COMMENT '退款创建申请时间',
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退款状态\r\nSUCCESS: 退款成功\r\n\r\nCLOSED: 退款关闭\r\n\r\nPROCESSING: 退款处理中',
  `funds_account` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资金账户\r\nUNSETTLED: 未结算资金\r\n\r\nAVAILABLE: 可用余额\r\n\r\nUNAVAILABLE: 不可用余额\r\n\r\nOPERATION: 运营账户\r\n\r\nBASIC: 基本账户（含可用余额和不可用余额）\r\n\r\nECNY_BASIC: 数字人民币基本账户',
  `amount_refund` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退款总金额',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '微信退款详细信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_order_refund
-- ----------------------------

-- ----------------------------
-- Table structure for bm_org
-- ----------------------------
DROP TABLE IF EXISTS `bm_org`;
CREATE TABLE `bm_org`  (
  `id` bigint NOT NULL COMMENT '机构id',
  `org_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构名称',
  `org_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构地址',
  `org_longitude` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构经度',
  `org_latitude` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构纬度',
  `org_described` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '机构描述',
  `org_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构状态yes no 是否地图注册',
  `org_head_a` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构负责人 A',
  `org_head_b` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '机构负责人B',
  `org_business_license_id` bigint NULL DEFAULT NULL COMMENT '机构营业执照',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1未删除，-1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '机构表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_org
-- ----------------------------
INSERT INTO `bm_org` VALUES (1705992496611360, '启智编梦', '江苏省徐州市睢宁县新城区学校对面', '', '', '启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想启迪智慧，编织梦想', 'yes', '仲寒露', '王斯亮', 1715589787680800, '2025-10-11 14:50:14', 1, '2025-12-03 14:02:42', 1, 1);

-- ----------------------------
-- Table structure for bm_pat_stu_relation
-- ----------------------------
DROP TABLE IF EXISTS `bm_pat_stu_relation`;
CREATE TABLE `bm_pat_stu_relation`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `patriarch_id` bigint NULL DEFAULT NULL COMMENT '家长 id',
  `patriarch_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家长姓名',
  `student_id` bigint NULL DEFAULT NULL COMMENT '学生 id',
  `student_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生姓名',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家长和学生关联信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_pat_stu_relation
-- ----------------------------
INSERT INTO `bm_pat_stu_relation` VALUES (1715593378005056, 1715592849522720, '系统活动用户', 1715593378005024, '仲寒露', 1, '2025-12-03 14:31:12', 1, '2025-12-03 14:31:12', 1);
INSERT INTO `bm_pat_stu_relation` VALUES (1715593449308224, 1715592849522720, '系统活动用户', 1715593449308192, '王斯亮', 1, '2025-12-03 14:31:45', 1, '2025-12-03 14:31:45', 1);

-- ----------------------------
-- Table structure for bm_patch_order
-- ----------------------------
DROP TABLE IF EXISTS `bm_patch_order`;
CREATE TABLE `bm_patch_order`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `patch_order_no` bigint NULL DEFAULT NULL COMMENT '补单支付id',
  `patch_create_time` datetime NULL DEFAULT NULL COMMENT '补单时间',
  `patch_price` int NULL DEFAULT NULL COMMENT '补单总计价格',
  `patch_reduced_price` int NULL DEFAULT NULL COMMENT '补单优惠价格',
  `patch_actual_price` int NULL DEFAULT NULL COMMENT '补单实际价格',
  `patch_product_id` bigint NULL DEFAULT NULL COMMENT '补单商品id',
  `patch_product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '补单商品名称',
  `patch_consume_id` bigint NULL DEFAULT NULL COMMENT '补单和小人id 学生id',
  `patch_consume` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '补单核销人',
  `patch_phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '补单人手机号',
  `patch_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '补单状态',
  `patch_handler_id` bigint NULL DEFAULT NULL COMMENT '补单操作人id',
  `patch_handler_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '补单操作人姓名',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '补单（便于线下收款）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_patch_order
-- ----------------------------

-- ----------------------------
-- Table structure for bm_patriarch
-- ----------------------------
DROP TABLE IF EXISTS `bm_patriarch`;
CREATE TABLE `bm_patriarch`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `pat_avatar_id` bigint NULL DEFAULT NULL COMMENT '家长头像',
  `pat_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家长姓名',
  `pat_phone` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家长手机号',
  `pat_wx` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家长微信',
  `pat_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家长地址',
  `pull_amount` int NOT NULL DEFAULT 0 COMMENT '拉新金额',
  `invitation_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邀请码',
  `subscribe_message` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'no' COMMENT '是否订阅消息',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家长表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_patriarch
-- ----------------------------
INSERT INTO `bm_patriarch` VALUES (1715592849522720, 1715592845328416, '系统活动用户', '15311111111', '', '江苏省徐州市睢宁县启智编梦', 0, '31aFbe6', 'no', 1, '2025-12-03 14:26:59', 1, '2025-12-03 14:26:59', 1);

-- ----------------------------
-- Table structure for bm_poster
-- ----------------------------
DROP TABLE IF EXISTS `bm_poster`;
CREATE TABLE `bm_poster`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `poster_file_id` bigint NULL DEFAULT NULL COMMENT '图片id',
  `poster_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片地址',
  `poster_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '（线下首页推荐海报）（线下运营宣传）（小程序首页）（小程序课程）（家校一体推广）',
  `poster_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '海报状态、使用、未使用',
  `poster_opt_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '绘画人',
  `jump_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转地址',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '海报统一管理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_poster
-- ----------------------------
INSERT INTO `bm_poster` VALUES (1713050266632224, 1720316887826464, 'https://www.qzbm-online.com:9000/e-mode-bucket/Group 22@3x.png', 'mini_course_page', 'yes', '启智编梦', '', 1, '2025-11-19 13:40:21', 1715590060310592, '2025-12-29 16:10:19', 1);
INSERT INTO `bm_poster` VALUES (1713050291798048, 1720316973809696, 'https://www.qzbm-online.com:9000/e-mode-bucket/home_cpp@2x.png', 'mini_home_page', 'yes', '启智编梦', '', 1, '2025-11-19 13:40:34', 1715590060310592, '2025-12-29 16:10:58', 1);
INSERT INTO `bm_poster` VALUES (1713050312769568, 1720316988489760, 'https://www.qzbm-online.com:9000/e-mode-bucket/python@2x.png', 'mini_home_page', 'yes', '启智编梦', '', 1, '2025-11-19 13:40:43', 1715590060310592, '2025-12-29 16:11:06', 1);
INSERT INTO `bm_poster` VALUES (1713050331644000, 1720317007364128, 'https://www.qzbm-online.com:9000/e-mode-bucket/scratch@2x.png', 'mini_home_page', 'yes', '启智编梦', '', 1, '2025-11-19 13:40:53', 1715590060310592, '2025-12-29 16:11:15', 1);
INSERT INTO `bm_poster` VALUES (1713050350518304, 1720317019947040, 'https://www.qzbm-online.com:9000/e-mode-bucket/无人机@2x.png', 'mini_home_page', 'yes', '启智编梦', '', 1, '2025-11-19 13:41:02', 1715590060310592, '2025-12-29 16:11:21', 1);
INSERT INTO `bm_poster` VALUES (1713110515712032, 1713110507323424, 'https://www.qzbm-online.com:9000/e-mode-bucket/u=952543665,268529152&fm=253&app=138&f=JPEG.jpeg', 'up_window', 'yes', '123', '/pages/courseDetail/courseDetail?id= 1713100109643808', 1, '2025-11-19 21:39:11', 1, '2025-11-19 21:39:32', 1);

-- ----------------------------
-- Table structure for bm_product
-- ----------------------------
DROP TABLE IF EXISTS `bm_product`;
CREATE TABLE `bm_product`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `product_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程首页展示图片',
  `product_url_id` bigint NULL DEFAULT NULL COMMENT '课程首页展示图片id',
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程名称',
  `product_hour` int NULL DEFAULT NULL COMMENT '课程课时',
  `product_price` int NULL DEFAULT NULL COMMENT '商品价格',
  `product_reduced_price` int NULL DEFAULT NULL COMMENT '优惠后价格',
  `recommend_age` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '推荐年龄',
  `course_detail` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '课程详细介绍，默认写死',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程描述',
  `product_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '体验 长期 课程类型',
  `course_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程语言类型',
  `class_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '授课类型，线上、线下....',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程状态',
  `class_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程授课区间（周末、暑假）',
  `show_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上下架状态',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '课程商品表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_product
-- ----------------------------

-- ----------------------------
-- Table structure for bm_pull_new
-- ----------------------------
DROP TABLE IF EXISTS `bm_pull_new`;
CREATE TABLE `bm_pull_new`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `source_patriarch_id` bigint NULL DEFAULT NULL COMMENT '拉新人id',
  `source_patriarch_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拉新人姓名',
  `invitation_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邀请码',
  `new_patriarch_id` bigint NULL DEFAULT NULL COMMENT '被拉新人id',
  `new_patriarch_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '被拉新人姓名',
  `reward` int NULL DEFAULT NULL COMMENT '奖励',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '原因',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '拉新统一汇总表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_pull_new
-- ----------------------------

-- ----------------------------
-- Table structure for bm_repair_course
-- ----------------------------
DROP TABLE IF EXISTS `bm_repair_course`;
CREATE TABLE `bm_repair_course`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `repair_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '补课名称',
  `cur_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程类型',
  `week_one` int NULL DEFAULT NULL COMMENT '周几',
  `repair_start_time` datetime NULL DEFAULT NULL COMMENT '补课开始时间',
  `repair_end_time` datetime NULL DEFAULT NULL COMMENT '补课结束时间',
  `repair_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '补课状态 yes no',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '补课数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_repair_course
-- ----------------------------

-- ----------------------------
-- Table structure for bm_repair_relation_file
-- ----------------------------
DROP TABLE IF EXISTS `bm_repair_relation_file`;
CREATE TABLE `bm_repair_relation_file`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `repair_id` bigint NULL DEFAULT NULL COMMENT '补课 id',
  `file_id` bigint NULL DEFAULT NULL COMMENT '文件 id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '补课关联的文件信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_repair_relation_file
-- ----------------------------

-- ----------------------------
-- Table structure for bm_repair_relation_lack
-- ----------------------------
DROP TABLE IF EXISTS `bm_repair_relation_lack`;
CREATE TABLE `bm_repair_relation_lack`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `repair_id` bigint NULL DEFAULT NULL COMMENT '补课 id',
  `lack_id` bigint NULL DEFAULT NULL COMMENT '缺课 id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '补课关联缺课数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_repair_relation_lack
-- ----------------------------

-- ----------------------------
-- Table structure for bm_stu_class_grade
-- ----------------------------
DROP TABLE IF EXISTS `bm_stu_class_grade`;
CREATE TABLE `bm_stu_class_grade`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生id',
  `stu_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生姓名',
  `course_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课程类型',
  `class_grade_id` bigint NULL DEFAULT NULL COMMENT '班级id',
  `class_grade_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '班级名称',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生和班级关系' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_stu_class_grade
-- ----------------------------

-- ----------------------------
-- Table structure for bm_stu_class_hour
-- ----------------------------
DROP TABLE IF EXISTS `bm_stu_class_hour`;
CREATE TABLE `bm_stu_class_hour`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `class_hour_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '课时类型',
  `class_hour` bigint NULL DEFAULT NULL COMMENT '课时默认乘 100 计算逻辑',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生 id',
  `stu_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生与课时关系' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_stu_class_hour
-- ----------------------------

-- ----------------------------
-- Table structure for bm_stu_consume_class_hour
-- ----------------------------
DROP TABLE IF EXISTS `bm_stu_consume_class_hour`;
CREATE TABLE `bm_stu_consume_class_hour`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生id',
  `stu_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生姓名',
  `consume_class_hour` bigint NULL DEFAULT NULL COMMENT '消耗课时',
  `class_hour_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消耗课时类型',
  `cur_id` bigint NULL DEFAULT NULL COMMENT '消耗课程id',
  `cur_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消耗的课程名称',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生课时消耗表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_stu_consume_class_hour
-- ----------------------------

-- ----------------------------
-- Table structure for bm_student
-- ----------------------------
DROP TABLE IF EXISTS `bm_student`;
CREATE TABLE `bm_student`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `stu_avatar_id` bigint NULL DEFAULT NULL COMMENT '学生头像id',
  `stu_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生姓名',
  `stu_sex` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生性别',
  `stu_birth` datetime NULL DEFAULT NULL COMMENT '学生生日（出生日期）',
  `stu_cur_school_id` bigint NULL DEFAULT NULL COMMENT '学校id',
  `stu_cur_school` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生当前学校',
  `stu_cur_grade_id` bigint NULL DEFAULT NULL COMMENT '年级id',
  `stu_cur_grade` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学生当前年级',
  `oj_flag` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否开启oj标识',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识-1已删除 1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_student
-- ----------------------------
INSERT INTO `bm_student` VALUES (1715593378005024, 1715593369616416, '仲寒露', 'male', '2003-10-09 00:00:00', 25, '睢宁县菁华（初中，高中）', 111, '高三', 'yes', 1, '2025-12-03 14:31:12', 1, '2025-12-03 14:31:12', 1);
INSERT INTO `bm_student` VALUES (1715593449308192, 1715593443016736, '王斯亮', 'male', '2000-09-09 00:00:00', 27, '睢宁县新世纪中学', 111, '高三', 'yes', 1, '2025-12-03 14:31:45', 1715590060310592, '2025-12-03 17:17:44', 1);

-- ----------------------------
-- Table structure for bm_student_constant
-- ----------------------------
DROP TABLE IF EXISTS `bm_student_constant`;
CREATE TABLE `bm_student_constant`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型school 学校  grade 年级 ',
  `constant_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'key 值',
  `constant_value` int NULL DEFAULT NULL COMMENT '计算值',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生学校与年级常量数据表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_student_constant
-- ----------------------------
INSERT INTO `bm_student_constant` VALUES (1, 'school', '睢宁县宁海小学', 0);
INSERT INTO `bm_student_constant` VALUES (2, 'school', '睢宁县第五实验小学', 0);
INSERT INTO `bm_student_constant` VALUES (3, 'school', '睢宁县第四实验小学', 0);
INSERT INTO `bm_student_constant` VALUES (4, 'school', '睢宁县第三实验小学', 0);
INSERT INTO `bm_student_constant` VALUES (5, 'school', '睢宁县第二实验小学', 0);
INSERT INTO `bm_student_constant` VALUES (6, 'school', '睢宁县实验小学', 0);
INSERT INTO `bm_student_constant` VALUES (7, 'school', '睢宁县东城区实验学校', 0);
INSERT INTO `bm_student_constant` VALUES (8, 'school', '睢宁县城西实验小学', 0);
INSERT INTO `bm_student_constant` VALUES (9, 'school', '睢宁县南门实验小学', 0);
INSERT INTO `bm_student_constant` VALUES (10, 'school', '睢宁县新城区实验小学', 0);
INSERT INTO `bm_student_constant` VALUES (11, 'school', '睢宁县高铁商务区实验小学', 0);
INSERT INTO `bm_student_constant` VALUES (12, 'school', '睢宁县五里堂小学', 0);
INSERT INTO `bm_student_constant` VALUES (13, 'school', '睢宁县八里小学', 0);
INSERT INTO `bm_student_constant` VALUES (14, 'school', '睢宁县菁华小学', 0);
INSERT INTO `bm_student_constant` VALUES (15, 'school', '睢宁县第二中学', 0);
INSERT INTO `bm_student_constant` VALUES (16, 'school', '睢宁县南门实验学校（初中部）', 0);
INSERT INTO `bm_student_constant` VALUES (17, 'school', '睢宁县城西实验学校（初中部）', 0);
INSERT INTO `bm_student_constant` VALUES (18, 'school', '睢宁县新城区初级中学', 0);
INSERT INTO `bm_student_constant` VALUES (19, 'school', '睢宁县第一中学附属中学（北睢中初中）', 0);
INSERT INTO `bm_student_constant` VALUES (20, 'school', '睢宁县附中（南睢中初中）', 0);
INSERT INTO `bm_student_constant` VALUES (21, 'school', '睢宁县田家炳中学（初中部）', 0);
INSERT INTO `bm_student_constant` VALUES (22, 'school', '睢宁县高铁商务区学校（初中部）', 0);
INSERT INTO `bm_student_constant` VALUES (23, 'school', '睢宁县东城区实验学校（初中部）', 0);
INSERT INTO `bm_student_constant` VALUES (24, 'school', '睢宁县人民路实验学校（初中部）', 0);
INSERT INTO `bm_student_constant` VALUES (25, 'school', '睢宁县菁华（初中，高中）', 0);
INSERT INTO `bm_student_constant` VALUES (26, 'school', '睢宁县文华（初中，高中）', 0);
INSERT INTO `bm_student_constant` VALUES (27, 'school', '睢宁县新世纪中学', 0);
INSERT INTO `bm_student_constant` VALUES (28, 'school', '睢宁县宁海中学', 0);
INSERT INTO `bm_student_constant` VALUES (100, 'grade', '一年级', 1);
INSERT INTO `bm_student_constant` VALUES (101, 'grade', '二年级', 2);
INSERT INTO `bm_student_constant` VALUES (102, 'grade', '三年级', 3);
INSERT INTO `bm_student_constant` VALUES (103, 'grade', '四年级', 4);
INSERT INTO `bm_student_constant` VALUES (104, 'grade', '五年级', 5);
INSERT INTO `bm_student_constant` VALUES (105, 'grade', '六年级', 6);
INSERT INTO `bm_student_constant` VALUES (106, 'grade', '初一', 7);
INSERT INTO `bm_student_constant` VALUES (107, 'grade', '初二', 8);
INSERT INTO `bm_student_constant` VALUES (108, 'grade', '初三', 9);
INSERT INTO `bm_student_constant` VALUES (109, 'grade', '高一', 10);
INSERT INTO `bm_student_constant` VALUES (110, 'grade', '高二', 11);
INSERT INTO `bm_student_constant` VALUES (111, 'grade', '高三', 12);

-- ----------------------------
-- Table structure for bm_teacher
-- ----------------------------
DROP TABLE IF EXISTS `bm_teacher`;
CREATE TABLE `bm_teacher`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `tea_avatar_id` bigint NULL DEFAULT NULL COMMENT '教师头像',
  `tea_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教师名称',
  `sex` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教师性别',
  `tea_phone` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教师手机号',
  `tea_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教师邮箱',
  `tea_org_id` bigint NULL DEFAULT NULL COMMENT '归属机构id',
  `tea_org_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '归属机构名称',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '老师表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_teacher
-- ----------------------------
INSERT INTO `bm_teacher` VALUES (1715590060310560, 1715590056116256, '仲寒露', 'male', '15312665707', 'zhl14208657571598@163.com', 1705992496611360, '启智编梦', 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher` VALUES (1715591429750816, 1715591427653664, '王斯亮', 'male', '15251468365', '', 1705992496611360, '启智编梦', 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);

-- ----------------------------
-- Table structure for bm_teacher_intention
-- ----------------------------
DROP TABLE IF EXISTS `bm_teacher_intention`;
CREATE TABLE `bm_teacher_intention`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `teacher_id` bigint NULL DEFAULT NULL COMMENT '教师主键 id',
  `teacher_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '教师名称',
  `intention_cur_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '意向时间',
  `class_grade_id` bigint NULL DEFAULT NULL COMMENT '班级 id',
  `class_grade_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '班级名称',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人 id',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人 id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教师意向时间关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_teacher_intention
-- ----------------------------
INSERT INTO `bm_teacher_intention` VALUES (1715590060310656, 1715590060310560, '仲寒露', 'short_monday_up_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310688, 1715590060310560, '仲寒露', 'short_monday_down_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310720, 1715590060310560, '仲寒露', 'short_monday_down_two', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310752, 1715590060310560, '仲寒露', 'short_tuesday_up_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310784, 1715590060310560, '仲寒露', 'short_tuesday_down_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310816, 1715590060310560, '仲寒露', 'short_tuesday_down_two', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310848, 1715590060310560, '仲寒露', 'short_wednesday_up_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310880, 1715590060310560, '仲寒露', 'short_wednesday_down_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310912, 1715590060310560, '仲寒露', 'short_wednesday_down_two', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310944, 1715590060310560, '仲寒露', 'short_thursday_up_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060310976, 1715590060310560, '仲寒露', 'short_thursday_down_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311008, 1715590060310560, '仲寒露', 'short_thursday_down_two', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311040, 1715590060310560, '仲寒露', 'short_friday_up_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311072, 1715590060310560, '仲寒露', 'short_friday_down_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311104, 1715590060310560, '仲寒露', 'short_friday_down_two', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311136, 1715590060310560, '仲寒露', 'long_saturday_up_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311168, 1715590060310560, '仲寒露', 'long_saturday_down_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311200, 1715590060310560, '仲寒露', 'long_saturday_down_two', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311232, 1715590060310560, '仲寒露', 'long_sunday_up_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311264, 1715590060310560, '仲寒露', 'long_sunday_down_one', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715590060311296, 1715590060310560, '仲寒露', 'long_sunday_down_two', NULL, NULL, 1, '2025-12-03 14:04:49', 1, '2025-12-03 14:04:49', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429750912, 1715591429750816, '王斯亮', 'short_monday_up_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429750944, 1715591429750816, '王斯亮', 'short_monday_down_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429750976, 1715591429750816, '王斯亮', 'short_monday_down_two', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751008, 1715591429750816, '王斯亮', 'short_tuesday_up_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751040, 1715591429750816, '王斯亮', 'short_tuesday_down_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751072, 1715591429750816, '王斯亮', 'short_tuesday_down_two', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751104, 1715591429750816, '王斯亮', 'short_wednesday_up_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751136, 1715591429750816, '王斯亮', 'short_wednesday_down_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751168, 1715591429750816, '王斯亮', 'short_wednesday_down_two', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751200, 1715591429750816, '王斯亮', 'short_thursday_up_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751232, 1715591429750816, '王斯亮', 'short_thursday_down_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751264, 1715591429750816, '王斯亮', 'short_thursday_down_two', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751296, 1715591429750816, '王斯亮', 'short_friday_up_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751328, 1715591429750816, '王斯亮', 'short_friday_down_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751360, 1715591429750816, '王斯亮', 'short_friday_down_two', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751392, 1715591429750816, '王斯亮', 'long_saturday_up_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751424, 1715591429750816, '王斯亮', 'long_saturday_down_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751456, 1715591429750816, '王斯亮', 'long_saturday_down_two', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751488, 1715591429750816, '王斯亮', 'long_sunday_up_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751520, 1715591429750816, '王斯亮', 'long_sunday_down_one', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1715591429751552, 1715591429750816, '王斯亮', 'long_sunday_down_two', NULL, NULL, 1, '2025-12-03 14:15:43', 1, '2025-12-03 14:15:43', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676224, 1716882396676128, '王斯明', 'short_monday_up_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676256, 1716882396676128, '王斯明', 'short_monday_down_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676288, 1716882396676128, '王斯明', 'short_monday_down_two', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676320, 1716882396676128, '王斯明', 'short_tuesday_up_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676352, 1716882396676128, '王斯明', 'short_tuesday_down_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676384, 1716882396676128, '王斯明', 'short_tuesday_down_two', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676416, 1716882396676128, '王斯明', 'short_wednesday_up_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676448, 1716882396676128, '王斯明', 'short_wednesday_down_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676480, 1716882396676128, '王斯明', 'short_wednesday_down_two', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676512, 1716882396676128, '王斯明', 'short_thursday_up_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676544, 1716882396676128, '王斯明', 'short_thursday_down_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676576, 1716882396676128, '王斯明', 'short_thursday_down_two', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676608, 1716882396676128, '王斯明', 'short_friday_up_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676640, 1716882396676128, '王斯明', 'short_friday_down_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676672, 1716882396676128, '王斯明', 'short_friday_down_two', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676704, 1716882396676128, '王斯明', 'long_saturday_up_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676736, 1716882396676128, '王斯明', 'long_saturday_down_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676768, 1716882396676128, '王斯明', 'long_saturday_down_two', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676800, 1716882396676128, '王斯明', 'long_sunday_up_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676832, 1716882396676128, '王斯明', 'long_sunday_down_one', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);
INSERT INTO `bm_teacher_intention` VALUES (1716882396676864, 1716882396676128, '王斯明', 'long_sunday_down_two', NULL, NULL, 1, '2025-12-10 17:15:23', 1, '2025-12-10 17:15:23', 1);

-- ----------------------------
-- Table structure for bm_tutor_apply
-- ----------------------------
DROP TABLE IF EXISTS `bm_tutor_apply`;
CREATE TABLE `bm_tutor_apply`  (
  `id` bigint NULL DEFAULT NULL COMMENT '主键 id',
  `apply_stu_id` bigint NULL DEFAULT NULL COMMENT '申请人 id',
  `apply_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请人姓名',
  `apply_subject` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请科目',
  `apply_start_time` datetime NULL DEFAULT NULL COMMENT '申请开始时间',
  `apply_end_time` datetime NULL DEFAULT NULL COMMENT '申请结束时间',
  `apply_tutor_id` bigint NULL DEFAULT NULL COMMENT '申请家教老师 id',
  `apply_tutor_tea_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请家教老师姓名',
  `expend_class_hour` int NULL DEFAULT NULL COMMENT '消耗课时',
  `apply_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请地址',
  `apply_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请状态',
  `apply_phone` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '申请手机号',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除'
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家教申请' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_tutor_apply
-- ----------------------------

-- ----------------------------
-- Table structure for bm_tutor_teacher
-- ----------------------------
DROP TABLE IF EXISTS `bm_tutor_teacher`;
CREATE TABLE `bm_tutor_teacher`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `tea_id` bigint NULL DEFAULT NULL COMMENT '教师 id',
  `tea_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家教老师名称',
  `tea_avatar_id` bigint NULL DEFAULT NULL COMMENT '家教老师头像id',
  `tea_avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '家教老师头像地址',
  `give_class_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '授课范围 python 、 c++等',
  `leisure_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '空闲时间',
  `tutor_detail` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '教师详细介绍',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识 1 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家教老师' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_tutor_teacher
-- ----------------------------

-- ----------------------------
-- Table structure for bm_user_oj
-- ----------------------------
DROP TABLE IF EXISTS `bm_user_oj`;
CREATE TABLE `bm_user_oj`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `stu_id` bigint NULL DEFAULT NULL COMMENT '学生id',
  `user_id` bigint NULL DEFAULT NULL COMMENT '系统用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '学生OJ账户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_user_oj
-- ----------------------------
INSERT INTO `bm_user_oj` VALUES (1715593378005120, 1715593378005024, 1715593378005088);
INSERT INTO `bm_user_oj` VALUES (1715593449308288, 1715593449308192, 1715593449308256);

-- ----------------------------
-- Table structure for bm_user_patriarch
-- ----------------------------
DROP TABLE IF EXISTS `bm_user_patriarch`;
CREATE TABLE `bm_user_patriarch`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `patriarch_id` bigint NULL DEFAULT NULL COMMENT '家长主键id',
  `user_id` bigint NULL DEFAULT NULL COMMENT '系统用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家长与系统用关联' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_user_patriarch
-- ----------------------------

-- ----------------------------
-- Table structure for bm_user_teacher
-- ----------------------------
DROP TABLE IF EXISTS `bm_user_teacher`;
CREATE TABLE `bm_user_teacher`  (
  `id` bigint NOT NULL COMMENT '主键 id',
  `tea_id` bigint NULL DEFAULT NULL COMMENT '教师 id',
  `user_id` bigint NULL DEFAULT NULL COMMENT '账户 id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '教师与系统账户关联关系表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_user_teacher
-- ----------------------------
INSERT INTO `bm_user_teacher` VALUES (1715590060310624, 1715590060310560, 1715590060310592);
INSERT INTO `bm_user_teacher` VALUES (1715591429750880, 1715591429750816, 1715591429750848);

-- ----------------------------
-- Table structure for bm_wx
-- ----------------------------
DROP TABLE IF EXISTS `bm_wx`;
CREATE TABLE `bm_wx`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `union_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信unionId',
  `open_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信openId',
  `wx_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信名称',
  `avatar_id` bigint NULL DEFAULT NULL COMMENT '头像id',
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像本地地址',
  `phone_number` bigint NULL DEFAULT NULL COMMENT '手机号',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址，国家省市区用‘，’隔开',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '微信用户数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_wx
-- ----------------------------

-- ----------------------------
-- Table structure for bm_wx_bill
-- ----------------------------
DROP TABLE IF EXISTS `bm_wx_bill`;
CREATE TABLE `bm_wx_bill`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `trade_time` datetime NULL DEFAULT NULL COMMENT '交易时间',
  `app_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'appid',
  `mch_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商户id',
  `transaction_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信订单号',
  `out_trade_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商户订单号',
  `trade_state` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易状态',
  `product_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '商品名称',
  `total_amount` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单金额',
  `refund_amount` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '退款金额',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '微信方-交易账单数据-天统计' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_wx_bill
-- ----------------------------
INSERT INTO `bm_wx_bill` VALUES (1719911684505632, '2025-12-26 14:03:37', 'wxf669f04dc4f5c906', '1706596063', '4200002916202512267540338722', '1719757290078240', 'SUCCESS', 'C++体系课', '0.01', '0.00', '2025-12-27 10:30:01');
INSERT INTO `bm_wx_bill` VALUES (1719911684505664, '2025-12-26 14:26:45', 'wxf669f04dc4f5c906', '1706596063', '4200002916202512267540338722', '1719757290078240', 'REFUND', 'C++体系课', '0.00', '0.01', '2025-12-27 10:30:01');

-- ----------------------------
-- Table structure for bm_wx_patriarch
-- ----------------------------
DROP TABLE IF EXISTS `bm_wx_patriarch`;
CREATE TABLE `bm_wx_patriarch`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `wx_id` bigint NULL DEFAULT NULL COMMENT '微信用户数据主键id',
  `patriarch_id` bigint NULL DEFAULT NULL COMMENT '家长数据id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '微信用户与家长信息绑定' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of bm_wx_patriarch
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `config_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置名称',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置key',
  `config_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置实际值',
  `config_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态 yes no',
  `show_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否展示 yes no',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `del_flag` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识 1未删除，-1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '全局参数配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1648563337560096, '初始化密码', 'init_password', '123456', 'yes', 'yes', '2024-11-28 16:04:17', 1, '2025-08-01 16:24:15', 1, 1);
INSERT INTO `sys_config` VALUES (1648563337560097, 'Python课程默认图片', 'python_url', '1', 'yes', 'yes', '2024-11-28 16:04:17', 1, '2025-11-19 20:10:17', 1, 1);
INSERT INTO `sys_config` VALUES (1648563337560098, 'C++课程默认图片', 'cpp_url', '1', 'yes', 'yes', '2024-11-28 16:04:17', 1, '2025-11-19 20:10:20', 1, 1);
INSERT INTO `sys_config` VALUES (1648563337560099, 'Scratch课程默认图片', 'scratch_url', '1', 'yes', 'yes', '2024-11-28 16:04:17', 1, '2025-11-19 20:10:24', 1, 1);
INSERT INTO `sys_config` VALUES (1697490036326432, 'AI对话单轮次数', 'ai_chat_limit_size', '20', 'yes', 'yes', '2025-08-25 16:38:46', 1, '2025-08-25 16:38:46', 1, 1);

-- ----------------------------
-- Table structure for sys_file
-- ----------------------------
DROP TABLE IF EXISTS `sys_file`;
CREATE TABLE `sys_file`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `file_name` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名',
  `file_url` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件存储路径',
  `file_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件存储类型枚举值',
  `file_device_by` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件存储端',
  `bucket_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '桶名称',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人id',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人id',
  `del_flag` tinyint(1) NULL DEFAULT 1 COMMENT '删除标识1未删除，-1已删除 默认值1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统文件表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_file
-- ----------------------------
INSERT INTO `sys_file` VALUES (1720316887826464, 'Group 22@3x', 'Group 22@3x.png', 'image/png', 'pc', 'e-mode-bucket', '2025-12-29 16:10:17', 1715590060310592, '2025-12-29 16:10:17', 1715590060310592, 1);
INSERT INTO `sys_file` VALUES (1720316973809696, 'home_cpp@2x', 'home_cpp@2x.png', 'image/png', 'pc', 'e-mode-bucket', '2025-12-29 16:10:57', 1715590060310592, '2025-12-29 16:10:57', 1715590060310592, 1);
INSERT INTO `sys_file` VALUES (1720316988489760, 'python@2x', 'python@2x.png', 'image/png', 'pc', 'e-mode-bucket', '2025-12-29 16:11:05', 1715590060310592, '2025-12-29 16:11:05', 1715590060310592, 1);
INSERT INTO `sys_file` VALUES (1720317007364128, 'scratch@2x', 'scratch@2x.png', 'image/png', 'pc', 'e-mode-bucket', '2025-12-29 16:11:13', 1715590060310592, '2025-12-29 16:11:13', 1715590060310592, 1);
INSERT INTO `sys_file` VALUES (1720317019947040, '无人机@2x', '无人机@2x.png', 'image/png', 'pc', 'e-mode-bucket', '2025-12-29 16:11:20', 1715590060310592, '2025-12-29 16:11:20', 1715590060310592, 1);

-- ----------------------------
-- Table structure for sys_login_opt
-- ----------------------------
DROP TABLE IF EXISTS `sys_login_opt`;
CREATE TABLE `sys_login_opt`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户账户名',
  `opt_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作ip',
  `opt_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作地址',
  `browser` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '浏览器类型',
  `system_os` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作系统',
  `status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作是否成功',
  `opt_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型，登入，登出',
  `opt_msg` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作结果消息',
  `opt_time` datetime NULL DEFAULT NULL COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统登入登出信息记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_login_opt
-- ----------------------------
INSERT INTO `sys_login_opt` VALUES (1719766353969184, '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'logout', 'LOGOUT_SUCCESS', '2025-12-26 15:15:01');
INSERT INTO `sys_login_opt` VALUES (1719766993600576, '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'login', 'LOGIN_SUCCESS', '2025-12-26 15:20:06');
INSERT INTO `sys_login_opt` VALUES (1719767020863520, '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'logout', 'LOGOUT_SUCCESS', '2025-12-26 15:20:20');
INSERT INTO `sys_login_opt` VALUES (1719767027154976, '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'no', 'login', 'ACCOUNT_PASSWORD_ERROR', '2025-12-26 15:20:23');
INSERT INTO `sys_login_opt` VALUES (1719767029252128, '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'no', 'login', 'ACCOUNT_PASSWORD_ERROR', '2025-12-26 15:20:24');
INSERT INTO `sys_login_opt` VALUES (1719767037640736, '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'login', 'LOGIN_SUCCESS', '2025-12-26 15:20:27');
INSERT INTO `sys_login_opt` VALUES (1719772918054944, '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'logout', 'LOGOUT_SUCCESS', '2025-12-26 16:07:12');
INSERT INTO `sys_login_opt` VALUES (1719772939026464, 'admin', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'logout', 'LOGOUT_SUCCESS', '2025-12-26 16:07:21');
INSERT INTO `sys_login_opt` VALUES (1720316745220128, 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'login', 'LOGIN_SUCCESS', '2025-12-29 16:09:09');
INSERT INTO `sys_login_opt` VALUES (1720483626090528, '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'login', 'LOGIN_SUCCESS', '2025-12-30 14:15:24');
INSERT INTO `sys_login_opt` VALUES (1720485383503936, 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'login', 'LOGIN_SUCCESS', '2025-12-30 14:29:21');
INSERT INTO `sys_login_opt` VALUES (1720486578880544, 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'logout', 'LOGOUT_SUCCESS', '2025-12-30 14:38:51');
INSERT INTO `sys_login_opt` VALUES (1720690340266048, 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'yes', 'login', 'LOGIN_SUCCESS', '2025-12-31 17:38:13');
INSERT INTO `sys_login_opt` VALUES (1721360332095552, 'twsl', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'yes', 'login', 'LOGIN_SUCCESS', '2026-01-04 10:22:49');
INSERT INTO `sys_login_opt` VALUES (1721360378232928, '王斯亮#2', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'yes', 'login', 'LOGIN_SUCCESS', '2026-01-04 10:23:12');

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息标头',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '消息的内容',
  `send_id` bigint NULL DEFAULT NULL COMMENT '消息发送者的id',
  `notice_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息的类型',
  `send_time` datetime NULL DEFAULT NULL COMMENT '发送时间',
  `message_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息状态',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '修改人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '站内信表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_notice
-- ----------------------------
INSERT INTO `sys_notice` VALUES (1678634599317568, '欢迎加入启智编梦', '热烈欢迎各位同学加入启智编梦', 1, 'local', '2025-05-13 15:09:13', 'broadcast', '2025-05-13 15:09:13', 1, '2025-05-13 15:09:13', 1, 1);

-- ----------------------------
-- Table structure for sys_user_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_notice`;
CREATE TABLE `sys_user_notice`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `notice_id` bigint NULL DEFAULT NULL COMMENT '通知消息id',
  `user_id` bigint NULL DEFAULT NULL COMMENT '用户id，用于站内消息通知',
  `phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用于手机号短信通知',
  `email` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用于邮箱通知',
  `read_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否已读 yes no',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `del_flag` tinyint(1) NULL DEFAULT NULL COMMENT '删除标识1未删除 -1已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消息用户关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_notice
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user_opt
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_opt`;
CREATE TABLE `sys_user_opt`  (
  `id` bigint NOT NULL COMMENT '主键id',
  `request_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作唯一id',
  `username` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户账户名',
  `opt_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作ip',
  `opt_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作地址',
  `browser` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '浏览器类型',
  `system_os` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作系统',
  `opt_method` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'get post',
  `opt_url` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求地址',
  `opt_body` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '请求参数',
  `opt_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求状态，yes成功，no失败',
  `opt_time` datetime NULL DEFAULT NULL COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户操作日志记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user_opt
-- ----------------------------
INSERT INTO `sys_user_opt` VALUES (1720316745220160, 'af96c37d-1561-4a80-83af-c4cf8b66cf80', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-auth/login', '{\"username\":\"tzhl\",\"password\":\"ec97ee94dac5c28163beb3938e452ed572a2ef2da38d03b21956737ca4ccc5ab1f453bbc99f09cbcff7501e16b9369e64d1ac50fe19e90a33d8b3c860a0f625096ca191247aa5e4da0c2d8d9aab2eb00d1ae4dcc6ee88dfb05f9592af461241abe78e70bf57a\",\"uuid\":\"\",\"code\":\"\",\"userType\":\"manager\",\"deviceBy\":\"pc\"}', 'yes', '2025-12-29 16:09:09');
INSERT INTO `sys_user_opt` VALUES (1720316747317280, '6083fcd3-e176-49ae-8544-19e7c1c9d34f', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-29 16:09:09');
INSERT INTO `sys_user_opt` VALUES (1720316747317312, 'c6d62991-5059-4d41-bef0-a639d99bd763', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-29 16:09:09');
INSERT INTO `sys_user_opt` VALUES (1720316747317344, 'ee5950ea-c92f-4596-bdef-67b7729e4da8', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-29 16:09:09');
INSERT INTO `sys_user_opt` VALUES (1720316747317376, '2ac2e909-d239-4644-b08c-134992a0f87d', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-29 16:09:09');
INSERT INTO `sys_user_opt` VALUES (1720316747317408, 'a741cb5a-f5d5-48e8-9e29-42dc79b80bd4', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-29 16:09:10');
INSERT INTO `sys_user_opt` VALUES (1720316887826496, '6c5b0457-0ace-4f3d-a3a0-1f97b863cf76', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-file/upload-single-mf-business', '', 'yes', '2025-12-29 16:10:17');
INSERT INTO `sys_user_opt` VALUES (1720316942352416, '7a770677-a188-4860-b106-3bf605d710a8', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-29 16:10:43');
INSERT INTO `sys_user_opt` VALUES (1720316942352448, '16299521-9f39-4467-bcc2-761c7dd1ba09', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-29 16:10:43');
INSERT INTO `sys_user_opt` VALUES (1720316942352480, 'cb31e90b-dcef-4bf2-a630-600990a7e2f4', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-29 16:10:43');
INSERT INTO `sys_user_opt` VALUES (1720316973809728, '99c1f5c3-0873-405e-bf66-eeb7a2f7758b', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-file/upload-single-mf-business', '', 'yes', '2025-12-29 16:10:57');
INSERT INTO `sys_user_opt` VALUES (1720316988489792, '0c743801-1923-4dfe-907b-75116aa058c3', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-file/upload-single-mf-business', '', 'yes', '2025-12-29 16:11:05');
INSERT INTO `sys_user_opt` VALUES (1720317007364160, '1ce8dbb4-e87e-49e1-a532-7071dae14a8b', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-file/upload-single-mf-business', '', 'yes', '2025-12-29 16:11:13');
INSERT INTO `sys_user_opt` VALUES (1720317019947072, 'e58b1cf9-5668-4e9c-87ee-e10260c00b98', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-file/upload-single-mf-business', '', 'yes', '2025-12-29 16:11:20');
INSERT INTO `sys_user_opt` VALUES (1720317028335648, '89aa7bde-a17a-4ed7-9c47-25ec5b8a0a1c', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-29 16:11:24');
INSERT INTO `sys_user_opt` VALUES (1720317028335680, 'bcd8e889-a30f-4e4c-a0c7-b236cfda3d5a', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-29 16:11:24');
INSERT INTO `sys_user_opt` VALUES (1720317028335712, '54152702-78bf-4b61-9464-d75c68280a2e', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-29 16:11:24');
INSERT INTO `sys_user_opt` VALUES (1720483628187680, 'aec6c2da-7898-4eec-b017-23164da5dab2', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-auth/login', '{\"username\":\"仲寒露#1\",\"password\":\"f19ef56a7557f4b7d2f896e5e90b4e701e8b9767fd1d187783e7089d7afb1d911ed631e52cbc19d9ec2e9fb30ded277079af295588b0ff3f7405cfd62e0ccb390f11f7d08ad2fe36a2b5ee9fc2f32a73df9042ec1b2994308cc648e2ddb77ed1b16ac4e8dfd0\",\"uuid\":\"\",\"code\":\"\",\"userType\":\"pc\",\"deviceBy\":\"pc\"}', 'yes', '2025-12-30 14:15:24');
INSERT INTO `sys_user_opt` VALUES (1720483628187712, '0a50da4a-bbb0-40ca-8024-23219a725b21', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-30 14:15:24');
INSERT INTO `sys_user_opt` VALUES (1720483628187744, 'b841fd81-5680-4c9a-a0b9-99160f910c6a', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:15:24');
INSERT INTO `sys_user_opt` VALUES (1720483628187776, '98bbf2db-d597-40f0-a3bd-96fb96c49bc9', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:15:24');
INSERT INTO `sys_user_opt` VALUES (1720483628187808, '371484c2-18b2-4976-95be-941cdc16d102', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:15:25');
INSERT INTO `sys_user_opt` VALUES (1720483932274720, 'dedfdedc-d40e-4dae-a76a-2629abb66d54', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-30 14:17:49');
INSERT INTO `sys_user_opt` VALUES (1720483932274752, '2a17ab2f-0638-4503-86a8-83f95cf03796', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:17:49');
INSERT INTO `sys_user_opt` VALUES (1720483932274784, '3b417743-aeb2-474e-8a45-074492b7a58e', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:17:49');
INSERT INTO `sys_user_opt` VALUES (1720483932274816, '7550971f-799f-4754-a6d1-d3b3bae95c68', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:17:49');
INSERT INTO `sys_user_opt` VALUES (1720483936469024, '3b0a4c89-86cf-4485-92d7-3f9397b5f073', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:17:51');
INSERT INTO `sys_user_opt` VALUES (1720483936469056, '6021b64d-5670-4e0a-8c18-8828b03892a1', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:17:51');
INSERT INTO `sys_user_opt` VALUES (1720484299276320, '37157255-1ccf-476b-a685-e7eabcf3deac', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:20:45');
INSERT INTO `sys_user_opt` VALUES (1720484299276352, 'e4d34e8d-0655-423b-a381-46d059f653d4', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:20:45');
INSERT INTO `sys_user_opt` VALUES (1720484301373472, 'f94790ea-7392-48c7-9a83-2e7f5a17a58f', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:20:46');
INSERT INTO `sys_user_opt` VALUES (1720484305567776, 'af0131ac-49a9-4f7b-a3c9-a53da1d29086', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:20:47');
INSERT INTO `sys_user_opt` VALUES (1720484305567808, 'bb0c8b53-698c-4c59-a9ed-c29c4fa09b77', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:20:47');
INSERT INTO `sys_user_opt` VALUES (1720484313956384, '3198b11a-5838-4f3d-acb5-4b00a0646b9d', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:20:52');
INSERT INTO `sys_user_opt` VALUES (1720485282840608, 'ac390459-6419-456b-8d75-b0d9635e019a', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-30 14:28:33');
INSERT INTO `sys_user_opt` VALUES (1720485282840640, 'd695c962-35b4-4296-ac8a-c5f35ab07eac', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:28:33');
INSERT INTO `sys_user_opt` VALUES (1720485282840672, '2a31cccc-35fc-4ac5-ba8e-0b2411021c3e', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:28:33');
INSERT INTO `sys_user_opt` VALUES (1720485282840704, '21bc8e09-4d3c-42cc-a730-02631a4bf75d', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:28:34');
INSERT INTO `sys_user_opt` VALUES (1720485291229216, '5cd7e023-652c-40ff-ba07-b48cf475e178', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:28:37');
INSERT INTO `sys_user_opt` VALUES (1720485291229248, 'c93ddde6-3482-4aeb-884e-dbc9d779c0b3', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:28:37');
INSERT INTO `sys_user_opt` VALUES (1720485312200736, '7303e683-ec65-4dd8-80bd-fe906a1fc565', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:28:47');
INSERT INTO `sys_user_opt` VALUES (1720485312200768, '3b063348-24a6-4331-9082-3c72539baa73', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:28:47');
INSERT INTO `sys_user_opt` VALUES (1720485314297888, '1c2578ae-74f0-4b8d-8ce8-610d82179faf', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:28:49');
INSERT INTO `sys_user_opt` VALUES (1720485326880800, 'cb217767-dde4-4815-87a7-bd0566e0c5a6', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:28:55');
INSERT INTO `sys_user_opt` VALUES (1720485326880832, '93edb0dc-9ac5-4bb2-ba77-b32ae1398f5d', '仲寒露#1', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 14:28:55');
INSERT INTO `sys_user_opt` VALUES (1720485383503904, 'e1ffcf3c-d904-4196-8c0a-5479af8845d0', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-auth/login', '{\"username\":\"tzhl\",\"password\":\"fa557fd30f7874a6912cddd098e0128f26ef10bb244221410f91b833e04be1c759562d61bf06f3ac9cd490baaa9598973c884661c4c2243f557be41328b7dfed01683dc7ed9f47ec6d45923f7ed0c249e74cb335015bf9352a96eddb670d38e5ac3c6cd0524f\",\"uuid\":\"\",\"code\":\"\",\"userType\":\"manager\",\"deviceBy\":\"pc\"}', 'yes', '2025-12-30 14:29:21');
INSERT INTO `sys_user_opt` VALUES (1720485383503968, '8644ab65-33da-40ae-ad50-c7e44dc8f5a8', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:29:21');
INSERT INTO `sys_user_opt` VALUES (1720485383504000, '2ba1b64b-b7fb-448d-992b-d7773454abd8', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:29:21');
INSERT INTO `sys_user_opt` VALUES (1720485383504032, 'dc72f4ac-c70c-4007-a4c1-d9219a938a61', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-30 14:29:21');
INSERT INTO `sys_user_opt` VALUES (1720485383504064, '4060fa63-a1fd-483f-82a3-636d2cce4152', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:29:21');
INSERT INTO `sys_user_opt` VALUES (1720485383504096, '38bf8324-f55a-435b-8fdd-f31cdceb7b55', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 14:29:21');
INSERT INTO `sys_user_opt` VALUES (1720497563762720, '49c3003e-6a84-4383-9276-0f381f2835d8', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-30 16:06:09');
INSERT INTO `sys_user_opt` VALUES (1720497563762752, '2da6ef95-4701-418f-8e11-5b5e9ca7da01', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 16:06:09');
INSERT INTO `sys_user_opt` VALUES (1720497563762784, 'b0216b52-ec8a-4bab-abf2-ac61b724083a', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 16:06:10');
INSERT INTO `sys_user_opt` VALUES (1720497565859872, '4227b863-70ae-4f81-b4c0-fa6b353e48fd', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 16:06:10');
INSERT INTO `sys_user_opt` VALUES (1720497576345632, 'da6257eb-d1d7-4b8c-96d5-7cd8b0a38637', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 16:06:16');
INSERT INTO `sys_user_opt` VALUES (1720497576345664, 'a3159d35-4073-4adc-8b88-3eafa0edb750', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2025-12-30 16:06:16');
INSERT INTO `sys_user_opt` VALUES (1720497624580128, '6163b015-280a-4916-b223-b0575a0028cb', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-30 16:06:38');
INSERT INTO `sys_user_opt` VALUES (1720497624580160, 'a2c71148-de58-4f6e-867a-8b69fc71a1c7', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 16:06:39');
INSERT INTO `sys_user_opt` VALUES (1720497624580192, 'edc88421-4920-4bde-875c-0febbd4934cd', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-30 16:06:39');
INSERT INTO `sys_user_opt` VALUES (1720497630871584, 'dfeb3098-7539-4117-98d7-e7adbeb330ef', '仲寒露#1', '38.92.27.115', '美国|内华达|科进', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-problem/language-template-all', '{}', 'yes', '2025-12-30 16:06:42');
INSERT INTO `sys_user_opt` VALUES (1720690340266016, 'f86e5557-327a-4008-968a-88db7cddf305', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-auth/login', '{\"username\":\"tzhl\",\"password\":\"2f52561303130c61ea1a8492a7074b29371a76db4a1b04632b0119964b1b0b4ff981336ae1bdb8a400fffd75954966fca703548616129b7730c91ca426746e7adcfd9b067e943c0f21778d741036c5035662fad554964d735d2c3479ba41bbcf7d2eddb1c039\",\"uuid\":\"\",\"code\":\"\",\"userType\":\"manager\",\"deviceBy\":\"pc\"}', 'yes', '2025-12-31 17:38:13');
INSERT INTO `sys_user_opt` VALUES (1720690342363168, '81bc9fae-5a4d-41f7-a46b-9f584d7817e4', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-31 17:38:13');
INSERT INTO `sys_user_opt` VALUES (1720690342363200, '766a9e38-4276-48c0-abe9-8de9195baf96', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-31 17:38:13');
INSERT INTO `sys_user_opt` VALUES (1720690342363232, 'b4d490c7-2f06-47ee-8bf4-d637a2c00e3c', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2025-12-31 17:38:13');
INSERT INTO `sys_user_opt` VALUES (1720690342363264, '6fc287ee-80fc-4c41-9578-3b6f4e0e68ca', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-31 17:38:13');
INSERT INTO `sys_user_opt` VALUES (1720690342363296, 'd89c864b-d037-4a0a-8a15-b2d687066ae6', 'tzhl', '117.88.3.8', '中国|江苏省|南京市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2025-12-31 17:38:13');
INSERT INTO `sys_user_opt` VALUES (1721360332095520, '5f330642-5df1-4587-9a71-90be3ab7a9a1', 'twsl', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-auth/login', '{\"username\":\"twsl\",\"password\":\"58a1c47cbd8ed5f80be2fd289d8489bb88709c34216481a343c3fa286bb5912c31b4ebb361c912f5567356ed3e53bb67a80e48a5f409a6936d41ae9350f5ee3f1b1c91729a8073e6f551b0ad873b0dc295ecd85a29427dbede125eb1361e63d9111b5278d007\",\"uuid\":\"\",\"code\":\"\",\"userType\":\"manager\",\"deviceBy\":\"pc\"}', 'yes', '2026-01-04 10:22:49');
INSERT INTO `sys_user_opt` VALUES (1721360332095584, '8b7fb0e0-362b-4502-8d6c-2c138a05e02a', 'twsl', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2026-01-04 10:22:49');
INSERT INTO `sys_user_opt` VALUES (1721360332095616, '612949a3-9ced-4626-a965-55b4915eac93', 'twsl', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2026-01-04 10:22:49');
INSERT INTO `sys_user_opt` VALUES (1721360332095648, 'c7cbef66-5fa0-4521-a050-8a1bf8685950', 'twsl', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2026-01-04 10:22:49');
INSERT INTO `sys_user_opt` VALUES (1721360332095680, '4321e3f9-c4e7-4c28-bcbe-a8161b3605de', 'twsl', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2026-01-04 10:22:49');
INSERT INTO `sys_user_opt` VALUES (1721360332095712, 'b9f8d5a6-b302-40eb-942a-cbc0e0e082ee', 'twsl', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2026-01-04 10:22:49');
INSERT INTO `sys_user_opt` VALUES (1721360378232864, 'c2a0b3f7-f6b2-4970-ac8f-566565fc22d3', '王斯亮#2', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'POST', '/sys-auth/login', '{\"username\":\"王斯亮#2\",\"password\":\"93d083da8ca108941d4d66ac93ddefaf358f77fc659d2ac4c27e49573ba87fe40e95bf4be96696753c3b422de4e2e531fae2e5a6b5fc68f166fa301c7d3c7c8b1bdeb1a1fc8d8890c774fbb82d17843df756b6ef2e594eb4eb53003b7f41a19751ecabe65141\",\"uuid\":\"\",\"code\":\"\",\"userType\":\"pc\",\"deviceBy\":\"pc\"}', 'yes', '2026-01-04 10:23:12');
INSERT INTO `sys_user_opt` VALUES (1721360378232896, '0fd942f3-e04f-4a1e-bd5d-fae9cc889ff7', '王斯亮#2', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-base', '{}', 'yes', '2026-01-04 10:23:12');
INSERT INTO `sys_user_opt` VALUES (1721360378232960, 'b87296c7-bff7-4201-ac11-42eb174b8128', '王斯亮#2', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2026-01-04 10:23:12');
INSERT INTO `sys_user_opt` VALUES (1721360378232992, '153e7643-c08d-486a-8fbb-39d1284490d0', '王斯亮#2', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'GET', '/sys-auth/user-detail-router', '{}', 'yes', '2026-01-04 10:23:12');
INSERT INTO `sys_user_opt` VALUES (1721360380330016, '942153bd-04ba-4ec3-bdae-9ea511daaf16', '王斯亮#2', '221.229.199.91', '中国|江苏省|徐州市|电信', 'Chrome 14', 'Windows 10', 'GET', '/bm-oj-test-paper/stu-homework', '{}', 'yes', '2026-01-04 10:23:12');

SET FOREIGN_KEY_CHECKS = 1;
