package base;

import common.DrawBase;
import common.ScrollText;
import face.CueUI;
import face.DialogUI;
import face.FullInfo;
import face.GameUI;
import face.HandleUI;
import face.LandUI;
import face.LoadingUI;
import face.MenuUI;
import face.SystemMenuUI;
import game.CMidlet;
import java.util.Hashtable;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Image;
import means.ImageManager;
import means.QSpriteData;
import means.Rms;
import model.Map;
import model.ORPMe;
import model.ResPoolFactory;
import model.ResPoolLevelFunction;
import network.FakeServer;
import network.NetManager;
import network.NetParse;
import network.NetSend;

public class GameControl {

  public QSpriteData m_data = new QSpriteData();
  public static Image spriteImg = null;
  public static String pathImg = "";
  private static GameControl con;
  public byte[] bytGamePaint = new byte[1];
  public static boolean blnIsRun;
  public boolean isPhone;

  private GameControl() {
    con = this;
  }

  public static GameControl getInstance() {
    if (con == null) {
      con = new GameControl();
    }
    return con;
  }

  public void CreateState(byte _state) {
    try {
      DCanvas.getInstance().clearKey();
      DCanvas.getInstance().clearPointerKey();
      switch (_state) {
      case 1:
        DCanvas.getInstance().UGameMain = new LandUI();
        DCanvas.getInstance().UGameMain.init();
        this.setGameState(_state);
        this.setFocus();
        break;
      case 2:
        DCanvas.getInstance().setPanel(false);
        DCanvas.getInstance().UGameMain = new GameUI();
        DCanvas.getInstance().UGameMain.init();
        ResPoolFactory.getInstance().ClearPool(3);
        ResPoolFactory.getInstance().ClearPool(4);
        ResPoolFactory.getInstance().ClearPool(7);
        ResPoolFactory.getInstance().ClearPool(5);
        ResPoolFactory.getInstance().ClearPool(6);
        ResPoolLevelFunction.getInstance().cleanAllLevelFunctionData();
        this.setGameState(_state);
        this.setFocus();
        break;
      case 3:
      case 9:
        {
          // gan UMenu truoc khi bat khung giua: luong ve khong tat khung (UMenu == null) giua chung
          MenuUI _m = new MenuUI();
          DCanvas.getInstance().UMenu = _m;
          DCanvas.getInstance().setPanel(DCanvas.getInstance().UGameMain instanceof face.GameUI);
          _m.init();
        }
        MenuUI.getInstance().bytDelState = _state;
        this.setGameState(_state);
        this.setFocus();
        break;
      case 4:
        DCanvas.getInstance().USystemMenu = new SystemMenuUI();
        DCanvas.getInstance().USystemMenu.init();
        this.setGameState(_state);
        this.setFocus();
        break;
      case 5:
      case 8:
      case 10:
        DCanvas.getInstance().UHandle = new HandleUI();
        DCanvas.getInstance().UHandle.init();
        this.setGameState(_state);
        this.setFocus();
        break;
      case 6:
        DCanvas.getInstance().ULoading = new LoadingUI();
        DCanvas.getInstance().ULoading.init();
        this.setGameState(_state);
        this.setFocus();
        break;
      case 7:
        DCanvas.getInstance().UDialog = new DialogUI();
        DCanvas.getInstance().UDialog.init();
        this.setGameState(_state);
        this.setFocus();
        break;
      case 11:
        DCanvas.getInstance().UCue = new CueUI();
        DCanvas.getInstance().UCue.init();
        this.setGameState(_state);
        this.setFocus();
      }
      if (this.getCurStateOperation(_state) == 5) {
        this.getCurrentOperation();
      }
    } catch(Exception var3) {
      var3.printStackTrace();
    }
  }

  private byte getCurrentOperation() {
    byte opretiorn = 0;
    boolean isFind = false;
    if (getInstance().bytGamePaint != null) {
      for (int i = getInstance().bytGamePaint.length - 1; i >= 0 && !isFind && i < getInstance().bytGamePaint.length; --i) {
        byte curState = getInstance().bytGamePaint[i];
        byte tmpOpera = this.getCurStateOperation(curState);
        if (opretiorn < tmpOpera) {
          opretiorn = tmpOpera;
        }
      }
    }
    return opretiorn;
  }

  public byte getCurStateOperation(byte curState) {
    byte opretiorn = 0;
    if (curState >= 1 && curState <= 11) {
      for (int opera = Macro.OPERATION_TYPE.length - 1; opera >= 0; --opera) {
        for (int state = Macro.OPERATION_TYPE[opera].length - 1; state >= 0; --state) {
          if (curState == Macro.OPERATION_TYPE[opera][state]) {
            opretiorn = (byte)(opera + 1);
            break;
          }
        }
      }
    }
    return opretiorn;
  }

  public void setGameState(byte _state) {
    try {
      if (this.bytGamePaint[0] == 0) {
        this.bytGamePaint[0] = _state;
        return;
      }
      for (int i = 0; i < this.bytGamePaint.length; ++i) {
        if (this.bytGamePaint[i] == _state) {
          return;
        }
      }
      byte[] _temp = this.bytGamePaint;
      this.bytGamePaint = new byte[_temp.length + 1];
      System.arraycopy(_temp, 0, this.bytGamePaint, 0, _temp.length);
      for (int i = 0; i < this.bytGamePaint.length; ++i) {
        if (_state < this.bytGamePaint[i]) {
          for (int l = this.bytGamePaint.length - 1; l > i; --l) {
            this.bytGamePaint[l] = this.bytGamePaint[l - 1];
          }
          this.bytGamePaint[i] = _state;
          return;
        }
      }
      this.bytGamePaint[this.bytGamePaint.length - 1] = _state;
    } catch(Exception var5) {
      var5.printStackTrace();
    }
  }

  public void setFocus() {
    try {
      if (DCanvas.getInstance().UDialog != null) {
        DCanvas.getInstance().UDialog.isThis(false);
      }
      if (DCanvas.getInstance().UHandle != null) {
        DCanvas.getInstance().UHandle.isThis(false);
      }
      if (DCanvas.getInstance().UMenu != null) {
        DCanvas.getInstance().UMenu.isThis(false);
      }
      if (DCanvas.getInstance().USystemMenu != null) {
        DCanvas.getInstance().USystemMenu.isThis(false);
      }
      if (DCanvas.getInstance().ULoading != null) {
        DCanvas.getInstance().ULoading.isThis(false);
      }
      if (DCanvas.getInstance().UGameMain != null) {
        DCanvas.getInstance().UGameMain.isThis(false);
      }
      if (DCanvas.getInstance().UCue != null) {
        DCanvas.getInstance().UCue.isThis(false);
      }
      switch (this.bytGamePaint[this.bytGamePaint.length - 1]) {
      case 1:
      case 2:
        DCanvas.getInstance().UGameMain.isThis(true);
        break;
      case 3:
      case 9:
        DCanvas.getInstance().UMenu.isThis(true);
        break;
      case 4:
        DCanvas.getInstance().USystemMenu.isThis(true);
        break;
      case 5:
      case 8:
      case 10:
        DCanvas.getInstance().UHandle.isThis(true);
        break;
      case 6:
        DCanvas.getInstance().ULoading.isThis(true);
        break;
      case 7:
        DCanvas.getInstance().UDialog.isThis(true);
        break;
      case 11:
        DCanvas.getInstance().UCue.isThis(true);
      }
    } catch(Exception var2) {
      var2.printStackTrace();
    }
  }

  public void startGame() {
    Rms.loadSet();
    new Param();
    new DCanvas();
    new NetSend();
    ImageManager.getInstance();
    getInstance().checkLevelFunction();
    blnIsRun = true;
    Macro.bytGameType = 0;
    Macro.bytGameTypeReal = 0;
    (new Thread(DCanvas.getInstance())).start();
    this.CreateState((byte) 1);
    LandUI.getInstance().setState((byte) 0);
    this.setScreen(DCanvas.getInstance());
  }
  public void initStart() {
    int[] key = (new getSoftKeyCode(DCanvas.getInstance())).getKeylCode();
    DCanvas.getInstance().GAME_KEY_SOFT_LEFT = key[0];
    DCanvas.getInstance().GAME_KEY_SOFT_RIGHT = key[1];
    DCanvas.getInstance().GAME_KEY_OK = key[2];
    DCanvas.getInstance().GAME_KEY_UP = key[3];
    DCanvas.getInstance().GAME_KEY_DOWN = key[4];
    DCanvas.getInstance().GAME_KEY_LEFT = key[5];
    DCanvas.getInstance().GAME_KEY_RIGHT = key[6];
    ScrollText.arrowhead = ImageManager.loadSpriteById(0, ImageManager.EncodespriteId("up", "up"), "up", "up", "ui");
  }@SuppressWarnings("rawtypes")
  public void inGame() {
    Macro.bytGameTypeReal = 1;
    Param.getInstance().IMGCLOTHINGMAX = Macro.IMGCLOTHINGMAX[Rms.bytEffect];
    new Map();
    Param.getInstance().imgClothingIndex = new Image[Param.getInstance().IMGCLOTHINGMAX];
    Param.getInstance().shtsClothingId = new short[Param.getInstance().IMGCLOTHINGMAX][2];
    Param.getInstance().imgHeadIndex = new Image[4];
    Param.getInstance().shtsHeadId = new short[4][2];
    Param.getInstance().imgWeaponIndex = new Image[6];
    Param.getInstance().shtsWeaponId = new short[6][2];
    Param.getInstance().sprface = ImageManager.loadSpriteById(0, ImageManager.EncodespriteId("expression", "expression"), "expression", "expression", "ui");
    Param.getInstance().sprRolePortrait = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("portrait", "portrait"), "portrait", "portrait", "ui");
    Param.getInstance().sprBlueBNum = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("bnum", "bnum"), "bnum", "bnum", "ingame");
    Param.getInstance().sprRedNum = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("rnum", "rnum"), "rnum", "rnum", "ingame");
    Param.getInstance().sprGreenNum = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("gnum", "gnum"), "gnum", "gnum", "ingame");
    Param.getInstance().sprYellowNum = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("ynum", "ynum"), "ynum", "ynum", "ingame");
    Param.getInstance().sprMiss = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("miss", "miss"), "miss", "miss", "ingame");
    Param.getInstance().imgWhiteNum = ImageManager.CreateImage("num7", "ingame");
    Param.getInstance().moneyQs = ImageManager.loadSpriteById(1, "money", "money", "money", "ui");
    Param.getInstance().imgHMPNum = ImageManager.CreateImage("num10", "ui");
    Param.getInstance().imgMoneyNum = ImageManager.CreateImage("num11", "ui");
    Param.getInstance().imgPlusNum = ImageManager.CreateImage("equip_compare2", "ui");
    Param.getInstance().imgMinusNum = ImageManager.CreateImage("equip_compare1", "ui");
    Param.getInstance().intsSkillColor = DrawBase.getRGB(16, 16, -1721473948);
    Param.getInstance().intsNumberBackColor = DrawBase.getRGB(4, 6, 1711276032);
    Param.getInstance().intsChatColor = DrawBase.getRGB(16, Macro.FONTHEIGHT, -1308622848);
    Param.getInstance().hPackageEquip = new Hashtable(10);
    Param.getInstance().blueSelect = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("select", "bselect"), "select", "bselect", "ingame");
    Param.getInstance().redSelect = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("select", "rselect"), "select", "rselect", "ingame");
    Param.getInstance().sprShadow = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("shadow", "shadow"), "shadow", "shadow", "ingame");
    Param.getInstance().defaultImg = ImageManager.CreateImage(String.valueOf(Param.getInstance().defaultImgId), "prop");
    Param.getInstance().hPetPackEquip = new Hashtable(4);
    Param.getInstance().intShortcutKeys = new int[26][6];
    Param.getInstance().imgShortcutKeys = new Image[26];
    Param.getInstance().shtShortcutKeysId = new short[26];
    Param.getInstance().strShortcutKeys = new String[26];
    Param.getInstance().intShortcutKeys[9][4] = 1;
    Param.getInstance().intShortcutKeys[10][4] = 1;
    Param.getInstance().intShortcutKeys[11][4] = 1;
    Param.getInstance().intShortcutKeys[12][4] = 1;
    Param.getInstance().intShortcutKeys[9][0] = 1;
    Param.getInstance().intShortcutKeys[10][0] = 2;
    Param.getInstance().intShortcutKeys[11][0] = 3;
    Param.getInstance().intShortcutKeys[12][0] = 4;
    DCanvas.getInstance().updateMoveKey();
    Rms.strsMacroChat = Rms.loadMacroChat();
    this.initGame();
  }

  public short initCreateNpc(short _num) {
    if (Param.getInstance().htRoleNPC == null) {
      Param.getInstance().htRoleNPC = new Hashtable();
      if (Macro.BLN_ACCERATE_NPC_TASK) {
        FakeServer.getInstance().clean();
      }
    }
    short _l = 0;
    if (Map.getInstance().bytsNpcXY == null) {
      Map.getInstance().bytsNpcXY = new byte[_num][2];
    } else {
      byte[][] _tempXY = Map.getInstance().bytsNpcXY;
      _l = (short) Map.getInstance().bytsNpcXY.length;
      Map.getInstance().bytsNpcXY = new byte[_tempXY.length + _num][2];
      System.arraycopy(_tempXY, 0, Map.getInstance().bytsNpcXY, 0, _tempXY.length);
    }
    return _l;
  }

  public void initGame() {
    int i;
    for (i = 0; i < Param.getInstance().IMGCLOTHINGMAX; ++i) {
      Param.getInstance().imgClothingIndex[i] = null;
      Param.getInstance().shtsClothingId[i][0] = -1;
      Param.getInstance().shtsClothingId[i][1] = 0;
    }
    for (i = 0; i < 4; ++i) {
      Param.getInstance().imgHeadIndex[i] = null;
      Param.getInstance().shtsHeadId[i][0] = -1;
      Param.getInstance().shtsHeadId[i][1] = 0;
    }
    for (i = 0; i < 6; ++i) {
      Param.getInstance().imgWeaponIndex[i] = null;
      Param.getInstance().shtsWeaponId[i][0] = -1;
      Param.getInstance().shtsWeaponId[i][1] = 0;
    }
    Param.getInstance().shtsNewNPCId = null;
    Param.getInstance().shtsNewMonsterId = null;
    DCanvas.getInstance().vInformation = null;
    Param.getInstance().htRoleMonster = null;
    Param.getInstance().htRoleNPC = null;
    Param.getInstance().htRolePet = null;
    Param.getInstance().htAnimal = null;
    Param.getInstance().htDecorative = null;
    Param.getInstance().htTask = null;
    Param.getInstance().imgPetIndex = null;
    Param.getInstance().shtsPetId = null;
    Param.getInstance().htNpcConvoy = null;
    Param.getInstance().bytShieldNum = 0;
    Param.getInstance().imgShield = null;
    Param.getInstance().shtShieldXY = null;
    Param.getInstance().imginvincibility = null;
    Param.getInstance().shtinvincibilityXY = null;
    Param.getInstance().bytinvincibilityNum = 0;
    Param.getInstance().htBox = null;
    Param.getInstance().imgIntensify = null;
    Param.getInstance().bytsIntensifyId = null;
    Param.getInstance().shtIntensifyXY = null;
    Param.getInstance().bytWeaponXY = null;
    Param.getInstance().shtsNewTaskId = null;
    Param.getInstance().imgDead = null;
    Param.getInstance().bytDeadImgNum = 0;
    Param.getInstance().imgTaskFrame = null;
    Param.getInstance().imgTaskSign = null;
    System.gc();
  }

  public void setScreen(Displayable _dis) {
    CMidlet.getInstance();
    CMidlet.DisInstance.setCurrent(_dis);
  }

  public void delUIbase(int _state) {
    try {
      // dong man nao cung tat o mo ta vat pham dang hien (truoc day o mo ta cua tui do con dinh len hop thoai NPC)
      if (Param.popupDialogInstance != null && _state != 7) Param.popupDialogInstance.setShow(false);
      if (_state == 3 && face.HandleUI.lookGhost != null) {
        // dong man Kiem tra nguoi o ban do khac: bo chon nguoi "ao" (khong co tren ban do)
        if (Param.getInstance().oSelectRole == face.HandleUI.lookGhost) Param.getInstance().oSelectRole = null;
        face.HandleUI.lookGhost = null;
      }
      DCanvas.getInstance().clearKey();
      DCanvas.getInstance().clearPointerKey();
      synchronized(this.bytGamePaint) {
        if (this.bytGamePaint.length == 1) {
          if (this.bytGamePaint[0] != _state) {
            return;
          }
          this.bytGamePaint[0] = 0;
        } else {
          int i = -1;
          for (int l = 0; l < this.bytGamePaint.length; ++l) {
            if (this.bytGamePaint[l] == _state) {
              i = l;
              break;
            }
          }
          if (i == -1) {
            return;
          }
          byte[] _temp = this.bytGamePaint;
          this.bytGamePaint = new byte[_temp.length - 1];
          if (i != 0) {
            System.arraycopy(_temp, 0, this.bytGamePaint, 0, i);
          }
          if (i != _temp.length - 1) {
            System.arraycopy(_temp, i + 1, this.bytGamePaint, i, _temp.length - i - 1);
          }
        }
        DCanvas.getInstance().buttonLeftFlash = 0;
        DCanvas.getInstance().buttonRightFlash = 0;
        switch (_state) {
        case 1:
          if (DCanvas.getInstance().UGameMain != null) {
            DCanvas.getInstance().UGameMain.clean();
            DCanvas.getInstance().UGameMain = null;
          }
          ResPoolFactory.getInstance().ClearPool(1);
          ResPoolFactory.getInstance().ClearPool(4);
          ResPoolFactory.getInstance().ClearPool(5);
          ResPoolFactory.getInstance().ClearPool(6);
          ResPoolLevelFunction.getInstance().cleanAllLevelFunctionData();
          break;
        case 2:
          if (DCanvas.getInstance().UGameMain != null) {
            DCanvas.getInstance().UGameMain.clean();
            DCanvas.getInstance().UGameMain = null;
          }
          ResPoolFactory.getInstance().ClearPool(3);
          ResPoolFactory.getInstance().ClearPool(4);
          ResPoolFactory.getInstance().ClearPool(7);
          ResPoolFactory.getInstance().ClearPool(5);
          ResPoolFactory.getInstance().ClearPool(6);
          ResPoolLevelFunction.getInstance().cleanAllLevelFunctionData();
          break;
        case 3:
        case 9:
          if (DCanvas.getInstance().UMenu != null) {
            DCanvas.getInstance().UMenu.clean();
            DCanvas.getInstance().UMenu = null;
            DCanvas.getInstance().setFullScreen(false);
            DCanvas.getInstance().setPanel(false);
          }
          break;
        case 4:
          if (DCanvas.getInstance().USystemMenu != null) {
            DCanvas.getInstance().USystemMenu.clean();
            DCanvas.getInstance().USystemMenu = null;
          }
          break;
        case 5:
        case 8:
        case 10:
          if (DCanvas.getInstance().UHandle != null) {
            DCanvas.getInstance().UHandle.clean();
            DCanvas.getInstance().UHandle = null;
          }
          break;
        case 6:
          if (DCanvas.getInstance().ULoading != null) {
            DCanvas.getInstance().ULoading.clean();
            DCanvas.getInstance().ULoading = null;
            DCanvas.getInstance().setFullScreen(false);
            DCanvas.fadeInAt = System.currentTimeMillis();   // canh game hien dan tu toi, khong giat
          }
          ResPoolFactory.getInstance().ClearPool(2);
          break;
        case 7:
          if (DCanvas.getInstance().UDialog != null) {
            DCanvas.getInstance().UDialog.clean();
            DCanvas.getInstance().UDialog = null;
          }
          break;
        case 11:
          if (DCanvas.getInstance().UCue != null) {
            DCanvas.getInstance().UCue.clean();
            DCanvas.getInstance().UCue = null;
          }
        }
        if (this.getCurStateOperation((byte) _state) == 5 && this.getCurrentOperation() != 5) {
          ResPoolFactory.getInstance().ClearPool(1);
        }
      }
      this.setFocus();
      System.gc();
    } catch(Exception var6) {
      var6.printStackTrace();
    }
  }

  public void setReLoadRole() {
    DCanvas.getInstance().bytFillRectType = 0;
    DCanvas.getInstance().vInformation = null;
    this.delUIbase(2);
    Macro.bytGameType = 2;
    Macro.bytGameTypeReal = 2;
    NetManager.getInstance().MC.setRunning(false);
    NetManager.getInstance().setConnectionType((byte) 1, Macro.URL_LAND);
    NetManager.getInstance().shtHeartTimeMax = 6000;
    LoadingUI.getInstance().setSpeed(50);
    NetParse.getInstance().reload();
    new Param();
    LoadingUI.getInstance().setSpeed(70);
    Map.getInstance().delMap();
    LoadingUI.getInstance().setSpeed(80);
    ORPMe.ME = null;
    System.gc();
    if (DCanvas.getInstance().UGameMain == null) {
      getInstance().CreateState((byte) 1);
    }
    LoadingUI.getInstance().setSpeed(90);
  }

  public void setReLoadMainMenu() {
    getInstance().CreateState((byte) 7);
    DialogUI.getInstance().setDialog((byte) 10, "Đang tải tài nguyên....", (byte) 2);
    DCanvas.getInstance().setNetLoad(true);
    NetParse.getInstance().setInitLoadingPre();
    NetParse.getInstance().setInitLoading();
    getInstance().delUIbase(7);
    DCanvas.getInstance().bytFillRectType = 0;
    DCanvas.getInstance().vInformation = null;
    this.delUIbase(2);
    Macro.bytGameType = 2;
    Macro.bytGameTypeReal = 2;
    NetManager.getInstance().setConnectionType((byte) 1, Macro.URL_LAND);
    NetManager.getInstance().shtHeartTimeMax = 6000;
    LoadingUI.getInstance().setSpeed(50);
    NetParse.getInstance().reload();
    new Param();
    LoadingUI.getInstance().setSpeed(70);
    if (Map.getInstance() != null) {
      Map.getInstance().delMap();
    }
    LoadingUI.getInstance().setSpeed(80);
    if (ORPMe.ME != null) {
      ORPMe.ME = null;
    }
    System.gc();
    if (DCanvas.getInstance().UGameMain == null) {
      getInstance().stopNet();
      getInstance().CreateState((byte) 1);
      LandUI.getInstance().chooseMainMenu = true;
    }
    LoadingUI.getInstance().setSpeed(100);
  }

  public void stopNet() {
    if (NetSend.getInstance() != null) {
      NetSend.getInstance().clean();
      if (NetManager.getInstance() != null) {
        NetManager.getInstance().clean();
        NetParse.getInstance().clean();
      }
      new NetSend();
    }
  }

  public void checkPlatform() {
    if (Runtime.getRuntime().totalMemory() == 8000000L) {
      this.isPhone = false;
    } else if (Macro.PHONE_INFO.toLowerCase().indexOf("javasdk") != -1) {
      this.isPhone = false;
    } else if (Macro.PHONE_INFO.toLowerCase().indexOf("sunmicrosystems_wtk") != -1) {
      this.isPhone = false;
    } else {
      /*LuyenNguyen try {
             Class.forName("emulator.Emulator");
             this.isPhone = false;
             } catch (ClassNotFoundException var2) {
             this.isPhone = true;
             }*/
      this.isPhone = true;
    }
  }

  public void checkLevelFunction() {
    if (Macro.BLN_RES_POOL_ADVANCED) {
      int extendPoolSize = (Macro.SCREEN_WIDTH + Macro.SCREEN_HEIGHT) / 100;
      for (int index = 0; index <= 4; ++index) {
        int[] var10000 = ResPoolFactory.POOL_SIZE;
        var10000[index] += extendPoolSize;
      }
    }
  }

  public void createFullInfoMenu(String title, String content, byte bytState, byte eventType, byte[] buttonType) {
    if (DCanvas.getInstance().UMenu == null) {
      getInstance().CreateState((byte) 3);
    }
    new FullInfo(title, 0, bytState);
    FullInfo.getInstance().setFullRectMenu(content);
    FullInfo.getInstance().setButton(buttonType[0], buttonType[1], buttonType[2]);
  }

  public static String STRING_IMAGE_SYS() {
    return "sys";
  }

  public static String STRING_IMAGE_UI() {
    return "ui";
  }

  public static String STRING_SPRITE_OTHER() {
    return "ingame";
  }

  public static String STRING_IMAGE_PROP() {
    return "prop";
  }

  public static String STRING_IMAGE_BACK() {
    return "title";
  }
}