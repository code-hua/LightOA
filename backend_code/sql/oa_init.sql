-- MySQL dump 10.13  Distrib 8.0.46, for macos26.4 (arm64)
--
-- Host: localhost    Database: odata
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `oa_approval`
--

DROP TABLE IF EXISTS `oa_approval`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `oa_approval` (
  `id` int NOT NULL AUTO_INCREMENT,
  `type` varchar(20) NOT NULL COMMENT '类型: leave/reimbursement/travel/seal',
  `type_name` varchar(20) NOT NULL COMMENT '类型名称',
  `applicant_id` int NOT NULL COMMENT '申请人ID',
  `applicant_name` varchar(20) NOT NULL DEFAULT '' COMMENT '申请人姓名',
  `department_name` varchar(50) DEFAULT '' COMMENT '申请人部门',
  `content` text COMMENT '审批内容JSON',
  `status` varchar(20) NOT NULL DEFAULT 'pending' COMMENT '状态: pending/approved/rejected',
  `approver_id` int DEFAULT NULL COMMENT '审批人ID',
  `approver_name` varchar(20) DEFAULT '' COMMENT '审批人姓名',
  `approval_comment` varchar(500) DEFAULT '' COMMENT '审批意见',
  `cc_list` varchar(500) DEFAULT '' COMMENT '抄送人ID列表，逗号分隔',
  `create_time` bigint DEFAULT '0',
  `update_time` bigint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_applicant` (`applicant_id`),
  KEY `idx_approver` (`approver_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='审批表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `oa_approval`
--

LOCK TABLES `oa_approval` WRITE;
/*!40000 ALTER TABLE `oa_approval` DISABLE KEYS */;
INSERT INTO `oa_approval` VALUES (1,'leave','请假',1,'管理员','部门1','{\"leaveType\":\"事假\",\"startTime\":\"2026-07-07 09:00\",\"endTime\":\"2026-07-08 18:00\",\"reason\":\"家中有事\"}','pending',2,'张三','','',1783064475,1783064475),(2,'leave','请假',1,'管理员','总经办','{\"leaveType\":\"年假\",\"startTime\":\"2026-07-14 09:00\",\"endTime\":\"2026-07-18 18:00\",\"reason\":\"休假旅游\"}','approved',2,'张三','同意休假','',1783064798,1783064810),(3,'reimbursement','报销',1,'管理员','总经办','{\"amount\":1500,\"category\":\"差旅费\",\"detail\":\"出差交通费\"}','pending',3,'李四','','',1783064798,1783064798);
/*!40000 ALTER TABLE `oa_approval` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `oa_calendar_event`
--

DROP TABLE IF EXISTS `oa_calendar_event`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `oa_calendar_event` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL DEFAULT '' COMMENT '日程标题',
  `start_time` varchar(30) NOT NULL COMMENT '开始时间',
  `end_time` varchar(30) NOT NULL COMMENT '结束时间',
  `location` varchar(100) DEFAULT '' COMMENT '地点',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  `creator_id` int NOT NULL COMMENT '创建人ID',
  `creator_name` varchar(20) DEFAULT '' COMMENT '创建人姓名',
  `is_public` tinyint(1) DEFAULT '0' COMMENT '是否公开: 1公开 0私密',
  `department_id` int DEFAULT NULL COMMENT '部门ID（公开日程关联）',
  `create_time` bigint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_creator` (`creator_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='日程表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `oa_calendar_event`
--

LOCK TABLES `oa_calendar_event` WRITE;
/*!40000 ALTER TABLE `oa_calendar_event` DISABLE KEYS */;
/*!40000 ALTER TABLE `oa_calendar_event` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `oa_department`
--

DROP TABLE IF EXISTS `oa_department`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `oa_department` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL DEFAULT '' COMMENT '部门名称',
  `parent_id` int DEFAULT NULL COMMENT '上级部门ID，NULL表示顶级',
  `manager_id` int DEFAULT NULL COMMENT '部门主管ID',
  `create_time` bigint DEFAULT '0',
  `update_time` bigint DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `oa_department`
--

LOCK TABLES `oa_department` WRITE;
/*!40000 ALTER TABLE `oa_department` DISABLE KEYS */;
INSERT INTO `oa_department` VALUES (1,'总经办',NULL,1,1754006460,1754006460),(2,'技术部',1,2,1754006460,1754006460),(3,'市场部',1,5,1754006460,1754006460),(4,'人事部',1,NULL,1754006460,1754006460);
/*!40000 ALTER TABLE `oa_department` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `oa_notification`
--

DROP TABLE IF EXISTS `oa_notification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `oa_notification` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL DEFAULT '' COMMENT '标题',
  `content` text COMMENT '内容',
  `type` varchar(20) NOT NULL COMMENT '类型: system/department',
  `publisher_id` int NOT NULL COMMENT '发布人ID',
  `publisher_name` varchar(20) DEFAULT '' COMMENT '发布人姓名',
  `department_id` int DEFAULT NULL COMMENT '部门ID（部门通知关联）',
  `create_time` bigint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_department` (`department_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知公告表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `oa_notification`
--

LOCK TABLES `oa_notification` WRITE;
/*!40000 ALTER TABLE `oa_notification` DISABLE KEYS */;
INSERT INTO `oa_notification` VALUES (1,'系统测试公告','这是一条测试公告','system',1,'管理员',NULL,1783064495),(2,'2026年暑假放假通知','根据国家法定节假日安排，2026年暑假放假时间为7月20日至7月31日，共12天。','system',1,'管理员',NULL,1783064855),(3,'技术部代码规范更新','技术部代码评审规范已更新，请各成员查阅新版文档。','department',1,'管理员',1,1783064855);
/*!40000 ALTER TABLE `oa_notification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `oa_notification_read`
--

DROP TABLE IF EXISTS `oa_notification_read`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `oa_notification_read` (
  `id` int NOT NULL AUTO_INCREMENT,
  `notification_id` int NOT NULL COMMENT '通知ID',
  `user_id` int NOT NULL COMMENT '用户ID',
  `read_time` bigint DEFAULT '0' COMMENT '阅读时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_noti_user` (`notification_id`,`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知已读记录';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `oa_notification_read`
--

LOCK TABLES `oa_notification_read` WRITE;
/*!40000 ALTER TABLE `oa_notification_read` DISABLE KEYS */;
INSERT INTO `oa_notification_read` VALUES (1,1,1,1783064855),(2,2,2,1784872376);
/*!40000 ALTER TABLE `oa_notification_read` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `oa_operate_log`
--

DROP TABLE IF EXISTS `oa_operate_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `oa_operate_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int DEFAULT NULL COMMENT '操作人ID',
  `username` varchar(20) DEFAULT '' COMMENT '操作人用户名',
  `action` varchar(50) DEFAULT '' COMMENT '操作动作',
  `module` varchar(50) DEFAULT '' COMMENT '操作模块',
  `detail` varchar(500) DEFAULT '' COMMENT '操作详情',
  `ip` varchar(50) DEFAULT '' COMMENT 'IP地址',
  `create_time` bigint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `oa_operate_log`
--

LOCK TABLES `oa_operate_log` WRITE;
/*!40000 ALTER TABLE `oa_operate_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `oa_operate_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `oa_user`
--

DROP TABLE IF EXISTS `oa_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `oa_user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(20) NOT NULL DEFAULT '' COMMENT '用户名',
  `password` varchar(50) NOT NULL DEFAULT '' COMMENT '密码MD5',
  `nickname` varchar(20) NOT NULL DEFAULT '' COMMENT '姓名',
  `email` varchar(50) DEFAULT '' COMMENT '邮箱',
  `phone` varchar(20) DEFAULT '' COMMENT '手机',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像URL',
  `department_id` int DEFAULT NULL COMMENT '所属部门ID',
  `position` varchar(50) DEFAULT '' COMMENT '职位',
  `role` varchar(20) NOT NULL DEFAULT 'employee' COMMENT '角色: admin/manager/employee',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态: 1启用 0禁用',
  `has_face` tinyint(1) DEFAULT '0' COMMENT '是否已注册人脸: 1是 0否',
  `face_embedding` text COMMENT '人脸特征向量JSON',
  `create_time` bigint DEFAULT '0',
  `update_time` bigint DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `oa_user`
--

LOCK TABLES `oa_user` WRITE;
/*!40000 ALTER TABLE `oa_user` DISABLE KEYS */;
INSERT INTO `oa_user` VALUES (1,'admin','46f94c8de14fb36680850768ff1b7f2a','管理员','admin@lightoa.com','13800000001','',1,'系统管理员','admin',1,0,NULL,1754006460,1783064886),(2,'zhangsan','e10adc3949ba59abbe56e057f20f883e','张三','zhangsan@lightoa.com','13800000002','',2,'技术主管','manager',1,0,NULL,1754006460,1754006460),(3,'lisi','e10adc3949ba59abbe56e057f20f883e','李四','lisi@lightoa.com','13800000003','',2,'前端工程师','employee',1,0,NULL,1754006460,1754006460),(4,'wangwu','e10adc3949ba59abbe56e057f20f883e','王五','wangwu@lightoa.com','13800000004','',3,'市场专员','employee',1,0,NULL,1754006460,1754006460),(5,'zhaoliu','e10adc3949ba59abbe56e057f20f883e','赵六','zhaoliu@lightoa.com','13800000005','',3,'市场经理','manager',1,0,NULL,1754006460,1754006460),(6,'sunqi','e10adc3949ba59abbe56e057f20f883e','孙七','sunqi@lightoa.com','13800000006','',4,'人事专员','employee',1,0,NULL,1754006460,1754006460);
/*!40000 ALTER TABLE `oa_user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-07-24 14:20:21
