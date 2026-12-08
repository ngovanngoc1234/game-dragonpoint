package lt.hd;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Bo giao dien (theme), ban libGDX: assets-hd/ui/<ten>/theme.properties + anh PNG (cung dinh dang ban desktop).
 * Chon bo bang -Dlt.theme=<ten> (mac dinh "default").
 */
public final class Theme {
  private Theme() {}

  public static final class Part {
    public Pixmap pix;
    public Texture tex;   // tao o luong GL khi ve lan dau
    public int src, corner, cornerPct, pad;
    public boolean fill;

    public Texture texture() {
      if (tex == null && pix != null) {
        tex = new Texture(pix);
        // filter=nearest: bo anh diem anh (pixel art) phong dai giu canh net; mac dinh loc muot
        Texture.TextureFilter f = "nearest".equalsIgnoreCase(P.getProperty("filter", "").trim())
            ? Texture.TextureFilter.Nearest : Texture.TextureFilter.Linear;
        tex.setFilter(f, f);
      }
      return tex;
    }
  }

  private static final Properties P = new Properties();
  private static final Map<String, Part> PARTS = new HashMap<>();
  private static FileHandle dir;
  /** bo mac dinh khi khong co -Dlt.theme (APK/iOS dat "pixel", desktop giu "default") */
  public static volatile String defaultName = "default";

  static synchronized void load(FileHandle uiDir) {
    P.clear();
    PARTS.clear();
    dir = null;
    if (uiDir == null) return;
    FileHandle d = uiDir.child(System.getProperty("lt.theme", defaultName));
    FileHandle f = d.child("theme.properties");
    if (!f.exists()) return;
    try (Reader r = f.reader("UTF-8")) {
      P.load(r);
      dir = d;
    } catch (Exception e) {
      System.err.println("theme: khong doc duoc " + f + ": " + e);
    }
  }

  public static synchronized Part part(String name) {
    if (PARTS.containsKey(name)) return PARTS.get(name);
    Part p = null;
    String img = P.getProperty(name + ".img");
    if (dir != null && img != null) {
      try {
        FileHandle f = dir.child(img.trim());
        if (f.exists()) {
          byte[] b = f.readBytes();
          p = new Part();
          p.pix = new Pixmap(b, 0, b.length);
          p.src = num(name + ".src", 16);
          p.corner = num(name + ".corner", 12);
          p.cornerPct = num(name + ".corner_pct", 0);
          p.pad = num(name + ".pad", 0);
          p.fill = "true".equalsIgnoreCase(P.getProperty(name + ".fill", "false").trim());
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
