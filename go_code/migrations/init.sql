SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 建库（如果不存在）
-- ----------------------------
CREATE DATABASE IF NOT EXISTS `gotest` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `gotest`;

-- ----------------------------
-- 部门表
-- ----------------------------
DROP TABLE IF EXISTS `oa_department`;
CREATE TABLE `oa_department` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL DEFAULT '' COMMENT '部门名称',
  `parent_id` int(11) DEFAULT NULL COMMENT '上级部门ID，NULL表示顶级',
  `manager_id` int(11) DEFAULT NULL COMMENT '部门主管ID',
  `created_at` datetime DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `oa_user`;
CREATE TABLE `oa_user` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(20) NOT NULL DEFAULT '' COMMENT '用户名',
  `password` varchar(128) NOT NULL DEFAULT '' COMMENT '密码',
  `nickname` varchar(20) NOT NULL DEFAULT '' COMMENT '姓名',
  `email` varchar(50) DEFAULT '' COMMENT '邮箱',
  `phone` varchar(20) DEFAULT '' COMMENT '手机',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像URL',
  `department_id` int(11) DEFAULT NULL COMMENT '所属部门ID',
  `position` varchar(50) DEFAULT '' COMMENT '职位',
  `role` varchar(20) NOT NULL DEFAULT 'employee' COMMENT '角色: admin/manager/employee',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态: 1启用 0禁用',
  `created_at` datetime DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 审批表
-- ----------------------------
DROP TABLE IF EXISTS `oa_approval`;
CREATE TABLE `oa_approval` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `type` varchar(20) NOT NULL COMMENT '类型: leave/reimbursement/travel/seal',
  `type_name` varchar(20) NOT NULL COMMENT '类型名称',
  `applicant_id` int(11) NOT NULL COMMENT '申请人ID',
  `applicant_name` varchar(20) NOT NULL DEFAULT '' COMMENT '申请人姓名',
  `department_name` varchar(50) DEFAULT '' COMMENT '申请人部门',
  `content` text COMMENT '审批内容JSON',
  `status` varchar(20) NOT NULL DEFAULT 'pending' COMMENT '状态: pending/approved/rejected',
  `approver_id` int(11) DEFAULT NULL COMMENT '审批人ID',
  `approver_name` varchar(20) DEFAULT '' COMMENT '审批人姓名',
  `approval_comment` varchar(500) DEFAULT '' COMMENT '审批意见',
  `cc_list` varchar(500) DEFAULT '' COMMENT '抄送人ID列表，逗号分隔',
  `created_at` datetime DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_applicant` (`applicant_id`),
  KEY `idx_approver` (`approver_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批表';

-- ----------------------------
-- 日程表
-- ----------------------------
DROP TABLE IF EXISTS `oa_calendar_event`;
CREATE TABLE `oa_calendar_event` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL DEFAULT '' COMMENT '日程标题',
  `start_time` varchar(30) NOT NULL COMMENT '开始时间',
  `end_time` varchar(30) NOT NULL COMMENT '结束时间',
  `location` varchar(100) DEFAULT '' COMMENT '地点',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  `creator_id` int(11) NOT NULL COMMENT '创建人ID',
  `creator_name` varchar(20) DEFAULT '' COMMENT '创建人姓名',
  `is_public` tinyint(1) DEFAULT 0 COMMENT '是否公开: 1公开 0私密',
  `department_id` int(11) DEFAULT NULL COMMENT '部门ID（公开日程关联）',
  `created_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_creator` (`creator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日程表';

-- ----------------------------
-- 通知公告表
-- ----------------------------
DROP TABLE IF EXISTS `oa_notification`;
CREATE TABLE `oa_notification` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL DEFAULT '' COMMENT '标题',
  `content` text COMMENT '内容',
  `type` varchar(20) NOT NULL COMMENT '类型: system/department',
  `publisher_id` int(11) NOT NULL COMMENT '发布人ID',
  `publisher_name` varchar(20) DEFAULT '' COMMENT '发布人姓名',
  `department_id` int(11) DEFAULT NULL COMMENT '部门ID（部门通知关联）',
  `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读',
  `created_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_department` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 部门数据
INSERT INTO `oa_department` VALUES (1, '总经办', NULL, 1, NOW(), NOW());
INSERT INTO `oa_department` VALUES (2, '技术部', 1, 2, NOW(), NOW());
INSERT INTO `oa_department` VALUES (3, '市场部', 1, 5, NOW(), NOW());
INSERT INTO `oa_department` VALUES (4, '人事部', 1, NULL, NOW(), NOW());

-- 用户数据（密码: admin123 或 123456 的bcrypt哈希）
-- admin123: $2a$10$6q.wwnSJ3kAB2x2YZwGVD.dN7mfyrs9bxbbjBYkcKR1eCCAIA0K96
-- 123456: $2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi
INSERT INTO `oa_user` VALUES (1, 'admin', '$2a$10$6q.wwnSJ3kAB2x2YZwGVD.dN7mfyrs9bxbbjBYkcKR1eCCAIA0K96', '管理员', 'admin@lightoa.com', '13800000001', '', 1, '系统管理员', 'admin', 1, NOW(), NOW());
INSERT INTO `oa_user` VALUES (2, 'zhangsan', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '张三', 'zhangsan@lightoa.com', '13800000002', '', 2, '技术主管', 'manager', 1, NOW(), NOW());
INSERT INTO `oa_user` VALUES (3, 'lisi', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '李四', 'lisi@lightoa.com', '13800000003', '', 2, '前端工程师', 'employee', 1, NOW(), NOW());
INSERT INTO `oa_user` VALUES (4, 'wangwu', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '王五', 'wangwu@lightoa.com', '13800000004', '', 3, '市场专员', 'employee', 1, NOW(), NOW());
INSERT INTO `oa_user` VALUES (5, 'zhaoliu', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '赵六', 'zhaoliu@lightoa.com', '13800000005', '', 3, '市场经理', 'manager', 1, NOW(), NOW());
INSERT INTO `oa_user` VALUES (6, 'sunqi', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '孙七', 'sunqi@lightoa.com', '13800000006', '', 4, '人事专员', 'employee', 1, NOW(), NOW());

-- 审批数据
INSERT INTO `oa_approval` VALUES (1, 'leave', '请假', 3, '李四', '技术部', '{"leaveType":"事假","startTime":"2026-07-07","endTime":"2026-07-08","reason":"家中有事"}', 'pending', 2, '张三', '', '', NOW(), NOW());
INSERT INTO `oa_approval` VALUES (2, 'reimbursement', '报销', 4, '王五', '市场部', '{"amount":1500,"category":"差旅费","detail":"出差交通费"}', 'approved', 5, '赵六', '同意报销', '', NOW(), NOW());
INSERT INTO `oa_approval` VALUES (3, 'travel', '出差', 5, '赵六', '市场部', '{"destination":"上海","startTime":"2026-07-10","endTime":"2026-07-12","reason":"客户拜访"}', 'rejected', 1, '管理员', '行程与已有安排冲突，请调整', '', NOW(), NOW());
INSERT INTO `oa_approval` VALUES (4, 'leave', '请假', 6, '孙七', '人事部', '{"leaveType":"年假","startTime":"2026-07-14","endTime":"2026-07-18","reason":"休假旅游"}', 'pending', 1, '管理员', '', '', NOW(), NOW());

-- 日程数据
INSERT INTO `oa_calendar_event` VALUES (1, '技术部周会', '2026-07-07 10:00', '2026-07-07 11:00', '会议室A', '', 2, '张三', 1, 2, NOW());
INSERT INTO `oa_calendar_event` VALUES (2, '全公司月会', '2026-07-14 14:00', '2026-07-14 16:00', '大会议厅', '请准时参加', 1, '管理员', 1, NULL, NOW());
INSERT INTO `oa_calendar_event` VALUES (3, '客户会议', '2026-07-08 09:00', '2026-07-08 11:00', '线上会议', '准备PPT', 5, '赵六', 0, 3, NOW());

-- 通知数据
INSERT INTO `oa_notification` VALUES (1, '关于2026年暑假放假通知', '根据国家法定节假日安排，2026年暑假放假时间为7月20日至7月31日...', 'system', 1, '管理员', NULL, 0, NOW());
INSERT INTO `oa_notification` VALUES (2, '公司WiFi升级公告', '为提升办公网络体验，公司将于本周末进行WiFi设备升级...', 'system', 1, '管理员', NULL, 0, NOW());
INSERT INTO `oa_notification` VALUES (3, '技术部新规范发布', '技术部代码评审规范已更新，请各成员查阅新版文档...', 'department', 2, '张三', 2, 1, NOW());

SET FOREIGN_KEY_CHECKS = 1;