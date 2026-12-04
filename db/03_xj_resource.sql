/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 50726
 Source Host           : localhost:3306
 Source Schema         : xj_resource

 Target Server Type    : MySQL
 Target Server Version : 50726
 File Encoding         : 65001

 Date: 11/01/2021 20:48:58
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for clother
-- ----------------------------
DROP TABLE IF EXISTS `clother`;
CREATE TABLE `clother`  (
  `id` double NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `type` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `trait` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `needLevel` double NULL DEFAULT NULL,
  `bindType` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `sellable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `exchangeable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `bodyPart` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `price` double NULL DEFAULT NULL,
  `durability` double NULL DEFAULT NULL,
  `repairable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `defense` double NULL DEFAULT NULL,
  `miniImageID` double NULL DEFAULT NULL,
  `equipmentImageID` double NULL DEFAULT NULL,
  `animationID` double NULL DEFAULT NULL,
  `isDistinguish` double NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for glove
-- ----------------------------
DROP TABLE IF EXISTS `glove`;
CREATE TABLE `glove`  (
  `id` double NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `type` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `trait` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `needLevel` double NULL DEFAULT NULL,
  `bindType` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `sellable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `exchangeable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `bodyPart` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `price` double NULL DEFAULT NULL,
  `durability` double NULL DEFAULT NULL,
  `repairable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `defense` double NULL DEFAULT NULL,
  `miniImageID` double NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for hat
-- ----------------------------
DROP TABLE IF EXISTS `hat`;
CREATE TABLE `hat`  (
  `id` double NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `type` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `trait` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `needLevel` double NULL DEFAULT NULL,
  `bindType` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `sellable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `exchangeable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `bodyPart` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `price` double NULL DEFAULT NULL,
  `durability` double NULL DEFAULT NULL,
  `repairable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `defense` double NULL DEFAULT NULL,
  `miniImageID` double NULL DEFAULT NULL,
  `equipmentImageID` double NULL DEFAULT NULL,
  `animationID` double NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for monster
-- ----------------------------
DROP TABLE IF EXISTS `monster`;
CREATE TABLE `monster`  (
  `id` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `level` double NULL DEFAULT NULL,
  `vocation` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `type` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `activeOrPassive` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `existsTime` double NULL DEFAULT NULL,
  `isInDungeon` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `normalOrBoss` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `atkRange` double NULL DEFAULT NULL,
  `immobilityTime` double NULL DEFAULT NULL,
  `strength` double NULL DEFAULT NULL,
  `agility` double NULL DEFAULT NULL,
  `stamina` double NULL DEFAULT NULL,
  `inte` double NULL DEFAULT NULL,
  `spirit` double NULL DEFAULT NULL,
  `lucky` double NULL DEFAULT NULL,
  `defense` double NULL DEFAULT NULL,
  `sanctity` double NULL DEFAULT NULL,
  `umbra` double NULL DEFAULT NULL,
  `fire` double NULL DEFAULT NULL,
  `water` double NULL DEFAULT NULL,
  `soil` double NULL DEFAULT NULL,
  `minPhysicsAttack` double NULL DEFAULT NULL,
  `maxPhysicsAttack` double NULL DEFAULT NULL,
  `aiID` double NULL DEFAULT NULL,
  `money` double NULL DEFAULT NULL,
  `retime` double NULL DEFAULT NULL,
  `faceID` double NULL DEFAULT NULL,
  `animationID` double NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for necklare
-- ----------------------------
DROP TABLE IF EXISTS `necklare`;
CREATE TABLE `necklare`  (
  `id` double NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `type` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `trait` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `needLevel` double NULL DEFAULT NULL,
  `bindType` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `sellable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `exchangeable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `bodyPart` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `price` double NULL DEFAULT NULL,
  `durability` double NULL DEFAULT NULL,
  `repairable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `sanctity` double NULL DEFAULT NULL,
  `umbra` double NULL DEFAULT NULL,
  `fire` double NULL DEFAULT NULL,
  `water` double NULL DEFAULT NULL,
  `soil` double NULL DEFAULT NULL,
  `miniImageID` double NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for receive_gift_account
-- ----------------------------
DROP TABLE IF EXISTS `receive_gift_account`;
CREATE TABLE `receive_gift_account`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `receive_account_id` int(11) NULL DEFAULT NULL,
  `key_number` varchar(8) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `created` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 573 CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for receive_gift_for_key_number
-- ----------------------------
DROP TABLE IF EXISTS `receive_gift_for_key_number`;
CREATE TABLE `receive_gift_for_key_number`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `key_number` varchar(8) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `created` datetime(0) NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8 COLLATE utf8_bin NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for shoes
-- ----------------------------
DROP TABLE IF EXISTS `shoes`;
CREATE TABLE `shoes`  (
  `id` double NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `type` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `trait` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `needLevel` double NULL DEFAULT NULL,
  `bindType` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `sellable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `exchangeable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `bodyPart` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `price` double NULL DEFAULT NULL,
  `durability` double NULL DEFAULT NULL,
  `repairable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `defense` double NULL DEFAULT NULL,
  `miniImageID` double NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for test
-- ----------------------------
DROP TABLE IF EXISTS `test`;
CREATE TABLE `test`  (
  `ID` int(11) NOT NULL AUTO_INCREMENT,
  `mapID` int(11) NULL DEFAULT NULL,
  `cellX` int(11) NULL DEFAULT NULL,
  `cellY` int(11) NULL DEFAULT NULL,
  `name` text CHARACTER SET utf8 COLLATE utf8_bin NULL,
  `desc` text CHARACTER SET utf8 COLLATE utf8_bin NULL,
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 259 CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for weapon
-- ----------------------------
DROP TABLE IF EXISTS `weapon`;
CREATE TABLE `weapon`  (
  `id` double NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `type` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `trait` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `needLevel` double NULL DEFAULT NULL,
  `bindType` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `sellable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `exchangeable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `price` double NULL DEFAULT NULL,
  `atkRange` double NULL DEFAULT NULL,
  `durability` double NULL DEFAULT NULL,
  `repairable` varchar(100) CHARACTER SET utf8 COLLATE utf8_bin NULL DEFAULT NULL,
  `immobilityTime` double NULL DEFAULT NULL,
  `minPhysicsAttack` double NULL DEFAULT NULL,
  `maxPhysicsAttack` double NULL DEFAULT NULL,
  `miniImageID` double NULL DEFAULT NULL,
  `equipmentImageID` double NULL DEFAULT NULL,
  `animationID` double NULL DEFAULT NULL,
  `weaponLight` double NULL DEFAULT NULL,
  `lightAnimation` double NULL DEFAULT NULL
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_bin ROW_FORMAT = COMPACT;

SET FOREIGN_KEY_CHECKS = 1;
