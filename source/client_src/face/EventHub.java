package face;

import base.DCanvas;
import base.GameControl;
import base.Param;
import java.io.DataInputStream;
import java.io.IOException;
import network.NetSend;

/**
 * Menu Hoat Dong: Khieu chien Boss mot minh, bang chien, Hoa Long Thuc Tinh, Tan Xuan ghep chu,
 * diem danh + qua online, huong dan su kien.
 * Dung chung tin 32257/32258 voi GuildHub (op 10/11/12, kind 4; su kien moi op 20-33, menu may chu kind 5).
 */
public final class EventHub {

  public static final byte STATE_EVENT = -122;   // popup HandleUI: menu hoat dong
  public static final byte STATE_BOSS = -123;    // popup HandleUI: danh sach boss
  public static final byte DIALOG_BOSS = -66;    // DialogUI: xac nhan khieu chien
  public static final byte STATE_SRV = -124;     // popup HandleUI: menu do may chu gui (kind 5)

  static final String OPT_BOSS = "Khiêu chiến Boss (một mình)";
  static final String OPT_LEAVE = "Rời khu khiêu chiến";
  static final String OPT_WAR = "Bang chiến tuần";
  static final String OPT_GUIDE = "Hướng dẫn sự kiện";
  static final String OPT_DRAGON = "Hỏa Long Thức Tỉnh";
  static final String OPT_TET = "Tân Xuân ghép chữ";
  static final String OPT_DAILY = "Điểm danh & quà online";

  private static byte[] srvOps;

  private static String[] ids, names;
  private static short[] levels;
  private static int left, max;
  private static int selected = -1;

  private EventHub() {}

  public static void open() {
    GameUI.getInstance().setTwoMenu(STATE_EVENT, new String[] {OPT_DAILY, OPT_DRAGON, OPT_TET, OPT_BOSS, OPT_LEAVE, OPT_WAR, OPT_GUIDE}, (byte) 5);
  }

  static void onOption(byte state, String option, int index) {
    if (state == STATE_EVENT) {
      if (option.endsWith(OPT_DAILY)) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendGuildExt((byte) 30, null, 0);
      } else if (option.endsWith(OPT_DRAGON)) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendGuildExt((byte) 20, null, 0);
      } else if (option.endsWith(OPT_TET)) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendGuildExt((byte) 21, null, 0);
      } else if (option.endsWith(OPT_BOSS)) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendGuildExt((byte) 10, null, 0);
      } else if (option.endsWith(OPT_LEAVE)) {
        NetSend.getInstance().sendGuildExt((byte) 12, null, 0);
      } else if (option.endsWith(OPT_WAR)) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendGuildExt((byte) 4, null, 0);
      } else if (option.endsWith(OPT_GUIDE)) {
        Param.getInstance().Notic_state = true;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendNotice((byte) 0);
      }
      return;
    }
    if (state == STATE_SRV) {
      if (srvOps == null || index < 0 || index >= srvOps.length) return;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendGuildExt(srvOps[index], null, 0);
      return;
    }
    if (state == STATE_BOSS) {
      if (ids == null || index < 0 || index >= ids.length) return;
      selected = index;
      if (left <= 0) {
        GuildHub.showInfo("Khiêu chiến Boss", "Hôm nay bạn đã hết " + max + " lượt. Quay lại vào ngày mai nhé.");
        return;
      }
      GameControl.getInstance().CreateState((byte) 7);
      DialogUI.getInstance().setDialog(DIALOG_BOSS, "Khiêu chiến " + names[index] + " (cấp " + levels[index] + ")\n"
          + "Bạn sẽ vào khu riêng và đánh một mình trong 10 phút.\n"
          + "Còn " + left + "/" + max + " lượt hôm nay.\n\nVào ngay?", (byte) 2);
    }
  }

  public static void confirm() {
    if (ids != null && selected >= 0 && selected < ids.length) {
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendGuildExtText((byte) 11, ids[selected]);
    }
  }

  /** kind 4 tu may chu. */
  static void recvBossList(DataInputStream dis) throws IOException {
    left = dis.readByte();
    max = dis.readByte();
    int n = dis.readByte() & 0xff;
    ids = new String[n]; names = new String[n]; levels = new short[n];
    String[] rows = new String[n];
    for (int i = 0; i < n; ++i) {
      ids[i] = dis.readUTF();
      names[i] = dis.readUTF();
      levels[i] = dis.readShort();
      rows[i] = names[i] + "  ·  Cấp " + levels[i];
    }
    if (n == 0) {
      GuildHub.showInfo("Khiêu chiến Boss", "Chưa có Boss nào phù hợp cấp của bạn (cần cấp 15 trở lên).");
      return;
    }
    DCanvas.getInstance().addInformation("Còn " + left + "/" + max + " lượt khiêu chiến hôm nay");
    GameUI.getInstance().setTwoMenu(STATE_BOSS, rows, (byte) 5);
  }

  /** kind 5 tu may chu: menu su kien (tieu de, dong tom tat, cac dong chon -> op). */
  static void recvMenu(DataInputStream dis) throws IOException {
    dis.readUTF();   // tieu de: popup chi hien danh sach, dong tom tat dua len thong bao
    String summary = dis.readUTF();
    int n = dis.readByte() & 0xff;
    srvOps = new byte[n];
    String[] rows = new String[n];
    for (int i = 0; i < n; ++i) {
      srvOps[i] = dis.readByte();
      rows[i] = dis.readUTF();
    }
    if (summary.length() > 0) DCanvas.getInstance().addInformation(summary);
    if (n > 0) GameUI.getInstance().setTwoMenu(STATE_SRV, rows, (byte) 5);
  }
}
