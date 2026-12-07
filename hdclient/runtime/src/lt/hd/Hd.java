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
  public static int pickFactor(float s) {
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

  /** Anh HD he so f cua anh co sha1 (null neu khong co). */
  public static synchronized BufferedImage hdImage(String sha, int f) {
    if (f <= 1 || !has(sha) || dir == null) return null;
    String key = f + "/" + sha;
    SoftReference<BufferedImage> ref = CACHE.get(key);
    BufferedImage b = ref == null ? null : ref.get();
    if (b != null) return b;
    if (MISSING.contains(key)) return null;
    Path p = dir.resolve("x" + f).resolve(sha + ".png");
    if (!Files.exists(p)) { MISSING.add(key); return null; }
    try {
      BufferedImage raw = javax.imageio.ImageIO.read(p.toFile());
      if (raw == null) return null;
      b = toArgb(raw);
      CACHE.put(key, new SoftReference<>(b));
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
