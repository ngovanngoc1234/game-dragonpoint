package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.Common;
import common.DrawBase;
import common.GridTable;
import common.IDefines;
import common.IResConfig;
import common.LayoutStyle;
import common.ScrollText;
import game.CMidlet;
import java.util.Enumeration;
import java.util.Hashtable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.ImageManager;
import means.QSprite;
import means.Rms;
import means.StringManager;
import means.Wap;
import model.ORPlayer;
import model.ORole;
import model.ResPoolFactory;
import network.NetParse;
import network.NetSend;

public class LandUI implements UIbase {

  private boolean blnIsThis = false;
  private int landUiCounter;
  public final byte BYTE_BUTTON_NONE = -1;
  public final byte BYTE_BUTTON_OK = 0;
  public final byte BYTE_BUTTON_BACK = 1;
  public final byte BYTE_BUTTON_FOUND = 2;
  public final byte BYTE_BUTTON_DEL = 3;
  public final byte BYTE_BUTTON_EXIT = 4;
  public final byte BYTE_BUTTON_JIXU = 5;
  public final byte BYTE_BUTTON_LOAD = 6;
  public final byte BYTE_BUTTON_OPEN = 7;
  public final byte BYTE_BUTTON_CLOSE = 8;
  public static final byte LAND_LOGO = 0;
  public static final byte LAND_SPLASH = 1;
  public static final byte LAND_MAIN_MENU = 2;
  public static final byte LAND_SERVER = 3;
  public static final byte LAND_HAND_LAND = 4;
  public static final byte LAND_POINTS_SAREA = 5;
  public static final byte LAND_HELP = 6;
  public static final byte LAND_EXIT = 7;
  public static final byte LAND_MORE_GAME = 8;
  public static final byte LAND_REGISTER = 9;
  public static final byte LAND_SELECT_ROLE = 10;
  public static final byte LAND_FOUND_ROLE = 11;
  public static final byte LAND_ALTER_PASSWORD = 12;
  public static final byte LAND_ABOUT = 13;
  public static final byte LAND_FLASH = 14;
  public static final byte LAND_CHOOSE_EDITION = 15;
  public final byte TWO_KEY_NONE = -1;
  public final byte TWO_KEY_BACK = 3;
  private final String STRING_WORD_ISDEL = "Có chắc chắn xóa nhân vật: ";
  private final String STRING_WORD_DEL = "Đang xóa…";
  private final String STRING_WORD_ENROL = "Đang đăng ký";
  private final String STRING_WORD_LAND = "Đang đăng nhập";
  private final String STRING_WORD_SERVER_LAND = "Đang đăng nhập hệ thống";
  public final String STRING_WORD_FOUND_ROLE = "Đang tạo nhân vật";
  public final String STRING_WORD_NONE_ROLE_NAME = "Vui lòng nhập tên";
  private final String STRING_WORD_IN_GAME = "Đang vào trò chơi";
  public static final String STRING_NEW_ROLE_DEFAULT = "Đang tải dữ liệu nhân vật";
  private final String STRING_WORD_STAR = "Phím * xóa";
  private final String STRING_WORD_SERVER_CLOSE = "Sever này hiện đang đóng";
  private final String LAND_UI_HELP_STR = "Hướng dẫn thao tác:[Phím trái] [Phím giữa] Đồng ý, công kích, nhặt vật phẩm, khóa NPC hoặc những chức năng khác [Phím phải] Bảng, hủy & trở lại [Phím điều hướng] điều khiển hướng di chuyển của nhân vật; [1-8] tương ứng các phím tắt kỹ năng, [9] đổi phím tắt; [0] chức năng chat; [#] thay đổi toàn bộ mục tiêu; [*] đổi mục tiêu bạn;năng chat; [#] thay đổi toàn bộ mục tiêu; [*] đổi mục tiêu bạn";
  private final String LAND_UI_ABOUT_STR = "Game by Rubi\nFanpage: Long Tinh Truyền Thuyết";
  private final String STRING_CUE_LONGSHAN = "Truyền Nhân Rồng cũng là hậu duệ của Long Tộc vừa lương thiện nhưng cũng có phần hiếu thắng, thời thượng cổ họ từng liên thủ với Thần Tộc đánh bại Ma Tộc, sau đó nhờ trí tuệ vượt trội đã sinh sống phát triển trên Thần Long Đại Lục, trở thành chủ nhân của nơi này.";
  private final String STRING_CUE_HEMUDU = "Hậu duệ của Ma Tộc, từ khi sinh ra đã khắc cốt ghi tâm mối thù hận giữa Nhân Tộc và Ma Tộc. Họ có khả năng thích nghi hoàn cảnh cực tốt, năng lực sinh tồn mãnh liệt và luôn tâm niệm ý chí phục";
  private String OCCUPATION;
  private String OCCUPATIONTwo;
  private String STRING_CUE_LONGKUANG;
  private String STRING_CUE_HIENGIA;
  private static final int LAND_INPUT_MIN_LENGTH = 3;
  private static final int LAND_INPUT_MAX_LENGTH = 16;
  private String STRING_CUE_YONGAN;
  private String STRING_CUE_LONGSHI;
  private String STRING_CUE_TIANYING;
  private final byte LAND_ACCOUNTS = 11;
  private final byte LAND_PASSWORD = 11;
  private final byte SCOPE = 6;
  public boolean blnIsIn;
  public byte landState = -1;
  private byte bytMaxH;
  public short shtLandMove;
  public short shtLandRoll;
  private String[] strLandString;
  private final LoginSkin skin = new LoginSkin();
  private static final String[] REG_HINT = { "Điền tài khoản và mật khẩu mới", "Mỗi ô dài từ 6 đến 11 ký tự", "Nhấn Xác nhận để đăng ký" };
  private Image imgNumber;
  private Image imgButton;
  private boolean blnIsLogic;
  public byte[] bytDialogData;
  public String strLandAccounts = "";
  public boolean blnIsSaveLandInfo;
  public boolean AutoLogin;
  public String strLandPassword = "";
  private String strOldLandPassword = "";
  private byte[] bytButtonType;
  public Hashtable hPlayerList;
  public TwoDialogUI twodialog;
  private byte bytAcrossType;
  private int[] intsRockPlace;
  private short shtRoleWordY;
  public byte bytReelMove;
  private byte bytCountryIndex;
  private byte bytSexIndex;
  private byte bytOccupation;
  public String strName = "";
  private short shtRoleFoundWordH;
  private int intTimer;
  public byte bytWordMaxH;
  public short shtMenuMoveLength;
  public static LandUI land = null;
  private Image logoImg;
  private Image channelLogo;
  private long LogoTime;
  private long LogoTimeStart;
  private String[] Prompt;
  private QSprite anykey;
  private String anykey_resource = "pressanykey";
  private QSprite[] background;
  private QSprite[] arrows;
  private QSprite bird;
  private QSprite[] font;
  private QSprite logo;
  private int Menuindex;
  private int SpeedG = 15;
  private int Move_RightMan_X;
  private int Move_LeftMan_X;
  private byte menuItemIndex_row;
  private byte menuItemIndex_list;
  private final byte MENU_ITEM_RAPIDLAND = 0;
  private final byte MENU_ITEM_HANDLAND = 1;
  private final byte MENU_ITEM_REGISTER = 2;
  private final byte MENU_ITEM_POINTS_SAREA = 3;
  private final byte MENU_ITEM_ABOUT = 4;
  private final byte MENU_ITEM_HELP = 5;
  private final byte MENU_ITEM_MORE_GAME = 6;
  private final byte MENU_ITEM_EXIT = 7;
  private final byte MENU_ITEM_NUM = 3;
  private final byte[][] MENU_ITEM_INDEX_STATE = new byte[][] {
    {
      0,
      1
    }, {
      2,
      3
    }, {
      4,
      5
    }, {
      6,
      7
    }
  };
  private int[] default_font_left;
  private int[] default_font_right;
  private int[] flash_array;
  private int[] left_array;
  private int[] right_array;
  private byte img_fontw = 14;
  private byte img_fonth = 20;
  private int begin_fonty;
  private int begin_fontLeftx;
  private int begin_fontRightx;
  private QSprite account;
  private String account_resource = "accounts";
  private int account_frame_width;
  private int account_frame_height;
  private int font_Y;
  private int sign_X;
  private short up_frame_X;
  private short up_frame_W;
  private short up_frame_H;
  private short down_frame_Y;
  private short down_frame_H;
  private GridTable choose_frame_tab;
  private short[] font_array;
  private short choose_frame_index_X;
  private short choose_frame_index_Y;
  private short choose_frame_index_W;
  private short choose_frame_index_H;
  private short choose_space;
  private short[] choose_index;
  private int input_text_X;
  private int input_account_text_Y;
  private int input_password_text_Y;
  private int cursor_X;
  private short _tempaccountx;
  private short _tempaccounty;
  private short _temppasswordx;
  private short _temppasswordy;
  private short _tempw;
  private short _tempH;
  private Image sign;
  Image imgLand1;
  Image imgLand2;
  private short[] createrole_rowpercent;
  private QSprite char_script;
  private short[] char_index;
  private String font_resource = "char_script";
  private short[] font_index;
  private int role_framex;
  private short role_framey;
  private short role_framew;
  private short role_frameh;
  private boolean Ifkey;
  private int _textY;
  private int _textH;
  private int _tectW;
  private QSprite[] triangle;
  private String triangle_resource = "littlearrow";
  private short triangle_widht = 9;
  private short triangle_height = 15;
  private short gridtable_width;
  private short gridtable_height;
  private short[] gridtable_array;
  private boolean SavsChoose;
  public static ORPlayer orplayerCreat = null;
  private GridTable gridtable = null;
  private ScrollText scrolltext;
  private short[] ServiseLiset_Percent;
  private short ServiseLisetLength;
  private int ServiseStateFontColour;
  private short listHeight;
  public boolean chooseServise;
  public boolean chooseRole;
  public boolean chooseMainMenu;
  private Peffect could;
  private Peffect star;
  private boolean peffect;
  boolean stop;
  public String twodialogStr;
  boolean blnFisrt = true;
  boolean blnSecond = false;
  private int intKeyCode;
  private byte bytChooseIndex;
  private boolean blnIsWord;
  private int intTalkingTime = 1000;
  private String strTempInputString = "";
  private String strInputString = "";
  private final int TEXT_COLOR = IDefines.GLOBAL_UI_MAIN_OUT_COLOUR;
  private boolean blnRockFlash;
  private short shtRockFlashY;
  private short shtCloudFlashY;
  private byte bytRockFlashType;
  GridTable gridTable_row8_col1_Table;
  GridTable gridTable_row2_col1_Table;
  GridTable gridTable_row3_col1_Table;
  GridTable gridTable_row2;
  GridTable role_p_value_Table;
  GridTable roleListTable;
  GridTable gridTable;

  public static LandUI getInstance() {
    return land;
  }

  public LandUI() {
    land = this;
  }

  public void clean() {
    land = null;
  }

  public void isThis(boolean _type) {
    this.blnIsThis = _type;
  }

  public void init() {
    this.blnIsIn = false;
    this.bytButtonType = new byte[3];
    this.imgButton = ImageManager.CreateImage("softkey", "loading");
    this.setButton((byte) - 1, (byte) - 1, (byte) - 1);
    Rms.loadID();
    Rms.loadUseCode();
    Rms.loadServiseID();
  }

  public void setState(byte _state) {
    try {
      // cac bang (chon may chu, dang nhap, chon nhan vat...) dat giua man hinh, nen la man hinh dang nhap
      boolean form = _state == 3 || _state == 4 || _state == 5 || _state == 6 || _state == 9 || _state == 10 || _state == 11 || _state == 13;
      if (form && this.background == null) {
        this.loadBack();   // nen troi/logo cho cac bang (vd quay lai chon nhan vat)
      }
      DCanvas.getInstance().setPanelLogin(form && this.background != null);
    } catch (Throwable t) {
    }
    this.chooseRole = false;
    this.chooseServise = false;
    this.chooseMainMenu = false;
    this.landUiCounter = 0;
    if (!this.SavsChoose) {
      this.shtLandMove = 0;
    }
    this.shtLandRoll = 0;
    DCanvas.getInstance().buttonLeftFlash = 0;
    DCanvas.getInstance().buttonRightFlash = 0;
    this.twodialog = null;
    this.twodialogStr = null;
    this.setButton((byte) - 1, (byte) - 1, (byte) - 1);
    StringManager.resetWordMoveTimer();
    switch (_state) {
    case 0:
      this.initLogo();
      break;
    case 1:
      this.initSplash();
      this.landState = _state;
      this.initClientConnect();
      break;
    case 2:
      this.blnIsIn = false;
      if (this.peffect) {
        this.setPeffect();
      }
      this.peffect = true;
      this.initMainMenu();
      break;
    case 3:
      this.blnIsIn = true;
      this.initServerList();
      NetSend.getInstance().sendClientStep((byte) 4);
      break;
    case 4:
      this.blnIsIn = false;
      this.initLand();
      break;
    case 5:
      this.blnIsIn = false;
      this.initAccountSafe();
      break;
    case 6:
      this.initHelp(_state);
      this.blnIsLogic = true;
      break;
    case 7:
      this.setTwoDialog("Xác nhận thoát trò chơi?", (byte) 0, (byte) 1);
      break;
    case 8:
      this.setTwoDialog("Xác nhận vào trang chủ", (byte) 0, (byte) 1);
      break;
    case 9:
      this.initRegister();
      break;
    case 10:
      this.blnIsIn = true;
      Rms.loadPlace();
      this.initSelectRole();
      NetSend.getInstance().sendClientStep((byte) 5);
      this.cleanAllResource();
      break;
    case 11:
      this.initFoundRole();
    case 12:
    default:
      break;
    case 13:
      this.initHelp(_state);
      this.blnIsLogic = true;
      break;
    case 14:
      this.initFlash();
      break;
    case 15:
      this.initEdition();
    }
    this.landState = _state;
  }

  public void initClientConnect() {
    NetSend.getInstance().sendUserCenterURL();
    Rms.getUserNum();
    if (Rms.strRmsUserNum == null) {
      long num = System.currentTimeMillis();
      Rms.saveUseNum("" + num);
      Param.CLIENT_FIRST_START_NUM = String.valueOf(num);
      Param.BLN_CLIENT_FIRST_START = true;
    } else {
      Param.BLN_CLIENT_FIRST_START = false;
      Param.CLIENT_FIRST_START_NUM = null;
    }
    NetSend.getInstance().sendClientStep((byte) 1);
  }

  public void setLandRole() {
    if (this.bytDialogData == null) {
      this.bytDialogData = new byte[4];
    }
    this.blnIsLogic = false;
  }

  private void drawLogo() {
    if (common.UiSkin.enabled()) {
      DrawBase.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, 4574703);
      return;
    }
    DrawBase.setColor(16777215);
    DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    DrawBase.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, 16777215);
    if (this.LogoTime < 3L && this.channelLogo != null) {
      DrawBase.drawImage(this.channelLogo, IDefines.LAND_UI_LOGO_IMG_POS_X, IDefines.LAND_UI_LOGO_IMG_POS_Y, 3);
    } else {
      DrawBase.drawImage(this.logoImg, IDefines.LAND_UI_LOGO_IMG_POS_X, IDefines.LAND_UI_LOGO_IMG_POS_Y, 3);
    }
  }

  private void initLogo() {
    if (this.channelLogo == null) {
      this.channelLogo = ImageManager.CreateImage(Macro.PARTNER_LOGO_NAME, Macro.CHANNEL_NAME);
    }
    if (this.logoImg == null) {
      this.logoImg = ImageManager.CreateImage("17game", "logo");
    }
    DrawBase.Transparency = ImageManager.loadSpriteById(0, ImageManager.EncodespriteId("Transparency", "Transparency"), "Transparency", "Transparency", "ui");
    this.LogoTimeStart = System.currentTimeMillis();
  }

  private void cleanLogo() {
    this.logoImg = null;
    this.channelLogo = null;
    this.LogoTime = 0L;
  }

  private void updateLogo() {
    this.LogoTime = (System.currentTimeMillis() - this.LogoTimeStart) / 1000L;
    int timeMax = 6;
    if (this.channelLogo == null) {
      timeMax = 3;
    }
    if (common.UiSkin.enabled()) {
      timeMax = 0;   // APK: bo man logo 17game, vao thang man dang nhap
    }
    if (this.LogoTime >= (long) timeMax) {
      this.setState((byte) 1);
    }
  }

  private void updateEdition() {
    int keyCode = DCanvas.getInstance().getKeyRelease();
    if (keyCode != 262144 && keyCode != 65536) {
      if (keyCode == 131072) {
        Rms.bytLevalFunctionFlag = 0;
        GameControl.getInstance().checkLevelFunction();
        this.setState((byte) 1);
      }
    } else {
      Rms.bytLevalFunctionFlag = 1;
      GameControl.getInstance().checkLevelFunction();
      this.setState((byte) 1);
    }
  }

  private void initEdition() {
    this.cleanLogo();
    GameControl.getInstance().initStart();
    this.Prompt = StringManager.wenZi("Làm theo chỉ dẫn Bảng - Cài đặt - Hệ thống để sửa hiệu quả hiển thị", Macro.SCREEN_WIDTH - (Macro.FONTW << 1));
  }

  private void drawEdition() {
    DrawBase.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, 0);
    StringManager.drawWordMove(DCanvas.gameG, this.Prompt, Macro.FONTW, (Macro.SCREEN_HEIGHT >> 1) - (Macro.FONTHEIGHT << 1), (Macro.SCREEN_HEIGHT >> 1) - (Macro.FONTHEIGHT << 1), 16777215, 20);
    DrawBase.drawString("Đẹp", 2, Macro.SCREEN_HEIGHT, 16777215, 36);
    DrawBase.drawString("Thường", Macro.SCREEN_WIDTH - 2, Macro.SCREEN_HEIGHT, 16777215, 40);
  }

  private void initSplash() {
    this.cleanLogo();
    this.setPeffect();
    this.loadBack();
    Rms.getUserNum();
    if (Rms.strRmsUserNum == null) {
      long num = System.currentTimeMillis();
      Rms.saveUseNum("" + num);
      Param.CLIENT_FIRST_START_NUM = String.valueOf(num);
      Param.BLN_CLIENT_FIRST_START = true;
    } else {
      Param.BLN_CLIENT_FIRST_START = false;
      Param.CLIENT_FIRST_START_NUM = null;
    }
    NetSend.getInstance().sendClientStep((byte) 1);
  }

  private void cleanSplash() {
    this.anykey = null;
  }

  private void setPeffect() {
    Param.getInstance().CAMERAX = 0;
    Param.getInstance().CAMERAY = 0;
    Param.getInstance().shtMapMaxWidth = (short)(Macro.SCREEN_WIDTH + 50);
    Param.getInstance().shtMapMaxHeight = Macro.SCREEN_HEIGHT;
    this.could = new Peffect();
    this.star = new Peffect();
    this.could.setPeffect((byte) 3, (byte) Common.getRandom(0, 2));
    this.star.setPeffect((byte) 6, (byte) Common.getRandom(0, 2));
  }

  private void loadBack() {
    if (this.anykey == null) {
      this.anykey = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId(this.anykey_resource, this.anykey_resource), this.anykey_resource, this.anykey_resource, "loading");
      this.anykey.setAnimation(0);
    }
    if (this.background == null) {
      this.background = new QSprite[2];
      for (int i = 0; i < this.background.length; ++i) {
        this.background[i] = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId(GameControl.STRING_IMAGE_BACK(), String.valueOf(i)), GameControl.STRING_IMAGE_BACK(), GameControl.STRING_IMAGE_BACK(), "loading");
      }
      this.background[0].setAnimation(1);
      this.background[1].setAnimation(2);
    }
    if (this.logo == null) {
      this.logo = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId("logo", "logo"), "logo", "logo", "loading");
      this.logo.setLoopOffset(1);
      this.logo.setAnimation(0);
    }
    if (this.bird == null) {
      this.bird = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId("title_he", "title_he"), "title_he", "title_he", "loading");
      this.bird.setAnimation(0);
    }
  }

  /** Nen man dang nhap (troi, nui, logo, may) ve ca man hinh phia sau bang giua. */
  public void drawLoginBack(Graphics g) {
    if (this.background == null) {
      return;
    }
    byte old = this.landState;
    this.landState = 2;
    try {
      this.drawSplash();
    } finally {
      this.landState = old;
    }
  }

  private void drawSplash() {
    int colour = 4574703;
    DrawBase.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, colour);
    if (false && common.UiSkin.enabled() && common.UiSkin.scene(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT)) {   // Rubi: giu man dang nhap goc (dao bay, may)
      // nen anh canh (co san chu DragonPoint Ruby goc trai): bo dao bay, may, hac, logo rong hoat hinh
      if (this.landState == 1 && (System.currentTimeMillis() / 600) % 3 != 0) {
        common.UiSkin.centerText("Chạm màn hình để bắt đầu", 0, Macro.SCREEN_HEIGHT - Macro.FONTHEIGHT - 24, Macro.SCREEN_WIDTH, Macro.FONTHEIGHT, 0xFFE08A);
      }
      return;
    }
    this.background[0].drawAnimationFrame(DCanvas.gameG, 0, 0, Macro.SCREEN_WIDTH >> 1, Macro.SCREEN_HEIGHT >> 1);
    this.background[0].drawAnimation(DCanvas.gameG, Macro.SCREEN_WIDTH >> 1, Macro.SCREEN_HEIGHT >> 1);
    this.background[1].drawAnimation(DCanvas.gameG, Macro.SCREEN_WIDTH >> 1, Macro.SCREEN_HEIGHT >> 1);
    this.bird.drawAnimation(DCanvas.gameG, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    // logo va dong "cham de bat dau" goc rat nho tren man lon (dien thoai): phong to bang khung ti le
    Graphics g = DCanvas.gameG;
    int cx = g.getClipX(), cy = g.getClipY(), cw = g.getClipWidth(), ch = g.getClipHeight();
    double k = 1.8;
    // logo thuong hieu Dragon Point (bo theme co "logo.img", ti le anh 1000x1110); khong co thi dung logo hoat hinh cu.
    // vua khung rong 2/5 man hinh, cao toi da ~1/2 man hinh (khong che hang nut dang nhap)
    int lh = Math.min(Macro.SCREEN_HEIGHT * 50 / 100, Macro.SCREEN_WIDTH * 2 / 5 * 1110 / 1000), lw = lh * 1000 / 1110;
    int ly = 4;
    if (common.UiSkin.part("logo", (Macro.SCREEN_WIDTH - lw) >> 1, ly, lw, lh)) {
      // da ve logo moi
    } else if (base.HdWorld.boxBegin(g, 0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, k)) {
      try {
        this.logo.drawAnimation(g, (int) ((Macro.SCREEN_WIDTH >> 1) / k), (int) (Macro.SCREEN_HEIGHT / 5 / k));
      } finally {
        base.HdWorld.boxEnd(g);
        g.setClip(cx, cy, cw, ch);
      }
    } else {
      this.logo.drawAnimation(g, Macro.SCREEN_WIDTH >> 1, Macro.SCREEN_HEIGHT / 6);
    }
    if (this.star != null) {
      this.star.print(DCanvas.gameG);
    }
    if (this.could != null) {
      this.could.print(DCanvas.gameG);
    }
    // ve sau may/sao: khong bi may che
    if (this.landState == 1 && (System.currentTimeMillis() / 600) % 3 != 0) {
      String t = "Chạm màn hình để bắt đầu";
      double kt = 1.5;
      if (base.HdWorld.boxBegin(g, 0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, kt)) {
        try {
          StringManager.drawMarginateString2(g, 0x3A1E08, 0xFFE08A, t, (int) ((Macro.SCREEN_WIDTH >> 1) / kt),
              (int) ((Macro.SCREEN_HEIGHT - Macro.FONTHEIGHT * kt - 18) / kt), Graphics.TOP | Graphics.HCENTER);
        } finally {
          base.HdWorld.boxEnd(g);
          g.setClip(cx, cy, cw, ch);
        }
      } else {
        this.anykey.drawAnimation(g, 6, Macro.SCREEN_HEIGHT - 6); // tranh cat chu sat mep man hinh
      }
    }
  }

  private void updateSplash() {
    if (DCanvas.getInstance().isKeyRelease()) {
      this.setState((byte) 14);
      this.cleanSplash();
    }
    if (this.anykey != null) {
      this.anykey.update();
    }
    this.backTicked = true;
    if (this.background != null) {
      this.background[0].update();
      this.background[1].update();
    }
    if (this.bird != null) {
      this.bird.update();
    }
    if (this.logo != null) {
      this.logo.update();
      if (this.logo.isPlayDone()) {
        this.stop = true;
      }
      if (this.stop) {
        this.logo.setAnimation(1);
        this.stop = false;
      }
    }
  }

  private void initFlash() {
    GameControl.getInstance().initStart();
    this.initMainMenu();
    this.Move_LeftMan_X = 0;
    this.Move_RightMan_X = Macro.SCREEN_WIDTH;
    this.begin_fontLeftx = (Macro.SCREEN_WIDTH >> 1) - this.img_fontw * 4;
    this.begin_fontRightx = (Macro.SCREEN_WIDTH >> 1) + this.img_fontw * 4;
  }

  private void cleanFlash() {
    this.Move_LeftMan_X = 0;
    this.Move_RightMan_X = 0;
  }

  private void drawFlash() {
    if (this.modernMainMenu()) {
      this.drawMainMenu();   // giao dien moi: khong chay chu anh cu bay vao, hien luon luoi nut lon
      return;
    }
    this.drawSplash();
    int i;
    for (i = 0; i < this.default_font_left.length; ++i) {
      this.font[0].drawAnimationFrame(DCanvas.gameG, this.default_font_left[i], 0, this.Move_LeftMan_X, this.begin_fonty + i * this.img_fonth);
    }
    for (i = 0; i < this.default_font_right.length; ++i) {
      this.font[0].drawAnimationFrame(DCanvas.gameG, this.default_font_right[i], 0, this.Move_RightMan_X, this.begin_fonty + i * this.img_fonth);
    }
  }

  private void updateFlash() {
    this.updateMainFlash();
    ++this.landUiCounter;
    this.landUiCounter += this.SpeedG;
    this.Move_LeftMan_X += this.landUiCounter;
    this.Move_RightMan_X -= this.landUiCounter;
    if (this.modernMainMenu() || this.Move_LeftMan_X >= this.begin_fontLeftx && this.Move_RightMan_X <= this.begin_fontRightx) {
      this.Move_LeftMan_X = this.begin_fontLeftx;
      this.Move_RightMan_X = this.begin_fontRightx;
      this.setState((byte) 2);
      this.cleanFlash();
    }
  }

  private void initMainMenu() {
    this.loadBack();
    this.default_font_left = new int[] {
      3,
      9,
      12,
      18
    };
    this.default_font_right = new int[] {
      0,
      6,
      15,
      21
    };
    this.flash_array = new int[] {
      4,
      1,
      10,
      7,
      13,
      16,
      19,
      22
    };
    this.left_array = new int[] {
      0,
      1,
      2,
      3
    };
    this.right_array = new int[] {
      1,
      2,
      3,
      4
    };
    int i;
    if (this.font == null) {
      this.font = new QSprite[8];
      for (i = 0; i < this.font.length; ++i) {
        this.font[i] = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId("title_front", String.valueOf(i)), "title_front", "title_front", "loading");
      }
      for (i = 0; i < this.font.length; ++i) {
        this.font[i].setAnimation(this.flash_array[i]);
      }
    }
    if (this.arrows == null) {
      this.arrows = new QSprite[2];
      for (i = 0; i < this.arrows.length; ++i) {
        this.arrows[i] = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId("title_effect", String.valueOf(i)), "title_effect", "title_effect", "loading");
      }
      this.arrows[0].setAnimation(0);
      this.arrows[1].setAnimation(1);
    }
    this.begin_fonty = Macro.SCREEN_HEIGHT * 9 / 19;
    this.begin_fontLeftx = (Macro.SCREEN_WIDTH >> 1) - this.img_fontw * 4;
    this.begin_fontRightx = (Macro.SCREEN_WIDTH >> 1) + this.img_fontw * 4;
  }

  /** Nhan 8 muc menu chinh, theo thu tu MENU_ITEM_INDEX_STATE (hang x cot). */
  private static final String[] MAIN_MENU_LABELS = {
    "Đăng nhập nhanh", "Đăng nhập", "Đăng ký", "Bảo mật", "Giới thiệu game", "Hỗ trợ", "Website", "Rời game"
  };

  /** Menu chinh kieu moi: luoi 4 hang x 2 cot nut lon (de bam tren dien thoai). */
  private boolean modernMainMenu() {
    return common.UiSkin.enabled();
  }

  /** O nut [hang][cot] cua menu chinh kieu moi: {x, y, w, h}. */
  private int[] mainMenuCell(int row, int col) {
    int sw = Macro.SCREEN_WIDTH, sh = Macro.SCREEN_HEIGHT;
    int bh = Macro.FONTHEIGHT + 12;
    int gap = Math.max(6, bh / 5);
    int bw = Math.min(240, Math.max(Macro.font.stringWidth("Giới thiệu game") + 36, sw / 4));
    int gridW = bw * 2 + gap * 2, gridH = bh * 4 + gap * 3;
    int x0 = (sw - gridW) >> 1;
    int y0 = Math.max(sh * 2 / 5, sh - gridH - Macro.FONTHEIGHT - 16);
    if (y0 + gridH > sh - Macro.FONTHEIGHT - 6) y0 = sh - Macro.FONTHEIGHT - 6 - gridH;
    return new int[] { x0 + col * (bw + gap * 2), y0 + row * (bh + gap), bw, bh };
  }

  private void drawMainMenu() {
    this.drawSplash();
    if (this.modernMainMenu()) {
      for (int r = 0; r < 4; ++r) {
        for (int c = 0; c < 2; ++c) {
          int[] b = this.mainMenuCell(r, c);
          boolean sel = r == this.menuItemIndex_row && c == this.menuItemIndex_list;
          common.UiSkin.menuButton(b[0], b[1], b[2], b[3], MAIN_MENU_LABELS[this.MENU_ITEM_INDEX_STATE[r][c]], sel);
        }
      }
      DrawBase.drawString("Phiên bản: " + Macro.shownVersion(), Macro.SCREEN_WIDTH >> 1, Macro.SCREEN_HEIGHT, 16777215, 33);
      return;
    }
    int row_index;
    for (row_index = 0; row_index < this.default_font_left.length; ++row_index) {
      if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] - row_index != this.left_array[row_index]) {
        this.font[0].drawAnimationFrame(DCanvas.gameG, this.default_font_left[row_index], 0, this.begin_fontLeftx, this.begin_fonty + row_index * this.img_fonth);
      }
    }
    for (row_index = 0; row_index < this.default_font_right.length; ++row_index) {
      if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] - row_index != this.right_array[row_index]) {
        this.font[0].drawAnimationFrame(DCanvas.gameG, this.default_font_right[row_index], 0, this.begin_fontRightx, this.begin_fonty + row_index * this.img_fonth);
      }
    }
    row_index = this.menuItemIndex_row * this.img_fonth;
    int List_index = this.menuItemIndex_list * this.img_fontw * 8;
    if (this.Menuindex == 0) {
      this.font[0].drawAnimationFrame(DCanvas.gameG, this.flash_array[2 * this.menuItemIndex_row + this.menuItemIndex_list], 0, this.begin_fontLeftx + List_index, this.begin_fonty + row_index);
    } else {
      this.font[this.Menuindex].drawAnimation(DCanvas.gameG, this.begin_fontLeftx + List_index, this.begin_fonty + row_index);
    }
    this.arrows[0].drawAnimation(DCanvas.gameG, this.begin_fontLeftx - this.img_fontw * 3 - 4 + List_index, this.begin_fonty + row_index);
    this.arrows[1].drawAnimation(DCanvas.gameG, this.begin_fontLeftx + List_index, this.begin_fonty + 2 + row_index);
    DrawBase.drawString("Phiên bản: " + Macro.shownVersion(), Macro.SCREEN_WIDTH >> 1, Macro.SCREEN_HEIGHT - 4, 16777215, 33);
  }

  /** Nen dang nhap (may, chim, nhan vat goc phai) da chay mot khung trong lan logic nay chua. */
  private boolean backTicked;

  /** Chay mot khung cho cac hinh dong cua nen dang nhap - goi o moi man co ve nen (chon server, nhan vat...). */
  private void tickLoginBack() {
    if (this.backTicked) return;
    this.backTicked = true;
    if (this.background != null) {
      this.background[0].update();
      this.background[1].update();
    }
    if (this.bird != null) {
      this.bird.update();
    }
  }

  private void updateMainFlash() {
    this.backTicked = true;
    if (this.background != null) {
      this.background[0].update();
      this.background[1].update();
    }
    if (this.bird != null) {
      this.bird.update();
    }
    if (this.arrows != null) {
      this.arrows[0].update();
      this.arrows[1].update();
    }
    if (this.font != null) {
      for (int i = 0; i < this.font.length; ++i) {
        this.font[i].update();
      }
    }
    if (this.logo != null) {
      this.logo.update();
      if (this.logo.isPlayDone()) {
        this.stop = true;
      }
      if (this.stop) {
        this.logo.setAnimation(1);
        this.stop = false;
      }
    }
  }

  private void updateMainMenu() {
    this.updateMainFlash();
    label79:
 switch (DCanvas.getInstance().getKeyRelease()) {
    case 65536:
    case 262144:
      this.blnIsLogic = false;
      switch (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list]) {
      case 0:
        this.LoadAccoundPassword();
        if (this.strLandAccounts != null && !this.strLandAccounts.equals("") || this.strLandPassword != null && !this.strLandPassword.equals("")) {
          this.rapidDebarkation();
        } else {
          this.setTwoDialog(STRING_WORD_LAND, (byte) - 1, (byte) - 1);
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendQuickRegister();
        }
        break label79;
      case 1:
        this.setState((byte) 4);
        break label79;
      case 2:
        this.setState((byte) 9);
        break label79;
      case 3:
        this.setState((byte) 5);
        break label79;
      case 4:
        this.setState((byte) 13);
        break label79;
      case 5:
        this.setState((byte) 6);
        break label79;
      case 6:
        this.setState((byte) 8);
        break label79;
      case 7:
        this.setState((byte) 7);
      default:
        break label79;
      }
      case 131072:
        if (this.twodialog != null) {
          this.twodialog = null;
          this.setButton((byte) 0, (byte) - 1, (byte) - 1);
        }
    }
    if (DCanvas.getInstance().isKeyDown(4096)) {
      --this.menuItemIndex_row;
      if (this.menuItemIndex_row < 0) {
        this.menuItemIndex_row = 3;
      }
      this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
    } else if (DCanvas.getInstance().isKeyDown(8192)) {
      ++this.menuItemIndex_row;
      if (this.menuItemIndex_row > 3) {
        this.menuItemIndex_row = 0;
      }
      this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
    } else if (DCanvas.getInstance().isKeyDown(16384)) {
      --this.menuItemIndex_list;
      if (this.menuItemIndex_list < 0) {
        this.menuItemIndex_list = 1;
      }
      this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
    } else if (DCanvas.getInstance().isKeyDown(32768)) {
      ++this.menuItemIndex_list;
      if (this.menuItemIndex_list > 1) {
        this.menuItemIndex_list = 0;
      }
      this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
    }
    if (DCanvas.getInstance().IsKeyRelease(4096) || DCanvas.getInstance().IsKeyRelease(8192) || DCanvas.getInstance().IsKeyRelease(16384) || DCanvas.getInstance().IsKeyRelease(32768)) {
      this.Menuindex = 0;
    }
  }

  private void initHelp(byte _state) {
    StringBuffer _sb = new StringBuffer();
    if (_state == 13) {
      _sb.append(LAND_UI_ABOUT_STR);
    } else if (_state == 6) {
      _sb.append(LAND_UI_HELP_STR);
    }
    _sb.append("\n");
    _sb.append("\n");
    _sb.append("Thông tin hỗ trợ");
    _sb.append("\n");
    _sb.append("------");
    _sb.append("\n");
    _sb.append("Phiên bản số：");
    _sb.append(Macro.VERSION);
    _sb.append("\n");
    _sb.append("");
    int _fontx = 12;
    int _fonty = 44;
    int _frameh = Macro.SCREEN_HEIGHT - 38 - 31;
    this.scrolltext = new ScrollText(_sb.toString(), _fontx, _fonty, Macro.SCREEN_WIDTH - (_fontx << 1), _frameh, 16762434, (byte) 0);
    this.setButton((byte) - 1, (byte) - 1, (byte) 1);
  }

  private void drawText(Graphics g, String[] _str, String titlename) {
    DCanvas.getInstance().drawTileTextBG(g, titlename);
    this.scrolltext.drawBread(g);
  }

  private void updateHelp() {
    switch (DCanvas.getInstance().getKeyRelease()) {
    case 4096:
      this.scrolltext.keyUP();
      break;
    case 8192:
      this.scrolltext.keyDown();
      break;
    case 131072:
      this.setState((byte) 2);
    }
  }

  private void updateExit() {
    if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
      if (DCanvas.getInstance().IsKeyRelease(131072)) {
        this.setState((byte) 2);
      }
    } else {
      this.setButton((byte) - 1, (byte) - 1, (byte) - 1);
      GameControl.getInstance().CreateState((byte) 7);
      DialogUI.getInstance().setDialog((byte) 15, "Muốn vào website chứ?", (byte) 2);
    }
  }

  private void updateMoreGame() {
    if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
      if (DCanvas.getInstance().IsKeyRelease(131072)) {
        this.setState((byte) 2);
      }
    } else {
      Wap.wapView(CMidlet.getInstance(), Macro.OUTWAP);
      CMidlet.getInstance().exitGame();
    }
  }

  public void paint(Graphics g) {
    if (!(DCanvas.panOn && (this.landState == 4 || this.landState == 9))) {   // dang nhap kieu moi: de lo nen troi phia sau
      g.setColor(0);
      g.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    }
    switch (this.landState) {
    case 0:
      this.drawLogo();
      break;
    case 1:
      this.drawSplash();
      break;
    case 2:
    case 7:
    case 8:
      this.drawMainMenu();
      break;
    case 3:
      this.drawServerList(g);
      break;
    case 4:
      this.drawAccountsLand(g);
      break;
    case 5:
      this.drawAccountSafe(g);
      break;
    case 6:
      this.drawText(g, this.strLandString, "Trợ giúp");
      break;
    case 9:
      this.drawAccountsLand(g);
      break;
    case 10:
      this.drawSelectRole(g);
      break;
    case 11:
      this.drawFoundRole(g);
    case 12:
    default:
      break;
    case 13:
      this.drawText(g, this.strLandString, "Giới thiệu");
      break;
    case 14:
      this.drawFlash();
      break;
    case 15:
      this.drawEdition();
    }
    if (this.twodialog != null) {
      this.twodialog.paint(g);
    }
    this.drawButton(this.bytButtonType);
  }

  private void drawTitleBox(Graphics g, String title) {
    LayoutStyle.getInstance().drawEarBox(g, title, IDefines.GLOBAL_UI_MAIN_FONT_COLOUR_BROWN, IDefines.GLOBAL_UI_MAIN_TITLEBOX_X, 0, IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH, 30);
  }

  public void setTwoDialog(String str, byte leftKey, byte rightKey) {
    if (this.twodialog == null) {
      this.twodialog = new TwoDialogUI();
    }
    this.twodialogStr = str;
    this.twodialog.setTwoRect(str, -1, (short) 0, this.landState, (byte) 1, -1);
    this.blnIsLogic = true;
    this.setButton(leftKey, (byte) - 1, rightKey);
  }

  public void logic(int _time) {
    if (this.blnIsThis) {
      if (this.chooseMainMenu) {
        this.initClientConnect();
        this.setState((byte) 2);
      } else if (this.chooseServise) {
        this.setState((byte) 3);
      } else if (this.chooseRole) {
        this.setState((byte) 10);
      }
      this.updateTouch();
      this.backTicked = false;
      try {
        this.logicState(_time);
      } finally {
        // man chon server / nhan vat / dang ky...: nen van ve phia sau nen hinh dong cung phai chay
        if (this.landState != 0) this.tickLoginBack();
      }
    }
  }

  private void logicState(int _time) {
    {
      switch (this.landState) {
      case 0:
        this.updateLogo();
        break;
      case 1:
        this.updateSplash();
        if (this.star != null) {
          this.star.logic(_time);
        }
        if (this.could != null) {
          this.could.logic(_time);
        }
        break;
      case 2:
        if (!DCanvas.getInstance().blnIsShowNetLoad) {
          this.updateMainMenu();
        }
        if (this.star != null) {
          this.star.logic(_time);
        }
        if (this.could != null) {
          this.could.logic(_time);
        }
        break;
      case 3:
        if (!DCanvas.getInstance().blnIsShowNetLoad) {
          this.updateServerList();
        }
        break;
      case 4:
        if (!DCanvas.getInstance().blnIsShowNetLoad) {
          this.updateLand();
        }
        break;
      case 5:
        if (!DCanvas.getInstance().blnIsShowNetLoad) {
          this.updateAccountSafe();
        }
        break;
      case 6:
      case 13:
        this.updateHelp();
        break;
      case 7:
        this.updateExit();
        break;
      case 8:
        this.updateMoreGame();
        break;
      case 9:
        if (!DCanvas.getInstance().blnIsShowNetLoad) {
          this.updateRegister();
        }
        break;
      case 10:
        if (this.hPlayerList != null) {
          Enumeration e = this.hPlayerList.elements();
          while (e.hasMoreElements()) {
            ORole _o = (ORole) e.nextElement();
            if (_o != null) {
              _o.update();
              _o.roleTaskAction(_time);
            }
          }
        }
        if (this.blnRockFlash) {
          this.flashRock();
        }
        if (!DCanvas.getInstance().blnIsShowNetLoad) {
          this.updateSelectRole();
        }
        break;
      case 11:
        this.logicReel(_time);
        if (!DCanvas.getInstance().blnIsShowNetLoad) {
          this.updateFoundRole();
        }
        if (this.triangle != null) {
          this.triangle[0].update();
          this.triangle[1].update();
        }
        case 12:
        default:
          break;
        case 14:
          this.updateFlash();
          if (this.star != null) {
            this.star.logic(_time);
          }
          if (this.could != null) {
            this.could.logic(_time);
          }
          break;
        case 15:
          this.updateEdition();
      }
    }
  }

  private void updateTouch() {
    byte _index;
    if (DCanvas.getInstance().blnIsTouch && DCanvas.getInstance().blnPointerPressed) {
      if (DCanvas.getInstance().PointerDwonSoftKey_Left()) {
        // cham nut la thao tac moi: o man tao nhan vat, sau hop nhap ten canvasState con false nen lan cham dau bi nuot
        if (this.landState == 11 && this.twodialog == null) {
          DCanvas.getInstance().setCanvasState(true);
        }
        DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
      } else if (DCanvas.getInstance().PointerDwonSoftKey_Right()) {
        DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_RIGHT);
      } else {
        int i;
        int temp;
        label229: switch (this.landState) {
        case 1:
          if (DCanvas.getInstance().IsPointerDown(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT)) {
            DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_LEFT);
          }
          break;
        case 2:
          if (this.modernMainMenu()) {
            // nut lon: bam nut dang chon = vao; bam nut khac = chon no
            for (int r = 0; r < 4; ++r) {
              for (int c = 0; c < 2; ++c) {
                int[] b = this.mainMenuCell(r, c);
                if (DCanvas.getInstance().IsPointerDown(b[0], b[1], b[2], b[3])) {
                  // cham 1 lan la vao (kieu game dien thoai)
                  this.menuItemIndex_row = (byte) r;
                  this.menuItemIndex_list = (byte) c;
                  this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
                  DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
                }
              }
            }
          } else if (DCanvas.getInstance().IsPointerDown(this.begin_fontLeftx - this.img_fontw * 2, this.begin_fonty - (this.img_fonth >> 1), this.img_fontw << 2, this.img_fonth)) {
            if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] == 0) {
              DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
            } else {
              this.menuItemIndex_row = 0;
              this.menuItemIndex_list = 0;
            }
            this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
          } else if (DCanvas.getInstance().IsPointerDown(this.begin_fontLeftx - this.img_fontw * 2, this.begin_fonty - (this.img_fonth >> 1) + this.img_fonth, this.img_fontw << 2, this.img_fonth)) {
            if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] == 2) {
              DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
            } else {
              this.menuItemIndex_row = 1;
              this.menuItemIndex_list = 0;
            }
            this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
          } else if (DCanvas.getInstance().IsPointerDown(this.begin_fontLeftx - this.img_fontw * 2, this.begin_fonty - (this.img_fonth >> 1) + 2 * this.img_fonth, this.img_fontw << 2, this.img_fonth)) {
            if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] == 4) {
              DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
            } else {
              this.menuItemIndex_row = 2;
              this.menuItemIndex_list = 0;
            }
            this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
          } else if (DCanvas.getInstance().IsPointerDown(this.begin_fontLeftx - this.img_fontw * 2, this.begin_fonty - (this.img_fonth >> 1) + 3 * this.img_fonth, this.img_fontw << 2, this.img_fonth)) {
            if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] == 6) {
              DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
            } else {
              this.menuItemIndex_row = 3;
              this.menuItemIndex_list = 0;
            }
            this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
          } else if (DCanvas.getInstance().IsPointerDown(this.begin_fontRightx - (this.img_fontw << 1), this.begin_fonty - (this.img_fonth >> 1), this.img_fontw << 2, this.img_fonth)) {
            if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] == 1) {
              DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
            } else {
              this.menuItemIndex_row = 0;
              this.menuItemIndex_list = 1;
            }
            this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
          } else if (DCanvas.getInstance().IsPointerDown(this.begin_fontRightx - (this.img_fontw << 1), this.begin_fonty - (this.img_fonth >> 1) + this.img_fonth, this.img_fontw << 2, this.img_fonth)) {
            if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] == 3) {
              DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
            } else {
              this.menuItemIndex_row = 1;
              this.menuItemIndex_list = 1;
            }
            this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
          } else if (DCanvas.getInstance().IsPointerDown(this.begin_fontRightx - (this.img_fontw << 1), this.begin_fonty - (this.img_fonth >> 1) + 2 * this.img_fonth, this.img_fontw << 2, this.img_fonth)) {
            if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] == 5) {
              DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
            } else {
              this.menuItemIndex_row = 2;
              this.menuItemIndex_list = 1;
            }
            this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
          } else if (DCanvas.getInstance().IsPointerDown(this.begin_fontRightx - (this.img_fontw << 1), this.begin_fonty - (this.img_fonth >> 1) + 3 * this.img_fonth, this.img_fontw << 2, this.img_fonth)) {
            if (this.MENU_ITEM_INDEX_STATE[this.menuItemIndex_row][this.menuItemIndex_list] == 7) {
              DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
            } else {
              this.menuItemIndex_row = 3;
              this.menuItemIndex_list = 1;
            }
            this.Menuindex = 2 * this.menuItemIndex_row + this.menuItemIndex_list;
          }
          if (DCanvas.getInstance().IsPointerRelease(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT)) {
            this.Menuindex = 0;
          }
          break;
        case 3:
          i = 0;
          while (true) {
            if (i >= this.ServiseLisetLength) {
              break label229;
            }
            if (DCanvas.getInstance().IsPointerDown(this.gridtable.getCell(i + 1, 1).getCellX(), this.gridtable.getCell(i + 1, 1).getCellY(), this.gridtable.getCell(i + 1, 1).getCellW(), this.gridtable.getCell(i + 1, 1).getCellH())) {
              this.shtLandMove = (short) i;   // cham 1 lan la vao server
              DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
            }++i;
          }
          case 4:
          case 9:
            this.addTempString();
            this.skin.layout(this.landState);
            for (i = 0; i < 7; ++i) {
              int[] _r = this.skin.rect[i];
              if (_r[2] > 0 && DCanvas.getInstance().IsPointerDown(_r[0], _r[1], _r[2], _r[3])) {
                if (i == 2 || i == this.shtLandRoll) {
                  this.shtLandRoll = (short) i;
                  DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
                } else {
                  this.shtLandRoll = (short) i;
                }
                break;
              }
            }
            break;
          case 5:
            i = 1;
            while (true) {
              if (i > 3) {
                break label229;
              }
              if (DCanvas.getInstance().IsPointerDown(this.choose_frame_tab.getCell(i, 1).getCellX(), this.choose_frame_tab.getCell(i, 1).getCellY(), this.choose_frame_tab.getCell(i, 1).getCellW(), this.choose_frame_tab.getCell(i, 1).getCellH())) {
                temp = i - 1;
                if (temp == this.shtLandRoll) {
                  DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_SOFT_LEFT);
                } else {
                  this.shtLandRoll = (short) temp;
                }
              }++i;
            }
            case 6:
            case 13:
              this.scrolltext.Point();
            case 7:
            case 8:
            case 12:
            default:
              break;
            case 10:
              for (i = 2; i < 5; ++i) {
                if (DCanvas.getInstance().IsPointerDown(this.gridTable_row2_col1_Table.getCell(1, i).getCellX(), this.gridTable_row2_col1_Table.getCell(1, i).getCellY(), this.gridTable_row2_col1_Table.getCell(1, i).getCellW(), this.gridTable_row2_col1_Table.getCell(1, i).getCellH())) {
                  _index = (byte)(i - 2);
                  this.setAcrossInfo(_index);
                }
              }
              if ((common.UiSkin.enabled() && this.twodialog == null ? this.skin.hitMid() : DCanvas.getInstance().IsPointerDown((Macro.SCREEN_WIDTH - 55) / 2, Macro.SCREEN_HEIGHT - 24, 55, 24)) && this.bytButtonType[1] != -1 && this.hPlayerList.containsKey(new Integer(this.shtLandMove))) {
                DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_C);
              }
              break;
            case 11:
              if (DCanvas.getInstance().IsPointerDown(this.gridtable.getCell(2, 1).getCellX(), this.gridtable.getCell(2, 1).getCellY(), this.gridtable_width, this.gridtable_height)) {
                this.bytReelMove = 0;
                DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_OK);
              }
              for (i = 0; i < 3; ++i) {
                if (DCanvas.getInstance().IsPointerDown(this.gridtable.getCell(this.gridtable_array[i], 1).getCellX(), this.gridtable.getCell(this.gridtable_array[i], 1).getCellY(), this.gridtable_width >> 2, this.gridtable_height)) {
                  this.bytReelMove = (byte)(i + 1);
                  DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_LEFT);
                }
              }
              for (i = 0; i < 3; ++i) {
                if (DCanvas.getInstance().IsPointerDown(this.gridtable.getCell(this.gridtable_array[i], 1).getCellX() + this.gridtable_width - (this.gridtable_width >> 2), this.gridtable.getCell(this.gridtable_array[i], 1).getCellY(), this.gridtable_width >> 2, this.gridtable_height)) {
                  this.bytReelMove = (byte)(i + 1);
                  DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_RIGHT);
                }
              }
              for (i = 0; i < 3; ++i) {
                if (DCanvas.getInstance().IsPointerDown(this.gridtable.getCell(this.gridtable_array[i], 1).getCellX() + (this.gridtable_width >> 2), this.gridtable.getCell(this.gridtable_array[i], 1).getCellY(), this.gridtable_width >> 1, this.gridtable_height)) {
                  this.bytReelMove = (byte)(i + 1);
                }
              }
              this.updataInfo();
        }
      }
    }
    if (DCanvas.getInstance().blnSpoolr) {
      byte arrowhead_width = ScrollText.arrowhead_width;
      _index = ScrollText.arrowhead_height;
      short Topx = DCanvas.getInstance().shtSpoolrX;
      short Topy = DCanvas.getInstance().shtSpoolrSY;
      int breadHeight = DCanvas.getInstance().shtSpoolrEY - DCanvas.getInstance().shtSpoolrSY;
      int areaW = arrowhead_width * 3;
      if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy - _index, areaW, (breadHeight >> 1) + _index)) {
        DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_UP);
      } else if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy + (breadHeight >> 1) - _index, areaW, (breadHeight >> 1) + _index)) {
        DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_DOWN);
      } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy - _index, areaW, (breadHeight >> 1) + _index)) {
        DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_UP);
      } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy + (breadHeight >> 1) - _index, areaW, (breadHeight >> 1) + _index)) {
        DCanvas.getInstance().keyReleased(DCanvas.getInstance().GAME_KEY_DOWN);
      }
    }
    DCanvas.getInstance().blnPointerPressed = false;
  }

  private void set(int _key, byte _max) {
    this.bytMaxH = _max;
    if (this.strInputString.length() >= _max) {
      this.initInput();
    } else {
      String[] _temp = new String[] {
        ""
      };
      switch (_key) {
      case 0:
        if (this.strTempInputString.length() > 0) {
          this.add(this.strTempInputString, _max);
        }
        this.add("0", _max);
        return;
      case 1:
        if (this.strTempInputString.length() > 0) {
          this.add(this.strTempInputString, _max);
        }
        this.add("1", _max);
        return;
      case 2:
        _temp = new String[] {
          "2",
          "a",
          "b",
          "c"
        };
        break;
      case 3:
        _temp = new String[] {
          "3",
          "d",
          "e",
          "f"
        };
        break;
      case 4:
        _temp = new String[] {
          "4",
          "g",
          "h",
          "i"
        };
        break;
      case 5:
        _temp = new String[] {
          "5",
          "j",
          "k",
          "l"
        };
        break;
      case 6:
        _temp = new String[] {
          "6",
          "m",
          "n",
          "o"
        };
        break;
      case 7:
        _temp = new String[] {
          "7",
          "p",
          "q",
          "r",
          "s"
        };
        break;
      case 8:
        _temp = new String[] {
          "8",
          "t",
          "u",
          "v"
        };
        break;
      case 9:
        _temp = new String[] {
          "9",
          "w",
          "x",
          "y",
          "z"
        };
      }
      if (this.intTimer > 0) {
        if (this.intKeyCode != _key) {
          this.bytChooseIndex = 0;
          this.add(this.strTempInputString, _max);
        } else {
          ++this.bytChooseIndex;
          if (this.bytChooseIndex > _temp.length - 1) {
            this.bytChooseIndex = 0;
          }
        }
      } else {
        this.bytChooseIndex = 0;
      }
      if (this.strInputString.length() < _max) {
        this.intKeyCode = _key;
        this.strTempInputString = _temp[this.bytChooseIndex];
        this.blnIsWord = true;
        this.intTimer = this.intTalkingTime;
      } else {
        this.initInput();
      }
    }
  }

  private void add(String _str, byte _max) {
    if (this.strInputString.length() < _max) {
      this.strInputString = this.strInputString + _str;
    }
    this.initInput();
  }

  private void addTempString() {
    if (this.strTempInputString.length() > 0) {
      if (this.shtLandRoll == 0) {
        this.add(this.strTempInputString, (byte) 11);
        this.strLandAccounts = this.strInputString;
      } else if (this.shtLandRoll == 1) {
        this.add(this.strTempInputString, (byte) 11);
        this.strLandPassword = this.strInputString;
      } else {
        this.add(this.strTempInputString, (byte) 11);
        this.strOldLandPassword = this.strInputString;
      }
    }
  }

  private void initInput() {
    this.intTimer = 0;
    this.intKeyCode = 0;
    this.blnIsWord = false;
    this.strTempInputString = "";
  }

  private void addInputNumber(int _key) {
    if (this.shtLandRoll == 0) {
      this.strInputString = this.strLandAccounts;
      this.set(_key, (byte) 11);
      this.strLandAccounts = this.strInputString;
    } else if (this.shtLandRoll == 1) {
      this.strInputString = this.strLandPassword;
      this.set(_key, (byte) 11);
      this.strLandPassword = this.strInputString;
    } else {
      this.strInputString = this.strOldLandPassword;
      this.set(_key, (byte) 11);
      this.strOldLandPassword = this.strInputString;
    }
  }

  private void delInputNumber() {
    if (this.shtLandRoll == 0 && this.strLandAccounts.length() > 0) {
      this.strLandAccounts = this.strLandAccounts.substring(0, this.strLandAccounts.length() - 1);
    } else if (this.shtLandRoll == 1 && this.strLandPassword.length() > 0) {
      this.strLandPassword = this.strLandPassword.substring(0, this.strLandPassword.length() - 1);
    } else if (this.shtLandRoll == 2 && this.strOldLandPassword.length() > 0) {
      this.strOldLandPassword = this.strOldLandPassword.substring(0, this.strOldLandPassword.length() - 1);
    }
  }

  public void newRoleList(ORPlayer op, int _id, String _name, byte _occ, short _lv, byte _isMale, byte _index, byte _country) {
    op.intUserId = _id;
    op.bytIsMale = _isMale;
    op.strNickName = _name;
    op.bytOccupation = _occ;
    op.shtLevel = _lv;
    op.bytCountry = _country;
  }

  public void initRoleList() {
    this.setLandRole();
    this.hPlayerList = new Hashtable(3);
  }

  private void drawGameBack(Graphics g) {
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
  }

  private void initRegister() {
    this.strLandAccounts = "";
    this.strLandPassword = "";
    this.initPublic();
    StringBuffer _sb = new StringBuffer();
    _sb.append("Xin điền tài khoản và mật khẩu\nTài khoản và mật khẩu từ 6-11 ký tự");
    this.strLandString = StringManager.wenZi(_sb.toString(), this.up_frame_W);
    this.setButton((byte) 0, (byte) - 1, (byte) 1);
  }

  private void initLand() {
    Rms.loadID();
    if (Rms.blnIsSava) {
      if (Rms.strRmsName != null) {
        this.strLandAccounts = Rms.strRmsName;
        this.strLandPassword = Rms.strRmsPassword;
        this.blnIsSaveLandInfo = Rms.blnIsSaveLandInfo;
        this.AutoLogin = Rms.blnIsSava;
      } else {
        this.strLandAccounts = "";
        this.strLandPassword = "";
        this.blnIsSaveLandInfo = false;
        this.AutoLogin = true;
      }
    } else {
      if (Rms.strRmsName != null) {
        this.strLandAccounts = Rms.strRmsName;
        this.strLandPassword = "";
      } else {
        this.strLandAccounts = "";
        this.strLandPassword = "";
      }
      this.blnIsSaveLandInfo = false;
      this.AutoLogin = true;
    }
    this.initPublic();
    this.LoadAccoundPassword();
    this.shtLandRoll = 3;
    this.setButton((byte) 0, (byte) - 1, (byte) 1);
  }

  public void LoadAccoundPassword() {
    Rms.loadID();
    if (Rms.strRmsName != null) {
      this.strLandAccounts = Rms.strRmsName;
      this.strLandPassword = Rms.strRmsPassword;
    }
  }

  private void initPublic() {
    if (this.imgNumber == null) {
      this.imgNumber = ImageManager.CreateImage("accountNum", "loading");
    }
    if (this.sign == null) {
      this.sign = ImageManager.CreateImage("gou", "loading");
    }
    if (this.account == null) {
      this.account = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId(this.account_resource, this.account_resource), this.account_resource, this.account_resource, "loading");
    }
    short _gridtable_X = 12;
    short _gridtable_Y = 44;
    short _gridtable_W = (short)(Macro.SCREEN_WIDTH - (_gridtable_X << 1));
    short _gridtable_H = 58;
    this.gridtable = new GridTable(_gridtable_X, _gridtable_Y, _gridtable_W, _gridtable_H, (short) 2, (short) 2, IDefines.ACCOUNT_GRIDTABLE_ROW_PERCENT, IDefines.ACCOUNT_GRIDTABLE_LIST_PERCENT);
    this.account_frame_width = 56;
    this.account_frame_height = 22;
    this.font_Y = this.gridtable.getCell(1, 1).getCellY() + _gridtable_H + 4;
    this.sign_X = this.gridtable.getCell(1, 1).getCenterX() - (this.account_frame_width >> 1) + (this.account_frame_width >> 1);
    this.up_frame_X = 6;
    this.up_frame_W = (short)(Macro.SCREEN_WIDTH - (this.up_frame_X << 1));
    this.up_frame_H = (short)(this.font_Y + Macro.FONTHEIGHT + 4 - 38);
    this.down_frame_Y = (short)(38 + this.up_frame_H + 4);
    this.down_frame_H = (short)(Macro.SCREEN_HEIGHT - this.down_frame_Y - 31);
    short _choose_Y = (short)(this.down_frame_Y + 4);
    short _choose_W = (short)(Macro.SCREEN_WIDTH - (_gridtable_X << 1));
    short _choose_H = (short)(this.down_frame_H - 8);
    if (_choose_H < 20) {
      _choose_H = 20;
    }
    this.choose_frame_tab = new GridTable(_gridtable_X, _choose_Y, _choose_W, _choose_H, (short) 4, (short) 1, IDefines.ACCOUNT_CHOOSE_ROW_PERCENT, new short[] {
      100
    });
    this.font_array = new short[] {
      2,
      3,
      4,
      5
    };
    this.choose_frame_index_X = _gridtable_X;
    this.choose_frame_index_Y = (short)(this.choose_frame_tab.getCell(1, 1).getCenterY() - 10);
    this.choose_frame_index_W = _choose_W;
    this.choose_frame_index_H = 20;
    this.choose_space = (short)(this.choose_frame_tab.getCell(2, 1).getCenterY() - this.choose_frame_tab.getCell(1, 1).getCenterY());
    this.choose_index = new short[] {
      0,
      0,
      0,
      0,
      1,
      2,
      3
    };
    this.input_text_X = this.gridtable.getCell(1, 2).getCellX() + 2;
    this.input_account_text_Y = this.gridtable.getCell(1, 2).getCenterY() - 7 + 1;
    this.input_password_text_Y = this.gridtable.getCell(2, 2).getCenterY() - 7 + 1;
    this._tempaccountx = this.gridtable.getCell(1, 2).getCellX();
    this._tempaccounty = this.gridtable.getCell(1, 2).getCellY();
    this._temppasswordx = this.gridtable.getCell(2, 2).getCellX();
    this._temppasswordy = this.gridtable.getCell(2, 2).getCellY();
    this._tempw = this.gridtable.getCell(1, 2).getCellW();
    this._tempH = this.gridtable.getCell(1, 2).getCellH();
  }

  public void cleanAccount() {
    this.sign = null;
  }

  private void drawAccountsLand(Graphics g) {
    if (!DCanvas.panOn) {
      if (this.background != null) {
        this.drawLoginBack(g);
      } else {
        this.drawGameBack(g);
      }
    }
    String _acc;
    String _pwd;
    if (this.landState == 4) {
      if (Param.getInstance().Forma_ccount != null && Param.getInstance().Forma_password != null) {
        _acc = Param.getInstance().Forma_ccount;
        _pwd = Param.getInstance().Forma_password;
      } else {
        _acc = getInstance().strLandAccounts;
        _pwd = getInstance().strLandPassword;
      }
    } else {
      _acc = Param.getInstance().accound;
      _pwd = Param.getInstance().password;
    }
    this.skin.draw(this.landState, this.shtLandRoll, _acc, _pwd, this.AutoLogin, REG_HINT);
  }

  private void updateRegister() {
    switch (DCanvas.getInstance().getKeyRelease()) {
    case 2048:
    case 524288:
      this.delInputNumber();
      this.initInput();
      break;
    case 4096:
      this.addTempString();
      --this.shtLandRoll;
      if (this.shtLandRoll < 0) {
        this.shtLandRoll = 1;
      }
      this.initInput();
      break;
    case 8192:
      this.addTempString();
      ++this.shtLandRoll;
      if (this.shtLandRoll > 1) {
        this.shtLandRoll = 0;
      }
      this.initInput();
      break;
    case 65536:
    case 262144:
      if (DCanvas.getInstance().getCanvasState()) {
        DCanvas.getInstance().setCanvasState(false);
        FormDes.getInstance().setLandState(IDefines.STR_ACCOUNT_GAME, (byte) 1);
      } else {
        DCanvas.getInstance().setCanvasState(true);
      }
      break;
    case 131072:
      if (DCanvas.getInstance().getCanvasState()) {
        if (this.twodialog == null) {
          this.setState((byte) 2);
        } else {
          this.twodialog = null;
          this.setButton((byte) 0, (byte) - 1, (byte) 1);
        }
      } else {
        DCanvas.getInstance().setCanvasState(true);
      }
    }
    this.keyOther();
  }

  private void updateLand() {
    switch (DCanvas.getInstance().getKeyRelease()) {
    case 2048:
    case 524288:
      this.delInputNumber();
      this.initInput();
      break;
    case 4096:
      this.addTempString();
      if (this.shtLandRoll >= 0) {
        --this.shtLandRoll;
        if (this.shtLandRoll < 0) {
          this.shtLandRoll = 6;
        }
      }
      this.initInput();
      break;
    case 8192:
      this.addTempString();
      if (this.shtLandRoll < 7) {
        ++this.shtLandRoll;
        if (this.shtLandRoll > 6) {
          this.shtLandRoll = 0;
        }
      }
      this.initInput();
      break;
    case 16384:
      if (this.shtLandRoll > 3) {
        --this.shtLandRoll;
      }
      break;
    case 32768:
      if (this.shtLandRoll > 2) {
        ++this.shtLandRoll;
        if (this.shtLandRoll > 6) {
          this.shtLandRoll = 6;
        }
      }
      break;
    case 65536:
    case 262144:
      if (DCanvas.getInstance().getCanvasState()) {
        this.addTempString();
        switch (this.shtLandRoll) {
        case 0:
        case 1:
          DCanvas.getInstance().setCanvasState(false);
          FormDes.hdFocus = this.shtLandRoll;   // chi mo o vua cham (tai khoan hoac mat khau)
          FormDes.getInstance().setLandState(IDefines.STR_LAND_GAME, (byte) 0);
          return;
        case 2:
          if (this.strLandPassword.length() >= LAND_INPUT_MIN_LENGTH && this.strLandPassword.length() <= LAND_INPUT_MAX_LENGTH) {
            this.blnIsSaveLandInfo = true;
            this.AutoLogin = !this.AutoLogin;
          } else {
            this.setTwoDialog(IDefines.WARM_PASSWORD, (byte) - 1, (byte) 1);
          }
          return;
        case 3:
          if (this.strLandAccounts.length() >= LAND_INPUT_MIN_LENGTH && this.strLandAccounts.length() <= LAND_INPUT_MAX_LENGTH && this.strLandPassword.length() >= LAND_INPUT_MIN_LENGTH && this.strLandPassword.length() <= LAND_INPUT_MAX_LENGTH) {
            this.movesesDebarkation();
          } else {
            this.setTwoDialog(IDefines.WARM, (byte) - 1, (byte) 1);
          }
          return;
        case 4:
          DCanvas.getInstance().setCanvasState(false);
          FormDes.getInstance().setLandState("Đổi mật khẩu", (byte) 4);
          return;
        case 5:
          this.setState((byte) 9);
          return;
        case 6:
          GameControl.getInstance().CreateState((byte) 7);
          DialogUI.getInstance().setDialog((byte) 104, "Bạn có muốn sửa lỗi game và thoát game?", (byte) 2);
        }
      } else {
        DCanvas.getInstance().setCanvasState(true);
      }
      break;
    case 131072:
      if (DCanvas.getInstance().getCanvasState()) {
        if (this.twodialog == null) {
          this.setState((byte) 2);
        } else {
          this.twodialog = null;
          this.setButton((byte) 0, (byte) - 1, (byte) 1);
        }
      } else {
        DCanvas.getInstance().setCanvasState(true);
      }
    }
  }

  private void initAccountSafe() {
    this.initPublic();
    this.font_array = new short[] {
      6,
      7,
      3
    };
    StringBuffer _sb = new StringBuffer();
    _sb.append(IDefines.ACCOUNT_SAFE);
    this.strLandString = StringManager.wenZi(_sb.toString(), this.up_frame_W - Macro.FONTW);
    this.shtLandRoll = 0;
    this.setButton((byte) 0, (byte) - 1, (byte) 1);
  }

  private void drawAccountSafe(Graphics g) {
    this.drawGameBack(g);
    this.drawTitleBox(g, "Bảo mật tài khoản");
    DrawBase.drawBox(this.up_frame_X, 38, this.up_frame_W, this.up_frame_H, new int[] {
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_PANEL_DARK
      },
      true);
    StringManager.drawWordMove(g, this.strLandString, this.up_frame_X + 4, 38 + Macro.FONTHEIGHT, this.up_frame_H - (Macro.FONTHEIGHT >> 1), 16762434, 20);
    DrawBase.drawBox(this.up_frame_X, this.down_frame_Y, this.up_frame_W, this.down_frame_H, new int[] {
        IDefines.UI_THEME_BACKGROUND,
        IDefines.UI_THEME_PANEL_DARK,
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_PANEL
      },
      true);
    LayoutStyle.getInstance().drawSelectBox(this.choose_frame_index_X, this.choose_frame_index_Y + this.choose_space * this.shtLandRoll, this.choose_frame_index_W, this.choose_frame_index_H);
    for (int i = 1; i <= 3; ++i) {
      this.account.drawAnimationFrame(g, this.font_array[i - 1], 0, this.choose_frame_tab.getCell(i, 1).getCenterX(), this.choose_frame_tab.getCell(i, 1).getCenterY());
    }
  }

  private void updateAccountSafe() {
    switch (DCanvas.getInstance().getKeyRelease()) {
    case 4096:
      --this.shtLandRoll;
      if (this.shtLandRoll < 0) {
        this.shtLandRoll = 2;
      }
      break;
    case 8192:
      ++this.shtLandRoll;
      if (this.shtLandRoll > 2) {
        this.shtLandRoll = 0;
      }
      break;
    case 65536:
    case 262144:
      if (DCanvas.getInstance().getCanvasState()) {
        switch (this.shtLandRoll) {
        case 0:
          DCanvas.getInstance().setCanvasState(false);
          FormDes.getInstance().setLandState(IDefines.STR_BINDING_NUMBER, (byte) 2);
          return;
        case 1:
          DCanvas.getInstance().setCanvasState(false);
          FormDes.getInstance().setLandState(IDefines.STR_RETRIEVE_PASSWORD, (byte) 3);
          return;
        case 2:
          DCanvas.getInstance().setCanvasState(false);
          FormDes.getInstance().setLandState(IDefines.STR_MODIFICATION_PASSWORD, (byte) 4);
        }
      } else {
        DCanvas.getInstance().setCanvasState(true);
      }
      break;
    case 131072:
      if (DCanvas.getInstance().getCanvasState()) {
        this.setState((byte) 2);
      } else {
        DCanvas.getInstance().setCanvasState(true);
      }
    }
  }

  private void initServerList() {
    Macro.ServerStateFont = IDefines.SERVER_UI_SERVER_SATATE;
    this.ServiseLisetLength = (short) Macro.strsServerList.length;
    short listStartX = 28;
    short listStartY = 50;
    short listWidth = (short)(Macro.SCREEN_WIDTH - (listStartX << 1));
    this.listHeight = (short)(this.ServiseLisetLength * (Macro.FONTHEIGHT + 6));
    this.ServiseLiset_Percent = new short[this.ServiseLisetLength];
    for (short i = 0; i < this.ServiseLisetLength; ++i) {
      this.ServiseLiset_Percent[i] = (short)(100 / this.ServiseLisetLength);
    }
    this.gridtable = new GridTable(listStartX, listStartY, listWidth, this.listHeight, this.ServiseLisetLength, (short) 1, this.ServiseLiset_Percent, new short[] {
      100
    });
    this.shtMenuMoveLength = this.ServiseLisetLength;
    this.shtLandRoll = 0;
    this.bytMaxH = (byte)((Macro.SCREEN_HEIGHT - 38 - 12 - 31) / (Macro.FONTHEIGHT + 6));
    this.setButton((byte) 0, (byte) - 1, (byte) 1);
  }

  private void drawServerList(Graphics g) {
    DCanvas.getInstance().drawTileTextBG(g, "Lựa chọn Server");
    DrawBase.setClip(12, 44, Macro.SCREEN_WIDTH - 24, Macro.SCREEN_HEIGHT - 38 - 31 - 12);
    int _max = this.bytMaxH;
    short _tempMovegun = this.shtLandRoll;
    if (_max > this.shtMenuMoveLength) {
      _max = this.shtMenuMoveLength;
      _tempMovegun = 0;
    }
    int i;
    for (i = 0; i < _max; ++i) {
      DrawBase.drawBox(this.gridtable.getCell(i + 1, 1).getCellX(), this.gridtable.getCell(i + 1, 1).getCellY(), this.gridtable.getCell(i + 1, 1).getCellW(), this.gridtable.getCell(i + 1, 1).getCellH() - 2, new int[] {
          IDefines.UI_THEME_PANEL_DARK,
          i == this.shtLandMove ? IDefines.UI_THEME_GOLD : IDefines.UI_THEME_PANEL
        },
        true);
      int _frontcolour;
      int _backcolour;
      if (Macro.blnServerList[i + _tempMovegun]) {
        _frontcolour = 5006916;
        _backcolour = 4642587;
      } else {
        _frontcolour = 8288376;
        _backcolour = 13092807;
      }
      StringManager.drawShadowWord(g, Macro.strsServerList[i + _tempMovegun], this.gridtable.getCell(i + 1, 1).getCellX() + 8, this.gridtable.getCell(i + 1, 1).getCellY() + 3, _backcolour, _frontcolour, 20);
      if (Macro.ServerState[i + _tempMovegun] == 1 && Macro.blnServerList[i + _tempMovegun]) {
        this.ServiseStateFontColour = IDefines.SERVER_UI_SERVER_SATATE_FONT_COLOUR[0];
        StringManager.drawMarginateString2(g, 0x2A1A08, this.ServiseStateFontColour, Macro.ServerStateFont[0], this.gridtable.getCell(i + 1, 1).getCellX() + this.gridtable.getCell(i + 1, 1).getCellW() - 8, this.gridtable.getCell(i + 1, 1).getCellY() + 3, 24);
      } else if (Macro.ServerState[i + _tempMovegun] == 2 && Macro.blnServerList[i + _tempMovegun]) {
        this.ServiseStateFontColour = IDefines.SERVER_UI_SERVER_SATATE_FONT_COLOUR[1];
        StringManager.drawMarginateString2(g, 0x2A1A08, this.ServiseStateFontColour, Macro.ServerStateFont[1], this.gridtable.getCell(i + 1, 1).getCellX() + this.gridtable.getCell(i + 1, 1).getCellW() - 8, this.gridtable.getCell(i + 1, 1).getCellY() + 3, 24);
      } else if (Macro.ServerState[i + _tempMovegun] == 3 && Macro.blnServerList[i + _tempMovegun]) {
        this.ServiseStateFontColour = IDefines.SERVER_UI_SERVER_SATATE_FONT_COLOUR[2];
        StringManager.drawMarginateString2(g, 0x2A1A08, this.ServiseStateFontColour, Macro.ServerStateFont[2], this.gridtable.getCell(i + 1, 1).getCellX() + this.gridtable.getCell(i + 1, 1).getCellW() - 8, this.gridtable.getCell(i + 1, 1).getCellY() + 3, 24);
      }
    }
    i = 12 + Macro.SCREEN_WIDTH - 24 - 8;
    int _fonty = 44;
    int _frameh = Macro.SCREEN_HEIGHT - 38 - 31 - 12;
    DCanvas.getInstance().setOptionSpoolr(g, i, _fonty, _fonty + _frameh, 1, this.shtMenuMoveLength - this.bytMaxH + 1, this.shtLandRoll, false);
    DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
  }

  private void updateServerList() {
    switch (DCanvas.getInstance().getKeyRelease()) {
    case 4096:
      if (this.shtLandMove > 0) {
        --this.shtLandMove;
      } else if (this.shtLandRoll > 0) {
        --this.shtLandRoll;
      }
      break;
    case 8192:
      if (this.shtLandMove < (Macro.blnServerList.length > this.bytMaxH ? this.bytMaxH : Macro.blnServerList.length) - 1) {
        ++this.shtLandMove;
      } else if (this.shtLandRoll < this.ServiseLisetLength - this.bytMaxH) {
        ++this.shtLandRoll;
      }
      break;
    case 65536:
    case 262144:
      if (Macro.blnServerList[this.shtLandMove + this.shtLandRoll]) {
        DCanvas.getInstance().setNetLoad(true);
        this.setTwoDialog(STRING_WORD_SERVER_LAND, (byte) - 1, (byte) - 1);
        if (Macro.bytsServerPalce == null) {
          Macro.bytsServerPalce = new byte[2];
        }
        Macro.bytsServerPalce[0] = (byte) this.shtLandMove;
        Macro.bytsServerPalce[1] = (byte) this.shtLandRoll;
        Macro.RELOAD_Server_ID = Macro.shtsServerList[this.shtLandMove + this.shtLandRoll];
        Rms.saveServiseID(Macro.RELOAD_Server_ID);
        NetSend.getInstance().sendSelectServer(Macro.shtsServerList[this.shtLandMove + this.shtLandRoll]);
      } else {
        this.setTwoDialog(STRING_WORD_SERVER_CLOSE, (byte) - 1, (byte) 1);
        this.setButton((byte) 0, (byte) - 1, (byte) 1);
      }
      break;
    case 131072:
      if (this.twodialog == null) {
        this.setState((byte) 2);
        GameControl.getInstance().stopNet();
      } else {
        this.twodialog = null;
      }
    }
  }

  private void drawInput(Graphics g, String str, int x, int y, int w, int h) {
    this.drawInputNum(g, str, x + 2, y + 4);
  }

  private void drawInputNum(Graphics g, String _str, int _x, int _y) {
    StringBuffer sb = new StringBuffer(_str);
    for (int i = 0; i < sb.length(); ++i) {
      int c = sb.charAt(i) - 48;
      if (c >= 49) {
        c -= 39;
      }
      DrawBase.drawRegion(this.imgNumber, _x, _y, c * 8, 0, 8, 15, 0, 20);
      _x += 9;
    }
  }

  public void updataInfo() {
    if (orplayerCreat != null) {
      orplayerCreat.bytCountry = (byte)(this.bytCountryIndex + 1);
      orplayerCreat.bytIsMale = (byte)(this.bytSexIndex + 1);
      orplayerCreat.bytOccupation = (byte)(this.bytOccupation + 1);
      DCanvas.getInstance().setCreateRole(orplayerCreat);
      DCanvas.getInstance().setFoundationRole(orplayerCreat);
      orplayerCreat.setRoleAnimation(true);
    }
    this.OCCUPATION = this.bytCountryIndex == 0 ? ORole.getOccName((byte)(this.bytOccupation + 1)) : ORole.getOccName((byte)(this.bytOccupation + 1));
    if (this.bytOccupation == 1) {
      this.OCCUPATIONTwo = this.bytCountryIndex == 0 ? ORole.getOccName(this.bytOccupation) : ORole.getOccName((byte)(this.bytOccupation + 1));
    }
    this.STRING_CUE_LONGKUANG = "Môn Phái " + this.OCCUPATION + " : được mệnh danh là anh hùng bất bại. Sức mạnh tiềm tàng cùng lòng quả cảm của mình, " + this.OCCUPATION + " luôn khiến đối phương phải cúi đầu nể phục. Và vô cùng ranh mãnh tận dụng cơ hội và nhanh chóng phát hiện điểm yếu của đối phương để tìm kiếm chiến thắng cho mình. Không phô trương sức mạnh, rất thầm lặng nhưng dấu ấn mà " + this.OCCUPATION + " để lại mỗi trận chiến luôn khiến đối thủ phải dè chừng. \nVũ khí của " + this.OCCUPATION + " : Chùy và Kiếm";
    this.STRING_CUE_YONGAN = "Môn Phái " + this.OCCUPATIONTwo + " : đại diện cho những chiến binh thầm lặng nhưng vô cùng ngoan cường. Hay còn được mệnh danh là những nhà trinh thám đại tài, cực kỳ nhanh nhạy khi sử dụng mưu lược trong các trận chiến. Và vô cùng ranh mãnh tận dụng cơ hội và nhanh chóng phát hiện điểm yếu của đối phương để tìm kiếm chiến thắng cho mình. Không phô trương sức mạnh, rất thầm lặng nhưng dấu ấn mà " + this.OCCUPATIONTwo + " để lại mỗi trận chiến luôn khiến đối thủ phải dè chừng.\nVũ khí của " + this.OCCUPATIONTwo + " : Chủy và Cung";
    this.STRING_CUE_LONGSHI = "Môn Phái " + this.OCCUPATION + " : với vốn kiến thức uyên thâm về những tinh linh tự nhiên, " + this.OCCUPATION + " đã học cách chế ngự quyền năng để tăng cường pháp lực cũng như năng lực tấn công mạnh mẽ nhất. Trong mỗi trận chiến, sự nhạy bén cũng như khả năng quan sát tốt của mình, " + this.OCCUPATION + " luôn là cơn ác mộng cho bất cứ đối thủ nào.\nVũ khí của " + this.OCCUPATION + " : Trượng và Kiếm(Ma)";
    this.STRING_CUE_TIANYING = "Môn Phái " + this.OCCUPATION + " : vượt qua mọi áp đặt cho sinh mệnh con người, những " + this.OCCUPATION + " của Long Tinh đã ngộ ra được sức mạnh của ma pháp. Dựa trên sự hiểu biết của mình, " + this.OCCUPATION + " đã biến quyền năng của ma pháp để tăng cường sức mạnh và thay đổi sinh mệnh. Thậm chí, các " + this.OCCUPATION + " còn có khả năng cải tử hoàn đồng đến kinh ngạc, Chính vì vậy, khi một " + this.OCCUPATION + " lâm trận, các đối thủ hãy dè chừng bởi chỉ trong thoáng chốc, họ đã biến điều không thể thành có thể.\nVũ khí của " + this.OCCUPATION + " : Trượng và Chùy(Ma)";
    this.STRING_CUE_HIENGIA = "Môn Phái " + this.OCCUPATION + " : Đây là môn phái mới xuất hiện tại Long Tinh. " + this.OCCUPATION + " đã ngộ ra được sức mạnh của ma pháp. Dựa trên sự hiểu biết của mình, " + this.OCCUPATION + " đã biến quyền năng của ma pháp để tăng cường sức mạnh và thay đổi sinh mệnh. Thậm chí, các " + this.OCCUPATION + " còn có khả năng thiên biến vạn hóa về tốc độ và sát thương, Chính vì vậy, một khi " + this.OCCUPATION + " lâm trận, các đối thủ hãy dè chừng bởi chỉ trong thoáng chốc, họ đã biến điều không thể thành có thể.\nVũ khí của " + this.OCCUPATION + " : Quạt";
    if (this.bytReelMove == 0) {
      this.strLandString = StringManager.wenZi("Chạm vào ô Tên (hoặc phím 0) để đặt tên nhân vật", this._tectW - 6);
    } else if (this.bytReelMove == 1) {
      if (this.bytCountryIndex == 0) {
        this.strLandString = StringManager.wenZi(STRING_CUE_LONGSHAN, this._tectW - 3);
      } else {
        this.strLandString = StringManager.wenZi(STRING_CUE_HEMUDU, this._tectW - 3);
      }
    } else if (this.bytReelMove == 2) {
      this.strLandString = StringManager.wenZi(IDefines.CREATE_SEX_DESCRIBE, this._tectW);
    } else if (this.bytReelMove == 3) {
      if (this.bytOccupation == 0) {
        this.strLandString = StringManager.wenZi(this.STRING_CUE_LONGKUANG, this._tectW);
      } else if (this.bytOccupation == 1) {
        this.strLandString = StringManager.wenZi(this.STRING_CUE_YONGAN, this._tectW);
      } else if (this.bytOccupation == 2) {
        this.strLandString = StringManager.wenZi(this.STRING_CUE_LONGSHI, this._tectW);
      } else if (this.bytOccupation == 3) {
        this.strLandString = StringManager.wenZi(this.STRING_CUE_TIANYING, this._tectW);
      } else {
        this.strLandString = StringManager.wenZi(this.STRING_CUE_HIENGIA, this._tectW);
      }

    }
    if (this.strLandString != null) {
      StringManager.resetWordMoveTimer();
    }
  }

  private void initFoundRole() {
    int _id = 0;
    String _name = "";
    short _level = 0;
    byte _isMale = (byte) Common.getRandom(1, 2);
    byte _place = 0;
    byte _vocationDesc = (byte) Common.getRandom(1, 5);
    byte _Country = (byte) Common.getRandom(1, 2);
    orplayerCreat = new ORPlayer();
    this.newRoleList(orplayerCreat, _id, _name, _vocationDesc, _level, _isMale, _place, _Country);
    DCanvas.getInstance().setCreateRole(orplayerCreat);
    DCanvas.getInstance().setFoundationRole(orplayerCreat);
    this.strLandString = null;
    this.bytReelMove = 0;
    this.bytDialogData[1] = 0;
    this.bytDialogData[2] = 0;
    this.bytDialogData[3] = 0;
    this.bytCountryIndex = (byte)(orplayerCreat.bytCountry - 1);
    this.bytSexIndex = (byte)(orplayerCreat.bytIsMale - 1);
    this.bytOccupation = (byte)(orplayerCreat.bytOccupation - 1);
    this.setButton((byte) 2, (byte) - 1, (byte) 1);
    orplayerCreat.pushTask((byte) 0, (byte) 2, (byte) 1);
    orplayerCreat.roleTaskAction(0);
    this.Ifkey = true;
    this.char_script = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId(this.font_resource, this.font_resource), this.font_resource, this.font_resource, "loading");
    this.triangle = new QSprite[2];
    int i;
    for (i = 0; i < this.triangle.length; ++i) {
      this.triangle[i] = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId(this.triangle_resource, String.valueOf(i)), this.triangle_resource, this.triangle_resource, "loading");
    }
    this.triangle[0].setAnimation(1);
    this.triangle[1].setAnimation(3);
    this.char_index = new short[] {
      0,
      0,
      0,
      1,
      0,
      2,
      0,
      3
    };
    this.font_index = new short[] {
      2,
      4,
      6,
      8
    };
    this.gridtable_array = new short[] {
      4,
      6,
      8
    };
    this.bytReelMove = 0;
    this.createrole_rowpercent = new short[8];
    for (i = 0; i < 8; ++i) {
      this.createrole_rowpercent[i] = 12;
    }
    short _framex = (short)((Macro.SCREEN_WIDTH >> 1) - Macro.FONTW);
    short _framey = 44;
    short _framew = (short)(Macro.SCREEN_WIDTH - ((Macro.SCREEN_WIDTH >> 1) - Macro.FONTW) - 12 - 2);
    short _frameh = (short)(Macro.FONTHEIGHT * 8);
    this.gridtable = new GridTable(_framex, _framey, _framew, _frameh, (short) 8, (short) 1, this.createrole_rowpercent, new short[] {
      100
    });
    this.gridtable_width = this.gridtable.getCell(1, 1).getCellW();
    this.gridtable_height = this.gridtable.getCell(1, 1).getCellH();
    this.role_framex = 16;
    this.role_framey = this.gridtable.getCell(1, 1).getCenterY();
    this.role_framew = (short)(Macro.SCREEN_WIDTH - _framew - 24 - this.role_framex);
    this.role_frameh = (short)(this.gridtable.getCell(8, 1).getCenterY() - this.role_framey);
    this._textH = Macro.SCREEN_HEIGHT - 31 - 8 - (this.gridtable.getCell(8, 1).getCellY() + this.gridtable.getCell(8, 1).getCellH() + 8);
    this._tectW = this.gridtable.getCell(8, 1).getCellX() + this.gridtable.getCell(8, 1).getCellW() - 12 - 4;
    this._textY = this.gridtable.getCell(8, 1).getCellY() + this.gridtable.getCell(8, 1).getCellH() + 8;
    this.bytCountryIndex = (byte) Common.getRandom(0, 2);
    this.bytSexIndex = (byte) Common.getRandom(0, 2);
    this.bytOccupation = (byte) Common.getRandom(0, 4);
    this.updataInfo();
  }

  private void cleanCreadRoleDate() {
    this.char_script = null;
    this.triangle = null;
    this.char_index = null;
    this.font_index = null;
    this.gridtable_array = null;
    this.createrole_rowpercent = null;
    this.strLandString = null;
    this.role_framex = 0;
    this.role_framey = 0;
    this.role_frameh = 0;
    this.role_framew = 0;
    this._textH = 0;
    this._tectW = 0;
    this._textY = 0;
    getInstance().strName = "";
  }

  private void drawFoundRole(Graphics g) {
    DCanvas.getInstance().drawTileTextBG(g, "Tạo Nhân Vật");
    DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT - 38);
    DrawBase.drawBox(this.gridtable.getCell(1, 1).getCellX(), this.gridtable.getCell(1, 1).getCellY(), this.gridtable.getCell(1, 1).getCellW(), this.gridtable.getCell(1, 1).getCellH() * 8 + 4, new int[] {
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_PANEL_DARK
      },
      true);
    int i;
    for (i = 1; i <= 8; ++i) {
      if (i % 2 == 0) {
        DrawBase.drawBox(this.gridtable.getCell(i, 1).getCellX() + 2, this.gridtable.getCell(i, 1).getCellY(), this.gridtable.getCell(i, 1).getCellW() - 4, this.gridtable.getCell(i, 1).getCellH(), new int[] {
            IDefines.UI_THEME_PANEL_DARK,
            IDefines.UI_THEME_PANEL
          },
          true);
        if (i != 2) {
          this.triangle[0].drawAnimationFrame(g, 0, 0, this.gridtable.getCell(i, 1).getCellX() + 2 + this.triangle_widht, this.gridtable.getCell(i, 1).getCellY() + (this.triangle_height >> 1));
          this.triangle[0].drawAnimationFrame(g, 2, 0, this.gridtable.getCell(i, 1).getCellX() + this.gridtable.getCell(i, 1).getCellW() - this.triangle_widht - 2, this.gridtable.getCell(i, 1).getCellY() + (this.triangle_height >> 1));
        }
      } else if (i % 2 == 1) {
        // nhan chu that thay cho anh chu cu (anh "Giới t ính" bi vo dau/khoang cach)
        DrawBase.drawString(i == 1 ? "Tên" : i == 3 ? "Tộc" : i == 5 ? "Giới tính" : "Phái", this.gridtable.getCell(i, 1).getCellX() + 4, this.gridtable.getCell(i, 1).getCellY() + 1, IDefines.UI_THEME_GOLD, 20);
      }
      if (i == 2) {
        DrawBase.DrawString(this.strName, this.gridtable.getCell(i, 1).getCellX(), this.gridtable.getCell(i, 1).getCellY(), this.gridtable.getCell(i, 1).getCenterX(), this.gridtable.getCell(i, 1).getCenterY(), this.gridtable.getCell(i, 1).getCellW(), this.gridtable.getCell(i, 1).getCellH(), (short) 0, TEXT_COLOR);
      } else if (i == 4) {
        DrawBase.drawString(this.bytCountryIndex + 1 + "/2", this.gridtable.getCell(i - 1, 1).getCellX() + this.gridtable.getCell(i - 1, 1).getCellW(), this.gridtable.getCell(i - 1, 1).getCellY(), TEXT_COLOR, 24);
        DrawBase.DrawString(this.bytCountryIndex == 0 ? "Truyền Nhân Rồng" : "Ác Ma", this.gridtable.getCell(i, 1).getCellX(), this.gridtable.getCell(i, 1).getCellY(), this.gridtable.getCell(i, 1).getCenterX(), this.gridtable.getCell(i, 1).getCenterY(), this.gridtable.getCell(i, 1).getCellW(), this.gridtable.getCell(i, 1).getCellH(), (short) 0, TEXT_COLOR);
      } else if (i == 6) {
        DrawBase.drawString(this.bytSexIndex + 1 + "/2", this.gridtable.getCell(i - 1, 1).getCellX() + this.gridtable.getCell(i - 1, 1).getCellW(), this.gridtable.getCell(i - 1, 1).getCellY(), TEXT_COLOR, 24);
        DrawBase.DrawString(this.bytSexIndex == 0 ? "Nam" : "Nữ", this.gridtable.getCell(i, 1).getCellX(), this.gridtable.getCell(i, 1).getCellY(), this.gridtable.getCell(i, 1).getCenterX(), this.gridtable.getCell(i, 1).getCenterY(), this.gridtable.getCell(i, 1).getCellW(), this.gridtable.getCell(i, 1).getCellH(), (short) 0, TEXT_COLOR);
      } else if (i == 8) {
        DrawBase.drawString(this.bytOccupation + 1 + "/5", this.gridtable.getCell(i - 1, 1).getCellX() + this.gridtable.getCell(i - 1, 1).getCellW(), this.gridtable.getCell(i - 1, 1).getCellY(), TEXT_COLOR, 24);
        DrawBase.DrawString(this.bytCountryIndex == 0 ? ORole.getOccName((byte)(this.bytOccupation + 1)) : ORole.getOccName((byte)(this.bytOccupation + 1)), this.gridtable.getCell(i, 1).getCellX(), this.gridtable.getCell(i, 1).getCellY(), this.gridtable.getCell(i, 1).getCenterX(), this.gridtable.getCell(i, 1).getCenterY(), this.gridtable.getCell(i, 1).getCellW(), this.gridtable.getCell(i, 1).getCellH(), (short) 0, TEXT_COLOR);
      }
    }
    for (i = 0; i < 4; ++i) {
      if (this.bytReelMove == i) {
        DrawBase.drawBox(this.gridtable.getCell(this.font_index[this.bytReelMove], 1).getCellX() + 2, this.gridtable.getCell(this.font_index[this.bytReelMove], 1).getCellY(), this.gridtable.getCell(this.font_index[this.bytReelMove], 1).getCellW() - 4, this.gridtable.getCell(this.font_index[this.bytReelMove], 1).getCellH(), new int[] {
            16770048
          },
          false);
        if (i != 0) {
          this.triangle[0].drawAnimation(g, this.gridtable.getCell(this.font_index[this.bytReelMove], 1).getCellX() + 2 + this.triangle_widht, this.gridtable.getCell(this.font_index[this.bytReelMove], 1).getCellY() + (this.triangle_height >> 1));
          this.triangle[1].drawAnimation(g, this.gridtable.getCell(this.font_index[this.bytReelMove], 1).getCellX() + this.gridtable.getCell(this.font_index[this.bytReelMove], 1).getCellW() - this.triangle_widht - 2, this.gridtable.getCell(this.font_index[this.bytReelMove], 1).getCellY() + (this.triangle_height >> 1));
        }
      }
    }
    DrawBase.drawBox(this.role_framex, this.role_framey, this.role_framew, this.role_frameh, new int[] {
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_PANEL_DARK
      },
      true);
    if (orplayerCreat != null) {
      orplayerCreat.draw(g, this.role_framex + (this.role_framew >> 1), this.role_framey + (this.role_frameh >> 1) + (this.role_frameh >> 2));
    }
    DrawBase.drawBox(this.role_framex - 1, this._textY, this._tectW, this._textH, new int[] {
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_PANEL_DARK
      },
      true);
    StringManager.drawWordMove(g, this.strLandString, this.role_framex + 2, this._textY, this._textH - 8, 16762434, 20);
    DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
  }

  private void updateFoundRole() {
    if (orplayerCreat != null) {
      orplayerCreat.update();
    }
    if (this.Ifkey) {
      switch (DCanvas.getInstance().getKeyRelease()) {
      case 1:
        DCanvas.getInstance().setCanvasState(false);
        FormDes.getInstance().showForm((byte) 19);
        break;
      case 4096:
        if (this.bytReelMove > 0) {
          --this.bytReelMove;
        }
        this.updataInfo();
        break;
      case 8192:
        if (this.bytReelMove < 3) {
          ++this.bytReelMove;
        }
        this.updataInfo();
        break;
      case 16384:
        if (this.bytReelMove == 1) {
          --this.bytCountryIndex;
          if (this.bytCountryIndex < 0) {
            this.bytCountryIndex = 1;
          }
        } else if (this.bytReelMove == 2) {
          --this.bytSexIndex;
          if (this.bytSexIndex < 0) {
            this.bytSexIndex = 1;
          }
        } else if (this.bytReelMove == 3) {
          --this.bytOccupation;
          if (this.bytOccupation < 0) {
            this.bytOccupation = 4;
          }
        }
        this.updataInfo();
        break;
      case 32768:
        if (this.bytReelMove == 1) {
          ++this.bytCountryIndex;
          if (this.bytCountryIndex > 1) {
            this.bytCountryIndex = 0;
          }
        } else if (this.bytReelMove == 2) {
          ++this.bytSexIndex;
          if (this.bytSexIndex > 1) {
            this.bytSexIndex = 0;
          }
        } else if (this.bytReelMove == 3) {
          ++this.bytOccupation;
          if (this.bytOccupation > 4) {
            this.bytOccupation = 0;
          }
        }
        this.updataInfo();
      }
    }
    switch (DCanvas.getInstance().getKeyRelease()) {
    case 65536:
      if (this.twodialog == null) {
        if (DCanvas.getInstance().getCanvasState()) {
          if (this.bytReelMove == 0) {
            if (this.strName.equals("")) {
              DCanvas.getInstance().setCanvasState(false);
              FormDes.getInstance().showForm((byte) 19);
            } else {
              NetSend.getInstance().sendClientStep((byte) 6);
              NetSend.getInstance().sendNewRole(this.strName, this.bytCountryIndex, this.bytOccupation, this.bytSexIndex, getInstance().bytDialogData[0]);
              DCanvas.getInstance().setNetLoad(true);
              getInstance().getClass();
              this.setTwoDialog(STRING_WORD_FOUND_ROLE, (byte) - 1, (byte) - 1);
            }
          } else if (this.bytReelMove == 1 || this.bytReelMove == 2 || this.bytReelMove == 3) {
            if (this.strName.equals("")) {
              this.Ifkey = false;
              getInstance().getClass();
              this.setTwoDialog(STRING_WORD_NONE_ROLE_NAME, (byte) 0, (byte) 1);
            } else {
              NetSend.getInstance().sendClientStep((byte) 6);
              NetSend.getInstance().sendNewRole(this.strName, this.bytCountryIndex, this.bytOccupation, this.bytSexIndex, getInstance().bytDialogData[0]);
              DCanvas.getInstance().setNetLoad(true);
              getInstance().getClass();
              this.setTwoDialog(STRING_WORD_FOUND_ROLE, (byte) - 1, (byte) - 1);
            }
          }
        } else {
          DCanvas.getInstance().setCanvasState(true);
        }
      } else if (DCanvas.getInstance().getCanvasState()) {
        this.Ifkey = true;
        this.twodialog = null;
        DCanvas.getInstance().setNetLoad(false);
        DCanvas.getInstance().setCanvasState(false);
        FormDes.getInstance().showForm((byte) 19);
        this.switchStateAndMemoryControl((byte) 11);
        this.setButton((byte) 2, (byte) - 1, (byte) 1);
      } else {
        DCanvas.getInstance().setCanvasState(true);
      }
      break;
    case 131072:
      if (DCanvas.getInstance().getCanvasState()) {
        if (this.twodialog == null) {
          this.setState((byte) 10);
        } else {
          this.Ifkey = true;
          this.twodialog = null;
          this.setButton((byte) 2, (byte) - 1, (byte) 1);
        }
      } else {
        DCanvas.getInstance().setCanvasState(true);
      }
      break;
    case 262144:
      if (this.bytReelMove == 0) {
        DCanvas.getInstance().setCanvasState(false);
        FormDes.getInstance().showForm((byte) 19);
      }
    }
  }

  private void logicReel(int _time) {
    if (this.strLandString != null && this.strLandString.length * Macro.FONTHEIGHT > this.shtRoleFoundWordH) {
      if (this.intTimer > 0) {
        this.intTimer -= _time;
      } else {
        --this.shtRoleWordY;
        if (-this.shtRoleWordY >= this.shtRoleFoundWordH + (this.strLandString.length * Macro.FONTHEIGHT - this.shtRoleFoundWordH)) {
          this.shtRoleWordY = this.shtRoleFoundWordH;
        }
      }
    }
  }

  public void addFream() {
    this.bytAcrossType = 0;
    this.blnRockFlash = false;
    this.shtRockFlashY = 0;
    this.shtCloudFlashY = 0;
    this.bytRockFlashType = 0;
    this.blnIsLogic = false;
    if ((ORPlayer) this.hPlayerList.get(new Integer(Rms.bytPlace)) != null) {
      this.shtLandMove = Rms.bytPlace;
    } else {
      byte[] _byt = (byte[]) null;
      if (Rms.bytPlace == 0) {
        _byt = new byte[] {
          1,
          2
        };
      } else if (Rms.bytPlace == 1) {
        _byt = new byte[] {
          0,
          2
        };
      } else {
        _byt = new byte[] {
          0,
          1
        };
      }
      byte _index = 0;
      for (byte i = 0; i < _byt.length; ++i) {
        if (this.hPlayerList.containsKey(new Integer(_byt[i]))) {
          this.shtLandMove = _byt[i];
          _index = -1;
          break;
        }
      }
      if (_index == 0) {
        this.shtLandMove = 0;
      }
    }
  }

  private void clearFream() {
    this.hPlayerList = null;
  }

  private void flashRock() {
    if (this.bytRockFlashType == 5) {
      this.bytRockFlashType = 0;
      this.shtRockFlashY = 0;
      this.shtCloudFlashY = 0;
      this.blnRockFlash = false;
    } else if (this.bytRockFlashType == 0) {
      ++this.shtRockFlashY;
      ++this.shtCloudFlashY;
      if (this.shtRockFlashY == 1) {
        ++this.shtCloudFlashY;
      }
      if (this.shtRockFlashY == 3) {
        this.bytRockFlashType = 1;
      }
    } else if (this.bytRockFlashType == 1) {
      this.bytRockFlashType = 2;
      this.shtRockFlashY = (short)(this.shtRockFlashY - 4);
      this.shtCloudFlashY = (short)(this.shtCloudFlashY - 3);
    } else if (this.bytRockFlashType == 2) {
      this.bytRockFlashType = 3;
      --this.shtRockFlashY;
      --this.shtCloudFlashY;
    } else if (this.bytRockFlashType == 3) {
      this.bytRockFlashType = 4;
      --this.shtCloudFlashY;
    } else if (this.bytRockFlashType == 4) {
      this.bytRockFlashType = 5;
      ++this.shtRockFlashY;
      ++this.shtCloudFlashY;
    }
  }

  private void initSelectRole() {
    this.cleanCreadRoleDate();
    if (this.imgLand1 == null) {
      this.imgLand1 = ImageManager.CreateImage("role_land1", "loading");
    }
    if (this.imgLand2 == null) {
      this.imgLand2 = ImageManager.CreateImage("role_land2", "loading");
    }
  }

  private void drawSelectRole(Graphics g) {
    this.drawGameBack(g);
    this.drawTitleBox(g, "Chọn nhân vật");
    short col_count = 1;
    short row_count = 3;
    this.gridTable = new GridTable((short) 0, (short) 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, row_count, col_count, new short[] {
        14,
        76,
        10
      },
      new short[] {
        100
      });
    int off_x = 8;
    short box_x = (short)(this.gridTable.getCell(2, 1).getCellX() + off_x);
    short box_y = this.gridTable.getCell(2, 1).getCellY();
    short box_w = (short)(this.gridTable.getCell(2, 1).getCellW() - 2 * off_x);
    short box_h = this.gridTable.getCell(2, 1).getCellH();
    DrawBase.drawBox(box_x, box_y, box_w, box_h, new int[] {
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_WINE,
        IDefines.UI_THEME_PANEL,
        IDefines.UI_THEME_BACKGROUND
      },
      true);
    col_count = 5;
    row_count = 2;
    this.gridTable_row2_col1_Table = new GridTable(box_x, box_y, box_w, box_h, row_count, col_count, new short[] {
        50,
        50
      },
      new short[] {
        2,
        32,
        32,
        32,
        2
      });
    short rolebox_w = (short)(this.gridTable_row2_col1_Table.getCell(1, 2).getCellW() * 90 / 100);
    short rolebox_h = (short)(this.gridTable_row2_col1_Table.getCell(1, 2).getCellH() * 70 / 100);
    short rolebox_x = (short)(this.gridTable_row2_col1_Table.getCell(1, 2).getCellX() + (this.gridTable_row2_col1_Table.getCell(1, 2).getCellW() - rolebox_w) / 2);
    short rolebox_y = (short)(this.gridTable_row2_col1_Table.getCell(1, 2).getCellY() + (this.gridTable_row2_col1_Table.getCell(1, 2).getCellH() - rolebox_h) / 2);
    DrawBase.drawBox(rolebox_x, rolebox_y, rolebox_w, rolebox_h, new int[] {
      this.shtLandMove == 0 ? IDefines.UI_THEME_GOLD : IDefines.UI_THEME_PANEL_LIGHT,
        this.shtLandMove == 0 ? IDefines.UI_THEME_WINE : IDefines.UI_THEME_PANEL
      },
      true);
    rolebox_w = (short)(this.gridTable_row2_col1_Table.getCell(1, 3).getCellW() * 90 / 100);
    rolebox_h = (short)(this.gridTable_row2_col1_Table.getCell(1, 3).getCellH() * 70 / 100);
    rolebox_x = (short)(this.gridTable_row2_col1_Table.getCell(1, 3).getCellX() + (this.gridTable_row2_col1_Table.getCell(1, 3).getCellW() - rolebox_w) / 2);
    rolebox_y = (short)(this.gridTable_row2_col1_Table.getCell(1, 3).getCellY() + (this.gridTable_row2_col1_Table.getCell(1, 3).getCellH() - rolebox_h) / 2);
    DrawBase.drawBox(rolebox_x, rolebox_y, rolebox_w, rolebox_h, new int[] {
      this.shtLandMove == 1 ? IDefines.UI_THEME_GOLD : IDefines.UI_THEME_PANEL_LIGHT,
        this.shtLandMove == 1 ? IDefines.UI_THEME_WINE : IDefines.UI_THEME_PANEL
      },
      true);
    rolebox_w = (short)(this.gridTable_row2_col1_Table.getCell(1, 4).getCellW() * 90 / 100);
    rolebox_h = (short)(this.gridTable_row2_col1_Table.getCell(1, 4).getCellH() * 70 / 100);
    rolebox_x = (short)(this.gridTable_row2_col1_Table.getCell(1, 4).getCellX() + (this.gridTable_row2_col1_Table.getCell(1, 4).getCellW() - rolebox_w) / 2);
    rolebox_y = (short)(this.gridTable_row2_col1_Table.getCell(1, 4).getCellY() + (this.gridTable_row2_col1_Table.getCell(1, 4).getCellH() - rolebox_h) / 2);
    DrawBase.drawBox(rolebox_x, rolebox_y, rolebox_w, rolebox_h, new int[] {
      this.shtLandMove == 2 ? IDefines.UI_THEME_GOLD : IDefines.UI_THEME_PANEL_LIGHT,
        this.shtLandMove == 2 ? IDefines.UI_THEME_WINE : IDefines.UI_THEME_PANEL
      },
      true);
    short roleInfo_w;
    short roleInfo_h;
    for (byte i = 0; i < 3; ++i) {
      ORPlayer _orplayer = (ORPlayer) this.hPlayerList.get(new Integer(i));
      if (_orplayer == null) {
        roleInfo_w = this.gridTable_row2_col1_Table.getCell(1, i + 2).getCenterX();
        roleInfo_h = (short)(this.gridTable_row2_col1_Table.getCell(1, i + 2).getCenterY() + 20);
        if (this.shtLandMove == i) {
          DrawBase.drawImage(this.imgLand1, roleInfo_w - (this.imgLand1.getWidth() >> 1), roleInfo_h - (rolebox_h >> 1) + (this.imgLand1.getHeight() >> 1), 0);
        } else {
          DrawBase.drawImage(this.imgLand2, roleInfo_w - (this.imgLand2.getWidth() >> 1), roleInfo_h - (rolebox_h >> 1) + (this.imgLand2.getHeight() >> 1), 0);
        }
      }
    }
    short roleInfo_x = (short)(this.gridTable_row2_col1_Table.getCell(2, 1).getCellX() + off_x);
    short roleInfo_y = this.gridTable_row2_col1_Table.getCell(2, 1).getCellY();
    roleInfo_w = (short)(this.gridTable_row2_col1_Table.getCell(2, 1).getCellW() + this.gridTable_row2_col1_Table.getCell(2, 2).getCellW() + this.gridTable_row2_col1_Table.getCell(2, 3).getCellW() + this.gridTable_row2_col1_Table.getCell(2, 4).getCellW() + this.gridTable_row2_col1_Table.getCell(2, 5).getCellW() - 2 * off_x);
    roleInfo_h = (short)(this.gridTable_row2_col1_Table.getCell(2, 1).getCellH() - 2 * off_x);
    DrawBase.drawBox(roleInfo_x, roleInfo_y, roleInfo_w, roleInfo_h, new int[] {
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_PANEL_DARK
      },
      true);
    for (byte i = 0; i < 3; ++i) {
      ORPlayer _orplayer = (ORPlayer) this.hPlayerList.get(new Integer(i));
      if (_orplayer != null) {
        _orplayer.shtJudgeX = this.gridTable_row2_col1_Table.getCell(1, i + 2).getCenterX();
        _orplayer.shtJudgeY = (short)(this.gridTable_row2_col1_Table.getCell(1, i + 2).getCenterY() + 20);
        _orplayer.draw(g, _orplayer.shtJudgeX, _orplayer.shtJudgeY);
      }
    }
    ORPlayer _orplayer = (ORPlayer) this.hPlayerList.get(new Integer(this.shtLandMove));
    if (_orplayer != null) {
      g.setColor(IDefines.UI_THEME_TEXT);
      String name = _orplayer.strNickName;
      short level = _orplayer.shtLevel;
      String Occupation = ORole.getVocName(_orplayer.bytOccupation);
      String country = _orplayer.bytCountry == 1 ? "Truyền Nhân Rồng" : "Ác Ma";
      String[] info = new String[] {
        FormDes.STRING_INPUT_NAME,
          MenuUI.STRING_SAY_LV,
          MenuUI.STRING_SAY_JOB,
          MenuUI.STRING_SAY_CLAN
      };
      String[] strinfo = new String[] {
        name,
        "" + level,
        Occupation,
        country
      };
      short textFormrow = 4;
      short textFormlist = 2;
      this.gridTable_row3_col1_Table = new GridTable(roleInfo_x, roleInfo_y, roleInfo_w, roleInfo_h, textFormrow, textFormlist, new short[] {
          25,
          25,
          25,
          25
        },
        new short[] {
          30,
          70
        });
      for (int i = 0; i < info.length; ++i) {
        DrawBase.DrawString(info[i], this.gridTable_row3_col1_Table.getCell(1 + i, 1).getCellX(), this.gridTable_row3_col1_Table.getCell(1 + i, 1).getCellY(), this.gridTable_row3_col1_Table.getCell(1 + i, 1).getCenterX(), this.gridTable_row3_col1_Table.getCell(1 + i, 1).getCenterY(), this.gridTable_row3_col1_Table.getCell(1 + i, 1).getCellW(), this.gridTable_row3_col1_Table.getCell(1 + i, 1).getCellH(), (short) 0, IDefines.UI_THEME_GOLD);
        DrawBase.drawBox(this.gridTable_row3_col1_Table.getCell(1 + i, 2).getCellX(), this.gridTable_row3_col1_Table.getCell(1 + i, 2).getCellY() + 2, this.gridTable_row3_col1_Table.getCell(1, 2).getCellW(), this.gridTable_row3_col1_Table.getCell(1, 2).getCellH() - 4, new int[] {
            IDefines.UI_THEME_PANEL_LIGHT,
            IDefines.UI_THEME_PANEL
          },
          true);
        DrawBase.DrawString(strinfo[i], this.gridTable_row3_col1_Table.getCell(1 + i, 2).getCellX(), this.gridTable_row3_col1_Table.getCell(1 + i, 2).getCellY(), this.gridTable_row3_col1_Table.getCell(1 + i, 2).getCenterX(), this.gridTable_row3_col1_Table.getCell(1 + i, 2).getCenterY(), this.gridTable_row3_col1_Table.getCell(1 + i, 2).getCellW(), this.gridTable_row3_col1_Table.getCell(1 + i, 2).getCellH(), (short) 0, IDefines.UI_THEME_TEXT);
      }
      if (!DCanvas.getInstance().blnIsTouch) {
        DrawBase.drawString("Nhấn * để xóa", Macro.SCREEN_WIDTH / 2, this.gridTable_row3_col1_Table.getCell(4, 1).getCellH() + this.gridTable_row3_col1_Table.getCell(4, 1).getCellY(), 16711680, 17);
      }
    }
    this.setRole(this.shtLandMove);
    DCanvas.getInstance().clearScreen();
  }

  private void updateSelectRole() {
    switch (DCanvas.getInstance().getKeyRelease()) {
    case 2048:
    case 524288:
      if (this.hPlayerList.containsKey(new Integer(this.shtLandMove))) {
        GameControl.getInstance().CreateState((byte) 7);
        DialogUI.getInstance().setDialog((byte) 100, STRING_WORD_ISDEL + ((ORPlayer) this.hPlayerList.get(new Integer(this.shtLandMove))).strNickName + " ？", (byte) 2);
      }
      break;
    case 16384:
      --this.shtLandMove;
      if (this.shtLandMove < 0) {
        this.shtLandMove = 2;
      }
      this.setAcrossInfo(this.shtLandMove);
      break;
    case 32768:
      ++this.shtLandMove;
      if (this.shtLandMove > 2) {
        this.shtLandMove = 0;
      }
      this.setAcrossInfo(this.shtLandMove);
      break;
    case 65536:
    case 262144:
      if (this.twodialog == null) {
        if (this.hPlayerList != null && this.hPlayerList.containsKey(new Integer(this.shtLandMove))) {
          DCanvas.getInstance().setNetLoad(true);
          this.setTwoDialog(STRING_WORD_IN_GAME, (byte) - 1, (byte) - 1);
          NetParse.getInstance().setInitLoadingPre();
          NetSend.getInstance().sendClientStep((byte) 7);
          NetSend.getInstance().sendSelectRole(((ORPlayer) this.hPlayerList.get(new Integer(this.shtLandMove))).intUserId);
          NetParse.getInstance().setInitLoading();
          this.SavsChoose = false;
          if (this.shtLandMove != Rms.bytPlace) {
            Rms.savePlace((byte) this.shtLandMove);
          }
        } else {
          this.bytDialogData[0] = (byte) this.shtLandMove;
          this.SavsChoose = true;
          getInstance().setState((byte) 11);
        }
      }
      break;
    case 131072:
      if (this.twodialog == null) {
        this.SavsChoose = false;
        this.setState((byte) 3);
        this.clearFream();
      } else {
        this.twodialog = null;
      }
    }
  }

  public void DeleteRole() {
    DCanvas.getInstance().setNetLoad(true);
    this.setTwoDialog(STRING_WORD_DEL, (byte) - 1, (byte) - 1);
    this.bytDialogData[0] = (byte) this.shtLandMove;
    NetSend.getInstance().sendDelRole(((ORPlayer) this.hPlayerList.get(new Integer(this.shtLandMove))).intUserId);
  }

  private void initRell() {
    if (this.intsRockPlace == null) {
      this.intsRockPlace = new int[] {
        (Macro.SCREEN_WIDTH - 43) / 2 + 7,
          50,
          (Macro.SCREEN_WIDTH - 43) / 2 - 60 + 7,
          65,
          (Macro.SCREEN_WIDTH - 43) / 2 + 60 + 7,
          65
      };
    }
  }

  public void setAcrossInfo(short _move) {
    this.setRole(_move);
    if (this.hPlayerList != null && this.hPlayerList.containsKey(new Integer(_move))) {
      if (this.bytAcrossType == 2) {
        this.bytAcrossType = 3;
        this.initRell();
      }
      this.blnRockFlash = true;
      this.shtRockFlashY = 0;
      this.shtCloudFlashY = 0;
      this.bytRockFlashType = 0;
    } else {
      this.bytAcrossType = 2;
    }
  }

  public void setRole(short _move) {
    this.shtLandMove = _move;
    if (this.hPlayerList != null && !this.hPlayerList.isEmpty() && this.hPlayerList.containsKey(new Integer(_move))) {
      this.setButton((byte) 0, (byte) 3, (byte) 1);
    } else {
      this.setButton((byte) 2, (byte) - 1, (byte) 1);
    }
  }

  public void setButton(byte _left, byte _mid, byte _right) {
    this.bytButtonType[0] = _left;
    this.bytButtonType[1] = _mid;
    this.bytButtonType[2] = _right;
  }

  /** Nhan nut theo dung chuc nang tung man (ban cam ung); "" = an (cham thang vao muc la chon). */
  private String[] touchLabels(byte[] b) {
    String[] l = new String[3];
    for (int i = 0; i < 2; i++) {
      if (b[i] < 0) continue;
      switch (this.landState) {
      case 3: if (b[i] == 0) l[i] = ""; break;                       // cham server la vao
      case 4: if (b[i] == 0) l[i] = ""; break;                       // the da co nut VAO GAME to
      case 9: if (b[i] == 0) l[i] = "Đăng ký"; break;
      case 10:
        if (b[i] == 0) l[i] = "Vào game";
        else if (b[i] == 2) l[i] = "Tạo nhân vật";
        else if (b[i] == 3) l[i] = "Xóa nhân vật";
        break;
      case 11: if (b[i] == 2) l[i] = "Tạo nhân vật"; else if (b[i] == 0) l[i] = "Tiếp tục"; break;
      default: break;
      }
    }
    return l;
  }

  private void drawButton(byte[] _button) {
    DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    if ((this.landState == 4 || this.landState == 9) && this.twodialog == null) {
      // nut nam trong the dang nhap, giua, sat day the
      int s = Macro.FONTHEIGHT + 4;
      int[] close = { this.skin.cardX + this.skin.cardW - s - 8, this.skin.cardY + 8, s };
      this.skin.drawKeyRow(_button, this.touchLabels(_button), this.skin.cardX + this.skin.cardW / 2, this.skin.cardY + this.skin.cardH - LoginSkin.keyH() - 12, close);
      return;
    }
    if (common.UiSkin.enabled() && this.twodialog != null && this.twodialog.ynW > 0) {
      // hop xac nhan gon: 2 nut nam trong hop, sat day hop
      TwoDialogUI t = this.twodialog;
      this.skin.drawKeyRow(_button, this.touchLabels(_button), t.ynX + t.ynW / 2, t.ynY + t.ynH - LoginSkin.keyH() - 10, null);
      return;
    }
    if (common.UiSkin.enabled() && this.twodialog == null) {
      // cac man khac (chon server, chon / tao nhan vat...): nut dat ten theo chuc nang, Tro ve = dau X tren bang tieu de
      this.skin.drawKeyRow(_button, this.touchLabels(_button), Macro.SCREEN_WIDTH / 2, Macro.SCREEN_HEIGHT - LoginSkin.keyH() - 12, common.UiSkin.closeSpot());
      return;
    }
    if (_button[0] != -1) {
      DrawBase.drawRegion(this.imgButton, 0, Macro.SCREEN_HEIGHT - 24, 0, _button[0] * 24, 54, 24, 0, 20);
    }
    if (_button[1] != -1) {
      if (DCanvas.getInstance().blnIsTouch) {
        DrawBase.drawRegion(this.imgButton, (Macro.SCREEN_WIDTH - 55) / 2, Macro.SCREEN_HEIGHT - 24, 0, _button[1] * 24, 54, 24, 0, 20);
      } else {
        this.drawCue();
      }
    }
    if (_button[2] != -1) {
      DrawBase.drawRegion(this.imgButton, Macro.SCREEN_WIDTH - 55, Macro.SCREEN_HEIGHT - 24, 0, _button[2] * 24, 54, 24, 0, 20);
    }
  }

  private void drawCue() {
    if (this.blnIsLogic) {
      DCanvas.getInstance().clearScreen();
    }
    DrawBase.setColor(16711680);
    DrawBase.drawString(STRING_WORD_STAR, Macro.SCREEN_WIDTH / 2, Macro.SCREEN_HEIGHT - 3, 16711680, 33);
  }

  private void keyOther() {
    if (this.twodialog == null) {
      byte _key = DCanvas.getInstance().getKeyShortcut();
      if (_key != -1 && _key <= 9) {
        this.addInputNumber(_key);
        DCanvas.getInstance().clearKey();
      }
    }
  }

  private void movesesDebarkation() {
    DCanvas.getInstance().setNetLoad(true);
    this.setTwoDialog(STRING_WORD_LAND, (byte) - 1, (byte) - 1);
    NetSend.getInstance().sendClientStep((byte) 3);
    NetSend.getInstance().sendLand(this.strLandAccounts, this.strLandPassword, (byte) 1);
    NetSend.getInstance().sendRequestRes(IResConfig.RES_CONFIG.length);
  }

  public void movesesRegistration() {
    DCanvas.getInstance().setNetLoad(true);
    this.setTwoDialog(STRING_WORD_ENROL, (byte) - 1, (byte) - 1);
    NetSend.getInstance().sendClientStep((byte) 2);
    NetSend.getInstance().sendRegister(this.strLandAccounts, this.strLandPassword, "null");
  }

  private void rapidDebarkation() {
    if (Rms.strRmsName != null) {
      DCanvas.getInstance().setNetLoad(true);
      this.setTwoDialog(STRING_WORD_LAND, (byte) - 1, (byte) - 1);
      NetSend.getInstance().sendClientStep((byte) 3);
      NetSend.getInstance().sendLand(Rms.strRmsName, Rms.strRmsPassword, (byte) 1);
      NetSend.getInstance().sendRequestRes(IResConfig.RES_CONFIG.length);
    } else {
      this.setTwoDialog(STRING_WORD_LAND, (byte) - 1, (byte) 1);
    }
  }

  private void switchStateAndMemoryControl(byte state) {
    ResPoolFactory.getInstance().ClearPool(1);
    ResPoolFactory.getInstance().ClearPool(4);
    ResPoolFactory.getInstance().ClearPool(5);
    ResPoolFactory.getInstance().ClearPool(6);
  }

  private void cleanAllResource() {
    this.anykey = null;
    this.logoImg = null;
    // GIU background / bird / logo / star / could: man chon nhan vat (10) va tao nhan vat (11) van ve nen dang nhap phia sau bang.
    // LandUI bi bo (clean) khi vao game nen bo nho duoc giai phong luc do.
    this.arrows = null;
    this.font = null;
    this.default_font_left = null;
    this.default_font_right = null;
    this.flash_array = null;
    this.left_array = null;
    this.right_array = null;
    Param.getInstance().Forma_ccount = null;
    Param.getInstance().Forma_password = null;
  }
}