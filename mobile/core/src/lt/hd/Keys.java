package lt.hd;

import com.badlogic.gdx.Input;

/** Phim (libGDX) -> ma phim MIDP (mui ten -1..-4, Enter -5, F1/F2 phim mem -6/-7). */
public final class Keys {
  private Keys() {}

  public static int from(int k, boolean shift) {
    switch (k) {
      case Input.Keys.UP: return -1;
      case Input.Keys.DOWN: return -2;
      case Input.Keys.LEFT: return -3;
      case Input.Keys.RIGHT: return -4;
      case Input.Keys.ENTER: case Input.Keys.NUMPAD_ENTER: return -5;
      case Input.Keys.F1: return -6;
      case Input.Keys.F2: case Input.Keys.ESCAPE: case Input.Keys.BACK: return -7;
      case Input.Keys.BACKSPACE: case Input.Keys.FORWARD_DEL: return -8;
      case Input.Keys.STAR: case Input.Keys.NUMPAD_MULTIPLY: return 42;
      case Input.Keys.POUND: return 35;
      default: break;
    }
    if (shift && k == Input.Keys.NUM_8) return 42;
    if (shift && k == Input.Keys.NUM_3) return 35;
    if (k >= Input.Keys.NUM_0 && k <= Input.Keys.NUM_9) return '0' + (k - Input.Keys.NUM_0);
    if (k >= Input.Keys.NUMPAD_0 && k <= Input.Keys.NUMPAD_9) return '0' + (k - Input.Keys.NUMPAD_0);
    if (k >= Input.Keys.A && k <= Input.Keys.Z) return 'a' + (k - Input.Keys.A);
    return 0;
  }
}
