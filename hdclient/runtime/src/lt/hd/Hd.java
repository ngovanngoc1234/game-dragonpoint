package lt.hd;

import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.ref.SoftReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** Trang thai chung cua lop nen HD: he so man hinh, kho anh HD (tra theo sha1 noi dung anh goc). */
public final class Hd {
  private Hd() {}

  /** He so diem anh that / don vi logic cua man hinh hien tai. */
  public static volatile float scale = 1f;
  /** He so cua anh co the ve len (Image.createImage(w,h)): nguyen, >= 1. */
  public static volatile int mutableFactor = 1;

  private static Path dir;
  private static final Set<String> KNOWN = new HashSet<>();
  private static final Map<String, SoftReference<BufferedImage>> CACHE = new HashMap<>();
  private static final Set<String> MISSING = new HashSet<>();
  /** thong ke nap anh HD (kiem tra hieu nang) */
  public static volatile long loads, loadNs, maxLoadNs;
  public static String loadStat() {
    String r = String.format("hdLoad=%d %.0fms max=%.1fms", loads, loadNs / 1e6, maxLoadNs / 1e6);
    loads = 0; loadNs = 0; maxLoadNs = 0;
    return r;
  }

  private static final Map<String, BufferedImage> UI = new HashMap<>();

  /** Anh giao dien (khung, vien) trong assets-hd/ui/<name>.png; null neu khong co. */
  public static synchronized BufferedImage uiImage(String name) {
    if (UI.containsKey(name)) return UI.get(name);
    BufferedImage b = null;
    try {
      Path p = dir == null ? null : dir.resolve("ui").resolve(name + ".png");
      if (p != null && Files.exists(p)) b = javax.imageio.ImageIO.read(p.toFile());
    } catch (Exception e) { b = null; }
    UI.put(name, b);
    return b;
  }

  public static void load(Path hdDir) {
    dir = hdDir;
    Theme.load(hdDir == null ? null : hdDir.resolve("ui"));
    KNOWN.clear();
    Path idx = hdDir == null ? null : hdDir.resolve("index.tsv");
    if (idx == null || !Files.exists(idx)) return;
    try (BufferedReader r = Files.newBufferedReader(idx, StandardCharsets.UTF_8)) {
      String l;
      while ((l = r.readLine()) != null) {
        int t = l.indexOf('\t');
        if (t > 0) KNOWN.add(l.substring(0, t));
      }
    } catch (IOException e) {
      System.err.println("[HD] khong doc duoc index: " + e);
    }
    System.out.println("[HD] kho anh: " + KNOWN.size() + " anh");
  }

  public static boolean has(String sha) {
    return sha != null && KNOWN.contains(sha);
  }

  /** Chon bo anh: 1 (goc), 2 hoac 3 theo he so man hinh. */
  /** -Dlt.factor=2|3: ep bo anh (kiem tra hieu nang) */
  static final int FORCE = Integer.getInteger("lt.factor", 0);

  public static int pickFactor(float s) {
    if (FORCE > 0) return FORCE;
    if (s <= 1.25f) return 1;
    if (s <= 2.4f) return 2;
    return 3;
  }

  /** Chon kich thuoc logic: toi thieu 1000x560, giu ti le cua so (lam tron xuong de phu kin cua so). */
  public static int[] chooseLogical(int winW, int winH) {
    if (winW <= 0 || winH <= 0) return new int[] { 1000, 560 };
    int lw = 1000, lh = (int) (1000f * winH / winW);
    if (lh < 560) {
      lh = 560;
      lw = (int) (560f * winW / winH);
    }
    return new int[] { lw, lh };
  }

  // ---- phong rieng canh map (giao dien giu co) ----
  /** He so phong them cho canh map; 1 = khong phong. Client doc qua reflection. */
  public static volatile double worldZoom = 1;
  private static int mapW, mapH;
  public static final double MAX_WORLD_ZOOM = 2;

  /** Muc thu nho toi da cho map lon (nhin rong hon). */
  public static final double MIN_WORLD_ZOOM = 0.65;

  /**
   * He so canh: nho nhat co the (>= MIN_WORLD_ZOOM) ma map (diem logic) van phu kin khung lw x lh -> khong vien den.
   * Map hep hon khung thi phong vua du (toi da MAX_WORLD_ZOOM).
   */
  public static double fitZoom(int lw, int lh, int mw, int mh) {
    if (mw <= 0 || mh <= 0 || lw <= 0 || lh <= 0) return 1;
    double cover = Math.max((double) lw / mw, (double) lh / mh);
    return Math.max(MIN_WORLD_ZOOM, Math.min(MAX_WORLD_ZOOM, cover));
  }

  /** Client bao kich thuoc map moi (diem logic). */
  public static void setMap(int w, int h) {
    mapW = w; mapH = h;
    updateZoom();
    System.out.println("[HD] map " + w + "x" + h + " diem, khung " + Host.logicalW() + "x" + Host.logicalH() + " -> he so canh " + Math.round(worldZoom * 100) / 100.0);
  }

  /**
   * Gan base.HdWorld.zoomHook (interface base.HdWorld$Zoom cua client) bang Proxy: client (CLDC, khong co reflection)
   * goi duoc runtime ma khong phu thuoc luc bien dich. Client khong co interface nay -> bo qua.
   */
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

  /** -Dlt.zoom=He_so: ep he so co dinh (kiem tra); mac dinh tu tinh theo map. */
  public static final double ZOOM = Double.parseDouble(System.getProperty("lt.zoom", "0"));

  static void updateZoom() {
    worldZoom = ZOOM > 0 ? ZOOM : fitZoom(Host.logicalW(), Host.logicalH(), mapW, mapH);
  }

  /** Anh lon hon nguong nay (diem anh ban HD) nap o luong nen de khong khung hinh nao bi dung. */
  public static int ASYNC_PIXELS = 512 * 512;
  private static final Set<String> PENDING = new HashSet<>();
  private static final java.util.concurrent.ExecutorService LOADER = java.util.concurrent.Executors.newFixedThreadPool(2, r -> {
    Thread t = new Thread(r, "hd-loader"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY + 1); return t;
  });
  /** goi lai khi mot anh HD nap xong o luong nen (ve lai man hinh) */
  public static volatile Runnable onLoaded;

  /** Lay anh HD; anh lon chua co trong bo nho thi tra null va nap o luong nen (ve tam ban x1). */
  public static BufferedImage hdImage(String sha, int f, int w, int h) {
    if (f <= 1 || !has(sha)) return null;
    if ((long) w * h * f * f <= ASYNC_PIXELS) return hdImage(sha, f);
    BufferedImage b = cached(f + "/" + sha);
    if (b != null) return b;
    prefetch(sha, f, w, h);
    return null;
  }

  /** Bat dau nap truoc anh HD lon (khong cho). */
  public static void prefetch(String sha, int f, int w, int h) {
    if (f <= 1 || !has(sha) || (long) w * h * f * f <= ASYNC_PIXELS) return;
    String key = f + "/" + sha;
    synchronized (Hd.class) {
      if (cached(key) != null || MISSING.contains(key) || !PENDING.add(key)) return;
    }
    LOADER.execute(() -> {
      try {
        if (hdImage(sha, f) != null) { Runnable r = onLoaded; if (r != null) r.run(); }
      } finally {
        synchronized (Hd.class) { PENDING.remove(key); }
      }
    });
  }

  private static synchronized BufferedImage cached(String key) {
    SoftReference<BufferedImage> ref = CACHE.get(key);
    return ref == null ? null : ref.get();
  }

  /** Anh HD he so f cua anh co sha1 (null neu khong co). */
  public static BufferedImage hdImage(String sha, int f) {
    if (f <= 1 || !has(sha) || dir == null) return null;
    String key = f + "/" + sha;
    BufferedImage b = cached(key);
    if (b != null) return b;
    synchronized (Hd.class) { if (MISSING.contains(key)) return null; }
    Path p = dir.resolve("x" + f).resolve(sha + ".png");
    if (!Files.exists(p)) p = dir.resolve("x" + f).resolve(sha + ".jpg");   // ban goi: anh lon khong trong suot luu JPEG
    if (!Files.exists(p)) { synchronized (Hd.class) { MISSING.add(key); } return null; }
    try {
      // giai ma ngoai khoa: luong ve khong phai cho luong nen giai ma anh lon
      long t0 = System.nanoTime();
      BufferedImage raw = javax.imageio.ImageIO.read(p.toFile());
      if (raw == null) return null;
      b = toArgb(raw);
      long dt = System.nanoTime() - t0;
      loads++; loadNs += dt; if (dt > maxLoadNs) maxLoadNs = dt;
      synchronized (Hd.class) { CACHE.put(key, new SoftReference<>(b)); }
      return b;
    } catch (IOException e) {
      return null;
    }
  }

  public static BufferedImage toArgb(BufferedImage s) {
    if (s.getType() == BufferedImage.TYPE_INT_ARGB) return s;
    BufferedImage b = new BufferedImage(s.getWidth(), s.getHeight(), BufferedImage.TYPE_INT_ARGB);
    java.awt.Graphics2D g = b.createGraphics();
    g.drawImage(s, 0, 0, null);
    g.dispose();
    return b;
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
