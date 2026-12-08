package base;

import java.io.InputStream;
import java.util.Hashtable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * Ve "the gioi" (o ban do, nha cua, nhan vat, quai, NPC, hieu ung) o do phan giai THAT cua man hinh bang anh HD,
 * thay vi ve vao bo dem nho roi phong to ca khung hinh.
 *
 * - Toa do van la toa do logic cua game; HdWorld nhan he so S va cong le (offX/offY) cua ScreenScaler.
 * - Vung cat (clip) lay tu Graphics logic hien tai nen khong can sua cac cho setClip trong game.
 * - Anh HD: uu tien "/hd" + duong_dan trong jar (tao san x3 bang tools\HdUpscale), lay mau lai theo S;
 *   khong co thi tu phong to luc chay (Scale2x/Scale3x) de van dung kich thuoc.
 * - Lenh ve khong chuyen qua HdWorld (chu, thanh mau...) van ve vao lop giao dien phia tren nhu cu.
 *
 * Bat/tat trong .jad:  LT-HD: on | off   (mac dinh on)
 */
public final class HdWorld {

  // ---- Phong rieng canh map (giao dien giu co). Ban HD (runtime lt.hd) gan zoomHook; ban J2ME de null = khong phong. ----
  public interface Zoom {
    double zoom();
    void map(int w, int h);
    void graphics(Graphics g, boolean on);
    void box(Graphics g, int x, int y, int w, int h, double k);
    void boxEnd(Graphics g);
  }

  /** Ve phong k lan trong hop (x,y,w,h): sau goi nay toa do tinh tu goc hop. Tra ve false neu khong ho tro (ban J2ME). */
  public static boolean boxBegin(Graphics g, int x, int y, int w, int h, double k) {
    if (zoomHook == null) return false;
    zoomHook.box(g, x, y, w, h, k);
    return true;
  }

  public static void boxEnd(Graphics g) {
    if (zoomHook != null) zoomHook.boxEnd(g);
  }

  public static Zoom zoomHook;

  /** He so phong canh hien tai (1 = khong phong). */
  public static double worldZoom() {
    return zoomHook == null ? 1 : zoomHook.zoom();
  }

  /** Bao kich thuoc map (diem logic) khi vao map moi. */
  public static void setMapSize(int w, int h) {
    if (zoomHook != null) zoomHook.map(w, h);
  }

  /** Kich thuoc khung canh (diem logic) ung voi kich thuoc man hinh v. */
  public static int view(int v) {
    double k = worldZoom();
    return k == 1 ? v : (int) Math.ceil(v / k);
  }

  /** Lech de dat map hep hon khung canh vao giua (0 khi map du lon). i: 0 ngang, 1 doc. */
  public static int centerOff(int i) {
    if (worldZoom() == 1) return 0;
    model.Map m = model.Map.getInstance();
    int v = view(screen(i == 0 ? 0 : 2));
    int used = i == 0 ? m.shtMapImgWidth : m.shtMapImgHeight;
    return used > 0 && used < v ? (v - used) / 2 : 0;
  }

  /** Doi toa do cham tren man hinh sang toa do canh (i: 0 x, 1 y). */
  public static int toWorld(int v, int i) {
    double k = worldZoom();
    return k == 1 ? v : (int) (v / k) - centerOff(i);
  }

  private static volatile short[] zoomSave;   // luong logic doc qua screen() trong luc luong ve dang zoom

  /** Kich thuoc man that (khong bi zoomBegin tam doi). i: 0 rong, 2 cao vung game. */
  public static int screen(int i) {
    short[] s = zoomSave;
    if (s != null) return s[i];
    return i == 0 ? Macro.SCREEN_WIDTH : i == 1 ? Macro.SCREEN_HEIGHT : Macro.SCREEN_GAME_HEIGHT;
  }

  /** Bat dau ve/xu ly canh: tam dat kich thuoc man = khung canh, bat phong cho g. Goi trong synchronized (DCanvas.PAN_LOCK). */
  public static boolean zoomBegin(Graphics g) {
    if (worldZoom() == 1 || zoomSave != null) return false;
    zoomSave = new short[] { Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, Macro.SCREEN_GAME_HEIGHT };
    Macro.SCREEN_WIDTH = (short) view(Macro.SCREEN_WIDTH);
    Macro.SCREEN_HEIGHT = (short) view(Macro.SCREEN_HEIGHT);
    Macro.SCREEN_GAME_HEIGHT = (short) view(Macro.SCREEN_GAME_HEIGHT);
    if (g != null) {
      zoomHook.graphics(g, true);
      int ox = centerOff(0), oy = centerOff(1);
      if (ox != 0 || oy != 0) g.translate(ox, oy);   // map hep: dat giua, xung quanh nen toi   // map hep: dat giua, xung quanh nen toi
    }
    return true;
  }

  public static void zoomEnd(Graphics g, boolean did) {
    if (!did) return;
    if (g != null) zoomHook.graphics(g, false);
    Macro.SCREEN_WIDTH = zoomSave[0];
    Macro.SCREEN_HEIGHT = zoomSave[1];
    Macro.SCREEN_GAME_HEIGHT = zoomSave[2];
    zoomSave = null;
  }

  public static boolean enabled = true;
  /** Dang trong pha ve the gioi o do phan giai that. */
  public static boolean active = false;

  private static Graphics real;
  private static int S = 1;
  /** He so that cua the gioi = N / D (vd 3/2 = x1.5). */
  private static int N = 1, D = 1;
  private static int ox, oy;

  /** Khoa bo nho anh HD theo he so (doi he so -> xoa bo nho). */
  public static int scaleKey() {
    return N * 16 + D;
  }

  /** Toa do/kich thuoc logic -> diem anh HD/man hinh that (lam tron xuong). */
  public static int r(int v) {
    int p = v * N;
    return p >= 0 ? p / D : -((-p + D - 1) / D);
  }

  /** Lam tron len. */
  private static int rUp(int v) {
    int p = v * N;
    return p >= 0 ? (p + D - 1) / D : -((-p) / D);
  }

  private static final Hashtable paths = new Hashtable();      // Image thap -> duong dan tai nguyen
  private static final Hashtable cache = new Hashtable();      // Image thap -> Image HD (theo S hien tai)
  private static final Hashtable missing = new Hashtable();    // duong dan khong co ban HD trong jar
  private static int cacheScale = 0;
  private static int cachePixels = 0;
  private static final int CACHE_PIXEL_LIMIT = 48 * 1000 * 1000;   // ~190MB ARGB toi da

  private HdWorld() {}

  public static void configure(String prop) {
    if (prop != null && prop.trim().toLowerCase().equals("off")) {
      enabled = false;
    }
  }

  /** Ghi nho duong dan cua anh (goi khi nap anh tu tai nguyen) de tim ban HD. */
  /** Nen tang ngoai (Android) nhan duong dan anh de tu gan anh HD. */
  public static HdHook hook;

  public static void register(Image img, String path) {
    if (hook != null && img != null && path != null) {
      hook.onRegister(img, path);
    }
    if (!enabled) {
      return;
    }
    if (img != null && path != null) {
      if (paths.size() > 6000) {
        paths.clear();   // gioi han bo nho: anh cu se tu phong to luc chay neu can
      }
      paths.put(img, path);
    }
  }

  /** Bat dau pha ve the gioi. Chi bat khi dang phong to (S >= 2) va man hinh that san sang. */
  public static boolean begin() {
    active = false;
    if (!enabled || !ScreenScaler.scaled() || ScreenScaler.screen == null) {
      return false;
    }
    real = ScreenScaler.screen;
    S = ScreenScaler.scale;
    N = ScreenScaler.num;
    D = ScreenScaler.den;
    ox = ScreenScaler.offX;
    oy = ScreenScaler.offY;
    if (cacheScale != scaleKey()) {
      cache.clear();
      cachePixels = 0;
      cacheScale = scaleKey();
    }
    // luu y: o pha the gioi khong ghi lenh giao dien
    active = true;
    return true;
  }

  public static void end() {
    if (active && real != null) {
      real.setClip(0, 0, 32767, 32767);
    }
    active = false;
  }

  // ===================================================================== lop giao dien (icon, nhan vat trong menu)
  /**
   * O lop giao dien, anh van ve ban thuong vao bo dem logic (giu thu tu tren/duoi), dong thoi ghi lenh lai.
   * Sau khi ghep lop giao dien, flushUi() ve ban HD de len - CHI o nhung diem anh ma anh do van nam tren cung
   * (so khop voi bo dem logic), nen chu so luong, khung chon, bang chi tiet... de len icon van dung.
   */
  private static boolean uiCapture = false;
  private static final int MAX_UI = 300;
  private static Image[] uiImg = new Image[MAX_UI];
  private static int[][] uiArg = new int[MAX_UI][13];   // sx,sy,w,h,trans,dx,dy,anchor,cx,cy,cw,ch,k
  private static int uiCount = 0;

  /** Goi dau moi khung hinh (ScreenScaler.begin). */
  public static void uiFrameBegin(boolean capture) {
    // x1.5: icon giao dien giu ban phong to cua lop giao dien (thay HD chi lam voi he so nguyen)
    uiCapture = capture && enabled && ScreenScaler.scaled() && ScreenScaler.den == 1;
    uiCount = 0;
    N = ScreenScaler.num;
    D = ScreenScaler.den;
    S = ScreenScaler.scale;
    if (cacheScale != scaleKey()) {
      cache.clear();
      cachePixels = 0;
      cacheScale = scaleKey();
    }
  }

  private static void record(Graphics g, Image img, int sx, int sy, int w, int h, int trans, int dx, int dy, int anchor, int k) {
    if (!uiCapture || uiCount >= MAX_UI) return;
    if (trans != 0 && trans != 1 && trans != 2 && trans != 3) return;   // chi lat/xoay 180 (du cho icon, nhan vat)
    if (w * k * h * k > 96 * 96) return;   // chi anh nho (icon, khung nhan vat); nen/logo lon giu cach phong cu (nhanh)
    int[] a = uiArg[uiCount];
    int tx = DCanvas.trX, ty = DCanvas.trY;   // do lech khung menu giua (khong goi getTranslateX: mot so emulator khong co)
    a[0] = sx; a[1] = sy; a[2] = w; a[3] = h; a[4] = trans; a[5] = dx + tx; a[6] = dy + ty; a[7] = anchor;
    a[8] = g.getClipX() + tx; a[9] = g.getClipY() + ty; a[10] = g.getClipWidth(); a[11] = g.getClipHeight(); a[12] = k;
    uiImg[uiCount++] = img;
  }

  /**
   * Ve icon (vat pham, ky nang) can giua o vuong canh s. O to (s >= big) va icon nho -> phong x2 cho ro.
   * Client HD (desktop) thay dong danh dau ben duoi bang lenh ve anh HD vua khit ~80% o.
   */
  public static void drawIcon(Graphics g, Image icon, int x, int y, int s, int big) {
    if (icon == null) return;
    /*HD-ICON*/
    if (s >= big && icon.getWidth() <= 20) {
      Image d = face.GameUI.getInstance().hudScaled(icon);
      drawImageScaled(g, icon, d, x + ((s - d.getWidth()) >> 1), y + ((s - d.getHeight()) >> 1), 2);
    } else {
      drawImage(g, icon, x + ((s - icon.getWidth()) >> 1), y + ((s - icon.getHeight()) >> 1), 20);
    }
  }

  /**
   * Icon trong o canh s voi canh dai = fillPct% o (client HD, anh HD). Ban J2ME / icon khong co ban HD:
   * ve anh goc can giua o nhu cu.
   */
  public static void drawIconFill(Graphics g, Image icon, int x, int y, int s, int fillPct) {
    if (icon == null) return;
    /*HD-ICONF*/
    drawImage(g, icon, x + ((s - icon.getWidth()) >> 1), y + ((s - icon.getHeight()) >> 1), 20);
  }

  /** Icon phong to k lan o lop giao dien (vd thanh phim tat): ve ban k lan vao bo dem, ghi lenh de thay HD. */
  public static void drawImageScaled(Graphics g, Image low, Image lowScaled, int x, int y, int k) {
    if (low == null) return;
    g.drawImage(lowScaled != null ? lowScaled : low, x, y, 20);
    if (k == 1) {
      record(g, low, 0, 0, low.getWidth(), low.getHeight(), 0, x, y, 20, 1);
    } else if (lowScaled != null) {
      record(g, low, 0, 0, low.getWidth(), low.getHeight(), 0, x, y, 20, k);
    }
  }

  /** Ve cac lenh da ghi bang anh HD, co mat na theo bo dem logic buf (ARGB, KEY da doi thanh 0). */
  public static void flushUi(Graphics screen, int[] buf, int lw, int lh) {
    if (!uiCapture || uiCount == 0) return;
    int s0 = ScreenScaler.scale;
    for (int c = 0; c < uiCount; c++) {
      try {
        flushOne(screen, buf, lw, lh, s0, uiImg[c], uiArg[c]);
      } catch (Throwable t) {
        // bo qua lenh loi: ban thuong van con
      }
      uiImg[c] = null;
    }
    uiCount = 0;
    screen.setClip(0, 0, 32767, 32767);
  }

  // Bo nho diem anh (ARGB) cua anh da doc: tren MicroEmulator moi lan Image.getRGB phai chuyen doi CA tam anh
  // (rat cham - do duoc ~700ms/khung hinh), nen moi anh chi doc 1 lan roi lay vung can thiet tu mang.
  private static final Hashtable pixCache = new Hashtable();
  private static int pixCachePixels = 0;
  private static final int PIX_CACHE_LIMIT = 12 * 1000 * 1000;   // ~48MB

  private static int[] pixelsOf(Image im) {
    int[] p = (int[]) pixCache.get(im);
    if (p != null) return p;
    int w = im.getWidth(), h = im.getHeight();
    p = new int[w * h];
    im.getRGB(p, 0, w, 0, 0, w, h);
    if (pixCachePixels + p.length > PIX_CACHE_LIMIT) {
      pixCache.clear();
      pixCachePixels = 0;
    }
    pixCache.put(im, p);
    pixCachePixels += p.length;
    return p;
  }

  /** Lay vung (sx,sy,w,h) tu mang diem anh da luu. */
  private static int[] region(Image im, int sx, int sy, int w, int h) {
    int[] all = pixelsOf(im);
    int iw = im.getWidth();
    int[] r = new int[w * h];
    for (int y = 0; y < h; y++) System.arraycopy(all, (sy + y) * iw + sx, r, y * w, w);
    return r;
  }

  private static void flushOne(Graphics screen, int[] buf, int lw, int lh, int s0, Image low, int[] a) {
    int sx = a[0], sy = a[1], w = a[2], h = a[3], tr = a[4], k = a[12];
    if (sx < 0 || sy < 0 || sx + w > low.getWidth() || sy + h > low.getHeight()) return;
    int S2 = s0 * k;                                  // he so tong (anh HD so voi anh goc)
    Image hd = hdOfScale(low, S2);
    if (hd == null) return;
    if (hd.getWidth() < (sx + w) * S2 || hd.getHeight() < (sy + h) * S2) return;
    int dw = w * k, dh = h * k;                       // kich thuoc tren bo dem logic
    int x0 = a[5], y0 = a[6], an = a[7];
    if ((an & Graphics.HCENTER) != 0) x0 -= dw >> 1; else if ((an & Graphics.RIGHT) != 0) x0 -= dw;
    if ((an & Graphics.VCENTER) != 0) y0 -= dh >> 1; else if ((an & Graphics.BOTTOM) != 0) y0 -= dh;
    // diem anh goc
    int[] lp = region(low, sx, sy, w, h);
    // mat na tren luoi logic (dw x dh): 2 = anh nay o tren cung (dac), 1 = trong suot ke canh, 0 = khong
    byte[] m = new byte[dw * dh];
    int vis = 0, opq = 0;
    for (int v = 0; v < dh; v++) {
      for (int u = 0; u < dw; u++) {
        int su = u / k, sv = v / k;
        if (tr == 2 || tr == 1) su = w - 1 - su;      // MIRROR / MIRROR_ROT180
        if (tr == 3 || tr == 1) sv = h - 1 - sv;      // ROT180 / MIRROR_ROT180
        int p = lp[sv * w + su];
        int bx = x0 + u, by = y0 + v;
        if (bx < 0 || by < 0 || bx >= lw || by >= lh) continue;
        if (bx < a[8] || by < a[9] || bx >= a[8] + a[10] || by >= a[9] + a[11]) continue;
        if ((p >>> 24) == 255) {
          opq++;
          int b = buf[by * lw + bx];
          if ((b >>> 24) == 255 && (b & 0xFFFFFF) == (p & 0xFFFFFF)) {
            m[v * dw + u] = 2;
            vis++;
          }
        }
      }
    }
    if (vis == 0 || vis * 4 < opq) return;           // bi che gan het: giu ban thuong
    // canh trong suot ke diem hien thi -> cho phep vien muot cua anh HD
    for (int v = 0; v < dh; v++) {
      for (int u = 0; u < dw; u++) {
        int i = v * dw + u;
        if (m[i] != 0) continue;
        int bx = x0 + u, by = y0 + v;
        if (bx < 0 || by < 0 || bx >= lw || by >= lh) continue;
        int su = u / k, sv = v / k;
        if (tr == 2 || tr == 1) su = w - 1 - su;
        if (tr == 3 || tr == 1) sv = h - 1 - sv;
        if ((lp[sv * w + su] >>> 24) != 0) continue;     // diem ban do: bi che
        if ((u > 0 && m[i - 1] == 2) || (u < dw - 1 && m[i + 1] == 2) || (v > 0 && m[i - dw] == 2) || (v < dh - 1 && m[i + dw] == 2)) {
          m[i] = 1;
        }
      }
    }
    // Dung san ca o (anh HD + nen lay tu lop giao dien) roi ve MOT lenh drawRGB dac (khong dung alpha):
    // nhanh, va khong phu thuoc emulator co xu ly kenh trong suot cua drawRGB hay khong.
    int hw = dw * s0, hh = dh * s0;
    int[] hp = region(hd, sx * S2, sy * S2, w * S2, h * S2);
    int[] outp = new int[hw * hh];
    boolean hole = false;   // co diem ma phia sau la the gioi (trong suot) -> khong the ve dac ca o
    for (int y = 0; y < hh; y++) {
      int v = y / s0;
      int by = y0 + v;
      for (int x = 0; x < hw; x++) {
        int u = x / s0;
        int bx = x0 + u;
        int bg = (bx >= 0 && by >= 0 && bx < lw && by < lh) ? buf[by * lw + bx] : 0;
        int mm = m[v * dw + u];
        if (mm == 0) {
          if ((bg >>> 24) == 0) hole = true;
          outp[y * hw + x] = bg;
          continue;
        }
        int hx = x, hy = y;                            // toa do trong anh HD (huong goc)
        if (tr == 2 || tr == 1) hx = hw - 1 - x;
        if (tr == 3 || tr == 1) hy = hh - 1 - y;
        int c = hp[hy * hw + hx];
        int ca = c >>> 24;
        if (mm == 2 || ca == 255) {
          outp[y * hw + x] = ca >= 128 || (bg >>> 24) == 0 ? (c | 0xFF000000) : bg;
        } else {
          // vien muot: tron diem HD voi nen
          if ((bg >>> 24) == 0) {
            if (ca < 128) hole = true;
            outp[y * hw + x] = ca >= 128 ? (c | 0xFF000000) : 0;
          } else {
            int r = (((c >> 16) & 255) * ca + ((bg >> 16) & 255) * (255 - ca)) / 255;
            int gg = (((c >> 8) & 255) * ca + ((bg >> 8) & 255) * (255 - ca)) / 255;
            int b = ((c & 255) * ca + (bg & 255) * (255 - ca)) / 255;
            outp[y * hw + x] = 0xFF000000 | (r << 16) | (gg << 8) | b;
          }
        }
      }
    }
    screen.setClip(ScreenScaler.offX + a[8] * s0, ScreenScaler.offY + a[9] * s0, a[10] * s0, a[11] * s0);
    int bxr = ScreenScaler.offX + x0 * s0, byr = ScreenScaler.offY + y0 * s0;
    if (!hole) {
      screen.drawRGB(outp, 0, hw, bxr, byr, hw, hh, false);
      return;
    }
    // hiem: icon nam tren vung lo the gioi -> chi ve cac doan diem dac theo tung dong
    for (int y = 0; y < hh; y++) {
      int r = y * hw;
      int x = 0;
      while (x < hw) {
        while (x < hw && (outp[r + x] >>> 24) == 0) x++;
        if (x >= hw) break;
        int xs = x;
        while (x < hw && (outp[r + x] >>> 24) != 0) x++;
        screen.drawRGB(outp, r + xs, hw, bxr + xs, byr + y, x - xs, 1, false);
      }
    }
  }

  // ===================================================================== ve
  public static void drawImage(Graphics g, Image img, int x, int y, int anchor) {
    if (img == null) return;
    if (!active) {
      g.drawImage(img, x, y, anchor);
      record(g, img, 0, 0, img.getWidth(), img.getHeight(), 0, x, y, anchor, 1);
      return;
    }
    drawRegion(g, img, 0, 0, img.getWidth(), img.getHeight(), 0, x, y, anchor);
  }

  public static void fillRect(Graphics g, int x, int y, int w, int h, int color) {
    if (w <= 0 || h <= 0) return;
    if (!active) {
      int oldColor = g.getColor();
      g.setColor(color);
      g.fillRect(x, y, w, h);
      g.setColor(oldColor);
      return;
    }
    int cx = g.getClipX(), cy = g.getClipY();
    int cw = g.getClipWidth(), ch = g.getClipHeight();
    real.setClip(ox + r(cx), oy + r(cy), r(cx + cw) - r(cx), r(cy + ch) - r(cy));
    int oldColor = real.getColor();
    real.setColor(color);
    real.fillRect(ox + r(x), oy + r(y), r(x + w) - r(x), r(y + h) - r(y));
    real.setColor(oldColor);
  }

  public static void drawRegion(Graphics g, Image img, int sx, int sy, int w, int h, int transform, int dx, int dy, int anchor) {
    if (img == null || w <= 0 || h <= 0) return;
    if (!active) {
      g.drawRegion(img, sx, sy, w, h, transform, dx, dy, anchor);
      record(g, img, sx, sy, w, h, transform, dx, dy, anchor, 1);
      return;
    }
    Image hd = hdOf(img);
    if (hd == null) {
      g.drawRegion(img, sx, sy, w, h, transform, dx, dy, anchor);   // that bai: ve vao lop tren nhu cu
      return;
    }
    int hw = hd.getWidth(), hh = hd.getHeight();
    // Vung nguon trong anh HD. He so phan so (x1.5): lam tron VAO TRONG (khong lay lan sang khung hinh ke ben
    // trong bo sprite), lech toi da 1 diem that - khong thay duoc.
    int rx = rUp(sx), ry = rUp(sy);
    int rw = r(sx + w) - rx, rh = r(sy + h) - ry;
    if (rx + rw > hw) rw = hw - rx;
    if (ry + rh > hh) rh = hh - ry;
    if (rw <= 0 || rh <= 0) return;
    // Tu tinh goc tren trai (toa do logic) theo anchor roi ve voi anchor TOP|LEFT (tranh lam tron sai khi x1.5)
    int dw = w, dh = h;
    if (transform >= 4) {   // xoay 90/270: doi rong/cao
      dw = h;
      dh = w;
    }
    int lx = dx, ly = dy;
    if ((anchor & Graphics.HCENTER) != 0) lx -= dw / 2; else if ((anchor & Graphics.RIGHT) != 0) lx -= dw;
    if ((anchor & Graphics.VCENTER) != 0) ly -= dh / 2; else if ((anchor & Graphics.BOTTOM) != 0) ly -= dh;
    int cx = g.getClipX(), cy = g.getClipY();
    real.setClip(ox + r(cx), oy + r(cy), r(cx + g.getClipWidth()) - r(cx), r(cy + g.getClipHeight()) - r(cy));
    try {
      real.drawRegion(hd, rx, ry, rw, rh, transform, ox + r(lx), oy + r(ly), Graphics.TOP | Graphics.LEFT);
    } catch (IllegalArgumentException e) {
      // vung khong hop le: bo qua
    }
  }

  public static int scale() {
    return S;
  }

  public static int offX() {
    return ox;
  }

  public static int offY() {
    return oy;
  }

  public static Graphics real() {
    return real;
  }

  /** Ve o tile HD vao mot Graphics bat ky (bo dem nen HD), toa do (px,py) tinh theo diem logic. */
  public static void drawTileTo(Graphics target, Image kit, int sx, int sy, int transform, int px, int py) {
    Image hd = hdOf(kit);
    if (hd == null) return;
    int t = r(16);   // x1.5: 24 diem, chia het
    int hx = r(sx), hy = r(sy);
    if (hx + t > hd.getWidth() || hy + t > hd.getHeight()) return;
    target.drawRegion(hd, hx, hy, t, t, transform, r(px), r(py), 0);
  }

  /** O ban do: ve truc tiep o tile tu bo tile (16x16 logic). */
  public static void drawTile(Graphics g, Image kit, int sx, int sy, int transform, int dx, int dy) {
    drawRegion(g, kit, sx, sy, 16, 16, transform, dx, dy, 0);
  }

  /** QSprite o lop giao dien: ghi lai module vua ve (anh, vung nguon, lat) de thay HD. */
  public static void recordRegion(Graphics g, Image img, int sx, int sy, int w, int h, int transform, int dx, int dy) {
    if (uiCapture && img != null) {
      record(g, img, sx, sy, w, h, transform, dx, dy, 0, 1);
    }
  }

  public static boolean capturing() {
    return uiCapture;
  }

  // ===================================================================== anh HD
  private static final Hashtable cacheK = new Hashtable();   // anh HD cho he so khac S (icon phong to them)
  private static int cacheKScale = 0;

  private static Image hdOfScale(Image low, int sc) {
    if (ScreenScaler.den == 1 && sc == ScreenScaler.scale) {
      int old = S;
      S = sc;
      try {
        return hdOf(low);
      } finally {
        S = old;
      }
    }
    if (cacheKScale != sc) {
      cacheK.clear();
      cacheKScale = sc;
    }
    Image hd = (Image) cacheK.get(low);
    if (hd != null) return hd;
    try {
      Image src3 = null;
      String p = (String) paths.get(low);
      if (sc == 2) {
        hd = loadPre("/hd2", missing2, p, low.getWidth() * 2, low.getHeight() * 2);
      }
      if (hd == null && p != null && !missing.containsKey(p)) {
        src3 = loadJar("/hd" + (p.startsWith("/") ? p : "/" + p));
        if (src3 == null) missing.put(p, p);
      }
      if (hd != null) {
        // da co ban x2 tao san
      } else if (src3 != null && src3.getWidth() == low.getWidth() * 3 && src3.getHeight() == low.getHeight() * 3) {
        hd = sc == 3 ? src3 : resample(src3, low.getWidth() * sc, low.getHeight() * sc);
      } else {
        hd = upscale(low, sc);
      }
    } catch (Throwable t) {
      hd = null;
    }
    if (hd != null) {
      if (cacheK.size() > 200) cacheK.clear();
      cacheK.put(low, hd);
    }
    return hd;
  }

  private static final Hashtable missing2 = new Hashtable();    // duong dan khong co ban x2 tao san
  private static final Hashtable missing15 = new Hashtable();   // duong dan khong co ban x1.5 tao san

  /** Anh HD tao san trong jar (/hd2/..., /hd15/...): nap thang, khong phai thu nho tu x3 luc choi. */
  private static Image loadPre(String dir, Hashtable miss, String p, int tw, int th) {
    if (p == null || miss.containsKey(p)) return null;
    Image im = loadJar(dir + (p.startsWith("/") ? p : "/" + p));
    if (im == null || im.getWidth() != tw || im.getHeight() != th) {
      miss.put(p, p);
      return null;
    }
    return im;
  }

  private static Image hdOf(Image low) {
    Image hd = (Image) cache.get(low);
    if (hd != null) return hd;
    long _t0 = System.currentTimeMillis();
    Prof.hdLoads++;
    try {
      String p = (String) paths.get(low);
      Image src3 = null;
      int tw = rUp(low.getWidth()), th = rUp(low.getHeight());   // kich thuoc anh HD can co
      if (D == 1 && N == 2) {
        hd = loadPre("/hd2", missing2, p, tw, th);
      } else if (D == 2 && N == 3) {
        hd = loadPre("/hd15", missing15, p, tw, th);
      }
      if (hd != null) {
        // da co ban tao san
      } else if (p != null && !missing.containsKey(p)) {
        src3 = loadJar("/hd" + (p.startsWith("/") ? p : "/" + p));
        if (src3 == null) missing.put(p, p);
      }
      if (hd == null) {
        if (src3 != null && src3.getWidth() == low.getWidth() * 3 && src3.getHeight() == low.getHeight() * 3) {
          hd = (D == 1 && N == 3) ? src3 : resample(src3, tw, th);
        } else if (D == 1) {
          hd = upscale(low, N);
        } else {
          hd = resample(upscale(low, 3), tw, th);   // chua co anh HD: Scale3x roi thu nho
        }
      }
    } catch (Throwable t) {
      hd = null;
    }
    if (hd != null) {
      int px = hd.getWidth() * hd.getHeight();
      if (cachePixels + px > CACHE_PIXEL_LIMIT) {
        cache.clear();
        cachePixels = 0;
      }
      cache.put(low, hd);
      cachePixels += px;
    }
    Prof.add(Prof.HDLOAD, System.currentTimeMillis() - _t0);
    return hd;
  }

  private static Image loadJar(String path) {
    InputStream in = null;
    try {
      in = HdWorld.class.getResourceAsStream(path);
      if (in == null) return null;
      return Image.createImage(in);
    } catch (Throwable t) {
      return null;
    } finally {
      if (in != null) {
        try {
          in.close();
        } catch (Exception e) {
        }
      }
    }
  }

  /** Phong to luc chay khi chua co anh HD: Scale3x / Scale2x (giu canh sac) + nhan khoi. */
  private static Image upscale(Image low, int s) {
    int w = low.getWidth(), h = low.getHeight();
    int[] src = new int[w * h];
    low.getRGB(src, 0, w, 0, 0, w, h);
    int[] out;
    int ow, oh;
    if (s % 3 == 0) {
      out = scale3x(src, w, h);
      ow = w * 3;
      oh = h * 3;
      if (s == 6) {
        out = nearest(out, ow, oh, 2);
        ow *= 2;
        oh *= 2;
      }
    } else if (s % 2 == 0) {
      out = scale2x(src, w, h);
      ow = w * 2;
      oh = h * 2;
      if (s == 4) {
        out = scale2x(out, ow, oh);
        ow *= 2;
        oh *= 2;
      }
    } else {
      out = nearest(src, w, h, s);
      ow = w * s;
      oh = h * s;
    }
    return PngImage.create(out, ow, oh);
  }

  private static int[] nearest(int[] src, int w, int h, int k) {
    int ow = w * k;
    int[] out = new int[ow * h * k];
    for (int y = 0; y < h * k; y++) {
      int sy = y / k;
      for (int x = 0; x < ow; x++) out[y * ow + x] = src[sy * w + x / k];
    }
    return out;
  }

  private static int[] scale2x(int[] s, int w, int h) {
    int ow = w * 2;
    int[] o = new int[ow * h * 2];
    for (int y = 0; y < h; y++) {
      for (int x = 0; x < w; x++) {
        int E = s[y * w + x];
        int B = s[(y > 0 ? y - 1 : y) * w + x];
        int H = s[(y < h - 1 ? y + 1 : y) * w + x];
        int D = s[y * w + (x > 0 ? x - 1 : x)];
        int F = s[y * w + (x < w - 1 ? x + 1 : x)];
        int e0 = E, e1 = E, e2 = E, e3 = E;
        if (B != H && D != F) {
          if (D == B) e0 = D;
          if (B == F) e1 = F;
          if (D == H) e2 = D;
          if (H == F) e3 = F;
        }
        int o0 = (y * 2) * ow + x * 2;
        o[o0] = e0;
        o[o0 + 1] = e1;
        o[o0 + ow] = e2;
        o[o0 + ow + 1] = e3;
      }
    }
    return o;
  }

  private static int[] scale3x(int[] s, int w, int h) {
    int ow = w * 3;
    int[] o = new int[ow * h * 3];
    for (int y = 0; y < h; y++) {
      int yu = (y > 0 ? y - 1 : y) * w, yc = y * w, yd = (y < h - 1 ? y + 1 : y) * w;
      for (int x = 0; x < w; x++) {
        int xl = x > 0 ? x - 1 : x, xr = x < w - 1 ? x + 1 : x;
        int A = s[yu + xl], B = s[yu + x], C = s[yu + xr];
        int D = s[yc + xl], E = s[yc + x], F = s[yc + xr];
        int G = s[yd + xl], H = s[yd + x], I = s[yd + xr];
        int e0 = E, e1 = E, e2 = E, e3 = E, e5 = E, e6 = E, e7 = E, e8 = E;
        if (B != H && D != F) {
          e0 = D == B ? D : E;
          e1 = (D == B && E != C) || (B == F && E != A) ? B : E;
          e2 = B == F ? F : E;
          e3 = (D == B && E != G) || (D == H && E != A) ? D : E;
          e5 = (B == F && E != I) || (H == F && E != C) ? F : E;
          e6 = D == H ? D : E;
          e7 = (D == H && E != I) || (H == F && E != G) ? H : E;
          e8 = H == F ? F : E;
        }
        int b = (y * 3) * ow + x * 3;
        o[b] = e0; o[b + 1] = e1; o[b + 2] = e2;
        o[b + ow] = e3; o[b + ow + 1] = E; o[b + ow + 2] = e5;
        o[b + 2 * ow] = e6; o[b + 2 * ow + 1] = e7; o[b + 2 * ow + 2] = e8;
      }
    }
    return o;
  }

  /** Lay mau lai anh HD x3 sang kich thuoc khac (thu nho: trung binh vung; phong to: song tuyen). Giu alpha. */
  private static Image resample(Image src, int nw, int nh) {
    int w = src.getWidth(), h = src.getHeight();
    int[] s = new int[w * h];
    src.getRGB(s, 0, w, 0, 0, w, h);
    int[] o = new int[nw * nh];
    if (nw <= w) {
      // trung binh vung (premultiplied alpha), so hoc 8 bit phan so
      for (int y = 0; y < nh; y++) {
        int y0 = y * h / nh, y1 = Math.max(y0 + 1, (y + 1) * h / nh);
        for (int x = 0; x < nw; x++) {
          int x0 = x * w / nw, x1 = Math.max(x0 + 1, (x + 1) * w / nw);
          long a = 0, r = 0, gg = 0, b = 0;
          int n = 0;
          for (int yy = y0; yy < y1; yy++) {
            for (int xx = x0; xx < x1; xx++) {
              int p = s[yy * w + xx];
              int pa = (p >>> 24) & 0xFF;
              a += pa;
              r += ((p >> 16) & 0xFF) * pa;
              gg += ((p >> 8) & 0xFF) * pa;
              b += (p & 0xFF) * pa;
              n++;
            }
          }
          int oa = (int) (a / n);
          int c = 0;
          if (a > 0) {
            c = (oa << 24) | ((int) (r / a) << 16) | ((int) (gg / a) << 8) | (int) (b / a);
          }
          o[y * nw + x] = c;
        }
      }
    } else {
      // phong to nhe (x3 -> x4, x6): lang gieng gan nhat theo ty le, giu canh sac cua anh HD
      for (int y = 0; y < nh; y++) {
        int sy = y * h / nh;
        for (int x = 0; x < nw; x++) {
          o[y * nw + x] = s[sy * w + x * w / nw];
        }
      }
    }
    return PngImage.create(o, nw, nh);
  }
}
