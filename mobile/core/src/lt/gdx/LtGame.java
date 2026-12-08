package lt.gdx;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.util.Map;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import javax.microedition.lcdui.Font;
import lt.hd.Hd;
import lt.hd.Host;

/** Diem vao chung cho moi nen (desktop, Android). */
public class LtGame extends ApplicationAdapter {
  /** thu muc assets-hd, thu muc phong, jar game (manifest) */
  private FileHandle hdDir, fontDir;
  /** dia chi may chu dang nhap (IP:cong), null = theo manifest */
  public static String server;
  private final String gameJar;

  public LtGame(FileHandle hdDir, FileHandle fontDir, String gameJar) {
    this.hdDir = hdDir; this.fontDir = fontDir; this.gameJar = gameJar;
  }

  @Override
  public void create() {
    Gr.init();
    if (hdDir == null) hdDir = Gdx.files.internal("assets-hd");
    if (fontDir == null) fontDir = Gdx.files.internal("fonts");
    Gdx.input.setCatchKey(com.badlogic.gdx.Input.Keys.BACK, true);
    Font.setFontFiles(fontDir.child("BeVietnamPro-Regular.ttf"), fontDir.child("BeVietnamPro-Bold.ttf"));
    if (gameJar != null) {
      try (JarFile jf = new JarFile(gameJar)) {
        Manifest mf = jf.getManifest();
        for (Map.Entry<Object, Object> e : mf.getMainAttributes().entrySet()) Host.PROPS.put(e.getKey().toString(), e.getValue().toString());
      } catch (Exception e) {
        System.err.println("[GDX] khong doc duoc manifest: " + e);
      }
    }
    else {
      try (java.io.InputStream in = Gdx.files.internal("MANIFEST.MF").read()) {
        for (Map.Entry<Object, Object> e : new Manifest(in).getMainAttributes().entrySet()) Host.PROPS.put(e.getKey().toString(), e.getValue().toString());
      } catch (Exception e) {
        System.err.println("[GDX] khong doc duoc MANIFEST.MF: " + e);
      }
    }
    if (server != null) Host.PROPS.put("EMU_LANDURL", server + "/xj_login/xj_login");
    Host.PROPS.put("LT-HD", "off");
    Host.PROPS.put("LT-Scale", "1");
    for (String k : System.getProperties().stringPropertyNames())
      if (k.startsWith("app.")) Host.PROPS.put(k.substring(4), System.getProperty(k));
    if (System.getProperty("microedition.platform") == null) System.setProperty("microedition.platform", "MicroEmulator-HD");
    if (System.getProperty("microedition.locale") == null) System.setProperty("microedition.locale", "vi-VN");
    Hd.load(hdDir);
    Host.resize(Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
    Gdx.input.setInputProcessor(Host.INPUT);
    String cls = Host.PROPS.getProperty("MIDlet-1", "Long Tinh,/icon.png,game.CMidlet").split(",")[2].trim();
    Host.startMidlet(cls);
  }

  @Override
  public void resize(int w, int h) {
    Host.drain();
    Host.resize(Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
  }

  @Override
  public void pause() {
    Host.pause();
  }

  @Override
  public void resume() {
    Host.resume();
  }

  @Override
  public void render() {
    Host.drain();
    Host.present();
  }
}
