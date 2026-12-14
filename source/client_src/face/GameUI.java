package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.Common;
import common.DrawBase;
import common.IDefines;
import common.LayoutStyle;
import common.PopupDialog;
import common.Pram;
import common.ScrollText;
import common.UiSkin;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Random;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.AStar;
import means.ChatContent;
import means.ChatContentFactory;
import means.DebugFrame;
import means.FightValue;
import means.ImageManager;
import means.QSprite;
import means.Rms;
import means.StringManager;
import model.AnimalObject;
import model.Box;
import model.Map;
import model.MenuObject;
import model.ODecorative;
import model.ONpc;
import model.ORMonster;
import model.ORPMe;
import model.ORPlayer;
import model.ORole;
import model.PackageObject;
import model.PetObject;
import model.SkillObject;
import model.Task;
import model.TeamObject;
import network.FakeServer;
import network.NetSend;

public class GameUI implements UIbase,
IDefines {

  private final String STRING_CUE_DUEL_REMAIN = "Thời gian quyết đấu còn lại";
  public static final String STRING_CUE_SEC = " giây";
  private final String STRING_CUE_SWITCHMAP = "Đến bản đồ ";
  public final String STRING_CUE_DOUBT = "？";
  private final String STRING_CUE_SMALL_MAP = "Đang tải bản đồ....";
  public static final String STRING_CUE_DEAD = "Bạn đã tử vong, muốn hồi sinh tại thành gần nhất？";
  public static final String STRING_CUE_REVIVAL = "Muốn phục sinh bạn, đồng ý?";
  public final String STRING_TITLE_CHAT = "Cuộc trò chuyện";
  public final String STRING_OPTION_AREA = "Bản đồ khu vực";
  public final String STRING_OPTION_WORLD = "Bản đồ thế giới";
  public final String STRING_OPTION_ASTAR = "Tìm đường";
  public final String STRING_OPTION_SEE = "Xem chi tiết";
  public final String STRING_OPTION_PERSONAL = MenuUI.STRING_OPTION_SINGLE;
  public static final String STRING_OPTION_DEAL = "Giao dịch";
  public static final String STRING_OPTION_DUEL = "Quyết đấu";
  public final String STRING_OPTION_FRIEND = MenuUI.STRING_OPTION_FRIEND;
  public static final String STRING_OPTION_TROOP_INVITE = "Mời vào đội";
  private final String STRING_CUE_FIXEDLY = "Không thể di chuyển";
  private final String STRING_CUE_EXP = "Exp";
  public static final String STRING_CUE_MONEY = "Sò";
  private final String STRING_TITLE_ARM = "Binh Khí Phổ";
  private final String STRING_TITLE_CESSION = "Chuyển Nhượng Bang";
  private final String STRING_CUE_DUEL_FITOUT = " giây sau bắt đầu quyết đấu";
  private final String STRING_CUE_DUEL_OVER = "Quyết đấu kết thúc";
  private final String STRING_CUE_DUEL_START = "Bắt đầu quyết đấu";
  public final String STRING_JIA = "+";
  public final String STRING_CUE_BLANK = " ";
  public int intSendMenuId;
  public byte bytDrawType;
  public byte bytBuffIndex = -1;
  public byte[] bytsButtonType;
  public byte bytKeySelNum = 0;
  public String strKeySelInfo = null;
  public short shtShowKeyInfoTime = 0;
  public String strSkilful;
  public byte bytLevel;
  public int intNowSkilful;
  public int intMaxSkilful;
  public byte bytMakeSkill;
  public boolean blnFight;
  public String strReliveName;
  public byte bytReliveX;
  public byte bytReliveY;
  public int intReliveHp;
  public int intReliveMp;
  public boolean blnPK;
  public int intPKRoleId;
  public int intPKTime;
  public int intPKTempTime;
  public int TimeCycle;
  private static GameUI gu;
  private boolean blnIsThis = false;
  private byte bytSelectTime;
  private short shtMagiclength;
  private Vector vecFightInfo;
  public boolean blnChannelType;
  private int intChatShowTime;
  private boolean isShowMsg = false;
  public byte bytMsgShowType = 0;
  public byte bytMsgNumber = 3;
  public byte bytMsgSpeed = 5;
  private short shtMeInfoTime;
  public byte bytMapState;
  private QSprite sprSmallMapIcon;
  private String strMapName;
  private short[][] shtsMapPlaceXY;
  public byte[][] bytsMapPlaceTileXY;
  private short[][] shtMapArrayPlaceTileXY;
  private short[] shtsMapflag;
  private String[] strsMapPlaceName;
  public byte bytMoveMapPointXY;
  public byte bytMoveMapPointXYCurrent;
  public short[] shtMoveMapFlagXY;
  public short shtMoveMapID;
  private byte bytDrawMapflagframe;
  private int[][] intsGetExpGold;
  public boolean blnChatFace;
  public byte bytHaveNpcChat;
  private int intNpcChatTime;
  private int intNpcChatId;
  public boolean blnHaveMonsterChat;
  private int intMonsterChatTime;
  private int intMonsterChatId;
  private short[] shtStateIcon;
  public Hashtable htImgBuffIcon;
  private byte bytDrawMoveX;
  private byte bytDrawMoveY;
  private byte bytDrawMoveTime;
  private static long lngMovePointCount;
  private byte bytMaxChat = 0;
  private Image imgProtraitLV;
  public byte[] bytMeLevel;
  public byte[] bytMeSelLevel;
  public byte bytShortcutKeysType;
  public static PopupDialog popupDialogInstance;
  private int intSelectTime;
  private boolean blnUpdateAutoSelect = false;
  private boolean blnUpdateManuSelectAll = false;
  private boolean blnUpdateManuSelectFriends = false;
  private boolean blnUpdateSelect = false;
  public static boolean blnNextChargeMenu = false;
  public static boolean blnCloseMenuAfterChargeMenu = false;
  public static byte[] bytNextChargeOldMenu;
  public static final int MINI_MAP_BG_COLOR = 7175012;
  public static final int MINI_MAP_NPC_COLOR = 16701448;
  public static final int MINI_MAP_MONSTER_COLOR = 15807279;
  public static final int MINI_MAP_PLAYER_COLOR = 65280;
  public static final int MIMI_MAP_TEAM_PLAYER = 1631485;
  public static final int MINI_MAP_ME_COLOR = 9556779;
  public static final int MINI_MAP_ME_BORDER_COLOR = 7273289;
  public static final int MINI_UNPASSABLE_GRID_COLOR = 13678730;
  public static final int MINI_MAP_JUMP_POINT_COLOR_ON = 15982228;
  public static final int MINI_MAP_JUMP_POINT_COLOR_OFF = 15584346;
  public static final int MINI_MAP_BORDER_COLOR = 5845015;
  public static final int MINI_MAP_ICON_SIZE = 2;
  public static final int MINI_MAP_JUMPPOINT_WIDTH = 2;
  public static final int MINI_MAP_JUMPPOINT_HEIGHT = 2;
  private int mapTileWidth = 0;
  private int mapTileHeight = 0;
  private static final int FLASH_INTERVAL = 8;
  private int flashCount = 0;
  public byte bytbHotKeyExepHeight;
  public short shtHotKeyXOff;
  public byte bytHotKeyBoxContentHeightYOff;
  public byte bytHotKeyBoxDistance;
  public byte bytHotKeyBoxWidth;
  public byte bytHotKeyBoxHeight;
  public byte bytHotKeyIconDistance;
  public short shtDownHotKeyXOff;
  public short shtDownHotKeyW;
  QSprite RoleBM;
  QSprite newMail;
  QSprite TeamBM;
  QSprite sprPortraitRoleSelected;
  QSprite DarwMove = null;
  public boolean blnNewMail = false;
  private int mouseframe = -1;
  private int mouseindex;
  QSprite[] radaricon;
  public QSprite[] sprHotKey;
  public QSprite Menukey;
  private String MenuRescure = "touch";
  private int LeftUpX;
  private int LeftUpY;
  public int LeftDownX;
  public int LeftDownY;
  private int LeftCentreX;
  private int RightCentreX;
  private int RightUpX;
  private int RightUpY;
  private int RightDownX;
  private int RightDownY;
  private int HideShurtCut;
  private boolean HideOFF;
  public QSprite Number;
  private String NumberResource = "playerlevelnum";
  public byte hotKeyMenuSwitch = 0;
  private byte teamheadwidth = 38;
  private byte teamheadheight = 33;
  private byte headheight = 34;
  int _drawMeOffX = 0;
  int newMailAnimation = -1;
  private float k;
  private Vector vInformation;
  private int fightValueOffsetX = 0;
  private int fightValueOffsetY = -20;
  private boolean showFightInformation;
  private byte DIR_LEFT = 1;
  private byte DIR_RIGHT = 2;
  private byte bytMoneyIndex;
  private int[] smallRectColor = new int[] {
    6494722,
    16777215,
    16763066,
    16753705
  };
  public final int BACKSMALLRECT_W = 18;
  public final int BACKSMALLRECT_H = 18;
  public Vector[] vsColorInfo;
  private byte bytHour = 0;
  private byte bytMin = 0;
  private byte bytSec = 0;
  private short shtOneSec = 0;
  long lonFeeOnlineTime;
  long lonFeeMonsterTime;
  long lonFeeNowTime;
  public String strFeeOfflineTime;
  private static Vector targetRole = new Vector(1);
  private static Vector targetManuRole = new Vector(1);
  public static int lastSelectTargetIndex = -1;
  public static final byte TARGET_PRIORITY_NONE = -1;
  public static final byte TARGET_PRIORITY_OTHER = 0;
  public static final byte TARGET_PRIORITY_FRIENDS = 1;
  public static final byte TARGET_PRIORITY_NPC = 2;
  public static final byte TARGET_PRIORITY_ENEMY = 3;

  public GameUI() {
    gu = this;
  }

  public static GameUI getInstance() {
    return gu;
  }

  public void setButton(int _type, int _leftword, int _rightword) {
    this.bytsButtonType[0] = (byte) _type;
    this.bytsButtonType[1] = (byte) _leftword;
    this.bytsButtonType[2] = (byte) _rightword;
  }

  public void init() {
    Param.getInstance().bytOldChatChannel = 2;
    this.shtMagiclength = (short)(Macro.SCREEN_WIDTH / 3);
    if (Rms.bytChatRow != 3) {
      this.bytMsgNumber = (byte)(3 + Rms.bytChatRow * 2);
    } else {
      this.bytMsgNumber = 10;
    }
    new ChatContentFactory();
    this.bytsButtonType = new byte[3];
    DCanvas.getInstance().buttonLeftFlash = 0;
    DCanvas.getInstance().buttonRightFlash = 0;
    this.imgProtraitLV = ImageManager.CreateImage("num9", "ingame");
    this.bytDrawMoveX = -1;
    this.bytDrawMoveY = -1;
    if (DCanvas.getInstance().blnIsTouch) {
      this.DarwMove = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("mousepoint", "mousepoint"), "mousepoint", "mousepoint", "ingame");
    }
    this.initTime();
    this.bytDrawType = 0;
    this.intPKRoleId = -1;
    this.initSkin();
    this.vInformation = new Vector();
  }

  public void onScreenResize() {
    this.shtMagiclength = (short)(Macro.SCREEN_WIDTH / 3);
    this.initSkin();
  }

  public void showChat() {
    this.intChatShowTime = 10000;
    this.isShowMsg = true;
  }

  public void addObject(ORPlayer _or) {
    if (Param.getInstance().htRolePlayer.containsKey(new Integer(_or.intUserId))) {
      ORPlayer oldPlayer = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_or.intUserId));
      if (oldPlayer != null) {
        this.delVObject(_or);
      }
    }
    Param.getInstance().htRolePlayer.put(new Integer(_or.intUserId), _or);
    if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == -38) {
      MenuUI.getInstance().addAboutRole(_or);
    }
  }

  public void addObject(ONpc _or) {
    Param.getInstance().htRoleNPC.put(new Integer(_or.intUserId), _or);
    if (!_or.blnIsTalk && _or.blnIsConvoy && !_or.blnIsActivation) {
      _or.NpcActivation(); ++Map.getInstance().bytNpcConvoyNum;
      this.delTempVObject(_or);
    }
  }

  public void addObject(PetObject _or) {
    if (Param.getInstance().htRolePet == null) {
      Param.getInstance().htRolePet = new Hashtable();
    }
    Param.getInstance().htRolePet.put(new Integer(_or.intUserId), _or);
  }

  public void addVObject(AnimalObject _or) {
    if (Param.getInstance().htAnimal == null) {
      Param.getInstance().htAnimal = new Hashtable();
    }
    Param.getInstance().htAnimal.put(new Integer(_or.intUserId), _or);
  }

  public void addObject(ODecorative _dte) {
    if (Param.getInstance().htDecorative == null) {
      Param.getInstance().htDecorative = new Hashtable();
    }
    Param.getInstance().htDecorative.put(new Integer(_dte.intUserId), _dte);
  }

  public void addObject(Task _task) {
    if (Param.getInstance().htTask == null) {
      Param.getInstance().htTask = new Hashtable();
      Map.getInstance().bytsTaskXY = new byte[Map.getInstance().bytRow][Map.getInstance().bytColumn];
      Param.getInstance();
      Param.sprTaskShineNum = 0;
    }
    Param.getInstance().htTask.put(new Integer(_task.intUserId), _task);
    Map.getInstance().bytsTaskXY[_task.bytTileY][_task.bytTileX] = (byte)(_task.blnPass ? 1 : 2);
  }

  public void addVObject(Box _box) {
    if (Param.getInstance().htBox == null) {
      Map.getInstance().bytsBoxXY = new byte[Map.getInstance().bytRow][Map.getInstance().bytColumn];
      Param.getInstance().htBox = new Hashtable();
    }
    if (Param.getInstance().htBox != null && !Param.getInstance().htBox.isEmpty()) {
      Enumeration e = Param.getInstance().htBox.elements();
      while (e.hasMoreElements()) {
        Box _b = (Box) e.nextElement();
        if (_box.bytBoxType == _b.bytBoxType && _box.intUserId == _b.intUserId) {
          if (_box.blnShine) {--Map.getInstance().bytsBoxXY[_box.bytTileY][_box.bytTileX];
          }
          Param.getInstance().htBox.remove(new Integer(_b.intUserId));
          break;
        }
      }
    }
    if ((_box.intMonsterId == 0 || Param.getInstance().htRoleMonster != null && !Param.getInstance().htRoleMonster.containsKey(new Integer(_box.intMonsterId))) && _box.blnShine) {++Map.getInstance().bytsBoxXY[_box.bytTileY][_box.bytTileX];
    }
    Param.getInstance().htBox.put(new Integer(_box.intUserId), _box);
  }

  public void addObject(ORMonster _or) {
    if (_or != null) {
      Param.getInstance().htRoleMonster.put(new Integer(_or.intUserId), _or);
    }
  }

  public void delVObject(int _boxId, int _y, byte _boxType) {
    if (Param.getInstance().htBox != null && Param.getInstance().htBox != null) {
      if (Param.getInstance().htBox != null && !Param.getInstance().htBox.isEmpty()) {
        Enumeration e = Param.getInstance().htBox.elements();
        while (e.hasMoreElements()) {
          Box _b = (Box) e.nextElement();
          if (_b.bytTileY == _y && _boxType == _b.bytBoxType && _boxId == _b.intUserId) {
            if (Param.getInstance().bytSelectType == 4 && Param.getInstance().intSelectId == _boxId) {
              ORPMe.ME.delSelsectRole();
            }
            if (_b.blnShine) {--Map.getInstance().bytsBoxXY[_b.bytTileY][_b.bytTileX];
            }
            _b.setBoxAlive(false);
            break;
          }
        }
      }
    }
  }

  public void delVObject(ORPlayer _or) {
    if (_or != null) {
      if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole == _or && DCanvas.getInstance().UMenu != null) {
        switch (MenuUI.getInstance().bytMenuState) {
        case - 72 : case - 6 : GameControl.getInstance().delUIbase(3);
        }
      }
      Param.getInstance().htRolePlayer.remove(new Integer(_or.intUserId));
      if (Param.getInstance().bytSelectType == 2 && Param.getInstance().intSelectId == _or.intUserId) {
        ORPMe.ME.delSelsectRole();
      }
      _or.delRole();

      if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == -38) {
        MenuUI.getInstance().delAboutRole(_or);
      }
    }
  }

  public void delObject(ORMonster _or) {
    if (_or != null) {
      _or.delRole();
      if (Param.getInstance().bytSelectType == 3 && Param.getInstance().intSelectId == _or.intUserId) {
        ORPMe.ME.delSelsectRole();
      }
      Param.getInstance().htRoleMonster.remove(new Integer(_or.intUserId));
    }
  }

  public void delObject(ONpc _or) {
    if (_or != null) {
      if (Param.getInstance().bytSelectType == 1 && Param.getInstance().intSelectId == _or.intUserId) {
        ORPMe.ME.delSelsectRole();
      }
      if (_or.blnIsActivation && Map.getInstance().bytNpcConvoyNum > 0) {--Map.getInstance().bytNpcConvoyNum;
        if (Param.getInstance().htNpcConvoy.containsKey(new Integer(_or.intUserId))) {
          Param.getInstance().htNpcConvoy.remove(new Integer(_or.intUserId));
          if (Param.getInstance().htNpcConvoy.isEmpty()) {
            Param.getInstance().htNpcConvoy = null;
          }
        }
      }
      Param.getInstance().htRoleNPC.remove(new Integer(_or.intUserId));
      if (Map.getInstance().bytsNpcXY != null && !_or.blnIsActivation) {
        if (Map.getInstance().bytsNpcXY.length == 1) {
          Map.getInstance().bytsNpcXY = null;
        } else {
          int l = -1;
          for (int i = 0; i < Map.getInstance().bytsNpcXY.length; ++i) {
            if (Map.getInstance().bytsNpcXY[i][0] == _or.bytTileY && Map.getInstance().bytsNpcXY[i][1] == _or.bytTileX) {
              l = i;
              break;
            }
          }
          if (l != -1) {
            byte[][] _tempXY = Map.getInstance().bytsNpcXY;
            Map.getInstance().bytsNpcXY = new byte[_tempXY.length - 1][2];
            if (l != 0) {
              System.arraycopy(_tempXY, 0, Map.getInstance().bytsNpcXY, 0, l);
            }
            if (l != _tempXY.length - 1) {
              System.arraycopy(_tempXY, l + 1, Map.getInstance().bytsNpcXY, l, _tempXY.length - l - 1);
            }
          }
        }
      }
    }
  }

  public void delTaskObject(int _id, byte _y) {
    if (Param.getInstance().htTask != null) {
      if (Param.getInstance().htTask != null && !Param.getInstance().htTask.isEmpty()) {
        Enumeration e = Param.getInstance().htTask.elements();
        while (e.hasMoreElements()) {
          Task _b = (Task) e.nextElement();
          if (_b.bytTileY == _y && _id == _b.intUserId) {
            if (Param.getInstance().bytSelectType == 5 && Param.getInstance().intSelectId == _id) {
              if (MenuUI.getInstance().getState() == 1) {
                GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
              }
              ORPMe.ME.delSelsectRole();
            }
            Map.getInstance().bytsTaskXY[_b.bytTileY][_b.bytTileX] = 0;
            _b.delTask();
            Param.getInstance().htTask.remove(new Integer(_b.intUserId));
            break;
          }
        }
      }
      if (Param.getInstance().htTask.isEmpty()) {
        Param.getInstance().htTask = null;
      }
    }
  }

  public void delTempVObject(ONpc _or) {
    if (Param.getInstance().bytSelectType == 1 && Param.getInstance().intSelectId == _or.intUserId) {
      ORPMe.ME.delSelsectRole();
    }
    if (Map.getInstance().bytsNpcXY.length == 1) {
      Map.getInstance().bytsNpcXY = null;
    } else {
      int l = -1;
      for (int i = 0; i < Map.getInstance().bytsNpcXY.length; ++i) {
        if (Map.getInstance().bytsNpcXY[i][0] == _or.bytTileY && Map.getInstance().bytsNpcXY[i][1] == _or.bytTileX) {
          l = i;
          break;
        }
      }
      if (l != -1) {
        byte[][] _tempXY = Map.getInstance().bytsNpcXY;
        Map.getInstance().bytsNpcXY = new byte[_tempXY.length - 1][2];
        if (l != 0) {
          System.arraycopy(_tempXY, 0, Map.getInstance().bytsNpcXY, 0, l);
        }
        if (l != _tempXY.length - 1) {
          System.arraycopy(_tempXY, l + 1, Map.getInstance().bytsNpcXY, l, _tempXY.length - l - 1);
        }
      }
    }
  }

  public void delVObject(PetObject _or) {
    if (Param.getInstance().htRolePet != null && Param.getInstance().htRolePet.contains(_or)) {
      Param.getInstance().htRolePet.remove(new Integer(_or.intUserId));
    }
    if (Param.getInstance().htRolePet.size() == 0) {
      Param.getInstance().htRolePet = null;
    }
  }

  public void delVObject(AnimalObject _or) {
    if (Param.getInstance().htAnimal != null && Param.getInstance().htAnimal.contains(_or)) {
      Param.getInstance().htAnimal.remove(new Integer(_or.intUserId));
    }
    if (Param.getInstance().htAnimal.size() == 0) {
      Param.getInstance().htAnimal = null;
    }
  }

  public void delVObject(ODecorative _dte) {
    if (Param.getInstance().htDecorative != null && Param.getInstance().htDecorative.contains(new Integer(_dte.intUserId))) {
      Param.getInstance().htDecorative.remove(new Integer(_dte.intUserId));
    }
    if (Param.getInstance().htDecorative.size() == 0) {
      Param.getInstance().htDecorative = null;
    }
  }

  public void setChat(String _string, int _color, byte _channel, String _name, int _num) {
    ChatContentFactory.getInstance().put(_string, _color, _channel, _name, _num);
    if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().getState() == 42) {
      MenuUI.getInstance().setChatIndex(_channel);
    }
  }

  private void drawFightInfo(Graphics g) {
    byte _index = (byte) this.vecFightInfo.size();
    this.bytMaxChat = this.bytMaxChat <= this.bytMsgNumber ? this.bytMaxChat: this.bytMsgNumber;
    g.setClip(0, Macro.SCREEN_GAME_HEIGHT - this.bytMaxChat * Macro.FONTHEIGHT, Macro.SCREEN_WIDTH, this.bytMaxChat * Macro.FONTHEIGHT + Macro.FONTHEIGHT);
    byte i;
    if (!this.blnChannelType) {
      for (i = 0; i < this.bytMaxChat + 1; ++i) {
        DrawBase.drawRGB(g, (byte) 3, 0, Macro.SCREEN_GAME_HEIGHT - (i + 1) * Macro.FONTHEIGHT, Macro.SCREEN_WIDTH, Macro.FONTHEIGHT);
      }
    }
    this.bytMaxChat = 0;
    g.setColor(0);
    for (i = (byte)(_index - 1); i >= 0; --i) {++this.bytMaxChat;
      ChatContent _cc = (ChatContent) this.vecFightInfo.elementAt(i);
      g.setColor(_cc.fontColor);
      g.drawString(_cc.character, 0, Macro.SCREEN_GAME_HEIGHT - this.bytMaxChat * Macro.FONTHEIGHT, 0);
      if (this.bytMaxChat > this.bytMsgNumber) {
        break;
      }
    }
    DCanvas.getInstance().clearScreen();
    if (this.bytMaxChat <= this.bytMsgNumber) {;
    }
  }

  public void paint(Graphics g) {
    switch (this.bytDrawType) {
    case 0:
      this.drawMain(g);
      break;
    case 1:
      this.drawMain(g);
      this.drawSmallMap(g);
      if (this.bytDrawType == 1) {
        this.printSmallMapPath(g);
      }
    }
    Param.getInstance().getClass();
  }

  /** Ve rieng the gioi (khong HUD) lam nen cho cac khung giao dien toan man hinh. */
  public void paintWorldBackdrop(Graphics g) {
    try {
      synchronized (DCanvas.PAN_LOCK) {
        boolean _z = base.HdWorld.zoomBegin(g);
        base.HdWorld.begin();
        try {
          this.drawWorld(g);
        } finally {
          base.HdWorld.end();
          base.HdWorld.zoomEnd(g, _z);
        }
      }
    } catch (Throwable t) {
      // nen khong ve duoc thi giu nen den
    }
  }

  private void drawMain(Graphics g) {
    if (ORPMe.ME == null) return;   // dang vao map, chua co du lieu nhan vat: bo qua khung nay
    // Pha ve the gioi: ban do, nha, nhan vat, quai, hieu ung -> ve HD o do phan giai that (HdWorld)
    long _tw = System.currentTimeMillis();
    synchronized (DCanvas.PAN_LOCK) {   // canh map phong rieng: kich thuoc man tam = khung canh (xem HdWorld.zoomBegin)
      boolean _z = base.HdWorld.zoomBegin(g);
      base.HdWorld.begin();
      try {
        this.drawWorld(g);
      } catch (Exception e) {
        e.printStackTrace();   // loi ve canh khong duoc lam mat HUD ben duoi
      } finally {
        base.HdWorld.end();
        base.HdWorld.zoomEnd(g, _z);
      }
    }
    base.Prof.add(base.Prof.WORLD, System.currentTimeMillis() - _tw);
    this.drawMainUi(g);
  }

  private void drawWorld(Graphics g) {
    Map.getInstance().draw(g);
    if (Param.getInstance().intSelectId > 0) {
      if (Param.getInstance().bytSelectType == 2) {
        if (Param.getInstance().oSelectRole != null) {
          this.drawSelect(g, Param.getInstance().oSelectRole.shtJudgeX, Param.getInstance().oSelectRole.shtJudgeY, Param.getInstance().oSelectRole.bytPicSize, Param.getInstance().oSelectRole.blnIsAttack);
        }
      } else if (Param.getInstance().bytSelectType == 3) {
        if (Param.getInstance().oSelectRole != null) {
          this.drawSelect(g, Param.getInstance().oSelectRole.shtJudgeX, Param.getInstance().oSelectRole.shtJudgeY, Param.getInstance().oSelectRole.bytPicSize, Param.getInstance().oSelectRole.blnIsAttack);
        }
      } else if (Param.getInstance().bytSelectType == 1) {
        if (Param.getInstance().oSelectNpc != null) {
          this.drawSelect(g, Param.getInstance().oSelectNpc.shtJudgeX, Param.getInstance().oSelectNpc.shtJudgeY, Param.getInstance().oSelectNpc.bytPicSize, false);
        }
      } else if (Param.getInstance().bytSelectType == 5) {
        if (Param.getInstance().bSelectTask != null) {
          this.drawSelect(g, Param.getInstance().bSelectTask.shtJudgeX, Param.getInstance().bSelectTask.shtJudgeY, Param.getInstance().bSelectTask.bytPicSize, false);
        }
      } else if (Param.getInstance().bytSelectType == 4 && Param.getInstance().bSelectBox != null) {
        this.drawSelect(g, Param.getInstance().bSelectBox.shtJudgeX, Param.getInstance().bSelectBox.shtJudgeY, (byte) 1, false);
      }
    }
    if (this.bytDrawMoveY != -1) {
      DCanvas.getInstance().drawSpriteFram(g, this.DarwMove, this.mouseframe, this.mouseindex, this.bytDrawMoveX * 16 - Param.getInstance().CAMERAX + 8, (this.bytDrawMoveY + 1) * 16 - Param.getInstance().CAMERAY);
    }
    byte _e = (byte)(Map.getInstance().bytDrawRowE + Map.getInstance().bytMaxDrawRow);
    if (_e > Map.getInstance().bytRow) {
      _e = Map.getInstance().bytRow;
    }
    label385: for (byte i = Map.getInstance().bytDrawRowS; i < _e; ++i) {
      Enumeration e;
      ORPlayer _p;
      try {
        if (Param.getInstance().htRolePlayer != null && !Param.getInstance().htRolePlayer.isEmpty() && Param.getInstance().htRolePlayer != null) {
          e = Param.getInstance().htRolePlayer.elements();
          label281: while (true) {
            do {
              do {
                if (!e.hasMoreElements()) {
                  break label281;
                }
                _p = (ORPlayer) e.nextElement();
              } while (! Map . getInstance ().judgeRoleIsDraw(_p));
            } while (! Rms . blnShowRole && ( Rms . blnShowRole || ORPMe . ME . intUserId != _p . intUserId ));
            if (_p.bytTileY == i && _p.blnPlayerResOK && _p.bytConceal < 2 && Map.getInstance().judgeIsDraw(_p.shtJudgeX, _p.shtImgWidth, _p.shtJudgeY, _p.shtImgHeight) && _p.blnStall && _p.sprStallInstance != null) {
              int _drawx = _p.shtJudgeX - Param.getInstance().CAMERAX;
              int _drawy = _p.shtJudgeY - Param.getInstance().CAMERAY;
              _p.sprStallInstance.drawAnimationFrame(g, 0, 0, _drawx + 0, _drawy + 0);
            }
          }
        }
      } catch(Exception var8) {
        var8.printStackTrace();
      }
      try {
        if (Param.getInstance().htBox != null && !Param.getInstance().htBox.isEmpty()) {
          e = Param.getInstance().htBox.elements();
          while (e.hasMoreElements()) {
            Box _b = (Box) e.nextElement();
            if (_b.bytTileY == i && _b.blnIsDraw && Map.getInstance().judgeRoleIsDraw(_b)) {
              _b.draw(g);
            }
          }
        }
      } catch(Exception var9) {
        var9.printStackTrace();
      }
      try {
        if (Param.getInstance().htRolePet != null && !Param.getInstance().htRolePet.isEmpty()) {
          e = Param.getInstance().htRolePet.elements();
          while (e.hasMoreElements()) {
            PetObject po = (PetObject) e.nextElement();
            if (po.bytTileY == i && Map.getInstance().judgeRoleIsDraw(po)) {
              po.draw(g);
            }
          }
        }
      } catch(Exception var10) {
        var10.printStackTrace();
      }
      try {
        if (Param.getInstance().htAnimal != null && !Param.getInstance().htAnimal.isEmpty()) {
          e = Param.getInstance().htAnimal.elements();
          while (e.hasMoreElements()) {
            AnimalObject animal = (AnimalObject) e.nextElement();
            if (animal.bytTileY == i && Map.getInstance().judgeRoleIsDraw(animal)) {
              animal.draw(g);
            }
          }
        }
      } catch(Exception var11) {
        var11.printStackTrace();
      }
      try {
        if (Param.getInstance().htTask != null && !Param.getInstance().htTask.isEmpty()) {
          e = Param.getInstance().htTask.elements();
          while (e.hasMoreElements()) {
            Task _t = (Task) e.nextElement();
            if (_t.bytTileY == i && _t.blnIsDraw && Map.getInstance().judgeRoleIsDraw(_t)) {
              _t.draw(g);
            }
          }
        }
      } catch(Exception var12) {
        var12.printStackTrace();
      }
      try {
        if (Param.getInstance().htRoleNPC != null && !Param.getInstance().htRoleNPC.isEmpty()) {
          e = Param.getInstance().htRoleNPC.elements();
          while (e.hasMoreElements()) {
            ONpc _n = (ONpc) e.nextElement();
            if (_n.bytTileY == i && Map.getInstance().judgeIsDraw(_n.shtJudgeX, _n.bytIsTask == 0 ? _n.shtImgWidth: _n.shtImgWidth + 34, _n.shtJudgeY, _n.shtImgHeight)) {
              _n.drawName(g, Rms.bytShowName);
              _n.draw(g);
            }
          }
        }
      } catch(Exception var13) {
        var13.printStackTrace();
      }
      this.JudgeChooseGoal();
      try {
        if (Param.getInstance().htRoleMonster != null && !Param.getInstance().htRoleMonster.isEmpty()) {
          e = Param.getInstance().htRoleMonster.elements();
          while (e.hasMoreElements()) {
            ORMonster _m = (ORMonster) e.nextElement();
            if (_m.bytTileY == i && _m != null && _m.bytConceal < 2 && Map.getInstance().judgeRoleIsDraw(_m)) {
              _m.drawName(g, Rms.bytShowName);
              _m.draw(g);
              if (_m.intsDamageData != null) {
                _m.drawDamageData(g);
              }
              if (_m.intsCureData != null) {
                _m.drawCureData(g);
              }
              if (_m.intsMpDate != null) {
                _m.drawaddValue(g);
              }
            }
          }
        }
      } catch(Exception var14) {
        var14.printStackTrace();
      }
      Map.getInstance().drawMapFloat(g, i);
      try {
        if (Param.getInstance().htDecorative != null && !Param.getInstance().htDecorative.isEmpty()) {
          e = Param.getInstance().htDecorative.elements();
          while (e.hasMoreElements()) {
            ODecorative mp = (ODecorative) e.nextElement();
            if (mp.bytTileY == i && Map.getInstance().judgeRoleIsDraw(mp)) {
              mp.draw(g);
            }
          }
        }
        if (Map.getInstance().blnHaveOutJump) {
          Map.getInstance().drawOutJump(g, i);
        }
        try {
          if (Param.getInstance().htRolePlayer != null && !Param.getInstance().htRolePlayer.isEmpty() && Param.getInstance().htRolePlayer != null) {
            e = Param.getInstance().htRolePlayer.elements();
            while (true) {
              do {
                if (!e.hasMoreElements()) {
                  continue label385;
                }
                _p = (ORPlayer) e.nextElement();
              } while (! Rms . blnShowRole && ( Rms . blnShowRole || ORPMe . ME . intUserId != _p . intUserId ));
              if (_p.bytTileY == i && _p.blnPlayerResOK && _p.bytConceal < 2 && Map.getInstance().judgeRoleIsDraw(_p)) {
                _p.drawName(g, Rms.bytShowName);
                _p.draw(g);
                if (_p.intsDamageData != null) {
                  _p.drawDamageData(g);
                }
                if (_p.intsCureData != null) {
                  _p.drawCureData(g);
                }
                if (_p.intsMpDate != null) {
                  _p.drawaddValue(g);
                }
              }
            }
          }
        } catch(Exception var15) {
          var15.printStackTrace();
        }
      } catch(Exception var16) {
        var16.printStackTrace();
      }
    }
    if (Macro.BLN_TARGET_SELECT_DEBUG) {
      int viewW = 7;
      int viewH = 7;
      int[] view = this.getMeView(viewW, viewH, true);
      g.setColor(255);
      g.drawRect(view[0] * 16 - Param.getInstance().CAMERAX, view[1] * 16 - Param.getInstance().CAMERAY, view[2] * 16, view[3] * 16);
      viewW = 14;
      viewH = 14;
      view = this.getMeView(viewW, viewH, false);
      g.setColor(65280);
      g.drawRect(view[0] * 16 - Param.getInstance().CAMERAX, view[1] * 16 - Param.getInstance().CAMERAY + 5, view[2] * 16 - 10, view[3] * 16 - 10);
    }
    if (Param.getInstance().peffect != null) {
      Param.getInstance().peffect.print(g);
    }
  }

  private void drawMainUi(Graphics g) {
    boolean _selKeys = DCanvas.getInstance().blnIsTouch && ((Param.getInstance().intSelectId > 0 || ORPMe.ME.blnStall) && this.blnIsThis || this.bytDrawType == 1 && this.blnIsThis);
    if (_selKeys && !ModernHud.on()) {
      this.Menukey.drawAnimationFrame(g, 0, 0, this.luX(), this.luY());
      this.Menukey.drawAnimationFrame(g, 1, 0, this.ruX(), this.ruY());
    }
    if (ModernHud.on()) {
      // Giao dien man hinh chinh kieu moi: thanh ky nang Q W E R T | D F S, chan dung/chat/ban do nho moi
      if (ORPMe.ME.bytState == 4 && ORPMe.ME.blnKeepMagic) {
        this.drawMagic(g);
      }
      if (this.intsGetExpGold != null) {
        this.drawExpGold(g);
      }
      if (this.showFightInformation) {
        this.drawFrightInformation(g);
      }
      ModernHud.draw(g, this);
      // nut xac nhan / huy khi chon doi tuong: ve sau HUD de khung chat khong che mat
      if (_selKeys) {
        this.Menukey.drawAnimationFrame(g, 0, 0, this.luX(), this.luY());
        this.Menukey.drawAnimationFrame(g, 1, 0, this.ruX(), this.ruY());
      }
      if (this.selOnPad()) this.drawTargetButton(g);
      return;
    }
    this.drawSkin(g);
    this.drawPortrait(g);
    if (Param.getInstance().vTeam != null) {
      this.drawTeam(g);
    }
    if (ORPMe.ME.bytState == 4 && ORPMe.ME.blnKeepMagic) {
      this.drawMagic(g);
    }
    if (this.intsGetExpGold != null) {
      this.drawExpGold(g);
    }
    if (this.showFightInformation) {
      this.drawFrightInformation(g);
    }
    this.drawchatFrame(g);
    this.drawMiniMap(g, Macro.SCREEN_WIDTH - this.mapTileWidth - 2, 2);
  }

  // ---- dung cho ModernHud ----
  public int hudMiniWidth() {
    return Param.getInstance().shtMapMaxWidth / 16;
  }

  public int hudMiniHeight() {
    return Param.getInstance().shtMapMaxHeight / 16;
  }

  public void hudDrawMiniMap(Graphics g, int x, int y) {
    this.hudMiniMap = true;
    try {
      this.drawMiniMap(g, x, y);
    } finally {
      this.hudMiniMap = false;
    }
  }

  private boolean hudMiniMap = false;

  /**
   * Mo chuc nang theo ma (dung chung cho nut HUD va phim tat ban phim).
   * Ma giong GameUI.doKey: 5 nhap chat, 6 lich su chat, 8 ban do, 14 nhiem vu, 15 tui, 16 nhan vat,
   * 17 doi, 18 ban be, 19 bang, 22 thu; them 100 ky nang, 101 BXH, 102 tin tuc, 103 nap diem.
   */
  public void doFunction(int f) {
    switch (f) {
    case 5:
      FormDes.getInstance().showForm((byte) 40);
      this.blnChatFace = false;
      break;
    case 6:
      GameControl.getInstance().CreateState((byte) 3);
      this.blnChatFace = true;
      MenuUI.getInstance().setState((byte) 42, STRING_TITLE_CHAT);
      MenuUI.getInstance().blnSetChatNote = true;
      MenuUI.getInstance().setChatNote();
      break;
    case 8:
      this.openSmallMap();
      break;
    case 14:
      this.setNextMenu((byte) 63, MenuUI.STRING_TITLE_TASK);
      break;
    case 15:
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytAccouterBag;
      this.setNextMenu((byte) 10, MenuUI.STRING_OPTION_ARM);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
      break;
    case 16:
      this.setNextMenu((byte) - 7, "Thông tin nhân vật");
      break;
    case 17:
      this.setNextMenu((byte) 35, "Đội ngũ");
      break;
    case 18:
      Param.getInstance().shtNoncePage = 1;
      this.setNextMenu((byte) - 31, FormDes.FRIEND_BUTTON);
      break;
    case 19:
      GuildHub.openHub();
      break;
    case 22:
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendMailList();
      this.setNextMenu((byte) - 36, "Hộp thư");
      break;
    case 100:
      this.setNextMenu((byte) 61, "Kỹ Năng Chiến Đấu");
      break;
    case 101:
      GameControl.getInstance().CreateState((byte) 4);
      SystemMenuUI.getInstance().setState((byte) 0);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendRankList((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 0);
      break;
    case 102:
      GameControl.getInstance().CreateState((byte) 4);
      SystemMenuUI.getInstance().setState((byte) 0);
      Param.getInstance().Notic_state = true;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendNotice((byte) 0);
      break;
    case 103:
      GameControl.getInstance().CreateState((byte) 4);
      SystemMenuUI.getInstance().setState((byte) 0);
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendRechargeList();
      break;
    case 104:
      GameControl.getInstance().CreateState((byte) 4);
      SystemMenuUI.getInstance().setState((byte) 0);
      Param.getInstance().vOptionPlace = null;
      break;
    default:
      break;
    }
  }

  private void drawMiniMap(Graphics g, int x, int y) {
    if (!base.Smooth.subFrame) ++this.flashCount;
    this.drawMiniBg(g, x, y);
    this.drawJumpPoint(g, x, y);
    this.drawMiniNpc(g, x, y);
    this.drawMiniMonster(g, x, y);
    this.drawMiniPlayer(g, x, y);
    this.drawGiftsCountDown(g, x, y);
  }

  public void UpdateMiniMap() {
    if (this.radaricon != null) {
      for (int i = 0; i < 5; ++i) {
        this.radaricon[i].update();
      }
    }
  }

  private void drawJumpPoint(Graphics g, int x, int y) {
    if (this.flashCount % 8 > 4) {
      g.setColor(15982228);
    } else {
      g.setColor(15584346);
    }
    if (Map.getInstance().bytInJumpPlace != null) {
      for (byte i = 0; i < Map.getInstance().bytInJumpPlace.length; ++i) {
        int gridX = Map.getInstance().bytInJumpPlace[i][0];
        int gridY = Map.getInstance().bytInJumpPlace[i][1];
        g.fillRect(x + gridX, y + gridY, 2, 2);
      }
    }
    if (Map.getInstance().htShowJumpPoint != null) {
      Enumeration jumpEnum = Map.getInstance().htShowJumpPoint.keys();
      while (jumpEnum.hasMoreElements()) {
        Short id = (Short) jumpEnum.nextElement();
        short[] jumpPos = (short[]) Map.getInstance().htShowJumpPoint.get(id);
        short jumpIndex = jumpPos[2];
        int gridX = Map.getInstance().shtOutJumpPlace[jumpIndex][0];
        int gridY = Map.getInstance().shtOutJumpPlace[jumpIndex][1];
        int direction = Map.getInstance().bytOutJumpDirection[jumpIndex];
        if (direction == 0) {
          this.radaricon[0].drawAnimation(g, x + gridX, y + gridY);
        } else if (direction == 1) {
          this.radaricon[1].drawAnimation(g, x + gridX, y + gridY);
        } else if (direction == 2) {
          this.radaricon[2].drawAnimation(g, x + gridX, y + gridY);
        } else if (direction == 3) {
          this.radaricon[3].drawAnimation(g, x + gridX - 2, y + gridY);
        }
      }
    }
  }

  private void drawMiniBg(Graphics g, int x, int y) {
    this.mapTileWidth = Param.getInstance().shtMapMaxWidth / 16;
    this.mapTileHeight = Param.getInstance().shtMapMaxHeight / 16;
    if (!this.hudMiniMap) {
      DrawBase.drawBox(x - 2, y - 2, this.mapTileWidth + 2 + 2, this.mapTileHeight + 2 + 2, new int[] {
        5845015,
        15463901,
        14976785
      },
      false);
    }
    DrawBase.drawRGB(g, (byte) 1, x, y, this.mapTileWidth, this.mapTileHeight);
    if (!this.hudMiniMap) {
      int var10002 = Macro.SCREEN_WIDTH - 2;
      StringManager.drawShadowWord(g, Map.getInstance().strName, var10002, this.mapTileHeight + 2 + 2, 16777214, 6693397, 24);
    }
    for (int i = 0; i < Map.getInstance().shtsMapEvent.length; ++i) {
      for (int j = 0; j < Map.getInstance().shtsMapEvent[0].length; ++j) {
        if (Map.getInstance().shtsMapEvent[i][j] < 0) {
          DrawBase.fillRect(x + j + 1, y + i, 1, 1, 7175012);
        }
      }
    }
  }

  private void drawMiniNpc(Graphics g, int x, int y) {
    int oldColor = g.getColor();
    g.setColor(16701448);
    if (Param.getInstance().htRoleNPC != null && !Param.getInstance().htRoleNPC.isEmpty()) {
      Enumeration e = Param.getInstance().htRoleNPC.elements();
      while (e.hasMoreElements()) {
        ONpc npc = (ONpc) e.nextElement();
        g.fillRect(x + npc.bytTileX, y + npc.bytTileY, 2, 2);
        if (npc.blnIsTalk && npc.bytIsTask > 0 && npc.bytIsTask < 4) {
          this.radaricon[4].drawAnimationFrame(g, npc.intTaskSignAnimation, 0, x + npc.bytTileX, y + npc.bytTileY);
        }
      }
    }
    g.setColor(oldColor);
  }

  private void drawMiniMonster(Graphics g, int x, int y) {
    g.setColor(15807279);
    if (Param.getInstance().htRoleMonster != null && !Param.getInstance().htRoleMonster.isEmpty()) {
      Enumeration e = Param.getInstance().htRoleMonster.elements();
      while (e.hasMoreElements()) {
        ORMonster monster = (ORMonster) e.nextElement();
        if (monster != null) {
          g.fillRect(x + monster.bytTileX, y + monster.bytTileY, 2, 2);
        }
      }
    }
  }

  private void drawMiniPlayer(Graphics g, int x, int y) {
    if (Param.getInstance().htRolePlayer != null && Param.getInstance().htRolePlayer != null && !Param.getInstance().htRolePlayer.isEmpty() && Param.getInstance().htRolePlayer != null) {
      Enumeration e = Param.getInstance().htRolePlayer.elements();
      while (true) {
        while (true) {
          ORPlayer player;
          do {
            if (!e.hasMoreElements()) {
              return;
            }
            player = (ORPlayer) e.nextElement();
          } while ( player == null );
          if (player.intUserId != ORPMe.ME.intUserId && Rms.blnShowRole) {
            boolean isTeamPlayer = false;
            if (Param.getInstance().vTeam != null) {
              Enumeration enumPlayer = Param.getInstance().vTeam.elements();
              while (enumPlayer.hasMoreElements()) {
                TeamObject tmpObj = (TeamObject) enumPlayer.nextElement();
                if (tmpObj.strName.equals(player.strNickName)) {
                  isTeamPlayer = true;
                  break;
                }
              }
            }
            if (isTeamPlayer) {
              g.setColor(1631485);
              g.fillRect(x + player.bytTileX, y + player.bytTileY, 2, 2);
            } else {
              g.setColor(65280);
              g.fillRect(x + player.bytTileX, y + player.bytTileY, 2, 2);
            }
          } else {
            g.setColor(9556779);
            g.fillRect(x + ORPMe.ME.bytTileX, y + ORPMe.ME.bytTileY, 2, 2);
            int rolex = ORPMe.ME.bytTileX;
            int roley = ORPMe.ME.bytTileY;
            StringManager.drawShadowWord(g, "(" + rolex + "," + roley + ")", Macro.SCREEN_WIDTH - 2, this.mapTileHeight + 2 + 2 + Macro.FONTHEIGHT, 16777214, 6693397, 24);
            this.radaricon[4].drawAnimation(g, x + ORPMe.ME.bytTileX, y + ORPMe.ME.bytTileY);
          }
        }
      }
    }
  }

  private void drawGiftsCountDown(Graphics g, int x, int y) {
    if (Param.Gifts_Time_Cout_Down / 1000L > 0L) {
      int tmpTime = (int) Param.Gifts_Time_Cout_Down / 1000;
      short minites = (short)(tmpTime / 60);
      byte second = (byte)(tmpTime % 60);
      if (minites >= 0 && second >= 0 && Param.image_Gifts != null) {
        String giftTime = Common.strFormat(minites, 2) + ":" + Common.strFormat(second, 2);
        int giftTimeWidth = Macro.font.stringWidth(giftTime);
        int posX = Macro.SCREEN_WIDTH - 2;
        int posY = this.mapTileHeight + 2 + 2 + 2 * Macro.FONTHEIGHT;
        g.drawImage(Param.image_Gifts, Macro.SCREEN_WIDTH - 2 - giftTimeWidth - 2, posY, 24);
        StringManager.drawShadowWord(g, giftTime, Macro.SCREEN_WIDTH - 2, posY, 15326509, 7290894, 24);
      }
    }
  }

  private void initSkin() {
    ImageManager.getInstance();
    this.sprHotKey = new QSprite[2];
    this.Menukey = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId(this.MenuRescure, this.MenuRescure), this.MenuRescure, this.MenuRescure, GameControl.STRING_SPRITE_OTHER());
    this.Number = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId(this.NumberResource, this.NumberResource), this.NumberResource, this.NumberResource, "ingame");
    int i;
    for (i = 0; i < this.sprHotKey.length; ++i) {
      this.sprHotKey[i] = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("skillbar", i + "skillbar"), "skillbar", "skillbar", GameControl.STRING_IMAGE_UI());
    }
    this.sprHotKey[0].setAnimation(1);
    this.sprHotKey[1].setAnimation(2);
    this.RoleBM = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("role", "role"), "role", "role", "ui");
    this.TeamBM = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("team", "team"), "team", "team", "ui");
    this.newMail = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("newmail", "newmail"), "newmail", "newmail", "ui");
    this.sprPortraitRoleSelected = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("monsterhead", "monsterhead"), "monsterhead", "monsterhead", "ui");
    if (this.radaricon == null) {
      this.radaricon = new QSprite[5];
      for (i = 0; i < this.radaricon.length; ++i) {
        this.radaricon[i] = ImageManager.loadSpriteById(3, ImageManager.EncodespriteId("radaricon", String.valueOf(i)), "radaricon", "radaricon", "ingame");
      }
      for (i = 0; i < 5; ++i) {
        this.radaricon[i].setAnimation(6 + i);
      }
    }
    this.bytHotKeyBoxWidth = 22;
    this.bytHotKeyBoxHeight = 23;
    this.bytHotKeyIconDistance = 1;
    this.bytbHotKeyExepHeight = Macro.expRow_h;
    this.bytHotKeyBoxDistance = 0;
    this.shtHotKeyXOff = 21;
    this.shtDownHotKeyW = 202;
    this.shtDownHotKeyXOff = (short)((Macro.SCREEN_WIDTH - ((22 + this.bytHotKeyBoxDistance) * 9 - this.bytHotKeyBoxDistance) >> 1) + 11);
    this.LeftUpX = 26;
    this.LeftDownX = this.LeftUpX + 10;
    this.LeftDownY = Macro.SCREEN_HEIGHT - Macro.expRow_h - 23 - 16 - 5;
    this.LeftUpY = this.LeftDownY - 32 - 5;
    this.RightUpX = Macro.SCREEN_WIDTH - 10 - 16;
    this.RightUpY = this.LeftUpY;
    this.RightDownX = this.RightUpX - 10;
    this.RightDownY = this.LeftDownY;
    this.LeftCentreX = this.LeftDownX + 32 + 5;
    this.RightCentreX = this.RightDownX - 32 - 5;
    this.bytHotKeyBoxContentHeightYOff = -17;
  }

  private void updateSkin() {
    if (this.sprHotKey != null) {
      this.sprHotKey[0].update();
      this.sprHotKey[1].update();
    }
  }

  private void drawSkin(Graphics g) {
    int _drawframey = Macro.SCREEN_HEIGHT - Macro.expRow_h;
    this.drawChangeKey(g, this.shtDownHotKeyXOff, _drawframey + 23 + this.HideShurtCut - Macro.bytb3height);
    this.drawShortcutKeys(g, this.shtDownHotKeyXOff, _drawframey + this.HideShurtCut, this.bytShortcutKeysType);
    _drawframey -= Macro.bytb3height;
    DrawBase.drawBox(0, Macro.SCREEN_HEIGHT - Macro.expRow_h, Macro.SCREEN_WIDTH - 0, Macro.expRow_h, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_DARK
    },
    true);
    byte count = 10;
    byte exepBarNum = (byte)(count * ORPMe.ME.EXP / ORPMe.ME.NextEXP);
    if (exepBarNum >= count) {
      exepBarNum = count;
    }
    byte barWidth = (byte)((Macro.SCREEN_WIDTH - 3 * (count - 1) - 0) / count);
    short expBarHeight = (short)(Macro.expRow_h - 2);
    short expBarContentXOff = (short)((Macro.SCREEN_WIDTH - ((barWidth + 3) * count - 3)) / 2 + 0);
    g.setColor(IDefines.UI_THEME_BACKGROUND);
    short posX = expBarContentXOff;
    int expLength;
    for (expLength = 0; expLength < count; ++expLength) {
      g.fillRect(posX, Macro.SCREEN_HEIGHT - expBarHeight - 1, barWidth, expBarHeight);
      posX = (short)(posX + 3 + barWidth);
    }
    expLength = exepBarNum * 3 + (Macro.SCREEN_WIDTH - count * 3) * ORPMe.ME.EXP / ORPMe.ME.NextEXP;
    if (ORPMe.ME.EXP >= ORPMe.ME.NextEXP) {
      expLength = 0;
    }
    if (expLength > 0) {
      g.setColor(IDefines.UI_THEME_GOLD);
      g.fillRect(expBarContentXOff, Macro.SCREEN_HEIGHT - Macro.expRow_h + 1, expLength, expBarHeight);
      g.setColor(IDefines.UI_THEME_TEXT);
      g.drawLine(expBarContentXOff, Macro.SCREEN_HEIGHT - Macro.expRow_h + 1, expLength - expBarContentXOff, Macro.SCREEN_HEIGHT - Macro.expRow_h + 1);
      g.setColor(IDefines.UI_THEME_WINE);
      g.drawLine(expBarContentXOff, Macro.SCREEN_HEIGHT - Macro.expRow_h + 2, expLength - expBarContentXOff, Macro.SCREEN_HEIGHT - Macro.expRow_h + 2);
    }
    g.setColor(IDefines.UI_THEME_PANEL_LIGHT);
    posX = expBarContentXOff;
    for (int i = 0; i < count; ++i) {
      g.fillRect(posX + barWidth, Macro.SCREEN_HEIGHT - expBarHeight - 1, 3, expBarHeight);
      posX = (short)(posX + 3 + barWidth);
    }
    if (DCanvas.getInstance().blnIsTouch) {
      this.Menukey.drawAnimationFrame(g, 2, 0, this.LeftDownX, this.LeftDownY);
      this.Menukey.drawAnimationFrame(g, 5, 0, this.LeftCentreX, this.LeftDownY);
      this.Menukey.drawAnimationFrame(g, 3, 0, this.RightCentreX, this.RightDownY);
      this.Menukey.drawAnimationFrame(g, 4, 0, this.RightDownX, this.RightDownY);
    }
  }

  public void drawChangeKey(Graphics g, int _x, int _y) {
    this.drawChangeKey(g, _x, _y, (byte) - 1);
  }

  public void drawChangeKey(Graphics g, int _x, int _y, byte keyType) {
    if (keyType < 0) {
      keyType = this.bytShortcutKeysType;
    }
    if (keyType == 0) {
      this.sprHotKey[0].drawAnimation(g, _x + (22 + this.bytHotKeyBoxDistance) * 8, _y);
    } else {
      this.sprHotKey[1].drawAnimation(g, this.shtDownHotKeyXOff + (22 + this.bytHotKeyBoxDistance) * 8, _y);
    }
  }

  private void drawRoleHp(Graphics g, int _hp, int _hpMax, int _x, int _y) {

    if (_hp >= 0) {
      int bloodwidth = 12;
      int bloodheight = 25;
      int length = _hp * bloodheight / _hpMax;
      DrawBase.setClip(2 + _x, 3 + (bloodheight - length), bloodwidth, bloodheight);
      this.RoleBM.drawAnimationFrame(g, 1, 0, _x, _y);
      g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
  }

  private void drawRoleMp(Graphics g, int _mp, int _mpMax, int _x, int _y) {
    if (_mp > 0) {
      int magicdwidth = 12;
      int magicheight = 25;
      int length = _mp * magicheight / _mpMax;
      DrawBase.setClip(28 + _x, 3 + (magicheight - length), magicdwidth, magicheight);
      this.RoleBM.drawAnimationFrame(g, 2, 0, _x, _y);
      g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
  }

  private void drawTeamHp(Graphics g, int _hp, int _hpMax, int _x, int _y) {
    if (_hp >= 0) {
      int bloodwidth = 11;
      int bloodheight = 24;
      int length = _hp * bloodheight / _hpMax;
      DrawBase.setClip(_x, _y + (bloodheight - length), bloodwidth, bloodheight);
      this.TeamBM.drawAnimationFrame(g, 1, 0, _x, _y);
      g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
  }

  private void drawTeamMp(Graphics g, int _mp, int _mpMax, int _x, int _y) {
    if (_mp > 0) {
      int magicdwidth = 11;
      int magicheight = 24;
      int length = _mp * magicheight / _mpMax;
      DrawBase.setClip(24, _y + (magicheight - length), magicdwidth, magicheight);
      this.TeamBM.drawAnimationFrame(g, 2, 0, _x, _y);
      g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
  }

  // ======================= Thanh phim tat dong bo voi shortcut goc =======================
  public static final int HOTBAR_SLOTS = 7;
  /** Nhan phim cua tung o thanh ky nang (Q W E R T | D F). */
  public static final String HOTBAR_KEYS = "QWERTDF";
  private java.util.Hashtable hudIconCache = new java.util.Hashtable();

  /** Phong to icon x2 kieu pixel (co cache). */
  public Image hudScaled(Image src) {
    if (src == null) return null;
    Image c = (Image) this.hudIconCache.get(src);
    if (c != null) return c;
    try {
      int w = src.getWidth(), h = src.getHeight();
      int[] in = new int[w * h];
      src.getRGB(in, 0, w, 0, 0, w, h);
      int[] out = new int[w * h * 4];
      for (int y = 0; y < h; y++) {
        for (int x = 0; x < w; x++) {
          int p = in[y * w + x];
          int o = (y * 2) * (w * 2) + x * 2;
          out[o] = p;
          out[o + 1] = p;
          out[o + w * 2] = p;
          out[o + w * 2 + 1] = p;
        }
      }
      c = base.PngImage.create(out, w * 2, h * 2);
    } catch (Throwable t) {
      c = src;
    }
    if (this.hudIconCache.size() > 64) this.hudIconCache.clear();
    this.hudIconCache.put(src, c);
    return c;
  }

  /** Vi tri x cua o thu i. */
  public int hotbarSlotX(int x, int i, int s, int gap) {
    return x + i * (s + gap) + (i >= 5 ? (s >> 1) : 0);
  }

  public int hotbarWidth(int s, int gap) {
    return HOTBAR_SLOTS * (s + gap) - gap + (s >> 1);
  }

  private final java.util.Hashtable skillIconCache = new java.util.Hashtable();

  private int hotbarShortcutIndex(int slot) {
    if (slot < 0 || slot >= HOTBAR_SLOTS) return -1;
    DCanvas canvas = DCanvas.getInstance();
    if (canvas.bytDrawKeyIndex == null || slot >= canvas.bytDrawKeyIndex.length) return -1;
    int keyIndex = canvas.bytDrawKeyIndex[slot];
    if (keyIndex < 0) return -1;
    if (this.bytShortcutKeysType < 0 || this.bytShortcutKeysType > 1) return -1;
    int shortcutIndex = keyIndex + this.bytShortcutKeysType * 13;
    Param p = Param.getInstance();
    if (p.intShortcutKeys == null || shortcutIndex < 0 || shortcutIndex >= p.intShortcutKeys.length) return -1;
    return shortcutIndex;
  }

  private SkillObject hotbarSkill(int shortcutIndex) {
    Param p = Param.getInstance();
    if (p.intShortcutKeys == null || shortcutIndex < 0 || shortcutIndex >= p.intShortcutKeys.length
        || p.vSkillList == null) return null;
    int[] shortcut = p.intShortcutKeys[shortcutIndex];
    if (shortcut == null || shortcut.length <= 4 || shortcut[4] != 2) return null;
    int skillIndex = shortcut[3];
    if (skillIndex < 0 || skillIndex >= p.vSkillList.size()) return null;
    SkillObject skill = (SkillObject) p.vSkillList.elementAt(skillIndex);
    if (skill == null || skill.blnPassivity || skill.intId <= 0 || skill.intId != shortcut[0]) return null;
    return skill;
  }

  /** O phim tat thu slot dang trong (chua gan ky nang / vat pham / chuc nang nao). */
  public boolean hotbarEmpty(int slot) {
    int idx = this.hotbarShortcutIndex(slot);
    if (idx < 0) return false;   // o khong dung duoc: khong mo bang gan
    int[] sc = Param.getInstance().intShortcutKeys[idx];
    if (sc == null || sc.length <= 4) return true;
    if (sc[4] == 2) return this.hotbarSkill(idx) == null;
    if (sc[4] == 1) return sc[0] == 0;
    return sc[4] != 3;
  }

  /** O phim tat thu slot co the gan ky nang (co phim tuong ung tren thanh phim tat goc). */
  public boolean hotbarBindable(int slot) {
    return this.hotbarShortcutIndex(slot) >= 0;
  }

  /** Vi tri (trong Param.vSkillList) cua ky nang dang gan o o slot, -1 neu khong co. */
  public int hotbarSkillIndex(int slot) {
    int idx = this.hotbarShortcutIndex(slot);
    if (this.hotbarSkill(idx) == null) return -1;
    return Param.getInstance().intShortcutKeys[idx][3];
  }

  /**
   * Gan ky nang thu vIndex (trong Param.vSkillList) vao o phim tat slot: dung lai luong goc cua man
   * "Cai phim tat" (setSkillKey -> luu tren may + gui server 1043), nen ban J2ME / PC thay ngay.
   */
  public boolean hotbarBindSkill(int slot, int vIndex) {
    int idx = this.hotbarShortcutIndex(slot);
    Param p = Param.getInstance();
    if (idx < 0 || p.vSkillList == null || vIndex < 0 || vIndex >= p.vSkillList.size()) return false;
    SkillObject so = (SkillObject) p.vSkillList.elementAt(vIndex);
    if (so == null || so.blnPassivity || so.intId <= 0 || so.bytLv <= 0) return false;
    if (so.bytKey == idx && this.hotbarSkill(idx) == so) return true;
    this.setSkillKey(vIndex, (byte) idx);
    return true;
  }

  /** Icon ky nang (co cache), null neu khong co anh. */
  public Image skillIcon(SkillObject so) {
    if (so == null || so.shtIcon <= 0) return null;
    Integer key = new Integer(so.shtIcon);
    Image icon = (Image) this.skillIconCache.get(key);
    if (icon == null) {
      icon = ImageManager.CreateImage(String.valueOf(so.shtIcon), GameControl.STRING_IMAGE_PROP());
      if (icon != null) this.skillIconCache.put(key, icon);
    }
    return icon;
  }

  /** Execute the same configured shortcut as the original numeric-key bar. */
  public void hotbarPress(int i) {
    int shortcutIndex = this.hotbarShortcutIndex(i);
    if (shortcutIndex < 0 || ORPMe.ME == null) return;
    int[] shortcut = Param.getInstance().intShortcutKeys[shortcutIndex];
    if (shortcut == null || shortcut.length <= 4) return;
    if (shortcut[4] == 2 && this.hotbarSkill(shortcutIndex) == null) return;
    int keyIndex = DCanvas.getInstance().bytDrawKeyIndex[i];
    this.doKey(keyIndex);
    this.doMoveKey(keyIndex);
  }

  /**
   * Tam nut xac nhan (v) / huy (x) khi chon doi tuong. Ban dien thoai co cum ky nang: hai nut canh nhau
   * ngay tren cum ky nang ben phai; khong thi o vi tri cu (hai goc).
   */
  private boolean selOnPad() {
    return this.bytDrawType == 0 && ModernHud.on() && ModernHud.padTopY >= 0;
  }
  private int selStep() { return Math.max(38, ModernHud.padUnit); }
  private int ruX() { return this.selOnPad() ? ModernHud.padRightX - this.selStep() / 2 : this.RightUpX; }
  private int ruY() { return this.selOnPad() ? ModernHud.padTopY - this.selStep() / 2 : this.RightUpY; }
  private int luX() { return this.selOnPad() ? ModernHud.padRightX - this.selStep() * 3 / 2 - 6 : this.LeftUpX; }
  private int luY() { return this.selOnPad() ? this.ruY() : this.LeftUpY; }

  /**
   * Nut xac nhan (v): voi NPC / ruong / vat pham nhiem vu thi xac nhan nhu cu; voi quai va nguoi choi
   * khong danh nua (danh chi bang nut Danh) ma chuyen sang muc tieu ke tiep.
   */
  private void selConfirm() {
    byte t = Param.getInstance().bytSelectType;
    if (ModernHud.actionPad && (t == 2 || t == 3) && !ORPMe.ME.blnStall) {
      ORPMe.ME.cycleTarget();
      return;
    }
    ORPMe.ME.doLeftKey();
  }

  private int tgX() { return this.luX() - this.selStep() - 6; }
  /** Nut doi muc tieu cung hang voi xac nhan/huy, ben trai (hang nam tren ca cum ky nang). */
  private int tgY() { return this.ruY(); }

  /** Tu danh quai (nut tam ngam): tu chon quai gan nhat, danh, dung ky nang o phim tat khi hoi xong. */
  public static boolean autoFight;
  private long autoNext;

  private void autoFightTick() {
    if (!autoFight) return;
    ORPMe me = ORPMe.ME;
    DCanvas c = DCanvas.getInstance();
    if (me == null || !this.selOnPad() || !c.joystickWanted()) return;
    // tu di chuyen bang joystick / phim mui ten: tat tu danh
    if ((c.getKeyDown() & (Macro.KEY_UP | Macro.KEY_DOWN | Macro.KEY_LEFT | Macro.KEY_RIGHT)) != 0) {
      autoFight = false;
      c.addInformation("Tắt tự đánh quái");
      return;
    }
    long now = System.currentTimeMillis();
    if (now < this.autoNext) return;
    this.autoNext = now + 300;
    if (me.blnStall || me.bytState == 5) return;
    Param p = Param.getInstance();
    if (!(p.oSelectRole instanceof ORMonster) || !me.hasAttackTarget()) {
      me.autoTargetMonster();
      if (!(p.oSelectRole instanceof ORMonster) || !me.hasAttackTarget()) return;   // khong co quai gan
    }
    // Rubi: buff (ky nang ban than / ho tro) truoc, roi xoay vong het cac ky nang danh tren phim tat
    // Rubi: sua loi di chuyen - muc tieu bi cay/vat can chan tam nhin thi tu tim duong lai gan;
    // danh mai khong mat mau (ket) thi doi sang quai khac
    ORole t = p.oSelectRole;
    if (t.intUserId != this.autoTgtId) {
      this.autoTgtId = t.intUserId;
      this.autoTgtHp = t.intHP;
      this.autoTgtSince = now;
    } else if (t.intHP < this.autoTgtHp) {
      this.autoTgtHp = t.intHP;
      this.autoTgtSince = now;
    } else if (now - this.autoTgtSince > 2500 && !me.checkTask((byte) 1)) {
      ORPMe.autoSkipId = t.intUserId;   // 2.5 giay dung yen khong gay duoc sat thuong: doi quai ngay
      this.autoTgtId = -1;
      me.autoTargetMonster();
      return;
    }
    if (!me.autoCanHit()) {
      // bi che: di ngay toi gan quai (tim duong vong vat can), toi noi tu danh; dang di thi doi
      if (me.checkTask((byte) 1)) return;
      Macro.blnDistanceFarAStar = true;
      me.bytSelectPosArea = 2;
      me.intSelectSkillNum = -1;
      if (!this.setAStar(t.bytTileX, t.bytTileY)) {
        Macro.blnDistanceFarAStar = false;
        ORPMe.autoSkipId = t.intUserId;   // khong co duong toi: doi quai ngay
        this.autoTgtId = -1;
        me.autoTargetMonster();
      }
      return;
    }
    if (me.checkTask((byte) 1) && me.blnAstarMove) {
      me.delTask((byte) 1);   // da thay quai tren duong di: dung lai danh luon
      me.blnAstarMove = false;
      Macro.blnDistanceFarAStar = false;
    }
    for (int i = 0; i < HOTBAR_SLOTS; i++) {
      if (this.hotbarSkillReady(i) == 2) {
        this.hotbarPress(i);
        return;
      }
    }
    for (int k = 0; k < HOTBAR_SLOTS; k++) {
      int i = (this.autoIdx + k) % HOTBAR_SLOTS;
      if (this.hotbarSkillReady(i) == 1) {
        this.autoIdx = i + 1;
        this.hotbarPress(i);
        return;
      }
    }
    c.keyReleased(c.GAME_KEY_OK);   // danh thuong (nhu nut Danh)
  }

  private int autoIdx;
  private int autoTgtId = -1, autoTgtHp;
  private long autoTgtSince;

  /** O phim tat slot: 0 = khong dung duoc / dang hoi, 1 = ky nang danh da hoi xong, 2 = buff da hoi xong. */
  private int hotbarSkillReady(int slot) {
    try {
      int idx = this.hotbarShortcutIndex(slot);
      if (idx < 0) return 0;
      int[] sc = Param.getInstance().intShortcutKeys[idx];
      if (sc == null || sc.length <= 4 || sc[4] != 2) return 0;
      SkillObject so = this.hotbarSkill(idx);
      if (so == null || so.blnPassivity || so.intCDTime > 0 || ORPMe.ME.intSkillCDTime > 0) return 0;
      if (so.bytSelect == 1 && so.bytUserType == 1) return 1;   // can muc tieu la quai
      if (so.bytSelect == 1 && so.bytUserType == 3) return 0;   // hoi sinh dong doi: bo qua
      return 2;                                                 // tu buff / ho tro
    } catch (Exception e) {
      return 0;
    }
  }

  /** Nut tu danh (vi tri nut tam ngam cu): vong tron toi + tam ngam vang; dang bat: vien xanh sang nhap nhay + chu AUTO. */
  private void drawTargetButton(Graphics g) {
    int cx = this.tgX(), cy = this.tgY(), r = 18;
    if (autoFight) {
      int pr = r + 3 + (int) (DCanvas.frameCount / 3 % 3);
      g.setColor(0x3CFF7A);
      g.drawArc(cx - pr, cy - pr, pr * 2, pr * 2, 0, 360);
      g.drawArc(cx - pr + 1, cy - pr + 1, pr * 2 - 2, pr * 2 - 2, 0, 360);
    }
    g.setColor(0x000000);
    g.fillArc(cx - r + 1, cy - r + 2, r * 2, r * 2, 0, 360);
    g.setColor(0xF2D28A);
    g.fillArc(cx - r, cy - r, r * 2, r * 2, 0, 360);
    g.setColor(0x3A2414);
    g.fillArc(cx - r + 2, cy - r + 2, r * 2 - 4, r * 2 - 4, 0, 360);
    g.setColor(0xFFD35A);
    int c = r - 7;
    g.drawArc(cx - c, cy - c, c * 2, c * 2, 0, 360);
    g.drawArc(cx - c + 1, cy - c + 1, c * 2 - 2, c * 2 - 2, 0, 360);
    g.fillRect(cx - 1, cy - r + 4, 3, 7);
    g.fillRect(cx - 1, cy + r - 11, 3, 7);
    g.fillRect(cx - r + 4, cy - 1, 7, 3);
    g.fillRect(cx + r - 11, cy - 1, 7, 3);
    g.setColor(autoFight ? 0x3CFF7A : 0xFF5A3C);
    g.fillArc(cx - 2, cy - 2, 5, 5, 0, 360);
    javax.microedition.lcdui.Font old = g.getFont();
    javax.microedition.lcdui.Font f = javax.microedition.lcdui.Font.getFont(old.getFace(), javax.microedition.lcdui.Font.STYLE_BOLD, javax.microedition.lcdui.Font.SIZE_SMALL);
    g.setFont(f);
    String t = "AUTO";
    UiSkin.shadowText(t, cx - f.stringWidth(t) / 2, cy + r + 1, autoFight ? 0x3CFF7A : 0xF2D28A);
    g.setFont(old);
  }

  /** Ve icon + hoi chieu cua o phim tat thu slot (0 = Q ...) tai (x, y) canh s. */
  public void drawHotbarSlot(Graphics g, int slot, int x, int y, int s) {
    this.drawShortcutSlot(g, x, y, s, this.hotbarShortcutIndex(slot));
  }

  /** Ten ngan cua o phim tat (ten ky nang), "" neu khong co. Dung cho nhan duoi o ky nang ban dien thoai. */
  public String hotbarLabel(int slot) {
    try {
      int idx = this.hotbarShortcutIndex(slot);
      Param p = Param.getInstance();
      if (idx < 0 || p.intShortcutKeys == null || idx >= p.intShortcutKeys.length
          || p.intShortcutKeys[idx] == null || p.intShortcutKeys[idx].length <= 4) return "";
      if (p.intShortcutKeys[idx][4] == 2) {
        SkillObject so = this.hotbarSkill(idx);
        if (so == null) so = (SkillObject) p.vSkillList.elementAt(p.intShortcutKeys[idx][3]);
        return so != null && so.strName != null ? so.strName : "";
      }
    } catch (Exception e) {
    }
    return "";
  }

  public void drawModernHotbar(Graphics g, int x, int y, int s, int gap) {
    boolean big = s >= 34;
    for (int i = 0; i < HOTBAR_SLOTS; i++) {
      int sx = this.hotbarSlotX(x, i, s, gap);
      // o: nen mo trong suot (nhin xuyen ban do), vien nhat
      UiSkin.glass(sx + 1, y + 1, s - 2, s - 2, 0x24323C, 150);
      g.setColor(0x6E7C86);
      g.drawRect(sx, y, s - 1, s - 1);
      int idx = this.hotbarShortcutIndex(i);
      this.drawShortcutSlot(g, sx, y, s, idx);
      String kl = HOTBAR_KEYS.substring(i, i + 1);
      UiSkin.shadowText(kl, sx + 3, y + 1, 0xFFE9A8);
    }
  }

  /**
   * Ve noi dung 1 o phim tat (icon ky nang/vat pham, hoi chieu, so luong) - dung chung cho thanh phim tat
   * man hinh chinh va bang "Dat phim tat" de hai noi luon giong nhau. idx = chi so trong intShortcutKeys.
   */
  public void drawShortcutSlot(Graphics g, int sx, int y, int s, int idx) {
    int type = 0;
    Image icon = null;
    SkillObject direct = null;
    Param p = Param.getInstance();
    if (idx >= 0 && p.intShortcutKeys != null && idx < p.intShortcutKeys.length
        && p.intShortcutKeys[idx] != null && p.intShortcutKeys[idx].length > 4) {
      int[] shortcut = p.intShortcutKeys[idx];
      type = shortcut[4];
      if (type == 2) {
        direct = this.hotbarSkill(idx);
        if (direct != null && direct.shtIcon > 0) {
          Integer key = new Integer(direct.shtIcon);
          icon = (Image) this.skillIconCache.get(key);
          if (icon == null) {
            icon = ImageManager.CreateImage(String.valueOf(direct.shtIcon), GameControl.STRING_IMAGE_PROP());
            if (icon != null) this.skillIconCache.put(key, icon);
          }
        }
      } else if ((type == 1 || type == 3) && p.imgShortcutKeys != null && idx < p.imgShortcutKeys.length) {
        if (p.imgShortcutKeys[idx] == null && p.shtShortcutKeysId != null
            && idx < p.shtShortcutKeysId.length && p.shtShortcutKeysId[idx] > 0) {
          String imageType = type == 1 ? GameControl.STRING_IMAGE_SYS() : GameControl.STRING_IMAGE_PROP();
          p.imgShortcutKeys[idx] = ImageManager.CreateImage(String.valueOf(p.shtShortcutKeysId[idx]), imageType);
        }
        icon = p.imgShortcutKeys[idx];
      }
    }
    if (icon != null) {
      // nen do cho ky nang / thuoc giong mau, vien den
      g.setColor(0x0C0806);
      g.drawRect(sx, y, s - 1, s - 1);
      g.setColor(type == 3 ? 0x7A1A16 : 0x6B1A1C);
      g.fillRect(sx + 1, y + 1, s - 2, s - 2);
      base.HdWorld.drawIcon(g, icon, sx, y, s, 34);
      // hoi chieu: phu toi tu duoi len
      int frac = 0;   // 0..1000
      try {
        if (type == 2) {
          SkillObject so = direct != null ? direct : (SkillObject) Param.getInstance().vSkillList.elementAt(Param.getInstance().intShortcutKeys[idx][3]);
          if (so.intCDTime > 0 && so.intCDTime >= ORPMe.ME.intSkillCDTime && so.intCDTimeMax > 0) {
            frac = so.intCDTime * 1000 / so.intCDTimeMax;
          } else if (ORPMe.ME.intSkillCDTime > 0) {
            frac = ORPMe.ME.intSkillCDTime * 1000 / 1500;
          }
        } else if (type == 3) {
          int cd = p.intShortcutKeys[idx][1];
          int cdMax = p.intShortcutKeys[idx][2];
          if (cd > 0 && cd >= ORPMe.ME.intGoodsCDTime && cdMax > 0) {
            frac = cd * 1000 / cdMax;
          } else if (ORPMe.ME.intGoodsCDTime > 0) {
            frac = ORPMe.ME.intGoodsCDTime * 1000 / 1500;
          }
        }
      } catch (Exception e) {
        frac = 0;
      }
      if (frac > 1000) frac = 1000;
      if (frac > 0) {
        int ch = (s - 2) * frac / 1000;
        UiSkin.glass(sx + 1, y + s - 1 - ch, s - 2, ch, 0x000000, 160);
      }
      if (type == 3) {
        int cnt = p.intShortcutKeys[idx][5];
        if (cnt <= 0) {
          UiSkin.glass(sx + 1, y + 1, s - 2, s - 2, 0x000000, 150);
        }
        String n = String.valueOf(Math.max(0, cnt));
        UiSkin.shadowText(n, sx + s - 2 - Macro.font.stringWidth(n), y + s - Macro.FONTHEIGHT, 0xFFFFFF);
      }
    }
  }

  /** Ten phim cua o phim tat (giong nhau o thanh phim tat va bang dat phim tat). */
  public static String keyLabel(int keyIndex) {
    if (keyIndex >= 0 && keyIndex <= 8) return String.valueOf(keyIndex + 1);
    return "";
  }

  /** Ve nhan phim o goc tren trai o: so 1-9, hoac mui ten cho cac phim huong (chi so 9-12). */
  public static void drawKeyLabel(Graphics g, int keyIndex, int x, int y) {
    if (keyIndex < 0) return;
    int h = Macro.FONTHEIGHT - 2;
    String t = keyLabel(keyIndex);
    int w = t.length() > 0 ? Macro.font.stringWidth(t) + 5 : h;
    UiSkin.glass(x, y, w, h, 0x000000, 170);
    if (t.length() > 0) {
      UiSkin.text(t, x + 3, y + ((h - Macro.FONTHEIGHT) >> 1), 0xFFE9A8);
      return;
    }
    // 9 = len, 10 = trai, 11 = phai, 12 = xuong (thu tu _index trong DCanvas.updateMoveKey)
    int cx = x + (w >> 1), cy = y + (h >> 1), r = Math.max(2, h / 3);
    g.setColor(0xFFE9A8);
    switch (keyIndex) {
    case 9: g.fillTriangle(cx - r, cy + r / 2 + 1, cx + r, cy + r / 2 + 1, cx, cy - r); break;
    case 12: g.fillTriangle(cx - r, cy - r / 2, cx + r, cy - r / 2, cx, cy + r + 1); break;
    case 10: g.fillTriangle(cx + r / 2 + 1, cy - r, cx + r / 2 + 1, cy + r, cx - r, cy); break;
    default: g.fillTriangle(cx - r / 2, cy - r, cx - r / 2, cy + r, cx + r + 1, cy); break;
    }
  }

  public void drawShortcutKeys(Graphics g, int _drawx, int _drawy, byte _num) {
    int posX = _drawx;
    for (byte i = 0; i < 8; ++i) {
      this.sprHotKey[0].drawAnimationFrame(g, 0, 0, posX, _drawy);
      posX += this.bytHotKeyBoxWidth + this.bytHotKeyBoxDistance;
    }
    _drawx -= this.bytHotKeyBoxWidth / 2 - 3;
    _drawy -= 23;
    byte i;
    int _drawframex;
    for (i = 0; i < 8; ++i) {
      int _index = DCanvas.getInstance().bytDrawKeyIndex[i] + _num * 13;
      try {
        int m;
        if (Param.getInstance().intShortcutKeys[_index][4] == 2) {
          _drawframex = _drawx + i * (this.bytHotKeyBoxWidth + this.bytHotKeyBoxDistance) + this.bytHotKeyIconDistance;
          if (Param.getInstance().imgShortcutKeys[_index] == null && Param.getInstance().shtShortcutKeysId[_index] > 0) {
            Param.getInstance().imgShortcutKeys[_index] = ImageManager.CreateImage(String.valueOf(Param.getInstance().shtShortcutKeysId[_index]), GameControl.STRING_IMAGE_PROP());
          }
          DrawBase.drawImage(Param.getInstance().imgShortcutKeys[_index], _drawframex - 1, _drawy + 3, 20);
          SkillObject so = (SkillObject) Param.getInstance().vSkillList.elementAt(Param.getInstance().intShortcutKeys[_index][3]);
          if (so.intCDTime > 0 && so.intCDTime >= ORPMe.ME.intSkillCDTime) {
            m = so.intCDTime * 16 / so.intCDTimeMax;
            g.drawRGB(Param.getInstance().intsSkillColor, 0, 16, _drawframex - 1, _drawy + 16 - m + 3, 16, m, true);
          } else if (ORPMe.ME.intSkillCDTime > 0) {
            m = ORPMe.ME.intSkillCDTime * 16 / 1500;
            g.drawRGB(Param.getInstance().intsSkillColor, 0, 16, _drawframex - 1, _drawy + 16 - m + 3, 16, m, true);
          }
        } else if (Param.getInstance().intShortcutKeys[_index][4] == 3) {
          _drawframex = _drawx + i * (this.bytHotKeyBoxWidth + this.bytHotKeyBoxDistance) + this.bytHotKeyIconDistance;
          if (Param.getInstance().imgShortcutKeys[_index] == null && Param.getInstance().shtShortcutKeysId[_index] > 0) {
            Param.getInstance().imgShortcutKeys[_index] = ImageManager.CreateImage(String.valueOf(Param.getInstance().shtShortcutKeysId[_index]), GameControl.STRING_IMAGE_PROP());
          }
          DrawBase.drawImage(Param.getInstance().imgShortcutKeys[_index], _drawframex - 1, _drawy + 3, 20);
          if (Param.getInstance().intShortcutKeys[_index][1] > 0 && Param.getInstance().intShortcutKeys[_index][1] >= ORPMe.ME.intGoodsCDTime) {
            m = Param.getInstance().intShortcutKeys[_index][1] * 16 / Param.getInstance().intShortcutKeys[_index][2];
            g.drawRGB(Param.getInstance().intsSkillColor, 0, 16, _drawframex - 1, _drawy + 16 - m + 3, 16, m, true);
          } else if (ORPMe.ME.intGoodsCDTime > 0) {
            m = ORPMe.ME.intGoodsCDTime * 16 / 1500;
            g.drawRGB(Param.getInstance().intsSkillColor, 0, 16, _drawframex - 1, _drawy + 16 - m + 3, 16, m, true);
          }
          if (Param.getInstance().intShortcutKeys[_index][5] == 0) {
            DrawBase.drawRGB(DCanvas.gameG, (byte) 2, _drawframex - 1, _drawy + 3 + 1, 16, 16);
          }
        } else if (Param.getInstance().intShortcutKeys[_index][4] == 1 && Param.getInstance().intShortcutKeys[_index][0] != 0) {
          _drawframex = _drawx + i * (this.bytHotKeyBoxWidth + this.bytHotKeyBoxDistance) + this.bytHotKeyIconDistance;
          if (Param.getInstance().imgShortcutKeys[_index] == null && Param.getInstance().shtShortcutKeysId[_index] > 0) {
            Param.getInstance().imgShortcutKeys[_index] = ImageManager.CreateImage(String.valueOf(Param.getInstance().shtShortcutKeysId[_index]), GameControl.STRING_IMAGE_SYS());
          }
          DrawBase.drawImage(Param.getInstance().imgShortcutKeys[_index], _drawframex - 1, _drawy + 3, 20);
        }
      } catch(Exception var13) {
        var13.printStackTrace();
      }
    }
    _drawx = _drawx;
    for (i = 0; i < 9; ++i) {
      _drawframex = _drawx + i * (this.bytHotKeyBoxWidth + this.bytHotKeyBoxDistance) + this.bytHotKeyIconDistance;
      this.drawWhiteKey(g, DCanvas.getInstance().bytDrawKeyIndex[i], _drawframex - 1, _drawy + 2);
    }
  }

  public void drawHP(Graphics g, int _x, int _y, int _hp, int _hpMax, int _c1, int _c2) {
    _x -= 12;
    _y -= 5;
    g.setColor(IDefines.UI_THEME_PANEL_DARK);
    g.fillRect(_x, _y, 25, 2);
    g.setColor(IDefines.UI_THEME_BRONZE);
    g.drawRect(_x - 1, _y - 1, 26, 3);
    if (_hp > 0) {
      int _HP_x = _hp * 24 / _hpMax;
      g.setColor(_c1);
      g.drawLine(_x, _y, _x + _HP_x, _y);
      g.setColor(_c2);
      g.drawLine(_x, _y + 1, _x + _HP_x, _y + 1);
    }
  }

  public void drawSmallMap(Graphics g) {
    // dang tai ban do the gioi tu may chu (anh chua co): giu ban do khu vuc lam nen, khong loe ra canh game
    boolean _waitWorld = this.bytMapState == 2 && Map.getInstance().imgWorldMap == null && Map.getInstance().imgAreaMap != null;
    if (_waitWorld && this.sprSmallMapIcon != null) {
      g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
      g.setColor(0x1A120C);
      g.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
      Map.getInstance().imgAreaMap.drawAnimationFrame(g, 0, 0, -Param.getInstance().SMALL_MAP_CAMERAX, -Param.getInstance().SMALL_MAP_CAMERAY);
      return;
    }
    if ((this.bytMapState == 1 && Map.getInstance().imgAreaMap != null || this.bytMapState == 2 && Map.getInstance().imgWorldMap != null) && this.sprSmallMapIcon != null) {
      // nen toi phu ca man hinh (anh ban do co the nho hon man hinh va duoc can giua)
      g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
      g.setColor(0x1A120C);
      g.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
      if (this.bytMapState == 1) {
        Map.getInstance().imgAreaMap.drawAnimationFrame(g, 0, 0, -Param.getInstance().SMALL_MAP_CAMERAX, -Param.getInstance().SMALL_MAP_CAMERAY);
      } else if (this.bytMapState == 2) {
        Map.getInstance().imgWorldMap.drawAnimationFrame(g, 0, 0, -Param.getInstance().SMALL_MAP_CAMERAX, -Param.getInstance().SMALL_MAP_CAMERAY);
      }
      if (this.shtsMapPlaceXY != null && (this.bytMapState == 1 || this.bytMapState == 2)) {
        int flagX = this.shtMoveMapFlagXY[0] - Param.getInstance().SMALL_MAP_CAMERAX;
        int flagY = this.shtMoveMapFlagXY[1] - Param.getInstance().SMALL_MAP_CAMERAY;
        if (this.sprSmallMapIcon != null && this.sprSmallMapIcon.getAnimation() != -1) {
          this.sprSmallMapIcon.drawAnimation(g, flagX, flagY);
        }
        if (this.bytMoveMapPointXY != -1 && popupDialogInstance != null) {
          popupDialogInstance.drawPopupDialog(g);
        }
        if (this.bytMoveMapPointXYCurrent >= 0) {
          int portraintX = this.shtsMapPlaceXY[this.bytMoveMapPointXYCurrent][0] - Param.getInstance().SMALL_MAP_CAMERAX;
          int portraintY = this.shtsMapPlaceXY[this.bytMoveMapPointXYCurrent][1] - Param.getInstance().SMALL_MAP_CAMERAY;
          if (Param.getInstance().sprRolePortrait != null && ORPMe.ME.bytDrawPortraitId >= 0) {
            Param.getInstance().sprRolePortrait.drawAnimationFrame(g, ORPMe.ME.bytDrawPortraitId, 0, portraintX, portraintY);
          }
        }
      }
      if (DCanvas.getInstance().UHandle == null) {   // menu Thao Tac dang mo ve nut cua no o cung cho
        // ban cam ung: an "Thao Tac" (cham vao dia danh da mo menu), Tro Ve = dau X
        byte lw = this.bytsButtonType[1] == 4 && common.UiSkin.enabled() ? (byte) 100 : this.bytsButtonType[1];
        DCanvas.getInstance().drawSoftkey(g, this.bytsButtonType[0], lw, this.bytsButtonType[2], this.blnIsThis);
      }
    }
  }

  private void drawTeam(Graphics g) {
    short _drawY = 34;
    if (Param.getInstance().bytsMyTeam != null) {
      for (byte i = 0; i < Param.getInstance().bytsMyTeam.length; ++i) {
        byte _place = Param.getInstance().bytsMyTeam[i];
        TeamObject _to = (TeamObject) Param.getInstance().vTeam.elementAt(_place);
        this.drawTeamImageOption(g, _to, (short) 1, _drawY, (byte) 20);
        if (_to.bytType != 1 && _to.bytTroopRank != -1) {
          this.drawTeamRank(g, _to.bytTroopRank, 1, _drawY);
        }
        _drawY = (short)(_drawY + 34);
      }
    }
  }

  private void drawRoleState(Graphics g, int _x, int _y) {
    Image iconBg = null;
    Image icon = null;
    if (this.shtStateIcon != null) {
      for (int i = 0; i < this.shtStateIcon.length; ++i) {
        icon = this.getStateIcon(this.shtStateIcon[i]);
        if (icon != null) {
          DrawBase.drawImage(icon, _x, _y, 20);
        }
        _x += 10;
      }
    }
  }

  private void drawProtraitLhp(Graphics g, int _hp, int _hpMax, int _x, int _y) {
    if (_hp != 0) {
      int length = _hp * 39 / _hpMax;
      g.setColor(14943744);
      g.drawLine(_x, _y, _x + length, _y);
      g.setColor(16759730);
      g.drawLine(_x, _y + 1, _x + length, _y + 1);
      g.setColor(16717070);
      g.drawLine(_x, _y + 3, _x + length, _y + 3);
      g.setColor(11929088);
      g.drawLine(_x, _y + 2, _x + length, _y + 2);
      g.drawLine(_x - 1, _y + 1, _x - 1, _y + 2);
      if (_hp == _hpMax) {
        g.drawLine(_x + length + 1, _y + 1, _x + length + 1, _y + 2);
      }
    }
  }

  private void drawProtraitLmp(Graphics g, int _mp, int _mpMax, int _x, int _y) {
    if (_mp != 0) {
      int length = _mp * 39 / _mpMax;
      g.setColor(3612671);
      g.drawLine(_x, _y, _x + length, _y);
      g.setColor(11717117);
      g.drawLine(_x, _y + 1, _x + length, _y + 1);
      g.setColor(2777853);
      g.drawLine(_x, _y + 3, _x + length, _y + 3);
      g.setColor(3612671);
      g.drawLine(_x - 1, _y + 1, _x - 1, _y + 2);
      g.drawLine(_x, _y + 2, _x + length, _y + 2);
      if (_mp == _mpMax) {
        g.drawLine(_x + length + 1, _y + 1, _x + length + 1, _y + 2);
      }
    }
  }

  private void drawProtraitRhp(Graphics g, int _hp, int _hpMax, int _x, int _y) {
    if (_hp != 0) {
      int maxWidth = 39;
      int length = _hp * maxWidth / _hpMax;
      drawThemeBar(g, _x, _y, maxWidth, length, IDefines.UI_THEME_HP, IDefines.UI_THEME_HP_DARK);
    }
  }

  /** Thanh kieu longtinh.net: nen go dam, vien dong, than mau co dai sang phia tren. Ve tu phai sang trai. */
  private void drawThemeBar(Graphics g, int _x, int _y, int maxWidth, int length, int cMain, int cDark) {
    if (length > maxWidth) length = maxWidth;
    if (length < 0) length = 0;
    g.setColor(IDefines.UI_THEME_PANEL_DARK);
    g.fillRect(_x - maxWidth - 1, _y - 1, maxWidth + 2, 6);
    g.setColor(IDefines.UI_THEME_BRONZE);
    g.drawRect(_x - maxWidth - 2, _y - 2, maxWidth + 3, 7);
    if (length > 0) {
      g.setColor(cMain);
      g.fillRect(_x - length, _y, length, 4);
      g.setColor(0xFFFFFF);
      g.drawLine(_x - length, _y, _x - 1, _y);
      g.setColor(cDark);
      g.drawLine(_x - length, _y + 3, _x - 1, _y + 3);
    }
  }

  private void drawProtraitRmp(Graphics g, int _mp, int _mpMax, int _x, int _y) {
    if (_mp != 0) {
      int maxWidth = 39;
      int length = _mp * maxWidth / _mpMax;
      drawThemeBar(g, _x, _y, maxWidth, length, IDefines.UI_THEME_MP, IDefines.UI_THEME_MP_DARK);
    }
  }

  private void drawProtraitRpower(Graphics g, int _mp, int _x, int _y) {
    int length = _mp * 30 / 100 - 1;
    g.setColor(14702615);
    g.drawLine(_x + 1, _y + 1, _x + 1, _y + 2);
    if (_mp != 0) {
      g.drawLine(_x, _y + 2, _x - length, _y + 2);
      g.setColor(14702615);
      g.drawLine(_x, _y, _x - length, _y);
      g.setColor(16775016);
      g.drawLine(_x, _y + 1, _x - length, _y + 1);
      g.setColor(16736258);
      g.drawLine(_x, _y + 3, _x - length, _y + 3);
    }
    g.setColor(424284);
    g.drawLine(_x - 30, _y + 1, _x - 30, _y + 2);
    if (_mp != 100) {
      g.drawLine(_x - length - 1, _y + 2, _x - 29, _y + 2);
      g.setColor(424284);
      g.drawLine(_x - length - 1, _y, _x - 29, _y);
      g.setColor(4325002);
      g.drawLine(_x - length - 1, _y + 1, _x - 29, _y + 1);
      g.setColor(428112);
      g.drawLine(_x - length - 1, _y + 3, _x - 29, _y + 3);
    }
  }

  private void drawPortrait(Graphics g) {
    try {
      byte _drawMePortraitX;
      if (Rms.bytPortrait != 0 && Rms.bytPortrait != -1) {
        _drawMePortraitX = 19;
        this._drawMeOffX = 0;
      } else {
        _drawMePortraitX = 39;
        this._drawMeOffX = 20;
      }
      byte _drawMePortraitY = 15;
      this.RoleBM.drawAnimationFrame(g, 0, 0, this._drawMeOffX, 0);
      this.drawRoleHp(g, ORPMe.ME.intHP, ORPMe.ME.intHPMax, this._drawMeOffX, 0);
      this.drawRoleMp(g, ORPMe.ME.intMP, ORPMe.ME.intMPMax, this._drawMeOffX, 0);
      Param.getInstance().sprRolePortrait.drawAnimationFrame(g, ORPMe.ME.bytDrawPortraitId, 0, _drawMePortraitX + 2, _drawMePortraitY);
      this.drawMeLv(g, this.shtHotKeyXOff + 2 + this._drawMeOffX, this.headheight - 8);
      this.drawRoleState(g, 50 + this._drawMeOffX, 6);
      ORPMe.ME.drawEffect(g, (short)(Param.GAME_UI_ME_DRAWBUFFX + this._drawMeOffX), Param.GAME_UI_ME_DRAWBUFFY);
      if (Param.getInstance().intSelectId >= 0) {
        int miniWidth = Param.getInstance().shtMapMaxWidth / 16 + 4;
        int _drawSelectPortraitY = 3;
        int _drawSelectPortraitX = Macro.SCREEN_WIDTH - 3 - miniWidth;
        int _drawSelectPortraitCenterX = _drawSelectPortraitX - 12;
        int _drawSelectPortraitCenterY = _drawSelectPortraitY + 12;
        int _drawSelectPortraitHPMPX = _drawSelectPortraitX - 25 - 3;
        int _drawSelectPortraitHPY = _drawSelectPortraitY + 7;
        int _drawSelectPortraitMPY = _drawSelectPortraitY + 14;
        int _drawSelectPortraitLvY = _drawSelectPortraitY + 17;
        if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.bytType == 3 && ((ORMonster) Param.getInstance().oSelectRole).blnIsBoss) {
          this.sprPortraitRoleSelected.drawAnimationFrame(g, 0, 1, _drawSelectPortraitX, _drawSelectPortraitY);
        } else {
          this.sprPortraitRoleSelected.drawAnimationFrame(g, 0, 0, _drawSelectPortraitX, _drawSelectPortraitY);
        }
        if (Param.getInstance().oSelectRole != null) {
          if (Param.getInstance().bytSelectType == 3) {
            Param.getInstance().oSelectRole.sprInstance.drawAnimationFrame(g, 0, 0, _drawSelectPortraitCenterX, _drawSelectPortraitCenterY);
            this.drawProtraitRmp(g, Param.getInstance().oSelectRole.intMP, Param.getInstance().oSelectRole.intMPMax, _drawSelectPortraitHPMPX, _drawSelectPortraitMPY);
          } else {
            if (Param.getInstance().oSelectRole.bytState != 5) {
              Param.getInstance().sprRolePortrait.drawAnimationFrame(g, Param.getInstance().oSelectRole.bytDrawPortraitId, 0, _drawSelectPortraitCenterX, _drawSelectPortraitCenterY);
            } else {
              DrawBase.drawRegion(Param.getInstance().imgDead, _drawSelectPortraitCenterX, _drawSelectPortraitCenterY, Param.getInstance().oSelectRole.bytFrameIndex * 12, 0, 12, 23, 0, 3);
            }
            if (Param.getInstance().oSelectRole.blnUseMp) {
              this.drawProtraitRmp(g, Param.getInstance().oSelectRole.intMP, Param.getInstance().oSelectRole.intMPMax, _drawSelectPortraitHPMPX, _drawSelectPortraitMPY);
            } else {
              this.drawProtraitRpower(g, Param.getInstance().oSelectRole.intMP, _drawSelectPortraitHPMPX, _drawSelectPortraitMPY);
            }
          }
          this.drawProtraitRhp(g, Param.getInstance().oSelectRole.intHP, Param.getInstance().oSelectRole.intHPMax, _drawSelectPortraitHPMPX, _drawSelectPortraitHPY);
          this.drawSelLv(g, _drawSelectPortraitHPMPX, _drawSelectPortraitLvY);
          Param.GAME_UI_ROLE_DRAWBUFFX = (short) _drawSelectPortraitX;
          Param.GAME_UI_ROLE_DRAWBUFFY = (short)(_drawSelectPortraitY + 25 + 2);
          Param.getInstance().oSelectRole.drawEffect(g, Param.GAME_UI_ROLE_DRAWBUFFX, Param.GAME_UI_ROLE_DRAWBUFFY);
        } else if (Param.getInstance().oSelectNpc != null && Param.getInstance().oSelectNpc.blnNpc) {
          Param.getInstance().oSelectNpc.sprInstance.drawAnimationFrame(g, 0, 0, _drawSelectPortraitCenterX, _drawSelectPortraitCenterY);
          this.drawProtraitRmp(g, 1, 1, _drawSelectPortraitHPMPX, _drawSelectPortraitMPY);
          this.drawProtraitRhp(g, 1, 1, _drawSelectPortraitHPMPX, _drawSelectPortraitHPY);
        } else if (Param.getInstance().bSelectBox != null) {
          this.drawProtraitRmp(g, 1, 1, _drawSelectPortraitHPMPX, _drawSelectPortraitMPY);
          this.drawProtraitRhp(g, 1, 1, _drawSelectPortraitHPMPX, _drawSelectPortraitHPY);
          Param.getInstance().bSelectBox.sprInstance.drawAnimationFrame(g, 0, 0, _drawSelectPortraitCenterX, _drawSelectPortraitCenterY);
        } else if (Param.getInstance().bSelectTask != null) {
          Param.getInstance().bSelectTask.sprInstance.drawAnimationFrame(g, 0, 0, _drawSelectPortraitCenterX, _drawSelectPortraitCenterY);
        }
      }
      if (this.bytBuffIndex >= 0) {
        g.setColor(3067381);
        if (this.bytBuffIndex / 10 < 2) {
          g.drawRect(Param.GAME_UI_ME_DRAWBUFFX - 1 + this.bytBuffIndex % 10 * 9 + this._drawMeOffX, Param.GAME_UI_ME_DRAWBUFFY - 1 + this.bytBuffIndex / 10 * 9, 9, 9);
        } else {
          g.drawRect(Param.GAME_UI_ROLE_DRAWBUFFX - this.bytBuffIndex % 10 * 9 - 9 + this._drawMeOffX, Param.GAME_UI_ROLE_DRAWBUFFY - 1 + (this.bytBuffIndex - 20) / 10 * 9, 9, 9);
        }
      }
    } catch(Exception var15) {
      var15.printStackTrace();
    }
  }

  private void updatePortrait() {}

  private void drawMagic(Graphics g) {
    if (ORPMe.ME.shtMagicTimeMax <= 0) {
      DebugFrame.getInstance().logIn("Error! 蓄力技能持续时间数据错误!");
    } else {
      int x = (Macro.SCREEN_WIDTH - this.shtMagiclength) / 2;
      int y = Macro.SCREEN_HEIGHT * 9 / 14;
      int _dx = this.shtMagiclength - ORPMe.ME.shtMagicTime * this.shtMagiclength / ORPMe.ME.shtMagicTimeMax;
      this.drawMagicBar(g, x, y, _dx, this.shtMagiclength);
      this.drawWhiteNum(g, ORPMe.ME.shtMagicTime / 1000, ORPMe.ME.shtMagicTime % 1000 / 100, x, y + 9, 4);
    }
  }

  public void drawMagicBar(Graphics g, int _x, int _y, int _dx, int _length) {
    g.setColor(16777215);
    g.fillRect(_x - 1, _y - 1, _length + 2, 9);
    g.setColor(12952426);
    g.fillRect(_x, _y, _length, 6);
    g.setColor(13072133);
    g.drawLine(_x, _y, _x + _length - 1, _y);
    g.setColor(8865578);
    g.drawLine(_x, _y + 1, _x + _length - 1, _y + 1);
    g.setColor(16753699);
    g.drawLine(_x, _y + 6, _x + _length - 1, _y + 6);
    g.setColor(556194);
    g.drawLine(_x, _y + 1, _x + _dx - 1, _y + 1);
    g.setColor(5830653);
    g.fillRect(_x, _y + 2, _dx, 3);
    g.setColor(1819385);
    g.drawLine(_x, _y + 5, _x + _dx - 1, _y + 5);
  }

  private void drawSelect(Graphics g, int _x, int _y, byte _num, boolean _type) {
    _x -= Param.getInstance().CAMERAX;
    _y -= Param.getInstance().CAMERAY;
    byte selectIndex = this.getSelectSize(_num);
    if (selectIndex > -1) {
      if (_type) {
        if (Param.getInstance().redSelect.getAnimation() != selectIndex) {
          Param.getInstance().redSelect.setAnimation(selectIndex);
        }
        Param.getInstance().redSelect.drawAnimation(g, _x, _y);
      } else {
        if (Param.getInstance().blueSelect.getAnimation() != selectIndex) {
          Param.getInstance().blueSelect.setAnimation(selectIndex);
        }
        Param.getInstance().blueSelect.drawAnimation(g, _x, _y);
      }
    }
  }

  private void JudgeChooseGoal() {
    if (ORPMe.ME.pointFrame && DCanvas.getInstance().blnPointerPressed) {
      int yOffHeight = 0;
      if (Param.getInstance().bytSelectType == 1) {
        yOffHeight = 0;
      } else if (Param.getInstance().bytSelectType == 3) {
        yOffHeight = 4;
      }
      if (Param.getInstance().bytSelectType == 1) {
        if (Param.getInstance().oSelectNpc != null) {
          this.drawSelectRect(Param.getInstance().oSelectNpc, Param.getInstance().oSelectNpc.shtJudgeX, Param.getInstance().oSelectNpc.shtJudgeY, Param.getInstance().oSelectNpc.shtImgWidth, Param.getInstance().oSelectNpc.shtImgHeight, yOffHeight);
        }
      } else if (Param.getInstance().bytSelectType == 3) {
        if (Param.getInstance().oSelectRole != null) {
          this.drawSelectRect(Param.getInstance().oSelectRole, Param.getInstance().oSelectRole.shtJudgeX, Param.getInstance().oSelectRole.shtJudgeY, Param.getInstance().oSelectRole.shtImgWidth, Param.getInstance().oSelectRole.shtImgHeight, yOffHeight);
        }
      } else if (Param.getInstance().bytSelectType == 2) {
        if (Param.getInstance().oSelectRole != null) {
          this.drawSelectRect(Param.getInstance().oSelectRole, Param.getInstance().oSelectRole.shtJudgeX, Param.getInstance().oSelectRole.shtJudgeY, Param.getInstance().oSelectRole.shtImgWidth, Param.getInstance().oSelectRole.shtImgHeight, yOffHeight);
        }
      } else if (Param.getInstance().bytSelectType == 5) {
        if (Param.getInstance().bSelectTask != null) {
          this.drawSelectRect(Param.getInstance().bSelectTask, Param.getInstance().bSelectTask.shtJudgeX, Param.getInstance().bSelectTask.shtJudgeY, Param.getInstance().bSelectTask.shtImgWidth, Param.getInstance().bSelectTask.shtImgHeight, yOffHeight);
        }
      } else if (Param.getInstance().bytSelectType == 4 && Param.getInstance().bSelectBox != null) {
        this.drawSelectRect(Param.getInstance().bSelectBox, Param.getInstance().bSelectBox.shtJudgeX, Param.getInstance().bSelectBox.shtJudgeY, Param.getInstance().bSelectBox.shtImgWidth, Param.getInstance().bSelectBox.shtImgHeight, yOffHeight);
      }
    }
  }

  private void drawSelectRect(ORole _o, int _x, int _y, int _w, int _h, int yHeightOff) {
    _x -= Param.getInstance().CAMERAX;
    _y -= Param.getInstance().CAMERAY;
    DrawBase.drawRect(_x - (_o.shtImgWidth >> 1), _y - _o.shtImgHeight + yHeightOff, _o.shtImgWidth, _o.shtImgHeight + yHeightOff, 16711680);
  }

  public byte getSelectSize(byte picSize) {
    byte type;
    if (picSize <= 0) {
      type = -1;
    } else if (picSize <= 2) {
      type = 0;
    } else if (picSize <= 4) {
      type = 1;
    } else if (picSize <= 6) {
      type = 2;
    } else {
      type = 3;
    }
    return type;
  }

  public void setTwoMenu(byte _state, String[] _str, byte _gamestate) {
    GameControl.getInstance().CreateState(_gamestate);
    HandleUI.getInstance().setHandleOption(_gamestate, _state, _str);
  }

  /** Phim Back vua dong bang chon ky nang luc nhan: nuot lan nha cua no. */
  private boolean eatBackRelease;
  private long eatBackAt;

  public void logic(int _time) {
    try {
      Map.getInstance().logic(_time);
      if (this.blnIsThis && !Param.getInstance().blnTeach) {
        if (this.bytDrawType == 0) {
          ModernHud.processKey(this);   // phim tat chu cai: B tui, G bang, H ban, M ban do, N nhiem vu...
          this.autoFightTick();
        } else {
          ModernHud.pendingKey = 0;
        }
        DCanvas dc = DCanvas.getInstance();
        if (this.bytDrawType == 0 && ModernHud.pickerOpen()) {
          // bang chon ky nang dang mo: phim Back / phim mem phai dong bang, cac phim khac khong dieu khien nhan vat
          if (this.eatBackRelease && dc.IsKeyRelease(131072)) {
            this.eatBackRelease = false;          // lan nha cua phim Back da dong bang truoc: khong dong bang moi mo lai
          } else if (dc.isKeyDown(131072)) {
            ModernHud.closePicker();              // dong ngay luc nhan; lan nha den sau se bi nuot
            this.eatBackRelease = true;
            this.eatBackAt = System.currentTimeMillis();
          } else if (dc.IsKeyRelease(131072)) {
            ModernHud.closePicker();
          }
          dc.clearKey();
        } else if (this.eatBackRelease && (dc.IsKeyRelease(131072) || System.currentTimeMillis() - this.eatBackAt > 1500L)) {
          // lan nha phim Back cua lan dong bang: khong cho lot xuong checkMeKey (se mo menu he thong, chan cac lan cham sau)
          this.eatBackRelease = false;
          dc.clearKey();
        } else {
          this.checkMeKey();
        }
        // lan nhan moi (CurPressedX >= 0) luon duoc xu ly, ke ca khi tay da nha truoc nhip logic nay
        // (khung hinh cham hon MIN_PRESS): truoc day lan cham do bi bo qua.
        if (DCanvas.getInstance().blnIsTouch && (DCanvas.getInstance().blnPointerPressed || DCanvas.getInstance().CurPressedX >= 0)) {
          this.pointerLogic();
        }
      }
      if (this.bytDrawType == 1) {
        this.updateSmallMap();
      }
      if (Param.getInstance().redSelect.getAnimation() != -1) {
        Param.getInstance().redSelect.update();
      }
      if (Param.getInstance().blueSelect.getAnimation() != -1) {
        Param.getInstance().blueSelect.update();
      }
      if (!DCanvas.getInstance().blnPointerPressed) {
        ORPMe.ME.pointFrame = false;
      }
      this.intSelectTime += _time;
      if (this.intSelectTime > 1000) {
        this.intSelectTime = 0;
        this.blnUpdateSelect = true;
      } else {
        this.blnUpdateSelect = false;
      }
      this.clearAllTarget();
      Enumeration e;
      try {
        if (Param.getInstance().htTask != null && !Param.getInstance().htTask.isEmpty()) {
          e = Param.getInstance().htTask.elements();
          while (e.hasMoreElements()) {
            Task _t = (Task) e.nextElement();
            if (_t.blnIsDraw) {
              _t.update();
              _t.checkAction(_time);
              if (_t.blnShine) {
                this.checkTargetRange(_t);
              }
            }
          }
        }
      } catch(Exception var5) {
        var5.printStackTrace();
      }
      try {
        if (Param.getInstance().htBox != null && !Param.getInstance().htBox.isEmpty()) {
          e = Param.getInstance().htBox.elements();
          while (e.hasMoreElements()) {
            Box _b = (Box) e.nextElement();
            if (_b.blnIsDraw) {
              _b.update();
              _b.checkAction(_time);
              this.checkTargetRange(_b);
            }
          }
        }
      } catch(Exception var4) {
        var4.printStackTrace();
      }
      if (Param.getInstance().peffect != null) {
        Param.getInstance().peffect.logic(_time);
      }
      if (Param.getInstance().htRolePlayer != null) {
        e = Param.getInstance().htRolePlayer.elements();
        while (e.hasMoreElements()) {
          ORPlayer role = (ORPlayer) e.nextElement();
          if (role != null) {
            role.checkAction(_time);
            role.update();
            this.checkTargetRange(role);
          }
        }
      }
      if (Param.getInstance().htRoleMonster != null) {
        e = Param.getInstance().htRoleMonster.elements();
        while (e.hasMoreElements()) {
          ORMonster mon = (ORMonster) e.nextElement();
          if (mon != null) {
            mon.update();
            mon.checkAction(_time);
            this.checkTargetRange(mon);
          }
        }
      }
      if (Param.getInstance().htRolePet != null && !Param.getInstance().htRolePet.isEmpty()) {
        e = Param.getInstance().htRolePet.elements();
        while (e.hasMoreElements()) {
          PetObject pet = (PetObject) e.nextElement();
          if (pet != null) {
            pet.update();
            pet.checkAction(_time);
          }
        }
      }
      if (Param.getInstance().htAnimal != null && !Param.getInstance().htAnimal.isEmpty()) {
        e = Param.getInstance().htAnimal.elements();
        while (e.hasMoreElements()) {
          AnimalObject animal = (AnimalObject) e.nextElement();
          if (animal != null) {
            animal.update();
            animal.checkAction(_time);
          }
        }
      }
      if (Param.getInstance().htDecorative != null && !Param.getInstance().htDecorative.isEmpty()) {
        e = Param.getInstance().htDecorative.elements();
        while (e.hasMoreElements()) {
          ODecorative dec = (ODecorative) e.nextElement();
          if (dec != null) {
            dec.update();
            dec.checkAction(_time);
          }
        }
      }
      if (Param.getInstance().htRoleNPC != null && !Param.getInstance().htRoleNPC.isEmpty()) {
        e = Param.getInstance().htRoleNPC.elements();
        while (e.hasMoreElements()) {
          ONpc on = (ONpc) e.nextElement();
          if (on != null) {
            on.update();
            on.checkAction(_time);
            this.checkTargetRange(on);
          }
        }
      }
      if (this.bytHaveNpcChat > 0 && Param.getInstance().htRoleNPC != null) {
        if (this.intNpcChatId != 0) {
          ONpc _orn = this.getNpc(this.intNpcChatId);
          if (_orn != null && _orn.chatLogic() == 0) {
            this.intNpcChatId = 0;
          }
        } else if (!this.blnFight) {
          this.intNpcChatTime += _time;
          if (this.intNpcChatTime >= 15000) {
            this.setRandomNpcChat();
            this.intNpcChatTime = 0;
          }
        }
      }
      if (this.blnHaveMonsterChat && Param.getInstance().htRoleMonster != null) {
        if (this.intMonsterChatId != 0) {
          ORMonster _orm = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(this.intMonsterChatId));
          if (_orm != null && _orm.chatLogic() == 0) {
            this.intMonsterChatId = 0;
          }
        } else if (!this.blnFight) {
          this.intMonsterChatTime += _time;
          if (this.intMonsterChatTime >= 5000) {
            this.setRandomMonsterChat();
            this.intMonsterChatTime = 0;
          }
        }
      }
      if (this.blnUpdateManuSelectAll) {
        this.blnUpdateManuSelectAll = false;
        this.printTargetINfo(targetManuRole, false);
        lastSelectTargetIndex = this.setSelectTarget(targetManuRole, lastSelectTargetIndex + 1, -1, -1, true);
        // DebugFrame.getInstance().logIn("Sel - blnUpdateManuSelectAll: " + lastSelectTargetIndex + " - " + targetManuRole.size());
      } else if (this.blnUpdateManuSelectFriends) {
        this.blnUpdateManuSelectFriends = false;
        this.printTargetINfo(targetManuRole, false);
        lastSelectTargetIndex = this.setSelectTarget(targetManuRole, lastSelectTargetIndex + 1, 3, 3, true);
        //  DebugFrame.getInstance().logIn("Sel - blnUpdateManuSelectFriends: " + lastSelectTargetIndex + " - " + targetManuRole.size());
      } else if (this.blnUpdateAutoSelect) {
        this.printTargetINfo(targetRole, true);
        this.setSelectTarget(targetRole, 0, -1, -1, false);
      }
      if (this.blnUpdateSelect) {
        ORPMe.ME.checkSelectFail();
      }
      this.updatePortrait();
      this.timeLogic(_time);
      if (this.shtMeInfoTime > 0) {
        this.shtMeInfoTime = (short)(this.shtMeInfoTime - _time);
        if (this.shtMeInfoTime <= 0) {
          this.shtMeInfoTime = 0;
        }
      } else if (this.intChatShowTime > 0) {
        this.intChatShowTime -= _time;
        if (this.intChatShowTime <= 5000) {
          this.blnChannelType = false;
        }
      } else {
        this.isShowMsg = false;
      }
      this.updateSkin();
      if (this.intsGetExpGold != null) {
        label365: {
          int i;
          for (i = 0; i < this.intsGetExpGold.length && this.intsGetExpGold[i][2] != 0; ++i) {
            if (this.intsGetExpGold[i][2] > 0) {
              int[] var10000 = this.intsGetExpGold[i];
              var10000[2] += 6;
              if (this.intsGetExpGold[i][2] > 5 * Macro.FONTHEIGHT) {
                if (i == this.intsGetExpGold.length - 1) {
                  this.intsGetExpGold = null;
                  break label365;
                }
                this.intsGetExpGold[i][2] = -1;
              }
            }
          }
          if (i > 0 && i < this.intsGetExpGold.length && (this.intsGetExpGold[i - 1][2] > Macro.FONTHEIGHT || this.intsGetExpGold[i - 1][2] == -1)) {
            this.intsGetExpGold[i][2] = 1;
          }
        }
      }
      this.updateFringhInformation();
      if (this.intPKTime > 0) {
        this.intPKTempTime -= 100;
        if (this.blnPK) {
          this.intPKTime -= 100;
          if (this.intPKTime % this.TimeCycle == 0) {
            DCanvas.getInstance().addInformation(STRING_CUE_DUEL_REMAIN + this.intPKTime / 1000 + STRING_CUE_SEC);
          }
        } else if (this.intPKTempTime <= 0) {
          this.blnPK = true;
          this.intPKTempTime = this.intPKTime;
          DCanvas.getInstance().addInformation(STRING_CUE_DUEL_START);
          DCanvas.getInstance().addInformation(STRING_CUE_DUEL_REMAIN + (this.intPKTime / 1000 + 1) + STRING_CUE_SEC);
          if (Param.getInstance().htRolePlayer != null) {
            ORPlayer _op = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(this.intPKRoleId));
            if (_op != null) {
              _op.blnIsAttack = true;
              if (this.intPKRoleId == Param.getInstance().intSelectId) {
                ORPMe.ME.setSelectRole(Param.getInstance().oSelectRole);
              }
            }
          }
        } else if (this.intPKTempTime > 0 && this.intPKTempTime % 1000 == 0) {
          DCanvas.getInstance().addInformation(this.intPKTempTime / 1000 + STRING_CUE_DUEL_FITOUT);
        }
      }
      if (this.shtShowKeyInfoTime > 0) {
        this.shtShowKeyInfoTime = (short)(this.shtShowKeyInfoTime - _time);
        if (this.shtShowKeyInfoTime <= 0) {
          this.strKeySelInfo = null;
        }
      }
      if (DCanvas.getInstance().blnIsTouch) {
        if (this.bytDrawMoveTime < 4) {++this.bytDrawMoveTime;
        } else if (this.bytDrawMoveY != -1) {
          this.bytDrawMoveY = -1;
        }
      }
      this.HideShortcut();
      if (Param.Gifts_Time_Cout_Down / 1000L > 0L) {
        Param.Gifts_Time_Cout_Down -= (long) _time;
        if (Param.image_Gifts == null && Param.Gifts_Time_Cout_Down / 1000L > 0L) {
          Param.image_Gifts = ImageManager.CreateImage(String.valueOf(Param.Gifts_Icon_Cout_Down), "prop");
        }
        if (Param.Gifts_Time_Cout_Down / 1000L <= 0L) {
          Param.image_Gifts = null;
        }
      }
      if (this.radaricon != null) {
        this.UpdateMiniMap();
      }
    } catch(Exception var6) {
      var6.printStackTrace();
    }
  }

  public void clean() {
    if (this.htImgBuffIcon != null) {
      this.htImgBuffIcon.clear();
    }
    gu = null;
    if (Macro.BLN_ACCERATE_NPC_TASK) {
      FakeServer.getInstance().clean();
    }
  }

  public void isThis(boolean _type) {
    this.blnIsThis = _type;
  }

  public void setLoading() {
    this.endPK(false);
    this.intNpcChatId = 0;
    this.intMonsterChatId = 0;
    this.bytHaveNpcChat = 0;
    this.blnHaveMonsterChat = false;
    if (DCanvas.getInstance().ULoading == null) {
      GameControl.getInstance().delUIbase(7);
      if (DCanvas.getInstance().UMenu != null) {
        GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
      }
      GameControl.getInstance().delUIbase(4);
      GameControl.getInstance().CreateState((byte) 6);
    }
    this.cleanSmallMap();

    Map.getInstance().initMap();
    GameControl.getInstance().initGame();
    if (ORPMe.ME.bytState == 5) {
      ImageManager.getInstance().addDeadImg();
    }
    short _petPicID = 0;
    short _petAnuId = 0;
    int _petID = 0;
    short _petType = 0;
    String _petName = "";
    if (ORPMe.ME.playerFollowPet != null) {
      _petID = ORPMe.ME.playerFollowPet.intUserId;
      _petPicID = ORPMe.ME.playerFollowPet.shtPicId;
      _petAnuId = ORPMe.ME.playerFollowPet.shtAnuId;
      _petType = ORPMe.ME.playerFollowPet.shtType;
      _petName = ORPMe.ME.playerFollowPet.strNickName;
    }
    ORPMe.ME.resetMe();
    if (_petPicID != 0) {
      ORPMe.ME.setPet(_petID, _petPicID, _petAnuId, _petType, _petName);
    }
    if (ORPMe.ME.intsBuff == null && ORPMe.ME.intsDeBuff == null) {
      Param.getInstance().intsBuffColor = null;
    }
    if (Param.getInstance().bytsMyTeam != null) {
      for (byte i = 0; i < Param.getInstance().bytsMyTeam.length; ++i) { ((TeamObject) Param.getInstance().vTeam.elementAt(Param.getInstance().bytsMyTeam[i])).intNowBlood = -1;
        ((TeamObject) Param.getInstance().vTeam.elementAt(Param.getInstance().bytsMyTeam[i])).intNowMagic = -1;
      }
    }
  }

  public void setDialog(byte _type) {
    this.bytDrawType = 0;
    switch (_type) {
    case - 21 : if (this.checkDialogPRI(_type, (byte) 3)) {
        DialogUI.getInstance().setDialog(_type, Param.getInstance().askdialog, (byte) 2);
      }
      break;
    case 1:
      if (this.checkDialogPRI(_type, (byte) 1)) {
        DialogUI.getInstance().setDialog(_type, STRING_CUE_SWITCHMAP + Map.getInstance().strOutJumpName[ORPMe.ME.shtEvent] + "？", (byte) 2);
      }
      break;
    case 3:
      label71:
      {
        if (Param.getInstance().oSelectRole != null) {
          if (Param.getInstance().oSelectRole.intsBuff != null) {
            this.bytBuffIndex = 20;
            break label71;
          }
          if (Param.getInstance().oSelectRole.intsDeBuff != null) {
            this.bytBuffIndex = 30;
            break label71;
          }
        }
        if (ORPMe.ME.intsBuff != null) {
          this.bytBuffIndex = 0;
        } else {
          if (ORPMe.ME.intsDeBuff == null) {
            break;
          }
          this.bytBuffIndex = 10;
        }
      }
      if (this.checkDialogPRI(_type, (byte) 1)) {
        DialogUI.getInstance().setDialogBuff(this.bytBuffIndex);
      }
      break;
    case 4:
      if (this.checkDialogPRI(_type, (byte) 1)) {
        this.bytDrawType = 1;
        DialogUI.getInstance().setDialog(_type, STRING_CUE_SMALL_MAP, (byte) 2);
      }
      break;
    case 6:
      if (this.checkDialogPRI(_type, (byte) 4)) {
        if (DCanvas.getInstance().UMenu != null) {
          GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
        }
        GameControl.getInstance().delUIbase(5);
        GameControl.getInstance().delUIbase(8);
        Param.strCountDownTxt = STRING_CUE_DEAD;
        DialogUI.getInstance().setDialog(_type, STRING_CUE_DEAD, (byte) 2);
      }
      break;
    case 8:
      if (this.checkDialogPRI(_type, (byte) 5)) {
        DialogUI.getInstance().setEquipDialog();
      }
      break;
    case 9:
      if (this.checkDialogPRI(_type, (byte) 3)) {
        DialogUI.getInstance().setDialog((byte) 9, " ", (byte) 9);
        Param.getInstance().intDealGold = -1;
        Param.getInstance().intDealMyGold = -1;
        Param.getInstance().bytDealType = 0;
        Param.getInstance().vDealDuiProp = null;
        Param.getInstance().vDealMyProp = null;
      }
      break;
    case 14:
      if (this.checkDialogPRI(_type, (byte) 3)) {
        DialogUI.getInstance().setDialog(_type, "Chắc chắn thoát game？", (byte) 2);
      }
      break;
    case 16:
      if (this.checkDialogPRI(_type, (byte) 2)) {
        String _str = "";
        if (Param.getInstance().bytCrystalType == 1) {
          _str = "Xác nhận dịch chuyền đến " + Map.getInstance().strName + "？";
        } else {
          _str = "Xác nhận dịch chuyển đến bản đồ này？";
        }
        DialogUI.getInstance().setDialog(_type, _str, (byte) 2);
      }
      break;
    case 17:
      if (this.checkDialogPRI(_type, (byte) 2)) {
        DialogUI.getInstance().setDialog(_type, "Xác nhận hủy cửa hàng？", (byte) 2);
      }
      break;
    case 18:
      if (this.checkDialogPRI(_type, (byte) 2)) {
        StringBuffer _sb = new StringBuffer();
        _sb.append(Param.getInstance().strShiTuName);
        if (Param.getInstance().blnIsBaiShi) {
          _sb.append("Muốn thành đồ đệ của bạn");
        } else {
          _sb.append("Muốn nhận bạn làm đệ tử");
        }
        _sb.append(", có đồng ý không？");
        DialogUI.getInstance().setDialog(_type, _sb.toString(), (byte) 2);
      }
    }
  }

  public void setHintDialog(byte _type, String _str) {
    this.bytDrawType = 0;
    if (this.checkDialogPRI(_type, (byte) 1)) {
      DialogUI.getInstance().setDialog(_type, _str, (byte) 2);
    }
  }

  public boolean checkDialogPRI(byte _type, byte _PRI) {
    if (_type == 9 || _type == 8 || _type == 6) {
      if (DCanvas.getInstance().UMenu != null) {
        GameControl.getInstance().delUIbase(MenuUI.getInstance().bytDelState);
      }
      GameControl.getInstance().delUIbase(5);
      GameControl.getInstance().delUIbase(8);
    }
    if (DCanvas.getInstance().UDialog == null) {
      GameControl.getInstance().CreateState((byte) 7);
      DialogUI.getInstance().bytDialogType = _PRI;
      return true;
    } else {
      byte _DialogPRI = DialogUI.getInstance().bytDialogType;
      byte _DialogType = DialogUI.getInstance().bytDialogState;
      if (DialogUI.getInstance().bytDialogState == 10 && _type != 9) {
        if (_PRI == 2 || _PRI == 3 || _PRI == 5) {
          this.returnDialog(_type, false);
        }
        return false;
      } else if (_PRI > _DialogPRI) {
        if (_DialogPRI == 2 || _DialogPRI == 3) {
          this.returnDialog(_DialogType, true);
        }
        DialogUI.getInstance().bytDialogType = _PRI;
        return true;
      } else {
        if (_PRI != 2 && _PRI != 3) {
          if (_PRI == _DialogPRI) {
            DialogUI.getInstance().bytDialogType = _PRI;
            return true;
          }
        } else {
          this.returnDialog(_type, false);
        }
        return false;
      }
    }
  }

  private void returnDialog(byte _type, boolean _bln) {
    switch (_type) {
    case 9:
      if (_bln) {
        NetSend.getInstance().sendDeal((byte) 6, Param.getInstance().intDealID);
      } else {
        NetSend.getInstance().sendDeal((byte) 8, Param.getInstance().intDealID);
      }
    case 10:
    case 14:
    case 15:
    case 16:
    case 17:
    default:
      break;
    case 11:
      NetSend.getInstance().sendTeamInvite((byte) 0);
      break;
    case 12:
      NetSend.getInstance().sendConsortiaInvite((byte) 0);
      break;
    case 13:
      NetSend.getInstance().sendPlayerPk(Param.getInstance().intPkId, (byte) 4);
      break;
    case 18:
      if (Param.getInstance().blnIsBaiShi) {
        NetSend.getInstance().sendShiTu((byte) 6, Param.getInstance().intShiTuID);
      } else {
        NetSend.getInstance().sendShiTu((byte) 5, Param.getInstance().intShiTuID);
      }
    }
  }

  public void drawShade(Graphics g, int x, int y, int shadeWidth, int shadeHeight) {
    g.setStrokeStyle(0);
    g.setColor(Macro.SHADE_COLOR);
    g.fillArc(x, y, shadeWidth, shadeHeight, 0, 360);
  }

  public void drawWhiteNum(Graphics g, int n, int m, int _x, int _y, int mode) {
    StringBuffer sb = new StringBuffer(Integer.toString(n));
    int c;
    int drawx = _x;
    if (mode == 1) {
      drawx = _x - sb.length() * 4;
    } else if (mode == 8) {
      drawx = _x - sb.length() * 7;
    }
    int i;
    for (i = 0; i < sb.length(); ++i) {
      c = sb.charAt(i) - 48;
      g.drawRGB(Param.getInstance().intsNumberBackColor, 0, 4, drawx, _y - 1, 4, 6, true);
      DrawBase.drawRegion(Param.getInstance().imgWhiteNum, drawx, _y, c * 3, 0, 3, 5, 0, mode | 16);
      drawx += 4;
    }
    if (m >= 0) {
      g.drawRGB(Param.getInstance().intsNumberBackColor, 0, 4, drawx, _y - 1, 1, 6, true);
      DrawBase.drawRegion(Param.getInstance().imgWhiteNum, drawx, _y, 30, 0, 1, 5, 0, mode | 16); ++drawx;
      sb = new StringBuffer(Integer.toString(m));
      for (i = 0; i < sb.length(); ++i) {
        c = sb.charAt(i) - 48;
        g.drawRGB(Param.getInstance().intsNumberBackColor, 0, 4, drawx, _y - 1, 4, 6, true);
        DrawBase.drawRegion(Param.getInstance().imgWhiteNum, drawx, _y, c * 3, 0, 3, 5, 0, mode | 16);
        drawx += 4;
      }
    }
  }

  public void drawNum(Graphics g, int n, int _x, int _y, byte colour, QSprite spr) {
    StringBuffer sb = new StringBuffer(Integer.toString(n));
    int drawx = _x - sb.length() * 7;
    if (3 == colour || 4 == colour) {
      spr.drawAnimationFrame(g, 10, 0, drawx - 14, _y);
    }
    for (int i = 0; i < sb.length(); ++i) {
      int c = sb.charAt(i) - 48;
      spr.drawAnimationFrame(g, c, 0, drawx, _y);
      if (2 == colour) {
        drawx += 16;
      } else if (1 == colour) {
        drawx += 19;
      } else if (3 == colour || 4 == colour) {
        drawx += 12;
      }
    }
  }

  public void drawMiss(Graphics g, int fram, int _x, int _y, QSprite spr) {
    spr.drawAnimationFrame(g, fram, 0, _x, _y);
  }

  public void drawWhiteNum(Graphics g, int n, int _x, int _y) {
    StringBuffer sb = new StringBuffer(Integer.toString(n));
    int drawx = _x;
    for (int i = 0; i < sb.length(); ++i) {
      int c = sb.charAt(i) - 48;
      g.drawRGB(Param.getInstance().intsNumberBackColor, 0, 4, drawx, _y - 1, 4, 6, true);
      DrawBase.drawRegion(Param.getInstance().imgWhiteNum, drawx, _y, c * 3, 0, 3, 5, 0, 20);
      drawx += 4;
    }
  }

  public void drawWhiteKey(Graphics g, int n, int _x, int _y) {
    this.Number.drawAnimationFrame(g, n + 1, 0, _x, _y);
  }

  public byte[] getBytes(int _i) {
    StringBuffer sb = new StringBuffer(Integer.toString(_i));
    byte[] _data = new byte[sb.length()];
    for (int i = 0; i < _data.length; ++i) {
      _data[i] = (byte)(sb.charAt(i) - 48);
    }
    return _data;
  }

  public void drawMeLv(Graphics g, int _x, int _y) {
    int drawx = _x - this.bytMeLevel.length * 4 - this.bytMeLevel.length / 2;
    if (this.bytMeLevel.length == 1) {
      this.Number.drawAnimationFrame(g, this.bytMeLevel[0], 0, _x - 2, _y + 9);
    } else if (this.bytMeLevel.length == 2) {
      this.Number.drawAnimationFrame(g, this.bytMeLevel[0], 0, _x - 4, _y + 9);
      this.Number.drawAnimationFrame(g, this.bytMeLevel[1], 0, _x + 1, _y + 9);
    }
  }

  public void drawSelLv(Graphics g, int _x, int _y) {
    if (this.bytMeSelLevel != null) {
      int drawx = _x;
      for (int i = this.bytMeSelLevel.length - 1; i >= 0; --i) {
        DrawBase.drawRegion(this.imgProtraitLV, drawx, _y, this.bytMeSelLevel[i] * 7, 0, 7, 9, 0, 20);
        drawx -= 6;
      }
    }
  }

  public void drawInfoNum(Graphics g, int n, int m, int _x, int _y, byte _num) {
    StringBuffer sb = new StringBuffer(Integer.toString(n));
    int drawx = _x;
    int i;
    int c;
    for (i = 0; i < sb.length(); ++i) {
      c = sb.charAt(i) - 48;
      DrawBase.drawRegion(Param.getInstance().imgHMPNum, drawx, _y, c * 5, 0, 5, 8, 0, 20);
      drawx += 7;
    }
    DrawBase.drawRegion(Param.getInstance().imgHMPNum, drawx, _y, _num, 0, 5, 8, 0, 20);
    drawx += 7;
    sb = new StringBuffer(Integer.toString(m));
    for (i = 0; i < sb.length(); ++i) {
      c = sb.charAt(i) - 48;
      DrawBase.drawRegion(Param.getInstance().imgHMPNum, drawx, _y, c * 5, 0, 5, 8, 0, 20);
      drawx += 7;
    }
  }

  public int moveBuffIndex(byte _d) {
    switch (_d) {
    case 1:
      if (this.bytBuffIndex >= 10 && this.bytBuffIndex < 20) {
        if (ORPMe.ME.intsBuff != null) {
          if (this.bytBuffIndex - 10 > ORPMe.ME.intsBuff.length - 1) {
            this.bytBuffIndex = (byte)(ORPMe.ME.intsBuff.length - 1);
          } else {
            this.bytBuffIndex = (byte)(this.bytBuffIndex - 10);
          }
        } else if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsBuff != null) {
          this.bytBuffIndex = (byte)(Param.getInstance().oSelectRole.intsBuff.length - 1 + 20);
        }
      } else if (this.bytBuffIndex >= 30) {
        if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsBuff != null) {
          if (this.bytBuffIndex - 30 > Param.getInstance().oSelectRole.intsBuff.length - 1) {
            this.bytBuffIndex = (byte)(Param.getInstance().oSelectRole.intsBuff.length - 1 + 20);
          } else {
            this.bytBuffIndex = (byte)(this.bytBuffIndex - 10);
          }
        } else if (ORPMe.ME.intsBuff != null) {
          this.bytBuffIndex = (byte)(ORPMe.ME.intsBuff.length - 1);
        }
      }
      break;
    case 2:
      if (this.bytBuffIndex < 10) {
        if (ORPMe.ME.intsDeBuff != null) {
          if (this.bytBuffIndex > ORPMe.ME.intsDeBuff.length - 1) {
            this.bytBuffIndex = (byte)(ORPMe.ME.intsDeBuff.length - 1 + 10);
          } else {
            this.bytBuffIndex = (byte)(this.bytBuffIndex + 10);
          }
        } else if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsDeBuff != null) {
          this.bytBuffIndex = (byte)(Param.getInstance().oSelectRole.intsDeBuff.length - 1 + 30);
        }
      } else if (this.bytBuffIndex >= 20 && this.bytBuffIndex < 30) {
        if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsDeBuff != null) {
          if (this.bytBuffIndex - 20 > Param.getInstance().oSelectRole.intsDeBuff.length - 1) {
            this.bytBuffIndex = (byte)(Param.getInstance().oSelectRole.intsDeBuff.length - 1 + 30);
          } else {
            this.bytBuffIndex = (byte)(this.bytBuffIndex + 10);
          }
        } else if (ORPMe.ME.intsDeBuff != null) {
          this.bytBuffIndex = (byte)(ORPMe.ME.intsDeBuff.length - 1 + 10);
        }
      }
      break;
    case 3:
      if (this.bytBuffIndex < 10) {
        if (ORPMe.ME.intsBuff != null && this.bytBuffIndex > 0) {--this.bytBuffIndex;
        }
      } else if (this.bytBuffIndex < 20) {
        if (ORPMe.ME.intsDeBuff != null && this.bytBuffIndex % 10 > 0) {--this.bytBuffIndex;
        }
      } else if (this.bytBuffIndex < 30) {
        if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsBuff != null && this.bytBuffIndex - 20 < Param.getInstance().oSelectRole.intsBuff.length - 1) {++this.bytBuffIndex;
        } else if (ORPMe.ME.intsBuff != null) {
          this.bytBuffIndex = (byte)(ORPMe.ME.intsBuff.length - 1);
        } else if (ORPMe.ME.intsDeBuff != null) {
          this.bytBuffIndex = (byte)(ORPMe.ME.intsDeBuff.length - 1 + 10);
        }
      } else if (this.bytBuffIndex < 40) {
        if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsDeBuff != null && this.bytBuffIndex - 30 < Param.getInstance().oSelectRole.intsDeBuff.length - 1) {++this.bytBuffIndex;
        } else if (ORPMe.ME.intsDeBuff != null) {
          this.bytBuffIndex = (byte)(ORPMe.ME.intsDeBuff.length - 1 + 10);
        } else if (ORPMe.ME.intsBuff != null) {
          this.bytBuffIndex = (byte)(ORPMe.ME.intsBuff.length - 1);
        }
      }
      break;
    case 4:
      if (this.bytBuffIndex < 10) {
        if (ORPMe.ME.intsBuff != null && this.bytBuffIndex < ORPMe.ME.intsBuff.length - 1) {++this.bytBuffIndex;
        } else if (Param.getInstance().oSelectRole != null) {
          if (Param.getInstance().oSelectRole.intsBuff != null) {
            this.bytBuffIndex = (byte)(Param.getInstance().oSelectRole.intsBuff.length - 1 + 20);
          } else if (Param.getInstance().oSelectRole.intsDeBuff != null) {
            this.bytBuffIndex = (byte)(Param.getInstance().oSelectRole.intsDeBuff.length - 1 + 30);
          }
        }
      } else if (this.bytBuffIndex < 20) {
        if (ORPMe.ME.intsDeBuff != null && this.bytBuffIndex - 10 < ORPMe.ME.intsDeBuff.length - 1) {++this.bytBuffIndex;
        } else if (Param.getInstance().oSelectRole != null) {
          if (Param.getInstance().oSelectRole.intsDeBuff != null) {
            this.bytBuffIndex = (byte)(Param.getInstance().oSelectRole.intsDeBuff.length - 1 + 30);
          } else if (Param.getInstance().oSelectRole.intsBuff != null) {
            this.bytBuffIndex = (byte)(Param.getInstance().oSelectRole.intsBuff.length - 1 + 20);
          }
        }
      } else if (this.bytBuffIndex < 30) {
        if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsBuff != null && this.bytBuffIndex % 10 > 0) {--this.bytBuffIndex;
        }
      } else if (this.bytBuffIndex < 40 && Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsDeBuff != null && this.bytBuffIndex % 10 > 0) {--this.bytBuffIndex;
      }
    }
    return this.bytBuffIndex;
  }

  private boolean checkBuffIndex(byte _tempIndex) {
    if (_tempIndex < 10) {
      if (ORPMe.ME.intsBuff != null && _tempIndex < ORPMe.ME.intsBuff.length) {
        return true;
      }
    } else if (_tempIndex < 20) {
      if (ORPMe.ME.intsDeBuff != null && _tempIndex - 10 < ORPMe.ME.intsDeBuff.length) {
        return true;
      }
    } else if (_tempIndex < 30) {
      if (Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsBuff != null && _tempIndex - 20 < Param.getInstance().oSelectRole.intsBuff.length) {
        return true;
      }
    } else if (_tempIndex < 40 && Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intsDeBuff != null && _tempIndex - 30 < Param.getInstance().oSelectRole.intsDeBuff.length) {
      return true;
    }
    return false;
  }

  public byte getDirection(byte _x1, byte _y1, byte _size1, byte _x2, byte _y2, byte _size2) {
    int UD = 0;
    int LR = 0;
    _size1 = ORole.transPicSize(_size1);
    _size2 = ORole.transPicSize(_size2);
    byte i = 0;
    for (byte balk1 = (byte)( - _size1 / 2); i < _size1; ++balk1) {
      for (byte balk2 = (byte)( - _size2 / 2); i < _size2; ++balk2) {
        if (_x1 + balk1 < _x2 + balk2) {
          LR += _x2 + balk2 - (_x1 + balk1);
        } else if (_x1 + balk1 > _x2 + i) {
          LR += _x2 + balk2 - (_x1 + balk1);
        }++i;
      }
      if (_y1 < _y2) {
        UD = _size2 * (_y1 - _y2);
      } else if (_y1 > _y2) {
        UD = _size2 * (_y1 - _y2);
      }++i;
    }
    if (Math.abs(UD) > Math.abs(LR)) {
      if (UD > 0) {
        return 1;
      } else {
        return 2;
      }
    } else if (LR >= 0) {
      return 4;
    } else {
      return 3;
    }
  }

  public boolean checkMeMoveKey() {
    if (ORPMe.ME.blnTaskOK && !ORPMe.ME.blnStall) {
      int keyIndex;
      if (Rms.blnAutoWalk) {
        if (ORPMe.ME.bytState == 1) {
          for (keyIndex = 0; keyIndex < DCanvas.getInstance().intMoveKey.length; ++keyIndex) {
            if (DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[keyIndex], ORPMe.ME.timeKeepDirMoveMax)) {
              ORPMe.ME.blnKeepDirMove = true;
              ORPMe.ME.intKeepMoveKeyCode = DCanvas.getInstance().intMoveKey[keyIndex];
              break;
            }
          }
        } else {
          ORPMe.ME.blnKeepDirMove = false;
          ORPMe.ME.intKeepMoveKeyCode = -1;
        }
      }
      if (Rms.blnAutoWalk && ORPMe.ME.blnKeepDirMove) {
        for (keyIndex = 0; keyIndex < DCanvas.getInstance().intMoveKey.length; ++keyIndex) {
          String strCode;
          if ((DCanvas.getInstance().intMoveKey[keyIndex] & this.getReverseKey(ORPMe.ME.intKeepMoveKeyCode)) != 0) {
            if (DCanvas.getInstance().isKeyDown(DCanvas.getInstance().intMoveKey[keyIndex]) || DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[keyIndex]) || DCanvas.getInstance().IsKeyRelease(DCanvas.getInstance().intMoveKey[keyIndex])) {
              strCode = "Remove Keep:" + ORPMe.ME.intKeepMoveKeyCode;
              ORPMe.ME.blnKeepDirMove = false;
              ORPMe.ME.intKeepMoveKeyCode = -1;
              return true;
            }
          } else if (DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[keyIndex])) {
            if ((DCanvas.getInstance().intMoveKey[keyIndex] & this.getReverseKey(ORPMe.ME.intKeepMoveKeyCode)) != 0) {
              strCode = "Remove Keep:" + ORPMe.ME.intKeepMoveKeyCode;
              ORPMe.ME.blnKeepDirMove = false;
              ORPMe.ME.intKeepMoveKeyCode = -1;
              return true;
            }
            ORPMe.ME.intKeepMoveKeyCode = DCanvas.getInstance().intMoveKey[keyIndex];
            break;
          }
        }
      }
      if (DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[0]) || ORPMe.ME.blnKeepDirMove && ORPMe.ME.intKeepMoveKeyCode == DCanvas.getInstance().intMoveKey[0]) {
        this.meMove((byte) 1);
        return true;
      }
      if (DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[1]) || ORPMe.ME.blnKeepDirMove && ORPMe.ME.intKeepMoveKeyCode == DCanvas.getInstance().intMoveKey[1]) {
        this.meMove((byte) 3);
        return true;
      }
      if (DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[2]) || ORPMe.ME.blnKeepDirMove && ORPMe.ME.intKeepMoveKeyCode == DCanvas.getInstance().intMoveKey[2]) {
        this.meMove((byte) 4);
        return true;
      }
      if (DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[3]) || ORPMe.ME.blnKeepDirMove && ORPMe.ME.intKeepMoveKeyCode == DCanvas.getInstance().intMoveKey[3]) {
        this.meMove((byte) 2);
        return true;
      }
    }
    return false;
  }

  private int getReverseKey(int curKeyCode) {
    int reverseKey = -1;
    if (DCanvas.getInstance().intMoveKey != null) {
      if (curKeyCode == DCanvas.getInstance().intMoveKey[0]) {
        reverseKey = DCanvas.getInstance().intMoveKey[3];
      } else if (curKeyCode == DCanvas.getInstance().intMoveKey[1]) {
        reverseKey = DCanvas.getInstance().intMoveKey[2];
      } else if (curKeyCode == DCanvas.getInstance().intMoveKey[2]) {
        reverseKey = DCanvas.getInstance().intMoveKey[1];
      } else if (curKeyCode == DCanvas.getInstance().intMoveKey[3]) {
        reverseKey = DCanvas.getInstance().intMoveKey[0];
      }
    }
    return reverseKey;
  }

  public void doMoveKey(int _type) {
    if (_type != -1) {
      if (!ORPMe.ME.blnStall) {
        byte _num = (byte)(this.bytShortcutKeysType * 13 + _type);
        if (Param.getInstance().intShortcutKeys[_num][4] == 1) {
          switch (Param.getInstance().intShortcutKeys[_num][0]) {
          case 1:
            this.meMove((byte) 1);
            break;
          case 2:
            this.meMove((byte) 3);
            break;
          case 3:
            this.meMove((byte) 4);
            break;
          case 4:
            this.meMove((byte) 2);
          }
        }
      }
    }
  }

  public void doKey(int _type) {
    if (_type != -1) {
      byte _num = (byte)(this.bytShortcutKeysType * 13 + _type);
      if (Param.getInstance().intShortcutKeys[_num][4] == 2) {
        ORPMe.ME.doUseKey(true, _num);
      } else if (Param.getInstance().intShortcutKeys[_num][4] == 1) {
        switch (Param.getInstance().intShortcutKeys[_num][0]) {
        case 5:
          FormDes.getInstance().showForm((byte) 40);
          this.blnChatFace = false;
          break;
        case 6:
          GameControl.getInstance().CreateState((byte) 3);
          this.blnChatFace = true;
          MenuUI.getInstance().setState((byte) 42, STRING_TITLE_CHAT);
          MenuUI.getInstance().blnSetChatNote = true;
          MenuUI.getInstance().setChatNote();
        case 7:
        case 10:
        case 11:
        case 12:
        case 13:
        case 20:
        case 21:
        case 23:
        default:
          break;
        case 8:
          this.openSmallMap();
          break;
        case 9:
          Rms.bytShowName = ++Rms.bytShowName >= 5 ? 0 : Rms.bytShowName;
          break;
        case 14:
          this.setNextMenu((byte) 63, MenuUI.STRING_TITLE_TASK);
          break;
        case 15:
          Param.getInstance().packageBoxMaxNum = Param.getInstance().bytAccouterBag;
          this.setNextMenu((byte) 10, MenuUI.STRING_OPTION_ARM);
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
          break;
        case 16:
          this.setNextMenu((byte) - 7, "Thông tin nhân vật");
          break;
        case 17:
          this.setNextMenu((byte) 35, "Đội ngũ");
          break;
        case 18:
          Param.getInstance().shtNoncePage = 1;
          this.setNextMenu((byte) - 31, FormDes.FRIEND_BUTTON);
          break;
        case 19:
          GuildHub.openHub();
          break;
        case 22:
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendMailList();
          this.setNextMenu((byte) - 36, "Hộp thư");
          break;
        case 24:
          Rms.blnShowRole = !Rms.blnShowRole;
          if (Rms.blnShowRole) {
            this.delRoleStateIcon((short) 3);
          } else {
            if (Param.getInstance().oSelectRole != null) {
              ORPMe.ME.delSelsectRole();
            }
            this.pushRoleStateIcon((short) 3);
          }
          break;
        case 25:
          this.blnUpdateManuSelectAll = true;
          break;
        case 26:
          this.blnUpdateManuSelectFriends = true;
        }
      } else {
        if (Param.getInstance().intShortcutKeys[_num][4] != 3) {
          return;
        }
        ORPMe.ME.doUseKey(false, _num);
      }
      if (Rms.blnShowKeyInfo) {
        this.shtShowKeyInfoTime = 2000;
        this.strKeySelInfo = Param.getInstance().strShortcutKeys[_num];
        for (byte i = 0; i < DCanvas.getInstance().bytDrawKeyIndex.length; ++i) {
          if (DCanvas.getInstance().bytDrawKeyIndex[i] == _num % 13) {
            this.bytKeySelNum = i;
            break;
          }
        }
      }
    }
  }

  public void openSmallMap() {
    this.bytDrawType = 1;
    this.bytMapState = 1;
    if (this.isMapExist((byte) 1, Map.getInstance().bytMapClanType)) {
      this.initMapinfo();
    } else {
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendAreaMapInfo((byte) 0, Map.getInstance().shtMapId, Map.getInstance().bytMapClanType, 0);
      getInstance().setDialog((byte) 4);
    }
  }

  public byte checkDirectionKeyHold() {
    if (DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[0])) {
      return 1;
    } else if (DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[1])) {
      return 3;
    } else if (DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[2])) {
      return 4;
    } else {
      return (byte)(DCanvas.getInstance().IsKeyHold(DCanvas.getInstance().intMoveKey[3]) ? 2 : -1);
    }
  }

  public void checkMeKey() {
    this.blnUpdateAutoSelect = false;
    this.blnUpdateManuSelectAll = false;
    this.blnUpdateManuSelectFriends = false;
    if (Rms.blnAutoSelect && ORPMe.ME.bytState == 1 && !getInstance().blnFight && !Macro.blnDistanceFarAStar) {
      this.blnUpdateAutoSelect = true;
    }
    switch (this.bytDrawType) {
    case 0:
      if (this.checkMeMoveKey()) {
        return;
      }
      if (DCanvas.getInstance().IsKeyRelease(131072)) {
        DCanvas.getInstance().buttonRightFlash = 0;
        ORPMe.ME.doRightKey();
      } else if (DCanvas.getInstance().isKeyDown(131072)) {
        DCanvas.getInstance().buttonRightFlash = 1;
      } else if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (DCanvas.getInstance().isKeyDown(2048) || DCanvas.getInstance().IsKeyRelease(262144) && Param.getInstance().intSelectId <= 0) {
          this.blnUpdateManuSelectAll = true;
        } else if (DCanvas.getInstance().isKeyDown(512)) {
          this.doChangeKeyType();
        } else if (DCanvas.getInstance().isKeyDown(1024)) {
          this.blnUpdateManuSelectFriends = true;
        } else if (DCanvas.getInstance().isKeyDown(1)) {
          GameControl.getInstance().CreateState((byte) 3);
          this.blnChatFace = true;
          MenuUI.getInstance().setState((byte) 42, STRING_TITLE_CHAT);
          MenuUI.getInstance().blnSetChatNote = true;
          MenuUI.getInstance().setChatNote();
        } else {
          this.doKey(DCanvas.getInstance().checkKeyDown());
          this.doMoveKey(DCanvas.getInstance().checkKeyPress());
        }
      } else if (getInstance().checkMeSystemMenuUi( - 30)) {
        ORPMe.ME.doLeftKey();
      } else if (DCanvas.getInstance().IsKeyRelease(65536)) {
        if (getInstance().bytDrawType == 0 && !ORPMe.ME.blnStall) {
          Param.getInstance().vOptionPlace = new Vector(1, 1);
          getInstance().hotKeyMenuSwitch = 1;
          GameControl.getInstance().CreateState((byte) 4);
          SystemMenuUI.getInstance().setState((byte) - 30);
        } else {
          ORPMe.ME.doLeftKey();
        }
      } else if (DCanvas.getInstance().IsKeyRelease(262144)) {
        if (Param.getInstance().bytSelectType == 0) {
          this.blnUpdateManuSelectAll = true;
        } else {
          ORPMe.ME.doLeftKey();
        }
      }
      break;
    case 1:
      if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
          if (DCanvas.getInstance().IsKeyRelease(131072)) {
            this.mapCheckKey(131072);
            DCanvas.getInstance().buttonRightFlash = 0;
          } else if (DCanvas.getInstance().isKeyDown(131072)) {
            DCanvas.getInstance().buttonRightFlash = 1;
          } else {
            byte _index = this.checkDirectionKeyHold();
            if (_index != -1) {
              this.mapCheckKey(_index);
            }
          }
        } else {
          DCanvas.getInstance().buttonLeftFlash = 1;
        }
      } else {
        this.mapCheckKey(65536);
        DCanvas.getInstance().buttonLeftFlash = 0;
      }
    }
  }

  public boolean setAStar(byte endX, byte endY) {
    boolean isFindPath = false;
    if ((ORPMe.ME.blnTaskOK || ORPMe.ME.bytState == 1) && !ORPMe.ME.blnStall) {
      if (ORPMe.ME.blnCanMove) {
        ORPMe.ME.delTask((byte) 1);
        AStar as = new AStar(ORPMe.ME.bytTileX, ORPMe.ME.bytTileY, endX, endY, (byte) 0, (byte) 0);
        byte[] _path = as.getPath();
        if (_path != null) {
          ORPMe.ME.blnAstarMove = true;
          ORPMe.ME.bytAstarMoveEndX = endX;
          ORPMe.ME.bytAstarMoveEndY = endY;
          for (int i = 0; i < _path.length; ++i) {
            ORPMe.ME.pushTask((byte) 1, _path[i]);
          }
          isFindPath = true;
        }
      } else {
        getInstance().addFrightInformation("Không thể tìm đường");
      }
    } else {
      getInstance().addFrightInformation("Không thể tìm đường");
    }
    return isFindPath;
  }

  public void doChangeKeyType() {++this.bytShortcutKeysType;
    if (this.bytShortcutKeysType > 1) {
      this.bytShortcutKeysType = 0;
    }
    if (Rms.blnShowKeyInfo) {
      this.shtShowKeyInfoTime = 0;
      this.strKeySelInfo = null;
    }
  }

  private void mapCheckKey(int _KeyType) {
    if (_KeyType == 65536) {
      if (this.bytMapState == 1 && this.bytMoveMapPointXY != -1) {
        GameControl.getInstance().CreateState((byte) 8);
        this.setTwoMenu((byte) - 4, IDefines.GAME_UI_AREA_MAP_MENU, (byte) 8);
      } else if (this.bytMapState == 2 && this.bytMoveMapPointXY != -1) {
        this.bytDrawType = 1;
        this.bytMapState = 1;
        if (this.isMapExist((byte) 1, (byte) this.shtMoveMapID)) {
          this.initMapinfo();
        } else {
          DCanvas.getInstance().setNetLoad(true);
          NetSend var10000 = NetSend.getInstance();
          byte var10003 = (byte)(this.bytMoveMapPointXY + 1);
          var10000.sendAreaMapInfo((byte) 5, Map.getInstance().shtMapId, var10003, 0);
          getInstance().setDialog((byte) 4);
        }
      }
    } else if (_KeyType == 131072) {
      if (this.bytMapState == 1) {
        this.cleanSmallMap();
      } else if (this.bytMapState == 2) {
        this.bytMapState = 1;
        this.initMapinfo();
      }
    } else if (this.bytMapState == 1 || this.bytMapState == 2) {
      short mapSizeWidth = 0;
      short mapSizeHeight = 0;
      if (this.bytMapState == 1) {
        mapSizeWidth = Map.getInstance().shtSmallMapMaxWidth;
        mapSizeHeight = Map.getInstance().shtSmallMapMaxHeight;
      } else if (this.bytMapState == 2) {
        mapSizeWidth = Map.getInstance().shtWorldMapMaxWidth;
        mapSizeHeight = Map.getInstance().shtWorldMapMaxHeight;
      }
      Map.getInstance().moveSmallMap(_KeyType, this.shtsMapPlaceXY, this.shtMoveMapFlagXY, mapSizeWidth, mapSizeHeight, 10);
      byte bytMoveMapPointXYTmp = (byte) Map.getInstance().getSmallMapCurPlace(this.shtsMapPlaceXY, this.shtMoveMapFlagXY, (byte) 25);
      if (bytMoveMapPointXYTmp != -1) {
        if (bytMoveMapPointXYTmp != this.bytMoveMapPointXY) {
          this.bytMoveMapPointXY = bytMoveMapPointXYTmp;
          this.shtMoveMapID = this.shtsMapflag[this.bytMoveMapPointXY];
          int popupX = this.shtsMapPlaceXY[this.bytMoveMapPointXY][0] - Param.getInstance().SMALL_MAP_CAMERAX;
          int popupY = this.shtsMapPlaceXY[this.bytMoveMapPointXY][1] - Param.getInstance().SMALL_MAP_CAMERAY;
          if (popupDialogInstance == null) {
            popupDialogInstance = new PopupDialog();
            popupDialogInstance.setShow(true);
          }
          popupDialogInstance.setPopupDialog(new String[] {
            this.strsMapPlaceName[this.bytMoveMapPointXY]
          },
          (short) popupX, (short) popupY);
        }
        this.setButton(0, 4, 2);
      } else {
        if (popupDialogInstance != null) {
          popupDialogInstance.setShow(false);
          popupDialogInstance = null;
        }
        this.bytMoveMapPointXY = -1;
        this.shtMoveMapID = -1;
        this.setButton(0, 100, 2);
      }
    }
  }

  public void initMapinfo() {
    if (this.sprSmallMapIcon == null) {
      this.sprSmallMapIcon = ImageManager.loadSpriteById(3, "flag", "flag", "flag", "ingame");
    }
    int popupX;
    if (Map.getInstance().imgWorldMapArrow == null) {
      Map.getInstance().imgWorldMapArrow = new Image[4];
      for (popupX = 0; popupX < Map.getInstance().imgWorldMapArrow.length; ++popupX) {
        Map.getInstance().imgWorldMapArrow[popupX] = ImageManager.CreateImage(String.valueOf(IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[popupX][5]), "sys");
      }
    }
    this.bytsMapPlaceTileXY = null;
    int popupY;
    if (this.bytMapState == 1) {
      Map.getInstance().imgAreaMap = ImageManager.loadSpriteById(3, "AreaMap/" + Map.getInstance().imgAreaMapAnuId, String.valueOf(Map.getInstance().imgAreaMapAnuId), String.valueOf(Map.getInstance().imgAreaMapPngId), "ingame");
      this.shtsMapPlaceXY = Map.getInstance().shtsAreaMapPlaceXY;
      this.shtsMapflag = Map.getInstance().shtsAreaMapflag;
      this.strsMapPlaceName = Map.getInstance().strsAreaMapPlaceName;
      this.strMapName = Map.getInstance().strAreaMapName;
      this.bytMoveMapPointXY = -1;
      for (popupX = 0; popupX < this.shtsMapflag.length; ++popupX) {
        if (this.shtsMapflag[popupX] == Map.getInstance().shtMapId) {
          this.bytMoveMapPointXY = (byte) popupX;
          this.bytMoveMapPointXYCurrent = this.bytMoveMapPointXY;
          this.shtMoveMapID = this.shtsMapflag[popupX];
          this.shtMoveMapFlagXY = new short[] {
            this.shtsMapPlaceXY[this.bytMoveMapPointXY][0],
            this.shtsMapPlaceXY[this.bytMoveMapPointXY][1]
          };
          break;
        }
      }
      if (this.bytMoveMapPointXY == -1) {
        this.bytMoveMapPointXY = 0;
        this.bytMoveMapPointXYCurrent = -1;
        this.shtMoveMapID = this.shtsMapflag[this.bytMoveMapPointXY];
        this.shtMoveMapFlagXY = new short[] {
          this.shtsMapPlaceXY[this.bytMoveMapPointXY][0],
          this.shtsMapPlaceXY[this.bytMoveMapPointXY][1]
        };
      }
      Map.getInstance().setCameraTileXY_SmallMap(this.shtsMapPlaceXY[this.bytMoveMapPointXY][0], this.shtsMapPlaceXY[this.bytMoveMapPointXY][1], Map.getInstance().shtSmallMapMaxWidth, Map.getInstance().shtSmallMapMaxHeight);
      popupX = this.shtsMapPlaceXY[this.bytMoveMapPointXY][0] - Param.getInstance().SMALL_MAP_CAMERAX;
      popupY = this.shtsMapPlaceXY[this.bytMoveMapPointXY][1] - Param.getInstance().SMALL_MAP_CAMERAY;
      popupDialogInstance = new PopupDialog();
      popupDialogInstance.setPopupDialog(new String[] {
        this.strsMapPlaceName[this.bytMoveMapPointXY]
      },
      (short) popupX, (short) popupY);
      popupDialogInstance.setShow(true);
      if (this.sprSmallMapIcon != null) {
        this.sprSmallMapIcon.setAnimation(0);
      }
      this.setButton(0, 4, 2);
    } else if (this.bytMapState == 2) {
      Map.getInstance().imgWorldMap = ImageManager.loadSpriteById(3, "WorldMap/" + Map.getInstance().imgWorldMapAnuId, String.valueOf(Map.getInstance().imgWorldMapAnuId), String.valueOf(Map.getInstance().imgWorldMapPngId), "ingame");
      this.shtsMapPlaceXY = Map.getInstance().shtsWorldMapPlaceXY;
      this.shtsMapflag = Map.getInstance().shtsWorldMapflag;
      this.strsMapPlaceName = Map.getInstance().strsWorldMapPlaceName;
      this.strMapName = Map.getInstance().strWorldMapName;
      this.bytMoveMapPointXY = -1;
      for (popupX = 0; popupX < this.shtsMapflag.length; ++popupX) {
        if (this.shtsMapflag[popupX] == Map.getInstance().bytMapClanType) {
          this.bytMoveMapPointXY = (byte) popupX;
          this.bytMoveMapPointXYCurrent = this.bytMoveMapPointXY;
          this.shtMoveMapID = this.shtsMapflag[popupX];
          this.shtMoveMapFlagXY = new short[] {
            this.shtsMapPlaceXY[this.bytMoveMapPointXY][0],
            this.shtsMapPlaceXY[this.bytMoveMapPointXY][1]
          };
          break;
        }
      }
      if (this.bytMoveMapPointXY == -1) {
        this.bytMoveMapPointXY = 0;
        this.bytMoveMapPointXYCurrent = -1;
        this.shtMoveMapID = this.shtsMapflag[this.bytMoveMapPointXY];
        this.shtMoveMapFlagXY = new short[] {
          this.shtsMapPlaceXY[this.bytMoveMapPointXY][0],
          this.shtsMapPlaceXY[this.bytMoveMapPointXY][1]
        };
      }
      Map.getInstance().setCameraTileXY_SmallMap(this.shtsMapPlaceXY[this.bytMoveMapPointXY][0], this.shtsMapPlaceXY[this.bytMoveMapPointXY][1], Map.getInstance().shtWorldMapMaxWidth, Map.getInstance().shtWorldMapMaxHeight);
      popupX = this.shtsMapPlaceXY[this.bytMoveMapPointXY][0] - Param.getInstance().SMALL_MAP_CAMERAX;
      popupY = this.shtsMapPlaceXY[this.bytMoveMapPointXY][1] - Param.getInstance().SMALL_MAP_CAMERAY;
      popupDialogInstance = new PopupDialog();
      popupDialogInstance.setPopupDialog(new String[] {
        this.strsMapPlaceName[this.bytMoveMapPointXY]
      },
      (short) popupX, (short) popupY);
      popupDialogInstance.setShow(true);
      if (this.sprSmallMapIcon != null) {
        this.sprSmallMapIcon.setAnimation(0);
      }
      this.setButton(0, 27, 2);
    }
  }

  private void updateSmallMap() {
    if (this.sprSmallMapIcon != null) {
      this.sprSmallMapIcon.update();
    }
  }

  private void printSmallMapPath(Graphics g) {
    if (this.bytMapState == 2 || this.bytMapState == 1) {
      for (int i = 0; i < IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS.length; ++i) {
        if (Map.getInstance().imgWorldMapArrow != null && Map.getInstance().imgWorldMapArrow.length == IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS.length && Map.getInstance().imgWorldMapArrow[i] != null) {
          DrawBase.DrawImage(Map.getInstance().imgWorldMapArrow[i], IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[i][0], IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[i][1], IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[i][2], IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[i][3], (short) 3);
        }
      }
    }
  }

  private void meMove(byte _d) {
    if (ORPMe.ME.blnCanMove) {
      if (ORPMe.ME.vTask.size() < 1) {
        ORPMe.ME.pushTask((byte) 1, _d);
      } else if (ORPMe.ME.blnAstarMove) {
        ORPMe.ME.blnAstarMove = false;
        ORPMe.ME.delTask((byte) 1);
        ORPMe.ME.pushTask((byte) 1, _d);
      }
    } else {
      getInstance().addFrightInformation(STRING_CUE_FIXEDLY);
    }
  }

  public void cleanSmallMap() {
    if (DCanvas.getInstance().UMenu != null) {
      GameControl.getInstance().delUIbase(3);
    }
    if (Map.getInstance().imgAreaMap != null) {
      Map.getInstance().imgAreaMap = null;
    }
    if (Map.getInstance().imgWorldMap != null) {
      Map.getInstance().imgWorldMap = null;
    }
    if (Map.getInstance().imgWorldMapArrow != null) {
      for (int i = 0; i < Map.getInstance().imgWorldMapArrow.length; ++i) {
        Map.getInstance().imgWorldMapArrow[i] = null;
      }
      Map.getInstance().imgWorldMapArrow = null;
    }
    if (popupDialogInstance != null) {
      popupDialogInstance.setShow(false);
      popupDialogInstance = null;
    }
    this.bytDrawType = 0;
    this.bytMapState = 0;
    this.shtsMapPlaceXY = null;
    this.strsMapPlaceName = null;
    this.shtsMapflag = null;
    this.bytsMapPlaceTileXY = null;
    this.setButton();
  }

  public boolean isMapExist(byte mapType, byte clan) {
    boolean isExist = false;
    if (mapType == 1) {
      if (clan == Map.getInstance().bytMapClanType && Map.getInstance().blnAreaMapExist && Map.getInstance().bytCurAreaMapClanType != 0 && clan == Map.getInstance().bytCurAreaMapClanType) {
        isExist = true;
      }
    } else if (mapType == 2 && Map.getInstance().blnWorldMapExist) {
      isExist = true;
    }
    return isExist;
  }

  public void addObjectImg(short _id, String _path) {
    DebugFrame.getInstance().logIn("URL: " + _path + "." + _id);
    if (Param.getInstance().hImgObject == null) {
      Param.getInstance().hImgObject = new Hashtable();
    }
    if (!Param.getInstance().hImgObject.containsKey(new Integer(_id))) {
      Image _ob = ImageManager.CreateImage(String.valueOf(_id), _path);
      if (_ob != null) {
        Param.getInstance().hImgObject.put(new Integer(_id), _ob);
      }
    }
  }

  public Image getObjectImg(int iconId) {
    Image imgIcon = null;
    if (Param.getInstance().hImgObject != null && Param.getInstance().hImgObject.containsKey(new Integer(iconId))) {
      imgIcon = (Image) Param.getInstance().hImgObject.get(new Integer(iconId));
    }
    if (imgIcon == null) {
      imgIcon = Param.getInstance().defaultImg;
    }
    return imgIcon;
  }

  public void touchMeMove() {
    if ((ORPMe.ME.blnTaskOK || ORPMe.ME.bytState == 1) && !ORPMe.ME.blnStall) {
      byte[] _xy = DCanvas.getInstance().getPointerMap(true);
      if (_xy != null) {
        boolean _type = false;
        int failDistance = (int) Common.pow(7, 2);
        if (this.checkPosInView(_xy[0], _xy[1], false)) {
          _type = ORPMe.ME.find_Role(_xy[0], _xy[1], true, false, (byte) 0);
          // ban cam ung: cham vao NPC / ruong / vat nhiem vu la di toi va noi chuyen / nhat luon (khong can bam them nut xac nhan)
          if (_type && common.UiSkin.enabled()) {
            byte st = Param.getInstance().bytSelectType;
            if (st == 1 || st == 4 || st == 5) {
              ORPMe.ME.bytSelectPos = null;
              ORPMe.ME.doLeftKey();
              return;
            }
          }
          if (ORPMe.ME.bytSelectPos != null && _type) {
            _xy = ORPMe.ME.bytSelectPos;
            _type = false;
            Macro.blnDistanceFar = true;
          }
        }
        if (!_type && ORPMe.ME.blnCanMove) {
          if (_xy != null) {
            if (this.setAStar(_xy[0], _xy[1])) {
              if (Rms.blnAutoWalk && ORPMe.ME.blnKeepDirMove) {
                ORPMe.ME.blnKeepDirMove = false;
                ORPMe.ME.intKeepMoveKeyCode = -1;
              }
              this.bytDrawMoveTime = 0;
              this.bytDrawMoveX = _xy[0];
              this.bytDrawMoveY = _xy[1]; ++lngMovePointCount;
              this.MoseSpriteLog();
              if (Macro.blnDistanceFar) {
                Macro.blnDistanceFarAStar = true;
              }
            }
            ORPMe.ME.bytSelectPos = null;
          }
          Macro.blnDistanceFar = false;
        }
      }
    }
  }

  private void MoseSpriteLog() {
    int touchx = DCanvas.getInstance().CurPressedX;
    int touchy = DCanvas.getInstance().CurPressedY;
    int _drawx = ORPMe.ME.shtJudgeX - Param.getInstance().CAMERAX;
    int _drawy = ORPMe.ME.shtJudgeY - Param.getInstance().CAMERAY - 16 + 15;
    if (touchx == _drawx) {
      this.k = 999999.0F;
    } else {
      this.k = (float)(touchy - _drawy) / (float)(touchx - _drawx);
    }
    if (this.k >= -1.0F && this.k <= 1.0F) {
      if (touchx < _drawx) {
        if (lngMovePointCount % 2L == 0L) {
          this.mouseindex = 5;
        } else {
          this.mouseindex = 4;
        }
      } else if (touchx >= _drawx) {
        if (lngMovePointCount % 2L == 0L) {
          this.mouseindex = 7;
        } else {
          this.mouseindex = 6;
        }
      }
    } else if (touchy > _drawy) {
      if (lngMovePointCount % 2L == 0L) {
        this.mouseindex = 3;
      } else {
        this.mouseindex = 2;
      }
    } else if (touchy <= _drawy) {
      if (lngMovePointCount % 2L == 0L) {
        this.mouseindex = 1;
      } else {
        this.mouseindex = 0;
      }
    }
  }

  public void pointerLogic() {
    byte _bufftype;
    // bang chon ky nang (ban dien thoai) che len moi nut: chi bang nay nhan cham
    if (this.bytDrawType == 0 && ModernHud.pickerOpen()) {
      ModernHud.touch(this);
      return;
    }
    // nut chon/huy muc tieu (✓ ✗) ve de len khung chat cua HUD moi: xet truoc HUD de cham trung nut
    if (this.bytDrawType == 0 && (Param.getInstance().intSelectId > 0 || ORPMe.ME.blnStall)) {
      if (getInstance().bytsButtonType[2] == 2 && DCanvas.getInstance().IsPointerDown(this.ruX() - 16, this.ruY() - 16, 32, 32)) {
        ORPMe.ME.doRightKey();
        return;
      }
      if (DCanvas.getInstance().IsPointerDown(this.luX() - 16, this.luY() - 16, 32, 32)) {
        this.selConfirm();
        return;
      }
    }
    // nut doi muc tieu (dien thoai): moi lan cham chon doi tuong ke tiep gan nhan vat
    if (this.selOnPad() && DCanvas.getInstance().IsPointerDown(this.tgX() - 20, this.tgY() - 20, 40, 40)) {
      autoFight = !autoFight;   // Rubi: nut tam ngam = bat/tat tu danh quai
      this.autoNext = 0;
      DCanvas.getInstance().addInformation(autoFight ? "Bật tự đánh quái" : "Tắt tự đánh quái");
      return;
    }
    if (this.bytDrawType == 0 && ModernHud.touch(this)) {
      return;
    }
    switch (this.bytDrawType) {
    case 0:
      if ((Param.getInstance().intSelectId > 0 || ORPMe.ME.blnStall) && DCanvas.getInstance().IsPointerDown(this.ruX() - 16, this.ruY() - 16, 32, 32)) {
        if (getInstance().bytsButtonType[2] == 2) {
          ORPMe.ME.doRightKey();
        }
      } else if ((Param.getInstance().intSelectId > 0 || ORPMe.ME.blnStall) && DCanvas.getInstance().IsPointerDown(this.luX() - 16, this.luY() - 16, 32, 32)) {
        this.selConfirm();
      } else if (DCanvas.getInstance().IsPointerDown(this.LeftDownX - 16, this.LeftDownY - 16, 32, 32)) {
        DCanvas.getInstance().buttonRightFlash = 1;
        DCanvas.getInstance().buttonRightFlash = 0;
        ORPMe.ME.doRightKey();
      } else if (DCanvas.getInstance().IsPointerDown(this.RightCentreX - 16, this.RightDownY - 16, 32, 32)) {
        this.blnUpdateManuSelectAll = true;
      } else if (DCanvas.getInstance().IsPointerDown(this.RightDownX - 16, this.RightDownY - 16, 32, 32)) {
        GameControl.getInstance().CreateState((byte) 3);
        this.blnChatFace = true;
        MenuUI.getInstance().setState((byte) 42, STRING_TITLE_CHAT);
        MenuUI.getInstance().blnSetChatNote = true;
        MenuUI.getInstance().setChatNote();
      } else if (DCanvas.getInstance().IsPointerDown(this.LeftCentreX - 16, this.LeftDownY - 16, 32, 32)) {
        this.HideOFF = !this.HideOFF;
      } else if (!this.HideOFF && DCanvas.getInstance().IsPointerDown(this.shtDownHotKeyXOff - 11 + 176, Macro.SCREEN_HEIGHT - Macro.expRow_h - 27, 26, 27)) {
        this.doChangeKeyType();
      } else if (!this.HideOFF && DCanvas.getInstance().IsPointerDown(this.shtDownHotKeyXOff - 10, Macro.SCREEN_HEIGHT - Macro.expRow_h - 23, 8 * (this.bytHotKeyBoxWidth + this.bytHotKeyBoxDistance) + 22, Macro.bytb3height)) {
        int pressX = DCanvas.getInstance().CurPressedX;
        if (DCanvas.getInstance().CurPressedX > this.shtDownHotKeyXOff - 11 + 176 + 26) {
          pressX -= 26;
        }
        byte _x = (byte)((pressX - this.shtDownHotKeyXOff + 11) / 22);
        this.doKey(DCanvas.getInstance().bytDrawKeyIndex[_x]);
        this.doMoveKey(DCanvas.getInstance().bytDrawKeyIndex[_x]);
      } else if (DCanvas.getInstance().CurPressedY <= Macro.SCREEN_GAME_HEIGHT) {
        _bufftype = this.pointerCheckBuff();
        if (_bufftype != -1) {
          if (this.checkDialogPRI((byte) 3, (byte) 1)) {
            DialogUI.getInstance().setDialogBuff(_bufftype);
          }
        } else {
          this.touchMeMove();
        }
      }
      break;
    case 1:
      if (DCanvas.getInstance().PointerDwonSoftKey_Left()) {
        this.mapCheckKey(65536);
      } else if (DCanvas.getInstance().PointerDwonSoftKey_Right()) {
        this.mapCheckKey(131072);
      } else if (DCanvas.getInstance().IsPointerDown(this.shtHotKeyXOff, Macro.SCREEN_HEIGHT - this.bytbHotKeyExepHeight + this.bytHotKeyBoxContentHeightYOff, 9 * (this.bytHotKeyBoxWidth + this.bytHotKeyBoxDistance), 22)) {
        _bufftype = (byte)((DCanvas.getInstance().CurPressedX - this.shtHotKeyXOff) / (this.bytHotKeyBoxWidth + this.bytHotKeyBoxDistance));
        if (Param.getInstance().intShortcutKeys[DCanvas.getInstance().bytDrawKeyIndex[_bufftype] + 13 * this.bytShortcutKeysType][4] == 1 && Param.getInstance().intShortcutKeys[DCanvas.getInstance().bytDrawKeyIndex[_bufftype] + 13 * this.bytShortcutKeysType][0] == 8) {
          this.mapCheckKey(65536);
        }
      } else {
        boolean xy = false;
        if (this.shtsMapPlaceXY != null && DCanvas.getInstance().IsPointerDown(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT)) {
          this.shtMoveMapFlagXY[0] = (short)(DCanvas.getInstance().CurPressedX + Param.getInstance().SMALL_MAP_CAMERAX);
          this.shtMoveMapFlagXY[1] = (short)(DCanvas.getInstance().CurPressedY + Param.getInstance().SMALL_MAP_CAMERAY);
          byte areasize = 10;
          byte bytMoveMapPointXYTmp = (byte) Map.getInstance().getSmallMapCurPlace(this.shtsMapPlaceXY, this.shtMoveMapFlagXY, areasize);
          short mapSizeWidth = 0;
          short mapSizeHeight = 0;
          if (this.bytMapState == 1) {
            mapSizeWidth = Map.getInstance().shtSmallMapMaxWidth;
            mapSizeHeight = Map.getInstance().shtSmallMapMaxHeight;
          } else if (this.bytMapState == 2) {
            mapSizeWidth = Map.getInstance().shtWorldMapMaxWidth;
            mapSizeHeight = Map.getInstance().shtWorldMapMaxHeight;
          }
          Map.getInstance().setCameraTileXY_SmallMap(this.shtMoveMapFlagXY[0], this.shtMoveMapFlagXY[1], mapSizeWidth, mapSizeHeight);
          if (bytMoveMapPointXYTmp != -1) {
            if (bytMoveMapPointXYTmp != this.bytMoveMapPointXY) {
              this.bytMoveMapPointXY = bytMoveMapPointXYTmp;
              this.shtMoveMapID = this.shtsMapflag[this.bytMoveMapPointXY];
              int popupX = this.shtsMapPlaceXY[this.bytMoveMapPointXY][0] - Param.getInstance().SMALL_MAP_CAMERAX;
              int popupY = this.shtsMapPlaceXY[this.bytMoveMapPointXY][1] - Param.getInstance().SMALL_MAP_CAMERAY;
              if (popupDialogInstance == null) {
                popupDialogInstance = new PopupDialog();
                popupDialogInstance.setShow(true);
              }
              popupDialogInstance.setPopupDialog(new String[] {
                this.strsMapPlaceName[this.bytMoveMapPointXY]
              },
              (short) popupX, (short) popupY);
              // ban cam ung: cham 1 lan vao dia danh la mo luon menu (Di chuyen / Xem...)
              if (common.UiSkin.enabled()) this.mapCheckKey(65536);
            } else {
              this.mapCheckKey(65536);
            }
            this.setButton(0, 4, 2);
          } else {
            popupDialogInstance = null;
            this.bytMoveMapPointXY = -1;
            this.shtMoveMapID = -1;
            this.setButton(0, 100, 2);
          }
        }
        if (this.bytMapState == 2 || this.bytMapState == 1) {
          for (int i = 0; i < IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS.length; ++i) {
            if (DCanvas.getInstance().IsPointerDown(IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[i][0], IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[i][1], IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[i][2], IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[i][3])) {
              this.mapCheckKey(IDefines.GAME_UI_WORLD_MAP_ARROW_AREA_POS[i][4]);
            }
          }
        }
      }
    }
  }

  private void HideShortcut() {
    if (this.HideOFF) {
      this.HideShurtCut += 8;
      if (this.HideShurtCut >= this.bytHotKeyBoxWidth + Macro.expRow_h + 5) {
        this.HideShurtCut = this.bytHotKeyBoxWidth + Macro.expRow_h + 5;
      }
    } else {
      this.HideShurtCut -= 8;
      if (this.HideShurtCut <= 0) {
        this.HideShurtCut = 0;
      }
    }
  }

  private void drawchatFrame(Graphics g) {
    if (this.isShowMsg && this.bytMsgShowType < 2) {
      ChatContentFactory.getInstance().drawChat(g);
      this.bytMaxChat = ChatContentFactory.getInstance().bytChatLineNum;
    } else if (this.isShowMsg && this.bytMsgShowType == 2) {
      if (this.vecFightInfo != null) {
        this.drawFightInfo(g);
      }
    } else {
      this.bytMaxChat = 0;
    }
  }

  public void addGetExpGold(int _data, int _type) {
    if (this.intsGetExpGold == null) {
      this.intsGetExpGold = new int[1][3];
      this.intsGetExpGold[0][2] = 1;
    } else {
      int[][] _temp = this.intsGetExpGold;
      this.intsGetExpGold = new int[_temp.length + 1][3];
      System.arraycopy(_temp, 0, this.intsGetExpGold, 0, _temp.length);
    }
    this.intsGetExpGold[this.intsGetExpGold.length - 1][0] = _data;
    this.intsGetExpGold[this.intsGetExpGold.length - 1][1] = _type;
  }

  private void drawExpGold(Graphics g) {
    int _x = ORPMe.ME.shtJudgeX - Param.getInstance().CAMERAX + 30;
    int _y = ORPMe.ME.shtJudgeY - Param.getInstance().CAMERAY;
    int _m = 20;
    if (ORPMe.ME.bytTileX > Map.getInstance().bytColumn * 3 / 4) {
      _x = ORPMe.ME.shtJudgeX - Param.getInstance().CAMERAX - 10;
      _m = 24;
    }
    for (int i = 0; i < this.intsGetExpGold.length; ++i) {
      if (this.intsGetExpGold[i][2] > 0) {
        if (this.intsGetExpGold[i][1] == 0) {
          StringManager.drawShadowWord(g, STRING_CUE_EXP + this.intsGetExpGold[i][0], _x, _y - this.intsGetExpGold[i][2], 16773120, 15257595, _m);
        } else {
          StringManager.drawShadowWord(g, STRING_CUE_MONEY + this.intsGetExpGold[i][0], _x, _y - this.intsGetExpGold[i][2], 16747008, 15592917, _m);
        }
      }
    }
  }

  public void addFrightInformation(String str) {
    if (this.vInformation.isEmpty()) {
      this.vInformation.addElement(new FightValue((byte) 5, (byte) 13, str, this.fightValueOffsetX, this.fightValueOffsetY));
      this.showFightInformation = true;
    }
  }

  private void drawFrightInformation(Graphics g) {
    int _x = 0;
    int _m = 0;
    int _y = ORPMe.ME.shtJudgeY - Param.getInstance().CAMERAY + 12;
    byte dir = this.transdirection(ORPMe.ME.bytDirection);
    if (dir == this.DIR_RIGHT) {
      _x = ORPMe.ME.shtJudgeX - Param.getInstance().CAMERAX + 20;
      _m = 20;
    } else if (dir == this.DIR_LEFT) {
      _x = ORPMe.ME.shtJudgeX - Param.getInstance().CAMERAX - 20;
      _m = 24;
    }
    for (int k = 0; k < this.vInformation.size(); ++k) {
      FightValue value = (FightValue) this.vInformation.elementAt(k);
      value.paint(g, _x - value.startX, _y, _m);
    }
  }

  private byte transdirection(byte dir) {
    byte curdir = this.DIR_RIGHT;
    if (dir == 3) {
      curdir = this.DIR_RIGHT;
    } else if (dir == 4) {
      curdir = this.DIR_LEFT;
    }
    return curdir;
  }

  private void updateFringhInformation() {
    if (this.vInformation != null) {
      int k = 0;
      while (k < this.vInformation.size()) {
        if (((FightValue) this.vInformation.elementAt(k)).update()) {++k;
        } else {
          this.vInformation.removeElementAt(k);
          this.showFightInformation = false;
        }
      }
    }
  }

  public void pushFightInfo(String _str, byte _type) {
    int _color = 0;
    switch (_type) {
    case 1:
      _color = 16711680;
      break;
    case 2:
      _color = 5642007;
      break;
    case 3:
      _color = 91905;
      break;
    case 4:
      _color = 255;
    }
    if (this.bytMsgShowType == 2) {
      this.showChat();
    }
    String[] _fightinfo = StringManager.wenZi(_str, Macro.SCREEN_WIDTH);
    if (this.vecFightInfo == null) {
      this.vecFightInfo = new Vector(1, 1);
    }
    byte _veclength;
    ChatContent _cc;
    for (_veclength = 0; _veclength < _fightinfo.length; ++_veclength) {
      _cc = new ChatContent();
      _cc.fontColor = _color;
      _cc.character = _fightinfo[_veclength];
      this.vecFightInfo.addElement(_cc);
    }
    _veclength = (byte)(this.vecFightInfo.size() - 10);
    for (byte i = 0; i < _veclength; ++i) {
      this.vecFightInfo.removeElementAt(i);
    }
    if (Param.getInstance().vChatFightNote == null) {
      Param.getInstance().vChatFightNote = new Vector(1, 1);
    }
    _cc = new ChatContent();
    _cc.fontColor = _color;
    _cc.character = _str;
    Param.getInstance().vChatFightNote.addElement(_cc);
    if (Param.getInstance().vChatFightNote.size() > Macro.bytMaxChatNote) {
      Param.getInstance().vChatFightNote.removeElementAt(0);
    }
    if (DCanvas.getInstance().UMenu != null) {
      DCanvas.getInstance().setNetLoad(false);
      if (MenuUI.getInstance().getState() == 42) {
        MenuUI.getInstance().blnSetChatNote = false;
        MenuUI.getInstance().setChatNote();
        MenuUI.getInstance().setChatIndex((byte) 20);
      }
    }
  }

  public void pushNpcMenu(MenuObject _mo) {
    try {
      Param.getInstance().blnIsOk = false;
      if (_mo.intOptionId != 200000 && _mo.intOptionId != 700000) {
        this.intSendMenuId = 0;
      }
      if (Param.getInstance().vMenuMemory == null) {
        Param.getInstance().vMenuMemory = new Vector(1, 1);
      } else {
        byte _type = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1)).bytType;
        if (_type == 12 || _type == 13 || _type == 16 || _type == 17 || _type == 15 || _type == -12 || _type == 14 || _type == 22) {
          Param.getInstance().vMenuMemory.removeElementAt(Param.getInstance().vMenuMemory.size() - 1);
        }
      }
      Param.getInstance().vMenuMemory.addElement(_mo);
      MenuUI.getInstance().clearMove();
      switch (_mo.bytType) {
      case - 12 : MenuUI.getInstance().setState((byte) - 113, MenuUI.getInstance().strOneTitlestr);
        MenuUI.getInstance().setMakeList((byte) - 113);
      case 0:
        break;
      case 10:
        MenuUI.getInstance().setNpcOption();
        break;
      case 11:
      case 14:
      case 22:
        if (MenuUI.getInstance().blnNpcMailSendGood) {
          MenuUI.getInstance().setNpcOption();
          NetSend var10000 = NetSend.getInstance();
          MenuUI.getInstance().getClass();
          var10000.sendNpcMoveOption((short) 0, (short) 0, 0);
          MenuUI.getInstance().setState((byte) 31, "Gửi sò qua thư");
        } else {
          MenuUI.getInstance().setState((byte) 1, Param.getInstance().strTempTitlestr);
          MenuUI.getInstance().setNpcOption();
        }
        MenuUI.getInstance().clearMove();
        break;
      case 12:
        MenuUI.getInstance().setState((byte) - 46, MenuUI.getInstance().strOneTitlestr);
        MenuUI.getInstance().setStudySkill();
        break;
      case 13:
        if (MenuUI.getInstance().blnNpcMailSendGood) {
          MenuUI.getInstance().setState((byte) 31, "Gửi sò qua thư");
        } else if (_mo.bytStep != 10 && _mo.bytStep != 21 && _mo.bytStep != 22 && _mo.bytStep != 23 && _mo.bytStep != 24 && _mo.bytStep != 25) {
          MenuUI.getInstance().setState((byte) - 39, Param.getInstance().strTempTitlestr);
        } else {
          MenuUI.getInstance().setState((byte) - 43, Param.getInstance().strTempTitlestr);
        }
        break;
      case 15:
        MenuUI.getInstance().setState((byte) - 127, MenuUI.getInstance().strOneTitlestr);
        MenuUI.getInstance().setTaskInfo((short) 0);
        MenuUI.getInstance().bytTwoMenuState = 0;

        break;
      case 16:
        MenuUI.getInstance().setState((byte) - 47, MenuUI.getInstance().strOneTitlestr);
        MenuUI.getInstance().setParcelPostButton(MenuUI.getInstance().getOneMove());
        break;
      case 17:
        MenuUI.getInstance().setState((byte) - 44, Param.getInstance().strTempTitlestr);
        Param.getInstance().bytNpcDataType = 3;
        break;
      case 23:
        Param.getInstance().strNpcInputTitle = _mo.strInfo;
        Param.getInstance().bytArrayNpcInputMax = _mo.intMaxArray;
        Param.getInstance().strArrayNpcInputName = _mo.strInfoArray;
        FormDes.getInstance().showForm((byte) 21);
        break;
      default:
        NetSend.getInstance().sendNpcMoveOption((short) 0, (short) 0, 0);
      }
    } catch(Exception var3) {
      var3.printStackTrace();
    }
    Param.getInstance().blnIsOk = true;
  }

  public ONpc getNpc(int _id) {
    synchronized(Param.getInstance().htRoleNPC) {
      return (ONpc) Param.getInstance().htRoleNPC.get(new Integer(_id));
    }
  }

  public void setRandomNpcChat() {
    Random rd = new Random();
    int p = Math.abs(rd.nextInt()) % 100;
    if (p < this.bytHaveNpcChat * 10) {
      byte _l = (byte)(Math.abs(rd.nextInt()) % this.bytHaveNpcChat);
      byte _templ = 0;
      if (Param.getInstance().htRoleNPC != null && !Param.getInstance().htRoleNPC.isEmpty()) {
        Enumeration e = Param.getInstance().htRoleNPC.elements();
        while (e.hasMoreElements()) {
          ONpc on = (ONpc) e.nextElement();
          if (on.strChat != null && on.bytChatTime == 0) {
            if (_templ >= _l) {
              on.bytChatTime = 1;
              this.intNpcChatId = on.intUserId;
              return;
            }++_templ;
          }
        }
      }
    }
  }

  public void setRandomMonsterChat() {
    Random rd = new Random();
    int i = Math.abs(rd.nextInt()) % Param.getInstance().htRoleMonster.size();
    int l = 0;
    for (Enumeration e = Param.getInstance().htRoleMonster.elements(); e.hasMoreElements(); ++l) {
      if (i == l) {
        ORMonster orm = (ORMonster) e.nextElement();
        if (orm != null && orm.strChat != null && orm.bytChatTime == 0) {
          orm.bytChatTime = 1;
          this.intMonsterChatId = orm.intUserId;
        }
        return;
      }
      e.nextElement();
    }
  }

  public void delSkillList(int[] _id) {
    label36: for (int i = 0; i < _id.length; ++i) {
      int l;
      for (l = 0; l < Param.getInstance().vSkillList.size(); ++l) {
        SkillObject so = (SkillObject) Param.getInstance().vSkillList.elementAt(l);
        if (_id[i] == so.intId) {
          Param.getInstance().vSkillList.removeElementAt(l);
          continue label36;
        }
      }
      for (l = 0; l < Param.getInstance().vSkillPassivityList.size(); ++l) {
        if (_id[i] == ((SkillObject) Param.getInstance().vSkillPassivityList.elementAt(l)).intId) {
          Param.getInstance().vSkillPassivityList.removeElementAt(l);
          break;
        }
      }
    }
    this.updateSkillShortcutKeys();
  }

  public boolean checkNpcMenuUi(int _id, int _opID) {
    if (Param.getInstance().oSelectNpc == null) {
      return false;
    } else if (Param.getInstance().intSelectId != _id) {
      return false;
    } else {
      return this.intSendMenuId == _opID;
    }
  }

  public boolean checkMeMenuUi(int _menuId) {
    if (MenuUI.menu == null) {
      return false;
    } else {
      return MenuUI.getInstance().getState() == _menuId;
    }
  }

  public boolean checkMeSystemMenuUi(int _menuId) {
    if (DCanvas.getInstance().USystemMenu == null) {
      return false;
    } else {
      return SystemMenuUI.getInstance().bytState == _menuId;
    }
  }

  public void setSkillKey(int _index, byte _key) {
    SkillObject so = null;
    so = (SkillObject) Param.getInstance().vSkillList.elementAt(_index);
    this.setSkillShortcutKeys(_key, so.intId, so.shtIcon, so.strName, _index, so.bytKey);
    so.bytKey = _key;
    NetSend.getInstance().sendShortcutKeys((byte) 2, so.intId, _key);
  }

  public void setGoodsKey(Integer _index, byte _key) {
    PackageObject _po = (PackageObject) Param.getInstance().hPackage.get(_index);
    if (_po.bytKey != _key) {
      this.setGoodsShortcutKeys(_key, _po.intId, 0, 0, 0, _po.shtIcon, _po.strName, _po.bytKey);
      _po.bytKey = _key;
      NetSend.getInstance().sendShortcutKeys((byte) 3, _po.intId, _key);
    }
  }

  public void setSystemKey(byte _key, byte _type) {
    this.setSystemShortcutKeys(_key, _type);
    NetSend.getInstance().sendShortcutKeys((byte) 1, _type, _key);
  }

  public void addStateIcon(short _icon) {
    if (this.htImgBuffIcon == null) {
      this.htImgBuffIcon = new Hashtable(1);
    }
    if (!getInstance().htImgBuffIcon.containsKey(new Short(_icon))) {
      Image buffIcon = ImageManager.CreateImage(String.valueOf(_icon), "states");
      if (buffIcon != null) {
        getInstance().htImgBuffIcon.put(new Short(_icon), buffIcon);
      }
    }
  }

  public void removeStateIcon(short _icon) {
    if (this.htImgBuffIcon == null) {
      this.htImgBuffIcon = new Hashtable(1);
    }
    if (this.htImgBuffIcon != null && getInstance().htImgBuffIcon.containsKey(new Short(_icon))) {
      Image buffIcon = ImageManager.CreateImage(String.valueOf(_icon), "states");
      buffIcon = null;
      getInstance().htImgBuffIcon.remove(new Short(_icon));
    }
  }

  public Image getStateIcon(short _icon) {
    Image buffIcon = null;
    if (getInstance().htImgBuffIcon.containsKey(new Short(_icon))) {
      buffIcon = (Image) getInstance().htImgBuffIcon.get(new Short(_icon));
    }
    return buffIcon;
  }

  public void pushRoleStateIcon(short _iconIndex) {
    short _icon = IDefines.ROLE_STATE_ICON[_iconIndex];
    if (this.shtStateIcon == null) {
      this.shtStateIcon = new short[] {
        _icon
      };
      this.addStateIcon(_icon);
    } else {
      for (int i = 0; i < this.shtStateIcon.length; ++i) {
        if (this.shtStateIcon[i] == _icon) {
          return;
        }
      }
      short[] _temp;
      if (_iconIndex == 5) {
        _temp = this.shtStateIcon;
        this.shtStateIcon = new short[_temp.length + 1];
        System.arraycopy(_temp, 0, this.shtStateIcon, 1, _temp.length);
        this.shtStateIcon[0] = _icon;
      } else {
        _temp = this.shtStateIcon;
        this.shtStateIcon = new short[_temp.length + 1];
        System.arraycopy(_temp, 0, this.shtStateIcon, 0, _temp.length);
        this.shtStateIcon[this.shtStateIcon.length - 1] = _icon;
      }
      this.addStateIcon(_icon);
    }
  }

  public void delRoleStateIcon(short _iconIndex) {
    short _icon = IDefines.ROLE_STATE_ICON[_iconIndex];
    if (this.shtStateIcon != null) {
      if (this.shtStateIcon.length == 1 && this.shtStateIcon[0] == _icon) {
        this.shtStateIcon = null;
      } else {
        int i = 0;
        while (true) {
          if (i >= this.shtStateIcon.length) {
            return;
          }
          if (this.shtStateIcon[i] == _icon) {
            short[] _temp = this.shtStateIcon;
            this.shtStateIcon = new short[this.shtStateIcon.length - 1];
            if (i != 0) {
              System.arraycopy(_temp, 0, this.shtStateIcon, 0, i);
            }
            if (i != _temp.length - 1) {
              System.arraycopy(_temp, i + 1, this.shtStateIcon, i, _temp.length - i - 1);
            }
            this.removeStateIcon(_icon);
            break;
          }++i;
        }
      }
    }
  }

  public void GoodsCD(int _id) {
    for (byte i = 0; i < 26; ++i) {
      if (Param.getInstance().intShortcutKeys[i][4] == 3 && Param.getInstance().intShortcutKeys[i][0] == _id) {
        Param.getInstance().intShortcutKeys[i][1] = Param.getInstance().intShortcutKeys[i][2];
        if (Param.getInstance().intShortcutKeys[i][3] != 0) {
          for (byte l = 0; l < 26; ++l) {
            if (Param.getInstance().intShortcutKeys[l][4] == 3 && Param.getInstance().intShortcutKeys[l][3] == Param.getInstance().intShortcutKeys[i][3] && Param.getInstance().intShortcutKeys[l][0] == _id) {
              Param.getInstance().intShortcutKeys[l][1] = Param.getInstance().intShortcutKeys[l][2];
            }
          }
        }
        break;
      }
    }
    ORPMe.ME.intGoodsCDTime = 1500;
  }

  public void DelGoodsCD(int _id) {
    for (byte i = 0; i < 26; ++i) {
      if (Param.getInstance().intShortcutKeys[i][4] == 3 && Param.getInstance().intShortcutKeys[i][0] == _id) {
        Param.getInstance().intShortcutKeys[i][1] = 0;
        if (Param.getInstance().intShortcutKeys[i][3] != 0) {
          for (byte l = 0; l < 26; ++l) {
            if (Param.getInstance().intShortcutKeys[l][4] == 3 && Param.getInstance().intShortcutKeys[l][3] == Param.getInstance().intShortcutKeys[i][3]) {
              Param.getInstance().intShortcutKeys[l][1] = 0;
            }
          }
        }
        break;
      }
    }
  }

  public void SkillCD(int _id) {
    short _type = 0;
    int i;
    SkillObject so;
    for (i = 0; i < Param.getInstance().vSkillList.size(); ++i) {
      so = (SkillObject) Param.getInstance().vSkillList.elementAt(i);
      if (so.intId == _id) {
        _type = so.shtCDType;
        so.intCDTime = so.intCDTimeMax;
        break;
      }
    }
    if (_type != 0) {
      for (i = 0; i < Param.getInstance().vSkillList.size(); ++i) {
        so = (SkillObject) Param.getInstance().vSkillList.elementAt(i);
        if (so.shtCDType == _type) {
          so.intCDTime = so.intCDTimeMax;
        }
      }
    }
  }

  public void DelSkillCD(int _id) {
    short _type = 0;
    int i;
    SkillObject so;
    for (i = 0; i < Param.getInstance().vSkillList.size(); ++i) {
      so = (SkillObject) Param.getInstance().vSkillList.elementAt(i);
      if (so.intId == _id) {
        _type = so.shtCDType;
        so.intCDTime = 0;
        break;
      }
    }
    if (_type != 0) {
      for (i = 0; i < Param.getInstance().vSkillList.size(); ++i) {
        so = (SkillObject) Param.getInstance().vSkillList.elementAt(i);
        if (so.shtCDType == _type) {
          so.intCDTime = 0;
        }
      }
    }
  }

  public void pushTeam(TeamObject _to) {
    if (Param.getInstance().vTeam != null) {
      byte l = 0;
      for (byte i = 0; i < Param.getInstance().vTeam.size(); ++i) {
        byte _tempTeamId = ((TeamObject) Param.getInstance().vTeam.elementAt(i)).bytTeamId;
        if (_tempTeamId > _to.bytTeamId) {
          break;
        }++l;
      }
      Param.getInstance().vTeam.insertElementAt(_to, l);
    }
  }

  public void setTeamNameColor(String _name, boolean _isIn) {
    Enumeration _ee = Param.getInstance().htRolePlayer.elements();
    while (_ee.hasMoreElements()) {
      ORPlayer _or = (ORPlayer) _ee.nextElement();
      if (_name.equals(_or.strNickName)) {
        _or.blnTeam = _isIn;
        break;
      }
    }
  }

  public void addTeamer() {
    byte _index = 0;
    byte[] _tempTeam = new byte[4];
    byte i;
    if (Param.getInstance().vTeam != null) {
      for (i = 0; i < Param.getInstance().vTeam.size(); ++i) {
        String _name = ((TeamObject) Param.getInstance().vTeam.elementAt(i)).strName;
        byte _idTeam = ((TeamObject) Param.getInstance().vTeam.elementAt(i)).bytTeamId;
        if (!_name.equals(ORPMe.ME.strNickName) && _idTeam == ORPMe.ME.bytMeTeamID) {
          _tempTeam[_index] = i; ++_index;
        }
      }
    }
    if (_index != -1) {
      Param.getInstance().bytsMyTeam = new byte[_index];
      for (i = 0; i < _index; ++i) {
        Param.getInstance().bytsMyTeam[i] = _tempTeam[i];
      }
      for (i = 0; i < Param.getInstance().bytsMyTeam.length; ++i) {
        TeamObject _tto = (TeamObject) Param.getInstance().vTeam.elementAt(Param.getInstance().bytsMyTeam[i]);
        Enumeration _ee = Param.getInstance().htRolePlayer.elements();
        while (_ee.hasMoreElements()) {
          ORPlayer _to = (ORPlayer) _ee.nextElement();
          if (_to.strNickName.equals(_tto.strName)) {
            if (_to.intHP == 0) {
              _tto.blnIsDeath = true;
            } else {
              _tto.blnIsDeath = false;
            }
            _tto.intNowBlood = _to.intHP;
            _tto.intMaxBlood = _to.intHPMax;
            _tto.intNowMagic = _to.intMP;
            _tto.intMaxMagic = _to.intMPMax;
          }
        }
      }
    } else {
      Param.getInstance().bytsMyTeam = null;
    }
  }

  public void updateTeamHP(ORPlayer _or, int _nowhp, int _maxhp) {
    if (_or != null && Param.getInstance().bytsMyTeam != null) {
      for (byte i = 0; i < Param.getInstance().bytsMyTeam.length; ++i) {
        byte _place = Param.getInstance().bytsMyTeam[i];
        TeamObject _to = (TeamObject) Param.getInstance().vTeam.elementAt(_place);
        if (_to.strName.equals(_or.strNickName) && _to.bytTeamId == ORPMe.ME.bytMeTeamID) {
          if (_nowhp == 0) {
            _to.blnIsDeath = true;
          } else {
            _to.blnIsDeath = false;
          }
          _to.intNowBlood = _nowhp;
          if (_maxhp != -1) {
            _to.intMaxBlood = _maxhp;
          }
          int _intmaxhp = _to.intMaxBlood;
          if (_intmaxhp != -1 && _to.intNowBlood > _intmaxhp) {
            _to.intNowBlood = _intmaxhp;
          }
          _or.blnTeam = true;
          break;
        }
      }
    }
  }

  public void updateTeamMP(ORPlayer _or, int _nowmp, int _maxmp) {
    if (_or != null && Param.getInstance().bytsMyTeam != null) {
      for (byte i = 0; i < Param.getInstance().bytsMyTeam.length; ++i) {
        byte _place = Param.getInstance().bytsMyTeam[i];
        TeamObject _to = (TeamObject) Param.getInstance().vTeam.elementAt(_place);
        if (_to.strName.equals(_or.strNickName) && _to.bytTeamId == ORPMe.ME.bytMeTeamID) {
          _to.intNowMagic = _nowmp;
          if (_maxmp != -1) {
            _to.intMaxMagic = _maxmp;
          }
          int _intmaxmp = _to.intMaxMagic;
          if (_intmaxmp != -1 && _to.intNowMagic > _intmaxmp) {
            _to.intNowMagic = _intmaxmp;
          }
          _or.blnTeam = true;
          break;
        }
      }
    }
  }

  public void updateOtherHP(int id, int _nowhp, int _maxhp) {
    for (byte i = 0; i < Param.getInstance().bytsMyTeam.length; ++i) {
      byte _place = Param.getInstance().bytsMyTeam[i];
      TeamObject _to = (TeamObject) Param.getInstance().vTeam.elementAt(_place);
      if (_to.intId == id) {
        if (_nowhp == 0) {
          _to.blnIsDeath = true;
        } else {
          _to.blnIsDeath = false;
        }
        _to.intNowBlood = _nowhp;
        if (_maxhp != -1) {
          _to.intMaxBlood = _maxhp;
        }
        int _intmaxhp = _to.intMaxBlood;
        if (_intmaxhp != -1 && _to.intNowBlood > _intmaxhp) {
          _to.intNowBlood = _intmaxhp;
        }
        break;
      }
    }
  }

  public void updateOtherMP(int id, int _nowmp, int _maxmp) {
    for (byte i = 0; i < Param.getInstance().bytsMyTeam.length; ++i) {
      byte _place = Param.getInstance().bytsMyTeam[i];
      TeamObject _to = (TeamObject) Param.getInstance().vTeam.elementAt(_place);
      if (_to.intId == id) {
        _to.intNowMagic = _nowmp;
        if (_maxmp != -1) {
          _to.intMaxMagic = _maxmp;
        }
        int _intmaxmp = _to.intMaxMagic;
        if (_intmaxmp != -1 && _to.intNowMagic > _intmaxmp) {
          _to.intNowMagic = _intmaxmp;
        }
        break;
      }
    }
  }

  public void checkEquipStamina() {
    Enumeration e = Param.getInstance().hPackageEquip.elements();
    while (e.hasMoreElements()) {
      PackageObject _po = (PackageObject) e.nextElement();
      if (_po.shtStamina * 100 / _po.shtStaminaMax <= 20) {
        this.pushRoleStateIcon((short) 0);
        return;
      }
    }
    this.delRoleStateIcon((short) 0);
  }

  public void checkBox(int _id, byte _y) {
    if (Param.getInstance().htBox != null && !Param.getInstance().htBox.isEmpty()) {
      Enumeration e = Param.getInstance().htBox.elements();
      Box _box;
      while (e.hasMoreElements()) {
        _box = (Box) e.nextElement();
        if (_box.bytTileY == _y && _id == _box.intMonsterId) {
          if (!_box.blnIsDraw) {
            _box.blnIsDraw = true;
            if (_box.blnShine) {++Map.getInstance().bytsBoxXY[_box.bytTileY][_box.bytTileX];
            }
          }
          return;
        }
      }
      e = Param.getInstance().htBox.elements();
      while (e.hasMoreElements()) {
        _box = (Box) e.nextElement();
        if (!_box.blnIsDraw) {
          _box.blnIsDraw = true;
          if (_box.blnShine) {++Map.getInstance().bytsBoxXY[_box.bytTileY][_box.bytTileX];
          }
        }
      }
    }
  }

  public void setButton() {
    if (this.bytDrawType == 0) {
      if (Param.getInstance().intSelectId < 0) {
        if (!ORPMe.ME.blnStall) {
          this.setButton(this.bytsButtonType[0], 100, 3);
        } else {
          this.setButton(this.bytsButtonType[0], 1, 3);
        }
      } else if (Param.getInstance().bytSelectType == 1) {
        if (Param.getInstance().oSelectNpc.blnNpc) {
          if (Param.getInstance().oSelectNpc.blnCountry && Param.getInstance().oSelectNpc.blnIsTalk) {
            if (!Param.getInstance().oSelectNpc.blnWood) {
              this.setButton(0, 17, 2);
            } else {
              this.setButton(0, 7, 2);
            }
          } else {
            this.setButton(0, 100, 2);
          }
        } else {
          this.setButton(0, 7, 2);
        }
      } else if (Param.getInstance().bytSelectType == 4) {
        if (Param.getInstance().bSelectBox.blnShine) {
          this.setButton(0, 14, 2);
        } else {
          this.setButton(0, 100, 2);
        }
      } else if (Param.getInstance().bytSelectType == 5) {
        if (Param.getInstance().bSelectTask.blnShine) {
          if (Param.getInstance().bSelectTask.bytTaskType == 0) {
            this.setButton(0, 4, 2);
          } else {
            this.setButton(0, 14, 2);
          }
        }
      } else if (!Param.getInstance().oSelectRole.blnIsAttack) {
        if (Param.getInstance().bytSelectType == 3) {
          this.setButton(0, 100, 2);
        } else if (Param.getInstance().oSelectRole.bytCountry == ORPMe.ME.bytCountry) {
          this.setButton(0, 4, 2);
        } else {
          this.setButton(0, 100, 2);
        }
      } else if (ORPMe.ME.shtImmobilityTime > 0 && ORPMe.ME.blnAttackFlag) {
        this.setButton(0, 100, 2);
      } else if (Param.getInstance().oSelectRole.bytState == 5) {
        this.setButton(0, 100, 2);
      } else {
        this.setButton(0, 5, 2);
      }
    }
  }

  public void setRoleEffect(ORole _o, int _id, short _time) {}

  public void setRoleEffect_Conceal(ORPlayer _o) {
    _o.bytConceal = 2;
    if (_o.intUserId == ORPMe.ME.intUserId) {
      if (Param.getInstance().imgConceal == null) {
        Param.getInstance().imgConceal = ImageManager.CreateImage("conceal", "ingame");
      }
      _o.bytConceal = 1;
      _o.bytConcealDrawRole = 1;
      _o.bytConcealIndex = 0;
      _o.bytConcealAdd = 1;
    } else if (Param.getInstance().intSelectId == _o.intUserId) {
      ORPMe.ME.delSelsectRole();
    }
  }

  public void delRoleEffect(ORole _o, int _id) {}

  public void delRoleEffect_Conceal(ORPlayer _o) {
    if (_o.intUserId == ORPMe.ME.intUserId) {
      _o.bytConcealDrawRole = 2;
      _o.bytConcealIndex = 3;
      _o.bytConcealAdd = -1;
    } else {
      _o.bytConceal = 0;
    }
  }

  public byte pointerCheckBuff() {
    byte _type = -1;
    int _x;
    int _y;
    if (ORPMe.ME.intsBuff != null && DCanvas.getInstance().IsPointerDown(Param.GAME_UI_ME_DRAWBUFFX + this._drawMeOffX, Param.GAME_UI_ME_DRAWBUFFY, 72, 9) || ORPMe.ME.intsDeBuff != null && DCanvas.getInstance().IsPointerDown(Param.GAME_UI_ME_DRAWBUFFX + this._drawMeOffX, Param.GAME_UI_ME_DRAWBUFFY + 9, 72, 9)) {
      _x = DCanvas.getInstance().CurPressedX - Param.GAME_UI_ME_DRAWBUFFX - this._drawMeOffX;
      _y = DCanvas.getInstance().CurPressedY - Param.GAME_UI_ME_DRAWBUFFY;
      _type = (byte)(_x / 9 + _y / 9 * 10);
      if (this.checkBuffIndex(_type)) {
        this.bytBuffIndex = _type;
      } else {
        _type = -1;
      }
    }
    if (Param.getInstance().oSelectRole != null && (Param.getInstance().oSelectRole.intsBuff != null && DCanvas.getInstance().IsPointerDown(Param.GAME_UI_ROLE_DRAWBUFFX - 72, Param.GAME_UI_ROLE_DRAWBUFFY, 72, 9) || Param.getInstance().oSelectRole.intsDeBuff != null && DCanvas.getInstance().IsPointerDown(Param.GAME_UI_ROLE_DRAWBUFFX - 72, Param.GAME_UI_ROLE_DRAWBUFFY + 9, 72, 9))) {
      _x = Param.GAME_UI_ROLE_DRAWBUFFX - DCanvas.getInstance().CurPressedX;
      _y = DCanvas.getInstance().CurPressedY - Param.GAME_UI_ROLE_DRAWBUFFY;
      _type = (byte)(_x / 9 + _y / 9 * 10 + 20);
      if (this.checkBuffIndex(_type)) {
        this.bytBuffIndex = _type;
      } else {
        _type = -1;
      }
    }
    return _type;
  }

  public void keyDownChatSwitch() {
    if (!this.blnChannelType) {
      this.blnChannelType = true;
    } else {++this.bytMsgShowType;
      if (this.bytMsgShowType > 3) {
        this.bytMsgShowType = 0;
      }
    }
    this.showChat();
  }

  public void drawChatRect(Graphics g, int _rx, int _ry, int _rw, int _rh, int _dx, boolean _type) {
    //EDIT
    for (int l = 0; l < _rh; l += Macro.FONTHEIGHT) {
      int dl = Macro.FONTHEIGHT;
      if (l + Macro.FONTHEIGHT > _rh) {
        dl = _rh - l;
      }
      int i;
      for (i = 0; i < _rw - 2 - 16; i += 16) {
        g.drawRGB(Param.getInstance().intsChatColor, 0, 16, _rx + i + 1, _ry + l, 16, dl, true);
      }
      if (i < _rw - 2) {
        g.drawRGB(Param.getInstance().intsChatColor, 0, 16, _rx + i + 1, _ry + l, _rw - 2 - i, dl, true);
      }
    }
    g.setColor(12298871);
    g.drawLine(_rx + 1, _ry + 1, _rx - 1 + _rw, _ry + 1);
    g.drawLine(_rx + 1, _ry + _rh - 1, _rx - 1 + _rw, _ry + _rh - 1);
    g.drawLine(_rx + 1, _ry + 1, _rx + 1, _ry + _rh - 1);
    g.drawLine(_rx - 1 + _rw, _ry + 1, _rx - 1 + _rw, _ry + _rh - 1);
    g.setColor(7816243);
    g.drawLine(_rx + 1, _ry, _rx + _rw - 2, _ry);
    g.drawLine(_rx + 1, _ry + _rh, _rx + _rw - 2, _ry + _rh);
    g.drawLine(_rx, _ry + 1, _rx, _ry + _rh - 2);
    g.drawLine(_rx + _rw, _ry + 1, _rx + _rw, _ry + _rh - 2);
  }

  public void StartPK(int _id, byte cycle, byte _cutdown, short _totaltime) {
    if (Param.getInstance().htRolePlayer != null) {
      ORPlayer _op = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(_id));
      if (_op != null) {
        this.intPKRoleId = _id;
        this.blnPK = false;
        this.intPKTime = _totaltime * 1000;
        this.intPKTempTime = _cutdown * 1000;
        this.TimeCycle = cycle * 1000;
        DCanvas.getInstance().addInformation(this.intPKTempTime / 1000 + STRING_CUE_DUEL_FITOUT);
      }
    }
  }

  public void endPK(boolean _type) {
    this.blnPK = false;
    this.intPKTime = 0;
    if (_type) {
      DCanvas.getInstance().addInformation(STRING_CUE_DUEL_OVER);
    }
    if (Param.getInstance().htRolePlayer != null) {
      ORPlayer _op = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(this.intPKRoleId));
      if (_op != null) {
        _op.blnIsAttack = false;
        if (this.intPKRoleId == Param.getInstance().intSelectId) {
          ORPMe.ME.setSelectRole(Param.getInstance().oSelectRole);
        }
      }
    }
    this.intPKRoleId = -1;
  }

  public void logicMoney() {++this.bytMoneyIndex;
    if (this.bytMoneyIndex > 12) {
      this.bytMoneyIndex = 0;
    }
  }

  public void drawBullion(Graphics g, int _x, int _y) {
    Param.getInstance().moneyQs.drawAnimationFrame(g, 0, 0, _x, _y);
  }

  public void drawMoneyNum(Graphics g, int n, int _x, int _y) {
    StringBuffer sb = new StringBuffer(Integer.toString(n));
    for (int i = 0; i < sb.length(); ++i) {
      int c = sb.charAt(i) - 48;
      try {
        DrawBase.drawRegion(Param.getInstance().imgMoneyNum, _x + i * 7, _y, c * 5, 0, 5, 8, 0, 20);
      } catch(Exception var9) {}
    }
  }

  public void drawEquipNum(Graphics g, int n, int _x, int _y) {
    boolean type = true;
    if (n < 0) {
      n = -n;
      type = false;
    }
    StringBuffer sb = new StringBuffer(Integer.toString(n));
    if (type) {
      if (Param.getInstance().imgPlusNum != null) {
        DrawBase.drawRegion(Param.getInstance().imgPlusNum, _x, _y, 60, 0, 5, 8, 0, 20);
      }
    } else if (Param.getInstance().imgMinusNum != null) {
      DrawBase.drawRegion(Param.getInstance().imgMinusNum, _x, _y, 55, 0, 5, 8, 0, 20);
    }
    for (int i = 0; i < sb.length(); ++i) {
      int c = sb.charAt(i) - 48;
      try {
        if (type) {
          if (Param.getInstance().imgPlusNum != null) {
            DrawBase.drawRegion(Param.getInstance().imgPlusNum, _x + (i + 1) * 7, _y, c * 5, 0, 5, 8, 0, 20);
          }
        } else if (Param.getInstance().imgMinusNum != null) {
          DrawBase.drawRegion(Param.getInstance().imgMinusNum, _x + (i + 1) * 7, _y, c * 5, 0, 5, 8, 0, 20);
        }
      } catch(Exception var10) {}
    }
  }

  public void drawWhiteMoneyNum(Graphics g, int n, int _x, int _y) {
    StringBuffer sb = new StringBuffer(Integer.toString(n));
    for (int i = 0; i < sb.length(); ++i) {
      int c = sb.charAt(i) - 48;
      DrawBase.drawRegion(Param.getInstance().imgHMPNum, _x + i * 7, _y, c * 5, 0, 5, 8, 0, 20);
    }
  }

  public void drawOptionImage(Graphics g, Image _img, short _x, short _y, byte _modi) {
    if (_img != null) {
      // Icon vat pham dung truoc/sau chu: o vuong cao bang dong (toi da 20, chu bat dau cach 20), icon lap day o.
      int w = _img.getWidth();
      if (w <= 20 && _img.getHeight() <= 20 && (_modi == 20 || _modi == 24)) {
        int s = Math.min(Macro.FONTHEIGHT, 20);
        int ox = _modi == 20 ? _x : _x - s;
        if (s > w) {
          base.HdWorld.drawIconFill(g, _img, ox, _y + ((Macro.FONTHEIGHT - s) >> 1), s, 100);
          return;
        }
      }
      short _tempy = (short)(_y + (Macro.FONTHEIGHT - _img.getHeight()) / 2);
      DrawBase.drawImage(_img, _x, _tempy, _modi);
    }
  }

  public void drawInputRect(Graphics g, int _num, int x, int _y, int _w, int _h, boolean _isshow) {
    short mIconOffset = 19;
    short _x;
    if (_isshow) {
      _x = (short)(x + mIconOffset);
      _w -= mIconOffset;
    } else {
      _x = (short) x;
    }
    g.setColor(IDefines.UI_THEME_PANEL_DARK);
    g.fillRect(_x, _y, _w, _h);
    g.setColor(IDefines.UI_THEME_PANEL_DARK);
    g.drawLine(_x, _y, _x + _w - 1, _y);
    g.drawLine(_x, _y, _x, _y + _h - 1);
    g.setColor(IDefines.UI_THEME_PANEL);
    g.drawLine(_x + 1, _y + 1, _x + 1 + _w - 2, _y + 1);
    g.drawLine(_x + 1, _y + 2, _x + 1, _y + _h - 2);
    g.setColor(IDefines.UI_THEME_PANEL_LIGHT);
    g.drawLine(_x + _w - 2, _y + 1, _x + _w - 2, _y + 1 + _h - 2);
    g.drawLine(_x + 1, _y + _h - 2, _x + 1 + _w - 2, _y + _h - 2);
    g.setColor(IDefines.UI_THEME_GOLD);
    g.drawLine(_x, _y + _h - 1, _x + _w - 1, _y + _h - 1);
    g.drawLine(_x + _w - 1, _y, _x + _w - 1, _y + _h - 1);
    if (_num >= 0) {
      short _numx = (short)(_x + 4);
      this.drawMoneyNum(g, _num, _numx, _y + 4);
    }
    if (_isshow) {
      this.drawBullion(g, _x - mIconOffset, _y + 7);
    }
  }

  public void backSmallRect(Graphics g, int _x, int _y, int w, int h) {
    DrawBase.drawBox(_x, _y, w, h, this.smallRectColor, true);
  }

  public void drawTeamImageOption(Graphics g, TeamObject _to, short _x, short _y, byte _modi) {
    int _color;
    if (_to.blnIsOnLine) {
      int _intMale = _to.blnIsMale ? 1268117 : 13898001;
      _color = 16777215;
    } else {
      int var10000 = Macro.INT_PROP_COLOR[0];
    }
    if (DCanvas.getInstance().UMenu != null) {
      MenuUI.getInstance().scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
      String _remark = MenuUI.getInstance().getLeaguerRemark(_to);
      short _remarkX = (short)(Macro.SCREEN_WIDTH - Macro.font.stringWidth(_remark) - 18 - 3);
      if (_to.bytTroopRank == 3) {
        _color = _to.blnIsOnLine ? 12912648 : Macro.INT_PROP_COLOR[0];
      } else if (_to.bytTroopRank == 2) {
        _color = _to.blnIsOnLine ? 15621517 : Macro.INT_PROP_COLOR[0];
      } else {
        _color = _to.blnIsOnLine ? common.UiSkin.ink(0) : Macro.INT_PROP_COLOR[0];
      }
      g.setColor(_color);
      g.drawString(_to.strName, _x, _y, 20);
      if (_to.bytTroopRank == 1) {
        g.drawString("Đội viên", _remarkX - MenuUI.getInstance().scroll_OFF, _y, 20);
      } else if (_to.bytTroopRank == 2) {
        g.drawString("Trợ thủ", _remarkX - MenuUI.getInstance().scroll_OFF, _y, 20);
      } else if (_to.bytTroopRank == 3) {
        g.drawString("Đội trưởng", _remarkX - MenuUI.getInstance().scroll_OFF, _y, 20);
      }
    } else {
      this.drawTeamName(g, _to.strName, (short)(_x + this.teamheadwidth), (short)(_y + this.teamheadheight / 2 + 4), _to.intNowBlood, _to.intMaxBlood, _to.blnIsDeath);
      this.TeamBM.drawAnimationFrame(g, 0, 0, 0, _y);
      this.drawTeamHp(g, _to.intNowBlood, _to.intMaxBlood, 0, _y);
      this.drawTeamMp(g, _to.intNowMagic, _to.intMaxMagic, 0, _y);
      int teamheadY = _y + (this.teamheadheight >> 1) - 4;
      Param.getInstance().sprRolePortrait.drawAnimationFrame(g, _to.bytHead, 0, 19, teamheadY);
      if (_to.blnIsOnLine) {
        int _lvx = _x + 18 - Integer.toString(_to.shtLevel).length() * 4;
        this.drawWhiteNum(g, _to.shtLevel, _lvx + 4, _y + this.teamheadheight - 9);
      }
    }
  }

  private void drawTeamName(Graphics g, String _name, short _x, short _y, int _now, int _max, boolean _dead) {
    if (!_dead) {}
    int _color = 16777215;
    if (_dead) {
      _color = 16711680;
    }
    StringManager.drawShadowWord(g, _name, _x, _y - 16, _color, 0, 20);
  }

  public void drawTeamRank(Graphics g, byte _rank, int _x, int _y) {
    boolean _temprank = false;
    if (_rank == 3) {
      _temprank = false;
    } else if (_rank == 2) {
      _temprank = true;
    } else {
      _temprank = true;
    }
  }

  public void drawWordMove(Graphics g, String[] string, int _x, int _y, byte _modi) {
    if (string != null) {
      g.setColor(0);
      for (byte i = 0; i < string.length; ++i) {
        g.drawString(string[i], _x, _y + i * Macro.FONTHEIGHT, _modi);
      }
    }
  }

  public void drawRectTypeA(Graphics g, String _Titlestr, String _name, int _color, String _key) {
    short _rectH_down = (short)(Macro.SCREEN_HEIGHT - (Macro.FONTHEIGHT * 2 + Macro.shtRectHeight + 31));
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
    if (_Titlestr != null && !_Titlestr.equals("")) {
      StringManager.drawShadowWord(g, _Titlestr, Macro.SCREEN_WIDTH / 2, 7, Macro.INT_TITLE_COLOR[1], Macro.INT_TITLE_COLOR[0], 17);
    }
    g.setColor(_color);
    g.drawString(_name, Macro.SCREEN_WIDTH / 2, Macro.FONTHEIGHT + Macro.shtRectHeight + 8, 17);
    if (_key != null && !_key.equals("")) {
      short _namex = (short)((Macro.SCREEN_WIDTH + Macro.font.stringWidth(_name) + Macro.FONTW) / 2);
      g.setColor(common.UiSkin.ink(0));
      g.drawString(_key, _namex, Macro.FONTHEIGHT + Macro.shtRectHeight + 8, 20);
    }
  }

  public void getEquioAttribute(Hashtable _hashtable, int _Index) {
    this.vsColorInfo = null;
    Param.getInstance().blnColorInfo = true;
    if (MenuUI.getInstance() != null) {
      MenuUI.getInstance().setEquipPackage(_hashtable, _Index);
    }
    this.getWeaponAttribute((PackageObject) _hashtable.get(new Integer(_Index)));
  }

  public void getEquioAttribute(PackageObject po) {
    this.vsColorInfo = null;
    Param.getInstance().blnColorInfo = true;
    this.getWeaponAttribute(po);
  }

  private void addColorInfo(Vector _vc) {
    this.vsColorInfo = this.setNoteVector(this.vsColorInfo, _vc);
  }

  public Vector[] setNoteVector(Vector[] _vector, Vector _v) {
    if (_vector == null) {
      _vector = new Vector[] {
        _v
      };
    } else {
      Vector[] _tempvector = _vector;
      _vector = new Vector[_vector.length + 1];
      System.arraycopy(_tempvector, 0, _vector, 0, _tempvector.length);
      _vector[_tempvector.length] = _v;
    }
    return _vector;
  }
  //BO
  private void getWeaponAttribute(PackageObject _po) {
    StringBuffer _sb = null;
    Vector _vector = null;
    ChatContent _cc;
    if (DCanvas.getInstance().UMenu != null && Param.getInstance().oSelectNpc != null && _po.intPaiMaiPrice != -1) {
      _vector = new Vector(1, 1);
      _cc = new ChatContent();
      _cc.fontColor = 16762434;
      _cc.character = "Giá bán ra: " + _po.intPaiMaiPrice;
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    if (_po.bytSeal == 1) {
      if (Macro.font.stringWidth("Đã phong ấn, nhưng có thể sử dụng trang bị chúc phúc chi quang giải trừ") > StringManager.getNewLineW()) {
        _vector = new Vector(1, 1);
        _cc = new ChatContent();
        _cc.fontColor = 16711680;
        _cc.character = "Đã phong ấn";
        _cc.type = 1;
        _vector.addElement(_cc);
        this.addColorInfo(_vector);
        _vector = new Vector(1, 1);
        _cc = new ChatContent();
        _cc.fontColor = 16711680;
        _cc.character = "Nhưng sử dụng trang bị chúc phúc chi quang giải trừ ";
        _cc.type = 1;
        _vector.addElement(_cc);
        this.addColorInfo(_vector);
      } else {
        _vector = new Vector(1, 1);
        _cc = new ChatContent();
        _cc.fontColor = 16711680;
        _cc.character = "Đã phong ấn, nhưng có thể sử dụng trang bị chúc phúc chi quang giải trừ";
        _cc.type = 1;
        _vector.addElement(_cc);
        this.addColorInfo(_vector);
      }
    }
    _vector = new Vector(1, 1);
    _cc = new ChatContent();
    _cc.character = _po.strName + "(" + Macro.STRING_PROP_NAME[_po.bytQuality] + ")";
    _cc.fontColor = _po.intColor;
    _cc.type = 1;
    _cc.type = 1;
    _vector.addElement(_cc);
    this.addColorInfo(_vector);
    if (_po.byteEquipFixed != -1) {
      _vector = new Vector(1, 1);
      _cc = new ChatContent();
      _cc.fontColor = 16762434;
      _cc.character = Macro.STRING_WEAPON_PART[_po.byteEquipFixed];
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    _vector = new Vector(1, 1);
    _cc = new ChatContent();
    _cc.fontColor = 16762434;
    if (_po.byteEquipPart > 0 && _po.byteEquipPart <= 3) {
      _cc.character = Macro.STRING_PROP_ARMOR[_po.byteEquipPart - 1];
      _cc.type = 0;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    _vector = new Vector(1, 1);
    _cc = new ChatContent();
    if (_po.byteEquipType >= 10) {
      _cc.character = Macro.STRING_WEAPON[_po.byteEquipType % 10];
      _cc.type = 0;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    if (_po.bytOperation != 1) {
      _vector = new Vector(1, 1);
      _cc = new ChatContent();
      _cc.fontColor = 16762434;
      String _temp;
      if (_po.bytOperation == 2) {
        _temp = "Trang bị xong khóa";
        if (_po.bytIsBind == 1) {
          _temp = _temp + "(Đã khóa)";
        }
        if (_po.bytIsBind != 1) {
          _temp = _temp + "(Chưa khóa)";
        }
        _cc.character = _temp;
      } else if (_po.bytOperation == 3) {
        _temp = "Nhặt xong khóa";
        if (_po.bytIsBind == 1) {
          _temp = _temp + "(Đã khóa)";
        }
        if (_po.bytIsBind != 1) {
          _temp = _temp + "(Chưa khóa)";
        }
        _cc.character = _temp;
      }
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    _vector = new Vector(1, 1);
    _cc = new ChatContent();
    if (_po.byteEquipType >= 10 && ORole.WeaponToCareer(_po.byteEquipType) != null) {
      if (ORole.canEquipWeapon(ORPMe.ME.bytOccupation, _po.byteEquipType)) {
        _cc.fontColor = 16762434;
      } else {
        _cc.fontColor = 16711680;
      }
      _cc.character = "Phái thích hợp " + ORole.WeaponToCareer(_po.byteEquipType);
      _cc.type = 0;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    if (_po.byteEquipPart > 0 && ORole.WeaponToCareer(_po.byteEquipPart) != null) {
      if (ORole.canEquipEquipment(ORPMe.ME.bytOccupation, _po.byteEquipPart)) {
        _cc.fontColor = 16762434;
      } else {
        _cc.fontColor = 16711680;
      }
      _cc.character = "Phái thích hợp: " + ORole.WeaponToCareer(_po.byteEquipPart);
      _cc.type = 0;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte minMagic;
    if (!Param.getInstance().GoodsSee) {
      int _precent = MenuUI.getInstance().RoundHole * 3 % Macro.FONTHEIGHT == 0 ? 0 : 1;
      int _area = MenuUI.getInstance().RoundHole * 3 / Macro.FONTHEIGHT + _precent + 1;
      String[] _temp = new String[_area];
      for (int i = 0; i < _temp.length; ++i) {
        _temp[i] = " ";
      }
      for (minMagic = 0; minMagic < _temp.length; ++minMagic) {
        _vector = new Vector(1, 1);
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[minMagic];
        _cc.type = 2;
        _vector.addElement(_cc);
        this.addColorInfo(_vector);
      }
      Param.getInstance().RunOnce = true;
    }
    byte _byttype = 0;
    byte i;
    if (_po.bytsAggrandizement != null) {
      _byttype = (byte)(_po.bytsAggrandizement.length <= 4 ? 1 : 2);
      Vector _temp0 = this.getBaseAttribute(_po.bytsAggrandizement, _po.bytsAttribute, _po.shtsAttributeInfo);
      if (_temp0 != null && !_temp0.isEmpty()) {
        for (i = 0; i < _temp0.size(); ++i) {
          _vector = new Vector(1, 1);
          _cc = new ChatContent();
          _cc.fontColor = 16762434;
          _cc.character = (String) _temp0.elementAt(i);
          _cc.type = 1;
          _vector.addElement(_cc);
          this.addColorInfo(_vector);
        }
      }
    }
    byte _minattk = this.getAttributeIndex((byte) 25, _po.bytsAttribute);
    i = this.getAttributeIndex((byte) 26, _po.bytsAttribute);
    if (_minattk != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Công kích vật lý: ");
      _sb.append(_po.shtsAttributeInfo[_minattk]);
      _sb.append("-");
      _sb.append(_po.shtsAttributeInfo[i]);
      String[] _temp = StringManager.wenZi(_sb.toString(), StringManager.getNewLineW());
      for (i = 0; i < _temp.length; ++i) {
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[i];
        _cc.type = 1;
        _vector.addElement(_cc);
      }
      this.addColorInfo(_vector);
    }
    minMagic = this.getAttributeIndex((byte) 42, _po.bytsAttribute);
    i = this.getAttributeIndex((byte) 41, _po.bytsAttribute);
    byte _hp;
    if (minMagic != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Công kích pháp thuật: ");
      _sb.append(_po.shtsAttributeInfo[minMagic]);
      _sb.append("-");
      _sb.append(_po.shtsAttributeInfo[i]);
      String[] _temp = StringManager.wenZi(_sb.toString(), StringManager.getNewLineW());
      for (_hp = 0; _hp < _temp.length; ++_hp) {
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[_hp];
        _cc.type = 1;
        _vector.addElement(_cc);
      }
      this.addColorInfo(_vector);
    }
    byte _defense = this.getAttributeIndex((byte) 19, _po.bytsAttribute);
    if (_defense != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Phòng ngự vật lý: ");
      _sb.append(_po.shtsAttributeInfo[_defense]);
      if (_byttype != 0 && _po.bytsAggrandizement[_byttype == 1 ? 1 : 3] >= 1) {
        int _temp00 = (_po.bytsAggrandizement[_byttype == 1 ? 1 : 3] * _po.shtsAttributeInfo[_defense] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp00);
        _sb.append(")");
      }
      String[] _temp = StringManager.wenZi(_sb.toString(), StringManager.getNewLineW());
      for (i = 0; i < _temp.length; ++i) {
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[i];
        _cc.type = 1;
        _vector.addElement(_cc);
      }
      this.addColorInfo(_vector);
    }
    _hp = this.getAttributeIndex((byte) 13, _po.bytsAttribute);
    if (_hp != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Hp +  ");
      _sb.append(_po.shtsAttributeInfo[_hp]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    i = this.getAttributeIndex((byte) 14, _po.bytsAttribute);
    if (i != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Mp	+  ");
      _sb.append(_po.shtsAttributeInfo[i]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _attackdistance = this.getAttributeIndex((byte) 39, _po.bytsAttribute);
    if (_attackdistance != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Cự ly công kích: ");
      _sb.append(_po.shtsAttributeInfo[_attackdistance]);
      _cc = new ChatContent();
      _cc.fontColor = 16762434;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _attackimmo = this.getAttributeIndex((byte) 40, _po.bytsAttribute);
    if (_attackimmo != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Tốc độ công kích：");
      _sb.append(_po.shtsAttributeInfo[_attackimmo] / 1000);
      _sb.append(".");
      _sb.append(_po.shtsAttributeInfo[_attackimmo] % 1000 / 100);
      _sb.append(" giây");
      _cc = new ChatContent();
      _cc.fontColor = 16762434;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    new Vector(1, 1);
    _sb = new StringBuffer();
    if (_po.shtStaminaMax != 0) {
      _vector = new Vector(1, 1);
      _sb.append("Độ bền: ");
      _sb.append(_po.shtStamina);
      _sb.append("/");
      _sb.append(_po.shtStaminaMax);
      _cc = new ChatContent();
      _cc.fontColor = 16762434;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    _vector = new Vector(1, 1);
    _cc = new ChatContent();
    _sb = new StringBuffer();
    _sb.append("Cần cấp đạt được: ");
    _sb.append(_po.shtLevel);
    _sb.append(" cấp");
    _cc.fontColor = _po.shtLevel > ORPMe.ME.shtLevel ? 16711680 : 16762434;
    _cc.character = _sb.toString();
    _cc.type = 0;
    _vector.addElement(_cc);
    this.addColorInfo(_vector);
    byte _strength = this.getAttributeIndex((byte) 9, _po.bytsAttribute);
    if (_strength != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Sức  +  ");
      _sb.append(_po.shtsAttributeInfo[_strength]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _agility = this.getAttributeIndex((byte) 11, _po.bytsAttribute);
    if (_agility != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Nhanh  +  ");
      _sb.append(_po.shtsAttributeInfo[_agility]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _stamina = this.getAttributeIndex((byte) 7, _po.bytsAttribute);
    if (_stamina != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Thể  +  ");
      _sb.append(_po.shtsAttributeInfo[_stamina]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _inte = this.getAttributeIndex((byte) 8, _po.bytsAttribute);
    if (_inte != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Trí  +  ");
      _sb.append(_po.shtsAttributeInfo[_inte]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _spirit = this.getAttributeIndex((byte) 10, _po.bytsAttribute);
    if (_spirit != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Tinh thần  +  ");
      _sb.append(_po.shtsAttributeInfo[_spirit]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _luck = this.getAttributeIndex((byte) 12, _po.bytsAttribute);
    if (_luck != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("May mắn  +  ");
      _sb.append(_po.shtsAttributeInfo[_luck]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _hpy_death_lvl = this.getAttributeIndex((byte) 15, _po.bytsAttribute);
    if (_hpy_death_lvl != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Vật lý bạo kích  +  ");
      _sb.append(_po.shtsAttributeInfo[_hpy_death_lvl]);
      _sb.append("%");
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _mag_death_lvl = this.getAttributeIndex((byte) 16, _po.bytsAttribute);
    if (_mag_death_lvl != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Ma pháp bạo kích  +  ");
      _sb.append(_po.shtsAttributeInfo[_mag_death_lvl]);
      _sb.append("%");
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _duck_lvl = this.getAttributeIndex((byte) 18, _po.bytsAttribute);
    if (_duck_lvl != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Cấp né tránh  +  ");
      _sb.append(_po.shtsAttributeInfo[_duck_lvl]);
      _sb.append("%");
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _minsanctity = this.getAttributeIndex((byte) 27, _po.bytsAttribute);
    byte _maxsanctity = this.getAttributeIndex((byte) 32, _po.bytsAttribute);
    if (_minsanctity != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Kháng Thần Thánh");
      _sb.append(_po.shtsAttributeInfo[_minsanctity]);
      _sb.append("-");
      _sb.append(_po.shtsAttributeInfo[_maxsanctity]);
      if (_byttype != 0 && _po.bytsAggrandizement[_byttype == 1 ? 2 : 4] >= 1) {
        int _temp00 = (_po.bytsAggrandizement[_byttype == 1 ? 2 : 4] * ((_po.shtsAttributeInfo[_minsanctity] + _po.shtsAttributeInfo[_maxsanctity]) / 2) * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp00);
        _sb.append(")");
      }
      String[] _temp = StringManager.wenZi(_sb.toString(), StringManager.getNewLineW());
      for (i = 0; i < _temp.length; ++i) {
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[i];
        _cc.type = 1;
        _vector.addElement(_cc);
      }
      this.addColorInfo(_vector);
    }
    byte _minumbra = this.getAttributeIndex((byte) 28, _po.bytsAttribute);
    i = this.getAttributeIndex((byte) 33, _po.bytsAttribute);
    if (_minumbra != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Kháng Ám Ảnh：");
      _sb.append(_po.shtsAttributeInfo[_minumbra]);
      _sb.append("-");
      _sb.append(_po.shtsAttributeInfo[i]);
      if (_byttype != 0 && _po.bytsAggrandizement[_byttype == 1 ? 2 : 4] >= 1) {
        int _temp00 = (_po.bytsAggrandizement[_byttype == 1 ? 2 : 4] * ((_po.shtsAttributeInfo[_minumbra] + _po.shtsAttributeInfo[i]) / 2) * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp00);
        _sb.append(")");
      }
      String[] _temp = StringManager.wenZi(_sb.toString(), StringManager.getNewLineW());
      for (i = 0; i < _temp.length; ++i) {
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[i];
        _cc.type = 1;
        _vector.addElement(_cc);
      }
      this.addColorInfo(_vector);
    }
    byte _minfire = this.getAttributeIndex((byte) 29, _po.bytsAttribute);
    i = this.getAttributeIndex((byte) 34, _po.bytsAttribute);
    if (_minfire != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Kháng Hỏa：");
      _sb.append(_po.shtsAttributeInfo[_minfire]);
      _sb.append("-");
      _sb.append(_po.shtsAttributeInfo[i]);
      if (_byttype != 0 && _po.bytsAggrandizement[_byttype == 1 ? 2 : 4] >= 1) {
        int _temp00 = (_po.bytsAggrandizement[_byttype == 1 ? 2 : 4] * ((_po.shtsAttributeInfo[_minfire] + _po.shtsAttributeInfo[i]) / 2) * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp00);
        _sb.append(")");
      }
      String[] _temp = StringManager.wenZi(_sb.toString(), StringManager.getNewLineW());
      for (i = 0; i < _temp.length; ++i) {
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[i];
        _cc.type = 1;
        _vector.addElement(_cc);
      }
      this.addColorInfo(_vector);
    }
    byte _minwater = this.getAttributeIndex((byte) 30, _po.bytsAttribute);
    i = this.getAttributeIndex((byte) 35, _po.bytsAttribute);
    if (_minwater != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Kháng Thủy：");
      _sb.append(_po.shtsAttributeInfo[_minwater]);
      _sb.append("-");
      _sb.append(_po.shtsAttributeInfo[i]);
      if (_byttype != 0 && _po.bytsAggrandizement[_byttype == 1 ? 2 : 4] >= 1) {
        int _temp00 = (_po.bytsAggrandizement[_byttype == 1 ? 2 : 4] * ((_po.shtsAttributeInfo[_minwater] + _po.shtsAttributeInfo[i]) / 2) * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp00);
        _sb.append(")");
      }
      String[] _temp = StringManager.wenZi(_sb.toString(), StringManager.getNewLineW());
      for (i = 0; i < _temp.length; ++i) {
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[i];
        _cc.type = 1;
        _vector.addElement(_cc);
      }
      this.addColorInfo(_vector);
    }
    byte _minsoil = this.getAttributeIndex((byte) 31, _po.bytsAttribute);
    i = this.getAttributeIndex((byte) 36, _po.bytsAttribute);
    if (_minsoil != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Kháng Thổ：");
      _sb.append(_po.shtsAttributeInfo[_minsoil]);
      _sb.append("-");
      _sb.append(_po.shtsAttributeInfo[i]);
      if (_byttype != 0 && _po.bytsAggrandizement[_byttype == 1 ? 2 : 4] >= 1) {
        int _temp00 = (_po.bytsAggrandizement[_byttype == 1 ? 2 : 4] * ((_po.shtsAttributeInfo[_minsoil] + _po.shtsAttributeInfo[_minsoil]) / 2) * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp00);
        _sb.append(")");
      }
      String[] _temp = StringManager.wenZi(_sb.toString(), StringManager.getNewLineW());
      for (i = 0; i < _temp.length; ++i) {
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[i];
        _cc.type = 1;
        _vector.addElement(_cc);
      }
      this.addColorInfo(_vector);
    }
    Vector _temp1 = this.getSoilFsts(_po.bytsAggrandizement, _po.bytsAttribute, _po.shtsAttributeInfo);
    if (_temp1 != null && !_temp1.isEmpty()) {
      for (i = 0; i < _temp1.size(); ++i) {
        _vector = new Vector(1, 1);
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = (String) _temp1.elementAt(i);
        _cc.type = 1;
        _vector.addElement(_cc);
        this.addColorInfo(_vector);
      }
    }
    i = this.getAttributeIndex((byte) 81, _po.bytsAttribute);
    if (i != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Bộ：");
      _sb.append(_po.shtsAttributeInfo[i]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    byte _suitInfo = this.getAttributeIndex((byte) 82, _po.bytsAttribute);
    if (_suitInfo != -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Mô tả: ");
      _sb.append(_po.shtsAttributeInfo[_suitInfo]);
      _cc = new ChatContent();
      _cc.fontColor = 969327;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    if (_po.intPaiMaiPrice == -1) {
      _vector = new Vector(1, 1);
      _sb = new StringBuffer();
      _sb.append("Giá bán ra: ");
      _sb.append(_po.intPrice);
      _sb.append(" sò");
      _cc = new ChatContent();
      _cc.fontColor = 16762434;
      _cc.character = _sb.toString();
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
    }
    if (_po.strExplain != null && !_po.strExplain.equals("")) {
      _vector = new Vector(1, 1);
      _cc = new ChatContent();
      _cc.fontColor = 16762434;
      _cc.character = "";
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
      _vector = new Vector(1, 1);
      String[] _temp = StringManager.wenZi(_po.strExplain, StringManager.getNewLineW());
      for (i = 0; i < _temp.length; ++i) {
        _cc = new ChatContent();
        _cc.fontColor = 16762434;
        _cc.character = _temp[i];
        _cc.type = 1;
        _vector.addElement(_cc);
      }
      this.addColorInfo(_vector);
    }
    this.setSuitAttribute(Param.getInstance().hPackage, _po, false);
  }

  private Vector getBaseAttribute(byte[] _bytsAggrandizement, byte[] _bytsAttribute, short[] _shtsAttributeInfo) {
    Vector _vector = new Vector(1, 1);
    byte _bln = 0;
    if (_bytsAggrandizement != null) {
      _bln = (byte)(_bytsAggrandizement.length > 4 ? 2 : (_bytsAggrandizement.length == 4 ? 1 : 0));
    }
    byte _place0 = (byte)(_bln == 2 ? 2 : 0);
    byte _place1 = (byte)(_bln == 2 ? 5 : (_bln == 1 ? 3 : 1));
    StringBuffer _sb = null;
    byte _stamina = this.getAttributeIndex((byte) 7, _bytsAttribute);
    if (_stamina != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_stamina]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_stamina] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Thể lực");
      _vector.addElement(_sb.toString());
    }
    byte _inte = this.getAttributeIndex((byte) 8, _bytsAttribute);
    if (_inte != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_inte]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_inte] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Trí lực");
      _vector.addElement(_sb.toString());
    }
    byte _strength = this.getAttributeIndex((byte) 9, _bytsAttribute);
    if (_strength != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_strength]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_strength] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Sức mạnh");
      _vector.addElement(_sb.toString());
    }
    byte _spirit = this.getAttributeIndex((byte) 10, _bytsAttribute);
    if (_spirit != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_spirit]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_spirit] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Tinh thần");
      _vector.addElement(_sb.toString());
    }
    byte _agility = this.getAttributeIndex((byte) 11, _bytsAttribute);
    if (_agility != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_agility]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_agility] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Nhanh nhẹn");
      _vector.addElement(_sb.toString());
    }
    byte _lucky = this.getAttributeIndex((byte) 12, _bytsAttribute);
    if (_lucky != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_lucky]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_lucky] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" May mắn");
      _vector.addElement(_sb.toString());
    }
    byte _hp = this.getAttributeIndex((byte) 13, _bytsAttribute);
    if (_hp != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_hp]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_hp] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" HP");
      _vector.addElement(_sb.toString());
    }
    byte _mp = this.getAttributeIndex((byte) 14, _bytsAttribute);
    if (_mp != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_mp]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_mp] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" MP");
      _vector.addElement(_sb.toString());
    }
    byte _phydeathlvl = this.getAttributeIndex((byte) 15, _bytsAttribute);
    if (_phydeathlvl != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_phydeathlvl]);
      if (_bln != 0 && _bytsAggrandizement[_place1] >= 1) {
        int _temp = (_bytsAggrandizement[_place1] * _shtsAttributeInfo[_phydeathlvl] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Cấp bạo kích vật lý");
      _vector.addElement(_sb.toString());
    }
    byte _magdeathlvl = this.getAttributeIndex((byte) 16, _bytsAttribute);
    if (_magdeathlvl != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_magdeathlvl]);
      if (_bln != 0 && _bytsAggrandizement[_place1] >= 1) {
        int _temp = (_bytsAggrandizement[_place1] * _shtsAttributeInfo[_magdeathlvl] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Cấp bạo kích ma pháp");
      _vector.addElement(_sb.toString());
    }
    byte _hitlvl = this.getAttributeIndex((byte) 17, _bytsAttribute);
    if (_hitlvl != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_hitlvl]);
      if (_bln != 0 && _bytsAggrandizement[_place1] >= 1) {
        int _temp = (_bytsAggrandizement[_place1] * _shtsAttributeInfo[_hitlvl] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Cấp hp");
      _vector.addElement(_sb.toString());
    }
    byte _ducklvl = this.getAttributeIndex((byte) 18, _bytsAttribute);
    if (_ducklvl != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_ducklvl]);
      if (_bln != 0 && _bytsAggrandizement[_place1] >= 1) {
        int _temp = (_bytsAggrandizement[_place1] * _shtsAttributeInfo[_ducklvl] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Cấp né tránh");
      _vector.addElement(_sb.toString());
    }
    return _vector;
  }

  private Vector getSoilFsts(byte[] _bytsAggrandizement, byte[] _bytsAttribute, short[] _shtsAttributeInfo) {
    byte _bln = 0;
    if (_bytsAggrandizement != null) {
      _bln = (byte)(_bytsAggrandizement.length > 4 ? 2 : (_bytsAggrandizement.length == 4 ? 1 : 0));
    }
    byte _place0 = (byte)(_bln == 2 ? 3 : (_bln == 1 ? 1 : 2));
    Vector _vector = new Vector(1, 1);
    StringBuffer _sb = null;
    byte _sanctityfsts = this.getAttributeIndex((byte) 20, _bytsAttribute);
    if (_sanctityfsts != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_sanctityfsts]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_sanctityfsts] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Kháng Thần Thánh");
      _vector.addElement(_sb.toString());
    }
    byte _umbrafsts = this.getAttributeIndex((byte) 21, _bytsAttribute);
    if (_umbrafsts != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_umbrafsts]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_umbrafsts] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Kháng Ám Ảnh");
      _vector.addElement(_sb.toString());
    }
    byte _firefsts = this.getAttributeIndex((byte) 22, _bytsAttribute);
    if (_firefsts != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_firefsts]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_firefsts] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Kháng Hỏa");
      _vector.addElement(_sb.toString());
    }
    byte _waterfsts = this.getAttributeIndex((byte) 23, _bytsAttribute);
    if (_waterfsts != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_waterfsts]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_waterfsts] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Kháng Thủy");
      _vector.addElement(_sb.toString());
    }
    byte _soilfsts = this.getAttributeIndex((byte) 24, _bytsAttribute);
    if (_soilfsts != -1) {
      _sb = new StringBuffer();
      _sb.append("+");
      _sb.append(_shtsAttributeInfo[_soilfsts]);
      if (_bln != 0 && _bytsAggrandizement[_place0] >= 1) {
        int _temp = (_bytsAggrandizement[_place0] * _shtsAttributeInfo[_soilfsts] * 10 + 50) / 100;
        _sb.append("(");
        _sb.append(_temp);
        _sb.append(")");
      }
      _sb.append(" Kháng Thổ");
      _vector.addElement(_sb.toString());
    }
    return _vector;
  }

  public byte getAttributeIndex(byte _index, byte[] _bytsAttribute) {
    byte _temp = -1;
    if (_bytsAttribute != null) {
      for (byte i = 0; i < _bytsAttribute.length; ++i) {
        if (_bytsAttribute[i] == _index) {
          _temp = i;
          break;
        }
      }
    }
    return _temp;
  }

  public short getAttributeValue(byte _index, byte[] _bytsAttribute, short[] _shtsAttributeInfo) {
    byte _temp = getInstance().getAttributeIndex(_index, _bytsAttribute);
    short _tempValue;
    if (_temp == -1) {
      _tempValue = 0;
    } else {
      _tempValue = _shtsAttributeInfo[_temp];
    }
    return _tempValue;
  }

  private String getEquipPlace(byte _index) {
    switch (_index) {
    case 0:
      return "Đầu";
    case 1:
      return "Ngực";
    case 2:
      return "Tay";
    case 3:
      return "Chân";
    case 4:
      return "Vũ khí";
    case 5:
      return "Vòng";
    case 6:
      return "Nhẫn";
    case 7:
      return "Đai";
    default:
      return "Không";
    }
  }

  private void initTime() {
    Date date = new Date();
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    this.bytHour = (byte) calendar.get(11);
    this.bytMin = (byte) calendar.get(12);
    this.bytSec = (byte) calendar.get(13);
    this.timeStrBuff();
  }

  private void timeStrBuff() {
    StringBuffer str = new StringBuffer();
    str.append(this.bytHour < 10 ? "0" + this.bytHour: "" + this.bytHour);
    str.append(" : ");
    str.append(this.bytMin < 10 ? "0" + this.bytMin: "" + this.bytMin);
    str.append(" : ");
    str.append(this.bytSec < 10 ? "0" + this.bytSec: "" + this.bytSec);
  }

  private void timeLogic(int _time) {
    this.shtOneSec = (short)(this.shtOneSec + _time);
    if (this.shtOneSec >= 1000) {
      this.shtOneSec = (short)(this.shtOneSec - 1000); ++this.bytSec;
      if (this.bytSec >= 60) {
        this.bytSec = (byte)(this.bytSec - 60); ++this.bytMin;
        if (this.bytMin >= 60) {
          this.bytMin = (byte)(this.bytMin - 60); ++this.bytHour;
          if (this.bytHour >= 24) {
            this.bytHour = (byte)(this.bytHour - 24);
          }
        }
      }
      if (Rms.bytShowMap == 2) {
        this.timeStrBuff();
      }
    }
  }

  private void setSuitAttribute(Hashtable _hs, PackageObject _po, boolean _type) {
    if (_po.strSuitName != null) {
      Vector _vector = null;
      ChatContent _cc = null;
      _vector = new Vector(1, 1);
      _cc = new ChatContent();
      _cc.fontColor = 16762434;
      _cc.character = "";
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
      _vector = new Vector(1, 1);
      _cc = new ChatContent();
      _cc.fontColor = _po.intColor;
      _cc.character = _po.strSuitName;
      _cc.type = 1;
      _vector.addElement(_cc);
      this.addColorInfo(_vector);
      byte _temp = 0;
      _vector = new Vector(1, 1);
      byte i;
      if (_type) {
        for (i = 0; i < 4; ++i) {
          if (_hs.containsKey(new Integer(i))) {
            String _name = ((PackageObject) _hs.get(new Integer(i))).strSuitName;
            if (_name != null && _name.equals(_po.strSuitName)) {
              _cc = new ChatContent();
              _cc.fontColor = 16762434;
              _cc.character = this.getEquipPlace(i);
              _cc.type = (byte)(i == 3 ? 1 : 0);
              _vector.addElement(_cc); ++_temp;
            } else {
              _cc = new ChatContent();
              _cc.fontColor = 16762434;
              _cc.character = this.getEquipPlace(i);
              _cc.type = (byte)(i == 3 ? 1 : 0);
              _vector.addElement(_cc);
            }
          } else {
            _cc = new ChatContent();
            _cc.fontColor = 16762434;
            _cc.character = this.getEquipPlace(i);
            _cc.type = (byte)(i == 3 ? 1 : 0);
            _vector.addElement(_cc);
          }
          if (i != 3) {
            _cc = new ChatContent();
            _cc.fontColor = 16762434;
            _cc.character = "/";
            _cc.type = 0;
            _vector.addElement(_cc);
          } else {
            this.addColorInfo(_vector);
          }
        }
      } else {
        for (i = 0; i < 4; ++i) {
          _cc = new ChatContent();
          _cc.fontColor = _po.byteEquipType == i ? 16762434 : 0;
          _cc.character = this.getEquipPlace(i);
          _cc.type = (byte)(i == 3 ? 1 : 0);
          _vector.addElement(_cc);
          if (i != 3) {
            _cc = new ChatContent();
            _cc.fontColor = 16762434;
            _cc.character = "/";
            _cc.type = 0;
            _vector.addElement(_cc);
          } else {
            this.addColorInfo(_vector);
          }
        }
      }
      String[] _info = StringManager.wenZi(_po.strSuitInfo, StringManager.getNewLineW());
      for (i = 0; i < _info.length; ++i) {
        _vector = new Vector(1, 1);
        _cc = new ChatContent();
        _cc.fontColor = _temp == 4 ? 4217288 : 16777215;
        _cc.character = _info[i];
        _cc.type = 1;
        _vector.addElement(_cc);
        this.addColorInfo(_vector);
      }
    }
  }

  public void setOnlineTime(long _ftime, long _otime, long _mtime) {
    this.lonFeeOnlineTime = _otime;
    this.lonFeeNowTime = System.currentTimeMillis();
    this.lonFeeMonsterTime = _mtime;
    int m = (int)(_ftime / 60000L);
    int h = m / 60;
    m %= 60;
    StringBuffer sb = new StringBuffer();
    if (h != 0) {
      sb.append(h);
      sb.append(" giờ");
    }
    sb.append(m);
    sb.append(" phút");
    this.strFeeOfflineTime = sb.toString();
  }

  public String getFeeTime(long _feetime) {
    if (_feetime <= 0L) {
      return null;
    } else {
      long _time = System.currentTimeMillis() - this.lonFeeNowTime;
      int m = (int)((_feetime - _time) / 60000L);
      int h = m / 60;
      m %= 60;
      StringBuffer sb = new StringBuffer();
      if (h != 0) {
        sb.append(h);
        sb.append("giờ");
      }
      sb.append(m);
      sb.append(" phút");
      return sb.toString();
    }
  }

  public void initShortcutKeys(int[][] _tempKey, short[] _tempicon, String[] _tempName) {
    Param.getInstance().intShortcutKeys = new int[26][6];
    Param.getInstance().imgShortcutKeys = new Image[26];
    Param.getInstance().strShortcutKeys = new String[26];
    Param.getInstance().shtShortcutKeysId = new short[26];
    boolean _checkSkillKey = false;
    for (byte i = 0; i < 26; ++i) {
      if (_tempKey[i][4] == 2) {
        if (Param.getInstance().vSkillList != null) {
          _checkSkillKey = true;
        } else {
          _tempKey[i][4] = 0;
        }
      } else if (_tempKey[i][4] == 3) {
        Param.getInstance().shtShortcutKeysId[i] = _tempicon[i];
        Param.getInstance().imgShortcutKeys[i] = ImageManager.CreateImage(String.valueOf(_tempicon[i]), GameControl.STRING_IMAGE_PROP());
        Param.getInstance().strShortcutKeys[i] = _tempName[i];
      }
      for (byte l = 0; l < _tempKey[i].length; ++l) {
        Param.getInstance().intShortcutKeys[i][l] = _tempKey[i][l];
      }
    }
    if (_checkSkillKey) {
      this.updateSkillShortcutKeys();
    }
    this.updateSystemShortcutKeys();
  }

  public void updateSkillShortcutKeys() {
    SkillObject _so;
    if (Param.getInstance().vSkillList != null) {
      for (int l = 0; l < Param.getInstance().vSkillList.size(); ++l) {
        _so = (SkillObject) Param.getInstance().vSkillList.elementAt(l);
        _so.bytKey = -1;
      }
    }
    label33: for (byte i = 0; i < 26; ++i) {
      if (Param.getInstance().intShortcutKeys[i][4] == 2) {
        for (int l = 0; l < Param.getInstance().vSkillList.size(); ++l) {
          _so = (SkillObject) Param.getInstance().vSkillList.elementAt(l);
          if (_so.intId == Param.getInstance().intShortcutKeys[i][0]) {
            Param.getInstance().intShortcutKeys[i][3] = l;
            Param.getInstance().intShortcutKeys[i][4] = 2;
            Param.getInstance().intShortcutKeys[i][1] = 0;
            Param.getInstance().intShortcutKeys[i][2] = 0;
            Param.getInstance().imgShortcutKeys[i] = ImageManager.CreateImage(String.valueOf(_so.shtIcon), GameControl.STRING_IMAGE_PROP());
            Param.getInstance().shtShortcutKeysId[i] = _so.shtIcon;
            Param.getInstance().strShortcutKeys[i] = _so.strName;
            _so.bytKey = i;
            continue label33;
          }
        }
        this.setCleanShortcutKeys(i);
      }
    }
  }

  public void updateSystemShortcutKeys() {
    for (byte i = 0; i < 26; ++i) {
      if (Param.getInstance().intShortcutKeys[i][4] == 1) {
        Param.getInstance().shtShortcutKeysId[i] = this.PicID((byte) Param.getInstance().intShortcutKeys[i][0]);
        Param.getInstance().imgShortcutKeys[i] = ImageManager.CreateImage(String.valueOf(this.PicID((byte) Param.getInstance().intShortcutKeys[i][0])), GameControl.STRING_IMAGE_SYS());
        Param.getInstance().strShortcutKeys[i] = this.getSystemKeyName((byte) Param.getInstance().intShortcutKeys[i][0]);
      }
    }
  }

  public void setCleanShortcutKeys(byte _num) {
    if (Param.getInstance().intShortcutKeys[_num][4] == 2) {
      int _index = Param.getInstance().intShortcutKeys[_num][3];
      if (_index < Param.getInstance().vSkillList.size()) {
        int _id = Param.getInstance().intShortcutKeys[_num][0];
        if (_id == ((SkillObject) Param.getInstance().vSkillList.elementAt(_index)).intId) { ((SkillObject) Param.getInstance().vSkillList.elementAt(_index)).bytKey = -1;
        }
      }
    } else if (Param.getInstance().intShortcutKeys[_num][4] == 3 && (this.checkMeMenuUi(36) || this.checkMeMenuUi(38) || this.checkMeMenuUi(39))) {
      Enumeration e = Param.getInstance().hPackage.elements();
      while (e.hasMoreElements()) {
        PackageObject _po = (PackageObject) e.nextElement();
        if (_po.bytKey == _num) {
          _po.bytKey = -1;
        }
      }
    }
    Param.getInstance().intShortcutKeys[_num][4] = 0;
    Param.getInstance().intShortcutKeys[_num][0] = 0;
    Param.getInstance().intShortcutKeys[_num][1] = 0;
    Param.getInstance().intShortcutKeys[_num][2] = 0;
    Param.getInstance().intShortcutKeys[_num][3] = 0;
    Param.getInstance().imgShortcutKeys[_num] = null;
    Param.getInstance().shtShortcutKeysId[_num] = 0;
    Param.getInstance().strShortcutKeys[_num] = null;
  }

  public void setGoodsShortcutKeys(byte _num, int _id, int _cd, int _maxcd, int _cdtype, short _icon, String _name, byte _tempNum) {
    if (_tempNum != -1) {
      this.setCleanShortcutKeys(_tempNum);
    }
    if (Param.getInstance().intShortcutKeys[_num][4] == 2 || Param.getInstance().intShortcutKeys[_num][4] == 3 && (this.checkMeMenuUi(36) || this.checkMeMenuUi(38) || this.checkMeMenuUi(39))) {
      this.setCleanShortcutKeys(_num);
    }
    Param.getInstance().intShortcutKeys[_num][0] = _id;
    Param.getInstance().intShortcutKeys[_num][1] = _cd;
    Param.getInstance().intShortcutKeys[_num][2] = _maxcd;
    Param.getInstance().intShortcutKeys[_num][3] = _cdtype;
    if (_icon != -1) {
      Param.getInstance().shtShortcutKeysId[_num] = _icon;
      Param.getInstance().imgShortcutKeys[_num] = ImageManager.CreateImage(String.valueOf(_icon), GameControl.STRING_IMAGE_PROP());
    }
    Param.getInstance().strShortcutKeys[_num] = _name;
    Param.getInstance().intShortcutKeys[_num][4] = 3;
  }

  public void updateGoodsShortcutKeys(byte _num, int _cd, int _maxcd, int _cdtype) {
    if (Param.getInstance().intShortcutKeys[_num][4] == 3) {
      Param.getInstance().intShortcutKeys[_num][1] = _cd;
      Param.getInstance().intShortcutKeys[_num][2] = _maxcd;
      Param.getInstance().intShortcutKeys[_num][3] = _cdtype;
    }
  }

  public void setSkillShortcutKeys(byte _num, int _id, short _icon, String _name, int _vindex, byte _tempNum) {
    if (_tempNum != -1) {
      this.setCleanShortcutKeys(_tempNum);
    }
    this.setCleanShortcutKeys(_num);
    Param.getInstance().intShortcutKeys[_num][0] = _id;
    Param.getInstance().intShortcutKeys[_num][1] = 0;
    Param.getInstance().intShortcutKeys[_num][2] = 0;
    if (_vindex != -1) {
      Param.getInstance().intShortcutKeys[_num][3] = _vindex;
    }
    Param.getInstance().shtShortcutKeysId[_num] = _icon;
    Param.getInstance().imgShortcutKeys[_num] = ImageManager.CreateImage(String.valueOf(_icon), GameControl.STRING_IMAGE_PROP());
    Param.getInstance().strShortcutKeys[_num] = _name;
    Param.getInstance().intShortcutKeys[_num][4] = 2;
  }

  public void setSystemShortcutKeys(byte _num, byte _function) {
    for (byte i = 0; i < 26; ++i) {
      if (Param.getInstance().intShortcutKeys[i][4] == 1 && Param.getInstance().intShortcutKeys[i][0] == _function) {
        this.setCleanShortcutKeys(i);
        break;
      }
    }
    this.setCleanShortcutKeys(_num);
    Param.getInstance().intShortcutKeys[_num][0] = _function;
    Param.getInstance().intShortcutKeys[_num][1] = 0;
    Param.getInstance().intShortcutKeys[_num][2] = 0;
    Param.getInstance().intShortcutKeys[_num][3] = 0;
    Param.getInstance().shtShortcutKeysId[_num] = (byte) Param.getInstance().intShortcutKeys[_num][0];
    Param.getInstance().imgShortcutKeys[_num] = ImageManager.CreateImage(String.valueOf(this.PicID((byte) Param.getInstance().intShortcutKeys[_num][0])), GameControl.STRING_IMAGE_SYS());
    Param.getInstance().strShortcutKeys[_num] = this.getSystemKeyName(_function);
    Param.getInstance().intShortcutKeys[_num][4] = 1;
  }

  public void setMoveShortcutKeys(byte[] _key) {
    for (byte i = 0; i < 4; ++i) {
      if (DCanvas.getInstance().intMoveKey[i] != DCanvas.getInstance().getIntShortcutKey(_key[i])) {
        for (i = 0; i < 4; ++i) {
          for (byte k = 0; k < 13; ++k) {
            if (Param.getInstance().intShortcutKeys[k][4] == 1 && Param.getInstance().intShortcutKeys[k][0] == 1 + i) {
              this.setCleanShortcutKeys(k);
              break;
            }
          }
          this.setCleanShortcutKeys(_key[i]);
          this.setCleanShortcutKeys((byte)(_key[i] + 13));
          this.setSystemShortcutKeys(_key[i], (byte)(1 + i));
          DCanvas.getInstance().intMoveKey[i] = DCanvas.getInstance().getIntShortcutKey(_key[i]);
        }
        DCanvas.getInstance().updateMoveKey();
        NetSend.getInstance().sendMoveShortcutKeys(_key);
        return;
      }
    }
  }

  public String getStringShortcutKey(byte _key, boolean _bln) {
    String _temp = "";
    byte _byt = (byte)(_key % 13);
    switch (_byt) {
    case - 1 : return "Trống";
    case 9:
      _temp = "Trên" + _temp;
      break;
    case 10:
      _temp = "Trái" + _temp;
      break;
    case 11:
      _temp = "Phải" + _temp;
      break;
    case 12:
      _temp = "Dưới" + _temp;
      break;
    default:
      _temp = _byt + 1 + _temp;
    }
    return _temp;
  }

  public String getTeamRemark(TeamObject _to) {
    String _remark = "";
    if (_to.bytTeamId != 0) {
      _remark = _to.bytTeamId + "Đội";
    }
    return _remark;
  }

  public void setNextMenu(byte _state, String _title) {
    GameControl.getInstance().delUIbase(4);
    GameControl.getInstance().CreateState((byte) 3);
    MenuUI.getInstance().clearMove();
    MenuUI.getInstance().setState(_state, _title);
  }

  public String getSystemKeyName(byte _type) {
    MenuUI.getInstance().strsFunction = Pram.SystemKeyName;
    for (int i = 0; i < Pram.SystemKeyID.length; ++i) {
      if (Pram.SystemKeyID[i] == _type) {
        return Pram.SystemKeyName[i];
      }
    }
    return MenuUI.getInstance().strsFunction[_type];
  }

  private byte PicID(byte _id) {
    for (int i = 0; i < Pram.SystemKeyID.length; ++i) {
      if (Pram.SystemKeyID[i] == _id) {
        return Pram.KEYFUNCTION_PNG_ID[i];
      }
    }
    return _id;
  }

  public void setOldState(byte _state, byte _move, byte _roll, byte _type) {
    byte bytOldMove = (byte)(_move + _roll);
    byte[] _optionplace = new byte[] {
      _state,
      _move,
      _roll,
      _type
    };
    if (Param.getInstance().vOptionPlace == null) {
      Param.getInstance().vOptionPlace = new Vector(1, 1);
    }
    Param.getInstance().vOptionPlace.addElement(_optionplace);
  }

  public void switchToShopMenu(byte _MenuState, byte _move, byte _roll, byte _type, byte _key) {
    if (Param.getInstance().hMallPackage != null) {
      getInstance().setNextMenu((byte) - 11, Pram.STRING_SHOP_OPTION[0]);
      MenuUI.getInstance().setInfoContent((Hashtable) Param.getInstance().hMallPackage.get(new Integer(0)), Param.getInstance().personalPackage.getCellBoxIndex());
      MenuUI.getInstance().setButton(1, 100, 2);
    } else {
      DCanvas.getInstance().addInformation("Không có vật phẩm bán");
    }
    bytNextChargeOldMenu = new byte[5];
    bytNextChargeOldMenu[0] = _MenuState;
    bytNextChargeOldMenu[1] = _move;
    bytNextChargeOldMenu[2] = _roll;
    bytNextChargeOldMenu[3] = _type;
    bytNextChargeOldMenu[4] = _key;
    blnNextChargeMenu = true;
  }

  public void rebackToMenu() {
    if (bytNextChargeOldMenu != null) {
      byte _MenuState = bytNextChargeOldMenu[0];
      byte _move = bytNextChargeOldMenu[1];
      byte _roll = bytNextChargeOldMenu[2];
      byte _type = bytNextChargeOldMenu[3];
      byte _key = bytNextChargeOldMenu[4];
      if (_MenuState == 4) {
        GameControl.getInstance().delUIbase(3);
        GameControl.getInstance().CreateState((byte) 4);
        SystemMenuUI.getInstance().setState((byte) 0);
        Param.getInstance().vOptionPlace = null;
      } else if (_MenuState == 7) {
        GameControl.getInstance().delUIbase(3);
        getInstance().setDialog(_move);
      } else if (_MenuState == 2) {
        GameControl.getInstance().delUIbase(3);
      }
    }
    bytNextChargeOldMenu = null;
    blnNextChargeMenu = false;
  }

  private void clearAllTarget() {
    if (this.blnUpdateAutoSelect) {
      this.clearAllTarget(targetRole);
    }
    if (this.blnUpdateManuSelectAll || this.blnUpdateManuSelectFriends) {
      this.clearAllTarget(targetManuRole);
    }
  }

  private void clearAllTarget(Vector vecTarget) {
    if (vecTarget != null) {
      vecTarget.removeAllElements();
    }
  }

  private void checkTargetRange(ORole role) {
    if (this.blnUpdateAutoSelect) {
      this.checkTargetRange(targetRole, role, true);
    }
    if (this.blnUpdateManuSelectAll || this.blnUpdateManuSelectFriends) {
      this.checkTargetRange(targetManuRole, role, false);
    }
  }

  private void checkTargetRange(Vector vecTarget, ORole role, boolean isMeView) {
    byte roleType = role.bytType;
    if (role.intUserId != ORPMe.ME.intUserId && (roleType == 1 || roleType == 3 || roleType == 2 || roleType == 4 || roleType == 5)) {
      GameUI.targetObj roleObj = new GameUI.targetObj();
      roleObj.distance = this.getRoleDistance(role);
      roleObj.targetID = role.intUserId;
      roleObj.targetType = role.bytType;
      roleObj.targetName = role.strNickName;
      roleObj.targetTileX = role.bytTileX;
      roleObj.targetTileY = role.bytTileY;
      roleObj.isInsideView = false;
      roleObj.blnSameCountry = role.blnCountry;
      roleObj.blnAttack = role.blnIsAttack;
      roleObj.priority = this.getTargetPriority(roleObj);
      role.getClass();
      role.getClass();
      boolean isInView = this.checkRoleInView(roleObj, isMeView);
      if (isInView) {
        int vecSize = vecTarget.size();
        if (vecSize == 0) {
          vecTarget.addElement(roleObj);
        } else {
          for (int index = 0; index < vecSize; ++index) {
            GameUI.targetObj Obj = (GameUI.targetObj) vecTarget.elementAt(index);
            if (roleObj.priority > Obj.priority || roleObj.priority == Obj.priority && roleObj.distance < Obj.distance) {
              vecTarget.insertElementAt(roleObj, index);
              break;
            }
            if (index == vecSize - 1) {
              vecTarget.addElement(roleObj);
              break;
            }
          }
        }
      }
    }
  }

  public int setSelectTarget(Vector vecTarget, int fromTargetIndex, int minPriority, int maxPriority, boolean isUsePriority) {
    int vecSize = vecTarget.size();
    int isSelectedIndex;
    if (vecSize == 0) {
      if (Param.getInstance().intSelectId >= 0) {
        ORPMe.ME.delSelsectRole();
      }
      isSelectedIndex = -1;
    } else {
      int selIndex = -1;
      int selMinDistance = 49;
      if (fromTargetIndex >= vecSize) {
        fromTargetIndex = 0;
      }
      if (isUsePriority) {
        boolean canFind = false;
        int index = 0;
        while (true) {
          if (index >= vecSize) {
            if (!canFind) {
              fromTargetIndex = 0;
            }
            break;
          }
          GameUI.targetObj Obj = (GameUI.targetObj) vecTarget.elementAt(index);
          if (index >= fromTargetIndex && Obj.priority >= minPriority && maxPriority == -1 || maxPriority > -1 && Obj.priority <= maxPriority) {
            canFind = true;
          }++index;
        }
      }
      for (int index = 0; index < vecSize; ++index) {
        GameUI.targetObj Obj = (GameUI.targetObj) vecTarget.elementAt(index);
        if (index >= fromTargetIndex && Obj.priority >= minPriority) {
          int priority = Obj.priority;
          int distance = Obj.distance;
          if (isUsePriority) {
            if (priority >= minPriority && maxPriority == -1 || maxPriority > -1 && priority <= maxPriority) {
              selIndex = index;
              break;
            }
          } else if (distance < selMinDistance) {
            selIndex = index;
            selMinDistance = distance;
          }
        }
      }
      isSelectedIndex = selIndex;
      if (selIndex != -1) {
        GameUI.targetObj Obj = (GameUI.targetObj) vecTarget.elementAt(selIndex);
        if (Obj != null) {
          byte targetType = Obj.targetType;
          int targetId = Obj.targetID;
          ORole atc = null;
          if (targetType == 2 && Param.getInstance().htRolePlayer != null) {
            atc = (ORPlayer) Param.getInstance().htRolePlayer.get(new Integer(targetId));
            ORPMe.ME.setSelectRole((ORole) atc);
          } else if (targetType == 3 && Param.getInstance().htRoleMonster != null) {
            atc = (ORMonster) Param.getInstance().htRoleMonster.get(new Integer(targetId));
            ORPMe.ME.setSelectRole((ORole) atc);
          } else if (targetType == 1 && Param.getInstance().htRoleNPC != null) {
            atc = (ONpc) Param.getInstance().htRoleNPC.get(new Integer(targetId));
            ORPMe.ME.setSelectRole((ONpc) atc);
          } else if (targetType == 4 && Param.getInstance().htBox != null) {
            atc = (Box) Param.getInstance().htBox.get(new Integer(targetId));
            ORPMe.ME.setSelectBox((Box) atc);
          } else if (targetType == 5 && Param.getInstance().htTask != null) {
            atc = (Task) Param.getInstance().htTask.get(new Integer(targetId));
            ORPMe.ME.setSelectTask((Task) atc);
          }
        }
      }
    }
    return isSelectedIndex;
  }

  private int getRoleDistance(ORole role) {
    int distance = (int)(Common.pow(role.bytTileX - ORPMe.ME.bytTileX, 2) + Common.pow(role.bytTileY - ORPMe.ME.bytTileY, 2));
    return distance;
  }

  private byte getTargetPriority(GameUI.targetObj roleObj) {
    byte priority = -1;
    byte roleType = roleObj.targetType;
    if (roleType == 3) {
      priority = 3;
    }
    if (roleType == 2) {
      if (roleObj.blnSameCountry) {
        priority = 1;
      } else {
        priority = 3;
      }
    }
    if (roleType == 1) {
      priority = 2;
    }
    if (roleType == 4 || roleType == 5) {
      priority = 0;
    }
    return priority;
  }

  private boolean checkRoleInView(GameUI.targetObj Obj, boolean isMeView) {
    return this.checkPosInView(Obj.targetTileX, Obj.targetTileY, isMeView);
  }

  public boolean checkPosInView(byte targetTileX, byte targetTileY, boolean isMeView) {
    int viewW = 7;
    int viewH = 7;
    if (!isMeView) {
      viewW = 14;
      viewH = 14;
    }
    boolean isInterrupt = Common.judgeIsInterrupt(this.getMeView(viewW, viewH, isMeView), targetTileX, 1, targetTileY, 1, 0);
    return isInterrupt;
  }

  private int[] getMeView(int viewW, int viewH, boolean blnMeView) {
    int[] viewRect = new int[4];
    byte meTileX = ORPMe.ME.bytTileX;
    byte meTileY = ORPMe.ME.bytTileY;
    if (ORPMe.ME.bytDirection == 1) {
      if (blnMeView) {
        viewRect[0] = meTileX - viewW / 2;
        viewRect[1] = meTileY - viewH;
      } else {
        viewRect[0] = meTileX - viewW / 2;
        viewRect[1] = meTileY - viewH / 2;
      }
      viewRect[2] = viewRect[0] + viewW;
      viewRect[3] = viewRect[1] + viewH;
    } else if (ORPMe.ME.bytDirection == 2) {
      if (blnMeView) {
        viewRect[0] = meTileX - viewW / 2;
        viewRect[1] = meTileY;
      } else {
        viewRect[0] = meTileX - viewW / 2;
        viewRect[1] = meTileY - viewH / 2;
      }
      viewRect[2] = viewRect[0] + viewW;
      viewRect[3] = viewRect[1] + viewH;
    } else if (ORPMe.ME.bytDirection == 3) {
      if (blnMeView) {
        viewRect[0] = meTileX - viewH;
        viewRect[1] = meTileY - viewW / 2;
      } else {
        viewRect[0] = meTileX - viewH / 2;
        viewRect[1] = meTileY - viewW / 2;
      }
      viewRect[2] = viewRect[0] + viewH;
      viewRect[3] = viewRect[1] + viewW;
    } else if (ORPMe.ME.bytDirection == 4) {
      if (blnMeView) {
        viewRect[0] = meTileX;
        viewRect[1] = meTileY - viewH / 2;
      } else {
        viewRect[0] = meTileX - viewW / 2;
        viewRect[1] = meTileY - viewH / 2;
      }
      viewRect[2] = viewRect[0] + viewH;
      viewRect[3] = viewRect[1] + viewW;
    }
    viewRect[0] = Math.max(viewRect[0], Param.getInstance().CAMERAX / 16);
    viewRect[1] = Math.max(viewRect[1], Param.getInstance().CAMERAY / 16);
    viewRect[2] = Math.min(viewRect[2], (Param.getInstance().CAMERAX + Map.getInstance().shtMapImgWidth) / 16);
    viewRect[3] = Math.min(viewRect[3], (Param.getInstance().CAMERAY + Map.getInstance().shtMapImgHeight) / 16);
    if (!blnMeView) {
      viewRect[0] = Param.getInstance().CAMERAX / 16;
      viewRect[1] = Param.getInstance().CAMERAY / 16;
      viewRect[2] = (Param.getInstance().CAMERAX + Map.getInstance().shtMapImgWidth) / 16;
      viewRect[3] = (Param.getInstance().CAMERAY + Map.getInstance().shtMapImgHeight) / 16;
    }
    viewRect[2] -= viewRect[0];
    viewRect[3] -= viewRect[1];
    return viewRect;
  }

  public void printTargetINfo(Vector vecTarget, boolean isMeView) {
    if (Macro.BLN_TARGET_SELECT_DEBUG) {
      DebugFrame.getInstance().logIn("..............TargetInfo....................");
      String debugInfoTitle = "Content:" + (isMeView ? "View": "Manu");
      DebugFrame.getInstance().logIn(debugInfoTitle);
      int vecSize = vecTarget.size();
      for (int index = 0; index < vecSize; ++index) {
        GameUI.targetObj roleObj = (GameUI.targetObj) vecTarget.elementAt(index);
        DebugFrame.getInstance().logIn("Index" + index + "/" + roleObj.targetName + "/" + roleObj.targetID);
        DebugFrame.getInstance().logIn("Distance: " + roleObj.distance);
        DebugFrame.getInstance().logIn("Priority: " + roleObj.priority);
      }
    }
  }

  class targetObj {

    public int targetID;
    public byte targetType;
    public String targetName;
    public boolean blnSameCountry;
    public boolean blnAttack;
    public byte targetTileX;
    public byte targetTileY;
    public int distance;
    public boolean isInsideView;
    public byte priority;
  }
}