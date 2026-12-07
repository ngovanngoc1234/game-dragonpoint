package javax.microedition.lcdui;

import java.awt.font.FontRenderContext;
import java.util.HashMap;

/** Phong MIDP = phong vector (Be Vietnam Pro), kich thuoc theo don vi logic; ve len Graphics co phong to nen luon net. */
public class Font {
  public static final int STYLE_PLAIN = 0, STYLE_BOLD = 1, STYLE_ITALIC = 2, STYLE_UNDERLINED = 4;
  public static final int SIZE_SMALL = 8, SIZE_MEDIUM = 0, SIZE_LARGE = 16;
  public static final int FACE_SYSTEM = 0, FACE_MONOSPACE = 32, FACE_PROPORTIONAL = 64;
  public static final int FONT_STATIC_TEXT = 0, FONT_INPUT_TEXT = 1;

  static java.awt.Font baseRegular, baseBold;
  /** co chu (don vi logic) cho SMALL / MEDIUM / LARGE */
  public static int PX_SMALL = 12, PX_MEDIUM = 14, PX_LARGE = 16;
  private static final FontRenderContext FRC = new FontRenderContext(null, true, true);
  private static final HashMap<Integer, Font> CACHE = new HashMap<>();

  final java.awt.Font awt;
  final int face, style, size;
  final int ascent, descent, height;

  public static void setBaseFonts(java.awt.Font regular, java.awt.Font bold) {
    baseRegular = regular;
    baseBold = bold;
    synchronized (CACHE) { CACHE.clear(); }
  }

  private Font(int face, int style, int size) {
    this.face = face; this.style = style; this.size = size;
    int px = size == SIZE_SMALL ? PX_SMALL : size == SIZE_LARGE ? PX_LARGE : PX_MEDIUM;
    java.awt.Font b = (style & STYLE_BOLD) != 0 ? baseBold : baseRegular;
    if (b == null) b = new java.awt.Font(java.awt.Font.SANS_SERIF, (style & STYLE_BOLD) != 0 ? java.awt.Font.BOLD : java.awt.Font.PLAIN, px);
    awt = b.deriveFont((float) px);
    java.awt.font.LineMetrics lm = awt.getLineMetrics("ĐÁỆgjy", FRC);
    ascent = (int) Math.ceil(lm.getAscent());
    descent = (int) Math.ceil(lm.getDescent());
    height = ascent + descent;
  }

  public static Font getDefaultFont() {
    return getFont(FACE_SYSTEM, STYLE_PLAIN, SIZE_MEDIUM);
  }

  public static Font getFont(int face, int style, int size) {
    int key = face * 1000 + (style & 3) * 100 + size;
    synchronized (CACHE) {
      Font f = CACHE.get(key);
      if (f == null) CACHE.put(key, f = new Font(face, style & 3, size));
      return f;
    }
  }

  public static Font getFont(int spec) {
    return getDefaultFont();
  }

  public int getStyle() { return style; }
  public int getSize() { return size; }
  public int getFace() { return face; }
  public boolean isPlain() { return style == 0; }
  public boolean isBold() { return (style & STYLE_BOLD) != 0; }
  public boolean isItalic() { return (style & STYLE_ITALIC) != 0; }
  public boolean isUnderlined() { return (style & STYLE_UNDERLINED) != 0; }
  public int getHeight() { return height; }
  public int getBaselinePosition() { return ascent; }
  int getDescent() { return descent; }

  public int charWidth(char c) {
    return stringWidth(String.valueOf(c));
  }

  public int charsWidth(char[] c, int o, int l) {
    return stringWidth(new String(c, o, l));
  }

  public int stringWidth(String s) {
    if (s == null || s.isEmpty()) return 0;
    return (int) Math.ceil(awt.getStringBounds(s, FRC).getWidth());
  }

  public int substringWidth(String s, int o, int l) {
    return stringWidth(s.substring(o, o + l));
  }
}
