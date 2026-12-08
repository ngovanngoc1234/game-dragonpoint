package lt.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Matrix4;
import javax.microedition.lcdui.Image;

/**
 * Phan ve tren GPU (chi chay o luong GL). Graphics (MIDP) ghi lenh ve o bat ky luong nao,
 * lenh duoc thuc hien o day theo dung thu tu: dich ve la man hinh (screenFbo) hoac anh ve duoc (FBO cua Image).
 * Toa do: diem anh that cua dich, truc y huong xuong.
 */
public final class Gr {
  private Gr() {}

  public static PolygonSpriteBatch batch;
  public static Texture white;
  public static FrameBuffer screen;
  public static int screenW, screenH;

  private static Object cur;            // dich dang ve: null = chua bat dau, SCREEN, hoac Image
  public static final Object SCREEN = new Object();
  private static int curW, curH;
  private static FrameBuffer curFbo;
  private static boolean scOn;
  private static int scX, scY, scW, scH;
  private static final Matrix4 PROJ = new Matrix4();

  public static void init() {
    batch = new PolygonSpriteBatch(4000);
    // giu kenh alpha cua dich = 1 (anh ve duoc cua MIDP la anh duc): khong lo vet ke khi ve anh nay len man hinh
    batch.setBlendFunctionSeparate(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);
    Pixmap p = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
    p.setColor(Color.WHITE);
    p.fill();
    white = new Texture(p);
    p.dispose();
  }

  public static void resizeScreen(int w, int h) {
    end();
    if (screen != null && screenW == w && screenH == h) return;
    if (screen != null) screen.dispose();
    screenW = Math.max(1, w);
    screenH = Math.max(1, h);
    screen = new FrameBuffer(Pixmap.Format.RGBA8888, screenW, screenH, false);
  }

  /** Chon dich ve (SCREEN hoac Image ve duoc) va vung cat (diem anh dich; w < 0 = khong cat). */
  public static void use(Object target, int x, int y, int w, int h) {
    if (target != cur) {
      end();
      if (target == SCREEN) {
        curFbo = screen;
        curW = screenW;
        curH = screenH;
      } else {
        Image im = (Image) target;
        curFbo = im.fbo();
        curW = curFbo.getWidth();
        curH = curFbo.getHeight();
      }
      curFbo.begin();
      PROJ.setToOrtho(0, curW, curH, 0, -1, 1);
      batch.setProjectionMatrix(PROJ);
      batch.begin();
      cur = target;
      scOn = false;
    }
    boolean on = w >= 0;
    if (on) {
      int x1 = Math.max(0, x), y1 = Math.max(0, y), x2 = Math.min(curW, x + w), y2 = Math.min(curH, y + h);
      x = x1; y = y1; w = Math.max(0, x2 - x1); h = Math.max(0, y2 - y1);
    }
    if (on != scOn || (on && (x != scX || y != scY || w != scW || h != scH))) {
      batch.flush();
      if (on) {
        Gdx.gl.glEnable(GL20.GL_SCISSOR_TEST);
        Gdx.gl.glScissor(x, curH - (y + h), w, h);
      } else {
        Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
      }
      scOn = on; scX = x; scY = y; scW = w; scH = h;
    }
  }

  /** Ket thuc dich hien tai (flush + tra framebuffer). */
  public static void end() {
    if (cur == null) return;
    batch.end();
    if (scOn) Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
    scOn = false;
    curFbo.end();
    cur = null;
    curFbo = null;
  }

  public static void flush() {
    if (cur != null) batch.flush();
  }

  public static Object current() {
    return cur;
  }

  // ---------------------------------------------------------------- hinh co ban
  private static final float[] Q = new float[20];

  /** Tu giac to mau (4 dinh theo thu tu vong). */
  public static void quad(float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, float color) {
    tex(white, x0, y0, 0.5f, 0.5f, x1, y1, 0.5f, 0.5f, x2, y2, 0.5f, 0.5f, x3, y3, 0.5f, 0.5f, color);
  }

  public static void rect(float x, float y, float w, float h, float color) {
    quad(x, y, x + w, y, x + w, y + h, x, y + h, color);
  }

  public static void tex(Texture t, float x0, float y0, float u0, float v0, float x1, float y1, float u1, float v1,
      float x2, float y2, float u2, float v2, float x3, float y3, float u3, float v3, float color) {
    float[] q = Q;
    q[0] = x0; q[1] = y0; q[2] = color; q[3] = u0; q[4] = v0;
    q[5] = x1; q[6] = y1; q[7] = color; q[8] = u1; q[9] = v1;
    q[10] = x2; q[11] = y2; q[12] = color; q[13] = u2; q[14] = v2;
    q[15] = x3; q[16] = y3; q[17] = color; q[18] = u3; q[19] = v3;
    batch.draw(t, q, 0, 20);
  }

  /** Da giac loi/quat: cac dinh (x,y) xen ke, to bang tam giac quat tu dinh 0. */
  public static void fan(float[] xy, int n, float color) {
    if (n < 3) return;
    float[] v = new float[n * 5];
    for (int i = 0; i < n; i++) {
      v[i * 5] = xy[i * 2]; v[i * 5 + 1] = xy[i * 2 + 1]; v[i * 5 + 2] = color; v[i * 5 + 3] = 0.5f; v[i * 5 + 4] = 0.5f;
    }
    short[] tri = new short[(n - 2) * 3];
    for (int i = 0; i < n - 2; i++) { tri[i * 3] = 0; tri[i * 3 + 1] = (short) (i + 1); tri[i * 3 + 2] = (short) (i + 2); }
    batch.draw(white, v, 0, v.length, tri, 0, tri.length);
  }

  /** Dai vien: cap dinh trong/ngoai xen ke (in0,out0,in1,out1...), n cap. */
  public static void strip(float[] xy, int pairs, float color) {
    if (pairs < 2) return;
    int n = pairs * 2;
    float[] v = new float[n * 5];
    for (int i = 0; i < n; i++) {
      v[i * 5] = xy[i * 2]; v[i * 5 + 1] = xy[i * 2 + 1]; v[i * 5 + 2] = color; v[i * 5 + 3] = 0.5f; v[i * 5 + 4] = 0.5f;
    }
    short[] tri = new short[(pairs - 1) * 6];
    for (int i = 0; i < pairs - 1; i++) {
      short a = (short) (i * 2), b = (short) (i * 2 + 1), c = (short) (i * 2 + 2), d = (short) (i * 2 + 3);
      tri[i * 6] = a; tri[i * 6 + 1] = b; tri[i * 6 + 2] = c;
      tri[i * 6 + 3] = b; tri[i * 6 + 4] = d; tri[i * 6 + 5] = c;
    }
    batch.draw(white, v, 0, v.length, tri, 0, tri.length);
  }

  public static float color(int rgb, float a) {
    return Color.toFloatBits((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, Math.round(a * 255));
  }
}
