package javax.microedition.lcdui;

import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/** Tien ich: phep xoay/lat MIDP (Sprite.TRANS_*). */
final class Gfx {
  private Gfx() {}

  static boolean swaps(int t) {
    return t == 4 || t == 5 || t == 6 || t == 7;
  }

  /** Bien doi toa do vung w x h (truoc bien doi) sang vung dich (sau bien doi), goc 0,0. */
  static AffineTransform trans(int t, double w, double h) {
    switch (t) {
      case 5: return new AffineTransform(0, 1, -1, 0, h, 0);    // ROT90:   x'=-y+h, y'=x
      case 3: return new AffineTransform(-1, 0, 0, -1, w, h);   // ROT180
      case 6: return new AffineTransform(0, -1, 1, 0, 0, w);    // ROT270:  x'=y, y'=-x+w
      case 2: return new AffineTransform(-1, 0, 0, 1, w, 0);    // MIRROR
      case 7: return new AffineTransform(0, -1, -1, 0, h, w);   // MIRROR_ROT90:  x'=-y+h, y'=-x+w
      case 1: return new AffineTransform(1, 0, 0, -1, 0, h);    // MIRROR_ROT180: x'=x, y'=-y+h
      case 4: return new AffineTransform(0, 1, 1, 0, 0, 0);     // MIRROR_ROT270: x'=y, y'=x
      default: return new AffineTransform();
    }
  }

  /** Cat vung (x,y,w,h) don vi logic cua anh he so f, ap phep bien doi t -> anh moi (he so f). */
  static BufferedImage region(BufferedImage src, int x, int y, int w, int h, int t, int f) {
    int sw = w * f, sh = h * f;
    int dw = swaps(t) ? sh : sw, dh = swaps(t) ? sw : sh;
    BufferedImage out = new BufferedImage(Math.max(1, dw), Math.max(1, dh), BufferedImage.TYPE_INT_ARGB);
    java.awt.Graphics2D g = out.createGraphics();
    g.setTransform(trans(t, sw, sh));
    g.drawImage(src, -x * f, -y * f, null);
    g.dispose();
    return out;
  }
}
