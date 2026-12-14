package common;

import base.Macro;
import javax.microedition.lcdui.Graphics;
import means.StringManager;

public class PopupDialog {

  private GridTable popupTable;
  private short POPUP_WIDTH = 60;
  private short POPUP_HEIGHT = 60;
  private short popupCol = 3;
  private short popupRow = 3;
  public static String[] infoContent;
  private static boolean blnShowColor;
  private int intTitleColor = 1110603;
  private boolean blnShow;
  private short[] popupColPercent;
  private short[] popupRowPercent;
  public static short popupPositionX;
  public static short popupPositionY;

  public PopupDialog() {
    this.popupColPercent = new short[] { (short)(1000 / this.POPUP_WIDTH),
      (short)((this.POPUP_WIDTH - 20) * 100 / this.POPUP_WIDTH),
      (short)(1000 / this.POPUP_WIDTH)
    };
    this.popupRowPercent = new short[] { (short)(1000 / this.POPUP_HEIGHT),
      (short)((this.POPUP_HEIGHT - 20) * 100 / this.POPUP_HEIGHT),
      (short)(1000 / this.POPUP_HEIGHT)
    };
  }

  // ---- bang chi tiet kieu moi (UiSkin) ----
  // Moi dong mang 1 ky tu kieu o dau (xem UiSkin.tooltipRich): T ten, Q pham chat, S chi so vang, N thuong,
  // M chu mo, R chu do, G hang lo kham ("G<so lo>,<so da kham>"), - duong ke.
  private String[] richLines;
  private int richTitleColor = UiSkin.TEXT_GOLD;
  private short richIcon = -1;

  // ten chi so theo ma thuoc tinh cua may chu (giong GameUI.getWeaponAttribute / getBaseAttribute)
  private static final int[] ATTR_ID = { 9, 11, 7, 8, 10, 12, 13, 14, 15, 16, 17, 18, 20, 21, 22, 23, 24 };
  private static final String[] ATTR_NAME = { "Sức mạnh", "Nhanh nhẹn", "Thể lực", "Trí tuệ", "Tinh thần", "May mắn",
      "HP", "MP", "Bạo kích vật lý", "Bạo kích phép", "Chính xác", "Né tránh",
      "Kháng Thần Thánh", "Kháng Ám Ảnh", "Kháng Hỏa", "Kháng Thủy", "Kháng Thổ" };
  // cap min-max: cong vat ly, cong phep, cong nguyen to
  private static final int[][] RANGE_ID = { { 25, 26 }, { 42, 41 }, { 27, 32 }, { 28, 33 }, { 29, 34 }, { 30, 35 }, { 31, 36 } };
  private static final String[] RANGE_NAME = { "Sát thương", "Sát thương phép", "Công Thần Thánh", "Công Ám Ảnh", "Công Hỏa", "Công Thủy", "Công Thổ" };

  private static int attr(model.PackageObject po, int id) {
    if (po.bytsAttribute == null || po.shtsAttributeInfo == null) return Integer.MIN_VALUE;
    for (int i = 0; i < po.bytsAttribute.length && i < po.shtsAttributeInfo.length; i++) {
      if (po.bytsAttribute[i] == id) return po.shtsAttributeInfo[i];
    }
    return Integer.MIN_VALUE;
  }

  /** Dung bang chi tiet day du cho vat pham (goi sau setPopupDialog). extra = dong so sanh/chi so them. */
  public void setRichItem(model.PackageObject po) {
    this.setRichItem(po, null);
  }

  /** Loai vat pham (vd "Giap Vai", "Chuy"); null neu khong xac dinh. */
  public static String partName(model.PackageObject po) {
    try {
      if (po.byteEquipType >= 10) return Macro.STRING_WEAPON[po.byteEquipType % 10];
      if (po.byteEquipPart > 0 && po.byteEquipPart <= Macro.STRING_PROP_ARMOR.length) return Macro.STRING_PROP_ARMOR[po.byteEquipPart - 1];
      if (po.byteEquipFixed >= 0 && po.byteEquipFixed < Macro.STRING_WEAPON_PART.length) return Macro.STRING_WEAPON_PART[po.byteEquipFixed];
    } catch (Exception e) {
    }
    return null;
  }

  public void setRichItem(model.PackageObject po, String[] extra) {
    if (po == null || !UiSkin.enabled()) {
      this.richLines = null;
      return;
    }
    java.util.Vector v = new java.util.Vector();
    int wrapW = Math.max(160, Math.min(Macro.SCREEN_WIDTH / 2 - 20, Macro.FONTHEIGHT * 18));
    v.addElement("T" + po.strName);
    int q = po.bytQuality;
    String qName = (q >= 0 && q < Macro.STRING_PROP_NAME.length) ? Macro.STRING_PROP_NAME[q] : "";
    String part = partName(po);
    v.addElement("Q" + qName + (part != null ? " · " + part : ""));
    if (po.bytSeal == 1) v.addElement("RĐã phong ấn (dùng Chúc Phúc Chi Quang để giải)");
    if (po.holeNum > 0 && po.holeDate != null) {
      // moi lo 1 chu so trang thai (IDefines.HOLE_STATE): 0 chua duc, 1 trong, 2 vo, 3 hoan chinh, 4 phat sang
      StringBuffer gs = new StringBuffer("G");
      for (int i = 0; i < 12; i++) {
        int st = i < po.holeDate.length ? po.holeDate[i] : 0;
        gs.append((char) ('0' + Math.max(0, Math.min(4, st))));
      }
      v.addElement(gs.toString());
    }
    if (extra != null && extra.length > 0) {
      boolean any = false;
      for (int i = 0; i < extra.length; i++) {
        String e = extra[i];
        if (e == null || e.length() == 0) continue;
        if (!any) { v.addElement("-"); any = true; }
        boolean neg = e.indexOf("-") > 0 && e.indexOf("+") < 0;
        v.addElement((neg ? "R" : "S") + e);
      }
    }
    // chi so cua trang bi
    java.util.Vector st = new java.util.Vector();
    for (int i = 0; i < RANGE_ID.length; i++) {
      int a = attr(po, RANGE_ID[i][0]), b = attr(po, RANGE_ID[i][1]);
      if (a == Integer.MIN_VALUE || b == Integer.MIN_VALUE || (a <= 0 && b <= 0)) continue;
      st.addElement("N" + RANGE_NAME[i] + " " + Math.min(a, b) + "–" + Math.max(a, b));
    }
    int def = attr(po, 19);
    if (def != Integer.MIN_VALUE && def > 0) st.addElement("NPhòng ngự " + def);
    int dist = attr(po, 39);
    if (dist != Integer.MIN_VALUE && dist > 0) st.addElement("NTầm đánh " + dist);
    for (int i = 0; i < ATTR_ID.length; i++) {
      int a = attr(po, ATTR_ID[i]);
      if (a == Integer.MIN_VALUE || a == 0) continue;
      st.addElement("S" + ATTR_NAME[i] + (a > 0 ? " +" : " ") + a);
    }
    if (st.size() > 0) {
      v.addElement("-");
      for (int i = 0; i < st.size(); i++) v.addElement(st.elementAt(i));
    }
    if (po.DescribeProperty != null && po.DescribeProperty.length() > 0) {
      v.addElement("-");
      String[] d = StringManager.wenZi(po.DescribeProperty, wrapW);
      if (d != null) {
        for (int i = 0; i < d.length; i++) if (d[i] != null && d[i].trim().length() > 0) v.addElement("M" + d[i]);
      }
    }
    v.addElement("-");
    if (po.shtStaminaMax > 0) {
      boolean low = po.shtStamina * 5 < po.shtStaminaMax;
      v.addElement((low ? "R" : "N") + "Độ bền " + po.shtStamina + "/" + po.shtStaminaMax);
    }
    if (po.strSuitName != null && po.strSuitName.length() > 0) {
      v.addElement("ESet: " + po.strSuitName);
      if (po.strSuitInfo != null && po.strSuitInfo.length() > 0) {
        String[] d = StringManager.wenZi(po.strSuitInfo, wrapW);
        for (int i = 0; d != null && i < d.length; i++) if (d[i] != null && d[i].trim().length() > 0) v.addElement("E  " + d[i].trim());
      }
    }
    v.addElement("-");
    v.addElement("HYêu cầu");
    if (po.shtLevel > 0) {
      boolean ok = model.ORPMe.ME == null || model.ORPMe.ME.shtLevel >= po.shtLevel;
      v.addElement((ok ? "N" : "R") + "Nhân vật cấp " + po.shtLevel);
    }
    try {
      String career = null;
      boolean can = true;
      if (po.byteEquipType >= 10) {
        career = model.ORole.WeaponToCareer(po.byteEquipType);
        can = model.ORole.canEquipWeapon(model.ORPMe.ME.bytOccupation, po.byteEquipType);
      } else if (po.byteEquipPart > 0) {
        career = model.ORole.WeaponToCareer(po.byteEquipPart);
        can = model.ORole.canEquipEquipment(model.ORPMe.ME.bytOccupation, po.byteEquipPart);
      }
      if (career != null && career.length() > 0) {
        String[] d = StringManager.wenZi("Phái: " + career, wrapW);
        for (int i = 0; d != null && i < d.length; i++) v.addElement((can ? "N" : "R") + d[i]);
      }
    } catch (Exception e) {
      // thieu du lieu nghe nghiep: bo qua dong phai
    }
    v.addElement("-");
    if (po.intPrice > 0) v.addElement("MGiá: " + po.intPrice + " vàng");
    v.addElement(po.bytIsBind != 0 ? "MKhóa khi nhặt · không trao đổi được" : "MCó thể giao dịch");
    // don dong: bo tieu de khong co noi dung, duong ke lien tiep / o cuoi
    for (int i = v.size() - 1; i >= 0; i--) {
      String cur = (String) v.elementAt(i);
      String next = i + 1 < v.size() ? (String) v.elementAt(i + 1) : "-";
      if ((cur.charAt(0) == 'H' || cur.charAt(0) == '-') && next.charAt(0) == '-') v.removeElementAt(i);
    }
    while (v.size() > 0 && ((String) v.elementAt(v.size() - 1)).charAt(0) == '-') v.removeElementAt(v.size() - 1);
    this.richLines = new String[v.size()];
    v.copyInto(this.richLines);
    this.richTitleColor = (q > 1 && q < Macro.INT_PROP_COLOR.length) ? Macro.INT_PROP_COLOR[q] : UiSkin.TEXT;
    this.richIcon = po.shtIcon;
    if (po != dismissedPo) dismissed = false;   // do khac: hien lai bang
    lastPo = po;
  }

  public void setShow(boolean isShow) {
    this.blnShow = isShow;
    if (!this.blnShow) {
      infoContent = null;
      this.richLines = null;
    }
  }

  public boolean getIsShow() {
    return this.blnShow;
  }

  public void setTitleColor(boolean setBlnColor, int _fgColor) {
    if (setBlnColor) {
      this.intTitleColor = _fgColor;
    } else {
      this.intTitleColor = 0;
    }
  }

  /** He so thu nho bang chi tiet vat pham (gon nhu ban web). */
  public static final double RICH_K = 0.78;
  /** Vi tri co dinh cho bang chi tiet (toa do man hinh), -1 = theo o vua cham. Dat lai moi khung hinh. */
  public static int anchorX = -1, anchorY = -1;
  /** Khung bang chi tiet vua ve (toa do man hinh) va khung hinh ve: nut Thao Tac dat canh khung, khong bi che. */
  public static int[] richRect = new int[4];
  /** Dau X dong bang thong tin do (APK): {x, y, canh}. */
  public static int[] richClose = new int[3];
  public static long richFrame = -10;
  /** Khung hinh cuoi nut Thao Tac duoc ve trong bang (de chua cho o chan bang). */
  public static long richBtnFrame = -10;
  /** Goc duoi phai cua cot chua nut Thao Tac (toa do man hinh). */
  public static int[] richFoot = new int[2];
  public static String richBtnLabel;
  public static int[] richBtnRect = new int[4];
  /** APK: nguoi choi da dong bang (dau X / cham ra ngoai); cham lai o do thi mo lai. */
  public static boolean dismissed;
  public static Object lastPo, dismissedPo;

  /** Dong bang thong tin do dang hien (APK). */
  public static void dismiss() {
    dismissed = true;
    dismissedPo = lastPo;
    richFrame = -10;
  }

  private static void noteRich(int x, int y, int w, int h) {
    richRect[0] = x; richRect[1] = y; richRect[2] = w; richRect[3] = h;
  }

  public void drawPopupDialog(Graphics g) {
    if (this.blnShow && UiSkin.enabled() && dismissed) {
      anchorX = anchorY = -1;
      return;
    }
    if (this.blnShow && UiSkin.enabled() && this.richLines != null) {
      int W = Macro.SCREEN_WIDTH, H = Macro.SCREEN_HEIGHT;
      int cx = g.getClipX(), cy = g.getClipY(), cw = g.getClipWidth(), ch = g.getClipHeight();
      if (base.HdWorld.boxBegin(g, 0, 0, W, H, RICH_K)) {
        // ve trong he toa do thu nho: man hinh "rong" hon 1/k, vi tri o cung doi theo
        int px = popupPositionX, py = popupPositionY;
        Macro.SCREEN_WIDTH = (short) (W / RICH_K);
        Macro.SCREEN_HEIGHT = (short) (H / RICH_K);
        popupPositionX = (short) (px / RICH_K);
        popupPositionY = (short) (py / RICH_K);
        try {
          this.drawRich(g);
          for (int i = 0; i < 4; i++) richRect[i] = (int) (richRect[i] * RICH_K);
          for (int i = 0; i < 2; i++) richFoot[i] = (int) (richFoot[i] * RICH_K);
          richFrame = base.DCanvas.frameCount;
        } finally {
          popupPositionX = (short) px;
          popupPositionY = (short) py;
          Macro.SCREEN_WIDTH = (short) W;
          Macro.SCREEN_HEIGHT = (short) H;
          base.HdWorld.boxEnd(g);
          g.setClip(cx, cy, cw, ch);
        }
      } else {
        this.drawRich(g);
        richFrame = base.DCanvas.frameCount;
      }
      // dau X nho goc tren phai bang (ve sau cung, khong bi che)
      int cs = Math.max(18, Macro.FONTHEIGHT);
      richClose[0] = richRect[0] + richRect[2] + 6; richClose[1] = richRect[1];   // ngoai mep phai, khong de len icon do
      if (richClose[0] + cs > Macro.SCREEN_WIDTH - 2) { richClose[0] = richRect[0] - cs - 6; } richClose[2] = cs;
      UiSkin.closeButton(richClose[0], richClose[1], cs);
      if (base.DCanvas.frameCount - richBtnFrame <= 3 && richBtnLabel != null) {
        int[] b = richBtnRect;
        int bx = richFoot[0] - b[2] - 10, by = richFoot[1] - b[3] - 7;   // vi tri moi nhat (khop vung cham khung sau)
        UiSkin.goldButton(bx, by, b[2], b[3], richBtnLabel, false);
      }
      anchorX = anchorY = -1;
      return;
    }
    anchorX = anchorY = -1;
    this.drawPopupPlain(g);
  }

  private void drawRich(Graphics g) {
    if (true) {
      javax.microedition.lcdui.Image icon = null;
      try {
        if (this.richIcon > 0) icon = face.GameUI.getInstance().getObjectImg(this.richIcon);
      } catch (Exception e) {
        icon = null;
      }
      // Rubi: nut Thao Tac nam TRONG bang (chan bang, duoi vach ke) thay vi lo ra ngoai
      String[] L = this.richLines;
      if (base.DCanvas.frameCount - richBtnFrame <= 3) {
        L = new String[this.richLines.length + 3];
        System.arraycopy(this.richLines, 0, L, 0, this.richLines.length);
        L[L.length - 3] = "-";
        L[L.length - 2] = " ";
        L[L.length - 1] = " ";
      }
      int w = Math.min(UiSkin.tooltipRichWidth(L, icon), Macro.SCREEN_WIDTH - 8);
      int h = UiSkin.tooltipRichHeight(w, L, icon);
      if (h > Macro.SCREEN_HEIGHT - 6 && w * 2 + 6 <= Macro.SCREEN_WIDTH - 4) {
        // qua cao so voi man hinh: chia 2 cot o duong ke gan giua nhat
        int split = -1, best = Integer.MAX_VALUE, half = L.length / 2;
        for (int i = 2; i < L.length - 1; i++) {
          if (L[i].charAt(0) == '-' && Math.abs(i - half) < best) { best = Math.abs(i - half); split = i; }
        }
        if (split > 0) {
          String[] a = new String[split];
          String[] b = new String[L.length - split - 1];
          System.arraycopy(L, 0, a, 0, a.length);
          System.arraycopy(L, split + 1, b, 0, b.length);
          int total = w * 2 + 4;
          int x = popupPositionX + 6;
          if (x + total > Macro.SCREEN_WIDTH - 2) x = popupPositionX - total - 30;
          if (x < 2) x = Math.max(2, (Macro.SCREEN_WIDTH - total) / 2);
          int ha = UiSkin.tooltipRichHeight(w, a, icon), hb = UiSkin.tooltipRichHeight(w, b, null);
          int y = Math.min(popupPositionY - 12, Macro.SCREEN_HEIGHT - 2 - Math.max(ha, hb));
          UiSkin.tooltipRich(x, y, w, a, this.richTitleColor, icon);
          UiSkin.tooltipRich(x + w + 4, y, w, b, this.richTitleColor, null);
          noteRich(x, y, total, Math.max(ha, hb));
          richFoot[0] = x + total; richFoot[1] = y + hb;   // nut Thao Tac o chan cot phai
          return;
        }
      }
      int x = popupPositionX + 6;
      if (x + w > Macro.SCREEN_WIDTH - 2) x = popupPositionX - w - 30;   // khong du cho ben phai -> dat ben trai o
      int y = popupPositionY - 12;
      if (anchorX >= 0) {
        x = (int) (anchorX / RICH_K);
        y = (int) (anchorY / RICH_K);
      }
      if (y + h > Macro.SCREEN_HEIGHT - 2) y = Math.max(2, Macro.SCREEN_HEIGHT - 2 - h);   // khong lo chan bang (va nut Thao Tac) ra ngoai man
      UiSkin.tooltipRich(x, y, w, L, this.richTitleColor, icon);
      noteRich(x, y, w, h);
      richFoot[0] = x + w; richFoot[1] = y + h;
      return;
    }
  }

  private void drawPopupPlain(Graphics g) {
    if (this.blnShow && UiSkin.enabled() && infoContent != null) {
      String[] lines = infoContent;
      int color = blnShowColor && this.intTitleColor > 0x101010 ? this.intTitleColor : UiSkin.TEXT_GOLD;
      int w = Math.min(UiSkin.tooltipWidth(lines, 150), Macro.SCREEN_WIDTH - 8);
      int x = popupPositionX + 4;
      if (x + w > Macro.SCREEN_WIDTH - 2) x = popupPositionX - w - 26;
      UiSkin.tooltip(x, popupPositionY - 10, w, lines, color);
      return;
    }
    if (infoContent != null && infoContent.length != 0 && this.blnShow) {
      DrawBase.drawRoundRect(this.popupTable.getCell(2, 2).getCellX(), this.popupTable.getCell(2, 2).getCellY(), this.POPUP_WIDTH, this.POPUP_HEIGHT, 17, 17, 10017757);
      int x1 = popupPositionX;
      int y1 = popupPositionY;
      int x2 = this.popupTable.getCell(2, 2).getCenterX() - (this.POPUP_WIDTH >> 2);
      int y2 = this.popupTable.getCell(2, 2).getCenterY() + 1;
      int x3 = this.popupTable.getCell(2, 2).getCellX() + (this.POPUP_WIDTH >> 1);
      int y3 = this.popupTable.getCell(2, 2).getCenterY() + 1;
      DrawBase.fillTriangle(x1, y1, x2, y2, x3, y3, 3057874);
      DrawBase.drawLine(x1, y1, x3, y3 - 1, 10017757);
      DrawBase.drawLine(x1, y1, x2, y2 - 1, 10017757);
      DrawBase.fillRoundRect(this.popupTable.getCell(2, 2).getCellX() + 1, this.popupTable.getCell(2, 2).getCellY() + 1, this.POPUP_WIDTH - 1, this.POPUP_HEIGHT - 1, 17, 17, 3057874);
      if (infoContent != null) {
        for (int i = 0; i < infoContent.length; ++i) {
          int tempColor;
          if (i == 0 && blnShowColor) {
            tempColor = this.intTitleColor;
          } else {
            tempColor = 7218;
          }
          if (infoContent[i] != null) {
            DrawBase.drawString(infoContent[i], this.popupTable.getCell(2, 2).getCellX() + 6, this.popupTable.getCell(2, 2).getCellY() + 6 + Macro.FONTHEIGHT * i, tempColor, 20);
          }
        }
      }
    }
  }

  public static void drawPopupRect(Graphics g, String[] _showInfo, int color, int x, int y, int w, int h, boolean arraw) {
    if (UiSkin.enabled()) {
      UiSkin.speechBubble(x, y, w, h, arraw);
      if (_showInfo == null) {
        _showInfo = StringManager.wenZi("Hôm nay thời tiết thật tốt, tất cả hãy ra ngoài đi dạo!", Macro.npcRectW - 12);
      }
      StringManager.drawWordMove(g, _showInfo, x + 10, y + 7, h - 12, color == 0 ? UiSkin.TEXT : color, 20);
      return;
    }
    DrawBase.drawRoundRect(x, y, w, h, 17, 17, 10017757);
    if (arraw) {
      int x1 = x - 10;
      int y1 = y + (h >> 2);
      int y2 = y1 - 5;
      int y3 = y1 + 5;
      DrawBase.fillTriangle(x1, y1, x + 1, y2, x + 1, y3, 3057874);
      DrawBase.drawLine(x1, y1, x, y3 - 1, 10017757);
      DrawBase.drawLine(x1, y1, x, y2 - 1, 10017757);
    }
    DrawBase.fillRoundRect(x + 1, y + 1, w - 1, h - 1, 17, 17, 3057874);
    if (_showInfo == null) {
      _showInfo = StringManager.wenZi("Hôm nay thời tiết thật tốt, tất cả hãy ra ngoài đi dạo!", Macro.npcRectW - 12);
    }
    StringManager.drawWordMove(g, _showInfo, x + 6, y + 3, h - 6, color, 20);
  }

  public void setPopupDialog(String[] infoArray, short positionX, short positionY) {
    this.richLines = null;
    if (infoArray != null) {
      blnShowColor = true;
      int fixedStepH = 0;
      popupPositionX = positionX;
      popupPositionY = positionY;
      if (infoArray != null) {
        int tempW = 0;
        for (int i = 0; i < infoArray.length; ++i) {
          if (infoArray[i] != null) {
            if (i == 0) {
              tempW = Macro.font.stringWidth(infoArray[i]);
            }
            if (tempW < Macro.font.stringWidth(infoArray[i])) {
              tempW = Macro.font.stringWidth(infoArray[i]);
            }
          }
        }
        infoContent = infoArray;
        this.POPUP_WIDTH = (short)(tempW + 12);
        this.POPUP_HEIGHT = (short)(12 + Macro.FONTHEIGHT * infoArray.length);
      }
      int fixedStepW;
      if (popupPositionX + this.POPUP_WIDTH + 17 > Macro.SCREEN_WIDTH) {
        fixedStepW = -(this.POPUP_WIDTH + 17);
        popupPositionX = (short)(popupPositionX - 22);
      } else {
        fixedStepW = -4;
      }
      if (popupPositionY + this.POPUP_HEIGHT + 17 > Macro.SCREEN_HEIGHT) {
        fixedStepH = -(this.POPUP_HEIGHT + 8) - 17;
      } else {
        fixedStepW = -(this.POPUP_WIDTH >> 2);
        if (popupPositionX + this.POPUP_WIDTH + 17 > Macro.SCREEN_WIDTH) {
          fixedStepW = -this.POPUP_WIDTH;
        } else {
          fixedStepW = -(this.POPUP_WIDTH >> 2);
        }
      }
      if (popupPositionX + fixedStepW <= 6) {
        fixedStepW = -popupPositionX;
      }
      this.popupTable = new GridTable((short)(popupPositionX + fixedStepW), (short)(popupPositionY + fixedStepH), this.POPUP_WIDTH, this.POPUP_HEIGHT, this.popupRow, this.popupCol, this.popupRowPercent, this.popupColPercent);
    }
  }

  public void setPopupDialog(String infoArray, int positionX, int positionY, int popupW, int popupH) {
    this.richLines = null;
    blnShowColor = false;
    popupPositionX = (short) positionX;
    popupPositionY = (short) positionY;
    this.POPUP_WIDTH = (short) popupW;
    this.POPUP_HEIGHT = (short) popupH;
    if (infoArray != null) {
      infoContent = StringManager.wenZi(infoArray, this.POPUP_WIDTH - 6);
      this.POPUP_WIDTH = (short) popupW;
      int h = (short)(12 + Macro.FONTHEIGHT * infoContent.length);
      this.POPUP_HEIGHT = (short)(popupH > h ? popupH: h);
    }
    this.popupTable = new GridTable(popupPositionX, popupPositionY, this.POPUP_WIDTH, this.POPUP_HEIGHT, this.popupRow, this.popupCol, this.popupRowPercent, this.popupColPercent);
    popupPositionY += this.POPUP_HEIGHT;
  }
}