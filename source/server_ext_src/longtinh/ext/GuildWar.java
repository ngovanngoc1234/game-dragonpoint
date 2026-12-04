package longtinh.ext;

import hero.chat.service.ChatServiceImpl;
import hero.guild.Guild;
import hero.guild.service.GuildServiceImpl;
import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;
import hero.share.message.Warning;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import yoyo.core.queue.ResponseMessageQueue;
import yoyo.service.tools.database.DBServiceImpl;

/**
 * "Bang Chien Tuan": trong khung gio su kien, moi thanh vien bang (nguoi va bot) danh quai
 * lay kinh nghiem -> doi ra diem cho bang. Het gio: xep hang, thuong vang top 3,
 * bang hang nhat len cap (neu chua toi da). Ket qua luu vao bang longtinh_guild_war.
 */
public final class GuildWar {

    private GuildWar() {}

    private static final class Snap { int level; int exp; int need; }

    private static volatile boolean running;
    private static volatile long endAt, startAt;
    private static final Map<Integer, Snap> snaps = new HashMap<Integer, Snap>();
    private static final Map<Integer, long[]> score = new ConcurrentHashMap<Integer, long[]>();
    private static final Map<Integer, String> names = new ConcurrentHashMap<Integer, String>();
    private static final Map<Integer, Integer> wins = new ConcurrentHashMap<Integer, Integer>();
    private static volatile String lastResult = "";
    private static volatile boolean tableReady;

    public static boolean isRunning() { return running; }

    public static int totalWins(int guildId) {
        Integer w = wins.get(Integer.valueOf(guildId));
        return w == null ? 0 : w.intValue();
    }

    static void loadHistory() {
        try {
            ensureTable();
            Connection c = null; PreparedStatement ps = null; ResultSet rs = null;
            try {
                c = DBServiceImpl.getInstance().getConnection();
                ps = c.prepareStatement("SELECT guild_id, COUNT(*) FROM longtinh_guild_war WHERE rank_no=1 GROUP BY guild_id");
                rs = ps.executeQuery();
                while (rs.next()) wins.put(Integer.valueOf(rs.getInt(1)), Integer.valueOf(rs.getInt(2)));
                rs.close(); ps.close();
                ps = c.prepareStatement("SELECT war_time, rank_no, guild_name, score FROM longtinh_guild_war "
                        + "WHERE war_time=(SELECT MAX(war_time) FROM longtinh_guild_war) ORDER BY rank_no LIMIT 3");
                rs = ps.executeQuery();
                StringBuilder sb = new StringBuilder();
                while (rs.next()) {
                    if (sb.length() == 0) sb.append("Lần gần nhất (").append(String.valueOf(rs.getTimestamp(1)).substring(0, 16)).append("):\n");
                    sb.append(rs.getInt(2)).append(". ").append(rs.getString(3)).append(" - ").append(rs.getLong(4)).append(" điểm\n");
                }
                lastResult = sb.toString();
            } finally {
                try { if (rs != null) rs.close(); } catch (Exception ignore) {}
                try { if (ps != null) ps.close(); } catch (Exception ignore) {}
                try { if (c != null) c.close(); } catch (Exception ignore) {}
            }
        } catch (Throwable t) {
            System.out.println("[GuildWar] khong doc duoc lich su: " + t);
        }
    }

    private static void ensureTable() throws Exception {
        if (tableReady) return;
        ActivityLog.execute("CREATE TABLE IF NOT EXISTS longtinh_guild_war ("
                + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, war_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + " rank_no INT NOT NULL, guild_id INT NOT NULL, guild_name VARCHAR(40) NOT NULL, score BIGINT NOT NULL,"
                + " KEY idx_war_time (war_time)) ENGINE=InnoDB DEFAULT CHARSET=utf8");
        tableReady = true;
    }

    /** Bat dau bang chien (lich hoac admin). Tra ve false neu dang chay. */
    public static synchronized boolean start(final BotConfig cfg, int minutes) {
        if (running) return false;
        snaps.clear(); score.clear(); names.clear();
        startAt = System.currentTimeMillis();
        endAt = startAt + minutes * 60L * 1000L;
        running = true;
        GuildServiceImpl.isFightTime = true;
        snapshotAll();
        announce("BANG CHIẾN TUẦN bắt đầu! " + minutes + " phút: thành viên các bang đánh quái lấy điểm cho bang. "
                + "Top 1 bang lên cấp, top 3 nhận vàng.");
        ActivityLog.log(0, "", false, "event_weekly_guild", 0, 0, "", "bat dau bang chien " + minutes + " phut");
        Thread t = new Thread(new Runnable() {
            public void run() {
                long nextBoard = System.currentTimeMillis() + 15L * 60 * 1000;
                try {
                    while (running && System.currentTimeMillis() < endAt) {
                        Thread.sleep(20000);
                        tick(cfg);
                        if (System.currentTimeMillis() >= nextBoard && System.currentTimeMillis() < endAt - 60000) {
                            nextBoard += 15L * 60 * 1000;
                            announce("Bang chiến – " + board(3) + "(còn " + minutesLeft() + " phút)");
                        }
                    }
                    tick(cfg);
                    finish(cfg);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Throwable e) {
                    System.out.println("[GuildWar] loi: " + e);
                    e.printStackTrace();
                    running = false;
                    GuildServiceImpl.isFightTime = false;
                }
            }
        }, "LongTinh-GuildWar");
        t.setDaemon(true);
        t.start();
        return true;
    }

    static int minutesLeft() {
        return (int) Math.max(0, (endAt - System.currentTimeMillis() + 59999) / 60000);
    }

    private static void snapshotAll() {
        for (Object o : PlayerServiceImpl.getInstance().getPlayerList().toArray()) {
            HeroPlayer p = (HeroPlayer) o;
            if (p == null || !p.isEnable() || p.getGuildID() <= 0) continue;
            snaps.put(Integer.valueOf(p.getUserID()), snap(p));
        }
    }

    private static Snap snap(HeroPlayer p) {
        Snap s = new Snap();
        s.level = p.getLevel(); s.exp = p.getExp(); s.need = p.getUpgradeNeedExp();
        return s;
    }

    private static void tick(BotConfig cfg) {
        for (Object o : PlayerServiceImpl.getInstance().getPlayerList().toArray()) {
            HeroPlayer p = (HeroPlayer) o;
            if (p == null || !p.isEnable() || p.getGuildID() <= 0) continue;
            Integer key = Integer.valueOf(p.getUserID());
            Snap old = snaps.get(key);
            Snap now = snap(p);
            snaps.put(key, now);
            if (old == null) continue;
            long gain;
            if (now.level > old.level) gain = Math.max(0, old.need - old.exp) + Math.max(0, now.exp);
            else if (now.level == old.level) gain = Math.max(0, now.exp - old.exp);
            else gain = 0;
            if (gain <= 0) continue;
            if (BotServiceImpl.isBot(p.getUserID())) gain = (long) (gain / Math.max(1f, cfg.botExpRate));
            long pts = Math.max(1, gain / 10);
            Guild g = GuildServiceImpl.getInstance().getGuild(p.getGuildID());
            if (g == null) continue;
            Integer gid = Integer.valueOf(g.getID());
            names.put(gid, g.getName());
            long[] s = score.get(gid);
            if (s == null) { s = new long[1]; score.put(gid, s); }
            s[0] += pts;
        }
    }

    static List<Map.Entry<Integer, long[]>> sorted() {
        List<Map.Entry<Integer, long[]>> list = new ArrayList<Map.Entry<Integer, long[]>>(score.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<Integer, long[]>>() {
            public int compare(Map.Entry<Integer, long[]> a, Map.Entry<Integer, long[]> b) {
                return Long.compare(b.getValue()[0], a.getValue()[0]);
            }
        });
        return list;
    }

    static String board(int top) {
        List<Map.Entry<Integer, long[]>> list = sorted();
        if (list.isEmpty()) return "chưa bang nào có điểm ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size() && i < top; i++) {
            Map.Entry<Integer, long[]> e = list.get(i);
            sb.append(i + 1).append(". ").append(names.get(e.getKey())).append(" ").append(e.getValue()[0]).append("đ  ");
        }
        return sb.toString();
    }

    private static synchronized void finish(BotConfig cfg) {
        if (!running) return;
        running = false;
        GuildServiceImpl.isFightTime = false;
        List<Map.Entry<Integer, long[]>> list = sorted();
        if (list.isEmpty()) {
            announce("Bang chiến tuần kết thúc: không bang nào ghi điểm.");
            ActivityLog.log(0, "", false, "event_weekly_guild", 0, 0, "", "ket thuc, khong co diem");
            return;
        }
        int[] rewards = {cfg.guildWarReward1, cfg.guildWarReward2, cfg.guildWarReward3};
        StringBuilder res = new StringBuilder();
        java.sql.Timestamp when = new java.sql.Timestamp(System.currentTimeMillis());
        for (int i = 0; i < list.size(); i++) {
            Map.Entry<Integer, long[]> e = list.get(i);
            int gid = e.getKey().intValue();
            String gname = names.get(e.getKey());
            long pts = e.getValue()[0];
            if (i < 3) res.append(i + 1).append(". ").append(gname).append(" - ").append(pts).append(" điểm\n");
            save(when, i + 1, gid, gname, pts);
            Guild g = GuildServiceImpl.getInstance().getGuild(gid);
            if (g == null) continue;
            if (i == 0) {
                Integer w = wins.get(e.getKey());
                wins.put(e.getKey(), Integer.valueOf(w == null ? 1 : w.intValue() + 1));
                GuildExt.levelUp(g);
            }
            if (i < 3 && rewards[i] > 0) rewardOnline(g, rewards[i], i + 1);
        }
        lastResult = "Lần gần nhất (" + String.valueOf(when).substring(0, 16) + "):\n" + res;
        announce("Bang chiến tuần kết thúc! Vô địch: " + names.get(list.get(0).getKey())
                + ". " + board(3).trim());
        ActivityLog.log(0, "", false, "event_weekly_guild", 0, 0, "", "ket thuc: " + board(3).trim());
    }

    private static void rewardOnline(Guild g, int money, int rank) {
        for (Object o : PlayerServiceImpl.getInstance().getPlayerList().toArray()) {
            HeroPlayer p = (HeroPlayer) o;
            if (p == null || !p.isEnable() || p.getGuildID() != g.getID()) continue;
            try {
                PlayerServiceImpl.getInstance().addMoney(p, money, 1.0f, 0, "thuong bang chien");
                if (!BotServiceImpl.isBot(p.getUserID()))
                    ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(),
                            new Warning("Bang chiến: bang hạng " + rank + ", bạn nhận " + money + " vàng!"));
            } catch (Throwable ignore) {}
        }
    }

    private static void save(java.sql.Timestamp when, int rank, int gid, String gname, long pts) {
        Connection c = null; PreparedStatement ps = null;
        try {
            ensureTable();
            c = DBServiceImpl.getInstance().getConnection();
            ps = c.prepareStatement("INSERT INTO longtinh_guild_war (war_time, rank_no, guild_id, guild_name, score) VALUES (?,?,?,?,?)");
            ps.setTimestamp(1, when); ps.setInt(2, rank); ps.setInt(3, gid);
            ps.setString(4, gname == null ? "" : gname); ps.setLong(5, pts);
            ps.executeUpdate();
            try { if (!c.getAutoCommit()) c.commit(); } catch (Exception ignore) {}
        } catch (Throwable t) {
            System.out.println("[GuildWar] khong luu ket qua: " + t);
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    private static void announce(String msg) {
        try { ChatServiceImpl.getInstance().sendWorldBottomSys(msg); } catch (Throwable ignore) {}
    }

    /** Noi dung man hinh "Bang chien" tren client. */
    static String infoText(BotConfig cfg, HeroPlayer viewer) {
        StringBuilder sb = new StringBuilder();
        sb.append("Lịch: ").append(GuildExt.warScheduleText(cfg)).append("\n");
        sb.append("Luật: đánh quái lấy kinh nghiệm = điểm cho bang. Top 1 bang lên cấp, top 3: ")
          .append(cfg.guildWarReward1 / 10000).append("/").append(cfg.guildWarReward2 / 10000).append("/")
          .append(cfg.guildWarReward3 / 10000).append(" vạn vàng cho thành viên đang online.\n");
        if (running) {
            sb.append("ĐANG DIỄN RA – còn ").append(minutesLeft()).append(" phút\n");
            List<Map.Entry<Integer, long[]>> list = sorted();
            for (int i = 0; i < list.size() && i < 5; i++) {
                Map.Entry<Integer, long[]> e = list.get(i);
                sb.append(i + 1).append(". ").append(names.get(e.getKey())).append(" - ").append(e.getValue()[0]).append(" điểm\n");
            }
            if (list.isEmpty()) sb.append("Chưa bang nào có điểm.\n");
            if (viewer != null && viewer.getGuildID() > 0) {
                long[] mine = score.get(Integer.valueOf(viewer.getGuildID()));
                sb.append("Bang bạn: ").append(mine == null ? 0 : mine[0]).append(" điểm\n");
            }
        } else if (lastResult.length() > 0) {
            sb.append(lastResult);
        } else {
            sb.append("Chưa có kết quả bang chiến nào.\n");
        }
        if (viewer != null && viewer.getGuildID() <= 0) sb.append("Bạn cần vào bang để tham gia.");
        return sb.toString().trim();
    }
}
