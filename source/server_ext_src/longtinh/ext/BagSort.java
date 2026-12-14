package longtinh.ext;

import hero.item.EquipmentInstance;
import hero.item.bag.EquipmentBag;
import hero.item.bag.Inventory;
import hero.item.bag.SingleGoodsBag;
import hero.item.message.ResponseEquipmentBag;
import hero.item.message.ResponseMaterialBag;
import hero.item.message.ResponseMedicamentBag;
import hero.item.message.ResponseSpecialGoodsBag;
import hero.item.service.GoodsDAO;
import hero.player.HeroPlayer;
import java.util.ArrayList;
import java.util.Collections;
import yoyo.core.queue.ResponseMessageQueue;

/**
 * Nut "Sap xep" tui do (APK). PatchBag thay cau "Chuc nang nay tam chua mo" trong nhanh SORT cua
 * OperateEquipmentBag/OperateMedicamentBag/OperateMaterialBag/OperateSpecialGoodsBag bang loi goi vao day:
 * gop chong do cung loai (clearUp cua game), don het o trong ve cuoi, xep theo ma vat pham
 * (trang bi: pham chat cao truoc), ghi lai DB bang ham cua game roi gui lai tui cho may khach.
 */
public final class BagSort {
    private BagSort() {}

    public static String equipment(HeroPlayer p) {
        try {
            EquipmentBag bag = p.getInventory().getEquipmentBag();
            bag.clearUp();
            EquipmentInstance[] list = bag.getEquipmentList();
            synchronized (list) {
                ArrayList<EquipmentInstance> v = new ArrayList<EquipmentInstance>();
                for (EquipmentInstance e : list) if (e != null) v.add(e);
                Collections.sort(v, (a, b) -> {
                    int ta = a.getArchetype().getTrait() == null ? 0 : a.getArchetype().getTrait().ordinal();
                    int tb = b.getArchetype().getTrait() == null ? 0 : b.getArchetype().getTrait().ordinal();
                    if (ta != tb) return tb - ta;
                    return Integer.compare(a.getArchetype().getID(), b.getArchetype().getID());
                });
                for (int i = 0; i < list.length; i++) list[i] = i < v.size() ? v.get(i) : null;
            }
            GoodsDAO.clearUpEquipmentList(list);
            ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), new ResponseEquipmentBag(bag, p));
            return "Đã sắp xếp túi trang bị";
        } catch (Throwable t) {
            t.printStackTrace();
            return "Chưa sắp xếp được, vui lòng thử lại";
        }
    }

    public static String medicament(HeroPlayer p) {
        try {
            SingleGoodsBag bag = p.getInventory().getMedicamentBag();
            sortSingle(p, bag, (byte) 1);
            ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), new ResponseMedicamentBag(bag, p.getShortcutKeyList()));
            return "Đã sắp xếp túi thuốc";
        } catch (Throwable t) {
            t.printStackTrace();
            return "Chưa sắp xếp được, vui lòng thử lại";
        }
    }

    public static String material(HeroPlayer p) {
        try {
            SingleGoodsBag bag = p.getInventory().getMaterialBag();
            sortSingle(p, bag, (byte) 2);
            ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), new ResponseMaterialBag(bag));
            return "Đã sắp xếp túi nguyên liệu";
        } catch (Throwable t) {
            t.printStackTrace();
            return "Chưa sắp xếp được, vui lòng thử lại";
        }
    }

    public static String special(HeroPlayer p) {
        try {
            SingleGoodsBag bag = p.getInventory().getSpecialGoodsBag();
            // Dai bo hoan / the thu nuoi luu theo vi tri o: doi cho se lech du lieu -> khong xep tui nay
            if ((bag.tonicList != null && !bag.tonicList.isEmpty()) || (bag.petPerCardList != null && !bag.petPerCardList.isEmpty())) {
                return "Túi có vật phẩm đang tích lũy, tạm chưa sắp xếp được";
            }
            sortSingle(p, bag, (byte) 4);
            ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), new ResponseSpecialGoodsBag(bag, p.getShortcutKeyList()));
            return "Đã sắp xếp túi";
        } catch (Throwable t) {
            t.printStackTrace();
            return "Chưa sắp xếp được, vui lòng thử lại";
        }
    }

    private static void sortSingle(HeroPlayer p, SingleGoodsBag bag, byte goodsType) {
        bag.clearUp();
        int[][] items = bag.getAllItem();
        synchronized (items) {
            ArrayList<int[]> v = new ArrayList<int[]>();
            for (int[] it : items) if (it != null && it[0] != 0) v.add(new int[] {it[0], it[1]});
            Collections.sort(v, (a, b) -> Integer.compare(a[0], b[0]));
            for (int i = 0; i < items.length; i++) {
                if (items[i] == null) continue;
                items[i][0] = i < v.size() ? v.get(i)[0] : 0;
                items[i][1] = i < v.size() ? v.get(i)[1] : 0;
            }
        }
        GoodsDAO.clearUpSingleGoodsPackage(p.getUserID(), bag, goodsType);
    }
}
