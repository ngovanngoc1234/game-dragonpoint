import lt.hd.Hd;

/** Zoom vua ban do (lt.hd.Hd.chooseLogical). Chay: java -cp build/runtime;build/client;build/test FitTest */
public class FitTest {
  static int pass, fail;

  static void check(String name, boolean ok, int[] l) {
    if (ok) pass++; else { fail++; System.out.println("FAIL " + name + ": " + l[0] + "x" + l[1]); }
  }

  public static void main(String[] a) {
    int[] l = Hd.chooseLogical(1280, 720, 640, 640);           // map 40x40 o
    check("smallMapFits", l[0] <= 640 && l[1] <= 640 && l[0] >= 600, l);
    check("keepsAspect", Math.abs(l[0] * 720 - l[1] * 1280) <= 1280, l);
    l = Hd.chooseLogical(1280, 720, 1920, 1600);               // map lon: nhu cu
    check("bigMapWide", l[0] == 1000 && l[1] == 562, l);
    l = Hd.chooseLogical(1280, 720, 0, 0);                     // ngoai game / chua biet map
    check("noMap", l[0] == 1000 && l[1] == 562, l);
    l = Hd.chooseLogical(1280, 720, 160, 160);                 // map rat nho: khong nho hon san
    check("tinyMapFloor", l[1] >= Hd.MIN_FIT_H, l);
    l = Hd.chooseLogical(1280, 720, 1920, 400);                // map det: theo chieu cao
    check("flatMap", l[1] <= 400, l);
    System.out.println((fail == 0 ? "OK " : "LOI ") + pass + "/" + (pass + fail));
    System.exit(fail == 0 ? 0 : 1);
  }
}
