package lt.gdx.ios;

import com.badlogic.gdx.backends.iosrobovm.IOSApplication;
import com.badlogic.gdx.backends.iosrobovm.IOSApplicationConfiguration;
import java.io.File;
import lt.gdx.LtGame;
import org.robovm.apple.foundation.NSAutoreleasePool;
import org.robovm.apple.uikit.UIApplication;

/** Diem vao ban iOS: cung LtGame nhu Android, tai nguyen nam trong goi ung dung. */
public class IOSLauncher extends IOSApplication.Delegate {
  @Override
  protected IOSApplication createApplication() {
    IOSApplicationConfiguration c = new IOSApplicationConfiguration();
    c.orientationLandscape = true;
    c.orientationPortrait = false;
    c.useAccelerometer = false;
    c.useCompass = false;
    c.hideHomeIndicator = true;
    c.preventScreenDimming = true;
    LtGame.server = IosConfig.SERVER;
    lt.hd.Theme.defaultName = IosConfig.THEME;
    lt.hd.Joystick.enabled = true;   // phim di chuyen ao
    face.ModernHud.actionPad = true;  // nut danh + ky nang goc phai, thanh phim tat an/hien
    lt.hd.Hd.minW = 900;
    lt.hd.Hd.minH = 420;
    javax.microedition.lcdui.Font.setLargePx(16);
    // du lieu luu (tai khoan, cai dat): thu muc Documents rieng cua ung dung
    javax.microedition.rms.RecordStore.setDir(new File(System.getenv("HOME"), "Documents/rms"));
    return new IOSApplication(new LtGame(null, null, null), c);
  }

  public static void main(String[] argv) {
    NSAutoreleasePool pool = new NSAutoreleasePool();
    UIApplication.main(argv, null, IOSLauncher.class);
    pool.close();
  }
}
