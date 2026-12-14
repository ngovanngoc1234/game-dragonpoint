package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.Common;
import common.DrawBase;
import common.LayoutStyle;
import common.PackageBox;
import common.ScrollText;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.AnalysisWordContent;
import means.ChatContent;
import means.FictitiousKeyBoard;
import means.StringManager;
import model.MenuObject;
import model.ORPMe;
import model.PackageObject;
import model.SkillObject;
import model.TaskObject;
import network.NetSend;
import common.IDefines;

public class TwoDialogUI {

  public String[] strContent;
  private String TitleName;
  private int intColor;
  private int intTempKey;
  private int intInputMax;
  private short bytMove;
  private short bytRoll;
  private byte bytType;
  private byte bytState;
  private short shtIcon;
  public int bytRectWidth;
  public short shtRectHeight;
  private short shtKeyHeight;
  private short shtRectWordW;
  private short shtRectWordX;
  private short shtRectWordY;
  private byte bytWrodFlash;
  public static int[] two_dialog_Rgb;
  private int MaxShowWidth;
  private int[] fontwidtharray;
  private short shtMenuMoveLength;
  private byte bytWordMaxH;
  public short shtOneMenuMove;
  public short shtOneMenuRoll;
  private Vector member;
  public byte bytMenuState;
  public int scroll_OFF;
  private int shtTitle_x;
  private int shtTitle_y;
  private int shtTitle_w;
  private int shtTitle_h;
  public int BackGroundX;
  public int BackGroundY;
  public int BackGroundW;
  public int BackGroundH;
  private AnalysisWordContent WordContent;
  public PackageBox packageInstance;
  public Hashtable packageData;
  private int bytKeyBoardIndex;
  private short shtKeyBoardX;
  private short shtKeyBoardY;
  private short shtKeyBoardH;
  private short shtKeyBoardW;
  private byte bytCutKeysIndex;
  private byte bytNewLineHeight;
  private short shtKeyTitleMoveX;
  private short shtKeyTitleMoveW;
  private int ShortcutKeysBox_count = 8;
  private int _textcolour;

  public void initDialogOptions(String _str) {
    this.bytRectWidth = 0;
    this.shtRectWordW = 0;
    this.strContent = new String[Integer.parseInt(_str.substring(0, 1)) * 3];
    _str = _str.substring(1);
    for (byte i = 0; i < _str.length(); ++i) {
      int _index0 = _str.indexOf("#S");
      this.strContent[i * 3 + 0] = _str.substring(_index0 + 2, _index0 + 3);
      _str = _str.substring(_index0 + 3);
      int _index1 = _str.indexOf("F");
      int _index2 = _str.indexOf("[");
      this.strContent[i * 3 + 1] = _str.substring(_index1 + 1, _index2);
      int _index3 = _str.indexOf("]");
      this.strContent[i * 3 + 2] = _str.substring(_index2 + 1, _index3);
      _str = _str.substring(_index3 + 1);
      int _ww = Macro.font.stringWidth(this.strContent[i * 3 + 2]);
      if (this.bytRectWidth * 16 < _ww) {
        this.bytRectWidth = (byte)(_ww / 16 + 2);
      }
      if (this.shtRectWordW < _ww) {
        this.shtRectWordW = (short) _ww;
      }
      if (_str.length() < 1) {
        break;
      }
    }
    this.shtRectHeight = (short)(this.strContent.length / 3 * Macro.FONTHEIGHT + 16);
    this.shtRectWordX = (short)((Macro.SCREEN_WIDTH - this.shtRectWordW) / 2);
    this.shtRectWordY = (short)((Macro.SCREEN_HEIGHT - this.shtRectHeight) / 2 + 8);
    this.bytType = 100;
  }

  private void keyUpDialogOptions() {
    if (this.bytMove > 0) {
      --this.bytMove;
    }
  }

  private void keyDownDialogOptions() {
    if (this.bytMove < this.strContent.length / 3 - 1) {
      ++this.bytMove;
    }
  }

  private String setStringName(String _str) {
    short _index = (short) _str.indexOf("#FNAME");
    if (_index != -1) {
      StringBuffer sb = new StringBuffer();
      sb.append(_str.substring(0, _index));
      sb.append(Param.getInstance().strInputName);
      sb.append(_str.substring(_index + 6));
      return sb.toString();
    } else {
      return _str;
    }
  }

  public void initSettingKey(String _name, short _icon, int _color, byte _menustate) {
    this.bytMove = this.bytRoll = 0;
    this.bytCutKeysIndex = 0;
    // mo dung trang phim tat dang hien o man hinh chinh -> o vua gan hien ngay tren thanh phim tat
    byte page = GameUI.getInstance() != null ? GameUI.getInstance().bytShortcutKeysType : 0;
    if (page == 1) {
      this.bytRoll = 1;
      this.bytCutKeysIndex = 1;
    }
    this.shtIcon = _icon;
    this.intColor = _color;
    this.strContent = new String[1];
    this.strContent[0] = _name;
    this.initSetKey();
    this.bytState = _menustate;
    this.bytType = 2;
  }

  public void setPackageSettingData(Hashtable data) {
    this.packageData = data;
    if (this.packageInstance != null) {
      this.packageInstance.setPopupDialog(this.packageData);
    }
  }

  public void initPackageSettingKey(String _name, short _icon, int _color, byte _menustate) {
    this.bytMove = this.bytRoll = 0;
    this.bytCutKeysIndex = 0;
    this.shtIcon = _icon;
    this.intColor = _color;
    this.strContent = new String[1];
    this.strContent[0] = _name;
    this.initPackageSetKey();
    this.bytState = _menustate;
    this.bytType = 19;
    this.packageInstance = new PackageBox(this.shtKeyBoardX, this.shtKeyBoardY, this.shtKeyBoardW, this.shtKeyBoardH, 16, true);
  }

  public void setTwoNumber(String _str, int _max, byte _menustate, int _key, short _move) {
    this.shtKeyHeight = 78;
    this.bytState = _menustate;
    this.intTempKey = 0;
    this.bytMove = _move;
    this.shtRectWordW = 0;
    if (Macro.font.stringWidth(_str) > (Macro.bytHintWidth - 2) * 16 && Macro.font.stringWidth(_str) < (Macro.bytMaxHintWidth - 2) * 16) {
      this.bytRectWidth = (byte)((Macro.font.stringWidth(_str) + Macro.FONTW * 2) / 16 + 1);
    } else {
      this.bytRectWidth = Macro.bytHintWidth;
    }
    this.strContent = StringManager.wenZi(_str, Macro.bytHintWidth * 16 - Macro.FONTW);
    for (short i = 0; i < this.strContent.length; ++i) {
      if (Macro.font.stringWidth(this.strContent[i]) > this.shtRectWordW) {
        this.shtRectWordW = (short) Macro.font.stringWidth(this.strContent[i]);
      }
    }
    this.shtRectHeight = (short)(this.strContent.length * Macro.FONTHEIGHT + 30);
    this.intInputMax = _max;
    this.bytType = 4;
    this.initDummyKeyBoard(this.bytType);
    this.shtRectWordY = (short)((Macro.SCREEN_HEIGHT - this.shtRectHeight) / 2 + 16);
    this.shtRectWordX = (short)((Macro.SCREEN_WIDTH - this.bytRectWidth * 16 >> 1) + (this.bytRectWidth * 16 - this.shtRectWordW >> 1));
  }

  public short setTwoRect(String _str, int _color, short _move, byte _menustate, byte _type, int _key) {
    this.intTempKey = _key;
    this.intColor = _color;
    this.bytMove = _move;
    this.bytState = _menustate;
    _str = this.setStringName(_str);
    this.shtRectWordW = 0;
    two_dialog_Rgb = new int[4];
    two_dialog_Rgb = DrawBase.getElementRGB(2, 2, 11370322, 127);
    if (this.WordContent == null) {
      this.WordContent = new AnalysisWordContent();
    }
    int bestW = Macro.SCREEN_WIDTH >> 1;
    String _tempinfo = StringManager.displaceNpcTalk(_str);
    this.ynText = _tempinfo;
    this.WordContent.analysisChatContent(_tempinfo, _color, bestW);
    this.strContent = this.WordContent.wenZi();
    int maxH = this.strContent.length * Macro.FONTHEIGHT + 38;
    if (maxH <= Macro.SCREEN_HEIGHT >> 1) {
      this.MaxShowWidth = bestW;
    } else {
      this.MaxShowWidth = (short)(Macro.SCREEN_WIDTH - 24 - (Macro.FONTW << 1));
    }
    this.fontwidtharray = new int[_str.length()];
    this.WordContent.analysisChatContent(_tempinfo, _color, this.MaxShowWidth);
    this.strContent = this.WordContent.wenZi();
    for (int i = 0; i < this.strContent.length; ++i) {
      this.fontwidtharray[i] = Macro.font.stringWidth(this.strContent[i]);
    }
    if (Common.Max(this.fontwidtharray) <= this.MaxShowWidth) {
      this.bytRectWidth = this.MaxShowWidth;
    } else {
      this.bytRectWidth = this.MaxShowWidth;
    }
    for (byte i = 0; i < this.strContent.length; ++i) {
      if (Macro.font.stringWidth(this.strContent[i]) > this.shtRectWordW) {
        this.shtRectWordW = (short) Macro.font.stringWidth(this.strContent[i]);
      }
    }
    switch (_type) {
    case 1:
      this.shtRectHeight = (short)(this.strContent.length * Macro.FONTHEIGHT + 38);
      break;
    case 2:
      this.bytMove = this.bytRoll = 0;
      this.initSetKey();
      break;
    case 3:
      this.clearTwoRect();
      FormDes.getInstance().showForm((byte) 20);
      break;
    case 4:
      this.shtKeyHeight = 78;
      MenuObject _mo = (MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1);
      MenuObject _nextmo = _mo.vNextMenu[this.bytMove][Param.getInstance().bytPopRectStep];
      if (Param.getInstance().hPackage == null) {
        this.setTwoNumber(_str, _nextmo.intMax, this.bytState, this.intTempKey, _move);
      } else {
        PackageObject _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()));
        if (_nextmo.intMax == -1) {
          this.intInputMax = _po.shtPOnum > 0 ? _po.shtPOnum : _po.bytPOnumMax;
        } else {
          this.intInputMax = _nextmo.intMax;
        }
      }
      this.shtRectHeight = (short)(this.strContent.length * Macro.FONTHEIGHT + 30);
      this.initDummyKeyBoard(_type);
      break;
    case 5:
      this.clearTwoRect();
      FormDes.getInstance().setAddFriendName("");
      break;
    default:
      this.shtRectHeight = (short)(this.strContent.length * Macro.FONTHEIGHT + 16);
    }
    this.shtRectWordY = (short)((Macro.SCREEN_HEIGHT - this.shtRectHeight) / 2 + 16);
    this.shtRectWordX = (short)((Macro.SCREEN_WIDTH - (this.bytRectWidth + Macro.FONTW + 4) >> 1) + (this.bytRectWidth + Macro.FONTW + 4 - this.shtRectWordW >> 1));
    this.bytType = _type;
    return (short)(this.shtRectWordX + this.shtRectWordW + 3);
  }

  public void setChooseRect(byte _bytMenuState, Vector _temp, String _titlename, byte _type) {
    this.shtOneMenuMove = Param.getInstance().shtOneMenuMove;
    this.shtOneMenuRoll = Param.getInstance().shtOneMenuRoll;
    this.bytType = _type;
    this.bytMenuState = _bytMenuState;
    this.TitleName = _titlename;
    this.shtTitle_w = Macro.font.stringWidth(_titlename) + (Macro.FONTW << 2);
    this.shtTitle_h = 32;
    this.shtTitle_x = Macro.SCREEN_WIDTH - this.shtTitle_w >> 1;
    this.BackGroundW = Macro.SCREEN_WIDTH * 9 / 10;
    this.BackGroundH = Macro.SCREEN_HEIGHT * 7 / 10;
    this.BackGroundX = Macro.SCREEN_WIDTH - this.BackGroundW >> 1;
    this.BackGroundY = Macro.SCREEN_HEIGHT / 11;
    this.shtTitle_y = this.BackGroundY - 20;
    this.member = _temp;
    if (_temp != null) {
      this.shtMenuMoveLength = (short) _temp.size();
      this.bytWordMaxH = (byte)((this.BackGroundH - (Macro.FONTHEIGHT << 1)) / Macro.FONTHEIGHT);
    }
  }

  /** Khung hop xac nhan kieu moi (DialogUI dat 2 nut theo khung nay). */
  public int ynX, ynY, ynW, ynH;

  /** Hop xac nhan gon: khung vua chu, chu canh giua co le, 2 nut nam rieng duoi chu. */
  private String ynText;

  private void paintYNModern(Graphics g) {
    int fh = Macro.FONTHEIGHT;
    int tw = 0, n = 0;
    if (this.intColor != -1 && this.strContent != null) {
      n = this.strContent.length;
      for (int i = 0; i < n; i++) tw = Math.max(tw, Macro.font.stringWidth(this.strContent[i]));
    } else if (this.ynText != null && this.ynText.indexOf('<') < 0 && this.ynText.indexOf('#') < 0
        && Macro.font.stringWidth(this.ynText) <= Macro.SCREEN_WIDTH - 120) {
      tw = Macro.font.stringWidth(this.ynText);   // cau ngan mot dong: hop vua chu, chu canh giua
      n = -1;
    } else {
      tw = this.bytRectWidth + Macro.FONTW;
    }
    int textH = n > 0 ? n * fh : (n < 0 ? fh : Math.max(fh, this.shtRectHeight - 16));
    int btnH = Math.max(fh + 8, LoginSkin.keyH());
    // vua chu: rong theo dong chu dai nhat, toi thieu du 2 nut
    this.ynW = Math.min(Macro.SCREEN_WIDTH - 40, Math.max(tw + 56, 2 * Math.max(80, Macro.font.stringWidth("Xác nhận") + 28) + Math.max(40, Macro.SCREEN_WIDTH / 9) + 40));
    this.ynH = 20 + textH + 18 + btnH + 16;
    this.ynX = (Macro.SCREEN_WIDTH - this.ynW) >> 1;
    this.ynY = (Macro.SCREEN_HEIGHT - this.ynH) >> 1;
    common.UiSkin.dim(110);
    common.UiSkin.panel(this.ynX, this.ynY, this.ynW, this.ynH);
    int ty = this.ynY + 20;
    if (n > 0) {
      for (int i = 0; i < n; i++) {
        common.UiSkin.centerText(this.strContent[i], this.ynX, ty + i * fh, this.ynW, fh, this.intColor);
      }
    } else if (n < 0) {
      common.UiSkin.centerText(this.ynText, this.ynX, ty, this.ynW, fh, common.UiSkin.TEXT);
    } else if (this.WordContent != null) {
      this.WordContent.drawString(g, this.ynX + ((this.ynW - tw) >> 1), ty);
    }
    // vach mo ngan cach chu va nut
    int dy = ty + textH + 8;
    common.UiSkin.glass(this.ynX + 24, dy, this.ynW - 48, 1, 0xC9A45C, 90);
  }

  public void paint(Graphics g) {
    short _y = (short)(this.shtRectWordY - 5);
    try {
      switch (this.bytType) {
      case 1:
        if (common.UiSkin.enabled()) {
          this.paintYNModern(g);
          break;
        } else {
        DrawBase.drawBoxInMenu(Macro.SCREEN_WIDTH - (this.bytRectWidth + Macro.FONTW + 4) >> 1, (Macro.SCREEN_HEIGHT - this.shtRectHeight) / 2, this.bytRectWidth + Macro.FONTW + 4, this.shtRectHeight, new int[] {
            79448,
            3511500,
            144473,
            1001322,
            13229540
          },
          true, (byte) 1);
        }
        if (this.intColor != -1) {
          StringManager.drawPropName(g, this.strContent, this.shtRectWordX, _y, this.intColor);
        } else if (this.WordContent != null) {
          this.WordContent.drawString(g, this.shtRectWordX, _y);
        }
        break;
      case 2:
        this.drawSetKey(g);
        break;
      case 3:
        DrawBase.drawBoxInMenu(this.BackGroundX, this.BackGroundY, this.BackGroundW, this.BackGroundH, new int[] {
            79448,
            3511500,
            144473,
            1001322,
            13229540
          },
          true, (byte) 3);
        LayoutStyle.getInstance().drawEarBox(g, "", 16762434, this.shtTitle_x, this.shtTitle_y, this.shtTitle_w, this.shtTitle_h);
        DrawBase.DrawString(this.TitleName, this.shtTitle_x, this.shtTitle_y, this.shtTitle_x + (this.shtTitle_w >> 1), this.shtTitle_y + (this.shtTitle_h >> 1), this.shtTitle_w, this.shtTitle_h, (short) 0, 16762434);
        this.drawOption(g, this.bytMenuState, this.member, (short)(this.BackGroundX + 8), (short)(this.BackGroundY + 12), this.shtOneMenuMove, this.shtOneMenuRoll, this.bytWordMaxH, Macro.FONTHEIGHT);
        int _scrox = this.BackGroundX + this.BackGroundW - (ScrollText.arrowhead_width >> 1);
        int _scroy = this.BackGroundY;
        int _scroh = this.BackGroundY + this.BackGroundH - Macro.FONTHEIGHT - 2;
        DCanvas.getInstance().setOptionSpoolr(g, _scrox, _scroy, _scroh, this.bytWordMaxH, this.shtMenuMoveLength, this.shtOneMenuMove + this.shtOneMenuRoll, false);
        break;
      case 4:
        DCanvas.getInstance().drawCueRect(g, this.bytRectWidth * 16, this.shtRectHeight);
        g.setColor(16314576);
        for (byte i = 0; i < this.strContent.length; ++i) {
          g.drawString(this.strContent[i], this.shtRectWordX, _y + 1 + i * Macro.FONTHEIGHT, 20);
        }
        _y = (short)(_y + this.strContent.length * Macro.FONTHEIGHT);
        this.drawInputNumber(g, this.intTempKey, _y, 77);
        FictitiousKeyBoard.getInstance().drawKeyBoard(g);
        break;
      case 19:
        this.drawPackageSetKey(g);
        break;
      case 100:
        short _tempx0 = (short)((Macro.SCREEN_WIDTH - this.bytRectWidth * 16) / 2);
        short _tempy = (short)((Macro.SCREEN_HEIGHT - this.shtRectHeight) / 2);
        DrawBase.drawBox(_tempx0, _tempy, this.bytRectWidth * 16, this.shtRectHeight, new int[] {
            49407,
            49407,
            1670071
          },
          true);
        if (this.bytMove >= 0 && this.bytMove < this.strContent.length / 3) {
          LayoutStyle.getInstance().drawSelectBox(
              _tempx0 + 4,
              this.shtRectWordY + this.bytMove * Macro.FONTHEIGHT,
              this.bytRectWidth * 16 - 8,
              Macro.FONTHEIGHT);
        }
        for (byte i = 0; i < this.strContent.length / 3; ++i) {
          g.setColor(Macro.INT_PROP_COLOR[Integer.parseInt(this.strContent[i * 3])]);
          g.drawString(this.strContent[i * 3 + 2], this.shtRectWordX, this.shtRectWordY + i * Macro.FONTHEIGHT, 20);
        }
      }
    } catch (Exception var6) {
      var6.printStackTrace();
    }
  }

  private void drawBlackWord(Graphics g, short _x, short _y) {
    g.setColor(16642234);
    byte _place = 0;
    for (byte i = 0; i < this.strContent.length; ++i) {
      _place = (byte) this.strContent[i].indexOf("...");
      if (_place != -1) {
        g.drawString(this.strContent[i].substring(0, _place + this.bytWrodFlash / 3), _x, _y + i * Macro.FONTHEIGHT, 20);
      } else {
        g.drawString(this.strContent[i], _x, _y + i * Macro.FONTHEIGHT, 20);
      }
    }
    if (_place != -1) {
      ++this.bytWrodFlash;
      if (this.bytWrodFlash > 9) {
        this.bytWrodFlash = 0;
      }
    }
  }

  private void keyLeftSoft_Option() {
    DCanvas.getInstance().buttonLeftFlash = 0;
    int _id = Integer.parseInt(this.strContent[this.bytMove * 3 + 1]);
    DCanvas.getInstance().setNetLoad(true);
    NetSend.getInstance().sendSeeChatProp(_id);
  }

  private void keyLeftSoft_YN() {
    DCanvas.getInstance().buttonLeftFlash = 0;
    byte _index;
    int _id;
    if (Param.getInstance().strInputName != null) {
      _index = (byte) Param.getInstance().vMenuMemory.size();
      _id = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(0)).intsOptionId[MenuUI.getInstance().getOneMove()];
      _index = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(_index - 1)).bytStep;
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendNpcPaiM(Param.getInstance().oSelectNpc.intUserId, _index, _id, (byte) MenuUI.getInstance().getOneMove(), Param.getInstance().strInputName);
    } else if (MenuUI.getInstance().blnIsTemp) {
      DCanvas.getInstance().setNetLoad(true);
      NetSend.getInstance().sendNpcIsOption(Param.getInstance().oSelectNpc.intUserId, MenuUI.getInstance().bytTempStep, MenuUI.getInstance().intTempOptionId, (byte) 1);
    } else {
      switch (this.bytState) {
      case -35:
        ORPMe.ME.delStall();
        GameControl.getInstance().delUIbase(3);
        NetSend.getInstance().sendShopHandle((byte) 6);
        GameUI.getInstance().setButton();
        break;
      case 1:
        DCanvas.getInstance().setNetLoad(true);
        _index = (byte) Param.getInstance().vMenuMemory.size();
        _id = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(0)).intsOptionId[MenuUI.getInstance().getOneMove()];
        _index = ((MenuObject) Param.getInstance().vMenuMemory.elementAt(_index - 1)).bytStep;
        NetSend.getInstance().sendNpcIsOption(Param.getInstance().oSelectNpc.intUserId, _index, _id, (byte) 1);
        break;
      case 10:
        if (MenuUI.getInstance().bytMoveType == 1) {
          if (this.intTempKey == -1) {
            _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
            Param.getInstance().hPackage.remove(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
            NetSend.getInstance().sendFrameEquip((byte) 6, Param.getInstance().personalPackage.getCellBoxIndex(), _id);
          } else if (this.intTempKey == 1) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendUpdatePacket((byte) 1, (byte) 56);
          } else if (this.intTempKey == 2) {
            _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()))).intId;
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendFrameEquip((byte) 4, Param.getInstance().personalPackage.getCellBoxIndex(), _id);
          }
        } else {
          _id = ((PackageObject) Param.getInstance().hPackageEquip.get(new Integer(MenuUI.getInstance().bytRoleMove))).intId;
          Param.getInstance().hPackageEquip.remove(new Integer(MenuUI.getInstance().bytRoleMove));
          NetSend.getInstance().sendFrameEquip((byte) 3, MenuUI.getInstance().bytRoleMove, _id);
        }
        break;
      case 33:
        _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).petKey;
        if (ORPMe.ME.intPetId == _id) {
          ORPMe.ME.delPet();
          ORPMe.ME.intPetId = 0;
        }
        Param.getInstance().hPackage.remove(new Integer(MenuUI.getInstance().getPropRectMove()));
        if (Param.getInstance().hPackage.isEmpty()) {
          Param.getInstance().hPackage = null;
          Param.getInstance().hImgObject = null;
        } else {
          Hashtable _temp = new Hashtable();
          _index = 0;
          for (Enumeration _eo = Param.getInstance().hPackage.elements(); _eo.hasMoreElements(); ++_index) {
            PackageObject _po = (PackageObject) _eo.nextElement();
            _temp.put(new Integer(_index), _po);
          }
          Param.getInstance().hPackage = _temp;
        }
        NetSend.getInstance().sendPetHandle((byte) 4, _id);
        break;
      case 36:
        if (this.intTempKey == -1) {
          _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intId;
          Param.getInstance().hPackage.remove(new Integer(MenuUI.getInstance().getPropRectMove()));
          NetSend.getInstance().sendFrameLeechdom((byte) 4, MenuUI.getInstance().getPropRectMove(), _id);
          MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
        } else {
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendUpdatePacket((byte) 1, this.bytState);
        }
        break;
      case 37:
        if (this.intTempKey == -1) {
          _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intId;
          Param.getInstance().hPackage.remove(new Integer(MenuUI.getInstance().getPropRectMove()));
          NetSend.getInstance().sendFrameStuff((byte) 2, MenuUI.getInstance().getPropRectMove(), _id);
          MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
        } else {
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendUpdatePacket((byte) 1, this.bytState);
        }
        break;
      case 38:
        _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intId;
        Param.getInstance().hPackage.remove(new Integer(MenuUI.getInstance().getPropRectMove()));
        NetSend.getInstance().sendFrameTaskprop((byte) 4, MenuUI.getInstance().getPropRectMove(), _id);
        MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
        break;
      case 39:
        if (this.intTempKey == -1) {
          _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intId;
          Param.getInstance().hPackage.remove(new Integer(MenuUI.getInstance().getPropRectMove()));
          NetSend.getInstance().sendFramePeculiar((byte) 4, MenuUI.getInstance().getPropRectMove(), _id, -1, (byte) 0);
          MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, MenuUI.getInstance().getPropRectMove());
        } else {
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendUpdatePacket((byte) 1, this.bytState);
        }
        break;
      case 58:
        if (MenuUI.getInstance().bytMoveType == 1) {
          if (this.intTempKey == -1) {
            _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intId;
            Param.getInstance().hPackage.remove(new Integer(MenuUI.getInstance().getPropRectMove()));
            NetSend.getInstance().sendFrameEquip((byte) 6, MenuUI.getInstance().getPropRectMove(), _id);
          } else if (this.intTempKey == 1) {
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendUpdatePacket((byte) 1, (byte) 57);
          } else if (this.intTempKey == 2) {
            _id = ((PackageObject) Param.getInstance().hPackage.get(new Integer(MenuUI.getInstance().getPropRectMove()))).intId;
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendFrameEquip((byte) 4, MenuUI.getInstance().getPropRectMove(), _id);
          }
        } else {
          _id = ((PackageObject) Param.getInstance().hPetPackEquip.get(new Integer(MenuUI.getInstance().bytPetMove))).intId;
          Param.getInstance().hPetPackEquip.remove(new Integer(MenuUI.getInstance().bytPetMove));
          NetSend.getInstance().sendFrameEquip((byte) 3, MenuUI.getInstance().bytPetMove, _id);
        }
        break;
      case 61:
        DCanvas.getInstance().setNetLoad(true);
        MenuUI.getInstance().isDrawSkillinfo = false;
        if (MenuUI.getInstance().bytTitleMove == 0) {
          NetSend.getInstance().sendSkillUp(1, ((SkillObject) Param.getInstance().vSkillOccupationBefore.elementAt(MenuUI.getInstance().getOneMove())).intId);
        } else {
          NetSend.getInstance().sendSkillUp(1, ((SkillObject) Param.getInstance().vSkillOccupationLater.elementAt(MenuUI.getInstance().getOneMove())).intId);
        }
        break;
      case 63:
        DCanvas.getInstance().setNetLoad(true);
        NetSend.getInstance().sendTaskList((byte) 3, ((TaskObject) Param.getInstance().vTaskList.elementAt(MenuUI.getInstance().getOneMove())).intId);
        if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().vTempVessel != null) {
          MenuUI.getInstance().vTempVessel = null;
        }
      }
    }
    this.clearTwoRect();
  }

  private void keyRightSoft_YN() {
    DCanvas.getInstance().buttonRightFlash = 0;
    switch (this.bytState) {
    case 10:
      if (MenuUI.getInstance().bytMoveType == 1) {
        MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      } else {
        MenuUI.getInstance().setInfoContent(Param.getInstance().hPackageEquip, MenuUI.getInstance().bytRoleMove);
      }
      break;
    case 36:
    case 37:
    case 38:
    case 39:
      MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
    }
    this.clearTwoRect();
  }

  private void keyLeftSoft_KEY() {
    DCanvas.getInstance().buttonLeftFlash = 0;
    byte _num = (byte)(DCanvas.getInstance().bytDrawKeyIndex[this.bytMove] + this.bytRoll * 13);
    switch (this.bytState) {
    case -81:
      byte _type = MenuUI.getInstance().bytsFunction[MenuUI.getInstance().getOneMove()];
      GameUI.getInstance().setSystemKey(_num, _type);
      MenuUI.getInstance().initKey();
      break;
    case 36:
    case 38:
    case 39:
      GameUI.getInstance().setGoodsKey(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()), _num);
      MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
      break;
    case 61:
      if (MenuUI.getInstance().bytTitleMove != 0 && MenuUI.getInstance().bytTitleMove != 1) {
        if (MenuUI.getInstance().bytTitleMove == 2) {
          MenuUI.getInstance().setBookPackage(this.packageInstance.getCellBoxIndex(), (byte) MenuUI.getInstance().getOneMove());
        }
      } else {
        int selMove = MenuUI.getInstance().getOneMove();
        SkillObject skill;
        int position;
        if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().bytMenuState == 61 && MenuUI.getInstance().bytTitleMove == 1) {
          skill = (SkillObject) Param.getInstance().vSkillOccupationLater.elementAt(selMove);
          position = MenuUI.searchSkillIndexById(Param.getInstance().vSkillList, skill.intId);
          GameUI.getInstance().setSkillKey(position, _num);
        } else if (DCanvas.getInstance().UMenu != null && MenuUI.getInstance().bytMenuState == 61 && MenuUI.getInstance().bytTitleMove == 0) {
          skill = (SkillObject) Param.getInstance().vSkillOccupationBefore.elementAt(selMove);
          position = MenuUI.searchSkillIndexById(Param.getInstance().vSkillList, skill.intId);
          GameUI.getInstance().setSkillKey(position, _num);
        }
      }
    }
    this.clearTwoRect();
  }

  public void logicTwoRect() {
    switch (this.bytType) {
    case 1:
      if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().isKeyDown(262144)) {
          if (DCanvas.getInstance().IsKeyRelease(131072)) {
            this.keyRightSoft_YN();
          } else if (DCanvas.getInstance().isKeyDown(131072)) {
            DCanvas.getInstance().buttonRightFlash = 1;
          }
        } else {
          DCanvas.getInstance().buttonLeftFlash = 1;
        }
      } else {
        this.keyLeftSoft_YN();
      }
      break;
    case 2:
      if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().isKeyDown(262144)) {
          if (DCanvas.getInstance().IsKeyRelease(131072)) {
            DCanvas.getInstance().buttonRightFlash = 0;
            this.clearTwoRect();
          } else if (DCanvas.getInstance().isKeyDown(131072)) {
            DCanvas.getInstance().buttonRightFlash = 1;
          } else if (DCanvas.getInstance().isKeyDown(16384)) {
            this.keyLeft_YN();
          } else if (DCanvas.getInstance().isKeyDown(32768)) {
            this.keyRight_YN();
          } else if (!DCanvas.getInstance().isKeyDown(4096) && !DCanvas.getInstance().isKeyDown(8192) && DCanvas.getInstance().isKeyDown(512)) {
            if (this.bytCutKeysIndex == 0) {
              this.bytCutKeysIndex = 1;
              this.bytRoll = 1;
            } else if (this.bytCutKeysIndex == 1) {
              this.bytCutKeysIndex = 0;
              this.bytRoll = 0;
            }
          }
        } else {
          DCanvas.getInstance().buttonLeftFlash = 1;
        }
      } else {
        this.keyLeftSoft_KEY();
      }
      break;
    case 4:
      if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().isKeyDown(262144)) {
          if (DCanvas.getInstance().IsKeyRelease(131072)) {
            DCanvas.getInstance().buttonRightFlash = 0;
            this.clearTwoRect();
            FictitiousKeyBoard.getInstance().clear();
            if (MenuUI.getInstance().blnNpcMailSendGood) {
              MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
            }
          } else if (DCanvas.getInstance().isKeyDown(131072)) {
            DCanvas.getInstance().buttonRightFlash = 1;
          } else if (DCanvas.getInstance().IsKeyRelease(16384)) {
            this.setKeyLeft();
          } else if (DCanvas.getInstance().IsKeyRelease(32768)) {
            this.setKeyRight();
          } else {
            int _key = DCanvas.getInstance().getKeyShortcut();
            this.setKeyInputNumber(_key);
            DCanvas.getInstance().clearKey();
          }
        } else {
          DCanvas.getInstance().buttonLeftFlash = 1;
        }
      } else {
        this.keyLeftSoftNumber();
      }
      break;
    case 19:
      if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().isKeyDown(262144)) {
          if (DCanvas.getInstance().IsKeyRelease(131072)) {
            DCanvas.getInstance().buttonRightFlash = 0;
            this.clearTwoRect();
          } else if (DCanvas.getInstance().isKeyDown(131072)) {
            DCanvas.getInstance().buttonRightFlash = 1;
          } else if (DCanvas.getInstance().isKeyDown(16384)) {
            this.packageInstance.getKeyLeft();
          } else if (DCanvas.getInstance().isKeyDown(32768)) {
            this.packageInstance.getKeyRight();
          } else if (DCanvas.getInstance().isKeyDown(4096)) {
            if (this.packageInstance.getLineIndex() > 0) {
              this.packageInstance.getKeyUp();
            }
          } else if (DCanvas.getInstance().isKeyDown(8192) && this.packageInstance.getLineIndex() < this.packageInstance.getLineNum() - 1) {
            this.packageInstance.getKeyDown();
          }
        } else {
          DCanvas.getInstance().buttonLeftFlash = 1;
        }
      } else {
        this.keyLeftSoft_KEY();
      }
      break;
    case 100:
      if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().isKeyDown(262144)) {
          if (DCanvas.getInstance().IsKeyRelease(131072)) {
            DCanvas.getInstance().buttonRightFlash = 0;
            this.clearTwoRect();
          } else if (DCanvas.getInstance().isKeyDown(131072)) {
            DCanvas.getInstance().buttonRightFlash = 1;
          } else if (DCanvas.getInstance().IsKeyRelease(4096)) {
            this.keyUpDialogOptions();
          } else if (DCanvas.getInstance().IsKeyRelease(8192)) {
            this.keyDownDialogOptions();
          }
        } else {
          DCanvas.getInstance().buttonLeftFlash = 1;
        }
      } else {
        this.keyLeftSoft_Option();
      }
    }
    if (DCanvas.getInstance().blnIsTouch && DCanvas.getInstance().blnPointerPressed) {
      if (DCanvas.getInstance().PointerDwonSoftKey_Left()) {
        switch (this.bytType) {
        case 1:
          this.keyLeftSoft_YN();
          break;
        case 2:
          this.keyLeftSoft_KEY();
        case 3:
        default:
          break;
        case 4:
          this.keyLeftSoftNumber();
        }
        if (this.bytState == 61 && MenuUI.getInstance().bytTitleMove == 2) {
          this.keyLeftSoft_KEY();
        }
      } else if (DCanvas.getInstance().PointerDwonSoftKey_Right()) {
        switch (this.bytType) {
        case 1:
          this.keyRightSoft_YN();
          break;
        case 2:
          DCanvas.getInstance().buttonRightFlash = 0;
          this.clearTwoRect();
        case 3:
        default:
          break;
        case 4:
          MenuUI.getInstance().setButton(1, 4, 2);
          Param.getInstance().intMallNum = 1;
          DCanvas.getInstance().buttonRightFlash = 0;
          this.clearTwoRect();
          if (MenuUI.getInstance().blnNpcMailSendGood) {
            MenuUI.getInstance().setInfoContent(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
          }
        }
        if (this.bytState == 61 && MenuUI.getInstance().bytTitleMove == 2) {
          this.keyRightSoft_YN();
        }
      } else if (this.bytType != 2 && this.bytType != 4 && this.bytType != -19) {
        if (this.bytType == 100) {
          this.pointOption();
        } else if (this.bytState == 61 && MenuUI.getInstance().bytTitleMove == 2) {
          this.packageInstance.getTouch();
        }
      } else {
        this.pointDummyKeyBoard();
        if (this.bytType == -19) {
          if (Param.getInstance().mallCardSelect == 0) {
            Param.getInstance().MALL_CARD_NUMBER = "" + this.intTempKey;
          } else {
            Param.getInstance().MALL_PASSWORD_NUMBER = "" + this.intTempKey;
          }
        }
      }
    }
  }

  private void setKeyLeft() {
    String _str0 = Integer.toString(this.intTempKey);
    if (_str0.length() >= 2) {
      String _str1 = _str0.substring(0, _str0.length() - 1);
      this.intTempKey = Integer.parseInt(_str1);
    } else {
      this.intTempKey = 0;
    }
    this.bytKeyBoardIndex = 9;
  }

  private void setKeyRight() {
    this.intTempKey = this.intInputMax;
  }

  private void setKeyInputNumber(int _key) {
    if (_key != -1) {
      String _str = Integer.toString(this.intTempKey);
      _str = _str + _key;
      boolean var3 = false;
      int _tempAmount;
      try {
        _tempAmount = Integer.parseInt(_str);
      } catch (Exception var5) {
        _tempAmount = this.intInputMax;
      }
      if (_tempAmount > this.intInputMax) {
        this.intTempKey = this.intInputMax;
      } else {
        this.intTempKey = _tempAmount;
      }
      this.bytKeyBoardIndex = (byte)(_key - 1 < 0 ? 10 : _key - 1);
    }
  }

  private void keyLeftSoftNumber() {
    this.bytKeyBoardIndex = 11;
    DCanvas.getInstance().buttonLeftFlash = 0;
    if (this.intTempKey > 0) {
      // Chi coi la mua/ban voi NPC khi dang o menu NPC; Thuong thanh (-11), ban hang rong (-35), giao dich (9)
      // co xu ly rieng ben duoi (truoc day dang chon NPC thi "Mua nhieu" o Thuong thanh bi bo qua).
      if (Param.getInstance().oSelectNpc != null && this.bytState != -11 && this.bytState != -35 && this.bytState != 9) {
        if (this.bytState == -43) {
          DCanvas.getInstance().setNetLoad(true);
          NetSend.getInstance().sendNpcMoveOption((byte) this.bytMove, (short) 0, this.intTempKey);
          GameControl.getInstance().delUIbase(7);
          MenuUI.getInstance().setButton(1, 4, 2);
          this.clearTwoRect();
        } else {
          Param.getInstance().intMallNum = this.intTempKey;
          FictitiousKeyBoard.getInstance().clear();
          GameControl.getInstance().delUIbase(7);
          this.clearTwoRect();
          MenuUI.getInstance().shopNPC();
        }
      } else {
        PackageObject _po;
        switch (this.bytState) {
        case -43:
        case -39:
          NetSend.getInstance().sendNpcMoveOption(this.bytMove, (short) 0, this.intTempKey);
          GameControl.getInstance().delUIbase(7);
          MenuUI.getInstance().setButton(1, 4, 2);
          this.clearTwoRect();
          break;
        case -35:
          if (Param.getInstance().bytPopRectStep == 0) {
            Param.getInstance().intNpcNum = this.intTempKey;
            Param.getInstance().bytPopRectStep = 1;
            this.setTwoNumber("Vui lòng nhập tổng giá của các mặt hàng đã bán：", 999999999, this.bytState, -1, this.bytMove);
          } else if (Param.getInstance().bytPopRectStep != 3) {
            _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
            PackageObject _po1 = new PackageObject();
            _po1.intId = _po.intId;
            _po1.shtIcon = _po.shtIcon;
            _po1.intPrice = _po.intPrice;
            _po1.shtLevel = _po.shtLevel;
            _po1.bytSeal = _po.bytSeal;
            _po1.strPropName = _po.strPropName;
            _po1.strName = _po.strName;
            _po1.strInfo = _po.strInfo;
            _po1.strExplain = _po.strExplain;
            _po1.bytPOnumMax = _po.bytPOnumMax;
            _po1.intColor = _po.intColor;
            _po1.bytQuality = _po.bytQuality;
            _po1.bytOperation = _po.bytOperation;
            _po1.bytIsBind = _po.bytIsBind;
            _po1.bytKey = _po.bytKey;
            _po1.shtStamina = _po.shtStamina;
            _po1.shtStaminaMax = _po.shtStaminaMax;
            _po1.bytAggrandizementLv = _po.bytAggrandizementLv;
            _po1.bytsAggrandizement = _po.bytsAggrandizement;
            _po1.strPveNumber = _po.strPveNumber;
            _po1.strPvpNumber = _po.strPvpNumber;
            _po1.byteEquipType = _po.byteEquipType;
            _po1.byteEquipPart = _po.byteEquipPart;
            _po1.strSuitName = _po.strSuitName;
            _po1.strSuitInfo = _po.strSuitInfo;
            _po1.bytsAttribute = _po.bytsAttribute;
            _po1.shtsAttributeInfo = _po.shtsAttributeInfo;
            _po1.blnUse = true;
            _po1.bytBagPlace = (byte) _po.intPOindex;
            if (Param.getInstance().bytPopRectStep == 1) {
              short _num = _po.shtPOnum;
              _po1.shtPOnum = (short) Param.getInstance().intNpcNum;
              _po1.intPaiMaiPrice = this.intTempKey;
              MenuUI.getInstance().addShopProp(_po1, _po1.bytKey);
              if (_num == Param.getInstance().intNpcNum) {
                Param.getInstance().hPackage.remove(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
              } else {
                _po.shtPOnum = (short)(_num - Param.getInstance().intNpcNum);
              }
              Param.getInstance().bytPopRectStep = 0;
            } else {
              _po1.shtPOnum = _po.shtPOnum;
              _po1.intPaiMaiPrice = this.intTempKey;
              MenuUI.getInstance().addShopProp(_po1, _po1.bytKey);
              Param.getInstance().hPackage.remove(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
            }
            this.clearTwoRect();
          }
          if (Param.getInstance().bytPopRectStep == 3) {
            _po = (PackageObject) Param.getInstance().hShopPackage.get(new Integer(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex()));
            if (_po.blnUse) {
              _po.intPaiMaiPrice = this.intTempKey;
            } else {
              DCanvas.getInstance().setNetLoad(true);
              NetSend.getInstance().sendShop_AmendMoney(MenuUI.getInstance().personalShopSellPackage.getCellBoxIndex(), _po.intId, this.intTempKey);
            }
            this.clearTwoRect();
          }
          break;
        case -11:
          Param.getInstance().intMallNum = this.intTempKey;
          GameControl.getInstance().delUIbase(7);
          MenuUI.getInstance().setButton(1, 4, 2);
          this.clearTwoRect();
          if (Param.getInstance().hMallPackage != null && Param.getInstance().hMallPackage.containsKey(new Integer(MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()))) {
            Hashtable poHash = (Hashtable) Param.getInstance().hMallPackage.get(new Integer(MenuUI.getInstance().tabStyleInstance.getTabCurrentIndex()));
            PackageObject mallPo = (PackageObject) poHash.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
            int price = mallPo.intPaiMaiPrice > 0 ? mallPo.intPaiMaiPrice : mallPo.intPrice;   // gia Thuong thanh nam o intPaiMaiPrice
            if (Macro.FEE_POINT >= price * Param.getInstance().intMallNum) {
              MenuUI.getInstance().mallShop();
            } else {
              DCanvas.getInstance().addInformation("Không đủ điểm");
            }
          } else {
            DCanvas.getInstance().addInformation("Vật phẩm này đã có");
          }
          break;
        case 9:
          byte var10000 = DialogUI.getInstance().dealState;
          DialogUI.getInstance().getClass();
          if (var10000 == 2) {
            if (this.intTempKey <= ORPMe.Gold) {
              NetSend.getInstance().sendDealGold(this.intTempKey);
              Param.getInstance().intDealMyGold = this.intTempKey;
              this.clearTwoRect();
            } else {
              DCanvas.getInstance().addInformation("Không đủ sò");
            }
          } else {
            var10000 = DialogUI.getInstance().dealState;
            DialogUI.getInstance().getClass();
            if (var10000 == 4) {
              _po = (PackageObject) Param.getInstance().hPackage.get(new Integer(Param.getInstance().personalPackage.getCellBoxIndex()));
              if (Param.getInstance().vDealMyProp == null) {
                Param.getInstance().vDealMyProp = new Hashtable();
              }
              if (Param.getInstance().vDealMyProp.size() < 6) {
                NetSend var6 = NetSend.getInstance();
                short var10003 = (short) _po.intPOindex;
                var6.sendDealGoods(Param.getInstance().bytDealGoods, _po.intId, var10003, (short) this.intTempKey);
                DialogUI.getInstance().addDealProp(Param.getInstance().vDealMyProp, _po, (short) this.intTempKey);
                DialogUI.getInstance().dealPackageTabIndex = -1;
                DialogUI.getInstance().setDealPackageMessage();
                this.clearTwoRect();
              } else {
                DCanvas.getInstance().addInformation("Không thể thêm nữa");
              }
            }
          }
        }
      }
    }
  }

  private void clearTwoRect() {
    if (DCanvas.getInstance().UMenu != null) {
      MenuUI.getInstance().clearTwoRect();
    } else if (DCanvas.getInstance().UDialog != null) {
      DialogUI.getInstance().clearTwoDialog();
    }
    this.strContent = null;
  }

  private void initDummyKeyBoard(byte _type) {
    this.shtKeyBoardX = (short)((Macro.SCREEN_WIDTH - 65) / 2);
    this.bytKeyBoardIndex = 0;
    short keyY = (short)((Macro.SCREEN_HEIGHT - this.shtRectHeight) / 2 + this.shtRectHeight - 4);
    FictitiousKeyBoard.getInstance().initKeyboard(keyY);
  }

  private void pointDummyKeyBoard() {
    int _w;
    if (this.bytType != 4 && this.bytType != -19) {
      if (this.bytType == 2 && this.setKeyModern()) {
        this.layoutSetKeyModern();
        int cs = this.skCloseS();
        if (DCanvas.getInstance().IsPointerDown(this.skPanelX + this.skPanelW - cs - 10, this.skPanelY + 2, cs + 8, cs + 8)) {
          this.clearTwoRect();   // nut X: dong bang gan phim tat
          return;
        }
        for (int i = 0; i < this.ShortcutKeysBox_count; i++) {
          int sx = this.skX + i * (this.skS + this.skGap);
          if (DCanvas.getInstance().IsPointerDown(sx - 2, this.skY - 2, this.skS + 4, this.skS + 4)) {
            if (this.bytMove != i) {
              this.bytMove = (short) i;
            } else {
              this.keyLeftSoft_KEY();
            }
            return;
          }
        }
        if (DCanvas.getInstance().IsPointerDown(this.skPageX, this.skY, this.skPageW, this.skS)) {
          this.bytCutKeysIndex = (byte) (this.bytCutKeysIndex == 0 ? 1 : 0);
          this.bytRoll = this.bytCutKeysIndex;
        }
      } else if (this.bytType == 2) {
        _w = Macro.SCREEN_WIDTH - this.shtKeyBoardX * 2 - (GameUI.getInstance().bytHotKeyBoxWidth + GameUI.getInstance().bytHotKeyBoxDistance);
        int _ww = GameUI.getInstance().bytHotKeyBoxWidth + GameUI.getInstance().bytHotKeyBoxDistance;
        if (DCanvas.getInstance().IsPointerDown(this.shtKeyBoardX, this.shtKeyBoardY, _w - 1, 22)) {
          byte _x = (byte)((DCanvas.getInstance().CurPressedX - this.shtKeyBoardX) / _ww);
          if (this.bytMove != _x) {
            this.bytMove = _x;
          } else {
            this.keyLeftSoft_KEY();
          }
        }
        if (DCanvas.getInstance().IsPointerDown(this.shtKeyBoardX + this.ShortcutKeysBox_count * _ww, this.shtKeyBoardY, _w - 1, 22)) {
          if (this.bytCutKeysIndex == 0) {
            this.bytCutKeysIndex = 1;
            this.bytRoll = 1;
          } else if (this.bytCutKeysIndex == 1) {
            this.bytCutKeysIndex = 0;
            this.bytRoll = 0;
          }
        }
      }
    } else {
      for (_w = 0; _w < FictitiousKeyBoard.getInstance().SetKeyNumber; ++_w) {
        if (DCanvas.getInstance().IsPointerDown(FictitiousKeyBoard.getInstance().KeyBoardTab.getCell(FictitiousKeyBoard.getInstance().Key_PositionArray[_w][0], FictitiousKeyBoard.getInstance().Key_PositionArray[_w][1]).getCellX(), FictitiousKeyBoard.getInstance().KeyBoardTab.getCell(FictitiousKeyBoard.getInstance().Key_PositionArray[_w][0], FictitiousKeyBoard.getInstance().Key_PositionArray[_w][1]).getCellY(), FictitiousKeyBoard.getInstance().KeyBoardTab.getCell(FictitiousKeyBoard.getInstance().Key_PositionArray[_w][0], FictitiousKeyBoard.getInstance().Key_PositionArray[_w][1]).getCellW(), FictitiousKeyBoard.getInstance().KeyBoardTab.getCell(FictitiousKeyBoard.getInstance().Key_PositionArray[_w][0], FictitiousKeyBoard.getInstance().Key_PositionArray[_w][1]).getCellH())) {
          this.bytKeyBoardIndex = _w;
          FictitiousKeyBoard.getInstance().bytKeyFlash = _w;
          if (this.bytKeyBoardIndex < 3) {
            this.setKeyInputNumber(this.bytKeyBoardIndex + 1);
          }
          if (this.bytKeyBoardIndex == 3) {
            this.setKeyLeft();
          } else if (this.bytKeyBoardIndex != 4 && this.bytKeyBoardIndex != 5 && this.bytKeyBoardIndex != 6) {
            if (this.bytKeyBoardIndex == 7) {
              this.setKeyInputNumber(0);
            } else if (this.bytKeyBoardIndex >= 8 && this.bytKeyBoardIndex <= 10) {
              this.setKeyInputNumber(this.bytKeyBoardIndex - 1);
            } else if (this.bytKeyBoardIndex == 11) {
              this.keyLeftSoftNumber();
              break;
            }
          } else {
            this.setKeyInputNumber(this.bytKeyBoardIndex);
          }
        }
      }
    }
  }

  private void pointOption() {
    if (DCanvas.getInstance().IsPointerDown(this.shtRectWordX, this.shtRectWordY, this.shtRectWordW, this.strContent.length / 3 * Macro.FONTHEIGHT - 1)) {
      byte _index = (byte)((DCanvas.getInstance().CurPressedY - this.shtRectWordY) / Macro.FONTHEIGHT);
      if (this.bytMove == _index) {
        this.keyLeftSoft_Option();
      } else {
        this.bytMove = _index;
      }
    }
  }

  private void drawInputNumber(Graphics g, int _num, int _y, int _w) {
    short _x = (short)((Macro.SCREEN_WIDTH - _w) / 2 - 1);
    DrawBase.drawBox(_x, _y, _w, Macro.FONTHEIGHT + 2, new int[] {
        16777215,
        15768897,
        16314576
      },
      true);
    if (_num > 0) {
      this.drawMoneyNum(g, _num, _x + _w - 4, _y + 4);
    }
  }

  private void initSetKey() {
    int _w = GameUI.getInstance().bytHotKeyBoxWidth + GameUI.getInstance().bytHotKeyBoxDistance;
    this.shtKeyBoardX = (short)((Macro.SCREEN_WIDTH - 9 * _w) / 2);
    this.bytNewLineHeight = Macro.FONTHEIGHT > 18 ? Macro.FONTHEIGHT : 18;
    this.shtKeyBoardH = (short)(GameUI.getInstance().bytHotKeyBoxHeight + this.bytNewLineHeight);
    this.shtKeyBoardY = (short)(Macro.SCREEN_HEIGHT - this.shtKeyBoardH - 30 - 12);
    int _ww = Macro.font.stringWidth("Đặt phím tắt [] " + this.strContent[0]) + 18;
    if (_ww > Macro.SCREEN_WIDTH) {
      this.shtKeyTitleMoveW = (short) _ww;
      this.shtKeyTitleMoveX = Macro.SCREEN_WIDTH;
      this.bytKeyBoardIndex = 1;
    } else {
      this.bytKeyBoardIndex = 0;
    }
  }

  private void initPackageSetKey() {
    this.shtKeyBoardH = (short)(2 * (GameUI.getInstance().bytHotKeyBoxHeight + 2));
    this.shtKeyBoardW = (short)(8 * (GameUI.getInstance().bytHotKeyBoxWidth + 2));
    this.shtKeyBoardX = (short)((Macro.SCREEN_WIDTH - this.shtKeyBoardW) / 2);
    this.shtKeyBoardY = (short)(Macro.SCREEN_HEIGHT - this.shtKeyBoardH - 10 - 30 - 12);
    this.bytNewLineHeight = Macro.FONTHEIGHT;
    int _ww = Macro.font.stringWidth(this.strContent[0]) + 18;
    if (_ww > Macro.SCREEN_WIDTH) {
      this.shtKeyTitleMoveW = (short) _ww;
      this.shtKeyTitleMoveX = Macro.SCREEN_WIDTH;
      this.bytKeyBoardIndex = 1;
    } else {
      this.bytKeyBoardIndex = 0;
    }
  }

  // ---- bang "Dat phim tat" kieu moi: o giong het thanh phim tat man hinh chinh ----
  private int skS, skGap, skX, skY, skPanelX, skPanelY, skPanelW, skPanelH, skPageX, skPageW;

  private boolean setKeyModern() {
    return common.UiSkin.enabled();
  }

  private int skCloseS() {
    return Math.max(18, Macro.FONTHEIGHT + 2);
  }

  private void layoutSetKeyModern() {
    int fh = Macro.FONTHEIGHT;
    int n = this.ShortcutKeysBox_count;
    this.skS = Math.max(30, Math.min(42, (Macro.SCREEN_WIDTH - 80) / (n + 2) - 6));
    this.skGap = 6;
    this.skPageW = common.UiSkin.buttonWidth("Trang 2");
    int rowW = n * (this.skS + this.skGap) - this.skGap + 14 + this.skPageW;
    this.skPanelW = Math.min(Macro.SCREEN_WIDTH - 16, Math.max(rowW + 28, Macro.font.stringWidth("Gắn [ ] vào ô phím tắt") + 160));
    this.skPanelH = 10 + fh + 8 + this.skS + 8 + fh + 10;
    this.skPanelX = (Macro.SCREEN_WIDTH - this.skPanelW) >> 1;
    this.skPanelY = Macro.SCREEN_HEIGHT - 31 - 8 - this.skPanelH;
    this.skX = this.skPanelX + ((this.skPanelW - rowW) >> 1);
    this.skY = this.skPanelY + 10 + fh + 8;
    this.skPageX = this.skX + n * (this.skS + this.skGap) - this.skGap + 14;
  }

  private void drawSetKeyModern(Graphics g) {
    this.layoutSetKeyModern();
    int fh = Macro.FONTHEIGHT;
    g.setClip(0, 0, Macro.SCREEN_WIDTH, Macro.SCREEN_HEIGHT);
    common.UiSkin.dim(110);
    common.UiSkin.panel(this.skPanelX, this.skPanelY, this.skPanelW, this.skPanelH);
    // tieu de: Gan [icon Ten] vao o phim tat
    int tx = this.skPanelX + 14, ty = this.skPanelY + 9;
    common.UiSkin.text("Gắn", tx, ty, common.UiSkin.TEXT_MUTED);
    tx += Macro.font.stringWidth("Gắn ");
    Image img = GameUI.getInstance().getObjectImg(this.shtIcon);
    if (img != null) {
      GameUI.getInstance().drawOptionImage(g, img, (short) tx, (short) ty, (byte) 20);
      tx += img.getWidth() + 4;
    }
    String name = this.strContent != null ? this.strContent[0] : "";
    common.UiSkin.text(name, tx, ty, this.intColor != 0 ? this.intColor : common.UiSkin.TEXT_GOLD);
    tx += Macro.font.stringWidth(name + " ");
    common.UiSkin.text("vào ô phím tắt", tx, ty, common.UiSkin.TEXT_MUTED);
    // 8 o: dung cung ham ve voi thanh phim tat man hinh chinh
    int n = this.ShortcutKeysBox_count;
    int page = this.bytCutKeysIndex;
    for (int i = 0; i < n; i++) {
      int sx = this.skX + i * (this.skS + this.skGap);
      int keyIndex = DCanvas.getInstance().bytDrawKeyIndex[i];
      int idx = keyIndex + page * 13;
      g.setColor(0x0C0806);
      g.fillRect(sx - 1, this.skY - 1, this.skS + 2, this.skS + 2);
      common.UiSkin.glass(sx + 1, this.skY + 1, this.skS - 2, this.skS - 2, 0x24323C, 200);
      g.setColor(0x6E7C86);
      g.drawRect(sx, this.skY, this.skS - 1, this.skS - 1);
      GameUI.getInstance().drawShortcutSlot(g, sx, this.skY, this.skS, idx);
      GameUI.drawKeyLabel(g, keyIndex, sx + 1, this.skY + 1);
      if (i == this.bytMove) {
        common.UiSkin.focus(sx, this.skY, this.skS, this.skS);
        // mui ten chi xuong o dang chon
        int cx = sx + (this.skS >> 1);
        g.setColor(common.UiSkin.FOCUS);
        g.fillTriangle(cx - 5, this.skY - 9, cx + 5, this.skY - 9, cx, this.skY - 4);
      }
    }
    // nut doi trang phim tat (1/2)
    String pg = "Trang " + (page + 1);
    common.UiSkin.button(this.skPageX, this.skY + ((this.skS - (fh + 8)) >> 1), this.skPageW, fh + 8, pg, false);
    // goi y
    String hint = "Chọn ô rồi bấm Xác nhận · ô đã có sẽ bị thay";
    common.UiSkin.centerText(hint, this.skPanelX, this.skY + this.skS + 6, this.skPanelW, fh, common.UiSkin.TEXT_MUTED);
    int cs = this.skCloseS();
    common.UiSkin.closeButton(this.skPanelX + this.skPanelW - cs - 6, this.skPanelY + 6, cs);
    DCanvas.getInstance().clearScreen();
  }

  private void drawSetKey(Graphics g) {
    if (this.setKeyModern()) {
      this.drawSetKeyModern(g);
      return;
    }
    int _temp_y = this.shtKeyBoardY - this.bytNewLineHeight;
    g.setClip(0, _temp_y, Macro.SCREEN_WIDTH, this.shtKeyBoardH + this.bytNewLineHeight);
    int off_x = 8;
    DrawBase.drawBox(off_x, _temp_y, Macro.SCREEN_WIDTH - 2 * off_x, this.shtKeyBoardH + this.bytNewLineHeight, new int[] {
        79448,
        3511500,
        144473,
        1001322,
        13229540
      },
      true);
    this.drawKey(g, this.shtKeyBoardX, this.shtKeyBoardY, this.bytCutKeysIndex);
    int _x = this.shtKeyTitleMoveX + 2 + off_x;
    g.setColor(common.UiSkin.ink(0));
    g.drawString("Vị trí [", _x, _temp_y + 4, 20);
    _x += Macro.font.stringWidth("Thiết lập [");
    Image img = GameUI.getInstance().getObjectImg(this.shtIcon);
    if (img != null) {
      GameUI.getInstance().drawOptionImage(g, img, (short) _x, (short)(_temp_y + 4), (byte) 20);
    }
    _x += 18;
    g.setColor(this.intColor);
    if (this.strContent != null) {
      g.drawString(this.strContent[0], _x, _temp_y + 4, 20);
      _x += Macro.font.stringWidth(this.strContent[0]);
      g.setColor(common.UiSkin.ink(0));
      g.drawString("] Phím tắt", _x, _temp_y + 4, 20);
      DCanvas.getInstance().clearScreen();
      if (this.bytKeyBoardIndex == 1) {
        this.moveKeyTitle();
      }
    }
  }

  private void drawPackageSetKey(Graphics g) {
    int frameX = 8;
    int frameW = Macro.SCREEN_WIDTH - 2 * frameX;
    int frameH = this.shtKeyBoardH + this.bytNewLineHeight + 20;
    int frameY = Macro.SCREEN_HEIGHT - frameH - 30 - 12;
    g.setClip(frameX, frameY, frameW, frameH);
    DrawBase.drawBox(frameX, frameY, frameW, frameH, new int[] {
        15768897,
        16641976
      },
      true);
    if (this.packageInstance != null) {
      this.packageInstance.draw(this.packageData);
    }
    g.setColor(0);
    g.setColor(this.intColor);
    if (this.strContent != null) {
      DrawBase.DrawString(this.strContent[0], frameX, frameY + 10, frameW, this.bytNewLineHeight, (short) 3, 0);
    }
    DCanvas.getInstance().clearScreen();
    Param.popupDialogInstance.drawPopupDialog(g);
  }

  private void moveKeyTitle() {
    this.shtKeyTitleMoveX = (short)(this.shtKeyTitleMoveX - 4);
    if (this.shtKeyTitleMoveX < -this.shtKeyTitleMoveW) {
      this.shtKeyTitleMoveX = Macro.SCREEN_WIDTH;
    }
  }

  private void drawKey(Graphics g, int _x, int _y, int _num) {
    int startX = _x;
    int startY = _y;
    int _pointx = _x + GameUI.getInstance().bytHotKeyBoxWidth / 2;
    int _w = GameUI.getInstance().bytHotKeyBoxWidth + GameUI.getInstance().bytHotKeyBoxDistance;
    for (byte i = 0; i < 8; ++i) {
      GameUI.getInstance().sprHotKey[0].drawAnimationFrame(g, 0, 0, _pointx, _y + GameUI.getInstance().bytHotKeyBoxHeight);
      _pointx += _w;
    }
    LayoutStyle.getInstance().drawChooseFrame(DCanvas.gameG, _x + this.bytMove * _w + GameUI.getInstance().bytHotKeyIconDistance, _y, 22, 23);
    int _drawframey = 0;
    byte i;
    int _drawframex;
    for (i = 0; i < this.ShortcutKeysBox_count; ++i) {
      int _index = DCanvas.getInstance().bytDrawKeyIndex[i] + _num * 13;
      _drawframex = startX + i * _w + GameUI.getInstance().bytHotKeyIconDistance + 2;
      _drawframey = startY + 3;
      if (Param.getInstance().intShortcutKeys[_index][4] == 2) {
        DrawBase.drawImage(Param.getInstance().imgShortcutKeys[_index], _drawframex, _drawframey, 20);
      } else if (Param.getInstance().intShortcutKeys[_index][4] == 3) {
        DrawBase.drawImage(Param.getInstance().imgShortcutKeys[_index], _drawframex, _drawframey, 20);
      } else if (Param.getInstance().intShortcutKeys[_index][4] == 1 && Param.getInstance().intShortcutKeys[_index][0] != 0) {
        DrawBase.drawImage(Param.getInstance().imgShortcutKeys[_index], _drawframex, _drawframey, 20);
      }
    }
    GameUI.getInstance().drawChangeKey(g, startX + GameUI.getInstance().bytHotKeyBoxWidth / 2, startY + GameUI.getInstance().bytHotKeyBoxHeight);
    for (i = 0; i < this.ShortcutKeysBox_count + 1; ++i) {
      _drawframex = startX + i * _w + GameUI.getInstance().bytHotKeyIconDistance;
      GameUI.getInstance().drawWhiteKey(g, DCanvas.getInstance().bytDrawKeyIndex[i], _drawframex + 3, _drawframey + 3);
    }
  }

  private void keyLeft_YN() {
    --this.bytMove;
    if (this.bytMove < 0) {
      this.bytMove = (short)(this.ShortcutKeysBox_count - 1);
    }
  }

  private void keyRight_YN() {
    ++this.bytMove;
    if (this.bytMove > this.ShortcutKeysBox_count - 1) {
      this.bytMove = 0;
    }
  }

  private void drawMoneyNum(Graphics g, int n, int _x, int _y) {
    StringBuffer sb = new StringBuffer(Integer.toString(n));
    int drawx = _x - sb.length() * 7;
    for (int i = 0; i < sb.length(); ++i) {
      int c = sb.charAt(i) - 48;
      DrawBase.drawRegion(Param.getInstance().imgMoneyNum, drawx, _y, c * 5, 0, 5, 8, 0, 20);
      drawx += 7;
    }
  }

  public byte getBytType() {
    return this.bytType;
  }

  public void drawOption(Graphics g, byte _state, Vector _vector, short _x, short _y, short _move, short _movegun, byte _maxh, int lineHeight) {
    if (_vector != null) {
      if (!_vector.isEmpty()) {
        short _tempMovegun = _movegun;
        this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width : 0;
        int selectedIndex = _move + (_maxh > _vector.size() ? 0 : _movegun);
        if (selectedIndex >= 0 && selectedIndex < _vector.size()) {
          ChatContent selected = (ChatContent) _vector.elementAt(selectedIndex);
          LayoutStyle.getInstance().drawSelectBox(_x, _y + _move * lineHeight,
              this.BackGroundW - 14 - this.scroll_OFF, lineHeight);
        } else {
          LayoutStyle.getInstance().drawSelectBox(_x, _y + _move * lineHeight, this.BackGroundW - 14 - this.scroll_OFF, lineHeight);
        }
        _x = (short)(_x + 2);
        int _max = _maxh;
        byte _shtNewLine = Macro.FONTHEIGHT;
        if (_maxh > _vector.size()) {
          _max = _vector.size();
          _tempMovegun = 0;
          _shtNewLine = 0;
        }
        short i = 0;
        while (i < _max) {
          if (_shtNewLine == 0) {
            _shtNewLine = Macro.FONTHEIGHT;
          }
          switch (_state) {
          case -53:
            ChatContent _member = (ChatContent) _vector.elementAt(i + _tempMovegun);
            this.drawActivityList(g, _member, _x, (short)(_y + i * _shtNewLine), i, _move);
          default:
            ++i;
          }
        }
      }
    }
  }

  public void drawActivityList(Graphics g, ChatContent _tempObject, short _x, short _y, short _index, short _move) {
    this.scroll_OFF = DCanvas.getInstance().blnSpoolr ? ScrollText.arrowhead_width : 0;
    String _title = _tempObject.strsContent;
    int _fontcolour = _tempObject.fontColor;
    int showWidth = this.BackGroundW - 14 - this.scroll_OFF;
    StringManager.drawWordRightToLeft(_title, _x, _y, showWidth, _fontcolour, 1, _move == _index);
  }

  public void setUpDown(byte _type) {
    short _maxLength = this.shtMenuMoveLength;
    if (_maxLength != 0) {
      if (_type == 2) {
        if (this.shtOneMenuMove < (this.bytWordMaxH < _maxLength ? this.bytWordMaxH - 1 : _maxLength - 1)) {
          ++this.shtOneMenuMove;
        } else {
          this.shtOneMenuMove = (short)(this.bytWordMaxH - 1);
          ++this.shtOneMenuRoll;
          if (this.shtOneMenuRoll >= _maxLength - this.bytWordMaxH + 1) {
            this.shtOneMenuRoll = 0;
            this.shtOneMenuMove = 0;
          }
        }
      } else if (this.shtOneMenuMove <= 0) {
        this.shtOneMenuMove = 0;
        --this.shtOneMenuRoll;
        if (this.shtOneMenuRoll < 0) {
          this.shtOneMenuRoll = (short)(this.bytWordMaxH < _maxLength ? _maxLength - this.bytWordMaxH : 0);
          this.shtOneMenuMove = this.bytMenuState == 42 ? -1 : (short)(this.bytWordMaxH < _maxLength ? this.bytWordMaxH - 1 : _maxLength - 1);
        }
      } else {
        --this.shtOneMenuMove;
      }
    }
  }

  public void pointerOption() {
    short Topx;
    int areaW;
    switch (this.bytMenuState) {
    case -53:
      int _tempy = this.BackGroundY + 12;
      short _tempH = (short)((this.shtMenuMoveLength > this.bytWordMaxH ? this.bytWordMaxH : this.shtMenuMoveLength) * Macro.FONTHEIGHT);
      if (DCanvas.getInstance().IsPointerDown(this.BackGroundX + 8, _tempy, this.BackGroundW - 14, _tempH - 2)) {
        Topx = (short)((DCanvas.getInstance().CurPressedY - _tempy) / Macro.FONTHEIGHT);
        if (this.shtOneMenuMove == Topx) {
          if (Param.getInstance().Notice != null) {
            int Index = this.shtOneMenuMove + this.shtOneMenuRoll;
            Param.getInstance().shtOneMenuMove = this.shtOneMenuMove;
            Param.getInstance().shtOneMenuRoll = this.shtOneMenuRoll;
            ChatContent _member = (ChatContent) Param.getInstance().Notice.elementAt(Index);
            areaW = _member.imageID;
            GameControl.getInstance().CreateState((byte) 3);
            new FullInfo("Mô tả hoạt động", 0, this.bytMenuState);
            DCanvas.getInstance().setNetLoad(true);
            NetSend.getInstance().sendNoticeContent(areaW);
          }
          GameControl.getInstance().delUIbase(7);
        } else {
          this.shtOneMenuMove = Topx;
        }
      }
      default:
        if (DCanvas.getInstance().blnSpoolr) {
          byte arrowhead_width = ScrollText.arrowhead_width;
          byte arrowhead_height = ScrollText.arrowhead_height;
          Topx = DCanvas.getInstance().shtSpoolrX;
          short Topy = DCanvas.getInstance().shtSpoolrSY;
          int breadHeight = DCanvas.getInstance().shtSpoolrEY - DCanvas.getInstance().shtSpoolrSY;
          areaW = arrowhead_width * 3;
          if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
            this.setUpDown((byte) 1);
          } else if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy + (breadHeight >> 1) - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
            this.setUpDown((byte) 2);
          } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
            this.setUpDown((byte) 1);
          } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy + (breadHeight >> 1) - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
            this.setUpDown((byte) 2);
          }
        }
    }
  }
}