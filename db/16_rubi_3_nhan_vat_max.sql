-- =====================================================================
-- 3 nhan vat cua tai khoan rubi (mat khau rubi123), cap 100, do phat sang toi da, ky nang toi da (so cap + cao cap),
-- Thien Thu 3 cuon, Ky Lan. MOI NHAN VAT DUNG DUNG DO CUA PHAI MINH (vu khi theo phai, giap theo phai, hao quang theo phai):
--   RubiLucSi    = Luc Si (phai goc)  (CHUY toi da dang cam + KIEM toi da va 2 kiem manh trong tui, giap nang; Luc Si dung duoc ca chuy lan kiem)
--   RubiPhuThuy  = Phu Thuy Dieu Thu  (truong + giap vai)
--   RubiSaiHau   = Sai Hau Than Tien  (cung + giap nhe)
-- Script xoa sach 3 nhan vat cu cua tai khoan rubi (neu co) roi tao lai. Co the chay nhieu lan.
-- BAT BUOC: dung game server truoc khi chay (server luu nhan vat khi tat, se ghi de du lieu), sau do khoi dong lai.
-- Chay: tools\CaiDat.ps1 hoac  mysql -u root -p --default-character-set=utf8mb4 < db/16_rubi_3_nhan_vat_max.sql
-- =====================================================================
SET NAMES utf8mb4;
SET @server = 9;
USE xj_account;
SELECT account_id INTO @acc FROM account WHERE username = 'rubi' LIMIT 1;
-- tai khoan rubi chua co (database moi hoan toan): tao
INSERT INTO account (account_id, username, password, type, publisher, curr_publisher,
  client_jar_type, client_version, msisdn, agent, df_point_amount, game_point_amount,
  vip, create_time, update_time, ban)
SELECT t.n, 'rubi', 'rubi123', 1, 0, 0, 'normal', '3.0.0', 'j2me', 'j2me',
  999999, 999999, '2037-12-31 23:59:59', NOW(), NOW(), 0 FROM (SELECT IFNULL(MAX(account_id),0)+1 AS n FROM account) t WHERE @acc IS NULL;
SELECT account_id INTO @acc FROM account WHERE username = 'rubi' LIMIT 1;

-- ---------- xoa nhan vat cu cua tai khoan ----------
CREATE TEMPORARY TABLE tmp_rubi_users (user_id INT PRIMARY KEY) ENGINE=MEMORY;
INSERT IGNORE INTO tmp_rubi_users SELECT user_id FROM role WHERE account_id = @acc;
USE xj_gameserver_9;
INSERT IGNORE INTO xj_account.tmp_rubi_users SELECT user_id FROM player WHERE account_id = @acc;
DELETE FROM player_skill            WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM player_carry_equipment  WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM equipment_instance      WHERE owner_user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM pet                     WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM player_single_goods     WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM player_effect           WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM player_shortcut_key     WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM player_exsits_task      WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM player_completed_task   WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM player_time_info        WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM player                  WHERE user_id IN (SELECT user_id FROM xj_account.tmp_rubi_users);
DELETE FROM xj_account.role         WHERE account_id = @acc;
DROP TEMPORARY TABLE xj_account.tmp_rubi_users;

-- ---------- ID moi ----------
SELECT IFNULL(MAX(user_id),0) INTO @uid_game FROM player;
SELECT IFNULL(MAX(user_id),0) INTO @uid_acc FROM xj_account.role;
SET @uid = GREATEST(@uid_game, @uid_acc, 1000);
SELECT IFNULL(MAX(instance_id),0) INTO @eid_max FROM equipment_instance;
SET @eid = GREATEST(@eid_max, 1900100000);

-- ================= RubiLucSi: Luc Si (goc) =================
INSERT INTO xj_account.role (account_id, user_id, nickname, sequence, server_id, create_time) VALUES (@acc, @uid+1, 'RubiLucSi', 1, @server, NOW());
INSERT INTO player (user_id, account_id, server_id, nickname, sex, clan, vocation, lvl, money, exp,
  hp, mp, novice, where_id, home_id, where_x, where_y, surplus_skill_point,
  world_chat_time, clan_chat_time, receive_repeate_task_times, reincarnated, danh_hieu,
  heaven_book_1, heaven_book_2, heaven_book_3)
VALUES (@uid+1, @acc, @server, 'RubiLucSi', 1, 1, 1, 100, 999999999, 0,
  99999, 99999, 0, 415, 415, 25, 11, 170,
  0, 0, 0, 0, '', 340118, 340118, 340118);
INSERT INTO player_time_info (user_id, exp_book_time_total, hunt_exp_book_time_total) VALUES (@uid+1, 0, 0);
-- 7 ky nang (so cap + cao cap), cap toi da
INSERT INTO player_skill (user_id, skill_id, trace_cd_time) VALUES
(@uid+1, 17109, 0),
(@uid+1, 17128, 0),
(@uid+1, 17144, 0),
(@uid+1, 17163, 0),
(@uid+1, 17179, 0),
(@uid+1, 17195, 0),
(@uid+1, 17211, 0);
INSERT INTO equipment_instance (instance_id, equipment_id, creator_user_id, owner_user_id,
  current_durability, generic_enhance_desc, bloody_enhance_desc, be_sealed, bind, owner_type) VALUES
(@eid+0, 1112153, @uid+1, @uid+1, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+1, 1201128, @uid+1, @uid+1, 208, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+2, 1203128, @uid+1, @uid+1, 204, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+3, 1206128, @uid+1, @uid+1, 206, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+4, 1204128, @uid+1, @uid+1, 206, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+5, 1202136, @uid+1, @uid+1, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+6, 1205136, @uid+1, @uid+1, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+7, 1207136, @uid+1, @uid+1, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+8, 1209003, @uid+1, @uid+1, 120, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+9, 1108153, @uid+1, @uid+1, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+10, 1108152, @uid+1, @uid+1, 200, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+11, 1108136, @uid+1, @uid+1, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+12, 1207136, @uid+1, @uid+1, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1);
INSERT INTO player_carry_equipment (instance_id, user_id, container_type, package_index) VALUES
(@eid+0, @uid+1, 2, -1),
(@eid+1, @uid+1, 2, -1),
(@eid+2, @uid+1, 2, -1),
(@eid+3, @uid+1, 2, -1),
(@eid+4, @uid+1, 2, -1),
(@eid+5, @uid+1, 2, -1),
(@eid+6, @uid+1, 2, -1),
(@eid+7, @uid+1, 2, -1),
(@eid+8, @uid+1, 2, -1),
(@eid+9, @uid+1, 1, 0),
(@eid+10, @uid+1, 1, 1),
(@eid+11, @uid+1, 1, 2),
(@eid+12, @uid+1, 1, 3);
INSERT INTO pet (user_id, pet_id, status, get_time, name, kind, stage, type, color, fun,
  curr_fight_point, curr_evolve_point, curr_herb_point, curr_carn_point, total_online_time,
  health_time, level, curr_level_time, born_from, bind, feeding, mp, rage, wit, agile,
  grow_exp, fight_exp, equip_1, equip_2, equip_3, equip_4, equip_5)
VALUES (@uid+1, 1, 1, NOW(), 'Ky Lan', 6, 2, 1, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 300, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

-- ================= RubiPhuThuy: Phu Thuy Dieu Thu =================
INSERT INTO xj_account.role (account_id, user_id, nickname, sequence, server_id, create_time) VALUES (@acc, @uid+2, 'RubiPhuThuy', 2, @server, NOW());
INSERT INTO player (user_id, account_id, server_id, nickname, sex, clan, vocation, lvl, money, exp,
  hp, mp, novice, where_id, home_id, where_x, where_y, surplus_skill_point,
  world_chat_time, clan_chat_time, receive_repeate_task_times, reincarnated, danh_hieu,
  heaven_book_1, heaven_book_2, heaven_book_3)
VALUES (@uid+2, @acc, @server, 'RubiPhuThuy', 1, 1, 17, 100, 999999999, 0,
  99999, 99999, 0, 415, 415, 28, 11, 170,
  0, 0, 0, 0, '', 340118, 340118, 340118);
INSERT INTO player_time_info (user_id, exp_book_time_total, hunt_exp_book_time_total) VALUES (@uid+2, 0, 0);
-- 27 ky nang (so cap + cao cap), cap toi da
INSERT INTO player_skill (user_id, skill_id, trace_cd_time) VALUES
(@uid+2, 17543, 0),
(@uid+2, 27735, 0),
(@uid+2, 27754, 0),
(@uid+2, 27770, 0),
(@uid+2, 27781, 0),
(@uid+2, 27802, 0),
(@uid+2, 27818, 0),
(@uid+2, 27834, 0),
(@uid+2, 27850, 0),
(@uid+2, 27861, 0),
(@uid+2, 27882, 0),
(@uid+2, 27903, 0),
(@uid+2, 27919, 0),
(@uid+2, 27956, 0),
(@uid+2, 27972, 0),
(@uid+2, 27983, 0),
(@uid+2, 28009, 0),
(@uid+2, 28025, 0),
(@uid+2, 28036, 0),
(@uid+2, 28057, 0),
(@uid+2, 28088, 0),
(@uid+2, 28109, 0),
(@uid+2, 28130, 0),
(@uid+2, 28151, 0),
(@uid+2, 28167, 0),
(@uid+2, 28423, 0),
(@uid+2, 28440, 0);
INSERT INTO equipment_instance (instance_id, equipment_id, creator_user_id, owner_user_id,
  current_durability, generic_enhance_desc, bloody_enhance_desc, be_sealed, bind, owner_type) VALUES
(@eid+20, 1111153, @uid+2, @uid+2, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+21, 1401128, @uid+2, @uid+2, 208, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+22, 1403128, @uid+2, @uid+2, 204, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+23, 1406128, @uid+2, @uid+2, 206, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+24, 1404128, @uid+2, @uid+2, 206, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+25, 1202136, @uid+2, @uid+2, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+26, 1205136, @uid+2, @uid+2, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+27, 1207136, @uid+2, @uid+2, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+28, 1209303, @uid+2, @uid+2, 120, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+29, 1112153, @uid+2, @uid+2, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+30, 1207136, @uid+2, @uid+2, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1);
INSERT INTO player_carry_equipment (instance_id, user_id, container_type, package_index) VALUES
(@eid+20, @uid+2, 2, -1),
(@eid+21, @uid+2, 2, -1),
(@eid+22, @uid+2, 2, -1),
(@eid+23, @uid+2, 2, -1),
(@eid+24, @uid+2, 2, -1),
(@eid+25, @uid+2, 2, -1),
(@eid+26, @uid+2, 2, -1),
(@eid+27, @uid+2, 2, -1),
(@eid+28, @uid+2, 2, -1),
(@eid+29, @uid+2, 1, 0),
(@eid+30, @uid+2, 1, 1);
INSERT INTO pet (user_id, pet_id, status, get_time, name, kind, stage, type, color, fun,
  curr_fight_point, curr_evolve_point, curr_herb_point, curr_carn_point, total_online_time,
  health_time, level, curr_level_time, born_from, bind, feeding, mp, rage, wit, agile,
  grow_exp, fight_exp, equip_1, equip_2, equip_3, equip_4, equip_5)
VALUES (@uid+2, 1, 1, NOW(), 'Ky Lan', 6, 2, 1, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 300, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

-- ================= RubiSaiHau: Sai Hau Than Tien =================
INSERT INTO xj_account.role (account_id, user_id, nickname, sequence, server_id, create_time) VALUES (@acc, @uid+3, 'RubiSaiHau', 3, @server, NOW());
INSERT INTO player (user_id, account_id, server_id, nickname, sex, clan, vocation, lvl, money, exp,
  hp, mp, novice, where_id, home_id, where_x, where_y, surplus_skill_point,
  world_chat_time, clan_chat_time, receive_repeate_task_times, reincarnated, danh_hieu,
  heaven_book_1, heaven_book_2, heaven_book_3)
VALUES (@uid+3, @acc, @server, 'RubiSaiHau', 1, 1, 10, 100, 999999999, 0,
  99999, 99999, 0, 415, 415, 31, 11, 170,
  0, 0, 0, 0, '', 340118, 340118, 340118);
INSERT INTO player_time_info (user_id, exp_book_time_total, hunt_exp_book_time_total) VALUES (@uid+3, 0, 0);
-- 24 ky nang (so cap + cao cap), cap toi da
INSERT INTO player_skill (user_id, skill_id, trace_cd_time) VALUES
(@uid+3, 17830, 0),
(@uid+3, 17849, 0),
(@uid+3, 17868, 0),
(@uid+3, 17884, 0),
(@uid+3, 17900, 0),
(@uid+3, 17916, 0),
(@uid+3, 17932, 0),
(@uid+3, 17943, 0),
(@uid+3, 17959, 0),
(@uid+3, 17975, 0),
(@uid+3, 17996, 0),
(@uid+3, 18012, 0),
(@uid+3, 18291, 0),
(@uid+3, 18307, 0),
(@uid+3, 18344, 0),
(@uid+3, 18360, 0),
(@uid+3, 18381, 0),
(@uid+3, 18402, 0),
(@uid+3, 18423, 0),
(@uid+3, 18444, 0),
(@uid+3, 18465, 0),
(@uid+3, 18476, 0),
(@uid+3, 18507, 0),
(@uid+3, 18526, 0);
INSERT INTO equipment_instance (instance_id, equipment_id, creator_user_id, owner_user_id,
  current_durability, generic_enhance_desc, bloody_enhance_desc, be_sealed, bind, owner_type) VALUES
(@eid+40, 1110153, @uid+3, @uid+3, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+41, 1301128, @uid+3, @uid+3, 208, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+42, 1303128, @uid+3, @uid+3, 204, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+43, 1306128, @uid+3, @uid+3, 206, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+44, 1304128, @uid+3, @uid+3, 206, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+45, 1202136, @uid+3, @uid+3, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+46, 1205136, @uid+3, @uid+3, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+47, 1207136, @uid+3, @uid+3, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+48, 1209103, @uid+3, @uid+3, 120, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+49, 1109153, @uid+3, @uid+3, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+50, 1207136, @uid+3, @uid+3, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1);
INSERT INTO player_carry_equipment (instance_id, user_id, container_type, package_index) VALUES
(@eid+40, @uid+3, 2, -1),
(@eid+41, @uid+3, 2, -1),
(@eid+42, @uid+3, 2, -1),
(@eid+43, @uid+3, 2, -1),
(@eid+44, @uid+3, 2, -1),
(@eid+45, @uid+3, 2, -1),
(@eid+46, @uid+3, 2, -1),
(@eid+47, @uid+3, 2, -1),
(@eid+48, @uid+3, 2, -1),
(@eid+49, @uid+3, 1, 0),
(@eid+50, @uid+3, 1, 1);
INSERT INTO pet (user_id, pet_id, status, get_time, name, kind, stage, type, color, fun,
  curr_fight_point, curr_evolve_point, curr_herb_point, curr_carn_point, total_online_time,
  health_time, level, curr_level_time, born_from, bind, feeding, mp, rage, wit, agile,
  grow_exp, fight_exp, equip_1, equip_2, equip_3, equip_4, equip_5)
VALUES (@uid+3, 1, 1, NOW(), 'Ky Lan', 6, 2, 1, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 300, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

SELECT p.user_id, p.nickname, p.vocation, p.lvl FROM xj_gameserver_9.player p JOIN xj_account.role r ON r.user_id=p.user_id JOIN xj_account.account a ON a.account_id=r.account_id WHERE a.username='rubi';
