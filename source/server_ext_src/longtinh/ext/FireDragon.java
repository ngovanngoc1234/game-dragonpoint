package longtinh.ext;

import hero.chat.service.ChatServiceImpl;
import hero.map.Map;
import hero.map.service.MapServiceImpl;
import hero.npc.Monster;
import hero.npc.message.MonsterEmergeNotify;
import hero.npc.service.NotPlayerServiceImpl;
import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;

import yoyo.core.queue.ResponseMessageQueue;

/**
 * Su kien boss the gioi "Hoa Long Thuc Tinh": xuat hien theo gio trong bot.xml (fire_dragon_times), mau rat lon,
 * ton tai fire_dragon_minutes phut. Moi 2 giay doc danh sach thu han cua boss de tinh diem dong gop (dung cang cao
 * trong bang thu han, cang lau -> cang nhieu diem). Khi boss chet: top 1 Ruong Hoa Long Chi Ton, top 2-5 Ruong
 * Thuong Pham, nguoi tham gia khac Ruong Hoa Long (+ vang, + chu Tan Xuan neu dang le hoi).
 */
final class FireDragon {

    private FireDragon() {}

    static final int CHEST = 340155, CHEST_HIGH = 340156, CHEST_TOP = 340157;

    private static Monster boss;
    private static Map bossMap;
    private static long startAt, endAt;
    private static int lastSpawnKey = -1;
    private static final LinkedHashMap<Integer, int[]> score = new LinkedHashMap<Integer, int[]>();   // uid -> {diem, so lan}
    private static final LinkedHashMap<Integer, String> names = new LinkedHashMap<Integer, String>();
    private static String lastResult = "";

    /** Goi moi 2 giay tu luong su kien. */
    static synchronized void tick(BotConfig cfg) {
        if (!cfg.fireDragonEnabled) return;
        Calendar now = EventCommon.now(cfg);
        if (boss == null) {
            int key = spawnKey(cfg, now);
            if (key >= 0 && key != lastSpawnKey) {
                lastSpawnKey = key;
                spawn(cfg, "đúng giờ");
            }
            return;
        }
        track();
        boolean dead = boss.isDead() || boss.getHp() <= 0;
        boolean inList = bossMap != null && bossMap.getMonsterList().contains(boss);
        if (dead) {
            finish(cfg, true);
        } else if (!inList || System.currentTimeMillis() > endAt) {
            if (!inList) System.out.println("[HoaLong] boss roi khoi ban do khi chua chet (mau " + boss.getHp() + ")");
            finish(cfg, false);
        }
    }

    /** Gio xuat hien hop le trong 5 phut dau cua moc gio -> khoa yyyymmdd*10000+hhmm, nguoc lai -1. */
    private static int spawnKey(BotConfig cfg, Calendar now) {
        int h = now.get(Calendar.HOUR_OF_DAY), m = now.get(Calendar.MINUTE);
        for (String t : cfg.fireDragonTimes.split(",")) {
            String[] hm = t.trim().split(":");
            if (hm.length != 2) continue;
            try {
                int th = Integer.parseInt(hm[0].trim()), tm = Integer.parseInt(hm[1].trim());
                if (h == th && m >= tm && m < tm + 5) return EventCommon.day(now) * 10000 + th * 100 + tm;
            } catch (NumberFormatException ignore) {}
        }
        return -1;
    }

    /** Goi boss ngay (trang quan tri / thu nghiem). */
    static synchronized String spawnNow(BotConfig cfg) {
        if (boss != null) return "Hỏa Long đang xuất hiện.";
        return spawn(cfg, "gọi ngay") ? "Đã gọi Hỏa Long Thức Tỉnh." : "Không gọi được Hỏa Long (xem console).";
    }

    private static boolean spawn(BotConfig cfg, String why) {
        try {
            Map map = MapServiceImpl.getInstance().getNormalMapByID((short) cfg.fireDragonMapId);
            if (map == null) throw new IllegalStateException("khong tim thay map " + cfg.fireDragonMapId);
            Monster m = NotPlayerServiceImpl.getInstance().buildMonsterInstance(cfg.fireDragonModelId);
            if (m == null) throw new IllegalStateException("khong tim thay mau quai " + cfg.fireDragonModelId);
            int[] spot = BotPath.nearestFree(map, map.getBornX() + 4, map.getBornY() + 2, 6);
            short x = (short) (spot == null ? map.getBornX() : spot[0]);
            short y = (short) (spot == null ? map.getBornY() : spot[1]);
            m.setName("Hỏa Long Thức Tỉnh");
            m.setCellX(x); m.setCellY(y);
            m.setOrgMap(map); m.setOrgX(x); m.setOrgY(y);
            m.setExistsTime((cfg.fireDragonMinutes + 1) * 60000);   // don vi mili giay (MonsterAI so voi currentTimeMillis)
            try {
                m.getActualProperty().setHpMax(cfg.fireDragonHp);
                m.setHp(cfg.fireDragonHp);
            } catch (Throwable t) {
                System.out.println("[HoaLong] khong dat duoc mau boss: " + t);
            }
            m.live(map);
            if (!map.getMonsterList().add(m)) throw new IllegalStateException("khong them duoc boss vao map");
            m.active();
            boss = m; bossMap = map;
            startAt = System.currentTimeMillis();
            endAt = startAt + cfg.fireDragonMinutes * 60000L;
            score.clear(); names.clear();
            for (Object o : map.getPlayerList().toArray()) {
                if (o instanceof HeroPlayer) ResponseMessageQueue.getInstance().put(((HeroPlayer) o).getMsgQueueIndex(),
                        new MonsterEmergeNotify(m.getID(), x, y));
            }
            announce("Hỏa Long Thức Tỉnh đã xuất hiện tại " + map.getName() + "! Hạ nó trong "
                    + cfg.fireDragonMinutes + " phút để nhận Rương Hỏa Long.");
            ActivityLog.log(0, "", false, "event_fire_dragon", 0, map.getID(), map.getName(), "xuat hien (" + why + ")");
            System.out.println("[HoaLong] xuat hien (id " + m.getID() + ") tai map " + map.getID() + " (" + map.getName() + ") " + x + "," + y
                    + ", mau " + m.getHp() + "/" + m.getActualProperty().getHpMax());
            return true;
        } catch (Throwable t) {
            System.out.println("[HoaLong] khong goi duoc boss: " + t);
            ActivityLog.log(0, "", false, "event_error", 0, cfg.fireDragonMapId, "", "fire dragon: " + t);
            return false;
        }
    }

    private static void track() {
        try {
            ArrayList<HeroPlayer> list = boss.getHatredTargetList();
            if (list == null) return;
            int n = list.size();
            // danh sach thu han: phan tu 0 = thu han cao nhat (dong gop nhieu nhat)
            for (int i = 0; i < n; i++) {
                HeroPlayer p = list.get(i);
                if (p == null || BotServiceImpl.isBot(p.getUserID())) continue;
                Integer k = Integer.valueOf(p.getUserID());
                int[] s = score.get(k);
                if (s == null) { s = new int[2]; score.put(k, s); }
                s[0] += Math.max(1, 10 - i);
                s[1]++;
                names.put(k, p.getName());
            }
        } catch (Throwable ignore) {}
    }

    private static List<Integer> ranking() {
        List<Integer> ids = new ArrayList<Integer>();
        for (java.util.Map.Entry<Integer, int[]> e : score.entrySet()) if (e.getValue()[1] >= 2) ids.add(e.getKey());
        Collections.sort(ids, new Comparator<Integer>() {
            public int compare(Integer a, Integer b) { return score.get(b)[0] - score.get(a)[0]; }
        });
        return ids;
    }

    private static void finish(BotConfig cfg, boolean killed) {
        Monster m = boss; Map map = bossMap;
        boss = null; bossMap = null;
        if (!killed) {
            try {
                map.getMonsterList().remove(m);
                NotPlayerServiceImpl.getInstance().removeMonster(m.getID());
            } catch (Throwable ignore) {}
            lastResult = "Lần trước: Hỏa Long đã bay đi vì không bị hạ kịp.";
            announce("Hỏa Long Thức Tỉnh đã bay đi! Hẹn gặp lại ở lần xuất hiện sau.");
            ActivityLog.log(0, "", false, "event_fire_dragon", 0, map == null ? 0 : map.getID(), "", "het gio");
            return;
        }
        List<Integer> rank = ranking();
        StringBuilder top = new StringBuilder();
        int given = 0;
        for (int i = 0; i < rank.size(); i++) {
            Integer uid = rank.get(i);
            HeroPlayer p = PlayerServiceImpl.getInstance().getPlayerByUserID(uid.intValue());
            String nm = names.get(uid);
            if (i < 5) top.append(i + 1).append(". ").append(nm).append(" (").append(score.get(uid)[0]).append(" điểm)\n");
            if (p == null || !p.isEnable()) continue;
            int chest = i == 0 ? CHEST_TOP : (i < 5 ? CHEST_HIGH : CHEST);
            int gold = i == 0 ? cfg.fireDragonGoldTop : (i < 5 ? cfg.fireDragonGoldHigh : cfg.fireDragonGold);
            boolean ok = EventCommon.give(p, chest, 1, "Hoa Long hang " + (i + 1));
            EventCommon.addGold(p, gold, "su kien hoa long");
            int letters = TetLetters.active(cfg) ? 2 : 0;
            for (int k = 0; k < letters; k++) TetLetters.giveRandom(p, cfg, "Hoa Long");
            EventCommon.warn(p, "Hạ Hỏa Long! Hạng đóng góp " + (i + 1) + ": "
                    + (ok ? EventCommon.name(chest) : "túi đầy, không nhận được rương") + " + " + gold + " vàng"
                    + (letters > 0 ? " + " + letters + " chữ Tân Xuân" : "") + ".");
            given++;
        }
        lastResult = rank.isEmpty() ? "Lần trước: Hỏa Long bị hạ nhưng không có người chơi đóng góp."
                : "Lần trước, bảng đóng góp:\n" + top;
        announce(rank.isEmpty() ? "Hỏa Long Thức Tỉnh đã bị hạ!"
                : "Hỏa Long Thức Tỉnh đã bị hạ! Đóng góp nhiều nhất: " + names.get(rank.get(0)) + ".");
        ActivityLog.log(0, "", false, "event_fire_dragon", 0, map == null ? 0 : map.getID(), "",
                "bi ha, " + given + " nguoi nhan thuong, " + ((System.currentTimeMillis() - startAt) / 1000) + "s");
        System.out.println("[HoaLong] bi ha sau " + ((System.currentTimeMillis() - startAt) / 1000) + "s, " + given + " nguoi nhan thuong");
    }

    static synchronized String infoText(BotConfig cfg, HeroPlayer p) {
        StringBuilder sb = new StringBuilder();
        if (!cfg.fireDragonEnabled) return "Sự kiện đang tạm đóng.";
        if (boss != null) {
            long left = Math.max(0, (endAt - System.currentTimeMillis()) / 1000);
            int hp = boss.getHp(), max = Math.max(1, boss.getActualProperty().getHpMax());
            sb.append("ĐANG DIỄN RA tại ").append(bossMap == null ? "?" : bossMap.getName())
              .append("\nMáu: ").append((int) (hp * 100L / max)).append("%  ·  Còn ").append(left / 60).append(" phút ")
              .append(left % 60).append(" giây\n");
            List<Integer> rank = ranking();
            for (int i = 0; i < rank.size() && i < 5; i++) {
                Integer uid = rank.get(i);
                sb.append(i + 1).append(". ").append(names.get(uid)).append(" (").append(score.get(uid)[0]).append(")\n");
            }
            if (p != null) {
                int[] s = score.get(Integer.valueOf(p.getUserID()));
                sb.append("Điểm của bạn: ").append(s == null ? 0 : s[0]).append("\n");
            }
        } else {
            sb.append("Giờ xuất hiện mỗi ngày: ").append(cfg.fireDragonTimes.replace(",", ", "))
              .append("\nBản đồ: ").append(mapName(cfg)).append("\n");
            if (lastResult.length() > 0) sb.append(lastResult).append("\n");
        }
        sb.append("\nThưởng: top 1 đóng góp Rương Hỏa Long Chí Tôn + ").append(cfg.fireDragonGoldTop)
          .append(" vàng; top 2-5 Rương Thượng Phẩm + ").append(cfg.fireDragonGoldHigh)
          .append(" vàng; người tham gia Rương Hỏa Long + ").append(cfg.fireDragonGold).append(" vàng.")
          .append("\nĐánh càng lâu, đứng càng cao trong danh sách thù hận của boss thì điểm càng cao.");
        return sb.toString();
    }

    private static String mapName(BotConfig cfg) {
        try {
            Map m = MapServiceImpl.getInstance().getNormalMapByID((short) cfg.fireDragonMapId);
            return m == null ? String.valueOf(cfg.fireDragonMapId) : m.getName();
        } catch (Throwable t) {
            return String.valueOf(cfg.fireDragonMapId);
        }
    }

    private static void announce(String s) {
        try { ChatServiceImpl.getInstance().sendWorldBottomSys(s); } catch (Throwable ignore) {}
    }
}
