package lt.gdx;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import java.util.HashMap;
import javax.microedition.lcdui.Font;

/** Phong ve (luong GL): BitmapFont FreeType tao dan theo co diem anh that, chu y huong xuong. */
public final class Fonts {
  private Fonts() {}

  private static final FreeTypeFontGenerator[] GEN = new FreeTypeFontGenerator[2];
  private static final HashMap<Integer, BitmapFont> CACHE = new HashMap<>();

  public static BitmapFont get(boolean bold, int devPx) {
    devPx = Math.max(6, Math.min(160, devPx));
    int key = (bold ? 1000 : 0) + devPx;
    BitmapFont f = CACHE.get(key);
    if (f != null) return f;
    int i = bold && Font.FILES[1] != null ? 1 : 0;
    if (GEN[i] == null) GEN[i] = new FreeTypeFontGenerator(Font.FILES[i]);
    FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
    p.size = devPx;
    p.flip = true;
    p.incremental = true;
    p.minFilter = Texture.TextureFilter.Linear;
    p.magFilter = Texture.TextureFilter.Linear;
    p.hinting = FreeTypeFontGenerator.Hinting.Slight;
    f = GEN[i].generateFont(p);
    f.setUseIntegerPositions(true);
    CACHE.put(key, f);
    return f;
  }
}
