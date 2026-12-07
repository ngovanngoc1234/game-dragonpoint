package javax.microedition.lcdui;

public class TextBox extends Screen {
  public final TextField field;
  public TextBox(String t, String s, int m, int c) { title = t; field = new TextField(null, s, m, c); }
  public String getString() { return field.getString(); }
  public void setString(String s) { field.setString(s); }
  public int getMaxSize() { return field.getMaxSize(); }
  public int setMaxSize(int m) { return field.setMaxSize(m); }
  public void setConstraints(int c) { field.setConstraints(c); }
  public int getConstraints() { return field.getConstraints(); }
  public int size() { return field.size(); }
}
