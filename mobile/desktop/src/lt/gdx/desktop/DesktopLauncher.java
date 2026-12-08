package lt.gdx.desktop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3FileHandle;
import com.badlogic.gdx.Files;
import lt.gdx.LtGame;

public class DesktopLauncher {
  public static void main(String[] a) {
    String root = System.getProperty("lt.root", "../hdclient");
    String jar = System.getProperty("lt.jar", "../client/LongTinh_DangNhap.jar");
    if (Boolean.getBoolean("lt.joy")) face.ModernHud.actionPad = true;   // thu giao dien dien thoai tren may tinh
    Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration();
    c.setTitle("Long Tinh");
    c.setWindowedMode(Integer.getInteger("lt.w", 1280), Integer.getInteger("lt.h", 720));
    c.setForegroundFPS(60);
    c.useVsync(true);
    FileHandle hd = new Lwjgl3FileHandle(new java.io.File(root, "assets-hd").getAbsolutePath(), Files.FileType.Absolute);
    FileHandle fonts = new Lwjgl3FileHandle(new java.io.File(root, "runtime/fonts").getAbsolutePath(), Files.FileType.Absolute);
    new Lwjgl3Application(new LtGame(hd, fonts, jar), c);
  }
}
