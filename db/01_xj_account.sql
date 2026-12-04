/*
SQLyog Ultimate v8.61 
MySQL - 5.1.41-community : Database - xj_account_hefu
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`xj_account` /*!40100 DEFAULT CHARACTER SET utf8 */;

USE `xj_account`;

/*Table structure for table `account` */

DROP TABLE IF EXISTS `account`;

CREATE TABLE `account` (
  `account_id` int(11) NOT NULL,
  `username` varchar(20) NOT NULL,
  `password` varchar(100) NOT NULL,
  `type` smallint(1) DEFAULT '1',
  `publisher` int(6) DEFAULT '0',
  `curr_publisher` int(6) DEFAULT '0' COMMENT '当前登录的渠道号',
  `client_jar_type` varchar(20) NOT NULL,
  `client_version` varchar(10) NOT NULL,
  `msisdn` varchar(11) DEFAULT 'j2me' COMMENT '当前登录的手机号',
  `regist_msisdn` varchar(11) DEFAULT NULL COMMENT '注册的手机号',
  `bind_msisdn` varchar(11) DEFAULT NULL COMMENT '绑定的手机号',
  `agent` varchar(100) DEFAULT 'j2me',
  `regist_agent` varchar(100) DEFAULT NULL COMMENT '注册机型',
  `df_point_amount` int(11) DEFAULT '0',
  `game_point_amount` int(11) DEFAULT '0',
  `vip` timestamp NOT NULL DEFAULT '1980-01-01 01:01:01',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  `ban` smallint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*Table structure for table `account_black` */

DROP TABLE IF EXISTS `account_black`;

CREATE TABLE `account_black` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) DEFAULT NULL,
  `msisdn` varchar(20) DEFAULT NULL COMMENT '...',
  `gm_id` int(11) NOT NULL,
  `username` varchar(12) NOT NULL,
  `keep_time` smallint(6) DEFAULT NULL,
  `start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `end_time` timestamp NOT NULL DEFAULT '1980-01-01 00:00:00',
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*Table structure for table `account_login_log` */

DROP TABLE IF EXISTS `account_login_log`;

CREATE TABLE `account_login_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) NOT NULL,
  `login_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=76515 DEFAULT CHARSET=utf8;

/*Table structure for table `account_login_phone` */

DROP TABLE IF EXISTS `account_login_phone`;

CREATE TABLE `account_login_phone` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) NOT NULL,
  `phone` varchar(11) DEFAULT NULL,
  `agent` varchar(200) DEFAULT NULL,
  `login_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*Table structure for table `account_reset_log` */

DROP TABLE IF EXISTS `account_reset_log`;

CREATE TABLE `account_reset_log` (
  `id` int(11) unsigned NOT NULL,
  `serverID` smallint(3) NOT NULL,
  `gm_id` int(11) NOT NULL,
  `account_id` int(11) NOT NULL,
  `role_id` int(11) NOT NULL,
  `role_name` varchar(50) DEFAULT NULL,
  `reset_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*Table structure for table `blink` */

DROP TABLE IF EXISTS `blink`;

CREATE TABLE `blink` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `serverID` smallint(3) NOT NULL,
  `gm_id` int(11) NOT NULL,
  `type` smallint(1) NOT NULL COMMENT '1:roleID  2:roleName',
  `name` varchar(50) NOT NULL COMMENT 'roleID/roleName',
  `mapID` smallint(6) NOT NULL,
  `map_name` varchar(100) NOT NULL,
  `map_x` smallint(6) DEFAULT NULL,
  `map_y` smallint(6) DEFAULT NULL,
  `blink_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=127 DEFAULT CHARSET=utf8;

/*Table structure for table `chat_black` */

DROP TABLE IF EXISTS `chat_black`;

CREATE TABLE `chat_black` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) NOT NULL,
  `serverID` smallint(3) NOT NULL,
  `gm_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `nickname` varchar(50) NOT NULL,
  `keep_time` smallint(6) NOT NULL,
  `start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `end_time` timestamp NOT NULL DEFAULT '1980-01-01 00:00:00',
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`,`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8;

/*Table structure for table `delete_black_log` */

DROP TABLE IF EXISTS `delete_black_log`;

CREATE TABLE `delete_black_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `serverID` smallint(3) NOT NULL DEFAULT '-1' COMMENT '如果是账号则不需要',
  `operate_type` smallint(1) NOT NULL COMMENT '1:解禁禁言  2:解冻',
  `gm_id` int(11) NOT NULL,
  `type` smallint(1) NOT NULL COMMENT '1:账号   2:角色',
  `account_id` int(11) NOT NULL,
  `role_id` int(11) DEFAULT NULL,
  `role_name` varchar(50) DEFAULT NULL,
  `delete_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8;

/*Table structure for table `gm` */

DROP TABLE IF EXISTS `gm`;

CREATE TABLE `gm` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(24) DEFAULT NULL,
  `pwd` varchar(32) DEFAULT NULL,
  `nickname` varchar(24) DEFAULT NULL,
  `level` smallint(8) DEFAULT NULL,
  `group_id` smallint(3) NOT NULL DEFAULT '1' COMMENT '小组编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`),
  UNIQUE KEY `nickname` (`nickname`)
) ENGINE=InnoDB AUTO_INCREMENT=42 DEFAULT CHARSET=utf8;

/*Table structure for table `gm_add_goods_log` */

DROP TABLE IF EXISTS `gm_add_goods_log`;

CREATE TABLE `gm_add_goods_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `gm_id` int(11) NOT NULL,
  `server_id` smallint(3) NOT NULL,
  `account_id` int(11) NOT NULL,
  `role_id` int(11) NOT NULL,
  `role_name` varchar(50) NOT NULL,
  `goods_id` int(11) NOT NULL,
  `goods_name` varchar(100) DEFAULT NULL,
  `number` int(11) DEFAULT '1' COMMENT '数量',
  `memo` varchar(200) NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `flag` smallint(1) NOT NULL DEFAULT '0' COMMENT '0:未审核  1:审核通过  2:审核不通过',
  `audit_gm_id` int(11) DEFAULT NULL,
  `audit_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=154 DEFAULT CHARSET=utf8;

/*Table structure for table `gm_add_point_log` */

DROP TABLE IF EXISTS `gm_add_point_log`;

CREATE TABLE `gm_add_point_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `gm_id` int(11) NOT NULL,
  `server_id` smallint(3) NOT NULL,
  `account_id` int(11) NOT NULL,
  `role_id` int(11) NOT NULL,
  `role_name` varchar(50) NOT NULL,
  `point` int(9) NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `flag` smallint(1) NOT NULL DEFAULT '0' COMMENT '0:未审核 1:审核通过 2:审核不通过',
  `memo` varchar(200) NOT NULL,
  `audit_gm_id` int(11) DEFAULT NULL,
  `audit_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=77 DEFAULT CHARSET=utf8;

/*Table structure for table `gm_letter` */

DROP TABLE IF EXISTS `gm_letter`;

CREATE TABLE `gm_letter` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `serverID` smallint(3) NOT NULL,
  `sender_role_id` int(11) NOT NULL,
  `content` varchar(1000) NOT NULL,
  `type` smallint(3) NOT NULL,
  `send_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `reply_gm_id` int(11) DEFAULT NULL,
  `reply_content` varchar(1000) DEFAULT NULL,
  `reply_time` timestamp NOT NULL DEFAULT '2011-01-01 00:00:00',
  `status` smallint(2) NOT NULL DEFAULT '0' COMMENT '0:未回复  1:已回复',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4281 DEFAULT CHARSET=utf8;

/*Table structure for table `gm_login_log` */

DROP TABLE IF EXISTS `gm_login_log`;

CREATE TABLE `gm_login_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `gm_id` int(11) NOT NULL,
  `ip` varchar(100) DEFAULT NULL,
  `login_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=223 DEFAULT CHARSET=utf8;

/*Table structure for table `gm_notice` */

DROP TABLE IF EXISTS `gm_notice`;

CREATE TABLE `gm_notice` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `serverID` smallint(3) NOT NULL,
  `gm_id` int(11) NOT NULL,
  `title` varchar(100) DEFAULT NULL,
  `content` varchar(1000) DEFAULT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '2011-01-01 00:00:00',
  `start_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00' COMMENT '开始时间',
  `end_time` timestamp NULL DEFAULT NULL COMMENT '结束时间',
  `interval_time` int(9) DEFAULT NULL COMMENT '间隔时间(毫秒)',
  `times` int(9) DEFAULT NULL COMMENT '公告次数',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=103 DEFAULT CHARSET=utf8;

/*Table structure for table `gm_tools_fun` */

DROP TABLE IF EXISTS `gm_tools_fun`;

CREATE TABLE `gm_tools_fun` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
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
) ENGINE=MyISAM AUTO_INCREMENT=29 DEFAULT CHARSET=utf8;

/*Table structure for table `gm_tools_menu` */

DROP TABLE IF EXISTS `gm_tools_menu`;

CREATE TABLE `gm_tools_menu` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) DEFAULT NULL,
  `sequence` double DEFAULT NULL,
  `is_show` double DEFAULT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  `gm_id` double DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=7 DEFAULT CHARSET=utf8;

/*Table structure for table `index_notice` */

DROP TABLE IF EXISTS `index_notice`;

CREATE TABLE `index_notice` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `server_id` smallint(3) NOT NULL COMMENT '分区ID，0为所有服务器都显示',
  `title` varchar(80) NOT NULL,
  `content` varchar(1000) NOT NULL,
  `is_show` smallint(1) NOT NULL DEFAULT '1' COMMENT '是否显示 1:显示  0:不显示',
  `is_top` smallint(1) NOT NULL DEFAULT '1' COMMENT '是否置顶 0:置顶  1:普通',
  `sequence` int(6) NOT NULL COMMENT '顺序',
  `type` smallint(1) NOT NULL COMMENT '1:公告   2:活动',
  `color` varchar(10) DEFAULT '0x8d5a2d' COMMENT '颜色值',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8;

/*Table structure for table `loading_tip` */

DROP TABLE IF EXISTS `loading_tip`;

CREATE TABLE `loading_tip` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `content` varchar(300) NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8;

/*Table structure for table `login_phone` */

DROP TABLE IF EXISTS `login_phone`;

CREATE TABLE `login_phone` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `phone` varchar(15) NOT NULL DEFAULT '0',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=98205 DEFAULT CHARSET=utf8;

/*Table structure for table `mall_goods_info` */

DROP TABLE IF EXISTS `mall_goods_info`;

CREATE TABLE `mall_goods_info` (
  `id` int(11) DEFAULT NULL,
  `name` varchar(150) DEFAULT NULL,
  `type` int(11) DEFAULT NULL,
  `price` int(11) DEFAULT NULL,
  `goods_type_number` int(11) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=utf8;

/*Table structure for table `moblie_user_download_log` */

DROP TABLE IF EXISTS `moblie_user_download_log`;

CREATE TABLE `moblie_user_download_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `mobile_user_id` varchar(50) DEFAULT NULL COMMENT '从移动获取的userid',
  `download_flag` varchar(30) DEFAULT '0' COMMENT 'hero:下载英雄成功;jiutian:下载九天成功;hero,jiutian:都成功',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8;

/*Table structure for table `modify_player_pro_log` */

DROP TABLE IF EXISTS `modify_player_pro_log`;

CREATE TABLE `modify_player_pro_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `gm_id` int(11) NOT NULL,
  `server_id` smallint(3) NOT NULL,
  `account_id` int(11) NOT NULL,
  `role_id` int(11) NOT NULL,
  `role_name` varchar(50) NOT NULL,
  `level` int(11) DEFAULT '0',
  `money` int(11) DEFAULT '0',
  `lover_value` int(11) DEFAULT '0',
  `skill_point` int(11) DEFAULT '0',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `memo` varchar(200) NOT NULL,
  `flag` smallint(1) NOT NULL DEFAULT '0' COMMENT '0:未审核  1:审核通过  2:审核不通过',
  `audit_gm_id` int(11) DEFAULT NULL,
  `audit_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=167 DEFAULT CHARSET=utf8;

/*Table structure for table `new_player_login_log` */

DROP TABLE IF EXISTS `new_player_login_log`;

CREATE TABLE `new_player_login_log` (
  `id` varchar(20) NOT NULL,
  `step` smallint(1) DEFAULT '0' COMMENT '游戏步骤编号:1:启动;2:注册;3登录;4服务器列表;5角色列表;6进入游戏中',
  `logtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `nid` int(11) NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`nid`)
) ENGINE=InnoDB AUTO_INCREMENT=21519 DEFAULT CHARSET=utf8;

/*Table structure for table `recharge_present_point` */

DROP TABLE IF EXISTS `recharge_present_point`;

CREATE TABLE `recharge_present_point` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `server_id` smallint(3) NOT NULL DEFAULT '0',
  `price` int(6) NOT NULL COMMENT '充值的金额',
  `present_point` int(11) NOT NULL COMMENT '赠送的点数',
  `start_time` timestamp NULL DEFAULT NULL COMMENT '活动开始时间',
  `end_time` timestamp NULL DEFAULT '0000-00-00 00:00:00' COMMENT '活动结束时间',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8;

/*Table structure for table `role` */

DROP TABLE IF EXISTS `role`;

CREATE TABLE `role` (
  `account_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `nickname` varchar(24) NOT NULL,
  `sequence` smallint(6) NOT NULL,
  `server_id` smallint(6) NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`,`server_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*Table structure for table `role_black` */

DROP TABLE IF EXISTS `role_black`;

CREATE TABLE `role_black` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) NOT NULL,
  `gm_id` int(11) NOT NULL,
  `serverID` smallint(3) NOT NULL,
  `user_id` int(11) NOT NULL,
  `nickname` varchar(24) NOT NULL,
  `keep_time` smallint(6) DEFAULT NULL,
  `start_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `end_time` timestamp NOT NULL DEFAULT '1980-01-01 00:00:00',
  `memo` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

/*Table structure for table `service_type` */

DROP TABLE IF EXISTS `service_type`;

CREATE TABLE `service_type` (
  `id` double DEFAULT NULL,
  `name` varchar(150) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=utf8;

/*Table structure for table `sms_fee_ini` */

DROP TABLE IF EXISTS `sms_fee_ini`;

CREATE TABLE `sms_fee_ini` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) NOT NULL,
  `role_id` int(11) NOT NULL,
  `trans_id` varchar(50) NOT NULL,
  `mobile_user_id` varchar(50) DEFAULT NULL,
  `sum_price` int(11) DEFAULT NULL,
  `server_id` smallint(3) NOT NULL,
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=114 DEFAULT CHARSET=utf8;

/*Table structure for table `szf_chargeup` */

DROP TABLE IF EXISTS `szf_chargeup`;

CREATE TABLE `szf_chargeup` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `game_id` smallint(3) NOT NULL,
  `server_id` smallint(3) NOT NULL,
  `account_id` int(11) NOT NULL COMMENT '当前充值的账号ID',
  `role_id` int(11) NOT NULL COMMENT '当前充值的角色ID',
  `trans_id` varchar(50) NOT NULL COMMENT '服务器生成的流水号',
  `order_id` varchar(50) DEFAULT NULL COMMENT '计费平台同步返回的订单号',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `result` smallint(1) DEFAULT NULL COMMENT '异步返回的结果 1:成功 0:失败',
  `flag` smallint(1) DEFAULT NULL COMMENT '是否已经给服务器返回 1:已返回  2:未返回',
  `point` int(11) DEFAULT '0',
  `type` smallint(1) DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=94 DEFAULT CHARSET=utf8;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
