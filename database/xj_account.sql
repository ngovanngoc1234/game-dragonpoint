-- MySQL dump 10.13  Distrib 26.10.0, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: xj_account
-- ------------------------------------------------------
-- Server version	26.10.0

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
-- Current Database: `xj_account`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `xj_account` /*!40100 DEFAULT CHARACTER SET utf8mb3 */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `xj_account`;

--
-- Table structure for table `account`
--

DROP TABLE IF EXISTS `account`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `account` (
  `account_id` int NOT NULL,
  `username` varchar(20) NOT NULL,
  `password` varchar(100) NOT NULL,
  `type` smallint DEFAULT '1',
  `publisher` int DEFAULT '0',
  `curr_publisher` int DEFAULT '0' COMMENT '当前登录的渠道号',
  `client_jar_type` varchar(20) NOT NULL,
  `client_version` varchar(10) NOT NULL,
  `msisdn` varchar(11) DEFAULT 'j2me' COMMENT '当前登录的手机号',
  `regist_msisdn` varchar(11) DEFAULT NULL COMMENT '注册的手机号',
  `bind_msisdn` varchar(11) DEFAULT NULL COMMENT '绑定的手机号',
  `agent` varchar(100) DEFAULT 'j2me',
  `regist_agent` varchar(100) DEFAULT NULL COMMENT '注册机型',
  `df_point_amount` int DEFAULT '0',
  `game_point_amount` int DEFAULT '0',
  `vip` timestamp NOT NULL DEFAULT '1979-12-31 18:01:01',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  `ban` smallint NOT NULL DEFAULT '0',
  PRIMARY KEY (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `account`
--

LOCK TABLES `account` WRITE;
/*!40000 ALTER TABLE `account` DISABLE KEYS */;
INSERT INTO `account` VALUES (1,'rubi','rubi123',1,0,0,'normal','3.0.0','j2me',NULL,NULL,'j2me',NULL,999999,999999,'2037-12-31 16:59:59','2026-12-01 13:05:50','2026-12-01 13:05:50',0),(2,'lt422090','976956',1,0,0,'normal','3.0.0','j2me',NULL,NULL,'j2me',NULL,0,0,'1979-12-31 18:01:01','2026-12-01 15:35:35','2026-12-01 15:35:35',0),(3,'kiemtra','123456',1,0,0,'normal','3.0.0','j2me',NULL,NULL,'j2me',NULL,0,0,'1979-12-31 18:01:01','2026-12-01 16:54:05','2026-12-01 16:54:05',0),(4,'kiemtra2','123456',1,0,0,'normal','3.0.0','j2me',NULL,NULL,'j2me',NULL,0,0,'1979-12-31 18:01:01','2026-12-01 17:02:30','2026-12-01 17:02:30',0),(5,'kiemtra3','123456',1,0,0,'normal','3.0.0','j2me',NULL,NULL,'j2me',NULL,0,0,'1979-12-31 18:01:01','2026-12-01 17:06:25','2026-12-01 17:06:25',0);
/*!40000 ALTER TABLE `account` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `account_black`
--

DROP TABLE IF EXISTS `account_black`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `account_black` (
  `id` int NOT NULL AUTO_INCREMENT,
  `account_id` int DEFAULT NULL,
  `msisdn` varchar(20) DEFAULT NULL COMMENT '...',
  `gm_id` int NOT NULL,
  `username` varchar(12) NOT NULL,
  `keep_time` smallint DEFAULT NULL,
  `start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `end_time` timestamp NOT NULL DEFAULT '1979-12-31 17:00:00',
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `account_black`
--

LOCK TABLES `account_black` WRITE;
/*!40000 ALTER TABLE `account_black` DISABLE KEYS */;
/*!40000 ALTER TABLE `account_black` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `account_login_log`
--

DROP TABLE IF EXISTS `account_login_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `account_login_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `account_id` int NOT NULL,
  `login_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=76529 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `account_login_log`
--

LOCK TABLES `account_login_log` WRITE;
/*!40000 ALTER TABLE `account_login_log` DISABLE KEYS */;
INSERT INTO `account_login_log` VALUES (76515,1,'2026-12-01 13:12:03'),(76516,2,'2026-12-01 15:35:44'),(76517,2,'2026-12-01 15:38:45'),(76518,1,'2026-12-01 15:43:55'),(76519,3,'2026-12-01 16:54:05'),(76520,1,'2026-12-01 16:54:14'),(76521,4,'2026-12-01 17:02:30'),(76522,1,'2026-12-01 17:02:30'),(76523,1,'2026-12-01 17:03:05'),(76524,4,'2026-12-01 17:03:05'),(76525,1,'2026-12-01 17:06:16'),(76526,5,'2026-12-01 17:06:25'),(76527,1,'2026-12-01 17:17:06'),(76528,1,'2026-12-01 17:24:06');
/*!40000 ALTER TABLE `account_login_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `account_login_phone`
--

DROP TABLE IF EXISTS `account_login_phone`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `account_login_phone` (
  `id` int NOT NULL AUTO_INCREMENT,
  `account_id` int NOT NULL,
  `phone` varchar(11) DEFAULT NULL,
  `agent` varchar(200) DEFAULT NULL,
  `login_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `account_login_phone`
--

LOCK TABLES `account_login_phone` WRITE;
/*!40000 ALTER TABLE `account_login_phone` DISABLE KEYS */;
/*!40000 ALTER TABLE `account_login_phone` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `account_reset_log`
--

DROP TABLE IF EXISTS `account_reset_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `account_reset_log` (
  `id` int unsigned NOT NULL,
  `serverID` smallint NOT NULL,
  `gm_id` int NOT NULL,
  `account_id` int NOT NULL,
  `role_id` int NOT NULL,
  `role_name` varchar(50) DEFAULT NULL,
  `reset_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `account_reset_log`
--

LOCK TABLES `account_reset_log` WRITE;
/*!40000 ALTER TABLE `account_reset_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `account_reset_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blink`
--

DROP TABLE IF EXISTS `blink`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `blink` (
  `id` int NOT NULL AUTO_INCREMENT,
  `serverID` smallint NOT NULL,
  `gm_id` int NOT NULL,
  `type` smallint NOT NULL COMMENT '1:roleID  2:roleName',
  `name` varchar(50) NOT NULL COMMENT 'roleID/roleName',
  `mapID` smallint NOT NULL,
  `map_name` varchar(100) NOT NULL,
  `map_x` smallint DEFAULT NULL,
  `map_y` smallint DEFAULT NULL,
  `blink_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=127 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blink`
--

LOCK TABLES `blink` WRITE;
/*!40000 ALTER TABLE `blink` DISABLE KEYS */;
/*!40000 ALTER TABLE `blink` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `chat_black`
--

DROP TABLE IF EXISTS `chat_black`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `chat_black` (
  `id` int NOT NULL AUTO_INCREMENT,
  `account_id` int NOT NULL,
  `serverID` smallint NOT NULL,
  `gm_id` int NOT NULL,
  `user_id` int NOT NULL,
  `nickname` varchar(50) NOT NULL,
  `keep_time` smallint NOT NULL,
  `start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `end_time` timestamp NOT NULL DEFAULT '1979-12-31 17:00:00',
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`,`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `chat_black`
--

LOCK TABLES `chat_black` WRITE;
/*!40000 ALTER TABLE `chat_black` DISABLE KEYS */;
/*!40000 ALTER TABLE `chat_black` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `delete_black_log`
--

DROP TABLE IF EXISTS `delete_black_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delete_black_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `serverID` smallint NOT NULL DEFAULT '-1' COMMENT '如果是账号则不需要',
  `operate_type` smallint NOT NULL COMMENT '1:解禁禁言  2:解冻',
  `gm_id` int NOT NULL,
  `type` smallint NOT NULL COMMENT '1:账号   2:角色',
  `account_id` int NOT NULL,
  `role_id` int DEFAULT NULL,
  `role_name` varchar(50) DEFAULT NULL,
  `delete_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `delete_black_log`
--

LOCK TABLES `delete_black_log` WRITE;
/*!40000 ALTER TABLE `delete_black_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `delete_black_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gm`
--

DROP TABLE IF EXISTS `gm`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gm` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(24) DEFAULT NULL,
  `pwd` varchar(32) DEFAULT NULL,
  `nickname` varchar(24) DEFAULT NULL,
  `level` smallint DEFAULT NULL,
  `group_id` smallint NOT NULL DEFAULT '1' COMMENT '小组编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`),
  UNIQUE KEY `nickname` (`nickname`)
) ENGINE=InnoDB AUTO_INCREMENT=42 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gm`
--

LOCK TABLES `gm` WRITE;
/*!40000 ALTER TABLE `gm` DISABLE KEYS */;
/*!40000 ALTER TABLE `gm` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gm_add_goods_log`
--

DROP TABLE IF EXISTS `gm_add_goods_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gm_add_goods_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `gm_id` int NOT NULL,
  `server_id` smallint NOT NULL,
  `account_id` int NOT NULL,
  `role_id` int NOT NULL,
  `role_name` varchar(50) NOT NULL,
  `goods_id` int NOT NULL,
  `goods_name` varchar(100) DEFAULT NULL,
  `number` int DEFAULT '1' COMMENT '数量',
  `memo` varchar(200) NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `flag` smallint NOT NULL DEFAULT '0' COMMENT '0:未审核  1:审核通过  2:审核不通过',
  `audit_gm_id` int DEFAULT NULL,
  `audit_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=154 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gm_add_goods_log`
--

LOCK TABLES `gm_add_goods_log` WRITE;
/*!40000 ALTER TABLE `gm_add_goods_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `gm_add_goods_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gm_add_point_log`
--

DROP TABLE IF EXISTS `gm_add_point_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gm_add_point_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `gm_id` int NOT NULL,
  `server_id` smallint NOT NULL,
  `account_id` int NOT NULL,
  `role_id` int NOT NULL,
  `role_name` varchar(50) NOT NULL,
  `point` int NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `flag` smallint NOT NULL DEFAULT '0' COMMENT '0:未审核 1:审核通过 2:审核不通过',
  `memo` varchar(200) NOT NULL,
  `audit_gm_id` int DEFAULT NULL,
  `audit_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=77 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gm_add_point_log`
--

LOCK TABLES `gm_add_point_log` WRITE;
/*!40000 ALTER TABLE `gm_add_point_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `gm_add_point_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gm_letter`
--

DROP TABLE IF EXISTS `gm_letter`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gm_letter` (
  `id` int NOT NULL AUTO_INCREMENT,
  `serverID` smallint NOT NULL,
  `sender_role_id` int NOT NULL,
  `content` varchar(1000) NOT NULL,
  `type` smallint NOT NULL,
  `send_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `reply_gm_id` int DEFAULT NULL,
  `reply_content` varchar(1000) DEFAULT NULL,
  `reply_time` timestamp NOT NULL DEFAULT '2010-12-31 17:00:00',
  `status` smallint NOT NULL DEFAULT '0' COMMENT '0:未回复  1:已回复',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4281 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gm_letter`
--

LOCK TABLES `gm_letter` WRITE;
/*!40000 ALTER TABLE `gm_letter` DISABLE KEYS */;
/*!40000 ALTER TABLE `gm_letter` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gm_login_log`
--

DROP TABLE IF EXISTS `gm_login_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gm_login_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `gm_id` int NOT NULL,
  `ip` varchar(100) DEFAULT NULL,
  `login_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=223 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gm_login_log`
--

LOCK TABLES `gm_login_log` WRITE;
/*!40000 ALTER TABLE `gm_login_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `gm_login_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gm_notice`
--

DROP TABLE IF EXISTS `gm_notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gm_notice` (
  `id` int NOT NULL AUTO_INCREMENT,
  `serverID` smallint NOT NULL,
  `gm_id` int NOT NULL,
  `title` varchar(100) DEFAULT NULL,
  `content` varchar(1000) DEFAULT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '2010-12-31 17:00:00',
  `start_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00' COMMENT '开始时间',
  `end_time` timestamp NULL DEFAULT NULL COMMENT '结束时间',
  `interval_time` int DEFAULT NULL COMMENT '间隔时间(毫秒)',
  `times` int DEFAULT NULL COMMENT '公告次数',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=103 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gm_notice`
--

LOCK TABLES `gm_notice` WRITE;
/*!40000 ALTER TABLE `gm_notice` DISABLE KEYS */;
/*!40000 ALTER TABLE `gm_notice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gm_tools_fun`
--

DROP TABLE IF EXISTS `gm_tools_fun`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gm_tools_fun` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(150) DEFAULT NULL,
  `url` varchar(600) DEFAULT NULL,
  `sequence` double DEFAULT NULL,
  `menu_id` double DEFAULT NULL,
  `is_show` double DEFAULT NULL,
  `level` double DEFAULT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  `gm_id` double DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gm_tools_fun`
--

LOCK TABLES `gm_tools_fun` WRITE;
/*!40000 ALTER TABLE `gm_tools_fun` DISABLE KEYS */;
/*!40000 ALTER TABLE `gm_tools_fun` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gm_tools_menu`
--

DROP TABLE IF EXISTS `gm_tools_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gm_tools_menu` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(150) DEFAULT NULL,
  `sequence` double DEFAULT NULL,
  `is_show` double DEFAULT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  `gm_id` double DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gm_tools_menu`
--

LOCK TABLES `gm_tools_menu` WRITE;
/*!40000 ALTER TABLE `gm_tools_menu` DISABLE KEYS */;
/*!40000 ALTER TABLE `gm_tools_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `index_notice`
--

DROP TABLE IF EXISTS `index_notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `index_notice` (
  `id` int NOT NULL AUTO_INCREMENT,
  `server_id` smallint NOT NULL COMMENT '分区ID，0为所有服务器都显示',
  `title` varchar(80) NOT NULL,
  `content` varchar(1000) NOT NULL,
  `is_show` smallint NOT NULL DEFAULT '1' COMMENT '是否显示 1:显示  0:不显示',
  `is_top` smallint NOT NULL DEFAULT '1' COMMENT '是否置顶 0:置顶  1:普通',
  `sequence` int NOT NULL COMMENT '顺序',
  `type` smallint NOT NULL COMMENT '1:公告   2:活动',
  `color` varchar(10) DEFAULT '0x8d5a2d' COMMENT '颜色值',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `index_notice`
--

LOCK TABLES `index_notice` WRITE;
/*!40000 ALTER TABLE `index_notice` DISABLE KEYS */;
/*!40000 ALTER TABLE `index_notice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `loading_tip`
--

DROP TABLE IF EXISTS `loading_tip`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `loading_tip` (
  `id` int NOT NULL AUTO_INCREMENT,
  `content` varchar(300) NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `loading_tip`
--

LOCK TABLES `loading_tip` WRITE;
/*!40000 ALTER TABLE `loading_tip` DISABLE KEYS */;
/*!40000 ALTER TABLE `loading_tip` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `login_phone`
--

DROP TABLE IF EXISTS `login_phone`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `login_phone` (
  `id` int NOT NULL AUTO_INCREMENT,
  `phone` varchar(15) NOT NULL DEFAULT '0',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=98205 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `login_phone`
--

LOCK TABLES `login_phone` WRITE;
/*!40000 ALTER TABLE `login_phone` DISABLE KEYS */;
/*!40000 ALTER TABLE `login_phone` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mall_goods_info`
--

DROP TABLE IF EXISTS `mall_goods_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mall_goods_info` (
  `id` int DEFAULT NULL,
  `name` varchar(150) DEFAULT NULL,
  `type` int DEFAULT NULL,
  `price` int DEFAULT NULL,
  `goods_type_number` int DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mall_goods_info`
--

LOCK TABLES `mall_goods_info` WRITE;
/*!40000 ALTER TABLE `mall_goods_info` DISABLE KEYS */;
/*!40000 ALTER TABLE `mall_goods_info` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `moblie_user_download_log`
--

DROP TABLE IF EXISTS `moblie_user_download_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `moblie_user_download_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `mobile_user_id` varchar(50) DEFAULT NULL COMMENT '从移动获取的userid',
  `download_flag` varchar(30) DEFAULT '0' COMMENT 'hero:下载英雄成功;jiutian:下载九天成功;hero,jiutian:都成功',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `moblie_user_download_log`
--

LOCK TABLES `moblie_user_download_log` WRITE;
/*!40000 ALTER TABLE `moblie_user_download_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `moblie_user_download_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `modify_player_pro_log`
--

DROP TABLE IF EXISTS `modify_player_pro_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `modify_player_pro_log` (
  `id` int NOT NULL AUTO_INCREMENT,
  `gm_id` int NOT NULL,
  `server_id` smallint NOT NULL,
  `account_id` int NOT NULL,
  `role_id` int NOT NULL,
  `role_name` varchar(50) NOT NULL,
  `level` int DEFAULT '0',
  `money` int DEFAULT '0',
  `lover_value` int DEFAULT '0',
  `skill_point` int DEFAULT '0',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `memo` varchar(200) NOT NULL,
  `flag` smallint NOT NULL DEFAULT '0' COMMENT '0:未审核  1:审核通过  2:审核不通过',
  `audit_gm_id` int DEFAULT NULL,
  `audit_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=167 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `modify_player_pro_log`
--

LOCK TABLES `modify_player_pro_log` WRITE;
/*!40000 ALTER TABLE `modify_player_pro_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `modify_player_pro_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `new_player_login_log`
--

DROP TABLE IF EXISTS `new_player_login_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `new_player_login_log` (
  `id` varchar(20) NOT NULL,
  `step` smallint DEFAULT '0' COMMENT '游戏步骤编号:1:启动;2:注册;3登录;4服务器列表;5角色列表;6进入游戏中',
  `logtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `nid` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`nid`)
) ENGINE=InnoDB AUTO_INCREMENT=21519 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `new_player_login_log`
--

LOCK TABLES `new_player_login_log` WRITE;
/*!40000 ALTER TABLE `new_player_login_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `new_player_login_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recharge_present_point`
--

DROP TABLE IF EXISTS `recharge_present_point`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recharge_present_point` (
  `id` int NOT NULL AUTO_INCREMENT,
  `server_id` smallint NOT NULL DEFAULT '0',
  `price` int NOT NULL COMMENT '充值的金额',
  `present_point` int NOT NULL COMMENT '赠送的点数',
  `start_time` timestamp NULL DEFAULT NULL COMMENT '活动开始时间',
  `end_time` timestamp NULL DEFAULT '0000-00-00 00:00:00' COMMENT '活动结束时间',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `recharge_present_point`
--

LOCK TABLES `recharge_present_point` WRITE;
/*!40000 ALTER TABLE `recharge_present_point` DISABLE KEYS */;
/*!40000 ALTER TABLE `recharge_present_point` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role`
--

DROP TABLE IF EXISTS `role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role` (
  `account_id` int NOT NULL,
  `user_id` int NOT NULL,
  `nickname` varchar(24) NOT NULL,
  `sequence` smallint NOT NULL,
  `server_id` smallint NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`,`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role`
--

LOCK TABLES `role` WRITE;
/*!40000 ALTER TABLE `role` DISABLE KEYS */;
INSERT INTO `role` VALUES (1,1001,'Rubi',1,9,'2026-12-01 13:05:50'),(1,1052,'RubiLucSi',2,9,'2026-12-01 16:06:44'),(1,1053,'RubiSaiHau',3,9,'2026-12-01 16:06:44'),(3,1054,'KiemTra',0,9,'2026-12-01 16:54:05'),(4,1055,'KiemTraHai',0,9,'2026-12-01 17:02:30'),(5,1056,'KiemTraBa',0,9,'2026-12-01 17:06:25');
/*!40000 ALTER TABLE `role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role_black`
--

DROP TABLE IF EXISTS `role_black`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_black` (
  `id` int NOT NULL AUTO_INCREMENT,
  `account_id` int NOT NULL,
  `gm_id` int NOT NULL,
  `serverID` smallint NOT NULL,
  `user_id` int NOT NULL,
  `nickname` varchar(24) NOT NULL,
  `keep_time` smallint DEFAULT NULL,
  `start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `end_time` timestamp NOT NULL DEFAULT '1979-12-31 17:00:00',
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role_black`
--

LOCK TABLES `role_black` WRITE;
/*!40000 ALTER TABLE `role_black` DISABLE KEYS */;
/*!40000 ALTER TABLE `role_black` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `service_type`
--

DROP TABLE IF EXISTS `service_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `service_type` (
  `id` double DEFAULT NULL,
  `name` varchar(150) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `service_type`
--

LOCK TABLES `service_type` WRITE;
/*!40000 ALTER TABLE `service_type` DISABLE KEYS */;
/*!40000 ALTER TABLE `service_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sms_fee_ini`
--

DROP TABLE IF EXISTS `sms_fee_ini`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sms_fee_ini` (
  `id` int NOT NULL AUTO_INCREMENT,
  `account_id` int NOT NULL,
  `role_id` int NOT NULL,
  `trans_id` varchar(50) NOT NULL,
  `mobile_user_id` varchar(50) DEFAULT NULL,
  `sum_price` int DEFAULT NULL,
  `server_id` smallint NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=114 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sms_fee_ini`
--

LOCK TABLES `sms_fee_ini` WRITE;
/*!40000 ALTER TABLE `sms_fee_ini` DISABLE KEYS */;
/*!40000 ALTER TABLE `sms_fee_ini` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `szf_chargeup`
--

DROP TABLE IF EXISTS `szf_chargeup`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `szf_chargeup` (
  `id` int NOT NULL AUTO_INCREMENT,
  `game_id` smallint NOT NULL,
  `server_id` smallint NOT NULL,
  `account_id` int NOT NULL COMMENT '当前充值的账号ID',
  `role_id` int NOT NULL COMMENT '当前充值的角色ID',
  `trans_id` varchar(50) NOT NULL COMMENT '服务器生成的流水号',
  `order_id` varchar(50) DEFAULT NULL COMMENT '计费平台同步返回的订单号',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `result` smallint DEFAULT NULL COMMENT '异步返回的结果 1:成功 0:失败',
  `flag` smallint DEFAULT NULL COMMENT '是否已经给服务器返回 1:已返回  2:未返回',
  `point` int DEFAULT '0',
  `type` smallint DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=94 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `szf_chargeup`
--

LOCK TABLES `szf_chargeup` WRITE;
/*!40000 ALTER TABLE `szf_chargeup` DISABLE KEYS */;
/*!40000 ALTER TABLE `szf_chargeup` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'xj_account'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-02  4:53:53
