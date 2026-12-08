package longtinh.ext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import yoyo.service.tools.database.DBServiceImpl;

/**
 * Tu dong doi nhan vat "RubiLucSi" thanh Luc Si (phai goc): chay luc server khoi dong (truoc khi co nguoi dang nhap,
 * nen khong bi server ghi de). Chi chay khi phai hien tai khac Luc Si -> khong dat lai nhan vat o cac lan khoi dong sau.
 * Ky nang Luc Si toi da, cam Chuy toi da, giap Luc Si, trong tui co Kiem toi da. Tat: -Dlongtinh.rubifix=off.
 */
public final class RubiFix {

    private RubiFix() {}

    private static final String NICK = "RubiLucSi";
    private static final int[] SKILLS = { 17109, 17128, 17144, 17163, 17179, 17195, 17211 };
    // vu khi + giap + trang suc + hao quang (mac), roi do trong tui
    private static final int[] WORN = { 1112153, 1201128, 1203128, 1206128, 1204128, 1202136, 1205136, 1207136, 1209003 };
    private static final int[] BAG = { 1108153, 1108152, 1108136, 1207136 };
    private static final String HOLES = "3#3#3#3#3#3#3#3#3#3#3#3";

    /** Kiem toi da trong tui dung chung hieu ung vu khi (PVE/PVP) cua Chuy toi da. */
    private static void copyWeaponEffect() {
        try {
            hero.item.service.GoodsServiceImpl gs = hero.item.service.GoodsServiceImpl.getInstance();
            Object src = gs.getGoodsByID(WORN[0]);
            if (!(src instanceof hero.item.Weapon)) return;
            hero.item.Weapon w = (hero.item.Weapon) src;
            for (int id : new int[] { BAG[0], BAG[1], BAG[2] }) {
                Object o = gs.getGoodsByID(id);
                if (o instanceof hero.item.Weapon) {
                    ((hero.item.Weapon) o).setPveEnhanceID(w.getPveEnhanceID());
                    ((hero.item.Weapon) o).setPvpEnhanceID(w.getPvpEnhanceID());
                }
            }
            System.out.println("[RubiFix] kiem trong tui dung hieu ung vu khi cua Chuy (pve=" + w.getPveEnhanceID() + ", pvp=" + w.getPvpEnhanceID() + ")");
        } catch (Throwable e) {
            System.out.println("[RubiFix] khong sao chep duoc hieu ung vu khi: " + e);
        }
    }

    public static void run() {
        if ("off".equalsIgnoreCase(System.getProperty("longtinh.rubifix", "on"))) return;
        copyWeaponEffect();
        Connection c = null;
        try {
            c = DBServiceImpl.getInstance().getConnection();
            boolean oldAuto = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                int uid = 0, voc = -1;
                PreparedStatement ps = c.prepareStatement("SELECT user_id, vocation FROM player WHERE nickname = ? LIMIT 1");
                ps.setString(1, NICK);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) { uid = rs.getInt(1); voc = rs.getInt(2); }
                rs.close();
                ps.close();
                if (uid == 0) return;
                if (voc == 1 || (voc >= 5 && voc <= 8)) { fixShortcut(c, uid); c.commit(); return; }   // da la Luc Si (hoac da chuyen chuc Luc Si): chi dam bao phim tat
                ps = c.prepareStatement("UPDATE player SET vocation = 1 WHERE user_id = ?");
                ps.setInt(1, uid);
                ps.executeUpdate();
                ps.close();
                exec(c, "DELETE FROM player_skill WHERE user_id = ?", uid);
                for (int s : SKILLS) {
                    ps = c.prepareStatement("INSERT INTO player_skill (user_id, skill_id, trace_cd_time) VALUES (?, ?, 0)");
                    ps.setInt(1, uid);
                    ps.setInt(2, s);
                    ps.executeUpdate();
                    ps.close();
                }
                // doi trang bi: xoa do cu cua nhan vat, tao do Luc Si
                exec(c, "DELETE FROM player_carry_equipment WHERE user_id = ?", uid);
                exec(c, "DELETE FROM equipment_instance WHERE owner_user_id = ?", uid);
                int base = 0;
                ps = c.prepareStatement("SELECT IFNULL(MAX(instance_id), 0) FROM equipment_instance");
                rs = ps.executeQuery();
                if (rs.next()) base = rs.getInt(1);
                rs.close();
                ps.close();
                base = Math.max(base, 1900100000) + 1;
                int k = 0;
                for (int i = 0; i < WORN.length; i++) item(c, base + k++, WORN[i], uid, 2, -1);
                for (int i = 0; i < BAG.length; i++) item(c, base + k++, BAG[i], uid, 1, i);
                fixShortcut(c, uid);
                c.commit();
                System.out.println("[RubiFix] " + NICK + " (user " + uid + ") phai " + voc + " -> Luc Si; cam Chuy toi da, tui co Kiem toi da");
            } catch (Throwable e) {
                try { c.rollback(); } catch (Exception ignore) {}
                throw e;
            } finally {
                try { c.setAutoCommit(oldAuto); } catch (Exception ignore) {}
            }
        } catch (Throwable e) {
            System.out.println("[RubiFix] loi: " + e);
        } finally {
            try { if (c != null) c.close(); } catch (Exception ignore) {}
        }
    }

    /** Phim chuc nang mac dinh cua game (o 10..18 = nut menu tren man hinh, kieu 1 = chuc nang). */
    private static final String DEFAULT_KEYS = "4&1&5#5&1&8#6&1&14#7&1&24#10&1&1#11&1&2#12&1&3#13&1&4#14&1&6#15&1&9#16&1&11#17&1&16#18&1&10#23&1&1#24&1&2#25&1&3#26&1&4#";

    /**
     * Thanh phim tat: 7 ky nang Luc Si (kieu 2 = ky nang) vao o 1..7. Ban truoc ghi nham ky nang vao o 10..16 voi
     * kieu 1 (chuc nang) -> mat nut menu va client loi khi ve HUD: o do duoc tra ve mac dinh.
     */
    private static void fixShortcut(Connection c, int uid) throws Exception {
        String cur = null;
        PreparedStatement ps = c.prepareStatement("SELECT shortcut_key FROM player_shortcut_key WHERE user_id = ?");
        ps.setInt(1, uid);
        ResultSet rs = ps.executeQuery();
        boolean has = false;
        if (rs.next()) { has = true; cur = rs.getString(1); }
        rs.close();
        ps.close();
        java.util.TreeMap<Integer, String> keys = new java.util.TreeMap<Integer, String>();
        for (String src : new String[] { DEFAULT_KEYS, cur == null ? "" : cur }) {
            for (String e : src.split("#")) {
                if (e.length() == 0) continue;
                String[] p = e.split("&");
                if (p.length < 3) continue;
                try {
                    int key = Integer.parseInt(p[0].trim());
                    int type = Integer.parseInt(p[1].trim());
                    int val = Integer.parseInt(p[2].trim());
                    if (type == 1 && val > 1000) continue;   // ky nang ghi nham thanh chuc nang: bo
                    keys.put(Integer.valueOf(key), key + "&" + type + "&" + val);
                } catch (NumberFormatException ignore) {
                }
            }
        }
        for (int i = 0; i < SKILLS.length; i++) keys.put(Integer.valueOf(1 + i), (1 + i) + "&2&" + SKILLS[i]);
        StringBuilder sb = new StringBuilder();
        for (String v : keys.values()) sb.append(v).append('#');
        if (sb.toString().equals(cur)) return;
        ps = c.prepareStatement(has ? "UPDATE player_shortcut_key SET shortcut_key = ? WHERE user_id = ?"
                : "INSERT INTO player_shortcut_key (shortcut_key, user_id) VALUES (?, ?)");
        ps.setString(1, sb.toString());
        ps.setInt(2, uid);
        ps.executeUpdate();
        ps.close();
        System.out.println("[RubiFix] phim tat " + NICK + ": " + sb);
    }

    private static void exec(Connection c, String sql, int uid) throws Exception {
        PreparedStatement ps = c.prepareStatement(sql);
        ps.setInt(1, uid);
        ps.executeUpdate();
        ps.close();
    }

    private static void item(Connection c, int instId, int equipId, int uid, int container, int index) throws Exception {
        PreparedStatement ps = c.prepareStatement("INSERT INTO equipment_instance (instance_id, equipment_id, creator_user_id, owner_user_id, "
                + "current_durability, generic_enhance_desc, bloody_enhance_desc, be_sealed, bind, owner_type) VALUES (?, ?, ?, ?, 210, ?, '', 0, 1, 1)");
        ps.setInt(1, instId);
        ps.setInt(2, equipId);
        ps.setInt(3, uid);
        ps.setInt(4, uid);
        ps.setString(5, HOLES);
        ps.executeUpdate();
        ps.close();
        ps = c.prepareStatement("INSERT INTO player_carry_equipment (instance_id, user_id, container_type, package_index) VALUES (?, ?, ?, ?)");
        ps.setInt(1, instId);
        ps.setInt(2, uid);
        ps.setInt(3, container);
        ps.setInt(4, index);
        ps.executeUpdate();
        ps.close();
    }
}
