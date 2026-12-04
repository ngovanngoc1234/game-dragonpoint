package longtinh.ext;

import hero.map.EMapType;
import hero.map.Map;
import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * Theo doi tat ca nhan vat dang online (nguoi that va bot) va ghi su kien:
 * login, logout, level_up, map_change, dungeon_enter, dungeon_leave, death, online_stats.
 */
public final class ActivityMonitor implements Runnable {

    private static final class Snap { int lvl; short map; boolean dungeon; boolean dead; String name; boolean bot; }

    private final long interval;
    private final java.util.Map<Integer, Snap> last = new HashMap<Integer, Snap>();
    private long lastStats;

    public ActivityMonitor(long interval) { this.interval = Math.max(2000, interval); }

    public static void start(long interval) {
        Thread t = new Thread(new ActivityMonitor(interval), "LongTinh-ActivityMonitor");
        t.setDaemon(true);
        t.start();
    }

    public void run() {
        while (true) {
            try {
                Thread.sleep(interval);
                scan();
            } catch (InterruptedException e) {
                return;
            } catch (Throwable t) {
                System.out.println("[ActivityMonitor] " + t);
            }
        }
    }

    private void scan() {
        Set<Integer> seen = new HashSet<Integer>();
        Object[] players = PlayerServiceImpl.getInstance().getPlayerList().toArray();
        int online = 0, bots = 0;
        for (Object o : players) {
            HeroPlayer p = (HeroPlayer) o;
            if (p == null || !p.isEnable()) continue;
            Map where = p.where();
            if (where == null) continue;
            int uid = p.getUserID();
            boolean bot = BotServiceImpl.isBot(uid);
            online++; if (bot) bots++;
            seen.add(uid);
            boolean inDungeon = where.getMapType() == EMapType.DUNGEON;
            Snap s = last.get(uid);
            if (s == null) {
                s = new Snap(); s.lvl = p.getLevel(); s.map = where.getID(); s.dungeon = inDungeon; s.dead = p.isDead();
                s.name = p.getName(); s.bot = bot;
                last.put(uid, s);
                ActivityLog.log(uid, p.getName(), bot, "login", p.getLevel(), where.getID(), where.getName(), "");
                continue;
            }
            s.bot = bot;
            if (p.getLevel() > s.lvl) {
                ActivityLog.log(uid, p.getName(), bot, "level_up", p.getLevel(), where.getID(), where.getName(),
                        "Lv " + s.lvl + " -> " + p.getLevel());
            }
            if (where.getID() != s.map) {
                if (inDungeon && !s.dungeon) {
                    ActivityLog.log(uid, p.getName(), bot, "dungeon_enter", p.getLevel(), where.getID(), where.getName(), "");
                } else if (!inDungeon && s.dungeon) {
                    ActivityLog.log(uid, p.getName(), bot, "dungeon_leave", p.getLevel(), where.getID(), where.getName(), "");
                } else {
                    ActivityLog.log(uid, p.getName(), bot, "map_change", p.getLevel(), where.getID(), where.getName(),
                            "tu map " + s.map);
                }
            }
            if (p.isDead() && !s.dead) {
                ActivityLog.log(uid, p.getName(), bot, "death", p.getLevel(), where.getID(), where.getName(), "");
            }
            s.lvl = p.getLevel(); s.map = where.getID(); s.dungeon = inDungeon; s.dead = p.isDead(); s.name = p.getName();
        }
        for (Iterator<java.util.Map.Entry<Integer, Snap>> it = last.entrySet().iterator(); it.hasNext();) {
            java.util.Map.Entry<Integer, Snap> e = it.next();
            if (!seen.contains(e.getKey())) {
                Snap s = e.getValue();
                ActivityLog.log(e.getKey(), s.name, s.bot, "logout", s.lvl, s.map, "", "");
                it.remove();
            }
        }
        long now = System.currentTimeMillis();
        if (now - lastStats >= 10L * 60 * 1000) {
            lastStats = now;
            ActivityLog.log(0, "", false, "online_stats", 0, 0, "",
                    "online=" + online + " nguoi_that=" + (online - bots) + " bot=" + bots);
        }
    }
}
