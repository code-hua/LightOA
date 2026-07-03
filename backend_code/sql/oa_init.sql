SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 建库（如果不存在）
-- ----------------------------
CREATE DATABASE IF NOT EXISTS `odata` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `odata`;

-- ----------------------------
-- 部门表
-- ----------------------------
DROP TABLE IF EXISTS `oa_department`;
CREATE TABLE `oa_department` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL DEFAULT '' COMMENT '部门名称',
  `parent_id` int(11) DEFAULT NULL COMMENT '上级部门ID，NULL表示顶级',
  `manager_id` int(11) DEFAULT NULL COMMENT '部门主管ID',
  `create_time` bigint(20) DEFAULT 0,
  `update_time` bigint(20) DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `oa_user`;
CREATE TABLE `oa_user` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(20) NOT NULL DEFAULT '' COMMENT '用户名',
  `password` varchar(50) NOT NULL DEFAULT '' COMMENT '密码MD5',
  `nickname` varchar(20) NOT NULL DEFAULT '' COMMENT '姓名',
  `email` varchar(50) DEFAULT '' COMMENT '邮箱',
  `phone` varchar(20) DEFAULT '' COMMENT '手机',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像URL',
  `department_id` int(11) DEFAULT NULL COMMENT '所属部门ID',
  `position` varchar(50) DEFAULT '' COMMENT '职位',
  `role` varchar(20) NOT NULL DEFAULT 'employee' COMMENT '角色: admin/manager/employee',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态: 1启用 0禁用',
  `create_time` bigint(20) DEFAULT 0,
  `update_time` bigint(20) DEFAULT 0,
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
  `create_time` bigint(20) DEFAULT 0,
  `update_time` bigint(20) DEFAULT 0,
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
  `create_time` bigint(20) DEFAULT 0,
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
  `create_time` bigint(20) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_department` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

-- ----------------------------
-- 通知已读记录表
-- ----------------------------
DROP TABLE IF EXISTS `oa_notification_read`;
CREATE TABLE `oa_notification_read` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `notification_id` int(11) NOT NULL COMMENT '通知ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `read_time` bigint(20) DEFAULT 0 COMMENT '阅读时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_noti_user` (`notification_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知已读记录';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `oa_operate_log`;
CREATE TABLE `oa_operate_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) DEFAULT NULL COMMENT '操作人ID',
  `username` varchar(20) DEFAULT '' COMMENT '操作人用户名',
  `action` varchar(50) DEFAULT '' COMMENT '操作动作',
  `module` varchar(50) DEFAULT '' COMMENT '操作模块',
  `detail` varchar(500) DEFAULT '' COMMENT '操作详情',
  `ip` varchar(50) DEFAULT '' COMMENT 'IP地址',
  `create_time` bigint(20) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 部门数据
INSERT INTO `oa_department` VALUES (1, '总经办', NULL, 1, 1754006460, 1754006460);
INSERT INTO `oa_department` VALUES (2, '技术部', 1, 2, 1754006460, 1754006460);
INSERT INTO `oa_department` VALUES (3, '市场部', 1, 5, 1754006460, 1754006460);
INSERT INTO `oa_department` VALUES (4, '人事部', 1, NULL, 1754006460, 1754006460);

-- 用户数据（密码: admin123 或 123456 的MD5）
INSERT INTO `oa_user` VALUES (1, 'admin', '46f94c8de14fb36680850768ff1b7f2a', '管理员', 'admin@lightoa.com', '13800000001', '', 1, '系统管理员', 'admin', 1, 1754006460, 1754006460);
INSERT INTO `oa_user` VALUES (2, 'zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', 'zhangsan@lightoa.com', '13800000002', '', 2, '技术主管', 'manager', 1, 1754006460, 1754006460);
INSERT INTO `oa_user` VALUES (3, 'lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', 'lisi@lightoa.com', '13800000003', '', 2, '前端工程师', 'employee', 1, 1754006460, 1754006460);
INSERT INTO `oa_user` VALUES (4, 'wangwu', 'e10adc3949ba59abbe56e057f20f883e', '王五', 'wangwu@lightoa.com', '13800000004', '', 3, '市场专员', 'employee', 1, 1754006460, 1754006460);
INSERT INTO `oa_user` VALUES (5, 'zhaoliu', 'e10adc3949ba59abbe56e057f20f883e', '赵六', 'zhaoliu@lightoa.com', '13800000005', '', 3, '市场经理', 'manager', 1, 1754006460, 1754006460);
INSERT INTO `oa_user` VALUES (6, 'sunqi', 'e10adc3949ba59abbe56e057f20f883e', '孙七', 'sunqi@lightoa.com', '13800000006', '', 4, '人事专员', 'employee', 1, 1754006460, 1754006460);

SET FOREIGN_KEY_CHECKS = 1;
