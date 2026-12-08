package javax.microedition.lcdui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import lt.hd.Hd;

/**
 * Graphics MIDP ve bang Java2D o do phan giai that: toa do game la don vi logic, Graphics2D ben duoi
 * duoc phong to he so 'base'. Anh lay ban HD gan he so nhat, chu la phong vector.
 */
public class Graphics {
  public static final int HCENTER = 1, VCENTER = 2, LEFT = 4, RIGHT = 8, TOP = 16, BOTTOM = 32, BASELINE = 64;
  public static final int SOLID = 0, DOTTED = 1;

  final Graphics2D g;
  double base;              // he so dang dung (= base0, hoac base0 * worldZoom khi ve canh map)
  private final double base0;
  private int[] zoomSave;
  private int tx, ty, col, stroke;
  private int ax, ay, aw, ah;   // vung cat tuyet doi (chua tinh translate), don vi logic
  private final int limW, limH;
  private Font font = Font.getDefaultFont();

  /** g: Graphics2D cua bo dem diem anh that; base: so diem anh that / 1 don vi logic; (w,h): kich thuoc logic. */
  public Graphics(Graphics2D g, double base, int w, int h) {
    this.g = g;
    this.base = base;
    this.base0 = base;
    limW = w; limH = h;
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
    g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    ax = 0; ay = 0; aw = w; ah = h;
    apply();
    g.setColor(Color.BLACK);
  }

  private void apply() {
    AffineTransform t = AffineTransform.getScaleInstance(base, base);
    t.translate(tx + boxOX, ty + boxOY);
    g.setTransform(t);
    g.setClip(ax - tx, ay - ty, Math.max(0, aw), Math.max(0, ah));
  }

  /**
   * Bat/tat phong rieng canh map (lt.hd.Hd.worldZoom). Bat: toa do logic cua canh nho lai 1/k, ve to len k;
   * dich chuyen va vung cat dat lai cho ca khung canh. Tat: tra lai trang thai truoc khi bat. Client goi qua reflection.
   */
  private double boxOX, boxOY;
  /** trang thai truoc moi hop (long nhau duoc: HUD thu nho chua ban do nho) */
  private final java.util.ArrayDeque<double[]> boxStack = new java.util.ArrayDeque<>();

  /**
   * Ve phong k lan trong hop (x,y,w,h) (toa do hien tai): toa do ve tinh tu goc hop, cat theo hop.
   * Long nhau duoc (vd HUD thu nho 0.8 chua ban do nho). boxEnd() tra lai muc truoc.
   */
  public void boxScale(int x, int y, int w, int h, double k) {
    if (k <= 0 || boxStack.size() >= 8) return;
    boxStack.push(new double[] { tx, ty, ax, ay, aw, ah, base, boxOX, boxOY });
    // diem q trong hop -> diem cu x + q*k -> thiet bi base*(x + q*k + tx + boxOX)
    double X = tx + boxOX + x, Y = ty + boxOY + y;
    base = base * k;
    tx = 0; ty = 0;
    boxOX = X / k; boxOY = Y / k;
    ax = 0; ay = 0; aw = (int) Math.ceil(w / k); ah = (int) Math.ceil(h / k);
    apply();
  }

  public void boxEnd() {
    double[] s = boxStack.poll();
    if (s == null) return;
    tx = (int) s[0]; ty = (int) s[1]; ax = (int) s[2]; ay = (int) s[3]; aw = (int) s[4]; ah = (int) s[5];
    base = s[6]; boxOX = s[7]; boxOY = s[8];
    apply();
  }

  public void worldZoom(boolean on) {
    if (on) {
      double k = Hd.worldZoom;
      if (k == 1 || zoomSave != null) return;
      zoomSave = new int[] { tx, ty, ax, ay, aw, ah };
      base = base0 * k;
      tx = 0; ty = 0;
      ax = 0; ay = 0; aw = (int) Math.ceil(limW / k); ah = (int) Math.ceil(limH / k);
      apply();
    } else if (zoomSave != null) {
      int[] s = zoomSave;
      zoomSave = null;
      base = base0;
      tx = s[0]; ty = s[1]; ax = s[2]; ay = s[3]; aw = s[4]; ah = s[5];
      apply();
    }
  }

  public void translate(int x, int y) {
    tx += x; ty += y;
    apply();
  }

  public int getTranslateX() { return tx; }
  public int getTranslateY() { return ty; }

  public int getColor() { return col; }
  public int getRedComponent() { return (col >> 16) & 255; }
  public int getGreenComponent() { return (col >> 8) & 255; }
  public int getBlueComponent() { return col & 255; }
  public int getGrayScale() { return (getRedComponent() + getGreenComponent() + getBlueComponent()) / 3; }
  public void setColor(int r, int gg, int b) { setColor((r << 16) | (gg << 8) | b); }
  public void setColor(int rgb) { col = rgb & 0xFFFFFF; g.setColor(new Color(col)); }
  public void setGrayScale(int v) { setColor(v, v, v); }
  public Font getFont() { return font; }
  public void setFont(Font f) { font = f == null ? Font.getDefaultFont() : f; }
  public void setStrokeStyle(int s) { stroke = s; }
  public int getStrokeStyle() { return stroke; }

  public int getClipX() { return ax - tx; }
  public int getClipY() { return ay - ty; }
  public int getClipWidth() { return aw; }
  public int getClipHeight() { return ah; }

  public void clipRect(int x, int y, int w, int h) {
    int x1 = Math.max(ax, x + tx), y1 = Math.max(ay, y + ty);
    int x2 = Math.min(ax + aw, x + tx + w), y2 = Math.min(ay + ah, y + ty + h);
    ax = x1; ay = y1; aw = Math.max(0, x2 - x1); ah = Math.max(0, y2 - y1);
    apply();
  }

  public void setClip(int x, int y, int w, int h) {
    ax = x + tx; ay = y + ty; aw = Math.max(0, w); ah = Math.max(0, h);
    apply();
  }

  // ------------------------------------------------------------------ hinh
  public void drawLine(int x1, int y1, int x2, int y2) {
    // net 1 don vi logic: to cac o vuong de giong man hinh goc (khong mo)
    if (x1 == x2) { fillRect(x1, Math.min(y1, y2), 1, Math.abs(y2 - y1) + 1); return; }
    if (y1 == y2) { fillRect(Math.min(x1, x2), y1, Math.abs(x2 - x1) + 1, 1); return; }
    g.setStroke(new java.awt.BasicStroke(1f));
    g.drawLine(x1, y1, x2, y2);
  }

  public void fillRect(int x, int y, int w, int h) {
    nFill++;
    if (trace != null) tr("fill " + x + "," + y + "," + w + "," + h + " c" + Integer.toHexString(col));
    if (w > 0 && h > 0) g.fillRect(x, y, w, h);
  }

  public void drawRect(int x, int y, int w, int h) {
    if (w < 0 || h < 0) return;
    fillRect(x, y, w + 1, 1); fillRect(x, y + h, w + 1, 1);
    fillRect(x, y, 1, h + 1); fillRect(x + w, y, 1, h + 1);
  }

  public void drawRoundRect(int x, int y, int w, int h, int a, int b) {
    aa(true);
    g.setStroke(new java.awt.BasicStroke(1f));
    g.draw(new java.awt.geom.RoundRectangle2D.Float(x + .5f, y + .5f, w, h, a, b));
    aa(false);
  }

  public void fillRoundRect(int x, int y, int w, int h, int a, int b) {
    aa(true);
    g.fill(new java.awt.geom.RoundRectangle2D.Float(x, y, w, h, a, b));
    aa(false);
  }

  public void fillArc(int x, int y, int w, int h, int s, int a) {
    aa(true);
    g.fillArc(x, y, w, h, s, a);
    aa(false);
  }

  public void drawArc(int x, int y, int w, int h, int s, int a) {
    aa(true);
    g.setStroke(new java.awt.BasicStroke(1f));
    g.drawArc(x, y, w, h, s, a);
    aa(false);
  }

  public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
    aa(true);
    g.fillPolygon(new int[] { x1, x2, x3 }, new int[] { y1, y2, y3 }, 3);
    aa(false);
  }

  private void aa(boolean on) {
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, on ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
  }

  // ------------------------------------------------------------------ chu
  public void drawString(String s, int x, int y, int a) {
    if (s == null || s.isEmpty()) return;
    int w = font.stringWidth(s);
    if ((a & HCENTER) != 0) x -= w / 2;
    else if ((a & RIGHT) != 0) x -= w;
    int base;
    if ((a & BASELINE) != 0) base = y;
    else if ((a & BOTTOM) != 0) base = y - font.getDescent();
    else if ((a & VCENTER) != 0) base = y - font.getHeight() / 2 + font.getBaselinePosition();
    else base = y + font.getBaselinePosition();
    g.setFont(font.awt);
    g.drawString(s, x, base);
    if (font.isUnderlined()) fillRect(x, base + 1, w, 1);
  }

  public void drawSubstring(String s, int o, int l, int x, int y, int a) { drawString(s.substring(o, o + l), x, y, a); }
  public void drawChar(char c, int x, int y, int a) { drawString(String.valueOf(c), x, y, a); }
  public void drawChars(char[] d, int o, int l, int x, int y, int a) { drawString(new String(d, o, l), x, y, a); }

  // ------------------------------------------------------------------ anh
  private int want() {
    return Hd.pickFactor((float) base);
  }

  private void interp(int f) {
    // anh HD dung he so: lan can gan nhat (sac); phong to lech he so: song tuyen tinh
    double k = base / f;
    Object v = Math.abs(k - Math.rint(k)) < 0.01 ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BILINEAR;
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, v);
  }

  public static volatile int nImg, nReg, nFill;
  public static volatile java.io.PrintStream trace;
  private void tr(String s) { java.io.PrintStream t = trace; if (t != null) t.println(s + " tr=" + tx + "," + ty + " clip=" + ax + "," + ay + "," + aw + "," + ah); }
  public void drawImage(Image i, int x, int y, int a) {
    nImg++;
    if (trace != null && i != null) tr("img " + i.getWidth() + "x" + i.getHeight() + " @" + x + "," + y + " a" + a + (i.back != null ? " MUT" : ""));
    if (i == null) return;
    int w = i.getWidth(), h = i.getHeight();
    if ((a & HCENTER) != 0) x -= w / 2; else if ((a & RIGHT) != 0) x -= w;
    if ((a & VCENTER) != 0) y -= h / 2; else if ((a & BOTTOM) != 0) y -= h;
    Object[] s = i.source(want());
    BufferedImage b = (BufferedImage) s[0];
    int f = (Integer) s[1];
    interp(f);
    if (f == 1) g.drawImage(b, x, y, null);
    else g.drawImage(b, x, y, x + w, y + h, 0, 0, b.getWidth(), b.getHeight(), null);
  }

  public void drawRegion(Image i, int xs, int ys, int w, int h, int t, int xd, int yd, int a) {
    nReg++;
    if (trace != null && i != null) tr("reg " + i.getWidth() + "x" + i.getHeight() + " src" + xs + "," + ys + "," + w + "," + h + " t" + t + " @" + xd + "," + yd + " a" + a);
    if (i == null || w <= 0 || h <= 0) return;
    int dw = Gfx.swaps(t) ? h : w, dh = Gfx.swaps(t) ? w : h;
    if ((a & HCENTER) != 0) xd -= dw / 2; else if ((a & RIGHT) != 0) xd -= dw;
    if ((a & VCENTER) != 0) yd -= dh / 2; else if ((a & BOTTOM) != 0) yd -= dh;
    Object[] s = i.source(want());
    BufferedImage b = (BufferedImage) s[0];
    int f = (Integer) s[1];
    int sx = xs * f, sy = ys * f, sw = w * f, sh = h * f;
    if (sx < 0 || sy < 0 || sx + sw > b.getWidth() || sy + sh > b.getHeight()) {
      sx = Math.max(0, sx); sy = Math.max(0, sy);
      sw = Math.min(sw, b.getWidth() - sx); sh = Math.min(sh, b.getHeight() - sy);
      if (sw <= 0 || sh <= 0) return;
    }
    BufferedImage sub = b.getSubimage(sx, sy, sw, sh);
    interp(f);
    AffineTransform keep = g.getTransform();
    AffineTransform at = new AffineTransform();   // drawImage(img, at) noi tiep bien doi hien tai cua g
    at.translate(xd, yd);
    at.scale(1.0 / f, 1.0 / f);
    at.concatenate(Gfx.trans(t, sw, sh));
    g.drawImage(sub, at, null);
    g.setTransform(keep);
  }

  /**
   * Ve khung 9 manh tu anh assets-hd/ui/<name>.png o do phan giai that: 4 goc canh 'corner' (logic),
   * canh va giua keo gian. src = le cua anh nguon (px). Tra false neu khong co anh (client ve kieu cu).
   */
  public boolean frame9(String name, int x, int y, int w, int h, int corner, int src) {
    return frame9(name, x, y, w, h, corner, src, false);
  }

  /** Nhu tren; fill = ve ca phan giua (vd dai ruy bang). */
  public boolean frame9(String name, int x, int y, int w, int h, int corner, int src, boolean fill) {
    return nine(Hd.uiImage(name), x, y, w, h, corner, src, fill);
  }

  /**
   * Ve mot phan giao dien theo bo theme dang chon (lt.hd.Theme): khung, o do, nut, ruy bang...
   * Tra false neu theme khong khai bao phan nay (client ve kieu cu).
   */
  public boolean part(String name, int x, int y, int w, int h) {
    lt.hd.Theme.Part p = lt.hd.Theme.part(name);
    if (p == null) return false;
    int c = p.corner;
    if (p.cornerPct > 0) c = Math.max(c, Math.min(w, h) * p.cornerPct / 100);
    return nine(p.img, x - p.pad, y - (p.pad > 0 ? 2 : 0), w + 2 * p.pad, h + (p.pad > 0 ? 4 : 0), c, p.src, p.fill);
  }

  /** Mau trong theme (color.<key>=RRGGBB); khong co thi tra def. */
  public int themeColor(String key, int def) {
    return lt.hd.Theme.color(key, def);
  }

  private boolean nine(BufferedImage b, int x, int y, int w, int h, int corner, int src, boolean fill) {
    if (b == null || w <= 0 || h <= 0) return false;
    int c = Math.min(corner, Math.min(w, h) / 2);
    int bw = b.getWidth(), bh = b.getHeight();
    int[] sx = { 0, src, bw - src, bw }, sy = { 0, src, bh - src, bh };
    int[] dx = { x, x + c, x + w - c, x + w }, dy = { y, y + c, y + h - c, y + h };
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    for (int j = 0; j < 3; j++) {
      for (int i = 0; i < 3; i++) {
        if (i == 1 && j == 1 && !fill) continue;   // giua de trong: client tu ve nen
        if (dx[i + 1] <= dx[i] || dy[j + 1] <= dy[j]) continue;
        g.drawImage(b, dx[i], dy[j], dx[i + 1], dy[j + 1], sx[i], sy[j], sx[i + 1], sy[j + 1], null);
      }
    }
    return true;
  }

  /** Ty le icon / canh o khi ve icon HD trong o vuong. */
  public static double ICON_FILL = 0.8;

  /**
   * Ve icon (vat pham, ky nang) bang anh HD, can giua o vuong canh s (don vi logic), canh dai icon ~80% o
   * (khong nho hon kich thuoc goc). Tra false neu icon khong co ban HD (de client ve kieu cu).
   */
  public boolean hdIcon(Image i, int x, int y, int s) {
    return hdIcon(i, x, y, s, ICON_FILL);
  }

  /** Nhu tren, canh dai icon = fill * s (vd 1.0 cho icon dung truoc chu, cao bang dong). */
  public boolean hdIcon(Image i, int x, int y, int s, double fill) {
    if (i == null || i.back != null) return false;
    int w = i.getWidth(), h = i.getHeight(), m = Math.max(w, h);
    double target = Math.min(s, Math.max(m, Math.round(s * fill)));
    int needPx = (int) Math.ceil(target * base);
    BufferedImage b = null;
    int f = 0;
    for (int k : new int[] { 2, 3, 4 }) {
      BufferedImage c = Hd.hdImage(i.sha, k);
      if (c == null || c.getWidth() != w * k || c.getHeight() != h * k) continue;
      b = c; f = k;
      if (m * k >= needPx) break;
    }
    if (trace != null) tr("icon " + w + "x" + h + " @" + x + "," + y + " s" + s + " f" + f + " T=" + g.getTransform());
    if (b == null) return false;
    double k = target / m;
    double dw = w * k, dh = h * k;
    AffineTransform keep = g.getTransform();
    AffineTransform at = new AffineTransform();   // drawImage(img, at) noi tiep bien doi hien tai cua g
    at.translate(x + (s - dw) / 2, y + (s - dh) / 2);
    at.scale(dw / b.getWidth(), dh / b.getHeight());
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    g.drawImage(b, at, null);
    g.setTransform(keep);
    return true;
  }

  public void copyArea(int xs, int ys, int w, int h, int xd, int yd, int a) {
    // it dung: bo qua
  }

  public void drawRGB(int[] d, int o, int s, int x, int y, int w, int h, boolean al) {
    if (w <= 0 || h <= 0) return;
    BufferedImage b = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    int[] row = new int[w];
    for (int j = 0; j < h; j++) {
      for (int i = 0; i < w; i++) {
        int p = d[o + j * s + i];
        row[i] = al ? p : (p | 0xFF000000);
      }
      b.setRGB(0, j, w, 1, row, 0, w);
    }
    interp(1);
    g.drawImage(b, x, y, null);
  }
}
