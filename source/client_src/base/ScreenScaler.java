package base;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * Phong to toan bo khung hinh game cho man hinh/cua so lon.
 * Game ve vao anh dem o do phan giai logic (rong/he so x cao/he so), sau do phong to len man hinh that
 * bang thuat toan pixel-art Scale2x / Scale3x (giu canh sac, lam min duong cheo) thay vi phong to mo.
 * He so co the la phan so: x1.5 (num/den = 3/2) -> moi khoi 2x2 diem logic thanh 3x3 diem that
 * (diem giua = trung binh) - ban do / nhan vat nho hon x2, nhin duoc rong hon (giong ban web).
 *
 * Cau hinh trong .jad / MANIFEST:
 *   LT-Scale: auto | 1 | 1.5 | 2 | 3 | 4 | 6   (mac dinh auto)
 *   LT-ScaleFilter: sharp | pixel                (sharp = Scale2x/3x, pixel = phong to vuong khoi)
 */
public final class ScreenScaler {

  /** Che do auto: chon he so lon nhat ma man hinh logic van con >= MIN_W x MIN_H. */
  private static final int MIN_W_GAME = 1000;   // thu nho (zoom out): cua so lon -> he so 1, nhin duoc nhieu ban do hon
  private static final int MIN_H_GAME = 560;
  private static final int MIN_W = 760;
  private static final int MIN_H = 420;
  private static boolean inGame = false;

  /** Vao/ra game: trong game uu tien khung nhin rong (zoom out), ngoai game giu x1.5. */
  public static void setInGame(boolean b) {
    if (b == inGame) return;
    inGame = b;
    if (fixedNum == 0) realW = 0;
  }
  /** Khung nhin nho nhat chap nhan khi phai phong to them cho vua ban do hep. */
  private static final int MIN_W_OLD = 400;
  private static final int MIN_H_OLD = 300;
  /** Kich thuoc ban do hien tai (diem logic), 0 = chua biet. */
  private static int mapW = 0, mapH = 0;

  /** Goi khi vao ban do moi: neu ban do hep hon khung nhin thi lan ve sau tu phong to them cho vua. */
  public static void setMapSize(int w, int h) {
    if (w == mapW && h == mapH) return;
    mapW = w;
    mapH = h;
    if (fixedNum == 0) realW = 0;   // buoc tinh lai he so o khung hinh tiep theo
  }
  /** Cac he so cho phep (tu so / mau so), tang dan. */
  private static final int[][] STEPS = { { 1, 1 }, { 3, 2 }, { 2, 1 }, { 3, 1 }, { 4, 1 }, { 6, 1 } };

  /** Phan nguyen lam tron len cua he so (1 = khong phong to). Dung de kiem tra "co phong to"; KHONG nhan toa do voi no. */
  public static int scale = 1;
  /** He so that = num / den. */
  public static int num = 1, den = 1;
  public static int fixedNum = 0, fixedDen = 1;      // 0 = auto
  public static boolean sharp = true;
  public static int offX = 0;
  public static int offY = 0;

  private static int realW, realH, logW, logH;
  /** Graphics man hinh that trong khung hinh hien tai (HdWorld ve the gioi len day). */
  public static Graphics screen;
  /** Mau khoa: o lop giao dien, diem anh mau nay = trong suot (de lo the gioi HD ben duoi). */
  // Gan den (khong phai 0x000000 game hay dung): chu lam min mep / anh ban trong suot ve len lop giao dien
  // se tron voi mau nay thanh vien toi nhu bong chu, thay vi vien hong tim (mau khoa cu 0xFF00FE).
  public static final int KEY = 0x010203;
  private static boolean keyed = false;

  /** Mau de xoa lop giao dien dau moi khung hinh. */
  public static int clearColor() {
    return keyed ? KEY : 0x000000;
  }

  /** Dang o che do HD (lop giao dien co mau khoa, the gioi ve thang len man hinh that). */
  public static boolean isKeyed() {
    return keyed && scaled() && buffer != null && screen != null;
  }

  public static boolean scaled() {
    return num > den;
  }

  /** Toa do/kich thuoc logic -> diem that (lam tron xuong, dung ca voi so am). */
  public static int toReal(int v) {
    int p = v * num;
    return p >= 0 ? p / den : -((-p + den - 1) / den);
  }

  /** Anh dem lop giao dien (chi dung khi isKeyed()). */
  public static Image uiBuffer() {
    return buffer;
  }
  private static Image buffer;
  private static int[] src;
  private static int[] rows;
  private static int[] runA, runB;

  private ScreenScaler() {}

  public static void configure(String scaleProp, String filterProp) {
    if (scaleProp != null) {
      String s = scaleProp.trim().toLowerCase();
      if (s.equals("1.5") || s.equals("1,5")) {
        fixedNum = 3;
        fixedDen = 2;
      } else if (s.length() > 0 && !s.equals("auto")) {
        try {
          int v = Integer.parseInt(s);
          if (v >= 1 && v <= 6) {
            fixedNum = v == 5 ? 4 : v;
            fixedDen = 1;
          }
        } catch (NumberFormatException e) {
          fixedNum = 0;
        }
      }
    }
    if (filterProp != null && filterProp.trim().toLowerCase().equals("pixel")) {
      sharp = false;
    }
    realW = 0;   // buoc tinh lai o lan update tiep theo
  }

  /** Cap nhat theo kich thuoc canvas that; tra ve true neu kich thuoc logic thay doi. */
  public static boolean update(int width, int height) {
    if (width <= 0 || height <= 0) return false;
    if (width == realW && height == realH) return false;
    realW = width;
    realH = height;
    int n = fixedNum, d = fixedDen;
    if (n == 0) {
      n = 1;
      d = 1;
      int best = -1, bestValid = -1;
      for (int i = 0; i < STEPS.length; i++) {
        int sn = STEPS[i][0], sd = STEPS[i][1];
        int vw = width * sd / sn, vh = height * sd / sn;
        if (vw >= (inGame ? MIN_W_GAME : MIN_W) && vh >= (inGame ? MIN_H_GAME : MIN_H)) best = i;               // nhin rong nhat ma van du lon
        if (vw >= MIN_W_OLD && vh >= MIN_H_OLD) bestValid = i;  // phong to toi da cho phep
      }
      if (best < 0) best = bestValid;
      // Ban do hep hon khung nhin (ban do cu thiet ke cho man 640 diem) -> phong to them cho vua, khong de vien den
      if (false && best >= 0 && mapW > 0 && mapH > 0) {   // tat tu phong to cho vua ban do: dia hinh da duoc mo rong ra ngoai mep
        int pick = best;
        while (pick < bestValid && (width * STEPS[pick][1] / STEPS[pick][0] > mapW + 16
            || height * STEPS[pick][1] / STEPS[pick][0] > mapH + 16)) {
          pick++;
        }
        best = pick;
      }
      if (best >= 0) {
        n = STEPS[best][0];
        d = STEPS[best][1];
      }
    }
    // khong de man hinh logic qua nho
    while (n > d && (width * d / n < 176 || height * d / n < 208)) {
      if (d == 2) { n = 1; d = 1; } else if (n == 2) { n = 3; d = 2; } else { n--; }
    }
    int lw = width * d / n;
    int lh = height * d / n;
    if (d == 2) {   // x1.5: logic chan de chia khoi 2x2 -> 3x3
      lw &= ~1;
      lh &= ~1;
    }
    boolean changed = n != num || d != den || lw != logW || lh != logH;
    num = n;
    den = d;
    scale = (n + d - 1) / d;
    logW = lw;
    logH = lh;
    offX = (width - lw * n / d) / 2;
    offY = (height - lh * n / d) / 2;
    if (changed) {
      buffer = null;
      src = null;
      rows = null;
    }
    return changed;
  }

  public static int logicalWidth(int width) { return scaled() ? logW : width; }
  public static int logicalHeight(int height) { return scaled() ? logH : height; }

  /** Doi toa do cham man hinh that -> toa do logic cua game. */
  public static int toLogicalX(int x) {
    if (!scaled()) return x;
    int v = (x - offX) * den / num;
    return v < 0 ? 0 : (v >= logW ? logW - 1 : v);
  }

  public static int toLogicalY(int y) {
    if (!scaled()) return y;
    int v = (y - offY) * den / num;
    return v < 0 ? 0 : (v >= logH ? logH - 1 : v);
  }

  /** Graphics de game ve len: anh dem neu dang phong to, nguoc lai chinh man hinh. */
  public static Graphics begin(Graphics screen) {
    ScreenScaler.screen = screen;
    keyed = false;
    if (!scaled()) return screen;
    try {
      if (buffer == null) {
        buffer = Image.createImage(logW, logH);
      }
      keyed = HdWorld.enabled;
      HdWorld.uiFrameBegin(keyed);
      if (keyed) {
        // the gioi HD se ve thang len man hinh that: xoa man hinh that truoc
        screen.setClip(0, 0, realW, realH);
        screen.setColor(0);
        screen.fillRect(0, 0, realW, realH);
      }
      return buffer.getGraphics();
    } catch (Throwable t) {   // het bo nho: quay ve ve truc tiep
      num = den = scale = 1;
      buffer = null;
      return screen;
    }
  }

  /** Phong to anh dem len man hinh that. */
  /** Dang mo menu toan man hinh: lam toi canh game phia sau (chi o che do HD, the gioi ve thang len man hinh that). */
  public static boolean dim = false;
  private static Image dimImg;
  private static int dimW;

  private static void drawDim(Graphics screen) {
    try {
      if (dimImg == null || dimW != realW) {
        int[] px = new int[realW * 16];
        java.util.Arrays.fill(px, 0xA0000000);
        dimImg = PngImage.create(px, realW, 16);
        dimW = realW;
      }
      for (int y = 0; y < realH; y += 16) screen.drawImage(dimImg, 0, y, 20);
    } catch (Throwable t) {
    }
  }

  public static void end(Graphics screen) {
    if (!scaled() || buffer == null) return;
    int lw = logW, lh = logH;
    if (src == null || src.length != lw * lh) src = new int[lw * lh];
    buffer.getRGB(src, 0, lw, 0, 0, lw, lh);
    screen.setClip(0, 0, realW, realH);
    if ((offX > 0 || offY > 0) && !keyed) {
      screen.setColor(0);
      screen.fillRect(0, 0, realW, realH);
    }
    if (keyed) {
      // mau khoa -> trong suot, con lai giu nguyen (alpha 255)
      for (int i = 0; i < src.length; i++) {
        int c = src[i] & 0xFFFFFF;
        src[i] = c == KEY ? 0 : (0xFF000000 | c);
      }
    }
    if (keyed && dim) drawDim(screen);
    if (den == 2) {
      endHalf(screen, lw, lh);
    } else {
      endInt(screen, lw, lh, num);
    }
    if (keyed) {
      // icon vat pham / nhan vat trong menu: thay bang anh HD o nhung diem chung nam tren cung
      long _tf = System.currentTimeMillis();
      HdWorld.flushUi(screen, src, lw, lh);
      Prof.add(Prof.FLUSHUI, System.currentTimeMillis() - _tf);
    }
  }

  /** Trung binh 2 diem; diem trong suot (alpha 0) nhuong cho diem dac. */
  private static int mid2(int a, int b) {
    if ((a >>> 24) == 0) return b;
    if ((b >>> 24) == 0) return a;
    if (a == b) return a;
    return 0xFF000000 | (((a & 0xFEFEFE) + (b & 0xFEFEFE)) >> 1);
  }

  /** x1.5: moi khoi 2x2 diem logic -> 3x3 diem that: goc = diem goc, canh = trung binh 2, giua = trung binh 4. */
  private static void endHalf(Graphics screen, int lw, int lh) {
    int outW = lw * 3 / 2, outH = lh * 3 / 2;
    if (rows == null || rows.length != outW * outH) rows = new int[outW * outH];
    for (int y = 0; y < lh; y += 2) {
      int r0 = y * lw, r1 = (y + 1) * lw;
      int o0 = (y * 3 / 2) * outW, o1 = o0 + outW, o2 = o1 + outW;
      for (int x = 0; x < lw; x += 2) {
        int a = src[r0 + x], b = src[r0 + x + 1], c = src[r1 + x], d = src[r1 + x + 1];
        int ox = x * 3 / 2;
        int ab = mid2(a, b), cd = mid2(c, d);
        rows[o0 + ox] = a;
        rows[o0 + ox + 1] = ab;
        rows[o0 + ox + 2] = b;
        rows[o1 + ox] = mid2(a, c);
        rows[o1 + ox + 1] = mid2(ab, cd);
        rows[o1 + ox + 2] = mid2(b, d);
        rows[o2 + ox] = c;
        rows[o2 + ox + 1] = cd;
        rows[o2 + ox + 2] = d;
      }
    }
    if (!keyed) {
      screen.drawRGB(rows, 0, outW, offX, offY, outW, outH, false);
      return;
    }
    drawRuns(screen, rows, outW, outH, 1);
  }

  /**
   * Chi ve cac doan diem dac (alpha != 0) cua mang 'px' (rong w, cao h, moi hang logic = k hang that, k=1 neu
   * mang da o do phan giai that). Cac hang lien tiep co cung bo doan duoc gop thanh 1 lenh drawRGB.
   * Khong dung kenh alpha cua drawRGB (mot so emulator ve diem trong suot thanh mau den).
   */
  private static void drawRuns(Graphics screen, int[] px, int w, int h, int k) {
    if (runA == null || runA.length < w + 2) {
      runA = new int[w + 2];
      runB = new int[w + 2];
    }
    int[] cur = runA, prev = runB;
    int prevN = -1, groupStart = 0;
    for (int y = 0; y <= h; y++) {
      int n = 0;
      if (y < h) {
        int row = y * k * w;
        int x = 0;
        while (x < w) {
          while (x < w && (px[row + x] >>> 24) == 0) x++;
          if (x >= w) break;
          int x0 = x;
          while (x < w && (px[row + x] >>> 24) != 0) x++;
          cur[n++] = x0;
          cur[n++] = x;
        }
      }
      boolean same = y < h && n == prevN;
      for (int i = 0; same && i < n; i++) if (cur[i] != prev[i]) same = false;
      if (!same) {
        if (prevN > 0) {
          int gh = (y - groupStart) * k;
          for (int i = 0; i < prevN; i += 2) {
            int x0 = prev[i], x1 = prev[i + 1];
            screen.drawRGB(px, groupStart * k * w + x0, w, offX + x0, offY + groupStart * k, x1 - x0, gh, false);
            Prof.drawRgbCalls++;
          }
        }
        int[] t = prev;
        prev = cur;
        cur = t;
        prevN = n;
        groupStart = y;
      }
    }
  }

  /** He so nguyen s: Scale2x / Scale3x + nhan khoi. */
  private static void endInt(Graphics screen, int lw, int lh, int s) {
    int outW = lw * s;
    // ca khung hinh phong to trong mot mang -> ve bang it lenh drawRGB nhat (moi lenh tren emulator rat ton)
    if (rows == null || rows.length != outW * lh * s) rows = new int[outW * lh * s];
    int base;       // he so cua thuat toan lam net (2 hoac 3)
    if (!sharp) base = 1;
    else if (s % 3 == 0) base = 3;
    else if (s % 2 == 0) base = 2;
    else base = 1;
    int block = s / base;   // phong to vuong khoi them sau thuat toan
    int[] e = new int[9];
    for (int y = 0; y < lh; y++) {
      int row = y * lw;
      int up = (y > 0 ? y - 1 : y) * lw;
      int dn = (y < lh - 1 ? y + 1 : y) * lw;
      for (int x = 0; x < lw; x++) {
        int xl = x > 0 ? x - 1 : x;
        int xr = x < lw - 1 ? x + 1 : x;
        int E = src[row + x];
        if (base == 1) {
          e[0] = E;
        } else {
          int B = src[up + x], D = src[row + xl], F = src[row + xr], H = src[dn + x];
          if (base == 2) {
            if (B != H && D != F) {
              e[0] = D == B ? D : E;
              e[1] = B == F ? F : E;
              e[2] = D == H ? D : E;
              e[3] = H == F ? F : E;
            } else {
              e[0] = e[1] = e[2] = e[3] = E;
            }
          } else {
            int A = src[up + xl], C = src[up + xr], G = src[dn + xl], I = src[dn + xr];
            if (B != H && D != F) {
              e[0] = D == B ? D : E;
              e[1] = (D == B && E != C) || (B == F && E != A) ? B : E;
              e[2] = B == F ? F : E;
              e[3] = (D == B && E != G) || (D == H && E != A) ? D : E;
              e[4] = E;
              e[5] = (B == F && E != I) || (H == F && E != C) ? F : E;
              e[6] = D == H ? D : E;
              e[7] = (D == H && E != I) || (H == F && E != G) ? H : E;
              e[8] = H == F ? F : E;
            } else {
              for (int k = 0; k < 9; k++) e[k] = E;
            }
          }
        }
        // ghi base x base diem anh, moi diem la mot khoi block x block
        int ox = x * s;
        for (int sy = 0; sy < base; sy++) {
          for (int sx = 0; sx < base; sx++) {
            int c = e[sy * base + sx];
            if (keyed && (c >>> 24) == 0) {
              c = E;   // khong lay mau trong suot tu diem lang gieng (tranh cham den o mep)
            }
            int py = y * s + sy * block;
            int px = ox + sx * block;
            for (int by = 0; by < block; by++) {
              int o = (py + by) * outW + px;
              for (int bx = 0; bx < block; bx++) rows[o + bx] = c;
            }
          }
        }
      }
    }
    if (!keyed) {
      screen.drawRGB(rows, 0, outW, offX, offY, outW, lh * s, false);   // 1 lenh cho ca khung hinh
      return;
    }
    // doan diem tinh tren hang logic (nhanh hon), ve theo nhom hang that
    drawRunsInt(screen, lw, lh, s, outW);
  }

  private static void drawRunsInt(Graphics screen, int lw, int lh, int s, int outW) {
    if (runA == null || runA.length < lw + 2) {
      runA = new int[lw + 2];
      runB = new int[lw + 2];
    }
    int[] cur = runA, prev = runB;
    int prevN = -1, groupStart = 0;
    for (int y = 0; y <= lh; y++) {
      int n = 0;
      if (y < lh) {
        int row = y * lw;
        int x = 0;
        while (x < lw) {
          while (x < lw && (src[row + x] >>> 24) == 0) x++;
          if (x >= lw) break;
          int x0 = x;
          while (x < lw && (src[row + x] >>> 24) != 0) x++;
          cur[n++] = x0;
          cur[n++] = x;
        }
      }
      boolean same = y < lh && n == prevN;
      for (int i = 0; same && i < n; i++) if (cur[i] != prev[i]) same = false;
      if (!same) {
        if (prevN > 0) {
          int gh = (y - groupStart) * s;
          for (int i = 0; i < prevN; i += 2) {
            int x0 = prev[i], x1 = prev[i + 1];
            screen.drawRGB(rows, groupStart * s * outW + x0 * s, outW, offX + x0 * s, offY + groupStart * s, (x1 - x0) * s, gh, false);
            Prof.drawRgbCalls++;
          }
        }
        int[] t = prev;
        prev = cur;
        cur = t;
        prevN = n;
        groupStart = y;
      }
    }
  }
}
