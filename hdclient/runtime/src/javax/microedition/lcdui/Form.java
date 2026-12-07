package javax.microedition.lcdui;

import java.util.ArrayList;

public class Form extends Screen {
  public final ArrayList<Item> items = new ArrayList<>();
  public Form(String t) { title = t; }
  public Form(String t, Item[] i) { title = t; if (i != null) for (Item x : i) items.add(x); }
  public int append(Item i) { items.add(i); lt.hd.Host.formChanged(this); return items.size() - 1; }
  public int append(String s) { return append(new StringItem(null, s)); }
  public int append(Image i) { return append(new StringItem(null, "")); }
  public void delete(int i) { items.remove(i); lt.hd.Host.formChanged(this); }
  public void deleteAll() { items.clear(); lt.hd.Host.formChanged(this); }
  public int size() { return items.size(); }
  public Item get(int i) { return items.get(i); }
  public void set(int i, Item it) { items.set(i, it); lt.hd.Host.formChanged(this); }
  public void insert(int n, Item i) { items.add(n, i); lt.hd.Host.formChanged(this); }
  public void setItemStateListener(ItemStateListener l) {}
}
