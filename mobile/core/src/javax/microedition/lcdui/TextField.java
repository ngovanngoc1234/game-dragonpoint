package javax.microedition.lcdui;

public class TextField extends Item {
  public static final int ANY = 0, EMAILADDR = 1, NUMERIC = 2, PHONENUMBER = 3, URL = 4, DECIMAL = 5, CONSTRAINT_MASK = 65535;
  public static final int PASSWORD = 65536, UNEDITABLE = 131072, SENSITIVE = 262144, NON_PREDICTIVE = 524288, INITIAL_CAPS_WORD = 1048576, INITIAL_CAPS_SENTENCE = 2097152;
  volatile String text; int max, cons;
  public TextField(String l, String t, int m, int c) { label = l; text = t == null ? "" : t; max = m; cons = c; }
  public String getString() { return text == null ? "" : text; }
  public void setString(String s) { text = s == null ? "" : s; }
  public int size() { return getString().length(); }
  public int getMaxSize() { return max; }
  public int setMaxSize(int m) { max = m; return m; }
  public void setConstraints(int c) { cons = c; }
  public int getConstraints() { return cons; }
  public void insert(String s, int p) { String t = getString(); p = Math.max(0, Math.min(p, t.length())); setString(t.substring(0, p) + s + t.substring(p)); }
  public void delete(int o, int l) { String t = getString(); setString(t.substring(0, o) + t.substring(o + l)); }
  public int getCaretPosition() { return getString().length(); }
  public void setInitialInputMode(String m) {}
}
