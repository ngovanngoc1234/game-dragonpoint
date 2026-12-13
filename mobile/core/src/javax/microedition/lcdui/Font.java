package javax.microedition.lcdui;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.freetype.FreeType;
import java.util.HashMap;

/**
 * Phong MIDP = phong vector (Be Vietnam Pro), kich thuoc theo don vi logic.
 * Do chu bang FreeType truc tiep (khong can GL, goi duoc o luong game); ve chu do lt.gdx.Fonts lam o luong GL.
 */
public class Font {
  public static final int STYLE_PLAIN = 0, STYLE_BOLD = 1, STYLE_ITALIC = 2, STYLE_UNDERLINED = 4;
  public static final int SIZE_SMALL = 8, SIZE_MEDIUM = 0, SIZE_LARGE = 16;
  public static final int FACE_SYSTEM = 0, FACE_MONOSPACE = 32, FACE_PROPORTIONAL = 64;
  public static final int FONT_STATIC_TEXT = 0, FONT_INPUT_TEXT = 1;

  /** co chu (don vi logic) cho co LON; vua/nho = -2/-4. Desktop 16; APK/iOS dat to hon (-PfontPx). -Dlt.fontpx de thu. */
  public static int PX_LARGE = Integer.getInteger("lt.fontpx", 16), PX_MEDIUM = PX_LARGE - 2, PX_SMALL = PX_LARGE - 4;

  /** Dat co chu truoc khi game tao phong (goi o launcher). */
  public static void setLargePx(int px) {
    PX_LARGE = px; PX_MEDIUM = px - 2; PX_SMALL = px - 4;
    synchronized (CACHE) { CACHE.clear(); }
  }
  /** tep phong: [0] thuong, [1] dam */
  public static FileHandle[] FILES = new FileHandle[2];
  private static final HashMap<Integer, Font> CACHE = new HashMap<>();

  // do chu: mat FreeType o co M diem anh, chia ti le
  private static final int M = 64;
  private static FreeType.Library lib;
  private static final FreeType.Face[] FACE = new FreeType.Face[2];
  private static final HashMap<Integer, Integer> ADV = new HashMap<>();

  public final int px;
  public final boolean bold;
  final int face, style, size;
  final int ascent, descent, height;

  public static void setFontFiles(FileHandle regular, FileHandle boldF) {
    FILES[0] = regular;
    FILES[1] = boldF;
    synchronized (CACHE) { CACHE.clear(); }
  }

  private static synchronized FreeType.Face face(boolean b) {
    int i = b ? 1 : 0;
    if (FACE[i] == null) {
      if (lib == null) lib = FreeType.initFreeType();
      FileHandle f = FILES[i] != null ? FILES[i] : FILES[0];
      byte[] d = f.readBytes();
      java.nio.ByteBuffer buf = com.badlogic.gdx.utils.BufferUtils.newUnsafeByteBuffer(d.length);
      buf.put(d);
      buf.position(0);
      FACE[i] = lib.newMemoryFace(buf, 0);
      FACE[i].setPixelSizes(0, M);
    }
    return FACE[i];
  }

  private Font(int face, int style, int size) {
    this.face = face; this.style = style; this.size = size;
    px = size == SIZE_SMALL ? PX_SMALL : size == SIZE_LARGE ? PX_LARGE : PX_MEDIUM;
    bold = (style & STYLE_BOLD) != 0;
    synchronized (Font.class) {
      FreeType.SizeMetrics m = face(bold).getSize().getMetrics();
      ascent = (int) Math.ceil(FreeType.toInt(m.getAscender()) * (double) px / M);
      descent = (int) Math.ceil(-FreeType.toInt(m.getDescender()) * (double) px / M);
    }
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

  public static Font getFont(int spec) { return getDefaultFont(); }

  public int getStyle() { return style; }
  public int getSize() { return size; }
  public int getFace() { return face; }
  public boolean isPlain() { return style == 0; }
  public boolean isBold() { return bold; }
  public boolean isItalic() { return (style & STYLE_ITALIC) != 0; }
  public boolean isUnderlined() { return (style & STYLE_UNDERLINED) != 0; }
  public int getHeight() { return height; }
  public int getBaselinePosition() { return ascent; }
  int getDescent() { return descent; }

  public int charWidth(char c) { return stringWidth(String.valueOf(c)); }
  public int charsWidth(char[] c, int o, int l) { return stringWidth(new String(c, o, l)); }
  public int substringWidth(String s, int o, int l) { return stringWidth(s.substring(o, o + l)); }

  /**
   * Dau cau toan khoang (tieng Trung con sot trong game/server: 【Thế Giới】Tên：...) khong co trong phong
   * Be Vietnam Pro nen bi mat. Doi sang dau ASCII tuong ung, giu nguyen do dai chuoi (chi so substring khong doi).
   */
  public static String ascii(String s) {
    if (s == null) return null;
    // chu tieng Viet dang tach dau (NFD: "Đo" + dau nang rieng) -> ghep lai thanh ky tu co san dau (NFC),
    // neu khong phong ve dau thanh ky tu rieng lech sang phai ("Cấp Độ" thanh "Câp Đô.")
    for (int i = 0; i < s.length(); i++) {
      char a = s.charAt(i);
      if (a >= 0x0300 && a <= 0x036F) { s = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFC); break; }
    }
    char[] c = null;
    for (int i = 0; i < s.length(); i++) {
      char a = s.charAt(i), b = asciiChar(a);
      if (b != a) { if (c == null) c = s.toCharArray(); c[i] = b; }
    }
    return c == null ? s : new String(c);
  }

  static char asciiChar(char a) {
    switch (a) {
      case '【': case '〔': case '「': case '『': return '[';  // 【 〔 「 『
      case '】': case '〕': case '」': case '』': return ']';  // 】 〕 」 』
      case '、': return ',';  // 、
      case '。': return '.';  // 。
      case '　': return ' ';
      case '“': case '”': return '"';
      default:
        // FF01..FF5E: ky tu ASCII ban toan khoang (：，！？（）...)
        return a >= '！' && a <= '～' ? (char) (a - 0xFEE0) : a;
    }
  }

  public int stringWidth(String s) {
    if (s == null || s.isEmpty()) return 0;
    s = ascii(s);
    long sum = 0;
    synchronized (Font.class) {
      for (int i = 0; i < s.length(); i++) sum += adv(s.charAt(i));
    }
    return (int) Math.ceil(sum / 64.0 * px / M);
  }

  /** be ngang ky tu (26.6) o co M */
  private int adv(char c) {
    int key = (bold ? 0x10000 : 0) | c;
    Integer a = ADV.get(key);
    if (a == null) {
      FreeType.Face f = face(bold);
      a = f.loadChar(c, FreeType.FT_LOAD_DEFAULT) ? f.getGlyph().getAdvanceX() : 0;
      ADV.put(key, a);
    }
    return a;
  }
}
