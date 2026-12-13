package lt.hd;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.microedition.lcdui.*;
import lt.gdx.Gr;

/**
 * Nen chay MIDlet tren libGDX.
 * - Game ve o luong cua no (serviceRepaints): Graphics ghi lenh -> hang doi -> luong GL thuc hien (drain()).
 * - Moi khung: xoa Gr.screen, ve, roi doi Gr.screen <-> front; render() chi chieu 'front' ra man hinh.
 * - Phim / cham duoc chuyen sang luong EVENTS (khong goi game o luong GL de tranh ket).
 */
public final class Host {
  private Host() {}

  public static final Properties PROPS = new Properties();
  static volatile Displayable current;
  static volatile boolean dirty;
  static volatile int lw = 1000, lh = 562;
  static int lastLw = -1, lastLh = -1;
  static volatile int devW = 1280, devH = 720;
  static final Object PAINT = new Object();
  static volatile long lastPaint;
  static volatile boolean shown;
  /** ung dung dang chay ngam (Android/iOS): khong ve, vi luong GL dung lai va hang doi lenh ve se phinh mai */
  static volatile boolean paused;
  static final ExecutorService SERIAL = Executors.newSingleThreadExecutor(r -> daemon(r, "callSerially"));
  static final ExecutorService EVENTS = Executors.newSingleThreadExecutor(r -> daemon(r, "events"));
  static final ScheduledExecutorService LATER = Executors.newSingleThreadScheduledExecutor(r -> daemon(r, "later"));

  static Thread daemon(Runnable r, String n) { Thread t = new Thread(r, n); t.setDaemon(true); return t; }

  public static String prop(String k) { return PROPS.getProperty(k); }
  public static int logicalW() { return lw; }
  public static int logicalH() { return lh; }
  public static Displayable current() { return current; }

  // ------------------------------------------------------------------ hang doi lenh ve
  static final ConcurrentLinkedQueue<Runnable> Q = new ConcurrentLinkedQueue<>();
  static final AtomicInteger pendingFrames = new AtomicInteger();
  static FrameBuffer front;
  static Thread glThread;

  public static void post(Runnable r) { Q.add(r); }

  /** Luong GL: thuc hien moi lenh dang cho. */
  public static void drain() {
    glThread = Thread.currentThread();
    Runnable r;
    while ((r = Q.poll()) != null) {
      try { r.run(); } catch (Throwable t) { t.printStackTrace(); }
    }
    Gr.end();
  }

  /** Doc diem anh cua anh ve duoc (dong bo; goi tu luong game). */
  public static void readPixels(Image im, int[] out, int o, int s, int x, int y, int w, int h) {
    CountDownLatch done = new CountDownLatch(1);
    Runnable job = () -> {
      try {
        Gr.end();
        FrameBuffer f = im.fbo();
        int f0 = Math.max(1, f.getWidth() / Math.max(1, im.getWidth()));
        int W = f.getWidth(), H = f.getHeight();
        ByteBuffer b = BufferUtils.newByteBuffer(W * H * 4);
        f.begin();
        Gdx.gl.glPixelStorei(GL20.GL_PACK_ALIGNMENT, 1);
        Gdx.gl.glReadPixels(0, 0, W, H, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, b);
        f.end();
        for (int j = 0; j < h; j++) {
          int py = Math.min(H - 1, (y + j) * f0 + f0 / 2);
          int row = H - 1 - py;                 // FBO: hang 0 o duoi
          for (int i = 0; i < w; i++) {
            int px = Math.min(W - 1, (x + i) * f0 + f0 / 2);
            int p = (row * W + px) * 4;
            int R = b.get(p) & 255, G = b.get(p + 1) & 255, B = b.get(p + 2) & 255, A = b.get(p + 3) & 255;
            out[o + j * s + i] = (A << 24) | (R << 16) | (G << 8) | B;
          }
        }
      } finally {
        done.countDown();
      }
    };
    if (Thread.currentThread() == glThread) { job.run(); return; }
    post(job);
    try { done.await(5, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
  }

  // ------------------------------------------------------------------ ve khung hinh
  public static void requestRepaint(Canvas c) { dirty = true; }

  public static void serviceRepaints(Canvas c) {
    if (dirty && current == c) paintNow(c);
  }

  static void paintNow(Canvas c) {
    if (paused) return;            // giu 'dirty' de ve lai ngay khi quay lai
    synchronized (PAINT) {
      // giu toi da 2 khung chua ve xong tren GPU
      long t0 = System.currentTimeMillis();
      while (pendingFrames.get() >= 2 && System.currentTimeMillis() - t0 < 500) {
        try { PAINT.wait(5); } catch (InterruptedException e) { return; }
      }
      dirty = false;
      lastPaint = System.currentTimeMillis();
      if (lw != lastLw || lh != lastLh) {
        lastLw = lw; lastLh = lh;
        try { c.fireSizeChanged(lw, lh); } catch (Throwable t) { t.printStackTrace(); }
      }
      pendingFrames.incrementAndGet();
      post(() -> {
        Gr.use(Gr.SCREEN, 0, 0, -1, -1);
        Gr.end();
        Gr.screen.begin();
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gr.screen.end();
      });
      try {
        c.hdPaint(new Graphics(Hd.scale, lw, lh));
      } catch (Throwable t) {
        t.printStackTrace();
      }
      post(Host::swap);
      // do toc do ve (bat bang -Dlt.fps=true)
      if (FPS_LOG) {
        long now = System.currentTimeMillis();
        fpsN++; fpsMs += now - lastPaint; if (now - lastPaint > fpsMax) fpsMax = now - lastPaint;
        if (now - fpsT0 >= 2000) {
          System.out.println("[HD] fps " + (fpsN * 1000 / Math.max(1, now - fpsT0)) + " ve tb " + (fpsMs / Math.max(1, fpsN)) + "ms max " + fpsMax + "ms");
          fpsT0 = now; fpsN = 0; fpsMs = 0; fpsMax = 0;
        }
      }
    }
  }
  static final boolean FPS_LOG = Boolean.getBoolean("lt.fps");
  static long fpsT0, fpsMs, fpsMax; static int fpsN;

  /** Luong GL: khung vua ve xong thanh 'front'. */
  static void swap() {
    Gr.end();
    FrameBuffer t = front;
    if (t == null || t.getWidth() != Gr.screenW || t.getHeight() != Gr.screenH) {
      if (t != null) t.dispose();
      t = new FrameBuffer(Pixmap.Format.RGBA8888, Gr.screenW, Gr.screenH, false);
    }
    front = Gr.screen;
    Gr.screen = t;
    pendingFrames.decrementAndGet();
    if (!firstShown) { firstShown = true; System.out.println("[GDX] khung hinh dau tien sau " + (System.currentTimeMillis() - T0) + " ms"); }
  }

  static final long T0 = System.currentTimeMillis();
  static boolean firstShown;

  /** Luong GL: chieu 'front' len man hinh. */
  public static void present() {
    Gdx.gl.glClearColor(0, 0, 0, 1);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    if (front == null) return;
    int w = Gdx.graphics.getBackBufferWidth(), h = Gdx.graphics.getBackBufferHeight();
    Gdx.gl.glViewport(0, 0, w, h);
    Gr.batch.getProjectionMatrix().setToOrtho(0, w, h, 0, -1, 1);
    Gr.batch.setProjectionMatrix(Gr.batch.getProjectionMatrix());
    Gr.batch.disableBlending();
    Gr.batch.begin();
    Gr.batch.draw(front.getColorBufferTexture(), 0, 0, front.getWidth(), front.getHeight(), 0, 0, front.getWidth(), front.getHeight(), false, FLIP);
    Gr.batch.end();
    Gr.batch.enableBlending();
    Joystick.update();
    Joystick.draw(Gr.batch, w, h);
    String p = shotReq;
    if (p != null) {
      shotReq = null;
      byte[] px = ScreenUtils.getFrameBufferPixels(0, 0, w, h, false);
      Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
      ByteBuffer bb = pm.getPixels();
      bb.position(0);
      bb.put(px);
      bb.position(0);
      for (int i = 3; i < px.length; i += 4) bb.put(i, (byte) 255);
      PixmapIO.writePNG(Gdx.files.absolute(p), pm, -1, true);
      pm.dispose();
      System.out.println("[GDX] da chup " + p);
      CountDownLatch l = shotDone;
      if (l != null) l.countDown();
    }
  }

  static final boolean FLIP = Boolean.getBoolean("lt.flip");
  static volatile String shotReq;
  static volatile CountDownLatch shotDone;

  public static void shot(String path) {
    shotDone = new CountDownLatch(1);
    shotReq = path;
    try { shotDone.await(5, TimeUnit.SECONDS); } catch (InterruptedException e) { }
  }

  /** Luong GL: ung dung bi an (chuyen app, tat man hinh). Game van chay (giu ket noi), chi dung ve. */
  public static void pause() {
    paused = true;            // khung dang ve do (neu co) van nam trong hang doi, se ve xong khi quay lai
  }

  /** Luong GL: ung dung hien lai: ve lai ca khung. */
  public static void resume() {
    paused = false;
    dirty = true;
  }

  /** Luong GL: cua so doi co. */
  public static void resize(int w, int h) {
    devW = Math.max(1, w); devH = Math.max(1, h);
    int[] l = Hd.chooseLogical(devW, devH);
    lw = l[0]; lh = l[1];
    Hd.scale = Math.max((float) devW / lw, (float) devH / lh);
    Hd.mutableFactor = Hd.scale <= 1.25f ? 1 : Hd.scale <= 2.4f ? 2 : 3;
    Hd.updateZoom();
    Gr.resizeScreen(devW, devH);
    dirty = true;
  }

  /** Bo hen gio: ve lai man hinh tinh khi game khong tu ve. */
  static void startTimer() {
    LATER.scheduleAtFixedRate(() -> {
      Displayable d = current;
      if (dirty && d instanceof Canvas && shown && System.currentTimeMillis() - lastPaint > 1000) paintNow((Canvas) d);
    }, 200, 100, TimeUnit.MILLISECONDS);
  }

  // ------------------------------------------------------------------ khoi dong
  public static void startMidlet(String cls) {
    Hd.onLoaded = () -> dirty = true;
    Thread t = new Thread(() -> {
      try {
        Hd.installZoomHook();
        javax.microedition.midlet.MIDlet m = (javax.microedition.midlet.MIDlet) Class.forName(cls).getDeclaredConstructor().newInstance();
        m.hdStart();
        shown = true;
        startTimer();
        String ctl = System.getProperty("lt.ctl");
        if (ctl != null) startCtl(ctl);
      } catch (Throwable e) {
        e.printStackTrace();
      }
    }, "midlet");
    t.setDaemon(true);
    t.start();
  }

  public static void setCurrent(Displayable d) {
    if (d == null) return;
    Displayable old = current;
    current = d;
    if (old instanceof Canvas && old != d) try { ((Canvas) old).hdHide(); } catch (Throwable t) { }
    if (d instanceof Canvas) {
      if (old != d) try { ((Canvas) d).hdShow(); } catch (Throwable t) { }
      dirty = true;
    } else {
      showForm(d);
    }
  }

  public static void formChanged(Displayable d) {
    if (d == current && !(d instanceof Canvas)) showForm(d);
  }

  public static void callSerially(Runnable r) { SERIAL.execute(r); }

  public static void exit() {
    if (Gdx.app != null) Gdx.app.exit(); else System.exit(0);
  }

  // ------------------------------------------------------------------ form (nhap chu): hop nhap cua he thong
  static volatile Displayable formShown;

  static void showForm(Displayable d) {
    if (formShown == d) return;
    List<TextField> fields = fields(d);
    if (fields.isEmpty() || Gdx.input == null) return;
    // ma game them tung o (append) -> form bao doi nhieu lan; o duoc cham chua co thi doi lan sau
    int focus = peekFocus();
    if (focus >= fields.size()) return;
    formShown = d;
    if (focus >= 0) { takeFocus(); askOnly(d, fields, focus); return; }
    ask(d, fields, 0);
  }

  /** O nhap ma game danh dau (face.FormDes.hdFocus): nguoi choi cham dung o nao thi chi hoi o do. */
  static int peekFocus() {
    try {
      return Class.forName("face.FormDes").getField("hdFocus").getInt(null);
    } catch (Throwable t) {
      return -1;
    }
  }

  static void takeFocus() {
    try {
      Class.forName("face.FormDes").getField("hdFocus").setInt(null, -1);
    } catch (Throwable t) { }
  }

  static boolean isPassword(TextField tf) {
    if ((tf.getConstraints() & TextField.PASSWORD) != 0) return true;
    String l = tf.getLabel();
    return l != null && l.toLowerCase().contains("mật khẩu");
  }

  /** Hoi rieng o i, xong thi bam OK cua form (khong hoi cac o khac). */
  static void askOnly(Displayable d, List<TextField> f, int i) {
    if (current != d) return;
    TextField tf = f.get(i);
    Gdx.app.postRunnable(() -> Gdx.input.getTextInput(new Input.TextInputListener() {
      public void input(String s) { tf.setString(s); formShown = null; fireDefault(d); }
      public void canceled() { formShown = null; fireBack(d); }
    }, prompt(d, tf), tf.getString(), "", keyboard(tf)));
  }

  static Input.OnscreenKeyboardType keyboard(TextField tf) {
    return isPassword(tf) ? Input.OnscreenKeyboardType.Password
        : (tf.getConstraints() & 0xffff) == TextField.NUMERIC || (tf.getConstraints() & 0xffff) == TextField.PHONENUMBER
            ? Input.OnscreenKeyboardType.NumberPad : Input.OnscreenKeyboardType.Default;
  }

  static List<TextField> fields(Displayable d) {
    List<TextField> r = new ArrayList<>();
    List<Item> items = new ArrayList<>();
    if (d instanceof Form) items.addAll(((Form) d).items);
    if (d instanceof TextBox) items.add(((TextBox) d).field);
    for (Item it : items) if (it instanceof TextField) r.add((TextField) it);
    return r;
  }

  static void ask(Displayable d, List<TextField> f, int i) {
    if (current != d) return;
    if (i >= f.size()) { formShown = null; fireDefault(d); return; }
    TextField tf = f.get(i);
    Gdx.app.postRunnable(() -> Gdx.input.getTextInput(new Input.TextInputListener() {
      public void input(String s) { tf.setString(s); ask(d, f, i + 1); }
      public void canceled() { formShown = null; fireBack(d); }
    }, prompt(d, tf), tf.getString(), "", keyboard(tf)));
  }

  static String prompt(Displayable d, TextField tf) {
    String p = tf.getLabel() == null || tf.getLabel().isEmpty() ? (d.getTitle() == null ? "" : d.getTitle()) : tf.getLabel();
    Ticker t = d.getTicker();
    if (t != null && t.getString() != null && !t.getString().isEmpty()) p = t.getString() + " - " + p;
    return p;
  }

  static void fireDefault(Displayable d) {
    for (Command c : d.commandList()) if (c.getCommandType() == Command.OK || c.getCommandType() == Command.SCREEN) { fire(d, c); return; }
  }

  static void fireBack(Displayable d) {
    for (Command c : d.commandList()) if (c.getCommandType() == Command.BACK || c.getCommandType() == Command.CANCEL || c.getCommandType() == Command.EXIT) { fire(d, c); return; }
  }

  static void fire(Displayable d, Command c) {
    SERIAL.execute(() -> {
      try { d.fire(c); } catch (Throwable t) { t.printStackTrace(); }
      // form van con (vd ten khong hop le): hien lai hop nhap, kem loi nhan (ticker) neu co
      if (current == d && !(d instanceof Canvas)) { formShown = null; showForm(d); }
    });
  }

  // ------------------------------------------------------------------ nhap lieu
  static final long MIN_PRESS = 160;
  static volatile long pressAt;

  static int lx(int sx) { return (int) (sx / Hd.scale); }
  static int ly(int sy) { return (int) (sy / Hd.scale); }

  /** Lan nha tay dang bi hoan (MIN_PRESS) cua lan cham truoc; null = khong co. */
  static ScheduledFuture<?> pendingUp;
  static Runnable pendingUpRun;

  static synchronized void pointerDown(int x, int y) {
    Displayable d = current;
    if (!(d instanceof Canvas)) return;
    // cham moi den khi lan nha cua lan cham truoc con dang hoan: gui lan nha do NGAY (truoc lan nhan moi).
    // Neu de no den sau, no xoa co "dang nhan" cua lan cham moi -> game bo qua lan cham moi (cham nhanh bi mat).
    if (pendingUp != null && pendingUp.cancel(false)) pendingUpRun.run();
    pendingUp = null;
    pendingUpRun = null;
    pressAt = System.currentTimeMillis();
    EVENTS.execute(() -> ((Canvas) d).hdPointerPressed(x, y));
  }

  static synchronized void pointerUp(int x, int y) {
    Displayable d = current;
    if (!(d instanceof Canvas)) return;
    long wait = pressAt + MIN_PRESS - System.currentTimeMillis();
    Runnable r = () -> EVENTS.execute(() -> ((Canvas) d).hdPointerReleased(x, y));
    if (wait <= 0) { r.run(); return; }
    pendingUpRun = r;
    pendingUp = LATER.schedule(r, wait, TimeUnit.MILLISECONDS);
  }

  static volatile long keyAt;

  /** Phim Back cua Android: nhu phim mem phai (dong cua so / tro ve). Goi tu AndroidLauncher. */
  public static void backKey() {
    key(-7, true);
    key(-7, false);
  }

  static void key(int k, boolean down) {
    Displayable d = current;
    if (k == 0 || !(d instanceof Canvas)) return;
    if (down) {
      keyAt = System.currentTimeMillis();
      EVENTS.execute(() -> ((Canvas) d).hdKeyPressed(k));
      return;
    }
    // Phim Back cua Android (va phim gui tu adb) bao nhan + nha cung luc: giu "nhan" it nhat MIN_PRESS
    // de game kip thay trong mot khung hinh (giong cham man hinh), neu khong cua so khong dong.
    long wait = keyAt + MIN_PRESS - System.currentTimeMillis();
    Runnable r = () -> EVENTS.execute(() -> ((Canvas) d).hdKeyReleased(k));
    if (wait <= 0) r.run(); else LATER.schedule(r, wait, TimeUnit.MILLISECONDS);
  }

  public static final InputAdapter INPUT = new InputAdapter() {
    boolean shift;
    @Override public boolean keyDown(int k) {
      if (k == Input.Keys.SHIFT_LEFT || k == Input.Keys.SHIFT_RIGHT) shift = true;
      key(Keys.from(k, shift), true);
      return true;
    }
    @Override public boolean keyUp(int k) {
      if (k == Input.Keys.SHIFT_LEFT || k == Input.Keys.SHIFT_RIGHT) shift = false;
      key(Keys.from(k, shift), false);
      return true;
    }
    // ngon tay giu phim di chuyen ao khong gui cho game; ngon tay con lai (ngon dau tien cham ngoai joystick) la con tro cua game
    int gameP = -1;
    @Override public boolean touchDown(int x, int y, int p, int b) {
      if (Joystick.down(x, y, p, Gdx.graphics.getWidth(), Gdx.graphics.getHeight())) return true;
      if (gameP != -1 && gameP != p) return true;
      gameP = p;
      pointerDown(lx(x), ly(y));
      return true;
    }
    @Override public boolean touchUp(int x, int y, int p, int b) {
      if (Joystick.up(p)) return true;
      if (p != gameP) return true;
      gameP = -1;
      pointerUp(lx(x), ly(y));
      return true;
    }
    @Override public boolean touchDragged(int x, int y, int p) {
      if (Joystick.drag(x, y, p, Gdx.graphics.getWidth(), Gdx.graphics.getHeight())) return true;
      Displayable d = current;
      if (p == gameP && d instanceof Canvas) { int X = lx(x), Y = ly(y); EVENTS.execute(() -> ((Canvas) d).hdPointerDragged(X, Y)); }
      return true;
    }
  };

  // ------------------------------------------------------------------ dieu khien kiem thu qua tep (-Dlt.ctl)
  static void startCtl(String file) {
    final java.io.File p = new java.io.File(file);
    Thread t = new Thread(() -> {
      while (true) {
        try {
          Thread.sleep(150);
          if (!p.exists()) continue;
          List<String> lines = new ArrayList<>();
          try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(new java.io.FileInputStream(p), "UTF-8"))) {
            String l;
            while ((l = r.readLine()) != null) lines.add(l);
          }
          p.delete();
          for (String l : lines) ctl(l.trim());
        } catch (Throwable e) {
          System.out.println("[CTL] loi: " + e);
        }
      }
    }, "ctl");
    t.setDaemon(true);
    t.start();
  }

  static void ctl(String l) throws Exception {
    if (l.isEmpty()) return;
    String[] a = l.split(" ", 2);
    String arg = a.length > 1 ? a[1] : "";
    Displayable d = current;
    switch (a[0]) {
      case "shot": shot(new java.io.File(arg).getAbsolutePath()); break;
      case "wait": Thread.sleep(Long.parseLong(arg)); break;
      case "touch": { String[] q = arg.split(" "); INPUT.touchDown(Integer.parseInt(q[0]), Integer.parseInt(q[1]), 0, 0); break; }
      case "drag": { String[] q = arg.split(" "); INPUT.touchDragged(Integer.parseInt(q[0]), Integer.parseInt(q[1]), 0); break; }
      case "release": { String[] q = arg.split(" "); INPUT.touchUp(Integer.parseInt(q[0]), Integer.parseInt(q[1]), 0, 0); break; }
      case "key": { int k = Integer.parseInt(arg); key(k, true); Thread.sleep(60); key(k, false); break; }
      case "tap": {
        String[] xy = arg.split(" ");
        int x = Integer.parseInt(xy[0]), y = Integer.parseInt(xy[1]);
        pointerDown(x, y); Thread.sleep(60); pointerUp(x, y);
        break;
      }
      case "form": {
        String[] v = arg.split("\\|", -1);
        int i = 0;
        for (TextField tf : fields(d)) if (i < v.length) tf.setString(v[i++]);
        formShown = null;
        fireDefault(d);
        break;
      }
      case "exit": exit(); break;
      default: System.out.println("[CTL] ? " + l);
    }
  }
}
