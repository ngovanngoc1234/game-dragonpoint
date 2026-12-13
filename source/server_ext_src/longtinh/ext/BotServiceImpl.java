package longtinh.ext;

import hero.dungeon.Dungeon;
import hero.dungeon.DungeonDataModel;
import hero.dungeon.service.DungeonDataModelDictionary;
import hero.dungeon.service.DungeonServiceImpl;
import hero.fight.clienthandler.PhysicsAttack;
import hero.group.Group;
import hero.group.service.GroupServiceImpl;
import hero.chat.clienthandler.ChatClientHandler;
import hero.chat.service.ChatServiceImpl;
import hero.guild.service.GuildFightTask;
import hero.guild.service.GuildServiceImpl;
import hero.item.Equipment;
import hero.item.EquipmentInstance;
import hero.item.Goods;
import hero.login.LoginServiceImpl;
import hero.map.EMapType;
import hero.map.Map;
import hero.map.MapModelData;
import hero.map.clienthandler.EnterGame;
import hero.map.service.MapModelDataDict;
import hero.map.service.MapServiceImpl;
import hero.map.service.WorldMapDict;
import hero.npc.Monster;
import hero.npc.message.MonsterEmergeNotify;
import hero.npc.service.NotPlayerServiceImpl;
import hero.player.HeroPlayer;
import hero.player.clienthandler.AcceptRevive;
import hero.player.clienthandler.Walk;
import hero.player.service.PlayerServiceImpl;
import hero.share.EObjectType;
import hero.share.ME2GameObject;
import hero.share.message.Warning;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.NodeList;

import yoyo.core.packet.ContextData;
import yoyo.core.process.AbsClientProcess;
import yoyo.core.queue.ResponseMessageQueue;
import yoyo.service.base.AbsServiceAdaptor;
import yoyo.service.base.session.Session;
import yoyo.service.base.session.SessionServiceImpl;
import yoyo.service.tools.database.DBServiceImpl;

/**
 * 50 bot tu dong: choi game, chat qua handler cua client, va tham gia lich event ngay/tuan.
 * Cac thao tac game van di qua handler goc de giu nguyen luat game va du lieu xep hang.
 */
public class BotServiceImpl extends AbsServiceAdaptor<BotConfig> {

    private static BotServiceImpl instance;
    private static final ConcurrentHashMap<Integer, Boolean> BOT_IDS = new ConcurrentHashMap<Integer, Boolean>();
    private static final String BOT_EQUIPMENT_ID_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS bot_equipment_instance_id ("
          + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY"
          + ") ENGINE=InnoDB AUTO_INCREMENT=1900000000";

    static final String[] NAMES = {
        "Thiên Vũ", "Lam Nhi", "Hàn Phong", "Bạch Liên", "Tiêu Dao", "Mộc Lan", "Phi Long", "Ngọc Hân",
        "Vân Sơn", "Hồng Đào", "Lãnh Nguyệt", "Kim Bảo", "Tử Yên", "Thanh Tùng", "Hải Đăng", "Linh Nhi",
        "Minh Khôi", "Tuyết Mai", "Bá Thiên", "Diệp Chi", "Hắc Long", "Thủy Tiên", "Cuồng Đao", "Ánh Dương",
        "Vô Danh", "Hoa Rơi", "Trấn Ma", "Lưu Ly", "Phong Vân", "Mỹ Ngọc", "Đông Phương", "Tịnh Tâm",
        "Lôi Hổ", "Khả Hân", "Kiếm Tâm", "Nhã Kỳ", "Huyết Ảnh", "Thu Thủy", "Thần Tiễn", "Bảo Ngân",
        "Long Đằng", "Mai Hoa", "Viêm Đế", "Hạ Vy", "Cửu Long", "Gia Hân", "Thiết Quyền", "Lạc Anh",
        "Vạn Lý", "Diễm My"
    };

    private static final String[] MAP_CHAT = {
        "Có ai muốn lập tổ đội đi phụ bản không?",
        "Map này quái cũng đông đấy, mọi người cẩn thận nhé.",
        "Mọi người đang làm nhiệm vụ nào vậy?",
        "Mình vừa đổi sang map này, có ai biết đường đi không?",
        "Ai cần người đi cùng thì gọi mình nhé.",
        "Đánh một lúc là lên cấp nhanh thật."
    };
    private static final String[] GROUP_CHAT = {
        "Mọi người sẵn sàng chưa, mình đi tiếp nhé.",
        "Cảm ơn cả đội, đánh khá vui.",
        "Chờ mình một chút rồi đi tiếp nhé.",
        "Quái phía trước còn nhiều, đi cùng nhau nhé.",
        "Đội mình phối hợp tốt đấy."
    };
    private static final String[] WORLD_CHAT = {
        "Mọi người đang đi hoạt động nào vậy?",
        "Ai cần thêm người đi phụ bản thì cho mình tham gia nhé.",
        "Chúc mọi người chơi vui vẻ!",
        "Có ai đang săn boss không?"
    };

    private final List<Bot> bots = new ArrayList<Bot>();
    private final Random rnd = new Random();
    private final List<MapInfo> maps = new ArrayList<MapInfo>();
    private final List<Equipment> equipmentModels = new ArrayList<Equipment>();
    private long nextDungeonAt, nextStatusAt, nextGuildManageAt;
    private volatile boolean dailyDungeonEventPending;
    static volatile int statAttacks, statWalks, statRevives, statTravels;

    static final class MapInfo { Map map; int avgLevel; int monsters; byte world; }

    private BotServiceImpl() { config = new BotConfig(); }

    public static BotServiceImpl getInstance() {
        if (instance == null) instance = new BotServiceImpl();
        return instance;
    }

    public static boolean isBot(int userId) { return BOT_IDS.containsKey(userId); }

    BotConfig cfg() { return config; }

    /** Goi tu trang quan tri (qua reflection): mo bang chien ngay. */
    public static String startGuildWarNow(int minutes) {
        BotServiceImpl s = getInstance();
        int m = Math.max(5, Math.min(180, minutes <= 0 ? s.config.weeklyGuildWarDurationMin : minutes));
        return GuildWar.start(s.config, m) ? "Đã mở bang chiến " + m + " phút." : "Bang chiến đang diễn ra.";
    }

    public static String guildWarStatus() {
        return GuildWar.infoText(getInstance().config, null);
    }

    @Override
    protected void start() {
        // noi ban do nho truoc khi mo cong dang nhap (chua co nguoi choi nao trong ban do)
        try {
            MapExpander.expandAll();
        } catch (Throwable e) {
            System.out.println("[MapExpand] loi: " + e);
        }
        try {
            MonsterDensity.apply(config.extraMonsterPercent, config.extraMonsterMax, config.extraMonsterMaps);
        } catch (Throwable e) {
            System.out.println("[MonsterDensity] loi: " + e);
        }
        try {
            SkillBalance.flatPhys = config.skillFlatPhys;
            SkillBalance.flatMagic = config.skillFlatMagic;
            SkillBalance.extraTargets = config.skillExtraTargets;
            SkillBalance.cdScale = config.skillCdScale;
            SkillBalance.mpScale = config.skillMpScale;
            SkillBalance.physPerLevel = config.skillPhysPerLevel;
            SkillBalance.magicPerLevel = config.skillMagicPerLevel;
            SkillBalance.magicAttr = config.skillMagicAttr;
            SkillBalance.debugLeft = config.skillDebugLog;
            SkillBalance.norm = new float[] {config.skillNormBase, config.skillNormPerCd, config.skillNormCdCap, config.skillNormAoe,
                    config.skillNormControl, config.skillNormSlow, config.skillNormLv1};
            SkillBalance.apply(config.skillPhysBoost, config.skillPhysFloor, config.skillMagicBoost);
        } catch (Throwable e) {
            System.out.println("[SkillBalance] loi: " + e);
        }
        try {
            RubiFix.run();
        } catch (Throwable e) {
            System.out.println("[RubiFix] loi: " + e);
        }
        startEmbeddedLogin();
        ActivityLog.start();
        ActivityMonitor.start(config.monitorIntervalMs);
        registerShutdownHook();
        try { GuildWar.loadHistory(); } catch (Throwable t) { System.out.println("[GuildWar] " + t); }
        startScheduledEvents();
        try { LongTinhEvents.start(config); } catch (Throwable t) { System.out.println("[Event] khong khoi dong duoc su kien moi: " + t); }
        if (!config.enabled) {
            System.out.println("[Bot] Bot dang tat (bot.xml enabled=false)");
            return;
        }
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    Thread.sleep(config.startDelayMs);
                    bootstrap();
                    startWatchdog();
                    loop(loopGen);
                } catch (InterruptedException ie) {
                    return;
                } catch (Throwable e) {
                    System.out.println("[Bot] dung do loi: " + e);
                    e.printStackTrace();
                }
            }
        }, "LongTinh-Bot");
        t.setDaemon(true);
        t.start();
    }

    private void startScheduledEvents() {
        if (!config.dailyBossEnabled && !config.dailyDungeonEventEnabled
                && !config.weeklyBossEnabled && !config.weeklyGuildWarEnabled) return;
        Thread t = new Thread(new Runnable() {
            public void run() {
                int lastDailyBossDate = -1;
                int lastDungeonDate = -1;
                int lastWeeklyBossDate = -1;
                int lastGuildWarDate = -1;
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        Calendar now = Calendar.getInstance(TimeZone.getTimeZone(config.eventTimezone));
                        int date = now.get(Calendar.YEAR) * 1000 + now.get(Calendar.DAY_OF_YEAR);
                        boolean dailyTime = isInEventWindow(now, config.dailyEventHour, config.dailyEventMinute);
                        boolean weeklyTime = isInEventWindow(now, config.weeklyEventHour, config.weeklyEventMinute);
                        boolean sunday = now.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY;

                        if (dailyTime && config.dailyDungeonEventEnabled && date != lastDungeonDate) {
                            runDailyDungeonEvent();
                            lastDungeonDate = date;
                        }
                        if (config.worldBossEnabled && sunday && weeklyTime
                                && config.weeklyBossEnabled && date != lastWeeklyBossDate) {
                            runBossEvent("event_weekly_boss", "Sự kiện săn boss tuần");
                            lastWeeklyBossDate = date;
                        } else if (config.worldBossEnabled && dailyTime
                                && config.dailyBossEnabled && (!sunday || !config.weeklyBossEnabled || !weeklyTime)
                                && date != lastDailyBossDate) {
                            runBossEvent("event_daily_boss", "Sự kiện săn boss hằng ngày");
                            lastDailyBossDate = date;
                        }
                        if (sunday && weeklyTime && config.weeklyGuildWarEnabled && date != lastGuildWarDate) {
                            runWeeklyGuildWar();
                            lastGuildWarDate = date;
                        }
                        Thread.sleep(10000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (Throwable e) {
                        System.out.println("[Event] Loi bo lap lich: " + e);
                        e.printStackTrace();
                        try { Thread.sleep(10000); } catch (InterruptedException interrupted) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            }
        }, "LongTinh-EventScheduler");
        t.setDaemon(true);
        t.start();
    }

    private static boolean isInEventWindow(Calendar now, int hour, int minute) {
        return now.get(Calendar.HOUR_OF_DAY) == hour
                && now.get(Calendar.MINUTE) >= minute
                && now.get(Calendar.MINUTE) < minute + 5;
    }

    private void runBossEvent(String event, String title) {
        try {
            if (!spawnWorldBoss(title)) {
                System.out.println("[Event] Bo qua " + event + " vi boss cu van con song.");
                ActivityLog.log(0, "", false, event, 0, config.worldBossMapId, "", "boss da ton tai");
                return;
            }
            announceEvent(title + " da bat dau tai map " + config.worldBossMapId + "!");
            ActivityLog.log(0, "", false, event, 0, config.worldBossMapId, "", "boss da xuat hien");
        } catch (Exception e) {
            System.out.println("[Event] Khong the bat dau " + event + ": " + e);
            e.printStackTrace();
            ActivityLog.log(0, "", false, "event_error", 0, config.worldBossMapId, "", event + ": " + e);
        }
    }

    private boolean spawnWorldBoss(String eventTitle) {
        Map map = MapServiceImpl.getInstance().getNormalMapByID((short) config.worldBossMapId);
        if (map == null) throw new IllegalStateException("Khong tim thay map " + config.worldBossMapId);
        for (Object object : map.getMonsterList().toArray()) {
            Monster existing = (Monster) object;
            if (config.worldBossModelId.equals(existing.getModelID()) && !existing.isDead()) {
                System.out.println("[WorldBoss] " + eventTitle + " bo qua: boss van con tren map " + map.getID());
                return false;
            }
        }

        Monster boss = NotPlayerServiceImpl.getInstance().buildMonsterInstance(config.worldBossModelId);
        if (boss == null) throw new IllegalStateException("Khong tim thay mau boss " + config.worldBossModelId);
        short x = map.getBornX();
        short y = map.getBornY();
        boss.setCellX(x);
        boss.setCellY(y);
        boss.setOrgMap(map);
        boss.setOrgX(x);
        boss.setOrgY(y);
        boss.setExistsTime(3600 * 1000);   // mili giay: 3600 = 3,6 giay la boss bien mat ngay
        boss.live(map);
        if (!map.getMonsterList().add(boss)) {
            throw new IllegalStateException("Khong the them boss vao map " + map.getID());
        }
        boss.active();

        int failures = 0;
        for (Object object : map.getPlayerList().toArray()) {
            if (!(object instanceof HeroPlayer)) continue;
            HeroPlayer player = (HeroPlayer) object;
            if (!ResponseMessageQueue.getInstance().put(player.getMsgQueueIndex(),
                    new MonsterEmergeNotify(boss.getID(), x, y))) failures++;
            if (!ResponseMessageQueue.getInstance().put(player.getMsgQueueIndex(),
                    new Warning("Sự kiện săn boss Long Tinh Vương đã bắt đầu!"))) failures++;
        }
        System.out.println("[WorldBoss] " + eventTitle + ": Long Tinh Vuong da xuat hien tai map " + map.getID()
                + " (" + map.getName() + "), vi tri " + x + "," + y
                + (failures == 0 ? "" : "; khong gui duoc " + failures + " thong bao"));
        return true;
    }

    private void runDailyDungeonEvent() {
        announceEvent("Sự kiện phó bản hằng ngày đã bắt đầu! Các tổ đội có thể tham gia phó bản.");
        ActivityLog.log(0, "", false, "event_daily_dungeon", 0, 0, "", "bat dau su kien phu ban");
        if (config.enabled) dailyDungeonEventPending = true;
    }

    private void runWeeklyGuildWar() {
        if (!GuildWar.start(config, config.weeklyGuildWarDurationMin)) {
            announceEvent("Bang chiến tuần đang diễn ra.");
        }
    }

    private void announceEvent(String message) {
        try {
            ChatServiceImpl.getInstance().sendWorldBottomSys(message);
        } catch (Throwable e) {
            System.out.println("[Event] Khong gui duoc thong bao: " + e);
        }
    }

    /** Chay luon may chu dang nhap (cong 7000) va dich vu diem (cong 999) trong cung tien trinh game server. */
    private void startEmbeddedLogin() {
        if (!config.embeddedLogin) return;
        try {
            final Class<?> gw = Class.forName("longtinh.login.LoginGateway");
            Thread t = new Thread(new Runnable() {
                public void run() {
                    try {
                        Thread.sleep(3000);   // doi RMI cua game server san sang
                        gw.getMethod("main", String[].class).invoke(null, (Object) new String[]{ config.loginConfig });
                    } catch (Throwable e) {
                        // main() goi qua reflection -> loi that nam trong getCause()
                        Throwable cause = e instanceof java.lang.reflect.InvocationTargetException && e.getCause() != null
                                ? e.getCause() : e;
                        System.out.println("[Login] khong khoi dong duoc may chu dang nhap: " + cause.getMessage());
                        System.err.println("[Login] khong khoi dong duoc may chu dang nhap: " + cause);
                    }
                }
            }, "LongTinh-LoginStarter");
            t.setDaemon(true);
            t.start();
        } catch (ClassNotFoundException e) {
            System.out.println("[Login] khong co longtinh-login.jar, bo qua may chu dang nhap tich hop");
        }
    }

    // ------------------------------------------------------------------ khoi tao

    private void bootstrap() throws Exception {
        ActivityLog.execute("CREATE TABLE IF NOT EXISTS bot_player (user_id INT NOT NULL PRIMARY KEY,"
                + " account_id INT NOT NULL, nickname VARCHAR(24) NOT NULL, create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
                + " ENGINE=InnoDB DEFAULT CHARSET=utf8");
        ActivityLog.execute(BOT_EQUIPMENT_ID_TABLE_SQL);
        indexMaps();
        indexEquipment();
        int n = Math.min(config.count, NAMES.length);
        for (int i = 0; i < n; i++) {
            try {
                Bot b = ensureBot(i);
                if (b != null && login(b)) {
                    bots.add(b);
                    BOT_IDS.put(b.userId, Boolean.TRUE);
                    ActivityLog.log(b.userId, b.name, true, "bot_online", b.p.getLevel(), b.p.where().getID(), b.p.where().getName(), "");
                }
                Thread.sleep(300);
            } catch (Throwable e) {
                System.out.println("[Bot] khong khoi tao duoc bot " + i + ": " + e);
            }
        }
        nextDungeonAt = System.currentTimeMillis()
                + Math.min(5L, config.dungeonIntervalMin) * 60L * 1000;
        System.out.println("[Bot] " + bots.size() + " bot dang hoat dong");
    }

    private void registerShutdownHook() {
        // Proxool tu dong dong pool 'HERO' ngay khi tat may (chay song song voi hook nay) -> luu nhan vat that bai
        // ("unregistered pool 'HERO'"). Tat hook cua proxool, tu dong pool SAU KHI luu xong.
        try {
            org.logicalcobwebs.proxool.ProxoolFacade.disableShutdownHook();
        } catch (Throwable t) {
            System.out.println("[Shutdown] khong tat duoc hook proxool: " + t);
        }
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            public void run() {
                int saved = 0, failed = 0;
                Object[] players = PlayerServiceImpl.getInstance().getPlayerList().toArray();
                for (Object value : players) {
                    if (!(value instanceof HeroPlayer)) continue;
                    HeroPlayer player = (HeroPlayer) value;
                    Map where = player.where();
                    int mapId = where == null ? 0 : where.getID();
                    String mapName = where == null ? "" : where.getName();
                    ActivityLog.log(player.getUserID(), player.getName(),
                            BotServiceImpl.isBot(player.getUserID()), "server_shutdown",
                            player.getLevel(), mapId, mapName, "luu nhan vat truoc khi tat server");
                    try {
                        if (PlayerServiceImpl.getInstance().dbUpdate(player)) {
                            saved++;
                        } else {
                            failed++;
                            System.out.println("[Shutdown] khong luu duoc nhan vat " + player.getName());
                        }
                    } catch (Throwable e) {
                        failed++;
                        System.out.println("[Shutdown] loi luu nhan vat " + player.getName() + ": " + e);
                        e.printStackTrace();
                    }
                }
                System.out.println("[Shutdown] da luu " + saved + " nhan vat" + (failed > 0 ? ", loi " + failed : ""));
                ActivityLog.stopAndFlush(15000);
                try {
                    org.logicalcobwebs.proxool.ProxoolFacade.shutdown(0);
                } catch (Throwable ignore) {
                }
            }
        }, "LongTinh-ShutdownSave"));
    }

    private void indexMaps() {
        try {
            for (MapModelData m : MapModelDataDict.getInstance().getMapModelDataList()) {
                Map map = MapServiceImpl.getInstance().getNormalMapByID(m.id);
                if (map == null || map.getMapType() != EMapType.GENERIC) continue;
                Object[] ms = map.getMonsterList().toArray();
                if (ms.length < 3) continue;
                int sum = 0;
                for (Object o : ms) sum += ((ME2GameObject) o).getLevel();
                MapInfo mi = new MapInfo();
                mi.map = map; mi.monsters = ms.length; mi.avgLevel = sum / ms.length;
                try { mi.world = WorldMapDict.getInstance().getTypeWorldMapByMapID(map.getID()); } catch (Throwable t) { mi.world = 0; }
                maps.add(mi);
            }
        } catch (Throwable t) {
            System.out.println("[Bot] khong doc duoc danh sach map: " + t);
        }
        System.out.println("[Bot] " + maps.size() + " map co quai de bot luyen cap");
    }

    private void indexEquipment() {
        String[] files = {
            "res/data/goods/weapon/weapon.xml",
            "res/data/goods/armor/clothes.xml",
            "res/data/goods/armor/glove.xml",
            "res/data/goods/armor/hat.xml",
            "res/data/goods/armor/shoes.xml",
            "res/data/goods/armor/necklace.xml",
            "res/data/goods/armor/haoquang.xml"
        };
        HashSet<Integer> seen = new HashSet<Integer>();
        for (String path : files) {
            File file = new File(path);
            if (!file.isFile()) {
                System.out.println("[Bot] khong tim thay danh sach trang bi: " + file.getAbsolutePath());
                continue;
            }
            try {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                NodeList rows = factory.newDocumentBuilder().parse(file).getElementsByTagName("data");
                for (int i = 0; i < rows.getLength(); i++) {
                    org.w3c.dom.Element row = (org.w3c.dom.Element) rows.item(i);
                    NodeList ids = row.getElementsByTagName("id");
                    if (ids.getLength() == 0) continue;
                    int id = Integer.parseInt(ids.item(0).getTextContent().trim());
                    if (!seen.add(Integer.valueOf(id))) continue;
                    Goods goods = hero.item.service.GoodsServiceImpl.getInstance().getGoodsByID(id);
                    if (goods instanceof Equipment) equipmentModels.add((Equipment) goods);
                }
            } catch (Exception e) {
                System.out.println("[Bot] khong nap duoc trang bi tu " + file.getPath() + ": " + e);
            }
        }
        System.out.println("[Bot] da nap " + equipmentModels.size() + " mau trang bi de nang cap");
    }

    private Bot ensureBot(int i) throws Exception {
        String name = NAMES[i];
        int accountId = config.accountIdBase + i;
        Integer uid = queryInt("SELECT user_id FROM bot_player WHERE account_id=? LIMIT 1",
                String.valueOf(accountId));
        if (uid == null) uid = queryInt("SELECT user_id FROM player WHERE nickname=? LIMIT 1", name);
        if (uid == null) {
            Integer max = queryInt("SELECT IFNULL(MAX(user_id),1000) FROM player", null);
            int newId = (max == null ? 1000 : max) + 1;
            short vocation = (short) (i % 4 + 1);          // 1 Luc si, 2 Sai hau, 3 Phap su, 4 Phu thuy
            short clan = (short) (i % 2 + 1);              // 1 Long, 2 Ma
            short sex = (short) (i % 3 == 0 ? 2 : 1);
            LoginServiceImpl.getInstance().createRole(accountId, config.serverId, newId,
                    new String[]{ name, String.valueOf(clan), String.valueOf(vocation), String.valueOf(sex), "3" });
            uid = queryInt("SELECT user_id FROM player WHERE nickname=? LIMIT 1", name);
            if (uid == null) {
                System.out.println("[Bot] tao nhan vat that bai: " + name);
                return null;
            }
            update("INSERT IGNORE INTO bot_player(user_id,account_id,nickname) VALUES (" + uid + "," + accountId + ",?)", name);
            ActivityLog.log(uid, name, true, "bot_created", 1, 0, "", "vocation=" + vocation + " clan=" + clan);
        } else {
            Integer acc = queryInt("SELECT account_id FROM player WHERE user_id=" + uid, null);
            if (acc != null) accountId = acc;
            update("INSERT IGNORE INTO bot_player(user_id,account_id,nickname) VALUES (" + uid + "," + accountId + ",?)", name);
        }
        Bot b = new Bot();
        b.index = i; b.userId = uid; b.accountId = accountId; b.name = name;
        return b;
    }

    private boolean login(Bot b) {
        int sid = LoginServiceImpl.getInstance().login(b.userId, b.accountId);
        if (sid == -1 || sid == 0) return false;   // ID phien sinh theo thoi gian, co the am

        b.sessionId = sid;
        invoke(new EnterGame(), sid, (short) 0x2a01, new byte[]{ 3 });
        b.p = PlayerServiceImpl.getInstance().getPlayerBySessionID(sid);
        if (b.p == null) return false;
        if (config.botExpRate > 1.0f) b.p.changeExperienceModulus(config.botExpRate - 1.0f);
        b.homeMap = b.p.where();
        long now = System.currentTimeMillis();
        b.nextActAt = now + rnd.nextInt(3000);
        b.nextChatAt = now + 20L * 1000 + rnd.nextInt(100 * 1000);
        // Kenh the gioi (bang tin): rai deu cho 50 bot -> trung binh vai phut co 1 tin, khong doi 3 tieng moi noi lan dau.
        b.nextWorldChatAt = now + 2L * 60 * 1000 + rnd.nextInt(Math.max(1, config.botWorldChatIntervalMin) * 60 * 1000);
        b.nextGearUpgradeAt = now + 5L * 60 * 1000 + rnd.nextInt(5 * 60 * 1000);
        return true;
    }

    // ------------------------------------------------------------------ vong lap

    // ---- chong treo: nhip tim vong lap + watchdog tu khoi dong lai vong lap neu dung qua 60 giay ----
    private volatile long loopBeat;
    private volatile int loopGen;
    private volatile Thread loopThread;
    private int pathBudget;

    private void startWatchdog() {
        loopThread = Thread.currentThread();
        loopBeat = System.currentTimeMillis();
        Thread w = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(15000);
                        long idle = System.currentTimeMillis() - loopBeat;
                        if (idle < 60000) continue;
                        Thread old = loopThread;
                        StringBuilder st = new StringBuilder();
                        if (old != null) for (StackTraceElement e : old.getStackTrace()) st.append("\n    at ").append(e);
                        System.out.println("[BotWatchdog] vong lap bot dung " + (idle / 1000) + "s, khoi dong lai." + st);
                        ActivityLog.log(0, "", false, "bot_watchdog", 0, 0, "", "vong lap dung " + (idle / 1000) + "s");
                        final int gen = ++loopGen;
                        if (old != null) old.interrupt();
                        loopBeat = System.currentTimeMillis();
                        Thread t = new Thread(new Runnable() {
                            public void run() {
                                loopThread = Thread.currentThread();
                                try { loop(gen); } catch (InterruptedException ie) { /* the he moi se thay */ }
                                catch (Throwable e) { System.out.println("[Bot] vong lap moi dung: " + e); }
                            }
                        }, "LongTinh-Bot-" + gen);
                        t.setDaemon(true);
                        t.start();
                    } catch (InterruptedException e) {
                        return;
                    } catch (Throwable e) {
                        System.out.println("[BotWatchdog] " + e);
                    }
                }
            }
        }, "LongTinh-BotWatchdog");
        w.setDaemon(true);
        w.start();
    }

    private void loop(int gen) throws InterruptedException {
        while (gen == loopGen) {
            long now = System.currentTimeMillis();
            loopBeat = now;
            pathBudget = 8;   // toi da 8 lan tim duong / vong de khong ton CPU
            for (Bot b : bots) {
                if (gen != loopGen) return;
                long t0 = System.currentTimeMillis();
                loopBeat = t0;
                try {
                    keepAlive(b);
                    if (b.p == null || !b.p.isEnable()) { relogin(b); continue; }
                    if (now >= b.nextActAt) act(b, now);
                    maybeChat(b, now);
                    if (now >= b.nextGearUpgradeAt) {
                        b.nextGearUpgradeAt = now + config.botGearUpgradeIntervalMin * 60L * 1000;
                        upgradeBotEquipment(b);
                    }
                } catch (Throwable t) {
                    b.nextActAt = now + 3000;
                    b.target = null; b.path = null;
                    if (b.errors++ < 5) System.out.println("[Bot] " + b.name + ": " + t);
                }
                long spent = System.currentTimeMillis() - t0;
                if (spent > 2000) {
                    b.nextActAt = System.currentTimeMillis() + 30000;   // bot cham bat thuong: cho nghi, khong keo ca vong lap
                    b.target = null; b.path = null;
                    System.out.println("[Bot] " + b.name + " xu ly cham " + spent + "ms, tam nghi 30s");
                }

            }
            if (now >= nextStatusAt) { nextStatusAt = now + 60000; status(); }
            if (now >= nextGuildManageAt) {
                nextGuildManageAt = now + 5L * 60 * 1000;
                try {
                    List<HeroPlayer> ps = new ArrayList<HeroPlayer>();
                    for (Bot b : bots) if (b.p != null && b.p.isEnable()) ps.add(b.p);
                    GuildExt.manageBotGuilds(ps, config);
                } catch (Throwable t) { System.out.println("[Bot] bang hoi loi: " + t); }
            }
            if (dailyDungeonEventPending) {
                dailyDungeonEventPending = false;
                try { startDungeonRuns(); }
                catch (Throwable t) {
                    System.out.println("[Event] Khong the cho bot tham gia phu ban hang ngay: " + t);
                    t.printStackTrace();
                    ActivityLog.log(0, "", false, "event_error", 0, 0, "", "daily dungeon: " + t);
                }
            }
            if (now >= nextDungeonAt) {
                nextDungeonAt = now + config.dungeonIntervalMin * 60L * 1000;
                try { startDungeonRuns(); } catch (Throwable t) { System.out.println("[Bot] pho ban loi: " + t); }
            }
            Thread.sleep(config.tickMs);
        }
    }

    private void upgradeBotEquipment(Bot bot) throws Exception {
        HeroPlayer player = bot.p;
        if (player == null || !player.isEnable() || player.isDead() || equipmentModels.isEmpty()) return;

        Equipment target = null;
        EquipmentInstance current = null;
        int targetSlot = -1;
        for (Equipment model : equipmentModels) {
            if (model.getNeedLevel() <= 0 || model.getNeedLevel() > player.getLevel()
                    || !model.canBeUse(player.getVocation())) continue;
            int slot = model.getWearBodyPart().value();
            if (slot < 0 || slot >= player.getBodyWear().getSize()) continue;
            EquipmentInstance worn = player.getBodyWear().get(slot);
            int wornLevel = worn == null ? 0 : worn.getArchetype().getNeedLevel();
            if (model.getNeedLevel() <= wornLevel) continue;
            if (player.getMoney() < Math.max(1, model.getSellPrice())) continue;
            if (worn != null && player.getInventory().getEquipmentBag().getEmptyGridNumber() <= 0) continue;
            if (target == null || model.getNeedLevel() > target.getNeedLevel()
                    || (model.getNeedLevel() == target.getNeedLevel()
                        && model.getSellPrice() < target.getSellPrice())) {
                target = model;
                current = worn;
                targetSlot = slot;
            }
        }
        if (target == null) return;

        int cost = Math.max(1, target.getSellPrice());

        int instanceId = reserveBotEquipmentInstanceId();
        EquipmentInstance replacement = EquipmentInstance.init(target, player.getUserID(),
                player.getUserID(), instanceId, target.getMaxDurabilityPoint(),
                target.existSeal(), target.getBindType() == 3);
        if (replacement == null) throw new IllegalStateException("khong tao duoc trang bi " + target.getID());

        int bagIndex = -1;
        if (current != null) {
            if (player.getBodyWear().remove(current) < 0) return;
            try {
                bagIndex = player.getInventory().addEquipmentIns(current);
            } catch (Exception e) {
                player.getBodyWear().wear(current);
                throw e;
            }
            if (bagIndex < 0) {
                player.getInventory().getEquipmentBag().remove(current);
                player.getBodyWear().wear(current);
                return;
            }
        }

        try {
            persistBotEquipmentUpgrade(player, current, bagIndex, replacement, cost);
        } catch (Exception e) {
            if (current != null) {
                player.getInventory().getEquipmentBag().remove(current);
                player.getBodyWear().wear(current);
            }
            throw e;
        }

        player.getBodyWear().wear(replacement);
        player.addMoney(-cost);
        PlayerServiceImpl.getInstance().refreshRoleProperty(player);
        String oldName = current == null ? "trong" : current.getArchetype().getName();
        ActivityLog.log(bot.userId, bot.name, true, "bot_gear_upgrade", player.getLevel(),
                player.where() == null ? 0 : player.where().getID(),
                player.where() == null ? "" : player.where().getName(),
                oldName + " -> " + target.getName() + ", gia " + cost + ", o " + targetSlot);
    }

    private int reserveBotEquipmentInstanceId() throws Exception {
        // Dung bo dem ID cua chinh game server (MAX(instance_id)+1 luc khoi dong): ID tu bang rieng
        // (bat dau 1.900.000.000) co the trung voi ID may chu cap sau nay.
        for (int attempt = 0; attempt < 5; attempt++) {
            int id = hero.share.service.IDManager.buildEquipmentInsID();
            Integer exists = queryInt("SELECT COUNT(*) FROM equipment_instance WHERE instance_id=?", String.valueOf(id));
            if (exists != null && exists.intValue() == 0) return id;
        }
        return reserveBotEquipmentInstanceIdFromTable();
    }

    private int reserveBotEquipmentInstanceIdFromTable() throws Exception {
        Connection c = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            c = DBServiceImpl.getInstance().getConnection();
            ps = c.prepareStatement("INSERT INTO bot_equipment_instance_id () VALUES ()",
                    Statement.RETURN_GENERATED_KEYS);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (!rs.next()) throw new SQLException("MySQL khong tra ID trang bi bot");
            int id = rs.getInt(1);
            if (!c.getAutoCommit()) c.commit();
            Integer exists = queryInt("SELECT COUNT(*) FROM equipment_instance WHERE instance_id=?", String.valueOf(id));
            if (exists == null || exists.intValue() != 0) {
                throw new SQLException("ID trang bi bot bi trung: " + id);
            }
            return id;
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignore) {}
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    private void persistBotEquipmentUpgrade(HeroPlayer player, EquipmentInstance oldItem,
            int bagIndex, EquipmentInstance newItem, int cost) throws Exception {
        Connection c = null;
        PreparedStatement ps = null;
        boolean originalAutoCommit = true;
        boolean autoCommitRead = false;
        try {
            c = DBServiceImpl.getInstance().getConnection();
            originalAutoCommit = c.getAutoCommit();
            autoCommitRead = true;
            c.setAutoCommit(false);
            ps = c.prepareStatement("INSERT INTO equipment_instance"
                    + "(instance_id,equipment_id,creator_user_id,owner_user_id,current_durability,be_sealed,bind,owner_type)"
                    + " VALUES (?,?,?,?,?,?,?,?)");
            ps.setInt(1, newItem.getInstanceID());
            ps.setInt(2, newItem.getArchetype().getID());
            ps.setInt(3, newItem.getCreatorUserID());
            ps.setInt(4, newItem.getOwnerUserID());
            ps.setInt(5, newItem.getCurrentDurabilityPoint());
            ps.setInt(6, newItem.existSeal() ? 1 : 0);
            ps.setInt(7, newItem.isBind() ? 1 : 0);
            ps.setInt(8, newItem.getOwnerType());
            ps.executeUpdate();
            ps.close();
            ps = null;

            if (oldItem != null) {
                ps = c.prepareStatement("UPDATE player_carry_equipment SET container_type=?,package_index=?"
                        + " WHERE instance_id=? AND user_id=? AND container_type=?");
                ps.setInt(1, player.getInventory().getEquipmentBag().getContainerType());
                ps.setInt(2, bagIndex);
                ps.setInt(3, oldItem.getInstanceID());
                ps.setInt(4, player.getUserID());
                ps.setInt(5, player.getBodyWear().getContainerType());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("khong chuyen duoc trang bi cu vao tui: " + oldItem.getInstanceID());
                }
                ps.close();
                ps = null;
            }

            ps = c.prepareStatement("INSERT INTO player_carry_equipment"
                    + "(instance_id,user_id,container_type,package_index) VALUES (?,?,?,?)");
            ps.setInt(1, newItem.getInstanceID());
            ps.setInt(2, player.getUserID());
            ps.setInt(3, player.getBodyWear().getContainerType());
            ps.setInt(4, -1);
            ps.executeUpdate();
            ps.close();
            ps = null;

            ps = c.prepareStatement("UPDATE player SET money=money-? WHERE user_id=? AND money>=?");
            ps.setInt(1, cost);
            ps.setInt(2, player.getUserID());
            ps.setInt(3, cost);
            if (ps.executeUpdate() != 1) throw new SQLException("so du bot da thay doi truoc khi mua trang bi");
            c.commit();
        } catch (Exception e) {
            if (c != null) {
                try { c.rollback(); } catch (Exception rollbackError) { e.addSuppressed(rollbackError); }
            }
            throw e;
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null && autoCommitRead) c.setAutoCommit(originalAutoCommit); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    private void status() {
        int on = 0, dead = 0, inDg = 0, lvSum = 0, lvMax = 0, kills = 0, tgt = 0;
        for (Bot b : bots) {
            if (b.p == null || !b.p.isEnable()) continue;
            on++; if (b.p.isDead()) dead++; if (b.dungeon != null) inDg++; if (b.target != null) tgt++;
            lvSum += b.p.getLevel(); lvMax = Math.max(lvMax, b.p.getLevel()); kills += b.kills;
        }
        System.out.println("[Bot] online=" + on + " chet=" + dead + " trong_pho_ban=" + inDg + " dang_danh=" + tgt
                + " cap_TB=" + (on == 0 ? 0 : lvSum / on) + " cap_max=" + lvMax + " giet=" + kills
                + " | lenh: danh=" + statAttacks + " di=" + statWalks + " hoi_sinh=" + statRevives + " doi_map=" + statTravels);
    }

    private void keepAlive(Bot b) {
        Session s = SessionServiceImpl.getInstance().getSession(b.sessionId);
        if (s != null) s.refreshTime = System.currentTimeMillis();
        if (b.p != null) {
            try { ResponseMessageQueue.getInstance().get(b.p.getMsgQueueIndex()); } catch (Throwable ignore) {}
        }
    }

    private void relogin(Bot b) {
        long now = System.currentTimeMillis();
        if (now < b.reloginAt) return;
        b.reloginAt = now + 60000;
        HeroPlayer p = PlayerServiceImpl.getInstance().getPlayerByUserID(b.userId);
        if (p != null && p.isEnable()) { b.p = p; return; }
        login(b);
    }

    private void act(Bot b, long now) {
        HeroPlayer p = b.p;
        b.nextActAt = now + 450 + rnd.nextInt(350);

        if (p.isDead()) {
            if (b.deadSince == 0) b.deadSince = now;
            if (now - b.deadSince > 8000) { revive(b); b.deadSince = 0; b.path = null; }
            return;
        }
        b.deadSince = 0;

        Map where = p.where();
        if (where == null) return;
        if (where != b.lastMap) {   // doi map: xoa duong di va danh sach quai khong toi duoc
            b.lastMap = where; b.path = null; b.badTargets.clear(); b.target = null;
            b.lastMoveAt = now; b.lastProgressAt = now; b.stuckCount = 0;
        }
        if (p.getCellX() != b.lastX || p.getCellY() != b.lastY) {
            b.lastX = p.getCellX(); b.lastY = p.getCellY(); b.lastMoveAt = now;
        }

        int hpMax = Math.max(1, p.getActualProperty().getHpMax());
        int hpPct = (int) ((long) p.getHp() * 100 / hpMax);
        // tu hoi mau khi ngoai giao tranh
        if (!p.isInFighting() && hpPct < 60) {
            p.setHp(hpMax);
            try { p.setMp(p.getActualProperty().getMpMax()); } catch (Throwable ignore) {}
            b.fleeUntil = 0;
        }

        if (b.dungeon != null) { dungeonTick(b, now); return; }

        // mau thap giua tran: rut lui khoi quai roi hoi mau (khong lao vao chet)
        if (b.fleeUntil > now) { flee(b, now); return; }
        if (p.isInFighting() && hpPct < 25 && (b.target == null || !isBoss(b.target))) {
            b.fleeUntil = now + 5000; b.target = null; b.path = null;
            flee(b, now);
            return;
        }

        Monster target = pickTarget(b, where, now);
        if (target == null) {
            if (++b.idleTicks > 8) { travel(b); b.idleTicks = 0; }
            else wander(b, now);
            return;
        }
        b.idleTicks = 0;

        // khong tien trien voi muc tieu (khong lai gan, khong mat mau) qua 9 giay -> bo qua con nay
        if (now - b.lastProgressAt > 9000) {
            giveUpTarget(b, now, "khong tien trien");
            return;
        }
        approachOrHit(b, target, now);

        // khong giet duoc gi trong 10 phut -> sang map khac
        if (now - b.lastKillAt > 600000 && now - b.lastTravelCheck > 60000) {
            b.lastTravelCheck = now; b.lastKillAt = now;
            travel(b);
            return;
        }
        // doi map khi qua manh so voi quai
        if (now - b.lastTravelCheck > 120000) {
            b.lastTravelCheck = now;
            MapInfo cur = infoOf(where);
            if (cur != null && p.getLevel() - cur.avgLevel > 6) travel(b);
        }
    }

    private void giveUpTarget(Bot b, long now, String why) {
        if (b.target != null) b.badTargets.put(Integer.valueOf(b.target.getID()), Long.valueOf(now + 90000));
        b.target = null; b.lastHitTarget = null; b.path = null;
        b.lastProgressAt = now;
        if (++b.stuckCount >= 4) unstick(b, now);
    }

    /** Ket that su: dua ve diem hoi sinh cua map (lan 3 lien tiep thi doi map). */
    private void unstick(Bot b, long now) {
        b.stuckCount = 0;
        HeroPlayer p = b.p;
        Map w = p.where();
        if (w == null) return;
        if (++b.unstuckCount >= 3 || w.getMapType() != EMapType.GENERIC) {
            b.unstuckCount = 0;
            travel(b);
            return;
        }
        int[] spot = BotPath.nearestFree(w, w.getBornX(), w.getBornY(), 8);
        if (spot == null) { travel(b); return; }
        p.setCellX((short) spot[0]); p.setCellY((short) spot[1]);
        p.gotoMap(w);
        b.path = null; b.badTargets.clear();
        ActivityLog.log(b.userId, b.name, true, "bot_unstuck", p.getLevel(), w.getID(), w.getName(), "ve diem hoi sinh");
    }

    /** Chon quai thong minh: uu tien con dang danh minh, gan, vua cap, it bot khac dang danh, khong cuop quai nguoi that. */
    private Monster pickTarget(Bot b, Map where, long now) {
        HeroPlayer p = b.p;
        Monster cur = b.target;
        if (cur != null && cur.where() == where && cur.isEnable() && !cur.isDead()) {
            int hp = cur.getHp();
            int d = Math.abs(cur.getCellX() - p.getCellX()) + Math.abs(cur.getCellY() - p.getCellY());
            if (hp < b.targetHpSeen || d < b.targetBestDist) b.lastProgressAt = now;
            if (hp < b.targetHpSeen) b.targetHpSeen = hp;
            if (d < b.targetBestDist) b.targetBestDist = d;
            if (!stolenFrom(cur, p)) return cur;
            giveUpTarget(b, now, "nguoi khac dang danh");
            return null;
        }
        if (cur != null && cur.isDead() && cur.where() == where && b.lastHitTarget == cur) {
            b.kills++;
            b.lastKillAt = now; b.stuckCount = 0; b.unstuckCount = 0;
            if (config.logBotKills || isBoss(cur)) {
                ActivityLog.log(b.userId, b.name, true, isBoss(cur) ? "boss_kill" : "kill",
                        p.getLevel(), where.getID(), where.getName(), cur.getName());
            }
        }
        b.target = null; b.lastHitTarget = null; b.path = null;

        // dem so bot dang nham moi con quai (tranh ca dan bu vao mot con)
        java.util.HashMap<Integer, Integer> crowd = new java.util.HashMap<Integer, Integer>();
        for (Bot o : bots) {
            if (o == b || o.target == null) continue;
            Integer k = Integer.valueOf(o.target.getID());
            Integer c = crowd.get(k);
            crowd.put(k, Integer.valueOf(c == null ? 1 : c.intValue() + 1));
        }
        boolean inDungeon = where.getMapType() == EMapType.DUNGEON;
        Monster best = null, weakest = null, attacker = null;
        int bestScore = Integer.MAX_VALUE, attackerD = Integer.MAX_VALUE;
        for (Object o : where.getMonsterList().toArray()) {
            Monster m = (Monster) o;
            if (m == null || !m.isEnable() || m.isDead()) continue;
            Long bad = b.badTargets.get(Integer.valueOf(m.getID()));
            if (bad != null) { if (bad.longValue() > now) continue; b.badTargets.remove(Integer.valueOf(m.getID())); }
            int d = Math.abs(m.getCellX() - p.getCellX()) + Math.abs(m.getCellY() - p.getCellY());
            HeroPlayer at = null;
            try { at = m.getAttackTarget(); } catch (Throwable ignore) {}
            if (at == p) {   // dang bi con nay danh -> danh tra truoc
                if (d < attackerD) { attackerD = d; attacker = m; }
                continue;
            }
            if (stolenFrom(m, p)) continue;
            boolean boss = isBoss(m);
            if (boss && !inDungeon && p.getGroupID() <= 0) continue;   // khong danh boss mot minh
            int diff = m.getLevel() - p.getLevel();
            if (!inDungeon && diff > 3) {
                if (!boss && diff <= 8 && (weakest == null || m.getLevel() < weakest.getLevel()
                        || (m.getLevel() == weakest.getLevel() && d < Math.abs(weakest.getCellX() - p.getCellX())
                        + Math.abs(weakest.getCellY() - p.getCellY())))) weakest = m;
                continue;
            }
            Integer c = crowd.get(Integer.valueOf(m.getID()));
            int score = d * 10
                    + (c == null ? 0 : c.intValue() * (inDungeon ? 10 : 70))
                    + (diff > 0 ? diff * 25 : 0)
                    + (diff < -6 ? (-6 - diff) * 12 : 0)
                    + (d > 40 ? 200 : 0);
            if (score < bestScore) { bestScore = score; best = m; }
        }
        if (attacker != null) best = attacker;
        if (best == null) best = weakest;
        b.target = best;
        if (best != null) {
            b.targetHpSeen = best.getHp();
            b.targetBestDist = Math.abs(best.getCellX() - p.getCellX()) + Math.abs(best.getCellY() - p.getCellY());
            b.lastProgressAt = now;
        }
        return best;
    }

    /** Quai dang bi nguoi that khac (khong cung to doi) danh -> khong cuop. */
    private static boolean stolenFrom(Monster m, HeroPlayer me) {
        try {
            HeroPlayer at = m.getAttackTarget();
            if (at == null || at == me || isBot(at.getUserID())) return false;
            return me.getGroupID() <= 0 || at.getGroupID() != me.getGroupID();
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isBoss(Monster m) {
        try { return m.getMonsterLevel() != null && "BOSS".equals(m.getMonsterLevel().name()); } catch (Throwable t) { return false; }
    }

    private void maybeChat(Bot b, long now) {
        if (!config.botChatEnabled || now < b.nextChatAt || b.p == null || !b.p.isEnable() || b.p.isDead()) return;
        Map where = b.p.where();
        if (where == null) return;

        byte channel = 2;
        String[] phrases = MAP_CHAT;
        int guildChance = GuildWar.isRunning() ? Math.max(60, config.botGuildChatChancePercent) : config.botGuildChatChancePercent;
        if (b.p.getGuildID() > 0 && rnd.nextInt(100) < guildChance) {
            int jit = config.botChatJitterMin;
            b.nextChatAt = now + (config.botChatIntervalMin + (jit == 0 ? 0 : rnd.nextInt(jit + 1))) * 60L * 1000;
            String line = GuildExt.guildChatLine();
            // May chu bat buoc noi dung chat co the <num>..</num> (do parseGoodsInContent them vao); thieu -> loi substring, tin bi mat
            String sendLine = line;
            try { sendLine = ChatServiceImpl.parseGoodsInContent(b.p, line); } catch (Throwable ignore) { }
            if (sendLine == null || sendLine.indexOf("<num>") < 0) sendLine = line + "<num>0</num>";
            ChatServiceImpl.getInstance().sendGuildContent(b.p, sendLine);
            ActivityLog.log(b.userId, b.name, true, "bot_chat_guild", b.p.getLevel(), where.getID(), where.getName(), line);
            return;
        }
        if (b.p.getGroupID() > 0 && rnd.nextInt(100) < config.botGroupChatChancePercent) {
            channel = 3;
            phrases = GROUP_CHAT;
        } else if (now >= b.nextWorldChatAt) {
            channel = 1;
            phrases = WORLD_CHAT;
            b.nextWorldChatAt = now + config.botWorldChatIntervalMin * 60L * 1000
                    + rnd.nextInt(config.botWorldChatIntervalMin * 60 * 1000);
        }

        int jitter = config.botChatJitterMin;
        b.nextChatAt = now + (config.botChatIntervalMin + (jitter == 0 ? 0 : rnd.nextInt(jitter + 1)))
                * 60L * 1000;
        String message = phrases[rnd.nextInt(phrases.length)];
        invoke(new ChatClientHandler(), b.sessionId, (short) 0x1e01,
                bytes(new Object[]{Byte.valueOf(channel), message}));
        String event = channel == 1 ? "bot_chat_world" : (channel == 3 ? "bot_chat_group" : "bot_chat_map");
        ActivityLog.log(b.userId, b.name, true, event, b.p.getLevel(), where.getID(), where.getName(), message);
    }

    private void approachOrHit(Bot b, Monster m, long now) {
        HeroPlayer p = b.p;
        int range = Math.max(1, p.getAttackRange());
        if (dist2(p, m) <= range * range) {
            b.path = null;
            if (now - p.lastAttackTime >= 1600) {
                byte[] body = bytes(new Object[]{ EObjectType.MONSTER.value(), m.getID() });
                invoke(new PhysicsAttack(), b.sessionId, (short) 0x1c01, body);
                statAttacks++;
                b.lastHitTarget = m;
            }
        } else if (!walkToward(b, m.getCellX(), m.getCellY(), Math.max(0, range - 1), now)) {
            giveUpTarget(b, now, "khong co duong");
        }
    }

    private void wander(Bot b, long now) {
        HeroPlayer p = b.p;
        Map w = p.where();
        if (b.path != null && b.pathIdx < b.path.length) { walkToward(b, b.pathTx, b.pathTy, 0, now); return; }
        int[] spot = BotPath.nearestFree(w, clamp(p.getCellX() + rnd.nextInt(17) - 8, 1, w.getWidth() - 2),
                clamp(p.getCellY() + rnd.nextInt(17) - 8, 1, w.getHeight() - 2), 4);
        if (spot != null) walkToward(b, spot[0], spot[1], 0, now);
    }

    /** Lui ra xa con quai gan nhat dang danh minh. */
    private void flee(Bot b, long now) {
        HeroPlayer p = b.p;
        Map w = p.where();
        Monster near = null; int nd = Integer.MAX_VALUE;
        for (Object o : w.getMonsterList().toArray()) {
            Monster m = (Monster) o;
            if (m == null || m.isDead() || !m.isEnable()) continue;
            int d = dist2(p, m);
            if (d < nd) { nd = d; near = m; }
        }
        int dx = near == null ? rnd.nextInt(3) - 1 : Integer.signum(p.getCellX() - near.getCellX());
        int dy = near == null ? rnd.nextInt(3) - 1 : Integer.signum(p.getCellY() - near.getCellY());
        if (dx == 0 && dy == 0) dx = rnd.nextBoolean() ? 1 : -1;
        int[] spot = BotPath.nearestFree(w, clamp(p.getCellX() + dx * 8, 1, w.getWidth() - 2),
                clamp(p.getCellY() + dy * 8, 1, w.getHeight() - 2), 5);
        if (spot == null || !walkToward(b, spot[0], spot[1], 0, now)) {
            spot = BotPath.nearestFree(w, w.getBornX(), w.getBornY(), 6);
            if (spot != null) walkToward(b, spot[0], spot[1], 1, now);
        }
    }

    /**
     * Di theo duong A* (vong qua vat can), toi da 6 o / goi, cach nhau >= 1.2 giay nhu client that.
     * Tra ve false neu khong co duong toi dich.
     */
    private boolean walkToward(Bot b, int tx, int ty, int stopDist, long now) {
        if (now - b.lastWalkAt < 1200) return true;
        HeroPlayer p = b.p;
        Map w = p.where();
        int x = p.getCellX(), y = p.getCellY();
        boolean goalMoved = b.pathTx < 0 || Math.abs(b.pathTx - tx) + Math.abs(b.pathTy - ty) > 2;
        boolean offPath = b.path != null && b.pathIdx > 0 && b.pathIdx * 2 <= b.path.length
                && (b.path[b.pathIdx * 2 - 2] != x || b.path[b.pathIdx * 2 - 1] != y);
        if (b.path == null || goalMoved || offPath || b.pathIdx * 2 >= b.path.length) {
            if (Math.abs(tx - x) + Math.abs(ty - y) <= stopDist) return true;
            if (pathBudget <= 0) return true;   // het luot tim duong vong nay, de vong sau
            pathBudget--;
            int[] path = BotPath.blocked(w, x, y) ? null : BotPath.find(w, x, y, tx, ty, stopDist);
            if (path == null && BotPath.blocked(w, x, y)) {
                // dang dung tren o cam (vd sau khi doi map) -> buoc ra o trong gan nhat
                int[] spot = BotPath.nearestFree(w, x, y, 4);
                if (spot != null) path = BotPath.find(w, spot[0], spot[1], tx, ty, stopDist);
                if (path != null) { p.setCellX((short) spot[0]); p.setCellY((short) spot[1]); x = spot[0]; y = spot[1]; }
            }
            if (path == null) return false;
            b.path = path; b.pathIdx = 0; b.pathTx = tx; b.pathTy = ty;
            if (path.length == 0) return true;
        }
        ByteArrayOutputStream dirs = new ByteArrayOutputStream();
        int cx = x, cy = y;
        while (dirs.size() < 6 && b.pathIdx * 2 < b.path.length) {
            int nx = b.path[b.pathIdx * 2], ny = b.path[b.pathIdx * 2 + 1];
            if (nx == cx + 1 && ny == cy) dirs.write(4);        // RIGHT
            else if (nx == cx - 1 && ny == cy) dirs.write(3);   // LEFT
            else if (ny == cy + 1 && nx == cx) dirs.write(2);   // DOWN
            else if (ny == cy - 1 && nx == cx) dirs.write(1);   // UP
            else { b.path = null; break; }                       // lech duong -> tim lai lan sau
            cx = nx; cy = ny; b.pathIdx++;
        }
        byte[] d = dirs.toByteArray();
        if (d.length == 0) return true;
        byte[] body = new byte[d.length + 3];
        body[0] = (byte) d.length;
        System.arraycopy(d, 0, body, 1, d.length);
        body[d.length + 1] = (byte) clamp(cx, 0, w.getWidth() - 1);
        body[d.length + 2] = (byte) clamp(cy, 0, w.getHeight() - 1);
        p.walkCounter = 0; // bot luon di dung toc do; reset bo dem chong hack
        invoke(new Walk(), b.sessionId, (short) 0x407, body);
        statWalks++;
        b.lastWalkAt = now;
        return true;
    }

    private void revive(Bot b) {
        HeroPlayer p = b.p;
        Map w = p.where();
        int hp = p.getActualProperty().getHpMax(), mp = p.getActualProperty().getMpMax();
        byte[] body = bytes(new Object[]{ (byte) w.getBornX(), (byte) w.getBornY(), hp, mp });
        invoke(new AcceptRevive(), b.sessionId, (short) 0x410, body);
        statRevives++;
        b.target = null;
    }

    private void travel(Bot b) {
        HeroPlayer p = b.p;
        if (p.where().getMapType() != EMapType.GENERIC || maps.isEmpty()) return;
        int clan = 1;
        try { clan = p.getClan().getID(); } catch (Throwable ignore) {}
        MapInfo best = null, easiest = null; int bestScore = Integer.MAX_VALUE;
        for (MapInfo mi : maps) {
            if (mi.world != 0 && mi.world != 3 && mi.world != clan) continue;   // khong vao the gioi cua phe dich
            if (easiest == null || mi.avgLevel < easiest.avgLevel
                    || (mi.avgLevel == easiest.avgLevel && rnd.nextBoolean())) easiest = mi;
            int diff = p.getLevel() - mi.avgLevel;
            if (diff < -2) continue;                                             // quai qua manh
            int score = Math.abs(diff - 2) * 10 + rnd.nextInt(8);
            if (score < bestScore) { bestScore = score; best = mi; }
        }
        // bot cap thap (vd cap 1 o thanh) khong co map nao "vua suc" -> truoc day dung im mai, gio sang map de nhat
        if (best == null) best = easiest;
        if (best == null || best.map == p.where()) return;
        teleport(p, best.map);
        statTravels++;
        b.target = null; b.path = null; b.badTargets.clear();
    }

    static void teleport(HeroPlayer p, Map target) {
        p.setCellX(target.getBornX());
        p.setCellY(target.getBornY());
        p.gotoMap(target);
    }

    // ------------------------------------------------------------------ pho ban

    private synchronized void startDungeonRuns() {
        List<Bot> free = new ArrayList<Bot>();
        for (Bot b : bots) if (b.p != null && b.p.isEnable() && !b.p.isDead() && b.dungeon == null
                && b.p.where().getMapType() == EMapType.GENERIC && b.p.getGroupID() <= 0) free.add(b);
        Collections.sort(free, new Comparator<Bot>() {
            public int compare(Bot a, Bot c) {
                int ca = clanOf(a), cc = clanOf(c);
                if (ca != cc) return ca - cc;
                return c.p.getLevel() - a.p.getLevel();
            }
        });
        int i = 0;
        while (i + 1 < free.size()) {
            List<Bot> party = new ArrayList<Bot>();
            int clan = clanOf(free.get(i));
            while (i < free.size() && party.size() < config.partySize && clanOf(free.get(i)) == clan) party.add(free.get(i++));
            if (party.size() < 2) continue;
            int minLv = Integer.MAX_VALUE;
            for (Bot b : party) minLv = Math.min(minLv, b.p.getLevel());
            DungeonDataModel dd = pickDungeon(minLv);
            if (dd == null) continue;
            runDungeon(party, dd);
        }
    }

    private static int clanOf(Bot b) {
        try { return b.p.getClan().getID(); } catch (Throwable t) { return 1; }
    }

    private DungeonDataModel pickDungeon(int level) {
        DungeonDataModel best = null;
        for (int id = 1; id <= 60; id++) {
            DungeonDataModel d;
            try { d = DungeonDataModelDictionary.getInsatnce().get(id); } catch (Throwable t) { d = null; }
            if (d == null || d.level > level || d.playerNumberLimit < 2) continue;
            if (best == null || d.level > best.level) best = d;
        }
        return best;
    }

    private void runDungeon(List<Bot> party, DungeonDataModel dd) {
        Bot leader = party.get(0);
        try {
            GroupServiceImpl.getInstance().createGroup(leader.p, party.get(1).p);
        } catch (Throwable t) { System.out.println("[Bot] tao nhom loi: " + t); return; }
        int gid = leader.p.getGroupID();
        if (gid <= 0) return;
        for (int k = 2; k < party.size(); k++) {
            try { GroupServiceImpl.getInstance().add(party.get(k).p, gid); } catch (Throwable ignore) {}
        }
        Group g = GroupServiceImpl.getInstance().getGroup(gid);
        if (g == null) {
            System.out.println("[Bot] khong tim thay nhom " + gid + " sau khi tao");
            leaveParty(party, gid);
            return;
        }
        long until = System.currentTimeMillis() + config.dungeonStayMin * 60L * 1000;
        int entered = 0;
        for (Bot b : party) {
            if (b.p.getGroupID() != gid) continue;
            Map back = b.p.where();
            try {
                Dungeon d = DungeonServiceImpl.getInstance().tryEnterDungeon(
                        b.p, dd, Dungeon.PATTERN_OF_EASY, gid, leader.userId);
                if (d == null || d.getEntranceMap() == null) {
                    System.out.println("[Bot] khong vao duoc pho ban: " + b.name + " / " + dd.name);
                    continue;
                }
                b.returnMap = back;
                teleport(b.p, d.getEntranceMap());
                DungeonServiceImpl.getInstance().playerEnterDungeon(b.userId, d);
                b.dungeon = d; b.dungeonUntil = until; b.dungeonMapIdx = 0; b.target = null;
                entered++;
            } catch (Throwable t) {
                System.out.println("[Bot] vao pho ban loi: " + b.name + ": " + t);
                try {
                    if (b.p.where() != null && b.p.where().getMapType() == EMapType.DUNGEON && back != null) {
                        teleport(b.p, back);
                        DungeonServiceImpl.getInstance().playerLeftDungeon(b.p);
                    }
                } catch (Throwable rollbackError) {
                    System.out.println("[Bot] khong the dua bot ve map cu: " + b.name + ": " + rollbackError);
                }
            }
        }
        if (entered > 0) {
            leavePartyMembersNotEntered(party, gid);
            ActivityLog.log(leader.userId, leader.name, true, "bot_party_dungeon", leader.p.getLevel(),
                    dd.entranceMapID, dd.name, "pho ban " + dd.id + " lv" + dd.level + ", " + entered + " bot");
        } else {
            leaveParty(party, gid);
        }
    }

    private void leavePartyMembersNotEntered(List<Bot> party, int groupId) {
        for (Bot b : party) {
            if (b.p == null || b.p.getGroupID() != groupId || b.dungeon != null) continue;
            try { GroupServiceImpl.getInstance().leftGroup(b.p); }
            catch (Throwable t) { System.out.println("[Bot] khong the huy thanh vien nhom " + b.name + ": " + t); }
        }
    }

    private void leaveParty(List<Bot> party, int groupId) {
        for (Bot b : party) {
            if (b.p == null || b.p.getGroupID() != groupId) continue;
            try { GroupServiceImpl.getInstance().leftGroup(b.p); }
            catch (Throwable t) { System.out.println("[Bot] khong the roi nhom " + b.name + ": " + t); }
        }
    }

    private void dungeonTick(Bot b, long now) {
        HeroPlayer p = b.p;
        if (now > b.dungeonUntil || p.where().getMapType() != EMapType.DUNGEON) { leaveDungeon(b, "het gio"); return; }
        Monster m = pickTarget(b, p.where(), now);
        if (m != null) {
            if (now - b.lastProgressAt > 15000) { giveUpTarget(b, now, "pho ban"); return; }
            approachOrHit(b, m, now);
            return;
        }
        // map hien tai da sach quai -> sang map ke tiep trong pho ban
        List<Map> inner = b.dungeon.getInternalMapList();
        int idx = inner == null ? -1 : inner.indexOf(p.where());
        if (inner != null && idx >= 0 && idx + 1 < inner.size()) {
            teleport(p, inner.get(idx + 1));
            b.target = null;
        } else {
            leaveDungeon(b, "da qua pho ban");
        }
    }

    private void leaveDungeon(Bot b, String why) {
        HeroPlayer p = b.p;
        Map back = b.returnMap != null && b.returnMap.getMapType() == EMapType.GENERIC ? b.returnMap : b.homeMap;
        try {
            if (p.where().getMapType() == EMapType.DUNGEON && back != null) {
                teleport(p, back);
                DungeonServiceImpl.getInstance().playerLeftDungeon(p);
            }
        } catch (Throwable t) { System.out.println("[Bot] roi pho ban loi: " + t); }
        try { if (p.getGroupID() > 0) GroupServiceImpl.getInstance().leftGroup(p); } catch (Throwable ignore) {}
        ActivityLog.log(b.userId, b.name, true, "bot_dungeon_done", p.getLevel(), p.where().getID(), p.where().getName(), why);
        b.dungeon = null; b.target = null;
    }

    // ------------------------------------------------------------------ tien ich

    private MapInfo infoOf(Map m) {
        for (MapInfo mi : maps) if (mi.map == m) return mi;
        return null;
    }

    private static int dist2(ME2GameObject a, ME2GameObject c) {
        int dx = a.getCellX() - c.getCellX(), dy = a.getCellY() - c.getCellY();
        return dx * dx + dy * dy;
    }

    private static int clamp(int v, int lo, int hi) { return v < lo ? lo : (v > hi ? hi : v); }

    static void invoke(AbsClientProcess proc, int sessionId, short msgId, byte[] body) {
        ContextData cd = new ContextData((byte) 2, sessionId, (byte) 1, msgId, body);
        proc.init(cd);
        proc.run();
    }

    static byte[] bytes(Object[] vals) {
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            DataOutputStream d = new DataOutputStream(bo);
            for (Object v : vals) {
                if (v instanceof Byte) d.writeByte((Byte) v);
                else if (v instanceof Short) d.writeShort((Short) v);
                else if (v instanceof Integer) d.writeInt((Integer) v);
                else if (v instanceof String) d.writeUTF((String) v);
            }
            d.flush();
            return bo.toByteArray();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static Integer queryInt(String sql, String param) throws Exception {
        Connection c = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            c = DBServiceImpl.getInstance().getConnection();
            ps = c.prepareStatement(sql);
            if (param != null) ps.setString(1, param);
            rs = ps.executeQuery();
            return rs.next() ? Integer.valueOf(rs.getInt(1)) : null;
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignore) {}
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    private static void update(String sql, String param) throws Exception {
        Connection c = null; PreparedStatement ps = null;
        try {
            c = DBServiceImpl.getInstance().getConnection();
            ps = c.prepareStatement(sql);
            if (param != null) ps.setString(1, param);
            ps.executeUpdate();
            try { if (!c.getAutoCommit()) c.commit(); } catch (Exception ignore) {}
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    static final class Bot {
        int index, userId, accountId, sessionId, kills, idleTicks, errors, dungeonMapIdx;
        String name;
        HeroPlayer p;
        Map homeMap, returnMap;
        Monster target, lastHitTarget;
        long nextActAt, nextChatAt, nextWorldChatAt, nextGearUpgradeAt, lastWalkAt, deadSince, reloginAt, lastTravelCheck, dungeonUntil;
        Dungeon dungeon;
        // AI: duong di, chong ket, rut lui
        int[] path; int pathIdx, pathTx = -1, pathTy = -1;
        int lastX = -1, lastY = -1, targetHpSeen, targetBestDist, stuckCount, unstuckCount;
        long lastMoveAt, lastProgressAt, lastKillAt = System.currentTimeMillis(), fleeUntil;
        Map lastMap;
        final java.util.HashMap<Integer, Long> badTargets = new java.util.HashMap<Integer, Long>();
    }
}
