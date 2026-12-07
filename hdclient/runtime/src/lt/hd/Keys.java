package lt.hd;

import java.awt.event.KeyEvent;

/** Phim may tinh -> ma phim MIDP (giong MicroEmulator: mui ten -1..-4, Enter -5, F1/F2 phim mem -6/-7). */
public final class Keys {
  private Keys() {}

  public static int fromVk(int vk, char ch) {
    switch (vk) {
      case KeyEvent.VK_UP: return -1;
      case KeyEvent.VK_DOWN: return -2;
      case KeyEvent.VK_LEFT: return -3;
      case KeyEvent.VK_RIGHT: return -4;
      case KeyEvent.VK_ENTER: return -5;
      case KeyEvent.VK_F1: return -6;
      case KeyEvent.VK_F2: case KeyEvent.VK_ESCAPE: return -7;
      case KeyEvent.VK_BACK_SPACE: case KeyEvent.VK_DELETE: return -8;
      case KeyEvent.VK_MULTIPLY: return 42;
      default: break;
    }
    if (vk >= KeyEvent.VK_0 && vk <= KeyEvent.VK_9) return '0' + (vk - KeyEvent.VK_0);
    if (vk >= KeyEvent.VK_NUMPAD0 && vk <= KeyEvent.VK_NUMPAD9) return '0' + (vk - KeyEvent.VK_NUMPAD0);
    if (vk >= KeyEvent.VK_A && vk <= KeyEvent.VK_Z) return 'a' + (vk - KeyEvent.VK_A);
    if (ch == '*') return 42;
    if (ch == '#') return 35;
    return 0;
  }

  static int from(KeyEvent e) {
    if (e.isShiftDown() && e.getKeyCode() == KeyEvent.VK_8) return 42;
    if (e.isShiftDown() && e.getKeyCode() == KeyEvent.VK_3) return 35;
    return fromVk(e.getKeyCode(), e.getKeyChar());
  }
}
