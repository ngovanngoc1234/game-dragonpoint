-- Historical migration; ownership and equipment are corrected by db/15_rubi_character_correction.sql.
SET NAMES utf8mb4;
USE xj_gameserver_9;

START TRANSACTION;

INSERT IGNORE INTO `equipment_instance`
  (`instance_id`, `equipment_id`, `creator_user_id`, `owner_user_id`, `current_durability`,
   `generic_enhance_desc`, `bloody_enhance_desc`, `be_sealed`, `bind`, `owner_type`)
VALUES
  (1900002000, 1108153, 1052, 1052, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1);

UPDATE `equipment_instance`
SET `equipment_id` = 1108153,
    `current_durability` = 210,
    `generic_enhance_desc` = '3#3#3#3#3#3#3#3#3#3#3#3'
WHERE `instance_id` = 1900002000
  AND `owner_user_id` = 1052;

INSERT IGNORE INTO `player_carry_equipment`
  (`instance_id`, `user_id`, `container_type`, `package_index`)
VALUES
  (1900002000, 1052, 1, 7);

COMMIT;
