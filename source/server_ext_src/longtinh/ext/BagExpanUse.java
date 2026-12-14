package longtinh.ext;

import hero.charge.service.ChargeServiceImpl;
import hero.log.service.ServiceType;
import hero.player.HeroPlayer;

/**
 * Mo rong tui bang vat pham "Tui Mo Rong" (id trong service/item.xml bag_expan_id) thay vi tru diem.
 * PatchBag thay loi goi ChargeServiceImpl.reducePoint(...) trong GoodsServiceImpl.upgradeBag bang ham nay
 * (cung tham so, them doi tuong ChargeServiceImpl o dau).
 */
public final class BagExpanUse {
    private BagExpanUse() {}

    public static boolean consume(ChargeServiceImpl c, HeroPlayer p, int point, int goodsId, String name, int num, ServiceType t) {
        return EventCommon.take(p, goodsId, 1);
    }
}
