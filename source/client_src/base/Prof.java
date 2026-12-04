package base;

/**
 * Do thoi gian tung pha moi khung hinh (chi bat khi .jad co "LT-Prof: on"), in ra System.out moi ~3 giay.
 * Dung de tim cho cham: logic, ve the gioi, ve giao dien, phong to (ScreenScaler.end), nap anh HD.
 */
public final class Prof {
  public static boolean on = false;

  public static final int LOGIC = 0, PAINT = 1, WORLD = 2, SCALE = 3, FLUSHUI = 4, HDLOAD = 5, GLASS = 6, FRAME = 7;
  private static final String[] NAMES = { "logic", "paint", "world", "scale", "flushUi", "hdLoad", "glass", "frame" };
  private static final long[] sum = new long[NAMES.length];
  private static final long[] max = new long[NAMES.length];
  private static int frames = 0;
  private static long lastPrint = 0;
  public static int hdLoads = 0;
  public static int drawRgbCalls = 0;

  private Prof() {}

  public static void configure(String prop) {
    on = prop != null && prop.trim().toLowerCase().equals("on");
  }

  public static void add(int k, long ms) {
    if (!on) return;
    sum[k] += ms;
    if (ms > max[k]) max[k] = ms;
  }

  public static void frameDone() {
    if (!on) return;
    frames++;
    long now = System.currentTimeMillis();
    if (lastPrint == 0) lastPrint = now;
    if (now - lastPrint >= 3000 && frames > 0) {
      StringBuffer b = new StringBuffer("[PROF] ");
      b.append(frames * 1000L / (now - lastPrint)).append("fps S=").append(ScreenScaler.scale)
          .append(" log=").append(Macro.SCREEN_WIDTH).append('x').append(Macro.SCREEN_HEIGHT);
      for (int i = 0; i < NAMES.length; i++) {
        b.append(" | ").append(NAMES[i]).append(' ').append(sum[i] / frames).append('/').append(max[i]);
        sum[i] = 0;
        max[i] = 0;
      }
      b.append(" | hdLoads ").append(hdLoads).append(" drawRGB/f ").append(drawRgbCalls / frames);
      hdLoads = 0;
      drawRgbCalls = 0;
      System.out.println(b.toString());
      frames = 0;
      lastPrint = now;
    }
  }
}
