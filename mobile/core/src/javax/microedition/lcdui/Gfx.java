package javax.microedition.lcdui;

/** Tien ich: phep xoay/lat MIDP (Sprite.TRANS_*), khong phu thuoc AWT. */
final class Gfx {
  private Gfx() {}

  static boolean swaps(int t) {
    return t == 4 || t == 5 || t == 6 || t == 7;
  }

  /**
   * Ma tran {m00, m01, m02, m10, m11, m12}: diem (x,y) cua vung w x h truoc bien doi -> diem sau bien doi
   * (x' = m00*x + m01*y + m02, y' = m10*x + m11*y + m12), giong lt.hd ban desktop.
   */
  static double[] trans(int t, double w, double h) {
    switch (t) {
      case 5: return new double[] { 0, -1, h, 1, 0, 0 };     // ROT90
      case 3: return new double[] { -1, 0, w, 0, -1, h };    // ROT180
      case 6: return new double[] { 0, 1, 0, -1, 0, w };     // ROT270
      case 2: return new double[] { -1, 0, w, 0, 1, 0 };     // MIRROR
      case 7: return new double[] { 0, -1, h, -1, 0, w };    // MIRROR_ROT90
      case 1: return new double[] { 1, 0, 0, 0, -1, h };     // MIRROR_ROT180
      case 4: return new double[] { 0, 1, 0, 1, 0, 0 };      // MIRROR_ROT270
      default: return new double[] { 1, 0, 0, 0, 1, 0 };
    }
  }

  /** O diem anh (x,y) trong vung w x h -> o diem anh sau bien doi. */
  static int[] map(int t, int x, int y, int w, int h) {
    double[] m = trans(t, w, h);
    double cx = x + 0.5, cy = y + 0.5;
    int nx = (int) Math.floor(m[0] * cx + m[1] * cy + m[2]);
    int ny = (int) Math.floor(m[3] * cx + m[4] * cy + m[5]);
    return new int[] { nx, ny };
  }
}
