package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.DrawBase;
import common.GridTable;
import common.IDefines;
import common.IResConfig;
import common.LayoutStyle;
import common.PackageBox;
import game.CMidlet;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.ChatContent;
import means.ImageManager;
import means.QSprite;
import means.Rms;
import means.StringManager;
import means.Wap;
import model.MailObject;
import model.Map;
import model.MenuObject;
import model.ORPMe;
import model.PackageObject;
import model.SkillObject;
import model.TeamObject;
import network.NetManager;
import network.NetParse;
import network.NetSend;

public class DialogUI implements UIbase {

  public static DialogUI du;
  public static final byte dealBoxNum = 6;
  private final String STRING_TITLE_DEAL = "Giao Dịch";
  private final String STRING_TITLE_ALLOT = "Vật phẩm giao dịch";
  public final String STRING_CUE_DEAL = "Đưa vào giao dịch kim trán";
  public final String STRING_OPTION_SEE = "Mảnh \t Tiết";
  public static final String STRING_INPUT_GOLE = "Nhập Sò";
  public final String STRING_ADD_GOODS = "Thêm Vật Phẩm";
  public final String STRING_CONF_DEAL = "Xác Nhận Giao Dịch";
  public final String STRING_OPTION_DETAIL = "Chi tiết";
  public final String[] STRING_OPTION_ALLOT = new String[] {
    "Lắc Xúc Xắc",
    "Hủy Bỏ"
  };
  private boolean blnIsThis = false;
  public byte bytDealUiType;
  private String strDialog = "";
  private byte bagUpgradeType = -1;
  public String[] strContent;
  private String[] strEquipContent;
  public byte bytDialogState;
  public byte bytDialogSubState;
  public byte bytRectState;
  public byte bytDialogMove;
  public byte bytDialogRoll;
  private byte bytDialogMaxH;
  private byte bytFreamIndex;
  private byte[] bytButtonType;
  private String Titlestr = "";
  private int intTitleColor;
  private int intMyPropColor;
  private int intDialogTime;
  public byte bytDialogType;
  public TwoDialogUI twodialog;
  private GridTable dealBackTable;
  private GridTable dealTable;
  public PackageBox dealMyBox;
  public PackageBox dealPeerBox;
  public byte dealState;
  public final byte DEAL_MY_BOX = 0;
  public final byte DEAL_PEER_BOX = 1;
  public final byte DEAL_INPUT_MONEY = 2;
  private final byte DEAL_PERSONAL_TAB = 3;
  public final byte DEAL_PERSONAL_PACKAGE_BOX = 4;
  public final String DEAL_LOOK_PROPERTY = MenuUI.STRING_OPTION_SEE_KIND;
  public static final String DEAL_ADD_GOODS = "Thêm Vật Phẩm";
  public static final String DEAL_REPEAL_GOODS = "Đã Thu Hồi Hàng Hóa!";
  public final String DEAL_INPUT_MONEY_STR = "Nhập Sò";
  public static final String DEAL_LOCK = "Khóa Giao Dịch";
  public static final String DEAL_OK = "Xác Nhận Giao Dịch";
public static String LOAD_RESOURCE = "Đang tải tài nguyên....";
  QSprite dealQs;
  public byte dealPackageTabIndex;
  public boolean dealIsMyLock = false;
  public boolean dealIsPeerLock = false;
  int y_Offset = 0;
  private byte bytWordMoveType;
  private byte bytWordMoveStep;
  private short shtWordMoveUpY;
  private short shtWordMoveDownY;
  private short shtWordMoveArea;
  private short shtEquipRectW;
  private short shtEquipRectH;

  public DialogUI() {
    du = this;
  }

  public static DialogUI getInstance() {
    return du;
  }

  public void setBagUpgradeType(byte bagType) {
    this.bagUpgradeType = bagType;
  }

  public void init() {
    this.intMyPropColor = 0;
    this.bytButtonType = new byte[3];
  }

  public void clean() {
    du = null;
    Param.lngCountDownStartTime = -1L;
    Param.lngCountDownMaxTime = -1L;
    Param.lngCountDownLeftTime = -1L;
    Param.strCountDownTxt = "";
  }

  public void isThis(boolean _type) {
    this.blnIsThis = _type;
  }

  public void setButton(int _type, int _leftword, int _rightword) {
    this.bytButtonType[0] = (byte) _type;
    this.bytButtonType[1] = (byte) _leftword;
    this.bytButtonType[2] = (byte) _rightword;
  }

  public void paint(Graphics g) {
    if (FullInfo.getInstance() != null) {
      FullInfo.getInstance().paint(g);
    } else {
      switch (this.bytRectState) {
      case - 3 : DCanvas.getInstance().drawCueRect(g, this.shtEquipRectW, this.shtEquipRectH);
        short _tempx = (short)((Macro.SCREEN_WIDTH - this.shtEquipRectW) / 2 + 16);
        short _tempy = (short)((Macro.SCREEN_HEIGHT - this.shtEquipRectH) / 2 + 8);
        int var10003;
        if (Param.getInstance().intsDealRgbColor != null) {
          var10003 = this.shtEquipRectW - 28;
          int var10004 = _tempx - 4;
          int var10005 = _tempy + this.bytDialogMove * (Macro.FONTHEIGHT + 12);
          int var10006 = this.shtEquipRectW - 28;
          int var10007 = Macro.FONTHEIGHT + 8;
          g.drawRGB(Param.getInstance().intsDealRgbColor, 0, var10003, var10004, var10005, var10006, var10007, true);
        }
        byte i;
        if (Param.getInstance().vEquipDialog.size() > this.bytDialogMaxH) {
          for (i = 0; i < this.bytDialogMaxH; ++i) {
            var10003 = i + this.bytDialogRoll;
            this.drawAllotImageOption(g, (PackageObject) Param.getInstance().vEquipDialog.elementAt(var10003), _tempx, (short)(_tempy + i * (Macro.FONTHEIGHT + 12)), (byte) 20);
          }
        } else {
          for (i = 0; i < Param.getInstance().vEquipDialog.size(); ++i) {
            this.drawAllotImageOption(g, (PackageObject) Param.getInstance().vEquipDialog.elementAt(i), _tempx, (short)(_tempy + i * (Macro.FONTHEIGHT + 12)), (byte) 20);
          }
        }
        short _tempSpoorx = (short)((Macro.SCREEN_WIDTH + this.shtEquipRectW) / 2 - 14);
        short _ey = (short)((Macro.SCREEN_HEIGHT + this.shtEquipRectH) / 2 - 8);
        DCanvas.getInstance().setOptionSpoolr(g, _tempSpoorx, _tempy, _ey, this.bytDialogMaxH, Param.getInstance().vEquipDialog.size(), (byte)(this.bytDialogMove + this.bytDialogRoll), true);
        if (this.bytButtonType[1] == 100) {
          GameUI.getInstance().drawRectTypeA(g, "", this.strDialog, this.intMyPropColor, "");
          g.setColor(this.intTitleColor);
          g.drawString(this.Titlestr, Macro.SCREEN_WIDTH / 2, 2, 17);
          this.drawWordMove_Y(g, (short)(Macro.shtRectHeight - 26));
        }
        DCanvas.getInstance().drawSoftkey(g, this.bytButtonType[0], this.bytButtonType[1], this.bytButtonType[2], this.blnIsThis);
        break;
      case 2:
        this.twodialog.paint(g);
        if (common.UiSkin.enabled() && this.twodialog.ynW > 0 && this.blnIsThis) {
          // 2 nut nam duoi vach ngan, cach chu
          DCanvas.getInstance().drawSoftkey2(g, this.bytButtonType[0], this.bytButtonType[1], this.bytButtonType[2], this.blnIsThis, this.twodialog.ynX, this.twodialog.ynY + this.twodialog.ynH - 16 - (Macro.FONTHEIGHT + 8) + 8, this.twodialog.ynW);
          break;
        }
        DCanvas.getInstance().drawSoftkey2(g, this.bytButtonType[0], this.bytButtonType[1], this.bytButtonType[2], this.blnIsThis, (Macro.SCREEN_WIDTH - this.twodialog.bytRectWidth) / 2 - (Macro.FONTW >> 1) - 2, (Macro.SCREEN_HEIGHT - this.twodialog.shtRectHeight) / 2 + this.twodialog.shtRectHeight - Macro.FONTHEIGHT - 2, this.twodialog.bytRectWidth + Macro.FONTW + 4);
        break;
      case 3:
        this.twodialog.paint(g);
        DCanvas.getInstance().drawSoftkey2(g, this.bytButtonType[0], this.bytButtonType[1], this.bytButtonType[2], this.blnIsThis, this.twodialog.BackGroundX, this.twodialog.BackGroundY + this.twodialog.BackGroundH - Macro.FONTHEIGHT - 2, this.twodialog.BackGroundW);
        break;
      case 9:
        this.drawDeal();
        if (this.twodialog != null) {
          this.twodialog.paint(g);
        }
        DCanvas.getInstance().drawSoftkey(g, this.bytButtonType[0], this.bytButtonType[1], this.bytButtonType[2], this.blnIsThis);
        Param.popupDialogInstance.drawPopupDialog(g);
      }
    }
  }

  private void initDeal() {
    short backTableW = (short)(Macro.SCREEN_WIDTH - 28);
    short backTableH = (short)(Macro.SCREEN_HEIGHT - 46 - 47);
    this.dealBackTable = new GridTable((short) 14, (short) 46, backTableW, backTableH, (short) 3, (short) 1, new short[] {
      50,
      17,
      31
    },
    new short[] {
      100
    });
    short dealTableX = (short)(this.dealBackTable.getCell(1, 1).getCellX() + 2);
    short dealTableY = (short)(this.dealBackTable.getCell(1, 1).getCellY() + 2);
    short dealTableW = (short)(this.dealBackTable.getCell(1, 1).getCellW() - 4);
    short dealTableH = (short)(this.dealBackTable.getCell(1, 1).getCellH() - 4);
    this.y_Offset = 0;
    this.dealTable = new GridTable(dealTableX, dealTableY, dealTableW, dealTableH, (short) 3, (short) 3, new short[] {
      25,
      48,
      15
    },
    new short[] {
      38,
      24,
      38
    });
    int dealBoxW = 70;
    DrawBase.drawBox(this.dealTable.getCell(2, 1).getCellX(), this.dealTable.getCell(2, 1).getCellY(), this.dealTable.getCell(2, 1).getCellW(), this.dealTable.getCell(2, 1).getCellH(), IDefines.DIALOG_UI_DEAL_BOX_BACK_BORDER, true);
    int myDealBoxX = this.dealTable.getCell(2, 1).getCellX() + (this.dealTable.getCell(2, 1).getCellW() - dealBoxW >> 1);
    int myDealBoxY = this.dealTable.getCell(2, 1).getCellY() + (this.dealTable.getCell(2, 1).getCellH() - 46 >> 1);
    this.dealMyBox = new PackageBox(myDealBoxX, myDealBoxY + (this.y_Offset >> 1) + 2, dealBoxW, this.dealTable.getCell(2, 1).getCellH(), 6, false);
    int peerDealBoxX = this.dealTable.getCell(2, 3).getCellX() + (this.dealTable.getCell(2, 3).getCellW() - dealBoxW >> 1);
    int peerDealBoxY = this.dealTable.getCell(2, 3).getCellY() + (this.dealTable.getCell(2, 3).getCellH() - 46 >> 1);
    this.dealPeerBox = new PackageBox(peerDealBoxX, peerDealBoxY + (this.y_Offset >> 1) + 2, dealBoxW, this.dealTable.getCell(2, 3).getCellH(), 6, false);
    MenuUI.getInstance().tabStyleInstance.initTabStyle(this.dealBackTable.getCell(2, 1).getCellX(), (short)(this.dealBackTable.getCell(2, 1).getCellY() + 5), this.dealBackTable.getCell(2, 1).getCellW(), (short) 30, new String[] {
      MenuUI.STR_PACK_LIST[0],
      MenuUI.STR_PACK_LIST[1],
      MenuUI.STR_PACK_LIST[2],
      MenuUI.STR_PACK_LIST[4],
      MenuUI.STR_PACK_LIST[5]
    },
    (byte) 0);
    int personalPackageX = this.dealBackTable.getCell(3, 1).getCellX();
    int personalPackageY = this.dealBackTable.getCell(3, 1).getCellY() + 4;
    Param.getInstance().personalPackage = new PackageBox(personalPackageX, personalPackageY + (this.y_Offset >> 1) + 2, this.dealBackTable.getCell(3, 1).getCellW(), this.dealBackTable.getCell(3, 1).getCellH(), Param.getInstance().packageBoxMaxNum, true);
    this.dealQs = ImageManager.loadSpriteById(1, "deal", "deal", "deal", "ui");
    this.setButton(1, 4, 2);
    this.dealState = 4;
  }

  private void cleanDeal() {
    this.dealQs = null;
    this.dealPeerBox = null;
    this.dealMyBox = null;
    this.dealTable = null;
    this.dealBackTable = null;
    Param.getInstance().vDealDuiProp = null;
    Param.getInstance().vDealMyProp = null;
  }

  private void drawDeal() {
    DCanvas.getInstance().drawTileTextBG(DCanvas.gameG, STRING_TITLE_DEAL);
    DrawBase.drawBox(this.dealBackTable.getCell(1, 1).getCellX(), this.dealBackTable.getCell(1, 1).getCellY(), this.dealBackTable.getCell(1, 1).getCellW(), this.dealBackTable.getCell(1, 1).getCellH(), IDefines.DIALOG_UI_DEAL_AREA_BACK_BORDER, true);
    DrawBase.drawString(ORPMe.ME.strNickName, this.dealTable.getCell(1, 1).getCellX(), this.dealTable.getCell(1, 1).getCellY(), 7218, 0);
    DrawBase.drawBox(this.dealTable.getCell(2, 1).getCellX(), this.dealTable.getCell(2, 1).getCellY(), this.dealTable.getCell(2, 1).getCellW(), this.dealTable.getCell(2, 1).getCellH(), IDefines.DIALOG_UI_DEAL_BOX_BACK_BORDER, true);
    this.dealMyBox.draw(Param.getInstance().vDealMyProp);
    GameUI.getInstance().drawInputRect(DCanvas.gameG, Param.getInstance().intDealMyGold, this.dealTable.getCell(3, 1).getCellX(), this.dealTable.getCell(3, 1).getCellY() + 7, this.dealTable.getCell(3, 1).getCellW(), this.dealTable.getCell(3, 1).getCellH(), true);
    if (this.dealState == 2) {
      LayoutStyle.getInstance().drawChooseFrame(DCanvas.gameG, this.dealTable.getCell(3, 1).getCellX(), this.dealTable.getCell(3, 1).getCellY() + 7, this.dealTable.getCell(3, 1).getCellW(), this.dealTable.getCell(3, 1).getCellH());
    }
    if (this.dealIsMyLock) {
      DrawBase.drawRGB(DCanvas.gameG, (byte) 0, this.dealTable.getCell(2, 1).getCellX(), this.dealBackTable.getCell(1, 1).getCellY(), this.dealTable.getCell(2, 1).getCellW(), this.dealBackTable.getCell(1, 1).getCellH());
      DrawBase.drawRect(this.dealTable.getCell(2, 1).getCellX(), this.dealBackTable.getCell(1, 1).getCellY(), this.dealTable.getCell(2, 1).getCellW(), this.dealBackTable.getCell(1, 1).getCellH(), 8050176);
    }
    DrawBase.drawString(Param.getInstance().strDealName, this.dealTable.getCell(1, 3).getCellX(), this.dealTable.getCell(1, 3).getCellY(), 7218, 0);
    DrawBase.drawBox(this.dealTable.getCell(2, 3).getCellX(), this.dealTable.getCell(2, 3).getCellY(), this.dealTable.getCell(2, 3).getCellW(), this.dealTable.getCell(2, 3).getCellH(), IDefines.DIALOG_UI_DEAL_BOX_BACK_BORDER, true);
    this.dealPeerBox.draw(Param.getInstance().vDealDuiProp);
    GameUI.getInstance().drawInputRect(DCanvas.gameG, Param.getInstance().intDealGold, this.dealTable.getCell(3, 3).getCellX(), this.dealTable.getCell(3, 3).getCellY() + 7, this.dealTable.getCell(3, 3).getCellW(), this.dealTable.getCell(3, 3).getCellH(), true);
    if (this.dealIsPeerLock) {
      DrawBase.drawRGB(DCanvas.gameG, (byte) 0, this.dealTable.getCell(2, 3).getCellX(), this.dealBackTable.getCell(1, 1).getCellY(), this.dealTable.getCell(2, 3).getCellW(), this.dealBackTable.getCell(1, 1).getCellH());
      DrawBase.drawRect(this.dealTable.getCell(2, 3).getCellX(), this.dealBackTable.getCell(1, 1).getCellY(), this.dealTable.getCell(2, 3).getCellW(), this.dealBackTable.getCell(1, 1).getCellH(), 8050176);
    }
    this.dealQs.drawAnimationFrame(DCanvas.gameG, 0, 0, this.dealTable.getCell(2, 2).getCenterX(), this.dealTable.getCell(2, 2).getCenterY());
    MenuUI.getInstance().tabStyleInstance.drawTabStyle(DCanvas.gameG);
    DrawBase.drawBox(this.dealBackTable.getCell(3, 1).getCellX(), this.dealBackTable.getCell(3, 1).getCellY() + this.y_Offset, this.dealBackTable.getCell(3, 1).getCellW(), this.dealBackTable.getCell(3, 1).getCellH(), IDefines.DIALOG_UI_DEAL_AREA_BACK_BORDER, true);
    Param.getInstance().personalPackage.draw(Param.getInstance().hPackage);
    MenuUI.getInstance().drawMoney(DCanvas.gameG, ORPMe.Gold, -1, Macro.SCREEN_HEIGHT - 18, true);
  }

  private void updateDeal(byte event) {
    String[] optionStr;
    optionStr = (String[]) null;
    label117: switch (this.dealState) {
    case 0:
      switch (event) {
      case 1:
        this.dealMyBox.getKeyUp();
        break label117;
      case 2:
        if (this.dealMyBox.getLineIndex() < this.dealMyBox.getLineNum() - 1) {
          this.dealMyBox.getKeyDown();
        } else {
          this.dealMyBox.setFocal(false);
          MenuUI.getInstance().tabStyleInstance.TabFocuse = false;
          this.dealState = 2;
        }
        break label117;
      case 3:
        this.dealMyBox.getKeyLeft();
        break label117;
      case 4:
        if (this.dealMyBox.getColumnsIndex() < this.dealMyBox.getColumnsNum() - 1) {
          this.dealMyBox.getKeyRight();
        } else {
          this.dealMyBox.setFocal(false);
          this.dealPeerBox.setFocal(true);
          this.dealState = 1;
        }
        break label117;
      case 5:
        if (this.dealIsMyLock) {
          optionStr = new String[] {
            DEAL_OK
          };
        } else if (this.dealIsPeerLock) {
          optionStr = new String[] {
            DEAL_LOCK,
            DEAL_OK
          };
        } else if (this.dealMyBox.getCellBoxIsBedata(Param.getInstance().vDealMyProp)) {
          optionStr = new String[] {
            MenuUI.STRING_OPTION_SEE_KIND,
            DEAL_REPEAL_GOODS,
            DEAL_LOCK,
            DEAL_OK
          };
        } else {
          optionStr = new String[] {
            DEAL_LOCK,
            DEAL_OK
          };
        }
      default:
        break label117;
      }
    case 1:
      switch (event) {
      case 1:
        this.dealPeerBox.getKeyUp();
        break label117;
      case 2:
        if (this.dealPeerBox.getLineIndex() < this.dealPeerBox.getLineNum() - 1) {
          this.dealPeerBox.getKeyDown();
        } else {
          this.dealPeerBox.setFocal(false);
          MenuUI.getInstance().tabStyleInstance.TabFocuse = false;
          this.dealState = 2;
        }
        break label117;
      case 3:
        if (this.dealPeerBox.getColumnsIndex() > 0) {
          this.dealPeerBox.getKeyLeft();
        } else {
          this.dealPeerBox.setFocal(false);
          this.dealMyBox.setFocal(true);
          this.dealState = 0;
        }
        break label117;
      case 4:
        this.dealPeerBox.getKeyRight();
        break label117;
      case 5:
        if (this.dealIsMyLock) {
          optionStr = new String[] {
            DEAL_OK
          };
        } else if (this.dealIsPeerLock) {
          optionStr = new String[] {
            DEAL_LOCK,
            DEAL_OK
          };
        } else if (this.dealPeerBox.getCellBoxIsBedata(Param.getInstance().vDealDuiProp)) {
          optionStr = new String[] {
            DEAL_LOOK_PROPERTY,
            DEAL_LOCK,
            DEAL_OK
          };
        } else {
          optionStr = new String[] {
            DEAL_LOCK,
            DEAL_OK
          };
        }
      default:
        break label117;
      }
    case 2:
      switch (event) {
      case 1:
        this.dealMyBox.setFocal(true);
        this.dealState = 0;
        break label117;
      case 2:
        MenuUI.getInstance().tabStyleInstance.TabFocuse = true;
        this.dealState = 3;
      case 3:
      case 4:
      default:
        break label117;
      case 5:
        if (this.dealIsMyLock) {
          optionStr = new String[] {
            DEAL_OK
          };
        } else if (this.dealIsPeerLock) {
          optionStr = new String[] {
            DEAL_LOCK,
            DEAL_OK
          };
        } else {
          optionStr = new String[] {
            STRING_INPUT_GOLE,
            DEAL_LOCK,
            DEAL_OK
          };
        }
        break label117;
      }
    case 3:
      switch (event) {
      case 1:
        MenuUI.getInstance().tabStyleInstance.TabFocuse = false;
        this.dealState = 2;
        break;
      case 2:
        MenuUI.getInstance().tabStyleInstance.TabFocuse = false;
        Param.getInstance().personalPackage.setFocal(true);
        this.dealState = 4;
        break;
      case 3:
        MenuUI.getInstance().tabStyleInstance.getTabCurrentKeyLeft();
        break;
      case 4:
        MenuUI.getInstance().tabStyleInstance.getTabCurrentKeyRight();
        break;
      case 5:
        if (this.dealIsMyLock) {
          optionStr = new String[] {
            DEAL_OK
          };
        } else {
          optionStr = new String[] {
            DEAL_LOCK,
            DEAL_OK
          };
        }
      }
      this.setDealPackageMessage();
      break;
    case 4:
      switch (event) {
      case 1:
        if (Param.getInstance().personalPackage.getLineIndex() > 0) {
          Param.getInstance().personalPackage.getKeyUp();
        } else {
          Param.getInstance().personalPackage.setFocal(false);
          MenuUI.getInstance().tabStyleInstance.TabFocuse = true;
          this.dealState = 3;
        }
        break;
      case 2:
        if (Param.getInstance().personalPackage.getLineIndex() < Param.getInstance().personalPackage.getLineNum() - 1) {
          Param.getInstance().personalPackage.getKeyDown();
        }
        break;
      case 3:
        Param.getInstance().personalPackage.getKeyLeft();
        break;
      case 4:
        Param.getInstance().personalPackage.getKeyRight();
        break;
      case 5:
        if (this.dealIsMyLock) {
          optionStr = new String[] {
            DEAL_OK
          };
        } else if (this.dealIsPeerLock) {
          optionStr = new String[] {
            DEAL_LOCK,
            DEAL_OK
          };
        } else if (Param.getInstance().personalPackage.getCellBoxIsBedata(Param.getInstance().hPackage)) {
          optionStr = new String[] {
            DEAL_LOOK_PROPERTY,
            DEAL_ADD_GOODS,
            DEAL_LOCK,
            DEAL_OK
          };
        } else {
          optionStr = new String[] {
            DEAL_LOCK,
            DEAL_OK
          };
        }
      }
    }
    if (optionStr != null && !optionStr.equals("")) {
      GameUI.getInstance().setTwoMenu((byte) 9, optionStr, (byte) 8);
    }
    if (event == 6) {
      this.cleanDeal();
    }
  }

  private void updateDealTouch() {
    if (DCanvas.getInstance().IsPointerDown(this.dealMyBox.getShowX(), this.dealMyBox.getShowY(), this.dealMyBox.getShowW(), this.dealMyBox.getShowH()) && this.dealState != 0) {
      this.dealState = 0;
      this.dealMyBox.setFocal(true);
      this.dealPeerBox.setFocal(false);
      MenuUI.getInstance().tabStyleInstance.TabFocuse = false;
      Param.getInstance().personalPackage.setFocal(false);
    }
    if (DCanvas.getInstance().IsPointerDown(this.dealPeerBox.getShowX(), this.dealPeerBox.getShowY(), this.dealPeerBox.getShowW(), this.dealPeerBox.getShowH())) {
      if (this.dealState != 1) {
        this.dealState = 1;
        this.dealMyBox.setFocal(false);
        this.dealPeerBox.setFocal(true);
        MenuUI.getInstance().tabStyleInstance.TabFocuse = false;
        Param.getInstance().personalPackage.setFocal(false);
      }
    } else if (DCanvas.getInstance().IsPointerDown(this.dealTable.getCell(3, 1).getCellX(), this.dealTable.getCell(3, 1).getCellY(), this.dealTable.getCell(3, 1).getCellW(), this.dealTable.getCell(3, 1).getCellH())) {
      if (this.dealState != 2) {
        this.dealState = 2;
        this.dealMyBox.setFocal(false);
        this.dealPeerBox.setFocal(false);
        MenuUI.getInstance().tabStyleInstance.TabFocuse = false;
        Param.getInstance().personalPackage.setFocal(false);
      } else {
        this.leftEvent();
      }
    } else if (DCanvas.getInstance().IsPointerDown(this.dealBackTable.getCell(2, 1).getCellX(), this.dealBackTable.getCell(2, 1).getCellY(), this.dealBackTable.getCell(2, 1).getCellW(), this.dealBackTable.getCell(2, 1).getCellH())) {
      if (this.dealState != 3) {
        this.dealState = 3;
        this.dealMyBox.setFocal(false);
        this.dealPeerBox.setFocal(false);
        MenuUI.getInstance().tabStyleInstance.TabFocuse = true;
        Param.getInstance().personalPackage.setFocal(false);
      }
      MenuUI.getInstance().tabStyleInstance.getTabCurrentIndexByPointer();
      this.setDealPackageMessage();
    } else if (DCanvas.getInstance().IsPointerDown(Param.getInstance().personalPackage.getShowX(), Param.getInstance().personalPackage.getShowY(), Param.getInstance().personalPackage.getShowW(), Param.getInstance().personalPackage.getShowH()) && this.dealState != 4) {
      this.dealState = 4;
      this.dealMyBox.setFocal(false);
      this.dealPeerBox.setFocal(false);
      MenuUI.getInstance().tabStyleInstance.TabFocuse = false;
      Param.getInstance().personalPackage.setFocal(true);
    }
    this.dealPeerBox.getTouch();
    this.dealMyBox.getTouch();
    if (this.dealState == 4) {
      Param.getInstance().personalPackage.getTouch();
    }
  }

  public void setDealPackageMessage() {
    if (this.dealPackageTabIndex != MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()) {
      this.dealPackageTabIndex = MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex();
      switch (this.dealPackageTabIndex) {
      case 0:
        DCanvas.getInstance().setNetLoad(true);
        Param.getInstance().bytDealGoods = 0;
        NetSend.getInstance().sendDealBegPack(Param.getInstance().intDealID, Param.getInstance().bytDealGoods);
        break;
      case 1:
        DCanvas.getInstance().setNetLoad(true);
        Param.getInstance().bytDealGoods = 1;
        NetSend.getInstance().sendDealBegPack(Param.getInstance().intDealID, Param.getInstance().bytDealGoods);
        break;
      case 2:
        DCanvas.getInstance().setNetLoad(true);
        Param.getInstance().bytDealGoods = 2;
        NetSend.getInstance().sendDealBegPack(Param.getInstance().intDealID, Param.getInstance().bytDealGoods);
        break;
      case 3:
        DCanvas.getInstance().setNetLoad(true);
        Param.getInstance().bytDealGoods = 3;
        NetSend.getInstance().sendDealBegPack(Param.getInstance().intDealID, Param.getInstance().bytDealGoods);
      }
    }
  }

  public void addDealProp(Hashtable _hashtable, PackageObject _po, short _number) {
    PackageObject _dealpo = new PackageObject();
    _dealpo.strName = _po.strName;
    _dealpo.shtIcon = _po.shtIcon;
    GameUI.getInstance().addObjectImg(_dealpo.shtIcon, "prop");
    _dealpo.shtPOnum = _number;
    _dealpo.intColor = _po.intColor;
    _dealpo.strInfo = _po.strInfo;
    _dealpo.byteEquipType = _po.byteEquipType;
    _dealpo.shtLevel = _po.shtLevel;
    _dealpo.bytQuality = _po.bytQuality;
    _dealpo.shtStaminaMax = _po.shtStaminaMax;
    _dealpo.bytOperation = _po.bytOperation;
    _dealpo.bytIsBind = _po.bytIsBind;
    _dealpo.intPrice = _po.intPrice;
    _dealpo.shtStamina = _po.shtStamina;
    _dealpo.bytSeal = _po.bytSeal;
    _dealpo.byteEquipPart = _po.byteEquipPart;
    _dealpo.bytsAttribute = _po.bytsAttribute;
    _dealpo.shtsAttributeInfo = _po.shtsAttributeInfo;
    if (_po.byteEquipType >= 0) {
      _dealpo.bytsAggrandizement = _po.bytsAggrandizement;
    }
    _dealpo.intId = _po.intId;
    for (byte i = 0; i < 7; ++i) {
      if (!_hashtable.containsKey(new Integer(i))) {
        _dealpo.intPOindex = i;
        _hashtable.put(new Integer(i), _dealpo);
        break;
      }
    }
  }

  public void clearTwoDialog() {
    this.twodialog = null;
    this.setButton(0, 4, 2);
  }

  private void setWordMove() {
    this.bytWordMoveType = 1;
    this.intDialogTime = 3000;
    this.shtWordMoveUpY = 0;
    this.shtWordMoveDownY = 0;
    this.bytWordMoveStep = 2;
    this.shtWordMoveArea = (short)(Macro.shtRectHeight - 26);
  }

  private void drawWordMove_Y(Graphics g, short _h) {
    if (this.strContent != null) {
      short _tempy0 = (short)(Macro.FONTHEIGHT + 16);
      g.setClip(0, _tempy0, Macro.SCREEN_WIDTH, _h);
      GameUI.getInstance().drawWordMove(g, this.strContent, 12, _tempy0 + this.shtWordMoveUpY, (byte) 20);
      DCanvas.getInstance().clearScreen();
      if (!this.strDialog.equals("") && Param.getInstance().blnColorInfo) {
        short _tempy1 = (short)((Macro.FONTHEIGHT + 3) * 2 + Macro.shtRectHeight + 3 + 13);
        g.setClip(0, _tempy1, Macro.SCREEN_WIDTH, _h + 3);
        this.drawWordMove_Y_Color(g, _tempy1, _h);
        DCanvas.getInstance().clearScreen();
      }
    }
  }

  public void drawWordMove_Y_Color(Graphics g, short _y, short _h) {
    g.setClip(0, _y, Macro.SCREEN_WIDTH, _h + 2);
    for (byte i = 0; i < GameUI.getInstance().vsColorInfo.length; ++i) {
      int _x = 12;
      int _yy = _y + i * Macro.FONTHEIGHT + this.shtWordMoveDownY;
      for (byte j = 0; j < GameUI.getInstance().vsColorInfo[i].size(); ++j) {
        int _color = ((ChatContent) GameUI.getInstance().vsColorInfo[i].elementAt(j)).fontColor;
        String _name = ((ChatContent) GameUI.getInstance().vsColorInfo[i].elementAt(j)).character;
        g.setColor(_color);
        g.drawString(_name, _x, _yy, 20);
        _x += Macro.font.stringWidth(_name);
      }
    }
    DCanvas.getInstance().clearScreen();
  }

  private void logicWordMove(int _time) {
    if (this.bytWordMoveType == 1) {
      if (this.intDialogTime > 0) {
        this.intDialogTime -= _time;
      } else {
        this.bytWordMoveType = 2;
      }
    } else if (this.bytWordMoveType == 2) {
      if (this.strContent != null && this.strContent.length * Macro.FONTHEIGHT > this.shtWordMoveArea) {
        this.shtWordMoveUpY = (short)(this.shtWordMoveUpY - this.bytWordMoveStep);
        if (this.shtWordMoveUpY < -(this.strContent.length * Macro.FONTHEIGHT)) {
          this.shtWordMoveUpY = this.shtWordMoveArea;
        }
      }
      if (this.intDialogTime <= 0 && GameUI.getInstance().vsColorInfo != null && GameUI.getInstance().vsColorInfo.length * Macro.FONTHEIGHT > this.shtWordMoveArea) {
        this.shtWordMoveDownY = (short)(this.shtWordMoveDownY - this.bytWordMoveStep);
        if (this.shtWordMoveDownY < -(GameUI.getInstance().vsColorInfo.length * Macro.FONTHEIGHT)) {
          this.shtWordMoveDownY = this.shtWordMoveArea;
        }
      }
    }
  }

  public byte getMove() {
    return (byte)(this.bytDialogMove + this.bytDialogRoll);
  }

  public void logic(int _time) {
    if (this.blnIsThis) {
      if (FullInfo.getInstance() != null) {
        FullInfo.getInstance().logic(_time);
      } else if (SeeDetail.getInstance() != null) {
        SeeDetail.getInstance().logic(_time);
        if (SeeDetail.getInstance() == null) {
          this.setButton(1, 7, 2);
        }
      } else {
        if (Param.lngCountDownMaxTime > 0L && (this.bytDialogState == 6 || this.bytDialogState == 102)) {
          if (Param.lngCountDownLeftTime > 0L) {
            Param.lngCountDownLeftTime = System.currentTimeMillis() - Param.lngCountDownStartTime;
            Param.lngCountDownLeftTime = Math.max(0L, (Param.lngCountDownMaxTime - Param.lngCountDownLeftTime) / 1000L);
            String timeout = Param.lngCountDownLeftTime + "(giây)";
            this.setTwoRect(Param.strCountDownTxt + timeout);
          }
          if (Param.lngCountDownLeftTime == 0L) {
            if (this.bytDialogState == 6) {
              this.leftEvent();
            } else if (this.bytDialogState == 102) {
              this.RightEvent();
            }
            Param.lngCountDownStartTime = -1L;
            Param.lngCountDownLeftTime = -1L;
            Param.lngCountDownMaxTime = -1L;
          }
        }
        switch (this.bytRectState) {
        case - 3 : short _size = 0;
          if (Param.getInstance().vEquipDialog != null) {
            _size = (short) Param.getInstance().vEquipDialog.size();
            for (short i = 0; i < _size; ++i) {
              PackageObject _po = (PackageObject) Param.getInstance().vEquipDialog.elementAt(i);
              if (_po.intPrice <= 0) {
                this.delEquipDialog(i);
                break;
              }
              _po.intPrice -= _time;
            }
          }
          if (this.bytButtonType[2] == 2) {
            this.logicWordMove(_time);
          }
          if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
            if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().isKeyDown(262144)) {
              if (DCanvas.getInstance().IsKeyRelease(131072)) {
                this.RightEvent();
                DCanvas.getInstance().buttonRightFlash = 0;
              } else if (DCanvas.getInstance().isKeyDown(131072)) {
                DCanvas.getInstance().buttonRightFlash = 1;
              } else if (DCanvas.getInstance().isKeyDown(4096)) {
                if (this.bytDialogMove <= 0) {
                  this.bytDialogMove = 0; --this.bytDialogRoll;
                  if (this.bytDialogRoll < 0) {
                    this.bytDialogRoll = (byte)(this.bytDialogMaxH < _size ? _size - this.bytDialogMaxH: 0);
                    this.bytDialogMove = (byte)(this.bytDialogMaxH < _size ? this.bytDialogMaxH - 1 : _size - 1);
                  }
                } else {--this.bytDialogMove;
                }
                DCanvas.getInstance().bytSpoolrFlash = 1;
              } else if (DCanvas.getInstance().isKeyDown(8192)) {
                if (this.bytDialogMove < (this.bytDialogMaxH < _size ? this.bytDialogMaxH - 1 : _size - 1)) {++this.bytDialogMove;
                } else {
                  this.bytDialogMove = (byte)(this.bytDialogMaxH - 1); ++this.bytDialogRoll;
                  if (this.bytDialogRoll >= _size - this.bytDialogMaxH + 1) {
                    this.bytDialogMove = this.bytDialogRoll = 0;
                  }
                }
                DCanvas.getInstance().bytSpoolrFlash = 2;
              } else if (DCanvas.getInstance().IsKeyHold(4)) {
                if (this.bytButtonType[1] != 100 && this.bytDealUiType != 0) {
                  return;
                }
                this.intDialogTime = 0;
                byte _w0 = -1;
                byte _w1 = -1;
                if (this.strContent != null) {
                  _w0 = (byte) this.strContent.length;
                }
                if (this.strEquipContent != null) {
                  _w1 = (byte) this.strEquipContent.length;
                }
                short _y = _w0 > _w1 ? this.shtWordMoveUpY: this.shtWordMoveDownY;
                if (_y < 0) {
                  this.bytWordMoveStep = -4;
                } else if (_y >= 2) {
                  this.bytWordMoveStep = 2;
                } else {
                  this.bytWordMoveStep = 0;
                }
              } else if (DCanvas.getInstance().IsKeyHold(256)) {
                if (this.bytButtonType[1] != 100 && this.bytDealUiType != 0) {
                  return;
                }
                this.intDialogTime = 0;
                this.bytWordMoveStep = 4;
                this.bytFreamIndex = 20;
              } else {
                this.doMeKey();
                this.bytWordMoveStep = 2;
              }
            } else {
              DCanvas.getInstance().buttonLeftFlash = 1;
            }
          } else {
            this.leftEvent();
            DCanvas.getInstance().buttonLeftFlash = 0;
          }
          break;
        case 2:
          if (this.bytDialogState == 13 || this.bytDialogState == 12 || this.bytDialogState == 11 || this.bytDialogState == 18) {
            if (this.intDialogTime > 0) {
              this.intDialogTime -= _time;
            } else {
              if (this.bytDialogState == 13) {
                NetSend.getInstance().sendPlayerPk(Param.getInstance().intPkId, (byte) 3);
              } else if (this.bytDialogState == 12) {
                NetSend.getInstance().sendConsortiaInvite((byte) 0);
              } else if (this.bytDialogState == 11) {
                NetSend.getInstance().sendTeamInvite((byte) 0);
              } else if (this.bytDialogState == 18) {
                if (Param.getInstance().blnIsBaiShi) {
                  NetSend.getInstance().sendShiTu((byte) 6, Param.getInstance().intShiTuID);
                } else {
                  NetSend.getInstance().sendShiTu((byte) 5, Param.getInstance().intShiTuID);
                }
              }
              GameControl.getInstance().delUIbase(7);
            }
          }
          if (DCanvas.getInstance().IsKeyRelease(131072)) {
            this.RightEvent();
            DCanvas.getInstance().buttonRightFlash = 0;
          } else if (DCanvas.getInstance().isKeyDown(131072)) {
            DCanvas.getInstance().buttonRightFlash = 1;
          } else if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
            if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
              this.doMeKey();
            } else {
              DCanvas.getInstance().buttonLeftFlash = 1;
            }
          } else {
            this.leftEvent();
            DCanvas.getInstance().buttonLeftFlash = 0;
          }
          if (this.bytDialogState == 3) {
            if (DCanvas.getInstance().isKeyDown(4096)) {
              this.setBuffInfo(GameUI.getInstance().moveBuffIndex((byte) 1));
            } else if (DCanvas.getInstance().isKeyDown(16384)) {
              this.setBuffInfo(GameUI.getInstance().moveBuffIndex((byte) 3));
            } else if (DCanvas.getInstance().isKeyDown(32768)) {
              this.setBuffInfo(GameUI.getInstance().moveBuffIndex((byte) 4));
            } else if (DCanvas.getInstance().isKeyDown(8192)) {
              this.setBuffInfo(GameUI.getInstance().moveBuffIndex((byte) 2));
            }
          } else if (this.bytDialogState == 10) {++this.bytFreamIndex;
            if (this.bytFreamIndex >= 8) {
              this.bytFreamIndex = 0;
            }
          }
          break;
        case 3:
          if (DCanvas.getInstance().IsKeyRelease(131072)) {
            this.RightEvent();
            DCanvas.getInstance().buttonRightFlash = 0;
          } else if (DCanvas.getInstance().isKeyDown(131072)) {
            DCanvas.getInstance().buttonRightFlash = 1;
          } else if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
            if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
              if (DCanvas.getInstance().isKeyDown(8192)) {
                if (this.twodialog != null) {
                  this.twodialog.setUpDown((byte) 2);
                }
              } else if (DCanvas.getInstance().isKeyDown(4096) && this.twodialog != null) {
                this.twodialog.setUpDown((byte) 1);
              }
            } else {
              DCanvas.getInstance().buttonLeftFlash = 1;
            }
          } else {
            this.leftEvent();
            DCanvas.getInstance().buttonLeftFlash = 0;
          }
          break;
        case 9:
          if (this.twodialog != null) {
            this.twodialog.logicTwoRect();
          } else if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
            if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().isKeyDown(262144)) {
              if (DCanvas.getInstance().IsKeyRelease(131072)) {
                this.RightEvent();
                DCanvas.getInstance().buttonRightFlash = 0;
              } else if (DCanvas.getInstance().isKeyDown(131072)) {
                DCanvas.getInstance().buttonRightFlash = 1;
              } else if (DCanvas.getInstance().isKeyDown(8192)) {
                this.updateDeal((byte) 2);
              } else if (DCanvas.getInstance().isKeyDown(4096)) {
                this.updateDeal((byte) 1);
              } else if (DCanvas.getInstance().isKeyDown(16384)) {
                this.updateDeal((byte) 3);
              } else if (DCanvas.getInstance().isKeyDown(32768)) {
                this.updateDeal((byte) 4);
              } else {
                DCanvas.getInstance().isKeyDown(32);
              }
            } else {
              DCanvas.getInstance().buttonLeftFlash = 1;
            }
          } else {
            this.updateDeal((byte) 5);
            DCanvas.getInstance().buttonLeftFlash = 0;
          }
        }
      }
      if (DCanvas.getInstance().blnIsTouch && DCanvas.getInstance().blnPointerPressed) {
        if (this.bytRectState == 3) {
          if (DCanvas.getInstance().PointerDwonSoftKey_Left1()) {
            this.leftEvent();
          } else if (DCanvas.getInstance().PointerDwonSoftKey_Right1()) {
            this.RightEvent();
          }
          switch (this.bytDialogState) {
          case - 53 : if (this.twodialog != null) {
              this.twodialog.pointerOption();
            }
          }
        }
        if (this.bytRectState == 2) {
          if (this.bytDialogState != 10) {
            if (DCanvas.getInstance().PointerDwonSoftKey_Left1()) {
              this.leftEvent();
            } else if (DCanvas.getInstance().PointerDwonSoftKey_Right1()) {
              this.RightEvent();
            }
          }
        } else if (DCanvas.getInstance().PointerDwonSoftKey_Left()) {
          this.leftEvent();
        } else if (DCanvas.getInstance().PointerDwonSoftKey_Right()) {
          this.RightEvent();
        } else {
          this.pointerLogic();
        }
      }
    }
  }

  private void keyNum5() {}

  public void setDialogBuff(int _id) {
    this.setBuffInfo(_id);
    this.setButton(0, 100, 2);
    this.bytRectState = 2;
    this.bytDialogState = 3;
  }

  public void delDialogBuff(int _id) {
    if (this.bytRectState == 2 && this.bytDialogState == 3 && (GameUI.getInstance().bytBuffIndex < 20 && _id == ORPMe.ME.intUserId || GameUI.getInstance().bytBuffIndex >= 20 && (Param.getInstance().oSelectRole == null || Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intUserId == _id))) {
      this.RightEvent();
    }
  }

  public void checkDialogBuffInfo(int _id, String _tit, int l) {
    if (this.bytRectState == 2 && this.bytDialogState == 3) {
      if (_id == ORPMe.ME.intUserId && GameUI.getInstance().bytBuffIndex < 20) {
        if (this.Titlestr.indexOf(_tit) != -1) {
          this.RightEvent();
        } else if (l / 10 == GameUI.getInstance().bytBuffIndex / 10 && GameUI.getInstance().bytBuffIndex > l) {--GameUI.getInstance().bytBuffIndex;
        }
      } else if (GameUI.getInstance().bytBuffIndex >= 20 && Param.getInstance().oSelectRole != null && Param.getInstance().oSelectRole.intUserId == _id) {
        if (this.Titlestr.indexOf(_tit) != -1) {
          this.RightEvent();
        } else if (l / 10 == (GameUI.getInstance().bytBuffIndex - 20) / 10 && GameUI.getInstance().bytBuffIndex - 20 > l) {--GameUI.getInstance().bytBuffIndex;
        }
      }
    }
  }

  private void setBuffInfo(int _type) {
    if (_type != -1) {
      String _title = "";
      byte _num = (byte)(_type % 10);
      if (_type / 10 == 0) {
        _title = ORPMe.ME.strsBuff[_num][0];
        if (ORPMe.ME.intsBuff[_num][5] > 1) {
          _title = _title + "(" + ORPMe.ME.intsBuff[_num][5] + ")";
        }
        this.strDialog = ORPMe.ME.strsBuff[_num][1];
      } else if (_type / 10 == 1) {
        _title = ORPMe.ME.strsDeBuff[_num][0];
        if (ORPMe.ME.intsDeBuff[_num][5] > 1) {
          _title = _title + "(" + ORPMe.ME.intsDeBuff[_num][5] + ")";
        }
        this.strDialog = ORPMe.ME.strsDeBuff[_num][1];
      } else if (_type / 10 == 2) {
        _title = Param.getInstance().oSelectRole.strsBuff[_num][0];
        if (Param.getInstance().oSelectRole.intsBuff[_num][5] > 1) {
          _title = _title + "(" + Param.getInstance().oSelectRole.intsBuff[_num][5] + ")";
        }
        this.strDialog = Param.getInstance().oSelectRole.strsBuff[_num][1];
      } else if (_type / 10 == 3) {
        _title = Param.getInstance().oSelectRole.strsDeBuff[_num][0];
        if (Param.getInstance().oSelectRole.intsDeBuff[_num][5] > 1) {
          _title = _title + "(" + Param.getInstance().oSelectRole.intsDeBuff[_num][5] + ")";
        }
        this.strDialog = Param.getInstance().oSelectRole.strsDeBuff[_num][1];
      }
      this.Titlestr = _title;
      this.bytDialogMaxH = 10;
      this.setTwoRect(this.Titlestr + "\n" + this.strDialog);
    }
  }

  private void initCountDown(byte _type) {
    if (_type != 6 && _type != 102) {
      Param.lngCountDownStartTime = -1L;
      Param.lngCountDownMaxTime = -1L;
      Param.lngCountDownLeftTime = -1L;
      Param.strCountDownTxt = "";
    }
  }

  public void setDialog(byte _type, String _titleName, Vector _tempV, byte _rectSate) {
    this.twodialog = null;
    this.bytRectState = _rectSate;
    this.bytDialogState = _type;
    switch (_type) {
    case - 53 : this.setChooseRect(_type, _tempV, _titleName);
      this.setButton(1, 7, 2);
    default:
    }
  }

  public void setDialog(byte _type, String _str, byte _rectState) {
    this.setDialog(_type, (byte) - 1, _str, _rectState);
  }

  public void setDialog(byte _type, byte _subtype, String _str, byte _rectState) {
    this.initCountDown(_type);
    this.twodialog = null;
    switch (_type) {
    case - 91 : case - 50 : case - 48 : case - 36 : case - 33 : case - 32 : case - 31 : case - 10 : case 14:
    case 16:
    case 17:
    case 19:
    case 26:
    case 34:
    case 35:
    case 66:
    case 101:
    case 102:
    case 103:
    case 104:
      Param.strCountDownTxt = _str;
      this.setTwoRect(_str);
      this.setButton(0, 0, 2);
      break;
    case - 47 : this.setTwoRect(_str);
      this.setButton(0, 0, 2);
      break;
    case - 21 : this.setTwoRect(_str);
      this.setButton(0, 0, 2);
      break;
    case - 20 : this.setTwoRect(_str);
      this.setButton(0, 30, 29);
      break;
    case - 62 : this.setTwoRect(_str);      // hoi di pho ban mot minh
      this.setButton(0, 0, 2);
      break;
    case - 64 : this.setTwoRect(_str);      // xin vao bang hoi
      this.setButton(0, 0, 2);
      break;
    case - 65 : this.setTwoRect(_str);      // thong tin bang hoi / bang chien
      this.setButton(0, 100, 2);
      break;
    case - 66 : this.setTwoRect(_str);      // xac nhan khieu chien boss mot minh
      this.setButton(0, 0, 2);
      break;
    case - 9 : case - 8 : this.setTwoRect(_str);
      this.setButton(0, 0, 1);
      break;
    case 3:
    case 5:
      this.setTwoRect(_str);
      this.setButton(0, 100, 2);
      break;
    case 4:
      this.setTwoRect(_str);
      this.setButton(0, 100, 2);
      break;
    case 6:
      if (GameUI.getInstance().strReliveName == null) {
        Param.lngCountDownStartTime = Param.lngDeadCountDownStartTime;
        Param.lngCountDownMaxTime = 120000L;
        Param.lngCountDownLeftTime = Param.lngCountDownMaxTime;
        GameUI.getInstance().getClass();
        Param.strCountDownTxt = GameUI.STRING_CUE_DEAD;
      }
      this.setTwoRect(_str);
      if (GameUI.getInstance().strReliveName == null) {
        this.setButton(0, 11, 25);
      } else {
        this.setButton(0, 11, 12);
      }
      break;
    case 7:
      this.setTwoRect(_str);
      this.setButton(0, 0, 100);
      break;
    case 8:
      this.setTwoRect(_str);
      this.setButton(0, 4, 2);
      break;
    case 9:
      this.strDialog = _str;
      this.bytDialogMove = 0;
      this.bytDialogRoll = 1;
      Param.getInstance().intDealMyGold = -1;
      this.initDeal();
      break;
    case 10:
      this.setTwoRect(_str);
      this.setButton(0, 100, 100);
      break;
    case 11:
    case 12:
    case 13:
    case 18:
      this.intDialogTime = 15000;
    case 1:
      this.setTwoRect(_str);
      this.setButton(0, 0, 2);
      break;
    case 15:
      this.setTwoRect(_str);
      this.setButton(0, 0, 21);
      break;
    case 22:
      this.setTwoRect(_str);
      this.setButton(0, 27, 31);
      break;
    case 61:
      this.setTwoRect(_str);
      this.setButton(0, 0, 2);
      break;
    case 100:
      this.setTwoRect(_str);
      this.setButton(0, 0, 2);
      break;
    case 109:
    case 112:
    case 113:
    case 114:
    case 121:
      this.setTwoRect(_str);
      this.setButton(0, 0, 2);
      break;
    case 110:
      this.setTwoRect(_str);
      this.setButton(0, 0, 100);
      break;
    case 120:
      this.setTwoRect(_str);
      this.setButton(0, 0, 2);
      break;
    case 122:
    case 123:
    case 124:
    case 125:
    case 126:
    case 127:
      this.setTwoRect(_str);
      this.setButton(0, 0, 2);
    }
    this.bytDialogState = _type;
    this.bytDialogSubState = _subtype;
    this.bytRectState = _rectState;
  }

  private void RightEvent() {
    if (this.bytButtonType[2] != 100) {
      boolean isCloseDialog;
      isCloseDialog = true;
      label78: switch (this.bytDialogState) {
      case - 53 : if (Param.getInstance().Notic_state) {
          ORPMe.ME.doRightKey();
        }
        if (!Param.getInstance().Notic_state) {
          NetSend.getInstance().sendOffLine();
        }
        Param.getInstance().Notic_state = false;
        Param.getInstance().Notice = null;
        break;
      case - 21 : DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendDealAsk(Param.getInstance().roleID, Param.getInstance().playID, (byte) 0);
        break;
      case - 20 : NetSend.getInstance().sendCopyModelState(Macro.MAP_NUMBER, Macro.MAP_X, Macro.MAP_Y, (byte) 2);
        break;
      case - 10 : DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPartnerAnswer(Param.getInstance().PARTNER_COPYID, Param.getInstance().PARTNER_WEDDINGID, (byte) 0);
        break;
      case - 9 : DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendIfBuyDivorce((byte) 2, (byte) 0);
        break;
      case - 8 : NetSend.getInstance().sendMarry(Param.getInstance().userID, Param.getInstance().askID, Param.getInstance().answer, (byte) 0);
      case 1:
      case 5:
      default:
        break;
      case 3:
        GameUI.getInstance().bytBuffIndex = -1;
        GameUI.getInstance().bytDrawType = 0;
        break;
      case 4:
        GameUI.getInstance().cleanSmallMap();
        GameUI.getInstance().bytDrawType = 0;
        break;
      case 6:
        this.setDialog((byte) 10, LOAD_RESOURCE, (byte) 2);
        DCanvas.getInstance().setNetLoad(true);
        if (GameUI.getInstance().strReliveName == null) {
          NetSend.getInstance().sendItemRelive();
        } else {
          NetSend.getInstance().sendSkillRelive(GameUI.getInstance().bytReliveX, GameUI.getInstance().bytReliveY, GameUI.getInstance().intReliveHp, GameUI.getInstance().intReliveMp);
        }
        break;
      case 8:
        if (this.bytButtonType[2] == 7) {
          this.setWordMove();
          this.Titlestr = ((PackageObject) Param.getInstance().vEquipDialog.elementAt(this.getMove())).strName;
          this.intTitleColor = ((PackageObject) Param.getInstance().vEquipDialog.elementAt(this.getMove())).intColor;
          this.strContent = StringManager.wenZi(((PackageObject) Param.getInstance().vEquipDialog.elementAt(this.getMove())).strInfo, StringManager.getNewLineW());
          PackageObject _po0 = null;
          if (((PackageObject) Param.getInstance().vEquipDialog.elementAt(this.getMove())).byteEquipType > -1) {
            _po0 = (PackageObject) Param.getInstance().vEquipDialog.elementAt(this.getMove());
          }
          if (_po0 != null) {
            String _infor = _po0.strInfo;
            if (_infor.equals("")) {
              Param.getInstance().GoodsSee = true;
              GameUI.getInstance().getEquioAttribute(_po0);
              Param.getInstance().GoodsSee = false;
              GameControl.getInstance().CreateState((byte) 3);
              new FullInfo(_po0.strName, _po0.intColor, (byte) 8);
              FullInfo.getInstance().setFullRectMenu_Vector();
              FullInfo.getInstance().setButton(1, 100, 2);
            } else {
              GameControl.getInstance().CreateState((byte) 3);
              new FullInfo(_po0.strName, _po0.intColor, this.bytDialogState);
              FullInfo.getInstance().setFullRectMenu(_infor);
              FullInfo.getInstance().setButton(1, 100, 2);
            }
          } else {
            this.intMyPropColor = 0;
            this.strDialog = "";
            this.strEquipContent = null;
          }
          this.setButton(1, 100, 2);
        } else if (this.bytButtonType[2] == 2) {
          this.setButton(0, 4, 7);
        }
        break;
      case 9:
        if (this.twodialog != null) {
          this.twodialog = null;
          this.setButton(1, 4, 2);
        } else {
          Param.getInstance().intsDealRgbColor = null;
          Param.getInstance().hImgObject = null;
          NetSend.getInstance().sendDeal((byte) 6, Param.getInstance().intDealID);
          DCanvas.getInstance().addInformation("Giao Dịch Hủy Bỏ");
          GameControl.getInstance().delUIbase(7);
        }
        break;
      case 11:
        NetSend.getInstance().sendTeamInvite((byte) 0);
        break;
      case 12:
        NetSend.getInstance().sendConsortiaInvite((byte) 0);
        break;
      case 13:
        NetSend.getInstance().sendPlayerPk(Param.getInstance().intPkId, (byte) 3);
        break;
      case 15:
        CMidlet.getInstance().exitGame();
        break;
      case 18:
        if (Param.getInstance().blnIsBaiShi) {
          NetSend.getInstance().sendShiTu((byte) 6, Param.getInstance().intShiTuID);
        } else {
          NetSend.getInstance().sendShiTu((byte) 5, Param.getInstance().intShiTuID);
        }
        break;
      case 22:
        Param.getInstance().EnterGame = true;
        DCanvas.getInstance().setCanvasState(false);
        FormDes.getInstance().setLandState("Khóa An Toàn", (byte) 2);
        break;
      case 26:
        NetSend.getInstance().sendExitGame();
        NetManager.getInstance().blnExitGame = true;
        NetParse.getInstance().stopParse();
        DCanvas.getInstance().clearKey();
        CMidlet.getInstance().exitGame();
        break;
      case 102:
        switch (this.bytDialogSubState) {
        case 0:
          GameControl.getInstance().delUIbase(7);
          GameUI.getInstance().setDialog((byte) 6);
          isCloseDialog = false;
        case 1:
        case 6:
        case 7:
        default:
          break label78;
        case 2:
          NetSend.getInstance().sendCancelAcceptFeeMessage();
          break label78;
        case 3:
        case 4:
          NetSend.getInstance().sendCancelAcceptFeeMessage_Double_Check();
          break label78;
        case 5:
          GameControl.getInstance().delUIbase(9);
          GameControl.getInstance().delUIbase(3);
          NetParse.getInstance().clearTwoRect();
          GameControl.getInstance().CreateState((byte) 4);
          SystemMenuUI.getInstance().setState((byte) - 18);
          GameControl.getInstance().delUIbase(7);
          Param.getInstance().MALL_FOR_NAME = null;
          break label78;
        case 8:
          NetSend.getInstance().sendHokAnswer((byte) 0);
          break label78;
        }
      case 114:
        MenuUI.getInstance().setButton(1, 4, 2);
        Param.getInstance().intMallNum = 1;
      }
      if (isCloseDialog) {
        GameControl.getInstance().delUIbase(7);
      }
    }
  }

  public void leftEvent() {
    if (this.bytButtonType[1] != 100) {
      TeamObject _to;
      int _downid;
      int teamId;
      byte sendCount;
      int _index;
      switch (this.bytDialogState) {
      case - 53 : if (Param.getInstance().Notice != null & this.twodialog != null) {
          _index = this.twodialog.shtOneMenuMove + this.twodialog.shtOneMenuRoll;
          Param.getInstance().shtOneMenuMove = this.twodialog.shtOneMenuMove;
          Param.getInstance().shtOneMenuRoll = this.twodialog.shtOneMenuRoll;
          ChatContent _member = (ChatContent) Param.getInstance().Notice.elementAt(_index);
          int id = _member.imageID;
          GameControl.getInstance().CreateState((byte) 3);
          new FullInfo("Hướng Dẫn Sự Kiện", 0, this.bytDialogState);
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendNoticeContent(id);
        }
        GameControl.getInstance().delUIbase(7);
        break;
      case - 50 : NetSend.getInstance().sendDddPartner((byte) 2, Param.getInstance().partner.strNickName);
        GameControl.getInstance().delUIbase(7);
        break;
      case - 48 : _to = (TeamObject) MenuUI.getInstance().vTempVessel.elementAt(MenuUI.getInstance().getMasterPlayerMove((byte) MenuUI.getInstance().intRelation));
        if (_to.bytRelation == 1) {
          NetSend.getInstance().sendShiTu_Option((byte) 2, -1);
        } else if (_to.bytRelation == 2) {
          NetSend.getInstance().sendShiTu_Option((byte) 3, _to.intId);
        }
        GameControl.getInstance().delUIbase(7);
        break;
      case - 47 : NetSend var33 = NetSend.getInstance();
        MenuUI.getInstance().getClass();
        var33.sendNpcMoveOption((short) 3, (short) 0, 0);
        Param.getInstance().vCommonList.removeElementAt(MenuUI.getInstance().getOneMove());
        MenuUI.getInstance().shtOneMenuMove = 0;
        NetSend.getInstance().sendNpcOneOption(Param.getInstance().oSelectNpc.intUserId, (byte) 1, 800000);
        GameControl.getInstance().delUIbase(7);
        break;
      case - 36 : _index = ((MailObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).intId;
        NetSend.getInstance().sendMailRenovate((byte) 2, _index);
        Param.getInstance().vCommonList.removeElementAt(MenuUI.getInstance().getOneMove());
        if (Param.getInstance().vCommonList.isEmpty()) {
          Param.getInstance().vCommonList = null;
        }
        MenuUI.getInstance().setMailList(MenuUI.getInstance().getOneMove());
        GameControl.getInstance().delUIbase(7);
        break;
      case - 33 : case - 32 : case - 31 : byte _move00 = (byte)((Param.getInstance().shtNoncePage - 1) * 20 + MenuUI.getInstance().getOneMove());
        String _name = ((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).strName;
        byte _type;
        if (this.bytDialogState == -31) {
          _type = 1;
        } else if (this.bytDialogState == -32) {
          _type = 2;
        } else {
          _type = 3;
        }
        NetSend.getInstance().sendHailFellow((byte) 3, _type, ((TeamObject) Param.getInstance().vCommonList.elementAt(_move00)).strName);
        Param.getInstance().vCommonList.removeElementAt(_move00);
        if (MenuUI.getInstance().ifVectorNull()) {
          short _temp = (short)(Param.getInstance().vCommonList.size() - (Param.getInstance().shtNoncePage - 1) * 20);
          if (_temp > 20) {
            MenuUI.getInstance().shtMenuMoveLength = 20;
          } else if (_temp > 0) {
            MenuUI.getInstance().shtMenuMoveLength = _temp;
            MenuUI.getInstance().setChoiceMove(_temp, MenuUI.getInstance().getOneMove(), MenuUI.getInstance().bytWordMaxH);
          } else {
            MenuUI.getInstance().clearMove();
            if (Param.getInstance().shtAllPage > 1) {--Param.getInstance().shtAllPage;
            }
            if (Param.getInstance().shtNoncePage > 1) {--Param.getInstance().shtNoncePage;
            }
            MenuUI.getInstance().shtMenuMoveLength = 20;
          }
        }
        StringBuffer _sb = new StringBuffer();
        _sb.append("Đã xóa " + _name);
        MenuUI.getInstance().setButton(1, 4, 2);
        GameControl.getInstance().delUIbase(7);
        DCanvas.getInstance().addInformation(_sb.toString());
        break;
      case - 21 : DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendDealAsk(Param.getInstance().roleID, Param.getInstance().playID, (byte) 1);
        GameControl.getInstance().delUIbase(7);
        break;
      case - 20 : NetSend.getInstance().sendCopyModelState(Macro.MAP_NUMBER, Macro.MAP_X, Macro.MAP_Y, (byte) 1);
        GameControl.getInstance().delUIbase(7);
        break;
      case - 62 : this.setDialog((byte) - 20, "Chọn chế độ phó bản", (byte) 2);   // dong y di mot minh -> chon che do
        break;
      case - 64 : GuildHub.confirmJoin();
        GameControl.getInstance().delUIbase(7);
        break;
      case - 66 : EventHub.confirm();
        GameControl.getInstance().delUIbase(7);
        break;
      case - 10 : DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendPartnerAnswer(Param.getInstance().PARTNER_COPYID, Param.getInstance().PARTNER_WEDDINGID, (byte) 1);
        GameControl.getInstance().delUIbase(7);
        break;
      case - 9 : NetSend.getInstance().sendIfBuyDivorce((byte) 2, (byte) 1);
        GameControl.getInstance().delUIbase(7);
        break;
      case - 8 : NetSend.getInstance().sendMarry(Param.getInstance().userID, Param.getInstance().askID, Param.getInstance().answer, (byte) 1);
        GameControl.getInstance().delUIbase(7);
        break;
      case 1:
        this.setDialog((byte) 10, IDefines.LOAD_RESOURCE_WORD, (byte) 2);
        DCanvas.getInstance().setNetLoad(true);
        ORPMe.ME.sendMoveTask();
        ORPMe.ME.pushTaskFirst((byte) 3, (byte) 1);
        break;
      case 3:
        GameUI.getInstance().bytBuffIndex = -1;
        GameControl.getInstance().delUIbase(7);
        break;
      case 6:
        this.setDialog((byte) 10, IDefines.LOAD_RESOURCE_WORD, (byte) 2);
        DCanvas.getInstance().setNetLoad(true);
        GameUI.getInstance().strReliveName = null;
        NetParse.getInstance().setInitLoadingPre();
        NetSend.getInstance().sendCityRelive();
        NetParse.getInstance().setInitLoading();
        break;
      case 7:
        GameControl.getInstance().setReLoadMainMenu();
        break;
      case 8:
        if (this.bytButtonType[1] == 4) {
          GameUI.getInstance().setTwoMenu(this.bytRectState, this.STRING_OPTION_ALLOT, (byte) 8);
        }
        break;
      case 9:
        this.updateDeal((byte) 5);
        break;
      case 11:
        NetSend.getInstance().sendTeamInvite((byte) 1);
        GameControl.getInstance().delUIbase(7);
        break;
      case 12:
        NetSend.getInstance().sendConsortiaInvite((byte) 1);
        GameControl.getInstance().delUIbase(7);
        break;
      case 13:
        NetSend.getInstance().sendPlayerPk(Param.getInstance().intPkId, (byte) 2);
        GameControl.getInstance().delUIbase(7);
        break;
      case 14:
        this.setDialog((byte) 15, "Truy cập trang chủ?", (byte) 2);
        break;
      case 15:
        Rms.saveSet((byte) - 1, (byte) - 1, (byte) - 1, (byte) - 1, (byte) - 1, (byte) - 1, (byte) - 1);
        NetSend.getInstance().sendExitGame();
        NetManager.getInstance().blnExitGame = true;
        NetParse.getInstance().stopParse();
        DCanvas.getInstance().clearKey();
        Wap.wapView(CMidlet.getInstance(), Macro.ENTER_WAP);
        CMidlet.getInstance().exitGame();
        break;
      case 16:
        NetSend.getInstance().sendCoordinate();
        GameControl.getInstance().delUIbase(7);
        break;
      case 17:
        ORPMe.ME.delStall();
        NetSend.getInstance().sendShopHandle((byte) 6);
        GameControl.getInstance().delUIbase(7);
        GameUI.getInstance().setButton();
        break;
      case 18:
        if (Param.getInstance().blnIsBaiShi) {
          NetSend.getInstance().sendShiTu((byte) 4, Param.getInstance().intShiTuID);
        } else {
          NetSend.getInstance().sendShiTu((byte) 3, Param.getInstance().intShiTuID);
        }
        GameControl.getInstance().delUIbase(7);
        break;
      case 19:
        DCanvas.getInstance().setNetLoad(true);
        MenuUI.getInstance().isDrawSkillinfo = false;
        if (MenuUI.getInstance().bytTitleMove == 0) {
          NetSend.getInstance().sendSkillUp(1, ((SkillObject) Param.getInstance().vSkillOccupationBefore.elementAt(MenuUI.getInstance().getOneMove())).intId);
        } else {
          NetSend.getInstance().sendSkillUp(1, ((SkillObject) Param.getInstance().vSkillOccupationLater.elementAt(MenuUI.getInstance().getOneMove())).intId);
        }
        GameControl.getInstance().delUIbase(7);
        break;
      case 22:
        if (DCanvas.getInstance().getCanvasState()) {
          DCanvas.getInstance().setNetLoad(true);
          if (Rms.strRmsName != null) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendLand(Rms.strRmsName, Rms.strRmsPassword, (byte) 2);
            NetSend.getInstance().sendRequestRes(IResConfig.RES_CONFIG.length);
          }
          GameControl.getInstance().delUIbase(7);
        } else {
          DCanvas.getInstance().setCanvasState(true);
        }
        break;
      case 26:
        NetSend.getInstance().sendExitGame();
        NetManager.getInstance().blnExitGame = true;
        NetParse.getInstance().stopParse();
        DCanvas.getInstance().clearKey();
        CMidlet.getInstance().exitGame();
        break;
      case 34:
        TeamObject _playNum = (TeamObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove());
        switch (Param.getInstance().bytConsortiaType) {
        case 0:
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendConsortia((byte) 5, (byte) 2, 1);
          break;
        case 1:
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendConsortia((byte) 4, (byte) 2, _playNum.intId);
          break;
        case 2:
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendConsortia((byte) 4, (byte) 1, _playNum.intId);
          break;
        case 3:
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendConsortia((byte) 3, (byte) 2, _playNum.intId);
          break;
        case 4:
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendConsortia((byte) 7, (byte) 0, 0);
        }
        GameControl.getInstance().delUIbase(7);
        break;
      case 35:
        _to = (TeamObject) Param.getInstance().vTeam.elementAt(MenuUI.getInstance().getTeamPlayerMove(MenuUI.getInstance().bytChatTeam));
        byte getPlayerTeamID;
        if (MenuUI.getInstance().bytChatTeam == 0) {
          getPlayerTeamID = 2;
        } else {
          getPlayerTeamID = 1;
        }
        if (_to.bytTeamId == getPlayerTeamID) {
          DCanvas.getInstance().addInformation("Đã trong Đội");
        } else if ((getPlayerTeamID != 2 || Param.bytChatSubTeamNumCount[1] < 5) && (getPlayerTeamID != 1 || Param.bytChatSubTeamNumCount[0] < 5)) {
          DCanvas.getInstance().setNetLoad(true);
          teamId = ((TeamObject) Param.getInstance().vTeam.elementAt(MenuUI.getInstance().getTeamPlayerMove(MenuUI.getInstance().bytChatTeam))).intId;
          NetSend.getInstance().sendTeam_Transfer(teamId, getPlayerTeamID);
          String _playername = ((TeamObject) Param.getInstance().vTeam.elementAt(MenuUI.getInstance().getTeamPlayerMove(MenuUI.getInstance().bytChatTeam))).strName;
          GameControl.getInstance().delUIbase(7);
          DCanvas.getInstance().addInformation("Đã chuyển vị trí của " + _playername);
        } else {
          DCanvas.getInstance().addInformation("Đội ngũ đã đủ");
        }
        break;
      case 61:
        GameControl.getInstance().delUIbase(7);
        if (MenuUI.getInstance().bytTitleMove == 0) {
          NetSend.getInstance().sendSkillUp(0, ((SkillObject) Param.getInstance().vSkillOccupationBefore.elementAt(MenuUI.getInstance().getOneMove())).intId);
        } else if (MenuUI.getInstance().bytTitleMove == 1) {
          NetSend.getInstance().sendSkillUp(0, ((SkillObject) Param.getInstance().vSkillOccupationLater.elementAt(MenuUI.getInstance().getOneMove())).intId);
        }
        break;
      case 66:
        GameControl.getInstance().delUIbase(7);
        DCanvas.getInstance().setNetLoad(true);
        _index = (byte) Param.getInstance().vMenuMemory.size();
        teamId = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(0)).intsOptionId[MenuUI.getInstance().getOneMove()];
        byte _step = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(_index - 1)).bytStep;
        NetSend.getInstance().sendNpcIsOption(Param.getInstance().oSelectNpc.intUserId, _step, teamId, (byte) 1);
        break;
      case 100:
        LandUI.getInstance().DeleteRole();
        GameControl.getInstance().delUIbase(7);
        break;
      case 101:
        byte weapID = (byte) Param.getInstance().InlayIndex;
        int jewelID = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
        int chooseHole = MenuUI.getInstance().inlayHole.getCellBoxIndex();
        Param.getInstance().RightDate = true;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendStrengthen(weapID, (byte) 1, jewelID, (byte) chooseHole);
        GameControl.getInstance().delUIbase(7);
        MenuUI.getInstance().setState((byte) 11, "Khảm đá");
        break;
      case 102:
        switch (this.bytDialogSubState) {
        case 0:
          GameControl.getInstance().delUIbase(7);
          GameUI.getInstance().switchToShopMenu((byte) 7, (byte) 6, (byte) 0, (byte) 0, (byte) 0);
          return;
        case 1:
          if (GameUI.getInstance().bytDrawType == 1) {
            GameControl.getInstance().delUIbase(7);
            GameUI.getInstance().switchToShopMenu((byte) 2, (byte) 0, (byte) 0, (byte) 0, (byte) 0);
          } else {
            GameControl.getInstance().delUIbase(7);
            GameUI.getInstance().switchToShopMenu((byte) 4, (byte) 0, (byte) 0, (byte) 0, (byte) 0);
          }
          return;
        case 2:
          NetSend.getInstance().sendMobileLogin();
          NetSend.getInstance().sendAcceptFeeMessage();
          GameControl.getInstance().delUIbase(7);
          return;
        case 3:
          Param.Fee_Dialog_Accept = true;
          if (Param.Fee_Dialog_Accept && Param.Fee_Type_Received) {
            NetSend.getInstance().sendAcceptFeeMessage_Double_Check();
            Param.Fee_Dialog_Accept = false;
            Param.Fee_Type_Received = false;
          }
          GameControl.getInstance().delUIbase(7);
          return;
        case 4:
          if (Param.Task_Fee_Type == 1) {
            sendCount = Param.Fee_SMS_Count;
            NetManager.getInstance().sendMessage(Param.Task_Fee_Phone_Num, Param.Task_Fee_Msg_TXT_1, Param.Task_Fee_Msg_TXT_2, sendCount);
            NetSend.getInstance().sendAcceptFeeMessage_Double_Check();
            GameControl.getInstance().delUIbase(7);
          } else if (Param.Task_Fee_Type == 2) {
            NetSend.getInstance().sendAcceptFeeMessage_Double_Check();
            GameControl.getInstance().delUIbase(7);
            return;
          }
          return;
        case 5:
          GameControl.getInstance().delUIbase(9);
          GameControl.getInstance().delUIbase(3);
          NetParse.getInstance().clearTwoRect();
          GameControl.getInstance().CreateState((byte) 4);
          SystemMenuUI.getInstance().setState((byte) - 18);
          GameControl.getInstance().delUIbase(7);
          Param.getInstance().MALL_FOR_NAME = null;
          return;
        case 6:
          DCanvas.getInstance().setNetLoad(true);
          NetParse.getInstance().setInitLoadingPre();
          NetSend.getInstance().sendAreaMapInfo((byte) 8, GameUI.getInstance().shtMoveMapID, Map.getInstance().bytCurAreaMapClanType, Map.getInstance().intMapTransferNpcId);
          NetParse.getInstance().setInitLoading();
          return;
        case 7:
          DCanvas.getInstance().setNetLoad(true);
          NetParse.getInstance().setInitLoadingPre();
          NetSend.getInstance().sendAreaMapInfo((byte) 6, GameUI.getInstance().shtMoveMapID, Map.getInstance().bytCurAreaMapClanType, 0);
          NetParse.getInstance().setInitLoading();
          return;
        case 8:
          NetSend.getInstance().sendHokAnswer((byte) 1);
          GameControl.getInstance().delUIbase(7);
          return;
        default:
          GameControl.getInstance().delUIbase(7);
          return;
        }
      case 103:
        MenuUI.getInstance().setEquipPackage(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        sendCount = Param.getInstance().personalPackage.getCellBoxIndex();
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendStrengthen(sendCount, (byte) 0, 0, (byte) 0);
        GameControl.getInstance().delUIbase(7);
        break;
      case 104:
        ImageManager.cleanAllRMS();
        CMidlet.getInstance().exitGame();
        break;
      case 109:
        byte _typeNum = 0;
        if (Param.getInstance().hMallPackage != null && Param.getInstance().hMallPackage.containsKey(new Integer(MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()))) {
          Hashtable poHash = (Hashtable) Param.getInstance().hMallPackage.get(new Integer(MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()));
          int _idnum = ((PackageObject) poHash.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
          _typeNum = ((PackageObject) poHash.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).bytBagPlace;
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendShop_Buy(_idnum, (byte) Param.getInstance().intMallNum);
        }
        else {
          DCanvas.getInstance().addInformation("Không có vật phẩm");
        }
        Param.getInstance().intMallNum = 1;
        GameControl.getInstance().delUIbase(7);
        if (_typeNum > 0) {
          MenuUI.getInstance().setButton(1, 4, 2);
        } else {
          MenuUI.getInstance().setButton(1, 22, 2);
        }
        break;
      case 110:
      case 120:
        Wap.wapView(CMidlet.getInstance(), Macro.strVersionURL);
        CMidlet.getInstance().exitGame();
        break;
      case 112:
        byte packID = this.bagUpgradeType;
        this.bagUpgradeType = -1;
        if (packID < 0 && Param.MALL_EXTEND_LIST != null
            && MenuUI.getInstance().getOneMove() >= 0
            && MenuUI.getInstance().getOneMove() < Param.MALL_EXTEND_LIST.size()) {
          String[] select = (String[]) Param.MALL_EXTEND_LIST.elementAt(MenuUI.getInstance().getOneMove());
          packID = Byte.parseByte(select[1]);
        }
        if (packID < 0) {
          DCanvas.getInstance().addInformation("Không xác định được loại túi cần mở rộng");
          GameControl.getInstance().delUIbase(7);
          break;
        }
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendUpdatePacket((byte) 1, packID);
        GameControl.getInstance().delUIbase(7);
        break;
      case 113:
        MenuUI.getInstance().setBackSystem();
        SystemMenuUI.getInstance().setState((byte) - 19);
        GameControl.getInstance().delUIbase(7);
        break;
      case 114:
        NetSend.getInstance().sendNpcMoveOption((short) 0, (short) 0, (short) Param.getInstance().intMallNum);
        GameControl.getInstance().delUIbase(7);
        MenuUI.getInstance().setButton(1, 4, 2);
        Param.getInstance().intMallNum = 1;
        break;
      case 121:
        if (Param.getInstance().hShopPackage != null && Param.getInstance().hShopPackage.containsKey(new Integer(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex()))) {
          DCanvas.getInstance().setNetLoad(true);
          int _id = ((PackageObject) Param.getInstance().hShopPackage.get(new Integer(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex()))).intId;
          NetSend.getInstance().sendShopBuy(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex(), _id);
          MenuUI.getInstance().personalShopPersonalPackageTabIndex = -1;
          MenuUI.getInstance().setPersonalShopPackageMessage();
        } else {
          DCanvas.getInstance().addInformation("Vật phẩm này đã có");
        }
        GameControl.getInstance().delUIbase(7);
        break;
      case 122:
        if (MenuUI.getInstance().bytMoveType == 1) {
          _downid = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
          Param.getInstance().hPackage.remove(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
          NetSend.getInstance().sendFrameEquip((byte) 6, Param.getInstance().personalPackage.getCellBoxIndex(), _downid);
        } else {
          _downid = ((PackageObject) Param.getInstance().hPackageEquip.get(new Integer(MenuUI.getInstance().bytRoleMove))).intId;
          Param.getInstance().hPackageEquip.remove(new Integer(MenuUI.getInstance().bytRoleMove));
          NetSend.getInstance().sendFrameEquip((byte) 3, MenuUI.getInstance().bytRoleMove, _downid);
        }
        MenuUI.getInstance().setSelectedButton(MenuUI.getInstance().bytMenuState != -35 && MenuUI.getInstance().bytMenuState != -72 ? Param.getInstance().hPackage: Param.getInstance().hShopPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        GameControl.getInstance().delUIbase(7);
        break;
      case 123:
        _downid = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
        Param.getInstance().hPackage.remove(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
        NetSend.getInstance().sendFrameLeechdom((byte) 4, Param.getInstance().personalPackage.getCellBoxIndex(), _downid);
        MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        GameControl.getInstance().delUIbase(7);
        break;
      case 124:
        teamId = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
        Param.getInstance().hPackage.remove(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
        NetSend.getInstance().sendFrameStuff((byte) 2, Param.getInstance().personalPackage.getCellBoxIndex(), teamId);
        MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        GameControl.getInstance().delUIbase(7);
        break;
      case 125:
        int _TASKPROPid = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
        Param.getInstance().hPackage.remove(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
        NetSend.getInstance().sendFrameTaskprop((byte) 4, Param.getInstance().personalPackage.getCellBoxIndex(), _TASKPROPid);
        MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        GameControl.getInstance().delUIbase(7);
        break;
      case 126:
        int _PECULIARid = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
        Param.getInstance().hPackage.remove(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
        NetSend.getInstance().sendFramePeculiar((byte) 4, Param.getInstance().personalPackage.getCellBoxIndex(), _PECULIARid, -1, (byte) 0);
        MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
        GameControl.getInstance().delUIbase(7);
        break;
      case 127:
        int _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendFrameEquip((byte) 4, Param.getInstance().personalPackage.getCellBoxIndex(), _id);
        GameControl.getInstance().delUIbase(7);
      }
    }
  }

  public void setEquipDialog() {
    this.shtEquipRectW = 0;
    this.shtEquipRectH = 0;
    short _size = (short) Param.getInstance().vEquipDialog.size();
    short _temp = (short)(Macro.FONTW * 5 + 20 + 32);
    for (byte i = 0; i < _size; ++i) {
      String _name = ((PackageObject) Param.getInstance().vEquipDialog.elementAt(i)).strName;
      if (Macro.font.stringWidth(_name) + 20 + 32 > this.shtEquipRectW) {
        this.shtEquipRectW = (short)(Macro.font.stringWidth(_name) + 20 + 32);
      }
    }
    if (_temp > this.shtEquipRectW) {
      this.shtEquipRectW = _temp;
    }
    this.bytDialogMaxH = (byte)(Macro.SCREEN_HEIGHT / (Macro.FONTHEIGHT + 2 + 4 + 6) - 4);
    if (this.bytDialogMaxH > _size) {
      this.shtEquipRectH = (short)(_size * (Macro.FONTHEIGHT + 2 + 4 + 6) + 16);
    } else {
      this.shtEquipRectH = (short)(this.bytDialogMaxH * (Macro.FONTHEIGHT + 2 + 4 + 6) + 16);
    }
    this.strContent = StringManager.wenZi(STRING_TITLE_ALLOT, Macro.bytHintWidth * 16 - Macro.FONTW * 2);
    Macro.shtRectHeight = (short)((Macro.SCREEN_HEIGHT - (Macro.FONTHEIGHT * 2 + 34)) / 2);
    Param.getInstance().intsDealRgbColor = DrawBase.getRGB(this.shtEquipRectW - 28, Macro.FONTHEIGHT + 8, 1144385017);
    this.bytRectState = -3;
    this.bytDialogState = 8;
    this.setButton(0, 4, 7);
  }

  public boolean delEquipDialog(short _index) {
    Param.getInstance().vEquipDialog.removeElementAt(_index);
    if (Param.getInstance().vEquipDialog.isEmpty()) {
      GameControl.getInstance().delUIbase(7);
      Param.getInstance().vEquipDialog = null;
      Param.getInstance().intsDealRgbColor = null;
      if (ORPMe.ME.bytState == 5) {
        GameUI.getInstance().setDialog((byte) 6);
      }
      return true;
    } else {
      short _size = (short) Param.getInstance().vEquipDialog.size();
      if (this.bytDialogMove + this.bytDialogRoll > _size - 1) {
        if (this.bytDialogRoll > 0) {--this.bytDialogRoll;
        } else if (this.bytDialogMove > 0) {--this.bytDialogMove;
        }
      }
      this.setEquipDialog();
      return false;
    }
  }

  private void pointerLogic() {
    if (DCanvas.getInstance().PointerDwonSoftKey_Left()) {
      this.leftEvent();
    } else if (DCanvas.getInstance().PointerDwonSoftKey_Right()) {
      this.RightEvent();
    } else if (this.twodialog == null) {
      switch (this.bytDialogState) {
      case 8:
        short _x = (short)((Macro.SCREEN_WIDTH - this.shtEquipRectW) / 2 + 8);
        short _y = (short)((Macro.SCREEN_HEIGHT - this.shtEquipRectH) / 2 + 8);
        if (DCanvas.getInstance().IsPointerDown(_x, _y, this.shtEquipRectW, this.shtEquipRectH - 16)) {
          byte _index = (byte)((DCanvas.getInstance().CurPressedY - _y) / (Macro.FONTHEIGHT + 12));
          this.bytDialogMove = _index;
        }
        break;
      case 9:
        if (this.twodialog == null) {
          this.updateDealTouch();
        }
        break;
      default:
        this.doMePoint();
      }
    } else {
      if (this.bytDialogState == 3) {
        int _type = GameUI.getInstance().pointerCheckBuff();
        if (_type != -1) {
          this.setBuffInfo(_type);
        }
      }
      this.doMePoint();
    }
  }

  private void setTwoRect(String _str) {
    if (_str != null) {
      this.twodialog = new TwoDialogUI();
      this.twodialog.setTwoRect(_str, -1, this.bytDialogMove, this.bytRectState, (byte) 1, -1);
    }
  }

  private void setChooseRect(byte _type, Vector _tempV, String _titlename) {
    this.twodialog = new TwoDialogUI();
    this.twodialog.setChooseRect(_type, _tempV, _titlename, this.bytRectState);
  }

  public void setTwoNumber(String _str, int _max, int _key, byte _move) {
    this.twodialog = new TwoDialogUI();
    if (_max >= Integer.MAX_VALUE) {
      _max = Integer.MAX_VALUE;
    }
    this.twodialog.setTwoNumber(_str, _max, this.bytRectState, _key, _move);
    this.setButton(1, 0, 2);
  }

  private void doMeKey() {
    if (FullInfo.getInstance() == null) {
      if (this.bytDialogState == 6 || this.bytRectState == -3) {
        if (DCanvas.getInstance().isKeyDown(1)) {
          GameUI.getInstance().doChangeKeyType();
        } else {
          byte _key = DCanvas.getInstance().checkKeyDown();
          if (_key == -1) {
            return;
          }
          byte _num = (byte)(GameUI.getInstance().bytShortcutKeysType * 13 + _key);
          if (Param.getInstance().intShortcutKeys[_num][4] == 1 && (Param.getInstance().intShortcutKeys[_num][0] == 5 || Param.getInstance().intShortcutKeys[_num][0] == 9)) {
            GameUI.getInstance().doKey(_key);
          }
        }
      }
    }
  }

  private void doMePoint() {
    if (DCanvas.getInstance().IsPointerDown(Macro.SCREEN_WIDTH - GameUI.getInstance().shtHotKeyXOff - 22, Macro.SCREEN_HEIGHT - GameUI.getInstance().bytbHotKeyExepHeight + GameUI.getInstance().bytHotKeyBoxContentHeightYOff, GameUI.getInstance().bytHotKeyBoxWidth, 22)) {
      GameUI.getInstance().doChangeKeyType();
    } else if (DCanvas.getInstance().IsPointerDown(GameUI.getInstance().shtHotKeyXOff, Macro.SCREEN_HEIGHT - GameUI.getInstance().bytbHotKeyExepHeight + GameUI.getInstance().bytHotKeyBoxContentHeightYOff, 9 * (GameUI.getInstance().bytHotKeyBoxWidth + GameUI.getInstance().bytHotKeyBoxDistance), 22)) {
      byte _x = (byte)((DCanvas.getInstance().CurPressedX - GameUI.getInstance().shtHotKeyXOff) / (GameUI.getInstance().bytHotKeyBoxWidth + GameUI.getInstance().bytHotKeyBoxDistance));
      byte _key = DCanvas.getInstance().bytDrawKeyIndex[_x];
      byte _num = (byte)(GameUI.getInstance().bytShortcutKeysType * 13 + _key);
      if (Param.getInstance().intShortcutKeys[_num][4] == 1 && (Param.getInstance().intShortcutKeys[_num][0] == 5 || Param.getInstance().intShortcutKeys[_num][0] == 9)) {
        GameUI.getInstance().doKey(DCanvas.getInstance().bytDrawKeyIndex[_x]);
      }
    }
  }

  private void drawAllotImageOption(Graphics g, PackageObject _po, short _x, short _y, byte _modi) {
    Image img = GameUI.getInstance().getObjectImg(_po.shtIcon);
    if (img != null) {
      GameUI.getInstance().drawOptionImage(g, img, _x, _y, _modi);
      int _aa = _po.intPrice * (Macro.font.stringWidth(_po.strName) + 20) / _po.intPOindex;
      GameUI.getInstance().drawMagicBar(g, _x, _y + Macro.FONTHEIGHT + 2, _aa, Macro.font.stringWidth(_po.strName) + 20);
      g.setColor(_po.intColor);
      g.drawString(_po.strName, _x + 20, _y, _modi);
    }
  }
}