package javax.microedition.lcdui;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import lt.gdx.Fonts;
import lt.gdx.Gr;
import lt.hd.Hd;
import lt.hd.Host;
import lt.hd.Theme;

/**
 * Graphics MIDP ban libGDX. Goi duoc o bat ky luong nao: moi lenh ve tinh san toa do diem anh that
 * (he so 'base', dich chuyen, vung cat) roi gui sang luong GL (Host.post) de ve dung thu tu.
 * Dich ve: man hinh (Gr.SCREEN) hoac anh ve duoc.
 */
public class Graphics {
  public static final int HCENTER = 1, VCENTER = 2, LEFT = 4, RIGHT = 8, TOP = 16, BOTTOM = 32, BASELINE = 64;
  public static final int SOLID = 0, DOTTED = 1;

  private final Object target;
  double base;
  private final double base0;
  private int[] zoomSave;
  private int tx, ty, col, stroke;
  private int ax, ay, aw, ah;          // vung cat tuyet doi (chua tinh translate), don vi logic
  private final int limW, limH;
  private Font font = Font.getDefaultFont();
  private double boxOX, boxOY;
  private final java.util.ArrayDeque<double[]> boxStack = new java.util.ArrayDeque<>();

  /** Graphics cua man hinh: base = diem anh that / don vi logic, (w,h) logic. */
  public Graphics(double base, int w, int h) {
    target = Gr.SCREEN;
    this.base = base; base0 = base;
    limW = w; limH = h;
    aw = w; ah = h;
  }

  /** Graphics cua anh ve duoc. */
  Graphics(Image im) {
    target = im;
    base = im.mf; base0 = im.mf;
    limW = im.w; limH = im.h;
    aw = im.w; ah = im.h;
  }

  // ------------------------------------------------------------------ bien doi
  private float X(double x) { return (float) ((x + tx + boxOX) * base); }
  private float Y(double y) { return (float) ((y + ty + boxOY) * base); }
  // vung cat lam tron theo tam diem anh (nhu Java2D): khong lo mot vet cua o ben canh khi ve o anh bang cach cat ca bang ghep
  private int cX() { return (int) Math.round((ax + boxOX) * base); }
  private int cY() { return (int) Math.round((ay + boxOY) * base); }
  private int cW() { return (int) Math.round((ax + boxOX + aw) * base) - cX(); }
  private int cH() { return (int) Math.round((ay + boxOY + ah) * base) - cY(); }

  /** Gui lenh ve sang luong GL kem dich va vung cat hien tai. */
  private void emit(Draw d) {
    final Object t = target;
    final int x = cX(), y = cY(), w = cW(), h = cH();
    if (w <= 0 || h <= 0) return;
    Host.post(() -> {
      Gr.use(t, x, y, w, h);
      d.draw();
    });
  }

  /**
   * Nhu emit nhung khong dat vung cat GL: dung cho hinh da tu cat theo vung cat (region t==0).
   * Diem anh phu boi hinh da cat trung voi vung cat lam tron, nen bo scissor khong doi ket qua,
   * nhung cac o lien tiep cua mot tam ghep (ban do, nhan vat) gop duoc thanh mot lan ve thay vi
   * flush moi o (ban do the gioi hang nghin o -> do may).
   */
  private void emitFree(Draw d) {
    final Object t = target;
    if (cW() <= 0 || cH() <= 0) return;
    Host.post(() -> {
      Gr.use(t, 0, 0, -1, -1);
      d.draw();
    });
  }

  private interface Draw { void draw(); }

  public void boxScale(int x, int y, int w, int h, double k) {
    if (k <= 0 || boxStack.size() >= 8) return;
    boxStack.push(new double[] { tx, ty, ax, ay, aw, ah, base, boxOX, boxOY });
    double Xo = tx + boxOX + x, Yo = ty + boxOY + y;
    base = base * k;
    tx = 0; ty = 0;
    boxOX = Xo / k; boxOY = Yo / k;
    ax = 0; ay = 0; aw = (int) Math.ceil(w / k); ah = (int) Math.ceil(h / k);
  }

  public void boxEnd() {
    double[] s = boxStack.poll();
    if (s == null) return;
    tx = (int) s[0]; ty = (int) s[1]; ax = (int) s[2]; ay = (int) s[3]; aw = (int) s[4]; ah = (int) s[5];
    base = s[6]; boxOX = s[7]; boxOY = s[8];
  }

  public void worldZoom(boolean on) {
    if (on) {
      double k = Hd.worldZoom;
      if (k == 1 || zoomSave != null) return;
      zoomSave = new int[] { tx, ty, ax, ay, aw, ah };
      base = base0 * k;
      tx = 0; ty = 0;
      ax = 0; ay = 0; aw = (int) Math.ceil(limW / k); ah = (int) Math.ceil(limH / k);
    } else if (zoomSave != null) {
      int[] s = zoomSave;
      zoomSave = null;
      base = base0;
      tx = s[0]; ty = s[1]; ax = s[2]; ay = s[3]; aw = s[4]; ah = s[5];
    }
  }

  public void translate(int x, int y) { tx += x; ty += y; }
  public int getTranslateX() { return tx; }
  public int getTranslateY() { return ty; }

  public int getColor() { return col; }
  public int getRedComponent() { return (col >> 16) & 255; }
  public int getGreenComponent() { return (col >> 8) & 255; }
  public int getBlueComponent() { return col & 255; }
  public int getGrayScale() { return (getRedComponent() + getGreenComponent() + getBlueComponent()) / 3; }
  public void setColor(int r, int gg, int b) { setColor((r << 16) | (gg << 8) | b); }
  public void setColor(int rgb) { col = rgb & 0xFFFFFF; }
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
  }

  public void setClip(int x, int y, int w, int h) {
    ax = x + tx; ay = y + ty; aw = Math.max(0, w); ah = Math.max(0, h);
  }

  private float c() { return Gr.color(col, 1f); }

  // ------------------------------------------------------------------ hinh
  public void fillRect(int x, int y, int w, int h) {
    if (w <= 0 || h <= 0) return;
    final float x0 = Math.round(X(x)), y0 = Math.round(Y(y)), x1 = Math.round(X(x + w)), y1 = Math.round(Y(y + h));
    final float cc = c();
    emit(() -> Gr.rect(x0, y0, x1 - x0, y1 - y0, cc));
  }

  public void drawLine(int x1, int y1, int x2, int y2) {
    if (x1 == x2) { fillRect(x1, Math.min(y1, y2), 1, Math.abs(y2 - y1) + 1); return; }
    if (y1 == y2) { fillRect(Math.min(x1, x2), y1, Math.abs(x2 - x1) + 1, 1); return; }
    float ax0 = X(x1 + .5), ay0 = Y(y1 + .5), ax1 = X(x2 + .5), ay1 = Y(y2 + .5);
    float dx = ax1 - ax0, dy = ay1 - ay0, len = (float) Math.sqrt(dx * dx + dy * dy);
    float hw = (float) (base / 2);
    float nx = -dy / len * hw, ny = dx / len * hw;
    final float cc = c();
    emit(() -> Gr.quad(ax0 + nx, ay0 + ny, ax1 + nx, ay1 + ny, ax1 - nx, ay1 - ny, ax0 - nx, ay0 - ny, cc));
  }

  public void drawRect(int x, int y, int w, int h) {
    if (w < 0 || h < 0) return;
    fillRect(x, y, w + 1, 1); fillRect(x, y + h, w + 1, 1);
    fillRect(x, y, 1, h + 1); fillRect(x + w, y, 1, h + 1);
  }

  /** Duong vien bo goc (logic): danh sach diem theo vong. */
  private double[] roundPath(double x, double y, double w, double h, double a, double b) {
    double rx = Math.min(a / 2, w / 2), ry = Math.min(b / 2, h / 2);
    int seg = 6;
    double[] p = new double[(seg + 1) * 4 * 2];
    int k = 0;
    double[][] cs = { { x + w - rx, y + ry, -90, 0 }, { x + w - rx, y + h - ry, 0, 90 }, { x + rx, y + h - ry, 90, 180 }, { x + rx, y + ry, 180, 270 } };
    for (double[] c : cs) {
      for (int i = 0; i <= seg; i++) {
        double t = Math.toRadians(c[2] + (c[3] - c[2]) * i / seg);
        p[k++] = c[0] + Math.cos(t) * rx;
        p[k++] = c[1] + Math.sin(t) * ry;
      }
    }
    return p;
  }

  public void fillRoundRect(int x, int y, int w, int h, int a, int b) {
    if (w <= 0 || h <= 0) return;
    double[] p = roundPath(x, y, w, h, a, b);
    final float[] d = dev(p);
    final float cc = c();
    emit(() -> Gr.fan(d, d.length / 2, cc));
  }

  public void drawRoundRect(int x, int y, int w, int h, int a, int b) {
    if (w < 0 || h < 0) return;
    double[] out = roundPath(x, y, w + 1, h + 1, a, b);
    double[] in = roundPath(x + 1, y + 1, w - 1, h - 1, Math.max(0, a - 2), Math.max(0, b - 2));
    stroke(out, in);
  }

  private void stroke(double[] out, double[] in) {
    int n = out.length / 2;
    float[] s = new float[(n + 1) * 4];
    for (int i = 0; i <= n; i++) {
      int j = i % n;
      s[i * 4] = X(in[j * 2]); s[i * 4 + 1] = Y(in[j * 2 + 1]);
      s[i * 4 + 2] = X(out[j * 2]); s[i * 4 + 3] = Y(out[j * 2 + 1]);
    }
    final float cc = c();
    emit(() -> Gr.strip(s, n + 1, cc));
  }

  private double[] arcPath(double x, double y, double w, double h, int s, int a, boolean center) {
    int seg = Math.max(4, Math.min(48, Math.abs(a) / 8));
    double cx = x + w / 2, cy = y + h / 2;
    double[] p = new double[(seg + 1 + (center ? 1 : 0)) * 2];
    int k = 0;
    if (center) { p[k++] = cx; p[k++] = cy; }
    for (int i = 0; i <= seg; i++) {
      double t = Math.toRadians(s + (double) a * i / seg);
      p[k++] = cx + Math.cos(t) * w / 2;
      p[k++] = cy - Math.sin(t) * h / 2;
    }
    return p;
  }

  public void fillArc(int x, int y, int w, int h, int s, int a) {
    if (w <= 0 || h <= 0 || a == 0) return;
    final float[] d = dev(arcPath(x, y, w, h, s, a, true));
    final float cc = c();
    emit(() -> Gr.fan(d, d.length / 2, cc));
  }

  public void drawArc(int x, int y, int w, int h, int s, int a) {
    if (w < 0 || h < 0 || a == 0) return;
    double[] out = arcPath(x, y, w + 1, h + 1, s, a, false);
    double[] in = arcPath(x + 1, y + 1, w - 1, h - 1, s, a, false);
    int n = out.length / 2;
    float[] st = new float[n * 4];
    for (int i = 0; i < n; i++) {
      st[i * 4] = X(in[i * 2]); st[i * 4 + 1] = Y(in[i * 2 + 1]);
      st[i * 4 + 2] = X(out[i * 2]); st[i * 4 + 3] = Y(out[i * 2 + 1]);
    }
    final float cc = c();
    emit(() -> Gr.strip(st, n, cc));
  }

  public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
    final float[] d = { X(x1), Y(y1), X(x2), Y(y2), X(x3), Y(y3) };
    final float cc = c();
    emit(() -> Gr.fan(d, 3, cc));
  }

  private float[] dev(double[] p) {
    float[] d = new float[p.length];
    for (int i = 0; i < p.length; i += 2) { d[i] = X(p[i]); d[i + 1] = Y(p[i + 1]); }
    return d;
  }

  // ------------------------------------------------------------------ chu
  public void drawString(String s0, int x, int y, int a) {
    if (s0 == null || s0.isEmpty()) return;
    final String s = Font.ascii(s0);  // dau cau toan khoang -> ASCII (phong khong co)
    Font f = font;
    int w = f.stringWidth(s);
    // canh map phong to: chu (ten NPC, quai...) chi to them toi da TEXT_ZOOM_MAX lan, giu nguyen diem neo
    double tb = base > base0 * TEXT_ZOOM_MAX ? base0 * TEXT_ZOOM_MAX : base;
    // chu trong canh map (ten NPC/quai/nguoi choi) nho hon chu giao dien de khong de len nhau
    if (zoomSave != null && boxStack.isEmpty() && tb > base0 * WORLD_TEXT) tb = base0 * WORLD_TEXT;
    float adx = X(x), ady = Y(y);
    float wd = (float) (w * tb);
    float dx0 = (a & HCENTER) != 0 ? adx - wd / 2 : (a & RIGHT) != 0 ? adx - wd : adx;
    float dbl0;
    if ((a & BASELINE) != 0) dbl0 = ady;
    else if ((a & BOTTOM) != 0) dbl0 = (float) (ady - f.getDescent() * tb);
    else if ((a & VCENTER) != 0) dbl0 = (float) (ady - (f.getHeight() / 2 - f.getBaselinePosition()) * tb);
    else dbl0 = (float) (ady + f.getBaselinePosition() * tb);
    final int dpx = (int) Math.round(f.px * tb);
    final boolean bold = f.bold;
    final float dx = Math.round(dx0), dbl = Math.round(dbl0);
    final float r = ((col >> 16) & 255) / 255f, g = ((col >> 8) & 255) / 255f, b = (col & 255) / 255f;
    emit(() -> {
      BitmapFont bf = Fonts.get(bold, dpx);
      bf.setColor(r, g, b, 1f);
      // phong lat (y xuong): draw(y) = dinh dong chu; dinh = duong co so - chieu cao chu hoa - ascent
      float top = dbl - Math.abs(bf.getCapHeight());
      bf.draw(Gr.batch, s, dx, top);
    });
    if (f.isUnderlined()) {
      int ux = (a & HCENTER) != 0 ? x - w / 2 : (a & RIGHT) != 0 ? x - w : x;
      fillRect(ux, (int) ((dbl0) / base - ty - boxOY) + 1, w, 1);
    }
  }

  public void drawSubstring(String s, int o, int l, int x, int y, int a) { drawString(s.substring(o, o + l), x, y, a); }
  public void drawChar(char c, int x, int y, int a) { drawString(String.valueOf(c), x, y, a); }
  public void drawChars(char[] d, int o, int l, int x, int y, int a) { drawString(new String(d, o, l), x, y, a); }

  // ------------------------------------------------------------------ anh
  private int want() { return Hd.pickFactor((float) base); }

  public void drawImage(Image i, int x, int y, int a) {
    if (i == null) return;
    int w = i.getWidth(), h = i.getHeight();
    if ((a & HCENTER) != 0) x -= w / 2; else if ((a & RIGHT) != 0) x -= w;
    if ((a & VCENTER) != 0) y -= h / 2; else if ((a & BOTTOM) != 0) y -= h;
    region(i, 0, 0, w, h, 0, x, y, w, h);
  }

  public void drawRegion(Image i, int xs, int ys, int w, int h, int t, int xd, int yd, int a) {
    if (i == null || w <= 0 || h <= 0) return;
    int dw = Gfx.swaps(t) ? h : w, dh = Gfx.swaps(t) ? w : h;
    if ((a & HCENTER) != 0) xd -= dw / 2; else if ((a & RIGHT) != 0) xd -= dw;
    if ((a & VCENTER) != 0) yd -= dh / 2; else if ((a & BOTTOM) != 0) yd -= dh;
    region(i, xs, ys, w, h, t, xd, yd, dw, dh);
  }

  /** Ve vung (xs,ys,w,h) cua anh, bien doi t, vao o (xd,yd) kich thuoc (dw,dh) logic. */
  private void region(Image i, double xs, double ys, double w, double h, int t, double xd, double yd, double dw, double dh) {
    if (t == 0) {
      // ve ca anh ghep kem setClip (cach J2ME cat mot o tu tam ghep): chi ve phan nam trong vung cat, nhu ve mot vung con.
      // Nho vay buoc lui nua diem anh ben duoi giu cho loc tuyen tinh khong lay mau o ben canh trong tam ghep
      // (vet ke mo giua cac o khi he so man hinh khac 1).
      double gx = xd + tx, gy = yd + ty;
      double L = Math.max(gx, ax), R = Math.min(gx + dw, ax + aw), T = Math.max(gy, ay), B = Math.min(gy + dh, ay + ah);
      if (R <= L || B <= T) return;
      if (L > gx || R < gx + dw || T > gy || B < gy + dh) {
        double kx = w / dw, ky = h / dh;
        xs += (L - gx) * kx; ys += (T - gy) * ky;
        w = (R - L) * kx; h = (B - T) * ky;
        xd = L - tx; yd = T - ty; dw = R - L; dh = B - T;
      }
    }
    double[] m = Gfx.trans(t, w, h);
    double sx = dw / (Gfx.swaps(t) ? h : w), sy = dh / (Gfx.swaps(t) ? w : h);
    double[][] sc = { { 0, 0 }, { w, 0 }, { w, h }, { 0, h } };
    final float[] dp = new float[8];
    for (int k = 0; k < 4; k++) {
      double u = sc[k][0], v = sc[k][1];
      double px = m[0] * u + m[1] * v + m[2], py = m[3] * u + m[4] * v + m[5];
      dp[k * 2] = X(xd + px * sx);
      dp[k * 2 + 1] = Y(yd + py * sy);
    }
    if (TRACE_X >= 0 && System.currentTimeMillis() > TRACE_T && System.currentTimeMillis() < TRACE_T + 150) {
      double gx = xd + tx + boxOX;
      if (gx <= TRACE_X + 3 && gx + dw >= TRACE_X - 3) System.out.println("[TR] img " + i.w + "x" + i.h + " sha=" + (i.sha != null) + " par=" + (i.parent != null) + " src " + xs + "," + ys + "," + w + "," + h + " t" + t + " -> " + gx + "," + (yd + ty + boxOY) + " " + dw + "x" + dh);
    }
    final int wf = want();
    final float fxs = (float) xs, fys = (float) ys, fw = (float) w, fh = (float) h;
    Draw dr = () -> {
      Image.Src s = i.source(wf);
      Texture tx0 = s.t;
      float tw = tx0.getWidth(), th = tx0.getHeight();
      if (DBG_NEAREST && s.flipV) tx0.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
      float u0 = (s.ox + fxs) * s.f / tw, u1 = (s.ox + fxs + fw) * s.f / tw;
      float v0 = (s.oy + fys) * s.f / th, v1 = (s.oy + fys + fh) * s.f / th;
      // ve mot phan cua texture (o trong tam ghep): lui nua diem anh vao trong de loc tuyen tinh khong lay mau o ben canh.
      // ve ca texture (thuong kem setClip de cat o): KHONG lui, neu khong anh bi gian lech toi nua diem anh
      // va canh cac o cat ra lo vet ke (man dang nhap: title.png 710x415 ve tung o bang clip).
      boolean sub = u0 > 1e-4f || v0 > 1e-4f || u1 < 1 - 1e-4f || v1 < 1 - 1e-4f;
      float in = sub ? 0.5f : 0f;
      float iu = Math.min(in / tw, (u1 - u0) / 2), iv = Math.min(in / th, (v1 - v0) / 2);
      u0 += iu; u1 -= iu; v0 += iv; v1 -= iv;
      if (s.flipV) { v0 = 1 - v0; v1 = 1 - v1; }
      float wc = Gr.color(0xFFFFFF, 1f);
      Gr.tex(tx0, dp[0], dp[1], u0, v0, dp[2], dp[3], u1, v0, dp[4], dp[5], u1, v1, dp[6], dp[7], u0, v1, wc);
    };
    if (t == 0 && FREE_CLIP) emitFree(dr); else emit(dr);
  }
  static final boolean FREE_CLIP = !"false".equals(System.getProperty("lt.freeclip"));

  public static double ICON_FILL = 0.8;
  static final int TRACE_X = Integer.getInteger("lt.tracex", -1);
  static final long TRACE_T = System.currentTimeMillis() + 8000;
  static final boolean DBG_NEAREST = Boolean.getBoolean("lt.nearest");
  /** chu trong canh map phong to khong to hon base0 * TEXT_ZOOM_MAX */
  public static double TEXT_ZOOM_MAX = 1.1;
  /** co chu trong canh map so voi chu giao dien (APK chu giao dien 18px -> ten trong map ~14px) */
  public static double WORLD_TEXT = Double.parseDouble(System.getProperty("lt.worldtext", "0.78"));

  public boolean hdIcon(Image i, int x, int y, int s) { return hdIcon(i, x, y, s, ICON_FILL); }

  /** Icon HD can giua o vuong canh s, canh dai = fill * s (khong nho hon kich thuoc goc). */
  public boolean hdIcon(Image i, int x, int y, int s, double fill) {
    if (i == null || !i.hasHd()) return false;
    int w = i.getWidth(), h = i.getHeight(), m = Math.max(w, h);
    double target = Math.min(s, Math.max(m, Math.round(s * fill)));
    double k = target / m;
    double dw = w * k, dh = h * k;
    int saveF = 0;
    region(i, 0, 0, w, h, 0, x + (s - dw) / 2, y + (s - dh) / 2, dw, dh);
    return true;
  }

  // ------------------------------------------------------------------ bo giao dien (theme)
  public boolean frame9(String name, int x, int y, int w, int h, int corner, int src) { return false; }
  public boolean frame9(String name, int x, int y, int w, int h, int corner, int src, boolean fill) { return false; }

  /** Ve mot phan giao dien theo bo theme (9 manh); false neu theme khong co phan nay. */
  public boolean part(String name, int x, int y, int w, int h) {
    Theme.Part p = Theme.part(name);
    if (p == null || w <= 0 || h <= 0) return false;
    int pad = p.pad;
    int x0 = x - pad, y0 = y - (pad > 0 ? 2 : 0), ww = w + 2 * pad, hh = h + (pad > 0 ? 4 : 0);
    int c = p.corner;
    if (p.cornerPct > 0) c = Math.max(c, Math.min(w, h) * p.cornerPct / 100);
    c = Math.min(c, Math.min(ww, hh) / 2);
    final float[] dx = { X(x0), X(x0 + c), X(x0 + ww - c), X(x0 + ww) };
    final float[] dy = { Y(y0), Y(y0 + c), Y(y0 + hh - c), Y(y0 + hh) };
    final int src = p.src;
    final boolean fill = p.fill;
    emit(() -> {
      Texture t = p.texture();
      float bw = t.getWidth(), bh = t.getHeight();
      float[] u = { 0, src / bw, (bw - src) / bw, 1 };
      float[] v = { 0, src / bh, (bh - src) / bh, 1 };
      float wc = Gr.color(0xFFFFFF, 1f);
      for (int j = 0; j < 3; j++) {
        for (int i = 0; i < 3; i++) {
          if (i == 1 && j == 1 && !fill) continue;
          if (dx[i + 1] <= dx[i] || dy[j + 1] <= dy[j]) continue;
          Gr.tex(t, dx[i], dy[j], u[i], v[j], dx[i + 1], dy[j], u[i + 1], v[j], dx[i + 1], dy[j + 1], u[i + 1], v[j + 1], dx[i], dy[j + 1], u[i], v[j + 1], wc);
        }
      }
    });
    return true;
  }

  public int themeColor(String key, int def) { return Theme.color(key, def); }

  // ------------------------------------------------------------------ khac
  public void copyArea(int xs, int ys, int w, int h, int xd, int yd, int a) {}

  public void drawRGB(int[] d, int o, int s, int x, int y, int w, int h, boolean al) {
    if (w <= 0 || h <= 0) return;
    final Pixmap p = new Pixmap(w, h, Pixmap.Format.RGBA8888);
    java.nio.ByteBuffer b = p.getPixels();
    b.position(0);
    for (int j = 0; j < h; j++) {
      for (int i = 0; i < w; i++) {
        int c = d[o + j * s + i];
        b.put((byte) (c >> 16)).put((byte) (c >> 8)).put((byte) c).put((byte) (al ? (c >>> 24) : 255));
      }
    }
    b.position(0);
    final float x0 = X(x), y0 = Y(y), x1 = X(x + w), y1 = Y(y + h);
    emit(() -> {
      Texture t = new Texture(p);
      float wc = Gr.color(0xFFFFFF, 1f);
      Gr.tex(t, x0, y0, 0, 0, x1, y0, 1, 0, x1, y1, 1, 1, x0, y1, 0, 1, wc);
      Gr.flush();
      t.dispose();
      p.dispose();
    });
  }
}
