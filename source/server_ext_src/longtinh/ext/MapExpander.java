package longtinh.ext;

import hero.map.Map;
import hero.map.MapModelData;
import hero.map.service.MapModelDataDict;
import hero.map.service.MapServiceImpl;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Noi rong ban do, khong gioi han theo kich thuoc man hinh.
 *
 * - Chi noi ve BEN PHAI va PHIA DUOI: toa do NPC, quai, cong dich chuyen, diem hoi sinh giu nguyen.
 * - Dia hinh moi sinh tu chinh cac o cua ban do (kieu "Wave Function Collapse" rut gon): hoc cap o ke nhau
 *   (trai-phai, tren-duoi) va tan suat, dien dan ra ngoai, cang xa mep cang nghieng ve o nen pho bien nhat.
 * - Vat can / cac lop phu cua o moi = gia tri pho bien nhat cua cung loai o trong ban do goc (khong tinh o co
 *   vat trang tri de len) -> o co/tuyet di duoc, o nuoc/vach da khong di duoc giong ban do that.
 * - Lop vat trang tri (cay, nha...) o vung moi de trong.
 * - Mang nao khong dung dinh dang mong doi (vd do dai khac rong x cao) -> bo qua ca ban do do, ghi log.
 * Cau hinh qua bien he thong: -Dlongtinh.mapexpand=off de tat; longtinh.mapexpand.w / .h = kich thuoc toi thieu.
 */
public final class MapExpander {

    private MapExpander() {}

    /** Noi them 1/RATIO moi chieu: -Dlongtinh.mapexpand.ratio=3. */
    static final int RATIO = Math.max(1, Integer.getInteger("longtinh.mapexpand.ratio", 3).intValue());
    /** Vung moi di duoc 100% (tat bang -Dlongtinh.mapexpand.walkall=off). */
    static final boolean WALK_ALL = !"off".equalsIgnoreCase(System.getProperty("longtinh.mapexpand.walkall", "on"));

    public static void expandAll() {
        if ("off".equalsIgnoreCase(System.getProperty("longtinh.mapexpand", "on"))) {
            System.out.println("[MapExpand] tat");
            return;
        }


        startRescue();
        long t0 = System.currentTimeMillis();
        int models = 0, maps = 0, skipped = 0, already = 0, spawned = 0, modelSpawned = 0;
        ArrayList<MapModelData> list = MapModelDataDict.getInstance().getMapModelDataList();
        java.util.List<String> template = new ArrayList<String>();
        java.util.List<String> typeLines = new ArrayList<String>();
        for (MapModelData md : list) {
            try {
                typeLines.add(typeLine(md));
            } catch (Throwable e) {
                System.out.println("[MapExpand] loi ghi loai ban do " + md.id + ": " + e);
            }
            try {
                int ow0 = md.width, oh0 = md.height;
                template.add("# " + md.name + " (goc " + ow0 + "x" + oh0 + ")\n#" + md.id + "=w:" + ((ow0 + RATIO - 1) / RATIO) + ",h:" + ((oh0 + RATIO - 1) / RATIO) + "\n");
                dumpIfAsked(md, "_goc");
                int r = expandModel(md);
                if (md.id == 35) openMap35Gate(md);
                dumpIfAsked(md, "_moi");
                if (r > 0) { models++; modelSpawned += injectModelMonsters(md, ow0, oh0); } else if (r < 0) skipped++; else already++;
                Map m = MapServiceImpl.getInstance().getNormalMapByID(md.id);
                if (m != null) {
                    if (r > 0) {
                        int ow = m.getWidth(), oh = m.getHeight();
                        if (expandMap(m) > 0) {
                            maps++;
                            spawned += spawnMonsters(m, ow, oh);
                        }
                    }
                    if (md.id == 35) openMap35Gate(m);
                }
            } catch (Throwable e) {
                skipped++;
                System.out.println("[MapExpand] loi ban do " + md.id + ": " + e);
            }
        }
        writeConfTemplate(template);
        writeTypes(typeLines);
        System.out.println("[MapExpand] noi " + models + " mau ban do, " + maps + " ban do dang chay; giu nguyen "
                + already + " (du lon), bo qua " + skipped + " (" + (System.currentTimeMillis() - t0) + " ms), them 1/" + RATIO + " moi chieu; "
                + "them " + spawned + " quai o vung moi (ban do dang chay) + " + modelSpawned + " quai vao mau (pho ban/ban sao)");
        System.out.println("[MapExpand] ra soat " + reportMaps + " luot noi: lap " + reportFilled + " o nen, mo " + reportCorridor
                + " o loi di; con vung MOI khong toi duoc: " + reportBadNew + ", con vung cu lon bi tach: " + reportBadRegion
                + "; khong tim duoc o nen: " + reportNoGround + ", bo o khong doc duoc: " + reportNoImage + "; them " + treesAdded + " cay (tinh ca mau va ban do dang chay)");
    }

    /** Mot dong bang loai ban do (goi TRUOC expandModel): id, ten, W, H, so npc, so quai, bornX, bornY, monsterModelIDAbout. */
    private static String typeLine(MapModelData md) {
        int npc = 0, mon = 0;
        if (md.notPlayerObjectList != null) {
            for (hero.map.detail.OtherObjectData o : md.notPlayerObjectList) {
                if (o == null || o.modelID == null || o.modelID.length() == 0) continue;
                char k = Character.toLowerCase(o.modelID.charAt(0));
                if (k == 'n') npc++; else if (k == 'm') mon++;
            }
        }
        final String T = "\t";
        return md.id + T + md.name + T + md.width + T + md.height + T + npc + T + mon + T
                + md.bornX + T + md.bornY + T + (md.monsterModelIDAbout == null ? "" : md.monsterModelIDAbout) + "\n";
    }

    private static long leadId(String line) {
        int t = line.indexOf('\t');
        try { return Long.parseLong(t < 0 ? line.trim() : line.substring(0, t)); } catch (NumberFormatException e) { return Long.MAX_VALUE; }
    }

    private static void writeTypes(java.util.List<String> lines) {
        try {
            // sap theo id ban do: thu tu duyet HashMap doi moi lan chay lam git bao sua ca tep
            java.util.List<String> sorted = new java.util.ArrayList<String>(lines);
            java.util.Collections.sort(sorted, new java.util.Comparator<String>() {
                public int compare(String a, String b) {
                    long x = leadId(a), y = leadId(b);
                    return x != y ? (x < y ? -1 : 1) : a.compareTo(b);
                }
            });
            StringBuilder sb = new StringBuilder();
            for (String l : sorted) sb.append(l);
            byte[] data = sb.toString().getBytes("UTF-8");
            java.io.File f = new java.io.File("conf/mapexpand-types.tsv");
            // noi dung khong doi thi khong ghi lai (giu nguyen ngay sua, khong lam ban git)
            if (f.isFile() && f.length() == data.length
                    && java.util.Arrays.equals(java.nio.file.Files.readAllBytes(f.toPath()), data)) return;
            java.io.OutputStream os = new java.io.FileOutputStream(f);
            try { os.write(data); } finally { os.close(); }
        } catch (Throwable e) {
            System.out.println("[MapExpand] khong ghi duoc mapexpand-types.tsv: " + e);
        }
    }

    /**
     * Vi tri da luu cua nhan vat co the nam ngoai ban do (vd vung ve them bi thu nho lai): dua ve diem hoi sinh.
     * Kiem 2 giay mot lan, chi dong vao nguoi dang dung ngoai bien ban do.
     */
    private static void startRescue() {
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(2000L);
                        for (Object o : hero.player.service.PlayerServiceImpl.getInstance().getPlayerList().toArray()) {
                            hero.player.HeroPlayer p = (hero.player.HeroPlayer) o;
                            Map m = p == null ? null : p.where();
                            if (m == null || (p.getCellX() >= 0 && p.getCellY() >= 0
                                    && p.getCellX() < m.getWidth() && p.getCellY() < m.getHeight())) continue;
                            System.out.println("[MapExpand] dua " + p.getName() + " tu (" + p.getCellX() + "," + p.getCellY()
                                    + ") ngoai ban do / trong vach " + m.getID() + " ve diem hoi sinh");
                            BotServiceImpl.teleport(p, m);
                        }
                    } catch (InterruptedException e) {
                        return;
                    } catch (Throwable e) {
                        System.out.println("[MapExpand] loi dua nguoi ve ban do: " + e);
                    }
                }
            }
        }, "LongTinh-MapRescue");
        t.setDaemon(true);
        t.start();
    }

    // ------------------------------------------------------------------ ve them RIENG cho tung ban do
    private static final java.io.File MAP_CONF = new java.io.File("conf/mapexpand.properties");

    /** Thiet lap ve them cua mot ban do; -1 = tu tinh theo quy tac chung. */
    static final class MapDraw {
        boolean off;
        int w = -1, h = -1, trees = -1, monsters = -1;
    }

    private static java.util.Properties mapConf;
    private static java.util.Properties mapArtworkConf;
    private static final HashMap<Integer, MapDraw> MAP_DRAW = new HashMap<Integer, MapDraw>();

    /** Doc kich thuoc tu artwork truoc, sau do de mapexpand.properties ghi de tuy chon. */
    static MapDraw mapDraw(int id) {
        MapDraw d = MAP_DRAW.get(Integer.valueOf(id));
        if (d != null) return d;
        loadMapDrawProperties();
        d = new MapDraw();
        String key = String.valueOf(id);
        applyMapDrawConfig(d, mapArtworkConf.getProperty(key), id, new java.io.File("conf/mapexpand-artwork.properties"));
        applyMapDrawConfig(d, mapConf.getProperty(key), id, MAP_CONF);
        MAP_DRAW.put(Integer.valueOf(id), d);
        return d;
    }

    private static void loadMapDrawProperties() {
        if (mapConf != null) return;
        mapConf = loadProperties(MAP_CONF);
        mapArtworkConf = loadProperties(new java.io.File("conf/mapexpand-artwork.properties"));
    }

    private static java.util.Properties loadProperties(java.io.File file) {
        java.util.Properties properties = new java.util.Properties();
        if (file.isFile()) {
            try (java.io.Reader r = new java.io.InputStreamReader(new java.io.FileInputStream(file), "UTF-8")) {
                properties.load(r);
            } catch (Exception e) {
                System.out.println("[MapExpand] khong doc duoc " + file + ": " + e);
            }
        }
        return properties;
    }

    private static void applyMapDrawConfig(MapDraw d, String value, int id, java.io.File source) {
        if (value == null) return;
        for (String part : value.trim().split(",")) {
            String[] kv = part.trim().split(":");
            try {
                if (kv[0].trim().equalsIgnoreCase("off")) d.off = true;
                else if (kv.length == 2) {
                    int n = Math.max(0, Integer.parseInt(kv[1].trim()));
                    String k = kv[0].trim().toLowerCase();
                    if (k.equals("w")) d.w = n;
                    else if (k.equals("h")) d.h = n;
                    else if (k.equals("trees")) d.trees = n;
                    else if (k.equals("monsters")) d.monsters = n;
                }
            } catch (NumberFormatException e) {
                System.out.println("[MapExpand] " + source + " ban do " + id + ": gia tri sai '" + part + "'");
            }
        }
    }

    /** Lan chay dau: ghi san danh sach moi ban do (id, ten, kich thuoc goc) de chi can bo dau # va sua. */
    private static void writeConfTemplate(java.util.List<String> lines) {
        if (MAP_CONF.exists()) return;
        try (java.io.Writer w = new java.io.OutputStreamWriter(new java.io.FileOutputStream(MAP_CONF), "UTF-8")) {
            w.write("# Ve them RIENG cho tung ban do. Sua xong phai khoi dong lai server.\n");
            w.write("# Cu phap:  <id>=w:<o them ben phai>,h:<o them phia duoi>,trees:<so cay>,monsters:<so quai>\n");
            w.write("#           <id>=off   (giu nguyen ban do goc)\n");
            w.write("# Bo muc nao thi muc do tu tinh (mac dinh them 1/3 moi chieu). Moi chieu toi da 127 o.\n");
            w.write("# Kich thuoc tu anh duoc tao rieng trong conf/mapexpand-artwork.properties.\n\n");
            for (String s : lines) w.write(s);
        } catch (Exception e) {
            System.out.println("[MapExpand] khong ghi duoc " + MAP_CONF + ": " + e);
        }
    }

    /**
     * Them quai vao vung moi: chon ngau nhien (co dinh theo ban do) trong cac loai quai THUONG dang co tren ban do,
     * so luong ti le dien tich di duoc cua vung moi / vung cu (toi da 24), dat o o di duoc, hoi sinh nhu quai goc.
     */
    private static int spawnMonsters(Map m, int ow, int oh) {
        if ("off".equalsIgnoreCase(System.getProperty("longtinh.mapexpand.monsters", "on"))) return 0;
        try {
            java.util.ArrayList<hero.npc.Monster> src = new java.util.ArrayList<hero.npc.Monster>();
            for (Object o : m.getMonsterList()) {
                if (!(o instanceof hero.npc.Monster)) continue;
                hero.npc.Monster mo = (hero.npc.Monster) o;
                if (mo.getMonsterLevel() == hero.npc.detail.EMonsterLevel.BOSS || mo.getModelID() == null) continue;
                if (mo.getExistsTime() > 0) continue;   // quai tam thoi (su kien) khong nhan ban
                src.add(mo);
            }
            if (src.isEmpty()) return 0;
            byte[][] mk = (byte[][]) get(m, "unpassMarkArray");
            int nw = m.getWidth(), nh = m.getHeight();
            int oldFree = 0;
            java.util.ArrayList<int[]> free = new java.util.ArrayList<int[]>();
            for (int y = 0; y < nh; y++) {
                for (int x = 0; x < nw; x++) {
                    if (mk[y][x] != 0) continue;
                    if (x < ow && y < oh) oldFree++;
                    else if (x >= ow + 1 || y >= oh + 1) free.add(new int[] { x, y });   // cach mep cu 1 o
                }
            }
            if (oldFree == 0 || free.isEmpty()) return 0;
            int n = (int) Math.round(1.3 * src.size() * free.size() / oldFree);
            n = Math.max(0, Math.min(Math.min(MAX_NEW_MONSTERS, MAX_TOTAL_MONSTERS - src.size()),
                    mapDraw(m.getID()).monsters >= 0 ? mapDraw(m.getID()).monsters : Math.max(6, n)));
            java.util.Random rnd = new java.util.Random(m.getID() * 7919L + 17);
            hero.npc.service.NotPlayerServiceImpl nps = hero.npc.service.NotPlayerServiceImpl.getInstance();
            int made = 0;
            java.util.HashSet<Integer> used = new java.util.HashSet<Integer>();
            for (int i = 0; i < n * 8 && made < n; i++) {
                hero.npc.Monster tpl = src.get(rnd.nextInt(src.size()));
                int[] c = free.get(rnd.nextInt(free.size()));
                // khong dat 2 quai qua sat nhau
                boolean close = false;
                for (int dy = -2; dy <= 2 && !close; dy++) for (int dx = -2; dx <= 2; dx++) if (used.contains((c[1] + dy) * 1000 + c[0] + dx)) { close = true; break; }
                if (close) continue;
                hero.npc.Monster mo = nps.buildMonsterInstance(tpl.getModelID());
                if (mo == null) continue;
                short x = (short) c[0], y = (short) c[1];
                mo.setCellX(x);
                mo.setCellY(y);
                mo.live(m);
                mo.setOrgMap(m);
                mo.setOrgX(x);
                mo.setOrgY(y);
                mo.setOrgZ(tpl.getOrgZ());
                mo.setRetime(tpl.getRetime());
                if (!m.getMonsterList().add(mo)) continue;
                mo.active();
                used.add(c[1] * 1000 + c[0]);
                made++;
            }
            return made;
        } catch (Throwable e) {
            System.out.println("[MapExpand] loi them quai ban do " + m.getID() + ": " + e);
            return 0;
        }
    }


    /**
     * Pho ban / ban sao duoc dung lai tu MapModelData moi lan mo -> them quai thang vao danh sach doi tuong cua mau
     * (notPlayerObjectList, modelID bat dau bang "m") de moi lan mo pho ban vung moi deu co quai.
     */
    private static int injectModelMonsters(MapModelData md, int ow, int oh) {
        if ("off".equalsIgnoreCase(System.getProperty("longtinh.mapexpand.monsters", "on"))) return 0;
        try {
            hero.map.detail.OtherObjectData[] cur = md.notPlayerObjectList;
            byte[][] mk = md.unpassMarkArray;
            if (cur == null || mk == null) return 0;
            int nw = md.width, nh = md.height;
            hero.npc.service.NotPlayerServiceImpl nps = hero.npc.service.NotPlayerServiceImpl.getInstance();
            ArrayList<hero.map.detail.OtherObjectData> src = new ArrayList<hero.map.detail.OtherObjectData>();
            java.util.HashMap<String, Boolean> okCache = new java.util.HashMap<String, Boolean>();
            for (hero.map.detail.OtherObjectData d : cur) {
                if (d == null || d.modelID == null || !d.modelID.startsWith("m")) continue;
                Boolean ok = okCache.get(d.modelID);
                if (ok == null) {
                    hero.npc.Monster t = nps.buildMonsterInstance(d.modelID);
                    ok = Boolean.valueOf(t != null && t.getMonsterLevel() != hero.npc.detail.EMonsterLevel.BOSS && t.getExistsTime() <= 0);
                    okCache.put(d.modelID, ok);
                }
                if (ok.booleanValue()) src.add(d);
            }
            if (src.isEmpty()) return 0;
            int oldFree = 0;
            ArrayList<int[]> free = new ArrayList<int[]>();
            for (int y = 0; y < nh; y++) {
                for (int x = 0; x < nw; x++) {
                    if (mk[y][x] != 0) continue;
                    if (x < ow && y < oh) oldFree++;
                    else if (x >= ow + 1 || y >= oh + 1) free.add(new int[] { x, y });
                }
            }
            if (oldFree == 0 || free.isEmpty()) return 0;
            int n = (int) Math.round(1.3 * src.size() * free.size() / oldFree);
            n = Math.max(0, Math.min(Math.min(MAX_NEW_MONSTERS, MAX_TOTAL_MONSTERS - src.size()),
                    mapDraw(md.id).monsters >= 0 ? mapDraw(md.id).monsters : Math.max(6, n)));
            java.util.Random rnd = new java.util.Random(md.id * 7919L + 17);
            ArrayList<hero.map.detail.OtherObjectData> add = new ArrayList<hero.map.detail.OtherObjectData>();
            java.util.HashSet<Integer> used = new java.util.HashSet<Integer>();
            for (int i = 0; i < n * 8 && add.size() < n; i++) {
                hero.map.detail.OtherObjectData tpl = src.get(rnd.nextInt(src.size()));
                int[] c = free.get(rnd.nextInt(free.size()));
                boolean close = false;
                for (int dy = -2; dy <= 2 && !close; dy++) for (int dx = -2; dx <= 2; dx++) if (used.contains((c[1] + dy) * 1000 + c[0] + dx)) { close = true; break; }
                if (close) continue;
                hero.map.detail.OtherObjectData d = new hero.map.detail.OtherObjectData();
                d.modelID = tpl.modelID;
                d.x = (byte) c[0];
                d.y = (byte) c[1];
                d.z = tpl.z;
                d.movePath = tpl.movePath;
                d.animationID = tpl.animationID;
                d.pngId = tpl.pngId;
                d.decorater = tpl.decorater;
                add.add(d);
                used.add(c[1] * 1000 + c[0]);
            }
            if (add.isEmpty()) return 0;
            hero.map.detail.OtherObjectData[] all = new hero.map.detail.OtherObjectData[cur.length + add.size()];
            System.arraycopy(cur, 0, all, 0, cur.length);
            for (int i = 0; i < add.size(); i++) all[cur.length + i] = add.get(i);
            md.notPlayerObjectList = all;
            return add.size();
        } catch (Throwable e) {
            System.out.println("[MapExpand] loi them quai vao mau " + md.id + ": " + e);
            return 0;
        }
    }

    static final boolean FILL = "on".equalsIgnoreCase(System.getProperty("longtinh.mapexpand.fill", "off"));
    static final int MAX_NEW_MONSTERS = 64;
    /** Tong quai thuong toi da moi ban do (goc + them) de client va mang khong qua tai. */
    static final int MAX_TOTAL_MONSTERS = 110;

    // ------------------------------------------------------------------ doc/ghi truong theo ten (Map & MapModelData)
    private static Field field(Object o, String name) {
        Class<?> c = o.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static Object get(Object o, String name) throws Exception {
        Field f = field(o, name);
        return f == null ? null : f.get(o);
    }

    private static void set(Object o, String name, Object v) throws Exception {
        Field f = field(o, name);
        if (f != null) f.set(o, v);
    }

    static final String[] BYTE_GRIDS = { "bottomCanvasData", "transformData1", "transformData2", "resourceCanvasMap",
            "resourceTransformData" };

    /**
     * unpassData (gui cho client) = danh sach cap toa do o bi chan. Thu 4 cach sap xep, tra ve cach khop CHINH XAC
     * voi du lieu hien co: 0 = (x,y) quet theo hang, 1 = (y,x) theo hang, 2 = (x,y) theo cot, 3 = (y,x) theo cot; -1 = khong khop.
     */
    static int detectUnpassFormat(byte[] data, byte[][] mark, int w, int h) {
        if (data == null || mark == null) return -1;
        for (int f = 0; f < 4; f++) {
            byte[] e = encodeUnpass(mark, w, h, f);
            if (java.util.Arrays.equals(e, data)) return f;
        }
        return -1;
    }

    static byte[] encodeUnpass(byte[][] mark, int w, int h, int f) {
        java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
        if (f < 2) {
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) put(o, mark, x, y, f);
        } else {
            for (int x = 0; x < w; x++) for (int y = 0; y < h; y++) put(o, mark, x, y, f);
        }
        return o.toByteArray();
    }

    private static void put(java.io.ByteArrayOutputStream o, byte[][] mark, int x, int y, int f) {
        if (mark[y][x] == 0) return;
        if (f == 0 || f == 2) { o.write(x); o.write(y); } else { o.write(y); o.write(x); }
    }

    static int unpassFmtLogged = 0;

    /** Ban do co trong dong dump=... cua conf/mapexpand.properties thi xuat anh de lay toa do. */
    private static void dumpIfAsked(MapModelData md, String suffix) {
        mapDraw(md.id);
        if ("all".equalsIgnoreCase(mapConf.getProperty("dump", "").trim())) {   // xuat anh sach ban do goc cua TAT CA ban do
            if (suffix.equals("_goc")) {
                String ten = md.name == null ? "" : md.name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ").trim();
                MapPainters.dump(md.id + " - " + ten + " (" + md.width + "x" + md.height + " o)", md.tileImageID, md.width, md.height,
                        md.bottomCanvasData, md.transformData1, md.elementCanvasData, true, null);
            }
            return;
        }
        for (String s : mapConf.getProperty("dump", "").split(",")) {
            if (s.trim().equals(String.valueOf(md.id))) {
                MapPainters.dump(md.id + suffix, md.tileImageID, md.width, md.height, md.bottomCanvasData, md.transformData1, md.elementCanvasData, false, md.unpassMarkArray);
            }
        }
    }

    private static int expandModel(MapModelData md) throws Exception {
        int w = md.width, h = md.height;
        Plan p = plan(md, md.id, w, h);
        if (p == null) return -1;
        if (p.nw == w && p.nh == h) return 0;
        apply(md, p);
        md.width = (short) p.nw;
        md.height = (short) p.nh;
        return 1;
    }

    private static int expandMap(Map m) throws Exception {
        int w = m.getWidth(), h = m.getHeight();
        Plan p = plan(m, m.getID(), w, h);
        if (p == null || (p.nw == w && p.nh == h)) return 0;
        apply(m, p);
        m.setWidth(p.nw);
        m.setHeight(p.nh);
        if (m.getName() != null && m.getName().indexOf(System.getProperty("longtinh.mapexpand.debug", "\u0000")) >= 0) {
            byte[][] mk = (byte[][]) get(m, "unpassMarkArray");
            StringBuilder sb = new StringBuilder("[MapExpand] " + m.getID() + " " + m.getName() + " " + w + "x" + h + " -> " + p.nw + "x" + p.nh + " (x tu " + (w - 6) + ", '|' = mep cu)\n");
            for (int y = 0; y < p.nh; y++) {
                for (int x = Math.max(0, w - 6); x < p.nw; x++) {
                    if (x == w) sb.append('|');
                    sb.append(mk[y][x] == 0 ? '.' : '#');
                }
                sb.append(y == h - 1 ? "  <- hang cuoi cu\n" : "\n");
            }
            System.out.println(sb);
        }
        return 1;
    }

    private static void openMap35Gate(Object o) throws Exception {
        int id = o instanceof Map ? ((Map) o).getID() : ((MapModelData) o).id;
        if (id != 35) return;
        int w = o instanceof Map ? ((Map) o).getWidth() : ((MapModelData) o).width;
        int h = o instanceof Map ? ((Map) o).getHeight() : ((MapModelData) o).height;
        if (w < 35 || h < 70) {
            System.out.println("[MapExpand] map35 khong mo cong: kich thuoc " + w + "x" + h + " qua nho");
            return;
        }
        byte[][] mark = (byte[][]) get(o, "unpassMarkArray");
        if (mark == null || mark.length != h) throw new IllegalStateException("map35 unpassMarkArray khong hop le");
        for (int y = 0; y < h; y++) {
            if (mark[y] == null || mark[y].length != w) throw new IllegalStateException("map35 unpassMarkArray hang " + y + " khong hop le");
        }
        byte[] data = (byte[]) get(o, "unpassData");
        int format = data == null ? -2 : detectUnpassFormat(data, mark, w, h);
        if (data != null && format < 0) {
            System.out.println("[MapExpand] map35 khong mo cong: khong nhan dang duoc unpassData");
            return;
        }
        int opened = 0;
        for (int y = 58; y < h; y++) {
            for (int x = 27; x < 35; x++) {
                if (mark[y][x] != 0) opened++;
                mark[y][x] = 0;
            }
        }
        set(o, "unpassMarkArray", mark);
        if (format >= 0) set(o, "unpassData", encodeUnpass(mark, w, h, format));
        System.out.println("[MapExpand] map35 mo cong chinh: " + opened + " o");
    }

    /** Ke hoach noi: kich thuoc cu/moi + dinh dang unpassData. */
    static final class Plan {
        int id, w, h, nw, nh;
        int unpassFmt = -2;   // dinh dang unpassData (xem detectUnpassFormat), -2 = khong co
    }

    private static Plan plan(Object o, int id, int w, int h) throws Exception {
        if (w <= 0 || h <= 0) return null;
        // chi noi them 1/RATIO kich thuoc cu moi chieu (mac dinh them 1 phan 3 ban do cu)
        MapDraw cfg = mapDraw(id);
        int addW = cfg.off ? 0 : (cfg.w >= 0 ? cfg.w : (w + RATIO - 1) / RATIO);
        int addH = cfg.off ? 0 : (cfg.h >= 0 ? cfg.h : (h + RATIO - 1) / RATIO);
        int nw = Math.min(127, w + addW), nh = Math.min(127, h + addH);
        Plan p = new Plan();
        p.id = id;
        p.w = w;
        p.h = h;
        p.nw = nw;
        p.nh = nh;
        if (nw == w && nh == h) return p;
        if (nw > 127 || nh > 127) return null;   // client luu so cot/hang bang byte co dau
        byte[] bottom = (byte[]) get(o, "bottomCanvasData");
        if (bottom == null || bottom.length != w * h) {
            System.out.println("[MapExpand] bo qua " + id + ": bottomCanvasData " + (bottom == null ? "null" : bottom.length) + " != " + w * h);
            return null;
        }
        for (String n : BYTE_GRIDS) {
            byte[] a = (byte[]) get(o, n);
            if (a != null && a.length != 0 && a.length != w * h) {
                System.out.println("[MapExpand] " + id + ": lop " + n + " dai " + a.length + " != " + w * h + " (du lieu goc khong khop) -> giu nguyen lop nay");
            }
        }
        byte[][] mark = (byte[][]) get(o, "unpassMarkArray");
        if (mark == null || mark.length != h || (h > 0 && mark[0] != null && mark[0].length != w)) {
            System.out.println("[MapExpand] bo qua " + id + ": unpassMarkArray " + (mark == null ? "null" : mark.length + "x" + (mark.length > 0 && mark[0] != null ? mark[0].length : -1)));
            return null;
        }
        byte[] ud = (byte[]) get(o, "unpassData");
        p.unpassFmt = ud == null ? -2 : detectUnpassFormat(ud, mark, w, h);
        if (p.unpassFmt == -1) {
            int n = 0;
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (mark[y][x] != 0) n++;
            if (unpassFmtLogged++ < 3) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < Math.min(16, ud.length); i++) sb.append(ud[i] & 0xFF).append(' ');
                System.out.println("[MapExpand] bo qua " + id + ": unpassData (" + ud.length + " byte, o chan=" + n + ") khong ro dinh dang: " + sb);
            }
            return null;
        }
        return p;
    }

    // ------------------------------------------------------------------ them cay o vung moi
    static int treesAdded = 0;
    private static final HashMap<Integer, Boolean> TREE = new HashMap<Integer, Boolean>();

    /** Anh vat trang tri la cay: kich thuoc vua phai va nhieu mau tan la (xanh la hoac hoa hong). */
    private static boolean isTree(int imageId) {
        Boolean c = TREE.get(Integer.valueOf(imageId));
        if (c != null) return c.booleanValue();
        boolean tree = false;
        try {
            java.awt.image.BufferedImage im = javax.imageio.ImageIO.read(new java.io.File("res/tiles/map/element/" + imageId + ".png"));
            if (im != null && im.getWidth() >= 32 && im.getWidth() <= 128 && im.getHeight() >= 40 && im.getHeight() <= 144) {
                int solid = 0, leaf = 0;
                for (int y = 0; y < im.getHeight(); y++) {
                    for (int x = 0; x < im.getWidth(); x++) {
                        int p = im.getRGB(x, y);
                        if ((p >>> 24) < 128) continue;
                        solid++;
                        int r = (p >> 16) & 255, g = (p >> 8) & 255, bl = p & 255;
                        if ((g > r + 15 && g > bl + 15) || (r > g + 50 && bl > g + 20)) leaf++;
                    }
                }
                tree = solid > 0 && leaf * 100 >= solid * 30;
            }
        } catch (Throwable e) {
            tree = false;
        }
        TREE.put(Integer.valueOf(imageId), Boolean.valueOf(tree));
        return tree;
    }

    /**
     * Rai them cay (chi dung anh cay da co tren chinh ban do) vao vung moi, cach nhau toi thieu 5 o, khong chan duong.
     * Danh sach (x, y, anh) duoc xep lai theo hang y vi client doc theo hang.
     */
    private static void plantTrees(Object o, Plan p, byte[][] mk) throws Exception {
        if ("off".equalsIgnoreCase(System.getProperty("longtinh.mapexpand.trees", "on"))) return;
        short[] elem = (short[]) get(o, "elementCanvasData");
        if (elem == null || elem.length == 0 || elem.length % 3 != 0 || elem.length == p.w * p.h) return;
        ArrayList<Short> kinds = new ArrayList<Short>();
        ArrayList<short[]> all = new ArrayList<short[]>();
        for (int i = 0; i + 2 < elem.length; i += 3) {
            all.add(new short[] { elem[i], elem[i + 1], elem[i + 2] });
            int same = 0;   // cay doc nhat / chi 2 cai (cay cong dich chuyen, cay moc) khong nhan ban
            for (int k = 0; k + 2 < elem.length; k += 3) if (elem[k + 2] == elem[i + 2]) same++;
            if (same >= 3 && !kinds.contains(Short.valueOf(elem[i + 2])) && isTree(elem[i + 2])) kinds.add(Short.valueOf(elem[i + 2]));
        }
        if (kinds.isEmpty()) return;
        byte[] trans = (byte[]) get(o, "resourceTransformData");
        java.util.Random rnd = new java.util.Random(p.w * 31L + p.h * 7L + elem.length);
        int want = mapDraw(p.id).trees;
        if (want < 0) want = Math.min(70, (p.nw * p.nh - p.w * p.h) / 60);
        int made = 0;
        for (int tries = 0; tries < want * 20 && made < want; tries++) {
            int x = rnd.nextInt(p.nw - 5), y = 2 + rnd.nextInt(p.nh - 3);
            if ((x < p.w && y < p.h) || mk[y][x] != 0) continue;
            boolean close = false;
            for (short[] e : all) {
                if (Math.abs(e[0] - x) < 5 && Math.abs(e[1] - y) < 4) {
                    close = true;
                    break;
                }
            }
            if (close) continue;
            all.add(new short[] { (short) x, (short) y, kinds.get(rnd.nextInt(kinds.size())).shortValue() });
            if (trans != null && trans.length == p.nw * p.nh) trans[y * p.nw + x] = 0;
            made++;
        }
        java.util.Collections.sort(all, new java.util.Comparator<short[]>() {   // on dinh: giu thu tu trong cung hang
            public int compare(short[] a, short[] b) {
                return a[1] - b[1];
            }
        });
        short[] n = new short[all.size() * 3];
        for (int i = 0; i < all.size(); i++) System.arraycopy(all.get(i), 0, n, i * 3, 3);
        set(o, "elementCanvasData", n);
        treesAdded += made;
    }

    // ------------------------------------------------------------------ lap nen + noi lien vung moi
    /** Dai trong toi da (o) giua o di duoc cuoi cung va mep cu duoc lap kin ca dai. */
    static final int SEAM_MARGIN = 24;
    /** Vung di duoc tu so o nay tro len ma chua toi duoc vung moi thi mo loi di. */
    static final int MIN_REGION = 12;
    static int reportNoGround = 0, reportNoImage = 0;
    private static final HashMap<Integer, boolean[]> SOLID = new HashMap<Integer, boolean[]>();
    static final HashMap<Integer, boolean[]> HOLE = new HashMap<Integer, boolean[]>();

    /** Voi moi o cua bo o: true neu it nhat 85% diem anh dac va khong phai mau nuoc/troi. null neu khong doc duoc anh. */
    static boolean[] solidTiles(int tileImageID) {
        Integer key = Integer.valueOf(tileImageID);
        if (SOLID.containsKey(key)) return SOLID.get(key);
        boolean[] r = null;
        try {
            java.awt.image.BufferedImage im = javax.imageio.ImageIO.read(new java.io.File("res/tiles/map/tile/" + tileImageID + ".png"));
            if (im != null) {
                r = new boolean[256];
                boolean[] hole = new boolean[256];
                java.util.Arrays.fill(hole, true);   // chi so ngoai bo o = trong
                int perLine = im.getWidth() / 16, rows = im.getHeight() / 16;
                HOLE.put(key, hole);
                for (int t = 0; t < Math.min(255, perLine * rows); t++) {
                    int bad = 0;
                    for (int y = 0; y < 16; y++) {
                        for (int x = 0; x < 16; x++) {
                            int c = im.getRGB(t % perLine * 16 + x, t / perLine * 16 + y);
                            int red = (c >> 16) & 255, blue = c & 255;
                            if ((c >>> 24) < 128 || blue - red > 80) bad++;
                        }
                    }
                    r[t] = bad * 100 <= 256 * 15;
                    hole[t] = bad * 100 > 256 * 60;   // o chan vach co phan trong suot khong tinh la trong
                }
            }
        } catch (Throwable e) {
            System.out.println("[MapExpand] khong doc duoc bo o " + tileImageID + ": " + e);
        }
        if (r == null) reportNoImage++;
        SOLID.put(key, r);
        return r;
    }

    static int reportMaps = 0, reportFilled = 0, reportCorridor = 0, reportBadNew = 0, reportBadRegion = 0;

    /**
     * 1) Moi o cua vung moi la NEN DAT that (khong con nuoc / vuc / vach, khong chi "di duoc" tren du lieu).
     * 2) Lap dai trong o mep phai / mep duoi cua ban do cu (cho noi) de khong con khe ngan cach.
     * 3) Ra soat: vung di duoc nao cua ban do cu chua toi duoc vung moi thi mo loi di rong 2 o (it o phai lap nhat).
     * oldMark = vat can goc (w x h); mk = vat can moi (nh x nw), duoc sua truc tiep cung cac lop o nen.
     */
    private static void openAndConnect(Object o, Plan p, byte[][] oldMark, byte[][] mk) throws Exception {
        int w = p.w, h = p.h, nw = p.nw, nh = p.nh;
        byte[] bottom = (byte[]) get(o, "bottomCanvasData");
        if (bottom == null || bottom.length != nw * nh) return;
        // loai o "nen dat": trong ban do cu phan lon (>= 80%) la di duoc
        int[] walk = new int[256], all = new int[256];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int t = bottom[y * nw + x] & 0xFF;
                all[t]++;
                if (oldMark[y][x] == 0) walk[t]++;
            }
        }
        // chi xet o co HINH nen dac: du lieu goc co o troi/nuoc danh dau "di duoc", lap bang no thi van thay khe
        int tileSet = o instanceof Map ? ((Map) o).getTileID() : ((MapModelData) o).tileImageID;
        boolean[] solid = solidTiles(tileSet);
        boolean[] hole = HOLE.get(Integer.valueOf(tileSet));
        boolean[] ground = new boolean[256];
        int common = -1;
        for (int t = 0; t < 256; t++) {
            if (solid != null && !solid[t]) continue;
            ground[t] = all[t] > 0 && walk[t] * 5 >= all[t] * 4;
            if (walk[t] > 0 && (common < 0 || walk[t] > walk[common])) common = t;
        }
        if (common < 0) {
            reportNoGround++;
            return;
        }
        ground[common] = true;
        // o can lap = o khong co hinh (troi, nuoc, trong). Vach da / bac thang / go tuong GIU NGUYEN hinh (van di qua duoc),
        // lap ca chung thi vung ve them mat het dia hinh. Khong doc duoc anh bo o thi lap moi o khong phai nen.
        boolean[] empty = new boolean[256];
        for (int t = 0; t < 256; t++) empty[t] = solid != null ? hole[t] : !ground[t];
        // o mau cho moi loai nen: mot o di duoc cua ban do cu (de chep cac lop phu)
        int[] sample = new int[256];
        java.util.Arrays.fill(sample, -1);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int t = bottom[y * nw + x] & 0xFF;
                if (oldMark[y][x] == 0 && sample[t] < 0) sample[t] = y * nw + x;
            }
        }
        // lap bang MOT loai san phang cua ban do (o hay ghep thanh mang 2x2 cung loai). Tron nhieu loai quanh do
        // thi lan o bac thang / go tuong -> thanh soc ngang.
        int[] block = new int[256];
        for (int y = 0; y + 1 < h; y++) {
            for (int x = 0; x + 1 < w; x++) {
                int i = y * nw + x;
                int t = bottom[i] & 0xFF;
                if (ground[t] && oldMark[y][x] == 0 && (bottom[i + 1] & 0xFF) == t && (bottom[i + nw] & 0xFF) == t
                        && (bottom[i + nw + 1] & 0xFF) == t) block[t]++;
            }
        }
        int flat = common;
        for (int t = 0; t < 256; t++) if (block[t] > block[flat]) flat = t;
        int[] fillWith = new int[nw * nh];
        java.util.Arrays.fill(fillWith, flat);
        boolean[] fill = new boolean[nw * nh];
        // (1) vung moi
        for (int y = 0; y < nh; y++) {
            for (int x = 0; x < nw; x++) {
                if (x < w && y < h) continue;
                mk[y][x] = 0;
                if (empty[bottom[y * nw + x] & 0xFF]) fill[y * nw + x] = true;
            }
        }
        // (2) cho noi
        if (nw > w) {
            for (int y = 0; y < h; y++) {
                int r = w - 1;
                while (r >= 0 && (oldMark[y][r] != 0 || !ground[bottom[y * nw + r] & 0xFF])) r--;
                int from = (r >= 0 && w - 1 - r <= SEAM_MARGIN) ? Math.min(r + 1, w - 3) : w - 3;
                for (int x = Math.max(0, from); x < w; x++) {
                    mk[y][x] = 0;
                    if (empty[bottom[y * nw + x] & 0xFF]) fill[y * nw + x] = true;
                }
            }
        }
        if (nh > h) {
            for (int x = 0; x < w; x++) {
                int r = h - 1;
                while (r >= 0 && (oldMark[r][x] != 0 || !ground[bottom[r * nw + x] & 0xFF])) r--;
                int from = (r >= 0 && h - 1 - r <= SEAM_MARGIN) ? Math.min(r + 1, h - 3) : h - 3;
                for (int y = Math.max(0, from); y < h; y++) {
                    mk[y][x] = 0;
                    if (empty[bottom[y * nw + x] & 0xFF]) fill[y * nw + x] = true;
                }
            }
        }
        // (3) noi cac vung chua toi duoc
        int start = (nh - 1) * nw + (nw - 1);   // goc vung moi
        for (int guard = 0; guard < 64; guard++) {
            boolean[] seen = flood(mk, nw, nh, start);
            int[] region = largestUnreached(mk, nw, nh, seen);
            if (region == null || region.length < MIN_REGION) break;
            // BFS 0-1 tu vung nay toi vung da noi: o di duoc gia 0, o bi chan gia 1
            int[] dist = new int[nw * nh], from = new int[nw * nh];
            java.util.Arrays.fill(dist, Integer.MAX_VALUE);
            java.util.ArrayDeque<Integer> dq = new java.util.ArrayDeque<Integer>();
            for (int c : region) {
                dist[c] = 0;
                from[c] = -1;
                dq.add(c);
            }
            int goal = -1;
            while (!dq.isEmpty()) {
                int c = dq.poll();
                if (seen[c]) {
                    goal = c;
                    break;
                }
                int cx = c % nw, cy = c / nw;
                int[] nb = { cx > 0 ? c - 1 : -1, cx < nw - 1 ? c + 1 : -1, cy > 0 ? c - nw : -1, cy < nh - 1 ? c + nw : -1 };
                for (int n : nb) {
                    if (n < 0) continue;
                    int cost = mk[n / nw][n % nw] == 0 ? 0 : 1;
                    if (dist[c] + cost < dist[n]) {
                        dist[n] = dist[c] + cost;
                        from[n] = c;
                        if (cost == 0) dq.addFirst(n); else dq.addLast(n);
                    }
                }
            }
            if (goal < 0) break;
            for (int c = goal; c >= 0; c = from[c]) {
                int cx = c % nw, cy = c / nw;
                for (int dy = 0; dy < 2; dy++) {
                    for (int dx = 0; dx < 2; dx++) {
                        int x = Math.min(nw - 1, cx + dx), y = Math.min(nh - 1, cy + dy);
                        if (mk[y][x] == 0) continue;
                        mk[y][x] = 0;
                        if (empty[bottom[y * nw + x] & 0xFF]) fill[y * nw + x] = true;
                        reportCorridor++;
                    }
                }
            }
        }
        // ghi nen dat vao cac lop
        for (String n : BYTE_GRIDS) {
            byte[] a = (byte[]) get(o, n);
            if (a == null || a.length != nw * nh) continue;
            byte[] src = a.clone();
            boolean isBottom = n.equals("bottomCanvasData");
            boolean isTrans = n.equals("transformData1") || n.equals("resourceTransformData");
            for (int i = 0; i < nw * nh; i++) {
                if (!fill[i]) continue;
                int t = fillWith[i];
                if (isBottom) a[i] = (byte) t;
                else if (isTrans) a[i] = 0;
                else if (sample[t] >= 0) a[i] = src[sample[t]];
            }
        }
        // ra soat ket qua
        boolean[] seen = flood(mk, nw, nh, start);
        int badNew = 0;
        for (int y = 0; y < nh; y++) {
            for (int x = 0; x < nw; x++) {
                if ((x >= w || y >= h) && !seen[y * nw + x]) badNew++;
            }
        }
        int[] rest = largestUnreached(mk, nw, nh, seen);
        for (boolean f : fill) if (f) reportFilled++;
        reportMaps++;
        if (badNew > 0) reportBadNew++;
        if (rest != null && rest.length >= MIN_REGION) reportBadRegion++;
    }

    private static boolean[] flood(byte[][] mk, int nw, int nh, int start) {
        boolean[] seen = new boolean[nw * nh];
        if (mk[start / nw][start % nw] != 0) return seen;
        int[] q = new int[nw * nh];
        int qh = 0, qt = 0;
        q[qt++] = start;
        seen[start] = true;
        while (qh < qt) {
            int c = q[qh++];
            int cx = c % nw, cy = c / nw;
            int[] nb = { cx > 0 ? c - 1 : -1, cx < nw - 1 ? c + 1 : -1, cy > 0 ? c - nw : -1, cy < nh - 1 ? c + nw : -1 };
            for (int n : nb) {
                if (n < 0 || seen[n] || mk[n / nw][n % nw] != 0) continue;
                seen[n] = true;
                q[qt++] = n;
            }
        }
        return seen;
    }

    /** Vung di duoc lon nhat chua nam trong 'seen' (null neu khong con). */
    private static int[] largestUnreached(byte[][] mk, int nw, int nh, boolean[] seen) {
        boolean[] done = seen.clone();
        int[] best = null;
        for (int i = 0; i < nw * nh; i++) {
            if (done[i] || mk[i / nw][i % nw] != 0) continue;
            boolean[] r = flood(mk, nw, nh, i);
            int n = 0;
            for (int k = 0; k < r.length; k++) if (r[k]) n++;
            int[] cells = new int[n];
            int j = 0;
            for (int k = 0; k < r.length; k++) {
                if (r[k]) {
                    cells[j++] = k;
                    done[k] = true;
                }
            }
            if (best == null || n > best.length) best = cells;
        }
        return best;
    }

    // ---- ma lat/xoay cua o nen (hang so Sprite.TRANS_*): ma = Xoay90^k * Guong^m ----
    private static final int[] CODE_K = { 0, 2, 0, 2, 3, 1, 3, 1 };
    private static final int[] CODE_M = { 0, 1, 1, 0, 1, 0, 0, 1 };

    static int[] matOf(int code) {
        int[] r = { 1, 0, 0, 1 };   // a b c d (hang truoc)
        if (CODE_M[code & 7] == 1) r = mul(new int[] { -1, 0, 0, 1 }, r);
        for (int i = 0; i < CODE_K[code & 7]; i++) r = mul(new int[] { 0, -1, 1, 0 }, r);
        return r;
    }

    private static int[] mul(int[] a, int[] b) {
        return new int[] { a[0] * b[0] + a[1] * b[2], a[0] * b[1] + a[1] * b[3], a[2] * b[0] + a[3] * b[2], a[2] * b[1] + a[3] * b[3] };
    }

    /** Lat ngang (fx) va/hoac lat doc (fy) anh o da ve voi ma lat/xoay t. */
    static int flipCode(int t, boolean fx, boolean fy) {
        if (!fx && !fy) return t;
        int[] m = matOf(t & 7);
        if (fx) m = mul(new int[] { -1, 0, 0, 1 }, m);
        if (fy) m = mul(new int[] { 1, 0, 0, -1 }, m);
        for (int c = 0; c < 8; c++) if (java.util.Arrays.equals(matOf(c), m)) return (t & ~7) | c;
        return t;
    }

    /**
     * Vung moi = ban do cu LAT guong qua mep phai / mep duoi (o lien tuc voi ban do that, dung dia hinh that):
     * o nen + lat/xoay lat theo, o bi chan (vach/ho den) doi bang o di duoc gan nhat -> toan bo vung moi di duoc.
     * Vat trang tri (decorateObjectList va elementCanvasData dang danh sach x,y,anh) cung duoc lat guong sang vung moi.
     */
    /** Che do "di lai theo anh": conf/mapexpand-prov/<id>.txt cho biet moi o moi lay anh tu o goc nao; o moi chan khi o goc tuong ung chan. Tat: -Dlongtinh.mapexpand.artpass=off. */
    static final boolean ART_PASS = !"off".equalsIgnoreCase(System.getProperty("longtinh.mapexpand.artpass", "on"));

    static int[][] loadProv(int id, int w, int h, int nw, int nh) {
        if (!ART_PASS) return null;
        java.io.File f = new java.io.File("conf/mapexpand-prov/" + id + ".txt");
        if (!f.isFile()) return null;
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(new java.io.FileInputStream(f), "UTF-8"))) {
            String[] hd = r.readLine().trim().split("\\s+");
            if (hd.length < 4 || Integer.parseInt(hd[0]) != nw || Integer.parseInt(hd[1]) != nh || Integer.parseInt(hd[2]) != w || Integer.parseInt(hd[3]) != h) {
                System.out.println("[MapExpand] " + id + ": mapexpand-prov khong khop kich thuoc (" + join(hd) + " != " + nw + " " + nh + " " + w + " " + h + ") -> bo qua");
                return null;
            }
            int[][] pv = new int[nh][nw];
            for (int[] row : pv) java.util.Arrays.fill(row, -1);
            String line;
            int n = 0;
            while ((line = r.readLine()) != null) {
                String[] t = line.trim().split("\\s+");
                if (t.length < 4) continue;
                int x = Integer.parseInt(t[0]), y = Integer.parseInt(t[1]), sx = Integer.parseInt(t[2]), sy = Integer.parseInt(t[3]);
                if (x < 0 || y < 0 || x >= nw || y >= nh || sx < 0 || sy < 0 || sx >= w || sy >= h) continue;
                pv[y][x] = sy * 1000 + sx;
                n++;
            }
            System.out.println("[MapExpand] " + id + ": di lai theo anh (" + n + " o moi)");
            return pv;
        } catch (Exception e) {
            System.out.println("[MapExpand] " + id + ": loi doc mapexpand-prov: " + e);
            return null;
        }
    }

    /** conf/mapexpand-prov/<id>.open: moi dong "x y" la o cua ban do cu duoc mo (tuong bien vo hinh giap vung moi). */
    static int applyOpenList(int id, byte[][] b, int w, int h) {
        java.io.File f = new java.io.File("conf/mapexpand-prov/" + id + ".open");
        if (!f.isFile()) return 0;
        int n = 0;
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(new java.io.FileInputStream(f), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] t = line.trim().split("\\s+");
                if (t.length < 2) continue;
                int x = Integer.parseInt(t[0]), y = Integer.parseInt(t[1]);
                if (x < 0 || y < 0 || x >= w || y >= h) continue;
                b[y][x] = 0;
                n++;
            }
        } catch (Exception e) {
            System.out.println("[MapExpand] " + id + ": loi doc mapexpand-prov .open: " + e);
        }
        return n;
    }

    private static String join(String[] hd) {
        StringBuilder sb = new StringBuilder();
        for (String x : hd) sb.append(x).append(' ');
        return sb.toString().trim();
    }

    private static void apply(Object o, Plan p) throws Exception {
        int w = p.w, h = p.h, nw = p.nw, nh = p.nh;
        byte[][] mark = (byte[][]) get(o, "unpassMarkArray");
        // o di duoc gan nhat trong ban do cu (loang 4 huong)
        int[] near = new int[w * h];
        java.util.Arrays.fill(near, -1);
        int[] q = new int[w * h];
        int qh = 0, qt = 0;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (mark[y][x] == 0) { near[y * w + x] = y * w + x; q[qt++] = y * w + x; }
        if (qt == 0) throw new IllegalStateException("khong co o di duoc");
        int[] dx4 = { 1, -1, 0, 0 }, dy4 = { 0, 0, 1, -1 };
        while (qh < qt) {
            int c = q[qh++];
            int cx = c % w, cy = c / w;
            for (int d = 0; d < 4; d++) {
                int x = cx + dx4[d], y = cy + dy4[d];
                if (x < 0 || y < 0 || x >= w || y >= h || near[y * w + x] >= 0) continue;
                near[y * w + x] = near[c];
                q[qt++] = y * w + x;
            }
        }
        // o bi chan duoc thay bang o nen PHO BIEN NHAT (mat co phang) trong ban kinh 4 o di duoc, khong lay o vien/bong gan nhat
        // (o vien lap lai thanh dai khoi chu nhat toi mau)
        byte[] g0 = (byte[]) get(o, BYTE_GRIDS[0]);
        if (FILL && g0 != null && g0.length == w * h) {
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    if (mark[y][x] == 0) continue;
                    java.util.HashMap<Integer, int[]> cnt = new java.util.HashMap<Integer, int[]>();
                    int bestKey = -1, bestN = 0, bestIdx = -1;
                    for (int yy = Math.max(0, y - 4); yy <= Math.min(h - 1, y + 4); yy++) {
                        for (int xx = Math.max(0, x - 4); xx <= Math.min(w - 1, x + 4); xx++) {
                            if (mark[yy][xx] != 0) continue;
                            int key = g0[yy * w + xx] & 0xFF;
                            int[] e = cnt.get(Integer.valueOf(key));
                            if (e == null) { e = new int[] { 0, yy * w + xx }; cnt.put(Integer.valueOf(key), e); }
                            e[0]++;
                            if (e[0] > bestN) { bestN = e[0]; bestKey = key; bestIdx = e[1]; }
                        }
                    }
                    if (bestIdx >= 0) near[y * w + x] = bestIdx;
                }
            }
        }
        for (int l = 0; l < BYTE_GRIDS.length; l++) {
            byte[] a = (byte[]) get(o, BYTE_GRIDS[l]);
            if (a == null || a.length != w * h) continue;
            byte[] b = new byte[nw * nh];
            boolean isTrans = l == 1 || l == 4;   // transformData1, resourceTransformData
            for (int y = 0; y < nh; y++) {
                for (int x = 0; x < nw; x++) {
                    int ni = y * nw + x;
                    if (x < w && y < h) { b[ni] = a[y * w + x]; continue; }
                    int kx = x / w, ky = y / h;
                    int sx = x < w ? x : (kx % 2 == 0 ? x - kx * w : (kx + 1) * w - 1 - x);
                    int sy = y < h ? y : (ky % 2 == 0 ? y - ky * h : (ky + 1) * h - 1 - y);
                    boolean fx = x >= w && kx % 2 == 1, fy = y >= h && ky % 2 == 1;
                    int si = sy * w + sx;
                    if (FILL && WALK_ALL && mark[sy][sx] != 0 && near[si] >= 0) si = near[si];
                    int v = a[si] & 0xFF;
                    if (isTrans) v = flipCode(v, fx, fy);
                    b[ni] = (byte) v;
                }
            }
            set(o, BYTE_GRIDS[l], b);
        }
        // lop vat can: vung moi di duoc het (tat bang walkall=off: lat guong luon vat can)
        byte[][] b = new byte[nh][nw];
        for (int y = 0; y < nh; y++) {
            for (int x = 0; x < nw; x++) {
                if (x < w && y < h) { b[y][x] = mark[y][x]; continue; }
                if (WALK_ALL) continue;
                int kx = x / w, ky = y / h;
                int sx = x < w ? x : (kx % 2 == 0 ? x - kx * w : (kx + 1) * w - 1 - x);
                int sy = y < h ? y : (ky % 2 == 0 ? y - ky * h : (ky + 1) * h - 1 - y);
                b[y][x] = mark[sy][sx];
            }
        }
        int[][] artProv = loadProv(p.id, w, h, nw, nh);
        if (artProv != null) {
            for (int y = 0; y < nh; y++) {
                for (int x = 0; x < nw; x++) {
                    if (x < w && y < h) continue;
                    int pv = artProv[y][x];
                    if (pv >= 0) b[y][x] = mark[pv / 1000][pv % 1000];
                }
            }
            int blk = 0, tot = 0;
            for (int y = 0; y < nh; y++) for (int x = 0; x < nw; x++) if (x >= w || y >= h) { tot++; if (b[y][x] != 0) blk++; }
            System.out.println("[MapExpand] " + p.id + ": vung moi " + tot + " o, chan theo anh " + blk + " o (" + (100 * blk / Math.max(1, tot)) + "%)");
        }
        // "tuong vo hinh" cot cuoi / hang cuoi cua ban do cu: mo ra (che do theo anh: chi mo cac o ghi trong <id>.open)
        if (artProv != null) {
            int opened = applyOpenList(p.id, b, w, h);
            System.out.println("[MapExpand] " + p.id + ": theo anh, mo " + opened + " o mep cu, khong lap/dao duong");
        } else if (WALK_ALL) {
            if (nw > w) for (int y = 0; y < h; y++) b[y][w - 1] = 0;
            if (nh > h) for (int x = 0; x < w; x++) b[h - 1][x] = 0;
        }
        if (WALK_ALL && artProv == null) openAndConnect(o, p, mark, b);
        set(o, "unpassMarkArray", b);
        if (p.unpassFmt >= 0) set(o, "unpassData", encodeUnpass(b, nw, nh, p.unpassFmt));
        // vat trang tri dang danh sach (x, y, ...). Che do theo anh: KHONG nhan ban (anh vung moi khong phai anh lat guong, vat se nam sai cho)
        String decName = field(o, "decorateObjectList") != null ? "decorateObjectList" : "decoraterList";
        Object dobj = get(o, decName);
        if (artProv == null && dobj instanceof hero.map.detail.OtherObjectData[]) {
            hero.map.detail.OtherObjectData[] cur = (hero.map.detail.OtherObjectData[]) dobj;
            ArrayList<hero.map.detail.OtherObjectData> all = new ArrayList<hero.map.detail.OtherObjectData>();
            for (hero.map.detail.OtherObjectData d : cur) all.add(d);
            java.util.HashMap<String, Integer> decCnt = new java.util.HashMap<String, Integer>();
            for (hero.map.detail.OtherObjectData d : cur) {
                if (d == null) continue;
                String k = d.pngId + "/" + d.animationID;
                Integer c0 = decCnt.get(k);
                decCnt.put(k, Integer.valueOf(c0 == null ? 1 : c0.intValue() + 1));
            }
            for (hero.map.detail.OtherObjectData d : cur) {
                if (d == null) continue;
                int x = d.x, y = d.y;
                if (x < 0 || y < 0 || x >= w || y >= h) continue;
                if (decCnt.get(d.pngId + "/" + d.animationID).intValue() < 3) continue;   // vat doc nhat (cong, truyen tong...) khong nhan ban
                int[][] pos = { { 2 * w - 1 - x, y }, { x, 2 * h - 1 - y }, { 2 * w - 1 - x, 2 * h - 1 - y } };
                for (int[] c : pos) {
                    if (c[0] >= nw || c[1] >= nh || (c[0] < w && c[1] < h) || c[0] > 126 || c[1] > 126) continue;
                    hero.map.detail.OtherObjectData n = new hero.map.detail.OtherObjectData();
                    n.modelID = d.modelID;
                    n.x = (byte) c[0];
                    n.y = (byte) c[1];
                    n.z = d.z;
                    n.movePath = d.movePath;
                    n.animationID = d.animationID;
                    n.pngId = d.pngId;
                    n.decorater = d.decorater;
                    all.add(n);
                }
            }
            if (all.size() > cur.length) set(o, decName, all.toArray(new hero.map.detail.OtherObjectData[0]));
        }
        // vat trang tri dang luoi cu (hiem): giu nguyen. Dang danh sach bo ba (x, y, anh):
        short[] elem = (short[]) get(o, "elementCanvasData");
        if (artProv == null && elem != null && elem.length != w * h && elem.length % 3 == 0 && elem.length > 0) {
            ArrayList<Short> all = new ArrayList<Short>();
            for (short v : elem) all.add(Short.valueOf(v));
            java.util.HashMap<Short, Integer> eCnt = new java.util.HashMap<Short, Integer>();
            for (int i = 0; i + 2 < elem.length; i += 3) {
                Short k = Short.valueOf(elem[i + 2]);
                Integer c0 = eCnt.get(k);
                eCnt.put(k, Integer.valueOf(c0 == null ? 1 : c0.intValue() + 1));
            }
            for (int i = 0; i + 2 < elem.length; i += 3) {
                int x = elem[i], y = elem[i + 1];
                if (x < 0 || y < 0 || x >= w || y >= h) continue;
                if (eCnt.get(Short.valueOf(elem[i + 2])).intValue() < 3) continue;   // vat doc nhat (cong...) khong nhan ban
                int[][] pos = { { 2 * w - 1 - x, y }, { x, 2 * h - 1 - y }, { 2 * w - 1 - x, 2 * h - 1 - y } };
                for (int[] c : pos) {
                    if (c[0] >= nw || c[1] >= nh || (c[0] < w && c[1] < h)) continue;
                    all.add(Short.valueOf((short) c[0]));
                    all.add(Short.valueOf((short) c[1]));
                    all.add(Short.valueOf(elem[i + 2]));
                }
            }
            if (all.size() > elem.length) {
                short[] n = new short[all.size()];
                for (int i = 0; i < n.length; i++) n[i] = all.get(i).shortValue();
                set(o, "elementCanvasData", n);
            }
        }
        if (WALK_ALL && artProv == null) plantTrees(o, p, b);
    }
}
