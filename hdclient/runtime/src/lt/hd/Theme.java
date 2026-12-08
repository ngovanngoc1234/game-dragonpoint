package lt.hd;

import java.awt.image.BufferedImage;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Bo giao dien (theme): thu muc assets-hd/ui/<ten>/ gom anh PNG + theme.properties.
 * Chon bo bang -Dlt.theme=<ten> (mac dinh "default"). Doi bo anh khong can sua code.
 *
 * theme.properties, moi phan giao dien (frame, panel, section, slot, banner, button, button_pressed, select...):
 *   <phan>.img=ten_anh.png      anh nguon
 *   <phan>.src=32               le cat 9 manh tren anh nguon (diem anh)
 *   <phan>.corner=28            canh goc khi ve (don vi logic)
 *   <phan>.corner_pct=20        (tuy chon) goc = max(corner, canh ngan * pct / 100)
 *   <phan>.fill=true            ve ca phan giua (nut, ruy bang); false = chi vien
 *   <phan>.pad=14               (tuy chon) noi rong ra moi ben (vd ruy bang co duoi)
 * Mau: color.<ten>=RRGGBB (vd color.bg_top=4E3722).
 */
public final class Theme {
  private Theme() {}

  public static final class Part {
    public BufferedImage img;
    public int src, corner, cornerPct, pad;
    public boolean fill;
  }

  private static final Properties P = new Properties();
  private static final Map<String, Part> PARTS = new HashMap<>();
  private static Path dir;

  static synchronized void load(Path uiDir) {
    P.clear();
    PARTS.clear();
    dir = null;
    if (uiDir == null) return;
    String name = System.getProperty("lt.theme", "default");
    Path d = uiDir.resolve(name);
    Path f = d.resolve("theme.properties");
    if (!Files.exists(f)) return;
    try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
      P.load(r);
      dir = d;
    } catch (Exception e) {
      System.err.println("theme: khong doc duoc " + f + ": " + e);
    }
  }

  /** Phan giao dien da khai bao va co anh; null neu khong co (client ve kieu cu). */
  public static synchronized Part part(String name) {
    if (PARTS.containsKey(name)) return PARTS.get(name);
    Part p = null;
    String img = P.getProperty(name + ".img");
    if (dir != null && img != null) {
      try {
        Path f = dir.resolve(img.trim());
        if (Files.exists(f)) {
          p = new Part();
          p.img = javax.imageio.ImageIO.read(f.toFile());
          p.src = num(name + ".src", 16);
          p.corner = num(name + ".corner", 12);
          p.cornerPct = num(name + ".corner_pct", 0);
          p.pad = num(name + ".pad", 0);
          p.fill = "true".equalsIgnoreCase(P.getProperty(name + ".fill", "false").trim());
          if (p.img == null) p = null;
        } else {
          System.err.println("theme: thieu anh " + f);
        }
      } catch (Exception e) {
        p = null;
      }
    }
    PARTS.put(name, p);
    return p;
  }

  public static int color(String key, int def) {
    String v = P.getProperty("color." + key);
    if (v == null) return def;
    try {
      return Integer.parseInt(v.trim().replace("#", ""), 16) & 0xFFFFFF;
    } catch (NumberFormatException e) {
      return def;
    }
  }

  private static int num(String k, int def) {
    try {
      return Integer.parseInt(P.getProperty(k, "" + def).trim());
    } catch (NumberFormatException e) {
      return def;
    }
  }
}
