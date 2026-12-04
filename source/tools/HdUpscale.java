import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Tao bo anh HD x3 cho client Long Tinh bang thuat toan xBR (Hyllian, level 2, 3x) co ho tro alpha.
 *
 *   java HdUpscale <thu_muc_nguon> <thu_muc_dich> [thu_muc_con ...]
 *
 * Vi du: java HdUpscale server/downloads/highend client_hd orge npc naked hair equip weapon tile building
 * Anh trong thu muc "tile" duoc xu ly tung o 16x16 rieng (khong lem sang o ben canh).
 * Anh da co ban HD ve tay o thu muc dich (dat ten giong) se KHONG bi ghi de neu file moi hon file nguon.
 */
public class HdUpscale {

  public static void main(String[] a) throws Exception {
    if (a.length < 2) {
      System.out.println("java HdUpscale <nguon> <dich> [thu_muc_con ...]");
      return;
    }
    File src = new File(a[0]), dst = new File(a[1]);
    List<String> dirs = new ArrayList<String>();
    for (int i = 2; i < a.length; i++) dirs.add(a[i]);
    if (dirs.isEmpty()) {
      for (File f : src.listFiles()) if (f.isDirectory()) dirs.add(f.getName());
    }
    int n = 0, skip = 0, fail = 0;
    long t0 = System.currentTimeMillis();
    for (String d : dirs) {
      File sd = new File(src, d);
      if (!sd.isDirectory()) continue;
      File[] files = sd.listFiles();
      if (files == null) continue;
      for (File f : files) {
        if (!f.getName().toLowerCase().endsWith(".png")) continue;
        File out = new File(new File(dst, d), f.getName());
        if (out.exists() && out.lastModified() >= f.lastModified()) {
          skip++;
          continue;
        }
        try {
          BufferedImage in = ImageIO.read(f);
          if (in == null) {
            fail++;
            continue;
          }
          BufferedImage hd = d.equals("tile") ? scaleTiles(in, 16) : scale3x(in);
          out.getParentFile().mkdirs();
          ImageIO.write(hd, "png", out);
          n++;
        } catch (Exception e) {
          fail++;
          System.out.println("Loi " + f + ": " + e);
        }
      }
      System.out.println(d + ": xong");
    }
    System.out.println("Tao " + n + " anh HD, bo qua " + skip + " (da co), loi " + fail + ", " + (System.currentTimeMillis() - t0) / 1000 + " giay");
  }

  // ------------------------------------------------------------------ tien ich anh
  static int[] argb(BufferedImage im) {
    int w = im.getWidth(), h = im.getHeight();
    int[] p = new int[w * h];
    im.getRGB(0, 0, w, h, p, 0, w);
    for (int i = 0; i < p.length; i++) if ((p[i] >>> 24) == 0) p[i] = 0;   // chuan hoa diem trong suot
    return p;
  }

  static BufferedImage toImage(int[] p, int w, int h) {
    BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    o.setRGB(0, 0, w, h, p, 0, w);
    return o;
  }

  static BufferedImage scale3x(BufferedImage im) {
    int w = im.getWidth(), h = im.getHeight();
    return toImage(xbr3x(argb(im), w, h), w * 3, h * 3);
  }

  /** Bo tile: phong to tung o rieng. */
  static BufferedImage scaleTiles(BufferedImage im, int t) {
    int w = im.getWidth(), h = im.getHeight();
    int[] all = argb(im);
    int[] out = new int[w * 3 * h * 3];
    for (int ty = 0; ty + t <= h; ty += t) {
      for (int tx = 0; tx + t <= w; tx += t) {
        int[] cell = new int[t * t];
        for (int y = 0; y < t; y++) System.arraycopy(all, (ty + y) * w + tx, cell, y * t, t);
        int[] c3 = xbr3x(cell, t, t);
        for (int y = 0; y < t * 3; y++) System.arraycopy(c3, y * t * 3, out, (ty * 3 + y) * w * 3 + tx * 3, t * 3);
      }
    }
    return toImage(out, w * 3, h * 3);
  }

  // ------------------------------------------------------------------ xBR 3x
  static int px(int[] s, int w, int h, int x, int y) {
    if (x < 0) x = 0;
    if (y < 0) y = 0;
    if (x >= w) x = w - 1;
    if (y >= h) y = h - 1;
    return s[y * w + x];
  }

  /** Khoang cach mau theo YUV + alpha (giong xBR). */
  static int df(int a, int b) {
    if (a == b) return 0;
    int aa = a >>> 24, ba = b >>> 24;
    if (aa == 0 && ba == 0) return 0;
    if ((aa == 0) != (ba == 0)) return 1000;         // canh trong suot <-> dac: rat khac
    int r1 = (a >> 16) & 255, g1 = (a >> 8) & 255, b1 = a & 255;
    int r2 = (b >> 16) & 255, g2 = (b >> 8) & 255, b2 = b & 255;
    int y1 = (299 * r1 + 587 * g1 + 114 * b1) / 1000;
    int y2 = (299 * r2 + 587 * g2 + 114 * b2) / 1000;
    int u1 = (-169 * r1 - 331 * g1 + 500 * b1) / 1000 + 128;
    int u2 = (-169 * r2 - 331 * g2 + 500 * b2) / 1000 + 128;
    int v1 = (500 * r1 - 419 * g1 - 81 * b1) / 1000 + 128;
    int v2 = (500 * r2 - 419 * g2 - 81 * b2) / 1000 + 128;
    return 48 * Math.abs(y1 - y2) + 7 * Math.abs(u1 - u2) + 6 * Math.abs(v1 - v2) + Math.abs(aa - ba);
  }

  static boolean eq(int a, int b) {
    return df(a, b) < 155;
  }

  /** dst + (src - dst) * n / 256, tron trong khong gian premultiplied alpha. */
  static int blend(int dst, int src, int n) {
    int da = dst >>> 24, sa = src >>> 24;
    int oa = da + (sa - da) * n / 256;
    if (oa <= 0) return 0;
    int dr = ((dst >> 16) & 255) * da, dg = ((dst >> 8) & 255) * da, db = (dst & 255) * da;
    int sr = ((src >> 16) & 255) * sa, sg = ((src >> 8) & 255) * sa, sb = (src & 255) * sa;
    int r = (dr + (sr - dr) * n / 256) / oa;
    int g = (dg + (sg - dg) * n / 256) / oa;
    int b = (db + (sb - db) * n / 256) / oa;
    if (r > 255) r = 255;
    if (g > 255) g = 255;
    if (b > 255) b = 255;
    return (oa << 24) | (r << 16) | (g << 8) | b;
  }

  static int[] xbr3x(int[] s, int w, int h) {
    int ow = w * 3;
    int[] o = new int[ow * h * 3];
    int[] E = new int[9];
    for (int y = 0; y < h; y++) {
      for (int x = 0; x < w; x++) {
        int a1 = px(s, w, h, x - 1, y - 2), b1 = px(s, w, h, x, y - 2), c1 = px(s, w, h, x + 1, y - 2);
        int a0 = px(s, w, h, x - 2, y - 1), pa = px(s, w, h, x - 1, y - 1), pb = px(s, w, h, x, y - 1), pc = px(s, w, h, x + 1, y - 1), c4 = px(s, w, h, x + 2, y - 1);
        int d0 = px(s, w, h, x - 2, y), pd = px(s, w, h, x - 1, y), pe = px(s, w, h, x, y), pf = px(s, w, h, x + 1, y), f4 = px(s, w, h, x + 2, y);
        int g0 = px(s, w, h, x - 2, y + 1), pg = px(s, w, h, x - 1, y + 1), ph = px(s, w, h, x, y + 1), pi = px(s, w, h, x + 1, y + 1), i4 = px(s, w, h, x + 2, y + 1);
        int g5 = px(s, w, h, x - 1, y + 2), h5 = px(s, w, h, x, y + 2), i5 = px(s, w, h, x + 1, y + 2);
        for (int k = 0; k < 9; k++) E[k] = pe;
        filtro(E, pe, pi, ph, pf, pg, pc, pd, pb, pa, g5, c4, g0, d0, c1, b1, f4, i4, h5, i5, a0, a1, 0, 1, 2, 3, 4, 5, 6, 7, 8);
        filtro(E, pe, pc, pf, pb, pi, pa, ph, pd, pg, i4, a1, i5, h5, a0, d0, b1, c1, f4, c4, g5, g0, 6, 3, 0, 7, 4, 1, 8, 5, 2);
        filtro(E, pe, pa, pb, pd, pc, pg, pf, ph, pi, c1, g0, c4, f4, g5, h5, d0, a0, b1, a1, i4, i5, 8, 7, 6, 5, 4, 3, 2, 1, 0);
        filtro(E, pe, pg, pd, ph, pa, pi, pb, pf, pc, a0, i5, a1, b1, i4, f4, h5, g5, d0, g0, c1, c4, 2, 5, 8, 1, 4, 7, 0, 3, 6);
        int base = (y * 3) * ow + x * 3;
        o[base] = E[0]; o[base + 1] = E[1]; o[base + 2] = E[2];
        o[base + ow] = E[3]; o[base + ow + 1] = E[4]; o[base + ow + 2] = E[5];
        o[base + 2 * ow] = E[6]; o[base + 2 * ow + 1] = E[7]; o[base + 2 * ow + 2] = E[8];
      }
    }
    return o;
  }

  /** Mot goc cua xBR level 2 (che do 3x), theo cai dat goc cua Hyllian. */
  static void filtro(int[] E, int PE, int PI, int PH, int PF, int PG, int PC, int PD, int PB, int PA,
                     int G5, int C4, int G0, int D0, int C1, int B1, int F4, int I4, int H5, int I5, int A0, int A1,
                     int N0, int N1, int N2, int N3, int N4, int N5, int N6, int N7, int N8) {
    boolean ex = PE != PH && PE != PF;
    if (!ex) return;
    int e = df(PE, PC) + df(PE, PG) + df(PI, H5) + df(PI, F4) + (df(PH, PF) << 2);
    int i = df(PH, PD) + df(PH, I5) + df(PF, I4) + df(PF, PB) + (df(PE, PI) << 2);
    if (e < i && (!eq(PF, PB) && !eq(PH, PD) || eq(PE, PI) && (!eq(PF, I4) && !eq(PH, I5)) || eq(PE, PG) || eq(PE, PC))) {
      int ke = df(PF, PG), ki = df(PH, PC);
      boolean ex2 = PE != PC && PB != PC, ex3 = PE != PG && PD != PG;
      int px = df(PE, PF) <= df(PE, PH) ? PF : PH;
      if (((ke << 1) <= ki) && ex3 || (ke >= (ki << 1)) && ex2) {
        // LEFT_UP_2_3X
        E[N7] = blend(E[N7], px, 192);
        E[N6] = blend(E[N6], px, 64);
        E[N5] = E[N7];
        E[N2] = E[N6];
        E[N8] = px;
      } else if (((ke << 1) <= ki) && ex3) {
        // LEFT_2_3X
        E[N7] = blend(E[N7], px, 192);
        E[N5] = blend(E[N5], px, 64);
        E[N6] = blend(E[N6], px, 64);
        E[N8] = px;
      } else if ((ke >= (ki << 1)) && ex2) {
        // UP_2_3X
        E[N5] = blend(E[N5], px, 192);
        E[N7] = blend(E[N7], px, 64);
        E[N2] = blend(E[N2], px, 64);
        E[N8] = px;
      } else {
        // DIA_3X
        E[N8] = blend(E[N8], px, 224);
        E[N5] = blend(E[N5], px, 32);
        E[N7] = blend(E[N7], px, 32);
      }
    } else if (e <= i) {
      E[N8] = blend(E[N8], df(PE, PF) <= df(PE, PH) ? PF : PH, 128);
    }
  }
}
