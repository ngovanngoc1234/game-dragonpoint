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
    javax.microedition.rms.RecordStore.setDir(getFilesDir().toPath().resolve("rms"));
    initialize(new LtGame(null, null, null), c);
  }
}
