package longtinh.ext;

import hero.skill.ActiveSkill;
import hero.skill.Skill;
import hero.skill.dict.SkillDict;
import hero.skill.unit.ActiveSkillUnit;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Can bang sat thuong ky nang cua NGUOI CHOI, tinh THEO TI LE chi so (khong cong so co dinh).
 *
 * Cong thuc goc cua server (hero.expressions.service.CEService):
 *  - Danh thuong      = physicsHarm(Cong)
 *  - Ky nang vat ly   = physicsHarm(Cong x he_so_vu_khi + cong_co_dinh)   (chi khi co cam vu khi)
 *  - Ky nang phep     = gia_tri_co_dinh x (capNV + 2 capKN) / (capNV + capKN) + Phep x (thoi_gian_niem + 1) / 3.5
 *  - physicsHarm giam theo Thu cua quai: x (1 - Thu / (Thu + 85 x capQuai + 400)), +-5% moi chenh lech cap.
 *
 * Van de: chi so Phep chi duoc tinh 0.29 - 0.57 lan (ky nang tuc thi chi 0.29), nen do va bua Phep gan nhu
 * khong lam ky nang manh hon; sat thuong co dinh cong them (+800 moi cap) lai qua manh o cap thap va vo nghia
 * o cap cao. Cach sua (chay mot lan luc khoi dong, chi doi gia tri trong bo nho, KHONG ghi de file du lieu):
 *  - ky nang vat ly co he so vu khi > 0: he so = max(goc x skill_phys_boost, skill_phys_floor)
 *                                                  + skill_phys_per_level x cap ky nang
 *  - ky nang phep: gia tri co dinh x skill_magic_boost; phan Phep tinh bang {@link #magicHarm}:
 *        Phep x max((niem + 1) / 3.5, skill_magic_attr + skill_magic_per_level x cap ky nang)
 *    (CEService.magicHarmBySkill / weaponPhysicsAttackBySkill trong longtinh-ext.jar goi sang day, xem tools/PatchCEService.java)
 *  - skill_debug_log N: ghi N dong [SkillDmg] (Cong/Phep, he so, ket qua) vao console.log de kiem tra; 0 = tat.
 *  - hoi chieu x skill_cd_scale (don vi GIAY, toi thieu 1), MP x skill_mp_scale, them muc tieu cho ky nang nhieu muc tieu.
 * Cau hinh trong service\bot.xml. Tat: -Dlongtinh.skillbalance=off.
 */
public final class SkillBalance {

    private SkillBalance() {}

    /** Thuoc tinh them cho ky nang PHAI (co hoc theo nghe). flat*: cong so co dinh moi cap (mac dinh 0, khong khuyen dung). */
    public static int flatPhys = 0, flatMagic = 0, extraTargets = 0;
    public static float cdScale = 1f, mpScale = 1f;
    public static float physPerLevel = 0f;
    /** He so Phep cho ky nang phep; 0 = cong thuc goc. Doc trong magicHarm(), dat truoc khi server mo cong. */
    public static volatile float magicAttr = 0f, magicPerLevel = 0f;

    /**
     * Sat thuong ky nang phep (thay CEService.magicHarmBySkill). Giu nguyen phan gia tri co dinh cua server,
     * chi nang he so cua chi so Phep cho dung ti le voi ky nang vat ly (Cong x he so).
     */
    public static int magicHarm(float baseMagic, int skillValue, float releaseTime, int playerLevel, int skillLevel) {
        int lvSum = playerLevel + skillLevel;
        int fixed = lvSum == 0 ? skillValue : skillValue * (playerLevel + skillLevel * 2) / lvSum;
        float k0 = (releaseTime + 1f) / 3.5f, k = k0;
        if (magicAttr > 0f) k = Math.max(k, magicAttr + magicPerLevel * Math.max(0, skillLevel));
        int r = (int) (fixed + baseMagic * k);
        if (debugLeft > 0) {
            debugLeft--;
            System.out.println("[SkillDmg] phep: cap NV " + playerLevel + ", cap KN " + skillLevel + ", co dinh " + skillValue + " -> " + fixed
                    + ", Phep " + (int) baseMagic + " x " + round2(k) + " = " + (int) (baseMagic * k) + " => " + r
                    + " (cong thuc goc: " + (int) (fixed + baseMagic * k0) + "), truoc khi tru khang phep cua muc tieu");
        }
        return r;
    }

    /** Thay CEService.weaponPhysicsAttackBySkill: Cong x he so vu khi + cong co dinh (giong cong thuc goc), them log. */
    public static int physAttack(int attack, float weaponMult, int flat) {
        int r = (int) (attack * weaponMult + flat);
        if (debugLeft > 0) {
            debugLeft--;
            System.out.println("[SkillDmg] vat ly: Cong " + attack + " x he so " + round2(weaponMult) + " + " + flat + " = " + r
                    + " (danh thuong = " + attack + ", gap " + round2(attack == 0 ? 0f : (float) r / attack) + " lan), truoc khi tru Thu cua muc tieu");
        }
        return r;
    }

    /**
     * Chuan hoa (bot.xml skill_norm_*): {base, perCd, cdCap, aoe, control, slow, lv1}. base <= 0 = tat.
     * Suc manh o cap toi da P = (base + perCd x min(hoi chieu goc, cdCap)) x aoe (neu danh nhom) x control (neu choang/cam/troi)
     *   x slow (neu lam cham); cap k: P x (lv1 + (1 - lv1) x t), t = 0..1 theo cap (ky nang 5 cap bac 2 tinh tu 0.5).
     * Vat ly: he so vu khi = gia tri tren. Phep: co dinh = magic_boost x duong chuan (bac 1: 18..102, bac 2: 19..136) x P / P(4 giay don).
     */
    public static float[] norm = null;

    private static final String SE_FILE = "res/data/effect/static/static_effect.xml";

    /** additionalSEID -> loai khong che (晕厥 choang, 沉默 cam, 定身 troi, 减速 cham) doc tu static_effect.xml. */
    private static Map<Integer, String> loadControlEffects() {
        Map<Integer, String> m = new java.util.HashMap<Integer, String>();
        try {
            java.io.File f = new java.io.File(SE_FILE);
            if (!f.isFile()) f = new java.io.File(System.getProperty("user.dir"), SE_FILE);
            org.w3c.dom.NodeList list = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f)
                    .getElementsByTagName("data");
            for (int i = 0; i < list.getLength(); i++) {
                org.w3c.dom.Element e = (org.w3c.dom.Element) list.item(i);
                String id = text(e, "id"), t = text(e, "specialEffectType");
                if (id != null && t != null) m.put(Integer.valueOf(id.trim()), t.trim());
            }
        } catch (Throwable e) {
            System.out.println("[SkillBalance] khong doc duoc " + SE_FILE + ": " + e);
        }
        return m;
    }

    private static String text(org.w3c.dom.Element e, String tag) {
        org.w3c.dom.NodeList l = e.getElementsByTagName(tag);
        return l.getLength() == 0 ? null : l.item(0).getTextContent();
    }

    private static final java.util.regex.Pattern P_MULT = java.util.regex.Pattern.compile("(\\d+(?:[.,]\\d+)?)(\\s*)([lL]\u1ea7n)");
    private static final java.util.regex.Pattern P_MAGIC = java.util.regex.Pattern.compile("(\\d+)(\\s+(?:\u0111i\u1ec3m\\s+)?[sS]\u00e1t\\s+[tT]h\u01b0\u01a1ng)");
    /** "Gay 0.7 Sat Thuong", "Gay 20% sat thuong" (mo ta khong co chu "lan"). */
    private static final java.util.regex.Pattern P_MULT2 = java.util.regex.Pattern.compile("(\\d+(?:[.,]\\d+)?%?)(?=\\s+[sS]\u00e1t\\s+[tT]h\u01b0\u01a1ng)");
    private static final java.util.regex.Pattern P_CD = java.util.regex.Pattern.compile("(?<=Th\u1eddi gian h\u1ed3i:\\s{0,3})(\\d+)");

    private static String replaceFirst(String s, java.util.regex.Pattern p, String num) {
        if (s == null) return null;
        java.util.regex.Matcher m = p.matcher(s);
        if (!m.find()) return s;
        return s.substring(0, m.start(1)) + num + s.substring(m.end(1));
    }

    /** So dong log [SkillDmg] con lai (bot.xml skill_debug_log); 0 = tat. */
    public static volatile int debugLeft = 0;

    private static String round2(float v) {
        return String.valueOf(Math.round(v * 100f) / 100f);
    }

    public static void apply(float physBoost, float physFloor, float magicBoost) {
        if ("off".equalsIgnoreCase(System.getProperty("longtinh.skillbalance", "on"))) {
            magicAttr = 0f;
            System.out.println("[SkillBalance] tat");
            return;
        }
        boolean normOn = norm != null && norm.length >= 7 && norm[0] > 0f;
        boolean extra = normOn || flatPhys > 0 || flatMagic > 0 || extraTargets > 0 || cdScale < 1f || mpScale < 1f || physPerLevel > 0f;
        if (physBoost <= 1f && physFloor <= 1f && magicBoost <= 1f && !extra) {
            System.out.println("[SkillBalance] he so = 1, giu nguyen du lieu goc");
            return;
        }
        int phys = 0, magic = 0, seen = 0, cls = 0;
        try {
            Field f = SkillDict.class.getDeclaredField("skillTable");
            f.setAccessible(true);
            Object table = f.get(SkillDict.getInstance());
            Collection<?> skills = ((Map<?, ?>) table).values();
            IdentityHashMap<Object, Boolean> done = new IdentityHashMap<Object, Boolean>();
            // ---- chuan bi chuan hoa: hoi chieu goc lon nhat + he so goc lon nhat cua tung ky nang (theo ten) ----
            Map<String, Integer> maxCd = new java.util.HashMap<String, Integer>();
            Map<String, Float> maxMult = new java.util.HashMap<String, Float>();
            Map<Integer, String> ctrlFx = normOn ? loadControlEffects() : new java.util.HashMap<Integer, String>();
            if (normOn) {
                for (Object o : skills) {
                    if (!(o instanceof ActiveSkill)) continue;
                    ActiveSkill as = (ActiveSkill) o;
                    if (!(as.skillUnit instanceof ActiveSkillUnit) || as.learnerVocation == null || as.learnerVocation.length == 0) continue;
                    Integer c = maxCd.get(as.name);
                    if (c == null || as.coolDownTime > c) maxCd.put(as.name, as.coolDownTime);
                    float wm = ((ActiveSkillUnit) as.skillUnit).weaponHarmMult;
                    Float w = maxMult.get(as.name);
                    if (w == null || wm > w) maxMult.put(as.name, wm);
                }
            }
            int normed = 0;
            for (Object o : skills) {
                if (!(o instanceof ActiveSkill)) continue;
                Skill sk = (Skill) o;
                if (!(sk.skillUnit instanceof ActiveSkillUnit)) continue;
                ActiveSkillUnit u = (ActiveSkillUnit) sk.skillUnit;
                if (done.put(u, Boolean.TRUE) != null) continue;
                seen++;
                boolean voc = sk.learnerVocation != null && sk.learnerVocation.length > 0 && sk.level > 0;
                if (normOn && voc && (u.weaponHarmMult > 0f || u.magicHarmHpValue > 0)) {
                    ActiveSkill as = (ActiveSkill) sk;
                    Integer cdBox = maxCd.get(sk.name);
                    float cd = cdBox == null ? as.coolDownTime : cdBox;
                    boolean aoe = u.targetRangeType != null && u.targetRangeType != hero.skill.detail.ETargetRangeType.SINGLE;
                    String fx = ctrlFx.get(u.additionalSEID);
                    Float om = maxMult.get(sk.name);
                    boolean ctrl = "\u6655\u53a5".equals(fx) || "\u6c89\u9ed8".equals(fx) || "\u5b9a\u8eab".equals(fx)
                            || (u.weaponHarmMult > 0f && om != null && om < 1f);
                    boolean slow = !ctrl && "\u51cf\u901f".equals(fx);
                    float pw = (norm[0] + norm[1] * Math.min(cd, norm[2])) * (aoe ? norm[3] : 1f) * (ctrl ? norm[4] : 1f) * (slow ? norm[5] : 1f);
                    int maxLv = Math.max(1, sk.maxLevel);
                    float t = maxLv <= 1 ? 1f : (sk.level - 1) / (float) (maxLv - 1);
                    if (maxLv <= 5 && sk.skillRank >= 2) t = 0.5f + 0.5f * t;
                    float ramp = norm[6] + (1f - norm[6]) * t;
                    String d = sk.description;
                    if (u.weaponHarmMult > 0f) {
                        u.weaponHarmMult = Math.round(pw * ramp * 100f) / 100f;
                        String x = String.valueOf(Math.round(u.weaponHarmMult * 10f) / 10f).replace('.', ',');
                        String d2 = replaceFirst(d, P_MULT, x);
                        d = d2 != null && d2.equals(d) ? replaceFirst(d, P_MULT2, x + " lần") : d2;
                        phys++;
                    }
                    if (u.magicHarmHpValue > 0) {
                        float base = sk.skillRank <= 1 ? 18f + 84f * t : 19f + 117f * t;
                        float ref = norm[0] + norm[1] * Math.min(4f, norm[2]);
                        u.magicHarmHpValue = Math.max(1, Math.round(magicBoost * base * pw / ref));
                        d = replaceFirst(d, P_MAGIC, String.valueOf(u.magicHarmHpValue));
                        magic++;
                    }
                    if (cdScale < 1f && as.coolDownTime > 1) d = replaceFirst(d, P_CD, String.valueOf(Math.max(1, Math.round(as.coolDownTime * cdScale))));
                    sk.description = d;
                    normed++;
                    if (debugLeft > 0 && sk.level == sk.maxLevel) {
                        String txt = d == null ? "" : d.replace("#HH", " | ");
                        System.out.println("[SkillNorm] " + sk.name + " cap " + sk.level + (aoe ? " NHOM" : " DON") + (ctrl ? " khong che" : slow ? " lam cham" : "")
                                + ", hoi chieu goc " + (int) cd + "s: " + (u.weaponHarmMult > 0f ? "Cong x " + u.weaponHarmMult : "co dinh " + u.magicHarmHpValue)
                                + " || " + txt);
                    }
                } else if (u.weaponHarmMult > 0f) {
                    float m = Math.max(u.weaponHarmMult * physBoost, physFloor);
                    if (m != u.weaponHarmMult) {
                        u.weaponHarmMult = m;
                        phys++;
                    }
                }
                if (!(normOn && voc) && u.magicHarmHpValue > 0 && magicBoost > 1f) {
                    u.magicHarmHpValue = Math.round(u.magicHarmHpValue * magicBoost);
                    magic++;
                }
                // ---- thuoc tinh them cho ky nang phai (hoc theo nghe) ----
                boolean vocation = sk.learnerVocation != null && sk.learnerVocation.length > 0 && sk.level > 0;
                if (vocation && extra) {
                    int lv = Math.max(1, sk.level);
                    if (!normOn && physPerLevel > 0f && u.weaponHarmMult > 0f) u.weaponHarmMult += physPerLevel * lv;
                    if (flatPhys > 0 && u.weaponHarmMult > 0f) u.physicsHarmValue += flatPhys * lv;
                    if (flatMagic > 0 && u.magicHarmHpValue > 0) u.magicHarmHpValue += flatMagic * lv;
                    if (extraTargets > 0 && u.rangeTargetNumber > 1) u.rangeTargetNumber = (byte) Math.min(20, u.rangeTargetNumber + extraTargets);
                    if (mpScale < 1f && u.consumeMp > 0) u.consumeMp = Math.max(1, Math.round(u.consumeMp * mpScale));
                    // coolDownTime tinh bang GIAY (server nhan 1000 khi dem gio) -> toi thieu 1 giay
                    if (cdScale < 1f) {
                        ActiveSkill as = (ActiveSkill) sk;
                        if (as.coolDownTime > 1) {
                            as.coolDownTime = Math.max(1, Math.round(as.coolDownTime * cdScale));
                            sk.description = replaceFirst(sk.description, P_CD, String.valueOf(as.coolDownTime));
                        }
                    }
                    cls++;
                }
            }
            if (normOn) System.out.println("[SkillBalance] chuan hoa " + normed + " ky nang: P = (" + norm[0] + " + " + norm[1]
                    + " x hoi chieu, toi da " + norm[2] + "s) x nhom " + norm[3] + " x khong che " + norm[4] + " x lam cham " + norm[5]
                    + "; cap 1 = " + norm[6] + " x cap toi da");
        } catch (Throwable e) {
            System.out.println("[SkillBalance] loi: " + e);
            return;
        }
        boolean patched = magicAttr <= 0f;
        int keepLog = debugLeft;
        debugLeft = 0;   // phep thu duoi day khong ghi log [SkillDmg]
        try {
            // cong thuc goc cho ra 28 (100 / 3.5); ban da va (goi magicHarm) cho ra 100 x magicAttr tro len
            patched = patched || hero.expressions.service.CEService.magicHarmBySkill(100f, 0, 0f, 1, 10) > 31;
        } catch (Throwable ignored) {
        }
        debugLeft = keepLog;
        System.out.println("[SkillBalance] " + phys + " ky nang vat ly (x" + physBoost + ", toi thieu " + physFloor + ", +" + physPerLevel
                + " moi cap), " + magic + " ky nang phep (x" + magicBoost + ", Phep x" + magicAttr + " +" + magicPerLevel + " moi cap"
                + (patched ? "" : " -- CHUA AP: CEService chua va") + ") trong " + seen + " don vi; " + cls
                + " ky nang phai: hoi chieu x" + cdScale + ", MP x" + mpScale + ", +" + extraTargets + " muc tieu"
                + (flatPhys > 0 || flatMagic > 0 ? ", +" + flatPhys + "/" + flatMagic + " sat thuong co dinh moi cap" : "")
                + (debugLeft > 0 ? "; ghi " + debugLeft + " dong [SkillDmg]" : ""));
    }
}
