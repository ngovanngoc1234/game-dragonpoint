package lt.hd;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

/**
 * Phim di chuyen ao (joystick) cho ban dien thoai: vong trang mo ben trai man choi (joystick noi: cham dau trong vung trai thi hien tai do), keo ngon tay de di 4 huong
 * (game chi co len/xuong/trai/phai). Gui phim mui ten J2ME (-1 len, -2 xuong, -3 trai, -4 phai) nhu ban phim that.
 * Chi hien khi dang o man choi thuong (DCanvas.joystickWanted), an khi mo menu / popup.
 */
public final class Joystick {
  private Joystick() {}

  /** Bat tren APK/iOS (launcher dat); desktop: -Dlt.joy=true de thu. */
  public static volatile boolean enabled = Boolean.getBoolean("lt.joy");

  /** kiem thu: luon hien (-Dlt.joy.always=true) */
  private static final boolean ALWAYS = Boolean.getBoolean("lt.joy.always");
  private static final int UP = -1, DOWN = -2, LEFT = -3, RIGHT = -4;
  private static volatile boolean visible;
  private static int pointer = -1;       // ngon tay dang giu joystick
  private static int heldKey;            // phim dang giu
  private static float kx, ky;           // vi tri num (diem anh man hinh)
  private static float fx = -1, fy;
  private static long downAt;            // cham nhanh khong keo = cham cho game (chon quai, NPC...)
  private static int downX, downY;
  private static boolean moved;      // tam noi (joystick noi: dat tai cho ngon cai cham), -1 = vi tri mac dinh
  private static Texture ring, knob;
  /** Do dam luc nghi (0-1). */
  public static volatile float IDLE_A = 0.16f;

  /** Tam va ban kinh theo kich thuoc man that (diem anh). Dat tren khung chat, ben trai. */
  static float cx(int w, int h) { return fx >= 0 ? fx : Math.max(r(w, h) * 1.35f, w * 0.10f); }
  static float cy(int w, int h) { return fx >= 0 ? fy : h * 0.53f; }

  /**
   * Vung cham de goi joystick noi: ca nua trai man, tru cac nut that (thanh HP/MP tren trai, khung chat + o nhap
   * duoi trai, thanh ky nang duoi giua, thanh mau muc tieu tren giua) - cham vao do van cho game.
   */
  static boolean inZone(int sx, int sy, int w, int h) {
    float x = sx / (float) w, y = sy / (float) h;
    if (x >= 0.5f) return false;
    if (y < 0.20f && x < 0.30f) return false;     // HP/MP, cap do, VIP
    if (y < 0.12f) return false;                  // thanh mau muc tieu / ten ban do
    if (y > 0.66f && x < 0.33f) return false;     // khung chat va o nhap
    if (y > 0.80f) return false;                  // thanh ky nang / kinh nghiem
    return true;
  }
  static float r(int w, int h) { return h * 0.15f; }

  /** Goi moi khung hinh (luong GL): cap nhat an/hien. */
  static void update() {
    boolean v = false;
    if (enabled) {
      try {
        base.DCanvas dc = base.DCanvas.getInstance();
        v = ALWAYS || dc != null && dc.joystickWanted();
      } catch (Throwable t) {
        v = false;
      }
    }
    if (!v && visible) release();
    visible = v;
  }

  /** true = ngon tay nay thuoc joystick (khong gui cho game). */
  static boolean down(int sx, int sy, int p, int w, int h) {
    if (!visible || pointer != -1) return false;
    float dx = sx - cx(w, h), dy = sy - cy(w, h), R = r(w, h);
    boolean onRing = dx * dx + dy * dy <= R * R * 2.25f;
    if (!onRing && !inZone(sx, sy, w, h)) return false;
    if (!onRing) {
      // joystick noi: tam dat ngay cho ngon cai (giu trong man)
      fx = Math.max(R, Math.min(w - R, sx));
      fy = Math.max(R, Math.min(h - R, sy));
    }
    pointer = p;
    downAt = System.currentTimeMillis();
    downX = sx; downY = sy;
    moved = false;
    move(sx, sy, w, h);
    return true;
  }

  static boolean drag(int sx, int sy, int p, int w, int h) {
    if (p != pointer) return false;
    move(sx, sy, w, h);
    return true;
  }

  static boolean up(int p) {
    if (p != pointer) return false;
    boolean tap = !moved && System.currentTimeMillis() - downAt < 300;
    release();
    if (tap) {
      // cham nhanh: chuyen cho game nhu mot lan cham thuong
      int lx = Host.lx(downX), ly = Host.ly(downY);   // cung quy doi nhu Host.INPUT
      Host.pointerDown(lx, ly);
      Host.pointerUp(lx, ly);
    }
    return true;
  }

  private static void move(int sx, int sy, int w, int h) {
    float ox = cx(w, h), oy = cy(w, h), R = r(w, h);
    float dx = sx - ox, dy = sy - oy;
    float d = (float) Math.sqrt(dx * dx + dy * dy);
    float lim = R * 0.6f;
    if (d > lim) { dx = dx * lim / d; dy = dy * lim / d; }
    kx = ox + dx; ky = oy + dy;
    int k = 0;
    if (d > R * 0.22f) moved = true;
    if (d > R * 0.22f) k = Math.abs(dx) >= Math.abs(dy) ? (dx > 0 ? RIGHT : LEFT) : (dy > 0 ? DOWN : UP);
    setKey(k);
  }

  private static void setKey(int k) {
    if (k == heldKey) return;
    if (heldKey != 0) Host.key(heldKey, false);
    heldKey = k;
    if (k != 0) Host.key(k, true);
  }

  private static void release() {
    setKey(0);
    pointer = -1;
    fx = -1;   // nha tay: ve vi tri mac dinh
  }

  /** Ve len tren khung hinh game (toa do man hinh, y xuong). */
  static void draw(Batch b, int w, int h) {
    if (!visible) return;
    if (ring == null) { ring = circle(128, true); knob = circle(64, false); }
    float ox = cx(w, h), oy = cy(w, h), R = r(w, h);
    float px = pointer != -1 ? kx : ox, py = pointer != -1 ? ky : oy;
    float kr = R * 0.45f;
    b.begin();
    // mo nhat co the: luc nghi chi la vong mong rat nhat, khi cham hien ro hon mot chut
    b.setColor(1, 1, 1, pointer != -1 ? IDLE_A * 2.6f : IDLE_A);
    b.draw(ring, ox - R, oy - R, R * 2, R * 2);
    b.setColor(1, 1, 1, pointer != -1 ? IDLE_A * 3.2f : IDLE_A * 1.2f);
    b.draw(knob, px - kr, py - kr, kr * 2, kr * 2);
    b.setColor(1, 1, 1, 1);
    b.end();
  }

  /** Vong nen: vien trang mong + nen rat nhat; num: tron trang dac. Do mo dat khi ve. */
  private static Texture circle(int n, boolean ringStyle) {
    Pixmap pm = new Pixmap(n, n, Pixmap.Format.RGBA8888);
    pm.setBlending(Pixmap.Blending.None);
    float c = (n - 1) / 2f, r = n / 2f - 1;
    for (int y = 0; y < n; y++) {
      for (int x = 0; x < n; x++) {
        float d = (float) Math.sqrt((x - c) * (x - c) + (y - c) * (y - c));
        float a = Math.max(0, Math.min(1, r - d + 0.5f));   // khu rang cua
        int rgba;
        if (ringStyle) {
          float th = n * 0.03f;                               // vien mong
          float e = Math.max(0, Math.min(1, th - Math.abs(d - (r - th)) + 0.5f));
          rgba = e > 0.01f ? rgba(255, 255, 255, Math.max(e, a * 0.25f) * a) : rgba(255, 255, 255, a * 0.25f);
        } else {
          rgba = rgba(255, 255, 255, a * 0.9f);
        }
        pm.drawPixel(x, y, rgba);
      }
    }
    Texture t = new Texture(pm);
    t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    pm.dispose();
    return t;
  }

  private static int rgba(int r, int g, int b, float a) {
    return (r << 24) | (g << 16) | (b << 8) | Math.round(Math.max(0, Math.min(1, a)) * 255);
  }
}
