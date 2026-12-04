package longtinh.login;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Kho vat pham cho trang quan tri: doc toan bo res/data/goods (vu khi, phong cu, trang suc, thuoc,
 * nguyen lieu, dac biet, nhiem vu, thu cung), gom them noi dung tui qua, dich cac gia tri tieng Trung.
 * Bo qua mall/ (ma hang shop, khong phai ma vat pham), armor/suite (ma bo trang bi), exchange/legacy/vocation.
 */
final class ItemCatalog {

    static final class Item {
        int id;
        String name = "";
        String category = "";     // khoa nhom (weapon, armor, ...)
        String kind = "";         // loai chi tiet da dich (Kiem, Mu, Thuoc HP ...)
        String rarity = "";       // khoa do hiem (t0..t7) hoac ""
        int level;
        int icon = -1;
        int stack;
        String stats = "";        // tom tat chi so
        String description = "";
        String contents = "";     // noi dung tui qua: "id:sl;id:sl"
        String search = "";       // chu thuong de tim kiem
    }

    /** Thu tu hien thi nhom: khoa, ten. */
    static final String[][] CATEGORIES = {
            {"weapon", "Vũ khí"}, {"armor", "Phòng cụ"}, {"jewelry", "Trang sức"}, {"aura", "Hào quang"},
            {"medicament", "Thuốc"}, {"material", "Nguyên liệu"}, {"special", "Đặc biệt"}, {"gift", "Túi quà"},
            {"task", "Nhiệm vụ"}, {"pet", "Thú cưng"}};

    /** Do hiem: khoa, ten Trung trong du lieu, ten Viet, mau. */
    static final String[][] RARITIES = {
            {"t0", "普通", "Thường", "#cfd6e4"}, {"t1", "优秀", "Tốt", "#5fd38a"}, {"t2", "精良", "Tinh xảo", "#5ea8ff"},
            {"t3", "史诗", "Sử thi", "#b981ff"}, {"t4", "传说", "Truyền thuyết", "#ffa24a"},
            {"t5", "御制", "Ngự chế", "#ff6b6b"}, {"t6", "圣器", "Thánh khí", "#ffd84a"}, {"t7", "将制", "Tướng chế", "#ff6b6b"}};

    private static final Map<String, String> VI = new LinkedHashMap<String, String>();
    static {
        String[] pairs = {
                "重甲", "Giáp nặng", "布甲", "Giáp vải", "轻甲", "Giáp nhẹ", "戒指", "Nhẫn", "项链", "Dây chuyền", "腰带", "Thắt lưng",
                "头部", "Mũ", "胸部", "Áo", "手部", "Găng tay", "脚部", "Giày", "手指", "Nhẫn", "颈部", "Dây chuyền", "腰部", "Thắt lưng",
                "跟随宠物", "Hào quang", "爪部", "Móng", "身躯", "Thân",
                "礼包", "Túi quà", "水晶", "Đá / pha lê", "永久坐骑卡", "Thẻ thú cưỡi vĩnh viễn", "按次坐骑卡", "Thẻ thú cưỡi theo lượt",
                "大补丸", "Đại bổ hoàn", "宠物饲料", "Thức ăn thú cưng", "天书", "Thiên thư", "狩猎经验书", "Sách EXP săn quái",
                "循环任务扩展", "Mở rộng nhiệm vụ vòng", "结婚戒指", "Nhẫn cưới", "离婚证明", "Giấy ly hôn", "世界号角", "Kèn thế giới",
                "传送水晶", "Pha lê dịch chuyển", "洗点符", "Bùa tẩy điểm", "复活石", "Đá hồi sinh", "装备修补剂", "Thuốc sửa trang bị",
                "工会成立卡", "Thẻ lập bang", "宠物复活卷轴", "Quyển hồi sinh thú cưng", "宠物技能书", "Sách kỹ năng thú cưng",
                "鲜花", "Hoa tươi", "巧克力", "Sô-cô-la", "夫妻传送符", "Bùa dịch chuyển phu thê", "背包扩展", "Mở rộng túi đồ",
                "离线挂机经验", "EXP treo máy", "baohoduclo", "Bảo hộ đục lỗ", "ruongxu", "Rương xu", "haoquang", "Hào quang"};
        for (int i = 0; i < pairs.length; i += 2) VI.put(pairs[i], pairs[i + 1]);
    }

    private static final Pattern DATA = Pattern.compile("<data\\s*>(.*?)</data>", Pattern.DOTALL);
    private static final Pattern TAG = Pattern.compile("<(\\w+)>\\s*(.*?)\\s*</\\1>", Pattern.DOTALL);

    private static volatile List<Item> cache;

    private ItemCatalog() { }

    static List<Item> all() throws Exception {
        List<Item> c = cache;
        if (c != null) return c;
        synchronized (ItemCatalog.class) {
            if (cache == null) cache = Collections.unmodifiableList(load());
            return cache;
        }
    }

    static Path goodsRoot() {
        Path root = Paths.get("res", "data", "goods");
        if (!Files.isDirectory(root)) root = Paths.get("server", "res", "data", "goods");
        return root;
    }

    private static List<Item> load() throws Exception {
        Path root = goodsRoot();
        if (!Files.isDirectory(root)) throw new IllegalStateException("Không tìm thấy thư mục dữ liệu vật phẩm (res/data/goods).");
        Path absRoot = root.toAbsolutePath().normalize();
        Map<Integer, Item> items = new TreeMap<Integer, Item>();
        Map<Integer, String> giftContents = new TreeMap<Integer, String>();
        List<Path> files = new ArrayList<Path>();
        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(Files::isRegularFile).filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xml"))
                    .forEach(files::add);
        }
        for (Path file : files) {
            String rel = absRoot.relativize(file.toAbsolutePath().normalize()).toString().replace('\\', '/');
            String top = rel.contains("/") ? rel.substring(0, rel.indexOf('/')) : rel;
            if (rel.startsWith("mall/") || rel.startsWith("armor/suite/") || rel.startsWith("exchange/")
                    || rel.startsWith("legacy/") || rel.startsWith("vocation/")) continue;
            String xml = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            Matcher data = DATA.matcher(xml);
            while (data.find()) {
                Map<String, String> t = tags(data.group(1));
                int id = toInt(t.get("id"), -1);
                if (id <= 0) continue;
                if (rel.startsWith("special/giftBag/")) {
                    giftContents.put(id, giftSpec(t));
                    continue;
                }
                Item it = new Item();
                it.id = id;
                it.name = decode(t.getOrDefault("name", "")).trim();
                if (it.name.isEmpty()) continue;
                it.rarity = rarityKey(t.get("trait"));
                it.level = toInt(first(t, "needLevel", "levelLimit"), 0);
                it.icon = toInt(first(t, "icon", "miniImageID", "iconID"), -1);
                it.stack = toInt(first(t, "stackNums", "stackNumber"), 0);
                it.description = decode(t.getOrDefault("description", "")).replace("#HH", " · ").trim();
                classify(it, top, rel, t);
                items.put(id, it);
            }
        }
        for (Map.Entry<Integer, String> g : giftContents.entrySet()) {
            Item it = items.get(g.getKey());
            if (it == null) continue;
            it.contents = g.getValue();
            it.category = "gift";
            if (it.kind.isEmpty() || "Đặc biệt".equals(it.kind)) it.kind = "Túi quà";
        }
        List<Item> out = new ArrayList<Item>(items.values());
        for (Item it : out) {
            it.search = (it.id + " " + it.name + " " + it.kind + " " + it.description).toLowerCase(Locale.ROOT);
        }
        return out;
    }

    private static void classify(Item it, String top, String rel, Map<String, String> t) {
        String type = vi(t.get("type"));
        String part = vi(t.get("bodyPart"));
        if ("weapon".equals(top)) {
            it.category = "weapon";
            it.kind = type.isEmpty() ? "Vũ khí" : type;
            int min = toInt(t.get("minPhysicsAttack"), 0), max = toInt(t.get("maxPhysicsAttack"), 0);
            int mmin = toInt(t.get("minDamageValue"), 0), mmax = toInt(t.get("maxDamageValue"), 0);
            StringBuilder s = new StringBuilder();
            if (max > 0) s.append("Công ").append(min).append("–").append(max);
            if (mmax > 0) s.append(s.length() > 0 ? " · " : "").append("Phép ").append(mmin).append("–").append(mmax);
            it.stats = join(s.toString(), attrs(t));
        } else if ("armor".equals(top)) {
            if (rel.startsWith("armor/haoquang")) { it.category = "aura"; it.kind = "Hào quang"; }
            else if (rel.startsWith("armor/necklace")) { it.category = "jewelry"; it.kind = part.isEmpty() ? type : part; }
            else { it.category = "armor"; it.kind = part + (type.isEmpty() ? "" : " · " + type); }
            int def = toInt(t.get("defense"), 0);
            it.stats = join(def > 0 ? "Phòng " + def : "", attrs(t));
        } else if ("medicament".equals(top)) {
            it.category = "medicament";
            int hp = toInt(t.get("hp_resume"), 0), mp = toInt(t.get("mp_resume"), 0);
            it.kind = hp > 0 && mp > 0 ? "Thuốc HP + MP" : hp > 0 ? "Thuốc HP" : mp > 0 ? "Thuốc MP" : "Thuốc";
            it.stats = join(hp > 0 ? "+" + hp + " HP" : "", mp > 0 ? "+" + mp + " MP" : "");
        } else if ("material".equals(top)) {
            it.category = "material"; it.kind = "Nguyên liệu";
        } else if ("special".equals(top)) {
            it.category = "special"; it.kind = type.isEmpty() ? "Đặc biệt" : type;
        } else if ("task".equals(top)) {
            it.category = "task"; it.kind = "Vật phẩm nhiệm vụ";
        } else if ("pet_equip".equals(top)) {
            it.category = "pet"; it.kind = "Trang bị thú cưng" + (type.isEmpty() ? "" : " · " + type);
            it.stats = attrs(t);
        } else if ("feed".equals(top)) {
            it.category = "pet"; it.kind = "Thức ăn thú cưng";
        } else {
            it.category = "special"; it.kind = type;
        }
    }

    private static String attrs(Map<String, String> t) {
        String[][] names = {{"strength", "Lực"}, {"agility", "Nhanh"}, {"inte", "Trí"}, {"spirit", "Tinh thần"},
                {"stamina", "Thể lực"}, {"luck", "May mắn"}, {"hp", "HP"}, {"mp", "MP"}};
        StringBuilder s = new StringBuilder();
        int shown = 0;
        for (String[] n : names) {
            int v = toInt(t.get(n[0]), 0);
            if (v == 0) continue;
            if (s.length() > 0) s.append(" · ");
            s.append(n[1]).append(v > 0 ? " +" : " ").append(v);
            if (++shown >= 4) break;
        }
        return s.toString();
    }

    private static String giftSpec(Map<String, String> t) {
        StringBuilder s = new StringBuilder();
        for (int i = 1; i <= 12; i++) {
            int gid = toInt(t.get("goods" + i + "ID"), 0);
            int num = toInt(t.get("goods" + i + "Num"), 0);
            if (gid <= 0 || num <= 0) continue;
            if (s.length() > 0) s.append(';');
            s.append(gid).append(':').append(num);
        }
        return s.toString();
    }

    // ------------------------------------------------------------------ tien ich

    static String rarityName(String key) {
        for (String[] r : RARITIES) if (r[0].equals(key)) return r[2];
        return "";
    }

    static String rarityColor(String key) {
        for (String[] r : RARITIES) if (r[0].equals(key)) return r[3];
        return "#cfd6e4";
    }

    static String categoryName(String key) {
        for (String[] c : CATEGORIES) if (c[0].equals(key)) return c[1];
        return key;
    }

    private static String rarityKey(String trait) {
        if (trait == null) return "";
        String v = trait.trim();
        for (String[] r : RARITIES) if (v.startsWith(r[1])) return r[0];
        return "";
    }

    private static String vi(String raw) {
        if (raw == null) return "";
        String v = decode(raw).trim();
        String mapped = VI.get(v);
        return mapped != null ? mapped : v;
    }

    private static String first(Map<String, String> t, String... keys) {
        for (String k : keys) {
            String v = t.get(k);
            if (v != null && !v.trim().isEmpty()) return v;
        }
        return null;
    }

    private static String join(String a, String b) {
        if (a == null || a.isEmpty()) return b == null ? "" : b;
        if (b == null || b.isEmpty()) return a;
        return a + " · " + b;
    }

    private static Map<String, String> tags(String block) {
        Map<String, String> m = new LinkedHashMap<String, String>();
        Matcher x = TAG.matcher(block);
        while (x.find()) if (!m.containsKey(x.group(1))) m.put(x.group(1), x.group(2));
        return m;
    }

    static int toInt(String s, int def) {
        if (s == null) return def;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return def; }
    }

    private static String decode(String s) {
        return s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&");
    }
}
