package javax.microedition.lcdui;

public abstract class Item {
  public static final int LAYOUT_DEFAULT = 0;
  String label;
  public void setLabel(String s) { label = s; }
  public String getLabel() { return label; }
  public void setLayout(int l) {}
  public void addCommand(Command c) {}
  public void setItemCommandListener(ItemCommandListener l) {}
}
