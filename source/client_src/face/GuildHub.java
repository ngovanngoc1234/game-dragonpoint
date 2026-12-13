package face;

import base.DCanvas;
import base.GameControl;
import java.io.DataInputStream;
import java.io.IOException;
import model.ORPMe;
import network.NetSend;

/**
 * Trung tam bang hoi (Xa hoi -> Bang hoi, phim tat bang hoi):
 * danh sach / tim / xin vao bang, lap bang, thanh vien, bang chien.
 * Tin rieng cua may chu Long Tinh: gui 32257 (0x7e01), nhan 32258 (0x7e02).
 */
public final class GuildHub {

  public static final byte STATE_HUB = -120;     // popup HandleUI: menu bang hoi
  public static final byte STATE_LIST = -121;    // popup HandleUI: danh sach bang
  public static final byte DIALOG_JOIN = -64;    // DialogUI: xac nhan xin vao bang
  public static final byte DIALOG_INFO = -65;    // DialogUI: thong tin
  public static final byte FORM_CREATE = 60;     // FormDes: nhap ten bang moi
  public static final byte FORM_SEARCH = 61;     // FormDes: nhap tu khoa tim bang

  static final String OPT_MEMBERS = "Thành viên bang";
  static final String OPT_LIST = "Bảng xếp hạng bang";
  static final String OPT_SEARCH = "Tìm bang theo tên";
  static final String OPT_CREATE = "Lập bang hội";
  static final String OPT_WAR = "Bang chiến tuần";
  static final String OPT_HELP = "Hướng dẫn";

  private static int[] ids;
  public static String[] names, presidents;
  public static byte[] levels;
  public static short[] members, maxes, wins;
  public static byte[] onlines;
  private static byte listMode;
  public static int selected = -1;

  private GuildHub() {}

  public static boolean inGuild() {
    return ORPMe.ME != null && ORPMe.ME.strConsortia != null && !ORPMe.ME.strConsortia.equals("");
  }

  /** Mo menu bang hoi. */
  public static void openHub() {
    String[] opt = inGuild()
        ? new String[] {OPT_MEMBERS, OPT_LIST, OPT_WAR, OPT_HELP}
        : new String[] {OPT_LIST, OPT_SEARCH, OPT_CREATE, OPT_WAR, OPT_HELP};
    GameUI.getInstance().setTwoMenu(STATE_HUB, opt, (byte) 5);
  }

  /** Chon dong trong popup. Tra ve false neu popup tu xu ly viec dong. */
  static boolean onOption(byte state, String option, int index) {
    if (state == STATE_HUB) {
      if (option.endsWith(OPT_MEMBERS)) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendConsortia((byte) 1, (byte) 1, 1);
      } else if (option.endsWith(OPT_LIST)) {
        requestList("");
      } else if (option.endsWith(OPT_SEARCH)) {
        FormDes.getInstance().showForm(FORM_SEARCH);
      } else if (option.endsWith(OPT_CREATE)) {
        FormDes.getInstance().showForm(FORM_CREATE);
      } else if (option.endsWith(OPT_WAR)) {
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendGuildExt((byte) 4, null, 0);
      } else if (option.endsWith(OPT_HELP)) {
        showInfo("Bang hội",
            "Vào bang: chọn bang trong Bảng xếp hạng hoặc Tìm theo tên, rồi Xin gia nhập (bang còn chỗ là vào ngay).\n"
          + "Lập bang: cần Thẻ Thành Lập Bang (Thương Thành), cấp 20 và 30 vạn vàng.\n"
          + "Bang chiến: tối Chủ nhật, đánh quái lấy điểm cho bang.\n"
          + "Bang chủ nâng cấp bang trong danh sách thành viên.");
      }
      return true;
    }
    if (state == STATE_LIST) {
      if (ids == null || index < 0 || index >= ids.length) return true;
      selected = index;
      StringBuffer sb = new StringBuffer();
      sb.append("Bang: ").append(names[index])
        .append("\nBang chủ: ").append(presidents[index])
        .append("\nCấp ").append(levels[index]).append(" · ").append(members[index]).append("/").append(maxes[index])
        .append(" thành viên (").append(onlines[index]).append(" online)");
      if (wins[index] > 0) sb.append("\nVô địch bang chiến: ").append(wins[index]).append(" lần");
      if (inGuild()) {
        showInfo(names[index], sb.toString());
      } else if (members[index] >= maxes[index]) {
        sb.append("\nBang đã đủ người.");
        showInfo(names[index], sb.toString());
      } else {
        sb.append("\n\nXin gia nhập bang này?");
        GameControl.getInstance().CreateState((byte) 7);
        DialogUI.getInstance().setDialog(DIALOG_JOIN, sb.toString(), (byte) 2);
      }
      return true;
    }
    return true;
  }

  /** Xep hang: cap bang giam dan, bang cap thi nhieu thanh vien hon dung truoc (sap xep chen, n nho). */
  private static void sortList(int n, String[] rows) {
    for (int i = 1; i < n; ++i) {
      for (int j = i; j > 0 && better(j, j - 1); --j) {
        int a = j, b = j - 1;
        int t = ids[a]; ids[a] = ids[b]; ids[b] = t;
        String u = names[a]; names[a] = names[b]; names[b] = u;
        u = presidents[a]; presidents[a] = presidents[b]; presidents[b] = u;
        u = rows[a]; rows[a] = rows[b]; rows[b] = u;
        byte c = levels[a]; levels[a] = levels[b]; levels[b] = c;
        c = onlines[a]; onlines[a] = onlines[b]; onlines[b] = c;
        short d = members[a]; members[a] = members[b]; members[b] = d;
        d = maxes[a]; maxes[a] = maxes[b]; maxes[b] = d;
        d = wins[a]; wins[a] = wins[b]; wins[b] = d;
      }
    }
  }

  private static boolean better(int a, int b) {
    if (levels[a] != levels[b]) return levels[a] > levels[b];
    return members[a] > members[b];
  }

  public static void requestList(String keyword) {
    DCanvas.getInstance().setNetLoad(true);
    NetSend.getInstance().sendGuildExt((byte) 1, keyword == null ? "" : keyword, 0);
  }

  public static void confirmJoin() {
    if (ids != null && selected >= 0 && selected < ids.length) {
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendGuildExt((byte) 2, null, ids[selected]);
    }
  }

  public static void create(String name) {
    DCanvas.getInstance().setNetLoad(true);
    NetSend.getInstance().sendGuildExt((byte) 3, name, 0);
  }

  static void showInfo(String title, String text) {
    GameControl.getInstance().CreateState((byte) 7);
    DialogUI.getInstance().setDialog(DIALOG_INFO, title + "\n" + text, (byte) 2);
  }

  /** Tin 32258 tu may chu. */
  public static void recv(DataInputStream dis) throws IOException {
    byte kind = dis.readByte();
    if (kind == 6) {   // luc chien + thuoc tinh (PowerHub)
      PowerHub.recv(dis);
      return;
    }
    DCanvas.getInstance().setNetLoad(false);
    if (kind == 1) {
      listMode = dis.readByte();
      int n = dis.readByte() & 0xff;
      ids = new int[n]; names = new String[n]; presidents = new String[n];
      levels = new byte[n]; members = new short[n]; maxes = new short[n]; onlines = new byte[n]; wins = new short[n];
      String[] rows = new String[n];
      for (int i = 0; i < n; ++i) {
        ids[i] = dis.readInt();
        names[i] = dis.readUTF();
        levels[i] = dis.readByte();
        members[i] = dis.readShort();
        maxes[i] = dis.readShort();
        presidents[i] = dis.readUTF();
        onlines[i] = dis.readByte();
        wins[i] = dis.readShort();
        rows[i] = names[i] + "  ·  Cấp " + levels[i] + "  ·  " + members[i] + "/" + maxes[i];
      }
      sortList(n, rows);
      if (n == 0) {
        DCanvas.getInstance().addInformation(listMode == 0 ? "Chưa có bang hội nào" : "Không tìm thấy bang phù hợp");
        return;
      }
      GameUI.getInstance().setTwoMenu(STATE_LIST, rows, (byte) 5);
    } else if (kind == 2) {
      String name = dis.readUTF();
      byte rank = dis.readByte();
      byte level = dis.readByte();
      if (ORPMe.ME != null) {
        ORPMe.ME.strConsortia = name;
        ORPMe.ME.bytOfficialRank = rank;
        ORPMe.ME.ConsortiaLevel = level;
        ORPMe.ME.bytDrawNameType = -1;
      }
      DCanvas.getInstance().addInformation("Đã vào bang " + name, 12368827);
    } else if (kind == 4) {
      EventHub.recvBossList(dis);
    } else if (kind == 5) {
      EventHub.recvMenu(dis);
    } else if (kind == 3) {
      String title = dis.readUTF();
      String text = dis.readUTF();
      showInfo(title, text);
    }
  }
}
