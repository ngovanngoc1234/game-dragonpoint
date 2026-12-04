-- Them 3 ban Chuy + 3 ban Phap Bao cho RubiLucSi (user_id 1052).
-- Moi loai co 3 muc phat sang 9/10/11; ca 12 lo deu hoan tat (+12).
-- Chay sau 11_rubi_lucsi_saihau.sql; INSERT IGNORE de co the chay lai an toan.
SET NAMES utf8mb4;
USE xj_gameserver_9;

-- Chuyen nhan vat sang Phu Thuy co ban va thay bo ky nang Luc Si.
UPDATE `player` SET `vocation` = 4 WHERE `user_id` = 1052 AND `nickname` = 'RubiLucSi';
DELETE FROM `player_skill` WHERE `user_id` = 1052;
INSERT INTO `player_skill` (`user_id`, `skill_id`, `trace_cd_time`) VALUES
(1052, 27735, 0),
(1052, 27754, 0),
(1052, 27770, 0),
(1052, 27781, 0),
(1052, 27802, 0),
(1052, 27818, 0),
(1052, 27834, 0),
(1052, 27850, 0),
(1052, 27861, 0),
(1052, 27882, 0),
(1052, 28423, 0);

INSERT IGNORE INTO `equipment_instance`
  (`instance_id`, `equipment_id`, `creator_user_id`, `owner_user_id`, `current_durability`,
   `generic_enhance_desc`, `bloody_enhance_desc`, `be_sealed`, `bind`, `owner_type`) VALUES
(1900001000, 1112153, 1052, 1052, 210, '3#3#3#3#3#3#3#3#3#2#2#2', '', 0, 1, 1),
(1900001001, 1112153, 1052, 1052, 210, '3#3#3#3#3#3#3#3#3#3#2#2', '', 0, 1, 1),
(1900001002, 1112153, 1052, 1052, 210, '3#3#3#3#3#3#3#3#3#3#3#2', '', 0, 1, 1),
(1900001003, 1403128, 1052, 1052, 204, '3#3#3#3#3#3#3#3#3#2#2#2', '', 0, 1, 1),
(1900001004, 1403128, 1052, 1052, 204, '3#3#3#3#3#3#3#3#3#3#2#2', '', 0, 1, 1),
(1900001005, 1403128, 1052, 1052, 204, '3#3#3#3#3#3#3#3#3#3#3#2', '', 0, 1, 1);

UPDATE `equipment_instance`
SET `equipment_id` = CASE `instance_id`
  WHEN 1900001000 THEN 1112153
  WHEN 1900001001 THEN 1112153
  WHEN 1900001002 THEN 1112153
  WHEN 1900001003 THEN 1403128
  WHEN 1900001004 THEN 1403128
  WHEN 1900001005 THEN 1403128
END,
`generic_enhance_desc` = CASE `instance_id`
  WHEN 1900001000 THEN '3#3#3#3#3#3#3#3#3#2#2#2'
  WHEN 1900001001 THEN '3#3#3#3#3#3#3#3#3#3#2#2'
  WHEN 1900001002 THEN '3#3#3#3#3#3#3#3#3#3#3#2'
  WHEN 1900001003 THEN '3#3#3#3#3#3#3#3#3#2#2#2'
  WHEN 1900001004 THEN '3#3#3#3#3#3#3#3#3#3#2#2'
  WHEN 1900001005 THEN '3#3#3#3#3#3#3#3#3#3#3#2'
END
WHERE `instance_id` BETWEEN 1900001000 AND 1900001005
  AND `owner_user_id` = 1052;

INSERT IGNORE INTO `player_carry_equipment`
  (`instance_id`, `user_id`, `container_type`, `package_index`) VALUES
(1900001000, 1052, 1, 1),
(1900001001, 1052, 1, 2),
(1900001002, 1052, 1, 3),
(1900001003, 1052, 1, 4),
(1900001004, 1052, 1, 5),
(1900001005, 1052, 1, 6);
