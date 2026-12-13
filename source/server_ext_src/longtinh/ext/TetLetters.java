package longtinh.ext;

import hero.player.HeroPlayer;

import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Random;

/**
 * Le hoi Tan Xuan ghep chu. 5 chu (nguyen lieu 320016-320020): Tan, Xuan, Phuc, Loc, Tho.
 * Nguon chu: roi tu quai (bang roi the gioi legacy_material.xml, ti le 3%), moi 30 phut online (toi da theo cau hinh),
 * diem danh, ha Hoa Long. Ghep: TAN XUAN -> Tui Li Xi; PHUC LOC THO -> Tui Phuc Loc Tho;
 * ca 5 chu -> Hop Qua Tan Xuan Nhu Y (qua cao nhat). Chi chay trong khoang tet_start..tet_end (bot.xml).
 */
final class TetLetters {

    private TetLetters() {}

    static final int TAN = 320016, XUAN = 320017, PHUC = 320018, LOC = 320019, THO = 320020;
    static final int[] ALL = { TAN, XUAN, PHUC, LOC, THO };
    static final String[] LETTER_NAMES = { "Tân", "Xuân", "Phúc", "Lộc", "Thọ" };
    static final int BAG_TAN_XUAN = 340152, BAG_PHUC_LOC_THO = 340153, BOX_NHU_Y = 340154;

    private static final Random RND = new Random();

    static boolean active(BotConfig cfg) {
        if (!cfg.tetEnabled) return false;
        int d = EventCommon.today(cfg);
        return d >= EventCommon.parseDay(cfg.tetStart, 0) && d <= EventCommon.parseDay(cfg.tetEnd, 99999999);
    }

    static boolean giveRandom(HeroPlayer p, BotConfig cfg, String why) {
        int id = ALL[RND.nextInt(ALL.length)];
        if (!EventCommon.hasRoom(p, new int[] { id })) return false;
        return EventCommon.give(p, id, 1, "Tan Xuan (" + why + ")");
    }

    private static final java.util.List<Object> removedRows = new java.util.ArrayList<Object>();
    private static Boolean lastOn;

    /**
     * Chu roi tu quai nam trong bang roi the gioi (WorldLegacyDict.materialList). Ngoai dot le hoi: go dong chu ra
     * khoi bang (chi trong bo nho) de quai khong roi chu; vao dot thi gan lai. Lan dau bat: thu 2000 lan roi o cap 30
     * de ghi ti le that ra console. Goi luc khoi dong va moi phut (chi lam viec khi trang thai doi).
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    static synchronized void syncWorldDrop(BotConfig cfg) {
        boolean on = active(cfg);
        if (lastOn != null && lastOn.booleanValue() == on) return;
        try {
            Class<?> dictClass = Class.forName("hero.item.legacy.WorldLegacyDict");
            Object dict = dictClass.getMethod("getInstance").invoke(null);
            Field f = dictClass.getDeclaredField("materialList");
            f.setAccessible(true);
            java.util.List list = (java.util.List) f.get(dict);
            Class<?> wl = Class.forName("hero.item.legacy.WorldLegacyDict$WorldLegacy");
            Field start = wl.getDeclaredField("startItemID");
            Field ids = wl.getDeclaredField("goodsIDList");
            start.setAccessible(true);
            ids.setAccessible(true);
            if (on && !removedRows.isEmpty()) { list.addAll(removedRows); removedRows.clear(); }
            int found = 0, size = -1;
            for (Iterator it = list.iterator(); it.hasNext();) {
                Object row = it.next();
                if (start.getInt(row) != TAN) continue;
                found++;
                java.util.List g = (java.util.List) ids.get(row);
                size = g == null ? 0 : g.size();
                if (!on) { removedRows.add(row); it.remove(); }
            }
            lastOn = Boolean.valueOf(on);
            if (found == 0 && removedRows.isEmpty()) {
                System.out.println("[TanXuan] bang roi the gioi khong co dong chu Tan Xuan (legacy_material.xml)");
                return;
            }
            if (!on) {
                System.out.println("[TanXuan] ngoai dot le hoi (" + cfg.tetStart + " .. " + cfg.tetEnd + "): quai khong roi chu");
                return;
            }
            int hit = 0;
            java.lang.reflect.Method m = dictClass.getMethod("getLegacyGoodID", short.class, int.class);
            for (int i = 0; i < 2000; i++) {
                java.util.List r = (java.util.List) m.invoke(dict, Short.valueOf((short) 30), Integer.valueOf(30));
                for (Object o : r) {
                    int v = ((Integer) o).intValue();
                    if (v >= TAN && v <= THO) hit++;
                }
            }
            System.out.println("[TanXuan] le hoi dang mo: " + size + " loai chu trong bang roi; thu 2000 quai cap 30 -> "
                    + hit + " chu (" + (hit / 20.0) + "%)");
        } catch (Throwable t) {
            lastOn = Boolean.valueOf(on);
            System.out.println("[TanXuan] khong kiem tra duoc bang roi the gioi: " + t);
        }
    }

    // ------------------------------------------------------------------ menu

    static GuildExtResponse menu(HeroPlayer p, BotConfig cfg) {
        StringBuilder sum = new StringBuilder("Chữ đang có: ");
        for (int i = 0; i < ALL.length; i++) {
            if (i > 0) sum.append(", ");
            sum.append(LETTER_NAMES[i]).append(" ").append(EventCommon.count(p, ALL[i]));
        }
        if (!active(cfg)) sum.append(" · Lễ hội chưa mở");
        return GuildExtResponse.menu("Tân Xuân ghép chữ", sum.toString(),
                new byte[] { 22, 23, 24, 25 },
                new String[] { "Xem chữ & phần thưởng", "Ghép TÂN XUÂN", "Ghép PHÚC LỘC THỌ", "Ghép TÂN XUÂN PHÚC LỘC THỌ" });
    }

    static String infoText(HeroPlayer p, BotConfig cfg) {
        StringBuilder sb = new StringBuilder();
        sb.append(active(cfg) ? "Lễ hội đang diễn ra" : "Lễ hội chưa mở hoặc đã kết thúc")
          .append(" (").append(cfg.tetStart).append(" đến ").append(cfg.tetEnd).append(")\n");
        sb.append("Chữ đang có:");
        for (int i = 0; i < ALL.length; i++) sb.append("  ").append(LETTER_NAMES[i]).append(" x").append(EventCommon.count(p, ALL[i]));
        sb.append("\n\nNhận chữ: đánh quái (mọi bản đồ), mỗi 30 phút online (tối đa ").append(cfg.tetOnlineLettersPerDay)
          .append(" chữ/ngày), điểm danh, hạ Hỏa Long.\n")
          .append("TÂN + XUÂN -> Túi Lì Xì Tân Xuân\n")
          .append("PHÚC + LỘC + THỌ -> Túi Quà Phúc Lộc Thọ\n")
          .append("Đủ 5 chữ -> Hộp Quà Tân Xuân Như Ý (quà cao nhất)");
        return sb.toString();
    }

    static void combine(HeroPlayer p, BotConfig cfg, int recipe) {
        if (!active(cfg)) { EventCommon.warn(p, "Lễ hội Tân Xuân chưa mở hoặc đã kết thúc."); return; }
        int[] need; int reward; String phrase;
        if (recipe == 1) { need = new int[] { TAN, XUAN }; reward = BAG_TAN_XUAN; phrase = "TÂN XUÂN"; }
        else if (recipe == 2) { need = new int[] { PHUC, LOC, THO }; reward = BAG_PHUC_LOC_THO; phrase = "PHÚC LỘC THỌ"; }
        else { need = ALL; reward = BOX_NHU_Y; phrase = "TÂN XUÂN PHÚC LỘC THỌ"; }
        synchronized (p) {
            StringBuilder missing = new StringBuilder();
            for (int id : need) {
                if (EventCommon.count(p, id) < 1) {
                    if (missing.length() > 0) missing.append(", ");
                    missing.append(EventCommon.name(id));
                }
            }
            if (missing.length() > 0) { EventCommon.warn(p, "Còn thiếu: " + missing + "."); return; }
            if (!EventCommon.hasRoom(p, new int[] { reward })) { EventCommon.warn(p, "Túi đặc biệt đã đầy, hãy dọn bớt."); return; }
            int taken = 0;
            for (int id : need) {
                if (!EventCommon.take(p, id, 1)) break;
                taken++;
            }
            if (taken < need.length) {   // tra lai chu da tru neu co loi giua chung
                for (int i = 0; i < taken; i++) EventCommon.give(p, need[i], 1, "Tan Xuan hoan chu");
                EventCommon.warn(p, "Ghép chữ thất bại, đã trả lại chữ. Thử lại sau.");
                return;
            }
            if (!EventCommon.give(p, reward, 1, "Tan Xuan ghep " + phrase)) {
                for (int id : need) EventCommon.give(p, id, 1, "Tan Xuan hoan chu");
                EventCommon.warn(p, "Không nhận được quà, đã trả lại chữ.");
                return;
            }
            EventCommon.warn(p, "Ghép " + phrase + " thành công: nhận " + EventCommon.name(reward) + "!");
            if (recipe == 3) {
                try {
                    hero.chat.service.ChatServiceImpl.getInstance().sendWorldBottomSys(
                            p.getName() + " đã ghép đủ TÂN XUÂN PHÚC LỘC THỌ, nhận Hộp Quà Tân Xuân Như Ý!");
                } catch (Throwable ignore) {}
            }
        }
    }
}
