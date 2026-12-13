package longtinh.ext;

import hero.item.Goods;
import hero.item.bag.SingleGoodsBag;
import hero.item.detail.EGoodsType;
import hero.item.service.GoodsServiceImpl;
import hero.log.service.CauseLog;
import hero.player.HeroPlayer;
import hero.share.message.Warning;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Calendar;
import java.util.TimeZone;

import yoyo.core.queue.ResponseMessageQueue;
import yoyo.service.tools.database.DBServiceImpl;

/** Ham dung chung cho 3 su kien Hoa Long / Tan Xuan / Diem danh + online. */
final class EventCommon {

    private EventCommon() {}

    static Calendar now(BotConfig cfg) {
        return Calendar.getInstance(TimeZone.getTimeZone(cfg.eventTimezone));
    }

    /** Ngay theo mui gio su kien, dang so yyyymmdd (khong phu thuoc mui gio cua MySQL). */
    static int day(Calendar c) {
        return c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH);
    }

    static int today(BotConfig cfg) { return day(now(cfg)); }

    static int yesterday(BotConfig cfg) {
        Calendar c = now(cfg);
        c.add(Calendar.DAY_OF_MONTH, -1);
        return day(c);
    }

    /** "2026-12-13" -> 20261213; sai dinh dang -> def. */
    static int parseDay(String s, int def) {
        if (s == null) return def;
        String d = s.trim().replace("-", "").replace("/", "");
        if (d.length() != 8) return def;
        try { return Integer.parseInt(d); } catch (Exception e) { return def; }
    }

    static void warn(HeroPlayer p, String s) {
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), new Warning(s));
    }

    static void info(HeroPlayer p, String title, String text) {
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), GuildExtResponse.info(title, text));
    }

    static SingleGoodsBag bagOf(HeroPlayer p, Goods g) {
        EGoodsType t = g.getGoodsType();
        if (t == EGoodsType.MATERIAL) return p.getInventory().getMaterialBag();
        if (t == EGoodsType.SPECIAL_GOODS) return p.getInventory().getSpecialGoodsBag();
        if (t == EGoodsType.MEDICAMENT) return p.getInventory().getMedicamentBag();
        return null;
    }

    static String name(int goodsId) {
        Goods g = GoodsServiceImpl.getInstance().getGoodsByID(goodsId);
        return g == null ? ("#" + goodsId) : g.getName();
    }

    /** So o trong can co: moi loai vat pham chua co trong tui can 1 o. */
    static boolean hasRoom(HeroPlayer p, int[] goodsIds) {
        int needSpecial = 0, needMaterial = 0;
        for (int id : goodsIds) {
            Goods g = GoodsServiceImpl.getInstance().getGoodsByID(id);
            if (g == null) return false;
            SingleGoodsBag bag = bagOf(p, g);
            if (bag == null) return false;
            if (bag.getGoodsNumber(id) > 0) continue;
            if (g.getGoodsType() == EGoodsType.MATERIAL) needMaterial++; else needSpecial++;
        }
        return p.getInventory().getSpecialGoodsBag().getEmptyGridNumber() >= needSpecial
                && p.getInventory().getMaterialBag().getEmptyGridNumber() >= needMaterial;
    }

    /** Cho vat pham vao tui (may chu ghi DB + bao "nhan duoc" tren kenh he thong). */
    static boolean give(HeroPlayer p, int goodsId, int n, String why) {
        if (n <= 0) return true;
        try {
            Goods g = GoodsServiceImpl.getInstance().getGoodsByID(goodsId);
            if (g == null) {
                System.out.println("[Event] khong co vat pham " + goodsId + " (" + why + ")");
                return false;
            }
            short[] r = GoodsServiceImpl.getInstance().addGoods2Package(p, g, n, CauseLog.GMADD);
            if (r == null) return false;
            ActivityLog.log(p.getUserID(), p.getName(), false, "event_reward", p.getLevel(), 0, "",
                    why + ": " + g.getName() + " x" + n);
            return true;
        } catch (Throwable t) {
            System.out.println("[Event] khong cho duoc " + goodsId + " x" + n + " cho " + p.getName() + ": " + t);
            return false;
        }
    }

    static int count(HeroPlayer p, int goodsId) {
        Goods g = GoodsServiceImpl.getInstance().getGoodsByID(goodsId);
        if (g == null) return 0;
        SingleGoodsBag bag = bagOf(p, g);
        return bag == null ? 0 : bag.getGoodsNumber(goodsId);
    }

    static boolean take(HeroPlayer p, int goodsId, int n) {
        try {
            Goods g = GoodsServiceImpl.getInstance().getGoodsByID(goodsId);
            SingleGoodsBag bag = g == null ? null : bagOf(p, g);
            if (bag == null || bag.getGoodsNumber(goodsId) < n) return false;
            return GoodsServiceImpl.getInstance().deleteSingleGoods(p, bag, g, n, CauseLog.DEL);
        } catch (Throwable t) {
            System.out.println("[Event] khong tru duoc " + goodsId + " x" + n + " cua " + p.getName() + ": " + t);
            return false;
        }
    }

    static void addGold(HeroPlayer p, int gold, String why) {
        if (gold <= 0) return;
        try {
            hero.player.service.PlayerServiceImpl.getInstance().addMoney(p, gold, 1.0f, 0, why);
        } catch (Throwable t) {
            System.out.println("[Event] khong cong duoc vang cho " + p.getName() + ": " + t);
        }
    }

    // ------------------------------------------------------------------ DB

    static void execute(String sql) throws Exception { ActivityLog.execute(sql); }

    /** Chay SELECT tra ve 1 dong so nguyen; khong co dong -> null. */
    static int[] queryInts(String sql, Object... args) {
        Connection c = null; PreparedStatement ps = null; ResultSet rs = null;
        try {
            c = DBServiceImpl.getInstance().getConnection();
            ps = c.prepareStatement(sql);
            bind(ps, args);
            rs = ps.executeQuery();
            if (!rs.next()) return null;
            int n = rs.getMetaData().getColumnCount();
            int[] out = new int[n];
            for (int i = 0; i < n; i++) out[i] = rs.getInt(i + 1);
            return out;
        } catch (Throwable t) {
            System.out.println("[Event] doc DB loi: " + t);
            return null;
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignore) {}
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    static boolean update(String sql, Object... args) {
        Connection c = null; PreparedStatement ps = null;
        try {
            c = DBServiceImpl.getInstance().getConnection();
            ps = c.prepareStatement(sql);
            bind(ps, args);
            ps.executeUpdate();
            try { if (!c.getAutoCommit()) c.commit(); } catch (Exception ignore) {}
            return true;
        } catch (Throwable t) {
            System.out.println("[Event] ghi DB loi: " + t);
            return false;
        } finally {
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    private static void bind(PreparedStatement ps, Object[] args) throws Exception {
        for (int i = 0; i < args.length; i++) {
            Object a = args[i];
            if (a instanceof Integer) ps.setInt(i + 1, ((Integer) a).intValue());
            else ps.setString(i + 1, String.valueOf(a));
        }
    }
}
