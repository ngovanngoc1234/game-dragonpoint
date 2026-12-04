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
 * Can bang sat thuong ky nang cua NGUOI CHOI (khong dung toi quai / thu cung).
 *
 * Nguyen nhan ky nang yeu hon danh thuong:
 *  - Danh thuong = sat thuong vat ly day du cua nhan vat (tang rat manh theo trang bi +12).
 *  - Ky nang vat ly = sat thuong vu khi x he so (1.1 - 3.4) + 1: he so goc thiet ke cho do thuong, nhieu ky nang
 *    dieu khien chi 0.4 - 0.7.
 *  - Ky nang phep = gia tri phep CO DINH (18 -> 130 theo cap ky nang) + chi so phep cua nhan vat, khong tang theo
 *    sat thuong vu khi, nen o cap cao yeu hon danh thuong nhieu lan.
 *
 * Cach sua (chay mot lan luc khoi dong, chi doi gia tri trong bo nho, KHONG ghi de file du lieu):
 *  - ky nang vat ly co he so vu khi > 0:  he so = max(he so goc x skill_phys_boost, skill_phys_floor)
 *  - ky nang phep gay sat thuong:         gia tri phep co dinh x skill_magic_boost
 * Cau hinh trong service\bot.xml: skill_phys_boost, skill_phys_floor, skill_magic_boost
 * (dat 1 / 1 / 1 de tat). Hoac -Dlongtinh.skillbalance=off.
 */
public final class SkillBalance {

    private SkillBalance() {}

    /** Thuoc tinh them cho ky nang PHAI (co hoc theo nghe): cong sat thuong co dinh moi cap, giam hoi chieu / tieu hao, them muc tieu. */
    public static int flatPhys = 0, flatMagic = 0, extraTargets = 0;
    public static float cdScale = 1f, mpScale = 1f;

    public static void apply(float physBoost, float physFloor, float magicBoost) {
        if ("off".equalsIgnoreCase(System.getProperty("longtinh.skillbalance", "on"))) {
            System.out.println("[SkillBalance] tat");
            return;
        }
        boolean extra = flatPhys > 0 || flatMagic > 0 || extraTargets > 0 || cdScale < 1f || mpScale < 1f;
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
            for (Object o : skills) {
                if (!(o instanceof ActiveSkill)) continue;
                Skill sk = (Skill) o;
                if (!(sk.skillUnit instanceof ActiveSkillUnit)) continue;
                ActiveSkillUnit u = (ActiveSkillUnit) sk.skillUnit;
                if (done.put(u, Boolean.TRUE) != null) continue;
                seen++;
                if (u.weaponHarmMult > 0f) {
                    float m = Math.max(u.weaponHarmMult * physBoost, physFloor);
                    if (m != u.weaponHarmMult) {
                        u.weaponHarmMult = m;
                        phys++;
                    }
                }
                if (u.magicHarmHpValue > 0 && magicBoost > 1f) {
                    u.magicHarmHpValue = Math.round(u.magicHarmHpValue * magicBoost);
                    magic++;
                }
                // ---- thuoc tinh them cho ky nang phai (hoc theo nghe) ----
                boolean vocation = sk.learnerVocation != null && sk.learnerVocation.length > 0 && sk.level > 0;
                if (vocation && extra) {
                    int lv = Math.max(1, sk.level);
                    if (flatPhys > 0 && u.weaponHarmMult > 0f) u.physicsHarmValue += flatPhys * lv;
                    if (flatMagic > 0 && u.magicHarmHpValue > 0) u.magicHarmHpValue += flatMagic * lv;
                    if (extraTargets > 0 && u.rangeTargetNumber > 1) u.rangeTargetNumber = (byte) Math.min(20, u.rangeTargetNumber + extraTargets);
                    if (mpScale < 1f && u.consumeMp > 0) u.consumeMp = Math.max(1, Math.round(u.consumeMp * mpScale));
                    if (cdScale < 1f) {
                        if (sk instanceof ActiveSkill) {
                            ActiveSkill as = (ActiveSkill) sk;
                            if (as.coolDownTime > 0) as.coolDownTime = Math.max(100, Math.round(as.coolDownTime * cdScale));
                        }
                    }
                    cls++;
                }
            }
        } catch (Throwable e) {
            System.out.println("[SkillBalance] loi: " + e);
            return;
        }
        System.out.println("[SkillBalance] da can bang " + phys + " ky nang vat ly (x" + physBoost + ", toi thieu " + physFloor
                + ") va " + magic + " ky nang phep (x" + magicBoost + ") trong " + seen + " don vi ky nang; them thuoc tinh cho " + cls
                + " ky nang phai (+" + flatPhys + "/" + flatMagic + " sat thuong moi cap, hoi chieu x" + cdScale + ", MP x" + mpScale + ", +" + extraTargets + " muc tieu)");
    }
}
