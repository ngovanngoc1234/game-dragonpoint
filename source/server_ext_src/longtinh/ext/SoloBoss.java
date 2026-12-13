package longtinh.ext;

import hero.chat.service.ChatServiceImpl;
import hero.dungeon.Dungeon;
import hero.effect.service.EffectServiceImpl;
import hero.map.EMapType;
import hero.map.Map;
import hero.map.MapModelData;
import hero.map.message.ResponseMapBottomData;
import hero.map.message.ResponseMapGameObjectList;
import hero.map.service.MapModelDataDict;
import hero.map.service.MapServiceImpl;
import hero.npc.Monster;
import hero.npc.dict.MonsterDataDict;
import hero.npc.message.MonsterEmergeNotify;
import hero.npc.service.NotPlayerServiceImpl;
import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;
import hero.share.message.Warning;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import yoyo.core.queue.ResponseMessageQueue;
import yoyo.service.tools.database.DBServiceImpl;

/**
 * Khieu chien Boss mot minh: nguoi choi chon boss vua cap, vao mot khu rieng (ban sao ban do, khong ai khac vao duoc),
 * danh boss trong thoi gian gioi han. Thang: roi do binh thuong + thuong vang; thua/het gio: dua ve cho cu.
 */
public final class SoloBoss {

    private SoloBoss() {}

    static final class Boss { String id, name; int level; }

    private static final class Run {
        HeroPlayer p;
        Map arena, back;
        short backX, backY;
        Monster boss;
        Boss info;
        long startAt, endAt, winAt, deadSince;
        boolean finished;
    }

    private static final ConcurrentHashMap<Integer, Run> runs = new ConcurrentHashMap<Integer, Run>();
    private static List<Boss> pool;
    private static volatile boolean monitorOn, tableReady;

    // ------------------------------------------------------------------ danh sach boss

    @SuppressWarnings("unchecked")
    static synchronized List<Boss> pool() {
        if (pool != null) return pool;
        List<Boss> out = new ArrayList<Boss>();
        try {
            Field f = MonsterDataDict.class.getDeclaredField("monsterDataDict");
            f.setAccessible(true);
            java.util.Map<String, MonsterDataDict.MonsterData> dict =
                    (java.util.Map<String, MonsterDataDict.MonsterData>) f.get(MonsterDataDict.getInstance());
            for (MonsterDataDict.MonsterData d : dict.values()) {
                if (d == null || d.modelID == null || d.name == null) continue;
                if (!"首领".equals(trim(d.normalOrBoss))) continue;          // chi boss
                if (d.modelID.endsWith("h")) continue;                     // bo ban "kho" trung ten
                if ("神灵".equals(trim(d.type))) continue;                 // boss than linh / su kien
                Boss b = new Boss();
                b.id = d.modelID; b.name = d.name.trim();
                try { b.level = Integer.parseInt(trim(d.level)); } catch (Exception e) { continue; }
                out.add(b);
            }
        } catch (Throwable t) {
            System.out.println("[SoloBoss] khong doc duoc danh sach boss: " + t);
        }
        Collections.sort(out, new Comparator<Boss>() {
            public int compare(Boss a, Boss b) { return a.level != b.level ? a.level - b.level : a.name.compareTo(b.name); }
        });
        // bo boss trung ten + cap
        List<Boss> uniq = new ArrayList<Boss>();
        for (Boss b : out) {
            boolean dup = false;
            for (Boss u : uniq) if (u.name.equals(b.name) && u.level == b.level) { dup = true; break; }
            if (!dup) uniq.add(b);
        }
        pool = uniq;
        System.out.println("[SoloBoss] " + uniq.size() + " boss khieu chien");
        return pool;
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }

    /** Boss nguoi choi duoc chon: cap boss <= cap nguoi choi + 5, cao nhat truoc, toi da 15. */
    static List<Boss> listFor(HeroPlayer p) {
        List<Boss> out = new ArrayList<Boss>();
        List<Boss> all = pool();
        for (int i = all.size() - 1; i >= 0 && out.size() < 15; i--) {
            Boss b = all.get(i);
            if (b.level <= p.getLevel() + 5) out.add(b);
        }
        return out;
    }

    // ------------------------------------------------------------------ luot trong ngay

    private static void ensureTable() throws Exception {
        if (tableReady) return;
        ActivityLog.execute("CREATE TABLE IF NOT EXISTS longtinh_solo_boss (user_id INT NOT NULL, day DATE NOT NULL,"
                + " cnt INT NOT NULL DEFAULT 0, wins INT NOT NULL DEFAULT 0, PRIMARY KEY (user_id, day)) ENGINE=InnoDB");
        tableReady = true;
    }

    static int usedToday(int userId) {
        Connection c = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            ensureTable();
            c = DBServiceImpl.getInstance().getConnection();
            ps = c.prepareStatement("SELECT cnt FROM longtinh_solo_boss WHERE user_id=? AND day=CURDATE()");
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Throwable t) {
            System.out.println("[SoloBoss] doc luot loi: " + t);
            return 0;
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignore) {}
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    private static void addCount(int userId, boolean win) {
        Connection c = null; PreparedStatement ps = null;
        try {
            ensureTable();
            c = DBServiceImpl.getInstance().getConnection();
            ps = c.prepareStatement(win
                    ? "UPDATE longtinh_solo_boss SET wins=wins+1 WHERE user_id=? AND day=CURDATE()"
                    : "INSERT INTO longtinh_solo_boss (user_id, day, cnt) VALUES (?, CURDATE(), 1) ON DUPLICATE KEY UPDATE cnt=cnt+1");
            ps.setInt(1, userId);
            ps.executeUpdate();
            try { if (!c.getAutoCommit()) c.commit(); } catch (Exception ignore) {}
        } catch (Throwable t) {
            System.out.println("[SoloBoss] ghi luot loi: " + t);
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    static int left(HeroPlayer p, BotConfig cfg) {
        return Math.max(0, cfg.soloBossDailyLimit - usedToday(p.getUserID()));
    }

    // ------------------------------------------------------------------ vao / roi

    static void warn(HeroPlayer p, String s) {
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), new Warning(s));
    }

    public static synchronized void enter(HeroPlayer p, String bossId, BotConfig cfg) {
        if (!cfg.soloBossEnabled) { warn(p, "Khiêu chiến Boss đang tạm đóng."); return; }
        if (runs.containsKey(Integer.valueOf(p.getUserID()))) { warn(p, "Bạn đang trong khu khiêu chiến."); return; }
        if (p.isDead()) { warn(p, "Hãy hồi sinh trước đã."); return; }
        Map here = p.where();
        if (here == null || here.getMapType() != EMapType.GENERIC) { warn(p, "Chỉ vào được từ bản đồ thường (không phải phó bản)."); return; }
        if (p.getLevel() < cfg.soloBossMinLevel) { warn(p, "Cần đạt cấp " + cfg.soloBossMinLevel + " để khiêu chiến Boss."); return; }
        Boss chosen = null;
        for (Boss b : listFor(p)) if (b.id.equals(bossId)) { chosen = b; break; }
        if (chosen == null) { warn(p, "Boss này không phù hợp cấp của bạn."); return; }
        if (left(p, cfg) <= 0) { warn(p, "Hôm nay bạn đã hết " + cfg.soloBossDailyLimit + " lượt khiêu chiến Boss."); return; }

        MapModelData model = MapModelDataDict.getInstance().getMapModelData((short) cfg.soloBossArenaMapId);
        if (model == null) { warn(p, "Chưa cấu hình được khu khiêu chiến."); return; }
        Map arena;
        try {
            arena = MapServiceImpl.getInstance().buildDungeonMap(Dungeon.PATTERN_OF_EASY, model, "Khiêu chiến", false);
        } catch (Throwable t) {
            System.out.println("[SoloBoss] tao khu loi: " + t);
            warn(p, "Không tạo được khu khiêu chiến, thử lại sau.");
            return;
        }
        for (Object o : arena.getMonsterList().toArray()) arena.getMonsterList().remove((Monster) o);
        try { arena.setTargetMapIDAfterDie(here.getID()); } catch (Throwable ignore) {}

        Monster boss = NotPlayerServiceImpl.getInstance().buildMonsterInstance(chosen.id);
        if (boss == null) { warn(p, "Không tạo được boss, thử boss khác."); return; }
        try {   // boss pho ban: tat co pho ban de khi chet khong goi xu ly pho ban (khu nay khong phai pho ban)
            Field f = Monster.class.getDeclaredField("isInDungeon");
            f.setAccessible(true);
            f.setBoolean(boss, false);
        } catch (Throwable ignore) {}
        int[] spot = BotPath.nearestFree(arena, arena.getBornX() + 5, arena.getBornY(), 6);
        if (spot == null) spot = new int[] {arena.getBornX(), arena.getBornY()};
        short bx = (short) spot[0], by = (short) spot[1];
        boss.setCellX(bx); boss.setCellY(by);
        boss.setOrgMap(arena); boss.setOrgX(bx); boss.setOrgY(by);
        boss.setExistsTime((cfg.soloBossMinutes * 60 + 120) * 1000);   // mili giay
        boss.live(arena);
        arena.getMonsterList().add(boss);
        boss.active();

        Run r = new Run();
        r.p = p; r.arena = arena; r.back = here; r.backX = p.getCellX(); r.backY = p.getCellY();
        r.boss = boss; r.info = chosen;
        r.startAt = System.currentTimeMillis();
        r.endAt = r.startAt + cfg.soloBossMinutes * 60L * 1000L;
        runs.put(Integer.valueOf(p.getUserID()), r);
        addCount(p.getUserID(), false);

        transmit(p, arena, arena.getBornX(), arena.getBornY());
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), new MonsterEmergeNotify(boss.getID(), bx, by));
        warn(p, "Khiêu chiến " + chosen.name + " (cấp " + chosen.level + ") – bạn có " + cfg.soloBossMinutes + " phút!");
        ActivityLog.log(p.getUserID(), p.getName(), false, "solo_boss_start", p.getLevel(), here.getID(), here.getName(),
                chosen.name + " lv" + chosen.level);
        startMonitor(cfg);
    }

    public static void leave(HeroPlayer p) {
        Run r = runs.get(Integer.valueOf(p.getUserID()));
        if (r == null) { warn(p, "Bạn không ở trong khu khiêu chiến."); return; }
        if (p.isDead()) { warn(p, "Hãy hồi sinh trước, bạn sẽ được đưa về."); return; }
        finish(r, r.winAt > 0 ? null : "Bạn đã rời khu khiêu chiến.");
    }

    static boolean inArena(HeroPlayer p) { return runs.containsKey(Integer.valueOf(p.getUserID())); }

    /** Dua nguoi choi that sang ban do khac (gui du lieu ban do cho client nhu lenh GM dich chuyen). */
    static void transmit(HeroPlayer p, Map to, int x, int y) {
        Map from = p.where();
        p.setCellX((short) x);
        p.setCellY((short) y);
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), new ResponseMapBottomData(p, to, from));
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(),
                new ResponseMapGameObjectList(p.getLoginInfo().clientType, to));
        p.gotoMap(to);
        try { EffectServiceImpl.getInstance().sendEffectList(p, to); } catch (Throwable ignore) {}
    }

    // ------------------------------------------------------------------ theo doi tran

    private static synchronized void startMonitor(final BotConfig cfg) {
        if (monitorOn) return;
        monitorOn = true;
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(2000);
                        for (Run r : new ArrayList<Run>(runs.values())) {
                            try { tick(r, cfg); }
                            catch (Throwable e) {
                                System.out.println("[SoloBoss] loi: " + e);
                                cleanup(r);
                            }
                        }
                    } catch (InterruptedException e) {
                        return;
                    } catch (Throwable e) {
                        System.out.println("[SoloBoss] " + e);
                    }
                }
            }
        }, "LongTinh-SoloBoss");
        t.setDaemon(true);
        t.start();
    }

    private static void tick(Run r, BotConfig cfg) {
        long now = System.currentTimeMillis();
        HeroPlayer p = r.p;
        HeroPlayer live = PlayerServiceImpl.getInstance().getPlayerByUserID(p.getUserID());
        if (live == null || !live.isEnable()) { cleanup(r); return; }   // thoat game: lan sau vao ban do goc
        r.p = p = live;
        if (p.where() != r.arena) {   // chet roi hoi sinh ngoai khu, hoac bi dich chuyen
            if (r.winAt == 0) warn(p, "Khiêu chiến " + r.info.name + " thất bại.");
            log(r, r.winAt > 0 ? "win" : "fail");
            cleanup(r);
            return;
        }
        if (r.winAt == 0 && (r.boss.isDead() || !r.arena.getMonsterList().contains(r.boss))) {
            r.winAt = now;
            int gold = Math.max(0, r.info.level * cfg.soloBossGoldPerLevel);
            if (gold > 0) PlayerServiceImpl.getInstance().addMoney(p, gold, 1.0f, 0, "khieu chien boss");
            addCount(p.getUserID(), true);
            warn(p, "Bạn đã hạ " + r.info.name + "! Thưởng " + gold + " vàng. Nhặt đồ trong 30 giây rồi sẽ được đưa về.");
            try {
                ChatServiceImpl.getInstance().sendWorldBottomSys(p.getName() + " đã một mình hạ Boss " + r.info.name
                        + " (cấp " + r.info.level + ")!");
            } catch (Throwable ignore) {}
            log(r, "win");
            return;
        }
        if (r.winAt > 0) {
            if (now - r.winAt > 30000 && !p.isDead()) finish(r, null);
            return;
        }
        if (p.isDead()) {
            if (r.deadSince == 0) r.deadSince = now;
            if (now - r.deadSince > 180000) cleanup(r);   // khong hoi sinh: giai phong khu
            return;
        }
        r.deadSince = 0;
        long left = r.endAt - now;
        if (left <= 0) {
            log(r, "timeout");
            finish(r, "Hết giờ! Chưa hạ được " + r.info.name + ".");
        } else if (left < 62000 && left > 58000) {
            warn(p, "Còn 1 phút để hạ " + r.info.name + "!");
        }
    }

    private static void log(Run r, String result) {
        ActivityLog.log(r.p.getUserID(), r.p.getName(), false, "solo_boss_" + result, r.p.getLevel(),
                r.back.getID(), r.back.getName(), r.info.name + " lv" + r.info.level
                + " " + ((System.currentTimeMillis() - r.startAt) / 1000) + "s");
    }

    private static void finish(Run r, String msg) {
        HeroPlayer p = r.p;
        if (p.where() == r.arena && !p.isDead()) transmit(p, r.back, r.backX, r.backY);
        if (msg != null) warn(p, msg);
        cleanup(r);
    }

    private static void cleanup(Run r) {
        runs.remove(Integer.valueOf(r.p.getUserID()));
        try {
            if (r.boss != null) {
                r.arena.getMonsterList().remove(r.boss);
                NotPlayerServiceImpl.getInstance().removeMonster(r.boss.getID());
            }
        } catch (Throwable ignore) {}
    }
}
