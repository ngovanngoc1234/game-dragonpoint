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

  public static void load(Path hdDir) {
    dir = hdDir;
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

  /** Chieu cao logic nho nhat khi phong to cho vua map (giao dien van dung duoc). */
  public static final int MIN_FIT_H = 300;

  /**
   * Nhu chooseLogical, nhung neu map (diem logic, 0 = chua biet / ngoai game) nho hon khung nhin thi thu khung nhin
   * (giu ti le cua so) cho map phu kin man: khong lo mep map. Khong nho hon MIN_FIT_H.
   */
  public static int[] chooseLogical(int winW, int winH, int mapW, int mapH) {
    int[] l = chooseLogical(winW, winH);
    if (mapW <= 0 || mapH <= 0) return l;
    float f = Math.min(1f, Math.min((float) mapW / l[0], (float) mapH / l[1]));
    f = Math.max(f, (float) MIN_FIT_H / l[1]);
    if (f >= 1f) return l;
    return new int[] { (int) (l[0] * f), (int) (l[1] * f) };
  }

  private static java.lang.reflect.Field fMapW, fMapH, fInGame;
  private static boolean noMapFields;

  /** Kich thuoc map hien tai do client bao (base.ScreenScaler.mapW/mapH), {0,0} khi ngoai game. */
  public static int[] clientMap() {
    if (noMapFields) return new int[2];
    try {
      if (fMapW == null) {
        Class<?> c = Class.forName("base.ScreenScaler");
        fMapW = c.getDeclaredField("mapW"); fMapW.setAccessible(true);
        fMapH = c.getDeclaredField("mapH"); fMapH.setAccessible(true);
        fInGame = c.getDeclaredField("inGame"); fInGame.setAccessible(true);
      }
      if (!fInGame.getBoolean(null)) return new int[2];
      return new int[] { fMapW.getInt(null), fMapH.getInt(null) };
    } catch (Throwable t) {
      noMapFields = true;
      return new int[2];
    }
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
