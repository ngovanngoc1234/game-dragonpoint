package lt.hd;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import java.io.BufferedReader;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Trang thai chung cua lop nen (ban libGDX): he so man hinh, kho anh HD (tra theo sha1 noi dung anh goc). */
public final class Hd {
  private Hd() {}

  /** He so diem anh that / don vi logic cua man hinh hien tai. */
  public static volatile float scale = 1f;
  /** He so bo dem cua anh ve duoc (Image.createImage(w,h)): nguyen, >= 1. */
  public static volatile int mutableFactor = 1;

  public static FileHandle root;
  private static final Set<String> KNOWN = new HashSet<>();

  public static void load(FileHandle hdDir) {
    root = hdDir;
    KNOWN.clear();
    Theme.load(hdDir == null ? null : hdDir.child("ui"));
    if (hdDir == null) return;
    FileHandle idx = hdDir.child("index.tsv");
    if (!idx.exists()) { System.out.println("[HD] khong co " + idx); return; }
    try (BufferedReader r = new BufferedReader(idx.reader("UTF-8"))) {
      String l;
      while ((l = r.readLine()) != null) {
        int t = l.indexOf('\t');
        if (t > 0) KNOWN.add(l.substring(0, t));
      }
    } catch (Exception e) {
      System.err.println("[HD] khong doc duoc index: " + e);
    }
    // he so lon nhat co san (APK chi dong goi x2)
    maxFactor = 1;
    String any = null;
    for (String k : KNOWN) { any = k; break; }
    if (any != null) for (int f = 2; f <= 4; f++) if (hdDir.child("x" + f).child(any + ".png").exists() || hdDir.child("x" + f).child(any + ".jpg").exists()) maxFactor = f;
    System.out.println("[HD] kho anh: " + KNOWN.size() + " anh, he so toi da x" + maxFactor);
  }

  /** sha anh da nen lai luc build (ban do JPEG) -> sha anh goc, de van tim thay ban HD */
  private static final Map<String, String> ALIAS = new HashMap<>();
  static {
    try (java.io.InputStream in = Hd.class.getResourceAsStream("/lt-sha-alias.tsv")) {
      if (in != null) {
        BufferedReader r = new BufferedReader(new java.io.InputStreamReader(in, "UTF-8"));
        String l;
        while ((l = r.readLine()) != null) {
          int t = l.indexOf('\t');
          if (t > 0) ALIAS.put(l.substring(0, t), l.substring(t + 1).trim());
        }
      }
    } catch (Exception e) {
      System.err.println("[HD] khong doc duoc lt-sha-alias.tsv: " + e);
    }
  }

  /** sha dung de tra kho anh HD (theo anh goc). */
  public static String key(String sha) {
    String o = sha == null ? null : ALIAS.get(sha);
    return o != null ? o : sha;
  }

  public static boolean has(String sha) {
    return sha != null && KNOWN.contains(sha);
  }

  static final int FORCE = Integer.getInteger("lt.factor", 0);

  public static volatile int maxFactor = 3;

  public static int pickFactor(float s) {
    if (FORCE > 0) return FORCE;
    if (s <= 1.25f) return 1;
    if (s <= 2.4f) return Math.min(2, Math.max(1, maxFactor));
    return Math.min(3, Math.max(1, maxFactor));
  }

  /** Anh sha khong co ban he so f. */
  public static boolean missing(String sha, int f) {
    return MISSING.contains(f + "/" + sha);
  }

  /** Kich thuoc logic: toi thieu 1000x560, giu ti le man hinh. */
  /**
   * Kich thuoc logic toi thieu (don vi game). Desktop 1000x560. Dien thoai man nho dat nho hon (vd 820x420)
   * de chu va nut to hon; -Dlt.minw / -Dlt.minh de thu tren desktop.
   */
  public static volatile int minW = Integer.getInteger("lt.minw", 1000), minH = Integer.getInteger("lt.minh", 560);

  public static int[] chooseLogical(int winW, int winH) {
    int mw = minW, mh = minH;
    if (winW <= 0 || winH <= 0) return new int[] { mw, mh };
    int lw = mw, lh = (int) ((float) mw * winH / winW);
    if (lh < mh) {
      lh = mh;
      lw = (int) ((float) mh * winW / winH);
    }
    return new int[] { lw, lh };
  }

  // ---- phong rieng canh map (giong ban HD desktop) ----
  public static volatile double worldZoom = 1;
  private static int mapW, mapH;
  public static final double MAX_WORLD_ZOOM = 2;
  public static final double MIN_WORLD_ZOOM = 0.65;
  public static final double ZOOM = Double.parseDouble(System.getProperty("lt.zoom", "0"));

  public static double fitZoom(int lw, int lh, int mw, int mh) {
    if (mw <= 0 || mh <= 0 || lw <= 0 || lh <= 0) return 1;
    double cover = Math.max((double) lw / mw, (double) lh / mh);
    // khung logic nho hon desktop (dien thoai, minH < 560) -> giao dien to hon; canh map thu nho theo cung ti le
    // de van thay rong nhu desktop (van phu kin man, khong vien den)
    double min = MIN_WORLD_ZOOM * Math.min(1.0, minH / 560.0);
    return Math.max(min, Math.min(MAX_WORLD_ZOOM, cover));
  }

  public static void setMap(int w, int h) {
    mapW = w; mapH = h;
    updateZoom();
  }

  static void updateZoom() {
    worldZoom = ZOOM > 0 ? ZOOM : fitZoom(Host.logicalW(), Host.logicalH(), mapW, mapH);
    System.out.println("[HD] zoom " + worldZoom + " logic " + Host.logicalW() + "x" + Host.logicalH() + " map " + mapW + "x" + mapH);
  }

  /** Gan base.HdWorld.zoomHook (interface base.HdWorld$Zoom cua client) bang Proxy. */
  static void installZoomHook() {
    try {
      Class<?> iface = Class.forName("base.HdWorld$Zoom");
      Object hook = java.lang.reflect.Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[] { iface }, (p, m, a) -> {
        switch (m.getName()) {
          case "zoom": return worldZoom;
          case "map": setMap((Integer) a[0], (Integer) a[1]); return null;
          case "graphics": ((javax.microedition.lcdui.Graphics) a[0]).worldZoom((Boolean) a[1]); return null;
          case "box": ((javax.microedition.lcdui.Graphics) a[0]).boxScale((Integer) a[1], (Integer) a[2], (Integer) a[3], (Integer) a[4], (Double) a[5]); return null;
          case "boxEnd": ((javax.microedition.lcdui.Graphics) a[0]).boxEnd(); return null;
          case "hashCode": return System.identityHashCode(p);
          case "equals": return p == a[0];
          case "toString": return "HdZoomHook";
          default: return null;
        }
      });
      Class.forName("base.HdWorld").getField("zoomHook").set(null, hook);
    } catch (Throwable t) {
      System.out.println("[HD] khong co moc zoom canh: " + t);
    }
  }

  // ---- anh HD: giai ma o luong nen, dua len GPU o luong GL ----
  private static final ExecutorService LOADER = Executors.newFixedThreadPool(2, r -> {
    Thread t = new Thread(r, "hd-loader"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY + 1); return t;
  });
  private static final Map<String, Texture> TEX = new HashMap<>();
  private static final Map<String, Pixmap> READY = new ConcurrentHashMap<>();
  private static final Set<String> PENDING = java.util.Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
  private static final Set<String> MISSING = java.util.Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
  /** goi lai khi mot anh HD giai ma xong (ve lai man hinh) */
  public static volatile Runnable onLoaded;

  /** Texture HD he so f cua anh sha (chi goi o luong GL); chua co thi bat dau nap va tra null. */
  public static Texture texture(String sha, int f) {
    if (f <= 1 || !has(sha) || root == null) return null;
    String key = f + "/" + sha;
    Texture t = TEX.get(key);
    if (t != null) return t;
    Pixmap p = READY.remove(key);
    if (p != null) {
      t = new Texture(p);
      t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
      p.dispose();
      TEX.put(key, t);
      return t;
    }
    if (MISSING.contains(key) || !PENDING.add(key)) return null;
    LOADER.execute(() -> {
      try {
        FileHandle fh = root.child("x" + f).child(sha + ".png");
        if (!fh.exists()) fh = root.child("x" + f).child(sha + ".jpg");
        if (!fh.exists()) { MISSING.add(key); return; }
        byte[] d = fh.readBytes();
        Pixmap px = new Pixmap(d, 0, d.length);
        READY.put(key, px);
        Runnable r = onLoaded;
        if (r != null) r.run();
      } catch (Throwable e) {
        MISSING.add(key);
      } finally {
        PENDING.remove(key);
      }
    });
    return null;
  }

  public static String sha1(byte[] d, int o, int l) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-1");
      md.update(d, o, l);
      byte[] h = md.digest();
      StringBuilder sb = new StringBuilder(40);
      for (byte x : h) sb.append(String.format("%02x", x & 255));
      return sb.toString();
    } catch (Exception e) {
      return null;
    }
  }
}
