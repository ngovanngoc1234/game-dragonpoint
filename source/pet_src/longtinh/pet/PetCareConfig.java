package longtinh.pet;

import org.dom4j.Element;
import yoyo.service.base.AbsConfig;

/** Doc service/petcare.xml (the para). Thieu the nao thi dung gia tri mac dinh. */
public class PetCareConfig extends AbsConfig {
    public boolean enabled = true;
    public long tickMs = 3000;
    /** % chi so cong cho chu moi cap thu (truoc he so giai doan / loai) */
    public float pctPerLevel = 0.2f;
    public int maxLevel = 100;
    /** he so nhan diem kinh nghiem chung */
    public float expRate = 1f;
    /** 1 cap exp cua chu = bao nhieu lan "luong diem 1 cap" cua thu */
    public float ownerExpFactor = 2f;
    /** chu danh trong khoang nay (ms) thi tinh la dang danh nhau */
    public long fightWindowMs = 6000;
    public int feedIntervalSec = 120;
    public int feedDrop = 5;

    @Override
    public void init(Element root) throws Exception {
        Element para = root.element("para");
        if (para == null) return;
        enabled = b(para, "enabled", enabled);
        tickMs = Math.max(1000, (long) f(para, "tickMs", tickMs));
        pctPerLevel = f(para, "pctPerLevel", pctPerLevel);
        maxLevel = (int) f(para, "maxLevel", maxLevel);
        expRate = f(para, "expRate", expRate);
        ownerExpFactor = f(para, "ownerExpFactor", ownerExpFactor);
        fightWindowMs = (long) f(para, "fightWindowMs", fightWindowMs);
        feedIntervalSec = Math.max(10, (int) f(para, "feedIntervalSec", feedIntervalSec));
        feedDrop = Math.max(0, (int) f(para, "feedDrop", feedDrop));
    }

    private static float f(Element e, String n, float d) {
        try { String s = e.elementTextTrim(n); return s == null || s.length() == 0 ? d : Float.parseFloat(s); } catch (Exception x) { return d; }
    }

    private static boolean b(Element e, String n, boolean d) {
        String s = e.elementTextTrim(n);
        return s == null || s.length() == 0 ? d : "true".equalsIgnoreCase(s);
    }
}
