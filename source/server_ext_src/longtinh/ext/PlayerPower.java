package longtinh.ext;

import hero.player.HeroPlayer;
import hero.player.service.PlayerServiceImpl;
import hero.share.EMagic;
import hero.share.ObjectProperty;
import hero.share.service.ShareServiceImpl;

/**
 * Luc chien + thuoc tinh cua mot nhan vat (de nguoi khac "Kiem tra").
 * Luc chien dung DUNG cong thuc goc cua may chu (ShareServiceImpl.calPlayerPower),
 * cung so voi tab "Luc Chien" o Bang Xep Hang (bang luu khi nhan vat duoc ghi DB).
 */
public final class PlayerPower {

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
            return ShareServiceImpl.getInstance().calPlayerPower(p);
        } catch (Throwable t) {
            return 0;
        }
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
