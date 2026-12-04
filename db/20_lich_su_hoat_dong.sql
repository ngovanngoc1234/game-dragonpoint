-- Lich su hoat dong cua game (server cung tu tao bang nay khi khoi dong).
USE xj_gameserver_9;
CREATE TABLE IF NOT EXISTS game_activity_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  log_time DATETIME NOT NULL,
  user_id INT NOT NULL DEFAULT 0,
  nickname VARCHAR(24) NOT NULL DEFAULT '',
  is_bot TINYINT NOT NULL DEFAULT 0,
  event VARCHAR(32) NOT NULL,           -- login, logout, level_up, map_change, dungeon events, bot_gear_upgrade, server_shutdown
  lvl SMALLINT NOT NULL DEFAULT 0,
  map_id SMALLINT NOT NULL DEFAULT 0,
  map_name VARCHAR(64) NOT NULL DEFAULT '',
  detail VARCHAR(255) NOT NULL DEFAULT '',
  PRIMARY KEY (id), KEY idx_user (user_id), KEY idx_time (log_time), KEY idx_event (event)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS bot_player (
  user_id INT NOT NULL PRIMARY KEY,
  account_id INT NOT NULL,
  nickname VARCHAR(24) NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- Dung dai ID rieng de trang bi moi cua bot khong trung ID vat pham hien co.
CREATE TABLE IF NOT EXISTS bot_equipment_instance_id (
  id INT NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (id)
) ENGINE=InnoDB AUTO_INCREMENT=1900000000;

-- Mot so cau truy van huu ich:
-- SELECT * FROM game_activity_log ORDER BY id DESC LIMIT 100;
-- SELECT nickname, MAX(lvl) FROM game_activity_log WHERE event='level_up' GROUP BY nickname ORDER BY 2 DESC;
-- SELECT * FROM game_activity_log WHERE event IN ('bot_party_dungeon','bot_dungeon_done','boss_kill','bot_gear_upgrade') ORDER BY id DESC;
