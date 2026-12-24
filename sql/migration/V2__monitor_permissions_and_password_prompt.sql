/*
 emode-framework 数据库迁移脚本（Flyway V2）
 1. 初始密码修改仅做提示：默认管理员 admin 不再标记为需要修改初始密码
 2. 新增系统监控菜单与按钮权限
*/
UPDATE `auth_user` SET `password_change_required` = 'no' WHERE `username` = 'admin';

INSERT INTO `auth_permission` VALUES (131, 7, '系统监控', 'monitor', '/system/monitor/index', 'system:monitor:list', 'Menu', 'monitor', 9, 1);
INSERT INTO `auth_permission` VALUES (1030, 131, '监控查询', NULL, NULL, 'system:monitor:query', 'Button', '#', 1, 1);
INSERT INTO `auth_permission` VALUES (1031, 131, '在线用户强退', NULL, NULL, 'system:monitor:kickout', 'Button', '#', 2, 1);
