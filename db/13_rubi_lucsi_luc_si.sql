-- Historical migration; its class change is corrected by db/15_rubi_character_correction.sql.
SET NAMES utf8mb4;
USE xj_gameserver_9;

START TRANSACTION;

UPDATE `player`
SET `vocation` = 1
WHERE `user_id` = 1052
  AND `nickname` = 'RubiLucSi';

DELETE FROM `player_skill` WHERE `user_id` = 1052;
INSERT INTO `player_skill` (`user_id`, `skill_id`, `trace_cd_time`) VALUES
(1052, 17109, 0),
(1052, 17128, 0),
(1052, 17144, 0),
(1052, 17163, 0),
(1052, 17179, 0),
(1052, 17211, 0);

UPDATE `equipment_instance`
SET `equipment_id` = 1203128,
    `current_durability` = 204,
    `generic_enhance_desc` = '3#3#3#3#3#3#3#3#3#3#3#3'
WHERE `instance_id` = 1900000066
  AND `owner_user_id` = 1052;

DELETE FROM `player_carry_equipment`
WHERE `user_id` = 1052
  AND `instance_id` IN (1900000066, 1900001003);
INSERT INTO `player_carry_equipment` (`instance_id`, `user_id`, `container_type`, `package_index`) VALUES
(1900000066, 1052, 2, -1),
(1900001003, 1052, 1, 4);

COMMIT;
