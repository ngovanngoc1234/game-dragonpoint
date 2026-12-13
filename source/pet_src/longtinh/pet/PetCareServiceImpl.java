package longtinh.pet;

import hero.pet.Pet;
import hero.pet.message.ResponseFeedStatusChange;
import hero.pet.message.ResponsePetUpgrade;
import hero.pet.service.PetServiceImpl;
import hero.player.HeroPlayer;
import hero.player.message.RefreshRoleProperty;
import hero.player.service.PlayerServiceImpl;
import hero.share.ObjectProperty;
import hero.share.message.Warning;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import yoyo.core.queue.ResponseMessageQueue;
import yoyo.service.base.AbsServiceAdaptor;

/**
 * Tran Thu (thu cung) - phan logic them, chay doc lap trong longtinh-pet.jar (dang ky o conf/loadorder.xml).
 *
 * Moi nhip (mac dinh 3 giay), voi moi nguoi choi dang online co thu dang xuat chien (khong phai trung, chua chet):
 *
 * 1) Kinh nghiem / cap thu:
 *    - Danh nhau: chu vua danh trong 6 giay  -> +1 diem (thu an thit truong thanh: x1.5)
 *    - Chu nhan exp: phan exp chu vua nhan / exp chu can len cap, nhan (2L+3) * 2  (L = cap thu)
 *    - Do no: no (>=150) x1, doi (50-149) x0.5, qua doi (<50) khong nhan.
 *    - Moi diem = 1 lan PetServiceImpl.petUpgrade (loi game tu tinh: cap L can 2L+3 diem, tu cong chi so thu, tu luu DB).
 *    - Cap thu khong vuot qua cap chu va cap toi da (maxLevel).
 *
 * 2) Cong chi so cho chu (theo cap va giai doan):
 *    phan tram = cap thu * pctPerLevel * he so giai doan (non 1.0, truong thanh 1.5)
 *    - thu an thit: cong cong vat ly x2, mau x1;  thu an co: cong mau va phong thu x2, cong x1
 *    - nhan he so do no (no 1, doi 0.5, qua doi 0).
 *    Cach cong: nho chi so goc luc cong; neu game tinh lai chi so (doi do, len cap...) thi gia tri khac gia tri da cong
 *    -> lay lai goc moi va cong lai; thu nghi / doi het -> tra lai chi so goc.
 *
 * 3) Thu tu danh cung chu va tu nhat do: o client (ORPMe.doAttack gui PetPhysicsAttack, petCheckBox nhat ruong).
 *
 * 4) Do doi: moi feedIntervalSec giay thu dang xuat chien mat feedDrop (an thit dang danh mat x1.5).
 *    Xuong 100: canh bao doi. Ve 0: tu thu hoi thu. Cho an bang Thuc An o tui (loi game) de hoi lai.
 */
public class PetCareServiceImpl extends AbsServiceAdaptor<PetCareConfig> {

    private static PetCareServiceImpl instance;

    private PetCareServiceImpl() { config = new PetCareConfig(); }

    public static PetCareServiceImpl getInstance() {
        if (instance == null) instance = new PetCareServiceImpl();
        return instance;
    }

    /** trang thai cua moi nguoi choi */
    static final class Owner {
        int level, exp, need;          // anh chup exp lan truoc
        boolean bonusOn;
        int baseHp, baseMinAtk, baseMaxAtk, baseDef;       // chi so goc khi cong
        int appHp, appMinAtk, appMaxAtk, appDef;           // gia tri sau khi cong
        int bonusKey;                  // de biet muc cong co doi khong
    }

    private final Map<Integer, Owner> owners = new ConcurrentHashMap<Integer, Owner>();
    /** diem kinh nghiem le (chua du 1 lan petUpgrade) theo id thu */
    private final Map<Integer, Float> carry = new ConcurrentHashMap<Integer, Float>();
    /** lan tru do no gan nhat theo id thu */
    private final Map<Integer, Long> lastFeedDrop = new ConcurrentHashMap<Integer, Long>();
    private volatile boolean started;

    @Override
    protected void start() {
        if (started) return;
        started = true;
        if (!config.enabled) {
            System.out.println("[TranThu] tat (petcare.xml enabled=false)");
            return;
        }
        System.out.println("[TranThu] bat: nhip " + config.tickMs + "ms, cong " + config.pctPerLevel + "%/cap, doi -" + config.feedDrop + "/" + config.feedIntervalSec + "s");
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        Thread.sleep(config.tickMs);
                        tick();
                    } catch (InterruptedException e) {
                        return;
                    } catch (Throwable e) {
                        System.out.println("[TranThu] loi: " + e);
                        e.printStackTrace();
                    }
                }
            }
        }, "LongTinh-PetCare");
        t.setDaemon(true);
        t.start();
    }

    private void tick() {
        Object[] list = PlayerServiceImpl.getInstance().getPlayerList().toArray();
        long now = System.currentTimeMillis();
        HashMap<Integer, Boolean> seen = new HashMap<Integer, Boolean>();
        for (Object o : list) {
            HeroPlayer p = (HeroPlayer) o;
            if (p == null || !p.isEnable() || isBot(p.getUserID())) continue;
            int uid = p.getUserID();
            seen.put(uid, Boolean.TRUE);
            Owner ow = owners.get(uid);
            if (ow == null) {
                ow = new Owner();
                ow.level = p.getLevel(); ow.exp = p.getExp(); ow.need = Math.max(1, p.getUpgradeNeedExp());
                owners.put(uid, ow);
            }
            float ownerFrac = ownerExpFraction(p, ow);
            Pet pet = shownPet(uid);
            if (pet == null || p.isDead()) {
                applyBonus(p, ow, 0, 0, 0);
                continue;
            }
            float feedMul = feedMul(pet.feeding);
            boolean carn = pet.pk != null && pet.pk.getType() == Pet.PET_TYPE_CARNIVORE;
            boolean adult = pet.pk != null && pet.pk.getStage() == Pet.PET_STAGE_ADULT;
            boolean fighting = now - p.lastAttackTime < config.fightWindowMs;

            // 1) kinh nghiem
            if (feedMul > 0) {
                float pts = 0;
                if (fighting) pts += (carn && adult) ? 1.5f : 1f;
                pts += ownerFrac * (2 * pet.level + 3) * config.ownerExpFactor;
                pts *= feedMul * config.expRate;
                if (pts > 0) addPoints(p, pet, pts);
            }

            // 4) do doi
            Long last = lastFeedDrop.get(pet.id);
            if (last == null) {
                lastFeedDrop.put(pet.id, now);
            } else if (now - last >= config.feedIntervalSec * 1000L) {
                lastFeedDrop.put(pet.id, now);
                int drop = config.feedDrop;
                if (carn && fighting) drop = drop * 3 / 2;
                int before = pet.feeding;
                pet.feeding = Math.max(0, pet.feeding - drop);
                PetServiceImpl.getInstance().updatePet(uid, pet);
                send(p, new ResponseFeedStatusChange(uid, pet));
                if (before > 100 && pet.feeding <= 100) {
                    warn(p, "Trân thú " + pet.name + " đang đói, hãy cho ăn để giữ chỉ số cộng thêm.");
                }
                if (pet.feeding <= 0) {
                    applyBonus(p, ow, 0, 0, 0);
                    PetServiceImpl.getInstance().hidePet(p, pet.id);
                    warn(p, "Trân thú " + pet.name + " đói quá nên đã tự về túi. Cho ăn rồi xuất chiến lại nhé.");
                    continue;
                }
                feedMul = feedMul(pet.feeding);
            }

            // 2) cong chi so cho chu
            float pct = pet.level * config.pctPerLevel * (adult ? 1.5f : 1f) * feedMul / 100f;
            float atkPct = pct * (carn ? 2f : 1f);
            float hpPct = pct * (carn ? 1f : 2f);
            float defPct = carn ? pct : pct * 2f;
            applyBonus(p, ow, atkPct, hpPct, defPct);
        }
        // don nguoi da thoat
        for (Iterator<Integer> it = owners.keySet().iterator(); it.hasNext();) {
            if (!seen.containsKey(it.next())) it.remove();
        }
    }

    /** phan exp chu vua nhan tinh tren exp can len cap (0 neu khong doi / len cap toi da) */
    private static float ownerExpFraction(HeroPlayer p, Owner ow) {
        int lv = p.getLevel(), exp = p.getExp(), need = Math.max(1, p.getUpgradeNeedExp());
        float f = 0;
        if (lv == ow.level) {
            if (exp > ow.exp) f = (exp - ow.exp) / (float) need;
        } else if (lv > ow.level) {
            f = Math.max(0, ow.need - ow.exp) / (float) ow.need + exp / (float) need + (lv - ow.level - 1);
        }
        ow.level = lv; ow.exp = exp; ow.need = need;
        return Math.min(f, 5f);
    }

    private void addPoints(HeroPlayer p, Pet pet, float pts) {
        int cap = Math.min(config.maxLevel, p.getLevel());
        if (pet.level >= cap) { carry.remove(pet.id); return; }
        Float c = carry.get(pet.id);
        float total = (c == null ? 0 : c) + pts;
        int whole = (int) total;
        carry.put(pet.id, total - whole);
        if (whole <= 0) return;
        int oldLevel = pet.level;
        whole = Math.min(whole, 200);
        for (int i = 0; i < whole && pet.level < cap; i++) {
            PetServiceImpl.getInstance().petUpgrade(p.getUserID(), pet);
        }
        if (pet.level > oldLevel) {
            send(p, new ResponsePetUpgrade(pet));
            warn(p, "Trân thú " + pet.name + " lên cấp " + pet.level + "!");
        }
    }

    /** cong (hoac go) chi so cho chu. atk/hp/def la ti le (0.1 = 10%). */
    private void applyBonus(HeroPlayer p, Owner ow, float atk, float hp, float def) {
        ObjectProperty a = p.getActualProperty();
        int key = Math.round(atk * 10000) * 31 + Math.round(hp * 10000) * 7 + Math.round(def * 10000);
        boolean want = atk > 0 || hp > 0 || def > 0;
        boolean intact = ow.bonusOn && a.getHpMax() == ow.appHp && a.getMaxPhysicsAttack() == ow.appMaxAtk
                && a.getMinPhysicsAttack() == ow.appMinAtk && a.getDefense() == ow.appDef;
        if (!want) {
            if (ow.bonusOn) {
                if (intact) {   // tra lai chi so goc
                    a.setHpMax(ow.baseHp); a.setMinPhysicsAttack(ow.baseMinAtk); a.setMaxPhysicsAttack(ow.baseMaxAtk); a.setDefense(ow.baseDef);
                    if (p.getHp() > ow.baseHp) p.setHp(ow.baseHp);
                    send(p, new RefreshRoleProperty(p));
                }
                ow.bonusOn = false;
            }
            return;
        }
        if (intact && key == ow.bonusKey) return;          // da cong dung muc
        if (!intact) {                                       // lan dau hoac game da tinh lai chi so: lay goc moi
            ow.baseHp = a.getHpMax(); ow.baseMinAtk = a.getMinPhysicsAttack(); ow.baseMaxAtk = a.getMaxPhysicsAttack(); ow.baseDef = a.getDefense();
        }
        ow.appHp = Math.round(ow.baseHp * (1 + hp));
        ow.appMinAtk = Math.round(ow.baseMinAtk * (1 + atk));
        ow.appMaxAtk = Math.round(ow.baseMaxAtk * (1 + atk));
        ow.appDef = Math.round(ow.baseDef * (1 + def));
        a.setHpMax(ow.appHp); a.setMinPhysicsAttack(ow.appMinAtk); a.setMaxPhysicsAttack(ow.appMaxAtk); a.setDefense(ow.appDef);
        if (p.getHp() > ow.appHp) p.setHp(ow.appHp);
        ow.bonusOn = true;
        ow.bonusKey = key;
        send(p, new RefreshRoleProperty(p));
    }

    private static float feedMul(int feeding) {
        if (feeding >= Pet.FEEDING_YELLOW_HALF) return 1f;
        if (feeding >= Pet.FEEDING_RED_HALF) return 0.5f;
        return 0f;
    }

    private static Pet shownPet(int uid) {
        HashMap<Integer, Pet> m = PetServiceImpl.getInstance().getViewPetList(uid);
        if (m == null) return null;
        for (Pet pet : m.values()) {
            if (pet != null && !pet.isEgg() && !pet.isDied()) return pet;
        }
        return null;
    }

    private static boolean isBot(int uid) {
        try {
            return longtinh.ext.BotServiceImpl.isBot(uid);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void send(HeroPlayer p, yoyo.core.packet.AbsResponseMessage m) {
        ResponseMessageQueue.getInstance().put(p.getMsgQueueIndex(), m);
    }

    private static void warn(HeroPlayer p, String s) {
        send(p, new Warning(s));
    }

    /** cho trang thai / kiem tra: chuoi mo ta thu dang xuat chien cua nguoi choi */
    public static String describe(int uid) {
        Pet pet = shownPet(uid);
        if (pet == null) return "khong co tran thu xuat chien";
        return pet.name + " cap " + pet.level + ", no " + pet.feeding + ", giai doan " + (pet.pk == null ? -1 : pet.pk.getStage());
    }
}
