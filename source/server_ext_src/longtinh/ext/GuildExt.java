package longtinh.ext;

import hero.chat.service.ChatServiceImpl;
import hero.guild.EGuildMemberRank;
import hero.guild.Guild;
import hero.guild.GuildMemberProxy;
import hero.guild.message.GuildChangeNotify;
import hero.guild.message.GuildUpNotify;
import hero.guild.message.MemberRankChangeNotify;
import hero.guild.message.RefreshMemberListNotify;
import hero.guild.service.GuildDAO;
import hero.guild.service.GuildServiceImpl;
import hero.map.broadcast.MapSynchronousInfoBroadcast;
import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;
import hero.share.message.Warning;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.TimeZone;

import yoyo.core.queue.ResponseMessageQueue;

/**
 * Bang hoi mo rong: danh sach / tim / xin vao bang, lap bang tu menu, bot lap va vao bang,
 * nang cap bang dung tien (sua loi goc tru tien sai) va su kien "Bang Chien Tuan" tinh diem.
 */
public final class GuildExt {

    private GuildExt() {}

    public static final int NAME_MIN = 2, NAME_MAX = 12;
    private static final Random RND = new Random();

    // ------------------------------------------------------------------ truy cap bang

    @SuppressWarnings("unchecked")
    static List<Guild> allGuilds() {
        List<Guild> out = new ArrayList<Guild>();
        try {
            Field f = GuildServiceImpl.class.getDeclaredField("guildTable");
            f.setAccessible(true);
            HashMap<Integer, Guild> table = (HashMap<Integer, Guild>) f.get(GuildServiceImpl.getInstance());
            synchronized (table) { out.addAll(table.values()); }
        } catch (Throwable t) {
            System.out.println("[GuildExt] khong doc duoc danh sach bang: " + t);
        }
        return out;
    }

    static Guild byName(String name) {
        if (name == null) return null;
        String n = name.trim();
        for (Guild g : allGuilds()) if (g.getName() != null && g.getName().trim().equalsIgnoreCase(n)) return g;
        return null;
    }

    static int onlineCount(Guild g) {
        int n = 0;
        for (GuildMemberProxy m : new ArrayList<GuildMemberProxy>(g.getMemberList())) if (m != null && m.isOnline) n++;
        return n;
    }

    static int maxMembers(Guild g) {
        try { return g.GetMaxMemberNumber(); } catch (Throwable t) { return 20; }
    }

    /** Sap xep: cap bang giam dan, so thanh vien giam dan, ten. */
    static List<Guild> ranked() {
        List<Guild> list = allGuilds();
        Collections.sort(list, new Comparator<Guild>() {
            public int compare(Guild a, Guild b) {
                if (a.getGuildLevel() != b.getGuildLevel()) return b.getGuildLevel() - a.getGuildLevel();
                int wa = GuildWar.totalWins(a.getID()), wb = GuildWar.totalWins(b.getID());
                if (wa != wb) return wb - wa;
                if (a.getMemberNumber() != b.getMemberNumber()) return b.getMemberNumber() - a.getMemberNumber();
                return String.valueOf(a.getName()).compareTo(String.valueOf(b.getName()));
            }
        });
        return list;
    }

    static List<Guild> search(String keyword) {
        List<Guild> out = new ArrayList<Guild>();
        String k = keyword == null ? "" : fold(keyword.trim());
        for (Guild g : ranked()) {
            if (k.length() == 0 || fold(g.getName()).indexOf(k) >= 0
                    || (g.getPresident() != null && fold(g.getPresident().name).indexOf(k) >= 0)) out.add(g);
        }
        return out;
    }

    /** Bo dau tieng Viet + chu thuong de tim kiem khong phan biet dau. */
    static String fold(String s) {
        if (s == null) return "";
        String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return n.replace('đ', 'd').replace('Đ', 'D').toLowerCase();
    }

    static void warn(HeroPlayer p, String msg) {
        if (p == null || BotServiceImpl.isBot(p.getUserID())) return;
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), new Warning(msg));
    }

    static void sendJoined(HeroPlayer p, Guild g, EGuildMemberRank rank) {
        if (p == null || BotServiceImpl.isBot(p.getUserID())) return;
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(),
                GuildExtResponse.joined(g.getName(), rank.value(), g.getGuildLevel()));
    }

    // ------------------------------------------------------------------ xin vao bang

    /** Vao thang bang (bang mo). Tra ve true neu thanh cong. */
    public static synchronized boolean join(HeroPlayer p, int guildId) {
        if (p == null) return false;
        if (p.getGuildID() > 0) { warn(p, "Bạn đã có bang hội, hãy rời bang trước."); return false; }
        Guild g = GuildServiceImpl.getInstance().getGuild(guildId);
        if (g == null) { warn(p, "Bang hội không còn tồn tại."); return false; }
        if (g.getMemberList().size() >= maxMembers(g)) {
            warn(p, "Bang " + g.getName() + " đã đủ " + maxMembers(g) + " thành viên.");
            return false;
        }
        if (!GuildDAO.add(g.getID(), p.getUserID(), p.getName())) {
            warn(p, "Không vào được bang, vui lòng thử lại.");
            return false;
        }
        g.add(p);
        p.setGuildID(g.getID());
        try {
            GuildServiceImpl.getInstance().sendGuildMsg(g, new RefreshMemberListNotify(), p.getID());
            GuildServiceImpl.getInstance().sendGuildMsg(g,
                    new Warning(p.getName() + " đã gia nhập bang hội"), p.getUserID());
        } catch (Throwable ignore) {}
        try {
            GuildChangeNotify change = new GuildChangeNotify(p.getID(), g.getName());
            if (!BotServiceImpl.isBot(p.getUserID())) {
                ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), change);
                ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(),
                        new MemberRankChangeNotify(EGuildMemberRank.NORMAL.value()));
            }
            if (p.where() != null) MapSynchronousInfoBroadcast.getInstance().put(p.where(), change, true, p.getID());
        } catch (Throwable ignore) {}
        sendJoined(p, g, EGuildMemberRank.NORMAL);
        warn(p, "Đã gia nhập bang " + g.getName() + "!");
        ActivityLog.log(p.getUserID(), p.getName(), BotServiceImpl.isBot(p.getUserID()), "guild_join",
                p.getLevel(), p.where() == null ? 0 : p.where().getID(), "", g.getName());
        return true;
    }

    // ------------------------------------------------------------------ lap bang

    public static String checkName(String name) {
        if (name == null) return "Hãy nhập tên bang.";
        String n = name.trim();
        if (n.length() < NAME_MIN || n.length() > NAME_MAX)
            return "Tên bang dài " + NAME_MIN + "–" + NAME_MAX + " ký tự.";
        for (int i = 0; i < n.length(); i++) {
            char c = n.charAt(i);
            if (!(Character.isLetterOrDigit(c) || c == ' ')) return "Tên bang chỉ gồm chữ, số và khoảng trắng.";
        }
        if (byName(n) != null) return "Tên bang \"" + n + "\" đã có người dùng.";
        return null;
    }

    /** Lap bang cho nguoi choi (dung dung luat goc: The lap bang + cap + tien). */
    public static synchronized boolean create(HeroPlayer p, String name) {
        String err = checkName(name);
        if (err != null) { warn(p, err); return false; }
        boolean ok = GuildServiceImpl.getInstance().createGuild(p, name.trim());
        if (ok) {
            Guild g = GuildServiceImpl.getInstance().getGuild(p.getGuildID());
            if (g != null) {
                sendJoined(p, g, EGuildMemberRank.PRESIDENT);
                ChatServiceImpl.getInstance().sendWorldBottomSys(p.getName() + " vừa lập bang hội " + g.getName() + "!");
                ActivityLog.log(p.getUserID(), p.getName(), false, "guild_create", p.getLevel(),
                        p.where() == null ? 0 : p.where().getID(), "", g.getName());
            }
        }
        return ok;
    }

    /** Bot lap bang: bo qua dieu kien item/cap/tien (bang cua he thong). */
    static synchronized Guild createForBot(HeroPlayer p, String name) {
        if (p == null || p.getGuildID() > 0 || byName(name) != null) return null;
        try {
            GuildServiceImpl svc = GuildServiceImpl.getInstance();
            Field idF = GuildServiceImpl.class.getDeclaredField("USABLE_GUILD_ID");
            Field tbF = GuildServiceImpl.class.getDeclaredField("guildTable");
            idF.setAccessible(true); tbF.setAccessible(true);
            @SuppressWarnings("unchecked")
            HashMap<Integer, Guild> table = (HashMap<Integer, Guild>) tbF.get(svc);
            Guild g;
            synchronized (table) {
                int id = idF.getInt(svc);
                idF.setInt(svc, id + 1);
                g = new Guild(id, name, p, 1);
                p.setGuildID(id);
                table.put(Integer.valueOf(id), g);
            }
            GuildDAO.create(g);
            try {
                if (p.where() != null) MapSynchronousInfoBroadcast.getInstance().put(p.where(),
                        new GuildChangeNotify(p.getID(), name), true, p.getID());
            } catch (Throwable ignore) {}
            ChatServiceImpl.getInstance().sendWorldBottomSys(p.getName() + " vừa lập bang hội " + name + "!");
            ActivityLog.log(p.getUserID(), p.getName(), true, "guild_create", p.getLevel(),
                    p.where() == null ? 0 : p.where().getID(), "", name);
            return g;
        } catch (Throwable t) {
            System.out.println("[GuildExt] bot khong lap duoc bang " + name + ": " + t);
            return null;
        }
    }

    // ------------------------------------------------------------------ nang cap bang (sua loi tru tien)

    public static synchronized void guildUp(HeroPlayer p) {
        Guild g = GuildServiceImpl.getInstance().getGuild(p.getGuildID());
        if (g == null) { warn(p, "Bạn không có bang hội."); return; }
        GuildMemberProxy me = g.getMember(p.getUserID());
        if (me == null || me.memberRank != EGuildMemberRank.PRESIDENT) { warn(p, "Chỉ bang chủ mới nâng cấp được bang."); return; }
        if (g.getGuildLevel() >= g.GetMaxLevel()) { warn(p, "Bang đã đạt cấp tối đa."); return; }
        int cost = g.getUpGuildMoney();
        if (p.getMoney() < cost) { warn(p, "Cần " + cost + " vàng để nâng cấp bang."); return; }
        if (!PlayerServiceImpl.getInstance().addMoney(p, -cost, 1.0f, 0, "nang cap bang")) {
            warn(p, "Không trừ được vàng, vui lòng thử lại.");
            return;
        }
        levelUp(g);
        warn(p, "Bang hội đã lên cấp " + g.getGuildLevel() + "!");
    }

    static void levelUp(Guild g) {
        if (g.getGuildLevel() >= g.GetMaxLevel()) return;
        int lv = g.GuildLevelUp();
        GuildDAO.guildUpLevel(g.getID(), lv);
        try {
            GuildServiceImpl.getInstance().sendGuildMsg(g, new GuildUpNotify(lv, maxMembers(g)), 0);
            GuildServiceImpl.getInstance().sendGuildMsg(g,
                    new Warning("Bang hội " + g.getName() + " đã lên cấp " + lv + "!"), 0);
        } catch (Throwable ignore) {}
    }

    // ------------------------------------------------------------------ bot va bang hoi

    private static final String[] GUILD_CHAT = {
        "Anh em trong bang có ai online không?",
        "Tối chủ nhật bang chiến, mọi người nhớ lên nhé!",
        "Ai cần giúp nhiệm vụ thì nhắn trong bang nhé.",
        "Bang mình cố gắng lên top bảng xếp hạng nào!",
        "Mình vừa lên cấp, cảm ơn anh em đã giúp.",
        "Có ai đi phó bản cùng không, mình còn trống chỗ."
    };
    private static final String[] WAR_CHAT = {
        "Bang chiến rồi, anh em đánh quái lấy điểm nào!",
        "Cố lên, bang mình đang bám sát top đầu!",
        "Đừng AFK nhé, mỗi điểm đều quý!",
        "Giữ vững phong độ, sắp hết giờ rồi!"
    };

    static String guildChatLine() {
        String[] src = GuildWar.isRunning() ? WAR_CHAT : GUILD_CHAT;
        return src[RND.nextInt(src.length)];
    }

    /** Bot lap cac bang he thong va gia nhap (de trong cho nguoi that). */
    static void manageBotGuilds(List<HeroPlayer> botPlayers, BotConfig cfg) {
        if (!cfg.botGuildEnabled || botPlayers.isEmpty()) return;
        String[] names = cfg.botGuildNames.split(",");
        List<Guild> botGuilds = new ArrayList<Guild>();
        List<HeroPlayer> free = new ArrayList<HeroPlayer>();
        for (HeroPlayer p : botPlayers) if (p != null && p.isEnable() && p.getGuildID() <= 0) free.add(p);
        Collections.sort(free, new Comparator<HeroPlayer>() {
            public int compare(HeroPlayer a, HeroPlayer b) { return b.getLevel() - a.getLevel(); }
        });
        for (String raw : names) {
            String name = raw.trim();
            if (name.length() == 0) continue;
            Guild g = byName(name);
            if (g == null && !free.isEmpty()) g = createForBot(free.remove(0), name);
            if (g != null) botGuilds.add(g);
        }
        if (botGuilds.isEmpty()) return;
        // moi bot con tu do: vao bang it bot nhat, giu toi da botGuildMemberMax bot moi bang
        int keepSolo = Math.max(2, botPlayers.size() / 10);
        while (free.size() > keepSolo) {
            Guild best = null; int bestBots = Integer.MAX_VALUE;
            for (Guild g : botGuilds) {
                int nb = botsIn(g);
                if (nb < cfg.botGuildMemberMax && g.getMemberList().size() < maxMembers(g) - 3 && nb < bestBots) {
                    best = g; bestBots = nb;
                }
            }
            if (best == null) break;
            HeroPlayer p = free.remove(RND.nextInt(free.size()));
            join(p, best.getID());
        }
    }

    static int botsIn(Guild g) {
        int n = 0;
        for (GuildMemberProxy m : new ArrayList<GuildMemberProxy>(g.getMemberList()))
            if (m != null && BotServiceImpl.isBot(m.userID)) n++;
        return n;
    }

    // ------------------------------------------------------------------ thong tin bang chien

    static String warScheduleText(BotConfig cfg) {
        String[] days = {"", "Chủ nhật", "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7"};
        return days[Calendar.SUNDAY] + " " + two(cfg.weeklyEventHour) + ":" + two(cfg.weeklyEventMinute)
                + ", " + cfg.weeklyGuildWarDurationMin + " phút";
    }

    static String two(int v) { return v < 10 ? "0" + v : String.valueOf(v); }

    static Calendar now(BotConfig cfg) {
        return Calendar.getInstance(TimeZone.getTimeZone(cfg.eventTimezone));
    }
}
