-- =====================================================================
-- Tang cac goi qua su kien CAO NHAT cho nhan vat "Rubi" (vao tui Dac Biet):
--   340154 Hop Qua Tan Xuan Nhu Y        (le hoi Tan Xuan ghep chu)
--   340157 Ruong Hoa Long Chi Ton         (boss the gioi Hoa Long Thuc Tinh)
--   340159 Hop Qua Diem Danh Ngay 7       (diem danh 7 ngay)
--   340161 Ruong Qua Online 120 Phut      (qua online)
-- Moi goi @so_luong cai (goi chong toi da 50 trong 1 o). Da co goi do trong tui thi cong them vao o cu,
-- chua co thi dat vao o trong dau tien (o 0..15). Tui het o trong: goi do bi bo qua (xem bang ket qua cuoi script).
--
-- BAT BUOC:
--   1) Server phai co ban cap nhat su kien (special.xml + gift_bag.xml co ma 340152-340161), neu khong goi se khong hien.
--   2) DUNG game server truoc khi chay (server dang chay se ghi de tui do khi luu nhan vat), chay xong moi khoi dong lai.
-- Chay:  mysql -u root -p --default-character-set=utf8mb4 < 30_su_kien_qua_rubi.sql
-- Script tu sao luu tui Dac Biet cua Rubi vao bang player_single_goods_bak_rubi_sukien truoc khi sua.
-- Chay lai se cong them @so_luong moi lan (toi da 50/o).
-- =====================================================================
SET NAMES utf8mb4;
USE xj_gameserver_9;

SET @nick = 'Rubi';
SET @so_luong = 5;

SET @uid = (SELECT user_id FROM player WHERE nickname = @nick LIMIT 1);
SELECT IF(@uid IS NULL, CONCAT('KHONG TIM THAY NHAN VAT ', @nick, ' - khong thay doi gi'),
          CONCAT('Nhan vat ', @nick, ' user_id=', @uid)) AS kiem_tra;

-- sao luu tui Dac Biet (goods_type 4) truoc khi sua
CREATE TABLE IF NOT EXISTS player_single_goods_bak_rubi_sukien (
  user_id INT NOT NULL, goods_type SMALLINT NOT NULL, goods_id INT NOT NULL, goods_number SMALLINT NOT NULL,
  package_index SMALLINT NOT NULL, id INT NOT NULL, bak_time DATETIME NOT NULL
) ENGINE = InnoDB;
INSERT INTO player_single_goods_bak_rubi_sukien (user_id, goods_type, goods_id, goods_number, package_index, id, bak_time)
SELECT user_id, goods_type, goods_id, goods_number, package_index, id, NOW()
FROM player_single_goods WHERE user_id = @uid AND goods_type = 4;

-- o 0..15 cua tui Dac Biet
DROP TEMPORARY TABLE IF EXISTS tmp_o_tui;
CREATE TEMPORARY TABLE tmp_o_tui (i SMALLINT PRIMARY KEY);
INSERT INTO tmp_o_tui VALUES (0),(1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),(12),(13),(14),(15);

-- ---------- 340154 Hop Qua Tan Xuan Nhu Y ----------
SET @g = 340154;
UPDATE player_single_goods SET goods_number = LEAST(50, goods_number + @so_luong)
 WHERE user_id = @uid AND goods_type = 4 AND goods_id = @g;
SET @co = (SELECT COUNT(*) FROM player_single_goods WHERE user_id = @uid AND goods_type = 4 AND goods_id = @g);
SET @o = (SELECT MIN(t.i) FROM tmp_o_tui t WHERE t.i NOT IN
          (SELECT package_index FROM player_single_goods WHERE user_id = @uid AND goods_type = 4));
SET @id = (SELECT IFNULL(MAX(id), 0) + 1 FROM player_single_goods);
INSERT INTO player_single_goods (user_id, goods_type, goods_id, goods_number, package_index, id)
SELECT @uid, 4, @g, LEAST(50, @so_luong), @o, @id FROM DUAL WHERE @uid IS NOT NULL AND @co = 0 AND @o IS NOT NULL;

-- ---------- 340157 Ruong Hoa Long Chi Ton ----------
SET @g = 340157;
UPDATE player_single_goods SET goods_number = LEAST(50, goods_number + @so_luong)
 WHERE user_id = @uid AND goods_type = 4 AND goods_id = @g;
SET @co = (SELECT COUNT(*) FROM player_single_goods WHERE user_id = @uid AND goods_type = 4 AND goods_id = @g);
SET @o = (SELECT MIN(t.i) FROM tmp_o_tui t WHERE t.i NOT IN
          (SELECT package_index FROM player_single_goods WHERE user_id = @uid AND goods_type = 4));
SET @id = (SELECT IFNULL(MAX(id), 0) + 1 FROM player_single_goods);
INSERT INTO player_single_goods (user_id, goods_type, goods_id, goods_number, package_index, id)
SELECT @uid, 4, @g, LEAST(50, @so_luong), @o, @id FROM DUAL WHERE @uid IS NOT NULL AND @co = 0 AND @o IS NOT NULL;

-- ---------- 340159 Hop Qua Diem Danh Ngay 7 ----------
SET @g = 340159;
UPDATE player_single_goods SET goods_number = LEAST(50, goods_number + @so_luong)
 WHERE user_id = @uid AND goods_type = 4 AND goods_id = @g;
SET @co = (SELECT COUNT(*) FROM player_single_goods WHERE user_id = @uid AND goods_type = 4 AND goods_id = @g);
SET @o = (SELECT MIN(t.i) FROM tmp_o_tui t WHERE t.i NOT IN
          (SELECT package_index FROM player_single_goods WHERE user_id = @uid AND goods_type = 4));
SET @id = (SELECT IFNULL(MAX(id), 0) + 1 FROM player_single_goods);
INSERT INTO player_single_goods (user_id, goods_type, goods_id, goods_number, package_index, id)
SELECT @uid, 4, @g, LEAST(50, @so_luong), @o, @id FROM DUAL WHERE @uid IS NOT NULL AND @co = 0 AND @o IS NOT NULL;

-- ---------- 340161 Ruong Qua Online 120 Phut ----------
SET @g = 340161;
UPDATE player_single_goods SET goods_number = LEAST(50, goods_number + @so_luong)
 WHERE user_id = @uid AND goods_type = 4 AND goods_id = @g;
SET @co = (SELECT COUNT(*) FROM player_single_goods WHERE user_id = @uid AND goods_type = 4 AND goods_id = @g);
SET @o = (SELECT MIN(t.i) FROM tmp_o_tui t WHERE t.i NOT IN
          (SELECT package_index FROM player_single_goods WHERE user_id = @uid AND goods_type = 4));
SET @id = (SELECT IFNULL(MAX(id), 0) + 1 FROM player_single_goods);
INSERT INTO player_single_goods (user_id, goods_type, goods_id, goods_number, package_index, id)
SELECT @uid, 4, @g, LEAST(50, @so_luong), @o, @id FROM DUAL WHERE @uid IS NOT NULL AND @co = 0 AND @o IS NOT NULL;

DROP TEMPORARY TABLE IF EXISTS tmp_o_tui;

-- ---------- ket qua ----------
SELECT g.goods_id, CASE g.goods_id
         WHEN 340154 THEN 'Hop Qua Tan Xuan Nhu Y'
         WHEN 340157 THEN 'Ruong Hoa Long Chi Ton'
         WHEN 340159 THEN 'Hop Qua Diem Danh Ngay 7'
         WHEN 340161 THEN 'Ruong Qua Online 120 Phut' END AS goi_qua,
       IFNULL(s.goods_number, 0) AS so_luong_trong_tui, s.package_index AS o_tui,
       IF(s.goods_id IS NULL, 'CHUA NHAN (tui Dac Biet het o trong?)', 'OK') AS trang_thai
FROM (SELECT 340154 AS goods_id UNION ALL SELECT 340157 UNION ALL SELECT 340159 UNION ALL SELECT 340161) g
LEFT JOIN player_single_goods s ON s.user_id = @uid AND s.goods_type = 4 AND s.goods_id = g.goods_id;
