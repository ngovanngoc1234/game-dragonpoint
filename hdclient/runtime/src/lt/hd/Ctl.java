package lt.hd;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.Item;
import javax.microedition.lcdui.TextBox;
import javax.microedition.lcdui.TextField;
import javax.swing.SwingUtilities;

/**
 * Dieu khien kiem thu qua tep (-Dlt.ctl=duong_dan): moi lenh mot dong, tep bi xoa sau khi doc.
 * shot P | key MA | tap X Y | form a|b|c | cmd NHAN | size W H | wait MS | fps
 */
final class Ctl {
  private Ctl() {}

  static void start(String file) {
    Path p = Paths.get(file);
    Thread t = new Thread(() -> {
      while (true) {
        try {
          Thread.sleep(150);
          if (!Files.exists(p)) continue;
          List<String> lines = Files.readAllLines(p, StandardCharsets.UTF_8);
          Files.delete(p);
          for (String l : lines) run(l.trim());
        } catch (Throwable e) {
          System.out.println("[CTL] loi: " + e);
        }
      }
    }, "ctl");
    t.setDaemon(true);
    t.start();
  }

  static void run(String l) throws Exception {
    if (l.isEmpty()) return;
    String[] a = l.split(" ", 2);
    String arg = a.length > 1 ? a[1] : "";
    Displayable d = Host.current();
    switch (a[0]) {
      case "shot": Host.shot(Paths.get(arg)); break;
      case "wait": Thread.sleep(Long.parseLong(arg)); break;
      case "key": {
        int k = Integer.parseInt(arg);
        if (d instanceof Canvas) { ((Canvas) d).hdKeyPressed(k); Thread.sleep(60); ((Canvas) d).hdKeyReleased(k); }
        break;
      }
      case "tap": {
        String[] xy = arg.split(" ");
        int x = Integer.parseInt(xy[0]), y = Integer.parseInt(xy[1]);
        Host.pointerDown(x, y); Thread.sleep(60); Host.pointerUp(x, y);
        break;
      }
      case "form": {
        String[] v = arg.split("\\|", -1);
        java.util.List<Item> items = new java.util.ArrayList<>();
        if (d instanceof Form) items.addAll(((Form) d).items);
        if (d instanceof TextBox) items.add(((TextBox) d).field);
        int i = 0;
        for (Item it : items) {
          if (!(it instanceof TextField) || i >= v.length) continue;
          TextField tf = (TextField) it;
          String s = v[i++];
          SwingUtilities.invokeAndWait(() -> { if (tf.ui != null) tf.ui.setText(s); });
          tf.setString(s);
        }
        Thread.sleep(100);
        SwingUtilities.invokeAndWait(() -> Host.fireDefault(d));
        break;
      }
      case "cmd": {
        for (Command c : d.commandList()) if (c.getLabel().equalsIgnoreCase(arg)) { Displayable dd = d; SwingUtilities.invokeAndWait(() -> Host.fire(dd, c)); break; }
        break;
      }
      case "size": {
        String[] wh = arg.split(" ");
        SwingUtilities.invokeAndWait(() -> Host.resizeView(Integer.parseInt(wh[0]), Integer.parseInt(wh[1])));
        break;
      }
      case "full": SwingUtilities.invokeAndWait(Host::toggleFull); break;
      case "trace": {
        java.io.PrintStream ps = new java.io.PrintStream(new java.io.FileOutputStream(arg), true, "UTF-8");
        javax.microedition.lcdui.Graphics.trace = ps;
        Thread.sleep(120);
        javax.microedition.lcdui.Graphics.trace = null;
        ps.close();
        break;
      }
      case "info": {
        StringBuilder sb = new StringBuilder("[CTL] t=" + (System.currentTimeMillis() - Host.T0) + "ms man hinh=" + (d == null ? "null" : d.getClass().getName()) + " logic=" + Host.logicalW() + "x" + Host.logicalH() + " fps=" + String.format("%.1f", Host.fps()) + " paint=" + Host.paintStat() + " " + Hd.loadStat() + " img=" + javax.microedition.lcdui.Graphics.nImg + " reg=" + javax.microedition.lcdui.Graphics.nReg + " fill=" + javax.microedition.lcdui.Graphics.nFill);
        if (d != null) for (Command c : d.commandList()) sb.append(" cmd[").append(c.getLabel()).append("]");
        System.out.println(sb);
        break;
      }
      default: System.out.println("[CTL] lenh la: " + l);
    }
  }
}
