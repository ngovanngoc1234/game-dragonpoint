package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.DrawBase;
import common.GridCell;
import common.GridTable;
import common.IDefines;
import common.LayoutStyle;
import common.PackageBox;
import common.PopupDialog;
import common.Pram;
import common.RoleViewStyle;
import common.ScrollText;
import common.TabStyle;
import common.UiSkin;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.AnalysisWordContent;
import means.ChatContent;
import means.DebugFrame;
import means.ImageManager;
import means.QSprite;
import means.Rms;
import means.StringManager;
import model.CollectionObject;
import model.MailObject;
import model.MakeObject;
import model.Map;
import model.MenuObject;
import model.ONpc;
import model.ORPMe;
import model.ORPlayer;
import model.ORole;
import model.PackageObject;
import model.Pet;
import model.SkillObject;
import model.TaskObject;
import model.TeamObject;
import network.FakeServer;
import network.NetManager;
import network.NetParse;
import network.NetSend;

public class MenuUI implements UIbase {

  // private int colorMiniBG = 15195580;
  public boolean blnIsThis = false;
  public final String STRING_OPTION_PK = "Tỷ Thí PK";
  public final String STRING_OPTION_BACKNAME = STRING_OPTION_ADD_HEIMING;
  public final String STRING_OPTION_EQUIP = "Tinh Luyện Trang Bị";
  public boolean isDrawSkillinfo;
  public boolean isCheckSkillinfo;
  public boolean iscutkey;
  public final String STRING_OPTION_SYSTEM_ANNAL = "Tin Hệ Thống";
  public final String STRING_OPTION_NEED_STUFF = "Nguyên Liệu Cần";
  private final String STRING_OPTION_LV = "cấp";
  private final String STRING_SAY_OPTIONAL = "Chọn v.p thưởng";
  private final String STRING_SAY_YOU = "bạn";
  private final String STRING_SAY_ALSO = "cũng vậy";
  private final String STRING_SAY_ATTAIN = "Nhận được";
  public final String STRING_SAY_WEAR = "Độ bền：";
  public static final String STRING_TITLE_TASK = "Nhiệm vụ";
  private final String STRING_CUE_NO_PEOPLE = "Không có người chơi gần đây";
  private final String STRING_OPTION_STATUS = "Trạng thái";
  public final String STRING_SAY_NAME = FormDes.STRING_INPUT_NAME;
  public static final String STRING_SAY_LV = "Cấp：";
  public static final String STRING_SAY_CLAN = "Tộc：";
  private final String STRING_SAY_SEX = "Giới tính: ";
  public static final String STRING_SAY_JOB = "Phái：";
  public final String STRING_SAY_UNION = "Bang：";
  private final String STRING_SAY_UNIONOCC = "Chức vụ bang：";
  private final String STRING_SAY_EXPERIENCE = "Exp：";
  private final String STRING_SAY_GOLD = "Tiền：";
  private final String STRING_SAY_SPOUSE = "Bạn đời：";
  private final String STRING_SAY_MASTER = "Sư phụ：";
  private final String STRING_SAY_APPRENTENCE = "Đệ tử: ";
  private final String STRING_SAY_AP = "Sức：";
  private final String STRING_SAY_AGILITY = "Nhanh：";
  private final String STRING_SAY_BRAINS = "Trí：";
  private final String STRING_SAY_STAMINA = "Thể lực：";
  private final String STRING_SAY_HEART = "Tinh thần：";
  private final String STRING_SAY_LUCK = "May mắn：";
  private final String STRING_SAY_HP = "HP：";
  private final String STRING_SAY_MP = "MP：";
  private final String STRING_SAY_HARM = "Tấn công vật lý：";
  private final String STRING_SAY_CRIT = "Bạo kích vật lý：";
  private final String STRING_SAY_BUMB = "Bạo kích phép：";
  private final String STRING_SAY_HIT = "Chính xác phép：";
  private final String STRING_SAY_HITRATE = "Chính xác vật lý：";
  private final String STRING_SAY_PHYSICS_MAX = "Tốc độ đánh：";
  private final String STRING_SAY_RECOVERY = "Phòng ngự vật lý：";
  private final String STRING_SAY_MAGICATTRACK = "Tấn công phép：";
  private final String STRING_SAY_JINK = "Né tránh vật lý：";
  private final String STRING_SAY_TRANSIENT = "Tạm chưa có";
  private final String STRING_SAY_ShadowRecovery = "Kháng Ám Ảnh：";
  private final String STRING_SAY_HolinessRecovery = "Kháng Thần Thánh：";
  private final String STRING_SAY_FireRecovery = "Kháng Hỏa Diễm：";
  private final String STRING_SAY_WaterRecovery = "Kháng Băng Sương: ";
  private final String STRING_SAY_EarthRecovery = "Kháng Tự Nhiên：";
  private final String STRING_SAY_SKILLENEMY = "Số lần bị giết：";
  private final String STRING_SAY_SKILLNUM = "Số địch bị giết：";
  private final String STRING_SAY_PKWIN = "Giao đấu thắng：";
  private final String STRING_SAY_PKNUM = "Số lần giao đấu：";
  public final String STRING_SAY_BASIC = "Thuộc tính cơ bản";
  public static final String STRING_SEE_ROLE_BASIC = "Thông tin nhân vật";
  public final String STRING_SAY_ATTACK = "Thuộc tính tấn công";
  public final String STRING_OPTION_RECOVERY = "Thuộc tính phòng ngự";
  private final String STRING_CUE_MONEY = "Sò: ";
  private final String STRING_CUE_EXP = "Exp: ";
  private final String STRING_CUE_AWARD = "Thưởng: ";
  public static final String STRING_CUE_INPUT_MONEY = "Nhập tiền giao dịch";
  public static final String STRING_OPTION_SEE = "Kiểm tra";
  public final String STRING_PUT_GOODS = "Đặt vật phẩm";
  public final String STRING_DEL_GOODS = "Gở vật phẩm";
  public final String STRING_SEE_GOODS = "Xem vật phẩm";
  public static final String STRING_SEE_PROPERTY = "Thuộc tính V.P";
  public static final String STRING_BACK = "Quay lại";
  public final String STRING_OPTION_RELESE = "Vứt bỏ";
  public static final String STRING_OPTION_USE = "Sử dụng";
  public static final String STRING_OPTION_SKILL_FRESH = "Tẩy điểm";
  public static final String STRING_OPTION_SKILL_UP = "Nâng cấp";
  public static final String STRING_OPTION_KEY = "Đặt phím tắt";
  public static final String STRING_OPTION_SORT = "Sắp xếp";
  public static final String STRING_OPTION_MOVE = "Di chuyển";
  public static final String STRING_OPTION_DICE = "Vứt bỏ";
  public static final String STRING_OPTION_PUP = "Trang cuối";
  public static final String STRING_OPTION_PDOWN = "Trang tiếp";
  public static final String STRING_OPTION_WRITE = "Viết thư";
  public static final String STRING_OPTION_SEND_EMALL = "Gửi thư";
  private final String STRING_MAIL_RECV_TYPE = "Loại thư";
  private final String STRING_MALL_RECV_TITLE = "Tiêu đề";
  public final String STRING_MALL_RECV_SEE_TITLE = "Tiêu đề：";
  public final String STRING_MALL_RECV_SEE_CONTENT = "Nội dung：";
  private final String STRING_MAIL_RECV_ADDRESSER = "Người gửi";
  public final String STRING_OPTION_EPURATE = "Điều trị";
  public final String STRING_OPTION_MAKE = "Chế tạo";
  public static final String STRING_OPTION_ABNEGATE = "Vứt bỏ";
  public static final String STRING_OPTION_SINGLE = "Chat riêng";
  public static final String STRING_OPTION_TROOP_INVITE = "Mời tổ đội";
  public static final String STRING_OPTION_BLACKLIST = "Thêm vào sổ đen";
  public final String STRING_OPTION_WANTED = "Muốn";
  public static final String STRING_OPTION_LOVER = "Kết hôn";
  public static final String STRING_OPTION_LOVEREXPLAIN = "Hướng dẫn kết hôn";
  public static final String STRING_OPTION_GIVEUPHAND = "Chia tay";
  public static final String STRING_OPTINE_GIVEDIVORCE = "Cưỡng chế ly hôn";
  public static final String STRING_OPTION_TRANSMIT = "Giao dịch";
  public static final String STRING_OPTION_FRIEND = "Thêm bạn";
  public static final String STRING_OPTION_GONGHUI = "Mời vào đội";
  public static final String STRING_OPTION_INVITE = "Mời vào bang";
  public static final String STRING_OPTION_MANAGE = "Quản lý bang";
  public static final String STRING_OPTION_INFROMATION = "Thông tin bang";
  public static final String STRING_OPINT_EXIT = "Rời bang";
  public static final String STRING_OPINT_PROMOTE = "Tăng chức";
  public static final String STRING_OPINT_REDUCE = "Giáng chức";
  public static final String STRING_OPINT_REJECT = "Đuổi";
  public static final String STRING_OPINT_UPGRADE = "Nâng cấp";
  public static final String STRING_OPTION_GIVEUP = "Vứt bỏ";
  public static final String STRING_OPTION_LIVE = "Rời khỏi";
  public static final String STRING_OPTION_DEL = "Xóa";
  public static final String STRING_OPTION_ADD = "Thêm vào";
  public static final String SRTING_OPTION_ADD_GOODS = DialogUI.DEAL_ADD_GOODS;
  public static final String STRING_OPTION_SEE_DETAILS = "Xem chi tiết";
  public static final String STRING_OPTION_ADD_FRIENDS = "Thêm bạn";
  public static final String STRING_OPTION_ADD_ENEMY = "Thêm kẻ thù";
  public static final String STRING_OPTION_ADD_SHIELD = "Thêm ds đen";
  public static final String STRING_OPTION_ADD_HEIMING = "Thêm tên đen";
  public static final String STRING_OPTIOM_ADD_CHOUREN = "Thêm kẻ thù";
  public static final String STRING_OPTION_SEVER_TROOP = "Rời khỏi đội";
  public final String STRING_OPTION_APPOINT_AIDE = "Bổ nhiệm đội phó";
  public static final String STRING_OPTION_CANCEL_AIDE = "Hủy đội phó";
  public static final String STRING_OPTION_TROOP_PLACE = "Vị trí người chơi";
  public static final String STRING_OPTION_CESSION_CAPTAIN = "Chuyển đội trưởng";
  public static final String STRING_OPTION_DEL_MEMBER = "Xóa đội viên";
  public static final String STRING_OPTION_TALK = "Trò chuyện";
  public static final String STRING_OPTION_SENDSMS = "Gửi tin nhắn";
  public static final String STRING_OPTION_CLEARSMS = "Xóa hết tin";
  public static final String STRING_OPTION_REPLY = "Trả lời";
  public static final String STRING_OPTION_GOODS_SEE = "Xem vật phẩm";
  public static final String STRING_OPTION_CHANNEL = "Kênh phát ngôn";
  public static final String STRING_OPTION_ACCEPT_TASK = "Nhận nhiệm vụ";
  public static final String STRING_OPTION_BUY = "Mua 1 cái";
  public static final String STRING_OPTION_STILETTO = "Đục lỗ";
  public static final String STRING_OPTION_INLAY = "Khảm đá";
  public static final String STRING_OPTION_EXTRACT = "Tháo đá";
  public final String STRING_OPTION_REPAIR = "Sữa chửa";
  public final String STRING_OPTION_COMPARE = "So sánh";
  public static final String STRING_OPTION_ARM = "Trang bị";
  public static final String STRING_OPTION_UNLOAD = "Tháo xuống";
  public static final String STRING_OPTION_INLAY_BOOK = "Khảm đá";
  public final String STRING_OPTION_SEAL = "Giải trừ phong ấn";
  public static final String STRING_OPTION_SEE_KIND = "Xem thuộc tính";
  public final String STRING_OPTION_SELL_OUTFIT = "Bán đồ";
  public static final String STRING_OPTION_BUY_ONE = "Mua";
  public static final String STRING_OPTION_BUY_MORE = "Mua nhiều";
  public static final String STRING_OPTION_SELL_ONE = "Bán";
  public static final String STRING_OPTION_SELL_MORE = "Bán nhiều";
  public static final String STRING_OPTION_STORAGE_OUT = "Lấy ra";
  public static final String STRING_OPTION_STORAGE_INPUT = "Cất vào";
  public final String STRING_OPTION_PET_HIDE = "Tháo pet";
  public static final String STRING_OPTION_ANSWER = "Trả lời";
  public static final String STRING_OPTION_GET = "Lấy ra";
  public final String STRING_OPTION_PAGEUP = STRING_OPTION_PUP;
  public final String STRING_OPTION_PAGEDOWN = STRING_OPTION_PDOWN;
  public final String STRING_OPTION_SAVE = "Lưu lại";
  public static final String STRING_OPTION_UP_BAG = "Nâng cấp túi";
  public static final String STRING_OPTION_WEIGHTY = "Giáp nặng";
  public static final String STRING_OPTION_SPAR = "Giáp nhẹ";
  public static final String STRING_OPTION_CLOTH = "Giáp vải";
  public static final String STRING_OPTION_BISHOU = "Đoản kiếm";
  public static final String STRING_OPTION_CHUIZI = "Chùy";
  public static final String STRING_OPTION_FAZHANG = "Trượng";
  public static final String STRING_OPTION_GONGJIAN = "Cung";
  public static final String STRING_OPTION_JIAN = "Kiếm";
  private final String STRING_OPTION_SIGN = "、";
  public final String STRING_OPTION_TILTED = "/";
  public final String STRING_OPTION_TO = "-";
  public static final String STRING_CUE_NODEAL = "V.P không thể giao dịch";
  public final byte BYTE_MAIL_OPTION_GET = 0;
  public final byte BYTE_MAIL_OPTION_PAGEUP = 1;
  public final byte BYTE_MAIL_OPTION_PAGEDOWN = 2;
  public final byte BYTE_MAIL_OPTION_DEL = 3;
  public final byte BYTE_MAIL_OPTION_SEE = 4;
  public static final String STR_OPTION_MIAL_SEND = "Gửi thư";
  public short shtOneMenuMove;
  public short shtOneMenuRoll;
  public byte bytWordMaxH;
  private boolean blnRoleInfo = false;
  public byte bytPackMaxH;
  private byte bytChatShowMax;
  public byte bytTwoMenuState;
  public byte bytTaskTempMove;
  public byte bytTaskTempRoll;
  public byte bytMenuState;
  private short MENU_HEIGHT;
  private int intTimer;
  private short shtWordMoveY;
  public byte bytWordMoveStep;
  private byte bytSetWordMove;
  private byte bytSetWordY;
  private byte bytSetBoxY;
  public int scroll_OFF;
  private byte[] bytButtonType;
  public String strOneTitlestr = "";
  public String[] strTabTitlestr;
  private String strSeeTitlestr = "";
  public String strRectPropName = "";
  public String strinfo = "";
  public String strPetLevel = "";
  public String strPetStatge = "";
  public String strPetKind = "";
  public String strPetShow = "";
  public String strPetFeed = "";
  private String strRectPropKey = "";
  public int intColor;
  public String[] strOneMenuOption;
  public String strBakInfo;
  int mailPackageBoxX;
  int mailPackageBoxY;
  int mailPackageBoxW;
  private byte bytMailMove;
  public static final byte MOVE_MAIL_SUBTAB = 0;
  public static final byte MOVE_MAIL_PACKAGE = 1;
  public boolean blnNpcMailSendGood = false;
  public String strMailInput;
  public byte bytMailSubtabIndex;
  public final byte MAIL_SUBTAB_EQUIP = 0;
  public final byte MAIL_SUBTAB_DRUG = 1;
  public final byte MAIL_SUBTAB_MATERIAL = 2;
  public final byte MAIL_SUBTAB_MONEY = 3;
  public final byte MAIL_SUBTAB_SPECIAL = 4;
  public static String[] strMailType = null;
  public String[] strOneDescribeChar;
  public String[] strMailDescribeChar;
  public short shtMenuMoveLength;
  public byte bytFullMenuMoveLength;
  private byte[] setData;
  private byte bytSetChannel;
  private byte bytSetWeather;
  private byte bytSetShowRole;
  private byte bytSetShow;
  private byte bytShowName;
  private byte bytAutoWalk;
  private byte bytAutoSelect;
  public byte bytMoveType;
  public static final byte bytEquipType = 0;
  public static final byte bytPackBoxType = 1;
  public static final byte bytTabType = 2;
  public static final byte bytExpandPack = 3;
  private String getText;
  public byte bytRoleMove;
  public byte bytTagMove;
  public byte bytPetMove;
  public byte bytPropMove;
  public byte bytTagIndex;
  public byte bytTagPlace;
  public boolean blnIsPetList;
  public byte myDealBoxMove;
  public boolean blnIsTemp;
  public int intTempOptionId;
  public byte bytTempStep;
  public int intTempInputMax;
  public int intTempInputMin;
  private short shtNDialogY;
  public TwoDialogUI twodialog;
  public boolean blnTab = false;
  public boolean blnCursor = true;
  public boolean blnTabPet = false;
  public byte bytDelState;
  public int intShopMoney;
  public boolean blnSetChatNote;
  public boolean blnIsLoadOver;
  public Vector vTempVessel;
  public TabStyle tabStyleInstance = new TabStyle();
  private GridTable gridTable = null;
  public ScrollText scrolltext;
  private AnalysisWordContent WordContent;
  public static MenuUI menu = null;
  private byte[] bytsHelpNumber;
  private Image imgHelpIcon;
  private short shtIOMoveY;
  private String[] strLineFeed;
  private short personalShopSellPackageBoxX;
  private short personalShopSellPackageBoxY;
  private short personalShopSellPackageBoxW;
  private short personalShopSellPackageBoxH;
  private short personalShopPersonalPackageTabY;
  private short personalShopPersonalPackageTabW;
  private short personalShopPersonalPackageTabH;
  short personalPackageY;
  private final String PERSONAL_SHOP_OPERATE_PROMPT = "Nhấn # để chuyển đổi thẻ trang ";
  public byte personalShopState;
  public final byte PERSONAL_SHOP_SELL = 0;
  public final byte PERSONAL_SHOP_TAB = 1;
  public final byte PERSONAL_SHOP_PERSONAL_PACKAGE = 2;
  public int personalShopPersonalPackageTabIndex;
  public int lastPersonalShopPersonalPackageTabIndex = 0;
  public boolean personalShopPersonalPackageTabIndexLoad = false;
  public PackageBox personalShopSellPackage;
  public static final String SHOP_MENU_OPEN_SHOP = "Mở cửa hàng";
  public static final String MENU_CLOSE_SHOP = "Đóng cửa hàng";
  public static String SHOP_MENU_UPDATE_SHOP_NAME = "Đổi tên tiệm";
  public final String SHOP_MENU_LOOK_PROPERTY = STRING_OPTION_SEE_KIND;
  public static final String SHOP_MENU_GOODS_SHELVE = "V.P trên kệ";
  public static final String SHOP_MENU_REPEAL_GOODS = "Hủy vật phẩm";
  public static final String SHOP_MENU_UPDATE_PRICE = "Thay đổi giá";
  public static final String SHOP_MENU_BUY = "Mua vật phẩm";
  private short shtTitleW;
  private short shtTitleH;
  private short shtTitleX;
  private byte bytTitleType;
  private String[] strsTitle;
  private int[] IntTitleRgbColor;
  public byte bytTitleMove;
  public int color_ChatNote = 553133;
  public static String[] STR_PACK_LIST = new String[] {
    "Trang bị",
    "Thuốc",
    "Nguyên liệu",
    STRING_TITLE_TASK,
    "Bảo vật"
  };
  private final int PACK_INDEX_TYPE_EQUIP = 0;
  private final int PACK_INDEX_TYPE_POTION = 1;
  private final int PACK_INDEX_TYPE_MATERIAL = 2;
  private final int PACK_INDEX_TYPE_TASK = 3;
  private final int PACK_INDEX_TYPE_TREASURE = 4;
  private GridTable GT_PACK_TABLE;
  private short GT_PACK_ROW = 6;
  private short GT_PACK_COL = 1;
  private short[] GT_PACK_ROW_PERCENT;
  private short[] GT_PACK_COL_PERCENT;
  public RoleViewStyle rView;
  public static boolean bln_show_prope = false;
  short shtPetRectX;
  short ShtPetRectY;
  private int selectBgColor;
  private int tag_color;
  private int BORDER_PADDING;
  public QSprite[] inlay;
  private int sloginY;
  public int RoundHole;
  private int _offx;
  public PackageBox inlayHole;
  private int _framX;
  private int _framY;
  private int _framW;
  private int _framH;
  private int _holex;
  private int _holey;
  private int _holew;
  private int _holeh;
  private boolean ChooseJewel;
  public final byte InlayJewel;
  public final byte RemoveJewel;
  public static byte StrengthenState;
  public int frameBottomY;
  public static byte byteSkill;
  private int strboxwidth;
  public byte bytChatTeam;
  public byte bytChatTeam1NumIndex;
  public byte bytChatTeam2NumIndex;
  public int bytChatRelation;
  public int intRelation;
  public static byte bytChatMasterListIndexOne = 0;
  public static byte bytChatMasterListIndexTwo = 0;
  private String PartnerTile;
  private int _frameH;
  private GridTable fromTable;
  private boolean blnOpenMake;
  private int intMakeTime;
  private int intMakeTimeMax;
  private int rankingShowW;
  private int nameShowW;
  private int occShowW;
  private int valueShow;
  public byte menuID;
  public byte secondID;
  public byte MainmenuID;
  public byte mainIndex;
  public boolean Difference_Level;
  private boolean blnShow;
  short sht_Triangle_L_x;
  short sht_Triangle_R_x;
  short sht_Triangle_y;
  short sht_box_space;
  private QSprite[] triangle;
  private short triangle_widht;
  private short triangle_height;
  private short shtTaskMeedvsoY;
  private short shtTaskMeedvnsoY;
  private short shtTaskMeedvooY;
  short _downYoffset;
  int describeH;
  int boxX;
  int boxUpY;
  int boxDownY;
  int boxW;
  int boxH;
  int awardY;
  int selectY;
  int packageH;
  int socrollBoxY;
  int comperH;
  String strSelect;
  String strLook;
  String strTouchLook;
  int mustBoxY;
  int selectBoxY;
  private boolean CanPress;
  Hashtable _temp0;
  Hashtable _temp1;
  private short shtRoleRectX;
  private short shtRoleRectY;
  private short shtPropRectX;
  private short shtPropRectY;
  private short shtPropRectW;
  private short shtRectUpH;
  private short shtRectDownH;
  private short shtPropRect2X;
  private short shtPropRect2Y;
  private String[] PRORERTY_UI_EXPLAIN;
  private int Font_Show_Width;
  private short role_framex;
  private short role_framey;
  private short role_framew;
  private short role_frameh;
  private byte getstrsBuffLeng;
  private byte getstrsDeBuffLeng;
  private int pointY;
  private short shtPropUpRX;
  private int tag_equit_x;
  private int tag_spe_x;
  private int tag_data_x;
  private int tag_pet_x;
  private int tag_potion_x;
  private int tag_equit_y;
  private int tag_rect_w;
  private int tag_rect_h;
  GridCell tagEquitCell;
  private byte MoveUp;
  private byte MoveDown;
  private boolean blnGrille;
  private short shtGrilleX;
  private short shtGrilleY;
  private byte bytGrilleRow;
  private boolean blnWordRollType;
  private short shtWordRollX;
  private short shtWordRollStrW;
  private short shtWordRollShowW;
  public byte bytAddShopNumber;
  public String strShopName;
  private int hotkeyX;
  private int hotkeyY;
  public String[] strsFunction;
  public byte[] bytsFunction;
  public Hashtable HashSkillList;
  private Hashtable HashFunction;
  private byte[] FunctionPicID;
  private int boxNum;
  private int GetContainer;
  public static byte TabState;
  public PackageBox Shortcut;
  public int KeyNum;
  private byte bytFriendSendType;
  private byte bytMentorSendType;
  private boolean blnBusinessMore;
  public int intMaxNum;
  public boolean isOpenEquip = false;

  public static MenuUI getInstance() {
    if (menu == null) {
      new MenuUI();
    }
    return menu;
  }

  public MenuUI() {
    this.GT_PACK_ROW_PERCENT = Macro.SCREEN_HEIGHT <= 250 ? new short[] {
      10,
      50,
      15,
      15,
      0,
      10
    }: new short[] {
      10,
      40,
      10,
      25,
      5,
      10
    };
    this.GT_PACK_COL_PERCENT = new short[] {
      1
    };
    this.shtPetRectX = (short)((Macro.SCREEN_WIDTH - 76) / 5);
    this.ShtPetRectY = (short)(Macro.SCREEN_HEIGHT / 2 - 18);
    this.selectBgColor = 16739958;
    this.tag_color = 5818877;
    this.BORDER_PADDING = 4;
    this.RoundHole = 22;
    this._offx = 3;
    this.InlayJewel = 1;
    this.RemoveJewel = 2;
    this.strboxwidth = Macro.FONTHEIGHT + 6;
    this.bytChatTeam1NumIndex = 0;
    this.bytChatTeam2NumIndex = 0;
    this.Difference_Level = true;
    this.blnShow = false;
    this.triangle_widht = 9;
    this.triangle_height = 15;
    this._downYoffset = 0;
    this.strSelect = "Có thể chọn: ";
    this.strLook = "Nhấn 0 để xem thuộc tính";
    this.strTouchLook = "Chọn vật phẩm để xem thuộc tính";
    this.CanPress = false;
    this.MoveUp = 15;
    this.MoveDown = 14;
    this.strShopName = "";
    this.bytFriendSendType = 0;
    this.bytMentorSendType = 0;
    this.blnBusinessMore = false;
    this.intMaxNum = 1;
    menu = this;
  }

  public byte getState() {
    return this.bytMenuState;
  }

  public void isThis(boolean _type) {
    this.blnIsThis = _type;
  }

  public void init() {
    this.intColor = 0;
    DCanvas.getInstance().setFullScreen(true);
    this.MENU_HEIGHT = (short)(Macro.SCREEN_HEIGHT - 18);
    this.bytButtonType = new byte[3];
  }

  public void clean() {
    menu = null;
    this.imgHelpIcon = null;
    this.bytButtonType = null;
    this.strOneDescribeChar = null;
    this.fromTable = null;
    this.PRORERTY_UI_EXPLAIN = null;
    if (SeeDetail.getInstance() != null) {
      SeeDetail.getInstance().clear();
    }
    Param.getInstance().hPackage = null;
    Param.getInstance().hOtherPackageEquip = null;
    Param.getInstance().personalPackage = null;
    GameUI.getInstance().intSendMenuId = -1;
    Param.getInstance().vMenuMemory = null;
    Param.getInstance().vCommonList = null;
    Param.getInstance().imgTaskThru = null;
    Param.getInstance().IntRgbColor = null;
    Param.getInstance().vInfoContent = null;
    Param.getInstance().hShopPackage = null;
    Param.getInstance().imgEmallSystem = null;
    if (this.bytMenuState != 9) {
      Param.getInstance().hImgObject = null;
    }
    if (this.WordContent != null) {
      this.WordContent = null;
    }
    Param.getInstance().strTempTitlestr = null;
    DCanvas.getInstance().setNetLoad(false);
    this.tabStyleInstance.cleanTabStyle();
    PopupDialog.infoContent = null;
    if (Param.getInstance().playerColne != null) {
      Param.getInstance().playerColne = null;
    }
    if (Param.getInstance().partner != null) {
      Param.getInstance().partner = null;
    }
  }

  public void setButton(int _type, int _leftword, int _rightword) {
    this.bytButtonType[0] = (byte) _type;
    this.bytButtonType[1] = (byte) _leftword;
    this.bytButtonType[2] = (byte) _rightword;
  }

  public void setBackSystem() {
    if (this.bytMenuState != 42 && this.bytMenuState != -22 && !GameUI.blnCloseMenuAfterChargeMenu) {
      GameControl.getInstance().delUIbase(this.bytDelState);
    } else {
      GameUI.blnCloseMenuAfterChargeMenu = false;
      GameControl.getInstance().delUIbase(9);
      GameControl.getInstance().delUIbase(3);
    }
    if (Param.getInstance().vOptionPlace != null && !Param.getInstance().vOptionPlace.isEmpty()) {
      GameControl.getInstance().CreateState((byte) 4);
      SystemMenuUI.getInstance().setBackOldState();
    }
    if (DCanvas.getInstance().UDialog == null) {
      Param.getInstance().bytNpcDataType = 0;
      DCanvas.getInstance().buttonRightFlash = 0;
    }
  }

  /**
   * Doi man menu. Bo cuc menu tinh theo Macro.SCREEN_WIDTH/HEIGHT; khi mo khung giua, luong ve tam dat cac gia tri nay
   * ve toan man hinh (DCanvas.panFull). Goi tu luong mang dung luc do thi menu (tab, luoi) bi tinh theo toan man hinh
   * va tran ra ngoai khung -> khoa chung va tra kich thuoc khung giua trong luc dung menu.
   */
  public void setState(byte _menustate, String _title) {
    synchronized (DCanvas.PAN_LOCK) {
      boolean sw = DCanvas.getInstance().panMenuBegin();
      try {
        this.setStateInner(_menustate, _title);
      } finally {
        DCanvas.getInstance().panMenuEnd(sw);
      }
    }
  }

  /** Luoi cua hang / kho NPC: o to kieu moi (nhu tui do), 8 cot, can giua theo be rong khung. */
  private static void shopModern(PackageBox pb) {
    int w = Macro.SCREEN_WIDTH - 8;
    int cols = 8;
    int cell = Math.min((w - 20) / cols - 3, (pb.packageH + 3) / 2 - 3);   // it nhat 2 hang thay duoc
    cell = Math.max(22, Math.min(48, cell));
    pb.packageW = w;
    pb.setModern(cell, cols, 0);
    int c = pb.getColumnsNum();
    pb.packageX = 4 + ((w - (c * (cell + 3) - 3)) >> 1);
  }

  /** Hoi thoai NPC: khung giua gon rieng (rong NPC_PAN_W, cao theo noi dung); menu khac: khung mac dinh. */
  private static final int NPC_PAN_W = 600, NPC_PAN_MAXH = 500;

  private static void npcPanel(int w, int h) {
    synchronized (DCanvas.PAN_LOCK) {
      boolean sw = DCanvas.getInstance().panMenuBegin();
      try {
        DCanvas.getInstance().setPanelSize(w, h);
      } finally {
        DCanvas.getInstance().panMenuEnd(sw);
      }
    }
  }

  private void setStateInner(byte _menustate, String _title) {
    npcPanel(_menustate == 1 ? NPC_PAN_W : 0, NPC_PAN_MAXH);
    this.strOneTitlestr = _title;
    this.bytWordMaxH = Macro.bytMaxFullRow;
    this.blnGrille = false;
    DCanvas.getInstance().blnSpoolr = false;
    this.bytTwoMenuState = 0;
    this.shtIOMoveY = 0;
    DCanvas.getInstance().buttonLeftFlash = 0;
    DCanvas.getInstance().buttonRightFlash = 0;
    StringManager.resetWordMoveTimer();
    this.setButton(1, 100, 2);
    String subID;
    Param var10000;
    String massageInfo;
    DebugFrame.getInstance().logIn(".............._menustate...................." + _menustate);
    switch (_menustate) {
    case - 113 : this.bytWordMaxH = (byte)(Macro.bytMaxFullRow - 1);
      break;
    case - 91 : if (Param.getInstance().htAreaMapNpcList == null) {
        Param.getInstance().htAreaMapNpcList = new Vector(1);
        Param.getInstance().htAreaMapNpcIDList = new Vector(1);
      }
      this.initOptionList(Param.getInstance().htAreaMapNpcList, 0, 38);
      if (Param.getInstance().htAreaMapNpcList.size() > 0) {
        this.setButton(1, 26, 2);
      }
      break;
    case - 90 : new FullInfo("Bản đồ", 0, _menustate);
      FullInfo.getInstance().setFullRectMenu(Macro.strAreaMapInfo);
      FullInfo.getInstance().setButton(1, 100, 2);
      break;
    case - 82 : this.initMoveKey();
      break;
    case - 81 : this.initKey();
      this.initShortcut();
      break;
    case - 72 : case - 35 : this.initPersonalShop();
      if (_menustate == -72) {
        this.personalShopSellPackage.setFocal(true);
        Param.getInstance().personalPackage.setFocal(false);
        this.personalShopState = 0;
      }
      break;
    case - 51 : this.initRankList(_title);
      break;
    case - 50 : this.LoadPartnerDate();
      break;
    case - 49 : this.initMacroChat();
      break;
    case - 48 : this.clearMove();
      this.blnIsLoadOver = false;
      this.bytTitleMove = 0;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendShiTu_Option((byte) 1, -1);
      if (ORPMe.ME.bytApprentice == 0) {
        this.strsTitle = IDefines.MASTER_UI_RELATION;
      } else if (ORPMe.ME.bytApprentice == 1) {
        this.strsTitle = IDefines.MASTER_UI_RELATION_T;
      } else {
        this.strsTitle = IDefines.MASTER_UI_RELATION;
      }
      this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, (byte) this.intRelation);
      this.tabStyleInstance.TabFocuse = true;
      this.setGrrdTableFrom();
      this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
      this.bytMentorSendType = 1;
      break;
    case - 47 : this.strsTitle = new String[] {
        "Hộp thư"
      };
      strMailType = new String[] {
        "Bạn",
        "Hội",
        "Hệ",
        "Lạ"
      };
      this.tabStyleInstance.initTabStyle((short) 8, (short) 38, (short)((Macro.SCREEN_WIDTH - 8) - 8), (short) 32, this.strsTitle, this.bytMailSubtabIndex);
      break;
    case - 44 : this.setWordMove();
      if (Param.getInstance().vCommonList != null && !Param.getInstance().vCommonList.isEmpty()) {
        this.shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
        this.setButton(1, 4, 2);
      }
      Param.getInstance().bytNpcDataType = 3;
      break;
    case - 43 : if (Param.getInstance().npcShopBarPackage == null) {
        Param.getInstance().npcShopBarPackage = new PackageBox(4, 50, (Macro.SCREEN_WIDTH - 8), (Macro.SCREEN_HEIGHT >> 1) - Param.getInstance().npcShopBarTabStyle.GettabBottomY - 24, 16, true);
        shopModern(Param.getInstance().npcShopBarPackage);
        Param.getInstance().npcShopBarPackage.setBoxIndex(Param.getInstance().IndexNpcShopBarTabStyle, true);
        Param.popupDialogInstance.setShow(true);
        Param.getInstance().npcShopBarPackage.setPopupDialog();
      }
      if (Param.getInstance().npcShopOursTabArray != null && Param.getInstance().npcShopOursTabArray[0] != null) {
        this.tabStyleInstance.initTabStyle((short) 12, (short)(Macro.SCREEN_HEIGHT >> 1), (short)(Macro.SCREEN_WIDTH - 24), (short) 32, Param.getInstance().npcShopOursTabArray, (byte) 0);
        this.tabStyleInstance.TabFocuse = false;
        this.tabStyleInstance.resetTabStyle((byte) Param.getInstance().npcBarSelectIndex);
        this.setNpcStorageButton((byte) 10);
        if (Param.getInstance().personalPackage == null) {
          Param.getInstance().personalPackage = new PackageBox(4, this.tabStyleInstance.GettabBottomY, (Macro.SCREEN_WIDTH - 8), Macro.SCREEN_HEIGHT - 38 - this.tabStyleInstance.GettabBottomY - 6, 16, !Param.getInstance().npcShopBarPackage.getFocal());
          shopModern(Param.getInstance().personalPackage);
        }
      }
      this.setNpcStorageSelect();
      Param.popupDialogInstance.setShow(false);
      break;
    case - 39 : if (Param.getInstance().npcShopBarPackage == null) {
        Param.getInstance().npcShopBarTabStyle.initTabStyle((short) 12, (short) 38, (short)(Macro.SCREEN_WIDTH - 24), (short) 32, Param.getInstance().npcShopBarTabArray, (byte) 0);
        Param.getInstance().npcShopBarTabStyle.TabFocuse = false;
        Param.getInstance().npcShopBarPackage = new PackageBox(4, Param.getInstance().npcShopBarTabStyle.GettabBottomY, (Macro.SCREEN_WIDTH - 8), (Macro.SCREEN_HEIGHT >> 1) - Param.getInstance().npcShopBarTabStyle.GettabBottomY, 16, true);
        shopModern(Param.getInstance().npcShopBarPackage);
        Param.getInstance().npcShopBarPackage.setBoxIndex(Param.getInstance().IndexNpcShopBarTabStyle, true);
        Param.popupDialogInstance.setShow(true);
        Param.getInstance().npcShopBarPackage.setPopupDialog();
      }
      this.tabStyleInstance.initTabStyle((short) 12, (short)(Macro.SCREEN_HEIGHT >> 1), (short)(Macro.SCREEN_WIDTH - 24), (short) 32, Param.getInstance().npcShopOursTabArray, (byte) 0);
      this.tabStyleInstance.TabFocuse = false;
      this.tabStyleInstance.resetTabStyle((byte) Param.getInstance().npcBarSelectIndex);
      if (Param.getInstance().personalPackage == null) {
        Param.getInstance().personalPackage = new PackageBox(4, (Macro.SCREEN_HEIGHT >> 1) + 32, (Macro.SCREEN_WIDTH - 8), Macro.SCREEN_HEIGHT - 38 - this.tabStyleInstance.GettabBottomY, 16, !Param.getInstance().npcShopBarPackage.getFocal());
        shopModern(Param.getInstance().personalPackage);
      } else {
        Param.getInstance().personalPackage.setFocal(!Param.getInstance().npcShopBarPackage.getFocal());
        if (Param.getInstance().personalPackage.getFocal()) {
          this.setNpcBusinessButton((byte) 3);
        } else if (Param.getInstance().npcShopBarPackage.getFocal()) {
          this.setNpcBusinessButton((byte) 2);
        }
      }
      Param.popupDialogInstance.setShow(false);
      break;
    case - 38 : Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
      this.setAboutRole();
      if (Param.getInstance().vCommonList != null) {
        this.setButton(1, 4, 2);
      }
    case - 37 : case - 17 : case - 10 : case - 1 : default:
      break;
    case - 36 : if (Param.getInstance().imgEmallSystem == null) {
        var10000 = Param.getInstance();
        ImageManager.getInstance();
        var10000.imgEmallSystem = ImageManager.CreateImage("sys_icon", "ui");
      }
      this.setMailList((short) 0);
      int backH = Macro.SCREEN_HEIGHT - 38 - 31 - 12 - Macro.FONTHEIGHT + 4;
      this.bytWordMaxH = (byte)(backH / Macro.FONTHEIGHT);
      break;
    case - 34 : Param.getInstance().vInfoContent = null;
      this.setFBCD();
      break;
    case - 33 : case - 32 : this.clearMove();
      this.blnIsLoadOver = false;
      this.strsTitle = new String[] {
        "Bạn",
        "Sổ đen",
        "Kẻ thù"
      };
      if (_menustate == -32) {
        this.bytChatRelation = 1;
        this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, (byte) this.bytChatRelation);
        DCanvas.getInstance().setNetLoad(true);
        this.setGrrdTableFrom();
        this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
        NetSend.getInstance().sendHailFellow((byte) 1, (byte) 2, "");
      }
      if (_menustate == -33) {
        this.bytChatRelation = 2;
        this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, (byte) this.bytChatRelation);
        this.setGrrdTableFrom();
        this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendHailFellow((byte) 1, (byte) 3, "");
      }
      Param.getInstance().bytNpcDataType = 7;
      this.tabStyleInstance.TabFocuse = true;
      this.setButton(1, 4, 2);
      break;
    case - 31 : this.clearMove();
      this.blnIsLoadOver = false;
      this.bytChatRelation = 0;
      this.bytTitleMove = 0;
      this.strsTitle = IDefines.FRIEND_UI_TITLE;
      this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, (byte) this.bytChatRelation);
      this.tabStyleInstance.TabFocuse = true;
      this.setGrrdTableFrom();
      this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
      this.bytFriendSendType = 1;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendHailFellow((byte) 1, (byte) 1, "");
      Param.getInstance().bytNpcDataType = 7;
      this.shtWordMoveY = 0;
      this.setButton(1, 4, 2);
      break;
    case - 26 : massageInfo = StringManager.displaceNpcTalk(Param.getInstance().MALL_STR_RECORD);
      this.strOneDescribeChar = StringManager.wenZi(massageInfo, StringManager.getNewLineW() - 12);
      this.setGrrdTableFrom();
      this.scrolltext = new ScrollText(massageInfo, this.fromTable.getCell(2, 1).getCellX() + 12, 42, this.fromTable.getCell(2, 1).getCellW() - 24, Macro.SCREEN_HEIGHT - 36 - 38, 6896918, (byte) 0);
      this.setButton(1, 100, 2);
      break;
    case - 25 : Macro.hNetList = new Hashtable();
      massageInfo = "Nhấp vào OK để bắt đầu kiểm tra kết nối mạng\n" + (Rms.blnSelectHttp ? "\nKết nối HTTP\n": "\nKết nối SOCKET\n");
      this.strOneDescribeChar = StringManager.wenZi(massageInfo, StringManager.getNewLineW() - 12);
      this.setGrrdTableFrom();
      this.scrolltext = new ScrollText(massageInfo, this.fromTable.getCell(2, 1).getCellX() + 12, 42, this.fromTable.getCell(2, 1).getCellW() - 24, Macro.SCREEN_HEIGHT - 36 - 38, 255, (byte) 0);
      this.setButton(1, 0, 2);
      break;
    case - 24 : String forOtherInfo = "Chú ý: Chỉ có thể vì cùng Server tài khoản nạp tiền, xác định là" + Param.getInstance().MALL_FOR_NAME + "Nạp tiền sao?";
      this.strOneDescribeChar = StringManager.wenZi(forOtherInfo, StringManager.getNewLineW() - 12);
      this.setGrrdTableFrom();
      this.setButton(1, 0, 2);
      break;
    case - 22 : String alertInfo = "Bởi vì mạng lưới truyền thâu vấn đề, ngài nạp tiền tin tức nghiệm chứng sẽ có mấy phút trì hoãn, ngài trước tiên có thể đi trở về trò chơi du ngoạn, nạp tiền tới sổ sau chúng ta sẽ lấy thư hình thức kịp thời thông tri ngài, xin chú ý kiểm tra và nhận thư. Cám ơn ngài lý giải cùng ủng hộ, chúc ngài trò chơi vui sướng.";
      this.strOneDescribeChar = StringManager.wenZi(alertInfo, StringManager.getNewLineW() - 12);
      this.setGrrdTableFrom();
      this.setButton(1, 0, 2);
      break;
    case - 20 : subID = ((String[]) Param.getInstance().MALL_SHOW_LIST.elementAt(getInstance().getOneMove()))[4];
      String flagInfo = "Xin xác nhận ngài nạp tiền tin tức \n Mặt giá trị: " + subID + "\n Số ID: " + Param.getInstance().MALL_CARD_NUMBER + "\n Mật mã: " + Param.getInstance().MALL_PASSWORD_NUMBER + "\n Nhắc nhở: Như ngài lựa chọn nạp tiền thẻ kim ngạch cùng ngài nắm giữ nạp tiền thẻ mặt giá trị không hợp, đem dẫn đến giao dịch thất bại, nạp tiền thẻ cũng có thể là mất đi hiệu lực";
      this.strOneDescribeChar = StringManager.wenZi(flagInfo, StringManager.getNewLineW() - 12);
      this.setGrrdTableFrom();
      this.setButton(1, 0, 2);
      break;
    case - 19 : FormDes.getInstance().showForm((byte) - 19);
      break;
    case - 18 : massageInfo = ((String[]) Param.getInstance().MALL_SHOW_LIST.elementAt(getInstance().getOneMove()))[5];
      this.strOneDescribeChar = StringManager.wenZi(massageInfo, StringManager.getNewLineW() - 12);
      this.setGrrdTableFrom();
      this.setButton(1, 0, 2);
      break;
    case - 16 : this.strOneTitlestr = "Nạp xu";
      String rechargeInfo = ((String[]) Param.getInstance().MALL_CHANNEL_VLIST.elementAt(Integer.parseInt(_title)))[5];
      this.strOneDescribeChar = StringManager.wenZi(rechargeInfo, StringManager.getNewLineW() - 12);
      this.setGrrdTableFrom();
      Param.getInstance().MALL_SHOW_LIST = new Vector(2, 2);
      String typeID = ((String[]) Param.getInstance().MALL_CHANNEL_VLIST.elementAt(Integer.parseInt(_title)))[2];
      for (int i = 0; i < Param.getInstance().MALL_CHANNEL_SUB_VLIST.size(); ++i) {
        subID = ((String[]) Param.getInstance().MALL_CHANNEL_SUB_VLIST.elementAt(i))[2];
        if (typeID.equals(subID)) {
          Param.getInstance().MALL_SHOW_LIST.addElement(Param.getInstance().MALL_CHANNEL_SUB_VLIST.elementAt(i));
        }
      }
      this.shtMenuMoveLength = (short) Param.getInstance().MALL_SHOW_LIST.size();
      this.setButton(1, 0, 2);
      break;
    case - 15 :
      //BALO menu bên trái
      String extendInfo = "Mỗi gói riêng lẻ có thể được mở rộng riêng biệt và phí cho nhiều lần mở rộng sẽ dần dần tăng lên.";
      this.strOneDescribeChar = StringManager.wenZi(extendInfo, StringManager.getNewLineW() - 12);
      this.setGrrdTableFrom();
      Param.getInstance().MALL_SHOW_LIST = Param.MALL_EXTEND_LIST;
      this.shtMenuMoveLength = (short) Param.getInstance().MALL_SHOW_LIST.size();
      this.setButton(1, 0, 2);
      break;
    case - 11 : this.strsTitle = Param.MALL_TAB_LIST;
      this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, (byte) 0);
      this.tabStyleInstance.TabFocuse = true;
      this.setGrrdTableFrom();
      int boxW = this.fromTable.getCell(2, 1).getCellW() - 12 - 16;
      int boxH = Macro.SCREEN_HEIGHT - 31 - (this.tabStyleInstance.GettabBottomY + 2) - 2;
      int packHeight = (boxH >> 1) - (Macro.FONTHEIGHT >> 1);
      Param.getInstance().personalPackage = new PackageBox(14, this.tabStyleInstance.GettabBottomY + 8, boxW, packHeight, Param.MALL_BOX_NUM[0], false);
      if (UiSkin.enabled()) {
        // o to (icon HD) lap kin khung tren thay vi luoi 22px nho xiu o giua: chon so cot cho o lon nhat ma van hien du hang
        int maxN = 1;
        for (int t = 0; Param.MALL_BOX_NUM != null && t < Param.MALL_BOX_NUM.length; t++) maxN = Math.max(maxN, Param.MALL_BOX_NUM[t] & 0xFF);
        int innerW = boxW - 24, innerH = packHeight - 8;
        int bestCell = 22, bestCols = 8;
        for (int cols = 8; cols <= 16; cols++) {
          int rows = (maxN + cols - 1) / cols;
          int cell = Math.min(innerW / cols - 3, (innerH + 3) / rows - 3);
          cell = Math.min(cell, 46);
          if (cell > bestCell) {
            bestCell = cell;
            bestCols = cols;
          }
        }
        PackageBox pb = Param.getInstance().personalPackage;
        pb.setModern(bestCell, bestCols, -1);   // -1: khong ve o khoa (cua hang)
        pb.packageX = 14 + ((boxW - (bestCols * (bestCell + 3) - 3)) >> 1);
        pb.packageY = this.tabStyleInstance.GettabBottomY + 2 + 4 + 6;
      }
      this.setShangChengRes(0);
      break;
    case - 7 : this.initProperty();
      break;
    case - 6 : Param.getInstance().playerColne = ((ORPlayer) Param.getInstance().oSelectRole).colnePlayerBaseData();
      Param.getInstance().playerColne.pushTask((byte) 0, Param.getInstance().playerColne.bytDirection, (byte) 1);
      this.setRoleAttribute(4);
      this.rView = new RoleViewStyle((short)(Macro.SCREEN_WIDTH - 115 >> 1), (short) 40, true, true, true, true);
      if (UiSkin.enabled()) this.initOtherViewModern();
      break;
    case - 5 : this.setEquipImage(Param.getInstance().hPackageEquip);
      this.bytMoveType = 0;
      this.bytRoleMove = 0;
      this.setRoleSee();
      this.setInfoContent(Param.getInstance().hPackageEquip, this.bytRoleMove);
      break;
    case 9:
      this.setTradeEquip();
      this.bytMoveType = 1;
      this.shtOneMenuMove = 0;
      this.blnCursor = false;
      this.myDealBoxMove = -1;
      this.setButton(1, 4, 2);
      break;
    case 10:
    case 33:

      if (_menustate == 10) {
        this.strTabTitlestr = STR_PACK_LIST;
      }
      /*else if (_menustate == 33) {
                 this.strTabTitlestr = IDefines.MENU_UI_PET_TAB_TITLE;
                 this.blnTabPet = true;
                 }
                 * */

      if (_title == "Sủng vật") {
        this.strTabTitlestr = IDefines.MENU_UI_PET_TAB_TITLE;
        this.blnTabPet = true;
      }
      this.initPack();
      this.setEquipImage(this.blnTabPet ? Param.getInstance().hPetPackEquip: Param.getInstance().hPackageEquip);
      if (Param.getInstance().EquipIndex != -1) {
        this.bytMoveType = 1;
      } else {
        this.bytMoveType = 2;
      }
      this.bytRoleMove = 0;
      this.bytPropMove = 0;
      if (_title == "Sủng vật") {
        this.setPetList();
        NetSend.getInstance().sendPetHandle((byte) 1, 0);
      } else {
        this.setRoleEquip();
      }

      this.blnTab = true;
      if (this.blnTabPet) {
        Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
      } else {
        Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
      }
      Param.getInstance().playerColne.pushTask((byte) 0, Param.getInstance().playerColne.bytDirection);
      Param.getInstance().playerColne.setRoleAnimation(true);

      break;
    case 11:
      this.initInlay();
      break;
    case 21:
    case 22:
    case 36:
    case 37:
    case 38:
    case 39:
      this.initPack();
      break;
    case 31:
      this.mailPackageBoxX = (Macro.SCREEN_WIDTH - Macro.PROPRECT_WIDTH * 24) / 2;
      this.mailPackageBoxY = 79;
      this.mailPackageBoxW = 192;
      this.strsTitle = this.strOneMenuOption;
      if (this.bytMailSubtabIndex == 0) {
        this.tabStyleInstance.initTabStyle((short) 8, (short) 38, (short)((Macro.SCREEN_WIDTH - 8) - 8), (short) 32, this.strsTitle, this.bytMailSubtabIndex);
      }
      this.tabStyleInstance.TabFocuse = true;
      this.bytMailMove = 0;
      Param.getInstance().personalPackage = new PackageBox(this.mailPackageBoxX, this.mailPackageBoxY, this.mailPackageBoxW, 22 * (Param.getInstance().packageBoxMaxNum / 8 + 1), Param.getInstance().packageBoxMaxNum, false);
      break;
    case 34:
      this.initFaction(Param.getInstance().vCommonList);
      break;
    case 35:
      this.strsTitle = IDefines.TEAM_UI_TITLE_NAME;
      this.setRoleList(_menustate, Param.getInstance().vTeam);
      this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, this.bytChatTeam);
      this.tabStyleInstance.TabFocuse = true;
      this.setGrrdTableFrom();
      this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
      break;
    case 42:
      this.clearMove();
      this.bytTitleMove = Param.getInstance().bytChatNoteType;
      this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, IDefines.CHAT_TITLE_NAME, this.bytTitleMove);
      this.tabStyleInstance.TabFocuse = true;
      this.setGrrdTableFrom();
      this.setButton(1, 4, 2);
      this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
      this.shtWordMoveY = 0;
      this.setTitlePlace((byte) 8);
      Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
      break;
    case 58:
      this.setPropRect((short)(Macro.FONTHEIGHT * 2 + 9 + 2 + Macro.shtRectHeight), Macro.shtRectHeight);
      this.bytMoveType = 1;
      this.bytPetMove = 0;
      this.bytPropMove = 0;
      break;
    case 60:
      this.initSet();
      break;
    case 61:
      this.bytTitleMove = 0;
      if (openSkillTab > 0 && openSkillTab < IDefines.SKILL_FIGHT_TAB_TITLE.length) {
        this.bytTitleMove = openSkillTab;      // mo thang tab Thien Thu tu nut o tui do
      }
      openSkillTab = 0;
      this.iniSkillOccBefore();
      this.iniSkillOccLater();
      this.iniSkillBook();
      this.strsTitle = IDefines.SKILL_FIGHT_TAB_TITLE;
      this.setTitlePlace((byte) this.strsTitle.length);
      if (this.bytTitleMove <= 1) {
        this.initTransVocationSkillList(this.bytTitleMove);
      }
      this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, this.bytTitleMove, Macro.SCREEN_WIDTH, (short) IDefines.MENU_UI_SKILL_FIGHT_TAB_FRAME_HEIGHT);
      if (this.bytTitleMove == 2) {
        this.initSkillBookList();
      }
      this.setGrrdTableFrom();
      this.bytWordMaxH = (byte)((IDefines.MENU_UI_SKILL_FIGHT_TAB_FRAME_HEIGHT - 25) / Macro.FONTHEIGHT);
      break;
    case 63:
      this.clearTaskInfo();
      if (Param.getInstance().imgTaskThru == null) {
        var10000 = Param.getInstance();
        ImageManager.getInstance();
        var10000.imgTaskThru = ImageManager.CreateImage("done", "ui");
      }
      this.strsTitle = IDefines.TASK_UI_TITLE_NAME;
      this.setTitlePlace((byte) this.strsTitle.length);
      this.setTaskType();
      this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, this.bytTitleMove);
      this.tabStyleInstance.TabFocuse = true;
      this.setGrrdTableFrom();
      this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
      this.shtWordMoveY = 0;
      break;
    case 64:
      this.clearTaskInfo();
      this.bytTitleMove = 0;
      this.setLifeSkillType();
      this.strsTitle = new String[] {
        "Kỹ năng 1",
        "Kỹ năng 2"
      };
      this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, byteSkill);
      this.tabStyleInstance.TabFocuse = true;
      this.setGrrdTableFrom();
      this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
      break;
    case 65:
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
      Param.getInstance().packageBoxMaxNum = 16;
      byte propheight = (byte)(this.gridTable.getCell(2, 1).cell_y + Macro.FONTHEIGHT + this.strboxwidth);
      this.setPropRect(propheight, this.shtRectDownH);
      this.setEquipImage(Param.getInstance().hPackageEquip);
    }
    this.bytMenuState = _menustate;
  }

  public void setShangChengRes(int index) {
    if (Param.getInstance().hMallPackage != null) {
      int list = Param.getInstance().hMallPackage.size();
      if (list > 0) {
        Hashtable _temp = (Hashtable) Param.getInstance().hMallPackage.get(new Integer(index));
        if (_temp != null) {
          Enumeration e = _temp.elements();
          while (e.hasMoreElements()) {
            PackageObject poTemp = (PackageObject) e.nextElement();
            String strName = poTemp.strName;
            short iconId = poTemp.shtIcon;
            GameUI.getInstance().addObjectImg(iconId, "prop");
          }
        }
      }
    }
  }

  private void setSkill() {
    if (this.bytTitleMove != 0 && this.bytTitleMove != 1) {
      if (this.bytTitleMove == 2) {
        this.initSkillBookList();
      }
    } else {
      this.initTransVocationSkillList(this.bytTitleMove);
    }
  }

  private void initTransVocationSkillList(byte id) {
    label64: {
      label48: {
        this.clearMove();
        this.shtMenuMoveLength = 0;
        if (id == 0) {
          if (Param.getInstance().vSkillOccupationBefore == null) {
            break label48;
          }
        } else if (Param.getInstance().vSkillOccupationLater == null) {
          break label48;
        }
        if (id == 0) {
          if (!Param.getInstance().vSkillOccupationBefore.isEmpty()) {
            break label64;
          }
        } else if (!Param.getInstance().vSkillOccupationLater.isEmpty()) {
          break label64;
        }
      }
      this.shtMenuMoveLength = 0;
      this.setButton(1, 100, 2);
      return;
    }
    this.shtMenuMoveLength = id == 0 ? (short) Param.getInstance().vSkillOccupationBefore.size() : (short) Param.getInstance().vSkillOccupationLater.size();
    for (short i = 0; i < (id == 0 ? Param.getInstance().vSkillOccupationBefore.size() : Param.getInstance().vSkillOccupationLater.size()); ++i) {
      short _imgId = ((SkillObject)(id == 0 ? Param.getInstance().vSkillOccupationBefore.elementAt(i) : Param.getInstance().vSkillOccupationLater.elementAt(i))).shtIcon;
      GameUI.getInstance().addObjectImg(_imgId, "prop");
    }
    Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
    this.setButton(1, 4, 2);
  }

  public void initSkillBookList() {
    this.clearMove();
    this.shtMenuMoveLength = 0;
    this.shtMenuMoveLength = (short) Param.getInstance().vSkillBook.size();
    for (int i = 0; i < this.shtMenuMoveLength; ++i) {
      PackageObject po = (PackageObject) Param.getInstance().vSkillBook.elementAt(i);
      if (po.intId != 0) {
        short _imgId = po.shtIcon;
        GameUI.getInstance().addObjectImg(_imgId, "prop");
      }
    }
    if (this.shtMenuMoveLength != 3) {
      DebugFrame.getInstance().logIn("Error!  天书默认Debug数量只能为3!");
    }
    this.setButton(1, 4, 2);
  }

  public void setGmAppraise() {
    Param.getInstance().intGMQuizTimer = 0;
    GameUI.getInstance().delRoleStateIcon((short) 4);
    if (Param.getInstance().IntRgbColor == null) {
      Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
    }
    this.strOneDescribeChar = StringManager.wenZi("Vui lòng cho chúng tôi đánh giá về dịch vụ này:", StringManager.getNewLineW());
    this.shtMenuMoveLength = (short) this.strOneDescribeChar.length;
    this.setState((byte) - 83, "Phục vụ đánh giá");
    this.strOneMenuOption = new String[] {
      "Tuyệt vời",
      "Hài lòng",
      "",
      "Không hài lòng"
    };
    this.shtMenuMoveLength = (short) this.strOneMenuOption.length;
    this.setNpcDialog();
    this.clearMove();
    this.setButton(1, 0, 2);
  }

  public void setWordMove() {
    this.shtWordMoveY = 0;
    this.shtIOMoveY = 0;
    this.intTimer = 3000;
    this.bytWordMoveStep = 2;
  }

  public void clearMove() {
    this.shtOneMenuMove = 0;
    this.shtOneMenuRoll = 0;
    this.bytPropMove = 0;
    this.setWordMove();
  }

  public void drawWordMove_Y(Graphics g, String[] _str, short _y, short _h) {
    if (_str != null) {
      if (this.intTimer <= 0 && _str.length * Macro.FONTHEIGHT > _h) {
        this.shtWordMoveY = (short)(this.shtWordMoveY - this.bytWordMoveStep);
        if (this.shtWordMoveY < -(_str.length * Macro.FONTHEIGHT)) {
          this.shtWordMoveY = _h;
        }
      }
      g.setClip(0, _y, Macro.SCREEN_WIDTH, _h + 2);
      GameUI.getInstance().drawWordMove(g, _str, 15, _y + this.shtWordMoveY, (byte) 20);
      g.setClip(0, 0, Macro.SCREEN_WIDTH, this.MENU_HEIGHT + 18);
    }
  }

  public void drawWordMove_Y2(Graphics g, String[] _str, short _x, short _y, short _h) {
    if (_str != null) {
      if (this.intTimer <= 0 && _str.length * Macro.FONTHEIGHT > _h) {
        this.shtWordMoveY = (short)(this.shtWordMoveY - this.bytWordMoveStep);
        if (this.shtWordMoveY < -(_str.length * Macro.FONTHEIGHT)) {
          this.shtWordMoveY = _h;
        }
      }
      g.setClip(0, _y, Macro.SCREEN_WIDTH, _h + 2);
      GameUI.getInstance().drawWordMove(g, _str, _x, _y + this.shtWordMoveY, (byte) 20);
      g.setClip(0, 0, Macro.SCREEN_WIDTH, this.MENU_HEIGHT + 18);
    }
  }

  public void drawWordMove_Y_Color(Graphics g, short _y, short _h) {
    if (GameUI.getInstance().vsColorInfo != null) {
      if (this.intTimer <= 0 && GameUI.getInstance().vsColorInfo.length * Macro.FONTHEIGHT > _h) {
        this.shtWordMoveY = (short)(this.shtWordMoveY - this.bytWordMoveStep);
        if (this.shtWordMoveY < -(GameUI.getInstance().vsColorInfo.length * Macro.FONTHEIGHT)) {
          this.shtWordMoveY = _h;
        }
      }
      g.setClip(0, _y, Macro.SCREEN_WIDTH, _h + 2);
      for (short i = 0; i < GameUI.getInstance().vsColorInfo.length; ++i) {
        int _x = 24;
        int _yy = _y + i * Macro.FONTHEIGHT + this.shtWordMoveY;
        for (short j = 0; j < GameUI.getInstance().vsColorInfo[i].size(); ++j) {
          int _color = ((ChatContent) GameUI.getInstance().vsColorInfo[i].elementAt(j)).fontColor;
          String _name = ((ChatContent) GameUI.getInstance().vsColorInfo[i].elementAt(j)).character;
          g.setColor(_color);
          g.drawString(_name, _x, _yy, 20);
          _x += Macro.font.stringWidth(_name);
        }
      }
      g.setClip(0, 0, Macro.SCREEN_WIDTH, this.MENU_HEIGHT + 18);
    }
  }

  private void drawMackStuffMove(Graphics g, MakeObject _mo, short _y, short _h) {
    short _x = 12;
    if (_mo.strMaterialName.length * Macro.FONTHEIGHT > _h && this.intTimer <= 0) {
      this.shtIOMoveY = (short)(this.shtIOMoveY - this.bytWordMoveStep);
      if (this.shtIOMoveY < -(_mo.strMaterialName.length * Macro.FONTHEIGHT)) {
        this.shtIOMoveY = _h;
      }
    }
    g.setClip(0, _y, Macro.SCREEN_WIDTH, _h);
    for (byte i = 0; i < _mo.strMaterialName.length; ++i) {
      Image img = GameUI.getInstance().getObjectImg(_mo.shtMaterialNameIcon[i]);
      if (img != null) {
        if (Macro.FONTHEIGHT > img.getHeight() && img.getWidth() <= 18) {
          int s = Math.min(Macro.FONTHEIGHT, 18);   // chu bat dau cach 18: icon khong de len chu
          base.HdWorld.drawIconFill(g, img, _x, _y + this.shtIOMoveY + i * Macro.FONTHEIGHT + ((Macro.FONTHEIGHT - s) >> 1), s, 100);
        } else {
          base.HdWorld.drawImage(g, img, _x, _y + this.shtIOMoveY + i * Macro.FONTHEIGHT, 20);
        }
        g.setColor(_mo.intMaterialColor[i]);
        g.drawString(_mo.strMaterialName[i], _x + 18, _y + this.shtIOMoveY + i * Macro.FONTHEIGHT, 20);
        g.drawString(_mo.shtNowNum[i] + "/" + _mo.shtMaterialNum[i], Macro.SCREEN_WIDTH - 12, _y + this.shtIOMoveY + i * Macro.FONTHEIGHT, 24);
      }
    }
    DCanvas.getInstance().clearScreen();
  }

  private void initPersonalShop() {
    GridTable personalShopTable = new GridTable((short) 0, (short) 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, (short) 4, (short) 1, new short[] {
      15,
      22,
      37,
      64
    },
    new short[] {
      100
    });
    this.personalShopSellPackageBoxX = (short)(personalShopTable.getCell(2, 1).getCellX() + 13 + 3);
    this.personalShopSellPackageBoxY = personalShopTable.getCell(2, 1).getCellY();
    this.personalShopSellPackageBoxW = (short)(personalShopTable.getCell(2, 1).getCellW() - 26 - 6);
    this.personalShopSellPackageBoxH = personalShopTable.getCell(2, 1).getCellH();
    this.personalShopPersonalPackageTabY = (short)(personalShopTable.getCell(3, 1).getCellY() + 10);
    this.personalShopPersonalPackageTabW = (short)(personalShopTable.getCell(3, 1).getCellW() - 26 - 6);
    this.personalShopPersonalPackageTabH = 32;
    this.tabStyleInstance.initTabStyle(this.personalShopSellPackageBoxX, this.personalShopPersonalPackageTabY, this.personalShopPersonalPackageTabW, this.personalShopPersonalPackageTabH, IDefines.MENU_UI_PERSONAL_SHOP_TAB, (byte) 0);
    this.personalPackageY = (short)(this.personalShopPersonalPackageTabY + this.personalShopPersonalPackageTabH);
    int sellPackageBoxX = this.personalShopSellPackageBoxX + 8;
    int sellPackageBoxY = this.personalShopSellPackageBoxY + 2;
    int sellPackageBoxW = this.personalShopSellPackageBoxW - 16;
    int sellPackageBoxH = this.personalShopSellPackageBoxH;
    this.personalShopSellPackage = new PackageBox(sellPackageBoxX, sellPackageBoxY, sellPackageBoxW, sellPackageBoxH, Param.getInstance().bytShopBag, false);
    int personalPackageBoxY = this.personalPackageY;
    Param.getInstance().personalPackage = new PackageBox(sellPackageBoxX, personalPackageBoxY, sellPackageBoxW, Macro.SCREEN_HEIGHT - 32 - this.tabStyleInstance.GettabBottomY, Param.getInstance().bytTaskBag, true);
    this.strLineFeed = StringManager.wenZi(PERSONAL_SHOP_OPERATE_PROMPT, this.personalShopPersonalPackageTabW);
    this.personalShopState = 2;
  }

  private void cleanPersonalShop() {
    Param.getInstance().hShopPackage = null;
    Param.getInstance().hImgObject = null;
    this.personalShopSellPackage = null;
    Param.getInstance().personalPackage = null;
  }

  private void drawPersonalShop() {
    DCanvas.getInstance().drawTileTextBG(DCanvas.gameG, this.strOneTitlestr);
    DrawBase.drawBox(this.personalShopSellPackageBoxX, this.personalShopSellPackageBoxY, this.personalShopSellPackageBoxW, this.personalShopSellPackageBoxH, IDefines.MENU_UI_PERSONAL_SHOP_SELL_PACKAGE_BOX_BORDER, true);
    this.personalShopSellPackage.draw(Param.getInstance().hShopPackage);
    this.tabStyleInstance.drawTabStyle(DCanvas.gameG);
    DrawBase.drawBox(this.personalShopSellPackageBoxX, this.personalPackageY, this.personalShopPersonalPackageTabW, Macro.SCREEN_HEIGHT - this.personalPackageY - 40, IDefines.MENU_UI_PERSONAL_SHOP_PERSONAL_PACKAGE_BOX_BORDER, true);
    Param.getInstance().personalPackage.draw(Param.getInstance().hPackage);
    this.drawMoney(DCanvas.gameG, ORPMe.Gold, -1, this.MENU_HEIGHT, true);
  }
  public boolean isAnotherTab = true;

  public void setPersonalShopPackageMessage() {
    if (this.personalShopPersonalPackageTabIndex != this.tabStyleInstance.getTabCurrentIndex()) {
      this.personalShopPersonalPackageTabIndex = this.tabStyleInstance.getTabCurrentIndex();
      switch (this.tabStyleInstance.getTabCurrentIndex()) {
      case 0:
        this.isAnotherTab = true;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendShop_OpenBag((byte) 1);
        break;
      case 1:
        this.isAnotherTab = false;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendShop_OpenBag((byte) 2);
        break;
      case 2:
        this.isAnotherTab = false;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendShop_OpenBag((byte) 3);
        break;
      case 3:
        this.isAnotherTab = false;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendShop_OpenBag((byte) 5);
      }
    }
  }

  private void updatePersonalShop(byte event) {
    String[] personalShopMenu;
    DebugFrame.getInstance().logIn("====updatePersonalShop event: " + event + "  | personalShopState: " + this.personalShopState);
    personalShopMenu = (String[]) null;
    label86: switch (this.personalShopState) {
    case 0:
      switch (event) {
      case 1:
        if (this.personalShopSellPackage.getLineIndex() > 0) {
          this.personalShopSellPackage.getKeyUp();
          this.setInfoContent(Param.getInstance().hShopPackage, this.personalShopSellPackage.getCellBoxIndex());
        }
        break label86;
      case 2:
        if (this.personalShopSellPackage.getLineIndex() < this.personalShopSellPackage.getLineNum() - 1) {
          this.personalShopSellPackage.getKeyDown();
          this.setInfoContent(Param.getInstance().hShopPackage, this.personalShopSellPackage.getCellBoxIndex());
        } else {
          this.personalShopSellPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = true;
          this.personalShopState = 1;
        }
        break label86;
      case 3:
        this.personalShopSellPackage.getKeyLeft();
        this.setInfoContent(Param.getInstance().hShopPackage, this.personalShopSellPackage.getCellBoxIndex());
        break label86;
      case 4:
        this.personalShopSellPackage.getKeyRight();
        this.setInfoContent(Param.getInstance().hShopPackage, this.personalShopSellPackage.getCellBoxIndex());
        break label86;
      case 5:
        if (ORPMe.ME.blnStall) {
          personalShopMenu = new String[] {
            MENU_CLOSE_SHOP
          };
        } else if (Param.getInstance().hShopPackage != null && Param.getInstance().hShopPackage.containsKey(new Integer(this.personalShopSellPackage.getCellBoxIndex()))) {
          personalShopMenu = new String[] {
            SHOP_MENU_LOOK_PROPERTY,
            SHOP_MENU_UPDATE_PRICE,
            SHOP_MENU_REPEAL_GOODS,
            SHOP_MENU_OPEN_SHOP,
            MENU_CLOSE_SHOP,
            SHOP_MENU_UPDATE_SHOP_NAME
          };
        } else {
          personalShopMenu = new String[] {
            SHOP_MENU_OPEN_SHOP,
            MENU_CLOSE_SHOP,
            SHOP_MENU_UPDATE_SHOP_NAME
          };
        }
      default:
        break label86;
      }
    case 1:
      switch (event) {
      case 1:
        this.tabStyleInstance.TabFocuse = false;
        this.personalShopSellPackage.setFocal(true);
        this.personalShopState = 0;
        this.setInfoContent(Param.getInstance().hShopPackage, this.personalShopSellPackage.getCellBoxIndex());
        break;
      case 2:
        this.tabStyleInstance.TabFocuse = false;
        Param.getInstance().personalPackage.setFocal(true);
        this.personalShopState = 2;
        this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        break;
      case 3:
        this.tabStyleInstance.getTabCurrentKeyLeft();
        this.setInfoContent((Hashtable) null, -1);
        break;
      case 4:
        this.tabStyleInstance.getTabCurrentKeyRight();
        this.setInfoContent((Hashtable) null, -1);
        break;
      case 5:
        if (ORPMe.ME.blnStall) {
          personalShopMenu = new String[] {
            MENU_CLOSE_SHOP
          };
        } else {
          personalShopMenu = new String[] {
            SHOP_MENU_OPEN_SHOP,
            MENU_CLOSE_SHOP,
            SHOP_MENU_UPDATE_SHOP_NAME
          };
        }
      }
      this.setPersonalShopPackageMessage();
      break;
    case 2:
      switch (event) {
      case 1:
        if (Param.getInstance().personalPackage.getLineIndex() > 0) {
          Param.getInstance().personalPackage.getKeyUp();
          this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        } else {
          Param.getInstance().personalPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = true;
          this.personalShopState = 1;
        }
        break;
      case 2:
        if (Param.getInstance().personalPackage.getLineIndex() < Param.getInstance().personalPackage.getLineNum() - 1) {
          Param.getInstance().personalPackage.getKeyDown();
          this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        }
        break;
      case 3:
        Param.getInstance().personalPackage.getKeyLeft();
        this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        break;
      case 4:
        Param.getInstance().personalPackage.getKeyRight();
        this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        break;
      case 5:
        if (ORPMe.ME.blnStall) {
          personalShopMenu = new String[] {
            MENU_CLOSE_SHOP
          };
        } else if (Param.getInstance().hPackage != null && Param.getInstance().hPackage.containsKey(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))) {
          personalShopMenu = new String[] {
            SHOP_MENU_LOOK_PROPERTY,
            SHOP_MENU_GOODS_SHELVE,
            SHOP_MENU_OPEN_SHOP,
            MENU_CLOSE_SHOP,
            SHOP_MENU_UPDATE_SHOP_NAME
          };
        } else {
          personalShopMenu = new String[] {
            SHOP_MENU_OPEN_SHOP,
            MENU_CLOSE_SHOP,
            SHOP_MENU_UPDATE_SHOP_NAME
          };
        }
      }
    }
    if (personalShopMenu != null && !personalShopMenu.equals("")) {
      GameUI.getInstance().setTwoMenu(this.bytMenuState, personalShopMenu, (byte) 5);
    }
    if (event == 6) {
      if (GameUI.getInstance().vsColorInfo != null) {
        GameUI.getInstance().vsColorInfo = null;
        Param.getInstance().blnColorInfo = false;
      }
      Param.getInstance().bytNpcDataType = -1;
      if (this.bytTwoMenuState != 0) {
        this.bytTwoMenuState = 0;
        this.setButton(1, 4, 2);
      } else {
        this.setBackSystem();
        this.cleanPersonalShop();
      }
    }
  }

  private void updatePersonalShopTouch() {

    if (DCanvas.getInstance().IsPointerDown(this.personalShopSellPackage.getShowX(), this.personalShopSellPackage.getShowY(), this.personalShopSellPackage.getShowW(), this.personalShopSellPackage.getShowH())) {
      if (this.personalShopState != 0) {
        this.tabStyleInstance.TabFocuse = false;
        Param.getInstance().personalPackage.setFocal(false);
        this.personalShopSellPackage.setFocal(true);
        this.personalShopState = 0;
      }
    } else if (DCanvas.getInstance().IsPointerDown(this.personalShopSellPackageBoxX, this.personalShopPersonalPackageTabY, this.personalShopPersonalPackageTabW, this.personalShopPersonalPackageTabH)) {
      if (this.personalShopState != 1) {
        DebugFrame.getInstance().logIn("====updatePersonalShopTouch ");
        this.tabStyleInstance.TabFocuse = true;
        this.personalShopSellPackage.setFocal(false);
        Param.getInstance().personalPackage.setFocal(false);
        this.personalShopState = 1;
      }
    } else if (DCanvas.getInstance().IsPointerDown(Param.getInstance().personalPackage.getShowX(), Param.getInstance().personalPackage.getShowY(), Param.getInstance().personalPackage.getShowW(), Param.getInstance().personalPackage.getShowH()) && this.personalShopState != 2) {
      this.tabStyleInstance.TabFocuse = false;
      this.personalShopSellPackage.setFocal(false);
      Param.getInstance().personalPackage.setFocal(true);
      this.personalShopState = 2;
    }
    this.personalShopSellPackage.getTouch();
    this.tabStyleInstance.getTabCurrentIndexByPointer();
    this.setPersonalShopPackageMessage();
    Param.getInstance().personalPackage.getTouch();
  }

  /** Tui do / trang bi dang mo (khung hien dai): ve the gioi game lam nen thay vi nen den. */
  public boolean wantsWorldBackdrop() {
    if (!this.packModern || FullInfo.getInstance() != null || this.bytTwoMenuState == 2) {
      return false;
    }
    switch (this.bytMenuState) {
    case -70: case 10: case 21: case 22: case 33: case 36: case 37: case 38: case 39:
      return true;
    default:
      return false;
    }
  }

  public void paint(Graphics g) {
    try {
      this.paintInner(g);
    } finally {
      this.endCompact(g);   // luon tra lai do rong man hinh that
    }
  }

  private void paintInner(Graphics g) {

    if (FullInfo.getInstance() != null) {
      FullInfo.getInstance().paint(g);
    } else if (this.bytTwoMenuState != 2) {
      switch (this.bytMenuState) {
      case - 127 : this.drawTaskMessage(g);
        break;
      case - 113 : this.drawFullTiTle(g, this.strOneTitlestr, this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
        if (this.strsTitle != null) {
          this.drawMenuTitle(g);
          this.drawMenuTitleName(g);
        }
        this.drawOption(g, this.bytMenuState, this.vTempVessel, (short) 12, (short)(Macro.FONTHEIGHT * 2 + 16), this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
        break;
      case - 91 : this.drawNpcList(g);
        break;
      case - 84 : this.drawServeInfo(g);
        break;
      case - 83 : case - 80 : this.drawHelpOption(g);
        break;
      case - 82 : this.drawMoveKey(g);
        break;
      case - 81 : this.drawShortcut(g);
        break;
      case - 72 : case - 35 : this.drawPersonalShop();
        break;
      case - 70 : case 10:
      case 21:
      case 22:
      case 33:
      case 36:
      case 37:
      case 38:
      case 39:
        this.drawPack(g);
        if (this.blnTabPet && !this.blnTab) {
          this.drawPetGoodList(g);

        }
        break;
      case - 51 : this.drawRankList(g);
        break;
      case - 50 : this.drawPartnerList(g);
        break;
      case - 49 : this.drawMacroChat(g);
        break;
      case - 48 : this.drawMasterList(g);
        break;
      case - 47 : this.drawMailRecv(Param.getInstance().vCommonList, g);
        break;
      case - 46 : case - 44 : case - 38 : this.drawImageOption(Param.getInstance().vCommonList, g);
        break;
      case - 43 : this.drawNpcStorage(g);
        break;
      case - 40 : this.drawTitlTabBackGround(g, "Tìm kiếm người chơi");
        break;
      case - 39 : this.drawNpcShop(g);
        if (this.blnTabPet && !this.blnTab) {
          this.drawPetGoodList(g);
        }
      case - 37 : case - 19 : case - 10 : case - 5 : default:
        break;
      case - 36 : this.drawEmailList(g, Param.getInstance().vCommonList);
        break;
      case - 34 : this.drawImageOption(Param.getInstance().vInfoContent, g);
        break;
      case - 33 : case - 32 : this.drawFriendOption(g);
        break;
      case - 31 : this.drawFriendOption(g);
        break;
      case - 26 : this.drawMassage(g);
        break;
      case - 25 : if (Macro.hNetList != null && Macro.hNetList.size() != 0) {
          String massageInfo = "";
          String strCon = "";
          for (int i = 0; i < Macro.hNetList.size(); ++i) {
            strCon = (String) Macro.hNetList.get(new Integer(i));
            massageInfo = massageInfo + (String) Macro.hNetList.get(new Integer(i));
          }
          this.strOneDescribeChar = StringManager.wenZi(massageInfo, StringManager.getNewLineW() - 12);
          this.scrolltext.setText(this.strOneDescribeChar);
        }
        this.drawMassage(g);
        break;
      case - 24 : case - 22 : case - 20 : case - 18 : this.drawMallAlert(g);
        break;
      case - 16 : this.drawMallPackList(g, (byte) - 16);
        break;
      case - 15 : this.drawMallPackList(g, (byte) - 15);
        break;
      case - 11 : this.drawShopPropList(g);
        break;
      case - 7 : this.drawRoleInfo(g);
        break;
      case - 6 : short _y = (short)(Macro.FONTHEIGHT * 2 + 9 + this.shtRectUpH + 13);
        this.drawORoleInfo(g);
        if (Param.getInstance().oSelectRole == null && Param.getInstance().vOptionPlace == null) {
          GameControl.getInstance().delUIbase(3);
          return;
        }
        break;
      case - 1 : this.drawPetProp(g);
        break;
      case 1:
        this.drawNpcOneDialog(g);
        break;
      case 11:
        this.drawInlay(g);
        break;
      case 31:
        this.drawMailSendGood(g);
        break;
      case 34:
        this.drawFaction(g);
        break;
      case 35:
        this.drawTroopImageOption(g);
        break;
      case 42:
        this.drawChatNote(g);
        break;
      case 58:
        this.drawPetGoodList(g);
        if (this.bytMoveType == 0) {
          this.drawPetRect(g, this.bytMoveType, this.bytPetMove, (short) 0, (short) 0);
        } else {
          this.drawPetRect(g, this.bytMoveType, this.bytPropMove, this.shtOneMenuMove, this.shtOneMenuRoll);
        }
        break;
      case 60:
        this.drawSetting(g);
        break;
      case 61:
        this.drawSkillList(g);
        break;
      case 63:
        this.drawTaskList(g);
        break;
      case 64:
        this.drawLifeSkill(g);
        break;
      case 65:
        this.drawLifeSkillPurification(g, "Chiết xuất");
      }
      if (DCanvas.getInstance().UHandle == null && !this.waitingNpcMenu()) {
        if (DCanvas.getInstance().UDialog == null || DCanvas.getInstance().UDialog != null && this.bytDelState == 9 && this.bytButtonType != null) {
          // "Thao Tac" giu lai: danh sach trong (vd Thu chua co thu) chi vao duoc menu thao tac qua nut nay
          // nhan nut theo dung viec: nhan / tra nhiem vu
          if (this.bytButtonType[1] == 12 && this.bytButtonType[2] == 2) DCanvas.labelLeft("Nhận nhiệm vụ");
          else if (this.bytButtonType[1] == 13 && this.bytButtonType[2] == 2) DCanvas.labelLeft("Trả nhiệm vụ");
          DCanvas.getInstance().drawSoftkey(g, this.bytButtonType[0], this.bytButtonType[1], this.bytButtonType[2], this.blnIsThis);
        }
        if (Param.popupDialogInstance.getIsShow() && (this.bytMenuState == 1 || this.bytMenuState == 10 || this.bytMenuState == 39 || this.bytMenuState == -70 || this.bytMenuState == 36 || this.bytMenuState == 38 || this.bytMenuState == 37 || this.bytMenuState == -72 || this.bytMenuState == -35 || this.bytMenuState == 37 || this.bytMenuState == 11 || this.bytMenuState == -11 || this.bytMenuState == -127 || this.bytMenuState == -81 || this.bytMenuState == -39 || this.bytMenuState == -43 || this.bytMenuState == -6)) {
          Param.popupDialogInstance.drawPopupDialog(g);
        }
      }
      if (this.twodialog != null) {
        this.twodialog.paint(g);
      }
    }
  }

  private void drawSkillList(Graphics g) {
    this.drawTitlTabBackGround(g, this.strOneTitlestr);
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    DrawBase.drawBox(8, this.tabStyleInstance.GettabBottomY + 1, Macro.SCREEN_WIDTH - 12 - 4 - this.scroll_OFF, Macro.FONTHEIGHT + 4, new int[] {
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    byte posX;
    short posY;
    short posTxtY;
    if (this.bytTitleMove == 0) {
      posX = 12;
      posY = this.tabStyleInstance.getTabFrameRect()[1];
      posTxtY = (short)(posY + 5);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_SKILL_ATTRI[0], (short)(posX + 20 - this.scroll_OFF), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - 20, 20, (short) 6, 16762434);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_SKILL_ATTRI[1], (short)(posX + IDefines.SKILL_FIGHT_SKILL_ATTRI_TYPE_X - this.scroll_OFF), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_SKILL_ATTRI_TYPE_X, 20, (short) 6, 16762434);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_SKILL_ATTRI[2], (short)(posX + IDefines.SKILL_FIGHT_SKILL_ATTRI_LEVEL_X - this.scroll_OFF), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_SKILL_ATTRI_LEVEL_X, 20, (short) 6, 16762434);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_SKILL_ATTRI[3], (short)(posX + IDefines.SKILL_FIGHT_SKILL_ATTRI_KEY_X - this.scroll_OFF), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_SKILL_ATTRI_KEY_X, 20, (short) 17, 16762434);
      posY = (short)(posY + 25);
      this.drawOption(g, this.bytMenuState, Param.getInstance().vSkillOccupationBefore, (short) 12, posY, this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
    } else if (this.bytTitleMove == 1) {
      posX = 12;
      posY = this.tabStyleInstance.getTabFrameRect()[1];
      posTxtY = (short)(posY + 5);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_SKILL_ATTRI[0], (short)(posX + 20 - this.scroll_OFF), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - 20, 20, (short) 6, 16762434);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_SKILL_ATTRI[1], (short)(posX + IDefines.SKILL_FIGHT_SKILL_ATTRI_TYPE_X - this.scroll_OFF), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_SKILL_ATTRI_TYPE_X, 20, (short) 6, 16762434);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_SKILL_ATTRI[2], (short)(posX + IDefines.SKILL_FIGHT_SKILL_ATTRI_LEVEL_X - this.scroll_OFF), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_SKILL_ATTRI_LEVEL_X, 20, (short) 6, 16762434);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_SKILL_ATTRI[3], (short)(posX + IDefines.SKILL_FIGHT_SKILL_ATTRI_KEY_X - this.scroll_OFF), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_SKILL_ATTRI_KEY_X, 20, (short) 10, 16762434);
      posY = (short)(posY + 25);
      this.drawOption(g, this.bytMenuState, Param.getInstance().vSkillOccupationLater, (short) 12, posY, this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
    } else if (this.bytTitleMove == 2 && UiSkin.enabled()) {
      // Bang Thien Thu nam gon trong khung duoi hang tab (truoc day dung beginCompact: khung hep o giua, tran len de tab)
      short[] hfr = this.tabStyleInstance.getTabFrameRect();
      int fx = hfr[0] > 0 ? hfr[0] : 8;
      int hw = (hfr[2] > 40 ? hfr[2] : Macro.SCREEN_WIDTH - 16) - 16 - this.scroll_OFF;
      short hx = (short) (fx + 8);
      posY = (short)(hfr[1] + 4);
      this.heavenW = hw;
      this.drawHeavenBanner(g, hx, posY, hw);
      posY = (short)(posY + Macro.FONTHEIGHT * 2 + 14 + 8);
      this.heavenRowY = posY;
      this.drawOption(g, this.bytMenuState, Param.getInstance().vSkillBook, hx, posY, this.shtOneMenuMove, this.shtOneMenuRoll, (byte) 3, HEAVEN_ROW_H);
    } else if (this.bytTitleMove == 2) {
      posX = 12;
      posY = this.tabStyleInstance.getTabFrameRect()[1];
      posTxtY = (short)(posY + 5);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_BOOK_ATTRI[0], (short)(posX + 0), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - 0, 20, (short) 6, 16762434);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_BOOK_ATTRI[1], (short)(posX + IDefines.SKILL_FIGHT_BOOK_ATTRI_QUALITY_X), posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_BOOK_ATTRI_QUALITY_X, 20, (short) 6, 16762434);
      DrawBase.DrawString(IDefines.SKILL_FIGHT_BOOK_ATTRI[2], posX, posTxtY, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH, 20, (short) 10, 16762434);
      posY = (short)(posY + 25);
      int lineHeight = 25;
      this.drawOption(g, this.bytMenuState, Param.getInstance().vSkillBook, posX, posY, this.shtOneMenuMove, this.shtOneMenuRoll, (byte) 3, lineHeight);
    }
    if (this.isDrawSkillinfo) {
      this.drawSkillInfo(g);
    }
    g.setColor(49407);
    g.drawString("Điểm kỹ năng: " + ORPMe.ME.skillPoints, Macro.SCREEN_WIDTH / 2, Macro.SCREEN_HEIGHT - Macro.FONTHEIGHT - 4, 17);
    if (UiSkin.enabled() && !this.isDrawSkillinfo) {
      // cham thang vao dong ky nang de thao tac: bo nut Thao Tac, chi giu dau X
      int[] c = UiSkin.closeSpot();
      DCanvas.closeOnly(c[0], c[1], c[2]);
    }
  }

  private void drawSkillInfo(Graphics g) {
    DCanvas.getInstance().drawTileTextBG(g, "Học kỹ năng");
    int _backHeight = Macro.SCREEN_HEIGHT - 38 - 31 - 12;
    int _backwidth = Macro.SCREEN_WIDTH - 24;
    int _framex = 18;
    int _framey = 46;
    int _framew = _backwidth - 12;
    int _frameh = _backHeight - 8 >> 1;
    SkillObject _so = (SkillObject) (this.bytTitleMove == 0 ? Param.getInstance().vSkillOccupationBefore : Param.getInstance().vSkillOccupationLater).elementAt(getInstance().getOneMove());
    if (UiSkin.enabled()) {
      // nen toi cung tong voi cua so, chu sang mau kem, chu nam gon trong khung (truoc: nen xanh sang + chu vang, bi cat o mep)
      int fh = _frameh - 14;   // chua cho 2 nut duoi (da nhich len khoi mep man)
      drawInfoPanel("Cấp hiện tại", StringManager.displaceNpcTalk(_so.strInfo), _framex, _framey, _framew, fh);
      drawInfoPanel("Cấp tiếp theo", StringManager.displaceNpcTalk(_so.strNextInfo), _framex, _framey + fh + 6, _framew, fh);
      return;
    }
    DrawBase.drawBox(_framex, _framey, _framew, _frameh, new int[] {
      269101,
      IDefines.UI_THEME_GOLD,
      5549025
    },
    true);
    String[] str = StringManager.wenZi(StringManager.displaceNpcTalk(_so.strInfo), _framew);
    DrawBase.drawString("Cấp hiện tại", Macro.SCREEN_WIDTH >> 1, _framey, 16762434, 17);
    StringManager.draWordMove(g, str, _framex, _framey + Macro.FONTHEIGHT, _frameh - (Macro.FONTHEIGHT >> 1) + 2 - Macro.FONTHEIGHT, 16762434, 20);
    DrawBase.drawBox(_framex, _framey + _frameh + 4, _framew, _frameh, new int[] {
      269101,
      IDefines.UI_THEME_GOLD,
      5549025
    },
    true);
    str = StringManager.wenZi(StringManager.displaceNpcTalk(_so.strNextInfo), _framew);
    DrawBase.drawString("Cấp tiếp theo", Macro.SCREEN_WIDTH >> 1, _framey + _frameh + 4, 16762434, 17);
    StringManager.draWordMove(g, str, _framex, _framey + _frameh + 4 + Macro.FONTHEIGHT, _frameh - (Macro.FONTHEIGHT >> 1) + 2 - Macro.FONTHEIGHT, 16762434, 20);
  }

  private static final int INFO_PAD = 10, INFO_PAUSE = 25, INFO_SPEED = 2;

  /** Khung thong tin ky nang: nen nau toi, dai tieu de, chu kem; qua dai thi dung o dau, cuon tu tu, dung o cuoi. */
  private static void drawInfoPanel(String title, String text, int x, int y, int w, int h) {
    DrawBase.drawBox(x, y, w, h, new int[] { 0x120C08, IDefines.UI_THEME_GOLD, 0x241A12 }, true);
    int th = Macro.FONTHEIGHT + 6;
    DrawBase.fillRect(x + 3, y + 3, w - 6, th, 0x3A2A1A);
    DrawBase.fillRect(x + 3, y + 3 + th, w - 6, 1, IDefines.UI_THEME_GOLD);
    DrawBase.drawString(title, x + (w >> 1), y + 6, 16762434, 17);
    int tx = x + INFO_PAD, ty = y + 3 + th + 6;
    int vh = y + h - INFO_PAD + 2 - ty;
    String[] lines = StringManager.wenZi(text, w - INFO_PAD * 2);
    if (lines == null || vh <= 0) return;
    int total = lines.length * Macro.FONTHEIGHT;
    int over = total - vh;
    int off = 0;
    if (over > 0) {
      int span = (over + INFO_SPEED - 1) / INFO_SPEED;
      int t = (int) (DCanvas.frameCountMove % (long) (span + INFO_PAUSE * 2));
      off = Math.min(over, Math.max(0, (t - INFO_PAUSE) * INFO_SPEED));
    }
    DrawBase.setClip(x + 3, ty, w - 6, vh);
    for (int i = 0; i < lines.length; ++i) {
      int ly = ty - off + i * Macro.FONTHEIGHT;
      if (ly + Macro.FONTHEIGHT < ty || ly > ty + vh) continue;
      DrawBase.drawString(lines[i], tx, ly, 0xF3E7C9, 20);
    }
    DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
  }

  public void iniSkillOccList() {
    this.iniSkillOccBefore();
    this.iniSkillOccLater();
  }

  public void setBookPackage(byte _index, byte place) {
    PackageObject newPackage = null;
    if (Param.getInstance().hPackage != null && Param.getInstance().hPackage.containsKey(new Integer(_index))) {
      newPackage = (PackageObject) Param.getInstance().hPackage.get(new Integer(_index));
      if (newPackage != null) {
        NetSend.getInstance().sendRequestInlayBook(newPackage.intId, place);
      }
    }
  }

  private void iniSkillOccBefore() {
    int skillCount = Param.getInstance().vSkillList == null ? 0 : Param.getInstance().vSkillList.size() + (Param.getInstance().vSkillPassivityList == null ? 0 : Param.getInstance().vSkillPassivityList.size());
    Param.getInstance().vSkillOccupationBefore = new Vector();
    for (int i = 0; i < skillCount; ++i) {
      if (i < Param.getInstance().vSkillList.size()) {
        if (((SkillObject) Param.getInstance().vSkillList.elementAt(i)).bytRank == 1) {
          Param.getInstance().vSkillOccupationBefore.addElement(Param.getInstance().vSkillList.elementAt(i));
        }
      } else if (Param.getInstance().vSkillPassivityList != null && ((SkillObject) Param.getInstance().vSkillPassivityList.elementAt(i - Param.getInstance().vSkillList.size())).bytRank == 1) {
        Param.getInstance().vSkillOccupationBefore.addElement(Param.getInstance().vSkillPassivityList.elementAt(i - Param.getInstance().vSkillList.size()));
      }
    }
  }

  private void iniSkillOccLater() {
    int skillCount = Param.getInstance().vSkillList == null ? 0 : Param.getInstance().vSkillList.size() + (Param.getInstance().vSkillPassivityList == null ? 0 : Param.getInstance().vSkillPassivityList.size());
    Param.getInstance().vSkillOccupationLater = new Vector();
    for (int i = 0; i < skillCount; ++i) {
      if (i < Param.getInstance().vSkillList.size()) {
        if (((SkillObject) Param.getInstance().vSkillList.elementAt(i)).bytRank == 2) {
          Param.getInstance().vSkillOccupationLater.addElement(Param.getInstance().vSkillList.elementAt(i));
        }
      } else if (Param.getInstance().vSkillPassivityList != null && ((SkillObject) Param.getInstance().vSkillPassivityList.elementAt(i - Param.getInstance().vSkillList.size())).bytRank == 2) {
        Param.getInstance().vSkillOccupationLater.addElement(Param.getInstance().vSkillPassivityList.elementAt(i - Param.getInstance().vSkillList.size()));
      }
    }
  }

  public static int getSkillTypeNum(Vector skillList, boolean isPassivity) {
    int count = 0;
    if (skillList != null) {
      for (int index = 0; index < skillList.size(); ++index) {
        SkillObject obj = (SkillObject) skillList.elementAt(index);
        if (isPassivity == obj.blnPassivity) {++count;
        }
      }
    }
    return count;
  }

  public static int searchSkillIndexById(Vector skillList, int skillid) {
    int resIndex = -1;
    if (skillList != null) {
      for (int l = 0; l < skillList.size(); ++l) {
        SkillObject _so = (SkillObject) skillList.elementAt(l);
        if (_so.intId == skillid) {
          resIndex = l;
          break;
        }
      }
    }
    return resIndex;
  }

  public void iniSkillBook() {
    if (Param.getInstance().vSkillBook == null) {
      Param.getInstance().vSkillBook = new Vector(3);
      for (int i = 0; i < 3; ++i) {
        Param.getInstance().vSkillBook.insertElementAt(new PackageObject(), i);
      }
    }
  }

  public void setChatNote() {
    this.shtMenuMoveLength = 0;
    byte newChatRelation = this.tabStyleInstance.getTabCurrentIndex();
    if (this.bytTitleMove != newChatRelation) {
      this.bytTitleMove = newChatRelation;
    }
    byte var10000 = Param.getInstance().bytChatNoteType;
    Param.getInstance().getClass();
    if (var10000 == 0) {
      if (Param.getInstance().vChatNote != null) {
        this.shtMenuMoveLength = (short) Param.getInstance().vChatNote.size();
      }
      this.setButton(1, 4, 2);
    } else {
      var10000 = Param.getInstance().bytChatNoteType;
      Param.getInstance().getClass();
      if (var10000 == 6) {
        if (Param.getInstance().vChatSingleNote != null) {
          this.shtMenuMoveLength = (short) Param.getInstance().vChatSingleNote.size();
        }
        this.setButton(1, 4, 2);
      } else {
        var10000 = Param.getInstance().bytChatNoteType;
        Param.getInstance().getClass();
        if (var10000 == 2) {
          if (Param.getInstance().vChatRaceNote != null) {
            this.shtMenuMoveLength = (short) Param.getInstance().vChatRaceNote.size();
          }
          this.setButton(1, 4, 2);
        } else {
          var10000 = Param.getInstance().bytChatNoteType;
          Param.getInstance().getClass();
          if (var10000 == 5) {
            if (Param.getInstance().vChatTeamNote != null) {
              this.shtMenuMoveLength = (short) Param.getInstance().vChatTeamNote.size();
            }
            this.setButton(1, 4, 2);
          } else {
            var10000 = Param.getInstance().bytChatNoteType;
            Param.getInstance().getClass();
            if (var10000 == 4) {
              if (Param.getInstance().vChatConsortianNote != null) {
                this.shtMenuMoveLength = (short) Param.getInstance().vChatConsortianNote.size();
              }
              this.setButton(1, 4, 2);
            } else {
              var10000 = Param.getInstance().bytChatNoteType;
              Param.getInstance().getClass();
              if (var10000 == 1) {
                if (Param.getInstance().vChatWordNote != null) {
                  this.shtMenuMoveLength = (short) Param.getInstance().vChatWordNote.size();
                }
                this.setButton(1, 4, 2);
              } else {
                var10000 = Param.getInstance().bytChatNoteType;
                Param.getInstance().getClass();
                if (var10000 == 3) {
                  if (Param.getInstance().vChatMapNote != null) {
                    this.shtMenuMoveLength = (short) Param.getInstance().vChatMapNote.size();
                  }
                  this.setButton(1, 4, 2);
                } else {
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 8) {
                    if (Param.getInstance().vChatFightNote != null) {
                      this.shtMenuMoveLength = (short) Param.getInstance().vChatFightNote.size();
                    }
                    this.setButton(1, 4, 2);
                  } else {
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 7) {
                      if (Param.getInstance().vSystemNote != null) {
                        this.shtMenuMoveLength = (short) Param.getInstance().vSystemNote.size();
                      }
                      this.setButton(1, 4, 2);
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
    if (this.blnSetChatNote) {
      this.shtOneMenuMove = -1;
      this.blnSetChatNote = false;
    }
  }

  private void setTitlePlace(byte _type) {
    this.bytTitleType = _type;
    this.shtTitleW = (short)(Macro.SCREEN_WIDTH - 36);
    this.shtTitleX = (short)((Macro.SCREEN_WIDTH - this.shtTitleW) / 2);
    if (this.strsTitle == null) {
      this.shtTitleH = 16;
    } else {
      this.shtTitleH = Macro.FONTHEIGHT;
    }
    this.IntTitleRgbColor = DrawBase.getRGB(Macro.SCREEN_WIDTH, this.shtTitleH, 895490824);
  }

  private void cleanTitle() {
    this.IntTitleRgbColor = null;
    this.strsTitle = null;
    this.bytTitleType = 0;
  }

  private void drawMenuTitle(Graphics g) {
    int _x = this.shtTitleX + this.bytTitleMove * (this.shtTitleW / this.bytTitleType);
    if (this.IntTitleRgbColor != null) {
      g.drawRGB(this.IntTitleRgbColor, 0, _x - 2, 2, Macro.FONTHEIGHT + 5, _x - 2, this.shtTitleH, true);
      g.drawRGB(this.IntTitleRgbColor, 0, Macro.SCREEN_WIDTH - _x - this.shtTitleW / this.bytTitleType - 2, _x + this.shtTitleW / this.bytTitleType, Macro.FONTHEIGHT + 5, Macro.SCREEN_WIDTH - _x - this.shtTitleW / this.bytTitleType - 2, this.shtTitleH, true);
    }
  }

  private boolean leftMenuTitle() {
    if (this.bytTitleMove > 0) {--this.bytTitleMove;
      return true;
    } else {
      return false;
    }
  }

  private boolean rightMenuTitle() {
    if (this.bytTitleMove < this.bytTitleType) {++this.bytTitleMove;
      return true;
    } else {
      return false;
    }
  }

  public static void DrawAlphaRect(int x, int y, int width, int height, int color, Graphics g) {
    int[] array = new int[height * width];
    for (int i = 0; i < array.length; ++i) {
      array[i] = color;
    }
    g.drawRGB(array, 0, width, x, y, width, height, true);
    g.setColor(color);
    g.drawRoundRect(x - 1, y - 1, width + 1, height + 1, 10, 10);
    g.drawRoundRect(x - 2, y - 2, width + 3, height + 3, 10, 10);
  }

  private void drawMenuTitleName(Graphics g) {
    g.setColor(16711680);
    for (byte i = 0; i < this.strsTitle.length; ++i) {
      g.drawString(this.strsTitle[i], this.shtTitleX + this.shtTitleW / this.bytTitleType * (i * 2 + 1) / 2, Macro.FONTHEIGHT + 5, 17);
    }
  }

  private void drawChatNote(Graphics g) {
    this.drawTitlTabBackGround(g, "Trò chuyện");
    Param.getInstance().bytChatNoteType = this.tabStyleInstance.getTabCurrentIndex();
    this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
    byte var10000 = Param.getInstance().bytChatNoteType;
    Param.getInstance().getClass();
    if (var10000 == 0) {
      if (Param.getInstance().vChatNote != null) {
        this.drawChat(g, Param.getInstance().vChatNote, this.tabStyleInstance.GettabBottomY + 8);
      }
    } else {
      var10000 = Param.getInstance().bytChatNoteType;
      Param.getInstance().getClass();
      if (var10000 == 2) {
        if (Param.getInstance().vChatRaceNote != null) {
          this.drawChat(g, Param.getInstance().vChatRaceNote, this.tabStyleInstance.GettabBottomY + 8);
        }
      } else {
        var10000 = Param.getInstance().bytChatNoteType;
        Param.getInstance().getClass();
        if (var10000 == 6) {
          if (Param.getInstance().vChatSingleNote != null) {
            this.drawChat(g, Param.getInstance().vChatSingleNote, this.tabStyleInstance.GettabBottomY + 8);
          }
        } else {
          var10000 = Param.getInstance().bytChatNoteType;
          Param.getInstance().getClass();
          if (var10000 == 5) {
            if (Param.getInstance().vChatTeamNote != null) {
              this.drawChat(g, Param.getInstance().vChatTeamNote, this.tabStyleInstance.GettabBottomY + 8);
            }
          } else {
            var10000 = Param.getInstance().bytChatNoteType;
            Param.getInstance().getClass();
            if (var10000 == 4) {
              if (Param.getInstance().vChatConsortianNote != null) {
                this.drawChat(g, Param.getInstance().vChatConsortianNote, this.tabStyleInstance.GettabBottomY + 8);
              }
            } else {
              var10000 = Param.getInstance().bytChatNoteType;
              Param.getInstance().getClass();
              if (var10000 == 1) {
                if (Param.getInstance().vChatWordNote != null) {
                  this.drawChat(g, Param.getInstance().vChatWordNote, this.tabStyleInstance.GettabBottomY + 8);
                }
              } else {
                var10000 = Param.getInstance().bytChatNoteType;
                Param.getInstance().getClass();
                if (var10000 == 3) {
                  if (Param.getInstance().vChatMapNote != null) {
                    this.drawChat(g, Param.getInstance().vChatMapNote, this.tabStyleInstance.GettabBottomY + 8);
                  }
                } else {
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 8) {
                    if (Param.getInstance().vChatFightNote != null) {
                      this.drawChat(g, Param.getInstance().vChatFightNote, this.tabStyleInstance.GettabBottomY + 8);
                    }
                  } else {
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 7 && Param.getInstance().vSystemNote != null) {
                      this.drawChat(g, Param.getInstance().vSystemNote, this.tabStyleInstance.GettabBottomY + 8);
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  private void setPetSet() {
    if (this.shtOneMenuMove == Param.getInstance().bytPetSaleType) {
      this.setButton(1, 100, 2);
    } else {
      this.setButton(1, 0, 2);
    }
    this.strOneDescribeChar = StringManager.wenZi(this.strOneMenuOption[this.getOneMove() * 2 + 1], StringManager.getNewLineW());
    this.setWordMove();
  }

  private void clearPetSet() {
    this.strOneMenuOption = null;
    this.strOneDescribeChar = null;
    Param.getInstance().IntRgbColor = null;
  }

  public void drawTaskList(Graphics g) {
    this.drawTitlTabBackGround(g, STRING_TITLE_TASK);
    this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
    int _y = this.tabStyleInstance.GettabBottomY + Macro.FONTHEIGHT + 4;
    int _yy = Macro.FONTHEIGHT + 2;
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    DrawBase.drawBox(10, this.tabStyleInstance.GettabBottomY + 2, this.fromTable.getCell(2, 1).getCellW() - 12 - 8 - this.scroll_OFF, _yy, new int[] {
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    DrawBase.drawString("Tên nhiệm vụ", 12, this.tabStyleInstance.GettabBottomY + 2, 16762434, 20);
    if (this.bytTitleMove == 1) {
      DrawBase.drawString("Vị trí", Macro.SCREEN_WIDTH - 12 - this.scroll_OFF, this.tabStyleInstance.GettabBottomY + 2, 16762434, 24);
    }
    this.drawOption(g, this.bytMenuState, this.bytTitleMove == 0 ? Param.getInstance().vTaskList: this.vTempVessel, (short) 12, (short) _y, this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
    // chu nam goc duoi trai, khong bi nut giua (Tim Kiem) che
    DrawBase.drawString("N.V tuần hoàn: " + Param.getInstance().Recv_Task + "/" + Param.getInstance().Recv_Total_Task, 16, Macro.SCREEN_HEIGHT - Macro.FONTHEIGHT - 6, 16762434, 20);
  }

  // ======================= Tui do kieu moi (template UiSkin) =======================
  private boolean packModern = false;
  private int pkX, pkY, pkW, pkH, pkLeftW, pkCloseX, pkCloseY, pkCloseS;
  private int pkBtnY, pkBtnH, pkBtn1X, pkBtn2X, pkBtnW, pkStatsY, pkRightX, pkRightW, pkGridY, pkGridH, pkMoneyY;
  /** Tab mo san khi vao menu Ky nang (61): 2 = Thien Thu. */
  public static byte openSkillTab = 0;

  private void layoutPackModern() {
    int W = Macro.SCREEN_WIDTH;
    int H = Macro.SCREEN_HEIGHT;
    int fh = Macro.FONTHEIGHT;
    // khung gon o giua man hinh (khong trai het man hinh lon), chua cho thanh phim mem phia duoi
    this.pkW = Math.min(W - 12, Math.max(560, Math.min(860, fh * 52)));
    this.pkH = Math.min(H - 31 - 10, Math.max(320, Math.min(540, fh * 30)));
    this.pkX = (W - this.pkW) >> 1;
    this.pkY = Math.max(4, (H - 31 - this.pkH) >> 1);
    this.pkLeftW = this.pkW * 41 / 100;
    this.pkCloseS = Math.max(18, fh + 4);
    this.pkCloseX = this.pkX + this.pkW - this.pkCloseS - 8;
    this.pkCloseY = this.pkY + 8;
    // cot trai: Cap / vong trang bi / chi so / 2 nut
    int lx = this.pkX + 12;
    int lw = this.pkLeftW - 18;
    // Rubi: bo 2 nut Ky nang / Thien Thu -> vong trang bi lay phan trong do
    this.pkBtnH = 0;
    this.pkBtnW = 0;
    this.pkBtnY = this.pkY + this.pkH - 10;
    this.pkBtn1X = lx;
    this.pkBtn2X = lx;
    this.pkStatsY = this.pkBtnY - 3 * (fh + 4);
    int ringTop = this.pkY + this.pkCloseS + 18;   // duoi thanh tieu de do
    int ringBottom = this.pkStatsY - 8;
    int ringH = Math.max(80, ringBottom - ringTop);
    // o trang bi to, xep sat quanh nhan vat (giong ban web), khong dat sat mep khung
    int slot = Math.max(28, Math.min(54, Math.min(ringH / 5, lw / 6)));   // o trang bi to hon
    // vong tron deu (ban kinh ngang = doc) nhu ban web
    int ry = Math.min(Math.min((ringH - slot) >> 1, (lw >> 1) - (slot >> 1) - 6), slot * 5 / 2);
    // 10 o tren vong: khoang cach 2 o canh nhau = 0.618 * ban kinh, phai > canh o
    if (slot * 165 > ry * 100) slot = Math.max(24, ry * 100 / 165);
    // vong rong ngang them ~20% de o khong che nhan vat (khong vuot mep cot)
    int rx = Math.min((lw >> 1) - (slot >> 1) - 2, ry * 120 / 100);
    int cx = lx + (lw >> 1);
    int cy = ringTop + (ringH >> 1) - (slot >> 2);
    this.pkRingCX = cx;
    this.pkRingCY = cy;
    this.pkRingRX = rx;
    this.pkRingRY = ry;
    this.rView = new RoleViewStyle((short) lx, (short) ringTop, !this.blnTabPet, true, true, false);
    this.rView.setModernLayout(cx, cy, rx, ry, slot);
    // cot phai: tieu de / tab / luoi tui / tien
    this.pkRightX = this.pkX + this.pkLeftW + 6;
    this.pkRightW = this.pkW - this.pkLeftW - 16;
    int tabY = this.pkY + 12 + fh + 8;
    this.tabStyleInstance.initTabStyle((short) this.pkRightX, (short) tabY, (short) (this.pkRightW - 4), (short) (fh + 12), this.strTabTitlestr, this.bytTagMove);
    this.pkGridY = this.tabStyleInstance.GettabBottomY + 6;
    this.pkMoneyY = this.pkY + this.pkH - 10 - fh;
    this.pkGridH = this.pkMoneyY - 8 - this.pkGridY;
    int innerW = this.pkRightW - 20;               // chua cho thanh cuon
    // o vuong to (icon HD o giua), so cot tu gian cho kin khung (6-10 cot)
    int cell = Math.max(30, Math.min(48, innerW / 8 - 3));
    int cols = innerW / (cell + 3);
    if (cols > 10) {
      cols = 10;
      cell = Math.min(52, innerW / cols - 3);
    }
    if (cols < 6) {
      cols = 6;
      cell = Math.max(20, innerW / cols - 3);
    }
    PackageBox pb = new PackageBox(this.pkRightX + 6, this.pkGridY + 6, innerW, this.pkGridH - 10, Param.getInstance().packageBoxMaxNum, false);
    pb.setModern(cell, cols, 2);
    pb.packageX = this.pkRightX + 6 + ((innerW - (cols * (cell + 3) - 3)) >> 1);
    Param.getInstance().personalPackage = pb;
  }

  private int pkRingCX, pkRingCY, pkRingRX, pkRingRY;
  private int pkSortX, pkSortW;

  /** Nut Sap xep chi co o tui cua minh (khong o cua hang). */
  private boolean pkSortable() {
    return this.bytMenuState != -35 && this.bytMenuState != -72 && !this.blnTabPet && Param.getInstance().personalPackage != null;
  }

  private void drawPackModern(Graphics g) {
    UiSkin.dim(150);
    // khung keo xuong tan day: nut Thao Tac / Tro Ve nam gon trong khung
    UiSkin.panel(this.pkX, this.pkY, this.pkW, Math.max(this.pkH, Macro.SCREEN_HEIGHT - 4 - this.pkY));
    int fh = Macro.FONTHEIGHT;
    // Rubi: thanh tieu de do chung kieu voi bang Ky nang / Menu Chinh (Cap, Tui do, Sap xep, X nam tren thanh)
    UiSkin.titlePlate(this.pkX + 10, this.pkY + 4, this.pkW - 20, this.pkCloseS + 8, null);
    int lx = this.pkX + 10;
    int lw = this.pkLeftW - 16;
    // ---- cot trai ----
    UiSkin.text("Cấp " + ORPMe.ME.shtLevel, lx + 2, this.pkY + 10, UiSkin.TEXT_GOLD);
    // be do nhan vat: vong sang mo + vong elip mong noi cac o trang bi
    g.setColor(0x3A2A1C);
    g.drawArc(this.pkRingCX - this.pkRingRX, this.pkRingCY - this.pkRingRY, this.pkRingRX * 2, this.pkRingRY * 2, 0, 360);
    int pedW = this.pkRingRX, pedH = Math.max(8, this.pkRingRY / 4), pedY = this.pkRingCY + this.pkRingRY / 3;
    g.setColor(0x150E09);
    g.fillArc(this.pkRingCX - (pedW >> 1), pedY, pedW, pedH, 0, 360);
    g.setColor(0x8A6A3E);
    g.drawArc(this.pkRingCX - (pedW >> 1), pedY, pedW, pedH, 0, 360);
    g.setColor(0x4A3524);
    g.drawArc(this.pkRingCX - (pedW >> 1) - 6, pedY - 3, pedW + 12, pedH + 6, 200, 140);
    this.rView.drawViewStyle(g, Param.getInstance().playerColne);
    UiSkin.divider(lx, this.pkStatsY - 5, lw);
    int lh = fh + 4;
    int sy = this.pkStatsY;
    int col2 = lx + (lw >> 1) + 4;
    if (this.blnTabPet) {
      if (ORPMe.ME.blnSelectedRide) {
        IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[2] = String.valueOf(ORPMe.ME.bytSpeed);
      }
      for (int i = 0; i < IDefines.MENU_UI_PET_ATTRI_TITLE.length && i < 3; i++) {
        UiSkin.text(IDefines.MENU_UI_PET_ATTRI_TITLE[i] + ": ", lx + 2, sy + i * lh, UiSkin.TEXT_MUTED);
        UiSkin.textRight(IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[i], lx + lw - 2, sy + i * lh, UiSkin.TEXT);
      }
    } else {
      // bang chi so 2 cot co nen + vach ngan: ten | Cong ; HP | Thu ; MP | Phep (truoc 2 cot dinh sat nhau)
      int mid = lx + (lw * 46 / 100);
      UiSkin.glass(lx, sy - 2, lw, 3 * lh + 1, 0x000000, 70);
      g.setColor(0x4A3524);
      g.drawLine(mid, sy, mid, sy + 3 * lh - 3);
      // chu nho (0.85) nhu ban web; toa do trong hop tinh tu (lx, sy)
      double k = 0.85;
      int cx0 = g.getClipX(), cy0 = g.getClipY(), cw0 = g.getClipWidth(), ch0 = g.getClipHeight();
      boolean box = base.HdWorld.boxBegin(g, lx, sy, lw, 3 * lh, k);
      int ox = box ? lx : 0, oy = box ? sy : 0;
      double f = box ? k : 1;
      int L = (int) ((lx + 6 - ox) / f), M = (int) ((mid - 6 - ox) / f), R = (int) ((mid + 8 - ox) / f), E = (int) ((lx + lw - 6 - ox) / f);
      int Y0 = (int) ((sy - oy) / f) + (box ? 2 : 0), LH = (int) (lh / f);
      try {
        UiSkin.text(clipW(ORPMe.ME.strNickName, M - L - 4), L, Y0, UiSkin.TEXT_GOLD);
        statLine("HP", String.valueOf(ORPMe.ME.intHP), L, Y0 + LH, M);
        statLine("MP", String.valueOf(ORPMe.ME.intMP), L, Y0 + 2 * LH, M);
        statLine("Công", ORPMe.ME.AttackMin + "-" + ORPMe.ME.AttackMax, R, Y0, E);
        statLine("Thủ", String.valueOf(ORPMe.ME.Recovery), R, Y0 + LH, E);
        statLine("Phép", String.valueOf(ORPMe.ME.MagicAttrack), R, Y0 + 2 * LH, E);
      } finally {
        if (box) {
          base.HdWorld.boxEnd(g);
          g.setClip(cx0, cy0, cw0, ch0);
        }
      }
    }
    // bang chi tiet vat pham hien o cot phai (de lo vong trang bi), nhu ban web
    common.PopupDialog.anchorX = this.pkLeftW + this.pkX - 4;
    common.PopupDialog.anchorY = this.pkY + 8;
    // ---- cot phai ----
    Hashtable bag = this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage : Param.getInstance().hShopPackage;
    int used = bag != null ? bag.size() : 0;
    UiSkin.text("Túi đồ", this.pkRightX + 4, this.pkY + 10, UiSkin.TEXT_GOLD);
    UiSkin.text("ô dùng " + used + "/" + Param.getInstance().packageBoxMaxNum, this.pkRightX + 10 + Macro.font.stringWidth("Túi đồ"), this.pkY + 10, UiSkin.TEXT_MUTED);
    UiSkin.closeButton(this.pkCloseX, this.pkCloseY, this.pkCloseS);
    if (this.pkSortable()) {
      this.pkSortW = (int) (Macro.font.stringWidth(STRING_OPTION_SORT) * UiSkin.BTN_K) + 20;
      this.pkSortX = this.pkCloseX - 8 - this.pkSortW;
      UiSkin.buttonWide(this.pkSortX, this.pkCloseY, this.pkSortW, this.pkCloseS, STRING_OPTION_SORT, false);
    }
    this.tabStyleInstance.drawTabStyle(g);
    UiSkin.section(this.pkRightX, this.pkGridY, this.pkRightW, this.pkGridH);
    Param.getInstance().personalPackage.reset(Param.getInstance().packageBoxMaxNum);
    Param.getInstance().personalPackage.draw(bag);
    UiSkin.divider(this.pkRightX, this.pkMoneyY - 3, this.pkRightW);
    UiSkin.coin(this.pkRightX + 4, this.pkMoneyY + ((fh - 10) >> 1), 10);
    UiSkin.text(formatMoney(ORPMe.Gold), this.pkRightX + 18, this.pkMoneyY, UiSkin.TEXT);
    String pts = formatMoney(Macro.FEE_POINT);
    int px = this.pkRightX + this.pkRightW - 6 - Macro.font.stringWidth(pts);
    UiSkin.text(pts, px, this.pkMoneyY, UiSkin.TEXT);
    int dx = px - 12, dy = this.pkMoneyY + (fh >> 1);
    DrawBase.fillTriangle(dx, dy, dx + 5, dy - 5, dx + 10, dy, 0x5FD3F3);
    DrawBase.fillTriangle(dx, dy, dx + 5, dy + 5, dx + 10, dy, 0x2A9CC8);
  }

  /** Cat chuoi cho vua be rong (them ".."). */
  private static String clipW(String s, int maxW) {
    if (s == null) return "";
    if (Macro.font.stringWidth(s) <= maxW) return s;
    int n = s.length();
    while (n > 1 && Macro.font.stringWidth(s.substring(0, n) + "..") > maxW) n--;
    return s.substring(0, n) + "..";
  }

  /** Dong chi so: nhan mo ben trai, gia tri sang can phai. */
  private static void statLine(String label, String value, int x, int y, int right) {
    UiSkin.text(label, x, y, UiSkin.TEXT_MUTED);
    UiSkin.textRight(value, right, y, UiSkin.TEXT);
  }

  private static String formatMoney(long v) {
    String s = String.valueOf(Math.abs(v));
    StringBuffer b = new StringBuffer();
    int n = s.length();
    for (int i = 0; i < n; i++) {
      b.append(s.charAt(i));
      int rest = n - 1 - i;
      if (rest > 0 && rest % 3 == 0) b.append(',');
    }
    return (v < 0 ? "-" : "") + b.toString();
  }

  /** Cham vao nut moi cua tui do. Tra ve true neu da xu ly. */
  private boolean touchPackModern() {
    if (!this.packModern) return false;
    if (UiSkin.hit(this.pkCloseX - 4, this.pkCloseY - 4, this.pkCloseS + 8, this.pkCloseS + 8)) {
      this.keyRightSoftEvent();
      return true;
    }
    if (this.ChooseJewel) return false;
    if ((this.bytMenuState == 10 || this.bytMenuState == 36 || this.bytMenuState == 37 || this.bytMenuState == 39)
        && Param.getInstance().personalPackage != null && Param.getInstance().personalPackage.hitLocked()) {
      Param.popupDialogInstance.setShow(false);
      if (this.bytMenuState == 10) this.bytMoveType = 1;   // TwoDialogUI case 10: mo rong tui trang bi (56) khi dang o luoi tui
      this.setTwoRect(HandleUI.UP_BAG_ASK, 0, (short) 0, (byte) 1, 1);   // xac nhan -> sendUpdatePacket(1, tui hien tai)
      return true;
    }
    if (this.pkSortable() && this.pkSortW > 0 && UiSkin.hit(this.pkSortX, this.pkCloseY, this.pkSortW, this.pkCloseS)) {
      Param.popupDialogInstance.setShow(false);
      DCanvas.getInstance().setNetLoad(true);
      // gui lenh sap xep dung tui dang mo (truoc day luon gui tui trang bi)
      switch (this.bytMenuState) {
      case 36: network.NetSend.getInstance().sendFrameLeechdom((byte) 5, (byte) 0, 0); break;
      case 37: network.NetSend.getInstance().sendFrameStuff((byte) 3, (byte) 0, 0); break;
      case 38: network.NetSend.getInstance().sendFrameTaskprop((byte) 5, (byte) 0, 0); break;
      case 39: network.NetSend.getInstance().sendFramePeculiar((byte) 5, (byte) 0, 0, -1, (byte) 0); break;
      default: network.NetSend.getInstance().sendFrameEquip((byte) 5, Param.getInstance().personalPackage.getCellBoxIndex(), 0);
      }
      return true;
    }
    if (this.pkBtnW > 0 && UiSkin.hit(this.pkBtn1X, this.pkBtnY, this.pkBtnW, this.pkBtnH)) {
      openSkillTab = 0;
      Param.popupDialogInstance.setShow(false);
      GameUI.getInstance().setNextMenu((byte) 61, "Kỹ Năng Chiến Đấu");
      return true;
    }
    if (this.pkBtnW > 0 && UiSkin.hit(this.pkBtn2X, this.pkBtnY, this.pkBtnW, this.pkBtnH)) {
      openSkillTab = 2;
      Param.popupDialogInstance.setShow(false);
      GameUI.getInstance().setNextMenu((byte) 61, "Kỹ Năng Chiến Đấu");
      return true;
    }
    return false;
  }

  private void drawPack(Graphics g) {
    if (this.packModern) {
      this.drawPackModern(g);
      return;
    }
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
    int packFocus = this.tabStyleInstance.getTabCurrentIndex();
    LayoutStyle.getInstance().drawEarBox(g, "Túi", 16762434, IDefines.GLOBAL_UI_MAIN_TITLEBOX_X, 0, IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH, 30);
    LayoutStyle.getInstance().drawBeforeBackGround(
    this.GT_PACK_TABLE.getCell(2, 1).getCellX(), this.GT_PACK_TABLE.getCell(2, 1).getCellY(), Macro.SCREEN_WIDTH, this.GT_PACK_TABLE.getCell(2, 1).getCellH() + this.GT_PACK_TABLE.getCell(3, 1).getCellH() + this.GT_PACK_TABLE.getCell(4, 1).getCellH() + this.GT_PACK_TABLE.getCell(5, 1).getCellH(), new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_PANEL
    });
    this.tabStyleInstance.drawTabStyle(g);
    if (this.blnTabPet) {
      if (ORPMe.ME.blnSelectedRide) {
        IDefines.MENU_UI_PET_ATTRI_TITLE_VAL[2] = String.valueOf(ORPMe.ME.bytSpeed);
      }
      LayoutStyle.getInstance().setFont(IDefines.MENU_UI_PET_ATTRI_TITLE, IDefines.MENU_UI_PET_ATTRI_TITLE_VAL, (Macro.SCREEN_WIDTH >> 1) + 12, (short)(this.GT_PACK_TABLE.getCell(2, 1).getCellY() + 7 + 8));
      LayoutStyle.getInstance().drawFontFrame(g);
    } else {
      this.rView.drawAbilityRect(g);
    }
    this.rView.drawViewStyle(g, Param.getInstance().playerColne);

    Param.getInstance().personalPackage.reset(Param.getInstance().packageBoxMaxNum);
    Param.getInstance().personalPackage.draw(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage);
    this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT, true);
  }

  public void initPack() {
    this.GT_PACK_TABLE = new GridTable((short) 0, (short) 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, this.GT_PACK_ROW, this.GT_PACK_COL, this.GT_PACK_ROW_PERCENT, this.GT_PACK_COL_PERCENT);
    this.packModern = UiSkin.enabled();
    if (this.packModern) {
      this.layoutPackModern();
    } else {
    this.tabStyleInstance.initTabStyle((short) 8, this.GT_PACK_TABLE.getCell(3, 1).getCellY(), (short)((Macro.SCREEN_WIDTH - 8) - 8), (short) 32, this.strTabTitlestr, this.bytTagMove);
    this.rView = new RoleViewStyle((short)((Macro.SCREEN_WIDTH >> 1) - 115 + 12), (short)(this.GT_PACK_TABLE.getCell(2, 1).getCellY() + 12), !this.blnTabPet, true, true, false);
    this.rView.setAbilityFixed((Macro.SCREEN_WIDTH >> 1) + 12, (short)(this.GT_PACK_TABLE.getCell(2, 1).getCellY() + 8), 1);
    Param.getInstance().personalPackage = new PackageBox(4, this.GT_PACK_TABLE.getCell(4, 1).getCellY() + 6, (Macro.SCREEN_WIDTH - 8), (short)(Macro.SCREEN_HEIGHT - 38 - this.tabStyleInstance.GettabBottomY - 12), Param.getInstance().packageBoxMaxNum, false);
    }
    if (Param.getInstance().EquipIndex != -1) {
      Param.getInstance().personalPackage.setBoxIndex(Param.getInstance().EquipIndex, true);
    }
    if (this.ChooseJewel) {
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFramePeculiar((byte) 1, (byte) 0, 0, -1, (byte) 0);
      this.tabStyleInstance.TabFocuse = false;
      Param.getInstance().personalPackage.setFocal(true);
      this.setPointOut("Vui lòng chọn đá muốn khảm");
    } else {
      this.tabStyleInstance.TabFocuse = Param.getInstance().EquipIndex == -1;
    }
  }

  public void drawNpcStorage(Graphics g) {
    DCanvas.getInstance().drawTitleFullsee(g, this.strOneTitlestr, 16762434, this.strOneMenuOption == null ? 0 : this.strOneMenuOption.length, this.getOneMove(), this.bytWordMaxH);
    Param.getInstance().npcShopBarPackage.reset(Param.getInstance().hNpcStorageBoxMaxNum);
    Param.getInstance().npcShopBarPackage.draw(Param.getInstance().hNpcStorage);
    if (this.tabStyleInstance != null && Param.getInstance().personalPackage != null) {
      this.tabStyleInstance.drawTabStyle(g);
      int sum = Param.getInstance().npcShopOursNumPack[this.tabStyleInstance.getTabCurrentIndex()];
      Param.getInstance().personalPackage.reset(sum);
      String Name = Param.getInstance().npcShopOursTabArray[this.tabStyleInstance.getTabCurrentIndex()];
      Hashtable ourBox = (Hashtable) Param.getInstance().hNpcOursPackTable.get(Name);
      Param.getInstance().personalPackage.draw(ourBox);   // tab khong co do: van ve o trong
    }
    if (Param.getInstance().npcShopBarPackage.getFocal()) {
      Param.getInstance().npcShopBarPackage.setPopupDialog();
    } else if (Param.getInstance().personalPackage.getFocal()) {
      Param.getInstance().personalPackage.setPopupDialog();
    }
    this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 1, true);
  }

  /** Tieu de cua hang = ten NPC (vd "Chu Tiem Phong Cu") thay cho chu chung "Giao dich". */
  private String shopTitle() {
    String n = Param.getInstance().shopNpcName;
    model.ONpc npc = Param.getInstance().oSelectNpc;
    if ((n == null || n.trim().length() == 0) && npc != null) n = npc.getNpcName();
    if (n != null && n.trim().length() > 0) return n;
    return UiSkin.enabled() ? "Cửa hàng" : this.strOneTitlestr;
  }

  public void drawNpcShop(Graphics g) {
    DCanvas.getInstance().drawTitleFullsee(g, this.shopTitle(), 16762434, this.strOneMenuOption == null ? 0 : this.strOneMenuOption.length, this.getOneMove(), this.bytWordMaxH);
    Param.getInstance().npcShopBarTabStyle.drawTabStyle(g);
    Hashtable _hashtable = (Hashtable) Param.getInstance().hNpcBarPackTable.get(new Integer(Param.getInstance().npcShopBarTabStyle.getTabCurrentIndex()));
    int boxsum = _hashtable.size();
    if (boxsum < 16) {
      boxsum = 16;
    } else {
      boxsum = boxsum / 8 * 8 + (boxsum % 8 == 0 ? 0 : 8);
    }
    Param.getInstance().npcShopBarPackage.reset(boxsum);
    if (_hashtable != null) {
      Param.getInstance().npcShopBarPackage.draw(_hashtable);
    }
    this.tabStyleInstance.drawTabStyle(g);
    int sum = Param.getInstance().npcShopOursNumPack[this.tabStyleInstance.getTabCurrentIndex()];
    Param.getInstance().personalPackage.reset(sum);
    String Name = Param.getInstance().npcShopOursTabArray[this.tabStyleInstance.getTabCurrentIndex()];
    Hashtable ourBox = (Hashtable) Param.getInstance().hNpcOursPackTable.get(Name);
    Param.getInstance().personalPackage.draw(ourBox);   // tab khong co do: van ve o trong
    if (Param.getInstance().npcShopBarPackage.getFocal()) {
      Param.getInstance().npcShopBarPackage.setPopupDialog();
    } else if (Param.getInstance().personalPackage.getFocal()) {
      Param.getInstance().personalPackage.setPopupDialog();
    }
    this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 1, true);
  }

  public void drawPropList(Graphics g) {
    DCanvas.getInstance().drawTitleFullsee(g, this.strOneTitlestr, 16762434, this.strOneMenuOption == null ? 0 : this.strOneMenuOption.length, this.getOneMove(), this.bytWordMaxH);
    if (Param.getInstance().oSelectNpc != null) {
      Param.getInstance().oSelectNpc.draw(g, Macro.npcOneX, Macro.npcOneY);
    }
    PopupDialog.drawPopupRect(g, this.strOneDescribeChar, 0, Macro.npcRectX, Macro.npcRectY, Macro.npcRectW, Macro.npcRectH, true);
    if (this.blnTab) {
      if (this.bytMoveType == 0) {
        this.drawRoleRect(g, this.strOneTitlestr, this.strRectPropName, this.intColor, this.bytMoveType, this.bytRoleMove, (short) 0, (short) 0);
      } else {
        this.drawRoleRect(g, this.strOneTitlestr, this.strRectPropName, this.intColor, this.bytMoveType, this.bytPropMove, this.shtOneMenuMove, this.shtOneMenuRoll);
      }
      this.drawTagChooseRect(g, this.bytTagMove);
      this.drawPackTag(g);
    }
    this.drawPropRect(g, this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, (short)(Macro.SCREEN_HEIGHT >> 1), Macro.shtRectHeight, this.bytPropMove, this.shtOneMenuMove, this.shtOneMenuRoll, (byte) 1);
    if (bln_show_prope) {
      PopupDialog.drawPopupRect(g, new String[] {
        ""
      },
      0, 12, 64, Macro.SCREEN_WIDTH - 24 - 2, Macro.SCREEN_HEIGHT - 77 - 40, true);
      if (Param.getInstance().blnColorInfo) {
        this.drawWordMove_Y_Color(g, (short)(64 + Macro.FONTHEIGHT), (short)(Macro.SCREEN_HEIGHT - 77 - 40 - 2 * Macro.FONTHEIGHT));
      } else if (this.strOneDescribeChar != null) {
        this.drawWordMove_Y(g, this.strOneDescribeChar, (short) 64, (short)(Macro.SCREEN_HEIGHT - 77 - 40));
      }
    }
    this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 1, true);
  }

  public void drawShopPropList(Graphics g) {
    int fontcolour = UiSkin.enabled() ? 0xF6E6C4 : 6896918;   // chu mo ta sang de doc tren nen nau
    this.drawTitlTabBackGround(g, "Cửa hàng điểm");
    if (UiSkin.enabled()) DCanvas.hideSoftLFrame = DCanvas.frameCount;   // Rubi: khong de phim Thao Tac o day man; nut nam trong bang thong tin vat pham khi cham o
    int boxH = Macro.SCREEN_HEIGHT - 31 - (this.tabStyleInstance.GettabBottomY + 2) - 2;
    int boxY = this.tabStyleInstance.GettabBottomY + 2 + (boxH >> 1) + 2 + (Macro.FONTHEIGHT >> 1);
    if (UiSkin.enabled()) UiSkin.contentFrame(14, this.tabStyleInstance.GettabBottomY + 2 + 4, this.fromTable.getCell(2, 1).getCellW() - 12 - 16, (boxH >> 1) - 4 - (Macro.FONTHEIGHT >> 1), false);   // khung toi cung kieu tui do
    else {
    DrawBase.drawBox(14, this.tabStyleInstance.GettabBottomY + 2 + 4, this.fromTable.getCell(2, 1).getCellW() - 12 - 16, (boxH >> 1) - 4 - (Macro.FONTHEIGHT >> 1), new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    }
    Param.getInstance().personalPackage.draw((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())));
    if (UiSkin.enabled()) UiSkin.contentFrame(14, boxY, this.fromTable.getCell(2, 1).getCellW() - 12 - 16, (boxH >> 1) - 6 - (Macro.FONTHEIGHT >> 1), false);   // khung toi cung kieu tui do
    else {
    DrawBase.drawBox(14, boxY, this.fromTable.getCell(2, 1).getCellW() - 12 - 16, (boxH >> 1) - 6 - (Macro.FONTHEIGHT >> 1), new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    }
    StringManager.drawWordRightToLeft(Param.strNotice, 14, this.tabStyleInstance.GettabBottomY + 2 + (boxH >> 1) + 2 - (Macro.FONTHEIGHT >> 1), this.fromTable.getCell(2, 1).getCellW() - 12 - 16, UiSkin.enabled() ? 0xF2C463 : 16711680, 0, true);
    StringManager.drawWordMove(g, this.strOneDescribeChar, 22, boxY + 4, (boxH >> 1) - 6 - Macro.FONTHEIGHT, fontcolour, 20);
    this.drawPoint(g, Macro.FEE_POINT, -1, this.MENU_HEIGHT, false);
  }

  public void drawMallPackList(Graphics g, byte menuState) {
    int fontcolour = 16762434;
    DCanvas.getInstance().drawTileTextBG(g, this.strOneTitlestr);
    int describeH = Macro.SCREEN_HEIGHT >> 2;
    DrawBase.drawBox(10, 40, this.fromTable.getCell(2, 1).getCellW() - 12 - 8, describeH, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    StringManager.drawWordMove(g, this.strOneDescribeChar, 22, 42, describeH - 4, fontcolour, 20);
    int by = 38 + describeH + 2;
    int bh = Macro.SCREEN_HEIGHT - by - 38;
    this.bytWordMaxH = (byte)(bh / Macro.FONTHEIGHT);
    DrawBase.drawBox(10, by, this.fromTable.getCell(2, 1).getCellW() - 12 - 8, bh, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    this.drawOption(g, menuState, Param.getInstance().MALL_SHOW_LIST, (short) 10, (short)(38 + describeH + 2 + 8), this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
    this.drawPoint(g, Macro.FEE_POINT, -1, this.MENU_HEIGHT, false);
  }

  public void drawMallAlert(Graphics g) {
    int fontcolour = 16762434;
    DCanvas.getInstance().drawTileTextBG(g, this.strOneTitlestr);
    int describeH = Macro.SCREEN_HEIGHT >> 2;
    int y = 28;
    StringManager.drawWordMove(g, this.strOneDescribeChar, 18, 42, Macro.SCREEN_HEIGHT - y - 38, fontcolour, 20);
    this.drawPoint(g, Macro.FEE_POINT, -1, this.MENU_HEIGHT, false);
  }

  public void drawMassage(Graphics g) {
    int fontcolour = '\uff00';
    DCanvas.getInstance().drawTileTextBG(g, this.strOneTitlestr);
    int describeH = Macro.SCREEN_HEIGHT >> 2;
    if (this.strOneDescribeChar != null) {
      this.scrolltext.setText(this.strOneDescribeChar);
      this.scrolltext.drawBread(g);
    }
    this.drawPoint(g, Macro.FEE_POINT, -1, this.MENU_HEIGHT, false);
  }

  public void setPetList() {
    if (ORPMe.ME.hPackagePet.containsKey(new Integer(this.getPropRectMove())) || ORPMe.ME.hPackagePet != null && ORPMe.ME.hPackagePet.containsKey(new Integer(this.getPropRectMove()))) {
      int _id = 0;
      if (!this.blnTab) {
        short _img = ((PackageObject) Param.getInstance().hPackage.get(new Integer(this.getPropRectMove()))).shtLevel;
        _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(this.getPropRectMove()))).petKey;
        this.strRectPropName = ((PackageObject) Param.getInstance().hPackage.get(new Integer(this.getPropRectMove()))).strName;
      }
      if (Pet.getInstance() == null) {
        new Pet();
      }
      this.intColor = 0;
      if (_id == ORPMe.ME.intPetId) {
        this.strRectPropName = this.strRectPropName;
      }
      this.setButton(1, 4, 2);
    } else {
      if (Pet.getInstance() != null) {
        Pet.getInstance().clear();
      }
      this.intColor = 0;
      this.strRectPropName = "";
      this.setButton(1, 100, 2);
    }
  }

  public void updatePetList() {
    if (ORPMe.ME.hPackagePet != null) {
      Enumeration petEnum = ORPMe.ME.hPackagePet.elements();
      while (petEnum.hasMoreElements()) {
        PackageObject pet = (PackageObject) petEnum.nextElement();
        if (pet.shtType != 0 && pet.shtType != 1 && pet.shtType == 2) {
          ORPMe.ME.setPet(pet.petKey, pet.shtPngId, pet.shtAnuId, pet.shtType, pet.strName);
        }
      }
    }
  }

  public void setPetPack() {
    if ((PackageObject) Param.getInstance().hPackage.get(new Integer(this.getPropRectMove())) == null && (PackageObject) Param.getInstance().hPetPackEquip.get(new Integer(this.getPropRectMove())) == null) {
      this.setButton(1, 100, 2);
    } else {
      this.setButton(1, 4, 2);
    }
  }

  public void drawPetProp(Graphics g) {
    g.setColor(13808780);
    g.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
  }

  public void drawPetGoodList(Graphics g) {
    short _h = (short)(Macro.SCREEN_HEIGHT - Macro.shtRectHeight - Macro.FONTHEIGHT * 2 - 2 - 12);
    short _y = (short)(Macro.SCREEN_HEIGHT - 3 - _h - 14);
    g.setColor(IDefines.UI_THEME_BACKGROUND);
    g.fillRect(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    this.drawPropRect(g, Param.getInstance().hPackage, _y, _h, this.bytPropMove, this.shtOneMenuMove, this.shtOneMenuRoll, this.bytMoveType);
    this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 6, true);
  }

  public void setNpcDialog() {
    Param.popupDialogInstance.setShow(false);
    if (this.bytMenuState == 1 && this.strOneMenuOption != null) {
      int fh = Macro.FONTHEIGHT;
      int top = 2 * (Macro.npcRectY + Macro.npcRectH + 14);   // bong bong thoai nam tron nua tren
      int opt = 2 * (this.strOneMenuOption.length * fh + fh + 32 + 20);
      if (this.strOneDescribeChar == null) {
        top = fh + Macro.NPC_HEIGHT + this.strOneMenuOption.length * fh + fh + 32 + 20;
        opt = 0;
      }
      npcPanel(NPC_PAN_W, Math.max(300, Math.min(NPC_PAN_MAXH, Math.max(top, opt))));
    }
    short _ey = (short)(Macro.SCREEN_HEIGHT / 2);
    byte _sumrow = (byte)((this.strOneDescribeChar != null ? this.strOneDescribeChar.length: 0) + this.strOneMenuOption.length + 1);
    if (_sumrow > Macro.bytMaxFullRow) {
      byte _bytmayrow = (byte)((_ey - Macro.FONTHEIGHT - Macro.NPC_HEIGHT) / Macro.FONTHEIGHT);
      if (this.strOneDescribeChar.length > _bytmayrow) {
        this.shtNDialogY = (short)(_ey + Macro.FONTHEIGHT);
      } else {
        this.shtNDialogY = (short)(Macro.FONTHEIGHT + Macro.NPC_HEIGHT + (this.strOneDescribeChar.length + 1) * Macro.FONTHEIGHT);
      }
      this.bytPackMaxH = (byte)((Macro.SCREEN_HEIGHT - this.shtNDialogY - (UiSkin.enabled() ? Macro.FONTHEIGHT + 24 : 40) - 8) / Macro.FONTHEIGHT);
    } else {
      if (this.strOneDescribeChar == null) {
        this.shtNDialogY = (short)(Macro.FONTHEIGHT + Macro.NPC_HEIGHT);
      } else {
        this.shtNDialogY = (short)(Macro.SCREEN_HEIGHT >> 1);
      }
      this.bytPackMaxH = (byte) this.strOneMenuOption.length;
    }
  }

  private void drawMailSendGood(Graphics g) {
    this.drawFullTiTle(g, this.strOneTitlestr, this.strOneMenuOption == null ? 0 : this.strOneMenuOption.length, this.getOneMove(), this.bytWordMaxH);
    g.setColor(0);
    this.tabStyleInstance.drawTabStyle(g);
    Param.getInstance().personalPackage.draw(Param.getInstance().hPackage);
    short _shtMailContentY = (short)(this.mailPackageBoxY + Param.getInstance().personalPackage.getLineNum() * 22 + 8);
    short _shtMailContentH = (short)(Macro.SCREEN_HEIGHT - _shtMailContentY - 35);
    LayoutStyle.getInstance().drawBeforeBackGround(4, _shtMailContentY, (Macro.SCREEN_WIDTH - 8), _shtMailContentH, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_PANEL
    });
    if (this.bytMailMove == 1) {
      short _temprectH;
      short _y;
      if (Param.getInstance().blnColorInfo) {
        _temprectH = (short)((this.MENU_HEIGHT + 18 - (Macro.FONTHEIGHT + 3 + 20 + Macro.FONTHEIGHT + 6 + 2)) / 2);
        _y = (short)(this.MENU_HEIGHT - 3 - _temprectH + 13);
        this.drawWordMove_Y_Color(g, (short)(_shtMailContentY + Macro.FONTHEIGHT * 3 / 2), (short)(_shtMailContentH - 2 * Macro.FONTHEIGHT));
      } else if (this.strOneDescribeChar != null) {
        _temprectH = (short)((this.MENU_HEIGHT + 18 - (Macro.FONTHEIGHT + 3 + 20 + Macro.FONTHEIGHT + 6 + 2)) / 2);
        _y = (short)(this.MENU_HEIGHT - 3 - _temprectH + 13);
        this.drawWordMove_Y(g, this.strOneDescribeChar, (short)(_shtMailContentY + Macro.FONTHEIGHT * 3 / 2), (short)(_shtMailContentH - 2 * Macro.FONTHEIGHT));
      }
      g.drawString(this.strRectPropName, Macro.SCREEN_WIDTH / 2 - this.strRectPropName.length() * Macro.FONTHEIGHT / 2, _shtMailContentY + 5, 20);
    }
    if (this.bytMailSubtabIndex == 3) {
      this.drawMoney(g, ORPMe.Gold, 19, _shtMailContentY + 10, true);
    }
  }

  public void sendMailGood(byte _type) {
    Param.getInstance().hImgObject = null;
    Param.getInstance().hPackage = null;
    if (this.bytMailSubtabIndex == 3) {
      Param.getInstance().personalPackage.reset(0);
    }
    this.setNpcOption();
    Param.getInstance().bytPopRectStep = 0;
    if (this.bytMailSubtabIndex != 3) {
      NetSend.getInstance().sendNpcMoveOption(_type, (short) 0, 0);
    }
  }

  public void drawNpcOneDialog(Graphics g) {
    if (this.waitingNpcMenu()) return;
    if (UiSkin.enabled() && DCanvas.panCustom) {
      int w = Macro.SCREEN_WIDTH, h = Macro.SCREEN_HEIGHT;
      UiSkin.screenBackground(0, 0, w, h);
      String t = this.strOneTitlestr == null ? "" : this.strOneTitlestr;
      int pw = Macro.font.stringWidth(t) + 60;
      UiSkin.titlePlate((w - pw) >> 1, 6, pw, Macro.FONTHEIGHT + 10, t);
      if (this.strOneMenuOption != null && this.strOneMenuOption.length > 0 || this.bytButtonType[1] == 100) {
        // hoi thoai NPC: cham thang vao lua chon; chi con dau X de dong
        int cs = Macro.FONTHEIGHT + 6;   // goc tren phai khung hoi thoai
        DCanvas.closeOnly(w - cs - 12, 12, cs);
      } else {
        DCanvas.anchorSoftkeys(w >> 1, h - Macro.FONTHEIGHT - 18);
      }
    } else {
      DCanvas.getInstance().drawTitleFullsee(g, this.strOneTitlestr, 16762434, this.strOneMenuOption == null ? 0 : this.strOneMenuOption.length, this.getOneMove(), this.bytWordMaxH);
    }
    byte i;
    if (this.strBakInfo != null && !this.strBakInfo.equals("")) {
      int strWidth = Macro.font.stringWidth(this.strBakInfo);
      int frameW = strWidth + 10;
      i = Macro.FONTHEIGHT;
      int frameX = Macro.SCREEN_WIDTH - frameW >> 1;
      int frameY = Macro.SCREEN_HEIGHT - i - 10;
      DrawBase.DrawString(this.strBakInfo, frameX, frameY, frameW, i, (short) 3, 16777215);
    }
    if (this.strOneMenuOption != null && Param.getInstance().blnIsOk) {
      if (UiSkin.enabled()) {
        UiSkin.contentFrame(8, this.shtNDialogY - 6, StringManager.getNewLineW() + 8, Macro.SCREEN_HEIGHT - this.shtNDialogY - Macro.FONTHEIGHT - 24 + 6, false);
      } else {
      DrawBase.drawBox(12, this.shtNDialogY, StringManager.getNewLineW(), Macro.SCREEN_HEIGHT - this.shtNDialogY - 37, new int[] {
        IDefines.UI_THEME_BACKGROUND,
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_PANEL_LIGHT
      },
      true);
      }
      LayoutStyle.getInstance().drawSelectBox(12, this.shtNDialogY + this.shtOneMenuMove * Macro.FONTHEIGHT, StringManager.getNewLineW(), Macro.FONTHEIGHT);
      short[] _tempicon = (short[]) null;
      String[] _tempMoney = (String[]) null;
      if (Param.getInstance().oSelectNpc != null && Param.getInstance().vMenuMemory != null) {
        _tempicon = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1)).shtIcon;
        _tempMoney = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1)).strOptionMoney;
      }
      if (this.strOneMenuOption.length > this.bytPackMaxH) {
        for (i = 0; i < this.bytPackMaxH; ++i) {
          this.drawWordRoll(g, i, _tempMoney == null ? null: _tempMoney[i + this.shtOneMenuRoll], _tempicon == null ? 0 : _tempicon[i + this.shtOneMenuRoll], this.strOneMenuOption[i + this.shtOneMenuRoll], Param.getInstance().blnNpcOptionWork ? 0 : Macro.INT_PROP_COLOR[0], (short)(UiSkin.enabled() ? 34 : Macro.SCREEN_WIDTH >> 2), (short)(this.shtNDialogY + i * Macro.FONTHEIGHT), this.getOneMove() == i);
        }
        DCanvas.getInstance().setOptionSpoolr(g, Macro.SCREEN_WIDTH - 12, this.shtNDialogY, Macro.SCREEN_HEIGHT - 35, this.bytPackMaxH, this.strOneMenuOption.length, this.getOneMove(), false);
      } else {
        for (i = 0; i < this.strOneMenuOption.length; ++i) {
          this.drawWordRoll(g, i, _tempMoney == null ? null: _tempMoney[i], _tempicon == null ? 0 : _tempicon[i], this.strOneMenuOption[i + this.shtOneMenuRoll], Param.getInstance().blnNpcOptionWork ? 0 : Macro.INT_PROP_COLOR[0], (short)(UiSkin.enabled() ? 34 : Macro.SCREEN_WIDTH >> 2), (short)(this.shtNDialogY + i * Macro.FONTHEIGHT), this.getOneMove() == i);
        }
      }
    }
    if (Param.getInstance().oSelectNpc != null) {
      Param.getInstance().oSelectNpc.draw(g, Macro.npcOneX, Macro.npcOneY);
    }
    PopupDialog.drawPopupRect(g, this.strOneDescribeChar, 0, Macro.npcRectX, Macro.npcRectY, Macro.npcRectW, Macro.npcRectH, true);
  }

  private void drawHelpOption(Graphics g) {
    this.drawFullTiTle(g, this.strOneTitlestr, this.strOneMenuOption.length, this.getOneMove(), this.bytWordMaxH);
    g.setColor(0);
    this.drawWordMove_Y(g, this.strOneDescribeChar, (short)(Macro.FONTHEIGHT + 16), (short)(this.shtNDialogY - Macro.FONTHEIGHT * 2 - 16));
    LayoutStyle.getInstance().drawSelectBox(12, this.shtNDialogY + this.shtOneMenuMove * Macro.FONTHEIGHT, StringManager.getNewLineW(), Macro.FONTHEIGHT);
    short _x = 13;
    byte i;
    short _y;
    if (this.strOneMenuOption.length > this.bytPackMaxH) {
      for (i = 0; i < this.bytPackMaxH; ++i) {
        _y = (short)(this.shtNDialogY + i * Macro.FONTHEIGHT);
        if (this.imgHelpIcon != null) {
          GameUI.getInstance().drawOptionImage(g, this.imgHelpIcon, _x, _y, (byte) 20);
          g.drawString(this.strOneMenuOption[i + this.shtOneMenuRoll], _x + 16, _y, 20);
        }
      }
      DCanvas.getInstance().setOptionSpoolr(g, Macro.SCREEN_WIDTH - 12, this.shtNDialogY, Macro.SCREEN_HEIGHT - 35, this.bytPackMaxH, this.strOneMenuOption.length, this.getOneMove(), false);
    } else {
      for (i = 0; i < this.strOneMenuOption.length; ++i) {
        _y = (short)(this.shtNDialogY + i * Macro.FONTHEIGHT);
        if (this.imgHelpIcon != null) {
          GameUI.getInstance().drawOptionImage(g, this.imgHelpIcon, _x, _y, (byte) 20);
        }
        g.drawString(this.strOneMenuOption[i], _x + 16, _y, 20);
      }
    }
  }

  private void initInlay() {
    this.clearTwoRect();
    this.sloginY = 50;
    this._framY = this.sloginY + Macro.FONTHEIGHT + 2;
    this.setInlayPro(this._framY, true);
    if (!this.ChooseJewel) {
      this.setEquipPackage(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
    }
    this.inlayHole.setBoxIndex(Param.getInstance().HoleIndex, true);
    this.inlay[1].setAnimation(4);
    this.inlay[2].setAnimation(5);
    this.inlayHole.setPopupShow();
    this.strOneTitlestr = StrengthenState == 1 ? "Chọn vị trí muốn khảm": "Chọn vị trí muốn gỡ";
    this.setButton(1, 0, 2);
  }

  private void drawInlay(Graphics g) {
    DCanvas.getInstance().drawTileTextBG(g, "Túi");
    DrawBase.drawString(this.strOneTitlestr, Macro.SCREEN_WIDTH >> 1, this.sloginY, 16762434, 17);
    this.drawInlayPrp(g);
    if (Param.getInstance().describeText != null && !Param.getInstance().describeText.equals("")) {
      int framH = Macro.SCREEN_HEIGHT - 31 - 12 - (this._framY + this._framH + Macro.FONTHEIGHT);
      Param.getInstance().describeText = StringManager.displaceNpcTalk(Param.getInstance().describeText);
      int var10002 = this._framX + Macro.FONTW;
      int var10003 = this._framY + this._framH + Macro.FONTHEIGHT;
      int var10004 = this._framW - (Macro.FONTW << 1);
      StringManager.drawWordMove(g, Param.getInstance().describeText, var10002, var10003, var10004, framH, 16762434, 20);
    }
  }

  public void setInlayPro(int _y, boolean _ifFocal) {
    if (this.inlay == null) {
      this.inlay = new QSprite[3];
      for (int i = 0; i < this.inlay.length; ++i) {
        this.inlay[i] = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId("inlayui", i + "inlayui"), "inlayui", "inlayui", "ingame");
      }
    }
    this.inlay[1].setAnimation(4);
    this._framX = 16;
    this._framY = _y;
    this._framW = Macro.SCREEN_WIDTH - 24 - 8;
    this._framH = this.RoundHole * 3;
    this._holex = (this._framW - (this.RoundHole + this._offx) * 6 >> 1) + this._framX + (this.RoundHole >> 1);
    this._holey = this._framY + (this.RoundHole << 1) / 5 + (this.RoundHole >> 1);
    this._holew = (this.RoundHole + this._offx) * 6;
    this._holeh = (this.RoundHole + this._offx + 1) * 2;
    this.inlayHole = new PackageBox(this._holex, this._holey, this._holew, this._holeh, 12, _ifFocal);
    this.frameBottomY = this._framH;
    Param.getInstance().RunOnce = false;
  }

  public void drawInlayPrp(Graphics g) {
    DrawBase.drawBox(this._framX, this._framY - PackageBox.upDownScroll * Macro.FONTHEIGHT, this._framW, this._framH, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    this.inlayHole.drawInlay(g);
    int goodindex = Param.getInstance().InlayIndex;
    String _tile = ((PackageObject) Param.getInstance().HSInlay.get(new Integer(goodindex))).DescribeProperty;
    if (this.bytMenuState == 11) {
      DrawBase.drawString(_tile, Macro.SCREEN_WIDTH >> 1, this._framY + this.frameBottomY, 16762434, 17);
    }
    if (Param.getInstance().DifferencePro) {
      DrawBase.drawString(_tile, 24, this._framY + this.frameBottomY - PackageBox.upDownScroll * Macro.FONTHEIGHT - 1, 1110603, 20);
    }
  }

  private boolean ErgodicArray(int index) {
    int goodindex = Param.getInstance().InlayIndex;
    if (Param.getInstance().HSInlay.containsKey(new Integer(goodindex))) {
      PackageObject po = (PackageObject) Param.getInstance().HSInlay.get(new Integer(goodindex));
      byte[] data = po.holeDate;
      if (StrengthenState == 1) {
        if (data[index] == 1) {
          return true;
        }
        return false;
      }
      if (StrengthenState == 2) {
        if (data[index] != 2 && data[index] != 3 && data[index] != 4) {
          return false;
        }
        return true;
      }
    }
    return false;
  }

  public void setEquipPackage(Hashtable _goods, int index) {
    Param.getInstance().HSInlay = _goods;
    Param.getInstance().InlayIndex = index;
  }

  private void drawLifeSkill(Graphics g) {
    this.drawTitlTabBackGround(g, "Kỹ năng sinh hoạt");
    byteSkill = this.tabStyleInstance.getTabCurrentIndex();
    int _yyy = this.tabStyleInstance.GettabBottomY + 5;
    this.drawOption(g, this.bytMenuState, this.vTempVessel, (short) 12, (byte) _yyy, this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
  }

  private void drawLifeSkillPurification(Graphics g, String titlename) {
    DCanvas.getInstance().drawTileTextBG(g, titlename);
    short var10003 = (short)(Macro.FONTHEIGHT + 3);
    this.drawPropRect(g, Param.getInstance().hPackage, var10003, Macro.shtRectHeight, this.bytPropMove, this.shtOneMenuMove, this.shtOneMenuRoll, (byte) 1);
    DrawBase.drawBox(this.gridTable.getCell(2, 1).cell_x + 12 + 2, this.gridTable.getCell(2, 1).cell_y + Macro.FONTHEIGHT, this.gridTable.getCell(2, 1).cell_w - 24 - 4, this.strboxwidth, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    DrawBase.drawString(this.strRectPropName, Macro.SCREEN_WIDTH / 2, this.gridTable.getCell(2, 1).cell_y + Macro.FONTHEIGHT + 2, 16762434, 17);
    this.setButton(1, 0, 2);
  }

  private void drawTroopImageOption(Graphics g) {
    this.drawTitlTabBackGround(g, "Đội");
    this.bytChatTeam = this.tabStyleInstance.getTabCurrentIndex();
    Param.getInstance();
    if (Param.bytChatSubTeamNumCount[this.bytChatTeam] != 0) {
      short var10005 = (short)(this.tabStyleInstance.GettabBottomY + 8);
      this.beginCompact(g, var10005 + 2);
      this.drawOption(g, this.bytMenuState, Param.getInstance().vTeam, (short) 12, var10005, this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
      this.endCompact(g);
    }
  }

  private void drawFriendOption(Graphics g) {
    this.drawTitlTabBackGround(g, "Bạn bè");
    this.bytChatRelation = this.tabStyleInstance.getTabCurrentIndex();
    this.beginCompact(g, this.tabStyleInstance.GettabBottomY + 6);
    int _y = this.tabStyleInstance.GettabBottomY + Macro.FONTHEIGHT + 4;
    short _incept = (short)((Param.getInstance().shtNoncePage - 1) * 20);
    byte _temp = this.bytWordMaxH > 20 ? 20 : this.bytWordMaxH;
    int _index = 0;
    int _yy = Macro.FONTHEIGHT + 2;
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    DrawBase.drawBox(10, this.tabStyleInstance.GettabBottomY + 2, this.fromTable.getCell(2, 1).getCellW() - 12 - 8 - this.scroll_OFF, _yy, new int[] {
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    DrawBase.drawString("Tên nick", 12, this.tabStyleInstance.GettabBottomY + 2, common.UiSkin.ink(0), 20);
    DrawBase.drawString(STRING_OPTION_LV, Macro.SCREEN_WIDTH >> 1, this.tabStyleInstance.GettabBottomY + 2, common.UiSkin.ink(0), 17);
    DrawBase.drawString("Phái", Macro.SCREEN_WIDTH - 12 - this.scroll_OFF, this.tabStyleInstance.GettabBottomY + 2, common.UiSkin.ink(0), 24);
    if (this.blnIsLoadOver && Param.getInstance().vCommonList != null && !Param.getInstance().vCommonList.isEmpty() && Param.getInstance().IntRgbColor != null) {
      LayoutStyle.getInstance().drawSelectBox(10, _y + this.shtOneMenuMove * Macro.FONTHEIGHT, StringManager.getNewLineW() + 6 - this.scroll_OFF, Macro.FONTHEIGHT);
    }
    short i;
    if (this.bytMenuState == -31 && this.blnIsLoadOver && this.shtMenuMoveLength != 0) {
      for (i = _incept; i < _incept + this.shtMenuMoveLength; ++i) {
        this.drawGameRelation(g, (TeamObject) Param.getInstance().vCommonList.elementAt(i), (short)(_y + _index * Macro.FONTHEIGHT), i, this.shtOneMenuMove); ++_index;
      }
    }
    if ((this.bytMenuState == -32 || this.bytMenuState == -33) && this.blnIsLoadOver && Param.getInstance().vCommonList != null && !Param.getInstance().vCommonList.isEmpty()) {
      if (this.shtMenuMoveLength > _temp) {
        for (i = _incept; i < _incept + _temp; ++i) {
          int var10003 = i + this.shtOneMenuRoll;
          this.drawGameRelation(g, (TeamObject) Param.getInstance().vCommonList.elementAt(var10003), (short)(Macro.FONTHEIGHT + 4 + _index * Macro.FONTHEIGHT), i, this.shtOneMenuMove); ++_index;
        }
      } else {
        for (i = _incept; i < _incept + this.shtMenuMoveLength; ++i) {
          this.drawGameRelation(g, (TeamObject) Param.getInstance().vCommonList.elementAt(i), (short)(_y + _index * Macro.FONTHEIGHT), i, this.shtOneMenuMove); ++_index;
        }
      }
    }
  this.endCompact(g);
  }

  private void drawMasterList(Graphics g) {
    this.drawTitlTabBackGround(g, "Quan hệ thầy trò");
    this.intRelation = this.tabStyleInstance.getTabCurrentIndex();
    int _y = this.tabStyleInstance.GettabBottomY + 8;
    if (this.blnIsLoadOver && Param.bytChatSubMasterNumCount[this.intRelation] != 0) {
      this.beginCompact(g, _y + 2);
      this.drawOption(g, this.bytMenuState, this.vTempVessel, (short) 12, (short) _y, this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
      this.endCompact(g);
    }
  }

  private void drawEmailList(Graphics g, Vector _vector) {
    this.drawTileTextBG(g, "Thư");
    this.beginCompact(g, 43);
    int _fonty = 38 + Macro.FONTHEIGHT + 4;
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    DrawBase.drawBox(8, 39, Macro.SCREEN_WIDTH - 12 - 4 - this.scroll_OFF, Macro.FONTHEIGHT + 4, new int[] {
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    DrawBase.drawString(IDefines.PERSONAL_EMALL_TITLE_STRING[0], 12, 41, 16762434, 20);
    DrawBase.drawString(IDefines.PERSONAL_EMALL_TITLE_STRING[1], 6 + (Macro.SCREEN_WIDTH - 12) - 6 - this.scroll_OFF, 41, 16762434, 24);
    this.drawOption(g, this.bytMenuState, _vector, (short) 12, (short) _fonty, this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
    this.endCompact(g);
    int _scrox = 6 + (Macro.SCREEN_WIDTH - 12) - (ScrollText.arrowhead_width >> 1);
    int _scroh = Macro.SCREEN_HEIGHT - 38 - 31;
  }

  public void LoadPartnerDate() {
    this.setGrrdTableFrom();
    if (Param.getInstance().PARTNER_relation > 0) {
      String[] explainname = new String[] {
        Param.getInstance().partner.strNickName,
        "" + Param.getInstance().partner.shtLevel,
        ORole.getVocName(Param.getInstance().partner.bytOccupation),
        Param.getInstance().partner.bytCountry == 1 ? "Truyền Nhân Rồng": "Ác Ma",
        Param.getInstance().partner.strConsortia
      };
      this.role_framex = 16;
      this.role_framey = 46;
      this.role_framew = (short)((Macro.SCREEN_WIDTH >> 1) - Macro.FONTW - this.role_framex - 4);
      this.role_frameh = (short)(105 > LayoutStyle.getInstance().FontFramHeight ? 113 : LayoutStyle.getInstance().FontFramHeight + 8);
      LayoutStyle.getInstance().setFont(IDefines.PARTNER_UI_BASE, explainname, this.role_framex + this.role_framew + 2, this.role_framey + 2);
      this._frameH = Macro.SCREEN_HEIGHT - 38 - 31 - 12 - this.role_frameh - 4;
      int _frameY = this.role_framey + this.role_frameh + 4;
      if (this.setRolePartner()) {
        this.scrolltext = new ScrollText(this.getText, this.fromTable.getCell(2, 1).getCellX() + 12 + 4, _frameY, this.fromTable.getCell(2, 1).getCellW() - 24, this._frameH, 16762434, (byte) 0);
      }
    }
    this.setButton(1, 4, 2);
  }

  private boolean setRolePartner() {
    StringBuffer sb = new StringBuffer();
    sb.append(IDefines.PARTNER_UI_StringLove[0]);
    sb.append(Param.getInstance().partner.PARTNER_loves_value);
    sb.append("\n");
    sb.append(IDefines.PARTNER_UI_StringLove[1]);
    sb.append(Param.getInstance().partner.PARTNER_loves_ranking);
    sb.append("\n");
    sb.append(IDefines.PARTNER_UI_StringLove[2]);
    sb.append(Param.getInstance().partner.PARTNER_loves_days);
    sb.append("\n");
    sb.append(IDefines.PARTNER_UI_StringLove[3]);
    sb.append(Param.getInstance().partner.PARTNER_loves_Lv);
    sb.append("\n");
    this.getText = sb.toString();
    return true;
  }

  private void drawPartnerList(Graphics g) {
    if (Param.getInstance().PARTNER_relation == 1) {
      this.PartnerTile = "Quan hệ yêu đương";
    } else {
      this.PartnerTile = "Quan hệ hôn nhân";
    }
    DCanvas.getInstance().drawTileTextBG(g, this.PartnerTile);
    if (Param.getInstance().PARTNER_relation > 0) {
      DrawBase.drawBox(this.role_framex, this.role_framey, this.role_framew, this.role_frameh, new int[] {
        11301955,
        14995858
      },
      true);
      int var10002 = this.role_framex + (this.role_framew >> 1);
      int var10003 = this.role_framey + (this.role_frameh >> 1) + (this.role_frameh >> 2);
      Param.getInstance().partner.draw(g, var10002, var10003);
      LayoutStyle.getInstance().drawFontFrame(g);
      int _frameX = this.fromTable.getCell(2, 1).getCellX() + 12;
      int _frameWidth = this.fromTable.getCell(2, 1).getCellW() - 24;
      int _frameY = this.role_framey + this.role_frameh + 2;
      DrawBase.drawBox(_frameX, _frameY, _frameWidth, this._frameH, new int[] {
        12026667,
        14995858,
        14995858,
        16642234
      },
      true);
      if (this.setRolePartner()) {
        this.scrolltext.drawBread(g);
      }
    }
  }

  public void drawTitlTabBackGround(Graphics g, String title) {
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
    LayoutStyle.getInstance().drawEarBox(g, title, 16762434, IDefines.GLOBAL_UI_MAIN_TITLEBOX_X, 0, IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH, 30);
    this.tabStyleInstance.drawTabStyle(g);
    LayoutStyle.getInstance().drawBeforeBackGround(this.fromTable.getCell(2, 1).getCellX(), this.tabStyleInstance.GettabBottomY, this.fromTable.getCell(2, 1).getCellW(), Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_PANEL
    });
    int _fontx = this.fromTable.getCell(2, 1).getCellX() + this.fromTable.getCell(2, 1).getCellW() - ScrollText.arrowhead_width - 2;
    int _fonty = this.tabStyleInstance.GettabBottomY;
    int _frameh = Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31;
    DCanvas.getInstance().setOptionSpoolr(g, _fontx, _fonty, _fonty + _frameh, this.bytWordMaxH, this.shtMenuMoveLength, this.getOneMove(), false);
  }

  public void drawTileTextBG(Graphics g, String _title) {
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
    int framePosX = 0;
    int framePosY = 38;
    int frameW = Macro.SCREEN_WIDTH;
    int frameH = Macro.SCREEN_HEIGHT - framePosY - 31;
    LayoutStyle.getInstance().drawEarBox(g, _title, 16762434, IDefines.GLOBAL_UI_MAIN_TITLEBOX_X, 0, IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH, 30);
    LayoutStyle.getInstance().drawBeforeBackGround(framePosX, framePosY, frameW, frameH, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_PANEL
    });
    int _scrox = 6 + (Macro.SCREEN_WIDTH - 12) - (ScrollText.arrowhead_width >> 1);
    int _scroy = 38;
    int _scroh = Macro.SCREEN_HEIGHT - 38 - 31;
    DCanvas.getInstance().setOptionSpoolr(g, _scrox, _scroy, _scroy + _scroh, this.bytWordMaxH, this.shtMenuMoveLength, this.getOneMove(), false);
  }

  private void setGrrdTableFrom() {
    short col_count = 1;
    short row_count = 4;
    this.fromTable = new GridTable((short) 0, (short) 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, row_count, col_count, new short[] {
      10,
      12,
      66,
      12
    },
    new short[] {
      100
    });
  }

  public void openMake() {
    this.blnOpenMake = true;
    this.intMakeTime = 3000;
    this.intMakeTimeMax = this.intMakeTime;
  }

  private void logicMake(int _time) {}

  private void FriendTitleChoose() {
    byte newChatRelation = this.tabStyleInstance.getTabCurrentIndex();
    if (this.bytChatRelation != newChatRelation) {
      this.bytChatRelation = newChatRelation;
      switch (this.bytChatRelation) {
      case 0:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendHailFellow((byte) 1, (byte) 1, "");
        this.setState((byte) - 31, "Danh sách bạn");
        break;
      case 1:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendHailFellow((byte) 1, (byte) 2, "");
        this.setState((byte) - 32, "Sổ đen ");
        break;
      case 2:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendHailFellow((byte) 1, (byte) 3, "");
        this.setState((byte) - 33, "Truy nã ");
      }
    }
  }

  public void drawGameRelation(Graphics g, TeamObject _to, short _y, short _index, short _move) {
    int _showW = (Macro.SCREEN_WIDTH >> 1) - 12;
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    StringManager.drawWordRightToLeft(_to.strName, 12, _y, _showW, _to.blnIsOnLine ? 16762434 : 12697792, 1, _move == _index);
    String occupation;
    if (this.bytMenuState == -48) {
      DrawBase.drawString(_to.blnIsOnLine ? "" + _to.shtLevel: "-- ", Macro.SCREEN_WIDTH >> 1, _y, _to.blnIsOnLine ? 16762434 : 12697792, 17);
      occupation = "";
      if (_to.blnIsOnLine) {
        occupation = ORole.getVocName(_to.bytOcc);
      }
      DrawBase.drawString(_to.blnIsOnLine ? occupation: "--", Macro.SCREEN_WIDTH - 12 - this.scroll_OFF, _y, _to.blnIsOnLine ? 16762434 : 12697792, 24);
    } else {
      DrawBase.drawString(_to.blnIsOnLine ? "" + _to.shtLevel: "-- ", Macro.SCREEN_WIDTH >> 1, _y, _to.blnIsOnLine ? 16762434 : 12697792, 17);
      occupation = "";
      if (_to.blnIsOnLine) {
        occupation = ORole.getVocName(_to.bytOcc);
      }
      DrawBase.drawString(_to.blnIsOnLine ? occupation: "--", Macro.SCREEN_WIDTH - 12 - this.scroll_OFF, _y, _to.blnIsOnLine ? 16762434 : 12697792, 24);
    }
  }

  public void drawMailRecv(Vector _vector, Graphics g) {
    this.drawFullTiTle(g, this.strOneTitlestr, _vector != null ? _vector.size() : 0, this.getOneMove(), this.bytWordMaxH);
    this.tabStyleInstance.drawTabStyle(g);
    if (_vector != null) {
      if (!_vector.isEmpty()) {
        short _tempMovegun = this.shtOneMenuRoll;
        short _x = 12;
        short _y = (short)(70 + Macro.FONTHEIGHT);
        short _rx = 12;
        short _ry = (short)(70 + Macro.FONTHEIGHT);
        short _move = this.shtOneMenuMove;
        g.setColor(common.UiSkin.ink(0));
        g.drawString(STRING_MAIL_RECV_TYPE, _x + 4, _y - Macro.FONTHEIGHT, 20);
        g.drawString(STRING_MALL_RECV_TITLE, Macro.SCREEN_WIDTH / 2, _y - Macro.FONTHEIGHT, 17);
        g.drawString(STRING_MAIL_RECV_ADDRESSER, Macro.SCREEN_WIDTH - 12 - 3 * Macro.FONTHEIGHT, _y - Macro.FONTHEIGHT, 20);
        LayoutStyle.getInstance().drawSelectBox(_rx, _ry + _move * Macro.FONTHEIGHT, StringManager.getNewLineW(), Macro.FONTHEIGHT);
        _rx = (short)(_rx + 2);
        int _max = this.bytWordMaxH;
        byte _shtNewLine = Macro.FONTHEIGHT;
        if (_max > _vector.size()) {
          _max = _vector.size();
          _tempMovegun = 0;
          boolean var16 = false;
        }
        for (short i = 0; i < _max; ++i) {
          PackageObject _po = (PackageObject) _vector.elementAt(i + _tempMovegun);
          short _witdh = (short)(Macro.font.stringWidth(_po.strInfo) + 12);
          g.setColor(_po.intColor);
          g.drawString(strMailType[_po.bytType], _x + 4, (short)(_y + i * Macro.FONTHEIGHT), 20);
          g.drawString(_po.strTitle, Macro.SCREEN_WIDTH / 2, (short)(_y + i * Macro.FONTHEIGHT), 17);
          g.drawString(_po.strInfo, Macro.SCREEN_WIDTH - 12 - _witdh, (short)(_y + i * Macro.FONTHEIGHT), 20);
        }
        this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 4, true);
      }
    }
  }

  public void drawImageOption(Vector _vector, Graphics g) {
    this.drawFullTiTle(g, this.strOneTitlestr, _vector != null ? _vector.size() : 0, this.getOneMove(), this.bytWordMaxH);
    this.drawOption(g, this.bytMenuState, _vector, (short) 12, (short)(Macro.FONTHEIGHT + 16), this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
    short _upy;
    switch (Param.getInstance().bytNpcDataType) {
    case 1:
      if (_vector != null && ((SkillObject) _vector.elementAt(this.getOneMove())).intCDTime != 0) {
        this.drawFingerRect(g, "" + ((SkillObject) _vector.elementAt(this.getOneMove())).intCDTime, "", true);
      }
      this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 6, true);
      break;
    case 2:
      StringBuffer sb = new StringBuffer();
      if (ORPMe.ME.shtCNowNum == -1) {
        sb.append("-");
      } else {
        sb.append(ORPMe.ME.shtCNowNum);
      }
      sb.append("/");
      sb.append(ORPMe.ME.shtCAllNum);
      _upy = (short)(Macro.SCREEN_WIDTH / 2 + Macro.font.stringWidth(ORPMe.ME.strConsortia) / 2 + Macro.font.stringWidth("200/200") + 5);
      StringManager.drawShadowWord(g, sb.toString(), _upy, 2, Macro.INT_TITLE_COLOR[1], Macro.INT_TITLE_COLOR[0], 24);
      this.drawPage(g, Param.getInstance().shtNoncePage, Param.getInstance().shtAllPage);
      break;
    case 3:
      if (this.bytTwoMenuState == 3) {
        GameUI.getInstance().drawRectTypeA(g, " ", STRING_OPTION_SEE, 0, "");
        g.setColor(this.intColor);
        g.drawString(this.strSeeTitlestr, Macro.SCREEN_WIDTH / 2, 2, 17);
        short _MakeNum = ((MakeObject) _vector.elementAt(this.getOneMove())).shtCanNum;
        if (_MakeNum > 0) {
          g.drawString("" + _MakeNum, (Macro.SCREEN_WIDTH + Macro.font.stringWidth(this.strSeeTitlestr)) / 2 + 5, 2, 17);
        }
        _upy = (short)(Macro.FONTHEIGHT + 3 + 13);
        short _uph = (short)(Macro.shtRectHeight - 26);
        this.drawWordMove_Y(g, this.strOneDescribeChar, _upy, _uph);
        short _downy = (short)(Macro.FONTHEIGHT + 3 + Macro.shtRectHeight + 3 + Macro.FONTHEIGHT + 2 + 3 + 13);
        this.drawMackStuffMove(g, (MakeObject) _vector.elementAt(this.getOneMove()), _downy, (short)(this.MENU_HEIGHT - 3 - 13 - _downy));
      }
      this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 6, true);
      break;
    case 4:
      if (_vector != null) {
        int _intPrice = ((PackageObject) _vector.elementAt(this.getOneMove())).intPaiMaiPrice;
        _upy = ((PackageObject) _vector.elementAt(this.getOneMove())).shtLevel;
        this.drawFingerRect(g, "" + _intPrice, "" + _upy, true);
      }
      this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 6, true);
      break;
    case 5:
    case 6:
      if (Param.getInstance().vCommonList != null && !this.strRectPropName.equals("")) {
        this.drawFingerRect(g, this.strRectPropName, "", false);
      }
      this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 6, true);
      break;
    case 7:
      this.drawPage(g, Param.getInstance().shtNoncePage, Param.getInstance().shtAllPage);
      break;
    case 8:
      if (_vector != null) {
        String _name = ((PackageObject) _vector.elementAt(this.getOneMove())).strPropName;
        this.drawFingerRect(g, _name, "", false);
      }
      this.drawMoney(g, ORPMe.Gold, -1, this.MENU_HEIGHT + 6, true);
      break;
    case 9:
      if (_vector != null) {
        this.setFingerNewLineRect(g, (String[]) _vector.elementAt(this.getOneMove()));
      }
    }
  }

  private void initFaction(Vector _vector) {
    this.clearMove();
    if (_vector != null && !_vector.isEmpty()) {
      this.shtMenuMoveLength = (short) _vector.size();
      int backH = Macro.SCREEN_HEIGHT - 38 - 31 - 12 - Macro.FONTHEIGHT + 4;
      this.bytWordMaxH = (byte)(backH / Macro.FONTHEIGHT);
      this.setChoiceMove(this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
      this.setButton(1, 4, 2);
    } else {
      this.shtMenuMoveLength = 0;
      this.setButton(1, 4, 2);
    }
  }

  // ---- danh sach gon tren man hinh rong: bang dat giua, rong toi da LIST_MAX (cot ten/cap/chuc vu khong bi keo dai) ----
  private static final int LIST_MAX = 600;
  private boolean compactOn;
  private int compactSavedW;
  private int compactDx;

  private void beginCompact(Graphics g, int top) {
    int W = Macro.SCREEN_WIDTH;
    if (!UiSkin.enabled() || W <= LIST_MAX + 120 || this.compactOn) {
      return;
    }
    this.compactDx = (W - LIST_MAX) >> 1;
    UiSkin.section(this.compactDx + 4, top - 4, LIST_MAX - 8, Macro.SCREEN_HEIGHT - 31 - top - 4);
    this.compactSavedW = W;
    this.compactOn = true;
    Macro.SCREEN_WIDTH = (short) LIST_MAX;
    g.translate(this.compactDx, 0);
    g.setClip(0, 0, LIST_MAX, Macro.SCREEN_HEIGHT);
  }

  private void endCompact(Graphics g) {
    if (!this.compactOn) {
      return;
    }
    this.compactOn = false;
    g.translate(-this.compactDx, 0);
    Macro.SCREEN_WIDTH = (short) this.compactSavedW;
    g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
  }

  private void drawFaction(Graphics g) {
    this.drawTileTextBG(g, "Bang hội");
    this.beginCompact(g, 43);
    int _fonty = 38 + Macro.FONTHEIGHT + 4;
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    DrawBase.drawBox(8, 39, Macro.SCREEN_WIDTH - 12 - 4 - this.scroll_OFF, Macro.FONTHEIGHT + 4, new int[] {
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    DrawBase.drawString("Nhân vật", 12, 41, 16762434, 20);
    DrawBase.drawString(STRING_OPTION_LV, Macro.SCREEN_WIDTH >> 1, 41, 16762434, 17);
    DrawBase.drawString("Chức vụ", 6 + (Macro.SCREEN_WIDTH - 12) - 6 - this.scroll_OFF, 41, 16762434, 24);
    this.drawOption(g, this.bytMenuState, Param.getInstance().vCommonList, (short) 12, (short)(_fonty + 1), this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
    this.endCompact(g);
  }

  private void drawFactionMemberList(Graphics g, TeamObject _to, short _x, short _y, short _index, short _move) {
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    int _positionx = 6 + (Macro.SCREEN_WIDTH - 12) - 6 - this.scroll_OFF;
    int _showW = (Macro.SCREEN_WIDTH >> 1) - 12 - Macro.FONTW;
    String _remark = getInstance().getLeaguerRemark(_to);
    int _color;
    if (_to.bytTroopRank == 3) {
      _color = _to.blnIsOnLine ? 15550986 : Macro.INT_PROP_COLOR[0];
    } else if (_to.bytTroopRank == 2) {
      _color = _to.blnIsOnLine ? 15571968 : Macro.INT_PROP_COLOR[0];
    } else {
      _color = _to.blnIsOnLine ? common.UiSkin.ink(0) : Macro.INT_PROP_COLOR[0];
    }
    StringManager.drawWordRightToLeft(_to.strName, _x, _y, _showW, _color, 1, _move == _index);
    DrawBase.drawString(_to.blnIsOnLine ? "" + _to.shtLevel: "-- ", Macro.SCREEN_WIDTH >> 1, _y, _color, 17);
    DrawBase.drawString(_remark, _positionx, _y, _color, 24);
  }

  private void initRankList(String index) {
    this.clearMove();
    this.strOneTitlestr = ((String[]) Param.getInstance().Main_List.elementAt(Integer.parseInt(index)))[1] + " Bảng Xếp Hạng";
    byte _MainmenuID = Byte.parseByte(((String[]) Param.getInstance().Main_List.elementAt(Integer.parseInt(index)))[0]);
    this.MainmenuID = _MainmenuID;
    this.mainIndex = Byte.parseByte(index);
    Vector _vec = (Vector) Param.getInstance().MainOccupation_List.get(new Integer(_MainmenuID));
    byte _menuLevel = Byte.parseByte(((String[]) _vec.elementAt(Integer.parseInt(index)))[2]);
    byte _menuID = Byte.parseByte(((String[]) _vec.elementAt(Integer.parseInt(index)))[0]);
    this.menuID = _menuID;
    DCanvas.getInstance().setNetLoad(true);
    NetSend.getInstance().sendRankList((byte) 1, _menuLevel, _menuID, (byte) 0, (byte) 0);
  }

  public void RecvRankValue() {
    this.rkScroll = 0;
    this.rkVel = 0;
    if (Param.getInstance().Tab_Name != null && Param.getInstance().Member_List != null) {
      this.shtMenuMoveLength = (short) Param.getInstance().Member_List.size();
      int backH = Macro.SCREEN_HEIGHT - 38 - 31 - 12 - Macro.FONTHEIGHT + 4;
      this.bytWordMaxH = (byte)(backH / Macro.FONTHEIGHT);
      Vector _vec = (Vector) Param.getInstance().MainOccupation_List.get(new Integer(this.MainmenuID));
      byte _menuID = Byte.parseByte(((String[]) _vec.elementAt(this.mainIndex))[3]);
      if (_menuID == 1) {
        this.setButton(1, 4, 2);
      } else {
        this.setButton(1, 100, 2);
      }
    } else {
      this.shtMenuMoveLength = 0;
      this.setButton(1, 100, 2);
    }
  }

  private void drawRankList(Graphics g) {
    this.drawTileTextBG(g, this.strOneTitlestr);
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    int screenwidth = Macro.SCREEN_WIDTH - 12 - 4 - this.scroll_OFF - 4;
    this.rankingShowW = screenwidth / 8;
    this.nameShowW = screenwidth * 3 / 8;
    this.occShowW = screenwidth / 4;
    this.valueShow = screenwidth / 4;
    int _fonty = 38 + Macro.FONTHEIGHT + 4;
    if (Param.getInstance().Tab_Name != null) {
      DrawBase.drawBox(8, 39, Macro.SCREEN_WIDTH - 12 - 4 - this.scroll_OFF, Macro.FONTHEIGHT + 4, new int[] {
        IDefines.UI_THEME_PANEL_LIGHT
      },
      true);
      DrawBase.drawString(Param.getInstance().Tab_Name[0], 12 + (this.rankingShowW >> 1), 41, 16762434, 17);
      DrawBase.drawString(Param.getInstance().Tab_Name[1], 12 + this.rankingShowW + 1, 41, 16762434, 20);
      DrawBase.drawString(Param.getInstance().Tab_Name[2], 12 + this.rankingShowW + this.nameShowW, 41, 16762434, 20);
      DrawBase.drawString(Param.getInstance().Tab_Name[3], 12 + this.rankingShowW + this.nameShowW + this.occShowW + this.valueShow, 41, 16762434, 24);
    }
    if (Param.getInstance().Member_List != null) {
      if (UiSkin.enabled()) {
        this.drawRankSmooth(g, _fonty + 1);
      } else {
        this.drawOption(g, this.bytMenuState, Param.getInstance().Member_List, (short) 12, (short)(_fonty + 1), this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
      }
    }
    if (UiSkin.enabled()) {
      // cham thang vao dong de thao tac: bo nut Thao Tac, chi giu dau X
      int[] c = UiSkin.closeSpot();
      DCanvas.closeOnly(c[0], c[1], c[2]);
    }
  }

  // ---- APK: bang xep hang cuon muot theo ngon tay (theo diem anh, co quan tinh) ----
  private int rkScroll, rkStart, rkTop, rkVisH;
  private float rkVel;
  private int rkLastDY;
  private boolean rkDrag;

  private void drawRankSmooth(Graphics g, int top) {
    java.util.Vector v = Param.getInstance().Member_List;
    int rowH = Macro.FONTHEIGHT;
    int visH = this.bytWordMaxH * rowH;
    this.rkTop = top;
    this.rkVisH = visH;
    int maxS = Math.max(0, v.size() * rowH - visH);
    int y0 = DCanvas.dragY0();
    if (DCanvas.isDown() && y0 >= top && y0 <= top + visH) {
      int dy = DCanvas.dragY() - y0;
      if (!this.rkDrag) {
        this.rkDrag = true;
        this.rkStart = this.rkScroll;
        this.rkLastDY = dy;
        this.rkVel = 0;
      }
      this.rkVel = this.rkVel * 0.5f + (this.rkLastDY - dy) * 0.5f;
      this.rkLastDY = dy;
      this.rkScroll = this.rkStart - dy;
    } else {
      this.rkDrag = false;
      if (Math.abs(this.rkVel) > 0.5f) {
        this.rkScroll += (int) this.rkVel;
        this.rkVel *= 0.92f;
      } else {
        this.rkVel = 0;
      }
    }
    if (this.rkScroll < 0) { this.rkScroll = 0; this.rkVel = 0; }
    if (this.rkScroll > maxS) { this.rkScroll = maxS; this.rkVel = 0; }
    int cx = g.getClipX(), cy = g.getClipY(), cw = g.getClipWidth(), ch = g.getClipHeight();
    g.setClip(8, top, Macro.SCREEN_WIDTH - 16, visH);
    int sel = this.getOneMove();
    int first = this.rkScroll / rowH, last = Math.min(v.size() - 1, (this.rkScroll + visH) / rowH);
    for (int k = first; k <= last; k++) {
      int y = top + k * rowH - this.rkScroll;
      if (y < top - rowH / 2 || y + rowH > top + visH + rowH / 2) continue;   // chu ve de len tieu de / day khung
      if (k == sel) UiSkin.glass(10, y, Macro.SCREEN_WIDTH - 22, rowH, 0xC9A45C, 110);
      this.drawRankMemberList(g, (TeamObject) v.elementAt(k), (short) 12, (short) y, (short) k, (short) sel);
    }
    g.setClip(cx, cy, cw, ch);
    // thanh vi tri mong ben phai
    if (maxS > 0) {
      int bh = Math.max(20, visH * visH / (v.size() * rowH));
      int by = top + (visH - bh) * this.rkScroll / maxS;
      UiSkin.glass(Macro.SCREEN_WIDTH - 14, by, 3, bh, 0xC9A45C, 160);
    }
  }

  private void drawRankMemberList(Graphics g, TeamObject _to, short _x, short _y, short index, short _move) {
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    // moi dong cung mot mau chu de doc (truoc day nguoi offline mau nen -> khong thay)
    int _color = common.UiSkin.enabled() ? common.UiSkin.TEXT : (_to.blnIsOnLine ? 12697792 : IDefines.UI_THEME_BACKGROUND);
    byte _rank = _to.ranking;
    String _name = _to.strName;
    String _occ = _to.occupation;
    int _rankvalue = _to.rankValue;
    StringManager.drawWordRightToLeft("" + _rank, _x - 2, _y, this.rankingShowW - 1, _color, 0, _move == index);
    StringManager.drawWordRightToLeft(_name, _x + this.rankingShowW - 1, _y, this.nameShowW - 4, _color, 1, _move == index);
    StringManager.drawWordRightToLeft(_occ, _x + this.rankingShowW + this.nameShowW - 2, _y, this.occShowW - 2, _color, 1, _move == index);
    // so lon (luc chien, tien...) co dau cham ngan cach hang nghin
    StringManager.drawWordRightToLeft(PowerHub.fmt(_rankvalue), _x + this.rankingShowW + this.nameShowW + this.occShowW - 2 + this.valueShow, _y, this.valueShow - 1, _color, 2, _move == index);
  }

  public void cleanRankList() {
    Param.getInstance().Main_Name = null;
    Param.getInstance().Tab_Name = null;
    Param.getInstance().Main_List = null;
    Param.getInstance().Second_List = null;
    Param.getInstance().Submenu_List = null;
    Param.getInstance().Member_List = null;
    Param.getInstance().Occupation_List = null;
    Param.getInstance().MainOccupation_List = null;
  }

  private void drawNpcList(Graphics g) {
    this.drawTileTextBG(g, "Danh sách NPC");
    this.drawOption(g, this.bytMenuState, Param.getInstance().htAreaMapNpcList, (short) 12, (short)(Macro.FONTHEIGHT / 2 + 38), this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH);
  }

  public void setTitle(String[] _strs) {
    this.bytTitleMove = 0;
    this.strsTitle = _strs;
    this.setTitlePlace((byte) this.strsTitle.length);
  }

  public void setMakeList(byte _type) {
    if (Param.getInstance().vCommonList != null && !Param.getInstance().vCommonList.isEmpty()) {
      if (_type == -113) {
        this.getMakeSkillContent();
      } else {
        this.getMakeContent();
      }
    } else {
      this.shtMenuMoveLength = 0;
      this.setButton(1, 100, 2);
    }
  }

  private void clearMakeContent() {
    this.vTempVessel = null;
    this.shtMenuMoveLength = 0;
    Param.getInstance().hImgObject = null;
    this.setButton(1, 100, 2);
    this.clearMove();
  }

  private void getMakeContent() {
    for (byte i = 0; i < Param.getInstance().vCommonList.size(); ++i) {
      if (Param.getInstance().IntRgbColor == null) {
        Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
      }
      MakeObject _mo = (MakeObject) Param.getInstance().vCommonList.elementAt(i);
      if (this.bytTitleMove == _mo.bytType) {
        if (this.vTempVessel == null) {
          this.vTempVessel = new Vector(1, 1);
        }
        GameUI.getInstance().addObjectImg(_mo.shtIcon, "prop");
        this.vTempVessel.addElement(_mo);
      }
    }
    if (this.vTempVessel != null) {
      this.shtMenuMoveLength = (short) this.vTempVessel.size();
      this.setButton(1, 4, 2);
    }
  }

  private void getMakeSkillContent() {
    if (Param.getInstance().vCommonList != null) {
      if (Param.getInstance().IntRgbColor == null) {
        Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
      }
      for (byte i = 0; i < Param.getInstance().vCommonList.size(); ++i) {
        SkillObject _so = (SkillObject) Param.getInstance().vCommonList.elementAt(i);
        if (this.bytTitleMove == _so.bytType) {
          if (this.vTempVessel == null) {
            this.vTempVessel = new Vector(1, 1);
          }
          GameUI.getInstance().addObjectImg(_so.shtIcon, "prop");
          this.vTempVessel.addElement(_so);
        }
      }
      if (this.vTempVessel != null) {
        this.shtMenuMoveLength = (short) this.vTempVessel.size();
        this.setButton(1, 4, 2);
      }
    }
  }

  public void setExchangeSee(short _move) {
    Param.getInstance().bytNpcDataType = 3;
    this.bytTwoMenuState = 3;
    MakeObject _ma = (MakeObject) Param.getInstance().vCommonList.elementAt(_move);
    this.intColor = _ma.intColor;
    this.strSeeTitlestr = _ma.strName;
    this.strOneDescribeChar = StringManager.wenZi(_ma.strInfo, StringManager.getNewLineW());
    this.setWordMove();
    this.setButton(1, 100, 2);
  }

  public void setMakeSee(short _move) {
    Param.getInstance().bytNpcDataType = 3;
    this.bytTwoMenuState = 3;
    MakeObject _ma = (MakeObject) this.vTempVessel.elementAt(_move);
    this.intColor = _ma.intColor;
    this.strSeeTitlestr = _ma.strName;
    this.strOneDescribeChar = StringManager.wenZi(_ma.strInfo, StringManager.getNewLineW());
    this.setWordMove();
    this.setButton(1, 100, 2);
  }

  public void setMailList(short _move) {
    if (Param.getInstance().vCommonList != null && !Param.getInstance().vCommonList.isEmpty()) {
      this.shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
      this.setChoiceMove(this.shtMenuMoveLength, _move, this.bytWordMaxH);
      this.strRectPropName = ((MailObject) Param.getInstance().vCommonList.elementAt(this.getOneMove())).strName;
      FormDes.getInstance().bytTypeMail = 1;
    } else {
      this.strRectPropName = "";
      this.shtMenuMoveLength = 0;
    }
    this.setButton(1, 4, 2);
  }

  public void setMailContent(short _move) {
    if (Param.getInstance().vCommonList != null && !Param.getInstance().vCommonList.isEmpty()) {
      MailObject _mo = (MailObject) Param.getInstance().vCommonList.elementAt(_move);
      this.strSeeTitlestr = _mo.strTitle;
      StringBuffer sb = new StringBuffer();
      sb.append("Ngày：" + _mo.strTime);
      sb.append("\n");
      sb.append(FormDes.STRING_INPUT_SUBJECT + this.strSeeTitlestr);
      sb.append("\n");
      sb.append("Người gửi：" + _mo.strName);
      sb.append("\n");
      sb.append("Đính kèm：" + _mo.strContent);
      new FullInfo("Thư", 0, this.bytMenuState);
      FullInfo.getInstance().setFullRectMenu(sb.toString());
    } else {
      this.setButton(1, 100, 2);
    }
  }

  public void drawMailContent(Graphics g, String[] _string, int _x, int _y, byte _move, byte _maxh, byte _modi) {
    if (_string != null) {
      g.setColor(0);
      short i;
      if (_string.length > _maxh) {
        for (i = 0; i < _maxh; ++i) {
          if (i + _move >= _string.length - 3) {
            g.drawString(_string[i + _move], Macro.SCREEN_WIDTH - 12, _y + i * Macro.FONTHEIGHT, 24);
          } else {
            g.drawString(_string[i + _move], _x, _y + i * Macro.FONTHEIGHT, _modi);
          }
        }
      } else {
        for (i = 0; i < _string.length; ++i) {
          if (i >= _string.length - 3) {
            g.drawString(_string[i], Macro.SCREEN_WIDTH - 12, _y + i * Macro.FONTHEIGHT, 24);
          } else {
            g.drawString(_string[i], _x, _y + i * Macro.FONTHEIGHT, _modi);
          }
        }
      }
    }
  }

  public void setChoiceMove(int _size, short _move, short _max) {
    if (_move > _size - 1) {
      if (this.shtOneMenuRoll > 0) {--this.shtOneMenuRoll;
      } else if (this.shtOneMenuMove > 0) {--this.shtOneMenuMove;
      }
    }
    if (_size > _max && this.shtOneMenuRoll + _max > _size) {--this.shtOneMenuRoll; ++this.shtOneMenuMove;
    }
  }

  public void setParcelPostButton(short _move) {
    if (Param.getInstance().vCommonList != null && !Param.getInstance().vCommonList.isEmpty()) {
      this.shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
      if (Param.getInstance().IntRgbColor == null) {
        Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), Macro.FONTHEIGHT, 1144385017);
      }
      this.setChoiceMove(this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
      PackageObject _po = (PackageObject) Param.getInstance().vCommonList.elementAt(this.getOneMove());
      if (_po != null) {
        this.strRectPropName = _po.strInfo;
      }
      this.setButton(1, 4, 2);
    } else {
      this.strRectPropName = "";
      this.shtMenuMoveLength = 0;
      this.setButton(1, 100, 2);
    }
  }

  private void drawFingerRect(Graphics g, String _str, String _lv, boolean _is) {
    short _y = (short)(Macro.FONTHEIGHT + 16 + this.shtOneMenuMove * Macro.FONTHEIGHT);
    if (this.shtOneMenuMove == 0) {
      this.blnShow = false;
    } else if (this.shtOneMenuMove == this.bytWordMaxH - 1) {
      this.blnShow = true;
    }
    this.drawFingerInfo(g, _str, _lv, _y, _is, this.blnShow);
  }

  private void setFingerNewLineRect(Graphics g, String[] _str) {
    String[] _strinfo = StringManager.wenZi(_str[1], StringManager.getNewLineW() - Macro.font.stringWidth(_str[0]));
    short _w = (short)(Macro.font.stringWidth(_strinfo[0]) + 12);
    short _x = (short)(Macro.SCREEN_WIDTH - 12 - _w);
    short _h = (short)(Macro.FONTHEIGHT * _strinfo.length + 4);
    short _tempy = (short)(Macro.FONTHEIGHT + 16 + this.shtOneMenuMove * Macro.FONTHEIGHT);
    short _y;
    if (this.MENU_HEIGHT - _tempy >= _h) {
      _y = (short)(_tempy + Macro.FONTHEIGHT);
      this.blnShow = false;
    } else {
      this.blnShow = true;
      _y = (short)(_tempy - Macro.FONTHEIGHT - _h);
    }
    GameUI.getInstance().drawChatRect(g, _x, _y, _w, _h, 10, this.blnShow);
    g.setColor(16777215);
    for (short i = 0; i < _strinfo.length; ++i) {
      g.drawString(_strinfo[i], _x + 6, _y + i * Macro.FONTHEIGHT + 2, 20);
    }
  }

  private void drawServeInfo(Graphics g) {
    this.drawFullTiTle(g, this.strOneTitlestr, this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
    LayoutStyle.getInstance().drawBeforeBackGround(4, 38, (Macro.SCREEN_WIDTH - 8), Macro.SCREEN_HEIGHT - 38 - 30, new int[] {
     IDefines.UI_THEME_GOLD,
     IDefines.UI_THEME_PANEL_DARK,
     IDefines.UI_THEME_PANEL
    });
    g.setColor(common.UiSkin.ink(0));
    g.drawString(Pram.strMenuServeInfo[0], 19, 43, 20);
    g.drawString(Pram.strMenuServeInfo[1] + Macro.VERSION, 19, 43 + Macro.FONTHEIGHT, 20);
    g.drawString(Pram.strMenuServeInfo[2], 19, 43 + Macro.FONTHEIGHT * 2, 20);
    g.drawString(Pram.strMenuServeInfo[3], 19, 43 + Macro.FONTHEIGHT * 3, 20);
  }

  private void drawSetting(Graphics g) {
    DCanvas.getInstance().drawmenuBack(g, this.shtMenuMoveLength, 17, this.getOneMove(), this.bytWordMaxH);
    LayoutStyle.getInstance().drawEarBox(g, "Thiết lập", 16762434, IDefines.GLOBAL_UI_MAIN_TITLEBOX_X, 0, IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH, 30);
    LayoutStyle.getInstance().drawBeforeBackGround(2, 36, (Macro.SCREEN_WIDTH - 8), Macro.SCREEN_HEIGHT - 38 - 30 - 2, new int[] {
     IDefines.UI_THEME_GOLD,
     IDefines.UI_THEME_PANEL_DARK,
     IDefines.UI_THEME_PANEL
    });
    DCanvas.getInstance().setOptionSpoolr(g, Macro.SCREEN_WIDTH - 12, 33, Macro.SCREEN_HEIGHT - 30, 5, Pram.STR_SET_SWITCH.length, this.bytSetWordMove, false);
    short sht_string_switch_x = 30;
    short sht_string_switch_y = 50;
    short sht_box_switch_x = (short)(sht_string_switch_x + Macro.font.stringWidth("Chặn người chơi") + 20);
    short sht_box_switch_w = (short)(Macro.SCREEN_WIDTH - sht_box_switch_x - 40);
    short sht_box_switch_h = (short)(Macro.FONTHEIGHT + 5);
    this.sht_box_space = (short)((Macro.SCREEN_HEIGHT - sht_string_switch_y - 30 - 6 * sht_box_switch_h) / 6);
    this.sht_Triangle_L_x = (short)(sht_box_switch_x - this.triangle_widht - 2);
    this.sht_Triangle_R_x = (short)(sht_box_switch_x + sht_box_switch_w + this.triangle_widht + 2);
    this.sht_Triangle_y = (short)(sht_string_switch_y + 2);
    g.setClip(sht_string_switch_x, sht_string_switch_y, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT - 40 - 50);
    for (int i = 0; i < Pram.STR_SET_SWITCH.length; ++i) {
      DrawBase.drawBox(sht_box_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * i, sht_box_switch_w, sht_box_switch_h, new int[] {
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_PANEL_DARK,
        IDefines.UI_THEME_PANEL
      },
      true);
      DrawBase.drawRoundRect(sht_box_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * this.bytSetBoxY, sht_box_switch_w - 1, sht_box_switch_h - 1, 2, 2, IDefines.UI_THEME_GOLD);
      if (this.bytSetBoxY == i) {
        this.triangle[0].drawAnimation(g, this.sht_Triangle_L_x + this.triangle_widht, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * i + 2 + (this.triangle_height >> 1));
        this.triangle[1].drawAnimation(g, this.sht_Triangle_R_x - this.triangle_widht, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * i + 2 + (this.triangle_height >> 1));
      } else {
        this.triangle[0].drawAnimationFrame(g, 0, 0, this.sht_Triangle_L_x + this.triangle_widht, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * i + 2 + (this.triangle_height >> 1));
        this.triangle[0].drawAnimationFrame(g, 2, 0, this.sht_Triangle_R_x - this.triangle_widht, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * i + 2 + (this.triangle_height >> 1));
      }
      DrawBase.drawShadowString(Pram.STR_SET_SWITCH[i], sht_string_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * (i - this.bytSetWordY), 16766720, 0, 20);
    }
    DrawBase.DrawString(Pram.STR_SHOW_EFFECT[this.bytSetShow], sht_box_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * (0 - this.bytSetWordY), sht_box_switch_w, sht_box_switch_h, (short) 3, 0);
    DrawBase.DrawString(Pram.STR_OPTION_OPENANDCLOSE[this.bytSetChannel], sht_box_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * (1 - this.bytSetWordY), sht_box_switch_w, sht_box_switch_h, (short) 3, 0);
    DrawBase.DrawString(Pram.STR_SHOWNAME_OPTION[this.bytShowName], sht_box_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * (2 - this.bytSetWordY), sht_box_switch_w, sht_box_switch_h, (short) 3, 0);
    DrawBase.DrawString(Pram.STR_OPTION_OPENANDCLOSE[this.bytSetWeather], sht_box_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * (3 - this.bytSetWordY), sht_box_switch_w, sht_box_switch_h, (short) 3, 0);
    DrawBase.DrawString(Pram.STR_OPTION_OPENANDCLOSE[this.bytSetShowRole], sht_box_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * (4 - this.bytSetWordY), sht_box_switch_w, sht_box_switch_h, (short) 3, 0);
    DrawBase.DrawString(Pram.STR_OPTION_OPENANDCLOSE[this.bytAutoWalk], sht_box_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * (5 - this.bytSetWordY), sht_box_switch_w, sht_box_switch_h, (short) 3, 0);
    DrawBase.DrawString(Pram.STR_OPTION_OPENANDCLOSE[this.bytAutoSelect], sht_box_switch_x, sht_string_switch_y + (sht_box_switch_h + this.sht_box_space) * (6 - this.bytSetWordY), sht_box_switch_w, sht_box_switch_h, (short) 3, 0);
    g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
  }

  public void setStudySkill() {
    if (Param.getInstance().vCommonList != null && !Param.getInstance().vCommonList.isEmpty()) {
      this.shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
      this.setButton(1, 4, 2);
      Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
      this.setChoiceMove(this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
    } else {
      this.shtMenuMoveLength = 0;
      this.setButton(1, 100, 2);
    }
    Param.getInstance().bytNpcDataType = 1;
    this.bytWordMaxH = Macro.bytMaxFullRow;
  }

  private void pointTaskMeed() {
    if (DCanvas.getInstance().IsPointerDown(this.boxX, this.boxUpY, this.boxW >> 1, this.boxH)) {
      if (Param.getInstance().awardSelectPackage != null) {
        Param.getInstance().awardSelectPackage.setFocal(false);
      }
      if (Param.getInstance().awardMustPackage != null) {
        Param.getInstance().awardMustPackage.setFocal(false);
      }
      this.keyLeftEvent();
      StringManager.blnPageSeleted = true;
    } else if (DCanvas.getInstance().IsPointerDown(this.boxX + (this.boxW >> 1), this.boxUpY, this.boxW >> 1, this.boxH)) {
      if (Param.getInstance().awardSelectPackage != null) {
        Param.getInstance().awardSelectPackage.setFocal(false);
      }
      if (Param.getInstance().awardMustPackage != null) {
        Param.getInstance().awardMustPackage.setFocal(false);
      }
      this.keyRightEvent();
      StringManager.blnPageSeleted = true;
    }
    if (Param.getInstance().awardMustPackage != null) {
      if (Param.getInstance().awardMustPackage.getFocal()) {
        Param.getInstance().awardMustPackage.getTouch();
        if (Param.getInstance().awardMustPackage.isDoublePoint()) {
          this.keyNum0Event();
        }
      } else {
        Param.getInstance().awardMustPackage.getTouch();
        if (Param.getInstance().awardMustPackage.getFocal()) {
          if (Param.getInstance().awardSelectPackage != null) {
            Param.getInstance().awardSelectPackage.setFocal(false);
          }
          StringManager.blnPageSeleted = false;
          Param.popupDialogInstance.setShow(true);
        }
      }
    }
    if (Param.getInstance().awardSelectPackage != null) {
      int oldIndex = Param.getInstance().awardSelectPackage.getCellBoxIndex();
      if (Param.getInstance().awardSelectPackage.getFocal()) {
        Param.getInstance().awardSelectPackage.getTouch();
        if (Param.getInstance().awardSelectPackage.isDoublePoint()) {
          this.keyNum0Event();
        }
      } else {
        Param.getInstance().awardSelectPackage.getTouch();
        if (Param.getInstance().awardSelectPackage.getFocal()) {
          if (Param.getInstance().awardMustPackage != null) {
            Param.getInstance().awardMustPackage.setFocal(false);
          }
          StringManager.blnPageSeleted = false;
        }
      }
    }
  }

  public void drawTask(Graphics g) {
    short _y = (short)(Macro.FONTHEIGHT + 27);
    short _pitchonY;
    if (this.shtOneMenuRoll == 0) {
      _pitchonY = _y;
    } else {
      _pitchonY = (short)(_y + 55);
    }
    short _topH = (short)(20 + Macro.FONTHEIGHT * 2);
    short _downH = (short)(this.MENU_HEIGHT - 2 - (Macro.FONTHEIGHT + 3) - (_topH + 3) - (Macro.FONTHEIGHT + 5) - 30);
    short _downY = (short)(_y + 65);
    DCanvas.getInstance().drawTileTextBG(DCanvas.gameG, this.strOneTitlestr);
    DrawBase.drawBox(14, _y, Macro.SCREEN_WIDTH - 24 - 4, _topH, IDefines.MENU_UI_PERSONAL_SHOP_PERSONAL_PACKAGE_BOX_BORDER, true);
    DrawBase.drawBox(14, _downY + this._downYoffset, Macro.SCREEN_WIDTH - 24 - 4, _downH - this._downYoffset, IDefines.MENU_UI_PERSONAL_SHOP_PERSONAL_PACKAGE_BOX_BORDER, true);
    boolean _blnselect = false;
    if (Param.getInstance().vCommonList != null) {
      TaskObject _to = (TaskObject) Param.getInstance().vCommonList.elementAt(0);
      byte _OtherObject;
      if (_to.vSelectObject != null) {
        _blnselect = true;
        g.setColor(common.UiSkin.ink(0));
        g.drawString(STRING_SAY_OPTIONAL, 20, _y + 2, 20);
        this.shtTaskMeedvsoY = (short)(_y + Macro.FONTHEIGHT);
        byte _Selectprop = (byte) _to.vSelectObject.size();
        for (_OtherObject = 0; _OtherObject < _Selectprop; ++_OtherObject) {
          GameUI.getInstance().backSmallRect(g, 20 + _OtherObject * 24, _y + 5 + Macro.FONTHEIGHT, 22, 22);
          short _imgID = ((PackageObject) _to.vSelectObject.get(new Integer(_OtherObject))).shtIcon;
          Image img = GameUI.getInstance().getObjectImg(_imgID);
          if (img != null) {
            base.HdWorld.drawIconFill(g, img, 20 + _OtherObject * 24, _y + 5 + Macro.FONTHEIGHT, 22, 90);
          }
          short _num = ((PackageObject) _to.vSelectObject.get(new Integer(_OtherObject))).shtPOnum;
          if (_num > 1) {
            GameUI.getInstance().drawWhiteNum(g, _num, 20 + _OtherObject * 24, _y + 5 + Macro.FONTHEIGHT + 12);
          }
        }
        _y = (short)(_y + 55);
        this._downYoffset = 0;
      }
      short _num;
      StringBuffer sb;
      byte i;
      short _imgID;
      Image img;
      if (_to.vNSelectObject != null) {
        g.setColor(0);
        sb = new StringBuffer();
        sb.append(STRING_SAY_YOU);
        if (_blnselect) {
          sb.append(STRING_SAY_ALSO);
        }
        sb.append(STRING_SAY_ATTAIN);
        DrawBase.drawBox(14, _y, Macro.SCREEN_WIDTH - 24 - 4, _topH, IDefines.MENU_UI_PERSONAL_SHOP_PERSONAL_PACKAGE_BOX_BORDER, true);
        g.drawString(sb.toString(), 20, _y, 20);
        this.shtTaskMeedvnsoY = (short)(_y + Macro.FONTHEIGHT);
        _OtherObject = (byte) _to.vNSelectObject.size();
        for (i = 0; i < _OtherObject; ++i) {
          GameUI.getInstance().backSmallRect(g, 20 + i * 24, _y + 5 + Macro.FONTHEIGHT, 22, 22);
          _imgID = ((PackageObject) _to.vNSelectObject.get(new Integer(i))).shtIcon;
          img = GameUI.getInstance().getObjectImg(_imgID);
          if (img != null) {
            DrawBase.drawImage(img, 20 + i * 24 + 3, _y + 5 + Macro.FONTHEIGHT + 3, 20);
          }
          _num = ((PackageObject) _to.vNSelectObject.get(new Integer(i))).shtPOnum;
          if (_num > 1) {
            GameUI.getInstance().drawWhiteNum(g, _num, 20 + i * 24, _y + 5 + Macro.FONTHEIGHT + 12);
          }
        }
        this._downYoffset = 60;
      }
      if (_to.vOtherObject != null) {
        g.setColor(0);
        sb = new StringBuffer();
        sb.append(STRING_SAY_YOU);
        if (_blnselect) {
          sb.append(STRING_SAY_ALSO);
        }
        sb.append(STRING_SAY_ATTAIN);
        DrawBase.drawBox(20, _y, Macro.SCREEN_WIDTH - 24 - 4, _topH, IDefines.MENU_UI_PERSONAL_SHOP_PERSONAL_PACKAGE_BOX_BORDER, true);
        g.drawString(sb.toString(), 12, _y + 8, 20);
        this.shtTaskMeedvooY = (short)(_y + Macro.FONTHEIGHT);
        _OtherObject = (byte) _to.vOtherObject.size();
        for (i = 0; i < _OtherObject; ++i) {
          GameUI.getInstance().backSmallRect(g, 20 + i * 24, _y + 5 + Macro.FONTHEIGHT, 22, 22);
          _imgID = ((PackageObject) _to.vOtherObject.get(new Integer(i))).shtIcon;
          img = GameUI.getInstance().getObjectImg(_imgID);
          if (img != null) {
            DrawBase.drawImage(img, 20 + i * 24 + 3, _y + 5 + Macro.FONTHEIGHT + 3, 20);
          }
          _num = ((PackageObject) _to.vOtherObject.get(new Integer(i))).shtPOnum;
          if (_num > 1) {
            GameUI.getInstance().drawWhiteNum(g, _num, 20 + i * 24, _y + 5 + Macro.FONTHEIGHT + 12);
          }
        }
      }
      if (this.shtOneMenuMove >= 0) {
        LayoutStyle.getInstance().drawChooseFrame(DCanvas.gameG, 20 + this.shtOneMenuMove * 24, _pitchonY + 5 + Macro.FONTHEIGHT, 22, 22);
      }
      this.drawWordMove_Y(g, this.strOneDescribeChar, (short)(_downY + 5 + this._downYoffset), (short)(_downH - 10 - this._downYoffset));
    }
  }

  public void drawTaskMessage(Graphics g) {
    // do tuoi tren nen nau rat kho doc -> vang nhat, vien den
    int fontcolour = 0xFFD866;
    DCanvas.getInstance().drawTileTextBG(g, this.strOneTitlestr);
    DrawBase.drawBox(this.boxX, this.boxUpY, this.boxW, this.boxH, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    DrawBase.drawBox(this.boxX, this.boxDownY, this.boxW, this.boxH - 4, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    int _x = 14;
    int _y = this.boxUpY;
    g.setClip(0, Macro.FONTHEIGHT + 25, Macro.SCREEN_WIDTH, this.bytWordMaxH * Macro.FONTHEIGHT);
    if (this.WordContent != null) {
      this.WordContent.drawWord(g, _x, _y + 2, this.boxH - 8);
    }
    DrawBase.setClip(this.boxX, this.boxDownY, this.boxW, this.boxH - 8);
    int temp = this.socrollBoxY;
    _y = this.socrollBoxY;
    if (Param.getInstance().vInfoContent != null && !Param.getInstance().vInfoContent.isEmpty()) {
      this.shtIOMoveY = (short) _y;
      String tag = "Mục tiêu: ";
      for (byte i = 0; i < Param.getInstance().vInfoContent.size(); ++i) {
        if (_y > Macro.FONTHEIGHT + 16 && _y < Macro.SCREEN_HEIGHT - 17 - 16 && this.shtOneMenuMove == i) {
          LayoutStyle.getInstance().drawSelectBox(12, _y, StringManager.getNewLineW(), Macro.FONTHEIGHT);
        }
        if (i == 0) {
          StringManager.drawMarginateString2(g, 0, fontcolour, tag, _x, _y, 20);
          //g.setColor(16711680);
          // g.drawString(tag, _x, _y, 20);
        }
        ChatContent _cc = (ChatContent) Param.getInstance().vInfoContent.elementAt(i);
        StringManager.drawMarginateString2(g, 16777215, _cc.fontColor, _cc.character, _x + Macro.font.stringWidth(tag), _y, 20);
        // g.setColor(_cc.fontColor);
        //g.drawString(_cc.character, _x + Macro.font.stringWidth(tag), _y, 20);
        _y += Macro.FONTHEIGHT;
      }
    }
    g.setColor(fontcolour);
    if (this.strOneMenuOption != null) {
      for (short i = 0; i < this.strOneMenuOption.length; ++i) {
        if (i == 0) {
          StringManager.drawMarginateString2(g, 0, fontcolour, this.strOneMenuOption[i], 14, _y, 20);
          _y += Macro.FONTHEIGHT + 2;
        } else {
          g.drawString(this.strOneMenuOption[i], 14, _y, 20);
          _y += Macro.FONTHEIGHT + 2;
        }

      }
    }
    if (Param.getInstance().awardMustPackage != null && this._temp1 != null) {
      this.mustBoxY = _y;
      if (Param.getInstance().awardMustPackage.packageY != _y) {
        Param.getInstance().awardMustPackage.packageY = _y;
        if (Param.getInstance().awardMustPackage.getFocal()) {
          Param.getInstance().awardMustPackage.setPopupDialog();
        }
      }
      Param.getInstance().awardMustPackage.draw(this._temp1);
      _y += this.packageH;
    }
    if (Param.getInstance().awardSelectPackage != null && this._temp0 != null) {
      StringManager.drawMarginateString2(g, 0, fontcolour, this.strSelect, _x, _y, 20);
      _y += Macro.FONTHEIGHT;
      this.selectBoxY = _y;
      if (Param.getInstance().awardSelectPackage.packageY != _y) {
        Param.getInstance().awardSelectPackage.packageY = _y;
        if (Param.getInstance().awardSelectPackage.getFocal()) {
          Param.getInstance().awardSelectPackage.setPopupDialog();
        }
      }
      Param.getInstance().awardSelectPackage.draw(this._temp0);
      _y += this.packageH;
    }
    this.comperH = _y - this.socrollBoxY;
    if (this.comperH != 0 && this.packageH != 0) {
      DCanvas.getInstance().setOptionSpoolr(g, Macro.SCREEN_WIDTH - 18, this.boxDownY, this.boxDownY + this.boxH - 8, 1, this.comperH / this.packageH + 1 - this.boxH / this.packageH + 1, (this.boxDownY - this.socrollBoxY) / this.packageH, false);
    }
    DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    if (Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal() || Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
      if (DCanvas.getInstance().blnIsTouch) {
        DrawBase.drawString(this.strTouchLook, (Macro.SCREEN_WIDTH >> 1) - (Macro.font.stringWidth(this.strLook) >> 1), Macro.SCREEN_HEIGHT - 30, 49407, 20);
      } else {
        DrawBase.drawString(this.strLook, (Macro.SCREEN_WIDTH >> 1) - (Macro.font.stringWidth(this.strLook) >> 1), Macro.SCREEN_HEIGHT - 30, 49407, 20);
      }
    }
    DCanvas.getInstance().clearScreen();
  }

  public void setTwoRect(String _str, int _color, short _move, byte _type, int _key) {
    this.twodialog = new TwoDialogUI();
    this.twodialog.setTwoRect(_str, _color, _move, this.bytMenuState, _type, _key);
    this.setButton(1, 0, 2);
  }

  public void setDialogOption(String _str) {
    this.twodialog = new TwoDialogUI();
    this.twodialog.initDialogOptions(_str);
    this.setButton(1, 0, 2);
  }

  public void setTwoKeyRect(String _str, short _icon, int _color) {
    this.twodialog = new TwoDialogUI();
    this.twodialog.initSettingKey(_str, _icon, _color, this.bytMenuState);
    this.setButton(1, 0, 2);
  }

  public void setPackageDataRect(String _str, short _icon, int _color) {
    this.twodialog = new TwoDialogUI();
    this.twodialog.initPackageSettingKey(_str, _icon, _color, this.bytMenuState);
    this.setButton(1, 0, 2);
  }

  public void setTwoNumber(String _str, int _max, int _key, byte _move) {
    this.twodialog = new TwoDialogUI();
    this.twodialog.setTwoNumber(_str, _max, this.bytMenuState, _key, _move);
    this.setButton(1, 0, 2);
  }

  private void setPointOut(String _str) {
    this.CanPress = true;
    this.twodialog = new TwoDialogUI();
    this.twodialog.setTwoRect(_str, -1, (short) 0, this.bytMenuState, (byte) 1, -1);
  }

  public void clearTwoRect() {
    this.twodialog = null;
    this.CanPress = false;
    Param.getInstance().bytPopRectStep = 0;
    switch (this.bytMenuState) {
    case - 72 : case - 35 : this.setInfoContent(Param.getInstance().hShopPackage, this.personalShopSellPackage.getCellBoxIndex());
      break;
    case - 70 : case 36:
    case 37:
    case 38:
      this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      break;
    case - 48 : if (this.vTempVessel != null) {
        this.setButton(1, 4, 2);
      } else {
        this.setButton(1, 100, 2);
      }
    case - 43 : case 64:
      break;
    case - 39 : Hashtable buyTable = null;
      PackageObject lookPo = null;
      byte index;
      switch (Macro.NPC_STEP_SELECT) {
      case 2:
        int buyIndex = Param.getInstance().npcShopBarTabStyle.getTabCurrentIndex();
        buyTable = (Hashtable) Param.getInstance().hNpcBarPackTable.get(new Integer(buyIndex));
        index = Param.getInstance().npcShopBarPackage.getCellBoxIndex();
        this.setInfoContent(buyTable, index);
        return;
      case 3:
        String Name = Param.getInstance().npcShopOursTabArray[getInstance().tabStyleInstance.getTabCurrentIndex()];
        buyTable = (Hashtable) Param.getInstance().hNpcOursPackTable.get(Name);
        index = Param.getInstance().personalPackage.getCellBoxIndex();
        this.setInfoContent(buyTable, index);
        return;
      default:
        return;
      }
    case - 31 : this.setButton(1, 4, 2);
      break;
    case - 11 : this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      break;
    case 10:
      this.setEquip();
      break;
    case 31:
      this.setButton(1, 100, 100);
      break;
    case 35:
    case 42:
      this.setButton(1, 4, 2);
      break;
    case 39:
      this.setPetList();
      break;
    case 58:
      this.setPetPack();
      break;
    case 61:
      if (this.bytTitleMove == 0) {
        this.setButton(1, 4, 2);
      }
      break;
    case 63:
      if (this.bytTitleMove == 0) {
        if (Param.getInstance().vTaskList != null) {
          this.setButton(1, 4, 2);
        } else {
          this.setButton(1, 100, 2);
        }
      }
      break;
    default:
      if (Param.getInstance().vCommonList != null) {
        this.setButton(1, 4, 2);
      } else if (Param.getInstance().vMenuMemory != null) {
        this.setButton(1, 0, 2);
      } else {
        this.setButton(1, 100, 2);
      }
    }
  }

  /** thoi diem mo hoi thoai NPC (cho danh sach lua chon tu may chu) */
  private long npcTalkAt;

  /**
   * Dang cho may chu gui danh sach lua chon cua NPC: chua ve the hoi thoai (toi da 1,5 giay)
   * de the hien ra mot lan kem menu, khong hien the trong roi moi them menu.
   */
  public boolean waitingNpcMenu() {
    return UiSkin.enabled() && this.bytMenuState == 1 && DCanvas.getInstance().blnIsShowNetLoad
        && (this.strOneMenuOption == null || !Param.getInstance().blnIsOk)
        && System.currentTimeMillis() - this.npcTalkAt < 1500;
  }

  public void setNpcTalk(String _title, String _str) {
    this.npcTalkAt = System.currentTimeMillis();
    this.setState((byte) 1, _title);
    if (Param.getInstance().oSelectNpc != null) {
      Macro.NPC_HEIGHT = Param.getInstance().oSelectNpc.shtImgHeight;
      Macro.NPC_WEIGHT = Param.getInstance().oSelectNpc.shtImgWidth;
      Macro.npcOneX = (short)(24 + (Macro.NPC_WEIGHT >> 1));
      Macro.npcOneY = (short)(40 + Macro.NPC_HEIGHT + 20);
    }
    Param.getInstance().blnNpcOptionWork = true;
    Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
    Macro.npcRectX = (short)(Macro.npcOneX + 12 + (Macro.NPC_WEIGHT >> 1));
    Macro.npcRectY = 52;
    Macro.npcRectW = Macro.SCREEN_WIDTH - Macro.npcRectX - 12 - 6;
    Macro.npcRectH = Macro.FONTHEIGHT * 4;
    int wrap = Macro.npcRectW - 6;
    if (UiSkin.enabled()) {
      Macro.npcRectH = Macro.FONTHEIGHT * 4 + 16;   // chua le trong bong bong kieu moi
      wrap = Macro.npcRectW - 22;
    }
    if (_str == null) {
      this.strOneDescribeChar = null;
    } else {
      this.strOneDescribeChar = StringManager.wenZi(StringManager.displaceNpcTalk(_str), wrap);
    }
    this.setButton(1, 100, 2);
    this.clearMove();
    Param.getInstance().npcShopBarTabArray = null;
    Param.getInstance().npcShopBarPackage = null;
    Param.getInstance().IndexNpcShopBarTabStyle = 0;
    Param.getInstance().npcShopBarPackage = null;
  }

  public void setNpcOption() {
    Param.getInstance().bytNpcDataType = 0;
    byte _size = (byte) Param.getInstance().vMenuMemory.size();
    MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(_size - 1);
    if (_size - 1 != 0) {
      this.strOneDescribeChar = StringManager.wenZi(StringManager.displaceNpcTalk(_mo.strInfo), Macro.npcRectW - 6 - 2);
      Param.popupDialogInstance.setPopupDialog(StringManager.displaceNpcTalk(_mo.strInfo), (Macro.SCREEN_WIDTH >> 2) - 12, 40, (Macro.SCREEN_WIDTH >> 2) - 12, Macro.NPC_HEIGHT);
    }
    if (_mo.shtIcon != null && _mo.shtIcon[0] != 0) {
      for (byte i = 0; i < _mo.shtIcon.length; ++i) {
        GameUI.getInstance().addObjectImg(_mo.shtIcon[i], "prop");
      }
    }
    this.shtOneMenuMove = _mo.bytMove;
    this.shtOneMenuRoll = _mo.bytRoll;
    if (_mo.strOption != null) {
      this.setNpcOption(_mo.strOption, _mo.strBakInfo, (byte) 0);
    } else {
      this.shtMenuMoveLength = 0;
      this.strOneMenuOption = null;
      this.setButton(1, 100, 2);
    }
    this.setWordMove();
  }

  public void setNpcOption(String[] _option, String bakInfo, byte _move) {
    this.initWordRoll(_option[_move], (short)(Macro.SCREEN_WIDTH - 38));
    this.strOneMenuOption = _option;
    this.strBakInfo = bakInfo;
    this.shtMenuMoveLength = (short) _option.length;
    this.setNpcDialog();
    this.setChoiceMove(_option.length, this.getOneMove(), this.bytPackMaxH);
    this.setButton(1, 0, 2);
  }

  public void setChatIndex(byte _channel) {
    byte _temp;
    switch (_channel) {
    case 0:
      Param.getInstance().getClass();
      _temp = 6;
      break;
    case 1:
      Param.getInstance().getClass();
      _temp = 1;
      break;
    case 2:
      Param.getInstance().getClass();
      _temp = 3;
      break;
    case 3:
      Param.getInstance().getClass();
      _temp = 5;
      break;
    case 4:
      Param.getInstance().getClass();
      _temp = 4;
      break;
    case 5:
      Param.getInstance().getClass();
      _temp = 7;
      break;
    case 6:
    case 7:
    case 8:
    case 9:
    case 11:
    case 13:
    case 14:
    case 15:
    case 16:
    case 17:
    case 18:
    case 19:
    default:
      _temp = 0;
      break;
    case 10:
      Param.getInstance().getClass();
      _temp = 2;
      break;
    case 12:
      Param.getInstance().getClass();
      _temp = 7;
      break;
    case 20:
      Param.getInstance().getClass();
      _temp = 8;
    }
    byte _temp0 = 0;
    byte var10000 = Param.getInstance().bytChatNoteType;
    Param.getInstance().getClass();
    if (var10000 == 0) {
      if (Param.getInstance().vChatNote != null) {
        _temp0 = (byte) Param.getInstance().vChatNote.size();
      }
    } else {
      var10000 = Param.getInstance().bytChatNoteType;
      Param.getInstance().getClass();
      if (var10000 == 6) {
        if (Param.getInstance().vChatSingleNote != null) {
          _temp0 = (byte) Param.getInstance().vChatSingleNote.size();
        }
      } else {
        var10000 = Param.getInstance().bytChatNoteType;
        Param.getInstance().getClass();
        if (var10000 == 2) {
          if (Param.getInstance().vChatRaceNote != null) {
            _temp0 = (byte) Param.getInstance().vChatRaceNote.size();
          }
        } else {
          var10000 = Param.getInstance().bytChatNoteType;
          Param.getInstance().getClass();
          if (var10000 == 5) {
            if (Param.getInstance().vChatTeamNote != null) {
              _temp0 = (byte) Param.getInstance().vChatTeamNote.size();
            }
          } else {
            var10000 = Param.getInstance().bytChatNoteType;
            Param.getInstance().getClass();
            if (var10000 == 4) {
              if (Param.getInstance().vChatConsortianNote != null) {
                _temp0 = (byte) Param.getInstance().vChatConsortianNote.size();
              }
            } else {
              var10000 = Param.getInstance().bytChatNoteType;
              Param.getInstance().getClass();
              if (var10000 == 1) {
                if (Param.getInstance().vChatNote != null) {
                  _temp0 = (byte) Param.getInstance().vChatNote.size();
                }
              } else {
                var10000 = Param.getInstance().bytChatNoteType;
                Param.getInstance().getClass();
                if (var10000 == 3) {
                  if (Param.getInstance().vChatMapNote != null) {
                    _temp0 = (byte) Param.getInstance().vChatMapNote.size();
                  }
                } else {
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 8) {
                    if (Param.getInstance().vChatFightNote != null) {
                      _temp0 = (byte) Param.getInstance().vChatFightNote.size();
                    }
                  } else {
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 7 && Param.getInstance().vSystemNote != null) {
                      _temp0 = (byte) Param.getInstance().vSystemNote.size();
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
    if (_temp == Param.getInstance().bytChatNoteType) {
      if (_temp0 >= 20) {
        if (this.shtOneMenuMove > 0) {--this.shtOneMenuMove;
        } else if (this.shtOneMenuRoll > 0) {--this.shtOneMenuRoll;
        } else {
          this.shtWordMoveY = 0;
        }
      } else if (this.shtOneMenuMove < 0) {
        this.shtOneMenuMove = 0;
      }
    }
  }

  private void drawChat(Graphics g, Vector _vector, int y) {
    short chatWidth = 0;
    int clipY = 6 + this.tabStyleInstance.GettabBottomY;
    int clipW = Macro.SCREEN_WIDTH - 24;
    int clipH = Macro.SCREEN_HEIGHT - clipY - 31;
    this.bytChatShowMax = (byte) _vector.size();
    byte _chatnum;
    if (this.bytChatShowMax > this.bytWordMaxH) {
      _chatnum = this.bytWordMaxH;
    } else {
      _chatnum = this.bytChatShowMax;
    }
    int _y = y;
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    if (this.shtOneMenuMove != -1) {
      LayoutStyle.getInstance().drawSelectBox(12, y + this.shtOneMenuMove * Macro.FONTHEIGHT, StringManager.getNewLineW() - this.scroll_OFF, Macro.FONTHEIGHT);
    }
    label80: {
      DrawBase.setClip(12, clipY, clipW - this.scroll_OFF, clipH);
      byte var10000 = Param.getInstance().bytChatNoteType;
      Param.getInstance().getClass();
      byte i;
      int _x;
      if (var10000 != 7) {
        var10000 = Param.getInstance().bytChatNoteType;
        Param.getInstance().getClass();
        if (var10000 != 8) {
          i = 0;
          while (true) {
            if (i >= _chatnum) {
              break label80;
            }
            Vector _ChatVector = (Vector) _vector.elementAt(i + this.shtOneMenuRoll);
            _x = 12;
            int temp_y = _y + i * Macro.FONTHEIGHT;
            for (byte j = 0; j < _ChatVector.size(); ++j) {
              ChatContent _cc = (ChatContent) _ChatVector.elementAt(j);
              if (_cc.type == 2) {
                if (this.shtOneMenuMove == i) {
                  chatWidth = (short)(chatWidth + 14);
                  int var10004 = _x + this.shtWordMoveY + 7;
                  Param.getInstance().sprface.drawAnimationFrame(g, _cc.imageID, 0, var10004, temp_y + 7);
                } else {
                  Param.getInstance().sprface.drawAnimationFrame(g, _cc.imageID, 0, _x + 7, temp_y + 7);
                }
                _x += 14;
              } else if (_cc.type == 1) {
                g.setColor(_cc.fontColor);
                if (this.shtOneMenuMove == i) {
                  DrawBase.drawString(_cc.character, _x + this.shtWordMoveY, temp_y, _cc.fontColor, 20);
                  chatWidth = (short)(chatWidth + Macro.font.stringWidth(_cc.character));
                } else {
                  DrawBase.drawString(_cc.character, _x, temp_y, _cc.fontColor, 20);
                }
                _x += Macro.font.stringWidth(_cc.character);
              }
            }++i;
          }
        }
      }
      for (i = 0; i < _chatnum; ++i) {
        String _info = (String) _vector.elementAt(i + this.shtOneMenuRoll);
        _x = 12;
        if (this.shtOneMenuMove == i) {
          _x = this.shtWordMoveY + 12;
          chatWidth = (short) Macro.font.stringWidth(_info);
        }
        DrawBase.drawString(_info, _x, _y + i * Macro.FONTHEIGHT, 16711680, 20);
      }
    }
    if (chatWidth > StringManager.getNewLineW()) {
      this.shtWordMoveY = (short)(this.shtWordMoveY - GameUI.getInstance().bytMsgSpeed);
      if ( - this.shtWordMoveY > chatWidth) {
        this.shtWordMoveY = (short)(Macro.SCREEN_WIDTH - 12);
      }
    }
    DCanvas.getInstance().clearScreen();
  }

  public short getOneMove() {
    return (short)(this.shtOneMenuMove + this.shtOneMenuRoll);
  }

  public byte getTeamPlayerMove(byte subTeamId) {
    byte playeridSearchCount = 0;
    byte playerIndex = 0;
    boolean isfind = false;
    for (Enumeration enumPlayer = Param.getInstance().vTeam.elements(); enumPlayer.hasMoreElements(); ++playerIndex) {
      TeamObject tmpObj = (TeamObject) enumPlayer.nextElement();
      if (tmpObj.bytTeamId == subTeamId + 1) {++playeridSearchCount;
      }
      if (playeridSearchCount == this.getOneMove() + 1) {
        isfind = true;
        break;
      }
    }
    return isfind ? playerIndex: -1;
  }

  public byte getMasterPlayerMove(byte subMaster) {
    byte playeridSearchCount = 0;
    byte playerIndex = 0;
    boolean isfind = false;
    for (Enumeration enumPlayer = this.vTempVessel.elements(); enumPlayer.hasMoreElements(); ++playerIndex) {
      TeamObject tmpObj = (TeamObject) enumPlayer.nextElement();
      if (tmpObj.bytRelation == subMaster + 1) {++playeridSearchCount;
      }
      if (playeridSearchCount == this.getOneMove() + 1) {
        isfind = true;
        break;
      }
    }
    return isfind ? playerIndex: -1;
  }

  public byte getPropRectMove() {
    return (byte)(this.bytPropMove + this.getOneMove() * Macro.PROPRECT_WIDTH);
  }

  public void logic(int _time) {
    if (this.blnIsThis) {
      if (this.intTimer > 0) {
        this.intTimer -= _time;
      }
      GameUI.getInstance().logicMoney();
      if (FullInfo.getInstance() != null) {
        FullInfo.getInstance().logic(_time);
      } else if (!this.CanPress && this.twodialog != null) {
        this.twodialog.logicTwoRect();
      } else if (SeeDetail.getInstance() != null) {
        SeeDetail.getInstance().logic(_time);
      } else {
        if (Pet.getInstance() != null) {
          Pet.getInstance().logicPetFlash();
        }
        if (Param.getInstance().oSelectNpc != null) {
          if (!Param.getInstance().blnNpcOptionWork) {
            if (Param.getInstance().intNpcOptionCounter > 0) {
              Param var10000 = Param.getInstance();
              var10000.intNpcOptionCounter -= _time;
            } else {
              Param.getInstance().blnNpcOptionWork = true;
              this.setButton(1, 0, 2);
            }
          } else if (this.blnWordRollType && Param.getInstance().intNpcOptionCounter <= 0) {
            this.logicWordRoll();
          }
        }
        if (this.blnOpenMake) {
          this.logicMake(_time);
          return;
        }
        if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
          if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
            if (DCanvas.getInstance().IsKeyRelease(131072)) {
              DCanvas.getInstance().buttonRightFlash = 0;
              this.keyRightSoftEvent();
            } else if (DCanvas.getInstance().isKeyDown(131072)) {
              DCanvas.getInstance().buttonRightFlash = 1;
            } else if (DCanvas.getInstance().isKeyDown(4096)) {
              if (this.bytTwoMenuState == 0) {
                this.keyUpEvent();
              } else if (this.bytMenuState == -127 && this.bytTwoMenuState == 3) {
                this.setTaskHortation((byte) 1);
              }
            } else if (DCanvas.getInstance().isKeyDown(8192)) {
              if (this.bytTwoMenuState == 0) {
                this.keyDwonEvent();
              } else if (this.bytMenuState == -127 && this.bytTwoMenuState == 3) {
                this.setTaskHortation((byte) 2);
              }
            } else if (DCanvas.getInstance().isKeyDown(16384)) {
              if (this.bytTwoMenuState == 0) {
                this.keyLeftEvent();
              } else if (this.bytMenuState == -127 && this.bytTwoMenuState == 3) {
                this.setTaskHortation((byte) 3);
              }
            } else if (DCanvas.getInstance().isKeyDown(32768)) {
              if (this.bytTwoMenuState == 0) {
                this.keyRightEvent();
              } else if (this.bytMenuState == -127 && this.bytTwoMenuState == 3) {
                this.setTaskHortation((byte) 4);
              }
            } else if (DCanvas.getInstance().IsKeyHold(4)) {
              if (this.bytTwoMenuState == 0) {
                this.keyNum2Event();
              }
            } else if (DCanvas.getInstance().IsKeyHold(256)) {
              if (this.bytTwoMenuState == 0) {
                this.keyNum8Event();
              }
            } else if (DCanvas.getInstance().isKeyDown(32)) {
              if (this.bytTwoMenuState == 0) {
                this.keyNum5Event();
              }
            } else if (DCanvas.getInstance().isKeyDown(2)) {
              if (this.bytTwoMenuState == 0) {
                this.keyNum1Event();
              }
            } else if (DCanvas.getInstance().isKeyDown(8)) {
              if (this.bytTwoMenuState == 0) {
                this.keyNum3Event();
              }
            } else if (DCanvas.getInstance().isKeyDown(1)) {
              this.keyNum0Event();
            } else {
              this.keyNoneEvent();
            }
          } else {
            DCanvas.getInstance().buttonLeftFlash = 1;
          }
        } else {
          DCanvas.getInstance().buttonLeftFlash = 0;
          this.keyLeftSoftEvent();
        }
        if (DCanvas.getInstance().blnIsTouch && this.bytTwoMenuState == 0 && UiSkin.enabled()) {
          // keo len/xuong de cuon moi danh sach (thay mui ten), vuot ngang de doi tab
          int st = DCanvas.dragSteps(Macro.FONTHEIGHT + 4);
          if ((this.bytMenuState == -51 || this.bytMenuState == 34) && (this.shtMenuMoveLength <= this.bytWordMaxH || this.bytMenuState == -51)) st = 0;   // xep hang: cuon muot rieng (drawRankSmooth)   // ca danh sach da hien du: keo khong nhay dong chon
          for (; st > 0; st--) this.keyDwonEvent();
          for (; st < 0; st++) this.keyUpEvent();
          int sw = DCanvas.takeSwipe();
          if (sw != 0 && this.tabStyleInstance != null && this.tabStyleInstance.tabLayoutGlobl != null) {
            int[] pt = this.tabStyleInstance.neighborTabPoint(sw);
            if (pt != null) {
              DCanvas c = DCanvas.getInstance();
              c.CurPressedX = pt[0];
              c.CurPressedY = pt[1];
              c.blsTouchEvent = true;
              this.pointerOption();
            }
          }
        }
        boolean pressNow = DCanvas.getInstance().blnPointerPressed;
        if (DCanvas.getInstance().blnIsTouch && UiSkin.enabled()) {
          // cham chi tinh khi nhac tay ma khong keo: keo de cuon khong mo nham muc duoi ngon tay
          DCanvas c = DCanvas.getInstance();
          if (c.CurPressedX >= 0) {
            this.pendX = c.CurPressedX;
            this.pendY = c.CurPressedY;
            this.pendOn = true;
            c.CurPressedX = -1;
            c.CurPressedY = -1;
            pressNow = false;
          }
          if (this.pendOn) {
            if (DCanvas.isDragging()) {
              this.pendOn = false;
            } else if (!DCanvas.isDown()) {
              c.CurPressedX = this.pendX;
              c.CurPressedY = this.pendY;
              c.blsTouchEvent = true;
              this.pendOn = false;
              pressNow = true;
            }
          }
        }
        if (DCanvas.getInstance().blnIsTouch && pressNow) {
          if (DCanvas.getInstance().PointerDwonSoftKey_Left()) {
            if (this.bytButtonType[1] != 100) {
              if (FullInfo.getInstance() != null) {
                FullInfo.getInstance().keyLeftSoft();
              } else {
                this.keyLeftSoftEvent();
              }
            }
          } else if (DCanvas.getInstance().PointerDwonSoftKey_Right()) {
            if (this.bytButtonType[2] != 100) {
              if (FullInfo.getInstance() != null) {
                FullInfo.getInstance().keyRightSoft();
              } else {
                this.keyRightSoftEvent();
              }
            }
          } else if (DCanvas.getInstance().isPointerDownInSide(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT)) {
            this.pointerOption();
          }
        }
        if (Param.getInstance().playerColne != null) {
          Param.getInstance().playerColne.checkAction(0);
          Param.getInstance().playerColne.update();
        }
        this.update(_time);
      }
    }
  }

  private void update(int _time) {
    switch (this.bytMenuState) {
    case - 81 : this.SetShortcutKey();
      break;
    case - 50 : if (Param.getInstance().PARTNER_relation > 0 && Param.getInstance().partner != null) {
        Param.getInstance().partner.checkAction(0);
        Param.getInstance().partner.update();
      }
      break;
    case 10:
    case 11:
      if (this.inlay != null) {
        this.inlay[1].update();
        this.inlay[2].update();
      }
      break;
    case 60:
      if (this.triangle != null) {
        this.triangle[0].update();
        this.triangle[1].update();
      }
    }
  }

  private void keyNum0Event() {
    switch (this.bytMenuState) {
    case - 127 : int _intcolor = 0;
      String _strinfo = "";
      String _strRectPropName = "";
      int indexTemp0 = 0;
      int indexTemp1 = 0;
      if (Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal()) {
        indexTemp1 = Param.getInstance().awardMustPackage.getCellBoxIndex();
      }
      if (Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
        indexTemp0 = Param.getInstance().awardSelectPackage.getCellBoxIndex();
      }
      byte _type = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).bytType;
      switch (_type) {
      case 0:
      case 1:
        if (this._temp0 != null && Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
          _strinfo = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strInfo;
          _intcolor = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).intColor;
          _strRectPropName = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strName;
        } else if (this._temp1 != null && Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal()) {
          _strinfo = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strInfo;
          _intcolor = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).intColor;
          _strRectPropName = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strName;
        }
        break;
      case 2:
        if (this._temp0 != null && Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
          _strinfo = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strInfo;
          _intcolor = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).intColor;
          _strRectPropName = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strName;
        } else if (this._temp1 != null && Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal()) {
          _strinfo = ((PackageObject) this._temp1.get(new Integer(indexTemp0))).strInfo;
          _intcolor = ((PackageObject) this._temp1.get(new Integer(indexTemp0))).intColor;
          _strRectPropName = ((PackageObject) this._temp1.get(new Integer(indexTemp0))).strName;
        }
      }
      if (Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal()) {
        if (_strinfo.equals("")) {
          GameUI.getInstance().getEquioAttribute(this._temp1, Param.getInstance().awardMustPackage.getCellBoxIndex());
          new FullInfo(_strRectPropName, _intcolor, (byte) - 127);
          FullInfo.getInstance().setFullRectMenu_Vector();
        } else {
          new FullInfo(_strRectPropName, _intcolor, (byte) - 127);
          FullInfo.getInstance().setFullRectMenu(_strinfo);
        }
      }
      if (Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
        if (_strinfo.equals("")) {
          GameUI.getInstance().getEquioAttribute(this._temp0, Param.getInstance().awardSelectPackage.getCellBoxIndex());
          new FullInfo(_strRectPropName, _intcolor, (byte) - 127);
          FullInfo.getInstance().setFullRectMenu_Vector();
        } else {
          new FullInfo(_strRectPropName, _intcolor, (byte) - 127);
          FullInfo.getInstance().setFullRectMenu(_strinfo);
        }
      }
    default:
    }
  }

  private void setUpDown(byte _type) {
    if (this.bytTwoMenuState != 2) {
      short _maxLength;
      if (this.bytMenuState == 60) {
        _maxLength = (byte)(Param.getInstance().shtSettingData.length - 1);
      } else {
        if (this.bytMenuState == 35) {
          _maxLength = Param.bytChatSubTeamNumCount[this.bytChatTeam];
        } else if (this.bytMenuState == -48) {
          _maxLength = Param.bytChatSubMasterNumCount[this.intRelation];
        } else {
          _maxLength = this.shtMenuMoveLength;
        }
        if (_maxLength == 0) {
          return;
        }
      }
      if (_type == 2) {
        if (this.shtOneMenuMove < (this.bytWordMaxH < _maxLength ? this.bytWordMaxH - 1 : _maxLength - 1)) {++this.shtOneMenuMove;
        } else {
          this.shtOneMenuMove = (short)(this.bytWordMaxH - 1); ++this.shtOneMenuRoll;
          if (this.shtOneMenuRoll >= _maxLength - this.bytWordMaxH + 1) {
            this.shtOneMenuRoll = 0;
            this.shtOneMenuMove = 0;
          }
        }
      } else if (this.shtOneMenuMove <= 0) {
        this.shtOneMenuMove = 0; --this.shtOneMenuRoll;
        if (this.shtOneMenuRoll < 0) {
          this.shtOneMenuRoll = (short)(this.bytWordMaxH < _maxLength ? _maxLength - this.bytWordMaxH: 0);
          this.shtOneMenuMove = this.bytMenuState == 42 ? -1 : (short)(this.bytWordMaxH < _maxLength ? this.bytWordMaxH - 1 : _maxLength - 1);
        }
      } else {--this.shtOneMenuMove;
      }
      this.shtWordMoveY = 0;
    }
  }

  public void setBackOff() {
    Param.popupDialogInstance.setShow(false);
    Param.getInstance().vMenuMemory.removeElementAt(Param.getInstance().vMenuMemory.size() - 1);
    byte _num = (byte) Param.getInstance().vMenuMemory.size();
    byte _type = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(_num - 1)).bytType;
    switch (_type) {
    case 10:
      Param.getInstance().hImgObject = null;
      Param.getInstance().hPackage = null;
      this.setNpcTalk(Param.getInstance().oSelectNpc.getNpcName(), Param.getInstance().oSelectNpc.strTALK);
      this.setNpcOption();
      break;
    case 11:
      Param.getInstance().hImgObject = null;
      Param.getInstance().hPackage = null;
      this.setState((byte) 1, Param.getInstance().oSelectNpc.getNpcName());
      this.setNpcOption();
      break;
    case 13:
      Param.getInstance().hImgObject = null;
      if (Param.getInstance().hPackage != null) {
        Enumeration e = Param.getInstance().hPackage.elements();
        while (e.hasMoreElements()) {
          GameUI.getInstance().addObjectImg(((PackageObject) e.nextElement()).shtIcon, "prop");
        }
      }
      this.clearMove();
      this.setState((byte) - 39, Param.getInstance().strTempTitlestr);
      break;
    case 31:
      Param.getInstance().hImgObject = null;
      Param.getInstance().hPackage = null;
      this.setNpcOption();
    }
  }

  public void setEquip() {
    if (this.bytMoveType == 0) {
      this.setInfoContent(Param.getInstance().hPackageEquip, this.bytRoleMove);
    }
    if (this.bytMoveType == 1) {
      this.setInfoContent(Param.getInstance().hPackage, this.getPropRectMove());
    }
  }

  public void setEquipImage(Hashtable _has) {
    this.setWordMove();
    if (_has != null) {
      Enumeration e = _has.elements();
      while (e.hasMoreElements()) {
        PackageObject _po = (PackageObject) e.nextElement();
        //DebugFrame.getInstance().logIn("->>_po.shtIcon=" + _po.shtIcon);
        GameUI.getInstance().addObjectImg(_po.shtIcon, "prop");
      }
    }
  }

  private void setRoleSee(int _key) {
    switch (_key) {
    case 1:
      if (this.bytRoleMove == 8) {
        return;
      }
      this.bytRoleMove = (byte)(this.bytRoleMove - 4);
      if (this.bytRoleMove < 0) {
        this.bytRoleMove = (byte)(this.bytRoleMove + 8);
      }
      break;
    case 2:
      if (this.bytRoleMove == 8) {
        return;
      }
      this.bytRoleMove = (byte)(this.bytRoleMove + 4);
      if (this.bytRoleMove > 7) {
        this.bytRoleMove = (byte)(this.bytRoleMove - 8);
      }
      break;
    case 3:
      if (this.bytRoleMove == 8 || this.bytTwoMenuState != 0) {
        return;
      }--this.bytRoleMove;
      if (this.bytMenuState == -5) {
        if (this.bytRoleMove < 0) {
          this.bytRoleMove = 7;
        }
      } else if (this.bytRoleMove < 0 || this.bytRoleMove == 3) {
        this.bytRoleMove = 8;
        if (this.bytMenuState == -7) {
          this.setRoleAttribute(0);
        } else {
          this.setRoleAttribute(4);
        }
        return;
      }
      break;
    case 4:
      if (this.bytTwoMenuState != 0) {
        return;
      }
      if (this.bytRoleMove == 8) {
        this.bytRoleMove = 0;
      } else {++this.bytRoleMove;
        if (this.bytRoleMove > 7) {
          this.bytRoleMove = 0;
        }
      }
    }
    if (this.bytMenuState != -7 && this.bytMenuState != -5) {
      this.setInfoContent(Param.getInstance().hPackage, this.bytRoleMove);
    } else {
      this.setInfoContent(Param.getInstance().hPackageEquip, this.bytRoleMove);
    }
  }

  public void setInfoContent(Hashtable _h, int _place) {
    Param.getInstance().blnColorInfo = false;
    if (GameUI.getInstance().vsColorInfo != null) {
      GameUI.getInstance().vsColorInfo = null;
    }
    this.intShopMoney = 0;
    this.strOneDescribeChar = null;
    this.strRectPropName = "";
    this.strRectPropKey = "";
    if (_h != null) {
      if (_h.containsKey(new Integer(_place))) {
        PackageObject _po = (PackageObject) _h.get(new Integer(_place));
        if (_po.shtStaminaMax == 0) {
          this.intColor = _po.intColor;
        } else {
          this.intColor = _po.shtStamina == 0 ? Macro.INT_PROP_COLOR[0] : _po.intColor;
        }
        StringBuffer _sb = new StringBuffer();
        _sb.append(_po.strName);
        if (_po.bytAggrandizementLv > 0) {
          _sb.append(" +");
          _sb.append(_po.bytAggrandizementLv);
        }
        this.strRectPropName = _sb.toString();
        this.strRectPropKey = GameUI.getInstance().getStringShortcutKey(_po.bytKey, true);
        if (this.bytMenuState != 10) {
          String _info = _po.strInfo;
          if (_info.equals("")) {
            this.strOneDescribeChar = null;
            GameUI.getInstance().getEquioAttribute(_h, _place);
          } else {
            this.strOneDescribeChar = StringManager.wenZi(StringManager.displaceNpcTalk(_info), Macro.SCREEN_WIDTH - 2 * LayoutStyle.getInstance().earheight - 12);
          }
        }
        if (this.bytMenuState == -35) {
          this.strRectPropKey = "";
          this.intShopMoney = _po.intPaiMaiPrice;
          this.setButton(1, 4, 2);
        } else if (this.bytMenuState == -72) {
          this.strRectPropKey = "";
          this.intShopMoney = _po.intPaiMaiPrice;
          switch (this.personalShopState) {
          case 0:
            if (Param.getInstance().hShopPackage != null) {
              if (Param.getInstance().hShopPackage.containsKey(new Integer(this.personalShopSellPackage.getCellBoxIndex()))) {
                this.setButton(1, 4, 2);
              } else {
                this.setButton(1, 100, 2);
              }
            }
          case 1:
          default:
            break;
          case 2:
            if (Param.getInstance().hPackage != null) {
              if (Param.getInstance().hPackage.containsKey(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))) {
                this.setButton(1, 4, 2);
              } else {
                this.setButton(1, 100, 2);
              }
            }
          }
        } else if (this.bytMenuState == 9) {
          this.setButton(1, 4, 2);
        } else if (this.bytMenuState == -7) {
          this.setButton(1, 19, 2);
        } else {
          if (this.bytMenuState == -70) {
            this.strRectPropKey = "";
          } else if (this.bytMenuState == -11) {
            this.strRectPropKey = "";
            this.intShopMoney = _po.intPaiMaiPrice;
            if (_po.bytBagPlace != 0) {
              this.setButton(1, 4, 2);
            } else {
              this.setButton(1, 22, 2);
            }
            this.setWordMove();
            return;
          }
          if (this.tabStyleInstance.TabFocuse) {
            this.setButton(1, 100, 2);
          } else if (this.ChooseJewel && this.bytTagMove == 4) {
            this.setButton(1, 0, 2);
          } else {
            this.setButton(1, 4, 2);
          }
        }
      } else if (this.bytMenuState == -35) {
        if (ORPMe.ME.blnStall) {
          this.setButton(1, 1, 2);
        } else {
          this.setButton(1, 4, 2);
        }
      } else if (Param.getInstance().bytPropBagType == 0 && (this.bytMenuState == 10 && this.bytMoveType == 1 || this.bytMenuState == 33 || this.bytMenuState == 36 || this.bytMenuState == 37 || this.bytMenuState == 39) && !this.tabStyleInstance.TabFocuse) {
        this.setButton(1, 4, 2);
      } else {
        this.setButton(1, 100, 2);
      }
    } else if ((Param.getInstance().bytPropBagType != 0 || (this.bytMenuState != 10 || this.bytMoveType != 1) && this.bytMenuState != 36 && this.bytMenuState != 37 && this.bytMenuState != 39 || this.tabStyleInstance.TabFocuse) && this.bytMenuState != -35) {
      this.setButton(1, 100, 2);
    } else {
      this.setButton(1, 4, 2);
    }
    if (this.bytMailSubtabIndex == 3) {
      this.setButton(1, 4, 2);
    }
    this.setWordMove();
  }

  public void setTaskType() {
    this.strOneTitlestr = STRING_TITLE_TASK;
    this.clearMove();
    this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
    if (this.bytTitleMove == 0) {
      if (Param.getInstance().vTaskList != null && !Param.getInstance().vTaskList.isEmpty()) {
        this.shtMenuMoveLength = (short) Param.getInstance().vTaskList.size();
        this.setChoiceMove(this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
        this.setButton(1, 4, 2);
      } else {
        this.shtMenuMoveLength = 0;
        this.setButton(1, 100, 2);
      }
    } else if (this.vTempVessel == null) {
      this.shtMenuMoveLength = 0;
      this.setButton(1, 23, 2);
    } else {
      this.shtMenuMoveLength = (short) this.vTempVessel.size();
      this.setButton(1, 20, 2);
    }
    Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
  }

  public void setLifeSkillType() {
    this.clearMove();
    if (this.vTempVessel == null) {
      this.shtMenuMoveLength = 0;
      this.setButton(1, 4, 2);
    } else {
      this.shtMenuMoveLength = (short) this.vTempVessel.size();
      this.setButton(1, 4, 2);
    }
    Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
  }

  public void setTaskHortation(byte _movetype) {
    Hashtable _temp0 = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).vSelectObject;
    Hashtable _temp1 = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).vNSelectObject;
    Hashtable _temp2 = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).vOtherObject;
    byte _type = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).bytType;
    if (_type != 2 || _temp0 != null) {
      switch (_movetype) {
      case 1:
        if (_type != 2 && (_temp1 != null || _temp2 != null) && _temp0 != null) {
          this.shtOneMenuRoll = 0;
          if (this.shtOneMenuMove > _temp0.size() - 1) {
            this.shtOneMenuMove = (short)(_temp0.size() - 1);
          }
          this.setWordMove();
        }
        break;
      case 2:
        if (_type != 2 && (_temp1 != null || _temp2 != null) && _temp0 != null) {
          if (this.shtOneMenuRoll == 0) {
            this.shtOneMenuRoll = 1;
            if (_temp1 != null && this.shtOneMenuMove > _temp1.size() - 1) {
              this.shtOneMenuMove = (short)(_temp1.size() - 1);
            } else if (_temp2 != null && this.shtOneMenuMove > _temp2.size() - 1) {
              this.shtOneMenuMove = (short)(_temp2.size() - 1);
            }
          }
          this.setWordMove();
        }
        break;
      case 3:
        if (this.shtOneMenuMove == -1) {
          this.shtOneMenuMove = 0;
        } else if (this.shtOneMenuMove > 0) {--this.shtOneMenuMove;
        }
        this.setWordMove();
        break;
      case 4:
        if (this.shtOneMenuRoll == 0 && _temp0 != null) {
          if (this.shtOneMenuMove == -1) {
            this.shtOneMenuMove = 0;
          } else if (this.shtOneMenuMove < _temp0.size() - 1) {++this.shtOneMenuMove;
          }
        } else if (_temp1 != null && this.shtOneMenuMove < _temp1.size() - 1) {++this.shtOneMenuMove;
        } else if (_temp2 != null && this.shtOneMenuMove < _temp2.size() - 1) {++this.shtOneMenuMove;
        }
        this.setWordMove();
      }
      this.setTaskPrizeInfo();
    }
  }

  public void setTaskPrizeInfo() {
    DebugFrame.getInstance().logIn("setTaskPrizeInfo");
    this.setTaskInfo((short) 0);
    byte _type = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).bytType;
    this.strSeeTitlestr = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).strName;
    int _intcolor = 0;
    String _strinfo = "";
    String _strRectPropName = "";
    int indexTemp0 = 0;
    int indexTemp1 = 0;
    if (Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal()) {
      indexTemp0 = Param.getInstance().awardMustPackage.getCellBoxIndex();
    }
    if (Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
      indexTemp1 = Param.getInstance().awardSelectPackage.getCellBoxIndex();
    }
    DebugFrame.getInstance().logIn("_type 0:" + _type);
    switch (_type) {
    case 0:
    case 1:
      if (this.shtOneMenuRoll == 0) {
        if (this._temp0 != null) {
          _strinfo = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strInfo;
          _intcolor = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).intColor;
          _strRectPropName = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strName;
        } else if (this._temp1 != null) {
          _strinfo = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strInfo;
          _intcolor = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).intColor;
          _strRectPropName = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strName;
        }
      } else if (this._temp1 != null) {
        _strinfo = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strInfo;
        _intcolor = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).intColor;
        _strRectPropName = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strName;
      }
      break;
    case 2:
      if (this._temp0 != null) {
        _strinfo = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strInfo;
        _intcolor = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).intColor;
        _strRectPropName = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strName;
      }
    }
    this.intColor = _intcolor;
    this.strRectPropName = _strRectPropName;
    this.strinfo = _strinfo;
  }

  public void setTaskPrizeInfo1(String str) {
    this.setTaskInfo((short) 0);
    byte _type = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).bytType;
    this.strSeeTitlestr = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).strName;
    int _intcolor = 0;
    String _strinfo = "";
    String _strRectPropName = "";
    int indexTemp0 = 0;
    int indexTemp1 = 0;
    if (Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal()) {
      indexTemp0 = Param.getInstance().awardMustPackage.getCellBoxIndex();
    }
    if (Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
      indexTemp1 = Param.getInstance().awardSelectPackage.getCellBoxIndex();
    }
    DebugFrame.getInstance().logIn("_type 0:" + _type);
    switch (_type) {
    case 0:
    case 1:

      if (this.shtOneMenuRoll == 0) {
        if (this._temp0 != null) {
          _strinfo = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strInfo;
          _intcolor = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).intColor;
          _strRectPropName = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strName;
        } else if (this._temp1 != null) {
          _strinfo = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strInfo;
          _intcolor = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).intColor;
          _strRectPropName = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strName;
        }
      } else if (this._temp1 != null) {
        _strinfo = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strInfo;
        _intcolor = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).intColor;
        _strRectPropName = ((PackageObject) this._temp1.get(new Integer(indexTemp1))).strName;
      }
      break;
    case 2:
      if (this._temp0 != null) {
        _strinfo = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strInfo;
        _intcolor = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).intColor;
        _strRectPropName = ((PackageObject) this._temp0.get(new Integer(indexTemp0))).strName;
      }
    }
    this.intColor = _intcolor;
    this.strRectPropName = _strRectPropName;
    this.strinfo = _strinfo;
  }

  public void setFBCD() {
    if (Param.getInstance().vInfoContent != null) {
      this.clearMove();
      this.shtMenuMoveLength = (short) Param.getInstance().vInfoContent.size();
      Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
      Param.getInstance().bytNpcDataType = 9;
    }
  }

  public void setRoleList(byte _state, Vector _vector) {
    this.clearMove();
    if (_vector != null && !_vector.isEmpty()) {
      this.shtMenuMoveLength = (short) _vector.size();
      this.setChoiceMove(this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
      this.setButton(1, 4, 2);
    } else {
      this.shtMenuMoveLength = 0;
      this.setButton(1, 4, 2);
    }
  }

  public void logicPropKey(byte _keytype) {
    switch (_keytype) {
    case 1:
      if (this.shtOneMenuMove > 0) {--this.shtOneMenuMove;
      } else if (this.shtOneMenuRoll != 0) {--this.shtOneMenuRoll;
      }
      break;
    case 2:
      ++this.shtOneMenuMove;
      if (this.getPropRectMove() > Param.getInstance().packageBoxMaxNum - 1) {--this.shtOneMenuMove;
      } else if (this.shtOneMenuMove > this.bytPackMaxH - 1) {--this.shtOneMenuMove; ++this.shtOneMenuRoll;
      }
      break;
    case 3:
      --this.bytPropMove;
      if (this.bytPropMove < 0) {
        this.bytPropMove = (byte)(Macro.PROPRECT_WIDTH - 1);
        if (this.getPropRectMove() > Param.getInstance().packageBoxMaxNum - 1) {
          this.bytPropMove = (byte)(Param.getInstance().packageBoxMaxNum % Macro.PROPRECT_WIDTH - 1);
        }
      }
      break;
    case 4:
      ++this.bytPropMove;
      if (this.bytPropMove > Macro.PROPRECT_WIDTH - 1 || this.getPropRectMove() > Param.getInstance().packageBoxMaxNum - 1) {
        this.bytPropMove = 0;
      }
    }
    if (this.bytMenuState != -35 && this.bytMenuState != -72) {
      if (this.bytMenuState == 33) {
        this.setPetList();
      } else if (this.bytMenuState == 58) {
        this.setPetPack();
      } else {
        this.setInfoContent(Param.getInstance().hPackage, this.getPropRectMove());
      }
    } else {
      this.setInfoContent(Param.getInstance().hShopPackage, this.getPropRectMove());
    }
  }

  public void setAboutRole() {
    Enumeration e = Param.getInstance().htRolePlayer.elements();
    Param.getInstance().vCommonList = null;
    while (e.hasMoreElements()) {
      ORPlayer _or = (ORPlayer) e.nextElement();
      if (_or.bytCountry == ORPMe.ME.bytCountry && _or.intUserId != ORPMe.ME.intUserId) {
        if (Param.getInstance().vCommonList == null) {
          Param.getInstance().vCommonList = new Vector(1, 1);
        }
        Param.getInstance().vCommonList.addElement(this.getTeam(_or));
      }
    }
    this.clearMove();
    if (Param.getInstance().vCommonList != null) {
      this.shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
    } else {
      this.shtMenuMoveLength = 0;
      DCanvas.getInstance().addInformation(STRING_CUE_NO_PEOPLE);
      this.setButton(1, 100, 2);
    }
    this.setChoiceMove(this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
  }

  private TeamObject getTeam(ORPlayer _or) {
    TeamObject _to = new TeamObject();
    _to.strName = _or.strNickName;
    _to.intId = _or.intUserId;
    _to.setOcc(_or.bytOccupation);
    _to.shtLevel = _or.shtLevel;
    _to.blnIsMale = _or.bytIsMale == 1;
    _to.blnIsOnLine = true;
    return _to;
  }

  public void addAboutRole(ORPlayer _or) {
    if (_or.bytCountry == ORPMe.ME.bytCountry) {
      if (Param.getInstance().vCommonList == null) {
        Param.getInstance().vCommonList = new Vector(1, 1);
      }
      this.clearTwoRect();
      Param.getInstance().vCommonList.addElement(this.getTeam(_or));
      this.shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
    }
  }

  public void delAboutRole(ORPlayer _or) {
    if (_or.bytCountry == ORPMe.ME.bytCountry) {
      for (short i = 0; i < Param.getInstance().vCommonList.size(); ++i) {
        TeamObject _to = (TeamObject) Param.getInstance().vCommonList.elementAt(i);
        if (_to.intId == _or.intUserId) {
          this.clearTwoRect();
          Param.getInstance().vCommonList.removeElementAt(i);
          if (Param.getInstance().vCommonList.isEmpty()) {
            this.shtMenuMoveLength = 0;
            Param.getInstance().vCommonList = null;
            this.setButton(1, 100, 2);
          } else {
            this.shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
            if (i <= this.getOneMove()) {
              if (this.shtOneMenuMove > 0) {--this.shtOneMenuMove;
              } else if (this.shtOneMenuRoll > 0) {--this.shtOneMenuRoll;
              }
            }
          }
          this.setChoiceMove(this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
          break;
        }
      }
    }
  }

  public void setRoleAttribute(int _type) {
    Param.getInstance().blnColorInfo = false;
    this.intColor = 0;
    StringBuffer sb = new StringBuffer();
    switch (_type) {
    case 0:
      if (this.blnRoleInfo) {
        sb.append(FormDes.STRING_INPUT_NAME);
        sb.append(ORPMe.ME.strNickName);
        sb.append("\n");
        sb.append(STRING_SAY_JOB);
        sb.append(ORole.getVocName(ORPMe.ME.bytOccupation));
        sb.append("\n");
        sb.append(STRING_SAY_LV);
        sb.append(ORPMe.ME.shtLevel);
        sb.append("\n");
        sb.append(STRING_SAY_SEX);
        sb.append(ORPMe.ME.bytIsMale == 1 ? "Nam": "Nữ");
        sb.append("\n");
        sb.append(STRING_SAY_CLAN);
        sb.append(ORPMe.ME.bytCountry == 1 ? "Truyền Nhân Rồng": "Ác Ma");
        sb.append("\n");
      }
      sb.append(STRING_SAY_HP);
      sb.append(ORPMe.ME.intHP);
      sb.append("/");
      sb.append(ORPMe.ME.intHPMax);
      sb.append("\n");
      sb.append(STRING_SAY_MP);
      sb.append(ORPMe.ME.intMP);
      sb.append("/");
      sb.append(ORPMe.ME.intMPMax);
      sb.append("\n");
      sb.append(STRING_SAY_EXPERIENCE);
      if (ORPMe.ME.ShowEXP < 0 || ORPMe.ME.ShowNextEXP <= 0 || ORPMe.ME.ShowEXP > ORPMe.ME.ShowNextEXP) {
        sb.append("Tối đa");   // cap toi da: may chu gui so bi tran (am)
      } else {
        sb.append(ORPMe.ME.ShowEXP);
        sb.append("/");
        sb.append(ORPMe.ME.ShowNextEXP);
      }
      sb.append("\n");
      sb.append(STRING_SAY_GOLD);
      sb.append(PowerHub.fmt(ORPMe.Gold));
      sb.append("\n");
      this.RoleProperty(sb, ORPMe.ME);
      this.getText = sb.toString();
      this.strOneDescribeChar = StringManager.wenZi(sb.toString(), this.Font_Show_Width);
      this.PRORERTY_UI_EXPLAIN = new String[] {
        ORPMe.ME.strNickName,
        ORole.getVocName(ORPMe.ME.bytOccupation),
        "" + ORPMe.ME.shtLevel,
        ORPMe.ME.bytIsMale == 1 ? "Nam": "Nữ",
        ORPMe.ME.bytCountry == 1 ? "Truyền Nhân Rồng": "Ác Ma"
      };
      break;
    case 1:
      sb.append(STRING_SAY_AP);
      sb.append(ORPMe.ME.Strength);
      sb.append("\n");
      sb.append(STRING_SAY_AGILITY);
      sb.append(ORPMe.ME.Agility);
      sb.append("\n");
      sb.append(STRING_SAY_STAMINA);
      sb.append(ORPMe.ME.Stamina);
      sb.append("\n");
      sb.append(STRING_SAY_BRAINS);
      sb.append(ORPMe.ME.Intellect);
      sb.append("\n");
      sb.append(STRING_SAY_HEART);
      sb.append(ORPMe.ME.Energy);
      sb.append("\n");
      sb.append(STRING_SAY_LUCK);
      sb.append(ORPMe.ME.Luck);
      sb.append("\n");
      sb.append(STRING_SAY_HARM);
      sb.append(ORPMe.ME.AttackMin);
      sb.append("-");
      sb.append(ORPMe.ME.AttackMax);
      sb.append("\n");
      sb.append(STRING_SAY_PHYSICS_MAX);
      sb.append(ORPMe.ME.strAttrick);
      sb.append(" giây/đòn\n");
      sb.append(STRING_SAY_CRIT);
      sb.append(ORPMe.ME.ArmLuckOdds);
      sb.append("\n");
      sb.append(STRING_SAY_HITRATE);
      sb.append(ORPMe.ME.ArmTargetOdds);
      sb.append("\n");
      sb.append(STRING_SAY_JINK);
      sb.append(ORPMe.ME.JookOdds);
      sb.append("\n");
      sb.append(STRING_SAY_RECOVERY);
      sb.append(ORPMe.ME.Recovery);
      sb.append("\n");
      sb.append(STRING_SAY_MAGICATTRACK);
      sb.append(ORPMe.ME.MagicAttrack);
      sb.append("\n");
      sb.append(STRING_SAY_BUMB);
      sb.append(ORPMe.ME.MagicLuckOdds);
      sb.append("\n");
      sb.append(STRING_SAY_HIT);
      sb.append(ORPMe.ME.MagicTargetOdds);
      sb.append("\n");
      sb.append(STRING_SAY_HolinessRecovery);
      sb.append(ORPMe.ME.HolinessRecovery);
      sb.append("\n");
      sb.append(STRING_SAY_ShadowRecovery);
      sb.append(ORPMe.ME.ShadowRecovery);
      sb.append("\n");
      sb.append(STRING_SAY_EarthRecovery);
      sb.append(ORPMe.ME.EarthRecovery);
      sb.append("\n");
      sb.append(STRING_SAY_WaterRecovery);
      sb.append(ORPMe.ME.WaterRecovery);
      sb.append("\n");
      sb.append(STRING_SAY_FireRecovery);
      sb.append(ORPMe.ME.FireRecovery);
      sb.append("\n");
      this.getText = sb.toString();
      this.strOneDescribeChar = StringManager.wenZi(sb.toString(), this.Font_Show_Width);
    case 2:
    default:
      break;
    case 3:
      sb.append(STRING_SAY_SKILLENEMY);
      sb.append(ORPMe.ME.SKILLENEMY);
      sb.append("\n");
      sb.append(STRING_SAY_SKILLNUM);
      sb.append(ORPMe.ME.SKILLNUM);
      sb.append("\n");
      sb.append(STRING_SAY_PKWIN);
      sb.append(ORPMe.ME.PKWIN);
      sb.append("\n");
      sb.append(STRING_SAY_PKNUM);
      sb.append(ORPMe.ME.PKNUM);
      sb.append("\n");
      this.getText = sb.toString();
      this.strOneDescribeChar = StringManager.wenZi(sb.toString(), this.Font_Show_Width);
      break;
    case 4:
      if (Param.getInstance().oSelectRole == null) {
        return;
      }
      this.strOneTitlestr = Param.getInstance().oSelectRole.strNickName;
      this.strRectPropName = STRING_OPTION_STATUS;
      sb.append(FormDes.STRING_INPUT_NAME);
      sb.append(Param.getInstance().oSelectRole.strNickName);
      sb.append("\n");
      sb.append(STRING_SAY_JOB);
      sb.append(ORole.getVocName(Param.getInstance().oSelectRole.bytOccupation));
      sb.append("\n");
      sb.append(STRING_SAY_LV);
      sb.append(Param.getInstance().oSelectRole.shtLevel);
      sb.append("\n");
      sb.append(STRING_SAY_SEX);
      sb.append(Param.getInstance().oSelectRole.bytIsMale == 1 ? "Nam": "Nữ");
      sb.append("\n");
      sb.append(STRING_SAY_CLAN);
      sb.append(Param.getInstance().oSelectRole.bytCountry == 1 ? "Truyền Nhân Rồng": "Ác Ma");
      sb.append("\n");
      PowerHub.appendView(sb);
      this.RoleProperty(sb, Param.getInstance().oSelectRole);
      // chu nam trong khung drawORoleInfo (rong SCREEN_WIDTH - 24, le trong 12): truoc day ngat dong theo ca man hinh nen tran khung
      this.strOneDescribeChar = StringManager.wenZi(sb.toString(), Macro.SCREEN_WIDTH - 48);
      this.ovLines = splitLines(sb.toString());
      if (UiSkin.enabled()) {
        this.setButton(1, 100, 2);   // man moi: khong con nut Thao Tac, cham o do la xem chi tiet
      } else {
        this.setButton(1, 4, 2);
      }
    }
  }

  private void RoleProperty(StringBuffer sb, ORole role) {
    sb.append(STRING_SAY_UNION);
    if (role.strConsortia != null && !role.strConsortia.equals("")) {
      sb.append(role.strConsortia);
    } else {
      sb.append(STRING_SAY_TRANSIENT);
    }
    sb.append("\n");
    sb.append(STRING_SAY_UNIONOCC);
    if (role.societyName != null && !role.societyName.equals("")) {
      sb.append(role.societyName);
    } else {
      sb.append(STRING_SAY_TRANSIENT);
    }
    sb.append("\n");
    sb.append(STRING_SAY_SPOUSE);
    if (role.spouse != null && !role.spouse.equals("")) {
      sb.append(role.spouse);
    } else {
      sb.append(STRING_SAY_TRANSIENT);
    }
    sb.append("\n");
    sb.append(STRING_SAY_MASTER);
    if (role.MasterName != null && !role.MasterName.equals("")) {
      sb.append(role.MasterName);
    } else {
      sb.append(STRING_SAY_TRANSIENT);
    }
    sb.append("\n");
    sb.append(STRING_SAY_APPRENTENCE);
    if (role.appreticeName != null && !role.appreticeName.equals("")) {
      sb.append(role.appreticeName);
    } else {
      sb.append(STRING_SAY_TRANSIENT);
    }
    sb.append("\n");
  }

  public void setTaskInfo(short _index) {
    this.setGrrdTableFrom();
    StringManager.blnPageSeleted = true;
    this.describeH = Macro.SCREEN_HEIGHT - 38 - 30 >> 1;
    this.boxX = 10;
    this.boxUpY = 40;
    this.boxDownY = 38 + this.describeH + 2;
    this.boxW = this.fromTable.getCell(2, 1).getCellW() - 12 - 8;
    this.boxH = this.describeH - 2;
    this.packageH = 24;
    this.awardY = this.boxDownY + this.boxH - 44 - Macro.FONTHEIGHT - 8;
    this.selectY = this.awardY + this.packageH + Macro.FONTHEIGHT;
    this.socrollBoxY = this.boxDownY;
    int selectX = this.boxX + 4;

    if (Macro.SCREEN_HEIGHT <= 240) {
      this.awardY = this.awardY + Macro.FONTHEIGHT - 8;
      this.selectY = this.awardY + this.packageH;
      selectX += Macro.font.stringWidth(this.strSelect);
    }
    this._temp0 = ((TaskObject) Param.getInstance().vCommonList.elementAt(_index)).vSelectObject;
    this._temp1 = ((TaskObject) Param.getInstance().vCommonList.elementAt(_index)).vNSelectObject;

    Enumeration e;
    PackageObject poTemp;
    String strName;
    short iconId;

    if (this._temp1 != null && this._temp1.size() != 0) {
      Param.getInstance().awardMustPackage = new PackageBox(selectX, this.awardY, this._temp1.size() * this.packageH, this.packageH, this._temp1.size(), false);
      Param.getInstance().awardMustPackage.reset(this._temp1.size());
      Param.popupDialogInstance.setShow(true);
      if (this._temp1 != null) {
        e = this._temp1.elements();
        while (e.hasMoreElements()) {
          poTemp = (PackageObject) e.nextElement();
          strName = poTemp.strName;
          iconId = poTemp.shtIcon;
          GameUI.getInstance().addObjectImg(iconId, "prop");
        }
      }
    }
    if (this._temp0 != null && this._temp0.size() != 0) {
      if (Macro.SCREEN_HEIGHT <= 240) {
        this.awardY += Macro.FONTHEIGHT;
      }
      Param.getInstance().awardSelectPackage = new PackageBox(selectX, this.selectY, this._temp0.size() * this.packageH, this.packageH, this._temp0.size(), false);
      Param.getInstance().awardSelectPackage.reset(this._temp0.size());
      Param.popupDialogInstance.setShow(true);
      if (this._temp0 != null) {
        e = this._temp0.elements();
        while (e.hasMoreElements()) {
          poTemp = (PackageObject) e.nextElement();
          strName = poTemp.strName;
          iconId = poTemp.shtIcon;
          GameUI.getInstance().addObjectImg(iconId, "prop");
        }
      }
    }

    TaskObject _to = (TaskObject) Param.getInstance().vCommonList.elementAt(_index);

    this.intColor = this.getTaskColor(_to.shtLevel);
    this.strSeeTitlestr = _to.strName;
    String _tempinfo = StringManager.displaceNpcTalk(_to.strInfo);
    if (this.WordContent == null) {
      this.WordContent = new AnalysisWordContent();
    }
    this.WordContent.analysisChatContent1("Cấp: " + _to.shtLevel + "\n" + _tempinfo, 0, StringManager.getNewLineW() - 12);

    this.bytFullMenuMoveLength = (byte) this.WordContent.shtLenght;

    Param.getInstance().vInfoContent = new Vector(1, 1);
    if (_to.strCondition != null) {
      for (byte i = 0; i < _to.strCondition.length; ++i) {
        String[] _tempCondition = StringManager.wenZi(_to.strCondition[i], StringManager.getNewLineW());
        for (byte j = 0; j < _tempCondition.length; ++j) {
          ChatContent _cc = new ChatContent();
          _cc.character = _tempCondition[j] + (_to.bytConditionType[i] == 1 ? "[Kết Thúc]": "");
          _cc.fontColor = _to.bytConditionType[i] == 1 ? Macro.INT_PROP_COLOR[0] : 0;
          Param.getInstance().vInfoContent.addElement(_cc);
        }
      }
      this.bytFullMenuMoveLength += (byte)(_to.strCondition.length + 1);
    }
    if (_to.intMoney != 0 || _to.intEXP != 0) {
      this.strOneMenuOption = new String[1];
      this.strOneMenuOption[0] = "Thưởng: ";
      if (_to.intMoney != 0) {
        this.strOneMenuOption[0] = this.strOneMenuOption[0] + "Sò " + _to.intMoney + " ";
      }
      if (_to.intEXP != 0) {
        int exp;
        if (ORPMe.ME.shtLevel < _to.shtLevel) {
          exp = _to.intEXP;
        } else {
          exp = (int)((float) _to.intEXP * (1.0F - 0.08F * (float)(ORPMe.ME.shtLevel - _to.shtLevel)));
          exp = exp < 10 ? 10 : exp;
        }
        this.strOneMenuOption[0] = this.strOneMenuOption[0] + " Exp " + exp;
      }
    }
    if (_to.bytType == 1) {
      this.setButton(1, 12, 2);
    } else if (_to.bytType == 2) {
      this.setButton(1, 13, 2);
    } else if (_to.bytConditionType != null && _to.bytConditionType[0] != 1) {
      if (_to.bytIsCarry[0] != 1) {
        this.setButton(1, 20, 2);
      } else {
        this.setButton(1, 20, 2);
      }
    } else {
      this.setButton(1, 100, 2);
    }
    this.clearMove();
    this.bytTwoMenuState = 0;

  }

  public void clearTaskInfo() {
    this.strOneMenuOption = null;
    this.strOneDescribeChar = null;
    Param.getInstance().vInfoContent = null;
    Param.getInstance().vCommonList = null;
    this._temp0 = null;
    this._temp1 = null;
    Param.getInstance().awardMustPackage = null;
    Param.getInstance().awardSelectPackage = null;
    Param.popupDialogInstance.setShow(false);
    if (this.WordContent != null) {
      this.WordContent = null;
    }
  }

  public void addTaskImage(short _index, boolean _bln) {
    this.shtOneMenuMove = 0;
    TaskObject _to = (TaskObject) Param.getInstance().vCommonList.elementAt(_index);
    Hashtable _temp0 = _to.vSelectObject;
    Hashtable _temp1 = _to.vNSelectObject;
    Hashtable _temp2 = _to.vOtherObject;
    byte _size;
    short _imgID;
    byte i;
    if (_temp0 != null) {
      _size = (byte) _temp0.size();
      for (i = 0; i < _size; ++i) {
        _imgID = ((PackageObject) _temp0.get(new Integer(i))).shtIcon;
        GameUI.getInstance().addObjectImg(_imgID, "prop");
      }
    }
    if (_temp1 != null) {
      _size = (byte) _temp1.size();
      for (i = 0; i < _size; ++i) {
        _imgID = ((PackageObject) _temp1.get(new Integer(i))).shtIcon;
        GameUI.getInstance().addObjectImg(_imgID, "prop");
      }
    }
    if (_temp2 != null) {
      _size = (byte) _temp2.size();
      for (i = 0; i < _size; ++i) {
        _imgID = ((PackageObject) _temp2.get(new Integer(i))).shtIcon;
        GameUI.getInstance().addObjectImg(_imgID, "prop");
      }
    }
  }

  public void sendTaskHandle(byte _type, byte _move) {
    if (Param.getInstance().vMenuMemory != null) {
      MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1);
      if (_type == 0) {
        NetSend.getInstance().sendNpcOneOption(Param.getInstance().oSelectNpc.intUserId, _mo.bytStep, _mo.intOptionId);
      } else {
        TaskObject _to = (TaskObject) Param.getInstance().vCommonList.elementAt(0);
        if (_to.vSelectObject == null) {
          NetSend.getInstance().sendNpcTaskOption(Param.getInstance().oSelectNpc.intUserId, _mo.bytStep, _mo.intOptionId, 0);
        } else {
          PackageObject _po = (PackageObject) _to.vSelectObject.get(new Integer(_move));
          NetSend.getInstance().sendNpcTaskOption(Param.getInstance().oSelectNpc.intUserId, _mo.bytStep, _mo.intOptionId, _po.intId);
        }
      }
      MenuObject nowMenuObject = (MenuObject) Param.getInstance().vMenuMemory.elementAt(0);
      int[] _optionId = nowMenuObject.intsOptionId;
      String[] _option = nowMenuObject.strOption;
      short[] _shtIcon = nowMenuObject.shtIcon;
      MenuObject[][] _moo = nowMenuObject.vNextMenu;
      int[] _tempoptionId = (int[]) null;
      String[] _tempoption = (String[]) null;
      short[] _tempIcon = (short[]) null;
      MenuObject[][] _tempmoo = (MenuObject[][]) null;
      this.shtMenuMoveLength = 0;
      if (_optionId != null && _optionId.length > 1) {
        this.shtMenuMoveLength = (short)(_optionId.length - 1);
        _tempoptionId = new int[_optionId.length - 1];
        _tempoption = new String[_optionId.length - 1];
        _tempIcon = new short[_optionId.length - 1];
        _tempmoo = new MenuObject[_optionId.length - 1][];
        byte _index = 0;
        for (byte i = 0; i < _optionId.length; ++i) {
          if (_optionId[i] != _mo.intOptionId) {
            _tempoptionId[_index] = _optionId[i];
            _tempoption[_index] = _option[i];
            _tempIcon[_index] = _shtIcon[i];
            _tempmoo[_index] = _moo[i]; ++_index;
          }
        }
      }
      nowMenuObject.intsOptionId = _tempoptionId;
      nowMenuObject.strOption = _tempoption;
      nowMenuObject.shtIcon = _tempIcon;
      nowMenuObject.vNextMenu = _tempmoo;
      this.strOneMenuOption = _tempoption;
      this.setButton(1, 100, 100);
      this.setBackOff();
      if (Macro.BLN_ACCERATE_NPC_TASK) {
        FakeServer.getInstance().removeNpcMenuData(Param.getInstance().oSelectNpc.intUserId);
      }
    }
  }

  public void getPeople(Vector _tempV, boolean _bln) {
    Param.getInstance().shtNoncePage = 1;
    Param.getInstance().shtAllPage = 1;
    this.shtMenuMoveLength = 0;
    if (_bln) {
      Param.getInstance().vCommonList = _tempV;
      if (Param.getInstance().vCommonList != null) {
        this.shtMenuMoveLength = (short) Param.getInstance().vCommonList.size();
        if (this.bytMenuState != -31 && this.bytMenuState != -48) {
          this.addSocialIntercourse();
        } else {
          this.addFriendImage();
        }
      }
    } else {
      this.vTempVessel = _tempV;
      if (this.vTempVessel != null) {
        this.shtMenuMoveLength = (short) this.vTempVessel.size();
        this.addFriendImage();
      }
    }
    if (this.bytMenuState == -48) {
      if (this.vTempVessel != null) {
        this.setButton(1, 4, 2);
      } else {
        this.setButton(1, 100, 2);
      }
    } else {
      this.setButton(1, 4, 2);
    }
    this.blnIsLoadOver = true;
  }

  private void pointerOption() {
    short _ye;
    int _y;
    short Topx;
    short _index;
    switch (this.bytMenuState) {
    case - 72 : case - 35 : this.updatePersonalShopTouch();
      break;
    case - 48 : this.tabStyleInstance.getTabCurrentIndexByPointer();
      _ye = (short)((Param.bytChatSubMasterNumCount[this.intRelation] > this.bytWordMaxH ? this.bytWordMaxH: Param.bytChatSubMasterNumCount[this.intRelation]) * Macro.FONTHEIGHT);
      if (DCanvas.getInstance().IsPointerDown(12, this.tabStyleInstance.GettabBottomY + 8, StringManager.getNewLineW(), _ye - 2)) {
        _index = (short)((DCanvas.getInstance().CurPressedY - this.tabStyleInstance.GettabBottomY - 8) / Macro.FONTHEIGHT);
        this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
        this.keyLeftSoftEvent();
      }
      break;
    case - 43 : short[] fixedOursTab = this.tabStyleInstance.getTabRect();
      if (DCanvas.getInstance().IsPointerDown(fixedOursTab[0], fixedOursTab[1], fixedOursTab[2], fixedOursTab[3])) {
        this.tabStyleInstance.getTabCurrentIndexByPointer();
        if (this.tabStyleInstance.TabFocuse) {
          this.tabStyleInstance.TabFocuse = true;
          Param.getInstance().personalPackage.setFocal(false);
          Param.getInstance().npcShopBarPackage.setFocal(false);
          this.setNpcStorageSelect();
          this.setNpcStorageButton((byte) - 1);
        }
      } else if (DCanvas.getInstance().IsPointerDown(Param.getInstance().npcShopBarPackage.packageX, Param.getInstance().npcShopBarPackage.packageY, Param.getInstance().npcShopBarPackage.packageW, Param.getInstance().npcShopBarPackage.packageH)) {
        Param.getInstance().npcShopBarPackage.getTouch();
        if (Param.getInstance().npcShopBarPackage.getFocal()) {
          Param.getInstance().npcShopBarPackage.setFocal(true);
          Param.getInstance().personalPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = false;
          this.setNpcStorageSelect();
          this.setNpcStorageButton((byte) 10);
          if (Param.getInstance().npcShopBarPackage.isDoublePoint()) {
            this.keyLeftSoftEvent();
          }
        }
      } else if (DCanvas.getInstance().IsPointerDown(Param.getInstance().personalPackage.packageX, Param.getInstance().personalPackage.packageY, Param.getInstance().personalPackage.packageW, Param.getInstance().personalPackage.packageH)) {
        Param.getInstance().personalPackage.getTouch();
        if (Param.getInstance().personalPackage.getFocal()) {
          Param.getInstance().personalPackage.setFocal(true);
          Param.getInstance().npcShopBarPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = false;
          this.setNpcStorageSelect();
          this.setNpcStorageButton(Macro.NPC_STEP_SELECT);
          if (Param.getInstance().personalPackage.isDoublePoint()) {
            this.keyLeftSoftEvent();
          }
        }
      }
      break;
    case - 39 : short[] fixedBarTabs = Param.getInstance().npcShopBarTabStyle.getTabRect();
      short[] fixedOursTabs = this.tabStyleInstance.getTabRect();
      if (DCanvas.getInstance().IsPointerDown(fixedBarTabs[0], fixedBarTabs[1], fixedBarTabs[2], fixedBarTabs[3])) {
        Param.getInstance().npcShopBarTabStyle.getTabCurrentIndexByPointer();
        if (Param.getInstance().npcShopBarTabStyle.TabFocuse) {
          Param.getInstance().npcShopBarTabStyle.TabFocuse = true;
          Param.getInstance().personalPackage.setFocal(false);
          Param.getInstance().npcShopBarPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = false;
          this.setNpcBusinessButton((byte) - 1);
        }
      } else if (DCanvas.getInstance().IsPointerDown(fixedOursTabs[0], fixedOursTabs[1], fixedOursTabs[2], fixedOursTabs[3])) {
        this.tabStyleInstance.getTabCurrentIndexByPointer();
        if (this.tabStyleInstance.TabFocuse) {
          this.tabStyleInstance.TabFocuse = true;
          Param.getInstance().personalPackage.setFocal(false);
          Param.getInstance().npcShopBarPackage.setFocal(false);
          Param.getInstance().npcShopBarTabStyle.TabFocuse = false;
          this.setNpcBusinessButton((byte) - 1);
        }
      } else if (DCanvas.getInstance().IsPointerDown(Param.getInstance().npcShopBarPackage.packageX, Param.getInstance().npcShopBarPackage.packageY, Param.getInstance().npcShopBarPackage.packageW, Param.getInstance().npcShopBarPackage.packageH)) {
        Param.getInstance().npcShopBarPackage.getTouch();
        if (Param.getInstance().npcShopBarPackage.getFocal()) {
          Param.getInstance().npcShopBarPackage.setFocal(true);
          Param.getInstance().personalPackage.setFocal(false);
          Param.getInstance().npcShopBarTabStyle.TabFocuse = false;
          this.tabStyleInstance.TabFocuse = false;
          this.setNpcBusinessButton((byte) 2);
          if (Param.getInstance().npcShopBarPackage.isDoublePoint()) {
            this.keyLeftSoftEvent();
          }
        }
      } else if (DCanvas.getInstance().IsPointerDown(Param.getInstance().personalPackage.packageX, Param.getInstance().personalPackage.packageY, Param.getInstance().personalPackage.packageW, Param.getInstance().personalPackage.packageH)) {
        Param.getInstance().personalPackage.getTouch();
        if (Param.getInstance().personalPackage.getFocal()) {
          Param.getInstance().personalPackage.setFocal(true);
          Param.getInstance().npcShopBarPackage.setFocal(false);
          Param.getInstance().npcShopBarTabStyle.TabFocuse = false;
          this.tabStyleInstance.TabFocuse = false;
          this.setNpcBusinessButton((byte) 3);
          if (Param.getInstance().personalPackage.isDoublePoint()) {
            this.keyLeftSoftEvent();
          }
        }
      }
      break;
    case - 33 : case - 32 : case - 31 : this.tabStyleInstance.getTabCurrentIndexByPointer();
      if (this.tabStyleInstance.getTabCurrentIndexChanged()) {
        this.FriendTitleChoose();
        this.tabStyleInstance.resetTabCurentIndexChanged();
      }
      _y = this.tabStyleInstance.GettabBottomY + Macro.FONTHEIGHT + 1;
      Topx = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
      if (DCanvas.getInstance().IsPointerDown(12, _y, StringManager.getNewLineW(), Topx - 2)) {
        _index = (short)((DCanvas.getInstance().CurPressedY - _y) / Macro.FONTHEIGHT);
        this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
        this.keyLeftSoftEvent();
      }
      break;
    case - 26 : case - 25 : if (getInstance().scrolltext != null) {
        getInstance().scrolltext.Point();
      }
      break;
    case - 6 : if (UiSkin.enabled() && this.ovW > 0) {
        if (this.touchOtherViewModern()) break;
        // man moi: cham o la hien chi tiet, cham lai cung o la an (khong mo menu Thao Tac)
        int oldM = this.rView.getViewCurrentIndex();
        boolean wasShow = Param.popupDialogInstance.getIsShow();
        this.rView.getViewCurrentIndexByPointer();
        if (oldM == this.rView.getViewCurrentIndex() && wasShow) this.rView.togglePopup();
        break;
      }
      int old = this.rView.getViewCurrentIndex();
      this.rView.getViewCurrentIndexByPointer();
      if (old == this.rView.getViewCurrentIndex()) {
        this.keyLeftSoftEvent();
      }
      break;
    case 11:
      this.inlayHole.getTouchHole();
      this.inlayHole.setPopupShow();
      break;
    case 31:
      this.tabStyleInstance.getTabCurrentIndexByPointer();
      if (this.bytMailSubtabIndex != this.tabStyleInstance.getTabCurrentIndex()) {
        if (this.bytMailSubtabIndex != 3) {
          Param.getInstance().vMenuMemory.removeElementAt(Param.getInstance().vMenuMemory.size() - 1);
        }
        this.bytMailSubtabIndex = this.tabStyleInstance.getTabCurrentIndex();
        this.sendMailGood(this.tabStyleInstance.getTabCurrentIndex());
      }
      Param.getInstance().personalPackage.getTouch();
      if (DCanvas.getInstance().IsPointerDown(4, 38, (Macro.SCREEN_WIDTH - 8), 32)) {
        this.tabStyleInstance.TabFocuse = true;
        Param.getInstance().personalPackage.setFocal(false);
        this.bytMailMove = 0;
      }
      if (this.bytMailSubtabIndex == 3) {
        this.tabStyleInstance.TabFocuse = true;
        Param.getInstance().personalPackage.setFocal(false);
        this.bytMailMove = 0;
      } else {
        if (DCanvas.getInstance().IsPointerDown(this.mailPackageBoxX, this.mailPackageBoxY, this.mailPackageBoxW, 48)) {
          this.tabStyleInstance.TabFocuse = false;
          Param.getInstance().personalPackage.setFocal(true);
          this.bytMailMove = 1;
        }
        this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      }
      break;
    case 61:
      if (!this.isDrawSkillinfo) {
        this.tabStyleInstance.TabFocuse = true;
        this.tabStyleInstance.getTabCurrentIndexByPointer();
        if (this.bytTitleMove != this.tabStyleInstance.getTabCurrentIndex()) {
          this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
          this.setSkill();
        }
      }
      break;
    case 63:
      this.tabStyleInstance.getTabCurrentIndexByPointer();
      if (this.tabStyleInstance.getTabCurrentIndexChanged()) {
        this.setTaskType();
        this.tabStyleInstance.resetTabCurentIndexChanged();
      }
      _y = this.tabStyleInstance.GettabBottomY + Macro.FONTHEIGHT + 4;
      Topx = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
      if (DCanvas.getInstance().IsPointerDown(12, _y, StringManager.getNewLineW(), Topx - 2)) {
        _index = (short)((DCanvas.getInstance().CurPressedY - _y) / Macro.FONTHEIGHT);
        this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
        this.keyLeftSoftEvent();
      }
      break;
    case 64:
      this.tabStyleInstance.getTabCurrentIndexByPointer();
      _y = this.tabStyleInstance.GettabBottomY + 5;
      Topx = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
      if (DCanvas.getInstance().IsPointerDown(12, _y, StringManager.getNewLineW(), Topx - 2)) {
        _index = (short)((DCanvas.getInstance().CurPressedY - _y) / Macro.FONTHEIGHT);
        this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
        this.keyLeftSoftEvent();
      }
    }
    byte arrowhead_height;
    int _keyNum;
    if (this.bytTwoMenuState != 2 && FullInfo.getInstance() == null) {
      if (this.bytTitleType != 0 && DCanvas.getInstance().IsPointerDown(this.shtTitleX, Macro.FONTHEIGHT + 2 + 3, this.shtTitleW, this.shtTitleH)) {
        this.bytTitleMove = (byte)((DCanvas.getInstance().CurPressedX - this.shtTitleX) / (this.shtTitleW / this.bytTitleType));
        switch (this.bytMenuState) {
        case - 113 : this.clearMakeContent();
          this.getMakeSkillContent();
        }
      } else {
        byte lineHeight;
        int pressX;
        switch (this.bytMenuState) {
        case - 127 : if (Param.getInstance().vCommonList != null) {
            this.pointTaskMeed();
          }
          break;
        case - 113 : case - 49 : case - 46 : case - 44 : case - 38 : case - 37 : if (this.bytTitleType != 0) {
            pressX = Macro.FONTHEIGHT * 2 + 16;
          } else {
            pressX = Macro.FONTHEIGHT + 16;
          }
          _index = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
          if (DCanvas.getInstance().IsPointerDown(12, pressX, StringManager.getNewLineW(), _index - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - pressX) / Macro.FONTHEIGHT);
            this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
            this.keyLeftSoftEvent();
          }
          break;
        case - 91 : pressX = Macro.FONTHEIGHT / 2 + 38;
          _index = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
          if (DCanvas.getInstance().IsPointerDown(12, pressX, StringManager.getNewLineW(), _index - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - pressX) / Macro.FONTHEIGHT);
            this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
            this.keyLeftSoftEvent();
          }
          break;
        case - 82 : _ye = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
          if (DCanvas.getInstance().IsPointerDown(12, 43, StringManager.getNewLineW(), _ye - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - 38 - 5) / Macro.FONTHEIGHT);
            this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
            this.keyLeftSoftEvent();
          }
          break;
        case - 81 : this.tabStyleInstance.getTabCurrentIndexByPointer();
          if (this.tabStyleInstance.getTabCurrentIndexChanged()) {
            this.ChangeTabState();
            this.Shortcut.setFocal(false);
            this.tabStyleInstance.resetTabCurentIndexChanged();
          } else {
            this.tabStyleInstance.TabFocuse = false;
            this.Shortcut.getTouch();
          }
          pressX = DCanvas.getInstance().CurPressedX;
          if (DCanvas.getInstance().IsPointerDown(this.hotkeyX - 11 + 176, this.hotkeyY, 26, 27)) {
            GameUI.getInstance().doChangeKeyType();
          } else if (DCanvas.getInstance().IsPointerDown(this.hotkeyX - 10, this.hotkeyY, 8 * (GameUI.getInstance().bytHotKeyBoxWidth + GameUI.getInstance().bytHotKeyBoxDistance) + 22, Macro.bytb3height)) {
            if (DCanvas.getInstance().CurPressedX > this.hotkeyX - 11 + 176 + 26) {
              pressX -= 26;
            }
            _keyNum = (pressX - this.hotkeyX + 11) / 22;
            this.sendDate(_keyNum);
          }
          break;
        case - 80 : case - 10 : case 1:
          if (this.strOneMenuOption != null && DCanvas.getInstance().IsPointerDown(12, this.shtNDialogY, StringManager.getNewLineW(), this.strOneMenuOption.length * Macro.FONTHEIGHT - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - this.shtNDialogY) / Macro.FONTHEIGHT);
            // hop thoai NPC: cham 1 lan vao lua chon la chon luon (ban cam ung)
            this.shtOneMenuMove = _index;
            this.initWordRoll(this.strOneMenuOption[this.getOneMove()], (short)(Macro.SCREEN_WIDTH - 38));
            this.keyLeftSoftEvent();
          }
          break;
        case - 51 : case 34:
          if (this.bytMenuState == -51 && UiSkin.enabled() && Param.getInstance().Member_List != null && this.rkVisH > 0) {
            if (DCanvas.getInstance().IsPointerDown(12, this.rkTop, Macro.SCREEN_WIDTH - 24, this.rkVisH)) {
              int k = (DCanvas.getInstance().CurPressedY - this.rkTop + this.rkScroll) / Macro.FONTHEIGHT;
              if (k >= 0 && k < Param.getInstance().Member_List.size()) {
                this.shtOneMenuRoll = 0;
                this.shtOneMenuMove = (short) k;
                this.keyLeftSoftEvent();
              }
            }
            break;
          }
          pressX = 38 + Macro.FONTHEIGHT + 5;
          _index = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
          if (DCanvas.getInstance().IsPointerDown(12, pressX, StringManager.getNewLineW(), _index - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - pressX) / Macro.FONTHEIGHT);
            this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
            this.keyLeftSoftEvent();
          }
          break;
        case - 50 : this.scrolltext.Point();
          break;
        case - 47 : _index = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT + Macro.FONTHEIGHT);
          if (DCanvas.getInstance().IsPointerDown(12, 70 + Macro.FONTHEIGHT, StringManager.getNewLineW(), _index - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - 38 - 32 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
            if (this.shtOneMenuMove == _index) {
              this.keyLeftSoftEvent();
            } else {
              this.shtOneMenuMove = _index;
              this.setParcelPostButton(this.getOneMove());
            }
          }
          break;
        case - 40 : this.tabStyleInstance.getTabCurrentIndexByPointer();
          this.tabStyleInstance.getTabCurrentIndex();
          break;
        case - 36 : pressX = 38 + Macro.FONTHEIGHT + 4;
          _index = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
          if (DCanvas.getInstance().IsPointerDown(12, pressX, StringManager.getNewLineW(), _index - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - pressX) / Macro.FONTHEIGHT);
            if (this.shtOneMenuMove == _index) {
              this.keyLeftSoftEvent();
            } else {
              this.shtOneMenuMove = _index;
              this.setMailList(this.getOneMove());
            }
          }
        case - 19 : case - 6 : case 58:
        default:
          break;
        case - 16 : case - 15 : _ye = (short)(38 + (Macro.SCREEN_HEIGHT >> 2) + 2 + 8);
          arrowhead_height = Macro.FONTHEIGHT;
          if (this.bytTitleMove == 2) {
            arrowhead_height = 25;
          }
          Topx = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * arrowhead_height);
          if (DCanvas.getInstance().IsPointerDown(12, _ye, StringManager.getNewLineW(), Topx - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - _ye) / arrowhead_height);
            this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
            this.keyLeftSoftEvent();
          }
          break;
        case - 11 : lineHeight = this.tabStyleInstance.getTabCurrentIndex();
          this.tabStyleInstance.getTabCurrentIndexByPointer();
          Param.getInstance().personalPackage.getTouch();
          this.tabStyleInstance.TabFocuse = !Param.getInstance().personalPackage.getFocal();
          int index = this.tabStyleInstance.getTabCurrentIndex();
          if (Param.MALL_BOX_NUM[index] > 0) {
            byte var10001 = Param.MALL_BOX_NUM[index];
            Param.getInstance().personalPackage.reset(var10001);
          }
          if (lineHeight != index) {
            this.setShangChengRes(index);
          }
          this.setSelectedButton((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
          getInstance().setInfoContent((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
          break;
        case - 7 : this.tabStyleInstance.getTabCurrentIndexByPointer();
          this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
          if (this.tabStyleInstance.getTabCurrentIndexChanged()) {
            this.refreshRoleInfo();
            this.tabStyleInstance.resetTabCurentIndexChanged();
          }
          if (this.bytTitleMove == 3) {
            _index = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
            if (DCanvas.getInstance().IsPointerDown(12, this.pointY, StringManager.getNewLineW(), _index - 2)) {
              _index = (short)((DCanvas.getInstance().CurPressedY - this.pointY) / Macro.FONTHEIGHT);
              this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
              this.keyLeftSoftEvent();
            }
          } else {
            this.scrolltext.Point();
          }
          break;
        case - 5 : if (DCanvas.getInstance().IsPointerDown(this.shtRoleRectX, this.shtRoleRectY, 48, 55)) {
            if (this.bytRoleMove == 8) {
              this.keyLeftSoftEvent();
            } else {
              this.bytRoleMove = 8;
              if (this.bytMenuState == -6) {
                this.setRoleAttribute(4);
              } else {
                this.setRoleAttribute(0);
              }
            }
          } else if (DCanvas.getInstance().IsPointerDown(this.shtPropRectX, this.shtPropRectY + 3, 90, 45)) {
            byte _indexx = (byte)((DCanvas.getInstance().CurPressedX - this.shtPropRectX) / 22);
            byte _indexy = (byte)((DCanvas.getInstance().CurPressedY - this.shtPropRectY - 3) / 23);
            if (this.bytRoleMove == _indexy * 4 + _indexx) {
              this.keyLeftSoftEvent();
            } else {
              this.bytRoleMove = (byte)(_indexy * 4 + _indexx);
              if (this.bytMenuState == -6) {
                this.setInfoContent(Param.getInstance().hPackage, this.bytRoleMove);
              } else {
                this.setInfoContent(Param.getInstance().hPackageEquip, this.bytRoleMove);
              }
            }
          }
          break;
        case 10:
        case 21:
        case 22:
        case 33:
        case 36:
        case 37:
        case 38:
        case 39:
          this.getMenuFoucs();
          break;
        case 35:
          this.tabStyleInstance.getTabCurrentIndexByPointer();
          _index = (short)((Param.bytChatSubTeamNumCount[this.bytChatTeam] > this.bytWordMaxH ? this.bytWordMaxH: Param.bytChatSubTeamNumCount[this.bytChatTeam]) * Macro.FONTHEIGHT);
          if (DCanvas.getInstance().IsPointerDown(12, this.tabStyleInstance.GettabBottomY + 8, StringManager.getNewLineW(), _index - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - this.tabStyleInstance.GettabBottomY - 8) / Macro.FONTHEIGHT);
            this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
            this.keyLeftSoftEvent();
          }
          break;
        case 42:
          this.tabStyleInstance.getTabCurrentIndexByPointer();
          if (this.tabStyleInstance.getTabCurrentIndexChanged()) {
            Param.getInstance().bytChatNoteType = this.tabStyleInstance.getTabCurrentIndex();
            this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
            this.keyLeftSoftEvent();
            this.shtWordMoveY = 0;
            this.clearMove();
            this.blnSetChatNote = true;
            this.setChatNote();
            this.tabStyleInstance.resetTabCurentIndexChanged();
          }
          _ye = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * Macro.FONTHEIGHT);
          if (DCanvas.getInstance().IsPointerDown(12, this.tabStyleInstance.GettabBottomY + 8, StringManager.getNewLineW(), _ye - 2)) {
            _index = (short)((DCanvas.getInstance().CurPressedY - this.tabStyleInstance.GettabBottomY - 8) / Macro.FONTHEIGHT);
            if (this.shtOneMenuMove == _index) {
              this.keyLeftSoftEvent();
            } else {
              this.shtOneMenuMove = _index;
              this.shtWordMoveY = 0;
            }
          }
          break;
        case 60:
          _index = (short)(this.sht_box_space + Macro.FONTHEIGHT + 5);
          for (int i = 0; i < Pram.STR_SET_SWITCH.length; ++i) {
            if (DCanvas.getInstance().CurPressedY - 36 > _index * i && DCanvas.getInstance().CurPressedY - 36 < _index * (i + 1)) {
              if (this.bytSetWordMove != (byte)(i + this.bytSetWordY)) {
                this.bytSetWordMove = (byte) i;
                if (this.bytSetWordY > 0) {
                  this.bytSetWordMove += this.bytSetWordY;
                }
                this.bytSetBoxY = (byte) i;
                if (this.bytSetBoxY > 5) {
                  this.bytSetBoxY = 5;
                }
              } else if (this.bytSetWordMove == (byte)(i + this.bytSetWordY)) {
                this.keyRightEvent();
              }
            }
          }
          if (DCanvas.getInstance().IsPointerDown(this.sht_Triangle_L_x + (this.triangle_widht << 1), this.sht_Triangle_y, this.triangle_widht, Macro.SCREEN_HEIGHT - 30 - 50)) {
            this.keyLeftEvent();
          }
          if (DCanvas.getInstance().IsPointerDown(this.sht_Triangle_R_x - this.triangle_widht, this.sht_Triangle_y, this.triangle_widht << 2, Macro.SCREEN_HEIGHT - 30 - 50)) {
            this.keyRightEvent();
          }
          break;
        case 61:
          if (!this.isDrawSkillinfo) {
            pressX = this.tabStyleInstance.getTabFrameRect()[1] + 25;
            lineHeight = Macro.FONTHEIGHT;
            if (this.bytTitleMove == 2) {
              lineHeight = 25;
              if (UiSkin.enabled() && this.heavenRowY > 0) {
                pressX = this.heavenRowY;
                lineHeight = HEAVEN_ROW_H;
              }
            }
            _index = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH: this.shtMenuMoveLength) * lineHeight);
            if (DCanvas.getInstance().IsPointerDown(12, pressX, StringManager.getNewLineW(), _index - 2)) {
              _index = (short)((DCanvas.getInstance().CurPressedY - pressX) / lineHeight);
              this.shtOneMenuMove = _index;   // cham 1 lan la mo (ban cam ung)
              this.keyLeftSoftEvent();
            }
          }
        }
      }
    }
    if (DCanvas.getInstance().blnSpoolr && !UiSkin.enabled()) {   // APK: keo de cuon, khong con mui ten
      DCanvas.getInstance().blsTouchEvent = true;
      byte arrowhead_width = ScrollText.arrowhead_width;
      arrowhead_height = ScrollText.arrowhead_height;
      Topx = DCanvas.getInstance().shtSpoolrX;
      _index = DCanvas.getInstance().shtSpoolrSY;
      _keyNum = DCanvas.getInstance().shtSpoolrEY - DCanvas.getInstance().shtSpoolrSY;
      int areaW = arrowhead_width * 3;
      if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, _index - arrowhead_height, areaW, (_keyNum >> 1) + arrowhead_height)) {
        this.keyUpEvent();
      } else if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, _index + (_keyNum >> 1) - arrowhead_height, areaW, (_keyNum >> 1) + arrowhead_height)) {
        this.keyDwonEvent();
      } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, _index - arrowhead_height, areaW, (_keyNum >> 1) + arrowhead_height)) {
        this.keyUpEvent();
      } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, _index + (_keyNum >> 1) - arrowhead_height, areaW, (_keyNum >> 1) + arrowhead_height)) {
        this.keyDwonEvent();
      }
    }
  }

  private void getMenuFoucs() {
    if (this.touchPackModern()) {
      return;
    }
    int tempTab = this.tabStyleInstance.getTabCurrentIndex();
    if (!this.ChooseJewel) {
      this.rView.getViewCurrentIndexByPointer();
      this.tabStyleInstance.getTabCurrentIndexByPointer();
    }
    Param.getInstance().personalPackage.getTouch();
    if (Param.getInstance().personalPackage.getFocal()) {
      getInstance().setFocus(1);
    }
    if (this.tabStyleInstance.TabFocuse && !this.ChooseJewel && tempTab != this.tabStyleInstance.getTabCurrentIndex()) {
      getInstance().setFocus(2);
      this.bytTagMove = this.tabStyleInstance.getTabCurrentIndex();
      this.tagUseEvent();
    }
    if (this.rView.getViewFocal()) {
      this.bytTagMove = 0;
      getInstance().setFocus(0);
      this.rView.getViewCurrentIndexByPointer();
      this.rView.setViewFocal(true);
    }
  }

  public void keyLeftSoftEvent() {
    if (this.bytButtonType[1] != 100) {
      String[] _strprop = (String[]) null;
      byte weapID;
      int _pai;
      byte _pageType;
      Vector _v;
      short i;
      byte _num;
      int _taskid;
      String[] _temp;
      Vector skillList;
      TeamObject _to;
      byte indexPlaler;
      switch (this.bytMenuState) {
      case - 127 : StringManager.cutPage = 0;
        if (this.bytTwoMenuState == 0) {
          if (this.bytButtonType[1] == 12) {
            this.sendTaskHandle((byte) 0, (byte) 0);
            if (this.WordContent != null) {
              this.WordContent = null;
            }
            GameControl.getInstance().delUIbase(3);
            this._temp0 = null;
            this._temp1 = null;
            Param.getInstance().awardSelectPackage = null;
            Param.getInstance().awardMustPackage = null;
          } else if (this.bytButtonType[1] == 13) {
            byte moveIndex = 0;
            if (Param.getInstance().awardSelectPackage != null) {
              if (!Param.getInstance().awardSelectPackage.getFocal() && this._temp0 != null) {
                DCanvas.getInstance().addInformation("Chọn phần thưởng");
              } else {
                _pageType = Param.getInstance().awardSelectPackage.getCellBoxIndex();
                this.sendTaskHandle((byte) 1, _pageType);
                if (this.WordContent != null) {
                  this.WordContent = null;
                }
                GameControl.getInstance().delUIbase(3);
                this._temp0 = null;
                this._temp1 = null;
                Param.getInstance().awardSelectPackage = null;
                Param.getInstance().awardMustPackage = null;
              }
            } else {
              this.sendTaskHandle((byte) 1, moveIndex);
              if (this.WordContent != null) {
                this.WordContent = null;
              }
              GameControl.getInstance().delUIbase(3);
              this._temp0 = null;
              this._temp1 = null;
              Param.getInstance().awardSelectPackage = null;
              Param.getInstance().awardMustPackage = null;
            }
          } else if (this.bytButtonType[1] == 0) {
            if (this.WordContent != null) {
              this.WordContent = null;
            }
            this.bytTwoMenuState = 3;
            this.shtOneMenuMove = 0;
            this.shtOneMenuRoll = 0;
            this.addTaskImage((short) 0, false);
            this.setTaskPrizeInfo();
          } else if (this.bytButtonType[1] == 20) {
            if (GameUI.getInstance().blnFight) {
              DCanvas.getInstance().addInformation("Không thể dịch chuyển trong chiến đấu");
            } else {
              Param.getInstance().blnTaskType = false;
              _taskid = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).intId;
              int _targetid = ((TaskObject) Param.getInstance().vCommonList.elementAt(0)).intConditionId[this.shtOneMenuMove];
              DCanvas.getInstance().setNetLoad(true);
              NetParse.getInstance().setInitLoadingPre();
              NetSend.getInstance().sendTaskCarry_target(_taskid, _targetid);
              NetParse.getInstance().setInitLoading();
            }
          } else if (this.bytButtonType[1] == 4) {
            GameUI.getInstance().setTwoMenu(this.bytMenuState, new String[] {
              STRING_OPTION_ACCEPT_TASK
            },
            (byte) 5);
          }
        } else if (this.bytTwoMenuState == 3 && this.bytButtonType[1] == 13) {
          this.sendTaskHandle((byte) 1, (byte) this.shtOneMenuMove);
          GameControl.getInstance().delUIbase(3);
          this._temp0 = null;
          this._temp1 = null;
          Param.getInstance().awardSelectPackage = null;
          Param.getInstance().awardMustPackage = null;
        }
        break;
      case - 113 : case - 46 : GameUI.getInstance().setTwoMenu(this.bytMenuState, ((MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1)).strOption, (byte) 5);
        break;
      case - 91 : Integer npcIdInteger = (Integer) Param.getInstance().htAreaMapNpcIDList.elementAt(this.getOneMove());
        int npcId = npcIdInteger.intValue();
        Map.getInstance().intMapTransferNpcId = npcId;
        if (npcIdInteger != null) {
          if (Map.getInstance().shtMapId == GameUI.getInstance().shtMoveMapID) {
            ONpc npc = (ONpc) Param.getInstance().htRoleNPC.get(npcIdInteger);
            if (npc != null) {
              DebugFrame.getInstance().logIn("您就在本地图!");
              if (GameUI.getInstance().setAStar(npc.bytTileX, npc.bytTileY)) {
                GameUI.getInstance().cleanSmallMap();
              }
            } else {
              DebugFrame.getInstance().logIn("本地图中不存在该NPC!");
            }
          } else {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendAreaMapInfo((byte) 7, GameUI.getInstance().shtMoveMapID, Map.getInstance().bytCurAreaMapClanType, npcId);
          }
        }
        break;
      case - 83 : NetSend.getInstance().snedGmAppraise((byte) this.getOneMove());
        GameControl.getInstance().delUIbase(9);
        break;
      case - 82 : GameUI.getInstance().setMoveShortcutKeys(this.getMoveKey(this.getOneMove()));
        this.clearMoveKey();
        this.setBackSystem();
        break;
      case - 81 : this.setBackSystem();
        this.clearShortcut();
      case - 80 : default:
        break;
      case - 72 : switch (this.personalShopState) {
        case 0:
          if (Param.getInstance().hShopPackage != null && Param.getInstance().hShopPackage.containsKey(new Integer(this.personalShopSellPackage.getCellBoxIndex()))) {
            GameUI.getInstance().setTwoMenu(this.bytMenuState, new String[] {
              SHOP_MENU_BUY,
              SHOP_MENU_LOOK_PROPERTY
            },
            (byte) 5);
          }
          return;
        case 1:
        default:
          return;
        case 2:
          if (Param.getInstance().hPackage != null && Param.getInstance().hPackage.containsKey(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))) {
            GameUI.getInstance().setTwoMenu(this.bytMenuState, new String[] {
              SHOP_MENU_LOOK_PROPERTY
            },
            (byte) 5);
          }
          return;
        }
      case - 51 : if (Param.getInstance().Second_List != null) {
          _strprop = new String[Param.getInstance().Second_List.size()];
          for (_taskid = 0; _taskid < _strprop.length; ++_taskid) {
            _strprop[_taskid] = ((String[]) Param.getInstance().Second_List.elementAt(_taskid))[1];
          }
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case - 50 : if (Param.getInstance().PARTNER_relation == 0) {
          skillList = new Vector();
          skillList.addElement(STRING_OPTION_LOVER);
          skillList.addElement(STRING_OPTION_LOVEREXPLAIN);
          skillList.addElement(STRING_BACK);
          _strprop = new String[skillList.size()];
          for (i = 0; i < skillList.size(); ++i) {
            _strprop[i] = (String) skillList.elementAt(i);
          }
        } else if (Param.getInstance().partner.PARTNER_relation == 1) {
          skillList = new Vector();
          skillList.addElement(STRING_OPTION_SINGLE);
          skillList.addElement(STRING_OPTION_GIVEUPHAND);
          skillList.addElement(STRING_OPTION_TROOP_INVITE);
          skillList.addElement(STRING_BACK);
          _strprop = new String[skillList.size()];
          for (i = 0; i < skillList.size(); ++i) {
            _strprop[i] = (String) skillList.elementAt(i);
          }
        } else if (Param.getInstance().partner.PARTNER_relation == 2) {
          skillList = new Vector();
          skillList.addElement(STRING_OPTION_SINGLE);
          skillList.addElement(STRING_OPTION_TRANSMIT);
          skillList.addElement(STRING_OPTION_TROOP_INVITE);
          skillList.addElement(STRING_OPTINE_GIVEDIVORCE);
          _strprop = new String[skillList.size()];
          for (i = 0; i < skillList.size(); ++i) {
            _strprop[i] = (String) skillList.elementAt(i);
          }
        }
        GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        break;
      case - 49 : String _title = "";
        if (this.strsFunction[this.getOneMove() * 2].indexOf("Chưa sử dụng") == -1) {
          _title = this.strsFunction[this.getOneMove() * 2].substring(2);
        }
        FormDes.getInstance().setMacroChat(_title, this.strsFunction[this.getOneMove() * 2 + 1]);
        break;
      case - 48 : if (this.vTempVessel != null) {
          _pageType = this.getPageType();
          _v = new Vector();
          if (this.intRelation == 0) {
            if (Param.bytChatSubMasterNumCount[this.intRelation] == 0) {
              return;
            }
            indexPlaler = this.getMasterPlayerMove((byte) this.intRelation);
            if (this.intRelation >= 0) {
              _to = (TeamObject) this.vTempVessel.elementAt(indexPlaler);
              _v.addElement(STRING_OPTION_SEE);
              if (_to.blnIsOnLine) {
                _v.addElement(STRING_OPTION_SINGLE);
                _v.addElement(STRING_OPTION_TROOP_INVITE);
              }
              _v.addElement(STRING_OPTION_LIVE);
              _v.addElement(STRING_BACK);
            }
          } else if (this.intRelation == 1) {
            indexPlaler = this.getMasterPlayerMove((byte) this.intRelation);
            if (indexPlaler >= 0) {
              _to = (TeamObject) this.vTempVessel.elementAt(indexPlaler);
              if (ORPMe.ME.bytApprentice == 0) {
                _v.addElement(STRING_OPTION_SEE);
                if (_to.blnIsOnLine) {
                  _v.addElement(STRING_OPTION_SINGLE);
                  _v.addElement(STRING_OPTION_TROOP_INVITE);
                }
                _v.addElement(STRING_OPTION_GIVEUP);
                _v.addElement(STRING_BACK);
              } else if (ORPMe.ME.bytApprentice == 1) {
                _v.addElement(STRING_OPTION_SEE);
                if (_to.blnIsOnLine) {
                  _v.addElement(STRING_OPTION_SINGLE);
                  _v.addElement(STRING_OPTION_TROOP_INVITE);
                }
                _v.addElement(STRING_BACK);
              }
            }
          }
          if (_pageType == 2) {
            _v.addElement(STRING_OPTION_PDOWN);
          } else if (_pageType == 3) {
            _v.addElement(STRING_OPTION_PUP);
          } else if (_pageType == 4) {
            _v.addElement(STRING_OPTION_PUP);
            _v.addElement(STRING_OPTION_PDOWN);
          }
          _strprop = new String[_v.size()];
          for (i = 0; i < _v.size(); ++i) {
            _strprop[i] = (String) _v.elementAt(i);
          }
        }
        GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        break;
      case - 47 : GameUI.getInstance().setTwoMenu(this.bytMenuState, this.getNextMenuStr(((MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1)).strOption, "01245"), (byte) 5);
        break;
      case - 44 : if (this.bytButtonType[1] == 4) {
          GameUI.getInstance().setTwoMenu(this.bytMenuState, ((MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1)).strOption, (byte) 5);
        }
        break;
      case - 43 : _strprop = (String[]) null;
        switch (Macro.NPC_STEP_SELECT) {
        case 3:
        case 21:
        case 22:
        case 23:
        case 24:
        case 25:
          _strprop = new String[] {
            STRING_OPTION_STORAGE_INPUT,
            SHOP_MENU_LOOK_PROPERTY
          };
          break;
        case 10:
          _strprop = new String[] {
            STRING_OPTION_STORAGE_OUT,
            SHOP_MENU_LOOK_PROPERTY
          };
        }
        if (_strprop != null) {
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case - 39 : _strprop = (String[]) null;
        switch (Macro.NPC_STEP_SELECT) {
        case 2:
          if (Param.getInstance().npcShopBarPackage != null) {
            Param.getInstance().IndexNpcShopBarTabStyle = Param.getInstance().npcShopBarPackage.getCellBoxIndex();
          } else {
            Param.getInstance().IndexNpcShopBarTabStyle = 0;
          }
          if (this.blnBusinessMore) {
            _strprop = new String[] {
              STRING_OPTION_BUY_ONE,
              STRING_OPTION_BUY_MORE,
              SHOP_MENU_LOOK_PROPERTY
            };
          } else {
            _strprop = new String[] {
              STRING_OPTION_BUY_ONE,
              SHOP_MENU_LOOK_PROPERTY
            };
          }
          break;
        case 3:
          _strprop = new String[] {
            STRING_OPTION_SELL_ONE,
            SHOP_MENU_LOOK_PROPERTY
          };
        }
        if (_strprop != null) {
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case - 38 : if (Param.getInstance().vCommonList == null) {
          return;
        }
        GameUI var48 = GameUI.getInstance();
        byte var10001 = this.bytMenuState;
        String[] var10002 = new String[] {
          STRING_OPTION_SEE,
          null,
          null,
          null
        };
        GameUI.getInstance().getClass();
        var10002[1] = STRING_OPTION_FRIEND;
        var10002[2] = STRING_OPTION_TROOP_INVITE;
        var10002[3] = STRING_OPTION_GONGHUI;
        var48.setTwoMenu(var10001, var10002, (byte) 5);
        break;
      case - 37 : if (this.shtOneMenuMove != Param.getInstance().bytPetSaleType) {
          Param.getInstance().bytPetSaleType = (byte) this.shtOneMenuMove;
          NetSend.getInstance().sendPetHandle_Set();
          this.setButton(1, 100, 2);
        }
        break;
      case - 36 : if (Param.getInstance().vCommonList != null) {
          MailObject _mail = (MailObject) Param.getInstance().vCommonList.elementAt(this.getOneMove());
          if (_mail.bytType == 0) {
            _strprop = new String[] {
              STRING_OPTION_SEE,
              STRING_OPTION_WRITE,
              STRING_OPTION_DEL
            };
          } else {
            _strprop = new String[] {
              STRING_OPTION_SEE,
              STRING_OPTION_WRITE,
              STRING_OPTION_ANSWER,
              STRING_OPTION_DEL
            };
          }
        } else {
          _strprop = new String[] {
            STRING_OPTION_WRITE
          };
        }
        GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        break;
      case - 35 : this.updatePersonalShop((byte) 5);
        break;
      case - 33 : case - 32 : if (Param.getInstance().vCommonList != null) {
          _pageType = this.getPageType();
          TeamObject var47 = (TeamObject) Param.getInstance().vCommonList.elementAt(this.getOneMove());
          _v = new Vector();
          if (this.bytMenuState == -32) {
            _v.addElement(STRING_OPTION_ADD_SHIELD);
          } else {
            _v.addElement(STRING_OPTION_ADD_ENEMY);
          }
          _v.addElement(STRING_OPTION_DEL);
          if (_pageType == 2) {
            _v.addElement(STRING_OPTION_PDOWN);
          } else if (_pageType == 3) {
            _v.addElement(STRING_OPTION_PUP);
          } else if (_pageType == 4) {
            _v.addElement(STRING_OPTION_PUP);
            _v.addElement(STRING_OPTION_PDOWN);
          }
          _strprop = new String[_v.size()];
          for (i = 0; i < _v.size(); ++i) {
            _strprop[i] = (String) _v.elementAt(i);
          }
        } else if (this.bytMenuState == -32) {
          _strprop = new String[] {
            STRING_OPTION_ADD_SHIELD
          };
        } else {
          _strprop = new String[] {
            STRING_OPTION_ADD_ENEMY
          };
        }
        GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        break;
      case - 31 : if (Param.getInstance().vCommonList != null) {
          _pageType = this.getPageType();
          _to = (TeamObject) Param.getInstance().vCommonList.elementAt(this.getOneMove());
          _v = new Vector();
          _v.addElement(STRING_OPTION_SEE);
          _v.addElement(STRING_OPTION_ADD_FRIENDS);
          if (_to.blnIsOnLine) {
            _v.addElement(STRING_OPTION_SINGLE);
            _v.addElement(STRING_OPTION_TROOP_INVITE);
          }
          _v.addElement(STRING_OPTION_SEND_EMALL);
          _v.addElement(STRING_OPTION_DEL);
          if (_pageType == 2) {
            _v.addElement(STRING_OPTION_PDOWN);
          } else if (_pageType == 3) {
            _v.addElement(STRING_OPTION_PUP);
          } else if (_pageType == 4) {
            _v.addElement(STRING_OPTION_PUP);
            _v.addElement(STRING_OPTION_PDOWN);
          }
          _strprop = new String[_v.size()];
          for (i = 0; i < _v.size(); ++i) {
            _strprop[i] = (String) _v.elementAt(i);
          }
        } else {
          _strprop = new String[] {
            STRING_OPTION_ADD_FRIENDS
          };
        }
        GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        break;
      case - 25 : Macro.blnStart = !Macro.blnStart;
        if (Macro.blnStart) {
          Macro.hNetList.clear();
          Macro.netKey = -1;
          Macro.tatalDefyTime = 0L;
          Macro.upTime = 0L;
          Macro.downTime = 0L;
          Macro.missSum = 0;
          DCanvas.getInstance().setNetLoad(true);
          (new Thread() {
            public void run() {
              long tmpTime = System.currentTimeMillis();
              while (Macro.blnStart && Macro.netKey < Macro.numSend) {
                long startTime = System.currentTimeMillis();
                int _time = (int)(startTime - tmpTime);
                if (_time >= Macro.stepTime) {
                  tmpTime = System.currentTimeMillis();
                  NetSend.getInstance().sendHttpSocket();
                }
              }
            }
          }).start();
        } else {
          DCanvas.getInstance().setNetLoad(false);
          String tatal = "Kiểu kết nối:" + (Rms.blnSelectHttp ? "Kết nối HTTP\n": "\nKết nối SOCKET\n") + "Số lần gửi:" + Macro.netKey + "\n" + "Độ trễ TB:" + Macro.tatalDefyTime / (long)(Macro.netKey + 1 - (Macro.numSend - Macro.missSum)) + "ms\n" + "Số gói mất:" + (Macro.netKey - Macro.missSum + 1) + " lần";
          Macro.hNetList.put(new Integer(Macro.netKey), tatal);
        }
        break;
      case - 24 : GameControl.getInstance().delUIbase(3);
        GameControl.getInstance().CreateState((byte) 4);
        SystemMenuUI.getInstance().setState((byte) - 19);
        break;
      case - 22 : GameControl.getInstance().delUIbase(9);
        GameControl.getInstance().delUIbase(3);
        GameControl.getInstance().delUIbase(4);
        NetParse.getInstance().clearTwoRect();
        break;
      case - 20 : this.setState((byte) - 22, "Thương thành nạp tiền");
        String idnum = ((String[]) Param.getInstance().MALL_SHOW_LIST.elementAt(getInstance().getOneMove()))[0];
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendMallRecharge(Byte.parseByte(idnum), Param.getInstance().MALL_SHANGCHENG_SERIAL[0], Param.getInstance().MALL_SHANGCHENG_SERIAL[2], Integer.parseInt(Param.getInstance().MALL_SHANGCHENG_SERIAL[1]), Integer.parseInt(Param.getInstance().MALL_SHANGCHENG_SERIAL[2]), Param.getInstance().MALL_CARD_NUMBER, Param.getInstance().MALL_PASSWORD_NUMBER);
        break;
      case - 18 : FormDes.getInstance().showForm((byte) - 19);
        break;
      case - 16 : NetManager.message = null;
        String price = ((String[]) Param.getInstance().MALL_SHOW_LIST.elementAt(getInstance().getOneMove()))[4];
        String userid = "0";
        int intPrice = 0;
        if (price != null && !price.equals("")) {
          intPrice = Integer.parseInt(price);
        }
        if (Param.chinaMobileUserID != null) {
          userid = Param.chinaMobileUserID;
        }
        DCanvas.getInstance().setNetLoad(true);
        if (Param.getInstance().MALL_FOR_NAME != null && !Param.getInstance().MALL_FOR_NAME.equals("")) {
          NetSend.getInstance().sendMallOtherSerial(intPrice, Param.getInstance().MALL_FOR_NAME, Macro.VERSION, userid, 1);
        } else {
          NetSend.getInstance().sendMallSerial(intPrice, Macro.VERSION, userid, 1);
        }
        Param.getInstance().MALL_FOR_NAME = null;
        break;
      case - 15 : Param.getInstance();
        String[] select = (String[]) Param.MALL_EXTEND_LIST.elementAt(getInstance().getOneMove());
        byte packID = Byte.parseByte(select[1]);
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendUpdatePacket((byte) 0, packID);
        break;
      case - 11 : if (Param.getInstance().personalPackage != null && Param.getInstance().personalPackage.getFocal()) {
          if (this.bytButtonType[1] == 22) {
            Hashtable poHash = (Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex()));
            Param.getInstance().intMallNum = 1;
            _pai = ((PackageObject) poHash.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intPaiMaiPrice;
            if (Macro.FEE_POINT >= _pai) {
              this.mallShop();
            } else {
              DCanvas.getInstance().addInformation("Không đủ điểm");
            }
          } else {
            _strprop = new String[] {
              STRING_OPTION_BUY,
              STRING_OPTION_BUY_MORE
            };
            GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
          }
        }
        break;
      case - 10 : DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendShop_List(this.bytsHelpNumber[this.getOneMove()]);
        Param.getInstance().bytShopType = this.bytsHelpNumber[this.getOneMove()];
        this.bytTaskTempMove = (byte) this.shtOneMenuMove;
        this.bytTaskTempRoll = (byte) this.shtOneMenuRoll;
        this.setState((byte) - 11, this.strOneMenuOption[this.getOneMove()]);
        break;
      case - 7 : if (this.bytTitleMove == 3) {
          new FullInfo("Thuộc tính nhân vật", 16762434, this.bytMenuState);
          if (ORPMe.ME.strsBuff != null && !ORPMe.ME.strsBuff.equals("") && ORPMe.ME.intsBuff != null && ORPMe.ME.strsDeBuff != null && !ORPMe.ME.strsDeBuff.equals("") && ORPMe.ME.intsDeBuff != null) {
            if (this.getOneMove() <= this.getstrsBuffLeng) {
              FullInfo.getInstance().setFullRectMenu(ORPMe.ME.strsBuff[this.getOneMove()][1]);
            } else {
              _taskid = this.getOneMove() - this.getstrsBuffLeng;
              if (_taskid <= this.getstrsDeBuffLeng) {
                FullInfo.getInstance().setFullRectMenu(ORPMe.ME.strsDeBuff[this.getOneMove()][1]);
              }
            }
          } else if (ORPMe.ME.strsBuff != null && !ORPMe.ME.strsBuff.equals("") && ORPMe.ME.intsBuff != null) {
            if (this.getOneMove() <= this.getstrsBuffLeng) {
              FullInfo.getInstance().setFullRectMenu(ORPMe.ME.strsBuff[this.getOneMove()][1]);
            }
          } else if (ORPMe.ME.strsDeBuff != null && !ORPMe.ME.strsDeBuff.equals("") && ORPMe.ME.intsDeBuff != null && this.getOneMove() <= this.getstrsDeBuffLeng) {
            FullInfo.getInstance().setFullRectMenu(ORPMe.ME.strsDeBuff[this.getOneMove()][1]);
          }
        }
        break;
      case - 6 : if (Param.getInstance().hOtherPackageEquip != null && Param.getInstance().hOtherPackageEquip.containsKey(new Integer(this.rView.getViewCurrentIndex()))) {
          _strprop = new String[] {
            SHOP_MENU_LOOK_PROPERTY
          };
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case - 5 : _temp = (String[]) null;
        if (Param.getInstance().blnCrystal) {
          _temp = new String[] {
            STRING_OPTION_SEE
          };
        } else {
          _temp = new String[] {
            "Cường hóa",
            STRING_OPTION_SEE
          };
        }
        GameUI.getInstance().setTwoMenu(this.bytMenuState, _temp, (byte) 5);
        break;
      case 1:
        if (!Param.getInstance().blnNpcOptionWork) {
          return;
        }
        if (Param.getInstance().oSelectNpc != null) {
          Param.getInstance().bytPopRectStep = 0;
          _pageType = (byte) Param.getInstance().vMenuMemory.size();
          MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(_pageType - 1);
          int _id = _pageType == 1 ? _mo.intsOptionId[getInstance().getOneMove()] : _mo.intOptionId;
          if (_id == 800001) {
            FormDes.getInstance().bytTypeMail = 2;
            FormDes.getInstance().showForm((byte) - 42);
          } else {
            NetSend.getInstance().sendNpcMoveOption((byte) this.shtOneMenuMove, (byte) this.shtOneMenuRoll, 0);
          }
        } else {
          switch (Param.getInstance().bSelectTask.bytTaskType) {
          case 0:
            GameControl.getInstance().delUIbase(3);
            NetSend.getInstance().sendUnlockEvent(Param.getInstance().bSelectTask.intUserId);
            return;
          case 1:
            GameControl.getInstance().delUIbase(3);
            NetSend.getInstance().sendUnlockEvent2(Param.getInstance().bSelectTask.intUserId);
          }
        }
        break;
      case 9:
        if (this.bytMoveType == 2) {
          _strprop = new String[] {
            STRING_PUT_GOODS,
            STRING_SEE_GOODS
          };
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 10);
        } else if (this.bytMoveType == 0) {
          _strprop = new String[] {
            STRING_SEE_GOODS
          };
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 10);
        }
        break;
      case 10:
        if (this.bytButtonType[1] == 4) {
          if (Param.getInstance().bytPropBagType == 0) {
            if (this.bytMoveType == 1) {
              _strprop = new String[] {
                STRING_OPTION_SEE_KIND,
                STRING_OPTION_ARM,
                STRING_OPTION_STILETTO,
                STRING_OPTION_INLAY,
                STRING_OPTION_EXTRACT,
                STRING_OPTION_MOVE,
                STRING_OPTION_DICE,
                STRING_BACK
              };
            } else if (this.bytMoveType == 0) {
              _strprop = new String[] {
                STRING_OPTION_SEE_KIND,
                STRING_OPTION_UNLOAD,
                STRING_BACK
              };
            }
          } else {
            _strprop = new String[] {
              SRTING_OPTION_ADD_GOODS,
              STRING_OPTION_SEE_DETAILS
            };
          }
          if (this.bytMoveType != 2) {
            GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
          }
        }
        break;
      case 11:
        if (StrengthenState == 1) {
          if (this.ErgodicArray(this.inlayHole.getCellBoxIndex())) {
            this.bytTagMove = 4;
            this.ChooseJewel = true;
            Param.getInstance().HoleIndex = this.inlayHole.getCellBoxIndex();
            this.setState((byte) 39, "Đặc thù vật phẩm");
          } else {
            DCanvas.getInstance().addInformation("Chỉ có thể khảm lỗ trống, vui lòng chọn lại");
          }
        } else if (StrengthenState == 2) {
          if (this.ErgodicArray(this.inlayHole.getCellBoxIndex())) {
            weapID = (byte) Param.getInstance().InlayIndex;
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendStrengthen(weapID, (byte) 2, 0, this.inlayHole.getCellBoxIndex());
          } else {
            DCanvas.getInstance().addInformation("Chỉ có lỗ đã khảm mới có thể gỡ！");
          }
        }
        break;
      case 21:
      case 22:
      case 33:
        int _id = 0;
        if (!this.blnTab) {
          if (this.blnTabPet) {
            _id = ((PackageObject) ORPMe.ME.hPackagePet.get(new Integer(this.getPropRectMove()))).petKey;
          } else {
            _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(this.getPropRectMove()))).petKey;
          }
        }
        if (ORPMe.ME.intPetId == _id) {
          _strprop = new String[] {
            "Thu hồi sủng vật"
          };
        } else {
          _strprop = new String[] {
            "Triệu hoán sủng vật"
          };
        }
        if (this.bytMoveType == 0 && (PackageObject) ORPMe.ME.hPackagePet.get(new Integer(this.bytRoleMove - 8)) != null) {
          _strprop = new String[] {
            "Sủng vật thu hồi",
            "Sủng vật chiến đấu"
          };
        }
        if (this.bytMoveType != 2) {
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case 31:
        weapID = (byte) Param.getInstance().vMenuMemory.size();
        if (Param.getInstance().hPackage != null && (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex())) != null) {
          if (this.strOneTitlestr.indexOf("存") == -1 && this.strOneTitlestr.indexOf("") == -1 && this.strOneTitlestr.indexOf("售") == -1 && ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).bytIsBind != 0) {
            DCanvas.getInstance().addInformation(STRING_CUE_NODEAL);
          } else {
            _strprop = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(weapID - 1)).strOption;
            GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
          }
        }
        if (this.bytMailSubtabIndex == 3) {
          _strprop = new String[] {
            STR_OPTION_MIAL_SEND
          };
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case 34:
        if (Param.getInstance().vCommonList != null) {
          _to = (TeamObject) Param.getInstance().vCommonList.elementAt(this.getOneMove());
          boolean _bln = _to.strName.equals(ORPMe.ME.strNickName);
          if (ORPMe.ME.bytOfficialRank == 3 || ORPMe.ME.bytOfficialRank == 2 || ORPMe.ME.bytOfficialRank == 1) {
            _v = new Vector();
            if (!_bln) {
              _v.addElement(STRING_OPTION_SEE);
              _v.addElement(STRING_OPTION_GONGHUI);
              if (_to.blnIsOnLine) {
                _v.addElement(STRING_OPTION_SINGLE);
                _v.addElement(STRING_OPTION_TROOP_INVITE);
              }
              _v.addElement(STRING_OPTION_FRIEND);
              _v.addElement(STRING_OPTION_ADD_HEIMING);
              _v.addElement(STRING_OPTION_MANAGE);
              _v.addElement(STRING_OPTION_INFROMATION);
              if (ORPMe.ME.bytOfficialRank != 3) {
                _v.addElement(STRING_OPINT_EXIT);
              }
              _strprop = new String[_v.size()];
              for (i = 0; i < _v.size(); ++i) {
                _strprop[i] = (String) _v.elementAt(i);
              }
            } else {
              _v.addElement(STRING_OPTION_GONGHUI);
              _v.addElement(STRING_OPTION_MANAGE);
              _v.addElement(STRING_OPTION_INFROMATION);
              if (ORPMe.ME.bytOfficialRank == 2 || ORPMe.ME.bytOfficialRank == 1) {
                _v.addElement(STRING_OPINT_EXIT);
              }
              _strprop = new String[_v.size()];
              for (i = 0; i < _v.size(); ++i) {
                _strprop[i] = (String) _v.elementAt(i);
              }
            }
          }
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case 35:
        if (ORPMe.ME.bytTeamRank == 0) {
          _strprop = new String[] {
            STRING_OPTION_TROOP_INVITE
          };
        } else if (ORPMe.ME.bytTeamRank == 1) {
          _pageType = this.getTeamPlayerMove(this.bytChatTeam);
          if (_pageType >= 0) {
            _to = (TeamObject) Param.getInstance().vTeam.elementAt(_pageType);
            if (!_to.strName.equals(ORPMe.ME.strNickName) && _to.blnIsOnLine) {
              _strprop = new String[] {
                STRING_OPTION_SEE,
                STRING_OPTION_SEVER_TROOP
              };
            } else {
              _strprop = new String[] {
                STRING_OPTION_SEVER_TROOP
              };
            }
          }
        } else if (ORPMe.ME.bytTeamRank == 2) {
          _pageType = this.getTeamPlayerMove(this.bytChatTeam);
          if (_pageType >= 0) {
            _to = (TeamObject) Param.getInstance().vTeam.elementAt(_pageType);
            if (_to.strName.equals(ORPMe.ME.strNickName)) {
              _strprop = new String[] {
                STRING_OPTION_TROOP_INVITE,
                STRING_OPTION_SEVER_TROOP
              };
            } else if (_to.bytTroopRank != 3 && _to.bytTroopRank != 2) {
              if (!_to.blnIsOnLine) {
                _strprop = new String[] {
                  STRING_OPTION_TROOP_PLACE,
                  STRING_OPTION_DEL_MEMBER,
                  STRING_OPTION_SEVER_TROOP
                };
              } else {
                _strprop = new String[] {
                  STRING_OPTION_SEE,
                  STRING_OPTION_SINGLE,
                  STRING_OPTION_FRIEND,
                  STRING_OPTION_DEL_MEMBER
                };
              }
            } else if (!_to.blnIsOnLine) {
              _strprop = new String[] {
                STRING_OPTION_TROOP_PLACE,
                STRING_OPTION_SEVER_TROOP
              };
            } else {
              _strprop = new String[] {
                STRING_OPTION_SEE,
                STRING_OPTION_FRIEND
              };
            }
          }
        } else if (ORPMe.ME.bytTeamRank == 3) {
          _pageType = this.getTeamPlayerMove(this.bytChatTeam);
          if (_pageType >= 0) {
            _to = (TeamObject) Param.getInstance().vTeam.elementAt(_pageType);
            if (_to.strName.equals(ORPMe.ME.strNickName)) {
              _strprop = new String[] {
                STRING_OPTION_TROOP_INVITE,
                STRING_OPTION_TROOP_PLACE,
                STRING_OPTION_SEVER_TROOP
              };
            } else if (_to.bytTroopRank == 2) {
              if (!_to.blnIsOnLine) {
                _strprop = new String[] {
                  STRING_OPTION_CANCEL_AIDE,
                  STRING_OPTION_TROOP_PLACE,
                  STRING_OPTION_DEL_MEMBER
                };
              } else {
                _strprop = new String[] {
                  STRING_OPTION_SEE,
                  STRING_OPTION_SINGLE,
                  STRING_OPTION_FRIEND,
                  STRING_OPTION_TROOP_PLACE,
                  STRING_OPTION_CANCEL_AIDE,
                  STRING_OPTION_CESSION_CAPTAIN,
                  STRING_OPTION_DEL_MEMBER
                };
              }
            } else if (!_to.blnIsOnLine) {
              _strprop = new String[] {
                "Bổ nhiệm trợ thủ",
                STRING_OPTION_TROOP_PLACE,
                STRING_OPTION_DEL_MEMBER,
                STRING_OPTION_SEVER_TROOP
              };
            } else {
              _strprop = new String[] {
                STRING_OPTION_SEE,
                STRING_OPTION_SINGLE,
                STRING_OPTION_FRIEND,
                STRING_OPTION_TROOP_PLACE,
                "Bổ nhiệm trợ thủ",
                STRING_OPTION_CESSION_CAPTAIN,
                STRING_OPTION_DEL_MEMBER
              };
            }
          }
        }
        GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        break;
      case 36:
        if (Param.getInstance().bytPropBagType == 0) {
          _num = 0;
          if (Param.getInstance().packageBoxMaxNum < PackageBox.BAG_MAX) {
            _num = 1;
          }
          if (Param.getInstance().hPackage != null && !Param.getInstance().hPackage.isEmpty()) {
            if ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex())) != null) {
              _strprop = new String[5 + _num];
              _strprop[0] = STRING_OPTION_SEE_KIND;
              _strprop[1] = STRING_OPTION_USE;
              _strprop[2] = STRING_OPTION_KEY;
              _strprop[3] = STRING_OPTION_MOVE;
              _strprop[4] = STRING_OPTION_DICE;
              _strprop[5] = STRING_BACK;
            } else {
              _strprop = new String[1 + _num];
              _strprop[0] = STRING_OPTION_SORT;
            }
          } else if (_num == 1) {
            _strprop = new String[1];
          }
        } else {
          _strprop = new String[] {
            SRTING_OPTION_ADD_GOODS,
            STRING_OPTION_SEE_DETAILS
          };
        }
        if (this.bytMoveType != 2) {
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case 37:
      case 38:
        if (Param.getInstance().bytPropBagType == 0) {
          _num = 0;
          if (Param.getInstance().packageBoxMaxNum < PackageBox.BAG_MAX) {
            _num = 1;
          }
          if (Param.getInstance().hPackage != null && !Param.getInstance().hPackage.isEmpty()) {
            if ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex())) != null) {
              _strprop = new String[4 + _num];
              _strprop[0] = STRING_OPTION_SEE_KIND;
              _strprop[1] = STRING_OPTION_USE;
              _strprop[2] = STRING_OPTION_MOVE;
              _strprop[3] = STRING_OPTION_DICE;
              _strprop[4] = STRING_BACK;
            } else {
              _strprop = new String[1 + _num];
              _strprop[0] = STRING_OPTION_SORT;
            }
          } else if (_num == 1) {
            _strprop = new String[1];
          }
        } else {
          _strprop = new String[] {
            SRTING_OPTION_ADD_GOODS,
            STRING_OPTION_SEE_DETAILS
          };
        }
        if (this.bytMoveType != 2) {
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case 39:
        if (this.ChooseJewel) {
          Param.getInstance();
          if (!Param.ASKING_ONCE) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendTimeAaking();
            return;
          }
          weapID = (byte) Param.getInstance().InlayIndex;
          _pai = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
          int chooseHole = getInstance().inlayHole.getCellBoxIndex();
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendStrengthen(weapID, (byte) 3, _pai, (byte) chooseHole);
        } else {
          if (Param.getInstance().bytPropBagType == 0) {
            _num = 0;
            if (Param.getInstance().packageBoxMaxNum < PackageBox.BAG_MAX) {
              _num = 1;
            }
            if (Param.getInstance().hPackage != null && !Param.getInstance().hPackage.isEmpty()) {
              PackageObject po = (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
              if (po != null) {
                if (po.blnUse) {
                  _strprop = new String[5 + _num];
                  _strprop[0] = STRING_OPTION_SEE_KIND;
                  _strprop[1] = STRING_OPTION_USE;
                  _strprop[2] = STRING_OPTION_KEY;
                  _strprop[3] = STRING_OPTION_MOVE;
                  _strprop[4] = STRING_OPTION_DICE;
                  _strprop[5] = STRING_BACK;
                } else {
                  _strprop = new String[4 + _num];
                  _strprop[0] = STRING_OPTION_SEE_KIND;
                  _strprop[1] = STRING_OPTION_KEY;
                  _strprop[2] = STRING_OPTION_MOVE;
                  _strprop[3] = STRING_OPTION_DICE;
                  _strprop[4] = STRING_BACK;
                }
              } else {
                _strprop = new String[1 + _num];
                _strprop[0] = STRING_OPTION_SORT;
              }
            } else if (_num == 1) {
              _strprop = new String[1];
            }
          } else {
            _strprop = new String[] {
              SRTING_OPTION_ADD_GOODS,
              STRING_OPTION_SEE_DETAILS
            };
          }
          if (this.bytMoveType != 2) {
            GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
          }
        }
        break;
      case 42:
        byte var10000;
        if (this.shtOneMenuMove == -1) {
          var10000 = Param.getInstance().bytChatNoteType;
          Param.getInstance().getClass();
          if (var10000 == 8) {
            if (Param.getInstance().vChatFightNote != null) {
              _strprop = new String[] {
                STRING_OPTION_CLEARSMS
              };
            }
          } else {
            var10000 = Param.getInstance().bytChatNoteType;
            Param.getInstance().getClass();
            if (var10000 == 7) {
              if (Param.getInstance().vSystemNote != null) {
                _strprop = new String[] {
                  STRING_OPTION_CLEARSMS
                };
              }
            } else {
              var10000 = Param.getInstance().bytChatNoteType;
              Param.getInstance().getClass();
              if (var10000 == 0) {
                if (Param.getInstance().vChatNote != null) {
                  _strprop = new String[] {
                    STRING_OPTION_CLEARSMS
                  };
                }
              } else {
                var10000 = Param.getInstance().bytChatNoteType;
                Param.getInstance().getClass();
                if (var10000 == 4) {
                  if (ORPMe.ME.strConsortia.length() > 0) {
                    _strprop = new String[] {
                      STRING_OPTION_CHANNEL
                    };
                  }
                } else {
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 5) {
                    if (ORPMe.ME.bytTeamRank > 0) {
                      _strprop = new String[] {
                        STRING_OPTION_CHANNEL
                      };
                    }
                  } else {
                    _strprop = new String[] {
                      STRING_OPTION_CHANNEL
                    };
                  }
                }
              }
            }
          }
          if (_strprop != null) {
            GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
          }
        } else {
          var10000 = Param.getInstance().bytChatNoteType;
          Param.getInstance().getClass();
          String[] var46;
          if (var10000 == 0) {
            if (Param.getInstance().vChatNote != null && (Param.getInstance().vChatNote == null || !((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(this.getOneMove())).elementAt(0)).name.equals(ORPMe.ME.strNickName))) {
              if (((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(this.getOneMove())).elementAt(0)).channel == 11) {
                _strprop = new String[] {
                  STRING_OPTION_REPLY,
                  STRING_OPTION_TALK
                };
              } else {
                var46 = new String[] {
                  STRING_OPTION_SINGLE,
                  STRING_OPTION_CHANNEL,
                  STRING_OPTION_SEE,
                  null,
                  null,
                  null,
                  null,
                  null,
                  null
                };
                GameUI.getInstance().getClass();
                var46[3] = STRING_OPTION_FRIEND;
                var46[4] = STRING_OPTION_TROOP_INVITE;
                var46[5] = STRING_OPTION_SEND_EMALL;
                var46[6] = STRING_OPTION_ADD_HEIMING;
                var46[7] = STRING_OPTIOM_ADD_CHOUREN;
                var46[8] = STRING_OPTION_CLEARSMS;
                _strprop = var46;
                if (ORPMe.ME.bytOfficialRank >= 2) {
                  _temp = _strprop;
                  _strprop = new String[_strprop.length + 1];
                  System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                  _strprop[_temp.length] = STRING_OPTION_GONGHUI;
                }
              }
            } else {
              _strprop = new String[] {
                STRING_OPTION_CHANNEL,
                STRING_OPTION_CLEARSMS
              };
            }
            if (Param.getInstance().vChatNote != null && ((ChatContent)((Vector) Param.getInstance().vChatNote.elementAt(this.getOneMove())).elementAt(0)).strsContent != null) {
              _temp = _strprop;
              _strprop = new String[_strprop.length + 1];
              System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
              _strprop[_temp.length] = STRING_OPTION_GOODS_SEE;
            }
          } else {
            var10000 = Param.getInstance().bytChatNoteType;
            Param.getInstance().getClass();
            if (var10000 == 2) {
              if (Param.getInstance().vChatRaceNote == null || Param.getInstance().vChatRaceNote != null && ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(this.getOneMove())).elementAt(0)).name.equals(ORPMe.ME.strNickName)) {
                _strprop = new String[] {
                  STRING_OPTION_CHANNEL,
                  STRING_OPTION_CLEARSMS
                };
              } else if (((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(this.getOneMove())).elementAt(0)).channel == 11) {
                _strprop = new String[] {
                  STRING_OPTION_REPLY,
                  STRING_OPTION_TALK
                };
              } else {
                var46 = new String[] {
                  STRING_OPTION_SINGLE,
                  STRING_OPTION_CHANNEL,
                  STRING_OPTION_SEE,
                  null,
                  null,
                  null,
                  null,
                  null,
                  null
                };
                GameUI.getInstance().getClass();
                var46[3] = STRING_OPTION_FRIEND;
                var46[4] = STRING_OPTION_TROOP_INVITE;
                var46[5] = STRING_OPTION_SEND_EMALL;
                var46[6] = STRING_OPTION_ADD_HEIMING;
                var46[7] = STRING_OPTIOM_ADD_CHOUREN;
                var46[8] = STRING_OPTION_CLEARSMS;
                _strprop = var46;
                if (ORPMe.ME.bytOfficialRank >= 2) {
                  _temp = _strprop;
                  _strprop = new String[_strprop.length + 1];
                  System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                  _strprop[_temp.length] = STRING_OPTION_GONGHUI;
                }
              }
              if (Param.getInstance().vChatRaceNote != null && ((ChatContent)((Vector) Param.getInstance().vChatRaceNote.elementAt(this.getOneMove())).elementAt(0)).strsContent != null) {
                _temp = _strprop;
                _strprop = new String[_strprop.length + 1];
                System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                _strprop[_temp.length] = STRING_OPTION_GOODS_SEE;
              }
            } else {
              var10000 = Param.getInstance().bytChatNoteType;
              Param.getInstance().getClass();
              if (var10000 == 6) {
                if (Param.getInstance().vChatSingleNote == null || Param.getInstance().vChatSingleNote != null && ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(this.getOneMove())).elementAt(0)).name.equals(ORPMe.ME.strNickName)) {
                  _strprop = new String[] {
                    STRING_OPTION_CHANNEL
                  };
                } else if (((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(this.getOneMove())).elementAt(0)).channel == 11) {
                  _strprop = new String[] {
                    STRING_OPTION_REPLY,
                    STRING_OPTION_TALK
                  };
                } else {
                  var46 = new String[] {
                    STRING_OPTION_SEE,
                    STRING_OPTION_CHANNEL,
                    STRING_OPTION_SINGLE,
                    null,
                    null,
                    null
                  };
                  GameUI.getInstance().getClass();
                  var46[3] = STRING_OPTION_FRIEND;
                  var46[4] = STRING_OPTION_TROOP_INVITE;
                  var46[5] = STRING_OPTION_ADD_HEIMING;
                  _strprop = var46;
                  if (ORPMe.ME.bytOfficialRank >= 2) {
                    _temp = _strprop;
                    _strprop = new String[_strprop.length + 1];
                    System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                    _strprop[_temp.length] = STRING_OPTION_GONGHUI;
                  }
                }
                if (Param.getInstance().vChatSingleNote != null && ((ChatContent)((Vector) Param.getInstance().vChatSingleNote.elementAt(this.getOneMove())).elementAt(0)).strsContent != null) {
                  _temp = _strprop;
                  _strprop = new String[_strprop.length + 1];
                  System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                  _strprop[_temp.length] = STRING_OPTION_GOODS_SEE;
                }
              } else {
                var10000 = Param.getInstance().bytChatNoteType;
                Param.getInstance().getClass();
                if (var10000 == 4) {
                  if (Param.getInstance().vChatConsortianNote == null || Param.getInstance().vChatConsortianNote != null && ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(this.getOneMove())).elementAt(0)).name.equals(ORPMe.ME.strNickName)) {
                    _strprop = new String[] {
                      STRING_OPTION_CLEARSMS
                    };
                  } else {
                    var46 = new String[] {
                      STRING_OPTION_SINGLE,
                      STRING_OPTION_SEE,
                      null,
                      null,
                      null,
                      null,
                      null,
                      null
                    };
                    GameUI.getInstance().getClass();
                    var46[2] = STRING_OPTION_FRIEND;
                    var46[3] = STRING_OPTION_TROOP_INVITE;
                    var46[4] = STRING_OPTION_SEND_EMALL;
                    var46[5] = STRING_OPTION_ADD_HEIMING;
                    var46[6] = STRING_OPTIOM_ADD_CHOUREN;
                    var46[7] = STRING_OPTION_CLEARSMS;
                    _strprop = var46;
                    if (ORPMe.ME.bytOfficialRank > 0) {
                      _temp = _strprop;
                      _strprop = new String[_strprop.length + 1];
                      System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                      _strprop[_temp.length] = STRING_OPTION_CHANNEL;
                    }
                  }
                  if (Param.getInstance().vChatConsortianNote != null && ((ChatContent)((Vector) Param.getInstance().vChatConsortianNote.elementAt(this.getOneMove())).elementAt(0)).strsContent != null) {
                    _temp = _strprop;
                    _strprop = new String[_strprop.length + 1];
                    System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                    _strprop[_temp.length] = STRING_OPTION_GOODS_SEE;
                  }
                } else {
                  var10000 = Param.getInstance().bytChatNoteType;
                  Param.getInstance().getClass();
                  if (var10000 == 5) {
                    if (Param.getInstance().vChatTeamNote != null && (Param.getInstance().vChatTeamNote == null || !((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(this.getOneMove())).elementAt(0)).name.equals(ORPMe.ME.strNickName))) {
                      var46 = new String[] {
                        STRING_OPTION_SINGLE,
                        STRING_OPTION_SEE,
                        null,
                        null,
                        null,
                        null,
                        null
                      };
                      GameUI.getInstance().getClass();
                      var46[2] = STRING_OPTION_FRIEND;
                      var46[3] = STRING_OPTION_SEND_EMALL;
                      var46[4] = STRING_OPTION_ADD_HEIMING;
                      var46[5] = STRING_OPTIOM_ADD_CHOUREN;
                      var46[6] = STRING_OPTION_CLEARSMS;
                      _strprop = var46;
                      if (ORPMe.ME.bytTeamRank > 0) {
                        _temp = _strprop;
                        _strprop = new String[_strprop.length + 1];
                        System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                        _strprop[_temp.length] = STRING_OPTION_CHANNEL;
                      }
                    } else {
                      _strprop = new String[] {
                        STRING_OPTION_CLEARSMS
                      };
                    }
                    if (Param.getInstance().vChatTeamNote != null && ((ChatContent)((Vector) Param.getInstance().vChatTeamNote.elementAt(this.getOneMove())).elementAt(0)).strsContent != null) {
                      _temp = _strprop;
                      _strprop = new String[_strprop.length + 1];
                      System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                      _strprop[_temp.length] = STRING_OPTION_GOODS_SEE;
                    }
                  } else {
                    var10000 = Param.getInstance().bytChatNoteType;
                    Param.getInstance().getClass();
                    if (var10000 == 1) {
                      if (Param.getInstance().vChatWordNote != null && (Param.getInstance().vChatWordNote == null || !((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(this.getOneMove())).elementAt(0)).name.equals(ORPMe.ME.strNickName))) {
                        if (((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(this.getOneMove())).elementAt(0)).channel == 11) {
                          _strprop = new String[] {
                            STRING_OPTION_REPLY,
                            STRING_OPTION_TALK
                          };
                        } else {
                          var46 = new String[] {
                            STRING_OPTION_SINGLE,
                            STRING_OPTION_CHANNEL,
                            STRING_OPTION_SEE,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null
                          };
                          GameUI.getInstance().getClass();
                          var46[3] = STRING_OPTION_FRIEND;
                          var46[4] = STRING_OPTION_TROOP_INVITE;
                          var46[5] = STRING_OPTION_SEND_EMALL;
                          var46[6] = STRING_OPTION_ADD_HEIMING;
                          var46[7] = STRING_OPTIOM_ADD_CHOUREN;
                          var46[8] = STRING_OPTION_CLEARSMS;
                          _strprop = var46;
                          if (ORPMe.ME.bytOfficialRank >= 2) {
                            _temp = _strprop;
                            _strprop = new String[_strprop.length + 1];
                            System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                            _strprop[_temp.length] = STRING_OPTION_GONGHUI;
                          }
                        }
                      } else {
                        _strprop = new String[] {
                          STRING_OPTION_CHANNEL,
                          STRING_OPTION_CLEARSMS
                        };
                      }
                      if (Param.getInstance().vChatWordNote != null && ((ChatContent)((Vector) Param.getInstance().vChatWordNote.elementAt(this.getOneMove())).elementAt(0)).strsContent != null) {
                        _temp = _strprop;
                        _strprop = new String[_strprop.length + 1];
                        System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                        _strprop[_temp.length] = STRING_OPTION_GOODS_SEE;
                      }
                    } else {
                      var10000 = Param.getInstance().bytChatNoteType;
                      Param.getInstance().getClass();
                      if (var10000 != 3) {
                        var10000 = Param.getInstance().bytChatNoteType;
                        Param.getInstance().getClass();
                        if (var10000 == 8) {
                          _strprop = new String[] {
                            STRING_OPTION_CLEARSMS
                          };
                        } else {
                          var10000 = Param.getInstance().bytChatNoteType;
                          Param.getInstance().getClass();
                          if (var10000 == 7) {
                            _strprop = new String[] {
                              STRING_OPTION_CLEARSMS
                            };
                          }
                        }
                      } else {
                        if (Param.getInstance().vChatMapNote != null && (Param.getInstance().vChatMapNote == null || !((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(this.getOneMove())).elementAt(0)).name.equals(ORPMe.ME.strNickName))) {
                          if (((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(this.getOneMove())).elementAt(0)).channel == 11) {
                            _strprop = new String[] {
                              STRING_OPTION_REPLY,
                              STRING_OPTION_TALK
                            };
                          } else {
                            var46 = new String[] {
                              STRING_OPTION_SINGLE,
                              STRING_OPTION_CHANNEL,
                              STRING_OPTION_SEE,
                              null,
                              null,
                              null,
                              null,
                              null,
                              null
                            };
                            GameUI.getInstance().getClass();
                            var46[3] = STRING_OPTION_FRIEND;
                            var46[4] = STRING_OPTION_TROOP_INVITE;
                            var46[5] = STRING_OPTION_SEND_EMALL;
                            var46[6] = STRING_OPTION_ADD_HEIMING;
                            var46[7] = STRING_OPTIOM_ADD_CHOUREN;
                            var46[8] = STRING_OPTION_CLEARSMS;
                            _strprop = var46;
                            if (ORPMe.ME.bytOfficialRank >= 2) {
                              _temp = _strprop;
                              _strprop = new String[_strprop.length + 1];
                              System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                              _strprop[_temp.length] = STRING_OPTION_GONGHUI;
                            }
                          }
                        } else {
                          _strprop = new String[] {
                            STRING_OPTION_CHANNEL,
                            STRING_OPTION_CLEARSMS
                          };
                        }
                        if (Param.getInstance().vChatMapNote != null && ((ChatContent)((Vector) Param.getInstance().vChatMapNote.elementAt(this.getOneMove())).elementAt(0)).strsContent != null) {
                          _temp = _strprop;
                          _strprop = new String[_strprop.length + 1];
                          System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
                          _strprop[_temp.length] = STRING_OPTION_GOODS_SEE;
                        }
                      }
                    }
                  }
                }
              }
            }
          }
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case 58:
        if ((PackageObject) Param.getInstance().hPackage.get(new Integer(this.getPropRectMove())) != null && this.bytMoveType == 1) {
          _strprop = new String[] {
            "Sử dụng",
            "Vứt bỏ",
            "Quay lại"
          };
        } else if ((PackageObject) Param.getInstance().hPetPackEquip.get(new Integer(this.getPropRectMove())) != null && this.bytMoveType == 0) {
          _strprop = new String[] {
            "Gỡ xuống",
            STRING_OPTION_COMPARE,
            "Quay lại"
          };
        }
        GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        break;
      case 60:
        _pageType = (byte)(this.setData[0] - 1);
        byte iis1 = (byte)(this.setData[1] - 1);
        indexPlaler = (byte)(this.setData[2] - 1);
        byte iis3 = (byte)(this.setData[3] - 1);
        byte iis4 = (byte)(this.setData[4] - 1);
        byte iis5 = (byte)(this.setData[5] - 1);
        byte iis6 = (byte)(this.setData[6] - 1);
        Rms.saveSet(_pageType, iis1, indexPlaler, iis3, iis4, iis5, iis6);
        this.setBackSystem();
        Param.getInstance().IntRgbColor = null;
        Param.getInstance().shtSettingData = null;
        break;
      case 61:
        if (this.bytTitleMove != 0 && this.bytTitleMove != 1) {
          if (this.bytTitleMove == 2 && !this.isDrawSkillinfo && Param.getInstance().vSkillBook != null && !Param.getInstance().vSkillBook.isEmpty()) {
            PackageObject bookTmp = (PackageObject) Param.getInstance().vSkillBook.elementAt(this.getOneMove());
            if (bookTmp != null) {
              if (bookTmp.intId == 0) {
                GameUI.getInstance().setTwoMenu(this.bytMenuState, new String[] {
                  STRING_OPTION_INLAY_BOOK
                },
                (byte) 5);
              } else {
                GameUI.getInstance().setTwoMenu(this.bytMenuState, new String[] {
                  STRING_OPTION_INLAY_BOOK,
                  STRING_OPTION_SEE
                },
                (byte) 5);
              }
            }
          }
        } else {
          skillList = Param.getInstance().vSkillOccupationBefore;
          if (this.bytTitleMove == 1) {
            skillList = Param.getInstance().vSkillOccupationLater;
          }
          if (this.isDrawSkillinfo) {
            if (ORPMe.ME.skillPoints < ((SkillObject) skillList.elementAt(getInstance().getOneMove())).bytNeedPoints) {
              DCanvas.getInstance().addInformation("Không đủ điểm kỹ năng");
            }
            if (ORPMe.Gold < ((SkillObject) skillList.elementAt(getInstance().getOneMove())).intNeedMoney) {
              DCanvas.getInstance().addInformation("Không đủ sò");
            } else {
              GameControl.getInstance().CreateState((byte) 7);
              DialogUI.getInstance().setDialog((byte) 19, "Thăng cấp kỹ năng này tiêu hao " + ((SkillObject) skillList.elementAt(getInstance().getOneMove())).bytNeedPoints + " điểm kỹ năng," + "và " + ((SkillObject) skillList.elementAt(getInstance().getOneMove())).intNeedMoney + " sò," + " xác nhận tăng cấp?", (byte) 2);
            }
          } else if (this.isCheckSkillinfo) {
            if (skillList != null && !skillList.isEmpty()) {
              if (! ((SkillObject) skillList.elementAt(this.getOneMove())).blnPassivity && ((SkillObject) skillList.elementAt(this.getOneMove())).bytLv > 0) {
                GameUI.getInstance().setTwoMenu(this.bytMenuState, new String[] {
                  STRING_OPTION_SKILL_UP,
                  STRING_OPTION_KEY,
                  STRING_OPTION_SKILL_FRESH
                },
                (byte) 5);
              } else {
                GameUI.getInstance().setTwoMenu(this.bytMenuState, new String[] {
                  STRING_OPTION_SKILL_UP,
                  STRING_OPTION_SKILL_FRESH
                },
                (byte) 5);
              }
            }
          } else if (skillList != null && !skillList.isEmpty()) {
            if (! ((SkillObject) skillList.elementAt(this.getOneMove())).blnPassivity && ((SkillObject) skillList.elementAt(this.getOneMove())).bytLv > 0) {
              GameUI.getInstance().setTwoMenu(this.bytMenuState, new String[] {
                STRING_OPTION_SEE,
                STRING_OPTION_SKILL_UP,
                STRING_OPTION_KEY,
                STRING_OPTION_SKILL_FRESH
              },
              (byte) 5);
            } else {
              GameUI.getInstance().setTwoMenu(this.bytMenuState, new String[] {
                STRING_OPTION_SEE,
                STRING_OPTION_SKILL_UP,
                STRING_OPTION_SKILL_FRESH
              },
              (byte) 5);
            }
          }
        }
        break;
      case 63:
        if (this.bytButtonType[1] == 23) {
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendSearchTaskList();
        } else if (this.bytButtonType[1] == 20) {
          if (GameUI.getInstance().blnFight) {
            DCanvas.getInstance().addInformation("Không thể dịch chuyển trong chiến đầu");
          } else {
            _taskid = ((TaskObject) this.vTempVessel.elementAt(this.getOneMove())).intId;
            DCanvas.getInstance().setNetLoad(true);
            NetParse.getInstance().setInitLoadingPre();
            NetSend.getInstance().sendTaskCarry_oknpc((byte) 3, _taskid);
            NetParse.getInstance().setInitLoading();
          }
        } else {
          if (((TaskObject) Param.getInstance().vTaskList.elementAt(this.getOneMove())).bytIsProp == 1) {
            _strprop = new String[] {
              STRING_OPTION_SEE,
              STRING_OPTION_ABNEGATE
            };
          } else {
            _strprop = new String[] {
              STRING_OPTION_SEE,
              STRING_OPTION_ABNEGATE
            };
          }
          if (((TaskObject) Param.getInstance().vTaskList.elementAt(this.getOneMove())).bnlOverType) {
            _temp = _strprop;
            _strprop = new String[_strprop.length + 1];
            System.arraycopy(_temp, 0, _strprop, 0, _temp.length);
            _strprop[_temp.length] = STRING_OPTION_TRANSMIT;
          }
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case 64:
        if (byteSkill == 0) {
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendSearchTaskList();
        }
        if (byteSkill == 1) {
          _pageType = this.getPageType();
          _v = new Vector();
          _v.addElement(STRING_OPTION_USE);
          _v.addElement(STRING_SEE_PROPERTY);
          _v.addElement(STRING_BACK);
          if (_pageType == 2) {
            _v.addElement(STRING_OPTION_PDOWN);
          } else if (_pageType == 3) {
            _v.addElement(STRING_OPTION_PUP);
          } else if (_pageType == 4) {
            _v.addElement(STRING_OPTION_PUP);
            _v.addElement(STRING_OPTION_PDOWN);
          }
          _strprop = new String[_v.size()];
          for (i = 0; i < _v.size(); ++i) {
            _strprop[i] = (String) _v.elementAt(i);
          }
          GameUI.getInstance().setTwoMenu(this.bytMenuState, _strprop, (byte) 5);
        }
        break;
      case 65:
        this.setState((byte) 64, "Kỹ năng sinh hoạt");
      }
    }
  }

  public String[] getNextMenuStr(String[] _str, String index) {
    String[] tempStr = new String[index.length()];
    int[] newindex = new int[index.length()];
    for (int i = 0; i < index.length(); ++i) {
      newindex[i] = Integer.parseInt(index.substring(i, i + 1));
      tempStr[i] = _str[newindex[i]];
    }
    return tempStr;
  }

  public void keyRightSoftEvent() {
    byte i = 0;

    switch (this.bytMenuState) {

    case - 127 : 
      if (Param.getInstance().blnTaskType) {
        this.setState((byte) 63, STRING_TITLE_TASK);
        this.shtOneMenuMove = this.bytTaskTempMove;
        this.shtOneMenuRoll = this.bytTaskTempRoll;
        Param.getInstance().vCommonList = null;
        Param.getInstance().blnTaskType = false;
        this.clearTaskInfo();
      } else if (this.bytTwoMenuState == 3) {
        this.setTaskInfo((short) 0);
        // this.bytTwoMenuState = 0;
        DebugFrame.getInstance().logIn("..............bytTwoMenuState....................");
      } else {
        this.clearTaskInfo();
        this.setBackOff();
        StringManager.cutPage = 0;
        Param.popupDialogInstance.setShow(false);
      }
      break;
    case - 113 : case - 47 : case - 46 : this.setBackOff();
      break;
    case - 91 : if (Param.getInstance().htAreaMapNpcList != null) {
        Param.getInstance().htAreaMapNpcList.removeAllElements();
      }
      if (Param.getInstance().htAreaMapNpcIDList != null) {
        Param.getInstance().htAreaMapNpcIDList.removeAllElements();
      }
    case - 82 : this.clearMoveKey();
      this.setBackSystem();
      break;
    case - 84 : this.setBackSystem();
      break;
    case - 83 : case - 80 : this.setBackSystem();
      break;
    case - 81 : this.setBackSystem();
      this.clearShortcut();
      break;
    case - 72 : case - 35 : this.updatePersonalShop((byte) 6);
      break;
    case - 49 : byte _temp = 0;
      String[] _strtemp = new String[10];
      for (i = 0; i < this.strsFunction.length / 2; ++i) {
        if (this.strsFunction[i * 2].indexOf("Chưa sử dụng") == -1) {
          _strtemp[_temp * 2] = this.strsFunction[i * 2];
          _strtemp[_temp * 2 + 1] = this.strsFunction[i * 2 + 1]; ++_temp;
        }
      }
      if (_temp != 0) {
        Rms.strsMacroChat = new String[_temp * 2];
        for (i = 0; i < _temp; ++i) {
          Rms.strsMacroChat[i * 2] = _strtemp[i * 2].substring(2);
          Rms.strsMacroChat[i * 2 + 1] = _strtemp[i * 2 + 1];
        }
      } else {
        Rms.strsMacroChat = null;
      }
      Rms.saveMacroChat();
      this.clearMacroChat();
      this.setBackSystem();
      break;
    case - 44 : if (this.bytTwoMenuState == 3) {
        this.bytTwoMenuState = 0;
        ((MakeObject) Param.getInstance().vCommonList.elementAt(this.getOneMove())).intMaterialColor = null;
        ((MakeObject) Param.getInstance().vCommonList.elementAt(this.getOneMove())).shtMaterialNum = null;
        ((MakeObject) Param.getInstance().vCommonList.elementAt(this.getOneMove())).shtNowNum = null;
        ((MakeObject) Param.getInstance().vCommonList.elementAt(this.getOneMove())).strMaterialName = null;
        ((MakeObject) Param.getInstance().vCommonList.elementAt(this.getOneMove())).shtMaterialNameIcon = null;
        this.setButton(1, 4, 2);
      } else {
        this.setBackSystem();
      }
      break;
    case - 43 : Param.popupDialogInstance.setShow(false);
      Param.getInstance().IndexNpcShopBarTabStyle = 0;
      Param.getInstance().npcBarSelectIndex = 0;
      DCanvas.getInstance().setNetLoad(false);
      this.setBackOff();
      this.tabStyleInstance.cleanTabStyle();
      Param.getInstance().hNpcStorage = null;
      Param.getInstance().hNpcOursPackTable = null;
      Param.getInstance().npcShopOursTabArray = null;
      Param.getInstance().npcShopOursNumPack = null;
      Param.getInstance().npcShopBarPackage = null;
      Param.getInstance().personalPackage = null;
      break;
    case - 39 : Param.popupDialogInstance.setShow(false);
      Param.getInstance().IndexNpcShopBarTabStyle = 0;
      Param.getInstance().npcBarSelectIndex = 0;
      DCanvas.getInstance().setNetLoad(false);
      this.tabStyleInstance.cleanTabStyle();
      Param.getInstance().npcShopBarTabStyle.cleanTabStyle();
      Param.getInstance().hNpcStorage = null;
      Param.getInstance().personalPackage = null;
      Param.getInstance().npcShopBarPackage = null;
      this.setBackOff();
      this.setBackOff();
      break;
    case - 37 : this.setState((byte) 33, "Sủng vật");
      this.clearPetSet();
      this.shtOneMenuMove = this.bytTaskTempMove;
      this.shtOneMenuRoll = this.bytTaskTempRoll;
      this.setPetList();
      break;
    case - 34 : this.setBackSystem();
      Param.getInstance().vInfoContent = null;
      break;
    case - 26 : Param.getInstance().MALL_STR_RECORD = null;
      this.clearMoveKey();
      this.setBackSystem();
      break;
    case - 25 : Macro.blnStart = false;
      Macro.hNetList.clear();
      Macro.netKey = -1;
      Macro.tatalDefyTime = 0L;
      Macro.upTime = 0L;
      Macro.downTime = 0L;
      Macro.missSum = 0;
      DCanvas.getInstance().setNetLoad(false);
      this.clearMoveKey();
      this.setBackSystem();
      break;
    case - 24 : case - 22 : case - 20 : case - 19 : case - 18 : case - 16 : case - 15 : case - 11 : label152: {
        Param.getInstance().hPackage = null;
        Param.getInstance().hImgObject = null;
        Param.getInstance().personalPackage = null;
        this.intShopMoney = 0;
        this.shtOneMenuMove = this.bytTaskTempMove;
        this.shtOneMenuRoll = this.bytTaskTempRoll;
        if (this.bytMenuState == -11) {
          GameUI.getInstance();
          if (GameUI.blnNextChargeMenu) {
            GameUI.getInstance().rebackToMenu();
            break label152;
          }
        }
        this.setBackSystem();
      }
      if (this.bytMenuState == -16) {
        Param.getInstance().MALL_FOR_NAME = "";
      }
      break;
    case - 10 : this.bytsHelpNumber = null;
    case - 51 : case - 50 : case - 48 : case - 40 : case - 38 : case - 33 : case - 32 : case - 31 : case - 7 : case 34:
    case 61:
    case 64:
      if (!this.isDrawSkillinfo) {
        if (GameUI.getInstance().vsColorInfo != null) {
          GameUI.getInstance().vsColorInfo = null;
          Param.getInstance().blnColorInfo = false;
        }
        Param.getInstance().bytNpcDataType = -1;
        if (this.bytTwoMenuState != 0) {
          this.bytTwoMenuState = 0;
          this.setButton(1, 4, 2);
        } else {
          this.setBackSystem();
        }
      }
      if (this.isDrawSkillinfo) {
        this.isDrawSkillinfo = false;
        this.setButton(1, 4, 2);
      }
      break;
    case - 6 : if (GameUI.getInstance().vsColorInfo != null) {
        GameUI.getInstance().vsColorInfo = null;
        Param.getInstance().blnColorInfo = false;
      }
      this.setBackSystem();
      break;
    case - 5 : if (GameUI.getInstance().vsColorInfo != null) {
        GameUI.getInstance().vsColorInfo = null;
        Param.getInstance().blnColorInfo = false;
      }
      if (this.bytTwoMenuState != 0) {
        this.bytTwoMenuState = 0;
        this.setButton(1, 4, 2);
      } else if (Param.getInstance().vOptionPlace != null && !Param.getInstance().vOptionPlace.isEmpty()) {
        Macro.PROPRECT_WIDTH = 8;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
        this.setRoleEquip();
        Param.getInstance().packageBoxMaxNum = Param.getInstance().bytAccouterBag;
        this.setState((byte) 10, "Đạo cụ đặc biệt");
      } else {
        GameControl.getInstance().delUIbase(3);
        Param.getInstance().IntRgbColor = null;
        Param.getInstance().hImgObject = null;
      }
      break;
    case - 1 : Macro.PET_PROP_CHANGE = 0;
      this.setState((byte) 33, "");
      this.setPetList();
      break;
    case 1:
      Param.getInstance().blnNpcOptionWork = true;
      if (Param.getInstance().vMenuMemory == null || Param.getInstance().vMenuMemory != null && Param.getInstance().vMenuMemory.size() == 1) {
        Param.getInstance().vMenuMemory = null;
        GameControl.getInstance().delUIbase(3);
        return;
      }
      i = (byte) Param.getInstance().vMenuMemory.size();
      MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(i - 1);
      byte _type = _mo.bytType;
      int _npcId = Param.getInstance().oSelectNpc.intUserId;
      if (_type == 14 && _npcId > 0) {
        byte _step = 3;
        int _id = _mo.intOptionId;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendNpcOneOption(_npcId, _step, _id);
      } else {
        this.setBackOff();
      }
      break;
    case 9:
      GameControl.getInstance().delUIbase(9);
      break;
    case 10:
    case 36:
    case 37:
    case 38:
      if (this.bytMenuState == 10) {
        Param.getInstance().HoleIndex = 0;
        Param.getInstance().EquipIndex = -1;
      }
      if (GameUI.getInstance().vsColorInfo != null) {
        GameUI.getInstance().vsColorInfo = null;
        Param.getInstance().blnColorInfo = false;
      }
      if (Param.getInstance().bytPropBagType == 0) {
        Param.getInstance().hImgObject = null;
        this.setBackSystem();
      } else {
        GameControl.getInstance().delUIbase(this.bytDelState);
        FormDes.getInstance().showFormDes();
        Param.getInstance().bytPropBagType = 0;
      }
      this.blnTab = false;
      break;
    case 11:
      this.ChooseJewel = false;
      Param.getInstance().HoleIndex = 0;
      this.bytTagMove = 0;
      Param.getInstance().RightDate = false;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
      this.setState((byte) 10, STR_PACK_LIST[0]);
      break;
    case 21:
    case 22:
    case 33:
      if (Pet.getInstance() != null) {
        Pet.getInstance().clear();
      }
      this.blnTabPet = false;
      this.blnIsPetList = false;
      break;
    case 31:
      FormDes.getInstance().showForm((byte) - 42);
      break;
    case 35:
    case 42:
      if (GameUI.getInstance().vsColorInfo != null) {
        GameUI.getInstance().vsColorInfo = null;
        Param.getInstance().blnColorInfo = false;
      }
      Param.getInstance().bytNpcDataType = -1;
      if (this.bytTwoMenuState != 0) {
        this.bytTwoMenuState = 0;
        this.setButton(1, 4, 2);
      } else {
        this.setBackSystem();
      }
    case - 36 : if (this.bytTwoMenuState != 0) {
        this.bytTwoMenuState = 0;
        this.setButton(1, 4, 2);
      } else {
        if (Param.getInstance().vCommonList != null) {
          while (true) {
            if (i >= Param.getInstance().vCommonList.size()) {
              GameUI.getInstance().delRoleStateIcon((short) 1);
              break;
            }
            if (! ((MailObject) Param.getInstance().vCommonList.elementAt(i)).blnIsRead) {
              break;
            }++i;
          }
        }
        this.setBackSystem();
      }
      break;
    case 39:
      if (Param.getInstance().bytPropBagType == 0) {
        if (!this.ChooseJewel) {
          this.setBackSystem();
        } else {
          this.setState((byte) 11, "Khảm đá");
          this.ChooseJewel = false;
        }
      } else {
        GameControl.getInstance().delUIbase(this.bytDelState);
        FormDes.getInstance().showFormDes();
        Param.getInstance().bytPropBagType = 0;
      }
      break;
    case 43:
      FormDes.getInstance().showFormDes();
      DCanvas.getInstance().buttonRightFlash = 0;
      break;
    case 58:
      Macro.PET_PROP_CHANGE = 0;
      this.setState((byte) 33, "");
      this.setPetList();
      NetSend.getInstance().sendPetHandle((byte) 1, ORPlayer.itSelectPetId);
      break;
    case 60:
      this.setBackSystem();
      this.triangle = null;
      Param.getInstance().shtSettingData = null;
      Param.getInstance().IntRgbColor = null;
      break;
    case 63:
      this.setBackSystem();
      this.cleanTitle();
      if (Param.getInstance().imgTaskThru != null) {
        Param.getInstance().imgTaskThru = null;
      }
      break;
    case 65:
      this.setState((byte) 64, "Kỹ năng sinh hoạt");
    }
  }

  private void keyUpEvent() {
    DCanvas.getInstance().bytSpoolrFlash = 1;
    switch (this.bytMenuState) {
    case - 127 : if (this.comperH >= this.boxH) {
        this.socrollBoxY += this.packageH;
        if (this.socrollBoxY >= this.boxDownY) {
          this.socrollBoxY = this.boxDownY;
          if (Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
            if (Param.getInstance().awardMustPackage != null) {
              Param.getInstance().awardSelectPackage.setFocal(false);
              Param.getInstance().awardMustPackage.setFocal(true);
            }
          } else if (Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal()) {
            Param.getInstance().awardMustPackage.setFocal(false);
            StringManager.blnPageSeleted = true;
          }
        }
      } else if (Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
        if (Param.getInstance().awardMustPackage != null) {
          Param.getInstance().awardSelectPackage.setFocal(false);
          Param.getInstance().awardMustPackage.setFocal(true);
        } else {
          Param.getInstance().awardSelectPackage.setFocal(false);
          Param.popupDialogInstance.setShow(false);
          StringManager.blnPageSeleted = true;
        }
      } else if (Param.getInstance().awardMustPackage != null) {
        if (Param.getInstance().awardMustPackage.getFocal()) {
          Param.getInstance().awardMustPackage.setFocal(false);
          StringManager.blnPageSeleted = true;
        } else {
          Param.getInstance().awardMustPackage.setFocal(true);
          StringManager.blnPageSeleted = false;
        }
      }
      break;
    case - 83 : case - 80 : case - 10 : if (this.shtOneMenuMove > 0) {--this.shtOneMenuMove;
      } else if (this.shtOneMenuRoll > 0) {--this.shtOneMenuRoll;
      }
      break;
    case - 82 : this.setUpDown((byte) 1);
      this.setWordMove();
      break;
    case - 81 : if (!this.tabStyleInstance.TabFocuse && this.Shortcut.getFocal()) {
        if (this.Shortcut.getLineIndex() == 0) {
          this.Shortcut.setFocal(false);
          this.tabStyleInstance.TabFocuse = true;
        } else {
          this.Shortcut.getKeyUp();
        }
      }
      break;
    case - 72 : case - 35 : this.updatePersonalShop((byte) 1);
      break;
    case - 70 : case 40:
    case 41:
    case 44:
      this.logicPropKey((byte) 1);
      break;
    case - 50 : case - 7 : if (this.bytTitleMove == 3) {
        this.setUpDown((byte) 1);
      } else {
        this.scrolltext.keyUP();
      }
      break;
    case - 49 : case 42:
      this.shtWordMoveY = 0;
    case - 113 : case - 91 : case - 51 : case - 48 : case - 46 : case - 38 : case - 36 : case - 34 : case - 33 : case - 32 : case - 16 : case - 15 : case 34:
    case 35:
    case 63:
    case 64:
      this.setUpDown((byte) 1);
      break;
    case - 47 : this.setUpDown((byte) 1);
      this.setParcelPostButton(this.getOneMove());
      break;
    case - 44 : this.setUpDown((byte) 1);
      break;
    case - 43 : if (Param.getInstance().npcShopBarPackage.getFocal()) {
        if (Param.getInstance().npcShopBarPackage.getLineIndex() == 0) {
          this.setNpcBusinessButton((byte) - 1);
        } else {
          Param.getInstance().npcShopBarPackage.getKeyUp();
          this.setNpcStorageButton((byte) 10);
        }
      } else if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.TabFocuse = false;
        Param.getInstance().npcShopBarPackage.setFocal(true);
        Param.getInstance().npcShopBarPackage.setBoxIndex((byte) 0, true);
        this.setNpcStorageButton((byte) 10);
        Param.popupDialogInstance.setShow(true);
      } else if (Param.getInstance().personalPackage.getFocal()) {
        if (Param.getInstance().personalPackage.getLineIndex() == 0) {
          Param.getInstance().personalPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = true;
          this.setNpcStorageSelect();
          this.setNpcStorageButton((byte) - 1);
        } else {
          Param.getInstance().personalPackage.getKeyUp();
          this.setNpcStorageButton(Macro.NPC_STEP_SELECT);
        }
      }
      break;
    case - 39 : if (!Param.getInstance().npcShopBarTabStyle.TabFocuse) {
        if (Param.getInstance().npcShopBarPackage.getFocal()) {
          if (Param.getInstance().npcShopBarPackage.getLineIndex() == 0) {
            Param.getInstance().npcShopBarPackage.setFocal(false);
            Param.getInstance().npcShopBarTabStyle.TabFocuse = true;
            this.setNpcBusinessButton((byte) - 1);
          } else {
            Param.getInstance().npcShopBarPackage.getKeyUp();
            this.setNpcBusinessButton((byte) 2);
          }
        } else if (this.tabStyleInstance.TabFocuse) {
          this.tabStyleInstance.TabFocuse = false;
          Param.getInstance().npcShopBarPackage.setFocal(true);
          Param.getInstance().npcShopBarPackage.setBoxIndex((byte) 0, true);
          this.setNpcBusinessButton((byte) 2);
          Param.popupDialogInstance.setShow(true);
        } else if (Param.getInstance().personalPackage.getFocal()) {
          if (Param.getInstance().personalPackage.getLineIndex() == 0) {
            Param.getInstance().personalPackage.setFocal(false);
            this.tabStyleInstance.TabFocuse = true;
            this.setNpcBusinessButton((byte) - 1);
          } else {
            Param.getInstance().personalPackage.getKeyUp();
            this.setNpcBusinessButton((byte) 3);
          }
        }
      }
      break;
    case - 37 : this.setUpDown((byte) 1);
      this.setPetSet();
      break;
    case - 26 : case - 25 : this.scrolltext.keyUP();
      break;
    case - 19 : if (Param.getInstance().mallCardSelect - 1 >= 0) {--Param.getInstance().mallCardSelect;
      }
      break;
    case - 11 : if (!this.tabStyleInstance.TabFocuse && Param.getInstance().personalPackage.getFocal()) {
        if (Param.getInstance().personalPackage.getLineIndex() == 0) {
          Param.getInstance().personalPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = true;
          this.setSelectedButton((Hashtable) null, 0);
        } else {
          Param.getInstance().personalPackage.getKeyUp();
          this.setSelectedButton((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
          getInstance().setInfoContent((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
        }
      }
      break;
    case - 6 : this.rView.getViewCurrentKeyUp();
      break;
    case - 5 : this.setRoleSee(1);
      break;
    case 1:
      if (Param.getInstance().blnNpcOptionWork && this.strOneMenuOption != null) {
        if (this.shtOneMenuMove > 0) {--this.shtOneMenuMove;
        } else if (this.shtOneMenuRoll > 0) {--this.shtOneMenuRoll;
        }
        this.initWordRoll(this.strOneMenuOption[this.getOneMove()], (short)(Macro.SCREEN_WIDTH - 38));
        break;
      }
      return;
    case 9:
      if (this.shtOneMenuMove <= 0) {
        if (this.bytMoveType > 0) {--this.bytMoveType;
        }
        this.shtOneMenuMove = 0;
      }
      if (this.shtOneMenuRoll == 0 && this.shtOneMenuMove == 0) {
        this.bytTagMove = 0;
        this.blnCursor = false;
        this.shtOneMenuMove = 0;
      }
      if (this.bytMoveType == 2) {
        this.logicPropKey((byte) 1);
      } else if (this.bytMoveType == 1) {
        this.myDealBoxMove = -1;
        this.bytTagMove_Deal();
      } else {
        this.myDealBoxMove = 0;
      }
      break;
    case 10:
      if (this.bytTwoMenuState == 0) {
        if (this.tabStyleInstance.TabFocuse) {
          this.tabStyleInstance.TabFocuse = false;
          this.bytMoveType = 0;
          this.rView.setViewFocal(true);
          this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
        } else if (Param.getInstance().personalPackage.getFocal()) {
          if (Param.getInstance().personalPackage.getLineIndex() == 0) {
            Param.getInstance().personalPackage.setFocal(false);
            this.tabStyleInstance.TabFocuse = true;
            this.bytMoveType = 2;
            this.setSelectedButton((Hashtable) null, 0);
          } else {
            Param.getInstance().personalPackage.getKeyUp();
            this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
          }
        } else if (this.rView.getViewFocal()) {
          this.rView.getViewCurrentKeyUp();
          this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
        }
      } else if (this.bytTwoMenuState == 1) {
        this.setUpDown((byte) 1);
      }
      break;
    case 11:
      if (this.inlayHole.getLineIndex() > 0) {
        this.inlayHole.getKeyUp();
        this.inlayHole.setPopupShow();
      }
      break;
    case 21:
    case 22:
    case 33:
    case 36:
    case 37:
    case 38:
    case 39:
      if (this.tabStyleInstance.TabFocuse && !this.ChooseJewel) {
        this.tabStyleInstance.TabFocuse = false;
        this.bytMoveType = 0;
        this.rView.setViewFocal(true);
        if (this.blnTabPet) {
          this.setSelectedButton(ORPMe.ME.hPackagePet, this.rView.getViewCurrentIndex());
        } else {
          this.setState((byte) 10, STR_PACK_LIST[0]);
          this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
        }
      } else if (Param.getInstance().personalPackage.getFocal()) {
        if (Param.getInstance().personalPackage.getLineIndex() == 0 && !this.ChooseJewel) {
          Param.getInstance().personalPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = true;
          this.bytMoveType = 2;
          this.setSelectedButton((Hashtable) null, 0);
        } else {
          Param.getInstance().personalPackage.getKeyUp();
          this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        }
      } else if (this.rView.getViewFocal()) {
        this.rView.getViewCurrentKeyUp();
        this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
      }
      break;
    case 31:
      if (this.bytMailSubtabIndex != 3) {
        if (this.bytMailMove == 1) {
          if (Param.getInstance().personalPackage.getLineIndex() > 0) {
            Param.getInstance().personalPackage.getKeyUp();
          } else {
            Param.getInstance().personalPackage.setFocal(false);
            this.tabStyleInstance.TabFocuse = true;
            this.bytMailMove = 0;
          }
        }
        this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        if (this.tabStyleInstance.TabFocuse) {
          this.setButton(1, 100, 2);
        }
      }
      break;
    case 58:
      if (this.bytMoveType == 1) {
        if (this.shtOneMenuRoll == 0 && this.shtOneMenuMove == 0) {
          this.bytPetMove = 0;
          this.bytMoveType = 2;
          this.setInfoContent(Param.getInstance().hPetPackEquip, this.bytPetMove);
        } else {
          this.logicPropKey((byte) 1);
        }
      } else {
        if (this.bytPetMove > 0 && this.bytPetMove < 4) {--this.bytPetMove;
        }
        if (this.bytPetMove == 4) {
          return;
        }
        this.setInfoContent(Param.getInstance().hPetPackEquip, this.bytPetMove);
      }
      break;
    case 60:
      if (this.bytSetWordMove <= Pram.STR_SET_SWITCH.length - 1 && this.bytSetWordMove > 0) {--this.bytSetWordMove;
        if (this.bytSetBoxY <= 0) {--this.bytSetWordY;
          if (this.bytSetWordY <= 0) {
            this.bytSetWordY = 0;
          }
        }
        if (this.bytSetWordMove < Pram.STR_SET_SWITCH.length - 1 && this.bytSetBoxY > 0) {--this.bytSetBoxY;
        }
      }
      break;
    case 61:
      if (!this.isDrawSkillinfo) {
        this.setUpDown((byte) 1);
      }
      break;
    case 65:
      this.logicPropKey((byte) 1);
      this.setInfoContent(Param.getInstance().hPackage, this.getPropRectMove());
    }
  }

  private void keyDwonEvent() {
    DCanvas.getInstance().bytSpoolrFlash = 2;
    byte indexs;
    switch (this.bytMenuState) {
    case - 127 : boolean moveEvent = true;
      if (StringManager.blnPageSeleted) {
        moveEvent = false;
        StringManager.blnPageSeleted = false;
        if (Param.getInstance().awardMustPackage != null) {
          Param.getInstance().awardMustPackage.setFocal(true);
        } else if (Param.getInstance().awardSelectPackage != null) {
          Param.getInstance().awardSelectPackage.setFocal(true);
        } else {
          StringManager.blnPageSeleted = true;
        }
      } else if (Param.getInstance().awardMustPackage != null) {
        if (Param.getInstance().awardMustPackage.getFocal()) {
          Param.getInstance().awardMustPackage.setFocal(false);
          if (Param.getInstance().awardSelectPackage != null) {
            Param.getInstance().awardSelectPackage.setFocal(true);
          }
        }
      } else if (Param.getInstance().awardSelectPackage != null) {
        Param.getInstance().awardSelectPackage.setFocal(true);
      }
      if (this.comperH >= this.boxH && this.socrollBoxY - this.packageH + this.comperH > this.boxDownY + this.boxH - this.packageH && moveEvent) {
        this.socrollBoxY -= this.packageH;
      }
      break;
    case - 83 : case - 80 : case - 10 : if (this.bytPackMaxH < this.strOneMenuOption.length) {
        if (this.shtOneMenuMove < this.bytPackMaxH - 1) {++this.shtOneMenuMove;
        } else if (this.shtOneMenuMove + this.shtOneMenuRoll < this.strOneMenuOption.length - 1) {++this.shtOneMenuRoll;
        }
      } else if (this.shtOneMenuMove < this.strOneMenuOption.length - 1) {++this.shtOneMenuMove;
      }
      break;
    case - 82 : this.setUpDown((byte) 2);
      this.setWordMove();
      break;
    case - 81 : if (this.tabStyleInstance.TabFocuse) {
        this.Shortcut.setFocal(true);
        this.tabStyleInstance.TabFocuse = false;
      } else if (this.Shortcut.getFocal() && this.Shortcut.getLineIndex() != this.Shortcut.getLineNum() - 1) {
        this.Shortcut.getKeyDown();
      }
      break;
    case - 72 : case - 35 : this.updatePersonalShop((byte) 2);
      break;
    case - 70 : this.logicPropKey((byte) 2);
      break;
    case - 50 : case - 7 : if (this.bytTitleMove == 3) {
        this.setUpDown((byte) 2);
      } else {
        this.scrolltext.keyDown();
      }
      break;
    case - 48 : if (this.bytChatRelation == 0) {
        this.setUpDown((byte) 2);
      }
      break;
    case - 47 : this.setUpDown((byte) 2);
      this.setParcelPostButton(this.getOneMove());
      break;
    case - 44 : this.setUpDown((byte) 2);
      break;
    case - 43 : if (Param.getInstance().npcShopBarPackage.getFocal()) {
        if (Param.getInstance().npcShopBarPackage.getLineIndex() == Param.getInstance().npcShopBarPackage.getLineNum() - 1) {
          Param.getInstance().npcShopBarPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = true;
          this.setNpcBusinessButton((byte) - 1);
        } else {
          Param.getInstance().npcShopBarPackage.getKeyDown();
        }
      } else if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.TabFocuse = false;
        Param.getInstance().personalPackage.setFocal(true);
        Param.getInstance().personalPackage.setBoxIndex((byte) 0, true);
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyDown();
      }
      this.setNpcStorageSelect();
      this.setNpcStorageButton(Macro.NPC_STEP_SELECT);
      break;
    case - 39 : if (Param.getInstance().npcShopBarTabStyle.TabFocuse) {
        Param.getInstance().npcShopBarTabStyle.TabFocuse = false;
        Param.getInstance().npcShopBarPackage.setFocal(true);
        Param.getInstance().npcShopBarPackage.setBoxIndex((byte) 0, true);
        this.setNpcBusinessButton((byte) 2);
      } else if (Param.getInstance().npcShopBarPackage.getFocal()) {
        if (Param.getInstance().npcShopBarPackage.getLineIndex() == Param.getInstance().npcShopBarPackage.getLineNum() - 1) {
          Param.getInstance().npcShopBarPackage.setFocal(false);
          this.tabStyleInstance.TabFocuse = true;
          this.setNpcBusinessButton((byte) - 1);
        } else {
          Param.getInstance().npcShopBarPackage.getKeyDown();
          this.setNpcBusinessButton((byte) 2);
        }
      } else if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.TabFocuse = false;
        Param.getInstance().personalPackage.setFocal(true);
        Param.getInstance().personalPackage.setBoxIndex((byte) 0, true);
        this.setNpcBusinessButton((byte) 3);
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyDown();
        this.setNpcBusinessButton((byte) 3);
      }
      break;
    case - 37 : this.setUpDown((byte) 2);
      this.setPetSet();
      break;
    case - 26 : case - 25 : this.scrolltext.keyDown();
      break;
    case - 19 : if (Param.getInstance().mallCardSelect + 1 <= 1) {++Param.getInstance().mallCardSelect;
      }
      break;
    case - 11 : if (this.tabStyleInstance.TabFocuse) {
        Param.getInstance().personalPackage.setFocal(true);
        this.tabStyleInstance.TabFocuse = false;
      } else if (Param.getInstance().personalPackage.getFocal() && Param.getInstance().personalPackage.getLineIndex() != Param.getInstance().personalPackage.getLineNum() - 1) {
        Param.getInstance().personalPackage.getKeyDown();
      }
      this.setSelectedButton((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
      getInstance().setInfoContent((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
      break;
    case - 6 : this.rView.getViewCurrentKeyDown();
      break;
    case - 5 : this.setRoleSee(2);
      break;
    case 1:
      if (Param.getInstance().blnNpcOptionWork && this.strOneMenuOption != null) {
        if (this.bytPackMaxH < this.strOneMenuOption.length) {
          if (this.shtOneMenuMove < this.bytPackMaxH - 1) {++this.shtOneMenuMove;
          } else if (this.shtOneMenuMove + this.shtOneMenuRoll < this.strOneMenuOption.length - 1) {++this.shtOneMenuRoll;
          }
        } else if (this.shtOneMenuMove < this.strOneMenuOption.length - 1) {++this.shtOneMenuMove;
        }
        this.initWordRoll(this.strOneMenuOption[this.getOneMove()], (short)(Macro.SCREEN_WIDTH - 38));
        break;
      }
      return;
    case 9:
      if (this.bytMoveType != 2) {++this.bytMoveType;
        this.shtOneMenuMove = -1;
      }
      if (this.bytMoveType == 2) {
        this.blnCursor = true;
        this.logicPropKey((byte) 2);
      } else if (this.bytMoveType == 1) {
        this.myDealBoxMove = -1;
      } else {
        this.myDealBoxMove = 0;
        this.blnCursor = false;
      }
      break;
    case 10:
      if (this.tabStyleInstance.TabFocuse) {
        Param.getInstance().personalPackage.setFocal(true);
        this.bytMoveType = 1;
        this.tabStyleInstance.TabFocuse = false;
        this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        this.ChangeBodyState(this.tabStyleInstance.getTabCurrentIndex());
      } else if (Param.getInstance().personalPackage.getFocal()) {
        if (Param.getInstance().personalPackage.getLineIndex() != Param.getInstance().personalPackage.getLineNum() - 1) {
          Param.getInstance().personalPackage.getKeyDown();
          this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        }
      } else if (this.rView.getViewFocal()) {
        indexs = this.rView.getViewCurrentIndex();
        this.rView.getViewCurrentKeyDown();
        if (indexs == this.rView.getViewCurrentIndex()) {
          this.tabStyleInstance.TabFocuse = true;
          this.rView.setViewFocal(false);
          this.bytMoveType = 2;
          this.setSelectedButton((Hashtable) null, 0);
        } else {
          this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
        }
      }
      break;
    case 11:
      if (this.inlayHole.getLineIndex() < this.inlayHole.getLineNum() - 1) {
        this.inlayHole.getKeyDown();
        this.inlayHole.setPopupShow();
      }
      break;
    case 21:
    case 22:
    case 33:
    case 36:
    case 37:
    case 38:
    case 39:
      if (this.tabStyleInstance.TabFocuse) {
        Param.getInstance().personalPackage.setFocal(true);
        this.bytMoveType = 1;
        this.tabStyleInstance.TabFocuse = false;
        this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      } else if (Param.getInstance().personalPackage.getFocal()) {
        if (Param.getInstance().personalPackage.getLineIndex() != Param.getInstance().personalPackage.getLineNum() - 1) {
          Param.getInstance().personalPackage.getKeyDown();
          this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        }
      } else if (this.rView.getViewFocal()) {
        indexs = this.rView.getViewCurrentIndex();
        this.rView.getViewCurrentKeyDown();
        if (indexs == this.rView.getViewCurrentIndex()) {
          this.tabStyleInstance.TabFocuse = true;
          this.rView.setViewFocal(false);
          this.bytMoveType = 2;
          this.setSelectedButton((Hashtable) null, 0);
        } else {
          this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
        }
      }
      break;
    case 31:
      if (this.bytMailSubtabIndex != 3) {
        if (this.bytMailMove == 0) {
          this.tabStyleInstance.TabFocuse = false;
          Param.getInstance().personalPackage.setFocal(true);
          this.bytMailMove = 1;
        } else {
          Param.getInstance().personalPackage.getKeyDown();
        }
        this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      }
      break;
    case 42:
      this.shtWordMoveY = 0;
    case - 113 : case - 91 : case - 51 : case - 49 : case - 46 : case - 38 : case - 36 : case - 34 : case - 33 : case - 32 : case - 31 : case - 16 : case - 15 : case 34:
    case 35:
    case 63:
    case 64:
      this.setUpDown((byte) 2);
      break;
    case 58:
      if (this.bytMoveType == 1) {
        this.logicPropKey((byte) 2);
      } else {
        this.bytPropMove = 0;
        this.shtOneMenuRoll = this.shtOneMenuMove = 0;
        this.bytMoveType = 1;
        this.setInfoContent(Param.getInstance().hPackage, this.getPropRectMove());
      }
      break;
    case 60:
      if (this.bytSetWordMove < Pram.STR_SET_SWITCH.length - 1) {++this.bytSetWordMove; ++this.bytSetBoxY;
        if (this.bytSetBoxY >= 5) {
          this.bytSetBoxY = 5;
        }
        if (this.bytSetWordMove > 5 && this.bytSetBoxY == 5) {
          this.bytSetWordY = (byte)(this.bytSetWordMove - 6 + 1);
        }
      }
      if (this.bytSetWordMove >= Pram.STR_SET_SWITCH.length - 1) {
        this.bytSetWordMove = (byte)(Pram.STR_SET_SWITCH.length - 1);
      }
      break;
    case 61:
      if (!this.isDrawSkillinfo) {
        this.setUpDown((byte) 2);
      }
      break;
    case 65:
      this.logicPropKey((byte) 2);
      this.setInfoContent(Param.getInstance().hPackage, this.getPropRectMove());
    }
  }

  private void keyLeftEvent() {
    byte oldIndex;
    switch (this.bytMenuState) {
    case - 127 : if (StringManager.blnPageSeleted) {
        if (StringManager.cutPage - 1 >= 0) {--StringManager.cutPage;
        }
      } else if (Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal()) {
        Param.getInstance().awardMustPackage.getKeyLeft();
      } else if (Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
        Param.getInstance().awardSelectPackage.getKeyLeft();
      }
      break;
    case - 113 : if (this.leftMenuTitle()) {
        this.clearMakeContent();
        this.getMakeSkillContent();
      }
      break;
    case - 81 : if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.getTabCurrentKeyLeft();
        this.ChangeTabState();
      } else if (this.Shortcut.getFocal()) {
        this.Shortcut.getKeyLeft();
      }
      break;
    case - 72 : case - 35 : this.updatePersonalShop((byte) 3);
      break;
    case - 48 : this.clearMove();
      this.tabStyleInstance.getTabCurrentKeyLeft();
      break;
    case - 43 : if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.getTabCurrentKeyLeft();
        this.setNpcStorageSelect();
      }
      if (Param.getInstance().npcShopBarPackage.getFocal()) {
        Param.getInstance().npcShopBarPackage.getKeyLeft();
      }
      if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyLeft();
      }
      this.setNpcStorageSelect();
      this.setNpcStorageButton(Macro.NPC_STEP_SELECT);
      break;
    case - 39 : if (Param.getInstance().npcShopBarTabStyle.TabFocuse) {
        Param.getInstance().npcShopBarTabStyle.getTabCurrentKeyLeft();
      }
      if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.getTabCurrentKeyLeft();
      }
      if (Param.getInstance().npcShopBarPackage.getFocal()) {
        Param.getInstance().npcShopBarPackage.getKeyLeft();
        this.setNpcBusinessButton((byte) 2);
      }
      if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyLeft();
        this.setNpcBusinessButton((byte) 3);
      }
      break;
    case - 33 : case - 32 : case - 31 : this.tabStyleInstance.getTabCurrentKeyLeft();
      this.FriendTitleChoose();
      break;
    case - 11 : if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.getTabCurrentKeyLeft();
        oldIndex = this.tabStyleInstance.getTabCurrentIndex();
        if (Param.MALL_BOX_NUM[oldIndex] > 0) {
          byte var10001 = Param.MALL_BOX_NUM[oldIndex];
          Param.getInstance().personalPackage.reset(var10001);
        }
        this.setShangChengRes(oldIndex);
        this.setSelectedButton((Hashtable) null, 0);
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyLeft();
        this.setSelectedButton((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
        getInstance().setInfoContent((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
      }
      break;
    case - 7 : this.tabStyleInstance.getTabCurrentKeyLeft();
      this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
      this.setWordMove();
      getInstance().refreshRoleInfo();
      break;
    case - 6 : this.rView.getViewCurrentKeyLeft();
      break;
    case - 5 : this.setRoleSee(3);
      break;
    case 9:
      if (this.bytMoveType == 1) {--this.bytTagMove;
        this.blnCursor = false;
        if (this.bytTagMove < 0) {
          this.bytTagMove = 4;
        }
        this.bytTagMove_Deal();
      } else if (this.bytMoveType == 0) {
        if (this.myDealBoxMove > 0) {--this.myDealBoxMove;
        }
      } else {
        this.logicPropKey((byte) 3);
      }
      break;
    case 10:
    case 33:
      if (this.bytTwoMenuState != 0) {
        return;
      }
      if (this.tabStyleInstance.TabFocuse) {
        oldIndex = this.tabStyleInstance.getTabCurrentIndex();
        this.tabStyleInstance.getTabCurrentKeyLeft();
        int index = this.tabStyleInstance.getTabCurrentIndex();
        if (index != oldIndex) {
          this.bytTagMove = (byte) index;
          this.tagUseEvent();
          this.setSelectedButton((Hashtable) null, 0);
        }
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyLeft();
        this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      } else if (this.rView.getViewFocal()) {
        this.rView.getViewCurrentKeyLeft();
        this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
      }
      break;
    case 11:
      this.inlayHole.getKeyLeft();
      this.inlayHole.setPopupShow();
      break;
    case 21:
    case 22:
    case 36:
    case 37:
    case 38:
      if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.getTabCurrentKeyLeft();
        oldIndex = this.tabStyleInstance.getTabCurrentIndex();
        this.bytTagMove = (byte) oldIndex;
        this.tagUseEvent();
        this.setSelectedButton((Hashtable) null, 0);
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyLeft();
        this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      } else if (this.rView.getViewFocal()) {
        this.rView.getViewCurrentKeyLeft();
        this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
      }
      break;
    case 31:
      this.tabStyleInstance.getTabCurrentKeyLeft();
      if (this.bytMailMove == 0) {
        if (this.bytMailSubtabIndex > 0) {--this.bytMailSubtabIndex;
          if (this.bytMailSubtabIndex != 2) {
            Param.getInstance().vMenuMemory.removeElementAt(Param.getInstance().vMenuMemory.size() - 1);
          }
          this.sendMailGood(this.bytMailSubtabIndex);
        }
      } else {
        Param.getInstance().personalPackage.getKeyLeft();
      }
      this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      break;
    case 35:
      this.clearMove();
      this.tabStyleInstance.getTabCurrentKeyLeft();
      break;
    case 39:
      if (this.tabStyleInstance.TabFocuse && !this.ChooseJewel) {
        this.tabStyleInstance.getTabCurrentKeyLeft();
        oldIndex = this.tabStyleInstance.getTabCurrentIndex();
        this.bytTagMove = (byte) oldIndex;
        this.tagUseEvent();
        this.setSelectedButton((Hashtable) null, 0);
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyLeft();
        this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      } else if (this.rView.getViewFocal()) {
        this.rView.getViewCurrentKeyLeft();
        this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
      }
      break;
    case 42:
      this.tabStyleInstance.getTabCurrentKeyLeft();
      this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
      Param.getInstance().bytChatNoteType = this.bytTitleMove;
      this.shtWordMoveY = 0;
      this.clearMove();
      this.blnSetChatNote = true;
      this.setChatNote();
      break;
    case 58:
      if (this.bytTwoMenuState != 0) {
        return;
      }
      if (this.bytMoveType == 1) {
        this.logicPropKey((byte) 3);
      } else {
        if (this.bytPetMove >= 0) {--this.bytPetMove;
          if (this.bytPetMove < 0) {
            this.bytPetMove = 0;
          }
        }
        this.setInfoContent(Param.getInstance().hPetPackEquip, this.bytPetMove);
      }
      break;
    case 60:
      this.setButton(1, 0, 2);
      this.keyMenuSettingLeft();
      break;
    case 61:
      if (!this.isDrawSkillinfo) {
        this.tabStyleInstance.TabFocuse = true;
        this.tabStyleInstance.getTabCurrentKeyLeft();
        if (this.bytTitleMove != this.tabStyleInstance.getTabCurrentIndex()) {
          this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
          this.setSkill();
        }
      }
      break;
    case 63:
      this.tabStyleInstance.getTabCurrentKeyLeft();
      this.setTaskType();
      break;
    case 64:
      this.tabStyleInstance.getTabCurrentKeyLeft();
      break;
    case 65:
      this.logicPropKey((byte) 3);
    }
  }

  public void bytTagMove_Deal() {
    switch (this.bytTagMove) {
    case 0:
      Param.getInstance().bytDealGoods = 0;
      NetSend.getInstance().sendDealBegPack(Param.getInstance().intDealID, Param.getInstance().bytDealGoods);
      break;
    case 1:
      Param.getInstance().bytDealGoods = 3;
      NetSend.getInstance().sendDealBegPack(Param.getInstance().intDealID, Param.getInstance().bytDealGoods);
      break;
    case 2:
      Param.getInstance().bytDealGoods = 2;
      NetSend.getInstance().sendDealBegPack(Param.getInstance().intDealID, Param.getInstance().bytDealGoods);
      break;
    case 3:
      getInstance().setPetList();
      NetSend.getInstance().sendPetHandle((byte) 10, 0);
      break;
    case 4:
      Param.getInstance().bytDealGoods = 1;
      NetSend.getInstance().sendDealBegPack(Param.getInstance().intDealID, Param.getInstance().bytDealGoods);
    }
  }

  private void keyRightEvent() {
    byte oldIndex;
    byte curTabIndex;
    switch (this.bytMenuState) {
    case - 127 : if (StringManager.blnPageSeleted) {
        if (StringManager.cutPage + 1 <= StringManager.totalPage) {++StringManager.cutPage;
        }
      } else if (Param.getInstance().awardMustPackage != null && Param.getInstance().awardMustPackage.getFocal()) {
        Param.getInstance().awardMustPackage.getKeyRight();
      } else if (Param.getInstance().awardSelectPackage != null && Param.getInstance().awardSelectPackage.getFocal()) {
        Param.getInstance().awardSelectPackage.getKeyRight();
      }
      break;
    case - 113 : if (this.rightMenuTitle()) {
        this.clearMakeContent();
        this.getMakeSkillContent();
      }
      break;
    case - 81 : if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.getTabCurrentKeyRight();
        this.ChangeTabState();
      } else if (this.Shortcut.getFocal()) {
        this.Shortcut.getKeyRight();
      }
      break;
    case - 72 : case - 35 : this.updatePersonalShop((byte) 4);
      break;
    case - 70 : this.logicPropKey((byte) 4);
      break;
    case - 48 : this.clearMove();
      this.tabStyleInstance.getTabCurrentKeyRight();
      break;
    case - 43 : if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.getTabCurrentKeyRight();
      }
      if (Param.getInstance().npcShopBarPackage.getFocal()) {
        Param.getInstance().npcShopBarPackage.getKeyRight();
      }
      if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyRight();
      }
      this.setNpcStorageSelect();
      this.setNpcStorageButton(Macro.NPC_STEP_SELECT);
      break;
    case - 39 : if (Param.getInstance().npcShopBarTabStyle.TabFocuse) {
        Param.getInstance().npcShopBarTabStyle.getTabCurrentKeyRight();
      }
      if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.getTabCurrentKeyRight();
      }
      if (Param.getInstance().npcShopBarPackage.getFocal()) {
        Param.getInstance().npcShopBarPackage.getKeyRight();
        this.setNpcBusinessButton((byte) 2);
      }
      if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyRight();
        this.setNpcBusinessButton((byte) 3);
      }
      break;
    case - 33 : case - 32 : case - 31 : this.tabStyleInstance.getTabCurrentKeyRight();
      this.FriendTitleChoose();
      break;
    case - 11 : if (this.tabStyleInstance.TabFocuse) {
        oldIndex = this.tabStyleInstance.getTabCurrentIndex();
        this.tabStyleInstance.getTabCurrentKeyRight();
        this.setSelectedButton((Hashtable) null, 0);
        curTabIndex = this.tabStyleInstance.getTabCurrentIndex();
        if (Param.MALL_BOX_NUM[curTabIndex] > 0) {
          byte var10001 = Param.MALL_BOX_NUM[curTabIndex];
          Param.getInstance().personalPackage.reset(var10001);
        }
        this.setShangChengRes(curTabIndex);
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyRight();
        this.setSelectedButton((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
        getInstance().setInfoContent((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex())), Param.getInstance().personalPackage.getCellBoxIndex());
      }
      break;
    case - 7 : this.tabStyleInstance.getTabCurrentKeyRight();
      this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
      this.setWordMove();
      getInstance().refreshRoleInfo();
      break;
    case - 6 : this.rView.getViewCurrentKeyRight();
      break;
    case - 5 : this.setRoleSee(4);
      break;
    case 9:
      if (this.bytMoveType == 1) {++this.bytTagMove;
        this.blnCursor = false;
        if (this.bytTagMove > 4) {
          this.bytTagMove = 4;
        }
        this.bytTagMove_Deal();
      } else if (this.bytMoveType == 0) {
        byte var10000 = this.myDealBoxMove;
        DialogUI.getInstance();
        if (var10000 < 6 - 1) {++this.myDealBoxMove;
        }
      } else if (this.bytMoveType == 2) {
        this.logicPropKey((byte) 4);
      }
      break;
    case 10:
    case 33:
      if (this.bytTwoMenuState != 0) {
        return;
      }
      if (this.tabStyleInstance.TabFocuse) {
        this.tabStyleInstance.getTabCurrentKeyRight();
        oldIndex = this.tabStyleInstance.getTabCurrentIndex();
        if (this.bytTagMove != oldIndex) {
          this.bytTagMove = (byte) oldIndex;
          this.tagUseEvent();
          this.setSelectedButton((Hashtable) null, 0);
        }
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyRight();
        this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      } else if (this.rView.getViewFocal()) {
        oldIndex = this.rView.getViewCurrentIndex();
        this.rView.getViewCurrentKeyRight();
        this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
        this.rView.getViewCurrentIndex();
      }
      break;
    case 11:
      this.inlayHole.getKeyRight();
      this.inlayHole.setPopupShow();
      break;
    case 21:
    case 22:
    case 36:
    case 37:
    case 38:
      if (this.tabStyleInstance.TabFocuse) {
        oldIndex = this.tabStyleInstance.getTabCurrentIndex();
        this.tabStyleInstance.getTabCurrentKeyRight();
        curTabIndex = this.tabStyleInstance.getTabCurrentIndex();
        if (oldIndex != curTabIndex) {
          this.bytTagMove = (byte) curTabIndex;
          this.tagUseEvent();
          this.setSelectedButton((Hashtable) null, 0);
        }
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyRight();
        this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      } else if (this.rView.getViewFocal()) {
        this.rView.getViewCurrentKeyRight();
        this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
      }
      break;
    case 31:
      if (this.tabStyleInstance.TabFocuse) {
        oldIndex = this.tabStyleInstance.getTabCurrentIndex();
        this.tabStyleInstance.getTabCurrentKeyRight();
        curTabIndex = this.tabStyleInstance.getTabCurrentIndex();
        if (curTabIndex != oldIndex && curTabIndex != 3) {
          if (Param.getInstance().vMenuMemory != null && Param.getInstance().vMenuMemory.size() > oldIndex) {
            Param.getInstance().vMenuMemory.removeElementAt(oldIndex);
          }
          this.sendMailGood((byte) curTabIndex);
        }
      } else {
        Param.getInstance().personalPackage.getKeyRight();
      }
      this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      if (this.bytMailMove == 0) {
        if (this.bytMailSubtabIndex < 4) {++this.bytMailSubtabIndex;
          if (this.bytMailSubtabIndex != 4) {
            Param.getInstance().vMenuMemory.removeElementAt(Param.getInstance().vMenuMemory.size() - 1);
          }
          this.sendMailGood(this.bytMailSubtabIndex);
        }
      } else {
        Param.getInstance().personalPackage.getKeyRight();
      }
      this.setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      break;
    case 35:
      this.clearMove();
      this.tabStyleInstance.getTabCurrentKeyRight();
      break;
    case 39:
      if (this.tabStyleInstance.TabFocuse && !this.ChooseJewel) {
        this.tabStyleInstance.getTabCurrentKeyRight();
        oldIndex = this.tabStyleInstance.getTabCurrentIndex();
        this.bytTagMove = (byte) oldIndex;
        this.tagUseEvent();
        this.setSelectedButton((Hashtable) null, 0);
      } else if (Param.getInstance().personalPackage.getFocal()) {
        Param.getInstance().personalPackage.getKeyRight();
        this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      } else if (this.rView.getViewFocal()) {
        this.rView.getViewCurrentKeyRight();
        this.setSelectedButton(Param.getInstance().hPackageEquip, this.rView.getViewCurrentIndex());
      }
      break;
    case 42:
      this.tabStyleInstance.getTabCurrentKeyRight();
      this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
      Param.getInstance().bytChatNoteType = this.bytTitleMove;
      this.shtWordMoveY = 0;
      this.clearMove();
      this.blnSetChatNote = true;
      this.setChatNote();
      break;
    case 58:
      if (this.bytTagPlace == 1) {
        this.bytTagIndex = 0;
      }
      if (this.bytTwoMenuState != 0) {
        return;
      }
      if (this.bytMoveType == 1) {
        this.logicPropKey((byte) 4);
      } else if (this.bytMoveType == 0) {
        if (this.bytPetMove <= 3) {++this.bytPetMove;
          if (this.bytPetMove > 3) {
            this.bytPetMove = 3;
          }
        }
        this.setInfoContent(Param.getInstance().hPetPackEquip, this.bytPetMove);
      }
      break;
    case 60:
      this.setButton(1, 0, 2);
      this.keyMenuSettingRight();
      break;
    case 61:
      if (!this.isDrawSkillinfo) {
        this.tabStyleInstance.TabFocuse = true;
        this.tabStyleInstance.getTabCurrentKeyRight();
        if (this.bytTitleMove != this.tabStyleInstance.getTabCurrentIndex()) {
          this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
          this.setSkill();
        }
      }
      break;
    case 63:
      this.tabStyleInstance.getTabCurrentKeyRight();
      this.setTaskType();
      break;
    case 64:
      this.tabStyleInstance.getTabCurrentKeyRight();
      break;
    case 65:
      this.logicPropKey((byte) 4);
    }
  }

  private void keyNum2Event() {
    switch (this.bytMenuState) {
    case - 44 : if (Param.getInstance().vCommonList == null) {
        return;
      } else if (this.bytTwoMenuState != 0 && this.strOneDescribeChar == null && this.intTimer > 0) {
        return;
      } else if (this.shtWordMoveY < 0) {
        this.bytWordMoveStep = -4;
      } else if (this.shtWordMoveY >= 2) {
        this.bytWordMoveStep = 2;
      } else {
        this.bytWordMoveStep = 0;
      }
    case - 6 : default:
    }
  }

  private void keyNum8Event() {
    switch (this.bytMenuState) {
    case - 44 : if (Param.getInstance().vCommonList == null) {
        return;
      } else if (this.bytTwoMenuState != 0 && this.strOneDescribeChar == null) {
        return;
      } else {
        this.bytWordMoveStep = 4;
        this.intTimer = 0;
      }
    case - 6 : default:
    }
  }

  private void keyNum5Event() {
    switch (this.bytMenuState) {
    case - 44 : default:
    }
  }

  public void keyNum1Event() {
    switch (this.bytMenuState) {
    case 10:
    case 36:
    case 37:
    case 38:
    case 39:
      if (Param.getInstance().playerColne != null) {
        switch (Param.getInstance().playerColne.bytDirection) {
        case 1:
          RoleViewStyle.ROLE_DIRECTION = 4;
          break;
        case 2:
          RoleViewStyle.ROLE_DIRECTION = 3;
          break;
        case 3:
          RoleViewStyle.ROLE_DIRECTION = 1;
          break;
        case 4:
          RoleViewStyle.ROLE_DIRECTION = 2;
        }
        byte var10002 = (byte) RoleViewStyle.ROLE_DIRECTION;
        Param.getInstance().playerColne.pushTask((byte) 0, var10002, (byte) 1);
      }
    default:
    }
  }

  public void keyNum3Event() {
    switch (this.bytMenuState) {
    case 10:
    case 36:
    case 37:
    case 38:
    case 39:
      if (Param.getInstance().playerColne != null && Param.getInstance().playerColne != null) {
        switch (Param.getInstance().playerColne.bytDirection) {
        case 1:
          RoleViewStyle.ROLE_DIRECTION = 3;
          break;
        case 2:
          RoleViewStyle.ROLE_DIRECTION = 4;
          break;
        case 3:
          RoleViewStyle.ROLE_DIRECTION = 2;
          break;
        case 4:
          RoleViewStyle.ROLE_DIRECTION = 1;
        }
        byte var10002 = (byte) RoleViewStyle.ROLE_DIRECTION;
        Param.getInstance().playerColne.pushTask((byte) 0, var10002, (byte) 1);
      }
    default:
    }
  }

  private void keyNoneEvent() {
    switch (this.bytMenuState) {
    case - 6 : default:
    }
  }

  private void keyMenuSettingLeft() {
    switch (this.bytSetWordMove) {
    case 0:
      if (this.bytSetShow > 0) {--this.bytSetShow;
      } else {
        this.bytSetShow = (byte)(Pram.STR_SHOW_EFFECT.length - 1);
      }
      break;
    case 1:
      if (this.bytSetChannel > 0) {--this.bytSetChannel;
      } else {
        this.bytSetChannel = (byte)(Pram.STR_OPTION_OPENANDCLOSE.length - 1);
      }
      break;
    case 2:
      if (this.bytShowName > 0) {--this.bytShowName;
      } else {
        this.bytShowName = (byte)(Pram.STR_SHOWNAME_OPTION.length - 1);
      }
      break;
    case 3:
      if (this.bytSetWeather > 0) {--this.bytSetWeather;
      } else {
        this.bytSetWeather = (byte)(Pram.STR_OPTION_OPENANDCLOSE.length - 1);
      }
      break;
    case 4:
      if (this.bytSetShowRole > 0) {--this.bytSetShowRole;
      } else {
        this.bytSetShowRole = (byte)(Pram.STR_OPTION_OPENANDCLOSE.length - 1);
      }
      break;
    case 5:
      if (this.bytAutoWalk > 0) {--this.bytAutoWalk;
      } else {
        this.bytAutoWalk = (byte)(Pram.STR_OPTION_OPENANDCLOSE.length - 1);
      }
      break;
    case 6:
      if (this.bytAutoSelect > 0) {--this.bytAutoSelect;
      } else {
        this.bytAutoSelect = (byte)(Pram.STR_OPTION_OPENANDCLOSE.length - 1);
      }
    }
    this.keymenuSettingSave();
  }

  private void keyMenuSettingRight() {
    switch (this.bytSetWordMove) {
    case 0:
      ++this.bytSetShow;
      if (this.bytSetShow > Pram.STR_SHOW_EFFECT.length - 1) {
        this.bytSetShow = 0;
      }
      break;
    case 1:
      ++this.bytSetChannel;
      if (this.bytSetChannel > Pram.STR_OPTION_OPENANDCLOSE.length - 1) {
        this.bytSetChannel = 0;
      }
      break;
    case 2:
      ++this.bytShowName;
      if (this.bytShowName > Pram.STR_SHOWNAME_OPTION.length - 1) {
        this.bytShowName = 0;
      }
      break;
    case 3:
      ++this.bytSetWeather;
      if (this.bytSetWeather > Pram.STR_OPTION_OPENANDCLOSE.length - 1) {
        this.bytSetWeather = 0;
      }
      break;
    case 4:
      ++this.bytSetShowRole;
      if (this.bytSetShowRole > Pram.STR_OPTION_OPENANDCLOSE.length - 1) {
        this.bytSetShowRole = 0;
      }
      break;
    case 5:
      ++this.bytAutoWalk;
      if (this.bytAutoWalk > Pram.STR_OPTION_OPENANDCLOSE.length - 1) {
        this.bytAutoWalk = 0;
      }
      break;
    case 6:
      ++this.bytAutoSelect;
      if (this.bytAutoSelect > Pram.STR_OPTION_OPENANDCLOSE.length - 1) {
        this.bytAutoSelect = 0;
      }
    }
    this.keymenuSettingSave();
  }

  private void keymenuSettingSave() {
    this.setData[0] = (byte)(this.bytSetChannel + 1);
    this.setData[1] = (byte)(this.bytSetWeather + 1);
    this.setData[2] = (byte)(this.bytSetShowRole + 1);
    this.setData[3] = (byte)(this.bytSetShow + 1);
    this.setData[4] = (byte)(this.bytShowName + 1);
    this.setData[5] = (byte)(this.bytAutoWalk + 1);
    this.setData[6] = (byte)(this.bytAutoSelect + 1);
  }

  private byte getPageType() {
    byte _type;
    if (Param.getInstance().shtAllPage <= 1) {
      _type = 1;
    } else if (Param.getInstance().shtNoncePage <= 1) {
      _type = 2;
    } else if (Param.getInstance().shtNoncePage >= Param.getInstance().shtAllPage) {
      _type = 3;
    } else {
      _type = 4;
    }
    return _type;
  }

  private void setRoleSee() {
    this.shtRectUpH = 60;
    this.shtPropRectW = 23;
    byte _w = 0;
    if (Macro.SCREEN_WIDTH > 210) {
      this.shtRectUpH = 80;
      _w = 10;
    }
    this.shtRectDownH = (short)(Macro.SCREEN_HEIGHT - (Macro.FONTHEIGHT + 3 + this.shtRectUpH + Macro.FONTHEIGHT + 28));
    this.shtRoleRectX = (short)((Macro.SCREEN_WIDTH - (50 + _w + 4 * this.shtPropRectW)) / 2);
    this.shtRoleRectY = (short)(Macro.FONTHEIGHT + 3 + (this.shtRectUpH - 54) / 2);
    this.shtPropRectX = (short)(this.shtRoleRectX + 50 + _w);
    this.shtPropRectY = this.shtRoleRectY;
  }

  private void initProperty() {
    this.bytMoveType = 0;
    this.bytTitleMove = 0;
    this.strsTitle = IDefines.PROPERTY_UI_TITLE_NAME;
    this.setTitlePlace((byte) this.strsTitle.length);
    this.tabStyleInstance.initTabStyle((short) 4, (short) 38, (short) (Macro.SCREEN_WIDTH - 8), (short) 32, this.strsTitle, this.bytTitleMove);
    this.tabStyleInstance.TabFocuse = true;
    this.setGrrdTableFrom();
    this.Font_Show_Width = this.fromTable.getCell(2, 1).getCellW() - 24;
    if (this.bytTitleMove == 0) {
      this.initBase();
    }
    Param.getInstance().playerColne = ORPMe.ME.colnePlayerBaseData();
    Param.getInstance().playerColne.pushTask((byte) 0, Param.getInstance().playerColne.bytDirection, (byte) 1);
    this.setButton(1, 100, 2);
    PowerHub.requestSelf();
  }

  /** May chu tra luc chien cua minh: ve lai tab dang mo (Co ban / Chien dau) neu dang o man thuoc tinh. */
  public void refreshPower() {
    if (this.bytMenuState != -7) {
      return;
    }
    if (this.bytTitleMove == 0) {
      this.initBase();
    } else if (this.bytTitleMove == 1) {
      this.initFrightingDate();
    }
  }

  /** Be rong / vi tri khung noi dung man hinh thuoc tinh nhan vat: gioi han ~700 diem va can giua (man lon khong bi keo gian). */
  private int riW() {
    return Math.min(this.fromTable.getCell(2, 1).getCellW() - 8, 960);   // truoc cap 700: khung noi dung hep hon hop thoai, le trai trong
  }

  private int riX() {
    int cw = this.fromTable.getCell(2, 1).getCellW();
    return this.fromTable.getCell(2, 1).getCellX() + (cw - this.riW()) / 2;
  }

  private void drawRoleTitlTabBG(Graphics g, String title) {
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
    LayoutStyle.getInstance().drawEarBox(g, title, 16762434, IDefines.GLOBAL_UI_MAIN_TITLEBOX_X, 0, IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH, 30);
    this.tabStyleInstance.drawTabStyle(g);
    LayoutStyle.getInstance().drawBeforeBackGround(this.riX(), this.tabStyleInstance.GettabBottomY, this.riW(), Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_PANEL
    });
    int _fontx = this.riX() + this.riW() - ScrollText.arrowhead_width - 2;
    int _fonty = this.tabStyleInstance.GettabBottomY;
    int _frameh = Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31;
    DCanvas.getInstance().setOptionSpoolr(g, _fontx, _fonty, _fonty + _frameh, this.bytWordMaxH, this.shtMenuMoveLength, this.getOneMove(), false);
  }

  private Image roleBigBuf;
  private int[] roleBigB, roleBigW, roleBigD;

  /** Ve nhan vat phong to nguyen lan (toi da x3) vao giua khung (cx, cy = giua khung), nen trong suot khong vien mau. */
  private void drawRoleBig(Graphics g, ORole role, int cx, int cy, int frameH) {
    int k = Math.max(1, Math.min(3, frameH / 56));
    if (k <= 1) {
      role.draw(g, cx, cy);
      return;
    }
    try {
      final int W = 100, H = 100, AX = 50, AY = 84;
      if (this.roleBigBuf == null) {
        this.roleBigBuf = Image.createImage(W, H);
        this.roleBigB = new int[W * H];
        this.roleBigW = new int[W * H];
        this.roleBigD = new int[W * H * k * k];
      }
      if (this.roleBigD.length != W * H * k * k) this.roleBigD = new int[W * H * k * k];
      Graphics ig = this.roleBigBuf.getGraphics();
      ig.setClip(0, 0, W, H);
      ig.setColor(0x000000);
      ig.fillRect(0, 0, W, H);
      role.draw(ig, AX, AY);
      this.roleBigBuf.getRGB(this.roleBigB, 0, W, 0, 0, W, H);
      ig.setColor(0xFFFFFF);
      ig.fillRect(0, 0, W, H);
      role.draw(ig, AX, AY);
      this.roleBigBuf.getRGB(this.roleBigW, 0, W, 0, 0, W, H);
      int dw = W * k;
      for (int y = 0; y < H; ++y) {
        for (int x = 0; x < W; ++x) {
          int cb = this.roleBigB[y * W + x], cw = this.roleBigW[y * W + x];
          int d = (((cw >> 16) & 255) - ((cb >> 16) & 255) + ((cw >> 8) & 255) - ((cb >> 8) & 255) + (cw & 255) - (cb & 255)) / 3;
          int a = 255 - d;
          int o = 0;
          if (a > 8) {
            int r = Math.min(255, ((cb >> 16) & 255) * 255 / a);
            int gg = Math.min(255, ((cb >> 8) & 255) * 255 / a);
            int bb = Math.min(255, (cb & 255) * 255 / a);
            o = (a << 24) | (r << 16) | (gg << 8) | bb;
          }
          for (int dy = 0; dy < k; ++dy) {
            int di = (y * k + dy) * dw + x * k;
            for (int dx = 0; dx < k; ++dx) this.roleBigD[di + dx] = o;
          }
        }
      }
      Image big = Image.createRGBImage(this.roleBigD, dw, H * k, true);
      g.drawImage(big, cx - AX * k, cy + frameH / 4 - AY * k + 0, 20);
    } catch (Throwable t) {
      role.draw(g, cx, cy);
    }
  }

  private void initBase() {
    this.clearMove();
    if (Macro.SCREEN_HEIGHT < 290) {
      this.blnRoleInfo = true;
    }
    this.setRoleAttribute(0);
    int _frameHeight = Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - (this.tabStyleInstance.GettabBottomY + Macro.FONTW + 110 + 2 - this.tabStyleInstance.GettabBottomY) - 6 - 2;
    if (this.blnRoleInfo) {
      this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31 - Macro.FONTHEIGHT) / Macro.FONTHEIGHT);
    } else {
      this.bytWordMaxH = (byte)((_frameHeight - 4) / Macro.FONTHEIGHT);
    }
    this.shtMenuMoveLength = (short) this.strOneDescribeChar.length;
    this.role_framex = (short)(this.riX() + 8);
    this.role_framey = (short)(this.tabStyleInstance.GettabBottomY + 8);
    this.role_framew = (short) Math.max(120, this.riW() - 8 - 8 - 4 - 282);
    if (!this.blnRoleInfo) {
      // do bang Ten/Phai/Cap... theo co chu that (truoc co dinh 282 -> chu to thi bang tran ra ngoai khung)
      this.role_framex = (short)(this.riX() + 12);
      LayoutStyle.getInstance().setFont(IDefines.PRORERTY_UI_BASICDATE, this.PRORERTY_UI_EXPLAIN, this.riX(), this.role_framey + 2);
      LayoutStyle.getInstance().highlightRow = -1;   // luc chien ve rieng duoi nhan vat
      int _tableX = this.riX() + this.riW() - 14 - LayoutStyle.getInstance().FontFramWidth;
      this.role_framew = (short) Math.max(120, _tableX - 10 - this.role_framex);
    }
    this.role_frameh = (short)Math.max(105 > LayoutStyle.getInstance().FontFramHeight ? 113 : LayoutStyle.getInstance().FontFramHeight + 8, Macro.SCREEN_HEIGHT >= 460 ? 150 : 113);
    LayoutStyle.getInstance().setFont(IDefines.PRORERTY_UI_BASICDATE, this.PRORERTY_UI_EXPLAIN, this.role_framex + this.role_framew + (this.blnRoleInfo ? 2 : 10), this.role_framey + 2);
    LayoutStyle.getInstance().highlightRow = -1;
    if (this.blnRoleInfo) {
      this.scrolltext = new ScrollText(this.getText, this.role_framex + this.role_framew, this.role_framey, Macro.SCREEN_WIDTH - this.role_framex - this.role_framew - 10, this.bytWordMaxH * Macro.FONTHEIGHT, 16762434, (byte) 0);
    } else {
      // Vung chu dung dung khung vien ve o drawRoleInfo (truoc day lech xuong duoi khung khi man hinh ngang)
      int _boxY = this.roleInfoBoxY();
      int _boxH = this.roleInfoBoxH();
      this.bytWordMaxH = (byte) Math.max(1, (_boxH - 8) / Macro.FONTHEIGHT);
      this.scrolltext = new ScrollText(this.getText, this.riX() + 12 + 4, _boxY + 4, this.riW() - 24 - 8, _boxH - 8, 16762434, (byte) 0);
    }
  }

  /** Khung chu thong tin (HP/MP/Exp...) o tab Co Ban: ngay duoi o nhan vat, keo toi day bang. */
  private int roleInfoBoxY() {
    return this.role_framey + this.role_frameh + 2;
  }

  private int roleInfoBoxH() {
    int bottom = Macro.SCREEN_HEIGHT - 31 - 4;
    return Math.max(Macro.FONTHEIGHT + 8, bottom - this.roleInfoBoxY());
  }

  /** Dai "Luc Chien" tren dau tab chi so: cao 1 dong chu + le. */
  private int powerBannerH() {
    return Macro.FONTHEIGHT + 10;
  }

  /** Dai Luc Chien: nen do son vien vang, chu vang dam (giong o dang chon cua giao dien cu). */
  private void drawPowerBanner(int x, int y, int w) {
    int h = this.powerBannerH() - 4;
    DrawBase.drawBox(x, y, w, h, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_WINE
    },
    true);
    int ty = y + (h - Macro.FONTHEIGHT >> 1);
    DrawBase.drawString("LỰC CHIẾN", x + 10, ty, IDefines.UI_THEME_TEXT, 20);
    DrawBase.drawString(PowerHub.myPowerText(), x + w - 10, ty, IDefines.UI_THEME_GOLD, 24);
  }

  /** Huy hieu Luc chien canh giua (cx), dinh y: nen toi vien vang, kiem cheo + so vang. */
  private void drawPowerBadge(int cx, int y) {
    String lab = "Lực chiến";
    String val = PowerHub.myPowerText();
    int fh = Macro.FONTHEIGHT;
    int w = Macro.font.stringWidth(lab) + Macro.font.stringWidth(val) + 40;
    int h = fh + 6;
    int x = cx - (w >> 1);
    UiSkin.glass(x, y, w, h, 0x1A0E06, 210);
    Graphics g = DCanvas.gameG;
    g.setColor(0xD9A441);
    g.drawRoundRect(x, y, w - 1, h - 1, h >> 1, h >> 1);
    // bieu tuong vien ngoc do nho (Dragon Point Ruby)
    int ix = x + 9, iy = y + (h >> 1);
    DrawBase.fillTriangle(ix, iy, ix + 6, iy - 6, ix + 12, iy, 0xFF5A4A);
    DrawBase.fillTriangle(ix, iy, ix + 6, iy + 6, ix + 12, iy, 0xB0201A);
    int tx = ix + 18;
    UiSkin.text(lab, tx, y + 3, UiSkin.TEXT_MUTED);
    UiSkin.shadowText(val, tx + Macro.font.stringWidth(lab) + 6, y + 3, 0xFFD45A);
  }

  private void initFrightingDate() {
    this.clearMove();
    this.setRoleAttribute(1);
    int _top = this.tabStyleInstance.GettabBottomY + 6 - 2;   // luc chien da o tab Co Ban
    int _h = Macro.SCREEN_HEIGHT - 31 - 2 - _top;
    this.bytWordMaxH = (byte) Math.max(1, _h / Macro.FONTHEIGHT);
    this.shtMenuMoveLength = (short) this.strOneDescribeChar.length;
    // chu kem (cream) tren soc nau dam: truoc la chu trang tren soc nau sang -> choi, kho doc
    this.scrolltext = new ScrollText(this.getText, this.riX() + 12 + 6, _top, this.riW() - 24 - 12, _h, IDefines.UI_THEME_TEXT, (byte) 0);
    this.setButton(1, 100, 2);
  }

  public void initState() {
    this.clearMove();
    this.shtMenuMoveLength = 0;
    short movelength = 0;
    if (ORPMe.ME.strsBuff != null && !ORPMe.ME.strsBuff.equals("") && ORPMe.ME.intsBuff != null) {
      this.getstrsBuffLeng = (byte) ORPMe.ME.strsBuff.length;
      movelength += (short) ORPMe.ME.strsBuff.length;
    }
    if (ORPMe.ME.strsDeBuff != null && !ORPMe.ME.strsDeBuff.equals("") && ORPMe.ME.intsDeBuff != null) {
      this.getstrsDeBuffLeng = (byte) ORPMe.ME.strsDeBuff.length;
      movelength += (short) ORPMe.ME.strsDeBuff.length;
    }
    this.shtMenuMoveLength = movelength;
    this.pointY = this.tabStyleInstance.GettabBottomY + Macro.FONTHEIGHT + 4;
    this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.pointY - 31) / Macro.FONTHEIGHT);
    if (this.shtMenuMoveLength > 0) {
      this.setButton(1, 7, 2);
    }
  }

  private void initHonour() {
    this.setRoleAttribute(3);
    this.scrolltext = new ScrollText(this.getText, this.riX() + 12, this.tabStyleInstance.GettabBottomY + 6 - 2, this.riW() - 24, Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31, 16777215, (byte) 0);
  }

  private void drawRoleInfo(Graphics g) {
    this.drawRoleTitlTabBG(g, "Thuộc tính nhân vật");
    this.bytTitleMove = this.tabStyleInstance.getTabCurrentIndex();
    int _frameX = this.riX() + 12;
    int _frameWidth = this.riW() - 24;
    this.shtOneMenuRoll = 0;
    int i;
    int _fonty;
    if (this.bytTitleMove == 0) {
      LayoutStyle.getInstance().drawBeforeBackGround(this.riX(), this.tabStyleInstance.GettabBottomY, this.riW(), Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31, new int[] {
        IDefines.UI_THEME_GOLD,
        IDefines.UI_THEME_PANEL_DARK,
        IDefines.UI_THEME_PANEL
      });
      DrawBase.drawBox(this.role_framex, this.role_framey, this.role_framew, this.role_frameh, new int[] {
        IDefines.UI_THEME_BACKGROUND,
        IDefines.UI_THEME_PANEL_LIGHT
      },
      true);
      if (ORPMe.ME.blnPlayerResOK) {
        int var10002 = this.role_framex + (this.role_framew >> 1);
        // chan nhan vat cach day khung 1 khoang (truoc dat sat day -> vu khi/chan bi cat)
        int var10003 = this.role_framey + (this.role_frameh >> 1) + (this.role_frameh >> 2) - Math.max(8, this.role_frameh / 12) - ((Macro.FONTHEIGHT + 6) >> 1);   // chua cho huy hieu luc chien
        this.drawRoleBig(g, Param.getInstance().playerColne, var10002, var10003, this.role_frameh);
      }
      // luc chien noi bat ngay duoi chan nhan vat (kieu game mobile): huy hieu vang, so to
      this.drawPowerBadge(this.role_framex + (this.role_framew >> 1), this.role_framey + this.role_frameh - Macro.FONTHEIGHT - 8);
      if (this.blnRoleInfo) {
        for (i = 0; i < this.bytWordMaxH; ++i) {
          DrawBase.drawBox(this.role_framex + this.role_framew, this.role_framey + i * Macro.FONTHEIGHT, Macro.SCREEN_WIDTH - this.role_framex - this.role_framew - 10, Macro.FONTHEIGHT, new int[] {
            i % 2 == 0 ? 16314576 : 15195580
          },
          true);
        }
        this.scrolltext.drawBread(g);
      } else {
        LayoutStyle.getInstance().drawFontFrame(g);
        i = this.roleInfoBoxY();
        _fonty = this.roleInfoBoxH();
        DrawBase.drawBox(_frameX, i, _frameWidth, _fonty, new int[] {
          IDefines.UI_THEME_GOLD,
          IDefines.UI_THEME_PANEL_DARK,
          IDefines.UI_THEME_PANEL_LIGHT,
          IDefines.UI_THEME_PANEL
        },
        true);
        this.scrolltext.drawBread(g);
      }
    } else {
      int _timex;
      if (this.bytTitleMove == 1) {
        i = this.tabStyleInstance.GettabBottomY + 6 - 2;
        _fonty = this.riW() - 24;
        LayoutStyle.getInstance().drawBeforeBackGround(this.riX(), this.tabStyleInstance.GettabBottomY, this.riW(), Macro.SCREEN_HEIGHT - this.tabStyleInstance.GettabBottomY - 31, new int[] {
          IDefines.UI_THEME_GOLD,
          IDefines.UI_THEME_PANEL_DARK,
          IDefines.UI_THEME_PANEL
        });
        DrawBase.setClip(_frameX, i, _fonty, Macro.SCREEN_HEIGHT - 31 - 2 - i);
        for (_timex = 0; _timex < this.bytWordMaxH + 1; ++_timex) {
          DrawBase.drawBox(_frameX, i + _timex * Macro.FONTHEIGHT, _fonty, Macro.FONTHEIGHT, new int[] {
            _timex % 2 == 0 ? IDefines.UI_THEME_PANEL_DARK : IDefines.UI_THEME_PANEL
          },
          true);
        }
        DrawBase.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
        this.scrolltext.drawBread(g);
      } else if (this.bytTitleMove == 2) {
        this.scrolltext.drawBread(g);
      } else if (this.bytTitleMove == 3) {
        int _fontNamex = 12;
        _fonty = this.tabStyleInstance.GettabBottomY + Macro.FONTHEIGHT + 4;
        _timex = 6 + (Macro.SCREEN_WIDTH - 12) - 6 - (Macro.FONTW << 2);
        if (ORPMe.ME.strsBuff != null && !ORPMe.ME.strsBuff.equals("") && ORPMe.ME.intsBuff != null || ORPMe.ME.strsDeBuff != null && !ORPMe.ME.strsDeBuff.equals("") && ORPMe.ME.intsDeBuff != null) {
          DrawBase.drawBox(6, this.tabStyleInstance.GettabBottomY + 1, Macro.SCREEN_WIDTH - 12, Macro.FONTHEIGHT + 4, new int[] {
            IDefines.UI_THEME_PANEL_LIGHT
          },
          true);
          DrawBase.drawString("Tên", 12, this.tabStyleInstance.GettabBottomY + 3, 16762434, 20);
          DrawBase.drawString("Thời hạn", 6 + (Macro.SCREEN_WIDTH - 12) - 6, this.tabStyleInstance.GettabBottomY + 3, 16762434, 24);
          LayoutStyle.getInstance().drawSelectBox(10, _fonty + this.shtOneMenuMove * Macro.FONTHEIGHT, StringManager.getNewLineW() + 6, Macro.FONTHEIGHT);
        }
        if (ORPMe.ME.strsBuff != null && !ORPMe.ME.strsBuff.equals("") && ORPMe.ME.intsBuff != null) {
          for (i = 0; i < ORPMe.ME.strsBuff.length; ++i) {
            StringManager.drawWordRightToLeft(ORPMe.ME.strsBuff[i][0], _fontNamex, _fonty, Macro.SCREEN_WIDTH - 12 >> 1, 16762434, 1, this.shtOneMenuMove == i);
            StringManager.drawWordRightToLeft(ORPMe.ME.intsBuff[i][1] / 1000 + GameUI.STRING_CUE_SEC, _timex, _fonty, Macro.FONTW << 2, 16762434, 1, this.shtOneMenuMove == i);
            _fonty += Macro.FONTHEIGHT;
          }
        }
        if (ORPMe.ME.strsDeBuff != null && !ORPMe.ME.strsDeBuff.equals("") && ORPMe.ME.intsDeBuff != null) {
          for (i = 0; i < ORPMe.ME.strsBuff.length; ++i) {
            StringManager.drawWordRightToLeft(ORPMe.ME.strsDeBuff[i][0], _fontNamex, _fonty, Macro.SCREEN_WIDTH - 12 >> 1, 16762434, 1, this.shtOneMenuMove == i);
            StringManager.drawWordRightToLeft(ORPMe.ME.intsDeBuff[i][1] / 1000 + GameUI.STRING_CUE_SEC, _timex, _fonty, Macro.FONTW << 2, 16762434, 1, this.shtOneMenuMove == i);
            _fonty += Macro.FONTHEIGHT;
          }
        }
      }
    }
  }

  public void initOptionList(Vector optionList, int listStartX, int listStartY) {
    this.clearMove();
    this.shtMenuMoveLength = 0;
    if (optionList != null) {
      this.shtMenuMoveLength = (short) optionList.size();
    }
    this.pointY = listStartY + Macro.FONTHEIGHT + 4;
    this.bytWordMaxH = (byte)((Macro.SCREEN_HEIGHT - this.pointY - 31) / Macro.FONTHEIGHT);
  }

  public void refreshRoleInfo() {
    if (this.bytTitleMove == 0) {
      this.initBase();
    } else if (this.bytTitleMove == 1) {
      this.initFrightingDate();
    } else if (this.bytTitleMove == 2) {
      this.initHonour();
    } else if (this.bytTitleMove == 3) {
      this.initState();
    }
  }

  private void setRoleEquip() {
    this.shtRectUpH = 60;
    this.shtPropRectW = 23;
    this.shtRectUpH = 90;
    this.shtRectDownH = (short)(Macro.SCREEN_HEIGHT - (Macro.FONTHEIGHT * 2 + this.shtRectUpH + 31));
    this.shtRoleRectX = (short)((Macro.SCREEN_WIDTH - 46) / 2);
    this.shtRoleRectY = (short)(Macro.FONTHEIGHT + 3 + (this.shtRectUpH - 54) / 2);
    this.shtPropRectX = (short)((Macro.SCREEN_WIDTH - 36) / 2 - 50);
    this.shtPropUpRX = (short)((Macro.SCREEN_WIDTH + 36) / 2 + 30);
    this.shtPropRectY = (short)(Macro.FONTHEIGHT + 3 + (this.shtRectUpH - 84) / 2);
    this.shtPropRect2X = (short)((Macro.SCREEN_WIDTH - 57 - 2) / 2);
    this.shtPropRect2Y = (short)(this.shtRoleRectY + 54);
    this.setPropRect((short)(Macro.FONTHEIGHT * 2 + 3 + this.shtRectUpH + 36), this.shtRectDownH);
  }

  private void setTradeEquip() {
    this.shtRectUpH = 60;
    this.shtPropRectW = 23;
    this.shtRectUpH = 90;
    this.shtRectDownH = (short)(Macro.SCREEN_HEIGHT - (Macro.FONTHEIGHT * 2 + this.shtRectUpH + 31));
    this.shtRoleRectX = (short)((Macro.SCREEN_WIDTH - 46) / 2);
    this.shtRoleRectY = (short)(Macro.FONTHEIGHT + 3 + (this.shtRectUpH - 54) / 2);
    this.shtPropRectX = (short)((Macro.SCREEN_WIDTH - 36) / 2 - 50);
    this.shtPropUpRX = (short)((Macro.SCREEN_WIDTH + 36) / 2 + 30);
    this.shtPropRectY = (short)(Macro.FONTHEIGHT + 3 + (this.shtRectUpH - 84) / 2);
    this.shtPropRect2X = (short)((Macro.SCREEN_WIDTH - 57 - 2) / 2);
    this.shtPropRect2Y = (short)(this.shtRoleRectY + 54);
    this.setPropRect((short)(Macro.FONTHEIGHT * 2 + 3 + this.shtRectUpH + 36 + 15), this.shtRectDownH);
  }

  public void drawPackTag(Graphics g) {
    g.translate(0, this.MoveUp);
    short col_count = 1;
    short row_count = 4;
    GridTable gridTable = new GridTable((short) 0, (short) 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT, row_count, col_count, new short[] {
      35,
      7,
      13,
      35
    },
    new short[] {
      100
    });
    short tag_button_col = 5;
    short tag_button_row = 1;
    GridCell tagButtonCell = gridTable.getCell(3, 1);
    GridTable tagButtonTable = new GridTable(tagButtonCell.getCellX(), tagButtonCell.getCellY(), tagButtonCell.getCellW(), tagButtonCell.getCellH(), tag_button_row, tag_button_col, new short[] {
      100
    },
    new short[] {
      23,
      18,
      18,
      18,
      23
    });
    this.tagEquitCell = tagButtonTable.getCell(1, 1);
    this.tag_equit_x = this.tagEquitCell.getCellX() + this.BORDER_PADDING;
    this.tag_equit_y = this.tagEquitCell.getCellY() + this.BORDER_PADDING * 2;
    this.tag_rect_w = this.tagEquitCell.getCellW() - this.BORDER_PADDING * 4;
    this.tag_rect_h = this.tagEquitCell.getCellH() - this.BORDER_PADDING * 4;
    DrawBase.fillRoundRect(this.tag_equit_x + 10, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, this.bytTagMove == 0 ? this.selectBgColor: this.tag_color);
    DrawBase.drawRoundRect(this.tag_equit_x + 10, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, 16744448);
    DrawBase.DrawString(STR_PACK_LIST[0], this.tagEquitCell.getCellX(), this.tagEquitCell.getCellY(), this.tagEquitCell.getCenterX() + 8, this.tagEquitCell.getCenterY(), this.tagEquitCell.getCellW(), this.tagEquitCell.getCellH(), (short) 0, 0);
    GridCell tagSpeCell = tagButtonTable.getCell(1, 2);
    this.tag_spe_x = tagSpeCell.getCellX() + this.BORDER_PADDING;
    DrawBase.fillRoundRect(this.tag_spe_x, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, this.bytTagMove == 1 ? this.selectBgColor: this.tag_color);
    DrawBase.drawRoundRect(this.tag_spe_x, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, 16744448);
    DrawBase.DrawString(STRING_TITLE_TASK, tagSpeCell.getCellX(), tagSpeCell.getCellY(), tagSpeCell.getCenterX() + 4, tagSpeCell.getCenterY(), tagSpeCell.getCellW(), tagSpeCell.getCellH(), (short) 0, 0);
    GridCell tagDataCell = tagButtonTable.getCell(1, 3);
    this.tag_data_x = tagDataCell.getCellX() + this.BORDER_PADDING;
    DrawBase.fillRoundRect(this.tag_data_x, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, this.bytTagMove == 2 ? this.selectBgColor: this.tag_color);
    DrawBase.drawRoundRect(this.tag_data_x, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, 16744448);
    DrawBase.DrawString(STR_PACK_LIST[2], tagDataCell.getCellX(), tagDataCell.getCellY(), tagDataCell.getCenterX() + 4, tagDataCell.getCenterY(), tagDataCell.getCellW(), tagDataCell.getCellH(), (short) 0, 0);
    GridCell tagPetCell = tagButtonTable.getCell(1, 4);
    this.tag_pet_x = tagPetCell.getCellX() + this.BORDER_PADDING;
    DrawBase.fillRoundRect(this.tag_pet_x, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, this.bytTagMove == 3 ? this.selectBgColor: this.tag_color);
    DrawBase.drawRoundRect(this.tag_pet_x, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, 16744448);
    DrawBase.DrawString("Sủng vật", tagPetCell.getCellX(), tagPetCell.getCellY(), tagPetCell.getCenterX() + 4, tagPetCell.getCenterY(), tagPetCell.getCellW(), tagPetCell.getCellH(), (short) 0, 0);
    GridCell tagPotionCell = tagButtonTable.getCell(1, 5);
    this.tag_potion_x = tagPotionCell.getCellX() + this.BORDER_PADDING;
    DrawBase.fillRoundRect(this.tag_potion_x, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, this.bytTagMove == 4 ? this.selectBgColor: this.tag_color);
    DrawBase.drawRoundRect(this.tag_potion_x, this.tag_equit_y, this.tag_rect_w, this.tag_rect_h, 6, 6, 16744448);
    DrawBase.DrawString("Tiêu hao", tagPotionCell.getCellX(), tagPotionCell.getCellY(), tagPotionCell.getCenterX() - 3, tagPotionCell.getCenterY(), tagPotionCell.getCellW(), tagPotionCell.getCellH(), (short) 0, 0);
    g.translate(0, -this.MoveUp);
  }

  private void tagUseEvent() {
    DebugFrame.getInstance().logIn("================bytTagMove: " + this.bytTagMove);
    switch (this.bytTagMove) {
    case 0:
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameEquip((byte) 1, (byte) 0, 0);
      this.setState((byte) 10, STR_PACK_LIST[0]);
      break;
    case 1:
      Param.getInstance().EquipIndex = -1;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameLeechdom((byte) 1, (byte) 0, 0);
      this.setState((byte) 36, STR_PACK_LIST[4]);
      break;
    case 2:
      Param.getInstance().EquipIndex = -1;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameStuff((byte) 1, (byte) 0, 0);
      this.setState((byte) 37, STR_PACK_LIST[3]);
      break;
    case 3:
      Param.getInstance().EquipIndex = -1;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFrameTaskprop((byte) 1, (byte) 0, 0);
      this.setState((byte) 38, STR_PACK_LIST[1]);
      break;
    case 4:
      Param.getInstance().EquipIndex = -1;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendFramePeculiar((byte) 1, (byte) 0, 0, -1, (byte) 0);
      this.setState((byte) 39, "Đặc thù vật phẩm");
    case 5:
      //CASE5
      /*
             DCanvas.getInstance().setNetLoad(true);
             Param.getInstance().packageBoxMaxNum = Param.getInstance().bytPetBag;
             getInstance().setPetList();
             NetSend.getInstance().sendPetHandle((byte) 10, 0);
             this.setState((byte) 33, "Sủng vật");
             * */
    }
  }

  private void ChangeBodyState(byte _state) {
    switch (_state) {
    case 1:
      this.setState((byte) 36, STR_PACK_LIST[4]);
      break;
    case 2:
      this.setState((byte) 37, STR_PACK_LIST[3]);
      break;
    case 3:
      this.setState((byte) 38, STR_PACK_LIST[1]);
      break;
    case 4:
      this.setState((byte) 39, "Đặc thù vật phẩm");
    }
  }

  private void tagPetEvent() {
    switch (this.bytTagIndex) {
    case 0:
      DCanvas.getInstance().setNetLoad(true);
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytPetBag;
      getInstance().setPetList();
      NetSend.getInstance().sendPetHandle((byte) 10, 0);
      this.setState((byte) 33, "Sủng vật");
      break;
    case 1:
      this.setState((byte) 21, "Sủng vật");
      break;
    case 2:
      this.setState((byte) 22, "Sủng vật");
      break;
    case 3:
      DCanvas.getInstance().setNetLoad(true);
      Param.getInstance().packageBoxMaxNum = Param.getInstance().bytPetBag;
      this.blnTabPet = true;
      NetSend.getInstance().sendPetHandle((byte) 11, 0);
      this.setState((byte) 39, "Sủng vật");
      break;
    case 4:
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendPetPack((byte) 1, 0, (byte) 0, 0);
      Macro.PET_PROP_CHANGE = 2;
      this.setState((byte) 58, "Sủng vật");
    }
  }

  public void drawRoleRect(Graphics g, String _Titlestr, String _name, int _color, byte _movetype, byte _xx, short _move, short _movegun) {
    short _x = 0;
    short _y = 0;
    short x = 0;
    short y = 0;
    short _cx = 0;
    short _cy = 0;
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
    LayoutStyle.getInstance().drawEarBox(g, _Titlestr, 16762434, IDefines.GLOBAL_UI_MAIN_TITLEBOX_X, 0, IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH, 30);
    g.translate(0, this.MoveUp);
    for (byte i = 0; i < 15; ++i) {
      switch (i) {
      case 0:
      case 1:
      case 2:
      case 3:
        x = (short)(_x + this.shtPropRectX);
        y = (short)(_y + this.shtPropRectY + i * 21);
        break;
      case 4:
      case 5:
      case 6:
      case 7:
        x = (short)(_x + this.shtPropUpRX);
        y = (short)(_y + this.shtPropRectY + (i - 4) * 21);
        break;
      case 8:
      case 9:
      case 10:
        x = (short)(this.shtPropRect2X + (i - 8) * 21);
        y = this.shtPropRect2Y;
      }
      if (i < 8) {
        DrawBase.drawBox(x + 1, y + 2, 18, 18, new int[] {
          IDefines.UI_THEME_PANEL_DARK,
          IDefines.UI_THEME_PANEL_DARK,
          IDefines.UI_THEME_PANEL_DARK
        },
        true);
      }
      this.drawSmallBackRect(g, x, y);
      PackageObject po;
      Image _img;
      if (i < 8) {
        if (Param.getInstance().hPackageEquip != null && Param.getInstance().hPackageEquip.containsKey(new Integer(i))) {
          po = (PackageObject) Param.getInstance().hPackageEquip.get(new Integer(i));
          _img = GameUI.getInstance().getObjectImg(po.shtIcon);
          if (_img != null) {
            DrawBase.drawImage(_img, x + 2, y + 2, 20);
          }
        }
      } else if (i >= 8 && ORPMe.ME.hPackagePet != null && ORPMe.ME.hPackagePet.containsKey(new Integer(i - 8))) {
        po = (PackageObject) ORPMe.ME.hPackagePet.get(new Integer(i - 8));
        _img = GameUI.getInstance().getObjectImg(po.shtIcon);
        if (_img != null) {
          DrawBase.drawImage(_img, x + 2, y + 2, 20);
        }
      }
    }
    switch (_xx) {
    case 0:
    case 1:
    case 2:
    case 3:
      _cx = (short)(_x + this.shtPropRectX);
      _cy = (short)(_y + this.shtPropRectY + _xx * 21);
      break;
    case 4:
    case 5:
    case 6:
    case 7:
      _cx = (short)(_x + this.shtPropUpRX);
      _cy = (short)(_y + this.shtPropRectY + (_xx - 4) * 21);
      break;
    case 8:
    case 9:
    case 10:
      _cx = (short)(this.shtPropRect2X + (_xx - 8) * 21);
      _cy = this.shtPropRect2Y;
    }
    if (_xx < 11 && _movetype == 0) {
      LayoutStyle.getInstance().drawChooseFrame(g, _cx + 1, _cy + 1, 22, 22);
    }
    DrawBase.drawBox(this.shtRoleRectX - 20, this.shtRoleRectY - 15, 85, 70, new int[] {
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_PANEL_DARK,
      14995858
    },
    true);
    if (ORPMe.ME.blnPlayerResOK) {
      ORPMe.ME.draw(g, Macro.SCREEN_WIDTH / 2, _y + this.shtRoleRectY + 27 + 20);
    }
    short _rectY = (short)(Macro.FONTHEIGHT * 2 + 11 + this.shtRectUpH);
    if (this.bytTagMove == 0) {
      this.drawPropRect(g, Param.getInstance().hPackage, _rectY, this.shtRectDownH, _xx, _move, _movegun, _movetype);
    }
    g.setColor(_color);
    g.drawString(_name, Macro.SCREEN_WIDTH / 2, _y + Macro.FONTHEIGHT + this.shtRectUpH + 8, 17);
    g.translate(0, -this.MoveUp);
  }

  public void setSelectedButton(Hashtable hashTable, int index) {
    if (hashTable == null) {
      this.setButton(1, 100, 2);
    } else if (hashTable.get(new Integer(index)) != null) {
      if (this.ChooseJewel && this.bytTagMove == 4) {
        this.setButton(1, 0, 2);
      } else {
        this.setButton(1, 4, 2);
      }
    } else {
      this.setButton(1, 100, 2);
    }
  }

  private int pendX, pendY;
  private boolean pendOn;

  // ---- man Kiem tra kieu moi: trai = vong trang bi + nhan vat to, phai = thuoc tinh ----
  private String[] ovLines;
  private int ovX, ovY, ovW, ovH, ovLeftW, ovCloseX, ovCloseY, ovCloseS, ovRX, ovRY, ovRCX, ovRCY;

  private static String[] splitLines(String t) {
    Vector v = new Vector();
    int st = 0;
    for (int i = 0; i <= t.length(); i++) {
      if (i == t.length() || t.charAt(i) == '\n') {
        String l = t.substring(st, i).trim();
        if (l.length() > 0) v.addElement(l);
        st = i + 1;
      }
    }
    String[] r = new String[v.size()];
    v.copyInto(r);
    return r;
  }

  private void initOtherViewModern() {
    int W = Macro.SCREEN_WIDTH, H = Macro.SCREEN_HEIGHT, fh = Macro.FONTHEIGHT;
    this.ovW = Math.min(W - 12, Math.max(560, Math.min(900, fh * 54)));
    this.ovH = Math.min(H - 12, Math.max(320, Math.min(560, fh * 32)));
    this.ovX = (W - this.ovW) >> 1;
    this.ovY = Math.max(4, (H - this.ovH) >> 1);
    this.ovLeftW = this.ovW * 46 / 100;
    this.ovCloseS = Math.max(18, fh + 4);
    this.ovCloseX = this.ovX + this.ovW - this.ovCloseS - 8;
    this.ovCloseY = this.ovY + 8;
    int lx = this.ovX + 12, lw = this.ovLeftW - 18;
    int ringTop = this.ovY + 12 + fh + 6, ringH = this.ovY + this.ovH - 12 - ringTop;
    int slot = Math.max(30, Math.min(48, Math.min(ringH / 5, lw / 6)));
    int ry = Math.min(Math.min((ringH - slot) >> 1, (lw >> 1) - (slot >> 1) - 6), slot * 3);
    if (slot * 165 > ry * 100) slot = Math.max(26, ry * 100 / 165);
    int rx = Math.min((lw >> 1) - (slot >> 1) - 2, ry * 120 / 100);
    this.ovRCX = lx + (lw >> 1);
    this.ovRCY = ringTop + (ringH >> 1) - (slot >> 2);
    this.ovRX = rx;
    this.ovRY = ry;
    this.rView = new RoleViewStyle((short) lx, (short) ringTop, true, true, true, true);
    this.rView.setModernLayout(this.ovRCX, this.ovRCY, rx, ry, slot);
  }

  private void drawORoleInfoModern(Graphics g) {
    UiSkin.dim(150);
    UiSkin.panel(this.ovX, this.ovY, this.ovW, this.ovH);
    int fh = Macro.FONTHEIGHT;
    ORPlayer pc = Param.getInstance().playerColne;
    String name = pc != null ? pc.strNickName : "";
    UiSkin.text(clipW(name, this.ovLeftW - 24), this.ovX + 14, this.ovY + 10, UiSkin.TEXT_GOLD);
    g.setColor(0x3A2A1C);
    g.drawArc(this.ovRCX - this.ovRX, this.ovRCY - this.ovRY, this.ovRX * 2, this.ovRY * 2, 0, 360);
    this.rView.drawViewStyle(g, pc);
    // chi tiet vat pham hien o cot phai, khong che vong trang bi
    common.PopupDialog.anchorX = this.ovX + this.ovLeftW - 4;
    common.PopupDialog.anchorY = this.ovY + 8;
    // cot phai: thuoc tinh
    int rx = this.ovX + this.ovLeftW + 6, rw = this.ovW - this.ovLeftW - 16;
    UiSkin.text("Thuộc tính", rx + 4, this.ovY + 10, UiSkin.TEXT_GOLD);
    UiSkin.closeButton(this.ovCloseX, this.ovCloseY, this.ovCloseS);
    int top = this.ovY + 16 + fh + 6, bottom = this.ovY + this.ovH - 12;
    UiSkin.section(rx, top - 4, rw, bottom - top + 4);
    String[] L = this.ovLines;
    if (L == null) return;
    int lh = Math.max(fh, Math.min(fh + 6, (bottom - top - 8) / Math.max(1, L.length)));
    int y = top + 4;
    for (int i = 0; i < L.length && y + fh <= bottom; i++, y += lh) {
      String l = L[i];
      int c = l.indexOf(':');
      if (c < 0) c = l.indexOf('：');
      if (c > 0 && c < l.length() - 1) {
        statLine(l.substring(0, c + 1), l.substring(c + 1).trim(), rx + 10, y, rx + rw - 10);
      } else {
        UiSkin.text(l, rx + 10, y, UiSkin.TEXT);
      }
    }
  }

  /** cham man Kiem tra kieu moi: dau X dong man. */
  private boolean touchOtherViewModern() {
    if (UiSkin.hit(this.ovCloseX - 4, this.ovCloseY - 4, this.ovCloseS + 8, this.ovCloseS + 8)) {
      this.keyRightSoftEvent();
      return true;
    }
    return false;
  }

  public void drawORoleInfo(Graphics g) {
    if (UiSkin.enabled() && this.ovW > 0) {
      this.drawORoleInfoModern(g);
      return;
    }
    LayoutStyle.getInstance().drawFullBackGround(IDefines.UI_THEME_BACKGROUND);
    DCanvas.getInstance().drawTileTextBG(g, Param.getInstance().playerColne.strNickName);
    this.rView.drawViewStyle(g, Param.getInstance().playerColne);
    int _frameX = 12;
    int _frameY = 157;
    int _frameW = Macro.SCREEN_WIDTH - 2 * _frameX;
    int _frameH = Macro.SCREEN_HEIGHT - 31 - _frameY;
    DrawBase.drawBox(_frameX, _frameY, _frameW, _frameH - 12, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    this.drawWordMove_Y2(g, this.strOneDescribeChar, (short)(_frameX + 12), (short)(_frameY + 6), (short)(_frameH - 24));
  }

  public void drawTagChooseRect(Graphics g, short _tt) {
    int _tx = this.tag_equit_x + 10;
    int _ty = this.tag_equit_y;
    switch (_tt) {
    case 0:
      _tx = this.tag_equit_x + 10;
      _ty = this.tag_equit_y;
      break;
    case 1:
      _tx = this.tag_spe_x;
      _ty = this.tag_equit_y;
      break;
    case 2:
      _tx = this.tag_data_x;
      _ty = this.tag_equit_y;
      break;
    case 3:
      _tx = this.tag_pet_x;
      _ty = this.tag_equit_y;
      break;
    case 4:
      _tx = this.tag_potion_x;
      _ty = this.tag_equit_y;
    }
    DrawBase.fillRoundRect(_tx, _ty + 15, this.tag_rect_w, this.tag_rect_h, 6, 6, this.selectBgColor);
    DrawBase.drawRoundRect(_tx, _ty + 15, this.tag_rect_w, this.tag_rect_h, 6, 6, this.tag_color);
  }

  private void drawRoleRect(Graphics g, int _x, int _y) {
    g.setColor(14995858);
    g.fillRect(_x + 1, _y + 1, 43, 51);
    g.setColor(9986604);
    g.drawLine(_x + 2, _y, _x + 43, _y);
    g.drawLine(_x + 2, _y + 53, _x + 43, _y + 53);
    g.drawLine(_x, _y + 2, _x, _y + 51);
    g.drawLine(_x + 45, _y + 2, _x + 45, _y + 51);
    g.setColor(11301955);
    g.drawRect(_x + 1, _y + 1, 43, 51);
  }

  private void drawSmallBackRect(Graphics g, int _x, int _y) {
    g.setColor(9986604);
    g.drawLine(_x + 1, _y, _x + 18, _y);
    g.drawLine(_x + 1, _y + 19, _x + 18, _y + 19);
    g.drawLine(_x, _y + 1, _x, _y + 18);
    g.drawLine(_x + 19, _y + 1, _x + 19, _y + 18);
    g.setColor(6298376);
    g.drawRect(_x + 1, _y + 1, 17, 17);
  }

  public void drawPetRect(Graphics g, byte _movetype, byte _xx, short _move, short _movegun) {
    short _x = 0;
    for (byte i = 0; i < 4; ++i) {
      this.drawPetPackRect(g, this.shtPetRectX * (i + 1) + 19 * i + i * 9, this.ShtPetRectY + 2 + this.MoveDown);
      if (Param.getInstance().hPetPackEquip != null && Param.getInstance().hPetPackEquip.containsKey(new Integer(i))) {
        PackageObject po = (PackageObject) Param.getInstance().hPetPackEquip.get(new Integer(i));
        Image _img = GameUI.getInstance().getObjectImg(po.shtIcon);
        base.HdWorld.drawIconFill(g, _img, this.shtPetRectX * (i + 1) + 19 * i + i * 9, this.ShtPetRectY + 2 + this.MoveDown, 20, 90);
      }
    }
    if (_xx != 4 && _movetype == 0) {
      LayoutStyle.getInstance().drawChooseFrame(g, _x + this.shtPetRectX * (_xx + 1) + 22 * _xx + _xx * 9 + 1, this.ShtPetRectY + 1 + this.MoveDown, 22, 22);
    }
  }

  private void drawPetPackRect(Graphics g, int _x, int _y) {
    g.setColor(9986604);
    g.drawLine(_x + 1, _y, _x + 18, _y);
    g.drawLine(_x + 1, _y + 19, _x + 18, _y + 19);
    g.drawLine(_x, _y + 1, _x, _y + 18);
    g.drawLine(_x + 19, _y + 1, _x + 19, _y + 18);
    g.setColor(6298376);
    g.drawRect(_x + 1, _y + 1, 17, 17);
  }

  public void setGourdList(Vector _temp) {
    if (_temp != null && !_temp.isEmpty()) {
      for (short i = 0; i < _temp.size(); ++i) {
        GameUI.getInstance().addObjectImg(((CollectionObject) _temp.elementAt(i)).shtIcon, "prop");
      }
      Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
      this.setButton(1, 4, 2);
      this.shtMenuMoveLength = (short) _temp.size();
    }
    Param.getInstance().vCommonList = _temp;
  }

  public void setMakeList(Vector _temp) {
    if (_temp != null && !_temp.isEmpty()) {
      for (short i = 0; i < _temp.size(); ++i) {
        GameUI.getInstance().addObjectImg(((MakeObject) _temp.elementAt(i)).shtIcon, "prop");
      }
      Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
      this.shtMenuMoveLength = (short) _temp.size();
      this.setButton(1, 4, 2);
    }
    Param.getInstance().vCommonList = _temp;
  }

  private String getOccEquipName(byte _index) {
    StringBuffer sb = new StringBuffer();
    if (_index == 1) {
      sb.append(STRING_OPTION_CLOTH);
    } else if (_index == 2) {
      sb.append(STRING_OPTION_CLOTH);
      sb.append("、");
      sb.append(STRING_OPTION_SPAR);
    } else {
      sb.append(STRING_OPTION_WEIGHTY);
      sb.append("、");
      sb.append(STRING_OPTION_CLOTH);
      sb.append("、");
      sb.append(STRING_OPTION_SPAR);
    }
    return sb.toString();
  }

  public boolean ifVectorNull() {
    if (Param.getInstance().vCommonList.isEmpty()) {
      this.shtMenuMoveLength = 0;
      Param.getInstance().vCommonList = null;
      this.setButton(1, 100, 2);
      return false;
    } else {
      return true;
    }
  }

  private void drawFingerInfo(Graphics g, String _str, String _lv, int _y, boolean _type, boolean _place) {
    boolean _bln = _lv.equals("");
    short _height;
    short _witdh;
    if (_type) {
      _height = (short)((Macro.FONTHEIGHT > 8 ? Macro.FONTHEIGHT: 8) + 8);
      _witdh = (short)((_bln ? 0 : Macro.font.stringWidth(STRING_OPTION_LV + _lv) + 8) + _str.length() * 7 + 18 + 12);
    } else {
      _height = Macro.FONTHEIGHT;
      _witdh = (short)(Macro.font.stringWidth(_str) + 12);
    }
    if (_witdh < 40) {
      _witdh = 40;
    }
    short _rectY = (short)(_y + Macro.FONTHEIGHT);
    if (_place) {
      _rectY = (short)(_y - _height - 2);
    }
    short _x = (short)(Macro.SCREEN_WIDTH - 12 - _witdh);
    GameUI.getInstance().drawChatRect(g, _x, _rectY, _witdh, _height, 40, _place);
    g.setColor(16777215);
    if (_type) {
      if (!_bln) {
        g.drawString(STRING_OPTION_LV, _x + 6, _rectY + 4, 20);
        GameUI.getInstance().drawMoneyNum(g, Integer.parseInt(_lv), _x + 6 + Macro.font.stringWidth(STRING_OPTION_LV) + 3, _rectY + (_height - 8) / 2);
      }
      this.drawMoney(g, Integer.parseInt(_str), _x + 6 + (_bln ? 0 : Macro.font.stringWidth(STRING_OPTION_LV + _lv) + 6 + 5), _rectY + (_height - 8) / 2, false);
    } else {
      _x = (short)(_x + (_witdh - Macro.font.stringWidth(_str)) / 2);
      g.drawString(_str, _x, _rectY + 1, 20);
    }
  }

  private void drawPage(Graphics g, short _np, short _ap) {
    short _xx = (short)(Macro.SCREEN_WIDTH / 2);
    GameUI.getInstance().drawMoneyNum(g, _np, _xx - Integer.toString(_np).length() * 7 - 3, Macro.SCREEN_HEIGHT - 12);
    int var10001 = _xx - 4;
    int var10002 = Macro.SCREEN_HEIGHT - 12;
    DrawBase.drawRegion(Param.getInstance().imgHMPNum, var10001, var10002, 55, 0, 5, 8, 0, 20);
    GameUI.getInstance().drawMoneyNum(g, _ap, _xx + 3, Macro.SCREEN_HEIGHT - 12);
  }

  public void drawMoney(Graphics g, int _money, int _x, int _y, boolean _bln) {
    g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    if (_x == -1) {
      _x = (Macro.SCREEN_WIDTH - (Integer.toString(_money).length() * 7 + 17)) / 2;
    }
    GameUI.getInstance().drawBullion(g, _x, _y);
    if (_bln) {
      GameUI.getInstance().drawMoneyNum(g, _money, _x + 20, _y - 2);
    } else {
      GameUI.getInstance().drawWhiteMoneyNum(g, _money, _x + 20, _y - 2);
    }
    DCanvas.getInstance().clearScreen();
  }

  private void drawPoint(Graphics g, int _money, int _x, int _y, boolean _bln) {
    g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    if (_x == -1) {
      _x = (Macro.SCREEN_WIDTH - (Integer.toString(_money).length() * 7 + 12)) / 2;
    }
    DrawBase.drawShadowString("KNB", _x - 25, _y - (Macro.FONTHEIGHT >> 1), 16711680, 16774239, 20);
    if (_bln) {
      GameUI.getInstance().drawMoneyNum(g, _money, _x + 13, _y - 1);
    } else {
      GameUI.getInstance().drawWhiteMoneyNum(g, _money, _x + 13, _y - 1);
    }
    DCanvas.getInstance().clearScreen();
  }

  private void setPropRect(short _recty, short _recth) {
    this.shtGrilleX = (short)((Macro.SCREEN_WIDTH - Macro.PROPRECT_WIDTH * 24) / 2);
    this.shtGrilleY = _recty;
    Macro.shtRectHeight = _recth;
  }

  private void drawPropRect(Graphics g, Hashtable _hash, short _recty, short _rectH, byte _xx, short _move, short _movegun, byte _type) {
    this.blnGrille = true;
    this.bytPackMaxH = (byte)(_rectH / 24);
    this.bytGrilleRow = (byte)(Param.getInstance().packageBoxMaxNum / Macro.PROPRECT_WIDTH);
    byte _bytstar = (byte)(_movegun * Macro.PROPRECT_WIDTH);
    byte _tempRow;
    if (this.bytGrilleRow > this.bytPackMaxH) {
      _tempRow = this.bytPackMaxH; ++this.bytGrilleRow;
    } else {
      _tempRow = (byte)((Param.getInstance().packageBoxMaxNum % Macro.PROPRECT_WIDTH == 0 ? 0 : 1) + this.bytGrilleRow);
      if (_tempRow > this.bytPackMaxH) {
        _tempRow = this.bytPackMaxH; ++this.bytGrilleRow;
      }
    }
    for (byte i = 0; i < _tempRow; ++i) {
      for (byte j = 0; j < Macro.PROPRECT_WIDTH && (i + this.shtOneMenuRoll) * Macro.PROPRECT_WIDTH + j < Param.getInstance().packageBoxMaxNum; ++j) {
        int boxW = 22;
        int boxH = 22;
        int boxX = this.shtGrilleX + j * (boxW + 2);
        int boxY = this.shtGrilleY + i * (boxH + 2);
        DrawBase.drawBox(boxX, boxY, boxW, boxH, IDefines.GLOBAL_UI_PACKAGE_BOX_BORDER, true);
        if (_hash != null) {
          byte _smallmove = (byte)(i * Macro.PROPRECT_WIDTH + j + _bytstar);
          if (_hash.containsKey(new Integer(_smallmove))) {
            int imgW = 16;
            int imgH = 16;
            int imgX = boxX + (boxW - imgW >> 1);
            int imgY = boxY + (boxH - imgH >> 1);
            PackageObject po = (PackageObject) _hash.get(new Integer(_smallmove));
            ImageManager.getInstance().drawPropAndNum(g, po.shtIcon, po.shtPOnum, imgX, imgY);
          }
        }
      }
    }
    if (Param.getInstance().packageBoxMaxNum != 0 && _type == 1 && this.blnCursor) {
      LayoutStyle.getInstance().drawChooseFrame(g, this.shtGrilleX + _xx * 24, this.shtGrilleY + _move * 24, 24, 24);
    }
    if (this.intShopMoney != 0) {
      this.drawShopMoney(g, _xx, _move);
    }
    DCanvas.getInstance().setOptionSpoolr(g, Macro.SCREEN_WIDTH - 13 - 3, _recty, _recty + _rectH, this.bytPackMaxH, this.bytGrilleRow, _move + _movegun, false);
  }

  public void drawShopMoney(Graphics g, int _rowX, int _colY) {
    int _w = Integer.toString(this.intShopMoney).length() * 7 + 17 + 8;
    int _tempX = this.shtGrilleX + (_rowX + 1) * 19;
    int _x = _tempX - 8;
    int _y = this.shtGrilleY + (_colY + 1) * 19 - 2;
    if (_tempX + _w > Macro.SCREEN_WIDTH - 12) {
      if (_tempX - 19 - 12 >= _w) {
        _x = _tempX - 19 - _w + 8;
      } else {
        _x = Macro.SCREEN_WIDTH - 12 - _w;
      }
    }
    if (_colY == this.bytPackMaxH - 1) {
      _y = this.shtGrilleY + (_colY - 1) * 19 - 1;
    }
    GameUI.getInstance().drawChatRect(g, _x - 1, _y + 1, _w, 18, 0, false);
  }

  public void drawOption(Graphics g, byte _state, Vector _vector, short _x, short _y, short _move, short _movegun, byte _maxh) {
    this.drawOption(g, _state, _vector, _x, _y, _move, _movegun, _maxh, Macro.FONTHEIGHT);
  }

  public void drawOption(Graphics g, byte _state, Vector _vector, short _x, short _y, short _move, short _movegun, byte _maxh, int lineHeight) {
    if (_vector != null) {
      if (!_vector.isEmpty()) {
        short _tempMovegun = _movegun;
        this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
        LayoutStyle.getInstance().drawSelectBox(_x, _y + _move * lineHeight, StringManager.getNewLineW() - this.scroll_OFF + 4, lineHeight);
        _x = (short)(_x + 2);
        int _max = _maxh;
        byte _shtNewLine = Macro.FONTHEIGHT;
        if (_maxh > _vector.size()) {
          _max = _vector.size();
          _tempMovegun = 0;
          _shtNewLine = 0;
        }
        for (short i = 0; i < _max; ++i) {
          TeamObject tmpObject;
          switch (_state) {
          case - 113 : case - 46 : this.drawSkillImageOption(g, (SkillObject) _vector.elementAt(i + _tempMovegun), _x, (short)(_y + i * Macro.FONTHEIGHT), (byte) 20, false, i, _move);
            break;
          case - 91 : g.setColor(common.UiSkin.ink(0));
            g.drawString((String) _vector.elementAt(i + _tempMovegun), _x, _y + i * Macro.FONTHEIGHT, 20);
            break;
          case - 51 : if (_shtNewLine == 0) {
              _shtNewLine = Macro.FONTHEIGHT;
            }
            tmpObject = (TeamObject) _vector.elementAt(i + _tempMovegun);
            this.drawRankMemberList(g, tmpObject, _x, (short)(_y + i * _shtNewLine), i, _move);
            break;
          case - 48 : if (_shtNewLine == 0) {
              _shtNewLine = Macro.FONTHEIGHT;
            }
            tmpObject = (TeamObject) _vector.elementAt(i + _tempMovegun);
            if (this.intRelation == 0 && tmpObject.bytRelation == 1) {
              this.drawGameRelation(g, tmpObject, (short)(_y + bytChatMasterListIndexOne * Macro.FONTHEIGHT), i, _move); ++bytChatMasterListIndexOne;
            }
            if (this.intRelation == 1 && tmpObject.bytRelation == 2) {
              this.drawGameRelation(g, tmpObject, (short)(_y + bytChatMasterListIndexTwo * Macro.FONTHEIGHT), i, _move); ++bytChatMasterListIndexTwo;
            }
            break;
          case - 44 : case - 36 : this.drawMailImageOption(g, (MailObject) _vector.elementAt(i + _tempMovegun), _x, (short)(_y + i * Macro.FONTHEIGHT), (byte) 20, i, _move);
            break;
          case - 38 : case 35:
            if (_shtNewLine == 0) {
              _shtNewLine = Macro.FONTHEIGHT;
            }
            tmpObject = (TeamObject) _vector.elementAt(i + _tempMovegun);
            if (this.bytChatTeam == 0 && tmpObject.bytTeamId == 1) {
              GameUI.getInstance().drawTeamImageOption(g, tmpObject, _x, (short)(_y + this.bytChatTeam1NumIndex * _shtNewLine), (byte) 20); ++this.bytChatTeam1NumIndex;
            }
            if (this.bytChatTeam == 1 && tmpObject.bytTeamId == 2) {
              GameUI.getInstance().drawTeamImageOption(g, tmpObject, _x, (short)(_y + this.bytChatTeam2NumIndex * _shtNewLine), (byte) 20); ++this.bytChatTeam2NumIndex;
            }
            break;
          case - 34 : g.setColor(common.UiSkin.ink(0));
            g.drawString(((String[]) _vector.elementAt(i + _tempMovegun))[0], _x, _y + i * Macro.FONTHEIGHT, 20);
            break;
          case - 16 : g.setColor(0);
            StringManager.drawWordRightToLeft(((String[]) _vector.elementAt(i + _tempMovegun))[3], _x, _y + i * Macro.FONTHEIGHT, Macro.SCREEN_WIDTH - 24, 0, 1, true);
            break;
          case - 15 : g.setColor(0);
            StringManager.drawWordRightToLeft(((String[]) _vector.elementAt(i + _tempMovegun))[0], _x, _y + i * Macro.FONTHEIGHT, Macro.SCREEN_WIDTH - 24, 0, 1, true);
            break;
          case 34:
            if (_shtNewLine == 0) {
              _shtNewLine = Macro.FONTHEIGHT;
            }
            tmpObject = (TeamObject) _vector.elementAt(i + _tempMovegun);
            this.drawFactionMemberList(g, tmpObject, _x, (short)(_y + i * _shtNewLine), i, _move);
            break;
          case 61:
            if (this.bytTitleMove != 0 && this.bytTitleMove != 1) {
              if (this.bytTitleMove == 2) {
                this.drawSkillBookImageOption(g, (PackageObject) _vector.elementAt(i + _tempMovegun), _x, (short)(_y + i * lineHeight), (byte) 20, true);
              }
              break;
            }
            this.drawSkillImageOption(g, (SkillObject) _vector.elementAt(i + _tempMovegun), _x, (short)(_y + i * Macro.FONTHEIGHT), (byte) 20, true, i, _move);
            break;
          case 63:
            if (this.bytTitleMove == 0) {
              this.drawTaskImageOption(g, (TaskObject) _vector.elementAt(i + _tempMovegun), _x, (short)(_y + i * Macro.FONTHEIGHT), (byte) 20);
            } else {
              this.drawMayTaskImageOption(g, (TaskObject) _vector.elementAt(i + _tempMovegun), _x, (short)(_y + i * Macro.FONTHEIGHT), (byte) 20);
            }
            break;
          case 64:
            this.drawMayTaskImageOption(g, (TaskObject) _vector.elementAt(i + _tempMovegun), _x, (short)(_y + i * Macro.FONTHEIGHT), (byte) 20);
            break;
          default:
            this.drawPackageImageOption(g, (PackageObject) _vector.elementAt(i + _tempMovegun), _x, (short)(_y + i * Macro.FONTHEIGHT), (byte) 20);
          }
        }
        this.bytChatTeam1NumIndex = 0;
        this.bytChatTeam2NumIndex = 0;
        bytChatMasterListIndexOne = 0;
        bytChatMasterListIndexTwo = 0;
      }
    }
  }

  private void drawPackageImageOption(Graphics g, PackageObject _po, short _x, short _y, byte _modi) {
    Image img = GameUI.getInstance().getObjectImg(_po.shtIcon);
    if (img != null) {
      GameUI.getInstance().drawOptionImage(g, img, _x, _y, _modi);
    }
    if (_po.shtPOnum > 1) {
      GameUI.getInstance().drawWhiteNum(g, _po.shtPOnum, _x, _y + 11);
    }
    g.setColor(_po.intColor);
    g.drawString(_po.strName, _x + 20, _y, _modi);
  }

  private void drawCollectionOption(Graphics g, CollectionObject _co, short _x, short _y, byte _modi) {
    Image img = GameUI.getInstance().getObjectImg(_co.shtIcon);
    if (img != null) {
      GameUI.getInstance().drawOptionImage(g, img, _x, _y, _modi);
      g.setColor(Macro.INT_PROP_COLOR[1]);
      g.drawString(_co.strName, _x + 20, _y, _modi);
      g.drawString("x" + _co.bytNum, Macro.SCREEN_WIDTH - 12, _y, 24);
    }
  }

  private void drawMakeImageOption(Graphics g, MakeObject _mo, short _x, short _y, byte _modi) {
    Image img = GameUI.getInstance().getObjectImg(_mo.shtIcon);
    if (img != null) {
      GameUI.getInstance().drawOptionImage(g, img, _x, _y, _modi);
    }
    g.setColor(_mo.intColor);
    g.drawString(_mo.strName, _x + 20, _y, _modi);
    if (this.bytMenuState == -44 && _mo.shtNum > 0) {
      g.setColor(common.UiSkin.ink(0));
      g.drawString("" + _mo.shtNum, Macro.SCREEN_WIDTH - 12 - 2, _y, 24);
    }
  }

  private void drawTaskImageOption(Graphics g, TaskObject _to, short _x, short _y, byte _modi) {
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    g.setColor(this.getTaskColor(_to.shtLevel));
    g.drawString(_to.strName, _x, _y, 20);
    if (_to.bnlOverType && Param.getInstance().imgTaskThru != null) {
      GameUI var10000 = GameUI.getInstance();
      short var10003 = (short)(Macro.SCREEN_WIDTH - 12 - this.scroll_OFF);
      var10000.drawOptionImage(g, Param.getInstance().imgTaskThru, var10003, _y, (byte) 24);
    }
  }

  private void drawMayTaskImageOption(Graphics g, TaskObject _to, short _x, short _y, byte _modi) {
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    g.setColor(5038949);
    g.drawString(_to.strName, _x, _y, 20);
    g.setColor(common.UiSkin.ink(0));
    g.drawString(_to.strInfo, Macro.SCREEN_WIDTH - 12 - this.scroll_OFF, _y, 24);
  }

  /** Tong diem ky nang tu cac cuon Thien Thu da kham + thuong khi du 3 cuon cung loai. */
  private int heavenBonus() {
    Vector v = Param.getInstance().vSkillBook;
    if (v == null) return 0;
    int sum = 0, filled = 0, firstId = -1;
    boolean same = true;
    for (int i = 0; i < v.size(); ++i) {
      PackageObject po = (PackageObject) v.elementAt(i);
      if (po == null || po.intId == 0) { same = false; continue; }
      sum += po.shtAddition;
      ++filled;
      if (firstId < 0) firstId = po.shtIcon; else if (po.shtIcon != firstId) same = false;
    }
    return sum;
  }

  private int heavenW;
  /** Toa do y hang Thien Thu dau tien (de cham dung hang). */
  private int heavenRowY;
  private static final int HEAVEN_ROW_H = 40;

  private void drawHeavenBanner(Graphics g, int x, int y, int w) {
    UiSkin.section(x, y, w, Macro.FONTHEIGHT * 2 + 14);
    UiSkin.text("Thiên Thư", x + 10, y + 6, UiSkin.TEXT_GOLD);
    UiSkin.textRight("Điểm kỹ năng từ Thiên Thư: +" + this.heavenBonus(), x + w - 10, y + 6, 0x7FD9FF);
    String hint = "Chọn sách trong túi để khảm. Đủ 3 ô cùng loại: thưởng thêm điểm.";
    if (Macro.font.stringWidth(hint) > w - 20) {
      hint = "Chọn sách trong túi để khảm. Đủ 3 ô cùng loại: +điểm.";
    }
    if (Macro.font.stringWidth(hint) > w - 20) {
      hint = "Chọn sách trong túi để khảm.";
    }
    UiSkin.text(hint, x + 10, y + 8 + Macro.FONTHEIGHT, UiSkin.TEXT_MUTED);
  }

  private void drawSkillBookImageOption(Graphics g, PackageObject _po, short _x, short _y, byte _modi, boolean _is) {
    if (UiSkin.enabled()) {
      int w = (this.heavenW > 0 ? this.heavenW : Macro.SCREEN_WIDTH - 24) - 4;
      int h = 36;
      Vector bv = Param.getInstance().vSkillBook;
      int slot = bv == null ? 0 : bv.indexOf(_po);
      UiSkin.section(_x, _y, w, h);
      UiSkin.text("Ô " + (slot + 1), _x + 10, _y + ((h - Macro.FONTHEIGHT) >> 1), UiSkin.TEXT_MUTED);
      int ix = _x + 10 + Macro.font.stringWidth("Ô 3") + 12;
      if (_po.intId == 0) {
        UiSkin.bagSlot(ix, _y + 3, h - 6, 0, false);
        UiSkin.text("Có thể khảm", ix + h + 4, _y + ((h - Macro.FONTHEIGHT) >> 1), UiSkin.TEXT_MUTED);
        return;
      }
      int q = _po.bytQuality < 0 || _po.bytQuality >= Macro.INT_PROP_COLOR.length ? 1 : _po.bytQuality;
      int qc = q == 1 ? 0xFFFFFF : Macro.INT_PROP_COLOR[q];
      UiSkin.bagSlot(ix, _y + 3, h - 6, qc, false);
      Image img = GameUI.getInstance().getObjectImg(_po.shtIcon);
      if (img != null) {
        base.HdWorld.drawIconFill(g, img, ix, _y + 3, h - 6, 80);
      }
      UiSkin.text(_po.strName, ix + h + 4, _y + ((h - Macro.FONTHEIGHT) >> 1), qc);
      UiSkin.textRight("+" + _po.shtAddition + " điểm", _x + w - 12, _y + ((h - Macro.FONTHEIGHT) >> 1), 0x7FD9FF);
      return;
    }
    DrawBase.drawBox(_x, _y, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH, 25, IDefines.KILL_FIGHT_BOOK_NONE_BORDER, false);
    if (_po.intId == 0) {
      DrawBase.setFont(Macro.font);
      DrawBase.DrawString("Có thể khảm", _x, _y, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH, 25, (short) 3, 0);
    } else {
      Image img = GameUI.getInstance().getObjectImg(_po.shtIcon);
      if (img != null) {
        GameUI.getInstance().drawOptionImage(g, img, (short)(_x + 0), _y, _modi);
      }
      DrawBase.DrawString(_po.strName, (short)(_x + IDefines.SKILL_FIGHT_BOOK_ATTRI_NAME_X), _y, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_BOOK_ATTRI_NAME_X, 25, (short) 6, 0);
      DrawBase.DrawString("Phẩm chất: " + _po.bytQuality, (short)(_x + IDefines.SKILL_FIGHT_BOOK_ATTRI_QUALITY_X), _y, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_BOOK_ATTRI_QUALITY_X, 25, (short) 6, 0);
      DrawBase.DrawString("+" + _po.shtAddition, _x, _y, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH, 25, (short) 10, 0);
    }
  }

  private void drawSkillImageOption(Graphics g, SkillObject _so, short _x, short _y, byte _modi, boolean _is, short _index, short _move) {
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    Image _img = GameUI.getInstance().getObjectImg(_so.shtIcon);
    if (_img != null) {
      DrawBase.drawImage(_img, _x + 0, _y, _modi);
    }
    g.setColor(16762434);
    StringBuffer _sb = new StringBuffer();
    _sb.append(_so.strName);
    int _showW = (Macro.SCREEN_WIDTH >> 1) - 12 - Macro.FONTW - 20;
    StringManager.drawWordRightToLeft(_sb.toString(), (short)(_x + 20), _y, _showW, 0, 1, _move == _index);
    DrawBase.DrawString(IDefines.SKILL_FIGHT_SKILL_PASSIVITY[_so.blnPassivity ? 1 : 0], (short)(_x + IDefines.SKILL_FIGHT_SKILL_ATTRI_TYPE_X - this.scroll_OFF), _y, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_SKILL_ATTRI_TYPE_X, 25, (short) 20, 16762434);
    DrawBase.DrawString(String.valueOf(_so.bytLv), (short)(_x + IDefines.SKILL_FIGHT_SKILL_ATTRI_LEVEL_X - this.scroll_OFF), _y, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_SKILL_ATTRI_LEVEL_X, 25, (short) 20, 16762434);
    String _temp = "";
    if (_is) {
      if (_so.bytKey == -1) {
        if (_so.bytLv <= 0) {
          _temp = " Không";
        }
      } else {
        _temp = GameUI.getInstance().getStringShortcutKey(_so.bytKey, true);
      }
    }
    DrawBase.DrawString(_temp, (short)(_x + IDefines.SKILL_FIGHT_SKILL_ATTRI_KEY_X - this.scroll_OFF), _y, IDefines.SKILL_FIGHT_BOOK_NONE_BOX_WIDTH - IDefines.SKILL_FIGHT_SKILL_ATTRI_KEY_X, 25, (short) 17, 16762434);
    g.setColor(5190917);
    g.drawRect(_x, _y, 15, 15);
  }

  private void drawMailImageOption(Graphics g, MailObject _mo, short _x, short _y, byte _modi, short _index, short _move) {
    short IconW = 16;
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width: 0;
    int _color;
    if (_mo.bytType == 0) {
      _color = _mo.blnIsRead ? 10841710 : 16711680;
    } else {
      _color = _mo.blnIsRead ? Macro.INT_PROP_COLOR[0] : 0;
    }
    int LineW = (Macro.SCREEN_WIDTH >> 1) - 12;
    if (_mo.bytType == 0 && Param.getInstance().imgEmallSystem != null) {
      GameUI.getInstance().drawOptionImage(g, Param.getInstance().imgEmallSystem, (short)(_x + IconW), _y, (byte) 24);
    }
    StringManager.drawWordRightToLeft(FormDes.STRING_INPUT_SUBJECT + _mo.strTitle, _mo.bytType == 0 ? _x + IconW: _x, _y, LineW, _color, 1, _move == _index);
    DrawBase.drawString(_mo.strTime, 6 + (Macro.SCREEN_WIDTH - 12) - 6 - this.scroll_OFF, _y, _color, 24);
  }

  public int getTaskColor(short _taskLv) {
    short _tempLv = (short)(_taskLv - ORPMe.ME.shtLevel);
    if (_tempLv < -5) {
      return Macro.INT_PROP_COLOR[0];
    } else {
      return _tempLv > 3 ? 16711680 : 5038949;
    }
  }

  private void initWordRoll(String _str, short _w) {
    this.shtWordRollStrW = (short) Macro.font.stringWidth(_str);
    this.shtWordRollShowW = _w;
    if (this.shtWordRollStrW > this.shtWordRollShowW) {
      this.blnWordRollType = true;
    } else {
      this.blnWordRollType = false;
    }
    this.shtWordRollX = 0;
  }

  private void drawWordRoll(Graphics g, short _pitchon, String _money, short _icon, String _str, int _color, short _x, short _y, boolean _bln) {++_x;
    if (_icon > 0) {
      Image img = GameUI.getInstance().getObjectImg(_icon);
      if (img != null) {
        GameUI.getInstance().drawOptionImage(g, img, (short)(_x - img.getWidth()), _y, (byte) 20);
        _x = (short)(_x + 10);
      }
    }
    g.setClip(_x, 0, this.shtWordRollShowW - 6, Macro.SCREEN_HEIGHT);
    g.setColor(UiSkin.ink(_color));   // chu den goc -> chu sang tren nen toi
    g.drawString(_str, _x + (_pitchon == this.getOneMove() ? this.shtWordRollX: 0), _y, 20);
    DCanvas.getInstance().clearScreen();
    if (_bln && _money != null) {
      g.drawString(_money, Macro.SCREEN_WIDTH - Macro.font.stringWidth(_money) - 15, _y, 20);
    }
  }

  private void logicWordRoll() {
    short _tempw = (short)(this.shtWordRollStrW - this.shtWordRollShowW);
    this.shtWordRollX = (short)(this.shtWordRollX - 2);
    if (this.shtWordRollX <= -(_tempw + this.shtWordRollShowW)) {
      this.shtWordRollX = this.shtWordRollShowW;
    }
  }

  public void drawFullTiTle(Graphics g, String _title, int _length, int _move, int _max) {
    DCanvas.getInstance().drawmenuBack(g, _length, Macro.FONTHEIGHT, _move, _max);
    int titleBox_w = 70;
    if (titleBox_w < Macro.font.stringWidth(_title)) {
      int var8 = Macro.font.stringWidth(_title);
    }
    LayoutStyle.getInstance().drawEarBox(g, _title, 16762434, IDefines.GLOBAL_UI_MAIN_TITLEBOX_X, 0, IDefines.GLOBAL_UI_MAIN_TITLEBOX_WIDTH, 30);
  }

  public boolean getShopFull() {
    if (Param.getInstance().hShopPackage == null) {
      return false;
    } else {
      byte _number = 0;
      for (Enumeration _ea = Param.getInstance().hShopPackage.elements(); _ea.hasMoreElements(); ++_number) {
        _ea.nextElement();
      }
      return _number >= Param.getInstance().bytShopBag;
    }
  }

  public void addShopProp(PackageObject _po, byte _type) {
    byte i;
    if (Param.getInstance().bytsShopBagType == null) {
      Param.getInstance().bytsShopBagType = new byte[1];
      Param.getInstance().bytsShopBagType[0] = _type;
    } else {
      i = -1;
      for (i = 0; i < Param.getInstance().bytsShopBagType.length; ++i) {
        if (Param.getInstance().bytsShopBagType[i] == _type) {
          i = 1;
          break;
        }
      }
      if (i == -1) {
        byte[] _temp = Param.getInstance().bytsShopBagType;
        Param.getInstance().bytsShopBagType = new byte[_temp.length + 1];
        System.arraycopy(_temp, 0, Param.getInstance().bytsShopBagType, 0, _temp.length);
        Param.getInstance().bytsShopBagType[_temp.length] = _type;
      }
    }
    if (Param.getInstance().hShopPackage == null) {
      Param.getInstance().hShopPackage = new Hashtable();
      this.bytAddShopNumber = 0;
    }++this.bytAddShopNumber;
    for (i = 0; i < Param.getInstance().bytShopBag; ++i) {
      if (!Param.getInstance().hShopPackage.containsKey(new Integer(i))) {
        _po.intPOindex = i;
        Param.getInstance().hShopPackage.put(new Integer(i), _po);
        break;
      }
    }
  }

  public void buyShop() {
    String _name = ((PackageObject) Param.getInstance().hShopPackage.get(new Integer(getInstance().personalShopSellPackage.getCellBoxIndex()))).strName;
    int _color = ((PackageObject) Param.getInstance().hShopPackage.get(new Integer(getInstance().personalShopSellPackage.getCellBoxIndex()))).intColor;
    int _money = ((PackageObject) Param.getInstance().hShopPackage.get(new Integer(getInstance().personalShopSellPackage.getCellBoxIndex()))).intPaiMaiPrice;
    short _num = ((PackageObject) Param.getInstance().hShopPackage.get(new Integer(getInstance().personalShopSellPackage.getCellBoxIndex()))).shtPOnum;
    StringBuffer _sb = new StringBuffer();
    _sb.append("Bạn thật sự muốn tiêu ");
    _sb.append(_money);
    _sb.append(" sò để mua");
    if (_num > 0) {
      _sb.append(_num);
      _sb.append(" cái ");
    }
    _sb.append(_name);
    _sb.append(" không？");
    GameControl.getInstance().CreateState((byte) 7);
    DialogUI.getInstance().setDialog((byte) 121, _sb.toString(), (byte) 2);
  }

  public void mallShop() {
    PackageObject po = (PackageObject)((Hashtable) Param.getInstance().hMallPackage.get(new Integer(this.tabStyleInstance.getTabCurrentIndex()))).get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
    String _name = po.strName;
    int _color = po.intColor;
    int _money = po.intPaiMaiPrice;
    short _num = po.shtPOnum;
    StringBuffer _sb = new StringBuffer();
    _sb.append("Bạn thật sự muốn dùng ");
    _sb.append(_money * Param.getInstance().intMallNum);
    _sb.append(" KNB để mua ");
    if (_num > 0) {
      _sb.append(Param.getInstance().intMallNum);
      _sb.append(" cái ");
    }
    _sb.append(_name);
    _sb.append(" không？");
    GameControl.getInstance().CreateState((byte) 7);
    DialogUI.getInstance().setDialog((byte) 109, _sb.toString(), (byte) 2);
  }

  public void shopNPC() {
    Hashtable buyTable = null;
    PackageObject lookPo = null;
    String _name;
    byte index;
    switch (Macro.NPC_STEP_SELECT) {
    case 2:
      int buyIndex = Param.getInstance().npcShopBarTabStyle.getTabCurrentIndex();
      buyTable = (Hashtable) Param.getInstance().hNpcBarPackTable.get(new Integer(buyIndex));
      index = Param.getInstance().npcShopBarPackage.getCellBoxIndex();
      if (buyTable != null && buyTable.containsKey(new Integer(index))) {
        lookPo = (PackageObject) buyTable.get(new Integer(index));
        _name = lookPo.strName;
        int _color = lookPo.intColor;
        int _money = lookPo.intPrice;
        short _num = lookPo.shtPOnum;
        StringBuffer _sb = new StringBuffer();
        _sb.append("Bạn thật sự muốn dùng ");
        _sb.append(_money * Param.getInstance().intMallNum);
        _sb.append(" sò để mua ");
        _sb.append(Param.getInstance().intMallNum);
        _sb.append(" cái ");
        _sb.append(_name);
        _sb.append(" không？");
        GameControl.getInstance().CreateState((byte) 7);
        DialogUI.getInstance().setDialog((byte) 114, _sb.toString(), (byte) 2);
      }
      break;
    case 3:
      _name = Param.getInstance().npcShopOursTabArray[getInstance().tabStyleInstance.getTabCurrentIndex()];
      buyTable = (Hashtable) Param.getInstance().hNpcOursPackTable.get(_name);
      index = Param.getInstance().personalPackage.getCellBoxIndex();
      if (buyTable != null && buyTable.containsKey(new Integer(index))) {
        lookPo = (PackageObject) buyTable.get(new Integer(index));
        _name = lookPo.strName;
        int _color = lookPo.intColor;
        int _money = lookPo.intPrice;
        short _num = lookPo.shtPOnum;
        StringBuffer _sb = new StringBuffer();
        _sb.append("Bạn muốn bán ");
        if (_num > 0) {
          _sb.append(_num);
          _sb.append(" cái ");
        }
        _sb.append(_money);
        _sb.append(" thu về ");
        _sb.append(_name);
        _sb.append(" không？");
        GameControl.getInstance().CreateState((byte) 7);
        DialogUI.getInstance().setDialog((byte) 114, _sb.toString(), (byte) 2);
      }
    }
  }

  private void initSet() {
    if (this.triangle == null) {
      this.triangle = new QSprite[2];
      for (int i = 0; i < this.triangle.length; ++i) {
        this.triangle[i] = ImageManager.loadSpriteById(1, ImageManager.EncodespriteId("littlearrow", String.valueOf(i)), "littlearrow", "littlearrow", "loading");
      }
      this.triangle[0].setAnimation(1);
      this.triangle[1].setAnimation(3);
    }
    this.setData = new byte[7];
    this.setData[0] = (byte)(Rms.blnChatWChannel ? 1 : 2);
    this.setData[1] = (byte)(Rms.blnWeather ? 1 : 2);
    this.setData[2] = (byte)(Rms.blnShowRole ? 2 : 1);
    this.setData[3] = (byte)(Rms.bytLevalFunctionFlag + 1);
    this.setData[4] = (byte)(Rms.bytShowName + 1);
    this.setData[5] = (byte)(Rms.blnAutoWalk ? 1 : 2);
    this.setData[6] = (byte)(Rms.blnAutoSelect ? 1 : 2);
    this.bytSetChannel = (byte)(this.setData[0] - 1);
    this.bytSetWeather = (byte)(this.setData[1] - 1);
    this.bytSetShowRole = (byte)(this.setData[2] - 1);
    this.bytSetShow = (byte)(this.setData[3] - 1);
    this.bytShowName = (byte)(this.setData[4] - 1);
    this.bytAutoWalk = (byte)(this.setData[5] - 1);
    this.bytAutoSelect = (byte)(this.setData[6] - 1);
    DebugFrame.getInstance().logIn("blnBusiness:" + Rms.blnBusiness);
  }

  private void initShortcut() {
    this.hotkeyX = GameUI.getInstance().shtDownHotKeyXOff;
    this.clearMove();
    int _offy = Macro.FONTHEIGHT + 2;
    short _tabY = (short)(44 + 23 + Macro.FONTHEIGHT + 4 + _offy);
    short _tabW = (short)(Macro.SCREEN_WIDTH - 12);
    this.tabStyleInstance.initTabStyle((short) 6, _tabY, _tabW, (short) 32, IDefines.SHORTCUT_UI_TAB, TabState);
    this.tabStyleInstance.TabFocuse = true;
    if (TabState == 0) {
      if (Param.getInstance().vSkillList != null) {
        this.HashSkillList = new Hashtable();
        int i = 0;
        for (int index = 0; i < Param.getInstance().vSkillList.size(); ++i) {
          SkillObject skill = (SkillObject) Param.getInstance().vSkillList.elementAt(i);
          if (skill.bytLv > 0) {
            this.HashSkillList.put(new Integer(index), skill); ++index;
            GameUI.getInstance().addObjectImg(skill.shtIcon, "prop");
          }
        }
        this.GetContainer = Param.getInstance().vSkillList.size();
      } else {
        this.GetContainer = 24;
      }
    } else if (TabState == 3) {
      if (ORPMe.ME.hPackagePet != null) {
        this.GetContainer = ORPMe.ME.hPackagePet.size();
      }
    } else if (TabState != 1 && TabState != 4) {
      if (this.bytsFunction != null) {
        this.HashFunction = new Hashtable();
        for (int i = 0; i < this.bytsFunction.length; ++i) {
          PackageObject _po = new PackageObject();
          _po.intPOindex = i;
          _po.strName = this.strsFunction[i];
          _po.shtIcon = this.FunctionPicID[i];
          GameUI.getInstance().addObjectImg(_po.shtIcon, "sys");
          this.HashFunction.put(new Integer(_po.intPOindex), _po);
        }
        this.GetContainer = this.bytsFunction.length;
      }
    } else {
      this.GetContainer = Param.getInstance().packageBoxMaxNum;
    }
    this.boxNum = this.GetContainer <= 24 ? 24 : this.GetContainer + (8 - this.GetContainer % 8);
    this._holex = 12;
    this._holey = _tabY + 32 + 2;
    this._holew = Macro.SCREEN_WIDTH - 24;
    this._holeh = Macro.SCREEN_HEIGHT - this._holey - 31 - Macro.FONTHEIGHT;
    this.Shortcut = new PackageBox(this._holex, this._holey, this._holew, this._holeh, this.boxNum, false);
    this.setButton(1, 0, 2);
  }

  public void initKey() {
    this.bytsFunction = Pram.SystemKeyID;
    this.FunctionPicID = new byte[this.bytsFunction.length];
    this.strsFunction = new String[this.bytsFunction.length];
    for (byte i = 0; i < this.bytsFunction.length; ++i) {
      this.strsFunction[i] = Pram.SystemKeyName[i];
      this.FunctionPicID[i] = Pram.KEYFUNCTION_PNG_ID[i];
    }
  }

  private void clearShortcut() {
    Param.getInstance().hImgObject = null;
    TabState = 0;
    this.HashSkillList = null;
    this.HashFunction = null;
    this.Shortcut = null;
    this.strsFunction = null;
    Param.getInstance().IntRgbColor = null;
    Param.getInstance().hImgObject = null;
  }

  private void drawShortcut(Graphics g) {
    DCanvas.getInstance().drawTileTextBG(g, "Thiết lập phím tắt");
    int _frameX = 12;
    int _frameWidth = Macro.SCREEN_WIDTH - 24;
    int _frameY = 44;
    int _frameH = 23 + Macro.FONTHEIGHT + 4;
    this.hotkeyY = _frameY + 2;
    DrawBase.drawBox(_frameX, _frameY, _frameWidth, _frameH, new int[] {
      IDefines.UI_THEME_BACKGROUND,
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_LIGHT
    },
    true);
    String replace = DCanvas.getInstance().blnIsTouch ? "": "Nhấn phím 9 để chuyển thanh kỹ năng";
    DrawBase.drawString(replace, Macro.SCREEN_WIDTH >> 1, this.hotkeyY + 23 + 1, 16762434, 17);
    String replacekey = DCanvas.getInstance().blnIsTouch ? "Nhấn vào từng phím tắt tương ứng để đặt phím tắt": "Nhấn phím số tương ứng để đặt phím tắt";
    StringManager.drawWordRightToLeft(replacekey, this._holex, Macro.SCREEN_HEIGHT - 31 - Macro.FONTHEIGHT - 4, Macro.SCREEN_WIDTH - 24, 16762434, 0, true);
    GameUI.getInstance().drawChangeKey(g, this.hotkeyX, this.hotkeyY + 23);
    GameUI.getInstance().drawShortcutKeys(g, this.hotkeyX, this.hotkeyY + 23, GameUI.getInstance().bytShortcutKeysType);
    this.tabStyleInstance.drawTabStyle(g);
    if (TabState == 0) {
      this.Shortcut.draw(this.HashSkillList);
    } else if (TabState == 3) {
      this.Shortcut.draw(ORPMe.ME.hPackagePet);
    } else if (TabState != 1 && TabState != 4) {
      if (TabState == 2) {
        this.Shortcut.draw(this.HashFunction);
      }
    } else {
      this.Shortcut.draw(Param.getInstance().hPackage);
    }
  }

  private void ChangeTabState() {
    byte newChatRelation = this.tabStyleInstance.getTabCurrentIndex();
    if (TabState != newChatRelation) {
      TabState = newChatRelation;
      switch (TabState) {
      case 0:
      case 2:
      case 3:
      default:
        break;
      case 1:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendFrameLeechdom((byte) 1, (byte) 0, 0);
        break;
      case 4:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendFramePeculiar((byte) 1, (byte) 0, 0, -1, (byte) 0);
      }
      this.initShortcut();
    }
  }

  private void SetShortcutKey() {
    if (DCanvas.getInstance().isKeyDown(2)) {
      this.KeyNum = 0;
      this.sendDate(this.KeyNum);
    } else if (DCanvas.getInstance().isKeyDown(4)) {
      this.KeyNum = 1;
      this.sendDate(this.KeyNum);
    } else if (DCanvas.getInstance().isKeyDown(8)) {
      this.KeyNum = 2;
      this.sendDate(this.KeyNum);
    } else if (DCanvas.getInstance().isKeyDown(16)) {
      this.KeyNum = 3;
      this.sendDate(this.KeyNum);
    } else if (DCanvas.getInstance().isKeyDown(32)) {
      this.KeyNum = 4;
      this.sendDate(this.KeyNum);
    } else if (DCanvas.getInstance().isKeyDown(64)) {
      this.KeyNum = 5;
      this.sendDate(this.KeyNum);
    } else if (DCanvas.getInstance().isKeyDown(128)) {
      this.KeyNum = 6;
      this.sendDate(this.KeyNum);
    } else if (DCanvas.getInstance().isKeyDown(256)) {
      this.KeyNum = 7;
      this.sendDate(this.KeyNum);
    } else if (DCanvas.getInstance().isKeyDown(512)) {
      GameUI.getInstance().doChangeKeyType();
    }
  }

  private void sendDate(int _keynum) {
    if (Param.popupDialogInstance.getIsShow()) {
      byte _num = (byte)(DCanvas.getInstance().bytDrawKeyIndex[_keynum] + GameUI.getInstance().bytShortcutKeysType * 13);
      switch (TabState) {
      case 0:
        int selMove = this.Shortcut.getCellBoxIndex();
        SkillObject skill = (SkillObject) this.HashSkillList.get(new Integer(selMove));
        if (skill != null) {
          int indexInSkillList = searchSkillIndexById(Param.getInstance().vSkillList, skill.intId);
          if (indexInSkillList != -1) {
            GameUI.getInstance().setSkillKey(indexInSkillList, _num);
          }
        } else {
          DebugFrame.getInstance().logIn("Error!! 获取快捷键技能列表序号错误!");
        }
        break;
      case 1:
      case 4:
        GameUI.getInstance().setGoodsKey(new Integer(this.Shortcut.getCellBoxIndex()), _num);
        break;
      case 2:
        byte _type = this.bytsFunction[this.Shortcut.getCellBoxIndex()];
        GameUI.getInstance().setSystemKey(_num, _type);
        this.initKey();
      case 3:
      }
    }
  }

  private void initMoveKey() {
    this.strsFunction = new String[] {
      "Phương án 1",
      "Phương án 2"
    };
    this.shtMenuMoveLength = (short) this.strsFunction.length;
    this.bytWordMaxH = (byte)((Macro.shtRectHeight - 20) / Macro.FONTHEIGHT);
    byte _temp = this.getIsPitchOn(DCanvas.getInstance().intMoveKey);
    this.strsFunction[_temp] = this.strsFunction[_temp] + "(kích hoạt)";
    if (_temp > this.bytWordMaxH) {
      this.shtOneMenuMove = (short)(this.bytWordMaxH - 1);
      this.shtOneMenuRoll = (short)(_temp - this.bytWordMaxH - 1);
    } else {
      this.shtOneMenuMove = _temp;
      this.shtOneMenuRoll = 0;
    }
    this.setButton(1, 10, 2);
    Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
  }

  private void drawMoveKey(Graphics g) {
    this.drawFullTiTle(g, this.strOneTitlestr, this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
    LayoutStyle.getInstance().drawBeforeBackGround(4, 38, (Macro.SCREEN_WIDTH - 8), Macro.SCREEN_HEIGHT - 38 - 30, new int[] {
      IDefines.UI_THEME_GOLD,
      IDefines.UI_THEME_PANEL_DARK,
      IDefines.UI_THEME_PANEL
    });
    DrawBase.drawBox(14, 43, StringManager.getNewLineW() - 4, Macro.FONTHEIGHT * 2 + 10, new int[] {
      14995858,
      16642234
    },
    true);
    DrawBase.drawBox(14, 43 + Macro.FONTHEIGHT * 2 + 20, StringManager.getNewLineW() - 4, Macro.SCREEN_HEIGHT - 38 - 5 - Macro.FONTHEIGHT * 2 - 20 - 34, new int[] {
      14995858,
      16642234
    },
    true);
    LayoutStyle.getInstance().drawSelectBox(12, 43 + this.shtOneMenuMove * Macro.FONTHEIGHT, StringManager.getNewLineW(), Macro.FONTHEIGHT);
    short bgbox_x = (short)((Macro.SCREEN_WIDTH - Macro.font.stringWidth("Đi lên trên：Phím lên")) / 2);
    short bgbox_y = (short)(Macro.SCREEN_HEIGHT / 2);
    short bgbox_w = (short)(Macro.SCREEN_WIDTH - 2 * bgbox_x);
    short bgbox_h = (short)(Macro.FONTHEIGHT * 4);
    g.setColor(0);
    byte i;
    int _y;
    if (this.shtMenuMoveLength > this.bytWordMaxH) {
      for (i = 0; i < this.bytWordMaxH; ++i) {
        _y = 43 + i * Macro.FONTHEIGHT;
        g.drawString(this.strsFunction[i + this.shtOneMenuRoll], 17, _y, 20);
      }
    } else {
      for (i = 0; i < this.shtMenuMoveLength; ++i) {
        _y = 43 + i * Macro.FONTHEIGHT;
        g.drawString(this.strsFunction[i], 17, _y, 20);
      }
    }
    short _temprectH = (short)((this.MENU_HEIGHT + 18 - (Macro.FONTHEIGHT + 3 + 20 + Macro.FONTHEIGHT + 6 + 2)) / 2);
    _y = (short)(this.MENU_HEIGHT - 3 - _temprectH + 13);
    GameUI.getInstance().drawWordMove(g, this.getMoveKeyInfo(this.getOneMove()), bgbox_x, bgbox_y, (byte) 20);
    DCanvas.getInstance().setOptionSpoolr(g, Macro.SCREEN_WIDTH - 12, Macro.FONTHEIGHT + 16, Macro.shtRectHeight, this.bytWordMaxH, this.shtMenuMoveLength, this.getOneMove(), false);
  }

  private String[] getMoveKeyInfo(short _move) {
    return new String[0];
  }

  private byte[] getMoveKey(short _move) {
    return new byte[0];
  }

  private byte getIsPitchOn(int[] _key) {
    switch (_key[1]) {
    case 4:
      return 3;
    case 16:
      return 1;
    case 256:
      return 5;
    case 4096:
      return 2;
    case 8192:
      return 4;
    case 16384:
      return 0;
    default:
      return - 1;
    }
  }

  private void clearMoveKey() {
    this.strsFunction = null;
    Param.getInstance().IntRgbColor = null;
    Param.getInstance().hImgObject = null;
  }

  public void initMacroChat() {
    this.shtMenuMoveLength = 5;
    byte _temp = 0;
    this.strsFunction = new String[10];
    byte i;
    if (Rms.strsMacroChat != null) {
      for (i = 0; i < Rms.strsMacroChat.length / 2; ++i) {
        this.strsFunction[i * 2] = _temp + 1 + "." + Rms.strsMacroChat[i * 2];
        this.strsFunction[i * 2 + 1] = Rms.strsMacroChat[i * 2 + 1]; ++_temp;
      }
    }
    for (i = 4; i > _temp - 1; --i) {
      this.strsFunction[i * 2] = i + 1 + ".Câu thông dụng ( Chưa sử dụng )";
      this.strsFunction[i * 2 + 1] = "";
    }
    this.setButton(1, 9, 2);
    Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
  }

  public void setMacroChat(String _title, String _content) {
    this.strsFunction[this.getOneMove() * 2] = this.getOneMove() + 1 + "." + _title;
    this.strsFunction[this.getOneMove() * 2 + 1] = _content;
  }

  private void drawMacroChat(Graphics g) {
    this.drawFullTiTle(g, this.strOneTitlestr, this.shtMenuMoveLength, this.getOneMove(), this.bytWordMaxH);
    LayoutStyle.getInstance().drawSelectBox(12, Macro.FONTHEIGHT + 16 + this.shtOneMenuMove * Macro.FONTHEIGHT, StringManager.getNewLineW(), Macro.FONTHEIGHT);
    g.setColor(0);
    int _y;
    if (this.shtMenuMoveLength > this.bytWordMaxH) {
      for (byte i = 0; i < this.bytWordMaxH; ++i) {
        _y = Macro.FONTHEIGHT + 16 + i * Macro.FONTHEIGHT;
        g.drawString(this.strsFunction[(i + this.shtOneMenuRoll) * 2], 12, _y, 20);
      }
    } else {
      for (short i = 0; i < this.shtMenuMoveLength; ++i) {
        _y = Macro.FONTHEIGHT + 16 + i * Macro.FONTHEIGHT;
        g.drawString(this.strsFunction[i * 2], 12, _y, 20);
      }
    }
  }

  private void clearMacroChat() {
    this.strsFunction = null;
    Param.getInstance().IntRgbColor = null;
  }

  public String getLeaguerRemark(TeamObject _to) {
    String _remark = "";
    if (this.bytMenuState == 34) {
      switch (_to.bytTroopRank) {
      case 1:
        _remark = "Bang chúng";
        break;
      case 2:
        _remark = "Phó bang chủ";
        break;
      case 3:
        _remark = "Bang chủ";
      }
    } else if (this.bytMenuState == 35 && _to.bytTeamId != 0) {
      _remark = _to.bytTeamId + "Đội";
    }
    return _remark;
  }

  private String getRoleRelation(byte _type) {
    switch (_type) {
    case 1:
      return "Sư phụ";
    case 2:
      return "Đồ đệ";
    default:
      return "";
    }
  }

  private void logicFriendList() {
    Param.getInstance().shtNoncePage = 1;
    this.clearMove();
    if (Param.getInstance().vCommonList == null) {
      this.shtMenuMoveLength = 0;
      if (this.bytFriendSendType == 0) {
        this.bytFriendSendType = 1;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendHailFellow((byte) 1, (byte) 1, "");
      }
    }
    this.setButton(1, 4, 2);
  }

  private void logicMentoringList() {
    Param.getInstance().shtNoncePage = 1;
    this.clearMove();
    if (this.vTempVessel == null) {
      this.setButton(1, 100, 2);
      this.shtMenuMoveLength = 0;
      if (this.bytMentorSendType == 0) {
        this.bytMentorSendType = 1;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendShiTu_Option((byte) 1, -1);
      }
    } else {
      this.setButton(1, 4, 2);
      this.addFriendImage();
    }
  }

  public void addFriendImage() {
    if (this.bytMenuState == -31) {
      this.addSocialIntercourse();
    } else {
      Param.getInstance().shtAllPage = (short)((this.vTempVessel.size() - 1) / 20 + 1);
      if (Param.getInstance().IntRgbColor == null) {
        Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
      }
      if (Param.getInstance().shtNoncePage >= Param.getInstance().shtAllPage) {
        byte _lenght = (byte)(this.vTempVessel.size() - (Param.getInstance().shtNoncePage - 1) * 20);
        this.shtMenuMoveLength = (short)(_lenght > 20 ? 20 : _lenght);
      } else {
        this.shtMenuMoveLength = 20;
      }
    }
  }

  public void addSocialIntercourse() {
    Param.getInstance().shtAllPage = (short)((Param.getInstance().vCommonList.size() - 1) / 20 + 1);
    if (Param.getInstance().IntRgbColor == null) {
      Param.getInstance().IntRgbColor = DrawBase.getRGB(StringManager.getNewLineW(), (short) Macro.FONTHEIGHT, 1144385017);
    }
    if (Param.getInstance().shtNoncePage >= Param.getInstance().shtAllPage) {
      byte _lenght = (byte)(Param.getInstance().vCommonList.size() - (Param.getInstance().shtNoncePage - 1) * 20);
      this.shtMenuMoveLength = (short)(_lenght > 20 ? 20 : _lenght);
    } else {
      this.shtMenuMoveLength = 20;
    }
  }

  public void setFocus(int layout) {
    switch (layout) {
    case 0:
      this.rView.setViewFocal(true);
      Param.getInstance().personalPackage.setFocal(false);
      this.tabStyleInstance.TabFocuse = false;
      this.bytMoveType = 0;
      this.bytMenuState = 10;
      break;
    case 1:
      this.rView.setViewFocal(false);
      Param.getInstance().personalPackage.setFocal(true);
      this.tabStyleInstance.TabFocuse = false;
      this.bytMoveType = 1;
      this.setSelectedButton(this.bytMenuState != -35 && this.bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      break;
    case 2:
      this.rView.setViewFocal(false);
      Param.getInstance().personalPackage.setFocal(false);
      this.tabStyleInstance.TabFocuse = true;
      this.bytMoveType = 2;
      break;
    case 3:
      this.rView.setViewFocal(false);
      Param.getInstance().personalPackage.setFocal(false);
      this.tabStyleInstance.TabFocuse = false;
      this.bytMoveType = 3;
    }
  }

  private void setNpcBusinessButton(byte _type) {
    byte sellIndex;
    switch (_type) {
    case 2:
      if (Param.getInstance().npcShopBarPackage != null && Param.getInstance().npcShopBarPackage.getFocal()) {
        sellIndex = Param.getInstance().npcShopBarTabStyle.getTabCurrentIndex();
        Hashtable buyTable = (Hashtable) Param.getInstance().hNpcBarPackTable.get(new Integer(sellIndex));
        int boxIndex = Param.getInstance().npcShopBarPackage.getCellBoxIndex();
        if (buyTable != null && buyTable.containsKey(new Integer(boxIndex))) {
          PackageObject po = (PackageObject) buyTable.get(new Integer(boxIndex));
          int stackMax = po.bytBagPlace & 0xFF;   // so luong toi da gui dang byte: doc khong dau (vd 200 khong thanh -56)
          if (po.bytBagPlace != 0 && stackMax > 1) {
            this.blnBusinessMore = true;
            this.intMaxNum = stackMax;
          } else {
            this.blnBusinessMore = false;
            this.intMaxNum = 1;
          }
          this.setButton(1, 4, 2);
        } else {
          this.setButton(1, 100, 2);
        }
      }
      break;
    case 3:
      if (Param.getInstance().personalPackage != null && Param.getInstance().personalPackage.getFocal()) {
        sellIndex = this.tabStyleInstance.getTabCurrentIndex();
        String Name = Param.getInstance().npcShopOursTabArray[sellIndex];
        Hashtable sellTable = (Hashtable) Param.getInstance().hNpcOursPackTable.get(Name);
        int boxIndex = Param.getInstance().personalPackage.getCellBoxIndex();
        if (sellTable != null && sellTable.containsKey(new Integer(boxIndex))) {
          this.setButton(1, 4, 2);
        } else {
          this.setButton(1, 100, 2);
        }
      }
      break;
    default:
      this.setButton(1, 100, 2);
      this.blnBusinessMore = false;
    }
    Macro.NPC_STEP_SELECT = _type;
  }

  private void setNpcStorageButton(byte _type) {
    byte boxIndex;
    switch (_type) {
    case 10:
      boxIndex = Param.getInstance().npcShopBarPackage.getCellBoxIndex();
      if (Param.getInstance().hNpcStorage != null && Param.getInstance().hNpcStorage.containsKey(new Integer(boxIndex))) {
        PackageObject po = (PackageObject) Param.getInstance().hNpcStorage.get(new Integer(boxIndex));
        if (po.shtPOnum != 0 && po.shtPOnum != -1) {
          this.intMaxNum = po.shtPOnum;
        } else {
          this.intMaxNum = 1;
        }
        this.setButton(1, 4, 2);
      } else {
        this.setButton(1, 100, 2);
      }
      break;
    case 21:
    case 22:
    case 23:
    case 24:
    case 25:
      boxIndex = this.tabStyleInstance.getTabCurrentIndex();
      String Name = Param.getInstance().npcShopOursTabArray[boxIndex];
      Hashtable sellTable = (Hashtable) Param.getInstance().hNpcOursPackTable.get(Name);
      boxIndex = Param.getInstance().personalPackage.getCellBoxIndex();
      if (sellTable != null && sellTable.containsKey(new Integer(boxIndex))) {
        PackageObject po = (PackageObject) sellTable.get(new Integer(boxIndex));
        if (po.shtPOnum != 0 && po.shtPOnum != -1) {
          this.intMaxNum = po.shtPOnum;
        } else {
          this.intMaxNum = 1;
        }
        this.setButton(1, 4, 2);
      } else {
        this.setButton(1, 100, 2);
      }
      break;
    default:
      this.setButton(1, 100, 2);
    }
  }

  public void setNpcStorageSelect() {
    if (Param.getInstance().personalPackage != null && Param.getInstance().personalPackage.getFocal()) {
      int index = this.tabStyleInstance.getTabCurrentIndex();
      switch (index) {
      case 0:
        Macro.NPC_STEP_SELECT = 21;
        break;
      case 1:
        Macro.NPC_STEP_SELECT = 22;
        break;
      case 2:
        Macro.NPC_STEP_SELECT = 23;
        break;
      case 3:
        Macro.NPC_STEP_SELECT = 24;
        break;
      case 4:
        Macro.NPC_STEP_SELECT = 25;
      }
    } else if (Param.getInstance().npcShopBarPackage.getFocal()) {
      Macro.NPC_STEP_SELECT = 10;
    }
  }
}