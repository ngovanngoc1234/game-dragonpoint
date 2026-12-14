package face;

import base.DCanvas;
import java.io.DataInputStream;
import java.io.IOException;
import network.NetSend;

/**
 * Luc chien + thuoc tinh nhan vat (may chu Long Tinh, tin 32257 op 40/41/42 -> 32258 kind 6).
 * Luc chien = cong thuc goc cua may chu (cung so voi Bang Xep Hang tab "Luc Chien").
 */
public final class PowerHub {

  public static final String LABEL = "Lực chiến：";

  /** Luc chien cua minh (-1 = chua co). */
  public static int myPower = -1;

  /** Nguoi dang xem o man "Kiem tra" tren ban do (id doi tuong). */
  public static int viewId = 0;
  public static int viewPower = -1;
  public static String viewStats = null;
  public static boolean viewWaiting = false;

  /** Popup "Thong tin nhan vat" (ban be, doi, chat...): ghep chu goc + luc chien. */
  public static String infoBase = null;
  public static int infoPower = -1;
  public static String infoStats = null;
  public static boolean infoWaiting = false;

  private PowerHub() {}

  // ---- luc chien tren HUD: hoi lai khi chi so/do mac doi (toi da 1 lan/2 giay), va 30 giay/lan ----
  public static int hudDelta = 0;
  public static long hudDeltaAt = 0;
  private static long hudSig = Long.MIN_VALUE, hudAskAt = 0, hudCheckAt = 0;

  public static void tickHud() {
    long now = System.currentTimeMillis();
    if (now - hudCheckAt < 1000) return;
    hudCheckAt = now;
    model.ORPMe me = model.ORPMe.ME;
    if (me == null) return;
    java.util.Hashtable eq = base.Param.getInstance().hPackageEquip;
    long sig = ((long) me.intHPMax * 31 + me.intMPMax) * 131 + me.shtLevel * 7 + (eq != null ? eq.size() : 0) + (eq != null ? eq.hashCode() : 0);
    if ((sig != hudSig || now - hudAskAt > 30000) && now - hudAskAt > 2000) {
      hudSig = sig;
      hudAskAt = now;
      requestSelf();
    }
  }

  public static void requestSelf() {
    NetSend.getInstance().sendPowerView((byte) 40, 0, null);
  }

  /** Man "Kiem tra" nguoi choi tren ban do. */
  public static void requestView(int objectId) {
    viewId = objectId;
    viewPower = -1;
    viewStats = null;
    viewWaiting = true;
    NetSend.getInstance().sendPowerView((byte) 40, objectId, null);
  }

  /** Popup "Thong tin nhan vat": type 1 = theo user id, khac = theo ten. */
  public static void requestInfo(byte type, int userId, String name) {
    infoBase = null;
    infoPower = -1;
    infoStats = null;
    infoWaiting = true;
    if (type == 1) {
      NetSend.getInstance().sendPowerView((byte) 42, userId, null);
    } else {
      NetSend.getInstance().sendPowerView((byte) 41, 0, name);
    }
  }

  /** Chu cua popup "Thong tin nhan vat" (tin 1043): giu lai de ghep luc chien. */
  public static String onInfoBase(String text) {
    infoBase = text;
    return composeInfo();
  }

  public static String composeInfo() {
    StringBuffer sb = new StringBuffer();
    if (infoBase != null) sb.append(infoBase);
    if (infoPower >= 0) {
      if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') sb.append('\n');
      sb.append(LABEL).append(fmt(infoPower)).append('\n');
      if (infoStats != null) sb.append(infoStats);
    } else if (infoWaiting) {
      if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') sb.append('\n');
      sb.append(LABEL).append("...\n");
    }
    return sb.toString();
  }

  /** Dong them vao man "Kiem tra" (MenuUI state -6). */
  public static void appendView(StringBuffer sb) {
    if (viewPower >= 0) {
      sb.append(LABEL).append(fmt(viewPower)).append('\n');
      if (viewStats != null) sb.append(viewStats);
    } else if (viewWaiting) {
      sb.append(LABEL).append("...\n");
    }
  }

  public static String myPowerText() {
    return myPower >= 0 ? fmt(myPower) : "...";
  }

  /** 1234567 -> "1.234.567" */
  public static String fmt(long v) {
    String s = String.valueOf(Math.abs(v));
    StringBuffer sb = new StringBuffer();
    int n = s.length();
    for (int i = 0; i < n; ++i) {
      if (i > 0 && (n - i) % 3 == 0) sb.append('.');
      sb.append(s.charAt(i));
    }
    return v < 0 ? "-" + sb.toString() : sb.toString();
  }

  /** Tin 32258 kind 6: int id da hoi, UTF ten, int luc chien (-1 = khong online), UTF thuoc tinh. */
  static void recv(DataInputStream dis) throws IOException {
    int reqId = dis.readInt();
    dis.readUTF();
    int power = dis.readInt();
    String stats = dis.readUTF();
    if (reqId == 0) {
      if (power >= 0) {
        if (myPower >= 0 && power != myPower) {
          hudDelta = power - myPower;
          hudDeltaAt = System.currentTimeMillis();
        }
        myPower = power;
      }
      if (MenuUI.menu != null && MenuUI.getInstance().getState() == -7) {
        MenuUI.getInstance().refreshPower();
      }
    } else if (reqId == -1) {
      infoWaiting = false;
      infoPower = power;
      infoStats = power >= 0 ? stats : null;
      FullInfo fi = FullInfo.getInstance();
      if (fi != null && MenuUI.STRING_SEE_ROLE_BASIC.equals(fi.getTitleName()) && infoBase != null) {
        fi.setFullRectMenu(composeInfo());
      }
      if (HandleUI.lookGhost != null && MenuUI.menu != null && MenuUI.getInstance().getState() == -6) {
        // man Kiem tra nguoi o ban do khac: luc chien + thuoc tinh hoi theo user id
        viewWaiting = false;
        viewPower = power;
        viewStats = power >= 0 ? stats : null;
        MenuUI.getInstance().setRoleAttribute(4);
      }
    } else if (reqId == viewId) {
      viewWaiting = false;
      viewPower = power;
      viewStats = power >= 0 ? stats : null;
      if (MenuUI.menu != null && MenuUI.getInstance().getState() == -6) {
        MenuUI.getInstance().setRoleAttribute(4);
      }
    }
    if (reqId != 0) DCanvas.getInstance().setNetLoad(false);
  }

  /** Xem nguoi choi ngoai tuyen: khong co luc chien. */
  public static void clearInfo() {
    infoBase = null;
    infoPower = -1;
    infoStats = null;
    infoWaiting = false;
  }
}
