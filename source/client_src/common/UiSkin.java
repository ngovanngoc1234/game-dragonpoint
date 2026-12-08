package common;

import base.DCanvas;
import base.Macro;
import javax.microedition.lcdui.Graphics;

/**
 * Template giao dien "Long Tinh moi" (theo longtinh.net): khung go toi bo goc tren lop phu mo,
 * o trang bi do sam, o tui nau, o khoa, nut vang dong, nut dong do, bang chi tiet vat pham.
 * Cac menu dung chung cac ham nay de co cung mot phong cach.
 */
public final class UiSkin {

  // ---- bang mau ----
  public static final int PANEL = 0x46331F;        // nen khung chinh
  public static final int PANEL_EDGE = 0x5C4129;   // vien ngoai
  public static final int PANEL_HI = 0x3B2C1F;     // vien sang ben trong
  public static final int SECTION = 0x3A2A1A;      // nen khu vuc con (tui do)
  public static final int SLOT_EQUIP = 0x6B1A1C;   // o trang bi (do sam)
  public static final int SLOT_EQUIP_EDGE = 0xA33A2C;
  public static final int SLOT_BAG = 0x5A4228;     // o tui
  public static final int SLOT_BAG_EDGE = 0x5A4430;
  public static final int SLOT_LOCK = 0x4A3824;    // o khoa
  public static final int TEXT = 0xF1E4C8;         // chu kem
  public static final int TEXT_MUTED = 0xBFA98A;
  public static final int TEXT_GOLD = 0xF2C463;    // tieu de / ten
  public static final int BTN_TOP = 0xF0D28C;      // nut vang: tren
  public static final int BTN_BOTTOM = 0xC08C3E;   // nut vang: duoi
  public static final int BTN_EDGE = 0x7A5222;
  public static final int BTN_TEXT = 0x3A2410;
  public static final int CLOSE = 0xA3231E;
  public static final int FOCUS = 0xFFE08A;        // khung dang chon
  public static final int TIP_BG = 0x261C14;       // bang chi tiet
  public static final int TIP_EDGE = 0x8A6A3E;

  private static int[] dimRow;

  private UiSkin() {}

  /** Bat giao dien moi khi man hinh logic du rong (man hinh ngang / emulator lon). */
  /** Dung vien anh vang cho moi khung popup (tat = ve vien kieu cu). */
  public static boolean Hd_FRAME = true;

  public static boolean enabled() {
    return Macro.SCREEN_WIDTH >= 400 && Macro.SCREEN_HEIGHT >= 230;
  }

  /** Chu den (0) cua giao dien goc -> chu sang tren nen toi. */
  public static int ink(int c) {
    return c == 0 && enabled() ? TEXT : c;
  }

  private static Graphics g() {
    return DCanvas.gameG;
  }

  /** Lop phu den trong suot len canh game phia sau (alpha 0-255). */
  public static void dim(int alpha) {
    glass(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, 0x000000, alpha);
  }

  /** Vien anh vang goc hoa van (assets-hd/ui/frame_gold.png, ban HD); false neu khong co anh. */
  public static boolean goldFrame(int x, int y, int w, int h, int corner) {
    return part(corner >= 28 ? "frame" : "panel", x, y, w, h);
  }

  /** Ve mot phan giao dien theo bo theme (assets-hd/ui/<bo>/theme.properties); false = ve kieu cu. */
  public static boolean part(String name, int x, int y, int w, int h) {
    if (!Hd_FRAME || noTheme) return false;
    try {
      return g().part(name, x, y, w, h);
    } catch (Throwable t) {
      noTheme = true;   // may J2ME that: Graphics khong co part() -> ve bang skin anh / code
      return false;
    }
  }

  private static boolean noTheme = false;

  /** Mau theo theme (color.<key>), khong co thi def. */
  public static int themeColor(String key, int def) {
    if (noTheme) return def;
    try {
      return g().themeColor(key, def);
    } catch (Throwable t) {
      noTheme = true;
      return def;
    }
  }

  /** Vien o do kieu go (assets-hd/ui/slot.png) phu len o da to nen. */
  private static void slotRim(int x, int y, int s) {
    if (s >= 16) part("slot", x, y, s, s);
  }

  // ======================= skin anh 9 manh (/uiskin/*.png) cho ban J2ME =======================
  // Ten anh + do day vien. Thieu anh / loi nap / dang chay client co theme -> ve nhu cu. Sinh lai anh: tools/gen_uiskin.py
  private static final String[] NINE_NAME = { "panel", "frame", "slot" };
  private static final int[] NINE_BORDER = { 16, 10, 5 };
  private static final javax.microedition.lcdui.Image[] nineImg = new javax.microedition.lcdui.Image[3];
  private static final boolean[] nineTried = new boolean[3];
  /** Dat true de tat skin anh (ve bang code nhu cu), vd de so sanh. */
  public static boolean skinOff = false;
  static final int NINE_PANEL = 0, NINE_FRAME = 1, NINE_SLOT = 2;

  private static int themeRt = -1;

  /** Client HD / di dong co bo theme rieng (lt.hd.Theme, assets-hd/ui) -> de theme ve, skin anh chi dung cho J2ME. */
  private static boolean themeRuntime() {
    if (themeRt < 0) {
      try {
        Class.forName("lt.hd.Theme");
        themeRt = 1;
      } catch (Throwable t) {
        themeRt = 0;
      }
    }
    return themeRt == 1;
  }

  private static javax.microedition.lcdui.Image nineImage(int k) {
    if (skinOff || themeRuntime()) return null;
    if (!nineTried[k]) {
      nineTried[k] = true;
      try {
        java.io.InputStream in = UiSkin.class.getResourceAsStream("/uiskin/" + NINE_NAME[k] + ".png");
        if (in != null) {
          try {
            nineImg[k] = javax.microedition.lcdui.Image.createImage(in);
          } finally {
            in.close();
          }
        }
      } catch (Throwable t) {
        nineImg[k] = null;
      }
    }
    return nineImg[k];
  }

  /** Ve anh 9 manh k phu vung (x,y,w,h): goc giu nguyen, canh va giua lap lai. false neu khong co anh. */
  static boolean nine(int k, int x, int y, int w, int h) {
    javax.microedition.lcdui.Image im = nineImage(k);
    if (im == null) return false;
    int b = NINE_BORDER[k];
    if (w < 2 * b || h < 2 * b) return false;
    Graphics g = g();
    int iw = im.getWidth(), ih = im.getHeight();
    int cw = iw - 2 * b, ch = ih - 2 * b;          // canh manh giua trong anh
    int mw = w - 2 * b, mh = h - 2 * b;            // canh vung giua can phu
    // 4 goc
    g.drawRegion(im, 0, 0, b, b, 0, x, y, Graphics.TOP | Graphics.LEFT);
    g.drawRegion(im, iw - b, 0, b, b, 0, x + w - b, y, Graphics.TOP | Graphics.LEFT);
    g.drawRegion(im, 0, ih - b, b, b, 0, x, y + h - b, Graphics.TOP | Graphics.LEFT);
    g.drawRegion(im, iw - b, ih - b, b, b, 0, x + w - b, y + h - b, Graphics.TOP | Graphics.LEFT);
    // canh tren / duoi
    for (int dx = 0; dx < mw; dx += cw) {
      int pw = Math.min(cw, mw - dx);
      g.drawRegion(im, b, 0, pw, b, 0, x + b + dx, y, Graphics.TOP | Graphics.LEFT);
      g.drawRegion(im, b, ih - b, pw, b, 0, x + b + dx, y + h - b, Graphics.TOP | Graphics.LEFT);
    }
    // canh trai / phai
    for (int dy = 0; dy < mh; dy += ch) {
      int ph = Math.min(ch, mh - dy);
      g.drawRegion(im, 0, b, b, ph, 0, x, y + b + dy, Graphics.TOP | Graphics.LEFT);
      g.drawRegion(im, iw - b, b, b, ph, 0, x + w - b, y + b + dy, Graphics.TOP | Graphics.LEFT);
    }
    // giua
    for (int dy = 0; dy < mh; dy += ch) {
      int ph = Math.min(ch, mh - dy);
      for (int dx = 0; dx < mw; dx += cw) {
        int pw = Math.min(cw, mw - dx);
        g.drawRegion(im, b, b, pw, ph, 0, x + b + dx, y + b + dy, Graphics.TOP | Graphics.LEFT);
      }
    }
    return true;
  }

  /** Khung chinh bo goc. */
  public static void panel(int x, int y, int w, int h) {
    Graphics g = g();
    if (Hd_FRAME && Math.min(w, h) >= 40) {
      g.setColor(0x000000);
      g.fillRect(x + 3, y + 4, w, h);                       // bong do
      vGradient(x, y, w, h, themeColor("bg_top", 0x4E3722), themeColor("bg_bottom", 0x33241A));
      if (goldFrame(x, y, w, h, 22)) return;
    }
    if (nineImage(NINE_PANEL) != null && w >= 32 && h >= 32) {
      g.setColor(0x000000);
      g.fillRoundRect(x + 2, y + 3, w, h, 14, 14);          // bong do
      if (nine(NINE_PANEL, x, y, w, h)) return;
    }
    g.setColor(0x000000);
    g.fillRoundRect(x + 2, y + 3, w, h, 14, 14);          // bong do
    g.setColor(PANEL_EDGE);
    g.fillRoundRect(x, y, w, h, 14, 14);
    g.setColor(PANEL);
    g.fillRoundRect(x + 2, y + 2, w - 4, h - 4, 12, 12);
    g.setColor(PANEL_HI);
    g.drawRoundRect(x + 3, y + 3, w - 7, h - 7, 10, 10);
  }

  /** Khu vuc con (nen toi hon, vien manh). */
  public static void section(int x, int y, int w, int h) {
    if (nine(NINE_FRAME, x, y, w, h)) return;
    Graphics g = g();
    g.setColor(SECTION);
    g.fillRoundRect(x, y, w, h, 8, 8);
    if (Math.min(w, h) >= 24 && part("section", x, y, w, h)) return;
    g.setColor(PANEL_HI);
    g.drawRoundRect(x, y, w - 1, h - 1, 8, 8);
  }

  /** O trang bi do sam (giong mau). quality < 0 = trong. */
  public static void equipSlot(int x, int y, int s, int qualityColor, boolean focus) {
    Graphics g = g();
    g.setColor(0x140C08);
    g.fillRect(x + 1, y + 1, s, s);
    g.setColor(SLOT_EQUIP_EDGE);
    g.fillRect(x, y, s, s);
    g.setColor(SLOT_EQUIP);
    g.fillRect(x + 1, y + 1, s - 2, s - 2);
    slotRim(x, y, s);
    if (qualityColor >= 0) {
      g.setColor(qualityColor);
      g.drawRect(x + 1, y + 1, s - 3, s - 3);
    }
    if (focus) focus(x, y, s, s);
  }

  /** O tui do. */
  public static void bagSlot(int x, int y, int s, int qualityColor, boolean focus) {
    if (qualityColor < 0 && nine(NINE_SLOT, x, y, s, s)) {   // o trong: anh o lom
      if (focus) focus(x, y, s, s);
      return;
    }
    Graphics g = g();
    g.setColor(SLOT_BAG_EDGE);
    g.fillRect(x, y, s, s);
    g.setColor(qualityColor >= 0 ? darken(qualityColor) : SLOT_BAG);
    g.fillRect(x + 1, y + 1, s - 2, s - 2);
    slotRim(x, y, s);
    if (qualityColor >= 0) {
      g.setColor(qualityColor);
      g.drawRect(x + 1, y + 1, s - 3, s - 3);
    }
    if (focus) focus(x, y, s, s);
  }

  /** O khoa co gia mo (Xu) chu nho o duoi, nhu ban web. */
  public static void lockedSlot(int x, int y, int s, int price) {
    lockedSlot(x, y, s);
    if (price <= 0) return;
    String t = price + " Xu";
    smallCenterText(t, x, y + s - (int) (Macro.FONTHEIGHT * 0.7) - 2, s, (int) (Macro.FONTHEIGHT * 0.7), 0xC9B48A, 0.62);
  }

  /** O tui chua mo: o khoa. */
  public static void lockedSlot(int x, int y, int s) {
    Graphics g = g();
    g.setColor(SLOT_BAG_EDGE);
    g.drawRect(x, y, s - 1, s - 1);
    g.setColor(SLOT_LOCK);
    g.fillRect(x + 1, y + 1, s - 2, s - 2);
    slotRim(x, y, s);
    int cx = x + (s >> 1), cy = y + (s >> 1);
    g.setColor(0x8C7658);
    g.drawArc(cx - 3, cy - 6, 6, 7, 0, 180);              // quai khoa
    g.fillRect(cx - 4, cy - 2, 9, 7);                       // than khoa
    g.setColor(SLOT_LOCK);
    g.fillRect(cx, cy + 1, 1, 2);                           // lo khoa
  }

  /** Khung dang chon nhap nhay nhe. */
  public static void focus(int x, int y, int w, int h) {
    Graphics g = g();
    boolean on = (System.currentTimeMillis() / 350) % 2 == 0;
    g.setColor(on ? FOCUS : 0xD9A441);
    g.drawRect(x - 1, y - 1, w + 1, h + 1);
    g.drawRect(x - 2, y - 2, w + 3, h + 3);
  }

  /** Nut vang dong bo goc voi chu nau. */
  public static int buttonWidth(String label) {
    if (label == null) return 0;
    return Math.max(Macro.FONTHEIGHT + 4, Macro.font.stringWidth(label) + 18);
  }

  /** He so chu tren nut (nut gon). */
  public static final double BTN_K = 0.82;

  /** Nut rong het vung cho (vd Ky nang / Thien Thu trong tui), van thap va chu nho. */
  public static void buttonWide(int x, int y, int w, int h, String label, boolean pressed) {
    button(x, y, w, h, label, pressed, true);
  }

  public static void button(int x, int y, int w, int h, String label, boolean pressed) {
    button(x, y, w, h, label, pressed, false);
  }

  private static void button(int x, int y, int w, int h, String label, boolean pressed, boolean wide) {
    // nut gon: thap hon, chu nho hon; van dat giua vung (x,y,w,h) nen vung bam cua noi goi khong doi
    int hh = Math.min(h, (int) (Macro.FONTHEIGHT * BTN_K) + 8);
    y += (h - hh) >> 1;
    h = hh;
    if (label != null && !wide) {
      int fittedWidth = Math.min(w, (int) (Macro.font.stringWidth(label) * BTN_K) + 16);
      x += (w - fittedWidth) >> 1;
      w = fittedWidth;
    }
    if (w <= 0 || h <= 0) return;
    Graphics g = g();
    if (part(pressed ? "button_pressed" : "button", x, y, w, h)) {
      smallCenterText(label, x, y, w, h, themeColor("button_text", BTN_TEXT), BTN_K);
      return;
    }
    g.setColor(BTN_EDGE);
    g.fillRoundRect(x, y, w, h, 8, 8);
    int top = pressed ? BTN_BOTTOM : BTN_TOP;
    int bottom = pressed ? BTN_TOP : BTN_BOTTOM;
    int ih = h - 2;
    for (int i = 0; i < ih; i++) {
      g.setColor(mix(top, bottom, i, ih));
      int inset = (i < 2 || i > ih - 3) ? 2 : 1;
      g.drawLine(x + inset, y + 1 + i, x + w - 1 - inset, y + 1 + i);
    }
    g.setColor(0xFFF1C8);
    g.drawLine(x + 4, y + 1, x + w - 5, y + 1);
    smallCenterText(label, x, y, w, h, BTN_TEXT, BTN_K);
  }

  /** Chu nho (he so k) dat giua vung; ban khong ho tro phong thi ve co thuong. */
  public static void smallCenterText(String s, int x, int y, int w, int h, int color, double k) {
    if (s == null) return;
    Graphics g = g();
    int cx = g.getClipX(), cy = g.getClipY(), cw = g.getClipWidth(), ch = g.getClipHeight();
    if (!base.HdWorld.boxBegin(g, x, y, w, h, k)) {
      // khong thu nho duoc chu (J2ME): bo phan sau dau cach neu tran o (vd "200 Xu" -> "200")
      int sp = s.lastIndexOf(' ');
      if (sp > 0 && Macro.font.stringWidth(s) > w - 2) s = s.substring(0, sp);
      centerText(s, x, y, w, h, color);
      return;
    }
    try {
      centerText(s, 0, 0, (int) (w / k), (int) (h / k), color);
    } finally {
      base.HdWorld.boxEnd(g);
      g.setClip(cx, cy, cw, ch);
    }
  }

  /** Nut dong (x) do. */
  public static void closeButton(int x, int y, int s) {
    Graphics g = g();
    g.setColor(0x5A100C);
    g.fillRoundRect(x, y, s, s, 5, 5);
    g.setColor(CLOSE);
    g.fillRoundRect(x + 1, y + 1, s - 2, s - 2, 4, 4);
    g.setColor(0xF6E2C2);
    int p = s / 4 + 1;
    g.drawLine(x + p, y + p, x + s - 1 - p, y + s - 1 - p);
    g.drawLine(x + p + 1, y + p, x + s - p, y + s - 1 - p);
    g.drawLine(x + s - 1 - p, y + p, x + p, y + s - 1 - p);
    g.drawLine(x + s - p, y + p, x + p + 1, y + s - 1 - p);
  }

  /** Dong ke ngang mo (phan cach). */
  public static void divider(int x, int y, int w) {
    Graphics g = g();
    g.setColor(PANEL_EDGE);
    g.drawLine(x, y, x + w - 1, y);
  }

  public static void text(String s, int x, int y, int color) {
    if (s == null) return;
    Graphics g = g();
    g.setColor(color);
    g.drawString(s, x, y, Graphics.TOP | Graphics.LEFT);
  }

  public static void textRight(String s, int right, int y, int color) {
    if (s == null) return;
    Graphics g = g();
    g.setColor(color);
    g.drawString(s, right, y, Graphics.TOP | Graphics.RIGHT);
  }

  public static void centerText(String s, int x, int y, int w, int h, int color) {
    if (s == null) return;
    Graphics g = g();
    int tw = Macro.font.stringWidth(s);
    g.setColor(color);
    g.drawString(s, x + ((w - tw) >> 1), y + ((h - Macro.FONTHEIGHT) >> 1), Graphics.TOP | Graphics.LEFT);
  }

  /** Dong tien vang nho. */
  public static void coin(int x, int y, int d) {
    Graphics g = g();
    g.setColor(0x8A5A1C);
    g.fillArc(x, y, d, d, 0, 360);
    g.setColor(0xF2C463);
    g.fillArc(x + 1, y + 1, d - 2, d - 2, 0, 360);
    g.setColor(0xB8862F);
    g.fillRect(x + (d >> 1) - 1, y + (d >> 1) - 1, 3, 3);
  }

  /**
   * Bang chi tiet vat pham: dong 0 = ten (mau pham chat), dong 1.. = noi dung.
   * Dong bat dau bang "--" ve thanh duong ke.
   */
  public static void tooltip(int x, int y, int w, String[] lines, int titleColor) {
    if (lines == null || lines.length == 0) return;
    Graphics g = g();
    int lh = Macro.FONTHEIGHT + 1;
    int h = 8 + lines.length * lh;
    if (x + w > Macro.SCREEN_WIDTH - 2) x = Macro.SCREEN_WIDTH - 2 - w;
    if (y + h > Macro.SCREEN_HEIGHT - 2) y = Macro.SCREEN_HEIGHT - 2 - h;
    if (x < 2) x = 2;
    if (y < 2) y = 2;
    g.setColor(0x000000);
    g.fillRect(x + 2, y + 2, w, h);
    g.setColor(TIP_EDGE);
    g.fillRect(x, y, w, h);
    g.setColor(TIP_BG);
    g.fillRect(x + 1, y + 1, w - 2, h - 2);
    for (int i = 0; i < lines.length; i++) {
      String s = lines[i];
      if (s == null) continue;
      int ly = y + 4 + i * lh;
      if (s.startsWith("--")) {
        g.setColor(PANEL_EDGE);
        g.drawLine(x + 4, ly + (lh >> 1), x + w - 5, ly + (lh >> 1));
        continue;
      }
      int c = i == 0 ? titleColor : (i == 1 ? TEXT_MUTED : TEXT);
      if (s.indexOf('+') >= 0 && i > 0) c = TEXT_GOLD;
      if (s.startsWith("-") && i > 0 && s.length() > 1 && s.charAt(1) != '-') c = 0xE0786A;
      text(s, x + 5, ly, c);
    }
  }

  /** Do rong bang chi tiet kieu moi (dong co ky tu kieu o dau). */
  public static int tooltipRichWidth(String[] lines, javax.microedition.lcdui.Image icon) {
    int w = Math.max(190, Macro.FONTHEIGHT * 12);
    w = Math.max(w, 6 * (gemCell() + 4) + 20);
    int iconW = icon != null ? Math.max(36, icon.getWidth() * 2 + 8) : 0;
    for (int i = 0; lines != null && i < lines.length; i++) {
      String s = lines[i];
      if (s == null || s.length() < 2 || s.charAt(0) == 'G') continue;
      int tw = Macro.font.stringWidth(s.substring(1)) + 20 + (i < 2 ? iconW : 0);
      if (tw > w) w = tw;
    }
    return w;
  }

  /**
   * Bang chi tiet vat pham kieu web: ten mau pham chat + icon goc phai, hang lo kham, chi so vang,
   * khoi phan cach bang duong ke. Ky tu dau moi dong: T ten, Q pham chat, S chi so, N thuong, M mo, R do,
   * G lo kham ("G6,4"), "-" duong ke.
   */
  /** Chieu cao bang chi tiet (de quyet dinh co can chia 2 cot). */
  public static int tooltipRichHeight(int w, String[] lines, javax.microedition.lcdui.Image icon) {
    if (lines == null || lines.length == 0) return 0;
    int fh = Macro.FONTHEIGHT;
    int lh = fh;
    int gemD = gemCell();
    int h = 10;
    for (int i = 0; i < lines.length; i++) {
      String s = lines[i];
      if (s == null || s.length() == 0) continue;
      char k = s.charAt(0);
      if (k == '-') h += 7;
      else if (k == 'G') h += gemsRows(s, w) * (gemD + 4) + 6;
      else h += lh;
    }
    int iconBox = icon != null ? Math.max(34, icon.getWidth() * 2 + 6) : 0;
    h = Math.max(h, iconBox + 14);
    for (int i = 0; icon != null && i < lines.length; i++) {
      if (lines[i] != null && lines[i].length() > 0 && lines[i].charAt(0) == 'G') {
        int before = 6;
        for (int j = 0; j < i; j++) before += lines[j] != null && lines[j].length() > 0 && lines[j].charAt(0) == '-' ? 7 : lh;
        if (iconBox + 12 > before) h += iconBox + 12 - before;
        break;
      }
    }
    return h;
  }

  public static void tooltipRich(int x, int y, int w, String[] lines, int titleColor, javax.microedition.lcdui.Image icon) {
    if (lines == null || lines.length == 0) return;
    Graphics g = g();
    int fh = Macro.FONTHEIGHT;
    int lh = fh;
    int gemD = gemCell();
    int h = tooltipRichHeight(w, lines, icon);
    int iconBox = icon != null ? Math.max(34, icon.getWidth() * 2 + 6) : 0;
    if (x + w > Macro.SCREEN_WIDTH - 2) x = Macro.SCREEN_WIDTH - 2 - w;
    if (y + h > Macro.SCREEN_HEIGHT - 2) y = Macro.SCREEN_HEIGHT - 2 - h;
    if (x < 2) x = 2;
    if (y < 2) y = 2;
    // khung: bong, vien dong, nen go toi, vach sang ben trong
    glass(x + 3, y + 4, w, h, 0x000000, 120);
    g.setColor(0x5C4129);
    g.fillRect(x, y, w, h);
    g.setColor(0x1E1610);
    g.fillRect(x + 1, y + 1, w - 2, h - 2);
    g.setColor(0x3B2C1F);
    g.drawRect(x + 2, y + 2, w - 5, h - 5);
    // dai mau pham chat sau ten

    if (icon != null) {
      int bx = x + w - iconBox - 8, by = y + 8;
      equipSlot(bx, by, iconBox, titleColor == TEXT ? -1 : titleColor, false);
      base.HdWorld.drawIcon(g, icon, bx, by, iconBox, icon.getWidth() * 2);
    }
    int cy = y + 6;
    int tx = x + 10;
    for (int i = 0; i < lines.length; i++) {
      String s = lines[i];
      if (s == null || s.length() == 0) continue;
      char k = s.charAt(0);
      String t = s.substring(1);
      if (k == '-') {
        if (i > 0 && cy < y + iconBox + 10 && icon != null) cy = Math.max(cy, y + iconBox + 6);
        g.setColor(0x3A2B1D);   // vach mo, nhu ban web
        g.drawLine(x + 10, cy + 3, x + w - 11, cy + 3);
        cy += 7;
        continue;
      }
      if (k == 'G') {
        // 1 lo = 1 vien da theo dung trang thai; 6 vien moi hang nhu bang trang bi trong game
        if (icon != null) cy = Math.max(cy, y + iconBox + 12);
        cy += 3;
        for (int j = 0; j < t.length(); j++) {
          int gx = tx + (j % 6) * (gemD + 4);
          int gy = cy + (j / 6) * (gemD + 4);
          gemState(gx, gy, gemD, t.charAt(j) - '0', j);
        }
        cy += gemsRows(s, w) * (gemD + 4) + 3;
        continue;
      }
      int c;
      switch (k) {
      case 'T': c = titleColor; break;
      case 'Q': c = TEXT_MUTED; break;
      case 'S': c = TEXT_GOLD; break;
      case 'M': c = 0xA8977C; break;
      case 'R': c = 0xE0614F; break;
      case 'E': c = 0x6FD67A; break;      // bo trang bi
      case 'H': c = 0xB59A6E; break;      // tieu de muc
      default: c = TEXT; break;
      }
      if (k == 'T') shadowText(t, tx, cy, c);
      else text(t, tx, cy, c);
      cy += lh;
    }
  }

  private static int gemsRows(String s, int w) {
    return Math.max(1, (s.length() - 1 + 5) / 6);
  }

  /** Kich thuoc o da trong bang chi tiet (lon theo co chu). */
  public static int gemCell() {
    return Math.max(22, Math.min(28, Macro.FONTHEIGHT + 4));   // anh goc 22x22
  }

  /**
   * Ve 1 lo kham theo trang thai (IDefines.HOLE_STATE): 0 chua duc lo, 1 lo trong, 2 da vo, 3 da hoan chinh,
   * 4 da phat sang (xanh sang + lap lanh). Moi vien da phat sang ve thanh 1 vien da sang rieng.
   */
  private static means.QSprite gemBase, gemGlow;
  private static boolean gemSpriteFailed;
  private static long gemTick = -1;

  /** Ve lo kham bang dung anh goc cua game (ingame/inlayui) nhu man hinh khảm đá; that bai thi tra false. */
  private static boolean gemSprite(Graphics g, int cx, int cy, int state) {
    if (gemSpriteFailed || state <= 0) return false;   // chua duc lo: anh goc khong co o tron -> ve o mo
    try {
      if (gemBase == null) {
        gemBase = means.ImageManager.loadSpriteById(1, means.ImageManager.EncodespriteId("inlayui", "0inlayui"), "inlayui", "inlayui", "ingame");
        gemGlow = means.ImageManager.loadSpriteById(1, means.ImageManager.EncodespriteId("inlayui", "1inlayui"), "inlayui", "inlayui", "ingame");
        if (gemBase == null || gemGlow == null) { gemSpriteFailed = true; return false; }
        gemGlow.setAnimation(4);
      }
      if (state >= 2) gemBase.drawAnimationFrame(g, 1, 0, cx, cy);   // nen o da
      if (state == 4) {
        long f = base.DCanvas.frameCount;
        if (f != gemTick) { gemTick = f; gemGlow.update(); }
        gemGlow.drawAnimation(g, cx, cy);                         // vien da phat sang (co lap lanh)
      } else {
        gemBase.drawAnimationFrame(g, state, 0, cx, cy);
      }
      return true;
    } catch (Throwable t) {
      gemSpriteFailed = true;
      return false;
    }
  }

  public static void gemState(int x, int y, int d, int state, int index) {
    Graphics g = g();
    if (gemSprite(g, x + d / 2, y + d / 2, state)) return;
    // o tron
    g.setColor(0x0B0806);
    g.fillArc(x, y, d, d, 0, 360);
    g.setColor(state == 0 ? 0x241A12 : 0x2E2218);
    g.fillArc(x + 1, y + 1, d - 2, d - 2, 0, 360);
    g.setColor(state == 0 ? 0x3A2B1E : 0x6A5038);
    g.drawArc(x + 1, y + 1, d - 3, d - 3, 0, 360);
    if (state <= 1) {
      if (state == 1) {   // lo trong: vong toi ben trong
        g.setColor(0x120D09);
        g.fillArc(x + d / 4, y + d / 4, d / 2, d / 2, 0, 360);
      }
      return;
    }
    int cx = x + d / 2;
    int top = y + d * 24 / 100, gird = y + d * 42 / 100, bot = y + d * 82 / 100;
    int hw = d * 32 / 100, tw = d * 17 / 100;
    int crown, left, right, table;
    if (state == 4) { crown = 0x9CF2FF; left = 0x27B8E6; right = 0x0E86BF; table = 0xE9FFFF; }
    else if (state == 3) { crown = 0x6FB9E0; left = 0x2F7FB4; right = 0x1D5A8A; table = 0xB8E4FA; }
    else { crown = 0x8C969E; left = 0x5E6870; right = 0x434B52; table = 0xB4BCC2; }
    if (state == 4) {   // quang sang quanh vien da
      g.setColor(0x1E6F8E);
      g.drawArc(x + 2, y + 2, d - 5, d - 5, 0, 360);
    }
    // than duoi (2 nua sang/toi) + mat tren
    g.setColor(left);
    g.fillTriangle(cx - hw, gird, cx, gird, cx, bot);
    g.setColor(right);
    g.fillTriangle(cx, gird, cx + hw, gird, cx, bot);
    g.setColor(crown);
    g.fillTriangle(cx - hw, gird, cx - tw, top, cx + tw, top);
    g.fillTriangle(cx - hw, gird, cx + tw, top, cx + hw, gird);
    g.setColor(table);
    g.fillTriangle(cx - tw, top, cx + tw, top, cx, gird);
    if (state == 2) {   // da vo: vet nut
      g.setColor(0x1A1410);
      g.drawLine(cx - hw / 2, gird - 1, cx + 1, gird + (bot - gird) / 2);
      g.drawLine(cx + 1, gird + (bot - gird) / 2, cx - 1, bot - 2);
      return;
    }
    if (state == 4) {   // lap lanh: moi vien sang lech nhip mot chut
      long f = base.DCanvas.frameCount + index * 3;
      int phase = (int) (f % 12);
      if (phase < 6) {
        int sx = cx - hw / 2 + 1, sy = top + 1, r = phase < 3 ? phase + 1 : 6 - phase;
        g.setColor(0xFFFFFF);
        g.drawLine(sx - r, sy, sx + r, sy);
        g.drawLine(sx, sy - r, sx, sy + r);
      }
    }
  }

  /** O kham ngoc: tron, da kham = ngoc xanh lap lanh, trong = lo toi. */
  public static void gem(int x, int y, int d, boolean filled) {
    Graphics g = g();
    g.setColor(0x0E0A07);
    g.fillArc(x, y, d, d, 0, 360);
    g.setColor(filled ? 0x2A9CC8 : 0x3A2B1E);
    g.fillArc(x + 1, y + 1, d - 2, d - 2, 0, 360);
    if (filled) {
      g.setColor(0x7FE3FF);
      g.fillArc(x + 2, y + 2, d - 5, d - 5, 90, 180);
      g.setColor(0xFFFFFF);
      g.fillRect(x + d / 3, y + d / 3, 2, 2);
    } else {
      g.setColor(0x6A5038);
      g.drawArc(x + 1, y + 1, d - 3, d - 3, 0, 360);
    }
  }

  public static int tooltipWidth(String[] lines, int min) {
    int w = min;
    if (lines != null) {
      for (int i = 0; i < lines.length; i++) {
        if (lines[i] != null) w = Math.max(w, Macro.font.stringWidth(lines[i]) + 12);
      }
    }
    return w;
  }

  // ======================= nen / khung dung chung cho cac menu kieu cu =======================

  /** To doc chuyen mau tu tren xuong (theo dai 2 diem cho nhanh). */
  public static void vGradient(int x, int y, int w, int h, int top, int bottom) {
    Graphics g = g();
    for (int i = 0; i < h; i += 2) {
      g.setColor(mix(top, bottom, i, Math.max(1, h)));
      g.fillRect(x, y + i, w, Math.min(2, h - i));
    }
  }

  /** Nen toan man hinh cho menu: go toi chuyen mau, vien dong 2 lop, hoa van goc. */
  public static void screenBackground(int x, int y, int w, int h) {
    if (nine(NINE_PANEL, x, y, w, h)) return;
    Graphics g = g();
    vGradient(x, y, w, h, themeColor("bg_top", 0x4E3722), themeColor("bg_bottom", 0x33241A));
    if (Hd_FRAME && goldFrame(x, y, w, h, 28)) return;
    g.setColor(0x0A0604);
    g.drawRect(x, y, w - 1, h - 1);
    g.setColor(0x7A5A34);
    g.drawRect(x + 2, y + 2, w - 5, h - 5);
    g.setColor(0x3B2C1F);
    g.drawRect(x + 4, y + 4, w - 9, h - 9);
    cornerOrnament(x + 2, y + 2, 1, 1);
    cornerOrnament(x + w - 3, y + 2, -1, 1);
    cornerOrnament(x + 2, y + h - 3, 1, -1);
    cornerOrnament(x + w - 3, y + h - 3, -1, -1);
  }

  /** Hoa van goc nho (hinh thoi vang). dx/dy = huong vao trong. */
  private static void cornerOrnament(int x, int y, int dx, int dy) {
    Graphics g = g();
    g.setColor(0xC8923F);
    for (int i = 0; i < 9; i++) {
      g.drawLine(x, y + dy * i, x + dx * (8 - i), y + dy * i);
    }
    g.setColor(0xF2C463);
    g.fillRect(x + dx * 2 - (dx < 0 ? 1 : 0), y + dy * 2 - (dy < 0 ? 1 : 0), 2, 2);
  }

  /** Bang ten (tieu de) tren cung menu: dai do ruou, vien vang, chu vang co bong, hai hinh thoi hai ben. */
  public static void titlePlate(int x, int y, int w, int h, String title) {
    Graphics g = g();
    if (part("banner", x, y, w, h)) {
      if (title != null) {
        int tw = Macro.font.stringWidth(title);
        shadowText(title, x + ((w - tw) >> 1), y + ((h - Macro.FONTHEIGHT) >> 1), TEXT_GOLD);
      }
      return;
    }
    g.setColor(0x0A0604);
    g.fillRoundRect(x + 1, y + 2, w, h, 10, 10);
    g.setColor(0xC8923F);
    g.fillRoundRect(x, y, w, h, 10, 10);
    vGradientRound(x + 2, y + 2, w - 4, h - 4, 0x8E2A1E, 0x4E120C);
    g.setColor(0xF2C463);
    g.drawLine(x + 8, y + 2, x + w - 9, y + 2);
    int cy = y + (h >> 1);
    diamondMark(x - 4, cy, 7);
    diamondMark(x + w + 4, cy, 7);
    if (title != null) {
      int tw = Macro.font.stringWidth(title);
      shadowText(title, x + ((w - tw) >> 1), y + ((h - Macro.FONTHEIGHT) >> 1), TEXT_GOLD);
    }
  }

  private static void vGradientRound(int x, int y, int w, int h, int top, int bottom) {
    Graphics g = g();
    for (int i = 0; i < h; i++) {
      g.setColor(mix(top, bottom, i, Math.max(1, h)));
      int inset = i < 2 || i > h - 3 ? 3 : (i < 4 || i > h - 5 ? 1 : 0);
      g.drawLine(x + inset, y + i, x + w - 1 - inset, y + i);
    }
  }

  private static void diamondMark(int cx, int cy, int r) {
    Graphics g = g();
    g.setColor(0x7A5222);
    g.fillTriangle(cx - r, cy, cx, cy - r, cx + r, cy);
    g.fillTriangle(cx - r, cy, cx, cy + r, cx + r, cy);
    g.setColor(0xF2C463);
    g.fillTriangle(cx - r + 2, cy, cx, cy - r + 2, cx + r - 2, cy);
    g.fillTriangle(cx - r + 2, cy, cx, cy + r - 2, cx + r - 2, cy);
  }

  /** Khung noi dung chinh cua menu: nen toi hon, vien dong mong, bo goc. */
  public static void contentFrame(int x, int y, int w, int h, boolean titleBand) {
    Graphics g = g();
    if (nineImage(NINE_FRAME) != null && w >= 20 && h >= 20) {
      g.setColor(0x0A0604);
      g.fillRoundRect(x, y + 1, w, h, 10, 10);
      if (nine(NINE_FRAME, x, y, w, h)) {
        if (titleBand) vGradient(x + 4, y + 4, w - 8, Macro.FONTHEIGHT + 6, 0x5A1A12, 0x34100A);
        return;
      }
    }
    g.setColor(0x0A0604);
    g.fillRoundRect(x, y + 1, w, h, 10, 10);
    g.setColor(0x6A4A2E);
    g.fillRoundRect(x, y, w, h, 10, 10);
    g.setColor(0x4A3826);
    g.fillRoundRect(x + 1, y + 1, w - 2, h - 2, 9, 9);
    if (!(Math.min(w, h) >= 24 && part("section", x, y, w, h))) {
      g.setColor(0x34261A);
      g.drawRoundRect(x + 3, y + 3, w - 7, h - 7, 7, 7);
    }
    if (titleBand) {
      vGradient(x + 4, y + 4, w - 8, Macro.FONTHEIGHT + 6, 0x5A1A12, 0x34100A);
    }
  }

  /** Dong dang chon trong danh sach: dai do chuyen mau, vien vang, vach sang ben trai. */
  public static void selectRow(int x, int y, int w, int h) {
    Graphics g = g();
    if (part("select", x, y, w, h)) return;
    g.setColor(0xC8923F);
    g.fillRoundRect(x, y, w, h, 6, 6);
    vGradientRound(x + 1, y + 1, w - 2, h - 2, 0x7E2A1C, 0x4A160E);
    g.setColor(0xF2C463);
    g.fillRect(x + 2, y + 3, 2, Math.max(1, h - 6));
  }

  /** Bong bong loi thoai NPC: nen go toi, vien vang, duoi nhon chi ve phia NPC (ben trai). */
  public static void speechBubble(int x, int y, int w, int h, boolean tail) {
    Graphics g = g();
    if (tail) {
      int ty = y + Math.min(h >> 1, 18);
      g.setColor(0xC8923F);
      g.fillTriangle(x - 11, ty, x + 2, ty - 7, x + 2, ty + 7);
      g.setColor(0x56432E);
      g.fillTriangle(x - 8, ty, x + 3, ty - 5, x + 3, ty + 5);
    }
    g.setColor(0x0A0604);
    g.fillRoundRect(x + 2, y + 3, w, h, 14, 14);
    g.setColor(0xC8923F);
    g.fillRoundRect(x, y, w, h, 14, 14);
    vGradientRound(x + 2, y + 2, w - 4, h - 4, 0x56432E, 0x3E2E1F);
    g.setColor(0x5C4129);
    g.drawRoundRect(x + 4, y + 4, w - 9, h - 9, 10, 10);
  }

  // ======================= cac thanh phan cho HUD man hinh chinh =======================

  private static final java.util.Hashtable glassTiles = new java.util.Hashtable();
  private static final int GT_W = 64, GT_H = 16;

  /** O PNG trong suot dung san (khong dung drawRGB alpha: mot so emulator ve thanh mau den). */
  private static javax.microedition.lcdui.Image glassTile(int c) {
    Integer key = new Integer(c);
    javax.microedition.lcdui.Image im = (javax.microedition.lcdui.Image) glassTiles.get(key);
    if (im == null) {
      int[] p = new int[GT_W * GT_H];
      for (int i = 0; i < p.length; i++) p[i] = c;
      im = base.PngImage.create(p, GT_W, GT_H);
      if (glassTiles.size() > 64) glassTiles.clear();
      glassTiles.put(key, im);
    }
    return im;
  }

  // o trong suot lon o do phan giai that (che do HD), it lenh ve hon
  private static final java.util.Hashtable realTiles = new java.util.Hashtable();
  private static final int RT_W = 256, RT_H = 64;

  private static javax.microedition.lcdui.Image realTile(int c) {
    Integer key = new Integer(c);
    javax.microedition.lcdui.Image im = (javax.microedition.lcdui.Image) realTiles.get(key);
    if (im == null) {
      int[] p = new int[RT_W * RT_H];
      for (int i = 0; i < p.length; i++) p[i] = c;
      im = base.PngImage.create(p, RT_W, RT_H);
      if (realTiles.size() > 24) realTiles.clear();
      realTiles.put(key, im);
    }
    return im;
  }

  /**
   * Che do HD: lop giao dien duoc xoa bang mau khoa (= trong suot de lo ban do HD). Neu ve nen mo len lop do,
   * nen se tron voi mau khoa thanh mau tim dac che het ban do. Vi vay:
   *  - ve nen mo truc tiep len man hinh that (ban do HD da ve xong) -> trong suot that, mep min o do phan giai that;
   *  - nhung diem giao dien da ve san trong vung (ten quai, chu...) thi lam toi bang phan mem, giu mau khoa.
   * Tra ve false neu khong ap dung duoc (de ve theo cach cu).
   */
  private static boolean glassHd(Graphics g, int x, int y, int w, int h, int rgb, int alpha) {
    if (!base.ScreenScaler.isKeyed() || g != DCanvas.gameG) return false;
    javax.microedition.lcdui.Image buf = base.ScreenScaler.uiBuffer();
    Graphics scr = base.ScreenScaler.screen;
    int tx = g.getTranslateX(), ty = g.getTranslateY();
    // vung ve = hinh chu nhat giao vung cat hien tai (toa do bo dem)
    int x0 = Math.max(x, g.getClipX()) + tx;
    int y0 = Math.max(y, g.getClipY()) + ty;
    int x1 = Math.min(x + w, g.getClipX() + g.getClipWidth()) + tx;
    int y1 = Math.min(y + h, g.getClipY() + g.getClipHeight()) + ty;
    if (x0 < 0) x0 = 0;
    if (y0 < 0) y0 = 0;
    if (x1 > buf.getWidth()) x1 = buf.getWidth();
    if (y1 > buf.getHeight()) y1 = buf.getHeight();
    int rw = x1 - x0, rh = y1 - y0;
    if (rw <= 0 || rh <= 0) return true;
    int a = alpha & 0xFF;
    // 1) nen mo len man hinh that
    javax.microedition.lcdui.Image t = realTile((a << 24) | (rgb & 0xFFFFFF));
    int sx = base.ScreenScaler.offX + base.ScreenScaler.toReal(x0), sy = base.ScreenScaler.offY + base.ScreenScaler.toReal(y0);
    int sw = base.ScreenScaler.toReal(x1) - base.ScreenScaler.toReal(x0), sh = base.ScreenScaler.toReal(y1) - base.ScreenScaler.toReal(y0);
    scr.setClip(sx, sy, sw, sh);
    for (int yy = sy; yy < sy + sh; yy += RT_H) {
      for (int xx = sx; xx < sx + sw; xx += RT_W) {
        scr.drawImage(t, xx, yy, Graphics.TOP | Graphics.LEFT);
      }
    }
    scr.setClip(0, 0, 32767, 32767);
    // 2) lam toi cac diem giao dien da co trong vung (bo qua mau khoa)
    int[] px = new int[rw * rh];
    buf.getRGB(px, 0, rw, x0, y0, rw, rh);
    int key = base.ScreenScaler.KEY;
    int cr = (rgb >> 16) & 0xFF, cg = (rgb >> 8) & 0xFF, cb = rgb & 0xFF, na = 255 - a;
    boolean any = false;
    for (int i = 0; i < px.length; i++) {
      int p = px[i] & 0xFFFFFF;
      if (p == key) continue;
      int r = (((p >> 16) & 0xFF) * na + cr * a) / 255;
      int gg = (((p >> 8) & 0xFF) * na + cg * a) / 255;
      int b = ((p & 0xFF) * na + cb * a) / 255;
      int n = (r << 16) | (gg << 8) | b;
      if (n == key) n ^= 1;
      px[i] = 0xFF000000 | n;
      any = true;
    }
    if (any) {
      int cx = g.getClipX(), cy = g.getClipY(), cw = g.getClipWidth(), ch = g.getClipHeight();
      g.setClip(x0 - tx, y0 - ty, rw, rh);
      g.drawRGB(px, 0, rw, x0 - tx, y0 - ty, rw, rh, false);
      g.setClip(cx, cy, cw, ch);
    }
    return true;
  }

  /** Nen mo trong suot (alpha 0-255) cho mot vung: khung chat, bang nhiem vu... */
  public static void glass(int x, int y, int w, int h, int rgb, int alpha) {
    if (w <= 0 || h <= 0) return;
    Graphics g = g();
    long _tg = System.currentTimeMillis();
    try {
      if (glassHd(g, x, y, w, h, rgb, alpha)) {
        base.Prof.add(base.Prof.GLASS, System.currentTimeMillis() - _tg);
        return;
      }
    } catch (Throwable e) {
      // loi bat thuong: ve theo cach cu
    }
    int c = ((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF);
    int cx = g.getClipX(), cy = g.getClipY(), cw = g.getClipWidth(), ch = g.getClipHeight();
    try {
      javax.microedition.lcdui.Image t = glassTile(c);
      g.clipRect(x, y, w, h);
      for (int yy = y; yy < y + h; yy += GT_H) {
        for (int xx = x; xx < x + w; xx += GT_W) {
          g.drawImage(t, xx, yy, Graphics.TOP | Graphics.LEFT);
        }
      }
    } catch (Throwable e) {
      g.setColor(rgb);
      g.fillRect(x, y, w, h);
    } finally {
      g.setClip(cx, cy, cw, ch);
    }
  }

  /** Thanh HP/MP: nen toi, than mau 2 tong, chu "a / b" can phai, nhan can trai. */
  public static void statBar(int x, int y, int w, int h, int value, int max, int cTop, int cBottom, String label) {
    Graphics g = g();
    g.setColor(0x0E0A07);
    g.fillRect(x, y, w, h);
    int fill = max > 0 ? (int) ((long) Math.max(0, Math.min(value, max)) * (w - 2) / max) : 0;
    for (int i = 0; i < h - 2; i++) {
      g.setColor(mix(cTop, cBottom, i, h - 2));
      g.drawLine(x + 1, y + 1 + i, x + fill, y + 1 + i);
    }
    // vat cheo o dau thanh giong mau
    g.setColor(0x0E0A07);
    g.fillTriangle(x + w - h, y, x + w, y, x + w, y + h);
    if (label != null) {
      shadowText(label, x + 3, y + ((h - Macro.FONTHEIGHT) >> 1), 0xFFFFFF);
    }
    String num = value + " / " + max;
    int tw = Macro.font.stringWidth(num);
    shadowText(num, x + w - h - 2 - tw, y + ((h - Macro.FONTHEIGHT) >> 1), 0xFFFFFF);
  }

  /** Chu co bong den cho de doc tren nen game. */
  public static void shadowText(String s, int x, int y, int color) {
    if (s == null) return;
    Graphics g = g();
    g.setColor(0x000000);
    g.drawString(s, x + 1, y + 1, Graphics.TOP | Graphics.LEFT);
    g.setColor(color);
    g.drawString(s, x, y, Graphics.TOP | Graphics.LEFT);
  }

  /** Vien vien tron chua so tien: [icon so +]. Tra ve chieu rong. */
  public static void pill(int x, int y, int w, int h) {
    Graphics g = g();
    g.setColor(0x1A120C);
    g.fillRoundRect(x, y, w, h, h, h);
    g.setColor(PANEL_EDGE);
    g.drawRoundRect(x, y, w - 1, h - 1, h, h);
  }

  /** Nut "+" vang nho. */
  public static void plus(int x, int y, int s) {
    Graphics g = g();
    g.setColor(BTN_EDGE);
    g.fillRect(x, y, s, s);
    g.setColor(BTN_BOTTOM);
    g.fillRect(x + 1, y + 1, s - 2, s - 2);
    g.setColor(0xFFF6DC);
    int m = s >> 1;
    g.fillRect(x + 3, y + m - 1, s - 6, 2);
    g.fillRect(x + m - 1, y + 3, 2, s - 6);
  }

  /** Vien kim cuong nho (diem nap). */
  public static void diamond(int x, int y, int s) {
    Graphics g = g();
    int m = s >> 1;
    g.setColor(0x5FD3F3);
    g.fillTriangle(x, y + m, x + m, y, x + s, y + m);
    g.setColor(0x2A9CC8);
    g.fillTriangle(x, y + m, x + m, y + s, x + s, y + m);
  }

  /** Nut tron go nau vien dong: chu o giua, phim tat nho ben duoi (co the null), cham do bao moi. */
  public static void roundButton(int cx, int cy, int r, String label, String hotkey, boolean badge) {
    Graphics g = g();
    g.setColor(0x000000);
    g.fillArc(cx - r + 1, cy - r + 2, r * 2, r * 2, 0, 360);
    g.setColor(0x8A6A3E);
    g.fillArc(cx - r, cy - r, r * 2, r * 2, 0, 360);
    g.setColor(0x4A2E18);
    g.fillArc(cx - r + 2, cy - r + 2, r * 2 - 4, r * 2 - 4, 0, 360);
    g.setColor(0x6B4326);
    g.fillArc(cx - r + 4, cy - r + 3, r * 2 - 8, r - 2, 0, 180);   // anh sang phia tren
    int tw = Macro.font.stringWidth(label);
    shadowText(label, cx - (tw >> 1), cy - (Macro.FONTHEIGHT >> 1), 0xF6E6C4);
    if (badge) {
      g.setColor(0xE0281E);
      g.fillArc(cx + r - 7, cy - r - 1, 8, 8, 0, 360);
    }
    if (hotkey != null) {
      int kw = Macro.font.stringWidth(hotkey) + 6;
      int ky = cy + r - 4;
      g.setColor(0x1A120C);
      g.fillRect(cx - (kw >> 1), ky, kw, Macro.FONTHEIGHT);
      g.setColor(PANEL_EDGE);
      g.drawRect(cx - (kw >> 1), ky, kw - 1, Macro.FONTHEIGHT - 1);
      text(hotkey, cx - (kw >> 1) + 3, ky, 0xE8D8B8);
    }
  }

  /** Dau tich (v) cho danh sach nhiem vu. */
  public static void check(int x, int y, int s, int color) {
    Graphics g = g();
    g.setColor(color);
    g.drawLine(x, y + s / 2, x + s / 3, y + s - 1);
    g.drawLine(x + 1, y + s / 2, x + s / 3 + 1, y + s - 1);
    g.drawLine(x + s / 3, y + s - 1, x + s, y);
    g.drawLine(x + s / 3 + 1, y + s - 1, x + s + 1, y);
  }

  /** Khung kim cuong nho o giua thanh tieu de (nut "So"). */
  public static void diamondTab(int cx, int cy, int r, String label) {
    Graphics g = g();
    g.setColor(0x8A6A3E);
    g.fillTriangle(cx - r, cy, cx, cy - r, cx + r, cy);
    g.fillTriangle(cx - r, cy, cx, cy + r, cx + r, cy);
    g.setColor(0x2A1F16);
    g.fillTriangle(cx - r + 2, cy, cx, cy - r + 2, cx + r - 2, cy);
    g.fillTriangle(cx - r + 2, cy, cx, cy + r - 2, cx + r - 2, cy);
    int tw = Macro.font.stringWidth(label);
    text(label, cx - (tw >> 1), cy - (Macro.FONTHEIGHT >> 1), TEXT_GOLD);
  }

  // ======================= tab, o phim tat, o thuong nhiem vu =======================

  /** 1 tab: dang chon = dai do ruou vien vang (nhu dong dang chon), khac = go toi vien dong mo. */
  public static void tab(int x, int y, int w, int h, boolean selected) {
    if (w <= 0 || h <= 0) return;
    Graphics g = g();
    if (selected) {
      g.setColor(0xC8923F);
      g.fillRoundRect(x, y, w, h, 6, 6);
      vGradientRound(x + 1, y + 1, w - 2, h - 2, 0x8E2A1E, 0x4E120C);
      g.setColor(0xF2C463);
      g.drawLine(x + 4, y + 1, x + w - 5, y + 1);
    } else {
      g.setColor(PANEL_EDGE);
      g.fillRoundRect(x, y, w, h, 6, 6);
      vGradientRound(x + 1, y + 1, w - 2, h - 2, 0x3A2B1E, 0x261C14);
    }
  }

  /** Mui ten tam giac vang (cuon tab). left = chi sang trai; x = dinh nhon. */
  public static void arrow(int x, int cy, int s, boolean left) {
    if (s < 3) s = 3;
    Graphics g = g();
    g.setColor(TEXT_GOLD);
    if (left) g.fillTriangle(x, cy, x + s, cy - s, x + s, cy + s);
    else g.fillTriangle(x, cy, x - s, cy - s, x - s, cy + s);
  }

  /** O phim tat tren HUD: nen go mo trong suot (nhin xuyen ban do), vien dong 2 lop nhu o tui. */
  public static void hotbarSlot(int x, int y, int s) {
    glass(x + 1, y + 1, s - 2, s - 2, 0x1A120C, 165);
    Graphics g = g();
    g.setColor(0x0C0806);
    g.drawRect(x, y, s - 1, s - 1);
    g.setColor(SLOT_BAG_EDGE);
    g.drawRect(x + 1, y + 1, s - 3, s - 3);
  }

  /** Nhan phim nho o goc o phim tat (nen toi + chu vang) de khong lan vao icon. */
  public static void keyBadge(String k, int x, int y) {
    if (k == null) return;
    Graphics g = g();
    int w = Macro.font.stringWidth(k) + 4, h = Macro.FONTHEIGHT;
    glass(x, y, w, h, 0x0C0806, 170);
    text(k, x + 2, y, 0xFFE9A8);
  }

  public static boolean hit(int x, int y, int w, int h) {
    return DCanvas.getInstance().IsPointerDown(x, y, w, h);
  }

  // ---- tien ich mau ----
  public static int mix(int a, int b, int i, int n) {
    if (n <= 1) return a;
    int ra = (a >> 16) & 0xFF, ga = (a >> 8) & 0xFF, ba = a & 0xFF;
    int rb = (b >> 16) & 0xFF, gb = (b >> 8) & 0xFF, bb = b & 0xFF;
    int r = ra + (rb - ra) * i / (n - 1);
    int gg = ga + (gb - ga) * i / (n - 1);
    int bl = ba + (bb - ba) * i / (n - 1);
    return (r << 16) | (gg << 8) | bl;
  }

  public static int darken(int c) {
    int r = ((c >> 16) & 0xFF) * 3 / 10, gg = ((c >> 8) & 0xFF) * 3 / 10, b = (c & 0xFF) * 3 / 10;
    return (r << 16) | (gg << 8) | b;
  }
}
