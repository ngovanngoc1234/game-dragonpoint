package longtinh.ext;

/**
 * Ten tab cua hang NPC cho giap/trang suc. Du lieu goc (armor.xml) dung ten tieng Trung lam khoa
 * (Armor$ArmorType.desc) nen KHONG doi desc; chi doi chu hien tren tab cua hang.
 * Trade.initSellGoodsList duoc va (tools\PatchTrade.java) de goi armorTab thay cho ArmorType.getDesc().
 */
public final class ShopNames {
  private ShopNames() {}

  public static String armorTab(Object armorType) {
    if (!(armorType instanceof Enum)) return "";
    switch (((Enum<?>) armorType).name()) {
      case "BU_JIA": return "Giáp Vải";
      case "QING_JIA": return "Giáp Nhẹ";
      case "ZHONG_JIA": return "Giáp Nặng";
      case "RING": return "Nhẫn";
      case "NECKLACE": return "Hạng Liên";
      case "BRACELETE": return "Đai";
      case "HAOQUANG": return "Hào Quang";
      default: return ((Enum<?>) armorType).name();
    }
  }
}
