package face;

import base.DCanvas;
import base.Macro;
import base.PngImage;
import common.DrawBase;
import java.util.Hashtable;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Image;

/**
 * Giao dien moi cho man Dang nhap / Dang ky: the trong suot dat giua, o nhap bo goc,
 * nut "Vao game" vang lon va hang nut phu. Moi hinh bo goc / do mau / trong suot sinh 1 lan
 * thanh anh ARGB (PngImage) roi luu bo nho dem.
 *
 * Chi so vung (rect[i] = {x, y, w, h}) trung voi shtLandRoll cua LandUI:
 * 0 tai khoan, 1 mat khau, 2 luu thong tin, 3 vao game, 4 doi mat khau, 5 dang ky, 6 sua loi game.
 */
final class LoginSkin {

  static final String[] BTN = { "VÀO GAME", "Đổi mật khẩu", "Đăng ký", "Sửa lỗi game" };

  final int[][] rect = new int[7][4];
  int cardX, cardY, cardW, cardH, headH;
  private int lastW = -1, lastH = -1, lastState = -1, lastFont = -1;
  private final Hashtable cache = new Hashtable();

  // ------------------------------------------------------------------ bo cuc
  void layout(int state) {
    int sw = Macro.SCREEN_WIDTH, sh = Macro.SCREEN_HEIGHT, fh = Macro.FONTHEIGHT;
    if (sw == lastW && sh == lastH && state == lastState && fh == lastFont) return;
    lastW = sw; lastH = sh; lastState = state; lastFont = fh;
    boolean land = state == 4;
    int pad = Math.max(14, sw / 40);
    cardW = Math.min(sw - 24, Math.max(300, Math.min(480, sw * 2 / 3)));
    headH = fh + 22;
    int fieldH = fh + 16;
    int labelH = fh + 4;
    int primH = fh + 22;
    int secH = fh + 14;
    int cb = Math.max(18, fh + 4);
    int h = headH + pad + 2 * (labelH + fieldH + 5) + 3;
    if (land) {
      h += cb + 14 + primH + 10 + secH;
    } else {
      h += 4 + 3 * (fh + 2);   // dong huong dan dang ky
    }
    h += keyH() + 10;   // hang nut Xac nhan / Tro ve nam TRONG the
    h += pad;
    cardH = Math.min(sh - 8, h);
    cardX = (sw - cardW) / 2;
    // de lo logo phia tren: dat the sat duoi (tren hang phim mem)
    cardY = Math.max(4, sh - 8 - cardH);
    int x = cardX + pad, w = cardW - 2 * pad, y = cardY + headH + pad;
    for (int i = 0; i < 2; i++) {
      y += labelH;
      set(i, x, y, w, fieldH);
      y += fieldH + 5;
    }
    y += 3;
    if (land) {
      Font f = DrawBase.getFont();
      int tw = f == null ? 100 : f.stringWidth("Lưu thông tin");
      set(2, x, y, cb + 8 + tw, cb);
      y += cb + 14;
      set(3, x, y, w, primH);
      y += primH + 10;
      int gap = 8, bw = (w - 2 * gap) / 3;
      for (int i = 0; i < 3; i++) {
        set(4 + i, x + i * (bw + gap), y, i == 2 ? w - 2 * (bw + gap) : bw, secH);
      }
    } else {
      set(2, -100, -100, 0, 0);
      for (int i = 4; i < 7; i++) set(i, -100, -100, 0, 0);
      set(3, -100, y, 0, 0);   // rect[3][1] = toa do dong huong dan
    }
  }

  private void set(int i, int x, int y, int w, int h) {
    rect[i][0] = x; rect[i][1] = y; rect[i][2] = w; rect[i][3] = h;
  }

  /** Diem cham nam trong vung i? (toa do man logic) */
  boolean hit(int i, int px, int py) {
    int[] r = rect[i];
    return r[2] > 0 && px >= r[0] && px < r[0] + r[2] && py >= r[1] && py < r[1] + r[3];
  }

  // ------------------------------------------------------------------ ve
  void draw(int state, int roll, String account, String password, boolean save, String[] hint) {
    layout(state);
    boolean land = state == 4;
    int fh = Macro.FONTHEIGHT;
    // bong do + the
    img("shadow", cardW + 8, cardH + 8, 18, 0x000000, 0x000000, 0x58, null, 0, cardX - 4, cardY + 1);
    img("card", cardW, cardH, 14, 0x2E1D11, 0x120A06, 0xEC, new int[] { 0x3A230E, 0xF2CF78, 0xA7782C, 0x1A0F06 }, 0, cardX, cardY);
    // dai tieu de do
    img("head", cardW - 8, headH - 2, 11, 0xB0302A, 0x5E1310, 0xFF, new int[] { 0x3A0A08, 0xD9A24A }, 1, cardX + 4, cardY + 4);
    int cx = cardX + cardW / 2, ty = cardY + 4 + (headH - 2 - fh) / 2;
    Font old = DrawBase.getFont();
    Font big = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, old == null ? Font.SIZE_MEDIUM : old.getSize());
    DCanvas.gameG.setFont(big);
    String title = land ? "ĐĂNG NHẬP" : "ĐĂNG KÝ";
    DrawBase.drawString(title, cx + 1, ty + 1, 0x2A0604, 17);
    DrawBase.drawString(title, cx, ty, 0xFFE6A0, 17);
    int tw = big.stringWidth(title);
    diamond(cx - tw / 2 - 18, ty + fh / 2, 0xF2CF78);
    diamond(cx + tw / 2 + 18, ty + fh / 2, 0xF2CF78);
    DrawBase.fillRect(cx - tw / 2 - 60, ty + fh / 2, 36, 1, 0xD9A24A);
    DrawBase.fillRect(cx + tw / 2 + 24, ty + fh / 2, 36, 1, 0xD9A24A);
    DCanvas.gameG.setFont(old);

    // o nhap
    String[] label = { "Tài khoản", "Mật khẩu" };
    for (int i = 0; i < 2; i++) {
      int[] r = rect[i];
      boolean on = roll == i;
      DrawBase.drawString(label[i], r[0] + 2, r[1] - fh - 3, on ? 0xFFD36B : 0xC9A877, 20);
      if (on) img("glow", r[2] + 6, r[3] + 6, 11, 0xFFB300, 0xFF8A00, 0x48, null, 0, r[0] - 3, r[1] - 3);
      img(on ? "fieldOn" : "field", r[2], r[3], 8, 0x0B0704, 0x1E140B, 0xF2, new int[] { on ? 0xFFD36B : 0x8A6A3A, 0x050302 }, 0, r[0], r[1]);
      String v = i == 0 ? account : password;
      int tx = r[0] + 10, tyy = r[1] + (r[3] - fh) / 2;
      String show = "";
      if (v == null || v.length() == 0) {
        DrawBase.drawString(i == 0 ? "Nhập tên tài khoản" : "Nhập mật khẩu", tx, tyy, 0x6E5A43, 20);
      } else {
        show = i == 0 ? v : stars(v.length());
        DrawBase.drawString(show, tx, tyy, 0xFFF4DC, 20);
      }
      if (on && (DCanvas.frameCount / 5 & 1) == 0) {
        Font f = DrawBase.getFont();
        int cw = show.length() == 0 || f == null ? 0 : f.stringWidth(show);
        DrawBase.fillRect(tx + cw + 1, tyy + 1, 2, fh - 2, 0xFFD36B);
      }
    }

    if (land) {
      // luu thong tin
      int[] r = rect[2];
      int cb = r[3];
      boolean on = roll == 2;
      img(on ? "cbOn" : "cb", cb, cb, 4, 0x1A110A, 0x0C0805, 0xFF, new int[] { on ? 0xFFD36B : 0xA7782C }, 0, r[0], r[1]);
      if (save) check(r[0], r[1], cb);
      DrawBase.drawString("Lưu thông tin", r[0] + cb + 8, r[1] + (cb - fh) / 2, on ? 0xFFE6A0 : 0xC9A877, 20);

      // nut vao game
      r = rect[3];
      on = roll == 3;
      if (on) img("pglow", r[2] + 8, r[3] + 8, 13, 0xFFF0B0, 0xFFC040, 0x66, null, 0, r[0] - 4, r[1] - 4);
      img(on ? "primOn" : "prim", r[2], r[3], 10, on ? 0xFFF0A8 : 0xFFDD80, on ? 0xE9921C : 0xC4721A, 0xFF, new int[] { 0x5A3006, on ? 0xFFFFFF : 0xFFF3C4 }, 1, r[0], r[1]);
      DCanvas.gameG.setFont(big);
      int by = r[1] + (r[3] - fh) / 2;
      DrawBase.drawString(BTN[0], r[0] + r[2] / 2 + 1, by + 1, 0xFFF3C4, 17);
      DrawBase.drawString(BTN[0], r[0] + r[2] / 2, by, 0x3A1800, 17);
      DCanvas.gameG.setFont(old);

      // hang nut phu
      for (int i = 0; i < 3; i++) {
        r = rect[4 + i];
        on = roll == 4 + i;
        img(on ? "secOn" : "sec", r[2], r[3], 8, on ? 0x6E4424 : 0x4A2E18, on ? 0x3A2210 : 0x24160B, 0xF4, new int[] { on ? 0xFFD36B : 0x9A7A4A, 0x120B05 }, 0, r[0], r[1]);
        DrawBase.drawString(BTN[1 + i], r[0] + r[2] / 2, r[1] + (r[3] - fh) / 2, on ? 0xFFFFFF : 0xF0D8A8, 17);
      }
    } else if (hint != null) {
      int y = rect[3][1] + 4;
      for (int i = 0; i < hint.length && y + fh <= cardY + cardH - 8; i++) {
        DrawBase.drawString(hint[i], cardX + cardW / 2, y, 0xE8C88A, 17);
        y += fh + 2;
      }
    }
  }

  /** Phim mem duoi man hinh ve dang vien thuoc (thay anh softkey co chu dinh lien). */
  /** Nhan cua anh loading/softkey.png theo chi so (giu nguyen y nghia cac phim cu). */
  static final String[] KEY_LABEL = { "Xác nhận", "Trở về", "Tạo", "Xóa", "Rời khỏi", "Tiếp tục", "Tải", "Bắt đầu", "Đóng" };
  int[] midRect;

  static int keyH() {
    return Math.max(24, Macro.FONTHEIGHT + 8);
  }

  private static int keyW(String t) {
    Font f = DrawBase.getFont();
    return Math.max(80, (f == null ? 50 : f.stringWidth(t)) + 28);
  }

  /** Hang nut (trai / giua / phai) dat giua theo cx, dinh hang y; dang ky vung cham cho tung nut. */
  void drawKeyRow(byte[] b, int cx, int y) { drawKeyRow(b, null, cx, y, null); }

  /**
   * Ban cam ung: lab[i] != null thay nhan nut thu i theo dung chuc nang man ("" = an nut, van giu phim cung);
   * close != null ({x, y, canh}): nut phai (Tro ve) thanh dau X nho o vi tri do.
   */
  void drawKeyRow(byte[] b, String[] lab, int cx, int y, int[] close) {
    int h = keyH(), total = 0, n = 0, kw = 0;
    String[] t = new String[3];
    for (int i = 0; i < 3; i++) {
      if (b[i] >= 0 && b[i] < KEY_LABEL.length) {
        t[i] = lab != null && lab[i] != null ? lab[i] : KEY_LABEL[b[i]];
        if (i == 2 && close != null) t[i] = null;
        if (t[i] != null && t[i].length() == 0) t[i] = null;
        if (t[i] != null) { kw = Math.max(kw, keyW(t[i])); n++; }
      }
    }
    if (close != null && b[2] >= 0) {
      common.UiSkin.softClose = true;
      common.UiSkin.closeButton(close[0], close[1], close[2]);
      common.UiSkin.softClose = false;
    }
    // cac nut cung rong, cach nhau thoang (truoc: gap 16, nut dinh sat nhau)
    int gap = Math.max(40, Macro.SCREEN_WIDTH / (n >= 3 ? 14 : 9));
    total = kw * n;
    if (t[0] == null) base.DCanvas.softRect(true, 0, 0, 0, 0);
    if (close != null && b[2] >= 0) base.DCanvas.softRect(false, close[0] - 10, close[1] - 6, close[2] + 20, close[2] + 12);
    else if (t[2] == null) base.DCanvas.softRect(false, 0, 0, 0, 0);
    if (n == 0) { midRect = null; return; }
    total += (n - 1) * gap;
    int x = cx - total / 2;
    midRect = null;
    for (int i = 0; i < 3; i++) {
      if (t[i] == null) continue;
      int w = kw;
      // bo theme co anh "softkey" (vd bo rpg): nut anh + chu toi; khong co thi ve vien thuoc cu
      if (common.UiSkin.part("softkey", x, y, w, h)) {
        DrawBase.drawString(t[i], x + w / 2, y + (h - Macro.FONTHEIGHT) / 2, common.UiSkin.themeColor("button_text", 0x3A2410), 17);
      } else {
        img("sk", w, h, h / 2, 0x6A4224, 0x2A190C, 0xF0, new int[] { 0x1A0F06, 0xD9A24A }, 1, x, y);
        DrawBase.drawString(t[i], x + w / 2, y + (h - Macro.FONTHEIGHT) / 2, 0xFFE6A0, 17);
      }
      if (i == 0) base.DCanvas.softRect(true, x, y, w, h);
      else if (i == 2) base.DCanvas.softRect(false, x, y, w, h);
      else midRect = new int[] { x, y, w, h };
      x += w + gap;
    }
  }

  boolean hitMid() {
    return midRect != null && base.DCanvas.getInstance().IsPointerDown(midRect[0] - 10, midRect[1] - 6, midRect[2] + 20, midRect[3] + 16);
  }

  private static String stars(int n) {
    StringBuffer sb = new StringBuffer(n);
    for (int i = 0; i < n; i++) sb.append('*');
    return sb.toString();
  }

  private static void diamond(int x, int y, int c) {
    DrawBase.fillTriangle(x - 5, y, x, y - 5, x + 5, y, c);
    DrawBase.fillTriangle(x - 5, y, x, y + 5, x + 5, y, c);
  }

  private static void check(int x, int y, int s) {
    int c = 0x7CFF6B;
    int x1 = x + s * 22 / 100, y1 = y + s * 50 / 100, x2 = x + s * 42 / 100, y2 = y + s * 70 / 100, x3 = x + s * 80 / 100, y3 = y + s * 26 / 100;
    for (int t = 0; t < 3; t++) {
      DrawBase.drawLine(x1, y1 + t - 1, x2, y2 + t - 1, c);
      DrawBase.drawLine(x2, y2 + t - 1, x3, y3 + t - 1, c);
    }
  }

  // ------------------------------------------------------------------ anh bo goc sinh bang thuat toan
  /**
   * Ve (va luu dem) mot hinh chu nhat bo goc: do mau doc top->bot, do trong alpha, cac lop vien tu ngoai vao trong.
   * gloss=1: them vet sang nua tren.
   */
  private void img(String key, int w, int h, int r, int top, int bot, int alpha, int[] border, int gloss, int x, int y) {
    if (w <= 0 || h <= 0) return;
    String k = key + "_" + w + "x" + h;
    Image im = (Image) cache.get(k);
    if (im == null) {
      im = make(w, h, r, top, bot, alpha, border, gloss);
      if (im == null) return;
      cache.put(k, im);
    }
    DrawBase.drawImage(im, x, y, 20);
  }

  static Image make(int w, int h, int r, int top, int bot, int alpha, int[] border, int gloss) {
    return PngImage.create(pixels(w, h, r, top, bot, alpha, border, gloss), w, h);
  }

  static int[] pixels(int w, int h, int r, int top, int bot, int alpha, int[] border, int gloss) {
    int[] px = new int[w * h];
    int nb = border == null ? 0 : border.length;
    r = Math.min(r, Math.min(w, h) / 2);
    for (int y = 0; y < h; y++) {
      int t = h <= 1 ? 0 : y * 256 / (h - 1);
      int fill = mix(top, bot, t);
      if (gloss == 1 && y < h / 2) fill = mix(fill, 0xFFFFFF, 60 - y * 120 / h);
      for (int x = 0; x < w; x++) {
        // khoang cach toi mep hinh bo goc (duong = ben trong), don vi 1/16 diem anh
        int dx = x < r ? r - x : (x >= w - r ? x - (w - r - 1) : 0);
        int dy = y < r ? r - y : (y >= h - r ? y - (h - r - 1) : 0);
        int d16;
        if (dx > 0 && dy > 0) {
          d16 = r * 16 - isqrt16(dx * dx + dy * dy) + 8;
        } else {
          int e = Math.min(Math.min(x, w - 1 - x), Math.min(y, h - 1 - y));
          d16 = e * 16 + 16;
        }
        if (d16 <= 0) continue;
        int cov = Math.min(16, d16);
        int layer = (d16 - 1) / 16;   // 0 = lop ngoai cung
        int c = layer < nb ? border[layer] : fill;
        int a = layer < nb ? Math.max(alpha, 0xE0) : alpha;
        a = a * cov / 16;
        px[y * w + x] = (a << 24) | (c & 0xFFFFFF);
      }
    }
    return px;
  }

  private static int isqrt16(int v) {
    // sqrt(v) * 16
    int n = v * 256, x = 0, b = 1 << 30;
    while (b > n) b >>= 2;
    while (b != 0) {
      if (n >= x + b) { n -= x + b; x = (x >> 1) + b; } else x >>= 1;
      b >>= 2;
    }
    return x;
  }

  private static int mix(int a, int b, int t) {
    if (t < 0) t = 0;
    if (t > 256) t = 256;
    int ra = a >> 16 & 255, ga = a >> 8 & 255, ba = a & 255;
    int rb = b >> 16 & 255, gb = b >> 8 & 255, bb = b & 255;
    return (ra + (rb - ra) * t / 256) << 16 | (ga + (gb - ga) * t / 256) << 8 | (ba + (bb - ba) * t / 256);
  }
}
