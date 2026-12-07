package lt.hd;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.jar.*;
import javax.microedition.lcdui.*;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.TextField;
import javax.microedition.midlet.MIDlet;
import javax.swing.*;

/**
 * Chay MIDlet Long Tinh trong cua so Java2D o do phan giai that.
 *   java -cp <lop client>;<runtime>;<LongTinh.jar> lt.hd.Host <LongTinh.jar> <assets-hd> [fonts]
 */
public final class Host {
  private Host() {}

  static final Properties PROPS = new Properties();
  static volatile Displayable current;
  static JFrame frame;
  static View view;
  static JDialog formDlg;
  static final Object PAINT = new Object();
  static volatile boolean dirty;
  static volatile int lw = 1000, lh = 562;
  static int lastLw = -1, lastLh = -1;
  /** Kich thuoc map hien tai (diem logic) de zoom vua map; 0 = ngoai game. */
  static int mapW = 0, mapH = 0;
  static BufferedImage back, front;
  static final ExecutorService SERIAL = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "callSerially"); t.setDaemon(true); return t; });
  static long frames, fpsT0 = System.currentTimeMillis();
  static volatile double fps;

  public static String prop(String k) { return PROPS.getProperty(k); }
  public static int logicalW() { return lw; }
  public static int logicalH() { return lh; }
  public static Displayable current() { return current; }
  public static double fps() { return fps; }
  static volatile long paintNs, paintN, lastPaint, paintMax;
  static final long T0 = System.currentTimeMillis();
  static boolean firstShown;
  static volatile boolean shown;
  public static String paintStat() { long n = paintN, t = paintNs; paintN = 0; paintNs = 0; long mx = paintMax; paintMax = 0; return n == 0 ? "-" : String.format("%.1fms max=%.0fms x%d", t / 1e6 / n, mx / 1e6, n); }

  /** Ban goi (java -jar LongTinhHD.jar): manifest game nam ngay trong jar dang chay. */
  static String selfJar() {
    try {
      Path p = Paths.get(Host.class.getProtectionDomain().getCodeSource().getLocation().toURI());
      if (p.toString().endsWith(".jar")) return p.toString();
    } catch (Exception e) { }
    return "LongTinh.jar";
  }

  public static void main(String[] a) throws Exception {
    String jar = a.length > 0 ? a[0] : selfJar();
    Path hd = Paths.get(a.length > 1 ? a[1] : "assets-hd");
    Path fonts = Paths.get(a.length > 2 ? a[2] : "fonts");
    try (JarFile jf = new JarFile(jar)) {
      Manifest mf = jf.getManifest();
      for (Map.Entry<Object, Object> e : mf.getMainAttributes().entrySet()) PROPS.put(e.getKey().toString(), e.getValue().toString());
    }
    // lop nen tu lo HD: tat phan HD / phong to cu cua ban J2ME
    PROPS.put("LT-HD", "off");
    PROPS.put("LT-Scale", "1");
    for (String k : System.getProperties().stringPropertyNames())
      if (k.startsWith("app.")) PROPS.put(k.substring(4), System.getProperty(k));
    Hd.load(hd);
    Hd.onLoaded = () -> dirty = true;
    if (System.getProperty("microedition.platform") == null) System.setProperty("microedition.platform", "MicroEmulator-HD");
    if (System.getProperty("microedition.locale") == null) System.setProperty("microedition.locale", "vi-VN");
    try {
      java.awt.Font r = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, fonts.resolve("BeVietnamPro-Regular.ttf").toFile());
      java.awt.Font b = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, fonts.resolve("BeVietnamPro-Bold.ttf").toFile());
      Font.setBaseFonts(r, b);
    } catch (Exception e) {
      System.err.println("[HD] khong nap duoc phong: " + e);
    }
    int w0 = Integer.getInteger("lt.w", 1280), h0 = Integer.getInteger("lt.h", 720);
    SwingUtilities.invokeAndWait(() -> createWindow(w0, h0));
    String cls = PROPS.getProperty("MIDlet-1", "Long Tinh,/icon.png,game.CMidlet").split(",")[2].trim();
    MIDlet m = (MIDlet) Class.forName(cls).getDeclaredConstructor().newInstance();
    m.hdStart();
    shown = true;
    java.util.Timer tm = new java.util.Timer("repaint", true);
    tm.scheduleAtFixedRate(new TimerTask() {
      public void run() {
        Displayable d = current;
        // chi ve tu bo hen gio khi vong lap game khong tu ve (vd man hinh tinh), tranh ve chen ngang luc game dang nap
        if (dirty && d instanceof Canvas && shown && System.currentTimeMillis() - lastPaint > 1000) paintNow((Canvas) d);
      }
    }, 200, 100);
    if (System.getProperty("lt.ctl") != null) Ctl.start(System.getProperty("lt.ctl"));
  }

  // Game kiem tra "dang nhan chuot" moi nhip (100 ms). Cu nhap chuot nhanh hon 1 nhip se bi bo qua,
  // nen giu trang thai nhan toi thieu MIN_PRESS ms roi moi bao nha chuot.
  static final long MIN_PRESS = 160;
  static volatile long pressAt;
  static final ScheduledExecutorService LATER = Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r, "pointer"); t.setDaemon(true); return t; });

  static void pointerDown(int x, int y) {
    if (!(current instanceof Canvas)) return;
    pressAt = System.currentTimeMillis();
    ((Canvas) current).hdPointerPressed(x, y);
  }

  static void pointerUp(int x, int y) {
    Displayable d = current;
    if (!(d instanceof Canvas)) return;
    long wait = pressAt + MIN_PRESS - System.currentTimeMillis();
    if (wait <= 0) ((Canvas) d).hdPointerReleased(x, y);
    else LATER.schedule(() -> ((Canvas) d).hdPointerReleased(x, y), wait, TimeUnit.MILLISECONDS);
  }

  static void resizeView(int w, int h) {
    view.setPreferredSize(new Dimension(w, h));
    frame.pack();
    relayout();
    dirty = true;
  }

  // ------------------------------------------------------------------ cua so
  static final class View extends JPanel {
    View() { setBackground(Color.BLACK); setFocusable(true); setFocusTraversalKeysEnabled(false); }
    @Override protected void paintComponent(java.awt.Graphics g) {
      super.paintComponent(g);
      synchronized (PAINT) {
        BufferedImage f = front;
        if (f != null) g.drawImage(f, 0, 0, null);
      }
    }
  }

  static void createWindow(int w, int h) {
    frame = new JFrame(PROPS.getProperty("MIDlet-Name", "Long Tinh") + " HD");
    view = new View();
    view.setPreferredSize(new Dimension(w, h));
    frame.setContentPane(view);
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    try { frame.setIconImage(javax.imageio.ImageIO.read(Host.class.getResourceAsStream("/icon.png"))); } catch (Exception e) { }
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.addComponentListener(new ComponentAdapter() {
      public void componentResized(ComponentEvent e) { relayout(); dirty = true; }
    });
    KeyAdapter ka = new KeyAdapter() {
      public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_F11 || (e.getKeyCode() == KeyEvent.VK_ENTER && e.isAltDown())) { toggleFull(); return; }
        if (e.getKeyCode() == KeyEvent.VK_F12) {
          try {
            Path dir = Paths.get(System.getProperty("user.home"), "Pictures", "LongTinhHD");
            Files.createDirectories(dir);
            shot(dir.resolve("anh_" + System.currentTimeMillis() + ".png"));
          } catch (IOException ex) { ex.printStackTrace(); }
          return;
        }
        int k = Keys.from(e);
        if (k != 0 && current instanceof Canvas) ((Canvas) current).hdKeyPressed(k);
      }
      public void keyReleased(KeyEvent e) {
        int k = Keys.from(e);
        if (k != 0 && current instanceof Canvas) ((Canvas) current).hdKeyReleased(k);
      }
    };
    view.addKeyListener(ka);
    MouseAdapter ma = new MouseAdapter() {
      int lx(MouseEvent e) { return (int) (e.getX() / Hd.scale); }
      int ly(MouseEvent e) { return (int) (e.getY() / Hd.scale); }
      public void mousePressed(MouseEvent e) { view.requestFocusInWindow(); pointerDown(lx(e), ly(e)); }
      public void mouseReleased(MouseEvent e) { pointerUp(lx(e), ly(e)); }
      public void mouseDragged(MouseEvent e) { if (current instanceof Canvas) ((Canvas) current).hdPointerDragged(lx(e), ly(e)); }
    };
    view.addMouseListener(ma);
    view.addMouseMotionListener(ma);
    frame.setVisible(true);
    view.requestFocusInWindow();
    relayout();
  }

  static Rectangle normalBounds;

  static void toggleFull() {
    GraphicsDevice gd = frame.getGraphicsConfiguration().getDevice();
    boolean full = gd.getFullScreenWindow() == frame;
    frame.dispose();
    if (full) {
      gd.setFullScreenWindow(null);
      frame.setUndecorated(false);
      if (normalBounds != null) frame.setBounds(normalBounds);
      frame.setVisible(true);
    } else {
      normalBounds = frame.getBounds();
      frame.setUndecorated(true);
      frame.setVisible(true);
      gd.setFullScreenWindow(frame);
    }
    view.requestFocusInWindow();
    relayout();
  }

  static void relayout() {
    int w = Math.max(1, view.getWidth()), h = Math.max(1, view.getHeight());
    int[] l = Hd.chooseLogical(w, h, mapW, mapH);
    lw = l[0]; lh = l[1];
    Hd.scale = Math.max((float) w / lw, (float) h / lh);
    Hd.mutableFactor = Math.max(1, Hd.pickFactor(Hd.scale));
  }

  // ------------------------------------------------------------------ ve
  public static void requestRepaint(Canvas c) { dirty = true; }

  public static void serviceRepaints(Canvas c) {
    if (dirty && current == c) paintNow(c);
  }

  static void paintNow(Canvas c) {
    synchronized (PAINT) {
      dirty = false;
      lastPaint = System.currentTimeMillis();
      int w = view == null ? lw : Math.max(1, view.getWidth()), h = view == null ? lh : Math.max(1, view.getHeight());
      int[] m = Hd.clientMap();   // vao map khac / ra khoi game -> tinh lai zoom vua map
      if (m[0] != mapW || m[1] != mapH) {
        mapW = m[0]; mapH = m[1];
        if (view != null) relayout();
      }
      if (lw != lastLw || lh != lastLh) {
        lastLw = lw; lastLh = lh;
        try { c.fireSizeChanged(lw, lh); } catch (Throwable t) { t.printStackTrace(); }
      }
      if (back == null || back.getWidth() != w || back.getHeight() != h) back = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
      Graphics2D g2 = back.createGraphics();
      g2.setColor(Color.BLACK);
      g2.fillRect(0, 0, w, h);
      long t0 = System.nanoTime();
      try {
        c.hdPaint(new Graphics(g2, Hd.scale, lw, lh));
      } catch (Throwable t) {
        t.printStackTrace();
      } finally {
        g2.dispose();
        long dt = System.nanoTime() - t0;
        paintNs += dt;
        if (dt > paintMax) paintMax = dt;
        paintN++;
      }
      BufferedImage t = front; front = back; back = t;
      frames++;
      if (!firstShown) { firstShown = true; System.out.println("[HD] khung hinh dau tien sau " + (System.currentTimeMillis() - T0) + " ms"); }
      long now = System.currentTimeMillis();
      if (now - fpsT0 >= 2000) { fps = frames * 1000.0 / (now - fpsT0); frames = 0; fpsT0 = now; if (Boolean.getBoolean("lt.fps")) System.out.printf("[HD] %.1f khung/giay, %dx%d logic, he so %.2f%n", fps, lw, lh, Hd.scale); }
    }
    if (view != null) view.repaint();
  }

  /** Ghi khung hinh hien tai ra PNG (kiem tra). */
  public static void shot(Path p) throws IOException {
    BufferedImage c;
    synchronized (PAINT) {
      BufferedImage f = front;
      if (f == null) return;
      c = new BufferedImage(f.getWidth(), f.getHeight(), BufferedImage.TYPE_INT_RGB);
      c.getGraphics().drawImage(f, 0, 0, null);
    }
    javax.imageio.ImageIO.write(c, "png", p.toFile());
  }

  // ------------------------------------------------------------------ man hinh / form
  public static void setCurrent(Displayable d) {
    if (d == null) return;
    Displayable old = current;
    current = d;
    if (old instanceof Canvas && old != d) try { ((Canvas) old).hdHide(); } catch (Throwable t) { }
    if (d instanceof Canvas) {
      SwingUtilities.invokeLater(() -> { closeForm(); view.requestFocusInWindow(); });
      if (old != d) try { ((Canvas) d).hdShow(); } catch (Throwable t) { }
      dirty = true;
    } else {
      SwingUtilities.invokeLater(() -> showForm(d));
    }
  }

  public static void formChanged(Displayable d) {
    if (d == current && !(d instanceof Canvas)) SwingUtilities.invokeLater(() -> showForm(d));
  }

  public static void callSerially(Runnable r) { SERIAL.execute(r); }

  public static void exit() { System.exit(0); }

  static void closeForm() {
    if (formDlg != null) { formDlg.dispose(); formDlg = null; }
  }

  static void showForm(Displayable d) {
    if (current != d) return;
    closeForm();
    JDialog dlg = new JDialog(frame, d.getTitle() == null ? "" : d.getTitle(), false);
    JPanel p = new JPanel();
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    p.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
    java.awt.Font uf = new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 15);
    java.util.List<Item> items = new ArrayList<>();
    if (d instanceof Form) items.addAll(((Form) d).items);
    if (d instanceof TextBox) items.add(((TextBox) d).field);
    JComponent firstField = null;
    for (Item it : items) {
      if (it.getLabel() != null && !it.getLabel().isEmpty()) {
        JLabel l = new JLabel(it.getLabel()); l.setFont(uf); l.setAlignmentX(0); p.add(l);
      }
      if (it instanceof TextField) {
        TextField tf = (TextField) it;
        javax.swing.text.JTextComponent c = (tf.getConstraints() & TextField.PASSWORD) != 0 ? new JPasswordField(tf.getString(), 24) : new JTextField(tf.getString(), 24);
        c.setFont(uf.deriveFont(16f));
        c.setAlignmentX(0);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        tf.ui = c;
        if (c instanceof JTextField) ((JTextField) c).addActionListener(e -> fireDefault(d));
        p.add(c);
        if (firstField == null) firstField = c;
      } else if (it instanceof StringItem) {
        JLabel l = new JLabel("<html><div style='width:360px'>" + esc(((StringItem) it).getText()) + "</div></html>");
        l.setFont(uf); l.setAlignmentX(0); p.add(l);
      } else if (it instanceof ChoiceGroup) {
        ChoiceGroup cg = (ChoiceGroup) it;
        JComboBox<String> cb = new JComboBox<>(cg.opts.toArray(new String[0]));
        cb.setSelectedIndex(Math.max(0, Math.min(cg.sel, cg.opts.size() - 1)));
        cb.addActionListener(e -> cg.sel = cb.getSelectedIndex());
        cb.setAlignmentX(0); p.add(cb);
      }
      p.add(Box.createVerticalStrut(6));
    }
    JPanel btn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    java.util.List<Command> cmds = new ArrayList<>(d.commandList());
    cmds.sort(Comparator.comparingInt(Command::getPriority));
    for (Command c : cmds) {
      JButton b = new JButton(c.getLabel());
      b.setFont(uf);
      b.addActionListener(e -> fire(d, c));
      btn.add(b);
    }
    JPanel root = new JPanel(new BorderLayout());
    root.add(p, BorderLayout.CENTER);
    root.add(btn, BorderLayout.SOUTH);
    dlg.setContentPane(root);
    dlg.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    dlg.addWindowListener(new WindowAdapter() {
      public void windowClosing(WindowEvent e) {
        for (Command c : cmds) if (c.getCommandType() == Command.BACK || c.getCommandType() == Command.CANCEL || c.getCommandType() == Command.EXIT) { fire(d, c); return; }
      }
    });
    dlg.pack();
    dlg.setMinimumSize(new Dimension(420, dlg.getHeight()));
    dlg.setLocationRelativeTo(frame);
    formDlg = dlg;
    dlg.setVisible(true);
    if (firstField != null) firstField.requestFocusInWindow();
  }

  static void fireDefault(Displayable d) {
    for (Command c : d.commandList()) if (c.getCommandType() == Command.OK || c.getCommandType() == Command.SCREEN) { fire(d, c); return; }
  }

  static void fire(Displayable d, Command c) {
    // doc chu trong o nhap truoc khi dong hop
    if (d instanceof Form) for (Item it : ((Form) d).items) if (it instanceof TextField) ((TextField) it).getString();
    if (d instanceof TextBox) ((TextBox) d).field.getString();
    SERIAL.execute(() -> {
      try { d.fire(c); } catch (Throwable t) { t.printStackTrace(); }
    });
  }

  static String esc(String s) {
    return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>");
  }
}
