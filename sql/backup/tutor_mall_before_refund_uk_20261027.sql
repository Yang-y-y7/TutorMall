-- MySQL dump 10.13  Distrib 8.0.34, for Win64 (x86_64)
--
-- Host: localhost    Database: tutor_mall
-- ------------------------------------------------------
-- Server version	8.0.34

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
-- Current Database: `tutor_mall`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `tutor_mall` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `tutor_mall`;

--
-- Table structure for table `booking_order`
--

DROP TABLE IF EXISTS `booking_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `booking_order` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) NOT NULL COMMENT '业务单号',
  `parent_id` bigint unsigned NOT NULL COMMENT '下单家长ID',
  `student_id` bigint unsigned NOT NULL COMMENT '学员ID（student_profile.id）',
  `teacher_id` bigint unsigned NOT NULL COMMENT '老师ID（冗余）',
  `course_id` bigint unsigned NOT NULL COMMENT '课程ID',
  `schedule_id` bigint unsigned NOT NULL COMMENT '时段ID',
  `subject_id` bigint unsigned NOT NULL COMMENT '科目快照',
  `grade_id` bigint unsigned NOT NULL COMMENT '年级快照',
  `student_name` varchar(50) NOT NULL COMMENT '学员姓名快照',
  `student_grade` varchar(30) DEFAULT NULL COMMENT '学员年级快照',
  `contact_phone` varchar(20) NOT NULL COMMENT '家长联系方式',
  `teach_date` date NOT NULL COMMENT '上课日期（冗余，便于统计）',
  `start_time` time NOT NULL COMMENT '开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `lesson_count` int NOT NULL DEFAULT '1' COMMENT '次数',
  `unit_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '单价快照',
  `total_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '应付原价',
  `discount_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '优惠金额',
  `coupon_id` bigint unsigned DEFAULT NULL COMMENT '优惠券ID',
  `pay_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '实付金额',
  `platform_fee` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '平台抽成',
  `teacher_income` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '老师应得',
  `status` tinyint NOT NULL DEFAULT '10' COMMENT '10待支付 20已支付 25老师已确认 30上课中 40待家长确认 50已完成 60已取消 70已关闭 80老师拒单 90退款中 100已退款',
  `pay_type` tinyint DEFAULT NULL COMMENT '1模拟微信 2模拟支付宝 3余额',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `expire_time` datetime DEFAULT NULL COMMENT '支付截止时间',
  `auto_confirm_time` datetime DEFAULT NULL COMMENT '自动确认时间',
  `actual_start_time` datetime DEFAULT NULL COMMENT '实际开始上课',
  `actual_end_time` datetime DEFAULT NULL COMMENT '实际结束上课',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT '取消原因',
  `cancel_by` tinyint DEFAULT NULL COMMENT '1家长 2老师 3系统 4管理员',
  `refund_status` tinyint NOT NULL DEFAULT '0' COMMENT '0无 1退款中 2已退款 3部分退款',
  `active_schedule_id` bigint unsigned DEFAULT NULL COMMENT '活跃期内=schedule_id，终态置NULL（配合唯一索引）',
  `remark` varchar(500) DEFAULT NULL,
  `version` int NOT NULL DEFAULT '0' COMMENT '乐观锁版本号',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  UNIQUE KEY `uk_active_schedule` (`active_schedule_id`),
  KEY `idx_parent_status` (`parent_id`,`status`,`create_time`),
  KEY `idx_teacher_status` (`teacher_id`,`status`,`teach_date`),
  KEY `idx_expire` (`status`,`expire_time`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_teach_date` (`teach_date`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约订单';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `booking_order`
--

LOCK TABLES `booking_order` WRITE;
/*!40000 ALTER TABLE `booking_order` DISABLE KEYS */;
INSERT INTO `booking_order` VALUES (1,'T20261020153624002868',2,1,2,2,9,2,10,'王小明','五年级','13800000001','2026-10-20','19:00:00','20:00:00',1,150.00,150.00,0.00,NULL,150.00,15.00,135.00,50,1,'2026-10-20 15:36:26','2026-10-20 15:51:24',NULL,'2026-10-20 15:36:26','2026-10-20 15:36:26','2026-10-20 15:36:26',NULL,NULL,NULL,0,NULL,NULL,5,'2026-10-20 15:36:24','2026-10-20 15:36:26',0),(2,'T20261020153627954994',2,1,2,2,16,2,10,'王小明','五年级','13800000001','2026-10-21','08:00:00','09:00:00',1,150.00,150.00,0.00,NULL,150.00,0.00,0.00,20,1,'2026-10-20 15:36:29','2026-10-20 15:51:28',NULL,NULL,NULL,NULL,NULL,NULL,NULL,0,16,NULL,1,'2026-10-20 15:36:28','2026-10-20 15:36:28',0);
/*!40000 ALTER TABLE `booking_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course`
--

DROP TABLE IF EXISTS `course`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `teacher_id` bigint unsigned NOT NULL COMMENT '老师ID',
  `subject_id` bigint unsigned NOT NULL COMMENT '科目ID',
  `grade_id` bigint unsigned NOT NULL COMMENT '年级ID',
  `course_name` varchar(100) NOT NULL COMMENT '课程名称',
  `course_type` tinyint NOT NULL DEFAULT '2' COMMENT '1试听课 2正式课1对1 3小班课',
  `duration` int NOT NULL DEFAULT '60' COMMENT '单次时长（分钟）',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '单次价格',
  `lesson_count` int NOT NULL DEFAULT '1' COMMENT '课时包次数',
  `valid_days` int NOT NULL DEFAULT '0' COMMENT '有效期天数，0为不限',
  `description` text COMMENT '课程介绍',
  `sales` int NOT NULL DEFAULT '0' COMMENT '销量',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0下架 1上架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_teacher_status` (`teacher_id`,`status`),
  KEY `idx_subject_grade` (`subject_id`,`grade_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程/服务定价';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course`
--

LOCK TABLES `course` WRITE;
/*!40000 ALTER TABLE `course` DISABLE KEYS */;
INSERT INTO `course` VALUES (1,1,2,7,'初一数学 1 对 1',2,60,120.00,1,0,'按次预约，每次 60 分钟，可先试听再决定是否长期跟课。',0,1,'2026-10-18 11:25:43','2026-10-18 11:25:43',0),(2,2,2,10,'高一数学 1 对 1',2,60,150.00,1,0,'按次预约，每次 60 分钟，可先试听再决定是否长期跟课。',0,1,'2026-10-18 11:25:43','2026-10-18 11:25:43',0),(8,1,1,7,'E2E语文验证课',1,60,130.00,1,30,NULL,0,1,'2026-10-18 17:39:21','2026-10-18 17:39:21',1);
/*!40000 ALTER TABLE `course` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorite`
--

DROP TABLE IF EXISTS `favorite`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorite` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `parent_id` bigint unsigned NOT NULL COMMENT '收藏人（家长）',
  `teacher_id` bigint unsigned NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_parent_teacher` (`parent_id`,`teacher_id`),
  KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收藏老师';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorite`
--

LOCK TABLES `favorite` WRITE;
/*!40000 ALTER TABLE `favorite` DISABLE KEYS */;
/*!40000 ALTER TABLE `favorite` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `message`
--

DROP TABLE IF EXISTS `message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned NOT NULL COMMENT '接收人',
  `type` tinyint NOT NULL DEFAULT '1' COMMENT '1系统 2订单 3审核 4退款 5评价 6公告 7聊天',
  `title` varchar(100) NOT NULL,
  `content` varchar(1000) DEFAULT NULL,
  `biz_id` bigint unsigned DEFAULT NULL COMMENT '业务ID',
  `biz_type` varchar(30) DEFAULT NULL COMMENT '业务类型，如 order',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT '0未读 1已读',
  `read_time` datetime DEFAULT NULL,
  `send_channel` tinyint NOT NULL DEFAULT '1' COMMENT '1站内 2短信 3邮件',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_user_read` (`user_id`,`is_read`,`create_time`),
  KEY `idx_type_create` (`type`,`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='站内消息';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message`
--

LOCK TABLES `message` WRITE;
/*!40000 ALTER TABLE `message` DISABLE KEYS */;
INSERT INTO `message` VALUES (1,2,2,'订单已创建','订单 T20261020153624002868 已创建，请在 15 分钟内完成支付，超时将自动关闭。',1,'order',0,NULL,1,'2026-10-20 15:36:25','2026-10-20 15:36:25',0),(2,4,2,'收到新的课程预约','家长已为学员「王小明」预约 2026-10-20 19:00，请及时确认接单。',1,'order',0,NULL,1,'2026-10-20 15:36:26','2026-10-20 15:36:26',0),(3,2,2,'支付成功','订单 T20261020153624002868 已支付成功，等待老师确认。',1,'order',0,NULL,1,'2026-10-20 15:36:26','2026-10-20 15:36:26',0),(4,2,2,'老师已确认接单','订单 T20261020153624002868 老师已确认，请按约定时间上课。',1,'order',0,NULL,1,'2026-10-20 15:36:26','2026-10-20 15:36:26',0),(5,2,2,'课程已结束，待确认','订单 T20261020153624002868 老师已标记完成，请确认；7 天后将自动确认。',1,'order',0,NULL,1,'2026-10-20 15:36:26','2026-10-20 15:36:26',0),(6,4,2,'课程已完成','订单 T20261020153624002868 已完成，本单收入 135.00 元。',1,'order',0,NULL,1,'2026-10-20 15:36:26','2026-10-20 15:36:26',0),(7,2,2,'订单已完成','订单 T20261020153624002868 已完成，别忘了给老师一个评价。',1,'order',0,NULL,1,'2026-10-20 15:36:26','2026-10-20 15:36:26',0),(8,4,5,'收到新的评价','学员「王小明」给了 5 星评价。',1,'review',0,NULL,1,'2026-10-20 15:36:27','2026-10-20 15:36:27',0),(9,2,2,'订单已创建','订单 T20261020153627954994 已创建，请在 15 分钟内完成支付，超时将自动关闭。',2,'order',0,NULL,1,'2026-10-20 15:36:28','2026-10-20 15:36:28',0),(10,4,2,'收到新的课程预约','家长已为学员「王小明」预约 2026-10-21 08:00，请及时确认接单。',2,'order',0,NULL,1,'2026-10-20 15:36:29','2026-10-20 15:36:29',0),(11,2,2,'支付成功','订单 T20261020153627954994 已支付成功，等待老师确认。',2,'order',0,NULL,1,'2026-10-20 15:36:29','2026-10-20 15:36:29',0);
/*!40000 ALTER TABLE `message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `operation_log`
--

DROP TABLE IF EXISTS `operation_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `operation_log` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned DEFAULT NULL,
  `user_name` varchar(50) DEFAULT NULL,
  `module` varchar(50) NOT NULL COMMENT '模块',
  `operation` varchar(100) NOT NULL COMMENT '操作描述',
  `method` varchar(200) DEFAULT NULL COMMENT '方法全名',
  `request_uri` varchar(255) DEFAULT NULL,
  `request_method` varchar(10) DEFAULT NULL,
  `request_param` text,
  `response_result` text,
  `ip` varchar(64) DEFAULT NULL,
  `cost_time` bigint NOT NULL DEFAULT '0' COMMENT '耗时毫秒',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0失败 1成功',
  `error_msg` text,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_id`,`create_time`),
  KEY `idx_module` (`module`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='后台操作日志';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `operation_log`
--

LOCK TABLES `operation_log` WRITE;
/*!40000 ALTER TABLE `operation_log` DISABLE KEYS */;
INSERT INTO `operation_log` VALUES (1,1,'平台管理员','用户管理','启用或禁用账号','com.example.tutormall.module.user.controller.AdminUserController#updateStatus','/api/admin/users/3/status','POST','[3,true]',NULL,'127.0.0.1',4,1,NULL,'2026-10-20 15:37:15');
/*!40000 ALTER TABLE `operation_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_status_log`
--

DROP TABLE IF EXISTS `order_status_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_status_log` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `order_id` bigint unsigned NOT NULL,
  `order_no` varchar(32) NOT NULL,
  `from_status` tinyint NOT NULL COMMENT '原状态',
  `to_status` tinyint NOT NULL COMMENT '新状态',
  `event` varchar(50) NOT NULL COMMENT '事件编码，如 PAY_SUCCESS',
  `operator_id` bigint unsigned DEFAULT NULL,
  `operator_type` tinyint NOT NULL DEFAULT '3' COMMENT '1家长 2老师 3系统 4管理员',
  `remark` varchar(255) DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`,`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单状态流转日志';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_status_log`
--

LOCK TABLES `order_status_log` WRITE;
/*!40000 ALTER TABLE `order_status_log` DISABLE KEYS */;
INSERT INTO `order_status_log` VALUES (1,1,'T20261020153624002868',10,20,'PAY_SUCCESS',2,1,'模拟支付成功','2026-10-20 15:36:25'),(2,1,'T20261020153624002868',20,25,'TEACHER_CONFIRM',4,2,'老师确认接单','2026-10-20 15:36:25'),(3,1,'T20261020153624002868',25,30,'START_SERVICE',4,2,'老师开始上课','2026-10-20 15:36:26'),(4,1,'T20261020153624002868',30,40,'END_SERVICE',4,2,'老师结束上课','2026-10-20 15:36:26'),(5,1,'T20261020153624002868',40,50,'PARENT_CONFIRM',2,1,'家长确认完成','2026-10-20 15:36:26'),(6,2,'T20261020153627954994',10,20,'PAY_SUCCESS',2,1,'模拟支付成功','2026-10-20 15:36:28');
/*!40000 ALTER TABLE `order_status_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payment_record`
--

DROP TABLE IF EXISTS `payment_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_record` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `pay_no` varchar(32) NOT NULL COMMENT '支付单号',
  `order_id` bigint unsigned NOT NULL,
  `order_no` varchar(32) NOT NULL,
  `user_id` bigint unsigned NOT NULL,
  `pay_type` tinyint NOT NULL DEFAULT '1' COMMENT '1模拟微信 2模拟支付宝',
  `amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `channel_trade_no` varchar(64) DEFAULT NULL COMMENT '模拟第三方流水号',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0待支付 1成功 2失败 3已退款 4部分退款',
  `pay_time` datetime DEFAULT NULL,
  `callback_time` datetime DEFAULT NULL,
  `callback_content` text COMMENT '模拟回调报文',
  `idempotent_key` varchar(64) NOT NULL COMMENT '幂等键',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pay_no` (`pay_no`),
  UNIQUE KEY `uk_idempotent_key` (`idempotent_key`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付流水';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payment_record`
--

LOCK TABLES `payment_record` WRITE;
/*!40000 ALTER TABLE `payment_record` DISABLE KEYS */;
INSERT INTO `payment_record` VALUES (1,'P20261020153625627584',1,'T20261020153624002868',2,1,150.00,'MOCKT20261020153624002868',1,'2026-10-20 15:36:26','2026-10-20 15:36:26','{\"payNo\":\"P20261020153625627584\",\"orderNo\":\"T20261020153624002868\",\"tradeStatus\":\"SUCCESS\",\"amount\":150.00,\"channelTradeNo\":\"MOCKT20261020153624002868\",\"callbackTime\":\"2026-10-20 15:36:25\"}','PAY:T20261020153624002868','2026-10-20 15:36:25','2026-10-20 15:36:25',0),(2,'P20261020153628310583',2,'T20261020153627954994',2,1,150.00,'MOCKT20261020153627954994',1,'2026-10-20 15:36:29','2026-10-20 15:36:29','{\"payNo\":\"P20261020153628310583\",\"orderNo\":\"T20261020153627954994\",\"tradeStatus\":\"SUCCESS\",\"amount\":150.00,\"channelTradeNo\":\"MOCKT20261020153627954994\",\"callbackTime\":\"2026-10-20 15:36:28\"}','PAY:T20261020153627954994','2026-10-20 15:36:28','2026-10-20 15:36:28',0);
/*!40000 ALTER TABLE `payment_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `refund_record`
--

DROP TABLE IF EXISTS `refund_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `refund_record` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `refund_no` varchar(32) NOT NULL COMMENT '退款单号',
  `order_id` bigint unsigned NOT NULL,
  `order_no` varchar(32) NOT NULL,
  `payment_id` bigint unsigned DEFAULT NULL COMMENT '关联支付流水',
  `apply_user_id` bigint unsigned NOT NULL COMMENT '申请人',
  `teacher_id` bigint unsigned DEFAULT NULL,
  `refund_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '实退金额',
  `penalty_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '违约金',
  `refund_type` tinyint NOT NULL DEFAULT '1' COMMENT '1家长取消 2老师拒单 3老师取消 4课后争议 5管理员强制',
  `reason` varchar(500) DEFAULT NULL,
  `images` varchar(1000) DEFAULT NULL COMMENT '举证图片，逗号分隔',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0待审核 1通过退款中 2退款成功 3已驳回 4退款失败',
  `audit_user_id` bigint unsigned DEFAULT NULL,
  `audit_time` datetime DEFAULT NULL,
  `audit_remark` varchar(255) DEFAULT NULL,
  `refund_time` datetime DEFAULT NULL COMMENT '到账时间',
  `channel_refund_no` varchar(64) DEFAULT NULL COMMENT '模拟退款流水号',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_refund_no` (`refund_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_status_create` (`status`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款单';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `refund_record`
--

LOCK TABLES `refund_record` WRITE;
/*!40000 ALTER TABLE `refund_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `refund_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `review`
--

DROP TABLE IF EXISTS `review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `review` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `order_id` bigint unsigned NOT NULL COMMENT '订单ID，一单一评',
  `parent_id` bigint unsigned NOT NULL COMMENT '评价家长',
  `student_id` bigint unsigned NOT NULL COMMENT '学员ID',
  `teacher_id` bigint unsigned NOT NULL,
  `course_id` bigint unsigned DEFAULT NULL,
  `rating` tinyint NOT NULL DEFAULT '5' COMMENT '总评分1-5',
  `attitude_score` tinyint NOT NULL DEFAULT '5' COMMENT '态度分',
  `quality_score` tinyint NOT NULL DEFAULT '5' COMMENT '质量分',
  `punctuality_score` tinyint NOT NULL DEFAULT '5' COMMENT '守时分',
  `content` varchar(500) DEFAULT NULL COMMENT '评价内容',
  `images` varchar(1000) DEFAULT NULL COMMENT '图片，逗号分隔，最多3张',
  `is_anonymous` tinyint NOT NULL DEFAULT '0' COMMENT '0否 1匿名',
  `reply_content` varchar(500) DEFAULT NULL COMMENT '老师回复',
  `reply_time` datetime DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0待审 1显示 2隐藏',
  `top_flag` tinyint NOT NULL DEFAULT '0' COMMENT '0普通 1精选',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_teacher_rating` (`teacher_id`,`status`,`rating`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评价';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `review`
--

LOCK TABLES `review` WRITE;
/*!40000 ALTER TABLE `review` DISABLE KEYS */;
INSERT INTO `review` VALUES (1,1,2,1,2,2,5,5,5,5,'老师讲题很有耐心，先带孩子梳理知识点再做题，课后还留了练习。孩子说比学校讲得清楚，下次继续约。',NULL,0,NULL,NULL,1,0,'2026-10-20 15:36:27','2026-10-20 15:36:27',0);
/*!40000 ALTER TABLE `review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `student_profile`
--

DROP TABLE IF EXISTS `student_profile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `student_profile` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `parent_id` bigint unsigned NOT NULL COMMENT '家长用户ID',
  `student_name` varchar(50) NOT NULL COMMENT '学员姓名',
  `gender` tinyint NOT NULL DEFAULT '0' COMMENT '0未知 1男 2女',
  `birth_year` smallint DEFAULT NULL COMMENT '出生年份',
  `grade_id` bigint unsigned NOT NULL COMMENT '当前年级ID',
  `grade_name` varchar(30) DEFAULT NULL COMMENT '年级名称快照',
  `school` varchar(100) DEFAULT NULL COMMENT '就读学校',
  `weak_subject_ids` varchar(100) DEFAULT NULL COMMENT '薄弱科目ID，逗号分隔',
  `learn_goal` varchar(500) DEFAULT NULL COMMENT '学习目标与需求描述',
  `is_default` tinyint NOT NULL DEFAULT '0' COMMENT '0否 1默认学员',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0停用 1正常',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_parent_status` (`parent_id`,`status`),
  KEY `idx_grade` (`grade_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学员档案（家长名下的孩子）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `student_profile`
--

LOCK TABLES `student_profile` WRITE;
/*!40000 ALTER TABLE `student_profile` DISABLE KEYS */;
INSERT INTO `student_profile` VALUES (1,2,'王小明',1,2013,5,'五年级','实验小学','2,3','函数与几何基础薄弱，希望两个月内把成绩提到 90 分以上',1,1,'2026-10-18 11:08:33','2026-10-18 17:28:09',0),(2,2,'王小雨',2,2010,8,'初二','实验中学','4','物理刚入门，需要梳理受力分析与电路基础',0,1,'2026-10-18 11:08:33','2026-10-18 11:08:33',0),(3,2,'王小雨妹妹',2,2016,2,'二年级','实验小学','1','拼音和识字需要加强',1,1,'2026-10-18 11:12:12','2026-10-18 11:12:12',1),(5,2,'E2E测试学员改',1,2012,1,'一年级','测试小学',NULL,'接口回归用，稍后删除',1,1,'2026-10-18 17:22:30','2026-10-18 17:22:31',1),(6,2,'E2E测试学员改',1,2012,1,'一年级','测试小学',NULL,'接口回归用，稍后删除',1,1,'2026-10-18 17:25:37','2026-10-18 17:25:38',1),(7,2,'E2E测试学员改',1,2012,1,'一年级','测试小学',NULL,'接口回归用，稍后删除',1,1,'2026-10-18 17:26:02','2026-10-18 17:26:02',1),(8,2,'E2E测试学员改',1,2012,1,'一年级','测试小学',NULL,'接口回归用，稍后删除',1,1,'2026-10-18 17:28:09','2026-10-18 17:28:11',1);
/*!40000 ALTER TABLE `student_profile` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_grade`
--

DROP TABLE IF EXISTS `sys_grade`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_grade` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `grade_name` varchar(30) NOT NULL COMMENT '年级名称',
  `grade_code` varchar(30) NOT NULL COMMENT '年级编码',
  `stage` tinyint NOT NULL DEFAULT '1' COMMENT '1小学 2初中 3高中',
  `sort` int NOT NULL DEFAULT '0',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0停用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_grade_code` (`grade_code`),
  KEY `idx_stage_sort` (`stage`,`sort`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='年级字典';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_grade`
--

LOCK TABLES `sys_grade` WRITE;
/*!40000 ALTER TABLE `sys_grade` DISABLE KEYS */;
INSERT INTO `sys_grade` VALUES (1,'一年级','g1',1,1,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(2,'二年级','g2',1,2,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(3,'三年级','g3',1,3,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(4,'四年级','g4',1,4,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(5,'五年级','g5',1,5,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(6,'六年级','g6',1,6,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(7,'初一','g7',2,7,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(8,'初二','g8',2,8,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(9,'初三','g9',2,9,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(10,'高一','g10',3,10,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(11,'高二','g11',3,11,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(12,'高三','g12',3,12,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(13,'E2E年级改','e2e_gra',1,99,1,'2026-10-18 17:25:38','2026-10-18 17:28:11',1);
/*!40000 ALTER TABLE `sys_grade` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_permission`
--

DROP TABLE IF EXISTS `sys_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_permission` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `parent_id` bigint unsigned NOT NULL DEFAULT '0' COMMENT '父级ID，0为顶级',
  `perm_name` varchar(50) NOT NULL COMMENT '权限名称',
  `perm_type` tinyint NOT NULL DEFAULT '1' COMMENT '1目录 2菜单 3按钮',
  `perm_code` varchar(100) DEFAULT NULL COMMENT '权限标识，如 teacher:audit',
  `path` varchar(200) DEFAULT NULL COMMENT '前端路由路径',
  `component` varchar(200) DEFAULT NULL COMMENT '前端组件路径',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0停用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='菜单权限表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_permission`
--

LOCK TABLES `sys_permission` WRITE;
/*!40000 ALTER TABLE `sys_permission` DISABLE KEYS */;
INSERT INTO `sys_permission` VALUES (1,0,'数据看板',2,'dashboard:view','/admin/dashboard','admin/dashboard/index','DataLine',10,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(2,0,'用户管理',2,'user:list','/admin/user','admin/user/index','User',20,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(3,0,'老师审核',2,'teacher:audit:list','/admin/teacher-audit','admin/teacher-audit/index','Stamp',30,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(5,0,'订单管理',2,'order:list','/admin/order','admin/order/index','Tickets',50,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(6,0,'退款审核',2,'refund:list','/admin/refund','admin/refund/index','RefreshLeft',60,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(7,0,'评价管理',2,'review:list','/admin/review','admin/review/index','ChatDotRound',70,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(8,0,'字典管理',2,'dict:list','/admin/dict','admin/dict/index','Collection',80,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(10,0,'操作日志',2,'log:list','/admin/log','admin/log/index','Document',100,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(11,7,'隐藏评价',3,'review:hide',NULL,NULL,NULL,101,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(12,8,'新增字典',3,'dict:add',NULL,NULL,NULL,102,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(13,8,'编辑字典',3,'dict:edit',NULL,NULL,NULL,103,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(14,8,'删除字典',3,'dict:delete',NULL,NULL,NULL,104,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(15,5,'导出订单',3,'order:export',NULL,NULL,NULL,105,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(16,3,'审核老师',3,'teacher:audit',NULL,NULL,NULL,106,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(17,4,'老师上下架',3,'teacher:toggle',NULL,NULL,NULL,107,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(18,2,'启用或禁用账号',3,'user:edit',NULL,NULL,NULL,201,1,'2026-10-20 15:34:32','2026-10-20 15:34:32',0),(19,5,'强制关闭订单',3,'order:close',NULL,NULL,NULL,202,1,'2026-10-20 15:34:32','2026-10-20 15:34:32',0),(20,6,'审核退款',3,'refund:audit',NULL,NULL,NULL,203,1,'2026-10-20 15:34:32','2026-10-20 15:34:32',0);
/*!40000 ALTER TABLE `sys_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0停用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='后台角色表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'超级管理员','SUPER_ADMIN','拥有全部权限',1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(2,'审核员','AUDITOR','负责老师资质审核',1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(3,'客服','SERVICE','负责订单与退款处理',1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0);
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_permission`
--

DROP TABLE IF EXISTS `sys_role_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_permission` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `role_id` bigint unsigned NOT NULL,
  `permission_id` bigint unsigned NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_perm` (`role_id`,`permission_id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色权限关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_permission`
--

LOCK TABLES `sys_role_permission` WRITE;
/*!40000 ALTER TABLE `sys_role_permission` DISABLE KEYS */;
INSERT INTO `sys_role_permission` VALUES (1,1,1,'2026-10-18 11:05:04'),(2,1,2,'2026-10-18 11:05:04'),(3,1,3,'2026-10-18 11:05:04'),(5,1,5,'2026-10-18 11:05:04'),(6,1,6,'2026-10-18 11:05:04'),(7,1,7,'2026-10-18 11:05:04'),(8,1,8,'2026-10-18 11:05:04'),(10,1,10,'2026-10-18 11:05:04'),(11,1,16,'2026-10-18 11:05:04'),(12,1,17,'2026-10-18 11:05:04'),(13,1,15,'2026-10-18 11:05:04'),(14,1,11,'2026-10-18 11:05:04'),(15,1,12,'2026-10-18 11:05:04'),(16,1,13,'2026-10-18 11:05:04'),(17,1,14,'2026-10-18 11:05:04'),(18,1,18,'2026-10-20 15:34:32'),(19,1,19,'2026-10-20 15:34:32'),(20,1,20,'2026-10-20 15:34:32');
/*!40000 ALTER TABLE `sys_role_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_subject`
--

DROP TABLE IF EXISTS `sys_subject`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_subject` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `subject_name` varchar(30) NOT NULL COMMENT '科目名称',
  `subject_code` varchar(30) NOT NULL COMMENT '科目编码',
  `icon` varchar(255) DEFAULT NULL COMMENT '图标',
  `sort` int NOT NULL DEFAULT '0',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0停用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_subject_code` (`subject_code`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='科目字典';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_subject`
--

LOCK TABLES `sys_subject` WRITE;
/*!40000 ALTER TABLE `sys_subject` DISABLE KEYS */;
INSERT INTO `sys_subject` VALUES (1,'语文','chinese',NULL,1,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(2,'数学','math',NULL,2,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(3,'英语','english',NULL,3,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(4,'物理','physics',NULL,4,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(5,'化学','chemistry',NULL,5,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(6,'生物','biology',NULL,6,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(7,'政治','politics',NULL,7,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(8,'历史','history',NULL,8,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(9,'地理','geography',NULL,9,1,'2026-10-18 11:05:04','2026-10-18 11:05:04',0),(10,'E2E科目改','e2e_sub',NULL,99,1,'2026-10-18 17:25:38','2026-10-18 17:28:11',1);
/*!40000 ALTER TABLE `sys_subject` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) NOT NULL COMMENT '登录名',
  `password` varchar(100) NOT NULL COMMENT 'BCrypt 密文',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像地址',
  `gender` tinyint NOT NULL DEFAULT '0' COMMENT '0未知 1男 2女',
  `user_type` tinyint NOT NULL DEFAULT '1' COMMENT '1家长（学生端） 2家教老师（老师端） 3管理员（管理端）',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0禁用 1正常 2注销',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(64) DEFAULT NULL COMMENT '最后登录IP',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除 0未删 1已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_type_status` (`user_type`,`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户主表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2a$10$hLzoaNgjDFZc6BJ9b6pC6eHfGricJDFGf0PJQK9JkQtMcgWvoaUKe','13900000000',NULL,'平台管理员',NULL,0,3,NULL,1,'2026-10-20 16:26:50','127.0.0.1','2026-10-18 11:08:32','2026-10-20 16:26:50',0),(2,'parent01','$2a$10$y6PS13dbSqpSYeK72NcvHusPkKgIDuVKWurlVz9K1qiJt3gHiOXgG','13800000001',NULL,'王女士',NULL,0,1,NULL,1,'2026-10-20 15:38:53','127.0.0.1','2026-10-18 11:08:33','2026-10-20 15:38:53',0),(3,'teacher01','$2a$10$mKT7JWPcDNzUmLNWmQtW6ezZABagBS8B7wFvEo.e102T/xIGy5AuW','13800000002',NULL,'王浩然',NULL,0,2,NULL,1,'2026-10-19 18:13:19','127.0.0.1','2026-10-18 11:08:33','2026-10-19 18:13:19',0),(4,'teacher02','$2a$10$Pk/z/iNXF/1EYj8M5bSv1OImxyixS4nwGNeotqBZLk9to7mpwkXl2','13800000003',NULL,'李思远',NULL,0,2,NULL,1,'2026-10-20 15:36:23','127.0.0.1','2026-10-18 11:08:33','2026-10-20 15:36:23',0);
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_role`
--

DROP TABLE IF EXISTS `sys_user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_role` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned NOT NULL COMMENT '用户ID',
  `role_id` bigint unsigned NOT NULL COMMENT '角色ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户角色关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role` VALUES (1,1,1,'2026-10-18 11:08:32');
/*!40000 ALTER TABLE `sys_user_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `teacher_certification`
--

DROP TABLE IF EXISTS `teacher_certification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `teacher_certification` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `teacher_id` bigint unsigned NOT NULL COMMENT '关联 teacher_profile.id',
  `cert_type` tinyint NOT NULL DEFAULT '1' COMMENT '1学生证 2学信网在线验证报告 3身份证 4成绩单 5教师资格证 6其他',
  `cert_name` varchar(100) DEFAULT NULL COMMENT '材料名称',
  `cert_no` varchar(100) DEFAULT NULL COMMENT '学号/证书编号（脱敏存储）',
  `file_url` varchar(500) NOT NULL COMMENT '文件地址',
  `audit_status` tinyint NOT NULL DEFAULT '0' COMMENT '0待审 1通过 2驳回',
  `audit_remark` varchar(255) DEFAULT NULL,
  `sort` int NOT NULL DEFAULT '0',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_teacher_id` (`teacher_id`),
  KEY `idx_audit_status` (`audit_status`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='家教老师认证材料';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `teacher_certification`
--

LOCK TABLES `teacher_certification` WRITE;
/*!40000 ALTER TABLE `teacher_certification` DISABLE KEYS */;
INSERT INTO `teacher_certification` VALUES (1,1,1,'学生证','102020231234','/uploads/demo/student-card.svg',1,'',1,'2026-10-18 11:08:33','2026-10-18 16:28:23',0),(2,1,2,'学信网在线验证报告',NULL,'/uploads/demo/xuexin.svg',1,'',2,'2026-10-18 11:08:33','2026-10-18 16:28:23',0),(3,2,1,'学生证','102020221234','/uploads/demo/student-card.svg',0,NULL,1,'2026-10-18 11:08:33','2026-10-18 11:08:33',0),(4,2,2,'学信网在线验证报告',NULL,'/uploads/demo/xuexin.svg',0,NULL,2,'2026-10-18 11:08:33','2026-10-18 11:08:33',0),(6,1,1,'E2E 临时材料','E2E001','/uploads/2026/10/99a3476aafb842298bccd47dbb910296.png',0,NULL,2,'2026-10-18 17:22:30','2026-10-18 17:22:30',0),(7,1,1,'E2E 临时材料','E2E001','/uploads/2026/10/a9c4c4dac48c4dd6b62982e6727b2cf9.png',0,NULL,3,'2026-10-18 17:25:37','2026-10-18 17:25:37',0),(9,1,1,'E2E 临时材料','E2E001','/uploads/2026/10/851f0f97e5734fa2976c01a8520a0056.png',0,NULL,4,'2026-10-18 17:26:02','2026-10-18 17:26:02',0),(11,1,1,'E2E 临时材料','E2E001','/uploads/2026/10/e6782d1a143846a1a9918c832f02dc21.png',0,NULL,5,'2026-10-18 17:28:10','2026-10-18 17:28:10',0);
/*!40000 ALTER TABLE `teacher_certification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `teacher_profile`
--

DROP TABLE IF EXISTS `teacher_profile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `teacher_profile` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned NOT NULL COMMENT '关联 sys_user.id，一对一',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `gender` tinyint NOT NULL DEFAULT '0' COMMENT '0未知 1男 2女',
  `school` varchar(100) DEFAULT NULL COMMENT '就读高校',
  `major` varchar(100) DEFAULT NULL COMMENT '所学专业',
  `enroll_year` smallint DEFAULT NULL COMMENT '入学年份',
  `grade_level` tinyint DEFAULT NULL COMMENT '当前年级：1大一 2大二 3大三 4大四 5研一 6研二 7研三',
  `education_stage` tinyint DEFAULT NULL COMMENT '学历阶段：1本科在读 2硕士在读 3博士在读',
  `is_normal_major` tinyint NOT NULL DEFAULT '0' COMMENT '是否师范类专业：0否 1是',
  `gaokao_province` varchar(30) DEFAULT NULL COMMENT '高考省份',
  `gaokao_score` smallint DEFAULT NULL COMMENT '高考总分',
  `advantage_desc` varchar(255) DEFAULT NULL COMMENT '优势科目与成绩，如「数学 145 分 / 物理竞赛省二」',
  `teach_years` decimal(3,1) NOT NULL DEFAULT '0.0' COMMENT '家教经验年限',
  `city` varchar(50) DEFAULT NULL COMMENT '授课城市',
  `district` varchar(50) DEFAULT NULL COMMENT '区县',
  `teach_mode` tinyint NOT NULL DEFAULT '1' COMMENT '1线上 2线下 3均可',
  `intro` text COMMENT '自我介绍',
  `teach_style` varchar(500) DEFAULT NULL COMMENT '教学风格标签',
  `hourly_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '展示起价（冗余最低价，便于排序）',
  `rating_avg` decimal(3,2) NOT NULL DEFAULT '5.00' COMMENT '平均评分',
  `rating_count` int NOT NULL DEFAULT '0' COMMENT '评价数',
  `order_count` int NOT NULL DEFAULT '0' COMMENT '成交单数',
  `view_count` int NOT NULL DEFAULT '0' COMMENT '浏览量',
  `audit_status` tinyint NOT NULL DEFAULT '0' COMMENT '0待审核 1通过 2驳回',
  `audit_remark` varchar(255) DEFAULT NULL COMMENT '审核意见',
  `auditor_id` bigint unsigned DEFAULT NULL COMMENT '审核人',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `submit_time` datetime DEFAULT NULL COMMENT '最近一次提交审核时间',
  `audit_times` int NOT NULL DEFAULT '0' COMMENT '提交审核次数',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0下架 1上架',
  `is_recommend` tinyint NOT NULL DEFAULT '0' COMMENT '0否 1推荐位',
  `credit_score` int NOT NULL DEFAULT '100' COMMENT '信用分',
  `balance` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '可提现余额（模拟）',
  `frozen_balance` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '冻结金额',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_audit` (`audit_status`,`submit_time`),
  KEY `idx_search` (`status`,`audit_status`,`city`,`hourly_price`),
  KEY `idx_rating` (`rating_avg`),
  KEY `idx_recommend` (`is_recommend`,`status`),
  KEY `idx_school` (`school`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='家教老师档案（在校大学生）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `teacher_profile`
--

LOCK TABLES `teacher_profile` WRITE;
/*!40000 ALTER TABLE `teacher_profile` DISABLE KEYS */;
INSERT INTO `teacher_profile` VALUES (1,3,'王浩然',1,'华东师范大学','数学与应用数学（师范）',2023,2,1,1,'江苏',651,'高考数学 145 分，带过 2 名初三学生，擅长函数与几何',1.5,'上海','闵行区',3,'在校大学生，性格耐心，讲课喜欢先拆解知识点再带做题，课后会把当堂错题整理成笔记发给家长。','耐心细致,善于拆解难题',120.00,5.00,0,0,0,1,'',1,'2026-10-18 16:28:23','2026-10-18 11:08:33',1,1,0,100,0.00,0.00,'2026-10-18 11:08:33','2026-10-20 15:34:33',0),(2,4,'李思远',1,'上海交通大学','物理学',2022,3,1,1,'浙江',668,'物理竞赛省二等奖，擅长初高中物理与数学',1.5,'上海','徐汇区',3,'在校大学生，性格耐心，讲课喜欢先拆解知识点再带做题，课后会把当堂错题整理成笔记发给家长。','耐心细致,善于拆解难题',150.00,5.00,1,1,801,1,NULL,1,'2026-10-18 11:08:33','2026-10-18 11:08:33',1,1,0,100,135.00,0.00,'2026-10-18 11:08:33','2026-10-20 16:26:50',0);
/*!40000 ALTER TABLE `teacher_profile` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `teacher_schedule`
--

DROP TABLE IF EXISTS `teacher_schedule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `teacher_schedule` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `teacher_id` bigint unsigned NOT NULL COMMENT '老师ID（冗余，便于唯一索引）',
  `course_id` bigint unsigned NOT NULL COMMENT '课程ID',
  `teach_date` date NOT NULL COMMENT '上课日期',
  `start_time` time NOT NULL COMMENT '开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '时段快照价',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0可约 1已锁定 2已约 3已完成 4已取消释放 5停用',
  `order_id` bigint unsigned DEFAULT NULL COMMENT '关联订单ID',
  `lock_expire_time` datetime DEFAULT NULL COMMENT '锁定过期时间',
  `version` int NOT NULL DEFAULT '0' COMMENT '乐观锁版本号',
  `remark` varchar(255) DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_teacher_slot` (`teacher_id`,`teach_date`,`start_time`),
  KEY `idx_teacher_date_status` (`teacher_id`,`teach_date`,`status`),
  KEY `idx_status_lock_expire` (`status`,`lock_expire_time`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='家教老师可预约时段';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `teacher_schedule`
--

LOCK TABLES `teacher_schedule` WRITE;
/*!40000 ALTER TABLE `teacher_schedule` DISABLE KEYS */;
INSERT INTO `teacher_schedule` VALUES (1,1,1,'2026-10-19','19:00:00','20:00:00',120.00,0,NULL,NULL,7,NULL,'2026-10-18 11:25:43','2026-10-20 15:34:33',0),(2,1,1,'2026-10-20','19:00:00','20:00:00',120.00,0,NULL,NULL,7,NULL,'2026-10-18 11:25:43','2026-10-20 15:34:33',0),(3,1,1,'2026-10-21','19:00:00','20:00:00',120.00,0,NULL,NULL,7,NULL,'2026-10-18 11:25:43','2026-10-18 17:28:10',0),(4,1,1,'2026-10-22','19:00:00','20:00:00',120.00,0,NULL,NULL,2,NULL,'2026-10-18 11:25:43','2026-10-18 17:28:10',0),(5,1,1,'2026-10-23','19:00:00','20:00:00',120.00,0,NULL,NULL,0,NULL,'2026-10-18 11:25:43','2026-10-18 11:25:43',0),(6,1,1,'2026-10-24','19:00:00','20:00:00',120.00,0,NULL,NULL,0,NULL,'2026-10-18 11:25:43','2026-10-18 11:25:43',0),(7,1,1,'2026-10-25','19:00:00','20:00:00',120.00,0,NULL,NULL,0,NULL,'2026-10-18 11:25:43','2026-10-18 11:25:43',0),(8,2,2,'2026-10-19','19:00:00','20:00:00',150.00,0,NULL,NULL,3,NULL,'2026-10-18 11:25:43','2026-10-20 15:34:33',0),(9,2,2,'2026-10-20','19:00:00','20:00:00',150.00,3,1,NULL,8,NULL,'2026-10-18 11:25:43','2026-10-20 15:36:26',0),(10,2,2,'2026-10-21','19:00:00','20:00:00',150.00,0,NULL,NULL,18,NULL,'2026-10-18 11:25:43','2026-10-20 15:34:33',0),(11,2,2,'2026-10-22','19:00:00','20:00:00',150.00,0,NULL,NULL,9,NULL,'2026-10-18 11:25:43','2026-10-20 15:34:33',0),(12,2,2,'2026-10-23','19:00:00','20:00:00',150.00,0,NULL,NULL,2,NULL,'2026-10-18 11:25:43','2026-10-18 14:15:24',0),(13,2,2,'2026-10-24','19:00:00','20:00:00',150.00,0,NULL,NULL,0,NULL,'2026-10-18 11:25:43','2026-10-18 11:25:43',0),(14,2,2,'2026-10-25','19:00:00','20:00:00',150.00,0,NULL,NULL,0,NULL,'2026-10-18 11:25:43','2026-10-18 11:25:43',0),(15,2,2,'2026-10-20','08:00:00','09:00:00',150.00,0,NULL,NULL,5,NULL,'2026-10-18 11:33:16','2026-10-20 15:34:33',0),(16,2,2,'2026-10-21','08:00:00','09:00:00',150.00,2,2,NULL,9,NULL,'2026-10-18 11:33:16','2026-10-20 15:36:28',0),(17,2,2,'2026-10-22','08:00:00','09:00:00',150.00,0,NULL,NULL,10,NULL,'2026-10-18 11:33:16','2026-10-20 15:34:33',0);
/*!40000 ALTER TABLE `teacher_schedule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `teacher_subject`
--

DROP TABLE IF EXISTS `teacher_subject`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `teacher_subject` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `teacher_id` bigint unsigned NOT NULL COMMENT '老师ID',
  `subject_id` bigint unsigned NOT NULL COMMENT '科目ID',
  `grade_id` bigint unsigned NOT NULL COMMENT '年级ID',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '该科目年级组合时薪',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '0停用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tsg` (`teacher_id`,`subject_id`,`grade_id`),
  KEY `idx_subject_grade` (`subject_id`,`grade_id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='家教老师可教科目与定价';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `teacher_subject`
--

LOCK TABLES `teacher_subject` WRITE;
/*!40000 ALTER TABLE `teacher_subject` DISABLE KEYS */;
INSERT INTO `teacher_subject` VALUES (4,2,4,10,150.00,1,'2026-10-18 11:08:33','2026-10-18 11:08:33',0),(5,2,4,11,160.00,1,'2026-10-18 11:08:33','2026-10-18 11:08:33',0),(6,2,2,10,150.00,1,'2026-10-18 11:08:33','2026-10-18 11:08:33',0),(25,1,2,7,120.00,1,'2026-10-18 17:39:21','2026-10-18 17:39:21',0);
/*!40000 ALTER TABLE `teacher_subject` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-10-27 13:19:52
