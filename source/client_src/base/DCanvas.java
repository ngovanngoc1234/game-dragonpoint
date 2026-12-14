package base;

import common.Common;
import common.DrawCarmck;
import common.DrawBase;
import common.GridTable;
import common.IDefines;
import common.IResConfig;
import common.LayoutStyle;
import common.Pram;
import common.ScrollText;
import face.MenuUI;
import face.GameUI;
import face.UIbase;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import means.DebugFrame;
import means.ImageManager;
import means.QSprite;
import means.StringManager;
import model.IRoleDefine;
import model.Map;
import model.ORPlayer;

public class DCanvas extends Canvas implements Runnable {

  private static DCanvas dcanvas;
  public long startTime;
  public long costTime;
  public long timePerFrame;
  public long timePerFrameLast;
  public static boolean isCanvas = true;
  public static long frameCount;
  public static long frameCountMove;
  private final long SLEEPTIME = 100L;
  public UIbase UGameMain;
  public UIbase UMenu;
  public UIbase UDialog;
  public UIbase ULoading;
  public UIbase USystemMenu;
  public UIbase UHandle;
  public UIbase UCue;
  public boolean blnIsRun;
  public static Graphics gameG;
  private int keyDownState;
  private int keyReleaseState;
  private int keyHoldState;
  public int curKeyReleaseState;
  private int curKeyHoldState;
  private int curKeyDownState;
  private boolean blnDisableKey;
  private boolean curKeyDelete;
  private Hashtable htTimeKeyHoldStart = new Hashtable(1);
  public int GAME_KEY_UP = -1;
  public int GAME_KEY_LEFT = -3;
  public int GAME_KEY_DOWN = -2;
  public int GAME_KEY_RIGHT = -4;
  public int GAME_KEY_OK = -5;
  public int GAME_KEY_SOFT_LEFT = -6;
  public int GAME_KEY_SOFT_RIGHT = -7;
  public int GAME_KEY_C = -8;
  private final int GAME_KEY_POUND = 35;
  private final int GAME_KEY_STAR = 42;
  private final int GAME_KEY_NUM0 = 48;
  private final int GAME_KEY_NUM1 = 49;
  private final int GAME_KEY_NUM2 = 50;
  private final int GAME_KEY_NUM3 = 51;
  private final int GAME_KEY_NUM4 = 52;
  private final int GAME_KEY_NUM5 = 53;
  private final int GAME_KEY_NUM6 = 54;
  private final int GAME_KEY_NUM7 = 55;
  private final int GAME_KEY_NUM8 = 56;
  private final int GAME_KEY_NUM9 = 57;
  private final int KEY_MAP_LENGTH = 12;
  public int[] KEY_MAP = new int[] {
    GAME_KEY_NUM0,
    GAME_KEY_NUM1,
    GAME_KEY_NUM2,
    GAME_KEY_NUM3,
    GAME_KEY_NUM4,
    GAME_KEY_NUM5,
    GAME_KEY_NUM6,
    GAME_KEY_NUM7,
    GAME_KEY_NUM8,
    GAME_KEY_NUM9,
    GAME_KEY_STAR,
    GAME_KEY_POUND
  };
  public static int[] KEY_MAP_E71 = new int[] {
    109,
    114,
    116,
    121,
    102,
    103,
    104,
    118,
    98,
    110,
    117,
    106
  };
  public static int[] KEY_MAP_E62 = new int[] {
    109,
    114,
    116,
    122,
    102,
    103,
    104,
    118,
    98,
    110,
    117,
    106
  };
  public byte buttonLeftFlash;
  public byte buttonRightFlash;
  private boolean blnIsFullScreen;
  public Vector vInformation;
  private long intTimeS;
  public int[] intMoveKey;
  public byte[] bytDrawKeyIndex;
  private int PressedX = -1;
  private int PressedY = -1;
  private int HoldX = -1;
  private int HoldY = -1;
  private int ReleasedX = -1;
  private int ReleasedY = -1;
  public int CurPressedX = -1;
  public int CurPressedY = -1;
  public int CurHoldX = -1;
  public int CurHoldY = -1;
  private int CurReleasedX = -1;
  private int CurReleasedY = -1;
  public boolean blnPointerPressed;
  public boolean blnPointerReleased;
  public boolean blnIsTouch;
  public boolean blsTouchEvent;
  long currTime = 0L;
  private short shtFillRectX;
  private byte bytFillRectH;
  private short shtFillRectStep;
  public byte bytFillRectType;
  private short shtSystemChatMove;
  private String[] strsSystemChat;
  public boolean blnIsShowNetLoad;
  public short shtShowLoadX;
  public short shtShowLoadY;
  private QSprite spTortoise = null;
  private int Tortoiseframe = -1;
  private int TortoiseIndex = 0;
  private int spTortoise_height = 28;
  int _bottonX_L;
  int _bottonY;
  int _bottonX_R;
  public boolean blnSpoolr;
  public short shtSpoolrX;
  public short shtSpoolrSY;
  public short shtSpoolrEY;
  public short shtSpoolrTH;
  public short shtSpoolrBH;
  public short shtSpoolrBY;
  public byte bytSpoolrFlash;
  public byte arrowhead_width = 15;
  public byte arrowhead_height = 10;
  private short MaxShowWidth;
  private int[] fontwidtharray;
  private int frameY = 0;
  private int fontcolour;
  private int pointer_LRKeyW = 50;
  private int pointer_LRKeyH = 22;
  public GridTable gridTable = null;

  public DCanvas() {
    this.setFullScreenMode(true);
    this.updateScreenMetrics(this.getWidth(), this.getHeight());
    dcanvas = this;
    if (this.hasPointerEvents()) {
      this.blnIsTouch = true;
    } else {
      this.blnIsTouch = false;
    }
    this.intTimeS = (long)((int) System.currentTimeMillis());
  }

  private boolean updateScreenMetrics(int width, int height) {
    if (width <= 0 || height <= 0) {
      return false;
    }
    // Phong to man hinh lon: game chay o do phan giai logic, ScreenScaler phong to net len cua so that
    ScreenScaler.update(width, height);
    width = ScreenScaler.logicalWidth(width);
    height = ScreenScaler.logicalHeight(height);
    short screenWidth = (short)Math.min(width, Short.MAX_VALUE);
    short screenHeight = (short)Math.min(height, Short.MAX_VALUE);
    if (Macro.PHONE_INFO != null && Macro.PHONE_INFO.length() > 0) {
      String platform = Macro.PHONE_INFO.toLowerCase();
      if (platform.indexOf("nokian70") >= 0 || platform.indexOf("nokian72") >= 0 || platform.indexOf("nokia7610") >= 0) {
        screenWidth = 176;
        screenHeight = 208;
      }
    }
    boolean fontChanged = Macro.applyFont(screenWidth, screenHeight);
    boolean changed;
    if (panOn) {
      changed = fontChanged || fullW != screenWidth || fullH != screenHeight;
    } else {
      changed = fontChanged || Macro.SCREEN_WIDTH != screenWidth
              || Macro.SCREEN_HEIGHT != screenHeight
              || Macro.SCREEN_GAME_HEIGHT != screenHeight;
    }
    fullW = screenWidth;
    fullH = screenHeight;
    Macro.SCREEN_WIDTH = screenWidth;
    Macro.SCREEN_HEIGHT = screenHeight;
    Macro.SCREEN_GAME_HEIGHT = screenHeight;
    if (!changed) {
      if (panOn) {
        this.setPanel(true);   // menu khung giua: dat lai kich thuoc khung
      }
      return false;
    }
    Macro.bytMaxHintWidth = (byte)Math.max(0, Math.min(127, screenWidth / 16 - 2));
    Macro.bytHintWidth = (byte)(screenWidth > 210 ? 10 : 8);
    int frameHeight = screenHeight - 38 - 31 - 12;
    int fontHeight = Math.max(1, Macro.FONTHEIGHT);
    int maxFullRows = Math.max(0, Math.min(127, frameHeight / fontHeight));
    Macro.bytMaxFullRow = (byte)maxFullRows;
    Macro.bytMaxChatNote = (byte)Math.max(10, maxFullRows);
    Macro.shtRectHeight = (short)Math.max(0, (screenHeight - (fontHeight * 2 + 34)) / 2);

    Map map = Map.getInstance();
    if (map != null && map.bytColumn > 0 && map.bytRow > 0) {
      DrawCarmck.m_updateBg = true;
      map.reSetMap(true);
    }
    if (this.UGameMain instanceof GameUI) {
      ((GameUI)this.UGameMain).onScreenResize();
    }
    if (panWanted) {
      this.setPanel(true);
    }
    return true;
  }

  // ---- Menu dang khung giua man hinh (giong tui do): menu ve trong khung PAN_W x PAN_H dat giua, canh game mo phia sau ----
  public static int fullW, fullH, panOX, panOY;
  public static boolean panOn, panWanted, relayoutLater;
  /** luc bat dau hien dan canh game sau man cho (0 = khong) */
  public static long fadeInAt;
  static final int FADE_IN_MS = 450;
  public static int trX, trY;   // do lech dang ap cho Graphics lop menu
  private static final int PAN_W = 780, PAN_H = 500;   // khung popup gon, can doi voi man 1000x562

  private static void derived(int w, int h) {
    Macro.bytMaxHintWidth = (byte)Math.max(0, Math.min(127, w / 16 - 2));
    Macro.bytHintWidth = (byte)(w > 210 ? 10 : 8);
    int fontHeight = Math.max(1, Macro.FONTHEIGHT);
    int maxFullRows = Math.max(0, Math.min(127, (h - 38 - 31 - 12) / fontHeight));
    Macro.bytMaxFullRow = (byte)maxFullRows;
    Macro.bytMaxChatNote = (byte)Math.max(10, maxFullRows);
    Macro.shtRectHeight = (short)Math.max(0, (h - (fontHeight * 2 + 34)) / 2);
  }

  /** Bat/tat khung menu giua man hinh: doi kich thuoc logic menu dung (Macro.SCREEN_*) va do lech ve. */
  private static int panW = PAN_W, panH = PAN_H, panMX = 60, panMY = 40;

  /** Khung giua cho man dang nhap (man logic nho hon trong game): kich thuoc rieng. */
  public void setPanelLogin(boolean on) {
    if (!(this.UGameMain instanceof face.LandUI)) {
      return;   // da vao game: khong bat khung giua cua man dang nhap
    }
    panW = 680;
    panH = 440;
    panMX = 40;
    panMY = 20;
    this.setPanel(on);
  }

  /** Khung giua co kich thuoc rieng (vd hoi thoai NPC gon); w <= 0: tro ve khung mac dinh. Chi trong game. */
  public static boolean panCustom;

  public void setPanelSize(int w, int h) {
    if (!(this.UGameMain instanceof GameUI)) return;
    if (w <= 0) {
      if (!panCustom) return;
      panCustom = false;
    } else {
      if (panCustom && panW == w && panH == h && panOn) return;
      panCustom = true;
      panW = w;
      panH = h;
    }
    if (panWanted) this.setPanel(true);
  }

  public void setPanel(boolean on) {
    if (!on) panCustom = false;
    if (!(this.UGameMain instanceof face.LandUI) || !on) {
      if (!on || (this.UGameMain instanceof GameUI && !panCustom)) {
        panW = PAN_W;
        panH = PAN_H;
        panMX = 60;
        panMY = 40;
      }
    }
    panWanted = on;
    int fw = fullW > 0 ? fullW : Macro.SCREEN_WIDTH, fh = fullH > 0 ? fullH : Macro.SCREEN_HEIGHT;
    // the popup gon giua man: khong qua 76% be ngang va 86% be cao man (dien thoai ngang thap), chu van to
    if (on && (fw >= panW + panMX || fh >= panH + panMY)) {
      int pw = Math.min(fw, panW), ph = Math.min(fh, panH);
      panOX = (fw - pw) / 2;
      panOY = (fh - ph) / 2;
      Macro.SCREEN_WIDTH = (short) pw;
      Macro.SCREEN_HEIGHT = (short) ph;
      Macro.SCREEN_GAME_HEIGHT = (short) ph;
      derived(pw, ph);
      panOn = true;
    } else {
      boolean was = panOn;
      panOn = false;
      panOX = panOY = 0;
      if (was && this.UMenu == null && this.UGameMain instanceof GameUI) {
        relayoutLater = true;   // khung giua bi ket khi vao game: tinh lai ban do / HUD theo man hinh that
      }
      Macro.SCREEN_WIDTH = (short) fw;
      Macro.SCREEN_HEIGHT = (short) fh;
      Macro.SCREEN_GAME_HEIGHT = (short) fh;
      derived(fw, fh);
    }
  }

  private short[] panSave = new short[3];
  private short[] panFullSave = new short[3];
  /** Khoa giua luc tam dat kich thuoc toan man hinh (panFull) va luc doi man menu (MenuUI.setState). */
  public static final Object PAN_LOCK = new Object();
  private boolean panFullActive;

  /** Dang trong panFull (luong nay hoac luong khac da giu PAN_LOCK): tra kich thuoc khung giua cho menu. */
  public boolean panMenuBegin() {
    if (!this.panFullActive) return false;
    panFullSave[0] = Macro.SCREEN_WIDTH;
    panFullSave[1] = Macro.SCREEN_HEIGHT;
    panFullSave[2] = Macro.SCREEN_GAME_HEIGHT;
    Macro.SCREEN_WIDTH = panSave[0];
    Macro.SCREEN_HEIGHT = panSave[1];
    Macro.SCREEN_GAME_HEIGHT = panSave[2];
    this.panFullActive = false;
    return true;
  }

  public void panMenuEnd(boolean did) {
    if (!did) return;
    panSave[0] = Macro.SCREEN_WIDTH;   // menu co the vua doi kich thuoc khung (setPanelSize): giu cho panRestore
    panSave[1] = Macro.SCREEN_HEIGHT;
    panSave[2] = Macro.SCREEN_GAME_HEIGHT;
    Macro.SCREEN_WIDTH = panFullSave[0];
    Macro.SCREEN_HEIGHT = panFullSave[1];
    Macro.SCREEN_GAME_HEIGHT = panFullSave[2];
    this.panFullActive = true;
  }

  /** Tam ve kich thuoc toan man hinh (de ve/xu ly canh game khi dang mo menu khung giua). Goi trong synchronized (PAN_LOCK). */
  private boolean panFull() {
    if (!panOn) return false;
    this.panFullActive = true;
    panSave[0] = Macro.SCREEN_WIDTH;
    panSave[1] = Macro.SCREEN_HEIGHT;
    panSave[2] = Macro.SCREEN_GAME_HEIGHT;
    Macro.SCREEN_WIDTH = (short) fullW;
    Macro.SCREEN_HEIGHT = (short) fullH;
    Macro.SCREEN_GAME_HEIGHT = (short) fullH;
    return true;
  }

  private void panRestore(boolean did) {
    if (!did) return;
    this.panFullActive = false;
    Macro.SCREEN_WIDTH = panSave[0];
    Macro.SCREEN_HEIGHT = panSave[1];
    Macro.SCREEN_GAME_HEIGHT = panSave[2];
  }

  private static int panX(int x) {
    if (!panOn) return x;
    x -= panOX;
    return x < 0 ? -1000 : x;
  }

  private static int panY(int y) {
    if (!panOn) return y;
    y -= panOY;
    return y < 0 ? -1000 : y;
  }

  public static DCanvas getInstance() {
    return dcanvas;
  }

  /** Danh thuc vong lap khi co cham/phim luc dang mo cua so (bot do tre toi 100ms moi nhip). */
  private static final Object INPUT_WAKE = new Object();

  private static void wakeLoop() {
    synchronized (INPUT_WAKE) { INPUT_WAKE.notifyAll(); }
  }

  protected void pointerPressed(int x, int y) {
    x = panX(ScreenScaler.toLogicalX(x));
    y = panY(ScreenScaler.toLogicalY(y));
    this.blnPointerPressed = true;
    this.blnPointerReleased = false;
    this.PressedX = x;
    this.PressedY = y;
    this.HoldX = x;
    this.HoldY = y;
    dsDown = true;
    dsMoved = false;
    dsX0 = dsX = x;
    dsY0 = dsY = dsAccY = y;
    wakeLoop();   // sau khi ghi xong toa do
  }

  // ---- keo de cuon / vuot ngang doi tab (theo doi rieng, khong an su kien cham) ----
  private static volatile boolean dsDown, dsMoved;
  private static volatile int dsX0, dsY0, dsX, dsY, dsAccY, swipeDir;

  /** So buoc cuon tu lan goi truoc (moi buoc = step diem): duong = ngon tay keo len (xem tiep phia duoi). */
  public static int dragSteps(int step) {
    if (!dsDown || !dsMoved || step <= 0) return 0;
    if (Math.abs(dsY - dsY0) < Math.abs(dsX - dsX0)) return 0;   // dang vuot ngang
    int n = (dsAccY - dsY) / step;
    dsAccY -= n * step;
    return n;
  }

  public static boolean isDown() {
    return dsDown;
  }

  /** Dang keo (khong phai cham). */
  public static boolean isDragging() {
    return dsDown && dsMoved;
  }

  public static int dragX0() { return dsX0; }
  public static int dragY0() { return dsY0; }
  public static int dragX() { return dsX; }
  public static int dragY() { return dsY; }

  /** Lan vuot ngang vua xong: 1 = sang tab sau (vuot trai), -1 = tab truoc, 0 = khong. */
  public static int takeSwipe() {
    int r = swipeDir;
    swipeDir = 0;
    return r;
  }

  protected void pointerReleased(int x, int y) {
    x = panX(ScreenScaler.toLogicalX(x));
    y = panY(ScreenScaler.toLogicalY(y));
    this.blnPointerPressed = false;
    this.blnPointerReleased = true;
    this.ReleasedX = x;
    this.ReleasedY = y;
    this.HoldX = -1;
    this.HoldY = -1;
    if (dsDown) {
      int dx = x - dsX0, dy = y - dsY0;
      if (Math.abs(dx) > 70 && Math.abs(dy) * 2 < Math.abs(dx)) swipeDir = dx < 0 ? 1 : -1;
      dsDown = false;
    }
    wakeLoop();
  }

  protected void pointerDragged(int x, int y) {
    x = panX(ScreenScaler.toLogicalX(x));
    y = panY(ScreenScaler.toLogicalY(y));
    this.blnPointerPressed = true;
    this.blnPointerReleased = false;
    this.ReleasedX = x;
    this.ReleasedY = y;
    this.HoldX = -1;
    this.HoldY = -1;
    dsX = x;
    dsY = y;
    if (Math.abs(x - dsX0) > 12 || Math.abs(y - dsY0) > 12) dsMoved = true;
  }

  private void getPointer() {
    this.CurPressedX = this.PressedX;
    this.CurPressedY = this.PressedY;
    this.CurHoldX = this.HoldX;
    this.CurHoldY = this.HoldY;
    this.CurReleasedX = this.ReleasedX;
    this.CurReleasedY = this.ReleasedY;
    this.PressedX = -1;
    this.PressedY = -1;
    this.ReleasedX = -1;
    this.ReleasedY = -1;
    this.blsTouchEvent = true;
    // APK: bang thong tin do dang hien -> cham dau X hoac cham ra ngoai bang (tru nut Thao Tac) la an bang
    if (this.CurPressedX >= 0 && common.UiSkin.enabled() && frameCount - common.PopupDialog.richFrame <= 3 && Param.popupDialogInstance != null) {
      int px = this.CurPressedX, py = this.CurPressedY;
      int[] rc = common.PopupDialog.richClose, r = common.PopupDialog.richRect;
      if (rc[2] > 0 && px >= rc[0] - 8 && px < rc[0] + rc[2] + 8 && py >= rc[1] - 8 && py < rc[1] + rc[2] + 8) {
        common.PopupDialog.dismiss();
        this.blsTouchEvent = false;   // cham dau X: chi dong bang
      } else if (!(px >= r[0] && px < r[0] + r[2] && py >= r[1] && py < r[1] + r[3]) && !onCenterKey(px, py)) {
        common.PopupDialog.dismiss();   // cham cho khac: an bang; cham van di tiep (cham o do khac thi mo lai)
      }
    }
  }

  public void clearPointerKey() {
    this.CurPressedX = -1;
    this.CurPressedY = -1;
    this.CurHoldX = -1;
    this.CurHoldY = -1;
    this.CurReleasedX = -1;
    this.CurReleasedY = -1;
    this.blsTouchEvent = false;
  }

  /** Dich toa do con tro theo X (dung khi giao dien ve trong khung hep canh giua). -1 = khong co su kien. */
  public void shiftPointerY(int d) {
    if (this.CurPressedY >= 0) this.CurPressedY += d;
    if (this.CurHoldY >= 0) this.CurHoldY += d;
    if (this.CurReleasedY >= 0) this.CurReleasedY += d;
  }

  public void shiftPointerX(int d) {
    if (this.CurPressedX >= 0) this.CurPressedX += d;
    if (this.CurHoldX >= 0) this.CurHoldX += d;
    if (this.CurReleasedX >= 0) this.CurReleasedX += d;
  }

  public boolean isPointerDownInSide(int x, int y, int w, int h) {
    return this.blsTouchEvent && this.CurPressedX >= x && this.CurPressedX <= x + w && this.CurPressedY >= y && this.CurPressedY <= y + h;
  }

  public boolean IsPointerDown(int x, int y, int w, int h) {
    if (this.blsTouchEvent && this.CurPressedX >= x && this.CurPressedX <= x + w && this.CurPressedY >= y && this.CurPressedY <= y + h) {
      this.blsTouchEvent = false;
      return true;
    } else {
      return false;
    }
  }

  public boolean IsPointerHold(int x, int y, int w, int h) {
    if (this.blsTouchEvent && this.CurHoldX >= x && this.CurHoldX <= x + w && this.CurHoldY >= y && this.CurHoldY <= y + h) {
      this.blsTouchEvent = false;
      return true;
    } else {
      return false;
    }
  }

  public boolean IsPointerRelease(int x, int y, int w, int h) {
    if (this.blsTouchEvent && this.CurReleasedX >= x && this.CurReleasedX <= x + w && this.CurReleasedY >= y && this.CurReleasedY <= y + h) {
      this.blsTouchEvent = false;
      return true;
    } else {
      return false;
    }
  }

  public boolean IsPointerDragged(int x, int y, int w, int h) {
    if (this.blsTouchEvent && this.CurReleasedX >= x && this.CurReleasedX <= x + w && this.CurReleasedY >= y && this.CurReleasedY <= y + h) {
      this.blsTouchEvent = false;
      return true;
    } else {
      return false;
    }
  }

  public byte[] getPointerMap(boolean _isDown) {
    int _x;
    int _y;
    if (_isDown) {
      _x = this.CurPressedX;
      _y = this.CurPressedY;
    } else {
      _x = this.CurReleasedX;
      _y = this.CurReleasedY;
    }
    if (_x == -1) {
      return null;
    }
    // canh map phong rieng: diem cham (toa do man) -> toa do canh
    _x = HdWorld.toWorld(_x, 0);
    _y = HdWorld.toWorld(_y, 1);
    if (model.MapBorder.bx > 0 || model.MapBorder.by > 0) {
      // map co vanh: cham vao vanh (ngoai map goc) -> khong di chuyen
      Map m = Map.getInstance();
      int _tx = model.MapBorder.tileFromScreen(_x, Param.getInstance().CAMERAX, m.bytColumn & 255);
      int _ty = model.MapBorder.tileFromScreen(_y, Param.getInstance().CAMERAY, m.bytRow & 255);
      if (_tx == -1 || _ty == -1) return null;
      return new byte[] { (byte) _tx, (byte) _ty };
    } else {
      byte[] _xy = new byte[] { (byte)((_x + Param.getInstance().CAMERAX) / 16),
        (byte)((_y + Param.getInstance().CAMERAY) / 16)
      };
      return _xy;
    }
  }

  public void keyPressed(int keyCode) {
    // Phim chu cai tu ban phim PC (emulator): dung lam phim tat HUD, khong trung phim so cua dien thoai
    if ((keyCode >= 'a' && keyCode <= 'z') || (keyCode >= 'A' && keyCode <= 'Z')) {
      if (isCanvas && this.UMenu == null && this.UGameMain instanceof face.GameUI) {
        face.ModernHud.pendingKey = keyCode;
      }
    }
    if (!this.blnDisableKey) {
      int Code = this.GetKeyValue(keyCode);
      this.keyHoldState = 0;
      this.htTimeKeyHoldStart.clear();
      this.keyDownState |= Code;
      this.keyHoldState |= Code;
      this.htTimeKeyHoldStart.put(new Integer(Code), new Long(System.currentTimeMillis()));
    }
    wakeLoop();
  }

  public void keyReleased(int keyCode) {
    if (!this.blnDisableKey) {
      if (this.curKeyDelete) {
        this.curKeyDelete = false;
        return;
      }
      int Code = this.GetKeyValue(keyCode);
      this.keyReleaseState |= Code;
      this.keyHoldState &= ~Code;
      this.htTimeKeyHoldStart.remove(new Integer(Code));
    }
  }

  public void disableKey(boolean disable) {
    this.blnDisableKey = disable;
  }

  private void getKey() {
    this.curKeyDownState = this.keyDownState;
    this.curKeyHoldState = this.keyHoldState;
    this.curKeyReleaseState = this.keyReleaseState;
    this.keyDownState = 0;
    this.keyReleaseState = 0;
  }

  public void deleteKey() {
    this.curKeyDelete = true;
  }

  public void clearKey() {
    this.keyDownState = 0;
    this.curKeyDownState = 0;
    this.keyReleaseState = 0;
    this.curKeyReleaseState = 0;
    this.keyHoldState = 0;
    this.curKeyHoldState = 0;
  }

  private int mapKeyIndex(int key) {
    for (int i = 0; i < KEY_MAP_LENGTH; ++i) {
      if (this.KEY_MAP[i] == key || key == KEY_MAP_E71[i] || key == KEY_MAP_E62[i]) {
        return this.KEY_MAP[i];
      }
    }
    return key;
  }

  private int GetKeyValue(int keyCode) {
    keyCode = this.mapKeyIndex(keyCode);
    switch (keyCode) {
    case 35:
      return 1024;
    case 36:
    case 37:
    case 38:
    case 39:
    case 40:
    case 41:
    case 43:
    case 44:
    case 45:
    case 46:
    case 47:
    default:
      if (keyCode == this.GAME_KEY_SOFT_LEFT) {
        return 65536;
      } else if (keyCode == this.GAME_KEY_SOFT_RIGHT) {
        return 131072;
      } else if (keyCode == this.GAME_KEY_OK) {
        return 262144;
      } else if (keyCode == this.GAME_KEY_C) {
        return 524288;
      } else if (keyCode == this.GAME_KEY_UP) {
        return 4096;
      } else if (keyCode == this.GAME_KEY_DOWN) {
        return 8192;
      } else if (keyCode == this.GAME_KEY_LEFT) {
        return 16384;
      } else {
        if (keyCode == this.GAME_KEY_RIGHT) {
          return 32768;
        }
        return 0;
      }
    case 42:
      return 2048;
    case 48:
      return 1;
    case 49:
      return 2;
    case 50:
      return 4;
    case 51:
      return 8;
    case 52:
      return 16;
    case 53:
      return 32;
    case 54:
      return 64;
    case 55:
      return 128;
    case 56:
      return 256;
    case 57:
      return 512;
    }
  }

  public boolean isKeyDown(int keyCode) {
    return (this.curKeyDownState & keyCode) != 0;
  }

  public boolean IsKeyRelease(int keyCode) {
    return (this.curKeyReleaseState & keyCode) != 0;
  }

  public boolean IsKeyHold(int keyCode) {
    return (this.curKeyHoldState & keyCode) != 0;
  }

  public boolean IsKeyHold(int keyCode, long durTime) {
    boolean isHoldDur = false;
    if (this.IsKeyHold(keyCode)) {
      long curTime = System.currentTimeMillis();
      if (this.htTimeKeyHoldStart.containsKey(new Integer(keyCode))) {
        Long startTime = (Long) this.htTimeKeyHoldStart.get(new Integer(keyCode));
        if (curTime - startTime.longValue() >= durTime) {
          isHoldDur = true;
        }
      }
    }
    return isHoldDur;
  }

  public int getKeyDown() {
    return this.curKeyDownState;
  }

  public int getKeyRelease() {
    return this.curKeyReleaseState;
  }

  /** Dang o man choi thuong (khong menu / hop thoai / popup): ban di dong hien phim di chuyen ao. */
  public boolean joystickWanted() {
    return this.UGameMain instanceof GameUI && this.UMenu == null && this.USystemMenu == null && this.ULoading == null
        && this.UHandle == null && this.UDialog == null && !this.blnIsFullScreen && !panOn && isCanvas;
  }

  public boolean getCanvasState() {
    return isCanvas;
  }

  public void setCanvasState(boolean state) {
    if (isCanvas != state) {
      this.clearKey();
    }
    isCanvas = state;
  }

  protected void paint(Graphics screenG) {
    // khung giua chi khi: dang nhap (LandUI) hoac dang mo menu trong game; khong de ket lai khi da vao game
    if ((panOn || panWanted) && this.UGameMain instanceof GameUI && this.UMenu == null) {
      this.setPanel(false);
    }
    if (relayoutLater && this.UGameMain instanceof GameUI) {
      relayoutLater = false;
      try {
        Map map = Map.getInstance();
        if (map != null && map.bytColumn > 0 && map.bytRow > 0) {
          DrawCarmck.m_updateBg = true;
          map.reSetMap(true);
        }
        ((GameUI) this.UGameMain).onScreenResize();
      } catch (Throwable t) {
      }
    }
    ScreenScaler.setInGame(this.UGameMain instanceof GameUI);   // trong game: thu nho (zoom out), man dang nhap/menu: giu x1.5
    this.updateScreenMetrics(this.getWidth(), this.getHeight());
    ScreenScaler.dim = this.UMenu != null && this.blnIsFullScreen && this.UGameMain instanceof GameUI;
    Graphics g = ScreenScaler.begin(screenG);
    gameG = g;
    try {
      gameG.setFont(Macro.font);
      gameG.setColor(ScreenScaler.clearColor());   // che do HD: mau khoa = trong suot de lo the gioi HD
      gameG.setClip(0, 0, fullW > 0 ? fullW : Macro.SCREEN_WIDTH, fullH > 0 ? fullH : Macro.SCREEN_HEIGHT);
      gameG.fillRect(0, 0, fullW > 0 ? fullW : Macro.SCREEN_WIDTH, fullH > 0 ? fullH : Macro.SCREEN_HEIGHT);
      boolean hasMain = false;
      for (int i = 0; i < GameControl.getInstance().bytGamePaint.length; ++i) {
        byte st = GameControl.getInstance().bytGamePaint[i];
        if (st == 1 || st == 2) hasMain = true;
      }
      boolean _tr = false;
      for (int i = 0; i < GameControl.getInstance().bytGamePaint.length; ++i) {
        byte _st = GameControl.getInstance().bytGamePaint[i];
        if (panOn && !_tr && _st != 1 && _st != 2) {
          _tr = true;
          if (this.UGameMain instanceof GameUI && common.UiSkin.enabled()
              && !(this.UMenu != null && face.MenuUI.getInstance() != null && face.MenuUI.getInstance().waitingNpcMenu())) {
            // nen mo toi phia sau the popup (kieu game di dong): canh game van thay nhung khong lan voi popup
            gameG.setClip(0, 0, fullW > 0 ? fullW : Macro.SCREEN_WIDTH, fullH > 0 ? fullH : Macro.SCREEN_HEIGHT);
            common.UiSkin.glass(0, 0, fullW > 0 ? fullW : Macro.SCREEN_WIDTH, fullH > 0 ? fullH : Macro.SCREEN_HEIGHT, 0x000000, 100);
          }
          gameG.translate(panOX, panOY);
          trX = panOX;
          trY = panOY;
          gameG.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
        }
        switch (GameControl.getInstance().bytGamePaint[i]) {
        case 1:
        case 2:
          if (this.UGameMain != null && panOn && this.UGameMain instanceof face.LandUI) {
            // man dang nhap: nen = man hinh dang nhap (troi, may, logo) ca man hinh, bang chon dat giua
            synchronized (PAN_LOCK) {
              boolean _pf = this.panFull();
              gameG.setClip(0, 0, fullW, fullH);
              try {
                ((face.LandUI) this.UGameMain).drawLoginBack(gameG);
              } catch (Throwable t) {
              } finally {
                this.panRestore(_pf);
              }
            }
            gameG.translate(panOX, panOY);
            trX = panOX;
            trY = panOY;
            gameG.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
            try {
              this.UGameMain.paint(gameG);
            } finally {
              gameG.translate(-panOX, -panOY);
              trX = trY = 0;
              gameG.setClip(0, 0, fullW, fullH);
            }
          } else if (this.UGameMain != null && (!this.blnIsFullScreen || this.UGameMain instanceof GameUI)) {
            synchronized (PAN_LOCK) {
              boolean _pf = this.UGameMain instanceof GameUI && this.panFull();
              try {
                this.UGameMain.paint(gameG);   // mo menu van ve canh game phia sau
              } finally {
                this.panRestore(_pf);
                gameG.setClip(0, 0, fullW, fullH);
              }
            }
          }
          break;
        case 3:
        case 9:
          if (this.UMenu != null) {
            this.UMenu.paint(gameG);
          }
          break;
        case 4:
          if (this.USystemMenu != null) {
            this.USystemMenu.paint(gameG);
          }
          break;
        case 5:
        case 8:
        case 10:
          if (this.UHandle != null) {
            this.UHandle.paint(gameG);
          }
          break;
        case 6:
          if (this.ULoading != null) {
            this.ULoading.paint(gameG);
          }
          break;
        case 7:
          if (this.UDialog != null) {
            this.UDialog.paint(gameG);
          }
          break;
        case 11:
          if (this.UCue != null) {
            this.UCue.paint(gameG);
          }
        }
      }
      if (this.vInformation != null) {
        this.drawWarnFrame();
      }
      if (this.bytFillRectType != 0) {
        this.drawSystemChat(gameG);
      }
      if (this.blnIsShowNetLoad) {
        this.showNetLoad(gameG);
      }
      if (_tr) {
        gameG.translate(-panOX, -panOY);
        trX = trY = 0;
        gameG.setClip(0, 0, fullW, fullH);
      }
      if (fadeInAt > 0) {
        long _fa = System.currentTimeMillis() - fadeInAt;
        if (_fa >= FADE_IN_MS || !common.UiSkin.enabled()) {
          fadeInAt = 0;
        } else {
          gameG.setClip(0, 0, fullW > 0 ? fullW : Macro.SCREEN_WIDTH, fullH > 0 ? fullH : Macro.SCREEN_HEIGHT);
          common.UiSkin.glass(0, 0, fullW > 0 ? fullW : Macro.SCREEN_WIDTH, fullH > 0 ? fullH : Macro.SCREEN_HEIGHT, 0x10142A, (int) (255 - 255 * _fa / FADE_IN_MS));
        }
      }
    } catch(Exception var3) {
      var3.printStackTrace();
    }
    try {
      long _ts = System.currentTimeMillis();
      ScreenScaler.end(screenG);
      Prof.add(Prof.SCALE, System.currentTimeMillis() - _ts);
    } catch (Throwable t) {
      t.printStackTrace();
    }
  }

  private void paintinfo(Graphics g) {
    g.setColor(16711680);
    if (Macro.BLN_NET_DATA_COUNT) {
      g.setColor(255);
      g.fillRect(0, 0, 120, 50);
      g.setColor(16711680);
      g.drawString("Tốc độ: Upload/Download(byte): ", 0, 0, 20);
      g.drawString(Macro.sendDataCount + "/" + Macro.recvDataCount, 0, 15, 20);
      g.drawString("Thời gian: " + (System.currentTimeMillis() - Macro.proStartTime) / 1000L + "(s)", 0, 30, 20);
    }
  }

  private void paintDOS(Graphics g) {
    int oldColor = g.getColor();
    if (Macro.netUseInfoVector != null) {
      g.setColor(255);
      g.fillRect(0, 0, Macro.SCREEN_WIDTH, 5 + Macro.FONTHEIGHT + Macro.netUseInfoVector.size() * Macro.FONTHEIGHT);
      g.setColor(16711680);
      g.drawString("DOS-RESPONSE-TIME：", 5, 5, 20);
      int size = Macro.netUseInfoVector.size();
      for (int i = 0; i < size; ++i) {
        int y = 5 + Macro.FONTHEIGHT + i * Macro.FONTHEIGHT;
        g.drawString(i + ":" + Macro.netUseInfoVector.elementAt(i).toString(), 5, y, 20);
      }
    }
    g.setColor(oldColor);
  }

  public void drawContent(Graphics g, String[] string, int _x, int _y, short _move, byte _maxh, byte _modi) {
    if (string != null) {
      Font oldFont = g.getFont();
      g.setFont(Macro.font);
      g.setColor(16762434);
      byte i;
      if (string.length > _maxh) {
        for (i = 0; i < _maxh; ++i) {
          g.drawString(string[i + _move], _x, _y + i * Macro.FONTHEIGHT, _modi);
        }
      } else {
        for (i = 0; i < string.length; ++i) {
          g.drawString(string[i], _x, _y + i * Macro.FONTHEIGHT, _modi);
        }
      }
      g.setFont(oldFont);
    }
  }

  private void logicRectIn() {
    this.shtFillRectX -= this.shtFillRectStep;
    if (this.shtFillRectX <= 0) {
      this.shtFillRectX = 0;
      this.bytFillRectH = (byte)(this.bytFillRectH + 4);
      if (this.bytFillRectH >= Macro.FONTHEIGHT) {
        this.bytFillRectH = Macro.FONTHEIGHT;
        this.bytFillRectType = 2;
      }
    }
  }

  private void logicRectGo() {
    this.bytFillRectH = (byte)(this.bytFillRectH - 4);
    if (this.bytFillRectH <= 0) {
      this.bytFillRectH = 1;
      this.shtFillRectX = (short)(this.shtFillRectX - this.shtFillRectStep * 2);
      if (this.shtFillRectX <= -Macro.SCREEN_WIDTH) {
        this.bytFillRectType = 0;
        this.shtFillRectX = (short)( - Macro.SCREEN_WIDTH);
        this.strsSystemChat = null;
      }
    }
  }

  private void drawSystemChat(Graphics g) {
    short _y = (short)(Param.getInstance().shtMapMaxWidth / 16);
    if (this.bytFillRectType == 1) {
      this.logicRectIn();
    } else if (this.bytFillRectType == 3) {
      this.logicRectGo();
    }
    DrawBase.drawRGB(g, (byte) 3, this.shtFillRectX, _y + (Macro.FONTHEIGHT - this.bytFillRectH) / 2, Macro.SCREEN_WIDTH, this.bytFillRectH);
    Font oldFont = g.getFont();
    g.setFont(Macro.font);
    if (this.bytFillRectType == 2) {
      g.setColor(16711680);
      g.drawString(this.strsSystemChat[0], Macro.SCREEN_WIDTH + this.shtSystemChatMove, _y, 20);
    }
    g.setFont(oldFont);
  }

  public void setSystemChat(String _string) {
    if (this.strsSystemChat == null) {
      this.strsSystemChat = new String[1];
      this.strsSystemChat[0] = _string;
    } else {
      String[] _temp = this.strsSystemChat;
      this.strsSystemChat = new String[_temp.length + 1];
      System.arraycopy(_temp, 0, this.strsSystemChat, 0, _temp.length);
      this.strsSystemChat[_temp.length] = _string;
    }
    this.shtFillRectStep = (short)(Macro.SCREEN_WIDTH / 5);
    if (this.bytFillRectType == 0 || this.bytFillRectType == 3) {
      this.bytFillRectType = 1;
      this.bytFillRectH = 1;
      this.shtFillRectX = Macro.SCREEN_WIDTH;
    }
  }

  public void addSystemChatNote(String _string) {
    if (Param.getInstance().vSystemNote == null) {
      Param.getInstance().vSystemNote = new Vector(1, 1);
      Param.getInstance().vSystemNote.addElement(_string);
    } else {
      Param.getInstance().vSystemNote.addElement(_string);
      if (Param.getInstance().vSystemNote.size() > Macro.bytMaxChatNote) {
        Param.getInstance().vSystemNote.removeElementAt(0);
      }
    }
    if (this.UMenu != null && MenuUI.getInstance().getState() == 42) {
      MenuUI.getInstance().blnSetChatNote = false;
      MenuUI.getInstance().setChatNote();
      MenuUI.getInstance().setChatIndex((byte) 5);
    }
  }

  private void delSystemChat() {
    if (this.strsSystemChat.length <= 1) {
      this.bytFillRectType = 3;
    } else {
      String[] _temp = this.strsSystemChat;
      this.strsSystemChat = new String[_temp.length - 1];
      System.arraycopy(_temp, 1, this.strsSystemChat, 0, this.strsSystemChat.length);
    }
  }

  public void setNetLoad(boolean _bln) {
    if (_bln) {
      this.spTortoise = ImageManager.loadSpriteById(0, ImageManager.EncodespriteId("tortoise", "tortoise"), "tortoise", "tortoise", "ingame");
      if (Macro.bytGameType == 1) {
        this.shtShowLoadX = (short)(Macro.SCREEN_WIDTH / 2);
        this.shtShowLoadY = (short)(DrawBase.GetBottomBoxY - (this.spTortoise_height >> 1));
      } else {
        this.shtShowLoadX = (short)(Macro.SCREEN_WIDTH / 2);
        this.shtShowLoadY = (short)(DrawBase.GetBottomBoxY - (this.spTortoise_height >> 1));
      }
    } else if (this.spTortoise != null) {
      this.spTortoise = null;
    }
    this.blnIsShowNetLoad = _bln;
  }

  public void showNetLoad(Graphics g) {
    this.drawSpriteFram(g, this.spTortoise, this.Tortoiseframe, this.TortoiseIndex, this.shtShowLoadX, this.shtShowLoadY);
  }

  public void drawSpriteFram(Graphics g, QSprite spritename, int frame, int frameindex, int drawx, int drawy) {
    this.updateSprite(spritename, frame, frameindex);
    if (spritename != null) {
      spritename.drawFrame(g, drawx, drawy);
    }
  }

  private void updateSprite(QSprite spritename, int frame, int spritechange) {
    if (spritename != null && spritechange != -1) {
      if (spritename.getAnimation() != spritechange) {
        spritename.setAnimation(spritechange);
      }
      if (!Smooth.subFrame) spritename.update();   // khung hinh trung gian: khong day hoat anh nhanh hon
    } else if (spritename == null) {
      return;
    }
  }

  public void run() {
    while (true) {
      try {
        if (GameControl.blnIsRun) {
          this.startTime = System.currentTimeMillis();
          int _time = (int)(this.startTime - this.intTimeS);
          if ((long) _time < SLEEPTIME) {
            continue;
          }++frameCount; ++frameCountMove;
          if (frameCount < 0L) {
            frameCount = 0L;
          }
          if (frameCountMove < 0L) {
            frameCountMove = 0L;
          }
          this.getKey();
          if (this.blnIsTouch) {
            this.getPointer();
          }
          if (this.bytFillRectType == 2) {
            if (this.shtSystemChatMove >= -(Macro.font.stringWidth(this.strsSystemChat[0]) + Macro.SCREEN_WIDTH)) {
              this.shtSystemChatMove = (short)(this.shtSystemChatMove - 4);
            } else {
              this.shtSystemChatMove = 0;
              this.delSystemChat();
            }
          }
          Smooth.beforeLogic();   // nho vi tri truoc nhip logic de noi suy khi ve
          try {
            boolean _type1 = true;
            boolean _type2 = true;
            for (int i = GameControl.getInstance().bytGamePaint.length - 1; i >= 0 && i < GameControl.getInstance().bytGamePaint.length; --i) {
              switch (GameControl.getInstance().bytGamePaint[i]) {
              case 1:
              case 2:
                if (_type2 && this.UGameMain != null) {
                  synchronized (PAN_LOCK) {
                    boolean _pf = this.UGameMain instanceof GameUI && this.panFull();
                    try {
                      this.UGameMain.logic(_time);
                    } finally {
                      this.panRestore(_pf);
                    }
                  }
                }
                break;
              case 3:
              case 9:
                if (_type1 && this.UMenu != null) {
                  this.UMenu.logic(_time);
                }
                break;
              case 4:
                if (this.USystemMenu != null) {
                  this.USystemMenu.logic(_time);
                }
                break;
              case 5:
              case 8:
              case 10:
                if (this.UHandle != null) {
                  this.UHandle.logic(_time);
                  _type1 = false;
                }
                break;
              case 6:
                if (this.ULoading != null) {
                  this.ULoading.logic(_time);
                  _type2 = false;
                }
                break;
              case 7:
                if (_type1 && this.UDialog != null) {
                  this.UDialog.logic(_time);
                }
                break;
              case 11:
                if (this.UCue != null) {
                  this.UCue.logic(_time);
                }
              }
            }
            long _tp = System.currentTimeMillis();
            Prof.add(Prof.LOGIC, _tp - this.startTime);
            // Ve: o man hinh choi (khong mo menu toan man hinh) ve them khung hinh trung gian co noi suy vi tri
            // trong thoi gian con lai cua nhip 100 ms -> di lai muot; menu van ve 1 lan/nhip nhu cu.
            boolean _smooth = Smooth.enabled && this.UGameMain != null && this.UMenu == null && this.USystemMenu == null
                && this.ULoading == null && this.UHandle == null && !this.blnIsFullScreen;
            int _sub = 0;
            while (true) {
              long _ps = System.currentTimeMillis();
              int _a = _smooth ? (int) Math.min(256L, (_ps - this.startTime) * 256L / 100L) : 256;
              if (_smooth) Smooth.apply(_a);
              Smooth.subFrame = _sub > 0;
              try {
                this.repaint();
                this.serviceRepaints();
              } finally {
                Smooth.restore();
                Smooth.subFrame = false;
              }
              long _pe = System.currentTimeMillis();
              if (_sub == 0) Prof.add(Prof.PAINT, _pe - _tp);
              _sub++;
              if (!_smooth || _sub >= 6) break;
              long _cost = Math.max(8L, _pe - _ps);
              long _nextAt = Math.max(_pe, _ps + 16L);           // toi da ~60 khung/giay
              if (_nextAt + _cost + 6L >= this.startTime + 100L) break;   // khong du thoi gian cho them 1 khung
              if (_nextAt > _pe) Thread.sleep(_nextAt - _pe);
            }
          } catch(Exception var5) {
            var5.printStackTrace();
          }
          if (this.vInformation != null) {
            for (int i = 0; i < Math.min(this.vInformation.size(), 3); ++i) {
              DCanvas.cInformation cf = (DCanvas.cInformation) this.vInformation.elementAt(i); --cf.bytTime;
              if (cf.bytTime < 0 || (getInstance().IsPointerRelease(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT) || getInstance().isKeyDown()) && cf.bytTime < 10) {
                this.vInformation.removeElementAt(i);
                break;
              }
            }
            if (this.vInformation.isEmpty()) {
              this.vInformation = null;
            }
          }
          long tmpTime = System.currentTimeMillis();
          this.intTimeS = this.startTime;
          this.costTime = tmpTime - this.startTime;
          this.timePerFrame = (long)((int)(tmpTime - this.timePerFrameLast));
          this.timePerFrameLast = tmpTime;
          Prof.add(Prof.FRAME, this.timePerFrame);
          Prof.frameDone();
          if (this.costTime < 100L) {
            if (this.UMenu != null || this.UHandle != null || this.USystemMenu != null) {
              // dang mo cua so/popup: cham la xu ly ngay, khong doi het nhip 100ms
              synchronized (INPUT_WAKE) { INPUT_WAKE.wait(100L - this.costTime); }
            } else {
              Thread.sleep(100L - this.costTime);
            }
          }
          continue;
        }
      } catch(InterruptedException var6) {
        var6.printStackTrace();
      }
      return;
    }
  }

  public void setFullScreen(boolean _is) {
    this.blnIsFullScreen = _is;
  }

  public byte getTwoShortcut(byte[] _byts, boolean _bln) {
    if (_bln) {
      for (byte i = 0; i < 4; ++i) {
        if (this.getIntShortcutKey(_byts[i]) == this.curKeyDownState) {
          return - 1;
        }
      }
    }
    return this.getKey(this.curKeyDownState);
  }

  public byte getShortcut(boolean _bln) {
    if (_bln) {
      for (byte i = 0; i < 4; ++i) {
        if (this.intMoveKey[i] == this.curKeyDownState) {
          return - 1;
        }
      }
    }
    return this.getKey(this.curKeyDownState);
  }

  public byte getKey(int _key) {
    byte key = -1;
    switch (_key) {
    case 2:
      key = 0;
      break;
    case 4:
      key = 1;
      break;
    case 8:
      key = 2;
      break;
    case 16:
      key = 3;
      break;
    case 32:
      key = 4;
      break;
    case 64:
      key = 5;
      break;
    case 128:
      key = 6;
      break;
    case 256:
      key = 7;
      break;
    case 512:
      key = 8;
      break;
    case 4096:
      key = 9;
      break;
    case 8192:
      key = 12;
      break;
    case 16384:
      key = 10;
      break;
    case 32768:
      key = 11;
    }
    return key;
  }

  public byte getFullKey() {
    byte key = -1;
    switch (this.curKeyDownState) {
    case 1:
      key = 9;
      break;
    case 2:
      key = 0;
      break;
    case 4:
      key = 1;
      break;
    case 8:
      key = 2;
      break;
    case 16:
      key = 3;
      break;
    case 32:
      key = 4;
      break;
    case 64:
      key = 5;
      break;
    case 128:
      key = 6;
      break;
    case 256:
      key = 7;
      break;
    case 512:
      key = 8;
      break;
    case 1024:
      key = 11;
      break;
    case 2048:
      key = 10;
    }
    return key;
  }

  public int getIntShortcutKey(byte _key) {
    int key = -1;
    switch (_key) {
    case 0:
      key = 2;
      break;
    case 1:
      key = 4;
      break;
    case 2:
      key = 8;
      break;
    case 3:
      key = 16;
      break;
    case 4:
      key = 32;
      break;
    case 5:
      key = 64;
      break;
    case 6:
      key = 128;
      break;
    case 7:
      key = 256;
      break;
    case 8:
      key = 512;
      break;
    case 9:
      key = 4096;
      break;
    case 10:
      key = 16384;
      break;
    case 11:
      key = 32768;
      break;
    case 12:
      key = 8192;
    }
    return key;
  }

  public byte checkKeyPress() {
    if (this.IsKeyHold(4096)) {
      return 9;
    } else if (this.IsKeyHold(16384)) {
      return 10;
    } else if (this.IsKeyHold(32768)) {
      return 11;
    } else if (this.IsKeyHold(8192)) {
      return 12;
    } else if (this.IsKeyHold(2)) {
      return 0;
    } else if (this.IsKeyHold(4)) {
      return 1;
    } else if (this.IsKeyHold(8)) {
      return 2;
    } else if (this.IsKeyHold(16)) {
      return 3;
    } else if (this.IsKeyHold(32)) {
      return 4;
    } else if (this.IsKeyHold(64)) {
      return 5;
    } else if (this.IsKeyHold(128)) {
      return 6;
    } else if (this.IsKeyHold(256)) {
      return 7;
    } else {
      return (byte)(this.IsKeyHold(512) ? 8 : -1);
    }
  }

  public byte checkKeyDown() {
    if (this.isKeyDown(4096)) {
      return 9;
    } else if (this.isKeyDown(16384)) {
      return 10;
    } else if (this.isKeyDown(32768)) {
      return 11;
    } else if (this.isKeyDown(8192)) {
      return 12;
    } else if (this.isKeyDown(2)) {
      return 0;
    } else if (this.isKeyDown(4)) {
      return 1;
    } else if (this.isKeyDown(8)) {
      return 2;
    } else if (this.isKeyDown(16)) {
      return 3;
    } else if (this.isKeyDown(32)) {
      return 4;
    } else if (this.isKeyDown(64)) {
      return 5;
    } else if (this.isKeyDown(128)) {
      return 6;
    } else if (this.isKeyDown(256)) {
      return 7;
    } else {
      return (byte)(this.isKeyDown(512) ? 8 : -1);
    }
  }

  public byte getKeyShortcut() {
    byte key = -1;
    switch (this.curKeyDownState) {
    case 1:
      key = 0;
      break;
    case 2:
      key = 1;
      break;
    case 4:
      key = 2;
      break;
    case 8:
      key = 3;
      break;
    case 16:
      key = 4;
      break;
    case 32:
      key = 5;
      break;
    case 64:
      key = 6;
      break;
    case 128:
      key = 7;
      break;
    case 256:
      key = 8;
      break;
    case 512:
      key = 9;
    }
    return key;
  }

  public boolean isKeyDown() {
    return this.curKeyDownState != 0;
  }

  public boolean isKeyRelease() {
    return this.curKeyReleaseState != 0;
  }

  public void drawSoftkey(Graphics g, byte _wordtype, byte _wordL, byte _wordR, boolean _type) {
    if (_type && common.UiSkin.enabled() && hideSoftFrame == frameCount) return;   // man tu ve dau X, cham thang vao lua chon
    if (_type && common.UiSkin.enabled()) {
      // nut Xac Nhan / Tro Ve kieu moi: nut vang to, de bam
      int h = Macro.FONTHEIGHT + 8;
      // Nut o 2 goc duoi: lui vao trong (tranh goc bo tron cua dien thoai) va nhich len khoi thanh vuot cua Android
      int edge = Math.max(SOFT_EDGE_MIN, Macro.SCREEN_WIDTH / 30);
      int y = Macro.SCREEN_HEIGHT - h - SOFT_LIFT;
      int wl = 0, wr = 0;
      // Chi dat nut giua man theo popup trong dung khung hinh popup goi anchorSoftkeys. Truoc day con giu
      // them 2 khung hinh (~0.25 giay) sau khi popup dong: 2 nut cua cua so chinh hien o giua roi moi nhay ve goc.
      boolean anch = common.UiSkin.enabled() && frameCount == softAnchorFrame;
      if (anch) {
        y = softAnchorY;
      } else {
        softAnchorFrame = -10;   // popup da dong: vung cham cua nut tro lai goc ngay
        softL = softR = null;
      }
      centerL = null;
      boolean rHidden = _wordR == 2 && !anch;   // Tro Ve da thanh dau X -> nut chuc nang dat giua, to ro
      // APK: da dong bang thong tin do (dau X / cham ra ngoai) -> khong hien nut Thao Tac to o day man
      if (rHidden && common.PopupDialog.dismissed && frameCount - common.PopupDialog.richFrame > 2 && softPaneFrame != frameCount) _wordL = 100;
      // Rubi: bo han phim cung "Thao Tac" o day man (moi man): thao tac nam trong bang thong tin khi cham o / cham dong
      if (!anch && (hideSoftLFrame == frameCount || (rHidden && _wordL == 4)) && frameCount - common.PopupDialog.richFrame > 2 && softPaneFrame != frameCount) _wordL = 100;   // man cham thang vao o la thao tac: khong hien nut Thao Tac
      if (_wordL != 100) {
        String lt = softLabelFrame == frameCount && softLabelL != null ? softLabelL : Pram.STR_RIGHTLEFT_KEY_WORDS[_wordL];
        wl = Math.max(rHidden ? 150 : 92, Macro.font.stringWidth(lt) + 28);
        int lx = anch ? (_wordR == 100 ? softAnchorCX - wl / 2 : softAnchorCX - SOFT_GAP / 2 - wl) : rHidden ? (Macro.SCREEN_WIDTH - wl) / 2 : edge;
        if (rHidden && !anch) {
          // nut chuc nang giua day man (Thao Tac / Tim Kiem...): nam gon trong dai duoi cung, duoi vach ke chan khung
          h = Macro.FONTHEIGHT + 4;
          y = Macro.SCREEN_HEIGHT - h - 5;
          if (softPaneFrame == frameCount) {
            // man co khung mo ta (cua hang): nut nam trong khung, goc duoi phai
            wl = Math.max(92, Macro.font.stringWidth(lt) + 28);
            lx = softPaneRX - wl - 8;
            y = softPaneBY - h - 6;
          }
        }
        if (rHidden && frameCount - common.PopupDialog.richFrame <= 2) {
          // dang hien bang chi tiet do: nut nho dat sat canh bang (ben phai, khong du cho thi ben trai), khong bi che
          int[] r = common.PopupDialog.richRect;
          wl = Math.max(92, Macro.font.stringWidth(lt) + 28);
          // Rubi: nut nam trong bang, goc duoi phai (bang da chua cho o chan, duoi vach ke)
          h = Macro.FONTHEIGHT + 4;
          lx = common.PopupDialog.richFoot[0] - wl - 10;
          y = common.PopupDialog.richFoot[1] - h - 7;
          common.PopupDialog.richBtnFrame = frameCount;
          common.PopupDialog.richBtnLabel = lt;   // bang ve sau softkey: nut do bang tu ve len tren
          common.PopupDialog.richBtnRect[0] = lx; common.PopupDialog.richBtnRect[1] = y;
          common.PopupDialog.richBtnRect[2] = wl; common.PopupDialog.richBtnRect[3] = h;
        } else
        common.UiSkin.goldButton(lx, y, wl, h, lt, this.buttonLeftFlash != 0);
        if (anch) softL = new int[] { lx, y, wl, h };
        else if (rHidden) centerL = new int[] { lx, y, wl, h };
      }
      closeX = null;
      if (_wordR == 2 && !anch && frameCount - common.UiSkin.ownCloseFrame > 2) {
        // kieu game dien thoai: "Tro Ve" thanh dau X nho o goc tren ben phai man
        closeX = common.UiSkin.closeSpot();
        common.UiSkin.softClose = true;
        common.UiSkin.closeButton(closeX[0], closeX[1], closeX[2]);
        common.UiSkin.softClose = false;
      } else if (_wordR != 100 && !(_wordR == 2 && !anch)) {
        String rt = softLabelRFrame == frameCount && softLabelRText != null ? softLabelRText : Pram.STR_RIGHTLEFT_KEY_WORDS[_wordR];
        wr = Math.max(92, Macro.font.stringWidth(rt) + 28);
        int rx = anch ? (_wordL != 100 ? softAnchorCX + SOFT_GAP / 2 : softAnchorCX - wr / 2) : Macro.SCREEN_WIDTH - edge - wr;
        common.UiSkin.goldButton(rx, y, wr, h, rt, this.buttonRightFlash != 0);
        if (anch) softR = new int[] { rx, y, wr, h };
      }
      if (anch && _wordL == 100) softL = null;
      if (anch && _wordR == 100) softR = null;
      if (_wordL != 100 || _wordR != 100) {
        // GIU NGUYEN pointer_LRKeyW/H: hop thoai nho (PointerDwonSoftKey_Left1/Right1) dung chung 2 so nay,
        // noi rong ra thi vung Xac Nhan phu len nut Tro Ve cua hop thoai (da gay bam nham nang cap ky nang).
        this.setPointerLRkey(Math.max(wl, wr) + 12, h + 10);
        // vung cham rieng cho 2 nut goc: tinh tu goc man, phu khoang le + nut + mot chut phia tren
        softCornerW = edge + Math.max(wl, wr) + 20;
        softCornerH = h + SOFT_LIFT + 16;
      }
      return;
    }
    if (_type) {
      short _bottonW_L = 0;
      short _bottonW_R = 0;
      short _bottonH = (short)(Macro.FONTHEIGHT + 6);
      short _WordY = (short)(Macro.SCREEN_HEIGHT - _bottonH - 7);
      if (_wordL != 100) {
        _bottonW_L = (short) Macro.font.stringWidth(Pram.STR_RIGHTLEFT_KEY_WORDS[_wordL] + 10);
        short _WordX_L = 10;
        DrawBase.drawBox(_WordX_L, _WordY, _bottonW_L, _bottonH, this.buttonLeftFlash == 0 ? new int[] {
          IDefines.UI_THEME_WINE,
          IDefines.UI_THEME_PANEL_DARK,
          IDefines.UI_THEME_PANEL
        }: new int[] {
          IDefines.UI_THEME_GOLD,
          IDefines.UI_THEME_PANEL_DARK
        },
        true);
        DrawBase.drawString(Pram.STR_RIGHTLEFT_KEY_WORDS[_wordL], _WordX_L + 8, _WordY + (_bottonH - Macro.FONTHEIGHT) / 2, IDefines.UI_THEME_TEXT, 20);
      }
      if (_wordR != 100) {
        _bottonW_R = (short) Macro.font.stringWidth(Pram.STR_RIGHTLEFT_KEY_WORDS[_wordR] + 10);
        short _WordX_R = (short)(Macro.SCREEN_WIDTH - 10 - _bottonW_R);
        DrawBase.drawBox(_WordX_R, _WordY, _bottonW_R, _bottonH, this.buttonRightFlash == 0 ? new int[] {
          IDefines.UI_THEME_WINE,
          IDefines.UI_THEME_PANEL_DARK,
          IDefines.UI_THEME_PANEL
        }: new int[] {
          IDefines.UI_THEME_GOLD,
          IDefines.UI_THEME_PANEL_DARK
        },
        true);
        DrawBase.drawString(Pram.STR_RIGHTLEFT_KEY_WORDS[_wordR], _WordX_R + 8, _WordY + (_bottonH - Macro.FONTHEIGHT) / 2, IDefines.UI_THEME_TEXT, 20);
      }
      if (_wordL != 100 || _wordR != 100) {
        int _bottonW = Math.max(_bottonW_L, _bottonW_R);
        this.setPointerLRkey(_bottonW + 12, _bottonH + 10);
      }
    }
  }

  public void drawSoftkey2(Graphics g, byte _wordtype, byte _wordL, byte _wordR, boolean _type, int x, int y, int w) {
    //CANGOTERROR
    if (_type && common.UiSkin.enabled()) {
      // hop xac nhan kieu moi: 2 nut vang to o giua day hop (thay 2 chu nho vien do kieu phim cung)
      if (_wordR == 2) softLabelR(Pram.STR_BUTTON_CANCEL);
      anchorSoftkeys(x + w / 2, y - 8);
      this.drawSoftkey(g, _wordtype, _wordL, _wordR, true);
      return;
    }
    if (_type) {
      this._bottonY = y - 2;
      this.setPointerLRkey(w / 2, Macro.FONTHEIGHT + 4);
      short _WordY = (short)(this._bottonY + 2);
      if (_wordL != 100) {
        this._bottonX_L = x + 3;
        int _WordX_L = (short)(this._bottonX_L + 4);
        DrawBase.drawBox(this._bottonX_L, this._bottonY, Macro.font.stringWidth(Pram.STR_RIGHTLEFT_KEY_WORDS[_wordL]) + 9, Macro.FONTHEIGHT + 2, new int[] {
          IDefines.UI_THEME_WINE,
          IDefines.UI_THEME_PANEL_DARK,
          IDefines.UI_THEME_PANEL
        },
        true);
        DrawBase.drawString(Pram.STR_RIGHTLEFT_KEY_WORDS[_wordL], _WordX_L + 1, _WordY - 1, IDefines.UI_THEME_TEXT, 20);
      }
      if (_wordR != 100) {
        this._bottonX_R = x + w - Macro.font.stringWidth(Pram.STR_RIGHTLEFT_KEY_WORDS[_wordR]) - 12;
        short _WordX_R = (short)(this._bottonX_R + 4);
        DrawBase.drawBox(this._bottonX_R, this._bottonY, Macro.font.stringWidth(Pram.STR_RIGHTLEFT_KEY_WORDS[_wordR]) + 9, Macro.FONTHEIGHT + 2, new int[] {
          IDefines.UI_THEME_WINE,
          IDefines.UI_THEME_PANEL_DARK,
          IDefines.UI_THEME_PANEL
        },
        true);
        DrawBase.drawString(Pram.STR_RIGHTLEFT_KEY_WORDS[_wordR], _WordX_R + 1, _WordY - 1, IDefines.UI_THEME_TEXT, 20);
      }
    }
  }

  public void drawCueRect(Graphics g, int _w, int _h) {
    //CANGOTERROR
    //8537383, 16776433, 16765114, 12424807
    short _tempx0 = (short)((Macro.SCREEN_WIDTH - _w) / 2);
    short _tempy = (short)((Macro.SCREEN_HEIGHT - _h) / 2);
    DrawBase.drawBoxInMenu(_tempx0, _tempy, _w, _h, new int[] {
      78678,
      3577293,
      144471,
      1067115,
      13098726
    },
    true, (byte) 1);
  }

  public void drawCueRect(Graphics g, int _y, int _w, int _h) {
    //CANGOTERROR
    //8537383, 16776433, 16765114, 12424807
    short _tempx0 = (short)((Macro.SCREEN_WIDTH - _w) / 2);
    short _tempy = (short) _y;
    DrawBase.drawBoxInMenu(_tempx0, _tempy, _w, _h, new int[] {
      78678,
      3577293,
      144471,
      1067115,
      13098726
    },
    true, (byte) 1);
  }

  public void setFullSeeSpoolr(Graphics g, int _maxh, int _length, int _move) {
    if (_maxh >= _length) {
      this.blnSpoolr = false;
    } else {
      this.blnSpoolr = true;
      short _startY = (short)(Macro.FONTHEIGHT + 5 + 13);
      short _endY = (short)(Macro.SCREEN_HEIGHT - 17 - 3 - 13);
      this.shtSpoolrX = (short)(Macro.SCREEN_WIDTH - 12);
      this.shtSpoolrSY = _startY;
      this.shtSpoolrEY = _endY;
      this.shtSpoolrTH = (short)(_endY - _startY - 20);
      this.shtSpoolrBH = (short)(this.shtSpoolrTH * _maxh / _length);
      this.shtSpoolrBY = (short)(_move * (this.shtSpoolrTH - this.shtSpoolrBH) / (_length - _maxh));
      this.drawScrollFrame(this.shtSpoolrX, _startY, _endY, (short)(this.shtSpoolrBH - 1), this.shtSpoolrBY);
    }
  }

  public void setOptionSpoolr(Graphics g, int _x, int _startY, int _endY, int _maxh, int _length, int _move, boolean _type) {
    if (_maxh >= _length) {
      this.blnSpoolr = false;
    } else {
      this.blnSpoolr = true;
      this.shtSpoolrX = (short) _x;
      this.shtSpoolrSY = (short) _startY;
      this.shtSpoolrEY = (short) _endY;
      this.shtSpoolrTH = (short)(_endY - _startY - 20);
      short _blockH = (short)(this.shtSpoolrTH * _maxh / _length);
      short _tempH = (short)(this.shtSpoolrTH - _blockH);
      short _Y = (short)((_length - 1) * _tempH / _length);
      this.shtSpoolrBH = (short)(this.shtSpoolrTH - _Y - 1);
      this.shtSpoolrBY = (short)(_move * _tempH / _length);
      this.drawScrollFrame((short) _x, (short) _startY, (short) _endY, this.shtSpoolrBH, this.shtSpoolrBY);
    }
  }

  private void drawScrollFrame(short _startDrawX, short _startDrawY, short _endDrawY, short _blockH, short _blockY) {
    if (common.UiSkin.enabled()) return;   // APK cam ung: keo de cuon, khong ve thanh cuon mui ten
    byte arrowhead_width = ScrollText.arrowhead_width;
    byte arrowhead_height = ScrollText.arrowhead_height;
    int height = _endDrawY - _startDrawY;
    int StartY = _startDrawY - 2;
    ScrollText.arrowhead.drawAnimationFrame(gameG, 0, 0, _startDrawX, StartY + (arrowhead_height >> 1) + arrowhead_height);
    ScrollText.arrowhead.drawAnimationFrame(gameG, 0, 1, _startDrawX, StartY + height - arrowhead_height);
    DrawBase.drawBox(_startDrawX - (arrowhead_width - 4 >> 1) - 1, StartY + (arrowhead_height >> 1) + arrowhead_height, arrowhead_width - 2, height - (arrowhead_height >> 1) - (arrowhead_height << 1), new int[] {
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL
    },
    true);
    DrawBase.drawBox(_startDrawX - (arrowhead_width - 4 >> 1), StartY + 6 + _blockY + arrowhead_height, arrowhead_width - 4, _blockH - (arrowhead_height << 1) + arrowhead_width, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL,
      IDefines.UI_THEME_BACKGROUND
    },
    true);
  }

  public void addInformation(String _str, int _y, int _colour) {
    this.frameY = _y;
    this.fontcolour = _colour;
    this.addInformation(_str);
  }

  public void addInformation(String _str, int _colour) {
    this.fontcolour = _colour;
    this.addInformation(_str);
  }

  public void addInformation(String _str) {
    DCanvas.cInformation cf = new DCanvas.cInformation((DCanvas.cInformation) null);
    cf.fontcolour = 16642234;
    cf.strInfo = new String[_str.length()];
    this.MaxShowWidth = (short)(Macro.SCREEN_WIDTH - 24 - (Macro.FONTW << 1));
    cf.strInfo = StringManager.wenZi(_str, this.MaxShowWidth);
    this.fontwidtharray = new int[_str.length()];
    for (int i = 0; i < cf.strInfo.length; ++i) {
      this.fontwidtharray[i] = Macro.font.stringWidth(cf.strInfo[i]);
    }
    if (Common.Max(this.fontwidtharray) <= this.MaxShowWidth) {
      cf.shtDrawx = (short)(Macro.SCREEN_WIDTH - Common.Max(this.fontwidtharray) >> 1);
      cf.frameW = Common.Max(this.fontwidtharray);
    } else {
      cf.shtDrawx = (short)(Macro.SCREEN_WIDTH - this.MaxShowWidth >> 1);
      cf.frameW = (byte)(Macro.SCREEN_WIDTH - this.MaxShowWidth >> 1);
    }
    cf.shtDrawy = this.frameY == 0 ? (short)(Macro.SCREEN_HEIGHT / 3) : this.frameY;
    cf.frameH = (short)(cf.strInfo.length * Macro.FONTHEIGHT);
    cf.bytTime = 30;
    if (this.vInformation == null) {
      this.vInformation = new Vector(1, 1);
    }
    this.vInformation.addElement(cf);
  }

  private void drawWarnFrame() {
    //CANGOTERROR
    //6494722, 16777215, 16763066, 11370322
    synchronized(this.vInformation) {
      int posYOff = 0;
      for (int i = 0; i < Math.min(this.vInformation.size(), 3); ++i) {
        DCanvas.cInformation cf = (DCanvas.cInformation) this.vInformation.elementAt(i);
        DrawBase.drawBoxInMenu(cf.shtDrawx - (Macro.FONTW >> 1), cf.shtDrawy - 4 + posYOff, cf.frameW + Macro.FONTW, cf.frameH + 8, new int[] {
          7220,
          14873343,
          5549025
        },
        true, (byte) 1);
        for (byte j = 0; j < cf.strInfo.length; ++j) {
          DrawBase.drawString(cf.strInfo[j], cf.shtDrawx, cf.shtDrawy + j * Macro.FONTHEIGHT + posYOff, cf.fontcolour, 20);
        }
        posYOff += cf.frameH + 8 + 2;
      }
    }
  }

  public void setPointerLRkey(int i, int j) {
    this.pointer_LRKeyW = i;
    this.pointer_LRKeyH = j;
  }

  public int getLRKeyW() {
    return this.pointer_LRKeyW;
  }

  // ---- nut Xac Nhan / Tro Ve dat sat duoi popup (popup goi anchorSoftkeys moi khung hinh) ----
  public static final int SOFT_GAP = 60;   // khoang cach 2 nut giua popup (24 cu: dinh sat nhau)
  private static int softAnchorCX, softAnchorY;
  /** Le toi thieu tu mep trai/phai va khoang nhich len tu day man cho 2 nut goc duoi (don vi toa do logic). */
  private static final int SOFT_EDGE_MIN = 30, SOFT_LIFT = 14;
  private static int softCornerW, softCornerH;
  private static long softAnchorFrame = -10;
  private static int[] softL, softR;
  /** dau X thay nut "Tro Ve" (goc tren phai): {x, y, canh}; null = khong co */
  private static int[] closeX;
  /** nut chuc nang dat giua day man khi Tro Ve da thanh dau X */
  private static int[] centerL;

  /** Diem cham co nam tren nut chuc nang giua (vd Thao Tac canh bang do) khong. */
  public static boolean onCenterKey(int px, int py) {
    int[] c = centerL;
    return c != null && px >= c[0] && px < c[0] + c[2] && py >= c[1] && py < c[1] + c[3];
  }
  /** Man dat nhan rieng cho nut trai trong khung hinh nay (vd "Nhận nhiệm vụ") */
  public static String softLabelL;
  public static long softLabelFrame = -10;
  public static long hideSoftFrame = -10;
  public static long hideSoftLFrame = -10;
  /** Man co khung mo ta tu khai bao cho dat nut Thao Tac ben trong (goc duoi phai). */
  public static long softPaneFrame = -10;
  public static int softPaneRX, softPaneBY;
  /** Popup tu ve dau X (x, y, canh) thay 2 nut: an ca hang nut mem trong khung hinh nay, dau X = phim phai. */
  public static void closeOnly(int x, int y, int s) {
    common.UiSkin.softClose = true;
    common.UiSkin.closeButton(x, y, s);
    common.UiSkin.softClose = false;
    softRect(true, 0, 0, 0, 0);
    softRect(false, x - 10, y - 8, s + 20, s + 16);
    hideSoftFrame = frameCount;
  }
  private static String softLabelRText;
  private static long softLabelRFrame = -10;
  /** nhan rieng cho nut phai trong khung hinh nay (vd "Hủy Bỏ" cho hop xac nhan) */
  public static void softLabelR(String t) { softLabelRText = t; softLabelRFrame = frameCount; }
  public static void labelLeft(String t) { softLabelL = t; softLabelFrame = frameCount; }

  /** Popup dat 2 nut giua theo cx, mep tren y (chi co hieu luc trong khung hinh hien tai). */
  public static void anchorSoftkeys(int cx, int y) {
    softAnchorCX = cx; softAnchorY = y; softAnchorFrame = frameCount;
    hideSoftFrame = -10;   // hop thoai ve sau man chinh: man ben duoi da xin an nut thi hop van phai co Xac Nhan / Huy
  }

  /** Man tu ve nut mem (vd dang nhap): dang ky vung bam de cham dung cho nut. */
  public static void softRect(boolean left, int x, int y, int w, int h) {
    softAnchorFrame = frameCount;
    int[] r = w > 0 ? new int[] { x, y, w, h } : null;
    if (left) softL = r; else softR = r;
  }

  private static boolean softAnchored() {
    return common.UiSkin.enabled() && frameCount - softAnchorFrame <= 2;
  }

  public boolean PointerDwonSoftKey_Left() {
    if (centerL != null && common.UiSkin.enabled() && !softAnchored()) return this.IsPointerDown(centerL[0] - 10, centerL[1] - 8, centerL[2] + 20, centerL[3] + 16);
    if (softAnchored()) return softL != null && this.IsPointerDown(softL[0] - 10, softL[1] - 6, softL[2] + 20, softL[3] + 16);
    if (softCornerW > 0 && common.UiSkin.enabled()) return this.IsPointerDown(0, Macro.SCREEN_HEIGHT - softCornerH, softCornerW, softCornerH);
    return this.IsPointerDown(0, Macro.SCREEN_HEIGHT - this.pointer_LRKeyH, this.pointer_LRKeyW, this.pointer_LRKeyH);
  }

  public boolean PointerDwonSoftKey_Right() {
    if (closeX != null && common.UiSkin.enabled() && !softAnchored()) return this.IsPointerDown(closeX[0] - 12, closeX[1] - 6, closeX[2] + 18, closeX[2] + 16);
    if (softAnchored()) return softR != null && this.IsPointerDown(softR[0] - 10, softR[1] - 6, softR[2] + 20, softR[3] + 16);
    if (softCornerW > 0 && common.UiSkin.enabled()) return this.IsPointerDown(Macro.SCREEN_WIDTH - softCornerW, Macro.SCREEN_HEIGHT - softCornerH, softCornerW, softCornerH);
    return this.IsPointerDown(Macro.SCREEN_WIDTH - this.pointer_LRKeyW, Macro.SCREEN_HEIGHT - this.pointer_LRKeyH, this.pointer_LRKeyW, this.pointer_LRKeyH);
  }

  public boolean IsPointerDownOutSideFrame(int x, int y, int w, int h) {
    if (!this.blsTouchEvent || (this.CurPressedX <= 0 || this.CurPressedX >= x) && (this.CurPressedX <= x + w || this.CurPressedX >= Macro.SCREEN_WIDTH) && (this.CurPressedY >= y || this.CurPressedY <= 0) && (this.CurPressedY >= Macro.SCREEN_HEIGHT || this.CurPressedY <= y + h)) {
      return false;
    } else {
      this.blsTouchEvent = false;
      return true;
    }
  }

  public boolean PointerDwonSoftKey_Left1() {
    if (softAnchored()) return softL != null && this.IsPointerDown(softL[0] - 10, softL[1] - 6, softL[2] + 20, softL[3] + 16);
    return this.IsPointerDown(this._bottonX_L, this._bottonY, this.pointer_LRKeyW, this.pointer_LRKeyH);
  }

  public boolean PointerDwonSoftKey_Right1() {
    if (softAnchored()) return softR != null && this.IsPointerDown(softR[0] - 10, softR[1] - 6, softR[2] + 20, softR[3] + 16);
    return this.IsPointerDown(Macro.SCREEN_WIDTH - this.pointer_LRKeyW - this._bottonX_L, this._bottonY, this.pointer_LRKeyW, this.pointer_LRKeyH);
  }

  public void clearScreen() {
    DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
  }

  public void updateMoveKey() {
    this.intMoveKey = new int[4];
    byte[] _bytDrawKeyIndex = new byte[9];
    int[] _index = new int[] {
      2,
      4,
      8,
      16,
      32,
      64,
      128,
      256,
      512,
      4096,
      16384,
      32768,
      8192
    };
    byte i;
    for (i = 0; i < 13; ++i) {
      boolean b = false;
      if (Param.getInstance().intShortcutKeys[i][4] == 1) {
        if (Param.getInstance().intShortcutKeys[i][0] == 1) {
          this.intMoveKey[0] = _index[i];
          b = true;
        } else if (Param.getInstance().intShortcutKeys[i][0] == 2) {
          this.intMoveKey[1] = _index[i];
          b = true;
        } else if (Param.getInstance().intShortcutKeys[i][0] == 3) {
          this.intMoveKey[2] = _index[i];
          b = true;
        } else if (Param.getInstance().intShortcutKeys[i][0] == 4) {
          this.intMoveKey[3] = _index[i];
          b = true;
        }
      }
      if (i < 9) {
        if (!b) {
          _bytDrawKeyIndex[i] = i;
        } else {
          _bytDrawKeyIndex[i] = -1;
        }
      }
    }
    i = 0;
    for (i = 0; i < 9; ++i) {
      if (_bytDrawKeyIndex[i] == -1) {
        while (i < 4) {
          if (Param.getInstance().intShortcutKeys[i + 9][0] != 1 && Param.getInstance().intShortcutKeys[i + 9][0] != 4 && Param.getInstance().intShortcutKeys[i + 9][0] != 2 && Param.getInstance().intShortcutKeys[i + 9][0] != 3) {
            _bytDrawKeyIndex[i] = (byte)(i + 9); ++i;
            break;
          }++i;
        }
      }
    }
    this.bytDrawKeyIndex = _bytDrawKeyIndex;
  }

  public void drawmenuBack(Graphics g, int _strlength, int _recth, int _move, int _maxh) {
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
    this.setOptionSpoolr(g, Macro.SCREEN_WIDTH - 12, _recth + 16, Macro.SCREEN_HEIGHT - 35, _maxh, _strlength, _move, false);
  }

  public void drawFullSee(Graphics g, String _title, int _color, int _length, int _move, int _max) {
    this.drawmenuBack(g, 0, Macro.FONTHEIGHT, _move, _max);
    g.setColor(_color);
    g.drawString(_title, Macro.SCREEN_WIDTH / 2, 10, 17);
    this.setFullSeeSpoolr(g, _max, _length, _move);
  }

  public void drawTitleFullsee(Graphics g, String _title, int _color, int _length, int _move, int _max) {
    this.drawTileTextBG(g, _title);
    this.setOptionSpoolr(g, Macro.SCREEN_WIDTH - 12, Macro.FONTHEIGHT + 16, Macro.SCREEN_HEIGHT - 35, _max, 0, _move, false);
    g.setColor(_color);
    this.setFullSeeSpoolr(g, _max, _length, _move);
  }

  public void drawTileTextBG(Graphics g, String _title) {
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
    int framePosX = 0;
    int framePosY = 38;
    int frameW = Macro.SCREEN_WIDTH;
    int frameH = Macro.SCREEN_HEIGHT - framePosY - 31;
    LayoutStyle.getInstance().drawEarBox(g, _title, IDefines.GLOBAL_UI_MAIN_FONT_COLOUR_BROWN, IDefines.GLOBAL_UI_MAIN_TITLEBOX_X, 0, IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH, 30);
    LayoutStyle.getInstance().drawBeforeBackGround(framePosX, framePosY, frameW, frameH, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_WINE,
      IDefines.UI_THEME_PANEL
    });
  }

  public void showNotify() {}

  public void hideNotify() {}

  public boolean isRoleDefaultPartExist() {
    return Param.intRoleDefaultParts != null && Param.intRoleDefaultParts[0] != null && Param.intRoleDefaultParts[0][15] != null;
  }

  public void initRoleDefaultPart() {
    if (Param.intRoleDefaultParts == null) {
      Param.intRoleDefaultParts = new int[2][2][IRoleDefine.ROLE_DEFUALT_PARTS.length][2];
    }
    for (int cIndex = 0; cIndex < 2; ++cIndex) {
      for (int mIndex = 0; mIndex < 2; ++mIndex) {
        for (int pIndex = 0; pIndex < IRoleDefine.ROLE_DEFUALT_PARTS.length; ++pIndex) {
          Param.intRoleDefaultParts[cIndex][mIndex][pIndex][0] = -1;
          Param.intRoleDefaultParts[cIndex][mIndex][pIndex][1] = -1;
        }
      }
    }
  }

  public void readRoleDefaultPart(DataInputStream dis) throws IOException {
    byte countryCount = dis.readByte();
    for (int cIndex = 0; cIndex < 4; ++cIndex) {
      byte male = (byte)(dis.readByte() - 1);
      byte country = (byte)(dis.readByte() - 1);
      for (int pIndex = 0; pIndex < IRoleDefine.ROLE_DEFUALT_PARTS.length; ++pIndex) {
        Param.intRoleDefaultParts[country][male][pIndex][0] = dis.readShort();
        Param.intRoleDefaultParts[country][male][pIndex][1] = dis.readShort();
      }
    }
  }

  public void setCreateRole(ORPlayer player) {
    if (player != null) {
      for (int partIndex = 0; partIndex < IRoleDefine.ROLE_DEFUALT_PARTS.length; ++partIndex) {
        int partId = IRoleDefine.ROLE_DEFUALT_PARTS[partIndex];
        player.addRoleRes((short) partId, (short) Param.intRoleDefaultParts[player.bytCountry - 1][player.bytIsMale - 1][partIndex][0], (short) Param.intRoleDefaultParts[player.bytCountry - 1][player.bytIsMale - 1][partIndex][1]);
      }
    }
  }

  public void initRoleFoundationPart() {
    int roleOcc = 5;
    if (Param.intRoleFoundationtParts == null) {
      Param.intRoleFoundationtParts = new int[roleOcc][IRoleDefine.ROLE_FOUNDATION_PARTS.length][2];
    }
    for (int cIndex = 0; cIndex < roleOcc; ++cIndex) {
      for (int pIndex = 0; pIndex < IRoleDefine.ROLE_FOUNDATION_PARTS.length; ++pIndex) {
        Param.intRoleFoundationtParts[cIndex][pIndex][0] = -1;
        Param.intRoleFoundationtParts[cIndex][pIndex][1] = -1;
      }
    }
  }

  public void readRoleFoundationPart(DataInputStream dis) throws IOException {
    int roleOcc = dis.readByte();
    for (int cIndex = 0; cIndex < roleOcc; ++cIndex) {
      int roleOccType = dis.readByte();
      for (int pIndex = 0; pIndex < IRoleDefine.ROLE_FOUNDATION_PARTS.length; ++pIndex) {
        Param.intRoleFoundationtParts[roleOccType - 1][pIndex][0] = dis.readShort();
        Param.intRoleFoundationtParts[roleOccType - 1][pIndex][1] = dis.readShort();
        if (IRoleDefine.ROLE_FOUNDATION_PARTS[pIndex] == -1 || IRoleDefine.ROLE_FOUNDATION_PARTS[pIndex] == 2) {
          dis.readByte();
        }
      }
    }
  }

  public void setFoundationRole(ORPlayer player) {
    if (player != null) {
      for (int partIndex = 0; partIndex < IRoleDefine.ROLE_FOUNDATION_PARTS.length; ++partIndex) {
        int partId = IRoleDefine.ROLE_FOUNDATION_PARTS[partIndex];
        player.addRoleRes((short) partId, (short) Param.intRoleFoundationtParts[player.bytOccupation - 1][partIndex][0], (short) Param.intRoleFoundationtParts[player.bytOccupation - 1][partIndex][1]);
      }
    }
  }

  public String[] getResConfigAt(short elementIndex) {
    if (elementIndex >= 0 && elementIndex < IResConfig.RES_CONFIG.length) {
      return IResConfig.RES_CONFIG[elementIndex];
    } else {
      DebugFrame.getInstance().logIn("Error!! 获取资源列表参数错误");
      return null;
    }
  }

  private class cInformation {
    String[] strInfo;
    byte bytTime;
    short shtDrawx;
    int shtDrawy;
    int frameH;
    int frameW;
    int fontcolour;

    private cInformation() {}

    cInformation(DCanvas.cInformation var2) {
      this();
    }
  }
}