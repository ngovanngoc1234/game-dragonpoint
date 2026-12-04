package base;

import java.util.Enumeration;
import java.util.Hashtable;
import model.ORPMe;
import model.ORole;

/**
 * Lam muot chuyen dong: logic game van chay 10 nhip/giay (khong doi toc do, khong lech dong bo voi may chu),
 * nhung giua hai nhip ve them cac khung hinh trung gian, noi suy vi tri nhan vat / quai / NPC / thu cung va camera
 * tu vi tri nhip truoc toi vi tri nhip hien tai. Ket qua: di lai muot nhu 30-60 khung/giay thay vi giat 10 lan/giay.
 *
 * Cach dung (DCanvas.run):
 *   Smooth.beforeLogic();   truoc khi chay logic -> nho vi tri cu
 *   ... logic ...
 *   Smooth.apply(a);  ve  Smooth.restore();   voi a = 0..256 (phan da troi qua cua nhip 100 ms)
 * Dich chuyen xa (dich chuyen ban do, keo ve) khong noi suy de khong "truot" ngang man hinh.
 * Tat: Smooth.enabled = false hoac LT-Smooth: off trong .jad.
 */
public final class Smooth {

  private Smooth() {}

  public static boolean enabled = true;
  /** true khi dang ve khung hinh trung gian (khong cap nhat hoat anh trong luc ve). */
  public static boolean subFrame = false;
  /** Buoc nhay lon hon muc nay (diem logic) coi nhu dich chuyen tuc thoi: khong noi suy. */
  private static final int MAX_STEP = 48;

  private static final Hashtable prev = new Hashtable();
  private static int camX, camY;
  private static boolean camOk = false;

  // cac doi tuong da bi doi vi tri trong lan apply hien tai (de tra lai)
  private static ORole[] apRole = new ORole[256];
  private static short[] apCurX = new short[256], apCurY = new short[256], apSetX = new short[256], apSetY = new short[256];
  private static int apN = 0;
  private static short camCurX, camCurY, camSetX, camSetY;
  private static boolean camApplied = false;

  public static void configure(String prop) {
    if (prop != null && prop.trim().toLowerCase().equals("off")) enabled = false;
  }

  /** Goi truoc khi chay logic nhip moi: nho vi tri hien tai lam diem xuat phat. */
  public static void beforeLogic() {
    prev.clear();
    camOk = false;
    if (!enabled) return;
    try {
      Param p = Param.getInstance();
      if (p == null) return;
      snap(p.htRolePlayer);
      snap(p.htRoleMonster);
      snap(p.htRoleNPC);
      snap(p.htRolePet);
      snap(p.htAnimal);
      if (ORPMe.ME != null) snapOne(ORPMe.ME);
      camX = p.CAMERAX;
      camY = p.CAMERAY;
      camOk = true;
    } catch (Throwable t) {
      prev.clear();
      camOk = false;
    }
  }

  private static void snap(Hashtable h) {
    if (h == null) return;
    Enumeration e = h.elements();
    while (e.hasMoreElements()) {
      Object o = e.nextElement();
      if (o instanceof ORole) snapOne((ORole) o);
    }
  }

  private static void snapOne(ORole r) {
    prev.put(r, new int[] { r.shtJudgeX, r.shtJudgeY });
  }

  /** Dat vi tri noi suy cho khung hinh sap ve. a = 0..256 (256 = vi tri that). */
  public static void apply(int a) {
    apN = 0;
    camApplied = false;
    if (!enabled || a >= 256 || prev.isEmpty()) return;
    if (a < 0) a = 0;
    try {
      Enumeration e = prev.keys();
      while (e.hasMoreElements()) {
        ORole r = (ORole) e.nextElement();
        int[] p0 = (int[]) prev.get(r);
        int cx = r.shtJudgeX, cy = r.shtJudgeY;
        int dx = cx - p0[0], dy = cy - p0[1];
        if (dx == 0 && dy == 0) continue;
        if (dx > MAX_STEP || dx < -MAX_STEP || dy > MAX_STEP || dy < -MAX_STEP) continue;
        short nx = (short) (p0[0] + dx * a / 256);
        short ny = (short) (p0[1] + dy * a / 256);
        if (apN == apRole.length) grow();
        apRole[apN] = r;
        apCurX[apN] = (short) cx;
        apCurY[apN] = (short) cy;
        apSetX[apN] = nx;
        apSetY[apN] = ny;
        apN++;
        r.shtJudgeX = nx;
        r.shtJudgeY = ny;
      }
      Param p = Param.getInstance();
      if (camOk) {
        int dx = p.CAMERAX - camX, dy = p.CAMERAY - camY;
        if ((dx != 0 || dy != 0) && dx <= MAX_STEP && dx >= -MAX_STEP && dy <= MAX_STEP && dy >= -MAX_STEP) {
          camCurX = p.CAMERAX;
          camCurY = p.CAMERAY;
          camSetX = (short) (camX + dx * a / 256);
          camSetY = (short) (camY + dy * a / 256);
          p.CAMERAX = camSetX;
          p.CAMERAY = camSetY;
          camApplied = true;
        }
      }
    } catch (Throwable t) {
      restore();
    }
  }

  /** Tra lai vi tri that sau khi ve (bo qua neu luong mang da doi vi tri trong luc ve). */
  public static void restore() {
    for (int i = 0; i < apN; i++) {
      ORole r = apRole[i];
      if (r.shtJudgeX == apSetX[i]) r.shtJudgeX = apCurX[i];
      if (r.shtJudgeY == apSetY[i]) r.shtJudgeY = apCurY[i];
      apRole[i] = null;
    }
    apN = 0;
    if (camApplied) {
      Param p = Param.getInstance();
      if (p.CAMERAX == camSetX) p.CAMERAX = camCurX;
      if (p.CAMERAY == camSetY) p.CAMERAY = camCurY;
      camApplied = false;
    }
  }

  private static void grow() {
    int n = apRole.length * 2;
    ORole[] r = new ORole[n];
    System.arraycopy(apRole, 0, r, 0, apN);
    apRole = r;
    apCurX = growS(apCurX, n);
    apCurY = growS(apCurY, n);
    apSetX = growS(apSetX, n);
    apSetY = growS(apSetY, n);
  }

  private static short[] growS(short[] a, int n) {
    short[] b = new short[n];
    System.arraycopy(a, 0, b, 0, a.length);
    return b;
  }
}
