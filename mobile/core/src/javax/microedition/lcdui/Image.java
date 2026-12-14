package javax.microedition.lcdui;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import java.io.*;
import lt.hd.Hd;
import lt.hd.Host;

/**
 * Anh MIDP tren libGDX.
 * - Anh bat bien: giu Pixmap x1 (CPU, cho getRGB / cat vung) + sha1 de lay ban HD; Texture tao luc ve (luong GL).
 * - Anh ve duoc (createImage(w,h)): FrameBuffer o he so mf, tao luc ve lan dau (luong GL), nen trang nhu MIDP.
 */
public class Image {
  Pixmap px;                 // ban x1 (anh bat bien)
  private Texture tex1;      // texture cua px
  private boolean nearest;   // anh pixel nho (vd hieu ung phat sang vu khi): phong to giu net, khong nhoe

  /** Lay mau diem gan nhat khi phong to (goi truoc lan ve dau). */
  public void setNearest(boolean b) { nearest = b; }
  final int w, h;
  String sha;
  /** vung cat khong xoay cua anh co ban HD: ve bang texture HD cua anh cha */
  Image parent;
  int ox, oy;
  // anh ve duoc
  final boolean mutable;
  final int mf;
  private FrameBuffer fbo;

  private Image(Pixmap p) {
    px = p; w = p.getWidth(); h = p.getHeight(); mutable = false; mf = 1;
  }

  private Image(int w, int h, int f) {
    this.w = w; this.h = h; this.mf = f; mutable = true;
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
    if (!s.mutable) return s;
    int[] rgb = new int[s.w * s.h];
    s.getRGB(rgb, 0, s.w, 0, 0, s.w, s.h);
    return createRGBImage(rgb, s.w, s.h, true);
  }

  public static Image createImage(byte[] d, int o, int l) {
    Pixmap raw;
    try {
      raw = new Pixmap(d, o, l);
    } catch (Throwable e) {
      throw new IllegalArgumentException("anh loi");
    }
    Image im = new Image(rgba(raw));
    String sha = Hd.key(Hd.sha1(d, o, l));
    if (Hd.has(sha)) im.sha = sha;
    return im;
  }

  static Pixmap rgba(Pixmap p) {
    if (p.getFormat() == Pixmap.Format.RGBA8888) return p;
    Pixmap c = new Pixmap(p.getWidth(), p.getHeight(), Pixmap.Format.RGBA8888);
    c.setBlending(Pixmap.Blending.None);
    c.drawPixmap(p, 0, 0);
    p.dispose();
    return c;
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
    int[] src = new int[w * h];
    i.getRGB(src, 0, w, x, y, w, h);
    boolean sw = Gfx.swaps(t);
    int dw = sw ? h : w, dh = sw ? w : h;
    int[] out = new int[dw * dh];
    for (int yy = 0; yy < h; yy++) {
      for (int xx = 0; xx < w; xx++) {
        int[] p = Gfx.map(t, xx, yy, w, h);
        out[p[1] * dw + p[0]] = src[yy * w + xx];
      }
    }
    Image r = createRGBImage(out, dw, dh, true);
    if (t == 0 && !i.mutable && (i.sha != null || i.parent != null)) {
      if (i.parent != null) { r.parent = i.parent; r.ox = i.ox + x; r.oy = i.oy + y; }
      else { r.parent = i; r.ox = x; r.oy = y; }
    }
    return r;
  }

  public static Image createRGBImage(int[] r, int w, int h, boolean a) {
    Pixmap p = new Pixmap(w, h, Pixmap.Format.RGBA8888);
    java.nio.ByteBuffer b = p.getPixels();
    b.position(0);
    for (int i = 0; i < w * h; i++) {
      int c = r[i];
      int al = a ? (c >>> 24) : 255;
      b.put((byte) (c >> 16)).put((byte) (c >> 8)).put((byte) c).put((byte) al);
    }
    b.position(0);
    return new Image(p);
  }

  public Graphics getGraphics() {
    if (!mutable) throw new IllegalStateException("anh bat bien");
    return new Graphics(this);
  }

  public boolean isMutable() { return mutable; }
  public int getWidth() { return w; }
  public int getHeight() { return h; }

  public void getRGB(int[] r, int o, int s, int x, int y, int ww, int hh) {
    if (mutable) {
      Host.readPixels(this, r, o, s, x, y, ww, hh);
      return;
    }
    java.nio.ByteBuffer b = px.getPixels();
    int W = px.getWidth();
    for (int j = 0; j < hh; j++) {
      for (int i = 0; i < ww; i++) {
        int p = ((y + j) * W + (x + i)) * 4;
        int R = b.get(p) & 255, G = b.get(p + 1) & 255, B = b.get(p + 2) & 255, A = b.get(p + 3) & 255;
        r[o + j * s + i] = (A << 24) | (R << 16) | (G << 8) | B;
      }
    }
  }

  // ------------------------------------------------------------ chi goi o luong GL
  /** FrameBuffer cua anh ve duoc (tao lan dau: nen trang). */
  public FrameBuffer fbo() {
    if (fbo == null) {
      fbo = new FrameBuffer(Pixmap.Format.RGBA8888, Math.max(1, w * mf), Math.max(1, h * mf), false);
      fbo.getColorBufferTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
      lt.gdx.Gr.end();
      fbo.begin();
      com.badlogic.gdx.Gdx.gl.glClearColor(1, 1, 1, 1);
      com.badlogic.gdx.Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
      fbo.end();
    }
    return fbo;
  }

  /** Nguon de ve: texture, he so, goc (don vi logic trong texture), lat doc. */
  public static final class Src {
    public Texture t;
    public int f;
    public float ox, oy;
    public boolean flipV;
  }

  public Src source(int want) {
    Src s = new Src();
    if (mutable) {
      s.t = fbo().getColorBufferTexture(); s.f = mf; s.flipV = true;
      return s;
    }
    Image base0 = parent != null ? parent : this;
    // ban he so 'want' khong co (vd x4 chi co mot phan): lui xuong he so nho hon
    while (want > 2 && base0.sha != null && Hd.missing(base0.sha, want)) want--;
    if (want > 1) {
      Image base = base0;
      Texture t = base.sha == null ? null : Hd.texture(base.sha, want);
      if (t != null && t.getWidth() == base.w * want && t.getHeight() == base.h * want) {
        s.t = t; s.f = want;
        s.ox = parent != null ? ox : 0; s.oy = parent != null ? oy : 0;
        return s;
      }
    }
    if (tex1 == null) {
      tex1 = new Texture(px);
      Texture.TextureFilter tf = nearest ? Texture.TextureFilter.Nearest : Texture.TextureFilter.Linear;
      tex1.setFilter(tf, tf);
    }
    s.t = tex1; s.f = 1;
    return s;
  }

  /** Co ban HD (de hdIcon biet ve duoc hay khong). */
  public boolean hasHd() {
    return !mutable && ((parent != null && parent.sha != null) || sha != null);
  }
}
