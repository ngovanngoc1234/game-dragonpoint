package javax.microedition.lcdui;

public class Display {
  private static final Display D = new Display();
  public static Display getDisplay(javax.microedition.midlet.MIDlet m) { return D; }
  public Displayable getCurrent() { return lt.hd.Host.current(); }
  public void setCurrent(Displayable d) { lt.hd.Host.setCurrent(d); }
  public void setCurrent(Alert a, Displayable d) { lt.hd.Host.setCurrent(d); }
  public void setCurrentItem(Item i) { lt.hd.Host.startItem = i; }
  public boolean isColor() { return true; }
  public int numColors() { return 1 << 24; }
  public int numAlphaLevels() { return 256; }
  public void callSerially(Runnable r) { lt.hd.Host.callSerially(r); }
  public boolean vibrate(int d) { return true; }
  public boolean flashBacklight(int d) { return true; }
}
