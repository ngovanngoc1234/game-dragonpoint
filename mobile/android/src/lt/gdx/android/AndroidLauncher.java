package lt.gdx.android;

import android.os.Bundle;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import lt.gdx.LtGame;

public class AndroidLauncher extends AndroidApplication {
  @Override
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    AndroidApplicationConfiguration c = new AndroidApplicationConfiguration();
    c.useImmersiveMode = true;
    c.useAccelerometer = false;
    c.useCompass = false;
    LtGame.server = BuildConfig.SERVER;
    base.Macro.APK_VERSION = BuildConfig.VERSION_NAME;  // hien "Phien ban: 1.1" o man dang nhap
    lt.hd.Theme.defaultName = BuildConfig.THEME;
    lt.hd.Joystick.enabled = true;   // phim di chuyen ao
    face.ModernHud.actionPad = true;  // nut danh + ky nang goc phai, thanh phim tat an/hien
    lt.hd.Hd.minW = BuildConfig.UI_W;
    lt.hd.Hd.minH = BuildConfig.UI_H;
    javax.microedition.lcdui.Font.setLargePx(BuildConfig.FONT_PX);
    javax.microedition.rms.RecordStore.setDir(new java.io.File(getFilesDir(), "rms"));
    initialize(new LtGame(null, null, null), c);
  }
}
