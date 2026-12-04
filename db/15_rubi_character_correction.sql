-- Keep RubiLucSi as Phù Thủy, make Rubi the Lực Sĩ, and place their requested gear.
SET NAMES utf8mb4;
USE xj_gameserver_9;

START TRANSACTION;

UPDATE `player`
SET `vocation` = 1
WHERE `user_id` = 1001
  AND `nickname` = 'Rubi';

UPDATE `player`
SET `vocation` = 4
WHERE `user_id` = 1052
  AND `nickname` = 'RubiLucSi';

DELETE FROM `player_skill`
WHERE `user_id` IN (1001, 1052);
INSERT INTO `player_skill` (`user_id`, `skill_id`, `trace_cd_time`) VALUES
(1001, 17109, 0),
(1001, 17128, 0),
(1001, 17144, 0),
(1001, 17163, 0),
(1001, 17179, 0),
(1001, 17211, 0),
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

DELETE FROM `player_carry_equipment`
WHERE `user_id` = 1052
  AND `instance_id` IN (1900000066, 1900001003);
INSERT INTO `player_carry_equipment` (`instance_id`, `user_id`, `container_type`, `package_index`) VALUES
(1900000066, 1052, 1, 4),
(1900001003, 1052, 2, -1);

INSERT IGNORE INTO `equipment_instance`
  (`instance_id`, `equipment_id`, `creator_user_id`, `owner_user_id`, `current_durability`,
   `generic_enhance_desc`, `bloody_enhance_desc`, `be_sealed`, `bind`, `owner_type`)
VALUES
(1900002000, 1108153, 1001, 1001, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1);

UPDATE `equipment_instance`
SET `equipment_id` = 1108153,
    `creator_user_id` = 1001,
    `owner_user_id` = 1001,
    `current_durability` = 210,
    `generic_enhance_desc` = '3#3#3#3#3#3#3#3#3#3#3#3'
WHERE `instance_id` = 1900002000;

DELETE FROM `player_carry_equipment`
WHERE (`user_id` = 1052 AND `instance_id` = 1900002000)
   OR (`user_id` = 1001 AND `instance_id` IN (1001, 1900002000));
INSERT INTO `player_carry_equipment` (`instance_id`, `user_id`, `container_type`, `package_index`) VALUES
(1001, 1001, 1, 1),
(1900002000, 1001, 2, -1);

INSERT IGNORE INTO `equipment_instance`
  (`instance_id`, `equipment_id`, `creator_user_id`, `owner_user_id`, `current_durability`,
   `generic_enhance_desc`, `bloody_enhance_desc`, `be_sealed`, `bind`, `owner_type`)
VALUES
(1900003000, 1403128, 1052, 1052, 204, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1);

UPDATE `equipment_instance`
SET `equipment_id` = 1403128,
    `creator_user_id` = 1052,
    `owner_user_id` = 1052,
    `current_durability` = 204,
    `generic_enhance_desc` = '3#3#3#3#3#3#3#3#3#3#3#3'
WHERE `instance_id` = 1900003000;

DELETE FROM `player_carry_equipment`
WHERE `user_id` = 1052
  AND `instance_id` = 1900003000;
INSERT INTO `player_carry_equipment` (`instance_id`, `user_id`, `container_type`, `package_index`)
VALUES (1900003000, 1052, 1, 7);

COMMIT;
