package model;

/**
 * Vanh trang tri quanh "map NPC": anh nen to hon map goc Bx o moi ben trai/phai, By o tren/duoi.
 * Server khong biet vanh (toa do, kich thuoc giu nguyen); client ve anh lech (-bx, -by) va cho camera
 * cuon vao vanh. Map khong vanh (B = 0) giu y het hanh vi cu.
 */
public final class MapBorder {

  /** Vanh cua map hien tai, don vi pixel (= so o * 16). Dat khi nap anh nen map; 0 khi khong vanh. */
  public static int bx;
  public static int by;

  private MapBorder() {
  }

  /**
   * Tim mapId trong noi dung ids.txt (moi dong "id" hoac "id:Bx,By", Bx/By tinh bang O).
   * Tra {Bx, By} (o), {0,0} khi co anh nhung khong vanh, null khi map khong co anh.
   */
  public static int[] parse(String idsText, int mapId) {
    if (idsText == null) return null;
    int n = idsText.length();
    int start = 0;
    while (start <= n) {
      int end = start;
      while (end < n && idsText.charAt(end) != '\n' && idsText.charAt(end) != '\r' && idsText.charAt(end) != ',') {
        // dau phay chi la phan cach dong khi chua gap ':' (dang cu "id,id"); sau ':' no thuoc "Bx,By"
        end++;
      }
      int colon = idsText.indexOf(':', start);
      if (colon >= 0 && colon < end) {
        // dong co vanh: doc toi het dong (bo qua dau phay)
        end = colon;
        while (end < n && idsText.charAt(end) != '\n' && idsText.charAt(end) != '\r') end++;
        String id = idsText.substring(start, colon).trim();
        if (id.equals(String.valueOf(mapId))) {
          String rest = idsText.substring(colon + 1, end).trim();
          int comma = rest.indexOf(',');
          int[] b = new int[] {0, 0};
          try {
            if (comma >= 0) {
              b[0] = Integer.parseInt(rest.substring(0, comma).trim());
              b[1] = Integer.parseInt(rest.substring(comma + 1).trim());
            }
          } catch (NumberFormatException e) {
            b[0] = 0;
            b[1] = 0;
          }
          if (b[0] < 0) b[0] = 0;
          if (b[1] < 0) b[1] = 0;
          return b;
        }
      } else {
        String id = idsText.substring(start, end).trim();
        if (id.length() > 0 && id.equals(String.valueOf(mapId))) return new int[] {0, 0};
      }
      start = end + 1;
    }
    return null;
  }

  /**
   * Kep camera (pixel) cho mot truc: lo = -borderPx, hi = mapPx + borderPx - viewPx;
   * man hinh rong hon ca map + vanh (hi < lo) thi dat giua.
   */
  public static int clamp(int cam, int mapPx, int viewPx, int borderPx) {
    int lo = -borderPx;
    int hi = mapPx + borderPx - viewPx;
    if (hi < lo) return (lo + hi) / 2;
    if (cam < lo) return lo;
    if (cam > hi) return hi;
    return cam;
  }

  /** Doi toa do man hinh sang o; -1 khi cham vao vanh (ngoai map goc). */
  public static int tileFromScreen(int screen, int cam, int tiles) {
    int px = screen + cam;
    if (px < 0) return -1;
    int t = px / 16;
    return t >= tiles ? -1 : t;
  }
}
