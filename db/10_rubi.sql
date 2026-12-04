-- =====================================================================
-- Rubi: Phap Su Duc Hoa (vocation 13), nam (sex 1 = nam, 2 = nu), toc Long, cap 100
-- 9 mon mac tren nguoi + 7 mon trong tui; cac mon duoc them co du 12 lo cap 3 (3#x12)
-- Thu cuoi Ky Lan (mau vang, an no 300)
-- Chay 1 lan duy nhat. Sau khi import PHAI RESTART game server.
-- Tai khoan: rubi / rubi123  (mat khau luu dang thuong - xem ghi chu)
-- =====================================================================
SET NAMES utf8mb4;

-- ---------- ID moi (khong de len du lieu cu) ----------
USE xj_account;
SELECT IFNULL(MAX(account_id),0)+1 INTO @acc FROM account;
SELECT IFNULL(MAX(user_id),0) INTO @uid_acc FROM role;

USE xj_gameserver_9;
SELECT IFNULL(MAX(user_id),0) INTO @uid_game FROM player;
SET @uid = GREATEST(@uid_acc, @uid_game, 1000) + 1;
SELECT IFNULL(MAX(instance_id),0) INTO @eid_max FROM equipment_instance;
SET @eid = GREATEST(@eid_max, 1000) + 1;
SELECT IFNULL(MAX(pet_id),0) INTO @pid_max FROM pet;
SET @pid = @pid_max + 1;
SET @server = 9;

-- ---------- Tai khoan (xj_account) ----------
USE xj_account;
INSERT INTO account (account_id, username, password, type, publisher, curr_publisher,
  client_jar_type, client_version, msisdn, agent, df_point_amount, game_point_amount,
  vip, create_time, update_time, ban)
VALUES (@acc, 'rubi', 'rubi123', 1, 0, 0, 'normal', '3.0.0', 'j2me', 'j2me',
  999999, 999999, '2037-12-31 23:59:59', NOW(), NOW(), 0);
INSERT INTO role (account_id, user_id, nickname, sequence, server_id, create_time)
VALUES (@acc, @uid, 'Rubi', 1, @server, NOW());

-- ---------- Nhan vat (xj_gameserver_9) ----------
USE xj_gameserver_9;
INSERT INTO player (user_id, account_id, server_id, nickname, sex, clan, vocation, lvl, money, exp,
  hp, mp, novice, where_id, home_id, where_x, where_y, surplus_skill_point,
  world_chat_time, clan_chat_time, receive_repeate_task_times, reincarnated, danh_hieu)
VALUES (@uid, @acc, @server, 'Rubi', 1, 1, 13, 100, 999999999, 0,
  99999, 99999, 0, 415, 415, 25, 11, 0,
  0, 0, 0, 0, '');
INSERT INTO player_time_info (user_id, exp_book_time_total, hunt_exp_book_time_total)
VALUES (@uid, 0, 0);

-- ---------- Ky nang toi da (17 ky nang, dung id cap cao nhat) ----------
INSERT INTO player_skill (user_id, skill_id, trace_cd_time) VALUES

(@uid, 27009, 0),
(@uid, 27028, 0),
(@uid, 27047, 0),
(@uid, 27082, 0),
(@uid, 27117, 0),
(@uid, 27152, 0),
(@uid, 27168, 0),
(@uid, 27189, 0),
(@uid, 27205, 0),
(@uid, 27242, 0),
(@uid, 27300, 0),
(@uid, 27321, 0),
(@uid, 27342, 0),
(@uid, 27379, 0),
(@uid, 27400, 0),
(@uid, 27442, 0),
(@uid, 27458, 0);

-- ---------- Trang bi phat sang toi da ----------

INSERT INTO equipment_instance (instance_id, equipment_id, creator_user_id, owner_user_id,
  current_durability, generic_enhance_desc, bloody_enhance_desc, be_sealed, bind, owner_type) VALUES

(@eid+0, 1111153, @uid, @uid, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+1, 1403128, @uid, @uid, 204, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+2, 1401128, @uid, @uid, 208, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+3, 1406128, @uid, @uid, 206, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+4, 1404128, @uid, @uid, 206, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+5, 1202136, @uid, @uid, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+6, 1205136, @uid, @uid, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+7, 1207136, @uid, @uid, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+8, 1209203, @uid, @uid, 120, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+9, 1207136, @uid, @uid, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+10, 1111151, @uid, @uid, 190, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+11, 1111152, @uid, @uid, 200, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+12, 1111153, @uid, @uid, 210, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+13, 1401128, @uid, @uid, 208, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+14, 1403128, @uid, @uid, 204, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1),
(@eid+15, 1404128, @uid, @uid, 206, '3#3#3#3#3#3#3#3#3#3#3#3', '', 0, 1, 1);

INSERT INTO player_carry_equipment (instance_id, user_id, container_type, package_index) VALUES

(@eid+0, @uid, 2, -1),
(@eid+1, @uid, 2, -1),
(@eid+2, @uid, 2, -1),
(@eid+3, @uid, 2, -1),
(@eid+4, @uid, 2, -1),
(@eid+5, @uid, 2, -1),
(@eid+6, @uid, 2, -1),
(@eid+7, @uid, 2, -1),
(@eid+8, @uid, 2, -1),
(@eid+9, @uid, 1, 0),
(@eid+10, @uid, 1, 1),
(@eid+11, @uid, 1, 2),
(@eid+12, @uid, 1, 3),
(@eid+13, @uid, 1, 4),
(@eid+14, @uid, 1, 5),
(@eid+15, @uid, 1, 6);


-- ---------- Thu cuoi: Ky Lan (kind 6, stage 2, type 1, mau vang) ----------
INSERT INTO pet (user_id, pet_id, status, get_time, name, kind, stage, type, color, fun,
  curr_fight_point, curr_evolve_point, curr_herb_point, curr_carn_point, total_online_time,
  health_time, level, curr_level_time, born_from, bind, feeding, mp, rage, wit, agile,
  grow_exp, fight_exp, equip_1, equip_2, equip_3, equip_4, equip_5)
VALUES (@uid, @pid, 1, NOW(), 'Ky Lan', 6, 2, 1, 2, 2,
  0, 0, 0, 0, 0,
  0, 0, 0, 1, 1, 300, 0, 0, 0, 0,
  0, 0, 0, 0, 0, 0, 0);

SELECT @acc AS account_id, @uid AS user_id, @eid AS first_equipment_instance_id, @pid AS pet_id;
