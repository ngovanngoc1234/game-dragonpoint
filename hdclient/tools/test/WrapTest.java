import base.Macro;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import javax.microedition.lcdui.Font;
import means.AnalysisWordContent;
import means.ChatContent;

/** Thu bo chia dong chu mau (means.AnalysisWordContent). Chay: java -cp build/runtime;build/client;tools/test WrapTest */
public class WrapTest {
  static int pass, fail;

  static void check(String name, boolean ok, String info) {
    if (ok) pass++; else { fail++; System.out.println("FAIL " + name + ": " + info); }
  }

  @SuppressWarnings("unchecked")
  static Vector<ChatContent> items(AnalysisWordContent a) throws Exception {
    Field f = AnalysisWordContent.class.getDeclaredField("_vector");
    f.setAccessible(true);
    return (Vector<ChatContent>) f.get(a);
  }

  /** Cac dong (noi cac doan cung dong). */
  static List<String> lines(AnalysisWordContent a) throws Exception {
    List<String> out = new ArrayList<>();
    StringBuilder cur = new StringBuilder();
    Vector<ChatContent> v = items(a);
    for (int i = 0; i < v.size(); i++) {
      ChatContent c = v.get(i);
      if (i > 0 && c.mY == 1) { out.add(cur.toString()); cur.setLength(0); }
      cur.append(c.character == null ? "" : c.character);
    }
    out.add(cur.toString());
    return out;
  }

  static String plain(String s) {
    return s.replaceAll("#S\\d?", "").replace("#E", "").replace("\n", "");
  }

  static String squash(String s) { return s.replace(" ", ""); }

  static AnalysisWordContent run(String s, int w, boolean v1) {
    AnalysisWordContent a = new AnalysisWordContent();
    if (v1) a.analysisChatContent1(s, 0, w); else a.analysisChatContent(s, 0, w);
    return a;
  }

  public static void main(String[] args) throws Exception {
    Macro.font = Font.getFont(0, 0, 8);
    String vn = "Thiếu hiệp ngươi rốt cuộc đã đến, ta đã xin đợi đã lâu. Nhìn thiếu hiệp ngươi dung quang đầy mặt, hăng hái, vừa vặn bên trên nhưng không có có thể cùng ngươi xứng đôi trang bị, bây giờ nói không đi qua.";
    String quest = "Vì cho mới tới hiệp khách nhóm chế tạo binh khí, ánh trăng Vân Tiên Hoa Giới\n#S2Thợ rèn#E Mấy ngày nay dị thường vất vả, ngươi đi xem một chút có gì có thể giúp được hắn a.\n#S3Dùng hướng dẫn ấn chế#E hành tẩu, dùng # Khóa hoán đổi bên người mục tiêu, theo bên trong khóa cùng tuyển định mục tiêu đối thoại.";
    for (boolean v1 : new boolean[] { false, true }) {
      String tag = v1 ? "[1] " : "[0] ";
      for (String s : new String[] { vn, quest }) {
        for (int w : new int[] { 120, 300, 700 }) {
          AnalysisWordContent a = run(s, w, v1);
          List<String> ls = lines(a);
          // khong cat giua tu: moi dong (tru dong cuoi cua doan) ket thuc bang khoang trang hoac dau dong ke la khoang trang
          boolean ok = true; String bad = "";
          for (int i = 0; i + 1 < ls.size(); i++) {
            String l = ls.get(i), n = ls.get(i + 1);
            if (l.isEmpty() || n.isEmpty()) continue;
            char e = l.charAt(l.length() - 1), b = n.charAt(0);
            if (Character.isLetterOrDigit(e) && Character.isLetterOrDigit(b)) {
              // co the la ranh gioi \n that trong chuoi goc
              if (!s.contains(l.trim() + "\n") && !s.contains(l.trim() + "#E\n")) { ok = false; bad = "|" + l + "| -> |" + n + "|"; break; }
            }
          }
          check(tag + "noSplitInsideWord w=" + w, ok, bad);
          String got = squash(String.join("", ls)), want = squash(plain(s));
          check(tag + "noLossNoDup w=" + w, got.equals(want), "\n got=" + got + "\nwant=" + want);
          boolean fits = true; String over = "";
          for (String l : ls) {
            String t = l.replaceAll("\\s+$", "");
            if (Macro.font.stringWidth(t) > w && t.indexOf(' ') >= 0) { fits = false; over = t; break; }
          }
          check(tag + "fitsWidth w=" + w, fits, over);
        }
      }
      // tu dai hon dong
      String lw = "x".repeat(80);
      AnalysisWordContent a = run("ab " + lw + " cd", 100, v1);
      check(tag + "longWord", squash(String.join("", lines(a))).equals("ab" + lw + "cd"), String.join("|", lines(a)));
      // dong trong
      a = run("a\n\nb", 300, v1);
      List<String> ls = lines(a);
      check(tag + "newlines", ls.size() == 3 && ls.get(1).trim().isEmpty(), ls.toString());
      // #S o cuoi
      try { run("abc #S", 300, v1); check(tag + "trailingS", true, ""); } catch (Throwable t) { check(tag + "trailingS", false, t.toString()); }
      try { run("", 300, v1); check(tag + "empty", true, ""); } catch (Throwable t) { check(tag + "empty", false, t.toString()); }
    }
    // doan mau o ban 1: mo dong moi, chu sau noi cung dong
    List<String> ls = lines(run("x #S3Món#E y", 600, true));
    check("colorNewLine1", ls.size() == 2 && ls.get(0).trim().equals("x") && ls.get(1).trim().startsWith("Món") && ls.get(1).contains("y"), ls.toString());
    ls = lines(run("x #S3Món#E y", 600, false));
    check("colorInline0", ls.size() == 1, ls.toString());
    System.out.println((fail == 0 ? "OK " : "LOI ") + pass + "/" + (pass + fail));
    System.exit(fail == 0 ? 0 : 1);
  }
}
