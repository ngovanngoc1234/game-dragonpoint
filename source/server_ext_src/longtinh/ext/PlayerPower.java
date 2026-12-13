package longtinh.ext;

import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;
import hero.share.EMagic;
import hero.share.ObjectProperty;

/**
 * Luc chien + thuoc tinh cua mot nhan vat (de nguoi khac "Kiem tra").
 * Luc chien: xem calc(). Cung so voi tab "Luc Chien" o Bang Xep Hang (cot power_value, ghi khi luu nhan vat).
 */
public final class PlayerPower {

    /** He so nhan chung cho luc chien (Rubi 2026-12-13: nhan vat manh tam vai trieu). */
    public static final double SCALE = 10.0;

    private PlayerPower() {}

    /** objectId = 0: chinh minh; khac 0: id doi tuong tren cung ban do (giong goi xem trang bi 7441). */
    public static HeroPlayer find(HeroPlayer me, int objectId) {
        if (objectId == 0 || objectId == me.getID()) return me;
        HeroPlayer o = null;
        try { o = me.where().getPlayer(objectId); } catch (Throwable ignore) {}
        return o != null && o.isEnable() ? o : null;
    }

    public static HeroPlayer findByUserId(int userId) {
        HeroPlayer o = null;
        try { o = PlayerServiceImpl.getInstance().getPlayerByUserID(userId); } catch (Throwable ignore) {}
        return o != null && o.isEnable() ? o : null;
    }

    public static HeroPlayer findByName(String name) {
        if (name == null || name.length() == 0) return null;
        HeroPlayer o = null;
        try { o = PlayerServiceImpl.getInstance().getPlayerByName(name); } catch (Throwable ignore) {}
        return o != null && o.isEnable() ? o : null;
    }

    public static int power(HeroPlayer p) {
        try {
            return calc(p);
        } catch (Throwable t) {
            return 0;
        }
    }

    /**
     * LUC CHIEN (kieu cac game MMO: tong co trong so cua moi chi so that, gom ca do dang mac).
     * ShareServiceImpl.calPlayerPower cua may chu duoc va (source/tools/PatchSharePower.java) de goi ham nay,
     * nen cot player.power_value va Bang Xep Hang "Luc Chien" dung cung con so.
     * Trong so nghieng ve chi so do trang bi mang lai (cong, thu, bao kich) hon la cap/HP,
     * de nhan vat do tot cach xa nhan vat/bot do thuong:
     *   cap x 50 + chuyen sinh x 20 000
     *   HP x 1 + MP x 0.5
     *   cong vat ly trung binh x 50 + cong phep x 50 + phong ngu x 30
     *   (suc + nhanh + the luc + tri + tinh than) x 10 + may man x 20
     *   (bao kich vat ly % + bao kich phep %) x 800 + (chinh xac vat ly % + chinh xac phep %) x 150 + ne tranh % x 800
     *   tong 5 khang phep x 5
     * Tat ca nhan them SCALE (10). Nhan vat cap 100 do tot: khoang vai trieu; cap 1: vai chuc nghin.
     */
    public static int calc(HeroPlayer p) {
        ObjectProperty a = p.getActualProperty();
        double v = 0;
        v += p.getLevel() * 50.0;
        try { v += p.getReincarnated() * 20000.0; } catch (Throwable ignore) {}
        v += a.getHpMax() * 1.0 + a.getMpMax() * 0.5;
        v += (a.getMinPhysicsAttack() + a.getMaxPhysicsAttack()) / 2.0 * 50.0;
        v += magicAttack(a) * 50.0;
        v += a.getDefense() * 30.0;
        v += (a.getStrength() + a.getAgility() + a.getStamina() + a.getInte() + a.getSpirit()) * 10.0;
        v += a.getLucky() * 20.0;
        v += (pct(a.getPhysicsDeathblowOdds()) + pct(a.getMagicDeathblowOdds())) * 800.0;
        v += (pct(a.getPhysicsHitOdds()) + pct(a.getMagicHitOdds())) * 150.0;
        v += pct(a.getPhysicsDuckOdds()) * 800.0;
        int res = 0;
        EMagic[] five = {EMagic.UMBRA, EMagic.SANCTITY, EMagic.FIRE, EMagic.WATER, EMagic.SOIL};
        for (int i = 0; i < five.length; i++) res += a.getMagicFastnessList().getEMagicFastnessValue(five[i]);
        v += res * 5.0;
        v *= SCALE;
        if (v < 0) v = 0;
        return v > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) Math.round(v);
    }

    /** Ti le may chu luu dang % (vd 12.5); chan tran so lieu bat thuong. */
    private static double pct(float f) {
        if (Float.isNaN(f) || f < 0) return 0;
        return Math.min(f, 100f);
    }

    private static int magicAttack(ObjectProperty a) {
        int m = 0;
        EMagic[] five = {EMagic.FIRE, EMagic.SANCTITY, EMagic.SOIL, EMagic.UMBRA, EMagic.WATER};
        for (int i = 0; i < five.length; i++) m += (int) a.getBaseMagicHarmList().getEMagicHarmValue(five[i]);
        return m / 5 + (int) a.getBaseMagicHarmList().getEMagicHarmValue(EMagic.ALL);
    }

    /** Cac dong thuoc tinh (khong co dong Luc chien: client tu ve dong do cho noi bat). */
    public static String statsText(HeroPlayer p) {
        ObjectProperty a = p.getActualProperty();
        StringBuffer sb = new StringBuffer();
        sb.append("HP tối đa：").append(a.getHpMax()).append('\n');
        sb.append("MP tối đa：").append(a.getMpMax()).append('\n');
        sb.append("Sức：").append(a.getStrength()).append('\n');
        sb.append("Nhanh：").append(a.getAgility()).append('\n');
        sb.append("Thể lực：").append(a.getStamina()).append('\n');
        sb.append("Trí：").append(a.getInte()).append('\n');
        sb.append("Tinh thần：").append(a.getSpirit()).append('\n');
        sb.append("May mắn：").append(a.getLucky()).append('\n');
        sb.append("Tấn công vật lý：").append(a.getMinPhysicsAttack()).append('-').append(a.getMaxPhysicsAttack()).append('\n');
        sb.append("Công kích phép thuật：").append(magicAttack(a)).append('\n');
        sb.append("Phòng ngự vật lý：").append(a.getDefense()).append('\n');
        sb.append("Bạo kích vật lý：").append(a.getPhysicsDeathblowOdds()).append("%\n");
        sb.append("Bạo kích phép：").append(a.getMagicDeathblowOdds()).append("%\n");
        sb.append("Chính xác vật lý：").append(a.getPhysicsHitOdds()).append("%\n");
        sb.append("Chính xác phép：").append(a.getMagicHitOdds()).append("%\n");
        sb.append("Né tránh vật lý：").append(a.getPhysicsDuckOdds()).append("%\n");
        sb.append("Kháng Ám/Thánh/Hỏa/Thủy/Thổ：")
          .append(a.getMagicFastnessList().getEMagicFastnessValue(EMagic.UMBRA)).append('/')
          .append(a.getMagicFastnessList().getEMagicFastnessValue(EMagic.SANCTITY)).append('/')
          .append(a.getMagicFastnessList().getEMagicFastnessValue(EMagic.FIRE)).append('/')
          .append(a.getMagicFastnessList().getEMagicFastnessValue(EMagic.WATER)).append('/')
          .append(a.getMagicFastnessList().getEMagicFastnessValue(EMagic.SOIL)).append('\n');
        return sb.toString();
    }
}
