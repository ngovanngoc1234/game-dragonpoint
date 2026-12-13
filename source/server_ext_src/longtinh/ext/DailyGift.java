package longtinh.ext;

import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Diem danh 7 ngay + qua online.
 * - Diem danh: moi ngay 1 lan, cong don (khong bat buoc lien tiep); ngay 1-6 Tui Qua Diem Danh + vang theo ngay,
 *   ngay 7 Hop Qua Diem Danh Ngay 7 (qua cao nhat) roi vong lai ngay 1.
 * - Online: dem phut online trong ngay (moi phut, nguoi that, khong tinh bot); moc 15/30/60 phut Tui Qua Online,
 *   moc 120 phut Ruong Qua Online 120 Phut. Trong dot Tan Xuan: moi 30 phut online tang 1 chu.
 * Bang: longtinh_checkin, longtinh_online (tu tao).
 */
final class DailyGift {

    private DailyGift() {}

    static final int CHECKIN_BAG = 340158, CHECKIN_TOP = 340159, ONLINE_BAG = 340160, ONLINE_TOP = 340161;
    static final int[] MILESTONES = { 15, 30, 60, 120 };

    private static volatile boolean tablesReady;
    /** uid -> {ngay, phut online, mask da nhan, so chu da tang} (ban sao trong bo nho, ghi DB moi phut). */
    private static final ConcurrentHashMap<Integer, int[]> online = new ConcurrentHashMap<Integer, int[]>();

    static void ensureTables() {
        if (tablesReady) return;
        try {
            EventCommon.execute("CREATE TABLE IF NOT EXISTS longtinh_checkin (user_id INT NOT NULL PRIMARY KEY,"
                    + " days INT NOT NULL DEFAULT 0, last_day INT NOT NULL DEFAULT 0, total INT NOT NULL DEFAULT 0) ENGINE=InnoDB");
            EventCommon.execute("CREATE TABLE IF NOT EXISTS longtinh_online (user_id INT NOT NULL, day INT NOT NULL,"
                    + " minutes INT NOT NULL DEFAULT 0, claimed INT NOT NULL DEFAULT 0, letters INT NOT NULL DEFAULT 0,"
                    + " PRIMARY KEY (user_id, day)) ENGINE=InnoDB");
            tablesReady = true;
        } catch (Throwable t) {
            System.out.println("[DiemDanh] khong tao duoc bang: " + t);
        }
    }

    private static int[] state(int uid, int day) {
        Integer k = Integer.valueOf(uid);
        int[] s = online.get(k);
        if (s != null && s[0] == day) return s;
        int[] row = EventCommon.queryInts("SELECT minutes, claimed, letters FROM longtinh_online WHERE user_id=? AND day=?", uid, day);
        s = new int[] { day, row == null ? 0 : row[0], row == null ? 0 : row[1], row == null ? 0 : row[2] };
        online.put(k, s);
        return s;
    }

    private static void save(int uid, int[] s) {
        EventCommon.update("INSERT INTO longtinh_online (user_id, day, minutes, claimed, letters) VALUES (?, ?, ?, ?, ?)"
                + " ON DUPLICATE KEY UPDATE minutes=VALUES(minutes), claimed=VALUES(claimed), letters=VALUES(letters)",
                uid, s[0], s[1], s[2], s[3]);
    }

    /** Goi moi 60 giay: +1 phut cho moi nguoi choi that dang online. */
    static void minuteTick(BotConfig cfg) {
        if (!cfg.dailyGiftEnabled) return;
        ensureTables();
        int day = EventCommon.today(cfg);
        boolean tet = TetLetters.active(cfg);
        for (Object o : PlayerServiceImpl.getInstance().getPlayerList().toArray()) {
            if (!(o instanceof HeroPlayer)) continue;
            HeroPlayer p = (HeroPlayer) o;
            if (!p.isEnable() || BotServiceImpl.isBot(p.getUserID())) continue;
            try {
                int[] s;
                synchronized (p) {
                    s = state(p.getUserID(), day);
                    s[1]++;
                    for (int i = 0; i < MILESTONES.length; i++) {
                        if (s[1] == MILESTONES[i] && (s[2] & (1 << i)) == 0) {
                            EventCommon.warn(p, "Bạn đã online " + MILESTONES[i] + " phút hôm nay, vào Hoạt Động > Điểm danh & quà online để nhận quà.");
                        }
                    }
                    if (tet && s[1] % 30 == 0 && s[3] < cfg.tetOnlineLettersPerDay) {
                        if (TetLetters.giveRandom(p, cfg, "online")) {
                            s[3]++;
                            EventCommon.warn(p, "Online 30 phút: nhận 1 chữ Tân Xuân.");
                        }
                    }
                }
                save(p.getUserID(), s);
            } catch (Throwable t) {
                System.out.println("[QuaOnline] loi voi " + p.getName() + ": " + t);
            }
        }
    }

    // ------------------------------------------------------------------ menu

    static GuildExtResponse menu(HeroPlayer p, BotConfig cfg) {
        ensureTables();
        int day = EventCommon.today(cfg);
        int[] c = EventCommon.queryInts("SELECT days, last_day FROM longtinh_checkin WHERE user_id=?", p.getUserID());
        int days = c == null ? 0 : c[0], last = c == null ? 0 : c[1];
        boolean done = last == day;
        int next = done ? days : (days % 7) + 1;
        int[] s = state(p.getUserID(), day);
        int ready = 0;
        for (int i = 0; i < MILESTONES.length; i++) if (s[1] >= MILESTONES[i] && (s[2] & (1 << i)) == 0) ready++;
        return GuildExtResponse.menu("Điểm danh & quà online",
                "Điểm danh: " + (done ? "hôm nay đã nhận (ngày " + days + "/7)" : "ngày " + next + "/7 đang chờ")
                + " · Online hôm nay " + s[1] + " phút",
                new byte[] { 31, 32, 33 },
                new String[] { done ? "Đã điểm danh hôm nay (" + days + "/7)" : "Điểm danh ngày " + next + "/7",
                        ready > 0 ? "Nhận quà online (" + ready + " mốc)" : "Quà online (" + s[1] + " phút)",
                        "Xem phần thưởng" });
    }

    static void checkIn(HeroPlayer p, BotConfig cfg) {
        if (!cfg.dailyGiftEnabled) { EventCommon.warn(p, "Điểm danh đang tạm đóng."); return; }
        ensureTables();
        synchronized (p) {
            int day = EventCommon.today(cfg);
            int[] c = EventCommon.queryInts("SELECT days, last_day, total FROM longtinh_checkin WHERE user_id=?", p.getUserID());
            int days = c == null ? 0 : c[0], last = c == null ? 0 : c[1], total = c == null ? 0 : c[2];
            if (last == day) { EventCommon.warn(p, "Hôm nay bạn đã điểm danh rồi (ngày " + days + "/7)."); return; }
            int next = (days % 7) + 1;
            int gift = next == 7 ? CHECKIN_TOP : CHECKIN_BAG;
            if (!EventCommon.hasRoom(p, new int[] { gift })) { EventCommon.warn(p, "Túi đặc biệt đã đầy, hãy dọn bớt rồi điểm danh."); return; }
            if (!EventCommon.give(p, gift, 1, "diem danh ngay " + next)) {
                EventCommon.warn(p, "Không nhận được quà điểm danh, thử lại sau.");
                return;
            }
            if (!EventCommon.update("INSERT INTO longtinh_checkin (user_id, days, last_day, total) VALUES (?, ?, ?, ?)"
                    + " ON DUPLICATE KEY UPDATE days=VALUES(days), last_day=VALUES(last_day), total=VALUES(total)",
                    p.getUserID(), next, day, total + 1)) {
                System.out.println("[DiemDanh] da tang qua nhung khong ghi duoc ngay diem danh cho " + p.getName());
            }
            int gold = next * cfg.checkinGoldPerDay;
            EventCommon.addGold(p, gold, "diem danh");
            boolean letter = TetLetters.active(cfg) && TetLetters.giveRandom(p, cfg, "diem danh");
            EventCommon.warn(p, "Điểm danh ngày " + next + "/7: " + EventCommon.name(gift) + " + " + gold + " vàng"
                    + (letter ? " + 1 chữ Tân Xuân" : "") + (next == 7 ? ". Chúc mừng đủ 7 ngày!" : "."));
        }
    }

    static void claimOnline(HeroPlayer p, BotConfig cfg) {
        if (!cfg.dailyGiftEnabled) { EventCommon.warn(p, "Quà online đang tạm đóng."); return; }
        ensureTables();
        synchronized (p) {
            int day = EventCommon.today(cfg);
            int[] s = state(p.getUserID(), day);
            StringBuilder got = new StringBuilder();
            int nextMs = -1;
            for (int i = 0; i < MILESTONES.length; i++) {
                if ((s[2] & (1 << i)) != 0) continue;
                if (s[1] < MILESTONES[i]) { if (nextMs < 0) nextMs = MILESTONES[i]; continue; }
                int gift = i == MILESTONES.length - 1 ? ONLINE_TOP : ONLINE_BAG;
                if (!EventCommon.hasRoom(p, new int[] { gift })) {
                    EventCommon.warn(p, "Túi đặc biệt đã đầy, hãy dọn bớt.");
                    break;
                }
                if (!EventCommon.give(p, gift, 1, "qua online " + MILESTONES[i] + " phut")) break;
                s[2] |= 1 << i;
                if (got.length() > 0) got.append(", ");
                got.append(MILESTONES[i]).append(" phút");
            }
            save(p.getUserID(), s);
            if (got.length() > 0) {
                EventCommon.warn(p, "Nhận quà online mốc " + got + "!");
            } else if (nextMs > 0) {
                EventCommon.warn(p, "Online hôm nay " + s[1] + " phút. Mốc tiếp theo: " + nextMs + " phút.");
            } else {
                EventCommon.warn(p, "Hôm nay bạn đã nhận hết quà online. Hẹn mai!");
            }
        }
    }

    static String infoText(HeroPlayer p, BotConfig cfg) {
        ensureTables();
        int[] c = EventCommon.queryInts("SELECT days, last_day, total FROM longtinh_checkin WHERE user_id=?", p.getUserID());
        int[] s = state(p.getUserID(), EventCommon.today(cfg));
        StringBuilder sb = new StringBuilder();
        sb.append("ĐIỂM DANH 7 NGÀY (cộng dồn, không cần liên tiếp)\n")
          .append("Đã điểm danh: ").append(c == null ? 0 : c[0]).append("/7 · tổng ").append(c == null ? 0 : c[2]).append(" lần\n")
          .append("Ngày 1-6: Túi Quà Điểm Danh + (ngày x ").append(cfg.checkinGoldPerDay).append(") vàng\n")
          .append("Ngày 7: Hộp Quà Điểm Danh Ngày 7 (quà cao nhất)\n\n")
          .append("QUÀ ONLINE (mỗi ngày)\nĐã online hôm nay: ").append(s[1]).append(" phút\n");
        for (int i = 0; i < MILESTONES.length; i++) {
            sb.append(MILESTONES[i]).append(" phút: ").append(i == MILESTONES.length - 1 ? "Rương Quà Online 120 Phút" : "Túi Quà Online")
              .append((s[2] & (1 << i)) != 0 ? " (đã nhận)" : (s[1] >= MILESTONES[i] ? " (nhận được)" : "")).append("\n");
        }
        return sb.toString();
    }
}
