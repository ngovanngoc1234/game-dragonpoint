import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Tao bo anh HD x2 tu bo anh HD x3 (client_hd) de game nap thang khi man hinh phong to x2,
 * khong phai thu nho tung anh luc dang choi (nguyen nhan load cham).
 *
 * Chay: java HdDownscale <thu_muc_x3> <thu_muc_x2>
 * Chi tao lai anh khi anh x3 moi hon anh x2 (chay lai nhanh).
 * Thu nho theo dien tich (moi diem x2 = trung binh co trong so 1.5x1.5 diem x3), alpha nhan truoc -> mep min, khong vien den.
 */
public class HdDownscale {

  public static void main(String[] args) throws Exception {
    if (args.length < 2) {
      System.out.println("Cach dung: java HdDownscale <thu_muc_x3> <thu_muc_x2>");
      System.exit(1);
    }
    File in = new File(args[0]);
    int[] stat = new int[3];   // tao moi, bo qua (da co), loi
    half = false;
    walk(in, in, new File(args[1]), stat);
    System.out.println("      x2: tao " + stat[0] + ", giu nguyen " + stat[1] + ", loi " + stat[2]);
    if (args.length > 2) {
      // bo x1.5 = x3 thu nho 1/2 (dung khoi 2x2), kich thuoc = lam tron len cua 1.5 x anh goc
      stat = new int[3];
      half = true;
      walk(in, in, new File(args[2]), stat);
      System.out.println("      x1.5: tao " + stat[0] + ", giu nguyen " + stat[1] + ", loi " + stat[2]);
    }
  }

  private static boolean half = false;

  private static void walk(File root, File dir, File outRoot, int[] stat) {
    File[] list = dir.listFiles();
    if (list == null) return;
    for (int i = 0; i < list.length; i++) {
      File f = list[i];
      if (f.isDirectory()) {
        walk(root, f, outRoot, stat);
        continue;
      }
      if (!f.getName().toLowerCase().endsWith(".png")) continue;
      String rel = f.getAbsolutePath().substring(root.getAbsolutePath().length() + 1);
      File o = new File(outRoot, rel);
      if (o.exists() && o.lastModified() >= f.lastModified()) {
        stat[1]++;
        continue;
      }
      try {
        BufferedImage src = ImageIO.read(f);
        if (src == null || src.getWidth() % 3 != 0 || src.getHeight() % 3 != 0) {
          stat[2]++;
          continue;
        }
        BufferedImage dst = half
            ? down(src, (src.getWidth() + 1) / 2, (src.getHeight() + 1) / 2)
            : down(src, src.getWidth() * 2 / 3, src.getHeight() * 2 / 3);
        o.getParentFile().mkdirs();
        ImageIO.write(dst, "png", o);
        stat[0]++;
      } catch (Exception e) {
        System.out.println("      loi: " + rel + " - " + e.getMessage());
        stat[2]++;
      }
    }
  }

  /** Thu nho theo dien tich voi trong so phan so (premultiplied alpha). */
  static BufferedImage down(BufferedImage src, int nw, int nh) {
    int w = src.getWidth(), h = src.getHeight();
    int[] s = src.getRGB(0, 0, w, h, null, 0, w);
    int[] o = new int[nw * nh];
    double fx = (double) w / nw, fy = (double) h / nh;
    for (int y = 0; y < nh; y++) {
      double y0 = y * fy, y1 = y0 + fy;
      for (int x = 0; x < nw; x++) {
        double x0 = x * fx, x1 = x0 + fx;
        double a = 0, r = 0, g = 0, b = 0, wsum = 0;
        for (int yy = (int) y0; yy < Math.ceil(y1) && yy < h; yy++) {
          double wy = Math.min(yy + 1, y1) - Math.max(yy, y0);
          if (wy <= 0) continue;
          for (int xx = (int) x0; xx < Math.ceil(x1) && xx < w; xx++) {
            double wx = Math.min(xx + 1, x1) - Math.max(xx, x0);
            if (wx <= 0) continue;
            double wt = wx * wy;
            int p = s[yy * w + xx];
            double pa = ((p >>> 24) & 0xFF) * wt;
            a += pa;
            r += ((p >> 16) & 0xFF) * pa;
            g += ((p >> 8) & 0xFF) * pa;
            b += (p & 0xFF) * pa;
            wsum += wt;
          }
        }
        int c = 0;
        if (a > 0) {
          int oa = (int) Math.round(a / wsum);
          // diem gan dac -> dac han (giu net vien nhan vat, tranh lam mo bien khi ghep)
          if (oa > 250) oa = 255;
          if (oa < 5) oa = 0;
          if (oa > 0) {
            c = (oa << 24) | (clamp(r / a) << 16) | (clamp(g / a) << 8) | clamp(b / a);
          }
        }
        o[y * nw + x] = c;
      }
    }
    BufferedImage dst = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
    dst.setRGB(0, 0, nw, nh, o, 0, nw);
    return dst;
  }

  private static int clamp(double v) {
    int i = (int) Math.round(v);
    return i < 0 ? 0 : (i > 255 ? 255 : i);
  }
}
