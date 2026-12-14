package face;

import base.DCanvas;
import base.GameControl;
import base.Macro;
import base.Param;
import common.PackageBox;
import common.ScrollText;
import javax.microedition.lcdui.Graphics;
import means.AnalysisWordContent;
import means.ChatContent;
import means.DebugFrame;
import means.StringManager;
import model.MailObject;
import model.MenuObject;
import model.PackageObject;
import network.NetSend;

public class FullInfo {

  private String[] strsContent;
  private int intTitleColor;
  private String strTitleName;
  private byte bytContentLenght;
  private byte bytContentMove;
  public byte bytState;
  private short shtIcon;
  private short shtOnum;
  private String strGoodName;
  private String strTitle;
  private String[] strContent;
  private String strInfo;
  private String strDate;
  private AnalysisWordContent WordContent;
  private byte[] bytButtonType;
  private static FullInfo full = null;

  public static FullInfo getInstance() {
    return full;
  }

  public FullInfo(String _name, int _color, byte _state) {
    DCanvas.getInstance().blnSpoolr = false;
    full = this;
    this.bytState = _state;
    this.bytContentMove = 0;
    this.strTitleName = _name;
    this.intTitleColor = _color;
    this.bytButtonType = new byte[3];
    if (this.bytState == -36 || (common.UiSkin.enabled() && this.bytState != -47 && this.bytState != 61)) {
      // APK: bang chi xem (Xac Nhan chi de dong) -> bo nut, dong bang dau X
      this.setButton(1, 100, 2);
    } else {
      this.setButton(1, 0, 2);
    }
  }

  public String getTitleName() {
    return this.strTitleName;
  }

  public void clear() {
    full = null;
    this.bytButtonType = null;
    PackageBox.upDownScroll = 0;
    Param.getInstance().DifferencePro = false;
    Param.getInstance().RunOnce = false;
    this.WordContent = null;
  }

  public void setFullRectMenu(String _strinfo) {
    Param.getInstance().blnColorInfo = false;
    this.strsContent = StringManager.wenZi(StringManager.displaceNpcTalk(_strinfo), StringManager.getNewLineW() - ScrollText.arrowhead_width);
    this.bytContentLenght = (byte) this.strsContent.length;
  }

  public void setColourContent(String _strinfo) {
    Param.getInstance().blnColorInfo = true;
    if (this.WordContent == null) {
      this.WordContent = new AnalysisWordContent();
    }
    String _tempinfo = StringManager.displaceNpcTalk(_strinfo);
    this.WordContent.analysisChatContent(_tempinfo, 0, StringManager.getNewLineW() - ScrollText.arrowhead_width);
    this.strContent = this.WordContent.wenZi();
    this.bytContentLenght = (byte) this.strContent.length;
  }

  public void setMailFullRectMenu(String _name, String _strinfo, String _title, String _content, short _icon, short _onum, String _date) {
    Param.getInstance().blnColorInfo = false;
    this.strsContent = StringManager.wenZi(_strinfo, StringManager.getNewLineW() - ScrollText.arrowhead_width);
    this.strInfo = _strinfo;
    this.strDate = _date;
    this.bytContentLenght = (byte) this.strsContent.length;
    this.strGoodName = _name;
    this.shtIcon = _icon;
    this.shtOnum = _onum;
    this.strTitle = _title;
    this.strContent = StringManager.wenZi(_content, StringManager.getNewLineW() - ScrollText.arrowhead_width);
  }

  public void setFullRectMenu_Vector() {
    Param.getInstance().blnColorInfo = true;
    for (byte i = 0; i < GameUI.getInstance().vsColorInfo.length; ++i) {
      for (byte j = 0; j < GameUI.getInstance().vsColorInfo[i].size(); ++j) {
        byte _type = ((ChatContent) GameUI.getInstance().vsColorInfo[i].elementAt(j)).type; ++this.bytContentLenght;
      }
    }
  }

  public void setButton(int _type, int _leftword, int _rightword) {
    this.bytButtonType[0] = (byte) _type;
    this.bytButtonType[1] = (byte) _leftword;
    this.bytButtonType[2] = (byte) _rightword;
  }

  public void paint(Graphics g) {
    if (!Param.getInstance().blnColorInfo) {
      this.drawFullRectMenu(g);
    } else if (this.bytState == -53) {
      this.drawColourFullRect(g);
    } else {
      this.drawFullRectMenu_Color(g);
    }
    DCanvas.getInstance().drawSoftkey(g, this.bytButtonType[0], this.bytButtonType[1], this.bytButtonType[2], true);
  }

  public void drawColourFullRect(Graphics g) {
    DCanvas.getInstance().drawTitleFullsee(g, this.strTitleName, this.intTitleColor, this.bytContentLenght, this.bytContentMove, Macro.bytMaxFullRow);
    int fontHeight = 38 + Macro.FONTHEIGHT / 2;
    if (this.WordContent != null) {
      this.WordContent.drawContent(g, 12, fontHeight, this.bytContentMove, Macro.bytMaxFullRow);
    }
  }

  public void drawFullRectMenu(Graphics g) {
    DCanvas.getInstance().drawTitleFullsee(g, this.strTitleName, this.intTitleColor, this.bytContentLenght, this.bytContentMove, Macro.bytMaxFullRow);
    int fontHeight = 38 + Macro.FONTHEIGHT / 2;
    DCanvas.getInstance().drawContent(g, this.strsContent, 12, fontHeight, this.bytContentMove, Macro.bytMaxFullRow, (byte) 20);
  }

  public void drawFullRectMenu_Color(Graphics g) {
    DCanvas.getInstance().drawTitleFullsee(g, this.strTitleName, this.intTitleColor, this.bytContentLenght, this.bytContentMove, Macro.bytMaxFullRow);
    g.setColor(0);
    g.setClip(0, Macro.FONTHEIGHT + 25, Macro.SCREEN_WIDTH - 12, Macro.bytMaxFullRow * Macro.FONTHEIGHT + 12);
    byte i;
    int _x;
    int _y;
    byte j;
    int _color;
    int var10001;
    if (this.bytContentLenght > Macro.bytMaxFullRow) {
      for (i = 0; i < Macro.bytMaxFullRow; ++i) {
        if (i + this.bytContentMove < GameUI.getInstance().vsColorInfo.length) {
          _x = 14;
          _y = Macro.FONTHEIGHT + 25 + i * Macro.FONTHEIGHT;
          j = 0;
          while (true) {
            int var10002 = i + this.bytContentMove;
            if (j >= GameUI.getInstance().vsColorInfo[var10002].size()) {
              break;
            }
            var10001 = i + this.bytContentMove;
            _color = ((ChatContent) GameUI.getInstance().vsColorInfo[var10001].elementAt(j)).fontColor;
            var10001 = i + this.bytContentMove;
            String _name = ((ChatContent) GameUI.getInstance().vsColorInfo[var10001].elementAt(j)).character;
            var10001 = i + this.bytContentMove;
            byte _type = ((ChatContent) GameUI.getInstance().vsColorInfo[var10001].elementAt(j)).type;
            g.setColor(_color);
            g.drawString(_name, _x, _y, 20);
            if (_type == 2) {
              if (Param.getInstance().RunOnce) {
                MenuUI.getInstance().setInlayPro(_y, false);
              }
              if (!Param.getInstance().RunOnce) {
                Param.getInstance().DifferencePro = true;
                MenuUI.getInstance().drawInlayPrp(g);
              }
            }
            if (_type == 1) {
              _y += Macro.FONTHEIGHT;
              _x = 12;
            } else {
              _x += Macro.font.stringWidth(_name);
            }++j;
          }
        }
      }
    } else {
      for (i = 0; i < this.bytContentLenght; ++i) {
        if (i < GameUI.getInstance().vsColorInfo.length) {
          _x = 24;
          _y = Macro.FONTHEIGHT + 27 + i * Macro.FONTHEIGHT;
          for (j = 0; j < GameUI.getInstance().vsColorInfo[i].size(); ++j) {
            _color = ((ChatContent) GameUI.getInstance().vsColorInfo[i].elementAt(j)).fontColor;
            var10001 = i + this.bytContentMove;
            byte _type = ((ChatContent) GameUI.getInstance().vsColorInfo[var10001].elementAt(j)).type;
            String _name = ((ChatContent) GameUI.getInstance().vsColorInfo[i].elementAt(j)).character;
            if (_type == 2 && MenuUI.getInstance().getState() != -127) {
              if (Param.getInstance().RunOnce) {
                if (MenuUI.getInstance().bytMoveType == 1) {
                  MenuUI.getInstance().setEquipPackage(Param.getInstance().hPackage, Param.getInstance().personalPackage.getCellBoxIndex());
                } else if (MenuUI.getInstance().rView != null) {
                  MenuUI.getInstance().setEquipPackage(Param.getInstance().hPackageEquip, MenuUI.getInstance().rView.getViewCurrentIndex());
                }
                MenuUI.getInstance().setInlayPro(_y, false);
              }
              if (!Param.getInstance().RunOnce) {
                Param.getInstance().DifferencePro = true;
                MenuUI.getInstance().drawInlayPrp(g);
              }
            }
            g.setColor(_color);
            g.drawString(_name, _x, _y, 20);
            _x += Macro.font.stringWidth(_name);
          }
        }
      }
    }
    DCanvas.getInstance().clearScreen();
  }

  public void drawMailContent(Graphics g, String[] _string, int _x, int _y, byte _move, byte _maxh, byte _modi) {
    if (_string != null) {
      g.setColor(0);
      byte i;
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

  public void logic(int _time) {
    if (DCanvas.getInstance().IsKeyRelease(131072)) {
      this.keyRightSoft();
      DCanvas.getInstance().buttonRightFlash = 0;
    } else if (DCanvas.getInstance().isKeyDown(131072)) {
      DCanvas.getInstance().buttonRightFlash = 1;
    } else if (!DCanvas.getInstance().IsKeyRelease(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
      if (!DCanvas.getInstance().isKeyDown(65536) && !DCanvas.getInstance().IsKeyRelease(262144)) {
        if (DCanvas.getInstance().isKeyDown(4096)) {
          this.keyFullRectUp();
        } else if (DCanvas.getInstance().isKeyDown(8192)) {
          this.keyFullRectDown();
        }
      } else {
        DCanvas.getInstance().buttonLeftFlash = 1;
      }
    } else {
      this.keyLeftSoft();
      DCanvas.getInstance().buttonLeftFlash = 0;
    }
    if (DCanvas.getInstance().blnIsTouch && common.UiSkin.enabled()) {
      // APK: keo len/xuong de cuon bang thong tin
      int st = DCanvas.dragSteps(Macro.FONTHEIGHT + 4);
      for (; st > 0; st--) this.keyFullRectDown();
      for (; st < 0; st++) this.keyFullRectUp();
    }
    if (DCanvas.getInstance().blnIsTouch && DCanvas.getInstance().blnPointerPressed) {
      if (DCanvas.getInstance().PointerDwonSoftKey_Left()) {
        this.keyLeftSoft();
      } else if (DCanvas.getInstance().PointerDwonSoftKey_Right()) {
        this.keyRightSoft();
      } else if (DCanvas.getInstance().blnSpoolr && !common.UiSkin.enabled()) {
        byte arrowhead_width = ScrollText.arrowhead_width;
        byte arrowhead_height = ScrollText.arrowhead_height;
        short Topx = DCanvas.getInstance().shtSpoolrX;
        short Topy = DCanvas.getInstance().shtSpoolrSY;
        int breadHeight = DCanvas.getInstance().shtSpoolrEY - DCanvas.getInstance().shtSpoolrSY;
        int areaW = arrowhead_width * 3;
        if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
          this.keyFullRectUp();
        } else if (DCanvas.getInstance().IsPointerDragged(Topx - arrowhead_width, Topy + (breadHeight >> 1) - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
          this.keyFullRectDown();
        } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
          this.keyFullRectUp();
        } else if (DCanvas.getInstance().IsPointerDown(Topx - arrowhead_width, Topy + (breadHeight >> 1) - arrowhead_height, areaW, (breadHeight >> 1) + arrowhead_height)) {
          this.keyFullRectDown();
        }
      }
    }
  }

  public void keyLeftSoft() {
    switch (this.bytState) {
    case - 90 : case - 53 : break;
    case - 47 : if (this.shtIcon != 0) {
        GameUI.getInstance().setTwoMenu(this.bytState, MenuUI.getInstance().getNextMenuStr(((MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1)).strOption, "345"), (byte) 5);
      } else {
        GameUI.getInstance().setTwoMenu(this.bytState, MenuUI.getInstance().getNextMenuStr(((MenuObject) Param.getInstance().vMenuMemory.elementAt(Param.getInstance().vMenuMemory.size() - 1)).strOption, "45"), (byte) 5);
      }
      break;
    case 61:
      MenuUI.getInstance().keyLeftSoftEvent();
      break;
    default:
      this.clear();
    }
  }

  public void keyRightSoft() {
    if (Macro.bytGameType == 1) {
      if (GameUI.getInstance().vsColorInfo != null) {
        GameUI.getInstance().vsColorInfo = null;
      }
      Param.getInstance().blnColorInfo = false;
      switch (this.bytState) {
      case - 91 : case - 90 : case - 8 : MenuUI.getInstance().setBackSystem();
        break;
      case - 53 : MenuUI.getInstance().setBackSystem();
        GameControl.getInstance().delUIbase(4);
        GameControl.getInstance().CreateState((byte) 7);
        DialogUI.getInstance().setDialog((byte) - 53, "Thông báo", Param.getInstance().Notice, (byte) 3);
        break;
      case - 47 : NetSend.getInstance().sendNpcOneOption(Param.getInstance().oSelectNpc.intUserId, (byte) 1, 800000);
        break;
      case - 36 : boolean _is = ((MailObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).blnIsRead;
        if (!_is) {
          int _id = ((MailObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).intId;
          NetSend.getInstance().sendMailRenovate((byte) 0, _id);
          ((MailObject) Param.getInstance().vCommonList.elementAt(MenuUI.getInstance().getOneMove())).blnIsRead = true;
          MenuUI.getInstance().setMailList(MenuUI.getInstance().getOneMove());
        }
        break;
      case 8:
        this.clear();
        MenuUI.getInstance().setBackSystem();
        GameControl.getInstance().delUIbase(3);
        PackageObject _po = null;
        for (int i = 0; i < Param.getInstance().vEquipDialog.size(); ++i) {
          _po = new PackageObject();
          _po = (PackageObject) Param.getInstance().vEquipDialog.elementAt(i);
          GameUI.getInstance().addObjectImg(_po.shtIcon, "prop");
        }
        GameControl.getInstance().CreateState((byte) 7);
        GameUI.getInstance().setDialog((byte) 8);
        break;
      case 61:
        if (MenuUI.getInstance().isCheckSkillinfo) {
          MenuUI.getInstance().isCheckSkillinfo = false;
        }
      }
    }
    this.clear();
  }

  public void keyFullRectUp() {
    DCanvas.getInstance().bytSpoolrFlash = 1;
    if (Macro.bytMaxFullRow <= this.bytContentLenght) {--PackageBox.upDownScroll; --this.bytContentMove;
      if (this.bytContentMove <= 0) {
        this.bytContentMove = 0;
        PackageBox.upDownScroll = 0;
      }
    }
  }

  public void keyFullRectDown() {
    DCanvas.getInstance().bytSpoolrFlash = 2;
    if (Macro.bytMaxFullRow <= this.bytContentLenght) {
      if (this.bytContentMove < this.bytContentLenght - Macro.bytMaxFullRow) {++this.bytContentMove; ++PackageBox.upDownScroll;
      }
    }
  }
}