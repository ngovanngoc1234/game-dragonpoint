package javax.microedition.lcdui;

import java.util.ArrayList;

public class ChoiceGroup extends Item implements Choice {
  public final ArrayList<String> opts = new ArrayList<>();
  public volatile int sel = 0;
  public ChoiceGroup(String l, int t) { label = l; }
  public ChoiceGroup(String l, int t, String[] s, Image[] i) { label = l; if (s != null) for (String x : s) opts.add(x); }
  public int size() { return opts.size(); }
  public String getString(int i) { return opts.get(i); }
  public Image getImage(int i) { return null; }
  public int append(String s, Image i) { opts.add(s); return opts.size() - 1; }
  public void insert(int e, String s, Image i) { opts.add(e, s); }
  public void delete(int e) { opts.remove(e); }
  public void deleteAll() { opts.clear(); }
  public void set(int e, String s, Image i) { opts.set(e, s); }
  public boolean isSelected(int e) { return e == sel; }
  public int getSelectedIndex() { return opts.isEmpty() ? -1 : sel; }
  public int getSelectedFlags(boolean[] a) { for (int k = 0; k < a.length; k++) a[k] = k == sel; return 1; }
  public void setSelectedIndex(int e, boolean s) { if (s) sel = e; }
  public void setSelectedFlags(boolean[] a) { for (int k = 0; k < a.length; k++) if (a[k]) sel = k; }
}
