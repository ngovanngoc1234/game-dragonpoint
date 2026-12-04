/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 50726
 Source Host           : localhost:3306
 Source Schema         : xj_gameserver_9

 Target Server Type    : MySQL
 Target Server Version : 50726
 File Encoding         : 65001

 Date: 11/01/2021 20:48:51
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for auction
-- ----------------------------
DROP TABLE IF EXISTS `auction`;
CREATE TABLE `auction`  (
  `auction_id` int(11) NOT NULL,
  `goods_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `nickname` varchar(11) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `enhance_level` smallint(6) NULL DEFAULT 0,
  `num` smallint(6) NULL DEFAULT 1,
  `price` int(11) NOT NULL,
  `type` smallint(6) NOT NULL,
  `begin_time` bigint(20) NOT NULL,
  PRIMARY KEY (`auction_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for big_tonic_ball
-- ----------------------------
DROP TABLE IF EXISTS `big_tonic_ball`;
CREATE TABLE `big_tonic_ball`  (
  `single_goods_id` int(10) NULL DEFAULT NULL,
  `tonic_id` int(15) NULL DEFAULT NULL,
  `surplus_point` int(8) NULL DEFAULT NULL,
  `type` int(2) NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for cd
-- ----------------------------
DROP TABLE IF EXISTS `cd`;
CREATE TABLE `cd`  (
  `user_id` int(11) NOT NULL,
  `cd_type` int(11) NOT NULL,
  `cd_time` int(11) NOT NULL DEFAULT 0,
  `cd_maxtime` int(11) NOT NULL DEFAULT 0
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for charge_up
-- ----------------------------
DROP TABLE IF EXISTS `charge_up`;
CREATE TABLE `charge_up`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `paytype` smallint(3) NOT NULL COMMENT '1:神州付  2:网游',
  `rechargetype` smallint(1) NULL DEFAULT 1 COMMENT '1:自己充值  2:给别人充值',
  `other_account_id` int(11) NULL DEFAULT NULL COMMENT '其它人的账号ID',
  `other_user_id` int(11) NULL DEFAULT NULL COMMENT '其它人的角色ID',
  `trans_id` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '服务器产生的唯一流水号',
  `status_code` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '同步返回的状态码',
  `status_result` int(1) NULL DEFAULT NULL COMMENT '同步返回的结果 0:成功  1:失败',
  `price` int(11) NULL DEFAULT NULL COMMENT '金钱',
  `rechargetime` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `result` smallint(1) NULL DEFAULT NULL COMMENT '充值结果 1：支付成功 0：支付失败',
  `result_time` timestamp(0) NULL DEFAULT '2000-01-01 00:00:00',
  `order_id` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '计费平台返回的订单号',
  `fpcode` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for chat_black
-- ----------------------------
DROP TABLE IF EXISTS `chat_black`;
CREATE TABLE `chat_black`  (
  `user_id` int(11) NOT NULL,
  `nickname` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `keep_time` smallint(6) NULL DEFAULT NULL,
  `start_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `end_time` timestamp(0) NOT NULL DEFAULT '1980-01-01 00:00:00'
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for dungeon_history
-- ----------------------------
DROP TABLE IF EXISTS `dungeon_history`;
CREATE TABLE `dungeon_history`  (
  `history_id` int(4) NOT NULL,
  `dungeon_id` int(4) NOT NULL,
  `pattern` smallint(6) NOT NULL,
  `type` smallint(6) NOT NULL,
  `death_boss_list` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `include_player_list` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `build_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`history_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for equipment_instance
-- ----------------------------
DROP TABLE IF EXISTS `equipment_instance`;
CREATE TABLE `equipment_instance`  (
  `instance_id` int(11) NOT NULL,
  `equipment_id` int(11) NOT NULL,
  `creator_user_id` int(11) NOT NULL,
  `owner_user_id` int(11) NOT NULL,
  `current_durability` int(11) NOT NULL,
  `generic_enhance_desc` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '',
  `bloody_enhance_desc` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '',
  `be_sealed` smallint(1) NULL DEFAULT 0,
  `bind` smallint(1) NULL DEFAULT 0,
  `owner_type` smallint(1) NULL DEFAULT 1,
  PRIMARY KEY (`instance_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for gather
-- ----------------------------
DROP TABLE IF EXISTS `gather`;
CREATE TABLE `gather`  (
  `userid` int(11) NOT NULL,
  `gather_type` smallint(6) NULL DEFAULT 1,
  `lvl` smallint(6) NULL DEFAULT 1,
  `lvl_point` int(11) NULL DEFAULT 0,
  PRIMARY KEY (`userid`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for gather_list
-- ----------------------------
DROP TABLE IF EXISTS `gather_list`;
CREATE TABLE `gather_list`  (
  `userid` int(11) NOT NULL,
  `ind` smallint(6) NOT NULL,
  `soulid` int(11) NOT NULL,
  `num` smallint(6) NULL DEFAULT 1
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for gather_refineds
-- ----------------------------
DROP TABLE IF EXISTS `gather_refineds`;
CREATE TABLE `gather_refineds`  (
  `userid` int(11) NOT NULL,
  `refinedid` int(11) NOT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for guild
-- ----------------------------
DROP TABLE IF EXISTS `guild`;
CREATE TABLE `guild`  (
  `id` int(11) NOT NULL,
  `name` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `level` int(2) NULL DEFAULT 1,
  `president_user_id` int(11) NOT NULL,
  `create_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` timestamp(0) NOT NULL DEFAULT '2000-01-01 00:00:00',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for guild_fight
-- ----------------------------
DROP TABLE IF EXISTS `guild_fight`;
CREATE TABLE `guild_fight`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `guild_id` int(11) NULL DEFAULT NULL,
  `register_date` datetime(0) NULL DEFAULT NULL,
  `user_register` int(11) NULL DEFAULT NULL,
  `created` datetime(0) NULL DEFAULT NULL,
  `isDone` bit(1) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for guild_map_fight
-- ----------------------------
DROP TABLE IF EXISTS `guild_map_fight`;
CREATE TABLE `guild_map_fight`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `map_id` int(11) NULL DEFAULT NULL,
  `guild_id` int(11) NULL DEFAULT NULL,
  `created` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for guild_member
-- ----------------------------
DROP TABLE IF EXISTS `guild_member`;
CREATE TABLE `guild_member`  (
  `guild_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `name` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `rank` smallint(1) NOT NULL,
  `create_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `update_time` timestamp(0) NOT NULL DEFAULT '2000-01-01 00:00:00',
  UNIQUE INDEX `user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for guild_reward_player
-- ----------------------------
DROP TABLE IF EXISTS `guild_reward_player`;
CREATE TABLE `guild_reward_player`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `player_id` int(11) NULL DEFAULT NULL,
  `guild_id` int(11) NULL DEFAULT NULL,
  `created` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for guild_win
-- ----------------------------
DROP TABLE IF EXISTS `guild_win`;
CREATE TABLE `guild_win`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `date` datetime(0) NULL DEFAULT NULL,
  `winner_guild_id` int(11) NULL DEFAULT NULL,
  `lose_guild_id` int(11) NULL DEFAULT NULL,
  `created` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for letter
-- ----------------------------
DROP TABLE IF EXISTS `letter`;
CREATE TABLE `letter`  (
  `letter_id` int(11) NOT NULL,
  `title` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `sender` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `receiver_uid` int(11) NOT NULL,
  `receiver` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `content` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `send_time` bigint(20) NOT NULL,
  `isread` smallint(6) NULL DEFAULT 0,
  `issave` smallint(6) NULL DEFAULT 0,
  `type` smallint(1) NULL DEFAULT 1 COMMENT '0:系统 1:普通',
  PRIMARY KEY (`letter_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for lover
-- ----------------------------
DROP TABLE IF EXISTS `lover`;
CREATE TABLE `lover`  (
  `roleA` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `roleB` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `success` smallint(6) NULL DEFAULT 0,
  `register_date` datetime(0) NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for mail
-- ----------------------------
DROP TABLE IF EXISTS `mail`;
CREATE TABLE `mail`  (
  `mail_id` int(11) NOT NULL,
  `receiver_uid` int(11) NOT NULL,
  `receiver` varchar(12) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `sender` varchar(12) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `type` smallint(1) NULL DEFAULT 0,
  `money` int(11) NULL DEFAULT 0,
  `freight_point` int(11) NULL DEFAULT 0,
  `goods_id` int(11) NULL DEFAULT 0,
  `number` smallint(1) NULL DEFAULT 0,
  `content` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `title` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `read_finish` smallint(1) NULL DEFAULT 0,
  `mail_date` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `social` smallint(2) NULL DEFAULT 3,
  PRIMARY KEY (`mail_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for manuf
-- ----------------------------
DROP TABLE IF EXISTS `manuf`;
CREATE TABLE `manuf`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `userid` int(11) NOT NULL,
  `manuf_type` smallint(6) NULL DEFAULT 1,
  `lvl` smallint(6) NULL DEFAULT 1,
  `lvl_point` int(11) NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for manuf_list
-- ----------------------------
DROP TABLE IF EXISTS `manuf_list`;
CREATE TABLE `manuf_list`  (
  `userid` int(11) NOT NULL,
  `manufid` int(11) NOT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for master_apprentice
-- ----------------------------
DROP TABLE IF EXISTS `master_apprentice`;
CREATE TABLE `master_apprentice`  (
  `apprentice_user_id` int(4) NOT NULL,
  `apprentice_name` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `master_user_id` int(4) NOT NULL,
  `master_name` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `teach_times` smallint(1) NULL DEFAULT 0,
  `level_of_last_teach` smallint(2) NULL DEFAULT 0,
  PRIMARY KEY (`apprentice_user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for pet
-- ----------------------------
DROP TABLE IF EXISTS `pet`;
CREATE TABLE `pet`  (
  `user_id` int(11) NOT NULL,
  `pet_id` int(11) NOT NULL,
  `status` smallint(2) NULL DEFAULT 0,
  `get_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `kind` smallint(1) NULL DEFAULT NULL,
  `stage` smallint(1) NULL DEFAULT 0,
  `type` smallint(1) NULL DEFAULT 0,
  `color` smallint(2) NULL DEFAULT 1,
  `fun` smallint(2) NULL DEFAULT 0,
  `curr_fight_point` int(5) NULL DEFAULT 0,
  `curr_evolve_point` int(5) NULL DEFAULT 0,
  `curr_herb_point` int(5) NULL DEFAULT 0,
  `curr_carn_point` int(5) NULL DEFAULT 0,
  `total_online_time` int(11) NULL DEFAULT 0,
  `health_time` int(3) NULL DEFAULT 0,
  `level` int(3) NULL DEFAULT 0,
  `curr_level_time` int(5) NULL DEFAULT 0,
  `born_from` smallint(1) NULL DEFAULT 1,
  `bind` smallint(1) NULL DEFAULT 1,
  `feeding` int(5) NULL DEFAULT 0,
  `mp` int(11) NULL DEFAULT NULL,
  `rage` int(11) NULL DEFAULT NULL,
  `wit` int(11) NULL DEFAULT NULL,
  `agile` int(11) NULL DEFAULT NULL,
  `grow_exp` int(11) NULL DEFAULT NULL,
  `fight_exp` int(11) NULL DEFAULT NULL,
  `equip_1` int(11) NULL DEFAULT NULL,
  `equip_2` int(11) NULL DEFAULT NULL,
  `equip_3` int(11) NULL DEFAULT NULL,
  `equip_4` int(11) NULL DEFAULT NULL,
  `equip_5` int(11) NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for pet_per_card
-- ----------------------------
DROP TABLE IF EXISTS `pet_per_card`;
CREATE TABLE `pet_per_card`  (
  `single_goods_id` int(10) NULL DEFAULT NULL,
  `card_id` int(15) NULL DEFAULT NULL,
  `surplus_point` int(5) NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for pet_skill
-- ----------------------------
DROP TABLE IF EXISTS `pet_skill`;
CREATE TABLE `pet_skill`  (
  `pet_id` int(11) NULL DEFAULT NULL,
  `skill_id` int(11) NULL DEFAULT NULL,
  `trace_cd_time` int(2) NULL DEFAULT 0
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player
-- ----------------------------
DROP TABLE IF EXISTS `player`;
CREATE TABLE `player`  (
  `user_id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) NOT NULL,
  `server_id` smallint(6) NOT NULL,
  `nickname` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `sex` smallint(6) NOT NULL,
  `clan` smallint(6) NOT NULL,
  `vocation` smallint(6) NOT NULL,
  `lvl` smallint(6) NULL DEFAULT 1,
  `money` int(11) NULL DEFAULT 100,
  `exp` int(11) NULL DEFAULT 0,
  `hp` int(11) NOT NULL DEFAULT 0,
  `mp` int(11) NOT NULL DEFAULT 0,
  `novice` smallint(6) NULL DEFAULT 1,
  `where_id` int(11) NOT NULL,
  `home_id` int(11) NOT NULL,
  `where_x` smallint(6) NOT NULL,
  `where_y` smallint(6) NOT NULL,
  `bag_size` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '16&16&16&16',
  `auto_sell_trait` smallint(2) NULL DEFAULT 1,
  `total_play_time` int(11) NULL DEFAULT 0,
  `last_login_time` timestamp(0) NULL DEFAULT '1980-01-01 00:00:00',
  `last_logout_time` timestamp(0) NOT NULL DEFAULT '1980-01-01 00:00:00',
  `msisdn` varchar(12) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0',
  `create_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `surplus_skill_point` int(4) NULL DEFAULT 0,
  `hairdo` int(4) NOT NULL DEFAULT 0,
  `left_master_time` timestamp(0) NOT NULL DEFAULT '2011-01-01 00:00:00',
  `lover_value` int(11) NULL DEFAULT 0,
  `world_chat_time` bigint(20) NOT NULL DEFAULT 0,
  `clan_chat_time` bigint(20) NOT NULL DEFAULT 0,
  `heaven_book_1` int(11) NULL DEFAULT 0,
  `heaven_book_2` int(11) NULL DEFAULT 0,
  `heaven_book_3` int(11) NULL DEFAULT 0,
  `last_receive_gift` int(3) NULL DEFAULT NULL,
  `power_value` int(11) NULL DEFAULT 0,
  `receive_repeate_task_times` int(3) NOT NULL DEFAULT 0 COMMENT '当天接收的循环任务次数',
  `reincarnated` int(11) NULL DEFAULT 0,
  `danh_hieu` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '',
  PRIMARY KEY (`user_id`, `receive_repeate_task_times`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1416 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_bak
-- ----------------------------
DROP TABLE IF EXISTS `player_bak`;
CREATE TABLE `player_bak`  (
  `user_id` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` int(11) NOT NULL,
  `server_id` smallint(6) NOT NULL,
  `nickname` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `sex` smallint(6) NOT NULL,
  `clan` smallint(6) NOT NULL,
  `vocation` smallint(6) NOT NULL,
  `lvl` smallint(6) NULL DEFAULT 1,
  `money` int(11) NULL DEFAULT 100,
  `exp` int(11) NULL DEFAULT 0,
  `hp` int(11) NOT NULL DEFAULT 0,
  `mp` int(11) NOT NULL DEFAULT 0,
  `novice` smallint(6) NULL DEFAULT 1,
  `where_id` int(11) NOT NULL,
  `home_id` int(11) NOT NULL,
  `where_x` smallint(6) NOT NULL,
  `where_y` smallint(6) NOT NULL,
  `bag_size` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '16&16&16&16',
  `auto_sell_trait` smallint(2) NULL DEFAULT 1,
  `total_play_time` int(11) NULL DEFAULT 0,
  `last_login_time` timestamp(0) NULL DEFAULT '1980-01-01 00:00:00',
  `last_logout_time` timestamp(0) NOT NULL DEFAULT '1980-01-01 00:00:00',
  `msisdn` varchar(12) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '0',
  `create_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `surplus_skill_point` int(4) NULL DEFAULT 0,
  `hairdo` int(4) NOT NULL DEFAULT 0,
  `left_master_time` timestamp(0) NOT NULL DEFAULT '2011-01-01 00:00:00',
  `lover_value` int(11) NULL DEFAULT 0,
  `world_chat_time` bigint(20) NOT NULL DEFAULT 0,
  `clan_chat_time` bigint(20) NOT NULL DEFAULT 0,
  `heaven_book_1` int(11) NULL DEFAULT 0,
  `heaven_book_2` int(11) NULL DEFAULT 0,
  `heaven_book_3` int(11) NULL DEFAULT 0,
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_carry_equipment
-- ----------------------------
DROP TABLE IF EXISTS `player_carry_equipment`;
CREATE TABLE `player_carry_equipment`  (
  `instance_id` int(11) NOT NULL,
  `user_id` int(11) NULL DEFAULT NULL,
  `container_type` smallint(6) NULL DEFAULT 1,
  `package_index` smallint(6) NULL DEFAULT -1,
  PRIMARY KEY (`instance_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_completed_task
-- ----------------------------
DROP TABLE IF EXISTS `player_completed_task`;
CREATE TABLE `player_completed_task`  (
  `user_id` int(11) NOT NULL DEFAULT 0,
  `task_id` int(11) NOT NULL,
  PRIMARY KEY (`user_id`, `task_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_effect
-- ----------------------------
DROP TABLE IF EXISTS `player_effect`;
CREATE TABLE `player_effect`  (
  `user_id` int(11) NOT NULL,
  `effect_id` int(11) NOT NULL,
  `keepTime` int(11) NOT NULL DEFAULT 0,
  `again` int(11) NOT NULL DEFAULT 0
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_exsits_task
-- ----------------------------
DROP TABLE IF EXISTS `player_exsits_task`;
CREATE TABLE `player_exsits_task`  (
  `user_id` int(11) NOT NULL DEFAULT 0,
  `task_id` int(11) NOT NULL,
  `task_target1_id` int(11) NULL DEFAULT 0,
  `task_target1_number` smallint(6) NULL DEFAULT 0,
  `task_target2_id` int(11) NULL DEFAULT 0,
  `task_target2_number` smallint(6) NULL DEFAULT 0,
  `task_target3_id` int(11) NULL DEFAULT 0,
  `task_target3_number` smallint(6) NULL DEFAULT 0,
  `task_target4_id` int(11) NULL DEFAULT 0,
  `task_target4_number` smallint(6) NULL DEFAULT 0,
  `task_target5_id` int(11) NULL DEFAULT 0,
  `task_target5_number` smallint(6) NULL DEFAULT 0,
  PRIMARY KEY (`user_id`, `task_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_recharge_reward
-- ----------------------------
DROP TABLE IF EXISTS `player_recharge_reward`;
CREATE TABLE `player_recharge_reward`  (
  `user_id` int(11) NULL DEFAULT NULL,
  `account_id` int(11) NULL DEFAULT NULL,
  `nickname` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `reward_special_item` int(11) NULL DEFAULT NULL,
  `money_recharge` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `is_reward` bit(1) NULL DEFAULT NULL,
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `reward_special_item_sai_hau` int(11) NULL DEFAULT NULL,
  `reward_special_item_phap_su` int(11) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 49 CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_shortcut_key
-- ----------------------------
DROP TABLE IF EXISTS `player_shortcut_key`;
CREATE TABLE `player_shortcut_key`  (
  `user_id` int(11) NOT NULL,
  `shortcut_key` varchar(400) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_single_goods
-- ----------------------------
DROP TABLE IF EXISTS `player_single_goods`;
CREATE TABLE `player_single_goods`  (
  `user_id` int(11) NOT NULL,
  `goods_type` smallint(6) NOT NULL,
  `goods_id` int(11) NOT NULL,
  `goods_number` smallint(6) NOT NULL,
  `package_index` smallint(6) NOT NULL,
  `id` int(11) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_skill
-- ----------------------------
DROP TABLE IF EXISTS `player_skill`;
CREATE TABLE `player_skill`  (
  `user_id` int(11) NOT NULL,
  `skill_id` int(11) NOT NULL,
  `trace_cd_time` int(11) NULL DEFAULT 0
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_time_info
-- ----------------------------
DROP TABLE IF EXISTS `player_time_info`;
CREATE TABLE `player_time_info`  (
  `user_id` int(4) NOT NULL,
  `exp_book_time_total` bigint(20) NULL DEFAULT 0,
  `hunt_exp_book_time_total` bigint(20) NULL DEFAULT 0,
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for pvp
-- ----------------------------
DROP TABLE IF EXISTS `pvp`;
CREATE TABLE `pvp`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `winner_user_id` int(11) NOT NULL,
  `winner_vocation` smallint(6) NOT NULL,
  `failer_user_id` int(11) NOT NULL,
  `failer_vocation` smallint(6) NOT NULL,
  `create_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 387 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for receive_gift_for_key_number
-- ----------------------------
DROP TABLE IF EXISTS `receive_gift_for_key_number`;
CREATE TABLE `receive_gift_for_key_number`  (
  `id` int(11) NOT NULL,
  `key_number` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for reincarnated
-- ----------------------------
DROP TABLE IF EXISTS `reincarnated`;
CREATE TABLE `reincarnated`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `good_id` int(11) NULL DEFAULT NULL,
  `reincarnated_time` int(11) NULL DEFAULT NULL,
  `need_level` int(11) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for reincarnated_player
-- ----------------------------
DROP TABLE IF EXISTS `reincarnated_player`;
CREATE TABLE `reincarnated_player`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `player_id` int(11) NULL DEFAULT NULL,
  `reincarnated_time` int(11) NULL DEFAULT NULL,
  `created` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for repeate_task_tools
-- ----------------------------
DROP TABLE IF EXISTS `repeate_task_tools`;
CREATE TABLE `repeate_task_tools`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `goods_id` int(11) NOT NULL,
  `max_times` int(6) NULL DEFAULT NULL COMMENT '该道具可使用的最多次数',
  `create_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 81 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for social
-- ----------------------------
DROP TABLE IF EXISTS `social`;
CREATE TABLE `social`  (
  `user_id` int(11) NOT NULL,
  `member_user_id` int(11) NOT NULL,
  `member_name` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `social_type` smallint(6) NOT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for sports_point
-- ----------------------------
DROP TABLE IF EXISTS `sports_point`;
CREATE TABLE `sports_point`  (
  `user_id` int(11) NOT NULL,
  `c_y` smallint(6) NULL DEFAULT 1000,
  `y_l` smallint(6) NULL DEFAULT 1000,
  `t_y` smallint(6) NULL DEFAULT 1000,
  `s_w` smallint(6) NULL DEFAULT 1000,
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for store_goods
-- ----------------------------
DROP TABLE IF EXISTS `store_goods`;
CREATE TABLE `store_goods`  (
  `user_id` int(4) NOT NULL,
  `grid_index` smallint(1) NOT NULL,
  `goods_type` smallint(1) NOT NULL,
  `goods_id` int(4) NOT NULL,
  `number` smallint(2) NULL DEFAULT 1,
  `sale_price` int(4) NOT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for stroage
-- ----------------------------
DROP TABLE IF EXISTS `stroage`;
CREATE TABLE `stroage`  (
  `nickname` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `index_id` smallint(6) NOT NULL,
  `goods_id` int(11) NOT NULL,
  `goods_num` smallint(6) NOT NULL,
  `goods_type` smallint(6) NOT NULL,
  `single_goods_id` int(11) NULL DEFAULT 0
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for stroage_lvl
-- ----------------------------
DROP TABLE IF EXISTS `stroage_lvl`;
CREATE TABLE `stroage_lvl`  (
  `nickname` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `lvl` smallint(6) NOT NULL DEFAULT 0
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for temp_guild
-- ----------------------------
DROP TABLE IF EXISTS `temp_guild`;
CREATE TABLE `temp_guild`  (
  `id` int(11) NULL DEFAULT NULL,
  `name` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `level` int(2) NULL DEFAULT NULL,
  `president_user_id` int(11) NULL DEFAULT NULL,
  `create_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `update_time` timestamp(0) NOT NULL DEFAULT '2000-01-01 00:00:00',
  `serverid` smallint(6) NULL DEFAULT NULL,
  `oldid` int(11) NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for user_consume_log
-- ----------------------------
DROP TABLE IF EXISTS `user_consume_log`;
CREATE TABLE `user_consume_log`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `create_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `game_id` smallint(3) NOT NULL,
  `user_id` int(11) NOT NULL,
  `server_id` smallint(3) NOT NULL,
  `role_id` int(11) NOT NULL,
  `channel_id` int(6) NOT NULL,
  `type` smallint(3) NOT NULL,
  `goods_id` int(11) NOT NULL,
  `point` int(11) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for user_pay_log
-- ----------------------------
DROP TABLE IF EXISTS `user_pay_log`;
CREATE TABLE `user_pay_log`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `paytrans_id` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `create_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `update_time` timestamp(0) NOT NULL DEFAULT '2000-01-01 00:00:00',
  `game_id` smallint(3) NOT NULL,
  `user_id` int(11) NOT NULL,
  `pseudo_code` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `server_id` smallint(3) NOT NULL,
  `role_id` int(11) NOT NULL,
  `channel_id` int(6) NOT NULL,
  `type` smallint(3) NOT NULL,
  `goods_id` int(11) NOT NULL,
  `point` int(11) NOT NULL,
  `status` int(11) NOT NULL,
  `szf_status` int(11) NOT NULL,
  `pay_type` smallint(4) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for weapon_rank
-- ----------------------------
DROP TABLE IF EXISTS `weapon_rank`;
CREATE TABLE `weapon_rank`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `equipment_id` int(11) NOT NULL,
  `owner_name` varchar(12) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `generic_enhance_desc` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '',
  `bloody_enhance_desc` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `exist_seal` tinyint(1) NULL DEFAULT 0,
  `overdue` smallint(6) NULL DEFAULT 0,
  `rank_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for wedding
-- ----------------------------
DROP TABLE IF EXISTS `wedding`;
CREATE TABLE `wedding`  (
  `wed_date` date NULL DEFAULT NULL,
  `user_name` varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

SET FOREIGN_KEY_CHECKS = 1;
