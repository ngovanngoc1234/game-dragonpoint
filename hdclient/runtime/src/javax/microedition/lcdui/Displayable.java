package javax.microedition.lcdui;

import java.util.ArrayList;

public abstract class Displayable {
  final ArrayList<Command> commands = new ArrayList<>();
  CommandListener listener;
  String title;
  Ticker ticker;

  public void addCommand(Command c) { if (c != null && !commands.contains(c)) commands.add(c); lt.hd.Host.formChanged(this); }
  public void removeCommand(Command c) { commands.remove(c); lt.hd.Host.formChanged(this); }
  public void setCommandListener(CommandListener l) { listener = l; }
  public int getWidth() { return lt.hd.Host.logicalW(); }
  public int getHeight() { return lt.hd.Host.logicalH(); }
  public boolean isShown() { return lt.hd.Host.current() == this; }
  public void setTitle(String s) { title = s; lt.hd.Host.formChanged(this); }
  public String getTitle() { return title; }
  public void setTicker(Ticker t) { ticker = t; }
  public Ticker getTicker() { return ticker; }
  protected void sizeChanged(int w, int h) {}

  /** goi tu lop nen */
  public java.util.List<Command> commandList() { return commands; }
  public void fire(Command c) { if (listener != null) listener.commandAction(c, this); }
  public void fireSizeChanged(int w, int h) { sizeChanged(w, h); }
}
