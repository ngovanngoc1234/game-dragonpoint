package javax.microedition.lcdui;

import java.awt.image.BufferedImage;
import java.io.*;
import lt.hd.Hd;

/**
 * Anh MIDP tren Java2D. Anh doc tu PNG giu ban x1 (cho getRGB) + sha1 de lay ban HD luc ve.
 * Anh ve duoc (createImage(w,h)) co bo dem o he so Hd.mutableFactor de ve len van net.
 */
public class Image {
  /** ban x1 (anh bat bien) */
  BufferedImage bi;
  /** anh ve duoc: bo dem o he so mf */
  BufferedImage back;
  int mf = 1;
  final int w, h;
  String sha;
  /** anh HD gan san (vd vung cat cua anh HD) */
  BufferedImage hdFixed;
  int hdFixedF;
  /** anh cat tu anh goc (createImage(Image,x,y,w,h,t)): lay ban HD tu anh cha khi can */
  Image parent;
  int px, py, pt;

  Image(BufferedImage b) {
    bi = b; w = b.getWidth(); h = b.getHeight();
  }

  private Image(int w, int h, int f) {
    this.w = w; this.h = h; this.mf = f;
    back = new BufferedImage(Math.max(1, w * f), Math.max(1, h * f), BufferedImage.TYPE_INT_ARGB);
    java.awt.Graphics2D g = back.createGraphics();
    g.setColor(java.awt.Color.WHITE);
    g.fillRect(0, 0, back.getWidth(), back.getHeight());
    g.dispose();
  }

  public static Image createImage(int w, int h) {
    if (w <= 0 || h <= 0) throw new IllegalArgumentException();
    return new Image(w, h, Hd.mutableFactor);
  }

  public static Image createImage(String name) throws IOException {
    String n = name.startsWith("/") ? name : "/" + name;
    InputStream in = Image.class.getResourceAsStream(n);
    if (in == null) throw new IOException(name);
    try {
      return createImage(in);
    } finally {
      in.close();
    }
  }

  public static Image createImage(Image s) {
    if (s.back == null) return s;
    Image c = new Image(s.toX1());
    return c;
  }

  private static final String MISS_DIR = System.getProperty("lt.hdmiss");

  public static Image createImage(byte[] d, int o, int l) {
    try {
      BufferedImage raw = javax.imageio.ImageIO.read(new ByteArrayInputStream(d, o, l));
      if (raw == null) throw new IllegalArgumentException("anh loi");
      Image im = new Image(Hd.toArgb(raw));
      String sha = Hd.sha1(d, o, l);
      if (Hd.has(sha)) {
        im.sha = sha;
        Hd.prefetch(sha, Hd.pickFactor(Hd.scale), im.w, im.h);   // nap truoc anh HD lon o luong nen
      } else if (MISS_DIR != null) {
        // -Dlt.hdmiss=THU_MUC: luu anh chua co ban HD (de nang cap sau)
        try {
          java.nio.file.Path p = java.nio.file.Paths.get(MISS_DIR, sha + ".png");
          if (!java.nio.file.Files.exists(p)) {
            java.nio.file.Files.createDirectories(p.getParent());
            java.nio.file.Files.write(p, java.util.Arrays.copyOfRange(d, o, o + l));
          }
        } catch (IOException ignore) {}
      }
      return im;
    } catch (IOException e) {
      throw new IllegalArgumentException(e);
    }
  }

  public static Image createImage(InputStream s) throws IOException {
    ByteArrayOutputStream bo = new ByteArrayOutputStream();
    byte[] buf = new byte[8192];
    int n;
    while ((n = s.read(buf)) > 0) bo.write(buf, 0, n);
    byte[] d = bo.toByteArray();
    return createImage(d, 0, d.length);
  }

  public static Image createImage(Image i, int x, int y, int w, int h, int t) {
    BufferedImage x1 = Gfx.region(i.toX1(), x, y, w, h, t, 1);
    Image r = new Image(x1);
    // vung cat cua anh co ban HD: cat ban HD khi ve lan dau (anh HD lon co the dang nap o luong nen)
    if (i.back == null && (i.sha != null || i.parent != null)) {
      r.parent = i; r.px = x; r.py = y; r.pt = t;
    }
    return r;
  }

  public static Image createRGBImage(int[] r, int w, int h, boolean a) {
    BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    int[] px = new int[w * h];
    for (int i = 0; i < w * h; i++) px[i] = a ? r[i] : (r[i] | 0xFF000000);
    b.setRGB(0, 0, w, h, px, 0, w);
    return new Image(b);
  }

  public Graphics getGraphics() {
    if (back == null) throw new IllegalStateException("anh bat bien");
    return new Graphics(back.createGraphics(), mf, w, h);
  }

  public boolean isMutable() {
    return back != null;
  }

  public int getWidth() {
    return w;
  }

  public int getHeight() {
    return h;
  }

  public void getRGB(int[] r, int o, int s, int x, int y, int ww, int hh) {
    if (back == null) {
      for (int j = 0; j < hh; j++) bi.getRGB(x, y + j, ww, 1, r, o + j * s, ww);
      return;
    }
    for (int j = 0; j < hh; j++)
      for (int i = 0; i < ww; i++)
        r[o + j * s + i] = back.getRGB((x + i) * mf + mf / 2, (y + j) * mf + mf / 2);
  }

  BufferedImage toX1() {
    if (back == null) return bi;
    if (mf == 1) return back;
    BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    java.awt.Graphics2D g = b.createGraphics();
    g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    g.drawImage(back, 0, 0, w, h, null);
    g.dispose();
    return b;
  }

  /** {BufferedImage, Integer he so} tot nhat de ve o he so muon co. */
  Object[] source(int want) {
    if (back != null) return new Object[] { back, mf };
    if (parent != null && want > 1 && hdFixedF != want) {
      Object[] ps = parent.source(want);
      int f = (Integer) ps[1];
      if (f == want) {
        hdFixed = Gfx.region((BufferedImage) ps[0], px, py, w, h, pt, f);
        hdFixedF = f;
      }
    }
    if (hdFixed != null && (want > 1 || parent == null)) return new Object[] { hdFixed, hdFixedF };
    if (sha != null && want > 1) {
      BufferedImage b = Hd.hdImage(sha, want, w, h);
      if (b != null && b.getWidth() == w * want && b.getHeight() == h * want) return new Object[] { b, want };
    }
    return new Object[] { bi, 1 };
  }
}
