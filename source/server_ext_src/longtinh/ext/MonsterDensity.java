package longtinh.ext;

import hero.map.Map;
import hero.map.MapModelData;
import hero.map.service.MapModelDataDict;
import hero.map.service.MapServiceImpl;
import hero.npc.Monster;
import hero.npc.detail.EMonsterLevel;
import hero.npc.service.NotPlayerServiceImpl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

/**
 * Them quai vao ban do thuong NGAY TRONG PHAM VI MAP GOC (khong noi rong map).
 * - Chi nhan ban cac loai quai THUONG dang co tren chinh ban do do (khong boss, khong quai su kien tam thoi).
 * - So quai them = so quai thuong x percent / 100, toi da maxPerMap moi ban do.
 * - Vi tri: o di duoc, co dat (lop nen khac 255) ca 3x3 o, gan cho quai goc (ban kinh 6 o, cung khu vuc), cach quai khac >= 2 o,
 *   cach cong dich chuyen / diem hoi sinh / NPC >= 4 o. Hoi sinh giong quai goc.
 * - Chay mot lan luc khoi dong, chi trong bo nho, khong ghi file ban do.
 * Cau hinh (service\bot.xml): extra_monster_percent, extra_monster_max, extra_monster_maps (all | danh sach id).
 */
public final class MonsterDensity {

    private MonsterDensity() {}

    public static void apply(int percent, int maxPerMap, String mapIds) {
        if (percent <= 0 || maxPerMap <= 0) {
            System.out.println("[MonsterDensity] tat");
            return;
        }
        HashSet<Integer> only = null;
        if (mapIds != null && mapIds.trim().length() > 0 && !"all".equalsIgnoreCase(mapIds.trim())) {
            only = new HashSet<Integer>();
            for (String s : mapIds.split("[,; ]+")) {
                try { if (s.length() > 0) only.add(Integer.valueOf(s.trim())); } catch (NumberFormatException ignored) {}
            }
        }
        long t0 = System.currentTimeMillis();
        int maps = 0, added = 0;
        for (MapModelData md : MapModelDataDict.getInstance().getMapModelDataList()) {
            if (only != null && !only.contains(Integer.valueOf(md.id))) continue;
            try {
                Map m = MapServiceImpl.getInstance().getNormalMapByID(md.id);
                if (m == null) continue;
                int n = addTo(m, md, percent, maxPerMap);
                if (n > 0) { maps++; added += n; }
            } catch (Throwable e) {
                System.out.println("[MonsterDensity] loi ban do " + md.id + ": " + e);
            }
        }
        System.out.println("[MonsterDensity] them " + added + " quai vao " + maps + " ban do (+" + percent + "% quai thuong, toi da "
                + maxPerMap + "/ban do" + (only == null ? "" : ", chi ban do " + only) + ", " + (System.currentTimeMillis() - t0) + " ms)");
    }

    private static int addTo(Map m, MapModelData md, int percent, int maxPerMap) {
        ArrayList<Monster> src = new ArrayList<Monster>();
        HashSet<Integer> busy = new HashSet<Integer>();   // o da co quai (x * 1000 + y)
        for (Object o : m.getMonsterList().toArray()) {
            if (!(o instanceof Monster)) continue;
            Monster mo = (Monster) o;
            busy.add(mo.getOrgX() * 1000 + mo.getOrgY());
            if (mo.getMonsterLevel() == EMonsterLevel.BOSS || mo.getModelID() == null || mo.getExistsTime() > 0) continue;
            src.add(mo);
        }
        if (src.isEmpty()) return 0;
        int n = Math.min(maxPerMap, (src.size() * percent + 50) / 100);
        if (n <= 0) return 0;
        byte[][] mk = m.unpassMarkArray;
        if (mk == null) return 0;
        int h = mk.length, w = h == 0 ? 0 : mk[0].length;
        // lop nen: o 255 = troi/khong co dat (o cam cua map goc khong danh dau troi -> quai them bi dung giua troi)
        byte[] bottom = md.bottomCanvasData;
        if (bottom == null || bottom.length != w * h) bottom = null;

        // diem can tranh: cong dich chuyen, diem hoi sinh, NPC
        ArrayList<int[]> avoid = new ArrayList<int[]>();
        avoid.add(new int[] { m.getBornX(), m.getBornY() });
        if (m.doorList != null) for (hero.map.detail.Door d : m.doorList) if (d != null) avoid.add(new int[] { d.x, d.y });
        for (Object o : m.getNpcList().toArray()) {
            if (o instanceof hero.npc.Npc) avoid.add(new int[] { ((hero.npc.Npc) o).getCellX(), ((hero.npc.Npc) o).getCellY() });
        }

        Random rnd = new Random(m.getID() * 7919L + 31);
        NotPlayerServiceImpl nps = NotPlayerServiceImpl.getInstance();
        int made = 0;
        for (int i = 0; i < n * 30 && made < n; i++) {
            Monster tpl = src.get(rnd.nextInt(src.size()));
            int x = tpl.getOrgX() + rnd.nextInt(13) - 6, y = tpl.getOrgY() + rnd.nextInt(13) - 6;
            if (x < 1 || y < 1 || x >= w - 1 || y >= h - 1 || mk[y][x] != 0) continue;
            boolean bad = false;
            // ca o va 8 o quanh phai co dat va di duoc (khong dung mep vuc / giua troi)
            for (int dy = -1; dy <= 1 && !bad; dy++) for (int dx = -1; dx <= 1; dx++) {
                if (mk[y + dy][x + dx] != 0 || (bottom != null && (bottom[(y + dy) * w + x + dx] & 0xFF) == 255)) { bad = true; break; }
            }
            for (int dy = -2; dy <= 2 && !bad; dy++) for (int dx = -2; dx <= 2; dx++) if (busy.contains((x + dx) * 1000 + y + dy)) { bad = true; break; }
            for (int k = 0; k < avoid.size() && !bad; k++) {
                int[] a = avoid.get(k);
                if (Math.abs(a[0] - x) < 4 && Math.abs(a[1] - y) < 4) bad = true;
            }
            if (bad) continue;
            Monster mo = nps.buildMonsterInstance(tpl.getModelID());
            if (mo == null) continue;
            mo.setCellX((short) x);
            mo.setCellY((short) y);
            mo.live(m);
            mo.setOrgMap(m);
            mo.setOrgX((short) x);
            mo.setOrgY((short) y);
            mo.setOrgZ(tpl.getOrgZ());
            mo.setRetime(tpl.getRetime());
            if (!m.getMonsterList().add(mo)) continue;
            mo.active();
            busy.add(x * 1000 + y);
            made++;
        }
        return made;
    }
}
